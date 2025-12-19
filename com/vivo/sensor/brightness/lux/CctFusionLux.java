package com.vivo.sensor.brightness.lux;

import android.content.Context;
import android.hardware.SensorEvent;
import android.hardware.camera2.CameraManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemProperties;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.info.InfoImpl;
import com.vivo.sensor.info.InfoManager;

/* loaded from: classes.dex */
public class CctFusionLux extends SpeculateLux {
    private static final String PROP_CCT_CALI_FLAG = "persist.sys.cct_cali_flag";
    private static final String PROP_MULTI_SPECTRAL_CCT_CALI_FLAG = "persist.sys.multi_spectral_cct_cali_flag";
    private static final String TAG = "CctFusionLux";
    private Context mContext;
    private Handler mHandler;
    private Looper mLooper;
    private boolean mNotUseCct;
    private final int MSG_REGISTER_TORCH = 1;
    private final int MSG_TORCH_TURN_OFF = 2;
    private final int MSG_IR_TURN_OFF = 3;
    private final int LOG_LIMIT_COUNT = 10;
    private final float RATIO_CCT_LEVEL_ONE = 1.0f;
    private final float RATIO_CCT_LEVEL_TWO = 5.0f;
    private final float RATIO_CCT_LEVEL_THREE = 10.0f;
    private final float PARAM_CCT_LEVEL_ONE = 0.4f;
    private final float PARAM_CCT_LEVEL_TWO = 0.35f;
    private final float PARAM_CCT_LEVEL_THREE = 0.3f;
    private final float POLICY_START_ORIGINAL_LUX_TH = 100.0f;
    private final float POLICY_START_CCT_LUX_TH = 800.0f;
    private final float POLICY_EXIT_ORIGINAL_LUX_TH = 100.0f;
    private final float POLICY_EXIT_CCT_LUX_TH = 100.0f;
    private boolean mNewPolicyFlag = false;
    private boolean mCctCalibrated = false;
    private boolean mTorchEnabled = false;
    private boolean mTorchUnavailable = false;
    private boolean mTorchCallbackRegisterd = false;
    private boolean mIrEnabled = false;
    private int mLastCctRawLux = -1;
    private int logCount = 0;
    private int mCctInvalidCount = 0;
    private CameraManager.TorchCallback mTorchCallback = new CameraManager.TorchCallback() { // from class: com.vivo.sensor.brightness.lux.CctFusionLux.1
        @Override // android.hardware.camera2.CameraManager.TorchCallback
        public void onTorchModeChanged(String cameraId, boolean enabled) {
            if (String.valueOf(0).equals(cameraId)) {
                CctFusionLux.this.mHandler.removeMessages(2);
                if (enabled) {
                    CctFusionLux.this.mTorchEnabled = enabled;
                } else if (!CctFusionLux.this.mTorchEnabled) {
                    CctFusionLux.this.mTorchEnabled = false;
                } else {
                    CctFusionLux.this.mHandler.sendEmptyMessageDelayed(2, 2000L);
                }
                if (!enabled) {
                    CctFusionLux.this.mTorchUnavailable = false;
                }
            }
            SElog.d(CctFusionLux.TAG, "onTorchModeChanged " + cameraId + ", torchEnabled:" + enabled);
        }

        @Override // android.hardware.camera2.CameraManager.TorchCallback
        public void onTorchModeUnavailable(String cameraId) {
            if (String.valueOf(0).equals(cameraId)) {
                CctFusionLux.this.mTorchUnavailable = true;
            }
            SElog.d(CctFusionLux.TAG, "onTorchModeUnavailable " + cameraId);
        }
    };

    public CctFusionLux(Context context, Looper looper) {
        this.mContext = null;
        this.mLooper = null;
        this.mHandler = null;
        this.mNotUseCct = false;
        this.mContext = context;
        this.mLooper = looper;
        this.mHandler = new MyHandler(looper);
        initialize();
        this.mNotUseCct = BrightnessConfig.isNotUseCct();
    }

    private void initialize() {
        this.mCctCalibrated = SystemProperties.get(PROP_CCT_CALI_FLAG, "0").equals("1") || SystemProperties.get(PROP_MULTI_SPECTRAL_CCT_CALI_FLAG, "0").equals("1");
        if (this.mCctCalibrated) {
            this.mHandler.sendEmptyMessageDelayed(1, 1000L);
        }
    }

    @Override // com.vivo.sensor.brightness.lux.SpeculateLux
    public void resetNewPolicyLux() {
        this.mNewPolicyFlag = false;
    }

