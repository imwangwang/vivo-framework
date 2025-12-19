package com.vivo.framework.aivirus;

import java.util.ArrayList;

/* loaded from: classes.dex */
public class VivoAction {
    private ArrayList<Integer> mVector = new ArrayList<>();
    private int mDetectTimes = 0;
    private long mStartTime = 0;
    private long mLastDetectTime = 0;

    public synchronized void addAction(int actionId) {
        this.mVector.add(Integer.valueOf(actionId));
    }

    public synchronized boolean isEmpty() {
        return this.mVector.size() == 0;
    }

    public int getActionSize() {
        return this.mVector.size();
    }

    public long getStartTime() {
        return this.mStartTime;
    }

    public void setStartTime(long current) {
        this.mStartTime = current;
    }

    public long getLastDetectTime() {
        return this.mLastDetectTime;
    }

    public void setLastDetectTime(long current) {
        this.mLastDetectTime = current;
    }

    public int getDetectTimes() {
        return this.mDetectTimes;
    }

    public void setDetectTimes() {
        this.mDetectTimes++;
    }

    public synchronized ArrayList<Integer> getDetectVectors() {
        return this.mVector;
    }
}
