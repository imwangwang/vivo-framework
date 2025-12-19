package com.vivo.common;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.Button;
import java.util.Locale;

/* loaded from: classes.dex */
public class MarkupView extends LinearView {
    private boolean isCheckLayout;
    private boolean isDeleteLayout;
    private boolean isMarkedLayout;
    private String strCancel;
    private String strDelete;
    private String strOk;
    private String strReverse;
    private String strSelectAll;

    public MarkupView(Context context) {
        this(context, null);
    }

    public MarkupView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.strOk = "Ok";
        this.strDelete = "Delete";
        this.strSelectAll = "SelectAll";
        this.strReverse = "Reverse";
        this.strCancel = "Cancel";
        this.isCheckLayout = false;
        this.isMarkedLayout = false;
        this.isDeleteLayout = false;
        Locale locale = getResources().getConfiguration().locale;
        if (locale != null && locale.getLanguage().equals("zh") && locale.getCountry().equals("CN")) {
            this.strOk = new String(new byte[]{-25, -95, -82, -27, -82, -102});
            this.strDelete = new String(new byte[]{-27, -120, -96, -23, -103, -92});
            this.strSelectAll = new String(new byte[]{-27, -123, -88, -23, -128, -119});
            this.strReverse = new String(new byte[]{-27, -113, -115, -23, -128, -119});
            this.strCancel = new String(new byte[]{-27, -113, -106, -26, -74, -120});
        }
    }

    public void initDeleteLayout() {
        if (this.isDeleteLayout) {
            return;
        }
        removeAllItems();
        addText(this.strDelete);
        this.isDeleteLayout = true;
    }

    public void initCheckLayout() {
        if (this.isCheckLayout) {
            return;
        }
        removeAllItems();
        addText(this.strOk);
        addText(this.strCancel);
        this.isCheckLayout = true;
    }

    public void initMarkedThreeLayout() {
        if (this.isMarkedLayout) {
            return;
        }
        removeAllItems();
        addText(this.strDelete);
        addText(this.strSelectAll);
        addText(this.strCancel);
        this.isMarkedLayout = true;
    }

    public void initMarkedLayout() {
        if (this.isMarkedLayout) {
            return;
        }
        removeAllItems();
        addText(this.strDelete);
        addText(this.strSelectAll);
        addText(this.strReverse);
        addText(this.strCancel);
        this.isMarkedLayout = true;
    }

    public void initMarkedFourLayout() {
        if (this.isMarkedLayout) {
            return;
        }
        removeAllItems();
        addText(this.strDelete);
        addText(this.strSelectAll);
        addText(this.strSelectAll);
        addText(this.strCancel);
        this.isMarkedLayout = true;
    }

    public Button getLeftButton() {
        if (getCurrentItemCount() >= 1) {
            return getCurrentItem(0);
        }
        return null;
    }

    public Button getRightButton() {
        if (getCurrentItemCount() >= 2) {
            return getCurrentItem(-1);
        }
        return null;
    }

    public Button getCenterOneButton() {
        if (getCurrentItemCount() >= 3) {
            return getCurrentItem(1);
        }
        return null;
    }

    public Button getCenterTwoButton() {
        if (getCurrentItemCount() >= 4) {
            return getCurrentItem(2);
        }
        return null;
    }

    public void setLeftButtonText(String leftText) {
        if (leftText != null && getLeftButton() != null) {
            getLeftButton().setText(leftText);
        }
    }

    public void setRightButtonText(String rightText) {
        if (rightText != null && getRightButton() != null) {
            getRightButton().setText(rightText);
        }
    }

    public void recycleLayoutValues() {
        this.isMarkedLayout = false;
        this.isDeleteLayout = false;
        this.isCheckLayout = false;
    }

    private void removeAllItems() {
        while (getCurrentItemCount() > 0) {
            removeItem(0);
        }
    }
}
