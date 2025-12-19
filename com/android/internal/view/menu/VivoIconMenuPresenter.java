package com.android.internal.view.menu;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.android.internal.view.menu.MenuPresenter;
import com.android.internal.view.menu.MenuView;
import com.vivo.common.utils.VLog;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.util.List;

/* loaded from: classes.dex */
public class VivoIconMenuPresenter extends IconMenuPresenter {
    private final boolean DEBUG;
    private final String TAG;
    private MenuPresenter.Callback mCallback;
    private int mMaxItems;
    private VivoIconMenuItemView mMoreView;
    private VivoIconMenuDialogHelper mOpenSubMenu;
    int mOpenSubMenuId;

    public VivoIconMenuPresenter(Context context) throws IllegalAccessException, NoSuchFieldException, IllegalArgumentException {
        super(context);
        this.TAG = "VivoIconMenuPresenter";
        this.DEBUG = true;
        this.mMaxItems = -1;
        this.mMoreView = null;
        this.mCallback = null;
        this.mOpenSubMenu = null;
        setFieldInt("mMenuLayoutRes", 50528325);
        setFieldInt("mItemLayoutRes", 50528324);
        this.mSystemContext = context;
        this.mSystemInflater = LayoutInflater.from(this.mSystemContext);
    }

    private void setFieldInt(String key, int value) throws IllegalAccessException, NoSuchFieldException, IllegalArgumentException {
        try {
            Field field = BaseMenuPresenter.class.getDeclaredField(key);
            field.setAccessible(true);
            field.setInt(this, value);
        } catch (Exception e) {
            VLog.e("VivoIconMenuPresenter", "set private Filed[" + key + " : " + value + "] failed");
            logException(e);
        }
    }

    public void bindItemView(MenuItemImpl item, MenuView.ItemView itemView) {
        VivoIconMenuItemView view = (VivoIconMenuItemView) itemView;
        view.initialize(item);
        VLog.d("VivoIconMenuPresenter", "bindItemView " + ((Object) item.getTitle()));
    }

    public boolean shouldIncludeItem(int childIndex, MenuItemImpl item) {
        List<MenuItemImpl> itemsToShow = this.mMenu.getNonActionItems();
        boolean fits = (itemsToShow.size() == this.mMaxItems && childIndex < this.mMaxItems) || childIndex < this.mMaxItems - 1;
        return fits && !item.isActionButton();
    }

    public void updateMenuView(boolean cleared) {
        VivoIconMenuView menuView = (VivoIconMenuView) this.mMenuView;
        if (menuView == null) {
            VLog.e("VivoIconMenuPresenter", "updateMenuView exit for mMenuView[null]");
            return;
        }
        List<MenuItemImpl> itemsToShow = this.mMenu.getNonActionItems();
        if (this.mMaxItems < 0) {
            this.mMaxItems = menuView.getMaxItems();
        }
        boolean needsMore = itemsToShow.size() > this.mMaxItems;
        updateMenuViewInternal(cleared);
        menuView.setNumActualItemsShown(needsMore ? this.mMaxItems - 1 : itemsToShow.size());
    }

    private void updateMenuViewInternal(boolean cleared) {
        ViewGroup parent = (ViewGroup) this.mMenuView.findViewById(51183751);
        if (parent == null) {
            VLog.e("VivoIconMenuPresenter", "updateMenuViewInternal not found ViewGroup id[content]");
            return;
        }
        int childIndex = 0;
        if (this.mMenu != null) {
            this.mMenu.flagActionItems();
            List<MenuItemImpl> visibleItems = this.mMenu.getVisibleItems();
            int itemCount = visibleItems.size();
            VLog.d("VivoIconMenuPresenter", "we will add [ " + itemCount + " ] menu items");
            for (int i = 0; i < itemCount; i++) {
                MenuItemImpl item = visibleItems.get(i);
                if (shouldIncludeItem(childIndex, item)) {
                    MenuView.ItemView childAt = parent.getChildAt(childIndex);
                    MenuItemImpl oldItem = childAt instanceof MenuView.ItemView ? childAt.getItemData() : null;
                    MenuView.ItemView itemView = getItemView(item, childAt, parent);
                    if (item != oldItem) {
                        itemView.setPressed(false);
                        itemView.jumpDrawablesToCurrentState();
                    }
                    if (itemView != childAt) {
                        addItemView(itemView, childIndex);
                        VLog.d("VivoIconMenuPresenter", "add [ " + childIndex + " ]  menu item");
                    }
                    childIndex++;
                }
            }
        }
        while (childIndex < parent.getChildCount()) {
            if (!filterLeftoverView(parent, childIndex)) {
                VLog.d("VivoIconMenuPresenter", "filter menu item index[ " + childIndex + " ]");
                childIndex++;
            }
        }
    }

