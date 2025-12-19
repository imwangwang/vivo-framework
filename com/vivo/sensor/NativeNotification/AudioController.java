package com.vivo.sensor.NativeNotification;

import android.content.Context;
import android.media.AudioFeatures;
import android.media.AudioManager;
import android.telephony.vturbo.VTurboNetworkConstants;
import android.util.SparseArray;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.common.RoBuild;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.info.InfoManager;
import com.vivo.sensor.proximity.ProxInfoManager;
import com.vivo.sensor.proximity.ProxStateController;
import java.util.concurrent.Executor;

/* loaded from: classes.dex */
class AudioController {
    private static final String RAS = "ReceiveAudioState";
    private static final String TAG = "NativeNotification";
    private static final String TRACKTAG = "TrackState";
    private static AudioController mInstance = null;
    private AudioFeatureCallback mAudioFeatureCallback;
    private AudioFeatures mAudioFeatures;
    private AudioManager mAudioManager;
    private AudioTrackStateCallback mAudioTrackStateCallback;
    private AudioFeatures mAudioTrackStateFeatures;
    private Context mContext;
    private SDCImpl mSDCImpl;
    private AudioServerStateCallback mServerStateCallback = new AudioServerStateCallback();
    private String mLastReceiveAudioSate = "";
    private SparseArray<Integer> mUidCountMap = new SparseArray<>();
    String[] blackList = {"AlarmClock", "com.android.BBKClock", "com.android.deskclock", "com.android.systemui"};
    private final String SMARTSHOT = "32768";

