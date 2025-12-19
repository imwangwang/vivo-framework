package com.vivo.common.widget;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import com.vivo.common.widget.VivoEditTextLayout;

/* loaded from: classes.dex */
public class VivoEditDeleteBtn extends ImageView implements View.OnClickListener {
    private Context mContext;
    private VivoEditTextLayout.VivoEditTextLayoutControl mVivoEditTextLayoutControl;

    public VivoEditDeleteBtn(Context context) {
        this(context, null);
    }

    public VivoEditDeleteBtn(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public VivoEditDeleteBtn(Context context, AttributeSet attrs, int defStyleAttr) throws Resources.NotFoundException {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    public VivoEditDeleteBtn(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) throws Resources.NotFoundException {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context);
    }

    private void init(Context context) throws Resources.NotFoundException {
        this.mContext = context;
        setShowIcon(false);
        Drawable clearDrawable = getResources().getDrawable(50464448);
        if (clearDrawable != null) {
            clearDrawable.setBounds(0, 0, clearDrawable.getIntrinsicWidth(), clearDrawable.getIntrinsicHeight());
        }
        setImageDrawable(clearDrawable);
        setOnClickListener(this);
        setContentDescription(this.mContext.getString(51249283));
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        if (this.mVivoEditTextLayoutControl != null) {
            this.mVivoEditTextLayoutControl.setClearEditText();
        }
    }

    private void setShowIcon(boolean isShow) {
        setVisibility(isShow ? 0 : 8);
    }

    public void notifyShowIcon(boolean isShow) {
        setShowIcon(isShow);
    }

    public void setCallback(VivoEditTextLayout.VivoEditTextLayoutControl vivoEditTextLayoutControl) {
        this.mVivoEditTextLayoutControl = vivoEditTextLayoutControl;
    }
}
