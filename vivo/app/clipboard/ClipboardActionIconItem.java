package vivo.app.clipboard;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayoutDrawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.widget.IVigourTierConfig;
import android.widget.TextView;
import com.android.internal.app.VigourTierWrap;

/* loaded from: classes.dex */
public final class ClipboardActionIconItem extends TextView {
    private static final int MAX_FOLD_ICON_SIZE = 49;
    private static final int MAX_ICON_SIZE = 35;
    private static final int MIN_FOLD_ICON_SIZE = 49;
    private static final int MIN_ICON_SIZE = 34;
    private boolean isVosClipboard;
    private Context mContext;
    private Drawable mIcon;
    private int mMaxIconSize;
    private int mMinIconSize;

    public ClipboardActionIconItem(Context context) {
        this(context, null);
    }

    public ClipboardActionIconItem(Context context, AttributeSet attrs) {
        this(context, attrs, 50397256);
    }

    public ClipboardActionIconItem(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.isVosClipboard = IVigourTierConfig.CLIPBOARD_VOS_2_1;
        this.mContext = context;
        if (this.isVosClipboard) {
            setTextColor(this.mContext.getColorStateList(50856190));
            if (VigourTierWrap.isFoldableAndLanded(this.mContext)) {
                setTextSize(0, this.mContext.getResources().getDimensionPixelSize(51118144));
            }
            setMaxLines(1);
            setEllipsize(TextUtils.TruncateAt.END);
        } else {
            setTextColor(this.mContext.getColorStateList(50856211));
            setTextSize(0, this.mContext.getResources().getDimensionPixelSize(51118510));
            setMaxLines(1);
            setTypeface(Typeface.create("sans-serif-medium", 0));
            setEllipsize(TextUtils.TruncateAt.END);
        }
        if (VigourTierWrap.isFoldableAndLanded(this.mContext)) {
            this.mMaxIconSize = (int) (context.getResources().getDisplayMetrics().density * 49.0f);
            this.mMinIconSize = (int) (context.getResources().getDisplayMetrics().density * 49.0f);
        } else {
            this.mMaxIconSize = (int) (context.getResources().getDisplayMetrics().density * 35.0f);
            this.mMinIconSize = (int) (context.getResources().getDisplayMetrics().density * 34.0f);
        }
    }

    private Drawable wrapperLayoutDrawable(Drawable dr) {
        if (dr == null) {
            return dr;
        }
        return new LayoutDrawable(dr, this.mMinIconSize, this.mMinIconSize);
    }

    public void initialize(CharSequence title, int restId) {
        setClickable(true);
        setFocusable(true);
        setIconTextTitle(title);
        setIconTextIcon(restId);
    }

    public void setIconTextTitle(CharSequence title) {
        if (title != null) {
            setText(title);
        }
    }

    public void setIconTextIcon(int resId) {
        if (resId != 0) {
            Drawable icon = wrapperLayoutDrawable(this.mContext.getDrawable(resId));
            this.mIcon = icon;
            if (icon != null) {
                int width = icon.getIntrinsicWidth();
                int height = icon.getIntrinsicHeight();
                if (this.isVosClipboard) {
                    setCompoundDrawablePadding((int) (this.mContext.getResources().getDisplayMetrics().density * 8.0f));
                } else {
                    if (width > this.mMaxIconSize) {
                        float scale = this.mMaxIconSize / width;
                        width = this.mMaxIconSize;
                        height = (int) (height * scale);
                    }
                    if (height > this.mMaxIconSize) {
                        float scale2 = this.mMaxIconSize / height;
                        height = this.mMaxIconSize;
                        width = (int) (width * scale2);
                    }
                }
                icon.setBounds(0, 0, width, height);
                setCompoundDrawables(null, icon, null, null);
                setGravity(17);
                requestLayout();
                return;
            }
            setCompoundDrawables(null, null, null, null);
            setGravity(17);
        }
    }
}
