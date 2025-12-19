package com.vivo.sensor.SDC.brightness.curve;

import android.app.ActivityManager;
import android.content.ContentResolver;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.AppList;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.common.SElog;
import java.util.HashMap;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class UserCurve {
    private static final int MSG_RECORD_USER_CURVE = 1;
    private static final String TAG = "UserCurve";
    private static UserCurve sInstance = null;
    private Context mContext;
    private UserCurveHandler mHandler = new UserCurveHandler(SDCImpl.getThread().getLooper());
    private SDCManager mVCD;

    public static UserCurve getInstance(Context context) {
        if (sInstance == null) {
            synchronized (UserCurve.class) {
                if (sInstance == null) {
                    sInstance = new UserCurve(context);
                }
            }
        }
        return sInstance;
    }

    private UserCurve(Context context) {
        this.mContext = context;
        this.mVCD = SDCManager.getInstance(this.mContext);
    }

    public void notifyUserCurve(int curveIndex) {
        Message msg = this.mHandler.obtainMessage(1);
        msg.arg1 = curveIndex;
        this.mHandler.sendMessageDelayed(msg, 500L);
    }

    private class UserCurveHandler extends Handler {
        public UserCurveHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws JSONException {
            switch (msg.what) {
                case 1:
                    UserCurve.this.putUserCurve(msg.arg1);
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void putUserCurve(int curveIndex) throws JSONException {
        try {
            ContentResolver resolver = this.mContext.getContentResolver();
            int userHandle = ActivityManager.getCurrentUser();
            String name = AppList.CURVElIST[curveIndex];
            String br = Settings.Secure.getStringForUser(resolver, name + "_br", userHandle);
            String lux = Settings.Secure.getStringForUser(resolver, name + "_lux", userHandle);
            String slopeBr = Settings.Secure.getStringForUser(resolver, name + "_slopeBr", userHandle);
            String ver = Settings.Secure.getStringForUser(resolver, name + "_ver", userHandle);
            HashMap<String, String> params = new HashMap<>();
            params.put("name", String.valueOf(curveIndex + 1));
            JSONObject json = new JSONObject();
            json.put("screen", String.valueOf(CommonInfo.getFoldState()));
            if (br != null) {
                json.put("br", br);
            }
            if (lux != null) {
                json.put("lux", lux);
            }
            if (slopeBr != null) {
                json.put("slope", slopeBr);
            }
            if (ver != null) {
                json.put("ver", ver);
            }
            params.put("curve", json.toString());
            this.mVCD.singleEvent(SDCManager.EventUserCurve, System.currentTimeMillis(), 0L, params);
        } catch (Exception e) {
            SElog.e(TAG, "putUserCurve Exception = " + e);
        }
    }
}
