package com.vivo.vdragdrop.util;

import android.content.Context;
import android.text.TextUtils;
import android.util.FtDeviceInfo;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.Executor;

/* loaded from: classes.dex */
public class DeviceUtils {
    public static final String DEVICE_STATE_CALLBACK_CLASS_NAME = "android.hardware.devicestate.DeviceStateManager$DeviceStateCallback";
    public static final String DEVICE_STATE_MANAGER_CLASS_NAME = "android.hardware.devicestate.DeviceStateManager";
    private static final String TAG = "DeviceUtils";

    private DeviceUtils() {
    }

    public static boolean isXFlipDevice() {
        try {
            String deviceType = FtDeviceInfo.getDeviceType();
            return TextUtils.equals("flip", deviceType);
        } catch (Exception e) {
            Logger.e(TAG, "[isXFlipDevice] exception " + e);
            return false;
        }
    }

    public static void registerDeviceStateCallback(Context context, Object callbackProxy) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        try {
            Logger.d(TAG, "[registerDeviceStateCallback] start " + callbackProxy);
            Class<?> deviceStateManagerClazz = Class.forName(DEVICE_STATE_MANAGER_CLASS_NAME);
            Object deviceStateManagerInstance = context.getSystemService(deviceStateManagerClazz);
            Class<?> deviceStateCallbackClazz = Class.forName(DEVICE_STATE_CALLBACK_CLASS_NAME);
            Method registerCallback = deviceStateManagerInstance.getClass().getMethod("registerCallback", Executor.class, deviceStateCallbackClazz);
            registerCallback.invoke(deviceStateManagerInstance, context.getMainExecutor(), callbackProxy);
        } catch (Exception e) {
            Logger.e(TAG, "[registerDeviceStateCallback] exception is " + e.getCause());
        }
    }

    public static void unregisterDeviceStateCallback(Context context, Object callbackProxy) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        try {
            Logger.d(TAG, "[unregisterDeviceStateCallback] start " + callbackProxy);
            Class<?> deviceStateManagerClazz = Class.forName(DEVICE_STATE_MANAGER_CLASS_NAME);
            Object deviceStateManagerInstance = context.getSystemService(deviceStateManagerClazz);
            Class<?> deviceStateCallbackClazz = Class.forName(DEVICE_STATE_CALLBACK_CLASS_NAME);
            Method registerCallback = deviceStateManagerInstance.getClass().getMethod("unregisterCallback", deviceStateCallbackClazz);
            registerCallback.invoke(deviceStateManagerInstance, callbackProxy);
        } catch (Exception e) {
            Logger.e(TAG, "[unregisterDeviceStateCallback] exception is " + e.getCause());
        }
    }
}
