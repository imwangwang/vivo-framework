package com.vivo.framework.securitydetect;

import android.app.ActivityThread;
import android.os.IBinder;
import android.os.MemoryFile;
import android.os.ParcelFileDescriptor;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.Trace;
import com.vivo.common.utils.VLog;
import java.io.File;
import java.io.FileDescriptor;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;
import vivo.app.securitydetect.AbsDynamicLoadDetectManager;
import vivo.app.securitydetect.IDynamicLoadDetectManager;
import vivo.app.securitydetect.IDynamicLoadListener;

/* loaded from: classes.dex */
public class DynamicLoadDetectManager extends AbsDynamicLoadDetectManager {
    private static final String TAG = "DynamicLoadDetectManager";
    private static final String[] strHex = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "a", "b", "c", "d", "e", "f"};
    private static IDynamicLoadDetectManager sService = null;
    private static DynamicLoadDetectManager sInstance = null;

    private DynamicLoadDetectManager() {
    }

    public static DynamicLoadDetectManager getInstance() {
        if (sInstance == null) {
            sInstance = new DynamicLoadDetectManager();
        }
        return sInstance;
    }

    private static IDynamicLoadDetectManager getService() {
        if (sService != null) {
            return sService;
        }
        try {
            IBinder b = ServiceManager.getService("vivo_dynamicloaddetect_service");
            if (b == null) {
                return null;
            }
            sService = IDynamicLoadDetectManager.Stub.asInterface(b);
            return sService;
        } catch (Exception e) {
            VLog.e(TAG, "getService error", e);
            return null;
        }
    }

    public boolean startDetect() {
        IDynamicLoadDetectManager service = getService();
        if (service == null) {
            return false;
        }
        try {
            return service.startDetect();
        } catch (RemoteException e) {
            VLog.e(TAG, "Dead object in startDetect", e);
            return false;
        }
    }

    public void updateDetectAppList(List<String> appList) {
        IDynamicLoadDetectManager service = getService();
        if (service == null) {
            return;
        }
        try {
            service.updateDetectAppList(appList);
        } catch (RemoteException e) {
            VLog.e(TAG, "Dead object in updateDetectAppList", e);
        }
    }

    public void registerDynamicLoadCallback(IDynamicLoadListener listener) {
        IDynamicLoadDetectManager service = getService();
        if (service == null) {
            return;
        }
        try {
            service.registerDynamicLoadCallback(listener);
        } catch (RemoteException e) {
            VLog.e(TAG, "Dead object in registerPackageLoadDex", e);
        }
    }

    public boolean shutdown() {
        IDynamicLoadDetectManager service = getService();
        if (service == null) {
            return false;
        }
        try {
            return service.shutdown();
        } catch (RemoteException e) {
            VLog.e(TAG, "Dead object in shutdown", e);
            return false;
        }
    }

    public void reportDexLoaded(String dexPath) {
        String packagename;
        if (dexPath == null) {
            return;
        }
        if (dexPath.startsWith("/data/app") && dexPath.endsWith("base.apk")) {
            return;
        }
        try {
            try {
                Trace.beginSection("DynamicLoadDetectManager#reportDexLoaded");
                packagename = ActivityThread.currentPackageName();
            } catch (Exception e) {
                VLog.e(TAG, "reportDexLoaded error", e);
            }
            if (checkPackageNeedDetect(packagename, dexPath)) {
                IDynamicLoadDetectManager service = getService();
                if (service == null) {
                    return;
                }
                VLog.d(TAG, "reportDexLoaded, packagename=" + packagename + ", dexPath=" + dexPath);
                File dexFile = new File(dexPath);
                if (dexFile.canRead()) {
                    ParcelFileDescriptor fileDescriptor = ParcelFileDescriptor.open(dexFile, 268435456);
                    service.reportDexLoaded(packagename, fileDescriptor, dexPath);
                    fileDescriptor.close();
                }
            }
        } finally {
            Trace.endSection();
        }
    }

    public void reportDexLoaded(ByteBuffer[] bufs) {
        try {
            try {
                Trace.beginSection("DynamicLoadDetectManager#reportDexMemLoaded");
            } catch (Exception e) {
                VLog.e(TAG, "reportDexLoaded error", e);
            }
            if (bufs != null && bufs.length != 0) {
                String packagename = ActivityThread.currentPackageName();
                if (checkPackageNeedDetect(packagename, null)) {
                    IDynamicLoadDetectManager service = getService();
                    if (service == null) {
                        return;
                    }
                    VLog.d(TAG, "reportDexLoaded, packagename=" + packagename + ", bufs=" + bufs);
                    if (bufs != null && bufs.length > 0) {
                        ByteBuffer byteBuffer = bufs[0].duplicate();
                        int len = byteBuffer.limit() - byteBuffer.position();
                        if (len > 0) {
                            byte[] tmpBuffer = new byte[len];
                            byteBuffer.get(tmpBuffer);
                            MemoryFile memoryFile = new MemoryFile(null, len);
                            memoryFile.getOutputStream().write(tmpBuffer);
                            FileDescriptor fileDescriptor = memoryFile.getFileDescriptor();
                            if (fileDescriptor != null) {
                                ParcelFileDescriptor pfd = ParcelFileDescriptor.dup(fileDescriptor);
                                service.reportDexLoaded(packagename, pfd, (String) null);
                                pfd.close();
                            }
                        }
                    }
                }
            }
        } finally {
            Trace.endSection();
        }
    }

    public void reportElfLoaded(String elfPath) {
        try {
            try {
                Trace.beginSection("DynamicLoadDetectManager#reportElfLoaded");
            } catch (Exception e) {
                VLog.e(TAG, "reportElfLoaded error", e);
            }
            if (elfPath == null) {
                return;
            }
            String packagename = ActivityThread.currentPackageName();
            if (checkPackageNeedDetect(packagename, elfPath)) {
                IDynamicLoadDetectManager service = getService();
                if (service == null) {
                    return;
                }
                VLog.d(TAG, "reportElfLoaded, packagename=" + packagename + ", elfPath=" + elfPath);
                File elfFile = new File(elfPath);
                if (elfFile.canRead()) {
                    ParcelFileDescriptor fileDescriptor = ParcelFileDescriptor.open(elfFile, 268435456);
                    service.reportElfLoaded(packagename, fileDescriptor, elfPath);
                    fileDescriptor.close();
                }
            }
        } finally {
            Trace.endSection();
        }
    }

    public void reportCommondExec(Map<String, Object> paramMap) {
        String packagename;
        try {
            try {
                Trace.beginSection("DynamicLoadDetectManager#reportCommondExec");
                packagename = ActivityThread.currentPackageName();
            } catch (Exception e) {
                VLog.e(TAG, "reportCommondExec error", e);
            }
            if (checkPackageNeedDetect(packagename, null)) {
                IDynamicLoadDetectManager service = getService();
                if (service == null) {
                    return;
                }
                VLog.d(TAG, "reportCommondExec, packagename=" + packagename);
                service.reportCommondExec(packagename, paramMap);
            }
        } finally {
            Trace.endSection();
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:35:0x0096, code lost:
    
        if (r4.startsWith("/data/vivo-apps/") != false) goto L37;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private boolean checkPackageNeedDetect(java.lang.String r8, java.lang.String r9) {
        /*
            r7 = this;
            r0 = 0
            java.lang.String r1 = "DynamicLoadDetectManager#checkPackageNeedDetect"
            android.os.Trace.beginSection(r1)     // Catch: java.lang.Throwable -> La3 java.lang.Exception -> La5
            java.lang.String r1 = "sys.vivo.bootcompleted"
            java.lang.String r2 = "0"
            java.lang.String r1 = android.os.SystemProperties.get(r1, r2)     // Catch: java.lang.Throwable -> La3 java.lang.Exception -> La5
            r0 = r1
            java.lang.String r1 = "1"
            boolean r1 = r1.equals(r0)     // Catch: java.lang.Throwable -> La3 java.lang.Exception -> La5
            r2 = 0
            if (r1 != 0) goto L1e
        L1a:
            android.os.Trace.endSection()
            return r2
        L1e:
            if (r8 != 0) goto L25
        L21:
            android.os.Trace.endSection()
            return r2
        L25:
            java.lang.String r1 = "yes"
            java.lang.String r3 = "ro.vivo.product.overseas"
            java.lang.String r4 = "no"
            java.lang.String r3 = android.os.SystemProperties.get(r3, r4)     // Catch: java.lang.Throwable -> La3 java.lang.Exception -> La5
            boolean r1 = r1.equals(r3)     // Catch: java.lang.Throwable -> La3 java.lang.Exception -> La5
            boolean r3 = android.app.ActivityThread.currentIsSystemApp()     // Catch: java.lang.Throwable -> La3 java.lang.Exception -> La5
            if (r3 != 0) goto L9e
            if (r1 == 0) goto L3e
            goto L9e
        L3e:
            if (r9 == 0) goto L9d
            java.io.File r4 = new java.io.File     // Catch: java.lang.Throwable -> La3 java.lang.Exception -> La5
            r4.<init>(r9)     // Catch: java.lang.Throwable -> La3 java.lang.Exception -> La5
            java.lang.String r4 = r4.getAbsolutePath()     // Catch: java.lang.Throwable -> La3 java.lang.Exception -> La5
            java.lang.String r5 = android.app.ActivityThread.currentPackageCodePath()     // Catch: java.lang.Throwable -> La3 java.lang.Exception -> La5
            boolean r6 = r4.equals(r5)     // Catch: java.lang.Throwable -> La3 java.lang.Exception -> La5
            if (r6 == 0) goto L58
        L54:
            android.os.Trace.endSection()
            return r2
        L58:
            java.lang.String r6 = "/system/"
            boolean r6 = r4.startsWith(r6)     // Catch: java.lang.Throwable -> La3 java.lang.Exception -> La5
            if (r6 != 0) goto L98
            java.lang.String r6 = "/vendor/"
            boolean r6 = r4.startsWith(r6)     // Catch: java.lang.Throwable -> La3 java.lang.Exception -> La5
            if (r6 != 0) goto L98
            java.lang.String r6 = "/apex/"
            boolean r6 = r4.startsWith(r6)     // Catch: java.lang.Throwable -> La3 java.lang.Exception -> La5
            if (r6 != 0) goto L98
            java.lang.String r6 = "/product/"
            boolean r6 = r4.startsWith(r6)     // Catch: java.lang.Throwable -> La3 java.lang.Exception -> La5
            if (r6 != 0) goto L98
            java.lang.String r6 = "/system_ext/"
            boolean r6 = r4.startsWith(r6)     // Catch: java.lang.Throwable -> La3 java.lang.Exception -> La5
            if (r6 != 0) goto L98
            java.lang.String r6 = "/oem/"
            boolean r6 = r4.startsWith(r6)     // Catch: java.lang.Throwable -> La3 java.lang.Exception -> La5
            if (r6 != 0) goto L98
            java.lang.String r6 = "/odm/"
            boolean r6 = r4.startsWith(r6)     // Catch: java.lang.Throwable -> La3 java.lang.Exception -> La5
            if (r6 != 0) goto L98
            java.lang.String r6 = "/data/vivo-apps/"
            boolean r6 = r4.startsWith(r6)     // Catch: java.lang.Throwable -> La3 java.lang.Exception -> La5
            if (r6 == 0) goto L9d
        L98:
        L99:
            android.os.Trace.endSection()
            return r2
        L9d:
            goto Lae
        L9e:
            android.os.Trace.endSection()
            return r2
        La3:
            r1 = move-exception
            goto Lb4
        La5:
            r1 = move-exception
            java.lang.String r2 = "DynamicLoadDetectManager"
            java.lang.String r3 = "Failure to checkPackageNeedDetect"
            com.vivo.common.utils.VLog.d(r2, r3)     // Catch: java.lang.Throwable -> La3
        Lae:
            android.os.Trace.endSection()
            r1 = 1
            return r1
        Lb4:
            android.os.Trace.endSection()
            throw r1
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.framework.securitydetect.DynamicLoadDetectManager.checkPackageNeedDetect(java.lang.String, java.lang.String):boolean");
    }
}
