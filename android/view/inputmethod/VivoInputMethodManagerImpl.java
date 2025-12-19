package android.view.inputmethod;

import android.app.ActivityManager;
import android.os.SystemClock;
import android.view.InputEvent;
import android.view.KeyEvent;
import com.vivo.common.utils.VLog;
import com.vivo.sars.VivoDisplayFrozenChecker;

/* loaded from: classes.dex */
public class VivoInputMethodManagerImpl implements IVivoInputMethodManager {
    private InputMethodManager mInputMethodManager;

    public VivoInputMethodManagerImpl(InputMethodManager manager) {
        this.mInputMethodManager = null;
        this.mInputMethodManager = manager;
    }

    public void checkBackKeyTimeout(InputEvent inputEvent, String inputMethodId, String packageName) {
        if (inputEvent instanceof KeyEvent) {
            KeyEvent keyEvent = (KeyEvent) inputEvent;
            if (4 == keyEvent.getKeyCode() && keyEvent.getAction() == 0) {
                VivoDisplayFrozenChecker.getInstance().reportImeBackKeyTimeOut(SystemClock.elapsedRealtime(), inputMethodId, packageName);
            }
        }
    }

    public void ensureImeUnfreeze() {
        try {
            ActivityManager.getService().isKeepFrozenInput("dispatchInputEvent");
        } catch (Exception e) {
            VLog.e("InputMethodManager", "Failed to unfreeze input method", e);
        }
    }
}
