package android.app;

import android.content.Context;
import vivo.util.VivoThemeUtil;

/* loaded from: classes.dex */
public class VivoAlertDialogBuilderImpl implements IVivoAlertDialogBuilder {
    public boolean isVigourTheme(Context context) {
        return VivoThemeUtil.isVigourTheme(context);
    }
}
