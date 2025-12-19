package com.vivo.common.utils;

import android.app.ActivityManager;
import android.app.IWallpaperManager;
import android.app.WallpaperInfo;
import android.app.WallpaperManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Binder;
import android.os.Bundle;
import android.os.FtBuild;
import android.os.ParcelFileDescriptor;
import android.os.Process;
import android.os.ServiceManager;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.os.UserHandle;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.FtDeviceInfo;
import android.util.SparseArray;
import android.view.Display;
import android.view.View;
import android.view.WindowManager;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.services.daemon.VivoDmServiceProxy;
import com.vivo.services.motion.gesture.gesture.GestureConstants;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import vivo.app.VivoFrameworkFactory;
import vivo.app.vgc.AbsVivoVgcManager;

/* loaded from: classes.dex */
public class VivoWallpaperManager {
    private static final String KEY_ID_LAST_HOLIDAY_FIRST = "last_holiday_res_id";
    private static final String KEY_ID_LAST_HOLIDAY_SECOND = "last_holiday_res_id_second_display";
    private static final String KEY_TYPE_LOCKSCREEN_FIRST = "vivo_type_lockscreen_wallpaper";
    private static final String KEY_TYPE_LOCKSCREEN_SECOND = "vivo_type_lockscreen_wallpaper_second_display";
    private static final String LIVE_WALLPAPER_DIR = "/data/bbkcore/background/";
    private static final String LIVE_WALLPAPER_PATH_FIRST = "livewallpaper.png";
    private static final String LIVE_WALLPAPER_PATH_SECOND = "livewallpaper_second_display.png";
    private static final String LOCK_DIR = "/data/bbkcore/";
    private static final String LOCK_PATH_FIRST = "lockscreen";
    private static final String LOCK_PATH_SECOND = "lockscreen_second_display";
    private static final long MIN_SETTING_FAILED_TIME = 200;
    private static final String PROP_LOCK_WALLPAPER = "ro.config.lock.wallpaper";
    static final String TAG = "VivoWallpaperManager";
    private static final int TYPE_LIVE_WALLPAPER = 1;
    private static final int TYPE_STILL_WALLPAPER = 0;
    private static final int WALLPAPER_TYPE_LANDSCAPE = 64;
    private static final int WALLPAPER_TYPE_LOCK_JINGSHEN = 32;
    private OnCheckedChangeLockbgListener mCheckedChangeLockbgListener;
    private Context mContext;
    private Resources mResources;
    private WallpaperManager mWallpaperManager;
    private static VivoWallpaperManager mInstance = null;
    private static final ArrayList<String> SPECIAL_PROJ_NAME = new ArrayList<>();
    private final boolean DEBUG = true;
    private Bitmap mPowerSavingBitmap = null;
    private Bitmap mHolidayBitmap = null;
    private int mCurrentUserId = 0;
    private final SparseArray<Bitmap> mLockScreenMap = new SparseArray<>();
    private final SparseArray<Bitmap> mLockScreenMapForSecond = new SparseArray<>();
    private int mHolidayId = -1;
    private Object mLock = new Object();
    private final String LOCK_PATH_OLD = "/data/data/com.android.settings/lock/lockScreenWallpaper";
    private final String KEY_HOLIDAY_ENABLE = "change_holiday_wallpaper_enable";
    private final String KEY_CURLOCKID = "lock_screen_theme_id";
    private final String KEY_TRADITIONLOCKID = "lock_screen_theme_tradition_id";
    private final String ACTION_SET_LOCKBG = "com.android.intent.bbk_setlockbg_return";
    private final String EXTRA_SET_LOCKBG = "isSet";
    private int mWhich = -1;
    private boolean mSettingFailed = false;
    private long mLastSettingFailedTime = 0;
    private final int MSG_LOCKPAPAER_CHANGE = 1001;
    private boolean mSupportCache = false;
    int defaultDisplayId = 0;
    private BroadcastReceiver mSetLockbgReceiver = new BroadcastReceiver() { // from class: com.vivo.common.utils.VivoWallpaperManager.4
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action.equals("com.android.intent.bbk_setlockbg_return")) {
                boolean isSet = intent.getBooleanExtra("isSet", false);
                if (VivoWallpaperManager.this.mCheckedChangeLockbgListener != null) {
                    VivoWallpaperManager.this.mCheckedChangeLockbgListener.onCheckedChanged(isSet);
                }
                VivoWallpaperManager.this.unregisterSetLockbgDialogReceiver();
            }
        }
    };

    public interface OnCheckedChangeLockbgListener {
        void onCheckedChanged(boolean z);
    }

    static {
        SPECIAL_PROJ_NAME.add("PD1708F_EX");
        SPECIAL_PROJ_NAME.add("PD1708");
    }

    private void checkPermission() {
        if (this.mContext.checkPermission("android.permission.SET_WALLPAPER", Process.myPid(), Process.myUid()) != 0) {
            throw new SecurityException("Access denied to process: " + Process.myPid() + ", must have permission android.permission.SET_WALLPAPER");
        }
    }

    private boolean isLockscreenSupportedAndAllowed() {
        if (this.mWallpaperManager == null) {
            this.mWallpaperManager = (WallpaperManager) this.mContext.getSystemService("wallpaper");
        }
        if (this.mWallpaperManager != null) {
            if (!this.mWallpaperManager.isWallpaperSupported() || !this.mWallpaperManager.isSetWallpaperAllowed()) {
                VLog.w(TAG, "isLockscreenSupportedAndAllowed = false");
                return false;
            }
            return true;
        }
        return true;
    }

    public VivoWallpaperManager(Context context) {
        this.mContext = null;
        this.mResources = null;
        this.mContext = context;
        this.mResources = this.mContext.getResources();
        updateUserInfo();
    }

    public static VivoWallpaperManager getInstance(Context context) {
        if (mInstance == null) {
            VLog.v(TAG, "mInstance is null, need to create an new instance");
            mInstance = new VivoWallpaperManager(context);
        }
        return mInstance;
    }

    private void updateUserInfo() {
        int curUserId = ActivityManager.getCurrentUser();
        if (this.mCurrentUserId != curUserId) {
            VLog.v(TAG, "updateUserInfo set mCurrentUserId=" + curUserId);
        }
        this.mCurrentUserId = curUserId;
    }

    private String getLockPath(int displayId) {
        if (displayId == this.defaultDisplayId) {
            String lockPath = "/data/bbkcore/lockscreen" + (this.mCurrentUserId != 0 ? "_u" + this.mCurrentUserId : "");
            return lockPath;
        }
        String lockPath2 = "/data/bbkcore/lockscreen_second_display" + (this.mCurrentUserId != 0 ? "_u" + this.mCurrentUserId : "");
        return lockPath2;
    }

    private String getLiveLockPath(int displayId) {
        if (displayId == this.defaultDisplayId) {
            String liveLockPath = LIVE_WALLPAPER_DIR + (this.mCurrentUserId != 0 ? this.mCurrentUserId + VivoRemoteClipConstans.UNIX_SEPARATOR : "") + LIVE_WALLPAPER_PATH_FIRST;
            return liveLockPath;
        }
        String liveLockPath2 = LIVE_WALLPAPER_DIR + (this.mCurrentUserId != 0 ? this.mCurrentUserId + VivoRemoteClipConstans.UNIX_SEPARATOR : "") + LIVE_WALLPAPER_PATH_SECOND;
        return liveLockPath2;
    }

    private String getLockTypeKey(int displayId) {
        if (displayId == this.defaultDisplayId) {
            return KEY_TYPE_LOCKSCREEN_FIRST;
        }
        return KEY_TYPE_LOCKSCREEN_SECOND;
    }

    private String getLastHolidayKey(int displayId) {
        if (displayId == this.defaultDisplayId) {
            return KEY_ID_LAST_HOLIDAY_FIRST;
        }
        return KEY_ID_LAST_HOLIDAY_SECOND;
    }

    private Bitmap getCachedLock(int displayId) {
        if (displayId == this.defaultDisplayId) {
            Bitmap cachedLock = this.mLockScreenMap.get(this.mCurrentUserId);
            return cachedLock;
        }
        Bitmap cachedLock2 = this.mLockScreenMapForSecond.get(this.mCurrentUserId);
        return cachedLock2;
    }

    private void setCachedLock(int displayId, Bitmap curLock) {
        if (displayId == this.defaultDisplayId) {
            this.mLockScreenMap.put(this.mCurrentUserId, curLock);
        } else {
            this.mLockScreenMapForSecond.put(this.mCurrentUserId, curLock);
        }
    }

    public void setLockScreen(int resId) throws Resources.NotFoundException, IOException {
        setLockScreen(resId, this.defaultDisplayId);
    }

    public void setLockScreen(Bitmap bitmap) throws Resources.NotFoundException, IOException {
        setLockScreen(bitmap, this.defaultDisplayId);
    }

    public void setStream(InputStream data) throws IOException {
        setStream(data, this.defaultDisplayId);
    }

    public Bitmap getLockScreen(boolean showHoliday) {
        return getLockScreen(showHoliday, this.defaultDisplayId);
    }

    public int getHolidayPaperResId(boolean showHoliday) {
        return getHolidayPaperResId(showHoliday, this.defaultDisplayId);
    }

    public void setWallpaperComponent(ComponentName name) {
        setWallpaperComponent(name, this.defaultDisplayId);
    }

    public boolean isLiveWallpaper() {
        return isLiveWallpaper(this.defaultDisplayId);
    }

    public boolean isWallpaperWhiteStyle(int x, int y, int width, int height) {
        return isWallpaperWhiteStyle(x, y, width, height, this.defaultDisplayId);
    }

    public Drawable getDefaultLockscreenDrawable() {
        return getDefaultLockscreenDrawable(this.defaultDisplayId);
    }

    public void changeCurLockBitmap() {
        changeCurLockBitmap(this.defaultDisplayId);
    }

    public void setLockScreen(int resId, int displayId) throws Resources.NotFoundException, IOException {
        setLockScreen(resId, displayId, 2);
    }

    public void setLockScreen(final int resId, final int displayId, final int which) throws Resources.NotFoundException, IOException {
        boolean isSpcecial;
        if (this.mWallpaperManager == null) {
            this.mWallpaperManager = (WallpaperManager) this.mContext.getSystemService("wallpaper");
        }
        int type = 0;
        if ((which & 64) != 0) {
            type = 0 | 64;
        }
        if ((which & 32) != 0) {
            type |= 32;
        }
        final int wallpaperType = type;
        if (this.mWallpaperManager == null) {
            isSpcecial = false;
        } else if (useMultiService() && which < 0) {
            boolean isSpcecial2 = this.mWallpaperManager.isSpecialWallpaper(true);
            isSpcecial = isSpcecial2;
        } else {
            boolean isSpcecial3 = this.mWallpaperManager.isSpecialWallpaper();
            isSpcecial = isSpcecial3;
        }
        if (isSpcecial && getWhichForCompatic(which) == 2) {
            this.mWallpaperManager.showOceanWallpaperDialog(new View.OnClickListener() { // from class: com.vivo.common.utils.VivoWallpaperManager.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) throws Resources.NotFoundException, IOException {
                    try {
                        int sysResId = resId;
                        int newWhich = 3;
                        if (VivoWallpaperManager.useMultiService()) {
                            if (which < 0) {
                                newWhich = -2147483645;
                            } else if (which > 1073741824) {
                                newWhich = 1073741827;
                            }
                        }
                        VivoWallpaperManager.this.mWallpaperManager.setResource(sysResId, newWhich | wallpaperType);
                        VivoWallpaperManager.this.setLockScreenCore(resId, displayId);
                    } catch (IOException ioException) {
                        ioException.printStackTrace();
                    }
                }
            });
            return;
        }
        setLockScreenCore(resId, displayId);
        if (!isSpcecial) {
            int newWhich = 2;
            if (useMultiService()) {
                if (which < 0) {
                    newWhich = -2147483646;
                } else if (which > 1073741824) {
                    newWhich = 1073741826;
                }
            }
            this.mWallpaperManager.setResource(resId, newWhich | wallpaperType);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setLockScreenCore(int resId, int displayId) throws Resources.NotFoundException, IOException {
        if (resId == -1) {
            return;
        }
        updateUserInfo();
        checkPermission();
        if (!isLockscreenSupportedAndAllowed()) {
            return;
        }
        VLog.v(TAG, "setLockScreen by resId : " + resId + " by userId " + this.mCurrentUserId);
        String lockPath = getLockPath(displayId);
        File lockFile = new File(lockPath);
        try {
            ParcelFileDescriptor fd = ParcelFileDescriptor.open(lockFile, 939524096);
            if (fd != null) {
                Runtime rt = Runtime.getRuntime();
                FileOutputStream fos = null;
                InputStream is = null;
                try {
                    String[] cmds = {"sh", "-c", "chmod 777 " + lockPath};
                    fos = new ParcelFileDescriptor.AutoCloseOutputStream(fd);
                    is = this.mResources.openRawResource(resId);
                    saveFile(is, fos);
                    rt.exec(cmds);
                    putIntToSettings(this.mContext, getLockTypeKey(displayId), 0);
                    FileDescriptor wallpaperFd = fos.getFD();
                    if (wallpaperFd != null) {
                        wallpaperFd.sync();
                    }
                    notifyCallbacksLocked(displayId, false);
                    FileUtils.closeQuietly(fos);
                    FileUtils.closeQuietly(is);
                } catch (Throwable th) {
                    FileUtils.closeQuietly(fos);
                    FileUtils.closeQuietly(is);
                    throw th;
                }
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    public void setLockScreen(Bitmap bitmap, int displayId) throws Resources.NotFoundException, IOException {
        setLockScreen(bitmap, displayId, 2);
    }

    public void setLockScreen(final Bitmap bitmap, final int displayId, final int which) throws Resources.NotFoundException, IOException {
        boolean isSpcecial;
        if (this.mWallpaperManager == null) {
            this.mWallpaperManager = (WallpaperManager) this.mContext.getSystemService("wallpaper");
        }
        int type = 0;
        if ((which & 64) != 0) {
            type = 0 | 64;
        }
        if ((which & 32) != 0) {
            type |= 32;
        }
        final int wallpaperType = type;
        if (this.mWallpaperManager == null) {
            isSpcecial = false;
        } else if (useMultiService() && which < 0) {
            boolean isSpcecial2 = this.mWallpaperManager.isSpecialWallpaper(true);
            isSpcecial = isSpcecial2;
        } else {
            boolean isSpcecial3 = this.mWallpaperManager.isSpecialWallpaper();
            isSpcecial = isSpcecial3;
        }
        if (isSpcecial && getWhichForCompatic(which) == 2) {
            this.mWallpaperManager.showOceanWallpaperDialog(new View.OnClickListener() { // from class: com.vivo.common.utils.VivoWallpaperManager.2
                @Override // android.view.View.OnClickListener
                public void onClick(View v) throws Resources.NotFoundException, IOException {
                    try {
                        if (bitmap == null) {
                            return;
                        }
                        Bitmap sysBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, false);
                        int newWhich = 3;
                        if (VivoWallpaperManager.useMultiService()) {
                            if (which < 0) {
                                newWhich = -2147483645;
                            } else if (which > 1073741824) {
                                newWhich = 1073741827;
                            }
                        }
                        VivoWallpaperManager.this.mWallpaperManager.setBitmap(sysBitmap, null, true, newWhich | wallpaperType);
                        VivoWallpaperManager.this.setLockScreenCore(bitmap, displayId);
                    } catch (IOException ioException) {
                        ioException.printStackTrace();
                    }
                }
            });
            return;
        }
        setLockScreenCore(bitmap, displayId);
        if (bitmap != null && !isSpcecial) {
            Bitmap sysLockBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, false);
            int newWhich = 2;
            if (useMultiService()) {
                if (which < 0) {
                    newWhich = -2147483646;
                } else if (which > 1073741824) {
                    newWhich = 1073741826;
                }
            }
            this.mWallpaperManager.setBitmap(sysLockBitmap, null, true, newWhich | wallpaperType);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setLockScreenCore(Bitmap bitmap, int displayId) throws Resources.NotFoundException, IOException {
        if (bitmap == null) {
            return;
        }
        updateUserInfo();
        checkPermission();
        if (!isLockscreenSupportedAndAllowed()) {
            return;
        }
        VLog.v(TAG, "setLockScreen by bitmap by userId " + this.mCurrentUserId);
        String lockPath = getLockPath(displayId);
        File lockFile = new File(lockPath);
        try {
            ParcelFileDescriptor fd = ParcelFileDescriptor.open(lockFile, 939524096);
            if (fd != null) {
                Runtime rt = Runtime.getRuntime();
                FileOutputStream fos = null;
                try {
                    SystemProperties.get("ro.product.model.bbk");
                    String[] cmds = {"sh", "-c", "chmod 777 " + lockPath};
                    fos = new ParcelFileDescriptor.AutoCloseOutputStream(fd);
                    bitmap.compress(Bitmap.CompressFormat.PNG, 90, fos);
                    rt.exec(cmds);
                    putIntToSettings(this.mContext, getLockTypeKey(displayId), 0);
                    FileDescriptor wallpaperFd = fos.getFD();
                    if (wallpaperFd != null) {
                        wallpaperFd.sync();
                    }
                    notifyCallbacksLocked(displayId, false);
                    fos.close();
                } catch (Throwable th) {
                    if (fos != null) {
                        fos.close();
                    }
                    throw th;
                }
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    public void setStream(InputStream data, int displayId) throws IOException {
        setStream(data, displayId, 2);
    }

    public void setStream(final InputStream data, int displayId, final int which) throws IOException {
        ByteArrayOutputStream cloneStream;
        int type = (which & 64) != 0 ? 0 | 64 : 0;
        if ((which & 32) != 0) {
            type |= 32;
        }
        final int wallpaperType = type;
        if (this.mWallpaperManager == null) {
            this.mWallpaperManager = (WallpaperManager) this.mContext.getSystemService("wallpaper");
        }
        boolean isSpcecial = false;
        if (this.mWallpaperManager != null) {
            if (useMultiService() && which < 0) {
                isSpcecial = this.mWallpaperManager.isSpecialWallpaper(true);
            } else {
                isSpcecial = this.mWallpaperManager.isSpecialWallpaper();
            }
        }
        VLog.v(TAG, "setStream 0 which =: " + which + "isSpcecial =" + isSpcecial + " wallpaperType =" + wallpaperType);
        if (isSpcecial && getWhichForCompatic(which) == 2) {
            this.mWallpaperManager.showOceanWallpaperDialog(new View.OnClickListener() { // from class: com.vivo.common.utils.VivoWallpaperManager.3
                @Override // android.view.View.OnClickListener
                public void onClick(View v) throws IOException {
                    ByteArrayOutputStream cloneStream2;
                    try {
                        if (data == null || (cloneStream2 = VivoWallpaperManager.cloneInputStream(data)) == null) {
                            return;
                        }
                        InputStream lockStream = new ByteArrayInputStream(cloneStream2.toByteArray());
                        InputStream sysStream = new ByteArrayInputStream(cloneStream2.toByteArray());
                        VivoWallpaperManager.this.setStreamCore(lockStream, VivoWallpaperManager.this.defaultDisplayId);
                        int newWhich = 3;
                        if (VivoWallpaperManager.useMultiService()) {
                            if (which < 0) {
                                newWhich = -2147483645;
                            } else if (which > 1073741824) {
                                newWhich = 1073741827;
                            }
                        }
                        int newWhich2 = newWhich | wallpaperType;
                        VLog.v(VivoWallpaperManager.TAG, "setStream 1 which =: " + which + "newWhich =" + newWhich2 + " wallpaperType =" + wallpaperType);
                        VivoWallpaperManager.this.mWallpaperManager.setStream(sysStream, null, true, newWhich2);
                    } catch (IOException ioException) {
                        ioException.printStackTrace();
                    }
                }
            });
            return;
        }
        if (data == null || (cloneStream = cloneInputStream(data)) == null) {
            return;
        }
        InputStream lockStream = new ByteArrayInputStream(cloneStream.toByteArray());
        setStreamCore(lockStream, this.defaultDisplayId);
        int newWhich = 2;
        if (useMultiService()) {
            if (which < 0) {
                newWhich = -2147483646;
            } else if (which > 1073741824) {
                newWhich = 1073741826;
            }
        }
        int newWhich2 = newWhich | wallpaperType;
        if (!isSpcecial) {
            InputStream sysLockStream = new ByteArrayInputStream(cloneStream.toByteArray());
            VLog.v(TAG, "setStream 1 which =: " + which + "newWhich =" + newWhich2 + " wallpaperType =" + wallpaperType);
            this.mWallpaperManager.setStream(sysLockStream, null, true, newWhich2);
        }
        VLog.v(TAG, "setStream 2 which =: " + which + "newWhich =" + newWhich2 + " wallpaperType =" + wallpaperType);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setStreamCore(InputStream data, int displayId) throws IOException {
        if (data == null) {
            return;
        }
        updateUserInfo();
        checkPermission();
        if (!isLockscreenSupportedAndAllowed()) {
            return;
        }
        VLog.v(TAG, "setLockScreen by stream by userId " + this.mCurrentUserId);
        String lockPath = getLockPath(displayId);
        File lockFile = new File(lockPath);
        try {
            ParcelFileDescriptor fd = ParcelFileDescriptor.open(lockFile, 939524096);
            if (fd != null) {
                Runtime rt = Runtime.getRuntime();
                FileOutputStream fos = null;
                try {
                    String[] cmds = {"sh", "-c", "chmod 777 " + lockPath};
                    fos = new ParcelFileDescriptor.AutoCloseOutputStream(fd);
                    saveFile(data, fos);
                    rt.exec(cmds);
                    putIntToSettings(this.mContext, getLockTypeKey(displayId), 0);
                    FileDescriptor wallpaperFd = fos.getFD();
                    if (wallpaperFd != null) {
                        wallpaperFd.sync();
                    }
                    notifyCallbacksLocked(displayId, false);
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

    public Bitmap getPowerSavingBitmap() {
        return getLockScreen(false, true, this.defaultDisplayId);
    }

    public Bitmap getPowerSavingBitmap(int displayId) {
        return getLockScreen(false, true, displayId);
    }

    public Bitmap getLockScreen(boolean showHoliday, int displayId) {
        return getLockScreen(showHoliday, false, displayId);
    }

    public Bitmap getLockScreen(boolean showHoliday, boolean forceShowPower, int displayId) {
        updateUserInfo();
        Bitmap bmp = null;
        int resId = getHolidayPaperResId(showHoliday, displayId);
        String lastHolidayKey = getLastHolidayKey(displayId);
        if (resId != -1 && !forceShowPower) {
            VLog.v(TAG, "getLockScreen resId = " + resId + ",mHolidayId = " + this.mHolidayId);
            if (this.mHolidayId != resId) {
                if (this.mHolidayBitmap != null && !this.mHolidayBitmap.isRecycled()) {
                    VLog.v(TAG, "recycle holiday old bitmap");
                    this.mHolidayBitmap = null;
                }
                this.mHolidayBitmap = BitmapFactory.decodeResource(this.mResources, resId);
                if (this.mHolidayBitmap != null) {
                    this.mHolidayId = resId;
                }
            }
            if (this.mHolidayBitmap != null && this.mHolidayBitmap.isRecycled()) {
                VLog.v(TAG, "getLockScreen mHolidayBitmap has been recycled.");
                this.mHolidayBitmap = BitmapFactory.decodeResource(this.mResources, resId);
                if (this.mHolidayBitmap != null) {
                    this.mHolidayId = resId;
                }
            }
            bmp = this.mHolidayBitmap;
            if (bmp == null) {
                VLog.v(TAG, "getLockScreen bmp null.");
            }
            if (bmp != null && this.mContext != null) {
                int lastHolidayPaperResId = getIntFromSettings(this.mContext, lastHolidayKey, -1);
                if (lastHolidayPaperResId != resId) {
                    notifyCallbacksLocked(displayId, !this.mSettingFailed);
                    putIntToSettings(this.mContext, lastHolidayKey, resId);
                }
            }
        } else {
            boolean on = SystemProperties.getBoolean("sys.super_power_save", false);
            if (on) {
                if (this.mPowerSavingBitmap == null || this.mPowerSavingBitmap.isRecycled()) {
                    this.mPowerSavingBitmap = BitmapFactory.decodeResource(this.mResources, 50465678);
                }
                if (this.mPowerSavingBitmap != null && !this.mPowerSavingBitmap.isRecycled()) {
                    if (this.mContext != null) {
                        int lastHolidayPaperResId2 = getIntFromSettings(this.mContext, lastHolidayKey, -1);
                        if (lastHolidayPaperResId2 != 50465678) {
                            notifyCallbacksLocked(displayId, !this.mSettingFailed);
                            putIntToSettings(this.mContext, lastHolidayKey, 50465678);
                        }
                    }
                    return this.mPowerSavingBitmap;
                }
            } else if (this.mContext != null) {
                int lastHolidayPaperResId3 = getIntFromSettings(this.mContext, lastHolidayKey, -1);
                if (lastHolidayPaperResId3 != -1) {
                    notifyCallbacksLocked(displayId, !this.mSettingFailed);
                    putIntToSettings(this.mContext, lastHolidayKey, -1);
                }
            }
        }
        if (bmp == null) {
            if (this.mHolidayBitmap != null && !this.mHolidayBitmap.isRecycled()) {
                VLog.v(TAG, "set null holiday bitmap, because isn't holiday.");
                this.mHolidayBitmap = null;
                this.mHolidayId = -1;
            }
            if (this.mPowerSavingBitmap != null && !this.mPowerSavingBitmap.isRecycled()) {
                VLog.v(TAG, "set null mPowerSavingBitmap, because isn't Power Saving mode.");
                this.mPowerSavingBitmap = null;
            }
            synchronized (this.mLock) {
                bmp = getCurLockBitmap(displayId);
            }
        }
        return bmp;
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

    public synchronized int getHolidayPaperResId(boolean showHoliday, int displayId) {
        updateUserInfo();
        if (FtBuild.isOverSeas()) {
            return -1;
        }
        if (!showHoliday) {
            int enable = getIntFromSettings(this.mContext, "change_holiday_wallpaper_enable", 1);
            if (enable != 1) {
                VLog.d(TAG, "change_holiday_wallpaper_enable != 1");
                return -1;
            }
        }
        File file = new File(getLockPath(displayId));
        long lastmodify = file.lastModified();
        Lunar lunar = Lunar.getDefault();
        int resId = getHolidayIdForFold(lastmodify, lunar, displayId);
        if (resId != -1) {
            Lunar.LastDayIsHoliday = true;
            file.setLastModified(1L);
            VLog.d(TAG, "getHolidayPaper success");
        } else {
            VLog.d(TAG, "getHolidayPaper fail");
        }
        return resId;
    }

    private Bitmap getCurLockBitmap(int displayId) throws Resources.NotFoundException, IOException {
        File file;
        Bitmap lockscreen = null;
        Bitmap tmpScreenBitmap = getCachedLock(displayId);
        if (this.mSupportCache) {
            if (tmpScreenBitmap != null && tmpScreenBitmap.isRecycled()) {
                VLog.v(TAG, "mLockScreenBitmap have recycle,get again.");
                tmpScreenBitmap = null;
                setCachedLock(displayId, null);
            }
            if (tmpScreenBitmap != null) {
                VLog.v(TAG, "reuse cache");
                lockscreen = tmpScreenBitmap;
            }
        }
        if (lockscreen == null) {
            boolean isLive = isLiveWallpaper(displayId);
            if (isLive) {
                file = new File(getLiveLockPath(displayId));
            } else {
                file = new File(getLockPath(displayId));
            }
            if (!file.exists()) {
                file = new File("/data/data/com.android.settings/lock/lockScreenWallpaper");
            }
            if (file.exists()) {
                try {
                    VLog.v(TAG, "isLiveWallpaper = " + isLive);
                    if (isLive) {
                        lockscreen = getCurrentLockscreenLiveWallPaper(this.mContext, displayId);
                    } else {
                        lockscreen = getCurrentLockscreenLocked(this.mContext, displayId);
                    }
                } catch (OutOfMemoryError e) {
                    VLog.w(TAG, "No memory load current wallpaper", e);
                }
            }
            if (lockscreen == null) {
                try {
                    lockscreen = getDefaultLockscreenLocked(this.mContext, displayId);
                } catch (OutOfMemoryError e2) {
                    VLog.w(TAG, "No memory load default wallpaper", e2);
                }
                if (this.mWallpaperManager == null) {
                    this.mWallpaperManager = (WallpaperManager) this.mContext.getSystemService("wallpaper");
                }
                if (this.mWallpaperManager != null && this.mWallpaperManager.isFoldable()) {
                    lockscreen = WallpaperManager.getCropedBitmapForFold(lockscreen, this.mContext);
                }
            }
            if (this.mSupportCache) {
                setCachedLock(displayId, lockscreen);
            }
        }
        return lockscreen;
    }

    public void changeCurLockBitmap(int displayId) {
        VLog.v(TAG, "lockscreen wallpaper changed, forget mLockScreenBitmap");
        updateUserInfo();
        setCachedLock(displayId, null);
    }

    public void setOnCheckedChangeLockbgListener(OnCheckedChangeLockbgListener listener) {
        this.mCheckedChangeLockbgListener = listener;
    }

    public void showDialog() {
        VLog.v(TAG, "showDialog");
        updateUserInfo();
        int lockscreen_id = getIntFromSettings(this.mContext, "lock_screen_theme_id", 100);
        if (lockscreen_id < 0) {
            int tradition_id = getIntFromSettings(this.mContext, "lock_screen_theme_tradition_id", 0);
            if (Float.valueOf(SystemProperties.get("ro.vivo.os.version")).floatValue() >= 15.0f || (FtBuild.isOverSeas() && FtBuild.getRomVersion() >= 6.0f)) {
                Uri keyguardUri = Uri.parse("content://com.vivo.keyguard.keyguardstyle");
                Bundle bundle = new Bundle();
                bundle.putString("type", "keyguard_style_id");
                bundle.putInt("keyguard_style_id", tradition_id);
                this.mContext.getContentResolver().update(keyguardUri, new ContentValues(), bundle);
            } else {
                putIntToSettings(this.mContext, "lock_screen_theme_id", tradition_id);
            }
            if (this.mCheckedChangeLockbgListener != null) {
                this.mCheckedChangeLockbgListener.onCheckedChanged(true);
                return;
            }
            return;
        }
        if (this.mCheckedChangeLockbgListener != null) {
            this.mCheckedChangeLockbgListener.onCheckedChanged(true);
        }
    }

    private void registerSetLockbgDialogReceiver() {
        IntentFilter filter = new IntentFilter();
        filter.addAction("com.android.intent.bbk_setlockbg_return");
        this.mContext.registerReceiver(this.mSetLockbgReceiver, filter);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unregisterSetLockbgDialogReceiver() {
        this.mContext.unregisterReceiver(this.mSetLockbgReceiver);
    }

    public boolean isLockScreenWhiteStyle(int x, int y, int width, int height) {
        VLog.v(TAG, "isLockScreenWhiteStyle == " + x + ", " + y + ", " + width + ", " + height);
        Bitmap lockscreen = getLockScreen(false);
        if (lockscreen == null) {
            VLog.v(TAG, "Fail to getLockScreen!!!");
            return false;
        }
        Bitmap bm = checkWallpaperSize(lockscreen, x, y, width, height);
        if (bm == null) {
            VLog.v(TAG, "Fail to createBitmap!!!");
            return false;
        }
        boolean isWite = BitmapUtils.isBitmapWhiteStyle(bm);
        VLog.v(TAG, "isLockScreenWhiteStyle==result:" + isWite);
        return isWite;
    }

    public boolean isWallpaperWhiteStyle(int x, int y, int width, int height, int displayId) {
        Bitmap wallpaperBitmap;
        VLog.v(TAG, "isWallpaperWhiteStyle == " + x + ", " + y + ", " + width + ", " + height);
        if (this.mWallpaperManager == null) {
            this.mWallpaperManager = (WallpaperManager) this.mContext.getSystemService("wallpaper");
        }
        if (this.mWallpaperManager != null) {
            VLog.v(TAG, " isWallpaperWhiteStyle getWallpaperInfo() = " + this.mWallpaperManager.getWallpaperInfo());
            if (this.mWallpaperManager.getWallpaperInfo() == null) {
                VLog.v(TAG, "isWallpaperWhiteStyle==static wallpaper");
                Bitmap wallpaperBitmap2 = this.mWallpaperManager.getBitmap();
                wallpaperBitmap = wallpaperBitmap2;
            } else {
                VLog.v(TAG, "isWallpaperWhiteStyle==live wallpaper");
                File file = new File(getLiveLockPath(displayId));
                if (!file.exists()) {
                    VLog.v(TAG, "Fail to get background of live wallpaper");
                } else {
                    try {
                        wallpaperBitmap = BitmapFactory.decodeFile(getLiveLockPath(displayId));
                    } catch (OutOfMemoryError e) {
                        VLog.w(TAG, "Can't decode file", e);
                    }
                }
                wallpaperBitmap = null;
            }
            if (wallpaperBitmap == null) {
                VLog.v(TAG, "Fail to get wallpaper!!!");
                return false;
            }
            Bitmap bm = checkWallpaperSize(wallpaperBitmap, x, y, width, height);
            if (bm == null) {
                VLog.v(TAG, "Fail to createBitmap!!!");
                return false;
            }
            DisplayMetrics metric = new DisplayMetrics();
            WindowManager wm = (WindowManager) this.mContext.getSystemService("window");
            Display display = wm.getDefaultDisplay();
            display.getMetrics(metric);
            float density = metric.density;
            boolean isWite = BitmapUtils.isBitmapWhiteStyle(bm, 0, 0, width, height, density);
            VLog.v(TAG, "isWallpaperWhiteStyle == :" + isWite);
            return isWite;
        }
        VLog.v(TAG, "Fail to get wallpaper service");
        return false;
    }

    public int getKeyguardGrayValue(int x, int y, int width, int height) {
        VLog.v(TAG, "getKeyguardGrayValue == " + x + ", " + y + ", " + width + ", " + height);
        int value = 0;
        Bitmap lockscreen = getLockScreen(false);
        if (lockscreen == null) {
            VLog.v(TAG, "Fail to getLockScreen!!!");
            return 0;
        }
        Bitmap bm = checkWallpaperSize(lockscreen, x, y, width, height);
        if (bm != null) {
            value = BitmapUtils.getGrayValue(bm);
        }
        VLog.v(TAG, "getKeyguardGrayValue=" + value);
        return value;
    }

    public Bitmap checkWallpaperSize(Bitmap wallpaperBitmap, int x, int y, int width, int height) {
        Bitmap wallpaperBitmap2;
        try {
            if (width == wallpaperBitmap.getWidth() && height == wallpaperBitmap.getHeight()) {
                return wallpaperBitmap;
            }
            int screenWidth = this.mContext.getResources().getDisplayMetrics().widthPixels;
            DisplayMetrics metrics = new DisplayMetrics();
            ((WindowManager) this.mContext.getSystemService("window")).getDefaultDisplay().getRealMetrics(metrics);
            int screenHeight = metrics.heightPixels;
            VLog.i(TAG, "checkWallpaperSize  screenWidth:" + screenWidth + " screenHeight:" + screenHeight + " wWidth:" + wallpaperBitmap.getWidth() + " wHeight:" + wallpaperBitmap.getHeight());
            if (screenWidth > wallpaperBitmap.getWidth() || screenHeight > wallpaperBitmap.getHeight()) {
                VLog.v(TAG, "Need scale up wallpaper");
                float xScale = screenWidth / wallpaperBitmap.getWidth();
                float yScale = screenHeight / wallpaperBitmap.getHeight();
                Matrix matrix = new Matrix();
                matrix.setScale(xScale, yScale);
                VLog.v(TAG, "Befor scaling, old bitmap width: " + wallpaperBitmap.getWidth() + " , height: " + wallpaperBitmap.getHeight() + " xScale:" + xScale + " yScale:" + yScale);
                wallpaperBitmap2 = Bitmap.createBitmap(wallpaperBitmap, 0, 0, wallpaperBitmap.getWidth(), wallpaperBitmap.getHeight(), matrix, true);
                try {
                    VLog.v(TAG, "After scaling, new bitmap width: " + wallpaperBitmap2.getWidth() + " , height: " + wallpaperBitmap2.getHeight());
                } catch (Exception e) {
                    e = e;
                    e.printStackTrace();
                    return null;
                }
            } else {
                wallpaperBitmap2 = wallpaperBitmap;
            }
            if (x + width <= wallpaperBitmap2.getWidth() && y + height <= wallpaperBitmap2.getHeight()) {
                if (wallpaperBitmap2.isRecycled()) {
                    VLog.v(TAG, "wallpaperBitmap is Recycled ");
                    return null;
                }
                Bitmap bm = Bitmap.createBitmap(wallpaperBitmap2, x, y, width, height);
                return bm;
            }
            VLog.v(TAG, "params error for createBitmap");
            return null;
        } catch (Exception e2) {
            e = e2;
        }
    }

    public void clear() throws IOException {
        updateUserInfo();
        File file = new File(getLockPath(0));
        if (!file.exists()) {
            VLog.v(TAG, "Lockscreen wallpaper file do not exist, so no need to reset.");
        } else {
            VLog.v(TAG, "clear lockscreen wallpaper");
            file.delete();
        }
    }

    private Bitmap getCurrentLockscreenLocked(Context context, int displayId) throws IOException {
        String lockPath = getLockPath(displayId);
        try {
            File file = new File(lockPath);
            int callingUid = Binder.getCallingUid();
            int callingPid = Binder.getCallingPid();
            VLog.i(TAG, "getCurrentLockscreenLocked callingUid:" + callingUid + " callingPid:" + callingPid + " LOCK_PATH:" + lockPath);
            VLog.i(TAG, "" + file + " " + file.lastModified() + " canWrite:" + file.canWrite() + " exists:" + file.exists() + " canRead:" + file.canRead() + " canExecute:" + file.canExecute());
            if (!file.canRead() || !file.canWrite()) {
                try {
                    VivoDmServiceProxy vivoDmSrvProxy = VivoDmServiceProxy.asInterface(ServiceManager.getService("vivo_daemon.service"));
                    VLog.d(TAG, "vivoDmSrvProxy = " + vivoDmSrvProxy);
                    if (vivoDmSrvProxy != null) {
                        String re = vivoDmSrvProxy.runShellWithResult("chmod 777 " + lockPath);
                        VLog.d(TAG, "result:" + re);
                    }
                } catch (Exception e) {
                    VLog.e(TAG, "get vivo_daemon.service failed");
                }
            }
            VLog.i(TAG, "" + file + " " + file.lastModified() + " canWrite:" + file.canWrite() + " exists:" + file.exists() + " canRead:" + file.canRead() + " canExecute:" + file.canExecute());
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        ParcelFileDescriptor fd = null;
        try {
            File file2 = new File(lockPath);
            if (file2.exists()) {
                if (!file2.canRead() || !file2.canWrite()) {
                    Runtime runtime = Runtime.getRuntime();
                    try {
                        runtime.exec("chmod 777 /data/bbkcore/lockscreen");
                    } catch (IOException e3) {
                        VLog.w(TAG, "IOException", e3);
                    }
                }
                fd = ParcelFileDescriptor.open(file2, 805306368);
            }
        } catch (FileNotFoundException e4) {
            VLog.w(TAG, "Error setting wallpaper", e4);
        } catch (Exception e5) {
            e5.printStackTrace();
        }
        if (fd != null) {
            try {
                try {
                    VLog.v(TAG, "getCurrentLockscreenLocked");
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    Bitmap bm = BitmapFactory.decodeFileDescriptor(fd.getFileDescriptor(), null, options);
                    try {
                        fd.close();
                    } catch (IOException e6) {
                    }
                    return bm;
                } catch (OutOfMemoryError e7) {
                    VLog.w(TAG, "Can't decode file", e7);
                    try {
                        fd.close();
                    } catch (IOException e8) {
                    }
                }
            } finally {
            }
        }
        return null;
    }

    private Bitmap getCurrentLockscreenLiveWallPaper(Context context, int displayId) throws IOException {
        VLog.v(TAG, "start getCurrentLockscreenLiveWallPaper");
        ParcelFileDescriptor fd = null;
        try {
            String livePath = getLiveLockPath(displayId);
            File file = new File(livePath);
            if (file.exists()) {
                Runtime runtime = Runtime.getRuntime();
                try {
                    runtime.exec("chmod 777 " + livePath);
                } catch (IOException e) {
                    VLog.w(TAG, "IOException", e);
                }
                fd = ParcelFileDescriptor.open(file, 805306368);
            }
        } catch (FileNotFoundException e2) {
            VLog.w(TAG, "Error setting wallpaper", e2);
        }
        if (fd != null) {
            try {
                try {
                    VLog.v(TAG, "getCurrentLockscreenLiveWallPaper");
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    Bitmap bm = BitmapFactory.decodeFileDescriptor(fd.getFileDescriptor(), null, options);
                    return bm;
                } catch (OutOfMemoryError e3) {
                    VLog.w(TAG, "Can't decode file", e3);
                    try {
                        fd.close();
                    } catch (IOException e4) {
                    }
                }
            } finally {
                try {
                    fd.close();
                } catch (IOException e5) {
                }
            }
        }
        return null;
    }

    private Bitmap getDefaultLockscreenLocked(Context context, int displayId) throws Resources.NotFoundException, IOException {
        InputStream is = getSpecificWallpaper();
        if (is == null) {
            if (displayId == 0) {
                is = context.getResources().openRawResource(17366784);
            } else {
                is = context.getResources().openRawResource(17366817);
            }
        }
        if (is != null) {
            try {
                try {
                    VLog.v(TAG, "getDefaultLockscreenLocked");
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    Bitmap bm = BitmapFactory.decodeStream(is, null, options);
                    return bm;
                } catch (OutOfMemoryError e) {
                    VLog.w(TAG, "Can't decode stream", e);
                    try {
                        is.close();
                    } catch (IOException e2) {
                    }
                }
            } finally {
                try {
                    is.close();
                } catch (IOException e3) {
                }
            }
        }
        return null;
    }

    public Drawable getDefaultLockscreenDrawable(int displayId) throws Resources.NotFoundException, IOException {
        updateUserInfo();
        Bitmap bm = getDefaultLockscreenLocked(this.mContext, displayId);
        if (bm != null) {
            Drawable dr = new BitmapDrawable(this.mContext.getResources(), bm);
            dr.setDither(false);
            return dr;
        }
        if (this.mResources != null) {
            return this.mResources.getDrawable(17366784);
        }
        return null;
    }

    private void notifyCallbacksLocked(int displayId, boolean sendBroadcast) {
        if (this.mContext != null) {
            if (sendBroadcast) {
                Intent intent = new Intent();
                if (displayId == 0) {
                    intent.setAction("com.mediatek.lockscreen.action.WALLPAPER_SET.DONE");
                } else {
                    intent.setAction("com.mediatek.lockscreen.action.WALLPAPER_SET.DONE.SECOND_DISPLAY");
                }
                try {
                    this.mContext.sendBroadcastAsUser(intent, UserHandle.of(this.mCurrentUserId));
                } catch (Exception e) {
                }
            }
            changeCurLockBitmap(displayId);
        }
    }

    private int getIntFromSettings(Context context, String key, int defValue) {
        int result;
        this.mSettingFailed = false;
        if (context == null || key == null) {
            VLog.v(TAG, "params errors");
            putSettingFailed(key);
            return defValue;
        }
        try {
            result = Settings.System.getIntForUser(context.getContentResolver(), key, defValue, this.mCurrentUserId);
        } catch (Exception e) {
            VLog.w(TAG, "Can't get int from settings : " + key, e);
            result = defValue;
        }
        if (result == defValue) {
            putSettingFailed(key);
        }
        return result;
    }

    private void putIntToSettings(Context context, String key, int value) {
        if (context == null || key == null) {
            VLog.v(TAG, "params errors");
            return;
        }
        try {
            Settings.System.putIntForUser(context.getContentResolver(), key, value, this.mCurrentUserId);
        } catch (Exception e) {
            VLog.w(TAG, "Can't write to settings : " + key, e);
        }
    }

    public void setWallpaperComponent(ComponentName name, int displayId) {
        setWallpaperComponent(name, displayId, 3);
    }

    public void setWallpaperComponent(ComponentName name, int displayId, int which) {
        updateUserInfo();
        this.mWhich = which;
        VLog.v(TAG, "setWallpaperComponent name=" + name + " which=" + this.mWhich + " by userId " + this.mCurrentUserId);
        putIntToSettings(this.mContext, getLockTypeKey(displayId), 1);
    }

    public boolean isLiveWallpaper(int displayId) {
        VLog.v(TAG, "isLiveWallpaper");
        updateUserInfo();
        int resId = getHolidayPaperResId(false, displayId);
        if (resId == -1) {
            boolean on = SystemProperties.getBoolean("sys.super_power_save", false);
            if (on) {
                VLog.v(TAG, "isLiveWallpaper == is super power save");
                return false;
            }
            String key = getLockTypeKey(displayId);
            int type = getIntFromSettings(this.mContext, key, 0);
            VLog.v(TAG, "getTypeOfLockscreen() = " + type);
            if (type != 1 || !isHomeUsingLivewalpaper()) {
                return false;
            }
            return true;
        }
        VLog.v(TAG, "isLiveWallpaper == is holiday");
        return false;
    }

    private boolean isHomeUsingLivewalpaper() {
        WallpaperInfo info;
        VLog.v(TAG, "isHomeUsingLivewalpaper");
        boolean isLive = false;
        if (this.mWallpaperManager == null) {
            this.mWallpaperManager = (WallpaperManager) this.mContext.getSystemService("wallpaper");
        }
        if (this.mWallpaperManager != null) {
            if (!this.mWallpaperManager.isLockscreenLiveWallpaperEnabled() || (info = this.mWallpaperManager.getWallpaperInfo(2, this.mCurrentUserId)) == null || ((this.mWhich & 1) != 0 && (this.mWhich & 2) != 0)) {
                info = this.mWallpaperManager.getWallpaperInfo(1, this.mCurrentUserId);
            }
            VLog.v(TAG, "info = " + info);
            isLive = info != null;
        }
        VLog.v(TAG, "isHomeUsingLivewalpaper isLive = " + isLive);
        return isLive;
    }

    private InputStream getSpecificWallpaper() {
        String lockProp;
        InputStream wallpaperStrem;
        AbsVivoVgcManager vivoVgcManager = VivoFrameworkFactory.getFrameworkFactoryImpl() != null ? VivoFrameworkFactory.getFrameworkFactoryImpl().getVivoVgcManager() : null;
        String srcPath = null;
        if (vivoVgcManager == null || !vivoVgcManager.isVgcActivated()) {
            VLog.w(TAG, "getVivoVgcManager fail, vivoVgcManager = " + vivoVgcManager);
        } else {
            srcPath = vivoVgcManager.getFile("lockscreen_file_path", "");
        }
        VLog.d(TAG, "getVivoVgcDefaultLockScreen, srcPath = " + srcPath);
        if (!TextUtils.isEmpty(srcPath)) {
            File file = new File(srcPath);
            if (file.exists()) {
                try {
                    return new FileInputStream(file);
                } catch (IOException e) {
                }
            }
        }
        int userid = ActivityManager.getCurrentUser();
        VLog.d(TAG, "getSpecificWallpaper userid = " + userid);
        if (userid == 0) {
            lockProp = PROP_LOCK_WALLPAPER;
        } else {
            lockProp = "ro.config.lock.wallpaper.subuser";
        }
        String path = SystemProperties.get(lockProp);
        if (!TextUtils.isEmpty(path)) {
            File file2 = new File(path);
            if (file2.exists()) {
                try {
                    return new FileInputStream(file2);
                } catch (Exception e2) {
                }
            }
        }
        String prop = SystemProperties.get("persist.sys.theme.color", "undefine");
        VLog.d("multiTheme", "propLock = " + prop);
        if (!"undefine".equals(prop)) {
            String wallpaperFilePath = "/system/etc/custom/papercolor/" + prop + "/default_lockscreen.png";
            VLog.d("multiTheme", "wallpaperFilePathLock = " + wallpaperFilePath);
            if (!TextUtils.isEmpty(wallpaperFilePath)) {
                File file3 = new File(wallpaperFilePath);
                if (file3.exists()) {
                    try {
                        return new FileInputStream(file3);
                    } catch (IOException e3) {
                    }
                }
            }
        }
        String deviceName = SystemProperties.get("ro.vivo.project", "unknow");
        if (deviceName != null && "PD1624F_EX".equalsIgnoreCase(deviceName)) {
            try {
                String lcmIDStr = readLcmIDFromLocalFile();
                if (lcmIDStr != null && lcmIDStr.equals("01") && checkFileIsValid("system/etc/wallpaper_black_default_belt.png") && (wallpaperStrem = generateCustomDefaultLockScreen("system/etc/wallpaper_black_default_belt.png")) != null) {
                    VLog.i(TAG, "Device is black, will return black lockscreen!");
                    return wallpaperStrem;
                }
            } catch (Exception e4) {
                VLog.w(TAG, "custom default lockscreen catch exception " + e4.toString());
            }
        } else if (checkIsNeedConfigSpecialWallpaper(deviceName)) {
            try {
                InputStream wallpaperStrem2 = handleCreateDefaultWallpaper(readLcmIDFromLocalFile());
                if (wallpaperStrem2 != null) {
                    return wallpaperStrem2;
                }
            } catch (Exception e5) {
                e5.printStackTrace();
            }
        }
        VLog.i(TAG, "return original default lockscreen");
        return null;
    }

    /*  JADX ERROR: JadxRuntimeException in pass: RegionMakerVisitor
        jadx.core.utils.exceptions.JadxRuntimeException: Can't find top splitter block for handler:B:30:0x0071
        	at jadx.core.utils.BlockUtils.getTopSplitterForHandler(BlockUtils.java:1178)
        	at jadx.core.dex.visitors.regions.maker.ExcHandlersRegionMaker.collectHandlerRegions(ExcHandlersRegionMaker.java:53)
        	at jadx.core.dex.visitors.regions.maker.ExcHandlersRegionMaker.process(ExcHandlersRegionMaker.java:38)
        	at jadx.core.dex.visitors.regions.RegionMakerVisitor.visit(RegionMakerVisitor.java:27)
        */
    private static java.lang.String readLcmIDFromLocalFile() throws java.io.IOException {
        /*
            java.io.File r0 = new java.io.File
            java.lang.String r1 = "sys/lcm/lcm_color"
            r0.<init>(r1)
            boolean r1 = r0.exists()
            if (r1 == 0) goto L7b
            r1 = 0
            java.io.BufferedReader r2 = new java.io.BufferedReader     // Catch: java.lang.Throwable -> L65 java.io.IOException -> L67
            java.io.FileReader r3 = new java.io.FileReader     // Catch: java.lang.Throwable -> L65 java.io.IOException -> L67
            r3.<init>(r0)     // Catch: java.lang.Throwable -> L65 java.io.IOException -> L67
            r2.<init>(r3)     // Catch: java.lang.Throwable -> L65 java.io.IOException -> L67
            r1 = r2
            r2 = 0
            r3 = 0
        L1d:
            java.lang.String r4 = r1.readLine()     // Catch: java.lang.Throwable -> L65 java.io.IOException -> L67
            r3 = r4
            if (r4 == 0) goto L2e
            if (r3 == 0) goto L1d
            int r4 = r3.length()     // Catch: java.lang.Throwable -> L65 java.io.IOException -> L67
            if (r4 <= 0) goto L1d
            r2 = r3
            goto L1d
        L2e:
            java.lang.String r4 = "VivoWallpaperManager"
            java.lang.StringBuilder r5 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L65 java.io.IOException -> L67
            r5.<init>()     // Catch: java.lang.Throwable -> L65 java.io.IOException -> L67
            java.lang.String r6 = " lcmIDStr:"
            java.lang.StringBuilder r5 = r5.append(r6)     // Catch: java.lang.Throwable -> L65 java.io.IOException -> L67
            java.lang.StringBuilder r5 = r5.append(r2)     // Catch: java.lang.Throwable -> L65 java.io.IOException -> L67
            java.lang.String r6 = " readStr:"
            java.lang.StringBuilder r5 = r5.append(r6)     // Catch: java.lang.Throwable -> L65 java.io.IOException -> L67
            java.lang.StringBuilder r5 = r5.append(r3)     // Catch: java.lang.Throwable -> L65 java.io.IOException -> L67
            java.lang.String r5 = r5.toString()     // Catch: java.lang.Throwable -> L65 java.io.IOException -> L67
            com.vivo.common.utils.VLog.i(r4, r5)     // Catch: java.lang.Throwable -> L65 java.io.IOException -> L67
            if (r2 == 0) goto L60
            int r4 = r2.length()     // Catch: java.lang.Throwable -> L65 java.io.IOException -> L67
            if (r4 <= 0) goto L60
        L5a:
            r1.close()     // Catch: java.io.IOException -> L5e
            goto L5f
        L5e:
            r4 = move-exception
        L5f:
            return r2
        L60:
            r1.close()     // Catch: java.io.IOException -> L71
            goto L70
        L65:
            r2 = move-exception
            goto L73
        L67:
            r2 = move-exception
            r2.printStackTrace()     // Catch: java.lang.Throwable -> L65
            if (r1 == 0) goto L7b
            r1.close()     // Catch: java.io.IOException -> L71
        L70:
            goto L7b
        L71:
            r2 = move-exception
            goto L70
        L73:
            if (r1 == 0) goto L7a
            r1.close()     // Catch: java.io.IOException -> L79
            goto L7a
        L79:
            r3 = move-exception
        L7a:
            throw r2
        L7b:
            java.lang.String r1 = "unknow"
            return r1
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.common.utils.VivoWallpaperManager.readLcmIDFromLocalFile():java.lang.String");
    }

    private static boolean checkFileIsValid(String wallpaperPath) {
        if (wallpaperPath == null) {
            return false;
        }
        File wallpaperFile = new File(wallpaperPath);
        if (!wallpaperFile.exists()) {
            return false;
        }
        return true;
    }

    private static InputStream generateCustomDefaultLockScreen(String wallpaperPath) {
        File wallpaperFile = new File(wallpaperPath);
        if (wallpaperFile.exists()) {
            try {
                return new FileInputStream(wallpaperFile);
            } catch (IOException e) {
                VLog.e(TAG, "generate default wallpaper catch exception " + e.toString());
                return null;
            }
        }
        return null;
    }

    private static boolean checkIsNeedConfigSpecialWallpaper(String projectName) {
        if (projectName != null) {
            try {
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (!projectName.equals("")) {
                Iterator<String> it = SPECIAL_PROJ_NAME.iterator();
                while (it.hasNext()) {
                    String temp = it.next();
                    if (temp.equalsIgnoreCase(projectName)) {
                        VLog.i(TAG, "" + projectName + ", will config special default lockscreen.");
                        return true;
                    }
                }
                return false;
            }
        }
        return false;
    }

    private static InputStream handleCreateDefaultWallpaper(String lcmID) {
        InputStream wallpaperStrem;
        if (lcmID == null || lcmID.equals("")) {
            return null;
        }
        String wallpaperFilePath = null;
        if (lcmID.equals("00") || lcmID.equals("01") || lcmID.equals("02")) {
            wallpaperFilePath = "system/etc/custom/panel_color/default_lockscreen_" + lcmID + ".png";
        } else {
            VLog.w(TAG, "Current id " + lcmID + " is not support.");
        }
        VLog.i(TAG, "config default lockscreen " + wallpaperFilePath + " for lcmId " + lcmID);
        if (!checkFileIsValid(wallpaperFilePath) || (wallpaperStrem = generateCustomDefaultLockScreen(wallpaperFilePath)) == null) {
            return null;
        }
        VLog.i(TAG, "Custom device lockscreen ");
        return wallpaperStrem;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static ByteArrayOutputStream cloneInputStream(InputStream input) throws IOException {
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
        }
    }

    private static int getWhichForCompatic(int which) {
        return which & 1073741823;
    }

    public static int getFolderUserId(int userId) {
        return 1073741824 | userId;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean useMultiService() {
        return "foldable".equals(FtDeviceInfo.getDeviceType());
    }

    private int getHolidayIdForFold(long vivoModified, Lunar lunar, int displayId) {
        int resId;
        int resId2 = -1;
        if (this.mWallpaperManager == null) {
            this.mWallpaperManager = (WallpaperManager) this.mContext.getSystemService("wallpaper");
        }
        IWallpaperManager iWallpaperManager = this.mWallpaperManager.getIWallpaperManager();
        if (this.mWallpaperManager == null || !useMultiService() || iWallpaperManager == null) {
            return lunar.getHolidayId(vivoModified);
        }
        try {
            if (iWallpaperManager.isSystemAsLockWallpaper(false)) {
                long lastModified = this.mWallpaperManager.getWallpaperFileLastModifyTime(1, this.mContext.getUserId());
                resId = lunar.getHolidayId(lastModified, displayId);
            } else {
                long lastModified2 = this.mWallpaperManager.getWallpaperFileLastModifyTime(2, this.mContext.getUserId());
                resId = lunar.getHolidayId(lastModified2, displayId);
            }
        } catch (Exception e) {
            VLog.w(TAG, "getLastLockWallpaperModified ", e);
        }
        if (resId == -1) {
            VLog.w(TAG, "getLastLockWallpaperModified inner resId= " + resId);
            return resId;
        }
        if (iWallpaperManager.isSystemAsLockWallpaper(true)) {
            long lastModified3 = this.mWallpaperManager.getWallpaperFileLastModifyTime(1, getFolderUserId(this.mContext.getUserId()));
            resId2 = lunar.getHolidayId(lastModified3, displayId);
        } else {
            long lastModified4 = this.mWallpaperManager.getWallpaperFileLastModifyTime(2, getFolderUserId(this.mContext.getUserId()));
            resId2 = lunar.getHolidayId(lastModified4, displayId);
        }
        if (resId2 == -1) {
            VLog.w(TAG, "getLastLockWallpaperModified out resId= " + resId2);
            return resId2;
        }
        return resId2;
    }

    public boolean migrateLockscreenWallpaper(int displayId) throws IOException {
        if (this.mWallpaperManager == null) {
            this.mWallpaperManager = (WallpaperManager) this.mContext.getSystemService("wallpaper");
        }
        File lockScreen = new File(getLockPath(displayId));
        if (this.mWallpaperManager == null || !lockScreen.exists()) {
            return false;
        }
        if (this.mWallpaperManager.getWallpaperFile(2) == null || this.mWallpaperManager.getWallpaperFileLastModifyTime(2, this.mContext.getUserId()) < lockScreen.lastModified()) {
            try {
                Bitmap lockBitmap = getCurrentLockscreenLocked(this.mContext, displayId);
                if (lockBitmap != null) {
                    this.mWallpaperManager.setBitmap(lockBitmap, null, true, 2);
                    return true;
                }
            } catch (Exception e) {
                VLog.w(TAG, "migrateLockscreenWallpaper ", e);
            }
        }
        return false;
    }

    public void migrateLockscreenWallpaper() throws IOException {
        migrateLockscreenWallpaper(this.defaultDisplayId);
    }

    private void putSettingFailed(String key) {
        if (KEY_ID_LAST_HOLIDAY_FIRST.equals(key) || KEY_ID_LAST_HOLIDAY_SECOND.equals(key)) {
            if (this.mLastSettingFailedTime != 0 && this.mLastSettingFailedTime + MIN_SETTING_FAILED_TIME > SystemClock.uptimeMillis()) {
                this.mSettingFailed = true;
            } else {
                this.mLastSettingFailedTime = SystemClock.uptimeMillis();
            }
        }
    }
}
