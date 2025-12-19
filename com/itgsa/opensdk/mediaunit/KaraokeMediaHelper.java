package com.itgsa.opensdk.mediaunit;

import android.content.Context;
import android.media.AudioManager;
import android.os.Build;
import android.telephony.VivoDisconnectCause;
import android.util.Log;
import com.vivo.common.provider.Calendar;
import com.vivo.services.cipher.utils.Contants;
import com.vivo.services.cipher.utils.SecurityKeyException;
import java.util.StringTokenizer;
import vivo.content.res.VivoThemeZipFile;

/* loaded from: classes.dex */
public class KaraokeMediaHelper {
    private static final int CURRENT_VERSION = 10000;
    private static final String KEY_EXT_SPKR = "vivo_ktv_ext_speaker";
    private static final String KEY_KTV_MODE = "vivo_ktv_mode";
    private static final String KEY_MIC_SRC = "vivo_ktv_rec_source";
    private static final String KEY_MIC_TYPE = "vivo_ktv_mic_type";
    private static final String KEY_PLAY_SRC = "vivo_ktv_play_source";
    private static final String KEY_PRESET = "vivo_ktv_preset_effect";
    private static final String KEY_VOL_MIC = "vivo_ktv_volume_mic";
    public static final int MODE_CUSTOM_3DDRAEMY = 6;
    public static final int MODE_CUSTOM_AIRY = 4;
    public static final int MODE_CUSTOM_ATTRACTIVE = 3;
    public static final int MODE_CUSTOM_DISTANT = 5;
    public static final int MODE_CUSTOM_GRAMOPHONE = 7;
    public static final int MODE_CUSTOM_KTV = 1;
    public static final int MODE_CUSTOM_NOEFFECT = 8;
    public static final int MODE_CUSTOM_RECSTUDIO = 0;
    public static final int MODE_CUSTOM_WARM = 2;
    private static final String TAG = "VivoKTVHelper";
    private static final String TAG_ECHO_DELAY = "vivo_ktv_echo_delay";
    private static final String TAG_ECHO_DRY = "vivo_ktv_echo_dry";
    private static final String TAG_ECHO_ENABLE = "vivo_ktv_echo_enable";
    private static final String TAG_ECHO_GAIN = "vivo_ktv_echo_feedback";
    private static final String TAG_ECHO_WET = "vivo_ktv_echo_wet";
    private static final String TAG_MEQ_BAND_1 = "vivo_ktv_miceq_band1";
    private static final String TAG_MEQ_BAND_2 = "vivo_ktv_miceq_band2";
    private static final String TAG_MEQ_BAND_3 = "vivo_ktv_miceq_band3";
    private static final String TAG_MEQ_BAND_4 = "vivo_ktv_miceq_band4";
    private static final String TAG_MEQ_BAND_5 = "vivo_ktv_miceq_band5";
    private static final String TAG_RB_DAMP = "vivo_ktv_rb_damp";
    private static final String TAG_RB_DRY = "vivo_ktv_rb_dry";
    private static final String TAG_RB_GAIN = "vivo_ktv_rb_gain";
    private static final String TAG_RB_ROOMSIZE = "vivo_ktv_rb_roomsize";
    private static final String TAG_RB_WET = "vivo_ktv_rb_wet";
    private static final String TAG_RB_WIDTH = "vivo_ktv_rb_width";
    private static final String TAG_REVERB = "vivo_ktv_reverb_preset";
    private static KaraokeMediaHelper mVivoKTVHelper;
    private final AudioManager mAudioManager;
    private final Object mParamLock = new Object();
    private static final int[][] ReverbCustomParams = {new int[]{200, 1000, 500, 4500, 1000, VivoDisconnectCause.CAUSE_MOVED_PERMANENTLY}, new int[]{5000, 4500, 1200, 4500, 6500, 1200}, new int[]{4500, 8000, 1000, 4000, 6500, VivoDisconnectCause.CAUSE_MOVED_PERMANENTLY}, new int[]{2500, 3000, VivoDisconnectCause.CAUSE_MOVED_PERMANENTLY, 4000, 5000, VivoDisconnectCause.CAUSE_MOVED_PERMANENTLY}, new int[]{3500, 5500, VivoDisconnectCause.CAUSE_MOVED_PERMANENTLY, 5000, 5500, VivoDisconnectCause.CAUSE_MOVED_PERMANENTLY}, new int[]{4000, 3000, 1000, 2500, 5500, 1200}, new int[]{500, 5000, Calendar.CalendarsColumns.ROOT_ACCESS, 4500, 3000, 1200}, new int[]{20, 500, 60, 4500, 5000, VivoDisconnectCause.CAUSE_MOVED_PERMANENTLY}, new int[]{0, 0, 0, 4000, 0, 1200}};
    private static final int[][] EQCustomGain = {new int[]{0, 0, 0, 2, 2}, new int[]{0, 0, 0, 0, 0}, new int[]{3, 4, 2, 0, -3}, new int[]{3, 2, 0, 0, 2}, new int[]{3, 2, 0, -1, -3}, new int[]{2, 2, 2, 0, 0}, new int[]{5, 2, -2, 1, 3}, new int[]{-2, 0, 1, 2, 1}, new int[]{0, 0, 0, 0, 0}};
    private static final int[][] EchoCustomParams = {new int[]{3200, SecurityKeyException.SK_ERROR_CRYPTO_HEADER, VivoDisconnectCause.CAUSE_MOVED_PERMANENTLY, 2000}};

