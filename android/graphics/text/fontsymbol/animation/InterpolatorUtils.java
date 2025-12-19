package android.graphics.text.fontsymbol.animation;

import android.view.animation.AccelerateInterpolator;
import android.view.animation.AnticipateInterpolator;
import android.view.animation.Interpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/* loaded from: classes.dex */
public class InterpolatorUtils {
    static InterpolatorUtils instance = new InterpolatorUtils();
    private final Map<Integer, Interpolator> easeMap = new ConcurrentHashMap();

    private InterpolatorUtils() {
    }

    public static Interpolator getInterpolator(int easeType) {
        return instance.easeMap.computeIfAbsent(Integer.valueOf(easeType), new Function() { // from class: android.graphics.text.fontsymbol.animation.InterpolatorUtils$$ExternalSyntheticLambda0
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return InterpolatorUtils.getInterpolatorByType(((Integer) obj).intValue());
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Interpolator getInterpolatorByType(int type) {
        switch (type) {
            case 4:
                return new AccelerateInterpolator();
            case 13:
                return new OvershootInterpolator(2.0f);
            case 14:
                return new AnticipateInterpolator(2.0f);
            default:
                return new LinearInterpolator();
        }
    }
}
