package com.vivo.vspa;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.SystemClock;
import android.os.SystemProperties;
import com.vivo.common.utils.VLog;
import com.vivo.gamewatch.common.GameWatchManager;
import com.vivo.gamewatch.common.IGameWatch;
import java.io.File;

/* loaded from: classes.dex */
public class GameSdkServer implements IBinder.DeathRecipient {
    private static final boolean DEBUG = SystemProperties.getBoolean("persist.sys.vivo.debug_vgt", false);
    private static final String READ_PREF = "read_pref";
    private static final int RESULT_FAIL = -1;
    private static final int RESULT_SUCESS = 0;
    private static final int TRANSACTION_SET_BUNDBLE = 1;
    private static final String UPDATE_MTR = "update_mtr";
    private static final String VGT_SERVER_REGISTER = "vgt_server_register";
    private static final String WRITE_PREF = "write_pref";
    private Context mAppContext;
    private IGameWatch mGameWatch;

    private static class Instance {
        private static final GameSdkServer INSTANCE = new GameSdkServer();

        private Instance() {
        }
    }

    public static GameSdkServer getInstance() {
        return Instance.INSTANCE;
    }

    public void initialize(Context appContext, ApplicationInfo appInfo) {
        if (appInfo == null) {
            return;
        }
        if (!DEBUG && !VspaManager.getInstance().isNeedGameServer()) {
            return;
        }
        if (DEBUG) {
            VLog.e(VspaManager.TAG, String.format("GameSdkServer initialize %s", appInfo.packageName));
        }
        long time = SystemClock.uptimeMillis();
        this.mAppContext = appContext;
        boolean prefExsit = false;
        this.mGameWatch = GameWatchManager.getInstance().getService();
        if (this.mGameWatch == null) {
            if (DEBUG) {
                VLog.e(VspaManager.TAG, String.format("%s can't find gamewatch_server", appInfo.packageName));
            }
        } else if (this.mGameWatch != null) {
            try {
                prefExsit = isPrivPrefExist();
                GameWatchManager.getInstance().execute(VGT_SERVER_REGISTER, appInfo.packageName, new BBinder(), Boolean.valueOf(prefExsit));
                this.mGameWatch.asBinder().linkToDeath(this, 0);
            } catch (Throwable e) {
                VLog.e(VspaManager.TAG, "Error initialize VGTServer : " + e.getMessage());
            }
            if (DEBUG) {
                VLog.d(VspaManager.TAG, String.format("%s VGTServer initialize %s %d", appInfo.packageName, String.valueOf(prefExsit), Long.valueOf(SystemClock.uptimeMillis() - time)));
            }
        }
    }

    private boolean isPrivPrefExist() {
        File file = new File(this.mAppContext.getDataDir(), "shared_prefs");
        return file.exists();
    }

    public Context getAppContext() {
        return this.mAppContext;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:19:0x004e  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public android.os.Bundle setBundle(java.lang.String r6, android.os.Bundle r7) {
        /*
            r5 = this;
            boolean r0 = com.vivo.vspa.GameSdkServer.DEBUG
            if (r0 == 0) goto L23
            boolean r0 = r7.isEmpty()
            if (r0 != 0) goto L23
            java.lang.StringBuilder r0 = new java.lang.StringBuilder
            r0.<init>()
            java.lang.String r1 = "setBundle "
            java.lang.StringBuilder r0 = r0.append(r1)
            java.lang.StringBuilder r0 = r0.append(r6)
            java.lang.String r0 = r0.toString()
            java.lang.String r1 = "VSPA"
            com.vivo.common.utils.VLog.d(r1, r0)
        L23:
            int r0 = r6.hashCode()
            r1 = 0
            r2 = -1
            switch(r0) {
                case -1113551060: goto L43;
                case -636217725: goto L38;
                case -295599307: goto L2d;
                default: goto L2c;
            }
        L2c:
            goto L4e
        L2d:
            java.lang.String r0 = "update_mtr"
            boolean r0 = r6.equals(r0)
            if (r0 == 0) goto L2c
            r0 = 2
            goto L4f
        L38:
            java.lang.String r0 = "write_pref"
            boolean r0 = r6.equals(r0)
            if (r0 == 0) goto L2c
            r0 = r1
            goto L4f
        L43:
            java.lang.String r0 = "read_pref"
            boolean r0 = r6.equals(r0)
            if (r0 == 0) goto L2c
            r0 = 1
            goto L4f
        L4e:
            r0 = r2
        L4f:
            java.lang.String r3 = "name"
            java.lang.String r4 = "content"
            switch(r0) {
                case 0: goto L7c;
                case 1: goto L6b;
                case 2: goto L5b;
                default: goto L56;
            }
        L56:
            android.os.Bundle r0 = r5.returnIntResult(r2)
            return r0
        L5b:
            java.lang.String r0 = "flags"
            int r0 = r7.getInt(r0, r2)
            if (r0 == r2) goto L66
            com.vivo.vspa.VspaManager.vgtUpdateMTR(r0)
        L66:
            android.os.Bundle r1 = r5.returnIntResult(r1)
            return r1
        L6b:
            java.lang.String r0 = r7.getString(r3)
            java.util.ArrayList r1 = r7.getStringArrayList(r4)
            android.os.Bundle r1 = com.vivo.vspa.PrefModifier.get(r0, r1)
            android.os.Bundle r2 = r5.returnBundleResult(r1)
            return r2
        L7c:
            java.lang.String r0 = r7.getString(r3)
            java.lang.String r2 = "write_mode"
            int r2 = r7.getInt(r2, r1)
            if (r2 != 0) goto L91
            android.os.Bundle r3 = r7.getBundle(r4)
            com.vivo.vspa.PrefModifier.put(r0, r3)
            goto L98
        L91:
            java.util.ArrayList r3 = r7.getStringArrayList(r4)
            com.vivo.vspa.PrefModifier.remove(r0, r3)
        L98:
            android.os.Bundle r1 = r5.returnIntResult(r1)
            return r1
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.vspa.GameSdkServer.setBundle(java.lang.String, android.os.Bundle):android.os.Bundle");
    }

    private Bundle returnIntResult(int value) {
        Bundle result = new Bundle();
        result.putInt("result", value);
        return result;
    }

    private Bundle returnBundleResult(Bundle value) {
        Bundle result = new Bundle();
        result.putBundle("result", value);
        return result;
    }

    @Override // android.os.IBinder.DeathRecipient
    public void binderDied() {
        if (this.mGameWatch != null) {
            try {
                this.mGameWatch.asBinder().unlinkToDeath(this, 0);
            } catch (Exception e) {
            }
            this.mGameWatch = null;
        }
        VLog.d(VspaManager.TAG, "GameWatch is died");
    }

    private class BBinder extends Binder {
        private BBinder() {
        }

        @Override // android.os.Binder
        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            switch (code) {
                case 1:
                    String name = data.readString();
                    Bundle bundle = new Bundle();
                    bundle.readFromParcel(data);
                    Bundle result = GameSdkServer.this.setBundle(name, bundle);
                    if (result == null) {
                        result = new Bundle();
                    }
                    result.writeToParcel(reply, 0);
                    reply.writeNoException();
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }
    }
}
