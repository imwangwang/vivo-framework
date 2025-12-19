package com.vivo.clipboard.remote;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Context;
import android.os.FileUtils;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.provider.Settings;
import android.widget.Toast;
import com.vivo.clipboard.IVivoSupClipboardResult;
import com.vivo.clipboard.remote.VSupClipboardCoWorkImpl;
import com.vivo.common.utils.VLog;
import com.vivo.cowork.device.DeviceInfo;
import com.vivo.cowork.distributed.file.DistributedFileManager;
import java.io.File;
import java.util.HashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import vivo.app.clipboard.VcdUtils;

/* loaded from: classes.dex */
public class VivoRemoteClipDataLoadWrap {
    private static final boolean DEBUG = true;
    private static final long LOAD_CLIP_DATA_DELAY = 550;
    private static final long LOAD_CLIP_DATA_FAILED_DELAY = 1000;
    private static final long LOAD_CLIP_DATA_SUCCESS_DELAY = 32;
    private static final String TAG = "VivoRemoteClipDataLoadWrap";
    private ClipData mClipData;
    private Context mContext;
    private DistributedFileManager mDistributedFileManager;
    private AlertDialog mFilesDownload;
    private VivoRemoteClipDataHandler mHandler;
    private IVivoSupClipboardResult mIVivoRemoteClipDataCallback;
    private HandlerThread mThread;
    private VSupClipboardCoWorkImpl mVCoWorkImpl;
    private VivoRemoteClipData mVivoRemoteClipData;
    private long mTime = 0;
    private Object mLock = new Object();
    private boolean mIsDownloading = false;
    private int mLastProgress = -1;
    private Handler UiHandler = new Handler(Looper.getMainLooper());
    private IVivoRemoteFileDownloadListener mIVivoRemoteFileDownloadListener = new IVivoRemoteFileDownloadListener() { // from class: com.vivo.clipboard.remote.VivoRemoteClipDataLoadWrap.2
        @Override // com.vivo.clipboard.remote.IVivoRemoteFileDownloadListener
        public void onUpdateProgress(VivoRemoteClipData data, double curSize, double totalSize) {
            VivoRemoteClipDataLoadWrap.this.updataProgress((int) ((curSize / totalSize) * 100.0d));
        }

        @Override // com.vivo.clipboard.remote.IVivoRemoteFileDownloadListener
        public void onFileDownloadFailed(VivoRemoteClipData clipData, int errorCode, String errorMsg) {
            VLog.d(VivoRemoteClipDataLoadWrap.TAG, "onFileDownloadFailed !");
            VivoRemoteClipDataLoadWrap.this.onDownloadFileFailedDelay(errorCode, errorMsg);
        }

        @Override // com.vivo.clipboard.remote.IVivoRemoteFileDownloadListener
        public void onFileDownLoadSuccess(VivoRemoteClipData data) {
            VLog.d(VivoRemoteClipDataLoadWrap.TAG, "onFileDownLoadSuccess data: " + data.toString());
            if (data.getDownloadState()) {
                ClipData clipData = data.newClipData();
                VLog.d(VivoRemoteClipDataLoadWrap.TAG, "onFileDownLoadSuccess clipData: " + clipData.toString());
                VivoRemoteClipDataLoadWrap.this.updataProgress(100);
                VivoRemoteClipDataLoadWrap.this.onDownloadFileSucessDelay(clipData);
            }
        }
    };
    private VSupClipboardCoWorkImpl.IVSiwtchStatusListener mIVSiwtchStatusListener = new VSupClipboardCoWorkImpl.IVSiwtchStatusListener() { // from class: com.vivo.clipboard.remote.VivoRemoteClipDataLoadWrap.3
        @Override // com.vivo.clipboard.remote.VSupClipboardCoWorkImpl.IVSiwtchStatusListener
        public void onSwitchChange(DeviceInfo device, int switchType, int switchStatus) {
            if (switchStatus != 1 && VivoRemoteClipDataLoadWrap.this.mVivoRemoteClipData != null && device != null && VivoRemoteClipDataLoadWrap.this.mVivoRemoteClipData.getDeviceId().equals(device.getDeviceId())) {
                if (switchType == 512 || switchType == 8192 || switchType == 2 || switchType == 8) {
                    VivoRemoteFileDownloadManager.getInstance().cancelAllTask();
                    if (VivoRemoteClipDataLoadWrap.this.mIsDownloading) {
                        VivoRemoteClipDataLoadWrap.this.onClipDataFailed(-3, IVivoRemoteClipDataCallback.CLIP_ERROR_MSG_TRANSPORT);
                    }
                }
            }
        }

        @Override // com.vivo.clipboard.remote.VSupClipboardCoWorkImpl.IVSiwtchStatusListener
        public void onLocalSwitchChange(int switchType, int switchStatus) {
            if (switchStatus == 1) {
                return;
            }
            if (switchType == 512 || switchType == 8192 || switchType == 2 || switchType == 8) {
                VivoRemoteFileDownloadManager.getInstance().cancelAllTask();
                if (VivoRemoteClipDataLoadWrap.this.mIsDownloading) {
                    VivoRemoteClipDataLoadWrap.this.onClipDataFailed(-3, IVivoRemoteClipDataCallback.CLIP_ERROR_MSG_TRANSPORT);
                }
            }
        }
    };

