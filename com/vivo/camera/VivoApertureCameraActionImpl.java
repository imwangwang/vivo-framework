package com.vivo.camera;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import com.vivo.camera.ICameraAction;
import java.util.HashMap;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VivoApertureCameraActionImpl implements IVivoCameraAction, Handler.Callback, ServiceConnection, IBinder.DeathRecipient {
    private static final String CAMERA_TYPE_DUMMY = "Dummy";
    private static final int CONNECT_DELAY = 100;
    private static final boolean DEBUG = false;
    private static final String LTAG = "VivoCamExec";
    private static final int MSG_ACTION_TO_APP_SERVICE = 102;
    private static final int MSG_BASE = 100;
    private static final int MSG_CONNECT_APP_SERVICE = 101;
    private static final int UNSUPPORT_TRY_BIND_SERVICE_LIMITED = 300;
    private final Context lContext;
    private CameraManager mCameraManager;
    private HandlerThread mHandlerThread;
    private static final String ACTION_PRE = new String("com.vivo.camera.action.");
    private static final CameraCharacteristics.Key<byte[]> VIVO_CAMERA_TYPE = new CameraCharacteristics.Key<>("com.vivo.chi.override.CameraType", byte[].class);
    private volatile ICameraAction mCameraActionService = null;
    private int mLastCameraState = -1;
    private Intent mLastStateIntent = null;
    private int mTryBindTimes = 0;
    private HashMap<String, Boolean> mDummyDeviceMap = new HashMap<>();
    private Handler mServiceHandler = new Handler(Looper.getMainLooper(), this);

    public VivoApertureCameraActionImpl(Context context) {
        this.mCameraManager = null;
        this.lContext = context;
        this.mCameraManager = (CameraManager) context.getSystemService("camera");
    }

    private static void SLOGE(boolean force, String debugInfo) {
        if (force) {
            VSlog.e(LTAG, debugInfo);
        }
    }

    public void onServiceStarted() {
        SLOGE(true, "onServiceStarted");
        sendMsgConnectAppService(100);
    }

    public void onClientDied(String clientName) {
        SLOGE(true, "onClientDied");
        Intent intent = new Intent(ACTION_PRE + "clientdied");
        intent.putExtra("pkg", clientName);
        sendMsgNotifyAction(intent);
    }

    public void onBinderDied() {
        SLOGE(true, "onBinderDied");
        Intent intent = new Intent(ACTION_PRE + "servicedied");
        sendMsgNotifyAction(intent);
    }

    public void updateFocusedDisplay(String cameraId, int newCameraState, int facing, String clientName, int apiLevel) {
        if (clientName.contains("client.pid")) {
            return;
        }
        String action = null;
        switch (newCameraState) {
            case 0:
                action = new String(ACTION_PRE + "opened");
                break;
            case 3:
                action = new String(ACTION_PRE + "closed");
                break;
        }
        if (action == null) {
            return;
        }
        SLOGE(true, "action = " + action);
        if (isDummySessionDevice(cameraId)) {
            return;
        }
        Intent intent = new Intent(action);
        intent.putExtra("pkg", clientName);
        intent.putExtra("id", cameraId);
        intent.putExtra("facing", facing);
        intent.putExtra("api", apiLevel);
        this.mLastCameraState = newCameraState;
        this.mLastStateIntent = intent;
        sendMsgNotifyAction(intent);
    }

    @Override // android.os.Handler.Callback
    public boolean handleMessage(Message message) {
        SLOGE(true, "handleMessage " + message.what);
        switch (message.what) {
            case 101:
                bindToAppService();
                break;
            case 102:
                try {
                    if (this.mCameraActionService != null) {
                        this.mCameraActionService.actionNotify((Intent) message.obj);
                        break;
                    }
                } catch (RemoteException ex) {
                    ex.printStackTrace();
                    return false;
                }
                break;
        }
        return false;
    }

    private void sendMsgConnectAppService(int delay) {
        this.mServiceHandler.removeMessages(101);
        this.mServiceHandler.sendEmptyMessageDelayed(101, delay);
    }

    private void sendMsgNotifyAction(Intent intent) {
        int delay = 0;
        if (this.mCameraActionService == null) {
            sendMsgConnectAppService(0);
            delay = 100;
        }
        Message msg = Message.obtain();
        msg.what = 102;
        msg.obj = intent;
        this.mServiceHandler.sendMessageDelayed(msg, delay);
    }

    private void bindToAppService() {
        SLOGE(true, "bindToAppService");
        if (this.mTryBindTimes > 300) {
            SLOGE(true, "bind service time out");
            return;
        }
        this.mTryBindTimes++;
        Intent service = new Intent("com.vivo.camera.notify");
        service.setPackage("com.vivo.daemonService");
        boolean connected = this.lContext.bindService(service, this, 1);
        SLOGE(true, "bindToAppService " + connected);
        if (!connected) {
            sendMsgConnectAppService(1000);
        }
    }

    @Override // android.content.ServiceConnection
    public void onServiceConnected(ComponentName name, IBinder service) throws RemoteException {
        SLOGE(true, "onServiceConnected");
        try {
            service.linkToDeath(this, 0);
            this.mCameraActionService = ICameraAction.Stub.asInterface(service);
            this.mTryBindTimes = 0;
            if (this.mLastCameraState == 0 || this.mLastCameraState == 4 || this.mLastCameraState == 1) {
                String action = new String(ACTION_PRE + "opened");
                Intent intent = new Intent(action);
                intent.putExtra("pkg", this.mLastStateIntent.getStringExtra("pkg"));
                intent.putExtra("id", this.mLastStateIntent.getStringExtra("id"));
                intent.putExtra("facing", this.mLastStateIntent.getIntExtra("facing", -1));
                intent.putExtra("api", this.mLastStateIntent.getIntExtra("api", 0));
                SLOGE(true, "resent action = " + action);
                sendMsgNotifyAction(intent);
            }
        } catch (RemoteException e) {
            VSlog.w(LTAG, "Could not link to death of native camera service");
        }
    }

    private boolean isDummySessionDevice(String id) throws CameraAccessException {
        if (this.mCameraManager == null || id == null) {
            return false;
        }
        if (this.mDummyDeviceMap.containsKey(id)) {
            return this.mDummyDeviceMap.get(id).booleanValue();
        }
        try {
            CameraCharacteristics characteristics = this.mCameraManager.getCameraCharacteristics(id);
            String cameraType = new String((byte[]) characteristics.get(VIVO_CAMERA_TYPE)).trim();
            if (cameraType == null) {
                VSlog.d(LTAG, "Camera " + id + " type get null.");
                return false;
            }
            if (cameraType.endsWith(CAMERA_TYPE_DUMMY)) {
                this.mDummyDeviceMap.put(id, true);
                return true;
            }
            this.mDummyDeviceMap.put(id, false);
            return false;
        } catch (CameraAccessException ex) {
            VSlog.d(LTAG, ex.getMessage());
            return false;
        } catch (Exception ex2) {
            VSlog.d(LTAG, ex2.getMessage());
            return false;
        }
    }

    @Override // android.content.ServiceConnection
    public void onServiceDisconnected(ComponentName name) {
        SLOGE(true, "onServiceDisconnected");
        sendMsgConnectAppService(100);
    }

    @Override // android.content.ServiceConnection
    public void onBindingDied(ComponentName name) {
        SLOGE(true, "onBindingDied");
        sendMsgConnectAppService(100);
    }

    @Override // android.content.ServiceConnection
    public void onNullBinding(ComponentName name) {
        SLOGE(true, "onNullBinding");
        sendMsgConnectAppService(100);
    }

    @Override // android.os.IBinder.DeathRecipient
    public void binderDied() {
        SLOGE(true, "binderDied");
        sendMsgConnectAppService(100);
    }
}
