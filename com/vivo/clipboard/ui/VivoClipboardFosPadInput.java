package com.vivo.clipboard.ui;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import com.vivo.clipboard.ui.VivoClipboardInput;

/* loaded from: classes.dex */
public class VivoClipboardFosPadInput extends VivoClipboardFosInput {
    protected static final String TAG = "VivoClipboardFosPadInput";

    public VivoClipboardFosPadInput(Context context, VivoClipboardInput.VivoClipboardInputListener listener) {
        super(context, listener);
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardFosInput, com.vivo.clipboard.ui.VivoClipboardInput
    protected boolean onEvaluateFullscreenMode(EditorInfo editorInfo) {
        return false;
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardFosInput, com.vivo.clipboard.ui.VivoClipboardInput
    protected View onCreateExtractView() {
        return null;
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardFosInput, com.vivo.clipboard.ui.VivoClipboardInput
    public int getImmHeight(int immHeight) {
        if (immHeight > 150) {
            return immHeight;
        }
        return 900;
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardFosInput, com.vivo.clipboard.ui.VivoClipboardInput
    public void initWindowLayoutParams(Window window) {
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardFosInput, com.vivo.clipboard.ui.VivoClipboardInput
    public VivoClipboardInputDataAdapter createInputAdapter(Context context, int userId) {
        return new VivoClipboardInputFosPadDataAdapter(context, userId);
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardFosInput, com.vivo.clipboard.ui.VivoClipboardInput
    protected void onCreateInputView() {
        super.onCreateInputView();
        if (this.mTitleDivider != null) {
            this.mTitleDivider.setBackgroundColor(this.mContext.getColor(50856183));
            ViewGroup.LayoutParams layoutParams = this.mTitleDivider.getLayoutParams();
            float density = this.mContext.getResources().getDisplayMetrics().density;
            layoutParams.height = (int) (density * 0.5d);
            this.mTitleDivider.setLayoutParams(layoutParams);
        }
        if (this.mGridView != null) {
            if (this.mContext.getResources().getConfiguration().orientation == 1) {
                this.mGridView.setNumColumns(4);
                this.mInputDataAdapter.setGridViewColumn(4);
            } else if (this.mContext.getResources().getConfiguration().orientation == 2) {
                this.mGridView.setNumColumns(6);
                this.mInputDataAdapter.setGridViewColumn(6);
            }
        }
    }
}
