package com.vivo.common.animation;

import android.content.ContentResolver;
import android.content.Context;
import android.provider.Settings;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import java.util.List;

/* loaded from: classes.dex */
public class HoverEffect {
    public static final String HOVER_EFFECT_POINTER = "cursor_effect";
    public static final String HOVER_EFFECT_STATE = "cursor_adsorption_effect";
    private boolean mEffectEnable = false;
    private final HoverEventHelper mHoverEventHelper;
    private float mLastX;
    private float mLastY;
    private final ViewGroup mParent;

    public HoverEffect(Context context, ViewGroup parent, List<View> targets) {
        this.mParent = parent;
        this.mHoverEventHelper = new HoverEventHelper(context, parent, targets);
        updateEffectState();
    }

    public void onWindowFocusChanged(boolean hasWindowFocus) {
        if (hasWindowFocus) {
            updateEffectState();
        } else {
            this.mHoverEventHelper.handleHoverExit(0.0f, 0.0f);
        }
    }

    private void updateEffectState() {
        updateEffectEnableState();
        updateHoverStyle();
    }

    public void setShadowDimension(int width, int height) {
        this.mHoverEventHelper.setShadowDimension(width, height);
    }

    private void updateEffectEnableState() {
        int value = getValueFromSettingSecure(this.mParent.getContext(), HOVER_EFFECT_STATE, 1);
        this.mEffectEnable = value == 1;
    }

    private void updateHoverStyle() {
        int value = getValueFromSettingSecure(this.mParent.getContext(), HOVER_EFFECT_POINTER, 1);
        this.mHoverEventHelper.setPointerStyle(value);
    }

    public void destroyEffect() {
        this.mHoverEventHelper.destroy();
    }

    public void dispatchTouchEvent(MotionEvent event) {
        if (!shouldDispatch(event) || !this.mEffectEnable) {
            return;
        }
        int action = event.getAction();
        float[] coordinates = getRelativeCoordinates(event.getRawX(), event.getRawY());
        float x = coordinates[0];
        float y = coordinates[1];
        switch (action) {
            case 0:
                this.mHoverEventHelper.handleActionDown(x, y);
                break;
            case 1:
            case 3:
                this.mHoverEventHelper.handleActionUp(x, y);
                break;
            case 2:
                this.mHoverEventHelper.handleActionMove(x, y, x - this.mLastX, y - this.mLastY);
                break;
        }
        this.mLastX = x;
        this.mLastY = y;
    }

    public void dispatchHoverEvent(MotionEvent event) {
        if (!shouldDispatch(event) || !this.mEffectEnable) {
            return;
        }
        int action = event.getAction();
        float[] coordinates = getRelativeCoordinates(event.getRawX(), event.getRawY());
        float x = coordinates[0];
        float y = coordinates[1];
        switch (action) {
            case 7:
                this.mHoverEventHelper.handleHoverMove(x, y, x - this.mLastX, y - this.mLastY);
                break;
            case 9:
                this.mHoverEventHelper.handleHoverEnter(x, y);
                break;
            case 10:
                this.mHoverEventHelper.handleHoverExit(x, y);
                break;
        }
        this.mLastX = x;
        this.mLastY = y;
    }

    private float[] getRelativeCoordinates(float rawX, float rawY) {
        int[] location = new int[2];
        this.mParent.getLocationOnScreen(location);
        float[] result = {rawX - location[0], rawY - location[1]};
        return result;
    }

    private boolean shouldDispatch(MotionEvent event) {
        return this.mHoverEventHelper != null && event.isFromSource(8194);
    }

    private static int getValueFromSettingSecure(Context context, String name, int defValue) {
        ContentResolver resolver = context.getContentResolver();
        try {
            return Settings.Secure.getInt(resolver, name);
        } catch (Settings.SettingNotFoundException e) {
            return defValue;
        }
    }
}
