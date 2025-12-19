package com.vivo.services.cipher.protocol;

import java.util.zip.CRC32;

/* loaded from: classes.dex */
public class CryptoEntryV1 extends AbstractCryptoEntry {
    public static final int SUPPORTED_PROTOCOL_VERSION = 1;

    public CryptoEntryV1() {
    }

    public CryptoEntryV1(boolean needVerifyHeader) {
        super(needVerifyHeader);
    }

    public CryptoEntryV1(byte[] header) {
        super(header);
    }

    public CryptoEntryV1(byte[] header, boolean needVerifyData) {
        super(header, needVerifyData);
    }

    @Override // com.vivo.services.cipher.protocol.CryptoEntry
    public int getSupportedProtocolVersion() {
        return 1;
    }

    @Override // com.vivo.services.cipher.protocol.CryptoEntry
    public byte[] render() {
        byte[] entry;
        if (getEntryBytes() != null) {
            return getEntryBytes();
        }
        if (!StringUtils.hasText(getKeyToken())) {
            throw new IllegalArgumentException("keyToken must have value");
        }
        byte[] protocolVersion = NumericUtils.shortToBytes((short) getSupportedProtocolVersion());
        String keyToken = getKeyToken();
        byte[] keytTokenBytes = keyToken.getBytes(STRING_CHARSET);
        byte[] keyTokenLen = {(byte) keytTokenBytes.length};
        byte[] keyVersion = NumericUtils.shortToBytes((short) getKeyVersion());
        byte[] encryptionType = {(byte) getEncryptType()};
        int headLen = protocolVersion.length + 10 + keyTokenLen.length + keytTokenBytes.length + keyVersion.length + encryptionType.length;
        byte[] header = new byte[headLen];
        byte[] headLenBytes = NumericUtils.shortToBytes((short) headLen);
        System.arraycopy(headLenBytes, 0, header, 0, 2);
        System.arraycopy(protocolVersion, 0, header, 10, 2);
        System.arraycopy(keyTokenLen, 0, header, 12, 1);
        System.arraycopy(keytTokenBytes, 0, header, 13, keytTokenBytes.length);
        System.arraycopy(keyVersion, 0, header, keytTokenBytes.length + 13, 2);
        System.arraycopy(encryptionType, 0, header, keytTokenBytes.length + 15, 1);
        byte[] dataToCheck = new byte[header.length - 10];
        System.arraycopy(header, 10, dataToCheck, 0, header.length - 10);
        CRC32 crc32 = new CRC32();
        crc32.update(dataToCheck);
        long value = crc32.getValue();
        byte[] checkSum = NumericUtils.longToBytes(value);
        System.arraycopy(checkSum, 0, header, 2, 8);
        setHeaderBytes(header);
        byte[] bodyBytes = getBody();
        if (bodyBytes != null) {
            entry = new byte[header.length + bodyBytes.length];
            System.arraycopy(header, 0, entry, 0, header.length);
            System.arraycopy(bodyBytes, 0, entry, header.length, bodyBytes.length);
        } else {
            entry = header;
        }
        setEntryBytes(entry);
        return entry;
    }

    @Override // com.vivo.services.cipher.protocol.AbstractCryptoEntry
    protected void doParse() {
        int protocolVersion = parseProtocolVersion();
        if (protocolVersion != getSupportedProtocolVersion()) {
            throw new CryptoEntryParseException("Unsupported version of:" + protocolVersion + " for this Header + " + getClass());
        }
        byte[] header = getHeaderBytes();
        byte[] len = {header[12]};
        Integer ktLen = Integer.valueOf(NumericUtils.bytesToInt(len));
        byte[] kt = new byte[ktLen.intValue()];
        System.arraycopy(header, 13, kt, 0, ktLen.intValue());
        setKeyToken(new String(kt, STRING_CHARSET));
        byte[] kv = new byte[2];
        System.arraycopy(header, ktLen.intValue() + 13, kv, 0, 2);
        setKeyVersion(NumericUtils.bytesToInt(kv));
        byte[] et = new byte[1];
        System.arraycopy(header, ktLen.intValue() + 15, et, 0, 1);
        setEncryptType(NumericUtils.bytesToInt(et));
    }
}
