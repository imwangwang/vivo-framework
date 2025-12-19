package com.android.internal.view.menu;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.os.RemoteException;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.WindowManagerGlobal;
import android.view.animation.PathInterpolator;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.android.internal.view.NavigationBackground;
import com.android.internal.view.menu.MenuBuilder;
import com.android.internal.view.menu.MenuPresenter;
import com.vivo.common.utils.VLog;
import com.vivo.internal.R;
import java.util.ArrayList;
import java.util.List;
import vivo.util.VivoThemeUtil;

/* loaded from: classes.dex */
public class EVivoContextMenuDialogHelper extends MenuDialogHelper implements DialogInterface.OnKeyListener, DialogInterface.OnClickListener, DialogInterface.OnDismissListener, MenuPresenter.Callback, AdapterView.OnItemClickListener, MenuBuilder.ItemInvoker {
    private static final String TAG = "EVivoContextMenuDialogHelper";
    private LinearLayout mContextMenuContent;
    private Dialog mDialog;
    private Drawable mExpandedIcon;
    private boolean mExpandedMode;
    private LinearLayout mIconMenus;
    private boolean mIsBoundContent;
    private int mItemSpace;
    private int mLastListItemHeight;
    private MenuAdapter mListAdapter;
    private ListView mListView;
    private int mMaxIconMenus;
    private MenuBuilder mMenu;
    private MenuItemAdjust mMenuAdjust;
    private ColorStateList mMenuItemMoreTextColor;
    private ColorStateList mMenuItemTextColor;
    private MenuPresenter mMenuPresenter;
    private Drawable mMoreIcon;
    private VivoContextMenuIconItem mMoreItem;
    private NavigationBackground mNavBarBg;
    private MenuPresenter.Callback mPresenterCallback;

    public EVivoContextMenuDialogHelper(MenuBuilder menu) {
        super(menu);
        this.mMenuItemTextColor = null;
        this.mMenuItemMoreTextColor = null;
        this.mExpandedMode = false;
        this.mMoreIcon = null;
        this.mExpandedIcon = null;
        this.mMaxIconMenus = 4;
        this.mLastListItemHeight = 0;
        this.mMenuAdjust = null;
        this.mMenuPresenter = null;
        this.mNavBarBg = null;
        this.mItemSpace = 8;
        this.mIsBoundContent = false;
        this.mMenu = menu;
        TypedArray typeArray = menu.getContext().obtainStyledAttributes(R.styleable.ContextMenu);
        this.mMenuItemTextColor = typeArray.getColorStateList(4);
        this.mMenuItemMoreTextColor = typeArray.getColorStateList(3);
        this.mMoreIcon = typeArray.getDrawable(5);
        this.mExpandedIcon = typeArray.getDrawable(2);
        typeArray.recycle();
        float density = this.mMenu.getContext().getResources().getDisplayMetrics().density;
        this.mItemSpace = (int) (this.mItemSpace * density);
        this.mMenuAdjust = new MenuItemAdjust(this.mMenu.getContext());
    }

