package com.vivo.alphaindex;

import android.R;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Checkable;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import vivo.app.VivoFrameworkFactory;
import vivo.app.themeicon.AbsThemeIconManager;

/* loaded from: classes.dex */
public class ToastThumb extends ThumbSelector {
    private int mAlphabetPos;
    private Context mContext;
    private Handler mDelayHandler;
    private DelayedToast mDelayedToast;
    private int mHeight;
    private boolean mIsShowTipsWindow;
    private boolean mIsShowToast;
    private boolean mIsToastDelayed;
    private int mPrimaryColor;
    private Resources mResources;
    ScrollView mScrollView;
    private OnToastShow mShowListener;
    private AbsThemeIconManager mThemeIconManager;
    private HashMap<String, ArrayList<String>> mTipsData;
    private int mTipsShowX;
    private int mTipsShowY;
    private Drawable mTipsTextBackground;
    private ColorStateList mTipsTextColor;
    private int mTipsTextSize;
    private LinearLayout mTipsView;
    private PopupWindow mTipsWindow;
    private Drawable mTipsWindowBackground;
    private float mTipsWindowElevation;
    private int mTipsWindowMaxHeight;
    private long mToastDelayTime;
    private int mToastShowX;
    private int mToastShowY;
    private ToastText mToastTextView;
    private FrameLayout mToastView;
    private PopupWindow mToastWindow;
    private int mToastWindowHeight;
    private int mWidth;

    public interface OnToastShow {
        View getView(ToastThumb toastThumb, int i);
    }

    public ToastThumb(Context context) {
        this(context, null);
    }

    public ToastThumb(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mToastWindow = null;
        this.mToastView = null;
        this.mShowListener = null;
        this.mAlphabetPos = 0;
        this.mToastShowX = 30;
        this.mToastShowY = 40;
        this.mWidth = 0;
        this.mHeight = 0;
        this.mIsShowToast = false;
        this.mContext = null;
        this.mIsToastDelayed = false;
        this.mToastDelayTime = 0L;
        this.mDelayHandler = new Handler();
        this.mDelayedToast = new DelayedToast();
        this.mToastTextView = null;
        this.mThemeIconManager = null;
        this.mResources = null;
        this.mTipsTextSize = 0;
        this.mTipsTextColor = null;
        this.mTipsTextBackground = null;
        this.mTipsWindowBackground = null;
        this.mToastWindowHeight = 0;
        this.mTipsWindowMaxHeight = 0;
        this.mTipsData = new HashMap<>();
        this.mTipsWindow = null;
        this.mTipsView = null;
        this.mTipsWindowElevation = 15.0f;
        this.mScrollView = null;
        this.mTipsShowX = 30;
        this.mTipsShowY = 40;
        this.mIsShowTipsWindow = false;
        this.mContext = context;
        this.mToastShowX = (int) (context.getResources().getDisplayMetrics().density * 24.0f);
        this.mToastShowY = (int) (context.getResources().getDisplayMetrics().density * 40.0f);
        this.mToastView = new FrameLayout(context);
        this.mToastWindow = new PopupWindow(this.mToastView, -2, -2);
        this.mToastWindow.setAnimationStyle(0);
        initThemeIconManager();
        this.mResources = context.getResources();
        this.mToastWindowHeight = this.mResources.getDimensionPixelOffset(51119197);
        this.mTipsTextSize = this.mResources.getDimensionPixelOffset(51119201);
        this.mTipsTextColor = this.mResources.getColorStateList(50856375);
        this.mTipsTextBackground = this.mResources.getDrawable(50465804);
        this.mTipsWindowMaxHeight = this.mResources.getDimensionPixelOffset(51119200) * 10;
        this.mTipsShowX = (int) (this.mResources.getDisplayMetrics().density * 24.0f);
        this.mTipsShowY = ((int) (this.mResources.getDisplayMetrics().density * 40.0f)) + this.mToastWindowHeight + ((int) (this.mResources.getDisplayMetrics().density * 4.0f));
        this.mTipsView = new LinearLayout(context);
        this.mTipsView.setOrientation(1);
        this.mTipsView.setGravity(17);
        this.mScrollView = new ScrollView(context);
        this.mScrollView.setVerticalScrollBarEnabled(false);
        this.mScrollView.addView(this.mTipsView, -2, -2);
        this.mTipsWindowBackground = this.mResources.getDrawable(50465803);
        this.mScrollView.setBackgroundDrawable(this.mTipsWindowBackground);
        this.mScrollView.setElevation(this.mTipsWindowElevation);
        this.mScrollView.setPadding(0, (int) (this.mResources.getDisplayMetrics().density * 1.0f), 0, (int) (this.mResources.getDisplayMetrics().density * 1.0f));
        this.mScrollView.setNightMode(0);
        this.mTipsWindow = new PopupWindow(this.mScrollView);
        this.mTipsWindow.setAnimationStyle(0);
        this.mToastTextView = new ToastText(this.mContext);
        setShowListener(this.mToastTextView);
    }

