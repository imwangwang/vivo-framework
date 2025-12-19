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
import android.os.IBinder;
import android.os.Parcelable;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.android.internal.view.menu.MenuBuilder;
import com.android.internal.view.menu.MenuPresenter;
import com.vivo.common.widget.CustomRoundRectLayout;
import com.vivo.internal.R;
import java.util.ArrayList;
import vivo.util.VivoThemeUtil;

/* loaded from: classes.dex */
public class VivoContextMenuDialogHelper extends MenuDialogHelper implements DialogInterface.OnKeyListener, DialogInterface.OnClickListener, DialogInterface.OnDismissListener, MenuPresenter.Callback, AdapterView.OnItemClickListener, MenuBuilder.ItemInvoker {
    private LinearLayout mContextMenuContent;
    private CustomRoundRectLayout mContextMenuRoot;
    private float mDensity;
    private Dialog mDialog;
    private Drawable mExpandedIcon;
    private boolean mExpandedMode;
    private LinearLayout mIconMenus;
    private int mItemWidth;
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
    private MenuPresenter.Callback mPresenterCallback;
    private TextView mTitleView;

    public VivoContextMenuDialogHelper(MenuBuilder menu) {
        super(menu);
        this.mMaxIconMenus = 4;
        this.mExpandedMode = false;
        this.mMenuItemTextColor = null;
        this.mMenuItemMoreTextColor = null;
        this.mMoreIcon = null;
        this.mExpandedIcon = null;
        this.mMenuAdjust = null;
        this.mMenuPresenter = new MenuPresenter() { // from class: com.android.internal.view.menu.VivoContextMenuDialogHelper.1
            public MenuView getMenuView(ViewGroup root) {
                return null;
            }

            public void initForMenu(Context context, MenuBuilder menu2) {
            }

            public void onRestoreInstanceState(Parcelable arg0) {
            }

            public Parcelable onSaveInstanceState() {
                return null;
            }

            public boolean onSubMenuSelected(SubMenuBuilder subMenu) {
                if (!subMenu.hasVisibleItems()) {
                    return false;
                }
                new MenuDialogHelper(subMenu).show((IBinder) null);
                VivoContextMenuDialogHelper.this.onOpenSubMenu(VivoContextMenuDialogHelper.this.mMenu);
                return true;
            }

            public void setCallback(MenuPresenter.Callback cb) {
            }

            public void updateMenuView(boolean cleared) {
            }

            public void onCloseMenu(MenuBuilder menu2, boolean allMenusAreClosing) {
                if (allMenusAreClosing || menu2 == VivoContextMenuDialogHelper.this.mMenu) {
                    VivoContextMenuDialogHelper.this.dismiss();
                }
                if (VivoContextMenuDialogHelper.this.mPresenterCallback != null) {
                    VivoContextMenuDialogHelper.this.mPresenterCallback.onCloseMenu(menu2, allMenusAreClosing);
                }
            }

            public boolean collapseItemActionView(MenuBuilder arg0, MenuItemImpl arg1) {
                return false;
            }

            public boolean expandItemActionView(MenuBuilder arg0, MenuItemImpl arg1) {
                return false;
            }

            public boolean flagActionItems() {
                return false;
            }

            public int getId() {
                return 0;
            }
        };
        this.mMenu = menu;
        TypedArray typeArray = menu.getContext().obtainStyledAttributes(R.styleable.ContextMenu);
        this.mMenuItemTextColor = typeArray.getColorStateList(4);
        this.mMenuItemMoreTextColor = typeArray.getColorStateList(3);
        this.mMoreIcon = typeArray.getDrawable(5);
        this.mExpandedIcon = typeArray.getDrawable(2);
        typeArray.recycle();
        this.mMenuAdjust = new MenuItemAdjust(this.mMenu.getContext());
        this.mDensity = this.mMenu.getContext().getResources().getDisplayMetrics().density;
        if (this.mDensity == 1.5d) {
            this.mItemWidth = 74;
        } else {
            this.mItemWidth = 78;
        }
    }

