package android.graphics.drawable;

import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.DrawableWrapper;
import android.os.Build;
import android.os.SystemProperties;
import android.util.AttributeSet;
import android.view.Gravity;
import com.vivo.common.utils.VLog;
import com.vivo.internal.R;
import java.io.IOException;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/* loaded from: classes.dex */
public class LayoutDrawable extends DrawableWrapper {
    private static final int BASEBOARD_BOUNDS_COLOR = -16777216;
    private static final int BOUNDS_WIDTH = 1;
    private static final boolean DBG = false;
    private static final String DRAW_RECT_BOUNDS_PROP = "debug.draw.bounds";
    private static final String LAYOUT_EFFECT_PROP = "debug.layout.effect";
    private static final String TAG = "LayoutDrawable";
    private static final int WRAPPER_BOUNDS_COLOR = -16711936;
    private boolean DEBUG;
    private int mBoundsWidth;
    private ContentWrapper mContent;
    private boolean mDrawBounds;
    private boolean mGlobalTheme;
    private int mHeight;
    private boolean mLayoutEffect;
    private Paint mPaint;
    private boolean mResolveBounds;
    private LayoutDrawableState mState;
    private int mWidth;

    private interface ContentWrapper {
        void draw(Canvas canvas);

        int getIntrinsicHeight();

        int getIntrinsicWidth();
    }

    public LayoutDrawable() {
        this(new LayoutDrawableState(null, null), null);
    }

    public LayoutDrawable(Drawable dr, int minWidth, int minHeight) {
        this(dr, minWidth, minHeight, minWidth, minHeight);
    }

    public LayoutDrawable(Drawable dr, int minWidth, int minHeight, int requestWidth, int requestHeight) {
        this(new LayoutDrawableState(null, null), null);
        this.mState.mMinWidth = minWidth;
        this.mState.mMinHeight = minHeight;
        this.mState.mRequestWidth = requestWidth;
        this.mState.mRequestHeight = requestHeight;
        setDrawable(dr);
    }

    private LayoutDrawable(LayoutDrawableState state, Resources res) {
        super(state, res);
        this.DEBUG = Build.TYPE.equals("eng");
        this.mDrawBounds = false;
        this.mLayoutEffect = true;
        this.mPaint = null;
        this.mBoundsWidth = 0;
        this.mState = null;
        this.mContent = null;
        this.mResolveBounds = false;
        this.mGlobalTheme = false;
        this.mWidth = 0;
        this.mHeight = 0;
        this.mState = state;
        this.mLayoutEffect = SystemProperties.getBoolean(LAYOUT_EFFECT_PROP, true);
        this.mDrawBounds = SystemProperties.getBoolean(DRAW_RECT_BOUNDS_PROP, false);
        this.DEBUG |= this.mDrawBounds;
        this.mGlobalTheme = Resources.getSystem().getDimension(51118475) == 0.0f;
        setThemeVisible(state.mThemeVisible);
        setThemeEffect(state.mThemeEffect);
        updateLayoutEffect();
        Resources resource = Resources.getSystem();
        this.mBoundsWidth = (int) (resource.getDisplayMetrics().density * 1.0f);
        this.mPaint = new Paint(1);
        this.mPaint.setStyle(Paint.Style.FILL);
    }

    @Override // android.graphics.drawable.DrawableWrapper
    public void setDrawable(Drawable dr) {
        super.setDrawable(dr);
        this.mResolveBounds = true;
    }

    @Override // android.graphics.drawable.DrawableWrapper, android.graphics.drawable.Drawable
    public void inflate(Resources r, XmlPullParser parser, AttributeSet attrs, Resources.Theme theme) throws XmlPullParserException, IOException {
        TypedArray a = obtainAttributes(r, theme, attrs, R.styleable.LayoutDrawable);
        super.inflate(r, parser, attrs, theme);
        updateStateFromTypedArray(a);
        inflateChildElements(r, parser, attrs, theme);
        verifyRequiredAttributes(a);
        a.recycle();
    }

