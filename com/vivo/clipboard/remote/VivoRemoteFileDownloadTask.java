package com.vivo.clipboard.remote;

import android.content.Context;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.FileUtils;
import android.util.Log;
import com.vivo.clipboard.remote.VivoRemoteClipData;
import com.vivo.common.utils.VLog;
import java.io.File;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicInteger;

/* loaded from: classes.dex */
public class VivoRemoteFileDownloadTask implements Callable<Boolean> {
    private static final boolean DEBUG = true;
    private static final String TAG = "VivoRemoteFileDownloadTask";
    private VivoRemoteClipData mClipData;
    private Context mContext;
    private IVivoRemoteFileDownloadListener mIVivoRemoteFileDownloadListener;
    private AtomicInteger mSpotCount;
    private double mScanSize = 1024.0d;
    private double mCurSize = 0.0d;
    private double mTotalSize = 0.0d;

    public VivoRemoteFileDownloadTask(Context context, VivoRemoteClipData data, IVivoRemoteFileDownloadListener listener) {
        this.mSpotCount = null;
        this.mClipData = data;
        this.mIVivoRemoteFileDownloadListener = listener;
        this.mContext = context.getApplicationContext();
        this.mSpotCount = new AtomicInteger(0);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    /* JADX WARN: Removed duplicated region for block: B:102:0x0209 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:72:0x0223  */
    /* JADX WARN: Removed duplicated region for block: B:78:0x0233  */
    /* JADX WARN: Removed duplicated region for block: B:80:0x0238  */
    @Override // java.util.concurrent.Callable
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public java.lang.Boolean call() throws java.lang.Exception {
        /*
            Method dump skipped, instructions count: 582
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.clipboard.remote.VivoRemoteFileDownloadTask.call():java.lang.Boolean");
    }

    private void scanFileAndUpdata(final VivoRemoteClipData.RemoteItem remoteItem) {
        MediaScannerConnection.scanFile(this.mContext, new String[]{remoteItem.getDstPath()}, new String[]{"*/*"}, new MediaScannerConnection.OnScanCompletedListener() { // from class: com.vivo.clipboard.remote.VivoRemoteFileDownloadTask.1
            @Override // android.media.MediaScannerConnection.OnScanCompletedListener
            public void onScanCompleted(String path, Uri uri) {
                VivoRemoteFileDownloadTask.this.mSpotCount.decrementAndGet();
                VivoRemoteFileDownloadTask.this.mCurSize += VivoRemoteFileDownloadTask.this.mScanSize;
                VLog.d(VivoRemoteFileDownloadTask.TAG, "on Scan Completed Path: " + path + " Uri:" + uri + " mCurSize:" + VivoRemoteFileDownloadTask.this.mCurSize + " mTotalSize:" + VivoRemoteFileDownloadTask.this.mTotalSize + " mSpotCount:" + VivoRemoteFileDownloadTask.this.mSpotCount.intValue() + " item Size:" + (VivoRemoteFileDownloadTask.this.mClipData.getItems().size() - 1));
                if (uri != null) {
                    remoteItem.setDstUri(uri.toString());
                }
                if (VivoRemoteFileDownloadTask.this.mSpotCount.intValue() == 0 && !Thread.currentThread().isInterrupted()) {
                    VivoRemoteFileDownloadTask.this.mClipData.setDownloadState(true);
                    if (VivoRemoteFileDownloadTask.this.mIVivoRemoteFileDownloadListener != null) {
                        VivoRemoteFileDownloadTask.this.mIVivoRemoteFileDownloadListener.onFileDownLoadSuccess(VivoRemoteFileDownloadTask.this.mClipData);
                    }
                }
            }
        });
    }

    private void gererateUriAndUpdate(VivoRemoteClipData.RemoteItem remoteItem, boolean end) {
        try {
            File dstFile = new File(remoteItem.getDstPath());
            Uri uri = Uri.fromFile(dstFile);
            if (uri != null) {
                remoteItem.setDstUri(uri.toString());
            }
            setFilePermissions(remoteItem.getDstPath());
        } catch (Exception e) {
            Log.d(TAG, "File " + remoteItem.getDstPath() + " to Uri error: " + e.getMessage());
        }
        if (this.mIVivoRemoteFileDownloadListener != null) {
            this.mIVivoRemoteFileDownloadListener.onUpdateProgress(this.mClipData, this.mCurSize, this.mTotalSize);
        }
        if (end && !Thread.currentThread().isInterrupted()) {
            this.mClipData.setDownloadState(true);
            if (this.mIVivoRemoteFileDownloadListener != null) {
                this.mIVivoRemoteFileDownloadListener.onFileDownLoadSuccess(this.mClipData);
            }
        }
    }

    public String getName(String path) {
        int index;
        if (path.contains(VivoRemoteClipConstans.WINDOW_SEPARATOR)) {
            index = path.lastIndexOf(VivoRemoteClipConstans.WINDOW_SEPARATOR);
        } else {
            index = path.lastIndexOf(VivoRemoteClipConstans.UNIX_SEPARATOR);
        }
        if (index < 0) {
            String name = path.substring(0);
            return name;
        }
        String name2 = path.substring(index + 1);
        return name2;
    }

    private static void setFilePermissions(String path) {
        FileUtils.setPermissions(path, 511, -1, -1);
    }
}
