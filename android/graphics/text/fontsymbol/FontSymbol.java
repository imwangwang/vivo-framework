package android.graphics.text.fontsymbol;

import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.text.fontsymbol.animation.ISymbolAnimator;
import android.text.TextPaint;
import android.util.Log;
import android.util.LruCache;
import android.util.SizeF;
import dalvik.annotation.optimization.CriticalNative;
import dalvik.annotation.optimization.FastNative;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import libcore.util.NativeAllocationRegistry;

/* loaded from: classes.dex */
public class FontSymbol {
    public static final int COLOR_COUNT = 3;
    public static final int COMPONENT_TYPE_NONE = 0;
    public static final int COMPONENT_TYPE_SLASH = 1;
    private static final int DEFAULT_COLOR = -16777216;
    static final String LOG_TAG = "FontSymbol";
    private static final int MONO_RENDER_TYPE_DRAW = 3;
    private static final int MONO_RENDER_TYPE_ERASE = 1;
    private static final int MONO_RENDER_TYPE_HIDE = 0;
    private static final int MONO_RENDER_TYPE_XOR = 2;
    private static final int MULTICOLOR_RENDER_TYPE_COLOR_ID = 2;
    private static final int MULTICOLOR_RENDER_TYPE_COLOR_ID_Dark = 4;
    private static final int MULTICOLOR_RENDER_TYPE_COLOR_ID_Light = 3;
    private static final int MULTICOLOR_RENDER_TYPE_ERASE = 1;
    private static final int MULTICOLOR_RENDER_TYPE_HIDE = 0;
    private static final int PALETTE_RENDER_TYPE_ERASE = 1;
    private static final int PALETTE_RENDER_TYPE_HIDE = 0;
    private static final int PALETTE_RENDER_TYPE_LAYER1 = 3;
    private static final int PALETTE_RENDER_TYPE_LAYER2 = 4;
    private static final int PALETTE_RENDER_TYPE_LAYER3 = 5;
    private static final int PALETTE_RENDER_TYPE_XOR = 2;
    static final String SYMBOL_FONT_FAMILY = "vivosymbol";
    private static final int SYMBOL_OPSZ_DEFAULT = 16;
    private static final int SYMBOL_OPSZ_MAX = 22;
    private static final int SYMBOL_OPSZ_MIN = 10;
    private static final int SYMBOL_SIZE_DEFAULT = 100;
    private static final int SYMBOL_UNICODE_MAX_VALUE = 1073152;
    private static final int SYMBOL_UNICODE_MIN_VALUE = 1060864;
    private static final int SYMBOL_WGHT_DEFAULT = 100;
    private static final int SYMBOL_WGHT_MAX = 900;
    private static final int SYMBOL_WGHT_MIN = 100;
    private static final int UNICODE_SIZE_DIFF_VALUE = 12288;
    private static Paint sMeasurePaint;
    private LayerData[] mLayerData;
    private final long mNativePtr;
    private final int mUnicode;
    private static boolean sIsDark = false;
    private static final int[] LAYER_COLOR_ALPHA = {255, 127, 45};
    private static final NativeAllocationRegistry sRegistry = NativeAllocationRegistry.createMalloced(FontSymbol.class.getClassLoader(), nGetReleaseFunc());
    private float mSymbolHeight = 100.0f;
    private float mSymbolWidth = 100.0f;
    private final Paint.FontMetrics mFontMetrics = new Paint.FontMetrics();
    private int mWghtValue = 100;
    private boolean isWghtChange = true;
    private int mOpszValue = 16;
    private int mFontSize = 100;
    private boolean isFontSizeChange = true;
    private final Path mGlyphPath = new Path();
    private final int[] mCurColors = {DEFAULT_COLOR, DEFAULT_COLOR, DEFAULT_COLOR};
    private final int[] mCurColorIDs = {6, 6, 6};
    private final float[] mCurAlphas = {1.0f, 1.0f, 1.0f};
    private boolean mIsFollowSystemColorMode = true;
    private Path[] mLayerPaths = null;
    private int mCurRenderType = 0;
    private int mAnimationGroupCount = 0;

    private static native int nGetGroupCount(long j);

    private static native int nGetLayerComponentType(long j, int i);

    private static native int nGetLayerCount(long j);

    private static native int nGetLayerFlags(long j, int i);

    private static native int nGetLayerGroupId(long j, int i);

    private static native int nGetLayerMonoModeColor(long j, int i);

    private static native int nGetLayerMultiModeColorARGB(long j, int i);

