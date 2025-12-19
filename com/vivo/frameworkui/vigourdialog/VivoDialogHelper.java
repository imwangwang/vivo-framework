package com.vivo.frameworkui.vigourdialog;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.ResolveInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.SystemProperties;
import android.provider.Settings;
import android.view.KeyEvent;
import android.view.WindowManager;
import com.vivo.common.utils.VLog;
import com.vivo.frameworkui.vigourdialog.IDialogService;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/* loaded from: classes.dex */
public class VivoDialogHelper {
    private static final String ACTION_INTENTION = "com.vivo.frameworkui.vigourdialog.IDialogService";
    private static final long AIDL_TIME_OUT = 4000;
    private static boolean DEBUG = false;
    private static final String SERVICE_PACKAGE_NAME = "com.vivo.frameworkui";
    private static final String TAG = "VivoDialogHelper";
    private static CountDownLatch countDownWait;
    private static boolean isBindService;
    private static int isSupportVDialog;
    private static AtomicInteger mDialogCount;
    private static IDialogService mDialogService;
    private static Handler mHandler;
    private static HandlerThread mHandlerThread;
    private static Object mLock;
    private static boolean shouldRelease;
    private boolean isResponseTimeout = false;
    private ServiceConnection mConnection = new ServiceConnection() { // from class: com.vivo.frameworkui.vigourdialog.VivoDialogHelper.1
        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName name) {
            VLog.i(VivoDialogHelper.TAG, "DialogService-onServiceDisconnected ");
            VivoDialogHelper.mDialogService = null;
            VivoDialogHelper.countDownWait = null;
            VivoDialogHelper.isBindService = false;
        }

        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName name, IBinder service) {
            VivoDialogHelper.mDialogService = IDialogService.Stub.asInterface(service);
            VLog.i(VivoDialogHelper.TAG, "DialogService-onServiceConnected is true, mDialogService = " + VivoDialogHelper.mDialogService + " isBindService:" + VivoDialogHelper.isBindService);
            if (VivoDialogHelper.countDownWait == null) {
                VivoDialogHelper.countDownWait = new CountDownLatch(1);
            }
            VivoDialogHelper.countDownWait.countDown();
        }
    };
    private Context mContext;
    private String mDialogId;
    private String mResult;

    static {
        DEBUG = SystemProperties.get("persist.sys.log.ctrl", "no").equals("yes") || Build.TYPE.equals("eng");
        isSupportVDialog = -1;
        isBindService = false;
        mDialogCount = new AtomicInteger(0);
        mLock = new Object();
    }

    public VivoDialogHelper() {
        if (mHandlerThread == null) {
            mHandlerThread = new HandlerThread("VivoDialogHandler");
            mHandlerThread.start();
            mHandler = new Handler(mHandlerThread.getLooper());
            shouldRelease = true;
        }
    }

    public void setReleaseStatus(boolean shouldRelease2) {
        shouldRelease = shouldRelease2;
    }

    private void bindService(Context context) {
        if (countDownWait == null) {
            countDownWait = new CountDownLatch(1);
        }
        this.mContext = context;
        Intent intent = new Intent();
        intent.setAction("com.vivo.frameworkui.vigourdialog.IDialogService");
        intent.setPackage(SERVICE_PACKAGE_NAME);
        VLog.i(TAG, "bind DialogService");
        try {
            boolean result = context.bindServiceAsUser(intent, this.mConnection, 1, context.getUser());
            if (!result) {
                VLog.e(TAG, "bind DialogService failed:can not bind");
                isBindService = false;
            }
        } catch (Exception e) {
            VLog.e(TAG, "bind DialogService failed: exception" + e.getMessage());
            isBindService = false;
        }
    }

    public void release() {
        VLog.i(TAG, "unbind DialogService = " + mDialogService);
        if (this.mContext != null && getDialogCount() == 0) {
            isBindService = false;
            mDialogService = null;
            countDownWait = null;
            this.mContext.unbindService(this.mConnection);
            this.mContext = null;
        }
    }

    public static boolean isSupportVDialog(Context context) {
        if (isSupportVDialog == -1) {
            isSupportVDialog = Settings.Global.getInt(context.getContentResolver(), "support_vdialog_service", 0);
        }
        return isSupportVDialog == 1;
    }

    public static boolean isSupportVDialog(Context context, boolean init) {
        boolean res = isSupportVDialog(context);
        VLog.i(TAG, "init isSupportVDialog:" + res);
        if (!res && init && enabledVDialogService(context)) {
            Settings.Global.putInt(context.getContentResolver(), "support_vdialog_service", 1);
            return true;
        }
        return res;
    }

    public static boolean enabledVDialogService(Context context) {
        try {
            Intent intent = new Intent();
            intent.setAction("com.vivo.frameworkui.vigourdialog.IDialogService");
            intent.setPackage(SERVICE_PACKAGE_NAME);
            List<ResolveInfo> resolveInfos = context.getPackageManager().queryIntentServices(intent, 1048576);
            if (resolveInfos != null) {
                for (ResolveInfo info : resolveInfos) {
                    if (info.serviceInfo != null && info.serviceInfo.enabled) {
                        VLog.i(TAG, "enabledVDialogService serviceInfo.enabled");
                        return true;
                    }
                }
                return false;
            }
            return false;
        } catch (Exception e) {
            VLog.d(TAG, "enabledVDialogService failed:" + e.getMessage());
            return false;
        }
    }

    public void bindServiceIfNeeded(Context context) {
        if (!isBindService) {
            synchronized (mLock) {
                if (!isBindService) {
                    isBindService = true;
                    bindService(context);
                }
            }
            return;
        }
        if (DEBUG) {
            VLog.i(TAG, "bind DialogService have performed before ");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkBindServerAndWait() throws InterruptedException {
        if (!isBindService) {
            VLog.e(TAG, "isBindService false");
            return;
        }
        if (mDialogService == null) {
            if (DEBUG) {
                VLog.i(TAG, "wait the DialogService connect");
            }
            try {
                countDownWait.await(AIDL_TIME_OUT, TimeUnit.MILLISECONDS);
            } catch (Exception e) {
                VLog.e(TAG, "the DialogService connect time out", e);
            }
        }
    }

    public void showBasicDialog(Context context, int themeType, String title, String positiveButton, String negativeButton, IDialogCallback callback) {
        showBasicDialog(context, themeType, title, null, positiveButton, negativeButton, callback);
    }

    public void showBasicDialog(final Context context, final int themeType, final String title, final String message, final String positiveButton, final String negativeButton, IDialogCallback callback) {
        VLog.v(TAG, "showBasicDialog--c");
        incrementDialogCount();
        final DialogCallBackWrapper callBackWrapper = new DialogCallBackWrapper(callback);
        mHandler.post(new Runnable() { // from class: com.vivo.frameworkui.vigourdialog.VivoDialogHelper.2
            @Override // java.lang.Runnable
            public void run() throws InterruptedException {
                VivoDialogHelper.this.bindServiceIfNeeded(context);
                VivoDialogHelper.this.checkBindServerAndWait();
                if (VivoDialogHelper.mDialogService != null) {
                    try {
                        if (VivoDialogHelper.this.mDialogId != null) {
                            VLog.e(VivoDialogHelper.TAG, "mDialogId is repeatedly written with values");
                        }
                        VivoDialogHelper.this.mDialogId = VivoDialogHelper.mDialogService.showBasicDialog(themeType, title, message, positiveButton, negativeButton, callBackWrapper);
                        return;
                    } catch (Exception e) {
                        VLog.e(VivoDialogHelper.TAG, "the DialogService showBasicDialog error:" + e.getMessage());
                        callBackWrapper.onResult(DialogRequestParameters.DIALOG_ID_ERROR);
                        return;
                    }
                }
                VLog.e(VivoDialogHelper.TAG, "the DialogService showBasicDialog error: mDialogService == null");
                callBackWrapper.onResult(DialogRequestParameters.DIALOG_ID_ERROR);
            }
        });
        checkRequestTimeout();
    }

    public void showCheckBoxDialog(Context context, int themeType, String title, String message, String checkBoxMessage, String positiveButton, String negativeButton, IDialogCallback callback) {
        showCheckBoxDialog(context, themeType, title, message, checkBoxMessage, false, positiveButton, negativeButton, callback);
    }

    public void showCheckBoxDialog(final Context context, final int themeType, final String title, final String message, final String checkBoxMessage, final boolean checkboxState, final String positiveButton, final String negativeButton, IDialogCallback callback) {
        VLog.v(TAG, "showCheckBoxDialog--c");
        incrementDialogCount();
        final DialogCallBackWrapper callBackWrapper = new DialogCallBackWrapper(callback);
        mHandler.post(new Runnable() { // from class: com.vivo.frameworkui.vigourdialog.VivoDialogHelper.3
            @Override // java.lang.Runnable
            public void run() throws InterruptedException {
                VivoDialogHelper.this.bindServiceIfNeeded(context);
                VivoDialogHelper.this.checkBindServerAndWait();
                if (VivoDialogHelper.mDialogService != null) {
                    try {
                        if (VivoDialogHelper.this.mDialogId != null) {
                            VLog.e(VivoDialogHelper.TAG, "mDialogId is repeatedly written with values");
                        }
                        VivoDialogHelper.this.mDialogId = VivoDialogHelper.mDialogService.showCheckBoxDialog(themeType, title, message, checkBoxMessage, checkboxState, positiveButton, negativeButton, callBackWrapper);
                        return;
                    } catch (Exception e) {
                        VLog.e(VivoDialogHelper.TAG, "the DialogService showCheckBoxDialog error:" + e.getMessage());
                        callBackWrapper.onResult(DialogRequestParameters.DIALOG_ID_ERROR);
                        return;
                    }
                }
                VLog.e(VivoDialogHelper.TAG, "the DialogService showCheckBoxDialog error: mDialogService == null");
                callBackWrapper.onResult(DialogRequestParameters.DIALOG_ID_ERROR);
            }
        });
        checkRequestTimeout();
    }

    public void showSingleChoiceDialog(final Context context, final int themeType, final String title, final String[] items, final int selectPos, final String positiveButton, final String negativeButton, IDialogCallback callback) {
        VLog.v(TAG, "showSingleChoiceDialog--c");
        incrementDialogCount();
        final DialogCallBackWrapper callBackWrapper = new DialogCallBackWrapper(callback);
        mHandler.post(new Runnable() { // from class: com.vivo.frameworkui.vigourdialog.VivoDialogHelper.4
            @Override // java.lang.Runnable
            public void run() throws InterruptedException {
                VivoDialogHelper.this.bindServiceIfNeeded(context);
                VivoDialogHelper.this.checkBindServerAndWait();
                if (VivoDialogHelper.mDialogService != null) {
                    try {
                        if (VivoDialogHelper.this.mDialogId != null) {
                            VLog.e(VivoDialogHelper.TAG, "mDialogId is repeatedly written with values");
                        }
                        VivoDialogHelper.this.mDialogId = VivoDialogHelper.mDialogService.showSingleChoiceDialog(themeType, title, items, selectPos, positiveButton, negativeButton, callBackWrapper);
                        return;
                    } catch (Exception e) {
                        VLog.e(VivoDialogHelper.TAG, "the DialogService showSingleChoiceDialog error:" + e.getMessage());
                        callBackWrapper.onResult(DialogRequestParameters.DIALOG_ID_ERROR);
                        return;
                    }
                }
                VLog.e(VivoDialogHelper.TAG, "the DialogService showSingleChoiceDialog error: mDialogService == null");
                callBackWrapper.onResult(DialogRequestParameters.DIALOG_ID_ERROR);
            }
        });
        checkRequestTimeout();
    }

    public void showMultiChoiceDialog(final Context context, final int themeType, final String title, final String[] items, final boolean[] selectState, final String positiveButton, final String negativeButton, IDialogCallback callback) {
        VLog.v(TAG, "showMultiChoiceDialog--c");
        incrementDialogCount();
        final DialogCallBackWrapper callBackWrapper = new DialogCallBackWrapper(callback);
        mHandler.post(new Runnable() { // from class: com.vivo.frameworkui.vigourdialog.VivoDialogHelper.5
            @Override // java.lang.Runnable
            public void run() throws InterruptedException {
                VivoDialogHelper.this.bindServiceIfNeeded(context);
                VivoDialogHelper.this.checkBindServerAndWait();
                if (VivoDialogHelper.mDialogService != null) {
                    try {
                        if (VivoDialogHelper.this.mDialogId != null) {
                            VLog.e(VivoDialogHelper.TAG, "mDialogId is repeatedly written with values");
                        }
                        VivoDialogHelper.this.mDialogId = VivoDialogHelper.mDialogService.showMultiChoiceDialog(themeType, title, items, selectState, positiveButton, negativeButton, callBackWrapper);
                        return;
                    } catch (Exception e) {
                        VLog.e(VivoDialogHelper.TAG, "the DialogService showMultiChoiceDialog error:" + e.getMessage());
                        callBackWrapper.onResult(DialogRequestParameters.DIALOG_ID_ERROR);
                        return;
                    }
                }
                VLog.e(VivoDialogHelper.TAG, "the DialogService showMultiChoiceDialog error: mDialogService == null");
                callBackWrapper.onResult(DialogRequestParameters.DIALOG_ID_ERROR);
            }
        });
        checkRequestTimeout();
    }

    public void showCustomDialog(final Context context, final DialogRequestParameters dialogRequestParameters, IDialogCallback callback) {
        VLog.v(TAG, "showCustomDialog--c");
        incrementDialogCount();
        final DialogCallBackWrapper callBackWrapper = new DialogCallBackWrapper(callback);
        mHandler.post(new Runnable() { // from class: com.vivo.frameworkui.vigourdialog.VivoDialogHelper.6
            @Override // java.lang.Runnable
            public void run() throws InterruptedException {
                VivoDialogHelper.this.bindServiceIfNeeded(context);
                VivoDialogHelper.this.checkBindServerAndWait();
                if (VivoDialogHelper.mDialogService != null) {
                    try {
                        if (VivoDialogHelper.this.mDialogId != null) {
                            VLog.e(VivoDialogHelper.TAG, "mDialogId is repeatedly written with values");
                        }
                        VivoDialogHelper.this.mDialogId = VivoDialogHelper.mDialogService.showCustomDialog(dialogRequestParameters, callBackWrapper);
                        return;
                    } catch (Exception e) {
                        VLog.e(VivoDialogHelper.TAG, "the DialogService showCustomDialog error:" + e.getMessage());
                        callBackWrapper.onResult(DialogRequestParameters.DIALOG_ID_ERROR);
                        return;
                    }
                }
                VLog.e(VivoDialogHelper.TAG, "the DialogService showCustomDialog error: mDialogService == null");
                callBackWrapper.onResult(DialogRequestParameters.DIALOG_ID_ERROR);
            }
        });
        checkRequestTimeout();
    }

    public void showSpecificDialog(final Context context, final int dialogType, final Bundle bundle, IDialogCallback callback) {
        VLog.v(TAG, "showSpecificDialog--c");
        incrementDialogCount();
        final DialogCallBackWrapper callBackWrapper = new DialogCallBackWrapper(callback);
        mHandler.post(new Runnable() { // from class: com.vivo.frameworkui.vigourdialog.VivoDialogHelper.7
            @Override // java.lang.Runnable
            public void run() throws InterruptedException {
                VivoDialogHelper.this.bindServiceIfNeeded(context);
                VivoDialogHelper.this.checkBindServerAndWait();
                if (VivoDialogHelper.mDialogService != null) {
                    try {
                        if (VivoDialogHelper.this.mDialogId != null) {
                            VLog.e(VivoDialogHelper.TAG, "mDialogId is repeatedly written with values");
                        }
                        VivoDialogHelper.this.mDialogId = VivoDialogHelper.mDialogService.showSpecificDialog(dialogType, bundle, callBackWrapper);
                        return;
                    } catch (Exception e) {
                        VLog.e(VivoDialogHelper.TAG, "the DialogService showCustomDialog error:" + e.getMessage());
                        callBackWrapper.onResult(DialogRequestParameters.DIALOG_ID_ERROR);
                        return;
                    }
                }
                VLog.e(VivoDialogHelper.TAG, "the DialogService showCustomDialog error: mDialogService == null");
                callBackWrapper.onResult(DialogRequestParameters.DIALOG_ID_ERROR);
            }
        });
        checkRequestTimeout();
    }

    public boolean dismissDialog() throws IllegalAccessException {
        if (!checkDialogIdValid()) {
            VLog.e(TAG, "dismissDialog error: this method should be called after Callback's onResult or DIALOG_ID_ERROR");
            return false;
        }
        if (mDialogService != null) {
            try {
                mDialogService.dismissDialog(this.mDialogId);
                return true;
            } catch (Exception e) {
                VLog.e(TAG, "the DialogService dismissDialog error:" + e.getMessage());
            }
        } else {
            VLog.e(TAG, "the DialogService dismissDialog error: mDialogService == null");
        }
        return false;
    }

    public boolean updateDialogButton(int buttonType, String buttonText) throws IllegalAccessException {
        if (!checkDialogIdValid()) {
            VLog.e(TAG, "updateDialogButton error: this method should be called after Callback's onResult or DIALOG_ID_ERROR");
            return false;
        }
        if (mDialogService != null) {
            try {
                mDialogService.updateDialogButton(this.mDialogId, buttonType, buttonText);
                return true;
            } catch (Exception e) {
                VLog.e(TAG, "the DialogService updateDialogButton error:" + e.getMessage());
            }
        } else {
            VLog.e(TAG, "the DialogService updateDialogButton error: mDialogService == null");
        }
        return false;
    }

    public boolean hideDialog() throws IllegalAccessException {
        if (!checkDialogIdValid()) {
            VLog.e(TAG, "hideDialog error: this method should be called after Callback's onResult or DIALOG_ID_ERROR");
            return false;
        }
        if (mDialogService != null) {
            try {
                mDialogService.hideDialog(this.mDialogId);
                return true;
            } catch (Exception e) {
                VLog.e(TAG, "the DialogService hideDialog error:" + e.getMessage());
            }
        } else {
            VLog.e(TAG, "the DialogService hideDialog error: mDialogService == null");
        }
        return false;
    }

    private boolean checkDialogIdValid() throws IllegalAccessException {
        if (this.mResult == null || this.mResult == DialogRequestParameters.DIALOG_ID_ERROR) {
            if (this.isResponseTimeout) {
                throw new IllegalAccessException("showing dialog is timeout");
            }
            return false;
        }
        return true;
    }

    private void checkRequestTimeout() {
        mHandler.postDelayed(new Runnable() { // from class: com.vivo.frameworkui.vigourdialog.VivoDialogHelper.8
            @Override // java.lang.Runnable
            public void run() {
                VivoDialogHelper.this.isResponseTimeout = true;
                if (VivoDialogHelper.DEBUG) {
                    VLog.d(VivoDialogHelper.TAG, "callback's onResult is timeout");
                }
            }
        }, AIDL_TIME_OUT);
    }

    public int incrementDialogCount() {
        return mDialogCount.incrementAndGet();
    }

    public int decrementDialogCount() {
        return mDialogCount.decrementAndGet();
    }

    public int getDialogCount() {
        return mDialogCount.get();
    }

    class DialogCallBackWrapper extends VivoDialogCallbackDefault {
        private IDialogCallback mCallback;

        DialogCallBackWrapper(IDialogCallback callback) {
            this.mCallback = callback;
        }

        @Override // com.vivo.frameworkui.vigourdialog.VivoDialogCallbackDefault, com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onPositiveButtonClicked() {
            VLog.v(VivoDialogHelper.TAG, "onPositiveButtonClicked");
            if (this.mCallback != null) {
                try {
                    this.mCallback.onPositiveButtonClicked();
                    return;
                } catch (Exception ex) {
                    VLog.e(VivoDialogHelper.TAG, "onPositiveButtonClicked error:" + ex.getMessage());
                    return;
                }
            }
            VLog.e(VivoDialogHelper.TAG, "onPositiveButtonClicked error: callback == null");
        }

        @Override // com.vivo.frameworkui.vigourdialog.VivoDialogCallbackDefault, com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onNegativeButtonClicked() {
            VLog.v(VivoDialogHelper.TAG, "onNegativeButtonClicked");
            if (this.mCallback != null) {
                try {
                    this.mCallback.onNegativeButtonClicked();
                    return;
                } catch (Exception ex) {
                    VLog.e(VivoDialogHelper.TAG, "onNegativeButtonClicked error:" + ex.getMessage());
                    return;
                }
            }
            VLog.e(VivoDialogHelper.TAG, "onNegativeButtonClicked error: callback == null");
        }

        @Override // com.vivo.frameworkui.vigourdialog.VivoDialogCallbackDefault, com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onNeutralButtonClicked() {
            VLog.v(VivoDialogHelper.TAG, "onNeutralButtonClicked");
            if (this.mCallback != null) {
                try {
                    this.mCallback.onNeutralButtonClicked();
                    return;
                } catch (Exception ex) {
                    VLog.e(VivoDialogHelper.TAG, "onNeutralButtonClicked error:" + ex.getMessage());
                    return;
                }
            }
            VLog.e(VivoDialogHelper.TAG, "onNeutralButtonClicked error: callback == null");
        }

        @Override // com.vivo.frameworkui.vigourdialog.VivoDialogCallbackDefault, com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onCheckBoxCheckedChange(boolean isChecked) {
            VLog.v(VivoDialogHelper.TAG, "onCheckBoxCheckedChange");
            if (this.mCallback != null) {
                try {
                    this.mCallback.onCheckBoxCheckedChange(isChecked);
                    return;
                } catch (Exception ex) {
                    VLog.e(VivoDialogHelper.TAG, "onCheckBoxCheckedChange error:" + ex.getMessage());
                    return;
                }
            }
            VLog.e(VivoDialogHelper.TAG, "onCheckBoxCheckedChange error: callback == null");
        }

        @Override // com.vivo.frameworkui.vigourdialog.VivoDialogCallbackDefault, com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onItemClicked(int pos) {
            VLog.v(VivoDialogHelper.TAG, "onItemClicked");
            if (this.mCallback != null) {
                try {
                    this.mCallback.onItemClicked(pos);
                    return;
                } catch (Exception ex) {
                    VLog.e(VivoDialogHelper.TAG, "onItemClicked error:" + ex.getMessage());
                    return;
                }
            }
            VLog.e(VivoDialogHelper.TAG, "onItemClicked error: callback == null");
        }

        @Override // com.vivo.frameworkui.vigourdialog.VivoDialogCallbackDefault, com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onSingleChoiceItemClicked(int pos) {
            VLog.v(VivoDialogHelper.TAG, "onSingleChoiceItemClicked");
            if (this.mCallback != null) {
                try {
                    this.mCallback.onSingleChoiceItemClicked(pos);
                    return;
                } catch (Exception ex) {
                    VLog.e(VivoDialogHelper.TAG, "onSingleChoiceItemClicked error:" + ex.getMessage());
                    return;
                }
            }
            VLog.e(VivoDialogHelper.TAG, "onSingleChoiceItemClicked error: callback == null");
        }

        @Override // com.vivo.frameworkui.vigourdialog.VivoDialogCallbackDefault, com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onMultiChoiceItemClicked(int pos, boolean isChecked) {
            VLog.v(VivoDialogHelper.TAG, "onMultiChoiceItemClicked");
            if (this.mCallback != null) {
                try {
                    this.mCallback.onMultiChoiceItemClicked(pos, isChecked);
                    return;
                } catch (Exception ex) {
                    VLog.e(VivoDialogHelper.TAG, "onMultiChoiceItemClicked error:" + ex.getMessage());
                    return;
                }
            }
            VLog.e(VivoDialogHelper.TAG, "onMultiChoiceItemClicked error: callback == null");
        }

        @Override // com.vivo.frameworkui.vigourdialog.VivoDialogCallbackDefault, com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onCancel() {
            VLog.v(VivoDialogHelper.TAG, "onCancel");
            if (this.mCallback != null) {
                try {
                    this.mCallback.onCancel();
                    return;
                } catch (Exception ex) {
                    VLog.e(VivoDialogHelper.TAG, "onCancel error:" + ex.getMessage());
                    return;
                }
            }
            VLog.e(VivoDialogHelper.TAG, "onCancel error: callback == null");
        }

        @Override // com.vivo.frameworkui.vigourdialog.VivoDialogCallbackDefault, com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onShow() {
            VLog.v(VivoDialogHelper.TAG, "onShow");
            if (this.mCallback != null) {
                try {
                    this.mCallback.onShow();
                    return;
                } catch (Exception ex) {
                    VLog.e(VivoDialogHelper.TAG, "onShow error:" + ex.getMessage());
                    return;
                }
            }
            VLog.e(VivoDialogHelper.TAG, "onShow error: callback == null");
        }

        @Override // com.vivo.frameworkui.vigourdialog.VivoDialogCallbackDefault, com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onDismiss() {
            VLog.v(VivoDialogHelper.TAG, "onDismiss:" + VivoDialogHelper.this.getDialogCount());
            if (VivoDialogHelper.this.decrementDialogCount() == 0 && VivoDialogHelper.shouldRelease) {
                VivoDialogHelper.this.release();
            }
            if (this.mCallback != null) {
                try {
                    this.mCallback.onDismiss();
                    return;
                } catch (Exception ex) {
                    VLog.e(VivoDialogHelper.TAG, "onDismiss error:" + ex.getMessage());
                    return;
                }
            }
            VLog.e(VivoDialogHelper.TAG, "onDismiss error: callback == null");
        }

        @Override // com.vivo.frameworkui.vigourdialog.VivoDialogCallbackDefault, com.vivo.frameworkui.vigourdialog.IDialogCallback
        public boolean onKey(int keyCode, KeyEvent event) {
            VLog.v(VivoDialogHelper.TAG, "onKey");
            if (this.mCallback != null) {
                try {
                    return this.mCallback.onKey(keyCode, event);
                } catch (Exception ex) {
                    VLog.e(VivoDialogHelper.TAG, "onKey error:" + ex.getMessage());
                    return false;
                }
            }
            VLog.e(VivoDialogHelper.TAG, "onKey error: callback == null");
            return false;
        }

        @Override // com.vivo.frameworkui.vigourdialog.VivoDialogCallbackDefault, com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onResult(String res) {
            VLog.v(VivoDialogHelper.TAG, "onResult:" + res);
            if (VivoDialogHelper.this.mResult != null) {
                VLog.e(VivoDialogHelper.TAG, "mResult is repeatedly written with values");
            }
            if (DialogRequestParameters.DIALOG_ID_ERROR.equals(res)) {
                VLog.e(VivoDialogHelper.TAG, "onResult: DIALOG_ID_ERROR:" + VivoDialogHelper.this.getDialogCount());
                if (VivoDialogHelper.this.decrementDialogCount() == 0 && VivoDialogHelper.shouldRelease) {
                    VivoDialogHelper.this.release();
                }
            }
            VivoDialogHelper.this.mResult = res;
            if (this.mCallback != null) {
                try {
                    this.mCallback.onResult(res);
                    return;
                } catch (Exception ex) {
                    VLog.e(VivoDialogHelper.TAG, "onResult error:" + ex.getMessage());
                    return;
                }
            }
            VLog.e(VivoDialogHelper.TAG, "onResult error: callback == null");
        }

        @Override // com.vivo.frameworkui.vigourdialog.VivoDialogCallbackDefault, com.vivo.frameworkui.vigourdialog.IDialogCallback
        public WindowManager.LayoutParams modifyWindowParams(WindowManager.LayoutParams attributes) {
            VLog.v(VivoDialogHelper.TAG, "modifyWindowParams");
            if (this.mCallback != null) {
                try {
                    return this.mCallback.modifyWindowParams(attributes);
                } catch (Exception ex) {
                    VLog.e(VivoDialogHelper.TAG, "modifyWindowParams error:" + ex.getMessage());
                }
            } else {
                VLog.e(VivoDialogHelper.TAG, "modifyWindowParams error: callback == null");
            }
            return attributes;
        }
    }
}
