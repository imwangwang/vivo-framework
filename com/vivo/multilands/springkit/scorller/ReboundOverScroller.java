package com.vivo.multilands.springkit.scorller;

import android.content.Context;
import android.os.SystemClock;
import android.util.Log;
import android.view.ViewConfiguration;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import com.vivo.multilands.springkit.rebound.BaseSpringSystem;
import com.vivo.multilands.springkit.rebound.SimpleSpringListener;
import com.vivo.multilands.springkit.rebound.Spring;
import com.vivo.multilands.springkit.rebound.SpringConfig;
import com.vivo.multilands.springkit.rebound.SpringListener;
import com.vivo.multilands.springkit.rebound.SpringSystem;
import com.vivo.multilands.springkit.rebound.SpringSystemListener;
import com.vivo.multilands.springkit.rebound.duration.FlingEstimateUtils;
import com.vivo.multilands.springkit.rebound.duration.SpringEstimateUtils;
import com.vivo.multilands.springkit.utils.VivoUtils;
import com.vivo.sensor.brightness.info.apptype.AppTypeInfo;
import java.lang.ref.SoftReference;

/* loaded from: classes.dex */
public class ReboundOverScroller {
    private static final int DEFAULT_DURATION = 250;
    private static final int FLING_MODE = 1;
    private static final String KEY_THRESHOLD_FLING_VELOCITY = "persist.debug.threshold_fling_velocity";
    private static final String KEY_THRESHOLD_FLING_VELOCITY_FLYWHEEL = "persist.debug.threshold_fling_velocity_flywheel";
    private static final int SCROLL_MODE = 0;
    private static final String TAG = "ReboundOverScroller";
    private static final String TAG2 = "test_log >>";
    private final Object lockListener;
    private Context mContext;
    private final boolean mFlywheel;
    private int mFlywheelCountX;
    private int mFlywheelCountY;
    private Interpolator mInterpolator;
    private long mLastFlingTime;
    private SoftReference<ScrollerListener> mListener;
    private int mMode;
    private final SplineOverScroller mScrollerX;
    private final SplineOverScroller mScrollerY;
    private SpringSystem mSpringSystem;
    private SpringSystemListener mSystemListener;
    private static final int MAX_VELOCITY_SINGLE = 24000;
    private static int sThresholdFlingVelocitySingle = MAX_VELOCITY_SINGLE;
    private static final int MAX_VELOCITY_FLYWHEEL = 30000;
    private static int sThresholdFlingVelocityFlywheel = MAX_VELOCITY_FLYWHEEL;
    private static boolean sEnableThresholdVelocity = true;
    private static boolean sEnableFlywheel = true;
    private static boolean sIsFlywheel = false;
    private static int tmsSpeed = ConstantsOverScroller.S_MAX_FLING_VELOCITY;
    private static int sRestThresholdVelocity = 25;
    private static int sRestDisplacementThresholdMore = 5;
    private static int sRestDisplacementThresholdLess = 1;
    private static int mDeltaTime = 16;
    protected static boolean FLING_DELTA_TIME_ENABLE = true;

    public ReboundOverScroller(Context context) {
        this(context, null);
    }

    public ReboundOverScroller(Context context, Interpolator interpolator) {
        this(context, interpolator, sEnableFlywheel);
    }

    public ReboundOverScroller(Context context, double fling_friction, double speed, double cubic_friction, double cubic_tension, double bounce_friction, double bounce_tension) {
        this(context, null, sEnableFlywheel, fling_friction, speed, cubic_friction, cubic_tension, bounce_friction, bounce_tension);
    }

