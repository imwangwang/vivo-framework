package com.vivo.vspa.loadaware;

import android.content.pm.ApplicationInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.os.Trace;
import android.text.TextUtils;
import android.util.ArrayMap;
import android.view.View;
import android.view.ViewRootImpl;
import com.android.internal.policy.DecorView;
import com.vivo.common.utils.VLog;
import com.vivo.fingerprint.FingerprintConstants;
import com.vivo.framework.vperf.VivoScrollOptimizer;
import com.vivo.perf.bigdata.SlideBigData;
import com.vivo.vspa.AppBridgeUtils;
import com.vivo.vspa.VspaManager;
import com.vivo.vspa.loadaware.config.PolicyConfig;
import java.lang.reflect.InvocationTargetException;
import java.time.Duration;

/* loaded from: classes.dex */
public class SlideIdentify {
    private static final String BUNDLE_KEY_ACTIVITY_NAME = "activityName";
    private static final String BUNDLE_KEY_DEADLINE = "deadLine";
    private static final String BUNDLE_KEY_HARDWARE_ACCELERATED = "hardwareAccelerated";
    private static final String BUNDLE_KEY_PACKAGE_NAME = "packageName";
    private static final String BUNDLE_KEY_POLICY_SWITCH = "policySwitch";
    private static final String BUNDLE_KEY_PROCESS_NAME = "processName";
    private static final String BUNDLE_KEY_RENDER_THREAD_TID = "renderThreadTid";
    private static final String BUNDLE_KEY_VIEW_NAME = "viewName";
    private static final String BUNDLE_KEY_VIEW_ROOT_TITLE = "viewRootTitle";
    private static final String TAG = "VSPA[SlideIdentify]";
    private static Handler sMainHandler;
    private static Thread sMainThread;
    private static String sMyPackageName;
    private static String sMyProcessName;
    private boolean isInit;
    private boolean mSpecialEnd;
    private static final int FLING_MIN_VELOCITY = SystemProperties.getInt("persist.vivo.qos.slide_velocity", 5);
    private static final ArrayMap<String, SlideRequest> sSlideList = new ArrayMap<>();

    private SlideIdentify() {
    }

    public static SlideIdentify getInstance() {
        return SlideIdentifyInstance.INSTANCE;
    }

    public void initialize(String processName, ApplicationInfo appInfo) {
        sMainThread = Thread.currentThread();
        sMainHandler = new Handler(Looper.getMainLooper());
        sMyProcessName = processName;
        sMyPackageName = appInfo != null ? appInfo.packageName : "";
        SlideBigData.getInstance().initialize(sMyPackageName, sMyProcessName);
        this.isInit = true;
    }

