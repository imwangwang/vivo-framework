package com.vivo.framework.pem;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Parcel;
import android.os.PowerManager;
import android.os.UserHandle;
import android.util.FtFeature;
import android.util.SparseArray;
import com.vivo.common.utils.VLog;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class VivoStats {
    private static final int ARGS_DISCONNECT_END = 1653;
    private static final int ARGS_GET_ALL_STATE = -123;
    private static final int ARGS_GET_CONFIG = 1654;
    private static final int ARGS_NOTE_ALL_STATE = 1655;
    private static final int ARGS_RECONNECT = 1652;
    private static final int ARGS_SET_VERSION = 1651;
    private static final int CONFIG_DEBUG = 59;
    private static final int MSG_ACTIVITY = 14;
    private static final int MSG_ACTIVITY_LAUNCH_TIME = 10007;
    private static final int MSG_ACTIVITY_PAUSED = 5;
    private static final int MSG_ACTIVITY_RESUMED = 4;
    private static final int MSG_ADD_WIN = 31;
    private static final int MSG_AUDIO_STATE = 12;
    public static final int MSG_BATTERY_LEVEL = 10;
    public static final int MSG_BATTERY_PLUG = 9;
    public static final int MSG_BRIGHTNESS = 2;
    private static final int MSG_DOCKED = 40;
    private static final int MSG_DROP_FRAME_APP = 10006;
    private static final int MSG_DROP_FRAME_GAME = 10004;
    private static final int MSG_FPS = 21;
    private static final int MSG_GPS_STATE = 11;
    private static final int MSG_HAS_CONNECT = 10000;
    private static final int MSG_INPUT = 17;
    private static final int MSG_INPUT_TIME = 10008;
    private static final int MSG_MAX = 60;
    private static final int MSG_MEDIA = 15;
    private static final int MSG_NOTE_READ_SUMMARY = 10011;
    private static final int MSG_NOTE_RESET = 10010;
    private static final int MSG_PIP = 45;
    private static final int MSG_RECORD_STATE = 16;
    private static final int MSG_REMOTE_REINIT = 10001;
    private static final int MSG_REMOTE_STATE_INIT = 10002;
    private static final int MSG_REMOVE_UID = 3;
    private static final int MSG_REMOVE_WIN = 32;
    private static final int MSG_RESET = 0;
    private static final int MSG_SCREEN_STATE = 8;
    private static final int MSG_SET_GET = 10003;
    private static final int MSG_SHUTDOWN = 7;
    private static final int MSG_TOUCH_EVENT = 23;
    private static final int MSG_VIDEO_SURFACE_CHANGED = 49;
    private static final int MSG_VPN = 46;
    public static final int MSG_WALLPAPER = 18;
    private static final int MSG_WIN_HIDE = 34;
    private static final int MSG_WIN_SHOW = 33;
    private static final int MSG_WRITE_DATA = 6;
    private static final String TAG = "VivoStats";
    private static final int TRANSACTION_GET_DISPLAY = 4;
    private static final int TRANSACTION_GET_LIST = 7;
    private static final int TRAN_CONFIG = 3;
    private static final int TRAN_NOTE = 1;
    private static final int TRAN_NOTE_ACTIVITY = 2;
    private static final int TRAN_NOTE_ACTIVITY_V5 = 8;
    private static final int TRAN_NOTE_WHICH = 9;
    private static final int TRAN_NOTE_WHICH_CAMERA = 17;
    private static final int TRAN_NOTE_WHICH_FIVEINT = 16;
    private static final int TRAN_NOTE_WHICH_FOURINT_ONE_LONG = 14;
    private static final int TRAN_NOTE_WHICH_THREE = 11;
    private static final int TRAN_NOTE_WHICH_THREEINT = 12;
    private static final int TRAN_NOTE_WHICH_THREEINT_TWO = 13;
    private static final int TRAN_NOTE_WHICH_TWO = 10;
    private static final int VIVO_STATS_VERSION = 10000;
    private static final int WHICH_ACTIVITY = 48;
    private static final int WHICH_PID_ADD = 41;
    private static final int WHICH_PID_DEL = 42;
    private static VivoStats _instance;
    private static VivoEventManager mVivoEventManager;
    private Context mContext;
    public static int mCool = -1;
    public static int mLevel = -1;
    public static int mStackId = 0;
    public static int mLastUid = -1;
    public static int mPlugType = -1;
    public static int mBrightness = -1;
    public static boolean mPIP = false;
    public static boolean mDocked = false;
    public static boolean mRestart = false;
    public static String mPkgName = null;
    public static String mActivity_name = "unknow";
    public static int sWallpaperUid = -1;
    public static final boolean mSupportPemAlarm = FtFeature.isFeatureSupport("vivo.software.pem.alarm");
    public static final boolean mSupportPemSystemStatus = FtFeature.isFeatureSupport("vivo.software.pem.systemstatus");
    private static boolean DEBUG = true;
    private static NoteHandler mHandler = null;
    private static final boolean[] run = VivoStatsImpl.run;
    private static final ArrayList<String> bisApplist = new ArrayList<>();
    private static IBinder mRemote = null;
    private int mTryConnect = 10;
    private int mVersionCode = 0;
    private boolean mReset = false;
    private boolean mTState = false;
    private final SparseArray<AppInfo> mAppInfo = new SparseArray<>();
    private final ServiceConnection conn = new ServiceConnection() { // from class: com.vivo.framework.pem.VivoStats.1
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName name, IBinder service) {
            VLog.d("VivoStats", "onServiceConnected name = " + name.toString());
            VivoStats.this.getConfig(service);
            VivoStats.mHandler.sendMessage(VivoStats.mHandler.obtainMessage(DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS, service));
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName name) {
            VLog.d("VivoStats", "onServiceDisconnected name = " + name.toString());
            VivoStats.this.mTryConnect = 10;
            VivoStats.mRemote = null;
            VivoStats.this.mTState = true;
            VivoStats.mHandler.sendEmptyMessageDelayed(10001, 2000L);
        }
    };

    public static int note(int what, int arg1, int arg2) {
        if (what < 60) {
            if (run[what]) {
                mHandler.sendMessage(mHandler.obtainMessage(what, arg1, arg2));
            }
            if (DEBUG) {
                VLog.v("VivoStats", "note what = " + what + ", arg1 = " + arg1 + ", arg2 = " + arg2);
                return 0;
            }
            return 0;
        }
        return getInstance().noteInner(what, arg1, arg2);
    }

    public void noteWhich(int which, int arg1, int arg2, String name) {
        if (DEBUG) {
            VLog.v("VivoStats", "noteWhich " + which + ", arg1 = " + arg1 + ", arg2 = " + arg2 + ", name = " + name);
        }
        if (run[which]) {
            mHandler.post(new WhichMsgRun(which, arg1, arg2, name));
        }
    }

    public void noteWhich(int which, int arg1, int arg2, String str1, String str2) {
        if (DEBUG) {
            VLog.v("VivoStats", "noteWhich " + which + ", arg1 = " + arg1 + ", arg2 = " + arg2 + ", str1 = " + str1 + ", str2 = " + str2);
        }
        if (run[which]) {
            mHandler.post(new WhichMsgRunTwo(which, arg1, arg2, str1, str2));
        }
    }

    public int noteWhich(int which, int arg1, int arg2, int arg3) {
        if (DEBUG) {
            VLog.v("VivoStats", "noteWhich " + which + ", arg1 = " + arg1 + ", arg2 = " + arg2 + ", arg3 = " + arg3);
        }
        if (run[which]) {
            mHandler.post(new WhichMsgRunThree(which, arg1, arg2, arg3));
            return 123;
        }
        return 123;
    }

    public void noteWhich(int which, int arg1, int arg2, int arg3, String name) {
        if (DEBUG) {
            VLog.v("VivoStats", "noteWhich " + which + ", arg1 = " + arg1 + ", arg2 = " + arg2 + ", arg3 = " + arg3 + ", name = " + name);
        }
        if (run[which]) {
            mHandler.post(new WhichMsgRunThreeInt(which, arg1, arg2, arg3, name));
        }
    }

    public void noteWhich(int which, int arg1, int arg2, int arg3, String str1, String str2) {
        if (DEBUG) {
            VLog.v("VivoStats", "noteWhich " + which + ", arg1 = " + arg1 + ", arg2 = " + arg2 + ", arg3 = " + arg3 + ", str1 = " + str1 + ", str2 = " + str2);
        }
        if (run[which]) {
            mHandler.post(new WhichMsgRunThreeIntTwo(which, arg1, arg2, arg3, str1, str2));
        }
    }

    public void noteWhich(int which, int arg1, int arg2, int arg3, int arg4, int arg5) {
        if (DEBUG) {
            VLog.v("VivoStats", "noteWhich " + which + ", arg1 = " + arg1 + ", arg2 = " + arg2 + ", arg3 = " + arg3 + ", arg4 = " + arg4 + ", arg5 = " + arg5);
        }
        if (run[which]) {
            mHandler.post(new WhichMsgRunFiveInt(which, arg1, arg2, arg3, arg4, arg5));
        }
    }

    public void noteWhich(int which, int facing, int isVideo, int isOpen, String packageName, int previewWidth, int previewHeight, int fps) {
        if (DEBUG) {
            VLog.v("VivoStats", "noteWhich " + which + ", facing = " + facing + ", isVideo = " + isVideo + ", isOpen = " + isOpen + ", packageName = " + packageName + ", previewWidth = " + previewWidth + ", previewHeight = " + previewHeight + ", fps = " + fps);
        }
        if (run[which]) {
            mHandler.post(new WhichMsgRunCamera(which, facing, isVideo, isOpen, packageName, previewWidth, previewHeight, fps));
        }
    }

    public static VivoStats getInstance() {
        if (_instance == null) {
            _instance = new VivoStats();
        }
        return _instance;
    }

    public Handler publish(Context context) {
        if (DEBUG) {
            VLog.v("VivoStats", "VivoStats publish!");
        }
        this.mContext = context;
        mVivoEventManager = VivoEventManager.getInstance(context);
        HandlerThread thread = new HandlerThread("vivo_stats");
        thread.start();
        mHandler = new NoteHandler(thread.getLooper());
        if (DEBUG) {
            VLog.v("VivoStats", "pem feature: SystemStatus = " + mSupportPemSystemStatus + " ,Alarm = " + mSupportPemAlarm);
        }
        if (mSupportPemSystemStatus) {
            boolean[] zArr = run;
            boolean[] zArr2 = run;
            boolean[] zArr3 = run;
            boolean[] zArr4 = run;
            run[18] = true;
            zArr4[15] = true;
            zArr3[11] = true;
            zArr2[16] = true;
            zArr[12] = true;
        }
        return mHandler;
    }

    public int noteInner(int what, int arg1, int arg2) {
        if (DEBUG) {
            VLog.v("VivoStats", "noteInner what = " + what + ", arg1 = " + arg1 + ", arg2 = " + arg2);
        }
        if (what == 10001) {
            mHandler.sendEmptyMessage(10001);
            return DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS;
        }
        if (what == MSG_SET_GET) {
            if (arg1 == ARGS_SET_VERSION) {
                int versionCode = this.mVersionCode;
                this.mVersionCode = arg2;
                if (mRemote == null) {
                    return -1;
                }
                return versionCode;
            }
            if (arg1 == ARGS_RECONNECT || arg1 == ARGS_GET_CONFIG || arg1 == ARGS_NOTE_ALL_STATE) {
                mHandler.sendMessage(mHandler.obtainMessage(MSG_SET_GET, arg1, arg2));
                return 123;
            }
            if (arg1 == ARGS_DISCONNECT_END) {
                mHandler.sendEmptyMessageDelayed(10001, 10000L);
                return 123;
            }
            return 123;
        }
        if (what == MSG_ACTIVITY_LAUNCH_TIME || what == MSG_INPUT_TIME) {
            mHandler.sendMessage(mHandler.obtainMessage(what, arg1, arg2));
            return 123;
        }
        if (what == MSG_NOTE_RESET) {
            if (run[0]) {
                mHandler.sendMessage(mHandler.obtainMessage(0, arg1, 0));
            }
            if (mRemote == null) {
                this.mReset = true;
                return 123;
            }
            return 123;
        }
        if (what == MSG_NOTE_READ_SUMMARY) {
            mRestart = true;
            return 123;
        }
        return 123;
    }

    public int noteInner(int what, int arg1, long arg2) {
        if (DEBUG) {
            VLog.v("VivoStats", "noteInner what = " + what + ", arg1 = " + arg1 + ", arg2 = " + arg2);
            return 123;
        }
        return 123;
    }

    public final class NoteHandler extends Handler {
        public NoteHandler(Looper looper) {
            super(looper, null, true);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws Throwable {
            switch (msg.what) {
                case 14:
                    VivoStats.this.notePEM(msg.arg1, msg.arg2, (String) msg.obj);
                    break;
                case 21:
                case 23:
                    VivoStats.this.notePEM(msg.what, msg.arg1, msg.arg2);
                    String content1 = "last_fps=" + msg.arg1 + ",fps=" + msg.arg2;
                    if (VivoStats.mVivoEventManager != null) {
                        VivoStats.mVivoEventManager.noteEvent("POWER_ID_FPS", content1);
                    }
                    if (VivoStats.this.mTState) {
                        VivoStats.this.toTState(msg.what, msg.arg1, msg.arg2);
                        break;
                    }
                    break;
                case 49:
                    VivoStatsImpl vivoStats = VivoStatsImpl.getInstance();
                    long surfaceId = ((Long) msg.obj).longValue();
                    vivoStats.releaseSurface(surfaceId);
                    break;
                case DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS /* 10000 */:
                    VivoStats.mRemote = (IBinder) msg.obj;
                    if (VivoStats.this.mTState) {
                        VivoStats.this.noteTState();
                    }
                    VivoStats.this.noteAllState();
                    VivoStats.this.mTState = false;
                    break;
                case 10001:
                    VivoStats.this.connectPEM();
                    break;
                case VivoStats.MSG_SET_GET /* 10003 */:
                    if (msg.arg1 == VivoStats.ARGS_RECONNECT) {
                        if (VivoStats.mRemote == null) {
                            VivoStats.mHandler.sendEmptyMessageDelayed(10001, 1000L);
                            break;
                        } else {
                            VivoStats.this.getAllState();
                            VivoStats.this.mTState = true;
                            VivoStats.this.notePEM(VivoStats.MSG_SET_GET, VivoStats.ARGS_RECONNECT, msg.arg2);
                            VivoStats.this.disconnectPEM();
                            break;
                        }
                    } else if (msg.arg1 == VivoStats.ARGS_GET_CONFIG) {
                        VivoStats.this.getConfig(VivoStats.mRemote);
                        break;
                    } else if (msg.arg1 == VivoStats.ARGS_NOTE_ALL_STATE) {
                        VivoStats.this.noteAllState();
                        break;
                    }
                    break;
                default:
                    VivoStats.this.notePEM(msg.what, msg.arg1, msg.arg2);
                    if (VivoStats.this.mTState) {
                        VivoStats.this.toTState(msg.what, msg.arg1, msg.arg2);
                        break;
                    }
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void disconnectPEM() {
        VLog.d("VivoStats", "disconnectPEM");
        try {
            this.mContext.unbindService(this.conn);
            mRemote = null;
            this.mTryConnect = 10;
        } catch (Exception e) {
            VLog.d("VivoStats", "unbindService:", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void connectPEM() {
        VLog.d("VivoStats", "connectPEM, mTryConnect = " + this.mTryConnect);
        this.mTryConnect--;
        if (this.mTryConnect < 0) {
            return;
        }
        try {
            Intent intent = new Intent("com.vivo.pem.PemService");
            intent.setPackage("com.vivo.pem");
            boolean result = this.mContext.bindService(intent, this.conn, 1);
            VLog.d("VivoStats", "result = " + result);
            if (!result) {
                mHandler.sendEmptyMessageDelayed(10001, 3000L);
            }
        } catch (Exception e) {
            VLog.d("VivoStats", "bindService:", e);
            mHandler.sendEmptyMessageDelayed(10001, 3000L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void noteTState() {
        for (int i = 0; i < this.mAppInfo.size(); i++) {
            AppInfo app = this.mAppInfo.valueAt(i);
            if (app.ss[1] > 0) {
                notePEM(12, app.ss[1], app.ss[0]);
            }
            if (app.ss[4] > 0) {
                notePEM(16, app.ss[4], app.ss[0]);
            }
            if (app.ss[3] > 0) {
                notePEM(15, app.ss[3], app.ss[0]);
            }
            if (app.ss[2] > 0) {
                notePEM(11, app.ss[2], app.ss[0]);
            }
            if (app.ss[5] > 0) {
                notePEM(31, app.ss[5], app.ss[0]);
            }
            if (app.ss[6] > 0) {
                notePEM(33, app.ss[6], app.ss[0]);
            }
        }
        this.mAppInfo.clear();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void noteAllState() {
        if (mPlugType >= 0) {
            notePEM(MSG_REMOTE_STATE_INIT, 9, mPlugType);
        }
        if (mLevel >= 0) {
            notePEM(MSG_REMOTE_STATE_INIT, 10, mLevel);
        }
        notePEM(MSG_REMOTE_STATE_INIT, 8, ((PowerManager) this.mContext.getApplicationContext().getSystemService("power")).isInteractive() ? 1 : 0);
        if (mBrightness > 0) {
            notePEM(MSG_REMOTE_STATE_INIT, 2, mBrightness);
        }
        if (this.mReset) {
            notePEM(MSG_REMOTE_STATE_INIT, 0, 0);
            this.mReset = false;
        }
        if (mPkgName != null) {
            new WhichMsgRunTwo(48, mLastUid, mStackId, mActivity_name, mPkgName).run();
            if (mPIP) {
                new WhichMsgRunThreeIntTwo(45, 1, mStackId, mLastUid, mActivity_name, mPkgName).run();
            }
            if (mDocked) {
                new WhichMsgRunThreeIntTwo(40, 1, mStackId, mLastUid, mActivity_name, mPkgName).run();
            }
        } else {
            if (mLastUid >= 0) {
                notePEM(mLastUid, mCool, mActivity_name);
            }
            if (mCool > 1 && mLastUid >= 0) {
                for (int i = 0; i < mCool; i++) {
                    notePEM(mLastUid, mCool, mActivity_name);
                }
            }
            if (mPIP) {
                note(45, 1, mLastUid);
            }
            if (mDocked) {
                note(40, 1, mLastUid);
            }
        }
        if (sWallpaperUid != -1) {
            notePEM(18, sWallpaperUid, 0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getConfig(IBinder remote) {
        int[] args = new int[60];
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken("com.vivo.pem.IPemr");
            data.writeInt(args.length);
            remote.transact(3, data, reply, 0);
            reply.readException();
            boolean result = reply.readInt() != 0;
            if (result) {
                reply.readIntArray(args);
                for (int i = 0; i < args.length; i++) {
                    if (mSupportPemSystemStatus) {
                        run[i] = args[i] > 0;
                    }
                    VLog.d("VivoStats", "run[" + i + "] = " + run[i]);
                }
                boolean z = args[59] > 0;
                VivoStatsImpl.DEBUG = z;
                DEBUG = z;
            }
        } catch (Exception e) {
            VLog.e("VivoStats", "getConfig:", e);
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    private void toTStateSg(int arg1, int arg2, int idx) {
        if (arg2 <= 1000) {
            return;
        }
        AppInfo app = this.mAppInfo.get(arg2);
        if (arg1 > 0) {
            if (app == null) {
                app = new AppInfo();
                app.ss[0] = arg2;
                this.mAppInfo.put(arg2, app);
            }
            int[] iArr = app.ss;
            iArr[idx] = iArr[idx] + 1;
            return;
        }
        if (app == null || app.ss[idx] <= 0) {
            return;
        }
        app.ss[idx] = r1[idx] - 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toTState(int what, int arg1, int arg2) {
        if (what == 16) {
            toTStateSg(arg1, arg2, 4);
        }
        if (what == 15) {
            toTStateSg(arg1, arg2, 3);
        }
        if (what == 11) {
            toTStateSg(arg1, arg2, 2);
        }
        if (what == 31) {
            toTStateSg(arg1, arg2, 5);
        }
        if (what == 33) {
            toTStateSg(arg1, arg2, 6);
        }
        if (what == 12) {
            if (arg1 > 100) {
                for (int i = 0; i < this.mAppInfo.size(); i++) {
                    AppInfo app = this.mAppInfo.valueAt(i);
                    int[] iArr = app.ss;
                    int[] iArr2 = app.ss;
                    app.ss[4] = 0;
                    iArr2[1] = 0;
                    iArr[3] = 0;
                }
                return;
            }
            toTStateSg(arg1, arg2, 1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getAllState() throws Throwable {
        char c;
        boolean z;
        char c2 = 0;
        int[] aUid = {36};
        long[] gpuT = new long[aUid[0]];
        long[] screenT = new long[aUid[0]];
        double[] gpuP = new double[aUid[0]];
        Parcel _data = Parcel.obtain();
        Parcel _reply = Parcel.obtain();
        try {
            _data.writeInterfaceToken("com.vivo.pem.IPemr");
            _data.writeInt(ARGS_GET_ALL_STATE);
            _data.writeIntArray(aUid);
            _data.writeInt(gpuT.length);
            _data.writeInt(screenT.length);
            _data.writeInt(gpuP.length);
            _data.writeInt(-1);
            mRemote.transact(4, _data, _reply, 0);
            _reply.readException();
            if (_reply.readInt() != 0) {
            }
            _reply.readLongArray(gpuT);
            _reply.readLongArray(screenT);
            _reply.readDoubleArray(gpuP);
            this.mAppInfo.clear();
            int i = 0;
            while (i < aUid[c2] && gpuT[i] > 0) {
                AppInfo app = new AppInfo();
                app.ss[c2] = (int) gpuT[i];
                int[] aUid2 = aUid;
                long[] gpuT2 = gpuT;
                try {
                    try {
                        app.ss[1] = ((int) screenT[i]) & 255;
                        screenT[i] = screenT[i] / 256;
                        app.ss[4] = ((int) screenT[i]) & 255;
                        screenT[i] = screenT[i] / 256;
                        app.ss[2] = ((int) screenT[i]) & 255;
                        screenT[i] = screenT[i] / 256;
                        app.ss[3] = ((int) screenT[i]) & 255;
                        screenT[i] = screenT[i] / 256;
                        int tmp = (int) gpuP[i];
                        app.ss[5] = tmp & 255;
                        screenT[i] = screenT[i] / 256;
                        app.ss[6] = tmp & 255;
                        this.mAppInfo.put(app.ss[0], app);
                        if (DEBUG) {
                            c = 0;
                            z = true;
                            VLog.v("VivoStats", "getAllState, uid = " + app.ss[0] + ", audio = " + app.ss[1] + ", record = " + app.ss[4] + ", gps = " + app.ss[2] + ", media = " + app.ss[3]);
                        } else {
                            c = 0;
                            z = true;
                        }
                        i++;
                        c2 = c;
                        gpuT = gpuT2;
                        aUid = aUid2;
                    } catch (Throwable th) {
                        th = th;
                        _reply.recycle();
                        _data.recycle();
                        throw th;
                    }
                } catch (Exception e) {
                    e = e;
                    VLog.e("VivoStats", "getAllState:", e);
                    _reply.recycle();
                    _data.recycle();
                }
            }
        } catch (Exception e2) {
            e = e2;
        } catch (Throwable th2) {
            th = th2;
            _reply.recycle();
            _data.recycle();
            throw th;
        }
        _reply.recycle();
        _data.recycle();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notePEM(int what, int arg1, int arg2) {
        if (mRemote == null) {
            return;
        }
        Parcel data = Parcel.obtain();
        try {
            try {
                data.writeInterfaceToken("com.vivo.pem.IPemr");
                data.writeInt(what);
                data.writeInt(arg1);
                data.writeInt(arg2);
                mRemote.transact(1, data, null, 1);
            } catch (Exception e) {
                VLog.e("VivoStats", "notePEM:", e);
            }
        } finally {
            data.recycle();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notePEM(int uid, int cool, String name) {
        if (mRemote == null) {
            return;
        }
        Parcel data = Parcel.obtain();
        try {
            try {
                data.writeInterfaceToken("com.vivo.pem.IPemr");
                data.writeInt(uid);
                data.writeInt(cool);
                data.writeString(name);
                mRemote.transact(8, data, null, 1);
            } catch (Exception e) {
                VLog.e("VivoStats", "notePEM:", e);
            }
        } finally {
            data.recycle();
        }
    }

    public static final class WhichMsgRun implements Runnable {
        public final int arg1;
        public final int arg2;
        public final String name;
        public final int which;

        public WhichMsgRun(int _which, int _arg1, int _arg2, String _name) {
            this.which = _which;
            this.arg1 = _arg1;
            this.arg2 = _arg2;
            this.name = _name;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (VivoStats.mRemote == null) {
                return;
            }
            Parcel data = Parcel.obtain();
            try {
                try {
                    data.writeInterfaceToken("com.vivo.pem.IPemr");
                    data.writeInt(this.which);
                    data.writeInt(this.arg1);
                    data.writeInt(this.arg2);
                    data.writeString(this.name);
                    VivoStats.mRemote.transact(9, data, null, 1);
                } catch (Exception e) {
                    VLog.e("VivoStats", "notePEM:", e);
                }
            } finally {
                data.recycle();
            }
        }
    }

    public static final class WhichMsgRunThree implements Runnable {
        public final int arg1;
        public final int arg2;
        public final int arg3;
        public final int which;

        public WhichMsgRunThree(int _which, int _arg1, int _arg2, int _arg3) {
            this.which = _which;
            this.arg1 = _arg1;
            this.arg2 = _arg2;
            this.arg3 = _arg3;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (VivoStats.mRemote == null) {
                return;
            }
            Parcel data = Parcel.obtain();
            try {
                try {
                    data.writeInterfaceToken("com.vivo.pem.IPemr");
                    data.writeInt(this.which);
                    data.writeInt(this.arg1);
                    data.writeInt(this.arg2);
                    data.writeInt(this.arg3);
                    VivoStats.mRemote.transact(11, data, null, 1);
                } catch (Exception e) {
                    VLog.e("VivoStats", "notePEM:", e);
                }
            } finally {
                data.recycle();
            }
        }
    }

    public static final class WhichMsgRunThreeInt implements Runnable {
        public final int arg1;
        public final int arg2;
        public final int arg3;
        public final String name;
        public final int which;

        public WhichMsgRunThreeInt(int _which, int _arg1, int _arg2, int _arg3, String _name) {
            this.which = _which;
            this.arg1 = _arg1;
            this.arg2 = _arg2;
            this.arg3 = _arg3;
            this.name = _name;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (VivoStats.mRemote == null) {
                return;
            }
            Parcel data = Parcel.obtain();
            try {
                try {
                    data.writeInterfaceToken("com.vivo.pem.IPemr");
                    data.writeInt(this.which);
                    data.writeInt(this.arg1);
                    data.writeInt(this.arg2);
                    data.writeInt(this.arg3);
                    data.writeString(this.name);
                    VivoStats.mRemote.transact(12, data, null, 1);
                } catch (Exception e) {
                    VLog.e("VivoStats", "notePEM:", e);
                }
            } finally {
                data.recycle();
            }
        }
    }

    public static final class WhichMsgRunFourIntOneLong implements Runnable {
        public final int arg1;
        public final int arg2;
        public final int arg3;
        public final long arg4;
        public final String name;
        public final int which;

        public WhichMsgRunFourIntOneLong(int _which, int _arg1, int _arg2, int _arg3, long _arg4, String _name) {
            this.which = _which;
            this.arg1 = _arg1;
            this.arg2 = _arg2;
            this.arg3 = _arg3;
            this.arg4 = _arg4;
            this.name = _name;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (VivoStats.mRemote == null) {
                return;
            }
            Parcel data = Parcel.obtain();
            try {
                try {
                    data.writeInterfaceToken("com.vivo.pem.IPemr");
                    data.writeInt(this.which);
                    data.writeInt(this.arg1);
                    data.writeInt(this.arg2);
                    data.writeInt(this.arg3);
                    data.writeLong(this.arg4);
                    data.writeString(this.name);
                    VivoStats.mRemote.transact(14, data, null, 1);
                } catch (Exception e) {
                    VLog.e("VivoStats", "notePEM:", e);
                }
            } finally {
                data.recycle();
            }
        }
    }

    public static final class WhichMsgRunTwo implements Runnable {
        public final int arg1;
        public final int arg2;
        public final String str1;
        public final String str2;
        public final int which;

        public WhichMsgRunTwo(int _which, int _arg1, int _arg2, String _str1, String _str2) {
            this.which = _which;
            this.arg1 = _arg1;
            this.arg2 = _arg2;
            this.str1 = _str1;
            this.str2 = _str2;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (VivoStats.mRemote == null) {
                return;
            }
            Parcel data = Parcel.obtain();
            try {
                try {
                    data.writeInterfaceToken("com.vivo.pem.IPemr");
                    data.writeInt(this.which);
                    data.writeInt(this.arg1);
                    data.writeInt(this.arg2);
                    data.writeString(this.str1);
                    data.writeString(this.str2);
                    VivoStats.mRemote.transact(10, data, null, 1);
                } catch (Exception e) {
                    VLog.e("VivoStats", "notePEM:", e);
                }
            } finally {
                data.recycle();
            }
        }
    }

    public static final class WhichMsgRunThreeIntTwo implements Runnable {
        public final int arg1;
        public final int arg2;
        public final int arg3;
        public final String str1;
        public final String str2;
        public final int which;

        public WhichMsgRunThreeIntTwo(int _which, int _arg1, int _arg2, int _arg3, String _str1, String _str2) {
            this.which = _which;
            this.arg1 = _arg1;
            this.arg2 = _arg2;
            this.arg3 = _arg3;
            this.str1 = _str1;
            this.str2 = _str2;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (VivoStats.mRemote == null) {
                return;
            }
            Parcel data = Parcel.obtain();
            try {
                try {
                    data.writeInterfaceToken("com.vivo.pem.IPemr");
                    data.writeInt(this.which);
                    data.writeInt(this.arg1);
                    data.writeInt(this.arg2);
                    data.writeInt(this.arg3);
                    data.writeString(this.str1);
                    data.writeString(this.str2);
                    VivoStats.mRemote.transact(13, data, null, 1);
                } catch (Exception e) {
                    VLog.e("VivoStats", "notePEM:", e);
                }
            } finally {
                data.recycle();
            }
        }
    }

    public static final class WhichMsgRunFiveInt implements Runnable {
        public final int arg1;
        public final int arg2;
        public final int arg3;
        public final int arg4;
        public final int arg5;
        public final int which;

        public WhichMsgRunFiveInt(int _which, int _arg1, int _arg2, int _arg3, int _arg4, int _arg5) {
            this.which = _which;
            this.arg1 = _arg1;
            this.arg2 = _arg2;
            this.arg3 = _arg3;
            this.arg4 = _arg4;
            this.arg5 = _arg5;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (VivoStats.mRemote == null) {
                return;
            }
            Parcel data = Parcel.obtain();
            try {
                try {
                    data.writeInterfaceToken("com.vivo.pem.IPemr");
                    data.writeInt(this.which);
                    data.writeInt(this.arg1);
                    data.writeInt(this.arg2);
                    data.writeInt(this.arg3);
                    data.writeInt(this.arg4);
                    data.writeInt(this.arg5);
                    VivoStats.mRemote.transact(16, data, null, 1);
                } catch (Exception e) {
                    VLog.e("VivoStats", "notePEM FiveInt :", e);
                }
            } finally {
                data.recycle();
            }
        }
    }

    public static final class WhichMsgRunCamera implements Runnable {
        public final int facing;
        public final int fps;
        public final int isOpen;
        public final int isVideo;
        public final String packageName;
        public final int previewHeight;
        public final int previewWidth;
        public final int which;

        public WhichMsgRunCamera(int _which, int _facing, int _isVideo, int _isOpen, String _packageName, int _previewWidth, int _previewHeight, int _fps) {
            this.which = _which;
            this.facing = _facing;
            this.isVideo = _isVideo;
            this.isOpen = _isOpen;
            this.packageName = _packageName;
            this.previewWidth = _previewWidth;
            this.previewHeight = _previewHeight;
            this.fps = _fps;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (VivoStats.mRemote == null) {
                return;
            }
            Parcel data = Parcel.obtain();
            try {
                try {
                    data.writeInterfaceToken("com.vivo.pem.IPemr");
                    data.writeInt(this.which);
                    data.writeInt(this.facing);
                    data.writeInt(this.isVideo);
                    data.writeInt(this.isOpen);
                    data.writeString(this.packageName);
                    data.writeInt(this.previewWidth);
                    data.writeInt(this.previewHeight);
                    data.writeInt(this.fps);
                    VivoStats.mRemote.transact(17, data, null, 1);
                } catch (Exception e) {
                    VLog.e("VivoStats", "notePEM Camera :", e);
                }
            } finally {
                data.recycle();
            }
        }
    }

    static final class AppInfo {
        public static final int A = 1;
        public static final int FA = 5;
        public static final int FS = 6;
        public static final int G = 2;
        public static final int M = 3;
        public static final int MAX = 7;
        public static final int RE = 4;
        public static final int U = 0;
        public int[] ss = new int[7];

        AppInfo() {
        }
    }

    public void startPemService() {
        VLog.v("VivoStats", "starting startPemService");
        try {
            Intent intent = new Intent();
            intent.setComponent(new ComponentName("com.vivo.pem", "com.vivo.pem.core.hide.io.PemService"));
            this.mContext.startServiceAsUser(intent, UserHandle.SYSTEM);
        } catch (Exception e) {
            VLog.e("VivoStats", "startPemService:", e);
        }
    }
}
