package com.vivo.vdragdrop.util;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;

/* loaded from: classes.dex */
public class HeavyWorkerThread {
    private static final Handler sWorker;
    private static final HandlerThread sWorkerThread = new HandlerThread("support-thread");

    static {
        sWorkerThread.start();
        sWorker = new Handler(sWorkerThread.getLooper());
    }

    public Looper getLooper() {
        return sWorkerThread.getLooper();
    }

    private HeavyWorkerThread() {
    }

    public Handler getHandler() {
        return sWorker;
    }

    public static HeavyWorkerThread getInstance() {
        return InstanceHolder.instance;
    }

    public void runThread(Runnable run) {
        sWorker.post(run);
    }

    public void runThreadDelay(Runnable run, long time) {
        sWorker.postDelayed(run, time);
    }

    public void runOnMainThread(Runnable runnable) {
        Handler handler = new Handler(Looper.getMainLooper());
        handler.post(runnable);
    }

    public void runOnMainThreadDelay(Runnable runnable, long time) {
        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(runnable, time);
    }

    private static class InstanceHolder {
        private static final HeavyWorkerThread instance = new HeavyWorkerThread();

        private InstanceHolder() {
        }
    }
}
