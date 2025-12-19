package com.vivo.game.sr;

import android.app.ActivityThread;
import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Process;
import android.os.SystemProperties;
import android.os.UserHandle;
import android.provider.MediaStore;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.common.utils.VLog;
import com.vivo.game.GameManager;

/* loaded from: classes.dex */
public final class GICaptureManager {
    private static final boolean DEBUG = SystemProperties.getBoolean("persist.sys.debug.gicapture", false);
    private static final boolean DISABLED_GICAPTURE = SystemProperties.getBoolean("persist.sys.disabled.gicapture", false);
    private static final String MIME_TYPE_IMAGE_PNG = "image/png";
    private static final String PATH_GI_CAPTURE = "DCIM/GenshinImpact/";
    private static final String PKG_GI_BILIBILI = "com.miHoYo.ys.bilibili";
    private static final String PKG_GI_OFFICIAL = "com.miHoYo.Yuanshen";
    private static final String PKG_GI_OVERSEAS = "com.miHoYo.GenshinImpact";
    private static final boolean SUPPORT_VSR;
    private static final String TAG = "GICaptureManager";
    private static final int TYPE_VSR = 1;
    private Context mContext;
    private byte[] mData;
    private int mDataHeight;
    private int mDataWidth;
    private int mDisplayHeightLandscape;
    private int mDisplayWidthLandscape;
    private int mEnabled;
    private boolean mEverVSR;
    private H mH;
    private byte[] mHeader;
    private boolean mInit;
    private String mLastAbsolutePath;
    private int mProcessState;
    private final Runnable mResetDataRunnable;

    static {
        SUPPORT_VSR = SystemProperties.getInt("sys.game.vsr.enable", 0) == 1;
    }

    private static class Instance {
        private static final GICaptureManager INSTANCE = new GICaptureManager();

        private Instance() {
        }
    }

    public static GICaptureManager getInstance() {
        return Instance.INSTANCE;
    }