    @Override // com.vivo.sensor.brightness.lux.SpeculateLux
    public boolean useThisLux(SensorEvent event) {
        int cctLux = (int) event.values[7];
        if (cctLux < 0) {
            if (BrightnessInfo.isWaitingFirstLux()) {
                return false;
            }
            this.mCctInvalidCount++;
            if (this.mCctInvalidCount <= 2) {
                return false;
            }
            this.mCctInvalidCount = 3;
            return true;
        }
        this.mCctInvalidCount = 0;
        return true;
    }

    @Override // com.vivo.sensor.brightness.lux.SpeculateLux
    public float getSpeculatedLux(float[] lightEvent, float originalLux) {
        float cctFusionLux;
        int cctRawLux = (int) originalLux;
        refreshIrIgnoreTime();
        if (lightEvent.length > 7) {
            if (this.mTorchEnabled || this.mTorchUnavailable || this.mIrEnabled) {
                cctRawLux = this.mLastCctRawLux;
            } else {
                cctRawLux = (int) lightEvent[7];
            }
        }
        if (!this.mCctCalibrated || this.mNotUseCct || cctRawLux <= originalLux) {
            return originalLux;
        }
        if (!this.mNewPolicyFlag && originalLux >= 100.0f && cctRawLux >= 800.0f) {
            this.mNewPolicyFlag = true;
        }
        if (this.mNewPolicyFlag && originalLux < 100.0f && cctRawLux < 100.0f) {
            this.mNewPolicyFlag = false;
        }
        if (!this.mNewPolicyFlag) {
            float ratio = floatEquals(originalLux, 0.0f) ? 10.0f : cctRawLux / originalLux;
            if (ratio < 5.0f) {
                cctFusionLux = Math.max(originalLux, (cctRawLux + originalLux) * 0.4f);
            } else if (ratio < 10.0f) {
                cctFusionLux = Math.max(originalLux, (cctRawLux + originalLux) * 0.35f);
            } else {
                cctFusionLux = Math.max(originalLux, (cctRawLux + originalLux) * 0.3f);
            }
        } else if (originalLux >= 100.0f) {
            cctFusionLux = Math.max(cctRawLux, originalLux);
        } else {
            cctFusionLux = originalLux;
        }
        return InfoImpl.mIsFlipPhone ? getFlipOptimized(originalLux, cctRawLux, cctFusionLux) : cctFusionLux;
    }

    private float getFlipOptimized(float originLux, float cctLux, float cctFusionLux) {
        if (InfoManager.getDeviceState() != 0 && InfoManager.getFoldAngle() >= 0 && InfoManager.getFoldAngle() < 90) {
            return Math.max(originLux, cctLux);
        }
        return cctFusionLux;
    }

    @Override // com.vivo.sensor.brightness.lux.SpeculateLux
    public void setSpeculateLuxEnable(boolean enabled) {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerTorchCallback(boolean enabled) {
        if (this.mTorchCallbackRegisterd != enabled) {
            this.mTorchCallbackRegisterd = enabled;
            CameraManager mCameraManager = (CameraManager) this.mContext.getSystemService("camera");
            try {
                if (enabled) {
                    mCameraManager.registerTorchCallback(this.mTorchCallback, this.mHandler);
                } else {
                    mCameraManager.unregisterTorchCallback(this.mTorchCallback);
                }
            } catch (Exception e) {
            }
            SElog.d(TAG, "registerTorchCallback " + enabled + " done.");
        }
    }

    private class MyHandler extends Handler {
        public MyHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    CctFusionLux.this.registerTorchCallback(true);
                    break;
                case 2:
                    CctFusionLux.this.mTorchEnabled = false;
                    SElog.d(CctFusionLux.TAG, "handle torch off.");
                    break;
                case 3:
                    CctFusionLux.this.mIrEnabled = false;
                    break;
            }
        }
    }

    private void refreshIrIgnoreTime() {
        if (BrightnessInfo.getIgnoreIrtime() > 0) {
            this.mHandler.removeMessages(3);
            this.mHandler.sendEmptyMessageDelayed(3, BrightnessInfo.getIgnoreIrtime());
            BrightnessInfo.setIgnoreIrtime(0);
            this.mIrEnabled = true;
        }
    }

    private boolean floatEquals(float numOne, float numTwo) {
        if (Math.abs(numOne - numTwo) < 1.0E-6f) {
            return true;
        }
        return false;
    }
}
