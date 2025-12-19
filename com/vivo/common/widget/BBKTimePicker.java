package com.vivo.common.widget;

import android.content.Context;
import android.content.res.Configuration;
import android.os.FtBuild;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.format.DateUtils;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.vivo.common.widget.ScrollNumberPicker;
import java.text.DateFormatSymbols;
import java.util.Calendar;
import java.util.Locale;

/* loaded from: classes.dex */
public class BBKTimePicker extends FrameLayout {
    private static final boolean DEFAULT_ENABLED_STATE = true;
    private static final OnTimeChangedListener NO_OP_CHANGE_LISTENER = new OnTimeChangedListener() { // from class: com.vivo.common.widget.BBKTimePicker.1
        @Override // com.vivo.common.widget.BBKTimePicker.OnTimeChangedListener
        public void onTimeChanged(BBKTimePicker view, int hourOfDay, int minute) {
        }
    };
    private ScrollNumberPicker.OnIndexBoundaryListener hourPickerIndexBoundaryListener;
    private TextView hour_tv;
    private boolean isExport;
    private int layoutId;
    private LinearLayout layout_ampm;
    private ScrollNumberPicker mAmPmPicker;
    private String[] mAmPmStrings;
    private int mCurrentHour;
    private Locale mCurrentLocale;
    private int mCurrentMinute;
    private ScrollNumberPicker mHourPicker;
    private boolean mIs24HourView;
    private boolean mIsAm;
    private boolean mIsEnabled;
    private ScrollNumberPicker mMinutePicker;
    private OnTimeChangedListener mOnTimeChangedListener;
    private boolean mScrollCallBack;
    private Calendar mTempCalendar;
    private TextView min_tv;
    private int showCount;

    public interface OnTimeChangedListener {
        void onTimeChanged(BBKTimePicker bBKTimePicker, int i, int i2);
    }

    public int getVisibleItemCount() {
        return this.showCount;
    }

    public void setVisibleItemCount(int number) {
        this.showCount = number;
        if (this.mAmPmPicker != null) {
            this.mAmPmPicker.setVisibleItemCount(number);
        }
        if (this.mHourPicker != null) {
            this.mHourPicker.setVisibleItemCount(number);
        }
        if (this.mMinutePicker != null) {
            this.mMinutePicker.setVisibleItemCount(number);
        }
    }

    public BBKTimePicker(Context context) {
        this(context, null);
    }

    public BBKTimePicker(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public BBKTimePicker(Context context, AttributeSet attrs, int defAttr) {
        super(context, attrs, defAttr);
        this.mIs24HourView = false;
        this.mCurrentHour = 0;
        this.mCurrentMinute = 0;
        this.isExport = FtBuild.isOverSeas();
        this.mIsEnabled = true;
        this.layoutId = 0;
        this.showCount = 3;
        this.mScrollCallBack = false;
        this.hourPickerIndexBoundaryListener = new ScrollNumberPicker.OnIndexBoundaryListener() { // from class: com.vivo.common.widget.BBKTimePicker.5
            @Override // com.vivo.common.widget.ScrollNumberPicker.OnIndexBoundaryListener
            public void onIndexBoundary(boolean increase) {
                if (!BBKTimePicker.this.mIs24HourView) {
                    BBKTimePicker.this.mAmPmPicker.stepScroll();
                }
            }
        };
        setCurrentLocale(Locale.getDefault());
        initBBKTimePick(context, attrs, defAttr);
        setEnabled(isEnabled());
    }

    @Override // android.view.View
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        this.mIsEnabled = enabled;
        this.mMinutePicker.setEnabled(enabled);
        this.mHourPicker.setEnabled(enabled);
        this.mAmPmPicker.setEnabled(enabled);
    }

    @Override // android.view.View
    public boolean isEnabled() {
        return this.mIsEnabled;
    }

