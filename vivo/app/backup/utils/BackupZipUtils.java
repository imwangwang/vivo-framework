package vivo.app.backup.utils;

import android.os.ParcelFileDescriptor;
import android.os.RemoteException;
import android.util.Slog;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import vivo.app.VivoFrameworkFactory;
import vivo.app.backup.AbsVivoBackupManager;
import vivo.app.backup.BRTimeoutMonitor;
import vivo.app.backup.IPackageBackupRestoreObserver;

/* loaded from: classes.dex */
public class BackupZipUtils {
    private static final int BUFSIZE = 32768;
    private static final boolean DEBUG = false;
    private static final long POST_PROGRESS_INTERVAL = 1000;
    public static int ERROR_COMMON = 1;
    public static int ERROR_NOT_SUPPORT = 2;
    public static int ERROR_TIMEOUT = 3;
    public static int ERROR_WAIT_PROCESS = 4;
    private static final String TAG = "BackupZipUtils";
    private static final ThreadPoolExecutor threadPoolExecutor = ThreadPoolUtils.makeSingleThreadPool(TAG);

    public static void compress(String srcFilePath, ParcelFileDescriptor pipe, String[] dirs, boolean asDual) throws IOException {
        File src = new File(srcFilePath);
        if (!src.exists()) {
            return;
        }
        ZipOutputStream zos = null;
        try {
            try {
                Slog.d(TAG, "start compress! , srcFilePath:  " + srcFilePath);
                zos = new ZipOutputStream(new FileOutputStream(pipe.getFileDescriptor()));
                String baseDir = src.getName() + File.separator;
                if (asDual) {
                    baseDir = baseDir + ".1" + File.separator;
                }
                byte[] buf = new byte[32768];
                int i = 0;
                if (dirs != null && dirs.length > 0) {
                    int length = dirs.length;
                    while (i < length) {
                        String s = dirs[i];
                        String path = srcFilePath + File.separator + s;
                        File f = new File(path);
                        if (f.exists()) {
                            compressbyType(f, zos, baseDir, buf);
                        }
                        i++;
                    }
                } else {
                    File[] files = src.listFiles();
                    if (files != null) {
                        int length2 = files.length;
                        while (i < length2) {
                            File f2 = files[i];
                            if (!f2.getName().equals("cache") && !f2.getName().equals("code_cache") && f2.exists()) {
                                compressbyType(f2, zos, baseDir, buf);
                            }
                            i++;
                        }
                    }
                }
            } catch (Exception e) {
                Slog.e(TAG, "compress failed!", e);
            }
        } finally {
            closeSafety(null);
            closeSafety(pipe);
            Slog.d(TAG, "finish compress!");
        }
    }

    private static void compressbyType(File src, ZipOutputStream zos, String baseDir, byte[] buf) throws IOException {
        if (src.isFile()) {
            compressFile(src, zos, baseDir, buf);
        } else if (src.isDirectory()) {
            compressDir(src, zos, baseDir, buf);
        }
    }

    private static void compressFile(File file, ZipOutputStream zos, String baseDir, byte[] buf) throws IOException {
        BufferedInputStream bis = null;
        try {
            try {
                bis = new BufferedInputStream(new FileInputStream(file));
                ZipEntry entry = new ZipEntry(baseDir + file.getName());
                zos.putNextEntry(entry);
                while (true) {
                    int count = bis.read(buf);
                    if (count == -1) {
                        break;
                    } else {
                        zos.write(buf, 0, count);
                    }
                }
                zos.closeEntry();
            } catch (IOException e) {
                Slog.e(TAG, "compressFile failed in BackupZipUtils, at: " + file.getAbsolutePath());
            }
        } finally {
            closeSafety(bis);
        }
    }

    private static void compressDir(File dir, ZipOutputStream zos, String baseDir, byte[] buf) throws IOException {
        File[] files = dir.listFiles();
        if (files != null) {
            if (files.length == 0) {
                try {
                    zos.putNextEntry(new ZipEntry(baseDir + dir.getName() + File.separator));
                    zos.closeEntry();
                } catch (IOException e) {
                    Slog.e(TAG, "compressDir failed in BackupZipUtils, at: " + dir.getAbsolutePath());
                }
            }
            for (File file : files) {
                compressbyType(file, zos, baseDir + dir.getName() + File.separator, buf);
            }
        }
    }

