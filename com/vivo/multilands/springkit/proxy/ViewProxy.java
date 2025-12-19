package com.vivo.multilands.springkit.proxy;

import android.view.SurfaceControl;
import android.view.View;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/* loaded from: classes.dex */
public class ViewProxy {
    public static final String[] methodsName = {"createRootWindowAnimationLeash", "destroyRootWindowAnimationLeash", "updateWindowAnimationLeashPosition"};
    private Map<String, Method> mMethodsMap = new ConcurrentHashMap();
    private final View mView;

    public ViewProxy(View view) {
        this.mView = view;
    }

    public boolean checkValid() throws SecurityException {
        try {
            Method[] methods = this.mView.getClass().getMethods();
            ArrayList<String> names = new ArrayList<>();
            for (Method method : methods) {
                names.add(method.getName());
            }
            for (String name : methodsName) {
                if (!names.contains(name)) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private Method getMethod(String name, Class<?>... parameterTypes) throws IllegalAccessException, NoSuchMethodException, SecurityException, InvocationTargetException {
        Method m = this.mMethodsMap.get(name);
        if (m == null) {
            Method m2 = View.class.getMethod(name, parameterTypes);
            this.mMethodsMap.put(name, m2);
            return m2;
        }
        return m;
    }

    public SurfaceControl createRootWindowAnimationLeash() {
        try {
            return (SurfaceControl) getMethod("createRootWindowAnimationLeash", new Class[0]).invoke(this.mView, new Object[0]);
        } catch (Exception e) {
            return null;
        }
    }

    public void destroyRootWindowAnimationLeash() throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        try {
            getMethod("destroyRootWindowAnimationLeash", new Class[0]).invoke(this.mView, new Object[0]);
        } catch (Exception e) {
        }
    }

    public void updateWindowAnimationLeashPosition(int x, int y) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        try {
            getMethod("updateWindowAnimationLeashPosition", Integer.TYPE, Integer.TYPE).invoke(this.mView, Integer.valueOf(x), Integer.valueOf(y));
        } catch (Exception e) {
        }
    }
}
