package com.vivo.app;

import android.R;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Resources;
import android.os.Bundle;
import android.text.format.Time;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import com.vivo.common.TabSelector;
import com.vivo.common.utils.VLog;
import com.vivo.common.widget.BBKVivoGeliDatePicker;
import com.vivo.common.widget.BBKVivoLunarDatePicker;
import com.vivo.common.widget.Lunar;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/* loaded from: classes.dex */
public class DatePickerDialog extends AlertDialog implements DialogInterface.OnClickListener {
    private static final String DAY = "day";
    private static final boolean DEBUG = true;
    private static final String LUNAR = "lunar";
    public static final int MAX_YEAR = 2050;
    public static final int MIN_YEAR = 1901;
    private static final String MONTH = "month";
    private static final String TAG = "DatePickerDialog";
    private static final String YEAR = "year";
    private Calendar mCalendar;
    private DateSetCallBack mCallBack;
    private Context mContext;
    private BBKVivoGeliDatePicker.OnDateChangedListener mDateChangedGeli;
    private BBKVivoLunarDatePicker.OnDateChangedListener mDateChangedLunar;
    private FrameLayout mExtendContent;
    private boolean mIsLunar;
    private Lunar mLunar;
    private Lunar.LunarDate mLunarDate;
    private BBKVivoLunarDatePicker mLunarDatePicker;
    private Time mMaxLunarDate;
    private int mMaxYear;
    private Time mMinLunarDate;
    private int mMinYear;
    private Resources mRes;
    private boolean mShowLunar;
    private BBKVivoGeliDatePicker mSolarDatePicker;
    private int mSolarDay;
    private int mSolarMonth;
    private int mSolarYear;
    private TabSelector mTabSelector;
    private DateFormat mTitleDateFormat;

    public interface DateSetCallBack {
        void onDateSet(int i, int i2, int i3, boolean z);
    }

    public DatePickerDialog(Context context, DateSetCallBack callBack, int year, int month, int day) {
        super(context);
        this.mMinYear = 1901;
        this.mMaxYear = 2050;
        this.mMinLunarDate = null;
        this.mMaxLunarDate = null;
        this.mLunarDate = null;
        this.mLunarDatePicker = null;
        this.mSolarDatePicker = null;
        this.mCallBack = null;
        this.mContext = null;
        this.mCalendar = null;
        this.mLunar = null;
        this.mRes = null;
        this.mTitleDateFormat = null;
        this.mExtendContent = null;
        this.mTabSelector = null;
        this.mIsLunar = false;
        this.mShowLunar = false;
        this.mDateChangedLunar = new BBKVivoLunarDatePicker.OnDateChangedListener() { // from class: com.vivo.app.DatePickerDialog.1
            @Override // com.vivo.common.widget.BBKVivoLunarDatePicker.OnDateChangedListener
            public void onDateChanged(BBKVivoLunarDatePicker view, String LunarDate, int WeekDay) {
                if (DatePickerDialog.this.mIsLunar) {
                    DatePickerDialog.this.updateDate(view.getLunarDate());
                }
            }
        };
        this.mDateChangedGeli = new BBKVivoGeliDatePicker.OnDateChangedListener() { // from class: com.vivo.app.DatePickerDialog.2
            @Override // com.vivo.common.widget.BBKVivoGeliDatePicker.OnDateChangedListener
            public void onDateChanged(BBKVivoGeliDatePicker view, int year2, int month2, int day2) {
                if (!DatePickerDialog.this.mIsLunar) {
                    DatePickerDialog.this.updateDate(year2, month2, day2);
                }
            }
        };
        this.mContext = context;
        this.mCallBack = callBack;
        this.mLunar = new Lunar(context);
        this.mRes = context.getResources();
        this.mTitleDateFormat = new SimpleDateFormat(BBKVivoGeliDatePicker.getDateFormat(context));
        this.mCalendar = Calendar.getInstance();
        setLunarDateRange();
        updateDate(year, month, day);
        initLayout();
        updateYearRange(1901, 2050);
        showLunar(false);
    }

