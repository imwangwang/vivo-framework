package com.vivo.vdragdrop.util;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.HashMap;

/* loaded from: classes.dex */
public class ReflectUtils {
    private static final HashMap<String, Field> FIELD_CACHE = new HashMap<>();
    private static final String TAG = "ReflectUtils";

    private ReflectUtils() {
    }

    public static Class<?> getClass(String className) throws ClassNotFoundException {
        return Class.forName(className);
    }

    public static Class<?> classForName(String className) {
        try {
            return Class.forName(className);
        } catch (Exception e) {
            Logger.e(TAG, "[classForName] exception is " + e);
            return null;
        }
    }

    public static Object newInstance(String className) throws IllegalAccessException, InstantiationException, ClassNotFoundException {
        return getClass(className).newInstance();
    }

    public static <T> T newInstance(Class<T> clazz, Class<?>[] parameterTypes, Object... args) throws IllegalAccessException, NoSuchMethodException, InstantiationException, SecurityException, IllegalArgumentException, InvocationTargetException {
        Constructor<T> constructor = clazz.getConstructor(parameterTypes);
        constructor.setAccessible(true);
        return constructor.newInstance(args);
    }

    public static Object newInstance(String className, Class<?>[] parameterTypes, Object... initargs) throws IllegalAccessException, NoSuchMethodException, InstantiationException, SecurityException, ClassNotFoundException, IllegalArgumentException, InvocationTargetException {
        return newInstance(getClass(className), parameterTypes, initargs);
    }

