package android.hardware.input;

import android.app.ActivityThread;
import android.os.RemoteException;
import android.view.MotionEvent;

/* loaded from: classes.dex */
public class IVivoInputManagerImpl implements IVivoInputManager {
    private final IInputManager mIm;
    private String mPackageName = ActivityThread.currentOpPackageName();

    public IVivoInputManagerImpl(IInputManager im) {
        this.mIm = im;
    }

    public boolean injectMotionEventToBelow(MotionEvent event, int mode, String ignoredWindow) {
        if (event == null) {
            throw new IllegalArgumentException("event must not be null");
        }
        if (mode != 0 && mode != 2 && mode != 1) {
            throw new IllegalArgumentException("mode is invalid");
        }
        try {
            return this.mIm.injectMotionEventToBelow(event, mode, ignoredWindow);
        } catch (RemoteException ex) {
            throw ex.rethrowFromSystemServer();
        }
    }

    public String getOpPackageName() {
        return this.mPackageName;
    }
}
