package com.vivo.common.widget;

import android.content.Context;
import android.util.AttributeSet;

@Deprecated
/* loaded from: classes.dex */
public class LunarScrollNumberPicker extends ScrollNumberPicker {
    private final boolean DEBUG;
    private final String TAG;
    private OnChangedListener mListener;

    public interface OnChangedListener {
        void onChanged(int i);
    }

    public LunarScrollNumberPicker(Context context) {
        super(context);
        this.TAG = "LunarScrollNumberPicker";
        this.DEBUG = false;
        this.mListener = null;
    }

    public LunarScrollNumberPicker(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.TAG = "LunarScrollNumberPicker";
        this.DEBUG = false;
        this.mListener = null;
    }

    public LunarScrollNumberPicker(Context context, AttributeSet attrs, int defAttr) {
        super(context, attrs, defAttr);
        this.TAG = "LunarScrollNumberPicker";
        this.DEBUG = false;
        this.mListener = null;
    }

    public void setRange(String[] list, int maxLines, int monthdays) {
        if (list == null || monthdays <= 0) {
            return;
        }
        String[] newList = new String[monthdays];
        for (int i = 0; i < monthdays; i++) {
            newList[i] = list[i];
        }
        setRange(newList, maxLines);
    }

    public void setOnSelectChangedListener(OnChangedListener listener) {
        this.mListener = listener;
    }

    @Override // com.vivo.common.widget.ScrollNumberPicker
    protected void onSelectChanged(int desPos, String curStr, String selectItem) {
        if (this.mListener != null) {
            this.mListener.onChanged(desPos);
        }
    }
}
