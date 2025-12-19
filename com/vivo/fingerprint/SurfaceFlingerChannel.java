package com.vivo.fingerprint;

import android.hardware.fingerprint.FingerprintSensorPropertiesInternal;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.ServiceManager;
import java.util.List;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public final class SurfaceFlingerChannel {
    private static final int AOD_HIDE = 1;
    private static final int AOD_SHOW = 2;
    private static final int AOD_SHOW_ONCE = 0;
    private static final int FPS_HOME_BUTTON = 5;
    private static final int FPS_POWER_BUTTON = 4;
    private static final int FPS_REAR = 1;
    private static final int FPS_UNKNOWN = 0;
    private static final int SET_AOD_VISIBLE = 3;
    private static final String SURFACEFLINGER_DESCRIPTOR = "android.ui.ISurfaceComposer";
    private static final String SURFACEFLINGER_NAME = "SurfaceFlinger";
    private static final String TAG = "SurfaceFlingerChannel";
    private static final int TRANSACTION_SET_AOD = 30003;
    private static final int TRANSACTION_SET_FINGERPRINT_TYPE = 30006;
    private static final int UDFPS_OPTICAL = 3;
    private static final int UDFPS_OPTICAL_LOCAL_HBM = 6;
    private static final int UDFPS_ULTRASONIC = 2;

    private static class Service {
        private static final IBinder INSTANCE = ServiceManager.checkService(SurfaceFlingerChannel.SURFACEFLINGER_NAME);

        private Service() {
        }
    }

    public static void sendFingerprintTypeToSf(List<FingerprintSensorPropertiesInternal> sensorProperties) throws RemoteException {
        int fpType;
        if (sensorProperties != null && sensorProperties.size() > 0) {
            FingerprintSensorPropertiesInternal sensorProp = sensorProperties.get(0);
            switch (sensorProp.sensorType) {
                case 1:
                    fpType = 1;
                    break;
                case 2:
                case 6:
                    fpType = 2;
                    break;
                case 3:
                    if (FingerprintConfig.isLocalHbm()) {
                        fpType = 6;
                        break;
                    } else {
                        fpType = 3;
                        break;
                    }
                case 4:
                    fpType = 4;
                    break;
                case 5:
                    fpType = 5;
                    break;
                default:
                    fpType = 0;
                    break;
            }
            sendTransaction(TRANSACTION_SET_FINGERPRINT_TYPE, fpType);
            return;
        }
        VSlog.w(TAG, "no fingerprint type : " + (sensorProperties == null ? "null" : "size=0"));
    }

    public static void setAodToSf(boolean hide) {
        sendTransaction(TRANSACTION_SET_AOD, 3, hide ? 1 : 2);
    }

    public static boolean sendTransaction(int transaction, int value) throws RemoteException {
        boolean success;
        StringBuilder sb;
        if (Service.INSTANCE == null) {
            VSlog.w(TAG, "set fingerprint type : SurfaceFlinger denied/invalid instance");
            return false;
        }
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            try {
                data.writeInterfaceToken(SURFACEFLINGER_DESCRIPTOR);
                data.writeInt(value);
                success = Service.INSTANCE.transact(transaction, data, reply, 0);
                data.recycle();
                reply.recycle();
                sb = new StringBuilder();
            } catch (RemoteException | IllegalArgumentException | SecurityException e) {
                VSlog.w(TAG, "set fingerprint type failed : " + e);
                success = false;
                data.recycle();
                reply.recycle();
                sb = new StringBuilder();
            }
            VSlog.d(TAG, sb.append("send ").append(transaction).append(", value:").append(value).append(", success:").append(success).toString());
            return success;
        } catch (Throwable th) {
            data.recycle();
            reply.recycle();
            VSlog.d(TAG, "send " + transaction + ", value:" + value + ", success:false");
            throw th;
        }
    }

    private static boolean sendTransaction(int transaction, int value, int para) {
        boolean success;
        StringBuilder sb;
        if (Service.INSTANCE == null) {
            VSlog.w(TAG, "operation denied/invalid instance");
            return false;
        }
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            try {
                data.writeInterfaceToken(SURFACEFLINGER_DESCRIPTOR);
                data.writeInt(value);
                data.writeInt(para);
                success = Service.INSTANCE.transact(transaction, data, reply, 0);
                data.recycle();
                reply.recycle();
                sb = new StringBuilder();
            } catch (RemoteException | IllegalArgumentException | SecurityException e) {
                VSlog.e(TAG, "operation exception");
                success = false;
                data.recycle();
                reply.recycle();
                sb = new StringBuilder();
            }
            VSlog.d(TAG, sb.append("send ").append(transaction).append(", value:").append(value).append(", para:").append(para).toString());
            return success;
        } catch (Throwable th) {
            data.recycle();
            reply.recycle();
            VSlog.d(TAG, "send " + transaction + ", value:" + value + ", para:" + para);
            throw th;
        }
    }
}
