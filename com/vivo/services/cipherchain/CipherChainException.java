package com.vivo.services.cipherchain;

import java.io.PrintStream;
import java.io.PrintWriter;

/* loaded from: classes.dex */
public class CipherChainException extends Exception {
    public static final int VIVO_CIPHER_ERROR_CIPHER_WRONG_PAD = -8;
    public static final int VIVO_CIPHER_ERROR_HAS_NOT_EXPORT_PUB = -6;
    public static final int VIVO_CIPHER_ERROR_HAS_NOT_IMPORT_PUB = -5;
    public static final int VIVO_CIPHER_ERROR_INPUT_LEN = -2;
    public static final int VIVO_CIPHER_ERROR_INPUT_NULL = -1;
    public static final int VIVO_CIPHER_ERROR_INVALID_CIPHER = -7;
    public static final int VIVO_CIPHER_ERROR_MELLOC_MEMORY_FAIL = -3;
    public static final int VIVO_CIPHER_ERROR_OK = 0;
    public static final int VIVO_CIPHER_ERROR_REGISTER_SHARE_BUFFER = -10;
    public static final int VIVO_CIPHER_ERROR_SECURE_HW_COMMUNICATION_FAILED = -9;
    public static final int VIVO_CIPHER_ERROR_UNKNOWN_ERROR = -1000;
    public static final int VIVO_CIPHER_ERROR_UNKNOWN_OPERATE_TYPE = -4;
    private int mErrorCode;

    public CipherChainException(int errorCode) {
        this.mErrorCode = errorCode;
    }

    public CipherChainException(String errorMessage, int errorCode) {
        super(errorMessage);
        this.mErrorCode = errorCode;
    }

    public CipherChainException(Throwable throwable, int errorCode) {
        super(throwable);
        this.mErrorCode = errorCode;
    }

    public CipherChainException(String errorMessage, Throwable throwable, int errorCode) {
        super(errorMessage, throwable);
        this.mErrorCode = errorCode;
    }

    public int getErrorCode() {
        return this.mErrorCode;
    }

    public void setErrorCode(int errorCode) {
        this.mErrorCode = errorCode;
    }

    @Override // java.lang.Throwable
    public void printStackTrace(PrintStream paramPrintStream) {
        paramPrintStream.println("ErrorCode = " + getErrorCode());
        super.printStackTrace(paramPrintStream);
    }

    @Override // java.lang.Throwable
    public void printStackTrace(PrintWriter paramPrintWriter) {
        paramPrintWriter.println("ErrorCode = " + getErrorCode());
        super.printStackTrace(paramPrintWriter);
    }
}
