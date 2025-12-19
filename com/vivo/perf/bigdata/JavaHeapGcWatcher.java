package com.vivo.perf.bigdata;

import android.net.LocalSocket;
import android.net.LocalSocketAddress;
import android.os.SystemProperties;
import android.util.FtFeature;
import com.vivo.common.utils.VLog;
import com.vivo.vcodetransbase.utils.IoUtils;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import dalvik.system.VMRuntime;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/* loaded from: classes.dex */
public class JavaHeapGcWatcher {
    private static final long BACKGROUND_THRESHOLD = 33554432;
    private static final boolean ENABLE_DYNAMICUTILIZATION;
    private static final long MAX_REPORT_INTERVAL = 120000000000L;
    private static final int MAX_REPORT_TIMES = 3;
    private static final int MAX_RETRY_TIMES = 5;
    private static final String RMS_GC_LISTEN = "rms_gc_listen";
    private static final String TAG = "JavaHeapGcWatcher";
    private static final long TASK_DELAY = 10000000;
    private static boolean mDebugLogStatus;
    private static float mOldUtilization;
    private static boolean mProcessState;
    public static JavaHeapGcWatcher sInstance;
    private static volatile int sReportTimes;
    static WeakReference<GcWatcher> sGcWatcher = new WeakReference<>(new GcWatcher());
    static Runnable sGCWatcher = null;
    private long mLastReportTime = 0;
    private long mLastReportSize = 0;
    private int mRetryTimes = 0;
    private long REREPORT_STEP = 2097152;
    private LocalSocket mSocket = null;
    private ExecutorService mExecutor = Executors.newSingleThreadExecutor();

    static {
        ENABLE_DYNAMICUTILIZATION = "yes".equals(SystemProperties.get("ro.vivo.product.overseas", "no")) && FtFeature.isFeatureSupport("vivo.software.dynamicutilization");
        mOldUtilization = 0.75f;
        mProcessState = false;
        mDebugLogStatus = SystemProperties.getBoolean("persist.sys.heapdut.debug", false);
        sReportTimes = 0;
    }

    public static JavaHeapGcWatcher getInstance() {
        if (sInstance == null) {
            synchronized (JavaHeapGcWatcher.class) {
                if (sInstance == null) {
                    sInstance = new JavaHeapGcWatcher();
                }
            }
        }
        return sInstance;
    }

    static final class GcWatcher {
        GcWatcher() {
        }

        protected void finalize() throws Throwable {
            if (JavaHeapGcWatcher.sGCWatcher != null) {
                JavaHeapGcWatcher.sGCWatcher.run();
            }
            JavaHeapGcWatcher.sGcWatcher = new WeakReference<>(new GcWatcher());
        }
    }

