package com.vivo.clipboard;

import android.content.ClipData;
import android.content.Context;
import android.net.Uri;
import android.os.Binder;
import com.vivo.clipboard.IVivoSupClipboard;
import com.vivo.common.utils.VLog;
import java.util.List;

/* loaded from: classes.dex */
public class VivoSupClipboardImpl extends IVivoSupClipboard.Stub {
    private static final String TAG;
    private Context mContext;
    private VivoSupClipboardController mSupClipboardController;

    static {
        TAG = VivoSupClipConstans.DEBUG ? VivoSupClipConstans.TAG : "VivoSupClipboardImpl";
    }

    public VivoSupClipboardImpl(Context context) {
        this.mContext = null;
        this.mContext = context;
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "Vivo sup clip impl mContext:" + this.mContext);
        }
        this.mSupClipboardController = VivoSupClipboardController.getInstance();
        this.mSupClipboardController.setContext(context);
    }

    @Override // com.vivo.clipboard.IVivoSupClipboard
    public void setPrimaryClip(ClipData clipData, int userId, IVivoSupClipboardResult result) {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "setPrimaryClip userId:" + userId);
        }
        long origId = Binder.clearCallingIdentity();
        try {
            try {
                this.mSupClipboardController.addClipData(clipData, userId, result);
            } catch (Exception e) {
                if (VivoSupClipConstans.DEBUG) {
                    VLog.d(TAG, "setPrimaryClip error:" + e.getMessage());
                }
            }
        } finally {
            Binder.restoreCallingIdentity(origId);
        }
    }

    @Override // com.vivo.clipboard.IVivoSupClipboard
    public void showClipboard(int userId) {
        VLog.d(TAG, "showClipboard");
        this.mSupClipboardController.showClipboard(userId);
    }

    @Override // com.vivo.clipboard.IVivoSupClipboard
    public void hideClipboard(int userId) {
        VLog.d(TAG, "hideClipboard");
        this.mSupClipboardController.hideClipboard(userId);
    }

    @Override // com.vivo.clipboard.IVivoSupClipboard
    public void wakeupClipboardRemote(int userId) {
        VLog.d(TAG, "wakeup clipboard remote");
        this.mSupClipboardController.wakeupClipboardRemote(userId);
    }

    @Override // com.vivo.clipboard.IVivoSupClipboard
    public void getBitmapFromUri(Uri uri, int userId, IVivoSupClipboardResult result) {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "getBitmapFromUri userId:" + userId + " uri:" + uri);
        }
        this.mSupClipboardController.loadBitmap(this.mContext, uri, userId, result);
    }

    @Override // com.vivo.clipboard.IVivoSupClipboard
    public void getBitmapFromUris(List<Uri> uris, int userId, IVivoSupClipboardResult result) {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "getBitmapFromUris userId:" + userId);
        }
        this.mSupClipboardController.loadBitmap(this.mContext, uris, userId, result);
    }

    @Override // com.vivo.clipboard.IVivoSupClipboard
    public void loadRemoteClipData(ClipData clipData, int userId, IVivoSupClipboardResult result) {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "loadRemoteClipData userId:" + userId);
        }
        try {
            this.mSupClipboardController.loadRemoteClipData(clipData, userId, result);
        } catch (Exception e) {
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(TAG, "loadRemoteClipData error:" + e.getMessage());
            }
        }
    }

    @Override // com.vivo.clipboard.IVivoSupClipboard
    public void cancelLoadRemotePrimaryClip(int userId) {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "cancelLoadRemotePrimaryClip");
        }
        try {
            this.mSupClipboardController.cancelLoadRemotePrimaryClip(userId);
        } catch (Exception e) {
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(TAG, "cancelLoadRemotePrimaryClip error:" + e.getMessage());
            }
        }
    }
}
