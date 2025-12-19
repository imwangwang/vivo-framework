package com.vivo.fingerprint.ui;

import android.graphics.Rect;
import android.hardware.biometrics.BiometricAuthenticator;
import android.os.IBinder;
import android.view.KeyEvent;

/* loaded from: classes.dex */
public interface FingerprintUiManagerInternal {
    void hideUdfpsOverlay(int i, int i2);

    void notifyDeviceState(int i);

    void onAcquired(int i, int i2, int i3);

    void onAuthenticated(BiometricAuthenticator.Identifier identifier, boolean z);

    void onAutoBrightness(int i, boolean z);

    void onDisplayStateChangeFinished(long j, long j2, int i, float f);

    void onDisplayStateChangeStart(long j, long j2, int i, float f);

    void onEnrollmentProgress(int i, int i2);

    void onFingerprintSensorPropertiesChanged();

    void onKey(int i, KeyEvent keyEvent);

    void setImeWindowStatus(IBinder iBinder, int i, int i2, boolean z);

    void setVivoFingerprintServiceCallback(VivoFingerprintServiceCallback vivoFingerprintServiceCallback);

    void setWindowStatus(String str, String str2, String str3, int i, int i2, Rect rect, boolean z, int i3, int i4, boolean z2);

    void showUdfpsOverlay(String str, int i, int i2, int i3, long j);
}
