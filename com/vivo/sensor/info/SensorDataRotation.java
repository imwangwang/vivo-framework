package com.vivo.sensor.info;

import android.content.Context;
import android.hardware.camera2.CameraManager;
import android.os.DeadObjectException;
import android.os.Handler;
import com.vivo.framework.wifiview.VivoWifiViewUtil;
import com.vivo.sensor.common.SElog;
import vivo.app.proxcali.IVivoProxCali;

/* loaded from: classes.dex */
public class SensorDataRotation {
    private static final String TAG = "SensorDataRotation";
    private static IVivoProxCali.IDeviceStateCallback mCallback = null;
    private static int mDeviceState = -1;
    private CameraAvailability mCameraAvailability;
    private CameraManager mCameraManager;
    private Context mContext;
    private Handler mHandler;
    private String mCameraHolder = null;
    private boolean mCameraOpened = false;

    public SensorDataRotation(Context context, Handler handler) {
        this.mContext = null;
        this.mHandler = null;
        this.mCameraManager = null;
        this.mCameraAvailability = null;
        this.mContext = context;
        this.mHandler = handler;
        if (this.mContext != null) {
            this.mCameraManager = (CameraManager) this.mContext.getSystemService("camera");
            this.mCameraAvailability = new CameraAvailability();
            this.mCameraManager.registerAvailabilityCallback(this.mCameraAvailability, this.mHandler);
            SElog.d(TAG, "registerAvailabilityCallback");
        }
    }

    private final class CameraAvailability extends CameraManager.AvailabilityCallback {
        private CameraAvailability() {
        }

        public void onCameraOpened(String cameraId, String packageId) {
            SElog.d(SensorDataRotation.TAG, "camera opened by " + packageId);
            SensorDataRotation.this.mCameraOpened = true;
            SensorDataRotation.this.mCameraHolder = packageId;
            InfoManager.getInstance(SensorDataRotation.this.mContext).updateCameraState(true);
        }

        public void onCameraClosed(String cameraId) {
            SElog.d(SensorDataRotation.TAG, "camera closed by " + SensorDataRotation.this.mCameraHolder);
            SensorDataRotation.this.mCameraOpened = false;
            SensorDataRotation.this.mCameraHolder = null;
            InfoManager.getInstance(SensorDataRotation.this.mContext).updateCameraState(false);
        }
    }

    public boolean getIsGravityNeedRotation() {
        SElog.d(TAG, "getIsGravityNeedRotation mCameraOpened = " + this.mCameraOpened + " , mCameraHolder = " + this.mCameraHolder + " , mDeviceState = " + mDeviceState);
        return this.mCameraOpened && VivoWifiViewUtil.WEIXIN.PKG_WEIXIN.equals(this.mCameraHolder) && mDeviceState == 0;
    }

    public void setDeviceStateCallback(IVivoProxCali.IDeviceStateCallback callback) {
        mCallback = callback;
        SElog.d(TAG, "setDeviceStateCallback = " + callback);
    }

    static void notifyInitDeviceState(int deviceState) {
        mDeviceState = deviceState;
        SElog.d(TAG, "notifyInitDeviceState = " + mDeviceState);
    }

    static void notifyDeviceState(int deviceState) {
        mDeviceState = deviceState;
        try {
            if (mCallback != null) {
                mCallback.onDeviceStateChanged(mDeviceState);
            }
        } catch (DeadObjectException e) {
            mCallback = null;
            SElog.e(TAG, "onDeviceStateChanged failed", e);
        } catch (Exception e2) {
            SElog.e(TAG, "onDeviceStateChanged failed", e2);
        }
    }
}
