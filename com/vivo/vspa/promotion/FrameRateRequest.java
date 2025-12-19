package com.vivo.vspa.promotion;

import android.os.SystemClock;
import android.view.VivoViewRootImplImpl;
import com.vivo.vspa.promotion.FrameRateArbitrator;
import java.lang.ref.WeakReference;

/* loaded from: classes.dex */
public class FrameRateRequest extends FrameRateLineInfo implements Comparable<FrameRateRequest> {
    public int duration;
    public int handle;
    public int priority;
    public String reason;
    public FrameRateArbitrator.RequestReleaseCallback releaseCallback;
    public int reqFps;
    public WeakReference<VivoViewRootImplImpl> target;
    public FrameRateArbitrator.RequestUpdateCallback updateCallback;
    public long updateTime;

    FrameRateRequest(int handle, VivoViewRootImplImpl target, String reason, int reqFps, int frameType, int frameFlags, int priority, int duration, FrameRateArbitrator.RequestReleaseCallback releaseCallback, FrameRateArbitrator.RequestUpdateCallback updateCallback) {
        this.updateTime = 0L;
        this.handle = handle;
        this.target = target != null ? new WeakReference<>(target) : null;
        this.reason = reason;
        this.reqFps = reqFps;
        this.frameRate = PromotionManager.getInstance().toRealFps(reqFps);
        this.frameType = frameType;
        this.frameFlags = frameFlags;
        this.priority = (frameType * 100) + priority;
        this.duration = duration <= 0 ? 0 : duration;
        this.updateTime = SystemClock.uptimeMillis();
        this.releaseCallback = releaseCallback;
        this.updateCallback = updateCallback;
    }

    public VivoViewRootImplImpl getTarget() {
        if (this.target != null) {
            return this.target.get();
        }
        return null;
    }

    public void onReleased() {
        if (this.releaseCallback != null) {
            this.releaseCallback.onRequestReleased(this.handle, this);
        }
    }

    public void onUpdate() {
        if (this.updateCallback != null) {
            this.updateCallback.onRequestUpdate(this.handle, this);
        }
        this.frameRate = PromotionManager.getInstance().toRealFps(this.reqFps);
    }

    public boolean updateParams(int reqFps, int frameType, int frameFlags, int priority) {
        boolean changed = false;
        if (frameType != -1 && this.reqFps != reqFps) {
            this.reqFps = reqFps;
            changed = true;
        }
        if (frameType != -1 && this.frameType != frameType) {
            this.frameType = frameType;
            changed = true;
        }
        if (frameFlags != -1 && this.frameFlags != frameFlags) {
            this.frameFlags = frameFlags;
            changed = true;
        }
        if (priority != -1 && this.priority != priority) {
            this.priority = priority;
            changed = true;
        }
        this.updateTime = SystemClock.uptimeMillis();
        return changed;
    }

    public boolean hasFocus() {
        VivoViewRootImplImpl viewRoot = getTarget();
        return viewRoot != null && viewRoot.isFocus();
    }

    public boolean isVisible() {
        VivoViewRootImplImpl viewRoot = getTarget();
        return viewRoot != null && viewRoot.isVisible();
    }

    @Override // com.vivo.vspa.promotion.FrameRateLineInfo
    public String toString() {
        StringBuilder builder = new StringBuilder(128);
        builder.append("{");
        builder.append(PromotionManager.frameType2Name(this.frameType));
        if (this.reason != null) {
            builder.append(",");
            builder.append("reason=");
            builder.append(this.reason);
        }
        builder.append(",");
        builder.append("handle=");
        builder.append(this.handle);
        builder.append(",");
        builder.append(String.format("frameRateLineInfo=[%s],", super.toString()));
        builder.append("reqFps=");
        builder.append(this.reqFps);
        builder.append(",");
        builder.append("priority=");
        builder.append(this.priority);
        builder.append(",");
        builder.append("duration=");
        builder.append(this.duration);
        VivoViewRootImplImpl viewRoot = getTarget();
        if (viewRoot != PromotionManager.REQUEST_TARGET_ALL) {
            builder.append(",");
            builder.append("visible=");
            builder.append(viewRoot.isVisible());
            builder.append(",");
            builder.append("focus=");
            builder.append(viewRoot.isFocus());
            builder.append(",");
            builder.append("target=");
            builder.append(viewRoot.getTitle());
        }
        builder.append("}");
        return builder.toString();
    }

    @Override // java.lang.Comparable
    public int compareTo(FrameRateRequest o) {
        return o.priority - this.priority;
    }
}
