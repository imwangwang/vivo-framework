package vivo.app.clipboard;

import android.R;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.provider.Settings;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.Checkable;
import android.widget.FrameLayout;
import android.widget.IVigourTierConfig;
import android.widget.TextView;
import com.vivo.common.utils.G2CornerUtil;
import com.vivo.framework.themeicon.ThemeIconManager;

/* loaded from: classes.dex */
public class ClipboardItemLayout extends FrameLayout implements Checkable {
    private static final int[] CHECKED_STATE_SET = {R.attr.state_checked};
    private boolean isSupClipboard;
    private boolean mChecked;
    private Context mContext;
    private int mCornerRadius;
    private int mFillletLevel;
    private Paint mPaint;
    private TextView mTextView;
    private ThemeIconManager mThemeIconManager;

    public ClipboardItemLayout(Context context) {
        this(context, null);
    }

    public ClipboardItemLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ClipboardItemLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.mPaint = new Paint(1);
        this.mFillletLevel = -1;
        this.mCornerRadius = 0;
        this.isSupClipboard = IVigourTierConfig.SUPER_CLIPBOARD;
        this.mContext = context;
        if (IVigourTierConfig.CLIPBOARD_VOS_2_1) {
            setPopupBackgroundViewRadius(this, context.getResources().getDimension(51118183));
        }
        this.mThemeIconManager = ThemeIconManager.getInstance();
        initCornerRadius();
        if (this.isSupClipboard) {
            setPopupBackgroundViewRadius(this, this.mCornerRadius);
        }
    }

    @Override // android.widget.Checkable
    public void setChecked(boolean checked) {
        if (checked != this.mChecked) {
            this.mChecked = checked;
            refreshDrawableState();
        }
    }

    @Override // android.widget.Checkable
    public boolean isChecked() {
        return this.mChecked;
    }

    @Override // android.widget.Checkable
    public void toggle() {
        setChecked(!this.mChecked);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected int[] onCreateDrawableState(int extraSpace) {
        int[] drawableState = super.onCreateDrawableState(extraSpace + 1);
        if (this.isSupClipboard) {
            boolean statePressed = false;
            boolean stateEnabled = false;
            for (int state : drawableState) {
                if (state == 16842910) {
                    stateEnabled = true;
                } else if (state == 16842919) {
                    statePressed = true;
                }
            }
            if (stateEnabled && statePressed) {
                setAlpha(0.3f);
            } else {
                setAlpha(1.0f);
            }
        }
        boolean statePressed2 = isChecked();
        if (statePressed2) {
            mergeDrawableStates(drawableState, CHECKED_STATE_SET);
        }
        return drawableState;
    }

    private void setPopupBackgroundViewRadius(View backgroundView, final float radius) {
        backgroundView.setOutlineProvider(new ViewOutlineProvider() { // from class: vivo.app.clipboard.ClipboardItemLayout.1
            @Override // android.view.ViewOutlineProvider
            public void getOutline(View view, Outline outline) {
                G2CornerUtil.setViewG2Corner(view, radius);
            }
        });
        backgroundView.setClipToOutline(true);
    }

    public TextView getTextView() {
        return this.mTextView;
    }

    public void setTextView(TextView textView) {
        this.mTextView = textView;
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

    private void initCornerRadius() {
        if (this.mThemeIconManager != null) {
            this.mFillletLevel = this.mThemeIconManager.getSystemFilletLevel();
        }
        switch (this.mFillletLevel) {
            case 0:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118525);
                break;
            case 1:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118526);
                break;
            case 2:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118527);
                break;
            case 3:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118528);
                break;
            default:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118522);
                break;
        }
    }
}
