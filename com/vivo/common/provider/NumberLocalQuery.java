package com.vivo.common.provider;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.Environment;
import android.os.SystemProperties;
import android.provider.MediaStore;
import android.text.TextUtils;
import com.vivo.common.provider.location.AttributionUtils;
import com.vivo.common.utils.VLog;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.lang.reflect.Array;
import java.nio.channels.FileChannel;
import java.util.HashMap;

/* loaded from: classes.dex */
public class NumberLocalQuery {
    private static final String TAG = "NumberLocalQuery";
    private static HashMap<Integer, Integer> prefix_nums;
    private static NumberLocalQuery sInstance;
    private static int total_length;
    private Context mContext;
    private InputStream mFileIn;
    private String pkg;
    private static final String[] PREFIX = {"17951", "12593", "17911", "10193", "12520070", "12520026", "12520"};
    private static final String[] PREFIX_CHINA = {"0086", "86", "+86"};
    private static final boolean ROUTE = "yes".equals(SystemProperties.get("persist.sys.log.ctrl", "no"));
    private static int[] special_nums = null;
    private static byte[][] special_names = null;
    private static int[] fixed_nums = null;
    private static byte[][] fixed_names = null;
    private static byte[][] mobile_names = null;
    static String version = null;
    private static String resource = null;
    private String mCountryIso = null;
    private Object mLock = new Object();
    private BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() { // from class: com.vivo.common.provider.NumberLocalQuery.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) throws IOException {
            if ("refresh.attr.data".equals(intent.getAction())) {
                if (NumberLocalQuery.ROUTE) {
                    AttributionUtils.logd(NumberLocalQuery.TAG, NumberLocalQuery.this.pkg + " || refresh ...");
                }
                NumberLocalQuery.this.prepareAttributionData();
            }
        }
    };

    public NumberLocalQuery(Context context) throws IOException {
        this.mContext = null;
        this.pkg = null;
        Context applicationContext = context.getApplicationContext();
        if (applicationContext != null) {
            this.mContext = applicationContext;
        } else {
            this.mContext = context;
        }
        this.pkg = this.mContext.getApplicationInfo().packageName;
        VLog.d(TAG, "init pkg is " + this.pkg);
        prepareAttributionData();
        registerReceiver(this.mContext);
    }

    private void initDbData() throws IOException {
        total_length = 0;
        try {
            byte[] temp = new byte[10];
            this.mFileIn.read(temp, 0, 10);
            version = new String(temp).trim();
            total_length += 10;
            if (ROUTE) {
                VLog.d(TAG, this.pkg + " || use resource : " + resource + ", version = " + version);
            }
            int i = 4;
            this.mFileIn.read(temp, 0, 4);
            char c = 2;
            int total_length_prefix = ((temp[2] & 255) << 16) | ((temp[1] & 255) << 8) | (temp[0] & 255);
            this.mFileIn.read(temp, 0, 4);
            int prefix_count = ((temp[2] & 255) << 16) | ((temp[1] & 255) << 8) | (temp[0] & 255);
            total_length += total_length_prefix;
            if (ROUTE) {
                VLog.d(TAG, "length_prefix = " + total_length_prefix + ", count_prefix = " + prefix_count);
            }
            prefix_nums = new HashMap<>();
            for (int i2 = 0; i2 < prefix_count; i2++) {
                this.mFileIn.read(temp, 0, 4);
                int t = ((temp[2] & 255) << 16) | ((temp[1] & 255) << 8) | (temp[0] & 255);
                prefix_nums.put(Integer.valueOf(t), Integer.valueOf(i2));
            }
            this.mFileIn.read(temp, 0, 4);
            int special_total_length_num = ((temp[2] & 255) << 16) | ((temp[1] & 255) << 8) | (temp[0] & 255);
            this.mFileIn.read(temp, 0, 4);
            int special_count_num = ((temp[2] & 255) << 16) | ((temp[1] & 255) << 8) | (temp[0] & 255);
            total_length += special_total_length_num;
            if (ROUTE) {
                VLog.d(TAG, "special_length_num = " + special_total_length_num + ", special_count_num = " + special_count_num);
            }
            special_nums = new int[special_count_num];
            for (int i3 = 0; i3 < special_count_num; i3++) {
                this.mFileIn.read(temp, 0, 4);
                special_nums[i3] = ((temp[2] & 255) << 16) | ((temp[1] & 255) << 8) | (temp[0] & 255);
            }
            this.mFileIn.read(temp, 0, 4);
            int special_total_length_name = ((temp[2] & 255) << 16) | ((temp[1] & 255) << 8) | (temp[0] & 255);
            this.mFileIn.read(temp, 0, 4);
            int special_count_name = ((temp[2] & 255) << 16) | ((temp[1] & 255) << 8) | (temp[0] & 255);
            total_length += special_total_length_name;
            if (ROUTE) {
                VLog.d(TAG, "special_length_name = " + special_total_length_name + ", special_count = " + special_count_name);
            }
            special_names = (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, special_count_name, 60);
            for (int i4 = 0; i4 < special_count_name; i4++) {
                this.mFileIn.read(special_names[i4], 0, 60);
            }
            this.mFileIn.read(temp, 0, 4);
            int fixed_total_length_num = ((temp[2] & 255) << 16) | ((temp[1] & 255) << 8) | (temp[0] & 255);
            this.mFileIn.read(temp, 0, 4);
            int fixed_count_num = ((temp[2] & 255) << 16) | ((temp[1] & 255) << 8) | (temp[0] & 255);
            total_length += fixed_total_length_num;
            if (ROUTE) {
                VLog.d(TAG, "fixed_length_num = " + fixed_total_length_num + ", fixed_count_num = " + fixed_count_num);
            }
            fixed_nums = new int[fixed_count_num];
            int i5 = 0;
            while (i5 < fixed_count_num) {
                this.mFileIn.read(temp, 0, i);
                fixed_nums[i5] = ((temp[1] & 255) << 8) | ((temp[c] & 255) << 16) | (temp[0] & 255);
                i5++;
                c = 2;
                i = 4;
            }
            this.mFileIn.read(temp, 0, 4);
            int fixed_total_length_name = ((temp[2] & 255) << 16) | ((temp[1] & 255) << 8) | (temp[0] & 255);
            this.mFileIn.read(temp, 0, 4);
            int fixed_count_name = ((temp[2] & 255) << 16) | ((temp[1] & 255) << 8) | (temp[0] & 255);
            total_length += fixed_total_length_name;
            if (ROUTE) {
                VLog.d(TAG, "fixed_length_name = " + fixed_total_length_name + ", fixed_count_name = " + fixed_count_name);
            }
            fixed_names = (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, fixed_count_name, 60);
            int i6 = 0;
            while (i6 < fixed_count_name) {
                this.mFileIn.read(fixed_names[i6], 0, 60);
                i6++;
                fixed_total_length_name = fixed_total_length_name;
                fixed_count_name = fixed_count_name;
            }
            this.mFileIn.read(temp, 0, 4);
            int mobile_total_length_name = ((temp[2] & 255) << 16) | ((temp[1] & 255) << 8) | (temp[0] & 255);
            this.mFileIn.read(temp, 0, 4);
            int mobile_count_name = ((temp[2] & 255) << 16) | ((temp[1] & 255) << 8) | (temp[0] & 255);
            total_length += mobile_total_length_name;
            if (ROUTE) {
                VLog.d(TAG, "mobile_length_name = " + mobile_total_length_name + ", mobile_count_name = " + mobile_count_name);
            }
            mobile_names = (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, mobile_count_name, 60);
            int i7 = 0;
            while (i7 < mobile_count_name) {
                int mobile_total_length_name2 = mobile_total_length_name;
                this.mFileIn.read(mobile_names[i7], 0, 60);
                i7++;
                mobile_total_length_name = mobile_total_length_name2;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String getVersion() {
        return version;
    }

    public static NumberLocalQuery getInstance(Context context) {
        synchronized (NumberLocalQuery.class) {
            if (sInstance != null) {
                return sInstance;
            }
            sInstance = new NumberLocalQuery(context);
            return sInstance;
        }
    }

    private void initData() {
        this.mFileIn = chooseResource();
        if (this.mFileIn == null) {
            resource = "raw";
            this.mFileIn = this.mContext.getResources().openRawResource(51445767);
        }
    }

    private void deInitData() {
        if (this.mFileIn != null) {
            try {
                try {
                    this.mFileIn.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } finally {
                this.mFileIn = null;
            }
        }
    }

    public void registerReceiver(Context context) {
        IntentFilter filter = new IntentFilter();
        filter.addAction("refresh.attr.data");
        context.registerReceiver(this.mBroadcastReceiver, filter, 2);
    }

    public void finishQuery() {
        if (ROUTE) {
            VLog.d(TAG, "finish Query");
        }
        deInitData();
    }

    public String queryCityNameByNumber(String number) {
        if (isInternationalVersion()) {
            return null;
        }
        try {
            String result = getQueryNumber(number);
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String[] splitNumber(String phoneNumber, String lastCountryIso, String iccid) {
        if (isInternationalVersion()) {
            return new String[3];
        }
        String number = stripSeparators(phoneNumber);
        String countryIso = TextUtils.isEmpty(lastCountryIso) ? AttributionUtils.getCurrentCountryIsoInCache(this.mContext) : lastCountryIso;
        StringBuilder removeIddPrefixNumber = new StringBuilder(number);
        String idd = AttributionUtils.tryRemoveIddPrefix(countryIso, removeIddPrefixNumber);
        if (!TextUtils.isEmpty(idd) && !TextUtils.isEmpty(removeIddPrefixNumber)) {
            StringBuilder removeCountryCodeNumber = new StringBuilder(removeIddPrefixNumber);
            String countryCode = AttributionUtils.tryRemoveCountryCode(removeCountryCodeNumber);
            if (!TextUtils.isEmpty(countryCode) && !TextUtils.isEmpty(removeCountryCodeNumber)) {
                if ("86".equals(countryCode)) {
                    AttributionUtils.tryAddChinaNationalPrefix(removeCountryCodeNumber);
                    return new String[]{idd, "86", removeCountryCodeNumber.toString()};
                }
                return new String[]{idd, countryCode, removeCountryCodeNumber.toString()};
            }
        }
        if ("CN".equals(lastCountryIso) || (AttributionUtils.isChinaSimCard(iccid) && AttributionUtils.isCompatibleCountry(lastCountryIso) && AttributionUtils.isChinaPhoneNumber(number))) {
            return new String[]{idd, "86", number};
        }
        return new String[]{"", "", number};
    }

    public String queryCityNameByNumber(String phoneNumber, String lastCountryIso, String iccid) {
        if (isInternationalVersion()) {
            return null;
        }
        String number = stripSeparators(phoneNumber);
        String countryIso = TextUtils.isEmpty(lastCountryIso) ? AttributionUtils.getCurrentCountryIsoInCache(this.mContext) : lastCountryIso;
        StringBuilder removeIddPrefixNumber = new StringBuilder(number);
        String idd = AttributionUtils.tryRemoveIddPrefix(countryIso, removeIddPrefixNumber);
        if (!TextUtils.isEmpty(idd) && !TextUtils.isEmpty(removeIddPrefixNumber)) {
            StringBuilder removeCountryCodeNumber = new StringBuilder(removeIddPrefixNumber);
            String countryCode = AttributionUtils.tryRemoveCountryCode(removeCountryCodeNumber);
            if (TextUtils.isEmpty(countryCode) || TextUtils.isEmpty(removeCountryCodeNumber)) {
                String location = queryLocationConsiderExNet(number, countryIso, iccid);
                return location;
            }
            if ("86".equals(countryCode)) {
                AttributionUtils.tryAddChinaNationalPrefix(removeCountryCodeNumber);
                this.mCountryIso = countryIso;
                String location2 = queryCityNameByNumber(removeCountryCodeNumber.toString());
                if (TextUtils.isEmpty(location2)) {
                    boolean needUseNewAttribution = AttributionUtils.isSupportUpdateAttribution(this.mContext);
                    String location3 = AttributionUtils.countryCodeToCountryName(countryCode, needUseNewAttribution);
                    return location3;
                }
                return location2;
            }
            boolean needUseNewAttribution2 = AttributionUtils.isSupportUpdateAttribution(this.mContext);
            String location4 = AttributionUtils.countryCodeToCountryName(countryCode, needUseNewAttribution2);
            return location4;
        }
        String location5 = queryLocationConsiderExNet(number, countryIso, iccid);
        return location5;
    }

    private String queryLocationConsiderExNet(String number, String lastCountryIso, String iccid) {
        if ("CN".equals(lastCountryIso)) {
            this.mCountryIso = lastCountryIso;
            String location = queryCityNameByNumber(number);
            return location;
        }
        if (AttributionUtils.isChinaSimCard(iccid) && AttributionUtils.isCompatibleCountry(lastCountryIso) && AttributionUtils.isChinaPhoneNumber(number)) {
            this.mCountryIso = lastCountryIso;
            String location2 = queryCityNameByNumber(number);
            return location2;
        }
        return null;
    }

    /* JADX WARN: Removed duplicated region for block: B:180:0x02ec  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private java.lang.String getQueryNumber(java.lang.String r20) {
        /*
            Method dump skipped, instructions count: 778
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.common.provider.NumberLocalQuery.getQueryNumber(java.lang.String):java.lang.String");
    }

    private String stripSeparators(String phoneNumber) {
        if (phoneNumber == null) {
            return null;
        }
        int len = phoneNumber.length();
        StringBuilder ret = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            char c = phoneNumber.charAt(i);
            if (isNonSeparator(c)) {
                ret.append(c);
            }
        }
        return ret.toString();
    }

    private boolean isNonSeparator(char c) {
        return (c >= '0' && c <= '9') || c == '*' || c == '#' || c == '+' || c == 'N' || c == 'w' || c == 'p' || c == ',' || c == ';';
    }

    public InputStream chooseResource() throws IOException {
        File dataFile = new File("data/bbkcore/attribution/numberdb");
        File dataDir = new File("data/bbkcore/attribution");
        InputStream rawStream = null;
        try {
            try {
                if (dataDir.exists() && dataFile.exists()) {
                    FileInputStream dataStream = new FileInputStream(dataFile);
                    byte[] dataTemp = new byte[10];
                    dataStream.read(dataTemp, 0, 10);
                    String dataVersion = new String(dataTemp).trim();
                    if (dataVersion != null && isVersionAvailable(dataVersion)) {
                        dataStream.read(dataTemp, 0, 8);
                        int prefixCount = ((dataTemp[5] & 255) << 8) | ((dataTemp[6] & 255) << 16) | (dataTemp[4] & 255);
                        if (ROUTE) {
                            VLog.d(TAG, "chooseResource prefixCount: " + prefixCount);
                        }
                        dataStream.close();
                        if (prefixCount >= 1000) {
                            if (0 != 0) {
                                try {
                                    rawStream.close();
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                            return null;
                        }
                        InputStream rawStream2 = this.mContext.getResources().openRawResource(51445767);
                        byte[] temp = new byte[10];
                        rawStream2.read(temp, 0, 10);
                        String rawVersion = new String(temp).trim();
                        rawStream2.close();
                        if (rawVersion.compareTo(dataVersion) > 0) {
                            if (rawStream2 != null) {
                                try {
                                    rawStream2.close();
                                } catch (Exception e2) {
                                    e2.printStackTrace();
                                }
                            }
                            return null;
                        }
                        resource = "data";
                        FileInputStream dataStream2 = new FileInputStream(dataFile);
                        if (rawStream2 != null) {
                            try {
                                rawStream2.close();
                            } catch (Exception e3) {
                                e3.printStackTrace();
                            }
                        }
                        return dataStream2;
                    }
                    dataStream.close();
                    if (0 != 0) {
                        try {
                            rawStream.close();
                        } catch (Exception e4) {
                            e4.printStackTrace();
                        }
                    }
                    return null;
                }
                if (0 != 0) {
                    try {
                        rawStream.close();
                    } catch (Exception e5) {
                        e5.printStackTrace();
                    }
                }
                return null;
            } catch (Exception e6) {
                e6.printStackTrace();
                if (0 != 0) {
                    try {
                        rawStream.close();
                    } catch (Exception e7) {
                        e7.printStackTrace();
                    }
                }
                return null;
            }
        } catch (Throwable th) {
            if (0 != 0) {
                try {
                    rawStream.close();
                } catch (Exception e8) {
                    e8.printStackTrace();
                }
            }
            throw th;
        }
    }

    public void replaceDataResourceWithDownload() throws Throwable {
        deInitData();
        if (this.mContext == null) {
            return;
        }
        replaceDataResourceWithDownloadSinceAndroidS(this.mContext);
    }

    public void replaceDataResourceWithDownloadBeforeAndroidS() throws IOException {
        StringBuilder sb;
        System.currentTimeMillis();
        File dataFile = new File("data/bbkcore/attribution/numberdb");
        File dataDir = new File("data/bbkcore/attribution");
        File SDFile = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + File.separator + "attribution" + File.separator + "numberdb2.bin");
        FileInputStream dataStream = null;
        FileInputStream SDStream = null;
        byte[] temp = new byte[10];
        try {
            try {
                if (!SDFile.exists()) {
                    if (0 != 0) {
                        try {
                            dataStream.close();
                        } catch (Exception e) {
                            AttributionUtils.logd(TAG, "SDStream.close(); " + e);
                            return;
                        }
                    }
                    if (0 != 0) {
                        SDStream.close();
                        return;
                    }
                    return;
                }
                if (!dataDir.exists()) {
                    dataDir.mkdirs();
                    Runtime rt = Runtime.getRuntime();
                    String[] cmds = {"sh", "-c", "chmod 777 " + dataDir.getAbsolutePath()};
                    rt.exec(cmds);
                }
                if (dataFile.exists()) {
                    SDStream = new FileInputStream(SDFile);
                    SDStream.read(temp, 0, 10);
                    String SDVersion = new String(temp).trim();
                    FileInputStream dataStream2 = new FileInputStream(dataFile);
                    dataStream2.read(temp, 0, 10);
                    String dataVersion = new String(temp).trim();
                    if (isVersionAvailable(SDVersion) && !isVersionAvailable(dataVersion) && !copyFileThroughChannel(SDFile, dataFile)) {
                        try {
                            dataStream2.close();
                            SDStream.close();
                            return;
                        } catch (Exception e2) {
                            AttributionUtils.logd(TAG, "SDStream.close(); " + e2);
                            return;
                        }
                    }
                    dataStream = new FileInputStream(dataFile);
                    dataStream.read(temp, 0, 10);
                    String dataVersion2 = new String(temp).trim();
                    if (dataVersion2.compareTo(SDVersion) < 0) {
                        if (!copyFileThroughChannel(SDFile, dataFile)) {
                            try {
                                dataStream.close();
                                SDStream.close();
                                return;
                            } catch (Exception e3) {
                                AttributionUtils.logd(TAG, "SDStream.close(); " + e3);
                                return;
                            }
                        }
                        dataStream = new FileInputStream(dataFile);
                        dataStream.read(temp, 0, 10);
                        dataVersion2 = new String(temp).trim();
                    }
                    if (dataVersion2.compareTo(SDVersion) == 0 && dataFile.length() < SDFile.length() && !copyFileThroughChannel(SDFile, dataFile)) {
                        try {
                            dataStream.close();
                            SDStream.close();
                            return;
                        } catch (Exception e4) {
                            AttributionUtils.logd(TAG, "SDStream.close(); " + e4);
                            return;
                        }
                    }
                } else if (!copyFileThroughChannel(SDFile, dataFile)) {
                    if (0 != 0) {
                        try {
                            dataStream.close();
                        } catch (Exception e5) {
                            AttributionUtils.logd(TAG, "SDStream.close(); " + e5);
                            return;
                        }
                    }
                    if (0 != 0) {
                        SDStream.close();
                        return;
                    }
                    return;
                }
                if (dataStream != null) {
                    try {
                        dataStream.close();
                    } catch (Exception e6) {
                        e = e6;
                        sb = new StringBuilder();
                        AttributionUtils.logd(TAG, sb.append("SDStream.close(); ").append(e).toString());
                        return;
                    }
                }
                if (SDStream != null) {
                    SDStream.close();
                }
            } catch (Exception e7) {
                AttributionUtils.logd(TAG, "replaceDataResourceWithDownloadBeforeAndroidS; " + e7);
                if (0 != 0) {
                    try {
                        dataStream.close();
                    } catch (Exception e8) {
                        e = e8;
                        sb = new StringBuilder();
                        AttributionUtils.logd(TAG, sb.append("SDStream.close(); ").append(e).toString());
                        return;
                    }
                }
                if (0 != 0) {
                    SDStream.close();
                }
            }
        } catch (Throwable th) {
            if (0 != 0) {
                try {
                    dataStream.close();
                } catch (Exception e9) {
                    AttributionUtils.logd(TAG, "SDStream.close(); " + e9);
                    throw th;
                }
            }
            if (0 == 0) {
                throw th;
            }
            SDStream.close();
            throw th;
        }
    }

    private boolean copyFileThroughChannel(File source, File target) throws IOException {
        boolean z = false;
        if (!checkFileIntegrity(source)) {
            AttributionUtils.logw(TAG, "check file checkFileIntegrity failed");
            source.delete();
            return false;
        }
        AttributionUtils.logd(TAG, "copy...");
        int length = 2097152;
        long totalLength = 0;
        FileInputStream in = null;
        long sourceLength = source.length();
        FileOutputStream out = null;
        FileChannel inChannel = null;
        FileChannel outChannel = null;
        try {
            try {
                boolean z2 = true;
                if (!target.exists()) {
                    target.createNewFile();
                    Runtime rt = Runtime.getRuntime();
                    String[] cmds = {"sh", "-c", "chmod 777 " + target.getAbsolutePath()};
                    rt.exec(cmds);
                }
                in = new FileInputStream(source);
                out = new FileOutputStream(target);
                inChannel = in.getChannel();
                outChannel = out.getChannel();
                while (inChannel.position() != inChannel.size()) {
                    if (inChannel.size() - inChannel.position() < length) {
                        length = (int) (inChannel.size() - inChannel.position());
                    }
                    if (ROUTE) {
                        AttributionUtils.logd(TAG, "size:" + inChannel.size() + ", position:" + inChannel.position() + ", length:" + length);
                    }
                    totalLength += inChannel.transferTo(inChannel.position(), length, outChannel);
                    inChannel.position(inChannel.position() + length);
                    z = false;
                    z2 = true;
                }
                if (totalLength == sourceLength) {
                    z = z2;
                }
                if (inChannel != null) {
                    try {
                        inChannel.close();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                if (outChannel != null) {
                    outChannel.close();
                }
                in.close();
                out.close();
                return z;
            } catch (Exception e2) {
                AttributionUtils.logd(TAG, "copy source " + source.getPath() + " from " + target.getPath() + " failed...");
                e2.printStackTrace();
                if (inChannel != null) {
                    try {
                        inChannel.close();
                    } catch (Exception e3) {
                        e3.printStackTrace();
                        target.delete();
                        return false;
                    }
                }
                if (outChannel != null) {
                    outChannel.close();
                }
                if (in != null) {
                    in.close();
                }
                if (out != null) {
                    out.close();
                }
                target.delete();
                return false;
            }
        } finally {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void prepareAttributionData() throws IOException {
        deInitData();
        initData();
        initDbData();
    }

    public boolean isVersionAvailable(String version2) {
        boolean result;
        boolean result2 = true;
        if (version2 != null) {
            try {
                String[] ss = version2.replace(".", "@").split("@");
                for (String s : ss) {
                    int i = Integer.valueOf(s).intValue();
                    if (i < 0 || 9 < i) {
                        result2 = false;
                        break;
                    }
                }
                result = result2;
            } catch (Exception e) {
                AttributionUtils.logd(TAG, "isVersionAvailable error " + e);
                result = false;
            }
        } else {
            result = false;
        }
        boolean result3 = ROUTE;
        if (result3) {
            AttributionUtils.logd(TAG, "is version available ? " + result);
        }
        return result;
    }

    public static boolean isInternationalVersion() {
        return "yes".equalsIgnoreCase(SystemProperties.get("ro.vivo.product.overseas", "no"));
    }

    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:22:0x0060 -> B:39:0x0070). Please report as a decompilation issue!!! */
    private boolean checkFileIntegrity(File file) throws IOException {
        byte[] bytes;
        RandomAccessFile randomFile = null;
        try {
        } catch (IOException e) {
            e.printStackTrace();
        }
        try {
            try {
                randomFile = new RandomAccessFile(file, "r");
                randomFile.seek(randomFile.length() - 5);
                bytes = new byte[5];
                randomFile.readFully(bytes);
            } catch (IOException e2) {
                e2.printStackTrace();
                if (randomFile != null) {
                    randomFile.close();
                }
            }
            if (bytes.length == 0) {
                try {
                    randomFile.close();
                } catch (IOException e3) {
                    e3.printStackTrace();
                }
                return false;
            }
            String value = new String(bytes);
            AttributionUtils.logd(TAG, "file end value is " + value);
            if (!value.startsWith("$$$$")) {
                randomFile.close();
                return false;
            }
            try {
                randomFile.close();
                return true;
            } catch (IOException e4) {
                e4.printStackTrace();
                return true;
            }
        } catch (Throwable th) {
            if (randomFile != null) {
                try {
                    randomFile.close();
                } catch (IOException e5) {
                    e5.printStackTrace();
                }
            }
            throw th;
        }
    }

    private static String convertOutputNumber(String number) {
        int len;
        if (TextUtils.isEmpty(number) || (len = number.length()) <= 8) {
            return number;
        }
        StringBuilder ret = new StringBuilder(len);
        if (len <= 12) {
            for (int i = 0; i < len; i++) {
                char c = number.charAt(i);
                if (i < 4 || i >= len - 4 || c == ' ') {
                    ret.append(c);
                } else {
                    ret.append('x');
                }
            }
        } else {
            for (int i2 = 0; i2 < len; i2++) {
                char c2 = number.charAt(i2);
                if (i2 < len - 8 || i2 >= len - 4 || c2 == ' ') {
                    ret.append(c2);
                } else {
                    ret.append('x');
                }
            }
        }
        return ret.toString();
    }

    private boolean checkFileIntegrity(Context context, Uri uri, long length) throws IOException {
        StringBuilder sb;
        byte[] bytes;
        if (length - 5 <= 0) {
            return false;
        }
        FileInputStream inputStream = null;
        try {
            try {
                inputStream = (FileInputStream) context.getContentResolver().openInputStream(uri);
                inputStream.skip(length - 5);
                bytes = new byte[5];
                inputStream.read(bytes);
            } catch (Exception e) {
                AttributionUtils.logd(TAG, "checkFileIntegrity -- " + e);
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (Exception e2) {
                        e = e2;
                        sb = new StringBuilder();
                        AttributionUtils.logd(TAG, sb.append("checkFileIntegrity  inputStream -- ").append(e).toString());
                        return false;
                    }
                }
            }
            if (bytes.length == 0) {
                return false;
            }
            String value = new String(bytes);
            AttributionUtils.logd(TAG, "file end value is " + value);
            if (value.startsWith("$$$$")) {
                if (inputStream == null) {
                    return true;
                }
                try {
                    inputStream.close();
                    return true;
                } catch (Exception e3) {
                    AttributionUtils.logd(TAG, "checkFileIntegrity  inputStream -- " + e3);
                    return true;
                }
            }
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (Exception e4) {
                    e = e4;
                    sb = new StringBuilder();
                    AttributionUtils.logd(TAG, sb.append("checkFileIntegrity  inputStream -- ").append(e).toString());
                    return false;
                }
            }
            return false;
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (Exception e5) {
                    AttributionUtils.logd(TAG, "checkFileIntegrity  inputStream -- " + e5);
                }
            }
        }
    }

    private boolean copyFileThroughChannel(File sdFile, Context context, Uri sourceUri, long fIleLength, File target) throws Throwable {
        Throwable th;
        if (!checkFileIntegrity(context, sourceUri, fIleLength)) {
            AttributionUtils.logw(TAG, "check file checkFileIntegrity failed");
            deleteFile(context, sdFile);
            return false;
        }
        AttributionUtils.logd(TAG, "copy...");
        int length = 2097152;
        long totalLength = 0;
        FileInputStream in = null;
        FileOutputStream out = null;
        FileChannel inChannel = null;
        FileChannel outChannel = null;
        try {
            try {
                if (!target.exists()) {
                    target.createNewFile();
                    Runtime rt = Runtime.getRuntime();
                    String[] cmds = {"sh", "-c", "chmod 777 " + target.getAbsolutePath()};
                    rt.exec(cmds);
                }
                in = (FileInputStream) context.getContentResolver().openInputStream(sourceUri);
                out = new FileOutputStream(target);
                FileChannel inChannel2 = in.getChannel();
                try {
                    outChannel = out.getChannel();
                    while (inChannel2.position() != inChannel2.size()) {
                        if (inChannel2.size() - inChannel2.position() < length) {
                            length = (int) (inChannel2.size() - inChannel2.position());
                        }
                        AttributionUtils.logd(TAG, "size:" + inChannel2.size() + ", position:" + inChannel2.position() + ", length:" + length);
                        totalLength += inChannel2.transferTo(inChannel2.position(), length, outChannel);
                        inChannel2.position(inChannel2.position() + length);
                    }
                    boolean z = totalLength == fIleLength;
                    if (inChannel2 != null) {
                        try {
                            inChannel2.close();
                        } catch (Exception e) {
                            AttributionUtils.logd(TAG, "inChannel.close() " + e);
                        }
                    }
                    if (outChannel != null) {
                        try {
                            outChannel.close();
                        } catch (Exception e2) {
                            AttributionUtils.logd(TAG, "outChannel.close() " + e2);
                        }
                    }
                    if (in != null) {
                        try {
                            in.close();
                        } catch (Exception e3) {
                            AttributionUtils.logd(TAG, "in.close() " + e3);
                        }
                    }
                    try {
                        out.close();
                    } catch (Exception e4) {
                        AttributionUtils.logd(TAG, "out.close() " + e4);
                    }
                    return z;
                } catch (Exception e5) {
                    inChannel = inChannel2;
                    AttributionUtils.logd(TAG, "copy source " + sourceUri + " from " + target.getPath() + " failed...");
                    if (inChannel != null) {
                        try {
                            inChannel.close();
                        } catch (Exception e6) {
                            AttributionUtils.logd(TAG, "inChannel.close() " + e6);
                        }
                    }
                    if (outChannel != null) {
                        try {
                            outChannel.close();
                        } catch (Exception e7) {
                            AttributionUtils.logd(TAG, "outChannel.close() " + e7);
                        }
                    }
                    if (in != null) {
                        try {
                            in.close();
                        } catch (Exception e8) {
                            AttributionUtils.logd(TAG, "in.close() " + e8);
                        }
                    }
                    if (out != null) {
                        try {
                            out.close();
                        } catch (Exception e9) {
                            AttributionUtils.logd(TAG, "out.close() " + e9);
                        }
                    }
                    target.delete();
                    return false;
                } catch (Throwable th2) {
                    th = th2;
                    inChannel = inChannel2;
                    if (inChannel != null) {
                        try {
                            inChannel.close();
                        } catch (Exception e10) {
                            AttributionUtils.logd(TAG, "inChannel.close() " + e10);
                        }
                    }
                    if (outChannel != null) {
                        try {
                            outChannel.close();
                        } catch (Exception e11) {
                            AttributionUtils.logd(TAG, "outChannel.close() " + e11);
                        }
                    }
                    if (in != null) {
                        try {
                            in.close();
                        } catch (Exception e12) {
                            AttributionUtils.logd(TAG, "in.close() " + e12);
                        }
                    }
                    if (out != null) {
                        try {
                            out.close();
                            throw th;
                        } catch (Exception e13) {
                            AttributionUtils.logd(TAG, "out.close() " + e13);
                            throw th;
                        }
                    }
                    throw th;
                }
            } catch (Exception e14) {
            }
        } catch (Throwable th3) {
            th = th3;
        }
    }

    private void deleteFile(Context context, File file) {
        if (file == null || context == null) {
            return;
        }
        try {
            if (!file.isFile()) {
                AttributionUtils.logd(TAG, "not target file");
                return;
            }
            String filePath = file.getPath();
            if (filePath.endsWith(".bin")) {
                int res = context.getContentResolver().delete(MediaStore.Downloads.EXTERNAL_CONTENT_URI, "_display_name= ?", new String[]{"numberdb2.bin"});
                if (res <= 0) {
                    AttributionUtils.logd(TAG, "delete fail");
                } else {
                    file.delete();
                }
            } else {
                file.delete();
            }
        } catch (Exception e) {
            AttributionUtils.logd(TAG, "deleteFile " + e);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:106:0x0293  */
    /* JADX WARN: Removed duplicated region for block: B:217:0x04ef A[ADDED_TO_REGION, REMOVE] */
    /* JADX WARN: Removed duplicated region for block: B:274:0x03e7 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:276:0x055b A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:283:0x058c A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:287:0x057a A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:291:0x0501 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:297:0x05ab A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:301:0x0520 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:307:0x03c8 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:309:0x05cf A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:325:0x011d A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:355:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:357:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:358:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:361:? A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:363:? A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:56:0x018e  */
    /* JADX WARN: Removed duplicated region for block: B:78:0x01f8  */
    /* JADX WARN: Type inference failed for: r11v14 */
    /* JADX WARN: Type inference failed for: r11v15, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r11v16 */
    /* JADX WARN: Type inference failed for: r11v2, types: [java.io.File] */
    /* JADX WARN: Type inference failed for: r11v21 */
    /* JADX WARN: Type inference failed for: r11v3 */
    /* JADX WARN: Type inference failed for: r12v1, types: [java.io.File] */
    /* JADX WARN: Type inference failed for: r12v13, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r12v14 */
    /* JADX WARN: Type inference failed for: r12v19 */
    /* JADX WARN: Type inference failed for: r12v2 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void replaceDataResourceWithDownloadSinceAndroidS(android.content.Context r28) throws java.lang.Throwable {
        /*
            Method dump skipped, instructions count: 1516
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.common.provider.NumberLocalQuery.replaceDataResourceWithDownloadSinceAndroidS(android.content.Context):void");
    }
}
