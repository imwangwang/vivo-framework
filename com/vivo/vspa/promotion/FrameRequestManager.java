package com.vivo.vspa.promotion;

import android.app.ActivityThread;
import android.graphics.FrameInfo;
import android.os.Trace;
import android.telephony.VivoDisconnectCause;
import android.util.Pair;
import android.view.InputEvent;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.ViewRootImpl;
import android.view.VivoViewRootImplImpl;
import com.vivo.common.utils.VLog;
import com.vivo.vspa.promotion.FrameRateArbitrator;
import com.vivo.vspa.promotion.FrameRatePolicyManager;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;

/* loaded from: classes.dex */
public class FrameRequestManager {
    private static final int MAX_ANIMATION_DURATION = 3000;
    private static final int MAX_DIRTY_AREA_SAMPLE_COUNT = 4;
    private static final int MAX_FLING_VELOCITY_SAMPLE_COUNT = 3;
    public static final int MAX_INPUT_EXPIRED_DURATION = 2000;
    private static final int MAX_SCROLL_VELOCITY_SAMPLE_COUNT = 4;
    private static final int MIN_VELOCITY_REASONABLE_VALUE = 6;
    public static final String SLIDE_WINDOW_PREFIX_NAME = "SideSlideGestureBar-";
    private static final String TAG = "PromotionApp";
    private MotionTrackingManager mMotionTrackingManager;
    private VivoViewRootImplImpl mTarget;
    private final PromotionManager mPromotionManager = PromotionManager.getInstance();
    private boolean mMotionEventDown = false;
    private int mMotionEventHandle = 0;
    private int mKeyEventHandle = 0;
    private boolean mIgnoreInput = false;
    private final LinkedHashMap<Object, Integer> mAnimationObjs = new LinkedHashMap<>();
    private final LinkedHashMap<Integer, Object> mAnimationHandles = new LinkedHashMap<>();
    private int mFlingHandle = 0;
    private int mScrollHandle = 0;
    private int mScrollFps = 0;
    private float mScrollVelocity = 0.0f;
    private boolean mScrollVelocityUpdated = false;
    private final ArrayList<Float> mScrollVelocityList = new ArrayList<>();
    private long mFlingStartTimeMillis = 0;
    private int mFlingExpiredMillis = 0;
    private int mDirtyHandle = 0;
    private int mDirtyFps = 0;
    private int mMinDirtyCount = 0;
    private final ArrayList<Float> mDirtyProportionList = new ArrayList<>();
    private boolean mDirtyProportionUpdated = false;
    private int mBelowEyeLimitCount = 0;
    private boolean mHasAppMoving = false;
    private RequestCallbackProxy mCallbackProxy = new RequestCallbackProxy(new WeakReference(this));

    public FrameRequestManager(VivoViewRootImplImpl owner) {
        this.mTarget = owner;
        this.mMotionTrackingManager = new MotionTrackingManager(owner);
    }

    public boolean isIgnoreInput(String title) {
        return title.startsWith(SLIDE_WINDOW_PREFIX_NAME);
    }

    public void onRequestUpdate(int handle, FrameRateRequest request) {
        int reqFps;
        if (handle == 0) {
            return;
        }
        if (handle != this.mFlingHandle && handle != this.mScrollHandle) {
            if (handle == this.mDirtyHandle && (reqFps = calculateFpsForDirtyArea()) > 0) {
                request.reqFps = reqFps;
                return;
            }
            return;
        }
        request.reqFps = calculateScrollFps(request.frameType == 11);
    }

    public void onRequestReleased(int handle, FrameRateRequest request) {
        switch (request.frameType) {
            case 2:
                this.mDirtyHandle = 0;
                break;
            case 5:
                if (handle == this.mMotionEventHandle) {
                    this.mMotionEventHandle = 0;
                } else if (handle == this.mKeyEventHandle) {
                    this.mKeyEventHandle = 0;
                }
                this.mMotionTrackingManager.getHwuiModeIntf().setDirtyCollectorEnabled(true);
                break;
            case 10:
                this.mScrollHandle = 0;
                break;
            case 11:
                this.mFlingHandle = 0;
                break;
            case 12:
                Object anim = this.mAnimationHandles.get(Integer.valueOf(handle));
                if (anim != null && this.mAnimationObjs.containsKey(anim)) {
                    int h = this.mAnimationObjs.get(anim).intValue();
                    if (h == handle) {
                        this.mAnimationHandles.remove(Integer.valueOf(handle));
                        this.mAnimationObjs.remove(anim);
                        break;
                    }
                }
                break;
        }
    }

