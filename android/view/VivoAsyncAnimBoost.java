package android.view;

import android.graphics.Canvas;
import android.graphics.FrameInfo;
import android.graphics.HardwareRenderer;
import android.graphics.RecordingCanvas;
import android.graphics.RenderNode;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemProperties;
import android.os.Trace;
import com.vivo.common.utils.VLog;
import com.vivo.vspa.QoSClient;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.WeakHashMap;

/* loaded from: classes.dex */
public class VivoAsyncAnimBoost {
    private static final boolean DEBUG = true;
    private static final int MASK_ALPHA = 64;
    private static final int MASK_PIVOT_X = 16;
    private static final int MASK_PIVOT_Y = 32;
    private static final int MASK_SCALE_X = 4;
    private static final int MASK_SCALE_Y = 8;
    private static final int MASK_TRANSLATE_X = 1;
    private static final int MASK_TRANSLATE_Y = 2;
    private static final int PROPERITY_ALPHA = 6;
    private static final int PROPERITY_END = 6;
    private static final int PROPERITY_PIVOT_X = 4;
    private static final int PROPERITY_PIVOT_Y = 5;
    private static final int PROPERITY_SCALE_X = 2;
    private static final int PROPERITY_SCALE_Y = 3;
    private static final int PROPERITY_TRANSLATE_X = 0;
    private static final int PROPERITY_TRANSLATE_Y = 1;
    private static final String TAG = "AsyncAnimBoost";
    private static VivoAsyncAnimBoost sAnimBoost;
    private Choreographer mChoreographer;
    private final Handler mHandler;
    private final Looper mLooper;
    private final Handler mMainHandler;
    private ThreadedRenderer mRenderer;
    private static final boolean DEBUG_ALL = SystemProperties.getBoolean("debug.asyncanim.log", false);
    private static int sValueSize = 7;
    private static final int[] sMASKARRAY = {1, 2, 4, 8, 16, 32, 64};
    private FrameInfo mFrameInfo = new FrameInfo();
    private boolean mScheduled = false;
    private HardwareRenderer.FrameDrawingCallback mFrameDrawingCallback = null;
    private boolean mSetNoneContext = false;
    private NoneContextCallback mNoneContextCallback = null;
    private ArrayList<TraversalCallback> mTraversalCallback = new ArrayList<>();
    private ProperityRecordManager mPrmgr = new ProperityRecordManager();
    private boolean mAsyncTransformationInfoAlphaEnabled = false;
    private Runnable mTraversalRunnable = new AnonymousClass1();

    public interface AnimDrawDelegate {
        void onDraw(Canvas canvas);
    }

    public interface NoneContextCallback {
        void noneContextNotify();
    }

    public interface TraversalCallback {
        void onTraversal();
    }

    final class ProperityRecord {
        public int mask;
        public String name;
        public float[] value = new float[VivoAsyncAnimBoost.sValueSize];

        ProperityRecord() {
        }

        public void reset() {
            this.mask = 0;
            this.name = "";
            Arrays.fill(this.value, 0.0f);
        }

        public String toString() {
            StringBuilder out = new StringBuilder(256);
            out.append(this.name);
            out.append("{");
            for (int i = 0; i < VivoAsyncAnimBoost.sValueSize; i++) {
                if ((this.mask & VivoAsyncAnimBoost.sMASKARRAY[i]) != 0) {
                    out.append(" ");
                    out.append("prop: ");
                    out.append(i);
                    out.append(", value: ");
                    out.append(this.value[i]);
                }
            }
            out.append("}");
            return out.toString();
        }
    }

    final class MTProperityRecord {
        public int mask;
        public String name;
        public int[] valueCount = new int[VivoAsyncAnimBoost.sValueSize];
        public float[][] value = (float[][]) Array.newInstance((Class<?>) Float.TYPE, VivoAsyncAnimBoost.sValueSize, 2);

        MTProperityRecord() {
        }