    private void setLunarDateRange() {
        boolean leapMonth = Lunar.GetLunarLeapMonth(this.mMaxYear) > 0;
        int maxMonth = leapMonth ? 13 : 12;
        this.mMinLunarDate = Lunar.CalendarLundarToSolar(this.mMinYear, 1, 1);
        this.mMaxLunarDate = Lunar.CalendarLundarToSolar(this.mMaxYear, maxMonth, Lunar.GetLunarMonthDays(this.mMaxYear, maxMonth));
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialog, int which) {
        if (this.mCallBack == null) {
            return;
        }
        if (this.mIsLunar) {
            updateDate(this.mLunarDatePicker.getLunarDate());
            Time t = Lunar.CalendarLundarToSolar(this.mLunarDate.year, getLunarMonth(this.mLunarDate), this.mLunarDate.dayOfMonth);
            this.mCallBack.onDateSet(t.year, t.month, t.monthDay, this.mIsLunar);
            VLog.w(TAG, "Lunar's onClick overflow : Year = " + t.year + " Month = " + t.month + " Day = " + t.monthDay);
            return;
        }
        this.mCallBack.onDateSet(this.mSolarYear, this.mSolarMonth, this.mSolarDay, this.mIsLunar);
        VLog.w(TAG, "Solar's onClick overflow : Year = " + this.mSolarYear + " Month = " + this.mSolarMonth + " Day = " + this.mSolarDay);
    }

    private void setSolarDate(int year, int month, int day) {
        if (year > this.mMaxYear || year < this.mMinYear) {
            VLog.w(TAG, "setSolarDate overflow : Year=" + year + " Month=" + month + " Day=" + day + " [" + this.mMinYear + " " + this.mMaxYear + "]", new Throwable());
        }
        if (year > this.mMaxYear) {
            this.mSolarYear = this.mMaxYear;
            this.mSolarMonth = 11;
            this.mSolarDay = 31;
        } else if (year < this.mMinYear) {
            this.mSolarYear = this.mMinYear;
            this.mSolarMonth = 0;
            this.mSolarDay = 1;
        } else {
            this.mSolarYear = year;
            this.mSolarMonth = month;
            this.mSolarDay = day;
        }
    }

    private void setLunarDate(Lunar.LunarDate lunarDate) {
        if (lunarDate.year > this.mMaxYear || lunarDate.year < this.mMinYear) {
            VLog.w(TAG, "setLunarDate overflow : Year=" + lunarDate.year + " Month=" + lunarDate.monthOfYear + " Day=" + lunarDate.dayOfMonth + " [" + this.mMinYear + " " + this.mMaxYear + "]", new Throwable());
        }
        if (lunarDate.year > this.mMaxYear) {
            this.mLunarDate = this.mLunar.CalendarSolarToLundar(this.mMaxLunarDate.year, this.mMaxLunarDate.month, this.mMaxLunarDate.monthDay);
        } else if (lunarDate.year < this.mMinYear) {
            this.mLunarDate = this.mLunar.CalendarSolarToLundar(this.mMinLunarDate.year, this.mMinLunarDate.month, this.mMinLunarDate.monthDay);
        } else {
            this.mLunarDate = lunarDate;
        }
    }

