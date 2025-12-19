package com.vivo.burnin;

import android.view.View;

/* loaded from: classes.dex */
public interface IOptimizer {
    void optimize(View view);

    boolean shouldOptimize(View view, int i, int i2, boolean z, String str);
}
