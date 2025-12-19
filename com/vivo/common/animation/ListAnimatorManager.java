package com.vivo.common.animation;

import android.animation.Animator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.view.IVivoView;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.PathInterpolator;
import android.widget.IVigourTierConfig;
import android.widget.ListView;
import android.widget.MultiSelectionUtil;
import com.vivo.common.utils.VLog;
import com.vivo.internal.R;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
public class ListAnimatorManager {
    private static final int AM_INTERAVAL = 350;
    public static final int STATE_IN_CHECK = 4098;
    public static final int STATE_IN_HIDEN_CHECK_AM = 4099;
    public static final int STATE_IN_NORMAL = 4096;
    public static final int STATE_IN_SHOW_CHECK_AM = 4097;
    private static final String TAG = "ListAnimatorManager";
    private static final int mAlphaInteraval = 200;
    private final int AM_INTERAVAL_LEGACY;
    private boolean isEnable;
    private boolean isPadOs3;
    private ValueAnimator mAlphaAnimator;
    PathInterpolator mAlphaInterpolator;
    private ValueAnimator.AnimatorUpdateListener mAlphaUpdateListener;
    private ValueAnimator mAnimator;
    private Context mContext;
    private ArrayList<IListEditControl> mControlSet;
    private float mCurrentProgess;
    private int mDrawableID;
    private Animator.AnimatorListener mHidenListener;
    private IListControlHook mIListControlHook;
    private int mLeft;
    private ListView mListView;
    private boolean mLtoR;
    private IVivoView.OnMultiSelectionTouchListener mMultiSelectionTouchListener;
    private MultiSelectionUtil mMultiSelectionUtil;
    private int mRight;
    private Animator.AnimatorListener mShowListener;
    private int mState;
    private int mStyle;
    private int mTop;
    private View.OnTouchListener mTouchListener;
    PathInterpolator mTranXInterpolator;
    private ValueAnimator.AnimatorUpdateListener mUpdateListener;

    public interface IListControlHook {
        void onAmProgress(float f, boolean z);

        void onAnimationEnd(boolean z);

        void onAnimationStart(boolean z);

        void onInitalListEditControl(ListEditControl listEditControl, View view);
    }

    public interface MultiSelectionPositionListener {
        void onSelectedPosition(List<Integer> list, boolean z);
    }

