package android.widget;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Outline;
import android.graphics.PorterDuff;
import android.provider.Settings;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewOutlineProvider;
import com.vivo.framework.themeicon.ThemeIconManager;

/* loaded from: classes.dex */
public final class VivoRoundScrollView extends ScrollView {
    private Context mContext;
    private int mCornerRadius;
    private int mFillletLevel;
    private ThemeIconManager mThemeIconManager;

    public VivoRoundScrollView(Context context) {
        this(context, null);
    }

    public VivoRoundScrollView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public VivoRoundScrollView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.mFillletLevel = -1;
        this.mContext = context;
        setSpringEffect(true);
        this.mThemeIconManager = ThemeIconManager.getInstance();
        initCornerRadius();
        initRectRound();
        setBackgroudSystemColor();
    }

    private void initCornerRadius() {
        if (this.mThemeIconManager != null) {
            this.mFillletLevel = this.mThemeIconManager.getSystemFilletLevel();
        }
        switch (this.mFillletLevel) {
            case 0:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118518);
                break;
            case 1:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118519);
                break;
            case 2:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118520);
                break;
            case 3:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118521);
                break;
            default:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118517);
                break;
        }
    }

    private void initRectRound() {
        setOutlineProvider(new ViewOutlineProvider() { // from class: android.widget.VivoRoundScrollView.1
            @Override // android.view.ViewOutlineProvider
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), VivoRoundScrollView.this.mCornerRadius);
            }
        });
        setClipToOutline(true);
    }

    private void setBackgroudSystemColor() {
        int[] colorWheel;
        if (IVigourTierConfig.S_FOS && this.mThemeIconManager != null && this.mThemeIconManager.isEnableSystemColorMode() && (colorWheel = this.mThemeIconManager.getSystemColorWheelIntArray()) != null && !isFosNightMode(getContext())) {
            setBackgroundTintList(ColorStateList.valueOf(colorWheel[14]));
            setBackgroundTintMode(PorterDuff.Mode.MULTIPLY);
        }
    }

    private static boolean isVosNightMode(Context context) {
        boolean nightmode = Settings.System.getInt(context.getContentResolver(), "vos_nightmode_state", 0) == 1;
        return nightmode;
    }

    private static boolean isFosNightMode(Context context) {
        boolean nightmode = Settings.System.getInt(context.getContentResolver(), "vivo_nightmode_used", 0) == 1;
        return nightmode;
    }
}
