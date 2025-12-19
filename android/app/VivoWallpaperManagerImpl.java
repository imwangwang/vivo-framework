package android.app;

import android.R;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.hardware.display.DisplayManager;
import android.os.DeadSystemException;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.os.Process;
import android.os.RemoteException;
import android.os.SystemProperties;
import android.os.UserHandle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Display;
import android.view.DisplayInfo;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.android.internal.telephony.VivoRILConstants;
import com.vivo.common.utils.VLog;
import com.vivo.common.widget.BlurRenderView;
import com.vivo.services.motion.gesture.gesture.GestureConstants;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import vivo.app.VivoFrameworkFactory;
import vivo.app.vgc.AbsVivoVgcManager;

/* loaded from: classes.dex */
public class VivoWallpaperManagerImpl implements IVivoWallpaperManager {
    private static final String LANDSCAPE_DIR = "/data/bbkcore/landscape";
    static final String TAG = "VivoWallpaperManagerImpl";
    private AbsVivoVgcManager mVivoVgcManager;
    private int mFoldScreenSecondaryWidth = -1;
    private int mFoldScreenSecondaryHeight = -1;

    public void dummy() {
    }

    public String getVgcWallpaperPath() {
        if (this.mVivoVgcManager == null && VivoFrameworkFactory.getFrameworkFactoryImpl() != null) {
            this.mVivoVgcManager = VivoFrameworkFactory.getFrameworkFactoryImpl().getVivoVgcManager();
        }
        if (this.mVivoVgcManager != null && this.mVivoVgcManager.isVgcActivated()) {
            String srcPath = this.mVivoVgcManager.getFile("wallpaper_file_path", "");
            return srcPath;
        }
        VLog.w(TAG, "getVivoVgcManager fail, vivoVgcManager = " + this.mVivoVgcManager);
        return null;
    }

    public InputStream getVgcWallpaper() {
        String srcPath = getVgcWallpaperPath();
        VLog.d(TAG, "getVivoVgcDefaultWp, srcPath = " + srcPath);
        if (!TextUtils.isEmpty(srcPath)) {
            File file = new File(srcPath);
            if (file.exists()) {
                try {
                    return new FileInputStream(file);
                } catch (IOException e) {
                    return null;
                }
            }
            return null;
        }
        return null;
    }

    public String getWpProp(String defProp) {
        int userid = UserHandle.myUserId();
        if (userid == 0) {
            return defProp;
        }
        String prop = defProp + ".subuser";
        return prop;
    }

    public InputStream openDefaultWpForCustom() {
        InputStream inputStream = openDefaultWpForMultiTheme();
        return inputStream;
    }

    public InputStream openDefaultWpForMultiTheme() {
        String prop = SystemProperties.get("persist.sys.theme.color", "undefine");
        VLog.d("multiTheme", "prop = " + prop);
        if (!"undefine".equals(prop)) {
            String wallpaperFilePath = "/system/etc/custom/papercolor/" + prop + "/default_wallpaper.png";
            VLog.d("multiTheme", "wallpaperFilePath = " + wallpaperFilePath);
            if (!TextUtils.isEmpty(wallpaperFilePath)) {
                File file = new File(wallpaperFilePath);
                if (file.exists()) {
                    try {
                        return new FileInputStream(file);
                    } catch (IOException e) {
                    }
                }
            }
        }
        String areaProp = SystemProperties.get("persist.sys.vivo.product.cust", "undefine");
        VLog.d("multiTheme", "areaProp = " + areaProp);
        if (!"undefine".equals(areaProp)) {
            String wallpaperFilePath2 = "/system/etc/custom/area/" + areaProp + "/default_wallpaper.png";
            VLog.d("multiTheme", "wallpaperFilePath = " + wallpaperFilePath2);
            if (!TextUtils.isEmpty(wallpaperFilePath2)) {
                File file2 = new File(wallpaperFilePath2);
                if (file2.exists()) {
                    try {
                        return new FileInputStream(file2);
                    } catch (IOException e2) {
                        return null;
                    }
                }
                return null;
            }
            return null;
        }
        return null;
    }

