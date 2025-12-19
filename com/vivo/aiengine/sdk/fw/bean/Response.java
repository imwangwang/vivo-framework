package com.vivo.aiengine.sdk.fw.bean;

import org.json.JSONObject;

/* loaded from: classes.dex */
public class Response {
    private int mRespCode;
    private String mRespMsg;
    private JSONObject mResult;

    public Response(int code) {
        this.mRespCode = code;
    }

    public Response(int code, String message) {
        this.mRespCode = code;
        this.mRespMsg = message;
    }

    public int getRespCode() {
        return this.mRespCode;
    }

    public void setRespCode(int respCode) {
        this.mRespCode = respCode;
    }

    public String getRespMsg() {
        return this.mRespMsg;
    }

    public void setRespMsg(String respMsg) {
        this.mRespMsg = respMsg;
    }

    public JSONObject getResult() {
        return this.mResult;
    }

    public void setResult(JSONObject result) {
        this.mResult = result;
    }
}
