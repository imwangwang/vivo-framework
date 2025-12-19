package com.vivo.services.cipher.protocol;

/* loaded from: classes.dex */
public class SimpleCryptoHeader implements CryptoHeader {
    private CryptoEntry entry;

    public SimpleCryptoHeader(CryptoEntry entry) {
        if (entry == null) {
            throw new NullPointerException("CryptoEntry must not be null");
        }
        this.entry = entry;
    }

    @Override // com.vivo.services.cipher.protocol.CryptoHeader
    public byte[] getHeaderBytes() {
        return this.entry.getHeaderBytes();
    }

    @Override // com.vivo.services.cipher.protocol.CryptoHeader
    public int getSupportedProtocolVersion() {
        return this.entry.getSupportedProtocolVersion();
    }

    @Override // com.vivo.services.cipher.protocol.CryptoHeader
    public String getKeyToken() {
        return this.entry.getKeyToken();
    }

    @Override // com.vivo.services.cipher.protocol.CryptoHeader
    public int getKeyVersion() {
        return this.entry.getKeyVersion();
    }

    @Override // com.vivo.services.cipher.protocol.CryptoHeader
    public int getEncryptType() {
        return this.entry.getEncryptType();
    }

    public String toString() {
        StringBuilder sb = new StringBuilder("SimpleCryptoHeader{");
        sb.append("SupportedProtocolVersion =").append(getSupportedProtocolVersion());
        sb.append(", KeyToken=").append(getKeyToken());
        sb.append(", KeyVersion=").append(getKeyVersion());
        sb.append(", EncryptType=").append(getEncryptType());
        sb.append('}');
        return sb.toString();
    }
}
