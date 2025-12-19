package android.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import com.vivo.common.widget.BlurRenderView;
import java.io.IOException;

/* loaded from: classes.dex */
public class VivoMwCommonUtils {
    public static void blurBitmap(Context context, Bitmap image, float radius) throws IOException {
        if (image == null || image.isRecycled()) {
            return;
        }
        BlurRenderView.doStackBlur(image, image.getWidth(), image.getHeight(), (int) radius, 1.0f);
    }

    private static Bitmap scaleBitmap(Bitmap image, float scale) {
        Matrix matrix = new Matrix();
        matrix.setScale(scale, scale);
        return Bitmap.createBitmap(image, 0, 0, image.getWidth(), image.getHeight(), matrix, true);
    }

    public static Bitmap blurBitmap(Context context, Bitmap source, float scale, float radius) throws IOException {
        Matrix matrix = new Matrix();
        matrix.setScale(scale, scale);
        Bitmap tmp = Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(), matrix, true);
        blurBitmap(context, tmp, radius);
        return tmp;
    }
}
