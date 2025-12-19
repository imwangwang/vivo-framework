package android.telephony;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.SystemProperties;
import android.text.TextUtils;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class VivoPropertySetter {
    private static final int SET_PROP_TIMEOUT = 1000;
    private static final String TAG = "VivoPropertySetter";
    private static Handler sPropertyHandler;
    private static List<String> sPropertyKeys = new ArrayList();

    public static void setProperty(String key, String value) {
        String oldVal = SystemProperties.get(key, "");
        boolean changed = !TextUtils.equals(oldVal, value);
        if (changed) {
            try {
                SystemProperties.set(key, value);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static void setPropertyAsync(String key, String value) {
        Handler handler = getPropertyHandler();
        if (handler == null) {
            try {
                SystemProperties.set(key, value);
                return;
            } catch (Exception e) {
                e.printStackTrace();
                return;
            }
        }
        PropertyRequest request = new PropertyRequest(key, value);
        int msgId = getMsgId(key);
        synchronized (request) {
            Message.obtain(handler, msgId, request).sendToTarget();
            try {
                request.wait(1000L);
            } catch (InterruptedException e2) {
            }
        }
    }

    private static int getMsgId(String key) {
        int msgId;
        synchronized (sPropertyKeys) {
            msgId = sPropertyKeys.indexOf(key);
            if (msgId < 0) {
                msgId = sPropertyKeys.size();
                sPropertyKeys.add(key);
            }
        }
        return msgId;
    }

    private static Handler getPropertyHandler() {
        synchronized (sPropertyKeys) {
            if (sPropertyHandler == null) {
                HandlerThread thread = new HandlerThread("set-property");
                thread.start();
                Looper looper = thread.getLooper();
                if (looper == null) {
                    return null;
                }
                sPropertyHandler = new PropertyHandler(looper);
            }
            return sPropertyHandler;
        }
    }

    private static class PropertyRequest {
        public String key;
        public String value;

        public PropertyRequest(String key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private static class PropertyHandler extends Handler {
        public PropertyHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            if (msg.obj instanceof PropertyRequest) {
                PropertyRequest request = (PropertyRequest) msg.obj;
                if (hasMessages(msg.what)) {
                    Rlog.d(VivoPropertySetter.TAG, "ignore. there is new property request of the same key");
                } else {
                    try {
                        String oldVal = SystemProperties.get(request.key, "");
                        boolean changed = !TextUtils.equals(oldVal, request.value);
                        if (changed) {
                            SystemProperties.set(request.key, request.value);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    Rlog.d(VivoPropertySetter.TAG, "set property complete. key = " + request.key);
                }
                synchronized (request) {
                    request.notifyAll();
                }
            }
        }
    }
}