        public void reset() {
            this.mask = 0;
            this.name = "";
            Arrays.fill(this.valueCount, 0);
            for (int i = 0; i < VivoAsyncAnimBoost.sValueSize; i++) {
                Arrays.fill(this.value[i], 0.0f);
            }
        }

        public void copy(ProperityRecord src) {
            if (src == null) {
                VLog.w(VivoAsyncAnimBoost.TAG, "src is null, copy failed");
                return;
            }
            this.mask = src.mask;
            this.name = src.name;
            for (int i = 0; i < VivoAsyncAnimBoost.sValueSize; i++) {
                if (this.valueCount[i] != 0) {
                    VLog.w(VivoAsyncAnimBoost.TAG, "valueCount is not 0! " + this.name);
                }
                this.value[i][0] = src.value[i];
                this.valueCount[i] = 1;
            }
        }

        public void merge(ProperityRecord src) {
            if (src == null) {
                VLog.w(VivoAsyncAnimBoost.TAG, "src is null, merge failed");
                return;
            }
            this.mask |= src.mask;
            this.name = src.name;
            for (int i = 0; i < VivoAsyncAnimBoost.sValueSize; i++) {
                if ((src.mask & VivoAsyncAnimBoost.sMASKARRAY[i]) != 0) {
                    if (this.valueCount[i] == 0) {
                        this.value[i][0] = src.value[i];
                        this.valueCount[i] = 1;
                    } else if (this.valueCount[i] == 1) {
                        this.value[i][1] = src.value[i];
                        this.valueCount[i] = 2;
                    } else if (this.valueCount[i] == 2) {
                        VLog.w(VivoAsyncAnimBoost.TAG, "name: " + this.name + ", index: " + i + ", " + this.value[i][0] + ", " + this.value[i][1]);
                        this.value[i][0] = this.value[i][1];
                        this.value[i][1] = src.value[i];
                    }
                }
            }
        }

        public String toString() {
            StringBuilder out = new StringBuilder(256);
            out.append(this.name);
            out.append("{");
            for (int i = 0; i < VivoAsyncAnimBoost.sValueSize; i++) {
                if ((this.mask & VivoAsyncAnimBoost.sMASKARRAY[i]) != 0) {
                    out.append(" ");
                    out.append("prop: ");
                    out.append(i);
                    for (int j = 0; j < 2; j++) {
                        out.append(", value: ");
                        out.append(this.value[i][j]);
                    }
                }
            }
            out.append("}");
            return out.toString();
        }
    }