    public void show() {
        MenuBuilder menu = this.mMenu;
        LayoutInflater inflater = (LayoutInflater) menu.getContext().getSystemService("layout_inflater");
        View view = inflater.inflate(50528304, (ViewGroup) null);
        this.mContextMenuRoot = (CustomRoundRectLayout) view.findViewById(51183762);
        this.mContextMenuContent = (LinearLayout) view.findViewById(51183761);
        this.mMenu.addMenuPresenter(this.mMenuPresenter);
        this.mTitleView = (TextView) view.findViewById(51183890);
        this.mIconMenus = (LinearLayout) view.findViewById(51183810);
        this.mListView = (ListView) view.findViewById(51183868);
        int i = menu.getContext().getResources().getDisplayMetrics().widthPixels;
        int i2 = menu.getContext().getResources().getDisplayMetrics().heightPixels;
        this.mDialog = new Dialog(menu.getContext(), VivoThemeUtil.getSystemThemeStyle(VivoThemeUtil.ThemeType.DIALOG_SLIDE));
        this.mDialog.getWindow().requestFeature(1);
        this.mTitleView.setText(menu.getHeaderTitle());
        this.mTitleView.setSelected(false);
        WindowManager.LayoutParams localLayoutParams = this.mDialog.getWindow().getAttributes();
        localLayoutParams.gravity = 80;
        this.mDialog.setCancelable(true);
        this.mDialog.setCanceledOnTouchOutside(true);
        this.mDialog.setContentView(view, new ViewGroup.LayoutParams(-1, -2));
        this.mDialog.setOnDismissListener(this);
        this.mDialog.setOnKeyListener(this);
        boolean needMore = addIconMenuItems();
        if (needMore) {
            this.mListAdapter = new MenuAdapter();
            this.mListView.setAdapter((ListAdapter) this.mListAdapter);
            this.mListView.setOnItemClickListener(this);
            ViewTreeObserver observer = this.mListView.getViewTreeObserver();
            observer.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() { // from class: com.android.internal.view.menu.VivoContextMenuDialogHelper.2
                @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
                public void onGlobalLayout() {
                    VivoContextMenuDialogHelper.this.mContextMenuContent.setTranslationY(((LinearLayout) VivoContextMenuDialogHelper.this.mListView.getParent()).getHeight());
                    VivoContextMenuDialogHelper.this.mListView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                }
            });
        } else {
            view.findViewById(51183867).setVisibility(8);
            this.mListView.setVisibility(8);
        }
        WindowManager.LayoutParams lp = this.mDialog.getWindow().getAttributes();
        lp.width = -1;
        lp.height = -2;
        if (needMore) {
            lp.windowAnimations = 51314812;
        }
        this.mDialog.getWindow().setAttributes(lp);
        this.mDialog.getWindow().setSoftInputMode(34);
        this.mDialog.show();
    }

    public boolean addIconMenuItems() {
        ArrayList<MenuItemImpl> itemsToShow = this.mMenu.getNonActionItems();
        boolean needsMore = itemsToShow.size() > this.mMaxIconMenus;
        int itemCount = itemsToShow.size();
        if (needsMore) {
            itemCount = this.mMaxIconMenus - 1;
        }
        for (int i = 0; i < itemCount; i++) {
            MenuItemImpl item = itemsToShow.get(i);
            VivoContextMenuIconItem iconItem = new VivoContextMenuIconItem(this.mMenu.getContext(), null, 50397256);
            iconItem.setTextColor(this.mMenuItemTextColor);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2);
            if (i != 0) {
                params.setMarginStart((int) (this.mDensity * 8.0f));
            }
            params.weight = 1.0f;
            iconItem.initialize(item, 0);
            iconItem.setItemInvoker(this);
            this.mIconMenus.addView(iconItem, params);
        }
        if (needsMore) {
            addMoreIcon();
        }
        return needsMore;
    }

    public void addMoreIcon() {
        this.mMoreItem = new VivoContextMenuIconItem(this.mMenu.getContext(), null, 50397256);
        this.mMoreItem.setText(this.mMenu.getContext().getResources().getString(android.R.string.permdesc_fullScreenIntent));
        this.mMoreItem.setIcon(this.mExpandedIcon);
        this.mMoreItem.setTextColor(this.mMenuItemTextColor);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2);
        params.setMarginStart((int) (this.mDensity * 8.0f));
        params.weight = 1.0f;
        this.mIconMenus.addView(this.mMoreItem, params);
        this.mMoreItem.setOnClickListener(new View.OnClickListener() { // from class: com.android.internal.view.menu.VivoContextMenuDialogHelper.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                VivoContextMenuDialogHelper.this.switchMode();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void switchMode() {
        PathInterpolator interpolator = new PathInterpolator(0.25f, 0.0f, 0.2f, 1.0f);
        if (this.mExpandedMode) {
            ValueAnimator anim = ValueAnimator.ofFloat(0.0f, 1.0f);
            anim.setInterpolator(interpolator);
            anim.setDuration(300L);
            final int height = this.mListView.getHeight();
            anim.addListener(new AnimatorListenerAdapter() { // from class: com.android.internal.view.menu.VivoContextMenuDialogHelper.4
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animation) {
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animation) {
                    WindowManager.LayoutParams lp = VivoContextMenuDialogHelper.this.mDialog.getWindow().getAttributes();
                    lp.windowAnimations = 51314812;
                    VivoContextMenuDialogHelper.this.mDialog.getWindow().setAttributes(lp);
                }
            });
            anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.internal.view.menu.VivoContextMenuDialogHelper.5
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator animation) {
                    float t = ((Float) animation.getAnimatedValue()).floatValue();
                    int h = (int) (height * t);
                    VivoContextMenuDialogHelper.this.mContextMenuContent.setTranslationY(h);
                }
            });
            anim.start();
            this.mMoreItem.setIcon(this.mExpandedIcon);
            this.mMoreItem.setTextColor(this.mMenuItemTextColor);
        } else {
            ValueAnimator anim2 = ValueAnimator.ofFloat(1.0f, 0.0f);
            anim2.setInterpolator(interpolator);
            final int height2 = this.mListView.getHeight();
            anim2.setDuration(300L);
            anim2.addListener(new AnimatorListenerAdapter() { // from class: com.android.internal.view.menu.VivoContextMenuDialogHelper.6
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animation) {
                    WindowManager.LayoutParams lp = VivoContextMenuDialogHelper.this.mDialog.getWindow().getAttributes();
                    lp.windowAnimations = 51314813;
                    VivoContextMenuDialogHelper.this.mDialog.getWindow().setAttributes(lp);
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animation) {
                }
            });
            anim2.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.android.internal.view.menu.VivoContextMenuDialogHelper.7
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator animation) {
                    float t = ((Float) animation.getAnimatedValue()).floatValue();
                    int h = (int) (height2 * t);
                    VivoContextMenuDialogHelper.this.mContextMenuContent.setTranslationY(h);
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
        private int menuItemHeight;

        private MenuAdapter() {
            this.menuItemHeight = 0;
        }

        @Override // android.widget.Adapter
        public int getCount() {
            ArrayList<MenuItemImpl> items = VivoContextMenuDialogHelper.this.mMenu.getNonActionItems();
            int count = (items.size() - VivoContextMenuDialogHelper.this.mMaxIconMenus) + 1;
            return count;
        }

        @Override // android.widget.Adapter
        public MenuItemImpl getItem(int position) {
            ArrayList<MenuItemImpl> items = VivoContextMenuDialogHelper.this.mMenu.getNonActionItems();
            return items.get(position + (VivoContextMenuDialogHelper.this.mMaxIconMenus - 1));
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return position;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = new VivoContextMenuIconItem(VivoContextMenuDialogHelper.this.mMenu.getContext(), null, 50397257);
                ((VivoContextMenuIconItem) convertView).setTextColor(VivoContextMenuDialogHelper.this.mMenuItemTextColor);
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