    public void show() {
        MenuBuilder menu = this.mMenu;
        this.mDialog = new Dialog(menu.getContext(), VivoThemeUtil.getSystemThemeStyle(VivoThemeUtil.ThemeType.DIALOG_SLIDE));
        this.mDialog.getWindow().requestFeature(1);
        WindowManager.LayoutParams localLayoutParams = this.mDialog.getWindow().getAttributes();
        localLayoutParams.gravity = 80;
        this.mDialog.setCancelable(true);
        this.mDialog.setCanceledOnTouchOutside(true);
        this.mDialog.setContentView(50528304);
        this.mDialog.setOnDismissListener(this);
        this.mDialog.setOnKeyListener(this);
        Window window = this.mDialog.getWindow();
        this.mContextMenuContent = (LinearLayout) window.findViewById(51183761);
        View mContextMenuRoot = window.findViewById(51183762);
        mContextMenuRoot.setOnTouchListener(new View.OnTouchListener() { // from class: com.android.internal.view.menu.EVivoContextMenuDialogHelper.1
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case 0:
                        if (!EVivoContextMenuDialogHelper.this.mIsBoundContent) {
                            EVivoContextMenuDialogHelper.this.mIsBoundContent = false;
                            return true;
                        }
                        break;
                    case 1:
                    case 3:
                        EVivoContextMenuDialogHelper.this.mDialog.dismiss();
                        return true;
                    case 2:
                        return true;
                }
                EVivoContextMenuDialogHelper.this.mIsBoundContent = false;
                return false;
            }
        });
        this.mContextMenuContent.setOnTouchListener(new View.OnTouchListener() { // from class: com.android.internal.view.menu.EVivoContextMenuDialogHelper.2
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case 0:
                        EVivoContextMenuDialogHelper.this.mIsBoundContent = true;
                        break;
                }
                return false;
            }
        });
        this.mMenuPresenter = new VivoIconMenuPresenter(menu.getContext());
        this.mMenu.addMenuPresenter(this.mMenuPresenter);
        TextView mTitleView = (TextView) window.findViewById(51183890);
        mTitleView.setText(menu.getHeaderTitle());
        mTitleView.setSelected(false);
        this.mIconMenus = (LinearLayout) window.findViewById(51183810);
        this.mListView = (ListView) window.findViewById(51183868);
        boolean needMore = addIconMenuItems();
        if (needMore) {
            this.mListAdapter = new MenuAdapter();
            this.mListView.setAdapter((ListAdapter) this.mListAdapter);
            this.mListView.setOnItemClickListener(this);
            this.mListView.addOnLayoutChangeListener(new View.OnLayoutChangeListener() { // from class: com.android.internal.view.menu.EVivoContextMenuDialogHelper.3
                @Override // android.view.View.OnLayoutChangeListener
                public void onLayoutChange(View v, int left, int top, int right, int bottom, int oldLeft, int oldTop, int oldRight, int oldBottom) {
                    if (!EVivoContextMenuDialogHelper.this.mExpandedMode && EVivoContextMenuDialogHelper.this.mLastListItemHeight != EVivoContextMenuDialogHelper.this.mListView.getHeight()) {
                        EVivoContextMenuDialogHelper.this.mContextMenuContent.setTranslationY(EVivoContextMenuDialogHelper.this.mListView.getHeight());
                    }
                    EVivoContextMenuDialogHelper.this.mLastListItemHeight = EVivoContextMenuDialogHelper.this.mListView.getHeight();
                }
            });
        } else {
            window.findViewById(51183867).setVisibility(8);
            this.mListView.setVisibility(8);
        }
        WindowManager.LayoutParams lp = this.mDialog.getWindow().getAttributes();
        lp.width = -1;
        lp.height = -2;
        if (isInSplitMode()) {
            lp.flags &= Integer.MAX_VALUE;
        }
        this.mDialog.getWindow().setAttributes(lp);
        this.mDialog.getWindow().setSoftInputMode(34);
        this.mDialog.show();
    }

    private boolean isInSplitMode() {
        int docked = -1;
        try {
            docked = WindowManagerGlobal.getWindowManagerService().getDockedStackSide();
        } catch (RemoteException e) {
            VLog.w(TAG, "Failed to get dock side: " + e);
        }
        return docked != -1;
    }

    private boolean addIconMenuItems() {
        List<MenuItemImpl> itemsToShow = this.mMenu.getNonActionItems();
        boolean needsMore = itemsToShow.size() > this.mMaxIconMenus;
        int itemCount = itemsToShow.size();
        if (needsMore) {
            itemCount = this.mMaxIconMenus - 1;
        }
        for (int i = 0; i < itemCount; i++) {
            MenuItemImpl item = itemsToShow.get(i);
            VivoContextMenuIconItem iconItem = new VivoContextMenuIconItem(this.mMenu.getContext(), null, 50397256);
            iconItem.initialize(item, 0);
            iconItem.setItemInvoker(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2);
            params.weight = 1.0f;
            params.width = 0;
            if (i != 0) {
                params.setMarginStart(this.mItemSpace);
            }
            this.mIconMenus.addView(iconItem, params);
        }
        if (needsMore) {
            addIconMenuMoreIcon();
        }
        return needsMore;
    }

    private void addIconMenuMoreIcon() {
        this.mMoreItem = new VivoContextMenuIconItem(this.mMenu.getContext(), null, 50397256);
        this.mMoreItem.initialize(this.mMenu.getContext().getResources().getString(android.R.string.permdesc_fullScreenIntent), this.mExpandedIcon);
        this.mMoreItem.setTextColor(this.mMenuItemTextColor);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2);
        params.weight = 1.0f;
        params.width = 0;
        params.setMarginStart(this.mItemSpace);
        this.mIconMenus.addView(this.mMoreItem, params);
        this.mMoreItem.setOnClickListener(new View.OnClickListener() { // from class: com.android.internal.view.menu.EVivoContextMenuDialogHelper.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                EVivoContextMenuDialogHelper.this.switchMode();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void switchMode() {
        if (this.mExpandedMode) {
            ValueAnimator anim = ValueAnimator.ofFloat(0.0f, 1.0f);
            anim.setInterpolator(new PathInterpolator(0.25f, 0.1f, 0.25f, 1.0f));
            anim.setDuration(230L);
            final int height = this.mListView.getHeight();
            anim.addListener(new AnimatorListenerAdapter() { // from class: com.android.internal.view.menu.EVivoContextMenuDialogHelper.5
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animation) {
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animation) {
                }
            });
            anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.internal.view.menu.EVivoContextMenuDialogHelper.6
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator animation) {
                    float t = ((Float) animation.getAnimatedValue()).floatValue();
                    int h = (int) (height * t);
                    EVivoContextMenuDialogHelper.this.mContextMenuContent.setTranslationY(h);
                }
            });
            anim.start();
            this.mMoreItem.setIcon(this.mExpandedIcon);
            this.mMoreItem.setTextColor(this.mMenuItemTextColor);
        } else {
            ValueAnimator anim2 = ValueAnimator.ofFloat(1.0f, 0.0f);
            final int height2 = this.mListView.getHeight();
            anim2.setInterpolator(new PathInterpolator(0.25f, 0.1f, 0.25f, 1.0f));
            anim2.setDuration(230L);
            anim2.addListener(new AnimatorListenerAdapter() { // from class: com.android.internal.view.menu.EVivoContextMenuDialogHelper.7
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animation) {
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animation) {
                }
            });
            anim2.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.internal.view.menu.EVivoContextMenuDialogHelper.8
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator animation) {
                    float t = ((Float) animation.getAnimatedValue()).floatValue();
                    int h = (int) (height2 * t);
                    EVivoContextMenuDialogHelper.this.mContextMenuContent.setTranslationY(h);
                }
            });
            anim2.start();
            this.mMoreItem.setIcon(this.mMoreIcon);
            this.mMoreItem.setTextColor(this.mMenuItemMoreTextColor);
        }
        this.mExpandedMode = !this.mExpandedMode;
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

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialog, int which) {
        this.mMenu.performItemAction(this.mListAdapter.getItem(which), 0);
    }

    @Override // android.content.DialogInterface.OnKeyListener
    public boolean onKey(DialogInterface dialog, int keyCode, KeyEvent event) {
        return false;
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        this.mMenu.performItemAction(this.mListAdapter.getItem(position), 0);
        onCloseMenu(this.mMenu, true);
    }

    public boolean invokeItem(MenuItemImpl item) {
        boolean result = this.mMenu.performItemAction(item, 0);
        onCloseMenu(this.mMenu, true);
        return result;
    }

    private class MenuAdapter extends BaseAdapter {
        private MenuAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            ArrayList<MenuItemImpl> items = EVivoContextMenuDialogHelper.this.mMenu.getNonActionItems();
            int count = (items.size() - EVivoContextMenuDialogHelper.this.mMaxIconMenus) + 1;
            return count;
        }

        @Override // android.widget.Adapter
        public MenuItemImpl getItem(int position) {
            ArrayList<MenuItemImpl> items = EVivoContextMenuDialogHelper.this.mMenu.getNonActionItems();
            return items.get(position + (EVivoContextMenuDialogHelper.this.mMaxIconMenus - 1));
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return position;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = new VivoContextMenuIconItem(EVivoContextMenuDialogHelper.this.mMenu.getContext(), null, 50397257);
                convertView.setLayoutParams(new AbsListView.LayoutParams(-1, -2));
            }
            ((VivoContextMenuIconItem) convertView).setText(getItem(position).getTitle());
            return convertView;
        }

        @Override // android.widget.BaseAdapter
        public void notifyDataSetChanged() {
            super.notifyDataSetChanged();
        }
    }

    private class MenuItemAdjust {
        private Context mContext;
        private float originalTextSize;
        private final int FONT_ADJUST_SIZE = 2;
        private LinearLayout mGroup = null;

        MenuItemAdjust(Context context) {
            this.originalTextSize = 0.0f;
            this.mContext = null;
            this.mContext = context;
            TypedArray a = this.mContext.obtainStyledAttributes(null, new int[]{android.R.attr.textSize}, 50397256, 0);
            this.originalTextSize = a.getDimension(0, 0.0f);
            a.recycle();
        }

        void adjust(ViewGroup view) {
            if (!(view instanceof LinearLayout)) {
                return;
            }
            this.mGroup = (LinearLayout) view;
            int usableWidth = getAvailableWidth();
            int childCount = this.mGroup.getChildCount();
            if (childCount <= 0) {
                return;
            }
            int itemMaxWidth = usableWidth / childCount;
            for (int i = 0; i < childCount; i++) {
                TextView textView = (TextView) this.mGroup.getChildAt(i);
                textView.setTextSize(0, this.originalTextSize);
                ViewGroup.MarginLayoutParams mParam = (ViewGroup.MarginLayoutParams) textView.getLayoutParams();
                Paint paint = textView.getPaint();
                int totalWidth = ((int) paint.measureText(textView.getText().toString())) + textView.getPaddingLeft() + textView.getPaddingRight();
                if (totalWidth > (itemMaxWidth - mParam.leftMargin) - mParam.rightMargin) {
                    tryAdjustTextSize(textView, (itemMaxWidth - mParam.leftMargin) - mParam.rightMargin);
                }
            }
        }

        private int getAvailableWidth() {
            int width = this.mContext.getResources().getDisplayMetrics().widthPixels - (this.mGroup.getPaddingLeft() + this.mGroup.getPaddingRight());
            if (this.mGroup.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mParam = (ViewGroup.MarginLayoutParams) this.mGroup.getLayoutParams();
                return width - (mParam.leftMargin - mParam.rightMargin);
            }
            return width;
        }

        private boolean tryAdjustTextSize(TextView textView, int availableLength) {
            if (textView.getText().toString() == null) {
                return false;
            }
            Paint paint = textView.getPaint();
            String textStr = textView.getText().toString();
            float adjustTextSize = this.originalTextSize - TypedValue.applyDimension(1, 2.0f, this.mContext.getResources().getDisplayMetrics());
            textView.setTextSize(0, adjustTextSize);
            int adjustTotalLen = ((int) paint.measureText(textStr)) + textView.getPaddingLeft() + textView.getPaddingRight();
            int offset = textStr.length() > 0 ? (int) paint.measureText(textStr.substring(textStr.length() - 1)) : 0;
            if (adjustTotalLen + offset >= availableLength) {
                textView.setTextSize(0, this.originalTextSize);
                return false;
            }
            return true;
        }
    }
}
