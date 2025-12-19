package com.vivo.clipboard.database;

import android.content.ContentValues;
import android.content.Context;
import android.os.Handler;
import com.vivo.clipboard.VivoSupClipConstans;
import com.vivo.clipboard.VivoSupClipData;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class VivoSupClipDbDaoWrap {
    private static final String TAG;
    private static VivoSupClipDbDaoWrap mInstance;
    private static final Object mLock;
    private VivoSupClipDbDao dao;
    private Handler mWorkHandler;

    static {
        TAG = VivoSupClipConstans.DEBUG ? VivoSupClipConstans.TAG : "VivoSupClipDbDaoWrap";
        mLock = new Object();
    }

    public VivoSupClipDbDaoWrap(Context context) {
        this.dao = null;
        this.dao = new VivoSupClipDbDao(context);
    }

    public void save(VivoSupClipData clipData) {
        try {
            this.dao.save(clipData);
        } catch (Exception e) {
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(TAG, "sup clipdadb dao wrap save error:" + e.getMessage() + " clipData:" + clipData.toString());
            }
        }
    }

    public void save(final VivoSupClipData clipData, Handler workHandler) {
        if (workHandler != null) {
            workHandler.post(new Runnable() { // from class: com.vivo.clipboard.database.VivoSupClipDbDaoWrap.1
                @Override // java.lang.Runnable
                public void run() {
                    VivoSupClipDbDaoWrap.this.save(clipData);
                }
            });
        } else {
            save(clipData);
        }
    }

    public int delete(String uniqueClipId) {
        try {
            int result = this.dao.delete(uniqueClipId);
            return result;
        } catch (Exception e) {
            if (!VivoSupClipConstans.DEBUG) {
                return -1;
            }
            VLog.d(TAG, "sup clipdadb dao wrap delete error:" + e.getMessage() + " uniqueClipId: " + uniqueClipId);
            return -1;
        }
    }

    public void delete(final String uniqueClipId, Handler workHandler) {
        if (workHandler != null) {
            workHandler.post(new Runnable() { // from class: com.vivo.clipboard.database.VivoSupClipDbDaoWrap.2
                @Override // java.lang.Runnable
                public void run() {
                    VivoSupClipDbDaoWrap.this.delete(uniqueClipId);
                }
            });
        } else {
            delete(uniqueClipId);
        }
    }

    public int updata(String uniqueClipId, String key, int value) {
        try {
            int result = this.dao.updata(uniqueClipId, key, value);
            return result;
        } catch (Exception e) {
            if (!VivoSupClipConstans.DEBUG) {
                return -1;
            }
            VLog.d(TAG, "sup clipdadb dao wrap updata key:" + key + " value:" + value + "error:" + e.getMessage());
            return -1;
        }
    }

    public int updata(String uniqueClipId, String key, String value) {
        try {
            int result = this.dao.updata(uniqueClipId, key, value);
            return result;
        } catch (Exception e) {
            if (!VivoSupClipConstans.DEBUG) {
                return -1;
            }
            VLog.d(TAG, "sup clipdadb dao wrap updata key:" + key + " value:" + value + "error:" + e.getMessage());
            return -1;
        }
    }

    public int updata(String uniqueClipId, ContentValues values) {
        try {
            int result = this.dao.updata(uniqueClipId, values);
            return result;
        } catch (Exception e) {
            if (!VivoSupClipConstans.DEBUG) {
                return -1;
            }
            VLog.d(TAG, "sup clipdadb dao wrap updata values:" + values.toString() + "error:" + e.getMessage());
            return -1;
        }
    }

    public int updataClipLocked(String str, boolean z) {
        return updata(str, "flag", z ? 1 : 0);
    }

    public ArrayList<VivoSupClipData> queryLimit(int userId) {
        try {
            ArrayList<VivoSupClipData> clipDatas = this.dao.queryLimit(userId);
            return clipDatas;
        } catch (Exception e) {
            if (!VivoSupClipConstans.DEBUG) {
                return null;
            }
            VLog.d(TAG, "sup clipdadb dao wrap queryLimit error:" + e.getMessage());
            return null;
        }
    }

    public static VivoSupClipDbDaoWrap getInstance(Context context) {
        if (mInstance == null) {
            synchronized (mLock) {
                if (mInstance == null) {
                    mInstance = new VivoSupClipDbDaoWrap(context);
                }
            }
        }
        return mInstance;
    }

    public int deleteParitial(ArrayList<String> clipIdArray) {
        try {
            int result = this.dao.deletePartial(clipIdArray);
            return result;
        } catch (Exception e) {
            if (!VivoSupClipConstans.DEBUG) {
                return -1;
            }
            VLog.d(TAG, "sup clipdadb dao wrap delete partial error:" + e.getMessage());
            return -1;
        }
    }

    public void deleteParitial(final ArrayList<String> clipIdArray, Handler workHandler) {
        if (workHandler != null) {
            workHandler.post(new Runnable() { // from class: com.vivo.clipboard.database.VivoSupClipDbDaoWrap.3
                @Override // java.lang.Runnable
                public void run() {
                    VivoSupClipDbDaoWrap.this.deleteParitial(clipIdArray);
                }
            });
        } else {
            deleteParitial(clipIdArray);
        }
    }
}
