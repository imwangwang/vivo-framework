package com.android.server;

import android.os.SystemProperties;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import com.vivo.common.utils.VLog;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.xmlpull.v1.XmlPullParserException;
import vivo.app.VivoFrameworkFactory;
import vivo.app.vgc.AbsVivoVgcManager;

/* loaded from: classes.dex */
public class VivoSystemConfigImpl implements IVivoSystemConfig {
    private static final String BOARD_VERSION_STRING = "bbk_board_version=";
    private static final String CMDLINE_PATH = "/proc/cmdline";
    private static final String HARDWARE_REMOVE_ESIM_CONFIG_PATH = "etc/vivo_hardware_support_esim_config.xml";
    private static final String PROP_BOARD_VERSION = "ro.vendor.vivo.board_version";
    private static final String PROP_COUNTRY_REGION = "ro.product.country.region";
    private static final String PROP_FACTORY_MODE = "ro.factory.authorized";
    private static final String PROP_FACTORY_MODE_SOFTWARE_SUPPORT_ESIM = "sys.software.esim_support";
    private static final String PROP_OVERRIDE_ESIM_SUPPORT = "ro.vivo.override.esim_support";
    private static final String PROP_PRODUCT_MODEL = "ro.vivo.product.model";
    private static final String TAG = "VivoSystemConfigImpl";
    private AbsVivoVgcManager vivoVgcManager;

    public VivoSystemConfigImpl() {
        this.vivoVgcManager = null;
        if (VivoFrameworkFactory.getFrameworkFactoryImpl() != null) {
            this.vivoVgcManager = VivoFrameworkFactory.getFrameworkFactoryImpl().getVivoVgcManager();
        }
    }

    public List<File> loadVgcPrivPermConfigFile() {
        if (this.vivoVgcManager != null && this.vivoVgcManager.isVgcActivated()) {
            VLog.v(TAG, "begin to load vgc privilege permission config file");
            List<String> vgcPrivXmlsDirPaths = this.vivoVgcManager.getFileList("privapp_perm_dir_path", (List) null);
            if (vgcPrivXmlsDirPaths == null || vgcPrivXmlsDirPaths.isEmpty()) {
                return loadVgcPrivPermConfigFileByPrivappPermPath();
            }
            List<File> vgcPrivXmls = new ArrayList<>();
            for (String path : vgcPrivXmlsDirPaths) {
                if (path != null) {
                    File vgcPrivXmlsDirPath = new File(path);
                    if (vgcPrivXmlsDirPath.listFiles() != null && vgcPrivXmlsDirPath.listFiles().length != 0) {
                        vgcPrivXmls.addAll(arrayToList(vgcPrivXmlsDirPath.listFiles()));
                    }
                }
            }
            return vgcPrivXmls;
        }
        return new ArrayList(0);
    }

    private List<File> loadVgcPrivPermConfigFileByPrivappPermPath() {
        List<String> vgcPrivXmlsPaths = this.vivoVgcManager.getFileList("privapp_perm_path", (List) null);
        if (vgcPrivXmlsPaths == null || vgcPrivXmlsPaths.isEmpty()) {
            return new ArrayList(0);
        }
        List<File> vgcPrivXmls = new ArrayList<>();
        for (String path : vgcPrivXmlsPaths) {
            if (path != null) {
                File configXml = new File(path);
                vgcPrivXmls.add(configXml);
            }
        }
        return vgcPrivXmls;
    }

    private static <T> List<T> arrayToList(T[] array) {
        List<T> list = new ArrayList<>();
        if (array == null) {
            return list;
        }
        Collections.addAll(list, array);
        return list;
    }

