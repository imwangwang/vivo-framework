package com.vivo.vdragdrop.bean;

import android.view.View;
import java.lang.ref.WeakReference;

/* loaded from: classes.dex */
public class ViewBean {
    private long downViewMillis;
    private WeakReference<View> downViewRef;

    public ViewBean(long downViewMillis, WeakReference<View> downViewRef) {
        this.downViewMillis = downViewMillis;
        this.downViewRef = downViewRef;
    }

    public long getDownViewMillis() {
        return this.downViewMillis;
    }

    public void setDownViewMillis(long downViewMillis) {
        this.downViewMillis = downViewMillis;
    }

    public WeakReference<View> getDownViewRef() {
        return this.downViewRef;
    }

    public void setDownViewRef(WeakReference<View> downViewRef) {
        this.downViewRef = downViewRef;
    }
}
