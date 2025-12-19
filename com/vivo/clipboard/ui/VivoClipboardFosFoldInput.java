package com.vivo.clipboard.ui;

import android.content.Context;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import com.vivo.clipboard.ui.VivoClipboardInput;

/* loaded from: classes.dex */
public class VivoClipboardFosFoldInput extends VivoClipboardFosInput {
    protected static final String TAG = "VivoClipboardFosFoldInput";

    public VivoClipboardFosFoldInput(Context context, VivoClipboardInput.VivoClipboardInputListener listener) {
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
    public void initWindowLayoutParams(Window window) {
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardFosInput, com.vivo.clipboard.ui.VivoClipboardInput
    public VivoClipboardInputDataAdapter createInputAdapter(Context context, int userId) {
        return new VivoClipboardInputFosFoldDataAdapter(context, userId);
    }
}
