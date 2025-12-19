package com.vivo.vspa;

import android.content.SharedPreferences;
import android.os.Bundle;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/* loaded from: classes.dex */
public class PrefModifier {
    public static void put(String name, Bundle data) {
        if (data == null || data.keySet() == null) {
            return;
        }
        Set<String> keys = data.keySet();
        SharedPreferences sp = GameSdkServer.getInstance().getAppContext().getSharedPreferences(name, 0);
        SharedPreferences.Editor editor = sp.edit();
        for (String key : keys) {
            Object value = data.get(key);
            if (value instanceof Integer) {
                editor.putInt(key, ((Integer) value).intValue());
            } else if (value instanceof String) {
                editor.putString(key, (String) value);
            } else if (value instanceof Float) {
                editor.putFloat(key, ((Float) value).floatValue());
            } else if (value instanceof Long) {
                editor.putLong(key, ((Long) value).longValue());
            } else if (value instanceof Boolean) {
                editor.putBoolean(key, ((Boolean) value).booleanValue());
            } else {
                VLog.e(VspaManager.TAG, String.format("VGTPrefHelper put error %s:%s", key, value));
            }
        }
        editor.commit();
    }

    public static void remove(String name, ArrayList<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return;
        }
        SharedPreferences sp = GameSdkServer.getInstance().getAppContext().getSharedPreferences(name, 0);
        SharedPreferences.Editor editor = sp.edit();
        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            String key = it.next();
            editor.remove(key);
        }
        editor.commit();
    }

    public static Bundle get(String name, ArrayList<String> keys) {
        Bundle result = new Bundle();
        if (keys == null || keys.isEmpty()) {
            return result;
        }
        SharedPreferences sp = GameSdkServer.getInstance().getAppContext().getSharedPreferences(name, 0);
        Map<String, ?> maps = sp.getAll();
        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            String key = it.next();
            Object value = maps.get(key);
            if (value instanceof Integer) {
                result.putInt(key, ((Integer) value).intValue());
            } else if (value instanceof String) {
                result.putString(key, (String) value);
            } else if (value instanceof Float) {
                result.putFloat(key, ((Float) value).floatValue());
            } else if (value instanceof Long) {
                result.putLong(key, ((Long) value).longValue());
            } else if (value instanceof Boolean) {
                result.putBoolean(key, ((Boolean) value).booleanValue());
            } else {
                VLog.e(VspaManager.TAG, String.format("VGTPrefHelper get error %s:%s", key, value));
            }
        }
        return result;
    }
}
