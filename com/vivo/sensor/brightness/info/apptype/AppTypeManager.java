package com.vivo.sensor.brightness.info.apptype;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.sensor.common.SElog;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;

/* loaded from: classes.dex */
public class AppTypeManager {
    private static final int MSG_GET_ALL_APP_TYPE = 2;
    private static final int MSG_GET_SINGLE_APP_TYPE = 1;
    private static final String TAG = "AppTypeManager";
    private static AppTypeManager mInstance = null;
    private ConnectPemService mConnectPemService;
    private Context mContext;
    private Handler mHandler;
    private HashMap<String, AppTypeInfo> mPkgSceneInfo = new HashMap<>();
    private LinkedList<AppTypeCallback> mCallbacks = new LinkedList<>();

    public static synchronized AppTypeManager getInstance(Context context, Looper looper) {
        if (mInstance == null) {
            mInstance = new AppTypeManager(context, looper);
        }
        return mInstance;
    }

    private AppTypeManager(Context context, Looper looper) {
        this.mHandler = null;
        SElog.e(TAG, "init scene AppChangeScene!");
        this.mContext = context;
        this.mConnectPemService = new ConnectPemService(context, looper);
        this.mHandler = new AppTypeHandler(looper);
    }

    public void getAppType(int uid) {
        Message msg = this.mHandler.obtainMessage(1);
        msg.arg1 = uid;
        this.mHandler.sendMessage(msg);
    }

    public void getAllAppType() {
        SElog.e(TAG, "getAllAppType!");
        this.mHandler.sendEmptyMessage(2);
    }

    private class AppTypeHandler extends Handler {
        public AppTypeHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws Throwable {
            switch (msg.what) {
                case 1:
                    AppTypeManager.this.handleAppType(msg.arg1);
                    break;
                case 2:
                    AppTypeManager.this.getAllTypeFromPem();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAppType(int uid) {
        AppTypeInfo info;
        String pkgName = getPkgFromUid(uid);
        SElog.d(TAG, "getAppNameFromUidPid pkg = " + pkgName);
        if (pkgName.equals("com.android.permissioncontroller")) {
            return;
        }
        if (pkgSceneExist(pkgName)) {
            AppTypeInfo info2 = this.mPkgSceneInfo.get(pkgName);
            info = info2;
        } else {
            info = getPkgTypeFromPem(pkgName, uid);
        }
        notifyAppTypeToAll(info);
    }

    private String getPkgFromUid(int uid) {
        String pkgName = this.mContext.getPackageManager().getNameForUid(uid);
        if (pkgName == null) {
            SElog.e(TAG, "pkg is null,rename unknown!");
            return "invalid";
        }
        if (pkgName.contains(":")) {
            return pkgName.split(":")[0];
        }
        return pkgName;
    }

    private boolean pkgSceneExist(String pkgName) {
        if (!this.mPkgSceneInfo.isEmpty() && this.mPkgSceneInfo.containsKey(pkgName)) {
            return true;
        }
        return false;
    }

    private AppTypeInfo getPkgTypeFromPem(String pkgName, int uid) {
        ArrayList<Integer> tempArray = this.mConnectPemService.getSingleAppType(uid);
        int arraySize = tempArray.size();
        SElog.d(TAG, "arraySize = " + arraySize + ",isEmpty = " + tempArray.isEmpty());
        if (arraySize >= 3) {
            AppTypeInfo info = new AppTypeInfo(arraySize - 2);
            info.type = tempArray.get(0).intValue();
            info.superType = tempArray.get(1).intValue();
            for (int i = 0; i < arraySize - 2; i++) {
                info.subType[i] = tempArray.get(i + 2).intValue();
            }
            this.mPkgSceneInfo.put(pkgName, info);
            return info;
        }
        SElog.e(TAG, "arraySize <= 3!");
        AppTypeInfo info2 = new AppTypeInfo(1);
        info2.type = -1;
        info2.superType = -1;
        info2.subType[0] = -1;
        return info2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getAllTypeFromPem() throws Throwable {
        ArrayList<ArrayList<Integer>> array = this.mConnectPemService.getAllAppType();
        int size = array.size();
        SElog.d(TAG, "getAllTypeFromPem arraySize = " + size + ",isEmpty = " + array.isEmpty());
        for (int i = 0; i < size; i++) {
            int len = array.get(i).size();
            if (len >= 4) {
                String pkgName = getPkgFromUid(array.get(i).get(0).intValue());
                if (!pkgSceneExist(pkgName)) {
                    AppTypeInfo info = new AppTypeInfo(len - 3);
                    info.type = array.get(i).get(1).intValue();
                    info.superType = array.get(i).get(2).intValue();
                    for (int j = 0; j < len - 3; j++) {
                        info.subType[j] = array.get(i).get(j + 3).intValue();
                    }
                    this.mPkgSceneInfo.put(pkgName, info);
                }
            } else {
                SElog.e(TAG, "len <= 4!");
            }
        }
        SElog.d(TAG, "getAllTypeFromPem mPkgSceneInfo Size = " + this.mPkgSceneInfo.size());
    }

    public void registerCallBack(AppTypeCallback callback) {
        if (!this.mCallbacks.contains(callback)) {
            this.mCallbacks.add(callback);
        }
    }

    private void notifyAppTypeToAll(AppTypeInfo info) {
        Iterator<AppTypeCallback> iterator = this.mCallbacks.iterator();
        while (iterator.hasNext()) {
            try {
                AppTypeCallback callBack = iterator.next();
                if (callBack == null) {
                    iterator.remove();
                } else {
                    callBack.notifyAppType(info);
                }
            } catch (Exception e) {
                SElog.e(TAG, "notifyAppType failed", e);
                return;
            }
        }
    }
}
