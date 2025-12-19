package com.vivo.alphaindex;

import android.content.Context;
import android.content.res.TypedArray;
import android.database.ContentObserver;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.SystemProperties;
import android.os.Vibrator;
import android.provider.Settings;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import com.vivo.internal.R;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
public class ThumbSelector extends ImageButton {
    private static final boolean isSupportAmplitudeMotor;
    private int autoSwitchHeight;
    private boolean enableAutoSwitch;
    private float halfItemHeight;
    private boolean hapticEnabled;
    private boolean isLowercaseLetters;
    private boolean isNeedUpdate;
    private boolean isSimpledMode;
    private List<String> mAlphabet;
    private int mAlphabetOffset;
    private int mAlphabetPrePos;
    private List<String> mAlphabetbackup;
    private List<Bitmap> mFooter;
    private ContentObserver mHapticObserver;
    private List<Bitmap> mHeader;
    private int mLastHeight;
    private int mLastWidth;
    private OnSlideListener mListener;
    private Paint mPaint;
    private List<Integer> mPosition;
    private List<Float> mPositionY;
    private List<String> mSimpleLetters;
    private int mTextHeight;
    private int mTextWidth;
    private Vibrator mVibrator;

    public interface OnSlideListener {
        void onSlide(View view, int i);

        void onSlideEnd(View view);

        void onSlideStart(View view, int i);
    }

    static {
        isSupportAmplitudeMotor = SystemProperties.getInt("persist.vivo.support.lra", 0) == 1;
    }

    public ThumbSelector(Context context) {
        this(context, null);
    }

    public ThumbSelector(Context context, AttributeSet attrs) {
        this(context, attrs, 50397216);
    }

