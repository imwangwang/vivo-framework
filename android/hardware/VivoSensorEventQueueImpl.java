package android.hardware;

import android.content.Context;
import android.os.FtBuild;
import android.os.SystemClock;
import android.util.FtDeviceInfo;
import com.vivo.common.utils.VLog;
import com.vivo.framework.proxcali.VivoProxCaliManager;
import com.vivo.framework.wifiview.VivoWifiViewUtil;
import vivo.app.proxcali.IVivoProxCali;

/* loaded from: classes.dex */
public class VivoSensorEventQueueImpl implements IVivoSensorEventQueue {
    private static final String TAG = "VivoSensorEventQueueImpl";
    private boolean isFoldable;
    private static VivoProxCaliManager mVivoProxCaliManager = VivoProxCaliManager.getInstance();
    private static int mAccFilterDuration = mVivoProxCaliManager.getAccFilterDuration();
    private static final boolean isFlipDevice = "flip".equals(FtDeviceInfo.getDeviceType());
    private Context mContextImpl = null;
    private long mWechatDelayMs = -1;
    private long mCurrentTime = -1;
    private float mTempProximityActive = -1.0f;
    private float mTempProximityBackActive = -1.0f;
    private int repeatCount = 0;
    private boolean mIsNeedFilter = false;
    private float[] mLastAcc = {0.0f, 0.0f, 0.0f};
    private String mPkg = null;
    private float mCoef = 0.0f;
    private long mStartTime = 0;
    private int logCount = 0;
    private boolean mIsGravityNeedRotation = false;