    public static <T> T callObjectMethod(Object obj, Class<T> cls, String str, Class<?>[] clsArr, Object... objArr) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        Method method = obj.getClass().getMethod(str, clsArr);
        method.setAccessible(true);
        return (T) method.invoke(obj, objArr);
    }

    public static Object callObjectMethod(Object target, String methodStr, Class<?>[] parameterTypes, Object... values) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        Method method = target.getClass().getMethod(methodStr, parameterTypes);
        method.setAccessible(true);
        return method.invoke(target, values);
    }

    public static Object callObjectMethod(Object target, String methodStr) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        Method method = target.getClass().getMethod(methodStr, new Class[0]);
        method.setAccessible(true);
        return method.invoke(target, new Object[0]);
    }

    public static Object callObjectDeclaredMethod(Class<?> clazz, Object object, String methodName) throws Exception {
        Method method = clazz.getDeclaredMethod(methodName, new Class[0]);
        method.setAccessible(!Modifier.isPublic(method.getModifiers()));
        return method.invoke(object, new Object[0]);
    }

    public static Object getObjectClassField(Object target, Class targetClass, String field) throws IllegalAccessException, NoSuchFieldException, SecurityException, IllegalArgumentException {
        Field declaredField = targetClass.getDeclaredField(field);
        declaredField.setAccessible(true);
        return declaredField.get(target);
    }

    public static <T> T callStaticObjectMethod(Class<?> cls, Class<T> cls2, String str, Class<?>[] clsArr, Object... objArr) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        Method declaredMethod = cls.getDeclaredMethod(str, clsArr);
        declaredMethod.setAccessible(true);
        return (T) declaredMethod.invoke(null, objArr);
    }

    public static Object callStaticObjectMethod(Class<?> clazz, String method, Class<?>[] parameterTypes, Object... values) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        Method declaredMethod = clazz.getDeclaredMethod(method, parameterTypes);
        declaredMethod.setAccessible(true);
        return declaredMethod.invoke(null, values);
    }

    public static Object callStaticObjectMethod(Class<?> clazz, String method) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        Method declaredMethod = clazz.getDeclaredMethod(method, new Class[0]);
        declaredMethod.setAccessible(true);
        return declaredMethod.invoke(null, new Object[0]);
    }

    public static Object callCallbackMethod(Object target, String method, String callbackName, InvocationHandler handler) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        Class<?> clazz = target.getClass();
        Class<?> callbackCls = getClass(callbackName);
        Object object = Proxy.newProxyInstance(ReflectUtils.class.getClassLoader(), new Class[]{callbackCls}, handler);
        Method declaredMethod = clazz.getDeclaredMethod(method, callbackCls);
        declaredMethod.setAccessible(true);
        return declaredMethod.invoke(target, object);
    }

    public static void setObjectField(Object target, String field, Object value) throws IllegalAccessException, NoSuchFieldException, SecurityException, IllegalArgumentException {
        Field declaredField = target.getClass().getDeclaredField(field);
        declaredField.setAccessible(true);
        declaredField.set(target, value);
    }

    public static void setStaticObjectField(Class<?> clazz, String field, Object value) throws IllegalAccessException, NoSuchFieldException, SecurityException, IllegalArgumentException {
        Field declaredField = clazz.getDeclaredField(field);
        declaredField.setAccessible(true);
        declaredField.set(null, value);
    }

    public static Object getObjectField(Object target, String field) throws IllegalAccessException, NoSuchFieldException, SecurityException, IllegalArgumentException {
        Field declaredField = target.getClass().getDeclaredField(field);
        declaredField.setAccessible(true);
        return declaredField.get(target);
    }

    public static Object getObjectPublicField(Object target, String field) throws IllegalAccessException, NoSuchFieldException, SecurityException, IllegalArgumentException {
        Field declaredField = target.getClass().getField(field);
        return declaredField.get(target);
    }

    public static Object getStaticObjectField(Class<?> clazz, String field) throws IllegalAccessException, NoSuchFieldException, SecurityException, IllegalArgumentException {
        Field declaredField = clazz.getDeclaredField(field);
        declaredField.setAccessible(true);
        return declaredField.get(null);
    }

    public static Field findField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        String fullFieldName = clazz.getName() + '#' + fieldName;
        synchronized (FIELD_CACHE) {
            if (FIELD_CACHE.containsKey(fullFieldName)) {
                Field field = FIELD_CACHE.get(fullFieldName);
                if (field != null) {
                    return field;
                }
                throw new NoSuchFieldException(fullFieldName);
            }
            try {
                Field field2 = findFieldRecursiveImpl(clazz, fieldName);
                field2.setAccessible(true);
                synchronized (FIELD_CACHE) {
                    FIELD_CACHE.put(fullFieldName, field2);
                }
                return field2;
            } catch (NoSuchFieldException e) {
                synchronized (FIELD_CACHE) {
                    FIELD_CACHE.put(fullFieldName, null);
                    throw e;
                }
            }
        }
    }

    public static class SystemProperties {
        private static final String CLASS_NAME = "android.os.SystemProperties";
        private static final String TAG = "SystemProperties";

        public static String get(String key) {
            return get(key, "");
        }

        public static String get(String key, String defaultValue) {
            try {
                Class<?> c = ReflectUtils.getClass(CLASS_NAME);
                String value = (String) ReflectUtils.callStaticObjectMethod(c, "get", new Class[]{String.class, String.class}, key, defaultValue);
                return value;
            } catch (Exception var4) {
                Logger.e(TAG, "SystemProperties get ex:" + var4.getMessage());
                return defaultValue;
            }
        }

        public static void set(String key, String value) {
            try {
                Class<?> c = ReflectUtils.getClass(CLASS_NAME);
            } catch (Exception var3) {
                Logger.e(TAG, "SystemProperties set ex:" + var3.getMessage());
            }
        }
    }

    private static Field findFieldRecursiveImpl(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        try {
            return clazz.getDeclaredField(fieldName);
        } catch (NoSuchFieldException e) {
            Class<?> clazz2 = clazz.getSuperclass();
            if (clazz2 == null || clazz2.equals(Object.class)) {
                throw e;
            }
            return findFieldRecursiveImpl(clazz2, fieldName);
        }
    }

    public static boolean isAssignable(Class<?> cls, Class<?> toClass) {
        if (toClass == null) {
            return false;
        }
        if (cls == null) {
            if (toClass.isPrimitive()) {
                return false;
            }
            return true;
        }
        if (cls.equals(toClass)) {
            return true;
        }
        if (!cls.isPrimitive()) {
            return toClass.isAssignableFrom(cls);
        }
        if (!toClass.isPrimitive()) {
            return false;
        }
        if (Integer.TYPE.equals(cls)) {
            if (Long.TYPE.equals(toClass) || Float.TYPE.equals(toClass)) {
                return true;
            }
            boolean z = Double.TYPE.equals(toClass);
            return z;
        }
        if (Long.TYPE.equals(cls)) {
            if (Float.TYPE.equals(toClass)) {
                return true;
            }
            boolean z2 = Double.TYPE.equals(toClass);
            return z2;
        }
        if (Boolean.TYPE.equals(cls) || Double.TYPE.equals(cls)) {
            return false;
        }
        if (Float.TYPE.equals(cls)) {
            return Double.TYPE.equals(toClass);
        }
        if (Character.TYPE.equals(cls)) {
            if (Integer.TYPE.equals(toClass) || Long.TYPE.equals(toClass) || Float.TYPE.equals(toClass)) {
                return true;
            }
            boolean z3 = Double.TYPE.equals(toClass);
            return z3;
        }
        if (Short.TYPE.equals(cls)) {
            if (Integer.TYPE.equals(toClass) || Long.TYPE.equals(toClass) || Float.TYPE.equals(toClass)) {
                return true;
            }
            boolean z4 = Double.TYPE.equals(toClass);
            return z4;
        }
        if (!Byte.TYPE.equals(cls)) {
            return false;
        }
        if (Short.TYPE.equals(toClass) || Integer.TYPE.equals(toClass) || Long.TYPE.equals(toClass) || Float.TYPE.equals(toClass)) {
            return true;
        }
        boolean z5 = Double.TYPE.equals(toClass);
        return z5;
    }

    private static Object checkFieldValue(Object value, Class<?> fieldClazz) throws IllegalArgumentException {
        if (fieldClazz == Void.class) {
            throw new IllegalArgumentException("fieldClazz");
        }
        if (value == null) {
            return null;
        }
        if (fieldClazz == null || isAssignable(value.getClass(), fieldClazz)) {
            return value;
        }
        throw new IllegalArgumentException("fieldClazz");
    }

    private static <T> T getObjectReferenceField(Object obj, String str, Class<T> cls) throws IllegalAccessException, NoSuchFieldException, IllegalArgumentException {
        return (T) checkFieldValue(findField(obj.getClass(), str).get(obj), cls);
    }
}
