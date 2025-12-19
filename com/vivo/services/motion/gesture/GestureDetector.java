package com.vivo.services.motion.gesture;

import android.content.Context;
import android.os.Environment;
import android.text.format.Time;
import com.vivo.common.utils.VLog;
import com.vivo.services.motion.gesture.gesture.Gesture;
import com.vivo.services.motion.gesture.gesture.GestureLibraries;
import com.vivo.services.motion.gesture.gesture.GestureLibrary;
import com.vivo.services.motion.gesture.gesture.GesturePoint;
import com.vivo.services.motion.gesture.gesture.GestureStroke;
import com.vivo.services.motion.gesture.gesture.Prediction;
import com.vivo.services.motion.gesture.util.Vector3D;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Set;
import java.util.Vector;

/* loaded from: classes.dex */
public class GestureDetector {
    private static final int GESTURE_ERROR = 0;
    private static final int GESTURE_M = 1;
    private static final int GESTURE_S = 2;
    private static final int GESTURE_V = 3;
    private static final double PerfectOrientationChange = 2.5d;
    private static final double PerfectScore = 1.5d;
    private static final double Pi = 3.1415926d;
    private static final String TAG = "GestureDetector";
    private static Context mContext = null;
    private static File mDebugFile = null;
    private static Time mTime = null;
    private static final double quarterPi = 0.7853982d;
    private Gesture mCurrentGesture = null;
    private Gesture mCurrentMirrorGesture = null;
    private ArrayList<GesturePoint> mStrokeBuffer;
    private static GestureLibrary mStore = null;
    private static GestureDetector singleGestureDetect = null;
    private static final File GesturesFile = new File(Environment.getExternalStorageDirectory(), "AirWake/vivo_gestures");
    private static boolean mDebug = false;
    private static final File mDebugFlagFile = new File(Environment.getExternalStorageDirectory(), "AirWake/debug_gestures");
    private static GestureLibrary mDebugStore = null;

    public static GestureDetector getInstance(Context context) {
        VLog.i(TAG, "getInstance: " + mStore);
        if (mContext == null) {
            mContext = context;
        }
        if (mStore == null) {
            loadGestureLib();
        }
        if (singleGestureDetect == null) {
            singleGestureDetect = new GestureDetector();
        }
        return singleGestureDetect;
    }

    public static void loadGestureLib() {
        VLog.i(TAG, "loadGestureLib");
        mDebug = mDebugFlagFile.exists();
        if (mStore == null) {
            if (mDebug) {
                mStore = GestureLibraries.fromFile(GesturesFile);
                mTime = new Time();
                mTime.setToNow();
                String file = "AirWake/gestures_" + String.format("%02d", Integer.valueOf(mTime.month)) + "_" + String.format("%02d", Integer.valueOf(mTime.monthDay)) + "_" + String.format("%02d", Integer.valueOf(mTime.hour)) + "_" + String.format("%02d", Integer.valueOf(mTime.minute));
                mDebugFile = new File(Environment.getExternalStorageDirectory(), file);
                mDebugStore = GestureLibraries.fromFile(mDebugFile);
            } else {
                mStore = GestureLibraries.fromRawResource(mContext, 51445772);
            }
            if (mStore != null) {
                mStore.load();
            }
            if (mDebug && mDebugStore != null) {
                mDebugStore.load();
            }
            mStore.setOrientationStyle(8);
            mStore.setSequenceType(2);
            Set<String> entries = mStore.getGestureEntries();
            VLog.i(TAG, "loadGestureLib Patterns " + entries.size());
            if (entries.size() == 0) {
                mStore = null;
            }
        }
    }

    private int getGestureNum(String name) {
        if (name.charAt(0) == 'm' || name.charAt(0) == 'M') {
            return 1;
        }
        if (name.charAt(0) == 's' || name.charAt(0) == 'S') {
            return 2;
        }
        if (name.charAt(0) != 'v' && name.charAt(0) != 'V') {
            return 0;
        }
        return 3;
    }

    private double orientationFromPos(double y, double x) {
        double f = ((Math.atan2(y, x) + Pi) / quarterPi) + 1.0d;
        if (f == 9.0d) {
            return 1.0d;
        }
        return f;
    }

