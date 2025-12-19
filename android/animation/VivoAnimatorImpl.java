package android.animation;

import android.os.SystemClock;
import android.view.View;
import android.view.ViewRootImpl;
import android.view.VivoViewRootImplImpl;
import com.vivo.common.utils.VLog;
import com.vivo.vspa.promotion.PromotionManager;
import java.lang.ref.WeakReference;

/* loaded from: classes.dex */
public class VivoAnimatorImpl implements IVivoAnimator {
    private static final int ANIMATOR_INIT = 0;
    private static final int ANIMATOR_INITING = 1;
    private static final int ANIMATOR_NON = -1;
    private static final int ANIMATOR_START = 2;
    private static final int ANIMATOR_TIME_OUT = 3;
    private static final String TAG = "VivoAnimatorImpl";
    private Animator mAnimator;
    private boolean mIsValueAnimator;
    private WeakReference<View> mView;
    private int mAnimatorStatus = -1;
    private long mAnimationFirstStartTime = -1;
    private boolean mSupportValueAnimator = true;
    private long mAnimationLastStartTime = -1;
    private long mAnimationLastIntervalTime = -1;
    private int mRepeatedlyAnimationCount = 0;

    public VivoAnimatorImpl(Animator animator) {
        this.mIsValueAnimator = true;
        if (animator == null) {
            VLog.d(TAG, "container is " + animator);
        }
        if (animator instanceof ObjectAnimator) {
            this.mIsValueAnimator = false;
        }
        this.mAnimator = animator;
    }

    private void Start(Object obj) {
        setAnimatorStatus(1);
        View view = this.mView != null ? this.mView.get() : null;
        if (view == null) {
            return;
        }
        int width = view.getWidth();
        int height = view.getHeight();
        setAnimatorStatus(2);
        VivoViewRootImplImpl target = getTarget();
        if (target != null) {
            target.getFrameRequestManager().onAnimationStatusChanged(true, obj, width, height);
        }
    }

    private void setAnimatorStatus(int animatorStatus) {
        this.mAnimatorStatus = animatorStatus;
    }

    private boolean isValidAnimation() {
        boolean isValid = true;
        long animationStartTime = SystemClock.uptimeMillis();
        if (this.mAnimationFirstStartTime == -1) {
            this.mAnimationFirstStartTime = animationStartTime;
        } else if (this.mAnimationLastIntervalTime == -1) {
            this.mAnimationLastIntervalTime = animationStartTime - this.mAnimationLastStartTime;
        } else {
            long animationCurrentIntervalTime = animationStartTime - this.mAnimationLastStartTime;
            if (animationStartTime - this.mAnimationFirstStartTime >= 3000 && Math.abs(animationCurrentIntervalTime - this.mAnimationLastIntervalTime) < 25) {
                this.mRepeatedlyAnimationCount++;
            } else {
                this.mRepeatedlyAnimationCount = 0;
            }
            this.mAnimationLastIntervalTime = animationCurrentIntervalTime;
        }
        if (this.mRepeatedlyAnimationCount >= 2) {
            isValid = false;
        }
        this.mAnimationLastStartTime = animationStartTime;
        return isValid;
    }

    public void onAnimationStatusStart(Object obj) {
        if (!isValidAnimation()) {
            setAnimatorStatus(3);
        } else {
            setAnimatorStatus(-1);
        }
        if (this.mAnimatorStatus != -1) {
            return;
        }
        if (this.mIsValueAnimator && this.mSupportValueAnimator) {
            setAnimatorStatus(2);
            PromotionManager.getInstance().onValueAnimatiorStatusChanged(true, obj);
            return;
        }
        View view = this.mView != null ? this.mView.get() : null;
        if (view == null) {
            return;
        }
        if (view.getWidth() == 0 || view.getHeight() == 0) {
            setAnimatorStatus(0);
        } else {
            Start(obj);
        }
    }

    private VivoViewRootImplImpl getTarget() {
        ViewRootImpl viewRoot;
        View view = this.mView != null ? this.mView.get() : null;
        if (view == null || (viewRoot = view.getViewRootImpl()) == null) {
            return null;
        }
        return (VivoViewRootImplImpl) viewRoot.getVivoInjectInstance();
    }

    public void onAnimationStatusEnd(Object obj) {
        if (this.mAnimatorStatus == 2) {
            if (this.mIsValueAnimator && this.mSupportValueAnimator) {
                PromotionManager.getInstance().onValueAnimatiorStatusChanged(false, obj);
                setAnimatorStatus(-1);
            } else {
                VivoViewRootImplImpl target = getTarget();
                if (target != null) {
                    target.getFrameRequestManager().onAnimationStatusChanged(false, obj, 0, 0);
                }
                setAnimatorStatus(-1);
            }
        }
    }

    public void setAnimatorView(View view) {
        if (view != null) {
            this.mView = new WeakReference<>(view);
        }
    }

    public void updateViewSize() {
        if (this.mAnimatorStatus == 0) {
            View view = this.mView != null ? this.mView.get() : null;
            if (view == null || view.getHeight() == 0 || view.getWidth() == 0) {
                return;
            }
            Start(this.mAnimator);
        }
    }
}
