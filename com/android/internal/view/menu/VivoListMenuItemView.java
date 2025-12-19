package com.android.internal.view.menu;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.util.AttributeSet;
import android.view.ViewDebug;
import android.widget.TextView;
import com.android.internal.view.menu.MenuBuilder;
import com.android.internal.view.menu.MenuView;

/* loaded from: classes.dex */
public final class VivoListMenuItemView extends TextView implements MenuView.ItemView {
    private static final int NO_ALPHA = 255;
    private AudioManager mAudioManager;
    private float mDisabledAlpha;
    private Drawable mIcon;
    private MenuItemImpl mItemData;
    private MenuBuilder.ItemInvoker mItemInvoker;
    private Rect mPositionIconAvailable;
    private Rect mPositionIconOutput;
    private String mShortcutCaption;
    private boolean mShortcutCaptionMode;
    private int mTextAppearance;
    private Context mTextAppearanceContext;

    public VivoListMenuItemView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public VivoListMenuItemView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs);
        this.mPositionIconAvailable = new Rect();
        this.mPositionIconOutput = new Rect();
        this.mAudioManager = null;
    }

    void initialize(CharSequence title, Drawable icon) {
        setClickable(true);
        setFocusable(true);
        setTitle(title);
        setIcon(icon);
    }

    public void initialize(MenuItemImpl itemData, int menuType) {
        this.mItemData = itemData;
        initialize(itemData.getTitle(), itemData.getIcon());
        setVisibility(itemData.isVisible() ? 0 : 8);
        setEnabled(itemData.isEnabled());
    }

    public void setItemData(MenuItemImpl data) {
        this.mItemData = data;
    }

    @Override // android.view.View
    public boolean performClick() {
        if (super.performClick()) {
            return true;
        }
        if (this.mItemInvoker == null || !this.mItemInvoker.invokeItem(this.mItemData) || !isSoundEffectsEnabled()) {
            return false;
        }
        AudioManager audioManager = getAudioManager();
        audioManager.playSoundEffect(0);
        return true;
    }

    private AudioManager getAudioManager() {
        if (this.mAudioManager == null) {
            this.mAudioManager = (AudioManager) getContext().getSystemService("audio");
        }
        return this.mAudioManager;
    }

    public void setTitle(CharSequence title) {
        if (this.mShortcutCaptionMode) {
            setCaptionMode(true);
        } else if (title != null) {
            setText(title);
        }
    }

    void setCaptionMode(boolean shortcut) {
        if (this.mItemData == null) {
            return;
        }
        this.mShortcutCaptionMode = shortcut && this.mItemData.shouldShowShortcut();
        CharSequence text = this.mItemData.getTitleForItemView(this);
        if (this.mShortcutCaptionMode) {
            if (this.mShortcutCaption == null) {
                this.mShortcutCaption = this.mItemData.getShortcutLabel();
            }
            text = this.mShortcutCaption;
        }
        setText(text);
    }

    public void setIcon(Drawable icon) {
        if (icon != null && showsIcon()) {
            this.mIcon = icon;
            icon.setBounds(0, 0, icon.getIntrinsicWidth(), icon.getIntrinsicHeight());
            setCompoundDrawables(null, icon, null, null);
            setGravity(5);
            requestLayout();
            return;
        }
        setCompoundDrawables(null, null, null, null);
        setGravity(17);
    }

    public void setItemInvoker(MenuBuilder.ItemInvoker itemInvoker) {
        this.mItemInvoker = itemInvoker;
    }

    @ViewDebug.CapturedViewProperty(retrieveReturn = true)
    public MenuItemImpl getItemData() {
        return this.mItemData;
    }

    @Override // android.view.View
    public void setVisibility(int v) {
        super.setVisibility(v);
    }

    @Override // android.widget.TextView, android.view.View
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        if (this.mItemData != null && this.mIcon != null) {
            boolean isInAlphaState = !this.mItemData.isEnabled() && (isPressed() || !isFocused());
            this.mIcon.setAlpha(isInAlphaState ? (int) (this.mDisabledAlpha * 255.0f) : 255);
        }
    }

    @Override // android.widget.TextView, android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        positionIcon();
    }

    private void positionIcon() {
        if (this.mIcon == null) {
            return;
        }
        Rect tmpRect = this.mPositionIconOutput;
        getLineBounds(0, tmpRect);
        this.mPositionIconAvailable.set(0, 0, getWidth(), tmpRect.top);
        this.mIcon.setBounds(this.mPositionIconOutput);
    }

    public void setCheckable(boolean checkable) {
    }

    public void setChecked(boolean checked) {
    }

    public void setShortcut(boolean showShortcut, char shortcutKey) {
        if (this.mShortcutCaptionMode) {
            this.mShortcutCaption = null;
            setCaptionMode(true);
        }
    }

    public boolean prefersCondensedTitle() {
        return true;
    }

    public boolean showsIcon() {
        return false;
    }
}
