package com.vivo.services.motion;

import android.content.Context;
import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.ServiceManager;
import android.os.SystemProperties;
import android.os.Vibrator;
import android.provider.Settings;
import android.util.SparseBooleanArray;
import com.vivo.common.utils.VLog;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import vivo.app.VivoFrameworkFactory;
import vivo.app.motion.IMotionManager;

/* loaded from: classes.dex */
public class MotionRecognitionManager {
    public static final int ACTION_TYPE_DIRECT_CALL = 1;
    public static final int ACTION_TYPE_MESSAGE_REMIND = 2;
    public static final int ACTION_TYPE_MOVE = 19;
    public static final int ACTION_TYPE_PHONE_ACROSS = 9;
    public static final int ACTION_TYPE_PHONE_AWAY = 18;
    public static final int ACTION_TYPE_PHONE_CLOSE = 17;
    public static final int ACTION_TYPE_PHONE_PICK_UP = 20;
    public static final int ACTION_TYPE_PICK_UP = 5;
    public static final int ACTION_TYPE_POCKET_MODE = 6;
    public static final int ACTION_TYPE_PROXACROSS_DETECT = 4;
    public static final int ACTION_TYPE_RIASE_UP_WAKE = 25;
    public static final int ACTION_TYPE_SCREEN_DOWN = 21;
    public static final int ACTION_TYPE_SCREEN_DOWN_NO = 23;
    public static final int ACTION_TYPE_SCREEN_DOWN_PICK_UP = 24;
    public static final int ACTION_TYPE_SCREEN_DOWN_YES = 22;
    public static final int ACTION_TYPE_SCREEN_OFF_WAKEUP = 8;
    public static final int ACTION_TYPE_SHAKE = 7;
    public static final int ACTION_TYPE_WAVE_DETECT = 3;
    public static final int GESTURE_TYPE = 80;
    public static final int GESTURE_TYPE_ERROR = 84;
    public static final int GESTURE_TYPE_M = 81;
    public static final int GESTURE_TYPE_S = 82;
    public static final int GESTURE_TYPE_V = 83;
    private static final String HALL_STATE_PATH = "/sys/class/switch/hall/state";
    private static final int MOTION_DATA_MESSAGE_REMIND_TYPE = 1;
    private static final int MOTION_DATA_RAISEUP_TYPE = 8;
    private static final int MOTION_DATA_SCREENDIABLETOVIEWSETTING_TYPE = 3;
    private static final int MOTION_DATA_SMART_CONVERT_TYPE = 5;
    private static final int MOTION_DATA_SMART_LISTEN_TYPE = 6;
    private static final int MOTION_DATA_SMART_PHONE_TYPE = 7;
    private static final int MOTION_DATA_SMART_TOUCH__TYPE = 4;
    private static final int MOTION_DATA_SMART_UNLOCK_TYPE = 2;
    public static final int MSG_ACTION_CAL_FINISH = 16;
    private static final String TAG = "MotionRecognitionManager";
    private AllConfig mAllConfig;
    private DirectCallingService mDirectCallingService;
    private GestureService mGestureService;
    private final IBinder mICallBack;
    private Context mMRMcontex;
    private MessageRemindService mMessageRemindService;
    private Handler mMotionRecognitionHandler;
    private Looper mMotionRecognitionLooper;
    private Looper mMotionRecognitionMainLooper;
    private MoveService mMoveService;
    private boolean mNeedVibrator;
    private PhoneAcrossService mPhoneAcrossService;
    private PhonePickUpService mPhonePickUpService;
    private PhoneScreenDownPickUpService mPhoneScreenDownPickUpService;
    private PhoneScreenDownService mPhoneScreenDownService;
    private PocketModeService mPocketModeService;
    private ProximityAcrossService mProximityAcrossService;
    private RaiseUpWakeService mRaiseUpWakeService;
    private ScreenOffWakeupService mScreenOffWakeupService;
    private ShakeDetectService mShakeDetectService;
    private ShakeDetectServiceTwo mShakeDetectServiceTwo;
    private VivoFrameworkFactory mVivoFrameworkFactory;
    private WaveDetectService mWaveDetectService;
    private static MotionRecognitionThead mMotionRecognitionThead = null;
    static final ArrayList<MotionRecognitionListenerClass> sListenersClassList = new ArrayList<>();
    private static int newState = -1;

