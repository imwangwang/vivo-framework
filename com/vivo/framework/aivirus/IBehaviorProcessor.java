package com.vivo.framework.aivirus;

import android.os.Bundle;

/* loaded from: classes.dex */
public interface IBehaviorProcessor {
    void sendBehavior(int i, int i2);

    void sendBehaviorRealtime(int i, int i2, Bundle bundle);

    void sendBehaviorRealtime(String str, int i, Bundle bundle);
}
