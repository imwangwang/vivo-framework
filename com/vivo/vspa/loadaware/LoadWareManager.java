package com.vivo.vspa.loadaware;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.graphics.HardwareRenderer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Process;
import android.text.TextUtils;
import android.util.LongSparseLongArray;
import android.util.SparseArray;
import android.view.DisplayEventReceiver;
import android.view.ViewRootImpl;
import com.android.internal.os.PerfThread;
import com.vivo.common.utils.VLog;
import com.vivo.framework.vperf.VivoScrollOptimizer;
import com.vivo.vspa.loadaware.config.PolicyConfig;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class LoadWareManager implements Handler.Callback {
    private static final int ROUTE_ID_DO_FRAME_END = 1;
    private static final int ROUTE_ID_DRAW_FRAMES_EDN = 2;
    private static final int ROUTE_ID_VSYNC_BEGIN = 0;
    public static final String START_REASON_CONSECUTIVE_FRAME = "ConsecutiveFrame";
    public static final String START_REASON_MULTI_WINDOW_VIDEO = "multiWindowVideo";
    private static final String TAG = "VSPA[LoadWareManager]";
    private static boolean isInit;
    private static Handler sMainHandler;
    private static Thread sMainThread;
    private static int sMyPid;
    private static Handler sPerfHandler;
    private static final ArrayList<String> sStartReasonLists = new ArrayList<>();
    private static final SparseArray<FrameMonitor> sMonitorList = new SparseArray<>();
    private static final LongSparseLongArray sVSyncRoute = new LongSparseLongArray();
    private static final LongSparseLongArray sDrawCount = new LongSparseLongArray();
    private static final ArrayList<Long> sWaitCheckVSyncId = new ArrayList<>();

    private LoadWareManager() {
        sPerfHandler = PerfThread.getHandler();
    }

    public static LoadWareManager getInstance() {
        return LoadWareManagerInstance.INSTANCE;
    }

    public void initialize(Context context, String processName, ApplicationInfo appInfo, Bundle coreSettings) {
        sMyPid = Process.myPid();
        sMainHandler = new Handler(Looper.getMainLooper());
        sMainThread = Thread.currentThread();
        isInit = true;
    }

    public void startLoadWare(final boolean start, final String reason) {
        if (!isInit || TextUtils.isEmpty(reason)) {
            return;
        }
        if (sMainThread == Thread.currentThread()) {
            lambda$startLoadWare$0(start, reason);
        } else {
            sMainHandler.post(new Runnable() { // from class: com.vivo.vspa.loadaware.LoadWareManager$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$startLoadWare$0(start, reason);
                }
            });
        }
    }

    public void onDetachedFromWindow(final int viewRootImplHash) {
        if (isInit) {
            if (sMainThread == Thread.currentThread()) {
                lambda$onDetachedFromWindow$1(viewRootImplHash);
            } else {
                sMainHandler.post(new Runnable() { // from class: com.vivo.vspa.loadaware.LoadWareManager$$ExternalSyntheticLambda3
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onDetachedFromWindow$1(viewRootImplHash);
                    }
                });
            }
        }
    }

    public void onSlide(boolean start, String activityName, String viewRootTitle) {
        if (!isInit || TextUtils.isEmpty(viewRootTitle) || !PolicyConfig.getPolicySwitchByActivity(activityName, 32)) {
            return;
        }
        lambda$startLoadWare$0(start, "slide-" + activityName + "-" + viewRootTitle);
    }

    public void onVSync(long timestampNanos, DisplayEventReceiver.VsyncEventData vsyncData) {
        if (isDisable(true, true)) {
            return;
        }
        int bufferQuota = -1;
        int size = sMonitorList.size();
        int bufferMargin = -1;
        for (int i = 0; i < size; i++) {
            FrameMonitor frameMonitor = sMonitorList.get(sMonitorList.keyAt(i));
            if (frameMonitor != null) {
                int bufferQuota2 = frameMonitor.getBufferQuota();
                if (bufferQuota != -1) {
                    bufferQuota2 = Math.min(bufferQuota2, bufferQuota);
                }
                bufferQuota = bufferQuota2;
                bufferMargin = bufferMargin == -1 ? Math.max(frameMonitor.getUnAcquiredBufferCount() + VivoScrollOptimizer.adjustBuffNum(), 0) : Math.min(Math.max(frameMonitor.getUnAcquiredBufferCount() + VivoScrollOptimizer.adjustBuffNum(), 0), bufferMargin);
            }
        }
        long j = -1;
        long vsyncId = vsyncData != null ? vsyncData.preferredFrameTimeline().vsyncId : -1L;
        if (vsyncData != null) {
            j = vsyncData.frameInterval;
        }
        long deadline = j;
        monitor(0, bufferQuota, bufferMargin, vsyncId, deadline, -1L);
    }

    public void onDoPreRenderFrameStart(long timestampNanos, DisplayEventReceiver.VsyncEventData vsyncData) {
        if (isDisable(true, true)) {
            return;
        }
        int bufferQuota = -1;
        int size = sMonitorList.size();
        int bufferMargin = -1;
        for (int i = 0; i < size; i++) {
            FrameMonitor frameMonitor = sMonitorList.get(sMonitorList.keyAt(i));
            if (frameMonitor != null) {
                int bufferQuota2 = frameMonitor.getBufferQuota();
                if (bufferQuota != -1) {
                    bufferQuota2 = Math.min(bufferQuota2, bufferQuota);
                }
                bufferQuota = bufferQuota2;
                bufferMargin = bufferMargin == -1 ? Math.max(frameMonitor.getUnAcquiredBufferCount() + VivoScrollOptimizer.adjustBuffNum(), 0) : Math.min(Math.max(frameMonitor.getUnAcquiredBufferCount() + VivoScrollOptimizer.adjustBuffNum(), 0), bufferMargin);
            }
        }
        long j = -1;
        long vsyncId = vsyncData != null ? vsyncData.preferredFrameTimeline().vsyncId : -1L;
        if (vsyncData != null) {
            j = vsyncData.frameInterval;
        }
        long deadline = j;
        monitor(0, bufferQuota, bufferMargin, vsyncId, deadline, 1L);
    }

    public void onRenderDrawBegin(ViewRootImpl viewRootImpl, long vsyncId) {
        if (viewRootImpl == null || isDisable(true, false)) {
            return;
        }
        int hashCode = viewRootImpl.hashCode();
        if (!sMonitorList.contains(hashCode)) {
            FrameMonitor frameMonitor = FrameMonitor.obtain(viewRootImpl);
            if (vsyncId != -999999) {
                frameMonitor.registerCallback();
            }
            sMonitorList.put(hashCode, frameMonitor);
        }
        if (vsyncId != -999999) {
            synchronized (sDrawCount) {
                long count = sDrawCount.get(vsyncId, 0L) + 1;
                sDrawCount.put(vsyncId, count);
            }
        }
    }

    public void doFrameEnd(long startTimestampNanos, DisplayEventReceiver.VsyncEventData vsyncData) {
        if (isDisable(true, true)) {
            return;
        }
        long vsyncId = vsyncData != null ? vsyncData.preferredFrameTimeline().vsyncId : -1L;
        monitor(1, -1, -1, vsyncId, -1L, -1L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: postStartLoadWare, reason: merged with bridge method [inline-methods] */
    public void lambda$startLoadWare$0(boolean start, String reason) {
        if (!start) {
            sStartReasonLists.remove(reason);
        } else if (!sStartReasonLists.contains(reason)) {
            sStartReasonLists.add(reason);
        }
        if (sStartReasonLists.isEmpty()) {
            int size = sMonitorList.size();
            for (int i = 0; i < size; i++) {
                FrameMonitor frameMonitor = sMonitorList.get(sMonitorList.keyAt(i));
                if (frameMonitor != null) {
                    frameMonitor.unRegisterCallback();
                    frameMonitor.recycle();
                }
            }
            sMonitorList.clear();
            synchronized (sVSyncRoute) {
                sVSyncRoute.clear();
            }
            synchronized (sDrawCount) {
                sDrawCount.clear();
            }
            synchronized (sVSyncRoute) {
                sWaitCheckVSyncId.clear();
            }
        }
        if (PolicyConfig.DEBUG) {
            VLog.d(TAG, "postStartLoadWare reasonList:" + sStartReasonLists);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: postDetachedFromWindow, reason: merged with bridge method [inline-methods] */
    public void lambda$onDetachedFromWindow$1(int viewRootImplHash) {
        FrameMonitor frameMonitor = sMonitorList.get(viewRootImplHash);
        if (frameMonitor != null) {
            frameMonitor.unRegisterCallback();
            frameMonitor.recycle();
            sMonitorList.remove(viewRootImplHash);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onDrawFramesEnd(int renderThreadTid, long vsyncId) {
        if (isDisable(false, true)) {
            return;
        }
        synchronized (sDrawCount) {
            int index = sDrawCount.indexOfKey(vsyncId);
            if (index < 0) {
                return;
            }
            long count = sDrawCount.valueAt(index) - 1;
            if (count > 0) {
                sDrawCount.put(vsyncId, count);
                if (PolicyConfig.DEBUG) {
                    VLog.d(TAG, "onDrawFramesEnd skip vsyncId:" + vsyncId + " count:" + count);
                }
            } else {
                sDrawCount.removeAt(index);
                monitor(2, -1, -1, vsyncId, -1L, -1L);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: checkDrawFramesEnd, reason: merged with bridge method [inline-methods] */
    public void lambda$monitor$2(long vsyncId) {
        if (isDisable(false, true)) {
            return;
        }
        synchronized (sDrawCount) {
            int index = sDrawCount.indexOfKey(vsyncId);
            if (index >= 0) {
                return;
            }
            monitor(2, -1, -1, vsyncId, -1L, -1L);
        }
    }

    private boolean isDisable(boolean checkMainThread, boolean checkMonitorList) {
        return !isInit || sStartReasonLists.isEmpty() || (checkMainThread && sMainThread != Thread.currentThread()) || (checkMonitorList && sMonitorList.size() == 0);
    }

    private void monitor(final int routeId, final int bufferQuota, final int bufferMargin, final long vsyncId, final long deadline, final long type) {
        synchronized (sVSyncRoute) {
            int index = sVSyncRoute.indexOfKey(vsyncId);
            if (index >= 0) {
                long route = sVSyncRoute.valueAt(index);
                if (route == 0) {
                    if (routeId == 0) {
                        return;
                    }
                    if (routeId == 2) {
                        if (!sWaitCheckVSyncId.contains(Long.valueOf(vsyncId))) {
                            sWaitCheckVSyncId.add(Long.valueOf(vsyncId));
                        }
                        if (PolicyConfig.DEBUG) {
                            VLog.d(TAG, "drawFramesEnd wait for doFrameEnd vsyncId:" + vsyncId);
                        }
                        return;
                    }
                } else if (route == 1) {
                    if (routeId <= 1) {
                        return;
                    }
                } else if (route == 2) {
                    return;
                }
            } else if (routeId != 0) {
                return;
            }
            if (routeId != 2) {
                sVSyncRoute.put(vsyncId, routeId);
            } else {
                sVSyncRoute.removeAt(index);
            }
            sPerfHandler.post(new Runnable() { // from class: com.vivo.vspa.loadaware.LoadWareManager$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() throws Throwable {
                    this.f$0.lambda$monitor$3(routeId, bufferQuota, bufferMargin, vsyncId, deadline, type);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:54:0x00bf A[Catch: all -> 0x00b6, TRY_LEAVE, TryCatch #8 {all -> 0x00b6, blocks: (B:3:0x0004, B:15:0x005b, B:45:0x009e, B:52:0x00bb, B:54:0x00bf), top: B:80:0x0004 }] */
    /* JADX WARN: Removed duplicated region for block: B:57:0x00ca  */
    /* JADX WARN: Removed duplicated region for block: B:78:0x0104  */
    /* JADX WARN: Removed duplicated region for block: B:85:0x00d0 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public /* synthetic */ void lambda$monitor$3(int r17, int r18, int r19, final long r20, long r22, long r24) throws java.lang.Throwable {
        /*
            Method dump skipped, instructions count: 264
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.vspa.loadaware.LoadWareManager.lambda$monitor$3(int, int, int, long, long, long):void");
    }

    @Override // android.os.Handler.Callback
    public boolean handleMessage(Message msg) {
        return true;
    }

    private static class LoadWareManagerInstance {
        private static final LoadWareManager INSTANCE = new LoadWareManager();

        private LoadWareManagerInstance() {
        }
    }

    private static class FrameMonitor implements HardwareRenderer.FrameMonitorCallback {
        private static final int MAX_POOL_SIZE = 4;
        private static FrameMonitor sPool;
        private static int sPoolSize = 0;
        private ViewRootImpl mViewRootImpl;
        private FrameMonitor next;

        public FrameMonitor(ViewRootImpl viewRootImpl) {
            this.mViewRootImpl = viewRootImpl;
        }

        public static FrameMonitor obtain(ViewRootImpl viewRootImpl) {
            if (sPool != null) {
                FrameMonitor frameMonitor = sPool;
                sPool = frameMonitor.next;
                frameMonitor.next = null;
                frameMonitor.mViewRootImpl = viewRootImpl;
                sPoolSize--;
                return frameMonitor;
            }
            return new FrameMonitor(viewRootImpl);
        }

        public void registerCallback() {
            if (this.mViewRootImpl != null) {
                this.mViewRootImpl.registerFrameMonitorCallback(true, this);
            }
        }

        public void unRegisterCallback() {
            if (this.mViewRootImpl != null) {
                this.mViewRootImpl.registerFrameMonitorCallback(false, this);
            }
        }

        public int getBufferQuota() {
            if (this.mViewRootImpl != null) {
                return this.mViewRootImpl.getBufferQuota();
            }
            return -1;
        }

        public int getUnAcquiredBufferCount() {
            if (this.mViewRootImpl != null) {
                return this.mViewRootImpl.getUnAcquiredBufferCount();
            }
            return -1;
        }

        public void recycle() {
            this.mViewRootImpl = null;
            if (sPoolSize < 4) {
                this.next = sPool;
                sPool = this;
                sPoolSize++;
            }
        }

        public void onFrameMonitor(int routeId, int renderThreadTid, long vsyncId) {
            if (routeId != 0) {
                return;
            }
            LoadWareManager.getInstance().onDrawFramesEnd(renderThreadTid, vsyncId);
        }
    }
}
