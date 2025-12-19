package com.vivo.sensor.brightness.cover;

import android.content.Context;
import android.hardware.display.DisplayManagerInternal;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.DisplayInfo;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.view.WindowManagerPolicyConstants;
import com.android.server.LocalServices;
import com.vivo.common.utils.VLog;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.ParseJsonUtil;
import com.vivo.sensor.info.InfoManager;
import java.util.ArrayList;
import java.util.Arrays;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class LightCoverTouchListener implements WindowManagerPolicyConstants.PointerEventListener {
    private static final int MSG_POINTS_RECEIVE = 2;
    private static final int MSG_SCREENDPI_CHANGE = 1;
    private static final String TAG = "LightCoverTouchListener";
    private static LightCoverTouchListener mInstance = null;
    private Context mContext;
    private WindowManager mWindowManager;
    private boolean mIsCover = false;
    private boolean mNeedConvert = false;
    private ICInfo mBaseICInfo = new ICInfo();
    private ICInfo mCurrentICInfo = new ICInfo();
    private ICInfo mExtendICInfo = new ICInfo();
    private ICInfo mRotatedICInfo = new ICInfo();
    private int mScreenDpi = 480;
    private int mScreenWidth = 1080;
    private int mScreenHeight = 2400;
    private int mRotation = 0;
    private DisplayInfoHandler mHandler = new DisplayInfoHandler(InfoManager.getThread().getLooper());

    public static synchronized LightCoverTouchListener getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new LightCoverTouchListener(context);
        }
        return mInstance;
    }

    private LightCoverTouchListener(Context context) {
        this.mWindowManager = null;
        this.mContext = context;
        this.mWindowManager = (WindowManager) this.mContext.getSystemService("window");
        initDisplayInfo();
        initICParam();
    }

    private void initDisplayInfo() {
        try {
            DisplayManagerInternal dmi = (DisplayManagerInternal) LocalServices.getService(DisplayManagerInternal.class);
            if (dmi == null) {
                VLog.d(TAG, "dmi is null");
            } else {
                DisplayInfo info = new DisplayInfo();
                dmi.getNonOverrideDisplayInfo(0, info);
                this.mScreenDpi = info.logicalDensityDpi;
                this.mScreenWidth = info.logicalWidth;
                this.mScreenHeight = info.logicalHeight;
                VLog.d(TAG, "initDisplayInfo :" + info.toString());
            }
        } catch (Exception e) {
            VLog.e(TAG, "initDisplayInfo Exception:" + e);
        }
    }

    private void initICParam() {
        if (parseICParamFromJson()) {
            if (this.mNeedConvert) {
                convertICParam();
            } else {
                this.mCurrentICInfo.copyFrom(this.mBaseICInfo);
            }
            extendICScope();
            handleScreenRotationChanged();
            printLog("initICParam");
        }
    }

    private boolean parseICParamFromJson() throws JSONException {
        try {
            JSONObject jsonObj = ParseJsonUtil.parseJsonObj("/system/etc/SensorConfig/underlight_paramlocation.json");
            if (jsonObj == null || !jsonObj.has("paramlocation")) {
                VLog.e(TAG, "parseICParamFromJson is null");
            } else {
                JSONObject jsonObj2 = jsonObj.getJSONObject("paramlocation");
                boolean z = true;
                if (jsonObj2 != null) {
                    ArrayList<Integer> icParamValues = new ArrayList<>();
                    ParseJsonUtil.getInts(jsonObj2, "sensordisplaylocation", icParamValues);
                    if (icParamValues.size() == 4) {
                        this.mBaseICInfo.left = icParamValues.get(0).intValue();
                        this.mBaseICInfo.top = icParamValues.get(1).intValue();
                        this.mBaseICInfo.right = icParamValues.get(2).intValue();
                        this.mBaseICInfo.bottom = icParamValues.get(3).intValue();
                    }
                }
                if (jsonObj2 != null) {
                    if (ParseJsonUtil.getKeyInt(jsonObj2, "isNeedCalIcLocationPixel", 0) != 1) {
                        z = false;
                    }
                    this.mNeedConvert = z;
                }
                VLog.e(TAG, "parseICParamFromJson " + this.mBaseICInfo.toString() + " ; mNeedConvert = " + this.mNeedConvert);
            }
            return this.mBaseICInfo.isValid();
        } catch (Exception e) {
            VLog.e(TAG, "parseICParamFromJson exception: " + e);
            return false;
        }
    }

    private void convertICParam() {
        this.mCurrentICInfo.left = Math.round(this.mBaseICInfo.left * (this.mScreenDpi / 160.0f));
        this.mCurrentICInfo.top = Math.round(this.mBaseICInfo.top * (this.mScreenDpi / 160.0f));
        this.mCurrentICInfo.right = Math.round(this.mBaseICInfo.right * (this.mScreenDpi / 160.0f));
        this.mCurrentICInfo.bottom = Math.round(this.mBaseICInfo.bottom * (this.mScreenDpi / 160.0f));
    }

    private void extendICScope() {
        int exWidth = 500;
        int exHeight = 400;
        if (this.mNeedConvert) {
            exWidth = Math.round(500 * (this.mScreenDpi / 480.0f));
            exHeight = Math.round(400 * (this.mScreenDpi / 480.0f));
            VLog.d(TAG, "ic exWidth = " + exWidth + "; exheight = " + exHeight);
        }
        int centerX = (this.mCurrentICInfo.left + this.mCurrentICInfo.right) / 2;
        int centerY = (this.mCurrentICInfo.top + this.mCurrentICInfo.bottom) / 2;
        if (centerX < exWidth / 2) {
            this.mExtendICInfo.left = 0;
            this.mExtendICInfo.right = Math.min(exWidth, this.mScreenWidth);
        } else if (centerX > this.mScreenWidth - (exWidth / 2)) {
            this.mExtendICInfo.left = Math.max(0, this.mScreenWidth - exWidth);
            this.mExtendICInfo.right = this.mScreenWidth;
        } else {
            this.mExtendICInfo.left = Math.max(0, centerX - (exWidth / 2));
            this.mExtendICInfo.right = Math.min((exWidth / 2) + centerX, this.mScreenWidth);
        }
        if (centerY < exHeight / 2) {
            this.mExtendICInfo.top = 0;
            this.mExtendICInfo.bottom = Math.min(exHeight, this.mScreenHeight);
        } else {
            if (centerY > this.mScreenHeight - (exHeight / 2)) {
                this.mExtendICInfo.top = Math.max(0, this.mScreenHeight - (exHeight / 2));
                this.mExtendICInfo.right = this.mScreenHeight;
                return;
            }
            this.mExtendICInfo.left = Math.max(0, centerY - (exHeight / 2));
            this.mExtendICInfo.right = Math.min((exHeight / 2) + centerY, this.mScreenHeight);
        }
    }

    private void handleScreenRotationChanged() {
        this.mRotatedICInfo.copyFrom(this.mExtendICInfo);
        int width = this.mScreenWidth;
        int height = this.mScreenHeight;
        switch (this.mRotation) {
            case 1:
                this.mRotatedICInfo.left = this.mExtendICInfo.top;
                this.mRotatedICInfo.right = this.mExtendICInfo.bottom;
                this.mRotatedICInfo.top = width - this.mExtendICInfo.right;
                this.mRotatedICInfo.bottom = width - this.mExtendICInfo.left;
                break;
            case 2:
                this.mRotatedICInfo.left = width - this.mExtendICInfo.right;
                this.mRotatedICInfo.right = width - this.mExtendICInfo.left;
                this.mRotatedICInfo.top = height - this.mExtendICInfo.bottom;
                this.mRotatedICInfo.bottom = height - this.mExtendICInfo.top;
                break;
            case 3:
                int width2 = this.mScreenHeight;
                this.mRotatedICInfo.left = width2 - this.mExtendICInfo.bottom;
                this.mRotatedICInfo.right = width2 - this.mExtendICInfo.top;
                this.mRotatedICInfo.top = this.mExtendICInfo.left;
                this.mRotatedICInfo.bottom = this.mExtendICInfo.right;
                break;
        }
    }

    private class DisplayInfoHandler extends Handler {
        public DisplayInfoHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    DisplayInfo displayInfo = (DisplayInfo) msg.obj;
                    LightCoverTouchListener.this.handleScreenDpiChanged(displayInfo);
                    break;
                case 2:
                    LightCoverTouchListener.this.handlePointerEvent(msg.getData());
                    break;
            }
        }
    }

    public void notifyDisplayChanged(DisplayInfo displayInfo) {
        if (this.mBaseICInfo.isValid()) {
            if (BrightnessInfo.getSensorLogDebug() > 0) {
                VLog.d(TAG, "notifyDisplayChanged :" + displayInfo.toString());
            }
            this.mHandler.removeMessages(1);
            Message msg = this.mHandler.obtainMessage(1);
            msg.obj = displayInfo;
            this.mHandler.sendMessage(msg);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleScreenDpiChanged(DisplayInfo displayInfo) {
        if ((this.mNeedConvert && displayInfo.logicalDensityDpi != this.mScreenDpi) || this.mScreenWidth != displayInfo.logicalWidth || this.mScreenHeight != displayInfo.logicalHeight) {
            this.mScreenDpi = displayInfo.logicalDensityDpi;
            this.mScreenWidth = displayInfo.logicalWidth;
            this.mScreenHeight = displayInfo.logicalHeight;
            if (this.mNeedConvert) {
                convertICParam();
                printLog("1 screenDpi changed");
            }
            extendICScope();
            printLog("2 extend IC scope changed");
            handleScreenRotationChanged();
            printLog("3 rotation changed");
        }
    }

    public void onPointerEvent(MotionEvent event) {
        if (this.mBaseICInfo.isValid()) {
            try {
                if (BrightnessInfo.getSensorLogDebug() > 0) {
                    VLog.e(TAG, "onPointerEvent x:" + event.getX() + ", y:" + event.getY() + ", rx:" + event.getRawX() + ", ry:" + event.getRawY() + ", action:" + event.getAction() + " - " + MotionEvent.actionToString(event.getAction()));
                    VLog.e(TAG, "onPointerEvent toString:" + event.toString());
                }
                Message msg = this.mHandler.obtainMessage(2);
                Bundle b = new Bundle();
                b.putInt("action", event.getAction());
                int pointerCount = event.getPointerCount();
                b.putInt("pointerCount", pointerCount);
                if (pointerCount > 0) {
                    float[] pointerX = new float[pointerCount];
                    float[] pointerY = new float[pointerCount];
                    for (int i = 0; i < pointerCount; i++) {
                        pointerX[i] = event.getX(i);
                        pointerY[i] = event.getY(i);
                    }
                    b.putFloatArray("pointerX", pointerX);
                    b.putFloatArray("pointerY", pointerY);
                }
                msg.setData(b);
                this.mHandler.sendMessage(msg);
            } catch (Exception e) {
                VLog.e(TAG, "onPointerEvent Exception:" + e);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handlePointerEvent(Bundle event) {
        try {
            if (rotaionChanged()) {
                handleScreenRotationChanged();
                printLog("3 rotation changed");
            }
            int action = event.getInt("action");
            switch (action) {
                case 0:
                case 2:
                    int pointerCount = event.getInt("pointerCount");
                    if (pointerCount > 0) {
                        float[] pointerX = event.getFloatArray("pointerX");
                        float[] pointerY = event.getFloatArray("pointerY");
                        this.mIsCover = isCoveredLightSensorRegion(pointerCount, pointerX, pointerY);
                        break;
                    }
                    break;
                case 1:
                case 3:
                    if (this.mIsCover) {
                        this.mIsCover = false;
                        VLog.e(TAG, "action : " + MotionEvent.actionToString(action) + "; mIsCover = " + this.mIsCover);
                        break;
                    }
                    break;
            }
        } catch (Exception e) {
            this.mIsCover = false;
            VLog.e(TAG, "handlePointerEvent Exception:" + e + "; mIsCover = " + this.mIsCover);
        }
    }

    private boolean rotaionChanged() {
        int rotation;
        if (this.mWindowManager != null && this.mRotation != (rotation = this.mWindowManager.getDefaultDisplay().getRotation())) {
            VLog.d(TAG, "rotaionChanged old = " + this.mRotation + "; new = " + rotation);
            this.mRotation = rotation;
            return true;
        }
        return false;
    }

    private boolean isCoveredLightSensorRegion(int pointerCount, float[] pointerX, float[] pointerY) {
        boolean isCover = false;
        for (int i = 0; i < pointerCount; i++) {
            float x = pointerX[i];
            float y = pointerY[i];
            isCover = x >= ((float) this.mRotatedICInfo.left) && x <= ((float) this.mRotatedICInfo.right) && y >= ((float) this.mRotatedICInfo.top) && y <= ((float) this.mRotatedICInfo.bottom);
            if (isCover) {
                break;
            }
        }
        if (isCover != this.mIsCover || BrightnessInfo.getSensorLogDebug() > 0) {
            VLog.d(TAG, "isCoveredLightSensorRegion isCover = " + isCover + "; minScreenState = " + BrightnessInfo.getMinScreenState() + "; pointerX = " + Arrays.toString(pointerX) + "; pointerY = " + Arrays.toString(pointerY));
        }
        return isCover && !BrightnessInfo.getMinScreenState();
    }

    public boolean isLightCover() {
        return this.mIsCover;
    }

    private void printLog(String prefix) {
        VLog.e(TAG, prefix + " mNeedConvert = " + this.mNeedConvert + "; mScreenDpi = " + this.mScreenDpi + "; mScreenWidth = " + this.mScreenWidth + "; mScreenHeight = " + this.mScreenHeight + "; mRotation = " + this.mRotation + "; mBaseICInfo" + this.mBaseICInfo.toString() + "; mCurrentICInfo = " + this.mCurrentICInfo.toString() + "; mExtendICInfo = " + this.mExtendICInfo.toString() + "; mRotatedICInfo = " + this.mRotatedICInfo);
    }

    class ICInfo {
        int left = 0;
        int top = 0;
        int right = 0;
        int bottom = 0;

        ICInfo() {
        }

        public void copyFrom(ICInfo other) {
            this.left = other.left;
            this.top = other.top;
            this.right = other.right;
            this.bottom = other.bottom;
        }

        public boolean isValid() {
            return this.left >= 0 && this.right >= 0 && this.top >= 0 && this.bottom >= 0 && this.right > this.left && this.bottom > this.top;
        }

        public String toString() {
            return "[" + this.left + ", " + this.top + ", " + this.right + ", " + this.bottom + "]";
        }
    }
}
