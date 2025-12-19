package android.hardware.vivocamera;

import android.content.Context;
import android.hardware.IVivoCameraDeviceCallbacks;
import android.hardware.IVivoCameraDeviceUser;
import android.hardware.IVivoCameraService;
import android.hardware.IVivoReprocessSessionCallbacks;
import android.hardware.IVivoReprocessSessionUser;
import android.hardware.params.VivoCaptureRequest;
import android.hardware.params.VivoReprocessConfigurationSet;
import android.hardware.vivocamera.VivoReprocessSession;
import android.hardware.vivocamera.impl.VivoCameraDeviceImpl;
import android.hardware.vivocamera.impl.VivoReprocessSessionImpl;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.ServiceSpecificException;
import android.os.SystemProperties;
import com.vivo.common.utils.VLog;
import java.util.List;

/* loaded from: classes.dex */
public final class VivoCameraManager {
    private static final int LINK_DEATH_FLAG = 0;
    private static final String TAG = "VivoCameraManager";
    private static final int USE_CALLING_UID = -1;
    private static final VivoCameraManager mVivoCameraManager = new VivoCameraManager();
    private final Object mLock = new Object();

    private VivoCameraManager() {
    }

    public static VivoCameraManager getInstance() {
        return mVivoCameraManager;
    }

    public VivoCameraDevice open(Context context, IVivoCameraDeviceCb callback) throws RemoteException, ServiceSpecificException {
        if (context == null) {
            throw new IllegalArgumentException("context was null");
        }
        synchronized (this.mLock) {
            IVivoCameraService vivoCameraService = VivoCameraManagerGlobal.get().getVivoCameraService();
            if (vivoCameraService == null) {
                VLog.e(TAG, "open fialed, service was null");
                return null;
            }
            VivoCameraDeviceImpl deviceImpl = new VivoCameraDeviceImpl(callback);
            IVivoCameraDeviceCallbacks callbacks = deviceImpl.getCallbacks();
            IVivoCameraDeviceUser vivoCameraUser = vivoCameraService.connectDevice(callbacks, context.getOpPackageName(), -1);
            deviceImpl.setRemoteDevice(vivoCameraUser);
            return deviceImpl;
        }
    }

    public void setValue(int key, int value) throws RemoteException {
        synchronized (this.mLock) {
            IVivoCameraService vivoCameraService = VivoCameraManagerGlobal.get().getVivoCameraService();
            if (vivoCameraService == null) {
                VLog.e(TAG, "set value failed, service was null");
            } else {
                VLog.i(TAG, "set value key = " + key + ", value = " + value);
                vivoCameraService.setValue(key, value);
            }
        }
    }

    public int getInfo(int type) throws RemoteException {
        synchronized (this.mLock) {
            IVivoCameraService vivoCameraService = VivoCameraManagerGlobal.get().getVivoCameraService();
            if (vivoCameraService == null) {
                VLog.e(TAG, "got info failed, service was null, return -1");
                return -1;
            }
            VLog.i(TAG, "get info type = " + type);
            return vivoCameraService.getInfo(type);
        }
    }

    public String getCameraType(long timestamp) throws RemoteException {
        synchronized (this.mLock) {
            IVivoCameraService vivoCameraService = VivoCameraManagerGlobal.get().getVivoCameraService();
            if (vivoCameraService == null) {
                VLog.e(TAG, "got info failed, service was null, return -1");
                return "";
            }
            VLog.i(TAG, "get cameratype = " + timestamp);
            return vivoCameraService.getCameraType(timestamp);
        }
    }

    public String getBackgroundAPPInfo() throws RemoteException {
        synchronized (this.mLock) {
            IVivoCameraService vivoCameraService = VivoCameraManagerGlobal.get().getVivoCameraService();
            if (vivoCameraService == null) {
                VLog.e(TAG, "got info failed, service was null, return null");
                return "";
            }
            return vivoCameraService.getBackgroundAPPInfo();
        }
    }

    public String getBestFaceResult() throws RemoteException {
        synchronized (this.mLock) {
            IVivoCameraService vivoCameraService = VivoCameraManagerGlobal.get().getVivoCameraService();
            if (vivoCameraService == null) {
                VLog.e(TAG, "getBestFaceResult, service was null, return null");
                return null;
            }
            VLog.i(TAG, "getBestFaceResult");
            return vivoCameraService.getBestFaceResult();
        }
    }

    public String getEyeGazeResult() throws RemoteException {
        synchronized (this.mLock) {
            IVivoCameraService vivoCameraService = VivoCameraManagerGlobal.get().getVivoCameraService();
            if (vivoCameraService == null) {
                VLog.e(TAG, "getEyeGazeResult failed, service was null, return null");
                return null;
            }
            VLog.i(TAG, "getEyeGazeResult");
            return vivoCameraService.getEyeGazeResult();
        }
    }

    public String getFatigueResult() throws RemoteException {
        synchronized (this.mLock) {
            IVivoCameraService vivoCameraService = VivoCameraManagerGlobal.get().getVivoCameraService();
            if (vivoCameraService == null) {
                VLog.e(TAG, "getFatigueResult failed, service was null, return null");
                return null;
            }
            VLog.i(TAG, "getFatigueResult");
            return vivoCameraService.getFatigueResult();
        }
    }

    public String getAttentionResult() throws RemoteException {
        synchronized (this.mLock) {
            IVivoCameraService vivoCameraService = VivoCameraManagerGlobal.get().getVivoCameraService();
            if (vivoCameraService == null) {
                VLog.e(TAG, "getAttentionResult failed, service was null, return null");
                return null;
            }
            VLog.i(TAG, "getAttentionResult");
            return vivoCameraService.getAttentionResult();
        }
    }