    public ListAnimatorManager(Context context, int sytle) throws Resources.NotFoundException {
        this.mControlSet = new ArrayList<>();
        this.mState = 4096;
        this.mCurrentProgess = 0.0f;
        this.isPadOs3 = IVigourTierConfig.PAD_OS_3_0;
        this.mTranXInterpolator = new PathInterpolator(0.2f, 0.2f, 0.2f, 1.0f);
        this.mAlphaInterpolator = new PathInterpolator(0.33f, 0.0f, 0.67f, 1.0f);
        this.mLeft = 0;
        this.mRight = 0;
        this.mTop = -1;
        this.mLtoR = true;
        this.mStyle = -1;
        this.AM_INTERAVAL_LEGACY = 300;
        this.mMultiSelectionTouchListener = new IVivoView.OnMultiSelectionTouchListener() { // from class: com.vivo.common.animation.ListAnimatorManager.1
            public boolean onMultiSelectionTouch(View v, MotionEvent event) {
                return ListAnimatorManager.this.mMultiSelectionUtil != null && ListAnimatorManager.this.mMultiSelectionUtil.onTouch(v, event);
            }
        };
        this.mShowListener = new Animator.AnimatorListener() { // from class: com.vivo.common.animation.ListAnimatorManager.2
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animation) {
                if (ListAnimatorManager.this.isEnable) {
                    int mListViewWidth = ListAnimatorManager.this.mListView.getWidth();
                    int mDrawableWidth = ListAnimatorManager.this.mContext.getDrawable(ListAnimatorManager.this.mDrawableID).mutate().getIntrinsicWidth();
                    if (!ListAnimatorManager.this.mListView.isLayoutRtl()) {
                        int fromX = ListAnimatorManager.this.mLeft;
                        int toX = ListAnimatorManager.this.mLeft + mDrawableWidth;
                        ListAnimatorManager.this.mMultiSelectionUtil.setRange(fromX, toX);
                    } else {
                        int fromX2 = mListViewWidth - mDrawableWidth;
                        ListAnimatorManager.this.mMultiSelectionUtil.setRange(fromX2, mListViewWidth);
                    }
                }
                ListAnimatorManager.this.mListView.setChoiceMode(2);
                ListAnimatorManager.this.mIListControlHook.onAnimationStart(true);
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animation) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                ListAnimatorManager.this.mState = 4098;
                ListAnimatorManager.this.mIListControlHook.onAnimationEnd(true);
                if (ListAnimatorManager.this.isEnable) {
                    ListAnimatorManager.this.mMultiSelectionUtil.setEditMode(true);
                }
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animation) {
            }
        };
        this.mHidenListener = new Animator.AnimatorListener() { // from class: com.vivo.common.animation.ListAnimatorManager.3
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animation) {
                ListAnimatorManager.this.mIListControlHook.onAnimationStart(false);
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animation) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                ListAnimatorManager.this.mState = 4096;
                ListAnimatorManager.this.reset();
                ListAnimatorManager.this.mIListControlHook.onAnimationEnd(false);
                if (ListAnimatorManager.this.isEnable) {
                    ListAnimatorManager.this.mMultiSelectionUtil.setEditMode(false);
                }
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animation) {
            }
        };
        this.mUpdateListener = new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.animation.ListAnimatorManager.4
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                float value = ((Float) animation.getAnimatedValue()).floatValue();
                ListAnimatorManager.this.mCurrentProgess = value;
                ListAnimatorManager.this.updateUIProgress(value);
                if (ListAnimatorManager.this.mIListControlHook != null) {
                    ListAnimatorManager.this.mIListControlHook.onAmProgress(value, ListAnimatorManager.this.mState != 4099);
                }
            }
        };
        this.mAlphaUpdateListener = new ValueAnimator.AnimatorUpdateListener() { // from class: com.vivo.common.animation.ListAnimatorManager.5
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                Iterator it = ListAnimatorManager.this.mControlSet.iterator();
                while (it.hasNext()) {
                    IListEditControl listEditControl = (IListEditControl) it.next();
                    listEditControl.getEditControl().setAlpha(((Integer) animation.getAnimatedValue()).intValue());
                }
            }
        };
        this.mStyle = sytle;
        this.mContext = context;
        if (this.mStyle == 0) {
            TypedArray a = this.mContext.obtainStyledAttributes(R.styleable.VivoTheme);
            this.mStyle = a.getResourceId(28, 51314981);
            a.recycle();
        }
        TypedArray a2 = this.mContext.obtainStyledAttributes(this.mStyle, R.styleable.EditorMode);
        this.mLeft = a2.getDimensionPixelSize(1, 0);
        this.mRight = a2.getDimensionPixelSize(3, 0);
        this.mTop = a2.getDimensionPixelSize(4, -1);
        this.mLtoR = a2.getBoolean(2, true);
        this.mDrawableID = a2.getResourceId(0, 50464352);
        a2.recycle();
        if (this.isPadOs3) {
            this.mTranXInterpolator = new PathInterpolator(0.28f, 0.4f, 0.2f, 1.0f);
        }
    }

    public ListAnimatorManager(Context context) {
        this(context, 0);
    }

    private void Log(String str) {
        VLog.d(TAG, str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reset() {
        this.mListView.clearChoices();
        this.mListView.setChoiceMode(0);
        int size = this.mControlSet.size();
        for (int i = 0; i < size; i++) {
            IListEditControl iControl = this.mControlSet.get(i);
            iControl.getEditControl().setChecked(false);
        }
    }

    private void addListEditControl(IListEditControl control) {
        int size = this.mControlSet.size();
        for (int i = 0; i < size; i++) {
            if (this.mControlSet.get(i).equals(control)) {
                return;
            }
        }
        this.mControlSet.add(control);
    }

    private void updateListValidItem(View skipView) {
        int size = this.mControlSet.size();
        int i = 0;
        while (i < size) {
            View view = (View) this.mControlSet.get(i);
            if (view.equals(skipView)) {
                i++;
            } else if (this.mListView.indexOfChild(view) == -1) {
                size--;
                this.mControlSet.remove(i);
            } else {
                i++;
            }
        }
    }

    public void setListView(ListView listView) {
        this.mListView = listView;
        this.mMultiSelectionUtil = new MultiSelectionUtil(this.mListView);
    }

    public void switchToEditModel() {
        if (this.mState != 4096) {
            return;
        }
        if (this.isEnable) {
            this.mListView.setOnMultiSelectionListener(this.mMultiSelectionTouchListener);
        }
        this.mAnimator = ValueAnimator.ofFloat(0.0f, 1.0f);
        this.mAnimator.setInterpolator(this.mTranXInterpolator);
        this.mAnimator.setDuration(350L);
        this.mAnimator.addListener(this.mShowListener);
        this.mAnimator.addUpdateListener(this.mUpdateListener);
        this.mAnimator.start();
        if (this.isPadOs3) {
            this.mAlphaAnimator = ValueAnimator.ofInt(0, 255);
            this.mAlphaAnimator.setInterpolator(this.mAlphaInterpolator);
            this.mAlphaAnimator.setDuration(200L);
            this.mAlphaAnimator.setStartDelay(100L);
            this.mAlphaAnimator.addUpdateListener(this.mAlphaUpdateListener);
            this.mAlphaAnimator.start();
        }
        this.mState = 4097;
    }

    public void switchToEditModelDirectly() {
        if (this.mState != 4096) {
            return;
        }
        this.mCurrentProgess = 1.0f;
        updateUIProgress(1.0f);
        if (this.mIListControlHook != null) {
            this.mIListControlHook.onAmProgress(1.0f, true);
        }
        this.mListView.setChoiceMode(2);
        this.mState = 4098;
    }

    public void swtichToNormal() {
        if (this.mState != 4098) {
            return;
        }
        this.mAnimator = ValueAnimator.ofFloat(1.0f, 0.0f);
        this.mAnimator.setInterpolator(this.mTranXInterpolator);
        this.mAnimator.setDuration(350L);
        this.mAnimator.addListener(this.mHidenListener);
        this.mAnimator.addUpdateListener(this.mUpdateListener);
        this.mAnimator.start();
        if (this.isPadOs3) {
            this.mAlphaAnimator = ValueAnimator.ofInt(255, 0);
            this.mAlphaAnimator.setInterpolator(this.mAlphaInterpolator);
            this.mAlphaAnimator.setDuration(200L);
            this.mAlphaAnimator.addUpdateListener(this.mAlphaUpdateListener);
            this.mAlphaAnimator.start();
        }
        this.mState = 4099;
    }

    public void switchToNormalDirectly() {
        if (this.mState != 4098) {
            return;
        }
        this.mCurrentProgess = 0.0f;
        updateUIProgress(0.0f);
        if (this.mIListControlHook != null) {
            this.mIListControlHook.onAmProgress(0.0f, false);
        }
        reset();
        this.mState = 4096;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public void updateControlList(View view) {
        if (view instanceof IListEditControl) {
            IListEditControl control = (IListEditControl) view;
            addListEditControl(control);
            control.getEditControl().clearAnimateChildView();
            if (!control.getEditControl().isInit()) {
                control.getEditControl().init(this.mContext.getDrawable(this.mDrawableID).mutate(), this.mLeft, this.mTop, this.mRight, this.mLtoR);
            }
            if (this.mIListControlHook != null) {
                this.mIListControlHook.onInitalListEditControl(control.getEditControl(), view);
            }
            control.getEditControl().setLayoutRtl(this.mListView.isLayoutRtl());
            control.getEditControl().onAnimateUpdate(this.mCurrentProgess);
            updateListValidItem(view);
            return;
        }
        Log("Exception: updateControlList--  the item is not IListEditControl type");
    }

    public void endCurrentAnimate() {
        if (this.mAnimator != null && this.mAnimator.isRunning()) {
            this.mAnimator.end();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateUIProgress(float p) {
        int size = this.mControlSet.size();
        for (int i = 0; i < size; i++) {
            this.mControlSet.get(i).getEditControl().onAnimateUpdate(p);
        }
    }

    public int getListState() {
        return this.mState;
    }

    public void setListControlHook(IListControlHook hook) {
        this.mIListControlHook = hook;
    }

    public void setCheckLeftPadding(int padding) {
        this.mLeft = padding;
    }

    public void setCheckRightPadding(int padding) {
        this.mRight = padding;
    }

    public void setCheckTopPadding(int padding) {
        this.mTop = padding;
    }

    public void setCheckAlignLeft(boolean value) {
        this.mLtoR = value;
    }

    public void setCheckDrawable(int resId) {
        this.mDrawableID = resId;
    }

    public void setMultiSelectionEnable(boolean isEnable) {
        this.mMultiSelectionUtil.setMultiSelectionEnable(isEnable);
        this.isEnable = isEnable;
    }

    public void setOnMultiSelectionPositionListener(MultiSelectionPositionListener linstner) {
        this.mMultiSelectionUtil.setOnMultiSelectionPositionListener(linstner);
    }
}
