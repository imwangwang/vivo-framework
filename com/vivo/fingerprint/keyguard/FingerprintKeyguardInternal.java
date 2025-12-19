package com.vivo.fingerprint.keyguard;

import android.os.Handler;
import android.view.KeyEvent;
import com.android.internal.policy.IKeyguardService;

/* loaded from: classes.dex */
public interface FingerprintKeyguardInternal {

    public interface WakeUpCallback {
        void prepareDisplay();

        void setDisplayState(int i);

        void updateDisplay();
    }

    void bindFingerprintKeyguardService();

    boolean isFingerprintWakingUp();

    boolean isNeedBlockBrightness();

    void onBlackOverlayShown(boolean z);

    void onBootCompleted();

    void onBootMessageDialogShown(boolean z);

    void onCredentialVerified(int i);

    void onFaceAuthenticated(int i);

    void onFingerprintCanBeTouch(boolean z);

    void onFingerprintRemoved(int i);

    void onFingerprintWakeUpFinished();

    void onFinishedGoingToSleep(int i, boolean z);

    void onFinishedWakingUp();

    void onInteractiveChanged(boolean z);

    void onKeyguardMsgChanged(String str, String str2, String str3);

    void onKeyguardOccluded(boolean z);

    void onKeyguardShown(boolean z);

    void onMotionEventAction(boolean z);

    void onScreenTurnedOff();

    void onScreenTurnedOn();

    void onScreenTurningOff();

    void onScreenTurningOn();

    void onSoftKeyboardShown(boolean z);

    void onStartedGoingToSleep(int i);

    void onStartedWakingUp(int i);

    void onSystemKey(KeyEvent keyEvent, boolean z);

    void onSystemReady();

    void onSystemSetBacklight(long j, int i, float f);

    void onTakeScreenshot();

    void setCurrentUser(int i);

    void setFingerprintWakeUpCallback(WakeUpCallback wakeUpCallback);

    void setKeyguardService(IKeyguardService iKeyguardService);

    void setPowerManagerHandler(Handler handler);
}
