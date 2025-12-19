package com.vivo.common.widget;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Parcel;
import android.os.Parcelable;
import android.provider.Settings;
import android.text.format.DateUtils;
import android.util.AttributeSet;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.widget.FrameLayout;
import com.android.internal.telephony.VivoRILConstants;
import com.vivo.common.utils.VLog;
import com.vivo.common.widget.ScrollNumberPicker;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* loaded from: classes.dex */
public class BBKDatePicker extends FrameLayout {
    private static final boolean DEBUG = true;
    private static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd";
    private static final String TAG = "BBKDatePicker";
    private String DATE_FORMAT;
    private final int DEFAULT_MAX_YEAR;
    private final int DEFAULT_MIN_YEAR;
    private final int THAI_CALENDAR_OFFSET;
    private Calendar mCurrentDate;
    private Locale mCurrentLocale;
    private ScrollNumberPicker mDayPicker;
    private int mEndYear;
    private Calendar mMaxDate;
    private Calendar mMinDate;
    private String[] mMonthName;
    private Map<String, String> mMonthNameToNumber;
    private ScrollNumberPicker mMonthPicker;
    private OnDateChangedListener mOnDateChangedListener;
    private int mStartYear;
    private Calendar mTempDate;
    private ScrollNumberPicker mYearPicker;
    private int showCount;

    private enum DateType {
        YEAR,
        MONTH,
        DAY
    }

    public interface OnDateChangedListener {
        void onDateChanged(BBKDatePicker bBKDatePicker, int i, int i2, int i3);
    }

    public BBKDatePicker(Context context) {
        this(context, null);
    }

    public BBKDatePicker(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public BBKDatePicker(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.DEFAULT_MIN_YEAR = 1900;
        this.DEFAULT_MAX_YEAR = VivoRILConstants.RIL_REQUEST_SET_REMOVE_RESTRICT_EUTRAN_MODE;
        this.showCount = 3;
        this.THAI_CALENDAR_OFFSET = 543;
        this.mTempDate = null;
        this.mMinDate = null;
        this.mMaxDate = null;
        this.mCurrentDate = null;
        this.mStartYear = 1900;
        this.mEndYear = VivoRILConstants.RIL_REQUEST_SET_REMOVE_RESTRICT_EUTRAN_MODE;
        this.mMonthName = new String[12];
        this.mMonthNameToNumber = new HashMap();
        this.DATE_FORMAT = getDateFormat(context);
        setCurrentLocale(Locale.getDefault());
        initBBKDatePick(context, attrs, defStyle);
    }

    public long getMinDate() {
        return this.mMinDate.getTimeInMillis();
    }

    public void setMinDate(long minDate) {
        this.mTempDate.setTimeInMillis(minDate);
        if (this.mTempDate.get(1) == this.mMinDate.get(1) && this.mTempDate.get(6) != this.mMinDate.get(6)) {
            return;
        }
        this.mMinDate.setTimeInMillis(minDate);
        if (this.mCurrentDate.before(this.mMinDate)) {
            this.mCurrentDate.setTimeInMillis(this.mMinDate.getTimeInMillis());
        }
        updateSpinners();
    }

    public long getMaxDate() {
        return this.mMaxDate.getTimeInMillis();
    }

    public void setMaxDate(long maxDate) {
        this.mTempDate.setTimeInMillis(maxDate);
        if (this.mTempDate.get(1) == this.mMaxDate.get(1) && this.mTempDate.get(6) != this.mMaxDate.get(6)) {
            return;
        }
        this.mMaxDate.setTimeInMillis(maxDate);
        if (this.mCurrentDate.after(this.mMaxDate)) {
            this.mCurrentDate.setTimeInMillis(this.mMaxDate.getTimeInMillis());
        }
        updateSpinners();
    }

    @Override // android.view.View
    public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) {
        onPopulateAccessibilityEvent(event);
        return true;
    }

    @Override // android.view.View
    public void onPopulateAccessibilityEvent(AccessibilityEvent event) {
        super.onPopulateAccessibilityEvent(event);
        String selectedDateUtterance = DateUtils.formatDateTime(getContext(), this.mCurrentDate.getTimeInMillis(), 20);
        event.getText().add(selectedDateUtterance);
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
        this.mTempDate = getCalendarForLocale(this.mTempDate, locale);
        this.mMinDate = getCalendarForLocale(this.mMinDate, locale);
        this.mMaxDate = getCalendarForLocale(this.mMaxDate, locale);
        this.mCurrentDate = getCalendarForLocale(this.mCurrentDate, locale);
    }

