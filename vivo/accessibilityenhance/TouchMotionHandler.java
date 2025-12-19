package vivo.accessibilityenhance;

import android.content.Context;
import android.content.Intent;
import android.graphics.PointF;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemProperties;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.widget.FrameLayout;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class TouchMotionHandler {
    private static final String ACTION_DOUBLE_PRESS_ACCESSIBILITYENHANCE = "com.vivo.accessibilityenhance.action.double.TRIGGER";
    private static final String ACTION_SINGLE_PRESS_ACCESSIBILITYENHANCE = "com.vivo.accessibilityenhance.action.TRIGGER";
    private static final String CAMERA_PKG = "com.android.camera";
    private static final int FINGER_MAX_MOVING_DISTANCE = 48;
    private static final int FINGER_PRESS_DURATION = 200;
    private static final String FOS_LAUNCHER_PKG = "com.bbk.launcher2";
    private static final int MSG_HANDLE_DOUBLE_LONGPRESS = 1;
    private static final int MSG_HANDLE_LONGPRESS = 0;
    private static final String PACKAGE_ACCESSIBILITYENHANCE = "com.vivo.accessibilityenhance";
    private static final List<String> PKG_BLACK_LIST = new ArrayList();
    private static final String TAG = "TouchMotionHandler";
    private static final String VOS_LAUNCHER_PKG = "com.android.launcher3";
    private Context mContext;
    private FrameLayout mDecorView;
    private boolean mIsFilter;
    private LongPressHandler mLongPressHandler;
    private int mLongPressTimeout;
    private float mScrollWander;
    private long mFirstPressDownTime = 0;
    private PointF mFirstDownPoint = null;
    private PointF mPressDownPoint1F = null;
    private PointF mPressDownPoint2F = null;

    static {
        PKG_BLACK_LIST.add(FOS_LAUNCHER_PKG);
        PKG_BLACK_LIST.add(VOS_LAUNCHER_PKG);
        PKG_BLACK_LIST.add(CAMERA_PKG);
    }

    public TouchMotionHandler(FrameLayout decorView, Context context) {
        this.mIsFilter = false;
        this.mIsFilter = !Looper.getMainLooper().isCurrentThread();
        if (this.mIsFilter) {
            VLog.w(TAG, "TouchMotionHandler init abort, thread is not on main");
            return;
        }
        this.mContext = context.getApplicationContext();
        this.mDecorView = decorView;
        this.mLongPressHandler = new LongPressHandler();
        this.mLongPressTimeout = SystemProperties.getInt("persist.sys.content.long.press.time", 1000);
        this.mScrollWander = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    public void onAttached(int windowType) {
        VLog.i(TAG, "handler onAttached");
        if (this.mContext != null && PKG_BLACK_LIST.contains(this.mContext.getPackageName())) {
            this.mIsFilter = true;
            VLog.i(TAG, "Launcher App or camera filtered");
        } else if (windowType >= 1000) {
            this.mIsFilter = true;
            VLog.i(TAG, "window type filtered");
        }
    }

    public void onDetached() {
        if (this.mIsFilter) {
            VLog.w(TAG, "handler onDetached abort");
        } else {
            cancelLongPressTask();
            VLog.i(TAG, "handler onDetached");
        }
    }

    public void dispatchTouchEvent(MotionEvent event) {
        if (!this.mIsFilter && this.mDecorView.getParent() == this.mDecorView.getViewRootImpl()) {
            switch (event.getActionMasked()) {
                case 0:
                    this.mFirstPressDownTime = System.currentTimeMillis();
                    PointF point = new PointF(event.getRawX(), event.getRawY());
                    this.mFirstDownPoint = point;
                    scheduleLongPressTask(point);
                    break;
                case 1:
                case 3:
                case 6:
                    cancelLongPressTask();
                    cancelDoubleLongPressTask();
                    break;
                case 2:
                    if (event.getPointerCount() == 1) {
                        onSingleFingerMoved(event);
                        break;
                    } else if (event.getPointerCount() == 2) {
                        onDoubleFingersMoved(event);
                        break;
                    }
                    break;
                case 5:
                    cancelLongPressTask();
                    if (event.getPointerCount() > 2) {
                        cancelDoubleLongPressTask();
                        break;
                    } else if (event.getPointerCount() == 2 && System.currentTimeMillis() - this.mFirstPressDownTime <= 200) {
                        this.mPressDownPoint1F = new PointF(event.getRawX(), event.getRawY());
                        this.mPressDownPoint2F = new PointF(event.getRawX(1), event.getRawY(1));
                        scheduleDoubleLongPressTask(this.mPressDownPoint1F, this.mPressDownPoint2F);
                        break;
                    }
                    break;
            }
        }
    }

    private void onSingleFingerMoved(MotionEvent event) {
        if (this.mFirstDownPoint == null) {
            VLog.i(TAG, "onSingleFingerMoved mFirstDownPoint is null");
            return;
        }
        float dist_x = Math.abs(event.getRawX() - this.mFirstDownPoint.x);
        float dist_y = Math.abs(event.getRawY() - this.mFirstDownPoint.y);
        if (Math.sqrt((dist_x * dist_x) + (dist_y * dist_y)) > this.mScrollWander) {
            cancelLongPressTask();
        }
    }

    private void onDoubleFingersMoved(MotionEvent motionEvent) {
        if (this.mPressDownPoint1F == null || this.mPressDownPoint2F == null) {
            VLog.i(TAG, "onDoubleFingersMoved mPressDownPoint1F or mPressDownPoint2F is null");
            return;
        }
        float curX1 = motionEvent.getRawX();
        float curY1 = motionEvent.getRawY();
        float dist_x1 = Math.abs(curX1 - this.mPressDownPoint1F.x);
        float dist_y1 = Math.abs(curY1 - this.mPressDownPoint1F.y);
        if (Math.sqrt((dist_x1 * dist_x1) + (dist_y1 * dist_y1)) > 48.0d) {
            cancelDoubleLongPressTask();
            return;
        }
        float curX2 = motionEvent.getRawX(1);
        float curY2 = motionEvent.getRawY(1);
        float dist_x2 = Math.abs(curX2 - this.mPressDownPoint2F.x);
        float dist_y2 = Math.abs(curY2 - this.mPressDownPoint2F.y);
        if (Math.sqrt((dist_x2 * dist_x2) + (dist_y2 * dist_y2)) > 48.0d) {
            cancelDoubleLongPressTask();
        }
    }

    private void scheduleLongPressTask(PointF point) {
        this.mLongPressHandler.sendMessageDelayed(this.mLongPressHandler.obtainMessage(0, point), this.mLongPressTimeout);
    }

    private void scheduleDoubleLongPressTask(PointF point1, PointF point2) {
        Message message = Message.obtain(this.mLongPressHandler, 1);
        Bundle bundle = new Bundle();
        bundle.putParcelable("point1", point1);
        bundle.putParcelable("point2", point2);
        message.setData(bundle);
        this.mLongPressHandler.sendMessageDelayed(message, this.mLongPressTimeout);
    }

    private void cancelLongPressTask() {
        this.mLongPressHandler.removeMessages(0);
    }

    private void cancelDoubleLongPressTask() {
        this.mLongPressHandler.removeMessages(1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startAccessibilityEnhance(PointF point) {
        VLog.i(TAG, "start accessibilityenhance");
        startAccessibilityEnhanceDouble(point, null, ACTION_SINGLE_PRESS_ACCESSIBILITYENHANCE);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startAccessibilityEnhanceDouble(PointF point1, PointF point2, String intentAction) {
        try {
            VLog.i(TAG, "start startAccessibilityEnhanceDouble");
            Intent intent = new Intent();
            intent.setAction(intentAction);
            intent.setPackage(PACKAGE_ACCESSIBILITYENHANCE);
            float f = -1.0f;
            intent.putExtra("pointX", point1 == null ? -1.0f : point1.x);
            intent.putExtra("pointY", point1 == null ? -1.0f : point1.y);
            intent.putExtra("pointX1", point2 == null ? -1.0f : point2.x);
            if (point2 != null) {
                f = point2.y;
            }
            intent.putExtra("pointY1", f);
            this.mContext.startService(intent);
        } catch (Throwable th) {
        }
    }

    class LongPressHandler extends Handler {
        LongPressHandler() {
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 0:
                    PointF point = (PointF) msg.obj;
                    TouchMotionHandler.this.startAccessibilityEnhance(point);
                    break;
                case 1:
                    Bundle data = msg.getData();
                    PointF point1 = (PointF) data.getParcelable("point1");
                    PointF point2 = (PointF) data.getParcelable("point2");
                    TouchMotionHandler.this.startAccessibilityEnhanceDouble(point1, point2, TouchMotionHandler.ACTION_DOUBLE_PRESS_ACCESSIBILITYENHANCE);
                    break;
            }
        }
    }
}
