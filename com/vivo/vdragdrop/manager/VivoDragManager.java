package com.vivo.vdragdrop.manager;

import android.view.MotionEvent;
import android.view.View;
import com.vivo.common.utils.VLog;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;

/* loaded from: classes.dex */
public class VivoDragManager {
    private static final String TAG = "VivoDragManager";
    private static volatile VivoDragManager sVivoDragManager;
    private IDragManager mDragManager;

    private VivoDragManager() throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        initIDragManager();
    }

    public static VivoDragManager getInstance() {
        if (sVivoDragManager == null) {
            synchronized (VivoDragManager.class) {
                if (sVivoDragManager == null) {
                    sVivoDragManager = new VivoDragManager();
                }
            }
        }
        return sVivoDragManager;
    }

    public void triggerHandleDragAndDrop(View view, MotionEvent event) {
        if (this.mDragManager != null) {
            this.mDragManager.triggerHandleDragAndDrop(view, event);
        }
    }

    public void triggerPointerEvent(MotionEvent event) {
        if (this.mDragManager != null) {
            try {
                this.mDragManager.triggerPointerEvent(event);
            } catch (Exception e) {
                VLog.e(TAG, "triggerPointerEvent:" + e.getMessage());
            }
        }
    }

    public void onStateChange(int motionStateKey, boolean motionStateValue) {
        if (this.mDragManager != null) {
            try {
                this.mDragManager.onStateChange(motionStateKey, motionStateValue);
            } catch (Exception e) {
                VLog.e(TAG, "onStateChange:" + e.getMessage());
            }
        }
    }

    private IDragManager initIDragManager() throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        Object dragManager;
        try {
            Class c = Class.forName("com.vivo.vdragdrop.manager.DragManager");
            if (c == null) {
                VLog.d(TAG, "onAttachedToWindow:dragManager is null");
                dragManager = null;
            } else {
                Class[] clsArr = new Class[0];
                Method declaredMethod = c.getDeclaredMethod("getInstance", (Class[]) Arrays.copyOf(new Class[0], 0));
                declaredMethod.setAccessible(true);
                dragManager = declaredMethod.invoke(null, new Object[0]);
            }
        } catch (Exception e) {
            VLog.e(TAG, "onAttachedToWindow:" + e.getMessage());
        }
        if (dragManager == null) {
            return null;
        }
        Object instance = dragManager;
        if (instance instanceof IDragManager) {
            this.mDragManager = (IDragManager) instance;
        }
        return this.mDragManager;
    }
}
