package com.vivo.framework.wifiview;

import android.app.Activity;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.res.Resources;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.util.FtFeature;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.TextView;
import com.vivo.aod.Constants;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.common.utils.VLog;
import com.vivo.fingerprint.FingerprintConstants;
import com.vivo.framework.wifiview.VivoWifiViewUtil;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import org.json.JSONException;
import org.json.JSONObject;
import vivo.common.AbsVivoWifiViewManager;
import vivo.content.res.VivoThemeZipFile;

/* loaded from: classes.dex */
public class VivoWifiViewManager extends AbsVivoWifiViewManager {
    public static final int ADD_STALL_REASON = 1;
    public static final int DEL_STALL_REASON = 2;
    public static final int MSG_ACTIVITY_CHANGED = 3;
    public static final int MSG_ADD_DOUYIN_DOUBLEBALL = 5;
    public static final int MSG_ADD_DOUYIN_TWINKLE = 6;
    public static final int MSG_ADD_HUYA_CONTROL_SLOW = 16;
    public static final int MSG_ADD_KUAISHOU_CONTROL_TWINKLE = 12;
    public static final int MSG_ADD_LIVE_DOUBLEBALL = 7;
    public static final int MSG_ADD_PDD_CONTROL_PULLDOWN_REFRESH = 17;
    public static final int MSG_ADD_TOUTIAO_HARDLOADING_BOTTOM = 32;
    public static final int MSG_ADD_TOUTIAO_HARDLOADING_MID = 20;
    public static final int MSG_ADD_TOUTIAO_PULLDOWNLOADING = 9;
    public static final int MSG_ADD_TXMEET_CONTROL_NETBAD_TOP = 18;
    public static final int MSG_ADD_TXSHIPIN_DETAIL_LOADING = 22;
    public static final int MSG_ADD_TXSHIPIN_PLAYWAIT = 19;
    public static final int MSG_ADD_WX_FRIENDZONE_VIDEO_CIRCLE = 33;
    public static final int MSG_ADD_WX_SENDMSGWAIT = 8;
    public static final int MSG_ADD_WX_VIDEO_CIRCLE = 37;
    public static final int MSG_ADD_WX_VIDEO_TWINKLE = 35;
    public static final int MSG_ADD_XHS_CONTROL_REFRESH = 15;
    public static final int MSG_ADD_XHS_CONTROL_TWINKLE = 14;
    public static final int MSG_ATTACH_WINDOW = 1;
    public static final int MSG_DEL_DOUYIN_CONTROL_NETBAD = 10;
    public static final int MSG_DEL_DOUYIN_DOUBLEBALL = 25;
    public static final int MSG_DEL_DOUYIN_TWINKLE = 26;
    public static final int MSG_DEL_KUAISHOU_CONTROL_TWINKLE = 28;
    public static final int MSG_DEL_LIVE_DOUBLEBALL = 27;
    public static final int MSG_DEL_TOUTIAO_CONTROL_HARDLOADING_BOTTOM = 21;
    public static final int MSG_DEL_TOUTIAO_PULLDOWNLOADING = 30;
    public static final int MSG_DEL_TXMEET_CONTROL_NETBAD_M = 4;
    public static final int MSG_DEL_TXMEET_CONTROL_NETBAD_TOP = 29;
    public static final int MSG_DEL_TXMEET_CONTROL_NETNOSTABLE = 23;
    public static final int MSG_DEL_WX_CONTROL_CALL_NETPOOR = 13;
    public static final int MSG_DEL_WX_CONTROL_CHAT_NETNOTAVAILABLE = 11;
    public static final int MSG_DEL_WX_FRIENDZONE_VIDEO_CIRCLE = 34;
    public static final int MSG_DEL_WX_VIDEO_CIRCLE = 38;
    public static final int MSG_DEL_WX_VIDEO_TWINKLE = 36;
    public static final int MSG_DETACH_WINDOW = 31;
    public static final int MSG_GETLOC_COMPLETED = 24;
    public static final int MSG_SET_VISIBILITY = 2;
    public static final String TAG = "VivoWifiViewManager";
    public static final boolean WIFIDBG = false;
    private static volatile VivoWifiViewManager sInstance = null;
    private static WifiManager mWifiManager = null;
    public static boolean APP_MATCH = false;
    public static boolean PRODUCT_MATCH = false;
    public static boolean ACTIVITY_MATCH = false;
    public static int TIMEOUT = 2000;
    public static int TIMEOUT_3S = 3000;
    public static int DEL_TIMEOUT_10S = DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS;
    public static int DEL_TIMEOUT_15S = 15000;
    public static int APP_START_INVALID_TIMEOUT = 5000;
    public static int mControlType = 0;
    private Context mAppContext = null;
    private HandlerThread mHandlerThread = null;
    private WorkerHandler mWorkerHandler = null;
    private String mPkgName = "";
    private String mTargetActivityName = "";
    private String mAliasActivityName = "";
    private long mAppInitTime = 0;
    private long mActivityResumeTime = 0;
    private String mViewInfoForTXShipin = "";
    public final String FEATURE_VIVOWIFIVIEW = "vivo.software.wifiview";
    public final String ENABLED = Constants.Key.ENABLED;
    private ArrayList<String> mActivityList = null;
    private ArrayList<String> mAppList = null;

    private VivoWifiViewManager() {
        if (initFeature()) {
            initAppList();
            initActivityList();
            PRODUCT_MATCH = true;
        }
    }

    public static VivoWifiViewManager getInstance() {
        if (sInstance == null) {
            synchronized (VivoWifiViewManager.class) {
                if (sInstance == null) {
                    sInstance = new VivoWifiViewManager();
                }
            }
        }
        return sInstance;
    }

    private boolean initFeature() {
        if (FtFeature.isFeatureSupport("vivo.software.wifiview") && "true".equals(FtFeature.getFeatureAttribute("vivo.software.wifiview", Constants.Key.ENABLED, "false"))) {
            return true;
        }
        return false;
    }

    private WifiManager getWifiManager() {
        if (mWifiManager == null) {
            mWifiManager = (WifiManager) this.mAppContext.getSystemService("wifi");
        }
        return mWifiManager;
    }

    public void init(Context context) {
        this.mAppContext = context;
        this.mPkgName = context.getOpPackageName();
        if (this.mAppList != null && this.mAppList.contains(this.mPkgName)) {
            this.mHandlerThread = new HandlerThread("VivoWifiViewHandlerThread");
            this.mHandlerThread.start();
            this.mWorkerHandler = new WorkerHandler(this.mHandlerThread.getLooper());
            initResString();
            this.mAppInitTime = System.currentTimeMillis();
            APP_MATCH = true;
            return;
        }
        APP_MATCH = false;
    }

    public void onActivityResume(Activity a) {
        this.mAliasActivityName = a.getComponentName().getClassName();
        ActivityInfo activityInfo = a.getActivityInfo();
        if (activityInfo != null) {
            this.mTargetActivityName = activityInfo.targetActivity;
        }
        if (this.mTargetActivityName == null || this.mTargetActivityName.equals("")) {
            this.mTargetActivityName = this.mAliasActivityName;
        }
        if (this.mActivityList != null && this.mAliasActivityName != null && !this.mAliasActivityName.equals("") && this.mActivityList.contains(this.mAliasActivityName)) {
            ACTIVITY_MATCH = true;
        } else {
            ACTIVITY_MATCH = false;
        }
        this.mActivityResumeTime = System.currentTimeMillis();
        if (APP_MATCH && this.mWorkerHandler != null) {
            this.mWorkerHandler.sendEmptyMessage(3);
        }
    }

    public void onActivityPause(String a) {
        if (this.mAliasActivityName != null && !this.mAliasActivityName.equals("") && this.mAliasActivityName.equals(a)) {
            this.mAliasActivityName = "";
        }
        if (APP_MATCH && this.mWorkerHandler != null) {
            this.mWorkerHandler.sendEmptyMessage(3);
        }
    }