    private static native int nGetLayerMultiModeColorId(long j, int i);

    private static native int nGetLayerMultiModeType(long j, int i);

    private static native int nGetLayerPaletteModeColor(long j, int i);

    private static native void nGetLayerPath(long j, int i, long j2);

    @CriticalNative
    private static native long nGetReleaseFunc();

    private static native int nGetSymbolUnicodeByName(String str);

    @FastNative
    private static native long nInit(int i);

    private static native void nInitSymbolEngine(long j);

    private static native boolean nIsEnableSymbol();

    private static native void nSetEnableSymbol(boolean z);

    private static native void nSetGlyphPath(long j, long j2);

    public static class FontSymbolLog {
        private static String className;
        private static int lineNumber;
        private static String methodName;
        private static boolean open = false;

        private FontSymbolLog() {
            throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
        }

        public static boolean isOpen() {
            return open;
        }

        public static void setOpen(boolean open2) {
            open = open2;
        }

        private static void getMethodName(StackTraceElement[] elements) {
            if (elements == null || elements.length < 2) {
                return;
            }
            className = elements[1].getFileName();
            methodName = elements[1].getMethodName();
            lineNumber = elements[1].getLineNumber();
        }

        private static String createMsg(String msg) {
            StringBuffer buffer = new StringBuffer();
            buffer.append("[FontSymbolLog]");
            buffer.append(methodName);
            buffer.append("[").append(className).append(":").append(lineNumber).append("]");
            buffer.append(msg);
            return buffer.toString();
        }

        private static Object handleMsg(Object msg) {
            if (msg == null) {
                return "[null]";
            }
            if (msg.toString().trim().isEmpty()) {
                return "[\"\"]";
            }
            return msg.toString().trim();
        }

        public static void v(Object msg) {
            if (!open) {
                return;
            }
            Object msg2 = handleMsg(msg);
            getMethodName(new Throwable().getStackTrace());
            Log.v(className, createMsg(msg2.toString()));
        }

        public static void d(Object msg) {
            if (!open) {
                return;
            }
            Object msg2 = handleMsg(msg);
            getMethodName(new Throwable().getStackTrace());
            Log.d(className, createMsg(msg2.toString()));
        }

        public static void i(Object msg) {
            if (!open) {
                return;
            }
            Object msg2 = handleMsg(msg);
            getMethodName(new Throwable().getStackTrace());
            Log.i(className, createMsg(msg2.toString()));
        }

        public static void w(Object msg) {
            if (!open) {
                return;
            }
            Object msg2 = handleMsg(msg);
            getMethodName(new Throwable().getStackTrace());
            Log.w(className, createMsg(msg2.toString()));
        }

        public static void e(Object msg) {
            if (!open) {
                return;
            }
            Object msg2 = handleMsg(msg);
            getMethodName(new Throwable().getStackTrace());
            Log.e(className, createMsg(msg2.toString()));
        }
    }

