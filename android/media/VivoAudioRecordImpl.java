package android.media;

import android.app.ActivityThread;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.media.AudioFeatures;
import android.os.Binder;
import android.os.IBinder;
import com.vivo.common.provider.Calendar;
import com.vivo.common.utils.VLog;
import com.vivo.framework.security.VivoPermissionManager;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/* loaded from: classes.dex */
public class VivoAudioRecordImpl implements IVivoAudioRecord {
    public static final String MD5 = "MD5";
    public static final String SHA1 = "SHA1";
    public static final String SHA256 = "SHA-256";
    private static final String TAG = "VivoAudioRecordImpl";
    AudioFeatures mAudioFeatures;
    private final IBinder mICallBack = new Binder();
    private Context mContext = ActivityThread.currentApplication();

    public VivoAudioRecordImpl() {
        if (this.mContext != null) {
            this.mAudioFeatures = new AudioFeatures(this.mContext, (String) null, (Object) null);
        } else {
            this.mAudioFeatures = null;
        }
    }

    public static String getSignInfo(Context context, String type) throws PackageManager.NameNotFoundException, NoSuchAlgorithmException {
        Signature[] signs = getSignatures(context);
        if (signs == null) {
            return null;
        }
        for (Signature sig : signs) {
            if (SHA1.equals(type)) {
                String tmp = getSignatureString(sig, SHA1);
                return tmp;
            }
        }
        return null;
    }

    public static String getSignInfo(Context context, String packageName, String type) throws PackageManager.NameNotFoundException, NoSuchAlgorithmException {
        Signature[] signs = getSignatures(context, packageName);
        if (signs == null) {
            return "";
        }
        for (Signature sig : signs) {
            if (MD5.equals(type)) {
                String tmp = getSignatureString(sig, MD5);
                return tmp;
            }
            if (SHA1.equals(type)) {
                String tmp2 = getSignatureString(sig, SHA1);
                return tmp2;
            }
            if (SHA256.equals(type)) {
                String tmp3 = getSignatureString(sig, SHA256);
                return tmp3;
            }
        }
        return "";
    }

    public static Signature[] getSignatures(Context context) throws PackageManager.NameNotFoundException {
        try {
            String packageName = context.getPackageName();
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo(packageName, 64);
            return packageInfo.signatures;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Signature[] getSignatures(Context context, String packageName) throws PackageManager.NameNotFoundException {
        try {
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo(packageName, 64);
            return packageInfo.signatures;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String getSignatureString(Signature sig, String type) throws NoSuchAlgorithmException {
        byte[] hexBytes = sig.toByteArray();
        try {
            MessageDigest digest = MessageDigest.getInstance(type);
            if (digest == null) {
                return "error!";
            }
            byte[] digestBytes = digest.digest(hexBytes);
            StringBuilder sb = new StringBuilder();
            for (byte digestByte : digestBytes) {
                sb.append(Integer.toHexString((digestByte & 255) | 256).substring(1, 3));
            }
            String fingerprint = sb.toString();
            return fingerprint;
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return "error!";
        }
    }

    public String isSupportSubMixRecording() throws PackageManager.NameNotFoundException, NoSuchAlgorithmException {
        AudioFeatures.TagParameters tp = new AudioFeatures.TagParameters("vivo_remote_support");
        String mPackageName = this.mContext.getOpPackageName();
        String PackSha256 = getSignInfo(this.mContext, mPackageName, SHA256);
        tp.put(VivoPermissionManager.ACTION_KEY_PACKAGE, mPackageName);
        tp.put("component", PackSha256);
        tp.put(Calendar.CalendarAlertsColumns.STATE, "query");
        String feature = this.mAudioFeatures.getAudioFeature(tp.toString(), this);
        AudioFeatures.TagParameters mFeature = new AudioFeatures.TagParameters(feature);
        String ret = mFeature.get(Calendar.CalendarAlertsColumns.STATE);
        VLog.w(TAG, "isSupportSubMixRecording:" + ret + " PackSha256:" + PackSha256);
        return ret;
    }

    public void notifyGamecube(int start) {
        Intent intent = new Intent();
        intent.setPackage("com.vivo.gamecube");
        intent.setAction("com.gamecube.daemon.action.LiveStateService");
        intent.putExtra("live_state", start);
        this.mContext.startService(intent);
        VLog.d(TAG, "live record " + (start == 0 ? "stop" : "start"));
    }

    public void showNotificationStatus(boolean status) {
        VLog.w(TAG, "status:" + status);
        AudioFeatures.TagParameters tp = new AudioFeatures.TagParameters("vivo_remote_showstatus");
        tp.put(VivoPermissionManager.ACTION_KEY_PACKAGE, this.mContext.getPackageName());
        tp.put(Calendar.CalendarAlertsColumns.STATE, status);
        this.mAudioFeatures.setAudioFeature(tp.toString(), this.mICallBack);
    }

    public boolean needInterceptRecording() {
        return false;
    }
}
