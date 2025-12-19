package com.android.internal.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.util.Size;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.IVigourTierConfig;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.internal.util.Preconditions;
import com.android.internal.widget.floatingtoolbar.VivoLocalFloatingToolbarPopup;
import com.vivo.framework.wifiview.VivoWifiViewUtil;
import com.vivo.internal.R;
import com.vivo.sensor.brightness.info.apptype.AppTypeInfo;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import vivo.util.VivoThemeUtil;

/* loaded from: classes.dex */
public class FtMainPanelLayout extends LinearLayout {
    private static final int ID_AUTOFILL = 16908355;
    private int BORDER_BTN_PADDING_START;
    private final int CLICKABLE;
    private final int DISABLE_ClICKABLE;
    private int ID_ARROW_ABOVE;
    private int ID_ARROW_BELOW;
    private int ID_BUTTON_APPEARANCE;
    private int ID_LEFT;
    private int ID_LEFT_BUTTON_DRAWABLE;
    private int ID_MIDDLE;
    private int ID_RIGHT;
    private int ID_RIGHT_BUTTON_DRAWABLE;
    private int ID_WHOLE;
    private int INIT_TOOLBAR_CONTENT_HEIGHT;
    private final int MAX_ITEM_NUME;
    private int ORDINARY_BTN_PADDING;
    private int OVERFLOW_BTN_PADDING;
    private final String TAG;
    private int TOOLBAR_CONTENT_HEIGHT;
    private boolean isDebug;
    public boolean isOsTwo;
    private Drawable mArrowAboveDrawable;
    private Drawable mArrowBelowDrawable;
    private int mArrowHeight;
    private int mArrowWidth;
    private Context mContext;
    private boolean mFirstLayout;
    private int mGroupId;
    public Map<Integer, LinkedList<MenuItem>> mGroupIdMenuItemMap;
    private final ImageButton mLeftButton;
    private int mLeftButtonWidth;
    private View.OnClickListener mMenuItemButtonOnClickListener;
    private LinkedList<MenuItem> mOverflowMenuItems;
    private int mReferenceWidth;
    private final ImageButton mRightButton;
    private int mRightButtonWidth;
    private int mScreenWidth;
    private int mSelfWidth;
    private boolean mShowRightButton;
    private Drawable rightButtonDrawable;
    private static int TOOLBAR_OVERFLOW_BTN_LAYOUT = 50528311;
    public static int FLOAT_MENU_FLAG_FOR_MMS = 1;

    public FtMainPanelLayout(Context context) {
        this(context, null);
    }

