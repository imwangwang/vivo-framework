package com.vivo.clipboard.ui;

import android.content.Context;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VivoClipboardInputFosFoldDataAdapter extends VivoClipboardInputDataAdapter {
    private static final String TAG = "VivoClipboardInputFosFoldDataAdapter";

    public VivoClipboardInputFosFoldDataAdapter(Context context, int userId) {
        super(context, userId);
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInputDataAdapter
    protected int getItemLayoutRes(int viewType) {
        switch (viewType) {
        }
        return 50528533;
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInputDataAdapter
    protected int getItemHeight() {
        int itemHeight = (int) this.mContext.getResources().getDimension(51119151);
        VLog.d(TAG, "Item  height:" + itemHeight);
        return itemHeight;
    }
}
