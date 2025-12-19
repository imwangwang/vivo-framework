package com.vivo.common.widget;

import android.R;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.RelativeLayout;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class SlipListItem extends RelativeLayout {
    private final int PADDING_LEFT;
    private final int PADDING_RIGHT;
    private float mDensity;
    private float mIconHeight;
    private Rect mIconRect;
    iconState mIconState;
    private float mIconWidth;
    private ArrayList<Drawable> mIcons;
    private View mItemView;
    private int mLayoutDirection;
    private float mPositionX;
    private Drawable mPressedIcon;
    private int mPressedId;
    private int mRightPadding;
    private int mTopPadding;

    enum iconState {
        PRESSED,
        CANCLED,
        CLICK,
        RESET
    }

    public SlipListItem(Context context) {
        this(context, null);
    }

    public SlipListItem(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SlipListItem(Context context, AttributeSet attrs, int defStyleAttr) {
        this(context, attrs, defStyleAttr, 0);
    }

    public SlipListItem(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        this.mIcons = new ArrayList<>();
        this.mIconWidth = 0.0f;
        this.mIconHeight = 0.0f;
        this.PADDING_LEFT = 10;
        this.PADDING_RIGHT = 5;
        this.mIconRect = new Rect();
        this.mPressedIcon = null;
        this.mTopPadding = 0;
        this.mRightPadding = 0;
        this.mLayoutDirection = 0;
        this.mIconState = iconState.RESET;
        this.mDensity = getResources().getDisplayMetrics().density;
        setWillNotDraw(false);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        int left;
        int right;
        float refDist;
        int left2;
        int right2;
        super.onDraw(canvas);
        if (this.mIconHeight > 0.0f && this.mIconWidth > 0.0f) {
            int top = (int) (((getHeight() - this.mIconHeight) / 2.0f) + this.mTopPadding);
            int bottom = (int) (top + this.mIconHeight);
            int size = this.mIcons.size();
            if (Math.abs(this.mPositionX) > this.mIconWidth) {
                canvas.save();
                for (int i = 0; i < size; i++) {
                    Drawable dr = this.mIcons.get(i);
                    if (this.mLayoutDirection == 1) {
                        refDist = this.mPositionX - this.mIconWidth;
                    } else {
                        float refDist2 = this.mPositionX;
                        refDist = (-refDist2) - this.mIconWidth;
                    }
                    float dist = (float) Math.pow(refDist, 0.95d);
                    float scale = 0.5f;
                    switch (size) {
                        case 2:
                            scale = (float) ((0.6d / (size - 1)) * i);
                            break;
                        case 3:
                            scale = (float) ((0.8d / (size - 1)) * i);
                            break;
                        case 4:
                            scale = (float) ((0.9d / (size - 1)) * i);
                            break;
                    }
                    int temp = (int) ((1.0f - scale) * dist);
                    if (this.mLayoutDirection == 1) {
                        right2 = (int) (((this.mIconWidth - (((this.mIconWidth - this.mRightPadding) / size) * i)) - 10.0f) + temp);
                        left2 = right2 - dr.getIntrinsicWidth();
                    } else {
                        int right3 = getWidth();
                        left2 = (int) ((((right3 - this.mIconWidth) + (((this.mIconWidth - this.mRightPadding) / size) * i)) + 10.0f) - temp);
                        right2 = dr.getIntrinsicWidth() + left2;
                    }
                    this.mIconRect.set(left2, top, right2, bottom);
                    dr.setBounds(this.mIconRect);
                    dr.draw(canvas);
                }
                canvas.restore();
                return;
            }
            canvas.save();
            for (int i2 = 0; i2 < size; i2++) {
                Drawable dr2 = this.mIcons.get(i2);
                if (this.mLayoutDirection == 1) {
                    right = (int) ((this.mPositionX - (((this.mIconWidth - this.mRightPadding) / size) * i2)) - 10.0f);
                    left = right - dr2.getIntrinsicWidth();
                } else {
                    int right4 = getWidth();
                    left = (int) (right4 + this.mPositionX + (((this.mIconWidth - this.mRightPadding) / size) * i2) + 10.0f);
                    right = dr2.getIntrinsicWidth() + left;
                }
                this.mIconRect.set(left, top, right, bottom);
                dr2.setBounds(this.mIconRect);
                dr2.draw(canvas);
            }
            canvas.restore();
        }
    }

    public void setPadding(int top, int right) {
        this.mTopPadding = top;
        this.mRightPadding = right;
    }

    public void bindSlipView(View view) {
        this.mItemView = view;
    }

    public View getSlipView() {
        return this.mItemView;
    }

    public void addSideIcon(Drawable icon) {
        this.mIcons.add(icon);
    }

    public void clearSideIcons() {
        this.mIcons.clear();
    }

    int getOprationCount() {
        return this.mIcons.size();
    }

    float getOprationAreaWidth() {
        return this.mIconWidth;
    }

    float initOprationArea(int rtl) {
        int width = 0;
        int size = this.mIcons.size();
        for (int i = 0; i < size; i++) {
            Drawable icon = this.mIcons.get(i);
            width += icon.getIntrinsicWidth();
            this.mIconHeight = Math.max(this.mIconHeight, icon.getIntrinsicHeight());
        }
        int width2 = (int) (width + (this.mDensity * 15.0f * size) + this.mRightPadding);
        this.mIconWidth = width2;
        this.mLayoutDirection = rtl;
        return width2;
    }

    void setCurrentPosition(float x) {
        this.mPositionX = x;
    }

    boolean isClickIcon(int x, int y) {
        int left;
        int top;
        int right;
        int bottom;
        int index;
        Rect iconRect = new Rect();
        if (this.mLayoutDirection == 1) {
            right = (int) this.mIconWidth;
            top = (int) (((getHeight() - this.mIconHeight) / 2.0f) + this.mTopPadding);
            left = 0;
            bottom = (int) (top + this.mIconHeight);
        } else {
            int right2 = getWidth();
            left = (int) (right2 - this.mIconWidth);
            top = (int) (((getHeight() - this.mIconHeight) / 2.0f) + this.mTopPadding);
            right = (int) (left + this.mIconWidth);
            bottom = (int) (top + this.mIconHeight);
        }
        iconRect.set(left, top, right, bottom);
        if (!iconRect.contains(x, y)) {
            return false;
        }
        if (this.mLayoutDirection == 1) {
            int index2 = (int) Math.floor(((x - this.mRightPadding) / (this.mIconWidth - this.mRightPadding)) * this.mIcons.size());
            index = (this.mIcons.size() - index2) - 1;
        } else {
            index = (int) Math.floor(((x - left) / (this.mIconWidth - this.mRightPadding)) * this.mIcons.size());
        }
        if (index >= this.mIcons.size()) {
            return false;
        }
        Drawable icon = this.mIcons.get(index);
        this.mPressedIcon = icon;
        this.mPressedId = index;
        return true;
    }

    boolean checkClickIcon(int x, int y) {
        int left;
        int top;
        int right;
        int bottom;
        int index;
        Rect iconRect = new Rect();
        if (this.mLayoutDirection == 1) {
            right = (int) this.mIconWidth;
            top = (int) (((getHeight() - this.mIconHeight) / 2.0f) + this.mTopPadding);
            left = 0;
            bottom = (int) (top + this.mIconHeight);
        } else {
            int right2 = getWidth();
            left = (int) (right2 - this.mIconWidth);
            top = (int) (((getHeight() - this.mIconHeight) / 2.0f) + this.mTopPadding);
            right = (int) (left + this.mIconWidth);
            bottom = (int) (top + this.mIconHeight);
        }
        iconRect.set(left, top, right, bottom);
        if (iconRect.contains(x, y)) {
            if (this.mLayoutDirection == 1) {
                int index2 = (int) Math.floor(((x - this.mRightPadding) / (this.mIconWidth - this.mRightPadding)) * this.mIcons.size());
                index = (this.mIcons.size() - index2) - 1;
            } else {
                index = (int) Math.floor(((x - left) / (this.mIconWidth - this.mRightPadding)) * this.mIcons.size());
            }
            if (index >= this.mIcons.size()) {
                return false;
            }
            Drawable icon = this.mIcons.get(index);
            if (icon == this.mPressedIcon) {
                return true;
            }
        }
        return false;
    }

    void setIconPressState(boolean press) {
        if (this.mPressedIcon != null) {
            if (press) {
                this.mPressedIcon.setState(new int[]{R.attr.state_pressed});
            } else {
                this.mPressedIcon.setState(new int[]{-16842919});
            }
        }
        invalidate();
    }

    int getClickIconId() {
        return this.mPressedId;
    }
}
