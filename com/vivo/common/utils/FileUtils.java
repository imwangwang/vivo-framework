package com.vivo.common.utils;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaFile;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Environment;
import android.os.StatFs;
import android.provider.MediaStore;
import android.webkit.MimeTypeMap;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.common.provider.MusicStore;
import com.vivo.common.utils.HanziToPinyin;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.io.Writer;
import java.nio.channels.Channel;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class FileUtils {
    public static final int FILE_CREATE_ERROR_DEST_EXIST = 1;
    public static final int FILE_CREATE_ERROR_DEST_STRING_NULL = 2;
    public static final int FILE_CREATE_ERROR_UNKNOWN = 3;
    public static final int FILE_CREATE_MSG_SUCEEDED = 0;
    public static final int FILE_RENAME_ERROR_DEST_EXIST = 3;
    public static final int FILE_RENAME_ERROR_DEST_STRING_NULL = 4;
    public static final int FILE_RENAME_ERROR_NAME_NOT_CHANGE = 2;
    public static final int FILE_RENAME_ERROR_SRC_NULL = 1;
    public static final int FILE_RENAME_ERROR_UNKNOWN = 5;
    public static final int FILE_RENAME_MSG_SUCEEDED = 0;
    private static final long INITIALCRC = -1;
    private static final String LOGTAG = "FileUtils";
    public static final long LOW_STORAGE_THRESHOLD = 1048576;
    private static final long POLY64REV = -7661587058870466123L;
    public static final long VERY_LOW_STORAGE_THRESHOLD = 65536;
    private static boolean init = false;
    private static long[] CRCTable = new long[256];
    private static final String THUMBNAIL_FOLDER = Environment.getExternalStorageDirectory().getAbsolutePath().toLowerCase() + "/.thumbnail/";
    public static final char[] FILENAME_ILLCHAR = {'\\', '/', ':', '*', '?', '\"', '<', '>', '|', '\n'};

    public static String getExtensionWithDot(String name) {
        String name2;
        int dot;
        int dot2;
        String tmp;
        if (name == null || name.length() <= 0 || (dot = (name2 = name.toLowerCase()).lastIndexOf(".")) < 0) {
            return null;
        }
        String ret = name2.substring(dot);
        String tmp2 = name2.substring(0, dot);
        if (tmp2 != null && tmp2.length() > 0 && (dot2 = tmp2.lastIndexOf(".")) >= 0 && (tmp = tmp2.substring(dot2)) != null && tmp.length() > 0 && tmp.equalsIgnoreCase(".tar")) {
            return name2.substring(dot2);
        }
        return ret;
    }

    public static String getExtensionWithoutDot(String name) {
        int dot;
        String tmp;
        if (name == null || name.length() <= 0) {
            return null;
        }
        String name2 = name.toLowerCase();
        int dot2 = name2.lastIndexOf(".");
        String ret = null;
        if (dot2 >= 0) {
            ret = name2.substring(dot2);
            String tmp2 = name2.substring(0, dot2);
            if (tmp2 != null && tmp2.length() > 0 && (dot = tmp2.lastIndexOf(".")) >= 0 && (tmp = tmp2.substring(dot)) != null && tmp.length() > 0 && tmp.equalsIgnoreCase(".tar")) {
                ret = name2.substring(dot);
            }
        }
        if (ret != null && ret.length() > 1) {
            return ret.substring(1);
        }
        return ret;
    }

    public static String getFileNameWithoutExtension(String name) {
        String tmp;
        String tmp2;
        if (name == null || name.length() <= 0) {
            return null;
        }
        int dot = name.lastIndexOf(".");
        if (dot < 0 || (tmp = name.substring(0, dot)) == null || tmp.length() <= 0) {
            return name;
        }
        int dot2 = tmp.lastIndexOf(".");
        if (dot2 < 0 || (tmp2 = tmp.substring(dot2)) == null || tmp2.length() <= 0 || !tmp2.equalsIgnoreCase(".tar")) {
            return tmp;
        }
        String ret = name.substring(0, dot2);
        return ret;
    }

    public static String getNewFileNameWithoutExtension(String currDir, String name, String extensionWithDot) {
        if (currDir == null || currDir.length() <= 0 || name == null || name.length() <= 0) {
            return null;
        }
        if (extensionWithDot == null) {
            extensionWithDot = "";
        }
        String path = currDir + VivoRemoteClipConstans.UNIX_SEPARATOR + name + extensionWithDot;
        File f = new File(path);
        if (!f.exists()) {
            return name;
        }
        int i = 0;
        String tmpName = null;
        while (f.exists()) {
            i++;
            tmpName = name + i;
            String path2 = currDir + VivoRemoteClipConstans.UNIX_SEPARATOR + tmpName + extensionWithDot;
            f = new File(path2);
        }
        return tmpName;
    }

    public static String getCopyFileNameWithExtension(String currDir, String name, String extensionWithDot) {
        if (currDir == null || currDir.length() <= 0 || name == null || name.length() <= 0) {
            return null;
        }
        if (extensionWithDot == null) {
            extensionWithDot = "";
        }
        String tmpName = name + extensionWithDot;
        String path = currDir + VivoRemoteClipConstans.UNIX_SEPARATOR + tmpName;
        File f = new File(path);
        if (!f.exists()) {
            return tmpName;
        }
        int i = 0;
        while (f.exists()) {
            i++;
            tmpName = name + "(" + i + ")" + extensionWithDot;
            String path2 = currDir + VivoRemoteClipConstans.UNIX_SEPARATOR + tmpName;
            f = new File(path2);
        }
        return tmpName;
    }

    public static final long Crc64Long(String in) {
        if (in == null || in.length() == 0) {
            return 0L;
        }
        long crc = INITIALCRC;
        if (!init) {
            for (int i = 0; i < 256; i++) {
                long part = i;
                for (int j = 0; j < 8; j++) {
                    int value = ((int) part) & 1;
                    if (value != 0) {
                        part = (part >> 1) ^ POLY64REV;
                    } else {
                        part >>= 1;
                    }
                }
                CRCTable[i] = part;
            }
            init = true;
        }
        int length = in.length();
        for (int k = 0; k < length; k++) {
            char c = in.charAt(k);
            crc = CRCTable[(((int) crc) ^ c) & 255] ^ (crc >> 8);
        }
        return crc;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:100:0x019f  */
    /* JADX WARN: Removed duplicated region for block: B:108:0x01df A[Catch: all -> 0x0219, TRY_LEAVE, TryCatch #17 {all -> 0x0219, blocks: (B:108:0x01df, B:106:0x01be), top: B:185:0x01be }] */
    /* JADX WARN: Removed duplicated region for block: B:111:0x0201 A[Catch: all -> 0x0210, TRY_LEAVE, TryCatch #11 {all -> 0x0210, blocks: (B:110:0x01fd, B:111:0x0201), top: B:173:0x01dd }] */
    /* JADX WARN: Removed duplicated region for block: B:129:0x027a  */
    /* JADX WARN: Removed duplicated region for block: B:177:0x01a3 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:185:0x01be A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:79:0x0146  */
    /* JADX WARN: Removed duplicated region for block: B:99:0x019c  */
    /* JADX WARN: Type inference failed for: r0v14, types: [android.net.Uri] */
    /* JADX WARN: Type inference failed for: r0v31, types: [android.net.Uri] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static android.graphics.Bitmap getThumbnail(android.content.Context r28, long r29, int r31, boolean r32, java.lang.String r33) {
        /*
            Method dump skipped, instructions count: 694
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.common.utils.FileUtils.getThumbnail(android.content.Context, long, int, boolean, java.lang.String):android.graphics.Bitmap");
    }

    public static void deleteVideoThumbnail(Context context, File f) {
        long origId = getMediaFileIdInDatabase(context, f);
        if (origId < 0) {
            return;
        }
        Cursor cursor = null;
        Uri uri = MediaStore.Video.Thumbnails.EXTERNAL_CONTENT_URI;
        ContentResolver cr = context.getContentResolver();
        String[] cols = {"_id", MusicStore.BucketColumns.BUCKET_PATH};
        try {
            try {
                cursor = cr.query(uri, cols, "video_id=" + origId, null, null);
                if (cursor != null && cursor.getCount() > 0) {
                    while (cursor.moveToNext()) {
                        long id = cursor.getLong(0);
                        String p = cursor.getString(1);
                        if (p != null && p.length() > 0) {
                            try {
                                new File(p).delete();
                            } catch (Throwable th) {
                            }
                        }
                        cr.delete(uri, "_id=" + id, null);
                    }
                }
                if (cursor != null) {
                    cursor.close();
                }
            } catch (Throwable e) {
                try {
                    e.printStackTrace();
                    if (cursor != null) {
                        cursor.close();
                    }
                } catch (Throwable th2) {
                    if (cursor != null) {
                        try {
                            cursor.close();
                        } catch (Throwable th3) {
                        }
                    }
                    throw th2;
                }
            }
        } catch (Throwable th4) {
        }
    }

    public static int[] getImageDimension(File file) {
        if (file == null || !file.exists() || file.isDirectory()) {
            return null;
        }
        int[] ret = new int[2];
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        options.outWidth = 0;
        options.outHeight = 0;
        options.inSampleSize = 1;
        try {
            BitmapFactory.decodeFile(file.getAbsolutePath(), options);
            ret[0] = options.outWidth;
            ret[1] = options.outHeight;
            return ret;
        } catch (Throwable th) {
            return null;
        }
    }

    public static int[] getVideoDimension(File file) {
        if (file == null || !file.exists() || file.isDirectory()) {
            return null;
        }
        int[] array = new int[2];
        int[] ret = array;
        MediaMetadataRetriever retriever = null;
        try {
            try {
                retriever = new MediaMetadataRetriever();
                retriever.setDataSource(file.getAbsolutePath());
                Bitmap bitmap = retriever.getFrameAtTime();
                if (bitmap != null) {
                    array[0] = bitmap.getWidth();
                    array[1] = bitmap.getHeight();
                } else {
                    ret = null;
                }
                retriever.release();
            } catch (Throwable th) {
                ret = null;
                if (retriever != null) {
                    retriever.release();
                }
            }
        } catch (Throwable th2) {
        }
        return ret;
    }

    public static long getMediaFileIdInDatabase(Context context, File file) {
        Uri uri;
        if (context == null || file == null || !file.exists() || file.isDirectory()) {
            return INITIALCRC;
        }
        if (isImageFile(file)) {
            uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        } else if (isAudioFile(file)) {
            uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        } else {
            if (!isVideoFile(file)) {
                return INITIALCRC;
            }
            uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
        }
        ContentResolver resolver = context.getContentResolver();
        Cursor cursor = null;
        String[] cols = {"_id"};
        long ret = INITIALCRC;
        try {
            cursor = resolver.query(uri, cols, "_data=?", new String[]{file.getAbsolutePath()}, null);
        } catch (Throwable e) {
            e.printStackTrace();
        }
        if (cursor != null) {
            try {
                if (cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    ret = cursor.getLong(0);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                }
            }
        }
        return ret;
    }

    public static Uri getFileUri(Context context, File file) {
        if (context == null || file == null) {
            return null;
        }
        Uri uri = Uri.fromFile(file);
        if (file.exists() && file.isFile()) {
            if (isImageFile(file)) {
                long id = getMediaFileIdInDatabase(context, file);
                if (id != INITIALCRC) {
                    return ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id);
                }
                scanMediaFile(context, file);
                return uri;
            }
            if (isAudioFile(file)) {
                long id2 = getMediaFileIdInDatabase(context, file);
                if (id2 != INITIALCRC) {
                    return ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id2);
                }
                scanMediaFile(context, file);
                return uri;
            }
            if (isVideoFile(file)) {
                long id3 = getMediaFileIdInDatabase(context, file);
                if (id3 != INITIALCRC) {
                    return ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id3);
                }
                scanMediaFile(context, file);
                return uri;
            }
            return uri;
        }
        return uri;
    }

    public static Uri getFileUriWithFileScheme(File file) {
        if (file == null) {
            return null;
        }
        return Uri.fromFile(file);
    }

    public static void scanAllMediaFile(Context context) {
        scanMediaFile(context, new File(Environment.getExternalStorageDirectory().getAbsolutePath().toLowerCase()));
    }

    public static void scanMediaFile(Context context, File file) {
        if (context == null || file == null) {
            return;
        }
        Uri uri = getFileUriWithFileScheme(file);
        Intent intent = new Intent("android.intent.action.MEDIA_SCANNER_SCAN_FILE");
        intent.setData(uri);
        try {
            context.sendBroadcast(intent);
        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    public static File createFile(String path, int[] retCode) {
        if (retCode == null || retCode.length <= 0) {
            return null;
        }
        if (path == null || path.length() <= 0) {
            retCode[0] = 2;
            return null;
        }
        File f = new File(path);
        if (f.exists()) {
            retCode[0] = 1;
            return null;
        }
        try {
            f.createNewFile();
            retCode[0] = 0;
            return f;
        } catch (Throwable th) {
            retCode[0] = 3;
            return null;
        }
    }

    public static File createDir(String path, int[] retCode) {
        if (retCode == null || retCode.length <= 0) {
            return null;
        }
        if (path == null || path.length() <= 0) {
            retCode[0] = 2;
            return null;
        }
        File f = new File(path);
        if (f.exists()) {
            retCode[0] = 1;
            return null;
        }
        try {
            f.mkdir();
            retCode[0] = 0;
            return f;
        } catch (Throwable th) {
            retCode[0] = 3;
            return null;
        }
    }

    public static int renameFile(File srcFile, String dest, Context context) {
        boolean result;
        if (srcFile == null || !srcFile.exists()) {
            return 1;
        }
        if (dest == null || dest.length() <= 0) {
            return 4;
        }
        boolean onlyCaseChanged = false;
        String srcPath = srcFile.getAbsolutePath();
        if (srcPath.equals(dest)) {
            return 2;
        }
        if (srcPath.equalsIgnoreCase(dest)) {
            onlyCaseChanged = true;
        }
        File destFile = new File(dest);
        if (!onlyCaseChanged && destFile.exists()) {
            return 3;
        }
        try {
            if (!onlyCaseChanged) {
                result = srcFile.renameTo(destFile);
            } else {
                File tmpFile = new File(srcPath + Long.toString(Crc64Long(srcPath)));
                srcFile.renameTo(tmpFile);
                result = tmpFile.renameTo(destFile);
            }
            Uri uri = null;
            if (isImageFile(destFile)) {
                uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
            } else if (isAudioFile(destFile)) {
                uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
            } else if (isVideoFile(destFile)) {
                uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
            }
            if (uri != null) {
                ContentResolver resolver = context.getContentResolver();
                ContentValues values = new ContentValues();
                values.put("_display_name", destFile.getName());
                values.put(MusicStore.BucketColumns.BUCKET_PATH, destFile.getAbsolutePath());
                resolver.update(uri, values, "_data=?", new String[]{srcPath});
                scanMediaFile(context, destFile);
            } else if (destFile.isDirectory()) {
                scanAllMediaFile(context);
            }
        } catch (Throwable th) {
            result = false;
        }
        if (!result) {
            return 5;
        }
        return 0;
    }

    public static boolean isMediaScannerScanning(ContentResolver cr) {
        if (cr == null) {
            return false;
        }
        boolean result = false;
        Cursor cursor = null;
        try {
            cursor = cr.query(MediaStore.getMediaScannerUri(), new String[]{"volume"}, null, null, null);
        } catch (Throwable e) {
            e.printStackTrace();
        }
        if (cursor != null) {
            try {
                if (cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    result = "external".equals(cursor.getString(0));
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                }
            }
        }
        return result;
    }

    public static boolean isMediaFile(File f) {
        if (f == null) {
            return false;
        }
        String extension = getExtensionWithoutDot(f.getName());
        if (!isImageFile(extension) && !isAudioFile(extension) && !isVideoFile(extension)) {
            return false;
        }
        return true;
    }

    public static boolean isVideoOrImage(File f) {
        if (f == null) {
            return false;
        }
        String extension = getExtensionWithoutDot(f.getName());
        if (!isVideoFile(extension) && !isImageFile(extension)) {
            return false;
        }
        return true;
    }

    public static boolean isVideoFile(File f) {
        if (f == null) {
            return false;
        }
        String extension = getExtensionWithoutDot(f.getName());
        return isVideoFile(extension);
    }

    public static boolean isVideoFile(String extension) {
        if (extension == null || extension.length() <= 0 || !MediaFile.isVideoFileType(MediaFile.getFileTypeForMimeType(VivoFileMimeType.getMimeType("a." + extension)))) {
            return false;
        }
        return true;
    }

    public static boolean isAudioFile(File f) {
        if (f == null) {
            return false;
        }
        String extension = getExtensionWithoutDot(f.getName());
        return isAudioFile(extension);
    }

    public static boolean isAudioFile(String extension) {
        if (extension == null || extension.length() <= 0 || !MediaFile.isAudioFileType(MediaFile.getFileTypeForMimeType(VivoFileMimeType.getMimeType("a." + extension)))) {
            return false;
        }
        return true;
    }

    public static boolean isImageFile(File f) {
        if (f == null) {
            return false;
        }
        String extension = getExtensionWithoutDot(f.getName());
        return isImageFile(extension);
    }

    public static boolean isImageFile(String extension) {
        if (extension == null || extension.length() <= 0 || !MediaFile.isImageFileType(MediaFile.getFileTypeForMimeType(VivoFileMimeType.getMimeType("a." + extension)))) {
            return false;
        }
        return true;
    }

    public static boolean isTxtFile(File f) {
        String extension;
        if (f == null || (extension = getExtensionWithoutDot(f.getName())) == null || extension.length() <= 0) {
            return false;
        }
        return isTxtFile(extension);
    }

    public static boolean isTxtFile(String extension) {
        if ("txt".equalsIgnoreCase(extension)) {
            return true;
        }
        return false;
    }

    public static boolean isApkFile(File f) {
        String extension;
        if (f == null || (extension = getExtensionWithoutDot(f.getName())) == null || extension.length() <= 0) {
            return false;
        }
        return isApkFile(extension);
    }

    public static boolean isApkFile(String extension) {
        if ("apk".equalsIgnoreCase(extension)) {
            return true;
        }
        return false;
    }

    public static boolean isPdfFile(File f) {
        String extension;
        if (f == null || (extension = getExtensionWithoutDot(f.getName())) == null || extension.length() <= 0) {
            return false;
        }
        return isPdfFile(extension);
    }

    public static boolean isPdfFile(String extension) {
        if ("pdf".equalsIgnoreCase(extension)) {
            return true;
        }
        return false;
    }

    public static boolean isDocFile(File f) {
        String extension;
        if (f == null || (extension = getExtensionWithoutDot(f.getName())) == null || extension.length() <= 0) {
            return false;
        }
        return isDocFile(extension);
    }

    public static boolean isDocFile(String extension) {
        if ("doc".equalsIgnoreCase(extension)) {
            return true;
        }
        return false;
    }

    public static boolean isXlsFile(File f) {
        String extension;
        if (f == null || (extension = getExtensionWithoutDot(f.getName())) == null || extension.length() <= 0) {
            return false;
        }
        return isXlsFile(extension);
    }

    public static boolean isXlsFile(String extension) {
        if ("xls".equalsIgnoreCase(extension)) {
            return true;
        }
        return false;
    }

    public static boolean isPptFile(File f) {
        String extension;
        if (f == null || (extension = getExtensionWithoutDot(f.getName())) == null || extension.length() <= 0) {
            return false;
        }
        return isPptFile(extension);
    }

    public static boolean isPptFile(String extension) {
        if ("ppt".equalsIgnoreCase(extension)) {
            return true;
        }
        return false;
    }

    public static boolean isExeFile(File f) {
        String extension;
        if (f == null || (extension = getExtensionWithoutDot(f.getName())) == null || extension.length() <= 0) {
            return false;
        }
        return isExeFile(extension);
    }

    public static boolean isExeFile(String extension) {
        if ("exe".equalsIgnoreCase(extension)) {
            return true;
        }
        return false;
    }

    public static boolean isVcfFile(File f) {
        String extension;
        if (f == null || (extension = getExtensionWithoutDot(f.getName())) == null || extension.length() <= 0) {
            return false;
        }
        return isVcfFile(extension);
    }

    public static boolean isVcfFile(String extension) {
        if ("vcf".equalsIgnoreCase(extension)) {
            return true;
        }
        return false;
    }

    public static boolean isCsvFile(File f) {
        String extension;
        if (f == null || (extension = getExtensionWithoutDot(f.getName())) == null || extension.length() <= 0) {
            return false;
        }
        return isCsvFile(extension);
    }

    public static boolean isCsvFile(String extension) {
        if ("csv".equalsIgnoreCase(extension)) {
            return true;
        }
        return false;
    }

    public static boolean isHtmlFile(File f) {
        String extension;
        if (f == null || (extension = getExtensionWithoutDot(f.getName())) == null || extension.length() <= 0) {
            return false;
        }
        return isHtmlFile(extension);
    }

    public static boolean isHtmlFile(String extension) {
        if ("html".equalsIgnoreCase(extension) || "htm".equalsIgnoreCase(extension)) {
            return true;
        }
        return false;
    }

    public static boolean canUncompress(String srcFileName) {
        String extension;
        if (srcFileName == null || srcFileName.length() <= 0 || (extension = getExtensionWithoutDot(srcFileName)) == null || extension.length() <= 0) {
            return false;
        }
        return isCompressedFile(extension);
    }

    public static boolean isCompressedFile(String extension) {
        if (extension == null || extension.length() <= 0) {
            return false;
        }
        if (!extension.equalsIgnoreCase("ar") && !extension.equalsIgnoreCase("cpio") && !extension.equalsIgnoreCase("jar") && !extension.equalsIgnoreCase("tar") && !extension.equalsIgnoreCase("zip") && !extension.equalsIgnoreCase("tar.gz") && !extension.equalsIgnoreCase("tgz") && !extension.equalsIgnoreCase("gz") && !extension.equalsIgnoreCase("tar.bz2") && !extension.equalsIgnoreCase("tbz2") && !extension.equalsIgnoreCase("bz2") && !extension.equalsIgnoreCase("rar")) {
            return false;
        }
        return true;
    }

    public static boolean canCompress(File file, String extensionWithDot) {
        if (file == null || !file.exists() || extensionWithDot == null || extensionWithDot.length() <= 0) {
            return false;
        }
        if (extensionWithDot.equalsIgnoreCase(".ar") && file.isDirectory()) {
            return false;
        }
        return true;
    }

    public static boolean hasIllChar(String filename) {
        if (filename == null || filename.length() <= 0) {
            return true;
        }
        for (int i = 0; i < FILENAME_ILLCHAR.length; i++) {
            if (filename.indexOf(FILENAME_ILLCHAR[i]) >= 0) {
                return true;
            }
        }
        return false;
    }

    public static String removeIllChar(String filename) {
        if (filename == null || filename.length() <= 0) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        String illChars = new String(FILENAME_ILLCHAR);
        for (int i = 0; i < filename.length(); i++) {
            char c = filename.charAt(i);
            if (illChars.indexOf(c) < 0) {
                sb.append(c);
            }
        }
        int i2 = sb.length();
        if (i2 <= 0) {
            return null;
        }
        return sb.toString();
    }

    public static boolean isStringAllSpaces(String s) {
        if (s == null || s.length() <= 0) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) != ' ') {
                return false;
            }
        }
        return true;
    }

    public static String[] splitString(String s) {
        if (s == null || s.length() <= 0 || s.indexOf(47) <= 0) {
            return null;
        }
        try {
            String[] ret = s.split(VivoRemoteClipConstans.UNIX_SEPARATOR);
            return ret;
        } catch (Throwable th) {
            return null;
        }
    }

    public static String separatorsToUnix(String path) {
        if (path == null || path.indexOf(92) <= 0) {
            return path;
        }
        return path.replace('\\', '/');
    }

    public static boolean getStorageSize(long[] item) {
        if (item == null || item.length < 2) {
            return false;
        }
        String status = Environment.getExternalStorageState();
        if (status.equals("mounted_ro")) {
            status = "mounted";
        }
        if (status.equals("mounted")) {
            try {
                File path = Environment.getExternalStorageDirectory();
                StatFs stat = new StatFs(path.getPath());
                long blockSize = stat.getBlockSize();
                long totalBlocks = stat.getBlockCount();
                long availableBlocks = stat.getAvailableBlocks();
                item[0] = totalBlocks * blockSize;
                item[1] = availableBlocks * blockSize;
                return true;
            } catch (Throwable th) {
                return false;
            }
        }
        return false;
    }

    public static boolean getAvailableStorageSize(long[] item) {
        if (item == null || item.length < 1) {
            return false;
        }
        String status = Environment.getExternalStorageState();
        if (status.equals("mounted_ro")) {
            status = "mounted";
        }
        if (status.equals("mounted")) {
            try {
                File path = Environment.getExternalStorageDirectory();
                StatFs stat = new StatFs(path.getPath());
                long blockSize = stat.getBlockSize();
                long availableBlocks = stat.getAvailableBlocks();
                item[0] = availableBlocks * blockSize;
                return true;
            } catch (Throwable th) {
                return false;
            }
        }
        return false;
    }

    public static boolean lowStorage(boolean restricted) {
        long[] item = new long[1];
        long threshold = restricted ? VERY_LOW_STORAGE_THRESHOLD : LOW_STORAGE_THRESHOLD;
        return getAvailableStorageSize(item) && item[0] < threshold;
    }

    public static void closeQuietly(Reader input) {
        if (input != null) {
            try {
                input.close();
            } catch (Throwable th) {
            }
        }
    }

    public static void closeQuietly(Channel channel) {
        if (channel != null) {
            try {
                channel.close();
            } catch (Throwable th) {
            }
        }
    }

    public static void closeQuietly(Writer output) {
        if (output != null) {
            try {
                output.close();
            } catch (Throwable th) {
            }
        }
    }

    public static void closeQuietly(InputStream input) {
        if (input != null) {
            try {
                input.close();
            } catch (Throwable th) {
            }
        }
    }

    public static void closeQuietly(OutputStream output) {
        if (output != null) {
            try {
                output.close();
            } catch (Throwable th) {
            }
        }
    }

    public static String readFile(File file) {
        String ret;
        if (file == null || !file.exists()) {
            return null;
        }
        StringBuffer sb = new StringBuffer();
        FileInputStream fis = null;
        InputStreamReader isr = null;
        BufferedReader br = null;
        try {
            fis = new FileInputStream(file);
            isr = new InputStreamReader(fis, "UTF8");
            br = new BufferedReader(isr);
            for (String ret2 = br.readLine(); ret2 != null && ret2.length() > 0; ret2 = br.readLine()) {
                sb.append(ret2);
                sb.append('\n');
            }
            if (sb.length() > 0 && sb.charAt(sb.length() - 1) == '\n') {
                sb.deleteCharAt(sb.length() - 1);
            }
            ret = sb.toString();
        } finally {
            try {
                return ret;
            } finally {
            }
        }
        return ret;
    }

    public static boolean isFileCanOpen(String extWithoutDot, Context context) {
        String preType;
        if (extWithoutDot == null || extWithoutDot.length() <= 0 || context == null) {
            return false;
        }
        String filename = "a." + extWithoutDot;
        if (canUncompress(filename)) {
            return true;
        }
        String type = null;
        if (!MediaFile.isImageFileType(0) && !MediaFile.isAudioFileType(0) && !MediaFile.isVideoFileType(0) && (type = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extWithoutDot)) != null && type.length() > 0 && (preType = type.substring(0, type.indexOf(VivoRemoteClipConstans.UNIX_SEPARATOR))) != null && preType.length() > 0 && (preType.equals("video") || preType.equals("audio") || preType.equals("image"))) {
            return false;
        }
        Intent intent = new Intent("android.intent.action.VIEW");
        File f = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + VivoRemoteClipConstans.UNIX_SEPARATOR + filename);
        Uri data = Uri.fromFile(f);
        intent.setDataAndType(data, type);
        ResolveInfo info = context.getPackageManager().resolveActivity(intent, 65536);
        return info != null;
    }

    public static boolean isUTF8(byte[] rawtext) {
        int goodbytes = 0;
        int asciibytes = 0;
        int rawtextlen = rawtext.length;
        if (rawtextlen > 512) {
            rawtextlen = 512;
        }
        int i = 0;
        while (i < rawtextlen) {
            if ((rawtext[i] & 127) == rawtext[i]) {
                asciibytes++;
            } else if (-64 <= rawtext[i] && rawtext[i] <= -33 && i + 1 < rawtextlen && -128 <= rawtext[i + 1] && rawtext[i + 1] <= -65) {
                goodbytes += 2;
                i++;
            } else if (-32 <= rawtext[i] && rawtext[i] <= -17 && i + 2 < rawtextlen && -128 <= rawtext[i + 1] && rawtext[i + 1] <= -65 && -128 <= rawtext[i + 2] && rawtext[i + 2] <= -65) {
                goodbytes += 3;
                i += 2;
            }
            i++;
        }
        if (asciibytes == rawtextlen) {
            return false;
        }
        int score = (goodbytes * 100) / (rawtextlen - asciibytes);
        if (score > 98) {
            return true;
        }
        return score > 95 && goodbytes > 30;
    }

    /* JADX WARN: Removed duplicated region for block: B:20:0x0062 A[Catch: all -> 0x006c, TRY_LEAVE, TryCatch #4 {all -> 0x006c, blocks: (B:17:0x004d, B:19:0x0053, B:20:0x0062), top: B:84:0x004d }] */
    /* JADX WARN: Removed duplicated region for block: B:39:0x00b1 A[Catch: all -> 0x00de, TRY_LEAVE, TryCatch #5 {all -> 0x00de, blocks: (B:36:0x009c, B:38:0x00a2, B:39:0x00b1), top: B:86:0x009c }] */
    /* JADX WARN: Removed duplicated region for block: B:64:0x0123 A[Catch: all -> 0x012c, TRY_LEAVE, TryCatch #3 {all -> 0x012c, blocks: (B:61:0x010e, B:63:0x0114, B:64:0x0123), top: B:82:0x010e }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static android.content.Intent getFileIntentToOpen(java.io.File r13, android.content.Context r14, java.lang.String r15) {
        /*
            Method dump skipped, instructions count: 314
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.common.utils.FileUtils.getFileIntentToOpen(java.io.File, android.content.Context, java.lang.String):android.content.Intent");
    }

    private static int compareCharByGetPinyin(String s1, String s2) {
        String target1;
        String target2;
        ArrayList<HanziToPinyin.Token> token1 = HanziToPinyin.getInstance().get(s1);
        ArrayList<HanziToPinyin.Token> token2 = HanziToPinyin.getInstance().get(s2);
        if (token1.size() <= 0 && token2.size() > 0) {
            return -1;
        }
        if (token1.size() > 0 && token2.size() <= 0) {
            return 1;
        }
        if (token1.size() <= 0 && token2.size() <= 0) {
            return -1;
        }
        if (token1.get(0).type == 2 && token2.get(0).type != 2) {
            return 1;
        }
        if (token1.get(0).type != 2 && token2.get(0).type == 2) {
            return -1;
        }
        if (token1.get(0).type == 2 || token2.get(0).type == 2) {
            target1 = token1.get(0).target.substring(0, 1);
            target2 = token2.get(0).target.substring(0, 1);
        } else {
            target1 = token1.get(0).target;
            target2 = token2.get(0).target;
        }
        return target1.compareTo(target2);
    }

    public static int compareStringByGetPinyin(String s1, String s2, boolean ignoreCase) {
        boolean s1Empty = false;
        if (s1 == null || s1.length() <= 0) {
            s1Empty = true;
        }
        boolean s2Empty = false;
        if (s2 == null || s2.length() <= 0) {
            s2Empty = true;
        }
        if (s1Empty && s2Empty) {
            return 0;
        }
        if (!s1Empty && s2Empty) {
            return -1;
        }
        if (s1Empty && !s2Empty) {
            return 1;
        }
        int leng1 = s1.length();
        int leng2 = s2.length();
        int leng = leng1 < leng2 ? leng1 : leng2;
        char c1 = 0;
        char c2 = 0;
        int i = 0;
        while (i < leng) {
            if (ignoreCase) {
                c1 = Character.toLowerCase(s1.charAt(i));
                c2 = Character.toLowerCase(s2.charAt(i));
            } else {
                c1 = s1.charAt(i);
                c2 = s2.charAt(i);
            }
            if (c1 != c2) {
                break;
            }
            i++;
        }
        if (i >= leng) {
            return leng1 - leng2;
        }
        return compareCharByGetPinyin(Character.toString(c1), Character.toString(c2));
    }
}
