package com.vivo.sensor.SDC.brightness.scene;

import android.content.Context;
import android.hardware.display.DisplayManager;
import android.hardware.display.DisplayManagerInternal;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.view.Display;
import android.view.SurfaceControlHdrLayerInfoListener;
import com.android.server.LocalServices;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
public class HdrChangeListener extends BaseSceneRecord {
    private static final float HDR_PERCENT_OF_SCREEN_REQUIRED = 0.15f;
    private static final int MSG_DISPLAY_CHANGED = 2;
    private static final int MSG_HDR_CHANGE = 3;
    private static final int MSG_HDR_LISTEN = 1;
    private static final String TAG = "HdrChangeListener";
    private static HdrChangeListener sInstance = null;
    private Context mContext;
    private DisplayManager mDisplayManager;
    private DisplayManagerInternal mDisplayManagerInternal;
    private int mWidth = 0;
    private int mHeight = 0;
    private boolean mIsHdrLayerPresent = false;
    private DisplayManager.DisplayListener mHdrDisplayListener = new DisplayManager.DisplayListener() { // from class: com.vivo.sensor.SDC.brightness.scene.HdrChangeListener.1
        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayAdded(int displayId) {
        }

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayRemoved(int displayId) {
        }

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayChanged(int displayId) {
            if (HdrChangeListener.this.mHandler != null) {
                Message msg = HdrChangeListener.this.mHandler.obtainMessage(2);
                msg.arg1 = displayId;
                HdrChangeListener.this.mHandler.sendMessage(msg);
            }
        }
    };
    private HdrHandler mHandler = new HdrHandler(SDCImpl.getThread().getLooper());

    public static HdrChangeListener getInstance(Context context) {
        if (sInstance == null) {
            synchronized (HdrChangeListener.class) {
                if (sInstance == null) {
                    sInstance = new HdrChangeListener(context);
                }
            }
        }
        return sInstance;
    }

    private HdrChangeListener(Context context) {
        this.mDisplayManagerInternal = null;
        this.mContext = context;
        this.mDisplayManagerInternal = (DisplayManagerInternal) LocalServices.getService(DisplayManagerInternal.class);
        this.mHandler.sendEmptyMessage(1);
    }

    private class HdrHandler extends Handler {
        public HdrHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    HdrChangeListener.this.listenHdr();
                    break;
                case 2:
                    HdrChangeListener.this.runDisplayChanged(msg.arg1);
                    break;
                case 3:
                    HdrChangeListener.this.handleHdrChange(msg.arg1);
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void listenHdr() {
        try {
            this.mDisplayManager = (DisplayManager) this.mContext.getSystemService("display");
            this.mDisplayManager.registerDisplayListener(this.mHdrDisplayListener, this.mHandler);
            Display display = this.mDisplayManager.getDisplay(0);
            this.mWidth = display.getWidth();
            this.mHeight = display.getHeight();
        } catch (Exception e) {
            SElog.e(TAG, "listenHdr exception " + e);
        }
    }

    class HdrListener extends SurfaceControlHdrLayerInfoListener {
        HdrListener() {
        }

        public void onHdrInfoChanged(IBinder iBinder, int i, int i2, int i3, int i4, float f) {
            boolean z = i > 0 && ((float) (i2 * i3)) >= ((float) (HdrChangeListener.this.mWidth * HdrChangeListener.this.mHeight)) * HdrChangeListener.HDR_PERCENT_OF_SCREEN_REQUIRED;
            if (HdrChangeListener.this.mIsHdrLayerPresent != z) {
                HdrChangeListener.this.mIsHdrLayerPresent = z;
                HdrChangeListener.this.mHandler.removeMessages(3);
                Message messageObtainMessage = HdrChangeListener.this.mHandler.obtainMessage(3);
                messageObtainMessage.arg1 = HdrChangeListener.this.mIsHdrLayerPresent ? 1 : 0;
                HdrChangeListener.this.mHandler.sendMessageDelayed(messageObtainMessage, 1000L);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void runDisplayChanged(int displayId) {
        try {
            Display display = this.mDisplayManager.getDisplay(displayId);
            this.mWidth = display.getWidth();
            this.mHeight = display.getHeight();
        } catch (Exception e) {
            SElog.e(TAG, "runDisplayChanged exception " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleHdrChange(int hdr) {
        if (BrightnessInfo.getHdrMode() != hdr) {
            SElog.d(TAG, "setHdrMode = " + hdr);
            BrightnessInfo.setHdrMode(hdr);
            handleSceneChange(this.mContext, hdr == 1 ? 50 : 51, getNitAndLcm());
        }
    }
}
