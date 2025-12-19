package android.view;

import android.graphics.Rect;
import android.os.Build;
import android.os.SystemProperties;
import android.text.TextUtils;
import com.vivo.common.utils.VLog;
import com.vivo.vspa.VivoPerf;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import vivo.app.adaptiveui.manager.AdaptiveUiManager;

/* loaded from: classes.dex */
public class VivoViewGroupImpl implements IVivoViewGroup {
    private static boolean DEBUG = false;
    private static final String TAG = "ViewGroup";
    private boolean isSmoothScrollInit;
    private Method mScrollToPosition;
    private boolean mSkipScrollTopBack = false;
    private Method mSmoothScroll;
    private Method mSmoothScrollTo;
    private Method mSpecialSmoothScrollTo;
    private ViewGroup mViewGroup;

    public VivoViewGroupImpl(ViewGroup viewGroup) {
        this.mViewGroup = viewGroup;
    }

    public void init(Object object) {
        new VivoPerf().init(object);
    }

    static {
        DEBUG = SystemProperties.get("persist.sys.log.ctrl", "no").equals("yes") || Build.TYPE.equals("eng");
    }

    public boolean onKeyScrollTopBack() throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        if (!this.isSmoothScrollInit) {
            try {
                this.mSmoothScroll = this.mViewGroup.getClass().getMethod("smoothScrollToPosition", Integer.TYPE);
            } catch (Exception e) {
                VLog.d(TAG, "onKeyScrollTopBack reflect NoSuchMethodException:" + e.getMessage());
            }
            try {
                this.mScrollToPosition = this.mViewGroup.getClass().getMethod("scrollToPosition", Integer.TYPE);
            } catch (Exception e2) {
                VLog.d(TAG, "onKeyScrollTopBack reflect NoSuchMethodException:" + e2.getMessage());
            }
            try {
                this.mSmoothScrollTo = this.mViewGroup.getClass().getMethod("smoothScrollTo", Integer.TYPE, Integer.TYPE);
            } catch (Exception e3) {
                VLog.d(TAG, "onKeyScrollTopBack reflect NoSuchMethodException:" + e3.getMessage());
            }
            if (this.mSmoothScroll == null && this.mScrollToPosition == null && this.mSmoothScrollTo == null) {
                try {
                    String activityName = AdaptiveUiManager.getInstance().getViewActivityName(this.mViewGroup);
                    String methodName = null;
                    if (activityName != null) {
                        methodName = AdaptiveUiManager.getInstance().getCustomActivityInfo(activityName, this.mViewGroup.getClass().getName());
                    }
                    if (methodName != null) {
                        this.mSpecialSmoothScrollTo = this.mViewGroup.getClass().getMethod(methodName, Integer.TYPE);
                    }
                } catch (Exception e4) {
                    VLog.d(TAG, "onKeyScrollTopBack reflect NoSuchMethodException:" + e4.getMessage());
                }
            }
            this.isSmoothScrollInit = true;
        }
        if (DEBUG) {
            VLog.d(TAG, "onKeyScrollTopBack tagetView:" + this.mViewGroup.getClass().getName() + " ,mSmoothScroll:" + this.mSmoothScroll + " ,mScrollToPosition:" + this.mScrollToPosition + " ,mSmoothScrollTo:" + this.mSmoothScrollTo + ", mSpecialSmoothScrollTo:" + this.mSpecialSmoothScrollTo);
        }
        try {
            int scrollOffset = this.mViewGroup.computeVerticalScrollOffset();
            int scrollExtent = this.mViewGroup.computeVerticalScrollExtent();
            if (this.mViewGroup.getChildCount() > 0 && this.mViewGroup.getChildAt(0) != null && this.mViewGroup.getChildAt(0).getHeight() == scrollExtent) {
                if (!this.mSkipScrollTopBack && !isViewContiainsString(this.mViewGroup, "ViewPager")) {
                    if (!this.mViewGroup.getHaveChildScrollTopBack()) {
                        VLog.d(TAG, "onKeyScrollTopBack return because the whole page scroll.");
                        return false;
                    }
                    VLog.d(TAG, "onKeyScrollTopBack does not return while the whole page scroll for the childViewScrollTopBack");
                }
                if (!this.mSkipScrollTopBack) {
                    this.mSkipScrollTopBack = true;
                }
                VLog.d(TAG, "onKeyScrollTopBack return because the whole viewpager scroll.");
                return false;
            }
            if (scrollOffset > scrollExtent * 3 && this.mScrollToPosition != null && this.mSmoothScroll != null) {
                this.mScrollToPosition.invoke(this.mViewGroup, Integer.valueOf(this.mViewGroup.getChildCount() * 3));
                if (DEBUG) {
                    VLog.d(TAG, "onKeyScrollTopBack mScrollToPosition invork:" + this.mScrollToPosition + "， scrollOffset：" + scrollOffset + ", scrollExtent:" + scrollExtent);
                }
            }
            if (this.mSmoothScroll != null) {
                if (DEBUG) {
                    VLog.d(TAG, "onKeyScrollTopBack mSmoothScroll invork:" + this.mSmoothScroll);
                }
                this.mSmoothScroll.invoke(this.mViewGroup, 0);
                return true;
            }
            if (this.mSmoothScrollTo != null) {
                if (DEBUG) {
                    VLog.d(TAG, "onKeyScrollTopBack mSmoothScrollTo invork:" + this.mSmoothScrollTo);
                }
                this.mSmoothScrollTo.invoke(this.mViewGroup, 0, 0);
                return true;
            }
            if (this.mScrollToPosition != null) {
                if (DEBUG) {
                    VLog.d(TAG, "onKeyScrollTopBack mScrollToPosition invork:" + this.mScrollToPosition);
                }
                this.mScrollToPosition.invoke(this.mViewGroup, 0);
                return true;
            }
            if (this.mSpecialSmoothScrollTo != null) {
                if (DEBUG) {
                    VLog.d(TAG, "onKeyScrollTopBack mSpecialSmoothScrollTo invork:" + this.mSpecialSmoothScrollTo);
                }
                this.mSpecialSmoothScrollTo.invoke(this.mViewGroup, 0);
                return true;
            }
            if (DEBUG) {
                VLog.d(TAG, "onKeyScrollTopBack View.scrollTo invork:" + this.mViewGroup.getClass().getName());
            }
            this.mViewGroup.scrollTo(0, 0);
            return true;
        } catch (Exception e5) {
            VLog.e(TAG, "onKeyScrollTopBack invork error: " + e5.getMessage());
            return false;
        }
    }

    public boolean canScrollTopBack() {
        if (this.mViewGroup.getVisibility() != 0 || !this.mViewGroup.canScrollVertically(-1) || this.mViewGroup.computeVerticalScrollRange() == this.mViewGroup.getMeasuredHeight()) {
            return false;
        }
        int[] locationOnScreen = new int[2];
        this.mViewGroup.getLocationOnScreen(locationOnScreen);
        Rect winowFrame = new Rect();
        this.mViewGroup.getWindowDisplayFrame(winowFrame);
        return locationOnScreen[0] < winowFrame.right && locationOnScreen[0] + this.mViewGroup.getMeasuredWidth() > winowFrame.left;
    }

    private boolean isViewContiainsString(View view, String str) {
        if (view == null) {
            return false;
        }
        String exclude = View.class.getName();
        for (Class cls = view.getClass(); cls != null; cls = cls.getSuperclass()) {
            String className = cls.getName();
            if (className.contains(str)) {
                return true;
            }
            if (TextUtils.equals(className, exclude)) {
                return false;
            }
        }
        return false;
    }
}
