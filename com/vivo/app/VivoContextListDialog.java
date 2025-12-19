package com.vivo.app;

import android.app.Dialog;
import android.content.Context;
import android.database.ContentObserver;
import android.os.Handler;
import android.provider.Settings;
import android.view.IWindowManager;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.WindowManagerGlobal;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.vivo.common.utils.VLog;
import java.lang.reflect.Method;
import java.util.ArrayList;
import vivo.util.VivoThemeUtil;

/* loaded from: classes.dex */
public class VivoContextListDialog extends Dialog {
    private static final String TAG = "VivoContextListDialog";
    private Button mBtnBottom;
    private ContentObserver mContentObserver;
    private Context mContext;
    private float mDensity;
    private Handler mDismissHandler;
    private Runnable mDismissNavBarBg;
    private Runnable mHideNavBarBg;
    private ArrayList<String> mItems;
    private boolean mLastDocked;
    private View.OnLayoutChangeListener mLayoutChangeListener;
    private ContextListAdapter mListAdapter;
    private ListView mListView;
    private View mNavBarBg;
    private boolean mNavBarDismiss;
    private boolean mNavBarHide;
    private int mNavDismissDuration;
    private AdapterView.OnItemClickListener mOnItemClickListener;
    private View mRootView;
    private FrameLayout mTitleRoot;
    private TextView mTitleView;
    private Dialog mVivoContextListDialog;
    private WindowManager mWindowManager;

    public VivoContextListDialog(Context context, ArrayList<String> items) {
        super(context, VivoThemeUtil.getSystemThemeStyle(VivoThemeUtil.ThemeType.CONTEXT_MENU_DIALOG));
        this.mHideNavBarBg = new Runnable() { // from class: com.vivo.app.VivoContextListDialog.1
            @Override // java.lang.Runnable
            public void run() {
                if (VivoContextListDialog.this.mNavBarBg != null) {
                    VivoContextListDialog.this.mNavBarBg.setVisibility(8);
                } else {
                    VLog.e(VivoContextListDialog.TAG, "hideNavBarBg invalidate");
                }
            }
        };
        this.mDismissNavBarBg = new Runnable() { // from class: com.vivo.app.VivoContextListDialog.2
            @Override // java.lang.Runnable
            public void run() {
                VivoContextListDialog.this.removeNavBarBg();
            }
        };
        this.mItems = items;
        this.mNavDismissDuration = context.getResources().getInteger(50987023);
        this.mDensity = context.getResources().getDisplayMetrics().density;
        this.mWindowManager = (WindowManager) getContext().getSystemService("window");
        this.mDismissHandler = new Handler();
        this.mLayoutChangeListener = new WindowLayoutChangedListener();
        initVivoContextListDialog(context);
        this.mContentObserver = new VivoContextListDialogObserver();
        this.mContext = context;
        this.mContext.getContentResolver().registerContentObserver(Settings.System.getUriFor("vivo_nightmode_used"), true, this.mContentObserver);
    }

