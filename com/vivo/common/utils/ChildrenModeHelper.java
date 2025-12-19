package com.vivo.common.utils;

import android.app.ActivityManager;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.database.ContentObserver;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.FileObserver;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemProperties;
import android.os.UserHandle;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.FtDeviceInfo;
import android.util.Xml;
import android.view.blur.BlurMaterial;
import android.widget.Toast;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.framework.security.VivoPermissionManager;
import com.vivo.services.cipher.utils.Contants;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/* loaded from: classes.dex */
public class ChildrenModeHelper extends BroadcastReceiver {
    private static final String ACTION_CHILDREN_MODE_FULL_SCREEN_ASSERT = "com.vivo.childrenmode_action_full_screen_assert";
    private static final String ACTION_CHILDREN_MODE_START = "com.vivo.childrenmode_action_app_start";
    private static final int AP_INDICATE_ADDED = 2;
    private static final int AP_INDICATE_SYSTEM_APP_WHITE = 1;
    private static final int AP_INDICATE_THIRD_APP_BLACK = 0;
    private static final String CHILDRENMODE_AP_INDICATE = "ap_indicate";
    private static final String CHILDRENMODE_CLASS_NAME = "main_class";
    private static final String CHILDRENMODE_FILTER_CALLINGPACKAGENAME = "callingPackageName";
    private static final String CHILDRENMODE_FILTER_CLASSNAME = "className";
    private static final String CHILDRENMODE_FILTER_KIND = "kind";
    private static final String CHILDRENMODE_FILTER_PACKAGENAME = "packageName";
    private static final String CHILDRENMODE_PACKAGE_NAME = "pack_name";
    private static final String CHILDRENMODE_PKG_NAME = "com.vivo.childrenmode";
    private static final String CHILDRENMODE_TITLE_NAME = "ap_name";
    private static final Uri CHILDREN_MODE_FILTERLIST_URI;
    private static final Uri CHILDREN_MODE_URI;
    private static final String EXTRA_IS_BAD_POSTURE = "com.vivo.childrenmode_bad_posture";
    private static final String EXTRA_IS_START = "com.vivo.childrenmode_start";
    private static final String EXTRA_IS_TIME_OUT = "com.vivo.childrenmode_time_out";
    private static final String FLAG_ALL_CLASS = ".*";
    private static final String FLAG_CHILDREN_MODE_ENABLE = "vivo_children_mode_enable";
    private static final String PATH_CHILDREN_MODE_WHITE_LIST_TEMP = "/data/bbkcore/com.vivo.childrenmode_children_mode_white_list_temp.xml";
    private static final String PATH_DEFAULT_CONFIG = "/data/bbkcore/com.vivo.childrenmode_default_config_list.xml";
    private static final String TAG = "ChildrenModeHelper";
    private static final String TAG_BLACK_ITEM = "black_item";
    private static final String TAG_CHILDREN_MODE_WHITE_LIST_ITEM = "children_mode_white_item";
    private static final String TAG_WHITE_ITEM = "white_item";
    public static final int TYPE_NEED_INFO = 0;
    public static final int TYPE_NOT_NEED_INFO = 1;
    private static ChildrenModeHelper sInstance;
    private static boolean sLogEnable;
    private static final Handler sWorker;
    private static final HandlerThread sWorkerThread = new HandlerThread("children-mode-loader", 10);
    private boolean isCleared;
    private Context mContext;
    private Toast mToastRef;
    private int mType;
    private boolean mContentObserverRegistered = false;
    private Object mLock = new Object();
    private boolean mChildrenModeEnable = false;
    private boolean mChildrenModeStart = false;
    private boolean mChildrenModeTimeout = false;
    private boolean mChildrenModeBadPosture = false;
    private boolean isPad = "tablet".equals(FtDeviceInfo.getDeviceType());
    private ConcurrentHashMap<String, ArrayList<String>> mDefaultWhiteMap = new ConcurrentHashMap<>();
    private ConcurrentHashMap<String, ArrayList<String>> mDefaultWhiteMap2 = new ConcurrentHashMap<>();
    private ConcurrentHashMap<String, ArrayList<String>> mDefaultBlackMap = new ConcurrentHashMap<>();
    private ConcurrentHashMap<String, ArrayList<String>> mDefaultBlackMap2 = new ConcurrentHashMap<>();
    private ArrayList<String> mChildrenModeWhiteList = new ArrayList<>();
    private ArrayList<String> mChildrenModeBlackList = new ArrayList<>();
    private ArrayList<FilterAppInfo> mFilterWList = new ArrayList<>();
    private ArrayList<FilterAppInfo> mFilterBList = new ArrayList<>();
    private String[] mDefaultWhiteListConfig = {"com.bbk.calendar/.alerts.AlertActivity", "com.android.BBKClock/.AlertClock.AlarmAlertFullScreen", "com.android.BBKClock/.Timers.TimerAlert", "com.android.BBKClock/.Timers.FullScreenAlert", "com.android.BBKClock/.alarmclock.view.activity.AlarmAlertFullScreen", "com.android.BBKClock/.timer.view.activity.FullScreenAlert", "com.android.BBKClock/.timer.view.activity.TimerAlert", "com.android.bluetoothsettings/.bluetooth.BluetoothPairingDialog", "com.android.bluetooth/.opp.BluetoothOppIncomingFileConfirmActivity", "com.android.incallui/.BaseCallActivity", "com.android.incallui/.InCallActivity", "com.android.incallui/.HolsterCallActivity", "com.android.incallui/.ToCallScreenActivity", "com.android.intentresolver/.ChooserActivity", "com.android.systemui/com.android.systemui.chooser.ChooserActivity", "android/com.android.internal.app.ShutdownActivity", "com.android.intentresolver/.ResolverActivity", "com.vivo.doubleinstance/com.vivo.doubleinstance.DoubleAppResolverActivity", "com.vivo.gallery/.*", "com.vivo.base.gallery/.*", "com.android.packageinstaller/com.android.packageinstaller.permission.ui.GrantPermissionsActivity", "com.google.android.packageinstaller/com.android.packageinstaller.permission.ui.GrantPermissionsActivity", "com.google.android.permissioncontroller/com.android.packageinstaller.permission.ui.GrantPermissionsActivity", "com.google.android.permissioncontroller/com.android.permissioncontroller.permission.ui.GrantPermissionsActivity", "com.android.permissioncontroller/com.android.packageinstaller.permission.ui.GrantPermissionsActivity", "com.android.permissioncontroller/com.android.permissioncontroller.permission.ui.GrantPermissionsActivity", "com.android.google.permissioncontroller/com.android.packageinstaller.permission.ui.GrantPermissionsActivity", "com.android.settings/com.android.settings.Settings$AppWriteSettingsActivity", "com.android.settings/.ChooseLockGeneric", "com.android.settings/.ChooseLockPassword", "com.android.settings/com.android.settings.password.ChooseLockPassword", "com.android.settings/com.android.settings.password.ChooseLockGeneric", "com.android.settings/.ConfirmTipProblem", "com.android.BBKCrontab/com.android.BBKCrontab.schpwronoff.AlarmAlert", "com.vivo.numbermark/com.vivo.numbermark.NumberTagOnlineActivity", "com.android.stk/com.android.stk.StkDialogActivity", "com.android.systemui/com.android.systemui.vivo.common.keyguard.security.VivoConfirmActivity", "com.android.systemui/com.android.keyguard.vivo.VivoConfirmActivity", "com.vivo.securedaemonservice/com.iqoo.secure.safeguard.PasswordActivity", "com.android.settings/com.vivo.settings.secret.PasswordActivity", "com.android.settings/com.vivo.settings.secret.PasswordActivityUD", "com.vivo.sdkplugin/.*", "com.vivo.childrenmode/.*", "com.android.incallui/.EmergencyDialer", "com.android.dialer/.EmergencyDialer", "com.android.contacts/com.android.dialer.EmergencyDialer", "com.android.server.telecom/com.android.server.telecom.PrivilegedCallActivity", "com.vivo.magazine/com.vivo.magazine.pager.view.PreviewActivity", "com.android.contacts/com.vivo.contacts.contactspicker.MultiContactsPickerActivity", "com.android.server.telecom/.CallActivity", "com.android.server.telecom/.ErrorDialogActivity", "com.android.incallui/com.android.incallui.PasswordManagerActivity", "com.vivo.space/com.vivo.space.ui.ActiviationActivity", "com.vivo.space/com.vivo.space.ui.feedback.FeedBackMainActivity", "android/android.accounts.ChooseTypeAndAccountActivity", "com.google.android.gms/com.google.android.gms.auth.uiflows.common.UnpackingRedirectActivity", "com.google.android.gms/com.google.android.gms.auth.uiflows.addaccount.AccountIntroActivity", "com.google.android.gms/com.google.android.gms.auth.uiflows.addaccount.WrapperControlledActivity", "com.google.android.gms/com.google.android.gms.auth.uiflows.addaccount.ErrorActivity", "com.google.android.gms/com.google.android.gms.auth.uiflows.addaccount.PreAddAccountActivity", "com.google.android.gms/com.google.android.gms.auth.uiflows.minutemaid.MinuteMaidActivity", "com.google.android.gms/com.google.android.gms.auth.uiflows.addaccount.AddAccountActivity", "com.android.settings/com.android.settings.password.ConfirmDeviceCredentialActivity", "com.android.settings/com.android.settings.password.ConfirmLockPattern", "com.google.android.gms/com.google.android.gms.setupservices.GoogleServicesActivity", "com.bbk.payment.PaymentActivity", "com.bbk.payment.PaymentRechargeActivity", "com.bbkmobile.iqoo.payment.PaymentActivity", "com.vivo.audiofx/com.vivo.audiofx.vafxhp.MainActivity", "com.vivo.dlna/com.vivo.dlna.PushActivity", "com.android.settings/com.vivo.settings.notification.sound.SoundPicker", "com.bbk.account/com.bbk.account.activity.LoginActivity", "com.bbk.account/com.bbk.account.activity.LoginOneKeyActivity", "com.vivo.numbermark/com.vivo.numbermark.ui.NumberTagOnlineActivity", "com.android.settings/com.vivo.settings.notification.sound.SoundPickerWithTabSelector", "com.vivo.audiofx/com.vivo.audiofx.vafxhp.BalanceActivity", "com.vivo.audiofx/com.vivo.audiofx.vafxhp.MoreAudioEffectsActivity", "com.vivo.settings/com.vivo.settings.password.ConfirmVivoPin", "com.vivo.settings/com.vivo.settings.password.VivoTempSecurity", "com.android.settings/com.vivo.settings.password.VivoTempSecurity", "com.android.settings/com.android.settings.password.ConfirmLockPattern", "com.android.settings/com.vivo.settings.password.ConfirmVivoPin", "com.android.settings/com.android.settings.password.ConfirmLockPattern$InternalActivity", "com.android.settings/com.vivo.settings.password.ConfirmVivoPin$InternalActivity", "com.vivo.fingerprint/com.vivo.fingerprint.activity.home.HomeActivity", "com.vivo.fingerprint/com.vivo.fingerprint.activity.fingerprintedit.FingerprintEditActivity", "com.vivo.fingerprint/com.vivo.fingerprint.activity.enroll.BackFpEnrollActivity", "com.vivo.fingerprint/com.vivo.fingerprint.activity.enroll.FingerprintEnrollActivity", "com.vivo.fingerprint/com.vivo.fingerprint.activity.home.SideFpEnrollActivity", "com.vivo.fingerprint/com.vivo.fingerprint.activity.enroll.SideFpEnrollActivity", "com.vivo.fingerprint/com.vivo.fingerprint.activity.enroll.UDFpEnrollActivity", "com.vivo.sos/com.vivo.sos.sosmode.SosCountdownActivity", "com.vivo.sos/com.vivo.sos.sosmode.SosCountdownSecondaryActivity", "com.android.systemui/com.vivo.systemui.statusbar.notification.permission.activity.NotificationPermissionDialogActivity", "com.android.settings/com.android.settings.Settings$ManageAppExternalSourcesActivity", "com.iqoo.secure/com.iqoo.secure.clean.CleanSpaceTipsActivity", "com.vivo.familycare.local/.*", "com.iqoo.secure/com.iqoo.secure.timemanager.view.AppTimeControlActivity", "com.vivo.base.gallery/com.android.gallery3d.app.Gallery", "com.vivo.defaultPlayer/com.vivo.defaultPlayer.SystemVideoPlayActivity", "com.android.systemui/com.android.systemui.sensorprivacy.SensorUseStartedActivity"};
    private ContentObserver mChildrenModeObserver = new ContentObserver(sWorker) { // from class: com.vivo.common.utils.ChildrenModeHelper.1
        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange) {
            super.onChange(selfChange);
            ChildrenModeHelper.this.checkChildrenMode(ChildrenModeHelper.this.mContext);
        }
    };
    private DefaultConfigObserver mDefaultConfigObserver = new DefaultConfigObserver(PATH_DEFAULT_CONFIG);
    private ChildrenModeContentObserver mContentObserver = new ChildrenModeContentObserver(sWorker);
    private ChildrenModeFilterObserver mFilterObserver = new ChildrenModeFilterObserver(sWorker);
    private final Toast.Callback mCallback = new Toast.Callback() { // from class: com.vivo.common.utils.ChildrenModeHelper.2
        @Override // android.widget.Toast.Callback
        public void onToastHidden() {
            ChildrenModeHelper.this.mToastRef = null;
        }
    };

    static {
        sWorkerThread.start();
        sWorker = new Handler(sWorkerThread.getLooper());
        sLogEnable = SystemProperties.get("persist.sys.log.ctrl", "no").equals("yes") || Build.TYPE.equals("eng");
        CHILDREN_MODE_URI = Uri.parse("content://com.vivo.mod.child/app");
        CHILDREN_MODE_FILTERLIST_URI = Uri.parse("content://com.vivo.mod.child/filter_list");
        sInstance = null;
    }

    private ChildrenModeHelper(Context context, int type) {
        this.mType = 0;
        try {
            int userId = getCurrentUserHandle();
            try {
                this.mContext = context.createPackageContextAsUser(context.getPackageName(), 0, new UserHandle(userId));
            } catch (PackageManager.NameNotFoundException e) {
            }
        } catch (PackageManager.NameNotFoundException e2) {
        }
        VLog.d(TAG, "init type = " + type + " mContext = " + this.mContext.getUserId());
        this.mType = type;
        checkChildrenMode(this.mContext);
        registerObserverForUser(this.mContext, type);
        registerReceiverAsUser(this);
        if (type == 0) {
            VLog.d(TAG, "ChildrenModeHelper start loadData " + Thread.currentThread().getId());
            loadData(this.mContext);
        }
    }

    private void registerReceiverAsUser(final BroadcastReceiver broadcastReceiver) {
        sWorker.post(new Runnable() { // from class: com.vivo.common.utils.ChildrenModeHelper.3
            @Override // java.lang.Runnable
            public void run() {
                IntentFilter intentFilter = new IntentFilter();
                intentFilter.addAction(ChildrenModeHelper.ACTION_CHILDREN_MODE_START);
                intentFilter.addAction(ChildrenModeHelper.ACTION_CHILDREN_MODE_FULL_SCREEN_ASSERT);
                intentFilter.addAction("android.intent.action.USER_SWITCHED");
                ChildrenModeHelper.this.mContext.registerReceiverAsUser(broadcastReceiver, UserHandle.ALL, intentFilter, null, null, 2);
                IntentFilter addFilter = new IntentFilter();
                addFilter.addAction("android.intent.action.PACKAGE_ADDED");
                addFilter.addDataScheme(VivoPermissionManager.ACTION_KEY_PACKAGE);
                ChildrenModeHelper.this.mContext.registerReceiverAsUser(broadcastReceiver, UserHandle.ALL, addFilter, null, null, 2);
                VLog.d(ChildrenModeHelper.TAG, "registerReceiverAsUser thread:" + Thread.currentThread().getId());
            }
        });
    }

    private void registerObserverForUser(Context context) {
        registerObserverForUser(context, 0);
    }

    private void registerObserverForUser(final Context context, final int type) {
        sWorker.post(new Runnable() { // from class: com.vivo.common.utils.ChildrenModeHelper.4
            @Override // java.lang.Runnable
            public void run() {
                ContentResolver contentResolver = context.getContentResolver();
                contentResolver.registerContentObserver(Settings.System.getUriFor(ChildrenModeHelper.FLAG_CHILDREN_MODE_ENABLE), true, ChildrenModeHelper.this.mChildrenModeObserver, context.getUserId());
                if (type == 0) {
                    ChildrenModeHelper.this.mDefaultConfigObserver.startWatching();
                    try {
                        context.getContentResolver().registerContentObserver(ChildrenModeHelper.CHILDREN_MODE_URI, true, ChildrenModeHelper.this.mContentObserver, context.getUserId());
                        context.getContentResolver().registerContentObserver(ChildrenModeHelper.CHILDREN_MODE_FILTERLIST_URI, true, ChildrenModeHelper.this.mFilterObserver, context.getUserId());
                        ChildrenModeHelper.this.mContentObserverRegistered = true;
                        VLog.d(ChildrenModeHelper.TAG, "registerObserverForUser successfully");
                    } catch (SecurityException e) {
                        VLog.d(ChildrenModeHelper.TAG, "Failed to find com.vivo.mod.child for user,may be the app has uninstalled");
                    }
                }
            }
        });
    }

    private int getCurrentUserHandle() {
        int userId = ActivityManager.getCurrentUser();
        return userId;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkChildrenMode(Context context) {
        String enable = Settings.System.getStringForUser(context.getContentResolver(), FLAG_CHILDREN_MODE_ENABLE, context.getUserId());
        VLog.i(TAG, "checkChildrenMode :enable is " + enable);
        this.mChildrenModeEnable = Boolean.parseBoolean(enable);
        if (!this.mChildrenModeEnable) {
            this.mChildrenModeStart = false;
            this.mChildrenModeTimeout = false;
            this.mChildrenModeBadPosture = false;
        }
        VLog.i(TAG, "childrenModeEnable (checkChildrenMode) : " + this.mChildrenModeEnable);
    }

    public static ChildrenModeHelper getInstance(Context context, int type) {
        if (sInstance == null) {
            sInstance = new ChildrenModeHelper(context, type);
        }
        return sInstance;
    }

    private void loadData(final Context context) {
        sWorker.post(new Runnable() { // from class: com.vivo.common.utils.ChildrenModeHelper.5
            @Override // java.lang.Runnable
            public void run() throws Throwable {
                ChildrenModeHelper.this.loadDefaultConfigList(context);
                ChildrenModeHelper.this.loadChildrenModeWhiteListFromFile(context);
                ChildrenModeHelper.this.loadFilterlist(context);
            }
        });
    }

    public boolean isChildrenModeEnable() {
        if (this.mType == 1) {
            return this.mChildrenModeEnable;
        }
        return this.mChildrenModeEnable && this.mChildrenModeStart;
    }

    public void makeToast() {
        if (!this.mChildrenModeTimeout) {
            sWorker.post(new Runnable() { // from class: com.vivo.common.utils.ChildrenModeHelper.6
                @Override // java.lang.Runnable
                public void run() {
                    if (ChildrenModeHelper.sLogEnable) {
                        VLog.i(ChildrenModeHelper.TAG, "Tost show : fun disabled");
                    }
                    if (ChildrenModeHelper.this.mToastRef == null) {
                        ChildrenModeHelper.this.mToastRef = Toast.makeText(ChildrenModeHelper.this.mContext, 51250101, 0);
                        ChildrenModeHelper.this.mToastRef.addCallback(ChildrenModeHelper.this.mCallback);
                        ChildrenModeHelper.this.mToastRef.show();
                    }
                }
            });
        }
    }

    public boolean filter(String packageName, String className, String callingPackage) {
        boolean result;
        long startTime = System.currentTimeMillis();
        VLog.d(TAG, "filter start" + isChildrenModeEnable());
        if (!isChildrenModeEnable()) {
            return true;
        }
        if (packageName == null || className == null) {
            VLog.d(TAG, "packageName or className is null");
            return true;
        }
        if (sLogEnable) {
            VLog.d(TAG, "filter : pkgName = " + packageName + "; clsName = " + className + "; callPkg = " + callingPackage);
        }
        synchronized (this.mLock) {
            result = true;
            boolean hasBlackList = false;
            boolean hasWhiteList = false;
            if (!this.mFilterWList.isEmpty()) {
                Iterator<FilterAppInfo> it = this.mFilterWList.iterator();
                while (it.hasNext()) {
                    FilterAppInfo mFilterAppInfo = it.next();
                    if (TextUtils.equals(callingPackage, mFilterAppInfo.getCallingPackageName()) && TextUtils.equals(className, mFilterAppInfo.getClassName()) && TextUtils.equals(packageName, mFilterAppInfo.getPackageName())) {
                        hasWhiteList = true;
                    }
                }
            }
            if (!this.mFilterBList.isEmpty()) {
                Iterator<FilterAppInfo> it2 = this.mFilterBList.iterator();
                while (it2.hasNext()) {
                    FilterAppInfo mFilterAppInfo2 = it2.next();
                    if (TextUtils.equals(callingPackage, mFilterAppInfo2.getCallingPackageName()) && TextUtils.equals(className, mFilterAppInfo2.getClassName()) && TextUtils.equals(packageName, mFilterAppInfo2.getPackageName())) {
                        hasBlackList = true;
                        hasWhiteList = false;
                    }
                }
            }
            if (hasBlackList) {
                result = false;
            } else if (this.mDefaultBlackMap2.containsKey(packageName) && this.mDefaultBlackMap2.get(packageName).contains(callingPackage)) {
                result = false;
            } else if (this.mDefaultBlackMap.containsKey(packageName)) {
                ArrayList<String> clsNames = this.mDefaultBlackMap.get(packageName);
                if (clsNames == null || clsNames.contains(packageName + FLAG_ALL_CLASS) || clsNames.contains(className)) {
                    result = false;
                } else {
                    result = true;
                }
            } else if (this.mChildrenModeBlackList.contains(packageName)) {
                if (this.mChildrenModeTimeout || this.mChildrenModeBadPosture) {
                    if (sLogEnable) {
                        VLog.d(TAG, "mChildrenModeTimeout = " + this.mChildrenModeTimeout);
                        VLog.d(TAG, "mChildrenModeBadPosture = " + this.mChildrenModeBadPosture);
                    }
                    result = true;
                } else {
                    result = false;
                }
            }
            if (result) {
                if (TextUtils.equals(className, "com.android.camera.CameraActivity") && TextUtils.equals(callingPackage, CHILDRENMODE_PKG_NAME)) {
                    result = true;
                } else if (TextUtils.equals(className, "com.android.server.telecom.CallActivity") && !TextUtils.equals(callingPackage, CHILDRENMODE_PKG_NAME)) {
                    result = false;
                } else if ((TextUtils.equals(packageName, "com.android.packageinstaller") || TextUtils.equals(packageName, "com.google.android.packageinstaller")) && TextUtils.equals(callingPackage, CHILDRENMODE_PKG_NAME)) {
                    result = true;
                } else if (this.mChildrenModeWhiteList.contains(packageName)) {
                    if (this.mChildrenModeTimeout || this.mChildrenModeBadPosture) {
                        if (sLogEnable) {
                            VLog.d(TAG, "mChildrenModeTimeout = " + this.mChildrenModeTimeout);
                            VLog.d(TAG, "mChildrenModeBadPosture = " + this.mChildrenModeBadPosture);
                        }
                        result = false;
                    } else {
                        result = true;
                    }
                } else if (this.mDefaultWhiteMap2.containsKey(packageName) && this.mDefaultWhiteMap2.get(packageName).contains(callingPackage)) {
                    result = true;
                } else if (this.mDefaultWhiteMap.containsKey(packageName) && !hasWhiteList) {
                    ArrayList<String> clsNames2 = this.mDefaultWhiteMap.get(packageName);
                    if (clsNames2 == null || clsNames2.contains(packageName + FLAG_ALL_CLASS) || clsNames2.contains(className)) {
                        result = true;
                    } else {
                        result = false;
                    }
                } else if (hasWhiteList) {
                    result = true;
                } else {
                    result = false;
                }
            }
            if (!result) {
                VLog.d(TAG, "fun : " + packageName + VivoRemoteClipConstans.UNIX_SEPARATOR + className + " is disabled under children mode");
                makeToast();
            }
            if (sLogEnable) {
                VLog.d(TAG, "ChildrenMode : filter cost time : " + (System.currentTimeMillis() - startTime));
            }
        }
        return result;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:16:0x0027 A[Catch: all -> 0x0018, TRY_LEAVE, TryCatch #8 {, blocks: (B:5:0x0004, B:7:0x0011, B:16:0x0027, B:70:0x014c, B:34:0x0072, B:39:0x0092, B:37:0x0078, B:73:0x0151, B:78:0x0171, B:80:0x0175, B:76:0x0157, B:46:0x00b4, B:49:0x00ba, B:55:0x00ef, B:58:0x00f5, B:64:0x012a, B:67:0x0130, B:13:0x001c, B:18:0x002c, B:21:0x0042, B:23:0x004f, B:25:0x0055, B:27:0x005b, B:32:0x006c, B:28:0x005f, B:30:0x0067, B:44:0x009b, B:53:0x00d6, B:62:0x0111), top: B:89:0x0004, inners: #0, #1, #3, #4, #6, #7, #9 }] */
    /* JADX WARN: Removed duplicated region for block: B:96:0x002c A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void loadDefaultConfigList(android.content.Context r9) throws org.xmlpull.v1.XmlPullParserException, java.io.IOException {
        /*
            Method dump skipped, instructions count: 376
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.common.utils.ChildrenModeHelper.loadDefaultConfigList(android.content.Context):void");
    }

    private void loadFactoryDefaultConifg() {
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

    private void parserWhiteStr2(String pkg, String callingPkg) throws IllegalConfigException {
        if (pkg == null || callingPkg == null) {
            throw new IllegalConfigException("config item is : " + callingPkg);
        }
        if (this.mDefaultWhiteMap2.containsKey(pkg)) {
            ArrayList<String> callingPkgs = this.mDefaultWhiteMap2.get(pkg);
            if (callingPkgs == null) {
                callingPkgs = new ArrayList<>();
                this.mDefaultWhiteMap2.put(pkg, callingPkgs);
            }
            callingPkgs.add(callingPkg);
            return;
        }
        ArrayList<String> callingPkgs2 = new ArrayList<>();
        callingPkgs2.add(callingPkg);
        this.mDefaultWhiteMap2.put(pkg, callingPkgs2);
    }

    private void parserBlackStr(String str) throws IllegalConfigException {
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
        if (this.mDefaultBlackMap.containsKey(pkg)) {
            ArrayList<String> clsNames = this.mDefaultBlackMap.get(pkg);
            if (clsNames == null) {
                clsNames = new ArrayList<>();
                this.mDefaultBlackMap.put(pkg, clsNames);
            }
            clsNames.add(cls);
            return;
        }
        ArrayList<String> clsNames2 = new ArrayList<>();
        clsNames2.add(cls);
        this.mDefaultBlackMap.put(pkg, clsNames2);
    }

    private void parserBlackStr2(String pkg, String callingPkg) throws IllegalConfigException {
        if (pkg == null || callingPkg == null) {
            throw new IllegalConfigException("config item is : " + callingPkg);
        }
        if (this.mDefaultBlackMap2.containsKey(pkg)) {
            ArrayList<String> callingPkgs = this.mDefaultBlackMap2.get(pkg);
            if (callingPkgs == null) {
                callingPkgs = new ArrayList<>();
                this.mDefaultBlackMap2.put(pkg, callingPkgs);
            }
            callingPkgs.add(callingPkg);
            return;
        }
        ArrayList<String> callingPkgs2 = new ArrayList<>();
        callingPkgs2.add(callingPkg);
        this.mDefaultBlackMap2.put(pkg, callingPkgs2);
    }

    private String parserFilterStr(String className) throws IllegalConfigException {
        int sep = className.indexOf(47);
        if (sep < 0 || sep + 1 >= className.length()) {
            throw new IllegalConfigException("config item is : " + className);
        }
        String pkg = className.substring(0, sep);
        String cls = className.substring(sep + 1);
        if (pkg == null || cls == null) {
            throw new IllegalConfigException("config item is : " + className);
        }
        if (cls.length() > 0 && cls.charAt(0) == '.') {
            return pkg + cls;
        }
        return cls;
    }

    private void checkDefalutConfig() {
        synchronized (this.mLock) {
            try {
                for (Map.Entry<String, ArrayList<String>> entry : this.mDefaultWhiteMap.entrySet()) {
                    String pkg = entry.getKey();
                    ArrayList<String> clsNames = entry.getValue();
                    if (clsNames == null) {
                        throw new IllegalConfigException("exist illegal config item");
                    }
                    if (clsNames != null && clsNames.size() > 1 && clsNames.contains(pkg + FLAG_ALL_CLASS)) {
                        throw new IllegalConfigException("exist illegal config item");
                    }
                }
            } catch (IllegalConfigException ex) {
                VLog.e(TAG, "load Config error when check default config : ", ex);
                loadFactoryDefaultConifg();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadChildrenModeWhiteListFromFile(Context context) throws XmlPullParserException, IOException {
        String value;
        InputStream input = null;
        ArrayList<String> childrenModeWhiteListTemp = new ArrayList<>();
        try {
            File file = new File(PATH_CHILDREN_MODE_WHITE_LIST_TEMP);
            if (file.exists()) {
                input = new FileInputStream(file);
            }
        } catch (Exception ex) {
            VLog.w(TAG, "can not get com.vivo.childrenmode_children_mode_white_list_temp.xml file from system!!", ex);
            input = null;
        }
        if (input == null) {
            loadChildrenModeWhiteList(context);
            return;
        }
        try {
            try {
                try {
                    childrenModeWhiteListTemp.clear();
                    XmlPullParser pullParser = Xml.newPullParser();
                    pullParser.setInput(input, Contants.ENCODE_MODE);
                    for (int eventType = pullParser.getEventType(); eventType != 1; eventType = pullParser.next()) {
                        String name = pullParser.getName();
                        if (TAG_CHILDREN_MODE_WHITE_LIST_ITEM.equals(name) && (value = pullParser.nextText()) != null && !value.isEmpty()) {
                            childrenModeWhiteListTemp.add(value);
                        }
                    }
                    try {
                        input.close();
                    } catch (IOException e) {
                        VLog.e(TAG, "IOException : " + e);
                    }
                    if (0 == 0) {
                        synchronized (this.mLock) {
                            this.mChildrenModeWhiteList.clear();
                            this.mChildrenModeWhiteList.addAll(childrenModeWhiteListTemp);
                        }
                        return;
                    }
                } catch (IOException e2) {
                    VLog.e(TAG, "IOException : " + e2);
                    try {
                        input.close();
                    } catch (IOException e3) {
                        VLog.e(TAG, "IOException : " + e3);
                    }
                    if (1 == 0) {
                        synchronized (this.mLock) {
                            this.mChildrenModeWhiteList.clear();
                            this.mChildrenModeWhiteList.addAll(childrenModeWhiteListTemp);
                            return;
                        }
                    }
                } catch (XmlPullParserException ex2) {
                    VLog.e(TAG, "XmlPullParserException : " + ex2);
                    try {
                        input.close();
                    } catch (IOException e4) {
                        VLog.e(TAG, "IOException : " + e4);
                    }
                    if (1 == 0) {
                        synchronized (this.mLock) {
                            this.mChildrenModeWhiteList.clear();
                            this.mChildrenModeWhiteList.addAll(childrenModeWhiteListTemp);
                            return;
                        }
                    }
                }
            } catch (IllegalConfigException ex3) {
                VLog.e(TAG, "IllegalConfigException : " + ex3);
                try {
                    input.close();
                } catch (IOException e5) {
                    VLog.e(TAG, "IOException : " + e5);
                }
                if (1 == 0) {
                    synchronized (this.mLock) {
                        this.mChildrenModeWhiteList.clear();
                        this.mChildrenModeWhiteList.addAll(childrenModeWhiteListTemp);
                        return;
                    }
                }
            }
            loadChildrenModeWhiteList(context);
        } catch (Throwable th) {
            try {
                input.close();
            } catch (IOException e6) {
                VLog.e(TAG, "IOException : " + e6);
            }
            if (0 != 0) {
                loadChildrenModeWhiteList(context);
                throw th;
            }
            synchronized (this.mLock) {
                this.mChildrenModeWhiteList.clear();
                this.mChildrenModeWhiteList.addAll(childrenModeWhiteListTemp);
                throw th;
            }
        }
    }

    private void writeChildrenModeWhiteListToFile(ArrayList<String> whiteList) {
        StringBuilder contant = new StringBuilder();
        contant.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n");
        if (whiteList != null && whiteList.size() > 0) {
            Iterator<String> it = whiteList.iterator();
            while (it.hasNext()) {
                String item = it.next();
                contant.append("<");
                contant.append(TAG_CHILDREN_MODE_WHITE_LIST_ITEM);
                contant.append(">");
                contant.append(item);
                contant.append("</");
                contant.append(TAG_CHILDREN_MODE_WHITE_LIST_ITEM);
                contant.append(">\n");
            }
        }
        File file = new File(PATH_CHILDREN_MODE_WHITE_LIST_TEMP);
        FileWriter fw = null;
        try {
            try {
                try {
                    if (!file.exists()) {
                        file.createNewFile();
                    }
                    fw = new FileWriter(file, false);
                    fw.write(contant.toString());
                    fw.close();
                } catch (IOException e) {
                    VLog.w(TAG, "write children mode white item fail!!");
                    if (file.exists()) {
                        file.delete();
                    }
                    if (fw == null) {
                    } else {
                        fw.close();
                    }
                }
            } catch (Throwable th) {
                if (fw != null) {
                    try {
                        fw.close();
                    } catch (IOException e2) {
                    }
                }
                throw th;
            }
        } catch (IOException e3) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadChildrenModeWhiteList(Context context) {
        ArrayList<String> childrenModeWhiteListTemp = new ArrayList<>();
        Cursor cursor = null;
        try {
            try {
                ContentResolver cr = context.getContentResolver();
                cursor = cr.query(CHILDREN_MODE_URI, new String[]{CHILDRENMODE_PACKAGE_NAME}, "ap_indicate=?", new String[]{String.valueOf(2)}, null);
            } catch (Exception ex) {
                VLog.e(TAG, "query children mode list error : " + ex);
                if (cursor != null) {
                    try {
                        cursor.close();
                    } catch (Exception e) {
                        VLog.e(TAG, "close couser error : " + e);
                    }
                }
            }
            if (cursor == null) {
                if (cursor != null) {
                    try {
                        cursor.close();
                        return;
                    } catch (Exception e2) {
                        VLog.e(TAG, "close couser error : " + e2);
                        return;
                    }
                }
                return;
            }
            int packageNameIndex = cursor.getColumnIndexOrThrow(CHILDRENMODE_PACKAGE_NAME);
            childrenModeWhiteListTemp.clear();
            if (cursor != null && cursor.getCount() > 0) {
                cursor.moveToFirst();
                do {
                    String packageName = cursor.getString(packageNameIndex);
                    childrenModeWhiteListTemp.add(packageName);
                } while (cursor.moveToNext());
            }
            if (cursor != null) {
                try {
                    cursor.close();
                } catch (Exception e3) {
                    VLog.e(TAG, "close couser error : " + e3);
                }
            }
            synchronized (this.mLock) {
                this.mChildrenModeWhiteList.clear();
                this.mChildrenModeWhiteList.addAll(childrenModeWhiteListTemp);
            }
            writeChildrenModeWhiteListToFile(childrenModeWhiteListTemp);
        } catch (Throwable th) {
            if (cursor != null) {
                try {
                    cursor.close();
                } catch (Exception e4) {
                    VLog.e(TAG, "close couser error : " + e4);
                }
            }
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:15:0x008a A[PHI: r1
      0x008a: PHI (r1v15 ??) = (r1v23 ??), (r1v24 ??) binds: [B:7:0x0053, B:9:0x0059] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Removed duplicated region for block: B:44:0x0126  */
    /* JADX WARN: Removed duplicated region for block: B:52:0x014c A[ORIG_RETURN, RETURN] */
    /* JADX WARN: Type inference failed for: r1v0 */
    /* JADX WARN: Type inference failed for: r1v1 */
    /* JADX WARN: Type inference failed for: r1v15 */
    /* JADX WARN: Type inference failed for: r1v16 */
    /* JADX WARN: Type inference failed for: r1v18, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r1v21, types: [boolean] */
    /* JADX WARN: Type inference failed for: r1v22 */
    /* JADX WARN: Type inference failed for: r1v23 */
    /* JADX WARN: Type inference failed for: r1v24 */
    /* JADX WARN: Type inference failed for: r1v3, types: [android.database.Cursor] */
    /* JADX WARN: Type inference failed for: r1v4 */
    /* JADX WARN: Type inference failed for: r1v8 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void loadFilterlist(android.content.Context r21) throws java.lang.Throwable {
        /*
            Method dump skipped, instructions count: 367
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.common.utils.ChildrenModeHelper.loadFilterlist(android.content.Context):void");
    }

    private void buildFilterList(ArrayList<FilterAppInfo> filterWListTemp, ArrayList<FilterAppInfo> filterBListTemp, ArrayList<String> childrenModeBlackListTemp, String packageName, String className, String callingPackage, String kind) throws IllegalConfigException {
        switch (Integer.valueOf(kind).intValue()) {
            case 0:
                if (TextUtils.isEmpty(callingPackage) && TextUtils.isEmpty(className) && !childrenModeBlackListTemp.contains(packageName)) {
                    childrenModeBlackListTemp.add(packageName);
                    break;
                } else if (TextUtils.isEmpty(callingPackage) && !TextUtils.isEmpty(className)) {
                    parserBlackStr(className);
                    break;
                } else if (!TextUtils.isEmpty(callingPackage) && TextUtils.isEmpty(className)) {
                    parserBlackStr2(packageName, callingPackage);
                    break;
                } else if (!TextUtils.isEmpty(callingPackage) && !TextUtils.isEmpty(className) && !TextUtils.isEmpty(packageName)) {
                    FilterAppInfo mFilterAppInfo = new FilterAppInfo();
                    mFilterAppInfo.setCallingPackageName(callingPackage);
                    mFilterAppInfo.setClassName(parserFilterStr(className));
                    mFilterAppInfo.setPackageName(packageName);
                    filterBListTemp.add(mFilterAppInfo);
                    break;
                }
                break;
            case 1:
                if (TextUtils.isEmpty(callingPackage) && !TextUtils.isEmpty(className)) {
                    parserWhiteStr(className);
                    break;
                } else if (!TextUtils.isEmpty(callingPackage) && TextUtils.isEmpty(className)) {
                    parserWhiteStr2(packageName, callingPackage);
                    break;
                } else if (!TextUtils.isEmpty(callingPackage) && !TextUtils.isEmpty(className) && !TextUtils.isEmpty(packageName)) {
                    FilterAppInfo mFilterAppInfo2 = new FilterAppInfo();
                    mFilterAppInfo2.setCallingPackageName(callingPackage);
                    mFilterAppInfo2.setClassName(parserFilterStr(className));
                    mFilterAppInfo2.setPackageName(packageName);
                    filterWListTemp.add(mFilterAppInfo2);
                    break;
                }
                break;
        }
    }

    public void destory() {
        VLog.d(TAG, "destory");
        sWorker.post(new Runnable() { // from class: com.vivo.common.utils.ChildrenModeHelper.7
            @Override // java.lang.Runnable
            public void run() {
                if (ChildrenModeHelper.this.mDefaultConfigObserver != null) {
                    ChildrenModeHelper.this.mDefaultConfigObserver.stopWatching();
                }
                if (ChildrenModeHelper.this.mContentObserverRegistered) {
                    if (ChildrenModeHelper.this.mContentObserver != null && ChildrenModeHelper.this.mContext != null) {
                        ChildrenModeHelper.this.mContext.getContentResolver().unregisterContentObserver(ChildrenModeHelper.this.mContentObserver);
                    }
                    if (ChildrenModeHelper.this.mFilterObserver != null && ChildrenModeHelper.this.mContext != null) {
                        ChildrenModeHelper.this.mContext.getContentResolver().unregisterContentObserver(ChildrenModeHelper.this.mFilterObserver);
                    }
                    ChildrenModeHelper.this.mContentObserverRegistered = false;
                }
                try {
                    if (ChildrenModeHelper.this.mContext != null) {
                        VLog.d(ChildrenModeHelper.TAG, "destroy unregisterReceiver");
                        ChildrenModeHelper.this.mContext.unregisterReceiver(ChildrenModeHelper.this);
                    }
                } catch (Exception e) {
                    VLog.d(ChildrenModeHelper.TAG, "destory error " + e);
                }
                synchronized (ChildrenModeHelper.this.mLock) {
                    ChildrenModeHelper.this.clearCached();
                    ChildrenModeHelper.this.mDefaultWhiteMap.clear();
                    ChildrenModeHelper.this.mChildrenModeWhiteList.clear();
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearCached() {
        this.mDefaultBlackMap.clear();
        this.mChildrenModeBlackList.clear();
        this.mDefaultBlackMap2.clear();
        this.mDefaultWhiteMap2.clear();
        this.mFilterWList.clear();
        this.mFilterBList.clear();
        this.isCleared = true;
    }

    class DefaultConfigObserver extends FileObserver {
        public DefaultConfigObserver(String path) {
            super(path, BlurMaterial.COMMON_WIDGET_MATERIAL_DARK_14);
        }

        @Override // android.os.FileObserver
        public void onEvent(int event, String path) {
            if (path == null) {
            }
            switch (event) {
                case 8:
                case 256:
                    ChildrenModeHelper.sWorker.post(new Runnable() { // from class: com.vivo.common.utils.ChildrenModeHelper.DefaultConfigObserver.1
                        @Override // java.lang.Runnable
                        public void run() throws XmlPullParserException, IOException {
                            ChildrenModeHelper.this.loadDefaultConfigList(ChildrenModeHelper.this.mContext);
                        }
                    });
                    break;
            }
        }
    }

    class ChildrenModeContentObserver extends ContentObserver {
        public ChildrenModeContentObserver(Handler handler) {
            super(handler);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange) {
            super.onChange(selfChange);
            ChildrenModeHelper.this.loadChildrenModeWhiteList(ChildrenModeHelper.this.mContext);
        }
    }

    class ChildrenModeFilterObserver extends ContentObserver {
        public ChildrenModeFilterObserver(Handler handler) {
            super(handler);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange) throws Throwable {
            super.onChange(selfChange);
            VLog.i(ChildrenModeHelper.TAG, "ChildrenModeFilterObserver = start" + Thread.currentThread());
            ChildrenModeHelper.this.loadFilterlist(ChildrenModeHelper.this.mContext);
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

    @Override // android.content.BroadcastReceiver
    public void onReceive(final Context context, final Intent intent) {
        final String action = intent.getAction();
        VLog.i(TAG, "mChildrenModeStart new onReceive= " + action);
        sWorker.post(new Runnable() { // from class: com.vivo.common.utils.ChildrenModeHelper.8
            @Override // java.lang.Runnable
            public void run() throws Throwable {
                if (ChildrenModeHelper.ACTION_CHILDREN_MODE_START.equals(action)) {
                    try {
                        ChildrenModeHelper.this.mChildrenModeStart = intent.getBooleanExtra(ChildrenModeHelper.EXTRA_IS_START, false);
                        if (ChildrenModeHelper.this.mChildrenModeStart && ((ChildrenModeHelper.this.mFilterBList.isEmpty() && ChildrenModeHelper.this.mFilterWList.isEmpty()) || ChildrenModeHelper.this.isCleared)) {
                            ChildrenModeHelper.this.loadFilterlist(ChildrenModeHelper.this.mContext);
                        }
                        VLog.i(ChildrenModeHelper.TAG, "mChildrenModeStart = " + ChildrenModeHelper.this.mChildrenModeStart);
                        return;
                    } catch (Exception e) {
                        return;
                    }
                }
                if (ChildrenModeHelper.ACTION_CHILDREN_MODE_FULL_SCREEN_ASSERT.equals(action)) {
                    try {
                        ChildrenModeHelper.this.mChildrenModeTimeout = intent.getBooleanExtra(ChildrenModeHelper.EXTRA_IS_TIME_OUT, false);
                        ChildrenModeHelper.this.mChildrenModeBadPosture = intent.getBooleanExtra(ChildrenModeHelper.EXTRA_IS_BAD_POSTURE, false);
                        VLog.i(ChildrenModeHelper.TAG, "mChildrenModeTimeout = " + ChildrenModeHelper.this.mChildrenModeTimeout + "mChildrenModeBadPosture = " + ChildrenModeHelper.this.mChildrenModeBadPosture);
                        return;
                    } catch (Exception e2) {
                        return;
                    }
                }
                if ("android.intent.action.USER_SWITCHED".equals(action)) {
                    ChildrenModeHelper.this.destory();
                    ChildrenModeHelper.sInstance = null;
                    return;
                }
                if ("android.intent.action.PACKAGE_ADDED".equals(action)) {
                    Uri uri = intent.getData();
                    String packageName = null;
                    if (uri != null) {
                        packageName = uri.getSchemeSpecificPart();
                    }
                    boolean replacing = intent.getBooleanExtra("android.intent.extra.REPLACING", false);
                    VLog.d(ChildrenModeHelper.TAG, "packageName:" + packageName + " mRegistered:" + ChildrenModeHelper.this.mContentObserverRegistered + " type:" + ChildrenModeHelper.this.mType + " replacing:" + replacing);
                    if (ChildrenModeHelper.CHILDRENMODE_PKG_NAME.equals(packageName) && !replacing && ChildrenModeHelper.this.mType == 0 && !ChildrenModeHelper.this.mContentObserverRegistered) {
                        try {
                            context.getContentResolver().registerContentObserver(ChildrenModeHelper.CHILDREN_MODE_URI, true, ChildrenModeHelper.this.mContentObserver, context.getUserId());
                            context.getContentResolver().registerContentObserver(ChildrenModeHelper.CHILDREN_MODE_FILTERLIST_URI, true, ChildrenModeHelper.this.mFilterObserver, context.getUserId());
                            ChildrenModeHelper.this.mContentObserverRegistered = true;
                            VLog.d(ChildrenModeHelper.TAG, "add childrenmode, register contentobserver successfully");
                        } catch (Exception e3) {
                            VLog.d(ChildrenModeHelper.TAG, "Failed to register content observer when receive PACKAGE_ADDED");
                        }
                    }
                }
            }
        });
    }

    class FilterAppInfo {
        private String callingPackageName;
        private String className;
        private String kind;
        private String packageName;

        FilterAppInfo() {
        }

        public String getCallingPackageName() {
            return this.callingPackageName;
        }

        public void setCallingPackageName(String callingPackageName) {
            this.callingPackageName = callingPackageName;
        }

        public String getKind() {
            return this.kind;
        }

        public void setKind(String kind) {
            this.kind = kind;
        }

        public String getPackageName() {
            return this.packageName;
        }

        public void setPackageName(String packageName) {
            this.packageName = packageName;
        }

        public String getClassName() {
            return this.className;
        }

        public void setClassName(String className) {
            this.className = className;
        }

        public boolean equals(FilterAppInfo info) {
            return getPackageName().equals(info.getPackageName()) && getClassName().equals(info.getClassName()) && getCallingPackageName().equals(info.getCallingPackageName());
        }
    }
}
