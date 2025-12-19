package com.vivo.common.widget;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.format.Time;
import android.util.AttributeSet;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import com.vivo.common.widget.Lunar;
import com.vivo.common.widget.LunarScrollNumberPicker;
import java.util.Arrays;
import java.util.Locale;

/* loaded from: classes.dex */
public class BBKVivoLunarDatePicker extends FrameLayout {
    private static final boolean DEFAULT_ENABLED_STATE = true;
    public static final int MAX_YEAR = 2050;
    public static final int MIN_YEAR = 1901;
    private int OldDay;
    private int OldMonth;
    private int OldYear;
    private final String TAG;
    public String[] iLunarMonth;
    private LunarScrollNumberPicker mBBKDayPicker;
    private LunarScrollNumberPicker mBBKMonthPicker;
    private LunarScrollNumberPicker mBBKYearPicker;
    private int mCurrentDay;
    private int mCurrentMonth;
    private int mCurrentYear;
    private int mEndYear;
    private boolean mIsEnabled;
    private String mLeapMonth;
    private Lunar mLunar;
    private String[] mLunarMonth;
    private String mMonth;
    private OnDateChangedListener mOnDateChangedListener;
    private Resources mRes;
    private int mStartYear;
    private String mYear;

    public interface OnDateChangedListener {
        void onDateChanged(BBKVivoLunarDatePicker bBKVivoLunarDatePicker, String str, int i);
    }

    public BBKVivoLunarDatePicker(Context context) {
        this(context, null);
    }

