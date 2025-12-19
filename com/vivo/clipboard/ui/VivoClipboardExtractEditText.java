package com.vivo.clipboard.ui;

import android.R;
import android.content.Context;
import android.util.AttributeSet;
import android.view.inputmethod.ExtractedText;
import android.widget.EditText;

/* loaded from: classes.dex */
public class VivoClipboardExtractEditText extends EditText {
    private int mSettingExtractedText;
    private VivoClipboardInput mVivoClipboardInput;

    public VivoClipboardExtractEditText(Context context) {
        super(context, null);
    }

    public VivoClipboardExtractEditText(Context context, AttributeSet attrs) {
        super(context, attrs, R.attr.editTextStyle);
    }

    public VivoClipboardExtractEditText(Context context, AttributeSet attrs, int defStyleAttr) {
        this(context, attrs, defStyleAttr, 0);
    }

    public VivoClipboardExtractEditText(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public void setVivoClipboardInput(VivoClipboardInput cinput) {
        this.mVivoClipboardInput = cinput;
    }

    public void startInternalChanges() {
        this.mSettingExtractedText++;
    }

    public void finishInternalChanges() {
        this.mSettingExtractedText--;
    }

    @Override // android.widget.TextView
    public void setExtractedText(ExtractedText text) {
        try {
            this.mSettingExtractedText++;
            super.setExtractedText(text);
        } finally {
            this.mSettingExtractedText--;
        }
    }

    @Override // android.widget.TextView
    protected void onSelectionChanged(int selStart, int selEnd) {
        if (this.mSettingExtractedText == 0 && this.mVivoClipboardInput != null && selStart >= 0 && selEnd >= 0) {
            this.mVivoClipboardInput.onExtractedSelectionChanged(selStart, selEnd);
        }
    }

    @Override // android.widget.EditText, android.widget.TextView
    public boolean onTextContextMenuItem(int id) {
        if (id == 16908319 || id == 16908340) {
            return super.onTextContextMenuItem(id);
        }
        if (this.mVivoClipboardInput != null && this.mVivoClipboardInput.onExtractTextContextMenuItem(id)) {
            if (id == 16908321 || id == 16908322) {
                stopTextActionMode();
                return true;
            }
            return true;
        }
        return super.onTextContextMenuItem(id);
    }

    public boolean isClipboardInputTarget() {
        return true;
    }

    public boolean hasVerticalScrollBar() {
        return computeVerticalScrollRange() > computeVerticalScrollExtent();
    }

    @Override // android.view.View
    public boolean hasWindowFocus() {
        return isEnabled();
    }

    @Override // android.view.View
    public boolean isFocused() {
        return isEnabled();
    }

    @Override // android.view.View
    public boolean hasFocus() {
        return isEnabled();
    }

    public boolean isInExtractedMode() {
        return true;
    }
}
