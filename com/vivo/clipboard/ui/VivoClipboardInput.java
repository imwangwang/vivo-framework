package com.vivo.clipboard.ui;

import android.R;
import android.content.ClipData;
import android.content.Context;
import android.content.res.Resources;
import android.database.DataSetObserver;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemProperties;
import android.provider.Settings;
import android.util.FtDeviceInfo;
import android.util.FtFeature;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.widget.FrameLayout;
import com.android.internal.app.VigourTierWrap;
import com.vivo.clipboard.VivoSupClipConstans;
import com.vivo.clipboard.VivoSupClipboardConnect;
import com.vivo.common.utils.VLog;
import com.vivo.common.widget.VigourAnimScaleButton;
import com.vivo.framework.themeicon.ThemeIconManager;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class VivoClipboardInput {
    protected static final int IMM_DEFAULT_HEIGHT = 900;
    protected static final int IMM_DEFAULT_LAND_HEIGHT = 720;
    protected static final int IMM_MIN_HEIGHT = 150;
    private static final String KEY_TASK_BAR_HEIGHT_FOR_OTHERS = "pref_task_bar_height";
    private static final String KEY_TASK_BAR_SHOW_FOR_OTHERS = "pref_task_bar_show_for_others";
    private static final String KEY_TASK_BAR_VISIBLE_FOR_OTHERS = "pref_task_bar_visible_for_others";
    protected static final int MENU_DELETE = 1;
    protected static final int MENU_DETAIL = 2;
    protected static final int MENU_LOCK = 3;
    protected static final int MENU_UNLOCK = 4;
    protected static final int S_MAX_DETAIL_LENGTH = 65536;
    protected static final String TAG = "VivoClipboardInput";
    protected static final boolean mIsTablet = "tablet".equals(FtDeviceInfo.getDeviceType());
    private ClipDataSetObserver mClipDataSetObserver;
    protected Context mContext;
    protected IBinder mCurToken;
    protected ExtractedText mExtractedText;
    protected boolean mFullscreenMode;
    protected FrameLayout mInputContent;
    protected VivoClipboardInputDataAdapter mInputDataAdapter;
    protected VigourAnimScaleButton mInputExtractDone;
    protected VivoClipboardExtractEditText mInputExtractText;
    protected VivoClipboardInputListener mInputListener;
    protected VivoSupClipboardConnect mServiceConnect;
    protected ThemeIconManager mThemeIconManager;
    protected Handler mUI;
    protected int mUserId;
    protected Handler mWorkHandler;
    protected boolean mIsApplyWindowInsets = true;
    protected boolean mDataSetRegister = false;

    public interface VivoClipboardInputListener {
        void dispatchClipboardAction(ClipData clipData);

        EditorInfo getCurEditorInfo();

        VivoRemoteClipboardConnectionInvoker getRemoteClipboardConnection();

        void onClose();

        void onCommit(ClipData clipData, int i);

        void onCommit(CharSequence charSequence, int i);

        void onDelete();

        void onSwitch();
    }

    public VivoClipboardInput(Context context, VivoClipboardInputListener listener) {
        this.mContext = context;
        this.mInputListener = listener;
        initialize();
    }

    public int getTheme() {
        return 51314944;
    }

    private void initialize() {
        onInitialize();
    }

    protected void onInitialize() {
        this.mClipDataSetObserver = new ClipDataSetObserver();
        this.mUI = new Handler(Looper.getMainLooper());
        this.mThemeIconManager = ThemeIconManager.getInstance();
    }

    public View createInputView() {
        VLog.d(TAG, "Clipboard input create input view");
        this.mInputContent = (FrameLayout) LayoutInflater.from(this.mContext).inflate(50528562, (ViewGroup) null);
        onCreateInputView();
        return this.mInputContent;
    }

    protected void onCreateInputView() {
    }

    public void startInputView() {
        onStartInputView();
    }

    protected void onStartInputView() {
    }

    public boolean evaluateFullscreenMode(EditorInfo editorInfo) {
        return onEvaluateFullscreenMode(editorInfo);
    }

    protected boolean onEvaluateFullscreenMode(EditorInfo editorInfo) {
        return false;
    }

    public View createExtractView() {
        return onCreateExtractView();
    }

    protected View onCreateExtractView() {
        return null;
    }

    public void startExtractingText(VivoRemoteClipboardConnectionInvoker remoteConnectInvoker) {
        if (this.mInputExtractText != null) {
            postStartExtractedText(remoteConnectInvoker);
        }
    }

    private void postStartExtractedText(final VivoRemoteClipboardConnectionInvoker remoteConnectInvoker) {
        if (this.mWorkHandler != null) {
            this.mWorkHandler.post(new Runnable() { // from class: com.vivo.clipboard.ui.VivoClipboardInput$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$postStartExtractedText$1(remoteConnectInvoker);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$postStartExtractedText$1(VivoRemoteClipboardConnectionInvoker remoteConnectInvoker) {
        ExtractedText extractedText;
        ExtractedTextRequest req = new ExtractedTextRequest();
        req.token = 0;
        req.flags = 1;
        req.hintMaxLines = 10;
        req.hintMaxChars = DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS;
        if (remoteConnectInvoker == null) {
            extractedText = null;
        } else {
            try {
                extractedText = remoteConnectInvoker.getExtractedText(req, 1);
            } catch (Exception e) {
                VLog.d(TAG, "GET Extracted text error:" + e.getMessage());
            }
        }
        this.mExtractedText = extractedText;
        this.mUI.post(new Runnable() { // from class: com.vivo.clipboard.ui.VivoClipboardInput$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$postStartExtractedText$0();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* renamed from: onStartExtractingText, reason: merged with bridge method [inline-methods] */
    public void lambda$postStartExtractedText$0() {
        if (this.mInputExtractText != null) {
            this.mInputExtractText.setVivoClipboardInput(this);
            EditorInfo eInfo = getCurInputEditorInfo();
            VLog.d(TAG, "Extracted text:" + this.mExtractedText + " editorInfo:" + eInfo);
            try {
                this.mInputExtractText.startInternalChanges();
                if (eInfo != null) {
                    int inputType = eInfo.inputType;
                    if ((inputType & 15) == 1 && (262144 & inputType) != 0) {
                        inputType |= VivoSupClipConstans.MAX_TEXT_LENGTH;
                    }
                    this.mInputExtractText.setInputType(inputType);
                    this.mInputExtractText.setHint(eInfo.hintText);
                }
                if (this.mExtractedText != null) {
                    this.mInputExtractText.setEnabled(true);
                    this.mInputExtractText.setExtractedText(this.mExtractedText);
                } else {
                    this.mInputExtractText.setEnabled(false);
                    this.mInputExtractText.setText("");
                }
            } finally {
                this.mInputExtractText.finishInternalChanges();
            }
        }
    }

    public void updateExtractedText(ExtractedText extractedText) {
        onUpdateExtractedText(extractedText);
    }

    protected void onUpdateExtractedText(ExtractedText extractedText) {
        VLog.d(TAG, "on update extracted text extractedText:" + extractedText + " InputExtractText:" + this.mInputExtractText);
        if (this.mInputExtractText != null && extractedText != null) {
            this.mExtractedText = extractedText;
            this.mInputExtractText.setExtractedText(extractedText);
        }
    }

    public void windowShown() {
        onWindowShown();
        registerDataSetObserver();
    }

    protected void onWindowShown() {
    }

    public void finishInputView() {
        onFinishInputView();
    }

    protected void onFinishInputView() {
        if (this.mInputExtractText != null) {
            VLog.d(TAG, "disable input extract text");
            this.mInputExtractText.setEnabled(false);
        }
    }

    public void windowHidden() {
        onWindowHidden();
        unregisterDataSetObserver();
    }

    protected void onWindowHidden() {
    }

    public void destroy() {
        onDestroy();
    }

    protected void onDestroy() {
    }

    public void attachToToken(IBinder token) {
        this.mCurToken = token;
    }

    public void deattachToToken() {
        this.mCurToken = null;
    }

    public int getImmHeight(int immHeight) {
        if (this.mFullscreenMode) {
            return IMM_DEFAULT_LAND_HEIGHT;
        }
        if (immHeight > 150) {
            return immHeight;
        }
        return IMM_DEFAULT_HEIGHT;
    }

    public boolean getFullscreenMode() {
        return this.mFullscreenMode;
    }

    public void setFullscreenMode(boolean fullScreenMode) {
        this.mFullscreenMode = fullScreenMode;
    }

    public void initWindowLayoutParams(Window window) {
    }

    public boolean isApplyWondowInsets() {
        return true;
    }

    public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
        return insets;
    }

    public VivoClipboardInputDataAdapter createInputAdapter(Context context, int userId) {
        return new VivoClipboardInputFosDataAdapter(context, userId);
    }

    protected boolean getLauncherTaskBarshow() {
        boolean show = false;
        try {
            show = Settings.System.getInt(this.mContext.getContentResolver(), KEY_TASK_BAR_SHOW_FOR_OTHERS) == 1;
        } catch (Exception e) {
            VLog.d(TAG, "get Task bar show error: " + e.getMessage());
        }
        VLog.d(TAG, "Task bar show: " + show);
        return show;
    }

    protected int getLauncherTaskbarHeight() throws Settings.SettingNotFoundException {
        int value = 156;
        try {
            value = Settings.System.getInt(this.mContext.getContentResolver(), KEY_TASK_BAR_HEIGHT_FOR_OTHERS);
        } catch (Exception e) {
            VLog.d(TAG, "get Task bar height error: " + e.getMessage());
        }
        VLog.d(TAG, "Task bar height: " + value);
        return value;
    }

    protected boolean getGestureBarVisible() {
        boolean visible = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), VigourTierWrap.NAVIGATION_GESTURE, -1, this.mUserId) == 2;
        VLog.d(TAG, "Gesture bar visible: " + visible);
        return visible;
    }

    protected int getGestrueBarHeight() throws Resources.NotFoundException {
        int value = this.mContext.getResources().getDimensionPixelSize(51118299);
        VLog.d(TAG, "Gestrue bar height:" + value);
        return value;
    }

    protected int getnavBarHeight() throws Resources.NotFoundException {
        int value = this.mContext.getResources().getDimensionPixelSize(R.dimen.notification_badge_size);
        VLog.d(TAG, "Navi bar height:" + value);
        return value;
    }

    protected boolean isThreeStageNavType() {
        boolean isThreeStageNavType = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), VigourTierWrap.NAVIGATION_GESTURE, -1, this.mUserId) == 1;
        VLog.d(TAG, "isThreeStageNavType: " + isThreeStageNavType);
        return isThreeStageNavType;
    }

    protected boolean isShowIndicatorVOS() {
        boolean isShowGestureIndicator = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), "navigation_gesture_indicator", 2, this.mUserId) == 2;
        VLog.d(TAG, "isShowIndicatorVOS: " + isShowGestureIndicator);
        return isShowGestureIndicator;
    }

    protected boolean isShowIndicatorFOS() {
        int indicatorIconStyleValue = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), "navigation_home_indicator_icon_style", -1, this.mUserId);
        VLog.d(TAG, "isShowIndicatorFOS: " + indicatorIconStyleValue);
        return indicatorIconStyleValue != 12;
    }

    protected boolean isRaisedNavgationBar() {
        try {
            boolean hasRaiseFeature = FtFeature.isFeatureSupport("vivo.software.immersive.v2");
            boolean isSwichOpen = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), "navigation_bottom_gesture_insets", this.mUserId) == 1;
            int curNavgationType = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), VigourTierWrap.NAVIGATION_GESTURE, 0, this.mUserId);
            boolean isRaiseNavgationType = curNavgationType != 0;
            return hasRaiseFeature && isRaiseNavgationType && isSwichOpen;
        } catch (Settings.SettingNotFoundException e) {
            VLog.d(TAG, "RaisedNavgationBarError: " + e.getMessage());
            return false;
        }
    }

    protected int getRaisedNavgationValue() {
        int navHeight = SystemProperties.getInt("persist.vivo.bottom.bar.portrait.size", 18);
        float scale = this.mContext.getResources().getDisplayMetrics().density;
        int raisedHeight = (int) ((navHeight * scale) + 0.5f);
        VLog.d(TAG, "Raised Navi bar height:" + raisedHeight);
        return raisedHeight;
    }

    public boolean isAvoidCutout() {
        return this.mContext.getResources().getConfiguration().orientation == 2;
    }

    public boolean isThreeNavgationType() {
        try {
            int curNavgationType = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), VigourTierWrap.NAVIGATION_GESTURE, 0, this.mUserId);
            return curNavgationType == 0;
        } catch (Exception e) {
            VLog.d(TAG, "isThreeNavgationType: " + e.getMessage());
            return false;
        }
    }

    public void setWorkHandler(Handler work) {
        this.mWorkHandler = work;
    }

    public void setUserId(int userId) {
        this.mUserId = userId;
    }

    public void setClipboardDataAdapter(VivoClipboardInputDataAdapter dataAdapter) {
        this.mInputDataAdapter = dataAdapter;
    }

    private void registerDataSetObserver() {
        this.mInputDataAdapter.registerDataSetObserver(this.mClipDataSetObserver);
        this.mDataSetRegister = true;
    }

    private void unregisterDataSetObserver() {
        if (this.mDataSetRegister) {
            this.mInputDataAdapter.unregisterDataSetObserver(this.mClipDataSetObserver);
        }
        this.mDataSetRegister = false;
    }

    public VivoRemoteClipboardConnectionInvoker getCurRemoteClipboardConnection() {
        return this.mInputListener.getRemoteClipboardConnection();
    }

    public EditorInfo getCurInputEditorInfo() {
        return this.mInputListener.getCurEditorInfo();
    }

    public void onExtractedSelectionChanged(int start, int end) {
        VivoRemoteClipboardConnectionInvoker connectionInvoker = getCurRemoteClipboardConnection();
        if (connectionInvoker != null) {
            connectionInvoker.setSelection(start, end);
        }
    }

    public boolean onExtractTextContextMenuItem(int id) {
        VivoRemoteClipboardConnectionInvoker connectionInvoker = getCurRemoteClipboardConnection();
        if (connectionInvoker != null) {
            connectionInvoker.performContextMenuAction(id);
            return true;
        }
        return true;
    }

    protected void onDataSetChanged() {
    }

    protected void closeClipboard() {
        this.mInputListener.onClose();
    }

    protected String getStringfromId(int resid) {
        return this.mContext.getString(resid);
    }

    protected static boolean checkMaterialYouOverlayEnable(Context context) {
        try {
            String overlayPackageJson = Settings.Secure.getString(context.getContentResolver(), "theme_customization_overlay_packages");
            JSONObject jsonObject = overlayPackageJson == null ? new JSONObject() : new JSONObject(overlayPackageJson);
            if ("1".equals(jsonObject.optString("material_you_overlay_enable"))) {
                return true;
            }
            return false;
        } catch (JSONException e) {
            VLog.e(TAG, "Failed to parse THEME_CUSTOMIZATION_OVERLAY_PACKAGES.", e);
            return false;
        }
    }

    protected int getColorWithAlpha(float alpha, int baseColor) {
        int a = Math.min(255, Math.max(0, (int) (255.0f * alpha))) << 24;
        int rgb = 16777215 & baseColor;
        return a + rgb;
    }

    protected boolean isNightMode(Context context) {
        boolean nightmode = Settings.System.getInt(context.getContentResolver(), "vos_nightmode_state", 0) == 1;
        VLog.d(TAG, "nightMode: " + nightmode);
        return nightmode;
    }

    public class ClipDataSetObserver extends DataSetObserver {
        public ClipDataSetObserver() {
        }

        @Override // android.database.DataSetObserver
        public void onChanged() {
            super.onChanged();
            VivoClipboardInput.this.onDataSetChanged();
        }
    }

    public class ClipboardMenuItemTag {
        int itemPosition;
        int itemType;

        ClipboardMenuItemTag(int type, int position) {
            this.itemType = type;
            this.itemPosition = position;
        }
    }
}