    private class DelayedToast implements Runnable {
        private DelayedToast() {
        }

        @Override // java.lang.Runnable
        public void run() {
            if (ToastThumb.this.mToastWindow.isShowing() && ToastThumb.this.mIsToastDelayed) {
                ToastThumb.this.mToastWindow.dismiss();
            }
            if (ToastThumb.this.mTipsWindow.isShowing() && ToastThumb.this.mIsToastDelayed) {
                ToastThumb.this.mTipsWindow.dismiss();
            }
        }
    }

    @Override // com.vivo.alphaindex.ThumbSelector, android.widget.ImageView, android.view.View
    protected void onDetachedFromWindow() {
        if (this.mIsToastDelayed) {
            this.mDelayHandler.removeCallbacks(this.mDelayedToast);
        }
        super.onDetachedFromWindow();
    }

    @Override // com.vivo.alphaindex.ThumbSelector
    protected void setOnTouchEvent(MotionEvent event, int alphabetPos) {
        super.setOnTouchEvent(event, alphabetPos);
        switch (event.getAction()) {
            case 0:
            case 2:
                if (alphabetPos >= 0) {
                    this.mAlphabetPos = alphabetPos;
                    if (!isShow()) {
                        show();
                        break;
                    } else {
                        update();
                        break;
                    }
                }
                break;
            case 1:
            case 3:
                dismiss();
                break;
        }
    }

