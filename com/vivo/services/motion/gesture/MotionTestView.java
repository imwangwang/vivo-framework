package com.vivo.services.motion.gesture;

import android.content.Context;
import android.graphics.Paint;
import android.hardware.SensorEvent;
import com.vivo.services.motion.gesture.util.Quaternion;
import com.vivo.services.motion.gesture.util.Vector3D;
import java.util.Vector;

/* loaded from: classes.dex */
public class MotionTestView {
    private static final float NORM_SIZE = 200.0f;
    private static final String TAG = "MotionTest";
    private static GestureUtils mGestureUtils;
    private static MotionTestView singleMotionTestView = null;
    protected Quaternion mRotation;
    protected double velocity;
    public boolean capturing = false;
    protected boolean draw2d = true;
    protected boolean draw3d = true;
    public Vector<Vector3D> mPath2d = null;
    public Vector<Vector3D> mPath3d = null;
    public Vector3D[] mNormal = null;
    public Vector3D[] mPath2dNomal = null;
    protected String mGestureStatus = "";
    private Paint mPaint = new Paint();

    private MotionTestView() {
        mGestureUtils = new GestureUtils();
    }

    public static MotionTestView getInstance(Context context) {
        if (singleMotionTestView == null) {
            singleMotionTestView = new MotionTestView();
        }
        return singleMotionTestView;
    }

    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == 11) {
            float[] arrayOfFloat1 = event.values;
            float[] arrayOfFloat2 = new float[4];
            if (arrayOfFloat1.length == 3) {
                arrayOfFloat2[0] = arrayOfFloat1[1];
                arrayOfFloat2[1] = arrayOfFloat1[0];
                arrayOfFloat2[2] = -arrayOfFloat1[2];
                this.mRotation = Quaternion.fromUnitVector(arrayOfFloat2[0], arrayOfFloat2[1], arrayOfFloat2[2]);
            }
        }
    }

    public void normalsize() {
        if (this.mPath2d != null && this.mPath2d.size() > 1) {
            int max = this.mPath2d.size();
            float minX = this.mPath2d.get(0).getX();
            float maxX = minX;
            float minY = this.mPath2d.get(0).getY();
            float maxY = minY;
            for (int i = 1; i < max; i++) {
                float VectorX = this.mPath2d.get(i).getX();
                float VectorY = this.mPath2d.get(i).getY();
                if (VectorX > maxX) {
                    maxX = VectorX;
                }
                if (VectorX < minX) {
                    minX = VectorX;
                }
                if (VectorY > maxY) {
                    maxY = VectorY;
                }
                if (VectorY < minY) {
                    minY = VectorY;
                }
            }
            float max_diff_x = maxX - minX;
            float max_diff_y = maxY - minY;
            float max_diff = max_diff_x > max_diff_y ? max_diff_x : max_diff_y;
            float ratio = NORM_SIZE / max_diff;
            float offsetX = NORM_SIZE - maxX;
            float offsetY = 50.0f - minY;
            this.mPath2dNomal = new Vector3D[max];
            if (ratio < 1.0d) {
                int i2 = 0;
                while (i2 < max) {
                    float X = (this.mPath2d.get(i2).getX() * ratio) + offsetX;
                    float Y = (this.mPath2d.get(i2).getY() * ratio) + offsetY;
                    this.mPath2dNomal[i2] = new Vector3D(X, Y, 0.0f);
                    i2++;
                    minX = minX;
                    minY = minY;
                }
                return;
            }
            for (int i3 = 0; i3 < max; i3++) {
                float X2 = this.mPath2d.get(i3).getX() + offsetX;
                float Y2 = this.mPath2d.get(i3).getY() + offsetY;
                this.mPath2dNomal[i3] = new Vector3D(X2, Y2, 0.0f);
            }
        }
    }

    private void dataRotate() {
        int num = 0;
        if (this.mPath2dNomal != null && this.mPath2d != null && this.mPath2d.size() > 5) {
            num = this.mPath2d.size();
        }
        float[] points = new float[num * 2];
        for (int i = 0; i < num; i++) {
            points[i * 2] = this.mPath2dNomal[i].getX();
            points[(i * 2) + 1] = this.mPath2dNomal[i].getY();
        }
        float[] centerData = GestureUtils.computeCentroid(points);
        float centerDataX = centerData[0];
        float centerDataY = centerData[1];
        GestureUtils.translate(points, -centerDataX, -centerDataY);
        float[][] array = GestureUtils.computeCoVariance(points);
        float[] targetVector = GestureUtils.computeOrientation(array);
        if (targetVector[0] != 0.0f || targetVector[1] != 0.0f) {
            float angle = (float) Math.atan2(targetVector[1], targetVector[0]);
            GestureUtils.rotate(points, -angle);
        }
        for (int i2 = 0; i2 < num; i2++) {
            this.mPath2dNomal[i2] = new Vector3D(points[i2 * 2] + centerDataX, points[(i2 * 2) + 1] + centerDataY + 350.0f, 0.0f);
        }
    }

    private int[] project3D(Vector3D paramVector3D) {
        Vector3D localVector3D = this.mRotation.applyTo(paramVector3D).scalarMultiply(0.7f);
        int[] arrayOfInt = {((int) ((localVector3D.getY() * 2000.0f) / (localVector3D.getZ() + 2000.0f))) + 400, 1000 - ((int) ((localVector3D.getX() * 2000.0f) / (localVector3D.getZ() + 2000.0f)))};
        return arrayOfInt;
    }
}
