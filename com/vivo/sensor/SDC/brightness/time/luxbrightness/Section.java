package com.vivo.sensor.SDC.brightness.time.luxbrightness;

import android.telephony.VivoDisconnectCause;
import com.vivo.services.cipher.utils.SecurityKeyException;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/* loaded from: classes.dex */
public class Section {
    public static final String LEVEL_UNKNOW = "b0";
    public static final LinkedHashMap<String, Integer[]> LUX_LEVEL_RANGE_MAP = new LinkedHashMap<String, Integer[]>() { // from class: com.vivo.sensor.SDC.brightness.time.luxbrightness.Section.1
        {
            put("x1", new Integer[]{-1, 0});
            put("x2", new Integer[]{0, 3});
            put("x3", new Integer[]{3, 5});
            put("x4", new Integer[]{5, 8});
            put("x5", new Integer[]{8, 12});
            put("x6", new Integer[]{12, 15});
            put("x7", new Integer[]{15, 20});
            put("x8", new Integer[]{20, 30});
            put("x9", new Integer[]{30, 50});
            put("x10", new Integer[]{50, 200});
            put("x11", new Integer[]{200, 500});
            put("x12", new Integer[]{500, 2000});
            Integer numValueOf = Integer.valueOf(DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS);
            put("x13", new Integer[]{2000, numValueOf});
            put("x14", new Integer[]{numValueOf, 30000});
            put("x15", new Integer[]{30000, 500000});
        }
    };
    public static final LinkedHashMap<String, Integer[]> BRIGHTNESS_LEVEL_RANGE_MAP = new LinkedHashMap<String, Integer[]>() { // from class: com.vivo.sensor.SDC.brightness.time.luxbrightness.Section.2
        {
            put("n1", new Integer[]{0, 2});
            put("n2", new Integer[]{2, 5});
            put("n3", new Integer[]{5, 10});
            put("n4", new Integer[]{10, 20});
            put("n5", new Integer[]{20, 35});
            put("n6", new Integer[]{35, 55});
            put("n7", new Integer[]{55, 85});
            put("n8", new Integer[]{85, 105});
            Integer numValueOf = Integer.valueOf(SecurityKeyException.SK_ERROR_CRYPTO_HEADER);
            put("n9", new Integer[]{105, numValueOf});
            put("n10", new Integer[]{numValueOf, 270});
            put("n11", new Integer[]{270, 550});
            put("n12", new Integer[]{550, Integer.valueOf(VivoDisconnectCause.CAUSE_MOVED_PERMANENTLY)});
        }
    };
    public static final LinkedHashMap<String, Integer> USED_TIME_MAP = new LinkedHashMap<String, Integer>() { // from class: com.vivo.sensor.SDC.brightness.time.luxbrightness.Section.3
        {
            put("lux_brightness_used_time", 1);
            put("folded_lux_brightness_used_time", 2);
            put("unfold_lux_brightness_used_time", 3);
            put("brightness_used_time", 4);
            put("folded_brightness_used_time", 5);
            put("unfold_brightness_used_time", 6);
        }
    };

    public static String binarySearch(LinkedHashMap<String, Integer[]> map, int value) {
        List<String> keys = new ArrayList<>(map.keySet());
        int start = 0;
        int end = keys.size() - 1;
        int result = -1;
        while (true) {
            if (start > end) {
                break;
            }
            int mid = ((end - start) / 2) + start;
            Integer[] range = map.get(keys.get(mid));
            if (range.length != 2) {
                return LEVEL_UNKNOW;
            }
            if (range[0].intValue() < value && value <= range[1].intValue()) {
                result = mid;
                break;
            }
            if (value > range[1].intValue()) {
                start = mid + 1;
            } else {
                end = mid - 1;
            }
        }
        if (result == -1) {
            return LEVEL_UNKNOW;
        }
        return keys.get(result);
    }
}