    private static class FontSymbolColorUtils {
        public static final int COLOR_ID_ACCENT = 0;
        public static final int COLOR_ID_BASE = 1;
        public static final int COLOR_ID_CUSTOM = 2;
        public static final int COLOR_ID_QUATERNARY = 5;
        public static final int COLOR_ID_SECONDARY = 3;
        public static final int COLOR_ID_TERTIARY = 4;
        private static final HashMap<Integer, Integer> MAP_COLOR_ID_TO_ARGB = new HashMap<Integer, Integer>() { // from class: android.graphics.text.fontsymbol.FontSymbol.FontSymbolColorUtils.1
            {
                Integer numValueOf = Integer.valueOf(FontSymbol.DEFAULT_COLOR);
                put(0, numValueOf);
                put(1, numValueOf);
                put(3, 2130706432);
                put(4, 754974720);
                put(5, 335544320);
                put(6, numValueOf);
                put(-6, -1);
                put(7, -1229221);
                put(-7, -1093012);
                put(8, -1225401);
                put(-8, -1089702);
                put(9, -31442);
                put(-9, -1076925);
                put(10, -22999);
                put(-10, -20673);
                put(11, -605952);
                put(-11, -605952);
                put(12, -13451435);
                put(-12, -12073370);
                put(13, -15288168);
                put(-13, -13645655);
                put(14, -16731201);
                put(-14, -15025210);
                put(15, -15763457);
                put(-15, -14187009);
                put(16, -12492801);
                put(-16, -11243521);
                put(17, -11053105);
                put(-17, -9934636);
                put(18, -5287202);
                put(-18, -4758303);
                put(19, -51658);
                put(-19, -46518);
                put(20, -34505);
                put(-20, -30901);
                put(21, -14369142);
                put(-21, -12925546);
                put(22, -436207616);
                put(-22, -419430401);
                put(23, -872415232);
                put(-23, -419430401);
                put(24, -1509949440);
                put(-24, -1493172225);
                put(25, 2013265920);
                put(-25, -2130706433);
                put(26, 1493172224);
                put(-26, 1946157055);
                put(27, 1291845632);
                put(-27, 1946157055);
                put(28, 520093696);
                put(-28, 1308622847);
                put(29, 335544320);
                put(-29, 654311423);
                put(30, 218103808);
                put(-30, 654311423);
                put(31, 134217728);
                put(-31, 654311423);
                put(32, numValueOf);
                put(-32, numValueOf);
                put(33, -15132391);
                put(-33, -1644826);
                put(34, -13421773);
                put(-34, -1644826);
                put(35, -10921639);
                put(-35, -5855578);
                put(36, -7895161);
                put(-36, -8355712);
                put(37, -5855578);
                put(-37, -9211021);
                put(38, -5066062);
                put(-38, -9211021);
                put(39, -2039584);
                put(-39, -3881788);
                put(40, -1315861);
                put(-40, -14277082);
                put(41, -855310);
                put(-41, -14277082);
                put(42, -460552);
                put(-42, -14277082);
                put(43, -1);
                put(-43, -1);
            }
        };
        private static final Map<String, Integer> MAP_COLOR_NAME_TO_ID = new HashMap<String, Integer>() { // from class: android.graphics.text.fontsymbol.FontSymbol.FontSymbolColorUtils.2
            {
                put("accent", 0);
                put("custom", 2);
                put("base", 1);
                put("secondary", 3);
                put("tertiary", 4);
                put("quaternary", 5);
                put("default", 6);
                put("systemPink", 7);
                put("systemRed", 8);
                put("systemOrange", 9);
                put("systemAmber", 10);
                put("systemYellow", 11);
                put("systemGreen", 12);
                put("systemTeal", 13);
                put("systemCyan", 14);
                put("systemBlue", 15);
                put("systemBrandBlue", 16);
                put("systemIndigo", 17);
                put("systemPurple", 18);
                put("functionalRed", 19);
                put("functionalOrange", 20);
                put("functionalGreen", 21);
                put("grey1Vibrait", 22);
                put("grey2Vibrait", 23);
                put("grey3Vibrait", 24);
                put("grey4Vibrait", 25);
                put("grey5Vibrait", 26);
                put("grey6Vibrait", 27);
                put("grey7Vibrait", 28);
                put("grey8Vibrait", 29);
                put("grey9Vibrait", 30);
                put("grey10Vibrait", 31);
                put("black", 32);
                put("grey1", 33);
                put("grey2", 34);
                put("grey3", 35);
                put("grey4", 36);
                put("grey5", 37);
                put("grey6", 38);
                put("grey7", 39);
                put("grey8", 40);
                put("grey9", 41);
                put("grey10", 42);
                put("white", 43);
            }
        };

        private FontSymbolColorUtils() {
        }

        public static boolean isTransparentColorId(int curColorID) {
            return curColorID == 0 || curColorID == 1 || curColorID == 3 || curColorID == 4 || curColorID == 5;
        }

        public static int getColorIdByName(String name) {
            return MAP_COLOR_NAME_TO_ID.getOrDefault(name, 6).intValue();
        }

        public static int getArgbByColorId(int colorId) {
            return MAP_COLOR_ID_TO_ARGB.getOrDefault(Integer.valueOf(colorId), Integer.valueOf(FontSymbol.DEFAULT_COLOR)).intValue();
        }
    }

    private static class FontSymbolTextPaintUtils {
        private static final LruCache<Integer, TextPaint> mTextPaintMap = new LruCache<>(15);
        private static final Paint.FontMetrics measureFontMetrics = new Paint.FontMetrics();
        private static final Object lock = new Object();

        private FontSymbolTextPaintUtils() {
        }

        private static TextPaint getTextPaint(Integer wght) {
            TextPaint outPaint = mTextPaintMap.get(wght);
            if (outPaint == null) {
                TextPaint outPaint2 = new TextPaint();
                outPaint2.setColor(FontSymbol.DEFAULT_COLOR);
                outPaint2.setTypeface(Typeface.create(FontSymbol.SYMBOL_FONT_FAMILY, 0));
                outPaint2.setFontVariationSettings("'wght' " + wght);
                mTextPaintMap.put(wght, outPaint2);
                return outPaint2;
            }
            return outPaint;
        }