    @Override // android.graphics.drawable.DrawableWrapper, android.graphics.drawable.Drawable
    public void applyTheme(Resources.Theme t) {
        super.applyTheme(t);
        LayoutDrawableState state = this.mState;
        if (state != null && state.mThemeAttrs != null) {
            TypedArray a = t.resolveAttributes(state.mThemeAttrs, R.styleable.LayoutDrawable);
            try {
                try {
                    updateStateFromTypedArray(a);
                    verifyRequiredAttributes(a);
                } catch (XmlPullParserException e) {
                    rethrowAsRuntimeException(e);
                }
            } finally {
                a.recycle();
            }
        }
    }

    private void updateStateFromTypedArray(TypedArray a) {
        LayoutDrawableState state = this.mState;
        if (state == null) {
            return;
        }
        this.mState.mThemeAttrs = a.extractThemeAttrs();
        this.mState.mMinWidth = a.getDimensionPixelOffset(3, this.mState.mMinWidth);
        this.mState.mMinHeight = a.getDimensionPixelOffset(4, this.mState.mMinHeight);
        this.mState.mGravity = a.getInt(0, this.mState.mGravity);
        this.mState.mAutoMirrored = a.getBoolean(8, false);
        this.mState.mRequestWidth = a.getDimensionPixelOffset(10, this.mState.mMinWidth);
        this.mState.mRequestHeight = a.getDimensionPixelOffset(9, this.mState.mMinHeight);
        int paddingStart = a.getDimensionPixelOffset(6, 0);
        int paddingEnd = a.getDimensionPixelOffset(7, 0);
        int paddingTop = a.getDimensionPixelOffset(1, 0);
        int paddingBottom = a.getDimensionPixelOffset(2, 0);
        this.mState.mPadding.set(paddingStart, paddingTop, paddingEnd, paddingBottom);
        boolean themeVisible = a.getBoolean(12, true);
        boolean themeEffect = a.getBoolean(11, true);
        if (this.DEBUG) {
            VLog.d(TAG, "minWidth=" + this.mState.mMinWidth + " minHeight=" + this.mState.mMinHeight + " Gravity=" + this.mState.mGravity + " autoMirrored=" + this.mState.mAutoMirrored + " requestWidth=" + this.mState.mRequestWidth + " requestHeight=" + this.mState.mRequestHeight + " padding=" + this.mState.mPadding + " themeVisible=" + themeVisible + " themeEffect=" + themeEffect);
        }
        setThemeVisible(themeVisible);
        setThemeEffect(themeEffect);
        updateLayoutEffect();
    }

    public void setThemeVisible(boolean visible) {
        if (this.mState.mThemeVisible != visible) {
            invalidateSelf();
        }
        this.mState.mThemeVisible = visible;
    }

    public boolean isThemeVisible() {
        return this.mState.mThemeVisible;
    }

    public void setThemeEffect(boolean themeEffect) {
        boolean effect = themeEffect && this.mLayoutEffect;
        if (this.mGlobalTheme && !effect) {
            this.mContent = null;
            if (getDrawable() != null) {
                getDrawable().setBounds(getBounds());
            }
        } else {
            this.mContent = new LayoutContentWrapper();
            this.mResolveBounds = true;
        }
        if (this.mState.mThemeEffect != effect) {
            invalidateSelf();
        }
        this.mState.mThemeEffect = effect;
    }

    public boolean isThemeEffect() {
        return this.mState.mThemeEffect;
    }

    private void updateLayoutEffect() {
        if (this.mLayoutEffect) {
            return;
        }
        this.mContent = null;
        if (getDrawable() != null) {
            getDrawable().setBounds(getBounds());
        }
        invalidateSelf();
    }

