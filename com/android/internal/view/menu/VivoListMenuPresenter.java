package com.android.internal.view.menu;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.android.internal.view.menu.MenuView;
import java.lang.reflect.Field;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class VivoListMenuPresenter extends IconMenuPresenter {
    private int mMaxItems;
    private VivoListMenuItemView mMoreView;

    public VivoListMenuPresenter(Context context) throws IllegalAccessException, NoSuchFieldException, IllegalArgumentException {
        super(context);
        this.mMaxItems = -1;
        try {
            Field field = BaseMenuPresenter.class.getDeclaredField("mMenuLayoutRes");
            field.setAccessible(true);
            field.set(this, 50528332);
            Field field2 = BaseMenuPresenter.class.getDeclaredField("mItemLayoutRes");
            field2.setAccessible(true);
            field2.set(this, 50528331);
            this.mSystemContext = context;
            this.mSystemInflater = LayoutInflater.from(context);
        } catch (Exception e) {
            Log.i("VivoListMenuPresenter", e.getMessage());
        }
    }

    public void initForMenu(Context context, MenuBuilder menu) {
        super.initForMenu(context, menu);
    }

    public void bindItemView(MenuItemImpl item, MenuView.ItemView itemView) {
        VivoListMenuItemView view = (VivoListMenuItemView) itemView;
        view.setItemData(item);
        view.initialize(item.getTitleForItemView(view), item.getIcon());
        view.setVisibility(item.isVisible() ? 0 : 8);
        view.setEnabled(item.isEnabled());
    }

    public boolean shouldIncludeItem(int childIndex, MenuItemImpl item) {
        ArrayList<MenuItemImpl> itemsToShow = this.mMenu.getNonActionItems();
        boolean fits = (itemsToShow.size() == this.mMaxItems && childIndex < this.mMaxItems) || childIndex < this.mMaxItems - 1;
        return fits && !item.isActionButton();
    }

    protected void addItemView(View itemView, int childIndex) {
        VivoListMenuItemView v = (VivoListMenuItemView) itemView;
        VivoListMenuView parent = (VivoListMenuView) this.mMenuView;
        v.setItemInvoker(parent);
        ViewGroup currentParent = (ViewGroup) itemView.getParent();
        if (currentParent != null) {
            currentParent.removeView(itemView);
        }
        this.mMenuView.addView(itemView, childIndex);
    }

    public void updateMenuView(boolean cleared) {
        VivoListMenuView menuView = (VivoListMenuView) this.mMenuView;
        if (this.mMaxItems < 0) {
            this.mMaxItems = menuView.getMaxItems();
        }
        ArrayList<MenuItemImpl> itemsToShow = this.mMenu.getNonActionItems();
        boolean needsMore = itemsToShow.size() > this.mMaxItems;
        internalUpdateMenuView(cleared);
        if (needsMore && (this.mMoreView == null || this.mMoreView.getParent() != menuView)) {
            if (this.mMoreView == null) {
                this.mMoreView = menuView.createMoreItemView();
            } else {
                menuView.initMoreItemView(this.mMoreView);
            }
            menuView.addView(this.mMoreView);
        }
        if (!needsMore && this.mMoreView != null) {
            this.mMoreView.setOnClickListener(null);
            this.mMoreView.setItemInvoker((VivoListMenuView) this.mMenuView);
        }
        menuView.setNumActualItemsShown(needsMore ? this.mMaxItems - 1 : itemsToShow.size());
    }

    private void internalUpdateMenuView(boolean cleared) {
        ViewGroup parent = (ViewGroup) this.mMenuView;
        if (parent == null) {
            return;
        }
        int childIndex = 0;
        if (this.mMenu != null) {
            this.mMenu.flagActionItems();
            ArrayList<MenuItemImpl> visibleItems = this.mMenu.getVisibleItems();
            int itemCount = visibleItems.size();
            for (int i = 0; i < itemCount; i++) {
                MenuItemImpl item = visibleItems.get(i);
                if (shouldIncludeItem(childIndex, item)) {
                    MenuView.ItemView childAt = parent.getChildAt(childIndex);
                    MenuItemImpl oldItem = childAt instanceof MenuView.ItemView ? childAt.getItemData() : null;
                    MenuView.ItemView itemView = getItemView(item, childAt, parent);
                    if (item != oldItem) {
                        itemView.setPressed(false);
                    }
                    if (itemView != childAt) {
                        addItemView(itemView, childIndex);
                    }
                    childIndex++;
                }
            }
        }
        while (childIndex < parent.getChildCount()) {
            if (!filterLeftoverView(parent, childIndex)) {
                childIndex++;
            }
        }
    }

    public int getNumActualItemsShown() {
        return ((VivoListMenuView) this.mMenuView).getNumActualItemsShown();
    }
}
