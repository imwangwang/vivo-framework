package com.vivo.clipboard.remote;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.clipboard.VivoSupClipData;
import com.vivo.clipboard.VivoSupClipboardCoreThread;
import com.vivo.common.utils.VLog;
import com.vivo.cowork.callback.IDeviceStatusListener;
import com.vivo.cowork.callback.IInstantDataListener;
import com.vivo.cowork.callback.IServiceConnectCallback;
import com.vivo.cowork.callback.IVdfsSelfKillListener;
import com.vivo.cowork.device.DeviceInfo;
import com.vivo.cowork.device.DeviceManager;
import com.vivo.cowork.distributed.data.DistributedInsDataManager;
import com.vivo.cowork.distributed.file.DistributedFileManager;
import com.vivo.cowork.sdk.CoWorkKit;
import com.vivo.cowork.vdfskill.VdfsSelfKillManager;
import com.vivo.rms.common.RefreshRateRequester;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.function.BiConsumer;
import vivo.app.clipboard.VcdUtils;

/* loaded from: classes.dex */
public class VSupClipboardCoWorkImpl {
    public static final String CLIPBOARD_WHAT = "clipboard";
    private static final boolean DEBUG = true;
    private static final String TAG = "VSupClipboardCoWorkImpl";
    private static VSupClipboardCoWorkImpl mInstance;
    private Handler mClipWorkHandler;
    private Context mContext;
    private DeviceManager mDeviceManager;
    private DistributedFileManager mDistributedFileManager;
    private IInstantDataListener mIInstantDataListener;
    private IVSiwtchStatusListener mIVSiwtchStatusListener;
    private DistributedInsDataManager mInsDataManager;
    private VdfsSelfKillManager mSelfKillManager;
    private boolean isConnected = false;
    private ClipWorkData mSendClipWorkData = null;
    private ClipWorkData mPendingClipWorkData = null;
    private DeviceOpt mOwnerDevice = null;
    private boolean mAllowSelfKill = true;
    private boolean mIsNeedRegistInstantDataListener = false;
    private IDeviceStatusListener mDeviceStatusListener = new IDeviceStatusListener() { // from class: com.vivo.clipboard.remote.VSupClipboardCoWorkImpl.2
        public void onCapabilityChange(DeviceInfo device, int capability, int capabilityStatus) {
            VLog.d(VSupClipboardCoWorkImpl.TAG, "onCapabilityChange device:" + device);
        }

        public void onConnectChange(DeviceInfo device, int connectType, int connectStatus) {
            VLog.d(VSupClipboardCoWorkImpl.TAG, "onConnectChange device:" + device.getDeviceId() + " connectType: " + connectType + " connectStatus:" + connectStatus);
            if (connectStatus == 101) {
                if (!VSupClipboardCoWorkImpl.this.mDevices.containsKey(device.getDeviceId())) {
                    DeviceOpt deviceOpt = VSupClipboardCoWorkImpl.this.new DeviceOpt(device);
                    deviceOpt.setConnected(connectType);
                    VSupClipboardCoWorkImpl.this.mDevices.put(device.getDeviceId(), deviceOpt);
                    VSupClipboardCoWorkImpl.this.countDown(device.getDeviceId());
                    VSupClipboardCoWorkImpl.this.trySendClipData(deviceOpt);
                } else {
                    DeviceOpt con = (DeviceOpt) VSupClipboardCoWorkImpl.this.mDevices.get(device.getDeviceId());
                    if (con != null) {
                        con.setConnected(connectType);
                        con.setCapability(device.getCapability());
                        con.resetSwitchStatus();
                    }
                }
                if (VSupClipboardCoWorkImpl.this.mDeviceManager != null) {
                    VSupClipboardCoWorkImpl.this.mDeviceManager.setHeartInternal(2, 5);
                }
            } else {
                DeviceOpt remove = (DeviceOpt) VSupClipboardCoWorkImpl.this.mDevices.get(device.getDeviceId());
                if (remove != null) {
                    remove.clearConnected(connectType);
                }
            }
            DeviceOpt debug = (DeviceOpt) VSupClipboardCoWorkImpl.this.mDevices.get(device.getDeviceId());
            VLog.d(VSupClipboardCoWorkImpl.TAG, "connect change device opt:" + (debug != null ? debug.toString() : " is null "));
        }

        public void onDiscoveryChange(DeviceInfo device, int discoveryType, int discoveryStatus) {
            VLog.d(VSupClipboardCoWorkImpl.TAG, "onDiscoveryChange device:" + device);
        }

        public void onSwitchChange(DeviceInfo device, int switchType, int switchStatus) {
            DeviceOpt opt = (DeviceOpt) VSupClipboardCoWorkImpl.this.mDevices.get(device.getDeviceId());
            VLog.d(VSupClipboardCoWorkImpl.TAG, "onSwitch change device:" + device.getDeviceId() + " switchType：" + switchType + " switchStatus:" + switchStatus + " opt:" + (opt != null ? opt.toString() : " is null"));
            if (opt != null) {
                opt.setSwitchChanged(switchType, switchStatus);
                opt.setCapability(device.getCapability());
            }
            if (VSupClipboardCoWorkImpl.this.mIVSiwtchStatusListener != null && switchStatus == 2) {
                VSupClipboardCoWorkImpl.this.mIVSiwtchStatusListener.onSwitchChange(device, switchType, switchStatus);
            }
        }

        public void onLocalSwitchChange(int switchType, int switchStatus) {
            VLog.d(VSupClipboardCoWorkImpl.TAG, "onLocalSwitchChange switchType:" + switchType + " switchStatus:" + switchStatus + " mOwnerDevice:" + (VSupClipboardCoWorkImpl.this.mOwnerDevice != null ? VSupClipboardCoWorkImpl.this.mOwnerDevice.toString() : "is null"));
            if (VSupClipboardCoWorkImpl.this.mOwnerDevice != null) {
                VSupClipboardCoWorkImpl.this.mOwnerDevice.setSwitchChanged(switchType, switchStatus);
            }
            if (VSupClipboardCoWorkImpl.this.mIVSiwtchStatusListener != null && switchStatus == 2) {
                VSupClipboardCoWorkImpl.this.mIVSiwtchStatusListener.onLocalSwitchChange(switchType, switchStatus);
            }
        }

        public void onDeviceStatus(DeviceInfo device, int connectType, int connectStatus) {
            VLog.d(VSupClipboardCoWorkImpl.TAG, "onDeviceStatus device:" + device);
        }
    };
    private IVdfsSelfKillListener mVdfsSelfKillListener = new IVdfsSelfKillListener() { // from class: com.vivo.clipboard.remote.VSupClipboardCoWorkImpl.3
        public int onVdfsKill(int code) {
            VLog.d(VSupClipboardCoWorkImpl.TAG, "vdfs kill self:" + code + " AllowSelfKill:" + VSupClipboardCoWorkImpl.this.mAllowSelfKill);
            if (VSupClipboardCoWorkImpl.this.mAllowSelfKill) {
                VSupClipboardCoWorkImpl.this.stopCoWork();
                return 0;
            }
            return -1;
        }
    };
    private HashMap<String, DeviceOpt> mDevices = new HashMap<>();
    private HashMap<String, CountDownLatch> mConnectSignal = new HashMap<>();

