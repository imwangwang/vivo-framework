package com.android.internal.view.menu;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.Checkable;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.android.internal.view.menu.MenuBuilder;
import com.android.internal.view.menu.MenuView;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VivoIconMenuItemView extends LinearLayout implements MenuView.ItemView, Checkable {
    private final boolean DEBUG;
    private final String TAG;
    private AudioManager mAudioManager;
    private CheckBox mCheckBox;
    private boolean mCheckable;
    private Context mContext;
    private CompoundButton mEffectiveButton;
    private boolean mIconVisible;
    private MenuItemImpl mItemData;
    private MenuBuilder.ItemInvoker mItemInvoker;
    private int mMaxIconSize;
    private OnCheckedChangeListener mOnCheckedChangeListener;
    private RadioButton mRadioButton;
    private TextView mShortcut;
    private boolean mSingleChoice;
    private ImageView mTitleImage;
    private TextView mTitleView;

    public interface OnCheckedChangeListener {
        void onCheckedChange(VivoIconMenuItemView vivoIconMenuItemView, boolean z);
    }

    public VivoIconMenuItemView(Context context) {
        this(context, null);
    }

    public VivoIconMenuItemView(Context context, AttributeSet attr) {
        this(context, attr, 0);
    }

    public VivoIconMenuItemView(Context context, AttributeSet attr, int defAttrStyle) {
        super(context, attr, defAttrStyle);
        this.TAG = "VivoListMenuItemView";
        this.DEBUG = true;
        this.mTitleImage = null;
        this.mTitleView = null;
        this.mShortcut = null;
        this.mMaxIconSize = 35;
        this.mRadioButton = null;
        this.mCheckBox = null;
        this.mEffectiveButton = null;
        this.mItemInvoker = null;
        this.mItemData = null;
        this.mContext = null;
        this.mSingleChoice = true;
        this.mCheckable = false;
        this.mIconVisible = false;
        this.mAudioManager = null;
        this.mOnCheckedChangeListener = null;
        this.mContext = context;
        float density = context.getResources().getDisplayMetrics().density;
        this.mMaxIconSize = (int) (this.mMaxIconSize * density);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.mTitleImage = (ImageView) findViewById(51183817);
        this.mTitleView = (TextView) findViewById(51184017);
        this.mShortcut = (TextView) findViewById(51183982);
        this.mRadioButton = (RadioButton) findViewById(51183935);
        this.mCheckBox = (CheckBox) findViewById(51183690);
        if (this.mRadioButton == null) {
            VLog.w("VivoListMenuItemView", "RadioButton doesn't exist");
        }
        if (this.mCheckBox == null) {
            VLog.w("VivoListMenuItemView", "CheckBox doesn't exist");
        }
        if (this.mShortcut == null) {
            VLog.w("VivoListMenuItemView", "Shortcut doesn't exist");
        }
        if (this.mTitleImage == null || this.mTitleView == null) {
            throw new RuntimeException("Could not create VivoListMenuItemView because could not find view with id image or title");
        }
    }

    public void initialize(MenuItemImpl itemData) {
        initialize(itemData, 0);
    }

    public void initialize(MenuItemImpl itemData, int menuType) {
        this.mItemData = itemData;
        if (itemData.isExclusiveCheckable()) {
            this.mSingleChoice = false;
        }
        setEnabled(itemData.isEnabled());
        setVisibility(itemData.isVisible() ? 0 : 8);
        setCheckable(itemData.isCheckable());
        initialize(itemData.getTitle(), itemData.getIcon());
    }

    public void initialize(CharSequence title, Drawable icon) {
        setClickable(true);
        setFocusable(true);
        setTitle(title);
        setIcon(icon);
    }

    public void setItemInvoker(MenuBuilder.ItemInvoker invoker) {
        this.mItemInvoker = invoker;
    }

    public MenuItemImpl getItemData() {
        return this.mItemData;
    }

    public void setTitle(CharSequence title) {
        VLog.d("VivoListMenuItemView", "setTitle [ " + ((Object) title) + " ]");
        if (title == null) {
            this.mTitleView.setVisibility(8);
        } else {
            this.mTitleView.setVisibility(0);
            this.mTitleView.setText(title.toString());
        }
    }

    @Override // android.view.View
    public void setEnabled(boolean enable) {
        super.setEnabled(enable);
        setEnabledRecusive(this, enable);
    }

    private void setEnabledRecusive(View view, boolean enable) {
        if (!(view instanceof ViewGroup)) {
            return;
        }
        int childCount = ((ViewGroup) view).getChildCount();
        for (int i = 0; i < childCount; i++) {
            View childView = ((ViewGroup) view).getChildAt(i);
            childView.setEnabled(enable);
            setEnabledRecusive(childView, enable);
        }
    }

    public void setCheckable(boolean checkable) {
        CompoundButton otherButton;
        if (this.mRadioButton == null && this.mCheckBox == null) {
            VLog.e("VivoListMenuItemView", "There are no RadioButton and CheckBox");
            return;
        }
        VLog.d("VivoListMenuItemView", "setCheckable + [ " + checkable + " ]");
        this.mCheckable = checkable;
        if (this.mSingleChoice) {
            this.mEffectiveButton = this.mRadioButton;
            otherButton = this.mCheckBox;
            VLog.d("VivoListMenuItemView", "set RadioButton");
        } else {
            this.mEffectiveButton = this.mCheckBox;
            otherButton = this.mRadioButton;
            VLog.d("VivoListMenuItemView", "set CheckBox");
        }
        if (checkable) {
            if (this.mEffectiveButton == null) {
                VLog.e("VivoListMenuItemView", "There is no CompoundButton");
            } else {
                this.mCheckable = true;
                this.mEffectiveButton.setVisibility(0);
                this.mEffectiveButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.android.internal.view.menu.VivoIconMenuItemView.1
                    @Override // android.widget.CompoundButton.OnCheckedChangeListener
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        if (VivoIconMenuItemView.this.mOnCheckedChangeListener != null) {
                            VivoIconMenuItemView.this.mOnCheckedChangeListener.onCheckedChange(VivoIconMenuItemView.this, isChecked);
                        }
                    }
                });
                if (otherButton != null) {
                    otherButton.setVisibility(8);
                }
            }
        } else {
            this.mCheckable = false;
            if (this.mEffectiveButton != null) {
                this.mEffectiveButton.setOnCheckedChangeListener(null);
                this.mEffectiveButton.setVisibility(8);
            }
            if (otherButton != null) {
                otherButton.setVisibility(8);
            }
        }
        setTitlePosition();
    }

    @Override // android.widget.Checkable
    public void setChecked(boolean checked) {
        if (this.mEffectiveButton == null) {
            VLog.e("VivoListMenuItemView", "setChecked failed because RadioButton or CheckBox dosn't exist");
        } else {
            VLog.d("VivoListMenuItemView", "setChecked [ " + checked + " ] ");
            this.mEffectiveButton.setChecked(checked);
        }
    }

    @Override // android.widget.Checkable
    public boolean isChecked() {
        if (this.mEffectiveButton != null) {
            return this.mEffectiveButton.isChecked();
        }
        return false;
    }

    @Override // android.widget.Checkable
    public void toggle() {
        if (this.mEffectiveButton != null) {
            this.mEffectiveButton.toggle();
        }
    }

    public boolean singleChoice() {
        return this.mSingleChoice;
    }

    public void setSingleChoice(boolean single) {
        this.mSingleChoice = single;
        setCheckable(this.mCheckable);
    }

    public void setOnCheckedChangeListener(OnCheckedChangeListener listener) {
        this.mOnCheckedChangeListener = listener;
    }

    public void setShortcut(boolean showShortcut, char shortcutKey) {
        if (showShortcut && this.mShortcut == null) {
            VLog.e("VivoListMenuItemView", "There is no shortcutKey");
            return;
        }
        if (this.mItemData == null) {
            VLog.e("VivoListMenuItemView", "setShortcut MenuItemImpl null");
            return;
        }
        if (showShortcut && this.mItemData.shouldShowShortcut()) {
            this.mShortcut.setVisibility(0);
            this.mShortcut.setText(this.mItemData.getShortcutLabel());
        } else if (this.mShortcut != null) {
            this.mShortcut.setVisibility(8);
        }
    }

    public void setIcon(Drawable icon) {
        float scale = 1.0f;
        if (icon == null) {
            return;
        }
        VLog.d("VivoListMenuItemView", "setIcon");
        if (!showsIcon()) {
            this.mTitleImage.setVisibility(8);
            this.mIconVisible = false;
        } else {
            this.mTitleImage.setVisibility(0);
            this.mIconVisible = true;
            int height = icon.getIntrinsicHeight();
            int width = icon.getIntrinsicHeight();
            if (width > this.mMaxIconSize) {
                scale = width / this.mMaxIconSize;
            }
            if (height > this.mMaxIconSize) {
                Math.max(scale, height / this.mMaxIconSize);
            }
            icon.setBounds(0, 0, width, height);
            this.mTitleImage.setImageDrawable(icon);
        }
        setTitlePosition();
    }

    private void setTitlePosition() {
        RelativeLayout.LayoutParams lp = (RelativeLayout.LayoutParams) this.mTitleView.getLayoutParams();
        if (this.mIconVisible || this.mCheckable) {
            lp.removeRule(14);
            lp.addRule(20);
        } else {
            lp.removeRule(20);
            lp.addRule(14);
        }
        this.mTitleView.setLayoutParams(lp);
    }

    public boolean prefersCondensedTitle() {
        return false;
    }

    public boolean showsIcon() {
        return true;
    }

    @Override // android.view.View
    public boolean performClick() {
        if (this.mEffectiveButton == this.mRadioButton) {
            setChecked(true);
        } else if (this.mEffectiveButton == this.mCheckBox) {
            toggle();
        }
        if (super.performClick()) {
            return true;
        }
        if (this.mItemInvoker == null || !this.mItemInvoker.invokeItem(this.mItemData) || !isSoundEffectsEnabled()) {
            return false;
        }
        playSoundEffectiveInternal(0);
        return true;
    }

    private void playSoundEffectiveInternal(int soundEffective) {
        if (this.mAudioManager == null) {
            this.mAudioManager = (AudioManager) getContext().getSystemService("audio");
        }
        this.mAudioManager.playSoundEffect(0);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void drawableStateChanged() {
        super.drawableStateChanged();
    }
}
