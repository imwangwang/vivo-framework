package com.vivo.clipboard.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.vivo.clipboard.VivoSupClipConstans;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VivoSupClipDbHelper extends SQLiteOpenHelper {
    private static final String SQL_CREATE_CLIPBOARD = "CREATE TABLE supclipboard (_id INTEGER PRIMARY KEY,callimgapk TEXT,callimguid INTEGER,userid INTEGER,clipid TEXT,type INTEGER,label TEXT,mimetypes TEXT,text TEXT,htmltext TEXT,uris TEXT,thumbnailpath TEXT,timestamp INTEGER,flag INTEGER,extrabundle TEXT,extraflag INTEGER,extratext1 TEXT,extratext2 TEXT)";
    private static final String TAG;
    public static final String mDBFoldName = "/data/data/android";
    public static final String mDBName = "/data/data/android/databases/SupClipboard.db";
    public static final int mDbVersion = 1;
    private static VivoSupClipDbHelper mInstance;
    private static Object mLock;

    static {
        TAG = VivoSupClipConstans.DEBUG ? VivoSupClipConstans.TAG : "VivoSupClipDbHelper";
        mLock = new Object();
        mInstance = null;
    }

    private VivoSupClipDbHelper(Context context) {
        super(context, mDBName, (SQLiteDatabase.CursorFactory) null, 1);
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onCreate(SQLiteDatabase db) {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "create supclipboard db begin");
        }
        db.beginTransaction();
        try {
            try {
                db.execSQL(SQL_CREATE_CLIPBOARD);
                db.setTransactionSuccessful();
            } catch (Exception e) {
                VLog.d(TAG, "create supclipboard db error e: " + e.getMessage());
            }
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(TAG, "create supclipboard db end");
            }
        } finally {
            db.endTransaction();
        }
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        onCreate(db);
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        onUpgrade(db, oldVersion, newVersion);
    }

    public static VivoSupClipDbHelper getInstance(Context context) {
        if (mInstance == null) {
            synchronized (mLock) {
                if (mInstance == null) {
                    mInstance = new VivoSupClipDbHelper(context);
                }
            }
        }
        return mInstance;
    }
}
