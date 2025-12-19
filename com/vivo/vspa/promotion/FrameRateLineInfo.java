package com.vivo.vspa.promotion;

/* loaded from: classes.dex */
public class FrameRateLineInfo {
    public int frameRate = 0;
    public int frameType = 0;
    public int frameFlags = 0;

    public void update(FrameRateLineInfo request) {
        if (request != null) {
            update(request.frameRate, request.frameType, request.frameFlags);
        } else {
            update(0, 0, 0);
        }
    }

    public void update(int frameRate, int frameType, int frameFlags) {
        this.frameRate = frameRate;
        this.frameType = frameType;
        this.frameFlags = frameFlags;
    }

    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj == null || !(obj instanceof FrameRateLineInfo)) {
            return false;
        }
        FrameRateLineInfo info = (FrameRateLineInfo) obj;
        if (info.frameRate == this.frameRate && info.frameType == this.frameType && info.frameFlags == this.frameFlags) {
            return true;
        }
        return false;
    }

    public String toString() {
        return String.format("%d %d 0x%x", Integer.valueOf(this.frameRate), Integer.valueOf(this.frameType), Integer.valueOf(this.frameFlags));
    }
}
