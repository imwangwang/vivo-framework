package com.vivo.vspa;

import android.os.SystemProperties;
import android.widget.IVivoOverScrollerListener;
import android.widget.OverScroller;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/* loaded from: classes.dex */
public class VivoPerf implements IVivoOverScrollerListener {
    Field mScroller = null;
    Field mViewFlinger = null;
    Field mScrollListener = null;
    boolean isEffect = false;
    private Object mOptView = null;
    private OverScroller mOverScroller = null;
    private int mThreshold = DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS;
    boolean mLowSpeed = false;
    Class mRealClass = null;

    public void init(Object view) {
        if (view == null || !VspaManager.getInstance().isNeedScrollOpt()) {
            return;
        }
        this.mOptView = view;
        this.mThreshold = SystemProperties.getInt("persist.debug.fling_threshold", DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS);
    }

    public boolean isRecyclerView() throws IllegalAccessException, IllegalArgumentException {
        try {
            Class clazz = this.mOptView.getClass();
            if (!clazz.toString().contains("RecyclerView")) {
                return false;
            }
            while (clazz != null) {
                try {
                    this.mViewFlinger = clazz.getDeclaredField("mViewFlinger");
                    this.mRealClass = clazz;
                    this.mScrollListener = clazz.getDeclaredField("mScrollListener");
                    break;
                } catch (Exception e) {
                    clazz = clazz.getSuperclass();
                }
            }
            this.mViewFlinger.setAccessible(true);
            this.mViewFlinger.get(this.mOptView);
            this.mScrollListener.setAccessible(true);
            try {
                this.mScroller = this.mViewFlinger.get(this.mOptView).getClass().getDeclaredField("mScroller");
                this.mScroller.setAccessible(true);
                try {
                    this.mOverScroller = (OverScroller) this.mScroller.get(this.mViewFlinger.get(this.mOptView));
                } catch (IllegalAccessException | IllegalArgumentException | SecurityException e2) {
                    this.mOverScroller = null;
                }
                return true;
            } catch (IllegalAccessException | IllegalArgumentException | NoSuchFieldException | SecurityException e3) {
                Field[] fields = this.mViewFlinger.get(this.mOptView).getClass().getDeclaredFields();
                for (Field field : fields) {
                    String type = field.getGenericType().toString();
                    if (type.contains("android.widget.OverScroller")) {
                        this.mScroller = field;
                        this.mScroller.setAccessible(true);
                        try {
                            this.mOverScroller = (OverScroller) this.mScroller.get(this.mViewFlinger.get(this.mOptView));
                        } catch (IllegalAccessException | IllegalArgumentException | SecurityException e4) {
                            this.mOverScroller = null;
                        }
                        return true;
                    }
                }
                return false;
            }
        } catch (Exception e5) {
            return false;
        }
    }

    public void setScrollState() throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        try {
            if (this.mOptView != null && this.mRealClass != null) {
                Method setScrollState = this.mRealClass.getDeclaredMethod("dispatchOnScrollStateChanged", Integer.TYPE);
                setScrollState.setAccessible(true);
                setScrollState.invoke(this.mOptView, 0);
            }
        } catch (Exception e) {
        }
    }

    public void onFling(float vel) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (this.isEffect) {
            boolean isLowSpeed = vel < ((float) this.mThreshold);
            if (!this.mLowSpeed && isLowSpeed) {
                setScrollState();
            }
            this.mLowSpeed = isLowSpeed;
        }
    }

    public void onFlingStart() {
        this.mLowSpeed = false;
    }

    public void onFlingEnd() {
        this.mLowSpeed = true;
    }
}
