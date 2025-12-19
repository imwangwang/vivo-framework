package com.vivo.common.widget;

import android.content.ComponentName;
import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.database.ContentObserver;
import android.graphics.Camera;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.FtBuild;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.os.SystemProperties;
import android.os.Vibrator;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.DecelerateInterpolator;
import android.widget.SeekBar;
import com.vivo.common.utils.FontUtils;
import com.vivo.common.utils.VLog;
import com.vivo.internal.R;
import com.vivo.services.cipher.utils.SecurityKeyException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import vivo.util.ScrollerProxy;
import vivo.util.VivoUtils;

/* loaded from: classes.dex */
public class ScrollNumberPicker extends View implements Runnable {
    public static final int ALIGN_CENTER = 0;
    public static final int ALIGN_CENTER_ABS = 3;
    public static final int ALIGN_LEFT = 1;
    public static final int ALIGN_RIGHT = 2;
    private static boolean DEBUG = SystemProperties.getBoolean("scroll.number.picker", false);
    private static final String HAN_YI_Hei_TTF = "system/fonts/HYLiLiangHeiJ.ttf";
    private static final String HAN_YI_TTF = "system/fonts/vivoSansSCVF.ttf";
    private static boolean LOG_DEBUG = false;
    public static final int SCROLL_STATE_DRAGGING = 1;
    public static final int SCROLL_STATE_IDLE = 0;
    public static final int SCROLL_STATE_SCROLLING = 2;
    private static final int SNAP_SCROLL_DURATION = 200;
    private static final String TAG;
    private static final int VIBRATE_MSG = 0;
    private static boolean isDebug;
    private static boolean isDebugCurved;
    private static boolean isDebugTextChanged;
    private static final boolean isSupportAmplitudeMotor;
    private static ConcurrentHashMap<String, Typeface> mTypefaces;
    private int OneNumberWidth;
    private int boundaryIndex;
    private int checkStep;
    private int curtainCenterOffSize;
    private float curtainCenterRate;
    private int curtainOffSize;
    private float curtainRate;
    private boolean hapticEnabled;
    private boolean hasAtmospheric;
    private boolean hasCurtain;
    private boolean hasIndicator;
    private boolean hasSameWidth;
    private int initialIndex;
    private boolean isChangeTextSize;
    private boolean isClick;
    private boolean isCurved;
    private boolean isCyclic;
    private boolean isFling;
    private boolean isForceFinishScroll;
    private boolean isNumFlag;
    private boolean isSilent;
    private boolean isStepScroll;
    private boolean isTalkBackEnabled;
    private Camera mCamera;
    private Context mContext;
    private int mCurrentItemPosition;
    private Locale mCurrentLocale;
    private int mCurtainColor;
    private List<String> mData;
    private float mDensity;
    private int mDownPointX;
    private int mDownPointY;
    private int mDrawnCenterX;
    private int mDrawnCenterY;
    private int mDrawnItemCount;
    private int mHalfDrawnItemCount;
    private int mHalfItemHeight;
    private int mHalfWheelHeight;
    private final Handler mHandler;
    private ContentObserver mHapticObserver;
    private int mIndicatorColor;
    private int mIndicatorSize;
    private int mItemAlign;
    private int mItemHeight;
    private int mItemSpace;
    private int mItemTextColor;
    private int mItemTextSize;
    private int mItemTextSizeMin;
    private int mItemTextWeight;
    private int mLastPointY;
    private int mLastPosition;
    private OnChangedListener mListener;
    private Object mLock;
    private Matrix mMatrixDepth;
    private Matrix mMatrixRotate;
    private int mMaxFlingY;
    private String mMaxWidthText;
    private int mMaximumVelocity;
    private int mMinFlingY;
    private int mMinimumVelocity;
    private OnIndexBoundaryListener mOnIndexBoundaryListener;
    private OnItemSelectedListener mOnItemSelectedListener;
    private OnWheelChangeListener mOnWheelChangeListener;
    private Paint mPaint;
    private Rect mRectCurrentItem;
    private Rect mRectDrawn;
    private Rect mRectIndicatorFoot;
    private Rect mRectIndicatorHead;
    private boolean mScrollCallBack;
    private int mScrollOffsetY;
    private final ScrollerProxy mScroller;
    private int mSelectedItemPosition;
    private int mSelectedItemTextColor;
    private ContentObserver mSilentObserver;
    private SoundPool mSoundPool;
    private List<String> mStorageNumberList;
    private final int mTargetOffsetDistance;
    private int mTargetPosition;
    private int mTextMaxHeight;
    private int mTextMaxWidth;
    private int mTextMaxWidthPosition;
    private int mTimeInterval;
    private int mTouchSlop;
    private VelocityTracker mTracker;
    private Paint mUnitPaint;
    private String mUnitText;
    private int mUnitTextColor;
    private int mUnitTextGap;
    private int mUnitTextSize;
    private int mUnitTextWidth;
    private boolean mUseReboundScroller;
    private HandlerThread mVibrateThread;
    private Vibrator mVibrator;
    private int mVisibleItemCount;
    private int mWheelCenterX;
    private int mWheelCenterY;
    private boolean needDrawUnitText;
    private String slideDecData;
    private String slideIncData;
    private boolean slideIncrement;
    private int streamId;
    private int stringTextGap;
    private int stringTextSize;
    private String tempCallbackData;
    private int tempTextMaxWidth;
    private float textSizeScaling;
    private String vibrateData;
    private Handler vibrateHandler;
    private Method vibrateMethod;
    private int vibrateNum;
    private long vibratorStartTime;
    private int voiceId;

    @Deprecated
    public interface OnChangedListener {
        void onChanged(String str, String str2);
    }

    public interface OnIndexBoundaryListener {
        void onIndexBoundary(boolean z);
    }

    public interface OnItemSelectedListener {
        void onItemSelected(ScrollNumberPicker scrollNumberPicker, Object obj, int i);
    }

    public interface OnScrollListener {
        public static final int SCROLL_STATE_FLING = 2;
        public static final int SCROLL_STATE_IDLE = 0;
        public static final int SCROLL_STATE_TOUCH_ON_SCROLL = 3;
        public static final int SCROLL_STATE_TOUCH_SCROLL = 1;

        void onScrollStateChange(ScrollNumberPicker scrollNumberPicker, int i);
    }

    public interface OnWheelChangeListener {
        void onWheelScrollStateChanged(int i);

        void onWheelScrolled(int i);

        void onWheelSelected(int i);
    }

    static {
        LOG_DEBUG = DEBUG ? SystemProperties.getBoolean("debug.scroll.number.picker", false) : false;
        isDebug = DEBUG ? SystemProperties.getBoolean("debug.scroll.number.picker.draw", false) : false;
        isDebugCurved = DEBUG ? SystemProperties.getBoolean("debug.scroll.number.curved", true) : false;
        isDebugTextChanged = DEBUG ? SystemProperties.getBoolean("debug.scroll.number.textchanged", false) : false;
        TAG = ScrollNumberPicker.class.getSimpleName();
        isSupportAmplitudeMotor = SystemProperties.getInt("persist.vivo.support.lra", 0) == 1;
        mTypefaces = new ConcurrentHashMap<>();
    }

    public ScrollNumberPicker(Context context) {
        this(context, null);
    }

    public ScrollNumberPicker(Context context, AttributeSet attrs) {
        this(context, attrs, 50397332);
    }

