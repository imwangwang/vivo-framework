package com.vivo.clipboard;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemProperties;
import android.util.Slog;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class VivoClipInterceptController {
    private static final String CLIP_UPLOAD_INTERVAL_SYS = "vigour.test.clip.interval";
    private static final int MAX_UPLOAD_ITEM = 1000;
    private static final String TAG = "VivoClipInterceptController";
    public static VivoClipInterceptController mInstance = null;
    private ClipInterceptControllerHandler mClipInterceptControllerHandler;
    private Context mContext;
    private VivoClipInterceptOpt mVivoClipInterceptOpt;
    private Handler mWorkerHandler;
    private final Object mLock = new Object();
    private long MAX_UPLOAD_INTERVAL = 600000;
    private long mUploadIntervalTemp = -1;
    private ArrayList<VivoClipInterceptData> mClipInterceptListPending = new ArrayList<>();
    private long mLastUploadTime = System.currentTimeMillis();

    private VivoClipInterceptController(Context context, Handler workHandler) {
        this.mContext = context;
        this.mWorkerHandler = workHandler;
        this.mVivoClipInterceptOpt = new VivoClipInterceptOpt(context, this.mWorkerHandler);
        this.mClipInterceptControllerHandler = new ClipInterceptControllerHandler(this.mWorkerHandler.getLooper());
    }

    public static VivoClipInterceptController getInstance(Context context, Handler workHandler) {
        if (mInstance == null) {
            synchronized (VivoClipInterceptController.class) {
                if (mInstance == null) {
                    mInstance = new VivoClipInterceptController(context, workHandler);
                }
            }
        }
        return mInstance;
    }

    public void addClipInterceptData(VivoClipInterceptData data, int userId) {
        if (VivoClipboardDebugConfig.DEBUG) {
            VLog.d(TAG, "addClipInterceptData data:" + data.toString());
        }
        if (VivoClipboardDebugConfig.DEBUG) {
            this.mUploadIntervalTemp = SystemProperties.getLong(CLIP_UPLOAD_INTERVAL_SYS, this.mUploadIntervalTemp);
            VLog.d(TAG, "addClipInterceptData upload temp interval: " + this.mUploadIntervalTemp);
            if (this.mUploadIntervalTemp > 0) {
                this.MAX_UPLOAD_INTERVAL = this.mUploadIntervalTemp;
            }
        }
        synchronized (this.mLock) {
            this.mClipInterceptListPending.add(data);
        }
        uploadClipInterceptData(userId);
    }

    private void uploadClipInterceptData(int userId) {
        long curTime = System.currentTimeMillis();
        if (!this.mClipInterceptControllerHandler.hasEqualMessages(1001, Integer.valueOf(userId))) {
            Message uploadMessage = Message.obtain(this.mClipInterceptControllerHandler, 1001, userId, 0, Integer.valueOf(userId));
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(TAG, "uploadClipInterceptData mLastUploadTime:" + this.mLastUploadTime + " curTime:" + curTime + " (curTime - mLastUploadTime):" + (curTime - this.mLastUploadTime));
            }
            if (curTime - this.mLastUploadTime >= this.MAX_UPLOAD_INTERVAL) {
                if (VivoClipboardDebugConfig.DEBUG) {
                    VLog.d(TAG, "send upload message");
                }
                this.mClipInterceptControllerHandler.sendMessage(uploadMessage);
                return;
            } else {
                if (VivoClipboardDebugConfig.DEBUG) {
                    VLog.d(TAG, "send upload message delay " + (this.MAX_UPLOAD_INTERVAL - (curTime - this.mLastUploadTime)));
                }
                this.mClipInterceptControllerHandler.sendMessageDelayed(uploadMessage, this.MAX_UPLOAD_INTERVAL - (curTime - this.mLastUploadTime));
                return;
            }
        }
        long lastUploadTime = this.mLastUploadTime;
        int size = this.mClipInterceptListPending.size();
        if (curTime < lastUploadTime || size >= 1000) {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(TAG, "uploadClipInterceptData immediately curTime - lastTime:" + (curTime - lastUploadTime) + " size:" + size);
            }
            Message upload = Message.obtain(this.mClipInterceptControllerHandler, 1001, userId, 0, Integer.valueOf(userId));
            this.mClipInterceptControllerHandler.sendMessage(upload);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void uploadClipInterceptDataInternal(int userId) {
        if (VivoClipboardDebugConfig.DEBUG) {
            VLog.d(TAG, "uploadClipInterceptDataInternal mClipInterceptListPending.size():" + this.mClipInterceptListPending.size());
        }
        synchronized (this.mLock) {
            if (this.mClipInterceptListPending.size() > 0) {
                this.mClipInterceptControllerHandler.removeEqualMessages(1001, Integer.valueOf(userId));
                long curTime = System.currentTimeMillis();
                if (VivoClipboardDebugConfig.DEBUG) {
                    VLog.d(TAG, "uploadClipInterceptDataInternal mLastUploadTime:" + this.mLastUploadTime + " curTime:" + curTime + "(curTime - mLastUploadTime):" + (curTime - this.mLastUploadTime));
                }
                if (curTime - this.mLastUploadTime >= this.MAX_UPLOAD_INTERVAL || curTime < this.mLastUploadTime || this.mClipInterceptListPending.size() >= 1000) {
                    this.mLastUploadTime = System.currentTimeMillis();
                    ArrayList<VivoClipInterceptData> uploadData = new ArrayList<>();
                    uploadData.addAll(this.mClipInterceptListPending);
                    this.mClipInterceptListPending.clear();
                    this.mVivoClipInterceptOpt.updateClipInterceptData(uploadData, userId);
                } else {
                    Message uploadMessage = Message.obtain(this.mClipInterceptControllerHandler, 1001, userId, 0, Integer.valueOf(userId));
                    this.mClipInterceptControllerHandler.sendMessageDelayed(uploadMessage, this.MAX_UPLOAD_INTERVAL - (curTime - this.mLastUploadTime));
                }
            }
        }
    }

    private class ClipInterceptControllerHandler extends Handler {
        public static final int MSG_UPLOAD = 1001;

        ClipInterceptControllerHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(VivoClipInterceptController.TAG, "handle Message: " + msg.what);
            }
            switch (msg.what) {
                case 1001:
                    int userId = msg.arg1;
                    VivoClipInterceptController.this.uploadClipInterceptDataInternal(userId);
                    break;
                default:
                    Slog.wtf(VivoClipInterceptController.TAG, "ClipInterceptControllerHandler received unknown message " + msg.what);
                    break;
            }
        }
    }
}
