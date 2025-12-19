package vivo.content.res;

import android.content.res.Resources;
import android.os.FtBuild;
import android.text.TextUtils;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.content.VivoTheme;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;
import vivo.content.res.VivoThemeResources;

/* loaded from: classes.dex */
public class VivoThemeZipFile {
    public static final String DIALER_PRE_FLAG = "dialer_";
    public static final String PKG_ANDROID = "android";
    public static final String PKG_FRAMEWORK = "framework-res";
    public static final String PKG_VIVO = "vivo";
    private static final String TAG = "VivoThemeZipFile";
    public static final String THEME_FILTER_FILE = "filters.xml";
    public static final String THEME_VALUES_FILE = "theme_values.xml";
    private boolean mExtFile;
    private String mPath;
    private VivoZipFile mZipFile;
    private static final HashMap<String, WeakReference<VivoThemeZipFile>> sThemeZipFiles = new HashMap<>();
    private static final Object SLOCK = new Object();
    private long mLastModifyTime = -1;
    private String sScreenProportion = FtBuild.getScreenProportion();

    public void clearCache() {
        closeZipFile();
        sThemeZipFiles.clear();
        this.mLastModifyTime = -1L;
    }

    private VivoZipFile getThemeZipFile() {
        if (this.mZipFile == null) {
            checkUpdate();
        }
        return this.mZipFile;
    }

    public static VivoThemeZipFile getThemeZipFile(String pkg, boolean isExtFile) {
        String zipPath = VivoTheme.getThemePath(1) + getPathName(pkg);
        WeakReference<VivoThemeZipFile> ref = sThemeZipFiles.get(zipPath);
        VivoThemeZipFile zipFile = ref == null ? null : ref.get();
        if (zipFile == null) {
            zipFile = new VivoThemeZipFile(zipPath, isExtFile);
            if (zipFile.isFileExist()) {
                sThemeZipFiles.put(zipPath, new WeakReference<>(zipFile));
            }
        }
        return zipFile;
    }

    private VivoThemeZipFile(String path, boolean isExtFile) {
        this.mExtFile = false;
        this.mPath = path;
        this.mExtFile = isExtFile;
    }

    public InputStream getZipInputStream(String file) {
        ZipEntry entry;
        if (isValid() && file != null && (entry = getThemeZipFile().getEntry(file)) != null) {
            try {
                return getThemeZipFile().getInputStream(entry);
            } catch (IOException e) {
                e.printStackTrace();
            } catch (IllegalStateException e2) {
                e2.printStackTrace();
            }
        }
        return null;
    }

    public boolean getThemeFile(Resources res, VivoThemeResources.VivoThemeFileInfo fileInfo) {
        return getThemeFile(res, fileInfo, null);
    }

