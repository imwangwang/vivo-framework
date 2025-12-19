package com.vivo.clipboard;

import android.content.ClipData;
import android.content.Context;
import android.net.Uri;
import android.os.Binder;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.util.Slog;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/* loaded from: classes.dex */
public class VivoSupClipboardManager {
    private static final long CONNECTION_COST_TIMEOUT_MILLIS = 1000;
    private static final long DISCONNECT_DELAY = 300;
    private static final String TAG = "VivoSupClipboardManager";
    public static VivoSupClipboardManager mInstance = null;
    private Context mContext;
    private VivoSupClipboardConnect mServiceConnect;
    private SupClipboardHandler mSupClipboardHandler;
    private Handler mWorkerHandler;
    private final Object mLock = new Object();
    private long mLastUploadTime = System.currentTimeMillis();

    private VivoSupClipboardManager(Context context, Handler workHandler) {
        this.mContext = context;
        this.mWorkerHandler = workHandler;
        this.mSupClipboardHandler = new SupClipboardHandler(this.mWorkerHandler.getLooper());
    }

    public static VivoSupClipboardManager getInstance(Context context, Handler workHandler) {
        if (mInstance == null) {
            synchronized (VivoSupClipboardManager.class) {
                if (mInstance == null) {
                    mInstance = new VivoSupClipboardManager(context, workHandler);
                }
            }
        }
        return mInstance;
    }

