package com.android.internal.widget;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.view.ContextThemeWrapper;
import com.android.internal.app.VigourTierWrap;
import com.vivo.internal.R;
import vivo.util.VivoThemeUtil;

/* loaded from: classes.dex */
public class VivoFloatingToolbarImpl implements IVivoFloatingToolbar {
    static final String TAG = "VivoFloatingToolbarImpl";
    private Context mContext;
    private Paint mPaint = new Paint(1);
    protected static boolean mVivoClipboradEnable = true;
    public static int TOOLBAR_OVERFLOW_BTN_TOARROW = 50464958;
    public static int TOOLBAR_OVERFLOW_BTN_TOARROW_ANIM = 50464959;
    public static int TOOLBAR_OVERFLOW_BTN_TOOVERFLOW = 50464960;
    public static int TOOLBAR_OVERFLOW_BTN_ANIM_TOOVERFLOW = 50464961;
    public static int TOOLBAR_WHOLE_BG = 50465771;
    public static int TOOLBAR_RIGHT_BG = 50465762;
    public static int TOOLBAR_LEFT_BG = 50465749;
    public static int TOOLBAR_MIDDLE_BG = 50465736;
    public static int TOOLBAR_OVERFLOW_ITEM_LAYOUT = 50528312;
    public static int TOOLBAR_OVERFLOW_BTN_LAYOUT = 50528311;
    public static int TOOLBAR_OVERFLOW_ITEM_HEIGHT = 51118343;
    public static int TBOFP_RADIUS = 51118613;
    public static int TOOLBAR_CONTAINER_MARGIN = 51119166;

    public void dummy() {
    }

    public boolean isVivoClipboradEnable() {
        return mVivoClipboradEnable;
    }

    public void initFloatingToolbarRes(Context context) {
        this.mContext = context;
        Context contextWrapper = new ContextThemeWrapper(context, VivoThemeUtil.getSystemThemeStyle(VivoThemeUtil.ThemeType.SYSTEM_DEFAULT));
        TypedArray mTypeArray = contextWrapper.obtainStyledAttributes(null, R.styleable.TextViewToolbar, 50397385, 51315012);
        TOOLBAR_OVERFLOW_BTN_TOARROW = mTypeArray.getResourceId(8, TOOLBAR_OVERFLOW_BTN_TOARROW);
        TOOLBAR_OVERFLOW_BTN_TOARROW_ANIM = mTypeArray.getResourceId(9, TOOLBAR_OVERFLOW_BTN_TOARROW_ANIM);
        TOOLBAR_OVERFLOW_BTN_TOOVERFLOW = mTypeArray.getResourceId(10, TOOLBAR_OVERFLOW_BTN_TOOVERFLOW);
        TOOLBAR_OVERFLOW_BTN_ANIM_TOOVERFLOW = mTypeArray.getResourceId(11, TOOLBAR_OVERFLOW_BTN_ANIM_TOOVERFLOW);
        TOOLBAR_WHOLE_BG = mTypeArray.getResourceId(5, TOOLBAR_WHOLE_BG);
        TOOLBAR_RIGHT_BG = mTypeArray.getResourceId(4, TOOLBAR_RIGHT_BG);
        TOOLBAR_LEFT_BG = mTypeArray.getResourceId(6, TOOLBAR_LEFT_BG);
        TOOLBAR_MIDDLE_BG = mTypeArray.getResourceId(3, TOOLBAR_MIDDLE_BG);
        TOOLBAR_OVERFLOW_ITEM_LAYOUT = mTypeArray.getResourceId(12, TOOLBAR_OVERFLOW_ITEM_LAYOUT);
        TOOLBAR_OVERFLOW_BTN_LAYOUT = mTypeArray.getResourceId(7, TOOLBAR_OVERFLOW_BTN_LAYOUT);
        mTypeArray.recycle();
    }

    public int getResIdByIndex(int index) {
        switch (index) {
            case 1:
                return TOOLBAR_OVERFLOW_BTN_TOARROW;
            case 2:
                return TOOLBAR_OVERFLOW_BTN_TOARROW_ANIM;
            case 3:
                return TOOLBAR_OVERFLOW_BTN_TOOVERFLOW;
            case 4:
                return TOOLBAR_OVERFLOW_BTN_ANIM_TOOVERFLOW;
            case 5:
                return TOOLBAR_WHOLE_BG;
            case 6:
                return TOOLBAR_RIGHT_BG;
            case 7:
                return TOOLBAR_LEFT_BG;
            case 8:
                return TOOLBAR_MIDDLE_BG;
            case 9:
                return TOOLBAR_OVERFLOW_ITEM_LAYOUT;
            case 10:
                return TOOLBAR_OVERFLOW_BTN_LAYOUT;
            case 11:
                return TOOLBAR_OVERFLOW_ITEM_HEIGHT;
            case 12:
                return TBOFP_RADIUS;
            case 13:
                return TOOLBAR_CONTAINER_MARGIN;
            default:
                return -1;
        }
    }

    public void dispatchDrawContentContainerViewGroup(Canvas canvas, int w, int h) {
        if (!mVivoClipboradEnable) {
            drawCircle(canvas, w, h);
        }
    }

    private void drawCircle(Canvas canvas, int w, int h) {
        if (w == 0 || h == 0) {
            return;
        }
        Bitmap src = makeSrcBitmap(w, h);
        this.mPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        canvas.drawBitmap(src, 0.0f, 0.0f, this.mPaint);
        this.mPaint.setXfermode(null);
    }

    private Bitmap makeSrcBitmap(int w, int h) {
        Bitmap srcBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas srcBitmapCanvas = new Canvas(srcBitmap);
        int cornerRadius = (int) this.mContext.getResources().getDimension(TBOFP_RADIUS);
        Path path = new Path();
        path.addRoundRect(new RectF(0.0f, 0.0f, w, h), cornerRadius, cornerRadius, Path.Direction.CW);
        this.mPaint.setColor(-16776961);
        srcBitmapCanvas.drawPath(path, this.mPaint);
        return srcBitmap;
    }

    public int getStatusBarHeight() throws Resources.NotFoundException {
        if (this.mContext == null) {
            return 0;
        }
        int statusBarHeight = this.mContext.getResources().getDimensionPixelOffset(android.R.dimen.text_size_body_2_material);
        return statusBarHeight;
    }

    public boolean holdVigourClipboard() {
        return VigourTierWrap.holdVigourClipboard();
    }
}
