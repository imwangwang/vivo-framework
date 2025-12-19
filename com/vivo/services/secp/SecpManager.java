package com.vivo.services.secp;

import android.content.Context;

/* loaded from: classes.dex */
public abstract class SecpManager {
    public abstract int getVersion();

    public abstract byte[] secpRequest(Context context, int i, int i2, byte[] bArr, int i3, byte[] bArr2, int i4);
}