    final class ProperityRecordManager {
        private static final int MAX_CACHE = 150;
        private final Object mLock = new Object();
        private int mCacheUsedCount = 0;
        private ProperityRecord[] mRecordCache = new ProperityRecord[150];
        private WeakHashMap<RenderNode, ProperityRecord> mRecordMap = new WeakHashMap<>();
        private int mMTCacheUsedCount = 0;
        private MTProperityRecord[] mMTRecordCache = new MTProperityRecord[150];
        private WeakHashMap<RenderNode, MTProperityRecord> mMTRecordMap = new WeakHashMap<>();
        private Runnable pushCommitRunnable = new Runnable() { // from class: android.view.VivoAsyncAnimBoost.ProperityRecordManager.1
            @Override // java.lang.Runnable
            public void run() {
                synchronized (ProperityRecordManager.this.mLock) {
                    for (RenderNode node : ProperityRecordManager.this.mMTRecordMap.keySet()) {
                        MTProperityRecord record = (MTProperityRecord) ProperityRecordManager.this.mMTRecordMap.get(node);
                        if ((record.mask & 4) != 0) {
                            for (int i = 0; i < record.valueCount[2]; i++) {
                                if (Trace.isTagEnabled(8L)) {
                                    Trace.traceBegin(8L, "ScaleX: " + record.name + ", value: " + record.value[2][i]);
                                    Trace.traceEnd(8L);
                                }
                                VLog.i(VivoAsyncAnimBoost.TAG, "scaleX " + record.name + " : " + record.value[2][i]);
                                node.setScaleX(record.value[2][i]);
                            }
                        }
                        int i2 = record.mask;
                        if ((i2 & 8) != 0) {
                            for (int i3 = 0; i3 < record.valueCount[3]; i3++) {
                                if (Trace.isTagEnabled(8L)) {
                                    Trace.traceBegin(8L, "ScaleY: " + record.name + ", value: " + record.value[3][i3]);
                                    Trace.traceEnd(8L);
                                }
                                VLog.i(VivoAsyncAnimBoost.TAG, "scaleY " + record.name + " : " + record.value[3][i3]);
                                node.setScaleY(record.value[3][i3]);
                            }
                        }
                        int i4 = record.mask;
                        if ((i4 & 64) != 0) {
                            for (int i5 = 0; i5 < record.valueCount[6]; i5++) {
                                if (Trace.isTagEnabled(8L)) {
                                    Trace.traceBegin(8L, "Alpha: " + record.name + ", value: " + record.value[6][i5]);
                                    Trace.traceEnd(8L);
                                }
                                VLog.i(VivoAsyncAnimBoost.TAG, "alpha " + record.name + " : " + record.value[6][i5]);
                                if (node.getView() != null && VivoAsyncAnimBoost.this.mAsyncTransformationInfoAlphaEnabled) {
                                    node.getView().setAnimBoostAlpha(record.value[6][i5]);
                                } else {
                                    VLog.w(VivoAsyncAnimBoost.TAG, "set alpha. node view is null!");
                                    node.setAlpha(record.value[6][i5]);
                                }
                            }
                        }
                        int i6 = record.mask;
                        if ((i6 & 1) != 0) {
                            for (int i7 = 0; i7 < record.valueCount[0]; i7++) {
                                if (Trace.isTagEnabled(8L)) {
                                    Trace.traceBegin(8L, "translateX: " + record.name + ", value: " + record.value[0][i7]);
                                    Trace.traceEnd(8L);
                                }
                                VLog.i(VivoAsyncAnimBoost.TAG, "translateX " + record.name + " : " + record.value[0][i7]);
                                node.setTranslationX(record.value[0][i7]);
                            }
                        }
                        if ((record.mask & 2) != 0) {
                            for (int i8 = 0; i8 < record.valueCount[1]; i8++) {
                                if (Trace.isTagEnabled(8L)) {
                                    Trace.traceBegin(8L, "translateY: " + record.name + ", value: " + record.value[1][i8]);
                                    Trace.traceEnd(8L);
                                }
                                VLog.i(VivoAsyncAnimBoost.TAG, "translateY " + record.name + " : " + record.value[1][i8]);
                                node.setTranslationY(record.value[1][i8]);
                            }
                        }
                    }
                    ProperityRecordManager.this.mMTRecordMap.clear();
                    ProperityRecordManager.this.mMTCacheUsedCount = 0;
                    for (int i9 = 0; i9 < 150; i9++) {
                        ProperityRecordManager.this.mMTRecordCache[i9].reset();
                    }
                }
            }
        };

        ProperityRecordManager() {
            for (int i = 0; i < 150; i++) {
                this.mRecordCache[i] = VivoAsyncAnimBoost.this.new ProperityRecord();
                this.mMTRecordCache[i] = VivoAsyncAnimBoost.this.new MTProperityRecord();
            }
        }

        public void record(View target, int prop, float value) {
            record(target.mRenderNode, target.getClass().getName(), prop, value);
        }