        public static float[] getTextPath(int unicode, int wght, int fontSize, Path path) throws Throwable {
            float[] symbolSize = new float[2];
            char[] chars = Character.toChars(unicode);
            synchronized (lock) {
                try {
                } catch (Throwable th) {
                    th = th;
                }
                try {
                    TextPaint textPaint = getTextPaint(Integer.valueOf(wght));
                    textPaint.setTextSize(fontSize);
                    textPaint.getFontMetrics(measureFontMetrics);
                    float ascender = measureFontMetrics.ascent;
                    float descender = measureFontMetrics.descent;
                    symbolSize[0] = textPaint.measureText(chars, 0, chars.length);
                    symbolSize[1] = descender - ascender;
                    textPaint.getTextPath(chars, 0, chars.length, 0.0f, -ascender, path);
                    return symbolSize;
                } catch (Throwable th2) {
                    th = th2;
                    throw th;
                }
            }
        }
    }

    private static final class LayerData {
        public int componentType;
        public int groupId;
        public boolean isActivateVarColorAnimation;
        public boolean isAlwaysPulse;
        public boolean isClearLatestContent;
        public int monoRenderType;
        public int multiColorRenderColorARGB;
        public int multiColorRenderColorId;
        public int multiColorRenderType;
        public int paletteRenderType;

        private LayerData() {
            this.groupId = 0;
            this.monoRenderType = 3;
            this.paletteRenderType = 3;
            this.multiColorRenderType = 2;
            this.multiColorRenderColorId = 0;
            this.multiColorRenderColorARGB = FontSymbol.DEFAULT_COLOR;
            this.isClearLatestContent = false;
            this.isActivateVarColorAnimation = false;
            this.isAlwaysPulse = false;
            this.componentType = 0;
        }
    }

    public static boolean isEnableSymbol() {
        return nIsEnableSymbol();
    }

    public static void setEnableSymbol(boolean enable) {
        nSetEnableSymbol(enable);
    }

    public static void initSymbolEngine(long typefaceNativePtr) {
        nInitSymbolEngine(typefaceNativePtr);
    }

    public static int getColorIdByColorName(String colorName) {
        return FontSymbolColorUtils.getColorIdByName(colorName);
    }

    public static SizeF measureSymbolSize(String symbolName, int textSize, int wght) {
        int unicode = nGetSymbolUnicodeByName(getSymbolName(symbolName));
        return measureSymbolSize(tryGetUnicodeValueByName(symbolName, unicode), textSize, wght);
    }

    public static SizeF measureSymbolSize(int unicode, int textSize, int wght) {
        if (unicode == 0) {
            return new SizeF(0.0f, 0.0f);
        }
        if (sMeasurePaint == null) {
            sMeasurePaint = new TextPaint();
            Typeface tf = Typeface.create(SYMBOL_FONT_FAMILY, 0);
            sMeasurePaint.setTypeface(tf);
        }
        sMeasurePaint.setTextSize(textSize);
        sMeasurePaint.setFontVariationSettings("'wght' " + wght);
        Paint.FontMetrics metrics = new Paint.FontMetrics();
        char[] chars = Character.toChars(unicode);
        sMeasurePaint.getFontMetrics(metrics);
        float ascender = metrics.ascent;
        float descender = metrics.descent;
        return new SizeF(sMeasurePaint.measureText(chars, 0, chars.length), descender - ascender);
    }

    public static final class Builder {
        public String mName;
        public int mUnicode;

        public Builder setSymbolUnicode(int unicode) {
            this.mUnicode = unicode;
            return this;
        }

        public Builder setSymbolName(String name) {
            this.mName = name;
            return this;
        }

        public FontSymbol build() {
            return FontSymbol.build(this);
        }
    }

    public long getNativePtr() {
        return this.mNativePtr;
    }

    public int getWghtValue() {
        return this.mWghtValue;
    }

    public int getOpszValue() {
        return this.mOpszValue;
    }

    public static boolean isSymbolExist(int unicode) {
        return tryInitSymbolNative(unicode) != 0;
    }

    public static boolean isSymbolExist(String symbolName) {
        int unicode = nGetSymbolUnicodeByName(getSymbolName(symbolName));
        return nInit(unicode) != 0;
    }

    private static boolean isSymbolUnicodeInvalid(int unicode) {
        return unicode < 1048576 || unicode >= 1085440;
    }

