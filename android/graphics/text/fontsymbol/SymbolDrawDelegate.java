package android.graphics.text.fontsymbol;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Typeface;
import android.graphics.Xfermode;
import android.graphics.text.fontsymbol.FontSymbol;
import android.graphics.text.fontsymbol.animation.AlphaAnimDirector;
import android.graphics.text.fontsymbol.animation.ISymbolAnimator;
import android.graphics.text.fontsymbol.animation.ReplaceSymbolAnimDirector;
import android.graphics.text.fontsymbol.animation.ScaleAnimDirector;
import android.graphics.text.fontsymbol.animation.VarColorDirector;
import android.provider.Settings;
import android.util.Singleton;
import android.util.SizeF;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes.dex */
public class SymbolDrawDelegate {
    public static final int PAINT_STATIC_FRAME_INDEX = -1;
    private static volatile boolean isInitSymbolEngine = false;
    private int baseHeight;
    private int baseWidth;
    private Bitmap mBitmap;
    private Canvas mCanvas;
    private int mPaintFrameCount;
    private FontSymbol mSymbol;
    private final Paint mPaint = new Paint(1);
    private final Paint mBitmapPaint = new Paint(1);
    private final Matrix mMatrix = new Matrix();
    private final Path currentPaintPath = new Path();
    private final Map<PorterDuff.Mode, Xfermode> mXfermodeMap = new HashMap();
    private FontSymbol mReplaceWithSymbol = null;
    private final List<List<ISymbolAnimator.FrameData>> mPaintFrameDataList = new ArrayList();
    private final List<FontSymbol> mPaintSymbols = new ArrayList();
    private int mPaintFrameIndex = -1;
    private int mAlpha = 255;
    private int mRenderType = 0;
    private int mAnimationType = 0;
    private int mAnimationRange = 1;
    private int mAnimationDirection = 0;
    private int mAnimationStyle = 0;
    private int mAnimationInactiveLayersStyle = 0;
    private boolean mAnimationReversing = false;
    private int mAnimationReplaceDirection = 0;
    private boolean mIsStaticAnim = false;
    private boolean mIsRunning = false;
    private boolean mAnimationStopKeepEndFrame = true;

    static {
        initSymbolEngine();
    }

    public static final class Builder {
        private String mName = null;
        private int mRenderType = 0;
        private int mUnicode;

        public Builder setSymbolUnicode(int unicode) {
            this.mUnicode = unicode;
            return this;
        }

        public Builder setSymbolName(String name) {
            this.mName = name;
            return this;
        }

        public Builder setRenderType(int renderType) {
            this.mRenderType = renderType;
            return this;
        }

        public SymbolDrawDelegate build() {
            return new SymbolDrawDelegate(this);
        }
    }

    public static void setSymbolEngineEnable(boolean enable) {
        FontSymbol.setEnableSymbol(enable);
    }

    public static boolean isSymbolEngineEnable() {
        return FontSymbol.isEnableSymbol();
    }

    public static void updateSymbolEngineSwitch(Context context) {
        ContentResolver resolver = context.getContentResolver();
        boolean isSymbolEnginEnable = Settings.Global.getInt(resolver, "SYMBOL_ENGIN_ENABLE", 1) == 1;
        setSymbolEngineEnable(isSymbolEnginEnable);
        int nightModeFlags = context.getResources().getConfiguration().uiMode & 48;
        boolean isDark = nightModeFlags == 32;
        FontSymbol.updateCurDarkStatus(isDark);
        boolean isSymbolLogEnable = Settings.Global.getInt(resolver, "FONT_SYMBOL_LOG_ENABLE", 0) == 1;
        FontSymbol.FontSymbolLog.setOpen(isSymbolLogEnable);
    }

    public static SizeF measureSymbolSize(int unicode, int textSize, int wght) {
        return FontSymbol.measureSymbolSize(unicode, textSize, wght);
    }

    public static SizeF measureSymbolSize(String symbolName, int textSize, int wght) {
        return FontSymbol.measureSymbolSize(symbolName, textSize, wght);
    }