    public static boolean mergeToZipOutputStream(final String pkgName, final ParcelFileDescriptor pipe, final ZipOutputStream output, final IPackageBackupRestoreObserver observer, final BRTimeoutMonitor mergeTimeoutMonitor, final int fd) throws InterruptedException {
        final CountDownLatch mLatch = new CountDownLatch(1);
        final AtomicBoolean result = new AtomicBoolean(true);
        threadPoolExecutor.execute(new Runnable() { // from class: vivo.app.backup.utils.BackupZipUtils.1
            @Override // java.lang.Runnable
            public void run() throws IOException {
                ZipInputStream zipInputStream = null;
                Slog.d(BackupZipUtils.TAG, "mergeStream start");
                try {
                    try {
                        byte[] buf = new byte[32768];
                        zipInputStream = new ZipInputStream(new FileInputStream(pipe.getFileDescriptor()));
                        mergeTimeoutMonitor.setOnTimeoutListener(new BRTimeoutMonitor.OnTimeoutListener() { // from class: vivo.app.backup.utils.BackupZipUtils.1.1
                            @Override // vivo.app.backup.BRTimeoutMonitor.OnTimeoutListener
                            public void onTimeout(int token, String lastFlag, String tag) throws IOException {
                                result.set(false);
                                mLatch.countDown();
                                Slog.d(tag, "======== onTimeout ======== ");
                                if (observer != null) {
                                    try {
                                        observer.onError(pkgName, 0, BackupZipUtils.ERROR_TIMEOUT);
                                    } catch (RemoteException e) {
                                        Slog.e(BackupZipUtils.TAG, "cant connect PackageBackupRestoreObserver onError, Timeout" + e);
                                    }
                                }
                                BackupZipUtils.closeSafety(pipe);
                            }
                        });
                        long tmp = 0;
                        long lastPostTime = 0;
                        while (true) {
                            ZipEntry entry = zipInputStream.getNextEntry();
                            if (entry == null) {
                                break;
                            }
                            mergeTimeoutMonitor.pulse("/* getEntry */");
                            if (BackupZipUtils.isDir(entry.getName())) {
                                output.putNextEntry(entry);
                                output.closeEntry();
                                mergeTimeoutMonitor.pulse("/* putEntry */");
                            } else {
                                output.putNextEntry(entry);
                                mergeTimeoutMonitor.pulse("/* putEntry */");
                                while (true) {
                                    int count = zipInputStream.read(buf);
                                    if (count == -1) {
                                        break;
                                    }
                                    mergeTimeoutMonitor.pulse("/* [read] */");
                                    output.write(buf, 0, count);
                                    tmp += count;
                                    mergeTimeoutMonitor.pulse("/* [write] */");
                                    if (System.currentTimeMillis() - lastPostTime > 1000) {
                                        BackupZipUtils.addBackupCompleteSize(tmp, fd);
                                        tmp = 0;
                                        lastPostTime = System.currentTimeMillis();
                                    }
                                }
                                output.closeEntry();
                            }
                            zipInputStream.closeEntry();
                        }
                        BackupZipUtils.addBackupCompleteSize(tmp, fd);
                    } catch (IOException e) {
                        Slog.e(BackupZipUtils.TAG, "mergeToZipOutputStream failed!", e);
                        result.set(false);
                    }
                } finally {
                    mLatch.countDown();
                    BackupZipUtils.closeSafety(zipInputStream);
                    BackupZipUtils.closeSafety(pipe);
                    Slog.d(BackupZipUtils.TAG, "mergeStream end");
                }
            }
        });
        try {
            mLatch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return result.get();
    }

    /* JADX WARN: Removed duplicated region for block: B:36:0x0121  */
    /* JADX WARN: Removed duplicated region for block: B:44:0x0180  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static void deCompress(android.os.ParcelFileDescriptor r30, java.lang.String r31, java.util.List<java.lang.String> r32, java.util.List<java.lang.String> r33, int r34, java.lang.String r35) throws java.io.IOException {
        /*
            Method dump skipped, instructions count: 744
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: vivo.app.backup.utils.BackupZipUtils.deCompress(android.os.ParcelFileDescriptor, java.lang.String, java.util.List, java.util.List, int, java.lang.String):void");
    }

    public static final long get32(byte[] var0, int var1) {
        return (get16(var0, var1) | (get16(var0, var1 + 2) << 16)) & 4294967295L;
    }

    public static final long get64(byte[] var0, int var1) {
        return get32(var0, var1) | (get32(var0, var1 + 4) << 32);
    }

    public static int toUnsignedInt(byte x) {
        return x & 255;
    }

    public static final int get16(byte[] var0, int var1) {
        return (var0[var1] & 255) | ((var0[var1 + 1] & 255) << 8);
    }

    public static boolean splitZipInputStream(final ParcelFileDescriptor srcPipe, final ParcelFileDescriptor destPipe1, final ParcelFileDescriptor destPipe2, final String pkgName, final IPackageBackupRestoreObserver observer, final BRTimeoutMonitor splitTimeoutMonitor) throws InterruptedException {
        final CountDownLatch mLatch = new CountDownLatch(1);
        final AtomicBoolean result = new AtomicBoolean(true);
        threadPoolExecutor.execute(new Runnable() { // from class: vivo.app.backup.utils.BackupZipUtils.3
            /* JADX WARN: Unreachable blocks removed: 2, instructions: 3 */
            @Override // java.lang.Runnable
            public void run() throws Throwable {
                String str;
                String str2;
                String prefixForDual;
                int beginIdx;
                String prefix;
                String str3 = "splitStream end";
                boolean enableDual = false;
                ZipInputStream zipInputStream = null;
                ZipOutputStream zipOutputStream1 = null;
                ZipOutputStream zipOutputStream2 = null;
                int fd = srcPipe.getFd();
                String str4 = BackupZipUtils.TAG;
                Slog.d(BackupZipUtils.TAG, "splitStream start");
                try {
                    try {
                        byte[] buf = new byte[32768];
                        zipInputStream = new ZipInputStream(new FileInputStream(srcPipe.getFileDescriptor()));
                        zipOutputStream1 = new ZipOutputStream(new FileOutputStream(destPipe1.getFileDescriptor()));
                        if (destPipe2 != null) {
                            enableDual = true;
                            try {
                                zipOutputStream2 = new ZipOutputStream(new FileOutputStream(destPipe2.getFileDescriptor()));
                            } catch (Throwable th) {
                                th = th;
                                mLatch.countDown();
                                BackupZipUtils.closeSafety(zipInputStream);
                                BackupZipUtils.closeSafety(srcPipe);
                                BackupZipUtils.closeSafety(zipOutputStream1);
                                BackupZipUtils.closeSafety(destPipe1);
                                BackupZipUtils.closeSafety(zipOutputStream2);
                                BackupZipUtils.closeSafety(destPipe2);
                                Slog.d(str4, str3);
                                throw th;
                            }
                        }
                        try {
                            splitTimeoutMonitor.setOnTimeoutListener(new BRTimeoutMonitor.OnTimeoutListener() { // from class: vivo.app.backup.utils.BackupZipUtils.3.1
                                @Override // vivo.app.backup.BRTimeoutMonitor.OnTimeoutListener
                                public void onTimeout(int token, String lastFlag, String tag) throws IOException {
                                    result.set(false);
                                    mLatch.countDown();
                                    Slog.d(tag, "======== onTimeout ======== ");
                                    if (observer != null) {
                                        try {
                                            observer.onError(pkgName, 0, BackupZipUtils.ERROR_TIMEOUT);
                                        } catch (RemoteException e) {
                                            Slog.e(BackupZipUtils.TAG, "cant connect PackageBackupRestoreObserver onError, Timeout" + e);
                                        }
                                    }
                                    BackupZipUtils.closeSafety(destPipe1);
                                    BackupZipUtils.closeSafety(destPipe2);
                                }
                            });
                            String prefixForDual2 = pkgName + File.separator + ".1" + File.separator;
                            String prefix2 = pkgName + File.separator;
                            long lastPostTime = 0;
                            String prefixForDual3 = prefixForDual2;
                            long mBytes = 0;
                            while (true) {
                                ZipEntry entry = zipInputStream.getNextEntry();
                                if (entry == null) {
                                    break;
                                }
                                long mBytes2 = mBytes;
                                splitTimeoutMonitor.pulse("/* getEntry */");
                                String entryName = entry.getName();
                                if (enableDual) {
                                    prefixForDual = prefixForDual3;
                                    beginIdx = entryName.indexOf(prefixForDual);
                                } else {
                                    prefixForDual = prefixForDual3;
                                    beginIdx = -1;
                                }
                                boolean enableDual2 = enableDual;
                                long lastPostTime2 = lastPostTime;
                                str = str3;
                                if (beginIdx < 0) {
                                    try {
                                        try {
                                            int beginIdx2 = entryName.indexOf(prefix2);
                                            if (beginIdx2 < 0) {
                                                try {
                                                    zipInputStream.closeEntry();
                                                    enableDual = enableDual2;
                                                    lastPostTime = lastPostTime2;
                                                    str3 = str;
                                                    prefixForDual3 = prefixForDual;
                                                    mBytes = mBytes2;
                                                } catch (Throwable th2) {
                                                    th = th2;
                                                    str3 = str;
                                                    mLatch.countDown();
                                                    BackupZipUtils.closeSafety(zipInputStream);
                                                    BackupZipUtils.closeSafety(srcPipe);
                                                    BackupZipUtils.closeSafety(zipOutputStream1);
                                                    BackupZipUtils.closeSafety(destPipe1);
                                                    BackupZipUtils.closeSafety(zipOutputStream2);
                                                    BackupZipUtils.closeSafety(destPipe2);
                                                    Slog.d(str4, str3);
                                                    throw th;
                                                }
                                            } else {
                                                int beginIdx3 = beginIdx2 + prefix2.length();
                                                prefix = prefix2;
                                                String entryName2 = entryName.substring(beginIdx3, entryName.length());
                                                if (entryName2.startsWith(".1/")) {
                                                    while (true) {
                                                        int count = zipInputStream.read(buf);
                                                        if (count == -1) {
                                                            break;
                                                        }
                                                        splitTimeoutMonitor.pulse("/* [read] */");
                                                        int beginIdx4 = beginIdx3;
                                                        long mBytes3 = mBytes2 + count;
                                                        if (System.currentTimeMillis() - lastPostTime2 > 1000) {
                                                            BackupZipUtils.postRestoreCompleteSize(mBytes3, fd);
                                                            lastPostTime2 = System.currentTimeMillis();
                                                            mBytes2 = mBytes3;
                                                            beginIdx3 = beginIdx4;
                                                        } else {
                                                            mBytes2 = mBytes3;
                                                            beginIdx3 = beginIdx4;
                                                        }
                                                    }
                                                    zipInputStream.closeEntry();
                                                    enableDual = enableDual2;
                                                    lastPostTime = lastPostTime2;
                                                    str3 = str;
                                                    prefix2 = prefix;
                                                    prefixForDual3 = prefixForDual;
                                                    mBytes = mBytes2;
                                                } else if (entryName2.equals("")) {
                                                    zipInputStream.closeEntry();
                                                    enableDual = enableDual2;
                                                    lastPostTime = lastPostTime2;
                                                    str3 = str;
                                                    prefix2 = prefix;
                                                    prefixForDual3 = prefixForDual;
                                                    mBytes = mBytes2;
                                                } else {
                                                    if (BackupZipUtils.isDir(entry.getName())) {
                                                        zipOutputStream1.putNextEntry(new ZipEntry(entryName2));
                                                        zipOutputStream1.closeEntry();
                                                        splitTimeoutMonitor.pulse("/* putEntry */");
                                                        str2 = str4;
                                                        lastPostTime = lastPostTime2;
                                                    } else {
                                                        zipOutputStream1.putNextEntry(new ZipEntry(entryName2));
                                                        splitTimeoutMonitor.pulse("/* putEntry */");
                                                        while (true) {
                                                            int count2 = zipInputStream.read(buf);
                                                            if (count2 == -1) {
                                                                break;
                                                            }
                                                            splitTimeoutMonitor.pulse("/* [read] */");
                                                            zipOutputStream1.write(buf, 0, count2);
                                                            splitTimeoutMonitor.pulse("/* [write] */");
                                                            str2 = str4;
                                                            String entryName3 = entryName2;
                                                            long mBytes4 = mBytes2 + count2;
                                                            try {
                                                                if (System.currentTimeMillis() - lastPostTime2 > 1000) {
                                                                    BackupZipUtils.postRestoreCompleteSize(mBytes4, fd);
                                                                    lastPostTime2 = System.currentTimeMillis();
                                                                    mBytes2 = mBytes4;
                                                                    entryName2 = entryName3;
                                                                    str4 = str2;
                                                                } else {
                                                                    mBytes2 = mBytes4;
                                                                    entryName2 = entryName3;
                                                                    str4 = str2;
                                                                }
                                                            } catch (IOException e) {
                                                                e = e;
                                                                str4 = str2;
                                                                try {
                                                                    Slog.e(str4, "splitZipInputStream failed !", e);
                                                                    result.set(false);
                                                                    mLatch.countDown();
                                                                    BackupZipUtils.closeSafety(zipInputStream);
                                                                    BackupZipUtils.closeSafety(srcPipe);
                                                                    BackupZipUtils.closeSafety(zipOutputStream1);
                                                                    BackupZipUtils.closeSafety(destPipe1);
                                                                    BackupZipUtils.closeSafety(zipOutputStream2);
                                                                    BackupZipUtils.closeSafety(destPipe2);
                                                                    str3 = str;
                                                                    Slog.d(str4, str3);
                                                                } catch (Throwable th3) {
                                                                    th = th3;
                                                                    str3 = str;
                                                                    mLatch.countDown();
                                                                    BackupZipUtils.closeSafety(zipInputStream);
                                                                    BackupZipUtils.closeSafety(srcPipe);
                                                                    BackupZipUtils.closeSafety(zipOutputStream1);
                                                                    BackupZipUtils.closeSafety(destPipe1);
                                                                    BackupZipUtils.closeSafety(zipOutputStream2);
                                                                    BackupZipUtils.closeSafety(destPipe2);
                                                                    Slog.d(str4, str3);
                                                                    throw th;
                                                                }
                                                            } catch (Throwable th4) {
                                                                th = th4;
                                                                str3 = str;
                                                                str4 = str2;
                                                                mLatch.countDown();
                                                                BackupZipUtils.closeSafety(zipInputStream);
                                                                BackupZipUtils.closeSafety(srcPipe);
                                                                BackupZipUtils.closeSafety(zipOutputStream1);
                                                                BackupZipUtils.closeSafety(destPipe1);
                                                                BackupZipUtils.closeSafety(zipOutputStream2);
                                                                BackupZipUtils.closeSafety(destPipe2);
                                                                Slog.d(str4, str3);
                                                                throw th;
                                                            }
                                                        }
                                                        str2 = str4;
                                                        zipOutputStream1.closeEntry();
                                                        lastPostTime = lastPostTime2;
                                                    }
                                                    zipInputStream.closeEntry();
                                                    enableDual = enableDual2;
                                                    str3 = str;
                                                    prefix2 = prefix;
                                                    str4 = str2;
                                                    prefixForDual3 = prefixForDual;
                                                    mBytes = mBytes2;
                                                }
                                            }
                                        } catch (IOException e2) {
                                            e = e2;
                                            str2 = str4;
                                            str4 = str2;
                                            Slog.e(str4, "splitZipInputStream failed !", e);
                                            result.set(false);
                                            mLatch.countDown();
                                            BackupZipUtils.closeSafety(zipInputStream);
                                            BackupZipUtils.closeSafety(srcPipe);
                                            BackupZipUtils.closeSafety(zipOutputStream1);
                                            BackupZipUtils.closeSafety(destPipe1);
                                            BackupZipUtils.closeSafety(zipOutputStream2);
                                            BackupZipUtils.closeSafety(destPipe2);
                                            str3 = str;
                                            Slog.d(str4, str3);
                                        }
                                    } catch (Throwable th5) {
                                        th = th5;
                                        str3 = str;
                                    }
                                } else {
                                    str2 = str4;
                                    prefix = prefix2;
                                    int beginIdx5 = beginIdx + prefixForDual.length();
                                    String entryName4 = entryName.substring(beginIdx5, entryName.length());
                                    if (entryName4.equals("")) {
                                        splitTimeoutMonitor.pulse();
                                        zipInputStream.closeEntry();
                                        enableDual = enableDual2;
                                        lastPostTime = lastPostTime2;
                                        str3 = str;
                                        prefix2 = prefix;
                                        str4 = str2;
                                        prefixForDual3 = prefixForDual;
                                        mBytes = mBytes2;
                                    } else {
                                        if (BackupZipUtils.isDir(entry.getName())) {
                                            zipOutputStream2.putNextEntry(new ZipEntry(entryName4));
                                            zipOutputStream2.closeEntry();
                                            splitTimeoutMonitor.pulse("/* putEntry */");
                                            lastPostTime = lastPostTime2;
                                        } else {
                                            zipOutputStream2.putNextEntry(new ZipEntry(entryName4));
                                            splitTimeoutMonitor.pulse("/* putEntry */");
                                            while (true) {
                                                int count3 = zipInputStream.read(buf);
                                                if (count3 == -1) {
                                                    break;
                                                }
                                                splitTimeoutMonitor.pulse("/* [read] */");
                                                zipOutputStream2.write(buf, 0, count3);
                                                splitTimeoutMonitor.pulse("/* [write] */");
                                                int beginIdx6 = beginIdx5;
                                                long mBytes5 = mBytes2 + count3;
                                                if (System.currentTimeMillis() - lastPostTime2 > 1000) {
                                                    BackupZipUtils.postRestoreCompleteSize(mBytes5, fd);
                                                    lastPostTime2 = System.currentTimeMillis();
                                                    mBytes2 = mBytes5;
                                                    beginIdx5 = beginIdx6;
                                                } else {
                                                    mBytes2 = mBytes5;
                                                    beginIdx5 = beginIdx6;
                                                }
                                            }
                                            zipOutputStream2.closeEntry();
                                            lastPostTime = lastPostTime2;
                                        }
                                        zipInputStream.closeEntry();
                                        enableDual = enableDual2;
                                        str3 = str;
                                        prefix2 = prefix;
                                        str4 = str2;
                                        prefixForDual3 = prefixForDual;
                                        mBytes = mBytes2;
                                    }
                                }
                            }
                            BackupZipUtils.postRestoreCompleteSize(mBytes, fd);
                            mLatch.countDown();
                            BackupZipUtils.closeSafety(zipInputStream);
                            BackupZipUtils.closeSafety(srcPipe);
                            BackupZipUtils.closeSafety(zipOutputStream1);
                            BackupZipUtils.closeSafety(destPipe1);
                            BackupZipUtils.closeSafety(zipOutputStream2);
                            BackupZipUtils.closeSafety(destPipe2);
                        } catch (IOException e3) {
                            e = e3;
                            str = str3;
                            str2 = str4;
                        } catch (Throwable th6) {
                            th = th6;
                        }
                    } catch (Throwable th7) {
                        th = th7;
                    }
                } catch (IOException e4) {
                    e = e4;
                    str = str3;
                    str2 = str4;
                }
                Slog.d(str4, str3);
            }
        });
        try {
            mLatch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return result.get();
    }

    public static boolean restoreZipInputStream(final ParcelFileDescriptor srcPipe, final ParcelFileDescriptor destPipe, final String pkgName, final IPackageBackupRestoreObserver observer, final BRTimeoutMonitor restoreZipTimeoutMonitor, final int bufferSize) throws InterruptedException {
        final CountDownLatch mLatch = new CountDownLatch(1);
        final AtomicBoolean result = new AtomicBoolean(true);
        threadPoolExecutor.execute(new Runnable() { // from class: vivo.app.backup.utils.BackupZipUtils.4
            @Override // java.lang.Runnable
            public void run() throws IOException {
                BufferedInputStream inputStream = null;
                BufferedOutputStream outputStream = null;
                int fd = srcPipe.getFd();
                Slog.d(BackupZipUtils.TAG, "zipStream start");
                try {
                    try {
                        byte[] buf = bufferSize > 0 ? new byte[bufferSize] : new byte[32768];
                        inputStream = new BufferedInputStream(new FileInputStream(srcPipe.getFileDescriptor()));
                        outputStream = new BufferedOutputStream(new FileOutputStream(destPipe.getFileDescriptor()));
                        restoreZipTimeoutMonitor.setOnTimeoutListener(new BRTimeoutMonitor.OnTimeoutListener() { // from class: vivo.app.backup.utils.BackupZipUtils.4.1
                            @Override // vivo.app.backup.BRTimeoutMonitor.OnTimeoutListener
                            public void onTimeout(int token, String lastFlag, String tag) throws IOException {
                                result.set(false);
                                mLatch.countDown();
                                Slog.d(tag, "======== restoreZipTimeoutMonitor onTimeout ======== ");
                                if (observer != null) {
                                    try {
                                        observer.onError(pkgName, 0, BackupZipUtils.ERROR_TIMEOUT);
                                    } catch (RemoteException e) {
                                        Slog.e(BackupZipUtils.TAG, "cant connect PackageBackupRestoreObserver onError, Timeout " + e);
                                    }
                                }
                                BackupZipUtils.closeSafety(destPipe);
                            }
                        });
                        long mBytes = 0;
                        long readTime = 0;
                        long tempAllT = System.currentTimeMillis();
                        long writeTime = 0;
                        long lastPostTime = 0;
                        while (true) {
                            long startTime = System.currentTimeMillis();
                            int count = inputStream.read(buf);
                            readTime += System.currentTimeMillis() - startTime;
                            if (count == -1) {
                                break;
                            }
                            restoreZipTimeoutMonitor.pulse("/* [zip read] */");
                            long startTime2 = System.currentTimeMillis();
                            outputStream.write(buf, 0, count);
                            writeTime += System.currentTimeMillis() - startTime2;
                            restoreZipTimeoutMonitor.pulse("/* [zip write] */");
                            mBytes += count;
                            if (System.currentTimeMillis() - lastPostTime > 1000) {
                                BackupZipUtils.postRestoreCompleteSize(mBytes, fd);
                                lastPostTime = System.currentTimeMillis();
                            }
                        }
                        BackupZipUtils.postRestoreCompleteSize(mBytes, fd);
                        StringBuilder sbAppend = new StringBuilder().append("BMS consume all time = ");
                        long mBytes2 = System.currentTimeMillis() - tempAllT;
                        Slog.w(BackupZipUtils.TAG, sbAppend.append(mBytes2).append(", readTime = ").append(readTime).append(", writeTime = ").append(writeTime).toString());
                    } catch (IOException e) {
                        Slog.e(BackupZipUtils.TAG, "restoreZipInputStream failed !" + e);
                        result.set(false);
                    }
                } finally {
                    mLatch.countDown();
                    BackupZipUtils.closeSafety(inputStream);
                    BackupZipUtils.closeSafety(srcPipe);
                    BackupZipUtils.closeSafety(outputStream);
                    BackupZipUtils.closeSafety(destPipe);
                    Slog.d(BackupZipUtils.TAG, "restoreZipInputStream end");
                }
            }
        });
        try {
            mLatch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return result.get();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isDir(String path) {
        return path.endsWith(File.separator);
    }

    public static void closeSafety(Closeable c) throws IOException {
        if (c != null) {
            try {
                c.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void addBackupCompleteSize(long size, int fd) {
        if (VivoFrameworkFactory.getFrameworkFactoryImpl() != null) {
            AbsVivoBackupManager vivoBackupManager = VivoFrameworkFactory.getFrameworkFactoryImpl().getVivoBackupManager();
            if (vivoBackupManager != null) {
                if (vivoBackupManager.isRunningFromVivoBackup(fd)) {
                    vivoBackupManager.addBackupCompleteSize(size, fd);
                    return;
                }
                return;
            }
            Slog.e(TAG, "getVivoBackupManager = null");
            return;
        }
        Slog.e(TAG, "getFrameworkFactoryImpl = null");
    }

    public static void postRestoreCompleteSize(long size, int fd) {
        if (VivoFrameworkFactory.getFrameworkFactoryImpl() != null) {
            AbsVivoBackupManager vivoBackupManager = VivoFrameworkFactory.getFrameworkFactoryImpl().getVivoBackupManager();
            if (vivoBackupManager != null) {
                if (vivoBackupManager.isRunningFromVivoBackup(fd)) {
                    vivoBackupManager.postRestoreCompleteSize(size, fd);
                    return;
                }
                return;
            }
            Slog.e(TAG, "getVivoBackupManager = null");
            return;
        }
        Slog.e(TAG, "getFrameworkFactoryImpl = null");
    }
}
