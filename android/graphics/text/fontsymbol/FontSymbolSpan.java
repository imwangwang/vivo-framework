package android.graphics.text.fontsymbol;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.text.fontsymbol.SymbolDrawDelegate;
import android.text.style.ReplacementSpan;
import android.util.SizeF;
import android.view.View;
import java.lang.ref.WeakReference;

/* loaded from: classes.dex */
public class FontSymbolSpan extends ReplacementSpan implements ISymbol {
    private final SymbolDrawDelegate drawer;
    private final WeakReference<View> mView;
    private final Paint.FontMetricsInt metrics = new Paint.FontMetricsInt();
    private int width;

    public FontSymbolSpan(View view, int codePoint) {
        this.mView = new WeakReference<>(view);
        SymbolDrawDelegate.Builder builder = new SymbolDrawDelegate.Builder();
        builder.setSymbolUnicode(codePoint);
        this.drawer = builder.build();
    }

    public FontSymbolSpan(View view, int codePoint, int renderType) {
        this.mView = new WeakReference<>(view);
        SymbolDrawDelegate.Builder builder = new SymbolDrawDelegate.Builder();
        builder.setSymbolUnicode(codePoint);
        this.drawer = builder.build();
        this.drawer.setRenderType(renderType);
    }

    public FontSymbolSpan(View view, String symbolName) {
        this.mView = new WeakReference<>(view);
        SymbolDrawDelegate.Builder builder = new SymbolDrawDelegate.Builder();
        builder.setSymbolName(symbolName);
        this.drawer = builder.build();
    }

    public FontSymbolSpan(View view, String symbolName, int renderType) {
        this.mView = new WeakReference<>(view);
        SymbolDrawDelegate.Builder builder = new SymbolDrawDelegate.Builder();
        builder.setSymbolName(symbolName);
        this.drawer = builder.build();
        this.drawer.setRenderType(renderType);
    }

    private View getView() {
        if (this.mView != null) {
            return this.mView.get();
        }
        return null;
    }

    @Override // android.text.style.ReplacementSpan
    public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
        paint.getFontMetricsInt(this.metrics);
        if (fm != null) {
            fm.top = this.metrics.top;
            fm.bottom = this.metrics.bottom;
            fm.ascent = this.metrics.ascent;
            fm.descent = this.metrics.descent;
        }
        this.width = (int) paint.measureText(text, start, end);
        return this.width;
    }

    @Override // android.text.style.ReplacementSpan
    public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, Paint paint) throws Throwable {
        this.drawer.draw(canvas, x, this.metrics.ascent + y, this.width, this.metrics.descent - this.metrics.ascent);
    }

    @Override // java.lang.Runnable
    public void run() {
        if (this.drawer.setFrame(this.drawer.currentFrame() + 1)) {
            invalidateSelf();
            View view = getView();
            if (view != null) {
                view.postOnAnimation(this);
                return;
            }
            return;
        }
        this.drawer.setRunning(false);
        invalidateSelf();
    }

    @Override // android.graphics.drawable.Animatable
    public void start() {
        this.drawer.setFrame(-1);
        if (!isRunning() && this.drawer.setFrame(this.drawer.currentFrame() + 1)) {
            this.drawer.setRunning(true);
            invalidateSelf();
            View view = getView();
            if (view != null) {
                view.removeCallbacks(this);
                view.postOnAnimation(this);
            }
        }
    }

    @Override // android.graphics.drawable.Animatable
    public void stop() {
        View view = getView();
        if (view != null) {
            view.removeCallbacks(this);
        }
        this.drawer.setRunning(false);
    }

    @Override // android.graphics.drawable.Animatable
    public boolean isRunning() {
        return this.drawer.isRunning();
    }

    private void invalidateSelf() {
        View view = getView();
        if (view != null) {
            view.invalidate();
        }
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public boolean setFrame(int frame) {
        if (this.drawer.setFrame(frame)) {
            View view = getView();
            if (view != null) {
                view.removeCallbacks(this);
            }
            invalidateSelf();
            return true;
        }
        return false;
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public int frameCount() {
        return this.drawer.frameCount();
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public int currentFrame() {
        return this.drawer.currentFrame();
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public boolean setRenderType(int type) {
        boolean success = this.drawer.setRenderType(type);
        if (success) {
            invalidateSelf();
        }
        return success;
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public int getRenderType() {
        return this.drawer.getRenderType();
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public boolean setColor(int index, int color) {
        boolean success = this.drawer.setColor(index, color);
        if (success) {
            invalidateSelf();
        }
        return success;
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public int getColor(int index) {
        return this.drawer.getColor(index);
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public Bitmap getBitmap() {
        return this.drawer.currentBitmap();
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public Bitmap getBitmap(int frameIndex, int width, int height) {
        return this.drawer.getBitmap(frameIndex, width, height);
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public void setWght(int value) {
        this.drawer.setWght(value);
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public void setOpsz(int value) {
        this.drawer.setOpsz(value);
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public void setSymbolSize(int textSize) {
        this.drawer.setSymbolSize(textSize);
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public void setAnimationType(int type) {
        this.drawer.setAnimationType(type);
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public void setAnimationRange(int value) {
        this.drawer.setAnimationRange(value);
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public void setAnimationDirection(int value) {
        this.drawer.setAnimationDirection(value);
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public void setAnimationStyle(int value) {
        this.drawer.setAnimationStyle(value);
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public void setAnimationInactiveLayersStyle(int value) {
        this.drawer.setAnimationInactiveLayersStyle(value);
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public void setAnimationReversing(boolean isReversing) {
        this.drawer.setAnimationReversing(isReversing);
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public void setAnimationReplaceWith(int value) {
        this.drawer.setAnimationReplaceWith(value);
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public void setAnimationReplaceWith(String symbolName) {
        this.drawer.setAnimationReplaceWith(symbolName);
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public void setAnimationReplaceDirection(int direction) {
        this.drawer.setAnimationReplaceDirection(direction);
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public boolean isRunningMethod() {
        return this.drawer.isRunning();
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public void setVarAnimationProgress(float progress) {
        this.drawer.setAnimationType(5, true);
        int curFrame = Math.round((this.drawer.frameCount() - 1) * progress);
        setFrame(curFrame);
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public void setSymbolParamsByToken(String token) throws NumberFormatException {
        this.drawer.setSymbolParamsByToken(token);
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public void setSymbolColorIsFollowSystemColorMode(boolean isFollowSystemColorMode) {
        this.drawer.setSymbolIsFollowSystemColorMode(isFollowSystemColorMode);
    }

    public static SizeF measureSymbolSize(int unicode, int textSize, int wght) {
        return SymbolDrawDelegate.measureSymbolSize(unicode, textSize, wght);
    }

    public static SizeF measureSymbolSize(String symbolName, int textSize, int wght) {
        return SymbolDrawDelegate.measureSymbolSize(symbolName, textSize, wght);
    }

    public static boolean isSymbolExist(int unicode) {
        return SymbolDrawDelegate.isSymbolExist(unicode);
    }

    public static boolean isSymbolExist(String symbolName) {
        return SymbolDrawDelegate.isSymbolExist(symbolName);
    }

    public static boolean isSymbolEngineEnabled() {
        return SymbolDrawDelegate.isSymbolEngineEnable();
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public boolean isValid() {
        return this.drawer.isValid();
    }
}
