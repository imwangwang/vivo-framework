package android.location;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.HandlerThread;
import com.vivo.common.utils.VLog;
import java.io.UnsupportedEncodingException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Locale;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;

/* loaded from: classes.dex */
public class VIVORsaForLocation {
    private static final String ALGORITHM = "RSA";
    private static final int DEALY = 300000;
    private static final String FORMAT = "UTF-8";
    private static final int KEY_LENGTH = 2048;
    private static final String TAG = "VIVORsaForLocation";
    private static final String TRANSFORMATION = "RSA/ECB/OAEPWithSHA-512AndMGF1Padding";
    private static VIVORsaForLocation mVIVORsaForLocation = new VIVORsaForLocation();
    protected static final String publicKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAhUtgRRxTilP25HZyTs9gyBmxNNuOpRKHmDgGdSTafzqAFr41HmVHL+xv4SX6fJNgljHeu5Ehj2yFUY+GUafK6+QPFyU8yRXaI7xdmAs2UcOB4UQKonco6Jib32hxxbPy+ZkysTq1Uya1kP6uEqdNriqcNGnl2xcwouVG/P2Gk1extMPmUzr1sbGLwp8772KgH2hupd35Th4zoOzYQIyY9DGMhsY1wuozGJZL4lchVsKNo+IihImj+yOIqVJO3wBBQNbzmLpF4pogY8eYmGz0xGtX9bIBvDM+xEZftyZOoJNxw7jEYoV9Pca8yy1cqvhmheLYxfOiZqpjY12dXbiCjwIDAQAB";
    private Handler mHandler;
    private Cipher cp = null;
    private Context mContext = null;
    private HandlerThread mHandlerThread = new HandlerThread(TAG);
    private final Object mLock = new Object();
    private volatile double mLatitude = 0.0d;
    private volatile double mLongitude = 0.0d;
    private volatile int mLatitudeCache = 0;
    private volatile int mLongitudeCache = 0;
    private volatile String encrypted = "";
    private final BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() { // from class: android.location.VIVORsaForLocation.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action != null && action.equals("android.vivo.bbklog.action.CHANGED")) {
                String adbStatus = intent.getStringExtra("adblog_status");
                if ("on".equals(adbStatus)) {
                    VLog.d(VIVORsaForLocation.TAG, "on E: " + VIVORsaForLocation.this.encrypted);
                } else {
                    VLog.d(VIVORsaForLocation.TAG, "off E: " + VIVORsaForLocation.this.encrypted);
                }
            }
        }
    };
    Runnable runnable = new Runnable() { // from class: android.location.VIVORsaForLocation.2
        @Override // java.lang.Runnable
        public void run() {
            VLog.d(VIVORsaForLocation.TAG, "E: " + VIVORsaForLocation.this.encrypted);
            if (VIVORsaForLocation.this.mHandler != null) {
                VIVORsaForLocation.this.mHandler.postDelayed(VIVORsaForLocation.this.runnable, 300000L);
            }
        }
    };

    public static VIVORsaForLocation getInstance() {
        return mVIVORsaForLocation;
    }

    private VIVORsaForLocation() {
        this.mHandler = null;
        this.mHandlerThread.start();
        this.mHandler = new Handler(this.mHandlerThread.getLooper());
        try {
            prepareEncrypt(Base64.getDecoder().decode(publicKey.getBytes(FORMAT)));
        } catch (Exception e) {
            VLog.d(TAG, "Prepare failed");
            e.printStackTrace();
        }
    }

    public void setEnvironment(Handler handler, Context context) {
        this.mContext = context;
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.vivo.bbklog.action.CHANGED");
        this.mContext.registerReceiver(this.mBroadcastReceiver, intentFilter, 2);
    }

    public double getInitLat() {
        return this.mLatitude;
    }

    public double getInitLng() {
        return this.mLongitude;
    }

    public String getEncodedStr() {
        return this.encrypted;
    }

    private void prepareEncrypt(byte[] publicKey2) throws Exception {
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicKey2);
        KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM);
        PublicKey pubKey = keyFactory.generatePublic(keySpec);
        this.cp = Cipher.getInstance(TRANSFORMATION);
        this.cp.init(1, pubKey);
    }

    private byte[] encryptByPublicKey(byte[] data) {
        byte[] result = new byte[0];
        try {
            return this.cp.doFinal(Base64.getEncoder().encode(data));
        } catch (BadPaddingException e) {
            e.printStackTrace();
            return result;
        } catch (IllegalBlockSizeException e2) {
            e2.printStackTrace();
            return result;
        }
    }

    public String checkEncrypt(double latitude, double longitude) {
        String str;
        if (latitude < -90.0d || latitude > 90.0d || longitude < -180.0d || longitude > 180.0d) {
            return " null";
        }
        String lat = String.format(Locale.US, "%.6f", Double.valueOf(latitude));
        String lon = String.format(Locale.US, "%.6f", Double.valueOf(longitude));
        if (this.encrypted != null && !this.encrypted.isEmpty()) {
            String result = " M:" + (((int) latitude) - ((int) this.mLatitude)) + "," + (((int) longitude) - ((int) this.mLongitude)) + "," + (Integer.parseInt(lat.substring(lat.indexOf(".") + 1)) - this.mLatitudeCache) + "," + (Integer.parseInt(lon.substring(lon.indexOf(".") + 1)) - this.mLongitudeCache);
            return result;
        }
        synchronized (this.mLock) {
            byte[] bArr = new byte[0];
            try {
                byte[] data = (lat + "," + lon).getBytes(FORMAT);
                this.encrypted = Base64.getEncoder().encodeToString(encryptByPublicKey(data));
                this.mLatitude = latitude;
                this.mLongitude = longitude;
                this.mLatitudeCache = Integer.parseInt(lat.substring(lat.indexOf(".") + 1));
                this.mLongitudeCache = Integer.parseInt(lon.substring(lon.indexOf(".") + 1));
                if (this.mHandler != null) {
                    this.mHandler.postDelayed(this.runnable, 300000L);
                }
                str = " E:" + this.encrypted;
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
                return " null";
            }
        }
        return str;
    }

    public byte[] decryptByPrivateKey(byte[] encrypted, byte[] privateKey) throws Exception {
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(privateKey);
        KeyFactory kf = KeyFactory.getInstance(ALGORITHM);
        PrivateKey keyPrivate = kf.generatePrivate(keySpec);
        Cipher cp = Cipher.getInstance(TRANSFORMATION);
        cp.init(2, keyPrivate);
        byte[] arr = cp.doFinal(encrypted);
        return arr;
    }

    private void generateRSAKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(ALGORITHM);
        keyPairGenerator.initialize(2048);
        KeyPair keyPair = keyPairGenerator.genKeyPair();
        Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded());
        Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
    }
}
