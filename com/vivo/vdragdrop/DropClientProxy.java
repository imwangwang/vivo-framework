package com.vivo.vdragdrop;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.util.SparseArray;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import com.vivo.vdragdrop.bean.DelayCommand;
import com.vivo.vdragdrop.manager.IDropAnimationCallback;
import com.vivo.vdragdrop.manager.IDropSupportCallback;
import com.vivo.vdragdrop.util.Logger;
import com.vivo.vdragdrop.util.ReflectUtils;
import java.lang.ref.WeakReference;

/* loaded from: classes.dex */
public class DropClientProxy {
    private static final int MESSAGE_UNBIND_SERVICE = 100;
    private static final String TAG = "DropClientProxy";
    private static final int UNBIND_SERVICE_TIME = 30000;
    private static DropClientProxy sInstance;
    private IDropAnimationCallback dropAnimationCallback;
    private ClipData mClipData;
    private Context mContext;
    private final Handler mDropServiceHandler;
    private volatile Messenger mService;
    private IDropSupportCallback mServiceCallback;
    private volatile Boolean isSupportTransIsland = false;
    private final Object mLock = new Object();
    private Bundle mDropMoveBundle = new Bundle();
    private final SparseArray<IDropSupportCallback> mSupportCallbacks = new SparseArray<>();
    private final SparseArray<DelayCommand> mDelayedCommands = new SparseArray<>();
    private final ServiceConnection mServiceConnection = new ServiceConnection() { // from class: com.vivo.vdragdrop.DropClientProxy.1
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName name, IBinder service) throws RemoteException {
            DropClientProxy.this.mService = new Messenger(service);
            Logger.d(DropClientProxy.TAG, "[onServiceConnected] executed");
            DropClientProxy.this.doDelayCommandsLocked();
            if (DropClientProxy.this.mServiceCallback != null) {
                DropClientProxy.this.mServiceCallback.onCallback(1);
                DropClientProxy.this.requestInitDropList(new IDropSupportCallback() { // from class: com.vivo.vdragdrop.DropClientProxy.1.1
                    public void onCallback(int resultCode) {
                        DropClientProxy.this.mServiceCallback.onCallback(resultCode);
                    }
                });
            } else {
                Logger.w(DropClientProxy.TAG, "[onServiceConnected] mServiceCallback is null");
            }
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName name) {
            Logger.e(DropClientProxy.TAG, "[onServiceDisconnected] executed");
            if (DropClientProxy.this.mServiceCallback != null) {
                DropClientProxy.this.mServiceCallback.onCallback(-1);
            }
            DropClientProxy.this.stopService();
        }
    };
    private final Messenger mMessenger = new Messenger(new Handler(Looper.getMainLooper()) { // from class: com.vivo.vdragdrop.DropClientProxy.2
        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            try {
                int what = msg.what;
                Logger.d(DropClientProxy.TAG, "[handleMessage] executed, type is " + what);
                IDropSupportCallback dropSupportCallback = null;
                switch (what) {
                    case 109:
                        Bundle animationBundle = null;
                        Logger.d(DropClientProxy.TAG, "MSG_DROP_SERVICE_REQUEST_DROP_ANIMATION_ACTION");
                        if (msg.getData() != null && (msg.getData().getParcelable(DragAndDropConstantUtils.DROP_ANIMATION_BUNDLE) instanceof Bundle) && (animationBundle = (Bundle) msg.getData().getParcelable(DragAndDropConstantUtils.DROP_ANIMATION_BUNDLE)) != null) {
                            int x = animationBundle.getInt("drop_animation_x");
                            int y = animationBundle.getInt("drop_animation_y");
                            Logger.d(DropClientProxy.TAG, "MSG_DROP_SERVICE_REQUEST_DROP_ANIMATION_ACTION set value x:" + x);
                            Logger.d(DropClientProxy.TAG, "MSG_DROP_SERVICE_REQUEST_DROP_ANIMATION_ACTION set value y:" + y);
                        }
                        if (DropClientProxy.this.dropAnimationCallback != null) {
                            Logger.d(DropClientProxy.TAG, "MSG_DROP_SERVICE_REQUEST_DROP_ANIMATION_ACTION dropAnimationCallback");
                            DropClientProxy.this.dropAnimationCallback.onCallback(animationBundle);
                            break;
                        }
                        break;
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS /* 10000 */:
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_FAIL /* 10001 */:
                        dropSupportCallback = (IDropSupportCallback) DropClientProxy.this.mSupportCallbacks.get(100);
                        break;
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_SUPPORT_SHOPPING_LINK_SUCCESS /* 10100 */:
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_SUPPORT_SHOPPING_LINK_FAIL /* 10101 */:
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_SUPPORT_SHOPPING_LINK_ERROR /* 10102 */:
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_SUPPORT_SHARE_SUCCESS /* 10200 */:
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_SUPPORT_SHARE_FAIL /* 10201 */:
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_SUPPORT_SHARE_ERROR /* 10202 */:
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_SUPPORT_SHARE_SINGLE /* 10203 */:
                        dropSupportCallback = (IDropSupportCallback) DropClientProxy.this.mSupportCallbacks.get(DragAndDropConstantUtils.MSG_DROP_SERVICE_SUPPORT_SHOPPING_OR_SHARE_ACTION);
                        break;
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_SHOPPING_LINK_SUCCESS /* 10300 */:
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_SHOPPING_LINK_FAIL /* 10301 */:
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_SHOPPING_LINK_ERROR /* 10302 */:
                        dropSupportCallback = (IDropSupportCallback) DropClientProxy.this.mSupportCallbacks.get(103);
                        break;
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_SHARE_SUCCESS /* 10400 */:
                        DropClientProxy.this.doShareIntent(msg);
                        dropSupportCallback = (IDropSupportCallback) DropClientProxy.this.mSupportCallbacks.get(104);
                        break;
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_SHARE_FAIL /* 10401 */:
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_SHARE_ERROR /* 10402 */:
                        dropSupportCallback = (IDropSupportCallback) DropClientProxy.this.mSupportCallbacks.get(104);
                        break;
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_UPDATE_CLIP_DATA_SUCCESS /* 10500 */:
                        if (msg.getData() != null) {
                            DropClientProxy.this.isSupportTransIsland = Boolean.valueOf(msg.getData().getBoolean(DragAndDropConstantUtils.DROP_TRANS_ISLAND));
                        }
                        DropClientProxy.this.startUpdateClipData(msg.getData());
                        dropSupportCallback = (IDropSupportCallback) DropClientProxy.this.mSupportCallbacks.get(105);
                        break;
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_UPDATE_CLIP_DATA_FAIL /* 10501 */:
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_UPDATE_CLIP_DATA_NOTHING /* 10502 */:
                        if (msg.getData() != null) {
                            DropClientProxy.this.isSupportTransIsland = Boolean.valueOf(msg.getData().getBoolean(DragAndDropConstantUtils.DROP_TRANS_ISLAND));
                        }
                        dropSupportCallback = (IDropSupportCallback) DropClientProxy.this.mSupportCallbacks.get(105);
                        break;
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_ON_DROP_UP_START_SUCCESS /* 10600 */:
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_ON_DROP_UP_START_FAIL /* 10601 */:
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_ON_DROP_UP_START_NOTHING /* 10602 */:
                        dropSupportCallback = (IDropSupportCallback) DropClientProxy.this.mSupportCallbacks.get(106);
                        break;
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_REQUEST_DRAG_START_SUCCESS /* 11000 */:
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_REQUEST_DRAG_START_FAIL /* 11001 */:
                    case DragAndDropConstantUtils.MSG_DROP_SERVICE_REQUEST_DRAG_START_NOTHING /* 11002 */:
                        dropSupportCallback = (IDropSupportCallback) DropClientProxy.this.mSupportCallbacks.get(110);
                        break;
                }
                if (dropSupportCallback != null) {
                    dropSupportCallback.onCallback(what);
                } else {
                    Logger.w(DropClientProxy.TAG, "dropSupportCallback is null");
                }
            } catch (Exception e) {
                Logger.e(DropClientProxy.TAG, " [handleMessage] exception is " + e);
            }
        }
    });

    private DropClientProxy() {
        HandlerThread handlerThread = new HandlerThread("drop-service");
        handlerThread.start();
        this.mDropServiceHandler = new UnbindHandler(handlerThread.getLooper(), this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doDelayCommandsLocked() {
        synchronized (this.mLock) {
            int size = this.mDelayedCommands.size();
            for (int index = 0; index < size; index++) {
                int key = this.mDelayedCommands.keyAt(index);
                DelayCommand delayCommand = this.mDelayedCommands.valueAt(index);
                if (key == 101102) {
                    isSupportShoppingOrShare(delayCommand.getClipData(), delayCommand.getBundle(), delayCommand.getDropSupportCallback());
                } else if (key == 105) {
                    requestUpdateClipData(delayCommand.getClipData(), delayCommand.getBundle(), delayCommand.getDropSupportCallback());
                } else if (key == 110) {
                    requestDragStart(delayCommand.getClipData(), delayCommand.getBundle(), delayCommand.getDropSupportCallback());
                } else if (key == 109) {
                    requestOnDropAnimationResult(delayCommand.getDropAnimationCallback());
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doShareIntent(Message msg) {
        Intent intent = null;
        Bundle bundle = null;
        if (msg.getData() != null && (msg.getData().getParcelable(DragAndDropConstantUtils.DROP_START_INTENT) instanceof Intent)) {
            intent = (Intent) msg.getData().getParcelable(DragAndDropConstantUtils.DROP_START_INTENT);
        }
        if (msg.getData() != null && (msg.getData().getParcelable(DragAndDropConstantUtils.DROP_START_BUNDLE) instanceof Bundle)) {
            bundle = (Bundle) msg.getData().getParcelable(DragAndDropConstantUtils.DROP_START_BUNDLE);
        }
        if (intent != null && bundle != null) {
            this.mContext.startActivity(intent, bundle);
        } else {
            Logger.w(TAG, "[doShareIntent] intent is null or bundle is null");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startUpdateClipData(Bundle data) {
        Logger.d(TAG, "[startUpdateClipData] begin, mClipData is " + this.mClipData + ", count is " + (this.mClipData != null ? this.mClipData.getItemCount() : 0));
        if (this.mClipData != null && this.mClipData.getItemCount() > 0) {
            Uri uri = (Uri) data.getParcelable("uri");
            ClipData.Item itemAt = this.mClipData.getItemAt(0);
            ClipDescription description = this.mClipData.getDescription();
            Logger.d(TAG, "[startUpdateClipData] uri is " + uri + ", item is " + itemAt + ",pre uri is " + itemAt.getUri() + ",description is " + description);
            if (!description.hasMimeType("text/plain")) {
                try {
                    ReflectUtils.setObjectField(itemAt, "mUri", uri);
                    return;
                } catch (Exception e) {
                    Logger.e(TAG, "[startUpdateClipData] Exception is " + e);
                    return;
                }
            }
            Logger.w(TAG, itemAt.getUri() + " is not text/plain");
        }
    }

    public static DropClientProxy getInstance() {
        if (sInstance == null) {
            synchronized (DropClientProxy.class) {
                if (sInstance == null) {
                    sInstance = new DropClientProxy();
                }
            }
        }
        return sInstance;
    }

    private static class UnbindHandler extends Handler {
        private final WeakReference<DropClientProxy> dropClientProxy;

        public UnbindHandler(Looper looper, DropClientProxy dropClientProxy) {
            super(looper);
            this.dropClientProxy = new WeakReference<>(dropClientProxy);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            DropClientProxy dropClient;
            Logger.d(DropClientProxy.TAG, "[handleMessage] begin what is " + msg.what);
            if (msg.what == 100 && (dropClient = this.dropClientProxy.get()) != null) {
                dropClient.stopService();
            }
        }
    }

    public final void startService(Context context, IDropSupportCallback supportCallback) {
        this.mContext = context.getApplicationContext();
        this.mServiceCallback = supportCallback;
        connectService();
    }

    public final void stopService() {
        disconnectService();
        release();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void requestInitDropList(IDropSupportCallback callback) throws RemoteException {
        if (this.mService != null) {
            try {
                this.mSupportCallbacks.put(100, callback);
                Message msgToServer = Message.obtain((Handler) null, 100);
                msgToServer.replyTo = this.mMessenger;
                this.mService.send(msgToServer);
                Logger.d(TAG, "[requestInitDropList] finish");
                return;
            } catch (Exception e) {
                Logger.e(TAG, "[requestInitDropList] exception is " + e);
                return;
            }
        }
        Logger.w(TAG, "[requestInitDropList] service is null");
    }

    public void isSupportShoppingOrShare(ClipData data, Bundle bundle, IDropSupportCallback callback) {
        String packageName;
        Logger.d(TAG, "[isSupportShoppingOrShare] mService is " + this.mService);
        synchronized (this.mLock) {
            if (this.mService != null) {
                if (bundle != null) {
                    try {
                        packageName = bundle.getString(DragAndDropConstantUtils.BundleKey.PACKAGE_NAME);
                    } catch (Exception e) {
                        Logger.e(TAG, "[isSupportShoppingOrShare] exception is " + e);
                    }
                } else {
                    packageName = "";
                }
                String activityName = bundle != null ? bundle.getString(DragAndDropConstantUtils.BundleKey.ACTIVITY_NAME) : "";
                this.mSupportCallbacks.put(DragAndDropConstantUtils.MSG_DROP_SERVICE_SUPPORT_SHOPPING_OR_SHARE_ACTION, callback);
                Message msgToServer = Message.obtain((Handler) null, DragAndDropConstantUtils.MSG_DROP_SERVICE_SUPPORT_SHOPPING_OR_SHARE_ACTION);
                Bundle bundleData = new Bundle();
                bundleData.putParcelable(DragAndDropConstantUtils.ITEM_ID_KEY, data);
                bundleData.putCharSequence(DragAndDropConstantUtils.WIDGET_PACKAGE_KEY, packageName);
                bundleData.putCharSequence(DragAndDropConstantUtils.WIDGET_ACTIVITY_NAME_KEY, activityName);
                msgToServer.setData(bundleData);
                msgToServer.replyTo = this.mMessenger;
                this.mService.send(msgToServer);
                Logger.d(TAG, "[isSupportShoppingOrShare] finish");
            } else {
                this.mDelayedCommands.put(DragAndDropConstantUtils.MSG_DROP_SERVICE_SUPPORT_SHOPPING_OR_SHARE_ACTION, new DelayCommand(bundle, data, callback, null));
            }
        }
    }

    public void requestOnDropAnimationResult(IDropAnimationCallback callback) {
        Logger.d(TAG, "[requestOnDropAnimationResult] mService is " + this.mService);
        synchronized (this.mLock) {
            if (this.mService != null) {
                try {
                    this.dropAnimationCallback = callback;
                    Message msgToServer = Message.obtain((Handler) null, 109);
                    Bundle bundleData = new Bundle();
                    msgToServer.setData(bundleData);
                    msgToServer.replyTo = this.mMessenger;
                    this.mService.send(msgToServer);
                    Logger.d(TAG, "[requestOnDropAnimationResult] finish");
                } catch (Exception e) {
                    Logger.e(TAG, "[requestOnDropAnimationResult] exception is " + e);
                }
            } else {
                this.mDelayedCommands.put(109, new DelayCommand(null, null, null, callback));
            }
        }
    }

    public void clearAnimationCallback() {
        this.dropAnimationCallback = null;
    }

    public void requestOnDragMove(Bundle bundle, IDropSupportCallback callback) throws RemoteException {
        float lx;
        if (this.mService != null && this.isSupportTransIsland.booleanValue()) {
            if (bundle == null) {
                lx = 0.0f;
            } else {
                try {
                    lx = bundle.getFloat(DragAndDropConstantUtils.BundleKey.LOCATION_X);
                } catch (Exception e) {
                    Logger.e(TAG, "[requestOnDragMove] exception is " + e);
                    return;
                }
            }
            float ly = bundle != null ? bundle.getFloat(DragAndDropConstantUtils.BundleKey.LOCATION_Y) : 0.0f;
            Message msgToServer = Message.obtain((Handler) null, 107);
            String triggerPackageName = bundle != null ? bundle.getString(DragAndDropConstantUtils.BundleKey.TRIGGER_PACKAGE_NAME) : "";
            this.mDropMoveBundle.clear();
            this.mDropMoveBundle.putFloat(DragAndDropConstantUtils.WIDGET_LOCATION_X, lx);
            this.mDropMoveBundle.putFloat(DragAndDropConstantUtils.WIDGET_LOCATION_Y, ly);
            this.mDropMoveBundle.putCharSequence(DragAndDropConstantUtils.WIDGET_TRIGGER_PACKAGE_KEY, triggerPackageName);
            msgToServer.setData(this.mDropMoveBundle);
            msgToServer.replyTo = this.mMessenger;
            this.mService.send(msgToServer);
        }
    }

    public void requestOnDragEnd(Bundle bundle, IDropSupportCallback callback) {
        Logger.d(TAG, "[requestOnDragEnd] mService is " + this.mService + "isSupportTransIsland:" + this.isSupportTransIsland);
        try {
            try {
                synchronized (this.mLock) {
                    Message msgToServer = Message.obtain((Handler) null, 108);
                    Bundle bundleData = new Bundle();
                    msgToServer.setData(bundleData);
                    msgToServer.replyTo = this.mMessenger;
                    this.mService.send(msgToServer);
                }
            } catch (Exception e) {
                Logger.e(TAG, "[requestOnDragEnd] exception is " + e);
            }
        } finally {
            clearDelayCommandLocked();
            handleServiceSendMsg();
        }
    }

    public void requestShare(ClipData data, Bundle bundle, IDropSupportCallback callback) throws RemoteException {
        String packageName;
        Logger.d(TAG, "[requestShare] mService is " + this.mService);
        if (this.mService != null) {
            if (bundle == null) {
                packageName = "";
            } else {
                try {
                    packageName = bundle.getString(DragAndDropConstantUtils.BundleKey.PACKAGE_NAME);
                } catch (Exception e) {
                    Logger.e(TAG, "[requestShare] exception is " + e);
                    return;
                }
            }
            String activityName = bundle != null ? bundle.getString(DragAndDropConstantUtils.BundleKey.ACTIVITY_NAME) : "";
            int userId = bundle != null ? bundle.getInt(DragAndDropConstantUtils.BundleKey.USER_ID) : -1;
            int taskId = bundle != null ? bundle.getInt("taskId", -1) : -1;
            this.mSupportCallbacks.put(104, callback);
            Message msgToServer = Message.obtain((Handler) null, 104);
            Bundle bundleData = new Bundle();
            bundleData.putParcelable(DragAndDropConstantUtils.ITEM_ID_KEY, data);
            bundleData.putCharSequence(DragAndDropConstantUtils.WIDGET_PACKAGE_KEY, packageName);
            bundleData.putCharSequence(DragAndDropConstantUtils.WIDGET_ACTIVITY_NAME_KEY, activityName);
            bundleData.putInt(DragAndDropConstantUtils.WIDGET_USER_ID, userId);
            bundleData.putInt(DragAndDropConstantUtils.WIDGET_TASK_ID, taskId);
            msgToServer.setData(bundleData);
            msgToServer.replyTo = this.mMessenger;
            this.mService.send(msgToServer);
            Logger.d(TAG, "[requestShare] finish");
            return;
        }
        Logger.w(TAG, "[requestShare] service is null");
    }

    public void requestShopping(ClipData data, Bundle bundle, IDropSupportCallback callback) throws RemoteException {
        String packageName;
        Logger.d(TAG, "[requestShopping] mService is " + this.mService);
        if (this.mService != null) {
            if (bundle == null) {
                packageName = "";
            } else {
                try {
                    packageName = bundle.getString(DragAndDropConstantUtils.BundleKey.PACKAGE_NAME);
                } catch (Exception e) {
                    Logger.e(TAG, "[requestShopping] exception is " + e);
                    return;
                }
            }
            String activityName = bundle != null ? bundle.getString(DragAndDropConstantUtils.BundleKey.ACTIVITY_NAME) : "";
            if (bundle != null) {
                bundle.getInt("taskId", -1);
            }
            this.mSupportCallbacks.put(104, callback);
            Message msgToServer = Message.obtain((Handler) null, 103);
            Bundle bundleData = new Bundle();
            int userId = bundle != null ? bundle.getInt(DragAndDropConstantUtils.BundleKey.USER_ID) : -1;
            bundleData.putParcelable(DragAndDropConstantUtils.ITEM_ID_KEY, data);
            bundleData.putCharSequence(DragAndDropConstantUtils.WIDGET_PACKAGE_KEY, packageName);
            bundleData.putCharSequence(DragAndDropConstantUtils.WIDGET_ACTIVITY_NAME_KEY, activityName);
            bundleData.putInt(DragAndDropConstantUtils.WIDGET_USER_ID, userId);
            msgToServer.setData(bundleData);
            msgToServer.replyTo = this.mMessenger;
            this.mService.send(msgToServer);
            Logger.d(TAG, "[requestShopping] finish");
            return;
        }
        Logger.w(TAG, "[requestShopping] service is null");
    }

    public void requestUpdateClipData(ClipData data, Bundle bundle, IDropSupportCallback callback) {
        Logger.d(TAG, "[requestUpdateClipData] mService is " + this.mService + ",data is " + data);
        synchronized (this.mLock) {
            if (this.mService != null) {
                try {
                    this.mClipData = data;
                    String packageName = bundle != null ? bundle.getString(DragAndDropConstantUtils.BundleKey.PACKAGE_NAME) : "";
                    String activityName = bundle != null ? bundle.getString(DragAndDropConstantUtils.BundleKey.ACTIVITY_NAME) : "";
                    String triggerPackageName = bundle != null ? bundle.getString(DragAndDropConstantUtils.BundleKey.TRIGGER_PACKAGE_NAME) : "";
                    boolean speccase = bundle != null && bundle.getBoolean(DragAndDropConstantUtils.BundleKey.ISLAND_SPEC_CASE);
                    float lx = bundle != null ? bundle.getFloat(DragAndDropConstantUtils.BundleKey.LOCATION_X) : 0.0f;
                    float ly = bundle != null ? bundle.getFloat(DragAndDropConstantUtils.BundleKey.LOCATION_Y) : 0.0f;
                    this.mSupportCallbacks.put(105, callback);
                    Message msgToServer = Message.obtain((Handler) null, 105);
                    Bundle bundleData = new Bundle();
                    int userId = bundle != null ? bundle.getInt(DragAndDropConstantUtils.BundleKey.USER_ID) : -1;
                    bundleData.putInt(DragAndDropConstantUtils.WIDGET_USER_ID, userId);
                    bundleData.putParcelable(DragAndDropConstantUtils.ITEM_ID_KEY, data);
                    bundleData.putCharSequence(DragAndDropConstantUtils.WIDGET_PACKAGE_KEY, packageName);
                    bundleData.putCharSequence(DragAndDropConstantUtils.WIDGET_ACTIVITY_NAME_KEY, activityName);
                    bundleData.putBoolean(DragAndDropConstantUtils.BundleKey.ISLAND_SPEC_CASE, speccase);
                    bundleData.putFloat(DragAndDropConstantUtils.WIDGET_LOCATION_X, lx);
                    bundleData.putFloat(DragAndDropConstantUtils.WIDGET_LOCATION_Y, ly);
                    bundleData.putCharSequence(DragAndDropConstantUtils.WIDGET_TRIGGER_PACKAGE_KEY, triggerPackageName);
                    msgToServer.setData(bundleData);
                    msgToServer.replyTo = this.mMessenger;
                    this.mService.send(msgToServer);
                    Logger.d(TAG, "[requestUpdateClipData] finish");
                } catch (Exception e) {
                    Logger.e(TAG, "[requestUpdateClipData] exception is " + e);
                }
            } else {
                this.mDelayedCommands.put(105, new DelayCommand(bundle, data, callback, null));
            }
        }
    }

    public void requestDropUpStart(ClipData data, Bundle bundle, IDropSupportCallback callback) {
        String packageName;
        Logger.d(TAG, "[requestDropUpStart] mService is " + this.mService + ",data is " + data);
        if (bundle == null) {
            packageName = "";
        } else {
            try {
                try {
                    packageName = bundle.getString(DragAndDropConstantUtils.BundleKey.PACKAGE_NAME);
                } catch (Exception e) {
                    Logger.e(TAG, "[requestDropUpStart] exception is " + e);
                }
            } catch (Throwable th) {
                clearDelayCommandLocked();
                handleServiceSendMsg();
                throw th;
            }
        }
        String activityName = bundle != null ? bundle.getString(DragAndDropConstantUtils.BundleKey.ACTIVITY_NAME) : "";
        String triggerPackageName = bundle != null ? bundle.getString(DragAndDropConstantUtils.BundleKey.TRIGGER_PACKAGE_NAME) : "";
        this.mSupportCallbacks.put(106, callback);
        Message msgToServer = Message.obtain((Handler) null, 106);
        Bundle bundleData = new Bundle();
        bundleData.putParcelable(DragAndDropConstantUtils.ITEM_ID_KEY, data);
        bundleData.putCharSequence(DragAndDropConstantUtils.WIDGET_PACKAGE_KEY, packageName);
        bundleData.putCharSequence(DragAndDropConstantUtils.WIDGET_ACTIVITY_NAME_KEY, activityName);
        bundleData.putCharSequence(DragAndDropConstantUtils.WIDGET_TRIGGER_PACKAGE_KEY, triggerPackageName);
        msgToServer.setData(bundleData);
        msgToServer.replyTo = this.mMessenger;
        this.mService.send(msgToServer);
        Logger.d(TAG, "[requestDropUpStart] finish");
        clearDelayCommandLocked();
        handleServiceSendMsg();
    }

    public void requestDragStart(ClipData data, Bundle bundle, IDropSupportCallback callback) {
        Logger.d(TAG, "[requestDragStart] mService is " + this.mService + ",data is " + data);
        synchronized (this.mLock) {
            if (this.mService != null) {
                try {
                    this.mClipData = data;
                    String packageName = bundle != null ? bundle.getString(DragAndDropConstantUtils.BundleKey.PACKAGE_NAME) : "";
                    String activityName = bundle != null ? bundle.getString(DragAndDropConstantUtils.BundleKey.ACTIVITY_NAME) : "";
                    boolean speccase = bundle != null && bundle.getBoolean(DragAndDropConstantUtils.BundleKey.ISLAND_SPEC_CASE);
                    String triggerPackageName = bundle != null ? bundle.getString(DragAndDropConstantUtils.BundleKey.TRIGGER_PACKAGE_NAME) : "";
                    float lx = bundle != null ? bundle.getFloat(DragAndDropConstantUtils.BundleKey.LOCATION_X) : 0.0f;
                    float ly = bundle != null ? bundle.getFloat(DragAndDropConstantUtils.BundleKey.LOCATION_Y) : 0.0f;
                    this.mSupportCallbacks.put(110, callback);
                    Message msgToServer = Message.obtain((Handler) null, 110);
                    Bundle bundleData = new Bundle();
                    int userId = bundle != null ? bundle.getInt(DragAndDropConstantUtils.BundleKey.USER_ID) : -1;
                    bundleData.putInt(DragAndDropConstantUtils.WIDGET_USER_ID, userId);
                    bundleData.putParcelable(DragAndDropConstantUtils.ITEM_ID_KEY, data);
                    bundleData.putCharSequence(DragAndDropConstantUtils.WIDGET_PACKAGE_KEY, packageName);
                    bundleData.putCharSequence(DragAndDropConstantUtils.WIDGET_ACTIVITY_NAME_KEY, activityName);
                    bundleData.putBoolean(DragAndDropConstantUtils.BundleKey.ISLAND_SPEC_CASE, speccase);
                    bundleData.putFloat(DragAndDropConstantUtils.WIDGET_LOCATION_X, lx);
                    bundleData.putFloat(DragAndDropConstantUtils.WIDGET_LOCATION_Y, ly);
                    bundleData.putCharSequence(DragAndDropConstantUtils.WIDGET_TRIGGER_PACKAGE_KEY, triggerPackageName);
                    msgToServer.setData(bundleData);
                    msgToServer.replyTo = this.mMessenger;
                    this.mService.send(msgToServer);
                    Logger.d(TAG, "[requestDragStart] finish");
                } catch (Exception e) {
                    Logger.e(TAG, "[requestDragStart] exception is " + e);
                }
            } else {
                this.mDelayedCommands.put(110, new DelayCommand(bundle, data, callback, null));
            }
        }
    }

    private void clearDelayCommandLocked() {
        synchronized (this.mLock) {
            this.mDelayedCommands.clear();
        }
    }

    private void handleServiceSendMsg() {
        Logger.d(TAG, "[handleServiceSendMsg] executed");
        if (this.mDropServiceHandler != null && !this.mDropServiceHandler.hasMessages(100)) {
            this.mDropServiceHandler.sendEmptyMessageDelayed(100, 30000L);
        } else {
            Logger.w(TAG, "[handleServiceSendMsg] drop service abort, handler is " + this.mDropServiceHandler);
        }
    }

    private void handleServiceRemoveMsg() {
        Logger.d(TAG, "[handleServiceRemoveMsg] executed");
        if (this.mDropServiceHandler != null) {
            this.mDropServiceHandler.removeMessages(100);
        } else {
            Logger.w(TAG, "[handleServiceRemoveMsg] drop service handler is null");
        }
    }

    private void connectService() {
        try {
            try {
                Logger.d(TAG, "[connectService] executed");
            } catch (Exception e) {
                Logger.e(TAG, "[connectService] exception is " + e);
            }
            if (this.mService != null) {
                Logger.w(TAG, "[connectService] mService is already exist");
                return;
            }
            Intent mIntent = new Intent();
            mIntent.setAction(DragAndDropConstantUtils.DragAPP.ACTION_DROP_SERVICE);
            mIntent.setPackage(DragAndDropConstantUtils.DragAPP.PACKAGE_DRAG_DROP_APP);
            boolean bindService = this.mContext.bindService(mIntent, this.mServiceConnection, 1);
            Logger.d(TAG, "[connectService] finish " + bindService);
        } finally {
            handleServiceRemoveMsg();
        }
    }

    private void disconnectService() {
        try {
            Logger.d(TAG, "[disconnectService] executed, service is " + this.mService + ", context is " + this.mContext);
            if (this.mService != null && this.mContext != null) {
                this.mContext.unbindService(this.mServiceConnection);
            }
        } catch (Exception e) {
            Logger.e(TAG, "[disconnectService] exception is " + e);
        }
    }

    private void release() {
        this.mContext = null;
        this.mService = null;
        this.mServiceCallback = null;
        clearDelayCommandLocked();
        this.mSupportCallbacks.clear();
    }
}
