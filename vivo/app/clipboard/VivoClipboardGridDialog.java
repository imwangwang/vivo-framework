package vivo.app.clipboard;

import android.R;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.database.DataSetObserver;
import android.graphics.Bitmap;
import android.graphics.PorterDuff;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemProperties;
import android.os.UserHandle;
import android.os.Vibrator;
import android.provider.Settings;
import android.text.Editable;
import android.text.Html;
import android.text.TextUtils;
import android.util.FtDeviceInfo;
import android.util.FtFeature;
import android.util.Log;
import android.util.LruCache;
import android.util.SparseBooleanArray;
import android.view.IWindowManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.WindowManagerGlobal;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.IVigourTierConfig;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import com.android.internal.app.VigourTierWrap;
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
import com.vivo.clipboard.remote.VSupClipboardCoWorkImpl;
import com.vivo.common.utils.FontSizeLimitUtils;
import com.vivo.common.utils.VLog;
import com.vivo.framework.themeicon.ThemeIconManager;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import org.json.JSONException;
import org.json.JSONObject;
import vivo.util.VivoThemeUtil;

/* loaded from: classes.dex */
public class VivoClipboardGridDialog extends Dialog implements View.OnClickListener {
    private static final int BITMAP_CACHE_SIZE = 50;
    private static final int CUR_ENTER_SPLIT_MODE = 1;
    private static final int CUR_EXIT_SPLIT_MODE = 0;
    private static final long HIDE_DIALOG_DELAY = 350;
    private static final int MENU_DELETE = 1;
    private static final int MENU_DETAIL = 2;
    private static final int MENU_LOCK = 3;
    private static final long SHOW_DIALOG_DELAY = 100;
    private static final String SPLIT_PANEL_MODE_CHANGE_URI = "in_multi_window";
    private static final String SWITCH_CHECKED = "clipboard_checked";
    private static final String SWITCH_UNCHECKED = "clipboard_unchecked";
    private static final String VIGOUR_CLIPBOARD_METHOD_HEIGHT = "vigour_clipboard_method_height";
    private final int MAX_TEXT_LENGTH;
    private final String NAVIGATIONGESTURE_FEATURE;
    private ClipboardActionDialog actionDialog;
    private IntentFilter broadcastFilter;
    private TextView cancelTextView;
    private SparseBooleanArray clipboardCheckedItems;
    private LinearLayout clipboardDeclarationView;
    private ClipboardManager clipboardManager;
    private RelativeLayout clipboardTitle;
    private FrameLayout clipboardcontent;
    private Context context;
    private int currentOrientation;
    private TextView declarationTextView;
    private String deletestring;
    private LinearLayout detaiLinearLayout;
    private ScrollView detailScrollView;
    private TextView detailText;
    private String detailsstring;
    private TextView editTextView;
    private final String hasNavigationGesture;
    private LinkedList<ClipboardData> histroyClipData;
    private Html.ImageGetter imgGetter;
    private TextView inputDoneView;
    private LinearLayout inputRootView;
    private EditText inputView;
    private boolean isClosedByClick;
    private boolean isDeleteButtonAvailable;
    private boolean isDetailMode;
    private boolean isFirstOpened;
    private boolean isFoldable;
    private boolean isSupClipboard;
    private boolean isSwitchChecked;
    private boolean isTablet;
    private String lockstring;
    private ClipboardBroadcastReceiver mClipboardBroadcastReceiver;
    private ClipboardDataAdapter mClipboardDataAdapter;
    private TextView mClipboardTitleDetail;
    private View mClipboardTitleDetailBack;
    private View mClipboardTitleDetailPanel;
    private View mClipboardTitleListPanel;
    private Drawable mDamagedDrawable;
    private DataSetObserver mDataSetObserver;
    private AlertDialog mDeleteAllDialog;
    float mDensity;
    private LinearLayout mDetailPanel;
    private ViewGroup mFullScreenPanel;
    private GridView mGridView;
    private final LruCache<String, Bitmap> mHtmlBitmapCache;
    private IClipboardDialogListener mIClipboardDialogListener;
    private int mInputMethodHeight;
    private ViewTreeObserver.OnComputeInternalInsetsListener mInsetsComputer;
    private IClipboardDialogListener mLandscapeListener;
    private Handler mLoadImageHandler;
    private int mMarginHorizontal;
    private OnApplyClipboardVisibileCallback mOnApplyClipboardVisibileCallback;
    private int mPaddingHorizontal;
    private PopupWindow mPopupWindow;
    private IClipboardDialogListener mPortraitListener;
    private LinearLayout mRootPanelView;
    private VivoSupClipboardConnect mServiceConnect;
    private boolean mShowing;
    private SuperClipboardDataAdapter mSuperClipboardDataAdapter;
    private IBinder mTextViewWindowToken;
    private ThemeIconManager mThemeIconManager;
    private int mUserId;
    private WindowManager mWindowManager;
    int mWindowWidth;
    private Handler mWorkHandler;
    private ClipboardActionIconItem menuDeleteItem;
    private ClipboardActionIconItem menuDetailsItem;
    private ClipboardActionIconItem menuLockItem;
    private TextView noContentTextView;
    private Button openButton;
    private String openString;
    private Button pMenuDeleteItem;
    private Button pMenuDetailsItem;
    private Button pMenuLockItem;
    private Switch showSwitch;
    private String statementOneString;
    private String statetmentTwoString;
    private TextView titleTextView;
    private String titlestring;
    private String unlockstring;
    private static String TAG = "VivoClipboardGridDialog";
    private static boolean isVosClipboard = IVigourTierConfig.CLIPBOARD_VOS_2_1;

    public interface OnApplyClipboardVisibileCallback {
        void onApplyClipboardVisible();

        void onHideClipboard();
    }

