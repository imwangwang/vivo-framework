package com.vivo.clipboard.ui;

import android.content.Context;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import com.vivo.clipboard.ui.VivoClipboardInput;

/* loaded from: classes.dex */
public class VivoClipboardVosFoldInput extends VivoClipboardVosInput {
    protected static final String TAG = "VivoClipboardVosFoldInput";

    public VivoClipboardVosFoldInput(Context context, VivoClipboardInput.VivoClipboardInputListener listener) {
        super(context, listener);
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardVosInput, com.vivo.clipboard.ui.VivoClipboardInput
    protected boolean onEvaluateFullscreenMode(EditorInfo editorInfo) {
        return false;
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardVosInput, com.vivo.clipboard.ui.VivoClipboardInput
    protected View onCreateExtractView() {
        return null;
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    public void initWindowLayoutParams(Window window) {
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardVosInput, com.vivo.clipboard.ui.VivoClipboardInput
    public VivoClipboardInputDataAdapter createInputAdapter(Context context, int userId) {
        return new VivoClipboardInputVosFoldDataAdapter(context, userId);
    }
}
