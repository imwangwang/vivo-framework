package com.vivo.app;

import android.R;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import com.vivo.common.BbkTitleView;

/* loaded from: classes.dex */
public class VivoBaseActivity extends SavePowerActivity implements IVivoTitle {
    private BbkTitleView mBbkTitleView;
    private FrameLayout mContentLayout;
    private LayoutInflater mLayoutInflater;
    private VivoTitleImpl mVivoTitleImpl = new VivoTitleImpl(this);

    public boolean useVivoCommonTitle() {
        return true;
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        if (useVivoCommonTitle()) {
            requestWindowFeature(1);
            this.mLayoutInflater = LayoutInflater.from(this);
            ViewGroup rootView = (ViewGroup) this.mLayoutInflater.inflate(50528484, (ViewGroup) null);
            super.setContentView(rootView, new ViewGroup.LayoutParams(-1, -1));
            initViews(rootView);
        }
        super.onCreate(savedInstanceState);
    }

    private void initViews(View view) {
        this.mContentLayout = (FrameLayout) view.findViewById(R.id.content);
        this.mVivoTitleImpl.init(view);
        this.mBbkTitleView = (BbkTitleView) view.findViewById(51183648);
        CharSequence title = super.getTitle();
        if (title != null) {
            this.mVivoTitleImpl.setTitleCenterText(title);
        }
    }

    @Override // android.app.Activity
    public void setContentView(View view, ViewGroup.LayoutParams params) {
        if (useVivoCommonTitle() && this.mContentLayout != null) {
            this.mContentLayout.addView(view, params);
        } else {
            super.setContentView(view, params);
        }
    }

    @Override // android.app.Activity
    public void setContentView(int layoutResID) {
        if (useVivoCommonTitle() && this.mContentLayout != null) {
            this.mLayoutInflater.inflate(layoutResID, this.mContentLayout);
        } else {
            super.setContentView(layoutResID);
        }
    }

    @Override // android.app.Activity
    public void setTitle(CharSequence title) {
        this.mVivoTitleImpl.setTitle(title);
        super.setTitle(title);
    }

    @Override // com.vivo.app.IVivoTitle
    public Button getTitleLeftButton() {
        return this.mVivoTitleImpl.getTitleLeftButton();
    }

    @Override // com.vivo.app.IVivoTitle
    public Button getTitleRightButton() {
        return this.mVivoTitleImpl.getTitleRightButton();
    }

    @Override // com.vivo.app.IVivoTitle
    public void initTitleLeftButton(CharSequence leftText, int drawableId, View.OnClickListener listener) {
        this.mVivoTitleImpl.initTitleLeftButton(leftText, drawableId, listener);
    }

    @Override // com.vivo.app.IVivoTitle
    public void initTitleRightButton(CharSequence leftText, int drawableId, View.OnClickListener listener) {
        this.mVivoTitleImpl.initTitleRightButton(leftText, drawableId, listener);
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleLeftButtonEnable(boolean enable) {
        this.mVivoTitleImpl.setTitleLeftButtonEnable(enable);
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleRightButtonEnable(boolean enable) {
        this.mVivoTitleImpl.setTitleRightButtonEnable(enable);
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleLeftButtonText(CharSequence text) {
        this.mVivoTitleImpl.setTitleLeftButtonText(text);
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleRightButtonText(CharSequence text) {
        this.mVivoTitleImpl.setTitleRightButtonText(text);
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleLeftButtonIcon(int drawableId) {
        this.mVivoTitleImpl.setTitleLeftButtonIcon(drawableId);
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleRightButtonIcon(int drawableId) {
        this.mVivoTitleImpl.setTitleRightButtonIcon(drawableId);
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleLeftButtonClickListener(View.OnClickListener listener) {
        this.mVivoTitleImpl.setTitleLeftButtonClickListener(listener);
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleRightButtonClickListener(View.OnClickListener listener) {
        this.mVivoTitleImpl.setTitleRightButtonClickListener(listener);
    }

    @Override // com.vivo.app.IVivoTitle
    public void showTitleLeftButton() {
        this.mVivoTitleImpl.showTitleLeftButton();
    }

    @Override // com.vivo.app.IVivoTitle
    public void showTitleRightButton() {
        this.mVivoTitleImpl.showTitleRightButton();
    }

    @Override // com.vivo.app.IVivoTitle
    public void hideTitleLeftButton() {
        this.mVivoTitleImpl.hideTitleLeftButton();
    }

    @Override // com.vivo.app.IVivoTitle
    public void hideTitleRightButton() {
        this.mVivoTitleImpl.hideTitleRightButton();
    }

    @Override // com.vivo.app.IVivoTitle
    public TextView getTitleCenterView() {
        return this.mVivoTitleImpl.getTitleCenterView();
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleCenterText(CharSequence text) {
        this.mVivoTitleImpl.setTitleCenterText(text);
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleCenterSubText(CharSequence text) {
        this.mVivoTitleImpl.setTitleCenterSubText(text);
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleCenterSubViewVisible(boolean visible) {
        this.mVivoTitleImpl.setTitleCenterSubViewVisible(visible);
    }

    @Override // com.vivo.app.IVivoTitle
    public void setOnTitleClickListener(View.OnClickListener listener) {
        this.mVivoTitleImpl.setOnTitleClickListener(listener);
    }

    @Override // com.vivo.app.IVivoTitle
    public void setOnTitleClickListener(View view) {
        this.mVivoTitleImpl.setOnTitleClickListener(view);
    }

    @Override // com.vivo.app.IVivoTitle
    public void setOnTitleClickListener() {
        this.mVivoTitleImpl.setOnTitleClickListener();
    }

    protected void showDivider(boolean show) {
        this.mVivoTitleImpl.showDivider(show);
    }

    public void hideBbkTitleView() {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.setVisibility(8);
        }
    }
}
