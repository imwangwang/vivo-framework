package com.vivo.services.secp;

import android.content.pm.PackageManager;
import android.os.RemoteException;
import android.util.Log;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;

/* loaded from: classes.dex */
public class VLog {
    public static void v(String tag, String msg) {
        Log.v(tag, msg);
    }

    public static void d(String tag, String msg) {
        Log.d(tag, msg);
    }

    public static void i(String tag, String msg) {
        Log.i(tag, msg);
    }

    public static void w(String tag, String msg) {
        Log.w(tag, msg);
    }

    public static void e(String tag, String msg) {
        Log.e(tag, msg);
    }

    public static void e(String tag, String msg, PackageManager.NameNotFoundException e) {
        Log.e(tag, msg, e);
    }

    public static void e(String tag, String msg, CertificateException e) {
        Log.e(tag, msg, e);
    }

    public static void e(String tag, String msg, RemoteException e) {
        Log.e(tag, msg, e);
    }

    public static void e(String tag, String msg, NoSuchAlgorithmException e) {
        Log.e(tag, msg, e);
    }

    public static void e(String tag, String msg, Exception e) {
        Log.e(tag, msg, e);
    }
}
