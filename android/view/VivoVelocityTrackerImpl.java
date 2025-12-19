package android.view;

import android.os.SystemClock;
import android.os.SystemProperties;
import com.vivo.common.utils.VLog;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;

/* loaded from: classes.dex */
public class VivoVelocityTrackerImpl implements IVivoVelocityTracker {
    private static final int CALLER_DEPTH = 7;
    private static final int CALLER_START_OFFEST = 5;
    private static final String TAG = "VivoVelocityTrackerImpl";
    private static boolean sNeedCheckCaller;
    private VelocityTracker mVelocityTracker;
    private float mXVelocity;
    private float mYVelocity;
    private static final int TIME_RANGE_START = SystemProperties.getInt("persis.vivo.time.range.start", 30);
    private static final int TIME_RANGE_END = SystemProperties.getInt("persis.vivo.time.range.start", 100);
    private static final int POINTER_COUNT = SystemProperties.getInt("persis.vivo.pointer.count", 100);
    private static final int CHECKTIME = SystemProperties.getInt("persis.vivo.check.time", 100);
    private static final int CHECKVELOCITY = SystemProperties.getInt("persis.vivo.check.velocity", 1200);
    private static final boolean DEBUG_PHYSICAL = SystemProperties.getBoolean("persist.debug.velocitytracker_log_enable", false);
    private static final boolean DEBUG_CALL_STACK = SystemProperties.getBoolean("persist.debug.velocitytracker_callstack_enable", false);
    private static final String[] PHYCICAL_SCROLL_VIEW_CLASSES = {"androidx.recyclerview.widget.RecyclerView", "android.support.v7.widget.RecyclerView", "android.widget.AbsListView", "android.widget.HorizontalScrollView", "android.widget.ScrollView"};
    private static final HashMap<String, Class<?>> PHYCICAL_SCROLL_VIEW_MAPS = new HashMap<>();
    private boolean mHasChecked = false;
    private boolean mNeedPhycicalScroll = false;
    private LinkedList<VelocityRecord> history = new LinkedList<>();
    private int mUnits = 1;
    private float mMaxVelocity = Float.MAX_VALUE;
    private int mTouchId = 0;
    private ClassLoader mClassLoader = Thread.currentThread().getContextClassLoader();

    static {
        try {
            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            if (classLoader != null && !classLoader.toString().contains("/system/framework/services.jar")) {
                for (String className : PHYCICAL_SCROLL_VIEW_CLASSES) {
                    try {
                        Class<?> clazz = classLoader.loadClass(className);
                        if (clazz != null) {
                            PHYCICAL_SCROLL_VIEW_MAPS.put(className, clazz);
                        }
                    } catch (ClassNotFoundException e) {
                        if (DEBUG_PHYSICAL) {
                            VLog.d(TAG, "loadClass throw exception:" + e);
                        }
                    }
                }
                if (DEBUG_PHYSICAL) {
                    Iterator<String> it = PHYCICAL_SCROLL_VIEW_MAPS.keySet().iterator();
                    while (it.hasNext()) {
                        VLog.d(TAG, "class loaded: " + it.next());
                    }
                }
                sNeedCheckCaller = true;
            } else {
                sNeedCheckCaller = false;
            }
        } catch (Exception e2) {
            if (DEBUG_PHYSICAL) {
                VLog.d(TAG, "init throw exception: " + e2);
            }
        }
        sNeedCheckCaller = true;
    }

    private static class VelocityRecord {
        int id;
        long timeStamp;
        float xv;
        float yv;

        private VelocityRecord() {
        }
    }

    public VivoVelocityTrackerImpl(VelocityTracker velocityTracker) {
        this.mVelocityTracker = velocityTracker;
    }

