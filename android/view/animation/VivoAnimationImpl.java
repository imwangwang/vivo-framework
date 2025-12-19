package android.view.animation;

import android.os.SystemClock;
import android.util.ArrayMap;
import android.view.View;
import android.view.ViewRootImpl;
import android.view.VivoViewRootImplImpl;
import com.vivo.common.utils.VLog;
import java.lang.ref.WeakReference;
import java.util.List;

/* loaded from: classes.dex */
public class VivoAnimationImpl implements IVivoAnimation {
    private static final int ANIMATOR_NON = -1;
    private static final int ANIMATOR_START = 2;
    private static final int ANIMATOR_TIME_OUT = 3;
    static final String TAG = "VivoAnimationImpl";
    private Animation mAnimation;
    private WeakReference<View> mView;
    private int mWidth = 0;
    private int mHeight = 0;
    private long mAnimationFirstStartTime = -1;
    private int mAnimatorStatus = -1;
    boolean mInitedPreDraw = false;
    private long mAnimationLastStartTime = -1;
    private long mAnimationLastIntervalTime = -1;
    private int mRepeatedlyAnimationCount = 0;

    public VivoAnimationImpl(Animation animation) {
        if (animation == null) {
            VLog.i(TAG, "container is " + animation);
        }
        this.mAnimation = animation;
    }

    public void dummy() {
    }

    public void resetInitedPreDraw() {
        this.mInitedPreDraw = false;
    }

    public void setInitedPreDraw() {
        this.mInitedPreDraw = true;
        this.mAnimation.mInitialized = false;
    }

    public boolean isInitedPreDraw() {
        return this.mInitedPreDraw;
    }

    public void getTransformationSpecify(Transformation outTransformation, boolean isLastFrame) {
        if (isLastFrame) {
            this.mAnimation.applyTransformation(1.0f, outTransformation);
        } else {
            this.mAnimation.applyTransformation(0.0f, outTransformation);
        }
    }

    public void getTransformationNodraw(long currentTime, Transformation outTransformation) {
        ArrayMap<Animation, Boolean> restoredOneMoreTimeMap = new ArrayMap<>();
        backupValue(this.mAnimation, restoredOneMoreTimeMap);
        this.mAnimation.getTransformation(currentTime, outTransformation);
        restoreValue(this.mAnimation, restoredOneMoreTimeMap);
    }

    private void backupValue(Animation anim, ArrayMap map) {
        if (anim instanceof AnimationSet) {
            List<Animation> animList = ((AnimationSet) anim).getAnimations();
            for (int i = 0; i < animList.size(); i++) {
                backupValue(animList.get(i), map);
            }
            return;
        }
        map.put(anim, new Boolean(anim.mOneMoreTime));
    }

    private void restoreValue(Animation anim, ArrayMap map) {
        if (anim instanceof AnimationSet) {
            List<Animation> animList = ((AnimationSet) anim).getAnimations();
            for (int i = 0; i < animList.size(); i++) {
                restoreValue(animList.get(i), map);
            }
            return;
        }
        Object savedOneMoreTime = map.get(anim);
        if (savedOneMoreTime != null) {
            anim.mOneMoreTime = ((Boolean) savedOneMoreTime).booleanValue();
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
        setAnimatorStatus(2);
        VivoViewRootImplImpl target = getTarget();
        if (target != null) {
            target.getFrameRequestManager().onAnimationStatusChanged(true, obj, this.mWidth, this.mHeight);
        }
    }

    public void onAnimationStatusEnd(Object obj) {
        if (this.mAnimatorStatus == 2) {
            VivoViewRootImplImpl target = getTarget();
            if (target != null) {
                target.getFrameRequestManager().onAnimationStatusChanged(false, obj, this.mWidth, this.mHeight);
            }
            setAnimatorStatus(-1);
        }
    }

    public void initialize(int width, int height) {
        this.mWidth = width;
        this.mHeight = height;
    }

    private VivoViewRootImplImpl getTarget() {
        ViewRootImpl viewRoot;
        View view = this.mView != null ? this.mView.get() : null;
        if (view == null || (viewRoot = view.getViewRootImpl()) == null) {
            return null;
        }
        return (VivoViewRootImplImpl) viewRoot.getVivoInjectInstance();
    }

    public void setAnimationView(View view) {
        this.mView = new WeakReference<>(view);
    }
}
