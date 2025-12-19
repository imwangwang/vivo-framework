package com.vivo.multilands.springkit.rebound;

import android.content.Context;
import android.util.Log;
import com.vivo.multilands.springkit.utils.VivoUtils;
import com.vivo.sensor.brightness.info.apptype.AppTypeInfo;
import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArraySet;

/* loaded from: classes.dex */
public class Spring {
    private static int ID = 0;
    private static double MAX_DELTA_TIME_SEC = 0.064d;
    private static final double MAX_SEC = 0.017d;
    private static final long MIN_END_POSITION_ERROR_RANGE = 0;
    private static final double MIN_SEC = 0.016d;
    private static final double SOLVER_TIMESTEP_SEC = 0.001d;
    private static final String TAG = "ReboundSpring";
    private final PhysicsState mCurrentState;
    private double mEndValue;
    private double mEndVelocity;
    private final String mId;
    private boolean mIsEffectSpringSystem;
    private boolean mOvershootClampingEnabled;
    private final PhysicsState mPreviousState;
    private SpringConfig mSpringConfig;
    private BaseSpringSystem mSpringSystem;
    private double mStartValue;
    private final PhysicsState mTempState;
    private WeakReference<Context> mContextWeakReference = null;
    private long mEndPositionError = MIN_END_POSITION_ERROR_RANGE;
    private boolean mWasAtRest = true;
    private double mRestSpeedThreshold = 0.005d;
    private double mDisplacementFromRestThreshold = 0.005d;
    private final CopyOnWriteArraySet<SpringListener> mListeners = new CopyOnWriteArraySet<>();
    private double mTimeAccumulator = 0.0d;
    private boolean mIsPreciseEnd = true;
    private boolean mEnableSmoothSpringBack = false;
    private boolean mIsSplineY = false;

    private static class PhysicsState {
        double position;
        double velocity;

        private PhysicsState() {
        }
    }

    public Spring() {
        this.mCurrentState = new PhysicsState();
        this.mPreviousState = new PhysicsState();
        this.mTempState = new PhysicsState();
        StringBuilder sbAppend = new StringBuilder().append("spring:");
        int i = ID;
        ID = i + 1;
        this.mId = sbAppend.append(i).toString();
        this.mIsEffectSpringSystem = false;
        setSpringConfig(SpringConfig.defaultConfig);
    }

    Spring(BaseSpringSystem springSystem) {
        this.mCurrentState = new PhysicsState();
        this.mPreviousState = new PhysicsState();
        this.mTempState = new PhysicsState();
        if (springSystem == null) {
            throw new IllegalArgumentException("Spring cannot be created outside of a BaseSpringSystem");
        }
        this.mSpringSystem = springSystem;
        StringBuilder sbAppend = new StringBuilder().append("spring:");
        int i = ID;
        ID = i + 1;
        this.mId = sbAppend.append(i).toString();
        this.mIsEffectSpringSystem = true;
        setSpringConfig(SpringConfig.defaultConfig);
    }

    public void destroy() {
        this.mListeners.clear();
        if (this.mIsEffectSpringSystem) {
            this.mSpringSystem.deregisterSpring(this);
        }
    }

    public void destroyActive() {
        if (this.mIsEffectSpringSystem) {
            this.mSpringSystem.deregisterActive(this);
        }
    }

    public String getId() {
        return this.mId;
    }

    public Spring setSpringConfig(SpringConfig springConfig) {
        if (springConfig == null) {
            throw new IllegalArgumentException("springConfig is required");
        }
        this.mSpringConfig = springConfig;
        return this;
    }

    public boolean isEnableSmoothSpringBack() {
        return this.mEnableSmoothSpringBack;
    }

    public void setEnableSmoothSpringBack(boolean enable) {
        this.mEnableSmoothSpringBack = enable;
    }

    public SpringConfig getSpringConfig() {
        return this.mSpringConfig;
    }