        public void record(RenderNode node, String nodeName, int prop, float value) {
            if (node == null) {
                VLog.i(VivoAsyncAnimBoost.TAG, "record null node " + nodeName, new RuntimeException().fillInStackTrace());
                return;
            }
            if (!this.mRecordMap.containsKey(node)) {
                if (this.mCacheUsedCount >= 150) {
                    VLog.w(VivoAsyncAnimBoost.TAG, "record exceed 150, ignore: " + nodeName);
                } else {
                    this.mRecordMap.put(node, this.mRecordCache[this.mCacheUsedCount]);
                    this.mCacheUsedCount++;
                }
            }
            ProperityRecord currRecord = this.mRecordMap.get(node);
            if (currRecord == null) {
                VLog.w(VivoAsyncAnimBoost.TAG, "record is null, node: " + nodeName);
                return;
            }
            currRecord.mask |= VivoAsyncAnimBoost.sMASKARRAY[prop];
            currRecord.value[prop] = value;
            currRecord.name = nodeName;
            if (VivoAsyncAnimBoost.DEBUG_ALL) {
                VLog.i(VivoAsyncAnimBoost.TAG, "record " + nodeName + ", prop: " + prop + ", value: " + value);
            }
        }

        public void copy() {
            synchronized (this.mLock) {
                for (RenderNode node : this.mRecordMap.keySet()) {
                    if (node != null) {
                        ProperityRecord srcRecord = this.mRecordMap.get(node);
                        if (this.mMTRecordMap.get(node) != null) {
                            MTProperityRecord destRecord = this.mMTRecordMap.get(node);
                            if (destRecord != null) {
                                destRecord.merge(srcRecord);
                                if (VivoAsyncAnimBoost.DEBUG_ALL) {
                                    VLog.i(VivoAsyncAnimBoost.TAG, "merge MTRecord: " + destRecord.toString());
                                }
                            } else {
                                VLog.w(VivoAsyncAnimBoost.TAG, new StringBuilder().append("MTRecord is null, node: ").append(srcRecord).toString() != null ? srcRecord.name : "");
                            }
                        } else if (this.mMTCacheUsedCount < 150) {
                            this.mMTRecordMap.put(node, this.mMTRecordCache[this.mMTCacheUsedCount]);
                            this.mMTRecordCache[this.mMTCacheUsedCount].copy(srcRecord);
                            if (VivoAsyncAnimBoost.DEBUG_ALL) {
                                VLog.i(VivoAsyncAnimBoost.TAG, "copy MTRecord: " + this.mMTRecordCache[this.mMTCacheUsedCount]);
                            }
                            this.mMTCacheUsedCount++;
                        }
                    }
                }
            }
        }

        public void pushCommit() {
            VivoAsyncAnimBoost.this.mMainHandler.removeCallbacks(this.pushCommitRunnable);
            VivoAsyncAnimBoost.this.mMainHandler.postAtFrontOfQueue(this.pushCommitRunnable);
        }

        public void commit() {
            for (RenderNode node : this.mRecordMap.keySet()) {
                if (node != null) {
                    ProperityRecord record = this.mRecordMap.get(node);
                    if ((record.mask & 4) != 0) {
                        if (Trace.isTagEnabled(8L)) {
                            Trace.traceBegin(8L, "ScaleX: " + record.name + ", value: " + record.value[2]);
                            Trace.traceEnd(8L);
                        }
                        VLog.i(VivoAsyncAnimBoost.TAG, "scaleX " + record.name + " : " + record.value[2]);
                        node.setAnimBoostScaleX(record.value[2]);
                    }
                    if ((record.mask & 8) != 0) {
                        if (Trace.isTagEnabled(8L)) {
                            Trace.traceBegin(8L, "ScaleY: " + record.name + ", value: " + record.value[3]);
                            Trace.traceEnd(8L);
                        }
                        VLog.i(VivoAsyncAnimBoost.TAG, "scaleY " + record.name + " : " + record.value[3]);
                        node.setAnimBoostScaleY(record.value[3]);
                    }
                    if ((record.mask & 64) != 0) {
                        if (Trace.isTagEnabled(8L)) {
                            Trace.traceBegin(8L, "Alpha: " + record.name + ", value: " + record.value[6]);
                            Trace.traceEnd(8L);
                        }
                        VLog.i(VivoAsyncAnimBoost.TAG, "alpha " + record.name + " : " + record.value[6]);
                        node.setAnimBoostAlpha(record.value[6]);
                    }
                    if ((record.mask & 1) != 0) {
                        if (Trace.isTagEnabled(8L)) {
                            Trace.traceBegin(8L, "translateX: " + record.name + ", value: " + record.value[0]);
                            Trace.traceEnd(8L);
                        }
                        VLog.i(VivoAsyncAnimBoost.TAG, "translateX " + record.name + " : " + record.value[0]);
                        node.setAnimBoostTranslateX(record.value[0]);
                    }
                    if ((record.mask & 2) != 0) {
                        if (Trace.isTagEnabled(8L)) {
                            Trace.traceBegin(8L, "translateY: " + record.name + ", value: " + record.value[1]);
                            Trace.traceEnd(8L);
                        }
                        VLog.i(VivoAsyncAnimBoost.TAG, "translateY " + record.name + " : " + record.value[1]);
                        node.setAnimBoostTranslateY(record.value[1]);
                    }
                }
            }
        }