    public void setPrimaryClip(ClipData clipData, int userId, VivoSupClipboardCallback callback) {
        long ident = Binder.clearCallingIdentity();
        try {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(TAG, "sup clipboard set clip clipData:" + clipData.toString());
            }
            VivoSupClipboardConnect cnt = new VivoSupClipboardConnect(this.mContext);
            cnt.setVivoSupClipCallback(callback);
            cnt.connect();
            Message message = Message.obtain(this.mSupClipboardHandler, 1001, userId, 0, new SupClipboardConnectOpt(cnt, clipData));
            this.mSupClipboardHandler.sendMessage(message);
        } catch (Exception e) {
        } catch (Throwable th) {
            Binder.restoreCallingIdentity(ident);
            throw th;
        }
        Binder.restoreCallingIdentity(ident);
    }

    public void showClipboard(int userId) {
        long ident = Binder.clearCallingIdentity();
        try {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(TAG, "sup clipboard show clipboard");
            }
            VivoSupClipboardConnect cnt = new VivoSupClipboardConnect(this.mContext);
            cnt.connect();
            Message message = Message.obtain(this.mSupClipboardHandler, 1002, userId, 0, new SupClipboardConnectOpt(cnt, null));
            this.mSupClipboardHandler.sendMessage(message);
        } catch (Exception e) {
        } catch (Throwable th) {
            Binder.restoreCallingIdentity(ident);
            throw th;
        }
        Binder.restoreCallingIdentity(ident);
    }

    public void hideClipboard(int userId) {
        long ident = Binder.clearCallingIdentity();
        try {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(TAG, "sup clipboard hide clipboard");
            }
            VivoSupClipboardConnect cnt = new VivoSupClipboardConnect(this.mContext);
            cnt.connect();
            Message message = Message.obtain(this.mSupClipboardHandler, 1003, userId, 0, new SupClipboardConnectOpt(cnt, null));
            this.mSupClipboardHandler.sendMessage(message);
        } catch (Exception e) {
        } catch (Throwable th) {
            Binder.restoreCallingIdentity(ident);
            throw th;
        }
        Binder.restoreCallingIdentity(ident);
    }

    public void getBitmapFromUri(Uri uri, int userId, VivoSupClipboardConnect cnt, VivoSupClipboardCallback callback) {
        long ident = Binder.clearCallingIdentity();
        if (cnt == null) {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(TAG, "sup clipboard get bitmap cnt is null");
                return;
            }
            return;
        }
        try {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(TAG, "sup clipboard get bitmap Uri:" + uri + " userId:" + userId);
            }
        } catch (Exception e) {
        } catch (Throwable th) {
            Binder.restoreCallingIdentity(ident);
            throw th;
        }
        if (!cnt.addVivoSupClipCallback(uri.toString(), callback)) {
            Message message = Message.obtain(this.mSupClipboardHandler, 1005, userId, 0, new SupClipboardConnectOpt(cnt, uri, userId));
            this.mSupClipboardHandler.sendMessage(message);
            Binder.restoreCallingIdentity(ident);
            return;
        }
        Binder.restoreCallingIdentity(ident);
    }

    public void getBitmapFromUri(List<Uri> uris, int userId, VivoSupClipboardConnect cnt, VivoSupClipboardCallback callback) {
        long ident = Binder.clearCallingIdentity();
        if (cnt == null) {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(TAG, "sup clipboard get bitmap cnt is null");
                return;
            }
            return;
        }
        try {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(TAG, "sup clipboard get bitmap Uri:" + uris + " userId:" + userId);
            }
        } catch (Exception e) {
        } catch (Throwable th) {
            Binder.restoreCallingIdentity(ident);
            throw th;
        }
        if (!cnt.addVivoSupClipCallback(uris.get(0).toString(), callback)) {
            Message message = Message.obtain(this.mSupClipboardHandler, 1005, userId, 0, new SupClipboardConnectOpt(cnt, uris, userId));
            this.mSupClipboardHandler.sendMessage(message);
            Binder.restoreCallingIdentity(ident);
            return;
        }
        Binder.restoreCallingIdentity(ident);
    }

    public void wakeupClipboardRemote(int userId) {
        long ident = Binder.clearCallingIdentity();
        try {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(TAG, "wakeup clipboard remote");
            }
            VivoSupClipboardConnect cnt = new VivoSupClipboardConnect(this.mContext);
            cnt.connect();
            Message message = Message.obtain(this.mSupClipboardHandler, 1006, userId, 0, new SupClipboardConnectOpt(cnt, null));
            this.mSupClipboardHandler.sendMessage(message);
        } catch (Exception e) {
        } catch (Throwable th) {
            Binder.restoreCallingIdentity(ident);
            throw th;
        }
        Binder.restoreCallingIdentity(ident);
    }

    public void loadRemoteClipData(ClipData clipData, int userId, VivoSupClipboardCallback callback) {
        long ident = Binder.clearCallingIdentity();
        try {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(TAG, "load remote clipdata callback:" + callback);
            }
            VivoSupClipboardConnect cnt = new VivoSupClipboardConnect(this.mContext);
            this.mServiceConnect = cnt;
            cnt.setVivoSupClipCallback(callback);
            cnt.connect();
            Message message = Message.obtain(this.mSupClipboardHandler, 1007, userId, 0, new SupClipboardConnectOpt(cnt, clipData));
            this.mSupClipboardHandler.sendMessage(message);
        } catch (Exception e) {
        } catch (Throwable th) {
            Binder.restoreCallingIdentity(ident);
            throw th;
        }
        Binder.restoreCallingIdentity(ident);
    }

    public void cancelLoadRemotePrimaryClip(int userId) {
        long ident = Binder.clearCallingIdentity();
        try {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(TAG, "cancel load remote clipdata mServiceConnect: " + (this.mServiceConnect != null ? Boolean.valueOf(this.mServiceConnect.isConnected()) : " null "));
            }
            if (this.mServiceConnect != null && this.mServiceConnect.isConnected()) {
                Message message = Message.obtain(this.mSupClipboardHandler, 1008, userId, 0, new SupClipboardConnectOpt(this.mServiceConnect, null));
                this.mSupClipboardHandler.sendMessage(message);
            }
        } catch (Exception e) {
        } catch (Throwable th) {
            Binder.restoreCallingIdentity(ident);
            throw th;
        }
        Binder.restoreCallingIdentity(ident);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getBitmapFromUriInternal(SupClipboardConnectOpt opt, int userId) throws InterruptedException {
        VivoSupClipboardConnect cnt = opt.mConnect;
        if (VivoClipboardDebugConfig.DEBUG) {
            VLog.d(TAG, "sup clipboard get bitmap Internal cnt: " + cnt);
        }
        if (cnt != null) {
            try {
                cnt.getConnectSignal().await(1000L, TimeUnit.MILLISECONDS);
                IVivoSupClipboard clipboard = cnt.getSupClipboardService();
                if (VivoClipboardDebugConfig.DEBUG) {
                    VLog.d(TAG, "sup clipboard get bitmap Internal connect: " + clipboard);
                }
                if (clipboard != null) {
                    clipboard.getBitmapFromUris(opt.mUris, opt.mUserId, cnt.mVivoSupClipboardResult);
                }
            } catch (RemoteException e) {
                VLog.d(TAG, "getBitmapFromUri e:" + e.getMessage());
            } catch (InterruptedException e2) {
                VLog.d(TAG, "getBitmapFromUri e:" + e2.getMessage());
            } catch (Exception e3) {
                VLog.d(TAG, "getBitmapFromUri e:" + e3.getMessage());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setPrimaryClipInternal(SupClipboardConnectOpt opt, int userId) throws InterruptedException {
        VivoSupClipboardConnect cnt = opt.mConnect;
        if (cnt != null) {
            try {
                cnt.getConnectSignal().await(1000L, TimeUnit.MILLISECONDS);
                IVivoSupClipboard clipboard = cnt.getSupClipboardService();
                if (VivoClipboardDebugConfig.DEBUG) {
                    VLog.d(TAG, "sup clipboard set clip Internal connect: " + clipboard);
                }
                if (clipboard != null) {
                    clipboard.setPrimaryClip(opt.mData, userId, cnt.mVivoSupClipboardResult);
                }
            } catch (RemoteException e) {
                VLog.d(TAG, "setPrimaryClipInternal e:" + e.getMessage());
            } catch (InterruptedException e2) {
                VLog.d(TAG, "setPrimaryClipInternal e:" + e2.getMessage());
            } catch (Exception e3) {
                VLog.d(TAG, "setPrimaryClipInternal e:" + e3.getMessage());
            }
            disconnect(opt, userId);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showClipboardInternal(SupClipboardConnectOpt opt, int userId) throws InterruptedException {
        VivoSupClipboardConnect cnt = opt.mConnect;
        if (cnt != null) {
            try {
                cnt.getConnectSignal().await(1000L, TimeUnit.MILLISECONDS);
                IVivoSupClipboard clipboard = cnt.getSupClipboardService();
                if (VivoClipboardDebugConfig.DEBUG) {
                    VLog.d(TAG, "sup clipboard show clip Internal connect: " + clipboard);
                }
                if (clipboard != null) {
                    clipboard.showClipboard(userId);
                }
            } catch (RemoteException e) {
                VLog.d(TAG, "showClipboardInternal e:" + e.getMessage());
            } catch (InterruptedException e2) {
                VLog.d(TAG, "showClipboardInternal e:" + e2.getMessage());
            } catch (Exception e3) {
                VLog.d(TAG, "showClipboardInternal e:" + e3.getMessage());
            }
            disconnect(opt, userId);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideClipboardInternal(SupClipboardConnectOpt opt, int userId) throws InterruptedException {
        VivoSupClipboardConnect cnt = opt.mConnect;
        if (cnt != null) {
            try {
                cnt.getConnectSignal().await(1000L, TimeUnit.MILLISECONDS);
                IVivoSupClipboard clipboard = cnt.getSupClipboardService();
                if (VivoClipboardDebugConfig.DEBUG) {
                    VLog.d(TAG, "sup clipboard hide clip Internal connect: " + clipboard);
                }
                if (clipboard != null) {
                    clipboard.hideClipboard(userId);
                }
            } catch (RemoteException e) {
                VLog.d(TAG, "hideClipboardInternal e:" + e.getMessage());
            } catch (InterruptedException e2) {
                VLog.d(TAG, "hideClipboardInternal e:" + e2.getMessage());
            } catch (Exception e3) {
                VLog.d(TAG, "hideClipboardInternal e:" + e3.getMessage());
            }
            disconnect(opt, userId);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void wakeupClipboardRemoteInternal(SupClipboardConnectOpt opt, int userId) throws InterruptedException {
        VivoSupClipboardConnect cnt = opt.mConnect;
        if (cnt != null) {
            try {
                cnt.getConnectSignal().await(1000L, TimeUnit.MILLISECONDS);
                IVivoSupClipboard clipboard = cnt.getSupClipboardService();
                if (VivoClipboardDebugConfig.DEBUG) {
                    VLog.d(TAG, "wakeup clipboard remote Internal connect: " + clipboard);
                }
                if (clipboard != null) {
                    clipboard.wakeupClipboardRemote(userId);
                }
            } catch (RemoteException e) {
                VLog.d(TAG, "wakeupClipboardRemote e:" + e.getMessage());
            } catch (InterruptedException e2) {
                VLog.d(TAG, "wakeupClipboardRemote e:" + e2.getMessage());
            } catch (Exception e3) {
                VLog.d(TAG, "wakeupClipboardRemote e:" + e3.getMessage());
            }
            disconnect(opt, userId);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadRemoteClipDataInternal(SupClipboardConnectOpt opt, int userId) throws InterruptedException {
        VivoSupClipboardConnect cnt = opt.mConnect;
        if (cnt != null) {
            try {
                cnt.getConnectSignal().await(1000L, TimeUnit.MILLISECONDS);
                IVivoSupClipboard clipboard = cnt.getSupClipboardService();
                if (VivoClipboardDebugConfig.DEBUG) {
                    VLog.d(TAG, "load remote clipdata connect: " + clipboard);
                }
                if (clipboard != null) {
                    clipboard.loadRemoteClipData(opt.mData, userId, cnt.mVivoSupClipboardResult);
                }
            } catch (RemoteException e) {
                VLog.d(TAG, "loadRemoteClipData e:" + e.getMessage());
            } catch (InterruptedException e2) {
                VLog.d(TAG, "loadRemoteClipData e:" + e2.getMessage());
            } catch (Exception e3) {
                VLog.d(TAG, "loadRemoteClipData e:" + e3.getMessage());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cancelLoadRemotePrimaryClipInternal(SupClipboardConnectOpt opt, int userId) {
        VivoSupClipboardConnect cnt = opt.mConnect;
        if (cnt != null) {
            IVivoSupClipboard clipboard = null;
            if (cnt != null) {
                try {
                    if (cnt.isConnected()) {
                        clipboard = cnt.getSupClipboardService();
                    }
                } catch (RemoteException e) {
                    VLog.d(TAG, "cancelLoadRemotePrimaryClip e:" + e.getMessage());
                    return;
                } catch (Exception e2) {
                    VLog.d(TAG, "cancelLoadRemotePrimaryClip e:" + e2.getMessage());
                    return;
                }
            }
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(TAG, "load remote clipdata connect: " + clipboard);
            }
            if (clipboard != null) {
                clipboard.cancelLoadRemotePrimaryClip(userId);
            }
        }
    }

    private void disconnect(SupClipboardConnectOpt opt, int userId) {
        Message message = Message.obtain(this.mSupClipboardHandler, 1004, userId, 0, opt);
        this.mSupClipboardHandler.sendMessageDelayed(message, DISCONNECT_DELAY);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void disconnectInternal(SupClipboardConnectOpt opt, int userId) {
        if (opt.mConnect != null) {
            opt.mConnect.disconnect();
            opt.mConnect = null;
        }
    }

    private class SupClipboardHandler extends Handler {
        public static final int MSG_CANCEL_LOAD_REMOTE_CLIPDATA = 1008;
        public static final int MSG_DISCONNECT = 1004;
        public static final int MSG_GET_BITMAP = 1005;
        public static final int MSG_HIDE_CLIP = 1003;
        public static final int MSG_LOAD_REMOTE_CLIPDATA = 1007;
        public static final int MSG_SET_CLIP = 1001;
        public static final int MSG_SHOW_CLIP = 1002;
        public static final int MSG_WAKEUP_REMOTE = 1006;

        SupClipboardHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws InterruptedException {
            if (VivoClipboardDebugConfig.DEBUG) {
                VLog.d(VivoSupClipboardManager.TAG, "handle Message: " + msg.what);
            }
            int userId = msg.arg1;
            SupClipboardConnectOpt opt = (SupClipboardConnectOpt) msg.obj;
            switch (msg.what) {
                case 1001:
                    VivoSupClipboardManager.this.setPrimaryClipInternal(opt, userId);
                    break;
                case 1002:
                    VivoSupClipboardManager.this.showClipboardInternal(opt, userId);
                    break;
                case 1003:
                    VivoSupClipboardManager.this.hideClipboardInternal(opt, userId);
                    break;
                case 1004:
                    VivoSupClipboardManager.this.disconnectInternal(opt, userId);
                    break;
                case 1005:
                    VivoSupClipboardManager.this.getBitmapFromUriInternal(opt, userId);
                    break;
                case 1006:
                    VivoSupClipboardManager.this.wakeupClipboardRemoteInternal(opt, userId);
                    break;
                case 1007:
                    VivoSupClipboardManager.this.loadRemoteClipDataInternal(opt, userId);
                    break;
                case 1008:
                    VivoSupClipboardManager.this.cancelLoadRemotePrimaryClipInternal(opt, userId);
                    break;
                default:
                    Slog.wtf(VivoSupClipboardManager.TAG, "SupClipboardHandler received unknown message " + msg.what);
                    break;
            }
        }
    }

    private class SupClipboardConnectOpt {
        public VivoSupClipboardConnect mConnect;
        public ClipData mData;
        public List<Uri> mUris;
        public int mUserId;

        public SupClipboardConnectOpt(VivoSupClipboardConnect connect, ClipData data) {
            this.mConnect = connect;
            this.mData = data;
        }

        public SupClipboardConnectOpt(VivoSupClipboardConnect connect, Uri uri, int userId) {
            this.mConnect = connect;
            this.mUris = new ArrayList();
            this.mUris.add(uri);
            this.mUserId = userId;
        }

        public SupClipboardConnectOpt(VivoSupClipboardConnect connect, List<Uri> uris, int userId) {
            this.mConnect = connect;
            this.mUris = new ArrayList();
            this.mUris.addAll(uris);
            this.mUserId = userId;
        }
    }
}
