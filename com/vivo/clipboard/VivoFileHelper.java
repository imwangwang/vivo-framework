package com.vivo.clipboard;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.FileUtils;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Size;
import com.vivo.common.provider.MusicStore;
import com.vivo.common.utils.VLog;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/* loaded from: classes.dex */
public class VivoFileHelper {
    private static final String TAG;

    static {
        TAG = VivoSupClipConstans.DEBUG ? VivoSupClipConstans.TAG : "VivoFileHelper";
    }

    public static Bitmap loadThumbnail(Uri uri, Size size) throws IOException {
        if (uri == null || size == null) {
            return null;
        }
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "begin load thubnail  Uri: " + uri.toString());
        }
        Bitmap bitmap = null;
        try {
            Context context = VivoSupClipboardController.getInstance().getContext();
            bitmap = context.getContentResolver().loadThumbnail(uri, size, null);
        } catch (Exception e) {
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(TAG, "load thubnail error Uri: " + uri.toString() + " e:" + e.getMessage());
            }
        }
        if (bitmap != null && VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "load thubnail success  Uri: " + uri.toString());
        }
        return bitmap;
    }

    public static Bitmap loadThumbnail(Context context, Uri uri, Size size) {
        if (uri == null || size == null) {
            return null;
        }
        Bitmap bitmap = null;
        try {
            bitmap = getBitmap(context.getContentResolver(), uri, size);
        } catch (Exception e) {
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(TAG, "load thubnail error Uri: " + uri.toString() + " e:" + e.getMessage());
            }
        }
        if (bitmap != null && VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "load thubnail success  Uri: " + uri.toString());
        }
        return bitmap;
    }

    public static Bitmap getBitmap(ContentResolver cr, Uri uri, Size size) throws IOException {
        if (cr == null || uri == null) {
            return null;
        }
        Size boundSize = getBitmapBounds(cr, uri);
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "getBitmap boundSize: " + (boundSize != null ? boundSize.toString() : " is null "));
        }
        if (boundSize == null) {
            return null;
        }
        int sampleSize = calculateSampleSize(boundSize, size);
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "getBitmap sampleSize: " + sampleSize);
        }
        Bitmap bitmap = getBitmap(cr, uri, sampleSize);
        return bitmap;
    }

    public static Bitmap getBitmap(ContentResolver cr, Uri uri, int sampleSize) throws IOException {
        Bitmap bitmap = null;
        if (cr == null || uri == null) {
            return null;
        }
        InputStream in = null;
        try {
            try {
                in = cr.openInputStream(uri);
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inJustDecodeBounds = false;
                opts.inDither = true;
                opts.inPreferredConfig = Bitmap.Config.RGB_565;
                opts.inSampleSize = sampleSize;
                bitmap = BitmapFactory.decodeStream(in, null, opts);
                if (in != null) {
                    try {
                        in.close();
                    } catch (IOException e) {
                        if (in != null) {
                            try {
                                in.close();
                            } catch (IOException e2) {
                            }
                        }
                    }
                }
            } catch (Exception e3) {
                if (VivoSupClipConstans.DEBUG) {
                    VLog.d(TAG, "getBitmap error: " + e3.getMessage());
                }
                if (in != null) {
                    try {
                        in.close();
                    } catch (IOException e4) {
                        if (in != null) {
                            try {
                                in.close();
                            } catch (IOException e5) {
                            }
                        }
                    }
                }
            }
            if (VivoSupClipConstans.DEBUG) {
                if (bitmap != null) {
                    VLog.d(TAG, "getBitmap bitmap: " + bitmap.getWidth() + " : " + bitmap.getHeight());
                } else {
                    VLog.d(TAG, "getBitmap bitmap is null");
                }
            }
            if (bitmap != null) {
                int degree = getRotateDegree(cr, uri);
                return rotateBitmap(degree, bitmap);
            }
            return bitmap;
        } catch (Throwable e6) {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e7) {
                    if (in != null) {
                        try {
                            in.close();
                        } catch (IOException e8) {
                        }
                    }
                }
            }
            throw e6;
        }
    }

    public static Size getBitmapBounds(ContentResolver cr, Uri uri) throws IOException {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        InputStream in = null;
        try {
            try {
                in = cr.openInputStream(uri);
                opts.inJustDecodeBounds = true;
                opts.inDither = true;
                opts.inPreferredConfig = Bitmap.Config.RGB_565;
                BitmapFactory.decodeStream(in, null, opts);
            } catch (Exception e) {
                if (VivoSupClipConstans.DEBUG) {
                    VLog.d(TAG, "getBitmap Bounds error: " + e.getMessage());
                }
                if (in != null) {
                    try {
                        in.close();
                    } catch (IOException e2) {
                        if (in != null) {
                            try {
                                in.close();
                            } catch (IOException e3) {
                            }
                        }
                    }
                }
            }
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e4) {
                    if (in != null) {
                        try {
                            in.close();
                        } catch (IOException e5) {
                        }
                    }
                }
            }
            if (opts.outWidth <= 0 || opts.outHeight <= 0) {
                return null;
            }
            return new Size(opts.outWidth, opts.outHeight);
        } catch (Throwable th) {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e6) {
                    if (in != null) {
                        try {
                            in.close();
                        } catch (IOException e7) {
                        }
                    }
                }
            }
            throw th;
        }
    }

    public static int calculateSampleSize(Size currentSize, Size requestedSize) {
        int inSampleSize = 1;
        if (currentSize.getHeight() > requestedSize.getHeight() || currentSize.getWidth() > requestedSize.getWidth()) {
            int halfHeight = currentSize.getHeight() / 2;
            int halfWidth = currentSize.getWidth() / 2;
            while (halfHeight / inSampleSize >= requestedSize.getHeight() && halfWidth / inSampleSize >= requestedSize.getWidth()) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }

    public static Bitmap rotateBitmap(int degree, Bitmap bitmap) {
        if (degree != 0 && bitmap != null) {
            try {
                int width = bitmap.getWidth();
                int height = bitmap.getHeight();
                Matrix m = new Matrix();
                m.setRotate(degree, width / 2, height / 2);
                if (VivoSupClipConstans.DEBUG) {
                    VLog.d(TAG, "rotate bitmap degree: " + degree);
                }
                return Bitmap.createBitmap(bitmap, 0, 0, width, height, m, false);
            } catch (Exception e) {
                if (VivoSupClipConstans.DEBUG) {
                    VLog.d(TAG, "rotateBitmap error: " + e.getMessage());
                    return bitmap;
                }
                return bitmap;
            }
        }
        return bitmap;
    }

    public static int getRotateDegree(ContentResolver cr, Uri uri) throws IOException {
        int degree = 0;
        InputStream in = null;
        try {
            try {
                in = cr.openInputStream(uri);
                ExifInterface exif = new ExifInterface(in);
                int orientation = exif.getAttributeInt("Orientation", 1);
                if (VivoSupClipConstans.DEBUG) {
                    VLog.d(TAG, "bitmap orientation: " + orientation);
                }
                switch (orientation) {
                    case 3:
                        degree = 180;
                        break;
                    case 6:
                        degree = 90;
                        break;
                    case 8:
                        degree = 270;
                        break;
                }
            } catch (Throwable e) {
                if (in != null) {
                    try {
                        in.close();
                    } catch (IOException e2) {
                        if (in != null) {
                            try {
                                in.close();
                            } catch (IOException e3) {
                            }
                        }
                    }
                }
                throw e;
            }
        } catch (Exception e4) {
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(TAG, "getBitmap Bounds error: " + e4.getMessage());
            }
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e5) {
                    if (in != null) {
                        try {
                            in.close();
                        } catch (IOException e6) {
                        }
                    }
                }
            }
        }
        if (in != null) {
            try {
                in.close();
            } catch (IOException e7) {
                if (in != null) {
                    try {
                        in.close();
                    } catch (IOException e8) {
                    }
                }
            }
        }
        return degree;
    }

    public static String getType(Context context, Uri uri) {
        if (uri == null || context == null) {
            return null;
        }
        String type = null;
        try {
            type = context.getContentResolver().getType(uri);
        } catch (Exception e) {
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(TAG, "getType error Uri: " + uri.toString() + " e:" + e.getMessage());
            }
        }
        if (type != null && VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "getType success  Uri: " + uri.toString() + " type: " + type);
        }
        return type;
    }

    public static String getNameFromUri(Uri uri) {
        String name = null;
        if (uri != null) {
            name = uri.getLastPathSegment();
        }
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "get name form  Uri name: " + name + " uri:" + uri);
        }
        return name;
    }

    public static void createImageLocalFolder() {
        File imageLocal = new File(VivoSupClipConstans.IMAGE_PATH_LOCAL);
        if (!imageLocal.exists()) {
            boolean result = imageLocal.mkdirs();
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(TAG, "mk dirs " + imageLocal.getPath() + " result:" + result);
                return;
            }
            return;
        }
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "delete dir contents");
        }
        try {
            deleteContentsByTime(imageLocal, VivoSupClipConstans.LAST_FILE_TIME);
        } catch (Exception e) {
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(TAG, "delete dir contents error:" + e.getMessage());
            }
        }
    }

    public static void deleteContentsByTime(File dir, long time) {
        long curTime = System.currentTimeMillis();
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                long fileTime = file.lastModified();
                if (curTime - fileTime > time) {
                    if (file.isDirectory()) {
                        FileUtils.deleteContents(file);
                    }
                    if (!file.delete() && VivoSupClipConstans.DEBUG) {
                        VLog.d(TAG, "Failed to delete file:" + file);
                    }
                }
            }
        }
    }

    public static void copyFileByUri(Context context, Uri srcUri, String dstPath) throws IOException {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "copyFileByUri begin srcUri: " + srcUri + " dstPath:" + dstPath);
        }
        createImageLocalFolder();
        InputStream in = null;
        OutputStream out = null;
        try {
            try {
                in = context.getContentResolver().openInputStream(srcUri);
                out = new FileOutputStream(new File(dstPath));
                if (in != null) {
                    byte[] pBytes = new byte[4096];
                    while (true) {
                        int len = in.read(pBytes);
                        if (len == -1) {
                            break;
                        } else {
                            out.write(pBytes, 0, len);
                        }
                    }
                }
                if (in != null) {
                    in.close();
                }
                out.close();
            } catch (Exception e) {
                if (VivoSupClipConstans.DEBUG) {
                    VLog.d(TAG, "copyFileByUri error:" + e.getMessage());
                }
                if (in != null) {
                    in.close();
                }
                if (out != null) {
                    out.close();
                }
            }
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(TAG, "copyFileByUri end srcUri: " + srcUri + " dstPath:" + dstPath);
            }
        } catch (Throwable th) {
            if (in != null) {
                try {
                    in.close();
                } catch (Exception e2) {
                    throw th;
                }
            }
            if (out != null) {
                out.close();
            }
            throw th;
        }
    }

    public static String getPathFromUri(Context context, Uri uri) {
        if (context == null || uri == null) {
            return null;
        }
        return getPathFromUriInternal(context, uri);
    }

    private static String getPathFromUriInternal(Context context, Uri uri) {
        String scheme = uri.getScheme();
        if ("file".equals(scheme)) {
            return uri.getPath();
        }
        if ("content".equals(scheme)) {
            if (DocumentsContract.isDocumentUri(context, uri)) {
                if (isDownloadsDocument(uri)) {
                    String id = DocumentsContract.getDocumentId(uri);
                    Uri contentUri = ContentUris.withAppendedId(Uri.parse("content://downloads/public_downloads"), Long.valueOf(id).longValue());
                    return getDataColumn(context, contentUri, null, null);
                }
                if (isMediaDocument(uri)) {
                    return getFilePathFromMediaDocument(uri, context);
                }
            } else {
                if (isGooglePhotoContent(uri)) {
                    return uri.getLastPathSegment();
                }
                return getDataColumn(context, uri, null, null);
            }
        }
        return null;
    }

    private static String getFilePathFromMediaDocument(Uri uri, Context context) {
        String docId = DocumentsContract.getDocumentId(uri);
        String[] split = docId.split(":");
        String type = split[0];
        Uri contentUri = null;
        if ("image".equals(type)) {
            contentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        } else if ("video".equals(type)) {
            contentUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
        } else if ("audio".equals(type)) {
            contentUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        }
        String[] selectionArgs = {split[1]};
        return getDataColumn(context, contentUri, "_id=?", selectionArgs);
    }

    private static String getDataColumn(Context context, Uri uri, String selection, String[] selectionArgs) {
        Cursor cursor = null;
        String[] projection = {MusicStore.BucketColumns.BUCKET_PATH};
        try {
            try {
                cursor = context.getContentResolver().query(uri, projection, selection, selectionArgs, null);
            } catch (Exception e) {
                VLog.e(TAG, "getFilePathFromMediaDocument getDataColumn error");
                if (cursor == null || cursor.isClosed()) {
                    return null;
                }
            }
            if (cursor == null || !cursor.moveToFirst()) {
                if (cursor == null || cursor.isClosed()) {
                    return null;
                }
                cursor.close();
                return null;
            }
            int index = cursor.getColumnIndexOrThrow(MusicStore.BucketColumns.BUCKET_PATH);
            String string = cursor.getString(index);
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
            return string;
        } catch (Throwable th) {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
            throw th;
        }
    }

    private static boolean isGooglePhotoContent(Uri uri) {
        return "com.google.android.apps.photos.content".equals(uri.getAuthority());
    }

    private static boolean isGooglePhotoContentprovider(Uri uri) {
        return "com.google.android.apps.photos.contentprovider".equals(uri.getAuthority());
    }

    private static boolean isExternalStorageDocument(Uri uri) {
        return "com.android.externalstorage.documents".equals(uri.getAuthority());
    }

    private static boolean isDownloadsDocument(Uri uri) {
        return "com.android.providers.downloads.documents".equals(uri.getAuthority());
    }

    private static boolean isMediaDocument(Uri uri) {
        return "com.android.providers.media.documents".equals(uri.getAuthority());
    }

    /* JADX WARN: Removed duplicated region for block: B:39:0x0093 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static java.lang.String bitmapToBase64(android.graphics.Bitmap r7) {
        /*
            r0 = 0
            r1 = 0
            java.lang.String r2 = "bitmap to Base64 Close out stream error: "
            if (r7 == 0) goto L91
            java.io.ByteArrayOutputStream r3 = new java.io.ByteArrayOutputStream     // Catch: java.lang.Throwable -> L1f java.lang.Exception -> L21
            r3.<init>()     // Catch: java.lang.Throwable -> L1f java.lang.Exception -> L21
            r1 = r3
            android.graphics.Bitmap$CompressFormat r3 = android.graphics.Bitmap.CompressFormat.PNG     // Catch: java.lang.Throwable -> L1f java.lang.Exception -> L21
            r4 = 100
            r7.compress(r3, r4, r1)     // Catch: java.lang.Throwable -> L1f java.lang.Exception -> L21
            byte[] r3 = r1.toByteArray()     // Catch: java.lang.Throwable -> L1f java.lang.Exception -> L21
            r4 = 0
            java.lang.String r3 = android.util.Base64.encodeToString(r3, r4)     // Catch: java.lang.Throwable -> L1f java.lang.Exception -> L21
            r0 = r3
            goto L91
        L1f:
            r3 = move-exception
            goto L69
        L21:
            r3 = move-exception
            boolean r4 = com.vivo.clipboard.VivoSupClipConstans.DEBUG     // Catch: java.lang.Throwable -> L1f
            if (r4 == 0) goto L42
            java.lang.String r4 = com.vivo.clipboard.VivoFileHelper.TAG     // Catch: java.lang.Throwable -> L1f
            java.lang.StringBuilder r5 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L1f
            r5.<init>()     // Catch: java.lang.Throwable -> L1f
            java.lang.String r6 = "bitmap to Base64 error: "
            java.lang.StringBuilder r5 = r5.append(r6)     // Catch: java.lang.Throwable -> L1f
            java.lang.String r6 = r3.getMessage()     // Catch: java.lang.Throwable -> L1f
            java.lang.StringBuilder r5 = r5.append(r6)     // Catch: java.lang.Throwable -> L1f
            java.lang.String r5 = r5.toString()     // Catch: java.lang.Throwable -> L1f
            com.vivo.common.utils.VLog.d(r4, r5)     // Catch: java.lang.Throwable -> L1f
        L42:
            if (r1 == 0) goto L68
            r1.close()     // Catch: java.io.IOException -> L48
            goto L68
        L48:
            r3 = move-exception
            boolean r4 = com.vivo.clipboard.VivoSupClipConstans.DEBUG
            if (r4 == 0) goto L67
            java.lang.String r4 = com.vivo.clipboard.VivoFileHelper.TAG
            java.lang.StringBuilder r5 = new java.lang.StringBuilder
            r5.<init>()
        L54:
            java.lang.StringBuilder r2 = r5.append(r2)
            java.lang.String r5 = r3.getMessage()
            java.lang.StringBuilder r2 = r2.append(r5)
            java.lang.String r2 = r2.toString()
            com.vivo.common.utils.VLog.d(r4, r2)
        L67:
            goto La4
        L68:
            goto La4
        L69:
            if (r1 == 0) goto L8f
            r1.close()     // Catch: java.io.IOException -> L6f
            goto L8f
        L6f:
            r4 = move-exception
            boolean r5 = com.vivo.clipboard.VivoSupClipConstans.DEBUG
            if (r5 == 0) goto L90
            java.lang.String r5 = com.vivo.clipboard.VivoFileHelper.TAG
            java.lang.StringBuilder r6 = new java.lang.StringBuilder
            r6.<init>()
            java.lang.StringBuilder r2 = r6.append(r2)
            java.lang.String r6 = r4.getMessage()
            java.lang.StringBuilder r2 = r2.append(r6)
            java.lang.String r2 = r2.toString()
            com.vivo.common.utils.VLog.d(r5, r2)
            goto L90
        L8f:
        L90:
            throw r3
        L91:
            if (r1 == 0) goto L68
            r1.close()     // Catch: java.io.IOException -> L97
            goto L68
        L97:
            r3 = move-exception
            boolean r4 = com.vivo.clipboard.VivoSupClipConstans.DEBUG
            if (r4 == 0) goto L67
            java.lang.String r4 = com.vivo.clipboard.VivoFileHelper.TAG
            java.lang.StringBuilder r5 = new java.lang.StringBuilder
            r5.<init>()
            goto L54
        La4:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.clipboard.VivoFileHelper.bitmapToBase64(android.graphics.Bitmap):java.lang.String");
    }

    public static Bitmap base64ToBitmap(String base64Data) {
        if (base64Data == null) {
            return null;
        }
        byte[] bytes = Base64.decode(base64Data, 0);
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }

    public static void saveBase64File(String filename, String base64Data) throws IOException {
        byte[] bytes = Base64.decode(base64Data, 0);
        FileUtils.bytesToFile(filename, bytes);
    }

    public static Bitmap readToBitmap(String filename) {
        String base64Data = null;
        try {
            byte[] bytes = readToBytes(filename);
            if (bytes != null) {
                base64Data = Base64.encodeToString(bytes, 0);
            }
        } catch (IOException e) {
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(TAG, "read to bytes error: " + e.getMessage());
            }
        }
        if (base64Data == null) {
            return null;
        }
        Bitmap bitmap = base64ToBitmap(base64Data);
        return bitmap;
    }

    public static byte[] readToBytes(String filename) throws IOException {
        if (filename != null) {
            File file = new File(filename);
            if (file.exists()) {
                BufferedInputStream in = null;
                ByteArrayOutputStream out = null;
                try {
                    try {
                        BufferedInputStream in2 = new BufferedInputStream(new FileInputStream(file));
                        out = new ByteArrayOutputStream();
                        byte[] buffer = new byte[1024];
                        while (true) {
                            int len = in2.read(buffer, 0, 1024);
                            if (len == -1) {
                                break;
                            }
                            out.write(buffer, 0, len);
                        }
                        in2.close();
                        in = null;
                        byte[] byteArray = out.toByteArray();
                        if (0 != 0) {
                            try {
                                in.close();
                            } catch (IOException e) {
                                if (VivoSupClipConstans.DEBUG) {
                                    VLog.d(TAG, "read to Bytes Close out stream error: " + e.getMessage());
                                }
                            }
                        }
                        out.close();
                        return byteArray;
                    } catch (IOException e2) {
                        throw e2;
                    }
                } catch (Throwable th) {
                    if (in != null) {
                        try {
                            in.close();
                        } catch (IOException e3) {
                            if (VivoSupClipConstans.DEBUG) {
                                VLog.d(TAG, "read to Bytes Close out stream error: " + e3.getMessage());
                            }
                            throw th;
                        }
                    }
                    if (out != null) {
                        out.close();
                    }
                    throw th;
                }
            }
            return null;
        }
        return null;
    }
}
