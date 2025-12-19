package com.vivo.clipboard.ui;

import android.R;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Insets;
import android.graphics.PorterDuff;
import android.os.SystemProperties;
import android.os.Vibrator;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ListAdapter;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.android.internal.telephony.VivoRILConstants;
import com.android.internal.widget.VivoMoveSwitch;
import com.vivo.clipboard.VivoSupClipConstans;
import com.vivo.clipboard.VivoSupClipData;
import com.vivo.clipboard.VivoSupHtmlClipData;
import com.vivo.clipboard.VivoSupTextClipData;
import com.vivo.clipboard.ui.VivoClipboardInput;
import com.vivo.common.utils.VLog;
import com.vivo.common.widget.VigourAnimScaleButton;
import com.vivo.fingerprint.FingerprintConstants;
import com.vivo.rms.common.RefreshRateRequester;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import vivo.app.clipboard.ClipboardActionDialog;
import vivo.app.clipboard.ClipboardActionIconItem;
import vivo.app.clipboard.VcdUtils;

/* loaded from: classes.dex */
public class VivoClipboardVosInput extends VivoClipboardInput implements View.OnClickListener, AdapterView.OnItemClickListener, AdapterView.OnItemLongClickListener {
    protected static final String SWITCH_CHECKED = "clipboard_checked";
    protected static final String SWITCH_UNCHECKED = "clipboard_unchecked";
    protected static final String TAG = "VivoClipboardVosInput";
    protected ClipboardActionDialog mActionDialog;
    protected View mClose;
    protected FrameLayout mContentView;
    protected TextView mDeclareText;
    protected View mDeclareView;
    protected TextView mDelete;
    protected AlertDialog mDeleteAllDialog;
    protected ClipboardActionIconItem mDeleteItem;
    protected View mDetailBack;
    protected View mDetailContentPanel;
    protected View mDetailContentParent;
    protected ScrollView mDetailScrollView;
    protected TextView mDetailText;
    protected TextView mDetailTitle;
    protected View mDetailTitlePanel;
    protected ClipboardActionIconItem mDetailsItem;
    protected TextView mEmptyView;
    protected View mExtractContain;
    protected GridView mGridView;
    protected View mInputContain;
    protected View mInputDetail;
    protected int mInputState;
    protected ClipboardActionIconItem mLockItem;
    protected Button mOpenBtn;
    protected VivoMoveSwitch mSwitch;
    protected boolean mSwitchChecked;
    protected TextView mTitle;
    protected View mTitlePanel;
    protected ClipboardActionIconItem mUnlockItem;

    protected interface InputState {
        public static final int INPUT_DECLARE = 0;
        public static final int INPUT_DETAIL = 3;
        public static final int INPUT_EMPTY = 1;
        public static final int INPUT_LIST = 2;
        public static final int INPUT_UNKNOW = -1;
    }

