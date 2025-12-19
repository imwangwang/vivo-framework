package com.vivo.frameworkui.vigourdialog;

import android.view.KeyEvent;
import android.view.WindowManager;
import com.vivo.frameworkui.vigourdialog.IDialogCallback;

/* loaded from: classes.dex */
public abstract class VivoDialogCallbackDefault extends IDialogCallback.Stub {
    private static final String TAG = "VivoDialogCallbackDefault";

    public abstract void onNegativeButtonClicked();

    public abstract void onPositiveButtonClicked();

    @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
    public void onNeutralButtonClicked() {
    }

    @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
    public void onCheckBoxCheckedChange(boolean isChecked) {
    }

    @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
    public void onItemClicked(int pos) {
    }

    @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
    public void onSingleChoiceItemClicked(int pos) {
    }

    @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
    public void onMultiChoiceItemClicked(int pos, boolean isChecked) {
    }

    @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
    public void onCancel() {
    }

    @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
    public void onShow() {
    }

    @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
    public void onDismiss() {
    }

    @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
    public boolean onKey(int keyCode, KeyEvent event) {
        return false;
    }

    public void onResult(String res) {
    }

    public WindowManager.LayoutParams modifyWindowParams(WindowManager.LayoutParams attributes) {
        return attributes;
    }
}