    public VivoClipboardGridDialog(Context context, Handler handler, int userId, int height) {
        super(context, chooseTheme(context));
        this.hasNavigationGesture = "1";
        this.NAVIGATIONGESTURE_FEATURE = "qemu.hw.mainkeys";
        this.isDetailMode = false;
        this.isSwitchChecked = false;
        this.isDeleteButtonAvailable = false;
        this.isFirstOpened = true;
        this.mWindowManager = null;
        this.mPortraitListener = null;
        this.mLandscapeListener = null;
        this.mDataSetObserver = null;
        this.isClosedByClick = false;
        this.mTextViewWindowToken = null;
        this.mFullScreenPanel = null;
        this.isFoldable = VigourTierWrap.isFoldable;
        this.isSupClipboard = IVigourTierConfig.SUPER_CLIPBOARD;
        this.MAX_TEXT_LENGTH = 200;
        this.mLoadImageHandler = null;
        this.mInputMethodHeight = 0;
        this.mHtmlBitmapCache = new LruCache<>(50);
        this.mShowing = false;
        this.mInsetsComputer = new ViewTreeObserver.OnComputeInternalInsetsListener() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.4
            public void onComputeInternalInsets(ViewTreeObserver.InternalInsetsInfo inoutInfo) {
                if (VivoClipboardGridDialog.this.isNeedFullScreen()) {
                    VivoClipboardGridDialog.this.onComputeInsets(inoutInfo);
                }
            }
        };
        this.imgGetter = new Html.ImageGetter() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.21
            @Override // android.text.Html.ImageGetter
            public Drawable getDrawable(String uriStr) {
                Drawable drawable = null;
                Bitmap bitmap = null;
                try {
                    if (VivoClipboardGridDialog.this.mHtmlBitmapCache.get(uriStr) != null) {
                        bitmap = (Bitmap) VivoClipboardGridDialog.this.mHtmlBitmapCache.get(uriStr);
                        drawable = new BitmapDrawable(VivoClipboardGridDialog.this.context.getResources(), bitmap);
                    } else {
                        drawable = VivoClipboardGridDialog.this.mDamagedDrawable;
                    }
                    int edgeWidth = VivoClipboardGridDialog.this.mMarginHorizontal + VivoClipboardGridDialog.this.mPaddingHorizontal;
                    int[] widthAndHeight = VivoClipboardGridDialog.this.getDetailImgWidthAndHeight(VivoClipboardGridDialog.this.context, VivoClipboardGridDialog.this.clipboardcontent.getWidth(), edgeWidth, bitmap);
                    drawable.setBounds(0, 0, widthAndHeight[0], widthAndHeight[1]);
                } catch (Exception e) {
                    VLog.v(VivoClipboardGridDialog.TAG, "parse bitmap occurs error " + e);
                }
                return drawable;
            }
        };
        this.context = context;
        this.mWorkHandler = handler;
        this.mDamagedDrawable = context.getResources().getDrawable(50464081, null);
        this.mUserId = userId;
        this.mLoadImageHandler = new Handler();
        this.mInputMethodHeight = height;
        this.mThemeIconManager = ThemeIconManager.getInstance();
    }

    public void setClipboardAdapter(ClipboardDataAdapter adapter) {
        this.mClipboardDataAdapter = adapter;
    }

    public void setSuperClipboardAdapter(SuperClipboardDataAdapter supAdapter) {
        this.mSuperClipboardDataAdapter = supAdapter;
    }

    public void setTextViewWindowToken(IBinder windowToken) {
        this.mTextViewWindowToken = windowToken;
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) throws Resources.NotFoundException {
        VLog.v(TAG, "onCreate");
        initVivoClipboardGridDialog(this.context);
        this.broadcastFilter = new IntentFilter();
        this.broadcastFilter.addAction("android.intent.action.CLOSE_SYSTEM_DIALOGS");
        this.broadcastFilter.addAction("android.intent.action.CONFIGURATION_CHANGED");
        this.mClipboardBroadcastReceiver = new ClipboardBroadcastReceiver();
        this.currentOrientation = this.context.getResources().getConfiguration().orientation;
        VLog.d(TAG, "onCreate currentOrientation:" + this.currentOrientation);
        this.mDataSetObserver = new ClipboardDataSetObserver();
        try {
            this.mWindowManager = (WindowManager) this.context.getSystemService("window");
        } catch (Exception e) {
        }
    }

    @Override // android.app.Dialog
    protected void onStart() throws Resources.NotFoundException {
        int default_height;
        super.onStart();
        VLog.v(TAG, "onStart");
        this.mShowing = true;
        this.context.registerReceiver(this.mClipboardBroadcastReceiver, this.broadcastFilter, 2);
        if (!this.isTablet && !this.isFoldable) {
            configurationChange();
        }
        this.mDensity = this.context.getResources().getDisplayMetrics().density;
        this.mWindowWidth = this.context.getResources().getDisplayMetrics().widthPixels;
        if (this.isTablet) {
            resolveGridViewForPad();
        }
        if (!isVosClipboard) {
            initTitle();
            this.mGridView.setVisibility(0);
            this.editTextView.setBackgroundResource(0);
            this.cancelTextView.setVisibility(0);
            this.detailScrollView.setVisibility(8);
            if (this.mDetailPanel != null) {
                this.mDetailPanel.setVisibility(8);
            }
        }
        if (this.isSupClipboard && this.mSuperClipboardDataAdapter != null && this.mDataSetObserver != null) {
            this.mSuperClipboardDataAdapter.registerDataSetObserver(this.mDataSetObserver);
            this.mServiceConnect = new VivoSupClipboardConnect(this.context);
            this.mServiceConnect.connect();
            this.mSuperClipboardDataAdapter.putServiceConnect(this.mServiceConnect);
        }
        if (!this.isSupClipboard && this.mClipboardDataAdapter != null && this.mDataSetObserver != null) {
            this.mClipboardDataAdapter.registerDataSetObserver(this.mDataSetObserver);
            if (isVosClipboard) {
                setGridView();
            }
        }
        if (this.currentOrientation == 1) {
            this.clipboardcontent.setPadding(0, 0, 0, 0);
            this.inputRootView.setVisibility(8);
            if (this.isTablet) {
                int default_tablet_height = this.context.getResources().getDimensionPixelSize(51118139);
                VLog.d(TAG, "VivoClipboardGridDialog mInputMethodHeight:" + this.mInputMethodHeight + " default_tablet_height:" + default_tablet_height);
                getWindow().setLayout(-1, this.mInputMethodHeight > 600 ? this.mInputMethodHeight : default_tablet_height);
                return;
            } else {
                if (isNeedFullScreen()) {
                    getWindow().setLayout(-1, -1);
                    if (this.mFullScreenPanel != null) {
                        this.mFullScreenPanel.setVisibility(4);
                        return;
                    }
                    return;
                }
                if (VigourTierWrap.isFoldableAndLanded(this.context)) {
                    default_height = this.context.getResources().getDimensionPixelSize(51118163);
                } else {
                    default_height = this.context.getResources().getDimensionPixelSize(51118139);
                }
                VLog.d(TAG, "VivoClipboardGridDialog methodHegiht:" + this.mInputMethodHeight + " default_height:" + default_height);
                getWindow().setLayout(-1, this.mInputMethodHeight > default_height ? this.mInputMethodHeight : default_height);
                if (this.mFullScreenPanel != null) {
                    this.mFullScreenPanel.setVisibility(8);
                    return;
                }
                return;
            }
        }
        if (this.currentOrientation == 2) {
            if (this.isTablet) {
                getWindow().setLayout(-1, (int) (this.mDensity * 320.0f));
                return;
            }
            if (!VigourTierWrap.isFoldableAndLanded(this.context)) {
                this.inputView.setFocusable(true);
                this.inputView.setFocusableInTouchMode(true);
                this.inputView.requestFocus();
                try {
                    if (this.mIClipboardDialogListener != null) {
                        this.inputView.setText(this.mIClipboardDialogListener.getTextContent());
                        int index = Math.min(this.mIClipboardDialogListener.getCursorIndex(), this.inputView.length());
                        this.inputView.setSelection(index);
                    }
                } catch (RemoteException e) {
                    VLog.d(TAG, "get Text RemoteException e: " + e.getMessage());
                } catch (Exception e2) {
                    VLog.d(TAG, "get Text Exception e: " + e2.getMessage());
                }
                if (FtFeature.isFeatureSupport(32)) {
                    int earHeight = FtDeviceInfo.getEarHeight(this.context);
                    this.clipboardcontent.setPadding(earHeight, 0, earHeight, 0);
                } else if (FtFeature.isFeatureSupport("vivo.hardware.holescreen")) {
                    int status_bar_height = this.context.getResources().getDimensionPixelSize(R.dimen.text_size_body_2_material);
                    this.clipboardcontent.setPadding(status_bar_height, 0, status_bar_height, 0);
                }
                this.inputRootView.setVisibility(0);
                getWindow().setLayout(-1, -1);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -1);
                this.clipboardcontent.setLayoutParams(layoutParams);
                return;
            }
            this.inputRootView.setVisibility(8);
            int default_height2 = this.context.getResources().getDimensionPixelSize(51118139);
            getWindow().setLayout(-1, this.mInputMethodHeight > 0 ? this.mInputMethodHeight : default_height2);
        }
    }

    @Override // android.app.Dialog
    protected void onStop() {
        super.onStop();
        VLog.v(TAG, "onStop");
        this.mShowing = false;
        if (!this.isTablet && !VigourTierWrap.isFoldableAndLanded(this.context)) {
            setTextContentBack();
        }
        this.mIClipboardDialogListener = null;
        try {
            this.context.unregisterReceiver(this.mClipboardBroadcastReceiver);
        } catch (IllegalArgumentException e) {
            VLog.v(TAG, "Receiver not registered");
        }
        IWindowManager mIWindowManager = IWindowManager.Stub.asInterface(ServiceManager.getService("window"));
        IBinder mCurToken = getWindow().getAttributes().token;
        try {
            mIWindowManager.removeWindowToken(mCurToken, 0);
        } catch (RemoteException e2) {
            VLog.wtf(TAG, "RemoteException: Failed to removeWindowToken");
        }
        if (this.isSupClipboard && this.mSuperClipboardDataAdapter != null && this.mDataSetObserver != null) {
            this.mSuperClipboardDataAdapter.clearBitmapCache();
            this.mSuperClipboardDataAdapter.unregisterDataSetObserver(this.mDataSetObserver);
            this.mServiceConnect.disconnect();
            this.mSuperClipboardDataAdapter.clearServiceConnect();
        }
        if (!this.isSupClipboard && this.mClipboardDataAdapter != null && this.mDataSetObserver != null) {
            this.mClipboardDataAdapter.unregisterDataSetObserver(this.mDataSetObserver);
        }
        if (this.inputRootView != null) {
            this.inputRootView.getViewTreeObserver().removeOnComputeInternalInsetsListener(this.mInsetsComputer);
        }
    }

    public void setClipboardDialogListener(IClipboardDialogListener listener) {
        this.mIClipboardDialogListener = listener;
        int orientation = this.context.getResources().getConfiguration().orientation;
        if (orientation == 1) {
            this.mPortraitListener = listener;
        } else if (orientation == 2) {
            this.mLandscapeListener = listener;
        }
    }

    public void invalidateClipboardView() {
        this.mGridView.invalidate();
    }

    private void initVivoClipboardGridDialog(Context context) throws Resources.NotFoundException {
        this.isTablet = "tablet".equals(FtDeviceInfo.getDeviceType());
        if (this.isTablet) {
            if (this.isSupClipboard) {
                setContentView(50528534);
            } else {
                setContentView(50528295);
            }
        } else if (this.isFoldable) {
            if (isVosClipboard) {
                setContentView(50528300);
            } else if (this.isSupClipboard) {
                setContentView(50528527);
            } else {
                setContentView(50528291);
            }
        } else if (isVosClipboard) {
            setContentView(50528299);
        } else if (this.isSupClipboard) {
            setContentView(50528527);
        } else if (IVigourTierConfig.OS2_FLOATINGTOOLBAR) {
            setContentView(50528292);
        } else {
            setContentView(50528290);
        }
        this.inputView = (EditText) findViewById(51183729);
        this.inputDoneView = (TextView) findViewById(51183725);
        this.inputRootView = (LinearLayout) findViewById(51183728);
        this.mRootPanelView = (LinearLayout) findViewById(51183716);
        this.mFullScreenPanel = (ViewGroup) findViewById(51183713);
        this.editTextView = (TextView) findViewById(51183741);
        this.cancelTextView = (TextView) findViewById(51183734);
        this.titleTextView = (TextView) findViewById(51183733);
        if (this.editTextView != null) {
            this.editTextView.setAccessibilityDelegate(new View.AccessibilityDelegate() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.1
                @Override // android.view.View.AccessibilityDelegate
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.setClassName(Button.class.getName());
                }
            });
        }
        if (this.cancelTextView != null) {
            this.cancelTextView.setAccessibilityDelegate(new View.AccessibilityDelegate() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.2
                @Override // android.view.View.AccessibilityDelegate
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.setClassName(Button.class.getName());
                }
            });
        }
        this.mClipboardTitleDetail = (TextView) findViewById(51183738);
        this.mClipboardTitleListPanel = findViewById(51183742);
        this.mClipboardTitleDetailPanel = findViewById(51183740);
        this.mClipboardTitleDetailBack = findViewById(51183739);
        this.mGridView = (GridView) findViewById(51183714);
        if (this.isSupClipboard) {
            this.detaiLinearLayout = (LinearLayout) findViewById(51183710);
        }
        if (this.mClipboardTitleDetailBack != null) {
            this.mClipboardTitleDetailBack.setAccessibilityDelegate(new View.AccessibilityDelegate() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.3
                @Override // android.view.View.AccessibilityDelegate
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.setClassName(Button.class.getName());
                }
            });
        }
        this.detailText = (TextView) findViewById(51183707);
        this.detailScrollView = (ScrollView) findViewById(51183712);
        this.mDetailPanel = (LinearLayout) findViewById(51183711);
        this.clipboardcontent = (FrameLayout) findViewById(51183704);
        if (isVosClipboard) {
            this.clipboardDeclarationView = (LinearLayout) findViewById(51183736);
            this.showSwitch = (Switch) findViewById(51183744);
            this.openButton = (Button) findViewById(51183698);
            this.declarationTextView = (TextView) findViewById(51183706);
            this.noContentTextView = (TextView) findViewById(51183732);
            this.clipboardTitle = (RelativeLayout) findViewById(51183743);
            initDeclarationView();
            initShowSwitch();
        }
        initFosSystemColor();
        initFosFontSize();
        initInputView();
        initTitle();
        initGridView();
        setWindowSlide(false);
        Window window = getWindow();
        WindowManager.LayoutParams params = window.getAttributes();
        params.privateFlags |= 16;
        params.type = VivoRILConstants.RIL_REQUEST_OEM_HOOK_ATCI_INTERNAL;
        params.gravity = 80;
        params.setTitle(TAG);
        boolean navBarHide = SystemProperties.getInt("qemu.hw.mainkeys", 0) == 1;
        if (navBarHide) {
            params.y = 0;
        } else if (isGestureBarOn()) {
            params.y = getGestrueBarHeight();
        } else {
            params.y = getnavBarHeight();
        }
        window.setAttributes(params);
        window.clearFlags(2);
        window.setFlags(32, 32);
        window.setFlags(8, 8);
        window.setFlags(Integer.MIN_VALUE, Integer.MIN_VALUE);
        window.setFlags(256, 256);
        window.getAttributes().setFitInsetsTypes(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
        window.getAttributes().setFitInsetsSides(WindowInsets.Side.all() & (-9));
        window.getAttributes().setFitInsetsIgnoringVisibility(true);
        if (isNeedFullScreen()) {
            if (this.mRootPanelView != null) {
                ViewGroup.LayoutParams lp = this.mRootPanelView.getLayoutParams();
                lp.height = -2;
                this.mRootPanelView.setLayoutParams(lp);
                this.mRootPanelView.requestLayout();
            }
            this.inputRootView.getViewTreeObserver().removeOnComputeInternalInsetsListener(this.mInsetsComputer);
            this.inputRootView.getViewTreeObserver().addOnComputeInternalInsetsListener(this.mInsetsComputer);
        }
    }

    private static int getDefaultDisplayDensity(int displayId) {
        try {
            IWindowManager wm = WindowManagerGlobal.getWindowManagerService();
            return wm.getInitialDisplayDensity(displayId);
        } catch (RemoteException e) {
            return -1;
        }
    }

    private boolean isGestureBarOn() {
        return Settings.Secure.getInt(this.context.getContentResolver(), VigourTierWrap.NAVIGATION_GESTURE, -1) == 2;
    }

    private int getGestrueBarHeight() {
        return this.context.getResources().getDimensionPixelSize(51118299);
    }

    private int getnavBarHeight() {
        return this.context.getResources().getDimensionPixelSize(R.dimen.notification_badge_size);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onComputeInsets(ViewTreeObserver.InternalInsetsInfo inoutInfo) {
        int[] loc = new int[2];
        if (this.mRootPanelView != null && this.mRootPanelView.getVisibility() == 0) {
            this.mRootPanelView.getLocationInWindow(loc);
        }
        inoutInfo.contentInsets.top = loc[1];
        inoutInfo.visibleInsets.top = loc[1];
        inoutInfo.touchableRegion.setEmpty();
        inoutInfo.setTouchableInsets(2);
    }

    private boolean isInMultiWindow() {
        try {
            boolean isMultiWindow = Settings.System.getInt(this.context.getContentResolver(), "in_multi_window", 0) == 1;
            return isMultiWindow;
        } catch (Exception e) {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isNeedFullScreen() {
        return false;
    }

    public void show(OnApplyClipboardVisibileCallback callback) {
        this.mOnApplyClipboardVisibileCallback = callback;
        super.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideDialog() {
        dismiss();
    }

    private void initInputView() {
        this.inputDoneView.setOnClickListener(new View.OnClickListener() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                VivoClipboardGridDialog.this.hideDialog();
            }
        });
    }

    private void setTextContentBack() {
        if (this.mIClipboardDialogListener != null && this.mIClipboardDialogListener != null && this.currentOrientation == 2) {
            try {
                this.mIClipboardDialogListener.setTextContent(this.inputView.getText());
                VLog.v(TAG, " inputDoneView click " + ((Object) this.inputView.getText()));
            } catch (RemoteException e) {
                VLog.v(TAG, " RemoteException line = 174");
            }
        }
    }

    private void initTitle() {
        this.titlestring = getStringfromId(51250115);
        this.titleTextView.setText(this.titlestring);
        initEditTextView();
        initCancelTextView();
    }

    private void initGridView() {
        if (this.isSupClipboard) {
            this.mGridView.setAdapter((ListAdapter) this.mSuperClipboardDataAdapter);
        } else {
            this.mGridView.setAdapter((ListAdapter) this.mClipboardDataAdapter);
        }
        this.mGridView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.6
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View v, int position, long id) {
                boolean locked;
                boolean locked2;
                boolean locked3 = false;
                String type = "3";
                if (VivoClipboardGridDialog.this.isTablet) {
                    if (VivoClipboardGridDialog.this.mIClipboardDialogListener != null) {
                        try {
                            if (!VivoClipboardGridDialog.this.isSupClipboard) {
                                VivoClipboardGridDialog.this.mIClipboardDialogListener.setClipboardText(VivoClipboardGridDialog.this.mClipboardDataAdapter.getItemText(position));
                                locked2 = VivoClipboardGridDialog.this.mClipboardDataAdapter.getItemLockedState(position);
                            } else {
                                VivoSupClipData vivoSupClipData = VivoClipboardGridDialog.this.mSuperClipboardDataAdapter.getItem(position);
                                int supClipboardType = vivoSupClipData.getType();
                                if (supClipboardType == 1) {
                                    VivoSupTextClipData vivoSupTextClipData = (VivoSupTextClipData) vivoSupClipData;
                                    VivoClipboardGridDialog.this.mIClipboardDialogListener.setClipboardText(vivoSupTextClipData.getText());
                                } else if (supClipboardType == 2) {
                                    VivoSupHtmlClipData vivoSupHtmlClipData = (VivoSupHtmlClipData) vivoSupClipData;
                                    if (vivoSupHtmlClipData.getUris().size() == 0) {
                                        VivoClipboardGridDialog.this.mIClipboardDialogListener.setClipboardText(vivoSupHtmlClipData.getText());
                                    } else {
                                        VivoClipboardGridDialog.this.mIClipboardDialogListener.setClipData(vivoSupClipData.getClipDataInternal());
                                        type = "4";
                                    }
                                } else {
                                    VivoClipboardGridDialog.this.mIClipboardDialogListener.setClipData(vivoSupClipData.getClipDataInternal());
                                    if (supClipboardType == 4) {
                                        type = "1";
                                    } else {
                                        type = "2";
                                    }
                                }
                                locked2 = VivoClipboardGridDialog.this.mSuperClipboardDataAdapter.getItemLockedState(position);
                            }
                            locked3 = locked2;
                        } catch (RemoteException e) {
                        }
                        HashMap<String, String> data = new HashMap<>();
                        data.put("type", type);
                        data.put("pos", String.valueOf(position + 1));
                        data.put("status", locked3 ? "1" : "0");
                        VcdUtils.vcd_lc_1(VivoClipboardGridDialog.this.context, "1919", "1919|10005", data);
                        return;
                    }
                    VLog.v(VivoClipboardGridDialog.TAG, "mIClipboardDialogListener is null");
                    return;
                }
                if (VivoClipboardGridDialog.this.currentOrientation == 1 || VigourTierWrap.isFoldableAndLanded(VivoClipboardGridDialog.this.context)) {
                    if (VivoClipboardGridDialog.this.mIClipboardDialogListener != null) {
                        try {
                            if (!VivoClipboardGridDialog.this.isSupClipboard) {
                                VivoClipboardGridDialog.this.mIClipboardDialogListener.setClipboardText(VivoClipboardGridDialog.this.mClipboardDataAdapter.getItemText(position));
                                locked = VivoClipboardGridDialog.this.mClipboardDataAdapter.getItemLockedState(position);
                            } else {
                                VivoSupClipData vivoSupClipData2 = VivoClipboardGridDialog.this.mSuperClipboardDataAdapter.getItem(position);
                                int supClipboardType2 = vivoSupClipData2.getType();
                                if (supClipboardType2 == 1) {
                                    VivoSupTextClipData vivoSupTextClipData2 = (VivoSupTextClipData) vivoSupClipData2;
                                    VivoClipboardGridDialog.this.mIClipboardDialogListener.setClipboardText(vivoSupTextClipData2.getText());
                                } else if (supClipboardType2 == 2) {
                                    VivoSupHtmlClipData vivoSupHtmlClipData2 = (VivoSupHtmlClipData) vivoSupClipData2;
                                    if (vivoSupHtmlClipData2.getUris().size() == 0) {
                                        VivoClipboardGridDialog.this.mIClipboardDialogListener.setClipboardText(vivoSupHtmlClipData2.getText());
                                    } else {
                                        VivoClipboardGridDialog.this.mIClipboardDialogListener.setClipData(vivoSupClipData2.getClipDataInternal());
                                        type = "4";
                                    }
                                } else {
                                    VivoClipboardGridDialog.this.mIClipboardDialogListener.setClipData(vivoSupClipData2.getClipDataInternal());
                                    if (supClipboardType2 == 4) {
                                        type = "1";
                                    } else {
                                        type = "2";
                                    }
                                }
                                locked = VivoClipboardGridDialog.this.mSuperClipboardDataAdapter.getItemLockedState(position);
                            }
                            locked3 = locked;
                        } catch (RemoteException e2) {
                        }
                        HashMap<String, String> data2 = new HashMap<>();
                        data2.put("type", type);
                        data2.put("pos", String.valueOf(position + 1));
                        data2.put("status", locked3 ? "1" : "0");
                        VcdUtils.vcd_lc_1(VivoClipboardGridDialog.this.context, "1919", "1919|10005", data2);
                        return;
                    }
                    VLog.v(VivoClipboardGridDialog.TAG, "mIClipboardDialogListener is null");
                    return;
                }
                if (VivoClipboardGridDialog.this.isSupClipboard) {
                    VivoSupClipData vivoSupClipData3 = VivoClipboardGridDialog.this.mSuperClipboardDataAdapter.getItem(position);
                    int supClipboardType3 = vivoSupClipData3.getType();
                    if (supClipboardType3 == 1) {
                        CharSequence text = VivoClipboardGridDialog.this.inputView.getText();
                        int start = VivoClipboardGridDialog.this.inputView.getSelectionStart();
                        if (start <= -1) {
                            start = text.length();
                        }
                        VivoSupTextClipData vivoSupTextClipData3 = (VivoSupTextClipData) vivoSupClipData3;
                        ((Editable) text).insert(start, VivoClipboardGridDialog.this.limitShowTextLength(vivoSupTextClipData3.getText()));
                        return;
                    }
                    if (supClipboardType3 == 2) {
                        CharSequence text2 = VivoClipboardGridDialog.this.inputView.getText();
                        int start2 = VivoClipboardGridDialog.this.inputView.getSelectionStart();
                        if (start2 <= -1) {
                            start2 = text2.length();
                        }
                        VivoSupHtmlClipData vivoSupHtmlClipData3 = (VivoSupHtmlClipData) vivoSupClipData3;
                        ((Editable) text2).insert(start2, VivoClipboardGridDialog.this.limitShowTextLength(vivoSupHtmlClipData3.getText()));
                        if (vivoSupHtmlClipData3.getUris().size() != 0) {
                            Toast.makeText(VivoClipboardGridDialog.this.getContext(), 51250010, 0).show();
                            return;
                        }
                        return;
                    }
                    Toast.makeText(VivoClipboardGridDialog.this.getContext(), 51250010, 0).show();
                    return;
                }
                CharSequence text3 = VivoClipboardGridDialog.this.inputView.getText();
                int start3 = VivoClipboardGridDialog.this.inputView.getSelectionStart();
                if (start3 <= -1) {
                    start3 = text3.length();
                }
                ((Editable) text3).insert(start3, VivoClipboardGridDialog.this.mClipboardDataAdapter.getLimitItemText(position));
            }
        });
        this.mGridView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.7
            @Override // android.widget.AdapterView.OnItemLongClickListener
            public boolean onItemLongClick(AdapterView<?> parent, View v, int position, long id) {
                VivoClipboardGridDialog.this.showActionDialog(parent, v, position, id);
                return true;
            }
        });
        if (isVosClipboard) {
            this.noContentTextView.setText(getStringfromId(51250119));
        }
        this.mMarginHorizontal = this.context.getResources().getDimensionPixelSize(51118136) * 2;
        this.mPaddingHorizontal = this.context.getResources().getDimensionPixelSize(51118137) * 2;
    }

    public void popupPhoneActionWindow(View anchor, int position) throws Resources.NotFoundException {
        ClipboardListWinowAdapter adapter = new ClipboardListWinowAdapter(this.context);
        this.mPopupWindow = new PopupWindow(adapter.getContentView());
        boolean isLocked = this.mClipboardDataAdapter.getItemLockedState(position);
        initListActionDialogItems(isLocked, position, adapter);
        Drawable drawable = this.context.getResources().getDrawable(50463737, null);
        this.mPopupWindow.setBackgroundDrawable(drawable);
        this.mPopupWindow.setOutsideTouchable(true);
        this.mPopupWindow.setFocusable(true);
        this.mPopupWindow.setContentView(adapter.getContentView());
        int contentWidth = (int) (this.mDensity * 148.0f);
        this.mPopupWindow.setWidth(contentWidth);
        this.mPopupWindow.setHeight(adapter.getContentHeight());
        this.mPopupWindow.setElevation(this.context.getResources().getDimension(51118978));
        float xOffset = anchor.getWidth() / 2;
        float yOffset = (Dp2Px(this.context, 17.0f) - anchor.getHeight()) - adapter.getContentHeight();
        int safeDis = (int) (this.mDensity * 20.0f);
        if (isInRTLMode()) {
            xOffset = -xOffset;
        }
        float positionX = anchor.getX() + xOffset;
        if (positionX <= safeDis) {
            xOffset = safeDis - anchor.getX();
        }
        float positionX2 = positionX + contentWidth;
        int maxX = this.mWindowWidth - safeDis;
        if (positionX2 >= maxX) {
            xOffset = (maxX - anchor.getX()) - contentWidth;
        }
        this.mPopupWindow.showAsDropDown(anchor, (int) xOffset, (int) yOffset);
    }

    private void initListActionDialogItems(boolean isLock, int position, ClipboardListWinowAdapter adapter) {
        this.pMenuLockItem = adapter.pMenuLockItem;
        this.pMenuDetailsItem = adapter.pMenuDetailsItem;
        this.pMenuDeleteItem = adapter.pMenuDeleteItem;
        if (this.pMenuLockItem == null || this.pMenuDetailsItem == null || this.pMenuDeleteItem == null) {
            return;
        }
        this.detailsstring = getStringfromId(51250106);
        this.pMenuDetailsItem.setText(this.detailsstring);
        this.pMenuDetailsItem.setTag(new ClipboardMenuItemTag(2, position));
        this.pMenuDetailsItem.setOnClickListener(this);
        this.deletestring = getStringfromId(51250105);
        this.pMenuDeleteItem.setText(this.deletestring);
        this.pMenuDeleteItem.setTag(new ClipboardMenuItemTag(1, position));
        this.pMenuDeleteItem.setOnClickListener(this);
        this.pMenuLockItem.setTag(new ClipboardMenuItemTag(3, position));
        this.pMenuLockItem.setOnClickListener(this);
        if (!isLock) {
            this.lockstring = getStringfromId(51250112);
            this.pMenuDeleteItem.setVisibility(0);
            this.pMenuLockItem.setText(this.lockstring);
        } else {
            this.unlockstring = getStringfromId(51250116);
            this.pMenuDeleteItem.setVisibility(8);
            this.pMenuLockItem.setBackground(this.context.getDrawable(50463736));
            this.pMenuLockItem.setText(this.unlockstring);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showActionDialog(AdapterView<?> parent, View v, int position, long id) {
        this.actionDialog = new ClipboardActionDialog(this.context);
        if (this.isSupClipboard) {
            this.actionDialog.setIconItems(initActionDialogItemList(this.mSuperClipboardDataAdapter.getItemLockedState(position), position));
        } else {
            this.actionDialog.setIconItems(initActionDialogItemList(this.mClipboardDataAdapter.getItemLockedState(position), position));
            if (!isVosClipboard) {
                this.actionDialog.setActionDialogTitle(this.mClipboardDataAdapter.getLimitItemText(position));
            }
        }
        Window window = this.actionDialog.getWindow();
        window.setFlags(VivoSupClipConstans.MAX_TEXT_LENGTH, VivoSupClipConstans.MAX_TEXT_LENGTH);
        WindowManager.LayoutParams params = window.getAttributes();
        params.privateFlags |= 16;
        params.type = VivoRILConstants.RIL_REQUEST_GET_SMS_PARAMS;
        if (isVosClipboard) {
            params.width = -1;
            params.height = this.clipboardcontent.getMeasuredHeight() + this.clipboardTitle.getMeasuredHeight();
            params.dimAmount = 0.6f;
            params.y = 0;
        }
        params.gravity = 80;
        window.setAttributes(params);
        window.getAttributes().setFitInsetsIgnoringVisibility(true);
        this.actionDialog.show();
    }

    private boolean isInRTLMode() {
        return this.context.getApplicationInfo().hasRtlSupport() && this.context.getResources().getConfiguration().getLayoutDirection() == 1;
    }

    public void popupActionWindow(View anchor, int position) {
        boolean isLocked;
        int xoff;
        this.mPopupWindow = new PopupWindow(this.context);
        View content = LayoutInflater.from(this.context).inflate(50528294, (ViewGroup) null);
        content.setClipToOutline(true);
        this.mPopupWindow.setContentView(content);
        if (this.isSupClipboard) {
            isLocked = this.mSuperClipboardDataAdapter.getItemLockedState(position);
        } else {
            isLocked = this.mClipboardDataAdapter.getItemLockedState(position);
        }
        initPadActionDialogItems(isLocked, position);
        this.mPopupWindow.setOutsideTouchable(true);
        this.mPopupWindow.setElevation(this.context.getResources().getDimension(51118978));
        this.mPopupWindow.setBackgroundDrawable(null);
        int contentWidth = (int) (this.mDensity * 126.0f);
        this.mPopupWindow.setWidth(contentWidth);
        this.mPopupWindow.setHeight(-2);
        int horOffset = (int) (this.mDensity * 50.0f);
        int yoff = isLocked ? (int) (((this.mDensity * 40.0f) - anchor.getHeight()) - (this.mDensity * 112.0f)) : (int) (((this.mDensity * 40.0f) - anchor.getHeight()) - (this.mDensity * 156.0f));
        if (isInRTLMode()) {
            xoff = horOffset - contentWidth;
            anchor.getX();
        } else {
            xoff = anchor.getWidth() - horOffset;
            int showX = (int) (anchor.getX() + xoff);
            int maxX = (int) ((this.mWindowWidth - (this.mDensity * 20.0f)) - contentWidth);
            if (showX > maxX) {
                xoff = (int) (maxX - anchor.getX());
            }
        }
        this.mPopupWindow.showAsDropDown(anchor, xoff, yoff);
    }

    private void initPadActionDialogItems(boolean isLock, int position) {
        View group = this.mPopupWindow.getContentView();
        this.pMenuLockItem = (Button) group.findViewById(51183700);
        this.pMenuDetailsItem = (Button) group.findViewById(51183701);
        this.pMenuDeleteItem = (Button) group.findViewById(51183699);
        if (this.pMenuLockItem == null || this.pMenuDetailsItem == null || this.pMenuDeleteItem == null) {
            return;
        }
        this.detailsstring = getStringfromId(51250106);
        this.pMenuDetailsItem.setText(this.detailsstring);
        this.pMenuDetailsItem.setTag(new ClipboardMenuItemTag(2, position));
        this.pMenuDetailsItem.setOnClickListener(this);
        this.deletestring = getStringfromId(51250105);
        this.pMenuDeleteItem.setText(this.deletestring);
        this.pMenuDeleteItem.setTag(new ClipboardMenuItemTag(1, position));
        this.pMenuDeleteItem.setOnClickListener(this);
        this.pMenuLockItem.setTag(new ClipboardMenuItemTag(3, position));
        this.pMenuLockItem.setOnClickListener(this);
        if (!isLock) {
            this.lockstring = getStringfromId(51250112);
            this.pMenuDeleteItem.setVisibility(0);
            this.pMenuLockItem.setText(this.lockstring);
        } else {
            this.unlockstring = getStringfromId(51250116);
            this.pMenuDeleteItem.setVisibility(8);
            this.pMenuLockItem.setBackground(this.context.getDrawable(50465320));
            this.pMenuLockItem.setText(this.unlockstring);
        }
    }

    private void resolveGridViewForPad() {
        if (this.currentOrientation == 1) {
            this.mGridView.setNumColumns(4);
        } else if (this.currentOrientation == 2) {
            this.mGridView.setNumColumns(6);
        }
    }

    private void initShowSwitch() {
        if (this.clipboardManager == null) {
            this.clipboardManager = (ClipboardManager) this.context.getSystemService(VSupClipboardCoWorkImpl.CLIPBOARD_WHAT);
        }
        this.showSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.8
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
                VivoClipboardGridDialog.this.switchDeclarationMode(isChecked);
                if (VivoClipboardGridDialog.this.isFirstOpened) {
                    VivoClipboardGridDialog.this.isFirstOpened = false;
                } else {
                    VivoClipboardGridDialog.this.useVibratorPro();
                }
            }
        });
        if (checkMaterialYouOverlayEnable(this.context)) {
            this.showSwitch.setThumbResource(50464477);
            this.showSwitch.setTrackResource(50464209);
        } else {
            this.showSwitch.setThumbResource(50464476);
            this.showSwitch.setTrackResource(50462731);
        }
        String checked = Settings.Global.getString(this.context.getContentResolver(), SWITCH_CHECKED);
        boolean switchChecked = SWITCH_CHECKED.equals(checked);
        switchDeclarationMode(switchChecked);
        this.isFirstOpened = false;
    }

    private static int chooseTheme(Context context) {
        if (isVosClipboard) {
            if (isNightMode(context)) {
                return 51314932;
            }
            return 51314943;
        }
        int themeID = VivoThemeUtil.getSystemThemeStyle(VivoThemeUtil.ThemeType.CONTEXT_MENU_DIALOG);
        return themeID;
    }

    private void initDeclarationView() throws Resources.NotFoundException {
        this.statementOneString = getStringfromId(51250121);
        this.statetmentTwoString = getStringfromId(51250122);
        this.openString = getStringfromId(51250120);
        this.declarationTextView.setText(this.statementOneString + "\r\n" + this.statetmentTwoString);
        this.openButton.setText(this.openString);
        this.openButton.setOnClickListener(new View.OnClickListener() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.9
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                VivoClipboardGridDialog.this.switchDeclarationMode(true);
            }
        });
        if (checkMaterialYouOverlayEnable(this.context)) {
            this.openButton.setBackgroundResource(50464683);
            int color = this.context.getResources().getColor(R.color.system_neutral1_50);
            boolean nightMode = isNightMode(this.context);
            if (this.clipboardTitle != null && this.clipboardcontent != null && !nightMode) {
                this.clipboardTitle.setBackgroundTintList(ColorStateList.valueOf(color));
                this.clipboardTitle.setBackgroundTintMode(PorterDuff.Mode.MULTIPLY);
                this.clipboardcontent.setBackgroundTintList(ColorStateList.valueOf(color));
                this.clipboardcontent.setBackgroundTintMode(PorterDuff.Mode.MULTIPLY);
            }
            if (this.clipboardDeclarationView != null && !nightMode) {
                this.clipboardDeclarationView.setBackgroundTintList(ColorStateList.valueOf(color));
                this.clipboardDeclarationView.setBackgroundTintMode(PorterDuff.Mode.MULTIPLY);
            }
            if (this.detailText != null) {
                this.detailText.setBackgroundTintList(ColorStateList.valueOf(color));
                this.detailText.setBackgroundTintMode(PorterDuff.Mode.MULTIPLY);
            }
            if (this.inputRootView != null && !nightMode) {
                this.inputRootView.setBackgroundTintList(ColorStateList.valueOf(color));
                this.inputRootView.setBackgroundTintMode(PorterDuff.Mode.MULTIPLY);
            }
            if (this.inputView != null) {
                int bgcolor = this.context.getResources().getColor(50856223);
                if (!nightMode) {
                    this.inputView.setBackgroundTintList(ColorStateList.valueOf(bgcolor));
                    this.inputView.setBackgroundTintMode(PorterDuff.Mode.SRC_IN);
                }
                int hlcolor = this.context.getResources().getColor(50856194);
                this.inputView.setHighlightColor(hlcolor);
                Drawable cursorDrawable = this.inputView.getTextCursorDrawable();
                Drawable selectHandleDrawable = this.inputView.getTextSelectHandle();
                Drawable selectLeftHandleDrawable = this.inputView.getTextSelectHandleLeft();
                Drawable selectRightHandleDrawable = this.inputView.getTextSelectHandleRight();
                cursorDrawable.setTintList(ColorStateList.valueOf(bgcolor));
                cursorDrawable.setTintMode(PorterDuff.Mode.SRC_IN);
                selectHandleDrawable.setTintList(ColorStateList.valueOf(bgcolor));
                selectHandleDrawable.setTintMode(PorterDuff.Mode.SRC_IN);
                selectLeftHandleDrawable.setTintList(ColorStateList.valueOf(bgcolor));
                selectLeftHandleDrawable.setTintMode(PorterDuff.Mode.SRC_IN);
                selectRightHandleDrawable.setTintList(ColorStateList.valueOf(bgcolor));
                selectRightHandleDrawable.setTintMode(PorterDuff.Mode.SRC_IN);
            }
            if (this.inputDoneView != null) {
                int tcolor = this.context.getResources().getColor(50856032);
                this.inputDoneView.setTextColor(tcolor);
                return;
            }
            return;
        }
        this.openButton.setBackgroundResource(50464682);
    }

    public int Dp2Px(Context context, float dp) {
        float scale = context.getResources().getDisplayMetrics().density;
        return (int) ((dp * scale) + 0.5f);
    }

    public int Px2Dp(Context context, float px) {
        float scale = context.getResources().getDisplayMetrics().density;
        return (int) ((px / scale) + 0.5f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setGridView() {
        if (this.isSwitchChecked) {
            if (this.mClipboardDataAdapter.isEmpty()) {
                this.noContentTextView.setVisibility(0);
                this.mGridView.setVisibility(8);
                return;
            } else {
                this.noContentTextView.setVisibility(8);
                this.mGridView.setVisibility(0);
                return;
            }
        }
        this.noContentTextView.setVisibility(8);
        this.mGridView.setVisibility(8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void switchDeclarationMode(boolean switchChecked) {
        this.isSwitchChecked = switchChecked;
        setGridView();
        if (switchChecked) {
            this.clipboardDeclarationView.setVisibility(8);
            this.clipboardcontent.setVisibility(0);
            Settings.Global.putString(this.context.getContentResolver(), SWITCH_CHECKED, SWITCH_CHECKED);
            this.isDeleteButtonAvailable = true;
        } else {
            this.clipboardcontent.setVisibility(8);
            this.clipboardDeclarationView.setVisibility(0);
            Settings.Global.putString(this.context.getContentResolver(), SWITCH_CHECKED, SWITCH_UNCHECKED);
            this.isDeleteButtonAvailable = false;
        }
        this.showSwitch.setChecked(switchChecked);
        setEditTextView();
    }

    public void useVibratorPro() throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        int isSupportLinearMotor = SystemProperties.getInt("persist.vivo.support.lra", 0);
        if (isSupportLinearMotor == 1) {
            Vibrator vibrator = (Vibrator) this.context.getSystemService(Vibrator.class);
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

    public static String getSwitchChecked() {
        return SWITCH_CHECKED;
    }

    private void initActionDialogItem(int position) {
        this.menuLockItem = new ClipboardActionIconItem(this.context, null);
        this.menuLockItem.setTag(new ClipboardMenuItemTag(3, position));
        this.menuLockItem.setOnClickListener(this);
        this.menuDetailsItem = new ClipboardActionIconItem(this.context, null);
        this.detailsstring = getStringfromId(51250106);
        this.menuDetailsItem.initialize(this.detailsstring, 50464647);
        this.menuDetailsItem.setTag(new ClipboardMenuItemTag(2, position));
        this.menuDetailsItem.setOnClickListener(this);
        this.menuDeleteItem = new ClipboardActionIconItem(this.context, null);
        this.deletestring = getStringfromId(51250105);
        if (isVosClipboard) {
            this.menuDetailsItem.initialize(this.detailsstring, 50464671);
            this.menuDeleteItem.initialize(this.deletestring, 50464668);
        } else {
            this.menuDeleteItem.initialize(this.deletestring, 50464645);
        }
        this.menuDeleteItem.setTag(new ClipboardMenuItemTag(1, position));
        this.menuDeleteItem.setOnClickListener(this);
    }

    private List<View> initActionDialogItemList(boolean isLock, int position) {
        ArrayList<View> list = new ArrayList<>();
        initActionDialogItem(position);
        if (!isLock) {
            list.add(this.menuDeleteItem);
            list.add(this.menuDetailsItem);
            this.lockstring = getStringfromId(51250112);
            if (isVosClipboard) {
                this.menuLockItem.initialize(this.lockstring, 50464679);
            } else {
                this.menuLockItem.initialize(this.lockstring, 50464653);
            }
            list.add(this.menuLockItem);
        } else {
            list.add(this.menuDetailsItem);
            this.unlockstring = getStringfromId(51250116);
            if (isVosClipboard) {
                this.menuLockItem.initialize(this.unlockstring, 50464689);
            } else {
                this.menuLockItem.initialize(this.unlockstring, 50464658);
            }
            list.add(this.menuLockItem);
        }
        return list;
    }

    private void initEditTextView() {
        String text = getStringfromId(51250105);
        if (!isVosClipboard) {
            this.editTextView.setText(text);
        }
        this.editTextView.setOnClickListener(new View.OnClickListener() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.10
            @Override // android.view.View.OnClickListener
            public void onClick(View view) throws Resources.NotFoundException {
                if (VivoClipboardGridDialog.this.isDetailMode) {
                    VivoClipboardGridDialog.this.switchToListMode();
                } else if ((VivoClipboardGridDialog.this.mSuperClipboardDataAdapter != null && VivoClipboardGridDialog.this.mSuperClipboardDataAdapter.getCount() >= 1) || (VivoClipboardGridDialog.this.mClipboardDataAdapter != null && VivoClipboardGridDialog.this.mClipboardDataAdapter.getCount() >= 1)) {
                    VivoClipboardGridDialog.this.showDeleteDialog();
                }
            }
        });
        if (this.mClipboardTitleDetailBack != null) {
            this.mClipboardTitleDetailBack.setOnClickListener(new View.OnClickListener() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.11
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    VivoClipboardGridDialog.this.switchToListMode();
                }
            });
        }
        setEditTextView();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setEditTextView() {
        if (this.editTextView != null) {
            if ((this.mSuperClipboardDataAdapter != null && this.mSuperClipboardDataAdapter.getCount() >= 1) || (this.mClipboardDataAdapter != null && this.mClipboardDataAdapter.getCount() >= 1)) {
                this.editTextView.setClickable(true);
                this.editTextView.setEnabled(true);
                this.editTextView.setAlpha(1.0f);
            } else {
                this.editTextView.setClickable(false);
                this.editTextView.setEnabled(false);
                this.editTextView.setAlpha(0.3f);
            }
            if (isVosClipboard && !this.isDeleteButtonAvailable) {
                this.editTextView.setClickable(false);
                this.editTextView.setAlpha(0.3f);
            }
        }
    }

    private void initCancelTextView() {
        String text = getStringfromId(51250103);
        if (!isVosClipboard) {
            this.cancelTextView.setText(text);
        }
        this.isClosedByClick = false;
        this.cancelTextView.setOnClickListener(new View.OnClickListener() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.12
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (VivoClipboardGridDialog.this.isTablet) {
                    if (VivoClipboardGridDialog.this.isSupClipboard && VivoClipboardGridDialog.this.mSuperClipboardDataAdapter != null) {
                        VcdUtils.vcd_lc_1(VivoClipboardGridDialog.this.context, "232", "23215", "lockedNum", String.valueOf(VivoClipboardGridDialog.this.mSuperClipboardDataAdapter.getLockedNumber()));
                        HashMap<String, String> data = new HashMap<>();
                        data.put("button_name", "1");
                        data.put("num", String.valueOf(VivoClipboardGridDialog.this.mSuperClipboardDataAdapter.getCount()));
                        data.put("locked_num", String.valueOf(VivoClipboardGridDialog.this.mSuperClipboardDataAdapter.getLockedNumber()));
                        VcdUtils.vcd_lc_1(VivoClipboardGridDialog.this.context, "1919", "1919|10006", data);
                    } else if (VivoClipboardGridDialog.this.mClipboardDataAdapter != null) {
                        VcdUtils.vcd_lc_1(VivoClipboardGridDialog.this.context, "232", "23215", "lockedNum", String.valueOf(VivoClipboardGridDialog.this.mClipboardDataAdapter.getLockedNumber()));
                        HashMap<String, String> data2 = new HashMap<>();
                        data2.put("button_name", "1");
                        data2.put("num", String.valueOf(VivoClipboardGridDialog.this.mClipboardDataAdapter.getCount()));
                        data2.put("locked_num", String.valueOf(VivoClipboardGridDialog.this.mClipboardDataAdapter.getLockedNumber()));
                        VcdUtils.vcd_lc_1(VivoClipboardGridDialog.this.context, "1919", "1919|10006", data2);
                    }
                    VivoClipboardGridDialog.this.isClosedByClick = true;
                    VivoClipboardGridDialog.this.hideDialog();
                    return;
                }
                if (VivoClipboardGridDialog.isVosClipboard) {
                    if (VivoClipboardGridDialog.this.isDetailMode) {
                        VivoClipboardGridDialog.this.switchToListMode();
                        return;
                    }
                    if (VivoClipboardGridDialog.this.mClipboardDataAdapter != null) {
                        VcdUtils.vcd_lc_1(VivoClipboardGridDialog.this.context, "232", "23215", "lockedNum", String.valueOf(VivoClipboardGridDialog.this.mClipboardDataAdapter.getLockedNumber()));
                        HashMap<String, String> data3 = new HashMap<>();
                        data3.put("button_name", "1");
                        data3.put("num", String.valueOf(VivoClipboardGridDialog.this.mClipboardDataAdapter.getCount()));
                        data3.put("locked_num", String.valueOf(VivoClipboardGridDialog.this.mClipboardDataAdapter.getLockedNumber()));
                        VcdUtils.vcd_lc_1(VivoClipboardGridDialog.this.context, "1919", "1919|10006", data3);
                    }
                    VivoClipboardGridDialog.this.isClosedByClick = true;
                    VivoClipboardGridDialog.this.hideDialog();
                    return;
                }
                if (VivoClipboardGridDialog.this.isSupClipboard && VivoClipboardGridDialog.this.mSuperClipboardDataAdapter != null) {
                    VcdUtils.vcd_lc_1(VivoClipboardGridDialog.this.context, "232", "23215", "lockedNum", String.valueOf(VivoClipboardGridDialog.this.mSuperClipboardDataAdapter.getLockedNumber()));
                    HashMap<String, String> data4 = new HashMap<>();
                    data4.put("button_name", "1");
                    data4.put("num", String.valueOf(VivoClipboardGridDialog.this.mSuperClipboardDataAdapter.getCount()));
                    data4.put("locked_num", String.valueOf(VivoClipboardGridDialog.this.mSuperClipboardDataAdapter.getLockedNumber()));
                    VcdUtils.vcd_lc_1(VivoClipboardGridDialog.this.context, "1919", "1919|10006", data4);
                } else if (VivoClipboardGridDialog.this.mClipboardDataAdapter != null) {
                    VcdUtils.vcd_lc_1(VivoClipboardGridDialog.this.context, "232", "23215", "lockedNum", String.valueOf(VivoClipboardGridDialog.this.mClipboardDataAdapter.getLockedNumber()));
                    HashMap<String, String> data5 = new HashMap<>();
                    data5.put("button_name", "1");
                    data5.put("num", String.valueOf(VivoClipboardGridDialog.this.mClipboardDataAdapter.getCount()));
                    data5.put("locked_num", String.valueOf(VivoClipboardGridDialog.this.mClipboardDataAdapter.getLockedNumber()));
                    VcdUtils.vcd_lc_1(VivoClipboardGridDialog.this.context, "1919", "1919|10006", data5);
                }
                VivoClipboardGridDialog.this.isClosedByClick = true;
                VivoClipboardGridDialog.this.hideDialog();
            }
        });
    }

    private String getStringfromId(int resid) {
        return this.context.getString(resid);
    }

    private void selectAllItem(boolean select) {
        if (this.mGridView != null) {
            if (select) {
                this.mGridView.setChoiceMode(2);
            } else {
                this.mGridView.setChoiceMode(0);
            }
            for (int i = 0; i < this.mGridView.getCount(); i++) {
                this.mGridView.setItemChecked(i, select);
            }
        }
    }

    private void switchToDetailMode(int position) throws Resources.NotFoundException {
        boolean isSupClipboardDetail = false;
        if (this.isSupClipboard && this.mSuperClipboardDataAdapter != null && this.mGridView != null && position >= 0 && position < this.mSuperClipboardDataAdapter.getCount()) {
            this.mGridView.setVisibility(4);
            addDetailContentToView(this.detailScrollView, this.mSuperClipboardDataAdapter, position);
            isSupClipboardDetail = true;
        }
        if (!this.isSupClipboard && !isSupClipboardDetail && this.mClipboardDataAdapter != null && this.mGridView != null && position >= 0 && position < this.mClipboardDataAdapter.getCount()) {
            this.mGridView.setVisibility(4);
            if (this.detailText != null) {
                CharSequence detail = this.mClipboardDataAdapter.getItemText(position);
                if (detail.length() > 2000) {
                    detail = detail.subSequence(0, 1999);
                }
                this.detailText.setMaxLines(15);
                this.detailText.setEllipsize(TextUtils.TruncateAt.END);
                this.detailText.setText(detail);
            }
        }
        this.detailScrollView.setVisibility(0);
        if (this.mDetailPanel != null) {
            this.mDetailPanel.setVisibility(0);
        }
        this.detailScrollView.fling(0);
        if (isVosClipboard) {
            this.showSwitch.setVisibility(8);
            this.editTextView.setVisibility(8);
            this.cancelTextView.setBackgroundResource(50464686);
            String backText = getStringfromId(51249238);
            this.cancelTextView.setContentDescription(backText);
            String text = getStringfromId(51250106);
            this.titleTextView.setText(text);
        } else {
            if (this.mClipboardTitleListPanel != null) {
                this.mClipboardTitleListPanel.setVisibility(8);
            }
            if (this.mClipboardTitleDetailPanel != null) {
                this.mClipboardTitleDetailPanel.setVisibility(0);
            }
        }
        if (this.mPopupWindow != null && this.mPopupWindow.isShowing()) {
            this.mPopupWindow.dismiss();
        }
        if (this.actionDialog != null && this.actionDialog.isShowing()) {
            this.actionDialog.dismiss();
        }
        this.isDetailMode = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void switchToListMode() {
        this.mGridView.setVisibility(0);
        this.detailScrollView.scrollTo(0, 0);
        this.detailScrollView.setVisibility(8);
        if (this.mDetailPanel != null) {
            this.mDetailPanel.setVisibility(8);
        }
        if (isVosClipboard) {
            this.showSwitch.setVisibility(0);
            this.cancelTextView.setBackgroundResource(50464688);
            this.editTextView.setVisibility(0);
        } else {
            this.deletestring = getStringfromId(51250105);
            this.editTextView.setText(this.deletestring);
            this.editTextView.setBackgroundResource(0);
            this.cancelTextView.setVisibility(0);
        }
        this.titlestring = getStringfromId(51250115);
        this.titleTextView.setText(this.titlestring);
        if (this.mClipboardTitleListPanel != null) {
            this.mClipboardTitleListPanel.setVisibility(0);
        }
        if (this.mClipboardTitleDetailPanel != null) {
            this.mClipboardTitleDetailPanel.setVisibility(8);
        }
        this.isDetailMode = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDeleteDialog() throws Resources.NotFoundException {
        AlertDialog.Builder builder;
        if (this.mDeleteAllDialog == null || !this.mDeleteAllDialog.isShowing()) {
            String text = getStringfromId(51250104);
            String OkText = getStringfromId(51250105);
            String cancelText = getStringfromId(R.string.cancel);
            if (isVosClipboard) {
                if (isNightMode(this.context)) {
                    builder = new AlertDialog.Builder(this.context, 51314957);
                } else {
                    builder = new AlertDialog.Builder(this.context, 51314958);
                }
                builder.setTitle(getStringfromId(51250117));
                builder.setMessage(text);
            } else {
                builder = new AlertDialog.Builder(this.context, 51314692);
                builder.setTitle(text);
            }
            builder.setPositiveButton(OkText, new DialogInterface.OnClickListener() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.13
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int id) {
                    int unlockNumber;
                    if (VivoClipboardGridDialog.this.deleteSupClipboardItem(VivoClipboardGridDialog.this.mSuperClipboardDataAdapter) || (unlockNumber = VivoClipboardGridDialog.this.mClipboardDataAdapter.getCount() - VivoClipboardGridDialog.this.mClipboardDataAdapter.getLockedNumber()) == 0) {
                        return;
                    }
                    for (int i = 0; i < unlockNumber; i++) {
                        int itemCount = VivoClipboardGridDialog.this.mClipboardDataAdapter.getCount();
                        int j = 0;
                        while (true) {
                            if (j >= itemCount) {
                                break;
                            }
                            if (VivoClipboardGridDialog.this.mClipboardDataAdapter.getItemLockedState(j)) {
                                j++;
                            } else {
                                VivoClipboardGridDialog.this.mClipboardDataAdapter.deleteSelectedItem(j);
                                break;
                            }
                        }
                    }
                    VivoClipboardGridDialog.this.mClipboardDataAdapter.notifyDataSetChanged();
                    VivoClipboardGridDialog.this.mGridView.clearChoices();
                    VivoClipboardGridDialog.this.mGridView.invalidate();
                }
            });
            builder.setNegativeButton(cancelText, new DialogInterface.OnClickListener() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.14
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
            if (IVigourTierConfig.S_FOS) {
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
                this.mDeleteAllDialog.getButton(-1).setTextColor(getContext().getColorStateList(50856161));
                this.mDeleteAllDialog.getButton(-1).getPaint().setFontVariationSettings("'wght' 700");
                this.mDeleteAllDialog.getButton(-2).setTextColor(getContext().getColorStateList(50856163));
                this.mDeleteAllDialog.getButton(-2).getPaint().setFontVariationSettings("'wght' 600");
            }
            if (isVosClipboard && checkMaterialYouOverlayEnable(this.context)) {
                View topPanel = this.mDeleteAllDialog.getWindow().findViewById(R.id.to_org_unit);
                View contentPanel = this.mDeleteAllDialog.getWindow().findViewById(R.id.connectedDevice);
                View buttonPanel = this.mDeleteAllDialog.getWindow().findViewById(R.id.buttonPanel);
                TextView alertTitle = (TextView) this.mDeleteAllDialog.getWindow().findViewById(R.id.alertTitle);
                TextView message = (TextView) this.mDeleteAllDialog.getWindow().findViewById(R.id.message);
                boolean nightMode = isNightMode(this.context);
                if (topPanel != null && contentPanel != null && buttonPanel != null && !nightMode) {
                    int color = this.context.getResources().getColor(R.color.system_neutral1_50);
                    topPanel.setBackgroundTintList(ColorStateList.valueOf(color));
                    topPanel.setBackgroundTintMode(PorterDuff.Mode.MULTIPLY);
                    contentPanel.setBackgroundTintList(ColorStateList.valueOf(color));
                    contentPanel.setBackgroundTintMode(PorterDuff.Mode.MULTIPLY);
                    buttonPanel.setBackgroundTintList(ColorStateList.valueOf(color));
                    buttonPanel.setBackgroundTintMode(PorterDuff.Mode.MULTIPLY);
                }
                if (alertTitle != null) {
                    alertTitle.setTextColor(this.context.getResources().getColor(50856040));
                }
                if (message != null) {
                    message.setTextColor(this.context.getResources().getColor(50856037));
                }
                ColorStateList textColor = this.context.getResources().getColorStateList(50856217, null);
                this.mDeleteAllDialog.getButton(-1).setTextColor(textColor);
                this.mDeleteAllDialog.getButton(-2).setTextColor(textColor);
            }
            Window window = this.mDeleteAllDialog.getWindow();
            WindowManager.LayoutParams params = window.getAttributes();
            params.privateFlags |= 16;
            params.type = VivoRILConstants.RIL_REQUEST_GET_SMS_PARAMS;
            if (this.isTablet || isVosClipboard) {
                params.gravity = 17;
            } else {
                params.gravity = 80;
            }
            window.setAttributes(params);
            this.mDeleteAllDialog.show();
        }
    }

    private void deleteClipboardItem(int position) {
        boolean isSupClipboardDelete = false;
        if (this.mSuperClipboardDataAdapter != null && position >= 0 && position < this.mSuperClipboardDataAdapter.getCount() && !this.mSuperClipboardDataAdapter.getItemLockedState(position)) {
            this.mSuperClipboardDataAdapter.deleteSelectedItem(position);
            isSupClipboardDelete = true;
        }
        if (!isSupClipboardDelete && this.mClipboardDataAdapter != null && position >= 0 && position < this.mClipboardDataAdapter.getCount() && !this.mClipboardDataAdapter.getItemLockedState(position)) {
            this.mClipboardDataAdapter.deleteSelectedItem(position);
            this.mClipboardDataAdapter.notifyDataSetChanged();
        }
        if (this.actionDialog != null && this.actionDialog.isShowing()) {
            this.actionDialog.dismiss();
        }
        if (this.mPopupWindow != null && this.mPopupWindow.isShowing()) {
            this.mPopupWindow.dismiss();
        }
    }

    private void lockClipboardItem(int position) {
        boolean isSupClipboardLocked = false;
        if (this.isSupClipboard && this.mSuperClipboardDataAdapter != null && position >= 0 && position < this.mSuperClipboardDataAdapter.getCount()) {
            VivoSupClipData vivoSupClipData = this.mSuperClipboardDataAdapter.getItem(position);
            if (!vivoSupClipData.getIsLocked() && this.mSuperClipboardDataAdapter.getLockedNumber() >= 10) {
                Toast.makeText(this.context, getStringfromId(51250111), 0).show();
                return;
            }
            if (!vivoSupClipData.getIsLocked()) {
                Toast.makeText(this.context, getStringfromId(51250110), 0).show();
            }
            this.mSuperClipboardDataAdapter.updateItemLockedState(position);
            isSupClipboardLocked = true;
        }
        if (!isSupClipboardLocked && this.mClipboardDataAdapter != null && position >= 0 && position < this.mClipboardDataAdapter.getCount()) {
            ClipboardData lockClipdata = this.mClipboardDataAdapter.getItem(position);
            if (!lockClipdata.getClipDataLockState() && this.mClipboardDataAdapter.getLockedNumber() >= 10) {
                Toast.makeText(this.context, getStringfromId(51250111), 0).show();
                return;
            }
            if (!lockClipdata.getClipDataLockState()) {
                Toast.makeText(this.context, getStringfromId(51250110), 0).show();
            }
            lockClipdata.toggle();
            this.mClipboardDataAdapter.notifyDataSetChanged();
            this.mClipboardDataAdapter.writeClipdataToFile();
        }
        if (this.actionDialog != null && this.actionDialog.isShowing()) {
            this.actionDialog.dismiss();
        }
        if (this.mPopupWindow != null && this.mPopupWindow.isShowing()) {
            this.mPopupWindow.dismiss();
        }
    }

    class ClipboardMenuItemTag {
        int itemPosition;
        int itemType;

        ClipboardMenuItemTag(int type, int position) {
            this.itemType = type;
            this.itemPosition = position;
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) throws Resources.NotFoundException {
        ClipboardMenuItemTag tag = (ClipboardMenuItemTag) v.getTag();
        int VIEW_TAG = tag.itemType;
        int itemPosition = tag.itemPosition;
        switch (VIEW_TAG) {
            case 1:
                deleteClipboardItem(itemPosition);
                VcdUtils.vcd_lc_1(this.context, "232", "23219", "deleteClick", "1");
                break;
            case 2:
                switchToDetailMode(itemPosition);
                VcdUtils.vcd_lc_1(this.context, "232", "23218", "detailClick", "1");
                break;
            case 3:
                if ((this.mSuperClipboardDataAdapter == null || !this.mSuperClipboardDataAdapter.getItemLockedState(itemPosition)) && (this.mClipboardDataAdapter == null || this.mClipboardDataAdapter.getItemLockedState(itemPosition))) {
                    VcdUtils.vcd_lc_1(this.context, "232", "23216", "lockClick", "1");
                } else {
                    VcdUtils.vcd_lc_1(this.context, "232", "23217", "unlockClick", "1");
                }
                lockClipboardItem(itemPosition);
                break;
        }
    }

    class ClipboardBroadcastReceiver extends BroadcastReceiver {
        ClipboardBroadcastReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            InputMethodManager imm;
            String action = intent.getAction();
            if ("android.intent.action.CLOSE_SYSTEM_DIALOGS".equals(action)) {
                VLog.v(VivoClipboardGridDialog.TAG, "ACTION_CLOSE_SYSTEM_DIALOGS");
                if (VivoClipboardGridDialog.this.isShowing() && (imm = (InputMethodManager) context.getSystemService(InputMethodManager.class)) != null && VivoClipboardGridDialog.this.mTextViewWindowToken != null) {
                    imm.hideSoftInputFromWindow(VivoClipboardGridDialog.this.mTextViewWindowToken, 0);
                }
                VivoClipboardGridDialog.this.dismissAllDialog(0);
                return;
            }
            if ("android.intent.action.CONFIGURATION_CHANGED".equals(action)) {
                VLog.v(VivoClipboardGridDialog.TAG, "ACTION_CONFIGURATION_CHANGED");
                VivoClipboardGridDialog.this.dismissAllDialog(0);
            }
        }
    }

    class ClipboardDataSetObserver extends DataSetObserver {
        ClipboardDataSetObserver() {
        }

        @Override // android.database.DataSetObserver
        public void onChanged() {
            super.onChanged();
            VivoClipboardGridDialog.this.setEditTextView();
            if (VivoClipboardGridDialog.isVosClipboard) {
                VivoClipboardGridDialog.this.setGridView();
            }
        }
    }

    public void dismissAllDialog(int animType) {
        if (animType == 0 && this.mGridView != null) {
            this.mGridView.post(new Runnable() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.15
                @Override // java.lang.Runnable
                public void run() {
                    VivoClipboardGridDialog.this.inVisibleAllDialog();
                }
            });
            this.mGridView.postDelayed(new Runnable() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.16
                @Override // java.lang.Runnable
                public void run() {
                    VivoClipboardGridDialog.this.dismissAllDialogInternal();
                }
            }, 160L);
        } else {
            dismissAllDialogInternal();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void inVisibleAllDialog() {
        if (this.actionDialog != null && this.actionDialog.isShowing()) {
            this.actionDialog.hide();
            this.actionDialog.getWindow().setWindowAnimations(0);
        }
        if (this.mDeleteAllDialog != null && this.mDeleteAllDialog.isShowing()) {
            this.mDeleteAllDialog.hide();
            this.mDeleteAllDialog.getWindow().setWindowAnimations(0);
        }
        hide();
        Window window = getWindow();
        window.setWindowAnimations(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dismissAllDialogInternal() {
        if (this.actionDialog != null && this.actionDialog.isShowing()) {
            this.actionDialog.dismiss();
        }
        if (this.mPopupWindow != null && this.mPopupWindow.isShowing()) {
            this.mGridView.post(new Runnable() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.17
                @Override // java.lang.Runnable
                public void run() {
                    VivoClipboardGridDialog.this.mPopupWindow.dismiss();
                }
            });
        }
        if (this.mDeleteAllDialog != null && this.mDeleteAllDialog.isShowing()) {
            this.mDeleteAllDialog.dismiss();
        }
        if (this.mShowing) {
            if (this.isSupClipboard && this.mSuperClipboardDataAdapter != null) {
                VcdUtils.vcd_lc_1(this.context, "232", "23215", "lockedNum", String.valueOf(this.mSuperClipboardDataAdapter.getLockedNumber()));
                HashMap<String, String> data = new HashMap<>();
                data.put("button_name", "1");
                data.put("num", String.valueOf(this.mSuperClipboardDataAdapter.getCount()));
                data.put("locked_num", String.valueOf(this.mSuperClipboardDataAdapter.getLockedNumber()));
                VcdUtils.vcd_lc_1(this.context, "1919", "1919|10006", data);
            } else if (this.mClipboardDataAdapter != null) {
                VcdUtils.vcd_lc_1(this.context, "232", "23215", "lockedNum", String.valueOf(this.mClipboardDataAdapter.getLockedNumber()));
                HashMap<String, String> data2 = new HashMap<>();
                data2.put("button_name", "1");
                data2.put("num", String.valueOf(this.mClipboardDataAdapter.getCount()));
                data2.put("locked_num", String.valueOf(this.mClipboardDataAdapter.getLockedNumber()));
                VcdUtils.vcd_lc_1(this.context, "1919", "1919|10006", data2);
            }
        }
        dismiss();
    }

    private void configurationChange() {
        int orientation = this.context.getResources().getConfiguration().orientation;
        adaptNavigation();
        if (this.currentOrientation != orientation) {
            this.currentOrientation = orientation;
            VLog.v(TAG, "configurationChange orientation = " + orientation + " currentOrientation = " + this.currentOrientation);
            if (this.currentOrientation == 1) {
                this.clipboardcontent.setPadding(0, 0, 0, 0);
                this.inputRootView.setVisibility(8);
                if (this.mPortraitListener != null) {
                    this.mIClipboardDialogListener = this.mPortraitListener;
                }
                try {
                    if (this.mIClipboardDialogListener != null) {
                        this.mIClipboardDialogListener.setTextContent(this.inputView.getText());
                    }
                } catch (RemoteException e) {
                }
                getWindow().setLayout(-2, -2);
            } else if (this.currentOrientation == 2) {
                try {
                    if (this.mIClipboardDialogListener != null) {
                        this.inputView.setText(this.mIClipboardDialogListener.getTextContent());
                    }
                } catch (RemoteException e2) {
                }
                if (this.mLandscapeListener != null) {
                    this.mIClipboardDialogListener = this.mLandscapeListener;
                }
                if (FtFeature.isFeatureSupport(32) || FtFeature.isFeatureSupport("vivo.hardware.holescreen")) {
                    int earHeight = FtDeviceInfo.getEarHeight(this.context);
                    this.clipboardcontent.setPadding(earHeight, 0, earHeight, 0);
                    VLog.v(TAG, "earheight = " + earHeight);
                }
                CharSequence text = this.inputView.getText();
                this.inputView.setFocusable(true);
                this.inputView.setFocusableInTouchMode(true);
                this.inputView.requestFocus();
                this.inputView.setSelection(text.length());
                this.inputRootView.setVisibility(0);
                getWindow().setLayout(-1, -1);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -1);
                this.clipboardcontent.setLayoutParams(layoutParams);
            }
        }
        boolean isMultiWindow = Settings.System.getInt(this.context.getContentResolver(), "in_multi_window", 0) == 1;
        if (this.isSupClipboard && orientation == 2 && !isMultiWindow) {
            if (FtFeature.isFeatureSupport(32) || FtFeature.isFeatureSupport("vivo.hardware.holescreen")) {
                int earHeight2 = FtDeviceInfo.getEarHeight(this.context);
                this.clipboardcontent.setPadding(earHeight2, 0, earHeight2, 0);
                VLog.v(TAG, "earheight = " + earHeight2);
            }
        }
    }

    private void adaptNavigation() {
        if (!FtFeature.isFeatureSupport(4)) {
            return;
        }
        SystemProperties.get("qemu.hw.mainkeys");
    }

    private static boolean checkMaterialYouOverlayEnable(Context context) {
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

    private static boolean isNightMode(Context context) {
        boolean nightmode = Settings.System.getInt(context.getContentResolver(), "vos_nightmode_state", 0) == 1;
        VLog.d(TAG, "nightMode: " + nightmode);
        return nightmode;
    }

    private static boolean isFosNightMode(Context context) {
        boolean nightmode = Settings.System.getInt(context.getContentResolver(), "vivo_nightmode_used", 0) == 1;
        return nightmode;
    }

    private void initFosFontSize() {
        if (IVigourTierConfig.S_FOS) {
            FontSizeLimitUtils.resetFontsizeIfneeded(this.context, this.editTextView, 5);
            FontSizeLimitUtils.resetFontsizeIfneeded(this.context, this.cancelTextView, 5);
            FontSizeLimitUtils.resetFontsizeIfneeded(this.context, this.titleTextView, 5);
            FontSizeLimitUtils.resetFontsizeIfneeded(this.context, this.detailText, 5);
            FontSizeLimitUtils.resetFontsizeIfneeded(this.context, this.mClipboardTitleDetail, 5);
            FontSizeLimitUtils.resetFontsizeIfneeded(this.context, this.inputDoneView, 5);
        }
    }

    private void initFosSystemColor() {
        int[] colorWheel;
        if (IVigourTierConfig.S_FOS && this.mThemeIconManager != null && this.mThemeIconManager.isEnableSystemColorMode() && (colorWheel = this.mThemeIconManager.getSystemColorWheelIntArray()) != null) {
            this.clipboardTitle = (RelativeLayout) findViewById(51183743);
            View divder = findViewById(51183717);
            if (!isFosNightMode(this.context)) {
                this.editTextView.setTextColor(colorWheel[2]);
                this.cancelTextView.setTextColor(colorWheel[2]);
                this.clipboardcontent.setBackgroundColor(colorWheel[13]);
                if (this.clipboardTitle != null) {
                    this.clipboardTitle.setBackgroundColor(colorWheel[14]);
                }
                if (divder != null) {
                    divder.setBackgroundColor(colorWheel[12]);
                }
                if (this.inputDoneView != null) {
                    this.inputDoneView.setTextColor(colorWheel[2]);
                    return;
                }
                return;
            }
            this.editTextView.setTextColor(colorWheel[1]);
            this.cancelTextView.setTextColor(colorWheel[1]);
            this.clipboardcontent.setBackgroundColor(getColorWithAlpha(0.6f, colorWheel[7]));
            if (this.clipboardTitle != null) {
                this.clipboardTitle.setBackgroundColor(colorWheel[5]);
            }
            if (divder != null) {
                divder.setBackgroundColor(colorWheel[6]);
            }
            if (this.inputDoneView != null) {
                this.inputDoneView.setTextColor(colorWheel[1]);
            }
        }
    }

    private int getColorWithAlpha(float alpha, int baseColor) {
        int a = Math.min(255, Math.max(0, (int) (255.0f * alpha))) << 24;
        int rgb = 16777215 & baseColor;
        return a + rgb;
    }

    private void addDetailContentToView(ScrollView scrollView, SuperClipboardDataAdapter adapter, int pos) throws Resources.NotFoundException {
        int i = 0;
        scrollView.setVisibility(0);
        this.detaiLinearLayout.removeAllViews();
        int type = adapter.getSupClipType(pos);
        float textSize = this.context.getResources().getDimension(51118531);
        Log.d("tag", "textSize: " + textSize);
        int i2 = 51183720;
        int i3 = 51183721;
        ViewGroup viewGroup = null;
        switch (type) {
            case 1:
                VivoSupTextClipData vivoSupTextClipData = (VivoSupTextClipData) adapter.getItem(pos);
                CharSequence textContent = vivoSupTextClipData.getText();
                TextView detailTextView = new TextView(this.context);
                detailTextView.setTextColor(this.context.getResources().getColor(50856182, null));
                detailTextView.setTextSize(0, textSize);
                if (textContent.length() > 2000) {
                    textContent = textContent.subSequence(0, 1999);
                }
                detailTextView.setMaxLines(15);
                detailTextView.setEllipsize(TextUtils.TruncateAt.END);
                detailTextView.setText(textContent);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
                this.detaiLinearLayout.addView(detailTextView, params);
                break;
            case 2:
                VivoSupHtmlClipData vivoSupHtmlClipData = (VivoSupHtmlClipData) adapter.getItem(pos);
                String htmlText = vivoSupHtmlClipData.getHtml();
                TextView detailTextView2 = new TextView(this.context);
                detailTextView2.setTextColor(this.context.getResources().getColor(50856182, null));
                detailTextView2.setTextSize(0, textSize);
                detailTextView2.setText(Html.fromHtml(htmlText, 0, new AnonymousClass18(detailTextView2, htmlText), null));
                LinearLayout.LayoutParams params2 = new LinearLayout.LayoutParams(-1, -2);
                this.detaiLinearLayout.addView(detailTextView2, params2);
                break;
            case 4:
                VivoSupImageClipData vivoSupImageClipData = (VivoSupImageClipData) adapter.getItem(pos);
                Uri uriContent = vivoSupImageClipData.getUri();
                final View detailView = LayoutInflater.from(this.context).inflate(50528530, (ViewGroup) null);
                String uriType = vivoSupImageClipData.getThumbnailType(this.context);
                if (uriType == null && this.mUserId > 0) {
                    uriType = vivoSupImageClipData.getThumbnailType(this.context.createContextAsUser(UserHandle.of(this.mUserId), 0));
                }
                if (uriType != null && uriType.contains("image/gif")) {
                    ImageView superClipboadGif = (ImageView) detailView.findViewById(51183720);
                    superClipboadGif.setVisibility(0);
                }
                final ImageView detailImageView = (ImageView) detailView.findViewById(51183721);
                VivoSupClipboardManager mVivoSupClipboardManager = VivoSupClipboardManager.getInstance(getContext(), this.mWorkHandler);
                mVivoSupClipboardManager.getBitmapFromUri(uriContent, this.mUserId, this.mServiceConnect, new VivoSupClipboardCallback() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.19
                    @Override // com.vivo.clipboard.VivoSupClipboardCallback
                    public void onBitmapResult(final IBinder binder) {
                        if (VivoSupClipConstans.DEBUG) {
                            VLog.d(VivoClipboardGridDialog.TAG, "onBitmapResult  binder:" + binder);
                        }
                        VivoClipboardGridDialog.this.mLoadImageHandler.post(new Runnable() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.19.1
                            @Override // java.lang.Runnable
                            public void run() throws RemoteException {
                                IVivoSupClipboardBitmapBinder iBitmapBinder = IVivoSupClipboardBitmapBinder.Stub.asInterface(binder);
                                Bitmap bitmap = null;
                                if (VivoClipboardGridDialog.this.mServiceConnect == null) {
                                    return;
                                }
                                try {
                                    bitmap = iBitmapBinder.getBitmap();
                                } catch (Exception e) {
                                    if (VivoSupClipConstans.DEBUG) {
                                        VLog.d(VivoClipboardGridDialog.TAG, "get Bitmap error: " + e.getMessage());
                                    }
                                }
                                int edgeWidth = VivoClipboardGridDialog.this.mMarginHorizontal + VivoClipboardGridDialog.this.mPaddingHorizontal;
                                int[] widhtAndHeight = VivoClipboardGridDialog.this.getDetailImgWidthAndHeight(VivoClipboardGridDialog.this.context, VivoClipboardGridDialog.this.clipboardcontent.getWidth(), edgeWidth, bitmap);
                                LinearLayout.LayoutParams params3 = new LinearLayout.LayoutParams(widhtAndHeight[0], widhtAndHeight[1]);
                                if (bitmap == null) {
                                    detailImageView.setBackground(VivoClipboardGridDialog.this.mDamagedDrawable);
                                } else {
                                    Drawable d = new BitmapDrawable(VivoClipboardGridDialog.this.context.getResources(), bitmap);
                                    detailImageView.setBackground(d);
                                }
                                VivoClipboardGridDialog.this.detaiLinearLayout.addView(detailView, params3);
                            }
                        });
                    }
                });
                break;
            case 8:
                VivoSupMulImageClipData vivoSupMulImageClipData = (VivoSupMulImageClipData) adapter.getItem(pos);
                ArrayList<Uri> imgList = vivoSupMulImageClipData.getUris();
                int i4 = 0;
                while (i4 < imgList.size()) {
                    Uri imgUri = imgList.get(i4);
                    final View detailView2 = LayoutInflater.from(this.context).inflate(50528532, viewGroup);
                    String uriType2 = vivoSupMulImageClipData.getUriType(this.context, imgUri);
                    if (uriType2 == null && this.mUserId > 0) {
                        uriType2 = vivoSupMulImageClipData.getUriType(this.context.createContextAsUser(UserHandle.of(this.mUserId), i), imgUri);
                    }
                    if (uriType2 != null && uriType2.contains("image/gif")) {
                        ImageView superClipboadGif2 = (ImageView) detailView2.findViewById(i2);
                        superClipboadGif2.setVisibility(i);
                    }
                    final ImageView detailImageView2 = (ImageView) detailView2.findViewById(i3);
                    VivoSupClipboardManager mVivoSupClipboardManager2 = VivoSupClipboardManager.getInstance(getContext(), this.mWorkHandler);
                    mVivoSupClipboardManager2.getBitmapFromUri(imgUri, this.mUserId, this.mServiceConnect, new VivoSupClipboardCallback() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.20
                        @Override // com.vivo.clipboard.VivoSupClipboardCallback
                        public void onBitmapResult(final IBinder binder) {
                            if (VivoSupClipConstans.DEBUG) {
                                VLog.d(VivoClipboardGridDialog.TAG, "onBitmapResult  binder:" + binder);
                            }
                            VivoClipboardGridDialog.this.mLoadImageHandler.post(new Runnable() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.20.1
                                @Override // java.lang.Runnable
                                public void run() throws RemoteException {
                                    IVivoSupClipboardBitmapBinder iBitmapBinder = IVivoSupClipboardBitmapBinder.Stub.asInterface(binder);
                                    Bitmap bitmap = null;
                                    if (VivoClipboardGridDialog.this.mServiceConnect == null) {
                                        return;
                                    }
                                    try {
                                        bitmap = iBitmapBinder.getBitmap();
                                    } catch (Exception e) {
                                        if (VivoSupClipConstans.DEBUG) {
                                            VLog.d(VivoClipboardGridDialog.TAG, "get Bitmap error: " + e.getMessage());
                                        }
                                    }
                                    int edgeWidth = VivoClipboardGridDialog.this.mMarginHorizontal + VivoClipboardGridDialog.this.mPaddingHorizontal;
                                    int[] widhtAndHeight = VivoClipboardGridDialog.this.getDetailImgWidthAndHeight(VivoClipboardGridDialog.this.context, VivoClipboardGridDialog.this.clipboardcontent.getWidth(), edgeWidth, bitmap);
                                    LinearLayout.LayoutParams params3 = new LinearLayout.LayoutParams(widhtAndHeight[0], widhtAndHeight[1]);
                                    if (VivoClipboardGridDialog.this.detaiLinearLayout.getChildCount() > 0) {
                                        params3.topMargin = VivoClipboardGridDialog.this.dp2px(2);
                                    }
                                    if (bitmap == null) {
                                        detailImageView2.setBackground(VivoClipboardGridDialog.this.mDamagedDrawable);
                                    } else {
                                        Drawable d = new BitmapDrawable(VivoClipboardGridDialog.this.context.getResources(), bitmap);
                                        detailImageView2.setBackground(d);
                                    }
                                    VivoClipboardGridDialog.this.detaiLinearLayout.addView(detailView2, params3);
                                }
                            });
                        }
                    });
                    i4++;
                    i = 0;
                    i2 = 51183720;
                    i3 = 51183721;
                    viewGroup = null;
                }
                break;
        }
    }

    /* renamed from: vivo.app.clipboard.VivoClipboardGridDialog$18, reason: invalid class name */
    class AnonymousClass18 implements Html.ImageGetter {
        final /* synthetic */ TextView val$detailTextView;
        final /* synthetic */ String val$htmlText;

        AnonymousClass18(TextView textView, String str) {
            this.val$detailTextView = textView;
            this.val$htmlText = str;
        }

        @Override // android.text.Html.ImageGetter
        public Drawable getDrawable(final String uriStr) {
            Drawable drawable = null;
            try {
                if (VivoClipboardGridDialog.this.mHtmlBitmapCache.get(uriStr) != null) {
                    Bitmap bitmap = (Bitmap) VivoClipboardGridDialog.this.mHtmlBitmapCache.get(uriStr);
                    drawable = new BitmapDrawable(VivoClipboardGridDialog.this.context.getResources(), bitmap);
                    int edgeWidth = VivoClipboardGridDialog.this.mMarginHorizontal + VivoClipboardGridDialog.this.mPaddingHorizontal;
                    int[] widthAndHeight = VivoClipboardGridDialog.this.getDetailImgWidthAndHeight(VivoClipboardGridDialog.this.context, VivoClipboardGridDialog.this.clipboardcontent.getWidth(), edgeWidth, bitmap);
                    drawable.setBounds(0, 0, widthAndHeight[0], widthAndHeight[1]);
                } else {
                    VivoSupClipboardManager mVivoSupClipboardManager = VivoSupClipboardManager.getInstance(VivoClipboardGridDialog.this.context, VivoClipboardGridDialog.this.mWorkHandler);
                    mVivoSupClipboardManager.getBitmapFromUri(Uri.parse(uriStr), VivoClipboardGridDialog.this.mUserId, VivoClipboardGridDialog.this.mServiceConnect, new VivoSupClipboardCallback() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.18.1
                        @Override // com.vivo.clipboard.VivoSupClipboardCallback
                        public void onBitmapResult(final IBinder binder) {
                            if (VivoSupClipConstans.DEBUG) {
                                VLog.d(VivoClipboardGridDialog.TAG, "onBitmapResult  binder:" + binder);
                            }
                            VivoClipboardGridDialog.this.mLoadImageHandler.post(new Runnable() { // from class: vivo.app.clipboard.VivoClipboardGridDialog.18.1.1
                                @Override // java.lang.Runnable
                                public void run() throws RemoteException {
                                    IVivoSupClipboardBitmapBinder iBitmapBinder = IVivoSupClipboardBitmapBinder.Stub.asInterface(binder);
                                    Bitmap bitmap2 = null;
                                    if (VivoClipboardGridDialog.this.mServiceConnect == null) {
                                        return;
                                    }
                                    try {
                                        bitmap2 = iBitmapBinder.getBitmap();
                                    } catch (Exception e) {
                                        if (VivoSupClipConstans.DEBUG) {
                                            VLog.d(VivoClipboardGridDialog.TAG, "get Bitmap error: " + e.getMessage());
                                        }
                                    }
                                    if (bitmap2 != null) {
                                        VivoClipboardGridDialog.this.mHtmlBitmapCache.put(uriStr, bitmap2);
                                        AnonymousClass18.this.val$detailTextView.setText(Html.fromHtml(AnonymousClass18.this.val$htmlText, 0, VivoClipboardGridDialog.this.imgGetter, null));
                                    }
                                }
                            });
                        }
                    });
                }
            } catch (Exception e) {
                VLog.v(VivoClipboardGridDialog.TAG, "parse bitmap occurs error " + e);
            }
            return drawable;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int[] getDetailImgWidthAndHeight(Context context, int parentWidth, int margin, Bitmap bitmap) {
        int[] widthAndHeight = new int[2];
        widthAndHeight[0] = parentWidth - margin;
        if (bitmap != null && bitmap.getWidth() != 0) {
            widthAndHeight[1] = (int) (((widthAndHeight[0] * 1.0f) / bitmap.getWidth()) * bitmap.getHeight());
        } else if (this.mDamagedDrawable != null && this.mDamagedDrawable.getIntrinsicWidth() != 0) {
            widthAndHeight[1] = (int) (((widthAndHeight[0] * 1.0f) / this.mDamagedDrawable.getIntrinsicWidth()) * this.mDamagedDrawable.getIntrinsicHeight());
        }
        return widthAndHeight;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean deleteSupClipboardItem(SuperClipboardDataAdapter adapter) {
        if (!this.isSupClipboard) {
            return false;
        }
        adapter.deleteUnLockedItem();
        this.mGridView.clearChoices();
        this.mGridView.invalidate();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int dp2px(int dp) {
        float density = Resources.getSystem().getDisplayMetrics().density;
        return (int) ((dp * density) + 0.5f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public CharSequence limitShowTextLength(CharSequence text) {
        if (text != null && text.length() > 200) {
            return text.subSequence(0, 199);
        }
        return text;
    }
}
