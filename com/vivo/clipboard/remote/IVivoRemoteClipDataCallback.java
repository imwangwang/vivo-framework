package com.vivo.clipboard.remote;

import android.content.ClipData;

/* loaded from: classes.dex */
public interface IVivoRemoteClipDataCallback {
    public static final int CLIP_ERROR_CANCEL = -1;
    public static final int CLIP_ERROR_CONNECT_TIMEOUT = -5;
    public static final String CLIP_ERROR_MSG_CANCEL = "Paste Canceled";
    public static final String CLIP_ERROR_MSG_CONNECT_TIMEOUT = "Connect Timeout";
    public static final String CLIP_ERROR_MSG_NO_DATA = "Data Empty";
    public static final String CLIP_ERROR_MSG_PERMISSION = "Permission Error";
    public static final String CLIP_ERROR_MSG_TRANSPORT = "Transport Error";
    public static final String CLIP_ERROR_MSG_UNKNOWN = "Unknown Error";
    public static final int CLIP_ERROR_NO_DATA = -2;
    public static final int CLIP_ERROR_PERMISSION = -4;
    public static final int CLIP_ERROR_TRANSPORT = -3;
    public static final int CLIP_ERROR_UNKNOWN = -100;

    void onClipDataFailed(int i, String str);

    void onClipDataSuccess(ClipData clipData);
}
