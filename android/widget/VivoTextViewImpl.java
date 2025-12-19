package android.widget;

import android.R;
import android.app.AlertDialog;
import android.app.admin.DevicePolicyManager;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.graphics.BaseCanvas;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.FtBuild;
import android.os.Handler;
import android.os.PersistableBundle;
import android.os.Process;
import android.os.RemoteException;
import android.os.ResultReceiver;
import android.os.UserHandle;
import android.provider.Settings;
import android.system.ErrnoException;
import android.system.Os;
import android.text.Layout;
import android.text.TextUtils;
import android.text.method.Touch;
import android.util.FtDeviceInfo;
import android.util.FtFeature;
import android.view.ContextThemeWrapper;
import android.view.DragEvent;
import android.view.OnReceiveContentListener;
import android.view.View;
import android.view.ViewRootImpl;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputMethodManager;
import android.widget.IVivoTextView;
import com.vivo.clipboard.remote.VSupClipboardCoWorkImpl;
import com.vivo.clipboard.remote.VivoRemoteClipData;
import com.vivo.common.utils.VLog;
import com.vivo.framework.themeicon.ThemeIconManager;
import com.vivo.framework.wifiview.VivoWifiViewUtil;
import com.vivo.frameworkui.vigourdialog.VivoDialogHelper;
import com.vivo.gamewatch.common.GameWatchManager;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import com.vivo.vspa.VspaManager;
import java.util.HashMap;
import vivo.app.clipboard.VTouchLiveTextListener;
import vivo.app.clipboard.VTouchLiveTextManager;
import vivo.app.clipboard.VcdUtils;
import vivo.util.VivoThemeUtil;

/* loaded from: classes.dex */
public class VivoTextViewImpl implements IVivoTextView {
    static final String ALLOW_TO_SHOW_CLIPBOARD = "1";
    static final String CLIPBOARD = "show_clipboard";
    private static final int CUR_ENTER_SPLIT_MODE = 1;
    private static final int CUR_EXIT_SPLIT_MODE = 0;
    public static final String DEFAULT_FONT = "DroidSansFallbackBBK";
    public static final String FONT_PATH = "/data/vfonts/VivoFont.ttf";
    static final int ID_START_SELECTING_TEXT = 16908328;
    static final int ID_SWITCH_INPUT_METHOD = 16908324;
    static final int ID_TEXT_CLIPBOARD = 51183693;
    static final int ID_TEXT_LIVE = 51183872;
    static final int ID_TEXT_SEARCH = 51183964;
    private static final boolean IS_OS4_ROM_VERSION;
    private static final boolean IS_SUPPORT_RAMLESS;
    private static final long MULTIL_WINDOW_SHOW_CLIPBOARD_DELAY = 450;
    private static final String RO_REGULAR_TTF = "system/fonts/Roboto-Regular.ttf";
    private static final long SHOW_CLIPBOARD_DELAY = 350;
    private static final String SPLIT_PANEL_MODE_CHANGE_URI = "in_multi_window";
    static final String TAG = "VivoTextViewImpl";
    private Context mContext;
    protected DevicePolicyManager mDevicePolicyManager;
    private IVivoTextView.DrawingTextBackground mDrawTextCallback;
    private Editor mEditor;
    private boolean mIsCustomAutoFillEnable;
    private boolean mIsDefaultFont;
    private boolean mIsSystemApp;
    private int mOriginalLongClickFlag;
    private TextView mTextView;
    private ThemeIconManager mThemeIconManager;
    private VTouchLiveTextListener mTouchLiveTextListener;
    private VTouchLiveTextManager mTouchLiveTextManager;
    protected boolean mVivoClipboradEnable;
    private Runnable showClipboardRunnable;
    boolean mShowToobar = true;
    boolean mOnTouchFinished = true;
    boolean mEndCursorSupport = true;
    boolean mEndCursorSupportFlag = false;
    boolean isVivoRomStyle = true;
    boolean mTextViewDiscardNextActionUp = false;
    boolean mEditToolbarEnabled = false;
    boolean mCanShowCursorWhenInputTypeNull = false;
    private HashMap<String, String> mData = new HashMap<>();
    boolean isClipboardShowing = false;

