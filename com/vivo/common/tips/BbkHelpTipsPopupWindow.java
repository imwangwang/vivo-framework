package com.vivo.common.tips;

import android.content.Context;
import android.graphics.PointF;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Size;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.PathInterpolator;
import android.view.animation.ScaleAnimation;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import android.widget.TextView;
import org.xmlpull.v1.XmlPullParser;

/* loaded from: classes.dex */
public class BbkHelpTipsPopupWindow extends PopupWindow {
    private static final int CLOSE_POPUP = 0;
    private BbkHelpTipsLayout mBbkTips;
    private RelativeLayout mBbkTipsContent;
    private View mContentView;
    private Context mContext;
    private ViewTreeObserver mObserver;
    private ViewTreeObserver.OnWindowAttachListener mOnWindowAttachListener;
    private boolean mIsExitAimation = false;
    private Handler mHandler = new Handler(Looper.getMainLooper()) { // from class: com.vivo.common.tips.BbkHelpTipsPopupWindow.4
        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case 0:
                    BbkHelpTipsPopupWindow.this.dismiss();
                    break;
            }
        }
    };

    public BbkHelpTipsPopupWindow(Context context) {
        this.mContentView = null;
        this.mBbkTips = null;
        this.mBbkTipsContent = null;
        this.mObserver = null;
        this.mOnWindowAttachListener = null;
        this.mContext = context;
        this.mContentView = LayoutInflater.from(this.mContext).inflate(50528544, (ViewGroup) null, false);
        this.mBbkTips = (BbkHelpTipsLayout) this.mContentView.findViewById(51184016);
        this.mBbkTipsContent = (RelativeLayout) this.mContentView.findViewById(51184015);
        this.mBbkTips.setContentBackground();
        setHeight(-2);
        setWidth(-2);
        setOutsideTouchable(true);
        setFocusable(true);
        setBackgroundDrawable(new ColorDrawable(0));
        setContentView(this.mContentView);
        setAnimationStyle(0);
        this.mObserver = this.mContentView.getViewTreeObserver();
        this.mOnWindowAttachListener = new ViewTreeObserver.OnWindowAttachListener() { // from class: com.vivo.common.tips.BbkHelpTipsPopupWindow.1
            @Override // android.view.ViewTreeObserver.OnWindowAttachListener
            public void onWindowAttached() {
                BbkHelpTipsPopupWindow.this.mContentView.postDelayed(new Runnable() { // from class: com.vivo.common.tips.BbkHelpTipsPopupWindow.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        BbkHelpTipsPopupWindow.this.prepareEnterAnimation();
                    }
                }, 36L);
            }

            @Override // android.view.ViewTreeObserver.OnWindowAttachListener
            public void onWindowDetached() {
            }
        };
        this.mObserver.addOnWindowAttachListener(this.mOnWindowAttachListener);
    }

    public View addView(View view) {
        this.mBbkTipsContent.removeAllViews();
        this.mBbkTipsContent.addView(view);
        return view;
    }

    public View addView(int resId) {
        View view = LayoutInflater.from(this.mContext).inflate((XmlPullParser) this.mContext.getResources().getLayout(resId), (ViewGroup) null, false);
        addView(view);
        return view;
    }

    public View setText(int resId) {
        View view = LayoutInflater.from(this.mContext).inflate((XmlPullParser) this.mContext.getResources().getLayout(50528543), (ViewGroup) null, false);
        TextView tv = (TextView) view.findViewById(51184038);
        if (tv != null) {
            tv.setText(resId);
        }
        addView(view);
        return view;
    }

    public View setText(String text) {
        View view = LayoutInflater.from(this.mContext).inflate((XmlPullParser) this.mContext.getResources().getLayout(50528543), (ViewGroup) null, false);
        TextView tv = (TextView) view.findViewById(51184038);
        if (tv != null) {
            tv.setText(text);
        }
        addView(view);
        return view;
    }

    public void setArrowWidth(int width) {
        if (this.mBbkTips != null) {
            this.mBbkTips.setArrowWidth(width);
        }
    }

    public int getArrowWidth() {
        if (this.mBbkTips != null) {
            return this.mBbkTips.getArrowWidth();
        }
        return 0;
    }

    public void setArrowHeight(int height) {
        if (this.mBbkTips != null) {
            this.mBbkTips.setArrowHeight(height);
        }
    }

    public int getArrowHeight() {
        if (this.mBbkTips != null) {
            return this.mBbkTips.getArrowHeight();
        }
        return 0;
    }

    public void setArrowGravity(int gravity) {
        if (this.mBbkTips != null) {
            this.mBbkTips.setArrowGravity(gravity);
        }
    }

    public Size getContentSize() {
        if (this.mBbkTips != null) {
            return this.mBbkTips.getContentSize();
        }
        return null;
    }

    public void setArrowOffset(int offset) {
        if (this.mBbkTips != null) {
            this.mBbkTips.setArrowOffset(offset);
        }
    }

    public void setBackgroundColor(int color) {
        if (this.mBbkTips != null) {
            this.mBbkTips.setBackgroundColor(color);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void prepareEnterAnimation() {
        enterAnimation();
    }

    private void enterAnimation() {
        if (this.mBbkTips != null) {
            PointF point = this.mBbkTips.getArrowTopPoint();
            ScaleAnimation scale = new ScaleAnimation(0.8f, 1.0f, 0.8f, 1.0f, 0, point.x, 0, point.y);
            scale.setDuration(300L);
            scale.setInterpolator(new PathInterpolator(0.28f, 0.85f, 0.3f, 1.0f));
            scale.setAnimationListener(new Animation.AnimationListener() { // from class: com.vivo.common.tips.BbkHelpTipsPopupWindow.2
                @Override // android.view.animation.Animation.AnimationListener
                public void onAnimationStart(Animation animation) {
                    BbkHelpTipsPopupWindow.this.mBbkTips.setVisibility(0);
                }

                @Override // android.view.animation.Animation.AnimationListener
                public void onAnimationEnd(Animation animation) {
                }

                @Override // android.view.animation.Animation.AnimationListener
                public void onAnimationRepeat(Animation animation) {
                }
            });
            AlphaAnimation alpha = new AlphaAnimation(0.0f, 1.0f);
            alpha.setDuration(300L);
            alpha.setInterpolator(new PathInterpolator(0.28f, 0.85f, 0.3f, 1.0f));
            AnimationSet animations = new AnimationSet(false);
            animations.addAnimation(scale);
            animations.addAnimation(alpha);
            this.mBbkTips.startAnimation(animations);
        }
    }

    private void exitAnimation() {
        if (this.mBbkTips != null) {
            PointF point = this.mBbkTips.getArrowTopPoint();
            ScaleAnimation scale = new ScaleAnimation(1.0f, 0.8f, 1.0f, 0.8f, 0, point.x, 0, point.y);
            scale.setDuration(300L);
            scale.setInterpolator(new PathInterpolator(0.25f, 0.1f, 0.25f, 0.1f));
            scale.setAnimationListener(new Animation.AnimationListener() { // from class: com.vivo.common.tips.BbkHelpTipsPopupWindow.3
                @Override // android.view.animation.Animation.AnimationListener
                public void onAnimationStart(Animation animation) {
                }

                @Override // android.view.animation.Animation.AnimationListener
                public void onAnimationEnd(Animation animation) {
                    BbkHelpTipsPopupWindow.super.dismiss();
                    BbkHelpTipsPopupWindow.this.mIsExitAimation = false;
                }

                @Override // android.view.animation.Animation.AnimationListener
                public void onAnimationRepeat(Animation animation) {
                }
            });
            AlphaAnimation alpha = new AlphaAnimation(1.0f, 0.0f);
            alpha.setDuration(300L);
            alpha.setInterpolator(new PathInterpolator(0.25f, 0.1f, 0.25f, 0.1f));
            AnimationSet animations = new AnimationSet(false);
            animations.addAnimation(scale);
            animations.addAnimation(alpha);
            this.mBbkTips.startAnimation(animations);
        }
    }

    @Override // android.widget.PopupWindow
    public void dismiss() {
        this.mHandler.removeMessages(0);
        if (!this.mIsExitAimation) {
            this.mIsExitAimation = true;
            exitAnimation();
        }
    }

    public void dismissDelay(long delay) {
        this.mHandler.sendEmptyMessageDelayed(0, delay);
    }
}