    public String getDistanceResult() throws RemoteException {
        synchronized (this.mLock) {
            IVivoCameraService vivoCameraService = VivoCameraManagerGlobal.get().getVivoCameraService();
            if (vivoCameraService == null) {
                VLog.e(TAG, "getDistanceResult failed, service was null, return null");
                return null;
            }
            VLog.i(TAG, "getDistanceResult");
            return vivoCameraService.getDistanceResult();
        }
    }

    public VivoReprocessSession createReprocessSession(Context context, String cameraId, VivoReprocessSession.StateCallback stateCallback, List<VivoReprocessConfigurationSet> configs) throws RemoteException {
        VivoReprocessSessionImpl reprocessSessionImpl;
        if (context == null) {
            throw new IllegalArgumentException("context was null");
        }
        synchronized (this.mLock) {
            IVivoCameraService vivoCameraService = VivoCameraManagerGlobal.get().getVivoCameraService();
            if (vivoCameraService == null) {
                throw new IllegalStateException("Create reprocess device failed, service was null");
            }
            reprocessSessionImpl = new VivoReprocessSessionImpl(cameraId, stateCallback);
            IVivoReprocessSessionCallbacks callbacks = reprocessSessionImpl.getCallbacks();
            IVivoReprocessSessionUser vivoReprocessSessionUser = vivoCameraService.createReprocessSession(callbacks, cameraId, context.getOpPackageName(), -1);
            reprocessSessionImpl.setRemoteDevice(vivoReprocessSessionUser);
            reprocessSessionImpl.updateConfigurationSet(configs);
            reprocessSessionImpl.finalizeConfigurations();
            VLog.i(TAG, "create reprocessSession sucessfully, cameraID: " + cameraId);
        }
        return reprocessSessionImpl;
    }

    public int openCamera(int logicalCameraId, VivoCaptureRequest sessionParams) throws RemoteException {
        synchronized (this.mLock) {
            IVivoCameraService vivoCameraService = VivoCameraManagerGlobal.get().getVivoCameraService();
            if (vivoCameraService == null) {
                VLog.e(TAG, "got info failed, service was null, return -1");
                return -1;
            }
            VLog.i(TAG, "open logicalCameraId = " + logicalCameraId);
            return vivoCameraService.openCamera(logicalCameraId, sessionParams.getNativeCopy());
        }
    }

    public int closeCamera(int logicalCameraId) throws RemoteException {
        synchronized (this.mLock) {
            IVivoCameraService vivoCameraService = VivoCameraManagerGlobal.get().getVivoCameraService();
            if (vivoCameraService == null) {
                VLog.e(TAG, "got info failed, service was null, return -1");
                return -1;
            }
            VLog.i(TAG, "close logicalCameraId = " + logicalCameraId);
            return vivoCameraService.closeCamera(logicalCameraId);
        }
    }

    public long getProviderTagid() throws RemoteException {
        synchronized (this.mLock) {
            IVivoCameraService vivoCameraService = VivoCameraManagerGlobal.get().getVivoCameraService();
            if (vivoCameraService == null) {
                VLog.e(TAG, "got info failed, service was null, return -1");
                return -1L;
            }
            return vivoCameraService.getProviderTagid();
        }
    }

    private static final class VivoCameraManagerGlobal implements IBinder.DeathRecipient {
        private static final String TAG = "VivoCameraManagerGlobal";
        private static final String VIVO_CAMERA_SERVICE_BINDER_NAME = "media.vivocamera";
        private static final VivoCameraManagerGlobal gVivoCameraManager = new VivoCameraManagerGlobal();
        public static final boolean sVivoCameraServiceDisabled = SystemProperties.getBoolean("config.disable_vivocameraservice", false);
        private final Object mLock = new Object();
        private IVivoCameraService mVivoCameraService;

        private VivoCameraManagerGlobal() {
        }

        public static VivoCameraManagerGlobal get() {
            return gVivoCameraManager;
        }

        public IVivoCameraService getVivoCameraService() {
            IVivoCameraService iVivoCameraService;
            synchronized (this.mLock) {
                connectVivoCameraServiceLocked();
                if (this.mVivoCameraService == null && !sVivoCameraServiceDisabled) {
                    VLog.e(TAG, "service is unavailable");
                }
                iVivoCameraService = this.mVivoCameraService;
            }
            return iVivoCameraService;
        }

        private void connectVivoCameraServiceLocked() throws RemoteException {
            if (this.mVivoCameraService != null || sVivoCameraServiceDisabled) {
                return;
            }
            VLog.i(TAG, "Connecting to camera service");
            IBinder vivoCameraServiceBinder = ServiceManager.getService(VIVO_CAMERA_SERVICE_BINDER_NAME);
            if (vivoCameraServiceBinder == null) {
                return;
            }
            try {
                vivoCameraServiceBinder.linkToDeath(this, 0);
                IVivoCameraService vivoCameraService = IVivoCameraService.Stub.asInterface(vivoCameraServiceBinder);
                try {
                    this.mVivoCameraService = vivoCameraService;
                } catch (ServiceSpecificException e) {
                    VLog.e(TAG, "Failed to register a camera service listener");
                }
            } catch (RemoteException e2) {
            }
        }

        @Override // android.os.IBinder.DeathRecipient
        public void binderDied() {
            synchronized (this.mLock) {
                if (this.mVivoCameraService != null && this.mVivoCameraService.asBinder() != null) {
                    this.mVivoCameraService.asBinder().unlinkToDeath(this, 0);
                }
                this.mVivoCameraService = null;
                VLog.e(TAG, "binderDied of camera service");
            }
        }
    }
}
