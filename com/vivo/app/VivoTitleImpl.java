package com.vivo.app;

import android.app.Activity;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import com.vivo.common.BbkTitleView;

/* loaded from: classes.dex */
final class VivoTitleImpl implements IVivoTitle {
    private Activity mActivity;
    private BbkTitleView mBbkTitleView;
    private View.OnClickListener mDefaultLeftButtonClickListener = new View.OnClickListener() { // from class: com.vivo.app.VivoTitleImpl.1
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            if (VivoTitleImpl.this.mActivity != null) {
                VivoTitleImpl.this.mActivity.finish();
            }
        }
    };

    public VivoTitleImpl(Activity activity) {
        this.mActivity = activity;
    }

    public void init(View rootView) {
        if (rootView != null) {
            this.mBbkTitleView = (BbkTitleView) rootView.findViewById(51183648);
        } else {
            this.mBbkTitleView = (BbkTitleView) this.mActivity.findViewById(51183648);
        }
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.setLeftButtonClickListener(this.mDefaultLeftButtonClickListener);
        }
    }

    public void setTitle(CharSequence title) {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.setCenterText(title);
        }
    }

    @Override // com.vivo.app.IVivoTitle
    public Button getTitleLeftButton() {
        if (this.mBbkTitleView == null) {
            return null;
        }
        return this.mBbkTitleView.getLeftButton();
    }

    @Override // com.vivo.app.IVivoTitle
    public Button getTitleRightButton() {
        if (this.mBbkTitleView == null) {
            return null;
        }
        return this.mBbkTitleView.getRightButton();
    }

    @Override // com.vivo.app.IVivoTitle
    public void initTitleLeftButton(CharSequence leftText, int drawableId, View.OnClickListener listener) {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.initLeftButton(leftText, drawableId, listener);
        }
    }

    @Override // com.vivo.app.IVivoTitle
    public void initTitleRightButton(CharSequence leftText, int drawableId, View.OnClickListener listener) {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.initRightButton(leftText, drawableId, listener);
        }
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleLeftButtonEnable(boolean enable) {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.setLeftButtonEnable(enable);
        }
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleRightButtonEnable(boolean enable) {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.setRightButtonEnable(enable);
        }
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleLeftButtonText(CharSequence text) {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.setLeftButtonText(text);
        }
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleRightButtonText(CharSequence text) {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.setRightButtonText(text);
        }
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleLeftButtonIcon(int drawableId) {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.setLeftButtonIcon(drawableId);
        }
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleRightButtonIcon(int drawableId) {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.setRightButtonIcon(drawableId);
        }
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleLeftButtonClickListener(View.OnClickListener listener) {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.setLeftButtonClickListener(listener);
        }
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleRightButtonClickListener(View.OnClickListener listener) {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.setRightButtonClickListener(listener);
        }
    }

    @Override // com.vivo.app.IVivoTitle
    public void showTitleLeftButton() {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.showLeftButton();
        }
    }

    @Override // com.vivo.app.IVivoTitle
    public void showTitleRightButton() {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.showRightButton();
        }
    }

    @Override // com.vivo.app.IVivoTitle
    public void hideTitleLeftButton() {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.hideLeftButton();
        }
    }

    @Override // com.vivo.app.IVivoTitle
    public void hideTitleRightButton() {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.hideRightButton();
        }
    }

    @Override // com.vivo.app.IVivoTitle
    public TextView getTitleCenterView() {
        if (this.mBbkTitleView == null) {
            return null;
        }
        return this.mBbkTitleView.getCenterView();
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleCenterText(CharSequence text) {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.setCenterText(text);
        }
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleCenterSubText(CharSequence text) {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.setCenterSubText(text);
        }
    }

    @Override // com.vivo.app.IVivoTitle
    public void setTitleCenterSubViewVisible(boolean visible) {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.setCenterSubViewVisible(visible);
        }
    }

    @Override // com.vivo.app.IVivoTitle
    public void setOnTitleClickListener(View.OnClickListener listener) {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.setOnTitleClickListener(listener);
        }
    }

    @Override // com.vivo.app.IVivoTitle
    public void setOnTitleClickListener(View view) {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.setOnTitleClickListener(view);
        }
    }

    @Override // com.vivo.app.IVivoTitle
    public void setOnTitleClickListener() {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.setOnTitleClickListener();
        }
    }

    protected void showDivider(boolean show) {
        if (this.mBbkTitleView != null) {
            this.mBbkTitleView.showDivider(show);
        }
    }
}