    private int getLunarMonth(Lunar.LunarDate lunarDate) {
        return this.mLunarDate.monthOfYear <= 0 ? this.mLunarDate.LeapMonth : this.mLunarDate.monthOfYear;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateDate(Lunar.LunarDate lunarDate) {
        Time t = Lunar.CalendarLundarToSolar(lunarDate.year, getLunarMonth(lunarDate), lunarDate.dayOfMonth);
        setSolarDate(t.year, t.month, t.monthDay);
        setLunarDate(lunarDate);
        updateTitle(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateDate(int year, int month, int day) {
        this.mLunarDate = this.mLunar.CalendarSolarToLundar(year, month, day);
        if (this.mLunarDate == null) {
            VLog.w(TAG, "CalendarSolarToLunar overflow : Year=" + year + " Month=" + month + " Day=" + day, new Throwable());
            if (year <= this.mMinYear) {
                this.mLunarDate = this.mLunar.CalendarSolarToLundar(this.mMinLunarDate.year, this.mMinLunarDate.month, this.mMinLunarDate.monthDay);
            } else {
                this.mLunarDate = this.mLunar.CalendarSolarToLundar(this.mMaxLunarDate.year, this.mMaxLunarDate.month, this.mMaxLunarDate.monthDay);
            }
        } else {
            setLunarDate(this.mLunarDate);
        }
        setSolarDate(year, month, day);
        updateTitle(false);
    }

    public void updateDateSolarAndLunar(int year, int month, int day) {
        this.mLunarDate = this.mLunar.CalendarSolarToLundar(year, month, day);
        if (this.mLunarDate == null) {
            VLog.w(TAG, "updateDateSolarAndLunar overflow : Year = " + year + " Month = " + month + " Day = " + day, new Throwable());
            if (year <= this.mMinYear) {
                this.mLunarDate = this.mLunar.CalendarSolarToLundar(this.mMinLunarDate.year, this.mMinLunarDate.month, this.mMinLunarDate.monthDay);
            } else {
                this.mLunarDate = this.mLunar.CalendarSolarToLundar(this.mMaxLunarDate.year, this.mMaxLunarDate.month, this.mMaxLunarDate.monthDay);
            }
        } else {
            setLunarDate(this.mLunarDate);
        }
        setSolarDate(year, month, day);
        updateTitle(false);
        this.mLunarDatePicker.updateDateAndSpinners(this.mLunarDate.year, this.mLunarDate.monthOfYear, this.mLunarDate.dayOfMonth, this.mLunarDate.LeapMonth, AddorNotMonthValue(this.mLunarDate));
        this.mSolarDatePicker.updateDateAndSpinners(this.mSolarYear, this.mSolarMonth, this.mSolarDay);
    }

    private void updateTitle(boolean lunar) {
        String title;
        if (lunar) {
            title = this.mLunarDate.mDate;
        } else {
            this.mCalendar.set(1, this.mSolarYear);
            this.mCalendar.set(2, this.mSolarMonth);
            this.mCalendar.set(5, this.mSolarDay);
            title = this.mTitleDateFormat.format(this.mCalendar.getTime());
            if (BBKVivoGeliDatePicker.isThaiCalendar(getContext())) {
                title = title.replace(String.valueOf(this.mCalendar.get(1)), String.valueOf(this.mCalendar.get(1) + 543));
                if (Locale.getDefault().getLanguage().equals("th")) {
                    title = title.replace("ค.ศ.", "พ.ศ.");
                }
            }
        }
        setTitle(title);
    }

    private void initLayout() {
        setButton(-1, this.mContext.getText(51249245), this);
        setButton(-2, this.mContext.getText(R.string.cancel), (DialogInterface.OnClickListener) null);
        setIcon(0);
        LayoutInflater inflater = (LayoutInflater) this.mContext.getSystemService("layout_inflater");
        View view = inflater.inflate(50528336, (ViewGroup) null);
        setView(view);
        this.mExtendContent = (FrameLayout) view.findViewById(51183663);
        this.mLunarDatePicker = (BBKVivoLunarDatePicker) view.findViewById(51183650);
        this.mLunarDatePicker.init(this.mLunarDate, this.mDateChangedLunar, this.mLunar);
        this.mSolarDatePicker = (BBKVivoGeliDatePicker) view.findViewById(51183651);
        this.mSolarDatePicker.init(this.mSolarYear, this.mSolarMonth, this.mSolarDay, this.mDateChangedGeli);
        this.mTabSelector = (TabSelector) view.findViewById(51183999);
        this.mTabSelector.setTabString(0, this.mRes.getString(51249167));
        this.mTabSelector.setTabString(2, this.mRes.getString(51249168));
        this.mTabSelector.setTabOnClickListener(0, new View.OnClickListener() { // from class: com.vivo.app.DatePickerDialog.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DatePickerDialog.this.selectLunar(false);
            }
        });
        this.mTabSelector.setTabOnClickListener(2, new View.OnClickListener() { // from class: com.vivo.app.DatePickerDialog.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DatePickerDialog.this.selectLunar(true);
            }
        });
    }

    @Override // android.app.Dialog
    public Bundle onSaveInstanceState() {
        Bundle state = super.onSaveInstanceState();
        state.putInt(YEAR, this.mSolarYear);
        state.putInt(MONTH, this.mSolarMonth);
        state.putInt(DAY, this.mSolarDay);
        state.putInt(LUNAR, !this.mIsLunar ? 0 : 1);
        return state;
    }

    @Override // android.app.Dialog
    public void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        this.mSolarYear = savedInstanceState.getInt(YEAR);
        this.mSolarMonth = savedInstanceState.getInt(MONTH);
        this.mSolarDay = savedInstanceState.getInt(DAY);
        this.mIsLunar = savedInstanceState.getInt(LUNAR) == 1;
        updateDate(this.mSolarYear, this.mSolarMonth, this.mSolarDay);
        if (this.mIsLunar) {
            this.mLunarDatePicker.init(this.mLunarDate, this.mDateChangedLunar, this.mLunar);
        } else {
            this.mSolarDatePicker.init(this.mSolarYear, this.mSolarMonth, this.mSolarDay, this.mDateChangedGeli);
        }
    }