    public ThumbSelector(Context context, AttributeSet attrs, int defAttr) {
        super(context, attrs, defAttr);
        this.mPaint = new Paint(1);
        this.mTextHeight = 0;
        this.mTextWidth = 0;
        this.mLastWidth = 0;
        this.mLastHeight = 0;
        this.mAlphabet = new ArrayList();
        this.mPosition = new ArrayList();
        this.mPositionY = new ArrayList();
        this.mAlphabetbackup = new ArrayList();
        this.mHeader = new ArrayList();
        this.mFooter = new ArrayList();
        this.isNeedUpdate = true;
        this.isSimpledMode = false;
        this.enableAutoSwitch = false;
        this.isLowercaseLetters = false;
        this.mSimpleLetters = Arrays.asList("A", "·", "D", "·", "G", "·", "J", "·", "M", "·", "Q", "·", "T", "·", "Z");
        this.mAlphabetPrePos = -1;
        this.mAlphabetOffset = 0;
        this.hapticEnabled = false;
        this.mListener = null;
        this.mHapticObserver = new ContentObserver(new Handler()) { // from class: com.vivo.alphaindex.ThumbSelector.1
            @Override // android.database.ContentObserver
            public void onChange(boolean selfChange) {
                ThumbSelector.this.hapticEnabled = Settings.System.getInt(ThumbSelector.this.mContext.getContentResolver(), "haptic_feedback_enabled", 1) != 0;
            }
        };
        float density = context.getResources().getDisplayMetrics().density;
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.ThumbSelector, defAttr, 51315159);
        this.autoSwitchHeight = (int) a.getDimension(0, 1000.0f * density);
        this.mPaint.setTextSize(a.getDimension(2, 14.0f * density));
        this.mPaint.setColor(a.getColor(1, -16777216));
        this.mPaint.setAntiAlias(true);
        this.mVibrator = (Vibrator) context.getSystemService("vibrator");
        a.recycle();
        this.hapticEnabled = Settings.System.getInt(this.mContext.getContentResolver(), "haptic_feedback_enabled", 1) != 0;
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.mContext.getContentResolver().registerContentObserver(Settings.System.getUriFor("haptic_feedback_enabled"), false, this.mHapticObserver);
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (this.mHapticObserver != null) {
            this.mContext.getContentResolver().unregisterContentObserver(this.mHapticObserver);
        }
    }

    public int getAutoSwitchHeight() {
        return this.autoSwitchHeight;
    }

    public void setAutoSwitchHeight(int height) {
        this.autoSwitchHeight = height;
    }

    private int itemCount() {
        return this.mAlphabet.size() + this.mHeader.size() + this.mFooter.size();
    }

    protected Bitmap drawableToBitmap(Drawable drawable) {
        Bitmap bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(), drawable.getOpacity() != -1 ? Bitmap.Config.ARGB_8888 : Bitmap.Config.RGB_565);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
        drawable.draw(canvas);
        return bitmap;
    }

    private void vibrate() throws NoSuchMethodException, SecurityException {
        if (this.mVibrator == null) {
            return;
        }
        Class clazz = this.mVibrator.getClass();
        try {
            Method method = clazz.getDeclaredMethod("vibratorPro", Integer.TYPE, Long.TYPE, Integer.TYPE);
            if (method != null) {
                ((Long) method.invoke(this.mVibrator, 112, -1, -1)).longValue();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // android.view.View
    public boolean dispatchTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case 0:
                getParent().requestDisallowInterceptTouchEvent(true);
                break;
            case 1:
                getParent().requestDisallowInterceptTouchEvent(false);
                break;
        }
        return super.dispatchTouchEvent(event);
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent event) throws NoSuchMethodException, SecurityException {
        int alphabetStartPos = this.mAlphabetOffset + getPaddingTop();
        if (itemCount() > 0 && this.mTextHeight > 0) {
            int alphabetPos = (int) ((event.getY() - alphabetStartPos) / this.mTextHeight);
            if (alphabetPos >= itemCount() || alphabetPos < 0) {
                alphabetPos = -1;
            }
            int alphabetPos2 = getSimpledModePosition(event, alphabetPos, alphabetStartPos);
            if (alphabetPos2 >= 0 || event.getAction() != 0) {
                switch (event.getAction()) {
                    case 0:
                        if (isSupportAmplitudeMotor && this.hapticEnabled) {
                            vibrate();
                        }
                        if (this.mListener != null) {
                            this.mListener.onSlideStart(this, alphabetPos2);
                            break;
                        }
                        break;
                    case 1:
                    case 3:
                        this.mAlphabetPrePos = -1;
                        if (this.mListener != null) {
                            this.mListener.onSlideEnd(this);
                            break;
                        }
                        break;
                    case 2:
                        if (this.mListener != null && alphabetPos2 >= 0 && alphabetPos2 != this.mAlphabetPrePos) {
                            this.mListener.onSlide(this, alphabetPos2);
                            this.mAlphabetPrePos = alphabetPos2;
                            if (isSupportAmplitudeMotor && this.hapticEnabled) {
                                vibrate();
                                break;
                            }
                        }
                        break;
                }
            }
            setOnTouchEvent(event, alphabetPos2);
        }
        return super.onTouchEvent(event);
    }

    protected void setOnTouchEvent(MotionEvent event, int alphabetPos) {
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int widthMode = View.MeasureSpec.getMode(widthMeasureSpec);
        int heightMode = View.MeasureSpec.getMode(heightMeasureSpec);
        int widthSize = getMeasuredWidth();
        int heightSize = getMeasuredHeight();
        if (this.enableAutoSwitch) {
            if (heightSize > this.autoSwitchHeight) {
                setSimpledMode(false);
            } else {
                setSimpledMode(true);
            }
        }
        if (widthMode != 1073741824) {
            int width = 0;
            for (String str : this.mAlphabet) {
                width = width < ((int) this.mPaint.measureText(str)) ? (int) this.mPaint.measureText(str) : width;
            }
            int width2 = width + getPaddingLeft() + getPaddingRight();
            widthSize = width2 <= widthSize ? widthSize : width2;
        }
        if (heightMode != 1073741824) {
            Paint.FontMetrics metrics = this.mPaint.getFontMetrics();
            int fontHeight = (int) Math.abs(metrics.bottom - metrics.top);
            int height = (itemCount() * fontHeight) + getPaddingTop() + getPaddingBottom();
            heightSize = height <= heightSize ? heightSize : height;
        }
        super.onMeasure(View.MeasureSpec.makeMeasureSpec(widthSize, 1073741824), View.MeasureSpec.makeMeasureSpec(heightSize, 1073741824));
    }

    @Override // android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        createIfNeed(right - left, bottom - top);
    }

    private void createIfNeed(int width, int height) {
        int contentWidth = (width - getPaddingLeft()) - getPaddingRight();
        int contentHeight = (height - getPaddingTop()) - getPaddingBottom();
        if (contentWidth <= 0 || contentHeight <= 0) {
            return;
        }
        if (this.mLastWidth != width || this.mLastHeight != height) {
            this.mLastWidth = width;
            this.mLastHeight = height;
            this.isNeedUpdate = true;
        }
        if (this.isNeedUpdate && itemCount() > 0) {
            this.mTextHeight = contentHeight / itemCount();
            this.mTextWidth = contentWidth;
            this.mAlphabetOffset = (contentHeight - (itemCount() * this.mTextHeight)) / 2;
            this.mAlphabetOffset = this.mAlphabetOffset > 0 ? this.mAlphabetOffset : 0;
            setImageBitmap(createAlphabetBitmap(contentWidth, contentHeight));
            this.isNeedUpdate = false;
        }
    }

    private Bitmap createAlphabetBitmap(int width, int height) {
        int i;
        float left;
        float left2;
        float top;
        float left3;
        Canvas alphabetCanvas = new Canvas();
        Bitmap map = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Paint.FontMetrics metrics = this.mPaint.getFontMetrics();
        int index = 0;
        int letterWidth = this.mTextWidth;
        int letterHeight = this.mTextHeight;
        int offset = 0;
        alphabetCanvas.setBitmap(map);
        Iterator<Bitmap> it = this.mHeader.iterator();
        while (true) {
            i = 0;
            if (!it.hasNext()) {
                break;
            }
            Bitmap head = it.next();
            Rect srcRec = new Rect(0, 0, head.getWidth(), head.getHeight());
            if (letterWidth > head.getWidth()) {
                left3 = (letterWidth - head.getWidth()) / 2;
            } else {
                left3 = 0.0f;
            }
            float top2 = (index * letterHeight) + this.mAlphabetOffset;
            Rect dstRec = new Rect((int) left3, (int) top2, letterWidth, (int) (letterHeight + top2));
            alphabetCanvas.drawBitmap(head, srcRec, dstRec, this.mPaint);
            index++;
            offset = offset;
        }
        this.mPositionY.clear();
        int fontHeight = (int) Math.abs(metrics.top - metrics.bottom);
        for (int i2 = 0; i2 < this.mAlphabet.size(); i2++) {
            String str = this.mAlphabet.get(i2);
            if (letterWidth > this.mPaint.measureText(str)) {
                left2 = (letterWidth - this.mPaint.measureText(str)) / 2.0f;
            } else {
                left2 = 0.0f;
            }
            float top3 = this.mAlphabetOffset;
            if (letterHeight > fontHeight) {
                top = top3 + ((((index * letterHeight) + ((letterHeight - fontHeight) / 2)) + fontHeight) - Math.abs(metrics.descent));
            } else {
                top = top3 + (((index + 1) * letterHeight) - Math.abs(metrics.descent));
            }
            if (str.equals("·")) {
                this.mPositionY.add(Float.valueOf(-1.0f));
            } else {
                this.mPositionY.add(Float.valueOf(top - (Math.abs(metrics.ascent) / 2.0f)));
            }
            alphabetCanvas.drawText(str, left2, top, this.mPaint);
            index++;
        }
        for (Bitmap foot : this.mFooter) {
            Rect srcRec2 = new Rect(i, i, foot.getWidth(), foot.getHeight());
            if (letterWidth > foot.getWidth()) {
                left = (letterWidth - foot.getWidth()) / 2;
            } else {
                left = 0.0f;
            }
            float top4 = (index * letterHeight) + this.mAlphabetOffset;
            Rect dstRec2 = new Rect((int) left, (int) top4, letterWidth, (int) (letterHeight + top4));
            alphabetCanvas.drawBitmap(foot, srcRec2, dstRec2, this.mPaint);
            index++;
            fontHeight = fontHeight;
            i = 0;
        }
        return map;
    }

    public void setSlideListener(OnSlideListener listener) {
        this.mListener = listener;
    }

    public void updateThumbSelector() {
        if (getVisibility() == 0) {
            this.isNeedUpdate = true;
            requestLayout();
        }
    }

    private boolean isLetters(List<String> data) {
        if (data == null || data.size() <= this.mSimpleLetters.size()) {
            return false;
        }
        boolean isLetters = true;
        for (int i = 2; i < data.size(); i++) {
            int c = data.get(i).charAt(0);
            if (c < 65 || ((c > 90 && c < 97) || c > 122)) {
                isLetters = false;
            }
            if (97 <= c && c <= 122) {
                this.isLowercaseLetters = true;
            }
        }
        return isLetters;
    }

    private boolean isLetter(String str) {
        int i;
        if (str == null || str.length() != 1 || (i = str.charAt(0)) < 65 || ((i > 90 && i < 97) || i > 122)) {
            return false;
        }
        return true;
    }

    public boolean isSimpledMode() {
        return this.isSimpledMode;
    }

    public void setSimpledMode(boolean simpledMode) {
        if (this.mAlphabetbackup != null && isLetters(this.mAlphabetbackup) && this.isSimpledMode != simpledMode) {
            this.isSimpledMode = simpledMode;
            changeMode(simpledMode);
        }
    }

    public boolean isEnableAutoSwitchMode() {
        return this.enableAutoSwitch;
    }

    public void setEnableAutoSwitchMode(boolean enable) {
        this.enableAutoSwitch = enable;
    }

    private int getPrePos(float y) {
        for (int i = 0; i < this.mPositionY.size(); i++) {
            if (y < this.mPositionY.get(i).floatValue()) {
                if (i > 1 && this.mPositionY.get(i - 1).floatValue() > 0.0f) {
                    return i - 1;
                }
                if (i > 2 && this.mPositionY.get(i - 2).floatValue() > 0.0f) {
                    return i - 2;
                }
                return 0;
            }
        }
        return this.mPositionY.size() - 1;
    }

    private int getNexPos(float y) {
        for (int i = 0; i < this.mPositionY.size(); i++) {
            if (y < this.mPositionY.get(i).floatValue()) {
                return i;
            }
        }
        return this.mPositionY.size() - 1;
    }

    private int getSimpledModePosition(MotionEvent event, int positon, int alphabetStartPos) {
        if (!this.isSimpledMode) {
            return positon;
        }
        float eventY = event.getY() - alphabetStartPos;
        if (eventY <= this.halfItemHeight) {
            return 0;
        }
        if (eventY >= getHeight() - this.halfItemHeight) {
            return this.mAlphabetbackup.size() - 1;
        }
        int startPos = getPrePos(eventY);
        int endPos = getNexPos(eventY);
        float startY = this.mPositionY.get(startPos).floatValue();
        float tempHalfHeight = (this.mPositionY.get(endPos).floatValue() - startY) / ((this.mPosition.get(endPos).intValue() - this.mPosition.get(startPos).intValue()) * 2);
        float pos = (eventY - startY) / tempHalfHeight;
        return this.mPosition.get(startPos).intValue() + ((int) ((1.0f + pos) / 2.0f));
    }

    private void changeMode(boolean isSimpledMode) {
        this.mAlphabet.clear();
        this.mPosition.clear();
        if (isSimpledMode) {
            for (String s : this.mAlphabetbackup) {
                if (isLetter(s)) {
                    break;
                } else {
                    this.mAlphabet.add(s);
                }
            }
            for (String str : this.mSimpleLetters) {
                this.mAlphabet.add(this.isLowercaseLetters ? str.toLowerCase() : str);
            }
            for (String str2 : this.mAlphabet) {
                boolean needadd = true;
                for (int i = 0; i < this.mAlphabetbackup.size(); i++) {
                    if (str2.charAt(0) == this.mAlphabetbackup.get(i).charAt(0)) {
                        this.mPosition.add(Integer.valueOf(i));
                        needadd = false;
                    }
                }
                if (needadd) {
                    this.mPosition.add(-1);
                }
            }
        } else {
            for (String str3 : this.mAlphabetbackup) {
                this.mAlphabet.add(str3);
            }
        }
        updateThumbSelector();
    }

    public void setAlphabet(List<String> data) {
        this.mAlphabet.clear();
        this.mAlphabetbackup.clear();
        if (data != null) {
            for (String str : data) {
                this.mAlphabet.add(str);
                this.mAlphabetbackup.add(str);
            }
        }
        updateThumbSelector();
    }

    public List<String> getAlphabet() {
        return this.mAlphabet;
    }

    public List<String> getAlphabetBackup() {
        return this.mAlphabetbackup;
    }

    public void addHeader(Bitmap bitmap) {
        if (bitmap != null) {
            this.mHeader.add(bitmap);
            updateThumbSelector();
        }
    }

    public Bitmap addHeader(Drawable drawable) {
        if (drawable == null) {
            return null;
        }
        Bitmap bitmap = drawableToBitmap(drawable);
        addHeader(bitmap);
        return bitmap;
    }

    public void delHeader(Bitmap bitmap) {
        if (bitmap != null) {
            this.mHeader.remove(bitmap);
            updateThumbSelector();
        }
    }

    public List<Bitmap> getHeader() {
        return this.mHeader;
    }

    public void addFooter(Bitmap bitmap) {
        if (bitmap != null) {
            this.mFooter.add(bitmap);
            updateThumbSelector();
        }
    }

    public Bitmap addFooter(Drawable drawable) {
        if (drawable == null) {
            return null;
        }
        Bitmap bitmap = drawableToBitmap(drawable);
        this.mFooter.add(bitmap);
        return bitmap;
    }

    public void delFooter(Bitmap bitmap) {
        if (bitmap != null) {
            this.mFooter.remove(bitmap);
            updateThumbSelector();
        }
    }

    public List<Bitmap> getFooter() {
        return this.mFooter;
    }

    public void setTextColor(int color) {
        this.mPaint.setColor(color);
        updateThumbSelector();
    }

    public int getTextColor() {
        return this.mPaint.getColor();
    }

    public void setTextSize(float size) {
        this.mPaint.setTextSize(size);
        updateThumbSelector();
    }

    public float getTextSize() {
        return this.mPaint.getTextSize();
    }
}
