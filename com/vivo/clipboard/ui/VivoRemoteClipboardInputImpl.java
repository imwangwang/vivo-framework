package com.vivo.clipboard.ui;

import android.content.ClipData;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.ContentInfo;
import android.view.View;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputContentInfo;
import com.android.internal.infra.AndroidFuture;
import com.vivo.common.utils.VLog;
import java.util.function.Supplier;
import vivo.app.clipboard.IVivoRemoteClipboardInput;

/* loaded from: classes.dex */
public class VivoRemoteClipboardInputImpl extends IVivoRemoteClipboardInput.Stub {
    private static final String TAG = "VivoRemoteClipboardInputImpl";
    private InputConnection mInputConnection;
    private final Looper mLooper;
    private View mServedView;
    private final Handler mUI;

    public VivoRemoteClipboardInputImpl(Looper looper, InputConnection ic, View servedView) {
        this.mInputConnection = ic;
        this.mServedView = servedView;
        this.mLooper = looper;
        this.mUI = new Handler(this.mLooper);
    }

    public void deactive() {
        this.mServedView = null;
        dispatch(new Runnable() { // from class: com.vivo.clipboard.ui.VivoRemoteClipboardInputImpl$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$deactive$0();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$deactive$0() {
        try {
            InputConnection ic = getInputConnection();
            if (ic == null) {
                return;
            }
            try {
                ic.closeConnection();
            } catch (AbstractMethodError e) {
            }
        } finally {
            this.mInputConnection = null;
        }
    }

    public boolean sameServedView(View view) {
        VLog.d(TAG, "same served view:" + view + " servedView:" + this.mServedView);
        if (this.mServedView != null && this.mServedView.equals(view)) {
            VLog.d(TAG, "same served view");
            return true;
        }
        return false;
    }

    private void dispatch(Runnable runnable) {
        if (this.mLooper.isCurrentThread()) {
            runnable.run();
        } else {
            this.mUI.post(runnable);
        }
    }

    private <T> void dispatch(final Supplier<T> supplier, final AndroidFuture unTypeFuture) {
        dispatch(new Runnable() { // from class: com.vivo.clipboard.ui.VivoRemoteClipboardInputImpl$$ExternalSyntheticLambda7
            @Override // java.lang.Runnable
            public final void run() {
                VivoRemoteClipboardInputImpl.lambda$dispatch$1(supplier, unTypeFuture);
            }
        });
    }

    static /* synthetic */ void lambda$dispatch$1(Supplier supplier, AndroidFuture future) {
        try {
            future.complete(supplier.get());
        } catch (Throwable throwable) {
            future.completeExceptionally(throwable);
            throw throwable;
        }
    }

    public InputConnection getInputConnection() {
        return this.mInputConnection;
    }

    public void commitText(final CharSequence text, final int newCursorPosition) {
        dispatch(new Runnable() { // from class: com.vivo.clipboard.ui.VivoRemoteClipboardInputImpl$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$commitText$2(text, newCursorPosition);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$commitText$2(CharSequence text, int newCursorPosition) {
        InputConnection ic = getInputConnection();
        if (ic == null) {
            return;
        }
        ic.commitText(text, newCursorPosition);
    }

    public void commitContent(final InputContentInfo inputContentInfo, final int flags, final Bundle opts) {
        dispatch(new Runnable() { // from class: com.vivo.clipboard.ui.VivoRemoteClipboardInputImpl$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$commitContent$3(inputContentInfo, flags, opts);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$commitContent$3(InputContentInfo inputContentInfo, int flags, Bundle opts) {
        InputConnection ic = getInputConnection();
        if (ic == null) {
            return;
        }
        ic.commitContent(inputContentInfo, flags, opts);
    }

    public void commitClipData(final ClipData clipData, int flags) {
        dispatch(new Runnable() { // from class: com.vivo.clipboard.ui.VivoRemoteClipboardInputImpl$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$commitClipData$4(clipData);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$commitClipData$4(ClipData clipData) {
        InputConnection ic = getInputConnection();
        if (ic == null || this.mServedView == null) {
            return;
        }
        ContentInfo payload = new ContentInfo.Builder(clipData, 1).setFlags(0).build();
        if (this.mServedView.getReceiveContentMimeTypes() == null) {
            this.mServedView.onVivoReceiveContent(clipData);
        } else {
            this.mServedView.performReceiveContent(payload);
        }
    }

    public void closeClipboardInput() {
        VLog.d(TAG, "close cllipboard input");
        VivoClipboardInputHelper.getInstance().closeClipboardInput();
    }

    public void getExtractedText(final ExtractedTextRequest req, final int flags, AndroidFuture future) {
        dispatch(new Supplier() { // from class: com.vivo.clipboard.ui.VivoRemoteClipboardInputImpl$$ExternalSyntheticLambda8
            @Override // java.util.function.Supplier
            public final Object get() {
                return this.f$0.lambda$getExtractedText$5(req, flags);
            }
        }, future);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ ExtractedText lambda$getExtractedText$5(ExtractedTextRequest req, int flags) {
        InputConnection ic = getInputConnection();
        if (ic == null) {
            return null;
        }
        return getInputConnection().getExtractedText(req, flags);
    }

    public void setSelection(final int start, final int end) {
        dispatch(new Runnable() { // from class: com.vivo.clipboard.ui.VivoRemoteClipboardInputImpl$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$setSelection$6(start, end);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$setSelection$6(int start, int end) {
        InputConnection ic = getInputConnection();
        if (ic == null) {
            return;
        }
        ic.setSelection(start, end);
    }

    public void performContextMenuAction(final int id) {
        dispatch(new Runnable() { // from class: com.vivo.clipboard.ui.VivoRemoteClipboardInputImpl$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$performContextMenuAction$7(id);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$performContextMenuAction$7(int id) {
        InputConnection ic = getInputConnection();
        if (ic == null) {
            return;
        }
        ic.performContextMenuAction(id);
    }

    public void showClipboardInputAfterVerify() {
        dispatch(new Runnable() { // from class: com.vivo.clipboard.ui.VivoRemoteClipboardInputImpl$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$showClipboardInputAfterVerify$8();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showClipboardInputAfterVerify$8() {
        if (this.mServedView != null) {
            this.mServedView.showClipBoardInput();
        }
    }
}