    static {
        IS_OS4_ROM_VERSION = FtBuild.getRomVersion() >= 14.0f;
        IS_SUPPORT_RAMLESS = FtFeature.isFeatureSupport("vivo.software.ramless.char");
    }

    public VivoTextViewImpl(TextView textView) {
        boolean z;
        if (!"vos".equals(FtBuild.getOsName()) || IVigourTierConfig.CLIPBOARD_VOS_2_1) {
            z = true;
        } else {
            z = false;
        }
        this.mVivoClipboradEnable = z;
        this.mIsDefaultFont = false;
        this.mIsCustomAutoFillEnable = true;
        this.mIsSystemApp = false;
        this.mDrawTextCallback = new IVivoTextView.DrawingTextBackground() { // from class: android.widget.VivoTextViewImpl.1
            public void InvertByNightMode(BaseCanvas canvas, boolean invert) {
                if (!invert) {
                    canvas.setNightMode(0);
                }
            }
        };
        this.showClipboardRunnable = new Runnable() { // from class: android.widget.VivoTextViewImpl.2
            @Override // java.lang.Runnable
            public void run() {
                VivoTextViewImpl.this.showClipboardDialogInternal();
            }
        };
        this.mOriginalLongClickFlag = -1;
        if (textView == null) {
            VLog.i(TAG, "container is " + textView);
            return;
        }
        this.mTextView = textView;
        this.mContext = this.mTextView.getContext();
        this.mThemeIconManager = ThemeIconManager.getInstance();
        this.mIsDefaultFont = verifyDefaultFontByOs4();
        this.mIsSystemApp = isSystemApp();
    }

    public boolean isEndCursorSupport() {
        return this.mEndCursorSupport;
    }

    public void dummy() {
    }

    public boolean isVivoRomStyle() {
        return this.isVivoRomStyle;
    }

    public boolean isVivoClipboradEnable() {
        return this.mVivoClipboradEnable;
    }

    public boolean isClipboardShowing() {
        return this.isClipboardShowing;
    }

    public void setClipboardShowing(boolean value) {
        this.isClipboardShowing = value;
    }

    public boolean isCanShowCursorWhenInputTypeNull() {
        return this.mCanShowCursorWhenInputTypeNull;
    }

    public boolean isShowToobar() {
        return this.mShowToobar;
    }

    public void setShowToobar(boolean value) {
        this.mShowToobar = value;
    }

    public boolean isTextViewDiscardNextActionUp() {
        return this.mTextViewDiscardNextActionUp;
    }

    public void setTextViewDiscardNextActionUp(boolean value) {
        this.mTextViewDiscardNextActionUp = value;
    }

    public boolean isOnTouchFinished() {
        return this.mOnTouchFinished;
    }

    public void setOnTouchFinished(boolean value) {
        this.mOnTouchFinished = value;
    }

    public boolean isEndCursorSupportFlag() {
        return this.mEndCursorSupportFlag;
    }

    public void setEndCursorSupportFlag(boolean value) {
        this.mEndCursorSupportFlag = value;
    }

    public void setCanShowCursorWhenInputTypeNull() {
        this.mCanShowCursorWhenInputTypeNull = true;
    }

    public boolean isEditToolbarEnabled() {
        return this.mEditToolbarEnabled;
    }

    public void setEditToolbarEnable(boolean enable) {
        this.mEditToolbarEnabled = enable;
    }

