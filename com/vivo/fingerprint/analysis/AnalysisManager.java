package com.vivo.fingerprint.analysis;

import android.os.Binder;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SharedMemory;
import android.os.SystemClock;
import android.system.ErrnoException;
import com.vivo.common.utils.VLog;
import com.vivo.fingerprint.analysis.IAnalysisEventCallback;
import com.vivo.fingerprint.analysis.IAnalysisLogCallback;
import com.vivo.fingerprint.analysis.IAnalysisService;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;

/* loaded from: classes.dex */
public class AnalysisManager {
    public static final int LOG_TYPE_ANR_BACKTRACE = 4;
    public static final int LOG_TYPE_FINGERPRINT_SERVICE = 2;
    public static final int LOG_TYPE_FRAMEWORK_SERVICE = 3;
    public static final int LOG_TYPE_KERNEL = 1;
    private static final String TAG = "AnalysisManager";
    public static final int TRACE_TYPE_JAVA = 1;
    public static final int TRACE_TYPE_NATIVE = 2;
    private static AnalysisManager sInstance = null;
    private IAnalysisService mService;
    private IBinder mToken = new Binder();
    private IAnalysisEventCallback mEventCallback = new IAnalysisEventCallback.Stub() { // from class: com.vivo.fingerprint.analysis.AnalysisManager.1
        @Override // com.vivo.fingerprint.analysis.IAnalysisEventCallback
        public void onSessionFinished(AnalysisSession session) {
            EventCallback eventCallback = (EventCallback) AnalysisManager.this.mEventCallbackMap.get(session.name);
            if (eventCallback != null) {
                eventCallback.onSessionFinished(session);
            }
        }

        @Override // com.vivo.fingerprint.analysis.IAnalysisEventCallback
        public void onSessionEvent(int action, String sessionName, String eventName, int flags) {
            EventCallback eventCallback = (EventCallback) AnalysisManager.this.mEventCallbackMap.get(sessionName);
            if (eventCallback != null) {
                eventCallback.onSessionEvent(action, sessionName, eventName, flags);
            }
        }
    };
    private HashMap<String, EventCallback> mEventCallbackMap = new HashMap<>();

    @Retention(RetentionPolicy.SOURCE)
    public @interface LogType {
    }

    public static AnalysisManager get() {
        if (sInstance == null) {
            sInstance = new AnalysisManager();
        }
        sInstance.checkService();
        return sInstance;
    }

    private AnalysisManager() {
    }

    private boolean checkService() {
        IBinder binder;
        if (this.mService == null && (binder = ServiceManager.checkService("analysis")) != null) {
            this.mService = IAnalysisService.Stub.asInterface(binder);
        }
        return this.mService != null;
    }

    public boolean isAvailable() {
        return this.mService != null;
    }

    public static void trace(String name) {
        trace(name, null);
    }

    public static void stub(String name) {
        stub(name, null);
    }

    public static void trace(String name, String value) {
        stub(name, value);
    }

    public static void stub(String name, String value) {
        if (sInstance == null) {
            get();
        }
        sInstance.stub(name, value, null);
    }

    public void stub(String name, String value, String target) {
        checkService();
        if (this.mService != null) {
            try {
                long timeStamp = SystemClock.elapsedRealtimeNanos();
                this.mService.insertStubAsync(timeStamp, name, value, target);
                return;
            } catch (RemoteException e) {
                this.mService = null;
                VLog.e(TAG, "insertStub failed:", e);
                return;
            }
        }
        VLog.w(TAG, "stub(): Service not connected!");
    }

    public void registerEventCallback(String name, EventCallback callback) {
        checkService();
        if (this.mService != null) {
            try {
                this.mService.registerEventCallback(this.mToken, name, this.mEventCallback);
                this.mEventCallbackMap.put(name, callback);
            } catch (RemoteException e) {
                this.mService = null;
                VLog.e(TAG, "registerCallback failed:", e);
            }
        }
    }

    public void unregisterEventCallback(String name) {
        this.mEventCallbackMap.remove(name);
        checkService();
        if (this.mService != null) {
            try {
                this.mService.unregisterEventCallback(this.mToken, name);
            } catch (RemoteException e) {
                this.mService = null;
                VLog.e(TAG, "unregisterCallback failed:", e);
            }
        }
    }

    public void registerSession(String name, String xmlData, int flags) {
        checkService();
        if (this.mService != null) {
            try {
                this.mService.registerSession(this.mToken, name, xmlData, flags);
            } catch (RemoteException e) {
                VLog.e(TAG, "registerSession failed:", e);
            }
        }
    }

    public void unregisterSession(String name) {
        checkService();
        if (this.mService != null) {
            try {
                this.mService.unregisterSession(name);
            } catch (RemoteException e) {
                VLog.e(TAG, "unregisterSession failed:", e);
            }
        }
    }

    public void setSessionEnabled(String name, boolean enabled) {
        checkService();
        if (this.mService != null) {
            try {
                this.mService.setSessionEnabled(name, enabled);
            } catch (RemoteException e) {
                VLog.e(TAG, "setSessionEnabled failed:", e);
            }
        }
    }

