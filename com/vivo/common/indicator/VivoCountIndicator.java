package com.vivo.common.indicator;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LevelListDrawable;
import android.os.Handler;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.common.utils.VLog;
import com.vivo.internal.R;

/* loaded from: classes.dex */
public class VivoCountIndicator extends LinearLayout {
    private static final int ANIM_DURATION = 800;
    private static final boolean DEBUG = false;
    private static final String TAG = "VivoCountIndicator";
    private int MAX_ANALOG_COUNT;
    private Drawable mActiveIndicator;
    private boolean mAnalogIndicator;
    private LinearLayout mAnalogIndicatorContainer;
    private Context mContext;
    private int mCurrentLevel;
    private TextView mDigitalIndicator;
    private ImageView mIndicatorAnim;
    private TypedArray mIndicatorArray;
    private Drawable mNormalIndicator;
    private int mTotalLevel;

    public interface OnIndicatorClickListener {
        void onIndicatorClick(int i);
    }

    public VivoCountIndicator(Context context) {
        super(context);
        this.mContext = null;
        this.mTotalLevel = 0;
        this.mCurrentLevel = 0;
        this.mAnalogIndicatorContainer = null;
        this.mDigitalIndicator = null;
        this.mIndicatorAnim = null;
        this.mActiveIndicator = null;
        this.mNormalIndicator = null;
        this.mIndicatorArray = null;
        this.MAX_ANALOG_COUNT = 10;
        this.mAnalogIndicator = true;
        init(context);
    }

    public VivoCountIndicator(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mContext = null;
        this.mTotalLevel = 0;
        this.mCurrentLevel = 0;
        this.mAnalogIndicatorContainer = null;
        this.mDigitalIndicator = null;
        this.mIndicatorAnim = null;
        this.mActiveIndicator = null;
        this.mNormalIndicator = null;
        this.mIndicatorArray = null;
        this.MAX_ANALOG_COUNT = 10;
        this.mAnalogIndicator = true;
        init(context);
    }