        public void reset() {
            this.mRecordMap.clear();
            this.mCacheUsedCount = 0;
            for (int i = 0; i < 150; i++) {
                this.mRecordCache[i].reset();
            }
        }
    }

    public static synchronized VivoAsyncAnimBoost getInstance() {
        if (sAnimBoost == null) {
            sAnimBoost = new VivoAsyncAnimBoost();
        }
        return sAnimBoost;
    }

    public static synchronized VivoAsyncAnimBoost getExistedInstance() {
        return sAnimBoost;
    }

    public static synchronized Looper startAsyncAnimBoost() {
        if (sAnimBoost == null) {
            sAnimBoost = new VivoAsyncAnimBoost();
        }
        return sAnimBoost.getAnimLooper();
    }

    private VivoAsyncAnimBoost() {
        HandlerThread thread = new HandlerThread("AnimBoostThread", -2);
        thread.start();
        this.mLooper = thread.getLooper();
        this.mHandler = new Handler(this.mLooper);
        this.mMainHandler = new Handler(Looper.getMainLooper());
        QoSClient.getInstance().boostThread(thread.getThreadId(), true, -1, false, -1, true, 8, 0);
    }

    public Looper getAnimLooper() {
        return this.mLooper;
    }

    public Handler getHandler() {
        return this.mHandler;
    }

    private Choreographer getChoreographer() {
        if (this.mChoreographer == null) {
            this.mChoreographer = Choreographer.getInstance();
        }
        return this.mChoreographer;
    }

    private static boolean checkValid() {
        if (sAnimBoost == null) {
            throw new IllegalStateException("Start anim boost before touch view. (Anim boost has been stopped ?)");
        }
        if (Looper.myLooper() != sAnimBoost.getAnimLooper()) {
            VLog.e(TAG, "not anim boost looper", new RuntimeException().fillInStackTrace());
            return false;
        }
        return true;
    }

    public static synchronized boolean setViewScaleX(View target, float x) {
        if (!checkValid()) {
            return false;
        }
        if (Trace.isTagEnabled(8L)) {
            Trace.traceBegin(8L, "setViewScaleX: " + target + ", value: " + x);
            Trace.traceEnd(8L);
        }
        return sAnimBoost.setScaleX(target, x);
    }

    public static synchronized boolean setRenderNodeScaleX(RenderNode node, String nodeName, View host, float scaleX) {
        if (!checkValid()) {
            return false;
        }
        if (Trace.isTagEnabled(8L)) {
            Trace.traceBegin(8L, "setRNScaleX: " + nodeName + ", value: " + scaleX);
            Trace.traceEnd(8L);
        }
        return sAnimBoost.setScaleX(node, nodeName, host, scaleX);
    }

    public static synchronized boolean setViewScaleY(View target, float y) {
        if (!checkValid()) {
            return false;
        }
        if (Trace.isTagEnabled(8L)) {
            Trace.traceBegin(8L, "setViewScaleY: " + target + ", value: " + y);
            Trace.traceEnd(8L);
        }
        return sAnimBoost.setScaleY(target, y);
    }