    private boolean orientationFilter(Vector<Vector3D> path) {
        Vector<Vector3D> vector = path;
        int size = path.size();
        int start = (int) (size * 0.25d);
        int stop = (int) (size * 0.9d);
        double[] Orientation = new double[stop - start];
        double preOrientation = 0.0d;
        double maxChange = 0.0d;
        int i = start;
        while (i < stop - 1) {
            Vector3D path2D0 = vector.get(i);
            float x0 = path2D0.getX();
            float y0 = path2D0.getY();
            Vector3D path2D1 = vector.get(i + 1);
            float x1 = path2D1.getX();
            float y1 = path2D1.getY();
            int size2 = size;
            int stop2 = stop;
            double maxChange2 = maxChange;
            double maxChange3 = x1 - x0;
            double orientation = orientationFromPos(y1 - y0, maxChange3);
            if (preOrientation == 0.0d) {
                preOrientation = orientation;
            }
            Orientation[i - start] = (0.2d * orientation) + (0.8d * preOrientation);
            preOrientation = Orientation[i - start];
            i++;
            vector = path;
            size = size2;
            stop = stop2;
            maxChange = maxChange2;
        }
        for (int i2 = 1; i2 < Orientation.length - 1; i2++) {
            double lastOrientation = Orientation[i2];
            for (int j = i2; j < Orientation.length - 1; j++) {
                double change = Math.abs(Orientation[j] - lastOrientation);
                if (change > 4.0d) {
                    change = 4.0d - (change - 4.0d);
                }
                if (change > maxChange) {
                    maxChange = change;
                }
            }
        }
        VLog.i(TAG, "maxChange " + String.format("%.4f", Double.valueOf(maxChange)));
        return maxChange > PerfectOrientationChange;
    }

    public void process(Vector<Vector3D> path) {
        if (path == null) {
            VLog.i(TAG, "process gesture null");
            this.mCurrentGesture = null;
            return;
        }
        if (!orientationFilter(path)) {
            VLog.i(TAG, "process gesture is a line");
            this.mCurrentGesture = null;
            return;
        }
        int size = path.size();
        VLog.i(TAG, "process size:" + size);
        if (size < 5) {
            this.mCurrentGesture = null;
            return;
        }
        this.mStrokeBuffer = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            Vector3D path2D = path.get(i);
            float x = path2D.getX();
            float y = path2D.getY();
            long time = 100000000 * i;
            this.mStrokeBuffer.add(new GesturePoint(x, y, time));
        }
        this.mCurrentGesture = new Gesture();
        this.mCurrentGesture.addStroke(new GestureStroke(this.mStrokeBuffer));
        if (mDebug) {
            mTime = new Time();
            mTime.setToNow();
            String index = String.format("%02d", Integer.valueOf(mTime.monthDay)) + "_" + String.format("%02d", Integer.valueOf(mTime.hour)) + "_" + String.format("%02d", Integer.valueOf(mTime.minute)) + "_" + String.format("%02d", Integer.valueOf(mTime.second));
            mDebugStore.addGesture(index, this.mCurrentGesture);
            mDebugStore.save();
        }
        this.mStrokeBuffer = new ArrayList<>(size);
        for (int i2 = 0; i2 < size; i2++) {
            Vector3D path2D2 = path.get(i2);
            float x2 = -path2D2.getX();
            float y2 = path2D2.getY();
            long time2 = i2 * 100000000;
            this.mStrokeBuffer.add(new GesturePoint(x2, y2, time2));
        }
        this.mCurrentMirrorGesture = new Gesture();
        this.mCurrentMirrorGesture.addStroke(new GestureStroke(this.mStrokeBuffer));
    }

    public int recognition() {
        Gesture gesture = this.mCurrentGesture;
        String str = TAG;
        if (gesture == null || this.mCurrentGesture.getStrokesCount() == 0 || this.mCurrentGesture.getStrokes().get(0).length < 5.0f) {
            VLog.e(TAG, "Gesture error");
            return 0;
        }
        if (mStore == null) {
            VLog.e(TAG, "Patterns error");
            return 0;
        }
        double maxScore = 0.0d;
        String maxPredName = null;
        Prediction prediction = null;
        ArrayList<Prediction> predictions = mStore.recognize(this.mCurrentGesture);
        Iterator<Prediction> it = predictions.iterator();
        while (it.hasNext()) {
            Prediction pred = it.next();
            if (pred.score > maxScore) {
                maxScore = pred.score;
                maxPredName = pred.name;
                prediction = pred;
            }
        }
        VLog.i(TAG, "max score: " + maxScore + " pred:" + maxPredName);
        double maxScoreMirror = 0.0d;
        String maxPredNameMirror = null;
        Prediction predictionMirror = null;
        ArrayList<Prediction> predictions2 = mStore.recognize(this.mCurrentMirrorGesture);
        Iterator<Prediction> it2 = predictions2.iterator();
        while (it2.hasNext()) {
            Prediction pred2 = it2.next();
            String str2 = str;
            if (pred2.score > maxScoreMirror) {
                double maxScoreMirror2 = pred2.score;
                maxPredNameMirror = pred2.name;
                predictionMirror = pred2;
                maxScoreMirror = maxScoreMirror2;
            }
            str = str2;
        }
        VLog.i(str, "mirror score: " + maxScoreMirror + " pred:" + maxPredNameMirror);
        if (maxScoreMirror > PerfectScore && maxScore > PerfectScore && Math.abs(maxScore - maxScoreMirror) < 0.5d) {
            return getGestureNum(prediction.name);
        }
        if (maxScoreMirror > maxScore) {
            if (maxScoreMirror > PerfectScore) {
                return getGestureNum(predictionMirror.name);
            }
            return 0;
        }
        if (maxScore > PerfectScore) {
            return getGestureNum(prediction.name);
        }
        return 0;
    }
}