    public void onScrollStatusChanged(boolean start, ViewRootImpl viewRootImpl, View scrollView, long frameIntervalNanos, int lastVelocityMMPerSecond, long firstEventTimeNanos) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        boolean z;
        SlideRequest slideRequest;
        boolean hardwareAccelerated;
        if (this.isInit) {
            String viewRootTitle = viewRootImpl.getTitle().toString();
            DecorView view = viewRootImpl.getView();
            String activityName = view instanceof DecorView ? view.getPhoneWindow().getActivityName() : "";
            if (PolicyConfig.DEBUG) {
                VLog.d(TAG, "onScrollStatusChanged start:" + start + " activityName:" + activityName + " viewRootTitle:" + viewRootTitle + " lastVelocityMMPerSecond:" + lastVelocityMMPerSecond);
            }
            if (sMainThread == Thread.currentThread() && PolicyConfig.getPolicySwitch(PolicyConfig.DEFAULT_POLICY_SWITCH, 1)) {
                if ((!start || PolicyConfig.getPolicySwitchByActivity(activityName, 1)) && !TextUtils.isEmpty(viewRootTitle) && !TextUtils.isEmpty(sMyPackageName)) {
                    if ((!start && !sSlideList.containsKey(viewRootTitle)) || frameIntervalNanos <= 0) {
                        return;
                    }
                    SlideRequest slideRequest2 = sSlideList.get(viewRootTitle);
                    if (slideRequest2 != null) {
                        z = true;
                    } else {
                        z = false;
                    }
                    boolean alreadyRequest = z;
                    if (!alreadyRequest && start) {
                        if ((viewRootImpl.mWindowAttributes.flags & FingerprintConstants.FINGERPRINT_TYPE_COMMON_DOUBLE) != 0) {
                            hardwareAccelerated = true;
                        } else {
                            hardwareAccelerated = false;
                        }
                        slideRequest = SlideRequest.obtain(activityName, viewRootTitle, false, firstEventTimeNanos, hardwareAccelerated, viewRootImpl);
                    } else {
                        slideRequest = slideRequest2;
                    }
                    if (slideRequest != null) {
                        slideRequest.onSlide(start, SystemClock.elapsedRealtimeNanos(), scrollView, frameIntervalNanos, alreadyRequest, lastVelocityMMPerSecond, false);
                    }
                }
            }
        }
    }

    public void onFlingStatusChanged(boolean start, ViewRootImpl viewRootImpl, View scrollView, long frameIntervalNanos, int lastVelocityMMPerSecond, boolean isViewTracking) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        boolean z;
        SlideRequest slideRequest;
        boolean hardwareAccelerated;
        if (this.isInit) {
            String viewRootTitle = viewRootImpl.getTitle().toString();
            DecorView view = viewRootImpl.getView();
            String activityName = view instanceof DecorView ? view.getPhoneWindow().getActivityName() : "";
            if (PolicyConfig.DEBUG) {
                VLog.d(TAG, "onFlingStatusChanged start:" + start + " activityName:" + activityName + " viewRootTitle:" + viewRootTitle + " lastVelocityMMPerSecond:" + lastVelocityMMPerSecond);
            }
            if (sMainThread == Thread.currentThread() && PolicyConfig.getPolicySwitch(PolicyConfig.DEFAULT_POLICY_SWITCH, 1)) {
                if ((!start || PolicyConfig.getPolicySwitchByActivity(activityName, 1)) && !TextUtils.isEmpty(viewRootTitle) && !TextUtils.isEmpty(sMyPackageName)) {
                    if (start || sSlideList.containsKey(viewRootTitle)) {
                        if (!start || sSlideList.containsKey(viewRootTitle) || isViewTracking) {
                            if ((start && lastVelocityMMPerSecond <= FLING_MIN_VELOCITY) || frameIntervalNanos <= 0) {
                                return;
                            }
                            SlideRequest slideRequest2 = sSlideList.get(viewRootTitle);
                            if (slideRequest2 != null) {
                                z = true;
                            } else {
                                z = false;
                            }
                            boolean notifyStart = z;
                            if (!notifyStart && start) {
                                if ((viewRootImpl.mWindowAttributes.flags & FingerprintConstants.FINGERPRINT_TYPE_COMMON_DOUBLE) != 0) {
                                    hardwareAccelerated = true;
                                } else {
                                    hardwareAccelerated = false;
                                }
                                slideRequest = SlideRequest.obtain(activityName, viewRootTitle, true, 0L, hardwareAccelerated, viewRootImpl);
                            } else {
                                slideRequest = slideRequest2;
                            }
                            if (slideRequest != null) {
                                slideRequest.onSlide(start, SystemClock.elapsedRealtimeNanos(), scrollView, frameIntervalNanos, notifyStart, lastVelocityMMPerSecond, true);
                            }
                        }
                    }
                }
            }
        }
    }

    public void refreshSlideView(final String viewRootTitle, final View slideView) {
        if (this.isInit && !TextUtils.isEmpty(viewRootTitle) && slideView != null) {
            if (sMainThread == Thread.currentThread()) {
                SlideRequest slideRequest = sSlideList.get(viewRootTitle);
                if (slideRequest != null) {
                    slideRequest.refreshSlideView(slideView);
                    return;
                }
                return;
            }
            sMainHandler.post(new Runnable() { // from class: com.vivo.vspa.loadaware.SlideIdentify$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    SlideIdentify.lambda$refreshSlideView$0(viewRootTitle, slideView);
                }
            });
        }
    }

    static /* synthetic */ void lambda$refreshSlideView$0(String title, View view) {
        SlideRequest slideRequest = sSlideList.get(title);
        if (slideRequest != null) {
            slideRequest.refreshSlideView(view);
        }
    }

    public void updateSlidingVelocity(final String viewRootTitle, final int velocityMMPerSecond) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (this.isInit && !TextUtils.isEmpty(viewRootTitle)) {
            if (sMainThread == Thread.currentThread()) {
                SlideRequest slideRequest = sSlideList.get(viewRootTitle);
                if (slideRequest != null) {
                    slideRequest.updateSlidingVelocity(velocityMMPerSecond);
                    return;
                }
                return;
            }
            sMainHandler.post(new Runnable() { // from class: com.vivo.vspa.loadaware.SlideIdentify$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
                    SlideIdentify.lambda$updateSlidingVelocity$1(viewRootTitle, velocityMMPerSecond);
                }
            });
        }
    }

    static /* synthetic */ void lambda$updateSlidingVelocity$1(String title, int velocity) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        SlideRequest slideRequest = sSlideList.get(title);
        if (slideRequest != null) {
            slideRequest.updateSlidingVelocity(velocity);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean notifySlideToSystem(boolean begin, String activityName, String viewRootTitle, String viewName, long firstEventTimeNanos, boolean isFling, boolean isMiddleState, boolean hardwareAccelerated, int renderThreadTid, int bufferQuota, boolean specialEnd) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        Bundle bundle = null;
        if (!isMiddleState && !specialEnd) {
            Bundle params = new Bundle();
            params.putString("packageName", sMyPackageName);
            params.putString(BUNDLE_KEY_PROCESS_NAME, sMyProcessName);
            params.putString("activityName", activityName);
            params.putString(BUNDLE_KEY_VIEW_ROOT_TITLE, viewRootTitle);
            params.putString(BUNDLE_KEY_VIEW_NAME, viewName);
            params.putBoolean(BUNDLE_KEY_HARDWARE_ACCELERATED, hardwareAccelerated);
            params.putInt(BUNDLE_KEY_RENDER_THREAD_TID, renderThreadTid);
            bundle = AppBridgeUtils.notifyToSystemService(3001, begin, params, begin ? params : null, !begin);
            if (begin && bundle != null) {
                int deadline = bundle.getInt(BUNDLE_KEY_DEADLINE, -1);
                if (deadline != -1) {
                    PolicyConfig.sActivityDeadline.put(activityName, Integer.valueOf(deadline));
                }
                int policySwitch = bundle.getInt(BUNDLE_KEY_POLICY_SWITCH, PolicyConfig.DEFAULT_POLICY_SWITCH);
                if (policySwitch >= 0) {
                    if (!TextUtils.isEmpty(activityName)) {
                        PolicyConfig.sActivityPolicy.put(activityName, Integer.valueOf(policySwitch));
                    } else {
                        PolicyConfig.DEFAULT_POLICY_SWITCH = policySwitch;
                    }
                    if (!PolicyConfig.getPolicySwitch(policySwitch, 1)) {
                        return false;
                    }
                }
            }
        }
        Bundle bundle2 = bundle;
        notifySlide(begin, activityName, viewRootTitle, viewName, firstEventTimeNanos, isFling, isMiddleState, bufferQuota, specialEnd);
        return isMiddleState || bundle2 != null;
    }

    private void notifySlide(boolean start, String activityName, String viewRootTitle, String viewName, long firstEventTimeNanos, boolean isFling, boolean isMiddleState, int bufferQuota, boolean specialEnd) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        this.mSpecialEnd = specialEnd | this.mSpecialEnd;
        int i = 1;
        int i2 = 3;
        if (start) {
            if (isFling) {
                if (!this.mSpecialEnd) {
                    i2 = 2;
                }
            } else {
                i2 = 1;
            }
        } else if (!specialEnd) {
            i2 = 0;
        }
        int counter = i2;
        if (counter == 0) {
            this.mSpecialEnd = false;
        }
        Trace.traceCounter(8L, "AppSlide-" + viewRootTitle, counter);
        if (PolicyConfig.DEBUG) {
            VLog.d(TAG, "notifySlide start:" + start + " packageName:" + sMyPackageName + " processName:" + sMyProcessName + " activityName:" + activityName + " viewRootTitle:" + viewRootTitle + " viewName:" + viewName + " firstEventTimeNanos:" + firstEventTimeNanos + " isFling:" + isFling + " isMiddleState:" + isMiddleState + " bufferQuota:" + bufferQuota + " counter:" + counter);
        }
        if (isFling) {
            if (VspaManager.getInstance().isHwuiPreRenderOpt()) {
                if (!start) {
                    i = 0;
                }
                VivoScrollOptimizer.setFlingFlag(i);
            }
            if (!specialEnd && PolicyConfig.SUPPORT_LOAD_WARE) {
                LoadWareManager.getInstance().onSlide(start, activityName, viewRootTitle);
            }
        }
        SlideBigData.getInstance().onSlide(start, activityName, viewRootTitle, viewName, firstEventTimeNanos, isFling, isMiddleState, bufferQuota);
    }

    /* JADX INFO: Access modifiers changed from: private */
    static class SlideRequest implements Runnable {
        private static final int FLING_FRAME_SCALE = 8;
        private static final int MAX_POOL_SIZE = 3;
        private static final int SCROLL_WAIT_FLING_FRAME_SCALE = 3;
        private static SlideRequest sPool;
        private String mActivityName;
        private long mFirstEventTimeNanos;
        private boolean mHardwareAccelerated;
        private boolean mIsFling;
        private long mLastSlideTime;
        private int mLastVelocityMMPerSecond;
        private int mRenderThreadTid;
        private long mTargetSlideEndTime;
        private String mViewName;
        private ViewRootImpl mViewRootImpl;
        private String mViewRootTitle;
        private SlideRequest next;
        private static final long MAX_SCROLL_TIME = Duration.ofSeconds(15).toMillis();
        private static final long MAX_FLING_TIME = Duration.ofSeconds(5).toMillis();
        private static int sPoolSize = 0;

        public SlideRequest(String activityName, String viewRootTitle, boolean fling, long firstEventTimeNanos, boolean hardwareAccelerated, ViewRootImpl viewRootImpl) {
            this.mActivityName = TextUtils.isEmpty(activityName) ? "" : activityName;
            this.mViewRootTitle = viewRootTitle;
            this.mViewName = "";
            this.mHardwareAccelerated = hardwareAccelerated;
            this.mViewRootImpl = viewRootImpl;
            this.mRenderThreadTid = viewRootImpl.getRenderThreadTid();
            this.mFirstEventTimeNanos = Math.max(firstEventTimeNanos, 0L);
            this.mIsFling = fling;
            this.mLastVelocityMMPerSecond = -1;
            this.mLastSlideTime = -1L;
            this.mTargetSlideEndTime = -1L;
        }

        public static SlideRequest obtain(String activityName, String viewRootTitle, boolean fling, long firstEventTimeNanos, boolean hardwareAccelerated, ViewRootImpl viewRootImpl) {
            if (sPool == null) {
                return new SlideRequest(activityName, viewRootTitle, fling, firstEventTimeNanos, hardwareAccelerated, viewRootImpl);
            }
            SlideRequest slideRequest = sPool;
            sPool = slideRequest.next;
            slideRequest.next = null;
            slideRequest.mActivityName = TextUtils.isEmpty(activityName) ? "" : activityName;
            slideRequest.mViewRootTitle = viewRootTitle;
            slideRequest.mViewName = "";
            slideRequest.mHardwareAccelerated = hardwareAccelerated;
            slideRequest.mViewRootImpl = viewRootImpl;
            slideRequest.mRenderThreadTid = viewRootImpl.getRenderThreadTid();
            slideRequest.mFirstEventTimeNanos = Math.max(firstEventTimeNanos, 0L);
            slideRequest.mIsFling = fling;
            slideRequest.mLastVelocityMMPerSecond = -1;
            slideRequest.mLastSlideTime = -1L;
            slideRequest.mTargetSlideEndTime = -1L;
            sPoolSize--;
            return slideRequest;
        }

        private void recycle() {
            this.mActivityName = "";
            this.mViewRootTitle = "";
            this.mViewName = "";
            this.mHardwareAccelerated = true;
            this.mViewRootImpl = null;
            this.mRenderThreadTid = -1;
            this.mFirstEventTimeNanos = 0L;
            this.mIsFling = false;
            this.mLastVelocityMMPerSecond = -1;
            this.mLastSlideTime = -1L;
            this.mTargetSlideEndTime = -1L;
            if (sPoolSize < 3) {
                this.next = sPool;
                sPool = this;
                sPoolSize++;
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void onSlide(boolean start, long slideTime, View slideView, long frameIntervalNanos, boolean alreadyRequest, int lastVelocityMMPerSecond, boolean isFling) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
            long slideEndGapMillis;
            boolean z;
            if (PolicyConfig.DEBUG) {
                VLog.d(SlideIdentify.TAG, "onSlide start:" + start + " slideTime:" + slideTime + " isFling:" + isFling);
            }
            if (!start) {
                if (isFling) {
                    slideEndGapMillis = ((8 * frameIntervalNanos) - (slideTime - this.mLastSlideTime)) / 1000000;
                } else if (lastVelocityMMPerSecond > SlideIdentify.FLING_MIN_VELOCITY) {
                    slideEndGapMillis = (3 * frameIntervalNanos) / 1000000;
                } else {
                    slideEndGapMillis = 0;
                }
                if (slideEndGapMillis <= 0) {
                    slideEnd(false);
                    return;
                }
                if (PolicyConfig.DEBUG) {
                    VLog.w(SlideIdentify.TAG, "slideEndGapMillis:" + slideEndGapMillis + " frameIntervalNanos:" + frameIntervalNanos);
                }
                this.mTargetSlideEndTime = SystemClock.uptimeMillis() + slideEndGapMillis;
                SlideIdentify.sMainHandler.removeCallbacks(this);
                SlideIdentify.sMainHandler.postAtTime(this, this.mTargetSlideEndTime);
                return;
            }
            this.mLastSlideTime = slideTime;
            SlideIdentify.sMainHandler.removeCallbacks(this);
            if (!alreadyRequest) {
                if (SlideIdentify.getInstance().notifySlideToSystem(true, this.mActivityName, this.mViewRootTitle, "", this.mFirstEventTimeNanos, isFling, false, this.mHardwareAccelerated, this.mRenderThreadTid, isFling ? this.mViewRootImpl.getBufferQuota() : -1, false)) {
                    SlideIdentify.sSlideList.put(this.mViewRootTitle, this);
                    z = isFling;
                } else {
                    recycle();
                    return;
                }
            } else if (this.mIsFling) {
                z = isFling;
            } else {
                z = isFling;
                if (z) {
                    SlideIdentify.getInstance().notifySlideToSystem(true, this.mActivityName, this.mViewRootTitle, "", this.mFirstEventTimeNanos, true, true, this.mHardwareAccelerated, this.mRenderThreadTid, this.mViewRootImpl.getBufferQuota(), false);
                }
            }
            this.mIsFling = z;
            if (!z) {
                this.mTargetSlideEndTime = SystemClock.uptimeMillis() + MAX_SCROLL_TIME;
            } else {
                this.mLastVelocityMMPerSecond = lastVelocityMMPerSecond;
                this.mTargetSlideEndTime = SystemClock.uptimeMillis() + MAX_FLING_TIME;
            }
            refreshSlideView(slideView);
            SlideIdentify.sMainHandler.postAtTime(this, this.mTargetSlideEndTime);
        }

        public void refreshSlideView(View slideView) {
            if (!this.mIsFling && slideView != null) {
                this.mViewName = slideView.getClass().getName();
                if (PolicyConfig.DEBUG) {
                    VLog.d(SlideIdentify.TAG, "refreshSlideView viewName:" + this.mViewName);
                }
            }
        }

        public void updateSlidingVelocity(int velocityMMPerSecond) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
            if (this.mIsFling) {
                if (PolicyConfig.DEBUG) {
                    VLog.d(SlideIdentify.TAG, "updateSlidingVelocity lastVelocityMMPerSecond:" + this.mLastVelocityMMPerSecond + " velocityMMPerSecond:" + velocityMMPerSecond);
                }
                if (velocityMMPerSecond <= SlideIdentify.FLING_MIN_VELOCITY) {
                    slideEnd(true);
                } else if (this.mLastVelocityMMPerSecond != -1) {
                    int unused = SlideIdentify.FLING_MIN_VELOCITY;
                }
                this.mLastVelocityMMPerSecond = velocityMMPerSecond;
            }
        }

        public void slideEnd(boolean specialEnd) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
            if (!specialEnd) {
                SlideIdentify.sMainHandler.removeCallbacks(this);
            }
            if (!TextUtils.isEmpty(this.mViewRootTitle)) {
                SlideIdentify.getInstance().notifySlideToSystem(false, this.mActivityName, this.mViewRootTitle, this.mViewName, this.mFirstEventTimeNanos, this.mIsFling, false, this.mHardwareAccelerated, this.mRenderThreadTid, this.mViewRootImpl.getBufferQuota(), specialEnd);
                if (!specialEnd) {
                    SlideIdentify.sSlideList.remove(this.mViewRootTitle);
                }
            }
            if (!specialEnd) {
                recycle();
            }
        }

        @Override // java.lang.Runnable
        public void run() throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
            if (this.mTargetSlideEndTime <= SystemClock.uptimeMillis()) {
                if (PolicyConfig.DEBUG) {
                    VLog.d(SlideIdentify.TAG, "onSlide timeout. activityName:" + this.mActivityName + " viewRootTitle:" + this.mViewRootTitle + " viewName:" + this.mViewName);
                }
                slideEnd(false);
            }
        }
    }

    private static class SlideIdentifyInstance {
        private static final SlideIdentify INSTANCE = new SlideIdentify();

        private SlideIdentifyInstance() {
        }
    }
}
