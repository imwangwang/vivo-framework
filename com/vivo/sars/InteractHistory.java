package com.vivo.sars;

import java.io.PrintWriter;
import java.util.LinkedList;

/* loaded from: classes.dex */
public class InteractHistory {
    final LinkedList<Long> mHistory = new LinkedList<>();
    int mMaxHistoryCount;
    long mTimeThreshold;

    public InteractHistory(int maxHistoryCount, long timeThreshold) {
        this.mMaxHistoryCount = maxHistoryCount;
        this.mTimeThreshold = timeThreshold;
    }

    public void addHistory(long now) {
        synchronized (this.mHistory) {
            if (this.mHistory.size() >= this.mMaxHistoryCount) {
                this.mHistory.remove(0);
            }
            this.mHistory.add(Long.valueOf(now));
        }
    }

    public void clear() {
        synchronized (this.mHistory) {
            this.mHistory.clear();
        }
    }

    public boolean isPanic() {
        boolean z;
        synchronized (this.mHistory) {
            z = this.mHistory.size() == this.mMaxHistoryCount && this.mHistory.getLast().longValue() - this.mHistory.getFirst().longValue() < this.mTimeThreshold;
        }
        return z;
    }

    public boolean isPanic(long now) {
        return this.mHistory.size() == this.mMaxHistoryCount && this.mHistory.getLast().longValue() - this.mHistory.getFirst().longValue() < this.mTimeThreshold && now - this.mHistory.getLast().longValue() < this.mTimeThreshold;
    }

    public void dump(String tag, String prefix, PrintWriter pw) {
        pw.println(prefix + tag);
        String newPrefix = prefix + "  ";
        for (int i = 0; i < this.mHistory.size(); i++) {
            pw.println(newPrefix + this.mHistory.get(i));
        }
    }
}
