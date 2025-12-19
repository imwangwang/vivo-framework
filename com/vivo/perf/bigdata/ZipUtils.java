package com.vivo.perf.bigdata;

import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.common.utils.VLog;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Base64;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/* loaded from: classes.dex */
public class ZipUtils {
    private static final String TAG = "ZipUtils";

    public static void compress(File srcFile, File zipFile) throws Exception {
        ZipOutputStream outZip = new ZipOutputStream(new FileOutputStream(zipFile));
        zipFiles(srcFile.getParent() + File.separator, srcFile.getName(), outZip);
        outZip.finish();
        outZip.close();
    }

    private static void zipFiles(String folderString, String fileString, ZipOutputStream zipOutputSteam) throws Exception {
        if (zipOutputSteam == null) {
            return;
        }
        File file = new File(folderString + fileString);
        if (file.isFile()) {
            ZipEntry zipEntry = new ZipEntry(fileString);
            FileInputStream inputStream = new FileInputStream(file);
            zipOutputSteam.putNextEntry(zipEntry);
            byte[] buffer = new byte[4096];
            while (true) {
                int len = inputStream.read(buffer);
                if (len != -1) {
                    zipOutputSteam.write(buffer, 0, len);
                } else {
                    zipOutputSteam.closeEntry();
                    return;
                }
            }
        } else {
            String[] fileList = file.list();
            if (fileList != null) {
                if (fileList.length <= 0) {
                    ZipEntry zipEntry2 = new ZipEntry(fileString + File.separator);
                    zipOutputSteam.putNextEntry(zipEntry2);
                    zipOutputSteam.closeEntry();
                }
                for (String str : fileList) {
                    zipFiles(folderString + fileString + VivoRemoteClipConstans.UNIX_SEPARATOR, str, zipOutputSteam);
                }
            }
        }
    }

    public static String unzipString(String zipString) throws DataFormatException, IllegalArgumentException {
        byte[] decode = Base64.getDecoder().decode(zipString);
        Inflater inflater = new Inflater();
        inflater.setInput(decode);
        byte[] bytes = new byte[256];
        StringBuilder stringBuilder = new StringBuilder();
        try {
            try {
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream(256);
                while (!inflater.finished()) {
                    try {
                        int length = inflater.inflate(bytes);
                        outputStream.write(bytes, 0, length);
                    } catch (Throwable th) {
                        try {
                            outputStream.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                        throw th;
                    }
                }
                stringBuilder.append(outputStream.toString());
                outputStream.close();
            } catch (Exception e) {
                VLog.e(TAG, "unzip error :", e);
            }
            inflater.end();
            return stringBuilder.toString();
        } catch (Throwable th3) {
            inflater.end();
            throw th3;
        }
    }

    public static String zipString(String unzipString) {
        Deflater deflater = new Deflater(9);
        deflater.setInput(unzipString.getBytes());
        deflater.finish();
        byte[] bytes = new byte[256];
        StringBuilder stringBuilder = new StringBuilder();
        try {
            try {
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream(256);
                while (!deflater.finished()) {
                    try {
                        int length = deflater.deflate(bytes);
                        outputStream.write(bytes, 0, length);
                    } catch (Throwable th) {
                        try {
                            outputStream.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                        throw th;
                    }
                }
                stringBuilder.append(Base64.getEncoder().encodeToString(outputStream.toByteArray()));
                outputStream.close();
            } catch (Exception e) {
                VLog.e(TAG, "zip error :", e);
            }
            deflater.end();
            return stringBuilder.toString();
        } catch (Throwable th3) {
            deflater.end();
            throw th3;
        }
    }
}
