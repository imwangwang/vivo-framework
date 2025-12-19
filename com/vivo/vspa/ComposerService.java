package com.vivo.vspa;

import android.os.IBinder;
import android.os.Parcel;
import android.os.Process;
import android.os.ServiceManager;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public final class ComposerService {
    private static final int FRAME_RATE_MANAGER_BEGIN = 110050;
    private static final int REFRESH_RATE_MANAGER_END = 110149;
    private static final int SET_PROMOTION_APP_MOVING = 110064;
    private static final int SET_PROMOTION_FRAME_INFO = 110063;
    private static final String SURFACEFLINGER_DESCRIPTOR = "android.ui.ISurfaceComposer";
    private static final String SURFACEFLINGER_NAME = "SurfaceFlinger";
    private static final String TAG = "SfUtils";
    private static int sMyPid = 0;

    private static class Service {
        private static final IBinder INSTANCE = ServiceManager.checkService(ComposerService.SURFACEFLINGER_NAME);

        private Service() {
        }
    }

    public static void initialize() {
        sMyPid = Process.myPid();
    }

    public static void setPromotionFrameInfo(int frameRate, int frameType, int frameFlags) {
        if (Service.INSTANCE == null) {
            return;
        }
        Parcel data = Parcel.obtain();
        try {
            try {
                data.writeInterfaceToken(SURFACEFLINGER_DESCRIPTOR);
                data.writeInt(sMyPid);
                data.writeInt(frameRate);
                data.writeInt(frameType);
                data.writeInt(frameFlags);
                Service.INSTANCE.transact(SET_PROMOTION_FRAME_INFO, data, null, 1);
            } catch (Exception e) {
                VLog.e(TAG, "setPromotionFrameInfo error : ", e);
            }
        } finally {
            data.recycle();
        }
    }

    public static void setPromotionAppMoving(boolean moving) {
        if (Service.INSTANCE == null) {
            return;
        }
        Parcel data = Parcel.obtain();
        try {
            try {
                data.writeInterfaceToken(SURFACEFLINGER_DESCRIPTOR);
                data.writeInt(sMyPid);
                data.writeInt(moving ? 1 : 0);
                Service.INSTANCE.transact(SET_PROMOTION_APP_MOVING, data, null, 1);
            } catch (Exception e) {
                VLog.e(TAG, "setPromotionAppMoving error : ", e);
            }
        } finally {
            data.recycle();
        }
    }
}
