package com.vivo.sensor.brightness.info;

import com.vivo.sensor.common.ParseJsonUtil;
import com.vivo.sensor.common.SElog;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class AutoList {
    private static final int EXECUTE_ADD = 1;
    private static final int EXECUTE_DELETE = 0;
    private static final String FRAMEWORK_LIST_PATH = "data/SensorConfig/SensorUpdateFrameworkList.json";
    private static final String LOCAL_LIST_PATH = "system/etc/SensorConfig/SensorFrameworkList.json";
    private static final String LOCAL_SCENE_TYPE_LIST_PATH = "system/etc/SensorConfig/SceneRecognizeList.json";
    private static final String TAG = "AutoList";
    private static boolean supportDrive = false;
    private static boolean supportRider = false;
    private static final AutoList instance = new AutoList();
    private List<String> userBrList = new ArrayList();
    private List<String> autoBrightWhiteList = new ArrayList();
    private List<String> curveList = new ArrayList();
    private List<String> phoneAppList = new ArrayList();
    private List<String> adjWhileList = new ArrayList();
    private List<String> autoBrightModeWhiteList = new ArrayList();
    private List<String> qrcodeWhiteList = new ArrayList();
    private List<String> systemWindowList = new ArrayList();
    private List<String> gmaeGryoPromotionList = new ArrayList();
    private List<String> gameAppList = new ArrayList();
    private List<String> SCENE_TYPE_UNKNOWN = new ArrayList();
    private List<String> SCENE_TYPE_DEMO = new ArrayList();
    private List<String> SCENE_TYPE_DEMO2 = new ArrayList();
    private List<String> SCENE_TYPE_ON_FOOT = new ArrayList();
    private List<String> SCENE_TYPE_POCKET = new ArrayList();
    private List<String> SCENE_TYPE_POCKET_FUSION = new ArrayList();
    private List<String> SCENE_TYPE_RAISE_HAND = new ArrayList();
    private List<String> SCENE_TYPE_IN_VEHICLE = new ArrayList();
    private List<String> SCENE_TYPE_STILL = new ArrayList();
    private List<String> SCENE_TYPE_WALKING = new ArrayList();
    private List<String> SCENE_TYPE_RUNNING = new ArrayList();
    private List<String> SCENE_TYPE_ON_BICYCLE = new ArrayList();
    private List<String> SCENE_TYPE_IN_HIGH_SPEED_RAIL = new ArrayList();
    private List<String> SCENE_TYPE_IN_ELEVATOR = new ArrayList();
    private List<String> SCENE_TYPE_ON_FOOT_FAST = new ArrayList();
    private List<String> SCENE_TYPE_AIRPLANE_TRACK = new ArrayList();
    private List<String> SCENE_TYPE_CALL_HOLD_SIDE = new ArrayList();
    private List<String> SCENE_TYPE_MAX = new ArrayList();
    private HashMap<Integer, List<String>> sceneWhiteList = new HashMap<Integer, List<String>>() { // from class: com.vivo.sensor.brightness.info.AutoList.1
        {
            put(0, AutoList.this.SCENE_TYPE_UNKNOWN);
            put(1, AutoList.this.SCENE_TYPE_DEMO);
            put(2, AutoList.this.SCENE_TYPE_DEMO2);
            put(3, AutoList.this.SCENE_TYPE_ON_FOOT);
            put(4, AutoList.this.SCENE_TYPE_POCKET);
            put(5, AutoList.this.SCENE_TYPE_POCKET_FUSION);
            put(6, AutoList.this.SCENE_TYPE_POCKET_FUSION);
            put(7, AutoList.this.SCENE_TYPE_RAISE_HAND);
            put(8, AutoList.this.SCENE_TYPE_IN_VEHICLE);
            put(9, AutoList.this.SCENE_TYPE_STILL);
            put(10, AutoList.this.SCENE_TYPE_WALKING);
            put(11, AutoList.this.SCENE_TYPE_RUNNING);
            put(12, AutoList.this.SCENE_TYPE_ON_BICYCLE);
            put(13, AutoList.this.SCENE_TYPE_IN_HIGH_SPEED_RAIL);
            put(14, AutoList.this.SCENE_TYPE_IN_ELEVATOR);
            put(15, AutoList.this.SCENE_TYPE_ON_FOOT_FAST);
            put(16, AutoList.this.SCENE_TYPE_AIRPLANE_TRACK);
            put(17, AutoList.this.SCENE_TYPE_CALL_HOLD_SIDE);
            put(30, AutoList.this.SCENE_TYPE_MAX);
        }
    };

    public static AutoList getInstance() {
        return instance;
    }

    private AutoList() throws JSONException {
        initList();
        initSceneTypeList();
        scanDataListFile(1);
        scanDataListFile(0);
        initSupportCurve();
    }

    private void initList() throws JSONException {
        try {
            File json_file = new File(LOCAL_LIST_PATH);
            if (json_file.exists()) {
                JSONObject json_obj = ParseJsonUtil.parseJsonObj(LOCAL_LIST_PATH);
                Iterator it = json_obj.keys();
                while (it.hasNext()) {
                    String listName = String.valueOf(it.next());
                    JSONArray array = json_obj.getJSONArray(listName);
                    for (int i = 0; i < array.length(); i++) {
                        String itemName = array.getString(i);
                        SElog.d(TAG, "" + listName + " add : " + itemName);
                        updateList(listName, itemName, 1);
                    }
                }
                return;
            }
            SElog.e(TAG, "initList list file not exists!");
        } catch (Exception e) {
            SElog.e(TAG, "initList error! Exception e " + e);
        }
    }

    private void initSceneTypeList() throws JSONException {
        try {
            File json_file = new File(LOCAL_SCENE_TYPE_LIST_PATH);
            if (json_file.exists()) {
                JSONObject json_obj = ParseJsonUtil.parseJsonObj(LOCAL_SCENE_TYPE_LIST_PATH);
                Iterator it = json_obj.keys();
                while (it.hasNext()) {
                    String listName = String.valueOf(it.next());
                    JSONArray array = json_obj.getJSONArray(listName);
                    for (int i = 0; i < array.length(); i++) {
                        String itemName = array.getString(i);
                        SElog.d(TAG, "" + listName + " add : " + itemName);
                        updateSceneTypeList(listName, itemName, 1);
                    }
                }
                return;
            }
            SElog.e(TAG, "initSceneTypeList list file not exists!");
        } catch (Exception e) {
            SElog.e(TAG, "initSceneTypeList error! Exception e " + e);
        }
    }

    private void scanDataListFile(int execute) throws JSONException {
        SElog.e(TAG, "scanDataListFile");
        String jsonObjName = null;
        if (execute == 1) {
            jsonObjName = "add";
        }
        if (execute == 0) {
            jsonObjName = "delete";
        }
        try {
            File jsonFile = new File(FRAMEWORK_LIST_PATH);
            if (jsonFile.exists() && jsonObjName != null) {
                JSONObject mJsonObj = ParseJsonUtil.parseJsonObj(FRAMEWORK_LIST_PATH);
                JSONObject obj = mJsonObj.getJSONObject(jsonObjName);
                Iterator it = obj.keys();
                while (it.hasNext()) {
                    String listName = String.valueOf(it.next());
                    JSONArray array = obj.getJSONArray(listName);
                    for (int i = 0; i < array.length(); i++) {
                        String itemName = array.getString(i);
                        SElog.d(TAG, "" + listName + " " + jsonObjName + " " + itemName);
                        updateList(listName, itemName, execute);
                    }
                }
                return;
            }
            SElog.e(TAG, "scanDataListFile list file not exists!");
        } catch (Exception e) {
            SElog.e(TAG, "scanDataListFile error! Exception e " + e);
        }
    }

    public void updateList(String listName, String itemName, int execute) {
        if (execute == 1) {
            if (listName.equals("userBrList")) {
                addSingleItem(this.userBrList, itemName);
            }
            if (listName.equals("autoBrightWhiteList")) {
                addSingleItem(this.autoBrightWhiteList, itemName);
            }
            if (listName.equals("curveList")) {
                addSingleItem(this.curveList, itemName);
            }
            if (listName.equals("phoneAppList")) {
                addSingleItem(this.phoneAppList, itemName);
            }
            if (listName.equals("adjWhileList")) {
                addSingleItem(this.adjWhileList, itemName);
            }
            if (listName.equals("autoBrightModeWhiteList")) {
                addSingleItem(this.autoBrightModeWhiteList, itemName);
            }
            if (listName.equals("qrcodeWhiteList")) {
                addSingleItem(this.qrcodeWhiteList, itemName);
            }
            if (listName.equals("systemWindowList")) {
                addSingleItem(this.systemWindowList, itemName);
            }
            if (listName.equals("gameGyroscopeOptimizationList")) {
                addSingleItem(this.gmaeGryoPromotionList, itemName);
            }
            if (listName.equals("gameAppList")) {
                addSingleItem(this.gameAppList, itemName);
                return;
            }
            return;
        }
        if (execute == 0) {
            if (listName.equals("userBrList")) {
                deleteSingleItem(this.userBrList, itemName);
            }
            if (listName.equals("autoBrightWhiteList")) {
                deleteSingleItem(this.autoBrightWhiteList, itemName);
            }
            if (listName.equals("curveList")) {
                deleteSingleItem(this.curveList, itemName);
            }
            if (listName.equals("phoneAppList")) {
                deleteSingleItem(this.phoneAppList, itemName);
            }
            if (listName.equals("adjWhileList")) {
                deleteSingleItem(this.adjWhileList, itemName);
            }
            if (listName.equals("autoBrightModeWhiteList")) {
                deleteSingleItem(this.autoBrightModeWhiteList, itemName);
            }
            if (listName.equals("qrcodeWhiteList")) {
                deleteSingleItem(this.qrcodeWhiteList, itemName);
            }
            if (listName.equals("systemWindowList")) {
                deleteSingleItem(this.systemWindowList, itemName);
            }
            if (listName.equals("gameGyroscopeOptimizationList")) {
                deleteSingleItem(this.gmaeGryoPromotionList, itemName);
            }
            if (listName.equals("gameAppList")) {
                deleteSingleItem(this.gameAppList, itemName);
            }
        }
    }

    public void updateSceneTypeList(String listName, String itemName, int execute) {
        if (execute == 1) {
            if (listName.equals("SCENE_TYPE_UNKNOWN")) {
                addSingleItem(this.SCENE_TYPE_UNKNOWN, itemName);
            }
            if (listName.equals("SCENE_TYPE_DEMO")) {
                addSingleItem(this.SCENE_TYPE_DEMO, itemName);
            }
            if (listName.equals("SCENE_TYPE_DEMO2")) {
                addSingleItem(this.SCENE_TYPE_DEMO2, itemName);
            }
            if (listName.equals("SCENE_TYPE_ON_FOOT")) {
                addSingleItem(this.SCENE_TYPE_ON_FOOT, itemName);
            }
            if (listName.equals("SCENE_TYPE_POCKET")) {
                addSingleItem(this.SCENE_TYPE_POCKET, itemName);
            }
            if (listName.equals("SCENE_TYPE_POCKET_FUSION")) {
                addSingleItem(this.SCENE_TYPE_POCKET_FUSION, itemName);
            }
            if (listName.equals("SCENE_TYPE_RAISE_HAND")) {
                addSingleItem(this.SCENE_TYPE_RAISE_HAND, itemName);
            }
            if (listName.equals("SCENE_TYPE_IN_VEHICLE")) {
                addSingleItem(this.SCENE_TYPE_IN_VEHICLE, itemName);
            }
            if (listName.equals("SCENE_TYPE_STILL")) {
                addSingleItem(this.SCENE_TYPE_STILL, itemName);
            }
            if (listName.equals("SCENE_TYPE_WALKING")) {
                addSingleItem(this.SCENE_TYPE_WALKING, itemName);
            }
            if (listName.equals("SCENE_TYPE_RUNNING")) {
                addSingleItem(this.SCENE_TYPE_RUNNING, itemName);
            }
            if (listName.equals("SCENE_TYPE_ON_BICYCLE")) {
                addSingleItem(this.SCENE_TYPE_ON_BICYCLE, itemName);
            }
            if (listName.equals("SCENE_TYPE_IN_HIGH_SPEED_RAIL")) {
                addSingleItem(this.SCENE_TYPE_IN_HIGH_SPEED_RAIL, itemName);
            }
            if (listName.equals("SCENE_TYPE_IN_ELEVATOR")) {
                addSingleItem(this.SCENE_TYPE_IN_ELEVATOR, itemName);
            }
            if (listName.equals("SCENE_TYPE_ON_FOOT_FAST")) {
                addSingleItem(this.SCENE_TYPE_ON_FOOT_FAST, itemName);
            }
            if (listName.equals("SCENE_TYPE_AIRPLANE_TRACK")) {
                addSingleItem(this.SCENE_TYPE_AIRPLANE_TRACK, itemName);
            }
            if (listName.equals("SCENE_TYPE_CALL_HOLD_SIDE")) {
                addSingleItem(this.SCENE_TYPE_CALL_HOLD_SIDE, itemName);
            }
            if (listName.equals("SCENE_TYPE_MAX ")) {
                addSingleItem(this.SCENE_TYPE_MAX, itemName);
                return;
            }
            return;
        }
        if (execute == 0) {
            if (listName.equals("SCENE_TYPE_UNKNOWN")) {
                deleteSingleItem(this.SCENE_TYPE_UNKNOWN, itemName);
            }
            if (listName.equals("SCENE_TYPE_DEMO")) {
                deleteSingleItem(this.SCENE_TYPE_DEMO, itemName);
            }
            if (listName.equals("SCENE_TYPE_DEMO2")) {
                deleteSingleItem(this.SCENE_TYPE_DEMO2, itemName);
            }
            if (listName.equals("SCENE_TYPE_ON_FOOT")) {
                deleteSingleItem(this.SCENE_TYPE_ON_FOOT, itemName);
            }
            if (listName.equals("SCENE_TYPE_POCKET")) {
                deleteSingleItem(this.SCENE_TYPE_POCKET, itemName);
            }
            if (listName.equals("SCENE_TYPE_POCKET_FUSION")) {
                deleteSingleItem(this.SCENE_TYPE_POCKET_FUSION, itemName);
            }
            if (listName.equals("SCENE_TYPE_RAISE_HAND")) {
                deleteSingleItem(this.SCENE_TYPE_RAISE_HAND, itemName);
            }
            if (listName.equals("SCENE_TYPE_IN_VEHICLE")) {
                deleteSingleItem(this.SCENE_TYPE_IN_VEHICLE, itemName);
            }
            if (listName.equals("SCENE_TYPE_STILL")) {
                deleteSingleItem(this.SCENE_TYPE_STILL, itemName);
            }
            if (listName.equals("SCENE_TYPE_WALKING")) {
                deleteSingleItem(this.SCENE_TYPE_WALKING, itemName);
            }
            if (listName.equals("SCENE_TYPE_RUNNING")) {
                deleteSingleItem(this.SCENE_TYPE_RUNNING, itemName);
            }
            if (listName.equals("SCENE_TYPE_ON_BICYCLE")) {
                deleteSingleItem(this.SCENE_TYPE_ON_BICYCLE, itemName);
            }
            if (listName.equals("SCENE_TYPE_IN_HIGH_SPEED_RAIL")) {
                deleteSingleItem(this.SCENE_TYPE_IN_HIGH_SPEED_RAIL, itemName);
            }
            if (listName.equals("SCENE_TYPE_IN_ELEVATOR")) {
                deleteSingleItem(this.SCENE_TYPE_IN_ELEVATOR, itemName);
            }
            if (listName.equals("SCENE_TYPE_ON_FOOT_FAST")) {
                deleteSingleItem(this.SCENE_TYPE_ON_FOOT_FAST, itemName);
            }
            if (listName.equals("SCENE_TYPE_AIRPLANE_TRACK")) {
                deleteSingleItem(this.SCENE_TYPE_AIRPLANE_TRACK, itemName);
            }
            if (listName.equals("SCENE_TYPE_CALL_HOLD_SIDE")) {
                deleteSingleItem(this.SCENE_TYPE_CALL_HOLD_SIDE, itemName);
            }
            if (listName.equals("SCENE_TYPE_MAX ")) {
                deleteSingleItem(this.SCENE_TYPE_MAX, itemName);
            }
        }
    }

    public void addSingleItem(List list, String itemName) {
        if (list.contains(itemName)) {
            return;
        }
        list.add(itemName);
    }

    public void deleteSingleItem(List list, String itemName) {
        if (!list.contains(itemName)) {
            return;
        }
        list.remove(itemName);
    }

    private void initSupportCurve() {
        for (String curve : this.curveList) {
            if (curve.contains("rider")) {
                supportRider = true;
            }
            if (curve.contains("drive")) {
                supportDrive = true;
            }
        }
    }

    public boolean supportDrive() {
        return supportDrive;
    }

    public boolean supportRider() {
        return supportRider;
    }

    public boolean isAutoChangeWhiteList(String changeBy) {
        if (changeBy == null) {
            return false;
        }
        for (String app : this.autoBrightWhiteList) {
            if (changeBy.contains(app)) {
                return true;
            }
        }
        return false;
    }

    public boolean isChangeByUser(String changeBy) {
        if (changeBy == null) {
            return false;
        }
        for (String pkg : this.userBrList) {
            if (pkg.equals(changeBy)) {
                return true;
            }
        }
        return false;
    }

    public boolean isGameCurve(String pkg) {
        if (BrightnessInfo.isGameMode()) {
            for (String app : this.gameAppList) {
                if (pkg.contains(app)) {
                    return true;
                }
            }
            return false;
        }
        return false;
    }

    public int getPhoneAppState(String app) {
        for (String pkg : this.phoneAppList) {
            if (app.contains(pkg)) {
                if (app.contains("com.android.incallui")) {
                    return 1;
                }
                return 2;
            }
        }
        return 0;
    }

    public boolean isAdjWhiteList(String changeBy) {
        if (changeBy == null) {
            return false;
        }
        for (String app : this.adjWhileList) {
            if (changeBy.contains(app)) {
                return true;
            }
        }
        return false;
    }

    public boolean isNoTransitionApp(String app) {
        String[] noTransitionList = {"com.bbk.launcher"};
        for (String pkg : noTransitionList) {
            if (app.contains(pkg)) {
                return true;
            }
        }
        return false;
    }

    public boolean isAutoModeChangeWhiteList(String changeBy) {
        if (changeBy == null) {
            return false;
        }
        for (String app : this.autoBrightModeWhiteList) {
            if (changeBy.contains(app)) {
                return true;
            }
        }
        return false;
    }

    public boolean isSceneWhiteList(String pkg, int type) {
        if (pkg == null) {
            return false;
        }
        if (!this.sceneWhiteList.containsKey(Integer.valueOf(type))) {
            SElog.i(TAG, "no such type, please confirm");
        }
        List<String> whiteList = this.sceneWhiteList.get(Integer.valueOf(type));
        for (String app : whiteList) {
            if (pkg.contains(app)) {
                return true;
            }
        }
        SElog.i(TAG, pkg + " is not in whitelist. whiteList[" + type + "]: " + whiteList);
        return false;
    }

    public boolean isQRcodeWhiteList(String pkg) {
        if (pkg == null) {
            return false;
        }
        for (String app : this.qrcodeWhiteList) {
            if (pkg.contains(app)) {
                return true;
            }
        }
        return false;
    }

    public boolean isSystemWindowList(String pkg) {
        if (pkg == null) {
            return false;
        }
        for (String app : this.systemWindowList) {
            if (pkg.contains(app)) {
                return true;
            }
        }
        return false;
    }

    public boolean isGameGryoPromotionWhiteList(String pkg) {
        if (pkg == null) {
            return false;
        }
        for (String app : this.gmaeGryoPromotionList) {
            if (pkg.contains(app)) {
                return true;
            }
        }
        return false;
    }
}