    private class MotionRecognitionListenerClass {
        public Context contex;
        private MotionRecognitionListener mMotionRecognitionListener;
        public int needDelete;
        public int needWait;
        private final ArrayList<Integer> mActionTypeList = new ArrayList<>();
        public SparseBooleanArray mActionType = new SparseBooleanArray();

        public MotionRecognitionListenerClass(MotionRecognitionListener listener, Context cntx, int actionType, int wait) {
            this.mMotionRecognitionListener = listener;
            addActionType(actionType);
            this.contex = cntx;
            this.needWait = wait;
            this.needDelete = 0;
        }

        public void addActionType(int actionType) {
            this.mActionType.put(actionType, true);
            this.mActionTypeList.add(new Integer(actionType));
            if (actionType == 1) {
                this.mActionType.put(5, true);
                this.mActionTypeList.add(new Integer(5));
            }
            if (actionType == 9) {
                this.mActionType.put(5, true);
                this.mActionTypeList.add(new Integer(5));
                this.mActionType.put(17, true);
                this.mActionTypeList.add(new Integer(17));
                this.mActionType.put(18, true);
                this.mActionTypeList.add(new Integer(18));
            }
            if (actionType == 21) {
                this.mActionType.put(22, true);
                this.mActionTypeList.add(new Integer(22));
                this.mActionType.put(23, true);
                this.mActionTypeList.add(new Integer(23));
            }
            if (actionType == 80) {
                this.mActionType.put(81, true);
                this.mActionTypeList.add(new Integer(81));
                this.mActionType.put(82, true);
                this.mActionTypeList.add(new Integer(82));
                this.mActionType.put(83, true);
                this.mActionTypeList.add(new Integer(83));
                this.mActionType.put(84, true);
                this.mActionTypeList.add(new Integer(84));
            }
        }

        public int removeActionType(int actionType) {
            this.mActionType.delete(actionType);
            this.mActionTypeList.remove(new Integer(actionType));
            if (actionType == 1) {
                this.mActionType.delete(5);
                this.mActionTypeList.remove(new Integer(5));
            }
            if (actionType == 9) {
                this.mActionType.delete(5);
                this.mActionTypeList.remove(new Integer(5));
                this.mActionType.delete(17);
                this.mActionTypeList.remove(new Integer(17));
                this.mActionType.delete(18);
                this.mActionTypeList.remove(new Integer(18));
            }
            if (actionType == 21) {
                this.mActionType.delete(22);
                this.mActionTypeList.remove(new Integer(22));
                this.mActionType.delete(23);
                this.mActionTypeList.remove(new Integer(23));
            }
            if (actionType == 80) {
                this.mActionType.delete(81);
                this.mActionTypeList.remove(new Integer(81));
                this.mActionType.delete(82);
                this.mActionTypeList.remove(new Integer(82));
                this.mActionType.delete(83);
                this.mActionTypeList.remove(new Integer(83));
                this.mActionType.delete(84);
                this.mActionTypeList.remove(new Integer(84));
            }
            return this.mActionType.size();
        }

        public boolean hasActionType(int actionType) {
            return this.mActionType.get(actionType);
        }

        public MotionRecognitionListener getListener() {
            return this.mMotionRecognitionListener;
        }

        public ArrayList<Integer> getActionTypes() {
            return this.mActionTypeList;
        }
    }

    private class MotionRecognitionThead extends Thread {
        Looper mLooper;

