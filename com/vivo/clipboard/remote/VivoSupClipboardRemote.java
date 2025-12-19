package com.vivo.clipboard.remote;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.PersistableBundle;
import android.util.TimeUtils;
import com.vivo.clipboard.VivoSupClipConstans;
import com.vivo.clipboard.VivoSupClipData;
import com.vivo.common.utils.VLog;
import com.vivo.cowork.callback.IInstantDataListener;
import com.vivo.cowork.device.DeviceInfo;
import com.vivo.cowork.sdk.CoWorkKit;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/* loaded from: classes.dex */
public class VivoSupClipboardRemote {
    private static final String TAG = "VivoSupClipboardRemote";
    private CoWorkKit mCoWorkKit;
    private Context mContext;
    private InstantDataListenerImpl mRecvDataCallback = new InstantDataListenerImpl();
    private VSupClipboardCoWorkImpl mVCoWorkImpl;
    private VscRemoteHandler mVscRemoteHandler;

    public VivoSupClipboardRemote(Context context, Handler workHandler) {
        this.mContext = context;
        this.mVscRemoteHandler = new VscRemoteHandler(workHandler.getLooper());
        this.mVCoWorkImpl = VSupClipboardCoWorkImpl.getInstance(context, workHandler);
    }

    public void sendClipData(VivoSupClipData clipData) {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "send clip data clipData:" + clipData.toString());
        }
        boolean remote = false;
        ClipData clip = clipData.getClipData();
        if (clip != null && clip.getDescription().getExtras() != null) {
            PersistableBundle bundle = clip.getDescription().getExtras();
            remote = bundle.getInt("clipboard_remote", 0) == 1;
        }
        VLog.d(TAG, "send clip remote: " + remote);
        if (this.mVCoWorkImpl != null && !remote) {
            this.mVCoWorkImpl.sendClipData(clipData, this.mRecvDataCallback);
        }
    }

    public void recvClipData() {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "recv clip data clipData");
        }
        if (this.mVCoWorkImpl != null) {
            this.mVCoWorkImpl.recvClipData(this.mRecvDataCallback);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setPrimaryClip(ClipData clipData) {
        VLog.d(TAG, "SET primary Clip clipData:" + clipData);
        if (clipData != null) {
            ClipboardManager clip = (ClipboardManager) this.mContext.getSystemService(VSupClipboardCoWorkImpl.CLIPBOARD_WHAT);
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(TAG, "SET primary clip:" + clip);
            }
            if (clip != null) {
                ClipData oldData = clip.getPrimaryClip();
                if (oldData != null) {
                    ClipDescription oldDescription = oldData.getDescription();
                    ClipDescription clipDescription = clipData.getDescription();
                    if (oldDescription != null && clipDescription != null) {
                        long oldTimeStamp = oldDescription.getTimestamp();
                        long clipTimeStamp = clipDescription.getTimestamp();
                        VLog.d(TAG, "oldTimeStamp:" + oldTimeStamp + " oldTime:" + TimeUtils.logTimeOfDay(oldTimeStamp) + " clipTimeStamp:" + clipTimeStamp + " clipTime:" + TimeUtils.logTimeOfDay(clipTimeStamp));
                    }
                }
                clip.setPrimaryClip(clipData);
            }
        }
    }

    private class InstantDataListenerImpl implements IInstantDataListener {
        private InstantDataListenerImpl() {
        }

        public void onRec(String deviceId, Bundle bundle) throws IOException {
            int recv = bundle.getInt("recv");
            String what = bundle.getString("what");
            byte[] dataByte = bundle.getByteArray("data");
            String data = dataByte == null ? " null" : new String(dataByte, StandardCharsets.UTF_8);
            int dataFrom = bundle.getInt("from", 0);
            boolean clipboardEnable = VivoSupClipboardRemoteCtrl.isClipboardEnable(VivoSupClipboardRemote.this.mContext);
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(VivoSupClipboardRemote.TAG, "onRecv deviceId:" + deviceId + " what:" + what + " data:" + data + " recv:" + recv + " clipboardEnable:" + clipboardEnable + " dataFrom:" + dataFrom);
            }
            if (recv == 100 && clipboardEnable) {
                ClipData clipData = null;
                DeviceInfo localDevice = null;
                if (VivoSupClipboardRemote.this.mVCoWorkImpl != null) {
                    localDevice = VivoSupClipboardRemote.this.mVCoWorkImpl.getLocalDevice().mDeviceInfo;
                }
                try {
                    clipData = VivoSupJsonWrap.readClipDataJson(data, localDevice, dataFrom);
                } catch (Exception e) {
                    if (VivoSupClipConstans.DEBUG) {
                        VLog.d(VivoSupClipboardRemote.TAG, "onRecv read ClipData error: " + e.getMessage());
                    }
                }
                VivoSupClipboardRemote.this.setPrimaryClip(clipData);
            }
        }
    }

    private class VscRemoteHandler extends Handler {
        VscRemoteHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(VivoSupClipboardRemote.TAG, "handle Message: " + msg.what);
            }
            switch (msg.what) {
                case 1:
                    break;
                default:
                    VLog.d(VivoSupClipboardRemote.TAG, "VscRemoteHandler received unknown message " + msg.what);
                    break;
            }
        }
    }
}
