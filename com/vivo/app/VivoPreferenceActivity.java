package com.vivo.app;

import android.R;
import android.preference.PreferenceActivity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

/* loaded from: classes.dex */
public class VivoPreferenceActivity extends PreferenceActivity implements IVivoTitle {
    private VivoTitleImpl mVivoTitleImpl = new VivoTitleImpl(this);

    @Override // android.app.Activity
    public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);
        initViews();
    }

    @Override // android.app.Activity
    public void setContentView(View view, ViewGroup.LayoutParams params) {
        super.setContentView(view, params);
        initViews();
    }

    private void initViews() {
        this.mVivoTitleImpl.init(null);
        CharSequence title = super.getTitle();
        if (title != null) {
            this.mVivoTitleImpl.setTitleCenterText(title);
        }
        View listView = findViewById(R.id.list);
        if (listView != null) {
            listView.setPadding(0, 0, 0, 0);
        }
    }

    @Override // android.app.ListActivity
    public ListView getListView() {
        ListView listview = super.getListView();
        setOnTitleClickListener(listview);
        return listview;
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
}
