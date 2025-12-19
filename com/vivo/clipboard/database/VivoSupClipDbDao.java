package com.vivo.clipboard.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;
import android.text.TextUtils;
import com.vivo.clipboard.VivoSupClipConstans;
import com.vivo.clipboard.VivoSupClipData;
import com.vivo.clipboard.VivoSupHtmlClipData;
import com.vivo.clipboard.VivoSupImageClipData;
import com.vivo.clipboard.VivoSupMulImageClipData;
import com.vivo.clipboard.VivoSupTextClipData;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;
import java.util.Iterator;

/* loaded from: classes.dex */
public class VivoSupClipDbDao {
    public static final String DEFAULT = "default";
    private static final String TAG;
    private SQLiteOpenHelper helper;
    private Context mContext;

    static {
        TAG = VivoSupClipConstans.DEBUG ? VivoSupClipConstans.TAG : "VivoSupClipDbHelper";
    }

    public VivoSupClipDbDao(Context context) {
        this.helper = null;
        this.helper = VivoSupClipDbHelper.getInstance(context);
    }

    public void save(VivoSupClipData clipData) {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "begin to save supClipData");
        }
        SQLiteDatabase writeDb = this.helper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(VivoSupClipDbEntry.COLUMN_NAME_CALLIMGAPK, "default");
        values.put(VivoSupClipDbEntry.COLUMN_NAME_CALLIMGUID, Long.valueOf(clipData.getCallingUid()));
        values.put(VivoSupClipDbEntry.COLUMN_NAME_USERID, Integer.valueOf(clipData.getUserId()));
        values.put(VivoSupClipDbEntry.COLUMN_NAME_CLIP_ID, clipData.getClipId());
        values.put("type", Integer.valueOf(clipData.getType()));
        values.put(VivoSupClipDbEntry.COLUMN_NAME_LABEL, clipData.getLabel().toString());
        ArrayList<String> mimeTypes = clipData.getMimeTypes();
        if (mimeTypes != null && mimeTypes.size() > 0) {
            String mimeType = "";
            for (int i = 0; i < mimeTypes.size(); i++) {
                mimeType = (mimeType + mimeTypes.get(i)) + VivoSupClipConstans.VIVO_SUP_SEPARATOR;
            }
            values.put("mimetypes", mimeType);
        } else {
            values.put("mimetypes", "default");
        }
        switch (clipData.getType()) {
            case 1:
                VivoSupTextClipData textClip = (VivoSupTextClipData) clipData;
                values.put("text", textClip.getText().toString());
                values.put("htmltext", "default");
                values.put(VivoSupClipDbEntry.COLUMN_NAME_URIS, "default");
                break;
            case 2:
                VivoSupHtmlClipData htmlClip = (VivoSupHtmlClipData) clipData;
                values.put("text", htmlClip.getText().toString());
                values.put("htmltext", htmlClip.getHtml());
                ArrayList<Uri> htmUris = htmlClip.getUris();
                if (htmUris != null && htmUris.size() > 0) {
                    String htmluri = "";
                    for (int i2 = 0; i2 < htmUris.size(); i2++) {
                        htmluri = (htmluri + htmUris.get(i2).toString()) + VivoSupClipConstans.VIVO_SUP_SEPARATOR;
                    }
                    values.put(VivoSupClipDbEntry.COLUMN_NAME_URIS, htmluri);
                    break;
                } else {
                    values.put(VivoSupClipDbEntry.COLUMN_NAME_URIS, "default");
                    break;
                }
                break;
            case 4:
                VivoSupImageClipData imageClip = (VivoSupImageClipData) clipData;
                values.put("text", "default");
                values.put("htmltext", "default");
                if (imageClip.getUri() != null) {
                    values.put(VivoSupClipDbEntry.COLUMN_NAME_URIS, imageClip.getUri().toString());
                    break;
                } else {
                    values.put(VivoSupClipDbEntry.COLUMN_NAME_URIS, "default");
                    break;
                }
            case 8:
                VivoSupMulImageClipData mimageClip = (VivoSupMulImageClipData) clipData;
                values.put("text", "default");
                values.put("htmltext", "default");
                ArrayList<Uri> mimageUris = mimageClip.getUris();
                if (mimageUris != null && mimageUris.size() > 0) {
                    String mimageuri = "";
                    for (int i3 = 0; i3 < mimageUris.size(); i3++) {
                        mimageuri = (mimageuri + mimageUris.get(i3).toString()) + VivoSupClipConstans.VIVO_SUP_SEPARATOR;
                    }
                    values.put(VivoSupClipDbEntry.COLUMN_NAME_URIS, mimageuri);
                    break;
                } else {
                    values.put(VivoSupClipDbEntry.COLUMN_NAME_URIS, "default");
                    break;
                }
                break;
            default:
                if (VivoSupClipConstans.DEBUG) {
                    VLog.d(TAG, " save supClipData ClipData type not support");
                    return;
                }
                return;
        }
        values.put(VivoSupClipDbEntry.COLUMN_NAME_THUMBNAIL_PATH, clipData.getThumbnailPath() != null ? clipData.getThumbnailPath() : "default");
        values.put("timestamp", Long.valueOf(clipData.getTimestamp()));
        values.put("flag", Integer.valueOf(clipData.getPrivateFlag()));
        values.put("extrabundle", "default");
        values.put("extraflag", "default");
        values.put("extratext1", "default");
        values.put("extratext2", "default");
        long rowId = writeDb.insert(VivoSupClipDbEntry.TABLE_NAME, null, values);
        if (rowId < 0) {
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(TAG, " save supClipData error");
            }
        } else if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, " save supClipData success");
        }
    }

    public int delete(String uniqueClipId) {
        SQLiteDatabase writeDb = this.helper.getWritableDatabase();
        StringBuffer deleteSql = new StringBuffer();
        deleteSql.append(VivoSupClipDbEntry.COLUMN_NAME_CLIP_ID).append(" = '").append(uniqueClipId).append("'");
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "begin to delete supClipData deleteSql:" + deleteSql.toString());
        }
        int result = writeDb.delete(VivoSupClipDbEntry.TABLE_NAME, deleteSql.toString(), null);
        if (result < 0) {
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(TAG, "delete supClipData failed");
            }
        } else if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "delete supClipData success");
        }
        return result;
    }

    public int updata(String uniqueClipId, String key, int value) {
        SQLiteDatabase writeDb = this.helper.getWritableDatabase();
        StringBuffer updataSql = new StringBuffer();
        updataSql.append(VivoSupClipDbEntry.COLUMN_NAME_CLIP_ID).append(" = '").append(uniqueClipId).append("'");
        ContentValues values = new ContentValues();
        values.put(key, Integer.valueOf(value));
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "begin to delete supClipData updataSql:" + updataSql.toString());
        }
        int result = writeDb.update(VivoSupClipDbEntry.TABLE_NAME, values, updataSql.toString(), null);
        if (result < 0) {
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(TAG, "updata supClipData failed");
            }
        } else if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "updata supClipData success");
        }
        return result;
    }

    public int updata(String uniqueClipId, String key, String value) {
        SQLiteDatabase writeDb = this.helper.getWritableDatabase();
        StringBuffer updataSql = new StringBuffer();
        updataSql.append(VivoSupClipDbEntry.COLUMN_NAME_CLIP_ID).append(" = '").append(uniqueClipId).append("'");
        ContentValues values = new ContentValues();
        values.put(key, value);
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "begin to delete supClipData updataSql:" + updataSql.toString());
        }
        int result = writeDb.update(VivoSupClipDbEntry.TABLE_NAME, values, updataSql.toString(), null);
        if (result < 0) {
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(TAG, "updata supClipData failed");
            }
        } else if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "updata supClipData success");
        }
        return result;
    }

    public int updata(String uniqueClipId, ContentValues values) {
        SQLiteDatabase writeDb = this.helper.getWritableDatabase();
        StringBuffer updataSql = new StringBuffer();
        updataSql.append(VivoSupClipDbEntry.COLUMN_NAME_CLIP_ID).append(" = '").append(uniqueClipId).append("'");
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "begin to delete supClipData updataSql:" + updataSql.toString());
        }
        int result = writeDb.update(VivoSupClipDbEntry.TABLE_NAME, values, updataSql.toString(), null);
        if (result < 0) {
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(TAG, "updata supClipData failed");
            }
        } else if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "updata supClipData success");
        }
        return result;
    }

    /* JADX WARN: Removed duplicated region for block: B:14:0x009a A[Catch: all -> 0x00ac, Exception -> 0x00af, TRY_LEAVE, TryCatch #0 {Exception -> 0x00af, blocks: (B:6:0x0071, B:8:0x0082, B:9:0x0088, B:11:0x008e, B:14:0x009a), top: B:46:0x0071, outer: #1 }] */
    /* JADX WARN: Removed duplicated region for block: B:31:0x00dc  */
    /* JADX WARN: Removed duplicated region for block: B:34:0x00e6  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public java.util.ArrayList<com.vivo.clipboard.VivoSupClipData> queryLimit(int r10) {
        /*
            Method dump skipped, instructions count: 331
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.clipboard.database.VivoSupClipDbDao.queryLimit(int):java.util.ArrayList");
    }

    private VivoSupClipData parseCursor(Cursor cursor) {
        int flagIndex;
        int timestampIndex;
        VivoSupClipData supClipData;
        String[] mime;
        cursor.getColumnIndex(VivoSupClipDbEntry.COLUMN_NAME_CALLIMGAPK);
        int callingUidIndex = cursor.getColumnIndex(VivoSupClipDbEntry.COLUMN_NAME_CALLIMGUID);
        int userIdIndex = cursor.getColumnIndex(VivoSupClipDbEntry.COLUMN_NAME_USERID);
        int clipIdIndex = cursor.getColumnIndex(VivoSupClipDbEntry.COLUMN_NAME_CLIP_ID);
        int typeIndex = cursor.getColumnIndex("type");
        int labelIndex = cursor.getColumnIndex(VivoSupClipDbEntry.COLUMN_NAME_LABEL);
        int mimitypesIndex = cursor.getColumnIndex("mimetypes");
        int textIndex = cursor.getColumnIndex("text");
        int htmltextIndex = cursor.getColumnIndex("htmltext");
        int urisIndex = cursor.getColumnIndex(VivoSupClipDbEntry.COLUMN_NAME_URIS);
        int thumbailpathIndex = cursor.getColumnIndex(VivoSupClipDbEntry.COLUMN_NAME_THUMBNAIL_PATH);
        int flagIndex2 = cursor.getColumnIndex("flag");
        int timestampIndex2 = cursor.getColumnIndex("timestamp");
        cursor.getColumnIndex("extrabundle");
        cursor.getColumnIndex("extraflag");
        cursor.getColumnIndex("extratext1");
        cursor.getColumnIndex("extratext2");
        int type = cursor.getInt(typeIndex);
        VivoSupClipData supClipData2 = null;
        switch (type) {
            case 1:
                flagIndex = flagIndex2;
                timestampIndex = timestampIndex2;
                VivoSupClipData supClipData3 = new VivoSupTextClipData(type);
                VivoSupTextClipData textClip = (VivoSupTextClipData) supClipData3;
                textClip.setText(cursor.getString(textIndex));
                supClipData = supClipData3;
                break;
            case 2:
                flagIndex = flagIndex2;
                timestampIndex = timestampIndex2;
                VivoSupClipData supClipData4 = new VivoSupHtmlClipData(type);
                VivoSupHtmlClipData htmlClip = (VivoSupHtmlClipData) supClipData4;
                htmlClip.setHtml(cursor.getString(htmltextIndex));
                htmlClip.setText(cursor.getString(textIndex));
                supClipData = supClipData4;
                break;
            case 4:
                flagIndex = flagIndex2;
                timestampIndex = timestampIndex2;
                supClipData2 = new VivoSupImageClipData(type);
                VivoSupImageClipData imageClip = (VivoSupImageClipData) supClipData2;
                String imageuris = cursor.getString(urisIndex);
                if (!TextUtils.isEmpty(imageuris) && !imageuris.equals("default")) {
                    imageClip.setUriStr(imageuris);
                }
                supClipData = supClipData2;
                break;
            case 8:
                supClipData2 = new VivoSupMulImageClipData(type);
                VivoSupMulImageClipData mulimageClip = (VivoSupMulImageClipData) supClipData2;
                timestampIndex = timestampIndex2;
                String mulimageuris = cursor.getString(urisIndex);
                if (TextUtils.isEmpty(mulimageuris) || mulimageuris.equals("default")) {
                    flagIndex = flagIndex2;
                } else {
                    flagIndex = flagIndex2;
                    String[] uriArray = mulimageuris.split(VivoSupClipConstans.VIVO_SUP_SEPARATOR);
                    if (uriArray != null && uriArray.length > 0) {
                        mulimageClip.setUriStrs(uriArray);
                    }
                }
                supClipData = supClipData2;
                break;
            default:
                flagIndex = flagIndex2;
                timestampIndex = timestampIndex2;
                if (VivoSupClipConstans.DEBUG) {
                    VLog.d(TAG, "parse cursor clip type not support");
                }
                supClipData = supClipData2;
                break;
        }
        if (supClipData != null) {
            supClipData.setCallingUid(cursor.getInt(callingUidIndex));
            supClipData.setUserId(cursor.getInt(userIdIndex));
            supClipData.setClipId(cursor.getString(clipIdIndex));
            supClipData.setLabel(cursor.getString(labelIndex));
            String mimetypes = cursor.getString(mimitypesIndex);
            if (!TextUtils.isEmpty(mimetypes) && !mimetypes.equals("default") && (mime = mimetypes.split(VivoSupClipConstans.VIVO_SUP_SEPARATOR)) != null && mime.length > 0) {
                supClipData.setMimeTypes(mime);
            }
            supClipData.setThumbnailPath(cursor.getString(thumbailpathIndex));
            supClipData.setPrivateFlag(cursor.getInt(flagIndex));
            supClipData.setIsLoaded(true);
            supClipData.setTimestamp(cursor.getLong(timestampIndex));
        }
        return supClipData;
    }

    public int deletePartial(ArrayList<String> clipIdArray) {
        String str;
        StringBuilder sb;
        int result = -1;
        boolean deleteAll = true;
        if (clipIdArray != null && this.helper != null) {
            SQLiteDatabase writeDb = this.helper.getWritableDatabase();
            try {
                try {
                    writeDb.beginTransaction();
                    Iterator<String> it = clipIdArray.iterator();
                    while (true) {
                        if (!it.hasNext()) {
                            break;
                        }
                        String clipId = it.next();
                        StringBuffer deleteSql = new StringBuffer();
                        deleteSql.append(VivoSupClipDbEntry.COLUMN_NAME_CLIP_ID).append(" = '").append(clipId).append("'");
                        if (writeDb.delete(VivoSupClipDbEntry.TABLE_NAME, deleteSql.toString(), null) < 0) {
                            deleteAll = false;
                            VLog.d(TAG, "deletePartial failed");
                            break;
                        }
                    }
                    if (deleteAll) {
                        result = 0;
                        writeDb.setTransactionSuccessful();
                        VLog.d(TAG, "deletePartial success");
                    }
                    if (writeDb != null) {
                        try {
                            writeDb.endTransaction();
                            writeDb.close();
                        } catch (Exception e) {
                            e = e;
                            str = TAG;
                            sb = new StringBuilder();
                            VLog.e(str, sb.append("deletePartial close error, ").append(e).toString());
                            return result;
                        }
                    }
                } catch (Exception e2) {
                    VLog.e(TAG, "deletePartial error, " + e2);
                    if (writeDb != null) {
                        try {
                            writeDb.endTransaction();
                            writeDb.close();
                        } catch (Exception e3) {
                            e = e3;
                            str = TAG;
                            sb = new StringBuilder();
                            VLog.e(str, sb.append("deletePartial close error, ").append(e).toString());
                            return result;
                        }
                    }
                }
            } catch (Throwable th) {
                if (writeDb != null) {
                    try {
                        writeDb.endTransaction();
                        writeDb.close();
                    } catch (Exception e4) {
                        VLog.e(TAG, "deletePartial close error, " + e4);
                    }
                }
                throw th;
            }
        }
        return result;
    }
}
