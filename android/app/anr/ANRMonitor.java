package android.app.anr;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.MessageQueue;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.ArrayMap;
import android.util.Printer;
import android.util.TimeUtils;
import com.android.internal.util.FastPrintWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import libcore.io.IoUtils;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class ANRMonitor {
    private static final int DURATION_DUMP_PROCESS_TRACE_SEC = 5;
    private static final int DURATION_GET_MSG_STACK_TRACE = 1000;
    private static final int DURATION_GET_MSG_STACK_TRACE_SYSTEM = 500;
    private static final int DURATION_MAX_RECORDS = 30000;
    private static final int DURATION_RECORD_MSG_TIMEOUT = 750;
    private static final int DURATION_RECORD_MSG_TIMEOUT_SYSTEM = 350;
    private static final String KEY_BEGIN_TIME = "b_t";
    private static final String KEY_CURRENT_TIME = "c_t";
    private static final String KEY_MSG_KEY = "m_k";
    private static final String KEY_SEPARATOR = "|";
    private static final int MAX_TRACES_SIZE = 131072;
    private static final int MSG_GET_STACK_TRACE_IF_NEED = 1003;
    private static final int MSG_LOOPER_IDLE_TIMEOUT = 1000;
    private static final int MSG_POST_DISPATCH = 111;
    private static final int MSG_RECORD_IDLE_TIME = 110;
    private static final String SAME_TRACE_PLACEHOLDER = "-";
    private static final String TAG = "ANRMonitor";
    private static ANRManager sManager;
    private static ANRMonitor sMonitor;
    private MsgStateRecord mCachedRecords;
    private volatile int mEnabledLevel;
    private final Handler mHandler;
    private Printer mLooperPrinter;
    private final Looper mMainLooper;
    private static boolean sDebug = false;
    private static final LinkedList<MsgStateRecord> PENDING_LOGS = new LinkedList<>();
    private final StringBuilder mPendingMessages = new StringBuilder();
    private final List<String> mTraces = new ArrayList(4);
    private final List<Integer> mTracesDuration = new ArrayList(4);
    private final StringBuilder mStringBuilder = new StringBuilder();
    private final StringBuilder mMessageKeyBuilder = new StringBuilder();
    private volatile boolean mIdleNow = true;
    private volatile long mBeginDispatchTime = 0;
    private volatile long mBeginCpuTime = 0;
    private volatile long mIdleBeginTime = -1;
    private volatile String mDispatchingMessage = null;
    private int mDurationGetTrace = 1000;
    private int mDurationRecordMsg = DURATION_RECORD_MSG_TIMEOUT;
    private int mCurrentTracesSize = 0;

    public static void init(Context context, Looper looper) {
        if (sMonitor != null) {
            VSlog.w(TAG, "ANRMonitor is already initialized.");
            return;
        }
        if (looper == null) {
            VSlog.w(TAG, "looper is null");
            return;
        }
        sManager = ANRManager.getDefault(context);
        sMonitor = new ANRMonitor(looper, ANRManager.getMonitorLevel(context.getPackageName()));
        sDebug = sMonitor.mEnabledLevel == 3;
        if (sMonitor.mEnabledLevel != 0) {
            VSlog.d(TAG, "initialized for " + context.getPackageName() + " with level: " + sMonitor.mEnabledLevel);
        }
    }

    public static ANRMonitor getInstance() {
        return sMonitor;
    }

    public static void setMonitorLevel(int enableLevel) {
        int oldLevel = sMonitor.mEnabledLevel;
        sManager.setMonitorLevel(enableLevel);
        sMonitor.mEnabledLevel = enableLevel;
        sMonitor.updateDurationTime();
        if (sDebug) {
            VSlog.d(TAG, "enable level changed to " + enableLevel + ", old level is " + oldLevel);
        }
    }

    private ANRMonitor(Looper looper, int enableLevel) {
        this.mMainLooper = looper;
        this.mMainLooper.setMonitor(this);
        HandlerThread thread = new HandlerThread(TAG);
        thread.start();
        this.mHandler = new MyHandler(thread.getLooper());
        Looper.myQueue().addIdleHandler(new MessageQueue.IdleHandler() { // from class: android.app.anr.ANRMonitor$$ExternalSyntheticLambda0
            @Override // android.os.MessageQueue.IdleHandler
            public final boolean queueIdle() {
                return this.f$0.lambda$new$0();
            }
        });
        this.mEnabledLevel = enableLevel;
        updateDurationTime();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$new$0() {
        onIdleInternal();
        return true;
    }

    private void updateDurationTime() {
        if (this.mEnabledLevel == 3) {
            this.mDurationGetTrace = 500;
            this.mDurationRecordMsg = DURATION_RECORD_MSG_TIMEOUT_SYSTEM;
            sDebug = true;
        } else {
            this.mDurationGetTrace = 1000;
            this.mDurationRecordMsg = DURATION_RECORD_MSG_TIMEOUT;
            sDebug = false;
        }
    }

    public void beginDispatch(Message msg) {
        if (this.mEnabledLevel == 0) {
            return;
        }
        this.mIdleNow = false;
        if (this.mIdleBeginTime > 0) {
            Message m = this.mHandler.obtainMessage(110);
            ArrayMap<String, Object> map = new ArrayMap<>(2);
            map.put(KEY_BEGIN_TIME, Long.valueOf(this.mIdleBeginTime));
            map.put(KEY_CURRENT_TIME, Long.valueOf(SystemClock.elapsedRealtime()));
            m.obj = map;
            this.mHandler.sendMessage(m);
            this.mIdleBeginTime = -1L;
        }
        this.mHandler.removeMessages(1000);
        this.mDispatchingMessage = messageToKey(msg);
        this.mBeginDispatchTime = SystemClock.elapsedRealtimeNanos();
        this.mBeginCpuTime = SystemClock.currentThreadTimeMicro();
        if (msg.getTarget() != null) {
            requestGetStackTrace(this.mDurationGetTrace);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void recordIdleTime(long idleBeginTime, long currentTime) {
        long idleDuration = currentTime - idleBeginTime;
        if (idleDuration >= this.mDurationRecordMsg) {
            if (this.mCachedRecords != null) {
                recordSingleState(this.mCachedRecords, false);
                this.mCachedRecords = null;
            }
            MsgStateRecord idleRecord = MsgStateRecord.obtainRecord();
            idleRecord.msgKey = "main_thread_idle_" + currentTime;
            idleRecord.idleDuration = idleDuration;
            idleRecord.timeStamp = idleBeginTime;
            recordSingleState(idleRecord, false);
            return;
        }
        if (this.mCachedRecords == null) {
            this.mCachedRecords = MsgStateRecord.obtainRecord();
            this.mCachedRecords.timeStamp = idleBeginTime;
        }
        this.mCachedRecords.idleDuration += idleDuration;
    }

    private String messageToKey(Message msg) {
        this.mMessageKeyBuilder.setLength(0);
        this.mMessageKeyBuilder.append(msg.mId).append(KEY_SEPARATOR);
        TimeUtils.formatDuration(msg.when - SystemClock.uptimeMillis(), this.mMessageKeyBuilder);
        this.mMessageKeyBuilder.append(KEY_SEPARATOR).append(msg.what).append(KEY_SEPARATOR).append(msg.getCallback() != null ? msg.getCallback().getClass().getName() : "null").append(KEY_SEPARATOR).append(msg.getTarget().getClass().getName()).append(Integer.toHexString(System.identityHashCode(msg.getTarget())));
        return this.mMessageKeyBuilder.toString();
    }

    public void postDispatch() {
        if (this.mEnabledLevel == 0 || this.mIdleNow) {
            return;
        }
        if (this.mDispatchingMessage == null) {
            VSlog.w(TAG, "handle message posted, but message string is null");
            return;
        }
        Message m = this.mHandler.obtainMessage(111);
        m.arg1 = (int) ((SystemClock.elapsedRealtimeNanos() - this.mBeginDispatchTime) / 1000);
        m.arg2 = (int) (SystemClock.currentThreadTimeMicro() - this.mBeginCpuTime);
        ArrayMap<String, Object> map = new ArrayMap<>(2);
        map.put(KEY_BEGIN_TIME, Long.valueOf(this.mBeginDispatchTime));
        map.put(KEY_MSG_KEY, this.mDispatchingMessage);
        m.obj = map;
        this.mHandler.sendMessage(m);
        this.mDispatchingMessage = null;
    }

    public void beginInputEvent() {
        if (this.mEnabledLevel == 0) {
            return;
        }
        this.mIdleNow = false;
        if (this.mIdleBeginTime > 0) {
            long beginTime = this.mIdleBeginTime;
            long currentTime = SystemClock.elapsedRealtime();
            Message m = this.mHandler.obtainMessage(110);
            ArrayMap<String, Object> map = new ArrayMap<>(2);
            map.put(KEY_BEGIN_TIME, Long.valueOf(beginTime));
            map.put(KEY_CURRENT_TIME, Long.valueOf(currentTime));
            m.obj = map;
            this.mHandler.sendMessage(m);
            this.mIdleBeginTime = -1L;
        }
        this.mHandler.removeMessages(1000);
        this.mDispatchingMessage = "input_event_" + SystemClock.elapsedRealtime();
        this.mBeginDispatchTime = SystemClock.elapsedRealtimeNanos();
        this.mBeginCpuTime = SystemClock.currentThreadTimeMicro();
        requestGetStackTrace(this.mDurationGetTrace);
    }

    public void postInputEvent() {
        if (this.mEnabledLevel == 0 || this.mIdleNow) {
            return;
        }
        if (this.mDispatchingMessage == null) {
            VSlog.w(TAG, "handle input event posted, but message is null");
            return;
        }
        int duration = (int) ((SystemClock.elapsedRealtimeNanos() - this.mBeginDispatchTime) / 1000);
        int cpuDuration = (int) (SystemClock.currentThreadTimeMicro() - this.mBeginCpuTime);
        Message m = this.mHandler.obtainMessage(111);
        m.arg1 = duration;
        m.arg2 = cpuDuration;
        ArrayMap<String, Object> map = new ArrayMap<>(2);
        map.put(KEY_BEGIN_TIME, Long.valueOf(this.mBeginDispatchTime));
        map.put(KEY_MSG_KEY, this.mDispatchingMessage);
        m.obj = map;
        this.mHandler.sendMessage(m);
        this.mDispatchingMessage = null;
        this.mIdleNow = true;
        this.mIdleBeginTime = SystemClock.elapsedRealtime();
    }

    private void onIdleInternal() {
        if (this.mEnabledLevel == 0) {
            return;
        }
        if (!this.mIdleNow) {
            this.mIdleNow = true;
        }
        this.mIdleBeginTime = SystemClock.elapsedRealtime();
    }

    private String convertTraceToString(StackTraceElement[] stackTrace) {
        this.mStringBuilder.setLength(0);
        this.mStringBuilder.append("        Now stack trace:\n");
        int i = 0;
        int length = stackTrace.length;
        int i2 = 0;
        while (true) {
            if (i2 >= length) {
                break;
            }
            StackTraceElement element = stackTrace[i2];
            this.mStringBuilder.append("            at ").append(element.toString()).append("\n");
            i++;
            if (i != 15 || stackTrace.length <= 15) {
                i2++;
            } else {
                this.mStringBuilder.append("            ...remain ").append(stackTrace.length - i).append(" stack traces");
                break;
            }
        }
        String result = this.mStringBuilder.toString();
        this.mStringBuilder.setLength(0);
        return result;
    }

    private String dumpPendingMessages() {
        if (this.mLooperPrinter == null) {
            this.mLooperPrinter = new Printer() { // from class: android.app.anr.ANRMonitor.1
                private static final int MAX_MSG_SIZE = 150;
                public int length = 0;

                @Override // android.util.Printer
                public void println(String x) {
                    if (!TextUtils.isEmpty(x) && x.startsWith("  Message")) {
                        int i = this.length + 1;
                        this.length = i;
                        if (i < 150) {
                            ANRMonitor.this.mPendingMessages.append(x).append("\n");
                        }
                    } else {
                        ANRMonitor.this.mPendingMessages.append(x).append("\n");
                    }
                    if (!TextUtils.isEmpty(x) && x.startsWith("(Total messages")) {
                        this.length = 0;
                    }
                }
            };
        }
        this.mMainLooper.dump(this.mLooperPrinter, "");
        String messages = this.mPendingMessages.toString();
        this.mPendingMessages.setLength(0);
        return messages;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onGetStackTraceIfNeed(long targetHandleTime, int delayMills) {
        if (this.mDispatchingMessage == null) {
            if (!this.mIdleNow) {
                Message m = this.mHandler.obtainMessage(1000);
                m.obj = Long.valueOf(SystemClock.elapsedRealtime());
                this.mHandler.sendMessageDelayed(m, 3000L);
                return;
            }
            return;
        }
        String m2 = this.mDispatchingMessage;
        long currentTime = SystemClock.elapsedRealtimeNanos();
        if (currentTime < this.mBeginDispatchTime + (this.mDurationGetTrace * 1000000)) {
            requestGetStackTrace(this.mDurationGetTrace - ((int) ((currentTime - this.mBeginDispatchTime) / 1000000)));
            return;
        }
        MsgStateRecord r = null;
        StackTraceElement[] stackTrace = this.mMainLooper.getThread().getStackTrace();
        String traces = convertTraceToString(stackTrace);
        synchronized (this.mTraces) {
            boolean sameTrace = this.mTraces.size() != 0 && this.mTraces.get(this.mTraces.size() - 1).equals(traces);
            this.mTraces.add(sameTrace ? SAME_TRACE_PLACEHOLDER : traces);
            this.mTracesDuration.add(Integer.valueOf((int) (((currentTime / 1000000) - targetHandleTime) + this.mDurationGetTrace)));
            if (this.mTraces.size() >= 2) {
                r = MsgStateRecord.obtainRecord();
                r.stackTraces = new ArrayList(this.mTraces);
                r.stackTracesDuration = new ArrayList(this.mTracesDuration);
                this.mTraces.clear();
                this.mTracesDuration.clear();
            }
        }
        if (r != null) {
            r.msgKey = m2;
            r.blocking = true;
            r.binderCall = getBinderCall(stackTrace);
            r.duration = (currentTime - this.mBeginDispatchTime) / 1000;
            r.timeStamp = this.mBeginDispatchTime / 1000000;
            r.interestOnLoad = (((double) currentTime) / 1000000.0d) - ((double) targetHandleTime) > ((double) delayMills) * 1.6d && delayMills > 300 && TextUtils.isEmpty(r.binderCall);
            if (this.mCachedRecords != null) {
                recordSingleState(this.mCachedRecords, true);
                this.mCachedRecords = null;
            }
            recordSingleState(r, false);
            if (sDebug) {
                VSlog.w(TAG, "slow dispatching in message: " + m2 + ", state: " + this.mMainLooper.getThread().getState() + "\n" + traces);
            }
        }
        requestGetStackTrace(this.mDurationGetTrace);
    }

    private void requestGetStackTrace(int delayMills) {
        if (!this.mHandler.hasMessages(1003)) {
            Message m = this.mHandler.obtainMessage(1003);
            m.obj = Long.valueOf(SystemClock.elapsedRealtime() + delayMills);
            m.arg1 = delayMills;
            this.mHandler.sendMessageDelayed(m, delayMills);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onMsgPost(String message, int duration, int cpuDuration, long msgHandleTime) {
        MsgStateRecord r;
        if (duration < this.mDurationRecordMsg * 1000) {
            if (this.mCachedRecords == null) {
                this.mCachedRecords = MsgStateRecord.obtainRecord();
                this.mCachedRecords.timeStamp = msgHandleTime / 1000000;
            }
            r = this.mCachedRecords;
            r.msgCount++;
        } else {
            r = MsgStateRecord.obtainRecord();
            r.timeStamp = msgHandleTime / 1000000;
            r.msgKey = message;
            synchronized (this.mTraces) {
                if (this.mTraces.size() > 0) {
                    r.stackTraces = new ArrayList(this.mTraces);
                    r.stackTracesDuration = new ArrayList(this.mTracesDuration);
                }
                this.mTraces.clear();
                this.mTracesDuration.clear();
            }
        }
        r.duration += duration;
        r.cpuDuration += cpuDuration;
        if (r.duration > this.mDurationRecordMsg * 1000) {
            if (this.mCachedRecords != null && !this.mCachedRecords.equals(r)) {
                recordSingleState(this.mCachedRecords, false);
            }
            recordSingleState(r, true);
            this.mCachedRecords = null;
        }
    }

    private String getBinderCall(StackTraceElement[] stackTrace) {
        boolean isBinderCall = false;
        String binderName = null;
        String methodName = null;
        for (StackTraceElement element : stackTrace) {
            String stackString = element.toString();
            if (binderName == null) {
                if (isBinderCall) {
                    try {
                        String stackString2 = stackString.substring(0, stackString.indexOf("("));
                        binderName = stackString2.substring(0, stackString2.lastIndexOf("."));
                        methodName = stackString2.substring(binderName.length() + 1);
                    } catch (Exception e) {
                        binderName = null;
                    }
                } else if (stackString.startsWith("android.os.BinderProxy.transact(")) {
                    isBinderCall = true;
                }
            }
        }
        if (binderName != null) {
            return binderName + "." + methodName;
        }
        return null;
    }

    private class MyHandler extends Handler {
        public MyHandler(Looper l) {
            super(l);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 110:
                    ArrayMap<String, Object> map = (ArrayMap) msg.obj;
                    Object beginTime = map.get(ANRMonitor.KEY_BEGIN_TIME);
                    Object currentTime = map.get(ANRMonitor.KEY_CURRENT_TIME);
                    if (beginTime == null || currentTime == null) {
                        VSlog.w(ANRMonitor.TAG, "Value is null, msg: " + msg);
                        break;
                    } else {
                        ANRMonitor.this.recordIdleTime(((Long) beginTime).longValue(), ((Long) currentTime).longValue());
                        break;
                    }
                case 111:
                    if (msg.obj != null) {
                        ArrayMap<String, Object> map2 = (ArrayMap) msg.obj;
                        Object key = map2.get(ANRMonitor.KEY_MSG_KEY);
                        Object beginTime2 = map2.get(ANRMonitor.KEY_BEGIN_TIME);
                        if (key == null || beginTime2 == null) {
                            VSlog.w(ANRMonitor.TAG, "Value is null, msg: " + msg);
                            break;
                        } else {
                            ANRMonitor.this.onMsgPost(key.toString(), msg.arg1, msg.arg2, ((Long) beginTime2).longValue());
                            break;
                        }
                    }
                    break;
                case 1000:
                    ANRMonitor.this.onIdleTimeout(((Long) msg.obj).longValue());
                    break;
                case 1003:
                    ANRMonitor.this.onGetStackTraceIfNeed(((Long) msg.obj).longValue(), msg.arg1);
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onIdleTimeout(long timestamp) {
        if (!this.mIdleNow) {
            MsgStateRecord msgStateRecord = MsgStateRecord.obtainRecord();
            msgStateRecord.timeStamp = timestamp;
            msgStateRecord.duration = SystemClock.elapsedRealtime() - timestamp;
            msgStateRecord.pendingMessage = dumpPendingMessages();
            recordSingleState(msgStateRecord, true);
        }
    }

    private void recordSingleState(MsgStateRecord newRecord, boolean needLog) {
        synchronized (PENDING_LOGS) {
            MsgStateRecord combined = combineRecordIfNeedLocked(newRecord);
            if (combined == null) {
                formatTraces(newRecord);
                PENDING_LOGS.offer(newRecord);
                this.mCurrentTracesSize += getTraceSize(newRecord);
            } else {
                newRecord.recycle();
                newRecord = combined;
            }
        }
        if (sDebug && needLog && newRecord.stackTraces != null && newRecord.stackTraces.size() > 0) {
            VSlog.w(TAG, "block in msg: " + newRecord.msgKey + " at least " + (newRecord.duration / 1000) + (TextUtils.isEmpty(newRecord.binderCall) ? "" : " binder call: " + newRecord.binderCall));
        }
        if (sDebug && !TextUtils.isEmpty(newRecord.msgKey) && !newRecord.msgKey.startsWith("main_thread_idle")) {
            long durationInSeconds = newRecord.duration / 1000000;
            if (durationInSeconds == 5) {
                sManager.requestDumpSelf(!TextUtils.isEmpty(newRecord.binderCall));
            }
        }
        pruneIfNecessary();
    }

    private int getTraceSize(MsgStateRecord record) {
        int traceSize = 0;
        if (record.stackTraces != null && record.stackTraces.size() > 0) {
            for (String trace : record.stackTraces) {
                traceSize += trace.length();
            }
        }
        return traceSize;
    }

    private MsgStateRecord combineRecordIfNeedLocked(MsgStateRecord newRecord) {
        if (PENDING_LOGS.size() <= 0) {
            return null;
        }
        MsgStateRecord originRecord = PENDING_LOGS.get(PENDING_LOGS.size() - 1);
        if (!originRecord.blocking || newRecord.msgKey == null || !TextUtils.equals(newRecord.msgKey, originRecord.msgKey) || originRecord.duration >= newRecord.duration) {
            return null;
        }
        originRecord.blocking = newRecord.blocking;
        originRecord.duration = newRecord.duration;
        originRecord.cpuDuration = newRecord.cpuDuration;
        combineTraces(originRecord, newRecord);
        return originRecord;
    }

    private void combineTraces(MsgStateRecord originRecord, MsgStateRecord newRecord) {
        int originRecordSize = originRecord.stackTraces != null ? originRecord.stackTraces.size() : 0;
        int newRecordSize = newRecord.stackTraces != null ? newRecord.stackTraces.size() : 0;
        int tracesSize = getTraceSize(originRecord);
        if (originRecordSize > 0 && newRecordSize > 0) {
            String lastTrace = originRecord.stackTraces.get(originRecord.stackTraces.size() - 1);
            if (lastTrace.equals(newRecord.stackTraces.get(0))) {
                int originDuration = originRecord.stackTracesDuration.remove(originRecord.stackTracesDuration.size() - 1).intValue();
                newRecord.stackTraces.remove(0);
                originRecord.stackTracesDuration.add(Integer.valueOf(originDuration + newRecord.stackTracesDuration.remove(0).intValue()));
            }
            originRecord.stackTraces.addAll(newRecord.stackTraces);
            originRecord.stackTracesDuration.addAll(newRecord.stackTracesDuration);
        }
        this.mCurrentTracesSize += getTraceSize(originRecord) - tracesSize;
        formatTraces(originRecord);
    }

    private void formatTraces(MsgStateRecord originRecord) {
        int duration = 0;
        int size = originRecord.stackTraces != null ? originRecord.stackTraces.size() : 0;
        for (int i = size - 1; i >= 0; i--) {
            if (originRecord.stackTraces.get(i).equals(SAME_TRACE_PLACEHOLDER)) {
                originRecord.stackTraces.remove(i);
                duration += originRecord.stackTracesDuration.remove(i).intValue();
            } else if (duration > 0) {
                int durationResult = originRecord.stackTracesDuration.remove(i).intValue() + duration;
                if (i == originRecord.stackTracesDuration.size()) {
                    originRecord.stackTracesDuration.add(Integer.valueOf(durationResult));
                } else {
                    originRecord.stackTracesDuration.add(i, Integer.valueOf(durationResult));
                }
                duration = 0;
            }
        }
        int newSize = originRecord.stackTraces != null ? originRecord.stackTraces.size() : 0;
        if (newSize > 11) {
            int unimportantTracesDuration = 0;
            int unimportantTracesCount = 0;
            for (int i2 = newSize - 2; i2 >= 0; i2--) {
                if (originRecord.stackTracesDuration.get(i2).intValue() < this.mDurationGetTrace * 1.5d || originRecord.stackTraces.get(i2).startsWith("unimportant_traces_count")) {
                    String unimportantTrace = originRecord.stackTraces.remove(i2);
                    this.mCurrentTracesSize -= unimportantTrace.length();
                    unimportantTracesDuration += originRecord.stackTracesDuration.remove(i2).intValue();
                    if (unimportantTrace.startsWith("unimportant_traces_count")) {
                        try {
                            unimportantTracesCount += Integer.parseInt(unimportantTrace.split(SAME_TRACE_PLACEHOLDER)[1]);
                        } catch (NumberFormatException e) {
                        }
                    } else {
                        unimportantTracesCount++;
                    }
                }
            }
            if (unimportantTracesCount > 0 && unimportantTracesDuration > 0) {
                originRecord.stackTraces.add(0, "unimportant_traces_count-" + unimportantTracesCount + "\n");
                originRecord.stackTracesDuration.add(0, Integer.valueOf(unimportantTracesDuration));
            }
        }
    }

    private void pruneIfNecessary() {
        long current = SystemClock.elapsedRealtime();
        synchronized (PENDING_LOGS) {
            int size = PENDING_LOGS.size();
            MsgStateRecord r = PENDING_LOGS.get(0);
            if (PENDING_LOGS.size() > 1 && current - r.timeStamp > 45000) {
                for (int i = size - 2; i >= 0; i--) {
                    if (current - PENDING_LOGS.get(i).timeStamp > 30000) {
                        MsgStateRecord record = PENDING_LOGS.remove(i);
                        if (record.stackTraces != null && record.stackTraces.size() > 0) {
                            for (String stackTrace : record.stackTraces) {
                                this.mCurrentTracesSize -= stackTrace.length();
                            }
                        }
                        record.recycle();
                    }
                }
                reduceTracesSizeIfNeed(8);
            }
        }
    }

    private void reduceTracesSizeIfNeed(int traceDepth) {
        List<MsgStateRecord> recordsToCheck = new ArrayList<>(PENDING_LOGS.size());
        if (this.mCurrentTracesSize > 131072) {
            Iterator<MsgStateRecord> it = PENDING_LOGS.iterator();
            while (it.hasNext()) {
                MsgStateRecord record = it.next();
                if (record.stackTraces != null && record.stackTraces.size() > 0) {
                    recordsToCheck.add(record);
                } else {
                    if (record.msgKey != null && record.msgKey.startsWith("main_thread_idle")) {
                        int toCheckSize = recordsToCheck.size();
                        for (int i = toCheckSize - 1; i >= 0; i--) {
                            MsgStateRecord toRemoveTraces = recordsToCheck.remove(i);
                            int tracesSize = toRemoveTraces.stackTraces.size();
                            for (int j = tracesSize - 2; j >= 0; j--) {
                                String trace = toRemoveTraces.stackTraces.remove(j);
                                String reducedTrace = trace.split("\n")[0];
                                toRemoveTraces.stackTraces.add(j, reducedTrace);
                                this.mCurrentTracesSize -= trace.length() - reducedTrace.length();
                            }
                        }
                    }
                    if (this.mCurrentTracesSize < 98304.0d) {
                        break;
                    }
                }
            }
            if (this.mCurrentTracesSize > 98304.0d && recordsToCheck.size() > 0) {
                for (MsgStateRecord record2 : recordsToCheck) {
                    for (int j2 = record2.stackTraces.size() - 2; j2 >= 0; j2--) {
                        String trace2 = record2.stackTraces.remove(j2);
                        StringBuilder reducedTrace2 = new StringBuilder();
                        String[] splitTraces = trace2.split("\n");
                        int length = Math.min(traceDepth, splitTraces.length);
                        for (int m = 0; m < length; m++) {
                            reducedTrace2.append(splitTraces[m]).append("\n");
                        }
                        record2.stackTraces.add(j2, reducedTrace2.toString());
                        this.mCurrentTracesSize -= trace2.length() - reducedTrace2.toString().length();
                    }
                    int j3 = this.mCurrentTracesSize;
                    if (j3 < 98304.0d) {
                        break;
                    }
                }
            }
        }
        if (this.mCurrentTracesSize > 98304.0d && traceDepth > 2) {
            reduceTracesSizeIfNeed(traceDepth / 2);
        } else if (sDebug) {
            VSlog.d("CurrentTracesSize", "after prune, traces size is " + this.mCurrentTracesSize);
        }
    }

    public void dumpSelf(ParcelFileDescriptor pfd) throws IOException {
        LinkedList<MsgStateRecord> tempList;
        if (this.mEnabledLevel == 0) {
            return;
        }
        ParcelFileDescriptor dup = pfd.dup();
        synchronized (PENDING_LOGS) {
            tempList = new LinkedList<>(PENDING_LOGS);
        }
        try {
            FastPrintWriter fastPrintWriter = new FastPrintWriter(new FileOutputStream(dup.getFileDescriptor()));
            fastPrintWriter.println("---- ANRMonitorLog Start ----\n");
            SimpleDateFormat mAnrFileDateFormat = new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS");
            fastPrintWriter.println("Current-Time: " + mAnrFileDateFormat.format(new Date()));
            fastPrintWriter.println("Current-ElapsedRealtime: " + SystemClock.elapsedRealtime());
            if (tempList.size() > 0) {
                fastPrintWriter.println("Main-Thread-Records:");
                Iterator<MsgStateRecord> it = tempList.iterator();
                while (it.hasNext()) {
                    MsgStateRecord log = it.next();
                    fastPrintWriter.println(log.toFormatString("    "));
                }
            } else {
                fastPrintWriter.println("No Logs");
            }
            String pendingMessages = dumpPendingMessages();
            if (!TextUtils.isEmpty(pendingMessages)) {
                fastPrintWriter.println("Pending-Messages:");
                fastPrintWriter.println(pendingMessages);
            } else {
                fastPrintWriter.println("No Pending Messages");
            }
            fastPrintWriter.println("---- ANRMonitorLog End ----");
            fastPrintWriter.flush();
        } finally {
            IoUtils.closeQuietly(dup);
        }
    }
}