    public static synchronized AudioController getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new AudioController(context);
        }
        return mInstance;
    }

    private AudioController(Context context) {
        this.mAudioManager = null;
        this.mSDCImpl = null;
        this.mContext = context;
        if (BrightnessImpl.isUnderProx() || RoBuild.isReportBuiredPoint()) {
            setAudioSateCallBack();
            setAudioTrackStateCallBack();
        }
        if (BrightnessImpl.isUnderProx()) {
            this.mAudioManager = (AudioManager) context.getSystemService("audio");
            Executor exec = context.getMainExecutor();
            this.mAudioManager.setAudioServerStateCallback(exec, this.mServerStateCallback);
        }
        this.mSDCImpl = SDCImpl.getInstance(context);
    }

    private class AudioServerStateCallback extends AudioManager.AudioServerStateCallback {
        private AudioServerStateCallback() {
        }

        public void onAudioServerDown() {
            SElog.d(AudioController.TAG, "audio service dead");
            AudioController.this.notifyAudioServerState(0);
            AudioController.this.mAudioFeatures.unregisterAudioFeatureCallback(AudioController.this.mAudioFeatureCallback, AudioController.RAS, (Object) null);
            AudioController.this.mAudioTrackStateFeatures.unregisterAudioFeatureCallback(AudioController.this.mAudioTrackStateCallback, AudioController.TRACKTAG, (Object) null);
        }

        public void onAudioServerUp() {
            SElog.d(AudioController.TAG, "audio service recovered");
            AudioController.this.notifyAudioServerState(1);
            AudioController.this.mAudioFeatures.registerAudioFeatureCallback(AudioController.this.mAudioFeatureCallback, AudioController.RAS, (Object) null);
            AudioController.this.mAudioTrackStateFeatures.registerAudioFeatureCallback(AudioController.this.mAudioTrackStateCallback, AudioController.TRACKTAG, (Object) null);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyAudioServerState(int state) {
        ProximityNotification.getInstance(this.mContext).notifyAudioServerChanged(state);
    }

    private void setAudioSateCallBack() {
        try {
            this.mAudioFeatureCallback = new AudioFeatureCallback(this.mContext, RAS, new Object());
            this.mAudioFeatures = new AudioFeatures(this.mContext, RAS, (Object) null);
            this.mAudioFeatures.registerAudioFeatureCallback(this.mAudioFeatureCallback, RAS, (Object) null);
            SElog.d(TAG, "mAudioFeatures registerAudioFeatureCallback successed!");
        } catch (Exception e) {
            SElog.e(TAG, "construct error--Audio!");
        }
    }

    private class AudioFeatureCallback extends AudioFeatures.AudioFeatureCallback {
        AudioFeatureCallback(Context context, String arg0, Object obj) {
            super(context, arg0, obj);
        }

        public String onCallback(String ReceiveAudioState, Object obj) throws NumberFormatException {
            int audioDevice;
            SElog.d(AudioController.TAG, " ReceiveAudioStateCallback: " + ReceiveAudioState);
            if (AudioController.this.mLastReceiveAudioSate.equals(ReceiveAudioState)) {
                return "AudioController";
            }
            AudioController.this.mLastReceiveAudioSate = ReceiveAudioState;
            try {
                int statePosition = ReceiveAudioState.indexOf("state=");
                int devicePosition = ReceiveAudioState.indexOf("device=");
                int length = ReceiveAudioState.length();
                String state = ReceiveAudioState.substring(statePosition + 6, devicePosition - 1);
                String device = ReceiveAudioState.substring(devicePosition + 7, length - 1);
                int audioState = Integer.parseInt(state);
                if (AudioController.this.isEarpiece(device)) {
                    audioDevice = 1;
                } else if (AudioController.this.isSpeaker(device)) {
                    audioDevice = 2;
                } else if (AudioController.this.isHeadset(device)) {
                    audioDevice = 4;
                } else if (AudioController.this.isBluetooth(device)) {
                    audioDevice = 16;
                } else {
                    if (AudioController.this.isIgnoreDevice(device)) {
                        return "AudioController";
                    }
                    audioDevice = 0;
                }
                SElog.e(AudioController.TAG, "audioDevice = " + audioDevice + "  audioState = " + audioState);
                AudioController.this.notifyAudioState(audioDevice, audioState);
            } catch (Exception e) {
                SElog.e(AudioController.TAG, "parse receiveAudioState error.");
            }
            return "AudioController";
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyAudioState(int device, int state) {
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifyAudioState(device, state);
        }
        ProximityNotification.getInstance(this.mContext).audioStateChanged(device, state);
        InfoManager.getInstance(this.mContext).setAudioStateInfo(device, state);
        ProxStateController.getInstance().audioStateChange(state);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isEarpiece(String device) {
        if (device.equals("1")) {
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isSpeaker(String device) {
        if (device.equals("2")) {
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isHeadset(String device) {
        String[] headset = {"4", "6", "8", "10", "16384", "16386", "67108864"};
        for (String str : headset) {
            if (device.equals(str)) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isBluetooth(String device) {
        String[] bluetooth = {VTurboNetworkConstants.VALUE_SCENE_MEETING, "18", "128", "130"};
        for (String str : bluetooth) {
            if (device.equals(str)) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isIgnoreDevice(String device) {
        String[] ignoreDevice = {"32768", "65536"};
        for (String str : ignoreDevice) {
            if (device.equals(str)) {
                return true;
            }
        }
        return false;
    }

    private void setAudioTrackStateCallBack() {
        try {
            this.mAudioTrackStateCallback = new AudioTrackStateCallback(this.mContext, TRACKTAG, new Object());
            this.mAudioTrackStateFeatures = new AudioFeatures(this.mContext, TRACKTAG, (Object) null);
            this.mAudioTrackStateFeatures.registerAudioFeatureCallback(this.mAudioTrackStateCallback, TRACKTAG, (Object) null);
            SElog.d(TAG, "mAudioTrackStateFeatures registerAudioFeatureCallback successed!");
        } catch (Exception e) {
            SElog.e(TAG, "construct error--Audio!");
        }
    }

    private class AudioTrackStateCallback extends AudioFeatures.AudioFeatureCallback {
        AudioTrackStateCallback(Context context, String arg0, Object obj) {
            super(context, arg0, obj);
        }

        public String onCallback(String trackState, Object obj) throws NumberFormatException {
            SElog.d(AudioController.TAG, " AudioTrackStateCallback: " + trackState);
            try {
                int uidPosition = trackState.indexOf("uid=");
                int playStatePosition = trackState.indexOf("playState=");
                int streamTypePosition = trackState.indexOf("streamType=");
                int length = trackState.length();
                int uid = Integer.parseInt(trackState.substring(uidPosition + 4, length - 1));
                int playState = Integer.parseInt(trackState.substring(playStatePosition + 10, playStatePosition + 11));
                int streamType = Integer.parseInt(trackState.substring(streamTypePosition + 11, streamTypePosition + 12));
                InfoManager.getInstance(AudioController.this.mContext).notifyStreamType(streamType, playState);
                AudioController.this.audioTrackState(uid, playState);
            } catch (Exception e) {
                SElog.e(AudioController.TAG, "parse trackState error.");
            }
            return "AudioController";
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void audioTrackState(int uid, int playState) {
        int finalState;
        if (uid == 1000) {
            return;
        }
        int count = 0;
        if (playState == 0 && this.mUidCountMap.contains(uid)) {
            count = this.mUidCountMap.get(uid).intValue() - 1;
        } else if (playState == 1) {
            count = this.mUidCountMap.get(uid, 0).intValue() + 1;
        }
        if (count == 0) {
            this.mUidCountMap.remove(uid);
            finalState = 0;
        } else {
            this.mUidCountMap.put(uid, Integer.valueOf(count));
            finalState = 1;
        }
        try {
            String[] pkg = this.mContext.getPackageManager().getPackagesForUid(uid);
            if (pkg != null && pkg.length <= 1) {
                SElog.e(TAG, "cur pkg " + pkg[0]);
                if (this.mSDCImpl != null) {
                    this.mSDCImpl.notifyAudioTrackPkg(pkg[0]);
                }
                ProxInfoManager.getInstance(this.mContext).audioTrackStateChanged(pkg[0], finalState);
                for (String name : this.blackList) {
                    if (pkg[0].contains(name)) {
                        return;
                    }
                }
                ProximityNotification.getInstance(this.mContext).audioTrackStateChanged(uid, finalState);
            }
        } catch (Exception e) {
            SElog.e(TAG, "has an exception " + e);
        }
    }
}