    public static void addGcWatcher(Runnable watcher) {
        sGCWatcher = watcher;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dynamicUtilization(long totalMemory, long maxMemory) throws NoSuchMethodException, SecurityException {
        if (!ENABLE_DYNAMICUTILIZATION) {
            if (mDebugLogStatus) {
                VLog.d(TAG, "dynamicUtilization not open");
                return;
            }
            return;
        }
        try {
            boolean isHugeHeap = totalMemory > (3 * maxMemory) / 4;
            boolean isSmallHeap = totalMemory < BACKGROUND_THRESHOLD;
            float newUtilization = 0.75f;
            if ((mProcessState && isHugeHeap) || (!mProcessState && !isSmallHeap)) {
                float memorySize = (totalMemory / 1024) / 1024;
                newUtilization = memorySize / (8.0f + memorySize);
            } else if (mProcessState && !isHugeHeap) {
                newUtilization = 0.5f;
            } else if (!mProcessState && isSmallHeap) {
                newUtilization = 0.75f;
            }
            if (newUtilization != mOldUtilization && newUtilization >= 0.5f && newUtilization <= 0.99f) {
                mOldUtilization = newUtilization;
                VMRuntime vmRuntime = VMRuntime.getRuntime();
                Class<?> debugClass = vmRuntime.getClass();
                Method method = debugClass.getDeclaredMethod("setTargetHeapUtilization", Float.TYPE);
                newUtilization = ((Float) method.invoke(vmRuntime, Float.valueOf(newUtilization))).floatValue();
            }
            if (mDebugLogStatus) {
                VLog.d(TAG, "dynamicUtilization debug:   processState=" + mProcessState + " totalMemory=" + totalMemory + " maxMemory=" + maxMemory + " newUtilization=" + mOldUtilization + " oldUtilization=" + newUtilization);
            }
        } catch (Exception e) {
            VLog.e(TAG, "dynamicUtilization error :", e);
        }
    }

    public void updateProcessState(boolean state) {
        mProcessState = state;
    }

    public void dealGC() {
        this.mExecutor.submit(new Runnable() { // from class: com.vivo.perf.bigdata.JavaHeapGcWatcher.1
            @Override // java.lang.Runnable
            public void run() throws Exception {
                try {
                    Runtime runtime = Runtime.getRuntime();
                    long maxMemory = runtime.maxMemory();
                    long currentUsed = runtime.totalMemory() - runtime.freeMemory();
                    JavaHeapGcWatcher.this.dynamicUtilization(runtime.totalMemory(), maxMemory);
                    long performTime = System.nanoTime() + JavaHeapGcWatcher.TASK_DELAY;
                    if (currentUsed <= (3 * maxMemory) / 4 || ((JavaHeapGcWatcher.this.mLastReportTime != 0 && performTime - JavaHeapGcWatcher.this.mLastReportTime <= JavaHeapGcWatcher.MAX_REPORT_INTERVAL && currentUsed <= JavaHeapGcWatcher.this.REREPORT_STEP + JavaHeapGcWatcher.this.mLastReportSize) || JavaHeapGcWatcher.this.mRetryTimes >= 5)) {
                        if (JavaHeapGcWatcher.sReportTimes >= 3) {
                            return;
                        }
                        if (JavaHeapGcWatcher.this.mLastReportTime != 0 && performTime - JavaHeapGcWatcher.this.mLastReportTime <= JavaHeapGcWatcher.MAX_REPORT_INTERVAL) {
                            return;
                        }
                    }
                    JavaHeapGcWatcher.this.mLastReportTime = performTime;
                    JavaHeapGcWatcher.this.mLastReportSize = currentUsed;
                    if (JavaHeapGcWatcher.sReportTimes < 3) {
                        JavaHeapGcWatcher.sReportTimes++;
                    }
                    JavaHeapGcWatcher.this.doReport(currentUsed, maxMemory);
                } catch (Exception e) {
                    VLog.e(JavaHeapGcWatcher.TAG, "error :", e);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doReport(long currentUsed, long maxMemory) throws Exception {
        OutputStream os = null;
        try {
            try {
                this.mSocket = new LocalSocket(2);
                LocalSocketAddress address = new LocalSocketAddress(RMS_GC_LISTEN, LocalSocketAddress.Namespace.ABSTRACT);
                this.mSocket.connect(address);
                this.mSocket.setSoTimeout(DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS);
                String gcData = currentUsed + " " + maxMemory;
                if (this.mSocket.isConnected()) {
                    os = this.mSocket.getOutputStream();
                    os.write(gcData.getBytes());
                    os.flush();
                    this.mRetryTimes = 0;
                } else {
                    this.mRetryTimes++;
                }
            } catch (Exception e) {
                this.mRetryTimes++;
                VLog.e(TAG, "doReport error :", e);
            }
        } finally {
            closeLocalSocket(this.mSocket, os);
        }
    }

    private static void closeLocalSocket(LocalSocket sock, OutputStream os) throws Exception {
        IoUtils.closeQuietly(TAG, sock);
        IoUtils.closeQuietly(TAG, os);
    }
}