    public void onFlingStatusChanged(boolean status) {
        onFlingStatusChanged(status, false);
    }

    public void onFlingStatusChanged(boolean status, boolean releaseInputRequest) {
        if (status) {
            FrameRatePolicyManager.Policy policy = FrameRatePolicyManager.getInstance().getPolicy();
            if (policy != null) {
                if ((policy.flags & 8) == 0) {
                    this.mBelowEyeLimitCount = 0;
                    int reqFps = calculateScrollFps(true);
                    if (this.mFlingHandle == 0) {
                        this.mFlingHandle = this.mPromotionManager.acquire(this.mTarget, null, reqFps, 11, 0, 0, 3000, this.mCallbackProxy, this.mCallbackProxy);
                    } else {
                        this.mPromotionManager.update(this.mFlingHandle, reqFps, -1, -1, -1, 3000);
                    }
                    this.mFlingStartTimeMillis = System.currentTimeMillis();
                } else {
                    onMotionEventActive(true, true);
                }
            }
            Trace.asyncTraceBegin(8L, "Fling", System.identityHashCode(this.mTarget));
            if (this.mPromotionManager.isDebug()) {
                VLog.d("PromotionApp", String.format("startFling %s handle=%d", this.mTarget.getTitle(), Integer.valueOf(this.mFlingHandle)));
                return;
            }
            return;
        }
        this.mScrollVelocityList.clear();
        if (this.mFlingHandle != 0 && (releaseInputRequest || !updateFlingHandleIfNeeded())) {
            this.mPromotionManager.release(this.mFlingHandle);
            this.mFlingHandle = 0;
            releaseInputActiveRequest();
        }
        this.mFlingExpiredMillis = 0;
        Trace.asyncTraceEnd(8L, "Fling", System.identityHashCode(this.mTarget));
        if (this.mPromotionManager.isDebug()) {
            VLog.d("PromotionApp", String.format("stopFling %s handle=%d", this.mTarget.getTitle(), Integer.valueOf(this.mFlingHandle)));
        }
    }

    public boolean updateFlingHandleIfNeeded() {
        FrameRatePolicyManager.Policy policy = FrameRatePolicyManager.getInstance().getPolicy();
        if (policy != null) {
            int idleFps = ((Integer) policy.range.first).intValue();
            if (this.mScrollFps > idleFps) {
                long duration = System.currentTimeMillis() - this.mFlingStartTimeMillis;
                int expiredTime = this.mFlingExpiredMillis != 0 ? this.mFlingExpiredMillis : policy.inputExpired;
                int remainingTime = expiredTime - ((int) duration);
                if (this.mFlingHandle != 0 && remainingTime > 0) {
                    this.mPromotionManager.update(this.mFlingHandle, this.mScrollFps, -1, -1, -1, remainingTime);
                    releaseInputActiveRequest();
                    if (this.mPromotionManager.isDebug()) {
                        Trace.traceBegin(8L, String.format("Fling continue: remainingTime=%dms fps=%dHz", Integer.valueOf(remainingTime), Integer.valueOf(this.mScrollFps)));
                        Trace.traceEnd(8L);
                        return true;
                    }
                    return true;
                }
                return false;
            }
            return false;
        }
        return false;
    }

    public void onScrollStatusChanged(boolean status) {
        if (!status) {
            this.mPromotionManager.release(this.mScrollHandle);
            this.mScrollHandle = 0;
            onFlingExpiredRequest();
            Trace.asyncTraceEnd(8L, "Scroll", System.identityHashCode(this));
            if (this.mPromotionManager.isDebug()) {
                VLog.d("PromotionApp", String.format("stopScroll %s handle=%d", this.mTarget.getTitle(), Integer.valueOf(this.mScrollHandle)));
                return;
            }
            return;
        }
        FrameRatePolicyManager.Policy policy = FrameRatePolicyManager.getInstance().getPolicy();
        if (policy != null && (policy.flags & 16) == 0 && this.mScrollHandle == 0) {
            int reqFps = calculateScrollFps(false);
            this.mScrollHandle = this.mPromotionManager.acquire(this.mTarget, null, reqFps, 10, 0, 0, 0, this.mCallbackProxy, this.mCallbackProxy);
        }
        Trace.asyncTraceBegin(8L, "Scroll", System.identityHashCode(this));
        if (this.mPromotionManager.isDebug()) {
            VLog.d("PromotionApp", String.format("startScroll %s handle=%d", this.mTarget.getTitle(), Integer.valueOf(this.mScrollHandle)));
        }
    }