    public static synchronized boolean setRenderNodeScaleY(RenderNode node, String nodeName, View host, float scaleY) {
        if (!checkValid()) {
            return false;
        }
        if (Trace.isTagEnabled(8L)) {
            Trace.traceBegin(8L, "setRNScaleY: " + nodeName + ", value: " + scaleY);
            Trace.traceEnd(8L);
        }
        return sAnimBoost.setScaleY(node, nodeName, host, scaleY);
    }

    public static synchronized boolean setViewAlpha(View target, float alpha) {
        if (!checkValid()) {
            return false;
        }
        if (Trace.isTagEnabled(8L)) {
            Trace.traceBegin(8L, "setViewAlpha: " + target + ", value: " + alpha);
            Trace.traceEnd(8L);
        }
        return sAnimBoost.setAlpha(target, alpha);
    }

    public static synchronized boolean setRenderNodeAlpha(RenderNode node, String nodeName, View host, float alpha) {
        if (!checkValid()) {
            return false;
        }
        if (Trace.isTagEnabled(8L)) {
            Trace.traceBegin(8L, "setRNAlpha: " + nodeName + ", value: " + alpha);
            Trace.traceEnd(8L);
        }
        return sAnimBoost.setAlpha(node, nodeName, host, alpha);
    }

    public static synchronized boolean setViewTranslationX(View target, float x) {
        if (!checkValid()) {
            return false;
        }
        if (Trace.isTagEnabled(8L)) {
            Trace.traceBegin(8L, "setTranslationX: " + target + ", value: " + x);
            Trace.traceEnd(8L);
        }
        return sAnimBoost.setTranslateX(target, x);
    }

    public static synchronized boolean setViewTranslationY(View target, float y) {
        if (!checkValid()) {
            return false;
        }
        if (Trace.isTagEnabled(8L)) {
            Trace.traceBegin(8L, "setTranslationY: " + target + ", value: " + y);
            Trace.traceEnd(8L);
        }
        return sAnimBoost.setTranslateY(target, y);
    }

    public static synchronized boolean skipFullModeDrawInAsyncAnim(View target, boolean skip) {
        if (!checkValid()) {
            return false;
        }
        ThreadedRenderer render = sAnimBoost.getThreadedRender(target);
        if (render == null) {
            VLog.e(TAG, "skipFullModeDrawInAsyncAnim fail. target: " + target.toString());
            return false;
        }
        Trace.traceBegin(8L, "skipFullModeDrawInAsyncAnim: " + skip);
        VLog.i(TAG, "skipFullModeDrawInAsyncAnim: " + skip);
        render.skipFullModeDrawInAsyncAnim(skip);
        Trace.traceEnd(8L);
        return true;
    }

    public static synchronized boolean setViewPivotX(View target, float pivotx) {
        return false;
    }

    public static synchronized boolean setViewPivotY(View target, float pivoty) {
        return false;
    }

    public static synchronized void invalidateView(View target, AnimDrawDelegate drawDelegate) {
        if (checkValid()) {
            sAnimBoost.invalidate(target, drawDelegate);
        }
    }

    public void enableAsyncTransformationInfoAlpha(boolean enable) {
        VLog.i(TAG, "enableAsyncTransformationInfoAlpha: " + enable);
        this.mAsyncTransformationInfoAlphaEnabled = enable;
    }

    public static synchronized void clearAlphaDirty(View target) {
        if (checkValid() && target != null) {
            if (target.mRenderNode != null) {
                target.mRenderNode.cleanupAnimBoostAlphaDirty();
            }
        }
    }

    public static synchronized void clearAlphaDirty(RenderNode target) {
        if (checkValid() && target != null) {
            target.cleanupAnimBoostAlphaDirty();
        }
    }

    public void setNoneContextCallback(NoneContextCallback callback) {
        if (checkValid()) {
            this.mSetNoneContext = true;
            this.mNoneContextCallback = callback;
        }
    }