    public ScrollNumberPicker(Context context, AttributeSet attrs, int defAttr) {
        boolean z;
        boolean z2;
        super(context, attrs);
        this.hapticEnabled = false;
        this.isSilent = false;
        this.vibrateData = "";
        this.mHandler = new Handler();
        this.mTargetOffsetDistance = 7;
        this.mTimeInterval = 16;
        this.mUseReboundScroller = false;
        this.isTalkBackEnabled = false;
        this.mMinimumVelocity = SecurityKeyException.SK_ERROR_CRYPTO_HEADER;
        this.mMaximumVelocity = 6500;
        this.mTouchSlop = 1;
        this.vibrateNum = 0;
        this.isFling = false;
        this.mStorageNumberList = new ArrayList();
        this.mUnitText = "";
        this.boundaryIndex = 0;
        this.tempCallbackData = "";
        this.needDrawUnitText = false;
        this.textSizeScaling = 0.65f;
        this.streamId = 0;
        this.vibratorStartTime = 0L;
        this.mLock = new Object();
        this.mScrollCallBack = false;
        this.mSilentObserver = new ContentObserver(new Handler()) { // from class: com.vivo.common.widget.ScrollNumberPicker.2
            @Override // android.database.ContentObserver
            public void onChange(boolean selfChange) {
                ScrollNumberPicker.this.isSilent = Settings.Global.getInt(ScrollNumberPicker.this.mContext.getContentResolver(), "mode_ringer", 0) != 2;
            }
        };
        this.mHapticObserver = new ContentObserver(new Handler()) { // from class: com.vivo.common.widget.ScrollNumberPicker.3
            @Override // android.database.ContentObserver
            public void onChange(boolean selfChange) {
                ScrollNumberPicker.this.hapticEnabled = Settings.System.getInt(ScrollNumberPicker.this.mContext.getContentResolver(), "haptic_feedback_enabled", 1) != 0;
            }
        };
        this.tempTextMaxWidth = 0;
        this.curtainCenterRate = 0.1f;
        this.curtainRate = 0.4f;
        this.initialIndex = 0;
        this.mItemTextWeight = 70;
        this.mContext = context;
        this.mDensity = context.getResources().getDisplayMetrics().density;
        if (this.mSoundPool == null) {
            AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(5).build();
            this.mSoundPool = new SoundPool.Builder().setMaxStreams(10).setAudioAttributes(audioAttributes).build();
        }
        this.voiceId = this.mSoundPool.load("/system/media/audio/ui/scroll.ogg", 1);
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.ScrollNumberPicker, defAttr, 0);
        a.getResourceId(17, 0);
        this.mData = Arrays.asList(getResources().getStringArray(50724866));
        this.mItemTextSize = a.getDimensionPixelSize(37, 36);
        this.mItemTextSizeMin = (int) (this.mItemTextSize * this.textSizeScaling);
        this.mVisibleItemCount = a.getInt(36, 5);
        this.mSelectedItemPosition = a.getInt(30, 0);
        this.hasSameWidth = a.getBoolean(29, false);
        this.mTextMaxWidthPosition = a.getInt(28, -1);
        this.mMaxWidthText = a.getString(27);
        this.mSelectedItemTextColor = a.getColor(31, -16776961);
        this.mItemTextColor = a.getColor(24, -7829368);
        this.mUnitTextColor = a.getColor(33, -12226561);
        this.mUnitTextSize = a.getDimensionPixelSize(35, 42);
        this.mItemSpace = a.getDimensionPixelSize(22, getResources().getDimensionPixelSize(51118405));
        this.mItemSpace = a.getDimensionPixelSize(22, getResources().getDimensionPixelSize(51118405));
        this.isCyclic = a.getBoolean(16, true);
        this.hasIndicator = a.getBoolean(18, false);
        this.mIndicatorColor = a.getColor(19, -1166541);
        this.mIndicatorSize = a.getDimensionPixelSize(20, getResources().getDimensionPixelSize(51118404));
        this.hasCurtain = a.getBoolean(13, false);
        this.mCurtainColor = a.getColor(14, -1996488705);
        this.hasAtmospheric = a.getBoolean(12, false);
        this.isCurved = a.getBoolean(15, true);
        this.isChangeTextSize = a.getBoolean(32, false);
        this.mItemAlign = a.getInt(21, 0);
        this.mUnitTextGap = a.getDimensionPixelSize(34, getResources().getDimensionPixelSize(51118412));
        this.stringTextGap = a.getDimensionPixelSize(26, getResources().getDimensionPixelSize(51118408));
        this.stringTextSize = a.getDimensionPixelSize(23, 18);
        a.recycle();
        updateVisibleItemCount();
        this.mPaint = new Paint(69);
        this.mPaint.setTextSize(this.mItemTextSize);
        this.mUnitPaint = new Paint(69);
        this.mUnitPaint.setColor(this.mUnitTextColor);
        this.mUnitPaint.setTextSize(this.mUnitTextSize);
        Typeface typeface = FontUtils.getHanYiTypeface(70, 0, true, true);
        this.mPaint.setTypeface(typeface);
        this.mUnitPaint.setTypeface(typeface);
        updateItemTextAlign();
        computeTextSize();
        if (DEBUG) {
            this.isCurved = isDebugCurved;
            this.isChangeTextSize = isDebugTextChanged;
        }
        this.isTalkBackEnabled = readAccessibilityServicesStatus();
        this.mUseReboundScroller = !this.isTalkBackEnabled;
        if (this.mUseReboundScroller) {
            this.mScroller = new ScrollerProxy(2, context);
        } else {
            this.mScroller = new ScrollerProxy(1, context, new DecelerateInterpolator(3.0f));
        }
        ViewConfiguration conf = ViewConfiguration.get(context);
        this.mTouchSlop = conf.getScaledTouchSlop();
        this.mRectDrawn = new Rect();
        this.mRectIndicatorHead = new Rect();
        this.mRectIndicatorFoot = new Rect();
        this.mRectCurrentItem = new Rect();
        this.mCamera = new Camera();
        this.mMatrixRotate = new Matrix();
        this.mMatrixDepth = new Matrix();
        this.mLastPosition = getCurrentItemPosition();
        this.mVibrator = (Vibrator) context.getSystemService("vibrator");
        if (Settings.System.getInt(this.mContext.getContentResolver(), "haptic_feedback_enabled", 1) == 0) {
            z = false;
        } else {
            z = true;
        }
        this.hapticEnabled = z;
        context.getContentResolver().registerContentObserver(Settings.System.getUriFor("haptic_feedback_enabled"), false, this.mHapticObserver);
        if (Settings.Global.getInt(this.mContext.getContentResolver(), "mode_ringer", 0) == 2) {
            z2 = false;
        } else {
            z2 = true;
        }
        this.isSilent = z2;
        context.getContentResolver().registerContentObserver(Settings.Global.getUriFor("mode_ringer"), false, this.mSilentObserver);
        updateBoundaryData();
        setFocusable(true);
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        initVibrateHandler();
    }

    private void releaseVibrateHandler() {
        if (this.mVibrateThread != null) {
            this.mVibrateThread.quit();
            this.mVibrateThread = null;
        }
        if (this.vibrateHandler != null) {
            this.vibrateHandler.removeCallbacksAndMessages(null);
            this.vibrateHandler = null;
        }
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (this.mHapticObserver != null) {
            this.mContext.getContentResolver().unregisterContentObserver(this.mHapticObserver);
        }
        if (this.mSilentObserver != null) {
            this.mContext.getContentResolver().unregisterContentObserver(this.mSilentObserver);
        }
        releaseVibrateHandler();
        synchronized (this.mLock) {
            if (this.mSoundPool != null) {
                this.mSoundPool.stop(this.streamId);
                this.mSoundPool.release();
                this.mSoundPool = null;
            }
        }
    }

    private void initVibrateHandler() {
        if (this.mVibrateThread == null) {
            this.mVibrateThread = new HandlerThread("vibrate");
            this.mVibrateThread.start();
        }
        if (this.vibrateHandler == null) {
            this.vibrateHandler = new Handler(this.mVibrateThread.getLooper()) { // from class: com.vivo.common.widget.ScrollNumberPicker.1
                @Override // android.os.Handler
                public void handleMessage(Message msg) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
                    switch (msg.what) {
                        case 0:
                            ScrollNumberPicker.this.vibrateAndPlaySounds();
                            break;
                    }
                }
            };
        }
    }

    private void updateVisibleItemCount() {
        if (this.mVisibleItemCount < 2) {
            throw new ArithmeticException("Wheel's visible item count can not be less than 2!");
        }
        if (this.mVisibleItemCount % 2 == 0) {
            this.mVisibleItemCount++;
        }
        this.mDrawnItemCount = this.mVisibleItemCount + 2;
        this.mHalfDrawnItemCount = this.mDrawnItemCount / 2;
    }

    public void setUnitTextGap(int unitTextGap) {
        this.mUnitTextGap = unitTextGap;
        invalidate();
    }

    public int getUnitTextGap() {
        return this.mUnitTextGap;
    }

    public int getUnitTextSize() {
        return this.mUnitTextSize;
    }

    public void setUnitTextSize(int unitTextSize) {
        this.mUnitTextSize = unitTextSize;
        this.mUnitPaint.setTextSize(unitTextSize);
        invalidate();
    }

    public int getUnitTextColor() {
        return this.mUnitTextColor;
    }

    public void setUnitTextColor(int unitTextColor) {
        this.mUnitTextColor = unitTextColor;
        this.mUnitPaint.setColor(unitTextColor);
        invalidate();
    }

    public float getCurtainRate() {
        return this.curtainRate;
    }

    public void setCurtainRate(float curtainRate) {
        this.curtainRate = curtainRate;
    }

    public int getBoundaryIndex() {
        return this.boundaryIndex;
    }

    public void setBoundaryIndex(int index) {
        this.boundaryIndex = index;
        updateBoundaryData();
    }

    private void updateBoundaryData() {
        if (this.mData != null && this.boundaryIndex >= 0 && this.boundaryIndex < this.mData.size()) {
            this.slideIncData = this.mData.get(this.boundaryIndex);
            this.slideDecData = this.mData.get((this.boundaryIndex + (-1) >= 0 ? this.boundaryIndex : this.mData.size()) - 1);
        }
    }

    private void computeTextSize() {
        this.mTextMaxHeight = 0;
        this.mTextMaxWidth = 0;
        if (this.hasSameWidth) {
            this.mTextMaxWidth = (int) this.mPaint.measureText(String.valueOf(this.mData.get(0)));
        } else if (isPosInRang(this.mTextMaxWidthPosition)) {
            this.mTextMaxWidth = (int) this.mPaint.measureText(String.valueOf(this.mData.get(this.mTextMaxWidthPosition)));
        } else if (!TextUtils.isEmpty(this.mMaxWidthText)) {
            this.mTextMaxWidth = (int) this.mPaint.measureText(this.mMaxWidthText);
        } else {
            for (Object obj : this.mData) {
                String text = String.valueOf(obj);
                int width = (int) this.mPaint.measureText(text);
                this.mTextMaxWidth = Math.max(this.mTextMaxWidth, width);
            }
            this.tempTextMaxWidth = this.mTextMaxWidth;
            log(this + "   tempTextMaxWidth:" + this.tempTextMaxWidth);
        }
        this.OneNumberWidth = (int) this.mPaint.measureText(String.valueOf(0));
        float temp = this.OneNumberWidth * 4;
        this.curtainOffSize = (int) (this.curtainRate * temp);
        this.curtainCenterOffSize = (int) (this.curtainCenterRate * temp);
        this.mUnitTextWidth = (int) this.mUnitPaint.measureText(this.mUnitText);
        this.mTextMaxWidth = Math.max(this.mTextMaxWidth, this.OneNumberWidth * 2) + (this.mUnitTextGap * 2) + this.mUnitTextWidth;
        Paint.FontMetrics metrics = this.mPaint.getFontMetrics();
        this.mTextMaxHeight = (int) (metrics.bottom - metrics.top);
    }

    private void updateItemTextAlign() {
        switch (this.mItemAlign) {
            case 0:
                this.mPaint.setTextAlign(Paint.Align.RIGHT);
                break;
            case 1:
                this.mPaint.setTextAlign(Paint.Align.RIGHT);
                break;
            case 2:
                this.mPaint.setTextAlign(Paint.Align.RIGHT);
                break;
            default:
                this.mPaint.setTextAlign(Paint.Align.CENTER);
                break;
        }
    }

    @Override // android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int modeWidth = View.MeasureSpec.getMode(widthMeasureSpec);
        int modeHeight = View.MeasureSpec.getMode(heightMeasureSpec);
        int sizeWidth = View.MeasureSpec.getSize(widthMeasureSpec);
        int sizeHeight = View.MeasureSpec.getSize(heightMeasureSpec);
        int resultWidth = this.mTextMaxWidth;
        int resultHeight = (this.mTextMaxHeight * this.mVisibleItemCount) + (this.mItemSpace * (this.mVisibleItemCount - 1));
        if (this.isCurved) {
            resultHeight = (int) (resultHeight / 1.3f);
        }
        if (isDebug) {
            log("Wheel's content size is (" + resultWidth + ":" + resultHeight + ")");
        }
        int resultWidth2 = resultWidth + getPaddingLeft() + getPaddingRight();
        int resultHeight2 = resultHeight + getPaddingTop() + getPaddingBottom();
        if (isDebug) {
            log("Wheel's size is (" + resultWidth2 + ":" + resultHeight2 + ")");
        }
        setMeasuredDimension(measureSize(modeWidth, sizeWidth, resultWidth2), measureSize(modeHeight, sizeHeight, resultHeight2));
    }

    private int measureSize(int mode, int sizeExpect, int sizeActual) {
        if (mode == 1073741824) {
            return sizeExpect;
        }
        if (mode != Integer.MIN_VALUE) {
            return sizeActual;
        }
        int realSize = Math.min(sizeActual, sizeExpect);
        return realSize;
    }

    @Override // android.view.View
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        this.mRectDrawn.set(getPaddingLeft(), getPaddingTop(), getWidth() - getPaddingRight(), getHeight() - getPaddingBottom());
        if (isDebug) {
            log("Wheel's drawn rect size is (" + this.mRectDrawn.width() + ":" + this.mRectDrawn.height() + ") and location is (" + this.mRectDrawn.left + ":" + this.mRectDrawn.top + ")");
        }
        this.mWheelCenterX = this.mRectDrawn.centerX();
        this.mWheelCenterY = this.mRectDrawn.centerY();
        computeDrawnCenter();
        this.mHalfWheelHeight = this.mRectDrawn.height() / 2;
        this.mItemHeight = this.mRectDrawn.height() / this.mVisibleItemCount;
        this.mHalfItemHeight = this.mItemHeight / 2;
        computeFlingLimitY();
        computeIndicatorRect();
        computeCurrentItemRect();
    }

    private void computeDrawnCenter() {
        switch (this.mItemAlign) {
            case 0:
                this.mDrawnCenterX = this.mWheelCenterX + (this.tempTextMaxWidth / 2);
                break;
            case 1:
                this.mDrawnCenterX = this.mWheelCenterX + (this.tempTextMaxWidth / 2);
                break;
            case 2:
                this.mDrawnCenterX = this.mWheelCenterX + (this.tempTextMaxWidth / 2);
                break;
            case 3:
                this.mDrawnCenterX = this.mWheelCenterX;
                break;
        }
        this.mDrawnCenterY = (int) (this.mWheelCenterY - ((this.mPaint.ascent() + this.mPaint.descent()) / 2.0f));
    }

    private void computeFlingLimitY() {
        int currentItemOffset = this.mSelectedItemPosition * this.mItemHeight;
        this.mMinFlingY = this.isCyclic ? Integer.MIN_VALUE : ((-this.mItemHeight) * (this.mData.size() - 1)) + currentItemOffset;
        this.mMaxFlingY = this.isCyclic ? Integer.MAX_VALUE : currentItemOffset;
    }

    private void computeIndicatorRect() {
        if (this.hasIndicator) {
            int halfIndicatorSize = this.mIndicatorSize / 2;
            int indicatorHeadCenterY = this.mWheelCenterY + this.mHalfItemHeight;
            int indicatorFootCenterY = this.mWheelCenterY - this.mHalfItemHeight;
            this.mRectIndicatorHead.set(this.mRectDrawn.left, indicatorHeadCenterY - halfIndicatorSize, this.mRectDrawn.right, indicatorHeadCenterY + halfIndicatorSize);
            this.mRectIndicatorFoot.set(this.mRectDrawn.left, indicatorFootCenterY - halfIndicatorSize, this.mRectDrawn.right, indicatorFootCenterY + halfIndicatorSize);
        }
    }

    private void computeCurrentItemRect() {
        if (this.hasCurtain || this.mSelectedItemTextColor != -1) {
            this.mRectCurrentItem.set(this.mRectDrawn.left, this.mWheelCenterY - this.mHalfItemHeight, this.mRectDrawn.right, this.mWheelCenterY + this.mHalfItemHeight);
        }
    }

    /* JADX WARN: Incorrect condition in loop: B:11:0x0030 */
    @Override // android.view.View
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    protected void onDraw(android.graphics.Canvas r21) {
        /*
            Method dump skipped, instructions count: 1380
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.common.widget.ScrollNumberPicker.onDraw(android.graphics.Canvas):void");
    }

    private boolean isPosInRang(int position) {
        return position >= 0 && position < this.mData.size();
    }

    private float computeSpace(float degree) {
        return (float) (Math.sin(Math.toRadians(degree)) * this.mHalfWheelHeight);
    }

    private float computeDepth(float degree) {
        return (float) (this.mHalfWheelHeight - (Math.cos(Math.toRadians(degree)) * this.mHalfWheelHeight));
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case 0:
                this.isFling = false;
                this.slideIncrement = false;
                this.mLastPosition = this.mCurrentItemPosition;
                this.vibrateData = this.mData.get(this.mCurrentItemPosition);
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                if (this.mTracker == null) {
                    this.mTracker = VelocityTracker.obtain();
                } else {
                    this.mTracker.clear();
                }
                this.mTracker.addMovement(event);
                if (!this.mScroller.isFinished() && !this.isStepScroll) {
                    this.mScroller.abortAnimation();
                    this.isForceFinishScroll = true;
                }
                int y = (int) event.getY();
                this.mLastPointY = y;
                this.mDownPointY = y;
                this.mDownPointX = (int) event.getX();
                return true;
            case 1:
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                this.isStepScroll = false;
                this.slideIncrement = event.getY() <= ((float) this.mDownPointY);
                this.mTracker.addMovement(event);
                this.mTracker.computeCurrentVelocity(1000, this.mMaximumVelocity);
                this.isForceFinishScroll = false;
                int velocity = (int) this.mTracker.getYVelocity();
                this.mTimeInterval = 1000 / VivoUtils.getRefreshRate(this.mContext);
                if (Math.abs(velocity) > this.mMinimumVelocity) {
                    this.isFling = true;
                    if (this.mUseReboundScroller) {
                        int splineFlingDistance = this.mScrollOffsetY + this.mScroller.getSplineFlingDistanceY(velocity);
                        int distance = computeDistanceToEndPoint(splineFlingDistance % this.mItemHeight, splineFlingDistance / this.mItemHeight, velocity);
                        int finalPosition = splineFlingDistance + distance;
                        this.mTargetPosition = finalPosition;
                        if (this.slideIncrement) {
                            this.mScroller.scrollingPositioningY(this.mScrollOffsetY, finalPosition - 7, velocity, this.mMinFlingY, this.mMaxFlingY, this.mItemHeight);
                        } else {
                            this.mScroller.scrollingPositioningY(this.mScrollOffsetY, finalPosition + 7, velocity, this.mMinFlingY, this.mMaxFlingY, this.mItemHeight);
                        }
                    } else {
                        this.mScroller.fling(0, this.mScrollOffsetY, 0, velocity, 0, 0, this.mMinFlingY, this.mMaxFlingY);
                        this.mScroller.setFinalY(this.mScroller.getFinalY() + computeDistanceToEndPoint(this.mScroller.getFinalY() % this.mItemHeight, this.mScroller.getFinalY() / this.mItemHeight, velocity));
                    }
                } else if (this.mUseReboundScroller) {
                    if (!this.mScroller.isOverScrolled()) {
                        this.mScroller.startScroll(0, this.mScrollOffsetY, 0, computeDistanceToEndPoint(this.mScrollOffsetY % this.mItemHeight, 0, 0));
                    }
                    if (!this.isCyclic && (this.mScrollOffsetY > this.mMaxFlingY || this.mScrollOffsetY < this.mMinFlingY)) {
                        this.mScroller.springBackY(this.mScrollOffsetY, this.mMinFlingY, this.mMaxFlingY);
                    }
                } else {
                    this.mScroller.startScroll(0, this.mScrollOffsetY, 0, computeDistanceToEndPoint(this.mScrollOffsetY % this.mItemHeight, 0, 0));
                }
                if (!this.mUseReboundScroller && !this.isCyclic) {
                    if (this.mScroller.getFinalY() > this.mMaxFlingY) {
                        this.mScroller.setFinalY(this.mMaxFlingY);
                    } else if (this.mScroller.getFinalY() < this.mMinFlingY) {
                        this.mScroller.setFinalY(this.mMinFlingY);
                    }
                }
                this.mHandler.post(this);
                if (this.mTracker != null) {
                    this.mTracker.recycle();
                    this.mTracker = null;
                }
                return true;
            case 2:
                this.mTracker.addMovement(event);
                if (this.mOnWheelChangeListener != null) {
                    this.mOnWheelChangeListener.onWheelScrollStateChanged(1);
                }
                float move = event.getY() - this.mLastPointY;
                this.slideIncrement = event.getY() <= ((float) this.mLastPointY);
                if (Math.abs(move) >= 1.0f) {
                    this.mScrollOffsetY = (int) (this.mScrollOffsetY + move);
                    this.mLastPointY = (int) event.getY();
                    invalidate();
                }
                return true;
            case 3:
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                if (this.mTracker != null) {
                    this.mTracker.recycle();
                    this.mTracker = null;
                }
                return true;
            default:
                return true;
        }
    }

    public void stepScroll() {
        boolean increment;
        if (this.mData.size() == 2) {
            if (this.mCurrentItemPosition == 0) {
                increment = true;
            } else {
                increment = false;
            }
            stepScroll(increment, 1);
        }
    }

    public void stepScroll(boolean increment, int steps) {
        int maxallowStep;
        int dataSize = this.mData.size();
        if (dataSize <= this.mVisibleItemCount) {
            if (this.mCurrentItemPosition == 0 && !increment) {
                return;
            }
            if (this.mCurrentItemPosition == this.mData.size() - 1 && increment) {
                return;
            }
            if (increment) {
                maxallowStep = (dataSize - 1) - this.mCurrentItemPosition;
            } else {
                maxallowStep = this.mCurrentItemPosition;
            }
            steps = Math.min(steps, Math.max(maxallowStep, 0));
            int i = this.mCurrentItemPosition;
            this.mCurrentItemPosition = increment ? i + steps : i - steps;
        }
        if (steps <= 0) {
            return;
        }
        int i2 = this.mItemHeight;
        if (increment) {
            i2 = -i2;
        }
        int diffSteps = i2 * steps;
        if (this.mUseReboundScroller) {
            this.mScroller.startScroll(0, this.mScrollOffsetY, 0, diffSteps, 200);
            this.mScroller.setFinalY(this.mScrollOffsetY + diffSteps);
            if (this.mScrollOffsetY > this.mMaxFlingY || this.mScrollOffsetY < this.mMinFlingY) {
                this.mScroller.springBackY(this.mScrollOffsetY, this.mMinFlingY, this.mMaxFlingY);
            }
        } else {
            this.mScroller.startScroll(0, this.mScrollOffsetY, 0, diffSteps, 200);
            this.mScroller.setFinalY(this.mScrollOffsetY + diffSteps);
        }
        this.mHandler.post(this);
    }

    public void stepScrollByIndex(int targetIndex) {
        int stepNumber;
        int stepNumber2;
        if (targetIndex < 0 || targetIndex >= this.mData.size() || this.mItemHeight == 0) {
            return;
        }
        int currentIndex = (((-this.mScrollOffsetY) / this.mItemHeight) + this.mSelectedItemPosition) % this.mData.size();
        int currentIndex2 = currentIndex < 0 ? this.mData.size() + currentIndex : currentIndex;
        if (this.isCyclic) {
            if (currentIndex2 > targetIndex) {
                if (currentIndex2 - targetIndex > this.mData.size() - (currentIndex2 - targetIndex)) {
                    stepNumber = this.mData.size() - (currentIndex2 - targetIndex);
                    stepNumber2 = 1;
                } else {
                    stepNumber = currentIndex2 - targetIndex;
                    stepNumber2 = 0;
                }
            } else {
                int stepNumber3 = targetIndex - currentIndex2;
                if (stepNumber3 > this.mData.size() - (targetIndex - currentIndex2)) {
                    stepNumber = this.mData.size() - (targetIndex - currentIndex2);
                    stepNumber2 = 0;
                } else {
                    stepNumber = targetIndex - currentIndex2;
                    stepNumber2 = 1;
                }
            }
        } else if (currentIndex2 > targetIndex) {
            stepNumber = currentIndex2 - targetIndex;
            stepNumber2 = 0;
        } else {
            stepNumber = targetIndex - currentIndex2;
            stepNumber2 = 1;
        }
        int i = this.mItemHeight;
        if (stepNumber2 != 0) {
            i = -i;
        }
        int offset = i * stepNumber;
        this.mScroller.fling(0, this.mScrollOffsetY, 0, Math.min(this.mMaximumVelocity, Math.abs(this.mMinimumVelocity * stepNumber)), 0, 0, this.mMinFlingY, this.mMaxFlingY);
        this.mScroller.setFinalY(((this.mScrollOffsetY / this.mItemHeight) * this.mItemHeight) + offset);
        this.mHandler.post(this);
    }

    private int computeOffsetStep(int flingStep, int num) {
        this.checkStep = Math.abs((((flingStep + num) % 10) - (this.initialIndex + 10)) % 10);
        if (this.checkStep >= 8 || this.checkStep <= 2) {
            if (this.checkStep >= 8) {
                int offsetStep = this.checkStep - 10;
                return offsetStep;
            }
            int offsetStep2 = this.checkStep;
            return offsetStep2;
        }
        if (this.checkStep < 3 || this.checkStep > 7) {
            return 0;
        }
        int offsetStep3 = this.checkStep - 5;
        return offsetStep3;
    }

    private int computeDistanceToEndPoint(int remainder, int flingStep, int velocity) {
        if (Math.abs(remainder) > this.mHalfItemHeight) {
            if (this.mScrollOffsetY < 0) {
                if (this.mData.size() == 60 && this.isFling && Math.abs(velocity) > 2000) {
                    int steps = computeOffsetStep(flingStep, -1);
                    log("@@@ flingStep:" + flingStep + "   checkStep:" + this.checkStep + "  offsetStep:" + steps);
                    return ((-this.mItemHeight) - remainder) + (this.mItemHeight * steps);
                }
                return (-this.mItemHeight) - remainder;
            }
            if (this.mData.size() == 60 && this.isFling && Math.abs(velocity) > 2000) {
                int steps2 = computeOffsetStep(flingStep, 1);
                log("*** flingStep:" + flingStep + "   checkStep:" + this.checkStep + "  offsetStep:" + steps2);
                return (this.mItemHeight - remainder) + (this.mItemHeight * steps2);
            }
            return this.mItemHeight - remainder;
        }
        if (this.mData.size() == 60 && this.isFling && Math.abs(velocity) > 2000) {
            int steps3 = computeOffsetStep(flingStep, 0);
            log("### flingStep:" + flingStep + "   checkStep:" + this.checkStep + "  offsetStep:" + steps3);
            return (-remainder) + (this.mItemHeight * steps3);
        }
        return -remainder;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (this.mData == null || this.mData.size() == 0) {
            return;
        }
        if (this.mScroller.isFinished() && !this.isForceFinishScroll) {
            if (this.mItemHeight == 0) {
                return;
            }
            int position = (((-this.mScrollOffsetY) / this.mItemHeight) + this.mSelectedItemPosition) % this.mData.size();
            int position2 = position < 0 ? this.mData.size() + position : position;
            if (isDebug) {
                log(position2 + " :" + this.mData.get(position2) + " : " + this.mScrollOffsetY);
            }
            this.mCurrentItemPosition = position2;
            if (this.mOnItemSelectedListener != null) {
                this.mOnItemSelectedListener.onItemSelected(this, this.mData.get(position2), position2);
            }
            if (this.mOnWheelChangeListener != null) {
                this.mOnWheelChangeListener.onWheelSelected(position2);
                this.mOnWheelChangeListener.onWheelScrollStateChanged(0);
            }
            if (this.mLastPosition >= this.mData.size()) {
                this.mLastPosition = this.mData.size() - 1;
            }
            onSelectChanged(position2, this.mData.get(position2), this.mData.get(this.mLastPosition));
            this.mLastPosition = position2;
        }
        if (this.mScroller.computeScrollOffset()) {
            if (this.mOnWheelChangeListener != null) {
                this.mOnWheelChangeListener.onWheelScrollStateChanged(2);
            }
            this.mScrollOffsetY = this.mScroller.getCurrY();
            if (this.mUseReboundScroller && this.mScrollOffsetY == this.mTargetPosition) {
                this.mScroller.abortAnimation();
            }
            if (this.mScrollCallBack) {
                if (this.mItemHeight == 0) {
                    return;
                }
                int position3 = (((-this.mScrollOffsetY) / this.mItemHeight) + this.mSelectedItemPosition) % this.mData.size();
                int position4 = position3 < 0 ? this.mData.size() + position3 : position3;
                if (isDebug) {
                    log(position4 + " :" + this.mData.get(position4) + " : " + this.mScrollOffsetY);
                }
                this.mCurrentItemPosition = position4;
                if (this.mLastPosition >= this.mData.size()) {
                    this.mLastPosition = this.mData.size() - 1;
                }
                onSelectChanged(position4, this.mData.get(position4), this.mData.get(this.mLastPosition));
                this.mLastPosition = position4;
            }
            postInvalidate();
            this.mHandler.postDelayed(this, this.mTimeInterval);
        }
    }

    protected void onSelectChanged(int desPos, String curStr, String selectItem) {
        if ((curStr == null || selectItem == null || !curStr.equals(selectItem)) && this.mListener != null) {
            try {
                if (this.isNumFlag && isLocalNumChanged()) {
                    Locale locale = Resources.getSystem().getConfiguration().locale;
                    this.mCurrentLocale = locale;
                    this.mCurrentLocale = locale;
                    int curIndex = this.mData.indexOf(curStr);
                    curStr = this.mStorageNumberList.get(curIndex);
                    int selIndex = this.mData.indexOf(selectItem);
                    selectItem = this.mStorageNumberList.get(selIndex);
                }
            } catch (Exception e) {
                if (curStr != null) {
                    log("onSelectChanged, curStr:" + curStr + " mStorageNumberListSize:" + this.mStorageNumberList.size() + " mSelectListSize:" + this.mData.size());
                }
            }
            if (curStr != null && selectItem != null) {
                log("onSelectChanged, isNumFlag:" + this.isNumFlag + " isLocalNumChanged:" + isLocalNumChanged() + " curStr:" + curStr + "  selectItem:" + selectItem + "   mItemTextSize:" + this.mItemTextSize + "  mItemSpace:" + this.mItemSpace + "  mItemHeight:" + this.mItemHeight + "  stringTextSize:" + this.stringTextSize + "  mItemTextSizeMin:" + this.mItemTextSizeMin + "  mTextMaxHeight:" + this.mTextMaxHeight + "  stringTextGap:" + this.stringTextGap);
                sendAccessibilityEvent(4);
                this.mListener.onChanged(selectItem, curStr);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void vibrateAndPlaySounds() throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        long timeTemp = System.currentTimeMillis() - this.vibratorStartTime;
        if (this.mVibrator == null) {
            this.mVibrator = (Vibrator) this.mContext.getSystemService("vibrator");
        }
        if (this.mVibrator != null && this.hapticEnabled && isSupportAmplitudeMotor) {
            try {
                if (this.vibrateMethod == null) {
                    Class clazz = this.mVibrator.getClass();
                    this.vibrateMethod = clazz.getDeclaredMethod("vibratorPro", Integer.TYPE, Long.TYPE, Integer.TYPE);
                }
                if (timeTemp < 60) {
                    this.vibrateMethod.invoke(this.mVibrator, 108, -1, -1);
                } else if (timeTemp < 100) {
                    this.vibrateMethod.invoke(this.mVibrator, 109, -1, -1);
                } else {
                    this.vibrateMethod.invoke(this.mVibrator, 110, -1, -1);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        if (this.isSilent) {
            return;
        }
        if (timeTemp < (this.isStepScroll ? 0 : 15)) {
            return;
        }
        synchronized (this.mLock) {
            if (this.mSoundPool != null) {
                if (timeTemp <= 60) {
                    this.streamId = this.mSoundPool.play(this.voiceId, 1.0f, 1.0f, 1, 0, 1.0f);
                } else {
                    this.streamId = this.mSoundPool.play(this.voiceId, 0.8f, 0.8f, 1, 0, 1.0f);
                }
            }
        }
        this.vibratorStartTime = System.currentTimeMillis();
    }

    private void log(String msg) {
        if (LOG_DEBUG) {
            VLog.d(TAG, msg);
        }
    }

    public void setDebug(boolean isDebug2) {
        isDebug = isDebug2;
    }

    public void setChangeTextSize(boolean isChangeSize) {
        this.isChangeTextSize = isChangeSize;
        invalidate();
    }

    public int getVisibleItemCount() {
        return this.mVisibleItemCount;
    }

    public void setVisibleItemCount(int count) {
        this.mVisibleItemCount = count;
        updateVisibleItemCount();
        requestLayout();
    }

    public boolean isCyclic() {
        return this.isCyclic;
    }

    public void setCyclic(boolean isCyclic) {
        this.isCyclic = isCyclic;
        computeFlingLimitY();
        invalidate();
    }

    public void setOnItemSelectedListener(OnItemSelectedListener listener) {
        this.mOnItemSelectedListener = listener;
    }

    public int getSelectedItemPosition() {
        return this.mSelectedItemPosition;
    }

    public void setSelectedItemPosition(int position) {
        int position2 = Math.max(Math.min(position, this.mData.size() - 1), 0);
        this.mSelectedItemPosition = position2;
        this.mCurrentItemPosition = position2;
        this.vibrateData = this.mData.get(this.mCurrentItemPosition);
        this.mScrollOffsetY = 0;
        computeFlingLimitY();
        requestLayout();
        invalidate();
    }

    public int getCurrentItemPosition() {
        return this.mCurrentItemPosition;
    }

    public List getData() {
        return this.mData;
    }

    public void setData(List data) {
        if (data == null) {
            throw new NullPointerException("ScrollNumberPicker's data can not be null!");
        }
        this.mData = data;
        if (this.mSelectedItemPosition > data.size() - 1 || this.mCurrentItemPosition > data.size() - 1) {
            int size = data.size() - 1;
            this.mCurrentItemPosition = size;
            this.mSelectedItemPosition = size;
        } else {
            this.mSelectedItemPosition = this.mCurrentItemPosition;
        }
        this.mScrollOffsetY = 0;
        computeTextSize();
        computeFlingLimitY();
        requestLayout();
        updateBoundaryData();
        invalidate();
    }

    public void setSameWidth(boolean hasSameWidth) {
        this.hasSameWidth = hasSameWidth;
        computeTextSize();
        requestLayout();
        invalidate();
    }

    public boolean hasSameWidth() {
        return this.hasSameWidth;
    }

    public void setOnWheelChangeListener(OnWheelChangeListener listener) {
        this.mOnWheelChangeListener = listener;
    }

    public String getMaximumWidthText() {
        return this.mMaxWidthText;
    }

    public void setMaximumWidthText(String text) {
        if (text == null) {
            throw new NullPointerException("Maximum width text can not be null!");
        }
        this.mMaxWidthText = text;
        computeTextSize();
        requestLayout();
        invalidate();
    }

    public int getMaximumWidthTextPosition() {
        return this.mTextMaxWidthPosition;
    }

    public void setMaximumWidthTextPosition(int position) {
        if (!isPosInRang(position)) {
            throw new ArrayIndexOutOfBoundsException("Maximum width text Position must in [0, " + this.mData.size() + "), but current is " + position);
        }
        this.mTextMaxWidthPosition = position;
        computeTextSize();
        requestLayout();
        invalidate();
    }

    public int getSelectedItemTextColor() {
        return this.mSelectedItemTextColor;
    }

    public void setSelectedItemTextColor(int color) {
        this.mSelectedItemTextColor = color;
        this.mUnitPaint.setColor(color);
        computeCurrentItemRect();
        invalidate();
    }

    public int getItemTextColor() {
        return this.mItemTextColor;
    }

    public void setItemTextColor(int color) {
        this.mItemTextColor = color;
        invalidate();
    }

    public int getItemTextSize() {
        return this.mItemTextSize;
    }

    public void setItemTextSize(int size) {
        this.mItemTextSize = size;
        this.mItemTextSizeMin = (int) (this.mItemTextSize * this.textSizeScaling);
        this.mPaint.setTextSize(this.mItemTextSize);
        computeTextSize();
        requestLayout();
        invalidate();
    }

    public int getItemSpace() {
        return this.mItemSpace;
    }

    public void setItemSpace(int space) {
        this.mItemSpace = space;
        requestLayout();
        invalidate();
    }

    public void setIndicator(boolean hasIndicator) {
        this.hasIndicator = hasIndicator;
        computeIndicatorRect();
        invalidate();
    }

    public boolean hasIndicator() {
        return this.hasIndicator;
    }

    public int getIndicatorSize() {
        return this.mIndicatorSize;
    }

    public void setIndicatorSize(int size) {
        this.mIndicatorSize = size;
        computeIndicatorRect();
        invalidate();
    }

    public int getIndicatorColor() {
        return this.mIndicatorColor;
    }

    public void setIndicatorColor(int color) {
        this.mIndicatorColor = color;
        invalidate();
    }

    public void setCurtain(boolean hasCurtain) {
        this.hasCurtain = hasCurtain;
        computeCurrentItemRect();
        invalidate();
    }

    public boolean hasCurtain() {
        return this.hasCurtain;
    }

    public int getCurtainColor() {
        return this.mCurtainColor;
    }

    public void setCurtainColor(int color) {
        this.mCurtainColor = color;
        invalidate();
    }

    public void setAtmospheric(boolean hasAtmospheric) {
        this.hasAtmospheric = hasAtmospheric;
        invalidate();
    }

    public boolean hasAtmospheric() {
        return this.hasAtmospheric;
    }

    public boolean isCurved() {
        return this.isCurved;
    }

    public void setCurved(boolean isCurved) {
        this.isCurved = isCurved;
        requestLayout();
        invalidate();
    }

    public int getItemAlign() {
        return this.mItemAlign;
    }

    public void setItemAlign(int align) {
        this.mItemAlign = align;
        updateItemTextAlign();
        computeDrawnCenter();
        invalidate();
    }

    public Typeface getTypeface() {
        if (this.mPaint != null) {
            return this.mPaint.getTypeface();
        }
        return null;
    }

    public void setTypeface(Typeface tf) {
        if (this.mPaint != null) {
            this.mPaint.setTypeface(tf);
            computeTextSize();
            requestLayout();
            invalidate();
        }
    }

    public void setPaintFontVariationSettings(String str) {
        if (this.mPaint != null) {
            this.mPaint.setFontVariationSettings(str);
            computeTextSize();
            requestLayout();
        }
    }

    public void setUnitPaintFontVariationSettings(String str) {
        if (this.mUnitPaint != null) {
            this.mUnitPaint.setFontVariationSettings(str);
            invalidate();
        }
    }

    public Paint getPaint() {
        return this.mPaint;
    }

    public Paint getUnitPaint() {
        return this.mUnitPaint;
    }

    public void setOnIndexBoundaryListener(OnIndexBoundaryListener boundaryListener) {
        this.mOnIndexBoundaryListener = boundaryListener;
        updateBoundaryData();
    }

    @Override // android.view.View
    public void computeScroll() {
    }

    @Deprecated
    public String getSelectItemText() {
        log("object:" + this + "   getSelectItemText:" + this.mData.get(getCurrentItemPosition()).toString());
        return this.mData.get(getCurrentItemPosition()).toString();
    }

    @Deprecated
    public int getSelectPosition() {
        log("object:" + this + "   getSelectPosition:" + getCurrentItemPosition());
        return getCurrentItemPosition();
    }

    @Deprecated
    public void setDisableRang(int start, int end) {
        log("object:" + this + "   setDisableRang  start" + start + "   end:" + end);
    }

    @Deprecated
    public void setInitialOffset(int initialOffset) {
        log("object:" + this + "   setInitialOffset:" + initialOffset);
    }

    @Deprecated
    public void setItemHeight(int itemHeight) {
        log("object:" + this + "   setItemHeight:" + itemHeight);
        this.mItemHeight = itemHeight;
        invalidate();
    }

    @Deprecated
    public void setItemWidth(int itemWidth) {
        this.mTextMaxWidth = itemWidth;
        invalidate();
    }

    @Deprecated
    public void setLeftPadding(int left) {
        log("object:" + this + "   setLeftPadding:" + left);
        setPadding(left, getPaddingTop(), getPaddingRight(), getPaddingBottom());
    }

    @Deprecated
    public void setListItemTextRightPadding(int padding) {
        log("object:" + this + "   setListItemTextRightPadding:" + padding);
    }

    @Deprecated
    public void setNumberText(String text) {
        log("object:" + this + "   setNumberText:" + text);
    }

    public void setOnSelectChangedListener(OnChangedListener listener) {
        this.mListener = listener;
    }

    public String getmUnitText() {
        return this.mUnitText;
    }

    public void setPickText(String text) {
        this.mUnitText = text;
        if (this.mUnitText != null && !this.mUnitText.equals("")) {
            this.needDrawUnitText = true;
        }
        invalidate();
    }

    @Deprecated
    public void setPickerTextColor(int pickerItemColor) {
        setSelectedItemTextColor(pickerItemColor);
        this.mUnitPaint.setColor(pickerItemColor);
        invalidate();
    }

    @Deprecated
    public void setPickerTextLeftPadding(int padding) {
        setItemSpace(padding);
    }

    @Deprecated
    public void setPickerTextSize(int pickerItemSize) {
        setItemTextSize(pickerItemSize);
        log("object:" + this + "   setPickerTextSize:" + pickerItemSize);
    }

    public void setRange(int start, int end, int maxLines) {
        int size = Math.abs(end - start) + 1;
        int step = start >= end ? -1 : 1;
        String[] list = new String[size];
        for (int i = 0; i < size; i++) {
            list[i] = String.valueOf((i * step) + start);
        }
        log("object:" + this + "   setRange  start:" + start + "   end:" + end + "   maxLines:" + maxLines);
        setRange(list, maxLines);
    }

    private boolean isNEXProduct() {
        return "PD1923".equals(FtBuild.getProductName()) || "PD1923F_EX".equals(FtBuild.getProductName()) || "PD1924".equals(FtBuild.getProductName()) || "PD1924F_EX".equals(FtBuild.getProductName());
    }

    public void setRange(String[] list, int maxLines) {
        if (list == null || list.length < 1) {
            return;
        }
        log("object:" + this + "   setRange  isNum:" + isNum(list[0]) + "  list0:" + list[0] + "   isLocalNumChanged()" + isLocalNumChanged() + "  Locale.getDefault().getLanguage():" + Locale.getDefault().getLanguage() + " listSize:" + list.length);
        if (isNum(list[0])) {
            this.mStorageNumberList.clear();
            for (String str : list) {
                this.mStorageNumberList.add(str);
            }
            this.isNumFlag = true;
            try {
                if (isLocalNumChanged()) {
                    this.mCurrentLocale = Resources.getSystem().getConfiguration().locale;
                    for (int i = 0; i < list.length; i++) {
                        list[i] = NumberFormat.getInstance(this.mCurrentLocale).format(Integer.parseInt(list[i]));
                    }
                }
            } catch (Exception e) {
                log("setRange: change language exception:" + e);
            }
        } else {
            setItemTextSize(this.stringTextSize);
            setItemSpace(this.stringTextGap);
        }
        if (list.length < maxLines) {
            setCyclic(false);
        }
        setData(Arrays.asList(list));
        setVisibleItemCount(maxLines);
    }

    @Deprecated
    public void setScrollItemBackground(int res) {
    }

    @Deprecated
    public void setScrollItemPositionByIndex(int index) {
        setSelectedItemPosition(index);
        this.mLastPosition = index;
        this.initialIndex = index;
        log("object:" + this + "   setScrollItemPositionByIndex:" + index);
    }

    private boolean isLocalNumChanged() {
        return "ar".equals(Locale.getDefault().getLanguage()) || "bn".equals(Locale.getDefault().getLanguage()) || "ne".equals(Locale.getDefault().getLanguage()) || "as".equals(Locale.getDefault().getLanguage()) || "mr".equals(Locale.getDefault().getLanguage());
    }

    private boolean isNum(String content) {
        if (content == null) {
            return false;
        }
        return content.matches("[0-9]+");
    }

    public void setScrollItemPositionByRange(int rangeNumber) {
        int i;
        log("object:" + this + "  setScrollItemPositionByRange:" + rangeNumber);
        if (!this.mScroller.isFinished()) {
            return;
        }
        boolean isARNum = false;
        this.mCurrentLocale = Resources.getSystem().getConfiguration().locale;
        String arRangerNumber = NumberFormat.getInstance(this.mCurrentLocale).format(rangeNumber);
        if (isLocalNumChanged()) {
            isARNum = true;
            if (!this.mData.contains(arRangerNumber)) {
                arRangerNumber = this.mData.get(this.mData.size() - 1);
            }
        }
        if (isARNum) {
            i = 0;
            while (i < this.mData.size() && !arRangerNumber.equals(this.mData.get(i))) {
                i++;
            }
        } else {
            i = 0;
            while (i < this.mData.size() && rangeNumber != Integer.valueOf(this.mData.get(i)).intValue()) {
                i++;
            }
        }
        setScrollItemPositionByIndex(i);
    }

    public void setScrollItemPositionByRange(String name) {
        if (!this.mScroller.isFinished()) {
            return;
        }
        int i = 0;
        while (i < this.mData.size() && !this.mData.get(i).equals(name)) {
            i++;
        }
        log("object:" + this + "   name:" + name + "  position:" + i);
        setScrollItemPositionByIndex(i);
    }

    @Deprecated
    public void setScrollItemTextColor(int scrollItemColor) {
        setItemTextColor(scrollItemColor);
    }

    @Deprecated
    public void setScrollItemTextSize(float scrollItemSize) {
        setItemTextSize((int) scrollItemSize);
    }

    @Deprecated
    public void setScrollPickerParams(int itemHeight, float scrollItemSize, float pickerItemSize, int scrollItemColor, int pickerItemColor) {
        this.mItemTextColor = scrollItemColor;
        this.mSelectedItemTextColor = pickerItemColor;
        invalidate();
    }

    @Deprecated
    public void setSelectedItemTextSize(float selectedItemSize) {
        setItemTextSize((int) selectedItemSize);
    }

    @Deprecated
    public void setTextPadding(int pickerLeftPadding, int pickerTopPadding, int selectedItemLeftPadding) {
    }

    @Deprecated
    public void setWrapWheel(boolean wrapWheel) {
    }

    @Deprecated
    public void stopFling() {
        this.isForceFinishScroll = true;
        invalidate();
    }

    public void setVibrateNumber(int number) {
        this.vibrateNum = number;
    }

    public static boolean isNewScrollNumber() {
        return true;
    }

    public static Typeface setHanYiTypeface(int wght, int wdth) {
        if (wght == 0 && wdth == 0) {
            return setHanYiTypeface("");
        }
        if (wdth == 0) {
            return setHanYiTypeface("'wght' " + (wght * 10));
        }
        return wght == 0 ? setHanYiTypeface("'wght' " + (wdth * 100)) : setHanYiTypeface("'wght' " + (wght * 10) + ",'wdth' " + (wdth * 100));
    }

    public static Typeface setHanYiTypeface(String fontVariationSettings) {
        if (fontVariationSettings.isEmpty()) {
            return setTypeface(HAN_YI_Hei_TTF, "");
        }
        return setTypeface(HAN_YI_TTF, fontVariationSettings);
    }

    public static Typeface setTypeface(String path, String fontVariationSettings) {
        Typeface typeface;
        String key = path + fontVariationSettings;
        if (mTypefaces.containsKey(key)) {
            return mTypefaces.get(key);
        }
        try {
            if (!fontVariationSettings.isEmpty()) {
                typeface = new Typeface.Builder(path).setFontVariationSettings(fontVariationSettings).build();
            } else {
                typeface = new Typeface.Builder(path).build();
            }
            mTypefaces.put(key, typeface);
            return typeface;
        } catch (Exception e) {
            Log.d(TAG, "getTypeface exception: " + e.getMessage());
            return null;
        }
    }

    @Override // android.view.View
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        if (isEnabled()) {
            CharSequence currentText = this.mData.get(this.mCurrentItemPosition) + this.mUnitText;
            CharSequence oldText = info.getText();
            if (TextUtils.isEmpty(oldText)) {
                info.setText(currentText);
            } else {
                StringBuilder newText = new StringBuilder();
                newText.append(oldText).append(' ').append(currentText);
                info.setText(newText);
            }
            info.getExtras().putCharSequence("AccessibilityNodeInfo.roleDescription", this.mContext.getText(51249244));
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
        }
    }

    @Override // android.view.View
    public boolean performAccessibilityAction(int action, Bundle arguments) {
        if (super.performAccessibilityAction(action, arguments)) {
            return true;
        }
        if (!isEnabled()) {
            return false;
        }
        switch (action) {
            case 4096:
                if (this.isCyclic) {
                    stepScrollByIndex(this.mCurrentItemPosition != this.mData.size() - 1 ? this.mCurrentItemPosition + 1 : 0);
                } else {
                    stepScrollByIndex(this.mCurrentItemPosition + 1);
                }
                return true;
            case 8192:
                if (this.isCyclic) {
                    stepScrollByIndex((this.mCurrentItemPosition == 0 ? this.mData.size() : this.mCurrentItemPosition) - 1);
                } else {
                    stepScrollByIndex(this.mCurrentItemPosition - 1);
                }
                return true;
            default:
                return false;
        }
    }

    @Override // android.view.View
    public CharSequence getAccessibilityClassName() {
        return SeekBar.class.getName();
    }

    public void setScrollCallBack(boolean enable) {
        this.mScrollCallBack = enable;
    }

    private boolean readAccessibilityServicesStatus() {
        String settingValue = Settings.Secure.getStringForUser(this.mContext.getContentResolver(), "enabled_accessibility_services", this.mContext.getUserId());
        Set<ComponentName> enableAccessibilityComponentSet = new HashSet<>();
        readComponentNamesFromStringLocked(settingValue, enableAccessibilityComponentSet, false);
        if (enableAccessibilityComponentSet.contains(new ComponentName("com.google.android.marvin.talkback", "com.google.android.marvin.talkback.TalkBackService"))) {
            return true;
        }
        return false;
    }

    private void readComponentNamesFromStringLocked(String names, Set<ComponentName> outComponentNames, boolean doMerge) {
        ComponentName enabledService;
        if (!doMerge) {
            outComponentNames.clear();
        }
        if (names != null) {
            TextUtils.SimpleStringSplitter splitter = new TextUtils.SimpleStringSplitter(':');
            splitter.setString(names);
            while (splitter.hasNext()) {
                String str = splitter.next();
                if (str != null && str.length() > 0 && (enabledService = ComponentName.unflattenFromString(str)) != null) {
                    outComponentNames.add(enabledService);
                }
            }
        }
    }
}
