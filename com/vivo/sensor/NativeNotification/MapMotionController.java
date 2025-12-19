package com.vivo.sensor.NativeNotification;

import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.common.provider.Calendar;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.AppList;
import com.vivo.sensor.common.SElog;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/* loaded from: classes.dex */
class MapMotionController {
    private static final int MSG_HANDLE_MAP_REGISTER_INFO = 1;
    private static final int MSG_UPDATE_SPEED = 2;
    private static final String TAG = "NativeNotification";
    private static MapMotionController mInstance = null;
    private Context mContext;
    private MapHandler mHandler;
    private SDCImpl mSDCImpl;
    private LocationManager mLocationManager = null;
    private HashMap<String, RegisterInfo> mRegisterOriList = new HashMap<>();
    private int mWalkStatus = -1;
    private boolean mIsGpsRegistered = false;
    private int mLastScreenState = -1;
    private LocationListener mSpeedListener = new LocationListener() { // from class: com.vivo.sensor.NativeNotification.MapMotionController.1
        @Override // android.location.LocationListener
        public void onLocationChanged(Location location) {
            if (location != null && location.getProvider().equals("gps")) {
                Message msg = MapMotionController.this.mHandler.obtainMessage(2);
                msg.obj = Float.valueOf(location.getSpeed());
                MapMotionController.this.mHandler.sendMessage(msg);
            }
        }

        @Override // android.location.LocationListener
        public void onProviderDisabled(String provider) {
        }

        @Override // android.location.LocationListener
        public void onProviderEnabled(String provider) {
        }

        @Override // android.location.LocationListener
        public void onStatusChanged(String provider, int status, Bundle extras) {
        }
    };

    public static synchronized MapMotionController getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new MapMotionController(context);
        }
        return mInstance;
    }

    private MapMotionController(Context context) {
        this.mSDCImpl = null;
        this.mContext = context;
        startHandler();
        this.mSDCImpl = SDCImpl.getInstance(this.mContext);
    }

    private void startHandler() {
        this.mHandler = new MapHandler(NativeNotificationManager.getThread().getLooper());
    }

    public void notifySensorRegisterInfo(String pkg, int type, int enable) {
        if (AppList.appListContainsPkg(pkg, 3)) {
            if (type == 3 || type == 11) {
                Message msg = this.mHandler.obtainMessage(1);
                msg.arg1 = type;
                msg.arg2 = enable;
                msg.obj = pkg;
                this.mHandler.sendMessage(msg);
            }
        }
    }

    private class MapHandler extends Handler {
        public MapHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    MapMotionController.this.handleMapRegisterInfo((String) msg.obj, msg.arg1, msg.arg2);
                    break;
                case 2:
                    MapMotionController.this.updateSpeed(((Float) msg.obj).floatValue());
                    break;
            }
        }
    }

    public void removeTimeOut(int screenState) {
        if (this.mLastScreenState == screenState) {
            return;
        }
        if (screenState == 2) {
            try {
                Iterator<Map.Entry<String, RegisterInfo>> iter = this.mRegisterOriList.entrySet().iterator();
                while (iter.hasNext()) {
                    Map.Entry<String, RegisterInfo> entry = iter.next();
                    if ((SystemClock.elapsedRealtime() / 1000) - entry.getValue().realTime > 7200) {
                        entry.getKey().split(VivoRemoteClipConstans.UNIX_SEPARATOR);
                        iter.remove();
                        handleExitMap();
                    }
                }
            } catch (Exception e) {
                SElog.e(TAG, "removeTimeOut exception " + e);
            }
        }
        this.mLastScreenState = screenState;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleMapRegisterInfo(String pkg, int type, int enable) {
        try {
            String key = pkg + VivoRemoteClipConstans.UNIX_SEPARATOR + type;
            if (1 == enable) {
                if (!this.mRegisterOriList.containsKey(key)) {
                    RegisterInfo info = new RegisterInfo();
                    info.count = 1;
                    info.realTime = SystemClock.elapsedRealtime() / 1000;
                    this.mRegisterOriList.put(key, info);
                    handleEnterMap();
                } else {
                    RegisterInfo info2 = this.mRegisterOriList.get(key);
                    info2.count++;
                    this.mRegisterOriList.put(key, info2);
                }
            } else if (enable == 0 && this.mRegisterOriList.containsKey(key)) {
                RegisterInfo info3 = this.mRegisterOriList.get(key);
                info3.count--;
                if (info3.count > 0) {
                    this.mRegisterOriList.put(key, info3);
                } else {
                    this.mRegisterOriList.remove(key);
                    handleExitMap();
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "handleMapRegisterInfo exception " + e);
        }
    }

    private void handleEnterMap() {
        if (this.mIsGpsRegistered) {
            return;
        }
        try {
            if (this.mLocationManager == null) {
                Context appContext = this.mContext.getApplicationContext();
                if (appContext == null) {
                    this.mLocationManager = (LocationManager) this.mContext.getSystemService(Calendar.Calendars.LOCATION);
                } else {
                    this.mLocationManager = (LocationManager) appContext.createAttributionContext("sensor").getSystemService(Calendar.Calendars.LOCATION);
                }
            }
            Location loc = this.mLocationManager != null ? this.mLocationManager.getLastKnownLocation("gps") : null;
            if (loc != null) {
                updateSpeed(loc.getSpeed());
            }
            this.mLocationManager.requestLocationUpdates("passive", 1000L, 0.0f, this.mSpeedListener, this.mHandler.getLooper());
            this.mIsGpsRegistered = true;
        } catch (Exception e) {
            SElog.e(TAG, "handleEnterMap failed " + e);
        }
    }

    private void handleExitMap() {
        try {
            if (this.mIsGpsRegistered && this.mRegisterOriList.size() == 0) {
                if (this.mLocationManager != null) {
                    this.mLocationManager.removeUpdates(this.mSpeedListener);
                }
                updateSpeed(-1.0f);
                this.mIsGpsRegistered = false;
            }
        } catch (Exception e) {
            SElog.e(TAG, "handleExitMap failed " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSpeed(float speed) {
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifyGpsSpeed(speed);
        }
        int walk = 0;
        if (this.mRegisterOriList.size() > 0) {
            int type = getCurrentMapType();
            if (type == 1 && speed < 10.0f) {
                walk = 1;
            } else if (type == 2 && speed < 5.6f) {
                walk = 1;
            }
        }
        if (this.mWalkStatus == walk) {
            return;
        }
        this.mWalkStatus = walk;
        CommonNotification.getInstance(this.mContext).notifyWalkStatus(walk);
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifyWalkStatus(walk);
        }
    }

    private int getCurrentMapType() {
        for (Map.Entry<String, RegisterInfo> entry : this.mRegisterOriList.entrySet()) {
            if (entry.getKey().contains("com.autonavi.minimap")) {
                return 2;
            }
        }
        return 1;
    }

    class RegisterInfo {
        public int count;
        public long realTime;

        RegisterInfo() {
            this.count = 0;
            this.realTime = 0L;
        }

        RegisterInfo(RegisterInfo info) {
            this.count = info.count;
            this.realTime = info.realTime;
        }
    }
}