    private void initResString() {
        if (this.mAppContext == null) {
            return;
        }
        if (this.mPkgName.equals(VivoWifiViewUtil.DOUYIN.PKG_DOUYIN)) {
            if (VivoWifiViewUtil.DOUYIN.errNet.equals("")) {
                VivoWifiViewUtil.DOUYIN.errNet = this.mAppContext.getResources().getString(51249501);
                VivoWifiViewUtil.DOUYIN.refreshNet = this.mAppContext.getResources().getString(51249264);
                return;
            }
            return;
        }
        if (this.mPkgName.equals(VivoWifiViewUtil.WEIXIN.PKG_WEIXIN)) {
            if (VivoWifiViewUtil.WEIXIN.poorNet.equals("")) {
                VivoWifiViewUtil.WEIXIN.poorNet = this.mAppContext.getResources().getString(51249724);
                VivoWifiViewUtil.WEIXIN.unableNet = this.mAppContext.getResources().getString(51249925);
                VivoWifiViewUtil.WEIXIN.unavailableNet = this.mAppContext.getResources().getString(51249926);
                return;
            }
            return;
        }
        if (this.mPkgName.equals(VivoWifiViewUtil.JINRITOUTIAO.PKG_JINRITOUTIAO)) {
            if (VivoWifiViewUtil.JINRITOUTIAO.hardLoading.equals("")) {
                VivoWifiViewUtil.JINRITOUTIAO.hardLoading = this.mAppContext.getResources().getString(51249922);
            }
        } else if (this.mPkgName.equals(VivoWifiViewUtil.TXMEET.PKG_TENGXUNFUIYI) && VivoWifiViewUtil.TXMEET.netstatepoor.equals("")) {
            VivoWifiViewUtil.TXMEET.netstatepoor = this.mAppContext.getResources().getString(51249924);
            VivoWifiViewUtil.TXMEET.netnostable = this.mAppContext.getResources().getString(51249923);
        }
    }