    public void onFlingExpiredRequest() {
        FrameRatePolicyManager.Policy policy = FrameRatePolicyManager.getInstance().getPolicy();
        if (policy != null && !this.mScrollVelocityList.isEmpty()) {
            int timeout = policy.inputExpired;
            float endVelocity = this.mScrollVelocityList.get(this.mScrollVelocityList.size() - 1).floatValue();
            ArrayList<Pair<Float, Integer>> values = policy.flingExpiredValues;
            int i = 0;
            while (true) {
                if (i >= values.size()) {
                    break;
                }
                if (endVelocity < ((Float) values.get(i).first).floatValue()) {
                    i++;
                } else {
                    timeout = ((Integer) values.get(i).second).intValue();
                    break;
                }
            }
            int i2 = policy.inputExpired;
            if (timeout != i2) {
                releaseInputActiveRequest();
                onInputActive(timeout);
            }
            this.mFlingExpiredMillis = timeout;
        }
    }

    public void updateDirtyProportion(float proportion) {
        if (ActivityThread.isSystem()) {
            return;
        }
        if (proportion >= 1.0d) {
            this.mDirtyProportionList.clear();
        }
        this.mDirtyProportionList.add(Float.valueOf(proportion));
        if (this.mDirtyProportionList.size() > 4) {
            this.mDirtyProportionList.remove(0);
        }
        this.mDirtyProportionUpdated = true;
        if (this.mDirtyHandle == 0) {
            int reqFps = calculateFpsForDirtyArea();
            onUIInactiveStatusChanged(reqFps > 0, reqFps);
        }
    }

    public int calculateFpsForDirtyArea() {
        if (this.mDirtyProportionUpdated) {
            float averageProportion = calculateAverage(this.mDirtyProportionList);
            this.mDirtyFps = getFpsByDirtyArea(averageProportion);
            this.mDirtyProportionUpdated = false;
        }
        return this.mDirtyFps;
    }

    public int getFpsByDirtyArea(float proportion) {
        int frameRate = this.mDirtyFps;
        FrameRatePolicyManager.Policy policy = FrameRatePolicyManager.getInstance().getPolicy();
        if (policy != null && (policy.flags & 512) == 0) {
            int currFps = this.mPromotionManager.getFrameRate();
            int idleFps = ((Integer) policy.range.first).intValue();
            ArrayList<Pair<Float, Integer>> values = policy.dirtyValues;
            if (currFps <= idleFps && values.size() > 0) {
                float maxRange = ((Float) values.get(0).first).floatValue();
                float lastRange = maxRange;
                for (int i = 0; i < values.size(); i++) {
                    if (proportion >= ((Float) values.get(i).first).floatValue()) {
                        int size = this.mDirtyProportionList.size();
                        if (size < 2) {
                            return ((Integer) values.get(i).second).intValue();
                        }
                        float currProportion = this.mDirtyProportionList.get(size - 1).floatValue();
                        float lastProportion = this.mDirtyProportionList.get(size - 2).floatValue();
                        int needFps = ((Integer) values.get(i).second).intValue();
                        if (currProportion < maxRange) {
                            this.mMinDirtyCount++;
                        } else {
                            this.mMinDirtyCount = 0;
                        }
                        if (needFps > this.mDirtyFps && lastProportion >= ((Float) values.get(i).first).floatValue()) {
                            return needFps;
                        }
                        if (needFps < this.mDirtyFps && lastProportion < lastRange && this.mMinDirtyCount > 3) {
                            return needFps;
                        }
                        return frameRate;
                    }
                    lastRange = ((Float) values.get(i).first).floatValue();
                }
                return frameRate;
            }
            return frameRate;
        }
        return frameRate;
    }

    public void onUIInactiveStatusChanged(boolean status, int reqFps) {
        if (status && reqFps != 0) {
            if (this.mDirtyHandle == 0) {
                this.mDirtyHandle = this.mPromotionManager.acquire(this.mTarget, null, reqFps, 2, 0, 0, 0, this.mCallbackProxy, this.mCallbackProxy);
                return;
            } else {
                this.mPromotionManager.update(this.mDirtyHandle, reqFps, -1, -1, -1, 0);
                return;
            }
        }
        if (this.mDirtyHandle != 0) {
            this.mPromotionManager.release(this.mDirtyHandle);
            this.mDirtyHandle = 0;
        }
    }

