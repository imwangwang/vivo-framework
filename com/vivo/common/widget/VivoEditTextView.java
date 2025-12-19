package com.vivo.common.widget;

import android.R;
import android.content.Context;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.view.View;
import android.widget.EditText;
import com.vivo.common.widget.VivoEditTextLayout;
import java.util.Locale;

/* loaded from: classes.dex */
public class VivoEditTextView extends EditText implements View.OnFocusChangeListener, TextWatcher {
    private VivoEditTextLayout.VivoEditTextLayoutControl mVivoEditTextLayoutControl;

    public VivoEditTextView(Context context) {
        this(context, null);
    }

    public VivoEditTextView(Context context, AttributeSet attrs) {
        this(context, attrs, R.attr.editTextStyle);
    }

    public VivoEditTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    public VivoEditTextView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init();
    }

    private void init() {
        setPadding(0, 0, 0, 0);
        setBackground(null);
        setOnFocusChangeListener(this);
        addTextChangedListener(this);
    }

    private void setShowIcon(boolean isShow) {
        if (this.mVivoEditTextLayoutControl != null) {
            this.mVivoEditTextLayoutControl.setShowIcon(isShow);
        }
    }

    @Override // android.view.View.OnFocusChangeListener
    public void onFocusChange(View v, boolean hasFocus) {
        if (hasFocus) {
            setShowIcon(getText().length() > 0);
        } else {
            setShowIcon(false);
        }
    }

    @Override // android.widget.TextView, android.text.TextWatcher
    public void onTextChanged(CharSequence text, int start, int lengthBefore, int lengthAfter) {
        super.onTextChanged(text, start, lengthBefore, lengthAfter);
        setShowIcon(text.length() > 0);
    }

    @Override // android.text.TextWatcher
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
    }

    @Override // android.text.TextWatcher
    public void afterTextChanged(Editable s) {
    }

    private boolean isRtl() {
        return TextUtils.getLayoutDirectionFromLocale(Locale.getDefault()) == 1;
    }

    public void setCallback(VivoEditTextLayout.VivoEditTextLayoutControl vivoEditTextLayoutControl) {
        this.mVivoEditTextLayoutControl = vivoEditTextLayoutControl;
    }

    public void notifyClearEditText() {
        setText("");
    }
}