    public VivoRemoteClipDataLoadWrap(Context context, Handler workHandler) {
        this.mContext = null;
        this.mHandler = null;
        this.mContext = context;
        this.mHandler = new VivoRemoteClipDataHandler(workHandler.getLooper());
        this.mVCoWorkImpl = VSupClipboardCoWorkImpl.getInstance(context, workHandler);
    }

    public ClipData loadRemoteClipData(ClipData clipData, IVivoSupClipboardResult callback) {
        this.mIVivoRemoteClipDataCallback = callback;
        createVivoClipboardIfNeed();
        this.mVivoRemoteClipData = new VivoRemoteClipData(clipData);
        VLog.d(TAG, "get primary clip data:" + this.mVivoRemoteClipData.toString());
        VivoRemoteFileDownloadManager.getInstance().cancelAllTask();
        this.mIsDownloading = true;
        this.mLastProgress = -1;
        if (!VivoSupClipboardRemoteCtrl.isClipboardEnable(this.mContext)) {
            onClipDataFailed(-100, IVivoRemoteClipDataCallback.CLIP_ERROR_MSG_UNKNOWN);
            return null;
        }
        if (this.mVivoRemoteClipData.isRemote() && this.mVivoRemoteClipData.containUris()) {
            onClipDataLocal(this.mVivoRemoteClipData);
            return null;
        }
        VLog.d(TAG, "load remote, clipData is local or don't have uri");
        return clipData;
    }

    public void cancelLoadRemotePrimaryClip() {
        VLog.d(TAG, "cancel Load RemotePrimaryClip");
        VivoRemoteFileDownloadManager.getInstance().cancelAllTask();
        onClipDataFailed(-1, IVivoRemoteClipDataCallback.CLIP_ERROR_MSG_CANCEL);
    }

    private void onClipDataLocal(VivoRemoteClipData clipData) {
        if (this.mVCoWorkImpl != null) {
            if (!checkLocalAndRemoteDeviceEnable()) {
                onClipDataFailed(-3, IVivoRemoteClipDataCallback.CLIP_ERROR_MSG_TRANSPORT);
                return;
            }
            showFilesDownloadProgress();
            this.mVCoWorkImpl.setIVSiwtchStatusListener(this.mIVSiwtchStatusListener);
            this.mVCoWorkImpl.startCoWorkByLoadClipData(this.mVivoRemoteClipData.getDeviceId());
            Message msg = Message.obtain(this.mHandler, 1501);
            this.mHandler.sendMessageDelayed(msg, LOAD_CLIP_DATA_DELAY);
            return;
        }
        onClipDataFailed(-100, IVivoRemoteClipDataCallback.CLIP_ERROR_MSG_UNKNOWN);
    }

