package com.vivo.vspa;

import android.app.ActivityManager;
import android.app.ActivityThread;
import android.app.AppAsyncBinderImpl;
import android.app.IVivoAppAysncBinder;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;
import android.util.Log;
import android.view.Choreographer;
import com.vivo.common.utils.VLog;
import com.vivo.statistics.sdk.ArgPack;
import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.CompletableFuture;

/* loaded from: classes.dex */
public class AppThreadCmd {
    public static final int DUMP_BACK_TRACE = 1;
    public static final int DUMP_HEAP = 2;
    private static final int DUMP_HEAP_TIME_OUT = 60000;
    public static final int DUMP_PROC_NODE = 0;
    public static final int FREEZE_ALLOWED = 0;
    public static final int FREEZE_NOT_ALLOWED = 1;
    public static final int HEAP_ALLOCATE = 5;
    private static final String OWNER_NAME = "com.vivo.sps:rms";
    private static final String TAG = "AppThreadCmd";
    public static final int THROW_OOM = 4;
    public static final int TRANSACTION_EXECUTE = 201908;
    public static final int TRIM_MEMORY = 3;
    public static boolean sDumpHeap = false;

    private static native boolean dumpHeapNative(String str);

    public static boolean trimMemory(final ActivityThread thread, final int level) {
        Runnable r = new Runnable() { // from class: com.vivo.vspa.AppThreadCmd.1
            @Override // java.lang.Runnable
            public void run() throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
                try {
                    Method trimMemory = ActivityThread.class.getDeclaredMethod("handleTrimMemory", Integer.TYPE);
                    trimMemory.setAccessible(true);
                    trimMemory.invoke(thread, Integer.valueOf(level));
                } catch (Exception e) {
                }
            }
        };
        Choreographer choreographer = Choreographer.getMainThreadInstance();
        if (choreographer != null) {
            choreographer.postCallback(4, r, null);
            return true;
        }
        return false;
    }

    public static boolean dumpHeap(boolean runGc, String path, IBinder iBinder, int uid, String packageName) {
        if (sDumpHeap) {
            onTransactionDone(uid, packageName, iBinder, false);
            return false;
        }
        if (runGc) {
            System.gc();
            System.runFinalization();
            System.gc();
        }
        File file = new File(path);
        if (!file.exists() || !file.canWrite()) {
            onTransactionDone(uid, packageName, iBinder, false);
            return false;
        }
        boolean result = false;
        try {
            try {
                sDumpHeap = true;
                result = doDumpHeap(uid, packageName, path, iBinder);
            } catch (Exception e) {
                VLog.w(TAG, "Managed heap dump failed on path " + path + " -- can the process access this path?");
            }
            return result;
        } finally {
            sDumpHeap = false;
        }
    }

    public static void onTransactionDone(int uid, String packageName, IBinder iBinder, boolean result) {
        try {
            if (iBinder == null) {
                VLog.d(TAG, "iBinder is null.");
            } else {
                IVivoAppAysncBinder appAsyncBinder = AppAsyncBinderImpl.asInterface(iBinder);
                if (appAsyncBinder != null) {
                    Bundle bundle = new Bundle();
                    bundle.putBoolean("result", result);
                    appAsyncBinder.onTransactionDone(OWNER_NAME, 0, 0, bundle);
                }
            }
            ActivityManager.getService().setRmsDumpState(0, uid, packageName);
        } catch (RemoteException e) {
            VLog.w(TAG, "onTransactionDone " + e);
        }
    }

    private static boolean doDumpHeap(final int uid, final String packageName, final String path, final IBinder iBinder) {
        if (iBinder == null) {
            boolean result = dumpHeapNative(path);
            onTransactionDone(uid, packageName, iBinder, result);
            return result;
        }
        new Thread(new Runnable() { // from class: com.vivo.vspa.AppThreadCmd$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                AppThreadCmd.lambda$doDumpHeap$0(path, uid, packageName, iBinder);
            }
        }).start();
        return true;
    }

    static /* synthetic */ void lambda$doDumpHeap$0(String path, int uid, String packageName, IBinder iBinder) {
        boolean result = dumpHeapNative(path);
        onTransactionDone(uid, packageName, iBinder, result);
    }

    public static boolean throwOom(final String msg) {
        Handler mH = Handler.getMain();
        if (mH != null) {
            mH.post(new Runnable() { // from class: com.vivo.vspa.AppThreadCmd.2
                @Override // java.lang.Runnable
                public void run() {
                    Log.e("ccs2", "throw oom");
                    throw new RuntimeException(msg);
                }
            });
            return true;
        }
        return false;
    }

    public static void getHeapAllocatedAndCapacity(final IBinder iBinder) {
        if (iBinder != null) {
            CompletableFuture.runAsync(new Runnable() { // from class: com.vivo.vspa.AppThreadCmd$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    AppThreadCmd.lambda$getHeapAllocatedAndCapacity$1(iBinder);
                }
            });
        }
    }

    static /* synthetic */ void lambda$getHeapAllocatedAndCapacity$1(IBinder iBinder) {
        try {
            Runtime runtime = Runtime.getRuntime();
            int allocated = (int) ((runtime.totalMemory() - runtime.freeMemory()) / 1024);
            int maxMemory = (int) (runtime.maxMemory() / 1024);
            long ret = (allocated << 32) | (maxMemory & 4294967295L);
            IVivoAppAysncBinder appAsyncBinder = AppAsyncBinderImpl.asInterface(iBinder);
            if (appAsyncBinder != null) {
                Bundle bundle = new Bundle();
                bundle.putLong("heap", ret);
                appAsyncBinder.onTransactionDone(OWNER_NAME, 0, 0, bundle);
            }
        } catch (RemoteException e) {
            VLog.e(TAG, "onTransactionDone ", e);
        }
    }

    public static ArgPack execute(ActivityThread thread, int cmd, ArgPack argPack, int uid, String packageName) {
        switch (cmd) {
            case 2:
                if (argPack.size() >= 3) {
                    IBinder iBinder = (IBinder) argPack.get(2);
                    return new ArgPack(Boolean.valueOf(dumpHeap(((Boolean) argPack.get(0)).booleanValue(), (String) argPack.get(1), iBinder, uid, packageName)));
                }
                return new ArgPack(Boolean.valueOf(dumpHeap(((Boolean) argPack.get(0)).booleanValue(), (String) argPack.get(1), null, uid, packageName)));
            case 3:
                return new ArgPack(Boolean.valueOf(trimMemory(thread, ((Integer) argPack.get(0)).intValue())));
            case 4:
                return new ArgPack(Boolean.valueOf(throwOom((String) argPack.get(0))));
            case 5:
                if (argPack.size() >= 1) {
                    getHeapAllocatedAndCapacity((IBinder) argPack.get(0));
                }
            default:
                return null;
        }
    }

    public static void execute(ActivityThread thread, Parcel data, Parcel reply) {
        ArgPack argPack;
        int cmd = data.readInt();
        int uid = data.readInt();
        String packageName = data.readString();
        ArgPack args = ArgPack.CREATOR.createFromParcel(data);
        try {
            try {
                result = execute(thread, cmd, args, uid, packageName);
            } catch (Exception e) {
                VLog.w(TAG, "execute failed " + e);
                if (0 == 0) {
                    argPack = new ArgPack(new Object[0]);
                }
            }
            if (result == null) {
                argPack = new ArgPack(new Object[0]);
                result = argPack;
            }
            result.writeToParcel(reply, 0);
        } catch (Throwable th) {
            result = 0 == 0 ? new ArgPack(new Object[0]) : null;
            result.writeToParcel(reply, 0);
            throw th;
        }
    }
}
