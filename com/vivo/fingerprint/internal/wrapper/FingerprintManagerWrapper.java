package com.vivo.fingerprint.internal.wrapper;

import android.content.Context;
import android.hardware.biometrics.BiometricStateListener;
import android.hardware.biometrics.CryptoObject;
import android.hardware.face.FaceManager;
import android.hardware.fingerprint.Fingerprint;
import android.hardware.fingerprint.FingerprintAuthenticateOptions;
import android.hardware.fingerprint.FingerprintManager;
import android.os.CancellationSignal;
import android.os.Handler;
import java.util.List;

/* loaded from: classes.dex */
public final class FingerprintManagerWrapper {
    public static final int FINGERPRINT_ACQUIRED_VENDOR = 6;
    public static final int FINGERPRINT_ACQUIRED_VENDOR_BASE = 1000;
    private static final String TAG = "F/FingerprintManagerWrapper";
    private FingerprintManager mFingerprintManager;

    public FingerprintManagerWrapper(Context context) {
        this.mFingerprintManager = (FingerprintManager) context.getSystemService(FingerprintManager.class);
    }

    public static void authenticateExt(FingerprintManager fingerprintManager, FingerprintManager.CryptoObject crypto, CancellationSignal cancel, FingerprintManager.AuthenticationCallback callback, Handler handler, int userId, int flags) {
        fingerprintManager.authenticate(crypto, cancel, callback, handler, -1, userId, flags);
    }

    public static void detectFingerprint(FingerprintManager fingerprintManager, CancellationSignal cancel, FingerprintManager.FingerprintDetectionCallback callback, int userId) {
        fingerprintManager.detectFingerprint(cancel, callback, new FingerprintAuthenticateOptions.Builder().setUserId(userId).build());
    }

    public static void authenticateExt(FaceManager faceManager, CryptoObject crypto, CancellationSignal cancel, FaceManager.AuthenticationCallback callback, Handler handler, int userId, boolean isKeyguardBypassEnabled) {
        faceManager.authenticate(crypto, cancel, callback, handler, userId);
    }

    public static List<Fingerprint> getEnrolledFingerprints(FingerprintManager fingerprintManager, int userId, int type) {
        if (type > 0) {
            return fingerprintManager.getEnrolledFingerprints(userId, type);
        }
        return fingerprintManager.getEnrolledFingerprints(userId);
    }

    public static int getFingerprintType(Fingerprint fingerprint) {
        return fingerprint.getType();
    }

    public static void onPointerDown(FingerprintManager fingerprintManager, long requestId, int sensorId, int x, int y, float minor, float major) {
        fingerprintManager.onPointerDown(requestId, sensorId, x, y, minor, major);
    }

    public static void onPointerUp(FingerprintManager fingerprintManager, long requestId, int sensorId) {
        fingerprintManager.onPointerUp(requestId, sensorId);
    }

    public static void onUiReady(FingerprintManager fingerprintManager, long requestId, int sensorId) {
        fingerprintManager.onUdfpsUiEvent(2, requestId, sensorId);
    }

    public static int getLockoutAttemptTimes(FingerprintManager fingerprintManager, int userId) {
        return fingerprintManager.getLockoutAttemptTimes(userId);
    }

    public static long getLockoutAttemptDeadline(FingerprintManager fingerprintManager, int userId) {
        return fingerprintManager.getLockoutAttemptDeadline(userId);
    }

    public static class MyFingerprintStateListener {
        public static final int STATE_AUTH_OTHER = 4;
        public static final int STATE_AUTH_SUCCESS = 100;
        public static final int STATE_BP_AUTH = 3;
        public static final int STATE_ENROLLING = 1;
        public static final int STATE_IDLE = 0;
        public static final int STATE_KEYGUARD_AUTH = 2;
        FingerprintManager mFm;
        final BiometricStateListener mListener = new BiometricStateListener() { // from class: com.vivo.fingerprint.internal.wrapper.FingerprintManagerWrapper.MyFingerprintStateListener.1
            public void onStateChanged(int newState) {
                MyFingerprintStateListener.this.onStateChanged(newState);
            }

            public void onEnrollmentsChanged(int userId, int sensorId, boolean hasEnrollments) {
                MyFingerprintStateListener.this.onEnrollmentsChanged(userId, sensorId, hasEnrollments);
            }
        };

        public MyFingerprintStateListener(FingerprintManager fingerprintManager) {
            this.mFm = fingerprintManager;
        }

        public void register() {
            this.mFm.registerBiometricStateListener(this.mListener);
        }

        public void onStateChanged(int newState) {
        }

        public void onEnrollmentsChanged(int userId, int sensorId, boolean hasEnrollments) {
        }
    }
}
