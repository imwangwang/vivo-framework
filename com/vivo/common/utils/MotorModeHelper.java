package com.vivo.common.utils;

import android.content.ContentResolver;
import android.content.Context;
import android.database.ContentObserver;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemProperties;
import android.provider.Settings;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import java.util.ArrayList;
import java.util.HashMap;

/* loaded from: classes.dex */
public class MotorModeHelper {
    private static final String FLAG_ALL_CLASS = ".*";
    private static final String MOTOR_MODE_ENABLE = "motor_mode_enabled";
    private static final String TAG = "MotorModeHelper";
    public static final int TYPE_NEED_INFO = 0;
    private static MotorModeHelper sInstance;
    private static boolean sLogEnable;
    private static final Handler sWorker;
    private static final HandlerThread sWorkerThread = new HandlerThread("motor-mode-loader", 10);
    private Context mContext;
    private int mType;
    private Object mLock = new Object();
    private boolean mMotorModeEnable = false;
    private HashMap<String, ArrayList<String>> mDefaultWhiteMap = new HashMap<>();
    private String[] mDefaultWhiteListConfig = {"com.android.incallui/.*", "com.android.systemui/.*", "com.android.dialer/.*", "com.android.server.telecom/.*", "com.vivo.motormode/.*", "com.android.camera/.*", "com.android.contacts/.*", "com.android.mms/.*", "com.android.settings/.*", "com.android.bbksoundrecorder/.*"};
    private ContentObserver mMotorModeObserver = new ContentObserver(sWorker) { // from class: com.vivo.common.utils.MotorModeHelper.1
        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange) {
            super.onChange(selfChange);
            MotorModeHelper.this.checkMotorMode(MotorModeHelper.this.mContext);
        }
    };

    static {
        sWorkerThread.start();
        sWorker = new Handler(sWorkerThread.getLooper());
        sLogEnable = SystemProperties.get("persist.sys.log.ctrl", "no").equals("yes") || Build.TYPE.equals("eng");
        sInstance = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkMotorMode(Context context) {
        int enable = Settings.System.getInt(context.getContentResolver(), MOTOR_MODE_ENABLE, 0);
        VLog.i(TAG, "checkMotorMode------enable=" + enable);
        this.mMotorModeEnable = enable > 0;
    }

    private MotorModeHelper(final Context context, int type) {
        this.mType = 0;
        if (sLogEnable) {
            VLog.d(TAG, "init type = " + type);
        }
        this.mContext = context;
        this.mType = type;
        sWorker.post(new Runnable() { // from class: com.vivo.common.utils.MotorModeHelper.2
            @Override // java.lang.Runnable
            public void run() {
                ContentResolver contentResolver = context.getContentResolver();
                contentResolver.registerContentObserver(Settings.System.getUriFor(MotorModeHelper.MOTOR_MODE_ENABLE), true, MotorModeHelper.this.mMotorModeObserver);
            }
        });
        if (type == 0) {
            loadData(this.mContext);
        }
    }

    public static MotorModeHelper getInstance(Context context, int type) {
        if (sInstance == null) {
            sInstance = new MotorModeHelper(context, type);
        }
        return sInstance;
    }

    private void loadData(Context context) {
        sWorker.post(new Runnable() { // from class: com.vivo.common.utils.MotorModeHelper.3
            @Override // java.lang.Runnable
            public void run() {
                MotorModeHelper.this.loadFactoryDefaultConifg();
            }
        });
    }

    public boolean isMotorModeEnable() {
        return this.mMotorModeEnable;
    }

    public boolean filter(String packageName, String className, String callingPackage) {
        boolean result;
        System.currentTimeMillis();
        if (!isMotorModeEnable()) {
            return true;
        }
        if (packageName == null || className == null) {
            VLog.w(TAG, "packageName or className is null");
            return true;
        }
        if (sLogEnable) {
            VLog.d(TAG, "filter : pkgName = " + packageName + "; clsName = " + className + "; callPkg = " + callingPackage);
        }
        synchronized (this.mLock) {
            if (this.mDefaultWhiteMap.containsKey(packageName)) {
                ArrayList<String> clsNames = this.mDefaultWhiteMap.get(packageName);
                if (clsNames.contains(packageName + FLAG_ALL_CLASS) || clsNames.contains(className)) {
                    result = true;
                } else {
                    result = false;
                }
            } else {
                result = false;
            }
            if (!result && sLogEnable) {
                VLog.d(TAG, "fun : " + packageName + VivoRemoteClipConstans.UNIX_SEPARATOR + className + " is disabled under motor mode");
            }
        }
        return result;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadFactoryDefaultConifg() {
        this.mDefaultWhiteMap.clear();
        int length = this.mDefaultWhiteListConfig.length;
        for (int i = 0; i < length; i++) {
            try {
                parserWhiteStr(this.mDefaultWhiteListConfig[i]);
            } catch (IllegalConfigException ex) {
                VLog.e(TAG, "loadFactoryDefaultConifg Error : " + ex);
            }
        }
    }

    private void parserWhiteStr(String str) throws IllegalConfigException {
        int sep = str.indexOf(47);
        if (sep < 0 || sep + 1 >= str.length()) {
            throw new IllegalConfigException("config item is : " + str);
        }
        String pkg = str.substring(0, sep);
        String cls = str.substring(sep + 1);
        if (cls.length() > 0 && cls.charAt(0) == '.') {
            cls = pkg + cls;
        }
        if (pkg == null || cls == null) {
            throw new IllegalConfigException("config item is : " + str);
        }
        if (this.mDefaultWhiteMap.containsKey(pkg)) {
            ArrayList<String> clsNames = this.mDefaultWhiteMap.get(pkg);
            if (clsNames == null) {
                clsNames = new ArrayList<>();
                this.mDefaultWhiteMap.put(pkg, clsNames);
            }
            clsNames.add(cls);
            return;
        }
        ArrayList<String> clsNames2 = new ArrayList<>();
        clsNames2.add(cls);
        this.mDefaultWhiteMap.put(pkg, clsNames2);
    }

    public void destory() {
        if (this.mMotorModeObserver != null && this.mContext != null) {
            this.mContext.getContentResolver().unregisterContentObserver(this.mMotorModeObserver);
        }
        synchronized (this.mLock) {
            this.mDefaultWhiteMap.clear();
        }
    }

    class IllegalConfigException extends RuntimeException {
        public IllegalConfigException() {
        }

        public IllegalConfigException(String detailMessage) {
            super(detailMessage);
        }

        public IllegalConfigException(String message, Throwable cause) {
            super(message, cause);
        }

        public IllegalConfigException(Throwable cause) {
            super(cause == null ? null : cause.toString(), cause);
        }
    }
}