    @Override // android.app.Dialog
    public void show() {
        super.show();
        getButton(-1).setBackgroundResource(50464627);
        getButton(-1).setTextColor(getContext().getColorStateList(50856160));
        getButton(-1).getPaint().setFontVariationSettings("'wght' 700");
        getButton(-2).setTextColor(getContext().getColorStateList(50856163));
        getButton(-2).getPaint().setFontVariationSettings("'wght' 600");
    }

    public void updateYearRange(int start, int end) {
        if (start < 1901 || end > 2050 || start >= end - 1) {
            VLog.w(TAG, "updateYearRange invalidate Range : [" + start + " " + end + "]");
            return;
        }
        this.mMinYear = start;
        this.mMaxYear = end;
        setLunarDateRange();
        setSolarDate(this.mSolarYear, this.mSolarMonth, this.mSolarDay);
        setLunarDate(this.mLunarDate);
        this.mSolarDatePicker.updateYearRange(start, end);
        this.mLunarDatePicker.updateYearRange(start, end);
        if (this.mIsLunar) {
            this.mLunarDatePicker.updateDateAndSpinners(this.mLunarDate.year, this.mLunarDate.monthOfYear, this.mLunarDate.dayOfMonth, this.mLunarDate.LeapMonth, AddorNotMonthValue(this.mLunarDate));
        } else {
            this.mSolarDatePicker.updateDateAndSpinners(this.mSolarYear, this.mSolarMonth, this.mSolarDay);
        }
    }

    public void setBottomContentView(View view) {
        if (this.mExtendContent != null) {
            this.mExtendContent.addView(view);
        }
    }

    public void showLunar(boolean value) {
        this.mShowLunar = value;
        if (this.mShowLunar) {
            this.mTabSelector.setVisibility(0);
            return;
        }
        this.mTabSelector.setVisibility(8);
        this.mSolarDatePicker.setVisibility(0);
        this.mLunarDatePicker.setVisibility(8);
    }

    public void selectLunar(boolean value) {
        if (!this.mShowLunar || this.mIsLunar == value) {
            VLog.w(TAG, "selectLunar ignore because lunar is disabled or no changes occured");
            return;
        }
        this.mIsLunar = value;
        if (this.mIsLunar) {
            this.mTabSelector.setSelectorTab(2);
            this.mSolarDatePicker.setVisibility(8);
            this.mLunarDatePicker.setVisibility(0);
            this.mLunarDatePicker.updateDateAndSpinners(this.mLunarDate.year, this.mLunarDate.monthOfYear, this.mLunarDate.dayOfMonth, this.mLunarDate.LeapMonth, AddorNotMonthValue(this.mLunarDate));
            updateTitle(true);
            return;
        }
        this.mTabSelector.setSelectorTab(0);
        this.mSolarDatePicker.setVisibility(0);
        this.mLunarDatePicker.setVisibility(4);
        this.mSolarDatePicker.updateDateAndSpinners(this.mSolarYear, this.mSolarMonth, this.mSolarDay);
        updateTitle(false);
    }

    private boolean AddorNotMonthValue(Lunar.LunarDate lunarDate) {
        if (lunarDate.LeapMonth != 0) {
            Time solarTime = Lunar.CalendarLundarToSolar(lunarDate.year, lunarDate.LeapMonth + 2, 1);
            Time LastDayTime = new Time();
            LastDayTime.set(31, 11, lunarDate.year);
            Time NowTime = new Time();
            NowTime.set(this.mSolarDay, this.mSolarMonth, this.mSolarYear);
            long NowDateTime = NowTime.normalize(false);
            if (NowDateTime <= LastDayTime.normalize(false) && NowDateTime >= solarTime.normalize(false)) {
                return true;
            }
        }
        return false;
    }
}
