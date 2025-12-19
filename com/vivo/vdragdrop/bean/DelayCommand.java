package com.vivo.vdragdrop.bean;

import android.content.ClipData;
import android.os.Bundle;
import com.vivo.vdragdrop.manager.IDropAnimationCallback;
import com.vivo.vdragdrop.manager.IDropSupportCallback;

/* loaded from: classes.dex */
public class DelayCommand {
    private Bundle bundle;
    private ClipData clipData;
    private IDropAnimationCallback dropAnimationCallback;
    private IDropSupportCallback dropSupportCallback;

    public DelayCommand(Bundle bundle, ClipData clipData, IDropSupportCallback dropSupportCallback, IDropAnimationCallback dropAnimationCallback) {
        this.bundle = bundle;
        this.clipData = clipData;
        this.dropSupportCallback = dropSupportCallback;
        this.dropAnimationCallback = dropAnimationCallback;
    }

    public Bundle getBundle() {
        return this.bundle;
    }

    public void setBundle(Bundle bundle) {
        this.bundle = bundle;
    }

    public ClipData getClipData() {
        return this.clipData;
    }

    public void setClipData(ClipData clipData) {
        this.clipData = clipData;
    }

    public IDropSupportCallback getDropSupportCallback() {
        return this.dropSupportCallback;
    }

    public void setDropSupportCallback(IDropSupportCallback dropSupportCallback) {
        this.dropSupportCallback = dropSupportCallback;
    }

    public IDropAnimationCallback getDropAnimationCallback() {
        return this.dropAnimationCallback;
    }

    public void setDropAnimationCallback(IDropAnimationCallback dropAnimationCallback) {
        this.dropAnimationCallback = dropAnimationCallback;
    }
}
