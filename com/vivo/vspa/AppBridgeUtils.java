package com.vivo.vspa;

import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Process;
import android.os.ServiceManager;

/* loaded from: classes.dex */
public class AppBridgeUtils {
    public static final int BRIDGE_ID_APP_BOOST_THREAD = 3004;
    public static final int BRIDGE_ID_APP_LAUNCH = 3003;
    public static final int BRIDGE_ID_APP_SLIDE = 3001;
    public static final int BRIDGE_ID_CONSECUTIVE_FRAME = 3005;
    public static final int BRIDGE_ID_STATE_SET_THREAD_RT = 3002;
    private static final int BRIDGE_TYPE_BEGIN = 1;
    private static final int BRIDGE_TYPE_END = 2;
    private static final String BUNDLE_KEY_IS_WILL = "isWill";
    private static final String BUNDLE_KEY_PID = "pid";
    private static final String BUNDLE_KEY_WILL = "will";
    private static final String V_BOOST_SERVICE_NAME = "vboost";
    private static final int sMyPid = Process.myPid();
    private static final IBinder SERVICE = checkService();

    private static IBinder checkService() {
        try {
            return ServiceManager.checkService(V_BOOST_SERVICE_NAME);
        } catch (Error e) {
            return null;
        }
    }

    public static Bundle notifyToSystemService(int bridgeId, boolean begin, Bundle bundle, Bundle will, boolean oneway) {
        if (SERVICE != null) {
            Parcel data = Parcel.obtain();
            Parcel reply = oneway ? null : Parcel.obtain();
            int type = begin ? 1 : 2;
            try {
                try {
                    String descriptor = SERVICE.getInterfaceDescriptor();
                    data.writeInterfaceToken(descriptor != null ? descriptor : "");
                    data.writeInt(bridgeId);
                    data.writeInt(type);
                    Bundle params = bundle == null ? new Bundle() : bundle;
                    if (will != null) {
                        Bundle newWill = params.equals(will) ? new Bundle(will) : will;
                        newWill.putBoolean(BUNDLE_KEY_IS_WILL, true);
                        params.putBundle(BUNDLE_KEY_WILL, newWill);
                    }
                    if (oneway) {
                        params.putInt(BUNDLE_KEY_PID, sMyPid);
                    }
                    data.writeBundle(params);
                    if (oneway) {
                        if (SERVICE.transact(2, data, null, 1)) {
                            try {
                                data.recycle();
                                if (reply != null) {
                                    reply.recycle();
                                }
                            } catch (Exception e) {
                            }
                            return params;
                        }
                    } else if (SERVICE.transact(2, data, reply, 0)) {
                        Bundle replyBundle = new Bundle();
                        replyBundle.readFromParcel(reply);
                        try {
                            data.recycle();
                            if (reply != null) {
                                reply.recycle();
                            }
                        } catch (Exception e2) {
                        }
                        return replyBundle;
                    }
                    data.recycle();
                    if (reply != null) {
                        reply.recycle();
                    }
                } catch (Exception e3) {
                    data.recycle();
                    if (reply != null) {
                        reply.recycle();
                    }
                } catch (Throwable th) {
                    try {
                        data.recycle();
                        if (reply != null) {
                            reply.recycle();
                        }
                    } catch (Exception e4) {
                    }
                    throw th;
                }
            } catch (Exception e5) {
            }
        }
        return null;
    }
}
