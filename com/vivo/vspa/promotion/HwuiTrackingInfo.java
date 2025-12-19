package com.vivo.vspa.promotion;

import android.graphics.RectF;
import android.os.Trace;
import android.util.ArraySet;
import android.util.LongSparseArray;
import android.view.ThreadedRenderer;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewRootImpl;
import android.view.VivoViewImpl;
import android.view.VivoViewRootImplImpl;
import com.vivo.common.utils.VLog;
import com.vivo.vspa.promotion.FrameRatePolicyManager;
import com.vivo.vspa.promotion.MotionTrackingManager;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.time.Duration;
import java.util.Iterator;

/* loaded from: classes.dex */
public class HwuiTrackingInfo {
    private static final int MAX_LISTENER_VIEW_NUMS = 5;
    private static final int MAX_NONE_STATE_COUNT = 3;
    private static final String TAG = "MotionTrackingManager-Hwui";
    private static final int TRANSFORMATION_VARIABLE_COUNT = 8;
    private MotionTrackingManager mMotionManager;
    private VivoViewRootImplImpl mViewRootImpl;
    private static final long MIN_LISTENER_TIME_NANOS = Duration.ofSeconds(1).toNanos();
    private static final ArraySet<String> IGNORE_VIEW_NAME_LIST = new ArraySet<>();
    static int sHighPerceptionViewCount = 0;
    final ArraySet<String> mIgnoreViewNameList = new ArraySet<>();
    private final LongSparseArray<ListenerInfo> mViewListenerList = new LongSparseArray<>(5);
    private final LongSparseArray<String> mIgnoredViewList = new LongSparseArray<>();
    private float mLastSlidingDistance = 0.0f;
    private float mLastDirtyProportion = 1.0f;
    private boolean mIsDirtyCollectorEnabled = false;

    static {
        IGNORE_VIEW_NAME_LIST.add("WebView");
        IGNORE_VIEW_NAME_LIST.add("WebContentView");
        IGNORE_VIEW_NAME_LIST.add("FlutterView");
    }

    private enum TransformationState {
        kNone(0),
        kVertical(1),
        kHorizontal(2),
        kAnimation(3);

        private static final TransformationState[] VALUES = values();
        private final int value;

        TransformationState(int value) {
            this.value = value;
        }

        public static TransformationState fromValue(int value) {
            for (TransformationState state : VALUES) {
                if (state.value == value) {
                    return state;
                }
            }
            VLog.w(HwuiTrackingInfo.TAG, "No enum constant for value: " + value);
            return kNone;
        }
    }

    public HwuiTrackingInfo(VivoViewRootImplImpl viewRoot, MotionTrackingManager manager) {
        this.mViewRootImpl = viewRoot;
        this.mMotionManager = manager;
        this.mIgnoreViewNameList.addAll((ArraySet<? extends String>) IGNORE_VIEW_NAME_LIST);
        setDirtyCollectorEnabled(true);
    }

    private boolean isModeEnabled(int mode) {
        return this.mMotionManager.isModeEnabled(mode);
    }

    static final class ListenerInfo {
        long listenerMinTime;
        long listenerTimeout;
        int noneStateCount;
        long startTime;
        final WeakReference<View> view;
        RectF motionRect = new RectF();
        TransformationState state = TransformationState.kNone;

        ListenerInfo(View view, long startTime, long minTime, long timeout) {
            this.view = new WeakReference<>(view);
            this.startTime = startTime > 0 ? startTime : System.nanoTime();
            this.listenerMinTime = minTime > 0 ? minTime : HwuiTrackingInfo.MIN_LISTENER_TIME_NANOS;
            this.listenerTimeout = timeout > 0 ? timeout : MotionTrackingManager.MOTION_EVENT_TIME_OUT_NANOS;
            this.noneStateCount = 0;
            view.getRenderNode().changeTrackingState(true);
        }

        void update(long startTime, long minTime, long timeout) {
            this.startTime = startTime > 0 ? startTime : System.nanoTime();
            this.listenerMinTime = minTime > 0 ? minTime : HwuiTrackingInfo.MIN_LISTENER_TIME_NANOS;
            this.listenerTimeout = timeout > 0 ? timeout : MotionTrackingManager.MOTION_EVENT_TIME_OUT_NANOS;
        }

        void release() {
            View view = this.view != null ? this.view.get() : null;
            if (view != null) {
                view.getRenderNode().changeTrackingState(false);
            }
        }