    private void logException(Exception e) {
        if (e == null) {
            return;
        }
        StringWriter sw = new StringWriter();
        PrintWriter pr = new PrintWriter(sw);
        e.printStackTrace(pr);
        VLog.e("VivoIconMenuPresenter", "\n\r" + pr.toString() + "\n\r");
    }

    protected void addItemView(View itemView, int childIndex) {
        VivoIconMenuItemView v = (VivoIconMenuItemView) itemView;
        VivoIconMenuView menu = (VivoIconMenuView) this.mMenuView;
        v.setItemInvoker(menu);
        ViewGroup currentParent = (ViewGroup) itemView.getParent();
        if (currentParent != null) {
            currentParent.removeView(itemView);
        }
        ViewGroup content = (ViewGroup) this.mMenuView.findViewById(51183751);
        if (content == null) {
            throw new RuntimeException("addItemView not find View with id [content]");
        }
        content.addView(itemView, childIndex);
        VLog.d("VivoIconMenuPresenter", "addView [ " + childIndex + " ]");
    }

    public void setCallback(MenuPresenter.Callback b) {
        this.mCallback = b;
    }

    public MenuPresenter.Callback getCallback() {
        return this.mCallback;
    }

    public boolean onSubMenuSelected(SubMenuBuilder subMenu) {
        if (!subMenu.hasVisibleItems()) {
            return false;
        }
        VivoIconMenuDialogHelper helper = new VivoIconMenuDialogHelper(subMenu);
        helper.setPresenterCallback(new SubMenuPresenterCallback());
        helper.show(null);
        this.mOpenSubMenu = helper;
        this.mOpenSubMenuId = subMenu.getItem().getItemId();
        if (this.mCallback != null) {
            this.mCallback.onOpenSubMenu(subMenu);
        }
        VLog.d("VivoIconMenuPresenter", "onSubMenuSelected invoked");
        return true;
    }

    public void onCloseMenu(MenuBuilder menu, boolean allMenusAreClosing) {
        if (this.mCallback != null) {
            this.mCallback.onCloseMenu(menu, allMenusAreClosing);
        }
        VLog.d("VivoIconMenuPresenter", "onCloseMenu invoked");
    }

    public int getNumActualItemsShown() {
        return ((VivoIconMenuView) this.mMenuView).getNumActualItemsShown();
    }

    private class SubMenuPresenterCallback implements MenuPresenter.Callback {
        private SubMenuPresenterCallback() {
        }

        public void onCloseMenu(MenuBuilder menu, boolean allMenusAreClosing) {
            VivoIconMenuPresenter.this.mOpenSubMenuId = 0;
            if (VivoIconMenuPresenter.this.mOpenSubMenu != null) {
                VivoIconMenuPresenter.this.mOpenSubMenu.dismiss();
                VivoIconMenuPresenter.this.mOpenSubMenu = null;
            }
        }

        public boolean onOpenSubMenu(MenuBuilder subMenu) {
            if (subMenu != null) {
                VivoIconMenuPresenter.this.mOpenSubMenuId = ((SubMenuBuilder) subMenu).getItem().getItemId();
                return false;
            }
            return false;
        }
    }
}