    public static boolean isSymbolExist(int unicode) {
        return FontSymbol.isSymbolExist(unicode);
    }

    public static boolean isSymbolExist(String symbolName) {
        return FontSymbol.isSymbolExist(symbolName);
    }

    private static void initSymbolEngine() {
        if (isInitSymbolEngine) {
            return;
        }
        synchronized (Singleton.class) {
            if (isInitSymbolEngine) {
                return;
            }
            Map<String, Typeface> tempMap = Typeface.getSystemFontMap();
            if (tempMap != null && tempMap.containsKey("vivosymbol")) {
                Typeface symbolFace = tempMap.get("vivosymbol");
                if (symbolFace == null) {
                    return;
                }
                long symbolNativePtr = symbolFace.native_instance;
                FontSymbol.initSymbolEngine(symbolNativePtr);
                isInitSymbolEngine = true;
            }
        }
    }

    SymbolDrawDelegate(Builder builder) {
        this.baseWidth = 100;
        this.baseHeight = 100;
        this.mSymbol = null;
        if (!isSymbolEngineEnable()) {
            return;
        }
        initSymbolEngine();
        FontSymbol.Builder symbolBuilder = new FontSymbol.Builder();
        symbolBuilder.setSymbolName(builder.mName);
        symbolBuilder.setSymbolUnicode(builder.mUnicode);
        this.mSymbol = symbolBuilder.build();
        if (!isValid()) {
            return;
        }
        this.mSymbol.setRenderType(builder.mRenderType);
        this.mPaint.setColor(-16777216);
        this.mPaint.setStyle(Paint.Style.FILL);
        int[] size = new int[2];
        this.mSymbol.getSize(size);
        this.baseWidth = size[0];
        this.baseHeight = size[1];
        updateDrawData();
    }

    public boolean isValid() {
        return this.mSymbol != null;
    }

    public void setAnimationType(int type) {
        setAnimationType(type, false);
    }

    public void setAnimationType(int type, boolean isStaticAnim) {
        if (type < 0 || type > 7) {
            this.mAnimationType = 0;
        } else {
            if (isStaticAnim == this.mIsStaticAnim && this.mAnimationType == type) {
                return;
            }
            this.mIsStaticAnim = isStaticAnim;
            this.mAnimationType = type;
            updateDrawData();
        }
    }

    public void setAnimationRange(int value) {
        if (value < 0 || value > 1) {
            this.mAnimationRange = 0;
        } else {
            this.mAnimationRange = value;
            updateDrawData();
        }
    }

    public void setAnimationDirection(int value) {
        if (value < 0 || value > 1) {
            this.mAnimationDirection = 0;
        } else {
            this.mAnimationDirection = value;
            updateDrawData();
        }
    }

    public void setAnimationStyle(int value) {
        if (value < 0 || value > 1) {
            this.mAnimationStyle = 0;
        } else {
            this.mAnimationStyle = value;
            updateDrawData();
        }
    }

    public void setAnimationInactiveLayersStyle(int style) {
        if (style < 0 || style > 1) {
            this.mAnimationInactiveLayersStyle = 0;
        } else {
            this.mAnimationInactiveLayersStyle = style;
            updateDrawData();
        }
    }

    public void setAnimationReversing(boolean isReversing) {
        this.mAnimationReversing = isReversing;
        updateDrawData();
    }

    public void setAnimationReplaceWith(int codePoint) {
        FontSymbol.Builder symbolBuilder = new FontSymbol.Builder();
        symbolBuilder.setSymbolUnicode(codePoint);
        this.mReplaceWithSymbol = symbolBuilder.build();
        updateReplaceWithSymbolInfo();
        updateDrawData();
    }

    public void setAnimationReplaceWith(String symbolName) {
        FontSymbol.Builder symbolBuilder = new FontSymbol.Builder();
        symbolBuilder.setSymbolName(symbolName);
        this.mReplaceWithSymbol = symbolBuilder.build();
        updateReplaceWithSymbolInfo();
        updateDrawData();
    }