    public BBKVivoLunarDatePicker(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public BBKVivoLunarDatePicker(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.OldYear = 0;
        this.OldMonth = 0;
        this.OldDay = 0;
        this.mStartYear = 1901;
        this.mEndYear = 2050;
        this.TAG = "BBKVivoLunarDatePicker";
        this.mIsEnabled = true;
        this.mCurrentYear = 1901;
        this.mCurrentMonth = 1;
        this.mCurrentDay = 1;
        this.mLunar = null;
        this.mRes = null;
        this.mYear = null;
        this.mMonth = null;
        this.mLeapMonth = null;
        this.mLunarMonth = null;
        this.iLunarMonth = null;
        this.mRes = context.getResources();
        initResourcesForChina(context);
        initBBKDatePick(context, attrs, defStyle);
    }

    private void initResourcesForChina(Context context) {
        Configuration config = this.mRes.getConfiguration();
        Locale originLocale = config.locale;
        config.locale = Locale.CHINA;
        this.mRes.updateConfiguration(config, this.mRes.getDisplayMetrics());
        this.mYear = this.mRes.getString(51249567);
        this.mMonth = this.mRes.getString(51249566);
        this.mLeapMonth = this.mRes.getString(51249564);
        this.mLunarMonth = this.mRes.getStringArray(50725040);
        config.locale = originLocale;
        this.mRes.updateConfiguration(config, this.mRes.getDisplayMetrics());
    }

    @Override // android.view.View
    public void setEnabled(boolean enabled) {
        if (this.mIsEnabled == enabled) {
            return;
        }
        super.setEnabled(enabled);
        this.mIsEnabled = enabled;
    }

    @Override // android.view.View
    public boolean isEnabled() {
        return this.mIsEnabled;
    }

    public void updateDate(Lunar.LunarDate lunarDate) {
        if (!isNewDate(lunarDate.year, lunarDate.monthOfYear, lunarDate.dayOfMonth)) {
            notifyDateChanged();
            return;
        }
        setDate(lunarDate.year, lunarDate.monthOfYear, lunarDate.dayOfMonth);
        updateSpinners();
        notifyDateChanged();
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchRestoreInstanceState(SparseArray<Parcelable> container) {
        dispatchThawSelfOnly(container);
    }

    @Override // android.view.View
    protected Parcelable onSaveInstanceState() {
        Parcelable superState = super.onSaveInstanceState();
        return new SavedState(superState, this.mCurrentYear, this.mCurrentMonth, this.mCurrentDay);
    }

    @Override // android.view.View
    protected void onRestoreInstanceState(Parcelable state) {
        SavedState ss = (SavedState) state;
        super.onRestoreInstanceState(ss.getSuperState());
        setDate(ss.mYear, ss.mMonth, ss.mDay);
        updateSpinners();
    }

    public void init(Lunar.LunarDate lunarDate, OnDateChangedListener onDateChangedListener, Lunar lunar) {
        this.mLunar = lunar;
        String[] LunarYear = this.mLunar.getChineseLunarYear(this.mStartYear, this.mEndYear);
        this.mBBKYearPicker.setRange(LunarYear, 5, (this.mEndYear - this.mStartYear) + 1);
        setDate(lunarDate.year, lunarDate.monthOfYear, lunarDate.dayOfMonth);
        updateSpinners();
        this.mOnDateChangedListener = onDateChangedListener;
    }

    private boolean isNewDate(int year, int month, int dayOfMonth) {
        return (this.mCurrentYear == year && this.mCurrentMonth == dayOfMonth && this.mCurrentDay == month) ? false : true;
    }

    private void setDate(int year, int month, int dayOfMonth) {
        String mCurrntMonthName = null;
        if (this.iLunarMonth != null) {
            mCurrntMonthName = this.iLunarMonth[this.mCurrentMonth - 1];
        }
        this.iLunarMonth = null;
        this.iLunarMonth = (String[]) Arrays.copyOf(this.mLunarMonth, this.mLunarMonth.length);
        int LeapMonth = Lunar.GetLunarLeapMonth(year);
        if (month == 0) {
            month = LeapMonth + 1;
        }
        this.mCurrentYear = year;
        this.mCurrentMonth = month;
        this.mCurrentDay = dayOfMonth;
        if (this.mCurrentYear > 2050) {
            this.mCurrentYear = 2050;
            this.mCurrentMonth = 12;
            this.mCurrentDay = 31;
        } else if (this.mCurrentYear < 1901) {
            this.mCurrentYear = 1901;
            this.mCurrentMonth = 1;
            this.mCurrentDay = 1;
        }
        if (LeapMonth != 0) {
            for (int i = 12; i >= LeapMonth; i--) {
                if (i > LeapMonth) {
                    this.iLunarMonth[i] = this.iLunarMonth[i - 1];
                } else {
                    this.iLunarMonth[i] = this.mLeapMonth + this.iLunarMonth[LeapMonth - 1];
                }
            }
            this.mBBKMonthPicker.setRange(this.iLunarMonth, 3, 13);
        } else {
            this.mBBKMonthPicker.setRange(this.iLunarMonth, 3, 12);
        }
        if (this.OldYear > 1900 && year != this.OldYear) {
            int OldLeapMonth = Lunar.GetLunarLeapMonth(this.OldYear);
            if (OldLeapMonth == 0 && LeapMonth != 0) {
                if (this.OldMonth == month && month > LeapMonth) {
                    month++;
                }
                if (month > 13) {
                    month = 13;
                }
            } else if (OldLeapMonth != 0 && LeapMonth == 0) {
                if (this.OldMonth == month && month > OldLeapMonth) {
                    month--;
                }
                if (month < 0) {
                    month = 1;
                }
            }
        }
        if (LeapMonth == 0 && month > 12) {
            month = 12;
        }
        int monthdays = Lunar.GetLunarMonthDays(year, month);
        if (this.mCurrentDay > monthdays) {
            this.mCurrentDay--;
        }
        this.mBBKDayPicker.setRange(this.mLunar.iLunarDay, 3, monthdays);
        for (int i2 = 0; i2 < this.iLunarMonth.length; i2++) {
            if (mCurrntMonthName != null && mCurrntMonthName.equals(this.iLunarMonth[i2])) {
                this.mCurrentMonth = i2 + 1;
                return;
            }
        }
    }

    public void updateDateAndSpinners(int LunarYear, int LunarMonth, int LunarDay, int LunarLeapMonth, boolean AddMonth) {
        if (isNewDate(LunarYear, LunarMonth, LunarDay)) {
            if (AddMonth) {
                LunarMonth++;
            }
            if (LunarMonth == 0) {
                LunarMonth = LunarLeapMonth + 1;
            }
            int LeapMonth = Lunar.GetLunarLeapMonth(LunarYear);
            this.mCurrentYear = LunarYear;
            this.mCurrentMonth = LunarMonth;
            this.mCurrentDay = LunarDay;
            this.iLunarMonth = null;
            this.iLunarMonth = (String[]) Arrays.copyOf(this.mLunarMonth, this.mLunarMonth.length);
            if (this.mCurrentYear > 2050) {
                this.mCurrentYear = 2050;
                this.mCurrentMonth = 12;
                this.mCurrentDay = 31;
            } else if (this.mCurrentYear < 1901) {
                this.mCurrentYear = 1901;
                this.mCurrentMonth = 1;
                this.mCurrentDay = 1;
            }
            if (LeapMonth == 0) {
                this.mBBKMonthPicker.setRange(this.iLunarMonth, 3, 12);
            } else {
                for (int i = 12; i >= LeapMonth; i--) {
                    if (i > LeapMonth) {
                        this.iLunarMonth[i] = this.iLunarMonth[i - 1];
                    } else {
                        this.iLunarMonth[i] = this.mLeapMonth + this.iLunarMonth[LeapMonth - 1];
                    }
                }
                this.mBBKMonthPicker.setRange(this.iLunarMonth, 3, 13);
            }
            int monthdays = Lunar.GetLunarMonthDays(LunarYear, LunarMonth);
            if (this.mCurrentDay > monthdays) {
                this.mCurrentDay--;
            }
            this.mBBKDayPicker.setRange(this.mLunar.iLunarDay, 3, monthdays);
            this.OldYear = this.mCurrentYear;
            this.OldMonth = this.mCurrentMonth;
            this.OldDay = this.mCurrentDay;
            updateSpinners();
        }
    }

    private void updateSpinners() {
        Lunar.GetLunarLeapMonth(this.mCurrentYear);
        this.mBBKDayPicker.setScrollItemPositionByRange(this.mLunar.iLunarDay[this.mCurrentDay - 1]);
        this.mBBKYearPicker.setScrollItemPositionByRange(this.mLunar.getChineseLunarYear(this.mCurrentYear));
        this.mBBKMonthPicker.setScrollItemPositionByRange(this.iLunarMonth[this.mCurrentMonth - 1]);
    }

    private void notifyDateChanged() {
        if (this.mOnDateChangedListener != null) {
            Time GeliDate = getsolarDate();
            this.mOnDateChangedListener.onDateChanged(this, getLunarDate().mDate, GeliDate.weekDay);
        }
    }

    private static class SavedState extends View.BaseSavedState {
        public static final Parcelable.Creator<SavedState> CREATOR = new Parcelable.Creator<SavedState>() { // from class: com.vivo.common.widget.BBKVivoLunarDatePicker.SavedState.1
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
        if (start < 1901 || end > 2050 || start >= end) {
            return;
        }
        this.mStartYear = start;
        this.mEndYear = end;
        String[] LunarYear = this.mLunar.getChineseLunarYear(start, end);
        this.mBBKYearPicker.setRange(LunarYear, 3, (end - start) + 1);
        this.mBBKYearPicker.setScrollItemPositionByRange(this.mLunar.getChineseLunarYear(this.mCurrentYear));
    }

    public void setYearDisableRange(int start, int end) {
        this.mBBKYearPicker.setDisableRang(start, end);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateBBKDate(int id, int cur) {
        if (cur == 0) {
            this.mCurrentDay = id;
        } else if (cur == 1) {
            this.mCurrentMonth = id;
        } else if (cur == 2) {
            this.mCurrentYear = this.mStartYear + id;
        }
        setDate(this.mCurrentYear, this.mCurrentMonth, this.mCurrentDay);
        this.OldYear = this.mCurrentYear;
        this.OldMonth = this.mCurrentMonth;
        this.OldDay = this.mCurrentDay;
        updateSpinners();
        notifyDateChanged();
    }

    private void initBBKDatePick(Context context, AttributeSet attrs, int defStyle) {
        LayoutInflater inflater = (LayoutInflater) context.getSystemService("layout_inflater");
        inflater.inflate(50528335, (ViewGroup) this, true);
        float f = getContext().getResources().getDisplayMetrics().density;
        this.mBBKDayPicker = (LunarScrollNumberPicker) findViewById(51183641);
        this.mBBKDayPicker.setOnSelectChangedListener(new LunarScrollNumberPicker.OnChangedListener() { // from class: com.vivo.common.widget.BBKVivoLunarDatePicker.1
            @Override // com.vivo.common.widget.LunarScrollNumberPicker.OnChangedListener
            public void onChanged(int id) {
                BBKVivoLunarDatePicker.this.updateBBKDate(id + 1, 0);
            }
        });
        this.mBBKMonthPicker = (LunarScrollNumberPicker) findViewById(51183645);
        this.mBBKMonthPicker.setOnSelectChangedListener(new LunarScrollNumberPicker.OnChangedListener() { // from class: com.vivo.common.widget.BBKVivoLunarDatePicker.2
            @Override // com.vivo.common.widget.LunarScrollNumberPicker.OnChangedListener
            public void onChanged(int id) {
                BBKVivoLunarDatePicker.this.updateBBKDate(id + 1, 1);
            }
        });
        this.mBBKYearPicker = (LunarScrollNumberPicker) findViewById(51183649);
        this.mBBKYearPicker.setOnSelectChangedListener(new LunarScrollNumberPicker.OnChangedListener() { // from class: com.vivo.common.widget.BBKVivoLunarDatePicker.3
            @Override // com.vivo.common.widget.LunarScrollNumberPicker.OnChangedListener
            public void onChanged(int id) {
                BBKVivoLunarDatePicker.this.updateBBKDate(id, 2);
            }
        });
        this.mBBKYearPicker.setVibrateNumber(101);
        this.mBBKMonthPicker.setVibrateNumber(102);
        this.mBBKDayPicker.setVibrateNumber(103);
        if (BBKDatePicker.isRtlLanguage()) {
            this.mBBKDayPicker.setItemAlign(2);
            this.mBBKMonthPicker.setItemAlign(0);
            this.mBBKYearPicker.setItemAlign(1);
        } else {
            this.mBBKYearPicker.setItemAlign(2);
            this.mBBKMonthPicker.setItemAlign(0);
            this.mBBKDayPicker.setItemAlign(1);
        }
    }

    public Lunar.LunarDate getLunarDate() {
        return this.mLunar.getLunarDate(this.mCurrentYear, this.mCurrentMonth, this.mCurrentDay, Lunar.GetLunarLeapMonth(this.mCurrentYear), this.mLunar.getChineseLunarYear(this.mCurrentYear) + this.mYear + this.iLunarMonth[this.mCurrentMonth - 1] + this.mMonth + this.mLunar.iLunarDay[this.mCurrentDay - 1]);
    }

    public Time getsolarDate() {
        return Lunar.CalendarLundarToSolar(this.mCurrentYear, this.mCurrentMonth, this.mCurrentDay);
    }

    public LunarScrollNumberPicker getDayPicker() {
        return this.mBBKDayPicker;
    }

    public LunarScrollNumberPicker getMonthPicker() {
        return this.mBBKMonthPicker;
    }

    public LunarScrollNumberPicker getYearPicker() {
        return this.mBBKYearPicker;
    }

    public void setSelectedItemTextColor(int selectedItemColor) {
        this.mBBKDayPicker.setSelectedItemTextColor(selectedItemColor);
        this.mBBKMonthPicker.setSelectedItemTextColor(selectedItemColor);
        this.mBBKYearPicker.setSelectedItemTextColor(selectedItemColor);
    }
}
