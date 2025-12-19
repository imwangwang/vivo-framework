package com.vivo.clipboard.ui;

import android.R;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Insets;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.UserHandle;
import android.provider.Settings;
import android.text.Html;
import android.util.FtFeature;
import android.util.LruCache;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import android.view.blur.BlurMaterial;
import android.view.inputmethod.EditorInfo;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.TextView;
import android.widget.Toast;
import com.android.internal.telephony.VivoRILConstants;
import com.vivo.clipboard.IVivoSupClipboardBitmapBinder;
import com.vivo.clipboard.VivoSupClipConstans;
import com.vivo.clipboard.VivoSupClipData;
import com.vivo.clipboard.VivoSupClipboardCallback;
import com.vivo.clipboard.VivoSupClipboardConnect;
import com.vivo.clipboard.VivoSupClipboardManager;
import com.vivo.clipboard.VivoSupHtmlClipData;
import com.vivo.clipboard.VivoSupImageClipData;
import com.vivo.clipboard.VivoSupMulImageClipData;
import com.vivo.clipboard.VivoSupTextClipData;
import com.vivo.clipboard.ui.VivoClipboardInput;
import com.vivo.common.utils.FontSizeLimitUtils;
import com.vivo.common.utils.VLog;
import com.vivo.common.widget.VigourAnimScaleButton;
import com.vivo.fingerprint.FingerprintConstants;
import com.vivo.frameworkui.vigourdialog.DialogRequestParameters;
import com.vivo.frameworkui.vigourdialog.VivoDialogCallbackDefault;
import com.vivo.frameworkui.vigourdialog.VivoDialogHelper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import vivo.app.clipboard.ClipboardActionDialog;
import vivo.app.clipboard.ClipboardActionIconItem;
import vivo.app.clipboard.VcdUtils;

/* loaded from: classes.dex */
public class VivoClipboardFosInput extends VivoClipboardInput implements View.OnClickListener, AdapterView.OnItemClickListener, AdapterView.OnItemLongClickListener, View.OnTouchListener {
    private static final int BITMAP_CACHE_SIZE = 50;
    protected static final String TAG = "VivoClipboardFosInput";
    private static final boolean isSupportRealBlur = FtFeature.isFeatureSupport("vivo.software.realtimeblur");
    private float ALPHA_END_VALUE;
    private float ALPHA_STAR_VALUE;
    private PathInterpolator deleteAllInterpolator;
    private PathInterpolator downUpInterpolator;
    protected Html.ImageGetter imgGetter;
    protected ClipboardActionDialog mActionDialog;
    private ObjectAnimator mAlphaDownAnimator;
    private ObjectAnimator mAlphaUpAnimator;
    protected TextView mClose;
    protected Drawable mDamagedDrawable;
    protected TextView mDelete;
    protected AlertDialog mDeleteAllDialog;
    private VivoDialogHelper mDeleteDialogHelper;
    private String mDeleteDialogResult;
    protected ClipboardActionIconItem mDeleteItem;
    protected View mDetailBack;
    protected LinearLayout mDetailContent;
    protected TextView mDetailTitle;
    protected View mDetailTitleDivider;
    protected View mDetailTitlePanel;
    protected ClipboardActionIconItem mDetailsItem;
    protected View mExtractContain;
    protected GridView mGridView;
    private final LruCache<String, Bitmap> mHtmlBitmapCache;
    protected View mInputDetail;
    protected View mInputGrid;
    protected Handler mLoadImageHandler;
    protected ClipboardActionIconItem mLockItem;
    protected int mMarginHorizontal;
    protected int mPaddingHorizontal;
    protected TextView mTitle;
    protected View mTitleDivider;
    protected View mTitlePanel;
    protected ClipboardActionIconItem mUnlockItem;