    public void setEditor(Editor editor) {
        this.mEditor = editor;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public boolean onTextContextMenuItem(int id) throws RemoteException {
        if (this.mEditor == null) {
            return false;
        }
        switch (id) {
            case 16908324:
                vcd_lc_1(this.mContext, "232", "23212", "clickInputMethod", "1");
                stopTextActionMode();
                InputMethodManager imm = (InputMethodManager) this.mContext.getSystemService(InputMethodManager.class);
                if (imm != null) {
                    imm.showInputMethodPicker();
                }
                return true;
            case 16908328:
                boolean restartActionMode = (this.mEditor == null || this.mEditor.mTextActionMode == null) ? false : true;
                stopTextActionMode();
                if (restartActionMode) {
                    this.mEditor.checkMinOffset();
                    this.mEditor.selectCurrentWord();
                    this.mEditor.startSelectionActionModeAsync(false);
                }
                return true;
            case ID_TEXT_CLIPBOARD /* 51183693 */:
                vcd_lc_1(this.mContext, "232", "23213", "clickClipboard", "1");
                boolean isFlipSecondScreen = "flip".equals(FtDeviceInfo.getDeviceType()) && this.mTextView.getDisplay() != null && this.mTextView.getDisplay().getDisplayId() == 1;
                if (isFlipSecondScreen) {
                    Toast.makeText(new ContextThemeWrapper(this.mContext, VivoThemeUtil.getSystemThemeStyle(VivoThemeUtil.ThemeType.SYSTEM_DEFAULT)), 51249274, 0).show();
                    return true;
                }
                if (this.mVivoClipboradEnable) {
                    if (IVigourTierConfig.CLIPBOARD_VOS_2_1 || "1".equals(Settings.Global.getString(this.mContext.getContentResolver(), CLIPBOARD))) {
                        showClipboard();
                    } else if (VivoDialogHelper.isSupportVDialog(this.mContext)) {
                        showRemoteStatementDialog();
                    } else {
                        showLocalStatementDialog();
                    }
                    stopTextActionMode();
                    return true;
                }
                return false;
            case ID_TEXT_LIVE /* 51183872 */:
                startTextLive(this.mContext.getApplicationContext());
                stopTextActionMode();
                hideClipboardDialogIfNeed();
                return true;
            case ID_TEXT_SEARCH /* 51183964 */:
                searchSelectedText();
                return true;
            default:
                return false;
        }
    }

    private void searchSelectedText() {
        vcd_lc_1(this.mContext, "232", "23211", "clickWebSearch", "1");
        Intent i = new Intent("android.intent.action.WEB_SEARCH");
        String query = getSelectedTextEx();
        i.putExtra("new_search", true);
        i.addFlags(268435456);
        Bundle bundle = new Bundle();
        bundle.putString("BBKNEWTAB", "true");
        i.putExtras(bundle);
        i.putExtra("query", query);
        i.setPackage("com.vivo.browser");
        this.mContext.startActivity(i);
        stopTextActionMode();
    }

    public boolean canSearch() {
        return canCopyEx();
    }

    protected void stopTextActionMode() {
        if (this.mEditor != null) {
            this.mEditor.stopTextActionMode();
        }
    }

    protected String getSelectedTextEx() {
        if (this.mTextView != null) {
            return this.mTextView.getSelectedText();
        }
        return null;
    }

    protected boolean canCopyEx() {
        if (this.mTextView != null) {
            return this.mTextView.canCopy();
        }
        return false;
    }

    protected Editor getEditorEx() {
        return this.mEditor;
    }

    public void showClipboard() {
        ClipboardManager clipboard = (ClipboardManager) this.mContext.getSystemService(VSupClipboardCoWorkImpl.CLIPBOARD_WHAT);
        if (clipboard.isClipboardInputShowing()) {
            return;
        }
        VLog.d(TAG, "VivoTextViewImpl showClipboard packageName: " + this.mContext.getBasePackageName());
        InputMethodManager imm = (InputMethodManager) this.mContext.getSystemService(InputMethodManager.class);
        if (imm != null && imm.getInputMethodWindowVisibleHeight() == 0 && this.mTextView.getShowSoftInputOnFocus()) {
            imm.showSoftInput(this.mTextView, 0, new ClipboardResultReceiver(this.mTextView != null ? this.mTextView.getHandler() : null));
        } else {
            showClipboardDialog();
        }
    }

    public boolean canShowClipboardDialog() {
        ClipboardManager clipboard = (ClipboardManager) this.mContext.getSystemService(VSupClipboardCoWorkImpl.CLIPBOARD_WHAT);
        if (clipboard != null) {
            if (IVigourTierConfig.CLIPBOARD_VOS_2_1 && clipboard.hasPrimaryClip() && !clipboard.isClipboardInputShowing()) {
                return true;
            }
            return clipboard.canShowClipboardInput();
        }
        return false;
    }

    public void hideClipboard(boolean animateExit) {
        ClipboardManager clipboard = (ClipboardManager) this.mContext.getSystemService(VSupClipboardCoWorkImpl.CLIPBOARD_WHAT);
        if (clipboard != null) {
            clipboard.hideClipboardInput(animateExit);
        }
        this.isClipboardShowing = false;
    }

    public boolean clipboardDialogShowing() {
        ClipboardManager clipboard = (ClipboardManager) this.mContext.getSystemService(VSupClipboardCoWorkImpl.CLIPBOARD_WHAT);
        if (clipboard != null) {
            return clipboard.isClipboardInputShowing();
        }
        return false;
    }

    public void vcd_lc_1(Context context, String id, String label, String name, String data) {
        VcdUtils.vcd_lc_1(context, id, label, name, data);
    }

    public void vcd_lc_1(Context context, String id, String label, HashMap<String, String> data) {
        VcdUtils.vcd_lc_1(context, id, label, data);
    }

    public void pastelc(Context context, ClipData clipData) {
        String from;
        String extra = null;
        String background = null;
        boolean liveText = false;
        int length = 0;
        String packageName = context.getPackageName();
        if (clipData == null) {
            from = "";
        } else {
            from = clipData.getSavedPackage();
            PersistableBundle bundle = clipData.getDescription().getExtras();
            if (bundle != null) {
                extra = bundle.getString("vivo.content.extra.source");
                background = bundle.getString("vivo.content.extra.background_pkg");
                if (extra != null && extra.equals("livetext")) {
                    liveText = true;
                }
                if (!TextUtils.isEmpty(background)) {
                    from = background;
                }
            }
            CharSequence itemText = clipData.getItemAt(0).coerceToStyledText(context);
            if (itemText != null) {
                length = itemText.length();
            }
        }
        VLog.d(TAG, "live text extra:" + extra + " background:" + background);
        HashMap<String, String> sample = new HashMap<>();
        sample.put("apk", packageName);
        sample.put("from_pkg", from);
        sample.put("text_length", String.valueOf(length));
        sample.put("text_type", liveText ? "1" : "0");
        VcdUtils.vcd_lc_1(context, "1919", "191905", sample);
        if (liveText) {
            HashMap<String, String> full = new HashMap<>();
            full.put("apk", packageName);
            full.put("from_pkg", from);
            full.put("text_length", String.valueOf(length));
            VcdUtils.vcd_lc_1(context, "1919", "1919|10001", full);
        }
        vcd_remote(clipData);
    }

    public void vcd_remote(ClipData clipData) {
        if (clipData == null) {
            return;
        }
        VivoRemoteClipData remoteClipData = new VivoRemoteClipData(clipData);
        if (remoteClipData.isRemote() && !remoteClipData.containUris()) {
            vcd_load(remoteClipData);
            vcd_success(remoteClipData);
        }
    }

    private void vcd_success(VivoRemoteClipData remoteClipData) {
        if (remoteClipData != null) {
            HashMap<String, String> vcd_send = new HashMap<>();
            vcd_send.put("original_equ", resetDeviceType(remoteClipData.getDeviceType()));
            vcd_send.put("target_equ", resetDeviceType(remoteClipData.getLocalDeviceType()));
            vcd_send.put("file_type", resetFileType(remoteClipData.getType()));
            VcdUtils.vcd_lc_1(this.mContext, "F302", "F302|10019", vcd_send);
        }
    }

    private void vcd_load(VivoRemoteClipData remoteClipData) {
        if (remoteClipData != null) {
            HashMap<String, String> vcd_send = new HashMap<>();
            vcd_send.put("original_equ", resetDeviceType(remoteClipData.getDeviceType()));
            vcd_send.put("target_equ", resetDeviceType(remoteClipData.getLocalDeviceType()));
            vcd_send.put("file_type", resetFileType(remoteClipData.getType()));
            VcdUtils.vcd_lc_1(this.mContext, "F302", "F302|10016", vcd_send);
        }
    }

    private String resetDeviceType(int type) {
        switch (type) {
            case 32:
                return "1";
            case 64:
                return "3";
            case 256:
                return "2";
            default:
                return "0";
        }
    }

    private String resetFileType(int type) {
        switch (type) {
            case 1:
                return "1";
            case 2:
            case 3:
                return "2";
            case 4:
                return "3";
            case 5:
            case 6:
            case 7:
            default:
                return "0";
            case 8:
                return "4";
        }
    }

    protected void startDrawBackground(Canvas canvas) {
    }

    protected void endDrawBackground(Canvas canvas) {
    }

    public int getOffsetAtCoordinateForEndCursor(TextView mTextView, int line, float x) {
        int offset = mTextView.getLayout().getOffsetForHorizontal(line, x);
        if (isVivoRomStyle() && isEndCursorSupport() && x >= (mTextView.getLeft() + mTextView.getRight()) / 2 && isEndCursorSupportFlag()) {
            int offset2 = mTextView.getLayout().getOffsetForHorizontal(line, x, 0);
            char last = 0;
            if (offset2 > 0 && offset2 <= mTextView.length()) {
                last = mTextView.getText().charAt(offset2 - 1);
            }
            if (last == '\n') {
                return offset2 - 1;
            }
            return offset2;
        }
        return offset;
    }

    public void showToast(int normalResid) {
        if (this.mDevicePolicyManager == null) {
            this.mDevicePolicyManager = (DevicePolicyManager) this.mContext.getSystemService("device_policy");
        }
        if (this.mDevicePolicyManager == null) {
            Toast.makeText(new ContextThemeWrapper(this.mContext, VivoThemeUtil.getSystemThemeStyle(VivoThemeUtil.ThemeType.SYSTEM_DEFAULT)), normalResid, 0).show();
            return;
        }
        int type = this.mDevicePolicyManager.getCustomType();
        if (type <= 0) {
            Toast.makeText(new ContextThemeWrapper(this.mContext, VivoThemeUtil.getSystemThemeStyle(VivoThemeUtil.ThemeType.SYSTEM_DEFAULT)), normalResid, 0).show();
            return;
        }
        int state = this.mDevicePolicyManager.getRestrictionPolicy(null, 306, UserHandle.myUserId());
        if (1 == state) {
            Toast.makeText(new ContextThemeWrapper(this.mContext, VivoThemeUtil.getSystemThemeStyle(VivoThemeUtil.ThemeType.SYSTEM_DEFAULT)), R.string.httpErrorTooManyRequests, 0).show();
        } else {
            Toast.makeText(new ContextThemeWrapper(this.mContext, VivoThemeUtil.getSystemThemeStyle(VivoThemeUtil.ThemeType.SYSTEM_DEFAULT)), normalResid, 0).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showClipboardDialog() {
        this.mTextView.postDelayed(this.showClipboardRunnable, 50L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showClipboardDialogInternal() {
        ClipboardManager clipboard = (ClipboardManager) this.mContext.getSystemService(VSupClipboardCoWorkImpl.CLIPBOARD_WHAT);
        boolean showing = clipboard.isClipboardInputShowing();
        VLog.d(TAG, "VivoTextViewImpl showClipboardDialogInternal showing:" + showing);
        if (showing) {
            return;
        }
        String packageName = this.mContext.getPackageName();
        clipboard.setPackageName(packageName);
        clipboard.showClipboardInput(this.mTextView);
        this.isClipboardShowing = true;
    }

    public void showRemoteStatementDialog() {
        ClipboardManager clipboard = (ClipboardManager) this.mContext.getSystemService(VSupClipboardCoWorkImpl.CLIPBOARD_WHAT);
        clipboard.showRemoteStatementDialog(this.mTextView);
    }

    private void showLocalStatementDialog() {
        AlertDialog.Builder temp;
        if (this.mContext.getBasePackageName().equals(VivoWifiViewUtil.WEIXIN.PKG_WEIXIN)) {
            temp = new AlertDialog.Builder(this.mContext);
        } else {
            temp = new AlertDialog.Builder(this.mContext, 51314692);
        }
        AlertDialog alertDialog = temp.setMessage(51250113).setPositiveButton(51250123, new DialogInterface.OnClickListener() { // from class: android.widget.VivoTextViewImpl.3
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                ClipboardManager clipboard = (ClipboardManager) VivoTextViewImpl.this.mContext.getSystemService(VSupClipboardCoWorkImpl.CLIPBOARD_WHAT);
                clipboard.writePropertyToSetting();
                VivoTextViewImpl.this.showClipboard();
            }
        }).create();
        alertDialog.setCanceledOnTouchOutside(true);
        alertDialog.create();
        View btnMargin = alertDialog.getWindow().findViewById(51183672);
        if (btnMargin != null) {
            btnMargin.setVisibility(0);
        }
        try {
            alertDialog.show();
        } catch (Exception e) {
            VLog.d(TAG, "showStatementDialog " + e.getMessage());
            showClipboard();
        }
    }

    public void viewClicked() {
        ClipboardManager clipboard = (ClipboardManager) this.mContext.getSystemService(VSupClipboardCoWorkImpl.CLIPBOARD_WHAT);
        VLog.d(TAG, "text view clicked clipboard");
        if (clipboard != null) {
            clipboard.viewClicked(this.mTextView);
        }
    }

    public void reportExtractedTextforClipboardInput() {
        ClipboardManager clipboard = (ClipboardManager) this.mContext.getSystemService(VSupClipboardCoWorkImpl.CLIPBOARD_WHAT);
        if (clipboard.isClipboardInputShowing() && this.mTextView != null && clipboard.isClipboardInputTargetView(this.mTextView)) {
            ExtractedTextRequest req = new ExtractedTextRequest();
            req.token = 0;
            req.flags = 1;
            req.hintMaxLines = 10;
            req.hintMaxChars = DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS;
            ExtractedText outText = new ExtractedText();
            if (this.mTextView.extractText(req, outText)) {
                clipboard.reportExtractedText(outText, this.mTextView);
                return;
            }
            return;
        }
        VLog.d(TAG, "report clipboard input extracted text fail");
    }

    private boolean isInMultiWindow() {
        try {
            boolean isMultiWindow = Settings.System.getInt(this.mContext.getContentResolver(), "in_multi_window", 0) == 1;
            return isMultiWindow;
        } catch (Exception e) {
            return false;
        }
    }

    private class ClipboardResultReceiver extends ResultReceiver {
        public ClipboardResultReceiver(Handler handler) {
            super(handler);
        }

        @Override // android.os.ResultReceiver
        protected void onReceiveResult(int resultCode, Bundle resultData) {
            VLog.d(VivoTextViewImpl.TAG, "ClipboardResultReceiver onReceiveResult resultCode:" + resultCode + " resultData:" + resultData);
            VivoTextViewImpl.this.showClipboardDialog();
        }
    }

    public void scrollByForInputMethod(int dx, int dy) {
        if (this.mTextView != null) {
            int scrollX = this.mTextView.getScrollX();
            int scrollY = this.mTextView.getScrollY();
            int nx = scrollX + dx;
            int padding = this.mTextView.getTotalPaddingTop() + this.mTextView.getTotalPaddingBottom();
            Layout layout = this.mTextView.getLayout();
            int ny = Math.max(Math.min(scrollY + dy, layout.getHeight() - (this.mTextView.getHeight() - padding)), 0);
            VLog.d(TAG, "scrollByForInputMethod scrollX:" + scrollX + " scrollY:" + scrollY + " nx:" + nx + " ny:" + ny);
            Touch.scrollTo(this.mTextView, this.mTextView.getLayout(), nx, ny);
        }
    }

    public void startTextLive(Context context) throws RemoteException {
        VLog.d(TAG, "start live text");
        if (this.mTouchLiveTextManager == null) {
            this.mTouchLiveTextManager = VTouchLiveTextManager.getInstance();
        }
        if (this.mTouchLiveTextListener == null) {
            this.mTouchLiveTextListener = new VTouchLiveTextListener(this.mTouchLiveTextManager, this.mTextView);
        }
        boolean ret = this.mTouchLiveTextManager.startInput();
        if (!ret) {
            this.mTouchLiveTextManager.start(this.mContext);
        }
    }

    public void stopTextLive() {
        if (this.mTouchLiveTextManager != null) {
            VLog.d(TAG, "stop live text");
            this.mTouchLiveTextManager.stop(this.mContext);
            this.mTouchLiveTextManager = null;
        }
        if (this.mTouchLiveTextListener != null) {
            this.mTouchLiveTextListener = null;
        }
    }

    private void hideClipboardDialogIfNeed() {
        ClipboardManager clipboard = (ClipboardManager) this.mContext.getSystemService(VSupClipboardCoWorkImpl.CLIPBOARD_WHAT);
        boolean showing = clipboard.isClipboardInputShowing();
        if (showing) {
            clipboard.hideClipboardInput(false);
        }
    }

    private void setTextViewLongClickEnable(boolean z) {
        if (this.mOriginalLongClickFlag == -1) {
            this.mOriginalLongClickFlag = this.mTextView.isLongClickable() ? 1 : 0;
        }
        if (this.mOriginalLongClickFlag == 0) {
            return;
        }
        this.mTextView.setLongClickable(z);
    }

    public int[] getSystemColorIntArray() {
        ViewRootImpl viewRootImpl;
        if (this.mTextView != null && (viewRootImpl = this.mTextView.getViewRootImpl()) != null) {
            return viewRootImpl.getSystemColorIntArray();
        }
        return null;
    }

    public void setPaintSystemColor(Paint paint) {
        int[] colorWheel;
        if (isSupportSystemColor(this.mTextView) && (colorWheel = getSystemColorIntArray()) != null) {
            boolean isNightMode = isFosNightMode(this.mContext);
            int baseColor = colorWheel[2];
            if (isNightMode) {
                baseColor = colorWheel[1];
            }
            int a = Math.min(255, Math.max(0, 76)) << 24;
            int rgb = 16777215 & baseColor;
            paint.setColor(a + rgb);
        }
    }

    private static boolean isFosNightMode(Context context) {
        int mode = context.getResources().getConfiguration().uiMode & 48;
        return mode == 32;
    }

    private boolean isSupportSystemColor(TextView textView) {
        boolean support = true;
        String textClass = "";
        if (textView != null) {
            textClass = textView.getClass().getName();
        }
        if (textClass.equals("com.tencent.mm.ui.widget.MMEditText")) {
            support = false;
        }
        VLog.d(TAG, "support system color textClass: " + textClass + " : " + support);
        return support;
    }

    private boolean isSystemApp() {
        ApplicationInfo applicationInfo = this.mContext.getApplicationInfo();
        if (applicationInfo != null) {
            return applicationInfo.isSystemApp();
        }
        return false;
    }

    public boolean isSupportTextStretchLimitAppList() {
        if (this.mIsSystemApp) {
            return true;
        }
        return false;
    }

    public boolean isSupportLayoutEngineNonSystemAppList() {
        String packageName = this.mContext.getPackageName();
        if ("com.sina.weibo".equals(packageName)) {
            return true;
        }
        return false;
    }

    public boolean isUsedVivoSansFont(Typeface typeface) {
        if (Typeface.isDefaultFont && typeface == null) {
            return true;
        }
        if (Typeface.isDefaultFont && typeface != null) {
            String systemFontFamilyName = typeface.getSystemFontFamilyName();
            if (TextUtils.isEmpty(systemFontFamilyName)) {
                return typeface.checkIfVivoSansSCVF();
            }
            if (systemFontFamilyName.contains("OpticalSize") || systemFontFamilyName.equals("sans-serif")) {
                return true;
            }
        }
        if (!Typeface.isDefaultFont && typeface != null) {
            return typeface.checkIfVivoSansSCVF();
        }
        return false;
    }

    private static boolean verifyDefaultFontByOs4() throws ErrnoException {
        if (!IS_OS4_ROM_VERSION) {
            return false;
        }
        String path = "";
        if (FtBuild.isOverSeas()) {
            return false;
        }
        try {
            path = Os.readlink(FONT_PATH);
        } catch (ErrnoException e) {
            e.printStackTrace();
        }
        return path.contains("DroidSansFallbackBBK");
    }

    public boolean isUsedAospFont() {
        if (verifyAospFont()) {
            return true;
        }
        return false;
    }

    private static boolean verifyAospFont() throws ErrnoException {
        String path = "";
        if (!FtBuild.isOverSeas()) {
            try {
                path = Os.readlink(FONT_PATH);
            } catch (ErrnoException e) {
                e.printStackTrace();
            }
            return path.contains(RO_REGULAR_TTF);
        }
        return false;
    }

    public boolean isCanHandleDragClipData(DragEvent event, TextView view) {
        OnReceiveContentListener listener = view == null ? null : view.getOnReceiveContentListener();
        ClipDescription description = event.getClipDescription();
        VLog.d(TAG, "can hadle clip data description:" + (description != null ? description.toString() : " null") + " listener:" + listener);
        if (description != null) {
            VLog.d(TAG, " containsUri: !containsOnlyText:" + (!containsOnlyText(description)));
            if (listener != null || containsOnlyText(description)) {
                return true;
            }
            return false;
        }
        return true;
    }

    private boolean containsOnlyText(ClipDescription description) {
        for (int i = 0; i < description.getMimeTypeCount(); i++) {
            String mimeType = description.getMimeType(i);
            if (mimeType == null || !mimeType.startsWith("text/")) {
                return false;
            }
        }
        return true;
    }

    public void setCustomAutoFillEnable(boolean isEnable) {
        this.mIsCustomAutoFillEnable = isEnable;
    }

    public boolean isCustomAutoFillEnable() {
        return this.mIsCustomAutoFillEnable;
    }

    public void noteTextViewChanged(Context context, CharSequence text) {
        if (context != null && text != null) {
            String pkgName = context.getPackageName();
            if (VspaManager.getInstance().isTextViewFilter(text.toString())) {
                GameWatchManager.getInstance().gather("text_view_filter", pkgName, Integer.valueOf(Process.myPid()), text.toString());
                VLog.d(TAG, "noteTextViewChanged text =  " + ((Object) text));
            }
        }
    }

    public boolean isUpdateTextColorByRamLess() {
        return IS_SUPPORT_RAMLESS && this.mIsSystemApp;
    }
}