    private void init(Context context) {
        this.mContext = context;
        TypedValue outValue = new TypedValue();
        this.mContext.getTheme().resolveAttribute(50397283, outValue, true);
        this.mIndicatorArray = getResources().obtainTypedArray(outValue.resourceId);
        VLog.d("yang", "mIndicatorArray.length() = " + this.mIndicatorArray.length());
        TypedArray indicatorType = this.mContext.obtainStyledAttributes(null, R.styleable.IndicatorAnim, 50397284, 51314985);
        this.mActiveIndicator = indicatorType.getDrawable(0);
        this.mNormalIndicator = indicatorType.getDrawable(2);
        this.mAnalogIndicatorContainer = new LinearLayout(context);
        this.mAnalogIndicatorContainer.setOrientation(getOrientation());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -1);
        addView(this.mAnalogIndicatorContainer, lp);
        this.mDigitalIndicator = new TextView(context);
        this.mDigitalIndicator.setTextColor(-1);
        this.mDigitalIndicator.setShadowLayer(1.5f, 0.0f, 1.5f, -16777216);
        this.mDigitalIndicator.setGravity(17);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(-1, -1);
        addView(this.mDigitalIndicator, lp2);
        if (this.mCurrentLevel >= this.mTotalLevel) {
            this.mCurrentLevel = this.mTotalLevel - 1;
        }
        if (this.mCurrentLevel < 0) {
            this.mCurrentLevel = 0;
        }
        if (this.mTotalLevel <= this.MAX_ANALOG_COUNT) {
            this.mAnalogIndicatorContainer.setVisibility(0);
            this.mDigitalIndicator.setVisibility(8);
            this.mAnalogIndicator = true;
            for (int i = 0; i < this.mTotalLevel; i++) {
                ImageView indicator = new ImageView(this.mContext);
                indicator.setImageDrawable(this.mNormalIndicator);
                LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(-2, -2);
                lp3.weight = 1.0f;
                lp3.gravity = 17;
                this.mAnalogIndicatorContainer.addView(indicator, lp3);
            }
            ImageView indicator2 = (ImageView) this.mAnalogIndicatorContainer.getChildAt(this.mCurrentLevel);
            if (indicator2 != null) {
                if (this.mActiveIndicator instanceof LevelListDrawable) {
                    this.mActiveIndicator.setLevel(this.mCurrentLevel);
                }
                indicator2.setImageDrawable(this.mActiveIndicator);
                return;
            }
            return;
        }
        this.mAnalogIndicatorContainer.setVisibility(8);
        this.mDigitalIndicator.setVisibility(0);
        this.mAnalogIndicator = false;
        String digitalString = String.valueOf(this.mCurrentLevel + 1) + VivoRemoteClipConstans.UNIX_SEPARATOR + String.valueOf(this.mTotalLevel);
        this.mDigitalIndicator.setText(digitalString);
    }

    public void setIndicatorAnim(ImageView mIndicatorAnim) {
        this.mIndicatorAnim = mIndicatorAnim;
        mIndicatorAnim.setImageDrawable(this.mIndicatorArray.getDrawable(0));
    }

    public void setMaxAnalogCount(int maxAnalogCount) {
        if (maxAnalogCount <= 0) {
            return;
        }
        this.MAX_ANALOG_COUNT = maxAnalogCount;
    }

    public void setActiveIndicator(Drawable d) {
        if (!d.equals(this.mActiveIndicator)) {
            this.mActiveIndicator.unscheduleSelf(null);
        }
        this.mActiveIndicator = d;
    }

    public void setNomalIndicator(Drawable d) {
        if (!d.equals(this.mNormalIndicator)) {
            this.mNormalIndicator.unscheduleSelf(null);
        }
        this.mNormalIndicator = d;
    }

    public void setIndicatorArray(int id) {
    }

    public void setTotalLevel(int totalLevel) {
        if (totalLevel == this.mTotalLevel) {
            return;
        }
        if (totalLevel <= this.MAX_ANALOG_COUNT) {
            this.mAnalogIndicatorContainer.setVisibility(0);
            this.mDigitalIndicator.setVisibility(8);
            this.mAnalogIndicator = true;
            int indicatorCount = this.mAnalogIndicatorContainer.getChildCount();
            int gap = Math.abs(indicatorCount - totalLevel);
            if (indicatorCount < totalLevel) {
                for (int i = 0; i < gap; i++) {
                    ImageView indicator = new ImageView(this.mContext);
                    indicator.setImageDrawable(this.mNormalIndicator);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
                    lp.weight = 1.0f;
                    lp.gravity = 17;
                    this.mAnalogIndicatorContainer.addView(indicator, lp);
                }
            } else {
                this.mAnalogIndicatorContainer.removeViews(this.mAnalogIndicatorContainer.getChildCount() - gap, gap);
            }
        } else {
            this.mAnalogIndicatorContainer.setVisibility(8);
            this.mDigitalIndicator.setVisibility(0);
            this.mAnalogIndicator = false;
        }
        this.mTotalLevel = totalLevel;
        setLevel(this.mCurrentLevel);
    }

    public void setLevel(int currentLevel) {
        if (currentLevel >= this.mTotalLevel) {
            currentLevel = this.mTotalLevel - 1;
        }
        if (currentLevel < 0) {
            currentLevel = 0;
        }
        if (this.mAnalogIndicator) {
            int childCount = this.mAnalogIndicatorContainer.getChildCount();
            for (int i = 0; i < childCount; i++) {
                ImageView imageView = (ImageView) this.mAnalogIndicatorContainer.getChildAt(i);
                if (i == currentLevel) {
                    if (this.mActiveIndicator instanceof LevelListDrawable) {
                        this.mActiveIndicator.setLevel(currentLevel);
                    }
                    imageView.setImageDrawable(this.mActiveIndicator);
                    if (this.mIndicatorAnim != null && this.mIndicatorAnim.getVisibility() == 0) {
                        this.mIndicatorAnim.setVisibility(8);
                    }
                } else {
                    imageView.setImageDrawable(this.mNormalIndicator);
                }
            }
        } else {
            String digitalString = String.valueOf(currentLevel + 1) + VivoRemoteClipConstans.UNIX_SEPARATOR + String.valueOf(this.mTotalLevel);
            this.mDigitalIndicator.setText(digitalString);
            if (this.mIndicatorAnim != null) {
                this.mIndicatorAnim.setVisibility(8);
            }
        }
        this.mCurrentLevel = currentLevel;
    }

    public void showIndicatorsAnim(Handler handler) {
        if (this.mTotalLevel > this.MAX_ANALOG_COUNT) {
            handler.sendEmptyMessage(0);
            return;
        }
        if (this.mAnalogIndicatorContainer == null) {
            return;
        }
        int childCount = this.mAnalogIndicatorContainer.getChildCount();
        boolean isLastIndicator = false;
        int i = childCount - 1;
        int j = 0;
        while (i >= 0) {
            ImageView imageView = (ImageView) this.mAnalogIndicatorContainer.getChildAt(i);
            imageView.setVisibility(4);
            if (i == 0) {
                isLastIndicator = true;
            }
            showIndicatorAnim(imageView, 50 * j, Boolean.valueOf(isLastIndicator), handler, 800);
            i--;
            j++;
        }
    }

    private void showIndicatorAnim(final View indicator, int startDelay, final Boolean isLastIndicator, final Handler handler, int duraiotn) {
        PropertyValuesHolder scaleX = PropertyValuesHolder.ofFloat("scaleX", 0.2f, 1.0f);
        PropertyValuesHolder scaleY = PropertyValuesHolder.ofFloat("scaleY", 0.2f, 1.0f);
        ObjectAnimator scale = ObjectAnimator.ofPropertyValuesHolder(indicator, scaleX, scaleY);
        scale.setDuration(duraiotn / 2);
        scale.setStartDelay(startDelay);
        scale.setInterpolator(new OvershootInterpolator(3.5f));
        scale.addListener(new AnimatorListenerAdapter() { // from class: com.vivo.common.indicator.VivoCountIndicator.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animation) {
                indicator.setVisibility(0);
            }

            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                if (isLastIndicator.booleanValue()) {
                    handler.sendEmptyMessage(0);
                }
            }
        });
        scale.start();
    }

    public boolean setLevel(int totalLevel, int currentLevel) {
        if (totalLevel < 0) {
            return false;
        }
        if (currentLevel >= totalLevel) {
            currentLevel = totalLevel - 1;
        }
        if (currentLevel < 0) {
            currentLevel = 0;
        }
        if (totalLevel <= this.MAX_ANALOG_COUNT) {
            this.mAnalogIndicatorContainer.setVisibility(0);
            this.mDigitalIndicator.setVisibility(8);
            this.mAnalogIndicator = true;
            int indicatorCount = this.mAnalogIndicatorContainer.getChildCount();
            int gap = Math.abs(indicatorCount - totalLevel);
            if (gap != 0) {
                if (indicatorCount < totalLevel) {
                    for (int i = 0; i < gap; i++) {
                        ImageView indicator = new ImageView(this.mContext);
                        indicator.setImageDrawable(this.mNormalIndicator);
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
                        lp.weight = 1.0f;
                        lp.gravity = 17;
                        this.mAnalogIndicatorContainer.addView(indicator, lp);
                    }
                } else {
                    this.mAnalogIndicatorContainer.removeViews(this.mAnalogIndicatorContainer.getChildCount() - gap, gap);
                }
            }
        } else {
            this.mAnalogIndicatorContainer.setVisibility(8);
            this.mDigitalIndicator.setVisibility(0);
            this.mAnalogIndicator = false;
        }
        this.mTotalLevel = totalLevel;
        setLevel(currentLevel);
        return true;
    }

    public void updateIndicator(int progress, int width) {
        if (progress <= 0 || progress >= (this.mTotalLevel - 1) * width || this.mTotalLevel > this.MAX_ANALOG_COUNT || this.mIndicatorAnim == null || width == 0) {
            return;
        }
        int position = progress / width;
        if (progress % width == 0) {
            return;
        }
        ((ImageView) this.mAnalogIndicatorContainer.getChildAt(this.mCurrentLevel)).setImageDrawable(this.mNormalIndicator);
        int id = (int) ((((progress * 1.0f) % width) / width) * (this.mIndicatorArray.length() - 1));
        this.mIndicatorAnim.setX(this.mAnalogIndicatorContainer.getChildAt(position).getX());
        this.mIndicatorAnim.setImageDrawable(this.mIndicatorArray.getDrawable(id));
        if (this.mIndicatorAnim.getVisibility() != 0) {
            this.mIndicatorAnim.setVisibility(0);
        }
    }

    public void hideIndicatorAnim() {
        if (this.mIndicatorAnim.getVisibility() == 0) {
            this.mIndicatorAnim.setVisibility(8);
        }
    }
}
