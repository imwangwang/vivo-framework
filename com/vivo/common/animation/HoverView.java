package com.vivo.common.animation;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.PointerIcon;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.ImageView;
import com.vivo.common.provider.Calendar;

/* loaded from: classes.dex */
public class HoverView extends ImageView {
    private static final int STYLE_ARROW_DARK = 3;
    private static final int STYLE_ARROW_LIGHT = 4;
    private static final int STYLE_CIRCLE_DARK = 1;
    private static final int STYLE_CIRCLE_LIGHT = 2;
    private boolean first;
    private boolean inAnimation;
    private int mBackgroundColor;
    private Context mContext;
    private HoverShape mCurrentShape;
    protected float mDarkAlphaEnd;
    protected float mDarkAlphaStart;
    private ObjectAnimator mDownAnimator;
    private ValueAnimator mEnterAnimator;
    private ValueAnimator mExitAnimator;
    private HoverShape mInnerShape;
    private final PathInterpolator mInterpolator;
    private int mLastX;
    private int mLastY;
    protected float mNormalAlphaEnd;
    protected float mNormalAlphaStart;
    private HoverShape mOuterShape;
    private Paint mPaint;
    private final ViewGroup mParent;
    private int mPivotX;
    private int mPivotY;
    private int mPointerStyle;
    private ObjectAnimator mUpAnimator;

    public HoverView(Context context, ViewGroup parent) {
        super(context);
        this.first = true;
        this.inAnimation = false;
        this.mNormalAlphaStart = 0.08f;
        this.mNormalAlphaEnd = 0.15f;
        this.mDarkAlphaStart = 0.12f;
        this.mDarkAlphaEnd = 0.08f;
        this.mPointerStyle = 1;
        this.mInterpolator = new PathInterpolator(0.1f, 0.17f, 0.29f, 1.0f);
        this.mContext = context;
        this.mInnerShape = new HoverShape();
        this.mOuterShape = new HoverShape();
        this.mCurrentShape = new HoverShape();
        this.mBackgroundColor = this.mContext.getColor(50856269);
        this.mParent = parent;
        initPaint();
        setNightMode(0);
    }

    private void setInnerShape(HoverShape shape) {
        this.mInnerShape = shape;
    }

    private void setOuterShape(HoverShape shape) {
        this.mOuterShape = shape;
    }

    private void initPaint() {
        this.mPaint = new Paint(1);
        this.mPaint.setDither(true);
        this.mPaint.setStrokeWidth(5.0f);
        this.mPaint.setStyle(Paint.Style.FILL);
        this.mPaint.setColor(this.mBackgroundColor);
    }

