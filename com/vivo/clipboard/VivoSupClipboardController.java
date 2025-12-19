package com.vivo.clipboard;

import android.content.ClipData;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.os.UserHandle;
import android.util.Size;
import com.vivo.clipboard.remote.VivoRemoteClipDataLoadWrap;
import com.vivo.clipboard.remote.VivoSupClipboardRemote;
import com.vivo.clipboard.remote.VivoSupClipboardRemoteCtrl;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class VivoSupClipboardController implements Handler.Callback {
    private static final int MSG_CANCEL_LOAD_REMOTE_CLIPDATA = 8;
    private static final int MSG_LOAD_REMOTE_CLIPDATA = 7;
    private static final int MSG_ON_ADD_CLIPDATA = 1;
    private static final int MSG_ON_HIDE_CLIPBOARD = 3;
    private static final int MSG_ON_LOAD_BITMAP = 5;
    private static final int MSG_ON_NOTIFY_UPDATE = 4;
    private static final int MSG_ON_SHOW_CLIPBOARD = 2;
    private static final int MSG_WAKEUP_CLIPBOARD = 6;
    private static final String TAG = "VivoSupClipboardController";
    private static VivoSupClipboardController mInstance = null;
    private VivoSupClipboardRemote mClipRemote;
    private VivoRemoteClipDataLoadWrap mClipRemoteLoad;
    private Context mContext;
    private List<VivoSupClipData> mCurSupClipData;
    private final Object mLock;
    private List<ClipData> mPendingClipData;
    private HandlerThread mThread;
    private Handler mWorkHandler;

    private VivoSupClipboardController() {
        this.mContext = null;
        this.mLock = new Object();
        init();
    }

    public static VivoSupClipboardController getInstance() {
        return Holder.INSTANCE;
    }

    public void setContext(Context context) {
        this.mContext = context;
    }

    public Context getContext() {
        return this.mContext;
    }

    public void init() {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "vivo sup clipboard controller init");
        }
        this.mCurSupClipData = new ArrayList();
        this.mPendingClipData = new ArrayList();
        this.mThread = new HandlerThread(TAG, 0);
        this.mThread.start();
        this.mWorkHandler = new Handler(this.mThread.getLooper(), this);
    }

    @Override // android.os.Handler.Callback
    public boolean handleMessage(Message msg) {
        switch (msg.what) {
            case 1:
                VivoSupClipboardDataWrap data = (VivoSupClipboardDataWrap) msg.obj;
                onAddClipData(data);
                break;
            case 4:
                VivoSupClipboardDataWrap dataUpdata = (VivoSupClipboardDataWrap) msg.obj;
                try {
                    if (dataUpdata.mVivoSupClipData != null && dataUpdata.mResult != null) {
                        ArrayList<VivoSupClipData> result = new ArrayList<>();
                        result.add(dataUpdata.mVivoSupClipData);
                        dataUpdata.mResult.sendResult(result);
                        break;
                    }
                } catch (Exception e) {
                    if (VivoSupClipConstans.DEBUG) {
                        VLog.d(TAG, "send Result error: " + e.getMessage() + " " + e.getStackTrace());
                        return true;
                    }
                    return true;
                }
                break;
            case 5:
                VivoSupClipboardDataWrap dataBitmap = (VivoSupClipboardDataWrap) msg.obj;
                onLoadBitmap(dataBitmap);
                break;
            case 6:
                onWakeupClipboardRemote(msg.arg1);
                break;
            case 7:
                VivoSupClipboardDataWrap dataRemote = (VivoSupClipboardDataWrap) msg.obj;
                onLoadRemoteClipData(dataRemote);
                break;
            case 8:
                onCancelLoadRemotePrimaryClip(msg.arg1);
                break;
        }
        return true;
    }

    public void addClipData(ClipData clipData, int userId, IVivoSupClipboardResult result) {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "addClipData");
        }
        Message msg = this.mWorkHandler.obtainMessage();
        msg.what = 1;
        msg.obj = new VivoSupClipboardDataWrap(clipData, userId, result);
        msg.sendToTarget();
    }

    private void onAddClipData(final VivoSupClipboardDataWrap data) {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "onAddClipData data:" + data + " data.mClipData:" + data.mClipData);
        }
        if (data != null && data.mClipData != null) {
            final VivoSupClipData supClipData = VivoSupClipOperator.checkClipData(data.mClipData);
            data.mVivoSupClipData = supClipData;
            if (supClipData != null) {
                supClipData.setUserId(data.mUserId);
                supClipData.setInitState(0);
                supClipData.setClipData(data.mClipData);
                if (this.mClipRemote == null) {
                    this.mClipRemote = new VivoSupClipboardRemote(this.mContext, this.mWorkHandler);
                }
                VivoSupClipboardCoreThread.getInstance().submit(new Runnable() { // from class: com.vivo.clipboard.VivoSupClipboardController.1
                    @Override // java.lang.Runnable
                    public void run() {
                        supClipData.load();
                        VivoSupClipboardController.this.notifyUpdate(data);
                        if (VivoSupClipConstans.DEBUG) {
                            VLog.d(VivoSupClipboardController.TAG, "onAddClipData save clip");
                        }
                        if (VivoSupClipboardController.this.mClipRemote != null && VivoSupClipboardRemoteCtrl.isClipboardEnable(VivoSupClipboardController.this.mContext) && !supClipData.getXSpace()) {
                            VivoSupClipboardController.this.mClipRemote.sendClipData(supClipData);
                        }
                    }
                });
            }
        }
    }

    public void showClipboard(int userId) {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "showClipboard");
        }
    }

    public void wakeupClipboardRemote(int userId) {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "wakeupClipboardRemote");
        }
        Message msg = this.mWorkHandler.obtainMessage();
        msg.what = 6;
        msg.arg1 = userId;
        msg.sendToTarget();
    }

    public void loadRemoteClipData(ClipData clipData, int userId, IVivoSupClipboardResult result) {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "loadRemoteClipData");
        }
        Message msg = this.mWorkHandler.obtainMessage();
        msg.what = 7;
        msg.obj = new VivoSupClipboardDataWrap(clipData, userId, result);
        msg.sendToTarget();
    }

    private void onLoadRemoteClipData(final VivoSupClipboardDataWrap data) {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "onLoadRemoteClipData data:" + data + " data.mClipData:" + data.mClipData);
        }
        if (data != null && data.mClipData != null) {
            if (this.mClipRemoteLoad == null) {
                this.mClipRemoteLoad = new VivoRemoteClipDataLoadWrap(this.mContext, this.mWorkHandler);
            }
            VivoSupClipboardCoreThread.getInstance().submit(new Runnable() { // from class: com.vivo.clipboard.VivoSupClipboardController.2
                @Override // java.lang.Runnable
                public void run() {
                    VivoSupClipboardController.this.mClipRemoteLoad.loadRemoteClipData(data.mClipData, data.mResult);
                }
            });
        }
    }

    public void cancelLoadRemotePrimaryClip(int userId) {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "cancelLoadRemotePrimaryClip");
        }
        Message msg = this.mWorkHandler.obtainMessage();
        msg.what = 8;
        msg.arg1 = userId;
        msg.sendToTarget();
    }

    private void onCancelLoadRemotePrimaryClip(int userId) {
        if (this.mClipRemoteLoad != null) {
            this.mClipRemoteLoad.cancelLoadRemotePrimaryClip();
        }
    }

    private void onWakeupClipboardRemote(int userId) {
        if (this.mClipRemote == null) {
            this.mClipRemote = new VivoSupClipboardRemote(this.mContext, this.mWorkHandler);
        }
        this.mClipRemote.recvClipData();
    }

    public void hideClipboard(int userId) {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "hideClipboard");
        }
    }

    public void loadBitmap(Context context, Uri uri, int userId, IVivoSupClipboardResult result) {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "loadBitmap");
        }
        Message msg = this.mWorkHandler.obtainMessage();
        msg.what = 5;
        msg.obj = new VivoSupClipboardDataWrap(context, uri, userId, result);
        msg.sendToTarget();
    }

    public void loadBitmap(Context context, List<Uri> uris, int userId, IVivoSupClipboardResult result) {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "loadBitmap");
        }
        Message msg = this.mWorkHandler.obtainMessage();
        msg.what = 5;
        msg.obj = new VivoSupClipboardDataWrap(context, uris, userId, result);
        msg.sendToTarget();
    }

    public void onLoadBitmap(final VivoSupClipboardDataWrap data) {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "onLoadBitmap data:" + data);
        }
        if (data != null) {
            VivoSupClipboardCoreThread.getInstance().submit(new Runnable() { // from class: com.vivo.clipboard.VivoSupClipboardController.3
                @Override // java.lang.Runnable
                public void run() {
                    ArrayList<Bitmap> bitmaps = new ArrayList<>();
                    String uriStr = "";
                    if (data != null && data.mUris != null && data.mUris.size() > 0) {
                        if (VivoSupClipConstans.DEBUG) {
                            VLog.d(VivoSupClipboardController.TAG, "onLoadBitmap mUserId:" + data.mUserId);
                        }
                        uriStr = data.mUris.get(0).toString();
                        for (int i = 0; i < data.mUris.size(); i++) {
                            Bitmap bitmap = VivoFileHelper.loadThumbnail(data.mContext, data.mUris.get(i), new Size(300, 600));
                            if (bitmap == null && data.mUserId > 0) {
                                Context context = data.mContext.createContextAsUser(UserHandle.of(data.mUserId), 0);
                                bitmap = VivoFileHelper.loadThumbnail(context, data.mUris.get(i), new Size(300, 600));
                            }
                            if (bitmap != null) {
                                bitmaps.add(bitmap);
                            }
                        }
                    }
                    VivoSupClipboardBitmapBinder bitmapBinder = new VivoSupClipboardBitmapBinder(bitmaps);
                    try {
                        data.mResult.sendBitmapResult(uriStr, bitmapBinder);
                    } catch (Exception e) {
                        if (VivoSupClipConstans.DEBUG) {
                            VLog.d(VivoSupClipboardController.TAG, "onLoadBitmap error:" + e.getMessage());
                        }
                    }
                }
            });
        }
    }

    public void notifyUpdate(VivoSupClipboardDataWrap data) {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "mPendingClipData : " + this.mPendingClipData.size() + " mCurSupClipData: " + this.mCurSupClipData.size());
        }
        Message msg = this.mWorkHandler.obtainMessage();
        msg.what = 4;
        msg.obj = data;
        msg.sendToTarget();
    }

    public Handler getWorkHandler() {
        return this.mWorkHandler;
    }

    private static class Holder {
        private static final VivoSupClipboardController INSTANCE = new VivoSupClipboardController();

        private Holder() {
        }
    }

    public static class VivoSupClipboardDataWrap {
        public ClipData mClipData;
        public Context mContext;
        public IVivoSupClipboardResult mResult;
        public List<Uri> mUris;
        public int mUserId;
        public VivoSupClipData mVivoSupClipData;

        public VivoSupClipboardDataWrap(ClipData clipData, int userId, IVivoSupClipboardResult result) {
            this.mClipData = clipData;
            this.mResult = result;
            this.mUserId = userId;
        }

        public VivoSupClipboardDataWrap(Context context, Uri uri, int userId, IVivoSupClipboardResult result) {
            this.mContext = context;
            this.mUris = new ArrayList();
            this.mUris.add(uri);
            this.mUserId = userId;
            this.mResult = result;
        }

        public VivoSupClipboardDataWrap(Context context, List<Uri> uris, int userId, IVivoSupClipboardResult result) {
            this.mContext = context;
            this.mUris = new ArrayList();
            this.mUris.addAll(uris);
            this.mUserId = userId;
            this.mResult = result;
        }
    }
}