    private GICaptureManager() {
        this.mInit = false;
        this.mContext = null;
        this.mH = null;
        this.mProcessState = -1;
        this.mEnabled = -1;
        this.mEverVSR = false;
        this.mDisplayWidthLandscape = 2400;
        this.mDisplayHeightLandscape = 1080;
        this.mLastAbsolutePath = null;
        this.mData = null;
        this.mHeader = null;
        this.mDataWidth = -1;
        this.mDataHeight = -1;
        this.mResetDataRunnable = new Runnable() { // from class: com.vivo.game.sr.GICaptureManager$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$new$0();
            }
        };
    }

    public void init(Context context) {
        if (this.mInit || !check()) {
            return;
        }
        this.mInit = true;
        this.mContext = context;
        HandlerThread t = new HandlerThread(TAG);
        t.start();
        this.mH = new H(t.getLooper());
        initDisplaySize();
        registerContentObserver();
        registerScreenCaptureDataAvailableListener();
    }

    private static boolean check() {
        if (DISABLED_GICAPTURE || !SUPPORT_VSR || !UserHandle.isApp(Process.myUid())) {
            return false;
        }
        String packageName = ActivityThread.currentPackageName();
        String processName = ActivityThread.currentProcessName();
        boolean isGIMainProcess = false;
        if (PKG_GI_OFFICIAL.equals(packageName) && PKG_GI_OFFICIAL.equals(processName)) {
            isGIMainProcess = true;
        } else if (PKG_GI_BILIBILI.equals(packageName) && PKG_GI_BILIBILI.equals(processName)) {
            isGIMainProcess = true;
        } else if (PKG_GI_OVERSEAS.equals(packageName) && PKG_GI_OVERSEAS.equals(processName)) {
            isGIMainProcess = true;
        }
        return isGIMainProcess && GameManager.getInstance().isVSRWhitelistApp();
    }

    private void initDisplaySize() {
        boolean success = false;
        DisplayMetrics metrics = new DisplayMetrics();
        try {
            WindowManager wm = (WindowManager) this.mContext.getSystemService(WindowManager.class);
            wm.getDefaultDisplay().getRealMetrics(metrics);
            success = true;
        } catch (Exception e) {
            VLog.e(TAG, "initDisplaySize failed! msg=" + e.getMessage());
        }
        if (success) {
            if (metrics.widthPixels > metrics.heightPixels) {
                this.mDisplayWidthLandscape = metrics.widthPixels;
                this.mDisplayHeightLandscape = metrics.heightPixels;
            } else {
                this.mDisplayWidthLandscape = metrics.heightPixels;
                this.mDisplayHeightLandscape = metrics.widthPixels;
            }
        }
        if (DEBUG) {
            VLog.i(TAG, "initDisplaySize: mDisplayWidthLandscape=" + this.mDisplayWidthLandscape + ", mDisplayHeightLandscape=" + this.mDisplayHeightLandscape);
        }
    }

    private void registerContentObserver() {
        try {
            this.mContext.getContentResolver().registerContentObserver(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, true, new ImageContentObserver(this.mH));
        } catch (Exception e) {
            VLog.e(TAG, "registerContentObserver failed! msg=" + e.getMessage());
        }
    }

    private void registerScreenCaptureDataAvailableListener() {
        GameManager.getInstance().registerScreenCaptureDataAvailableListener(new Listener());
    }

    public void updateProcessState(int processState) {
        this.mProcessState = processState;
    }

    public void onVSREnabled(int enabled, int type) {
        if (this.mInit && type == 1) {
            if (DEBUG) {
                VLog.i(TAG, "onVSREnabled: enabled=" + enabled);
            }
            if (this.mEnabled != enabled) {
                this.mEnabled = enabled;
                if (enabled > 0 && !this.mEverVSR) {
                    this.mEverVSR = true;
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isTopApp() {
        return this.mProcessState == 2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:127:0x02d0 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:137:0x02e2 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:158:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:162:? A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void upscalePicture(android.net.Uri r18) throws java.lang.Throwable {
        /*
            Method dump skipped, instructions count: 770
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.game.sr.GICaptureManager.upscalePicture(android.net.Uri):void");
    }

    private static boolean checkDisplayName(String displayName) throws NumberFormatException {
        if (displayName != null && displayName.length() == 18 && displayName.endsWith(".png")) {
            try {
                Long.parseLong(displayName.substring(0, 14));
                return true;
            } catch (Exception e) {
            }
        }
        return false;
    }

    /* JADX WARN: Removed duplicated region for block: B:62:0x013f A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:87:? A[ADDED_TO_REGION, RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private void upscalePictureImpl(android.net.Uri r13, java.lang.String r14) throws java.io.IOException {
        /*
            Method dump skipped, instructions count: 371
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.game.sr.GICaptureManager.upscalePictureImpl(android.net.Uri, java.lang.String):void");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateScreenCaptureData(byte[] header, byte[] data, int width, int height) {
        this.mHeader = header;
        this.mData = data;
        this.mDataWidth = width;
        this.mDataHeight = height;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* renamed from: resetScreenCaptureData, reason: merged with bridge method [inline-methods] */
    public void lambda$new$0() {
        updateScreenCaptureData(null, null, -1, -1);
    }

    private final class ImageContentObserver extends ContentObserver {
        public ImageContentObserver(Handler h) {
            super(h);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange, Uri uri) throws Throwable {
            if (!GICaptureManager.this.mEverVSR || GICaptureManager.this.mEnabled <= 0 || !GICaptureManager.this.isTopApp()) {
                return;
            }
            GICaptureManager.this.upscalePicture(uri);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    final class Listener implements GameManager.ScreenCaptureDataAvailableListener {
        private Listener() {
        }

        @Override // com.vivo.game.GameManager.ScreenCaptureDataAvailableListener
        public void onScreenCaptureDataAvailable(final byte[] header, final byte[] data, final int width, final int height) {
            if (GICaptureManager.DEBUG) {
                VLog.i(GICaptureManager.TAG, String.format("onScreenCaptureDataAvailable: %dx%d ==> data %d Bytes, header %d Bytes.", Integer.valueOf(width), Integer.valueOf(height), Integer.valueOf(data.length), Integer.valueOf(header.length)));
            }
            if (GICaptureManager.this.mH != null) {
                GICaptureManager.this.mH.removeCallbacks(GICaptureManager.this.mResetDataRunnable);
                GICaptureManager.this.mH.postDelayed(GICaptureManager.this.mResetDataRunnable, VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS);
                GICaptureManager.this.mH.post(new Runnable() { // from class: com.vivo.game.sr.GICaptureManager$Listener$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onScreenCaptureDataAvailable$0(header, data, width, height);
                    }
                });
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onScreenCaptureDataAvailable$0(byte[] header, byte[] data, int width, int height) {
            GICaptureManager.this.updateScreenCaptureData(header, data, width, height);
        }
    }

    private final class H extends Handler {
        public H(Looper looper) {
            super(looper);
        }
    }
}
