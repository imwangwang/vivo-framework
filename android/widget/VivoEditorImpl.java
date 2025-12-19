package android.widget;

import android.R;
import android.app.KeyguardManager;
import android.app.admin.DevicePolicyManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.SystemProperties;
import android.os.UserHandle;
import android.provider.Settings;
import android.text.Layout;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.LeadingMarginSpan;
import android.util.FtDeviceInfo;
import android.view.ActionMode;
import android.view.Menu;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewRootImpl;
import android.view.WindowInsets;
import android.widget.Editor;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.android.internal.app.VigourTierWrap;
import com.vivo.common.utils.VLog;
import com.vivo.framework.themeicon.ThemeIconManager;
import com.vivo.vcodetransbase.EventTransfer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;
import vivo.app.clipboard.VTouchLiveTextManager;
import vivo.app.clipboard.VcdUtils;
import vivo.content.res.VivoThemeZipFile;

/* loaded from: classes.dex */
public class VivoEditorImpl implements IVivoEditor {
    static final int ID_START_SELECTING_TEXT = 16908328;
    private static final int LUMINANCE_THREHOLD = 230;
    static final int MENU_ITEM_ORDER_CLIPBOARD = 9;
    static final int MENU_ITEM_ORDER_TEXTLIVE = 16;
    private static final String S_XSPACE_STATUS_KEY = "xspace_launcher_status";
    static final String TAG = "VivoEditorImpl";
    private static final HashSet<Integer> mActionIdForFlipSecondScreen = new HashSet<>();
    private static final HashSet<String> mFilterProcessTextAty;
    private static final HashSet<String> mWhiteProcessTextAty;
    private ColorFilter mCursorColorFilter;
    private Editor mEditor;
    private ColorFilter mHandleColorFilter;
    private ForegroundColorSpan mMarkDragDrapTextSpan;
    private TextView mTextView;
    private ThemeIconManager mThemeIconManager;
    boolean isVivoRomStyle = true;
    private HashMap<String, String> mData = new HashMap<>();
    protected boolean mVivoClipboradEnable = true;
    protected boolean isWhiteStyle = true;
    protected String VIVO_SECURE_INPUTMETHOD_DATABASE = "vivo_secure_input_method";
    private DevicePolicyManager mDevicePolicyManager = null;

    static {
        mActionIdForFlipSecondScreen.add(Integer.valueOf(R.id.copy));
        mActionIdForFlipSecondScreen.add(Integer.valueOf(R.id.cut));
        mActionIdForFlipSecondScreen.add(Integer.valueOf(R.id.paste));
        mActionIdForFlipSecondScreen.add(Integer.valueOf(R.id.pasteAsPlainText));
        mActionIdForFlipSecondScreen.add(Integer.valueOf(R.id.selectAll));
        mActionIdForFlipSecondScreen.add(16908328);
        mFilterProcessTextAty = new HashSet<>();
        mWhiteProcessTextAty = new HashSet<>();
        mFilterProcessTextAty.add("com.UCMobile.main.UCMobile");
        mFilterProcessTextAty.add("com.netease.nr.biz.plugin.searchnews.SearchResultActivity");
        mFilterProcessTextAty.add("com.ss.android.article.base.feature.search.SearchSelectedActivity");
        mFilterProcessTextAty.add("com.ss.android.article.base.feature.search.textlistener.SearchSelectedActivity");
        mFilterProcessTextAty.add("com.tencent.mtt.search.ProcessTextActivity");
        mFilterProcessTextAty.add("com.opera.android.PrivateSearch");
        mFilterProcessTextAty.add("com.qihoo.browser.activity.SplashActivity");
        mFilterProcessTextAty.add("com.android.bytedance.search.select.SearchSelectedActivity");
        mWhiteProcessTextAty.add("com.vivo.translator.view.activity.FloatActivity");
    }

    public VivoEditorImpl(Editor editor, TextView textView) {
        if (editor == null) {
            VLog.i(TAG, "container is " + editor);
        }
        if (textView == null) {
            VLog.i(TAG, "textView is " + textView);
        }
        this.mEditor = editor;
        this.mTextView = textView;
        this.mThemeIconManager = ThemeIconManager.getInstance();
    }