    public void registerRtFrameCallback(HardwareRenderer.FrameDrawingCallback cb) {
        this.mFrameDrawingCallback = cb;
    }

    public void registerRtFrameCallback(View target, HardwareRenderer.FrameDrawingCallback cb) {
        if (checkValid()) {
            Trace.traceBegin(8L, "registerRtFrameCallback");
            this.mFrameDrawingCallback = cb;
            if (cb != null) {
                scheduleTraversal(target);
            }
            Trace.traceEnd(8L);
        }
    }

    public void registerTraversalCallback(TraversalCallback cb) {
        if (checkValid() && cb != null) {
            this.mTraversalCallback.add(cb);
        }
    }

    public void unregisterTraversalCallback(TraversalCallback cb) {
        if (checkValid() && cb != null) {
            this.mTraversalCallback.remove(cb);
        }
    }

    public boolean scheduleTraversal(View target) {
        ThreadedRenderer render = getThreadedRender(target);
        if (render == null) {
            VLog.i(TAG, "render is null. target: " + target.toString());
            return false;
        }
        this.mRenderer = render;
        if (this.mScheduled) {
            return true;
        }
        getChoreographer().postCallback(3, this.mTraversalRunnable, null);
        this.mScheduled = true;
        return true;
    }

    /* renamed from: android.view.VivoAsyncAnimBoost$1, reason: invalid class name */
    class AnonymousClass1 implements Runnable {
        AnonymousClass1() {
        }