    public long getWallpaperFileLastModifyTime(IWallpaperManager manager, Context context, int which, int userId) {
        if (which != 1 && which != 2) {
            throw new IllegalArgumentException("Must request exactly one kind of wallpaper");
        }
        if (manager == null) {
            Log.w(TAG, "WallpaperService not running");
            throw new RuntimeException(new DeadSystemException());
        }
        try {
            return manager.getWallpaperFileLastModifyTime(context.getOpPackageName(), which, userId);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        } catch (SecurityException e2) {
            if (context.getApplicationInfo().targetSdkVersion < 27) {
                Log.w(TAG, "No permission to access wallpaper, suppressing exception to avoid crashing legacy app.");
                return -1L;
            }
            throw e2;
        }
    }

    public void setWallpaperFileLastModifyTime(IWallpaperManager manager, Context context, int which, int userId, long modifyTime) {
        if (which != 1 && which != 2) {
            throw new IllegalArgumentException("Must request exactly one kind of wallpaper");
        }
        if (manager == null) {
            Log.w(TAG, "WallpaperService not running");
            throw new RuntimeException(new DeadSystemException());
        }
        try {
            manager.setWallpaperFileLastModifyTime(context.getOpPackageName(), which, userId, modifyTime);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        } catch (SecurityException e2) {
            if (context.getApplicationInfo().targetSdkVersion < 27) {
                Log.w(TAG, "No permission to access wallpaper, suppressing exception to avoid crashing legacy app.");
                return;
            }
            throw e2;
        }
    }

