package com.mobile.cos.softsim.client.simauth;

/* loaded from: classes.dex */
public class SimauthResult {
    public byte[] resultByte;
    public int resultCode;
    public int resultLen;

    public SimauthResult() {
        this.resultCode = -1;
        this.resultByte = new byte[0];
        this.resultLen = 0;
    }

    public SimauthResult(int resultCode, byte[] resultByte, int resultLen) {
        this.resultCode = -1;
        this.resultByte = new byte[0];
        this.resultLen = 0;
        this.resultCode = resultCode;
        this.resultByte = resultByte;
        this.resultLen = resultLen;
    }

    public int getResultCode() {
        return this.resultCode;
    }

    public void setResultCode(int resultCode) {
        this.resultCode = resultCode;
    }

    public byte[] getResultByte() {
        return this.resultByte;
    }

    public void setResultByte(byte[] resultByte) {
        this.resultByte = resultByte;
    }

    public int getResultLen() {
        return this.resultLen;
    }

    public void setResultLen(int resultLen) {
        this.resultLen = resultLen;
    }
}