        private MotionRecognitionThead() {
            this.mLooper = null;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            Looper.prepare();
            synchronized (this) {
                this.mLooper = Looper.myLooper();
                notifyAll();
            }
            Looper.loop();
        }

        public Looper getLooper() {
            if (!isAlive()) {
                return null;
            }
            synchronized (this) {
                while (isAlive() && this.mLooper == null) {
                    try {
                        wait();
                    } catch (InterruptedException e) {
                    }
                }
            }
            return this.mLooper;
        }
    }

    private class MotionRecognitionHandler extends Handler {
        public MotionRecognitionHandler(Looper mLooper) {
            super(mLooper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 16:
                    Integer IntegerAction = (Integer) msg.obj;
                    int action = IntegerAction.intValue();
                    VLog.d(MotionRecognitionManager.TAG, "handleMessage " + action);
                    if (action != 1 && action != 2 && action != 3 && action != 4 && action != 5 && action != 6 && action != 7 && action != 8 && action != 9 && action != 17 && action != 18 && action != 19 && action != 20 && action != 21 && action != 22 && action != 23 && action != 24 && action != 80 && action != 81 && action != 82 && action != 83 && action != 84 && action != 25) {
                        return;
                    }
                    MotionRecognitionManager.this.handleSDCMotion(action);
                    synchronized (MotionRecognitionManager.sListenersClassList) {
                        for (int i = 0; i < MotionRecognitionManager.sListenersClassList.size(); i++) {
                            MotionRecognitionListenerClass mListenerClass = MotionRecognitionManager.sListenersClassList.get(i);
                            if (mListenerClass.hasActionType(action)) {
                                VLog.d(MotionRecognitionManager.TAG, "hasActionType:" + action);
                                Context mContext = mListenerClass.mMotionRecognitionListener.onMotionActionTriger(action);
                                if (mContext != null && action == 1 && MotionRecognitionManager.this.mNeedVibrator) {
                                    Vibrator mVibrator = (Vibrator) mContext.getSystemService("vibrator");
                                    mVibrator.vibrate(new long[]{1, 50}, -1);
                                }
                                if (mListenerClass.needDelete > 0) {
                                    MotionRecognitionManager.sListenersClassList.remove(mListenerClass);
                                }
                            }
                        }
                    }
                    return;
                default:
                    return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSDCMotion(int action) {
        int type;
        if (this.mMRMcontex == null) {
            VLog.d(TAG, "context is null");
            return;
        }
        switch (action) {
            case 1:
                type = 7;
                break;
            case 2:
                type = 1;
                break;
            case 4:
                type = 2;
                break;
            case 8:
                type = 3;
                break;
            case 25:
                type = 8;
                break;
            default:
                type = -1;
                break;
        }
        if (type != -1) {
            try {
                Settings.System.putInt(this.mMRMcontex.getContentResolver(), "sdc_motion_type", type);
            } catch (Exception e) {
                VLog.e(TAG, "handleSDCMotion fail = " + e);
            }
        }
    }

    public MotionRecognitionManager() {
        this.mDirectCallingService = null;
        this.mMessageRemindService = null;
        this.mWaveDetectService = null;
        this.mProximityAcrossService = null;
        this.mPocketModeService = null;
        this.mScreenOffWakeupService = null;
        this.mPhoneAcrossService = null;
        this.mShakeDetectService = null;
        this.mShakeDetectServiceTwo = null;
        this.mMoveService = null;
        this.mPhonePickUpService = null;
        this.mPhoneScreenDownService = null;
        this.mPhoneScreenDownPickUpService = null;
        this.mGestureService = null;
        this.mRaiseUpWakeService = null;
        this.mMotionRecognitionHandler = null;
        this.mNeedVibrator = true;
        this.mAllConfig = null;
        this.mVivoFrameworkFactory = null;
        this.mICallBack = new Binder();
    }

    public MotionRecognitionManager(Looper MainLooper) {
        this.mDirectCallingService = null;
        this.mMessageRemindService = null;
        this.mWaveDetectService = null;
        this.mProximityAcrossService = null;
        this.mPocketModeService = null;
        this.mScreenOffWakeupService = null;
        this.mPhoneAcrossService = null;
        this.mShakeDetectService = null;
        this.mShakeDetectServiceTwo = null;
        this.mMoveService = null;
        this.mPhonePickUpService = null;
        this.mPhoneScreenDownService = null;
        this.mPhoneScreenDownPickUpService = null;
        this.mGestureService = null;
        this.mRaiseUpWakeService = null;
        this.mMotionRecognitionHandler = null;
        this.mNeedVibrator = true;
        this.mAllConfig = null;
        this.mVivoFrameworkFactory = null;
        this.mICallBack = new Binder();
        synchronized (this) {
            this.mAllConfig = new AllConfig();
            this.mMotionRecognitionMainLooper = MainLooper;
            this.mDirectCallingService = DirectCallingService.getInstance();
            this.mMessageRemindService = MessageRemindService.getInstance();
            this.mWaveDetectService = WaveDetectService.getInstance();
            this.mProximityAcrossService = ProximityAcrossService.getInstance();
            this.mPocketModeService = PocketModeService.getInstance();
            if (AllConfig.mIsShakeTwo) {
                this.mShakeDetectServiceTwo = ShakeDetectServiceTwo.getInstance();
            } else {
                this.mShakeDetectService = ShakeDetectService.getInstance();
            }
            this.mScreenOffWakeupService = ScreenOffWakeupService.getInstance();
            this.mPhoneAcrossService = PhoneAcrossService.getInstance();
            this.mMoveService = MoveService.getInstance();
            this.mPhonePickUpService = PhonePickUpService.getInstance();
            this.mPhoneScreenDownService = PhoneScreenDownService.getInstance();
            this.mPhoneScreenDownPickUpService = PhoneScreenDownPickUpService.getInstance();
            this.mGestureService = GestureService.getInstance();
            this.mRaiseUpWakeService = RaiseUpWakeService.getInstance();
            if (this.mMotionRecognitionLooper == null) {
                mMotionRecognitionThead = new MotionRecognitionThead();
                mMotionRecognitionThead.start();
            }
            this.mMotionRecognitionLooper = mMotionRecognitionThead.getLooper();
            this.mMotionRecognitionHandler = new MotionRecognitionHandler(this.mMotionRecognitionLooper);
        }
    }

    private boolean enableMotionRecognitionLocked(Context context, int actionType) throws IOException {
        Iterator<MotionRecognitionListenerClass> it = sListenersClassList.iterator();
        while (it.hasNext()) {
            MotionRecognitionListenerClass i = it.next();
            if (i.hasActionType(actionType)) {
                boolean isPowerSave = SystemProperties.getBoolean("sys.super_power_save", false);
                if (isPowerSave && (actionType == 1 || actionType == 4 || actionType == 25)) {
                    VLog.d(TAG, "isPowerSave:" + isPowerSave + ",actionType:" + actionType);
                    return true;
                }
                switch (actionType) {
                    case 1:
                        this.mDirectCallingService.startMotionRecognitionService(context, this.mMotionRecognitionHandler);
                        break;
                    case 2:
                        this.mMessageRemindService.startMotionRecognitionService(context, this.mMotionRecognitionHandler);
                        break;
                    case 3:
                        this.mWaveDetectService.startMotionRecognitionService(context, this.mMotionRecognitionHandler);
                        break;
                    case 4:
                        this.mProximityAcrossService.startMotionRecognitionService(context, this.mMotionRecognitionHandler);
                        break;
                    case 6:
                        this.mPocketModeService.startMotionRecognitionService(context, this.mMotionRecognitionHandler);
                        break;
                    case 7:
                        if (AllConfig.mIsShakeTwo) {
                            this.mShakeDetectServiceTwo.startMotionRecognitionService(context, this.mMotionRecognitionHandler);
                            break;
                        } else {
                            this.mShakeDetectService.startMotionRecognitionService(context, this.mMotionRecognitionHandler);
                            break;
                        }
                    case 8:
                        this.mScreenOffWakeupService.startMotionRecognitionService(context, this.mMotionRecognitionHandler);
                        break;
                    case 9:
                        this.mPhoneAcrossService.startMotionRecognitionService(context, this.mMotionRecognitionHandler);
                        break;
                    case 19:
                        this.mMoveService.startMotionRecognitionService(context, this.mMotionRecognitionHandler);
                        break;
                    case 20:
                        this.mPhonePickUpService.startMotionRecognitionService(context, this.mMotionRecognitionHandler);
                        break;
                    case 21:
                        this.mPhoneScreenDownService.startMotionRecognitionService(context, this.mMotionRecognitionHandler);
                        break;
                    case 24:
                        this.mPhoneScreenDownPickUpService.startMotionRecognitionService(context, this.mMotionRecognitionHandler);
                        break;
                    case 25:
                        this.mRaiseUpWakeService.startMotionRecognitionService(context, this.mMotionRecognitionHandler);
                        break;
                    case 80:
                        this.mGestureService.startMotionRecognitionService(context, this.mMotionRecognitionHandler);
                        break;
                }
            }
        }
        return true;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private boolean disableMotionRecognitionLocked(Context context, int actionType) throws IOException {
        Iterator<MotionRecognitionListenerClass> it = sListenersClassList.iterator();
        while (it.hasNext()) {
            MotionRecognitionListenerClass i = it.next();
            if (i.hasActionType(actionType)) {
                VLog.d(TAG, "Still has action: " + actionType + "not disable");
                return true;
            }
        }
        switch (actionType) {
            case 1:
                this.mDirectCallingService.stopMotionRecognitionService();
                return true;
            case 2:
                this.mMessageRemindService.stopMotionRecognitionService();
                return true;
            case 3:
                this.mWaveDetectService.stopMotionRecognitionService();
                return true;
            case 4:
                this.mProximityAcrossService.stopMotionRecognitionService();
                return true;
            case 6:
                this.mPocketModeService.stopMotionRecognitionService();
                return true;
            case 7:
                if (AllConfig.mIsShakeTwo) {
                    this.mShakeDetectServiceTwo.stopMotionRecognitionService();
                } else {
                    this.mShakeDetectService.stopMotionRecognitionService();
                }
                return true;
            case 8:
                this.mScreenOffWakeupService.stopMotionRecognitionService();
                return true;
            case 9:
                this.mPhoneAcrossService.stopMotionRecognitionService();
                return true;
            case 19:
                this.mMoveService.stopMotionRecognitionService();
                return true;
            case 20:
                this.mPhonePickUpService.stopMotionRecognitionService();
                return true;
            case 21:
                this.mPhoneScreenDownService.stopMotionRecognitionService();
                return true;
            case 24:
                this.mPhoneScreenDownPickUpService.stopMotionRecognitionService();
                return true;
            case 25:
                this.mRaiseUpWakeService.stopMotionRecognitionService();
                return true;
            case 80:
                this.mGestureService.stopMotionRecognitionService();
                return true;
            default:
                return true;
        }
    }

    private boolean forceDisableMotionRecognition(Context context, int actionType) throws IOException {
        switch (actionType) {
            case 1:
                this.mDirectCallingService.stopMotionRecognitionService();
                break;
            case 2:
                this.mMessageRemindService.stopMotionRecognitionService();
                break;
            case 3:
                this.mWaveDetectService.stopMotionRecognitionService();
                break;
            case 4:
                this.mProximityAcrossService.stopMotionRecognitionService();
                break;
            case 6:
                this.mPocketModeService.stopMotionRecognitionService();
                break;
            case 7:
                if (AllConfig.mIsShakeTwo) {
                    this.mShakeDetectServiceTwo.stopMotionRecognitionService();
                    break;
                } else {
                    this.mShakeDetectService.stopMotionRecognitionService();
                    break;
                }
            case 8:
                this.mScreenOffWakeupService.stopMotionRecognitionService();
                break;
            case 9:
                this.mPhoneAcrossService.stopMotionRecognitionService();
                break;
            case 19:
                this.mMoveService.stopMotionRecognitionService();
                break;
            case 20:
                this.mPhonePickUpService.stopMotionRecognitionService();
                break;
            case 21:
                this.mPhoneScreenDownService.stopMotionRecognitionService();
                break;
            case 24:
                this.mPhoneScreenDownPickUpService.stopMotionRecognitionService();
                break;
            case 25:
                this.mRaiseUpWakeService.stopMotionRecognitionService();
                break;
            case 80:
                this.mGestureService.stopMotionRecognitionService();
                break;
        }
        return true;
    }

    private static IMotionManager checkService() {
        IBinder b = ServiceManager.checkService("motion_manager");
        IMotionManager service = IMotionManager.Stub.asInterface(b);
        return service;
    }

    public boolean isTopListener(MotionRecognitionListener listener) {
        boolean ret = false;
        int mDialerDirectCallRegistered = 0;
        List<String> clients = null;
        IMotionManager service = checkService();
        if (service != null) {
            try {
                clients = service.getClients();
            } catch (Exception e) {
                return ret;
            }
        }
        try {
            mDialerDirectCallRegistered = Settings.System.getInt(this.mMRMcontex.getContentResolver(), "bbk_dialerdirectcallregister_setting", 0);
            VLog.d(TAG, "dialer direct call has registered ornot: " + mDialerDirectCallRegistered);
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        if (clients == null || clients.size() <= 0) {
            return false;
        }
        String top = clients.get(0);
        if (!listener.toString().equals(top)) {
            return false;
        }
        if (mDialerDirectCallRegistered != 1) {
            return true;
        }
        ret = false;
        VLog.d(TAG, "dialer direct call has registered");
        return false;
    }

    public boolean registerMotionRecognitionListener(Context context, int actionType, MotionRecognitionListener listener, boolean needVibrator) {
        this.mNeedVibrator = needVibrator;
        return registerMotionRecognitionListenerInternal(context, actionType, 0, listener);
    }

    public boolean registerMotionRecognitionListener(Context context, int actionType, int wait, MotionRecognitionListener listener) {
        return registerMotionRecognitionListenerInternal(context, actionType, wait, listener);
    }

    public boolean registerMotionRecognitionListener(Context context, int actionType, MotionRecognitionListener listener) {
        return registerMotionRecognitionListenerInternal(context, actionType, 0, listener);
    }

    public boolean registerMotionRecognitionListenerInternal(Context context, int actionType, int wait, MotionRecognitionListener listener) {
        synchronized (sListenersClassList) {
            try {
                this.mVivoFrameworkFactory = VivoFrameworkFactory.getFrameworkFactoryImpl();
                if (this.mVivoFrameworkFactory != null) {
                    this.mVivoFrameworkFactory.getMotionManager().register(listener.toString(), context.getPackageName(), String.valueOf(actionType), this.mICallBack);
                }
            } catch (Exception e) {
            }
            MotionRecognitionListenerClass m = null;
            Iterator<MotionRecognitionListenerClass> it = sListenersClassList.iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                MotionRecognitionListenerClass i = it.next();
                if (i.getListener() == listener) {
                    m = i;
                    break;
                }
            }
            if (m == null) {
                MotionRecognitionListenerClass m2 = new MotionRecognitionListenerClass(listener, context, actionType, wait);
                sListenersClassList.add(m2);
                if (!sListenersClassList.isEmpty()) {
                    enableMotionRecognitionLocked(context, actionType);
                }
            } else if (!m.hasActionType(actionType) || actionType == 80) {
                m.addActionType(actionType);
                enableMotionRecognitionLocked(context, actionType);
            }
        }
        this.mMRMcontex = context;
        if (actionType == 1 && listener != null && (listener.toString().contains("dialer") || listener.toString().contains("contacts") || listener.toString().contains("com.android.mms"))) {
            Settings.System.putInt(context.getContentResolver(), "bbk_dialerdirectcallregister_setting", 1);
            VLog.d(TAG, "register dialer direct call");
        }
        VLog.d(TAG, "registerMotionRecognitionListener " + actionType);
        return true;
    }

    public boolean unregisterMotionRecognitionListener(Context context, MotionRecognitionListener listener) {
        if (listener == null) {
            return false;
        }
        synchronized (sListenersClassList) {
            this.mVivoFrameworkFactory = VivoFrameworkFactory.getFrameworkFactoryImpl();
            try {
                if (this.mVivoFrameworkFactory != null) {
                    this.mVivoFrameworkFactory.getMotionManager().unregister(listener.toString());
                }
            } catch (Exception e) {
            }
            int size = sListenersClassList.size();
            int i = 0;
            while (true) {
                if (i >= size) {
                    break;
                }
                MotionRecognitionListenerClass m = sListenersClassList.get(i);
                if (m.getListener() != listener) {
                    i++;
                } else if (m.needWait == 0) {
                    sListenersClassList.remove(m);
                    Iterator<Integer> it = m.getActionTypes().iterator();
                    while (it.hasNext()) {
                        Integer actionType = it.next();
                        disableMotionRecognitionLocked(context, actionType.intValue());
                    }
                } else {
                    Iterator<Integer> it2 = m.getActionTypes().iterator();
                    while (it2.hasNext()) {
                        Integer actionType2 = it2.next();
                        forceDisableMotionRecognition(context, actionType2.intValue());
                    }
                    m.needDelete = 1;
                }
            }
        }
        VLog.d(TAG, "unregisterMotionRecognitionListener");
        return true;
    }

    public boolean unregisterMotionRecognitionListener(Context context, int actionType, MotionRecognitionListener listener) {
        if (listener == null) {
            return false;
        }
        synchronized (sListenersClassList) {
            IMotionManager service = checkService();
            if (service != null) {
                try {
                    service.unregister(listener.toString());
                } catch (Exception e) {
                }
            }
            int size = sListenersClassList.size();
            int i = 0;
            while (true) {
                if (i >= size) {
                    break;
                }
                MotionRecognitionListenerClass m = sListenersClassList.get(i);
                if (m.getListener() != listener) {
                    i++;
                } else {
                    Iterator<Integer> it = m.getActionTypes().iterator();
                    while (true) {
                        if (!it.hasNext()) {
                            break;
                        }
                        Integer mactionType = it.next();
                        if (mactionType.intValue() == actionType) {
                            if (m.removeActionType(actionType) == 0) {
                                sListenersClassList.remove(m);
                                VLog.d(TAG, "unregisterMotionRecognitionListener type last");
                            }
                            disableMotionRecognitionLocked(context, mactionType.intValue());
                        }
                    }
                }
            }
        }
        if (actionType == 1 && (listener.toString().contains("dialer") || listener.toString().contains("contacts"))) {
            Settings.System.putInt(context.getContentResolver(), "bbk_dialerdirectcallregister_setting", 0);
            VLog.d(TAG, "unregister dialer direct call");
        }
        VLog.d(TAG, "unregisterMotionRecognitionListener type: " + actionType);
        return true;
    }

    public static void loadGestureLib() {
        GestureService.loadGestureLib();
    }
}
