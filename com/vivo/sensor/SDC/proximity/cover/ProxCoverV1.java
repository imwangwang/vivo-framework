package com.vivo.sensor.SDC.proximity.cover;

import android.app.ActivityManager;
import android.content.Context;
import android.net.Uri;
import android.provider.Settings;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.common.SElog;
import java.util.HashMap;

/* loaded from: classes.dex */
public class ProxCoverV1 extends ProxCover {
    private static final String TAG = "ProxCoverV1";
    private long mProxCoverStatus;

    protected ProxCoverV1(Context context) {
        super(context);
        this.mProxCoverStatus = 0L;
        SElog.i(TAG, "init V1  " + BrightnessConfig.useProxcoverNoticeNewBigDate());
    }

    @Override // com.vivo.sensor.SDC.proximity.cover.ProxCover
    public void notifyRecordVcode() {
    }

    @Override // com.vivo.sensor.SDC.proximity.cover.ProxCover
    protected void initProxCoverValue() {
        try {
            this.mContentResolver.registerContentObserver(Settings.System.getUriFor("prox_cover_status"), true, mSettingObserver, -1);
            this.mProxCoverStatus = Settings.System.getLongForUser(this.mContentResolver, "prox_cover_status", 0L, ActivityManager.getCurrentUser());
        } catch (Exception e) {
            SElog.e(TAG, "init prox cover value fail " + e);
        }
    }

    @Override // com.vivo.sensor.SDC.proximity.cover.ProxCover
    protected void handleSettingsEvent(Uri uri) {
        if (Settings.System.getUriFor("prox_cover_status").equals(uri)) {
            long status = Settings.System.getLongForUser(this.mContentResolver, "prox_cover_status", 0L, ActivityManager.getCurrentUser());
            this.mProxCoverStatus = status;
            handleProxCoverStatusChange(status);
        }
    }

    protected void handleProxCoverStatusChange(long status) {
        try {
            HashMap<String, String> params = new HashMap<>();
            params.put("cover", String.valueOf(status));
            SElog.i(TAG, "mProxCoverStatus: " + this.mProxCoverStatus + "; map " + params);
            SDCManager sDCManager = this.mVCD;
            SDCManager sDCManager2 = this.mVCD;
            sDCManager.singleEvent(SDCManager.EventProxCover, System.currentTimeMillis(), 0L, params);
        } catch (Exception e) {
            SElog.e(TAG, "put cover event exception " + e);
        }
    }
}
