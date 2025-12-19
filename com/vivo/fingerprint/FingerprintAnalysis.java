package com.vivo.fingerprint;

import android.os.SystemProperties;
import android.text.TextUtils;
import com.vivo.fingerprint.analysis.AnalysisManager;
import com.vivo.framework.security.VivoPermissionManager;

/* loaded from: classes.dex */
public class FingerprintAnalysis {
    private static final boolean FIRST_OS_IS_ANDROID_13_OR_LATER;
    private static final String TAG = "FingerprintAnalysis";
    private static volatile FingerprintAnalysis sInstance;
    private AnalysisManager mAnalysisManager;
    private String mAuthPkgName = "";
    private String mAuthProvider = "";
    private int mAcquiredInfo = 0;

    static {
        FIRST_OS_IS_ANDROID_13_OR_LATER = SystemProperties.getInt("ro.product.first_api_level", 0) >= 33;
    }

    public static FingerprintAnalysis getInstance() {
        FingerprintAnalysis fpAnalysis = sInstance;
        if (fpAnalysis == null) {
            synchronized (FingerprintAnalysis.class) {
                fpAnalysis = sInstance;
                if (fpAnalysis == null) {
                    FingerprintAnalysis fingerprintAnalysis = new FingerprintAnalysis();
                    fpAnalysis = fingerprintAnalysis;
                    sInstance = fingerprintAnalysis;
                }
            }
        }
        return fpAnalysis;
    }

    private FingerprintAnalysis() {
    }

    public void setAuthPackageName(String pkgName) {
        this.mAuthPkgName = pkgName;
    }

    public void setAuthProvider(String provider) {
        if (!TextUtils.isEmpty(provider)) {
            this.mAuthProvider = provider;
        }
    }

    public void setAcquiredInfo(int acquiredInfo, int vendorCode) {
        int calaAcquiredInfo = acquiredInfo;
        if (acquiredInfo == 6) {
            calaAcquiredInfo = vendorCode + 1000;
            if (calaAcquiredInfo == 1001) {
                this.mAcquiredInfo = 0;
            }
            if (!isFailAcquiredInfo(calaAcquiredInfo)) {
                return;
            }
        }
        this.mAcquiredInfo = calaAcquiredInfo;
        if (!isKeyguardPkg(this.mAuthPkgName) && isFalseTriggerAcquire(this.mAcquiredInfo)) {
            insertAnalysisData(VivoPermissionManager.ACTION_KEY_PACKAGE, this.mAuthPkgName);
            insertAnalysisData("provider", this.mAuthProvider);
            insertAnalysisData("authResult", "fail");
            insertAnalysisData("acquice", FingerprintConstants.toStringRequire(calaAcquiredInfo));
        }
    }

    public void onAuthenticated(boolean authenticated) {
        if (!isKeyguardPkg(this.mAuthPkgName) && !isFalseTriggerAcquire(this.mAcquiredInfo)) {
            insertAnalysisData(VivoPermissionManager.ACTION_KEY_PACKAGE, this.mAuthPkgName);
            insertAnalysisData("provider", this.mAuthProvider);
            insertAnalysisData("authResult", authenticated ? "success" : "fail");
            insertAnalysisData("acquice", FingerprintConstants.toStringRequire(this.mAcquiredInfo));
        }
        this.mAcquiredInfo = 0;
    }

    public void insertAnalysisData(String key, String value) {
        if (this.mAnalysisManager == null) {
            this.mAnalysisManager = AnalysisManager.get();
        }
        if (!TextUtils.isEmpty(key) && !TextUtils.isEmpty(value)) {
            AnalysisManager.stub(key, value);
        }
    }

    private boolean isFailAcquiredInfo(int acquiredInfo) {
        return (acquiredInfo == 1000 || acquiredInfo == 1001 || acquiredInfo == 1002 || acquiredInfo == 1019 || acquiredInfo == 1024 || acquiredInfo == 1028 || acquiredInfo == 1029 || acquiredInfo == 1034) ? false : true;
    }

    private boolean isFalseTriggerAcquire(int acquireInfo) {
        return FIRST_OS_IS_ANDROID_13_OR_LATER && (acquireInfo == 5 || acquireInfo == 1011 || acquireInfo == 1025);
    }

    private boolean isKeyguardPkg(String pkgName) {
        return TextUtils.equals(pkgName, "com.vivo.fingerprintui");
    }
}
