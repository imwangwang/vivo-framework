package android.hardware.input;

import android.hardware.input.InputManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import com.android.internal.os.SomeArgs;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicBoolean;
import vivo.app.input.ILidSwitchChangedListener;
import vivo.app.input.IMachineCoveredListener;

/* loaded from: classes.dex */
public class VivoInputManagerGlobalImpl implements IVivoInputManagerGlobal {
    private static final boolean DEBUG = false;
    private static final String TAG = "InputManager";
    private final IInputManager mIm;
    private LidSwitchChangedListener mLidSwitchChangedListener;
    private ArrayList<OnLidSwitchChangedListenerDelegate> mLidSwitchListeners;
    private MachineCoveredListener mMachineCoveredListener;
    private ArrayList<OnMachineCoverListenerDelegate> mMachineCoveredListeners;
    private final Object mLidOpenLock = new Object();
    private AtomicBoolean mLastLidState = null;
    private final Object mMachineCoverLock = new Object();
    private AtomicBoolean mLastMachineCoverState = null;

    public VivoInputManagerGlobalImpl(IInputManager im) {
        this.mIm = im;
    }

    public void registerLidModeChangedListener(InputManager.OnLidModeChangedListener listener, Handler handler) {
        if (listener == null) {
            throw new IllegalArgumentException("listener must not null");
        }
        synchronized (this.mLidOpenLock) {
            if (this.mLidSwitchListeners == null) {
                LidSwitchChangedListener l = new LidSwitchChangedListener();
                try {
                    this.mIm.registerLidSwitchChangedListener(l);
                    this.mLidSwitchChangedListener = l;
                    this.mLidSwitchListeners = new ArrayList<>();
                } catch (RemoteException ex) {
                    throw ex.rethrowFromSystemServer();
                }
            }
            int idx = findOnLidSwitchChangedListenerLocked(listener);
            if (idx < 0) {
                OnLidSwitchChangedListenerDelegate delegate = new OnLidSwitchChangedListenerDelegate(listener, handler);
                this.mLidSwitchListeners.add(delegate);
                if (this.mLastLidState != null) {
                    delegate.onLidSwitchChanged(0L, this.mLastLidState.get());
                }
            }
        }
    }

