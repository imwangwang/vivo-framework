package com.vivo.daemonService.vivoSoter;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/* loaded from: classes.dex */
public class SyncJob {
    private static final String TAG = "MicroMsg.SyncJob";
    private static Handler mMainLooperHandler = null;
    private CountDownLatch countDownWait = null;

    public void countDown() {
        if (this.countDownWait != null) {
            this.countDownWait.countDown();
            this.countDownWait = null;
        }
    }

    public void doAsSyncJob(long blockTime, Runnable r) throws InterruptedException {
        Log.i(TAG, "doAsSyncJob");
        if (this.countDownWait == null) {
            this.countDownWait = new CountDownLatch(1);
        }
        if (r == null) {
            return;
        }
        postToMainThread(r);
        Log.i(TAG, "doAsSyncJob postToMainThread");
        if (this.countDownWait != null) {
            try {
                this.countDownWait.await(blockTime, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Log.w(TAG, e.getMessage());
            }
        }
    }

    private static void postToMainThread(Runnable run) {
        if (run == null) {
            return;
        }
        if (mMainLooperHandler == null) {
            mMainLooperHandler = new Handler(Looper.getMainLooper());
        }
        mMainLooperHandler.post(run);
    }
}