    public VivoSensorEventQueueImpl() {
        this.isFoldable = false;
        this.isFoldable = "foldable".equals(FtDeviceInfo.getDeviceType());
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public boolean dealWithSensorData(SensorEvent event, String listener) {
        switch (event.sensor.getType()) {
            case 1:
                if (isMicroMsg()) {
                    if (this.mCurrentTime != -1 && this.mWechatDelayMs != -1 && SystemClock.elapsedRealtime() - this.mCurrentTime < this.mWechatDelayMs) {
                        return false;
                    }
                    this.mCurrentTime = SystemClock.elapsedRealtime();
                }
                if (this.mIsNeedFilter) {
                    appShakeFilter(event);
                }
                return true;
            case 8:
                float proximityChange = this.mTempProximityActive - event.values[0];
                if (isMicroMsg()) {
                    return true;
                }
                if (proximityChange <= 1.0E-5f && proximityChange >= -1.0E-5f) {
                    if (!this.isFoldable) {
                        return false;
                    }
                    int i = this.repeatCount + 1;
                    this.repeatCount = i;
                    if (i >= 2) {
                        return false;
                    }
                } else {
                    this.repeatCount = 0;
                }
                this.mTempProximityActive = event.values[0];
                return true;
            case 9:
                if (this.mIsGravityNeedRotation) {
                    float tempValue = event.values[0];
                    event.values[0] = -event.values[1];
                    event.values[1] = tempValue;
                }
                return true;
            case 19:
                VLog.d(TAG, "framework step counter " + event.values[0]);
                return true;
            case 66550:
                float proximityBackChange = this.mTempProximityBackActive - event.values[0];
                if (proximityBackChange <= 1.0E-5f && proximityBackChange >= -1.0E-5f) {
                    return false;
                }
                this.mTempProximityBackActive = event.values[0];
                VLog.d(TAG, "framework alsps proximity_b raw_data dataX=" + event.values[0] + " to " + listener.toString());
                return true;
            case 66558:
                VLog.d(TAG, "framework alsps proximity_front raw_data dataX=" + event.values[0] + " to " + listener.toString());
                return true;
            case 66586:
                VLog.d(TAG, "framework hall = " + event.values[0] + " to " + listener.toString());
                return true;
            default:
                return true;
        }
    }

    public void initAccSampleDelayTime(int type, int rateUs) {
        if (type == 1 && isMicroMsg()) {
            this.mWechatDelayMs = ((rateUs * 8) / 10) / 1000;
            this.mCurrentTime = SystemClock.elapsedRealtime();
        }
    }

    public void resetAccSampleDelayTime(int type) {
        if (type == 1 && isMicroMsg()) {
            this.mWechatDelayMs = -1L;
            this.mCurrentTime = -1L;
        }
    }

    public int updateAccSampleDelayTime(int type, int rateUs) {
        if (type != 1 || rateUs <= 20000) {
            return rateUs;
        }
        if (!isQqShake() && !isMicroMsg()) {
            return rateUs;
        }
        VLog.d(TAG, "rateUs: " + rateUs + " isShakeFlag: true");
        return 20000;
    }

    public boolean isMicroMsg() {
        if (this.mContextImpl == null) {
            VLog.e(TAG, " isMicroMsg mContextImpl is null.");
            return false;
        }
        String callerName = this.mContextImpl.getPackageName();
        if (callerName == null || !callerName.equals(VivoWifiViewUtil.WEIXIN.PKG_WEIXIN)) {
            return false;
        }
        return true;
    }

    public boolean isQqShake() {
        if (this.mContextImpl == null) {
            VLog.e(TAG, " isQqShake mContextImpl is null.");
            return false;
        }
        String callerName = this.mContextImpl.getPackageName();
        if (callerName == null || !callerName.equals("com.tencent.mobileqq")) {
            return false;
        }
        return true;
    }

    public void setContext(Context context) {
        this.mContextImpl = context;
    }

    public void appShakeFilter(SensorEvent event) {
        if (SystemClock.elapsedRealtime() - this.mStartTime >= mAccFilterDuration) {
            VLog.d(TAG, "acc filter: pkg = " + this.mPkg + " is overtime");
            this.mIsNeedFilter = false;
            return;
        }
        if (this.mLastAcc[0] != 0.0d || this.mLastAcc[1] != 0.0d || this.mLastAcc[2] != 0.0d) {
            if ((this.logCount & 10) == 10) {
                VLog.d(TAG, "acc filter: pkg = " + this.mPkg + " , coef = " + this.mCoef + " , last filtered = " + this.mLastAcc[0] + " , " + this.mLastAcc[1] + " , " + this.mLastAcc[2] + " , before filter = " + event.values[0] + " , " + event.values[1] + " , " + event.values[2]);
                this.logCount = 0;
            } else {
                this.logCount++;
            }
            event.values[0] = (this.mCoef * this.mLastAcc[0]) + ((1.0f - this.mCoef) * event.values[0]);
            event.values[1] = (this.mCoef * this.mLastAcc[1]) + ((1.0f - this.mCoef) * event.values[1]);
            event.values[2] = (this.mCoef * this.mLastAcc[2]) + ((1.0f - this.mCoef) * event.values[2]);
        }
        System.arraycopy(event.values, 0, this.mLastAcc, 0, this.mLastAcc.length);
    }

    public void getIsNeedFilter(String pkg) {
        if (FtBuild.isOverSeas()) {
            return;
        }
        boolean isNeedFilter = mVivoProxCaliManager.getIsNeedFilter(pkg);
        this.mIsNeedFilter = isNeedFilter;
        if (!isNeedFilter) {
            return;
        }
        this.mCoef = mVivoProxCaliManager.getFilterCoef(pkg);
        this.mPkg = pkg;
        this.mStartTime = SystemClock.elapsedRealtime();
        VLog.d(TAG, "acc filter: pkg = " + pkg + " need filter , coef = " + this.mCoef);
    }

    public void getIsGravityNeedRotation(String pkg) {
        if (VivoWifiViewUtil.WEIXIN.PKG_WEIXIN.equals(pkg) && isFlipDevice) {
            mVivoProxCaliManager.setDeviceStateCallback(new IVivoProxCali.IDeviceStateCallback.Stub() { // from class: android.hardware.VivoSensorEventQueueImpl.1
                public void onDeviceStateChanged(int state) {
                    if (state == 1) {
                        VivoSensorEventQueueImpl.this.mIsGravityNeedRotation = false;
                    } else {
                        VivoSensorEventQueueImpl.this.mIsGravityNeedRotation = VivoSensorEventQueueImpl.mVivoProxCaliManager.getIsGravityNeedRotation();
                    }
                    VLog.d(VivoSensorEventQueueImpl.TAG, "onDeviceStateChanged state = " + state + " , mIsGravityNeedRotation = " + VivoSensorEventQueueImpl.this.mIsGravityNeedRotation);
                }
            });
            new Thread(new Runnable() { // from class: android.hardware.VivoSensorEventQueueImpl.2
                @Override // java.lang.Runnable
                public void run() throws InterruptedException {
                    try {
                        Thread.sleep(500L);
                        VivoSensorEventQueueImpl.this.mIsGravityNeedRotation = VivoSensorEventQueueImpl.mVivoProxCaliManager.getIsGravityNeedRotation();
                        VLog.d(VivoSensorEventQueueImpl.TAG, "mIsGravityNeedRotation = " + VivoSensorEventQueueImpl.this.mIsGravityNeedRotation);
                    } catch (Exception e) {
                        VLog.e(VivoSensorEventQueueImpl.TAG, "getIsGravityNeedRotation failed", e);
                    }
                }
            }).start();
        }
    }
}