    public void unregisterLidModeChangedListener(InputManager.OnLidModeChangedListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("listener must not be null");
        }
        synchronized (this.mLidOpenLock) {
            if (this.mLidSwitchListeners == null) {
                throw new IllegalArgumentException("no listener is registered");
            }
            int idx = findOnLidSwitchChangedListenerLocked(listener);
            if (idx >= 0) {
                OnLidSwitchChangedListenerDelegate d = this.mLidSwitchListeners.remove(idx);
                d.removeCallbacksAndMessages(null);
            }
        }
    }

    private int findOnLidSwitchChangedListenerLocked(InputManager.OnLidModeChangedListener listener) {
        int N = this.mLidSwitchListeners.size();
        for (int i = 0; i < N; i++) {
            if (this.mLidSwitchListeners.get(i).mListener == listener) {
                return i;
            }
        }
        return -1;
    }

    private static final class OnLidSwitchChangedListenerDelegate extends Handler {
        private static final int MSG_LID_SWITCH_CHANGED = 0;
        private final InputManager.OnLidModeChangedListener mListener;

        public OnLidSwitchChangedListenerDelegate(InputManager.OnLidModeChangedListener listener, Handler handler) {
            super(handler != null ? handler.getLooper() : Looper.myLooper());
            this.mListener = listener;
        }

        public void onLidSwitchChanged(long whenNanos, boolean lidOpen) {
            SomeArgs args = SomeArgs.obtain();
            args.argi1 = (int) ((-1) & whenNanos);
            args.argi2 = (int) (whenNanos >> 32);
            args.arg1 = Boolean.valueOf(lidOpen);
            obtainMessage(0, args).sendToTarget();
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 0:
                    SomeArgs args = (SomeArgs) msg.obj;
                    long whenNanos = (args.argi1 & 4294967295L) | (args.argi2 << 32);
                    boolean lidOpen = ((Boolean) args.arg1).booleanValue();
                    this.mListener.onLidSwitchChanged(whenNanos, lidOpen);
                    break;
            }
        }
    }

    private final class LidSwitchChangedListener extends ILidSwitchChangedListener.Stub {
        private LidSwitchChangedListener() {
        }

        public void onLidSwitchChanged(long whenNanos, boolean lidOpen) {
            VivoInputManagerGlobalImpl.this.onLidSwitchChanged(whenNanos, lidOpen);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onLidSwitchChanged(long whenNanos, boolean lidOpen) {
        synchronized (this.mLidOpenLock) {
            if (this.mLastLidState == null) {
                this.mLastLidState = new AtomicBoolean();
            }
            this.mLastLidState.set(lidOpen);
            Iterator<OnLidSwitchChangedListenerDelegate> it = this.mLidSwitchListeners.iterator();
            while (it.hasNext()) {
                OnLidSwitchChangedListenerDelegate listener = it.next();
                listener.onLidSwitchChanged(whenNanos, lidOpen);
            }
        }
    }

    public void registerMachineCoveredListener(InputManager.OnMachineCoverListener listener, Handler handler) {
        if (listener == null) {
            throw new IllegalArgumentException("listener must not be null");
        }
        synchronized (this.mMachineCoverLock) {
            if (this.mMachineCoveredListeners == null) {
                MachineCoveredListener l = new MachineCoveredListener();
                try {
                    this.mIm.registerMachineCoveredListener(l);
                    this.mMachineCoveredListener = l;
                    this.mMachineCoveredListeners = new ArrayList<>();
                } catch (RemoteException ex) {
                    throw ex.rethrowFromSystemServer();
                }
            }
            int idx = findMachineCoveredListenerLocked(listener);
            if (idx < 0) {
                OnMachineCoverListenerDelegate delegate = new OnMachineCoverListenerDelegate(listener, handler);
                this.mMachineCoveredListeners.add(delegate);
                if (this.mLastMachineCoverState != null) {
                    delegate.OnMachineCovered(0L, this.mLastMachineCoverState.get());
                }
            }
        }
    }

    public void unregisterMachineCoveredListener(InputManager.OnMachineCoverListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("listener must not be null");
        }
        synchronized (this.mMachineCoverLock) {
            if (this.mMachineCoveredListeners == null) {
                throw new IllegalArgumentException("no listener is registered");
            }
            int idx = findMachineCoveredListenerLocked(listener);
            if (idx >= 0) {
                OnMachineCoverListenerDelegate d = this.mMachineCoveredListeners.remove(idx);
                d.removeCallbacksAndMessages(null);
            }
        }
    }

    private int findMachineCoveredListenerLocked(InputManager.OnMachineCoverListener listener) {
        int N = this.mMachineCoveredListeners.size();
        for (int i = 0; i < N; i++) {
            if (this.mMachineCoveredListeners.get(i).mListener == listener) {
                return i;
            }
        }
        return -1;
    }

    private static final class OnMachineCoverListenerDelegate extends Handler {
        private static final int MSG_LID_SWITCH_CHANGED = 0;
        private final InputManager.OnMachineCoverListener mListener;

        public OnMachineCoverListenerDelegate(InputManager.OnMachineCoverListener listener, Handler handler) {
            super(handler != null ? handler.getLooper() : Looper.myLooper());
            this.mListener = listener;
        }

        public void OnMachineCovered(long whenNanos, boolean covered) {
            SomeArgs args = SomeArgs.obtain();
            args.argi1 = (int) ((-1) & whenNanos);
            args.argi2 = (int) (whenNanos >> 32);
            args.arg1 = Boolean.valueOf(covered);
            obtainMessage(0, args).sendToTarget();
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 0:
                    SomeArgs args = (SomeArgs) msg.obj;
                    long whenNanos = (args.argi1 & 4294967295L) | (args.argi2 << 32);
                    boolean covered = ((Boolean) args.arg1).booleanValue();
                    this.mListener.onMachineCoverChanged(whenNanos, covered);
                    break;
            }
        }
    }

    private final class MachineCoveredListener extends IMachineCoveredListener.Stub {
        private MachineCoveredListener() {
        }

        public void onMachineCovered(long whenNanos, boolean covered) {
            VivoInputManagerGlobalImpl.this.onMachineCovered(whenNanos, covered);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onMachineCovered(long whenNanos, boolean covered) {
        synchronized (this.mMachineCoverLock) {
            if (this.mLastMachineCoverState == null) {
                this.mLastMachineCoverState = new AtomicBoolean();
            }
            this.mLastMachineCoverState.set(covered);
            Iterator<OnMachineCoverListenerDelegate> it = this.mMachineCoveredListeners.iterator();
            while (it.hasNext()) {
                OnMachineCoverListenerDelegate listener = it.next();
                listener.OnMachineCovered(whenNanos, covered);
            }
        }
    }
}
