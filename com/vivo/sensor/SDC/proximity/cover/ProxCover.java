package com.vivo.sensor.SDC.proximity.cover;

import android.app.ActivityManager;
import android.content.ContentResolver;
import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemProperties;
import android.provider.Settings;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.SDC.proximity.scene.ProxSceneInfo;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.common.SElog;
import java.util.HashMap;

/* loaded from: classes.dex */
public class ProxCover {
    protected static final int MSG_INIT_PROX_COVER_VALUE = 1;
    protected static final int MSG_PROX_COVER_STATUS_CHANGED = 2;
    protected static final int MSG_PUT_COVER_VCODE = 3;
    protected static final String TAG = "ProxCover";
    protected static SettingsObserver mSettingObserver;
    private static ProxCover sInstance = null;
    protected ContentResolver mContentResolver;
    protected Context mContext;
    protected SDCManager mVCD;
    protected int mProxCoverCount = 0;
    protected int mCoverErrorCount = 0;
    protected int mUnfoldCoverCount = 0;
    protected int mUnfoldErrorCount = 0;
    protected int mProxCoverStatus = 0;
    protected ProxCoverHandler mHandler = new ProxCoverHandler(SDCImpl.getThread().getLooper());

    public static ProxCover getInstance(Context context) {
        if (sInstance == null) {
            synchronized (ProxCover.class) {
                if (sInstance == null) {
                    if (BrightnessConfig.useProxcoverNoticeNewBigDate()) {
                        sInstance = new ProxCoverV1(context);
                    } else {
                        sInstance = new ProxCover(context);
                    }
                }
            }
        }
        return sInstance;
    }

    protected ProxCover(Context context) {
        this.mVCD = SDCManager.getInstance(context);
        this.mContext = context;
        mSettingObserver = new SettingsObserver(this.mHandler);
        this.mContentResolver = this.mContext.getContentResolver();
        this.mHandler.sendEmptyMessage(1);
    }

    public void notifyRecordVcode() {
        this.mHandler.sendEmptyMessage(3);
    }

    protected class ProxCoverHandler extends Handler {
        public ProxCoverHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    ProxCover.this.initProxCoverValue();
                    break;
                case 2:
                    ProxCover.this.handleProxCoverStatusChange(msg.arg1);
                    break;
                case 3:
                    ProxCover.this.putCoverVcode();
                    break;
            }
        }
    }

    protected void initProxCoverValue() {
        try {
            String value = SystemProperties.get("persist.vivo.sdc.prox.cover", "unknown");
            if (!value.equals("unknown")) {
                String[] status = value.split("_");
                if (status.length >= 2) {
                    this.mProxCoverCount = Integer.parseInt(status[0]);
                    this.mCoverErrorCount = Integer.parseInt(status[1]);
                }
                if (status.length >= 4) {
                    this.mUnfoldCoverCount = Integer.parseInt(status[2]);
                    this.mUnfoldErrorCount = Integer.parseInt(status[3]);
                }
            }
            this.mContentResolver.registerContentObserver(Settings.System.getUriFor("prox_cover_status"), true, mSettingObserver, -1);
            this.mProxCoverStatus = Settings.System.getIntForUser(this.mContentResolver, "prox_cover_status", 0, ActivityManager.getCurrentUser());
        } catch (Exception e) {
            SElog.e(TAG, "init prox cover value fail " + e);
        }
    }

    protected class SettingsObserver extends ContentObserver {
        public SettingsObserver(Handler handler) {
            super(handler);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange, Uri uri) {
            ProxCover.this.handleSettingsEvent(uri);
        }
    }

    protected void handleSettingsEvent(Uri uri) {
        if (Settings.System.getUriFor("prox_cover_status").equals(uri)) {
            int status = Settings.System.getIntForUser(this.mContentResolver, "prox_cover_status", 0, ActivityManager.getCurrentUser());
            if (this.mProxCoverStatus != status) {
                this.mHandler.removeMessages(2);
                Message msg = this.mHandler.obtainMessage(2);
                msg.arg1 = status;
                this.mHandler.sendMessage(msg);
                this.mProxCoverStatus = status;
            }
            if (status == 2) {
                ProxSceneInfo.getInstance(this.mContext).handleProxSceneInfo("proxCoverDrag");
            }
        }
    }

    protected void handleProxCoverStatusChange(int status) {
        if (status == 1) {
            this.mProxCoverCount++;
            if (CommonInfo.getFoldState() == 1) {
                this.mUnfoldCoverCount++;
            }
        } else if (status == 2) {
            this.mCoverErrorCount++;
            if (CommonInfo.getFoldState() == 1) {
                this.mUnfoldErrorCount++;
            }
        }
        SElog.i(TAG, "mProxCoverStatus: " + status);
        updateProxCoverValue();
    }

    protected void putCoverVcode() {
        try {
            HashMap<String, String> params = new HashMap<>();
            params.put("cover", String.valueOf(this.mProxCoverCount));
            params.put("error", String.valueOf(this.mCoverErrorCount));
            params.put("unfoldcover", String.valueOf(this.mUnfoldCoverCount));
            params.put("unfolderror", String.valueOf(this.mUnfoldErrorCount));
            this.mVCD.singleEvent(SDCManager.EventProxCover, System.currentTimeMillis(), 0L, params);
            resetProxCoverCount();
        } catch (Exception e) {
            SElog.e(TAG, "put cover event exception " + e);
        }
    }

    protected void resetProxCoverCount() {
        this.mProxCoverCount = 0;
        this.mCoverErrorCount = 0;
        this.mUnfoldCoverCount = 0;
        this.mUnfoldErrorCount = 0;
        updateProxCoverValue();
    }

    protected void updateProxCoverValue() {
        try {
            String value = "" + this.mProxCoverCount + "_" + this.mCoverErrorCount + "_" + this.mUnfoldCoverCount + "_" + this.mUnfoldErrorCount;
            SystemProperties.set("persist.vivo.sdc.prox.cover", value);
        } catch (Exception e) {
            SElog.e(TAG, "update prox cover value fail " + e);
        }
    }
}