    public Spring setCurrentValue(double currentValue) {
        return setCurrentValue(currentValue, true);
    }

    public Spring setCurrentValue(double currentValue, boolean setAtRest) {
        this.mStartValue = currentValue;
        this.mCurrentState.position = currentValue;
        if (this.mIsEffectSpringSystem) {
            this.mSpringSystem.activateSpring(getId());
        }
        if (setAtRest) {
            setAtRest();
        }
        setMaxDeltaTimeSec();
        return this;
    }

    public double getStartValue() {
        return this.mStartValue;
    }

    public double getCurrentValue() {
        return this.mCurrentState.position;
    }

    public double getCurrentVelocity() {
        return this.mCurrentState.velocity;
    }

    public double getCurrentDisplacementDistance() {
        return getDisplacementDistanceForState(this.mCurrentState);
    }

    private double getDisplacementDistanceForState(PhysicsState state) {
        return Math.abs(this.mEndValue - state.position);
    }

    public Spring setEndValue(double endValue) {
        if (this.mEndValue == endValue && isAtRest()) {
            return this;
        }
        this.mStartValue = getCurrentValue();
        this.mEndValue = endValue;
        if (this.mIsEffectSpringSystem) {
            this.mSpringSystem.activateSpring(getId());
        }
        Iterator<SpringListener> it = this.mListeners.iterator();
        while (it.hasNext()) {
            SpringListener listener = it.next();
            listener.onSpringEndStateChange(this);
        }
        return this;
    }

    public Spring animateToFinalPosition(float finalPosition) {
        if (!isAtRest()) {
            Log.d("ReboundOverScroller", "mEndValue= " + finalPosition);
            this.mEndValue = finalPosition;
        } else {
            Log.d("ReboundOverScroller", "setEndValue( " + finalPosition);
            setEndValue(finalPosition);
        }
        return this;
    }

    public double getEndValue() {
        return this.mEndValue;
    }

    public Spring setVelocity(double velocity) {
        if (velocity == this.mCurrentState.velocity) {
            return this;
        }
        this.mCurrentState.velocity = velocity;
        if (this.mIsEffectSpringSystem) {
            this.mSpringSystem.activateSpring(getId());
        }
        return this;
    }

    public double getVelocity() {
        return this.mCurrentState.velocity;
    }

    public Spring setRestSpeedThreshold(double restSpeedThreshold) {
        this.mRestSpeedThreshold = restSpeedThreshold;
        return this;
    }

    public double getRestSpeedThreshold() {
        return this.mRestSpeedThreshold;
    }

    public Spring setRestDisplacementThreshold(double displacementFromRestThreshold) {
        this.mDisplacementFromRestThreshold = displacementFromRestThreshold;
        return this;
    }

    public double getRestDisplacementThreshold() {
        return this.mDisplacementFromRestThreshold;
    }

    public Spring setOvershootClampingEnabled(boolean overshootClampingEnabled) {
        this.mOvershootClampingEnabled = overshootClampingEnabled;
        return this;
    }

    public boolean isOvershootClampingEnabled() {
        return this.mOvershootClampingEnabled;
    }

    public boolean isOvershooting() {
        return this.mSpringConfig.tension > 0.0d && ((this.mStartValue < this.mEndValue && getCurrentValue() > this.mEndValue) || (this.mStartValue > this.mEndValue && getCurrentValue() < this.mEndValue));
    }