    public VivoClipboardFosInput(Context context, VivoClipboardInput.VivoClipboardInputListener listener) {
        super(context, listener);
        this.mDeleteDialogResult = null;
        this.mLoadImageHandler = null;
        this.mHtmlBitmapCache = new LruCache<>(50);
        this.downUpInterpolator = new PathInterpolator(0.25f, 0.45f, 0.3f, 1.0f);
        this.deleteAllInterpolator = new PathInterpolator(0.25f, 0.1f, 0.25f, 1.0f);
        this.ALPHA_STAR_VALUE = 1.0f;
        this.ALPHA_END_VALUE = 0.3f;
        this.imgGetter = new Html.ImageGetter() { // from class: com.vivo.clipboard.ui.VivoClipboardFosInput.10
            @Override // android.text.Html.ImageGetter
            public Drawable getDrawable(String uriStr) {
                Drawable drawable = null;
                Bitmap bitmap = null;
                try {
                    if (VivoClipboardFosInput.this.mHtmlBitmapCache.get(uriStr) != null) {
                        bitmap = (Bitmap) VivoClipboardFosInput.this.mHtmlBitmapCache.get(uriStr);
                        drawable = new BitmapDrawable(VivoClipboardFosInput.this.mContext.getResources(), bitmap);
                    } else {
                        drawable = VivoClipboardFosInput.this.mDamagedDrawable;
                    }
                    int edgeWidth = VivoClipboardFosInput.this.mMarginHorizontal + VivoClipboardFosInput.this.mPaddingHorizontal;
                    int[] widthAndHeight = VivoClipboardFosInput.this.getDetailImgWidthAndHeight(VivoClipboardFosInput.this.mContext, VivoClipboardFosInput.this.mDetailContent.getWidth(), edgeWidth, bitmap);
                    drawable.setBounds(0, 0, widthAndHeight[0], widthAndHeight[1]);
                } catch (Exception e) {
                    VLog.v(VivoClipboardFosInput.TAG, "parse bitmap occurs error " + e);
                }
                return drawable;
            }
        };
        this.mDamagedDrawable = context.getResources().getDrawable(50464081, null);
        this.mLoadImageHandler = new Handler();
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    public int getImmHeight(int immHeight) {
        if (this.mFullscreenMode) {
            return 720;
        }
        if (immHeight > 150) {
            boolean isGestureType = getGestureBarVisible();
            boolean isThreeStageType = isThreeStageNavType();
            if (isGestureType || isThreeStageType) {
                boolean showGestureIndicator = isShowIndicatorFOS();
                if (showGestureIndicator && isRaisedNavgationBar()) {
                    int raisedNavgationValue = getRaisedNavgationValue();
                    return immHeight + raisedNavgationValue;
                }
                return immHeight;
            }
            return immHeight;
        }
        return 900;
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    protected void onInitialize() {
        super.onInitialize();
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    protected void onCreateInputView() {
        super.onCreateInputView();
        this.mInputGrid = LayoutInflater.from(this.mContext).inflate(50528565, (ViewGroup) null);
        this.mTitle = (TextView) this.mInputGrid.findViewById(51183733);
        this.mDelete = (TextView) this.mInputGrid.findViewById(51183737);
        this.mClose = (TextView) this.mInputGrid.findViewById(51183735);
        this.mTitlePanel = this.mInputGrid.findViewById(51183742);
        this.mTitleDivider = this.mInputGrid.findViewById(51183717);
        this.mGridView = (GridView) this.mInputGrid.findViewById(51183714);
        if (this.mDelete != null) {
            this.mDelete.setOnClickListener(this);
            this.mDelete.setOnTouchListener(this);
        }
        if (this.mClose != null) {
            this.mClose.setOnClickListener(this);
            this.mClose.setOnTouchListener(this);
        }
        this.mInputDetail = LayoutInflater.from(this.mContext).inflate(50528563, (ViewGroup) null);
        this.mDetailBack = this.mInputDetail.findViewById(51183739);
        this.mDetailTitle = (TextView) this.mInputDetail.findViewById(51183738);
        this.mDetailContent = (LinearLayout) this.mInputDetail.findViewById(51183708);
        this.mDetailTitlePanel = this.mInputDetail.findViewById(51183740);
        this.mDetailTitleDivider = this.mInputDetail.findViewById(51183717);
        if (this.mDetailBack != null) {
            this.mDetailBack.setOnClickListener(this);
        }
    }

    private void updateDeleteTittle() {
        if (this.mDelete != null) {
            if (this.mInputDataAdapter != null && this.mInputDataAdapter.getCount() >= 1) {
                this.mDelete.setClickable(true);
                this.mDelete.setEnabled(true);
                this.mDelete.setAlpha(1.0f);
            } else {
                this.mDelete.setClickable(false);
                this.mDelete.setEnabled(false);
                this.mDelete.setAlpha(0.3f);
            }
        }
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    protected void onStartInputView() {
        boolean isMaterialSucess;
        super.onStartInputView();
        if (this.mInputContent != null) {
            this.mInputContent.removeAllViews();
            this.mInputContent.setBackgroundColor(this.mContext.getColor(50856175));
            this.mInputContent.addView(this.mInputGrid, new FrameLayout.LayoutParams(-1, -1));
        }
        if (isSupportRealBlur && this.mTitlePanel != null) {
            this.mTitlePanel.setBackgroundColor(0);
            try {
                if (isNightMode(this.mContext)) {
                    isMaterialSucess = this.mTitlePanel.setMaterial(BlurMaterial.COMMON_WIDGET_MATERIAL_DARK_2, 2);
                } else {
                    isMaterialSucess = this.mTitlePanel.setMaterial(202, 2);
                }
                if (!isMaterialSucess) {
                    this.mTitlePanel.setBackgroundResource(50464657);
                }
            } catch (Exception e) {
                VLog.e(TAG, "realBlurException" + e);
            }
        }
        if (this.mGridView != null) {
            this.mGridView.setSpringEffect(true);
            this.mGridView.setAdapter((ListAdapter) this.mInputDataAdapter);
            this.mGridView.setOnItemClickListener(this);
            this.mGridView.setOnItemLongClickListener(this);
            this.mGridView.setOnScrollListener(new AbsListView.OnScrollListener() { // from class: com.vivo.clipboard.ui.VivoClipboardFosInput.1
                @Override // android.widget.AbsListView.OnScrollListener
                public void onScrollStateChanged(AbsListView view, int scrollState) {
                    switch (scrollState) {
                        case 1:
                            VivoClipboardFosInput.this.mInputDataAdapter.resetAddAnimCondition();
                            break;
                    }
                }

                @Override // android.widget.AbsListView.OnScrollListener
                public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                }
            });
        }
        updateDeleteTittle();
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
        if (editorInfo == null || ((editorInfo.imeOptions & FingerprintConstants.FINGERPRINT_TYPE_NO_PROMPT) == 0 && (editorInfo.internalImeOptions & 1) == 0)) {
            return true;
        }
        VLog.d(TAG, "onEvaluateFullscreenMode editorInfo:" + editorInfo.imeOptions);
        return false;
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    public void initWindowLayoutParams(Window window) {
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    public boolean isApplyWondowInsets() {
        if (isAvoidCutout() || isThreeNavgationType()) {
            this.mIsApplyWindowInsets = true;
        } else {
            this.mIsApplyWindowInsets = false;
        }
        return this.mIsApplyWindowInsets;
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
        Insets cutOut = insets.getInsets(WindowInsets.Type.displayCutout());
        VLog.d(TAG, "apply window insets v:" + v + " cutOut:" + cutOut.toString());
        if (this.mInputGrid != null) {
            this.mInputGrid.getPaddingStart();
            int gridTop = this.mInputGrid.getPaddingTop();
            this.mInputGrid.getPaddingEnd();
            int gridBottom = this.mInputGrid.getPaddingBottom();
            this.mInputGrid.setPadding(cutOut.left, gridTop, cutOut.right, gridBottom);
        }
        if (this.mInputDetail != null) {
            this.mInputDetail.getPaddingStart();
            int detailTop = this.mInputDetail.getPaddingTop();
            this.mInputDetail.getPaddingEnd();
            int detailBottom = this.mInputDetail.getPaddingBottom();
            this.mInputDetail.setPadding(cutOut.left, detailTop, cutOut.right, detailBottom);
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
    protected View onCreateExtractView() {
        this.mExtractContain = LayoutInflater.from(this.mContext).inflate(50528564, (ViewGroup) null);
        this.mInputExtractText = (VivoClipboardExtractEditText) this.mExtractContain.findViewById(51183727);
        this.mInputExtractDone = (VigourAnimScaleButton) this.mExtractContain.findViewById(51183726);
        if (this.mInputExtractDone != null) {
            this.mInputExtractDone.setOnClickListener(new View.OnClickListener() { // from class: com.vivo.clipboard.ui.VivoClipboardFosInput$$ExternalSyntheticLambda0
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
    protected void onWindowShown() {
        this.mServiceConnect = new VivoSupClipboardConnect(this.mContext);
        this.mServiceConnect.connect();
        if (this.mInputDataAdapter != null) {
            this.mInputDataAdapter.putServiceConnect(this.mServiceConnect);
        }
        applySystemColor();
        applyFontSize();
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    public void onWindowHidden() {
        VLog.d(TAG, "on window hide delete all:" + this.mDeleteAllDialog + " action:" + this.mActionDialog);
        if (this.mDeleteAllDialog != null) {
            this.mDeleteAllDialog.hide();
        }
        if (this.mDeleteDialogHelper != null && this.mDeleteDialogResult != null && !DialogRequestParameters.DIALOG_ID_ERROR.equals(this.mDeleteDialogResult)) {
            try {
                this.mDeleteDialogHelper.hideDialog();
            } catch (IllegalAccessException e) {
                VLog.d(TAG, "VDialog hideDialog exception:" + e + ",DeleteDialogResult:" + this.mDeleteDialogResult);
            }
        }
        if (this.mActionDialog != null) {
            this.mActionDialog.hide();
        }
        this.mServiceConnect.disconnect();
        if (this.mInputDataAdapter != null) {
            this.mInputDataAdapter.clearServiceConnect();
        }
        VcdUtils.vcd_lc_1(this.mContext, "232", "23215", "lockedNum", String.valueOf(this.mInputDataAdapter.getLockedNumber()));
        HashMap<String, String> data = new HashMap<>();
        data.put("button_name", "1");
        data.put("num", String.valueOf(this.mInputDataAdapter.getCount()));
        data.put("locked_num", String.valueOf(this.mInputDataAdapter.getLockedNumber()));
        VcdUtils.vcd_lc_1(this.mContext, "1919", "1919|10006", data);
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
        if (this.mDeleteDialogHelper != null && this.mDeleteDialogResult != null && !DialogRequestParameters.DIALOG_ID_ERROR.equals(this.mDeleteDialogResult)) {
            try {
                this.mDeleteDialogHelper.dismissDialog();
                this.mDeleteDialogHelper = null;
                this.mDeleteDialogResult = null;
            } catch (IllegalAccessException e) {
                VLog.d(TAG, "VDialog onDestroy exception:" + e + ",DeleteDialogResult:" + this.mDeleteDialogResult);
            }
        }
        if (this.mActionDialog != null && this.mActionDialog.isShowing()) {
            this.mActionDialog.getWindow().setWindowAnimations(0);
            this.mActionDialog.dismiss();
            this.mActionDialog = null;
        }
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    protected void onDataSetChanged() {
        if (this.mGridView != null) {
            this.mGridView.clearChoices();
            this.mGridView.invalidate();
        }
        updateDeleteTittle();
    }

    protected void deleteAllClipboardItem() {
        if (this.mDeleteDialogHelper == null) {
            showDeleteAllDialog();
        }
    }

    protected void onDeleteAllClipboardItem() {
        this.mInputDataAdapter.deleteUnLockedItem();
        this.mInputDataAdapter.notifyDataSetChanged();
    }

    protected void showDeleteAllDialog() {
        if (VivoDialogHelper.isSupportVDialog(this.mContext)) {
            this.mDeleteDialogHelper = new VivoDialogHelper();
            DialogRequestParameters parameters = new DialogRequestParameters(1, -3);
            parameters.setTitle(this.mContext.getString(51250104));
            parameters.setPostiveButtonText(this.mContext.getString(51250105));
            parameters.setNegativeButtonText(this.mContext.getString(R.string.cancel));
            parameters.setCanceledOnTouchOutside(false);
            parameters.setWindowType(VivoRILConstants.RIL_REQUEST_GET_SMS_PARAMS);
            this.mDeleteDialogHelper.showCustomDialog(this.mContext, parameters, new AnonymousClass2());
            return;
        }
        showLocalDeleteAllDialog();
    }

    /* renamed from: com.vivo.clipboard.ui.VivoClipboardFosInput$2, reason: invalid class name */
    class AnonymousClass2 extends VivoDialogCallbackDefault {
        AnonymousClass2() {
        }

        @Override // com.vivo.frameworkui.vigourdialog.VivoDialogCallbackDefault, com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onPositiveButtonClicked() {
            VivoClipboardFosInput.this.mDeleteDialogHelper = null;
            VivoClipboardFosInput.this.mUI.post(new Runnable() { // from class: com.vivo.clipboard.ui.VivoClipboardFosInput.2.1
                @Override // java.lang.Runnable
                public void run() {
                    VivoClipboardFosInput.this.onDeleteAllClipboardItem();
                }
            });
        }

        @Override // com.vivo.frameworkui.vigourdialog.VivoDialogCallbackDefault, com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onNegativeButtonClicked() {
            VivoClipboardFosInput.this.mDeleteDialogHelper = null;
        }

        @Override // com.vivo.frameworkui.vigourdialog.VivoDialogCallbackDefault, com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onResult(String reslult) {
            VivoClipboardFosInput.this.mDeleteDialogResult = reslult;
            if (DialogRequestParameters.DIALOG_ID_ERROR.equals(VivoClipboardFosInput.this.mDeleteDialogResult)) {
                VLog.d(VivoClipboardFosInput.TAG, "showDeleteAllDialog-result " + VivoClipboardFosInput.this.mDeleteDialogResult);
                VivoClipboardFosInput.this.mDeleteDialogHelper = null;
                VivoClipboardFosInput.this.mUI.post(new Runnable() { // from class: com.vivo.clipboard.ui.VivoClipboardFosInput$2$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.lambda$onResult$0();
                    }
                });
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onResult$0() {
            VivoClipboardFosInput.this.showLocalDeleteAllDialog();
        }

        @Override // com.vivo.frameworkui.vigourdialog.VivoDialogCallbackDefault, com.vivo.frameworkui.vigourdialog.IDialogCallback
        public WindowManager.LayoutParams modifyWindowParams(WindowManager.LayoutParams params) {
            params.privateFlags |= 16;
            params.type = VivoRILConstants.RIL_REQUEST_GET_SMS_PARAMS;
            if (VivoClipboardInput.mIsTablet) {
                params.gravity = 17;
            } else {
                params.gravity = 80;
            }
            if (VivoClipboardFosInput.this.mCurToken != null) {
                params.token = VivoClipboardFosInput.this.mCurToken;
            }
            return params;
        }
    }

    protected void showLocalDeleteAllDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this.mContext, 51314692);
        builder.setTitle(51250104);
        builder.setPositiveButton(51250105, new DialogInterface.OnClickListener() { // from class: com.vivo.clipboard.ui.VivoClipboardFosInput.3
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int id) {
                VivoClipboardFosInput.this.onDeleteAllClipboardItem();
            }
        });
        builder.setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.vivo.clipboard.ui.VivoClipboardFosInput.4
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int id) {
            }
        });
        this.mDeleteAllDialog = builder.create();
        this.mDeleteAllDialog.create();
        View btnMargin = this.mDeleteAllDialog.getWindow().findViewById(51183672);
        if (btnMargin != null) {
            btnMargin.setVisibility(8);
        }
        if (this.mThemeIconManager != null && this.mThemeIconManager.isEnableSystemColorMode()) {
            int fillletLevel = this.mThemeIconManager.getSystemFilletLevel();
            switch (fillletLevel) {
                case 0:
                    this.mDeleteAllDialog.getButton(-1).setBackgroundResource(50464629);
                    break;
                case 1:
                    this.mDeleteAllDialog.getButton(-1).setBackgroundResource(50464630);
                    break;
                case 2:
                    this.mDeleteAllDialog.getButton(-1).setBackgroundResource(50464631);
                    break;
                case 3:
                    this.mDeleteAllDialog.getButton(-1).setBackgroundResource(50464632);
                    break;
                default:
                    this.mDeleteAllDialog.getButton(-1).setBackgroundResource(50464628);
                    break;
            }
        } else {
            this.mDeleteAllDialog.getButton(-1).setBackgroundResource(50464628);
        }
        this.mDeleteAllDialog.getButton(-1).setTextColor(this.mContext.getColorStateList(50856161));
        this.mDeleteAllDialog.getButton(-1).getPaint().setFontVariationSettings("'wght' 700");
        this.mDeleteAllDialog.getButton(-2).setTextColor(this.mContext.getColorStateList(50856163));
        this.mDeleteAllDialog.getButton(-2).getPaint().setFontVariationSettings("'wght' 600");
        Window window = this.mDeleteAllDialog.getWindow();
        WindowManager.LayoutParams params = window.getAttributes();
        params.privateFlags |= 16;
        params.type = VivoRILConstants.RIL_REQUEST_GET_SMS_PARAMS;
        if (mIsTablet) {
            params.gravity = 17;
        } else {
            params.gravity = 80;
        }
        if (this.mCurToken != null) {
            params.token = this.mCurToken;
        }
        window.setAttributes(params);
        this.mDeleteAllDialog.show();
    }

    protected void showActionDialog(AdapterView<?> parent, View v, int position, long id) {
        boolean isMaterialSucess;
        this.mActionDialog = new ClipboardActionDialog(this.mContext);
        boolean isLock = this.mInputDataAdapter.getItemLockedState(position);
        List<View> actions = createActionItem(isLock, position);
        this.mActionDialog.setIconItems(actions);
        Window window = this.mActionDialog.getWindow();
        window.setFlags(VivoSupClipConstans.MAX_TEXT_LENGTH, VivoSupClipConstans.MAX_TEXT_LENGTH);
        WindowManager.LayoutParams params = window.getAttributes();
        params.privateFlags |= 16;
        params.type = VivoRILConstants.RIL_REQUEST_GET_SMS_PARAMS;
        params.gravity = 80;
        if (this.mCurToken != null) {
            params.token = this.mCurToken;
        }
        window.setAttributes(params);
        window.getAttributes().setFitInsetsIgnoringVisibility(true);
        View contentView = this.mActionDialog.findViewById(51183715);
        if (isSupportRealBlur && contentView != null && mIsTablet) {
            contentView.setBackgroundColor(0);
            if (isNightMode(this.mContext)) {
                isMaterialSucess = contentView.setMaterial(BlurMaterial.COMMON_WIDGET_MATERIAL_DARK_7, 2);
            } else {
                isMaterialSucess = contentView.setMaterial(BlurMaterial.COMMON_WIDGET_MATERIAL_LIGHT_7, 2);
            }
            if (!isMaterialSucess) {
                contentView.setBackgroundColor(50856185);
            }
        }
        this.mActionDialog.show();
    }

    protected List<View> createActionItem(boolean isLock, int position) {
        if (this.mDeleteItem == null) {
            this.mDeleteItem = new ClipboardActionIconItem(this.mContext, null);
            String deletestring = getStringfromId(51250105);
            this.mDeleteItem.initialize(deletestring, 50464645);
            this.mDeleteItem.setOnClickListener(this);
            this.mDeleteItem.setOnTouchListener(this);
        }
        this.mDeleteItem.setTag(new VivoClipboardInput.ClipboardMenuItemTag(1, position));
        if (this.mDetailsItem == null) {
            this.mDetailsItem = new ClipboardActionIconItem(this.mContext, null);
            String detailsstring = getStringfromId(51250106);
            this.mDetailsItem.initialize(detailsstring, 50464647);
            this.mDetailsItem.setOnClickListener(this);
            this.mDetailsItem.setOnTouchListener(this);
        }
        this.mDetailsItem.setTag(new VivoClipboardInput.ClipboardMenuItemTag(2, position));
        if (this.mLockItem == null) {
            this.mLockItem = new ClipboardActionIconItem(this.mContext, null);
            String lockstring = getStringfromId(51250112);
            this.mLockItem.initialize(lockstring, 50464653);
            this.mLockItem.setTag(new VivoClipboardInput.ClipboardMenuItemTag(3, position));
            this.mLockItem.setOnClickListener(this);
            this.mLockItem.setOnTouchListener(this);
        }
        this.mLockItem.setTag(new VivoClipboardInput.ClipboardMenuItemTag(3, position));
        if (this.mUnlockItem == null) {
            this.mUnlockItem = new ClipboardActionIconItem(this.mContext, null);
            String unlockstring = getStringfromId(51250116);
            this.mUnlockItem.initialize(unlockstring, 50464658);
            this.mUnlockItem.setOnClickListener(this);
            this.mUnlockItem.setOnTouchListener(this);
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
            if (mIsTablet) {
                doItemDeleteAnim(position);
            } else {
                this.mInputDataAdapter.deleteSelectedItem(position);
            }
        }
        if (this.mActionDialog != null && this.mActionDialog.isShowing()) {
            this.mActionDialog.dismiss();
        }
        this.mActionDialog = null;
        VcdUtils.vcd_lc_1(this.mContext, "232", "23219", "deleteClick", "1");
    }

    public void doItemDeleteAnim(int curDeletePosion) {
        final int finalCurDeletePosion = curDeletePosion - this.mGridView.getFirstVisiblePosition();
        View curDeleteItem = this.mGridView.getChildAt(finalCurDeletePosion);
        AnimatorSet animatorSet = new AnimatorSet();
        ObjectAnimator alphaAnimator = ObjectAnimator.ofFloat(curDeleteItem, "alpha", 1.0f, 0.0f);
        ObjectAnimator scaleXAnimator = ObjectAnimator.ofFloat(curDeleteItem, "scaleX", 1.0f, 0.0f);
        ObjectAnimator scaleYAnimator = ObjectAnimator.ofFloat(curDeleteItem, "scaleY", 1.0f, 0.0f);
        animatorSet.playTogether(alphaAnimator, scaleXAnimator, scaleYAnimator);
        animatorSet.setInterpolator(this.deleteAllInterpolator);
        animatorSet.setDuration(350L);
        animatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.clipboard.ui.VivoClipboardFosInput.5
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                if (finalCurDeletePosion + 1 == VivoClipboardFosInput.this.mGridView.getChildCount()) {
                    VivoClipboardFosInput.this.mInputDataAdapter.deleteSelectedItem(finalCurDeletePosion + VivoClipboardFosInput.this.mGridView.getFirstVisiblePosition());
                }
            }
        });
        animatorSet.start();
        int gridViewColumn = this.mGridView.getNumColumns();
        for (int i = finalCurDeletePosion + 1; i < this.mGridView.getChildCount(); i++) {
            View itemView = this.mGridView.getChildAt(i);
            if (itemView != null) {
                int itemWidth = this.mGridView.getHorizontalSpacing() + itemView.getWidth();
                doDeleteMoveAnim(itemView, i, gridViewColumn, itemWidth, itemView.getHeight(), finalCurDeletePosion);
            }
        }
    }

    private void doDeleteMoveAnim(View itemView, int position, int gridViewColumn, int itemWidth, int itemHeight, final int finalCurDeletePosion) {
        float translationX;
        float translationY;
        AnimatorSet animatorSet = new AnimatorSet();
        if (position != 0 && position % gridViewColumn == 0) {
            translationX = (gridViewColumn - 1) * itemWidth;
            translationY = -itemHeight;
        } else {
            translationX = -itemWidth;
            translationY = 0.0f;
        }
        ObjectAnimator translationXAnimator = ObjectAnimator.ofFloat(itemView, "translationX", 0.0f, translationX);
        ObjectAnimator translationYAnimator = ObjectAnimator.ofFloat(itemView, "translationY", 0.0f, translationY);
        animatorSet.playTogether(translationXAnimator, translationYAnimator);
        animatorSet.setDuration(350L);
        animatorSet.setInterpolator(this.deleteAllInterpolator);
        if (position == this.mGridView.getChildCount() - 1) {
            animatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.clipboard.ui.VivoClipboardFosInput.6
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animation) {
                    VivoClipboardFosInput.this.mInputDataAdapter.deleteSelectedItem(finalCurDeletePosion + VivoClipboardFosInput.this.mGridView.getFirstVisiblePosition());
                }
            });
        }
        animatorSet.start();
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
            VcdUtils.vcd_lc_1(this.mContext, "232", !lock ? "23216" : "23217", !lock ? "lockClick" : "unlockClick", "1");
        }
        if (this.mActionDialog != null && this.mActionDialog.isShowing()) {
            this.mActionDialog.dismiss();
        }
        this.mActionDialog = null;
    }

    protected void swtichToDetailMode(int position) throws Resources.NotFoundException {
        if (this.mInputContent != null) {
            this.mInputContent.removeAllViews();
            this.mInputContent.addView(this.mInputDetail, new FrameLayout.LayoutParams(-1, -1));
            if (position >= 0 && position < this.mInputDataAdapter.getCount()) {
                showClipboardDetail(position);
            }
        }
        if (this.mActionDialog != null && this.mActionDialog.isShowing()) {
            this.mActionDialog.dismiss();
        }
        this.mActionDialog = null;
        VcdUtils.vcd_lc_1(this.mContext, "232", "23218", "detailClick", "1");
    }

    protected void switchToListMode() {
        if (this.mInputContent != null) {
            this.mInputContent.removeAllViews();
            this.mInputContent.addView(this.mInputGrid, new FrameLayout.LayoutParams(-1, -1));
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) throws Resources.NotFoundException {
        switch (v.getId()) {
            case 51183735:
                closeClipboard();
                break;
            case 51183737:
                deleteAllClipboardItem();
                break;
            case 51183739:
                switchToListMode();
                break;
        }
        Object vTag = v.getTag();
        if (vTag != null && (vTag instanceof VivoClipboardInput.ClipboardMenuItemTag)) {
            VivoClipboardInput.ClipboardMenuItemTag iTag = (VivoClipboardInput.ClipboardMenuItemTag) vTag;
            int VIEW_TAG = iTag.itemType;
            int position = iTag.itemPosition;
            this.mInputDataAdapter.resetAddAnimCondition();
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
        boolean itemLocked = vivoSupClipData.getIsLocked();
        String itemType = "3";
        int supClipboardType = vivoSupClipData.getType();
        if (supClipboardType == 1) {
            VivoSupTextClipData vivoSupTextClipData = (VivoSupTextClipData) vivoSupClipData;
            CharSequence text = vivoSupTextClipData.getText();
            this.mInputListener.onCommit(text, 1);
        } else if (supClipboardType == 2) {
            VivoSupHtmlClipData vivoSupHtmlClipData = (VivoSupHtmlClipData) vivoSupClipData;
            if (vivoSupHtmlClipData.getUris().size() == 0) {
                CharSequence text2 = vivoSupHtmlClipData.getText();
                this.mInputListener.onCommit(text2, 1);
            } else {
                itemType = "4";
                this.mInputListener.onCommit(vivoSupClipData.getClipData(), 0);
            }
        } else {
            if (supClipboardType == 4) {
                itemType = "1";
            } else if (supClipboardType == 8) {
                itemType = "2";
            }
            this.mInputListener.onCommit(vivoSupClipData.getClipData(), 0);
        }
        this.mInputListener.dispatchClipboardAction(vivoSupClipData.getClipData());
        HashMap<String, String> data = new HashMap<>();
        data.put("type", itemType);
        data.put("pos", String.valueOf(position + 1));
        data.put("status", itemLocked ? "1" : "0");
        VcdUtils.vcd_lc_1(this.mContext, "1919", "1919|10005", data);
    }

    @Override // android.widget.AdapterView.OnItemLongClickListener
    public boolean onItemLongClick(AdapterView<?> parent, View v, int position, long id) {
        VLog.d(TAG, "item long click position:" + position);
        showActionDialog(parent, v, position, id);
        return true;
    }

    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View view, MotionEvent event) {
        switch (view.getId()) {
            case 51183735:
                doAnim(view, event);
                break;
            case 51183737:
                doAnim(view, event);
                break;
        }
        Object vTag = view.getTag();
        if (vTag instanceof VivoClipboardInput.ClipboardMenuItemTag) {
            VivoClipboardInput.ClipboardMenuItemTag iTag = (VivoClipboardInput.ClipboardMenuItemTag) vTag;
            int VIEW_TAG = iTag.itemType;
            switch (VIEW_TAG) {
                case 1:
                case 2:
                case 3:
                case 4:
                    doAnim(view, event);
                    break;
            }
            return false;
        }
        return false;
    }

    public void doAnim(View view, MotionEvent event) {
        switch (event.getAction()) {
            case 0:
                doDownAnim(view);
                break;
            case 1:
            case 3:
                doUpAnim(view);
                break;
        }
    }

    private void doDownAnim(View view) {
        resetAnim();
        this.mAlphaDownAnimator = ObjectAnimator.ofFloat(view, "alpha", this.ALPHA_STAR_VALUE, this.ALPHA_END_VALUE);
        this.mAlphaDownAnimator.setInterpolator(this.downUpInterpolator);
        this.mAlphaDownAnimator.setDuration(200L);
        this.mAlphaDownAnimator.start();
    }

    private void doUpAnim(View view) {
        resetAnim();
        this.mAlphaUpAnimator = ObjectAnimator.ofFloat(view, "alpha", this.ALPHA_END_VALUE, this.ALPHA_STAR_VALUE);
        this.mAlphaUpAnimator.setInterpolator(this.downUpInterpolator);
        this.mAlphaDownAnimator.setDuration(250L);
        this.mAlphaUpAnimator.start();
    }

    private void resetAnim() {
        if (this.mAlphaDownAnimator != null && this.mAlphaDownAnimator.isRunning()) {
            this.mAlphaDownAnimator.cancel();
        }
        if (this.mAlphaUpAnimator != null && this.mAlphaUpAnimator.isRunning()) {
            this.mAlphaUpAnimator.cancel();
        }
    }

    protected void showClipboardDetail(int position) throws Resources.NotFoundException {
        this.mDetailContent.removeAllViews();
        int type = this.mInputDataAdapter.getSupClipType(position);
        float textSize = this.mContext.getResources().getDimension(51118531);
        int i = 51183720;
        int i2 = 51183721;
        ViewGroup viewGroup = null;
        int i3 = 0;
        switch (type) {
            case 1:
                VivoSupTextClipData vivoSupTextClipData = (VivoSupTextClipData) this.mInputDataAdapter.getItem(position);
                CharSequence textContent = vivoSupTextClipData.getText();
                TextView detailTextView = new TextView(this.mContext);
                detailTextView.setTextColor(this.mContext.getResources().getColor(50856182, null));
                detailTextView.setTextSize(0, textSize);
                detailTextView.setText(textContent);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
                this.mDetailContent.addView(detailTextView, params);
                FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, detailTextView, 5);
                break;
            case 2:
                VivoSupHtmlClipData vivoSupHtmlClipData = (VivoSupHtmlClipData) this.mInputDataAdapter.getItem(position);
                String htmlText = vivoSupHtmlClipData.getHtml();
                TextView detailTextView2 = new TextView(this.mContext);
                detailTextView2.setTextColor(this.mContext.getResources().getColor(50856182, null));
                detailTextView2.setTextSize(0, textSize);
                detailTextView2.setText(Html.fromHtml(htmlText, 0, new AnonymousClass7(detailTextView2, htmlText), null));
                LinearLayout.LayoutParams params2 = new LinearLayout.LayoutParams(-1, -2);
                this.mDetailContent.addView(detailTextView2, params2);
                FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, detailTextView2, 5);
                break;
            case 4:
                VivoSupImageClipData vivoSupImageClipData = (VivoSupImageClipData) this.mInputDataAdapter.getItem(position);
                Uri uriContent = vivoSupImageClipData.getUri();
                final View detailView = LayoutInflater.from(this.mContext).inflate(50528530, (ViewGroup) null);
                String uriType = vivoSupImageClipData.getThumbnailType(this.mContext);
                if (uriType == null && this.mUserId > 0) {
                    uriType = vivoSupImageClipData.getThumbnailType(this.mContext.createContextAsUser(UserHandle.of(this.mUserId), 0));
                }
                if (uriType != null && uriType.contains("image/gif")) {
                    ImageView superClipboadGif = (ImageView) detailView.findViewById(51183720);
                    superClipboadGif.setVisibility(0);
                }
                final ImageView detailImageView = (ImageView) detailView.findViewById(51183721);
                VivoSupClipboardManager mVivoSupClipboardManager = VivoSupClipboardManager.getInstance(this.mContext, this.mWorkHandler);
                mVivoSupClipboardManager.getBitmapFromUri(uriContent, this.mUserId, this.mServiceConnect, new VivoSupClipboardCallback() { // from class: com.vivo.clipboard.ui.VivoClipboardFosInput.8
                    @Override // com.vivo.clipboard.VivoSupClipboardCallback
                    public void onBitmapResult(final IBinder binder) {
                        if (VivoSupClipConstans.DEBUG) {
                            VLog.d(VivoClipboardFosInput.TAG, "onBitmapResult  binder:" + binder);
                        }
                        VivoClipboardFosInput.this.mLoadImageHandler.post(new Runnable() { // from class: com.vivo.clipboard.ui.VivoClipboardFosInput.8.1
                            @Override // java.lang.Runnable
                            public void run() throws RemoteException {
                                IVivoSupClipboardBitmapBinder iBitmapBinder = IVivoSupClipboardBitmapBinder.Stub.asInterface(binder);
                                Bitmap bitmap = null;
                                if (VivoClipboardFosInput.this.mServiceConnect == null) {
                                    return;
                                }
                                try {
                                    bitmap = iBitmapBinder.getBitmap();
                                } catch (Exception e) {
                                    if (VivoSupClipConstans.DEBUG) {
                                        VLog.d(VivoClipboardFosInput.TAG, "get Bitmap error: " + e.getMessage());
                                    }
                                }
                                int edgeWidth = VivoClipboardFosInput.this.mMarginHorizontal + VivoClipboardFosInput.this.mPaddingHorizontal;
                                int[] widhtAndHeight = VivoClipboardFosInput.this.getDetailImgWidthAndHeight(VivoClipboardFosInput.this.mContext, VivoClipboardFosInput.this.mDetailContent.getWidth(), edgeWidth, bitmap);
                                LinearLayout.LayoutParams params3 = new LinearLayout.LayoutParams(widhtAndHeight[0], widhtAndHeight[1]);
                                if (bitmap == null) {
                                    detailImageView.setBackground(VivoClipboardFosInput.this.mDamagedDrawable);
                                } else {
                                    Drawable d = new BitmapDrawable(VivoClipboardFosInput.this.mContext.getResources(), bitmap);
                                    detailImageView.setBackground(d);
                                }
                                VivoClipboardFosInput.this.mDetailContent.addView(detailView, params3);
                            }
                        });
                    }
                });
                break;
            case 8:
                VivoSupMulImageClipData vivoSupMulImageClipData = (VivoSupMulImageClipData) this.mInputDataAdapter.getItem(position);
                ArrayList<Uri> imgList = vivoSupMulImageClipData.getUris();
                int i4 = 0;
                while (i4 < imgList.size()) {
                    Uri imgUri = imgList.get(i4);
                    final View detailView2 = LayoutInflater.from(this.mContext).inflate(50528532, viewGroup);
                    String uriType2 = vivoSupMulImageClipData.getUriType(this.mContext, imgUri);
                    if (uriType2 == null && this.mUserId > 0) {
                        uriType2 = vivoSupMulImageClipData.getUriType(this.mContext.createContextAsUser(UserHandle.of(this.mUserId), i3), imgUri);
                    }
                    if (uriType2 != null && uriType2.contains("image/gif")) {
                        ImageView superClipboadGif2 = (ImageView) detailView2.findViewById(i);
                        superClipboadGif2.setVisibility(i3);
                    }
                    final ImageView detailImageView2 = (ImageView) detailView2.findViewById(i2);
                    VivoSupClipboardManager mVivoSupClipboardManager2 = VivoSupClipboardManager.getInstance(this.mContext, this.mWorkHandler);
                    mVivoSupClipboardManager2.getBitmapFromUri(imgUri, this.mUserId, this.mServiceConnect, new VivoSupClipboardCallback() { // from class: com.vivo.clipboard.ui.VivoClipboardFosInput.9
                        @Override // com.vivo.clipboard.VivoSupClipboardCallback
                        public void onBitmapResult(final IBinder binder) {
                            if (VivoSupClipConstans.DEBUG) {
                                VLog.d(VivoClipboardFosInput.TAG, "onBitmapResult  binder:" + binder);
                            }
                            VivoClipboardFosInput.this.mLoadImageHandler.post(new Runnable() { // from class: com.vivo.clipboard.ui.VivoClipboardFosInput.9.1
                                @Override // java.lang.Runnable
                                public void run() throws RemoteException {
                                    IVivoSupClipboardBitmapBinder iBitmapBinder = IVivoSupClipboardBitmapBinder.Stub.asInterface(binder);
                                    Bitmap bitmap = null;
                                    if (VivoClipboardFosInput.this.mServiceConnect == null) {
                                        return;
                                    }
                                    try {
                                        bitmap = iBitmapBinder.getBitmap();
                                    } catch (Exception e) {
                                        if (VivoSupClipConstans.DEBUG) {
                                            VLog.d(VivoClipboardFosInput.TAG, "get Bitmap error: " + e.getMessage());
                                        }
                                    }
                                    int edgeWidth = VivoClipboardFosInput.this.mMarginHorizontal + VivoClipboardFosInput.this.mPaddingHorizontal;
                                    int[] widhtAndHeight = VivoClipboardFosInput.this.getDetailImgWidthAndHeight(VivoClipboardFosInput.this.mContext, VivoClipboardFosInput.this.mDetailContent.getWidth(), edgeWidth, bitmap);
                                    LinearLayout.LayoutParams params3 = new LinearLayout.LayoutParams(widhtAndHeight[0], widhtAndHeight[1]);
                                    if (VivoClipboardFosInput.this.mDetailContent.getChildCount() > 0) {
                                        params3.topMargin = VivoClipboardFosInput.this.dp2px(2);
                                    }
                                    if (bitmap == null) {
                                        detailImageView2.setBackground(VivoClipboardFosInput.this.mDamagedDrawable);
                                    } else {
                                        Drawable d = new BitmapDrawable(VivoClipboardFosInput.this.mContext.getResources(), bitmap);
                                        detailImageView2.setBackground(d);
                                    }
                                    VivoClipboardFosInput.this.mDetailContent.addView(detailView2, params3);
                                }
                            });
                        }
                    });
                    i4++;
                    i = 51183720;
                    i2 = 51183721;
                    viewGroup = null;
                    i3 = 0;
                }
                break;
        }
    }

    /* renamed from: com.vivo.clipboard.ui.VivoClipboardFosInput$7, reason: invalid class name */
    class AnonymousClass7 implements Html.ImageGetter {
        final /* synthetic */ TextView val$detailTextView;
        final /* synthetic */ String val$htmlText;

        AnonymousClass7(TextView textView, String str) {
            this.val$detailTextView = textView;
            this.val$htmlText = str;
        }

        @Override // android.text.Html.ImageGetter
        public Drawable getDrawable(final String uriStr) {
            Drawable drawable = null;
            try {
                if (VivoClipboardFosInput.this.mHtmlBitmapCache.get(uriStr) != null) {
                    Bitmap bitmap = (Bitmap) VivoClipboardFosInput.this.mHtmlBitmapCache.get(uriStr);
                    drawable = new BitmapDrawable(VivoClipboardFosInput.this.mContext.getResources(), bitmap);
                    int edgeWidth = VivoClipboardFosInput.this.mMarginHorizontal + VivoClipboardFosInput.this.mPaddingHorizontal;
                    int[] widthAndHeight = VivoClipboardFosInput.this.getDetailImgWidthAndHeight(VivoClipboardFosInput.this.mContext, VivoClipboardFosInput.this.mDetailContent.getWidth(), edgeWidth, bitmap);
                    drawable.setBounds(0, 0, widthAndHeight[0], widthAndHeight[1]);
                } else {
                    VivoSupClipboardManager mVivoSupClipboardManager = VivoSupClipboardManager.getInstance(VivoClipboardFosInput.this.mContext, VivoClipboardFosInput.this.mWorkHandler);
                    mVivoSupClipboardManager.getBitmapFromUri(Uri.parse(uriStr), VivoClipboardFosInput.this.mUserId, VivoClipboardFosInput.this.mServiceConnect, new VivoSupClipboardCallback() { // from class: com.vivo.clipboard.ui.VivoClipboardFosInput.7.1
                        @Override // com.vivo.clipboard.VivoSupClipboardCallback
                        public void onBitmapResult(final IBinder binder) {
                            if (VivoSupClipConstans.DEBUG) {
                                VLog.d(VivoClipboardFosInput.TAG, "onBitmapResult  binder:" + binder);
                            }
                            VivoClipboardFosInput.this.mLoadImageHandler.post(new Runnable() { // from class: com.vivo.clipboard.ui.VivoClipboardFosInput.7.1.1
                                @Override // java.lang.Runnable
                                public void run() throws RemoteException {
                                    IVivoSupClipboardBitmapBinder iBitmapBinder = IVivoSupClipboardBitmapBinder.Stub.asInterface(binder);
                                    Bitmap bitmap2 = null;
                                    if (VivoClipboardFosInput.this.mServiceConnect == null) {
                                        return;
                                    }
                                    try {
                                        bitmap2 = iBitmapBinder.getBitmap();
                                    } catch (Exception e) {
                                        if (VivoSupClipConstans.DEBUG) {
                                            VLog.d(VivoClipboardFosInput.TAG, "get Bitmap error: " + e.getMessage());
                                        }
                                    }
                                    if (bitmap2 != null) {
                                        VivoClipboardFosInput.this.mHtmlBitmapCache.put(uriStr, bitmap2);
                                        AnonymousClass7.this.val$detailTextView.setText(Html.fromHtml(AnonymousClass7.this.val$htmlText, 0, VivoClipboardFosInput.this.imgGetter, null));
                                    }
                                }
                            });
                        }
                    });
                }
            } catch (Exception e) {
                VLog.v(VivoClipboardFosInput.TAG, "parse bitmap occurs error " + e);
            }
            return drawable;
        }
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    public VivoClipboardInputDataAdapter createInputAdapter(Context context, int userId) {
        return new VivoClipboardInputFosDataAdapter(context, userId);
    }

    protected void applySystemColor() {
        int[] colorWheel;
        if (this.mThemeIconManager != null && this.mThemeIconManager.isEnableSystemColorMode() && (colorWheel = this.mThemeIconManager.getSystemColorWheelIntArray()) != null) {
            if (!isNightMode(this.mContext)) {
                this.mDelete.setTextColor(colorWheel[2]);
                this.mClose.setTextColor(colorWheel[2]);
                this.mInputGrid.setBackgroundColor(colorWheel[13]);
                this.mInputDetail.setBackgroundColor(colorWheel[13]);
                if (this.mTitlePanel != null) {
                    this.mTitlePanel.setBackgroundColor(colorWheel[14]);
                }
                if (this.mTitleDivider != null) {
                    this.mTitleDivider.setBackgroundColor(colorWheel[12]);
                }
                if (this.mDetailTitlePanel != null) {
                    this.mDetailTitlePanel.setBackgroundColor(colorWheel[14]);
                }
                if (this.mDetailTitleDivider != null) {
                    this.mDetailTitleDivider.setBackgroundColor(colorWheel[12]);
                }
                if (this.mInputExtractDone != null) {
                    this.mInputExtractDone.setTextColor(colorWheel[2]);
                    return;
                }
                return;
            }
            this.mDelete.setTextColor(colorWheel[1]);
            this.mClose.setTextColor(colorWheel[1]);
            this.mInputGrid.setBackgroundColor(getColorWithAlpha(0.4f, colorWheel[7]));
            this.mInputDetail.setBackgroundColor(getColorWithAlpha(0.4f, colorWheel[7]));
            if (this.mTitlePanel != null) {
                this.mTitlePanel.setBackgroundColor(colorWheel[5]);
            }
            if (this.mTitleDivider != null) {
                this.mTitleDivider.setBackgroundColor(colorWheel[6]);
            }
            if (this.mDetailTitlePanel != null) {
                this.mDetailTitlePanel.setBackgroundColor(colorWheel[5]);
            }
            if (this.mDetailTitleDivider != null) {
                this.mDetailTitleDivider.setBackgroundColor(colorWheel[6]);
            }
            if (this.mInputExtractDone != null) {
                this.mInputExtractDone.setTextColor(colorWheel[1]);
            }
        }
    }

    protected void applyFontSize() {
        FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, this.mDelete, 5);
        FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, this.mClose, 5);
        FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, this.mTitle, 5);
        FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, this.mDetailTitle, 5);
        if (this.mInputExtractDone != null) {
            FontSizeLimitUtils.resetFontsizeIfneeded(this.mContext, this.mInputExtractDone, 5);
        }
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInput
    protected boolean isNightMode(Context context) {
        boolean nightmode = Settings.System.getInt(context.getContentResolver(), "vivo_nightmode_used", 0) == 1;
        return nightmode;
    }

    protected int[] getDetailImgWidthAndHeight(Context context, int parentWidth, int margin, Bitmap bitmap) {
        int[] widthAndHeight = new int[2];
        widthAndHeight[0] = parentWidth - margin;
        if (bitmap != null && bitmap.getWidth() != 0) {
            widthAndHeight[1] = (int) (((widthAndHeight[0] * 1.0f) / bitmap.getWidth()) * bitmap.getHeight());
        } else if (this.mDamagedDrawable != null && this.mDamagedDrawable.getIntrinsicWidth() != 0) {
            widthAndHeight[1] = (int) (((widthAndHeight[0] * 1.0f) / this.mDamagedDrawable.getIntrinsicWidth()) * this.mDamagedDrawable.getIntrinsicHeight());
        }
        return widthAndHeight;
    }

    protected int dp2px(int dp) {
        float density = Resources.getSystem().getDisplayMetrics().density;
        return (int) ((dp * density) + 0.5f);
    }
}