    public FtMainPanelLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public FtMainPanelLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        this(context, attrs, defStyleAttr, 0);
    }

    public FtMainPanelLayout(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        this.TAG = "FtMainPanelLayout";
        this.ID_LEFT = 50465750;
        this.ID_RIGHT = 50465763;
        this.ID_WHOLE = 50465772;
        this.ID_MIDDLE = 50465737;
        this.ID_ARROW_ABOVE = 50465758;
        this.ID_ARROW_BELOW = 50465760;
        this.ID_BUTTON_APPEARANCE = 51315168;
        this.mMenuItemButtonOnClickListener = null;
        this.mContext = null;
        this.TOOLBAR_CONTENT_HEIGHT = 0;
        this.INIT_TOOLBAR_CONTENT_HEIGHT = AppTypeInfo.TYPE_LIFE;
        this.mArrowAboveDrawable = null;
        this.mArrowBelowDrawable = null;
        this.mArrowWidth = 0;
        this.mArrowHeight = 0;
        this.mScreenWidth = 0;
        this.MAX_ITEM_NUME = 5;
        this.isDebug = false;
        this.mGroupId = 1;
        this.DISABLE_ClICKABLE = 128;
        this.CLICKABLE = 255;
        this.ID_RIGHT_BUTTON_DRAWABLE = 50463746;
        this.ID_LEFT_BUTTON_DRAWABLE = 50463743;
        this.mGroupIdMenuItemMap = new HashMap();
        this.isOsTwo = IVigourTierConfig.OS2_FLOATINGTOOLBAR;
        this.ORDINARY_BTN_PADDING = 0;
        this.OVERFLOW_BTN_PADDING = 0;
        this.BORDER_BTN_PADDING_START = 0;
        WindowManager wm = (WindowManager) context.getSystemService("window");
        this.mScreenWidth = wm.getDefaultDisplay().getWidth();
        this.mContext = new ContextThemeWrapper(context, VivoThemeUtil.getSystemThemeStyle(VivoThemeUtil.ThemeType.SYSTEM_DEFAULT));
        setGravity(16);
        TypedArray a = this.mContext.obtainStyledAttributes(null, R.styleable.TextViewToolbar, 50397386, 51315012);
        this.ID_LEFT = a.getResourceId(6, this.ID_LEFT);
        this.ID_MIDDLE = a.getResourceId(3, this.ID_MIDDLE);
        this.ID_RIGHT = a.getResourceId(4, this.ID_RIGHT);
        this.ID_WHOLE = a.getResourceId(5, this.ID_WHOLE);
        this.ID_ARROW_ABOVE = a.getResourceId(1, this.ID_ARROW_ABOVE);
        this.ID_ARROW_BELOW = a.getResourceId(0, this.ID_ARROW_BELOW);
        this.ID_BUTTON_APPEARANCE = a.getResourceId(2, this.ID_BUTTON_APPEARANCE);
        a.recycle();
        this.mArrowAboveDrawable = getResources().getDrawable(this.ID_ARROW_ABOVE, null);
        this.mArrowBelowDrawable = getResources().getDrawable(this.ID_ARROW_BELOW, null);
        this.mArrowWidth = this.mArrowAboveDrawable.getIntrinsicWidth();
        this.mArrowHeight = this.mArrowAboveDrawable.getIntrinsicHeight();
        if (this.isOsTwo) {
            this.INIT_TOOLBAR_CONTENT_HEIGHT = this.mContext.getResources().getDimensionPixelSize(51118345);
            this.ID_RIGHT_BUTTON_DRAWABLE = 50463745;
            this.ID_LEFT_BUTTON_DRAWABLE = 50463742;
            this.ORDINARY_BTN_PADDING = this.mContext.getResources().getDimensionPixelSize(51118347);
            this.OVERFLOW_BTN_PADDING = this.mContext.getResources().getDimensionPixelSize(51118346);
            this.BORDER_BTN_PADDING_START = this.mContext.getResources().getDimensionPixelSize(51118349);
        } else {
            this.INIT_TOOLBAR_CONTENT_HEIGHT = this.mContext.getResources().getDimensionPixelSize(51118343);
        }
        this.mRightButton = createRightButton();
        Size rightButtonSize = measure(this.mRightButton);
        this.mRightButtonWidth = rightButtonSize.getWidth();
        this.mLeftButton = createLeftButton();
        Size leftButtonSize = measure(this.mLeftButton);
        this.mLeftButtonWidth = leftButtonSize.getWidth();
    }

    public void setMenuItemOnClickListener(View.OnClickListener l) {
        this.mMenuItemButtonOnClickListener = l;
    }

    private View createMenuItemButton(Context context, MenuItem menuItem) {
        View menuItemButton = LayoutInflater.from(context).inflate(android.R.layout.floating_popup_container, (ViewGroup) null);
        if (menuItemButton != null && this.isOsTwo) {
            menuItemButton.setPaddingRelative(this.ORDINARY_BTN_PADDING, menuItemButton.getTop(), this.ORDINARY_BTN_PADDING, menuItemButton.getBottom());
        }
        if (menuItemButton != null && !VivoWifiViewUtil.JINRITOUTIAO.PKG_JINRITOUTIAO.equals(context.getPackageName())) {
            menuItemButton.setNightMode(0);
        }
        if (menuItem != null) {
            updateMenuItemButton(menuItemButton, menuItem);
        }
        return menuItemButton;
    }

    private void updateMenuItemButton(View menuItemButton, MenuItem menuItem) {
        TextView buttonText = (TextView) menuItemButton.findViewById(android.R.id.floating_toolbar_menu_item_image);
        if (buttonText == null) {
            return;
        }
        buttonText.setTextColor(getResources().getColor(50856226, null));
        if (TextUtils.isEmpty(menuItem.getTitle())) {
            buttonText.setVisibility(8);
        } else {
            buttonText.setVisibility(0);
            buttonText.setText(menuItem.getTitle());
        }
        ImageView buttonIcon = (ImageView) menuItemButton.findViewById(android.R.id.floating);
        if (menuItem.getIcon() == null) {
            buttonIcon.setVisibility(8);
            if (buttonText != null) {
                buttonText.setPaddingRelative(0, 0, 0, 0);
            }
        } else {
            buttonIcon.setVisibility(0);
            buttonIcon.setImageDrawable(menuItem.getIcon());
        }
        CharSequence contentDescription = menuItem.getContentDescription();
        if (TextUtils.isEmpty(contentDescription)) {
            menuItemButton.setContentDescription(menuItem.getTitle());
        } else {
            menuItemButton.setContentDescription(contentDescription);
        }
    }

    private void addPlaceHoldButton(Context context) {
        View placeHoldButton = LayoutInflater.from(context).inflate(android.R.layout.floating_popup_container, (ViewGroup) null);
        if (placeHoldButton != null) {
            TextView buttonText = (TextView) placeHoldButton.findViewById(android.R.id.floating_toolbar_menu_item_image);
            buttonText.setText("PlaceHold..");
            placeHoldButton.setVisibility(4);
            placeHoldButton.setBackgroundResource(this.ID_MIDDLE);
            ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(-2, -2);
            params.height = this.INIT_TOOLBAR_CONTENT_HEIGHT;
            placeHoldButton.setLayoutParams(params);
            addView(placeHoldButton);
        }
    }

    private void setButtonTagAndClickListener(View menuItemButton, MenuItem menuItem) {
        menuItemButton.setTag(VivoLocalFloatingToolbarPopup.MenuItemRepr.of(menuItem));
        Preconditions.checkNotNull(this.mMenuItemButtonOnClickListener);
        menuItemButton.setOnClickListener(this.mMenuItemButtonOnClickListener);
    }

    private boolean isIconOnlyMenuItem(MenuItem menuItem) {
        if (TextUtils.isEmpty(menuItem.getTitle()) && menuItem.getIcon() != null) {
            return true;
        }
        return false;
    }

    private boolean isRtl() {
        return this.mContext.getApplicationInfo().hasRtlSupport() && this.mContext.getResources().getConfiguration().getLayoutDirection() == 1;
    }

    public void layoutHorizantalMenuItems(LinkedList<MenuItem> MenuItems, int suggestedWidth, boolean isFirstLayout) {
        int suggestedWidth2;
        int availableWidth;
        int menuItemNum;
        int suggestedWidth3;
        Preconditions.checkNotNull(MenuItems);
        if (!isFirstLayout) {
            suggestedWidth2 = suggestedWidth;
        } else {
            if (suggestedWidth < this.mScreenWidth) {
                suggestedWidth2 = suggestedWidth;
            } else {
                suggestedWidth2 = this.mScreenWidth;
            }
            this.mReferenceWidth = suggestedWidth2;
            this.mFirstLayout = isFirstLayout;
            this.mGroupIdMenuItemMap.clear();
            this.mGroupId = 1;
        }
        LinkedList<MenuItem> tempMenuItems = new LinkedList<>();
        if (isFirstLayout) {
            availableWidth = (suggestedWidth2 - this.mRightButtonWidth) - this.mLeftButtonWidth;
        } else {
            int availableWidth2 = this.mSelfWidth;
            availableWidth = (availableWidth2 - this.mRightButtonWidth) - this.mLeftButtonWidth;
        }
        if (this.isDebug) {
            Log.d("FtMainPanelLayout", "availableWidth:" + availableWidth + "  mReferenceWidth:" + this.mReferenceWidth + "  measuredWidth:" + getMeasuredWidth());
            for (int i = 0; i < MenuItems.size(); i++) {
                Log.d("FtMainPanelLayout", "menuItems:" + ((Object) MenuItems.get(i).getTitle()));
            }
        }
        int menuItemWidthSum = 0;
        int itemSize = MenuItems.size();
        if (itemSize == 0) {
            MenuItems.clear();
            return;
        }
        int itemSize2 = Math.min(itemSize, 5);
        removeAllViews();
        boolean isFirstItem = true;
        this.TOOLBAR_CONTENT_HEIGHT = this.INIT_TOOLBAR_CONTENT_HEIGHT;
        boolean showingLeftButton = this.mGroupId > 1;
        if (!showingLeftButton) {
            this.mLeftButton.setVisibility(4);
        } else {
            ViewGroup.LayoutParams leftButtonParams = this.mLeftButton.getLayoutParams();
            leftButtonParams.height = this.TOOLBAR_CONTENT_HEIGHT;
            this.mLeftButton.setLayoutParams(leftButtonParams);
            this.mLeftButton.setVisibility(0);
        }
        addView(this.mLeftButton);
        int menuItemNum2 = 0;
        this.mOverflowMenuItems = new LinkedList<>();
        while (!MenuItems.isEmpty() && menuItemNum2 < 5) {
            MenuItem menuItem = MenuItems.peek();
            if (isFirstItem || !menuItem.requiresOverflow() || this.mGroupId != 1 || menuItem.getItemId() != 16908355) {
                View menuItemButton = createMenuItemButton(this.mContext, menuItem);
                if (itemSize2 == 1 && !showingLeftButton) {
                    menuItemButton.setBackgroundResource(this.ID_WHOLE);
                    menuItemNum = menuItemNum2;
                    suggestedWidth3 = suggestedWidth2;
                } else if (!isFirstItem || showingLeftButton) {
                    menuItemNum = menuItemNum2;
                    suggestedWidth3 = suggestedWidth2;
                    if ((MenuItems.size() == 1 && this.mOverflowMenuItems.size() == 0) || (itemSize2 == 1 && showingLeftButton)) {
                        menuItemButton.setBackgroundResource(isRtl() ? this.ID_LEFT : this.ID_RIGHT);
                        int paddingEnd = (int) (menuItemButton.getPaddingEnd() * 1.5d);
                        if (this.isOsTwo) {
                            paddingEnd = this.BORDER_BTN_PADDING_START;
                        }
                        menuItemButton.setPaddingRelative(menuItemButton.getPaddingStart(), menuItemButton.getPaddingTop(), paddingEnd, menuItemButton.getPaddingBottom());
                    } else {
                        menuItemButton.setBackgroundResource(this.ID_MIDDLE);
                        menuItemButton.setPaddingRelative(menuItemButton.getPaddingStart() * 1, menuItemButton.getPaddingTop(), menuItemButton.getPaddingEnd() * 1, menuItemButton.getPaddingBottom());
                    }
                } else {
                    menuItemButton.setBackgroundResource(isRtl() ? this.ID_RIGHT : this.ID_LEFT);
                    menuItemNum = menuItemNum2;
                    int paddingStart = (int) (menuItemButton.getPaddingStart() * 1.5d);
                    if (this.isOsTwo) {
                        paddingStart = this.BORDER_BTN_PADDING_START;
                    }
                    suggestedWidth3 = suggestedWidth2;
                    menuItemButton.setPaddingRelative(paddingStart, menuItemButton.getPaddingTop(), menuItemButton.getPaddingEnd(), menuItemButton.getPaddingBottom());
                    isFirstItem = false;
                }
                menuItemButton.measure(0, 0);
                int menuItemButtonWidth = menuItemButton.getMeasuredWidth();
                menuItemWidthSum += menuItemButtonWidth;
                if (this.isDebug) {
                    Log.d("FtMainPanelLayout", "availableWidth:" + availableWidth + "  menuItemWidthSum:" + menuItemWidthSum + "  menuItemButtonWidth:" + menuItemButtonWidth + "  menuTitle:" + ((Object) menuItem.getTitle()) + "  x:" + menuItemButton.getX());
                }
                if (menuItemWidthSum > availableWidth) {
                    menuItemNum2 = menuItemNum;
                    if (menuItemNum2 >= 1) {
                        break;
                    }
                } else {
                    menuItemNum2 = menuItemNum;
                }
                tempMenuItems.add(menuItem);
                setButtonTagAndClickListener(menuItemButton, menuItem);
                addView(menuItemButton);
                ViewGroup.LayoutParams params = menuItemButton.getLayoutParams();
                params.height = this.TOOLBAR_CONTENT_HEIGHT;
                params.width = menuItemButtonWidth;
                menuItemButton.setLayoutParams(params);
                menuItemNum2++;
                MenuItems.pop();
                suggestedWidth2 = suggestedWidth3;
            } else {
                this.mOverflowMenuItems.add(menuItem);
                MenuItems.pop();
            }
        }
        if (this.isDebug) {
            Log.d("FtMainPanelLayout", "tempMenuItems:" + tempMenuItems.toString() + "  remainingMenuItems:" + MenuItems.size());
        }
        this.mGroupIdMenuItemMap.put(Integer.valueOf(this.mGroupId), tempMenuItems);
        this.mOverflowMenuItems.addAll(MenuItems);
        boolean showRightButton = this.mOverflowMenuItems.size() != 0;
        if (showRightButton) {
            this.mShowRightButton = true;
            ViewGroup.LayoutParams rightButtonParams = this.mRightButton.getLayoutParams();
            rightButtonParams.height = this.TOOLBAR_CONTENT_HEIGHT;
            this.mRightButton.setLayoutParams(rightButtonParams);
            this.mRightButton.setVisibility(0);
        } else {
            this.mShowRightButton = false;
            this.mRightButton.setVisibility(4);
        }
        addView(this.mRightButton);
        if (this.mGroupId == 1 && menuItemNum2 < 5 && this.mOverflowMenuItems.size() > 0) {
            addPlaceHoldButton(this.mContext);
        }
    }

    private void layoutCachedMenuItems(int mGroupId) {
        removeAllViews();
        boolean isFirstItem = true;
        LinkedList<MenuItem> showingMenuItems = this.mGroupIdMenuItemMap.get(Integer.valueOf(mGroupId));
        int menuItemSize = showingMenuItems.size();
        boolean showingLeftButton = mGroupId > 1;
        boolean showRightButton = mGroupId < this.mGroupIdMenuItemMap.size() || this.mShowRightButton;
        if (!showingLeftButton) {
            this.mLeftButton.setVisibility(4);
        } else {
            ViewGroup.LayoutParams leftButtonParams = this.mLeftButton.getLayoutParams();
            leftButtonParams.height = this.TOOLBAR_CONTENT_HEIGHT;
            this.mLeftButton.setLayoutParams(leftButtonParams);
            this.mLeftButton.setVisibility(0);
        }
        addView(this.mLeftButton);
        for (int i = 0; i < menuItemSize; i++) {
            MenuItem menuItem = showingMenuItems.get(i);
            View menuItemButton = createMenuItemButton(this.mContext, menuItem);
            if (isFirstItem && !showingLeftButton) {
                menuItemButton.setBackgroundResource(isRtl() ? this.ID_RIGHT : this.ID_LEFT);
                int paddingStart = (int) (menuItemButton.getPaddingStart() * 1.5d);
                if (this.isOsTwo) {
                    paddingStart = this.BORDER_BTN_PADDING_START;
                }
                menuItemButton.setPaddingRelative(paddingStart, menuItemButton.getPaddingTop(), menuItemButton.getPaddingEnd(), menuItemButton.getPaddingBottom());
                isFirstItem = false;
            } else if (!showRightButton && i == menuItemSize - 1) {
                menuItemButton.setBackgroundResource(isRtl() ? this.ID_LEFT : this.ID_RIGHT);
                int paddingEnd = (int) (menuItemButton.getPaddingEnd() * 1.5d);
                if (this.isOsTwo) {
                    paddingEnd = this.BORDER_BTN_PADDING_START;
                }
                menuItemButton.setPaddingRelative(menuItemButton.getPaddingStart(), menuItemButton.getPaddingTop(), paddingEnd, menuItemButton.getPaddingBottom());
            } else {
                menuItemButton.setBackgroundResource(this.ID_MIDDLE);
                menuItemButton.setPaddingRelative(menuItemButton.getPaddingStart() * 1, menuItemButton.getPaddingTop(), menuItemButton.getPaddingEnd() * 1, menuItemButton.getPaddingBottom());
            }
            menuItemButton.measure(0, 0);
            int menuItemButtonWidth = menuItemButton.getMeasuredWidth();
            setButtonTagAndClickListener(menuItemButton, menuItem);
            addView(menuItemButton);
            ViewGroup.LayoutParams params = menuItemButton.getLayoutParams();
            params.height = this.TOOLBAR_CONTENT_HEIGHT;
            params.width = menuItemButtonWidth;
            menuItemButton.setLayoutParams(params);
        }
        if (!showRightButton) {
            this.mRightButton.setVisibility(4);
        } else {
            ViewGroup.LayoutParams rightButtonParams = this.mRightButton.getLayoutParams();
            rightButtonParams.height = this.TOOLBAR_CONTENT_HEIGHT;
            this.mRightButton.setLayoutParams(rightButtonParams);
            this.mRightButton.setVisibility(0);
        }
        addView(this.mRightButton);
    }

    private ImageButton createRightButton() {
        ImageButton rightButton = (ImageButton) LayoutInflater.from(this.mContext).inflate(android.R.layout.floating_popup_open_overflow_button, (ViewGroup) null);
        rightButton.setBackgroundResource(isRtl() ? this.ID_LEFT : this.ID_RIGHT);
        int buttonDrawableID = this.ID_RIGHT_BUTTON_DRAWABLE;
        if (!this.isOsTwo && isRtl()) {
            buttonDrawableID = this.ID_LEFT_BUTTON_DRAWABLE;
        }
        rightButton.setImageResource(buttonDrawableID);
        rightButton.setImageTintList(null);
        ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(-2, -2);
        params.height = this.INIT_TOOLBAR_CONTENT_HEIGHT;
        if (this.isOsTwo) {
            rightButton.setPaddingRelative(0, 0, this.OVERFLOW_BTN_PADDING, 0);
        }
        rightButton.setLayoutParams(params);
        rightButton.setOnClickListener(new View.OnClickListener() { // from class: com.android.internal.widget.FtMainPanelLayout$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$createRightButton$0(view);
            }
        });
        if (rightButton != null && !VivoWifiViewUtil.JINRITOUTIAO.PKG_JINRITOUTIAO.equals(this.mContext.getPackageName())) {
            rightButton.setNightMode(0);
        }
        rightButton.setContentDescription(this.mContext.getString(51249170));
        return rightButton;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$createRightButton$0(View v) {
        this.mGroupId++;
        if (this.mFirstLayout) {
            this.mSelfWidth = getWidth();
            this.mFirstLayout = false;
        }
        if (this.mGroupIdMenuItemMap.containsKey(Integer.valueOf(this.mGroupId))) {
            layoutCachedMenuItems(this.mGroupId);
        } else {
            layoutHorizantalMenuItems(this.mOverflowMenuItems, this.mReferenceWidth, false);
        }
        requestLayout();
    }

    private ImageButton createLeftButton() {
        ImageButton leftButton = (ImageButton) LayoutInflater.from(this.mContext).inflate(TOOLBAR_OVERFLOW_BTN_LAYOUT, (ViewGroup) null);
        leftButton.setBackgroundResource(isRtl() ? this.ID_RIGHT : this.ID_LEFT);
        int buttonDrawableID = this.ID_LEFT_BUTTON_DRAWABLE;
        if (!this.isOsTwo && isRtl()) {
            buttonDrawableID = this.ID_RIGHT_BUTTON_DRAWABLE;
        }
        leftButton.setImageResource(buttonDrawableID);
        ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(-2, -2);
        params.height = this.INIT_TOOLBAR_CONTENT_HEIGHT;
        if (this.isOsTwo) {
            leftButton.setPaddingRelative(this.OVERFLOW_BTN_PADDING, 0, 0, 0);
        }
        leftButton.setLayoutParams(params);
        leftButton.setOnClickListener(new View.OnClickListener() { // from class: com.android.internal.widget.FtMainPanelLayout$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$createLeftButton$1(view);
            }
        });
        if (leftButton != null && !VivoWifiViewUtil.JINRITOUTIAO.PKG_JINRITOUTIAO.equals(this.mContext.getPackageName())) {
            leftButton.setNightMode(0);
        }
        leftButton.setContentDescription(this.mContext.getString(51249171));
        return leftButton;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$createLeftButton$1(View v) {
        this.mGroupId--;
        layoutCachedMenuItems(this.mGroupId);
        requestLayout();
    }

    private static Size measure(View view) {
        Preconditions.checkState(view.getParent() == null);
        view.measure(0, 0);
        return new Size(view.getMeasuredWidth(), view.getMeasuredHeight());
    }

    protected int getOverflowButtonWidth() {
        return this.mLeftButtonWidth;
    }
}
