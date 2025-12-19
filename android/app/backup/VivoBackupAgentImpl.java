package android.app.backup;

import android.content.Context;
import android.os.Binder;
import android.os.Environment;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.ParcelFileDescriptor;
import android.os.Process;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.ArraySet;
import com.vivo.framework.wifiview.VivoWifiViewUtil;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import vivo.app.backup.AbsVivoBackupManager;
import vivo.app.backup.IVivoBackupManager;
import vivo.app.backup.utils.BackupZipUtils;
import vivo.app.backup.utils.ExeCommandUtils;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VivoBackupAgentImpl implements IVivoBackupAgent {
    private static final boolean DEBUG = false;
    private static final String TAG = "VIVO_BACKUP_VivoBackupAgentImpl";
    private List<String> androidDataRestoreIgnoreDirs;
    private List<String> androidDataRestoreIgnoreRegexDirs;
    private String androidDataRootDir;
    private List<String> dataDataRestoreIgnoreDirs;
    private List<String> dataDataRestoreIgnoreRegexDirs;
    private volatile Handler handler;
    private volatile HandlerThread handlerThread;
    private boolean mRunFromVivo = false;
    private String lastIgnoredRegexPath = "卍";
    private volatile Boolean mIsDataDataFileFilterEnable = null;
    private volatile Boolean mIsAndroidDataFileFilterEnable = null;

    public boolean isRunningFromVivoBackupByToken(int token) {
        int fd;
        AbsVivoBackupManager vivoBackupManager = VivoBackupFrameworkCommonUtil.getVivoBackupManager();
        if (vivoBackupManager != null && (fd = vivoBackupManager.getFdByToken(token)) != -1) {
            VSlog.d(TAG, "isRunningFromVivoBackupByToken fd = " + fd + ", token = " + token);
            return vivoBackupManager.isRunningFromVivoBackup(fd);
        }
        return false;
    }

    public boolean isRunningFromVivoBackupByPkg(String pkg) {
        int fd;
        AbsVivoBackupManager vivoBackupManager = VivoBackupFrameworkCommonUtil.getVivoBackupManager();
        if (vivoBackupManager != null && (fd = vivoBackupManager.getFdByPkg(pkg)) != -1) {
            VSlog.d(TAG, "isRunningFromVivoBackupByPkg fd = " + fd + ", pkg = " + pkg);
            return vivoBackupManager.isRunningFromVivoBackup(fd);
        }
        return false;
    }

    public void execCmdList(int token, Context ceContext) {
        int fd;
        AbsVivoBackupManager vivoBackupManager = VivoBackupFrameworkCommonUtil.getVivoBackupManager();
        if (vivoBackupManager != null && (fd = vivoBackupManager.getFdByToken(token)) != -1 && vivoBackupManager.isRunningFromVivoBackup(fd)) {
            String[] cmdList = vivoBackupManager.getRestoreCmdList(fd);
            VSlog.d(TAG, "start exec cmd, token = " + token + ", cmdList = " + cmdList);
            try {
                execCmd(cmdList, ceContext);
            } catch (IOException e) {
                VSlog.e(TAG, "execCmdList threw io exception: ", e);
            }
        }
    }

    public void doBackupByZip(int fd, ParcelFileDescriptor data, String[] dirs, boolean asDual, Context ceContext, IVivoBackupManager callbackBinder) throws IOException {
        IOException iOException;
        String rootDir;
        VSlog.d(TAG, "invoke doBackupByZip in agent");
        long ident = Binder.clearCallingIdentity();
        if (data == null) {
            VSlog.e(TAG, "get null pipe in BackupAgent");
            return;
        }
        try {
            try {
                rootDir = ceContext.getDataDir().getCanonicalPath();
                VSlog.d(TAG, "backup by zip rootDir = " + rootDir);
            } catch (IOException e) {
                ex = e;
            } catch (RuntimeException e2) {
                ex = e2;
            } catch (Throwable th) {
                ex = th;
                iOException = ex;
                Binder.restoreCallingIdentity(ident);
                VSlog.d(TAG, "doBackupByZip completed");
                try {
                    callbackBinder.onAgentBackupZipComplete(fd, 0L);
                    throw iOException;
                } catch (RemoteException e3) {
                    VSlog.e(TAG, "invoke callbackBinder's method failed : onAgentBackupZip");
                    throw iOException;
                }
            }
            try {
                BackupZipUtils.compress(rootDir, data, dirs, asDual);
                Binder.restoreCallingIdentity(ident);
                VSlog.d(TAG, "doBackupByZip completed");
                try {
                    callbackBinder.onAgentBackupZipComplete(fd, 0L);
                } catch (RemoteException e4) {
                    VSlog.e(TAG, "invoke callbackBinder's method failed : onAgentBackupZip");
                }
            } catch (IOException e5) {
                ex = e5;
                VSlog.e(TAG, "backup by zip threw", ex);
                throw new RuntimeException(ex);
            } catch (RuntimeException e6) {
                ex = e6;
                VSlog.e(TAG, "backup by zip threw", ex);
                throw ex;
            }
        } catch (Throwable th2) {
            ex = th2;
            iOException = ex;
            Binder.restoreCallingIdentity(ident);
            VSlog.d(TAG, "doBackupByZip completed");
            callbackBinder.onAgentBackupZipComplete(fd, 0L);
            throw iOException;
        }
    }

    /* JADX WARN: Type inference failed for: r6v0, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r6v1 */
    /* JADX WARN: Type inference failed for: r6v4 */
    /* JADX WARN: Type inference failed for: r6v8 */
    public void doRestoreByZip(int i, ParcelFileDescriptor parcelFileDescriptor, String[] strArr, Context context, IVivoBackupManager iVivoBackupManager) throws Throwable {
        String str;
        String str2;
        String str3;
        Throwable th;
        long j;
        String canonicalPath;
        ?? r6 = "invoke callbackBinder's method failed : onAgentBackupZip";
        VSlog.d(TAG, "invoke doRestoreByZip in agent");
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        if (parcelFileDescriptor == null) {
            VSlog.e(TAG, "get null pipe in BackupAgent");
            return;
        }
        try {
            try {
                try {
                    try {
                        canonicalPath = context.getDataDir().getCanonicalPath();
                        VSlog.d(TAG, "backup by zip rootDir = " + canonicalPath);
                        str2 = "restore by zip threw";
                        r6 = 0;
                    } catch (IOException e) {
                        e = e;
                        str2 = "restore by zip threw";
                    }
                } catch (RuntimeException e2) {
                    e = e2;
                    str2 = "restore by zip threw";
                } catch (Throwable th2) {
                    th = th2;
                    str = "invoke callbackBinder's method failed : onAgentBackupZip";
                    r6 = 0;
                }
            } catch (IOException e3) {
                e = e3;
                str3 = "restore by zip threw";
            }
        } catch (Throwable th3) {
            th = th3;
        }
        try {
            try {
                BackupZipUtils.deCompress(parcelFileDescriptor, canonicalPath, null, null, -1, null);
                try {
                    try {
                        if (strArr.length <= 0) {
                            if (canonicalPath.endsWith(VivoWifiViewUtil.WEIXIN.PKG_WEIXIN)) {
                                execCmd(new String[]{"rm -rf #DataDir#/MicroMsg/SdcardInfo.cfg", "sed -i '/name=\\\"cpu_id\\\"/d' #DataDir#/shared_prefs/com.tencent.mm_preferences.xml"}, context);
                            }
                            Binder.restoreCallingIdentity(jClearCallingIdentity);
                            VSlog.d(TAG, "doRestoreByZip completed");
                            iVivoBackupManager.onAgentRestoreZipComplete(i, 0L);
                            return;
                        }
                        execCmd(strArr, context);
                        iVivoBackupManager.onAgentRestoreZipComplete(i, 0L);
                        return;
                    } catch (RemoteException e4) {
                        VSlog.e(TAG, "invoke callbackBinder's method failed : onAgentBackupZip");
                        return;
                    }
                    Binder.restoreCallingIdentity(jClearCallingIdentity);
                    VSlog.d(TAG, "doRestoreByZip completed");
                } catch (Throwable th4) {
                    th = th4;
                    str = "invoke callbackBinder's method failed : onAgentBackupZip";
                    j = r6;
                    Binder.restoreCallingIdentity(jClearCallingIdentity);
                    VSlog.d(TAG, "doRestoreByZip completed");
                    try {
                        iVivoBackupManager.onAgentRestoreZipComplete(i, j);
                        throw th;
                    } catch (RemoteException e5) {
                        VSlog.e(TAG, str);
                        throw th;
                    }
                }
            } catch (IOException e6) {
                e = e6;
                str3 = str2;
                VSlog.e(TAG, str3, e);
                throw new RuntimeException(e);
            } catch (RuntimeException e7) {
                e = e7;
                VSlog.e(TAG, str2, e);
                throw e;
            }
        } catch (Throwable th5) {
            th = th5;
            str = "invoke callbackBinder's method failed : onAgentBackupZip";
            th = th;
            j = r6;
            Binder.restoreCallingIdentity(jClearCallingIdentity);
            VSlog.d(TAG, "doRestoreByZip completed");
            iVivoBackupManager.onAgentRestoreZipComplete(i, j);
            throw th;
        }
    }

    /* JADX WARN: Type inference failed for: r6v0, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r6v1 */
    /* JADX WARN: Type inference failed for: r6v4 */
    /* JADX WARN: Type inference failed for: r6v7 */
    public void doRestoreAndroidPathByZip(int i, ParcelFileDescriptor parcelFileDescriptor, String[] strArr, Context context, IVivoBackupManager iVivoBackupManager, List<String> list, List<String> list2, int i2) throws Throwable {
        String str;
        String str2;
        String str3;
        Throwable th;
        long j;
        ?? r6 = "invoke callbackBinder's method failed : doRestoreAndroidPathByZip";
        VSlog.d(TAG, "invoke doRestoreAndroidPathByZip in agent");
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        if (parcelFileDescriptor == null) {
            VSlog.e(TAG, "get null pipe in BackupAgent");
            return;
        }
        try {
            try {
                str2 = "restore by zip threw";
                r6 = 0;
            } catch (IOException e) {
                e = e;
                str3 = "restore by zip threw";
            } catch (RuntimeException e2) {
                e = e2;
                str2 = "restore by zip threw";
            } catch (Throwable th2) {
                th = th2;
                str = "invoke callbackBinder's method failed : doRestoreAndroidPathByZip";
                r6 = 0;
            }
        } catch (Throwable th3) {
            th = th3;
        }
        try {
            try {
                BackupZipUtils.deCompress(parcelFileDescriptor, null, list, list2, i2, getAndroidDataDir(context));
                if (strArr.length > 0) {
                    try {
                        execCmd(strArr, context);
                    } catch (Throwable th4) {
                        th = th4;
                        str = "invoke callbackBinder's method failed : doRestoreAndroidPathByZip";
                        j = r6;
                        Binder.restoreCallingIdentity(jClearCallingIdentity);
                        VSlog.d(TAG, "doRestoreAndroidPathByZip completed");
                        try {
                            iVivoBackupManager.onAgentRestoreZipComplete(i, j);
                            throw th;
                        } catch (RemoteException e3) {
                            VSlog.e(TAG, str);
                            throw th;
                        }
                    }
                }
                Binder.restoreCallingIdentity(jClearCallingIdentity);
                VSlog.d(TAG, "doRestoreAndroidPathByZip completed");
                try {
                    iVivoBackupManager.onAgentRestoreZipComplete(i, 0L);
                } catch (RemoteException e4) {
                    VSlog.e(TAG, "invoke callbackBinder's method failed : doRestoreAndroidPathByZip");
                }
            } catch (IOException e5) {
                e = e5;
                str3 = str2;
                VSlog.e(TAG, str3 + e);
                throw new RuntimeException(e);
            } catch (RuntimeException e6) {
                e = e6;
                VSlog.e(TAG, str2 + e);
                throw e;
            }
        } catch (Throwable th5) {
            th = th5;
            str = "invoke callbackBinder's method failed : doRestoreAndroidPathByZip";
            th = th;
            j = r6;
            Binder.restoreCallingIdentity(jClearCallingIdentity);
            VSlog.d(TAG, "doRestoreAndroidPathByZip completed");
            iVivoBackupManager.onAgentRestoreZipComplete(i, j);
            throw th;
        }
    }

    private String getAndroidDataDir(Context ceContext) {
        File[] androidDataDirs;
        String androidExternalFileDir;
        try {
            if (Process.myUid() != 1000 && (androidDataDirs = ceContext.getExternalFilesDirs(null)) != null && androidDataDirs.length > 0 && (androidExternalFileDir = androidDataDirs[0].getCanonicalPath()) != null) {
                Path path = Paths.get(androidExternalFileDir, new String[0]);
                Path pathParent = path.getParent();
                if (pathParent != null) {
                    VSlog.i(TAG, "androidDataRootDir = " + pathParent);
                    return pathParent.toString();
                }
            }
            return null;
        } catch (IOException e) {
            VSlog.d(TAG, "getAndroidDataDir fail: " + e);
            return null;
        }
    }

    public void doBackupByZipExternal(int fd, ParcelFileDescriptor data, String[] dirs, boolean isExternal, Context ceContext, IVivoBackupManager callbackBinder, String pkgName) throws IOException {
        IOException iOException;
        VSlog.d(TAG, "invoke doBackupByZip in agent");
        long ident = Binder.clearCallingIdentity();
        if (data == null) {
            VSlog.e(TAG, "get null pipe in BackupAgent");
            return;
        }
        try {
            try {
                String rootDir = isExternal ? getAndroidDataDir(pkgName) : ceContext.getDataDir().getCanonicalPath();
                VSlog.d(TAG, "backup by zip rootDir = " + rootDir);
                if (!TextUtils.isEmpty(rootDir)) {
                    try {
                        BackupZipUtils.compress(rootDir, data, dirs, false);
                    } catch (IOException e) {
                        ex = e;
                        VSlog.e(TAG, "backup by zip threw", ex);
                        throw new RuntimeException(ex);
                    } catch (RuntimeException e2) {
                        ex = e2;
                        VSlog.e(TAG, "backup by zip threw", ex);
                        throw ex;
                    }
                }
                Binder.restoreCallingIdentity(ident);
                VSlog.d(TAG, "doBackupByZip completed");
                try {
                    callbackBinder.onAgentBackupZipComplete(fd, 0L);
                } catch (RemoteException e3) {
                    VSlog.e(TAG, "invoke callbackBinder's method failed : onAgentBackupZip");
                }
            } catch (IOException e4) {
                ex = e4;
            } catch (RuntimeException e5) {
                ex = e5;
            } catch (Throwable th) {
                ex = th;
                iOException = ex;
                Binder.restoreCallingIdentity(ident);
                VSlog.d(TAG, "doBackupByZip completed");
                try {
                    callbackBinder.onAgentBackupZipComplete(fd, 0L);
                    throw iOException;
                } catch (RemoteException e6) {
                    VSlog.e(TAG, "invoke callbackBinder's method failed : onAgentBackupZip");
                    throw iOException;
                }
            }
        } catch (Throwable th2) {
            ex = th2;
            iOException = ex;
            Binder.restoreCallingIdentity(ident);
            VSlog.d(TAG, "doBackupByZip completed");
            callbackBinder.onAgentBackupZipComplete(fd, 0L);
            throw iOException;
        }
    }

    public void execCmd(String[] cmdList, Context ceContext) throws IOException {
        if (cmdList != null) {
            String rootDir = ceContext.getDataDir().getCanonicalPath();
            int size = cmdList.length;
            VSlog.d(TAG, "execCmd, size = " + size);
            int cnt = 0;
            for (String s : cmdList) {
                cnt++;
                String cmd = s.replace("#DataDir#", rootDir);
                String result = new ExeCommandUtils().run(cmd, 5000).getResult();
                VSlog.d(TAG, "cmdCnt:" + cnt + " result:\n" + result);
            }
        }
    }

    public boolean isBackupFullExternal(String pkg) {
        AbsVivoBackupManager vivoBackupManager;
        if (isRunningFromVivoBackupByPkg(pkg) && (vivoBackupManager = VivoBackupFrameworkCommonUtil.getVivoBackupManager()) != null && (vivoBackupManager.getDirFullBackupEnable() || vivoBackupManager.getDirFullBackupEnableByPackage(pkg))) {
            File[] edadDirs = Environment.buildExternalStorageAppDataDirs(pkg);
            if (edadDirs == null || edadDirs.length <= 0) {
                VSlog.w(TAG, "edadDirs is empty");
            } else {
                VSlog.d(TAG, "isBackupFullExternal (" + pkg + ") edadDirs: " + edadDirs + " edadDir[0]: " + edadDirs[0]);
                return true;
            }
        }
        return false;
    }

    public String getTreeToken() {
        return VivoBackupFrameworkCommonUtil.VIVO_BACKUP_MANAGED_EXTERNAL_TREE_TOKEN;
    }

    public boolean isDataDataFileFilterEnable() {
        if (this.mIsDataDataFileFilterEnable != null) {
            return this.mIsDataDataFileFilterEnable.booleanValue();
        }
        AbsVivoBackupManager vivoBackupManager = VivoBackupFrameworkCommonUtil.getVivoBackupManager();
        this.mIsDataDataFileFilterEnable = Boolean.valueOf(vivoBackupManager != null && vivoBackupManager.isDataDataFileFilterEnable());
        return this.mIsDataDataFileFilterEnable.booleanValue();
    }

    public boolean isAndroidDataFileFilterEnable() {
        if (this.mIsAndroidDataFileFilterEnable != null) {
            return this.mIsAndroidDataFileFilterEnable.booleanValue();
        }
        AbsVivoBackupManager vivoBackupManager = VivoBackupFrameworkCommonUtil.getVivoBackupManager();
        this.mIsAndroidDataFileFilterEnable = Boolean.valueOf(vivoBackupManager != null && vivoBackupManager.isAndroidDataFileFilterEnable());
        return this.mIsAndroidDataFileFilterEnable.booleanValue();
    }

    public void addDataDataExcludeDir(ArraySet<String> traversalExcludeSet, String pkg, String rootDir) {
        AbsVivoBackupManager vivoBackupManager;
        List<String> dataDataExcludeDirs;
        if (isRunningFromVivoBackupByPkg(pkg) && (vivoBackupManager = VivoBackupFrameworkCommonUtil.getVivoBackupManager()) != null && (dataDataExcludeDirs = vivoBackupManager.getDataDataExcludeDirByPackage(pkg)) != null && !dataDataExcludeDirs.isEmpty()) {
            for (String dataDataDir : dataDataExcludeDirs) {
                String fullDataDataDir = rootDir + File.separator + dataDataDir;
                if (isFileExist(fullDataDataDir)) {
                    traversalExcludeSet.add(fullDataDataDir);
                }
            }
        }
    }

    public void removeDataDataExcludeDir(ArraySet<String> traversalExcludeSet, String pkg, String rootDir) {
        AbsVivoBackupManager vivoBackupManager;
        List<String> dataDataExcludeDirs;
        if (isRunningFromVivoBackupByPkg(pkg) && (vivoBackupManager = VivoBackupFrameworkCommonUtil.getVivoBackupManager()) != null && (dataDataExcludeDirs = vivoBackupManager.getDataDataExcludeDirByPackage(pkg)) != null && !dataDataExcludeDirs.isEmpty()) {
            for (String dataDataDir : dataDataExcludeDirs) {
                String fullDataDataDir = rootDir + File.separator + dataDataDir;
                traversalExcludeSet.remove(fullDataDataDir);
            }
        }
    }

    public void addAndroidDataExcludeDir(ArraySet<String> traversalExcludeSet, String pkg) {
        AbsVivoBackupManager vivoBackupManager;
        List<String> androidDataExcludeDirs;
        if (isRunningFromVivoBackupByPkg(pkg) && (vivoBackupManager = VivoBackupFrameworkCommonUtil.getVivoBackupManager()) != null && (androidDataExcludeDirs = vivoBackupManager.getAndroidDataExcludeDirByPackage(pkg)) != null && !androidDataExcludeDirs.isEmpty()) {
            for (String androidDataDir : androidDataExcludeDirs) {
                String fullAndroidDataDir = getAndroidDataDir(pkg) + File.separator + androidDataDir;
                if (isFileExist(fullAndroidDataDir)) {
                    traversalExcludeSet.add(fullAndroidDataDir);
                }
            }
        }
    }

    public void removeAndroidDataExcludeDir(ArraySet<String> traversalExcludeSet, String pkg) {
        AbsVivoBackupManager vivoBackupManager;
        List<String> androidDataExcludeDirs;
        if (isRunningFromVivoBackupByPkg(pkg) && (vivoBackupManager = VivoBackupFrameworkCommonUtil.getVivoBackupManager()) != null && (androidDataExcludeDirs = vivoBackupManager.getAndroidDataExcludeDirByPackage(pkg)) != null && !androidDataExcludeDirs.isEmpty()) {
            for (String androidDataDir : androidDataExcludeDirs) {
                String fullAndroidDataDir = getAndroidDataDir(pkg) + File.separator + androidDataDir;
                traversalExcludeSet.remove(fullAndroidDataDir);
            }
        }
    }

    public boolean isDirRestoreIgnored(int token, String domain, String basePath, String path, String dataRootDir, String deviceDataRootDir, String pkg) {
        if (token != -1 && !TextUtils.isEmpty(path) && this.mRunFromVivo) {
            AbsVivoBackupManager vivoBackupManager = VivoBackupFrameworkCommonUtil.getVivoBackupManager();
            if (vivoBackupManager != null) {
                if (getTreeToken().equals(domain) || "ef".equals(domain)) {
                    if (!isAndroidDataFileFilterEnable()) {
                        return false;
                    }
                    if (this.androidDataRestoreIgnoreDirs == null) {
                        this.androidDataRestoreIgnoreDirs = new ArrayList();
                        this.androidDataRestoreIgnoreRegexDirs = new ArrayList();
                        List<String> temp = vivoBackupManager.getAndroidDataRestoreIgnoreDirByPackage(pkg);
                        if (temp != null && temp.size() > 0) {
                            for (String relativeDir : temp) {
                                if (relativeDir.contains("卍")) {
                                    this.androidDataRestoreIgnoreRegexDirs.add(File.separator + relativeDir.replace("卍", ""));
                                } else {
                                    this.androidDataRestoreIgnoreDirs.add(File.separator + relativeDir);
                                }
                            }
                        }
                    }
                    if (this.androidDataRootDir == null) {
                        this.androidDataRootDir = getAndroidDataDir(pkg);
                    }
                    if ((this.androidDataRestoreIgnoreDirs.isEmpty() && this.androidDataRestoreIgnoreRegexDirs.isEmpty()) || TextUtils.isEmpty(this.androidDataRootDir)) {
                        return false;
                    }
                    String absolutePath = basePath + File.separator + path;
                    if (absolutePath.startsWith(this.androidDataRootDir)) {
                        return shouldSkip(this.androidDataRestoreIgnoreDirs, this.androidDataRestoreIgnoreRegexDirs, absolutePath.substring(this.androidDataRootDir.length()));
                    }
                    return false;
                }
                if (!isDataDataFileFilterEnable()) {
                    return false;
                }
                if (this.dataDataRestoreIgnoreDirs == null) {
                    this.dataDataRestoreIgnoreDirs = new ArrayList();
                    this.dataDataRestoreIgnoreRegexDirs = new ArrayList();
                    List<String> temp2 = vivoBackupManager.getDataDataRestoreIgnoreDirByPackage(pkg);
                    if (temp2 != null && temp2.size() > 0) {
                        for (String relativeDir2 : temp2) {
                            if (relativeDir2.contains("卍")) {
                                this.dataDataRestoreIgnoreRegexDirs.add(File.separator + relativeDir2.replace("卍", ""));
                            } else {
                                this.dataDataRestoreIgnoreDirs.add(File.separator + relativeDir2);
                            }
                        }
                    }
                }
                if (this.dataDataRestoreIgnoreDirs.isEmpty() && this.dataDataRestoreIgnoreRegexDirs.isEmpty()) {
                    return false;
                }
                String absolutePath2 = basePath + File.separator + path;
                if (absolutePath2.startsWith(dataRootDir)) {
                    return shouldSkip(this.dataDataRestoreIgnoreDirs, this.dataDataRestoreIgnoreRegexDirs, absolutePath2.substring(dataRootDir.length()));
                }
                if (absolutePath2.startsWith(deviceDataRootDir)) {
                    return shouldSkip(this.dataDataRestoreIgnoreDirs, this.dataDataRestoreIgnoreRegexDirs, absolutePath2.substring(deviceDataRootDir.length()));
                }
                return false;
            }
            return false;
        }
        return false;
    }

    private boolean shouldSkip(List<String> restoreIgnoreDirs, List<String> restoreIgnoreRegexDirs, String absolutePath) {
        if (absolutePath.startsWith(this.lastIgnoredRegexPath)) {
            return true;
        }
        if (!restoreIgnoreDirs.isEmpty()) {
            for (String excludePath : restoreIgnoreDirs) {
                if (absolutePath.startsWith(excludePath)) {
                    return true;
                }
            }
        }
        if (!restoreIgnoreRegexDirs.isEmpty()) {
            for (String excludePath2 : restoreIgnoreRegexDirs) {
                if (absolutePath.matches(excludePath2)) {
                    this.lastIgnoredRegexPath = absolutePath;
                    return true;
                }
            }
            return false;
        }
        return false;
    }

    private String getAndroidDataDir(String pkg) {
        File[] androidDataDirs;
        try {
            if (Process.myUid() == 1000 || (androidDataDirs = Environment.buildExternalStorageAppDataDirs(pkg)) == null || androidDataDirs.length <= 0) {
                return null;
            }
            return androidDataDirs[0].getCanonicalPath();
        } catch (IOException e) {
            VSlog.d(TAG, "getAndroidDataDir fail: ", e);
            return null;
        }
    }

    private boolean isFileExist(String filePath) {
        if (filePath.contains("卍")) {
            return true;
        }
        try {
            File f = new File(filePath);
            return f.exists();
        } catch (Exception e) {
            return false;
        }
    }

    public void setUp(int token) {
        if (isRunningFromVivoBackupByToken(token)) {
            this.mRunFromVivo = true;
        } else {
            this.mRunFromVivo = false;
        }
    }

    public boolean isRunningFromVivo() {
        return this.mRunFromVivo;
    }

    public boolean isRestoreSkipWaitSp() {
        AbsVivoBackupManager vivoBackupManager;
        if (this.mRunFromVivo && (vivoBackupManager = VivoBackupFrameworkCommonUtil.getVivoBackupManager()) != null) {
            return vivoBackupManager.isRestoreSkipWaitSp();
        }
        return false;
    }

    public void doRestoreFile(BackupAgent backupAgent, ParcelFileDescriptor data, long size, int type, String domain, String path, long mode, long mtime, int token, int userId, int callingPid, int myPid, IBackupManager callbackBinder) {
        if (this.handler != null) {
            this.handler.post(new RestoreTask(backupAgent, data, size, type, domain, path, mode, mtime, token, userId, callingPid, myPid, callbackBinder));
            return;
        }
        synchronized (this) {
            if (this.handler == null) {
                this.handlerThread = new HandlerThread("restore_file");
                this.handlerThread.start();
                this.handler = new Handler(this.handlerThread.getLooper());
            }
        }
        this.handler.post(new RestoreTask(backupAgent, data, size, type, domain, path, mode, mtime, token, userId, callingPid, myPid, callbackBinder));
    }

    private class RestoreTask implements Runnable {
        private final BackupAgent backupAgent;
        private IBackupManager callbackBinder;
        private final int callingPid;
        private final ParcelFileDescriptor data;
        private final String domain;
        private final long mode;
        private final long mtime;
        private final int myPid;
        private final String path;
        private final long size;
        private final int token;
        private final int type;
        private final int userId;

        RestoreTask(BackupAgent backupAgent, ParcelFileDescriptor data, long size, int type, String domain, String path, long mode, long mtime, int token, int userId, int callingPid, int myPid, IBackupManager callbackBinder) {
            this.backupAgent = backupAgent;
            this.data = data;
            this.size = size;
            this.type = type;
            this.domain = domain;
            this.path = path;
            this.mode = mode;
            this.mtime = mtime;
            this.token = token;
            this.userId = userId;
            this.callingPid = callingPid;
            this.myPid = myPid;
            this.callbackBinder = callbackBinder;
        }

        /* JADX WARN: Removed duplicated region for block: B:35:0x00ac  */
        /* JADX WARN: Removed duplicated region for block: B:48:? A[SYNTHETIC] */
        @Override // java.lang.Runnable
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public void run() throws java.io.IOException {
            /*
                r23 = this;
                r1 = r23
                java.lang.String r2 = "opRestoreFileCompleteForUser exception: "
                java.lang.String r3 = "VIVO_BACKUP_VivoBackupAgentImpl"
                long r4 = android.os.Binder.clearCallingIdentity()
                android.app.backup.BackupAgent r8 = r1.backupAgent     // Catch: java.lang.Throwable -> L57 java.io.IOException -> L5f
                android.os.ParcelFileDescriptor r9 = r1.data     // Catch: java.lang.Throwable -> L57 java.io.IOException -> L5f
                long r10 = r1.size     // Catch: java.lang.Throwable -> L57 java.io.IOException -> L5f
                int r12 = r1.type     // Catch: java.lang.Throwable -> L57 java.io.IOException -> L5f
                java.lang.String r13 = r1.domain     // Catch: java.lang.Throwable -> L57 java.io.IOException -> L5f
                java.lang.String r14 = r1.path     // Catch: java.lang.Throwable -> L57 java.io.IOException -> L5f
                long r6 = r1.mode     // Catch: java.lang.Throwable -> L57 java.io.IOException -> L5f
                r20 = r2
                r21 = r3
                long r2 = r1.mtime     // Catch: java.lang.Throwable -> L4b java.io.IOException -> L51
                int r0 = r1.token     // Catch: java.lang.Throwable -> L4b java.io.IOException -> L51
                r15 = r6
                r17 = r2
                r19 = r0
                r8.onRestoreFile(r9, r10, r12, r13, r14, r15, r17, r19)     // Catch: java.lang.Throwable -> L4b java.io.IOException -> L51
                android.os.Binder.restoreCallingIdentity(r4)
                android.app.backup.IBackupManager r0 = r1.callbackBinder     // Catch: android.os.RemoteException -> L37
                int r2 = r1.userId     // Catch: android.os.RemoteException -> L37
                int r3 = r1.token     // Catch: android.os.RemoteException -> L37
                r6 = 0
                r0.opRestoreFileCompleteForUser(r2, r3, r6)     // Catch: android.os.RemoteException -> L37
                goto L3f
            L37:
                r0 = move-exception
                r3 = r20
                r2 = r21
                vivo.util.VSlog.d(r2, r3, r0)
            L3f:
                int r0 = r1.callingPid
                int r2 = r1.myPid
                if (r0 == r2) goto L4a
                android.os.ParcelFileDescriptor r0 = r1.data
                libcore.io.IoUtils.closeQuietly(r0)
            L4a:
                return
            L4b:
                r0 = move-exception
                r3 = r20
                r2 = r21
                goto L5d
            L51:
                r0 = move-exception
                r3 = r20
                r2 = r21
                goto L65
            L57:
                r0 = move-exception
                r22 = r3
                r3 = r2
                r2 = r22
            L5d:
                r6 = r0
                goto L93
            L5f:
                r0 = move-exception
                r22 = r3
                r3 = r2
                r2 = r22
            L65:
                java.lang.StringBuilder r6 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L91
                r6.<init>()     // Catch: java.lang.Throwable -> L91
                java.lang.String r7 = "onRestoreFile ("
                java.lang.StringBuilder r6 = r6.append(r7)     // Catch: java.lang.Throwable -> L91
                android.app.backup.BackupAgent r7 = r1.backupAgent     // Catch: java.lang.Throwable -> L91
                java.lang.Class r7 = r7.getClass()     // Catch: java.lang.Throwable -> L91
                java.lang.String r7 = r7.getName()     // Catch: java.lang.Throwable -> L91
                java.lang.StringBuilder r6 = r6.append(r7)     // Catch: java.lang.Throwable -> L91
                java.lang.String r7 = ") threw"
                java.lang.StringBuilder r6 = r6.append(r7)     // Catch: java.lang.Throwable -> L91
                java.lang.String r6 = r6.toString()     // Catch: java.lang.Throwable -> L91
                android.util.Log.d(r2, r6, r0)     // Catch: java.lang.Throwable -> L91
                java.lang.RuntimeException r6 = new java.lang.RuntimeException     // Catch: java.lang.Throwable -> L91
                r6.<init>(r0)     // Catch: java.lang.Throwable -> L91
                throw r6     // Catch: java.lang.Throwable -> L91
            L91:
                r0 = move-exception
                goto L5d
            L93:
                android.os.Binder.restoreCallingIdentity(r4)
                android.app.backup.IBackupManager r0 = r1.callbackBinder     // Catch: android.os.RemoteException -> La2
                int r7 = r1.userId     // Catch: android.os.RemoteException -> La2
                int r8 = r1.token     // Catch: android.os.RemoteException -> La2
                r9 = 0
                r0.opRestoreFileCompleteForUser(r7, r8, r9)     // Catch: android.os.RemoteException -> La2
                goto La6
            La2:
                r0 = move-exception
                vivo.util.VSlog.d(r2, r3, r0)
            La6:
                int r0 = r1.callingPid
                int r2 = r1.myPid
                if (r0 == r2) goto Lb1
                android.os.ParcelFileDescriptor r0 = r1.data
                libcore.io.IoUtils.closeQuietly(r0)
            Lb1:
                throw r6
            */
            throw new UnsupportedOperationException("Method not decompiled: android.app.backup.VivoBackupAgentImpl.RestoreTask.run():void");
        }
    }
}
