package vivo.app.backup;

import android.util.Slog;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes.dex */
public class BRTimeoutMonitor {
    private final String TAG;
    private BRTimeoutTask mBRTimeoutTask;
    private String mFlag;
    private OnTimeoutListener mListener;
    private volatile long mPulseTime;
    private volatile boolean mRunning;
    private Timer mTimer;
    private int mToken;

    public interface OnTimeoutListener {
        void onTimeout(int i, String str, String str2);
    }

    public BRTimeoutMonitor(String tag, int token) {
        this.TAG = tag;
        this.mToken = token;
        init();
    }

    private void init() {
        this.mTimer = new Timer();
        this.mBRTimeoutTask = null;
        this.mRunning = false;
        this.mPulseTime = 0L;
        this.mFlag = "default";
        this.mListener = null;
    }

    public void start(long interval) {
        if (!this.mRunning) {
            try {
                this.mBRTimeoutTask = new BRTimeoutTask(interval);
                this.mRunning = true;
                pulse();
                Slog.i(this.TAG, "start BRTimeoutMonitor ,interval=" + interval);
                this.mTimer.schedule(this.mBRTimeoutTask, 0L, 1000L);
            } catch (Exception e) {
                Slog.e(this.TAG, "Exception at start BRTimeoutMonitor ", e);
            }
        }
    }

    public void cancel() {
        if (this.mRunning) {
            Slog.i(this.TAG, "cancel BRTimeoutMonitor ");
            this.mRunning = false;
            this.mBRTimeoutTask.cancel();
        }
    }

    public void pulse() {
        this.mPulseTime = System.currentTimeMillis();
    }

    public void pulse(String flag) {
        this.mPulseTime = System.currentTimeMillis();
        if (flag != null) {
            this.mFlag = flag;
        }
    }

    public synchronized void setOnTimeoutListener(OnTimeoutListener listener) {
        this.mListener = listener;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void handleTimeout() {
        if (this.mListener != null) {
            this.mListener.onTimeout(this.mToken, this.mFlag, this.TAG);
        }
    }

    class BRTimeoutTask extends TimerTask {
        private long mInterval;

        public BRTimeoutTask(long interval) {
            this.mInterval = interval;
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            if (System.currentTimeMillis() - BRTimeoutMonitor.this.mPulseTime > this.mInterval) {
                Slog.e(BRTimeoutMonitor.this.TAG, "BRTimeoutMonitor: Timeout, last flag: " + BRTimeoutMonitor.this.mFlag);
                BRTimeoutMonitor.this.mRunning = false;
                cancel();
                BRTimeoutMonitor.this.handleTimeout();
            }
        }
    }
}
