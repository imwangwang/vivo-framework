package com.vivo.aon.core;

import android.content.Context;
import android.os.Binder;
import android.os.CancellationSignal;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.vivo.framework.aon.IAonService;
import com.vivo.framework.aon.IAonServiceCallback;
import java.io.FileDescriptor;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class AonManager {
    private static final String IAON_SERVICE = "vivo_aon_service";
    private static final String TAG = "AonManager";
    private static String mPackageName;
    private static final IBinder mToken = new Binder();
    private static AonManager sInstance;
    private IAonService mAonService;
    private final IAonServiceCallback mAonServiceCallback = new IAonServiceCallback.Stub() { // from class: com.vivo.aon.core.AonManager.1
        @Override // com.vivo.framework.aon.IAonServiceCallback
        public void onAuthentication(int faceCount, int result, int otherMessage) {
            if (AonManager.this.mAuthenticateCallback != null) {
                AonManager.this.mAuthenticateCallback.onAuthenticateResult(faceCount, result, otherMessage);
            }
        }

        @Override // com.vivo.framework.aon.IAonServiceCallback
        public void onEnroll(int result, int otherMessage) {
            if (AonManager.this.mEnrollCallback != null) {
                AonManager.this.mEnrollCallback.onEnroll(result, otherMessage);
            }
        }

        @Override // com.vivo.framework.aon.IAonServiceCallback
        public void onError(int error, int aonStatus) {
            switch (aonStatus) {
                case 1:
                    if (AonManager.this.mAuthenticateCallback != null) {
                        AonManager.this.mAuthenticateCallback.onError(error);
                        return;
                    }
                    return;
                case 2:
                    if (AonManager.this.mGestureCallback != null) {
                        AonManager.this.mGestureCallback.onError(error);
                        return;
                    }
                    return;
                case 8:
                    if (AonManager.this.mGazeCallback != null) {
                        AonManager.this.mGazeCallback.onError(error);
                        return;
                    }
                    return;
                case 16:
                    if (AonManager.this.mPreviewUpdateCallback != null) {
                        AonManager.this.mPreviewUpdateCallback.onError(error);
                        break;
                    }
                    break;
            }
            if (AonManager.this.mEnrollCallback != null) {
                AonManager.this.mEnrollCallback.onError(error);
            }
        }

        @Override // com.vivo.framework.aon.IAonServiceCallback
        public void onGesture(int sGestureState, int dGestureState, int handDetect, int[] handrect, int handProportion, int otherMessage) {
            if (AonManager.this.mGestureCallback != null) {
                AonManager.this.mGestureCallback.onGesture(sGestureState, dGestureState, handDetect, handrect, handProportion, otherMessage);
            }
        }

        @Override // com.vivo.framework.aon.IAonServiceCallback
        public void onGazeDetect(int faceNum, int gazeResult, int otherMessage) {
            if (AonManager.this.mGazeCallback != null) {
                AonManager.this.mGazeCallback.onGazeDetect(faceNum, gazeResult, otherMessage);
            }
        }

        @Override // com.vivo.framework.aon.IAonServiceCallback
        public void onAONFrameUpdate() {
            if (AonManager.this.mPreviewUpdateCallback != null) {
                AonManager.this.mPreviewUpdateCallback.onAONFrameUpdate();
            }
        }
    };
    private AuthenticateCallback mAuthenticateCallback;
    private EnrollmentCallback mEnrollCallback;
    private GazeCallback mGazeCallback;
    private GestureCallback mGestureCallback;
    private AonFrameCallback mPreviewUpdateCallback;
    private UserRemovedCallback mUserRemovedCallback;

    public interface AonFrameCallback {
        void onAONFrameUpdate();

        void onError(int i);
    }

    public interface AuthenticateCallback {
        void onAuthenticateResult(int i, int i2, int i3);

        void onError(int i);
    }

    public interface BiometricsAonConstants {
        public static final int AON_SUCCESS = 0;
        public static final int AON_WORK_FACE = 1;
        public static final int AON_WORK_GAZE = 8;
        public static final int AON_WORK_GESTURE = 2;
        public static final int AON_WORK_PREVIEW = 16;
        public static final int ERROR_AUTHENTICATE_CANCELED = -6;
        public static final int ERROR_CAMERA_OPEN_FAILED = -11;
        public static final int ERROR_CANCELED = -5;
        public static final int ERROR_FACE_NOT_REGISTER = -12;
        public static final int ERROR_GAZE_CANCELED = -8;
        public static final int ERROR_GESTURE_CANCELED = -7;
        public static final int ERROR_HW_NOT_AVAILABLE = -10;
        public static final int HAL_CANCEL_ENROLL = 103;
        public static final int HAL_SAVE_FEATURE = 102;
        public static final int HAL_SET_ACTIVEUSER = 100;
        public static final int HAL_WRITE_DATA = 101;
    }

    public interface EnrollmentCallback {
        void onEnroll(int i, int i2);

        void onError(int i);
    }

    public interface GazeCallback {
        void onError(int i);

        void onGazeDetect(int i, int i2, int i3);
    }

    public interface GestureCallback {
        void onError(int i);

        void onGesture(int i, int i2, int i3, int[] iArr, int i4, int i5);
    }

    public interface UserRemovedCallback {
        void onRemoved();
    }

    private class onAuthenticateCancelListener implements CancellationSignal.OnCancelListener {
        private onAuthenticateCancelListener() {
        }

        @Override // android.os.CancellationSignal.OnCancelListener
        public void onCancel() {
            AonManager.this.cancelAuthenticate();
        }
    }

    private class onEnrollCancelListener implements CancellationSignal.OnCancelListener {
        private onEnrollCancelListener() {
        }

        @Override // android.os.CancellationSignal.OnCancelListener
        public void onCancel() {
            AonManager.this.cancelEnroll();
        }
    }

    private class onRecognizeGestureCancelListener implements CancellationSignal.OnCancelListener {
        private onRecognizeGestureCancelListener() {
        }

        @Override // android.os.CancellationSignal.OnCancelListener
        public void onCancel() {
            AonManager.this.cancelRecognizeGesture();
        }
    }

    private AonManager(Context context) {
        mPackageName = context.getOpPackageName();
    }

    public static AonManager getInstance(Context context) {
        if (sInstance == null) {
            synchronized (AonManager.class) {
                if (sInstance == null) {
                    sInstance = new AonManager(context);
                }
            }
        }
        return sInstance;
    }

    private IAonService getService() {
        IBinder ibinder;
        if (this.mAonService == null && (ibinder = ServiceManager.getService(IAON_SERVICE)) != null) {
            VSlog.d(TAG, "init aon service");
            this.mAonService = IAonService.Stub.asInterface(ibinder);
        }
        return this.mAonService;
    }

    public void recognizeGesture(CancellationSignal cancel, GestureCallback callback, int mode) {
        if (callback == null) {
            VSlog.d(TAG, "GestureCallback should not be null");
            return;
        }
        if (cancel != null) {
            if (cancel.isCanceled()) {
                VSlog.d(TAG, "The recognizeGesture is already canceled by client");
                return;
            }
            cancel.setOnCancelListener(new onRecognizeGestureCancelListener());
        }
        if (getService() != null) {
            try {
                this.mGestureCallback = callback;
                getService().recognizeGesture(mToken, this.mAonServiceCallback, mPackageName, mode);
                return;
            } catch (RemoteException e) {
                VSlog.e(TAG, "Unable to send binder call recognizeGesture", e);
                callback.onError(-10);
                return;
            }
        }
        callback.onError(-10);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cancelRecognizeGesture() {
        if (getService() != null) {
            try {
                getService().stopRecognizeGesture(mToken);
            } catch (RemoteException e) {
                VSlog.e(TAG, "Unable to send binder call cancelRecognizeGesture", e);
                if (this.mGestureCallback != null) {
                    this.mGestureCallback.onError(-10);
                }
            }
        }
        this.mGestureCallback = null;
    }

    public void enroll(EnrollmentCallback callback, int userId, CancellationSignal cancel) {
        if (callback == null) {
            VSlog.d(TAG, "EnrollmentCallback should not be null");
            return;
        }
        if (cancel != null) {
            if (cancel.isCanceled()) {
                VSlog.d(TAG, "The enrollment is already canceled by client");
                return;
            }
            cancel.setOnCancelListener(new onEnrollCancelListener());
        }
        if (getService() != null) {
            try {
                this.mEnrollCallback = callback;
                getService().enroll(userId, this.mAonServiceCallback, mToken, mPackageName);
                return;
            } catch (RemoteException e) {
                VSlog.e(TAG, "Unable to send binder call enroll", e);
                callback.onError(-10);
                return;
            }
        }
        callback.onError(-10);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cancelEnroll() {
        this.mEnrollCallback = null;
        if (getService() != null) {
            try {
                getService().cancelAonEnroll(mToken, mPackageName);
            } catch (RemoteException e) {
                VSlog.e(TAG, "Unable to send binder call cancelEnroll", e);
                if (this.mEnrollCallback != null) {
                    this.mEnrollCallback.onError(-10);
                }
            }
        }
    }

    public void authenticate(CancellationSignal cancel, AuthenticateCallback callback, int userId) {
        if (callback == null) {
            VSlog.d(TAG, "AuthenticateCallback should not be null");
            return;
        }
        if (cancel != null) {
            if (cancel.isCanceled()) {
                VSlog.d(TAG, "The authenticate is already canceled by client");
                return;
            }
            cancel.setOnCancelListener(new onAuthenticateCancelListener());
        }
        if (getService() != null) {
            try {
                this.mAuthenticateCallback = callback;
                getService().aonAuthenticate(mToken, this.mAonServiceCallback, userId, mPackageName);
                return;
            } catch (RemoteException e) {
                VSlog.e(TAG, "Unable to send binder call aonauthenticate", e);
                callback.onError(-10);
                return;
            }
        }
        callback.onError(-10);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cancelAuthenticate() {
        if (getService() != null) {
            try {
                getService().cancelAonAuthenticate(mToken, "");
            } catch (RemoteException e) {
                VSlog.e(TAG, "Unable to send binder call cancelAuthenticate", e);
                if (this.mAuthenticateCallback != null) {
                    this.mAuthenticateCallback.onError(-10);
                }
            }
        }
        this.mAuthenticateCallback = null;
    }

    public void startGazeDetect(GazeCallback callback, CancellationSignal cancel) {
        if (callback == null) {
            VSlog.d(TAG, "GazeCallback should not be null");
            return;
        }
        if (cancel != null) {
            if (cancel.isCanceled()) {
                VSlog.d(TAG, "The startGazeDetect is already canceled by client");
                return;
            }
            cancel.setOnCancelListener(new CancellationSignal.OnCancelListener() { // from class: com.vivo.aon.core.AonManager$$ExternalSyntheticLambda1
                @Override // android.os.CancellationSignal.OnCancelListener
                public final void onCancel() {
                    this.f$0.lambda$startGazeDetect$0();
                }
            });
        }
        if (getService() != null) {
            try {
                this.mGazeCallback = callback;
                getService().startGazeDetect(mToken, this.mAonServiceCallback, mPackageName);
                return;
            } catch (RemoteException e) {
                VSlog.e(TAG, "Unable to send binder call startGazeDetect", e);
                callback.onError(-10);
                return;
            }
        }
        callback.onError(-10);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$startGazeDetect$0() {
        cancelGazeDetect(mToken);
    }

    private void cancelGazeDetect(IBinder token) {
        if (getService() != null) {
            try {
                getService().cancelGazeDetect(mToken);
            } catch (RemoteException e) {
                VSlog.e(TAG, "Unable to send binder call cancelGazeDetect", e);
                if (this.mGazeCallback != null) {
                    this.mGazeCallback.onError(-10);
                }
            }
        }
        this.mGazeCallback = null;
    }

    public void startPreview(AonFrameCallback callback, CancellationSignal cancelSignal) {
        if (callback == null) {
            VSlog.d(TAG, "callback should not be null");
            return;
        }
        if (cancelSignal != null) {
            if (cancelSignal.isCanceled()) {
                VSlog.d(TAG, "startPreview is already canceled by client");
                return;
            }
            cancelSignal.setOnCancelListener(new CancellationSignal.OnCancelListener() { // from class: com.vivo.aon.core.AonManager$$ExternalSyntheticLambda0
                @Override // android.os.CancellationSignal.OnCancelListener
                public final void onCancel() {
                    this.f$0.lambda$startPreview$1();
                }
            });
        }
        if (getService() != null) {
            try {
                this.mPreviewUpdateCallback = callback;
                getService().startPreview(mToken, this.mAonServiceCallback, mPackageName);
                return;
            } catch (RemoteException e) {
                VSlog.e(TAG, "Unable to send binder call startPreview", e);
                callback.onError(-10);
                return;
            }
        }
        callback.onError(-10);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$startPreview$1() {
        cancelPreview(mToken);
    }

    private void cancelPreview(IBinder mToken2) {
        if (getService() != null) {
            try {
                getService().cancelPreview(mToken2);
            } catch (RemoteException e) {
                VSlog.e(TAG, "Unable to send binder call cancelPreview", e);
                if (this.mPreviewUpdateCallback != null) {
                    this.mPreviewUpdateCallback.onError(-10);
                }
            }
        }
        this.mPreviewUpdateCallback = null;
    }

    public void remove(int userId, UserRemovedCallback callback, int[] enrollmentIds) {
        if (getService() != null) {
            try {
                this.mUserRemovedCallback = callback;
                getService().remove(userId, this.mAonServiceCallback, mPackageName, mToken, enrollmentIds);
            } catch (RemoteException e) {
                VSlog.e(TAG, "Unable to send binder call remove", e);
            }
        }
    }

    public boolean isHardwareDetected() {
        if (getService() != null) {
            try {
                return getService().isHardwareDetected();
            } catch (RemoteException e) {
                VSlog.e(TAG, "Unable to send binder call isHardwareDetected", e);
                return false;
            }
        }
        return false;
    }

    public void sendHandle(FileDescriptor windowId) {
        VSlog.d(TAG, "sendHandle");
        if (getService() != null) {
            try {
                getService().sendHandle(windowId);
            } catch (RemoteException e) {
                VSlog.e(TAG, "Unable to send binder call sendHandle", e);
            }
        }
    }

    public void setActiveUser(int userId) {
        if (getService() != null) {
            try {
                getService().setActiveUser(userId);
            } catch (RemoteException e) {
                VSlog.e(TAG, "Unable to send binder call setActiveUser", e);
            }
        }
    }

    public void sendCommand(int command, int extra, int param, String otherMessage) {
        if (getService() != null) {
            try {
                getService().sendCommand(command, extra, param, otherMessage);
            } catch (RemoteException e) {
                VSlog.e(TAG, "Unable to send binder call sendCommand", e);
            }
        }
    }

    public boolean isGestureSupport() {
        return true;
    }
}