    private void inflateChildElements(Resources r, XmlPullParser parser, AttributeSet attr, Resources.Theme theme) throws XmlPullParserException, IOException {
        Drawable dr = null;
        int outerDepth = parser.getDepth();
        while (true) {
            int type = parser.next();
            if (type == 1 || type == 3 || parser.getDepth() <= outerDepth) {
                break;
            } else if (type == 2) {
                dr = Drawable.createFromXmlInner(r, parser, attr, theme);
            }
        }
        if (dr != null) {
            setDrawable(dr);
        }
    }

    private void verifyRequiredAttributes(TypedArray a) throws XmlPullParserException {
        if (getDrawable() == null) {
            throw new XmlPullParserException("LayoutDrawable requires a 'drawable' attribute  or child tag defining a drawable");
        }
    }

    @Override // android.graphics.drawable.DrawableWrapper, android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        if (this.mContent != null) {
            this.mContent.draw(canvas);
        } else {
            super.draw(canvas);
        }
    }

    @Override // android.graphics.drawable.DrawableWrapper, android.graphics.drawable.Drawable
    protected void onBoundsChange(Rect rect) {
        super.onBoundsChange(rect);
        this.mWidth = rect.right - rect.left;
        this.mHeight = rect.bottom - rect.top;
        this.mResolveBounds = true;
    }

    @Override // android.graphics.drawable.DrawableWrapper, android.graphics.drawable.Drawable
    protected boolean onLevelChange(int level) {
        this.mResolveBounds = true;
        return super.onLevelChange(level);
    }

    public void setGravity(int gravity) {
        if (this.mState.mGravity != gravity) {
            this.mState.mGravity = gravity;
            invalidateSelf();
        }
    }

    @Override // android.graphics.drawable.DrawableWrapper, android.graphics.drawable.Drawable
    public int getIntrinsicWidth() {
        if (this.mContent != null) {
            return this.mContent.getIntrinsicWidth();
        }
        return super.getIntrinsicWidth();
    }

    @Override // android.graphics.drawable.DrawableWrapper, android.graphics.drawable.Drawable
    public int getIntrinsicHeight() {
        if (this.mContent != null) {
            return this.mContent.getIntrinsicHeight();
        }
        return super.getIntrinsicHeight();
    }

    public void setMinimumHeight(int minHeight) {
        if (this.mState.mMinHeight != minHeight) {
            this.mState.mMinHeight = minHeight;
            invalidateSelf();
        }
    }

    public void setMinimumWidth(int minWidth) {
        if (this.mState.mMinWidth != minWidth) {
            this.mState.mMinWidth = minWidth;
            invalidateSelf();
        }
    }

    public void setRequestWidth(int width) {
        if (this.mState.mRequestWidth != width) {
            this.mState.mRequestWidth = width;
            invalidateSelf();
        }
    }

    public void setRequestHeight(int height) {
        if (this.mState.mRequestHeight != height) {
            this.mState.mRequestHeight = height;
            invalidateSelf();
        }
    }

    @Override // android.graphics.drawable.Drawable
    public int getMinimumWidth() {
        if (this.mContent != null) {
            return Math.max(super.getMinimumWidth(), this.mState.mMinWidth);
        }
        return super.getMinimumWidth();
    }

    @Override // android.graphics.drawable.Drawable
    public int getMinimumHeight() {
        if (this.mContent != null) {
            return Math.max(super.getMinimumHeight(), this.mState.mMinHeight);
        }
        return super.getMinimumHeight();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public LayoutDrawableState mutateConstantState() {
        return new LayoutDrawableState(this.mState, null);
    }

    @Override // android.graphics.drawable.Drawable
    public Drawable getCurrent() {
        Drawable dr = getDrawable();
        if (dr != null) {
            return dr.getCurrent();
        }
        return super.getCurrent();
    }

    @Override // android.graphics.drawable.Drawable
    public boolean isAutoMirrored() {
        if (this.mContent != null) {
            return this.mState.mAutoMirrored;
        }
        return super.isAutoMirrored();
    }

    @Override // android.graphics.drawable.DrawableWrapper, android.graphics.drawable.Drawable
    public void jumpToCurrentState() {
        Drawable dr = getDrawable();
        if (dr != null) {
            dr.jumpToCurrentState();
            invalidateSelf();
        }
    }

    @Override // android.graphics.drawable.Drawable
    public void setAutoMirrored(boolean mirrored) {
        super.setAutoMirrored(mirrored);
        this.mState.mAutoMirrored = true;
        invalidateSelf();
    }

    static final class LayoutDrawableState extends DrawableWrapper.DrawableWrapperState {
        private boolean mAutoMirrored;
        private int mGravity;
        private int mMinHeight;
        private int mMinWidth;
        private Rect mPadding;
        private int mRequestHeight;
        private int mRequestWidth;
        private int[] mThemeAttrs;
        private boolean mThemeEffect;
        private boolean mThemeVisible;

        LayoutDrawableState(LayoutDrawableState state, Resources res) {
            super(state, res);
            this.mGravity = 17;
            this.mAutoMirrored = false;
            this.mThemeVisible = true;
            this.mThemeEffect = false;
            this.mPadding = new Rect();
            if (state != null) {
                this.mMinWidth = state.mMinWidth;
                this.mMinHeight = state.mMinHeight;
                this.mGravity = state.mGravity;
                this.mAutoMirrored = state.mAutoMirrored;
            }
        }

        public Drawable newDrawable(Resources res) {
            return new LayoutDrawable(this, res);
        }
    }

    public void setPadding(int start, int top, int end, int bottom) {
        Rect padding = this.mState.mPadding;
        if (padding.left != start || padding.top != top || padding.right != end || padding.bottom != bottom) {
            padding.left = start;
            padding.top = top;
            padding.right = end;
            padding.bottom = bottom;
            invalidateSelf();
        }
    }

    private class LayoutContentWrapper implements ContentWrapper {
        private LayoutContentWrapper() {
        }

        @Override // android.graphics.drawable.LayoutDrawable.ContentWrapper
        public void draw(Canvas canvas) {
            if (LayoutDrawable.this.mGlobalTheme && !LayoutDrawable.this.mState.mThemeVisible) {
                return;
            }
            Drawable dr = LayoutDrawable.this.getDrawable();
            if (LayoutDrawable.this.getDrawable() == null) {
                return;
            }
            if (LayoutDrawable.this.mResolveBounds) {
                LayoutDrawable.this.mResolveBounds = false;
                updateWrapperDrawableBounds();
            }
            Rect bounds = LayoutDrawable.this.getBounds();
            Rect unused = LayoutDrawable.this.mState.mPadding;
            canvas.save();
            if (needAutoMirrored()) {
                canvas.translate(bounds.right - bounds.left, 0.0f);
                canvas.scale(-1.0f, 1.0f);
            }
            dr.draw(canvas);
            if (LayoutDrawable.this.mDrawBounds) {
                drawBaseboardRect(canvas);
                drawWrapperRect(canvas);
            }
            canvas.restore();
        }

        private void drawBaseboardRect(Canvas canvas) {
            Drawable dr = LayoutDrawable.this.getDrawable();
            int baseboardWidth = LayoutDrawable.this.mState.mRequestWidth > 0 ? LayoutDrawable.this.mState.mRequestWidth : dr.getIntrinsicWidth();
            int baseboardHeight = LayoutDrawable.this.mState.mRequestHeight > 0 ? LayoutDrawable.this.mState.mRequestHeight : dr.getIntrinsicHeight();
            Rect dstRect = new Rect();
            Gravity.apply(LayoutDrawable.this.mState.mGravity, baseboardWidth, baseboardHeight, LayoutDrawable.this.getBounds(), dstRect, LayoutDrawable.this.getLayoutDirection());
            LayoutDrawable.this.mPaint.setColor(LayoutDrawable.BASEBOARD_BOUNDS_COLOR);
            drawRect(canvas, dstRect, LayoutDrawable.this.mBoundsWidth, LayoutDrawable.this.mPaint);
        }

        private void drawWrapperRect(Canvas canvas) {
            Drawable dr = LayoutDrawable.this.getDrawable();
            Rect dstRect = dr.getBounds();
            LayoutDrawable.this.mPaint.setColor(LayoutDrawable.WRAPPER_BOUNDS_COLOR);
            drawRect(canvas, dstRect, LayoutDrawable.this.mBoundsWidth, LayoutDrawable.this.mPaint);
        }

        private void drawRect(Canvas canvas, Rect rect, int width, Paint paint) {
            canvas.drawRect(rect.left, rect.top, rect.right, rect.top + width, paint);
            canvas.drawRect(rect.left, rect.top, rect.left + width, rect.bottom, paint);
            canvas.drawRect(rect.left, rect.bottom - width, rect.right, rect.bottom, paint);
            canvas.drawRect(rect.right - width, rect.top, rect.right, rect.bottom, paint);
        }

        private void updateWrapperDrawableBounds() {
            Rect padding = LayoutDrawable.this.mState.mPadding;
            Drawable dr = LayoutDrawable.this.getDrawable();
            int width = dr.getIntrinsicWidth();
            int height = dr.getIntrinsicHeight();
            float autoVerticalOffset = 0.0f;
            float autoHorizontalOffset = 0.0f;
            if (LayoutDrawable.this.mState.mRequestWidth > width) {
                autoHorizontalOffset = (LayoutDrawable.this.mState.mRequestWidth - width) / 2;
            }
            if (LayoutDrawable.this.mState.mRequestHeight > height) {
                autoVerticalOffset = (LayoutDrawable.this.mState.mRequestHeight - height) / 2;
            }
            if (LayoutDrawable.this.DEBUG) {
                VLog.d(LayoutDrawable.TAG, "autoHorizontalOffset=" + autoHorizontalOffset + " autoVerticalOffset=" + autoVerticalOffset + " intrinsicWidth=" + width + " intrinsicHeight=" + height);
            }
            Rect rect = new Rect(LayoutDrawable.this.getBounds());
            Rect dstRect = new Rect();
            rect.top = (int) (rect.top + autoVerticalOffset);
            rect.bottom = (int) (rect.bottom - autoVerticalOffset);
            rect.left = (int) (rect.left + autoHorizontalOffset);
            rect.right = (int) (rect.right - autoHorizontalOffset);
            rect.top += padding.top;
            rect.bottom -= padding.bottom;
            if (LayoutDrawable.this.getLayoutDirection() == 1 && !needAutoMirrored()) {
                rect.left += padding.right;
                rect.right -= padding.left;
            } else {
                rect.left += padding.left;
                rect.right -= padding.right;
            }
            if (LayoutDrawable.this.DEBUG) {
                VLog.d(LayoutDrawable.TAG, "layout bounds = " + rect);
            }
            Gravity.apply(LayoutDrawable.this.mState.mGravity, dr.getIntrinsicWidth(), dr.getIntrinsicHeight(), rect, dstRect, LayoutDrawable.this.getLayoutDirection());
            dr.setBounds(dstRect);
        }

        private boolean needAutoMirrored() {
            return LayoutDrawable.this.mState.mAutoMirrored && LayoutDrawable.this.getLayoutDirection() == 1;
        }

        @Override // android.graphics.drawable.LayoutDrawable.ContentWrapper
        public int getIntrinsicWidth() {
            Drawable dr = LayoutDrawable.this.getDrawable();
            if (dr != null) {
                return Math.max(dr.getIntrinsicWidth(), LayoutDrawable.this.mState.mMinWidth);
            }
            return LayoutDrawable.this.mState.mMinWidth;
        }

        @Override // android.graphics.drawable.LayoutDrawable.ContentWrapper
        public int getIntrinsicHeight() {
            Drawable dr = LayoutDrawable.this.getDrawable();
            if (dr != null) {
                return Math.max(dr.getIntrinsicWidth(), LayoutDrawable.this.mState.mMinHeight);
            }
            return LayoutDrawable.this.mState.mMinHeight;
        }
    }
}