        public String toString() {
            View view = this.view != null ? this.view.get() : null;
            if (view == null) {
                return "";
            }
            boolean isScrollable = false;
            if (view.getVivoViewInstance() instanceof VivoViewImpl) {
                VivoViewImpl vivoView = (VivoViewImpl) view.getVivoViewInstance();
                isScrollable = vivoView.getFlags(3) == 1;
            }
            return String.format("id=%d %s size=[%d, %d] %s{%s}%s", Long.valueOf(view.getUniqueDrawingId()), view.getClass().getName(), Integer.valueOf(view.getWidth()), Integer.valueOf(view.getHeight()), this.state, this.motionRect.toString(), isScrollable ? "" : " non-scrollable");
        }
    }

    private boolean isIgnoreThisTracking(View view) {
        String className = view.getClass().getSimpleName();
        Iterator<String> it = this.mIgnoreViewNameList.iterator();
        while (it.hasNext()) {
            String name = it.next();
            if (className.contains(name)) {
                addIgnoreView(view);
                return true;
            }
        }
        return false;
    }

    public void addListenerForWindow() {
        long minAnimationTime = Duration.ofMillis(200L).toNanos();
        long maxAnimationTime = Duration.ofSeconds(2L).toNanos();
        addListenerForView(this.mViewRootImpl.getViewRootImpl().getView(), 0L, minAnimationTime, maxAnimationTime);
    }

    public void addListenerForView(View view) {
        addListenerForView(view, 0L);
    }

    public void addListenerForView(View view, long startTime) {
        addListenerForView(view, startTime, 0L, 0L);
    }

    public void addListenerForView(View view, long startTime, long minTime, long timeout) {
        if (!isModeEnabled(1) || isIgnoreThisTracking(view)) {
            return;
        }
        synchronized (this) {
            long viewId = view.getUniqueDrawingId();
            if (this.mViewListenerList.indexOfKey(viewId) >= 0) {
                ListenerInfo info = this.mViewListenerList.get(viewId);
                info.update(startTime, minTime, timeout);
            } else {
                removeEldestListener();
                ListenerInfo info2 = new ListenerInfo(view, startTime, minTime, timeout);
                this.mViewListenerList.put(viewId, info2);
            }
        }
    }

    private void removeEldestListener() {
        synchronized (this) {
            if (this.mViewListenerList.size() >= 5) {
                int eldestIndex = 0;
                long eldestTime = this.mViewListenerList.valueAt(0).startTime;
                for (int i = 1; i < this.mViewListenerList.size(); i++) {
                    long startTime = this.mViewListenerList.valueAt(i).startTime;
                    if (startTime < eldestTime) {
                        eldestTime = startTime;
                        eldestIndex = i;
                    }
                }
                removeListener(eldestIndex);
            }
        }
    }

    public void removeListener(View view) {
        long viewId = view.getUniqueDrawingId();
        removeListener(viewId);
    }

    public void removeListener(int index) {
        if (index < 0 || index >= this.mViewListenerList.size()) {
            return;
        }
        long viewId = this.mViewListenerList.keyAt(index);
        removeListener(viewId);
    }

    public void removeListener(long key) {
        synchronized (this) {
            ListenerInfo info = this.mViewListenerList.get(key);
            if (info != null) {
                info.release();
            }
            this.mViewListenerList.delete(key);
        }
    }

    public void removeAllListener() {
        synchronized (this) {
            for (int i = 0; i < this.mViewListenerList.size(); i++) {
                removeListener(i);
            }
        }
    }

    public void updateFrameState() {
        if (!this.mMotionManager.isMainThread()) {
            return;
        }
        updateViewListenerInfo();
        updateDirtyInfo();
    }

    public float getDirtyTotalArea() {
        ThreadedRenderer renderer;
        ViewRootImpl viewRoot = this.mViewRootImpl.getViewRootImpl();
        View rootView = viewRoot.getView();
        if (rootView == null || (renderer = rootView.getThreadedRenderer()) == null) {
            return 0.0f;
        }
        return renderer.getDirtyTotalArea();
    }

    public void updateDirtyInfo() {
        if (!isModeEnabled(8) || !this.mMotionManager.isMainThread()) {
            return;
        }
        float proportion = 1.0f;
        if (this.mIsDirtyCollectorEnabled && sHighPerceptionViewCount <= 0) {
            float totalArea = getDirtyTotalArea();
            if (totalArea > 0.0f) {
                ViewRootImpl viewRoot = this.mViewRootImpl.getViewRootImpl();
                int windowSize = viewRoot.getWidth() * viewRoot.getHeight();
                int efficientSize = Math.min(windowSize, MotionTrackingManager.sDisplaySize);
                proportion = (efficientSize <= 0 || totalArea >= ((float) efficientSize)) ? 1.0f : totalArea / efficientSize;
            }
        }
        this.mMotionManager.updateDirtyProportion(proportion);
        this.mLastDirtyProportion = proportion;
    }