    public void showOceanWallpaperDialog(final View.OnClickListener listener, final Context context, final CharSequence wallpaperName) {
        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: android.app.VivoWallpaperManagerImpl.1
            @Override // java.lang.Runnable
            public void run() {
                AlertDialog.Builder builder;
                Context tmpContext = context;
                try {
                    builder = new AlertDialog.Builder(tmpContext, 51314692);
                } catch (Exception e) {
                    tmpContext = context.getApplicationContext();
                    builder = new AlertDialog.Builder(tmpContext, 51314692);
                }
                View view = LayoutInflater.from(tmpContext).inflate(50528421, (ViewGroup) null);
                TextView message = (TextView) view.findViewById(51183888);
                message.setText(context.getString(51249465, wallpaperName, wallpaperName));
                builder.setTitle(51249464);
                builder.setView(view);
                final AlertDialog dialog = builder.create();
                TextView agree = (TextView) view.findViewById(51183627);
                TextView cancel = (TextView) view.findViewById(51183681);
                agree.setOnClickListener(new View.OnClickListener() { // from class: android.app.VivoWallpaperManagerImpl.1.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View v) {
                        dialog.dismiss();
                        listener.onClick(v);
                    }
                });
                cancel.setOnClickListener(new View.OnClickListener() { // from class: android.app.VivoWallpaperManagerImpl.1.2
                    @Override // android.view.View.OnClickListener
                    public void onClick(View v) {
                        dialog.dismiss();
                    }
                });
                dialog.getWindow().setType(VivoRILConstants.RIL_REQUEST_READ_PHB_ENTRY);
                dialog.getWindow().setGravity(80);
                dialog.getWindow().setBackgroundDrawableResource(R.color.transparent);
                dialog.show();
            }
        });
    }

    public Bitmap getCropedBitmapForFold(Bitmap bitmap, Context context) {
        if (bitmap == null) {
            return null;
        }
        if (this.mFoldScreenSecondaryHeight == -1 || this.mFoldScreenSecondaryWidth == -1) {
            setFoldScreenSecondarySize(context);
            if (this.mFoldScreenSecondaryHeight == -1 || this.mFoldScreenSecondaryWidth == -1) {
                return null;
            }
        }
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        float hRatio = this.mFoldScreenSecondaryHeight / height;
        int destHeight = (int) (height * hRatio);
        int destWidth = (int) (width * hRatio);
        Bitmap bitmap2 = Bitmap.createScaledBitmap(bitmap, destWidth, destHeight, true);
        int width2 = bitmap2.getWidth();
        bitmap2.getHeight();
        int cropXLeft = 0;
        int i = this.mFoldScreenSecondaryWidth;
        int cropWidth = this.mFoldScreenSecondaryWidth;
        int which = 2;
        String cropflag = SystemProperties.get("ro.vivo.custom.wallpaper.cropflag", "undefine");
        if (!"undefine".equals(cropflag)) {
            which = getCropFlagByName(cropflag);
        }
        switch (which) {
            case 0:
                if (width2 > this.mFoldScreenSecondaryWidth) {
                    cropXLeft = 0 + ((width2 - this.mFoldScreenSecondaryWidth) / 2);
                    break;
                }
                break;
            case 1:
                break;
            case 2:
                if (width2 >= this.mFoldScreenSecondaryWidth) {
                    cropXLeft = width2 - this.mFoldScreenSecondaryWidth;
                    break;
                } else {
                    cropXLeft = 0;
                    break;
                }
            case 3:
                int imageXCenter = width2 / 2;
                if (imageXCenter > this.mFoldScreenSecondaryWidth) {
                    cropXLeft = imageXCenter - this.mFoldScreenSecondaryWidth;
                    break;
                }
                break;
            case 4:
                if (width2 > this.mFoldScreenSecondaryWidth * 2) {
                    cropWidth = this.mFoldScreenSecondaryWidth * 2;
                    break;
                } else {
                    cropWidth = width2;
                    break;
                }
            case 5:
                if (width2 > this.mFoldScreenSecondaryWidth) {
                    cropXLeft = width2 / 2;
                    break;
                }
                break;
            default:
                if (width2 > this.mFoldScreenSecondaryWidth) {
                    cropXLeft = 0 + ((width2 - this.mFoldScreenSecondaryWidth) / 2);
                    break;
                }
                break;
        }
        if (cropXLeft + cropWidth > width2) {
            cropWidth = width2 - cropXLeft;
        }
        Bitmap newBitmap = Bitmap.createBitmap(bitmap2, cropXLeft, 0, cropWidth, this.mFoldScreenSecondaryHeight);
        return newBitmap;
    }

    private void setFoldScreenSecondarySize(Context context) {
        DisplayManager displayManager = (DisplayManager) context.getSystemService("display");
        Display[] displays = displayManager.getDisplays("android.hardware.display.category.ALL_INCLUDING_DISABLED");
        if (displays != null) {
            for (Display display : displays) {
                if ("local:secondary".equals(display.getUniqueId())) {
                    DisplayInfo displayInfo = new DisplayInfo();
                    display.getDisplayInfo(displayInfo);
                    this.mFoldScreenSecondaryWidth = displayInfo.logicalWidth;
                    this.mFoldScreenSecondaryHeight = displayInfo.logicalHeight;
                }
            }
        }
    }

    private int getCropFlagByName(String name) {
        if (name == null || name.equals("")) {
            return -1;
        }
        int index = name.indexOf("cropflag");
        String num = name.substring(index + 8);
        if (num == null || name.equals("")) {
            return -1;
        }
        VLog.d(TAG, "getCropFlagByName name =" + name + " , num =" + num);
        try {
            return Integer.valueOf(num).intValue();
        } catch (Exception e) {
            return -1;
        }
    }

    public String getDefaultColorWallpaperComponent() {
        String prop = SystemProperties.get("persist.sys.theme.color", "undefine");
        String demonstration = SystemProperties.get("ro.device.demo", "0");
        if (!"undefine".equals(prop) && !"1".equals(demonstration)) {
            StringBuffer color = new StringBuffer();
            for (int i = 0; i < prop.length(); i++) {
                char cha = prop.charAt(i);
                if (cha < '0' || cha > '9') {
                    if (color.length() > 0) {
                        color = new StringBuffer();
                    }
                } else {
                    color.append(cha);
                }
            }
            VLog.d("defaultColor", "color = " + ((Object) color));
            if (color.length() == 0) {
                return null;
            }
            String colorString = "ro.config.wallpaper_component" + color.toString();
            return colorString;
        }
        if ("1".equals(demonstration)) {
            return "ro.config.wallpaper_component_demo";
        }
        return null;
    }

    public int setBitmapForMultiService(WallpaperManager manager, Context context, Bitmap fullImage, Rect visibleCropHint, boolean allowBackup, int which) throws IOException {
        Bitmap auxiliarySystemBitmap = fullImage.copy(Bitmap.Config.ARGB_8888, false);
        manager.setBitmap(auxiliarySystemBitmap, visibleCropHint, allowBackup, which | Integer.MIN_VALUE, context.getUserId());
        return manager.setBitmap(fullImage, visibleCropHint, allowBackup, which | 1073741824, context.getUserId());
    }

    public int setStreamForMultiService(WallpaperManager manager, InputStream bitmapData, Rect visibleCropHint, boolean allowBackup, int which) throws IOException {
        ByteArrayOutputStream cloneStream = cloneInputStream(bitmapData);
        InputStream auxiliaryStream = bitmapData;
        InputStream sysStream = bitmapData;
        if (cloneStream != null) {
            auxiliaryStream = new ByteArrayInputStream(cloneStream.toByteArray());
            sysStream = new ByteArrayInputStream(cloneStream.toByteArray());
        }
        manager.setStream(auxiliaryStream, visibleCropHint, allowBackup, Integer.MIN_VALUE | which);
        return manager.setStream(sysStream, visibleCropHint, allowBackup, 1073741824 | which);
    }

    public int setResourceForMultiService(WallpaperManager manager, int resid, int which) throws IOException {
        manager.setResource(resid, Integer.MIN_VALUE | which);
        return manager.setResource(resid, 1073741824 | which);
    }

    private static ByteArrayOutputStream cloneInputStream(InputStream input) throws IOException {
        if (input == null) {
            return null;
        }
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            while (true) {
                int len = input.read(buffer);
                if (len > -1) {
                    baos.write(buffer, 0, len);
                } else {
                    baos.flush();
                    return baos;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        } catch (OutOfMemoryError e2) {
            Log.w(TAG, "Out of memory loading the input stream: " + e2);
            return null;
        }
    }

    public ComponentName getDefaultAuxiliaryWallpaperComponent() {
        String flat = SystemProperties.get("ro.config.secondary.wallpaper_component", "undefine");
        if ("undefine".equals(flat)) {
            return null;
        }
        ComponentName cn = ComponentName.unflattenFromString(flat);
        return cn;
    }

    public void setOtherDisplaysImageWallpaper(WallpaperManager manager, int excludeWhich) throws IOException {
        int[] whiches = {-2147483647, -2147483646, 1073741825, 1073741826};
        for (int which : whiches) {
            if (which != excludeWhich) {
                try {
                    ParcelFileDescriptor pfd = manager.getWallpaperFile(which);
                    if (pfd != null) {
                        manager.setStream(new ParcelFileDescriptor.AutoCloseInputStream(pfd), null, true, which);
                    }
                } catch (Exception e) {
                    VLog.d(TAG, "setOtherDisplaysImageWallpaper failed", e);
                }
            }
        }
    }

    public Bitmap getCurrWallpaper(IWallpaperManager iWallpaper, WallpaperManager manager, Context context, boolean needBlur, int radius, float bright, boolean isOut) throws IOException {
        if (manager == null) {
            VLog.d(TAG, "WallpaperService not running");
            throw new RuntimeException(new DeadSystemException());
        }
        if (isOut) {
            Bitmap bitmap = getCurrWallpaperForWhich(iWallpaper, manager, context, -2147483647);
            if (this.mFoldScreenSecondaryHeight == -1 || this.mFoldScreenSecondaryWidth == -1) {
                setFoldScreenSecondarySize(context);
            }
            if (bitmap != null && bitmap.getWidth() != this.mFoldScreenSecondaryWidth) {
                bitmap = scaleBitmapToDisplay(bitmap, new Rect(0, 0, this.mFoldScreenSecondaryWidth, this.mFoldScreenSecondaryHeight));
            }
            if (needBlur) {
                return doBlurForWallpaper(bitmap, radius, bright);
            }
            return bitmap;
        }
        Bitmap bitmap2 = getCurrWallpaperForWhich(iWallpaper, manager, context, 1073741825);
        DisplayManager displayManager = (DisplayManager) context.getSystemService("display");
        DisplayInfo displayInfo = new DisplayInfo();
        displayManager.getDisplay(0).getDisplayInfo(displayInfo);
        int logicalWidth = displayInfo.logicalWidth;
        int logicalHeight = displayInfo.logicalHeight;
        if (bitmap2 != null && bitmap2.getWidth() != logicalWidth) {
            bitmap2 = scaleBitmapToDisplay(bitmap2, new Rect(0, 0, logicalWidth, logicalHeight));
        }
        if (needBlur) {
            return doBlurForWallpaper(bitmap2, radius, bright);
        }
        return bitmap2;
    }

    /* JADX WARN: Removed duplicated region for block: B:58:0x0147  */
    /* JADX WARN: Removed duplicated region for block: B:59:0x0149  */
    /* JADX WARN: Removed duplicated region for block: B:63:0x015a  */
    /* JADX WARN: Removed duplicated region for block: B:66:0x0172  */
    /* JADX WARN: Removed duplicated region for block: B:79:? A[RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private android.graphics.Bitmap getCurrWallpaperForWhich(android.app.IWallpaperManager r11, android.app.WallpaperManager r12, android.content.Context r13, int r14) throws java.io.IOException {
        /*
            Method dump skipped, instructions count: 375
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: android.app.VivoWallpaperManagerImpl.getCurrWallpaperForWhich(android.app.IWallpaperManager, android.app.WallpaperManager, android.content.Context, int):android.graphics.Bitmap");
    }

    private Bitmap doBlurForWallpaper(Bitmap source, int radius, float bright) throws IOException {
        if (source == null) {
            VLog.d(TAG, "doBlurForWallpaper return null!");
            return null;
        }
        int scaleWidth = (int) (source.getWidth() * 0.1f);
        int scaleHeight = (int) (source.getHeight() * 0.1f);
        if (scaleWidth <= 0 || scaleHeight <= 0) {
            VLog.d(TAG, "doBlurForWallpaper return null scaleWidth =" + scaleWidth + " , scaleHeight =" + scaleHeight);
            return source;
        }
        Bitmap scaleBitmap = Bitmap.createScaledBitmap(source, scaleWidth, scaleHeight, false);
        Bitmap mergeBitmap = scaleBitmap.copy(Bitmap.Config.ARGB_8888, true);
        Canvas canvas = new Canvas(mergeBitmap);
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        canvas.drawBitmap(mergeBitmap, 0.0f, 0.0f, paint);
        canvas.drawColor(Color.argb(52, 0, 0, 0));
        BlurRenderView.doStackBlur(mergeBitmap, mergeBitmap.getWidth(), mergeBitmap.getHeight(), radius, bright);
        return mergeBitmap;
    }

    private Bitmap scaleBitmapToDisplay(Bitmap bitmap, Rect scaleBounds) {
        int displayWidth = scaleBounds.width();
        int displayHeight = scaleBounds.height();
        try {
            VLog.d(TAG, "loadWallpaperDrawable wallpaperBitmap w:" + bitmap.getWidth() + ", h:" + bitmap.getHeight() + ", dw=" + displayWidth + ", dh=" + displayHeight + ", bounds:" + scaleBounds);
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            float wRatio = displayWidth / width;
            int destHeight = (int) (height * wRatio);
            int destWidth = (int) (width * wRatio);
            Bitmap wallpaperBitmap = Bitmap.createScaledBitmap(bitmap, destWidth, destHeight, true);
            return wallpaperBitmap;
        } catch (Exception e) {
            VLog.d(TAG, "clip wallpaper get error!!!", e);
            return null;
        }
    }

    public void setStreamForLandscape(InputStream data, int userId, int which, Context context) throws IOException {
        if (data == null) {
            return;
        }
        if (context.checkPermission("android.permission.SET_WALLPAPER", Process.myPid(), Process.myUid()) != 0) {
            throw new SecurityException("Access denied to process: " + Process.myPid() + ", must have permission android.permission.SET_WALLPAPER");
        }
        VLog.v(TAG, "setStreamForLandscape by stream by userId = " + userId + " ,which =" + which);
        String landscapePath = getLandscapePath(userId, which == 2);
        File landscapeFile = new File(landscapePath);
        try {
            ParcelFileDescriptor fd = ParcelFileDescriptor.open(landscapeFile, 939524096);
            if (fd != null) {
                Runtime rt = Runtime.getRuntime();
                FileOutputStream fos = null;
                try {
                    String[] cmds = {"sh", "-c", "chmod 777 " + landscapePath};
                    fos = new ParcelFileDescriptor.AutoCloseOutputStream(fd);
                    saveFile(data, fos);
                    rt.exec(cmds);
                    FileDescriptor wallpaperFd = fos.getFD();
                    if (wallpaperFd != null) {
                        wallpaperFd.sync();
                    }
                    fos.close();
                } catch (Throwable th) {
                    if (fos != null) {
                        fos.close();
                    }
                    throw th;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getLandscapePath(int userId, boolean isLock) {
        String landscapePath = LANDSCAPE_DIR + (isLock ? "_lock" : "_home") + (userId != 0 ? "_u" + userId : "");
        return landscapePath;
    }

    private void saveFile(InputStream data, FileOutputStream fos) throws IOException {
        byte[] buffer = new byte[GestureConstants.IO_BUFFER_SIZE];
        while (true) {
            int amt = data.read(buffer);
            if (amt > 0) {
                fos.write(buffer, 0, amt);
            } else {
                return;
            }
        }
    }
}
