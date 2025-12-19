package com.vivo.common.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import com.vivo.common.widget.BBKDatePicker;

/* loaded from: classes.dex */
public class BBKVivoGeliDatePicker extends BBKDatePicker {
    private OnDateChangedListener mDateChangedListener;

    public interface OnDateChangedListener {
        void onDateChanged(BBKVivoGeliDatePicker bBKVivoGeliDatePicker, int i, int i2, int i3);
    }

    public BBKVivoGeliDatePicker(Context context) {
        this(context, null);
    }

    public BBKVivoGeliDatePicker(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public BBKVivoGeliDatePicker(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.mDateChangedListener = null;
    }

    public void init(int year, int monthOfYear, int dayOfMonth, OnDateChangedListener onDateChangedListener) {
        this.mDateChangedListener = onDateChangedListener;
        super.init(year, monthOfYear, dayOfMonth, new BBKDatePicker.OnDateChangedListener() { // from class: com.vivo.common.widget.BBKVivoGeliDatePicker.1
            @Override // com.vivo.common.widget.BBKDatePicker.OnDateChangedListener
            public void onDateChanged(BBKDatePicker view, int year2, int monthOfYear2, int dayOfMonth2) {
                if (BBKVivoGeliDatePicker.this.mDateChangedListener != null) {
                    BBKVivoGeliDatePicker.this.mDateChangedListener.onDateChanged(BBKVivoGeliDatePicker.this, year2, monthOfYear2, dayOfMonth2);
                }
            }
        });
    }

    @Override // com.vivo.common.widget.BBKDatePicker
    protected void initLayoutView(Context context) {
        LayoutInflater inflater = (LayoutInflater) context.getSystemService("layout_inflater");
        inflater.inflate(50528321, (ViewGroup) this, true);
    }

    @Override // com.vivo.common.widget.BBKDatePicker
    public GeliScrollNumberPicker getDayPicker() {
        return toGeliScrollNumberPicker(super.getDayPicker());
    }

    @Override // com.vivo.common.widget.BBKDatePicker
    public GeliScrollNumberPicker getMonthPicker() {
        return toGeliScrollNumberPicker(super.getMonthPicker());
    }

    @Override // com.vivo.common.widget.BBKDatePicker
    public GeliScrollNumberPicker getYearPicker() {
        return toGeliScrollNumberPicker(super.getYearPicker());
    }

    private GeliScrollNumberPicker toGeliScrollNumberPicker(ScrollNumberPicker picker) {
        if (picker instanceof GeliScrollNumberPicker) {
            return (GeliScrollNumberPicker) picker;
        }
        throw new IllegalArgumentException("Can't translate to GeliScrollNumberPicker : " + (picker == null ? "null" : picker));
    }
}
