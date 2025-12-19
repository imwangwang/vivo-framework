package com.vivo.sensor.info;

import android.app.ActivityManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.telephony.PhoneStateListener;
import android.telephony.PreciseCallState;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import com.vivo.sensor.common.SElog;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/* loaded from: classes.dex */
public class CallingState {
    private static final String TAG = "PhoneState";
    private static final String VIVO_SENSOR_CALL_STATE = "vivo_sensor_call_state";
    private static CallingState mInstance = null;
    private Context mContext;
    private HashMap<Integer, SubIdPhoneStateListener> mPhoneStateListeners;
    private ContentResolver mResolver;
    private int mActiveSubId = -1;
    private int mCardNum = 0;
    private ConcurrentHashMap<Integer, Boolean> satSarSubPhoneState = new ConcurrentHashMap<>();
    private boolean lastPhoneConn = false;
    private DefaultPhoneStateListener mPhoneStateListener = null;
    private final SubscriptionManager.OnSubscriptionsChangedListener mOnSubscriptionsChangeListener = new SubscriptionManager.OnSubscriptionsChangedListener() { // from class: com.vivo.sensor.info.CallingState.1
        @Override // android.telephony.SubscriptionManager.OnSubscriptionsChangedListener
        public void onSubscriptionsChanged() {
            InfoManager.getInstance(CallingState.this.mContext).updateSubscriptionInfo();
        }
    };

