package vivo.app.clipboard;

import android.security.keystore.KeyGenParameterSpec;
import android.util.Base64;
import android.util.Log;
import com.vivo.services.cipher.utils.Contants;
import java.io.IOException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.util.Arrays;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/* loaded from: classes.dex */
public class AESUtilesKeyStore {
    private static final String EN_ALGO = "GCM";
    private static final String EN_PADD = "NoPadding";
    private static final String KEYSTORE_ALIAS = "AndroidKeyStore";
    private static final String KEYSTORE_PROVIDER = "AndroidKeyStore";
    private static final String TAG = "AESUtilesKeyStore";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static int ivLEN = 12;

    public static String encrypt(String plain) throws BadPaddingException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, UnrecoverableKeyException, IOException, InvalidKeyException, KeyStoreException, CertificateException, NoSuchProviderException, InvalidAlgorithmParameterException {
        try {
            KeyStore keystore = KeyStore.getInstance("AndroidKeyStore");
            keystore.load(null);
            try {
                if (!keystore.containsAlias("AndroidKeyStore")) {
                    KeyGenerator keyGenerator = KeyGenerator.getInstance("AES", "AndroidKeyStore");
                    KeyGenParameterSpec keyGenParameterSpec = new KeyGenParameterSpec.Builder("AndroidKeyStore", 3).setBlockModes(EN_ALGO).setEncryptionPaddings(EN_PADD).build();
                    keyGenerator.init(keyGenParameterSpec);
                    keyGenerator.generateKey();
                }
                try {
                    Key key = keystore.getKey("AndroidKeyStore", null);
                    SecretKey secretKey = (SecretKey) key;
                    Cipher cipher = Cipher.getInstance(TRANSFORMATION);
                    cipher.init(1, secretKey);
                    byte[] cipherText = cipher.doFinal(plain.getBytes("UTF-8"));
                    byte[] iv = cipher.getIV();
                    byte[] ivAndCipherText = getCombinedArray(iv, cipherText);
                    return Base64.encodeToString(ivAndCipherText, 2);
                } catch (Exception e) {
                    Log.e(TAG, "encrypt error", e);
                    return null;
                }
            } catch (Exception e2) {
                Log.e(TAG, "generate aes keys error", e2);
                return null;
            }
        } catch (Exception e3) {
            Log.e(TAG, "init keystore error", e3);
            return null;
        }
    }

    public static String decrypt(String encoded) throws NoSuchPaddingException, NoSuchAlgorithmException, UnrecoverableKeyException, IOException, InvalidKeyException, KeyStoreException, CertificateException, InvalidAlgorithmParameterException {
        KeyStore keystore = null;
        try {
            keystore = KeyStore.getInstance("AndroidKeyStore");
            keystore.load(null);
        } catch (Exception e) {
            Log.e(TAG, "init keystore error", e);
        }
        try {
            if (!keystore.containsAlias("AndroidKeyStore")) {
                Log.e(TAG, "get key error");
                return null;
            }
            Key key = keystore.getKey("AndroidKeyStore", null);
            SecretKey secretKey = (SecretKey) key;
            byte[] ivAndCipherText = Base64.decode(encoded, 2);
            byte[] iv = Arrays.copyOfRange(ivAndCipherText, 0, ivLEN);
            byte[] cipherText = Arrays.copyOfRange(ivAndCipherText, ivLEN, ivAndCipherText.length);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            GCMParameterSpec spec = new GCMParameterSpec(128, iv);
            cipher.init(2, secretKey, spec);
            String plainText = new String(cipher.doFinal(cipherText), Contants.ENCODE_MODE);
            return plainText;
        } catch (Exception e2) {
            Log.e(TAG, "devrypt error", e2);
            return null;
        }
    }

    private static byte[] getCombinedArray(byte[] one, byte[] two) {
        byte[] combined = new byte[one.length + two.length];
        int i = 0;
        while (i < combined.length) {
            combined[i] = i < one.length ? one[i] : two[i - one.length];
            i++;
        }
        return combined;
    }
}
