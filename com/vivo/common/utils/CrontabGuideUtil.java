package com.vivo.common.utils;

import android.app.StatusBarManager;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.provider.Settings;
import android.util.Log;

/* loaded from: classes.dex */
public class CrontabGuideUtil {
    private Context mContext;
    private static CrontabGuideUtil mUtil = null;
    private static final String[] firstTimeFlag = {"bbk_crontab_used_poweroff_firsttime", "bbk_crontab_used_poweron_firsttime", "bbk_crontab_used_vibrate_firsttime", "bbk_crontab_used_offline_firsttime", "bbk_crontab_used_systemclean_firsttime"};
    private static final String[] countFlag = {"bbk_crontab_used_poweroff_count", "bbk_crontab_used_poweron_count", "bbk_crontab_used_vibrate_count", "bbk_crontab_used_offline_count", "bbk_crontab_used_systemclean_count"};

    public CrontabGuideUtil(Context context) {
        this.mContext = null;
        this.mContext = context;
    }

    public static CrontabGuideUtil getInstance(Context context) {
        if (mUtil == null) {
            mUtil = new CrontabGuideUtil(context);
        }
        return mUtil;
    }

    private boolean isPhoneVibrate() {
        AudioManager audioManager = (AudioManager) this.mContext.getSystemService("audio");
        if (audioManager == null) {
            return false;
        }
        int ringerMode = audioManager.getRingerMode();
        if (ringerMode != 1) {
            return false;
        }
        return true;
    }

    private boolean isPhoneOffline() {
        boolean ret = Settings.System.getInt(this.mContext.getContentResolver(), "airplane_mode_on", 0) == 1;
        return ret;
    }

    public boolean isMatchPoweroffGuide() {
        if (haveUsedCrontab() || !isTimeMatch(1) || !isMatchGuide(1)) {
            return false;
        }
        return true;
    }

    public boolean isMatchPoweronGuide() {
        if (haveUsedCrontab() || !isTimeMatch(2) || !isMatchGuide(2)) {
            return false;
        }
        return true;
    }

    public boolean isMatchVibrateGuide() {
        if (isPhoneVibrate() || haveUsedCrontab() || !isTimeMatch(3) || !isMatchGuide(3)) {
            return false;
        }
        return true;
    }

    public boolean isMatchOfflineGuide() {
        if (isPhoneOffline() || haveUsedCrontab() || !isTimeMatch(4) || !isMatchGuide(4)) {
            return false;
        }
        return true;
    }

    public boolean isMatchSystemcleanGuide() {
        return false;
    }

    private boolean haveUsedCrontab() {
        String bbk_crontab_used = Settings.System.getString(this.mContext.getContentResolver(), "bbk_crontab_used");
        if (bbk_crontab_used == null || !bbk_crontab_used.equals("1")) {
            return false;
        }
        return true;
    }

    private boolean isTimeMatch(int flag) {
        long now = System.currentTimeMillis();
        int used_count = Settings.System.getInt(this.mContext.getContentResolver(), countFlag[flag - 1], 0);
        if (used_count == 3) {
            return false;
        }
        if (used_count == 0) {
            Settings.System.putLong(this.mContext.getContentResolver(), firstTimeFlag[flag - 1], now);
            Settings.System.putInt(this.mContext.getContentResolver(), countFlag[flag - 1], 1);
            return false;
        }
        Log.d("ABC", "used_count=" + used_count);
        if (used_count == 5) {
            long time = Settings.System.getLong(this.mContext.getContentResolver(), firstTimeFlag[flag - 1], 0L) + 86400000;
            Log.d("ABC", "time match time=" + time + ",now=" + now + ",diff=" + (time - now));
            Settings.System.putLong(this.mContext.getContentResolver(), firstTimeFlag[flag - 1], time);
            Settings.System.putInt(this.mContext.getContentResolver(), countFlag[flag - 1], 2);
            used_count = Settings.System.getInt(this.mContext.getContentResolver(), countFlag[flag - 1], 0);
        }
        long firstTime = Settings.System.getLong(this.mContext.getContentResolver(), firstTimeFlag[flag - 1], 0L);
        long time1 = 82800000 + firstTime + ((used_count - 1) * 86400000);
        long time2 = 90000000 + firstTime + ((used_count - 1) * 86400000);
        Log.d("ABC", "time match time1=" + time1 + ",time2=" + time2);
        if (now <= time1 || now >= time2) {
            Settings.System.putLong(this.mContext.getContentResolver(), firstTimeFlag[flag - 1], now);
            Settings.System.putInt(this.mContext.getContentResolver(), countFlag[flag - 1], 1);
            return false;
        }
        return true;
    }

    private boolean isMatchGuide(int flag) {
        int used_count = Settings.System.getInt(this.mContext.getContentResolver(), countFlag[flag - 1], 0);
        if (used_count >= 2) {
            StatusBarManager statusBar = (StatusBarManager) this.mContext.getSystemService("statusbar");
            statusBar.collapsePanels();
            Intent i = new Intent("bbk.intent.action.CRONTAB.USER_GUIDE");
            i.putExtra("flag", flag);
            this.mContext.sendBroadcast(i);
            return true;
        }
        Settings.System.putInt(this.mContext.getContentResolver(), countFlag[flag - 1], used_count + 1);
        return false;
    }
}
