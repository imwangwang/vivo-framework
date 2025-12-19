package com.vivo.app;

import android.view.View;
import android.widget.Button;
import android.widget.TextView;

/* loaded from: classes.dex */
public interface IVivoTitle {
    TextView getTitleCenterView();

    Button getTitleLeftButton();

    Button getTitleRightButton();

    void hideTitleLeftButton();

    void hideTitleRightButton();

    void initTitleLeftButton(CharSequence charSequence, int i, View.OnClickListener onClickListener);

    void initTitleRightButton(CharSequence charSequence, int i, View.OnClickListener onClickListener);

    void setOnTitleClickListener();

    void setOnTitleClickListener(View.OnClickListener onClickListener);

    void setOnTitleClickListener(View view);

    void setTitleCenterSubText(CharSequence charSequence);

    void setTitleCenterSubViewVisible(boolean z);

    void setTitleCenterText(CharSequence charSequence);

    void setTitleLeftButtonClickListener(View.OnClickListener onClickListener);

    void setTitleLeftButtonEnable(boolean z);

    void setTitleLeftButtonIcon(int i);

    void setTitleLeftButtonText(CharSequence charSequence);

    void setTitleRightButtonClickListener(View.OnClickListener onClickListener);

    void setTitleRightButtonEnable(boolean z);

    void setTitleRightButtonIcon(int i);

    void setTitleRightButtonText(CharSequence charSequence);

    void showTitleLeftButton();

    void showTitleRightButton();
}
