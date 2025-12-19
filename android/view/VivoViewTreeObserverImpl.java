package android.view;

import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.view.IVivoViewTreeObserver;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class VivoViewTreeObserverImpl implements IVivoViewTreeObserver {
    static final String TAG = "VivoViewTreeObserverImpl";
    private ArrayList<IVivoViewTreeObserver.OnInvalidateListener> mOnInvalidateListeners;
    private ArrayList<IVivoViewTreeObserver.OnPostDrawListener> mOnPostDrawListeners;
    private ArrayList<IVivoViewTreeObserver.OnPostRootDrawListener> mOnPostRootDrawListeners;
    private ViewTreeObserver mViewTreeObserver;

    public VivoViewTreeObserverImpl(ViewTreeObserver viewTreeObserver) {
        if (viewTreeObserver == null) {
            VLog.i(TAG, "container is " + viewTreeObserver);
        }
        this.mViewTreeObserver = viewTreeObserver;
    }

    public void dummy() {
    }

    public void addOnPostDrawListener(IVivoViewTreeObserver.OnPostDrawListener listener) {
        this.mViewTreeObserver.checkIsAlive();
        if (this.mOnPostDrawListeners == null) {
            this.mOnPostDrawListeners = new ArrayList<>();
        }
        this.mOnPostDrawListeners.add(listener);
    }

    public void removeOnPostDrawListener(IVivoViewTreeObserver.OnPostDrawListener victim) {
        this.mViewTreeObserver.checkIsAlive();
        if (this.mOnPostDrawListeners == null) {
            return;
        }
        this.mOnPostDrawListeners.remove(victim);
    }

    public final void dispatchOnPostDraw(Rect dirty) {
        if (this.mOnPostDrawListeners != null) {
            ArrayList<IVivoViewTreeObserver.OnPostDrawListener> listeners = this.mOnPostDrawListeners;
            int numListeners = listeners.size();
            for (int i = 0; i < numListeners; i++) {
                listeners.get(i).onPostDraw(dirty);
            }
        }
    }

    public void addOnInvalidateListener(IVivoViewTreeObserver.OnInvalidateListener listener) {
        this.mViewTreeObserver.checkIsAlive();
        if (this.mOnInvalidateListeners == null) {
            this.mOnInvalidateListeners = new ArrayList<>();
        }
        this.mOnInvalidateListeners.add(listener);
    }

    public void removeOnInvalidateListener(IVivoViewTreeObserver.OnInvalidateListener listener) {
        this.mViewTreeObserver.checkIsAlive();
        if (this.mOnInvalidateListeners == null) {
            return;
        }
        this.mOnInvalidateListeners.remove(listener);
    }

    public final boolean dispatchOnInvalidate(View target, Rect dirty) {
        boolean skipTraversal = false;
        ArrayList<IVivoViewTreeObserver.OnInvalidateListener> listeners = this.mOnInvalidateListeners;
        if (listeners != null && listeners.size() > 0) {
            int count = listeners.size();
            for (int i = 0; i < count; i++) {
                skipTraversal |= !listeners.get(i).onInvalidate(target, dirty);
            }
        }
        return skipTraversal;
    }

    public void addOnPostRootDrawListener(IVivoViewTreeObserver.OnPostRootDrawListener listener, boolean bottom) {
        this.mViewTreeObserver.checkIsAlive();
        if (this.mOnPostRootDrawListeners == null) {
            this.mOnPostRootDrawListeners = new ArrayList<>();
        }
        if (bottom) {
            this.mOnPostRootDrawListeners.add(0, listener);
        } else {
            this.mOnPostRootDrawListeners.add(listener);
        }
    }

    public void removeOnPostRootDrawListener(IVivoViewTreeObserver.OnPostRootDrawListener listener) {
        this.mViewTreeObserver.checkIsAlive();
        if (this.mOnPostRootDrawListeners == null) {
            return;
        }
        this.mOnPostRootDrawListeners.remove(listener);
    }

    public final void dispatchOnPostRootDraw(RecordingCanvas canvas) {
        ArrayList<IVivoViewTreeObserver.OnPostRootDrawListener> listeners = this.mOnPostRootDrawListeners;
        if (listeners != null && listeners.size() > 0) {
            int count = listeners.size();
            for (int i = 0; i < count; i++) {
                listeners.get(i).onPostRootDraw(canvas);
            }
        }
    }

    public void merge(IVivoViewTreeObserver observer) {
        if (observer instanceof VivoViewTreeObserverImpl) {
            VivoViewTreeObserverImpl observerImpl = (VivoViewTreeObserverImpl) observer;
            if (observerImpl.mOnPostDrawListeners != null) {
                if (this.mOnPostDrawListeners != null) {
                    this.mOnPostDrawListeners.addAll(observerImpl.mOnPostDrawListeners);
                } else {
                    this.mOnPostDrawListeners = observerImpl.mOnPostDrawListeners;
                }
            }
            if (observerImpl.mOnInvalidateListeners != null) {
                if (this.mOnInvalidateListeners != null) {
                    this.mOnInvalidateListeners.addAll(observerImpl.mOnInvalidateListeners);
                } else {
                    this.mOnInvalidateListeners = observerImpl.mOnInvalidateListeners;
                }
            }
            if (observerImpl.mOnPostRootDrawListeners != null) {
                if (this.mOnPostRootDrawListeners != null) {
                    this.mOnPostRootDrawListeners.addAll(observerImpl.mOnPostRootDrawListeners);
                } else {
                    this.mOnPostRootDrawListeners = observerImpl.mOnPostRootDrawListeners;
                }
            }
        }
    }
}
