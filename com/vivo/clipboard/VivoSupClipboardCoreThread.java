package com.vivo.clipboard;

import com.vivo.common.utils.VLog;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/* loaded from: classes.dex */
public class VivoSupClipboardCoreThread {
    private static final int MAX_THREADS = 2;
    private static final String TAG;
    private static ExecutorService mExecutor;
    private static final int mThreads;

    static {
        TAG = VivoSupClipConstans.DEBUG ? VivoSupClipConstans.TAG : "VivoSupClipboardCoreThread";
        mThreads = 2 >= Runtime.getRuntime().availableProcessors() ? Runtime.getRuntime().availableProcessors() : 2;
    }

    private VivoSupClipboardCoreThread() {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "VivoSupClipboardCoreThread threads: " + mThreads);
        }
        mExecutor = Executors.newFixedThreadPool(mThreads, new ThreadFactory() { // from class: com.vivo.clipboard.VivoSupClipboardCoreThread.1
            private final AtomicInteger mCount = new AtomicInteger(1);

            @Override // java.util.concurrent.ThreadFactory
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "SupClipboardCore - " + this.mCount.getAndIncrement());
                if (t.getPriority() != 10) {
                    t.setPriority(10);
                }
                return t;
            }
        });
    }

    public void submit(Runnable r) {
        mExecutor.execute(r);
    }

    public <V> Future<V> submit(Callable<V> c) {
        return mExecutor.submit(c);
    }

    public static VivoSupClipboardCoreThread getInstance() {
        return Holder.INSTANCE;
    }

    private static class Holder {
        private static final VivoSupClipboardCoreThread INSTANCE = new VivoSupClipboardCoreThread();

        private Holder() {
        }
    }
}