    public void dummy() {
    }

    public boolean isVivoRomStyle() {
        return this.isVivoRomStyle;
    }

    public boolean isVivoClipboradEnable() {
        return this.mVivoClipboradEnable;
    }

    public int getCustomErrorX() {
        int offset;
        TextView.Drawables dr = this.mTextView.mDrawables;
        int arrowDistance = (int) this.mTextView.getResources().getDimension(51118438);
        int layoutDirection = this.mTextView.getLayoutDirection();
        switch (layoutDirection) {
            case 1:
                offset = dr != null ? dr.mDrawableSizeLeft : 0;
                int errorX = ((this.mTextView.getWidth() - this.mEditor.mErrorPopup.getWidth()) - this.mTextView.getPaddingLeft()) + ((-offset) / 2) + arrowDistance;
                return -errorX;
            default:
                offset = dr != null ? dr.mDrawableSizeRight : 0;
                int errorX2 = ((this.mTextView.getWidth() - this.mEditor.mErrorPopup.getWidth()) - this.mTextView.getPaddingRight()) + ((-offset) / 2) + arrowDistance;
                return errorX2;
        }
    }

    public boolean needPositionEnd(int offset, float x) {
        char last = 0;
        if (offset > 0) {
            last = this.mTextView.getText().charAt(offset - 1);
        }
        return x > ((float) ((this.mTextView.getLeft() + this.mTextView.getRight()) / 2)) && last != '\n';
    }

    public void checkMinOffset() {
        Editor.SelectionModifierCursorController selectionController = this.mEditor.getSelectionController();
        int minOffset = selectionController.getMinTouchOffset();
        int maxOffset = selectionController.getMaxTouchOffset();
        if (minOffset < 0 || maxOffset < 0) {
            int offsetForPosition = this.mTextView.getOffsetForPosition(this.mEditor.mLastDownPositionX, this.mEditor.mLastDownPositionY);
            selectionController.mMaxTouchOffset = offsetForPosition;
            selectionController.mMinTouchOffset = offsetForPosition;
        }
    }

    public void populateMenuWithItemsExt(Menu menu) {
        if (!IVigourTierConfig.VIGOUR_OVER_SEAS_OS && !this.isWhiteStyle) {
            menu.removeItem(R.id.shareText);
        }
        boolean isPasswordInputType = isPasswordInputType(this.mTextView.getInputType());
        boolean imeSecure = "1".equals(Settings.Secure.getString(this.mTextView.getContext().getContentResolver(), this.VIVO_SECURE_INPUTMETHOD_DATABASE)) && isPasswordInputType;
        boolean isFlipSecondScreen = "flip".equals(FtDeviceInfo.getDeviceType()) && this.mTextView.getDisplay() != null && this.mTextView.getDisplay().getDisplayId() == 1;
        if (this.mTextView.isInputMethodTarget() && !this.mTextView.hasSelection() && !imeSecure && !isFlipSecondScreen) {
            if (IVigourTierConfig.VIGOUR_OVER_SEAS_OS) {
                menu.add(0, R.id.switchInputMethod, 17, 51250108).setShowAsAction(1);
            } else {
                menu.add(0, R.id.switchInputMethod, 17, 51250108).setShowAsAction(0);
            }
        }
        if (!IVigourTierConfig.VIGOUR_OVER_SEAS_OS || IVigourTierConfig.VIGOUR_OVER_SEAS_VOS2) {
            boolean isNotInSuperPowerSaveMode = !SystemProperties.getBoolean("sys.super_power_save", false);
            boolean isRootUser = UserHandle.myUserId() == 0;
            if (this.mTextView.canSearch() && isNotInSuperPowerSaveMode && isRootUser && couldWebSearch() && isPackageEnable("com.vivo.browser", this.mTextView.getContext())) {
                menu.add(0, 51183964, 12, 51249959).setShowAsAction(1);
            }
        }
        String pkg = this.mTextView.getContext().getPackageName();
        if (!IVigourTierConfig.VIGOUR_OVER_SEAS_OS && VigourTierWrap.isFoldable && "com.android.settings".equals(pkg)) {
            menu.removeItem(R.id.shareText);
        }
        boolean z = IVigourTierConfig.CLIPBOARD_VOS_2_1;
        if (this.mDevicePolicyManager == null) {
            this.mDevicePolicyManager = (DevicePolicyManager) this.mTextView.getContext().getSystemService("device_policy");
        }
        if (this.mDevicePolicyManager != null) {
            int state = this.mDevicePolicyManager.getRestrictionPolicy(null, 306, UserHandle.myUserId());
            if (1 != state && this.mVivoClipboradEnable && this.mTextView.canShowClipboardDialog() && this.mTextView.isTextEditable()) {
                menu.add(0, 51183693, 9, 51250115).setShowAsAction(1);
            }
        }
        boolean isPassword = this.mTextView.isAnyPasswordInputType() || this.mTextView.hasPasswordTransformationMethod();
        if (!this.mTextView.hasSelection() && this.mTextView.isTextEditable() && VTouchLiveTextManager.getInstance().isSupportLiveTextInput(this.mTextView.getContext()) && !isMultOrFreeFormMode() && !isPassword) {
            menu.add(0, 51183872, 16, 51250114).setShowAsAction(1);
        }
    }