    private static int tryGetMidUnicode(int unicode) {
        if (isSymbolUnicodeInvalid(unicode)) {
            return -1;
        }
        if (unicode < SYMBOL_UNICODE_MIN_VALUE) {
            return unicode + UNICODE_SIZE_DIFF_VALUE;
        }
        if (unicode >= SYMBOL_UNICODE_MAX_VALUE) {
            return unicode - 12288;
        }
        return unicode;
    }

    private static void getOtherLevelUnicode(int unicode, int[] otherUnicodes) {
        if (otherUnicodes.length != 2 || isSymbolUnicodeInvalid(unicode)) {
            return;
        }
        if (unicode < SYMBOL_UNICODE_MIN_VALUE) {
            otherUnicodes[0] = unicode + UNICODE_SIZE_DIFF_VALUE;
            otherUnicodes[1] = unicode + 24576;
        } else if (unicode >= SYMBOL_UNICODE_MAX_VALUE) {
            otherUnicodes[0] = unicode - 24576;
            otherUnicodes[1] = unicode - 12288;
        } else {
            otherUnicodes[0] = unicode - 12288;
            otherUnicodes[1] = unicode + UNICODE_SIZE_DIFF_VALUE;
        }
    }

    private static long tryInitSymbolNative(int unicode) {
        if (isSymbolUnicodeInvalid(unicode)) {
            return 0L;
        }
        long nativePtr = nInit(unicode);
        if (nativePtr != 0) {
            return nativePtr;
        }
        int[] otherUnicodes = new int[2];
        getOtherLevelUnicode(unicode, otherUnicodes);
        for (int otherUnicode : otherUnicodes) {
            long nativePtr2 = nInit(otherUnicode);
            if (nativePtr2 != 0) {
                return nativePtr2;
            }
        }
        return 0L;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:16:0x003a  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private static java.lang.String getSymbolName(java.lang.String r4) {
        /*
            java.lang.String r0 = ".[^.]*$"
            java.util.regex.Pattern r0 = java.util.regex.Pattern.compile(r0)
            java.util.regex.Matcher r1 = r0.matcher(r4)
            boolean r2 = r1.find()
            if (r2 == 0) goto L46
            java.lang.String r2 = r1.group()
            int r3 = r2.hashCode()
            switch(r3) {
                case 1092433187: goto L30;
                case 1419683789: goto L26;
                case 1426489753: goto L1c;
                default: goto L1b;
            }
        L1b:
            goto L3a
        L1c:
            java.lang.String r3 = ".small"
            boolean r3 = r2.equals(r3)
            if (r3 == 0) goto L1b
            r3 = 0
            goto L3b
        L26:
            java.lang.String r3 = ".large"
            boolean r3 = r2.equals(r3)
            if (r3 == 0) goto L1b
            r3 = 2
            goto L3b
        L30:
            java.lang.String r3 = ".medium"
            boolean r3 = r2.equals(r3)
            if (r3 == 0) goto L1b
            r3 = 1
            goto L3b
        L3a:
            r3 = -1
        L3b:
            switch(r3) {
                case 0: goto L3f;
                case 1: goto L3f;
                case 2: goto L3f;
                default: goto L3e;
            }
        L3e:
            goto L46
        L3f:
            java.lang.String r3 = ""
            java.lang.String r3 = r1.replaceAll(r3)
            return r3
        L46:
            return r4
        */
        throw new UnsupportedOperationException("Method not decompiled: android.graphics.text.fontsymbol.FontSymbol.getSymbolName(java.lang.String):java.lang.String");
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:16:0x003e  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private static int tryGetUnicodeValueByName(java.lang.String r5, int r6) {
        /*
            java.lang.String r0 = ".[^.]*$"
            java.util.regex.Pattern r0 = java.util.regex.Pattern.compile(r0)
            java.util.regex.Matcher r1 = r0.matcher(r5)
            int r2 = tryGetMidUnicode(r6)
            boolean r3 = r1.find()
            if (r3 == 0) goto L49
            java.lang.String r3 = r1.group()
            int r4 = r3.hashCode()
            switch(r4) {
                case 1092433187: goto L34;
                case 1419683789: goto L2a;
                case 1426489753: goto L20;
                default: goto L1f;
            }
        L1f:
            goto L3e
        L20:
            java.lang.String r4 = ".small"
            boolean r4 = r3.equals(r4)
            if (r4 == 0) goto L1f
            r4 = 0
            goto L3f
        L2a:
            java.lang.String r4 = ".large"
            boolean r4 = r3.equals(r4)
            if (r4 == 0) goto L1f
            r4 = 1
            goto L3f
        L34:
            java.lang.String r4 = ".medium"
            boolean r4 = r3.equals(r4)
            if (r4 == 0) goto L1f
            r4 = 2
            goto L3f
        L3e:
            r4 = -1
        L3f:
            switch(r4) {
                case 0: goto L46;
                case 1: goto L43;
                default: goto L42;
            }
        L42:
            return r2
        L43:
            int r4 = r2 + 12288
            return r4
        L46:
            int r4 = r2 + (-12288)
            return r4
        L49:
            return r6
        */
        throw new UnsupportedOperationException("Method not decompiled: android.graphics.text.fontsymbol.FontSymbol.tryGetUnicodeValueByName(java.lang.String, int):int");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static FontSymbol build(Builder b) {
        int unicode = b.mUnicode;
        if (unicode == 0 && !b.mName.isEmpty()) {
            int unicode2 = nGetSymbolUnicodeByName(getSymbolName(b.mName));
            if (unicode2 == 0) {
                return null;
            }
            unicode = tryGetUnicodeValueByName(b.mName, unicode2);
        }
        if (unicode <= 0) {
            return null;
        }
        long symbolNativePtr = tryInitSymbolNative(unicode);
        if (symbolNativePtr == 0) {
            return null;
        }
        return new FontSymbol(unicode, symbolNativePtr);
    }

    private FontSymbol(int unicode, long symbolNativePtr) {
        this.mUnicode = unicode;
        this.mNativePtr = symbolNativePtr;
        sRegistry.registerNativeAllocation(this, this.mNativePtr);
        updateGlyphLayerData();
    }

    public int setWghtValue(int value) {
        if (value == this.mWghtValue) {
            return value;
        }
        this.isWghtChange = true;
        if (value < 100) {
            this.mWghtValue = 100;
        } else {
            this.mWghtValue = Math.min(value, SYMBOL_WGHT_MAX);
        }
        return this.mWghtValue;
    }

    public int setOpszValue(int value) {
        if (value < 10) {
            this.mOpszValue = 10;
        } else {
            this.mOpszValue = Math.min(value, 22);
        }
        return this.mOpszValue;
    }

    public int setSymbolSize(int size) {
        if (size == this.mFontSize) {
            return size;
        }
        this.mFontSize = size;
        this.isFontSizeChange = true;
        return this.mFontSize;
    }

    public void setWghtOpszValue(int wghtValue, int opszValue) {
        setWghtValue(wghtValue);
        setOpszValue(opszValue);
    }

    public boolean setColor(int index, int color) {
        if (index < 0 || index > this.mCurColors.length) {
            return false;
        }
        this.mCurColors[index] = color;
        this.mCurColorIDs[index] = 2;
        return true;
    }

    public int getColor(int index) {
        if (index < 0 || index >= this.mCurColors.length) {
            return DEFAULT_COLOR;
        }
        return this.mCurColors[index];
    }

    public void setCrtColorIds(int layerIndex, int id) {
        this.mCurColorIDs[layerIndex] = id;
    }

    public int getCrtColorIds(int layerIndex) {
        return this.mCurColorIDs[layerIndex];
    }

    public void setAlpha(int layerIndex, float alpha) {
        this.mCurAlphas[layerIndex] = Math.min(alpha, 1.0f);
    }

    public void setSymbolIsFollowSystemColorMode(boolean isFollowSystemColorMode) {
        this.mIsFollowSystemColorMode = isFollowSystemColorMode;
    }

    public int getSymbolSize() {
        return this.mFontSize;
    }

    public void setRenderType(int type) {
        if (type < 0 || type > 3) {
            this.mCurRenderType = 0;
        } else {
            this.mCurRenderType = type;
        }
    }

    public int getRenderType() {
        return this.mCurRenderType;
    }

    public void getSize(int[] size) {
        size[0] = (int) this.mSymbolWidth;
        size[1] = (int) this.mSymbolHeight;
    }

    public int getLayerCount() {
        return this.mLayerData.length;
    }

    public int getGroupCount() {
        return this.mAnimationGroupCount;
    }

    public int getLayerGroupId(int layerIndex) {
        if (layerIndex < 0 || layerIndex >= getLayerCount()) {
            return -1;
        }
        LayerData ld = this.mLayerData[layerIndex];
        return ld.groupId;
    }

    public Path getLayerPath(int layerIndex) {
        if (layerIndex < 0 || layerIndex >= getLayerCount()) {
            return null;
        }
        return this.mLayerPaths[layerIndex];
    }

    public int getColorLayerCount() {
        return this.mCurColors.length;
    }

    public List<PorterDuff.Mode> getCrtRenderTypeLayerPathDrawType(int layerIndex) {
        List<PorterDuff.Mode> types = new ArrayList<>();
        if (layerIndex < 0 || layerIndex >= getLayerCount()) {
            return types;
        }
        LayerData ld = this.mLayerData[layerIndex];
        if (ld.isClearLatestContent) {
            types.add(PorterDuff.Mode.DST_OUT);
        }
        if (this.mCurRenderType == 0) {
            if (ld.monoRenderType == 0) {
                types.add(PorterDuff.Mode.DST);
            } else if (ld.monoRenderType == 1) {
                types.add(PorterDuff.Mode.DST_OUT);
            } else if (ld.monoRenderType == 2) {
                types.add(PorterDuff.Mode.XOR);
            } else {
                types.add(PorterDuff.Mode.SRC_OVER);
            }
        } else if (this.mCurRenderType == 2 || this.mCurRenderType == 1) {
            if (ld.paletteRenderType == 0) {
                types.add(PorterDuff.Mode.DST);
            } else if (ld.paletteRenderType == 1) {
                types.add(PorterDuff.Mode.DST_OUT);
            } else if (ld.paletteRenderType == 2) {
                types.add(PorterDuff.Mode.XOR);
            } else {
                types.add(PorterDuff.Mode.SRC_OVER);
            }
        } else if (this.mCurRenderType == 3) {
            if (ld.multiColorRenderType == 0) {
                types.add(PorterDuff.Mode.DST);
            } else if (ld.multiColorRenderType == 1) {
                types.add(PorterDuff.Mode.DST_OUT);
            } else {
                types.add(PorterDuff.Mode.SRC_OVER);
            }
        }
        return types;
    }

    public int getLayerComposeType(int layerIndex) {
        if (layerIndex < 0 || layerIndex >= getLayerCount()) {
            return 0;
        }
        return this.mLayerData[layerIndex].componentType;
    }

    public boolean getLayerIsActivateVariableColor(int layerIndex) {
        if (layerIndex < 0 || layerIndex >= getLayerCount()) {
            return false;
        }
        return this.mLayerData[layerIndex].isActivateVarColorAnimation;
    }

    public boolean getLayerIsAlwaysPulse(int layerIndex) {
        if (layerIndex < 0 || layerIndex >= getLayerCount()) {
            return false;
        }
        return this.mLayerData[layerIndex].isAlwaysPulse;
    }

    public int getCrtRenderTypeLayerColorArgb(int layerIndex, boolean isDark) {
        int curLayerRenderType;
        if (layerIndex < 0 || layerIndex >= getLayerCount()) {
            return DEFAULT_COLOR;
        }
        updateCurColorValue(isDark);
        LayerData ld = this.mLayerData[layerIndex];
        if (this.mCurRenderType == 0) {
            int argb = this.mCurColors[0];
            return argb;
        }
        if (this.mCurRenderType == 1) {
            int layerAlpha = LAYER_COLOR_ALPHA[0];
            if (ld.paletteRenderType == 4) {
                layerAlpha = LAYER_COLOR_ALPHA[1];
            } else if (ld.paletteRenderType == 5) {
                layerAlpha = LAYER_COLOR_ALPHA[2];
            }
            int argb2 = ISymbolAnimator.AnimUtils.transAlpha(this.mCurColors[0], layerAlpha << 24);
            return argb2;
        }
        if (this.mCurRenderType == 2) {
            if (ld.paletteRenderType == 4) {
                int argb3 = this.mCurColors[1];
                return argb3;
            }
            if (ld.paletteRenderType == 5) {
                int argb4 = this.mCurColors[2];
                return argb4;
            }
            int argb5 = this.mCurColors[0];
            return argb5;
        }
        if (this.mCurRenderType != 3 || (curLayerRenderType = ld.multiColorRenderType) == 0 || curLayerRenderType == 1) {
            return DEFAULT_COLOR;
        }
        if (ld.multiColorRenderColorId == 2) {
            int argb6 = ld.multiColorRenderColorARGB;
            return argb6;
        }
        int curId = ld.multiColorRenderColorId;
        int colorIdARGB = FontSymbolColorUtils.getArgbByColorId(curId);
        if (FontSymbolColorUtils.isTransparentColorId(curId)) {
            colorIdARGB = ISymbolAnimator.AnimUtils.transAlpha(this.mCurColors[0], colorIdARGB);
        } else {
            boolean isUseDarkArgb = (sIsDark && curLayerRenderType == 2) || curLayerRenderType == 4;
            if (isUseDarkArgb) {
                colorIdARGB = FontSymbolColorUtils.getArgbByColorId(-curId);
            }
        }
        int crtLayerAlpha = ld.multiColorRenderColorARGB & DEFAULT_COLOR;
        int argb7 = ISymbolAnimator.AnimUtils.transAlpha(colorIdARGB, crtLayerAlpha);
        return argb7;
    }

    private void updateCurColorValue(boolean isDark) {
        int color;
        boolean isCrtDark = this.mIsFollowSystemColorMode && isDark;
        int maxColorIndex = this.mCurColors.length - 1;
        for (int i = 0; i < this.mCurColorIDs.length; i++) {
            int curColorID = this.mCurColorIDs[i];
            if (curColorID != 2) {
                int color2 = this.mCurColors[Math.min(i, maxColorIndex)] | DEFAULT_COLOR;
                if (FontSymbolColorUtils.isTransparentColorId(curColorID)) {
                    int alpha = FontSymbolColorUtils.getArgbByColorId(curColorID);
                    color = ISymbolAnimator.AnimUtils.transAlpha(color2, alpha);
                } else {
                    color = FontSymbolColorUtils.getArgbByColorId(isCrtDark ? -Math.abs(curColorID) : curColorID);
                }
                this.mCurColors[Math.min(i, maxColorIndex)] = ISymbolAnimator.AnimUtils.transAlpha(color, ((int) (this.mCurAlphas[Math.min(i, this.mCurAlphas.length - 1)] * 255.0f)) << 24);
            }
        }
    }

    public int getCrtRenderTypeLayerColorArgb(int layerIndex) {
        return getCrtRenderTypeLayerColorArgb(layerIndex, sIsDark);
    }

    public static void updateCurDarkStatus(boolean isDark) {
        sIsDark = isDark;
    }

    public void updateGlyphPath() throws Throwable {
        if (!this.isFontSizeChange && !this.isWghtChange) {
            return;
        }
        this.isFontSizeChange = false;
        this.isWghtChange = false;
        this.mGlyphPath.reset();
        float[] symbolSize = FontSymbolTextPaintUtils.getTextPath(this.mUnicode, this.mWghtValue, this.mFontSize, this.mGlyphPath);
        this.mSymbolWidth = symbolSize[0];
        this.mSymbolHeight = symbolSize[1];
        nSetGlyphPath(this.mNativePtr, this.mGlyphPath.mNativePath);
        int layerCount = nGetLayerCount(this.mNativePtr);
        if (this.mLayerPaths == null || this.mLayerPaths.length != layerCount) {
            this.mLayerPaths = new Path[layerCount];
        }
        for (int i = 0; i < layerCount; i++) {
            if (this.mLayerPaths[i] == null) {
                this.mLayerPaths[i] = new Path();
            } else {
                this.mLayerPaths[i].reset();
            }
            nGetLayerPath(this.mNativePtr, i, this.mLayerPaths[i].mNativePath);
        }
    }

    private void updateGlyphLayerData() {
        int layerCount = nGetLayerCount(this.mNativePtr);
        this.mAnimationGroupCount = nGetGroupCount(this.mNativePtr);
        this.mLayerData = new LayerData[layerCount];
        for (int i = 0; i < layerCount; i++) {
            LayerData ld = new LayerData();
            this.mLayerData[i] = ld;
            ld.groupId = nGetLayerGroupId(this.mNativePtr, i);
            ld.monoRenderType = nGetLayerMonoModeColor(this.mNativePtr, i);
            ld.paletteRenderType = nGetLayerPaletteModeColor(this.mNativePtr, i);
            ld.multiColorRenderType = nGetLayerMultiModeType(this.mNativePtr, i);
            ld.multiColorRenderColorId = nGetLayerMultiModeColorId(this.mNativePtr, i);
            ld.multiColorRenderColorARGB = nGetLayerMultiModeColorARGB(this.mNativePtr, i);
            int flags = nGetLayerFlags(this.mNativePtr, i);
            boolean z = false;
            ld.isClearLatestContent = (flags & 1) == 1;
            ld.isActivateVarColorAnimation = (flags & 2) == 2;
            if ((flags & 4) == 4) {
                z = true;
            }
            ld.isAlwaysPulse = z;
            ld.componentType = nGetLayerComponentType(this.mNativePtr, i);
        }
    }
}