    public List<File> loadVgcAppOpsConfigFile() {
        if (this.vivoVgcManager != null && this.vivoVgcManager.isVgcActivated()) {
            VLog.v(TAG, "begin to load vgc appops permission config file");
            List<String> vgcAppOpsXmlsDirPaths = this.vivoVgcManager.getFileList("appops_perm_path", (List) null);
            if (vgcAppOpsXmlsDirPaths == null || vgcAppOpsXmlsDirPaths.isEmpty()) {
                return new ArrayList(0);
            }
            List<File> vgcAppOpsXmls = new ArrayList<>();
            for (String path : vgcAppOpsXmlsDirPaths) {
                if (path != null) {
                    File vgcAppOpsXmlsDirPath = new File(path);
                    if (vgcAppOpsXmlsDirPath.listFiles() != null && vgcAppOpsXmlsDirPath.listFiles().length != 0) {
                        vgcAppOpsXmls.addAll(arrayToList(vgcAppOpsXmlsDirPath.listFiles()));
                    }
                }
            }
            return vgcAppOpsXmls;
        }
        return new ArrayList(0);
    }

    public List<File> loadDataUsageWhiteListConfigFile() {
        if (this.vivoVgcManager != null && this.vivoVgcManager.isVgcActivated()) {
            VLog.v(TAG, "loadDataUsageWhiteListConfigFile");
            List<String> vgcDataUsageXmlsPaths = this.vivoVgcManager.getFileList("datausage_whitelist_path", (List) null);
            if (vgcDataUsageXmlsPaths == null || vgcDataUsageXmlsPaths.isEmpty()) {
                return new ArrayList(0);
            }
            List<File> vgcDataUsageXmls = new ArrayList<>();
            for (String path : vgcDataUsageXmlsPaths) {
                if (path != null) {
                    File configXml = new File(path);
                    vgcDataUsageXmls.add(configXml);
                }
            }
            return vgcDataUsageXmls;
        }
        return new ArrayList(0);
    }

    public boolean loadNeedRemoveESIMConfig() throws XmlPullParserException, IOException {
        boolean isHardwareSupport = isHardwareSupportESIM();
        if (!isHardwareSupport) {
            return true;
        }
        int activeModemCount = TelephonyManager.getDefault().getActiveModemCount();
        VLog.d(TAG, "loadNeedRemoveESIMConfig activeModemCount: " + activeModemCount);
        if (activeModemCount <= 1) {
            return true;
        }
        boolean isFactoryMode = "1".equals(SystemProperties.get(PROP_FACTORY_MODE, "0"));
        VLog.d(TAG, "loadNeedRemoveESIMConfig isFactoryMode: " + isFactoryMode);
        if (isFactoryMode) {
            if (!isSoftwareRemoveESIM()) {
                VLog.d(TAG, "record software support");
                SystemProperties.set(PROP_FACTORY_MODE_SOFTWARE_SUPPORT_ESIM, "1");
            }
            return false;
        }
        if (isSoftwareRemoveESIM()) {
            return true;
        }
        return false;
    }

    private boolean isSoftwareRemoveESIM() {
        String countryRegion = SystemProperties.get(PROP_COUNTRY_REGION, "N");
        boolean isCountryOrOperatorRemove = SystemProperties.getInt(PROP_OVERRIDE_ESIM_SUPPORT, 1) == 0;
        VLog.d(TAG, "isSoftwareRemoveESIM country: " + countryRegion + ", isCountryOrOperatorRemove: " + isCountryOrOperatorRemove);
        return isCountryOrOperatorRemove;
    }

