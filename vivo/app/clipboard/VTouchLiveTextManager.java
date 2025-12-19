package vivo.app.clipboard;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.hardware.display.DisplayManager;
import android.multidisplay.MultiDisplayManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.os.SystemProperties;
import android.util.Log;
import android.view.Display;
import android.view.WindowManager;
import com.android.internal.app.VigourTierWrap;
import com.vivo.common.utils.VLog;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

/* loaded from: classes.dex */
public class VTouchLiveTextManager {
    private static final String CLASS_NAME = "android.os.SystemProperties";
    public static final String INPUT_BOX = "inputbox";
    public static final String SOURCE_ID = "sourceId";
    private static final String TAG = "VTouchLiveTextManager";
    public static final String TYPE_WRITING = "input_method";
    private static VTouchLiveTextManager sInstance;
    private Messenger mService;
    private AtomicBoolean mRemoteDisconnect = new AtomicBoolean(false);
    private Handler mHandler = new Handler();
    private Context mContext = null;
    private ServiceConnection mConnection = new ServiceConnection() { // from class: vivo.app.clipboard.VTouchLiveTextManager.1
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName name, IBinder service) throws RemoteException {
            Log.i(VTouchLiveTextManager.TAG, "onServiceConnected");
            VTouchLiveTextManager.this.mService = new Messenger(service);
            VTouchLiveTextManager.this.startInput();
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName name) throws RemoteException {
            Log.i(VTouchLiveTextManager.TAG, "onServiceDisconnected");
            VTouchLiveTextManager.this.mRemoteDisconnect.getAndSet(true);
            VTouchLiveTextManager.this.stopInput();
            if (VTouchLiveTextManager.this.mContext != null) {
                VTouchLiveTextManager.this.disconnectService(VTouchLiveTextManager.this.mContext);
            } else {
                Log.e(VTouchLiveTextManager.TAG, "mContext = null");
            }
            VTouchLiveTextManager.this.mService = null;
            VTouchLiveTextManager.this.mRemoteDisconnect.getAndSet(false);
        }
    };
    private Messenger mMessenger = new Messenger(new Handler() { // from class: vivo.app.clipboard.VTouchLiveTextManager.2
        /* JADX WARN: Failed to find 'out' block for switch in B:3:0x0038. Please report as an issue. */
        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            int what = msg.what;
            int resultCode = msg.arg1;
            Bundle data = msg.getData();
            Log.i(VTouchLiveTextManager.TAG, "handleMessage.what = " + what + ", resultCode = " + resultCode + ", data = " + VTouchLiveTextManager.dumpBundle(data));
            switch (what) {
            }
        }
    });

    public interface LiveTextServiceListener {
        void onActionResult(int i, int i2, Bundle bundle);

        void onServiceConnected();

        void onServiceDisconnected();
    }

    public static class Constants {
        public static final String ACTION = "vivo.intent.action.vtouch.launcher.input";
        public static final Intent INTENT = new Intent();
        public static final String META_DATA = "vivo.vtouch.launcher.support.vision.input";
        public static final String MULTIDISPLAY_SERVICE = "multidisplay";
        public static final String PACKAGE_NAME = "com.vivo.vtouch";
        public static final String PROP_LIVETEXT_VERSION = "1";

        public static final class Action {
            public static final int ACTION_START_INPUT = 101;
            public static final int ACTION_STOP_INPUT = 103;
        }

        public static final class Key {
            public static final String KEY_PACKAGE_NAME = "key_package_name";
        }

        public static final class Result {
            public static final int RESULT_ERROR = 1;
            public static final int RESULT_OK = 0;
        }

        static {
            INTENT.setAction(ACTION);
            INTENT.setPackage(PACKAGE_NAME);
        }
    }

    public static VTouchLiveTextManager getInstance() {
        if (sInstance == null) {
            synchronized (VTouchLiveTextManager.class) {
                if (sInstance == null) {
                    sInstance = new VTouchLiveTextManager();
                }
            }
        }
        return sInstance;
    }

    private VTouchLiveTextManager() {
    }

    public boolean start(Context context) {
        if (!isSupportLiveTextInput(context)) {
            Log.i(TAG, "start.mIsSupport is false or listener is null");
            return false;
        }
        if (this.mService == null) {
            connectService(context);
            return true;
        }
        return true;
    }

    public void stop(Context context) {
        if (this.mRemoteDisconnect.get()) {
            Log.i(TAG, "remote service disconnecting, stop");
        } else {
            disconnectService(context);
        }
    }

    private void connectService(Context context) {
        Log.i(TAG, "connectService");
        this.mContext = context;
        context.bindService(Constants.INTENT, this.mConnection, 1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void disconnectService(Context context) {
        Log.i(TAG, "disconnectService");
        if (this.mService != null) {
            Log.d(TAG, "unbindService");
            try {
                context.unbindService(this.mConnection);
            } catch (Exception e) {
                VLog.e(TAG, "disconnectService.exception = " + e.getMessage());
            }
            this.mService = null;
            this.mContext = null;
        }
    }

    public boolean startInput() throws RemoteException {
        Log.i(TAG, "startInput.start at " + System.currentTimeMillis());
        if (this.mService != null) {
            try {
                Message msgToServer = Message.obtain((Handler) null, 101);
                Bundle bundle = new Bundle();
                bundle.putString(SOURCE_ID, INPUT_BOX);
                msgToServer.setData(bundle);
                msgToServer.replyTo = this.mMessenger;
                this.mService.send(msgToServer);
                return true;
            } catch (Exception e) {
                Log.e(TAG, "startInput.exception = " + e.getMessage());
                return false;
            }
        }
        Log.e(TAG, "startInput.service is null");
        return false;
    }

    public void stopInput() throws RemoteException {
        Log.i(TAG, "stopInput.start at " + System.currentTimeMillis());
        if (this.mService != null) {
            try {
                Message msgToServer = Message.obtain((Handler) null, 103);
                msgToServer.replyTo = this.mMessenger;
                this.mService.send(msgToServer);
                return;
            } catch (Exception e) {
                Log.e(TAG, "stopInput.exception = " + e.getMessage());
                return;
            }
        }
        Log.e(TAG, "stopInput.service is null");
    }

    public static String dumpBundle(Bundle bundle) {
        StringBuilder sb = new StringBuilder("Bundle[");
        if (bundle == null) {
            sb.append("null");
        } else {
            sb.append("size = ").append(bundle.size()).append(";");
            for (String key : bundle.keySet()) {
                sb.append("key = ").append(key).append(", ").append("value = ").append(bundle.get(key)).append(";");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    public boolean isSupportLiveTextInput(Context context) throws PackageManager.NameNotFoundException {
        if (VigourTierWrap.isFoldableAndLanded(context) || VigourTierWrap.isTablet()) {
            if (getScreenRotation(context) == 2) {
                return false;
            }
        } else if (getScreenRotation(context) == 1 || getScreenRotation(context) == 2) {
            return false;
        }
        try {
            ApplicationInfo appInfo = context.getPackageManager().getApplicationInfo(Constants.PACKAGE_NAME, 128);
            int metaDataInput = appInfo.metaData.getInt(Constants.META_DATA, 0);
            if (metaDataInput <= 0) {
                return false;
            }
            Log.i(TAG, "isSupportLiveTextInput.metaDataInput = " + metaDataInput);
            String value = SystemProperties.get("ro.vivo.livetext.version", "default_value");
            return "default_value".equals(value) ? SystemProperties.get("persist.vivo.livetext.version", "0").compareTo("0") > 0 : value.compareTo("0") > 0;
        } catch (Exception e) {
            Log.e(TAG, "isSupportLiveTextInput.exception " + e);
            return false;
        }
    }

    public static Class<?> getClass(String className) throws ClassNotFoundException {
        return Class.forName(className);
    }

    public static Object callStaticObjectMethod(Class<?> clazz, String method, Class<?>[] parameterTypes, Object... values) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        Method declaredMethod = clazz.getDeclaredMethod(method, parameterTypes);
        declaredMethod.setAccessible(true);
        return declaredMethod.invoke(null, values);
    }

    private int getScreenRotation(Context context) {
        WindowManager windowManager = (WindowManager) context.getSystemService("window");
        if (windowManager != null) {
            Display display = getDisplay(context, getFocusedDisplayId(context));
            if (display == null) {
                int rotation = windowManager.getDefaultDisplay().getRotation();
                return rotation;
            }
            Log.d(TAG, "getScreenRotation:" + display.getRotation());
            int rotation2 = display.getRotation();
            return rotation2;
        }
        return 0;
    }

    private Display getDisplay(Context context, int displayId) {
        DisplayManager displayManager = (DisplayManager) context.getSystemService("display");
        if (displayId == 4096) {
            Display display = displayManager.getDisplay(displayId);
            return display;
        }
        Display display2 = displayManager.getDisplay(0);
        return display2;
    }

    private int getFocusedDisplayId(Context context) {
        int displayId = 0;
        try {
            MultiDisplayManager mMultiDisplayManager = (MultiDisplayManager) context.getSystemService(Constants.MULTIDISPLAY_SERVICE);
            if (mMultiDisplayManager != null) {
                displayId = ((Integer) callObjectMethod(mMultiDisplayManager, "getFocusedDisplayId", null, new Object[0])).intValue();
            }
        } catch (Exception e) {
            Log.d(TAG, "getFocusedDisplayId Exception : " + e.getMessage());
        }
        Log.d(TAG, "Current displayId = $displayId");
        return displayId;
    }

    private Object callObjectMethod(Object target, String method, Class<?>[] parameterTypes, Object... values) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        Class<?> cls = target.getClass();
        if (values != null) {
            Method declaredMethod = cls.getDeclaredMethod(method, parameterTypes);
            declaredMethod.setAccessible(true);
            return declaredMethod.invoke(target, values);
        }
        return callObjectMethod(target, method);
    }

    private Object callObjectMethod(Object target, String method) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        Method declaredMethod = target.getClass().getDeclaredMethod(method, new Class[0]);
        declaredMethod.setAccessible(true);
        return declaredMethod.invoke(target, new Object[0]);
    }
}
