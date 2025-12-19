package android.os;

import android.app.anr.ANRMonitor;
import android.util.Printer;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VivoLooperImpl implements IVivoLooper {
    static final String TAG = "VivoLooperImpl";
    private ANRMonitor mMonitor = null;
    private Message mDispatchingMessage = null;

    public void setMonitor(Object monitor) {
        if (monitor instanceof ANRMonitor) {
            this.mMonitor = (ANRMonitor) monitor;
        } else {
            VSlog.e(TAG, "ANRMonitor init failed");
        }
    }

    public void beginDispatch(Message msg) {
        if (this.mMonitor != null) {
            ANRMonitor monitor = this.mMonitor;
            this.mDispatchingMessage = msg;
            monitor.beginDispatch(msg);
        }
    }

    public void postDispatch() {
        if (this.mMonitor != null) {
            ANRMonitor monitor = this.mMonitor;
            monitor.postDispatch();
            this.mDispatchingMessage = null;
        }
    }

    public void dump(String prefix, Printer pw) {
        Message msg = this.mDispatchingMessage;
        String tmp = null;
        if (msg != null) {
            try {
                tmp = msg.toString();
            } catch (Exception e) {
            }
        }
        pw.println(prefix + "  Now dispatching: " + tmp);
    }

    public void dump(String prefix, Handler handler, Printer pw) {
        Message msg = this.mDispatchingMessage;
        String tmp = null;
        if (msg != null) {
            try {
                tmp = msg.toString();
            } catch (Exception e) {
            }
        }
        pw.println(prefix + "  Now dispatching: " + tmp);
    }
}
