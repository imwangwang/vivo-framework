package com.vivo.aiengine.sdk.fw;

import android.os.Process;
import android.text.TextUtils;
import com.vivo.aiengine.abilityhub.BridgeRequest;
import com.vivo.aiengine.abilityhub.BridgeResponse;
import com.vivo.aiengine.sdk.fw.bean.Request;
import com.vivo.aiengine.sdk.fw.bean.Response;
import com.vivo.common.utils.VLog;
import com.vivo.services.cipher.utils.SecurityKeyException;
import java.util.Arrays;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

/* loaded from: classes.dex */
class BridgeDataConverter {
    private static final String KEY_ABILITY_ID = "abilityId";
    private static final String KEY_CODE = "code";
    private static final String KEY_PARAMS = "params";
    private static final String TAG = "AISDK-DataConverter";

    BridgeDataConverter() {
    }

    static BridgeRequest convertSubscribeRequest(Request request, String pkgName, String businessId) {
        return convertRequest(request, pkgName, businessId, true);
    }

    static BridgeRequest convertQueryRequest(Request request, String pkgName, String businessId) {
        return convertRequest(request, pkgName, businessId, false);
    }

    private static BridgeRequest convertRequest(Request request, String pkgName, String businessId, boolean isRegister) throws JSONException {
        int pid = Process.myPid();
        BridgeRequest bridgeRequest = new BridgeRequest();
        bridgeRequest.setAppId(businessId);
        bridgeRequest.setPid(pid);
        bridgeRequest.setPkgName(pkgName);
        bridgeRequest.setRequestId(generateRequestId());
        bridgeRequest.setVersion(1000);
        bridgeRequest.setExtras(request.getExtras());
        int callbackId = isRegister ? generateCallbackId(request.getAbilityId(), bridgeRequest) : generateCallbackId(businessId + request.getAbilityId());
        bridgeRequest.setCallbackId(callbackId);
        try {
            JSONObject json = new JSONObject();
            json.put(KEY_ABILITY_ID, request.getAbilityId());
            JSONObject params = request.getParams();
            if (params != null) {
                json.put(KEY_PARAMS, params);
            }
            bridgeRequest.setPayload(json.toString());
        } catch (Exception e) {
            VLog.e(TAG, "params convert fail." + e);
        }
        return bridgeRequest;
    }

    private static int generateCallbackId(String abilityId, BridgeRequest request) {
        String[] array = {abilityId, request.getAppId(), request.getAppKey(), String.valueOf(request.getPid()), request.getPkgName(), String.valueOf(request.getVersion())};
        return Arrays.hashCode(array);
    }

    private static int generateCallbackId(String salt) {
        String id = UUID.randomUUID().toString() + salt;
        return id.hashCode();
    }

    private static int generateRequestId() {
        int id = UUID.randomUUID().hashCode();
        if (id < 0) {
            return -id;
        }
        return id;
    }

    static Response convertResponse(BridgeResponse bridgeResponse) throws JSONException {
        int code;
        Response response = new Response(convertCode(bridgeResponse.getRespCode()));
        response.setRespMsg(bridgeResponse.getRespMsg());
        String payload = bridgeResponse.getPayload();
        if (!TextUtils.isEmpty(payload)) {
            try {
                Object value = new JSONTokener(payload).nextValue();
                JSONObject result = null;
                if (value instanceof JSONObject) {
                    JSONObject object = (JSONObject) value;
                    result = object.optJSONObject(KEY_PARAMS);
                } else {
                    if (value instanceof JSONArray) {
                        JSONArray array = (JSONArray) value;
                        if (array.length() > 0 && (code = (result = array.getJSONObject(0)).optInt(KEY_CODE)) > 0) {
                            result.put(KEY_CODE, convertCode(code));
                        }
                    }
                    response.setResult(result);
                }
                response.setResult(result);
            } catch (Exception e) {
                VLog.e(TAG, "parse result error." + e);
                response.setRespCode(Constants.CODE_UNEXPECTED_ERROR);
                response.setRespMsg("parse result error.");
            }
        } else {
            VLog.d(TAG, "response payload is null.");
        }
        return response;
    }

    private static int convertCode(int serverCode) {
        switch (serverCode) {
            case 200:
                return 200;
            case 400:
            case SecurityKeyException.SK_ERROR_SERVER_UNIQUEID_NOT_FOUND /* 404 */:
                return Constants.CODE_PARAMS_ILLEGAL;
            case 401:
            case 405:
                return Constants.CODE_VERIFY_ERROR;
            case 406:
                return Constants.CODE_REPEAT_REQUEST;
            case 500:
                return Constants.CODE_SERVER_EXCEPTION;
            default:
                return Constants.CODE_UNEXPECTED_ERROR;
        }
    }
}
