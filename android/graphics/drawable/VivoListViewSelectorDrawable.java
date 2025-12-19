package android.graphics.drawable;

import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.SystemProperties;
import android.util.AttributeSet;
import android.util.FtDeviceInfo;
import com.android.internal.R;
import com.vivo.clipboard.VivoSupClipData;
import com.vivo.common.utils.VLog;
import java.io.IOException;
import java.util.Arrays;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/* loaded from: classes.dex */
public class VivoListViewSelectorDrawable extends LayerDrawable {
    public static final int DEFAULT_COLOR = -921103;
    private static final boolean IS_PAD = "tablet".equals(FtDeviceInfo.getDeviceType());
    private static final int MAX_SELECTORES = 10;
    private static final String S_COLOR = "vigour.debug.colorselector";
    private static final String TAG = "VivoListViewSelectorDrawable";
    private final boolean DEBUG;
    private float curAlpha;
    private final int downDuration;
    private Handler mAnimHanlder;
    private VivoSelectorComponent[] mExitingSelectores;
    private int mExitingSelectoresCount;
    private boolean mForceSoftware;
    private ListViewSelectorState mListViewSelectorState;
    private boolean mMutated;
    private Paint mPaint;
    private boolean mSelectorActive;
    private VivoSelectorComponent mVivoSelector;
    private final int upDuration;

    private void init() {
        VLog.d(TAG, "init");
    }

    private int getDisableColor(int color, float ratio) {
        return (16777215 & color) | (((int) (Color.alpha(color) * ratio)) << 24);
    }

    public VivoListViewSelectorDrawable() {
        this(new ListViewSelectorState(null, null, null), (Resources) null);
    }

    public VivoListViewSelectorDrawable(int color) {
        this(ColorStateList.valueOf(color), (Drawable) null);
    }

    public VivoListViewSelectorDrawable(ColorStateList color, Drawable content) {
        this(new ListViewSelectorState(null, null, null), (Resources) null);
        if (color == null) {
            throw new IllegalArgumentException("VivoListViewSelectorDrawable requires a non-null color");
        }
        if (content != null) {
            addLayer(content, null, 0, 0, 0, 0, 0);
        }
        setColor(color);
        ensurePadding();
        refreshPadding();
        updateLocalState();
    }

    @Override // android.graphics.drawable.LayerDrawable, android.graphics.drawable.Drawable
    public void jumpToCurrentState() {
        super.jumpToCurrentState();
        if (this.mVivoSelector != null) {
            this.mVivoSelector.end();
        }
        cancelExitingSelectores();
    }

    public ColorStateList getColor() {
        return this.mListViewSelectorState.mColor;
    }

    public void setColor(ColorStateList color) {
        if (color == null) {
            throw new IllegalArgumentException("color cannot be null");
        }
        this.mListViewSelectorState.mColor = color;
        invalidateSelf();
    }

    @Override // android.graphics.drawable.LayerDrawable, android.graphics.drawable.Drawable
    public void inflate(Resources r, XmlPullParser parser, AttributeSet attrs, Resources.Theme theme) throws XmlPullParserException, IOException {
        TypedArray a = obtainAttributes(r, theme, attrs, R.styleable.ColorDrawable);
        setPaddingMode(1);
        super.inflate(r, parser, attrs, theme);
        updateStateFromTypedArray(a);
        a.recycle();
        updateLocalState();
    }

    @Override // android.graphics.drawable.LayerDrawable
    public boolean setDrawableByLayerId(int id, Drawable drawable) {
        if (super.setDrawableByLayerId(id, drawable)) {
            return true;
        }
        return false;
    }

    @Override // android.graphics.drawable.LayerDrawable
    public void setPaddingMode(int mode) {
        super.setPaddingMode(mode);
    }

    private void updateStateFromTypedArray(TypedArray a) throws XmlPullParserException {
        ColorStateList color = a.getColorStateList(0);
        if (color != null) {
            this.mListViewSelectorState.mColor = color;
        }
    }

