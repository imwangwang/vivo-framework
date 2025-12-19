package com.vivo.clipboard.remote;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/* loaded from: classes.dex */
public class VivoRemoteFileDownloadManager {
    private static VivoRemoteFileDownloadManager INSTANCE = null;
    private final int MAX_THREAD_COUNT = 4;
    private ExecutorService mExecutorService = Executors.newFixedThreadPool(4);
    private List<Future<Boolean>> mFutureList = new ArrayList();

    private VivoRemoteFileDownloadManager() {
    }

    public static VivoRemoteFileDownloadManager getInstance() {
        if (INSTANCE == null) {
            synchronized (VivoRemoteFileDownloadManager.class) {
                if (INSTANCE == null) {
                    INSTANCE = new VivoRemoteFileDownloadManager();
                }
            }
        }
        return INSTANCE;
    }

    public synchronized void addDownloadTask(VivoRemoteFileDownloadTask downloadTask) {
        Future<Boolean> future = this.mExecutorService.submit(downloadTask);
        if (this.mFutureList != null) {
            this.mFutureList.add(future);
        }
    }

    public synchronized void rmDownloadTask(Future<Boolean> downloadTask) {
        if (this.mFutureList != null) {
            this.mFutureList.remove(downloadTask);
        }
    }

    public synchronized void cancelAllTask() {
        for (Future<Boolean> future : this.mFutureList) {
            if (!future.isDone()) {
                future.cancel(true);
            }
        }
    }
}
