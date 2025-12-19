package com.vivo.vdragdrop.constant;

import com.vivo.vdragdrop.util.Logger;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

/* loaded from: classes.dex */
public class FrameworkVersionConstant {
    private static final String FRAMEWORK_VERSION_CONSTANT_CLASS_FOR_NAME = "com.vivo.vdragdrop.constant.FrameworkVersionConstant";
    private static final String FRAMEWORK_VERSION_CONSTANT_MAP_NAME = "sModuleVersionMap";
    public static final String KEY_FRAME_WORK_VERSION_MAIN = "framework";
    public static final String KEY_SMALL_WINDOW_VERSION_MAIN = "smallWindow";
    public static final String KEY_SPLIT_SCREEN_MAIN = "splitScreen";
    public static final String KEY_UPGRADE_TEST_VERSION_MAIN = "upgradeTest";
    public static final String KEY_UPGRADE_TEST_VERSION_FUNC = "upgradeTestFunc";
    public static final String KEY_FRAMEWORK_BACKGROUND_SERVICE_VERSION_MAIN = "backgroundService";
    private static final Map<String, Integer> sModuleVersionMap = Map.ofEntries(Map.entry(KEY_FRAME_WORK_VERSION_MAIN, 1), Map.entry(KEY_SMALL_WINDOW_VERSION_MAIN, 1), Map.entry(KEY_SPLIT_SCREEN_MAIN, 1), Map.entry(KEY_UPGRADE_TEST_VERSION_MAIN, 1), Map.entry(KEY_UPGRADE_TEST_VERSION_FUNC, 1), Map.entry(KEY_FRAMEWORK_BACKGROUND_SERVICE_VERSION_MAIN, 1));
    private static final Map<String, Integer> sClientModuleVersionMap = new HashMap();

    public static int getModuleVersion(String key) {
        if (sClientModuleVersionMap.isEmpty()) {
            reflectVersionMapFromFrameWork();
        }
        if (sClientModuleVersionMap.containsKey(key)) {
            return sClientModuleVersionMap.get(key).intValue();
        }
        return 0;
    }

    private static void reflectVersionMapFromFrameWork() {
        try {
            Class<?> clazz = Class.forName(FRAMEWORK_VERSION_CONSTANT_CLASS_FOR_NAME);
            Field field = clazz.getDeclaredField(FRAMEWORK_VERSION_CONSTANT_MAP_NAME);
            field.setAccessible(true);
            Map<String, Integer> map = (Map) field.get(null);
            if (map != null && !map.isEmpty()) {
                map.forEach(new BiConsumer() { // from class: com.vivo.vdragdrop.constant.FrameworkVersionConstant$$ExternalSyntheticLambda0
                    @Override // java.util.function.BiConsumer
                    public final void accept(Object obj, Object obj2) {
                        FrameworkVersionConstant.lambda$reflectVersionMapFromFrameWork$0((String) obj, (Integer) obj2);
                    }
                });
            }
        } catch (Throwable e) {
            Logger.e("FrameworkVersionConstant", "reflectVersionMapFromFrameWork:" + e.getMessage());
        }
    }

    static /* synthetic */ void lambda$reflectVersionMapFromFrameWork$0(String key, Integer value) {
        sClientModuleVersionMap.put(key.toUpperCase(), value);
        Logger.d("FrameworkVersionConstant", "reflectVersionMapFromFrameWork:key：" + key + ",value:" + value);
    }
}