    @Override // android.graphics.drawable.LayerDrawable, android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        pruneSelectores();
        drawContent(canvas);
        int count = this.mExitingSelectoresCount;
        if (this.mVivoSelector == null && count <= 0) {
            return;
        }
        Paint p = getSelectorPaint();
        if (count > 0) {
            VivoSelectorComponent[] selectores = this.mExitingSelectores;
            for (int i = 0; i < count; i++) {
                selectores[i].draw(canvas, p);
            }
        }
        if (this.mVivoSelector != null) {
            this.mVivoSelector.draw(canvas, p);
        }
    }

    private void drawContent(Canvas canvas) {
        LayerDrawable.ChildDrawable[] array = this.mLayerState.mChildren;
        int count = this.mLayerState.mNumChildren;
        for (int i = 0; i < count; i++) {
            if (array[i].mId != 16908334) {
                array[i].mDrawable.draw(canvas);
            }
        }
    }

    private void cancelExitingSelectores() {
        int count = this.mExitingSelectoresCount;
        VivoSelectorComponent[] selectores = this.mExitingSelectores;
        for (int i = 0; i < count; i++) {
            selectores[i].end();
        }
        if (selectores != null) {
            Arrays.fill(selectores, 0, count, (Object) null);
        }
        this.mExitingSelectoresCount = 0;
        invalidateSelf(false);
    }

    @Override // android.graphics.drawable.LayerDrawable, android.graphics.drawable.Drawable
    public void setAlpha(int alpha) {
    }

    @Override // android.graphics.drawable.LayerDrawable, android.graphics.drawable.Drawable
    protected boolean onStateChange(int[] stateSet) {
        boolean enabled = false;
        boolean pressed = false;
        boolean hovered = false;
        boolean z = false;
        for (int state : stateSet) {
            if (state == 16842910) {
                enabled = true;
            } else if (state != 16842908) {
                if (state == 16842919) {
                    pressed = true;
                } else if (state == 16843623) {
                    hovered = true;
                }
            }
        }
        if (enabled && (pressed || (IS_PAD && hovered))) {
            z = true;
        }
        setSelectorActive(z);
        return super.onStateChange(stateSet);
    }

    @Override // android.graphics.drawable.LayerDrawable, android.graphics.drawable.Drawable
    public void getOutline(Outline outline) {
        outline.setRect(getBounds());
        outline.setAlpha(getAlpha() / 255.0f);
    }

    @Override // android.graphics.drawable.LayerDrawable, android.graphics.drawable.Drawable
    public void setColorFilter(ColorFilter colorFilter) {
        this.mPaint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override // android.graphics.drawable.LayerDrawable, android.graphics.drawable.Drawable
    public boolean isStateful() {
        return true;
    }

    @Override // android.graphics.drawable.LayerDrawable, android.graphics.drawable.Drawable
    public int getOpacity() {
        return -3;
    }

    @Override // android.graphics.drawable.LayerDrawable, android.graphics.drawable.Drawable
    public Drawable.ConstantState getConstantState() {
        return this.mListViewSelectorState;
    }

    @Override // android.graphics.drawable.LayerDrawable, android.graphics.drawable.Drawable
    public Drawable mutate() {
        super.mutate();
        this.mListViewSelectorState = (ListViewSelectorState) this.mLayerState;
        return this;
    }

    private void setSelectorActive(boolean active) {
        if (this.mSelectorActive != active) {
            this.mSelectorActive = active;
            if (active) {
                trySelectorEnter();
            } else {
                trySelectorExit();
            }
        }
    }

    private void trySelectorEnter() {
        if (this.mExitingSelectoresCount >= 10) {
            return;
        }
        if (this.mVivoSelector == null) {
            this.mVivoSelector = new VivoSelectorOpacity(this, this.mForceSoftware);
        }
        this.mVivoSelector.setup();
        this.mVivoSelector.enter();
    }

    private void trySelectorExit() {
        if (this.mVivoSelector != null) {
            if (this.mExitingSelectores == null) {
                this.mExitingSelectores = new VivoSelectorComponent[10];
            }
            VivoSelectorComponent[] vivoSelectorComponentArr = this.mExitingSelectores;
            int i = this.mExitingSelectoresCount;
            this.mExitingSelectoresCount = i + 1;
            vivoSelectorComponentArr[i] = this.mVivoSelector;
            this.mVivoSelector.exit();
            this.mVivoSelector = null;
        }
    }

    private void pruneSelectores() {
        int remaining = 0;
        VivoSelectorComponent[] selectores = this.mExitingSelectores;
        int count = this.mExitingSelectoresCount;
        for (int i = 0; i < count; i++) {
            if (!selectores[i].hasFinishedExit()) {
                selectores[remaining] = selectores[i];
                remaining++;
            }
        }
        for (int i2 = remaining; i2 < count; i2++) {
            selectores[i2] = null;
        }
        this.mExitingSelectoresCount = remaining;
    }

    public void setForceSoftware(boolean forceSoftware) {
        this.mForceSoftware = forceSoftware;
    }

    public Paint getSelectorPaint() {
        if (this.mPaint == null) {
            this.mPaint = new Paint();
            this.mPaint.setAntiAlias(true);
            this.mPaint.setStyle(Paint.Style.FILL);
        }
        int color = this.mListViewSelectorState.mColor.getColorForState(getState(), DEFAULT_COLOR);
        Paint p = this.mPaint;
        p.setColor(color);
        if (this.DEBUG) {
            setTestColorIfNeed(p);
        }
        return p;
    }

    private int clampAlpha(int color) {
        if (Color.alpha(color) > 128) {
            return (16777215 & color) | Integer.MIN_VALUE;
        }
        return color;
    }

    @Override // android.graphics.drawable.LayerDrawable, android.graphics.drawable.Drawable
    protected void onBoundsChange(Rect bounds) {
        super.onBoundsChange(bounds);
        if (this.mVivoSelector != null) {
            this.mVivoSelector.onBoundsChange();
        }
        int count = this.mExitingSelectoresCount;
        if (count > 0) {
            VivoSelectorComponent[] selectores = this.mExitingSelectores;
            for (int i = 0; i < count; i++) {
                selectores[i].onBoundsChange();
            }
        }
        invalidateSelf();
    }

    @Override // android.graphics.drawable.LayerDrawable, android.graphics.drawable.Drawable
    public boolean setVisible(boolean visible, boolean restart) {
        boolean changed = super.setVisible(visible, restart);
        if (!visible) {
            clearHotspots();
        } else if (changed) {
            if (this.mSelectorActive) {
                trySelectorEnter();
            }
            jumpToCurrentState();
        }
        return changed;
    }

    private void clearHotspots() {
        if (this.mVivoSelector != null) {
            this.mVivoSelector.end();
            this.mVivoSelector = null;
            this.mSelectorActive = false;
        }
        cancelExitingSelectores();
    }

    @Override // android.graphics.drawable.Drawable
    public void invalidateSelf() {
        invalidateSelf(true);
    }

    void invalidateSelf(boolean invalidateMask) {
        super.invalidateSelf();
    }

    private void setTestColorIfNeed(Paint p) {
        String cs = SystemProperties.get(S_COLOR, VivoSupClipData.ClipLabel.VIVO_SUP_CLIP_LABEL_NONE);
        if (cs != null && !cs.equals(VivoSupClipData.ClipLabel.VIVO_SUP_CLIP_LABEL_NONE) && p != null) {
            try {
                int color = Color.parseColor('#' + cs);
                p.setColor(color);
            } catch (Exception e) {
            }
        }
    }

    public static class ListViewSelectorState extends LayerDrawable.LayerState {
        int mChangingConfigurations;
        ColorStateList mColor;

        public /* bridge */ /* synthetic */ boolean canApplyTheme() {
            return super.canApplyTheme();
        }

        ListViewSelectorState(LayerDrawable.LayerState ori, VivoListViewSelectorDrawable owner, Resources res) {
            super(ori, owner, res);
            this.mColor = ColorStateList.valueOf(VivoListViewSelectorDrawable.DEFAULT_COLOR);
            this.mChangingConfigurations = 0;
            if (ori != null && (ori instanceof ListViewSelectorState)) {
                ListViewSelectorState origs = (ListViewSelectorState) ori;
                this.mColor = origs.mColor;
            }
        }

        public Drawable newDrawable() {
            return new VivoListViewSelectorDrawable(this, null);
        }

        public Drawable newDrawable(Resources res) {
            return new VivoListViewSelectorDrawable(this, res);
        }

        public int getChangingConfigurations() {
            return this.mChangingConfigurations;
        }
    }

    private VivoListViewSelectorDrawable(ListViewSelectorState state, Resources res) {
        this.curAlpha = 0.0f;
        this.downDuration = 200;
        this.upDuration = 300;
        this.mMutated = false;
        this.mSelectorActive = false;
        this.mForceSoftware = false;
        this.DEBUG = SystemProperties.get("persist.sys.log.ctrl", "no").equals("yes") || Build.TYPE.equals("eng");
        this.mExitingSelectoresCount = 0;
        this.mListViewSelectorState = new ListViewSelectorState(state, this, res);
        this.mLayerState = this.mListViewSelectorState;
        if (this.mListViewSelectorState.mNumChildren > 0) {
            ensurePadding();
            refreshPadding();
        }
        updateLocalState();
    }

    private void updateLocalState() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public ListViewSelectorState createConstantState(LayerDrawable.LayerState state, Resources res) {
        return new ListViewSelectorState(state, this, res);
    }
}