    public ReboundOverScroller(Context context, Interpolator interpolator, boolean flywheel) throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        this.mLastFlingTime = 0L;
        this.mFlywheelCountX = 1;
        this.mFlywheelCountY = 1;
        this.lockListener = new Object();
        Log.d(TAG, "flywheel=" + flywheel);
        if (interpolator == null) {
            this.mInterpolator = new ViscousFluidInterpolator();
        } else {
            this.mInterpolator = interpolator;
        }
        this.mFlywheel = flywheel;
        this.mScrollerX = new SplineOverScroller(context);
        this.mScrollerY = new SplineOverScroller(context);
        this.mScrollerY.mSpring.setIsSplineY(true);
        this.mContext = context;
        init();
    }

    public ReboundOverScroller(Context context, Interpolator interpolator, boolean flywheel, double fling_friction, double speed, double cubic_friction, double cubic_tension, double bounce_friction, double bounce_tension) throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        this.mLastFlingTime = 0L;
        this.mFlywheelCountX = 1;
        this.mFlywheelCountY = 1;
        this.lockListener = new Object();
        Log.d(TAG, "flywheel=" + flywheel);
        if (interpolator == null) {
            this.mInterpolator = new ViscousFluidInterpolator();
        } else {
            this.mInterpolator = interpolator;
        }
        this.mFlywheel = flywheel;
        this.mScrollerX = new SplineOverScroller(context);
        this.mScrollerY = new SplineOverScroller(context);
        this.mScrollerY.mSpring.setIsSplineY(true);
        this.mContext = context;
        init();
        initFromContext(speed, fling_friction, cubic_tension, cubic_friction, bounce_tension, bounce_friction);
    }

    void init() throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        String velocity_str;
        if (!sEnableFlywheel) {
            velocity_str = VivoUtils.getPropertyString(KEY_THRESHOLD_FLING_VELOCITY, String.valueOf(MAX_VELOCITY_FLYWHEEL));
        } else {
            velocity_str = VivoUtils.getPropertyString(KEY_THRESHOLD_FLING_VELOCITY, String.valueOf(MAX_VELOCITY_SINGLE));
        }
        sThresholdFlingVelocitySingle = Integer.valueOf(velocity_str).intValue();
        Log.d(TAG, "THRESHOLD_FLING_VELOCITY=" + sThresholdFlingVelocitySingle);
        String velocity_flywheel_str = VivoUtils.getPropertyString(KEY_THRESHOLD_FLING_VELOCITY_FLYWHEEL, String.valueOf(MAX_VELOCITY_FLYWHEEL));
        sThresholdFlingVelocityFlywheel = Integer.valueOf(velocity_flywheel_str).intValue();
        Log.d(TAG, "THRESHOLD_FLING_VELOCITY_FLYWHEEL=" + sThresholdFlingVelocityFlywheel);
        sEnableThresholdVelocity = true;
    }

    public void setFlingDeltaTimeEnable(boolean enable) {
        if (this.mScrollerX != null) {
            this.mScrollerX.setFlingDeltaTimeEnable(enable);
        }
        if (this.mScrollerY != null) {
            this.mScrollerY.setFlingDeltaTimeEnable(enable);
        }
    }

    public void setInterpolator(Interpolator interpolator) {
        if (interpolator == null) {
            this.mInterpolator = new ViscousFluidInterpolator();
        } else {
            this.mInterpolator = interpolator;
        }
    }

    public final void setFriction(float friction) {
        this.mScrollerX.setFriction(friction);
        this.mScrollerY.setFriction(friction);
    }

    public final void setScrollingPositioningConfig(float tension, float friction) {
        this.mScrollerX.setScrollingPositioningConfig(tension, friction);
        this.mScrollerY.setScrollingPositioningConfig(tension, friction);
    }

    public final void setSpringBackPositioningConfig(float tension, float friction) {
        setRelayConfig1(tension, friction);
    }

    public final boolean isFinished() {
        return this.mScrollerX.mFinished && this.mScrollerY.mFinished;
    }

    public final void forceFinished(boolean finished) {
        this.mScrollerX.mFinished = this.mScrollerY.mFinished = finished;
        cancel();
    }

    public void setCurrX(int pos) {
        this.mScrollerX.mCurrentPosition = pos;
        this.mScrollerX.mFinal = pos;
    }

    public final int getCurrX() {
        return this.mScrollerX.mCurrentPosition;
    }

    public void setCurrY(int pos) {
        this.mScrollerY.mCurrentPosition = pos;
        this.mScrollerY.mFinal = pos;
    }

    public final int getCurrY() {
        return this.mScrollerY.mCurrentPosition;
    }

    public float getCurrVelocity() {
        float squaredNorm = this.mScrollerX.mCurrVelocity * this.mScrollerX.mCurrVelocity;
        return (float) Math.sqrt(squaredNorm + (this.mScrollerY.mCurrVelocity * this.mScrollerY.mCurrVelocity));
    }

    public float getCurrVelocityY() {
        return this.mScrollerY.mVelocity;
    }

    public float getCurrVelocityX() {
        return this.mScrollerX.mVelocity;
    }

    public final int getStartX() {
        return this.mScrollerX.mStart;
    }

    public final int getStartY() {
        return this.mScrollerY.mStart;
    }

    public final int getFinalX() {
        return this.mScrollerX.mFinal;
    }

    @Deprecated
    public void setFinalX(int newX) {
        this.mScrollerX.setFinalPosition(newX);
    }

    public final int getFinalY() {
        return this.mScrollerY.mFinal;
    }

    @Deprecated
    public void setFinalY(int newY) {
        this.mScrollerY.setFinalPosition(newY);
    }

    @Deprecated
    public final int getDuration() {
        return Math.max(this.mScrollerX.mDuration, this.mScrollerY.mDuration);
    }

    @Deprecated
    public void extendDuration(int extend) {
        this.mScrollerX.extendDuration(extend);
        this.mScrollerY.extendDuration(extend);
    }

    public boolean computeScrollOffset() {
        Log.d(TAG2, "computeScrollOffset");
        if (isFinished()) {
            return false;
        }
        switch (this.mMode) {
            case 0:
                long time = AnimationUtils.currentAnimationTimeMillis();
                long elapsedTime = time - this.mScrollerX.mStartTime;
                int duration = this.mScrollerX.mDuration;
                if (elapsedTime < duration) {
                    float q = this.mInterpolator.getInterpolation(elapsedTime / duration);
                    if (!this.mScrollerX.mFinished) {
                        this.mScrollerX.updateScroll(q);
                    }
                    if (!this.mScrollerY.mFinished) {
                        this.mScrollerY.updateScroll(q);
                        return true;
                    }
                    return true;
                }
                abortAnimation();
                return true;
            case 1:
                if (!this.mScrollerX.mFinished && !this.mScrollerX.update()) {
                    this.mScrollerX.finish();
                }
                if (!this.mScrollerY.mFinished && !this.mScrollerY.update()) {
                    this.mScrollerY.finish();
                    return true;
                }
                return true;
            default:
                return true;
        }
    }

    public void startScroll(int startX, int startY, int dx, int dy) {
        startScroll(startX, startY, dx, dy, DEFAULT_DURATION);
    }

    public void startScroll(int startX, int startY, int dx, int dy, int duration) {
        this.mMode = 0;
        this.mScrollerX.startScroll(startX, dx, duration);
        this.mScrollerY.startScroll(startY, dy, duration);
    }

    public boolean springBack(int startX, int startY, int minX, int maxX, int minY, int maxY) {
        this.mMode = 1;
        mDeltaTime = getDeltaCurrTime();
        boolean spingbackX = this.mScrollerX.springback(startX, minX, maxX);
        boolean spingbackY = this.mScrollerY.springback(startY, minY, maxY);
        return spingbackX || spingbackY;
    }

    public boolean springBackX(int startX, int minX, int maxX) {
        this.mMode = 1;
        mDeltaTime = getDeltaCurrTime();
        boolean spingbackX = this.mScrollerX.springback(startX, minX, maxX);
        return spingbackX;
    }

    public boolean springBackY(int startY, int minY, int maxY) {
        this.mMode = 1;
        mDeltaTime = getDeltaCurrTime();
        boolean spingbackY = this.mScrollerY.springback(startY, minY, maxY);
        return spingbackY;
    }

    public boolean springBackToEndX(int startX, int endX) {
        this.mMode = 1;
        mDeltaTime = getDeltaCurrTime();
        boolean spingbackX = this.mScrollerX.springback(startX, endX);
        return spingbackX;
    }

    public boolean springBackToEndY(int startY, int endY) {
        this.mMode = 1;
        mDeltaTime = getDeltaCurrTime();
        boolean spingbackY = this.mScrollerY.springback(startY, endY);
        return spingbackY;
    }

    public boolean springBackToEndX(int startX, int endX, int velocityX) {
        this.mMode = 1;
        mDeltaTime = getDeltaCurrTime();
        boolean spingbackX = this.mScrollerX.springbackVelocity(startX, endX, velocityX, 1);
        return spingbackX;
    }

    public boolean springBackWaterToEndX(int startX, int endX, int velocityX) {
        this.mMode = 1;
        mDeltaTime = getDeltaCurrTime();
        boolean spingbackX = this.mScrollerX.springbackVelocity(startX, endX, velocityX, 0);
        return spingbackX;
    }

    public boolean springBackBoundToEndX(int startX, int endX, int velocityX) {
        this.mMode = 1;
        mDeltaTime = getDeltaCurrTime();
        boolean spingbackX = this.mScrollerX.springbackVelocity(startX, endX, velocityX, 2);
        return spingbackX;
    }

    public boolean springBackToEndY(int startY, int endY, int velocityY) {
        this.mMode = 1;
        mDeltaTime = getDeltaCurrTime();
        boolean spingbackY = this.mScrollerY.springbackVelocity(startY, endY, velocityY, 1);
        return spingbackY;
    }

    public boolean springBackWaterToEndY(int startY, int endY, int velocityY) {
        this.mMode = 1;
        mDeltaTime = getDeltaCurrTime();
        boolean spingbackY = this.mScrollerY.springbackVelocity(startY, endY, velocityY, 0);
        return spingbackY;
    }

    public boolean springBackBoundToEndY(int startY, int endY, int velocityY) {
        this.mMode = 1;
        mDeltaTime = getDeltaCurrTime();
        boolean spingbackY = this.mScrollerY.springbackVelocity(startY, endY, velocityY, 2);
        return spingbackY;
    }

    public void startScrollingPositioningX(int startX, int velocityX, int itemWidth, int minX, int maxX, int overX) {
        mDeltaTime = getDeltaCurrTime();
        int splineFlingDistance = startX + getSplineFlingDistanceX(velocityX);
        Log.d(TAG, "splineFlingDistanceX=" + getSplineFlingDistanceX(velocityX) + ", itemWidth = " + itemWidth + ", velocity = " + velocityX);
        int distance = computeDistance(splineFlingDistance % itemWidth, itemWidth);
        int finalPosition = splineFlingDistance + distance;
        Log.d(TAG, "finalPosition=" + finalPosition + ", distance = " + distance);
        scrollingPositioningX(startX, finalPosition, velocityX, minX, maxX, overX);
    }

    public void startScrollingPositioningY(int startY, int velocityY, int itemHeight, int minY, int maxY, int overY) {
        mDeltaTime = getDeltaCurrTime();
        int splineFlingDistance = startY + getSplineFlingDistanceY(velocityY);
        Log.d(TAG, "splineFlingDistanceY=" + getSplineFlingDistanceY(velocityY));
        int distance = computeDistance(splineFlingDistance % itemHeight, itemHeight);
        int finalPosition = splineFlingDistance + distance;
        Log.d(TAG, "finalPosition=" + finalPosition);
        scrollingPositioningY(startY, finalPosition, velocityY, minY, maxY, overY);
    }

    public int computeDistance(int remainder, int itemHeight) {
        int halfItemHeight = itemHeight / 2;
        if (Math.abs(remainder) > halfItemHeight) {
            return itemHeight - remainder;
        }
        return -remainder;
    }

    public int getSplineFlingDistanceY(int velocity) {
        this.mScrollerY.getSplineDistance(velocity);
        return this.mScrollerY.mSplineDistance;
    }

    public int getSplineFlingDistanceX(int velocity) {
        this.mScrollerX.getSplineDistance(velocity);
        return this.mScrollerX.mSplineDistance;
    }

    public boolean scrollingPositioning(int startX, int endX, int velocityX, int minX, int maxX, int overX, int startY, int endY, int velocityY, int minY, int maxY, int overY) {
        this.mMode = 1;
        mDeltaTime = getDeltaCurrTime();
        boolean scrollingPositioningX = this.mScrollerX.scrollingPositioning(startX, endX, velocityX, minX, maxX, overX);
        boolean scrollingPositioningY = this.mScrollerY.scrollingPositioning(startY, endY, velocityY, minY, maxY, overY);
        return scrollingPositioningX || scrollingPositioningY;
    }

    public boolean scrollingPositioningX(int startX, int endX, int velocityX, int minX, int maxX, int overX) {
        this.mMode = 1;
        mDeltaTime = getDeltaCurrTime();
        boolean scrollingPositioningX = this.mScrollerX.scrollingPositioning(startX, endX, velocityX, minX, maxX, overX);
        return scrollingPositioningX;
    }

    public boolean scrollingPositioningY(int startY, int endY, int velocityY, int minY, int maxY, int overY) {
        this.mMode = 1;
        mDeltaTime = getDeltaCurrTime();
        boolean scrollingPositioningY = this.mScrollerY.scrollingPositioning(startY, endY, velocityY, minY, maxY, overY);
        return scrollingPositioningY;
    }

    public void fling(int startX, int startY, int velocityX, int velocityY, int minX, int maxX, int minY, int maxY) {
        fling(startX, startY, velocityX, velocityY, minX, maxX, minY, maxY, 0, 0);
    }

    public void fling(int startX, int startY, int velocityX, int velocityY, int minX, int maxX, int minY, int maxY, int overX, int overY) {
        int velocityX2;
        int velocityY2;
        Log.d(TAG, "fling: Vx=" + velocityX + " , Vy=" + velocityY + " , minVel=750 , sX=" + startX + " , sY=" + startY);
        if (Math.abs(velocityX) < 750 && Math.abs(velocityY) < 750) {
            setCurrX(startX);
            setCurrY(startY);
            velocityX2 = 0;
            velocityY2 = 0;
        } else {
            velocityX2 = velocityX;
            velocityY2 = velocityY;
        }
        long current = System.currentTimeMillis();
        Log.d(TAG, "mFlywheel=" + this.mFlywheel);
        if (this.mFlywheel) {
            float oldVelocityX = this.mScrollerX.mCurrVelocity;
            float oldVelocityY = this.mScrollerY.mCurrVelocity;
            if (Math.abs(current - this.mLastFlingTime) <= ConstantsOverScroller.S_MAX_FLYWHEEL_INTERVAL) {
                velocityX2 = flywheelCalculation(this.mFlywheelCountX, oldVelocityX, velocityX2, "X");
                velocityY2 = flywheelCalculation(this.mFlywheelCountY, oldVelocityY, velocityY2, "Y");
            } else {
                this.mFlywheelCountX = 1;
                this.mFlywheelCountY = 1;
                Log.d(TAG, "> sMaxWheelFlingInterval mFlywheelCountX/Y = 1!");
            }
        }
        this.mLastFlingTime = current;
        int velocityX3 = thresholdVelocity(velocityX2);
        int velocityY3 = thresholdVelocity(velocityY2);
        Log.d(TAG, "mFlywheelCountX=" + this.mFlywheelCountX + " ,velocityX=" + velocityX3);
        Log.d(TAG, "mFlywheelCountY=" + this.mFlywheelCountY + " ,velocityY=" + velocityY3);
        mDeltaTime = getDeltaCurrTime();
        this.mMode = 1;
        this.mScrollerX.fling(startX, velocityX3, minX, maxX, overX);
        this.mScrollerY.fling(startY, velocityY3, minY, maxY, overY);
    }

    public void fling(int startY, int velocityY, int minY, int maxY, int overY) {
        fling(0, startY, 0, velocityY, 0, 0, minY, maxY, 0, overY);
    }

    public void flingX(int startX, int velocityX, int minX, int maxX, int overX) {
        fling(startX, 0, velocityX, 0, minX, maxX, 0, 0, overX, 0);
    }

    private int flywheelCalculation(int flywheelCount, float oldVelocity, int velocity, String mode) {
        int flywheelCount2;
        Log.d(TAG, mode + "-> " + Math.abs(oldVelocity) + " >" + ConstantsOverScroller.S_MIN_FLYWHEEL_OLDVELOCITY + ":" + (Math.abs(oldVelocity) > ((float) ConstantsOverScroller.S_MIN_FLYWHEEL_OLDVELOCITY)) + "-> " + Math.abs(velocity) + " >" + ConstantsOverScroller.S_MIN_FLYWHEEL_NEWVELOCITY + ":" + (Math.abs(velocity) > ConstantsOverScroller.S_MIN_FLYWHEEL_NEWVELOCITY));
        if (Math.signum(velocity) != Math.signum(oldVelocity)) {
            flywheelCount2 = 1;
            Log.d(TAG, "Signum mFlywheelCount" + mode + " = 1!");
        } else if (Math.abs(oldVelocity) > ConstantsOverScroller.S_MIN_FLYWHEEL_OLDVELOCITY && Math.abs(velocity) > ConstantsOverScroller.S_MIN_FLYWHEEL_NEWVELOCITY) {
            flywheelCount2 = flywheelCount + 1;
            velocity = (int) (velocity + oldVelocity);
            switch (flywheelCount2) {
                case 8:
                    velocity = (int) (ConstantsOverScroller.S_ACCELERATE_FIRST_RATE * velocity);
                    break;
                case 9:
                case 10:
                case 11:
                case 12:
                case 13:
                    velocity = (int) (ConstantsOverScroller.S_ACCELERATE_SECOND_RATE * velocity);
                    break;
            }
            Log.d(TAG, "Satisfied mFlywheelCount" + mode + " = " + flywheelCount2 + "!");
        } else {
            flywheelCount2 = 1;
            Log.d(TAG, "Unsatisfied mFlywheelCount" + mode + " = 1!");
        }
        if (mode.equals("X")) {
            this.mFlywheelCountX = flywheelCount2;
        } else if (mode.equals("Y")) {
            this.mFlywheelCountY = flywheelCount2;
        }
        return velocity;
    }

    public void notifyHorizontalEdgeReached(int startX, int finalX, int overX) {
        mDeltaTime = getDeltaCurrTime();
        this.mScrollerX.notifyEdgeReached(startX, finalX, overX);
    }

    public void notifyVerticalEdgeReached(int startY, int finalY, int overY) {
        mDeltaTime = getDeltaCurrTime();
        this.mScrollerY.notifyEdgeReached(startY, finalY, overY);
    }

    public boolean isOverScrolled() {
        return ((this.mScrollerX.mFinished || this.mScrollerX.mState == 0) && (this.mScrollerY.mFinished || this.mScrollerY.mState == 0)) ? false : true;
    }

    public void abortAnimation() {
        this.mScrollerX.finish();
        this.mScrollerY.finish();
        cancel();
    }

    public int timePassed() {
        long time = AnimationUtils.currentAnimationTimeMillis();
        long startTime = Math.min(this.mScrollerX.mStartTime, this.mScrollerY.mStartTime);
        return (int) (time - startTime);
    }

    public boolean isScrollingInDirection(float xvel, float yvel) {
        int dx = this.mScrollerX.mFinal - this.mScrollerX.mStart;
        int dy = this.mScrollerY.mFinal - this.mScrollerY.mStart;
        return !isFinished() && Math.signum(xvel) == Math.signum((float) dx) && Math.signum(yvel) == Math.signum((float) dy);
    }

    private int thresholdVelocity(int velocity) {
        if (sEnableThresholdVelocity && Math.abs(velocity) > tmsSpeed) {
            return ((int) Math.signum(velocity)) * tmsSpeed;
        }
        return velocity;
    }

    public void setTmsSpeed(int s) {
        tmsSpeed = s;
    }

    public void initFromContext(double speed_scale, double fling_friction, double cubic_tension, double cubic_friction, double bounce_tension, double bounce_friction) {
        double unused = SplineOverScroller.SPEED_SCALE = speed_scale;
        SpringConfig unused2 = SplineOverScroller.mFlingConfig = new SpringConfig(0.0d, fling_friction);
        SpringConfig unused3 = SplineOverScroller.mCubicConfig = new SpringConfig(cubic_tension, cubic_friction);
        SpringConfig unused4 = SplineOverScroller.mBounceConfig = new SpringConfig(bounce_tension, bounce_friction);
        Log.d(TAG, "initFromContext  fling_friction=" + fling_friction + " cubic_tension=" + cubic_tension + " cubic_friction=" + cubic_friction + " bounce_tension=" + bounce_tension + " bounce_friction=" + bounce_friction);
    }

    public void initCubicConfig(double cubic_tension, double cubic_friction) {
        SpringConfig unused = SplineOverScroller.mCubicConfig = new SpringConfig(cubic_tension, cubic_friction);
    }

    public void initBounceConfig(double bounce_tension, double bounce_friction) {
        SpringConfig unused = SplineOverScroller.mBounceConfig = new SpringConfig(bounce_tension, bounce_friction);
    }

    public void setThresholdFlingVelocity(int velocity) {
        sThresholdFlingVelocitySingle = velocity;
    }

    public void setThresholdFlingVelocityFlywheel(int velocity) {
        sThresholdFlingVelocityFlywheel = velocity;
    }

    public void setRestThresholdVelocity(int velocity) {
        if (velocity < 0) {
            velocity = Math.abs(velocity);
        }
        this.mScrollerX.setRestVelocityThreshold(velocity);
        this.mScrollerY.setRestVelocityThreshold(velocity);
        Log.d(TAG, "mRestVelocityThreshold = " + velocity);
    }

    public void setRestDisplacementThreshold(int displace) {
        this.mScrollerX.setRestDisplacementThreshold(displace);
        this.mScrollerY.setRestDisplacementThreshold(displace);
        Log.d(TAG, "mRestDisplacementThreshold = " + displace);
    }

    public void restDisplacementThreshold() {
        this.mScrollerX.setRestDisplacementThreshold(-1);
        this.mScrollerY.setRestDisplacementThreshold(-1);
        Log.d(TAG, "mRestDisplacementThreshold = -1");
    }

    public void restThresholdVelocity() {
        this.mScrollerX.setRestVelocityThreshold(-1);
        this.mScrollerY.setRestVelocityThreshold(-1);
        Log.d(TAG, "mRestVelocityThreshold = -1");
    }

    public void setEnableThresholdFlingVelocity(boolean enable) {
        sEnableThresholdVelocity = enable;
    }

    public static void setEnableFlywheel(boolean enable) {
        if (enable) {
            sThresholdFlingVelocitySingle = MAX_VELOCITY_SINGLE;
        } else {
            sThresholdFlingVelocitySingle = MAX_VELOCITY_FLYWHEEL;
        }
        sEnableFlywheel = enable;
    }

    public boolean isEnableSmoothSpringBackX() {
        return this.mScrollerX.isEnableSmoothSpringBack();
    }

    public boolean isEnableSmoothSpringBackY() {
        return this.mScrollerY.isEnableSmoothSpringBack();
    }

    public void setEnableSmoothSpringBack(boolean enable) {
        this.mScrollerX.setEnableSmoothSpringBack(enable);
        this.mScrollerY.setEnableSmoothSpringBack(enable);
    }

    public void setEnableSmoothSpringBackX(boolean enable) {
        this.mScrollerX.setEnableSmoothSpringBack(enable);
    }

    public void setEnableSmoothSpringBackY(boolean enable) {
        this.mScrollerY.setEnableSmoothSpringBack(enable);
    }

    public boolean isFlingYState() {
        return this.mScrollerY.mState == 0;
    }

    public boolean isFlingXState() {
        return this.mScrollerX.mState == 0;
    }

    public void setRelayRatio(float ratio) {
        float unused = SplineOverScroller.mRelayRatio1 = ratio;
    }

    public void setRelayRatios(float ratio) {
        float unused = SplineOverScroller.mRelayRatio1s = ratio;
    }

    public void setRelayConfig1(double tension, double friction) {
        SplineOverScroller.mCubicRelayConfig1.tension = tension;
        SplineOverScroller.mCubicRelayConfig1.friction = friction;
    }

    public void setRelayConfig2(double tension, double friction) {
        SplineOverScroller.mCubicRelayConfig2.tension = tension;
        SplineOverScroller.mCubicRelayConfig2.friction = friction;
    }

    public float getRelayRatio1() {
        return SplineOverScroller.mRelayRatio1;
    }

    public float getRelayRatio1s() {
        return SplineOverScroller.mRelayRatio1s;
    }

    public double getConfig1Tension() {
        return SplineOverScroller.mCubicRelayConfig1.tension;
    }

    public double getConfig2Tension() {
        return SplineOverScroller.mCubicRelayConfig2.tension;
    }

    public double getConfig1Friction() {
        return SplineOverScroller.mCubicRelayConfig1.friction;
    }

    public double getConfig2Friction() {
        return SplineOverScroller.mCubicRelayConfig2.friction;
    }

    public void setBounceConfig(double tension, double friction) {
        Log.d(TAG, "setBounceConfig: tension" + SplineOverScroller.mBounceConfig.tension + " , friction=" + SplineOverScroller.mBounceConfig.friction);
        SplineOverScroller.mBounceConfig.tension = tension;
        SplineOverScroller.mBounceConfig.friction = friction;
    }

    public void setBounceEndConfig(double tension, double friction) {
        Log.d(TAG, "setBounceEndConfig: tension" + SplineOverScroller.mBounceEndConfig.tension + " , friction=" + SplineOverScroller.mBounceEndConfig.friction);
        SplineOverScroller.mBounceEndConfig.tension = tension;
        SplineOverScroller.mBounceEndConfig.friction = friction;
    }

    public double getBounceConfigTension() {
        return SplineOverScroller.mBounceConfig.tension;
    }

    public double getBounceConfigFriction() {
        return SplineOverScroller.mBounceConfig.friction;
    }

    public double getBounceEndConfigTension() {
        return SplineOverScroller.mBounceEndConfig.tension;
    }

    public double getBounceEndConfigFriction() {
        return SplineOverScroller.mBounceEndConfig.friction;
    }

    public void setLinearFrictionEnable(boolean enable) {
        this.mScrollerX.setLinearFrictionEnable(enable);
        this.mScrollerY.setLinearFrictionEnable(enable);
    }

    private int getDeltaCurrTime() {
        Context context = this.mContext;
        if (context == null) {
            return 16;
        }
        int rate = VivoUtils.getRefreshRate(context);
        Log.d(TAG, "getDeltaCurrTime rate = " + rate);
        switch (rate) {
            case 30:
                break;
            case 60:
                break;
            case 72:
                break;
            case 90:
                break;
            case 120:
                break;
            case AppTypeInfo.TYPE_SUB_CLOCK /* 144 */:
                break;
        }
        return 16;
    }

    public static class SplineOverScroller {
        private static final int BOUNCE = 3;
        private static final int CUBIC = 1;
        private static final float INFLEXION = 0.35f;
        private static final int SCROLL = 4;
        private static final int SPLINE = 0;
        private float mCurrVelocity;
        private int mCurrentPosition;
        private int mDuration;
        private SpringEstimateUtils mEstimateUtils;
        private int mFinal;
        private boolean mFinished;
        private FlingEstimateUtils mFlingEstimateUtils;
        private SoftReference<FlingListener> mFlingListener;
        private float mPhysicalCoeff;
        private int mSplineDistance;
        private int mSplineDuration;
        private int mStart;
        private float mStartBoundVelocity;
        private long mStartTime;
        private float mVelocity;
        private int relay1;
        private int relay1s;
        private int relay2;
        protected static final float test_bounceconfig_tension = ReboundOverScroller.getPropertyFloat("test_bounceconfig_tension", 120.0f);
        protected static final float test_bounceconfig_friction = ReboundOverScroller.getPropertyFloat("test_bounceconfig_friction", 26.0f);
        protected static final float test_bounceendconfig_tension = ReboundOverScroller.getPropertyFloat("test_bounceendconfig_tension", 260.0f);
        protected static final float test_bounceendconfig_friction = ReboundOverScroller.getPropertyFloat("test_bounceendconfig_friction", 45.0f);
        protected static final float test_cubicconfig_tension = ReboundOverScroller.getPropertyFloat("test_cubicconfig_tension", 176.0f);
        protected static final float test_cubicconfig_friction = ReboundOverScroller.getPropertyFloat("test_cubicconfig_friction", 26.0f);
        protected static final float test_scroll_config_tension = ReboundOverScroller.getPropertyFloat("test_scroll_config_tension", 15.5f);
        protected static final float test_scroll_config_friction = ReboundOverScroller.getPropertyFloat("test_scroll_config_friction", 8.0f);
        protected static final float test_cubic_relay_config1_tension = ReboundOverScroller.getPropertyFloat("test_cubic_relay_config1_tension", 600.0f);
        protected static final float test_cubic_relay_config1_friction = ReboundOverScroller.getPropertyFloat("test_cubic_relay_config1_friction", 56.0f);
        protected static final float test_cubic_relay_config2_tension = ReboundOverScroller.getPropertyFloat("test_cubic_relay_config2_tension", 196.0f);
        protected static final float test_cubic_relay_config2_friction = ReboundOverScroller.getPropertyFloat("test_cubic_relay_config2_friction", 28.0f);
        private static SpringConfig mBounceConfig = new SpringConfig(test_bounceconfig_tension, test_bounceconfig_friction);
        private static SpringConfig mBounceEndConfig = new SpringConfig(test_bounceendconfig_tension, test_bounceendconfig_friction);
        private static SpringConfig mCubicConfig = new SpringConfig(test_cubicconfig_tension, test_cubicconfig_friction);
        private static SpringConfig mScrollingConfig = new SpringConfig(test_scroll_config_tension, test_scroll_config_friction);
        private static SpringConfig mFlingConfig = new SpringConfig(0.0d, 2.0d);
        private static float mRelayRatio1 = 0.9f;
        private static float mRelayRatio1s = 0.7f;
        private static SpringConfig mCubicRelayConfig1 = new SpringConfig(test_cubic_relay_config1_tension, test_cubic_relay_config1_friction);
        private static SpringConfig mCubicRelayConfig2 = new SpringConfig(test_cubic_relay_config2_tension, test_cubic_relay_config2_friction);
        private static float mSpringRestDisplacement = 0.5f;
        private static float mSpringRestSpeed = 10.0f;
        private static double SPEED_SCALE = 1.0d;
        private static float DECELERATION_RATE = (float) (Math.log(0.78d) / Math.log(0.9d));
        private long startSpringTime = 0;
        private boolean mEnableLinearFriction = true;
        private boolean mScrollingPositioning = false;
        private int mOver = 1000;
        private float mFlingFriction = ViewConfiguration.getScrollFriction();
        private int mState = 0;
        private int mFlingMaxRange = Integer.MAX_VALUE;
        private int mFlingMinRange = 0;
        private Interpolator mInp = new DecelerateInterpolator();
        private int mRestDisplacementThreshold = -1;
        private int mRestVelocityThreshold = -1;
        private double startVelForLinearFri = 2000.0d;
        private double K = -6.0E-4d;
        private SpringConfig mTempFlingConfig = new SpringConfig(0.0d, 2.0d);
        private long mDeltaCurrTime = 0;
        private long mLastDeltaCurrTime = 0;
        private long mLastCurrTime = 0;
        private boolean mIsFlingDeltaTimeEnable = true;
        private SpringListener mBoundSpringListener = new SimpleSpringListener() { // from class: com.vivo.multilands.springkit.scorller.ReboundOverScroller.SplineOverScroller.1
            @Override // com.vivo.multilands.springkit.rebound.SimpleSpringListener, com.vivo.multilands.springkit.rebound.SpringListener
            public void onSpringUpdate(Spring spring) {
                SplineOverScroller.this.mCurrVelocity = (float) spring.getVelocity();
                if (Math.signum(SplineOverScroller.this.mCurrVelocity) != Math.signum(SplineOverScroller.this.mStartBoundVelocity)) {
                    SplineOverScroller.this.mSpring.setSpringConfig(SplineOverScroller.mBounceEndConfig);
                    Log.d(ReboundOverScroller.TAG, "When velocity begin reverse.");
                    SplineOverScroller.this.mStartBoundVelocity = SplineOverScroller.this.mCurrVelocity;
                    SplineOverScroller.this.mSpring.removeAllListeners();
                }
            }
        };
        private Spring mSpring = new Spring();

        SplineOverScroller(Context context) {
            this.mSpring.setContext(context);
            this.mEstimateUtils = new SpringEstimateUtils(context);
            this.mFlingEstimateUtils = new FlingEstimateUtils();
            this.mFinished = true;
            float ppi = context.getResources().getDisplayMetrics().density * 160.0f;
            this.mPhysicalCoeff = 386.0878f * ppi * 0.84f;
        }

        public void setFlingDeltaTimeEnable(boolean pFlingDeltaTimeEnable) {
            this.mIsFlingDeltaTimeEnable = pFlingDeltaTimeEnable;
        }

        boolean isEnableSmoothSpringBack() {
            return this.mSpring.isEnableSmoothSpringBack();
        }

        void setEnableSmoothSpringBack(boolean enable) {
            this.mSpring.setEnableSmoothSpringBack(enable);
        }

        public void setLinearFrictionEnable(boolean enable) {
            this.mEnableLinearFriction = enable;
        }

        void setSplineFlingDistanceFriction(float friction) {
            this.mFlingFriction = friction;
        }

        void setFriction(float friction) {
            mFlingConfig.friction = friction;
        }

        void setScrollingPositioningConfig(float tension, float friction) {
            mScrollingConfig.tension = tension;
            mScrollingConfig.friction = friction;
        }

        void setRestDisplacementThreshold(int displace) {
            this.mRestDisplacementThreshold = displace;
        }

        void setRestVelocityThreshold(int velocity) {
            this.mRestVelocityThreshold = velocity;
        }

        void updateScroll(float q) {
            this.mCurrentPosition = this.mStart + Math.round((this.mFinal - this.mStart) * q);
        }

        void startScroll(int start, int distance, int duration) {
            this.mFinished = false;
            this.mStart = start;
            this.mFinal = start + distance;
            this.mStartTime = AnimationUtils.currentAnimationTimeMillis();
            this.mDuration = duration;
            this.mVelocity = 0.0f;
            this.mState = 4;
        }

        void finish() {
            this.mCurrentPosition = this.mFinal;
            this.mFinished = true;
            this.mSpring.setAtRest();
        }

        void setFinalPosition(int position) {
            this.mFinal = position;
            this.mFinished = false;
        }

        void extendDuration(int extend) {
            long time = AnimationUtils.currentAnimationTimeMillis();
            int elapsedTime = (int) (time - this.mStartTime);
            this.mDuration = elapsedTime + extend;
            this.mFinished = false;
        }

        boolean springback(int start, int end) {
            this.mFinished = true;
            this.mFinal = start;
            this.mStart = start;
            this.mVelocity = 0.0f;
            startSpringback(start, end, 0);
            return true ^ this.mFinished;
        }

        boolean springbackVelocity(int start, int end, int velocity, int mode) {
            this.mFinal = start;
            this.mStart = start;
            this.mVelocity = velocity;
            this.mDuration = 0;
            switch (mode) {
                case 0:
                    startWaterSpringback(start, end, velocity);
                    break;
                case 1:
                    startSpringback(start, end, velocity);
                    break;
                case 2:
                    startBoundSpringback(start, end, velocity);
                    break;
            }
            return !this.mFinished;
        }

        boolean springback(int start, int min, int max) {
            this.mFinished = true;
            this.mFinal = start;
            this.mStart = start;
            this.mVelocity = 0.0f;
            this.mDuration = 0;
            if (start < min) {
                startSpringback(start, min, 0);
            } else if (start > max) {
                startSpringback(start, max, 0);
            }
            return true ^ this.mFinished;
        }

        boolean springback(int start, int min, int max, int velocity) {
            this.mFinished = true;
            this.mFinal = start;
            this.mStart = start;
            this.mVelocity = 0.0f;
            this.mDuration = 0;
            if (start < min) {
                startSpringback(start, min, velocity);
            } else if (start > max) {
                startSpringback(start, max, velocity);
            }
            return true ^ this.mFinished;
        }

        private void startWaterSpringback(int start, int end, int velocity) {
            Log.d(ReboundOverScroller.TAG, "start water back");
            this.mFinished = false;
            float f = velocity;
            this.mVelocity = f;
            this.mCurrVelocity = f;
            this.mState = 1;
            this.mStart = start;
            this.mCurrentPosition = start;
            this.mFinal = end;
            this.mStartTime = SystemClock.uptimeMillis();
            this.mSpring.setSpringConfig(mCubicConfig);
            Log.d(ReboundOverScroller.TAG, "mCubicConfig:" + mCubicConfig.tension + " / " + mCubicConfig.friction);
            this.mSpring.setCurrentValue(start);
            int velocity2 = (int) (velocity * SPEED_SCALE);
            this.mSpring.setVelocity(velocity2);
            this.mSpring.setPreciseEnd(false);
            this.mSpring.setRestDisplacementThreshold(this.mRestDisplacementThreshold > 0 ? this.mRestDisplacementThreshold : ReboundOverScroller.sRestDisplacementThresholdMore);
            this.mSpring.setRestSpeedThreshold(this.mRestVelocityThreshold > 0 ? this.mRestVelocityThreshold : ReboundOverScroller.sRestThresholdVelocity);
            this.mSpring.setEndValue(end);
            this.mEstimateUtils.setParams(start, end, velocity2, mCubicConfig, this.mRestDisplacementThreshold > 0 ? this.mRestDisplacementThreshold : ReboundOverScroller.sRestDisplacementThresholdMore, this.mRestVelocityThreshold > 0 ? this.mRestVelocityThreshold : ReboundOverScroller.sRestThresholdVelocity);
            this.mDuration = (int) this.mEstimateUtils.getEstimatedDuration();
        }

        private void startSpringback(final int start, final int end, int velocity) {
            Log.i(ReboundOverScroller.TAG, "startSpringback Cubic back");
            int delta = end - start;
            this.relay1 = ((int) (mRelayRatio1 * delta)) + start;
            this.relay1s = ((int) (mRelayRatio1s * delta)) + start;
            this.relay2 = end;
            this.mFinished = false;
            float f = velocity;
            this.mVelocity = f;
            this.mCurrVelocity = f;
            this.mState = 1;
            this.mStart = start;
            this.mCurrentPosition = start;
            this.mFinal = end;
            this.mStartTime = SystemClock.uptimeMillis();
            this.mSpring.setSpringConfig(mCubicRelayConfig1);
            Log.i(ReboundOverScroller.TAG, "startSpringback startRelay1, friction = " + mCubicRelayConfig1.friction + ", tension = " + mCubicRelayConfig1.tension);
            this.mSpring.setCurrentValue(start);
            int velocity2 = (int) (velocity * SPEED_SCALE);
            this.mSpring.setVelocity(velocity2);
            this.mSpring.setPreciseEnd(true);
            this.mSpring.setRestDisplacementThreshold(this.mRestDisplacementThreshold > 0 ? this.mRestDisplacementThreshold : mSpringRestDisplacement);
            this.mSpring.setRestSpeedThreshold(this.mRestVelocityThreshold > 0 ? this.mRestVelocityThreshold : mSpringRestSpeed);
            this.mSpring.setEndValue(this.relay1);
            this.mSpring.removeAllListeners();
            this.mSpring.addListener(new SimpleSpringListener() { // from class: com.vivo.multilands.springkit.scorller.ReboundOverScroller.SplineOverScroller.2
                @Override // com.vivo.multilands.springkit.rebound.SimpleSpringListener, com.vivo.multilands.springkit.rebound.SpringListener
                public void onSpringUpdate(Spring spring) {
                    int pos = (int) Math.round(spring.getCurrentValue());
                    if ((start > end && pos < SplineOverScroller.this.relay1s) || (start < end && pos > SplineOverScroller.this.relay1s)) {
                        SplineOverScroller.this.mSpring.setSpringConfig(SplineOverScroller.mCubicRelayConfig2);
                        SplineOverScroller.this.mSpring.setEndValue(SplineOverScroller.this.relay2);
                        SplineOverScroller.this.mSpring.removeAllListeners();
                        Log.i(ReboundOverScroller.TAG, "startSpringback startRelay2, friction = " + SplineOverScroller.mCubicRelayConfig2.friction + ", tension = " + SplineOverScroller.mCubicRelayConfig2.tension);
                        SplineOverScroller.this.startSpringTime = SystemClock.elapsedRealtime();
                    }
                }
            });
            this.mEstimateUtils.setParams(start, end, velocity2, mCubicConfig, this.mRestDisplacementThreshold > 0 ? this.mRestDisplacementThreshold : mSpringRestDisplacement, this.mRestVelocityThreshold > 0 ? this.mRestVelocityThreshold : mSpringRestSpeed);
            this.mDuration = (int) this.mEstimateUtils.getEstimatedDuration();
        }

        private void startBoundSpringback(int start, int end, int velocity) {
            Log.i(ReboundOverScroller.TAG, "start bound back , tension=" + mBounceConfig.tension + " , friction=" + mBounceConfig.friction + " , endtension=" + mBounceEndConfig.tension + " , endfriction=" + mBounceEndConfig.friction);
            this.mFinished = false;
            float f = velocity;
            this.mVelocity = f;
            this.mCurrVelocity = f;
            this.mState = 1;
            this.mStart = start;
            this.mCurrentPosition = start;
            this.mFinal = end;
            this.mStartTime = SystemClock.uptimeMillis();
            this.mSpring.setSpringConfig(mBounceConfig);
            this.mSpring.setCurrentValue(start);
            int velocity2 = (int) (velocity * SPEED_SCALE);
            this.mSpring.setVelocity(velocity2);
            this.mSpring.setPreciseEnd(true);
            this.mSpring.setRestDisplacementThreshold(this.mRestDisplacementThreshold > 0 ? this.mRestDisplacementThreshold : mSpringRestDisplacement);
            this.mSpring.setRestSpeedThreshold(this.mRestVelocityThreshold > 0 ? this.mRestVelocityThreshold : mSpringRestSpeed);
            this.mSpring.setEndValue(end);
            this.mSpring.removeAllListeners();
            this.mSpring.addListener(this.mBoundSpringListener);
            this.mEstimateUtils.setParams(start, end, velocity2, mBounceConfig, this.mRestDisplacementThreshold > 0 ? this.mRestDisplacementThreshold : mSpringRestDisplacement, this.mRestVelocityThreshold > 0 ? this.mRestVelocityThreshold : mSpringRestSpeed);
            this.mDuration = (int) this.mEstimateUtils.getEstimatedDuration();
        }

        boolean scrollingPositioning(int start, int end, int velocity, int min, int max, int over) {
            int i;
            int end2;
            int i2;
            int i3;
            int i4;
            int i5;
            int i6;
            Log.d(ReboundOverScroller.TAG, "start scrolling positioning, start = " + start + ", end = " + end);
            this.mOver = over;
            this.mFinished = false;
            float f = velocity;
            this.mVelocity = f;
            this.mCurrVelocity = f;
            this.mDuration = 0;
            this.mStart = start;
            this.mCurrentPosition = start;
            if (start > end) {
                if (this.mRestDisplacementThreshold <= 0) {
                    i6 = ReboundOverScroller.sRestDisplacementThresholdLess;
                } else {
                    i6 = this.mRestDisplacementThreshold;
                }
                end2 = end - i6;
            } else {
                if (this.mRestDisplacementThreshold <= 0) {
                    i = ReboundOverScroller.sRestDisplacementThresholdLess;
                } else {
                    i = this.mRestDisplacementThreshold;
                }
                end2 = end + i;
            }
            this.mFinal = end2;
            if (start > max || start < min) {
                startSpringback(start, start > max ? max : min, velocity);
                return !this.mFinished;
            }
            this.mFlingMaxRange = max;
            this.mFlingMinRange = min;
            Log.i(ReboundOverScroller.TAG, "scrollingPositioning, tension = " + mScrollingConfig.tension + ", friction = " + mScrollingConfig.friction + ", end = " + end2);
            this.mState = 0;
            this.mStartTime = SystemClock.uptimeMillis();
            this.mSpring.setSpringConfig(mScrollingConfig);
            this.mSpring.setCurrentValue(start);
            int velocity2 = (int) (velocity * SPEED_SCALE);
            this.mSpring.setPreciseEnd(false);
            Spring spring = this.mSpring;
            if (this.mRestVelocityThreshold <= 0) {
                i2 = ReboundOverScroller.sRestThresholdVelocity;
            } else {
                i2 = this.mRestVelocityThreshold;
            }
            spring.setRestSpeedThreshold(i2);
            Spring spring2 = this.mSpring;
            if (this.mRestDisplacementThreshold <= 0) {
                i3 = ReboundOverScroller.sRestDisplacementThresholdLess;
            } else {
                i3 = this.mRestDisplacementThreshold;
            }
            spring2.setRestDisplacementThreshold(i3);
            this.mSpring.setVelocity(velocity2);
            this.mSpring.setEndValue(end2);
            SpringEstimateUtils springEstimateUtils = this.mEstimateUtils;
            float f2 = start;
            float f3 = end2;
            SpringConfig springConfig = mScrollingConfig;
            if (this.mRestDisplacementThreshold <= 0) {
                i4 = ReboundOverScroller.sRestDisplacementThresholdLess;
            } else {
                i4 = this.mRestDisplacementThreshold;
            }
            float f4 = i4;
            if (this.mRestVelocityThreshold <= 0) {
                i5 = ReboundOverScroller.sRestThresholdVelocity;
            } else {
                i5 = this.mRestVelocityThreshold;
            }
            springEstimateUtils.setParams(f2, f3, velocity2, springConfig, f4, i5);
            this.mDuration = (int) this.mEstimateUtils.getEstimatedDuration();
            this.mScrollingPositioning = true;
            return !this.mFinished;
        }

        void fling(int start, int velocity, int min, int max, int over) {
            Log.i(ReboundOverScroller.TAG, "start fling");
            int velocity2 = (int) (velocity * SPEED_SCALE);
            this.mOver = over;
            this.mFinished = false;
            float f = velocity2;
            this.mVelocity = f;
            this.mCurrVelocity = f;
            this.mDuration = 0;
            this.mStart = start;
            this.mCurrentPosition = start;
            if (start > max || start < min) {
                startSpringback(start, start > max ? max : min, velocity2);
                return;
            }
            this.mFlingMaxRange = max;
            this.mFlingMinRange = min;
            this.mState = 0;
            this.mFlingEstimateUtils.setParams(start, velocity2, this.mRestVelocityThreshold > 0 ? this.mRestVelocityThreshold : ReboundOverScroller.sRestThresholdVelocity, (float) mFlingConfig.friction);
            Log.d(ReboundOverScroller.TAG, "fling mFlingConfig==================");
            double totalDistance = 0.0d;
            if (velocity2 != 0) {
                int linearFrictionEstimatedDuration = (int) this.mFlingEstimateUtils.getLinearFrictionEstimatedDuration();
                this.mSplineDuration = linearFrictionEstimatedDuration;
                this.mDuration = linearFrictionEstimatedDuration;
                totalDistance = Math.abs(this.mFlingEstimateUtils.getEstimatedValue());
                Log.d(ReboundOverScroller.TAG, "EstimatedDuration=" + this.mDuration + " , EstimatedDistance=" + totalDistance);
            }
            this.mSplineDistance = (int) (Math.signum(velocity2) * totalDistance);
            this.mFinal = this.mSplineDistance + start;
            if (this.mFinal < min) {
                this.mFinal = min;
            }
            if (this.mFinal > max) {
                this.mFinal = max;
            }
            this.mStartTime = SystemClock.uptimeMillis();
            this.mSpring.setCurrentValue(start);
            this.mSpring.setVelocity(velocity2);
            this.mSpring.setSpringConfig(mFlingConfig);
            this.mSpring.removeAllListeners();
            this.mSpring.setPreciseEnd(true);
            this.mSpring.setRestSpeedThreshold(this.mRestVelocityThreshold > 0 ? this.mRestVelocityThreshold : ReboundOverScroller.sRestThresholdVelocity);
            this.mSpring.setRestDisplacementThreshold(this.mRestDisplacementThreshold > 0 ? this.mRestDisplacementThreshold : ReboundOverScroller.sRestDisplacementThresholdMore);
            Log.d(ReboundOverScroller.TAG, "sRestThresholdVelocity=" + ReboundOverScroller.sRestThresholdVelocity + " , mRestDisplacementThreshold=" + this.mRestDisplacementThreshold);
            this.mSpring.setEndValue(start >= max ? min : max);
            this.mScrollingPositioning = false;
        }

        void notifyEdgeReached(int start, int end, int over) {
            Log.d(ReboundOverScroller.TAG, "start notify edge reached. mState=" + this.mState);
            if (this.mState == 0) {
                this.mOver = over;
                float v = (float) this.mSpring.getVelocity();
                Log.i(ReboundOverScroller.TAG, "notifyEdgeReached, start bounce, tension = " + mBounceConfig.tension + ", friction = " + mBounceConfig.friction);
                this.mStartBoundVelocity = v;
                this.mSpring.setSpringConfig(mBounceConfig);
                this.mState = 3;
                this.mStart = start;
                this.mStartTime = SystemClock.uptimeMillis();
                this.mSpring.setCurrentValue(start);
                this.mSpring.setVelocity(v);
                this.mSpring.setPreciseEnd(true);
                this.mSpring.removeAllListeners();
                this.mSpring.addListener(this.mBoundSpringListener);
                this.mSpring.setRestDisplacementThreshold(mSpringRestDisplacement);
                this.mSpring.setRestSpeedThreshold(mSpringRestSpeed);
                this.mSpring.setEndValue(end);
                this.mFinal = end;
                return;
            }
            if (this.mState == 4) {
                this.mCurrentPosition = 0;
                this.mFinal = 0;
                this.mFinished = true;
            }
        }

        boolean continueToSpringBack() {
            switch (this.mState) {
                case 0:
                    if (this.mCurrentPosition < this.mFlingMinRange || (this.mCurrentPosition > this.mFlingMaxRange && this.mVelocity != 0.0f)) {
                        Log.d(ReboundOverScroller.TAG, "over fling need to spring back");
                        if (this.mFlingListener != null && this.mFlingListener.get() != null) {
                            this.mFlingListener.get().continueToSpringBack();
                        }
                        Log.d(ReboundOverScroller.TAG, "mOverflingMinRange=" + this.mFlingMinRange + " , mOverflingMaxRange=" + this.mFlingMaxRange + " , mCurrentPosition=" + this.mCurrentPosition + " , mOver=" + this.mOver);
                        int maxFlingPosition = this.mFlingMaxRange + this.mOver;
                        if (this.mCurrentPosition < this.mFlingMinRange) {
                            if (this.mCurrentPosition > maxFlingPosition) {
                                notifyEdgeReached(maxFlingPosition, this.mFlingMinRange, this.mOver);
                            } else {
                                notifyEdgeReached(this.mCurrentPosition, this.mFlingMinRange, this.mOver);
                            }
                        }
                        if (this.mCurrentPosition > this.mFlingMaxRange) {
                            if (this.mCurrentPosition > maxFlingPosition) {
                                notifyEdgeReached(maxFlingPosition, this.mFlingMaxRange, this.mOver);
                                break;
                            } else {
                                notifyEdgeReached(this.mCurrentPosition, this.mFlingMaxRange, this.mOver);
                                break;
                            }
                        }
                    }
                    break;
            }
            return false;
        }

        protected boolean overScrollBy() {
            Log.d(ReboundOverScroller.TAG, "overScrollBy, mCurrentPosition = " + this.mCurrentPosition + ", mOver = " + this.mOver + ", mFlingMaxRange = " + this.mFlingMaxRange);
            if (this.mCurrentPosition <= this.mOver + this.mFlingMaxRange && this.mCurrentPosition >= this.mFlingMinRange - this.mOver) {
                return false;
            }
            return true;
        }

        boolean update() {
            long current = SystemClock.uptimeMillis();
            long currentTime = current - this.mStartTime;
            if (this.mState == 4) {
                long elapsedTime = current - this.mStartTime;
                if (elapsedTime < this.mDuration) {
                    float fraction = elapsedTime / this.mDuration;
                    float interpolated = this.mInp.getInterpolation(fraction);
                    if (!this.mFinished) {
                        updateScroll(interpolated);
                    }
                    return true;
                }
                finish();
                return false;
            }
            long d = currentTime - this.mLastCurrTime;
            this.mDeltaCurrTime = d < 0 ? this.mDeltaCurrTime : d;
            this.mLastCurrTime = currentTime;
            if (this.mIsFlingDeltaTimeEnable) {
                int deltaTime = ReboundOverScroller.mDeltaTime;
                if (this.mDeltaCurrTime <= 0 || deltaTime <= 0 || this.mDeltaCurrTime > deltaTime * 1.5d || this.mDeltaCurrTime <= deltaTime * 0.5d) {
                    Log.i(ReboundOverScroller.TAG, "update, disable smooth deltatime = " + this.mDeltaCurrTime + " mState = " + this.mState);
                } else if (ReboundOverScroller.FLING_DELTA_TIME_ENABLE) {
                    this.mDeltaCurrTime = deltaTime;
                }
            }
            this.mSpring.advance(this.mDeltaCurrTime / 1000.0d);
            float velocity = (float) this.mSpring.getVelocity();
            this.mCurrVelocity = velocity;
            this.mVelocity = velocity;
            Log.d(ReboundOverScroller.TAG2, "UPDATE : mVelocity=" + this.mVelocity);
            switch (this.mState) {
                case 0:
                    if (this.mEnableLinearFriction && !this.mScrollingPositioning) {
                        double vel = this.mSpring.getCurrentVelocity();
                        if (Math.abs(vel) <= this.startVelForLinearFri) {
                            this.mTempFlingConfig.friction = linearGrowthFriction(Math.abs(vel));
                            this.mSpring.setSpringConfig(this.mTempFlingConfig);
                        }
                    }
                    this.mCurrentPosition = (int) Math.round(this.mSpring.getCurrentValue());
                    if (!continueToSpringBack() && this.mSpring.isAtRest()) {
                        this.mFinal = this.mCurrentPosition;
                    }
                    Log.d(ReboundOverScroller.TAG2, "SPLINE : mCurrentPosition=" + this.mCurrentPosition);
                    return true ^ this.mSpring.isAtRest();
                case 1:
                    this.mCurrentPosition = (int) Math.round(this.mSpring.getCurrentValue());
                    Log.d(ReboundOverScroller.TAG2, "CUBIC : mCurrentPosition=" + this.mCurrentPosition);
                    if (!this.mSpring.isAtRest()) {
                        return true;
                    }
                    Log.d(ReboundOverScroller.TAG, "case CUBIC : spring is reset. deltaTime:" + (SystemClock.elapsedRealtime() - this.startSpringTime));
                    this.mCurrentPosition = 0;
                    if (!this.mSpring.isAtRest()) {
                        this.mSpring.setAtRest();
                    }
                    return false;
                case 2:
                default:
                    return true;
                case 3:
                    this.mCurrentPosition = (int) Math.round(this.mSpring.getCurrentValue());
                    Log.d(ReboundOverScroller.TAG2, "BOUNCE : mCurrentPosition=" + this.mCurrentPosition);
                    if (overScrollBy()) {
                        Log.e(ReboundOverScroller.TAG, "case BOUNCE : current position is too over, rest current spring");
                        if (!this.mSpring.isAtRest()) {
                            this.mSpring.setAtRest();
                        }
                        if (this.mCurrentPosition < this.mFlingMinRange) {
                            this.mCurrentPosition = this.mFlingMinRange - this.mOver;
                            springback(this.mCurrentPosition, this.mFlingMinRange, this.mFlingMaxRange);
                        } else if (this.mCurrentPosition > this.mFlingMaxRange) {
                            this.mCurrentPosition = this.mFlingMaxRange + this.mOver;
                            springback(this.mCurrentPosition, this.mFlingMinRange, this.mFlingMaxRange);
                        }
                    }
                    if (!this.mSpring.isAtRest() || this.mSpring.isExistEndPositionError()) {
                        return true;
                    }
                    Log.d(ReboundOverScroller.TAG, "case BOUNCE : spring is reset");
                    this.mCurrentPosition = 0;
                    if (!this.mSpring.isAtRest()) {
                        this.mSpring.setAtRest();
                    }
                    return false;
            }
        }

        protected void getSplineDistance(int velocity) {
            this.mFlingEstimateUtils.setParams(0.0f, velocity, ReboundOverScroller.sRestThresholdVelocity, (float) mFlingConfig.friction);
            if (velocity != 0) {
                this.mSplineDuration = (int) this.mFlingEstimateUtils.getLinearFrictionEstimatedDuration();
                this.mSplineDistance = (int) this.mFlingEstimateUtils.getLinearFrictionEstimatedValue();
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addFlingListener(FlingListener listener) {
            if (listener != null) {
                this.mFlingListener = new SoftReference<>(listener);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void removeFlingListener() {
            if (this.mFlingListener != null) {
                this.mFlingListener.clear();
                this.mFlingListener = null;
            }
        }

        private float linearGrowthFriction(double vel) {
            double start = this.startVelForLinearFri;
            double newFriction = ((vel - start) * this.K) + mFlingConfig.friction;
            return (float) newFriction;
        }
    }

    public void create() {
        destroy();
        this.mSpringSystem = SpringSystem.create();
    }

    public void destroy() {
        if (this.mSpringSystem != null) {
            this.mSpringSystem.removeAllListeners();
            this.mSpringSystem = null;
        }
    }

    public void addListener(ScrollerListener listener) {
        if (listener != null) {
            this.mListener = new SoftReference<>(listener);
        }
    }

    public void start(ScrollerListener listener) {
        addListener(listener);
        start();
    }

    public void start() {
        if (this.mSpringSystem == null) {
            this.mSpringSystem = SpringSystem.create();
        }
        this.mSystemListener = new SpringSystemListener() { // from class: com.vivo.multilands.springkit.scorller.ReboundOverScroller.1
            @Override // com.vivo.multilands.springkit.rebound.SpringSystemListener
            public void onBeforeIntegrate(BaseSpringSystem springSystem) {
            }

            @Override // com.vivo.multilands.springkit.rebound.SpringSystemListener
            public void onAfterIntegrate(BaseSpringSystem springSystem) {
                ScrollerListener sl;
                ScrollerListener sl2;
                if (ReboundOverScroller.this.computeScrollOffset()) {
                    synchronized (ReboundOverScroller.this.lockListener) {
                        if (ReboundOverScroller.this.mListener != null && (sl2 = (ScrollerListener) ReboundOverScroller.this.mListener.get()) != null) {
                            sl2.update();
                        }
                    }
                    return;
                }
                Log.d(ReboundOverScroller.TAG, "onAfterIntegrate: end");
                synchronized (ReboundOverScroller.this.lockListener) {
                    if (ReboundOverScroller.this.mListener != null && (sl = (ScrollerListener) ReboundOverScroller.this.mListener.get()) != null) {
                        sl.stop();
                    }
                }
                ReboundOverScroller.this.cancel();
            }
        };
        this.mSpringSystem.activateSpring(this.mSystemListener);
    }

    public void cancel() {
        synchronized (this.lockListener) {
            if (this.mListener != null) {
                this.mListener.clear();
                this.mListener = null;
            }
        }
        if (this.mSpringSystem != null) {
            Log.d(TAG, "cancel and removeAllListeners");
            this.mSpringSystem.removeAllListeners();
            if (this.mSystemListener != null) {
                this.mSystemListener = null;
            }
        }
    }

    public void addFlingListener(FlingListener listener) {
        this.mScrollerX.addFlingListener(listener);
        this.mScrollerY.addFlingListener(listener);
    }

    public void removeFlingListener() {
        this.mScrollerX.removeFlingListener();
        this.mScrollerY.removeFlingListener();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static float getPropertyFloat(String shortName, float defaultValue) {
        return Float.parseFloat(VivoUtils.getPropertyString("persis.debug." + shortName, String.valueOf(defaultValue)));
    }

    static class ViscousFluidInterpolator implements Interpolator {
        private static final float VISCOUS_FLUID_NORMALIZE = 1.0f / viscousFluid(1.0f);
        private static final float VISCOUS_FLUID_OFFSET = 1.0f - (VISCOUS_FLUID_NORMALIZE * viscousFluid(1.0f));
        private static final float VISCOUS_FLUID_SCALE = 8.0f;

        ViscousFluidInterpolator() {
        }

        private static float viscousFluid(float x) {
            float x2 = x * 8.0f;
            if (x2 < 1.0f) {
                return x2 - (1.0f - ((float) Math.exp(-x2)));
            }
            return 0.36787945f + ((1.0f - 0.36787945f) * (1.0f - ((float) Math.exp(1.0f - x2))));
        }

        @Override // android.animation.TimeInterpolator
        public float getInterpolation(float input) {
            float interpolated = VISCOUS_FLUID_NORMALIZE * viscousFluid(input);
            if (interpolated > 0.0f) {
                return VISCOUS_FLUID_OFFSET + interpolated;
            }
            return interpolated;
        }
    }
}
