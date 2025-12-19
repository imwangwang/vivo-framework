package com.vivo.common.widget;

import android.R;
import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;

/* loaded from: classes.dex */
public class VivoEditTextLayout extends LinearLayout {
    private ImageView mClearBtn;
    private Context mContext;
    private EditText mEditText;
    private int mEditTextContentMarginBottom;

    public VivoEditTextLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.mEditTextContentMarginBottom = 3;
        init(context, attrs, defStyleAttr);
    }

    private void init(Context context, AttributeSet attr, int defStyleAttr) {
        this.mContext = context;
        VivoEditTextLayoutControl vivoEditTextLayoutControl = new VivoEditTextLayoutControl();
        setId(51183623);
        setBackground(getResources().getDrawable(50465046));
        LinearLayout.LayoutParams contentLayoutLp = new LinearLayout.LayoutParams(-1, -2);
        contentLayoutLp.gravity = 16;
        contentLayoutLp.setMarginsRelative(0, 0, 0, this.mEditTextContentMarginBottom);
        setLayoutParams(contentLayoutLp);
        LinearLayout.LayoutParams editTextLp = new LinearLayout.LayoutParams(0, -2);
        editTextLp.weight = 1.0f;
        TypedArray a = this.mContext.obtainStyledAttributes(null, new int[]{R.attr.editTextStyle}, defStyleAttr, 0);
        this.mEditText = new VivoEditTextView(context, attr, 0, a.getResourceId(0, 0));
        ((VivoEditTextView) this.mEditText).setCallback(vivoEditTextLayoutControl);
        editTextLp.gravity = 16;
        this.mEditText.setLayoutParams(editTextLp);
        addView(this.mEditText, editTextLp);
        LinearLayout.LayoutParams clearBtnLp = new LinearLayout.LayoutParams(-2, -2);
        this.mClearBtn = new VivoEditDeleteBtn(this.mContext);
        ((VivoEditDeleteBtn) this.mClearBtn).setCallback(vivoEditTextLayoutControl);
        clearBtnLp.gravity = 16;
        addView(this.mClearBtn, clearBtnLp);
    }

    public EditText getEditTextView() {
        return this.mEditText;
    }

    public class VivoEditTextLayoutControl {
        public VivoEditTextLayoutControl() {
        }

        public void setShowIcon(boolean isShow) {
            ((VivoEditDeleteBtn) VivoEditTextLayout.this.mClearBtn).notifyShowIcon(isShow);
        }

        public void setClearEditText() {
            ((VivoEditTextView) VivoEditTextLayout.this.mEditText).notifyClearEditText();
        }
    }
}