    public VivoClipboardVosInput(Context context, VivoClipboardInput.VivoClipboardInputListener listener) {
        super(context, listener);
        this.mInputState = -1;
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    protected void onInitialize() {
        super.onInitialize();
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    protected void onCreateInputView() throws Resources.NotFoundException {
        super.onCreateInputView();
        this.mInputContain = LayoutInflater.from(this.mContext).inflate(50528566, (ViewGroup) null);
        this.mContentView = (FrameLayout) this.mInputContain.findViewById(51183730);
        this.mTitle = (TextView) this.mInputContain.findViewById(51183733);
        this.mTitlePanel = this.mInputContain.findViewById(51183742);
        this.mDelete = (TextView) this.mInputContain.findViewById(51183737);
        this.mClose = this.mInputContain.findViewById(51183735);
        this.mSwitch = (VivoMoveSwitch) this.mInputContain.findViewById(51183745);
        this.mGridView = (GridView) LayoutInflater.from(this.mContext).inflate(50528571, (ViewGroup) this.mContentView, false);
        this.mDeclareView = LayoutInflater.from(this.mContext).inflate(50528567, (ViewGroup) this.mContentView, false);
        this.mDeclareText = (TextView) this.mDeclareView.findViewById(51183706);
        String statementOneString = getStringfromId(51250121);
        String statetmentTwoString = getStringfromId(51250122);
        this.mDeclareText.setText(statementOneString + "\r\n" + statetmentTwoString);
        this.mOpenBtn = (Button) this.mDeclareView.findViewById(51183698);
        this.mEmptyView = (TextView) LayoutInflater.from(this.mContext).inflate(50528569, (ViewGroup) this.mContentView, false);
        if (this.mDelete != null) {
            this.mDelete.setOnClickListener(this);
            this.mDelete.setAccessibilityDelegate(new View.AccessibilityDelegate() { // from class: com.vivo.clipboard.ui.VivoClipboardVosInput.1
                @Override // android.view.View.AccessibilityDelegate
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.setClassName(Button.class.getName());
                }
            });
        }
        if (this.mClose != null) {
            this.mClose.setOnClickListener(this);
        }
        this.mInputDetail = LayoutInflater.from(this.mContext).inflate(50528568, (ViewGroup) null);
        this.mDetailBack = this.mInputDetail.findViewById(51183739);
        this.mDetailTitle = (TextView) this.mInputDetail.findViewById(51183738);
        this.mDetailText = (TextView) this.mInputDetail.findViewById(51183707);
        this.mDetailTitlePanel = this.mInputDetail.findViewById(51183740);
        this.mDetailContentPanel = this.mInputDetail.findViewById(51183709);
        this.mDetailContentParent = this.mInputDetail.findViewById(51183708);
        this.mDetailScrollView = (ScrollView) this.mInputDetail.findViewById(51183712);
        if (this.mDetailBack != null) {
            this.mDetailBack.setOnClickListener(this);
        }
        if (this.mOpenBtn != null) {
            this.mOpenBtn.setOnClickListener(this);
        }
        String switch_checked = Settings.Global.getString(this.mContext.getContentResolver(), SWITCH_CHECKED);
        this.mSwitchChecked = SWITCH_CHECKED.equals(switch_checked);
        this.mSwitch.setChecked(this.mSwitchChecked);
        this.mSwitch.setOnBBKCheckedChangeListener(new VivoMoveSwitch.OnCheckedChangeListener() { // from class: com.vivo.clipboard.ui.VivoClipboardVosInput.2
            @Override // com.android.internal.widget.VivoMoveSwitch.OnCheckedChangeListener
            public void onCheckedChanged(VivoMoveSwitch buttonView, boolean isChecked) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
                VivoClipboardVosInput.this.onSwitchChanged(isChecked);
            }
        });
        this.mSwitch.setEnabled(true);
        this.mSwitch.setClickable(true);
        this.mSwitch.setFocusable(true);
        initInputMode();
        updateDeleteEnable();
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
        Insets cutOut = insets.getInsets(WindowInsets.Type.displayCutout());
        VLog.d(TAG, "apply window insets v:" + v + " cutOut:" + cutOut.toString());
        if (this.mInputContain != null) {
            this.mInputContain.getPaddingStart();
            int gridTop = this.mInputContain.getPaddingTop();
            this.mInputContain.getPaddingEnd();
            int gridBottom = this.mInputContain.getPaddingBottom();
            this.mInputContain.setPadding(cutOut.left, gridTop, cutOut.right, gridBottom);
        }
        if (this.mContentView != null) {
            this.mContentView.getPaddingStart();
            int detailTop = this.mContentView.getPaddingTop();
            this.mContentView.getPaddingEnd();
            int detailBottom = this.mContentView.getPaddingBottom();
            this.mContentView.setPadding(cutOut.left, detailTop, cutOut.right, detailBottom);
        }
        if (this.mExtractContain != null) {
            this.mExtractContain.getPaddingStart();
            int extractTop = this.mExtractContain.getPaddingTop();
            this.mExtractContain.getPaddingEnd();
            int extractBottom = this.mExtractContain.getPaddingBottom();
            this.mExtractContain.setPadding(cutOut.left, extractTop, cutOut.right, extractBottom);
        }
        return insets;
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    protected void onStartInputView() {
        super.onStartInputView();
        if (this.mInputContent != null) {
            this.mInputContent.removeAllViews();
            this.mInputContent.addView(this.mInputContain, new FrameLayout.LayoutParams(-1, -1));
        }
        if (this.mGridView != null) {
            this.mGridView.setAdapter((ListAdapter) this.mInputDataAdapter);
            this.mGridView.setOnItemClickListener(this);
            this.mGridView.setOnItemLongClickListener(this);
        }
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    protected void onFinishInputView() {
        super.onFinishInputView();
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    protected boolean onEvaluateFullscreenMode(EditorInfo editorInfo) {
        Configuration config = this.mContext.getResources().getConfiguration();
        if (config.orientation != 2) {
            return false;
        }
        return editorInfo == null || ((editorInfo.imeOptions & FingerprintConstants.FINGERPRINT_TYPE_NO_PROMPT) == 0 && (editorInfo.internalImeOptions & 1) == 0);
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    protected View onCreateExtractView() {
        this.mExtractContain = LayoutInflater.from(this.mContext).inflate(50528570, (ViewGroup) null);
        this.mInputExtractText = (VivoClipboardExtractEditText) this.mExtractContain.findViewById(51183727);
        this.mInputExtractDone = (VigourAnimScaleButton) this.mExtractContain.findViewById(51183726);
        if (this.mInputExtractDone != null) {
            this.mInputExtractDone.setOnClickListener(new View.OnClickListener() { // from class: com.vivo.clipboard.ui.VivoClipboardVosInput$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.lambda$onCreateExtractView$0(view);
                }
            });
        }
        return this.mExtractContain;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onCreateExtractView$0(View v) {
        this.mInputListener.onClose();
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    public void onWindowShown() throws Resources.NotFoundException {
        applyMaterialYouOverlay();
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    public void onWindowHidden() {
        VLog.d(TAG, "on window hide delete all:" + this.mDeleteAllDialog + " action:" + this.mActionDialog);
        if (this.mDeleteAllDialog != null) {
            this.mDeleteAllDialog.hide();
        }
        if (this.mActionDialog != null) {
            this.mActionDialog.hide();
        }
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    protected void onDestroy() {
        VLog.d(TAG, "on window destroy delete all:" + this.mDeleteAllDialog + " action:" + this.mActionDialog);
        if (this.mDeleteAllDialog != null && this.mDeleteAllDialog.isShowing()) {
            VLog.d(TAG, "on window destroy delete all111:" + this.mDeleteAllDialog + " action:" + this.mActionDialog);
            this.mDeleteAllDialog.getWindow().setWindowAnimations(0);
            this.mDeleteAllDialog.dismiss();
            this.mDeleteAllDialog = null;
        }
        if (this.mActionDialog != null && this.mActionDialog.isShowing()) {
            this.mActionDialog.getWindow().setWindowAnimations(0);
            this.mActionDialog.dismiss();
            this.mActionDialog = null;
        }
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    protected void onDataSetChanged() {
        VLog.d(TAG, "data changed state:" + this.mInputState + " empty:" + this.mInputDataAdapter.isEmpty());
        switch (this.mInputState) {
            case 1:
                if (!this.mInputDataAdapter.isEmpty()) {
                    switchToListMode();
                    break;
                }
                break;
            case 2:
                if (this.mInputDataAdapter.isEmpty()) {
                    switchToEmptyMode();
                    break;
                } else {
                    this.mGridView.clearChoices();
                    this.mGridView.invalidate();
                    break;
                }
        }
        updateDeleteEnable();
    }

    protected void deleteAllClipboardItem() throws Resources.NotFoundException {
        showDeleteAllDialog();
    }

    protected void onDeleteAllClipboardItem() {
        this.mInputDataAdapter.deleteUnLockedItem();
        this.mInputDataAdapter.notifyDataSetChanged();
    }

    protected void showDeleteAllDialog() throws Resources.NotFoundException {
        AlertDialog.Builder builder;
        if (isNightMode(this.mContext)) {
            builder = new AlertDialog.Builder(this.mContext, 51314957);
        } else {
            builder = new AlertDialog.Builder(this.mContext, 51314958);
        }
        builder.setTitle(51250117);
        builder.setMessage(51250104);
        builder.setPositiveButton(51250105, new DialogInterface.OnClickListener() { // from class: com.vivo.clipboard.ui.VivoClipboardVosInput.3
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int id) {
                VivoClipboardVosInput.this.onDeleteAllClipboardItem();
            }
        });
        builder.setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.vivo.clipboard.ui.VivoClipboardVosInput.4
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int id) {
            }
        });
        this.mDeleteAllDialog = builder.create();
        this.mDeleteAllDialog.create();
        if (checkMaterialYouOverlayEnable(this.mContext)) {
            View topPanel = this.mDeleteAllDialog.getWindow().findViewById(R.id.to_org_unit);
            View contentPanel = this.mDeleteAllDialog.getWindow().findViewById(R.id.connectedDevice);
            View buttonPanel = this.mDeleteAllDialog.getWindow().findViewById(R.id.buttonPanel);
            TextView alertTitle = (TextView) this.mDeleteAllDialog.getWindow().findViewById(R.id.alertTitle);
            TextView message = (TextView) this.mDeleteAllDialog.getWindow().findViewById(R.id.message);
            View btnDivider = this.mDeleteAllDialog.getWindow().findViewById(51183668);
            boolean nightMode = isNightMode(this.mContext);
            if (nightMode) {
                int colorN20 = this.mContext.getResources().getColor(R.color.system_neutral1_800);
                int colorN90 = this.mContext.getResources().getColor(R.color.system_neutral1_100);
                int colorP80 = this.mContext.getResources().getColor(R.color.system_accent1_200);
                if (alertTitle != null) {
                    alertTitle.setTextColor(ColorStateList.valueOf(colorN90));
                }
                if (message != null) {
                    message.setTextColor(ColorStateList.valueOf(colorN90));
                }
                if (btnDivider != null) {
                    btnDivider.setBackgroundTintList(ColorStateList.valueOf(getColorWithAlpha(0.2f, colorN90)));
                    btnDivider.setBackgroundTintMode(PorterDuff.Mode.MULTIPLY);
                }
                this.mDeleteAllDialog.getButton(-1).setTextColor(ColorStateList.valueOf(colorP80));
                this.mDeleteAllDialog.getButton(-2).setTextColor(ColorStateList.valueOf(colorP80));
                if (topPanel != null && contentPanel != null && buttonPanel != null) {
                    topPanel.setBackgroundTintList(ColorStateList.valueOf(colorN20));
                    topPanel.setBackgroundTintMode(PorterDuff.Mode.MULTIPLY);
                    contentPanel.setBackgroundTintList(ColorStateList.valueOf(colorN20));
                    contentPanel.setBackgroundTintMode(PorterDuff.Mode.MULTIPLY);
                    buttonPanel.setBackgroundTintList(ColorStateList.valueOf(colorN20));
                    buttonPanel.setBackgroundTintMode(PorterDuff.Mode.MULTIPLY);
                }
            } else {
                int colorN10 = this.mContext.getResources().getColor(R.color.system_neutral1_900);
                int colorN95 = this.mContext.getResources().getColor(R.color.system_neutral1_50);
                int colorP40 = this.mContext.getResources().getColor(R.color.system_accent1_600);
                if (alertTitle != null) {
                    alertTitle.setTextColor(ColorStateList.valueOf(colorN10));
                }
                if (message != null) {
                    message.setTextColor(ColorStateList.valueOf(colorN10));
                }
                if (btnDivider != null) {
                    btnDivider.setBackgroundTintList(ColorStateList.valueOf(colorN95));
                    btnDivider.setBackgroundTintMode(PorterDuff.Mode.MULTIPLY);
                }
                this.mDeleteAllDialog.getButton(-1).setTextColor(ColorStateList.valueOf(colorP40));
                this.mDeleteAllDialog.getButton(-2).setTextColor(ColorStateList.valueOf(colorP40));
            }
        }
        Window window = this.mDeleteAllDialog.getWindow();
        WindowManager.LayoutParams params = window.getAttributes();
        params.privateFlags |= 16;
        params.type = VivoRILConstants.RIL_REQUEST_GET_SMS_PARAMS;
        if (this.mCurToken != null) {
            params.token = this.mCurToken;
        }
        params.gravity = 17;
        window.setAttributes(params);
        this.mDeleteAllDialog.show();
    }

    protected void showActionDialog(AdapterView<?> parent, View v, int position, long id) {
        this.mActionDialog = new ClipboardActionDialog(this.mContext);
        boolean isLock = this.mInputDataAdapter.getItemLockedState(position);
        List<View> actions = createActionItem(isLock, position);
        this.mActionDialog.setIconItems(actions);
        Window window = this.mActionDialog.getWindow();
        window.setFlags(VivoSupClipConstans.MAX_TEXT_LENGTH, VivoSupClipConstans.MAX_TEXT_LENGTH);
        WindowManager.LayoutParams params = window.getAttributes();
        params.privateFlags |= 16;
        params.type = VivoRILConstants.RIL_REQUEST_GET_SMS_PARAMS;
        params.width = -1;
        params.height = this.mInputContain.getMeasuredHeight();
        params.dimAmount = 0.6f;
        params.y = 0;
        params.gravity = 80;
        if (this.mCurToken != null) {
            params.token = this.mCurToken;
        }
        window.setAttributes(params);
        this.mActionDialog.show();
    }

    protected List<View> createActionItem(boolean isLock, int position) {
        if (this.mDeleteItem == null) {
            this.mDeleteItem = new ClipboardActionIconItem(this.mContext, null);
            String deletestring = getStringfromId(51250105);
            this.mDeleteItem.initialize(deletestring, 50464668);
            this.mDeleteItem.setOnClickListener(this);
        }
        this.mDeleteItem.setTag(new VivoClipboardInput.ClipboardMenuItemTag(1, position));
        if (this.mDetailsItem == null) {
            this.mDetailsItem = new ClipboardActionIconItem(this.mContext, null);
            String detailsstring = getStringfromId(51250106);
            this.mDetailsItem.initialize(detailsstring, 50464671);
            this.mDetailsItem.setOnClickListener(this);
        }
        this.mDetailsItem.setTag(new VivoClipboardInput.ClipboardMenuItemTag(2, position));
        if (this.mLockItem == null) {
            this.mLockItem = new ClipboardActionIconItem(this.mContext, null);
            String lockstring = getStringfromId(51250112);
            this.mLockItem.initialize(lockstring, 50464679);
            this.mLockItem.setTag(new VivoClipboardInput.ClipboardMenuItemTag(3, position));
            this.mLockItem.setOnClickListener(this);
        }
        this.mLockItem.setTag(new VivoClipboardInput.ClipboardMenuItemTag(3, position));
        if (this.mUnlockItem == null) {
            this.mUnlockItem = new ClipboardActionIconItem(this.mContext, null);
            String unlockstring = getStringfromId(51250116);
            this.mUnlockItem.initialize(unlockstring, 50464689);
            this.mUnlockItem.setOnClickListener(this);
        }
        this.mUnlockItem.setTag(new VivoClipboardInput.ClipboardMenuItemTag(4, position));
        ArrayList<View> list = new ArrayList<>();
        if (isLock) {
            list.add(this.mDetailsItem);
            list.add(this.mUnlockItem);
        } else {
            list.add(this.mDeleteItem);
            list.add(this.mDetailsItem);
            list.add(this.mLockItem);
        }
        return list;
    }

    protected void deleteClipboardItem(int position) {
        if (this.mInputDataAdapter != null && position >= 0 && position < this.mInputDataAdapter.getCount() && !this.mInputDataAdapter.getItemLockedState(position)) {
            this.mInputDataAdapter.deleteSelectedItem(position);
        }
        if (this.mActionDialog != null && this.mActionDialog.isShowing()) {
            this.mActionDialog.dismiss();
        }
        this.mActionDialog = null;
        VcdUtils.vcd_lc_1(this.mContext, "232", "23219", "deleteClick", "1");
    }

    protected void lockClipboardItem(int position, boolean lock) {
        if (this.mInputDataAdapter != null && position >= 0 && position < this.mInputDataAdapter.getCount()) {
            if (!lock) {
                if (this.mInputDataAdapter.getLockedNumber() >= 10) {
                    Toast.makeText(this.mContext, getStringfromId(51250111), 0).show();
                    if (this.mActionDialog != null && this.mActionDialog.isShowing()) {
                        this.mActionDialog.dismiss();
                    }
                    this.mActionDialog = null;
                    return;
                }
                Toast.makeText(this.mContext, getStringfromId(51250110), 0).show();
            }
            this.mInputDataAdapter.updateItemLockedState(position);
            VcdUtils.vcd_lc_1(this.mContext, "232", "23216", lock ? "lockClick" : "unlockClick", "1");
        }
        if (this.mActionDialog != null && this.mActionDialog.isShowing()) {
            this.mActionDialog.dismiss();
        }
        this.mActionDialog = null;
    }

    protected void initInputMode() {
        if (this.mSwitchChecked) {
            if (this.mInputDataAdapter.isEmpty()) {
                switchToEmptyMode();
                return;
            } else {
                switchToListMode();
                return;
            }
        }
        switchToDeclarationMode();
    }

    protected void swtichToDetailMode(int position) {
        if (this.mInputContent != null) {
            this.mInputContent.removeAllViews();
            this.mInputContent.addView(this.mInputDetail, new FrameLayout.LayoutParams(-1, -1));
            if (position >= 0 && position < this.mInputDataAdapter.getCount()) {
                showClipboardDetail(position);
            }
            this.mInputState = 3;
        }
        if (this.mActionDialog != null && this.mActionDialog.isShowing()) {
            this.mActionDialog.dismiss();
        }
        this.mActionDialog = null;
        VcdUtils.vcd_lc_1(this.mContext, "232", "23218", "detailClick", "1");
    }

    protected void switchToListMode() {
        VLog.d(TAG, "switch to list state:" + this.mInputState + " view:" + this.mInputContent);
        if (this.mInputContent != null && this.mInputState != 2) {
            this.mInputContent.removeAllViews();
            this.mInputContent.addView(this.mInputContain, new FrameLayout.LayoutParams(-1, -1));
            this.mContentView.removeAllViews();
            this.mContentView.addView(this.mGridView);
            if (this.mDetailScrollView != null) {
                this.mDetailScrollView.scrollTo(0, 0);
            }
            this.mInputState = 2;
            this.mInputContent.invalidate();
        }
    }

    protected void switchToEmptyMode() {
        VLog.d(TAG, "switch to empty state:" + this.mInputState + " view:" + this.mInputContent);
        if (this.mInputContent != null && this.mInputState != 1) {
            this.mInputContent.removeAllViews();
            this.mInputContent.addView(this.mInputContain, new FrameLayout.LayoutParams(-1, -1));
            this.mContentView.removeAllViews();
            this.mContentView.addView(this.mEmptyView);
            this.mInputState = 1;
            this.mInputContent.invalidate();
        }
    }

    protected void switchToDeclarationMode() {
        VLog.d(TAG, "switch to declration state:" + this.mInputState + " view:" + this.mInputContent);
        if (this.mInputContent != null && this.mInputState != 0) {
            this.mInputContent.removeAllViews();
            this.mInputContent.addView(this.mInputContain, new FrameLayout.LayoutParams(-1, -1));
            this.mContentView.removeAllViews();
            this.mContentView.addView(this.mDeclareView, new FrameLayout.LayoutParams(-1, -1));
            this.mInputState = 0;
            this.mInputContent.invalidate();
        }
    }

    protected void switchToInputMode() {
        VLog.d(TAG, "switch to input empty:" + this.mInputDataAdapter.isEmpty());
        if (this.mInputDataAdapter.isEmpty()) {
            switchToEmptyMode();
        } else {
            switchToListMode();
        }
    }

    protected void updateDeleteEnable() {
        if (this.mInputDataAdapter.isEmpty() || !this.mSwitchChecked) {
            this.mDelete.setEnabled(false);
            this.mDelete.setClickable(false);
            this.mDelete.setAlpha(0.3f);
        } else {
            this.mDelete.setEnabled(true);
            this.mDelete.setClickable(true);
            this.mDelete.setAlpha(1.0f);
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) throws IllegalAccessException, Resources.NotFoundException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        switch (v.getId()) {
            case 51183698:
                if (this.mSwitch != null) {
                    this.mSwitch.performClick();
                }
                onSwitchChanged(true);
                break;
            case 51183735:
                closeClipboard();
                break;
            case 51183737:
                deleteAllClipboardItem();
                break;
            case 51183739:
                switchToInputMode();
                break;
        }
        Object vTag = v.getTag();
        if (vTag != null && (vTag instanceof VivoClipboardInput.ClipboardMenuItemTag)) {
            VivoClipboardInput.ClipboardMenuItemTag iTag = (VivoClipboardInput.ClipboardMenuItemTag) vTag;
            int VIEW_TAG = iTag.itemType;
            int position = iTag.itemPosition;
            switch (VIEW_TAG) {
                case 1:
                    deleteClipboardItem(position);
                    break;
                case 2:
                    swtichToDetailMode(position);
                    break;
                case 3:
                    lockClipboardItem(position, false);
                    break;
                case 4:
                    lockClipboardItem(position, true);
                    break;
            }
        }
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> parent, View v, int position, long id) {
        VivoSupClipData vivoSupClipData = this.mInputDataAdapter.getItem(position);
        int supClipboardType = vivoSupClipData.getType();
        if (supClipboardType == 1) {
            VivoSupTextClipData vivoSupTextClipData = (VivoSupTextClipData) vivoSupClipData;
            CharSequence text = vivoSupTextClipData.getText();
            this.mInputListener.onCommit(text, 1);
        } else if (supClipboardType == 2) {
            VivoSupHtmlClipData vivoSupHtmlClipData = (VivoSupHtmlClipData) vivoSupClipData;
            CharSequence text2 = vivoSupHtmlClipData.getText();
            this.mInputListener.onCommit(text2, 1);
        }
    }

    @Override // android.widget.AdapterView.OnItemLongClickListener
    public boolean onItemLongClick(AdapterView<?> parent, View v, int position, long id) {
        VLog.d(TAG, "item long click position:" + position);
        showActionDialog(parent, v, position, id);
        return true;
    }

    protected void showClipboardDetail(int position) {
        int type = this.mInputDataAdapter.getSupClipType(position);
        CharSequence textContent = null;
        switch (type) {
            case 1:
                VivoSupTextClipData vivoSupTextClipData = (VivoSupTextClipData) this.mInputDataAdapter.getItem(position);
                textContent = vivoSupTextClipData.getText();
                break;
            case 2:
                VivoSupHtmlClipData vivoSupHtmlClipData = (VivoSupHtmlClipData) this.mInputDataAdapter.getItem(position);
                textContent = vivoSupHtmlClipData.getText();
                break;
        }
        if (textContent != null && textContent.length() > 65536) {
            textContent = textContent.subSequence(0, RefreshRateRequester.FP_ARG2_FLAGS_MASK);
        }
        this.mDetailText.setText(textContent);
    }

    private void vibratorPro() throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        int isSupportLinearMotor = SystemProperties.getInt("persist.vivo.support.lra", 0);
        if (isSupportLinearMotor == 1) {
            Vibrator vibrator = (Vibrator) this.mContext.getSystemService(Vibrator.class);
            Class clazz = vibrator.getClass();
            try {
                Method method = clazz.getDeclaredMethod("vibratorPro", Integer.TYPE, Long.TYPE, Integer.TYPE);
                if (method != null) {
                    method.invoke(vibrator, 113, -1, -1);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onSwitchChanged(boolean isChecked) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (isChecked) {
            switchToInputMode();
            Settings.Global.putString(this.mContext.getContentResolver(), SWITCH_CHECKED, SWITCH_CHECKED);
        } else {
            switchToDeclarationMode();
            Settings.Global.putString(this.mContext.getContentResolver(), SWITCH_CHECKED, SWITCH_UNCHECKED);
        }
        this.mSwitchChecked = isChecked;
        updateDeleteEnable();
        vibratorPro();
    }

    private void applyMaterialYouOverlay() throws Resources.NotFoundException {
        if (!checkMaterialYouOverlayEnable(this.mContext)) {
            return;
        }
        boolean lightMode = !isNightMode(this.mContext);
        if (lightMode) {
            int colorN10 = this.mContext.getResources().getColor(R.color.system_neutral1_900);
            int colorN95 = this.mContext.getResources().getColor(R.color.system_neutral1_50);
            int colorN99 = this.mContext.getResources().getColor(R.color.system_neutral1_10);
            int colorP40 = this.mContext.getResources().getColor(R.color.system_accent1_600);
            int colorP100 = this.mContext.getResources().getColor(R.color.system_accent1_0);
            if (this.mClose != null) {
                this.mClose.setBackgroundTintList(ColorStateList.valueOf(colorN10));
                this.mClose.setBackgroundTintMode(PorterDuff.Mode.SRC_IN);
            }
            if (this.mTitle != null) {
                this.mTitle.setBackgroundTintList(ColorStateList.valueOf(colorN10));
                this.mTitle.setBackgroundTintMode(PorterDuff.Mode.SRC_IN);
            }
            if (this.mDetailTitle != null) {
                this.mDetailTitle.setBackgroundTintList(ColorStateList.valueOf(colorN10));
                this.mDetailTitle.setBackgroundTintMode(PorterDuff.Mode.SRC_IN);
            }
            if (this.mTitlePanel != null) {
                this.mTitlePanel.setBackgroundColor(getColorWithAlpha(0.4f, colorN95));
            }
            if (this.mContentView != null) {
                this.mContentView.setBackgroundColor(getColorWithAlpha(0.8f, colorN95));
            }
            if (this.mDetailBack != null) {
                this.mDetailBack.setBackgroundTintList(ColorStateList.valueOf(colorN10));
                this.mDetailBack.setBackgroundTintMode(PorterDuff.Mode.SRC_IN);
            }
            if (this.mDetailText != null) {
                this.mDetailText.setBackgroundTintList(ColorStateList.valueOf(colorN10));
                this.mDetailText.setBackgroundTintMode(PorterDuff.Mode.SRC_IN);
            }
            if (this.mDetailTitlePanel != null) {
                this.mDetailTitlePanel.setBackgroundColor(getColorWithAlpha(0.4f, colorN95));
            }
            if (this.mDetailContentPanel != null) {
                this.mDetailContentPanel.setBackgroundColor(getColorWithAlpha(0.8f, colorN95));
            }
            if (this.mDetailContentParent != null) {
                this.mDetailContentParent.setBackgroundColor(getColorWithAlpha(1.0f, colorN99));
            }
            if (this.mOpenBtn != null) {
                this.mOpenBtn.setTextColor(ColorStateList.valueOf(colorP100));
                this.mOpenBtn.setBackgroundTintList(ColorStateList.valueOf(colorP40));
                this.mOpenBtn.setBackgroundTintMode(PorterDuff.Mode.SRC_IN);
            }
            if (this.mInputExtractDone != null) {
                this.mInputExtractDone.setTextColor(ColorStateList.valueOf(colorP40));
                return;
            }
            return;
        }
        int colorN20 = this.mContext.getResources().getColor(R.color.system_neutral1_800);
        int colorN30 = this.mContext.getResources().getColor(R.color.system_neutral1_700);
        int colorN90 = this.mContext.getResources().getColor(R.color.system_neutral1_100);
        int colorP20 = this.mContext.getResources().getColor(R.color.system_accent1_800);
        int colorP80 = this.mContext.getResources().getColor(R.color.system_accent1_200);
        if (this.mClose != null) {
            this.mClose.setBackgroundTintList(ColorStateList.valueOf(colorN90));
            this.mClose.setBackgroundTintMode(PorterDuff.Mode.SRC_IN);
        }
        if (this.mTitle != null) {
            this.mTitle.setBackgroundTintList(ColorStateList.valueOf(colorN90));
            this.mTitle.setBackgroundTintMode(PorterDuff.Mode.SRC_IN);
        }
        if (this.mDetailTitle != null) {
            this.mDetailTitle.setBackgroundTintList(ColorStateList.valueOf(colorN90));
            this.mDetailTitle.setBackgroundTintMode(PorterDuff.Mode.SRC_IN);
        }
        if (this.mTitlePanel != null) {
            this.mTitlePanel.setBackgroundTintList(ColorStateList.valueOf(getColorWithAlpha(1.0f, colorN20)));
            this.mTitlePanel.setBackgroundTintMode(PorterDuff.Mode.SRC_IN);
        }
        if (this.mContentView != null) {
            this.mContentView.setBackgroundColor(getColorWithAlpha(1.0f, colorN30));
        }
        if (this.mDetailBack != null) {
            this.mDetailBack.setBackgroundTintList(ColorStateList.valueOf(colorN90));
            this.mDetailBack.setBackgroundTintMode(PorterDuff.Mode.SRC_IN);
        }
        if (this.mDetailText != null) {
            this.mDetailText.setBackgroundTintList(ColorStateList.valueOf(colorN90));
            this.mDetailText.setBackgroundTintMode(PorterDuff.Mode.SRC_IN);
        }
        if (this.mDetailTitlePanel != null) {
            this.mDetailTitlePanel.setBackgroundColor(getColorWithAlpha(1.0f, colorN20));
        }
        if (this.mDetailContentPanel != null) {
            this.mDetailContentPanel.setBackgroundColor(getColorWithAlpha(1.0f, colorN30));
        }
        if (this.mDetailContentParent != null) {
            this.mDetailContentParent.setBackgroundColor(getColorWithAlpha(1.0f, colorN20));
        }
        if (this.mOpenBtn != null) {
            this.mOpenBtn.setTextColor(ColorStateList.valueOf(colorP20));
            this.mOpenBtn.setBackgroundTintList(ColorStateList.valueOf(colorP80));
            this.mOpenBtn.setBackgroundTintMode(PorterDuff.Mode.SRC_IN);
        }
        if (this.mInputExtractDone != null) {
            this.mInputExtractDone.setTextColor(ColorStateList.valueOf(colorP80));
        }
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    public VivoClipboardInputDataAdapter createInputAdapter(Context context, int userId) {
        return new VivoClipboardInputVosDataAdapter(context, userId);
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    public int getImmHeight(int immHeight) {
        if (this.mFullscreenMode) {
            return 720;
        }
        if (immHeight > 150) {
            boolean isGestureType = getGestureBarVisible();
            if (isGestureType) {
                boolean showGestureIndicator = isShowIndicatorVOS();
                if (showGestureIndicator) {
                    int gestrueBarHeight = getGestrueBarHeight();
                    return immHeight + gestrueBarHeight;
                }
                return immHeight;
            }
            return immHeight;
        }
        return 900;
    }
}