    @Override // com.vivo.alphaindex.ThumbSelector, android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        this.mHeight = bottom - top;
        this.mWidth = right - left;
        super.onLayout(changed, left, top, right, bottom);
        update();
    }

    private boolean isShow() {
        return this.mToastWindow.isShowing();
    }

    private void show() {
        int[] location = new int[2];
        setToastContent();
        transToastLocation(location);
        int[] tipsWindow_location = new int[2];
        transTipsLocation(tipsWindow_location);
        if (this.mIsShowToast) {
            if (!isShow()) {
                this.mToastWindow.showAsDropDown(this, location[0], location[1]);
            }
            if (this.mIsShowTipsWindow && !isTipsWindowShow()) {
                this.mTipsView.measure(0, 0);
                this.mTipsWindow.setWidth(this.mTipsView.getMeasuredWidth());
                int TipsWindowHeight = this.mTipsView.getMeasuredHeight() > this.mTipsWindowMaxHeight ? this.mTipsWindowMaxHeight : this.mTipsView.getMeasuredHeight();
                this.mTipsWindow.setHeight(((int) (this.mResources.getDisplayMetrics().density * 2.0f)) + TipsWindowHeight);
                this.mTipsWindow.showAsDropDown(this, tipsWindow_location[0], tipsWindow_location[1]);
            }
            if (this.mIsToastDelayed) {
                this.mDelayHandler.removeCallbacks(this.mDelayedToast);
                this.mDelayHandler.postDelayed(this.mDelayedToast, this.mToastDelayTime);
                return;
            }
            return;
        }
        dismiss();
    }

    private void update() {
        int[] location = new int[2];
        setToastContent();
        transToastLocation(location);
        int[] tipsWindow_location = new int[2];
        transTipsLocation(tipsWindow_location);
        if (this.mIsShowToast) {
            if (isShow()) {
                this.mToastWindow.update(this, location[0], location[1], -1, -1);
                if (this.mIsShowTipsWindow) {
                    this.mTipsView.measure(0, 0);
                    this.mTipsWindow.setWidth(this.mTipsView.getMeasuredWidth());
                    int TipsWindowHeight = this.mTipsView.getMeasuredHeight() > this.mTipsWindowMaxHeight ? this.mTipsWindowMaxHeight : this.mTipsView.getMeasuredHeight();
                    this.mTipsWindow.setHeight(((int) (this.mResources.getDisplayMetrics().density * 2.0f)) + TipsWindowHeight);
                    if (isTipsWindowShow()) {
                        this.mTipsWindow.update(this, tipsWindow_location[0], tipsWindow_location[1], -1, -1);
                    } else {
                        this.mTipsWindow.showAsDropDown(this, tipsWindow_location[0], tipsWindow_location[1]);
                    }
                } else {
                    this.mTipsWindow.dismiss();
                }
                if (this.mIsToastDelayed) {
                    this.mDelayHandler.removeCallbacks(this.mDelayedToast);
                    this.mDelayHandler.postDelayed(this.mDelayedToast, this.mToastDelayTime);
                    return;
                }
                return;
            }
            return;
        }
        dismiss();
    }

    private void dismiss() {
        if (this.mToastWindow.isShowing() && !this.mIsToastDelayed) {
            this.mToastWindow.dismiss();
        }
        if (this.mTipsWindow.isShowing() && !this.mIsToastDelayed) {
            this.mTipsWindow.dismiss();
        }
    }

    private void setToastContent() {
        View view;
        this.mIsShowToast = false;
        if (this.mShowListener != null && (view = this.mShowListener.getView(this, this.mAlphabetPos)) != null) {
            this.mToastView.removeAllViews();
            this.mToastView.addView(view, -2, -2);
            this.mIsShowToast = true;
        }
        this.mIsShowTipsWindow = false;
        if (this.mShowListener != null && this.mShowListener.getView(this, this.mAlphabetPos) != null) {
            this.mTipsView.removeAllViews();
            String toasttext = getAlphabetBackup().get(this.mAlphabetPos - getHeader().size());
            if (!this.mTipsData.isEmpty()) {
                for (String str : this.mTipsData.keySet()) {
                    if ((TextUtils.equals(toasttext, "#") && TextUtils.equals(str, "#")) || TextUtils.equals(toasttext.toUpperCase(), str.toUpperCase())) {
                        ArrayList<String> tipslist = this.mTipsData.get(str);
                        if (!tipslist.isEmpty()) {
                            Iterator<String> it = tipslist.iterator();
                            while (it.hasNext()) {
                                String tip = it.next();
                                TipsText tipsView = new TipsText(this.mContext, tip.substring(0, 1));
                                this.mTipsView.addView(tipsView, -2, -2);
                            }
                            this.mIsShowTipsWindow = true;
                        }
                    }
                }
                this.mTipsWindow.setElevation(this.mTipsWindowElevation);
            }
        }
    }

    private void transToastLocation(int[] location) {
        if (location == null) {
            throw new NullPointerException();
        }
        if (getLayoutDirection() == 1) {
            location[0] = Math.abs(this.mToastShowX);
        } else {
            this.mToastView.measure(0, 0);
            location[0] = (-Math.abs(this.mToastShowX)) - this.mToastView.getMeasuredWidth();
        }
        if (this.mHeight >= this.mToastShowY) {
            location[1] = -(this.mHeight - this.mToastShowY);
        } else {
            location[1] = this.mToastShowY - this.mHeight;
        }
    }

    public void dismissToast() {
        if (this.mToastWindow.isShowing()) {
            if (!this.mIsToastDelayed) {
                this.mDelayHandler.removeCallbacks(this.mDelayedToast);
            }
            this.mToastWindow.dismiss();
            this.mTipsWindow.dismiss();
        }
    }

    public void setShowListener(OnToastShow show) {
        this.mShowListener = show;
    }

    public void setToastLocation(int x, int y) {
        this.mToastShowX = x;
        this.mToastShowY = y;
        update();
    }

    public void getToastLocation(int[] pos) {
        if (pos == null) {
            throw new NullPointerException();
        }
        pos[0] = this.mToastShowX;
        pos[1] = this.mToastShowY;
    }

    public void setToastDelayedTime(long milisec) {
        if (milisec > 0) {
            this.mIsToastDelayed = true;
            this.mToastDelayTime = milisec;
        } else {
            this.mIsToastDelayed = false;
        }
    }

    public TextView getToastTextView() {
        return this.mToastTextView;
    }

    private class ToastText extends TextView implements OnToastShow {
        ToastText(Context context) {
            super(context, null, 50397217);
            setNightMode(0);
        }

        @Override // com.vivo.alphaindex.ToastThumb.OnToastShow
        public View getView(ToastThumb view, int pos) {
            if (pos >= view.getHeader().size() && pos < view.getAlphabetBackup().size() + view.getHeader().size()) {
                if (ToastThumb.this.mThemeIconManager != null && (ToastThumb.this.mThemeIconManager.getSystemColorMode() == 1 || ToastThumb.this.mThemeIconManager.getSystemColorMode() == 2)) {
                    ToastThumb.this.mPrimaryColor = ToastThumb.this.mThemeIconManager.getSystemPrimaryColor();
                    if (ToastThumb.this.mPrimaryColor != -1) {
                        setTextColor(-1);
                        if (ToastThumb.this.isLightColor(ToastThumb.this.mPrimaryColor)) {
                            setTextColor(-13421773);
                        }
                    }
                }
                setText(view.getAlphabetBackup().get(pos - view.getHeader().size()));
                return this;
            }
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isLightColor(int color) {
        return Color.red(color) >= 216 && Color.blue(color) >= 216 && Color.green(color) >= 216;
    }

    private void initThemeIconManager() {
        VivoFrameworkFactory vivoFrameworkFactory = VivoFrameworkFactory.getFrameworkFactoryImpl();
        if (vivoFrameworkFactory != null) {
            this.mThemeIconManager = vivoFrameworkFactory.getThemeIconManager();
        }
    }

    private boolean isTipsWindowShow() {
        return this.mTipsWindow.isShowing();
    }

    private void transTipsLocation(int[] location) {
        if (location == null) {
            throw new NullPointerException();
        }
        if (getLayoutDirection() == 1) {
            location[0] = Math.abs(this.mTipsShowX);
        } else {
            this.mTipsView.measure(0, 0);
            location[0] = (-Math.abs(this.mTipsShowX)) - this.mTipsView.getMeasuredWidth();
        }
        if (this.mHeight >= this.mTipsShowY) {
            location[1] = -(this.mHeight - this.mTipsShowY);
        } else {
            location[1] = this.mTipsShowY - this.mHeight;
        }
    }

    private class TipsText extends TextView implements Checkable, View.OnClickListener {
        private boolean mChecked;

        TipsText(Context context, AttributeSet attrs) {
            super(context, attrs);
        }

        TipsText(Context context, String section) {
            super(context, null);
            setLayoutParams(new ViewGroup.LayoutParams(-2, -2));
            setTextSize(0, ToastThumb.this.mTipsTextSize);
            setBackgroundDrawable(ToastThumb.this.mTipsTextBackground);
            setTextColor(ToastThumb.this.mTipsTextColor);
            setGravity(17);
            setClickable(true);
            setText(section);
            setOnClickListener(this);
        }

        @Override // android.widget.TextView, android.view.View
        public int[] onCreateDrawableState(int extraSpace) {
            int[] drawableState = super.onCreateDrawableState(extraSpace + 1);
            if (isChecked()) {
                mergeDrawableStates(drawableState, new int[]{R.attr.state_checked});
            }
            return drawableState;
        }

        @Override // android.widget.Checkable
        public void toggle() {
            setChecked(!this.mChecked);
        }

        @Override // android.widget.Checkable
        public boolean isChecked() {
            return this.mChecked;
        }

        @Override // android.widget.Checkable
        public void setChecked(boolean checked) {
            if (this.mChecked != checked) {
                this.mChecked = checked;
                refreshDrawableState();
            }
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            toggle();
        }
    }

    public HashMap<String, ArrayList<String>> getTipsData() {
        return this.mTipsData;
    }

    public void setTipsData(HashMap<String, ArrayList<String>> data) {
        this.mTipsData.clear();
        if (data != null) {
            for (String str : data.keySet()) {
                this.mTipsData.put(str, data.get(str));
            }
        }
        if (isShow()) {
            update();
        }
    }

    public void getTipsWindowLocation(int[] pos) {
        if (pos == null) {
            throw new NullPointerException();
        }
        pos[0] = this.mTipsShowX;
        pos[1] = this.mTipsShowY;
    }

    public void setTipsWindowLocation(int x, int y) {
        this.mTipsShowX = x;
        this.mTipsShowY = y;
        if (isShow()) {
            update();
        }
    }

    public ColorStateList getTipsTextColor() {
        return this.mTipsTextColor;
    }

    public void setTipsTextColor(ColorStateList color) {
        this.mTipsTextColor = color;
    }

    public void setTipsTextSize(int size) {
        this.mTipsTextSize = size;
        if (isShow()) {
            update();
        }
    }

    public int getTipsTextSize() {
        return this.mTipsTextSize;
    }

    public void setTipsTextBackground(Drawable drawable) {
        this.mTipsTextBackground = drawable;
        if (isShow()) {
            update();
        }
    }

    public void setTipsWindowBackground(Drawable drawable) {
        this.mTipsWindowBackground = drawable;
        if (isShow()) {
            update();
        }
    }

    public void setTipsWindowElevation(float elevation) {
        if (Float.compare(elevation, 120.0f) > 0) {
            this.mTipsWindowElevation = 120.0f;
        } else if (Float.compare(elevation, 5.0f) < 0) {
            this.mTipsWindowElevation = 5.0f;
        } else {
            this.mTipsWindowElevation = elevation;
        }
        if (isShow()) {
            update();
        }
    }

    public void setTipsWindowMaxHeight(int showTextNumber) {
        if (showTextNumber < 1) {
            showTextNumber = 1;
        } else if (showTextNumber > 15) {
            showTextNumber = 15;
        }
        this.mTipsWindowMaxHeight = this.mResources.getDimensionPixelOffset(51119200) * showTextNumber;
    }
}
