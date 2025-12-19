package com.vivo.sensor.SDC.common;

import android.content.Context;
import android.os.SystemClock;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.sensor.SDC.mag.SceneDisturb;
import com.vivo.sensor.common.SElog;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/* loaded from: classes.dex */
public class RegisterConnectionList {
    public static final int FOLD_STATUS = 2;
    public static final int SCENE_DISTURB = 1;
    private static String TAG = "RegisterConnectionList";
    public static final int UNKNOWN = 0;
    private Context mContext;
    private HashMap<String, RegisterInfo> mRegisterList = new HashMap<>();

    public RegisterConnectionList(Context context) {
        this.mContext = context;
    }

    public void enable(String pkg, int type) {
        try {
            String key = pkg + VivoRemoteClipConstans.UNIX_SEPARATOR + type;
            if (!this.mRegisterList.containsKey(key)) {
                RegisterInfo info = new RegisterInfo();
                info.count = 1;
                info.realTime = SystemClock.elapsedRealtime() / 1000;
                info.curTime = System.currentTimeMillis() / 1000;
                this.mRegisterList.put(key, info);
            } else {
                RegisterInfo info2 = this.mRegisterList.get(key);
                info2.count++;
                this.mRegisterList.put(key, info2);
            }
        } catch (Exception e) {
            SElog.e(TAG, "enable exception " + e);
        }
    }

    public void disable(String pkg, int type) {
        try {
            String key = pkg + VivoRemoteClipConstans.UNIX_SEPARATOR + type;
            if (this.mRegisterList.containsKey(key)) {
                RegisterInfo info = this.mRegisterList.get(key);
                info.count--;
                if (info.count > 0) {
                    this.mRegisterList.put(key, info);
                } else {
                    this.mRegisterList.remove(key);
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "disable exception " + e);
        }
    }

    public boolean containsKey(String key) {
        return this.mRegisterList.containsKey(key);
    }

    public int size() {
        return this.mRegisterList.size();
    }

    public void clear() {
        this.mRegisterList.clear();
    }

    public void removeTimeOut(boolean force, int type) {
        try {
            Iterator<Map.Entry<String, RegisterInfo>> iter = this.mRegisterList.entrySet().iterator();
            while (iter.hasNext()) {
                Map.Entry<String, RegisterInfo> entry = iter.next();
                if ((!CommonInfo.isScreenOn() && force) || (SystemClock.elapsedRealtime() / 1000) - entry.getValue().realTime > 7200) {
                    String[] keys = entry.getKey().split(VivoRemoteClipConstans.UNIX_SEPARATOR);
                    iter.remove();
                    if (type == 1) {
                        SceneDisturb.getInstance(this.mContext).handleExitMap(keys[0], Integer.parseInt(keys[1]), true);
                    }
                    if (type == 2) {
                        RegisterSensor.getInstance(this.mContext).unregisterFoldAngle(true);
                    }
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "removeTimeOut exception " + e);
        }
    }

    public void removeDisactive(int sensor, int scene) {
        try {
            Iterator<Map.Entry<String, RegisterInfo>> iter = this.mRegisterList.entrySet().iterator();
            while (iter.hasNext()) {
                Map.Entry<String, RegisterInfo> entry = iter.next();
                String[] keys = entry.getKey().split(VivoRemoteClipConstans.UNIX_SEPARATOR);
                if (Integer.parseInt(keys[1]) == sensor) {
                    iter.remove();
                    if (scene == 1) {
                        SceneDisturb.getInstance(this.mContext).handleExitMap(keys[0], Integer.parseInt(keys[1]), true);
                    }
                    if (scene == 2) {
                        RegisterSensor.getInstance(this.mContext).unregisterFoldAngle(true);
                    }
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "removeDisactive exception " + e);
        }
    }

    class RegisterInfo {
        private int count;
        private long curTime;
        private long realTime;

        public RegisterInfo() {
            this.count = 0;
            this.realTime = 0L;
            this.curTime = 0L;
            this.count = 0;
            this.realTime = 0L;
            this.curTime = 0L;
        }
    }
}