    @Override // android.view.View
    protected void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        setCurrentLocale(newConfig.locale);
    }

    private void setCurrentLocale(Locale locale) {
        if (locale.equals(this.mCurrentLocale)) {
            return;
        }
        this.mCurrentLocale = locale;
        this.mTempCalendar = Calendar.getInstance(locale);
    }

    public void setOnTimeChangedListener(OnTimeChangedListener onTimeChangedListener) {
        this.mOnTimeChangedListener = onTimeChangedListener;
    }

    public Integer getCurrentHour() {
        return Integer.valueOf(this.mCurrentHour);
    }

    public void setCurrentHour(Integer currentHour) {
        this.mCurrentHour = currentHour.intValue();
        updateHourControl();
        updateAmPmControl();
        onTimeChanged();
    }

    public void setIs24HourView(Boolean is24HourView) {
        if (this.mIs24HourView == is24HourView.booleanValue()) {
            return;
        }
        this.mIs24HourView = is24HourView.booleanValue();
        configurePickerRanges();
    }

    public boolean is24HourView() {
        return this.mIs24HourView;
    }

    public Integer getCurrentMinute() {
        return Integer.valueOf(this.mCurrentMinute);
    }

    public void setCurrentMinute(Integer currentMinute) {
        this.mCurrentMinute = currentMinute.intValue();
        this.mMinutePicker.setScrollItemPositionByRange(this.mCurrentMinute);
        onTimeChanged();
    }

    @Override // android.view.View
    public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) {
        onPopulateAccessibilityEvent(event);
        return true;
    }

    @Override // android.view.View
    public void onPopulateAccessibilityEvent(AccessibilityEvent event) {
        int flags;
        super.onPopulateAccessibilityEvent(event);
        if (this.mIs24HourView) {
            flags = 1 | 128;
        } else {
            flags = 1 | 64;
        }
        this.mTempCalendar.set(11, getCurrentHour().intValue());
        this.mTempCalendar.set(12, getCurrentMinute().intValue());
        String selectedDateUtterance = DateUtils.formatDateTime(getContext(), this.mTempCalendar.getTimeInMillis(), flags);
        event.getText().add(selectedDateUtterance);
    }

    private void updateHourControl() {
        int currentHour = this.mCurrentHour;
        if (!this.mIs24HourView) {
            if (currentHour > 12) {
                currentHour -= 12;
            } else if (currentHour == 0) {
                currentHour = 12;
            }
        }
        this.mHourPicker.setScrollItemPositionByRange(currentHour);
    }

    private void updateAmPmControl() {
        this.mIsAm = this.mCurrentHour < 12;
        if (this.mIsAm) {
            this.mAmPmPicker.setScrollItemPositionByRange(this.mAmPmStrings[0]);
        } else {
            this.mAmPmPicker.setScrollItemPositionByRange(this.mAmPmStrings[1]);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onTimeChanged() {
        sendAccessibilityEvent(4);
        if (this.mOnTimeChangedListener != null) {
            this.mOnTimeChangedListener.onTimeChanged(this, getCurrentHour().intValue(), getCurrentMinute().intValue());
        }
    }

    public void setTimePickerTopBackgroundResource(int resid) {
    }

    private boolean hidePickerText() {
        return this.isExport;
    }

    private void initBBKTimePick(Context context, AttributeSet attrs, int defAttr) {
        LayoutInflater inflater = (LayoutInflater) context.getSystemService("layout_inflater");
        inflater.inflate(50528541, (ViewGroup) this, true);
        this.mHourPicker = (ScrollNumberPicker) findViewById(51183642);
        this.mMinutePicker = (ScrollNumberPicker) findViewById(51183644);
        this.mAmPmPicker = (ScrollNumberPicker) findViewById(51183640);
        if ("mk".equals(Locale.getDefault().getLanguage())) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1.5f);
            lp.gravity = 17;
            this.mAmPmPicker.setLayoutParams(lp);
        }
        this.layout_ampm = (LinearLayout) findViewById(51183854);
        this.mHourPicker.setVibrateNumber(104);
        this.mMinutePicker.setVibrateNumber(105);
        this.mAmPmPicker.setVibrateNumber(107);
        this.hour_tv = (TextView) findViewById(51183808);
        this.min_tv = (TextView) findViewById(51183896);
        if (hidePickerText()) {
            this.mHourPicker.setPickText("");
        } else {
            this.mHourPicker.setPickText(context.getString(51249563));
        }
        this.mHourPicker.setOnSelectChangedListener(new ScrollNumberPicker.OnChangedListener() { // from class: com.vivo.common.widget.BBKTimePicker.2
            @Override // com.vivo.common.widget.ScrollNumberPicker.OnChangedListener
            public void onChanged(String oldVal, String newVal) {
                BBKTimePicker.this.mCurrentHour = Integer.valueOf(newVal).intValue();
                if (!BBKTimePicker.this.mIs24HourView) {
                    if (BBKTimePicker.this.mCurrentHour == 12) {
                        BBKTimePicker.this.mCurrentHour = 0;
                    }
                    if (!BBKTimePicker.this.mIsAm) {
                        BBKTimePicker.this.mCurrentHour += 12;
                    }
                }
                BBKTimePicker.this.onTimeChanged();
            }
        });
        String[] mins = new String[60];
        int i = 0;
        while (i < mins.length) {
            mins[i] = i < 10 ? "0" + i : String.valueOf(i);
            i++;
        }
        this.mMinutePicker.setRange(mins, this.showCount);
        if (hidePickerText()) {
            this.mMinutePicker.setPickText("");
        } else {
            this.mMinutePicker.setPickText(context.getString(51249565));
        }
        this.mMinutePicker.setOnSelectChangedListener(new ScrollNumberPicker.OnChangedListener() { // from class: com.vivo.common.widget.BBKTimePicker.3
            @Override // com.vivo.common.widget.ScrollNumberPicker.OnChangedListener
            public void onChanged(String oldVal, String newVal) {
                BBKTimePicker.this.mCurrentMinute = Integer.valueOf(newVal).intValue();
                BBKTimePicker.this.onTimeChanged();
            }
        });
        configurePickerRanges();
        setOnTimeChangedListener(NO_OP_CHANGE_LISTENER);
        this.mIsAm = this.mCurrentHour < 12;
        this.mAmPmStrings = new DateFormatSymbols().getAmPmStrings();
        this.mAmPmPicker.setRange(this.mAmPmStrings, this.showCount);
        if (this.mIsAm) {
            this.mAmPmPicker.setScrollItemPositionByRange(this.mAmPmStrings[0]);
        } else {
            this.mAmPmPicker.setScrollItemPositionByRange(this.mAmPmStrings[1]);
        }
        this.mAmPmPicker.setOnSelectChangedListener(new ScrollNumberPicker.OnChangedListener() { // from class: com.vivo.common.widget.BBKTimePicker.4
            @Override // com.vivo.common.widget.ScrollNumberPicker.OnChangedListener
            public void onChanged(String oldVal, String newVal) {
                BBKTimePicker.this.mIsAm = newVal.equals(BBKTimePicker.this.mAmPmStrings[0]);
                if (BBKTimePicker.this.mIsAm) {
                    if (BBKTimePicker.this.mCurrentHour >= 12) {
                        BBKTimePicker.this.mCurrentHour -= 12;
                    }
                } else if (BBKTimePicker.this.mCurrentHour < 12) {
                    BBKTimePicker.this.mCurrentHour += 12;
                }
                BBKTimePicker.this.onTimeChanged();
            }
        });
        setCurrentHour(Integer.valueOf(this.mTempCalendar.get(11)));
        setCurrentMinute(Integer.valueOf(this.mTempCalendar.get(12)));
        setEnabled(isEnabled());
        this.mAmPmPicker.setPickText("");
        this.mAmPmPicker.setItemSpace((int) (getContext().getResources().getDisplayMetrics().density * 21.0f));
        this.mHourPicker.setUnitTextGap((int) (getContext().getResources().getDisplayMetrics().density * 4.0f));
        this.mMinutePicker.setUnitTextGap((int) (getContext().getResources().getDisplayMetrics().density * 4.0f));
        this.mHourPicker.setOnIndexBoundaryListener(this.hourPickerIndexBoundaryListener);
        this.mHourPicker.setBoundaryIndex(11);
    }

    private void configurePickerRanges() {
        int paddingStart = this.mContext.getResources().getDimensionPixelSize(51118440) * 2;
        if (this.mIs24HourView) {
            this.layout_ampm.setVisibility(8);
            this.mAmPmPicker.setVisibility(8);
            this.mHourPicker.setPaddingRelative(paddingStart, getPaddingTop(), getPaddingEnd(), getPaddingBottom());
            this.mMinutePicker.setPaddingRelative(getPaddingEnd(), getPaddingTop(), paddingStart, getPaddingBottom());
            String[] hour = new String[24];
            for (int i = 0; i < 24; i++) {
                if (i < 10) {
                    hour[i] = "0" + String.valueOf(i);
                } else {
                    hour[i] = String.valueOf(i);
                }
            }
            this.mHourPicker.setRange(hour, this.showCount);
            this.mHourPicker.setItemAlign(3);
            this.mMinutePicker.setItemAlign(3);
            return;
        }
        this.layout_ampm.setVisibility(0);
        this.mAmPmPicker.setVisibility(0);
        this.mHourPicker.setRange(1, 12, this.showCount);
        this.mHourPicker.setPaddingRelative(0, getPaddingTop(), 0, getPaddingBottom());
        this.mMinutePicker.setPaddingRelative(0, getPaddingTop(), 0, getPaddingBottom());
        if ("zh".equals(Locale.getDefault().getLanguage())) {
            this.mAmPmPicker.setItemAlign(2);
            this.mHourPicker.setItemAlign(0);
            this.mMinutePicker.setItemAlign(1);
        } else {
            this.mHourPicker.setItemAlign(2);
            this.mMinutePicker.setItemAlign(0);
            this.mAmPmPicker.setItemAlign(1);
        }
    }

    public void setHourPickerText(String text) {
        this.hour_tv.setText(text);
    }

    public void setMinPickerText(String text) {
        this.min_tv.setText(text);
    }

    public ScrollNumberPicker getHourPicker() {
        return this.mHourPicker;
    }

    public ScrollNumberPicker getMinutePicker() {
        return this.mMinutePicker;
    }

    public ScrollNumberPicker getAmPmPicker() {
        return this.mAmPmPicker;
    }

    public void setSelectedItemTextColor(int selectedItemColor) {
        this.mHourPicker.setSelectedItemTextColor(selectedItemColor);
        this.mMinutePicker.setSelectedItemTextColor(selectedItemColor);
        this.mAmPmPicker.setSelectedItemTextColor(selectedItemColor);
    }

    private static class SavedState extends View.BaseSavedState {
        public static final Parcelable.Creator<SavedState> CREATOR = new Parcelable.Creator<SavedState>() { // from class: com.vivo.common.widget.BBKTimePicker.SavedState.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public SavedState createFromParcel(Parcel in) {
                return new SavedState(in);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public SavedState[] newArray(int size) {
                return new SavedState[size];
            }
        };
        private final int mHour;
        private final int mMinute;

        private SavedState(Parcelable superState, int hour, int minute) {
            super(superState);
            this.mHour = hour;
            this.mMinute = minute;
        }

        private SavedState(Parcel in) {
            super(in);
            this.mHour = in.readInt();
            this.mMinute = in.readInt();
        }

        public int getHour() {
            return this.mHour;
        }

        public int getMinute() {
            return this.mMinute;
        }

        @Override // android.view.View.BaseSavedState, android.view.AbsSavedState, android.os.Parcelable
        public void writeToParcel(Parcel dest, int flags) {
            super.writeToParcel(dest, flags);
            dest.writeInt(this.mHour);
            dest.writeInt(this.mMinute);
        }
    }

    @Override // android.view.View
    protected Parcelable onSaveInstanceState() {
        Parcelable superState = super.onSaveInstanceState();
        return new SavedState(superState, getCurrentHour().intValue(), getCurrentMinute().intValue());
    }

    @Override // android.view.View
    protected void onRestoreInstanceState(Parcelable state) {
        SavedState ss = (SavedState) state;
        super.onRestoreInstanceState(ss.getSuperState());
        setCurrentHour(Integer.valueOf(ss.getHour()));
        setCurrentMinute(Integer.valueOf(ss.getMinute()));
    }

    public void setScrollCallBack(boolean enable) {
        if (this.mScrollCallBack == enable) {
            return;
        }
        if (this.mScrollCallBack && this.mIs24HourView) {
            this.mHourPicker.setScrollCallBack(true);
            this.mMinutePicker.setScrollCallBack(true);
        } else if (this.mScrollCallBack && !this.mIs24HourView) {
            this.mHourPicker.setScrollCallBack(true);
            this.mMinutePicker.setScrollCallBack(true);
            this.mAmPmPicker.setScrollCallBack(true);
        }
    }
}
