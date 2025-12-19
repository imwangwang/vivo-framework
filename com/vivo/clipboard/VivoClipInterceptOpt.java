package com.vivo.clipboard;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.util.Slog;
import com.vivo.common.utils.VLog;
import java.util.List;
import java.util.concurrent.TimeUnit;

/* loaded from: classes.dex */
public class VivoClipInterceptOpt {
    private static final long CONNECTION_COST_TIMEOUT_MILLIS = 1000;
    private static final long DISCONNECT_DELAY = 300;
    private static final String TAG = "VivoClipInterceptOpt";
    private ClipInterceptOptHandler mClipInterceptOptHandler;
    private Context mContext;
    private VivoClipInterceptConnect mVivoClipInterceptConnect;
    private IVivoClipIntercept mVivoClipInterceptService;
    private Handler mWorkerHandler;

    public VivoClipInterceptOpt(Context context, Handler worker) {
        this.mContext = context;
        this.mWorkerHandler = worker;
        if (this.mWorkerHandler != null) {
            this.mClipInterceptOptHandler = new ClipInterceptOptHandler(this.mWorkerHandler.getLooper());
        }
    }

    public void updateClipInterceptData(List<VivoClipInterceptData> data, int userId) {
        if (VivoClipboardDebugConfig.DEBUG) {
            VLog.d(TAG, "updateClipInterceptData");
        }
        VivoClipInterceptConnect interceptConnect = new VivoClipInterceptConnect(this.mContext);
        interceptConnect.connect();
        Message updateMessage = Message.obtain(this.mClipInterceptOptHandler, ClipInterceptOptHandler.MSG_UPDATE, userId, 0, new ClipInterceptConnectOpt(interceptConnect, data));
        this.mClipInterceptOptHandler.sendMessage(updateMessage);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateClipInterceptDataInternal(ClipInterceptConnectOpt clipConnect) throws InterruptedException {
        if (clipConnect != null) {
            try {
                if (VivoClipboardDebugConfig.DEBUG) {
                    VLog.d(TAG, "updateClipInterceptDataInternal await");
                }
                clipConnect.mConnect.getConnectSignal().await(1000L, TimeUnit.MILLISECONDS);
                IVivoClipIntercept vivoClipIntercept = clipConnect.mConnect.getService();
                if (VivoClipboardDebugConfig.DEBUG) {
                    VLog.d(TAG, "updateClipInterceptDataInternal vivoClipIntercept:" + vivoClipIntercept);
                }
                if (vivoClipIntercept != null) {
                    vivoClipIntercept.updataClipInterceptDatas(clipConnect.mData);
                }
            } catch (RemoteException e) {
                VLog.d(TAG, "updateClipInterceptDataInternal e:" + e.getMessage());
            } catch (InterruptedException e2) {
                VLog.d(TAG, "updateClipInterceptDataInternal e:" + e2.getMessage());
            } catch (Exception e3) {
                VLog.d(TAG, "updateClipInterceptDataInternal e:" + e3.getMessage());
            }
            disconnectClipInterceptConnect(clipConnect.mConnect);
        }
    }

    private void disconnectClipInterceptConnect(VivoClipInterceptConnect interceptConnect) {
        Message disconnectMessage = Message.obtain(this.mClipInterceptOptHandler, ClipInterceptOptHandler.MSG_DISCONNECT, 0, 0, interceptConnect);
        this.mClipInterceptOptHandler.sendMessageDelayed(disconnectMessage, DISCONNECT_DELAY);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void disconnectClipInterceptConnectInternal(VivoClipInterceptConnect interceptConnect) {
        if (VivoClipboardDebugConfig.DEBUG) {
            VLog.d(TAG, "disconnectClipInterceptConnectInternal");
        }
        if (interceptConnect != null) {
            interceptConnect.disconnect();
        }
    }

    private class ClipInterceptOptHandler extends Handler {
        public static final int MSG_CONNECT = 1102;
        public static final int MSG_DISCONNECT = 1103;
        public static final int MSG_UPDATE = 1101;

        ClipInterceptOptHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws InterruptedException {
            Object obj = msg.obj;
            switch (msg.what) {
                case MSG_UPDATE /* 1101 */:
                    if (obj instanceof ClipInterceptConnectOpt) {
                        ClipInterceptConnectOpt cnt = (ClipInterceptConnectOpt) obj;
                        VivoClipInterceptOpt.this.updateClipInterceptDataInternal(cnt);
                        break;
                    }
                    break;
                case MSG_CONNECT /* 1102 */:
                    break;
                case MSG_DISCONNECT /* 1103 */:
                    if (obj instanceof VivoClipInterceptConnect) {
                        VivoClipInterceptConnect connect = (VivoClipInterceptConnect) obj;
                        VivoClipInterceptOpt.this.disconnectClipInterceptConnectInternal(connect);
                        break;
                    }
                    break;
                default:
                    Slog.wtf(VivoClipInterceptOpt.TAG, "ClipInterceptOptHandler received unknown message " + msg.what);
                    break;
            }
        }
    }

    private class ClipInterceptConnectOpt {
        public VivoClipInterceptConnect mConnect;
        public List<VivoClipInterceptData> mData;

        public ClipInterceptConnectOpt(VivoClipInterceptConnect connect, List<VivoClipInterceptData> data) {
            this.mConnect = connect;
            this.mData = data;
        }
    }
}
