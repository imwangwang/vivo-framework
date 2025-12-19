package vivo.app;

import android.app.Dialog;
import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.hardware.display.DisplayManager;
import android.hardware.display.DisplayManagerInternal;
import android.os.Build;
import android.os.Bundle;
import android.os.FtBuild;
import android.os.SystemProperties;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.FtDeviceInfo;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.blur.BlurMaterial;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import com.android.internal.R;
import com.android.internal.telephony.VivoRILConstants;
import com.android.server.LocalServices;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.NumberFormat;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class BootMessageFullDialog extends Dialog {
    private static final String TAG = "BootMessageFullDialog";
    private final Context mContext;
    private Dialog mFlipDialog;
    private ImageView mFlipImageView;
    private ProgressBar mFlipProgress;
    private boolean mHasStarted;
    private ImageView mImageView;
    private float mImageViewMargin;
    private int mIncrementBy;
    private int mIncrementSecondaryBy;
    private boolean mIndeterminate;
    private Drawable mIndeterminateDrawable;
    private int mMax;
    private DisplayMetrics mOldMetris;
    private ProgressBar mProgress;
    private Drawable mProgressDrawable;
    private float mProgressHeight;
    private float mProgressMargin;
    private NumberFormat mProgressPercentFormat;
    private int mProgressVal;
    private float mProgressWidth;
    private int mSecondaryProgressVal;

    public BootMessageFullDialog(Context context) {
        this(context, 51314936);
    }

    public BootMessageFullDialog(Context context, int theme) {
        super(context, 51314936);
        this.mOldMetris = null;
        initFormats();
        this.mContext = context;
        initFlipDialogIfNeed(context);
    }

    private void initFlipDialogIfNeed(Context context) {
        if ("flip".equals(FtDeviceInfo.getDeviceType())) {
            DisplayManager displayManager = (DisplayManager) this.mContext.getSystemService(DisplayManager.class);
            Display display = displayManager.getDisplay(1);
            if (display != null) {
                Context flipContext = context.createDisplayContext(display);
                this.mFlipDialog = new Dialog(flipContext, 51314936);
                this.mFlipDialog.getWindow().setType(VivoRILConstants.RIL_REQUEST_SET_PSEUDO_CELL_MODE);
                this.mFlipDialog.getWindow().addFlags(BlurMaterial.COMMON_WIDGET_MATERIAL_DARK_8);
                this.mFlipDialog.getWindow().setDimAmount(1.0f);
                WindowManager.LayoutParams lp = this.mFlipDialog.getWindow().getAttributes();
                lp.screenOrientation = 5;
                lp.setFitInsetsTypes(0);
                lp.layoutInDisplayCutoutMode = 3;
                this.mFlipDialog.getWindow().setAttributes(lp);
                this.mFlipDialog.setCancelable(false);
            }
        }
    }

    private void initFormats() {
        this.mProgressPercentFormat = NumberFormat.getPercentInstance();
        this.mProgressPercentFormat.setMaximumFractionDigits(0);
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        setContentView();
        super.onCreate(savedInstanceState);
        if (this.mFlipDialog != null) {
            initDialogFlipContent();
        }
    }

    private void initDialogFlipContent() {
        Context flipContext = this.mFlipDialog.getContext();
        LayoutInflater inflater = LayoutInflater.from(flipContext);
        TypedArray a = flipContext.obtainStyledAttributes(null, R.styleable.AlertDialog, android.R.attr.alertDialogStyle, 0);
        View view = inflater.inflate(50528450, (ViewGroup) null);
        view.setNightMode(0);
        this.mFlipProgress = (ProgressBar) view.findViewById(51183933);
        this.mFlipImageView = (ImageView) view.findViewById(51183662);
        this.mFlipProgress.setIndeterminate(false);
        this.mFlipDialog.setContentView(view);
        if ("yes".equals(SystemProperties.get("ro.vivo.product.overseas", "no"))) {
            this.mFlipImageView.setImageResource(50464093);
        }
        a.recycle();
    }

    private void setContentView() {
        LayoutInflater inflater = LayoutInflater.from(this.mContext);
        TypedArray a = this.mContext.obtainStyledAttributes(null, R.styleable.AlertDialog, android.R.attr.alertDialogStyle, 0);
        View view = inflater.inflate(50528449, (ViewGroup) null);
        view.setNightMode(0);
        this.mProgress = (ProgressBar) view.findViewById(51183933);
        this.mImageView = (ImageView) view.findViewById(51183662);
        try {
            resetLayoutParams();
        } catch (Exception e) {
            VSlog.e(TAG, "resetLayoutParams:" + e.getMessage());
        }
        setContentView(view);
        a.recycle();
        if (this.mMax > 0) {
            setMax(this.mMax);
        }
        if (this.mProgressVal > 0) {
            setProgress(this.mProgressVal);
        }
        if (this.mSecondaryProgressVal > 0) {
            setSecondaryProgress(this.mSecondaryProgressVal);
        }
        if (this.mIncrementBy > 0) {
            incrementProgressBy(this.mIncrementBy);
        }
        if (this.mIncrementSecondaryBy > 0) {
            incrementSecondaryProgressBy(this.mIncrementSecondaryBy);
        }
        if ("IQOO".equalsIgnoreCase(FtBuild.getProductSeries())) {
            this.mProgressDrawable = this.mContext.getDrawable(50464338);
        }
        if ("yes".equals(SystemProperties.get("ro.vivo.product.overseas", "no"))) {
            String locale = SystemProperties.get("persist.sys.locale", "");
            if (locale.startsWith("de")) {
                this.mImageView.setImageResource(50464094);
            } else if (locale.startsWith("fr")) {
                this.mImageView.setImageResource(50464096);
            } else if (locale.startsWith("es")) {
                this.mImageView.setImageResource(50464095);
            } else {
                this.mImageView.setImageResource(50464093);
            }
        }
        if (this.mProgressDrawable != null) {
            setProgressDrawable(this.mProgressDrawable);
        }
        if (this.mIndeterminateDrawable != null) {
            setIndeterminateDrawable(this.mIndeterminateDrawable);
        }
        setIndeterminate(this.mIndeterminate);
    }

    private void fullScreenImmersive(View view) {
        view.setSystemUiVisibility(5894);
    }

    @Override // android.app.Dialog
    public void show() throws IOException {
        Window window = getWindow();
        window.setFlags(8, 8);
        resetBackgroundIfNeed();
        super.show();
        fullScreenImmersive(window.getDecorView());
        window.clearFlags(8);
        if (this.mFlipDialog != null) {
            initFlipDialogBackground();
            this.mFlipDialog.show();
        }
    }

    private void initFlipDialogBackground() throws IOException {
        StringBuilder sb;
        ZipFile zip = null;
        InputStream is = null;
        Bitmap bitmap = null;
        try {
            try {
                File bootFile = new File("/system/media/bootanimation2.zip");
                if (bootFile.exists()) {
                    zip = new ZipFile(bootFile);
                    Enumeration list = zip.entries();
                    ZipEntry imgEntry = null;
                    while (list.hasMoreElements()) {
                        ZipEntry ze = list.nextElement();
                        if (ze.getName().endsWith("png") || ze.getName().endsWith("jpg")) {
                            imgEntry = ze;
                        }
                    }
                    if (imgEntry != null) {
                        is = zip.getInputStream(imgEntry);
                        bitmap = BitmapFactory.decodeStream(is);
                    }
                }
                if (bitmap != null) {
                    VSlog.d(TAG, "get logo successful");
                    this.mFlipDialog.getWindow().setBackgroundDrawable(new BitmapDrawable(this.mFlipDialog.getContext().getResources(), bitmap));
                } else {
                    this.mFlipDialog.getWindow().setBackgroundDrawableResource(50464334);
                }
                if (is != null) {
                    try {
                        is.close();
                    } catch (IOException e) {
                        VSlog.d(TAG, "close failed " + e.getMessage());
                    }
                }
                if (zip != null) {
                    try {
                        zip.close();
                    } catch (IOException e2) {
                        e = e2;
                        sb = new StringBuilder();
                        VSlog.d(TAG, sb.append("close failed ").append(e.getMessage()).toString());
                    }
                }
            } catch (Exception e3) {
                VSlog.e(TAG, "get flip logo exception:" + e3.getMessage(), e3);
                if (0 != 0) {
                    try {
                        is.close();
                    } catch (IOException e4) {
                        VSlog.d(TAG, "close failed " + e4.getMessage());
                    }
                }
                if (0 != 0) {
                    try {
                        zip.close();
                    } catch (IOException e5) {
                        e = e5;
                        sb = new StringBuilder();
                        VSlog.d(TAG, sb.append("close failed ").append(e.getMessage()).toString());
                    }
                }
            }
        } catch (Throwable th) {
            if (0 != 0) {
                try {
                    is.close();
                } catch (IOException e6) {
                    VSlog.d(TAG, "close failed " + e6.getMessage());
                }
            }
            if (0 != 0) {
                try {
                    zip.close();
                    throw th;
                } catch (IOException e7) {
                    VSlog.d(TAG, "close failed " + e7.getMessage());
                    throw th;
                }
            }
            throw th;
        }
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        if (this.mFlipDialog != null) {
            this.mFlipDialog.dismiss();
        }
    }

    private void resetBackgroundIfNeed() {
        if (resetBackgroundByBootLogo()) {
            return;
        }
        if ("vivoX".equals(Build.BRAND)) {
            try {
                getWindow().setBackgroundDrawableResource(50464336);
                return;
            } catch (Resources.NotFoundException e) {
                VSlog.e(TAG, "get resource exception:" + e.getMessage());
            }
        }
        String version = SystemProperties.get("ro.vivo.product.version", "");
        if (version.startsWith("PD1924F_EX") || "4G".equals(SystemProperties.get("persist.vivo.animation.custom", ""))) {
            return;
        }
        if (version.startsWith("PD1916") || version.startsWith("PD1924") || version.startsWith("PD1938") || version.startsWith("PD1955") || "true".equals(SystemProperties.get("persist.radio.vivo.fiveg", "false"))) {
            try {
                getWindow().setBackgroundDrawableResource(50464335);
            } catch (Resources.NotFoundException e2) {
                VSlog.e(TAG, "get resource exception:" + e2.getMessage());
            }
        }
    }

    private boolean resetBackgroundByBootLogo() throws IOException {
        StringBuilder sb;
        DisplayManagerInternal displayManagerInternal;
        ZipFile zip = null;
        InputStream is = null;
        Bitmap bitmap = null;
        try {
            try {
                String bootAnimationType = SystemProperties.get("persist.vivo.animation.custom", "");
                File bootFile = !TextUtils.isEmpty(bootAnimationType) ? new File(String.format("/system/media/bootanimation_%s.zip", bootAnimationType)) : new File("/system/media/bootanimation_5G.zip");
                if ("foldable".equals(FtDeviceInfo.getDeviceType()) && !bootFile.exists() && (displayManagerInternal = (DisplayManagerInternal) LocalServices.getService(DisplayManagerInternal.class)) != null && displayManagerInternal.getDeviceState() == 0) {
                    VSlog.d(TAG, "devices state flod.");
                    bootFile = new File("/system/media/bootanimation2.zip");
                }
                if (!bootFile.exists()) {
                    bootFile = new File("/system/media/bootanimation.zip");
                }
                File file = bootFile;
                if (file.exists()) {
                    zip = new ZipFile(file);
                    Enumeration list = zip.entries();
                    ZipEntry imgEntry = null;
                    while (list.hasMoreElements()) {
                        ZipEntry ze = list.nextElement();
                        String name = ze.getName();
                        VSlog.d(TAG, "ze:" + name);
                        if (name.endsWith("png") || name.endsWith("bmp") || name.endsWith("jpg")) {
                            imgEntry = ze;
                        }
                    }
                    if (imgEntry != null) {
                        is = zip.getInputStream(imgEntry);
                        bitmap = BitmapFactory.decodeStream(is);
                    }
                }
                if (bitmap != null) {
                    VSlog.d(TAG, "get logo successful");
                    getWindow().setBackgroundDrawable(new BitmapDrawable(this.mContext.getResources(), bitmap));
                    if (is != null) {
                        try {
                            is.close();
                        } catch (IOException e) {
                            VSlog.d(TAG, "close failed " + e.getMessage());
                        }
                    }
                    if (zip == null) {
                        return true;
                    }
                    try {
                        zip.close();
                        return true;
                    } catch (IOException e2) {
                        VSlog.d(TAG, "close failed " + e2.getMessage());
                        return true;
                    }
                }
                VSlog.d(TAG, "canot get logo from bootanimation.zip");
                if (is != null) {
                    try {
                        is.close();
                    } catch (IOException e3) {
                        VSlog.d(TAG, "close failed " + e3.getMessage());
                    }
                }
                if (zip == null) {
                    return false;
                }
                try {
                    zip.close();
                    return false;
                } catch (IOException e4) {
                    e = e4;
                    sb = new StringBuilder();
                    VSlog.d(TAG, sb.append("close failed ").append(e.getMessage()).toString());
                    return false;
                }
            } catch (Exception e5) {
                VSlog.e(TAG, "get logo exception:" + e5.getMessage(), e5);
                if (0 != 0) {
                    try {
                        is.close();
                    } catch (IOException e6) {
                        VSlog.d(TAG, "close failed " + e6.getMessage());
                    }
                }
                if (0 == 0) {
                    return false;
                }
                try {
                    zip.close();
                    return false;
                } catch (IOException e7) {
                    e = e7;
                    sb = new StringBuilder();
                    VSlog.d(TAG, sb.append("close failed ").append(e.getMessage()).toString());
                    return false;
                }
            }
        } catch (Throwable th) {
            if (0 != 0) {
                try {
                    is.close();
                } catch (IOException e8) {
                    VSlog.d(TAG, "close failed " + e8.getMessage());
                }
            }
            if (0 == 0) {
                throw th;
            }
            try {
                zip.close();
                throw th;
            } catch (IOException e9) {
                VSlog.d(TAG, "close failed " + e9.getMessage());
                throw th;
            }
        }
    }

    @Override // android.app.Dialog
    public void onStart() {
        super.onStart();
        this.mHasStarted = true;
        setProgress(0);
    }

    @Override // android.app.Dialog
    protected void onStop() {
        super.onStop();
        this.mHasStarted = false;
    }

    public void setProgress(int value) {
        if (this.mHasStarted) {
            this.mProgress.setProgress(value);
        } else {
            this.mProgressVal = value;
        }
    }

    public void setSecondaryProgress(int secondaryProgress) {
        if (this.mProgress != null) {
            this.mProgress.setSecondaryProgress(secondaryProgress);
        } else {
            this.mSecondaryProgressVal = secondaryProgress;
        }
    }

    public int getProgress() {
        if (this.mProgress != null) {
            return this.mProgress.getProgress();
        }
        return this.mProgressVal;
    }

    public int getSecondaryProgress() {
        if (this.mProgress != null) {
            return this.mProgress.getSecondaryProgress();
        }
        return this.mSecondaryProgressVal;
    }

    public int getMax() {
        if (this.mProgress != null) {
            return this.mProgress.getMax();
        }
        return this.mMax;
    }

    public void setMax(int max) {
        if (this.mProgress != null) {
            this.mProgress.setMax(max);
        } else {
            this.mMax = max;
        }
    }

    public void incrementProgressBy(int diff) {
        if (this.mProgress != null) {
            this.mProgress.incrementProgressBy(diff);
        } else {
            this.mIncrementBy += diff;
        }
    }

    public void incrementSecondaryProgressBy(int diff) {
        if (this.mProgress != null) {
            this.mProgress.incrementSecondaryProgressBy(diff);
        } else {
            this.mIncrementSecondaryBy += diff;
        }
    }

    public void setProgressDrawable(Drawable d) {
        if (this.mProgress != null) {
            this.mProgress.setProgressDrawable(d);
        } else {
            this.mProgressDrawable = d;
        }
    }

    public void setIndeterminateDrawable(Drawable d) {
        if (this.mProgress != null) {
            this.mProgress.setIndeterminateDrawable(d);
        } else {
            this.mIndeterminateDrawable = d;
        }
    }

    public void setIndeterminate(boolean indeterminate) {
        if (this.mProgress != null) {
            this.mProgress.setIndeterminate(indeterminate);
        } else {
            this.mIndeterminate = indeterminate;
        }
    }

    public boolean isIndeterminate() {
        if (this.mProgress != null) {
            return this.mProgress.isIndeterminate();
        }
        return this.mIndeterminate;
    }

    public void setMessage(CharSequence message, boolean relayout) {
        if (relayout) {
            VSlog.d(TAG, "relayout...");
            setContentView();
        }
        setMessage(message);
    }

    public void setMessage(CharSequence message) {
        String mesg = message.toString();
        if (mesg != null && mesg.contains(VivoRemoteClipConstans.UNIX_SEPARATOR)) {
            String[] ss = mesg.split(VivoRemoteClipConstans.UNIX_SEPARATOR);
            try {
                int cur = Integer.valueOf(ss[0]).intValue();
                int total = Integer.valueOf(ss[1]).intValue();
                if (total != 0) {
                    setProgress((getMax() * cur) / total);
                    if (this.mFlipProgress != null) {
                        this.mFlipProgress.setProgress((this.mFlipProgress.getMax() * cur) / total);
                    }
                } else {
                    setProgress(0);
                }
                if (cur == total) {
                    View view = getWindow().getDecorView();
                    view.setDrawingCacheEnabled(true);
                    Bitmap bitmap = Bitmap.createBitmap(view.getDrawingCache());
                    view.setDrawingCacheEnabled(false);
                    VSlog.e(TAG, "bitmap:" + bitmap);
                    if (bitmap != null) {
                        getWindow().setBackgroundDrawable(new BitmapDrawable(this.mContext.getResources(), bitmap));
                        this.mImageView.setVisibility(8);
                        this.mProgress.setVisibility(8);
                    }
                }
            } catch (NumberFormatException ex) {
                VSlog.d(TAG, ex.getMessage());
            }
        }
    }

    private void resetLayoutParams() {
        if (this.mOldMetris == null) {
            this.mOldMetris = new DisplayMetrics();
            this.mContext.getDisplay().getRealMetrics(this.mOldMetris);
            VSlog.d(TAG, "displayMetrics:" + this.mOldMetris);
            this.mImageViewMargin = ((LinearLayout.LayoutParams) this.mImageView.getLayoutParams()).bottomMargin;
            LinearLayout.LayoutParams barLp = (LinearLayout.LayoutParams) this.mProgress.getLayoutParams();
            this.mProgressMargin = barLp.bottomMargin;
            this.mProgressWidth = barLp.width;
            this.mProgressHeight = barLp.height;
            return;
        }
        DisplayMetrics currentMetrics = new DisplayMetrics();
        this.mContext.getDisplay().getRealMetrics(currentMetrics);
        VSlog.d(TAG, "displayMetrics:" + currentMetrics);
        if (this.mOldMetris.widthPixels > 0 && this.mOldMetris.heightPixels > 0) {
            float widthRatio = currentMetrics.widthPixels / this.mOldMetris.widthPixels;
            float heightRatio = currentMetrics.heightPixels / this.mOldMetris.heightPixels;
            VSlog.d(TAG, "widthRatio:" + widthRatio + ",heightRatio:" + heightRatio);
            LinearLayout.LayoutParams messageViewLp = (LinearLayout.LayoutParams) this.mImageView.getLayoutParams();
            messageViewLp.bottomMargin = (int) (this.mImageViewMargin * heightRatio);
            this.mImageView.setLayoutParams(messageViewLp);
            LinearLayout.LayoutParams barLp2 = (LinearLayout.LayoutParams) this.mProgress.getLayoutParams();
            barLp2.bottomMargin = (int) (this.mProgressMargin * heightRatio);
            barLp2.width = (int) (this.mProgressWidth * widthRatio);
            barLp2.height = (int) (this.mProgressHeight * heightRatio);
            this.mProgress.setLayoutParams(barLp2);
        }
    }
}
