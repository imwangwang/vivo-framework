package com.android.internal.view.menu;

import android.R;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.internal.view.menu.MenuBuilder;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VivoIconMenuView extends LinearLayout implements MenuBuilder.ItemInvoker, MenuView {
    private final boolean DEBUG;
    private final String TAG;
    private int mMaxItems;
    private MenuBuilder mMenu;
    private int mNumActualItemsShown;

    public VivoIconMenuView(Context context) {
        this(context, null);
    }

    public VivoIconMenuView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.TAG = "VivoIconMenuView";
        this.DEBUG = true;
        this.mMaxItems = 9;
    }

    public void initialize(MenuBuilder menu) {
        this.mMenu = menu;
        setTitle(menu);
        VLog.d("VivoIconMenuView", "initialize new VivoIconMenuView");
    }

    private void setTitle(MenuBuilder menu) {
        View headerView = findViewById(51183799);
        if (menu.getHeaderView() == null) {
            boolean showHeader = false;
            TextView titleView = (TextView) headerView.findViewById(51184017);
            ImageView iconView = (ImageView) headerView.findViewById(51183809);
            Drawable icon = menu.getHeaderIcon();
            if (icon != null && iconView != null) {
                iconView.setVisibility(0);
                iconView.setImageDrawable(icon);
                showHeader = true;
                VLog.d("VivoIconMenuView", "setTitle icon");
            }
            CharSequence titleStr = menu.getHeaderTitle();
            if (titleStr != null && titleView != null) {
                titleView.setVisibility(0);
                titleView.setText(titleStr);
                if (showHeader) {
                    int padding = menu.getHeaderIcon().getIntrinsicWidth();
                    titleView.setPaddingRelative(padding, 0, padding, 0);
                }
                showHeader = true;
                VLog.d("VivoIconMenuView", "setTitle [ " + ((Object) titleStr) + " ]");
            }
            if (showHeader) {
                headerView.setVisibility(0);
                return;
            }
            return;
        }
        headerView.setVisibility(8);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        addView(menu.getHeaderView(), 0, lp);
    }

    public int getWindowAnimations() {
        return 51314793;
    }

    public boolean invokeItem(MenuItemImpl item) {
        VLog.d("VivoIconMenuView", "invokeItem in VivoIconMenuView");
        return this.mMenu.performItemAction(item, 0);
    }

    public VivoIconMenuItemView createMoreItemView() {
        Context context = getContext();
        LayoutInflater inflater = LayoutInflater.from(context);
        VivoIconMenuItemView itemView = (VivoIconMenuItemView) inflater.inflate(50528324, (ViewGroup) this, false);
        Resources r = getContext().getResources();
        itemView.initialize(r.getText(R.string.permdesc_fullScreenIntent), (Drawable) null);
        itemView.setOnClickListener(new View.OnClickListener() { // from class: com.android.internal.view.menu.VivoIconMenuView.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                VivoIconMenuView.this.mMenu.changeMenuMode();
            }
        });
        return itemView;
    }

    int getMaxItems() {
        return this.mMaxItems;
    }

    int getNumActualItemsShown() {
        return this.mNumActualItemsShown;
    }

    void setNumActualItemsShown(int count) {
        this.mNumActualItemsShown = count;
    }
}