    public interface IVSiwtchStatusListener {
        void onLocalSwitchChange(int i, int i2);

        void onSwitchChange(DeviceInfo deviceInfo, int i, int i2);
    }

    private VSupClipboardCoWorkImpl(Context context, Handler handler) {
        this.mClipWorkHandler = null;
        this.mContext = null;
        this.mClipWorkHandler = new ClipWorkHandler(handler.getLooper());
        this.mContext = context;
    }

    public static VSupClipboardCoWorkImpl getInstance(Context context, Handler handler) {
        if (mInstance == null) {
            synchronized (VSupClipboardCoWorkImpl.class) {
                if (mInstance == null) {
                    mInstance = new VSupClipboardCoWorkImpl(context, handler);
                }
            }
        }
        return mInstance;
    }

    public void sendClipData(VivoSupClipData clipData) {
        if (clipData != null) {
            this.mClipWorkHandler.removeMessages(ClipWorkHandler.MSG_SEND_DATA);
            this.mPendingClipWorkData = new ClipWorkData(clipData);
            VLog.d(TAG, " start send copy data:" + clipData.toString());
            disAllowSelfKill();
            startCoWorkIfNeed();
            trySendClipData();
        }
    }

    public void sendClipData(VivoSupClipData clipData, IInstantDataListener listener) {
        if (this.mIInstantDataListener == null) {
            this.mIInstantDataListener = listener;
        }
        sendClipData(clipData);
    }

