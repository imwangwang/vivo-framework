package android.graphics.text.fontsymbol;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.text.fontsymbol.SymbolDrawDelegate;
import android.os.SystemClock;
import android.util.SizeF;

/* loaded from: classes.dex */
public class FontSymbolDrawable extends Drawable implements ISymbol {
    private final SymbolDrawDelegate drawer;
    private boolean isFixedDrawableSize = false;

    public FontSymbolDrawable(int codePoint) {
        SymbolDrawDelegate.Builder builder = new SymbolDrawDelegate.Builder();
        builder.setSymbolUnicode(codePoint);
        this.drawer = builder.build();
    }

    public FontSymbolDrawable(int codePoint, int renderType) {
        SymbolDrawDelegate.Builder builder = new SymbolDrawDelegate.Builder();
        builder.setSymbolUnicode(codePoint);
        this.drawer = builder.build();
        this.drawer.setRenderType(renderType);
    }

    public FontSymbolDrawable(String SymbolName) {
        SymbolDrawDelegate.Builder builder = new SymbolDrawDelegate.Builder();
        builder.setSymbolName(SymbolName);
        this.drawer = builder.build();
    }

    public FontSymbolDrawable(String SymbolName, int renderType) {
        SymbolDrawDelegate.Builder builder = new SymbolDrawDelegate.Builder();
        builder.setSymbolName(SymbolName);
        this.drawer = builder.build();
        this.drawer.setRenderType(renderType);
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) throws Throwable {
        Rect bounds = getBounds();
        this.drawer.draw(canvas, 0.0f, 0.0f, bounds.width(), bounds.height());
    }

    @Override // android.graphics.drawable.Drawable
    public void setAlpha(int alpha) {
        this.drawer.setAlpha(alpha);
    }

    @Override // android.graphics.drawable.Drawable
    public void setColorFilter(ColorFilter colorFilter) {
    }

    @Override // java.lang.Runnable
    public void run() {
        if (this.drawer.setFrame(this.drawer.currentFrame() + 1)) {
            invalidateSelf();
            scheduleSelf(this, SystemClock.uptimeMillis() + 16);
        } else {
            this.drawer.setRunning(false);
            invalidateSelf();
        }
    }

    @Override // android.graphics.drawable.Animatable
    public void start() {
        this.drawer.setFrame(-1);
        if (!isRunning() && this.drawer.setFrame(this.drawer.currentFrame() + 1)) {
            invalidateSelf();
            unscheduleSelf(this);
            this.drawer.setRunning(true);
            scheduleSelf(this, SystemClock.uptimeMillis() + 16);
        }
    }

    @Override // android.graphics.drawable.Animatable
    public void stop() {
        unscheduleSelf(this);
    }

    @Override // android.graphics.drawable.Drawable
    public void unscheduleSelf(Runnable what) {
        this.drawer.setRunning(false);
        super.unscheduleSelf(what);
    }

    @Override // android.graphics.drawable.Animatable
    public boolean isRunning() {
        return this.drawer.isRunning();
    }

    @Override // android.graphics.drawable.Drawable
    public int getOpacity() {
        return -2;
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public boolean setFrame(int frame) {
        if (this.drawer.setFrame(frame)) {
            unscheduleSelf(this);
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

    @Override // android.graphics.drawable.Drawable
    public int getIntrinsicWidth() {
        if (this.drawer == null) {
            return super.getIntrinsicWidth();
        }
        if (this.isFixedDrawableSize) {
            return this.drawer.getBaseWidth();
        }
        return super.getIntrinsicWidth();
    }

    @Override // android.graphics.drawable.Drawable
    public int getIntrinsicHeight() {
        if (this.drawer == null) {
            return super.getIntrinsicHeight();
        }
        if (this.isFixedDrawableSize) {
            return this.drawer.getBaseHeight();
        }
        return super.getIntrinsicHeight();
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
        if (symbolName == null) {
            return;
        }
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

    public void setIsFixedDrawableSize(boolean isFixedSize) {
        this.isFixedDrawableSize = isFixedSize;
    }

    @Override // android.graphics.text.fontsymbol.ISymbol
    public boolean isValid() {
        return this.drawer.isValid();
    }
}