    /*  JADX ERROR: JadxRuntimeException in pass: RegionMakerVisitor
        jadx.core.utils.exceptions.JadxRuntimeException: Can't find top splitter block for handler:B:37:0x00e2
        	at jadx.core.utils.BlockUtils.getTopSplitterForHandler(BlockUtils.java:1178)
        	at jadx.core.dex.visitors.regions.maker.ExcHandlersRegionMaker.collectHandlerRegions(ExcHandlersRegionMaker.java:53)
        	at jadx.core.dex.visitors.regions.maker.ExcHandlersRegionMaker.process(ExcHandlersRegionMaker.java:38)
        	at jadx.core.dex.visitors.regions.RegionMakerVisitor.visit(RegionMakerVisitor.java:27)
        */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private boolean isHardwareSupportESIM() throws org.xmlpull.v1.XmlPullParserException, java.io.IOException {
        /*
            Method dump skipped, instructions count: 410
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.android.server.VivoSystemConfigImpl.isHardwareSupportESIM():boolean");
    }

    private boolean isHardwareIdMatch(String hardwareId, String rfBitIndex, String boardVersion) throws NumberFormatException {
        List<String> indexArr;
        if (TextUtils.isEmpty(hardwareId) || TextUtils.isEmpty(rfBitIndex) || (indexArr = parseConfig(rfBitIndex)) == null || indexArr.size() != hardwareId.length()) {
            return false;
        }
        StringBuilder sb = new StringBuilder();
        for (String str : indexArr) {
            try {
                int index = Integer.parseInt(str);
                sb.append(boardVersion.charAt(index));
            } catch (Exception e) {
                VLog.e(TAG, "isHardwareIdMatch err: " + e.getMessage());
            }
        }
        boolean matched = hardwareId.equals(sb.toString());
        VLog.d(TAG, "isHardwareIdMatch: " + matched + " currentHardwareId: " + sb.toString());
        return matched;
    }

    private List<String> parseConfig(String param) {
        List<String> ret = null;
        if (!TextUtils.isEmpty(param)) {
            ret = new ArrayList<>();
            String[] value = param.trim().split(",");
            for (String pair : value) {
                ret.add(pair);
            }
        }
        return ret;
    }

    /* JADX WARN: Removed duplicated region for block: B:25:0x00a4  */
    /* JADX WARN: Removed duplicated region for block: B:41:? A[RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private java.lang.String getBoardVersion() throws java.io.IOException {
        /*
            r10 = this;
            java.lang.String r0 = "bbk_board_version="
            java.lang.String r1 = "getBoardVersion close err: "
            java.lang.String r2 = "VivoSystemConfigImpl"
            r3 = 0
            r4 = 0
            java.io.File r5 = new java.io.File     // Catch: java.lang.Throwable -> L73 java.lang.Exception -> L75
            java.lang.String r6 = "/proc/cmdline"
            r5.<init>(r6)     // Catch: java.lang.Throwable -> L73 java.lang.Exception -> L75
            java.io.BufferedReader r6 = new java.io.BufferedReader     // Catch: java.lang.Throwable -> L73 java.lang.Exception -> L75
            java.io.FileReader r7 = new java.io.FileReader     // Catch: java.lang.Throwable -> L73 java.lang.Exception -> L75
            r7.<init>(r5)     // Catch: java.lang.Throwable -> L73 java.lang.Exception -> L75
            r6.<init>(r7)     // Catch: java.lang.Throwable -> L73 java.lang.Exception -> L75
            r4 = r6
            java.lang.String r6 = r4.readLine()     // Catch: java.lang.Throwable -> L73 java.lang.Exception -> L75
            boolean r7 = android.text.TextUtils.isEmpty(r6)     // Catch: java.lang.Throwable -> L73 java.lang.Exception -> L75
            if (r7 != 0) goto L54
            boolean r7 = r6.contains(r0)     // Catch: java.lang.Throwable -> L73 java.lang.Exception -> L75
            if (r7 == 0) goto L54
            int r7 = r6.indexOf(r0)     // Catch: java.lang.Throwable -> L73 java.lang.Exception -> L75
            int r0 = r0.length()     // Catch: java.lang.Throwable -> L73 java.lang.Exception -> L75
            int r7 = r7 + r0
            java.lang.String r0 = " "
            int r0 = r6.indexOf(r0, r7)     // Catch: java.lang.Throwable -> L73 java.lang.Exception -> L75
            java.lang.String r8 = r6.substring(r7, r0)     // Catch: java.lang.Throwable -> L73 java.lang.Exception -> L75
            r3 = r8
            java.lang.StringBuilder r8 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L73 java.lang.Exception -> L75
            r8.<init>()     // Catch: java.lang.Throwable -> L73 java.lang.Exception -> L75
            java.lang.String r9 = "getBoardVersion boardVersion: "
            java.lang.StringBuilder r8 = r8.append(r9)     // Catch: java.lang.Throwable -> L73 java.lang.Exception -> L75
            java.lang.StringBuilder r8 = r8.append(r3)     // Catch: java.lang.Throwable -> L73 java.lang.Exception -> L75
            java.lang.String r8 = r8.toString()     // Catch: java.lang.Throwable -> L73 java.lang.Exception -> L75
            com.vivo.common.utils.VLog.d(r2, r8)     // Catch: java.lang.Throwable -> L73 java.lang.Exception -> L75
        L54:
            r4.close()     // Catch: java.lang.Exception -> L59
        L58:
            goto L9e
        L59:
            r0 = move-exception
            java.lang.StringBuilder r5 = new java.lang.StringBuilder
            r5.<init>()
        L5f:
            java.lang.StringBuilder r1 = r5.append(r1)
            java.lang.String r5 = r0.getMessage()
            java.lang.StringBuilder r1 = r1.append(r5)
            java.lang.String r1 = r1.toString()
            com.vivo.common.utils.VLog.e(r2, r1)
            goto L58
        L73:
            r0 = move-exception
            goto Lc5
        L75:
            r0 = move-exception
            java.lang.StringBuilder r5 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L73
            r5.<init>()     // Catch: java.lang.Throwable -> L73
            java.lang.String r6 = "getBoardVersion err: "
            java.lang.StringBuilder r5 = r5.append(r6)     // Catch: java.lang.Throwable -> L73
            java.lang.String r6 = r0.getMessage()     // Catch: java.lang.Throwable -> L73
            java.lang.StringBuilder r5 = r5.append(r6)     // Catch: java.lang.Throwable -> L73
            java.lang.String r5 = r5.toString()     // Catch: java.lang.Throwable -> L73
            com.vivo.common.utils.VLog.e(r2, r5)     // Catch: java.lang.Throwable -> L73
            if (r4 == 0) goto L9e
            r4.close()     // Catch: java.lang.Exception -> L97
            goto L58
        L97:
            r0 = move-exception
            java.lang.StringBuilder r5 = new java.lang.StringBuilder
            r5.<init>()
            goto L5f
        L9e:
            boolean r0 = android.text.TextUtils.isEmpty(r3)
            if (r0 == 0) goto Lc4
            java.lang.String r0 = "ro.vendor.vivo.board_version"
            java.lang.String r1 = "unkown"
            java.lang.String r3 = android.os.SystemProperties.get(r0, r1)
            java.lang.StringBuilder r0 = new java.lang.StringBuilder
            r0.<init>()
            java.lang.String r1 = "getBoardVersion from prop: "
            java.lang.StringBuilder r0 = r0.append(r1)
            java.lang.StringBuilder r0 = r0.append(r3)
            java.lang.String r0 = r0.toString()
            com.vivo.common.utils.VLog.d(r2, r0)
        Lc4:
            return r3
        Lc5:
            if (r4 == 0) goto Le4
            r4.close()     // Catch: java.lang.Exception -> Lcb
            goto Le4
        Lcb:
            r5 = move-exception
            java.lang.StringBuilder r6 = new java.lang.StringBuilder
            r6.<init>()
            java.lang.StringBuilder r1 = r6.append(r1)
            java.lang.String r6 = r5.getMessage()
            java.lang.StringBuilder r1 = r1.append(r6)
            java.lang.String r1 = r1.toString()
            com.vivo.common.utils.VLog.e(r2, r1)
        Le4:
            throw r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.android.server.VivoSystemConfigImpl.getBoardVersion():java.lang.String");
    }
}