    public void recvClipData(IInstantDataListener listener) {
        if (this.mIInstantDataListener == null) {
            this.mIInstantDataListener = listener;
        }
        VLog.d(TAG, " recv clip data mInsDataManager:" + this.mInsDataManager + " isConnected:" + this.isConnected);
        disAllowSelfKill();
        startCoWorkIfNeed();
    }

    public void startCoWorkByLoadClipData(String deviceId) {
        if (!this.isConnected) {
            this.mConnectSignal.put(deviceId, new CountDownLatch(1));
        }
        disAllowSelfKill();
        startCoWorkIfNeed();
    }

    public DeviceOpt getLocalDevice() {
        return this.mOwnerDevice;
    }

    public DeviceOpt getOwner() {
        return this.mOwnerDevice;
    }

    private void startCoWorkIfNeed() {
        VLog.d(TAG, " startCoWorkIfNeed isConnected:" + this.isConnected);
        if (!this.isConnected) {
            startCoWork();
        } else if (this.mIsNeedRegistInstantDataListener) {
            registerIntantDataListener();
        }
    }

    private void startCoWork() {
        VLog.d(TAG, " startCoWork");
        onStart();
    }

    private void onStart() {
        VLog.d(TAG, " onCoWorkConnected onStart");
        CoWorkKit.getInstance().connectService(this.mContext.getApplicationContext(), new IServiceConnectCallback() { // from class: com.vivo.clipboard.remote.VSupClipboardCoWorkImpl.1
            public void onConnectFailed(int errorCode) {
                VLog.d(VSupClipboardCoWorkImpl.TAG, "cowork onConnectFailed errorCode:" + errorCode);
                VSupClipboardCoWorkImpl.this.onStop();
            }

            public void onConnected() {
                VLog.d(VSupClipboardCoWorkImpl.TAG, "cowork onConnected ");
                VSupClipboardCoWorkImpl.this.mDevices.clear();
                VSupClipboardCoWorkImpl.this.isConnected = true;
                VSupClipboardCoWorkImpl.this.mDeviceManager = CoWorkKit.getInstance().getKitService("DeviceManager");
                VSupClipboardCoWorkImpl.this.mInsDataManager = CoWorkKit.getInstance().getKitService("DistributedInstantData");
                VSupClipboardCoWorkImpl.this.mDistributedFileManager = CoWorkKit.getInstance().getKitService("DistributedFileManager");
                VSupClipboardCoWorkImpl.this.mSelfKillManager = CoWorkKit.getInstance().getKitService("VdfsKillManager");
                Message msg = Message.obtain(VSupClipboardCoWorkImpl.this.mClipWorkHandler, ClipWorkHandler.MSG_CONNECTED);
                msg.sendToTarget();
            }

            public void onDisconnect() {
                VLog.d(VSupClipboardCoWorkImpl.TAG, "cowork onDisconnect ");
                VSupClipboardCoWorkImpl.this.onStop();
            }

            public void onLinkToDeath() {
                VLog.d(VSupClipboardCoWorkImpl.TAG, "cowork onLinkToDeath ");
                VSupClipboardCoWorkImpl.this.onDeath();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopCoWork() {
        VLog.d(TAG, " stopCoWork");
        CoWorkKit.getInstance().disConnectService();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onStop() {
        VLog.d(TAG, " onCoWorkConnected onStop");
        this.isConnected = false;
        if (this.mDeviceManager != null) {
            this.mDeviceManager.stopDiscovery(2, this.mDeviceStatusListener);
            this.mDeviceManager = null;
        }
        if (this.mInsDataManager != null && this.mIInstantDataListener != null) {
            this.mInsDataManager.unregisterInstantDataListener(2, this.mIInstantDataListener);
        }
        this.mInsDataManager = null;
        this.mIInstantDataListener = null;
        if (this.mSelfKillManager != null) {
            this.mSelfKillManager.unregisterVdfsKillListener(this.mVdfsSelfKillListener);
            this.mSelfKillManager = null;
        }
        this.mDevices.clear();
        this.mOwnerDevice = null;
        this.mAllowSelfKill = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onDeath() {
        VLog.d(TAG, " onCoWorkConnected onDeath");
        this.isConnected = false;
        this.mDeviceManager = null;
        this.mInsDataManager = null;
        this.mIInstantDataListener = null;
        this.mSelfKillManager = null;
        this.mDevices.clear();
        this.mOwnerDevice = null;
        this.mAllowSelfKill = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onCoWorkConnected() {
        VLog.d(TAG, " onCoWorkConnected deviceManager:" + this.mDeviceManager + " mInsDataManager:" + this.mInsDataManager + " mIInstantDataListener:" + this.mIInstantDataListener);
        if (this.mDeviceManager != null) {
            List<DeviceInfo> deviceList = this.mDeviceManager.getAllDeviceList();
            addDeviceInfo(deviceList);
            this.mDeviceManager.startDiscovery(2, 352, 33, this.mDeviceStatusListener);
            this.mOwnerDevice = new DeviceOpt(this.mDeviceManager.getLocalDevice(), true);
            countDown(deviceList);
        }
        registerIntantDataListener();
        if (this.mSelfKillManager != null) {
            this.mSelfKillManager.registerVdfsKillListener(this.mVdfsSelfKillListener);
        }
        trySendClipData();
    }

    public DistributedFileManager getDistributedFileManager() {
        return this.mDistributedFileManager;
    }

    public boolean isDeviceConnect(String deviceId) {
        DeviceOpt opt = this.mDevices.get(deviceId);
        return opt != null && opt.isConnected();
    }

    private void addDeviceInfo(List<DeviceInfo> deviceList) {
        if (deviceList != null && deviceList.size() > 0) {
            for (int i = 0; i < deviceList.size(); i++) {
                DeviceInfo device = deviceList.get(i);
                if (device != null && !this.mDevices.containsKey(device.getDeviceId())) {
                    DeviceOpt deviceOpt = new DeviceOpt(device);
                    this.mDevices.put(device.getDeviceId(), deviceOpt);
                    VLog.d(TAG, "add device info device:" + deviceOpt.toString());
                }
            }
        }
    }

    private void registerIntantDataListener() {
        VLog.d(TAG, " register Data Listener mInsDataManager:" + this.mInsDataManager + " mIInstantDataListener:" + this.mIInstantDataListener);
        if (this.mInsDataManager != null && this.mIInstantDataListener != null) {
            int ret = this.mInsDataManager.registerInstantDataListener(2, this.mIInstantDataListener);
            VLog.d(TAG, " register Data Listener Ret:" + ret);
            this.mIsNeedRegistInstantDataListener = false;
            return;
        }
        this.mIsNeedRegistInstantDataListener = true;
    }

    private void trySendClipData() {
        if (this.isConnected) {
            if (this.mPendingClipWorkData != null) {
                this.mSendClipWorkData = this.mPendingClipWorkData;
                this.mPendingClipWorkData = null;
            }
            sendData(new ArrayList(this.mDevices.values()), this.mSendClipWorkData);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void trySendClipData(DeviceOpt deviceOpt) {
        if (this.isConnected) {
            if (this.mPendingClipWorkData != null) {
                this.mSendClipWorkData = this.mPendingClipWorkData;
                this.mPendingClipWorkData = null;
            }
            sendData(deviceOpt, this.mSendClipWorkData);
        }
    }

    private void sendData(DeviceOpt deviceOpt, ClipWorkData clipData) {
        VLog.d(TAG, " send Data deviceId: " + (deviceOpt != null ? deviceOpt.getDeviceId() : "is null") + " clipData: " + (clipData != null ? clipData.toString() : "is null"));
        if (deviceOpt != null && clipData != null) {
            Message msg = Message.obtain(this.mClipWorkHandler, ClipWorkHandler.MSG_SEND_DATA);
            msg.obj = new ClipMsgBean(deviceOpt, clipData);
            msg.sendToTarget();
        }
    }

    private void sendData(List<DeviceOpt> devices, ClipWorkData clipData) {
        VLog.d(TAG, "send Data device size: " + (devices != null ? Integer.valueOf(devices.size()) : " is null"));
        if (devices != null && devices.size() > 0 && clipData != null) {
            Message msg = Message.obtain(this.mClipWorkHandler, ClipWorkHandler.MSG_SEND_DATA);
            msg.obj = new ClipMsgBean(devices, clipData);
            msg.sendToTarget();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendDataLocked(final ClipMsgBean clipMsg) {
        VivoSupClipboardCoreThread.getInstance().submit(new Runnable() { // from class: com.vivo.clipboard.remote.VSupClipboardCoWorkImpl.4
            @Override // java.lang.Runnable
            public void run() throws IOException {
                VSupClipboardCoWorkImpl.this.sendDataInternal(clipMsg);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendDataInternal(ClipMsgBean clipMsg) throws IOException {
        VLog.d(TAG, " send data internal clipMsg:" + clipMsg.toString());
        String data = null;
        try {
            data = VivoSupJsonWrap.writeClipDataJson(this.mContext, this.mOwnerDevice.mDeviceInfo, clipMsg.mData.getClipData());
        } catch (Exception e) {
            VLog.d(TAG, " write clipData error:" + e.getMessage());
        }
        if (data != null) {
            Bundle bundle = new Bundle();
            bundle.putString("what", CLIPBOARD_WHAT);
            bundle.putByteArray("data", data.getBytes(StandardCharsets.UTF_8));
            if (this.mInsDataManager == null) {
                this.mInsDataManager = CoWorkKit.getInstance().getKitService("DistributedInstantData");
            }
            VLog.d(TAG, " send data internal mInsDataManager:" + this.mInsDataManager);
            if (this.mInsDataManager != null) {
                List<DeviceOpt> devices = clipMsg.mDevices;
                for (int i = 0; i < devices.size(); i++) {
                    DeviceOpt deviceOpt = devices.get(i);
                    if (deviceOpt != null) {
                        DeviceInfo deviceInfo = deviceOpt.mDeviceInfo;
                        String deviceId = deviceInfo.getDeviceId();
                        if (!deviceOpt.isConnected()) {
                            VLog.d(TAG, "device is not connect, skip deviceId:" + deviceId + " deviceOpt: " + deviceOpt.toString());
                        } else {
                            if (!deviceOpt.capClipboardEnable()) {
                                VLog.d(TAG, "device clipboard capability is not enable, skip deviceId:" + deviceId + " deviceOpt: " + deviceOpt.toString());
                            }
                            if (!clipMsg.mData.isNeedSend(deviceId)) {
                                VLog.d(TAG, " Ins data manager send skip deviceId:" + deviceId);
                            } else {
                                this.mInsDataManager.wakeUp(2, deviceId, CLIPBOARD_WHAT);
                                int resCode = this.mInsDataManager.sendData(2, deviceId, bundle);
                                VLog.d(TAG, " Ins data manager send data resCode:" + resCode + " deviceId:" + deviceId);
                                vcd_l(deviceInfo, clipMsg.mData.getClipData(), resCode);
                                if (resCode == 0) {
                                    clipMsg.mData.addSendDevice(deviceId);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void vcd_l(DeviceInfo deviceInfo, VivoSupClipData clipData, int resCode) {
        if (this.mOwnerDevice != null && deviceInfo != null && clipData != null) {
            HashMap<String, String> vcd_send = new HashMap<>();
            vcd_send.put("original_equ", resetDeviceType(this.mOwnerDevice.getDeviceType()));
            vcd_send.put("target_equ", resetDeviceType(deviceInfo.getDeviceType()));
            vcd_send.put("file_type", resetFileType(clipData.getType()));
            vcd_send.put("result", resCode == 0 ? "1" : String.valueOf(resCode));
            VcdUtils.vcd_lc_1(this.mContext, "F302", "F302|10015", vcd_send);
        }
    }

    private String resetDeviceType(int type) {
        switch (type) {
            case 32:
                return "1";
            case 64:
                return "3";
            case 256:
                return "2";
            default:
                return "0";
        }
    }

    private String resetFileType(int type) {
        switch (type) {
            case 1:
                return "1";
            case 2:
            case 3:
                return "2";
            case 4:
                return "3";
            case 5:
            case 6:
            case 7:
            default:
                return "0";
            case 8:
                return "4";
        }
    }

    private void disAllowSelfKill() {
        this.mAllowSelfKill = false;
        this.mClipWorkHandler.removeMessages(ClipWorkHandler.MSG_RESET_SELFKILL);
        VLog.d(TAG, "reset allow self kill");
        Message msg = Message.obtain(this.mClipWorkHandler, ClipWorkHandler.MSG_RESET_SELFKILL);
        this.mClipWorkHandler.sendMessageDelayed(msg, 40000L);
    }

    public CountDownLatch getConnectSignal(String deviceId) {
        return this.mConnectSignal.get(deviceId);
    }

    public void setIVSiwtchStatusListener(IVSiwtchStatusListener listener) {
        this.mIVSiwtchStatusListener = listener;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void countDown(String deviceId) {
        CountDownLatch latch = this.mConnectSignal.get(deviceId);
        VLog.d(TAG, "countDown deviceId：" + deviceId);
        if (latch != null) {
            latch.countDown();
        }
    }

    private void countDown(List<DeviceInfo> deviceList) {
        if (deviceList != null && deviceList.size() > 0) {
            List<DeviceInfo> tempList = new ArrayList<>();
            tempList.addAll(deviceList);
            for (int i = 0; i < tempList.size(); i++) {
                countDown(tempList.get(i).getDeviceId());
            }
        }
    }

    private void countDown() {
        this.mConnectSignal.forEach(new BiConsumer() { // from class: com.vivo.clipboard.remote.VSupClipboardCoWorkImpl$$ExternalSyntheticLambda0
            @Override // java.util.function.BiConsumer
            public final void accept(Object obj, Object obj2) {
                ((CountDownLatch) obj2).countDown();
            }
        });
    }

    public DeviceOpt getDeviceOpt(String deviceId) {
        if (deviceId == null) {
            return null;
        }
        return this.mDevices.get(deviceId);
    }

    public class DeviceOpt {
        public static final int ACCOUNT_OUT = 1;
        public static final int CLIPBOARD_OFF = 3;
        public static final int HANDOFF_OFF = 4;
        public static final int WIFI_OFF = 2;
        private int mCapability;
        private int mConnectType;
        public DeviceInfo mDeviceInfo;
        private boolean mIsOwner;
        public int mSwitchStatus;

        public DeviceOpt(DeviceInfo deviceInfo) {
            this.mConnectType = 0;
            this.mSwitchStatus = RefreshRateRequester.FP_ARG2_FLAGS_MASK;
            this.mIsOwner = false;
            this.mCapability = 0;
            this.mDeviceInfo = deviceInfo;
            this.mConnectType = deviceInfo.getConnectType();
            this.mCapability = deviceInfo.getCapability();
        }

        public DeviceOpt(DeviceInfo deviceInfo, boolean owner) {
            this.mConnectType = 0;
            this.mSwitchStatus = RefreshRateRequester.FP_ARG2_FLAGS_MASK;
            this.mIsOwner = false;
            this.mCapability = 0;
            this.mDeviceInfo = deviceInfo;
            this.mIsOwner = owner;
            this.mConnectType = deviceInfo.getConnectType();
            this.mCapability = deviceInfo.getCapability();
        }

        public String getDeviceId() {
            return this.mDeviceInfo.getDeviceId();
        }

        public int getDeviceType() {
            return this.mDeviceInfo.getDeviceType();
        }

        public void setConnected(int connectType) {
            this.mConnectType |= connectType;
        }

        public void setCapability(int capability) {
            this.mCapability = capability;
        }

        public void clearConnected(int connectType) {
            this.mConnectType &= ~connectType;
        }

        public boolean isConnected() {
            return this.mConnectType != 0;
        }

        public boolean capbilityEnable(int capMask) {
            VLog.d(VSupClipboardCoWorkImpl.TAG, "capability :" + this.mCapability + " capMask:" + capMask);
            return (this.mCapability & capMask) == capMask;
        }

        public boolean capClipboardEnable() {
            return capbilityEnable(8);
        }

        public void setSwitchChanged(int type, int status) {
            VLog.d(VSupClipboardCoWorkImpl.TAG, "change mSwitchStatus:" + this.mSwitchStatus + " type:" + type + " status:" + status);
            if (status == 1) {
                this.mSwitchStatus |= type;
            } else {
                type = ~type;
                this.mSwitchStatus &= type;
            }
            VLog.d(VSupClipboardCoWorkImpl.TAG, "change mSwitchStatus:" + this.mSwitchStatus + " type:" + type);
        }

        public int checkSwitchStatus() {
            VLog.d(VSupClipboardCoWorkImpl.TAG, "check device status:" + toString());
            if (this.mSwitchStatus == 65535) {
                return 0;
            }
            if ((this.mSwitchStatus & 2) == 0) {
                return 1;
            }
            if ((this.mSwitchStatus & 8) == 0) {
                return 2;
            }
            if ((this.mSwitchStatus & 512) == 0) {
                return 3;
            }
            return (this.mSwitchStatus & 8192) == 0 ? 4 : 0;
        }

        public void resetSwitchStatus() {
            this.mSwitchStatus = RefreshRateRequester.FP_ARG2_FLAGS_MASK;
        }

        public boolean isClipboardEnable() {
            VLog.d(VSupClipboardCoWorkImpl.TAG, "clipboard enable:" + this.mSwitchStatus);
            if ((this.mSwitchStatus & 512) == 0 || (this.mSwitchStatus & 8192) == 0) {
                return false;
            }
            return true;
        }

        public boolean isDeviceEnable() {
            return this.mSwitchStatus == 65535;
        }

        public int getSwitchStatus() {
            return this.mSwitchStatus;
        }

        public String toString() {
            StringBuilder b = new StringBuilder(128);
            b.append("DeviceOpt { ");
            toShortString(b);
            b.append(" } ");
            return b.toString();
        }

        private void toShortString(StringBuilder b) {
            b.append(" mIsOwner ='" + this.mIsOwner + '\'');
            b.append(" deviceId ='" + this.mDeviceInfo.getDeviceId() + '\'');
            b.append(" isConnected ='" + isConnected() + '\'');
            b.append(" mConnectType ='" + this.mConnectType + '\'');
            b.append(" switchStatus ='" + this.mSwitchStatus + "' ==> " + String.format("%x", Integer.valueOf(this.mSwitchStatus)));
            b.append(" capability ='" + this.mCapability + "' ==> " + String.format("%x", Integer.valueOf(this.mCapability)));
        }
    }

    public class ClipMsgBean {
        public ClipWorkData mData;
        public List<DeviceOpt> mDevices = new ArrayList();

        public ClipMsgBean(List<DeviceOpt> devices, ClipWorkData data) {
            this.mDevices.addAll(devices);
            this.mData = data;
        }

        public ClipMsgBean(DeviceOpt device, ClipWorkData data) {
            this.mDevices.add(device);
            this.mData = data;
        }

        public String toString() {
            StringBuilder b = new StringBuilder(128);
            b.append("ClipMsgBean { ");
            toShortString(b);
            b.append(" } ");
            return b.toString();
        }

        public void toShortString(StringBuilder b) {
            b.append(" mData ='" + this.mData.toString() + '\'');
            b.append(" mDevices size: ='" + this.mDevices.size() + '\'');
            for (int i = 0; i < this.mDevices.size(); i++) {
                b.append(" deviceID: ='" + this.mDevices.get(i).getDeviceId() + '\'');
            }
        }
    }

    public class ClipWorkData {
        private VivoSupClipData mClipData;
        private HashSet<String> mSendDevice = new HashSet<>();
        private ArrayList<String> mPendingDevice = new ArrayList<>();

        public ClipWorkData(VivoSupClipData clipData) {
            this.mClipData = clipData;
        }

        public VivoSupClipData getClipData() {
            return this.mClipData;
        }

        public void addSendDevice(String deviceId) {
            this.mSendDevice.add(deviceId);
        }

        public boolean isNeedSend(String deviceId) {
            return (deviceId == null || this.mSendDevice.contains(deviceId)) ? false : true;
        }

        public String toString() {
            return this.mClipData != null ? this.mClipData.toString() : " null ";
        }
    }

    private class ClipWorkHandler extends Handler {
        public static final int MSG_CONNECTED = 1203;
        public static final int MSG_RECV_DATA = 1202;
        public static final int MSG_RESET_SELFKILL = 1204;
        public static final int MSG_SEND_DATA = 1201;

        public ClipWorkHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            VLog.d(VSupClipboardCoWorkImpl.TAG, "handle Message: " + msg.what);
            switch (msg.what) {
                case MSG_SEND_DATA /* 1201 */:
                    VSupClipboardCoWorkImpl.this.sendDataLocked((ClipMsgBean) msg.obj);
                    break;
                case MSG_RECV_DATA /* 1202 */:
                    break;
                case MSG_CONNECTED /* 1203 */:
                    VSupClipboardCoWorkImpl.this.onCoWorkConnected();
                    break;
                case MSG_RESET_SELFKILL /* 1204 */:
                    VSupClipboardCoWorkImpl.this.mAllowSelfKill = true;
                    break;
                default:
                    VLog.d(VSupClipboardCoWorkImpl.TAG, "ClipWorkHandler received unknown message " + msg.what);
                    break;
            }
        }
    }
}