    private void initVivoContextListDialog(Context context) {
        Window window = getWindow();
        window.requestFeature(1);
        setContentView(50528302);
        window.setGravity(80);
        this.mRootView = findViewById(51183759);
        this.mTitleView = (TextView) findViewById(51183760);
        this.mListView = (ListView) findViewById(51183755);
        this.mTitleRoot = (FrameLayout) findViewById(51183758);
        this.mTitleRoot.setVisibility(8);
        this.mBtnBottom = (Button) findViewById(51183666);
        if (this.mBtnBottom != null) {
            this.mBtnBottom.setOnClickListener(new View.OnClickListener() { // from class: com.vivo.app.VivoContextListDialog.3
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    VivoContextListDialog.this.dismiss();
                }
            });
        }
        getWindow().setSoftInputMode(34);
        setCancelable(true);
        setCanceledOnTouchOutside(true);
        this.mListAdapter = new ContextListAdapter();
        this.mListView.setAdapter((ListAdapter) this.mListAdapter);
        this.mListView.setOnItemClickListener(this.mOnItemClickListener);
        this.mVivoContextListDialog = this;
    }

    private void initNavigationBarBackground() {
        this.mLastDocked = isInSplitMode();
        int flags = this.mLastDocked ? 65792 : 65792 | Integer.MIN_VALUE;
        Window window = getWindow();
        window.addFlags(flags);
        window.getDecorView().setOnApplyWindowInsetsListener(new WindowInsetsListener());
        window.getDecorView().addOnLayoutChangeListener(this.mLayoutChangeListener);
    }

    @Override // android.app.Dialog
    public void show() {
        if (this.mNavBarBg != null) {
            this.mNavBarHide = false;
            this.mNavBarDismiss = false;
            this.mNavBarBg.setVisibility(0);
        }
        super.show();
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        if (isShowing() && this.mNavBarBg != null && !this.mNavBarDismiss) {
            this.mNavBarDismiss = true;
            this.mDismissHandler.removeCallbacks(this.mHideNavBarBg);
            this.mDismissHandler.postDelayed(this.mDismissNavBarBg, this.mNavDismissDuration);
        }
        getWindow().getDecorView().removeOnLayoutChangeListener(this.mLayoutChangeListener);
        super.dismiss();
    }

    @Override // android.app.Dialog
    public void hide() {
        if (isShowing() && this.mNavBarBg != null && !this.mNavBarHide) {
            this.mNavBarHide = true;
            this.mDismissHandler.postDelayed(this.mHideNavBarBg, this.mNavDismissDuration);
        }
        super.hide();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeNavBarBg() {
        if (this.mNavBarBg != null && this.mNavBarBg.getParent() != null) {
            this.mWindowManager.removeView(this.mNavBarBg);
            this.mNavBarBg = null;
        } else {
            VLog.e(TAG, "dismissNavBarBg invalidate");
        }
    }

    public void setTitle(String title) {
        this.mTitleRoot.setVisibility(0);
        this.mTitleView.setText(title);
    }

    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {
        this.mOnItemClickListener = listener;
        this.mListView.setOnItemClickListener(this.mOnItemClickListener);
    }

    private class ContextListAdapter extends BaseAdapter {
        private ContextListAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            if (VivoContextListDialog.this.mItems != null) {
                return VivoContextListDialog.this.mItems.size();
            }
            return 0;
        }

        @Override // android.widget.Adapter
        public String getItem(int position) {
            return (String) VivoContextListDialog.this.mItems.get(position);
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return position;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = VivoContextListDialog.this.getLayoutInflater().inflate(50528303, parent, false);
            }
            if (convertView instanceof TextView) {
                ((TextView) convertView).setText(getItem(position));
            } else {
                TextView text = (TextView) convertView.findViewById(51184017);
                if (text != null) {
                    text.setText(getItem(position));
                }
            }
            return convertView;
        }

        @Override // android.widget.BaseAdapter
        public void notifyDataSetChanged() {
            super.notifyDataSetChanged();
        }
    }

    private class WindowInsetsListener implements View.OnApplyWindowInsetsListener {
        private WindowInsetsListener() {
        }

        @Override // android.view.View.OnApplyWindowInsetsListener
        public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
            int leftInset = insets.getSystemWindowInsetLeft();
            int rightInset = insets.getSystemWindowInsetRight();
            int bottomInset = insets.getSystemWindowInsetBottom();
            boolean showNavBar = true;
            boolean navBarLeft = bottomInset == 0 && leftInset > 0;
            boolean navBarRight = bottomInset == 0 && rightInset > 0;
            if (!navBarLeft && !navBarRight && bottomInset <= 0) {
                showNavBar = false;
            }
            if (!showNavBar) {
                VivoContextListDialog.this.removeNavBarBg();
                return v.onApplyWindowInsets(insets);
            }
            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            lp.flags |= -2147483384;
            if (navBarLeft) {
                lp.width = leftInset;
                lp.height = -1;
                lp.gravity = 3;
            } else if (navBarRight) {
                lp.width = rightInset;
                lp.height = -1;
                lp.gravity = 5;
            } else {
                lp.width = -1;
                lp.height = bottomInset;
                lp.gravity = 80;
            }
            if (VivoContextListDialog.this.mNavBarBg != null) {
                VivoContextListDialog.this.mWindowManager.removeView(VivoContextListDialog.this.mNavBarBg);
            } else {
                VivoContextListDialog.this.mNavBarBg = new View(VivoContextListDialog.this.getContext());
            }
            VivoContextListDialog.this.mNavBarHide = false;
            VivoContextListDialog.this.mNavBarDismiss = false;
            VivoContextListDialog.this.mNavBarBg.setBackgroundColor(VivoContextListDialog.this.getWindow().getNavigationBarColor());
            VivoContextListDialog.this.mWindowManager.addView(VivoContextListDialog.this.mNavBarBg, lp);
            return v.onApplyWindowInsets(insets);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isInSplitMode() throws NoSuchMethodException, SecurityException {
        int docked;
        try {
            IWindowManager windowManager = WindowManagerGlobal.getWindowManagerService();
            Class windowManagerCls = windowManager.getClass();
            Method method = windowManagerCls.getDeclaredMethod("getDockedStackSide", new Class[0]);
            docked = ((Integer) method.invoke(windowManager, new Object[0])).intValue();
        } catch (Exception e) {
            docked = -1;
            VLog.w(TAG, "Failed to get dock side: " + e);
        }
        return docked >= 0;
    }

    private class WindowLayoutChangedListener implements View.OnLayoutChangeListener {
        private WindowLayoutChangedListener() {
        }

        @Override // android.view.View.OnLayoutChangeListener
        public void onLayoutChange(View v, int left, int top, int right, int bottom, int oldLeft, int oldTop, int oldRight, int oldBottom) throws NoSuchMethodException, SecurityException {
            boolean docked = VivoContextListDialog.this.isInSplitMode();
            if (VivoContextListDialog.this.mLastDocked != docked) {
                if (docked) {
                    VivoContextListDialog.this.getWindow().clearFlags(Integer.MIN_VALUE);
                } else {
                    VivoContextListDialog.this.getWindow().addFlags(Integer.MIN_VALUE);
                }
            }
            VivoContextListDialog.this.mLastDocked = docked;
        }
    }

    private class VivoContextListDialogObserver extends ContentObserver {
        public VivoContextListDialogObserver() {
            super(new Handler());
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange) {
            VivoContextListDialog.this.mVivoContextListDialog.dismiss();
        }
    }

    @Override // android.app.Dialog, android.view.Window.Callback
    public void onDetachedFromWindow() {
        if (this.mContext != null && this.mContentObserver != null) {
            this.mContext.getContentResolver().unregisterContentObserver(this.mContentObserver);
        }
        super.onDetachedFromWindow();
    }
}