    public void setVisibility(int visibility, String controlactivity, View view) {
        if (controlactivity != null && this.mActivityList != null && this.mActivityList.contains(controlactivity) && this.mWorkerHandler != null && view != null) {
            VIEWINFO viewinfo = new VIEWINFO(visibility, controlactivity, view);
            this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(2, viewinfo), 30L);
        }
    }

    public void onAttachedToWindow(int attach, String controlactivity, View view) {
        if (controlactivity != null && this.mActivityList != null && this.mActivityList.contains(controlactivity) && this.mWorkerHandler != null && view != null) {
            VIEWINFO viewinfo = new VIEWINFO(attach);
            viewinfo.controlActivity = controlactivity;
            viewinfo.view = view;
            this.mWorkerHandler.sendMessage(this.mWorkerHandler.obtainMessage(1, viewinfo));
        }
    }

    public void onDetachedFromWindow(int attach, String controlactivity, View view) {
        if (controlactivity != null && this.mActivityList != null && this.mActivityList.contains(controlactivity) && this.mWorkerHandler != null && view != null) {
            VIEWINFO viewinfo = new VIEWINFO(attach);
            viewinfo.controlActivity = controlactivity;
            viewinfo.view = view;
            this.mWorkerHandler.sendMessage(this.mWorkerHandler.obtainMessage(31, viewinfo));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:45:0x00d7  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void handleToastChanged(com.vivo.framework.wifiview.VivoWifiViewManager.VIEWINFO r6) throws org.json.JSONException, java.lang.IllegalAccessException, java.lang.NoSuchMethodException, java.lang.SecurityException, java.lang.IllegalArgumentException, java.lang.reflect.InvocationTargetException {
        /*
            Method dump skipped, instructions count: 300
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.framework.wifiview.VivoWifiViewManager.handleToastChanged(com.vivo.framework.wifiview.VivoWifiViewManager$VIEWINFO):void");
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:34:0x0068  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void handleVisibilityChanged(int r3, int r4, int[] r5, com.vivo.framework.wifiview.VivoWifiViewManager.VIEWINFO r6) throws org.json.JSONException, java.lang.IllegalAccessException, java.lang.NoSuchMethodException, java.lang.SecurityException, java.lang.IllegalArgumentException, java.lang.reflect.InvocationTargetException {
        /*
            r2 = this;
            if (r4 != 0) goto L3
            return
        L3:
            java.lang.String r0 = r2.mPkgName
            int r1 = r0.hashCode()
            switch(r1) {
                case -1031558479: goto L5e;
                case -973170826: goto L54;
                case -895188853: goto L4a;
                case -191341086: goto L40;
                case -69877540: goto L36;
                case 195266379: goto L2c;
                case 313184810: goto L22;
                case 1380298910: goto L17;
                case 1659293491: goto Ld;
                default: goto Lc;
            }
        Lc:
            goto L68
        Ld:
            java.lang.String r1 = "com.smile.gifmaker"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto Lc
            r0 = 5
            goto L69
        L17:
            java.lang.String r1 = "com.tencent.wemeet.app"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto Lc
            r0 = 8
            goto L69
        L22:
            java.lang.String r1 = "com.ss.android.ugc.aweme"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto Lc
            r0 = 0
            goto L69
        L2c:
            java.lang.String r1 = "com.ss.android.article.news"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto Lc
            r0 = 2
            goto L69
        L36:
            java.lang.String r1 = "com.xunmeng.pinduoduo"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto Lc
            r0 = 7
            goto L69
        L40:
            java.lang.String r1 = "com.tencent.qqlive"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto Lc
            r0 = 3
            goto L69
        L4a:
            java.lang.String r1 = "com.duowan.kiwi"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto Lc
            r0 = 6
            goto L69
        L54:
            java.lang.String r1 = "com.tencent.mm"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto Lc
            r0 = 1
            goto L69
        L5e:
            java.lang.String r1 = "com.xingin.xhs"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto Lc
            r0 = 4
            goto L69
        L68:
            r0 = -1
        L69:
            switch(r0) {
                case 0: goto L8d;
                case 1: goto L89;
                case 2: goto L85;
                case 3: goto L81;
                case 4: goto L7d;
                case 5: goto L79;
                case 6: goto L75;
                case 7: goto L71;
                case 8: goto L6d;
                default: goto L6c;
            }
        L6c:
            goto L91
        L6d:
            r2.handleVisibilityChangedForTXMeet(r4, r3, r5, r6)
            goto L91
        L71:
            r2.handleVisibilityChangedForPinduoduo(r4, r3, r5, r6)
            goto L91
        L75:
            r2.handleVisibilityChangedForHuya(r4, r3, r5, r6)
            goto L91
        L79:
            r2.handleVisibilityChangedForKuaishou(r4, r3, r5, r6)
            goto L91
        L7d:
            r2.handleVisibilityChangedForXiaohongshu(r4, r3, r5, r6)
            goto L91
        L81:
            r2.handleVisibilityChangedForTXShipin(r4, r3, r5, r6)
            goto L91
        L85:
            r2.handleVisibilityChangedForToutiao(r4, r3, r5, r6)
            goto L91
        L89:
            r2.handleVisibilityChangedForWeixin(r4, r3, r5, r6)
            goto L91
        L8d:
            r2.handleVisibilityChangedForDouyin(r4, r3, r5, r6)
        L91:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.framework.wifiview.VivoWifiViewManager.handleVisibilityChanged(int, int, int[], com.vivo.framework.wifiview.VivoWifiViewManager$VIEWINFO):void");
    }

    private void handleVisibilityChangedForDouyin(int controlType, int visibility, int[] loc, VIEWINFO viewinfo) throws JSONException, IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (controlType == 2) {
            switch (visibility) {
                case 0:
                    if (isLocValid(visibility, loc)) {
                        if (loc[0] / loc[2] < 0.7d || loc[1] / loc[3] > 0.1d) {
                            long timeout = TIMEOUT;
                            if (System.currentTimeMillis() - this.mActivityResumeTime <= APP_START_INVALID_TIMEOUT) {
                                timeout = APP_START_INVALID_TIMEOUT;
                            }
                            if (this.mWorkerHandler != null) {
                                this.mWorkerHandler.removeMessages(25);
                                this.mWorkerHandler.removeMessages(5);
                                this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(5, viewinfo), timeout);
                                this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(25), DEL_TIMEOUT_15S);
                                break;
                            }
                        }
                    }
                    break;
                case 4:
                case 8:
                    if (isLocValid(visibility, loc, controlType) && this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(5);
                        this.mWorkerHandler.removeMessages(25);
                        this.mWorkerHandler.sendMessage(this.mWorkerHandler.obtainMessage(25, viewinfo));
                        break;
                    }
                    break;
            }
        }
        if (controlType == 1) {
            switch (visibility) {
                case 0:
                    if (isLocValid(visibility, loc) && this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(26);
                        this.mWorkerHandler.removeMessages(6);
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(6, viewinfo), TIMEOUT);
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(26), DEL_TIMEOUT_15S);
                        break;
                    }
                    break;
                case 4:
                case 8:
                    if (isLocValid(visibility, loc) && this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(6);
                        this.mWorkerHandler.removeMessages(26);
                        this.mWorkerHandler.sendMessage(this.mWorkerHandler.obtainMessage(26, viewinfo));
                        break;
                    }
                    break;
            }
        }
        if (controlType == 4) {
            switch (visibility) {
                case 0:
                    if (isLocValid(visibility, loc) && this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(7);
                        this.mWorkerHandler.removeMessages(27);
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(7, viewinfo), TIMEOUT);
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(27), DEL_TIMEOUT_15S);
                        break;
                    }
                    break;
                case 4:
                case 8:
                    if (isLocValid(visibility, loc)) {
                        if (this.mWorkerHandler != null) {
                            this.mWorkerHandler.removeMessages(7);
                            this.mWorkerHandler.removeMessages(27);
                        }
                        updateControlType(2, 4, viewinfo);
                        break;
                    }
                    break;
            }
        }
        if (controlType == 8) {
            switch (visibility) {
                case 0:
                    updateControlType(1, 8, viewinfo);
                    if (this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(10);
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(10), DEL_TIMEOUT_10S);
                        break;
                    }
                    break;
                case 4:
                case 8:
                    if (this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(10);
                        this.mWorkerHandler.sendMessage(this.mWorkerHandler.obtainMessage(10));
                        break;
                    }
                    break;
            }
        }
    }

    private void handleVisibilityChangedForWeixin(int controlType, int visibility, int[] loc, VIEWINFO viewinfo) throws JSONException, IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (controlType == 4) {
            switch (visibility) {
                case 0:
                    if (this.mWorkerHandler != null) {
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(8, viewinfo), TIMEOUT);
                        break;
                    }
                    break;
                case 4:
                case 8:
                    if (this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(8);
                    }
                    updateControlType(2, 4, viewinfo);
                    break;
            }
        }
        if (controlType == 1) {
            switch (visibility) {
                case 0:
                    updateControlType(1, 1, viewinfo);
                    if (this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(13);
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(13), DEL_TIMEOUT_10S);
                        break;
                    }
                    break;
                case 4:
                case 8:
                    if (this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(13);
                        this.mWorkerHandler.sendMessage(this.mWorkerHandler.obtainMessage(13));
                        break;
                    }
                    break;
            }
        }
        if (controlType == 2) {
            switch (visibility) {
                case 0:
                    updateControlType(1, 2, viewinfo);
                    if (this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(11);
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(11), DEL_TIMEOUT_10S);
                        break;
                    }
                    break;
                case 4:
                case 8:
                    if (this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(11);
                        this.mWorkerHandler.sendMessage(this.mWorkerHandler.obtainMessage(11));
                        break;
                    }
                    break;
            }
        }
        if (controlType == 8) {
            switch (visibility) {
                case 0:
                    if (isLocValid(visibility, loc) && this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(34);
                        this.mWorkerHandler.removeMessages(33);
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(33, viewinfo), TIMEOUT);
                        break;
                    }
                    break;
                case 4:
                case 8:
                    if (isLocValid(visibility, loc) && this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(34);
                        this.mWorkerHandler.removeMessages(33);
                        this.mWorkerHandler.sendMessage(this.mWorkerHandler.obtainMessage(34, viewinfo));
                        break;
                    }
                    break;
            }
        }
        if (controlType == 16) {
            switch (visibility) {
                case 0:
                    if (isLocValid(visibility, loc, controlType) && this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(38);
                        this.mWorkerHandler.removeMessages(37);
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(37, viewinfo), TIMEOUT);
                        break;
                    }
                    break;
                case 4:
                case 8:
                    if (isLocValid(visibility, loc, controlType) && this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(38);
                        this.mWorkerHandler.removeMessages(37);
                        this.mWorkerHandler.sendMessage(this.mWorkerHandler.obtainMessage(38, viewinfo));
                        break;
                    }
                    break;
            }
        }
        if (controlType == 32) {
            switch (visibility) {
                case 0:
                    if (isLocValid(visibility, loc) && this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(36);
                        this.mWorkerHandler.removeMessages(35);
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(35, viewinfo), TIMEOUT);
                        break;
                    }
                    break;
                case 4:
                case 8:
                    if (isLocValid(visibility, loc) && this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(36);
                        this.mWorkerHandler.removeMessages(35);
                        this.mWorkerHandler.sendMessage(this.mWorkerHandler.obtainMessage(36, viewinfo));
                        break;
                    }
                    break;
            }
        }
    }

    private void handleVisibilityChangedForToutiao(int controlType, int visibility, int[] loc, VIEWINFO viewinfo) throws JSONException, IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (controlType == 1) {
            switch (visibility) {
                case 0:
                    if (isLocValid(visibility, loc) && this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(9);
                        this.mWorkerHandler.removeMessages(30);
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(9, viewinfo), TIMEOUT);
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(30, viewinfo), DEL_TIMEOUT_15S);
                        break;
                    }
                    break;
                case 4:
                case 8:
                    if (isLocValid(visibility, loc)) {
                        if (this.mWorkerHandler != null) {
                            this.mWorkerHandler.removeMessages(30);
                            this.mWorkerHandler.removeMessages(9);
                        }
                        updateControlType(2, 1, viewinfo);
                        break;
                    }
                    break;
            }
        }
        if (controlType == 2) {
            switch (visibility) {
                case 0:
                    if (isLocValid(visibility, loc) && this.mWorkerHandler != null) {
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(20, viewinfo), TIMEOUT);
                        break;
                    }
                    break;
                case 4:
                case 8:
                    if (isLocValid(visibility, loc)) {
                        if (this.mWorkerHandler != null) {
                            this.mWorkerHandler.removeMessages(20);
                        }
                        updateControlType(2, 2, viewinfo);
                        break;
                    }
                    break;
            }
        }
        if (controlType == 4) {
            switch (visibility) {
                case 0:
                    updateControlType(1, 4, viewinfo);
                    if (this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(21);
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(21), DEL_TIMEOUT_10S);
                        break;
                    }
                    break;
                case 4:
                case 8:
                    if (this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(21);
                        this.mWorkerHandler.sendMessage(this.mWorkerHandler.obtainMessage(21));
                        break;
                    }
                    break;
            }
        }
    }

    private void handleVisibilityChangedForTXShipin(int controlType, int visibility, int[] loc, VIEWINFO viewinfo) throws JSONException, IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (controlType == 1) {
            switch (visibility) {
                case 0:
                    if (isLocValid(visibility, loc) && this.mWorkerHandler != null) {
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(19, viewinfo), TIMEOUT);
                        break;
                    }
                    break;
                case 4:
                case 8:
                    if (isLocValid(visibility, loc)) {
                        if (this.mWorkerHandler != null) {
                            this.mWorkerHandler.removeMessages(19);
                        }
                        updateControlType(2, 1, viewinfo);
                        break;
                    }
                    break;
            }
        }
        if (controlType == 2) {
            switch (visibility) {
                case 0:
                    if (isLocValid(visibility, loc) && this.mWorkerHandler != null) {
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(22, viewinfo), TIMEOUT);
                        break;
                    }
                    break;
                case 4:
                case 8:
                    if (isLocValid(visibility, loc)) {
                        if (this.mWorkerHandler != null) {
                            this.mWorkerHandler.removeMessages(22);
                        }
                        updateControlType(2, 2, viewinfo);
                        break;
                    }
                    break;
            }
        }
    }

    private void handleVisibilityChangedForXiaohongshu(int controlType, int visibility, int[] loc, VIEWINFO viewinfo) throws JSONException, IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (controlType == 1) {
            switch (visibility) {
                case 0:
                    if (isLocValid(visibility, loc) && this.mWorkerHandler != null) {
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(15, viewinfo), TIMEOUT);
                        break;
                    }
                    break;
                case 4:
                case 8:
                    if (isLocValid(visibility, loc)) {
                        if (this.mWorkerHandler != null) {
                            this.mWorkerHandler.removeMessages(15);
                        }
                        updateControlType(2, 1, viewinfo);
                        break;
                    }
                    break;
            }
        }
        if (controlType == 2) {
            switch (visibility) {
                case 0:
                    if (isLocValid(visibility, loc) && this.mWorkerHandler != null) {
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(14, viewinfo), TIMEOUT);
                        break;
                    }
                    break;
                case 4:
                case 8:
                    if (isLocValid(visibility, loc)) {
                        if (this.mWorkerHandler != null) {
                            this.mWorkerHandler.removeMessages(14);
                        }
                        updateControlType(2, 2, viewinfo);
                        break;
                    }
                    break;
            }
        }
    }

    private void handleVisibilityChangedForHuya(int controlType, int visibility, int[] loc, VIEWINFO viewinfo) throws JSONException, IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (controlType == 1) {
            switch (visibility) {
                case 0:
                    if (isLocValid(visibility, loc) && this.mWorkerHandler != null) {
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(16, viewinfo), TIMEOUT);
                        break;
                    }
                    break;
                case 4:
                case 8:
                    if (isLocValid(visibility, loc)) {
                        if (this.mWorkerHandler != null) {
                            this.mWorkerHandler.removeMessages(16);
                        }
                        updateControlType(2, 1, viewinfo);
                        break;
                    }
                    break;
            }
        }
    }

    private void handleVisibilityChangedForKuaishou(int controlType, int visibility, int[] loc, VIEWINFO viewinfo) throws JSONException, IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (controlType == 1) {
            switch (visibility) {
                case 0:
                    if (isLocValid(visibility, loc) && this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(12);
                        this.mWorkerHandler.removeMessages(28);
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(12, viewinfo), TIMEOUT);
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(28), DEL_TIMEOUT_15S);
                        break;
                    }
                    break;
                case 4:
                case 8:
                    if (isLocValid(visibility, loc)) {
                        if (this.mWorkerHandler != null) {
                            this.mWorkerHandler.removeMessages(12);
                            this.mWorkerHandler.removeMessages(28);
                        }
                        updateControlType(2, 1, viewinfo);
                        break;
                    }
                    break;
            }
        }
    }

    private void handleVisibilityChangedForPinduoduo(int controlType, int visibility, int[] loc, VIEWINFO viewinfo) throws JSONException, IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (controlType == 1) {
            switch (visibility) {
                case 0:
                    if (isLocValid(visibility, loc) && this.mWorkerHandler != null) {
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(17, viewinfo), TIMEOUT);
                        break;
                    }
                    break;
                case 4:
                case 8:
                    if (isLocValid(visibility, loc)) {
                        if (this.mWorkerHandler != null) {
                            this.mWorkerHandler.removeMessages(17);
                        }
                        updateControlType(2, 1, viewinfo);
                        break;
                    }
                    break;
            }
        }
    }

    private void handleVisibilityChangedForTXMeet(int controlType, int visibility, int[] loc, VIEWINFO viewinfo) throws JSONException, IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (controlType == 1) {
            switch (visibility) {
                case 0:
                    if (this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(18);
                        this.mWorkerHandler.removeMessages(29);
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(18, viewinfo), TIMEOUT);
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(29), DEL_TIMEOUT_15S);
                        break;
                    }
                    break;
                case 4:
                case 8:
                    if (this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(18);
                        this.mWorkerHandler.removeMessages(29);
                    }
                    updateControlType(2, 1, viewinfo);
                    break;
            }
        }
        if (controlType == 2) {
            switch (visibility) {
                case 0:
                    updateControlType(1, 2, viewinfo);
                    if (this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(23);
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(23), DEL_TIMEOUT_10S);
                        break;
                    }
                    break;
                case 4:
                case 8:
                    if (this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(23);
                        this.mWorkerHandler.sendMessage(this.mWorkerHandler.obtainMessage(23));
                        break;
                    }
                    break;
            }
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:52:0x00a4  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private int getToastType(android.view.View r7) {
        /*
            r6 = this;
            r0 = 0
            if (r7 == 0) goto Lbd
            java.lang.Class r1 = r7.getClass()
            if (r1 != 0) goto Lb
            goto Lbd
        Lb:
            java.lang.Class r1 = r7.getClass()
            java.lang.String r1 = r1.getName()
            if (r1 == 0) goto Lbc
            java.lang.String r2 = ""
            boolean r3 = r1.equals(r2)
            if (r3 == 0) goto L1f
            goto Lbc
        L1f:
            android.view.ViewParent r3 = r7.getParent()
            if (r3 == 0) goto Lbb
            java.lang.Class r4 = r3.getClass()
            if (r4 != 0) goto L2d
            goto Lbb
        L2d:
            java.lang.Class r4 = r3.getClass()
            java.lang.String r4 = r4.getName()
            if (r4 == 0) goto Lba
            boolean r2 = r4.equals(r2)
            if (r2 == 0) goto L3f
            goto Lba
        L3f:
            java.lang.String r2 = r6.mPkgName
            int r5 = r2.hashCode()
            switch(r5) {
                case -1031558479: goto L9a;
                case -973170826: goto L90;
                case -895188853: goto L86;
                case -191341086: goto L7c;
                case -69877540: goto L72;
                case 195266379: goto L68;
                case 313184810: goto L5e;
                case 1380298910: goto L53;
                case 1659293491: goto L49;
                default: goto L48;
            }
        L48:
            goto La4
        L49:
            java.lang.String r5 = "com.smile.gifmaker"
            boolean r2 = r2.equals(r5)
            if (r2 == 0) goto L48
            r2 = 5
            goto La5
        L53:
            java.lang.String r5 = "com.tencent.wemeet.app"
            boolean r2 = r2.equals(r5)
            if (r2 == 0) goto L48
            r2 = 8
            goto La5
        L5e:
            java.lang.String r5 = "com.ss.android.ugc.aweme"
            boolean r2 = r2.equals(r5)
            if (r2 == 0) goto L48
            r2 = r0
            goto La5
        L68:
            java.lang.String r5 = "com.ss.android.article.news"
            boolean r2 = r2.equals(r5)
            if (r2 == 0) goto L48
            r2 = 2
            goto La5
        L72:
            java.lang.String r5 = "com.xunmeng.pinduoduo"
            boolean r2 = r2.equals(r5)
            if (r2 == 0) goto L48
            r2 = 7
            goto La5
        L7c:
            java.lang.String r5 = "com.tencent.qqlive"
            boolean r2 = r2.equals(r5)
            if (r2 == 0) goto L48
            r2 = 3
            goto La5
        L86:
            java.lang.String r5 = "com.duowan.kiwi"
            boolean r2 = r2.equals(r5)
            if (r2 == 0) goto L48
            r2 = 6
            goto La5
        L90:
            java.lang.String r5 = "com.tencent.mm"
            boolean r2 = r2.equals(r5)
            if (r2 == 0) goto L48
            r2 = 1
            goto La5
        L9a:
            java.lang.String r5 = "com.xingin.xhs"
            boolean r2 = r2.equals(r5)
            if (r2 == 0) goto L48
            r2 = 4
            goto La5
        La4:
            r2 = -1
        La5:
            switch(r2) {
                case 0: goto Lb9;
                case 1: goto Lb8;
                case 2: goto Lb3;
                case 3: goto Lb2;
                case 4: goto Lb1;
                case 5: goto Lb0;
                case 6: goto Laf;
                case 7: goto Lae;
                case 8: goto La9;
                default: goto La8;
            }
        La8:
            return r0
        La9:
            int r0 = r6.getToastTypeForTXMeet(r7, r1, r4)
            return r0
        Lae:
            return r0
        Laf:
            return r0
        Lb0:
            return r0
        Lb1:
            return r0
        Lb2:
            return r0
        Lb3:
            int r0 = r6.getToastTypeForTouTiao(r7, r1, r4)
            return r0
        Lb8:
            return r0
        Lb9:
            return r0
        Lba:
            return r0
        Lbb:
            return r0
        Lbc:
            return r0
        Lbd:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.framework.wifiview.VivoWifiViewManager.getToastType(android.view.View):int");
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:52:0x00a4  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public int getControlType(int r7, android.view.View r8) {
        /*
            r6 = this;
            r0 = 0
            if (r8 == 0) goto Ld9
            java.lang.Class r1 = r8.getClass()
            if (r1 != 0) goto Lb
            goto Ld9
        Lb:
            java.lang.Class r1 = r8.getClass()
            java.lang.String r1 = r1.getName()
            if (r1 == 0) goto Ld8
            java.lang.String r2 = ""
            boolean r3 = r1.equals(r2)
            if (r3 == 0) goto L1f
            goto Ld8
        L1f:
            android.view.ViewParent r3 = r8.getParent()
            if (r3 == 0) goto Ld7
            java.lang.Class r4 = r3.getClass()
            if (r4 != 0) goto L2d
            goto Ld7
        L2d:
            java.lang.Class r4 = r3.getClass()
            java.lang.String r4 = r4.getName()
            if (r4 == 0) goto Ld6
            boolean r2 = r4.equals(r2)
            if (r2 == 0) goto L3f
            goto Ld6
        L3f:
            java.lang.String r2 = r6.mPkgName
            int r5 = r2.hashCode()
            switch(r5) {
                case -1031558479: goto L9a;
                case -973170826: goto L90;
                case -895188853: goto L86;
                case -191341086: goto L7c;
                case -69877540: goto L72;
                case 195266379: goto L68;
                case 313184810: goto L5e;
                case 1380298910: goto L53;
                case 1659293491: goto L49;
                default: goto L48;
            }
        L48:
            goto La4
        L49:
            java.lang.String r5 = "com.smile.gifmaker"
            boolean r2 = r2.equals(r5)
            if (r2 == 0) goto L48
            r2 = 5
            goto La5
        L53:
            java.lang.String r5 = "com.tencent.wemeet.app"
            boolean r2 = r2.equals(r5)
            if (r2 == 0) goto L48
            r2 = 8
            goto La5
        L5e:
            java.lang.String r5 = "com.ss.android.ugc.aweme"
            boolean r2 = r2.equals(r5)
            if (r2 == 0) goto L48
            r2 = r0
            goto La5
        L68:
            java.lang.String r5 = "com.ss.android.article.news"
            boolean r2 = r2.equals(r5)
            if (r2 == 0) goto L48
            r2 = 2
            goto La5
        L72:
            java.lang.String r5 = "com.xunmeng.pinduoduo"
            boolean r2 = r2.equals(r5)
            if (r2 == 0) goto L48
            r2 = 7
            goto La5
        L7c:
            java.lang.String r5 = "com.tencent.qqlive"
            boolean r2 = r2.equals(r5)
            if (r2 == 0) goto L48
            r2 = 3
            goto La5
        L86:
            java.lang.String r5 = "com.duowan.kiwi"
            boolean r2 = r2.equals(r5)
            if (r2 == 0) goto L48
            r2 = 6
            goto La5
        L90:
            java.lang.String r5 = "com.tencent.mm"
            boolean r2 = r2.equals(r5)
            if (r2 == 0) goto L48
            r2 = 1
            goto La5
        L9a:
            java.lang.String r5 = "com.xingin.xhs"
            boolean r2 = r2.equals(r5)
            if (r2 == 0) goto L48
            r2 = 4
            goto La5
        La4:
            r2 = -1
        La5:
            switch(r2) {
                case 0: goto Ld1;
                case 1: goto Lcc;
                case 2: goto Lc7;
                case 3: goto Lc2;
                case 4: goto Lbd;
                case 5: goto Lb8;
                case 6: goto Lb3;
                case 7: goto Lae;
                case 8: goto La9;
                default: goto La8;
            }
        La8:
            return r0
        La9:
            int r0 = r6.getControlTypeForTXMeet(r8, r1, r4)
            return r0
        Lae:
            int r0 = r6.getControlTypeForPinduoduo(r1, r4)
            return r0
        Lb3:
            int r0 = r6.getControlTypeForHuya(r1)
            return r0
        Lb8:
            int r0 = r6.getControlTypeForKuaishou(r1, r4)
            return r0
        Lbd:
            int r0 = r6.getControlTypeForXiaohongshu(r1, r4)
            return r0
        Lc2:
            int r0 = r6.getControlTypeForTXShipin(r7, r8, r1, r4)
            return r0
        Lc7:
            int r0 = r6.getControlTypeForToutiao(r8, r1, r4)
            return r0
        Lcc:
            int r0 = r6.getControlTypeForWeixin(r8, r1, r4)
            return r0
        Ld1:
            int r0 = r6.getControlTypeForDouyin(r8, r1, r4)
            return r0
        Ld6:
            return r0
        Ld7:
            return r0
        Ld8:
            return r0
        Ld9:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.framework.wifiview.VivoWifiViewManager.getControlType(int, android.view.View):int");
    }

    private int getControlTypeForDouyin(View view, String classname, String parentName) {
        if (classname.contains(VivoWifiViewUtil.DOUYIN.VIEW_SV_WHITELINE_SIMPLE)) {
            return 1;
        }
        if (classname.contains(VivoWifiViewUtil.DOUYIN.VIEW_LIVE_DOUBLEBALL_SIMPLE)) {
            return 4;
        }
        if (classname.contains(VivoWifiViewUtil.DOUYIN.VIEW_SV_DOUBLEBALL)) {
            return 2;
        }
        if (classname.contains(VivoWifiViewUtil.DOUYIN.VIEW_DY_TEXTTIP_SIMPLE) || (classname.equals(VivoWifiViewUtil.COMMONAPP.LAYOUT_LINEAR) && parentName.equals(VivoWifiViewUtil.DOUYIN.VIEW_TIP_CHECK_PARENT))) {
            int type = traverseViewTree(view);
            if (type == 8) {
                return 8;
            }
            return 0;
        }
        return 0;
    }

    private int getControlTypeForWeixin(View view, String classname, String parentName) {
        TextView textView;
        TextView textView2;
        if (classname.equals(VivoWifiViewUtil.WEIXIN.VIEW_SENDMSGWAIT) && getIdForApp(view).equals(VivoWifiViewUtil.WEIXIN.VIEWID_WEIXIIN_SENDMSG_WAIT)) {
            return 4;
        }
        if (classname.equals(VivoWifiViewUtil.WEIXIN.VIEW_SENDMSGWAIT) && parentName.equals(VivoWifiViewUtil.WEIXIN.VIEW_WEIXIN_FRIENDZONE_VIDEO)) {
            return 8;
        }
        if (classname.equals(VivoWifiViewUtil.COMMONAPP.LAYOUT_LINEAR) && parentName.equals(VivoWifiViewUtil.WEIXIN.VIEW_VIDEO_CIRCLE_1)) {
            return 16;
        }
        if (classname.contains(VivoWifiViewUtil.COMMONAPP.VIEW_VIEW) && parentName.equals(VivoWifiViewUtil.WEIXIN.VIEW_VIDEO_TWINKLE)) {
            return 32;
        }
        if (classname.equals(VivoWifiViewUtil.COMMONAPP.VIEW_TEXTVIEW) && parentName.equals(VivoWifiViewUtil.COMMONAPP.LAYOUT_RELATIVE) && (textView2 = (TextView) view) != null && textView2.getText() != null && textView2.getText().toString().contains(VivoWifiViewUtil.WEIXIN.poorNet)) {
            return 1;
        }
        if (classname.contains(VivoWifiViewUtil.COMMONAPP.VIEW_TEXTVIEW) && parentName.equals(VivoWifiViewUtil.COMMONAPP.LAYOUT_LINEAR) && (textView = (TextView) view) != null && textView.getText() != null) {
            if (textView.getText().toString().contains(VivoWifiViewUtil.WEIXIN.unableNet) || textView.getText().toString().contains(VivoWifiViewUtil.WEIXIN.unavailableNet)) {
                return 2;
            }
            return 0;
        }
        return 0;
    }

    private int getControlTypeForToutiao(View view, String classname, String parentName) {
        TextView textView;
        TextView textView2;
        if (parentName.equals(VivoWifiViewUtil.COMMONAPP.LAYOUT_FRAME) && classname.equals(VivoWifiViewUtil.JINRITOUTIAO.VIEW_TOUTIAO_PULLDOWNLOADING)) {
            return 1;
        }
        if (classname.equals(VivoWifiViewUtil.COMMONAPP.VIEW_TEXTVIEW) && parentName.equals(VivoWifiViewUtil.JINRITOUTIAO.VIEW_TOUTIAO_HARDLOADING) && (textView2 = (TextView) view) != null && textView2.getText() != null && textView2.getText().toString().contains(VivoWifiViewUtil.JINRITOUTIAO.hardLoading)) {
            return 2;
        }
        if (classname.equals(VivoWifiViewUtil.COMMONAPP.VIEW_APPCOMPAT_TEXTVIEW) && parentName.equals(VivoWifiViewUtil.JINRITOUTIAO.VIEW_TOUTIAO_HARDLOADING_BTM) && (textView = (TextView) view) != null && textView.getText() != null && textView.getText().toString().contains(VivoWifiViewUtil.JINRITOUTIAO.hardLoading)) {
            return 4;
        }
        return 0;
    }

    private int getControlTypeForTXShipin(int visibility, View view, String classname, String parentName) {
        if (visibility == 0 && classname.equals(VivoWifiViewUtil.TXSHIPIN.VIEW_TXSHIPIN_VIDEOPLAY_SLOW_SHOW) && parentName.equals(VivoWifiViewUtil.TXSHIPIN.LAYOUT_TXSHIPIN_VIDEOPLAY_SLOW)) {
            this.mViewInfoForTXShipin = view.getParent().toString();
            return 1;
        }
        if ((visibility == 4 || visibility == 8) && classname.equals(VivoWifiViewUtil.TXSHIPIN.LAYOUT_TXSHIPIN_VIDEOPLAY_SLOW) && parentName.equals(VivoWifiViewUtil.TXSHIPIN.LAYOUT_TXSHIPIN_VIDEOPLAY_SLOW_MISS) && this.mViewInfoForTXShipin != null && !this.mViewInfoForTXShipin.equals("") && this.mViewInfoForTXShipin.equals(view.toString())) {
            this.mViewInfoForTXShipin = "";
            return 1;
        }
        if (classname.equals(VivoWifiViewUtil.TXSHIPIN.VIEW_DETAIL_LOADING) && parentName.equals(VivoWifiViewUtil.COMMONAPP.LAYOUT_FRAME)) {
            return 2;
        }
        return 0;
    }

    private int getControlTypeForXiaohongshu(String classname, String parentName) {
        String[] splitret;
        if (classname.equals(VivoWifiViewUtil.XIAOHONGSHU.VIEW_XHS_REFRESH)) {
            return 1;
        }
        return (classname.endsWith(VivoWifiViewUtil.XIAOHONGSHU.VIEW_XHS_TWINKLE) && parentName.equals(VivoWifiViewUtil.XIAOHONGSHU.VIEW_XHS_TWINKLE_PARENT) && (splitret = classname.split(".")) != null && splitret.length == 2) ? 2 : 0;
    }

    private int getControlTypeForKuaishou(String classname, String parentName) {
        if (classname.equals(VivoWifiViewUtil.KUAISHOU.VIEW_KUAISHOU_TWINKLE) && parentName.equals(VivoWifiViewUtil.KUAISHOU.VIEW_KUAISHOU_TWINKLE_PARENT)) {
            return 1;
        }
        return 0;
    }

    private int getControlTypeForHuya(String classname) {
        if (classname.equals(VivoWifiViewUtil.HUYA.VIEW_HUYA_LIVE_SLOW)) {
            return 1;
        }
        return 0;
    }

    private int getControlTypeForPinduoduo(String classname, String parentName) {
        if (classname.equals(VivoWifiViewUtil.PINDUODUO.VIEW_PDD_PULLDOWN_REFRESH) && parentName.equals(VivoWifiViewUtil.PINDUODUO.VIEW_PDD_PULLDOWN_REFRESH_PARENT)) {
            return 1;
        }
        return 0;
    }

    private int getControlTypeForTXMeet(View view, String classname, String parentName) {
        if (classname.equals(VivoWifiViewUtil.TXMEET.VIEW_NETWORKTIP) && parentName.equals(VivoWifiViewUtil.TXMEET.VIEW_MEETING)) {
            int type = traverseViewTree(view);
            if (type == 1) {
                return 1;
            }
        }
        if (classname.equals(VivoWifiViewUtil.COMMONAPP.LAYOUT_RELATIVE) && parentName.equals(VivoWifiViewUtil.TXMEET.VIEW_NETWORK_NOSTABLE)) {
            int type2 = traverseViewTree(view);
            if (type2 == 2) {
                return 2;
            }
            return 0;
        }
        return 0;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:27:0x003a A[RETURN] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private boolean isLocValid(int r6, int[] r7) {
        /*
            r5 = this;
            r0 = 3
            r1 = 2
            r2 = 0
            r3 = 1
            switch(r6) {
                case 0: goto L25;
                case 4: goto L8;
                case 8: goto L8;
                default: goto L7;
            }
        L7:
            goto L3a
        L8:
            r4 = r7[r2]
            if (r4 != 0) goto L10
            r4 = r7[r3]
            if (r4 == 0) goto L3a
        L10:
            r4 = r7[r2]
            if (r4 < 0) goto L3a
            r4 = r7[r3]
            if (r4 < 0) goto L3a
            r4 = r7[r2]
            r1 = r7[r1]
            if (r4 > r1) goto L3a
            r1 = r7[r3]
            r0 = r7[r0]
            if (r1 > r0) goto L3a
            return r3
        L25:
            r4 = r7[r2]
            if (r4 < 0) goto L3a
            r4 = r7[r3]
            if (r4 < 0) goto L3a
            r4 = r7[r2]
            r1 = r7[r1]
            if (r4 > r1) goto L3a
            r1 = r7[r3]
            r0 = r7[r0]
            if (r1 > r0) goto L3a
            return r3
        L3a:
            return r2
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.framework.wifiview.VivoWifiViewManager.isLocValid(int, int[]):boolean");
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:50:0x006c A[RETURN] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private boolean isLocValid(int r6, int[] r7, int r8) {
        /*
            r5 = this;
            r0 = 3
            r1 = 2
            r2 = 0
            r3 = 1
            switch(r6) {
                case 0: goto L57;
                case 4: goto L8;
                case 8: goto L8;
                default: goto L7;
            }
        L7:
            goto L6c
        L8:
            if (r8 != r1) goto L1f
            r4 = r7[r2]
            if (r4 < 0) goto L6c
            r4 = r7[r3]
            if (r4 < 0) goto L6c
            r4 = r7[r2]
            r1 = r7[r1]
            if (r4 > r1) goto L6c
            r1 = r7[r3]
            r0 = r7[r0]
            if (r1 > r0) goto L6c
            return r3
        L1f:
            r4 = 16
            if (r8 != r4) goto L3a
            r0 = r7[r2]
            if (r0 != 0) goto L2b
            r0 = r7[r3]
            if (r0 == 0) goto L6c
        L2b:
            r0 = r7[r2]
            if (r0 < 0) goto L6c
            r0 = r7[r3]
            if (r0 < 0) goto L6c
            r0 = r7[r2]
            r1 = r7[r1]
            if (r0 > r1) goto L6c
            return r3
        L3a:
            r4 = r7[r2]
            if (r4 != 0) goto L42
            r4 = r7[r3]
            if (r4 == 0) goto L6c
        L42:
            r4 = r7[r2]
            if (r4 < 0) goto L6c
            r4 = r7[r3]
            if (r4 < 0) goto L6c
            r4 = r7[r2]
            r1 = r7[r1]
            if (r4 > r1) goto L6c
            r1 = r7[r3]
            r0 = r7[r0]
            if (r1 > r0) goto L6c
            return r3
        L57:
            r4 = r7[r2]
            if (r4 < 0) goto L6c
            r4 = r7[r3]
            if (r4 < 0) goto L6c
            r4 = r7[r2]
            r1 = r7[r1]
            if (r4 > r1) goto L6c
            r1 = r7[r3]
            r0 = r7[r0]
            if (r1 > r0) goto L6c
            return r3
        L6c:
            return r2
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.framework.wifiview.VivoWifiViewManager.isLocValid(int, int[], int):boolean");
    }

    private class WorkerHandler extends Handler {
        WorkerHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws JSONException, IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
            switch (msg.what) {
                case 1:
                    VIEWINFO toastViewInfo = (VIEWINFO) msg.obj;
                    VivoWifiViewManager.this.handleToastChanged(toastViewInfo);
                    break;
                case 2:
                    final VIEWINFO viewinfo = (VIEWINFO) msg.obj;
                    final View view = viewinfo.view;
                    final int controlType = VivoWifiViewManager.this.getControlType(viewinfo.visibility, view);
                    if (controlType != 0) {
                        StringBuffer sb = new StringBuffer();
                        sb.append("getControlType:").append(viewinfo.visibility).append(" ");
                        sb.append(VivoWifiViewUtil.convertControlType2String(VivoWifiViewManager.this.mPkgName, controlType)).append(" ");
                        if (view != null) {
                            sb.append(view.toString());
                        } else {
                            sb.append("null");
                        }
                        sb.append(" ");
                        ViewParent viewParent = view.getParent();
                        if (viewParent != null) {
                            sb.append(viewParent.toString());
                        } else {
                            sb.append("null");
                        }
                        VLog.d(VivoWifiViewManager.TAG, sb.toString());
                    }
                    if (controlType != 0) {
                        view.post(new Runnable() { // from class: com.vivo.framework.wifiview.VivoWifiViewManager.WorkerHandler.1
                            @Override // java.lang.Runnable
                            public void run() {
                                VIEWINFO viewinfo1 = VivoWifiViewManager.this.new VIEWINFO(viewinfo);
                                viewinfo1.controlType = controlType;
                                viewinfo1.aliasActivity = VivoWifiViewManager.this.mAliasActivityName;
                                viewinfo1.targetActivity = VivoWifiViewManager.this.mTargetActivityName;
                                int[] location = view.getLocationOnScreen();
                                int[] loc = {location[0], location[1], view.getResources().getDisplayMetrics().widthPixels, view.getResources().getDisplayMetrics().heightPixels};
                                viewinfo1.loc = loc;
                                if (VivoWifiViewManager.this.mWorkerHandler != null) {
                                    VivoWifiViewManager.this.mWorkerHandler.sendMessage(VivoWifiViewManager.this.mWorkerHandler.obtainMessage(24, viewinfo1));
                                }
                            }
                        });
                        break;
                    }
                    break;
                case 3:
                    VivoWifiViewManager.this.updateControlType(2, Integer.MAX_VALUE, null);
                    break;
                case 4:
                    VivoWifiViewManager.this.updateControlType(2, 4, (VIEWINFO) msg.obj);
                    break;
                case 5:
                    VivoWifiViewManager.this.updateControlType(1, 2, (VIEWINFO) msg.obj);
                    break;
                case 6:
                    VivoWifiViewManager.this.updateControlType(1, 1, (VIEWINFO) msg.obj);
                    break;
                case 7:
                    VivoWifiViewManager.this.updateControlType(1, 4, (VIEWINFO) msg.obj);
                    break;
                case 8:
                    VivoWifiViewManager.this.updateControlType(1, 4, (VIEWINFO) msg.obj);
                    break;
                case 9:
                    VivoWifiViewManager.this.updateControlType(1, 1, (VIEWINFO) msg.obj);
                    break;
                case 10:
                    VivoWifiViewManager.this.updateControlType(2, 8, (VIEWINFO) msg.obj);
                    break;
                case 11:
                    VivoWifiViewManager.this.updateControlType(2, 2, (VIEWINFO) msg.obj);
                    break;
                case 12:
                    VivoWifiViewManager.this.updateControlType(1, 1, (VIEWINFO) msg.obj);
                    break;
                case 13:
                    VivoWifiViewManager.this.updateControlType(2, 1, (VIEWINFO) msg.obj);
                    break;
                case 14:
                    VivoWifiViewManager.this.updateControlType(1, 2, (VIEWINFO) msg.obj);
                    break;
                case 15:
                    VivoWifiViewManager.this.updateControlType(1, 1, (VIEWINFO) msg.obj);
                    break;
                case 16:
                    VivoWifiViewManager.this.updateControlType(1, 1, (VIEWINFO) msg.obj);
                    break;
                case 17:
                    VivoWifiViewManager.this.updateControlType(1, 1, (VIEWINFO) msg.obj);
                    break;
                case 18:
                    VivoWifiViewManager.this.updateControlType(1, 1, (VIEWINFO) msg.obj);
                    break;
                case 19:
                    VivoWifiViewManager.this.updateControlType(1, 1, (VIEWINFO) msg.obj);
                    break;
                case 20:
                    VivoWifiViewManager.this.updateControlType(1, 2, (VIEWINFO) msg.obj);
                    break;
                case 21:
                    VivoWifiViewManager.this.updateControlType(2, 4, (VIEWINFO) msg.obj);
                    break;
                case 22:
                    VivoWifiViewManager.this.updateControlType(1, 2, (VIEWINFO) msg.obj);
                    break;
                case 23:
                    VivoWifiViewManager.this.updateControlType(2, 2, (VIEWINFO) msg.obj);
                    break;
                case 24:
                    VIEWINFO viewinfo1 = (VIEWINFO) msg.obj;
                    if (viewinfo1 != null && viewinfo1.loc != null && viewinfo1.loc.length == 4) {
                        VLog.d(VivoWifiViewManager.TAG, "handleVisibilityChanged:" + viewinfo1.visibility + " " + VivoWifiViewUtil.convertControlType2String(VivoWifiViewManager.this.mPkgName, viewinfo1.controlType) + " " + Arrays.toString(viewinfo1.loc));
                        VivoWifiViewManager.this.handleVisibilityChanged(viewinfo1.visibility, viewinfo1.controlType, viewinfo1.loc, viewinfo1);
                        break;
                    }
                    break;
                case 25:
                    VivoWifiViewManager.this.updateControlType(2, 2, (VIEWINFO) msg.obj);
                    break;
                case 26:
                    VivoWifiViewManager.this.updateControlType(2, 1, (VIEWINFO) msg.obj);
                    break;
                case 27:
                    VivoWifiViewManager.this.updateControlType(2, 4, (VIEWINFO) msg.obj);
                    break;
                case 28:
                    VivoWifiViewManager.this.updateControlType(2, 1, (VIEWINFO) msg.obj);
                    break;
                case 29:
                    VivoWifiViewManager.this.updateControlType(2, 1, (VIEWINFO) msg.obj);
                    break;
                case 30:
                    VivoWifiViewManager.this.updateControlType(2, 1, (VIEWINFO) msg.obj);
                    break;
                case 31:
                    VIEWINFO detoastViewInfo = (VIEWINFO) msg.obj;
                    VivoWifiViewManager.this.handleToastChanged(detoastViewInfo);
                    break;
                case 32:
                    VivoWifiViewManager.this.updateControlType(1, 4, (VIEWINFO) msg.obj);
                    VivoWifiViewManager.this.mWorkerHandler.sendMessageDelayed(VivoWifiViewManager.this.mWorkerHandler.obtainMessage(21), VivoWifiViewManager.DEL_TIMEOUT_10S);
                    break;
                case 33:
                    VivoWifiViewManager.this.updateControlType(1, 8, (VIEWINFO) msg.obj);
                    VivoWifiViewManager.this.mWorkerHandler.sendMessageDelayed(VivoWifiViewManager.this.mWorkerHandler.obtainMessage(34), VivoWifiViewManager.DEL_TIMEOUT_10S);
                    break;
                case 34:
                    VivoWifiViewManager.this.updateControlType(2, 8, (VIEWINFO) msg.obj);
                    break;
                case 35:
                    VivoWifiViewManager.this.updateControlType(1, 32, (VIEWINFO) msg.obj);
                    VivoWifiViewManager.this.mWorkerHandler.sendMessageDelayed(VivoWifiViewManager.this.mWorkerHandler.obtainMessage(36), VivoWifiViewManager.DEL_TIMEOUT_10S);
                    break;
                case 36:
                    VivoWifiViewManager.this.updateControlType(2, 32, (VIEWINFO) msg.obj);
                    break;
                case 37:
                    VivoWifiViewManager.this.updateControlType(1, 16, (VIEWINFO) msg.obj);
                    VivoWifiViewManager.this.mWorkerHandler.sendMessageDelayed(VivoWifiViewManager.this.mWorkerHandler.obtainMessage(38), VivoWifiViewManager.DEL_TIMEOUT_10S);
                    break;
                case 38:
                    VivoWifiViewManager.this.updateControlType(2, 16, (VIEWINFO) msg.obj);
                    break;
            }
        }
    }

    private int traverseViewTree(View view) {
        CharSequence charSequence;
        int type = 0;
        if (!(view instanceof ViewGroup)) {
            return 0;
        }
        ViewGroup viewGroup = (ViewGroup) view;
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            View childView = viewGroup.getChildAt(i);
            if ((childView instanceof TextView) && (charSequence = ((TextView) childView).getText()) != null) {
                if (this.mPkgName.equals(VivoWifiViewUtil.DOUYIN.PKG_DOUYIN)) {
                    if (charSequence.toString().contains(VivoWifiViewUtil.DOUYIN.errNet) || charSequence.toString().contains(VivoWifiViewUtil.DOUYIN.refreshNet)) {
                        return 8;
                    }
                } else if (this.mPkgName.equals(VivoWifiViewUtil.TXMEET.PKG_TENGXUNFUIYI)) {
                    if (charSequence.toString().contains(VivoWifiViewUtil.TXMEET.netstatepoor)) {
                        return 1;
                    }
                    if (charSequence.toString().contains(VivoWifiViewUtil.TXMEET.netnostable)) {
                        return 2;
                    }
                } else if (this.mPkgName.equals(VivoWifiViewUtil.JINRITOUTIAO.PKG_JINRITOUTIAO) && charSequence.toString().contains(VivoWifiViewUtil.JINRITOUTIAO.hardLoading)) {
                    return 4;
                }
            }
            type = traverseViewTree(childView);
        }
        return type;
    }

    private void initAppList() {
        if (this.mAppList == null) {
            this.mAppList = new ArrayList<>();
        }
        this.mAppList.add(VivoWifiViewUtil.DOUYIN.PKG_DOUYIN);
        this.mAppList.add(VivoWifiViewUtil.WEIXIN.PKG_WEIXIN);
        this.mAppList.add(VivoWifiViewUtil.JINRITOUTIAO.PKG_JINRITOUTIAO);
        this.mAppList.add(VivoWifiViewUtil.KUAISHOU.PKG_KUAISHOU);
        this.mAppList.add(VivoWifiViewUtil.PINDUODUO.PKG_PINDUODUO);
        this.mAppList.add(VivoWifiViewUtil.TXMEET.PKG_TENGXUNFUIYI);
        this.mAppList.add(VivoWifiViewUtil.TXSHIPIN.PKG_TENXUNSHIPIN);
    }

    private void initActivityList() {
        if (this.mActivityList == null) {
            this.mActivityList = new ArrayList<>();
        }
        this.mActivityList.add(VivoWifiViewUtil.WEIXIN.ACTIVITY_WEIXIN_LIVE);
        this.mActivityList.add(VivoWifiViewUtil.WEIXIN.ACTIVITY_WEIXIN_LIVELIST);
        this.mActivityList.add(VivoWifiViewUtil.WEIXIN.ACTIVITY_WEIXIN_FRIENDZONE);
        this.mActivityList.add(VivoWifiViewUtil.WEIXIN.ACTIVITY_WEIXIN_VIDEO);
        this.mActivityList.add(VivoWifiViewUtil.WEIXIN.ACTIVITY_WEIXIN_FRIEDNZONE_VIDEO);
        this.mActivityList.add(VivoWifiViewUtil.WEIXIN.ACTIVITY_WEIXIN_FRIEDNZONE_ONLINEVIDEO);
        this.mActivityList.add(VivoWifiViewUtil.DOUYIN.ACTIVITY_DOUYIN_LIVE);
        this.mActivityList.add(VivoWifiViewUtil.DOUYIN.ACTIVITY_DOUYIN_SHORTVIDEO);
        this.mActivityList.add(VivoWifiViewUtil.DOUYIN.ACTIVITY_DOUYIN_CHATROOM);
        this.mActivityList.add(VivoWifiViewUtil.DOUYIN.ACTIVITY_DOUYIN_MAIN);
        this.mActivityList.add(VivoWifiViewUtil.TXSHIPIN.ACTIVITY_TXSHIPIN_VIDEOPLAY);
        this.mActivityList.add(VivoWifiViewUtil.TXSHIPIN.ACTIVITY_MAIN);
        this.mActivityList.add(VivoWifiViewUtil.TXMEET.ACTIVITY_MEETING);
        this.mActivityList.add(VivoWifiViewUtil.JINRITOUTIAO.ACTIVITY_MAIN);
        this.mActivityList.add(VivoWifiViewUtil.HUYA.ACTIVITY_LIVEROOM);
        this.mActivityList.add(VivoWifiViewUtil.XIAOHONGSHU.ACTIVITY_FOUND);
        this.mActivityList.add(VivoWifiViewUtil.XIAOHONGSHU.ACTIVITY_DETAIL_PICTURE);
        this.mActivityList.add(VivoWifiViewUtil.XIAOHONGSHU.ACTIVITY_DETAIL_VIDEO);
        this.mActivityList.add(VivoWifiViewUtil.KUAISHOU.ACTIVITY_KUAISHOU_MAIN);
        this.mActivityList.add(VivoWifiViewUtil.PINDUODUO.ACTIVITY_HOME);
        this.mActivityList.add(VivoWifiViewUtil.PINDUODUO.ACTIVITY_COMMODITY_DETAIL);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateControlType(int addOrDel, int controltype, VIEWINFO viewinfo) throws JSONException, IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        int oldControlType = mControlType;
        if (addOrDel == 1) {
            mControlType |= controltype;
        } else if (addOrDel == 2) {
            mControlType &= ~controltype;
        }
        if (mControlType != oldControlType) {
            try {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put(VivoWifiViewUtil.KEY_MONITOR_APP, this.mPkgName);
                jsonObject.put(VivoWifiViewUtil.KEY_VIEWINFO, mControlType);
                if (viewinfo != null) {
                    jsonObject.put(VivoWifiViewUtil.KEY_CONTROL_ACTIVITY, viewinfo.controlActivity);
                    jsonObject.put(VivoWifiViewUtil.KEY_TARGET_ACTIVITY, viewinfo.targetActivity);
                    jsonObject.put(VivoWifiViewUtil.KEY_ALIAS_ACTIVITY, viewinfo.aliasActivity);
                }
                jsonObject.put(VivoWifiViewUtil.KEY_ACTIVITY_RESUME_TIME, this.mActivityResumeTime);
                jsonObject.put(VivoWifiViewUtil.KEY_APP_INIT_TIME, this.mAppInitTime);
                Class clazz = getWifiManager().getClass();
                Method method = clazz.getDeclaredMethod("notifyAppStallStatusChanged", String.class);
                method.invoke(getWifiManager(), jsonObject.toString());
            } catch (Exception e) {
            }
        }
    }

    /* JADX WARN: Failed to find 'out' block for switch in B:14:0x0024. Please report as an issue. */
    private String getIdForApp(View view) throws Resources.NotFoundException {
        String pkgname;
        StringBuilder out = new StringBuilder();
        if (view == null) {
            return out.toString();
        }
        int id = view.getId();
        if (id != -1) {
            Resources r = view.getResources();
            if (id > 0 && Resources.resourceHasPackage(id) && r != null) {
                switch ((-16777216) & id) {
                    case FingerprintConstants.FINGERPRINT_TYPE_COMMON_DOUBLE /* 16777216 */:
                        pkgname = VivoThemeZipFile.PKG_ANDROID;
                        String typename = r.getResourceTypeName(id);
                        String entryname = r.getResourceEntryName(id);
                        out.append(pkgname);
                        out.append(":");
                        out.append(typename);
                        out.append(VivoRemoteClipConstans.UNIX_SEPARATOR);
                        out.append(entryname);
                        break;
                    case 2130706432:
                        pkgname = "app";
                        String typename2 = r.getResourceTypeName(id);
                        String entryname2 = r.getResourceEntryName(id);
                        out.append(pkgname);
                        out.append(":");
                        out.append(typename2);
                        out.append(VivoRemoteClipConstans.UNIX_SEPARATOR);
                        out.append(entryname2);
                        break;
                    default:
                        try {
                            pkgname = r.getResourcePackageName(id);
                            String typename22 = r.getResourceTypeName(id);
                            String entryname22 = r.getResourceEntryName(id);
                            out.append(pkgname);
                            out.append(":");
                            out.append(typename22);
                            out.append(VivoRemoteClipConstans.UNIX_SEPARATOR);
                            out.append(entryname22);
                            break;
                        } catch (Resources.NotFoundException e) {
                            break;
                        }
                }
            }
        }
        return out.toString();
    }

    private int getToastTypeForTXMeet(View view, String classname, String parentName) {
        TextView textView;
        CharSequence charSequence;
        if (classname.equals(VivoWifiViewUtil.COMMONAPP.VIEW_APPCOMPAT_TEXTVIEW) && parentName.equals(VivoWifiViewUtil.TXMEET.LAYOUT_TOAST) && (textView = (TextView) view) != null && (charSequence = textView.getText()) != null && charSequence.toString().contains(VivoWifiViewUtil.TXMEET.netstatepoor)) {
            return 4;
        }
        return 0;
    }

    private int getToastTypeForTouTiao(View view, String classname, String parentName) {
        TextView textView;
        CharSequence charSequence;
        if (classname.equals(VivoWifiViewUtil.COMMONAPP.VIEW_APPCOMPAT_TEXTVIEW)) {
            if ((parentName.equals(VivoWifiViewUtil.JINRITOUTIAO.VIEW_TOUTIAO_HARDLOADING_BTM) || parentName.equals(VivoWifiViewUtil.COMMONAPP.LAYOUT_RELATIVE)) && (textView = (TextView) view) != null && (charSequence = textView.getText()) != null && charSequence.toString().contains(VivoWifiViewUtil.JINRITOUTIAO.hardLoading)) {
                return 4;
            }
            return 0;
        }
        return 0;
    }

    private void handleToastChangedForTXMeet(int attach, int toasttype, VIEWINFO viewinfo) throws JSONException, IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (toasttype == 4) {
            switch (attach) {
                case 1:
                    updateControlType(1, 4, viewinfo);
                    if (this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(4);
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(4), DEL_TIMEOUT_10S);
                        break;
                    }
                    break;
            }
        }
    }

    private void handleToastChangedForTouTiao(int attach, int toasttype, VIEWINFO viewinfo) {
        if (toasttype == 4) {
            switch (attach) {
                case 0:
                    if (this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(32);
                        this.mWorkerHandler.removeMessages(21);
                        this.mWorkerHandler.sendMessage(this.mWorkerHandler.obtainMessage(21, viewinfo));
                        break;
                    }
                    break;
                case 1:
                    if (viewinfo.visibility == 0 && this.mWorkerHandler != null) {
                        this.mWorkerHandler.removeMessages(32);
                        this.mWorkerHandler.removeMessages(21);
                        this.mWorkerHandler.sendMessageDelayed(this.mWorkerHandler.obtainMessage(32, viewinfo), TIMEOUT_3S);
                        break;
                    }
                    break;
            }
        }
    }

    public class VIEWINFO {
        public String aliasActivity;
        public int attach;
        public String controlActivity;
        public int controlType;
        public int[] loc;
        public String targetActivity;
        public View view;
        public int visibility;

        public VIEWINFO(int attach) {
            this.attach = attach;
        }

        public VIEWINFO(int visibility, String controlActivity, View view) {
            this.visibility = visibility;
            this.controlActivity = controlActivity;
            this.view = view;
        }

        public VIEWINFO(VIEWINFO viewinfo) {
            this.attach = viewinfo.attach;
            this.visibility = viewinfo.visibility;
            this.controlActivity = viewinfo.controlActivity;
            this.view = viewinfo.view;
            this.controlType = viewinfo.controlType;
            this.aliasActivity = viewinfo.aliasActivity;
            this.targetActivity = viewinfo.targetActivity;
            this.loc = viewinfo.loc;
        }
    }

    private int getVisibility(View view) {
        if (view == null) {
            return 8;
        }
        return view.getVisibility();
    }
}
