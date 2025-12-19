package android.util;

import android.content.Context;
import android.content.res.Resources;
import android.net.Network;
import android.net.SntpClient;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.text.TextUtils;
import android.util.NtpTrustedTime;
import com.vivo.VivoSystemFrameworkFactory;
import com.vivo.common.utils.VLog;
import com.vivo.sensor.config.FileCheck;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URL;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.Random;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class VivoNtpTrustedTimeImpl implements IVivoNtpTrustedTime {
    private static final String DOMAIN_KEY = "systemserver_timesync_key";
    private static final String DOMAIN_SUFFIX = "/v4/time/oktime?a=";
    private static final String DOMAIN_VERSION = "&v=";
    private static final String GENERATE_204 = "/generate_204";
    private static final String HTTPS_PREFIX = "https://";
    private static final String HTTP_PREFIX = "http://";
    private static final int INTERNAL_ALLOW_NTP_TIME = 60000;
    private static final String KEY_NTPTIME = "ntpTime";
    private static final String KEY_NTPTIME_REFERENCE = "ntpTimeReference";
    private static final String SOFTWARE_VERSION = SystemProperties.get(FileCheck.PERSIST_LOCAL_VERSION, "unknow_A_unknow");
    private static final String SYSTEM_SERVER_PKG_NAME = "system_server";
    private static final String TAG = "VivoNtpTrustedTime";
    private static final int TIMEOUT_HTTP_SERVER_CONNECTTING = 5000;
    private static final int TIMEOUT_HTTP_SERVER_READ = 5000;
    private static final int TIMEOUT_NETWORK_CONNECTIVITY = 20000;
    private static final int TIMEOUT_NTP_SERVER_CONNECTTING = 5000;
    private Context mContext;
    private IVivoDomainHelper mDomainHelper;
    private SecureRandom mSecureRandom;
    private NtpTrustedTime mTime;
    private NtpTrustedTime.TimeResult mTimeResult;
    private ArrayList<String> mNtpServerList = new ArrayList<>();
    private String mDefaultHttpServer = "";
    private ArrayList<String> mConnectServerList = new ArrayList<>();

    public VivoNtpTrustedTimeImpl(Context context, NtpTrustedTime ntpTime) throws Resources.NotFoundException {
        this.mContext = context;
        this.mTime = ntpTime;
        initVivoNtpTrustedTime();
    }

    private void initVivoNtpTrustedTime() throws Resources.NotFoundException {
        String ntpServers;
        String connectServers;
        String httpServer;
        Resources res = this.mContext.getResources();
        if ("no".equals(SystemProperties.get("ro.vivo.product.overseas", "no"))) {
            ntpServers = res.getString(51249451);
            connectServers = res.getString(51249449);
            httpServer = res.getString(51249450);
        } else {
            ntpServers = res.getString(51249559);
            connectServers = res.getString(51249557);
            httpServer = res.getString(51249558);
        }
        if (!TextUtils.isEmpty(ntpServers)) {
            this.mNtpServerList = new ArrayList<>(Arrays.asList(ntpServers.split(",")));
        }
        if (!TextUtils.isEmpty(connectServers)) {
            this.mConnectServerList = new ArrayList<>(Arrays.asList(connectServers.split(",")));
        }
        if (!TextUtils.isEmpty(httpServer)) {
            this.mDefaultHttpServer = httpServer;
        }
        this.mDomainHelper = VivoSystemFrameworkFactory.getSystemFrameworkFactoryImpl().createVivoDomainHelper();
        this.mDomainHelper.init(this.mContext, true, true);
        try {
            this.mSecureRandom = SecureRandom.getInstance("SHA1PRNG");
        } catch (NoSuchAlgorithmException e) {
            VLog.e(TAG, "Failed to getInstance of SecureRandom", e);
        }
    }

    private boolean checkConnectivity() {
        if (this.mConnectServerList.isEmpty()) {
            return true;
        }
        Iterator<String> it = this.mConnectServerList.iterator();
        while (it.hasNext()) {
            String connectDomain = it.next();
            HttpURLConnection connection = null;
            try {
                try {
                    connection = (HttpURLConnection) new URL(HTTP_PREFIX + connectDomain + GENERATE_204).openConnection();
                    connection.setInstanceFollowRedirects(false);
                    connection.setDefaultUseCaches(false);
                    connection.setUseCaches(false);
                    connection.setConnectTimeout(TIMEOUT_NETWORK_CONNECTIVITY);
                    connection.setReadTimeout(TIMEOUT_NETWORK_CONNECTIVITY);
                    connection.setRequestProperty("Connection", "close");
                } catch (Exception e) {
                    VLog.e(TAG, "Catch exception when check network connectivity");
                    if (connection != null) {
                    }
                }
                if (connection.getResponseCode() == 204) {
                    return true;
                }
                if (connection != null) {
                    connection.disconnect();
                }
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }
        return false;
    }

    public boolean forceRefresh(Network network) {
        VLog.i(TAG, "forceRefresh start to get time.");
        boolean forceRefreshResult = false;
        long beforeForceRefreshTime = SystemClock.elapsedRealtime();
        if (forceRefreshFromHTTP(getOverConfigUrl(HTTPS_PREFIX), network)) {
            VLog.i(TAG, "forceRefresh from http is ok.");
            forceRefreshResult = true;
        } else if (forceRefreshFromNTP(network)) {
            VLog.i(TAG, "forceRefresh from NTP is ok.");
            forceRefreshResult = true;
        } else {
            VLog.e(TAG, "forceRefresh failed to get a suitable ntp time.");
        }
        VLog.i(TAG, "forceRefresh cost time: " + (SystemClock.elapsedRealtime() - beforeForceRefreshTime) + " ms.");
        if (forceRefreshResult) {
            this.mTime.mTimeResult = this.mTimeResult;
        }
        return forceRefreshResult;
    }

    private boolean forceRefreshFromNTP(Network network) {
        VLog.i(TAG, "forceRefresh start to get time from all ntp servers.");
        SntpClient client = new SntpClient();
        ArrayList<InetAddress> IPList = new ArrayList<>();
        ArrayList<NtpTrustedTime.TimeResult> ntpTimeResults = new ArrayList<>();
        Iterator<String> it = this.mNtpServerList.iterator();
        while (it.hasNext()) {
            String curDomain = it.next();
            if (shouldUseDomain(IPList, curDomain)) {
                if (client.requestTime(curDomain, 123, 5000, network)) {
                    int ntpUncertaintyMillis = saturatedCast(client.getRoundTripTime() / 2);
                    InetSocketAddress addr = new InetSocketAddress(0);
                    NtpTrustedTime.TimeResult timeResult = new NtpTrustedTime.TimeResult(client.getNtpTime(), client.getNtpTimeReference(), ntpUncertaintyMillis, addr);
                    VLog.i(TAG, "Got available NTP Time:" + timeResult);
                    ntpTimeResults.add(timeResult);
                    if (shouldCacheTime(ntpTimeResults)) {
                        return true;
                    }
                } else {
                    VLog.i(TAG, "Request time failed");
                }
            }
        }
        return false;
    }

    private boolean shouldUseDomain(ArrayList<InetAddress> IPList, String domain) {
        ArrayList<InetAddress> domainIPList = new ArrayList<>();
        try {
            domainIPList = new ArrayList<>(Arrays.asList(InetAddress.getAllByName(domain)));
        } catch (Exception e) {
            VLog.e(TAG, "Catch exception when get all IPs");
        }
        if (domainIPList.isEmpty() || !Collections.disjoint(IPList, domainIPList)) {
            return false;
        }
        IPList.addAll(domainIPList);
        return true;
    }

    private boolean shouldCacheTime(ArrayList<NtpTrustedTime.TimeResult> timeResults) {
        NtpTrustedTime.TimeResult lastResult = timeResults.get(timeResults.size() - 1);
        Iterator<NtpTrustedTime.TimeResult> it = timeResults.iterator();
        while (it.hasNext()) {
            NtpTrustedTime.TimeResult timeResult = it.next();
            if (timeResult == lastResult || Math.abs(lastResult.getTimeMillis() - timeResult.getTimeMillis()) >= 60000) {
                VLog.i(TAG, "Not enough time results, or the time taken from two domains were too different.");
            } else {
                this.mTimeResult = timeResult;
                VLog.i(TAG, "Cache NTPTime successfully!\n" + timeResult);
                return true;
            }
        }
        return false;
    }

    private String getOverConfigUrl(String protocolPrefix) {
        int secureRandomValue;
        if (this.mSecureRandom != null) {
            secureRandomValue = this.mSecureRandom.nextInt(Integer.MAX_VALUE);
        } else {
            Random random = new Random();
            secureRandomValue = random.nextInt(Integer.MAX_VALUE);
        }
        String domain = this.mDomainHelper.getDomain(DOMAIN_KEY, this.mDefaultHttpServer, SYSTEM_SERVER_PKG_NAME);
        String url = protocolPrefix + domain + DOMAIN_SUFFIX + secureRandomValue + DOMAIN_VERSION + SOFTWARE_VERSION;
        return url;
    }

    private long parseCurrentTime(String json) throws JSONException {
        if (TextUtils.isEmpty(json)) {
            VLog.v(TAG, "parseCurrentTime but json is null or updateMilles is 0,return ");
            return 0L;
        }
        try {
            JSONObject mainJson = new JSONObject(json);
            if (mainJson.has("retcode")) {
                try {
                    int result = mainJson.getInt("retcode");
                    if (result != 0) {
                        VLog.v(TAG, "parse currrmt time retcode is not 0,return");
                        return 0L;
                    }
                } catch (Exception e) {
                    VLog.v(TAG, "parse current time retcode err," + e.getMessage());
                    return 0L;
                }
            }
            if (!mainJson.has("data")) {
                return 0L;
            }
            try {
                JSONObject dataJson = mainJson.getJSONObject("data");
                if (dataJson == null || !dataJson.has("time")) {
                    return 0L;
                }
                try {
                    return dataJson.getLong("time");
                } catch (Exception e2) {
                    VLog.v(TAG, "parse current time timeMilles err," + e2.getMessage());
                    return 0L;
                }
            } catch (Exception e3) {
                VLog.v(TAG, "parse current time data err," + e3.getMessage());
                return 0L;
            }
        } catch (Exception e4) {
            VLog.v(TAG, "parse current time mainJson err," + e4.getMessage());
            return 0L;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:108:? A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:59:0x0150 A[PHI: r4 r5
      0x0150: PHI (r4v3 boolean) = (r4v1 boolean), (r4v5 boolean) binds: [B:77:0x016f, B:58:0x014e] A[DONT_GENERATE, DONT_INLINE]
      0x0150: PHI (r5v3 java.net.HttpURLConnection) = (r5v2 java.net.HttpURLConnection), (r5v4 java.net.HttpURLConnection) binds: [B:77:0x016f, B:58:0x014e] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Removed duplicated region for block: B:87:0x017e  */
    /* JADX WARN: Removed duplicated region for block: B:89:0x0175 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Type inference failed for: r18v10 */
    /* JADX WARN: Type inference failed for: r18v11 */
    /* JADX WARN: Type inference failed for: r18v16 */
    /* JADX WARN: Type inference failed for: r18v17 */
    /* JADX WARN: Type inference failed for: r18v4 */
    /* JADX WARN: Type inference failed for: r18v5 */
    /* JADX WARN: Type inference failed for: r18v7 */
    /* JADX WARN: Type inference failed for: r18v8 */
    /* JADX WARN: Type inference failed for: r18v9 */
    /* JADX WARN: Type inference failed for: r6v2 */
    /* JADX WARN: Type inference failed for: r6v4 */
    /* JADX WARN: Type inference failed for: r6v5 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private boolean forceRefreshFromHTTP(java.lang.String r30, android.net.Network r31) throws java.lang.Throwable {
        /*
            Method dump skipped, instructions count: 386
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: android.util.VivoNtpTrustedTimeImpl.forceRefreshFromHTTP(java.lang.String, android.net.Network):boolean");
    }

    private static int saturatedCast(long longValue) {
        if (longValue > 2147483647L) {
            return Integer.MAX_VALUE;
        }
        if (longValue < -2147483648L) {
            return Integer.MIN_VALUE;
        }
        return (int) longValue;
    }
}
