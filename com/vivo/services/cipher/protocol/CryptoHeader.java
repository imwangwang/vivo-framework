package com.vivo.services.cipher.protocol;

/* loaded from: classes.dex */
public interface CryptoHeader {
    int getEncryptType();

    byte[] getHeaderBytes();

    String getKeyToken();

    int getKeyVersion();

    int getSupportedProtocolVersion();
}