    private void checkCaller() {
        long currentTime = System.nanoTime();
        StackTraceElement[] stackTraceElements = Thread.currentThread().getStackTrace();
        this.mNeedPhycicalScroll = isCallByPhycicalScollerView(stackTraceElements);
        long costTime = System.nanoTime() - currentTime;
        if (costTime > 5000000) {
            VLog.d(TAG, "checkCaller took " + (costTime / 1000000.0f) + "ms!");
        }
        if (DEBUG_PHYSICAL) {
            VLog.d(TAG, "mNeedPhycicalScroll = " + this.mNeedPhycicalScroll + ", this = " + this);
            VLog.d(TAG, "checkCaller took " + (costTime / 1000000.0f) + "ms");
        }
        this.mHasChecked = true;
    }

    public void addMovement(MotionEvent event) {
        if (sNeedCheckCaller && !this.mHasChecked) {
            checkCaller();
            if (DEBUG_PHYSICAL) {
                VLog.d(TAG, "addMovement computeCurrentVelocity mNeedPhycicalScroll = " + this.mNeedPhycicalScroll);
            }
        }
        if (this.mNeedPhycicalScroll) {
            addVelocity(event);
        }
    }

    private void addVelocity(MotionEvent event) {
        int index = event.getActionIndex();
        int id = event.getPointerId(index);
        if (event.getAction() == 0) {
            this.mTouchId = event.getActionIndex();
        }
        if (event.getAction() == 2 && this.mTouchId != id) {
            this.mTouchId = id;
            if (DEBUG_PHYSICAL) {
                VLog.i(TAG, "pointerId changed, clear..");
            }
            this.history.clear();
        }
        this.mVelocityTracker.computeCurrentVelocityOrigin(1000);
        VelocityRecord velociity = new VelocityRecord();
        velociity.timeStamp = SystemClock.uptimeMillis();
        velociity.xv = this.mVelocityTracker.getOriginXVelocity(id);
        velociity.yv = this.mVelocityTracker.getOriginYVelocity(id);
        velociity.id = id;
        if (DEBUG_PHYSICAL) {
            VLog.v(TAG, String.format("addVelocity: vx %f, vy %f", Float.valueOf(velociity.xv), Float.valueOf(velociity.yv)));
        }
        this.history.add(velociity);
        if (this.history.size() > POINTER_COUNT) {
            this.history.remove(0);
        }
    }

    private void updateNewVelocity() {
        if (this.history.size() < 2) {
            if (DEBUG_PHYSICAL) {
                VLog.d(TAG, "updateNewVelocity, size < 2, return!");
                return;
            }
            return;
        }
        int size = this.history.size() - 2;
        if (DEBUG_PHYSICAL) {
            for (int j = 0; j < this.history.size(); j++) {
                VLog.d(TAG, "updateNewVelocity, j = " + j + ", original xv = " + this.history.get(j).xv + ", yv = " + this.history.get(j).yv + ", id = " + this.history.get(j).id);
            }
        }
        float v = this.history.getLast().xv;
        if (DEBUG_PHYSICAL) {
            VLog.d(TAG, "updateNewVelocity, original xv = " + v);
        }
        if (Math.abs(v) < CHECKVELOCITY) {
            int i = size;
            while (true) {
                if (i <= 0 || this.history.getLast().timeStamp - this.history.get(i).timeStamp > CHECKTIME) {
                    break;
                }
                if (this.history.get(i).xv * v < 0.0d) {
                    v = 0.0f;
                    break;
                }
                i--;
            }
        }
        this.mXVelocity = v;
        if (this.mUnits != 1000) {
            this.mXVelocity = (this.mUnits * v) / 1000.0f;
        }
        if (DEBUG_PHYSICAL) {
            VLog.i(TAG, "updateNewVelocity, new xv = " + this.mXVelocity);
        }
        float v2 = this.history.getLast().yv;
        if (DEBUG_PHYSICAL) {
            VLog.d(TAG, "updateNewVelocity, original yv = " + v2 + ", size = " + size);
        }
        if (Math.abs(v2) < CHECKVELOCITY) {
            int i2 = size;
            while (true) {
                if (i2 <= 0) {
                    break;
                }
                long deltaTime = this.history.getLast().timeStamp - this.history.get(i2).timeStamp;
                if (deltaTime <= CHECKTIME) {
                    if (this.history.get(i2).yv * v2 < 0.0d) {
                        v2 = 0.0f;
                        break;
                    }
                    i2--;
                } else if (DEBUG_PHYSICAL) {
                    VLog.e(TAG, "updateNewVelocity, break deltaTime = " + deltaTime);
                }
            }
        }
        this.mYVelocity = v2;
        if (this.mUnits != 1000) {
            this.mYVelocity = (this.mUnits * v2) / 1000.0f;
        }
        if (DEBUG_PHYSICAL) {
            VLog.i(TAG, "updateNewVelocity, yv = " + this.mYVelocity);
        }
    }