    private boolean couldWebSearch() {
        return "1".equals(Settings.Global.getString(this.mTextView.getContext().getContentResolver(), "device_provisioned"));
    }

    private boolean isPasswordInputType(int inputType) {
        int variation = inputType & 4095;
        return variation == 129 || variation == 225 || variation == 18;
    }

    public void updateSelectAllItemExt(Menu menu) {
        boolean canSelectAll = this.mTextView.canSelectAllText();
        boolean selectItemExists = menu.findItem(16908328) != null;
        boolean canCopy = this.mTextView.canCopy();
        if (!canCopy && canSelectAll && !selectItemExists) {
            menu.add(0, 16908328, 7, 51249240).setShowAsAction(2);
        } else if (canCopy && selectItemExists) {
            menu.removeItem(16908328);
        }
    }

    public void vcd_lc_1(Context context, String id, String label, String name, String data) {
        VcdUtils.vcd_lc_1(context, id, label, name, data);
    }

    public void vcd_lc_1(Context context, String id, String label, HashMap<String, String> data) {
        VcdUtils.vcd_lc_1(context, id, label, data);
    }

    public int getminOffsetForEndCursor(TextView mTextView, boolean needPositionEnd, int minOffset) {
        if (isSupportEndCurssor(mTextView, needPositionEnd)) {
            Layout layout = mTextView.getLayout();
            int line = layout.getLineForOffset(minOffset, false);
            if (minOffset == layout.getLineEnd(line)) {
                return minOffset - 1;
            }
            return minOffset;
        }
        return minOffset;
    }

    public boolean isSupportEndCurssor(TextView mTextView, boolean needPositionEnd) {
        return isVivoRomStyle() && !(mTextView.isEndCursorSupport() && !needPositionEnd && mTextView.isEndCursorSupportFlag());
    }

    public boolean isSupportedActivity(String activityname, CharSequence label, boolean vivoTranslateEnable) {
        VLog.d(TAG, "check activity name and label name:" + activityname + " label:" + ((Object) label));
        if (mWhiteProcessTextAty.contains(activityname)) {
            return true;
        }
        if (mFilterProcessTextAty.contains(activityname)) {
            return false;
        }
        return (vivoTranslateEnable && isForbidenTranslator(label)) ? false : true;
    }

    public boolean isShowAssistMenuItem(String title) {
        boolean isInSuperPowerSaveMode = SystemProperties.getBoolean("sys.super_power_save", false);
        return !isInSuperPowerSaveMode || this.mTextView == null || title == null;
    }