    public KaraokeMediaHelper(Context context) {
        this.mAudioManager = (AudioManager) context.getSystemService("audio");
        if (this.mAudioManager == null) {
            throw new UnsupportedOperationException("KTV mAudioManager is null!");
        }
    }

    public static KaraokeMediaHelper getInstance(Context context) {
        if (mVivoKTVHelper == null) {
            mVivoKTVHelper = new KaraokeMediaHelper(context);
        }
        return mVivoKTVHelper;
    }

    public int getVersion() {
        return 10000;
    }

    public boolean isDeviceSupportKaraoke() throws NumberFormatException {
        String build = Build.MANUFACTURER;
        if (build.trim().contains(VivoThemeZipFile.PKG_VIVO)) {
            String result = this.mAudioManager.getParameters(KEY_MIC_TYPE);
            StringTokenizer st = new StringTokenizer(result, Contants.QSTRING_EQUAL);
            int tokens = st.countTokens();
            if (tokens != 2) {
                return false;
            }
            String tag = st.nextToken();
            if (tag.equals(KEY_MIC_TYPE)) {
                String value = st.nextToken();
                int state = Integer.parseInt(value);
                if (state == 1 || state == 0) {
                    return true;
                }
            }
        }
        return false;
    }

    public String getKaraokeSupportParameters() {
        return "{\n    \"audioTrackParam\": [\n        {\n            \"streamType\": \"3\",\n            \"sampleRate\": \"48000\",\n            \"format\": \"default\",\n            \"flag\": \"8\"\n        },\n        {\n            \"streamType\": \"3\",\n            \"sampleRate\": \"44100\",\n            \"format\": \"default\",\n            \"flag\": \"8\"\n        }\n    ],\n    \"audioRecordParam\": [\n        {\n            \"streamType\": \"default\",\n            \"sampleRate\": \"48000\",\n            \"format\": \"default\",\n            \"flag\": \"default\",\n            \"source\": \"0\"\n        },\n        {\n            \"streamType\": \"default\",\n            \"sampleRate\": \"48000\",\n            \"format\": \"default\",\n            \"flag\": \"default\",\n            \"source\": \"1\"\n        }\n    ],\n    \"isSupportToneMode\": false\n}";
    }

    public void openKTVDevice() {
        this.mAudioManager.setParameters("vivo_ktv_mode=1");
    }

    public void closeKTVDevice() {
        this.mAudioManager.setParameters("vivo_ktv_mode=0");
    }

    public boolean isAppSupportKaraoke(String appName) {
        return true;
    }

    public void setListenRecordSame(int param) {
        setVoiceOutParam(param);
    }

    private void setVoiceOutParam(int param) {
        synchronized (this.mParamLock) {
            if (this.mAudioManager != null) {
                this.mAudioManager.setParameters("vivo_ktv_rec_source=" + param);
            }
        }
    }

    public void setPlayFeedbackParam(int param) {
        synchronized (this.mParamLock) {
            if (this.mAudioManager != null) {
                this.mAudioManager.setParameters("vivo_ktv_play_source=" + param);
            }
        }
    }

    public void setMicVolParam(int param) {
        synchronized (this.mParamLock) {
            if (this.mAudioManager != null) {
                StringBuilder sBuilder = new StringBuilder();
                sBuilder.append(KEY_VOL_MIC).append(Contants.QSTRING_EQUAL).append(param);
                this.mAudioManager.setParameters(sBuilder.toString());
            }
        }
    }

    public void setExtSpeakerParam(int param) {
        synchronized (this.mParamLock) {
            if (this.mAudioManager != null) {
                StringBuilder sBuilder = new StringBuilder();
                sBuilder.append(KEY_EXT_SPKR).append(Contants.QSTRING_EQUAL).append(param);
                this.mAudioManager.setParameters(sBuilder.toString());
            }
        }
    }

    public int getExtSpeakerParam() {
        return getKTVParam(KEY_EXT_SPKR);
    }

    public int getPlayFeedbackParam() {
        return getKTVParam(KEY_PLAY_SRC);
    }

    public int getMicVolParam() {
        return getKTVParam(KEY_VOL_MIC);
    }

    private int getKTVParam(String tag) {
        String build = Build.MANUFACTURER;
        if (build.trim().contains(VivoThemeZipFile.PKG_VIVO)) {
            String result = this.mAudioManager.getParameters(tag);
            Log.v(TAG, "getKTVParam: " + result);
            StringTokenizer st = new StringTokenizer(result, Contants.QSTRING_EQUAL);
            int tokens = st.countTokens();
            if (tokens != 2) {
                Log.e(TAG, "getKTVParam: malformated string " + result);
                return 0;
            }
            String tagret = st.nextToken();
            if (tag.equals(tagret)) {
                String value = st.nextToken();
                return Integer.parseInt(value.trim());
            }
            return 0;
        }
        return 0;
    }

