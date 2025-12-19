package com.vivo.clipboard.ui;

import android.content.Context;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VivoClipboardInputVosFoldDataAdapter extends VivoClipboardInputVosDataAdapter {
    private static final String TAG = "VivoClipboardInputVosFoldDataAdapter";

    public VivoClipboardInputVosFoldDataAdapter(Context context, int userId) {
        super(context, userId);
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInputVosDataAdapter, com.vivo.clipboard.ui.VivoClipboardInputDataAdapter
    protected int getItemHeight() {
        int itemHeight = (int) this.mContext.getResources().getDimension(51118160);
        VLog.d(TAG, "Item  height:" + itemHeight);
        return itemHeight;
    }
}
