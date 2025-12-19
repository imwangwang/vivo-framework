package com.vivo.vdragdrop;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.PointF;
import android.graphics.Rect;
import android.hardware.devicestate.DeviceStateManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.Parcelable;
import android.os.RemoteException;
import android.os.SystemClock;
import android.text.TextUtils;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import com.vivo.vdragdrop.bean.ViewBean;
import com.vivo.vdragdrop.util.DeviceUtils;
import com.vivo.vdragdrop.util.Logger;
import com.vivo.vdragdrop.util.ReflectUtils;
import com.vivo.vdragdrop.util.ViewUtils;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/* loaded from: classes.dex */
public class DragClientProxy {
    private static final String TAG = "DragClientProxy";
    private static DragClientProxy sInstance;
    private Context mContext;
    private Object mDeviceCallbackProxy;
    private Messenger mDragClientService;
    private DragListener mDragListener;
    private DeviceStateManager.FoldStateListener mFoldStateListener;
    private boolean mIsOutScreenXFlip;
    private final IBinder.DeathRecipient mDeathRecipient = new IBinder.DeathRecipient() { // from class: com.vivo.vdragdrop.DragClientProxy.1
        @Override // android.os.IBinder.DeathRecipient
        public void binderDied() {
            synchronized (DragClientProxy.this.mLock) {
                Logger.d(DragClientProxy.TAG, "binderDied");
                if (DragClientProxy.this.mDragClientService != null) {
                    DragClientProxy.this.mDragClientService.getBinder().unlinkToDeath(DragClientProxy.this.mDeathRecipient, 0);
                    DragClientProxy.this.unbindService();
                    DragClientProxy.this.mDragClientService = null;
                    if (DragClientProxy.this.mDragListener != null) {
                        DragClientProxy.this.mDragListener.onServiceDisconnected();
                        DragClientProxy.this.mDragListener = null;
                    } else {
                        Logger.w(DragClientProxy.TAG, "[binderDied] mListener is null");
                    }
                } else {
                    Logger.w(DragClientProxy.TAG, "[binderDied] drag service is null");
                }
            }
        }
    };
    private final InvocationHandler mCallbackHandler = new InvocationHandler() { // from class: com.vivo.vdragdrop.DragClientProxy$$ExternalSyntheticLambda0
        @Override // java.lang.reflect.InvocationHandler
        public final Object invoke(Object obj, Method method, Object[] objArr) {
            return this.f$0.m1823lambda$new$0$comvivovdragdropDragClientProxy(obj, method, objArr);
        }
    };
    private final AtomicBoolean mRemoteDisconnect = new AtomicBoolean(true);
    private final Object mLock = new Object();
    private final ServiceConnection mConnection = new ServiceConnection() { // from class: com.vivo.vdragdrop.DragClientProxy.2
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName name, IBinder service) {
            synchronized (DragClientProxy.this.mLock) {
                try {
                } catch (Exception e) {
                    Logger.e(DragClientProxy.TAG, "[onServiceConnected] exception is " + e.getMessage());
                }
                if (DragClientProxy.this.mDragListener != null) {
                    Logger.d(DragClientProxy.TAG, "onServiceConnected");
                    DragClientProxy.this.getMRemoteDisconnect().getAndSet(false);
                    service.linkToDeath(DragClientProxy.this.mDeathRecipient, 0);
                    DragClientProxy.this.mDragClientService = new Messenger(service);
                    DragClientProxy.this.mDragListener.onServiceConnected();
                }
            }
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName name) {
            DragClientProxy.this.getMRemoteDisconnect().getAndSet(true);
            DragClientProxy.this.preformDisconnectedLocked();
        }
    };
    private final Messenger mMessenger = new Messenger(new Handler(Looper.getMainLooper()) { // from class: com.vivo.vdragdrop.DragClientProxy.3
        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            try {
                int what = msg.what;
                Logger.d(DragClientProxy.TAG, "[handleMessage] what is " + what);
                Bundle data = msg.getData();
                switch (what) {
                    case 9:
                        DragClientProxy.this.unbindService();
                        return;
                    default:
                        synchronized (DragClientProxy.this.mLock) {
                            if (DragClientProxy.this.mDragListener != null) {
                                DragClientProxy.this.mDragListener.onResult(what, data);
                            } else {
                                Logger.d(DragClientProxy.TAG, "[handleMessage] mListener is null");
                            }
                        }
                        return;
                }
            } catch (Exception e) {
                Logger.e(DragClientProxy.TAG, "[handleMessage] exception is " + e.getMessage());
            }
        }
    });

    public interface DragListener {
        void onResult(int i, Bundle bundle);

        void onServiceConnected();

        void onServiceDisconnected();

        void onXFoldStateChanged(boolean z);
    }

    public final AtomicBoolean getMRemoteDisconnect() {
        return this.mRemoteDisconnect;
    }

    public static DragClientProxy getInstance() {
        if (sInstance == null) {
            synchronized (DragClientProxy.class) {
                if (sInstance == null) {
                    sInstance = new DragClientProxy();
                }
            }
        }
        return sInstance;
    }

    public final void bindService(Context context, DragListener listener) {
        synchronized (this.mLock) {
            Logger.d(TAG, "bindService start");
            if (context == null) {
                Logger.w(TAG, "bindService service context is null");
                return;
            }
            this.mContext = context.getApplicationContext();
            this.mDragListener = listener;
            if (this.mDragClientService == null) {
                connectService();
            } else {
                Logger.w(TAG, "bindService service is exists");
            }
        }
    }

    public final void unbindService() {
        if (!this.mRemoteDisconnect.get()) {
            synchronized (this.mLock) {
                if (this.mDragListener != null) {
                    disconnectService();
                } else {
                    Logger.w(TAG, "unbindService service is not exists");
                }
            }
            return;
        }
        Logger.w(TAG, "[unbindService] remote disconnected");
    }

    public boolean isOutScreenXFlip() {
        Logger.w(TAG, "[isOutScreenXFlip] start " + this.mIsOutScreenXFlip);
        return this.mIsOutScreenXFlip;
    }

    public void registerDeviceCallback() {
        if (!DeviceUtils.isXFlipDevice()) {
            Logger.w(TAG, "[registerDeviceCallback] not execute, device is not xFlip");
            return;
        }
        try {
            this.mIsOutScreenXFlip = false;
            this.mFoldStateListener = new DeviceStateManager.FoldStateListener(this.mContext);
            Class<?> callbackClass = ReflectUtils.classForName(DeviceUtils.DEVICE_STATE_CALLBACK_CLASS_NAME);
            this.mDeviceCallbackProxy = Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{callbackClass}, this.mCallbackHandler);
            DeviceUtils.registerDeviceStateCallback(this.mContext, this.mDeviceCallbackProxy);
        } catch (Exception e) {
            Logger.e(TAG, "[registerDeviceCallback] exception is " + e);
        }
    }

    public void unregisterDeviceCallback() throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (this.mFoldStateListener == null) {
            Logger.w(TAG, "[unregisterDeviceCallback] not execute, listener is not registered");
            return;
        }
        this.mIsOutScreenXFlip = false;
        this.mFoldStateListener = null;
        DeviceUtils.unregisterDeviceStateCallback(this.mContext, this.mDeviceCallbackProxy);
    }

    /* renamed from: lambda$new$0$com-vivo-vdragdrop-DragClientProxy, reason: not valid java name */
    /* synthetic */ Object m1823lambda$new$0$comvivovdragdropDragClientProxy(Object proxy, Method method, Object[] args) throws Throwable {
        String methodName;
        if (method == null) {
            methodName = null;
        } else {
            try {
                methodName = method.getName();
            } catch (Exception e) {
                Logger.e(TAG, "[invoke] exception is " + e);
                return null;
            }
        }
        if (TextUtils.equals("onFoldStatusChanged", methodName)) {
            onDeviceStateChanged(((Integer) args[0]).intValue());
        }
        Object result = method != null ? method.invoke(this.mFoldStateListener, args) : null;
        return result;
    }

    public void onDeviceStateChanged(int state) {
        this.mIsOutScreenXFlip = state == 0;
        if (this.mDragListener != null) {
            this.mDragListener.onXFoldStateChanged(this.mIsOutScreenXFlip);
        }
        Logger.d(TAG, "[onDeviceStateChanged] state is " + state);
    }

    private void connectService() {
        try {
            try {
                Logger.d(TAG, "[connectService] start");
                Intent intent = new Intent();
                intent.setAction(DragAndDropConstantUtils.DragAPP.ACTION_DRAG_SERVICE);
                intent.setPackage(DragAndDropConstantUtils.DragAPP.PACKAGE_DRAG_DROP_APP);
                if (this.mContext == null) {
                    Logger.w(TAG, "[connectService] context is null");
                } else {
                    this.mContext.bindService(intent, this.mConnection, 1);
                }
            } catch (Exception e) {
                Logger.e(TAG, "[connectService] Exception is " + e.getMessage());
            }
        } finally {
            registerDeviceCallback();
            Logger.registerLogSwitchReceiver(this.mContext);
        }
    }

    private void disconnectService() throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        try {
            try {
                Logger.d(TAG, "[disconnectService] start " + this.mDragClientService);
                if (this.mDragClientService == null || this.mContext == null) {
                    Logger.w(TAG, "[disconnectService] context is null");
                } else {
                    this.mContext.unbindService(this.mConnection);
                }
            } catch (Exception e) {
                Logger.e(TAG, "[disconnectService] exception is " + e.getMessage());
            }
        } finally {
            unregisterDeviceCallback();
            preformDisconnectedLocked();
            Logger.unregisterLogSwitchReceiver(this.mContext);
        }
    }

    private DragClientProxy() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void preformDisconnectedLocked() {
        synchronized (this.mLock) {
            Logger.d(TAG, "[preformDisconnectedLocked] start");
            if (this.mDragClientService != null) {
                IBinder binder = this.mDragClientService.getBinder();
                if (binder != null) {
                    binder.unlinkToDeath(this.mDeathRecipient, 0);
                }
                this.mDragClientService = null;
                if (this.mDragListener != null) {
                    this.mDragListener.onServiceDisconnected();
                    this.mDragListener = null;
                }
            } else {
                Logger.w(TAG, "[preformDisconnectedLocked] service is null");
            }
        }
    }

    public final void initServerDragList(String requestId) throws RemoteException {
        try {
            Logger.d(TAG, "[initServerDragList] begin service is " + this.mDragClientService + ",requestId is " + requestId);
            Message msgToServer = Message.obtain((Handler) null, 10);
            Bundle bundle = new Bundle();
            bundle.putCharSequence(DragAndDropConstantUtils.WIDGET_REQ_ID_KEY, requestId);
            msgToServer.setData(bundle);
            msgToServer.replyTo = this.mMessenger;
            Messenger messenger = this.mDragClientService;
            messenger.send(msgToServer);
            Logger.d(TAG, "[initServerDragList] send out " + SystemClock.elapsedRealtime());
        } catch (Exception e) {
            Logger.e(TAG, "[initServerDragList] Exception is " + e.getMessage());
        }
    }

    public final void requestClipDataFromServer(String widgetType, String packageName, String activityName, String componentName, String id, float x, float y, String reqId, Rect visibleRect, List<ViewBean> lastDownViews) throws RemoteException {
        try {
            Logger.d(TAG, "[requestClipDataFromServer] x is " + x + " y is " + y);
            Message msgToServer = Message.obtain((Handler) null, 20);
            Bundle bundle = new Bundle();
            try {
                bundle.putCharSequence(DragAndDropConstantUtils.WIDGET_TYPE_KEY, widgetType);
                try {
                    bundle.putCharSequence(DragAndDropConstantUtils.WIDGET_PACKAGE_KEY, packageName);
                    try {
                        bundle.putCharSequence(DragAndDropConstantUtils.WIDGET_ACTIVITY_NAME_KEY, activityName);
                        try {
                            bundle.putCharSequence(DragAndDropConstantUtils.WIDGET_REQ_ID_KEY, reqId);
                            try {
                                bundle.putCharSequence(DragAndDropConstantUtils.WIDGET_ID_KEY, id);
                                try {
                                    bundle.putCharSequence(DragAndDropConstantUtils.WIDGET_COMPONENT_NAME_KEY, componentName);
                                    bundle.putParcelable(DragAndDropConstantUtils.TOUCH_POSITION_POINT, new PointF(x, y));
                                    try {
                                        bundle.putParcelable(DragAndDropConstantUtils.WIDGET_VISIBLE_VIEW_RECT, visibleRect);
                                        ArrayList<Parcelable> bundles = new ArrayList<>();
                                        for (ViewBean viewBean : lastDownViews) {
                                            Bundle treeData = ViewUtils.getViewTreeData(viewBean);
                                            bundles.add(treeData);
                                        }
                                        bundle.putParcelableArrayList(DragAndDropConstantUtils.WIDGET_EXTRA_BUNDLES, bundles);
                                        msgToServer.setData(bundle);
                                        msgToServer.replyTo = this.mMessenger;
                                        this.mDragClientService.send(msgToServer);
                                        Logger.d(TAG, "[requestClipDataFromServer] send out " + SystemClock.elapsedRealtime());
                                    } catch (Exception e) {
                                        e = e;
                                        Logger.e(TAG, "[requestClipDataFromServer] exception is " + e.getMessage());
                                    }
                                } catch (Exception e2) {
                                    e = e2;
                                    Logger.e(TAG, "[requestClipDataFromServer] exception is " + e.getMessage());
                                }
                            } catch (Exception e3) {
                                e = e3;
                            }
                        } catch (Exception e4) {
                            e = e4;
                        }
                    } catch (Exception e5) {
                        e = e5;
                        Logger.e(TAG, "[requestClipDataFromServer] exception is " + e.getMessage());
                    }
                } catch (Exception e6) {
                    e = e6;
                    Logger.e(TAG, "[requestClipDataFromServer] exception is " + e.getMessage());
                }
            } catch (Exception e7) {
                e = e7;
                Logger.e(TAG, "[requestClipDataFromServer] exception is " + e.getMessage());
            }
        } catch (Exception e8) {
            e = e8;
        }
    }

    public void requestCancelDrag() throws RemoteException {
        if (this.mDragClientService != null) {
            try {
                Message msgToServer = Message.obtain((Handler) null, 40);
                Bundle bundle = new Bundle();
                msgToServer.setData(bundle);
                msgToServer.replyTo = this.mMessenger;
                this.mDragClientService.send(msgToServer);
                return;
            } catch (Exception e) {
                Logger.e(TAG, "[requestCancelDrag] exception is " + e.getMessage());
                return;
            }
        }
        Logger.w(TAG, "[requestCancelDrag] service is null");
    }

    public void notifyMoveOutRange() throws RemoteException {
        if (this.mDragClientService == null) {
            Logger.w(TAG, "[notifyMoveOutRange] service is null");
            return;
        }
        try {
            Message msgToServer = Message.obtain((Handler) null, 41);
            Bundle bundle = new Bundle();
            msgToServer.setData(bundle);
            msgToServer.replyTo = this.mMessenger;
            this.mDragClientService.send(msgToServer);
        } catch (Exception e) {
            Logger.e(TAG, "[notifyMoveOutRange] exception is " + e.getMessage());
        }
    }

    public void requestVibrate() throws RemoteException {
        if (this.mDragClientService != null) {
            try {
                Message msgToServer = Message.obtain((Handler) null, 50);
                Bundle bundle = new Bundle();
                msgToServer.setData(bundle);
                msgToServer.replyTo = this.mMessenger;
                this.mDragClientService.send(msgToServer);
                return;
            } catch (Exception e) {
                Logger.e(TAG, "requestCancelDrag:" + e.getMessage());
                return;
            }
        }
        Logger.w(TAG, "[requestVibrate] service is null");
    }
}
