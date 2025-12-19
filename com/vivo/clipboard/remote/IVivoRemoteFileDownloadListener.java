package com.vivo.clipboard.remote;

/* loaded from: classes.dex */
public interface IVivoRemoteFileDownloadListener {
    void onFileDownLoadSuccess(VivoRemoteClipData vivoRemoteClipData);

    void onFileDownloadFailed(VivoRemoteClipData vivoRemoteClipData, int i, String str);

    void onUpdateProgress(VivoRemoteClipData vivoRemoteClipData, double d, double d2);
}
