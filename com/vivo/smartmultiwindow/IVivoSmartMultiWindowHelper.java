package com.vivo.smartmultiwindow;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.Rect;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.UserHandle;
import com.vivo.common.utils.VLog;
import com.vivo.smartmultiwindow.IVivoSmartMultiWindow;

/* loaded from: classes.dex */
public class IVivoSmartMultiWindowHelper {
    public static final int FREEFORM_COMPATIBILITY_ONE = 1;
    static final int MSG_BIND_MULTIWINDOW = 1;
    static final int MSG_UNBIND_MULTIWINDOW = 2;
    private static final String TAG = "IVivoSmartMultiWindowHelper";
    private static IVivoSmartMultiWindowHelper mIVivoSmartMultiWindowHelper;
    private static Object mLock = new Object();
    private Context mContext;
    private boolean mIsBindServer;
    private IVivoSmartMultiWindow mService = null;
    private int mTryBindNum = 0;
    private final int mTryBindMax = 5;
    private ServiceConnection mConnection = new ServiceConnection() { // from class: com.vivo.smartmultiwindow.IVivoSmartMultiWindowHelper.1
        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName name) {
            VLog.e(IVivoSmartMultiWindowHelper.TAG, "multiwindow VivoSmartMultiWindowException-onServiceDisconnected " + (name == null ? "null" : name.flattenToString()) + " , try to bind service again.");
            if (IVivoSmartMultiWindowHelper.this.mService != null) {
                IVivoSmartMultiWindowHelper.this.mService = null;
            }
            IVivoSmartMultiWindowHelper.this.mHandler.removeMessages(2);
            IVivoSmartMultiWindowHelper.this.mHandler.sendMessage(IVivoSmartMultiWindowHelper.this.mHandler.obtainMessage(2));
        }

        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName name, IBinder service) {
            VLog.d(IVivoSmartMultiWindowHelper.TAG, "multiwindow onServiceConnected is true ");
            IVivoSmartMultiWindowHelper.this.mService = IVivoSmartMultiWindow.Stub.asInterface(service);
            IVivoSmartMultiWindowHelper.this.mIsBindServer = true;
            IVivoSmartMultiWindowHelper.this.mTryBindNum = 0;
        }
    };
    final MainHandler mHandler = new MainHandler();

    public static IVivoSmartMultiWindowHelper getInstance(Context context) {
        if (mIVivoSmartMultiWindowHelper == null) {
            synchronized (mLock) {
                if (mIVivoSmartMultiWindowHelper == null) {
                    mIVivoSmartMultiWindowHelper = new IVivoSmartMultiWindowHelper(context);
                }
            }
        }
        return mIVivoSmartMultiWindowHelper;
    }

    public IVivoSmartMultiWindowHelper(Context context) {
        this.mContext = context;
    }

    public void bind() {
        Intent service = new Intent();
        service.setAction("com.vivo.smartmultiwindow.manager_smartmultiwindow_state");
        service.setPackage("com.vivo.smartmultiwindow");
        VLog.d(TAG, "multiwindow bind");
        if (this.mContext != null) {
            try {
                boolean canBind = this.mContext.bindServiceAsUser(service, this.mConnection, 1, new UserHandle(-2));
                if (!canBind) {
                    VLog.e(TAG, "multiwindow VivoSmartMultiWindowException-onServiceDisconnected can not bind");
                    return;
                }
                return;
            } catch (Exception e) {
                VLog.e(TAG, "multiwindow VivoSmartMultiWindowException-onServiceDisconnected-e = " + e);
                return;
            }
        }
        VLog.e(TAG, "multiwindow VivoSmartMultiWindowException-onServiceDisconnected-mContext is NULL.");
    }

    public void unbind() {
        VLog.d(TAG, "multiwindow unbind mIsBindServer = " + this.mIsBindServer);
        if (this.mIsBindServer) {
            this.mIsBindServer = false;
            this.mContext.unbindService(this.mConnection);
        }
    }

    @Deprecated
    public void directStartToFreeFormStack(ComponentName component, int mirrorType) {
        try {
            VLog.d(TAG, "directStartToFreeFormStack mService " + this.mService);
            if (this.mService != null) {
                this.mService.directStartToFreeFormStack(component, mirrorType);
            } else {
                this.mHandler.removeMessages(2);
                this.mHandler.sendMessage(this.mHandler.obtainMessage(2));
            }
        } catch (Exception e) {
            VLog.w(TAG, "directStartToFreeFormStack fail", e);
        }
    }

    @Deprecated
    public void showFreeformFullscreenGuide() {
        try {
            VLog.d(TAG, "multiwindow showFreeformFullscreenGuide mService " + this.mService);
            if (this.mService != null) {
                this.mService.showFreeformFullscreenGuide();
            } else {
                this.mHandler.removeMessages(2);
                this.mHandler.sendMessage(this.mHandler.obtainMessage(2));
            }
        } catch (Exception e) {
            VLog.w(TAG, "showFreeformFullscreenGuide fail", e);
        }
    }

    @Deprecated
    public void dismissFreeformFullscreenGuide() {
        try {
            VLog.d(TAG, "multiwindow dismissFreeformFullscreenGuide mService " + this.mService);
            if (this.mService != null) {
                this.mService.dismissFreeformFullscreenGuide();
            } else {
                this.mHandler.removeMessages(2);
                this.mHandler.sendMessage(this.mHandler.obtainMessage(2));
            }
        } catch (Exception e) {
            VLog.w(TAG, "dismissFreeformFullscreenGuide fail", e);
        }
    }

    @Deprecated
    public void showFreeformMinimizeGuide(Rect rect) {
        try {
            VLog.d(TAG, "multiwindow showFreeformMinimizeGuide mService " + this.mService);
            if (this.mService != null) {
                this.mService.showFreeformMinimizeGuide(rect);
            } else {
                this.mHandler.removeMessages(2);
                this.mHandler.sendMessage(this.mHandler.obtainMessage(2));
            }
        } catch (Exception e) {
            VLog.w(TAG, "showFreeformMinimizeGuide fail", e);
        }
    }

    @Deprecated
    public void dismissFreeformMinimizeGuide() {
        try {
            VLog.d(TAG, "multiwindow showFreeformMinimizeGuide mService " + this.mService);
            if (this.mService != null) {
                this.mService.dismissFreeformMinimizeGuide();
            } else {
                this.mHandler.removeMessages(2);
                this.mHandler.sendMessage(this.mHandler.obtainMessage(2));
            }
        } catch (Exception e) {
            VLog.w(TAG, "showFreeformMinimizeGuide fail", e);
        }
    }

    public void dismissFreeformDragResizeGuide() {
        try {
            VLog.d(TAG, "multiwindow dismissFreeformDragResizeGuide mService " + this.mService);
            if (this.mService != null) {
                this.mService.dismissFreeformDragResizeGuide();
            } else {
                this.mHandler.removeMessages(2);
                this.mHandler.sendMessage(this.mHandler.obtainMessage(2));
            }
        } catch (Exception e) {
            VLog.w(TAG, "dismissFreeformDragResizeGuide fail", e);
        }
    }

    public void showFreeformDragResizeGuide(int taskId, boolean playAnim) {
        try {
            VLog.d(TAG, "multiwindow showFreeformDragResizeGuide mService " + this.mService);
            if (this.mService != null) {
                this.mService.showFreeformDragResizeGuide(taskId, playAnim);
            } else {
                this.mHandler.removeMessages(2);
                this.mHandler.sendMessage(this.mHandler.obtainMessage(2));
            }
        } catch (Exception e) {
            VLog.w(TAG, "freeformTaskRect fail", e);
        }
    }

    @Deprecated
    public boolean isSupportVivoFreeform(String pkg) {
        try {
            if (this.mService != null) {
                boolean result = this.mService.isSupportVivoFreeform(pkg);
                VLog.d(TAG, "pkg support freeform result:" + result + " pkg:" + pkg);
                return result;
            }
            return false;
        } catch (Exception e) {
            VLog.w(TAG, "isSupportVivoFreeform fail", e);
            return false;
        }
    }

    public void notifyMiniFreeformEnterDeleteArea(int status, int miniFreeFromDeleteGuideCount, int touchState, int windowType) {
        try {
            VLog.d(TAG, "multiwindow notifyMiniFreeformEnterDeleteArea mService " + this.mService);
            if (this.mService != null) {
                this.mService.notifyMiniFreeformEnterDeleteArea(status, miniFreeFromDeleteGuideCount, touchState, windowType);
            } else {
                this.mHandler.removeMessages(2);
                this.mHandler.sendMessage(this.mHandler.obtainMessage(2));
            }
        } catch (Exception e) {
            VLog.w(TAG, "notifyMiniFreeformEnterDeleteArea fail", e);
        }
    }

    public void showMiniFreeformGuideIfNeed(Rect rect) {
        try {
            VLog.d(TAG, "multiwindow showMiniFreeformGuideIfNeed mService " + this.mService);
            if (this.mService != null) {
                this.mService.showMiniFreeformGuideIfNeed(rect);
            } else {
                this.mHandler.removeMessages(2);
                this.mHandler.sendMessage(this.mHandler.obtainMessage(2));
            }
        } catch (Exception e) {
            VLog.w(TAG, "showMiniFreeformGuideIfNeed fail", e);
        }
    }

    public void dismissMiniFreeformGuide() {
        try {
            VLog.d(TAG, "multiwindow dismissMiniFreeformGuide mService " + this.mService);
            if (this.mService != null) {
                this.mService.dismissMiniFreeformGuide();
            } else {
                this.mHandler.removeMessages(2);
                this.mHandler.sendMessage(this.mHandler.obtainMessage(2));
            }
        } catch (Exception e) {
            VLog.w(TAG, "dismissMiniFreeformGuide fail", e);
        }
    }

    public void notifyShowCompatibilityToast(int showToast, String pkg) {
        try {
            if (this.mService != null) {
                this.mService.notifyShowCompatibilityToast(showToast, pkg);
            } else {
                this.mHandler.removeMessages(2);
                this.mHandler.sendMessage(this.mHandler.obtainMessage(2));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void showHighPowerConsumptionTip(String pkg) {
        try {
            VLog.d(TAG, "multiwindow showHighPowerConsumptionTip mService " + this.mService);
            if (this.mService != null) {
                this.mService.showHighPowerConsumptionTip(pkg);
            } else {
                this.mHandler.removeMessages(2);
                this.mHandler.sendMessage(this.mHandler.obtainMessage(2));
            }
        } catch (Exception e) {
            VLog.w(TAG, "showHighPowerConsumptionTip fail", e);
        }
    }

    public void showLimitGameFreeformTip() {
        try {
            VLog.d(TAG, "multiwindow showLimitGameFreeformTip mService " + this.mService);
            if (this.mService != null) {
                this.mService.showLimitGameFreeformTip();
            } else {
                this.mHandler.removeMessages(2);
                this.mHandler.sendMessage(this.mHandler.obtainMessage(2));
            }
        } catch (Exception e) {
            VLog.w(TAG, "showLimitGameFreeformTip fail", e);
        }
    }

    final class MainHandler extends Handler {
        MainHandler() {
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    if (!IVivoSmartMultiWindowHelper.this.mIsBindServer && IVivoSmartMultiWindowHelper.this.mTryBindNum < 5) {
                        IVivoSmartMultiWindowHelper.this.bind();
                        IVivoSmartMultiWindowHelper.this.mTryBindNum++;
                        IVivoSmartMultiWindowHelper.this.mHandler.removeMessages(1);
                        Message bindMsg = IVivoSmartMultiWindowHelper.this.mHandler.obtainMessage(1, 0, 0, null);
                        IVivoSmartMultiWindowHelper.this.mHandler.sendMessageDelayed(bindMsg, 2000L);
                        break;
                    } else if (!IVivoSmartMultiWindowHelper.this.mIsBindServer && IVivoSmartMultiWindowHelper.this.mTryBindNum >= 5) {
                        VLog.e(IVivoSmartMultiWindowHelper.TAG, "multiwindow failed to protect multiwindow app!");
                        IVivoSmartMultiWindowHelper.this.mHandler.removeMessages(1);
                        break;
                    } else if (IVivoSmartMultiWindowHelper.this.mIsBindServer) {
                        IVivoSmartMultiWindowHelper.this.mHandler.removeMessages(1);
                        break;
                    }
                    break;
                case 2:
                    IVivoSmartMultiWindowHelper.this.unbind();
                    IVivoSmartMultiWindowHelper.this.mIsBindServer = false;
                    IVivoSmartMultiWindowHelper.this.mTryBindNum = 0;
                    IVivoSmartMultiWindowHelper.this.mHandler.removeMessages(1);
                    Message bindMsg2 = IVivoSmartMultiWindowHelper.this.mHandler.obtainMessage(1, 0, 0, null);
                    IVivoSmartMultiWindowHelper.this.mHandler.sendMessageDelayed(bindMsg2, 100L);
                    break;
            }
        }
    }
}
