package com.vivo.vcodetransbase.eventctrl;

import android.os.FileObserver;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.text.TextUtils;
import com.vivo.common.utils.VLog;
import com.vivo.vcodetransbase.utils.FileUtil;
import java.io.File;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class EventTrackingCtrl {
    private static final int MSG_READ_CONFIG = 1;
    private static final String TAG = "VCode/EventControl";
    private static volatile VCodeFileObserver sConfigObserver;
    private Handler mHandler;
    private static final String PATH = "/data/bbkcore/vcode/ctrl/config.json";
    private static final File CTRL_CONFIG_FILE = new File(PATH);
    private static final ConcurrentHashMap<String, Set<String>> ENABLED_EVENT_MAPS = new ConcurrentHashMap<>();

    public boolean isEventEnabled(String moduleId, String eventId, boolean defVal) {
        if (ENABLED_EVENT_MAPS.containsKey(moduleId)) {
            VLog.d(TAG, "get ctrl config from cache");
            Set<String> events = ENABLED_EVENT_MAPS.get(moduleId);
            if (events != null) {
                return events.contains(eventId);
            }
            return false;
        }
        if (CTRL_CONFIG_FILE.exists()) {
            VLog.d(TAG, "async get ctrl config");
            updateConfig();
        } else {
            VLog.d(TAG, "config file not exists");
        }
        return defVal;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateConfig() {
        this.mHandler.sendEmptyMessage(1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onConfigFileDelete() {
        if (sConfigObserver != null) {
            sConfigObserver.stopWatching();
            sConfigObserver = null;
        }
        ENABLED_EVENT_MAPS.clear();
    }

    private EventTrackingCtrl() {
        HandlerThread thread = new HandlerThread("VCode#EventControl#" + Thread.currentThread().getName());
        thread.start();
        this.mHandler = new MyHandler(thread.getLooper());
    }

    public static EventTrackingCtrl getInstance() {
        return Holder.INSTANCE;
    }

    private static class Holder {
        private static final EventTrackingCtrl INSTANCE = new EventTrackingCtrl();

        private Holder() {
        }
    }

    private static class MyHandler extends Handler {
        private MyHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws JSONException {
            switch (msg.what) {
                case 1:
                    boolean ret = loadConfig();
                    if (ret) {
                        if (EventTrackingCtrl.sConfigObserver == null) {
                            EventTrackingCtrl.sConfigObserver = new VCodeFileObserver();
                            EventTrackingCtrl.sConfigObserver.startWatching();
                        }
                        removeCallbacksAndMessages(null);
                        break;
                    }
                    break;
                default:
                    VLog.w(EventTrackingCtrl.TAG, "unknown msg " + msg.what);
                    break;
            }
        }

        private boolean loadConfig() throws JSONException {
            VLog.d(EventTrackingCtrl.TAG, "[load config] start...");
            if (!EventTrackingCtrl.CTRL_CONFIG_FILE.exists()) {
                return false;
            }
            try {
                String content = FileUtil.readFile(EventTrackingCtrl.TAG, EventTrackingCtrl.CTRL_CONFIG_FILE);
                if (TextUtils.isEmpty(content)) {
                    VLog.w(EventTrackingCtrl.TAG, "ctrl config empty");
                    return false;
                }
                EventTrackingCtrl.ENABLED_EVENT_MAPS.clear();
                JSONArray array = new JSONArray(content);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject module = array.getJSONObject(i);
                    if (module != null) {
                        String mid = module.optString("mid");
                        if (!TextUtils.isEmpty(mid)) {
                            JSONArray events = module.optJSONArray("events");
                            if (events == null || events.length() == 0) {
                                EventTrackingCtrl.ENABLED_EVENT_MAPS.put(mid, Collections.emptySet());
                            } else {
                                HashSet hashSet = new HashSet();
                                for (int j = 0; j < events.length(); j++) {
                                    hashSet.add(events.getString(j));
                                }
                                EventTrackingCtrl.ENABLED_EVENT_MAPS.put(mid, hashSet);
                            }
                        }
                    }
                }
                VLog.i(EventTrackingCtrl.TAG, "[load config] complete");
                return true;
            } catch (Exception e) {
                VLog.e(EventTrackingCtrl.TAG, "loadConfig error ", e);
                return false;
            }
        }
    }

    private static class VCodeFileObserver extends FileObserver {
        private static final int IGNORE = 32768;

        private VCodeFileObserver() {
            super(EventTrackingCtrl.PATH, 1554);
        }

        @Override // android.os.FileObserver
        public void onEvent(int event, String path) {
            int e = event & 4095;
            switch (e) {
                case 2:
                case 8:
                    VLog.d(EventTrackingCtrl.TAG, "config file modified! update ctrl");
                    EventTrackingCtrl.getInstance().updateConfig();
                    break;
                case 512:
                case 1024:
                    File file = new File(path);
                    if (!file.exists()) {
                        VLog.d(EventTrackingCtrl.TAG, "config file deleted! clear ctrl");
                        EventTrackingCtrl.getInstance().onConfigFileDelete();
                        break;
                    }
                    break;
                default:
                    if (event == 32768) {
                        File file2 = new File(path);
                        if (!file2.exists()) {
                            VLog.d(EventTrackingCtrl.TAG, "config file deleted! clear ctrl");
                            EventTrackingCtrl.getInstance().onConfigFileDelete();
                            break;
                        }
                    }
                    break;
            }
        }
    }
}