    private boolean isPackageEnable(String packageName, Context context) throws PackageManager.NameNotFoundException {
        ApplicationInfo pInfo = null;
        if (packageName == null || context == null || packageName.equals("")) {
            return false;
        }
        try {
            pInfo = context.getPackageManager().getApplicationInfo(packageName, 0);
        } catch (PackageManager.NameNotFoundException e) {
            VLog.d(TAG, "" + packageName + " is not found");
        }
        return pInfo != null && pInfo.enabled;
    }

    public boolean shouldHideClipboard() {
        return false;
    }

    public void startInsertionActionMode(Editor.TextActionModeCallback callback) {
    }

    public void onPrepareActionModeExt(ActionMode mode, Menu menu) {
        if (isInApLockMode()) {
            menu.removeGroup(R.id.textAssist);
            menu.removeItem(R.id.shareText);
            menu.removeItem(51183964);
        }
        onReCheckActionMode(mode, menu);
    }

    public boolean isInApLockMode() {
        boolean lockStatus = "0".equals(SystemProperties.get("persist.vendor.subsidylock", "-1"));
        VLog.d(TAG, "VivoEditorImpl isInApLockMode lockStatus:" + lockStatus);
        return lockStatus;
    }

    private boolean isMultOrFreeFormMode() {
        if (this.mTextView != null) {
            int mode = this.mTextView.getContext().getResources().getConfiguration().windowConfiguration.getWindowingMode();
            if (mode == 6 || mode == 5) {
                return true;
            }
            return false;
        }
        return false;
    }

