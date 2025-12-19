package com.vivo.clipboard;

import android.content.ClipData;
import android.os.IBinder;
import java.util.List;

/* loaded from: classes.dex */
public interface VivoSupClipboardCallback {
    default void onResult(List<VivoSupClipData> clipData) {
    }

    default void onProgress(int progress) {
    }

    default void onBitmapResult(IBinder binder) {
    }

    default void onLoadClipDataFailed(int errorCode, String errorMsg) {
    }

    default void onLoadClipDataSuccess(ClipData clipData) {
    }

    default void showProgressDialog(String deviceName, String nickName) {
    }
}
