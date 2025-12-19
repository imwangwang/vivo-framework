package com.android.internal.view.menu;

import android.R;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import com.android.internal.view.menu.MenuBuilder;

/* loaded from: classes.dex */
public class VivoListMenuView extends LinearLayout implements MenuBuilder.ItemInvoker, MenuView {
    private int mMaxItems;
    private MenuBuilder mMenu;
    private int mNumActualItemsShown;
    private View.OnClickListener mOnClickListener;

    public VivoListMenuView(Context context) {
        this(context, null);
    }

    public VivoListMenuView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mOnClickListener = new View.OnClickListener() { // from class: com.android.internal.view.menu.VivoListMenuView.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                VivoListMenuView.this.mMenu.changeMenuMode();
            }
        };
        this.mMaxItems = 6;
    }

    public int getWindowAnimations() {
        return 51314793;
    }

    public void initialize(MenuBuilder menu) {
        this.mMenu = menu;
    }

    public boolean invokeItem(MenuItemImpl item) {
        return this.mMenu.performItemAction(item, 0);
    }

    void initMoreItemView(VivoListMenuItemView view) {
        Resources r = getContext().getResources();
        view.initialize(r.getText(R.string.permdesc_fullScreenIntent), (Drawable) null);
        view.setOnClickListener(this.mOnClickListener);
    }

    VivoListMenuItemView createMoreItemView() {
        Context context = getContext();
        LayoutInflater inflater = LayoutInflater.from(context);
        VivoListMenuItemView itemView = (VivoListMenuItemView) inflater.inflate(50528331, (ViewGroup) this, false);
        initMoreItemView(itemView);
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