    public void setDirtyCollectorEnabled(boolean enabled) {
        FrameRatePolicyManager.Policy policy;
        ThreadedRenderer renderer;
        boolean enabled2 = enabled & (sHighPerceptionViewCount <= 0);
        if (this.mIsDirtyCollectorEnabled == enabled2 || !isModeEnabled(8) || (policy = FrameRatePolicyManager.getInstance().getPolicy()) == null || (policy.flags & 512) != 0) {
            return;
        }
        ViewRootImpl viewRoot = this.mViewRootImpl.getViewRootImpl();
        View rootView = viewRoot.getView();
        if (rootView != null && (renderer = rootView.getThreadedRenderer()) != null) {
            this.mIsDirtyCollectorEnabled = renderer.setDirtyCollectorEnabled(enabled2);
        }
    }

    public static void updateHighPeptViewCount(boolean status) {
        if (status) {
            sHighPerceptionViewCount++;
        } else if (sHighPerceptionViewCount > 0) {
            sHighPerceptionViewCount--;
        }
    }

    static class DistanceInfo {
        float eff = 0.0f;
        float win = 0.0f;
        float inv = 0.0f;

        DistanceInfo() {
        }
    }

    public void updateViewListenerInfo() {
        char c;
        int effViewCount;
        View view;
        char c2 = 1;
        if (!isModeEnabled(1) || this.mViewListenerList.size() == 0) {
            return;
        }
        synchronized (this) {
            DistanceInfo distInfo = new DistanceInfo();
            RectF effRect = new RectF();
            int effViewCount2 = 0;
            int i = this.mViewListenerList.size() - 1;
            while (i >= 0) {
                long key = this.mViewListenerList.keyAt(i);
                ListenerInfo info = this.mViewListenerList.valueAt(i);
                long now = System.nanoTime();
                if (now - info.startTime > info.listenerTimeout) {
                    removeListener(key);
                    c = c2;
                } else {
                    View view2 = info.view != null ? info.view.get() : null;
                    if (view2 == null) {
                        removeListener(key);
                        c = c2;
                    } else if (view2.getVisibility() != 0 || !view2.isAttachedToWindow()) {
                        View view3 = view2;
                        c = 1;
                        if (this.mViewListenerList.size() > 1 && !MotionTrackingManager.isBigEnoughView(this.mViewRootImpl.getViewRootImpl(), view3, 0.7f)) {
                            removeListener(key);
                        }
                    } else {
                        float[] outInfo = new float[8];
                        if (!view2.getRenderNode().getTransformationBounds(outInfo, 8)) {
                            c = c2;
                        } else {
                            if (!(view2.getParent() instanceof ViewGroup)) {
                                effViewCount = effViewCount2;
                            } else {
                                effViewCount = effViewCount2 + 1;
                            }
                            info.state = TransformationState.fromValue((int) outInfo[0]);
                            info.motionRect.set(outInfo[c2], outInfo[2], outInfo[3], outInfo[4]);
                            int tWidth = (int) outInfo[5];
                            int tHeight = (int) outInfo[6];
                            int maxEffDistance = (int) outInfo[7];
                            if (info.state == TransformationState.kNone || tWidth == 0 || tHeight == 0) {
                                int i2 = info.noneStateCount + 1;
                                info.noneStateCount = i2;
                                if (i2 > 3 && now - info.startTime > info.listenerMinTime) {
                                    removeListener(key);
                                }
                                effViewCount2 = effViewCount;
                                c = 1;
                            } else {
                                info.noneStateCount = 0;
                                switch (info.state.ordinal()) {
                                    case 1:
                                        view = view2;
                                        float distance = Math.abs(info.motionRect.top);
                                        calculateEffDistance(view, distInfo, distance, info.state, maxEffDistance);
                                        break;
                                    case 2:
                                        float distance2 = Math.abs(info.motionRect.left);
                                        view = view2;
                                        calculateEffDistance(view2, distInfo, distance2, info.state, maxEffDistance);
                                        break;
                                    case 3:
                                        ViewRootImpl viewRoot = this.mViewRootImpl.getViewRootImpl();
                                        int windowSize = viewRoot.getWidth() * viewRoot.getHeight();
                                        int viewSize = tWidth * tHeight;
                                        if (!MotionTrackingManager.isBigEnoughView(windowSize, viewSize, 0.25f)) {
                                            view = view2;
                                            break;
                                        } else {
                                            effRect.set(calculateMaxDiffRect(info.motionRect, effRect));
                                            view = view2;
                                            break;
                                        }
                                    default:
                                        view = view2;
                                        break;
                                }
                                if (view.getVivoViewInstance() instanceof VivoViewImpl) {
                                    VivoViewImpl vivoView = (VivoViewImpl) view.getVivoViewInstance();
                                    vivoView.setFlags(1, 3);
                                }
                                if (this.mMotionManager.isDebug()) {
                                    Trace.traceBegin(8L, String.format("%s: %s{%s}, duration=%d", view.getClass().getName(), info.state, info.motionRect.toString(), Long.valueOf(MotionTrackingManager.sFrameInfo.get().currDurationNanos)));
                                    Trace.traceEnd(8L);
                                }
                                effViewCount2 = effViewCount;
                                c = 1;
                            }
                        }
                    }
                }
                i--;
                c2 = c;
            }
            if (effViewCount2 != 0 || this.mIgnoredViewList.size() == 0) {
                if (distInfo.eff != 0.0f) {
                    updateSlidingVelocity(distInfo.eff);
                } else if (distInfo.win != 0.0f) {
                    updateSlidingVelocity(distInfo.win);
                } else if (!MotionTrackingManager.isEmptyRectF(effRect)) {
                    this.mMotionManager.updateAnimationDiffRect(effRect);
                }
            }
        }
    }

