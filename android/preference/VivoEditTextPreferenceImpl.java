package android.preference;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import com.vivo.common.widget.VivoEditTextLayout;
import vivo.util.VivoThemeUtil;

/* loaded from: classes.dex */
public class VivoEditTextPreferenceImpl implements IVivoEditTextPreference {
    private static final boolean isRom13 = true;
    private boolean isVivoRomStyle = true;
    private Context mContext;

    public VivoEditTextPreferenceImpl(Context context) {
        this.mContext = context;
    }

    public EditText createEditText(Context context, AttributeSet attrs, int defStyleAttr) {
        if (this.isVivoRomStyle && VivoThemeUtil.isVigourTheme(this.mContext)) {
            EditText mEditText = createVigourEditText(context, attrs, defStyleAttr);
            return mEditText;
        }
        EditText mEditText2 = new EditText(context, attrs);
        return mEditText2;
    }

    private EditText createVigourEditText(Context context, AttributeSet attr, int defStyleAttr) {
        LinearLayout editContentLayout = new VivoEditTextLayout(context, attr, defStyleAttr);
        EditText edit = ((VivoEditTextLayout) editContentLayout).getEditTextView();
        return edit;
    }

    private EditText createVigourEditText(Context context) {
        EditText editText = (EditText) LayoutInflater.from(context).inflate(50528282, (ViewGroup) null);
        return editText;
    }
}