    public void releaseInputActiveRequest() {
        if (this.mMotionEventHandle != 0) {
            this.mPromotionManager.release(this.mMotionEventHandle);
            this.mMotionEventHandle = 0;
        }
        if (this.mKeyEventHandle != 0) {
            this.mPromotionManager.release(this.mKeyEventHandle);
            this.mKeyEventHandle = 0;
        }
    }

    public void onMotionEventActive(boolean acquire, boolean timeout) {
        FrameRatePolicyManager.Policy policy = FrameRatePolicyManager.getInstance().getPolicy();
        if (policy == null) {
            return;
        }
        int duration = 0;
        if (timeout) {
            duration = policy != null ? policy.inputExpired : 2000;
        }
        if (acquire && this.mMotionEventHandle == 0) {
            if ((policy.flags & 4) != 0) {
                return;
            }
            this.mMotionEventHandle = this.mPromotionManager.acquire(PromotionManager.REQUEST_TARGET_ALL, "MotionEvent", 1000, 5, 0, 0, duration, this.mCallbackProxy, null);
            this.mPromotionManager.updateNextVSyncRate();
            return;
        }
        if (this.mMotionEventHandle > 0) {
            this.mPromotionManager.update(this.mMotionEventHandle, -1, -1, -1, -1, duration);
        }
    }

    public void onInputActive() {
        onInputActive(0);
    }

    public void onInputActive(int duration) {
        FrameRatePolicyManager.Policy policy = FrameRatePolicyManager.getInstance().getPolicy();
        if (policy == null || (policy.flags & 4) != 0) {
            return;
        }
        if (this.mKeyEventHandle == 0) {
            if (duration <= 0) {
                duration = policy.inputExpired;
            }
            this.mKeyEventHandle = this.mPromotionManager.acquire(PromotionManager.REQUEST_TARGET_ALL, "KeyEvent", 1000, 5, 0, 0, duration, this.mCallbackProxy, null);
            return;
        }
        this.mPromotionManager.update(this.mKeyEventHandle, -1, -1, -1, -1, policy.inputExpired);
    }

    public void onAnimationStatusChanged(boolean status, Object anim, int width, int height) {
        if (this.mPromotionManager.isEnabled() && this.mPromotionManager.isMainThread()) {
            if (status) {
                if (!isBigEnough(width, height)) {
                    if (this.mPromotionManager.isDebug()) {
                        VLog.d("PromotionApp", String.format("ignoreAnimation %s for size too small width=%d height=%d", this.mTarget.getTitle(), Integer.valueOf(width), Integer.valueOf(height)));
                        return;
                    }
                    return;
                } else {
                    if (!this.mAnimationObjs.containsKey(anim)) {
                        int handle = this.mPromotionManager.acquire(this.mTarget, null, 0, 12, 0, 0, 3000, this.mCallbackProxy, this.mCallbackProxy);
                        this.mAnimationObjs.put(anim, Integer.valueOf(handle));
                        this.mAnimationHandles.put(Integer.valueOf(handle), anim);
                        Trace.asyncTraceBegin(8L, "Animation&ObjectAnimator", handle);
                        if (this.mPromotionManager.isDebug()) {
                            VLog.d("PromotionApp", String.format("startAnimation %s handle=%d", this.mTarget.getTitle(), Integer.valueOf(handle)));
                        }
                        this.mMotionTrackingManager.getHwuiModeIntf().setDirtyCollectorEnabled(false);
                        return;
                    }
                    return;
                }
            }
            if (this.mAnimationObjs.containsKey(anim)) {
                int handle2 = this.mAnimationObjs.get(anim).intValue();
                this.mAnimationObjs.remove(anim);
                this.mAnimationHandles.remove(Integer.valueOf(handle2));
                this.mPromotionManager.release(handle2);
                Trace.asyncTraceEnd(8L, "Animation&ObjectAnimator", handle2);
                if (this.mPromotionManager.isDebug()) {
                    VLog.d("PromotionApp", String.format("stopAnimation %s handle=%d", this.mTarget.getTitle(), Integer.valueOf(handle2)));
                }
            }
        }
    }

