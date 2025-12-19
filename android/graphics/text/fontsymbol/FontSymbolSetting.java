package android.graphics.text.fontsymbol;

import android.content.Context;
import android.widget.IFontSymbol;

/* loaded from: classes.dex */
public class FontSymbolSetting implements IFontSymbol {
    private static volatile FontSymbolSetting instance;

    private FontSymbolSetting() {
    }

    public static FontSymbolSetting getInstance() {
        if (instance == null) {
            synchronized (FontSymbolSetting.class) {
                if (instance == null) {
                    instance = new FontSymbolSetting();
                }
            }
        }
        return instance;
    }

    public void updateSymbolEngineSwitch(Context context) {
        SymbolDrawDelegate.updateSymbolEngineSwitch(context);
    }
}
