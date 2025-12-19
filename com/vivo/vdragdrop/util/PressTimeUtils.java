package com.vivo.vdragdrop.util;

import android.content.Context;
import android.provider.Settings;
import android.view.ViewConfiguration;

/* loaded from: classes.dex */
public class PressTimeUtils {
    private static final int DRAG_DROP_DELAY_TIME_DEFAULT_VALUE = 700;
    private static final String DRAG_DROP_DELAY_TIME_KEY = "vivo_global_drag_drop_delay_time";
    private static final int DRAG_DROP_MENU_TIPS_DEFAULT_VALUE = 0;
    private static final String DRAG_DROP_MENU_TIPS_KEY = "vivo_global_drag_drop_menu_tips";

    public static int getDragDropDelayTimeMillis(Context context) {
        if (context == null) {
            return 700;
        }
        return Settings.Global.getInt(context.getContentResolver(), DRAG_DROP_DELAY_TIME_KEY, 700);
    }

    public static int getLongPressTime() {
        return ViewConfiguration.getLongPressTimeout();
    }

    public static boolean shouldMenuTips(Context context) {
        if (context == null) {
            return false;
        }
        int menuTimes = Settings.Global.getInt(context.getContentResolver(), DRAG_DROP_MENU_TIPS_KEY, 0);
        return menuTimes < 3;
    }
}
