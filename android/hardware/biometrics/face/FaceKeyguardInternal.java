package android.hardware.biometrics.face;

import android.view.KeyEvent;
import com.android.internal.policy.IKeyguardService;

/* loaded from: classes.dex */
public interface FaceKeyguardInternal {
    void bindFaceUIService();

    void ensureBiometricsReady();

    void onDisplayStateChanged(int i, int i2, int i3);

    void onFinishedGoingToSleep(int i, boolean z);

    void onFinishedWakingUp();

    void onKeyEvent(KeyEvent keyEvent);

    void onKeyguardMsgChanged(String str, String str2, String str3);

    void onKeyguardOccluded(boolean z);

    void onKeyguardShown(boolean z);

    void onScreenTurnedOff();

    void onScreenTurnedOn();

    void onScreenTurningOff();

    void onScreenTurningOn();

    void onStartedGoingToSleep(int i);

    void onStartedWakingUp();

    void onSystemReady();

    void reportDeviceUnlockReason(int i);

    void setCurrentUser(int i);

    void setKeyguardService(IKeyguardService iKeyguardService);

    void wakeUpFromAiKey(long j);

    void wakeUpFromPowerKey(long j);
}
