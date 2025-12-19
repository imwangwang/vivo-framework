package vivo.app.clipboard;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import com.vivo.common.utils.VLog;
import com.vivo.vcodetransbase.EventTransfer;
import java.util.HashMap;

/* loaded from: classes.dex */
public class VcdUtils {
    public static final int S_ASSITE = 6;
    public static final int S_CLIPBOARD = 1;
    private static final int S_COPY = 5;
    private static final int S_CUT = 3;
    private static final int S_DEFAULT = -1;
    private static final int S_PASTE = 4;
    private static final int S_SELECTALL = 2;
    private static final String TAG = "VcdUtils";
    private Object mVCD;
    private EventTransfer mVcdEventTransfer;
    private Handler mVcdHanlder;
    private HandlerThread mVcdThread;

    private VcdUtils() {
        this.mVCD = null;
        this.mVcdThread = null;
        this.mVcdHanlder = null;
        this.mVcdEventTransfer = null;
        this.mVcdThread = new HandlerThread(TAG);
        this.mVcdThread.start();
        this.mVcdHanlder = new Handler(this.mVcdThread.getLooper()) { // from class: vivo.app.clipboard.VcdUtils.1
            @Override // android.os.Handler
            public void handleMessage(Message msg) throws IllegalArgumentException {
                super.handleMessage(msg);
                VcdUtils.this.handleVcdMessage(msg);
            }
        };
        this.mVcdEventTransfer = EventTransfer.getInstance();
    }

    private static class VcdUtilsInstance {
        private static final VcdUtils sInstance = new VcdUtils();

        private VcdUtilsInstance() {
        }
    }

    public static VcdUtils getInstance() {
        return VcdUtilsInstance.sInstance;
    }

    private void sendVcdMessage(VcdInfo vcd, int type) {
        Message msg = this.mVcdHanlder.obtainMessage();
        msg.what = type;
        msg.obj = vcd;
        this.mVcdHanlder.sendMessage(msg);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleVcdMessage(Message msg) throws IllegalArgumentException {
        VcdInfo vcd = (VcdInfo) msg.obj;
        if (vcd == null) {
            return;
        }
        if (this.mVcdEventTransfer != null && vcd != null && vcd.mData != null) {
            VLog.d(TAG, "handleVcdMessage type: " + msg.what + " " + vcd.toString());
            switch (vcd.mEventType) {
                case SINGLE_EVENT:
                    this.mVcdEventTransfer.singleEvent(vcd.mId, vcd.mLabel, vcd.mTime, vcd.mDuration, vcd.mData);
                    break;
                case TRACE_EVENT:
                case DATA_EVENT:
                    break;
                default:
                    VLog.d(TAG, "Vcd vc event type is error");
                    break;
            }
            return;
        }
        VLog.d(TAG, "handleVcdMessage " + vcd.mLabel + " ID: " + vcd.mId + " handle fail");
    }

    public static void vcd_lc_1(Context context, String id, String label, String name, String data) {
        VcdUtils vcdu = getInstance();
        if (vcdu != null) {
            vcdu.vcd_vc_1(id, label, name, data);
        }
    }

    public static void vcd_lc_1(Context context, int type, HashMap<String, String> data) {
        VcdUtils vcdu = getInstance();
        if (vcdu != null) {
            vcdu.vcd_vc_1(type, data);
        }
    }

    public static void vcd_lc_1(Context context, String id, String label, HashMap<String, String> data) {
        VcdUtils vcdu = getInstance();
        if (vcdu != null) {
            vcdu.vcd_vc_1(id, label, data);
        }
    }

    private void vcd_vc_1(String id, String label, String name, String data) {
        try {
            HashMap<String, String> params = new HashMap<>();
            params.put(name, data);
            long time = System.currentTimeMillis();
            VcdInfo vcd = new VcdInfo(id, label, time, params);
            sendVcdMessage(vcd, -1);
        } catch (Exception e) {
            VLog.d(TAG, "VcdUtils Exception: " + e.getMessage());
        }
    }

    private void vcd_vc_1(int type, HashMap<String, String> data) {
        String id;
        String label;
        try {
            switch (type) {
                case 1:
                    id = "1919";
                    label = "191901";
                    break;
                case 6:
                    id = "1919";
                    label = "191906";
                    break;
                default:
                    VLog.d(TAG, "VcdUtils type error, pls check it");
                    return;
            }
            long time = System.currentTimeMillis();
            VcdInfo vcd = new VcdInfo(id, label, time, data);
            sendVcdMessage(vcd, type);
        } catch (Exception e) {
            VLog.d(TAG, "VcdUtils Exception: " + e.getMessage());
        }
    }

    private void vcd_vc_1(String id, String label, HashMap<String, String> data) {
        try {
            long time = System.currentTimeMillis();
            VcdInfo vcd = new VcdInfo(id, label, time, data);
            sendVcdMessage(vcd, -1);
        } catch (Exception e) {
            VLog.d(TAG, "VcdUtils Exception: " + e.getMessage());
        }
    }

    private static class VcdInfo {
        public HashMap<String, String> mData;
        public long mDuration;
        public EventType mEventType;
        public String mId;
        public String mLabel;
        public int mLunchTimes;
        public long mTime;

        public enum EventType {
            SINGLE_EVENT,
            TRACE_EVENT,
            DATA_EVENT
        }

        public VcdInfo(String id, String label, long time, HashMap<String, String> data) {
            this(id, label, time, data, EventType.SINGLE_EVENT);
        }

        public VcdInfo(String id, String label, long time, HashMap<String, String> data, EventType type) {
            this.mData = null;
            this.mEventType = EventType.SINGLE_EVENT;
            this.mId = id;
            this.mLabel = label;
            this.mTime = time;
            this.mDuration = 0L;
            this.mLunchTimes = 1;
            this.mData = data;
            this.mEventType = type;
        }

        public String toString() {
            StringBuilder sb = new StringBuilder(128);
            sb.append("VcdInfo{ ");
            sb.append(" id: " + this.mId);
            sb.append(" label: " + this.mLabel);
            sb.append(" duration: " + this.mDuration);
            sb.append(" lunchTimes: " + this.mLunchTimes);
            sb.append(" data: " + this.mData.toString());
            sb.append(" etype: " + this.mEventType);
            sb.append(" }");
            return sb.toString();
        }
    }
}
