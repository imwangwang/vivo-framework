package com.vivo.aiengine.sdk.fw.bean;

import org.json.JSONObject;

/* loaded from: classes.dex */
public class Request {
    private String mAbilityId;
    private String mExtras;
    private JSONObject mParams;

    public Request(String abilityId) {
        this.mAbilityId = abilityId;
    }

    public String getAbilityId() {
        return this.mAbilityId;
    }

    public void setAbilityId(String abilityId) {
        this.mAbilityId = abilityId;
    }

    public JSONObject getParams() {
        return this.mParams;
    }

    public void setParams(JSONObject params) {
        this.mParams = params;
    }

    public String getExtras() {
        return this.mExtras;
    }

    public void setExtras(String extras) {
        this.mExtras = extras;
    }
}
