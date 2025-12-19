package vivo.app.gfxdisp;

import android.app.ActivityThread;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.content.res.ResourcesImpl;
import android.graphics.Bitmap;
import android.graphics.Insets;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.SystemProperties;
import android.util.DisplayMetrics;
import android.util.FtFeature;
import android.util.TypedValue;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VivoGfxDisplayManager extends AbsVivoGfxDisplayManager {
    public static final String TAG = "VivoGfxDisplayManager";
    private static int sLoadDensityDpi;
    public static final boolean DEBUG = "1".equals(SystemProperties.get("persist.sys.ddcdebug", "0"));
    private static VivoGfxDisplayManager sInstance = null;
    public static float mAppScale = 1.0f;
    public static final boolean mSupportPemDDC = FtFeature.isFeatureSupport("vivo.software.pem.ddc");
    public static final boolean mNoSupportPemDDC = !mSupportPemDDC;

    public static VivoGfxDisplayManager getInstance() {
        if (sInstance == null) {
            sInstance = new VivoGfxDisplayManager();
        }
        return sInstance;
    }

    public void test(String msg) {
        VLog.d(TAG, "VivoEventManager test msg " + msg);
    }

    public void setScaleAppInfo(float scale) {
        mAppScale = scale;
    }

    public float getScaleAppInfo() {
        return mAppScale;
    }

    public void setLoadDensityDpi(int dpi) {
        sLoadDensityDpi = dpi;
    }

    public int getDensityDpi(int density) {
        return (mNoSupportPemDDC || sLoadDensityDpi == 0) ? density : sLoadDensityDpi;
    }

    public boolean interceptUpdate(int densityDpi, float scale) {
        if (mSupportPemDDC && scale != 1.0f) {
            DisplayMetrics.DENSITY_DEVICE = densityDpi;
            Bitmap.setDefaultDensity(densityDpi);
            sLoadDensityDpi = (int) ((densityDpi / scale) + 0.5f);
            return true;
        }
        return false;
    }

    public void clearPreloadedDrawables(Configuration configuration) {
        if (configuration != null && mSupportPemDDC && configuration.densityDpi != DisplayMetrics.DENSITY_DEVICE && ResourcesImpl.sPreloadedDrawables != null) {
            EmptyConstant emptyConstant = new EmptyConstant();
            for (int i = 0; i < ResourcesImpl.sPreloadedDrawables[0].size(); i++) {
                ResourcesImpl.sPreloadedDrawables[0].setValueAt(i, emptyConstant);
            }
            for (int i2 = 0; i2 < ResourcesImpl.sPreloadedDrawables[1].size(); i2++) {
                ResourcesImpl.sPreloadedDrawables[1].setValueAt(i2, emptyConstant);
            }
        }
    }

    public Drawable loadDrawable(Drawable dr, Resources wrapper, TypedValue value, int id, int density, Drawable.ConstantState cs, long key, Configuration config, ResourcesImpl res) {
        Drawable.ConstantState newCs;
        if (mSupportPemDDC && dr == null && -123456 == cs.getChangingConfigurations() && (dr = res.loadDrawableForCookie(wrapper, value, id, density)) != null && (newCs = dr.getConstantState()) != null) {
            ResourcesImpl.sPreloadedDrawables[config.getLayoutDirection()].put(key, newCs);
        }
        return dr;
    }

    private static final class EmptyConstant extends Drawable.ConstantState {
        public static final int ID = -123456;

        private EmptyConstant() {
        }

        @Override // android.graphics.drawable.Drawable.ConstantState
        public Drawable newDrawable() {
            return null;
        }

        @Override // android.graphics.drawable.Drawable.ConstantState
        public int getChangingConfigurations() {
            return ID;
        }
    }

    public Rect updateFrame(Rect frame) {
        if (mAppScale == 1.0f) {
            return frame;
        }
        float appScale = (float) (1.0d / mAppScale);
        Rect tempFrame = new Rect(frame);
        tempFrame.scale(appScale);
        return tempFrame;
    }

    public Insets updateInsets(Insets insets) {
        if (mAppScale == 1.0f) {
            return insets;
        }
        int left = (int) ((insets.left * mAppScale) + 0.5d);
        int top = (int) ((insets.top * mAppScale) + 0.5d);
        int right = (int) ((insets.right * mAppScale) + 0.5d);
        int bottom = (int) ((insets.bottom * mAppScale) + 0.5d);
        Insets insets2 = Insets.NONE;
        return Insets.of(left, top, right, bottom);
    }

    public void changeOutRect(ActivityThread thread, Rect outRect) {
        if (mSupportPemDDC && thread != null) {
            outRect.scale(mAppScale);
        }
    }
}
