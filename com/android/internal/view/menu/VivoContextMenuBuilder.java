package com.android.internal.view.menu;

import android.content.Context;
import android.os.IBinder;
import android.view.View;

/* loaded from: classes.dex */
public class VivoContextMenuBuilder extends ContextMenuBuilder {
    public VivoContextMenuBuilder(Context context) {
        super(context);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public MenuDialogHelper showDialog(View originalView, IBinder token) {
        if (originalView != null) {
            originalView.createContextMenu(this);
        }
        if (getVisibleItems().size() > 0) {
            VivoContextMenuDialogHelper helper = new VivoContextMenuDialogHelper(this);
            helper.show();
            return helper;
        }
        return null;
    }
}