    private Calendar getCalendarForLocale(Calendar oldCalendar, Locale locale) {
        if (oldCalendar == null) {
            return Calendar.getInstance(locale);
        }
        long currentTimeMillis = oldCalendar.getTimeInMillis();
        Calendar calendar = Calendar.getInstance(locale);
        calendar.setTimeInMillis(currentTimeMillis);
        return calendar;
    }

    public void updateDate(int year, int month, int dayOfMonth) {
        if (!isNewDate(year, month, dayOfMonth)) {
            return;
        }
        setDate(year, month, dayOfMonth);
        updateSpinners();
        updateCalendarView();
        notifyDateChanged();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchRestoreInstanceState(SparseArray<Parcelable> container) {
        dispatchThawSelfOnly(container);
    }

    @Override // android.view.View
    protected Parcelable onSaveInstanceState() {
        Parcelable superState = super.onSaveInstanceState();
        return new SavedState(superState, getYear(), getMonth(), getDayOfMonth());
    }

    @Override // android.view.View
    protected void onRestoreInstanceState(Parcelable state) {
        SavedState ss = (SavedState) state;
        super.onRestoreInstanceState(ss.getSuperState());
        setDate(ss.mYear, ss.mMonth, ss.mDay);
        updateSpinners();
        updateCalendarView();
    }

    public void init(int year, int monthOfYear, int dayOfMonth, OnDateChangedListener onDateChangedListener) {
        setDate(year, monthOfYear, dayOfMonth);
        updateSpinners();
        updateCalendarView();
        this.mOnDateChangedListener = onDateChangedListener;
    }

    public static boolean isThaiCalendar(Context context) {
        return "1".equals(Settings.System.getString(context.getContentResolver(), "use_thai_calendar"));
    }

    public static String getDateFormat(Context context) {
        DateFormat dateFormat;
        String format = null;
        if (1 != 0) {
            dateFormat = DateFormat.getDateInstance(0);
        } else {
            dateFormat = android.text.format.DateFormat.getDateFormat(context);
        }
        if (dateFormat instanceof SimpleDateFormat) {
            format = ((SimpleDateFormat) dateFormat).toPattern();
        } else {
            VLog.w(TAG, "can't get DateFormat for SimpleDateFormat");
        }
        if (format == null) {
            format = DEFAULT_DATE_FORMAT;
        }
        VLog.d(TAG, "DateFormat : " + format);
        return format;
    }

    private boolean isNewDate(int year, int month, int dayOfMonth) {
        return (this.mCurrentDate.get(1) == year && this.mCurrentDate.get(2) == dayOfMonth && this.mCurrentDate.get(5) == month) ? false : true;
    }

    private void setDate(int year, int month, int dayOfMonth) {
        this.mCurrentDate.set(year, month, dayOfMonth);
        if (this.mCurrentDate.before(this.mMinDate)) {
            this.mCurrentDate.setTimeInMillis(this.mMinDate.getTimeInMillis());
        } else if (this.mCurrentDate.after(this.mMaxDate)) {
            this.mCurrentDate.setTimeInMillis(this.mMaxDate.getTimeInMillis());
        }
    }

    private void updateSpinners() {
        this.mDayPicker.setRange(1, this.mCurrentDate.getActualMaximum(5), this.showCount);
        this.mDayPicker.setScrollItemPositionByRange(this.mCurrentDate.get(5));
        this.mMonthPicker.setScrollItemPositionByRange(this.mMonthName[this.mCurrentDate.get(2)]);
        if (isThaiCalendar(getContext())) {
            this.mYearPicker.setScrollItemPositionByRange(this.mCurrentDate.get(1) + 543);
        } else {
            this.mYearPicker.setScrollItemPositionByRange(this.mCurrentDate.get(1));
        }
    }

    public void updateDateAndSpinners(int year, int month, int DayofMonth) {
        setDate(year, month, DayofMonth);
        updateSpinners();
    }

    private void updateCalendarView() {
    }

    public int getYear() {
        return this.mCurrentDate.get(1);
    }

    public int getMonth() {
        return this.mCurrentDate.get(2);
    }

    public int getDayOfMonth() {
        return this.mCurrentDate.get(5);
    }

    private void notifyDateChanged() {
        sendAccessibilityEvent(4);
        if (this.mOnDateChangedListener != null) {
            if (getYear() > this.mEndYear) {
                this.mCurrentDate.set(1, this.mEndYear);
            }
            this.mOnDateChangedListener.onDateChanged(this, getYear(), getMonth(), getDayOfMonth());
        }
    }

    private static class SavedState extends View.BaseSavedState {
        public static final Parcelable.Creator<SavedState> CREATOR = new Parcelable.Creator<SavedState>() { // from class: com.vivo.common.widget.BBKDatePicker.SavedState.1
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
        private final int mDay;
        private final int mMonth;
        private final int mYear;

        private SavedState(Parcelable superState, int year, int month, int day) {
            super(superState);
            this.mYear = year;
            this.mMonth = month;
            this.mDay = day;
        }

        private SavedState(Parcel in) {
            super(in);
            this.mYear = in.readInt();
            this.mMonth = in.readInt();
            this.mDay = in.readInt();
        }

        @Override // android.view.View.BaseSavedState, android.view.AbsSavedState, android.os.Parcelable
        public void writeToParcel(Parcel dest, int flags) {
            super.writeToParcel(dest, flags);
            dest.writeInt(this.mYear);
            dest.writeInt(this.mMonth);
            dest.writeInt(this.mDay);
        }
    }

    public void updateYearRange(int start, int end) {
        if (start < 1900 || start >= end) {
            return;
        }
        this.mStartYear = start;
        this.mEndYear = end;
        if (isThaiCalendar(getContext())) {
            this.mYearPicker.setRange(this.mStartYear + 543, this.mEndYear + 543, this.showCount);
            this.mYearPicker.setScrollItemPositionByRange(this.mCurrentDate.get(1) + 543);
        } else {
            this.mYearPicker.setRange(this.mStartYear, this.mEndYear, this.showCount);
            this.mYearPicker.setScrollItemPositionByRange(this.mCurrentDate.get(1));
        }
    }

    public void setDatePickerTopBackgroundResource(int resid) {
    }

    public void setYearDisableRange(int start, int end) {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateBBKDate(String oldString, String newString, DateType type) {
        Integer.valueOf(oldString).intValue();
        int newVal = Integer.valueOf(newString).intValue();
        this.mTempDate.setTimeInMillis(this.mCurrentDate.getTimeInMillis());
        if (type == DateType.DAY) {
            this.mTempDate.set(5, newVal);
        } else if (type == DateType.MONTH) {
            this.mTempDate.set(2, newVal);
        } else if (type == DateType.YEAR) {
            if (isThaiCalendar(getContext())) {
                this.mTempDate.set(1, newVal - 543);
            } else {
                this.mTempDate.set(1, newVal);
            }
        }
        updateDate(this.mTempDate.get(1), this.mTempDate.get(2), this.mTempDate.get(5));
    }

    private void initBBKDatePickView() {
        this.mDayPicker = (ScrollNumberPicker) findViewById(51183641);
        this.mMonthPicker = (ScrollNumberPicker) findViewById(51183645);
        this.mYearPicker = (ScrollNumberPicker) findViewById(51183649);
        this.mYearPicker.setVibrateNumber(101);
        this.mMonthPicker.setVibrateNumber(102);
        this.mDayPicker.setVibrateNumber(103);
        boolean isRtl = isRtlLanguage();
        int layoutCase = isRtl ? 1 : 0;
        String dateFormat = this.DATE_FORMAT.toUpperCase();
        int dayIndex = dateFormat.indexOf(68);
        int monthIndex = dateFormat.indexOf(77);
        int yearIndex = dateFormat.indexOf(89);
        VLog.d(TAG, "dayIndex[" + dayIndex + "] monthIndex[" + monthIndex + "] yearIndex[" + yearIndex + "]");
        if (this.mCurrentLocale.getLanguage().equals("ar")) {
            VLog.d(TAG, "revert date sequence anim at Arabic");
            dayIndex = (dateFormat.length() - 1) - dayIndex;
            monthIndex = (dateFormat.length() - 1) - monthIndex;
            yearIndex = (dateFormat.length() - 1) - yearIndex;
        }
        if (dayIndex >= 0 && dayIndex < monthIndex && monthIndex < yearIndex) {
            this.mDayPicker = (ScrollNumberPicker) findViewById(51183649);
            this.mMonthPicker = (ScrollNumberPicker) findViewById(51183645);
            this.mYearPicker = (ScrollNumberPicker) findViewById(51183641);
            ViewGroup.LayoutParams lp1 = this.mDayPicker.getLayoutParams();
            ViewGroup.LayoutParams lp2 = this.mYearPicker.getLayoutParams();
            int tmp = lp1.width;
            lp1.width = lp2.width;
            lp2.width = tmp;
            this.mDayPicker.setLayoutParams(lp1);
            this.mYearPicker.setLayoutParams(lp2);
            layoutCase = isRtl ? 2 : 3;
        } else if (monthIndex >= 0 && monthIndex < dayIndex && dayIndex < yearIndex) {
            this.mDayPicker = (ScrollNumberPicker) findViewById(51183645);
            this.mMonthPicker = (ScrollNumberPicker) findViewById(51183649);
            this.mYearPicker = (ScrollNumberPicker) findViewById(51183641);
            ViewGroup.LayoutParams lp12 = this.mMonthPicker.getLayoutParams();
            ViewGroup.LayoutParams lp22 = this.mYearPicker.getLayoutParams();
            int tmp2 = lp12.width;
            lp12.width = lp22.width;
            lp22.width = tmp2;
            this.mMonthPicker.setLayoutParams(lp12);
            this.mYearPicker.setLayoutParams(lp22);
            layoutCase = isRtl ? 4 : 5;
        }
        VLog.d(TAG, "layoutCase:" + layoutCase);
        if (layoutCase == 0 || layoutCase == 2) {
            this.mYearPicker.setItemAlign(2);
            this.mMonthPicker.setItemAlign(0);
            this.mDayPicker.setItemAlign(1);
            return;
        }
        if (layoutCase == 1 || layoutCase == 3) {
            this.mYearPicker.setItemAlign(1);
            this.mMonthPicker.setItemAlign(0);
            this.mDayPicker.setItemAlign(2);
        } else if (layoutCase == 4) {
            this.mYearPicker.setItemAlign(2);
            this.mMonthPicker.setItemAlign(1);
            this.mDayPicker.setItemAlign(0);
        } else if (layoutCase == 5) {
            this.mYearPicker.setItemAlign(1);
            this.mMonthPicker.setItemAlign(2);
            this.mDayPicker.setItemAlign(0);
        }
    }

    public static boolean isRtlLanguage() {
        return isRTL(Locale.getDefault());
    }

    public static boolean isRTL(Locale locale) {
        int directionality = Character.getDirectionality(locale.getDisplayName().charAt(0));
        return directionality == 1 || directionality == 2;
    }

    protected void initLayoutView(Context context) {
        LayoutInflater inflater = (LayoutInflater) context.getSystemService("layout_inflater");
        inflater.inflate(50528305, (ViewGroup) this, true);
    }

    private void initDateRange() {
        boolean useLocalNumber = false;
        if (!this.mCurrentLocale.getLanguage().equals("zh")) {
            useLocalNumber = true;
        }
        Calendar calendar = Calendar.getInstance(this.mCurrentLocale);
        calendar.set(5, 1);
        int month = useLocalNumber ? calendar.getActualMinimum(2) : 1;
        for (int i = 0; i < 12; i++) {
            if (useLocalNumber) {
                calendar.set(2, month);
                this.mMonthName[i] = calendar.getDisplayName(2, 1, this.mCurrentLocale);
            } else {
                this.mMonthName[i] = Integer.toString(month);
            }
            if (this.mMonthName[i] == null) {
                this.mMonthName[i] = Integer.toString(month);
                VLog.e(TAG, "get locale name for month " + month + " failed");
            }
            this.mMonthNameToNumber.put(this.mMonthName[i], Integer.toString(i));
            month++;
        }
    }

    private void initBBKDatePick(Context context, AttributeSet attrs, int defStyle) {
        initLayoutView(context);
        initBBKDatePickView();
        initDateRange();
        this.mDayPicker.setRange(1, this.mCurrentDate.getActualMaximum(5), this.showCount);
        this.mDayPicker.setOnSelectChangedListener(new ScrollNumberPicker.OnChangedListener() { // from class: com.vivo.common.widget.BBKDatePicker.1
            @Override // com.vivo.common.widget.ScrollNumberPicker.OnChangedListener
            public void onChanged(String oldVal, String newVal) {
                BBKDatePicker.this.updateBBKDate(oldVal, newVal, DateType.DAY);
            }
        });
        this.mMonthPicker.setRange(this.mMonthName, this.showCount);
        this.mMonthPicker.setOnSelectChangedListener(new ScrollNumberPicker.OnChangedListener() { // from class: com.vivo.common.widget.BBKDatePicker.2
            @Override // com.vivo.common.widget.ScrollNumberPicker.OnChangedListener
            public void onChanged(String oldVal, String newVal) {
                BBKDatePicker.this.updateBBKDate((String) BBKDatePicker.this.mMonthNameToNumber.get(oldVal), (String) BBKDatePicker.this.mMonthNameToNumber.get(newVal), DateType.MONTH);
            }
        });
        if (isThaiCalendar(context)) {
            this.mYearPicker.setRange(this.mStartYear + 543, this.mEndYear + 543, this.showCount);
        } else {
            this.mYearPicker.setRange(this.mStartYear, this.mEndYear, this.showCount);
        }
        this.mYearPicker.setOnSelectChangedListener(new ScrollNumberPicker.OnChangedListener() { // from class: com.vivo.common.widget.BBKDatePicker.3
            @Override // com.vivo.common.widget.ScrollNumberPicker.OnChangedListener
            public void onChanged(String oldVal, String newVal) {
                BBKDatePicker.this.updateBBKDate(oldVal, newVal, DateType.YEAR);
            }
        });
        if (this.mCurrentLocale.getLanguage().equals("zh")) {
            this.mDayPicker.setPickText(context.getString(51249562));
            this.mMonthPicker.setPickText(context.getString(51249566));
            this.mYearPicker.setPickText(context.getString(51249567));
        }
        this.mDayPicker.setUnitTextGap((int) (getContext().getResources().getDisplayMetrics().density * 5.0f));
        this.mMonthPicker.setUnitTextGap((int) (getContext().getResources().getDisplayMetrics().density * 4.0f));
        this.mYearPicker.setUnitTextGap((int) (getContext().getResources().getDisplayMetrics().density * 0.0f));
        this.mTempDate.clear();
        this.mTempDate.set(this.mStartYear, 0, 1);
        setMinDate(this.mTempDate.getTimeInMillis());
        this.mTempDate.clear();
        this.mTempDate.set(this.mEndYear, 11, 31);
        setMaxDate(this.mTempDate.getTimeInMillis());
        this.mCurrentDate.setTimeInMillis(System.currentTimeMillis());
        init(this.mCurrentDate.get(1), this.mCurrentDate.get(2), this.mCurrentDate.get(5), null);
    }

    public ScrollNumberPicker getDayPicker() {
        return this.mDayPicker;
    }

    public ScrollNumberPicker getMonthPicker() {
        return this.mMonthPicker;
    }

    public ScrollNumberPicker getYearPicker() {
        return this.mYearPicker;
    }

    public void setSelectedItemTextColor(int selectedItemColor) {
        this.mDayPicker.setSelectedItemTextColor(selectedItemColor);
        this.mMonthPicker.setSelectedItemTextColor(selectedItemColor);
        this.mYearPicker.setSelectedItemTextColor(selectedItemColor);
    }

    public int getVisibleItemCount() {
        return this.showCount;
    }

    public void setVisibleItemCount(int number) {
        this.showCount = number;
        if (this.mYearPicker != null) {
            this.mYearPicker.setVisibleItemCount(number);
        }
        if (this.mMonthPicker != null) {
            this.mMonthPicker.setVisibleItemCount(number);
        }
        if (this.mDayPicker != null) {
            this.mDayPicker.setVisibleItemCount(number);
        }
    }
}