    public boolean isSessionExist(String name) {
        checkService();
        if (this.mService != null) {
            try {
                return this.mService.isSessionExist(name);
            } catch (RemoteException e) {
                VLog.e(TAG, "isSessionExist failed:", e);
                return false;
            }
        }
        return false;
    }

    public boolean isSessionEnabled(String name) {
        checkService();
        if (this.mService != null) {
            try {
                return this.mService.isSessionEnabled(name);
            } catch (RemoteException e) {
                VLog.e(TAG, "isSessionEnabled failed:", e);
                return false;
            }
        }
        return false;
    }

    public boolean captureKernelLog(LogCallback callback) {
        if (callback == null) {
            return false;
        }
        return captureKernelLog(new CallbackConverter(callback));
    }

    public boolean captureKernelLog(IAnalysisLogCallback callback) {
        checkService();
        if (this.mService != null) {
            try {
                return this.mService.captureLogAsync(1, callback);
            } catch (RemoteException e) {
                this.mService = null;
                VLog.e(TAG, "captureKernelLog failed:", e);
                return false;
            }
        }
        return false;
    }

    public SharedMemory captureKernelLog() {
        checkService();
        if (this.mService != null) {
            try {
                return this.mService.captureLog(1);
            } catch (RemoteException e) {
                this.mService = null;
                VLog.e(TAG, "captureKernelLog failed:", e);
            }
        }
        return null;
    }

    public byte[] captureLog(int type) {
        checkService();
        if (this.mService != null) {
            try {
                SharedMemory sm = this.mService.captureLog(type);
                return readSharedMemory(sm, true);
            } catch (RemoteException e) {
                this.mService = null;
                VLog.e(TAG, "captureLog failed:", e);
            }
        }
        return null;
    }

    public SharedMemory capture(int type) {
        checkService();
        if (this.mService != null) {
            try {
                return this.mService.captureLog(type);
            } catch (RemoteException e) {
                this.mService = null;
                VLog.e(TAG, "capture failed:", e);
            }
        }
        return null;
    }

    public boolean captureFingerprintServiceLog(LogCallback callback) {
        if (callback == null) {
            return false;
        }
        return captureFingerprintServiceLog(new CallbackConverter(callback));
    }

    public boolean captureFingerprintServiceLog(IAnalysisLogCallback callback) {
        checkService();
        if (this.mService != null) {
            try {
                return this.mService.captureLogAsync(2, callback);
            } catch (RemoteException e) {
                this.mService = null;
                VLog.e(TAG, "captureKernelLog failed:", e);
                return false;
            }
        }
        return false;
    }

    public SharedMemory captureFingerprintServiceLog() {
        checkService();
        if (this.mService != null) {
            try {
                return this.mService.captureLog(2);
            } catch (RemoteException e) {
                this.mService = null;
                VLog.e(TAG, "captureKernelLog failed:", e);
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static byte[] readSharedMemory(SharedMemory sm, boolean release) {
        if (sm == null) {
            return null;
        }
        byte[] data = new byte[sm.getSize()];
        try {
            try {
                ByteBuffer bb = sm.mapReadOnly();
                bb.get(data);
                if (release) {
                    sm.close();
                }
                return data;
            } catch (ErrnoException e) {
                VLog.e(TAG, "readSharedMemory failed:", e);
                if (release) {
                    sm.close();
                }
                return null;
            }
        } catch (Throwable th) {
            if (release) {
                sm.close();
            }
            throw th;
        }
    }

    public String dumpStackTraces(int type, int pid, int timeoutSeconds, String dir, String file) {
        checkService();
        if (this.mService != null) {
            try {
                return this.mService.dumpStackTraces(type, pid, timeoutSeconds, dir, file);
            } catch (RemoteException e) {
                this.mService = null;
                VLog.e(TAG, "dumpStackTraces failed:", e);
            }
        }
        return null;
    }

    public SharedMemory dumpStackTracesAsSharedMemory(int type, int pid, int timeoutSeconds) {
        checkService();
        if (this.mService != null) {
            try {
                return this.mService.dumpStackTracesAsSharedMemory(type, pid, timeoutSeconds);
            } catch (RemoteException e) {
                this.mService = null;
                VLog.e(TAG, "dumpStackTracesAsSharedMemory failed:", e);
            }
        }
        return null;
    }

    public interface EventCallback {
        void onSessionFinished(AnalysisSession analysisSession);

        default void onSessionEvent(int action, String sessionName, String eventName, int flags) {
        }
    }

    public interface LogCallback {
        default void onLogString(String log, int type, int flags) {
        }

        default boolean onLogData(byte[] data, int type, int flags) {
            return false;
        }
    }

    private static class CallbackConverter extends IAnalysisLogCallback.Stub {
        private LogCallback mLogCallback;

        CallbackConverter(LogCallback callback) {
            this.mLogCallback = callback;
        }

        @Override // com.vivo.fingerprint.analysis.IAnalysisLogCallback
        public void onLogCapture(SharedMemory snapshot, int type, int flags) {
            byte[] data = AnalysisManager.readSharedMemory(snapshot, true);
            if (!this.mLogCallback.onLogData(data, type, flags)) {
                String log = data != null ? new String(data, StandardCharsets.UTF_8) : null;
                this.mLogCallback.onLogString(log, type, flags);
            }
        }
    }
}
