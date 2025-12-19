package com.vivo.vspa.promotion;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.SparseArray;
import android.view.VivoViewRootImplImpl;
import com.vivo.common.utils.VLog;
import com.vivo.vspa.ComposerService;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;

/* loaded from: classes.dex */
public class FrameRateArbitrator implements Handler.Callback {
    private static final String TAG = "PromotionApp";
    private FrameRateRequest mHighestPriorityRequest;
    private Handler mMainHandler;
    private final PromotionManager mPromotionManager;
    private final SparseArray<FrameRateRequest> mRequests = new SparseArray<>();
    private boolean mRequestChanged = true;
    private int mInputRequests = 0;

    public interface RequestReleaseCallback {
        void onRequestReleased(int i, FrameRateRequest frameRateRequest);
    }

    public interface RequestUpdateCallback {
        void onRequestUpdate(int i, FrameRateRequest frameRateRequest);
    }

    public FrameRateArbitrator(PromotionManager manager, Looper looper) {
        this.mPromotionManager = manager;
        this.mMainHandler = new Handler(looper, this);
    }

    public FrameRateRequest chooseHighestPriorityRequest() {
        FrameRateRequest frameRateRequest;
        synchronized (this) {
            if (this.mRequestChanged) {
                this.mHighestPriorityRequest = getHighestPriorityRequest();
                this.mRequestChanged = false;
            } else if (this.mHighestPriorityRequest != null) {
                this.mHighestPriorityRequest.onUpdate();
            }
            frameRateRequest = this.mHighestPriorityRequest;
        }
        return frameRateRequest;
    }

    private FrameRateRequest getHighestPriorityRequest() {
        FrameRateRequest bestRequest;
        synchronized (this) {
            bestRequest = null;
            int rejectFrameType = this.mPromotionManager.getRejectFrameType();
            for (int i = 0; i < this.mRequests.size(); i++) {
                FrameRateRequest request = this.mRequests.valueAt(i);
                request.onUpdate();
                if ((rejectFrameType == 0 || request.frameType < rejectFrameType) && (request.target == null || request.isVisible())) {
                    if (bestRequest == null) {
                        bestRequest = request;
                    } else if (request.priority > bestRequest.priority) {
                        bestRequest = request;
                    } else if (request.priority == bestRequest.priority) {
                        if (!bestRequest.hasFocus() && request.hasFocus()) {
                            bestRequest = request;
                        } else if (request.frameRate > bestRequest.frameRate) {
                            bestRequest = request;
                        }
                    }
                }
            }
        }
        return bestRequest;
    }

    public void acquire(int handle, VivoViewRootImplImpl target, String reason, int reqFps, int frameType, int frameFlags, int priority, int duration, RequestReleaseCallback releaseCallback, RequestUpdateCallback updateCallback) {
        synchronized (this) {
            try {
            } catch (Throwable th) {
                th = th;
            }
            try {
                FrameRateRequest request = new FrameRateRequest(handle, target, reason, reqFps, frameType, frameFlags, priority, duration, releaseCallback, updateCallback);
                if (this.mPromotionManager.isDebug()) {
                    VLog.d("PromotionApp", String.format("acquire->%s", request));
                }
                if (frameType == 5) {
                    setPromotionAppMoving(true);
                }
                this.mRequests.put(handle, request);
                if (request.duration > 0) {
                    this.mMainHandler.sendEmptyMessageDelayed(handle, request.duration);
                }
                this.mRequestChanged = true;
                this.mPromotionManager.requestUpdateVSyncDelayed();
            } catch (Throwable th2) {
                th = th2;
                throw th;
            }
        }
    }

    public void setPromotionAppMoving(boolean moving) {
        if (moving) {
            this.mInputRequests++;
            if (this.mInputRequests == 1) {
                ComposerService.setPromotionAppMoving(true);
                return;
            }
            return;
        }
        this.mInputRequests--;
        if (this.mInputRequests == 0) {
            ComposerService.setPromotionAppMoving(false);
        }
    }

    public boolean update(int handle, int reqFps, int frameType, int frameFlags, int priority, int duration) {
        synchronized (this) {
            FrameRateRequest request = this.mRequests.get(handle);
            if (request == null) {
                return false;
            }
            if (duration != -1) {
                if (request.duration > 0) {
                    this.mMainHandler.removeMessages(handle);
                }
                request.duration = duration;
                if (request.duration > 0) {
                    this.mMainHandler.sendEmptyMessageDelayed(handle, duration);
                }
            }
            if (request.updateParams(reqFps, frameType, frameFlags, priority)) {
                this.mRequestChanged = true;
                this.mPromotionManager.requestUpdateVSyncDelayed();
                if (this.mPromotionManager.isDebug()) {
                    VLog.d("PromotionApp", String.format("update->%s", request));
                }
            }
            return true;
        }
    }

    public void release(int handle) {
        synchronized (this) {
            FrameRateRequest request = this.mRequests.get(handle);
            if (request == null) {
                return;
            }
            if (this.mPromotionManager.isDebug()) {
                VLog.d("PromotionApp", String.format("release->%s", request));
            }
            if (request.frameType == 5) {
                setPromotionAppMoving(false);
            }
            this.mRequests.remove(handle);
            request.onReleased();
            this.mRequestChanged = true;
            this.mPromotionManager.requestUpdateVSyncDelayed();
        }
    }

    public void onRequestChanged() {
        synchronized (this) {
            this.mRequestChanged = true;
        }
    }

    @Override // android.os.Handler.Callback
    public boolean handleMessage(Message msg) {
        release(msg.what);
        return true;
    }

    public void dump(PrintWriter pw) {
        synchronized (this) {
            ArrayList<FrameRateRequest> requests = new ArrayList<>();
            for (int i = 0; i < this.mRequests.size(); i++) {
                requests.add(this.mRequests.valueAt(i));
            }
            Collections.sort(requests);
            pw.println("Requests:");
            Iterator<FrameRateRequest> it = requests.iterator();
            while (it.hasNext()) {
                FrameRateRequest request = it.next();
                request.onUpdate();
                pw.print("  ");
                pw.println(request.toString());
            }
            pw.println("InputRequests:" + this.mInputRequests);
        }
    }
}