    public void computeCurrentVelocity(int units, float maxVelocity) {
        if (DEBUG_PHYSICAL) {
            VLog.d(TAG, "computeCurrentVelocity mNeedPhycicalScroll = " + this.mNeedPhycicalScroll + ", units = " + units + ", this = " + this);
        }
        if (this.mNeedPhycicalScroll) {
            this.mUnits = units;
            this.mMaxVelocity = maxVelocity;
            updateNewVelocity();
        }
    }

    public void clear() {
        if (DEBUG_PHYSICAL) {
            VLog.d(TAG, "clear");
        }
        this.mUnits = 1;
        this.mMaxVelocity = Float.MAX_VALUE;
        this.history.clear();
    }

    public float getXVelocity(int id) {
        if (this.mXVelocity > this.mMaxVelocity) {
            this.mXVelocity = this.mMaxVelocity;
        } else if (this.mXVelocity < (-this.mMaxVelocity)) {
            this.mXVelocity = -this.mMaxVelocity;
        }
        return this.mXVelocity;
    }

    public float getYVelocity(int id) {
        if (this.mYVelocity > this.mMaxVelocity) {
            this.mYVelocity = this.mMaxVelocity;
        } else if (this.mYVelocity < (-this.mMaxVelocity)) {
            this.mYVelocity = -this.mMaxVelocity;
        }
        return this.mYVelocity;
    }

    public boolean hasValidVelocity() {
        boolean result = this.mNeedPhycicalScroll && this.history.size() >= 2;
        if (DEBUG_PHYSICAL) {
            VLog.d(TAG, "hasValidVelocity = " + result);
        }
        return result;
    }

    private boolean isCallByPhycicalScollerView(StackTraceElement[] stackTraceElements) throws ClassNotFoundException {
        try {
            if (DEBUG_PHYSICAL && DEBUG_CALL_STACK) {
                for (int i = 0; i < stackTraceElements.length; i++) {
                    VLog.d(TAG, i + "    " + stackTraceElements[i].getClassName() + "." + stackTraceElements[i].getMethodName() + ":" + stackTraceElements[i].getLineNumber());
                }
                VLog.e(TAG, "===============================================");
            }
            int depth = Math.min(7, stackTraceElements.length);
            int start = Math.min(5, stackTraceElements.length);
            for (int i2 = start; i2 < depth; i2++) {
                if (DEBUG_PHYSICAL && DEBUG_CALL_STACK) {
                    VLog.w(TAG, i2 + "    " + stackTraceElements[i2].getClassName() + "." + stackTraceElements[i2].getMethodName() + ":" + stackTraceElements[i2].getLineNumber());
                }
                Class<?> clazz = this.mClassLoader.loadClass(stackTraceElements[i2].getClassName());
                if (PHYCICAL_SCROLL_VIEW_MAPS.containsKey(stackTraceElements[i2].getClassName()) || isAssignbleFromPhycicalView(clazz)) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            VLog.w(TAG, "isCallByPhycicalScollerView throw exception: " + e);
            return false;
        }
    }

    private boolean isAssignbleFromPhycicalView(Class<?> clazz) {
        for (Class<?> phycicalScrollView : PHYCICAL_SCROLL_VIEW_MAPS.values()) {
            if (phycicalScrollView.isAssignableFrom(clazz)) {
                return true;
            }
        }
        return false;
    }
}