    /* JADX WARN: Removed duplicated region for block: B:61:0x0275  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void advance(double r48) {
        /*
            Method dump skipped, instructions count: 679
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.multilands.springkit.rebound.Spring.advance(double):void");
    }

    public boolean systemShouldAdvance() {
        return (isAtRest() && wasAtRest()) ? false : true;
    }

    public boolean wasAtRest() {
        return this.mWasAtRest;
    }

    public boolean isAtRest() {
        Log.d(TAG, "SpeedThreshold =" + (Math.abs(this.mCurrentState.velocity) <= this.mRestSpeedThreshold) + " , DistanceThreshold =" + (getDisplacementDistanceForState(this.mCurrentState) <= this.mDisplacementFromRestThreshold));
        Log.d(TAG, "mCurrentState.velocity =" + Math.abs(this.mCurrentState.velocity) + " , mCurrentDistance =" + getDisplacementDistanceForState(this.mCurrentState));
        return Math.abs(this.mCurrentState.velocity) <= this.mRestSpeedThreshold && (getDisplacementDistanceForState(this.mCurrentState) <= this.mDisplacementFromRestThreshold || this.mSpringConfig.tension == 0.0d);
    }

    public boolean isExistEndPositionError() {
        return this.mEndPositionError > MIN_END_POSITION_ERROR_RANGE;
    }

    public Spring setAtRest() {
        this.mEndValue = this.mCurrentState.position;
        this.mTempState.position = this.mCurrentState.position;
        this.mCurrentState.velocity = 0.0d;
        return this;
    }

    public Spring setInterpolatorRest() {
        this.mEndValue = this.mCurrentState.position;
        this.mTempState.position = this.mCurrentState.position;
        this.mCurrentState.velocity = 0.0d;
        this.mTimeAccumulator = 0.0d;
        return this;
    }

    private void interpolate(double alpha) {
        this.mCurrentState.position = (this.mCurrentState.position * alpha) + (this.mPreviousState.position * (1.0d - alpha));
        this.mCurrentState.velocity = (this.mCurrentState.velocity * alpha) + (this.mPreviousState.velocity * (1.0d - alpha));
    }

    public Spring addListener(SpringListener newListener) {
        if (newListener == null) {
            throw new IllegalArgumentException("newListener is required");
        }
        this.mListeners.add(newListener);
        return this;
    }

    public Spring removeListener(SpringListener listenerToRemove) {
        if (listenerToRemove == null) {
            throw new IllegalArgumentException("listenerToRemove is required");
        }
        this.mListeners.remove(listenerToRemove);
        return this;
    }

    public Spring removeAllListeners() {
        this.mListeners.clear();
        return this;
    }

    public boolean currentValueIsApproximately(double value) {
        return Math.abs(getCurrentValue() - value) <= getRestDisplacementThreshold();
    }

    public void setContext(Context context) {
        Log.d(TAG, "setContext");
        this.mContextWeakReference = new WeakReference<>(context);
    }

    public void setPreciseEnd(boolean flag) {
        this.mIsPreciseEnd = flag;
    }

    private void setMaxDeltaTimeSec() {
        Log.d(TAG, "setMaxDeltaTimeSec");
        if (this.mContextWeakReference == null) {
            Log.d(TAG, "null == mContextWeakReference");
            return;
        }
        Context context = this.mContextWeakReference.get();
        if (context == null) {
            Log.d(TAG, "null == context");
            return;
        }
        int rate = VivoUtils.getRefreshRate(context);
        switch (rate) {
            case 30:
                MAX_DELTA_TIME_SEC = 0.125d;
                break;
            case 60:
                MAX_DELTA_TIME_SEC = 0.064d;
                break;
            case 72:
                MAX_DELTA_TIME_SEC = 0.052d;
                break;
            case 90:
                MAX_DELTA_TIME_SEC = 0.041d;
                break;
            case 120:
                MAX_DELTA_TIME_SEC = 0.032d;
                break;
            case AppTypeInfo.TYPE_SUB_CLOCK /* 144 */:
                MAX_DELTA_TIME_SEC = 0.026d;
                break;
        }
        Log.d(TAG, "MAX_DELTA_TIME_SEC=" + MAX_DELTA_TIME_SEC);
    }

    public void setIsSplineY(boolean is) {
        this.mIsSplineY = is;
    }
}
