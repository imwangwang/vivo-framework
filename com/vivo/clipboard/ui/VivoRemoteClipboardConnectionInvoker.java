package com.vivo.clipboard.ui;

import android.content.ClipData;
import android.os.Bundle;
import android.os.RemoteException;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputContentInfo;
import com.android.internal.infra.AndroidFuture;
import com.android.internal.inputmethod.CancellationGroup;
import com.android.internal.inputmethod.CompletableFutureUtil;
import com.vivo.common.utils.VLog;
import vivo.app.clipboard.IVivoRemoteClipboardInput;

/* loaded from: classes.dex */
public class VivoRemoteClipboardConnectionInvoker {
    private static final int MAX_WAIT_TIME_MILLIS = 2000;
    private static final String TAG = "VivoRemoteClipboardConnectionInvoker";
    private IVivoRemoteClipboardInput mRemoteConnectionImpl;

    public VivoRemoteClipboardConnectionInvoker(IVivoRemoteClipboardInput remoteConnection) {
        this.mRemoteConnectionImpl = remoteConnection;
    }

    public void setRemoteClipboardInput(IVivoRemoteClipboardInput remote) {
        this.mRemoteConnectionImpl = remote;
    }

    public void commitText(CharSequence text, int newCursorPosition) {
        try {
            this.mRemoteConnectionImpl.commitText(text, newCursorPosition);
        } catch (RemoteException e) {
            VLog.d(TAG, "commit text error:" + e.getMessage());
        }
    }

    public void commitContent(InputContentInfo inputContentInfo, int flags, Bundle opts) {
        try {
            this.mRemoteConnectionImpl.commitContent(inputContentInfo, flags, opts);
        } catch (RemoteException e) {
            VLog.d(TAG, "commit input content error:" + e.getMessage());
        }
    }

    public void commitContent(ClipData ClipData, int flags) {
        try {
            VLog.d("xxx", "commitContent");
            this.mRemoteConnectionImpl.commitClipData(ClipData, flags);
        } catch (RemoteException e) {
            VLog.d(TAG, "commit content error:" + e.getMessage());
        }
    }

    public void closeClipboardInput() {
        VLog.d(TAG, "close cllipboard input");
        try {
            this.mRemoteConnectionImpl.closeClipboardInput();
        } catch (RemoteException e) {
            VLog.d(TAG, "close clipboard input error:" + e.getMessage());
        }
    }

    public ExtractedText getExtractedText(ExtractedTextRequest req, int flags) {
        AndroidFuture<ExtractedText> future = new AndroidFuture<>();
        try {
            this.mRemoteConnectionImpl.getExtractedText(req, flags, future);
        } catch (RemoteException e) {
            future.completeExceptionally(e);
        }
        ExtractedText result = (ExtractedText) CompletableFutureUtil.getResultOrNull(future, TAG, "getExtractedText()", (CancellationGroup) null, 2000L);
        return result;
    }

    public boolean setSelection(int start, int end) {
        try {
            this.mRemoteConnectionImpl.setSelection(start, end);
            return true;
        } catch (RemoteException e) {
            return false;
        }
    }

    public boolean performContextMenuAction(int id) {
        try {
            this.mRemoteConnectionImpl.performContextMenuAction(id);
            return true;
        } catch (RemoteException e) {
            return false;
        }
    }
}