    public void onDisplayStateChanged(int displayState) {
        if (displayState == 2 && !this.mIgnoreInput && this.mTarget.isVisible()) {
            onInputActive(VivoDisconnectCause.CAUSE_MOVED_PERMANENTLY);
        }
    }

    public void onWindowAdded() {
        this.mPromotionManager.onWindowAdded(this.mTarget);
        this.mMotionTrackingManager.initialize();
        this.mIgnoreInput = isIgnoreInput(this.mTarget.getTitle().toString());
        if (!this.mIgnoreInput && this.mTarget.isVisible()) {
            onInputActive(1000);
        }
    }

    public void onFocusChanged(boolean hasFocus) {
        this.mPromotionManager.onFocusChanged(this.mTarget, hasFocus);
        DataCollector.getInstance().onFocusChanged(this.mTarget.getTitle(), hasFocus);
    }

    public void onWindowVisibilityChanged(boolean visible) {
        DataCollector.getInstance().onWindowVisibilityChanged(this.mTarget.getTitle(), visible);
        this.mMotionTrackingManager.onWindowVisibilityChanged(visible);
        if (!visible) {
            setPromotionAppMoving(false);
        }
    }

    public void pauseActivityBegin() {
        this.mMotionTrackingManager.setMotionEnd();
    }

    public void onPolicyChanged(FrameRatePolicyManager.Policy policy) {
    }

    public void onDetachedFromWindow() {
        if (this.mMotionEventHandle > 0 && this.mMotionEventDown) {
            this.mMotionEventDown = false;
            onMotionEventActive(false, true);
        }
        this.mMotionTrackingManager.release();
        this.mPromotionManager.release(this.mScrollHandle);
        this.mPromotionManager.release(this.mFlingHandle);
        onUIInactiveStatusChanged(false, 0);
        this.mPromotionManager.onDetachedFromWindow(this.mTarget);
        setPromotionAppMoving(false);
    }

    public void updateFrameRateLineInfo(FrameInfo frameInfo) {
        this.mPromotionManager.updateFrameRateLineInfo(this.mTarget, frameInfo);
        if (this.mPromotionManager.isMainThread()) {
            DataCollector.getInstance().onUpdateFrameInfo(this.mTarget.getTitle(), frameInfo.frameInfo);
        }
    }

    public MotionTrackingManager getMotionTrackingManager() {
        return this.mMotionTrackingManager;
    }

    public void setPromotionAppMoving(boolean moving) {
        if (this.mHasAppMoving != moving) {
            this.mPromotionManager.setPromotionAppMoving(moving);
        }
        this.mHasAppMoving = moving;
    }

    public void onInputEvent(InputEvent event) {
        if (!this.mPromotionManager.isEnabled() || this.mIgnoreInput) {
            return;
        }
        if (!this.mPromotionManager.isMainThread()) {
            setPromotionAppMoving(true);
            return;
        }
        if (this.mFlingHandle != 0) {
            this.mPromotionManager.release(this.mFlingHandle);
            this.mFlingHandle = 0;
        }
        onUIInactiveStatusChanged(false, 0);
        this.mDirtyProportionList.clear();
        if (event instanceof MotionEvent) {
            MotionEvent motionEvent = (MotionEvent) event;
            int action = motionEvent.getActionMasked();
            boolean isDown = this.mMotionEventDown;
            switch (action) {
                case 0:
                    this.mScrollFps = 0;
                    this.mScrollVelocityUpdated = false;
                    this.mScrollVelocityList.clear();
                    this.mScrollVelocity = 0.0f;
                    this.mMotionEventDown = true;
                    break;
                case 1:
                case 3:
                    this.mMotionEventDown = false;
                    break;
            }
            if (isDown != this.mMotionEventDown) {
                onMotionEventActive(!isDown, true ^ this.mMotionEventDown);
                return;
            }
            return;
        }
        if (event instanceof KeyEvent) {
            KeyEvent keyEvent = (KeyEvent) event;
            int action2 = keyEvent.getAction();
            switch (action2) {
                case 0:
                case 1:
                    onInputActive();
                    break;
            }
        }
    }

    private int calculateScrollFps(boolean fling) {
        if (this.mScrollVelocityUpdated) {
            float lastVelocity = this.mScrollVelocity;
            this.mScrollVelocity = calculateAverage(this.mScrollVelocityList);
            this.mScrollFps = getScorllFpsByVelocity(this.mScrollVelocity, lastVelocity, this.mScrollFps, fling);
            this.mScrollVelocityUpdated = false;
        }
        return this.mScrollFps;
    }