    private void createVivoClipboardIfNeed() {
        File clipFolder = new File(VivoRemoteClipConstans.IMAGE_PATH_REMOTE);
        VLog.d(TAG, "create VivoClipboard clip:" + clipFolder + " exists:" + Boolean.valueOf(clipFolder.exists()));
        if (clipFolder.exists()) {
            VLog.d(TAG, "delete dir contents");
            try {
                FileUtils.deleteContents(clipFolder);
                return;
            } catch (Exception e) {
                VLog.d(TAG, "delete dir contents error:" + e.getMessage());
                return;
            }
        }
        try {
            boolean result = clipFolder.mkdirs();
            setFilePermissions(clipFolder.getPath());
            VLog.d(TAG, "mk dirs " + clipFolder.getPath() + " result:" + result);
        } catch (Exception e2) {
            VLog.d(TAG, "mk dirs and chmod error" + e2.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onClipDataLocalInternal() throws InterruptedException {
        try {
            CountDownLatch latch = this.mVCoWorkImpl.getConnectSignal(this.mVivoRemoteClipData.getDeviceId());
            if (latch != null) {
                boolean ret = latch.await(VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS);
                if (!ret) {
                    onClipDataFailed(-5, IVivoRemoteClipDataCallback.CLIP_ERROR_MSG_CONNECT_TIMEOUT);
                    return;
                }
            }
        } catch (InterruptedException e) {
            VLog.d(TAG, "VivoRemoteClipData CoWork timeout: " + e.getMessage());
        }
        if (!checkLocalAndRemoteDeviceEnable()) {
            onClipDataFailed(-3, IVivoRemoteClipDataCallback.CLIP_ERROR_MSG_TRANSPORT);
            return;
        }
        this.mDistributedFileManager = this.mVCoWorkImpl.getDistributedFileManager();
        if (this.mDistributedFileManager == null) {
            VLog.d(TAG, "VivoRemoteClipData CoWork error mDistributedFileManager: " + this.mDistributedFileManager);
            onClipDataFailed(-100, IVivoRemoteClipDataCallback.CLIP_ERROR_MSG_UNKNOWN);
        } else {
            initLocalPaths(this.mVivoRemoteClipData, this.mDistributedFileManager);
            VLog.d(TAG, " after init local path: " + this.mVivoRemoteClipData.toString());
            addDownloadTask(this.mVivoRemoteClipData, this.mIVivoRemoteFileDownloadListener);
        }
    }

    private void initLocalPaths(VivoRemoteClipData clipData, DistributedFileManager distributedFileManager) {
        String path;
        for (int i = 0; i < clipData.getItems().size(); i++) {
            if (clipData.getItems().get(i).getRemoteItem() != null) {
                VLog.d(TAG, "init local srcPath: " + clipData.getItems().get(i).getRemoteItem().getSrcPath());
                try {
                    path = distributedFileManager.getMediaDistributedFullPath(clipData.getDeviceId(), clipData.getItems().get(i).getRemoteItem().getSrcPath());
                } catch (RemoteException e) {
                    VLog.d(TAG, "init local path error: " + e.getMessage());
                    path = "";
                }
                VLog.d(TAG, "init local spotPath: " + path);
                clipData.getItems().get(i).getRemoteItem().setSpotPath(path);
            }
        }
    }

    private void addDownloadTask(VivoRemoteClipData data, IVivoRemoteFileDownloadListener listener) {
        VivoRemoteFileDownloadTask task = new VivoRemoteFileDownloadTask(this.mContext, data, this.mIVivoRemoteFileDownloadListener);
        VivoRemoteFileDownloadManager.getInstance().addDownloadTask(task);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onClipDataSuccess(ClipData clipData) {
        VLog.d(TAG, "onClipDataSuccess clipData: " + clipData.toString());
        synchronized (this.mLock) {
            if (this.mIsDownloading) {
                this.mIsDownloading = false;
                if (this.mIVivoRemoteClipDataCallback != null) {
                    try {
                        this.mIVivoRemoteClipDataCallback.onLoadClipDataSuccess(clipData);
                    } catch (Exception e) {
                        VLog.d(TAG, "onClipDataSuccess callback error: " + e.getMessage());
                    }
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onClipDataFailed(int errorCode, String errorMsg) {
        VLog.d(TAG, "onClipDataFailed showToast errorCode: " + errorCode + " errorMsg:" + errorMsg);
        synchronized (this.mLock) {
            if (this.mIsDownloading) {
                this.mIsDownloading = false;
                switch (errorCode) {
                    case -5:
                        showToastTimeOut(this.mContext);
                        break;
                    case -4:
                    default:
                        showToast(this.mContext, 51249279);
                        break;
                    case -3:
                        showToast(this.mContext);
                        break;
                    case -2:
                    case -1:
                        break;
                }
                if (this.mIVivoRemoteClipDataCallback != null) {
                    try {
                        this.mIVivoRemoteClipDataCallback.onLoadClipDataFailed(errorCode, errorMsg);
                    } catch (Exception e) {
                        VLog.d(TAG, "onClipDataFailed callback error: " + e.getMessage());
                    }
                }
            }
        }
    }

    private void showFilesDownloadProgress() {
        String deviceName = "vivo ";
        if (this.mVivoRemoteClipData != null) {
            deviceName = this.mVivoRemoteClipData.getDeviceName();
        }
        if (this.mIVivoRemoteClipDataCallback != null) {
            try {
                this.mIVivoRemoteClipDataCallback.onShowProgressDialog(deviceName, "");
            } catch (Exception e) {
                VLog.d(TAG, "show progress Dialog error: " + e.getMessage());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updataProgress(int progress) {
        if (this.mIVivoRemoteClipDataCallback != null && progress != this.mLastProgress) {
            try {
                this.mIVivoRemoteClipDataCallback.notifyProgress(progress);
                this.mLastProgress = progress;
            } catch (Exception e) {
                VLog.d(TAG, "upate progress Dialog error: " + e.getMessage());
            }
        }
    }

    private void showToastTimeOut(Context context) {
        if (this.mVivoRemoteClipData != null && this.mVivoRemoteClipData.getDeviceType() == 64) {
            showToast(context, 51249278);
        } else {
            showToast(context);
        }
    }

    private void showToast(Context context) {
        if (this.mVivoRemoteClipData != null && this.mVCoWorkImpl != null) {
            VSupClipboardCoWorkImpl.DeviceOpt opt = this.mVCoWorkImpl.getDeviceOpt(this.mVivoRemoteClipData.getDeviceId());
            VSupClipboardCoWorkImpl.DeviceOpt owner = this.mVCoWorkImpl.getOwner();
            int remoteStatus = opt != null ? opt.checkSwitchStatus() : 0;
            int localStatus = owner != null ? owner.checkSwitchStatus() : 0;
            VLog.d(TAG, "showToast opt:" + (opt != null ? opt.toString() : " null ") + " owner:" + (owner != null ? owner.toString() : " null ") + " remoteStatus:" + remoteStatus + " localStatus:" + localStatus);
            if (this.mVivoRemoteClipData.getDeviceType() == 64 && (opt == null || !opt.isConnected())) {
                showToast(context, 51249278);
                return;
            }
            boolean isPCTransfer = this.mVivoRemoteClipData.isP2PChannelEnable();
            boolean isScreenMirroring = false;
            try {
                isScreenMirroring = Settings.Secure.getInt(this.mContext.getContentResolver(), "vivo_cast_state") == 1;
            } catch (Exception e) {
                VLog.d(TAG, "showToast Screen mirror check error: " + e.getMessage());
            }
            VLog.d(TAG, "showToast isPCTransfer:" + isPCTransfer + " isScreenMirroring:" + isScreenMirroring);
            if (isPCTransfer || isScreenMirroring) {
                showToast(context, 51249279);
                return;
            }
            switch (localStatus) {
                case 1:
                    showToast(context, 51249277);
                    return;
                case 2:
                    showToast(context, 51249280);
                    return;
                default:
                    switch (remoteStatus) {
                        case 1:
                            showToast(context, 51249277);
                            break;
                        case 2:
                            showToast(context, 51249280);
                            break;
                    }
                    return;
            }
        }
        showToast(context, 51249279);
    }

    private void showToast(Context context, int resId) {
        String message;
        if (resId == 51249279 && this.mVivoRemoteClipData != null) {
            message = String.format(context.getString(resId), this.mVivoRemoteClipData.getDeviceName());
        } else {
            message = context.getString(resId);
        }
        showToast(context, message);
    }

    private void showToast(final Context context, final String message) {
        VLog.d(TAG, "showToast: " + message);
        this.UiHandler.post(new Runnable() { // from class: com.vivo.clipboard.remote.VivoRemoteClipDataLoadWrap.1
            @Override // java.lang.Runnable
            public void run() {
                Toast.makeText(context, message, 0).show();
            }
        });
    }

    private boolean checkLocalAndRemoteDeviceEnable() {
        if (this.mVivoRemoteClipData != null && this.mVCoWorkImpl != null) {
            VSupClipboardCoWorkImpl.DeviceOpt opt = this.mVCoWorkImpl.getDeviceOpt(this.mVivoRemoteClipData.getDeviceId());
            VSupClipboardCoWorkImpl.DeviceOpt owner = this.mVCoWorkImpl.getOwner();
            boolean isPCData = this.mVivoRemoteClipData.getDeviceType() == 64;
            boolean isPCTransfer = this.mVivoRemoteClipData.isP2PChannelEnable();
            boolean isScreenMirroring = false;
            try {
                isScreenMirroring = Settings.Secure.getInt(this.mContext.getContentResolver(), "vivo_cast_state") == 1;
            } catch (Exception e) {
                VLog.d(TAG, "Screen mirror check error: " + e.getMessage());
            }
            VLog.d(TAG, "check pc and screen mirror  isPCData: " + isPCData + " isPCTransfer: " + isPCTransfer + " isScreenMirroring: " + isScreenMirroring);
            if (isPCTransfer || isPCData || isScreenMirroring) {
                return true;
            }
            int remoteStatus = opt != null ? opt.checkSwitchStatus() : 0;
            int localStatus = owner != null ? owner.checkSwitchStatus() : 0;
            VLog.d(TAG, "check local remote device remoteStatus: " + remoteStatus + " localStatus:" + localStatus);
            if (remoteStatus == 1 || remoteStatus == 2 || localStatus == 1 || localStatus == 2) {
                return false;
            }
        }
        return true;
    }

    private void vcd_success(ClipData clipData) {
        if (this.mVivoRemoteClipData != null && this.mVCoWorkImpl != null && this.mVivoRemoteClipData != null) {
            VSupClipboardCoWorkImpl.DeviceOpt opt = this.mVCoWorkImpl.getDeviceOpt(this.mVivoRemoteClipData.getDeviceId());
            VSupClipboardCoWorkImpl.DeviceOpt owner = this.mVCoWorkImpl.getOwner();
            if (opt != null && owner != null) {
                HashMap<String, String> vcd_send = new HashMap<>();
                vcd_send.put("original_equ", resetDeviceType(opt.mDeviceInfo.getDeviceType()));
                vcd_send.put("target_equ", resetDeviceType(owner.mDeviceInfo.getDeviceType()));
                vcd_send.put("file_type", resetFileType(this.mVivoRemoteClipData.getType()));
                VcdUtils.vcd_lc_1(this.mContext, "F302", "F302|10019", vcd_send);
            }
        }
    }

    private void vcd_load() {
        if (this.mVivoRemoteClipData != null && this.mVCoWorkImpl != null && this.mVivoRemoteClipData != null) {
            VSupClipboardCoWorkImpl.DeviceOpt opt = this.mVCoWorkImpl.getDeviceOpt(this.mVivoRemoteClipData.getDeviceId());
            VSupClipboardCoWorkImpl.DeviceOpt owner = this.mVCoWorkImpl.getOwner();
            if (opt != null && owner != null) {
                HashMap<String, String> vcd_send = new HashMap<>();
                vcd_send.put("original_equ", resetDeviceType(opt.mDeviceInfo.getDeviceType()));
                vcd_send.put("target_equ", resetDeviceType(owner.mDeviceInfo.getDeviceType()));
                vcd_send.put("file_type", resetFileType(this.mVivoRemoteClipData.getType()));
                VcdUtils.vcd_lc_1(this.mContext, "F302", "F302|10016", vcd_send);
            }
        }
    }

    private String resetDeviceType(int type) {
        switch (type) {
            case 32:
                return "1";
            case 64:
                return "3";
            case 256:
                return "2";
            default:
                return "0";
        }
    }

    private String resetFileType(int type) {
        switch (type) {
            case 1:
                return "1";
            case 2:
            case 3:
                return "2";
            case 4:
                return "3";
            case 5:
            case 6:
            case 7:
            default:
                return "0";
            case 8:
                return "4";
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onDownloadFileFailedDelay(int errorCode, String errorMsg) {
        Message msg = Message.obtain(this.mHandler, 1503);
        msg.arg1 = errorCode;
        msg.obj = errorMsg;
        this.mHandler.sendMessageDelayed(msg, 1000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onDownloadFileSucessDelay(ClipData clipData) {
        Message msg = Message.obtain(this.mHandler, 1504);
        msg.obj = clipData;
        this.mHandler.sendMessageDelayed(msg, LOAD_CLIP_DATA_SUCCESS_DELAY);
    }

    private static void setFilePermissions(String path) {
        FileUtils.setPermissions(path, 511, -1, -1);
    }

    public class VivoRemoteClipDataHandler extends Handler {
        public static final int MSG_HANDLE_CLIP_DATA = 1501;
        public static final int MSG_HANDLE_DISMISS_DIALOG = 1502;
        public static final int MSG_HANDLE_DOWNLOAD_FIALED = 1503;
        public static final int MSG_HANDLE_DOWNLOAD_SUCCESS = 1504;

        public VivoRemoteClipDataHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws InterruptedException {
            VLog.d(VivoRemoteClipDataLoadWrap.TAG, "handle Message: " + msg.what);
            switch (msg.what) {
                case 1501:
                    VivoRemoteClipDataLoadWrap.this.onClipDataLocalInternal();
                    break;
                case 1502:
                default:
                    VLog.d(VivoRemoteClipDataLoadWrap.TAG, "VivoRemoteClipDataHandler received unknown message " + msg.what);
                    break;
                case 1503:
                    int errorCode = msg.arg1;
                    String errorMsg = (String) msg.obj;
                    VivoRemoteClipDataLoadWrap.this.onClipDataFailed(errorCode, errorMsg);
                    break;
                case 1504:
                    ClipData clipData = (ClipData) msg.obj;
                    VivoRemoteClipDataLoadWrap.this.onClipDataSuccess(clipData);
                    break;
            }
        }
    }
}
