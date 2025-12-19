package android.preference;

import android.content.Context;
import android.content.res.TypedArray;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.widget.TextView;
import com.vivo.common.utils.FontSizeLimitUtils;
import com.vivo.internal.R;

/* loaded from: classes.dex */
public class VivoPreferenceImpl implements IVivoPreference {
    private Context mContext;
    private Preference mPreference;
    private CharSequence mSummaryEx;
    private TextView mSummaryExView;
    private int mSummaryExFontLevel = 7;
    private boolean needModifyEx = true;

    public VivoPreferenceImpl(Preference preference) {
        this.mPreference = preference;
    }

    public int initVivoPreferenceLayout(AttributeSet attrs, int layoutResId) {
        if (layoutResId != 50528439) {
            return layoutResId;
        }
        return 50528444;
    }

    public void initSummaryEx(Context context, AttributeSet attrs) {
        this.mContext = context;
        TypedArray ta = context.obtainStyledAttributes(attrs, R.styleable.Preference);
        this.mSummaryEx = ta.getText(0);
        ta.recycle();
    }

    public void setSummaryEx(CharSequence summaryEx) {
        if ((summaryEx == null && this.mSummaryEx != null) || (summaryEx != null && !summaryEx.equals(this.mSummaryEx))) {
            this.mSummaryEx = summaryEx;
            this.mPreference.notifyChanged();
        }
    }

    public CharSequence getSummaryEx() {
        return this.mSummaryEx;
    }

    public void bindSummaryExView(View view) {
        this.mSummaryExView = (TextView) view.findViewById(51183997);
        if (this.mSummaryExView != null) {
            CharSequence summaryEx = getSummaryEx();
            if (!TextUtils.isEmpty(summaryEx)) {
                this.mSummaryExView.setText(summaryEx);
                this.mSummaryExView.setVisibility(0);
                if (this.needModifyEx) {
                    FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, this.mSummaryExView, this.mSummaryExFontLevel);
                    this.needModifyEx = false;
                    return;
                }
                return;
            }
            this.mSummaryExView.setVisibility(8);
        }
    }

    public void setSummaryExFontLevel(int summaryFontLevel) {
        this.mSummaryExFontLevel = summaryFontLevel;
    }
}
