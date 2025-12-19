package android.view.animation;

import android.content.Context;
import android.content.res.Resources;
import android.util.AttributeSet;

/* loaded from: classes.dex */
public class VivoAnimationUtilsImpl implements IVivoAnimationUtils {
    static final String TAG = "VivoAnimationUtilsImpl";
    private static String mTargetPackageName;

    public void dummy() {
    }

    public static Animation loadAnimation(Context context, int id, String packageName) throws Resources.NotFoundException {
        mTargetPackageName = packageName;
        Animation anim = AnimationUtils.loadAnimation(context, id);
        mTargetPackageName = null;
        return anim;
    }

    public Animation createAnimationFromXml(Context c, AttributeSet attrs, String name) {
        if ("translate_ref".equals(name)) {
            return new TranslateAnimationRefPos(c, attrs);
        }
        if ("translate_evade".equals(name)) {
            return new TranslateAnimationEvade(c, attrs, mTargetPackageName);
        }
        return null;
    }

    public BaseInterpolator createInterpolatorFromXml(String name) {
        if ("vivoAccelerateDecelerateInterpolator".equals(name)) {
            return new VivoAccelerateDecelerateInterpolator();
        }
        return null;
    }
}
