package com.android.internal.accessibility;

import android.content.ComponentName;
import android.content.Context;
import android.database.ContentObserver;
import android.provider.Settings;
import com.vivo.common.utils.VLog;
import com.vivo.vcodetransbase.EventTransfer;
import java.util.HashMap;

/* loaded from: classes.dex */
public class VivoAccessibilityShortcutControllerImpl implements IVivoAccessibilityShortcutController {
    private static final String EVENT_ID_CLICK_DIALOG_BUTTON = "F646|10003";
    private static final String EVENT_ID_CLOSE_TALKBACK = "F646|10002";
    private static final String EVENT_ID_OPEN_TALKBACK = "F646|10001";
    private static final String MODULE_ID = "F646";
    private static final int NOT_SHOWN = 0;
    private static final String TAG = "AccessibilityShortcutController";
    private static final String TALKBACK_SERVICE = "com.google.android.marvin.talkback/com.google.android.marvin.talkback.TalkBackService";
    private static final String TALKBACK_SERVICE_SECOND = "com.google.android.marvin.talkback/com.google.android.marvin.talkback.TalkBackService:";
    private static final String TALKBACK_UPDATE_BY_USER = "talkback_update_by_user";
    private Context mContext;

    public VivoAccessibilityShortcutControllerImpl(Context context) {
        this.mContext = context;
        ContentObserver co = new ContentObserver(null) { // from class: com.android.internal.accessibility.VivoAccessibilityShortcutControllerImpl.1
            @Override // android.database.ContentObserver
            public void onChange(boolean selfChange) {
                VivoAccessibilityShortcutControllerImpl.this.checkIfNeedToChangeShortcut(VivoAccessibilityShortcutControllerImpl.this.mContext);
            }
        };
        this.mContext.getContentResolver().registerContentObserver(Settings.Secure.getUriFor("user_setup_complete"), false, co, -1);
        checkIfNeedToChangeShortcut(this.mContext);
    }

    public void checkIfNeedToChangeShortcut(Context context) {
        boolean isSetupComplete = Settings.Secure.getIntForUser(context.getContentResolver(), "user_setup_complete", 0, -2) != 0;
        String shortcutTargets = Settings.Secure.getStringForUser(context.getContentResolver(), "accessibility_shortcut_target_service", -2);
        boolean isSetByUser = Settings.Secure.getIntForUser(context.getContentResolver(), TALKBACK_UPDATE_BY_USER, -1, -2) != 0;
        if (isSetByUser || !isSetupComplete) {
            VLog.d(TAG, "no need to change, isSetupComplete:" + isSetupComplete + " shortcutTargets:" + shortcutTargets);
            return;
        }
        Settings.Secure.putIntForUser(context.getContentResolver(), TALKBACK_UPDATE_BY_USER, 1, -2);
        boolean dialogNotShown = Settings.Secure.getIntForUser(context.getContentResolver(), "accessibility_shortcut_dialog_shown", 0, -2) == 0;
        if (dialogNotShown && shortcutTargets != null) {
            Settings.Secure.putStringForUser(context.getContentResolver(), "accessibility_shortcut_target_service", shortcutTargets.replace(TALKBACK_SERVICE_SECOND, "").replace(TALKBACK_SERVICE, ""), -2);
            VLog.d(TAG, "change shortcut target service to empty");
        }
    }

    public void performAccessibilityShortcut(ComponentName shortcutTarget, boolean isTargetServiceEnalbe) throws IllegalArgumentException {
        VLog.d(TAG, "performAccessibilityShortcut target:" + shortcutTarget + " isEnabled:" + isTargetServiceEnalbe);
        ComponentName talkback = ComponentName.unflattenFromString(TALKBACK_SERVICE);
        if (talkback.equals(shortcutTarget)) {
            VDC_Accessibility_Shortcut(!isTargetServiceEnalbe);
        }
    }

    private static void VDC_Accessibility_Shortcut(boolean isOpenTalkback) throws IllegalArgumentException {
        HashMap<String, String> params = new HashMap<>();
        if (isOpenTalkback) {
            params.put("open_talkback", "1");
        } else {
            params.put("close_talkback", "1");
        }
        EventTransfer.getInstance().singleEvent(MODULE_ID, isOpenTalkback ? EVENT_ID_OPEN_TALKBACK : EVENT_ID_CLOSE_TALKBACK, System.currentTimeMillis(), 0L, params);
    }

    private static void VDC_clickDialogButton(String whichButton) throws IllegalArgumentException {
        HashMap<String, String> params = new HashMap<>();
        params.put("click_sw", whichButton);
        EventTransfer.getInstance().singleEvent(MODULE_ID, EVENT_ID_CLICK_DIALOG_BUTTON, System.currentTimeMillis(), 0L, params);
    }

    public void onClickShortcutWarningDialogButton(String whichButton) throws IllegalArgumentException {
        VDC_clickDialogButton(whichButton);
    }
}
