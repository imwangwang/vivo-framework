package com.android.internal.view.menu;

import android.app.Dialog;
import android.content.DialogInterface;
import android.os.IBinder;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import com.android.internal.view.menu.MenuPresenter;
import com.vivo.clipboard.VivoSupClipConstans;
import vivo.util.VivoThemeUtil;

/* loaded from: classes.dex */
public class VivoIconMenuDialogHelper implements DialogInterface.OnKeyListener, DialogInterface.OnDismissListener, MenuPresenter.Callback {
    private MenuBuilder mMenu;
    private final String TAG = "VivoIconMenuDialogHelper";
    private final boolean DEBUG = false;
    private MenuView mMenuView = null;
    private Dialog mDialog = null;
    private VivoIconMenuPresenter mPresenter = null;
    private MenuPresenter.Callback mPresenterCallback = null;

    public VivoIconMenuDialogHelper(MenuBuilder menu) {
        this.mMenu = null;
        this.mMenu = menu;
    }

    public void show(IBinder windowToken) {
        MenuBuilder menu = this.mMenu;
        this.mPresenter = new VivoIconMenuPresenter(this.mMenu.getContext());
        this.mPresenter.setCallback(this);
        this.mMenu.addMenuPresenter(this.mPresenter);
        this.mDialog = new Dialog(menu.getContext(), VivoThemeUtil.getSystemThemeStyle(VivoThemeUtil.ThemeType.CONTEXT_MENU_DIALOG));
        this.mMenuView = this.mPresenter.getMenuView(null);
        this.mDialog.setContentView((View) this.mMenuView, new ViewGroup.LayoutParams(-1, -2));
        this.mDialog.setOnKeyListener(this);
        this.mDialog.setCancelable(true);
        this.mDialog.setCanceledOnTouchOutside(true);
        this.mDialog.setOnDismissListener(this);
        this.mDialog.getWindow().setWindowAnimations(this.mMenuView.getWindowAnimations());
        WindowManager.LayoutParams lp = this.mDialog.getWindow().getAttributes();
        lp.gravity = 80;
        lp.width = -1;
        lp.height = -2;
        lp.type = 1003;
        lp.flags |= VivoSupClipConstans.MAX_TEXT_LENGTH;
        if (windowToken != null) {
            lp.token = windowToken;
        }
        this.mDialog.getWindow().setAttributes(lp);
        this.mDialog.show();
    }

    @Override // android.content.DialogInterface.OnKeyListener
    public boolean onKey(DialogInterface dialog, int keyCode, KeyEvent event) {
        Window win;
        View decor;
        KeyEvent.DispatcherState ds;
        View decor2;
        KeyEvent.DispatcherState ds2;
        if (keyCode == 82 || keyCode == 4) {
            if (event.getAction() == 0 && event.getRepeatCount() == 0) {
                Window win2 = this.mDialog.getWindow();
                if (win2 != null && (decor2 = win2.getDecorView()) != null && (ds2 = decor2.getKeyDispatcherState()) != null) {
                    ds2.startTracking(event, this);
                    return true;
                }
            } else if (event.getAction() == 1 && !event.isCanceled() && (win = this.mDialog.getWindow()) != null && (decor = win.getDecorView()) != null && (ds = decor.getKeyDispatcherState()) != null && ds.isTracking(event)) {
                this.mMenu.close(true);
                dialog.dismiss();
                return true;
            }
        }
        return this.mMenu.performShortcut(keyCode, event, 0);
    }

    public void setPresenterCallback(MenuPresenter.Callback cb) {
        this.mPresenterCallback = cb;
    }

    public void dismiss() {
        if (this.mDialog != null) {
            this.mDialog.dismiss();
        }
    }

    @Override // android.content.DialogInterface.OnDismissListener
    public void onDismiss(DialogInterface dialog) {
        this.mPresenter.onCloseMenu(this.mMenu, true);
    }

    public void onCloseMenu(MenuBuilder menu, boolean allMenusAreClosing) {
        if (allMenusAreClosing || menu == this.mMenu) {
            dismiss();
        }
        if (this.mPresenterCallback != null) {
            this.mPresenterCallback.onCloseMenu(menu, allMenusAreClosing);
        }
    }

    public boolean onOpenSubMenu(MenuBuilder subMenu) {
        if (this.mPresenterCallback != null) {
            return this.mPresenterCallback.onOpenSubMenu(subMenu);
        }
        return false;
    }
}