    public void setAnimationReplaceDirection(int direction) {
        if (direction < 0 || direction > 2) {
            this.mAnimationReplaceDirection = 0;
        } else {
            this.mAnimationReplaceDirection = direction;
            updateDrawData();
        }
    }

    public int getBaseWidth() {
        return this.baseWidth;
    }

    public int getBaseHeight() {
        return this.baseHeight;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:14:0x0029  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private int getRenderTypeByName(java.lang.String r5) {
        /*
            r4 = this;
            int r0 = r5.hashCode()
            r1 = 0
            r2 = 2
            r3 = 1
            switch(r0) {
                case -798910853: goto L1f;
                case 857636745: goto L15;
                case 1253160394: goto Lb;
                default: goto La;
            }
        La:
            goto L29
        Lb:
            java.lang.String r0 = "multicolor"
            boolean r0 = r5.equals(r0)
            if (r0 == 0) goto La
            r0 = r2
            goto L2a
        L15:
            java.lang.String r0 = "hierarchical"
            boolean r0 = r5.equals(r0)
            if (r0 == 0) goto La
            r0 = r1
            goto L2a
        L1f:
            java.lang.String r0 = "palette"
            boolean r0 = r5.equals(r0)
            if (r0 == 0) goto La
            r0 = r3
            goto L2a
        L29:
            r0 = -1
        L2a:
            switch(r0) {
                case 0: goto L31;
                case 1: goto L30;
                case 2: goto L2e;
                default: goto L2d;
            }
        L2d:
            return r1
        L2e:
            r0 = 3
            return r0
        L30:
            return r2
        L31:
            return r3
        */
        throw new UnsupportedOperationException("Method not decompiled: android.graphics.text.fontsymbol.SymbolDrawDelegate.getRenderTypeByName(java.lang.String):int");
    }

    public void setSymbolParamsByToken(String token) throws NumberFormatException {
        if (!isValid() || token == null) {
            return;
        }
        String[] tokens = token.split(VivoRemoteClipConstans.UNIX_SEPARATOR);
        if (tokens.length >= 1) {
            String renderType = tokens[0];
            setRenderType(getRenderTypeByName(renderType));
        }
        if (tokens.length >= 2) {
            String colorParam = tokens[1];
            String[] colors = colorParam.split("_");
            int colorCnt = Math.min(colors.length, this.mSymbol.getColorLayerCount());
            for (int i = 0; i < colorCnt; i++) {
                String color = colors[i];
                if (!color.isEmpty()) {
                    if ('#' == color.charAt(0)) {
                        String hexColor = color.substring(1);
                        BigInteger colorValue = new BigInteger(hexColor, 16);
                        this.mSymbol.setColor(i, colorValue.intValue());
                        if (this.mReplaceWithSymbol != null) {
                            this.mReplaceWithSymbol.setColor(i, colorValue.intValue());
                        }
                    } else {
                        String[] splitColor = color.split("#");
                        if (splitColor.length >= 1) {
                            int colorId = FontSymbol.getColorIdByColorName(splitColor[0]);
                            this.mSymbol.setCrtColorIds(i, colorId);
                            this.mSymbol.setAlpha(i, 1.0f);
                            if (this.mReplaceWithSymbol != null) {
                                this.mReplaceWithSymbol.setCrtColorIds(i, colorId);
                                this.mReplaceWithSymbol.setAlpha(i, 1.0f);
                            }
                        }
                        if (splitColor.length < 2) {
                            continue;
                        } else {
                            if (splitColor[1].isEmpty()) {
                                return;
                            }
                            String alpha = splitColor[1].substring(0, splitColor[1].length() - 1);
                            int alphaPercent = Integer.parseInt(alpha);
                            this.mSymbol.setAlpha(i, alphaPercent / 100.0f);
                            if (this.mReplaceWithSymbol != null) {
                                this.mReplaceWithSymbol.setAlpha(i, alphaPercent / 100.0f);
                            }
                        }
                    }
                }
            }
        }
        updateDrawData();
    }

    private void updateReplaceWithSymbolInfo() {
        if (this.mReplaceWithSymbol == null || !isValid()) {
            return;
        }
        for (int i = 0; i < 3; i++) {
            this.mReplaceWithSymbol.setColor(i, this.mSymbol.getColor(i));
        }
        this.mReplaceWithSymbol.setRenderType(this.mRenderType);
        this.mReplaceWithSymbol.setSymbolSize(this.mSymbol.getSymbolSize());
    }

    private void updateDrawData() {
        if (!isValid()) {
            this.mPaintSymbols.clear();
            this.mPaintFrameDataList.clear();
            return;
        }
        this.mPaintSymbols.clear();
        this.mPaintSymbols.add(this.mSymbol);
        if (this.mAnimationType == 7 && this.mReplaceWithSymbol != null) {
            this.mPaintSymbols.add(this.mReplaceWithSymbol);
        }
        ISymbolAnimator symbolAnimator = createAnimator();
        this.mPaintFrameDataList.clear();
        this.mPaintFrameCount = 0;
        this.mAnimationStopKeepEndFrame = true;
        if (symbolAnimator != null) {
            this.mPaintFrameCount = symbolAnimator.direct(this.mPaintSymbols, this.mPaintFrameDataList);
            this.mAnimationStopKeepEndFrame = symbolAnimator.isStopKeepEndFrame();
        }
    }

    private ISymbolAnimator createAnimator() {
        switch (this.mAnimationType) {
            case 1:
            case 2:
            case 6:
                AlphaAnimDirector animation = new AlphaAnimDirector(this.mAnimationType);
                animation.setPlayLayerType(this.mAnimationRange);
                animation.setPlayDirection(this.mAnimationDirection);
                return animation;
            case 3:
            case 4:
                ScaleAnimDirector animation2 = new ScaleAnimDirector(this.mAnimationType);
                animation2.setPlayLayerType(this.mAnimationRange);
                animation2.setPlayDirection(this.mAnimationDirection);
                return animation2;
            case 5:
                VarColorDirector animation3 = new VarColorDirector();
                animation3.setCurStyle(this.mAnimationStyle);
                animation3.setInactiveLayerType(this.mAnimationInactiveLayersStyle);
                animation3.setReverse(this.mAnimationReversing);
                animation3.setIsStaticAnim(this.mIsStaticAnim);
                return animation3;
            case 7:
                ReplaceSymbolAnimDirector animation4 = new ReplaceSymbolAnimDirector();
                animation4.setRangeAnim(this.mAnimationRange);
                animation4.setReplaceType(this.mAnimationReplaceDirection);
                return animation4;
            default:
                return null;
        }
    }

    boolean setRenderType(int type) {
        this.mRenderType = type;
        if (!isValid()) {
            return false;
        }
        this.mSymbol.setRenderType(type);
        if (this.mReplaceWithSymbol != null) {
            this.mReplaceWithSymbol.setRenderType(type);
        }
        updateDrawData();
        return true;
    }

    int getRenderType() {
        return this.mRenderType;
    }

    boolean setColor(int index, int color) {
        if (!isValid()) {
            return false;
        }
        boolean ret = this.mSymbol.setColor(index, color);
        if (ret && this.mReplaceWithSymbol != null) {
            this.mReplaceWithSymbol.setColor(index, color);
        }
        updateDrawData();
        return ret;
    }

    int getColor(int index) {
        if (!isValid()) {
            return -16777216;
        }
        return this.mSymbol.getColor(index);
    }

    void setSymbolIsFollowSystemColorMode(boolean isFollowSystemColorMode) {
        this.mSymbol.setSymbolIsFollowSystemColorMode(isFollowSystemColorMode);
        if (this.mReplaceWithSymbol != null) {
            this.mReplaceWithSymbol.setSymbolIsFollowSystemColorMode(isFollowSystemColorMode);
        }
    }

    Bitmap getBitmap(int frameIndex, int width, int height) throws Throwable {
        Bitmap b = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        if (!isValid()) {
            return b;
        }
        Canvas c = new Canvas(b);
        int oldFrameIndex = this.mPaintFrameIndex;
        this.mPaintFrameIndex = frameIndex;
        draw(c, 0.0f, 0.0f, width, height);
        this.mPaintFrameIndex = oldFrameIndex;
        return b;
    }

    Bitmap currentBitmap() {
        return this.mBitmap;
    }

    void draw(Canvas c, float x, float y, int width, int height) throws Throwable {
        int frameIndex;
        boolean isDrawStatic;
        int layerCount;
        int frameIndex2;
        boolean isDrawStatic2;
        int globalLayerId;
        int i = width;
        int i2 = height;
        if (!isSymbolEngineEnable()) {
            return;
        }
        if (i > 0 && i2 > 0 && this.baseWidth > 0) {
            if (this.baseHeight <= 0 || !isValid()) {
                return;
            }
            updateGlyphPath();
            if (this.mBitmap == null || this.mBitmap.getWidth() != i || this.mBitmap.getHeight() != i2) {
                this.mBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
                this.mCanvas = new Canvas(this.mBitmap);
            } else {
                this.mCanvas.drawColor(0, PorterDuff.Mode.CLEAR);
            }
            int frameIndex3 = this.mPaintFrameIndex;
            boolean isDrawStatic3 = frameIndex3 == -1;
            int globalLayerId2 = 0;
            int symbolIdx = 0;
            while (symbolIdx < this.mPaintSymbols.size()) {
                FontSymbol symbol = this.mPaintSymbols.get(symbolIdx);
                if (symbol == null || ((isDrawStatic3 && symbolIdx > 0) || (layerCount = symbol.getLayerCount()) == 0)) {
                    frameIndex = frameIndex3;
                    isDrawStatic = isDrawStatic3;
                } else {
                    int crtSymbolGlobalLayerIdStartVal = globalLayerId2;
                    globalLayerId2 += layerCount;
                    int layerIdx = 0;
                    while (layerIdx < layerCount) {
                        Path path = symbol.getLayerPath(layerIdx);
                        if (path == null) {
                            frameIndex2 = frameIndex3;
                            isDrawStatic2 = isDrawStatic3;
                            globalLayerId = globalLayerId2;
                        } else {
                            this.mMatrix.reset();
                            int paintARGB = symbol.getCrtRenderTypeLayerColorArgb(layerIdx);
                            boolean isShow = true;
                            if (isDrawStatic3 || this.mPaintFrameDataList.isEmpty()) {
                                frameIndex2 = frameIndex3;
                                isDrawStatic2 = isDrawStatic3;
                                globalLayerId = globalLayerId2;
                            } else {
                                int crtGlobalLayerId = crtSymbolGlobalLayerIdStartVal + layerIdx;
                                List<ISymbolAnimator.FrameData> crtLayerFrameDataList = this.mPaintFrameDataList.get(crtGlobalLayerId);
                                if (crtLayerFrameDataList.isEmpty()) {
                                    frameIndex2 = frameIndex3;
                                    isDrawStatic2 = isDrawStatic3;
                                    globalLayerId = globalLayerId2;
                                } else {
                                    isDrawStatic2 = isDrawStatic3;
                                    ISymbolAnimator.FrameData frameData = crtLayerFrameDataList.get(Math.min(frameIndex3, crtLayerFrameDataList.size() - 1));
                                    paintARGB = frameData.getArgb();
                                    isShow = frameData.isShow();
                                    frameIndex2 = frameIndex3;
                                    Matrix matrix = this.mMatrix;
                                    globalLayerId = globalLayerId2;
                                    int globalLayerId3 = this.baseWidth;
                                    frameData.getMatrix(matrix, globalLayerId3, this.baseHeight);
                                }
                            }
                            if (isShow) {
                                List<PorterDuff.Mode> lstPaintMode = symbol.getCrtRenderTypeLayerPathDrawType(layerIdx);
                                this.currentPaintPath.set(path);
                                this.mMatrix.postTranslate((i - this.baseWidth) / 2.0f, (i2 - this.baseHeight) / 2.0f);
                                this.currentPaintPath.transform(this.mMatrix);
                                for (int modeIdx = 0; modeIdx < lstPaintMode.size(); modeIdx++) {
                                    PorterDuff.Mode paintMode = lstPaintMode.get(modeIdx);
                                    int crtModePaintARGB = paintARGB;
                                    if (paintMode == PorterDuff.Mode.DST_OUT) {
                                        crtModePaintARGB |= -16777216;
                                    }
                                    this.mPaint.setXfermode(getXfermode(paintMode));
                                    this.mPaint.setColor(crtModePaintARGB);
                                    this.mCanvas.drawPath(this.currentPaintPath, this.mPaint);
                                }
                            }
                        }
                        layerIdx++;
                        i = width;
                        i2 = height;
                        frameIndex3 = frameIndex2;
                        isDrawStatic3 = isDrawStatic2;
                        globalLayerId2 = globalLayerId;
                    }
                    frameIndex = frameIndex3;
                    isDrawStatic = isDrawStatic3;
                }
                symbolIdx++;
                i = width;
                i2 = height;
                frameIndex3 = frameIndex;
                isDrawStatic3 = isDrawStatic;
            }
            this.mBitmapPaint.setAlpha(this.mAlpha);
            c.drawBitmap(this.mBitmap, x, y, (Paint) null);
        }
    }

    void setAlpha(int alpha) {
        if (alpha < 0) {
            alpha = 0;
        } else if (alpha > 255) {
            alpha = 255;
        }
        this.mAlpha = alpha;
    }

    int currentFrame() {
        return this.mPaintFrameIndex;
    }

    int frameCount() {
        return this.mPaintFrameCount;
    }

    boolean setFrame(int index) {
        if (!isSymbolEngineEnable() || !isValid() || index < -1 || index >= this.mPaintFrameCount) {
            return false;
        }
        this.mPaintFrameIndex = index;
        return true;
    }

    public void setRunning(boolean isRunning) {
        this.mIsRunning = isRunning;
        if (!isRunning) {
            setFrame(this.mAnimationStopKeepEndFrame ? this.mPaintFrameIndex : -1);
        } else {
            setAnimationType(this.mAnimationType);
        }
    }

    public boolean isRunning() {
        return this.mIsRunning;
    }

    void setWght(int wght) {
        if (!isValid()) {
            return;
        }
        this.mSymbol.setWghtValue(wght);
        if (this.mReplaceWithSymbol != null) {
            this.mReplaceWithSymbol.setWghtValue(wght);
        }
    }

    void setOpsz(int opsz) {
        if (!isSymbolEngineEnable() || !isValid()) {
            return;
        }
        this.mSymbol.setOpszValue(opsz);
        if (this.mReplaceWithSymbol != null) {
            this.mReplaceWithSymbol.setOpszValue(opsz);
        }
    }

    void setSymbolSize(int textSize) {
        if (!isSymbolEngineEnable() || !isValid()) {
            return;
        }
        this.mSymbol.setSymbolSize(textSize);
        if (this.mReplaceWithSymbol != null) {
            this.mReplaceWithSymbol.setSymbolSize(textSize);
        }
    }

    void updateGlyphPath() throws Throwable {
        if (!isSymbolEngineEnable() || !isValid()) {
            return;
        }
        this.mSymbol.updateGlyphPath();
        if (this.mReplaceWithSymbol != null) {
            this.mReplaceWithSymbol.updateGlyphPath();
        }
        int[] size = new int[2];
        this.mSymbol.getSize(size);
        this.baseWidth = size[0];
        this.baseHeight = size[1];
    }

    private Xfermode getXfermode(PorterDuff.Mode mode) {
        Xfermode xfermode = this.mXfermodeMap.get(mode);
        if (xfermode == null) {
            Xfermode xfermode2 = new PorterDuffXfermode(mode);
            this.mXfermodeMap.put(mode, xfermode2);
            return xfermode2;
        }
        return xfermode;
    }
}