    /* JADX WARN: Removed duplicated region for block: B:9:0x0022  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void onReCheckActionMode(android.view.ActionMode r8, android.view.Menu r9) {
        /*
            r7 = this;
            java.lang.String r0 = "flip"
            java.lang.String r1 = android.util.FtDeviceInfo.getDeviceType()
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L22
            android.widget.TextView r0 = r7.mTextView
            android.view.Display r0 = r0.getDisplay()
            if (r0 == 0) goto L22
            android.widget.TextView r0 = r7.mTextView
            android.view.Display r0 = r0.getDisplay()
            int r0 = r0.getDisplayId()
            r1 = 1
            if (r0 != r1) goto L22
            goto L23
        L22:
            r1 = 0
        L23:
            r0 = r1
            boolean r1 = r7.isDeviceLocked()
            java.lang.StringBuilder r2 = new java.lang.StringBuilder
            r2.<init>()
            java.lang.String r3 = "reCheck menu action mode locked:"
            java.lang.StringBuilder r2 = r2.append(r3)
            java.lang.StringBuilder r2 = r2.append(r1)
            java.lang.String r2 = r2.toString()
            java.lang.String r3 = "VivoEditorImpl"
            com.vivo.common.utils.VLog.d(r3, r2)
            if (r0 != 0) goto L45
            if (r1 == 0) goto Lb7
        L45:
            java.util.HashSet r2 = new java.util.HashSet
            r2.<init>()
            java.util.ArrayList r3 = new java.util.ArrayList
            r3.<init>()
            java.util.HashSet<java.lang.Integer> r4 = android.widget.VivoEditorImpl.mActionIdForFlipSecondScreen
            r2.addAll(r4)
            if (r1 == 0) goto L6a
            r4 = 16908322(0x1020022, float:2.3877324E-38)
            java.lang.Integer r4 = java.lang.Integer.valueOf(r4)
            r2.remove(r4)
            r4 = 16908337(0x1020031, float:2.3877366E-38)
            java.lang.Integer r4 = java.lang.Integer.valueOf(r4)
            r2.remove(r4)
        L6a:
            if (r9 == 0) goto Lb7
            int r4 = r9.size()
            if (r4 <= 0) goto Lb7
            r4 = 0
        L73:
            int r5 = r9.size()
            if (r4 >= r5) goto L99
            android.view.MenuItem r5 = r9.getItem(r4)
            int r6 = r5.getItemId()
            java.lang.Integer r6 = java.lang.Integer.valueOf(r6)
            boolean r6 = r2.contains(r6)
            if (r6 != 0) goto L96
            int r6 = r5.getItemId()
            java.lang.Integer r6 = java.lang.Integer.valueOf(r6)
            r3.add(r6)
        L96:
            int r4 = r4 + 1
            goto L73
        L99:
            int r4 = r3.size()
            if (r4 <= 0) goto Lb7
            java.util.Iterator r4 = r3.iterator()
        La3:
            boolean r5 = r4.hasNext()
            if (r5 == 0) goto Lb7
            java.lang.Object r5 = r4.next()
            java.lang.Integer r5 = (java.lang.Integer) r5
            int r6 = r5.intValue()
            r9.removeItem(r6)
            goto La3
        Lb7:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: android.widget.VivoEditorImpl.onReCheckActionMode(android.view.ActionMode, android.view.Menu):void");
    }

    private boolean isDeviceLocked() {
        try {
            KeyguardManager keyguardManager = (KeyguardManager) this.mTextView.getContext().getSystemService(KeyguardManager.class);
            if (keyguardManager != null) {
                return keyguardManager.isDeviceLocked();
            }
            return false;
        } catch (Exception e) {
            VLog.d(TAG, "device locked error:" + e.getMessage());
            return false;
        }
    }

    public boolean isTranslator(String activityname) {
        VLog.d(TAG, "isTranslator activityname:" + activityname);
        if ("com.vivo.translator.view.activity.FloatActivity".equals(activityname)) {
            return true;
        }
        VLog.d(TAG, "isTranslator false");
        return false;
    }

    public boolean isVivoTranslateEnable(List<ResolveInfo> resolveInfos) {
        for (ResolveInfo info : resolveInfos) {
            if (!TextUtils.isEmpty(info.activityInfo.name) && "com.vivo.translator.view.activity.FloatActivity".equals(info.activityInfo.name)) {
                return true;
            }
        }
        return false;
    }

    public boolean isForbidenTranslator(CharSequence selectText) {
        if (!TextUtils.isEmpty(selectText) && regexMatch(selectText.toString().toLowerCase())) {
            VLog.d(TAG, "isForbidenTranslator true selectText:" + ((Object) selectText));
            return true;
        }
        VLog.d(TAG, "isForbidenTranslator false selectText:" + ((Object) selectText));
        return false;
    }

    private boolean regexMatch(String content) {
        Pattern pattern = Pattern.compile("\\u7ffb\\u8bd1|\\u7ffb\\u8a33|\\ubc88\\uc5ed|\\u7ffb\\u8b6f|translate|translator");
        return pattern.matcher(content).find();
    }

    public int[] getSystemColorIntArray() {
        ViewRootImpl viewRootImpl;
        if (this.mTextView != null && (viewRootImpl = this.mTextView.getViewRootImpl()) != null) {
            return viewRootImpl.getSystemColorIntArray();
        }
        return null;
    }

    public void saveCursorColorFilter(Drawable cursorDrawable) {
        if (cursorDrawable != null) {
            this.mCursorColorFilter = cursorDrawable.getColorFilter();
        }
    }

    public void saveHandleColorFilter(Drawable handleDrawable) {
        if (handleDrawable != null) {
            this.mHandleColorFilter = handleDrawable.getColorFilter();
        }
    }

    public void setCursorSystemColor(Drawable cursorDrawable) {
        if (!isSupportSystemColor(this.mTextView)) {
            return;
        }
        int[] colorWheel = getSystemColorIntArray();
        boolean isNightMode = isFosNightMode(this.mTextView.getContext());
        if (colorWheel != null) {
            int tintColor = colorWheel[2];
            if (isNightMode) {
                tintColor = colorWheel[1];
            }
            cursorDrawable.setColorFilter(tintColor, PorterDuff.Mode.SRC_IN);
            return;
        }
        cursorDrawable.setColorFilter(null);
    }

    public void setHandleViewSystemColor(Drawable handleDrawable) {
        if (!isSupportSystemColor(this.mTextView)) {
            return;
        }
        int[] colorWheel = getSystemColorIntArray();
        boolean isNightMode = isFosNightMode(this.mTextView.getContext());
        if (colorWheel != null) {
            int tintColor = colorWheel[2];
            if (isNightMode) {
                tintColor = colorWheel[1];
            }
            handleDrawable.setColorFilter(tintColor, PorterDuff.Mode.SRC_IN);
            return;
        }
        handleDrawable.setColorFilter(null);
    }

    private int getColorWithAlpha(float alpha, int baseColor) {
        int a = Math.min(255, Math.max(0, (int) (255.0f * alpha))) << 24;
        int rgb = 16777215 & baseColor;
        return a + rgb;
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

    public boolean getSupportOverlapHandleView(Context context) {
        String pkg = context.getPackageName();
        if (pkg.equals("com.android.notes")) {
            return false;
        }
        return true;
    }

    public int getMagnifierCornerRadius(Context context) throws Resources.NotFoundException {
        int cornerRadius = context.getResources().getDimensionPixelSize(51118964);
        if (this.mThemeIconManager != null) {
            int fillletLevel = this.mThemeIconManager.getSystemFilletLevel();
            switch (fillletLevel) {
                case 0:
                    int cornerRadius2 = context.getResources().getDimensionPixelSize(51118960);
                    return cornerRadius2;
                case 1:
                    int cornerRadius3 = context.getResources().getDimensionPixelSize(51118961);
                    return cornerRadius3;
                case 2:
                    int cornerRadius4 = context.getResources().getDimensionPixelSize(51118962);
                    return cornerRadius4;
                case 3:
                    int cornerRadius5 = context.getResources().getDimensionPixelSize(51118963);
                    return cornerRadius5;
                default:
                    int cornerRadius6 = context.getResources().getDimensionPixelSize(51118964);
                    return cornerRadius6;
            }
        }
        return cornerRadius;
    }

    public Drawable getMagnifierPopupOverlay(Context context) throws Resources.NotFoundException {
        if (!isFosNightMode(context)) {
            return null;
        }
        Drawable popupOverlay = context.getResources().getDrawable(50465247, null);
        if (this.mThemeIconManager != null) {
            int filletLevel = this.mThemeIconManager.getSystemFilletLevel();
            switch (filletLevel) {
                case 0:
                    return context.getResources().getDrawable(50465248, null);
                case 1:
                    return context.getResources().getDrawable(50465249, null);
                case 2:
                    return context.getResources().getDrawable(50465250, null);
                case 3:
                    return context.getResources().getDrawable(50465251, null);
                default:
                    return popupOverlay;
            }
        }
        return popupOverlay;
    }

    private boolean isFosNightMode(Context context) {
        int mode = context.getResources().getConfiguration().uiMode & 48;
        return mode == 32;
    }

    public boolean isNeedToggleActionMode(ActionMode textActionMode, MotionEvent event) {
        int oldSelectionStart = this.mTextView.getSelectionStart();
        int oldSelectionEnd = this.mTextView.getSelectionEnd();
        int curOffset = this.mTextView.getOffsetForPosition(event.getX(), event.getY());
        boolean isImeVisible = false;
        WindowInsets insets = this.mTextView.getRootWindowInsets();
        if (insets != null && insets.isVisible(WindowInsets.Type.ime())) {
            isImeVisible = true;
        }
        int mode = this.mTextView.getContext().getResources().getConfiguration().windowConfiguration.getWindowingMode();
        boolean isFreeForm = mode == 5;
        VLog.d(TAG, " isImeVisible:" + isImeVisible + " isFreeForm:" + isFreeForm);
        if (textActionMode != null || oldSelectionStart != curOffset || oldSelectionEnd != curOffset) {
            return false;
        }
        if ((!isImeVisible && !isFreeForm && !VivoThemeZipFile.PKG_ANDROID.equals(this.mTextView.getContext().getOpPackageName())) || !this.mTextView.hasFocus()) {
            return false;
        }
        return true;
    }

    public View.DragShadowBuilder getTextThumbnailBuilder(int start, int end) {
        float horizontalStart;
        float horizontalEnd;
        boolean singleLine;
        int selectWidth;
        int selectHeight;
        int textWidth;
        int selectWidth2;
        ViewGroup shadowParent = (ViewGroup) View.inflate(this.mTextView.getContext(), 50528583, null);
        TextView shadowTextView = (TextView) shadowParent.findViewById(51184010);
        if (shadowParent == null || shadowTextView == null) {
            throw new IllegalArgumentException("Unable to inflate text drag thumbnail");
        }
        Layout layout = this.mTextView.getLayout();
        CharSequence text = this.mTextView.getTransformedText(start, end);
        if (layout == null) {
            horizontalStart = 0.0f;
            horizontalEnd = 0.0f;
            singleLine = false;
            selectWidth = 0;
            selectHeight = 0;
        } else {
            float horizontalStart2 = layout.getPrimaryHorizontal(start);
            float horizontalEnd2 = layout.getPrimaryHorizontal(end);
            int firstLine = layout.getLineForOffset(start);
            int endLine = layout.getLineForOffset(end);
            boolean singleLine2 = firstLine == endLine;
            VLog.d(TAG, "Text Thumbnail firstLine:" + firstLine + " endLine:" + endLine);
            if (singleLine2) {
                selectWidth2 = (int) (horizontalEnd2 - horizontalStart2);
            } else {
                int selectWidth3 = endLine - firstLine;
                if (selectWidth3 + 1 <= 4) {
                    selectWidth2 = 0;
                } else {
                    endLine = (firstLine + 4) - 1;
                    selectWidth2 = 0;
                }
            }
            int selectTop = layout.getLineTop(firstLine);
            int selectBottom = layout.getLineBottom(endLine) + 10;
            int selectHeight2 = selectBottom - selectTop;
            horizontalStart = horizontalStart2;
            horizontalEnd = horizontalEnd2;
            singleLine = singleLine2;
            selectHeight = selectWidth2;
            selectWidth = selectHeight2;
        }
        int left = this.mTextView.getPaddingStart();
        int right = this.mTextView.getPaddingEnd();
        int top = this.mTextView.getPaddingTop();
        int bottom = this.mTextView.getPaddingBottom();
        float textSize = this.mTextView.getTextSize();
        int textWidth2 = (this.mTextView.getWidth() - left) - right;
        if (singleLine && selectHeight > 0) {
            textWidth = Math.min(textWidth2, selectHeight);
        } else {
            textWidth = textWidth2;
        }
        int textHeight = (this.mTextView.getHeight() - top) - bottom;
        if (selectWidth > 0) {
            textHeight = Math.min(textHeight, selectWidth);
        }
        int gravity = this.mTextView.getGravity();
        Typeface typeface = this.mTextView.getTypeface();
        VLog.d(TAG, "Text Thumbnail textSize:" + textSize + " textWidth:" + textWidth + " textHeight:" + textHeight + " gravity:" + gravity + " horizontalStart:" + horizontalStart + " singleLine:" + singleLine + " layout:" + layout);
        shadowTextView.setTextSize(0, textSize);
        shadowTextView.setTypeface(typeface);
        ColorStateList colorStateList = this.mTextView.getTextColors();
        if (colorStateList != null && colorStateList.getColors().length != 0 && isCloseToWhiteColor(colorStateList.getColors())) {
            shadowTextView.setTextColor(-16777216);
        } else {
            shadowTextView.setTextColor(colorStateList);
        }
        if (singleLine) {
            shadowTextView.setGravity(8388627);
            shadowTextView.setText(text);
            shadowTextView.setMaxLines(1);
            shadowTextView.setEllipsize(TextUtils.TruncateAt.END);
            setSingleLineTextViewParams(textWidth, -2, shadowTextView);
        } else {
            shadowTextView.setGravity(8388627);
            if (horizontalStart > 0.0f) {
                shadowTextView.setText(getLeadingMarginSpanString(text, horizontalStart));
            } else {
                shadowTextView.setText(text);
            }
            shadowTextView.setMaxLines(4);
            shadowTextView.setEllipsize(TextUtils.TruncateAt.END);
            setMultiLineTextViewParams(textWidth, textHeight, shadowTextView);
        }
        shadowParent.setLayoutParams(new ViewGroup.LayoutParams(-2, -2));
        int size = View.MeasureSpec.makeMeasureSpec(0, 0);
        shadowParent.measure(size, size);
        shadowParent.layout(0, 0, shadowParent.getMeasuredWidth(), shadowParent.getMeasuredHeight());
        shadowParent.invalidate();
        return new VDragTextShadowBuilder(shadowParent, 0, 0, 0, 0);
    }

    private SpannableString getLeadingMarginSpanString(CharSequence text, float leadingMargin) {
        SpannableString leadingMarginString = new SpannableString(text);
        LeadingMarginSpan leadingMarginSpan = new LeadingMarginSpan.Standard((int) leadingMargin, 0);
        leadingMarginString.setSpan(leadingMarginSpan, 0, text.length(), 17);
        return leadingMarginString;
    }

    private void setSingleLineTextViewParams(int width, int height, TextView textView) {
        textView.setLayoutParams(new LinearLayout.LayoutParams(width, height));
    }

    private void setMultiLineTextViewParams(int width, int height, TextView textView) {
        textView.setLayoutParams(new LinearLayout.LayoutParams(width, height));
    }

    public void markDragDropText(int start, int end) {
        if (this.mMarkDragDrapTextSpan == null) {
            int baseColor = this.mTextView.getTextColors().getDefaultColor();
            int markColor = getColorWithAlpha(0.3f, baseColor);
            this.mMarkDragDrapTextSpan = new ForegroundColorSpan(markColor);
        }
        VLog.d(TAG, "mark DragDropText mMarkDragDrapTextSpan:" + this.mMarkDragDrapTextSpan);
        this.mTextView.markDragDropText(this.mMarkDragDrapTextSpan, start, end, 17);
    }

    public void restoreDragDropText() {
        VLog.d(TAG, "restore DragDropText mMarkDragDrapTextSpan:" + this.mMarkDragDrapTextSpan);
        if (this.mMarkDragDrapTextSpan != null) {
            this.mTextView.restoreDragDropText(this.mMarkDragDrapTextSpan, 17);
        }
    }

    public List<ResolveInfo> queryProcessTextActivitiesAsUser(Intent intent, Context context) {
        PackageManager packageManager = context.getPackageManager();
        int userId = context.getUserId();
        List<ResolveInfo> unfiltered = packageManager.queryIntentActivitiesAsUser(intent, 0, UserHandle.SYSTEM);
        VLog.d(TAG, "query process text userId:" + userId + " unfiltered:" + (unfiltered != null ? Integer.valueOf(unfiltered.size()) : " null"));
        return unfiltered;
    }

    public boolean isXSpace(int userId, Context context) {
        if (userId == 666) {
            return true;
        }
        return false;
    }

    private boolean isCloseToWhiteColor(int[] colors) {
        int colorValue = colors[0];
        int red = (colorValue >> 16) & 255;
        int green = (colorValue >> 8) & 255;
        int blue = colorValue & 255;
        double luminanceValue = (red * 0.299d) + (green * 0.587d) + (blue * 0.114d);
        VLog.d(TAG, " isCloseToWhiteColor: " + luminanceValue);
        if (luminanceValue < 230.0d) {
            return false;
        }
        return true;
    }

    public void reportDragEvent() throws Resources.NotFoundException, IllegalArgumentException {
        String appName;
        Context context = this.mTextView.getContext();
        HashMap<String, String> params = new HashMap<>();
        String pkgName = context.getPackageName();
        if (context.getApplicationInfo() == null) {
            appName = "";
        } else {
            String appName2 = context.getResources().getString(context.getApplicationInfo().labelRes);
            appName = appName2;
        }
        params.put("uuid", UUID.randomUUID().toString());
        params.put("app_package", pkgName);
        params.put("app_name", appName);
        EventTransfer.getInstance().singleEvent("F652", "F652|10014", System.currentTimeMillis(), 0L, params);
    }
}
