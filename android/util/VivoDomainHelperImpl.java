package android.util;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.text.TextUtils;
import com.vivo.common.utils.VLog;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.zip.CRC32;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class VivoDomainHelperImpl implements IVivoDomainHelper {
    private static final String ACTION_DOMAIN_CHANGE = "com.vivo.domainsync.action.DOMAINS_UPDATE";
    private static final String DEFAULT_DOMAIN_PATH = "oem/etc/domains/";
    private static final String DEFAULT_HOST = "";
    private static final String KEY_KEY = "key";
    private static final String KEY_METADATA = "metadatas";
    private static final String KEY_VALUE = "value";
    private static final String SP_KEY_CRC_PREF = "sp_key_crc_";
    private static final String SP_VIVO_DAMONS_DOMAIN_CACHE = "sp_vivo_damons_domain_cache";
    private static final String VERSION_NAME = "4.0.0";
    private static final String VIVO_DAMONS_DOMAIN_PATH = "data/bbkcore/domains/";
    private Context mContext;
    private DomainChangeReceiver mDomainChangeReceiver;
    private Map<String, List<DomainRepo>> mDomainRepos;
    private static final String TAG = VivoDomainHelperImpl.class.getSimpleName();
    private static boolean sInSystemServer = false;
    private static VivoDomainHelperImpl mDomainHelper = null;

    private interface DomainRepo {
        String getDomain(String str);

        boolean isValid();
    }

    public static VivoDomainHelperImpl getInstance() {
        if (mDomainHelper == null) {
            synchronized (VivoDomainHelperImpl.class) {
                if (mDomainHelper == null) {
                    mDomainHelper = new VivoDomainHelperImpl();
                }
            }
        }
        return mDomainHelper;
    }

    private VivoDomainHelperImpl() {
    }

    public void init(Context ctx) {
        init(ctx, false, false);
    }

    public void init(Context ctx, boolean daemon) {
        init(ctx, daemon, false);
    }

    public void init(Context ctx, boolean daemon, boolean inSystemServer) {
        sInSystemServer = inSystemServer;
        if (ctx == null) {
            VLog.e(TAG, "ctx is null when init");
            return;
        }
        this.mContext = ctx.getApplicationContext().createDeviceProtectedStorageContext();
        if (daemon) {
            if (this.mDomainChangeReceiver == null) {
                this.mDomainChangeReceiver = new DomainChangeReceiver();
            } else {
                try {
                    this.mContext.unregisterReceiver(this.mDomainChangeReceiver);
                } catch (Exception e) {
                    VLog.e(TAG, "unregisterReceiver fatal! " + e.toString());
                }
            }
            IntentFilter filter = new IntentFilter();
            filter.addAction(ACTION_DOMAIN_CHANGE);
            this.mContext.registerReceiver(this.mDomainChangeReceiver, filter, 2);
        }
    }

    public String getDomain(String key, String defaultHost) {
        return getDomain(key, defaultHost, null);
    }

    public synchronized String getDomain(String key, String defaultHost, String packageName) {
        if (this.mContext == null) {
            VLog.e(TAG, "ctx is null when getDomain");
            return defaultHost;
        }
        if (TextUtils.isEmpty(key)) {
            VLog.e(TAG, "key is empty");
            return defaultHost;
        }
        if (packageName == null) {
            packageName = this.mContext.getPackageName();
        }
        if (this.mDomainRepos == null) {
            this.mDomainRepos = new HashMap();
        }
        List<DomainRepo> mDomainRepoList = this.mDomainRepos.get(packageName);
        if (mDomainRepoList == null) {
            VLog.d(TAG, "Create Repo List By packageName:" + packageName + ",key:" + key);
            mDomainRepoList = new ArrayList();
            if (sInSystemServer) {
                mDomainRepoList.add(new LocalVivoDamonsRepoForSystemServer(packageName));
            } else {
                mDomainRepoList.add(new LocalVivoDamonsRepo(packageName));
            }
            mDomainRepoList.add(new LocalDefaultRepo(packageName));
            this.mDomainRepos.put(packageName, mDomainRepoList);
        }
        String host = takeFirstDomain(key, mDomainRepoList);
        if (TextUtils.isEmpty(host) || "".equals(host)) {
            host = defaultHost;
        }
        return host;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void clearData() {
        VLog.d(TAG, "domain repos clear");
        if (this.mDomainRepos != null) {
            this.mDomainRepos.clear();
        }
    }

    private String takeFirstDomain(String key, List<DomainRepo> mDomainRepoList) {
        String domain = null;
        for (DomainRepo repo : mDomainRepoList) {
            if (repo.isValid()) {
                String domain2 = repo.getDomain(key);
                domain = domain2;
                if (!TextUtils.isEmpty(domain2)) {
                    break;
                }
            }
        }
        if (TextUtils.isEmpty(domain)) {
            return "";
        }
        return domain;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Map<String, String> parseContent(byte[] buff) throws JSONException, UnsupportedEncodingException {
        JSONObject jo = new JSONObject(new String(buff, "UTF-8").trim());
        if (!jo.has(KEY_METADATA)) {
            return null;
        }
        JSONArray ja = jo.getJSONArray(KEY_METADATA);
        Map<String, String> keyValues = new HashMap<>();
        for (int i = 0; i < ja.length(); i++) {
            JSONObject jo2 = ja.getJSONObject(i);
            String key = jo2.getString("key");
            String value = jo2.getString("value");
            if (!TextUtils.isEmpty(key) && !TextUtils.isEmpty(value)) {
                keyValues.put(key, value);
            }
        }
        return keyValues;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public byte[] readFile(File file) throws IOException {
        FileInputStream fis = null;
        ByteArrayOutputStream bos = null;
        try {
            try {
                fis = new FileInputStream(file);
                byte[] buff = new byte[1024];
                bos = new ByteArrayOutputStream(1024);
                while (true) {
                    int count = fis.read(buff);
                    if (count == -1) {
                        break;
                    }
                    bos.write(buff, 0, count);
                }
                byte[] byteArray = bos.toByteArray();
                try {
                    fis.close();
                } catch (IOException e) {
                }
                try {
                    bos.close();
                } catch (IOException e2) {
                }
                return byteArray;
            } catch (Exception e3) {
                VLog.e(TAG, "read or parse error", e3);
                if (fis != null) {
                    try {
                        fis.close();
                    } catch (IOException e4) {
                    }
                }
                if (bos == null) {
                    return null;
                }
                try {
                    bos.close();
                    return null;
                } catch (IOException e5) {
                    return null;
                }
            }
        } finally {
        }
    }

    private abstract class BaseDomainRepo implements DomainRepo {
        String mPackageName;

        public BaseDomainRepo(String packageName) {
            this.mPackageName = packageName;
        }
    }

    private class LocalVivoDamonsRepo extends BaseDomainRepo implements DomainRepo {
        private boolean isReadFromVivoDamons;
        private Map<String, ?> localVivoDamonsMap;

        public LocalVivoDamonsRepo(String packageName) {
            super(packageName);
            this.isReadFromVivoDamons = false;
        }

        @Override // android.util.VivoDomainHelperImpl.DomainRepo
        public boolean isValid() {
            confirmReadVivoDamonFile();
            return true;
        }

        @Override // android.util.VivoDomainHelperImpl.DomainRepo
        public String getDomain(String key) {
            SharedPreferences sp = VivoDomainHelperImpl.this.mContext.getSharedPreferences(VivoDomainHelperImpl.SP_VIVO_DAMONS_DOMAIN_CACHE, 0);
            if (this.localVivoDamonsMap == null) {
                this.localVivoDamonsMap = sp.getAll();
            }
            Object value = this.localVivoDamonsMap.get(key);
            if (value == null || !(value instanceof String)) {
                return "";
            }
            return (String) value;
        }

        private void confirmReadVivoDamonFile() {
            String fileName;
            int indexOfPackage;
            File[] files;
            if (!this.isReadFromVivoDamons) {
                this.isReadFromVivoDamons = true;
                File dir = new File(VivoDomainHelperImpl.VIVO_DAMONS_DOMAIN_PATH);
                File vivoDomainFile = null;
                if (dir.exists() && (files = dir.listFiles(new FileFilter() { // from class: android.util.VivoDomainHelperImpl.LocalVivoDamonsRepo.1
                    @Override // java.io.FileFilter
                    public boolean accept(File pathname) {
                        if (pathname == null) {
                            return false;
                        }
                        String path = pathname.getPath();
                        return !TextUtils.isEmpty(path) && path.endsWith(LocalVivoDamonsRepo.this.mPackageName);
                    }
                })) != null && files.length > 0) {
                    vivoDomainFile = files[0];
                }
                if (vivoDomainFile == null || !vivoDomainFile.exists() || (indexOfPackage = (fileName = vivoDomainFile.getName()).lastIndexOf(this.mPackageName)) <= 0) {
                    return;
                }
                try {
                    SharedPreferences sp = VivoDomainHelperImpl.this.mContext.getSharedPreferences(VivoDomainHelperImpl.SP_VIVO_DAMONS_DOMAIN_CACHE, 0);
                    String fileNameCrc = fileName.substring(0, indexOfPackage);
                    String crcCache = sp.getString(VivoDomainHelperImpl.SP_KEY_CRC_PREF + this.mPackageName, "");
                    if (crcCache.equals(fileNameCrc)) {
                        VLog.i(VivoDomainHelperImpl.TAG, "skip read vivo damons file");
                        return;
                    }
                    byte[] buff = VivoDomainHelperImpl.this.readFile(vivoDomainFile);
                    if (buff == null) {
                        VLog.e(VivoDomainHelperImpl.TAG, "read vivoDomainFile error");
                        return;
                    }
                    CRC32 crc32 = new CRC32();
                    crc32.update(buff);
                    String fileContentCrc = String.format("%08x", Long.valueOf(crc32.getValue()));
                    if (!fileNameCrc.equals(fileContentCrc)) {
                        VLog.e(VivoDomainHelperImpl.TAG, "skip read vivo damons file");
                        return;
                    }
                    Map<String, String> keyValues = VivoDomainHelperImpl.this.parseContent(buff);
                    if (keyValues != null && keyValues.size() > 0) {
                        SharedPreferences.Editor editor = sp.edit();
                        editor.putString(VivoDomainHelperImpl.SP_KEY_CRC_PREF + this.mPackageName, fileContentCrc);
                        for (Iterator<Map.Entry<String, String>> it = keyValues.entrySet().iterator(); it.hasNext(); it = it) {
                            Map.Entry<String, String> entry = it.next();
                            editor.putString(entry.getKey(), entry.getValue());
                        }
                        boolean commitResult = editor.commit();
                        if (!commitResult) {
                            VLog.e(VivoDomainHelperImpl.TAG, "commit failed!");
                        }
                    }
                } catch (Exception e) {
                    VLog.e(VivoDomainHelperImpl.TAG, "read or parse error", e);
                }
            }
        }
    }

    private class LocalVivoDamonsRepoForSystemServer extends BaseDomainRepo implements DomainRepo {
        private Map<String, String> localVivoDamonsForSSMap;

        public LocalVivoDamonsRepoForSystemServer(String packageName) {
            super(packageName);
        }

        @Override // android.util.VivoDomainHelperImpl.DomainRepo
        public boolean isValid() {
            confirmReadVivoDamonFile();
            return true;
        }

        @Override // android.util.VivoDomainHelperImpl.DomainRepo
        public String getDomain(String key) {
            Object value = this.localVivoDamonsForSSMap.get(key);
            if (value == null || !(value instanceof String)) {
                return "";
            }
            return (String) value;
        }

        private void confirmReadVivoDamonFile() {
            String fileName;
            int indexOfPackage;
            File[] files;
            if (this.localVivoDamonsForSSMap == null) {
                this.localVivoDamonsForSSMap = new HashMap();
                File dir = new File(VivoDomainHelperImpl.VIVO_DAMONS_DOMAIN_PATH);
                File vivoDomainFile = null;
                if (dir.exists() && (files = dir.listFiles(new FileFilter() { // from class: android.util.VivoDomainHelperImpl.LocalVivoDamonsRepoForSystemServer.1
                    @Override // java.io.FileFilter
                    public boolean accept(File pathname) {
                        if (pathname == null) {
                            return false;
                        }
                        String path = pathname.getPath();
                        return !TextUtils.isEmpty(path) && path.endsWith(LocalVivoDamonsRepoForSystemServer.this.mPackageName);
                    }
                })) != null && files.length > 0) {
                    vivoDomainFile = files[0];
                }
                if (vivoDomainFile == null || !vivoDomainFile.exists() || (indexOfPackage = (fileName = vivoDomainFile.getName()).lastIndexOf(this.mPackageName)) <= 0) {
                    return;
                }
                try {
                    byte[] buff = VivoDomainHelperImpl.this.readFile(vivoDomainFile);
                    if (buff == null) {
                        VLog.e(VivoDomainHelperImpl.TAG, "read vivoDomainFile error");
                        return;
                    }
                    CRC32 crc32 = new CRC32();
                    crc32.update(buff);
                    String fileContentCrc = String.format("%08x", Long.valueOf(crc32.getValue()));
                    String fileNameCrc = fileName.substring(0, indexOfPackage);
                    if (!fileNameCrc.equals(fileContentCrc)) {
                        VLog.e(VivoDomainHelperImpl.TAG, "skip read vivo damons file");
                        return;
                    }
                    Map<String, String> keyValues = VivoDomainHelperImpl.this.parseContent(buff);
                    if (keyValues != null) {
                        this.localVivoDamonsForSSMap.putAll(keyValues);
                    }
                } catch (Exception e) {
                    VLog.e(VivoDomainHelperImpl.TAG, "read or parse error", e);
                }
            }
        }
    }

    private class LocalDefaultRepo extends BaseDomainRepo implements DomainRepo {
        private static final String PROPERTY_AIO = "ro.vivo.oem.all.in.one.support";
        private static final String PROPERTY_OEM_NAME = "ro.boot.oem_name";
        private static final String PROPERTY_OEM_NAME_DEFAULT = "ro.vivo.default.oem.name";
        private Map<String, String> localDefaultMap;
        private String mRepoPath;

        public LocalDefaultRepo(String packageName) {
            super(packageName);
            this.mRepoPath = "";
        }

        @Override // android.util.VivoDomainHelperImpl.DomainRepo
        public boolean isValid() throws NoSuchMethodException, ClassNotFoundException, SecurityException {
            Method getMethod;
            String p_aio;
            if (this.localDefaultMap != null) {
                return true;
            }
            try {
                Class<?> systemPropertiesClass = Class.forName("android.os.SystemProperties");
                getMethod = systemPropertiesClass.getDeclaredMethod("get", String.class, String.class);
                p_aio = (String) getMethod.invoke(null, PROPERTY_AIO, "no");
                VLog.d(VivoDomainHelperImpl.TAG, "LocalDefaultRepo  is AIO:" + p_aio);
            } catch (Exception e) {
                VLog.e(VivoDomainHelperImpl.TAG, "read oem path failed:" + e.toString());
            }
            if ("yes".equals(p_aio)) {
                String oemname = (String) getMethod.invoke(null, PROPERTY_OEM_NAME, "");
                VLog.d(VivoDomainHelperImpl.TAG, "LocalDefaultRepo oemname:" + oemname);
                if (oemname != null && !oemname.isEmpty()) {
                    String path = "oem/" + oemname + "/etc/domains/";
                    if (new File(path + this.mPackageName).exists()) {
                        this.mRepoPath = path;
                        return true;
                    }
                }
                String oemname2 = (String) getMethod.invoke(null, PROPERTY_OEM_NAME_DEFAULT, "");
                VLog.d(VivoDomainHelperImpl.TAG, "LocalDefaultRepo default oemname:" + oemname2);
                if (oemname2 != null && !oemname2.isEmpty()) {
                    String path2 = "oem/" + oemname2 + "/etc/domains/";
                    if (new File(path2 + this.mPackageName).exists()) {
                        this.mRepoPath = path2;
                        return true;
                    }
                }
                return false;
            }
            if (new File(VivoDomainHelperImpl.DEFAULT_DOMAIN_PATH + this.mPackageName).exists()) {
                this.mRepoPath = VivoDomainHelperImpl.DEFAULT_DOMAIN_PATH;
                return true;
            }
            return false;
        }

        private void confirmLocalDefaultMap() throws IOException {
            if (this.localDefaultMap == null) {
                this.localDefaultMap = new HashMap();
                File f = new File(this.mRepoPath + this.mPackageName);
                byte[] buff = VivoDomainHelperImpl.this.readFile(f);
                if (buff == null) {
                    VLog.e(VivoDomainHelperImpl.TAG, "read oem default error");
                    return;
                }
                try {
                    Map<String, String> content = VivoDomainHelperImpl.this.parseContent(buff);
                    if (content != null) {
                        this.localDefaultMap.putAll(content);
                    }
                } catch (Exception e) {
                }
            }
        }

        @Override // android.util.VivoDomainHelperImpl.DomainRepo
        public String getDomain(String key) throws IOException {
            confirmLocalDefaultMap();
            String value = this.localDefaultMap.get(key);
            if (TextUtils.isEmpty(value)) {
                return "";
            }
            return value;
        }
    }

    class DomainChangeReceiver extends BroadcastReceiver {
        DomainChangeReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            VLog.d(VivoDomainHelperImpl.TAG, "receive domain change broadcast");
            VivoDomainHelperImpl.this.clearData();
        }
    }
}