    private void calculateEffDistance(View view, DistanceInfo distInfo, float currDistance, TransformationState state, int maxDistance) {
        float maxEffDistance = MotionTrackingManager.sScreenHeight * 0.8f;
        if (maxDistance != 0) {
            maxEffDistance = Math.min(maxEffDistance, maxDistance);
        }
        if (view.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) view.getParent();
            if (currDistance < Math.min(maxEffDistance, state == TransformationState.kVertical ? parent.getHeight() : parent.getWidth())) {
                distInfo.eff = Math.max(currDistance, distInfo.eff);
                return;
            }
        } else {
            ViewRootImpl viewRoot = this.mViewRootImpl.getViewRootImpl();
            if (currDistance < Math.min(maxEffDistance, state == TransformationState.kVertical ? viewRoot.getHeight() : viewRoot.getWidth())) {
                distInfo.win = Math.max(currDistance, distInfo.win);
                return;
            }
        }
        distInfo.inv = currDistance;
    }

    private RectF calculateMaxDiffRect(RectF currRect, RectF effRect) {
        if (MotionTrackingManager.isEmptyRectF(effRect) || Math.abs(currRect.left) + Math.abs(currRect.top) + Math.abs(currRect.right) + Math.abs(currRect.bottom) > Math.abs(effRect.left) + Math.abs(effRect.top) + Math.abs(effRect.right) + Math.abs(effRect.bottom)) {
            effRect.set(currRect);
        }
        return effRect;
    }

    private void updateSlidingVelocity(float distance) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        MotionTrackingManager.FrameInfo info = MotionTrackingManager.sFrameInfo.get();
        this.mLastSlidingDistance = distance;
        long frameDuration = info.currDurationNanos;
        float velocity = frameDuration > 0 ? distance / (frameDuration / 1.0E9f) : 0.0f;
        this.mMotionManager.addVelocityIfNeeded(velocity, (int) distance, 1);
    }

    public void releaseView(View view) {
        synchronized (this) {
            long viewId = view.getUniqueDrawingId();
            this.mIgnoredViewList.delete(viewId);
        }
    }

    private void addIgnoreView(View view) {
        synchronized (this) {
            long viewId = view.getUniqueDrawingId();
            if (this.mIgnoredViewList.indexOfKey(viewId) < 0) {
                this.mIgnoredViewList.put(viewId, view.getClass().getName());
            }
        }
    }

    public String toString() {
        StringBuilder buffer = new StringBuilder("");
        synchronized (this) {
            buffer.append(String.format(" dirtyCollector=%s dirtyProportion=%.3f\n", Boolean.valueOf(this.mIsDirtyCollectorEnabled), Float.valueOf(this.mLastDirtyProportion)));
            if (this.mViewListenerList.size() != 0) {
                buffer.append(" #ListenerViewList:\n");
                for (int i = 0; i < this.mViewListenerList.size(); i++) {
                    this.mViewListenerList.keyAt(i);
                    ListenerInfo info = this.mViewListenerList.valueAt(i);
                    View view = info.view != null ? info.view.get() : null;
                    if (view != null) {
                        buffer.append(String.format("   %s\n", info.toString()));
                    }
                }
            }
            if (this.mIgnoredViewList.size() != 0) {
                buffer.append(" #IgnoredViewList:\n");
                for (int i2 = 0; i2 < this.mIgnoredViewList.size(); i2++) {
                    buffer.append(String.format("   id=%d %s\n", Long.valueOf(this.mIgnoredViewList.keyAt(i2)), this.mIgnoredViewList.valueAt(i2)));
                }
            }
        }
        return buffer.toString();
    }
}