    public int getListenRecordSame() {
        return getVoiceOutParam();
    }

    private int getVoiceOutParam() {
        return getKTVParam(KEY_MIC_SRC);
    }

    public void setToneMode(int toneValue) {
        throw new UnsupportedOperationException("method not support!");
    }

    public void setMixerSoundType(int type) {
        int type2;
        Log.v(TAG, "setMixerSoundType: " + type);
        switch (type) {
            case 0:
                type2 = 8;
                break;
            case 1:
                type2 = 1;
                break;
            case 2:
                type2 = 3;
                break;
            case 3:
                type2 = 5;
                break;
            case 4:
                type2 = 0;
                break;
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
            default:
                Log.w(TAG, "setMixerSoundType, do nothing for unsupported type: " + type);
                return;
            case 10:
                type2 = 2;
                break;
            case 11:
                type2 = 4;
                break;
            case 12:
                type2 = 6;
                break;
            case 13:
                type2 = 7;
                break;
        }
        synchronized (this.mParamLock) {
            setExtSpeakerParam(0);
            setGramophoneParams(type2);
            setReverbParams(type2);
            setEchoParams(type2);
        }
    }

    public void setEqualizerType(int type) {
        int type2;
        Log.v(TAG, "setEqualizerType: " + type);
        switch (type) {
            case 0:
                type2 = 8;
                break;
            case 1:
                type2 = 0;
                break;
            case 2:
                type2 = 3;
                break;
            case 3:
                type2 = 5;
                break;
            case 4:
                type2 = 7;
                break;
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
            default:
                Log.w(TAG, "setEqualizerType, do nothing for unsupported type: " + type);
                return;
            case 10:
                type2 = 2;
                break;
            case 11:
                type2 = 4;
                break;
            case 12:
                type2 = 6;
                break;
            case 13:
                type2 = 1;
                break;
        }
        synchronized (this.mParamLock) {
            setExtSpeakerParam(0);
            setEQParams(type2);
        }
    }

    private void setMixerSoundTypeCombined(int type) {
        Log.v(TAG, "setMixerSoundTypeCombined: " + type);
        synchronized (this.mParamLock) {
            setExtSpeakerParam(0);
            setGramophoneParams(type);
            setReverbParams(type);
            setEQParams(type);
            setEchoParams(type);
        }
    }

    public int[] getExtMixerSoundType() {
        return new int[]{10, 11, 12, 13};
    }

    public int[] getExtEqualizerType() {
        return new int[]{10, 11, 12, 13};
    }

    private void setReverbParams(int mode) {
        this.mAudioManager.setParameters("vivo_ktv_rb_roomsize=" + ReverbCustomParams[mode][0]);
        this.mAudioManager.setParameters("vivo_ktv_rb_damp=" + ReverbCustomParams[mode][1]);
        this.mAudioManager.setParameters("vivo_ktv_rb_wet=" + ReverbCustomParams[mode][2]);
        this.mAudioManager.setParameters("vivo_ktv_rb_dry=" + ReverbCustomParams[mode][3]);
        this.mAudioManager.setParameters("vivo_ktv_rb_width=" + ReverbCustomParams[mode][4]);
        this.mAudioManager.setParameters("vivo_ktv_rb_gain=" + ReverbCustomParams[mode][5]);
    }

    private void setEQParams(int mode) {
        this.mAudioManager.setParameters("vivo_ktv_miceq_band1=" + (EQCustomGain[mode][0] + 8));
        this.mAudioManager.setParameters("vivo_ktv_miceq_band2=" + (EQCustomGain[mode][1] + 8));
        this.mAudioManager.setParameters("vivo_ktv_miceq_band3=" + (EQCustomGain[mode][2] + 8));
        this.mAudioManager.setParameters("vivo_ktv_miceq_band4=" + (EQCustomGain[mode][3] + 8));
        this.mAudioManager.setParameters("vivo_ktv_miceq_band5=" + (EQCustomGain[mode][4] + 8));
    }

    private void setEchoParams(int mode) {
        if (mode == 4) {
            this.mAudioManager.setParameters("vivo_ktv_echo_enable=1");
            this.mAudioManager.setParameters("vivo_ktv_echo_feedback=" + EchoCustomParams[0][0]);
            this.mAudioManager.setParameters("vivo_ktv_echo_delay=" + EchoCustomParams[0][1]);
            this.mAudioManager.setParameters("vivo_ktv_echo_wet=" + EchoCustomParams[0][2]);
            this.mAudioManager.setParameters("vivo_ktv_echo_dry=" + EchoCustomParams[0][3]);
            return;
        }
        this.mAudioManager.setParameters("vivo_ktv_echo_enable=0");
    }

    private void setGramophoneParams(int mode) {
        if (mode == 7) {
            this.mAudioManager.setParameters("vivo_ktv_reverb_preset=4");
        } else {
            this.mAudioManager.setParameters("vivo_ktv_reverb_preset=0");
        }
    }
}