    public void setPivot(int x, int y) {
        this.mPivotX = x;
        this.mPivotY = y;
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onDraw(Canvas canvas) {
        if (this.first) {
            canvas.drawCircle(this.mOuterShape.radius, this.mOuterShape.radius, this.mOuterShape.radius, this.mPaint);
            this.first = false;
        } else {
            canvas.drawRoundRect(this.mPivotX - (this.mCurrentShape.width / 2.0f), this.mPivotY - (this.mCurrentShape.height / 2.0f), this.mPivotX + (this.mCurrentShape.width / 2.0f), this.mPivotY + (this.mCurrentShape.height / 2.0f), this.mCurrentShape.radius, this.mCurrentShape.radius, this.mPaint);
        }
    }

    public void init(Rect hoverRegion, int radius) {
        setOuterShape(new HoverShape(hoverRegion.width(), hoverRegion.height(), radius, 0.5546577f));
        layout(hoverRegion.left, hoverRegion.top, hoverRegion.right, hoverRegion.bottom);
        setAlpha(this.mOuterShape.alpha);
    }

    public void enter(int x, int y, int radius, Rect hoverRegion, Rect target) {
        this.mPaint.setColor(this.mBackgroundColor);
        setInnerShape(new HoverShape(hoverRegion.width(), hoverRegion.height(), radius, isDarkMode() ? this.mDarkAlphaStart : this.mNormalAlphaStart));
        int width = hoverRegion.width() / 2;
        int height = hoverRegion.height() / 2;
        setPivot(width, height);
        layout(x - width, y - height, x + width, y + height);
        setEnterAnimator(x, y, hoverRegion, target).start();
    }

    public void exit(int deltaX, int deltaY, Rect hoverRegion) {
        this.mPaint.setColor(this.mBackgroundColor);
        setExitAnimator(deltaX, deltaY, hoverRegion).start();
    }

    public void actionDown(int x, int y) {
        setDownAnimator().start();
    }

    public void actionUp(int x, int y) {
        setUpAnimator().start();
    }

    public boolean isInAnimation() {
        return this.inAnimation;
    }

    public boolean needHidePointer() {
        return this.mPointerStyle == 1 || this.mPointerStyle == 2;
    }

    public void endAnimator() {
        if (this.mEnterAnimator != null && this.mEnterAnimator.isRunning()) {
            this.mEnterAnimator.end();
        }
        if (this.mExitAnimator != null && this.mExitAnimator.isRunning()) {
            this.mExitAnimator.end();
        }
    }

    public void setPointerStyle(int style) {
        this.mPointerStyle = style;
    }

    private ValueAnimator setEnterAnimator(int x, int y, final Rect hoverRegion, Rect target) {
        int fromRadius;
        int fromPositionX;
        int fromRadius2;
        float fromAlpha;
        int fromWidth;
        float[] to;
        int fromArrow;
        int fromArrow2;
        char c;
        char c2;
        final float[] from = new float[3];
        float[] to2 = new float[3];
        final float[] hsv = new float[3];
        Color.colorToHSV(this.mContext.getColor(50856268), from);
        Color.colorToHSV(this.mContext.getColor(50856269), to2);
        int fromWidth2 = this.mOuterShape.width;
        int fromHeight = this.mOuterShape.height;
        int fromRadius3 = this.mOuterShape.radius;
        float fromAlpha2 = this.mOuterShape.alpha;
        if (this.mPointerStyle == 3 || this.mPointerStyle == 4) {
            fromAlpha2 = 0.0f;
            fromWidth2 = this.mInnerShape.width;
            fromHeight = this.mInnerShape.height;
            fromRadius3 = this.mInnerShape.radius;
        }
        int fromWidth3 = fromWidth2;
        if (this.mExitAnimator == null || !this.mExitAnimator.isRunning()) {
            int fromHeight2 = fromHeight;
            fromRadius = fromRadius3;
            fromPositionX = x;
            fromRadius2 = fromHeight2;
            fromAlpha = fromAlpha2;
            fromWidth = fromWidth3;
            to = to2;
            fromArrow = 9;
            fromArrow2 = y;
        } else {
            fromPositionX = ((Integer) this.mExitAnimator.getAnimatedValue("positionX")).intValue();
            int fromPositionY = ((Integer) this.mExitAnimator.getAnimatedValue("positionY")).intValue();
            int fromWidth4 = ((Integer) this.mExitAnimator.getAnimatedValue("width")).intValue();
            int fromHeight3 = ((Integer) this.mExitAnimator.getAnimatedValue("height")).intValue();
            int fromRadius4 = ((Integer) this.mExitAnimator.getAnimatedValue("radius")).intValue();
            float fromAlpha3 = ((Float) this.mExitAnimator.getAnimatedValue("alpha")).floatValue();
            int fromArrow3 = ((Integer) this.mExitAnimator.getAnimatedValue("arrow")).intValue();
            this.mExitAnimator.cancel();
            fromRadius = fromRadius4;
            fromRadius2 = fromHeight3;
            fromAlpha = fromAlpha3;
            fromWidth = fromWidth4;
            to = to2;
            fromArrow = fromArrow3;
            fromArrow2 = fromPositionY;
        }
        PropertyValuesHolder positionX = PropertyValuesHolder.ofInt("positionX", fromPositionX, target.centerX());
        PropertyValuesHolder positionY = PropertyValuesHolder.ofInt("positionY", fromArrow2, target.centerY());
        PropertyValuesHolder width = PropertyValuesHolder.ofInt("width", fromWidth, this.mInnerShape.width);
        PropertyValuesHolder height = PropertyValuesHolder.ofInt("height", fromRadius2, this.mInnerShape.height);
        PropertyValuesHolder radius = PropertyValuesHolder.ofInt("radius", fromRadius, this.mInnerShape.radius);
        PropertyValuesHolder alpha = PropertyValuesHolder.ofFloat("alpha", fromAlpha, this.mInnerShape.alpha);
        PropertyValuesHolder color = PropertyValuesHolder.ofFloat(Calendar.CalendarsColumns.COLOR, 0.0f, 1.0f);
        PropertyValuesHolder arrow = PropertyValuesHolder.ofInt("arrow", fromArrow, 1);
        if (this.mEnterAnimator == null) {
            this.mEnterAnimator = new ValueAnimator();
            this.mEnterAnimator.setInterpolator(this.mInterpolator);
            this.mEnterAnimator.setDuration(150L);
            c2 = 2;
            c = 1;
            final float[] fArr = to;
            this.mEnterAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.animation.HoverView.1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator animation) {
                    if (HoverView.this.mPointerStyle == 2) {
                        hsv[0] = from[0] + ((fArr[0] - from[0]) * animation.getAnimatedFraction());
                        hsv[1] = from[1] + ((fArr[1] - from[1]) * animation.getAnimatedFraction());
                        hsv[2] = from[2] + ((fArr[2] - from[2]) * animation.getAnimatedFraction());
                        HoverView.this.mPaint.setColor(Color.HSVToColor(hsv));
                    }
                    if (HoverView.this.mPointerStyle == 3 || HoverView.this.mPointerStyle == 4) {
                        int arrow2 = ((Integer) animation.getAnimatedValue("arrow")).intValue();
                        HoverView.this.setPointerIcon(HoverView.this.mContext, HoverView.this.mParent, arrow2, HoverView.this.mPointerStyle == 3);
                    }
                    int offsetX = ((Integer) animation.getAnimatedValue("positionX")).intValue() - hoverRegion.centerX();
                    int offsetY = ((Integer) animation.getAnimatedValue("positionY")).intValue() - hoverRegion.centerY();
                    HoverView.this.mCurrentShape.width = ((Integer) animation.getAnimatedValue("width")).intValue();
                    HoverView.this.mCurrentShape.height = ((Integer) animation.getAnimatedValue("height")).intValue();
                    HoverView.this.mCurrentShape.radius = ((Integer) animation.getAnimatedValue("radius")).intValue();
                    HoverView.this.mCurrentShape.alpha = ((Float) animation.getAnimatedValue("alpha")).floatValue();
                    hoverRegion.offset(offsetX, offsetY);
                    HoverView.this.layout(hoverRegion.left, hoverRegion.top, hoverRegion.right, hoverRegion.bottom);
                    HoverView.this.setAlpha(HoverView.this.mCurrentShape.alpha);
                    HoverView.this.invalidate();
                }
            });
            this.mEnterAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.common.animation.HoverView.2
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animation) {
                    HoverView.this.setVisibility(0);
                    if (HoverView.this.mPointerStyle == 1 || HoverView.this.mPointerStyle == 2) {
                        HoverView.this.mParent.interceptPointerIcon(true);
                        HoverView.this.mParent.setPointerIcon(PointerIcon.getSystemIcon(HoverView.this.mContext, 0));
                    }
                    HoverView.this.inAnimation = true;
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animation) {
                    if (HoverView.this.mPointerStyle == 3 || HoverView.this.mPointerStyle == 4) {
                        HoverView.this.mParent.interceptPointerIcon(true);
                        HoverView.this.mParent.setPointerIcon(PointerIcon.getSystemIcon(HoverView.this.mContext, 0));
                    }
                    HoverView.this.inAnimation = false;
                }
            });
        } else {
            c = 1;
            c2 = 2;
        }
        ValueAnimator valueAnimator = this.mEnterAnimator;
        PropertyValuesHolder[] propertyValuesHolderArr = new PropertyValuesHolder[8];
        propertyValuesHolderArr[0] = positionX;
        propertyValuesHolderArr[c] = positionY;
        propertyValuesHolderArr[c2] = width;
        propertyValuesHolderArr[3] = height;
        propertyValuesHolderArr[4] = radius;
        propertyValuesHolderArr[5] = alpha;
        propertyValuesHolderArr[6] = color;
        propertyValuesHolderArr[7] = arrow;
        valueAnimator.setValues(propertyValuesHolderArr);
        return this.mEnterAnimator;
    }

    private ValueAnimator setExitAnimator(int x, int y, final Rect hoverRegion) {
        int fromRadius;
        int fromPositionX;
        int fromRadius2;
        float fromAlpha;
        int fromWidth;
        float[] to;
        int fromArrow;
        int fromArrow2;
        int toHeight;
        float toAlpha;
        int toRadius;
        int toRadius2;
        char c;
        char c2;
        final float[] from = new float[3];
        float[] to2 = new float[3];
        final float[] hsv = new float[3];
        Color.colorToHSV(this.mContext.getColor(50856269), from);
        Color.colorToHSV(this.mContext.getColor(50856268), to2);
        int fromPositionX2 = hoverRegion.centerX();
        int fromPositionY = hoverRegion.centerY();
        int fromWidth2 = this.mInnerShape.width;
        int fromHeight = this.mInnerShape.height;
        int fromRadius3 = this.mInnerShape.radius;
        float fromAlpha2 = this.mInnerShape.alpha;
        if (this.mEnterAnimator != null && this.mEnterAnimator.isRunning()) {
            fromPositionX = ((Integer) this.mEnterAnimator.getAnimatedValue("positionX")).intValue();
            int fromPositionY2 = ((Integer) this.mEnterAnimator.getAnimatedValue("positionY")).intValue();
            int fromWidth3 = ((Integer) this.mEnterAnimator.getAnimatedValue("width")).intValue();
            int fromHeight2 = ((Integer) this.mEnterAnimator.getAnimatedValue("height")).intValue();
            int fromRadius4 = ((Integer) this.mEnterAnimator.getAnimatedValue("radius")).intValue();
            float fromAlpha3 = ((Float) this.mEnterAnimator.getAnimatedValue("alpha")).floatValue();
            int fromArrow3 = ((Integer) this.mEnterAnimator.getAnimatedValue("arrow")).intValue();
            this.mEnterAnimator.cancel();
            fromRadius = fromRadius4;
            fromRadius2 = fromHeight2;
            fromAlpha = fromAlpha3;
            fromWidth = fromWidth3;
            to = to2;
            fromArrow = fromArrow3;
            fromArrow2 = fromPositionY2;
        } else {
            fromRadius = fromRadius3;
            fromPositionX = fromPositionX2;
            fromRadius2 = fromHeight;
            fromAlpha = fromAlpha2;
            fromWidth = fromWidth2;
            to = to2;
            fromArrow = 0;
            fromArrow2 = fromPositionY;
        }
        this.mLastX = fromPositionX;
        this.mLastY = fromArrow2;
        int toWidth = this.mOuterShape.width;
        int toHeight2 = this.mOuterShape.height;
        int toRadius3 = this.mOuterShape.radius;
        float toAlpha2 = this.mOuterShape.alpha;
        if (this.mPointerStyle != 3 && this.mPointerStyle != 4) {
            toRadius2 = toWidth;
            toHeight = toHeight2;
            toRadius = toRadius3;
            toAlpha = toAlpha2;
        } else {
            int toWidth2 = this.mInnerShape.width;
            toHeight = this.mInnerShape.height;
            int toRadius4 = this.mInnerShape.radius;
            toAlpha = 0.0f;
            toRadius = toRadius4;
            toRadius2 = toWidth2;
        }
        int fromArrow4 = fromArrow;
        PropertyValuesHolder positionX = PropertyValuesHolder.ofInt("positionX", fromPositionX, x);
        PropertyValuesHolder positionY = PropertyValuesHolder.ofInt("positionY", fromArrow2, y);
        PropertyValuesHolder width = PropertyValuesHolder.ofInt("width", fromWidth, toRadius2);
        PropertyValuesHolder height = PropertyValuesHolder.ofInt("height", fromRadius2, toHeight);
        PropertyValuesHolder radius = PropertyValuesHolder.ofInt("radius", fromRadius, toRadius);
        PropertyValuesHolder alpha = PropertyValuesHolder.ofFloat("alpha", fromAlpha, toAlpha);
        PropertyValuesHolder color = PropertyValuesHolder.ofFloat(Calendar.CalendarsColumns.COLOR, 0.0f, 1.0f);
        PropertyValuesHolder arrow = PropertyValuesHolder.ofInt("arrow", fromArrow4, 7);
        if (this.mExitAnimator == null) {
            this.mExitAnimator = new ValueAnimator();
            this.mExitAnimator.setInterpolator(this.mInterpolator);
            this.mExitAnimator.setDuration(150L);
            c = 7;
            c2 = 2;
            final float[] fArr = to;
            this.mExitAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.animation.HoverView.3
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public void onAnimationUpdate(ValueAnimator animation) {
                    if (HoverView.this.mPointerStyle == 2) {
                        hsv[0] = from[0] + ((fArr[0] - from[0]) * animation.getAnimatedFraction());
                        hsv[1] = from[1] + ((fArr[1] - from[1]) * animation.getAnimatedFraction());
                        hsv[2] = from[2] + ((fArr[2] - from[2]) * animation.getAnimatedFraction());
                        HoverView.this.mPaint.setColor(Color.HSVToColor(hsv));
                    }
                    if (HoverView.this.mPointerStyle == 3 || HoverView.this.mPointerStyle == 4) {
                        int arrow2 = ((Integer) animation.getAnimatedValue("arrow")).intValue();
                        HoverView.this.setPointerIcon(HoverView.this.mContext, HoverView.this.mParent, arrow2, HoverView.this.mPointerStyle == 3);
                    }
                    int positionX2 = ((Integer) animation.getAnimatedValue("positionX")).intValue();
                    int positionY2 = ((Integer) animation.getAnimatedValue("positionY")).intValue();
                    int offsetX = positionX2 - HoverView.this.mLastX;
                    int offsetY = positionY2 - HoverView.this.mLastY;
                    HoverView.this.mLastX = positionX2;
                    HoverView.this.mLastY = positionY2;
                    HoverView.this.mCurrentShape.width = ((Integer) animation.getAnimatedValue("width")).intValue();
                    HoverView.this.mCurrentShape.height = ((Integer) animation.getAnimatedValue("height")).intValue();
                    HoverView.this.mCurrentShape.radius = ((Integer) animation.getAnimatedValue("radius")).intValue();
                    HoverView.this.mCurrentShape.alpha = ((Float) animation.getAnimatedValue("alpha")).floatValue();
                    hoverRegion.offset(offsetX, offsetY);
                    HoverView.this.layout(hoverRegion.left, hoverRegion.top, hoverRegion.right, hoverRegion.bottom);
                    HoverView.this.setAlpha(HoverView.this.mCurrentShape.alpha);
                    HoverView.this.invalidate();
                }
            });
            this.mExitAnimator.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.common.animation.HoverView.4
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationStart(Animator animation) {
                    HoverView.this.inAnimation = true;
                }

                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animation) {
                    HoverView.this.mParent.interceptPointerIcon(false);
                    HoverView.this.mParent.setPointerIcon(PointerIcon.getSystemIcon(HoverView.this.mContext, 1000));
                    HoverView.this.setVisibility(4);
                    HoverView.this.inAnimation = false;
                }
            });
        } else {
            c = 7;
            c2 = 2;
        }
        ValueAnimator valueAnimator = this.mExitAnimator;
        PropertyValuesHolder[] propertyValuesHolderArr = new PropertyValuesHolder[8];
        propertyValuesHolderArr[0] = positionX;
        propertyValuesHolderArr[1] = positionY;
        propertyValuesHolderArr[c2] = width;
        propertyValuesHolderArr[3] = height;
        propertyValuesHolderArr[4] = radius;
        propertyValuesHolderArr[5] = alpha;
        propertyValuesHolderArr[6] = color;
        propertyValuesHolderArr[c] = arrow;
        valueAnimator.setValues(propertyValuesHolderArr);
        return this.mExitAnimator;
    }

    private ObjectAnimator setDownAnimator() {
        float fromScaleXValue = 1.0f;
        float fromScaleYValue = 1.0f;
        float fromAlphaValue = isDarkMode() ? this.mDarkAlphaStart : this.mNormalAlphaStart;
        if (this.mUpAnimator != null && this.mUpAnimator.isRunning()) {
            fromScaleXValue = ((Float) this.mUpAnimator.getAnimatedValue("scaleX")).floatValue();
            fromScaleYValue = ((Float) this.mUpAnimator.getAnimatedValue("scaleY")).floatValue();
            fromAlphaValue = ((Float) this.mUpAnimator.getAnimatedValue("alpha")).floatValue();
            this.mUpAnimator.cancel();
        }
        PropertyValuesHolder scaleX = PropertyValuesHolder.ofFloat("scaleX", fromScaleXValue, 0.92f);
        PropertyValuesHolder scaleY = PropertyValuesHolder.ofFloat("scaleY", fromScaleYValue, 0.92f);
        PropertyValuesHolder alpha = PropertyValuesHolder.ofFloat("alpha", fromAlphaValue, isDarkMode() ? this.mDarkAlphaEnd : this.mNormalAlphaEnd);
        if (this.mDownAnimator == null) {
            this.mDownAnimator = ObjectAnimator.ofPropertyValuesHolder(this, scaleX, scaleY, alpha);
            this.mDownAnimator.setInterpolator(this.mInterpolator);
            this.mDownAnimator.setDuration(150L);
        } else {
            this.mDownAnimator.setValues(scaleX, scaleY, alpha);
        }
        return this.mDownAnimator;
    }

    private ObjectAnimator setUpAnimator() {
        float fromScaleXValue = 0.92f;
        float fromScaleYValue = 0.92f;
        float fromAlphaValue = isDarkMode() ? this.mDarkAlphaEnd : this.mNormalAlphaEnd;
        if (this.mDownAnimator != null && this.mDownAnimator.isRunning()) {
            fromScaleXValue = ((Float) this.mDownAnimator.getAnimatedValue("scaleX")).floatValue();
            fromScaleYValue = ((Float) this.mDownAnimator.getAnimatedValue("scaleY")).floatValue();
            fromAlphaValue = ((Float) this.mDownAnimator.getAnimatedValue("alpha")).floatValue();
            this.mDownAnimator.cancel();
        }
        PropertyValuesHolder scaleX = PropertyValuesHolder.ofFloat("scaleX", fromScaleXValue, 1.0f);
        PropertyValuesHolder scaleY = PropertyValuesHolder.ofFloat("scaleY", fromScaleYValue, 1.0f);
        PropertyValuesHolder alpha = PropertyValuesHolder.ofFloat("alpha", fromAlphaValue, isDarkMode() ? this.mDarkAlphaStart : this.mNormalAlphaStart);
        if (this.mUpAnimator == null) {
            this.mUpAnimator = ObjectAnimator.ofPropertyValuesHolder(this, scaleX, scaleY, alpha);
            this.mUpAnimator.setInterpolator(this.mInterpolator);
            this.mUpAnimator.setDuration(150L);
        } else {
            this.mUpAnimator.setValues(scaleX, scaleY, alpha);
        }
        return this.mUpAnimator;
    }

    private boolean isDarkMode() {
        return (this.mContext.getResources().getConfiguration().uiMode & 48) == 32;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setPointerIcon(Context context, View target, int value, boolean dark) {
        Bitmap bitmap = getBitmap(context, value, dark);
        target.setPointerIcon(PointerIcon.create(bitmap, 0.0f, 0.0f));
    }

    private static Bitmap getBitmap(Context context, int value, boolean dark) {
        int vectorRes = 50464284;
        switch (value) {
            case 1:
                if (!dark) {
                    vectorRes = 50464293;
                    break;
                }
                break;
            case 2:
                if (!dark) {
                    vectorRes = 50464294;
                    break;
                } else {
                    vectorRes = 50464285;
                    break;
                }
            case 3:
                if (!dark) {
                    vectorRes = 50464295;
                    break;
                } else {
                    vectorRes = 50464286;
                    break;
                }
            case 4:
                if (!dark) {
                    vectorRes = 50464296;
                    break;
                } else {
                    vectorRes = 50464287;
                    break;
                }
            case 5:
                if (!dark) {
                    vectorRes = 50464297;
                    break;
                } else {
                    vectorRes = 50464288;
                    break;
                }
            case 6:
                if (!dark) {
                    vectorRes = 50464298;
                    break;
                } else {
                    vectorRes = 50464289;
                    break;
                }
            case 7:
                if (!dark) {
                    vectorRes = 50464299;
                    break;
                } else {
                    vectorRes = 50464290;
                    break;
                }
            case 8:
                if (!dark) {
                    vectorRes = 50464300;
                    break;
                } else {
                    vectorRes = 50464291;
                    break;
                }
            case 9:
                if (!dark) {
                    vectorRes = 50464301;
                    break;
                } else {
                    vectorRes = 50464292;
                    break;
                }
            default:
                if (!dark) {
                    vectorRes = 50464293;
                    break;
                }
                break;
        }
        Drawable drawable = context.getDrawable(vectorRes);
        Bitmap bitmap = null;
        if (drawable == null) {
            return null;
        }
        try {
            bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
            drawable.draw(canvas);
            return bitmap;
        } catch (Exception e) {
            e.printStackTrace();
            return bitmap;
        }
    }

    private class HoverShape {
        public float alpha;
        public int height;
        public int radius;
        public int width;

        public HoverShape() {
        }

        public HoverShape(float alpha) {
            this.alpha = alpha;
        }

        public HoverShape(int width, int height, int radius, float alpha) {
            this.width = width;
            this.height = height;
            this.radius = radius;
            this.alpha = alpha;
        }
    }
}
