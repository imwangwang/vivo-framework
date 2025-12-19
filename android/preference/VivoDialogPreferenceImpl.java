package android.preference;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.FtDeviceInfo;
import android.view.WindowManager;
import vivo.util.VivoThemeUtil;

/* loaded from: classes.dex */
public class VivoDialogPreferenceImpl implements IVivoDialogPreference {
    boolean isEditTextPreferenceStyle;
    boolean isSlideStyle;
    boolean isVigourTheme;
    private DialogPreference mDialogPreference;
    private Context mcontext;
    private boolean isVivoRomStyle = true;
    private boolean isTablet = "tablet".equals(FtDeviceInfo.getDeviceType());

    public VivoDialogPreferenceImpl(DialogPreference dialogPreference, Context context) {
        this.mDialogPreference = dialogPreference;
        this.isVigourTheme = VivoThemeUtil.isVigourTheme(context);
        this.isSlideStyle = dialogPreference instanceof ListPreference;
        this.isEditTextPreferenceStyle = dialogPreference instanceof EditTextPreference;
        this.mcontext = context;
    }

    public AlertDialog.Builder createVigourAlertDialog(CharSequence mDialogTitle, Drawable mDialogIcon, CharSequence mPositiveButtonText, CharSequence mNegativeButtonText) {
        AlertDialog.Builder mBuilder;
        if (this.isVivoRomStyle) {
            if (this.isVigourTheme && this.isEditTextPreferenceStyle) {
                mBuilder = new AlertDialog.Builder(this.mcontext, 51314940);
            } else if (this.isVigourTheme && this.isSlideStyle) {
                mBuilder = new AlertDialog.Builder(this.mcontext, VivoThemeUtil.getSystemThemeStyle(VivoThemeUtil.ThemeType.DIALOG_SLIDE));
            } else {
                mBuilder = new AlertDialog.Builder(this.mcontext);
            }
            mBuilder.setTitle(mDialogTitle).setIcon(mDialogIcon).setPositiveButton(mPositiveButtonText, this.mDialogPreference).setNegativeButton(mNegativeButtonText, this.mDialogPreference);
            return mBuilder;
        }
        AlertDialog.Builder mBuilder2 = new AlertDialog.Builder(this.mcontext).setTitle(mDialogTitle).setIcon(mDialogIcon).setPositiveButton(mPositiveButtonText, this.mDialogPreference).setNegativeButton(mNegativeButtonText, this.mDialogPreference);
        return mBuilder2;
    }

    public void setDialogStyle(Dialog dialog) {
        if (this.isVivoRomStyle && this.isVigourTheme && this.isSlideStyle) {
            WindowManager.LayoutParams lp = dialog.getWindow().getAttributes();
            if (this.isTablet) {
                lp.gravity = 17;
            } else {
                lp.gravity = 80;
            }
            lp.width = -1;
            lp.height = -2;
            dialog.getWindow().setAttributes(lp);
            dialog.setCanceledOnTouchOutside(true);
        }
    }

    public void setButtonStyle(AlertDialog dialog) {
        if (this.isVivoRomStyle && this.isVigourTheme && this.isEditTextPreferenceStyle) {
            dialog.getButton(-1).setBackgroundResource(50464627);
            dialog.getButton(-1).setTextColor(this.mcontext.getColorStateList(50856160));
            dialog.getButton(-1).getPaint().setFontVariationSettings("'wght' 700");
            dialog.getButton(-2).setTextColor(this.mcontext.getColorStateList(50856163));
            dialog.getButton(-2).getPaint().setFontVariationSettings("'wght' 600");
        }
    }

    public void onDialogShow(Dialog mDialog) {
        if (this.isVivoRomStyle && this.isVigourTheme && this.isEditTextPreferenceStyle && mDialog != null) {
            mDialog.setCanceledOnTouchOutside(true);
        }
    }
}
