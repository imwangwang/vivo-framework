package com.vivo.aod;

import android.util.ArraySet;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Set;

/* loaded from: classes.dex */
public interface Constants {
    public static final Set<String> AOD_PACKAGES = new ArraySet(new String[]{"com.vivo.nightpearl"});
    public static final String STATE_MATCH = "DEVPATH=/aod_uevent";

    @Retention(RetentionPolicy.SOURCE)
    public @interface Key {
        public static final String CRASH_NODE = "crash";
        public static final String DURATION_NODE = "duration";
        public static final String ENABLED = "enabled";
        public static final String REJECT_ADSP_AOD = "reject_adsp_aod";
        public static final String VERSION = "version";
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface Result {
        public static final int AOD_PREPARING = 0;
        public static final int SET_BITMAP_CAPACITY_NOT_ENOUGH = 27;
        public static final int SET_BITMAP_FORMAT_NOT_ARGB = 25;
        public static final int SET_BITMAP_NAME_TOO_LONG = 24;
        public static final int SET_BITMAP_NULL_VALUE = 23;
        public static final int SET_BITMAP_PARAM_CHANGED = 28;
        public static final int SET_BITMAP_SIZE_CHANGED = 29;
        public static final int SET_BITMAP_SIZE_TOO_LARGE = 26;
        public static final int SET_BITMAP_STATUS = 21;
        public static final int SET_BITMAP_SUCCESS = 22;
        public static final int SET_CONFIG_CAPACITY_NOT_ENOUGH = 16;
        public static final int SET_CONFIG_KEY_EMPTY = 13;
        public static final int SET_CONFIG_KEY_TOO_LONG = 14;
        public static final int SET_CONFIG_STATUS = 11;
        public static final int SET_CONFIG_SUCCESS = 12;
        public static final int SET_CONFIG_VALUES_SIZE_CHANGED = 17;
        public static final int SET_CONFIG_VALUES_TOO_MUCH = 15;
        public static final int STATUS_FAILED = -1;
        public static final int STATUS_SUCCESS = 1;
    }
}