        /* JADX WARN: Finally extract failed */
        @Override // java.lang.Runnable
        public void run() {
            VivoAsyncAnimBoost.this.mScheduled = false;
            if (VivoAsyncAnimBoost.this.mRenderer != null) {
                try {
                    if (!VivoAsyncAnimBoost.this.mRenderer.isEnabled()) {
                        VLog.i(VivoAsyncAnimBoost.TAG, "renderer is not enabled! ");
                        VivoAsyncAnimBoost.this.mPrmgr.commit();
                        VivoAsyncAnimBoost.this.mPrmgr.copy();
                        VivoAsyncAnimBoost.this.mPrmgr.pushCommit();
                        VivoAsyncAnimBoost.this.mPrmgr.reset();
                        VivoAsyncAnimBoost.this.mFrameDrawingCallback = null;
                        return;
                    }
                    try {
                        if (VivoAsyncAnimBoost.this.mFrameDrawingCallback != null) {
                            VivoAsyncAnimBoost.this.registerRtFrameCallback();
                        }
                        int cbCount = VivoAsyncAnimBoost.this.mTraversalCallback.size();
                        if (cbCount > 0) {
                            for (int i = 0; i < cbCount; i++) {
                                ((TraversalCallback) VivoAsyncAnimBoost.this.mTraversalCallback.get(i)).onTraversal();
                            }
                        }
                        VivoAsyncAnimBoost.this.mPrmgr.commit();
                        VivoAsyncAnimBoost.this.mPrmgr.copy();
                        VivoAsyncAnimBoost.this.mPrmgr.pushCommit();
                        if (VivoAsyncAnimBoost.this.mSetNoneContext && VivoAsyncAnimBoost.this.mNoneContextCallback != null) {
                            VivoAsyncAnimBoost.this.mSetNoneContext = false;
                            VivoAsyncAnimBoost.this.mRenderer.setAsyncAnimNoneContextCallback(new HardwareRenderer.AsyncAnimNoneContextCallback() { // from class: android.view.VivoAsyncAnimBoost$1$$ExternalSyntheticLambda1
                                public final void noneContextNotify() {
                                    this.f$0.lambda$run$1();
                                }
                            });
                        }
                        int result = VivoAsyncAnimBoost.this.mRenderer.animBoostDrawFrame(VivoAsyncAnimBoost.this.mChoreographer.mFrameInfo);
                        VLog.i(VivoAsyncAnimBoost.TAG, "animBoostDrawFrame result = " + result);
                    } catch (Exception e) {
                        VLog.e(VivoAsyncAnimBoost.TAG, "mTraversalRunnable", e);
                    }
                    VivoAsyncAnimBoost.this.mPrmgr.reset();
                    VivoAsyncAnimBoost.this.mRenderer = null;
                } catch (Throwable th) {
                    VivoAsyncAnimBoost.this.mPrmgr.reset();
                    throw th;
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$run$1() {
            VivoAsyncAnimBoost.this.mHandler.post(new Runnable() { // from class: android.view.VivoAsyncAnimBoost$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.lambda$run$0();
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$run$0() {
            if (VivoAsyncAnimBoost.this.mNoneContextCallback != null) {
                VivoAsyncAnimBoost.this.mNoneContextCallback.noneContextNotify();
            }
        }
    }

    private ThreadedRenderer getThreadedRender(View view) {
        if (view != null) {
            return view.getThreadedRenderer();
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerRtFrameCallback() {
        HardwareRenderer.FrameDrawingCallback cb = new HardwareRenderer.FrameDrawingCallback() { // from class: android.view.VivoAsyncAnimBoost.2
            public void onFrameDraw(long frame) {
            }

            public HardwareRenderer.FrameCommitCallback onFrameDraw(int syncResult, long frame) {
                Trace.traceBegin(8L, "onFrameDraw: " + (VivoAsyncAnimBoost.this.mFrameDrawingCallback == null) + ", " + syncResult + ", " + frame);
                Trace.traceEnd(8L);
                HardwareRenderer.FrameDrawingCallback callback = VivoAsyncAnimBoost.this.mFrameDrawingCallback;
                VivoAsyncAnimBoost.this.mFrameDrawingCallback = null;
                if (callback != null) {
                    return callback.onFrameDraw(syncResult, frame);
                }
                return null;
            }
        };
        if (this.mRenderer != null) {
            this.mRenderer.setAsyncAnimFrameCallback(cb);
        } else {
            VLog.e(TAG, "setAsyncAnimFrameCallback, render is null!");
        }
    }

    private boolean setScaleX(View target, float x) {
        if (scheduleTraversal(target)) {
            this.mPrmgr.record(target, 2, x);
            return true;
        }
        return true;
    }

    private boolean setScaleX(RenderNode node, String nodeName, View host, float x) {
        if (scheduleTraversal(host)) {
            this.mPrmgr.record(node, nodeName, 2, x);
            return true;
        }
        return true;
    }

    private boolean setScaleY(View target, float y) {
        if (scheduleTraversal(target)) {
            this.mPrmgr.record(target, 3, y);
            return true;
        }
        return true;
    }

    private boolean setScaleY(RenderNode node, String nodeName, View host, float y) {
        if (scheduleTraversal(host)) {
            this.mPrmgr.record(node, nodeName, 3, y);
            return true;
        }
        return true;
    }

    private boolean setAlpha(View target, float alpha) {
        if (scheduleTraversal(target)) {
            this.mPrmgr.record(target, 6, alpha);
            return true;
        }
        return true;
    }

    private boolean setAlpha(RenderNode node, String nodeName, View host, float alpha) {
        if (scheduleTraversal(host)) {
            this.mPrmgr.record(node, nodeName, 6, alpha);
            return true;
        }
        return true;
    }

    private boolean setTranslateX(View target, float x) {
        if (scheduleTraversal(target)) {
            this.mPrmgr.record(target, 0, x);
            return true;
        }
        return true;
    }

    private boolean setTranslateY(View target, float y) {
        if (scheduleTraversal(target)) {
            this.mPrmgr.record(target, 1, y);
        }
        return true;
    }

    private void invalidate(View target, AnimDrawDelegate drawDelegate) {
        if (scheduleTraversal(target)) {
            RenderNode renderNode = target.mRenderNode;
            RecordingCanvas canvas = renderNode.beginRecording();
            drawDelegate.onDraw(canvas);
            renderNode.endRecording();
        }
    }
}