    public static synchronized CallingState getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new CallingState(context);
        }
        return mInstance;
    }

    private CallingState(Context context) {
        this.mContext = context;
        this.mResolver = this.mContext.getContentResolver();
        SubscriptionManager subManager = (SubscriptionManager) this.mContext.getSystemService(SubscriptionManager.class);
        if (subManager != null) {
            subManager.addOnSubscriptionsChangedListener(this.mOnSubscriptionsChangeListener);
        }
    }

    public void notifyBootComplete() {
        if (this.mPhoneStateListener == null) {
            this.mPhoneStateListener = new DefaultPhoneStateListener();
        }
        TelephonyManager tm = (TelephonyManager) this.mContext.getSystemService("phone");
        tm.listen(this.mPhoneStateListener, 32);
    }

    private final class SubIdPhoneStateListener extends PhoneStateListener {
        private Integer mSubId;

        SubIdPhoneStateListener(Integer subId) {
            this.mSubId = subId;
        }

        public void onPreciseCallStateChanged(PreciseCallState callState) {
            if (1 == callState.getForegroundCallState()) {
                CallingState.this.mActiveSubId = this.mSubId.intValue();
            }
            SElog.d(CallingState.TAG, "onPreciseCallStateChanged mActiveSubId: " + CallingState.this.mActiveSubId);
            int ret = CallingState.this.dealWithPreciseCallState(callState);
            CallingState.this.checkDblCardForSat(this.mSubId.intValue(), ret);
            CallingState.this.notifyPhoneState(ret);
            Settings.Secure.putIntForUser(CallingState.this.mResolver, CallingState.VIVO_SENSOR_CALL_STATE, ret, ActivityManager.getCurrentUser());
        }

        public void onRadioPowerStateChanged(int state) {
            SElog.d(CallingState.TAG, "onRadioPowerStateChanged: " + state);
            Intent intent = new Intent();
            intent.setAction("android.intent.action.UPDATE_DSI");
            CallingState.this.mContext.sendBroadcast(intent);
        }
    }

    private final class DefaultPhoneStateListener extends PhoneStateListener {
        private DefaultPhoneStateListener() {
        }

        @Override // android.telephony.PhoneStateListener
        public void onCallStateChanged(int state, String number) {
            if (CallingState.this.mCardNum == 0) {
                CallingState.this.notifyPhoneState(state);
                SElog.d(CallingState.TAG, "notifyPhoneState: " + state);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int dealWithPreciseCallState(PreciseCallState callState) {
        int ret;
        int foregroundState = callState.getForegroundCallState();
        int ringingState = callState.getRingingCallState();
        SElog.d(TAG, "onPreciseCallStateChanged foregroundState: " + foregroundState + " ringingState: " + ringingState);
        switch (foregroundState) {
            case 0:
            case 7:
            case 8:
                ret = 0;
                break;
            case 1:
            case 2:
                ret = 3;
                break;
            case 3:
            case 4:
                ret = 2;
                break;
            case 5:
            case 6:
                ret = 1;
                break;
            default:
                ret = 0;
                break;
        }
        if (ret == 0) {
            switch (ringingState) {
                case 5:
                case 6:
                    return 1;
                default:
                    return 0;
            }
        }
        return ret;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkDblCardForSat(int subId, int callState) {
        boolean isSubPhoneConn = callState == 3;
        boolean isPhoneConn = false;
        this.satSarSubPhoneState.put(Integer.valueOf(subId), Boolean.valueOf(isSubPhoneConn));
        SElog.d(TAG, "satSarSubPhoneState list: " + this.satSarSubPhoneState);
        for (Map.Entry<Integer, Boolean> entry : this.satSarSubPhoneState.entrySet()) {
            isPhoneConn = isPhoneConn || entry.getValue().booleanValue();
        }
        if (isPhoneConn != this.lastPhoneConn) {
            this.lastPhoneConn = isPhoneConn;
            Intent intent = new Intent();
            intent.setAction("com.vivo.sensor.PHONE_STATE");
            intent.putExtra("phoneState", isPhoneConn ? 1 : 0);
            this.mContext.sendBroadcast(intent);
        }
    }

    public void handleUpdateSubscriptionInfo() {
        if (this.mPhoneStateListeners == null) {
            this.mPhoneStateListeners = new HashMap<>(2, 1.0f);
        }
        SubscriptionManager subManager = (SubscriptionManager) this.mContext.getSystemService(SubscriptionManager.class);
        TelephonyManager telManager = (TelephonyManager) this.mContext.getSystemService(TelephonyManager.class);
        if (subManager != null && telManager != null) {
            List<SubscriptionInfo> subscriptionInfoList = subManager.getActiveSubscriptionInfoList();
            if (subscriptionInfoList == null) {
                SElog.d(TAG, " subscriptionInfoList null");
                return;
            }
            HashSet<Integer> activeSubIds = new HashSet<>();
            this.mCardNum = subscriptionInfoList.size();
            registerActiveCard(subscriptionInfoList, activeSubIds, this.mPhoneStateListeners, telManager);
            removeInactiveCard(activeSubIds, this.mPhoneStateListeners, telManager);
            if (!activeSubIds.contains(Integer.valueOf(this.mActiveSubId))) {
                this.mActiveSubId = -1;
            }
        }
    }

    private void registerActiveCard(List<SubscriptionInfo> subscriptionInfoList, HashSet<Integer> activeSubIds, HashMap<Integer, SubIdPhoneStateListener> mPhoneStateListeners, TelephonyManager telManager) {
        TelephonyManager subIdTelManager;
        if (subscriptionInfoList != null) {
            for (SubscriptionInfo subInfo : subscriptionInfoList) {
                int subId = subInfo.getSubscriptionId();
                SElog.d(TAG, "add " + subId + " to list");
                activeSubIds.add(Integer.valueOf(subId));
                if (!mPhoneStateListeners.containsKey(Integer.valueOf(subId)) && (subIdTelManager = telManager.createForSubscriptionId(subId)) != null) {
                    SElog.d(TAG, "Listener sub: " + subId);
                    SubIdPhoneStateListener subIdPhoneStateListener = new SubIdPhoneStateListener(Integer.valueOf(subId));
                    mPhoneStateListeners.put(Integer.valueOf(subId), subIdPhoneStateListener);
                    this.satSarSubPhoneState.put(Integer.valueOf(subId), false);
                    subIdTelManager.listen(subIdPhoneStateListener, 8390688);
                }
            }
            SElog.d(TAG, "satSarSubPhoneState list: " + this.satSarSubPhoneState);
        }
    }

    private void removeInactiveCard(HashSet<Integer> activeSubIds, HashMap<Integer, SubIdPhoneStateListener> mPhoneStateListeners, TelephonyManager telManager) {
        Iterator<Map.Entry<Integer, SubIdPhoneStateListener>> iterator = mPhoneStateListeners.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, SubIdPhoneStateListener> element = iterator.next();
            int subId = element.getKey().intValue();
            if (!activeSubIds.contains(Integer.valueOf(subId))) {
                TelephonyManager subIdTelManager = telManager.createForSubscriptionId(subId);
                if (subIdTelManager != null) {
                    SElog.d(TAG, "unregister listener sub: " + subId);
                    subIdTelManager.listen(element.getValue(), 0);
                    this.satSarSubPhoneState.remove(Integer.valueOf(subId));
                    iterator.remove();
                } else {
                    SElog.e(TAG, "Telephony Manager for Sub: " + subId + " null");
                }
            }
        }
        SElog.d(TAG, "satSarSubPhoneState list: " + this.satSarSubPhoneState);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyPhoneState(int phoneState) {
        InfoManager.getInstance(this.mContext).callingStateChanged(phoneState);
    }
}