    private int getScorllFpsByVelocity(float targetVelocity, float lastVelocity, int lastFps, boolean fling) {
        FrameRatePolicyManager.Policy policy = FrameRatePolicyManager.getInstance().getPolicy();
        if (policy == null) {
            return 120;
        }
        if ((fling || (policy.flags & 256) != 0) && ((Integer) policy.eyeLimited.first).intValue() != 0 && targetVelocity >= ((Integer) policy.eyeLimited.first).intValue() && this.mBelowEyeLimitCount < 3) {
            return ((Integer) policy.eyeLimited.second).intValue();
        }
        ArrayList<Pair<Float, Integer>> values = fling ? policy.flingValues : policy.scrollValues;
        int i = 0;
        while (i < values.size()) {
            if (targetVelocity < ((Float) values.get(i).first).floatValue()) {
                i++;
            } else {
                int currFrameRate = ((Integer) values.get(i).second).intValue();
                if (currFrameRate < lastFps && lastVelocity - targetVelocity < 6.0f) {
                    float criticalVelocity = i > 0 ? ((Float) values.get(i - 1).first).floatValue() : Float.MAX_VALUE;
                    float average = (lastVelocity + targetVelocity) / 2.0f;
                    if (Math.abs(average - criticalVelocity) < 3.0f) {
                        return lastFps;
                    }
                }
                return currFrameRate;
            }
        }
        return ((Integer) policy.range.second).intValue();
    }

    public void addScrollVelocity(boolean fling, float velocity) {
        if (velocity != 0.0f) {
            Trace.traceBegin(8L, "addVelocity=" + velocity);
            this.mScrollVelocityUpdated = true;
            int size = this.mScrollVelocityList.size();
            if (size > 0 && velocity - this.mScrollVelocityList.get(size - 1).floatValue() > 3.0f) {
                this.mScrollVelocityList.clear();
            }
            this.mScrollVelocityList.add(Float.valueOf(velocity));
            int count = fling ? 3 : 4;
            if (this.mScrollVelocityList.size() > count) {
                this.mScrollVelocityList.remove(0);
            }
            FrameRatePolicyManager.Policy policy = FrameRatePolicyManager.getInstance().getPolicy();
            if (policy != null && velocity < ((Integer) policy.eyeLimited.first).intValue()) {
                this.mBelowEyeLimitCount++;
            }
            Trace.traceEnd(8L);
        }
    }

    public boolean isBigEnough(int width, int height) {
        ViewRootImpl viewRoot = this.mTarget.getViewRootImpl();
        if (viewRoot.getWidth() <= 1000 && viewRoot.getHeight() <= 1000) {
            return false;
        }
        int windowSize = viewRoot.getWidth() * viewRoot.getHeight();
        int viewSize = width * height;
        return windowSize > 0 && ((float) viewSize) / ((float) windowSize) > 0.25f;
    }

    private static float calculateAverage(ArrayList<Float> list) {
        float total = 0.0f;
        int count = 0;
        Iterator<Float> it = list.iterator();
        while (it.hasNext()) {
            float value = it.next().floatValue();
            total += value;
            count++;
        }
        if (count == 0) {
            return 0.0f;
        }
        return total / count;
    }

    private static class RequestCallbackProxy implements FrameRateArbitrator.RequestUpdateCallback, FrameRateArbitrator.RequestReleaseCallback {
        private WeakReference<FrameRequestManager> mManager;

        public RequestCallbackProxy(WeakReference<FrameRequestManager> ref) {
            this.mManager = ref;
        }

        @Override // com.vivo.vspa.promotion.FrameRateArbitrator.RequestReleaseCallback
        public void onRequestReleased(int handle, FrameRateRequest request) {
            FrameRequestManager mng = this.mManager.get();
            if (mng != null) {
                mng.onRequestReleased(handle, request);
            }
        }

        @Override // com.vivo.vspa.promotion.FrameRateArbitrator.RequestUpdateCallback
        public void onRequestUpdate(int handle, FrameRateRequest request) {
            FrameRequestManager mng = this.mManager.get();
            if (mng != null) {
                mng.onRequestUpdate(handle, request);
            }
        }
    }
}