    /* JADX WARN: Code restructure failed: missing block: B:47:0x0174, code lost:
    
        if (getZipInputStream(r23, r11.replace(".png", ".9.png"), r24, false) != false) goto L50;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public boolean getThemeFile(android.content.res.Resources r22, vivo.content.res.VivoThemeResources.VivoThemeFileInfo r23, java.lang.String r24) {
        /*
            Method dump skipped, instructions count: 588
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: vivo.content.res.VivoThemeZipFile.getThemeFile(android.content.res.Resources, vivo.content.res.VivoThemeResources$VivoThemeFileInfo, java.lang.String):boolean");
    }

    public long checkUpdate() {
        File file = new File(this.mPath);
        long modifyTime = file.lastModified();
        if (modifyTime != this.mLastModifyTime) {
            this.mLastModifyTime = modifyTime;
            synchronized (SLOCK) {
                closeZipFile();
                try {
                    this.mZipFile = new VivoZipFile(file);
                } catch (ZipException e) {
                    e.printStackTrace();
                } catch (IOException e2) {
                    e2.printStackTrace();
                }
            }
        }
        return this.mLastModifyTime;
    }

    public boolean isFileExist() {
        return this.mPath != null && new File(this.mPath).exists();
    }

    public boolean isValid() {
        return getThemeZipFile() != null;
    }

    protected void finalize() throws Throwable {
        closeZipFile();
        super.finalize();
    }

    private void closeZipFile() {
        if (this.mZipFile != null) {
            try {
                this.mZipFile.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            this.mZipFile = null;
        }
    }

    private boolean getZipInputStream(VivoThemeResources.VivoThemeFileInfo fileInfo, String path, String filter) {
        return getZipInputStream(fileInfo, path, filter, true);
    }

    private boolean getZipInputStream(VivoThemeResources.VivoThemeFileInfo fileInfo, String path, String filter, boolean def) {
        try {
            ZipEntry zipEntry = getThemeZipFile().getEntry(path);
            if (zipEntry == null && def) {
                path = getNameFromPath(path);
                if (!TextUtils.isEmpty(filter)) {
                    path = filter + VivoRemoteClipConstans.UNIX_SEPARATOR + path;
                }
                zipEntry = getThemeZipFile().getEntry(path);
            }
            if (zipEntry != null) {
                fileInfo.resourcePath = this.mPath + VivoRemoteClipConstans.UNIX_SEPARATOR + path;
                if (fileInfo.requestStream) {
                    fileInfo.inputStream = getThemeZipFile().getInputStream(zipEntry);
                    if (fileInfo.inputStream == null) {
                        return false;
                    }
                }
                updateFileInfoDensity(fileInfo, path);
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private String getNameFromPath(String path) {
        int i = path.lastIndexOf(47);
        if (i >= 0) {
            path = path.substring(i + 1);
            if (path.endsWith("xml")) {
                path = path.replace(".xml", ".png");
            }
        }
        try {
            if (this.mExtFile && path != null && path.startsWith(DIALER_PRE_FLAG)) {
                return path.substring(DIALER_PRE_FLAG.length());
            }
            return path;
        } catch (Exception e) {
            return path;
        }
    }

    private static String getPathName(String pkg) {
        if (pkg != null && pkg.equals(PKG_ANDROID)) {
            return PKG_FRAMEWORK;
        }
        return pkg;
    }

    private class VivoZipFile extends ZipFile {
        HashMap<String, ZipEntry> mEntryCache;

        public VivoZipFile(File file) throws IOException {
            super(file);
            this.mEntryCache = new HashMap<>(size());
            Enumeration<? extends ZipEntry> entries = entries();
            while (entries.hasMoreElements()) {
                try {
                    ZipEntry entry = entries.nextElement();
                    if (!entry.isDirectory()) {
                        this.mEntryCache.put(entry.getName(), entry);
                    }
                } catch (Exception e) {
                }
            }
        }

        @Override // java.util.zip.ZipFile
        public ZipEntry getEntry(String entryName) {
            return this.mEntryCache.get(entryName);
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:20:0x003d  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private java.lang.String getFullScreenPath(android.content.res.Resources r4) {
        /*
            r3 = this;
            r0 = 0
            java.lang.String r1 = r3.sScreenProportion
            int r2 = r1.hashCode()
            switch(r2) {
                case 1516577: goto L33;
                case 1517538: goto L29;
                case 1459096029: goto L1f;
                case 1459097951: goto L15;
                case 1479415413: goto Lb;
                default: goto La;
            }
        La:
            goto L3d
        Lb:
            java.lang.String r2 = "20x5_9"
            boolean r1 = r1.equals(r2)
            if (r1 == 0) goto La
            r1 = 0
            goto L3e
        L15:
            java.lang.String r2 = "19x5_9"
            boolean r1 = r1.equals(r2)
            if (r1 == 0) goto La
            r1 = 1
            goto L3e
        L1f:
            java.lang.String r2 = "19x3_9"
            boolean r1 = r1.equals(r2)
            if (r1 == 0) goto La
            r1 = 2
            goto L3e
        L29:
            java.lang.String r2 = "19_9"
            boolean r1 = r1.equals(r2)
            if (r1 == 0) goto La
            r1 = 3
            goto L3e
        L33:
            java.lang.String r2 = "18_9"
            boolean r1 = r1.equals(r2)
            if (r1 == 0) goto La
            r1 = 4
            goto L3e
        L3d:
            r1 = -1
        L3e:
            switch(r1) {
                case 0: goto L4e;
                case 1: goto L4b;
                case 2: goto L48;
                case 3: goto L45;
                case 4: goto L42;
                default: goto L41;
            }
        L41:
            goto L51
        L42:
            java.lang.String r0 = "drawable-18-9"
            goto L51
        L45:
            java.lang.String r0 = "drawable-19x5-9"
            goto L51
        L48:
            java.lang.String r0 = "drawable-19x5-9"
            goto L51
        L4b:
            java.lang.String r0 = "drawable-19x5-9"
            goto L51
        L4e:
            java.lang.String r0 = "drawable-20x5-9"
        L51:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: vivo.content.res.VivoThemeZipFile.getFullScreenPath(android.content.res.Resources):java.lang.String");
    }

    private String getDensityResPath(Resources res) {
        int density = res.getDisplayMetrics().densityDpi;
        switch (density) {
            case 240:
                return "drawable-sw360dp-hdpi";
            case 320:
                return "drawable-sw360dp-xhdpi";
            case 640:
                return "drawable-sw360dp-xxxhdpi";
            default:
                return null;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:22:0x0048  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private void updateFileInfoDensity(vivo.content.res.VivoThemeResources.VivoThemeFileInfo r4, java.lang.String r5) {
        /*
            r3 = this;
            r0 = 47
            int r1 = r5.lastIndexOf(r0)
            r2 = 0
            if (r1 <= 0) goto L19
            java.lang.String r5 = r5.substring(r2, r1)
            int r1 = r5.lastIndexOf(r0)
            if (r1 <= 0) goto L19
            int r0 = r1 + 1
            java.lang.String r5 = r5.substring(r0)
        L19:
            int r0 = r5.hashCode()
            switch(r0) {
                case -1113805828: goto L3f;
                case -871862266: goto L35;
                case -444246724: goto L2b;
                case -153358010: goto L21;
                default: goto L20;
            }
        L20:
            goto L48
        L21:
            java.lang.String r0 = "drawable-sw360dp-xhdpi"
            boolean r0 = r5.equals(r0)
            if (r0 == 0) goto L20
            r2 = 1
            goto L49
        L2b:
            java.lang.String r0 = "drawable-sw360dp-xxhdpi"
            boolean r0 = r5.equals(r0)
            if (r0 == 0) goto L20
            r2 = 2
            goto L49
        L35:
            java.lang.String r0 = "drawable-sw360dp-xxxhdpi"
            boolean r0 = r5.equals(r0)
            if (r0 == 0) goto L20
            r2 = 3
            goto L49
        L3f:
            java.lang.String r0 = "drawable-sw360dp-hdpi"
            boolean r0 = r5.equals(r0)
            if (r0 == 0) goto L20
            goto L49
        L48:
            r2 = -1
        L49:
            switch(r2) {
                case 0: goto L5c;
                case 1: goto L57;
                case 2: goto L52;
                case 3: goto L4d;
                default: goto L4c;
            }
        L4c:
            goto L61
        L4d:
            r0 = 640(0x280, float:8.97E-43)
            r4.density = r0
            goto L61
        L52:
            r0 = 480(0x1e0, float:6.73E-43)
            r4.density = r0
            goto L61
        L57:
            r0 = 320(0x140, float:4.48E-43)
            r4.density = r0
            goto L61
        L5c:
            r0 = 240(0xf0, float:3.36E-43)
            r4.density = r0
        L61:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: vivo.content.res.VivoThemeZipFile.updateFileInfoDensity(vivo.content.res.VivoThemeResources$VivoThemeFileInfo, java.lang.String):void");
    }
}
