package com.vivo.sensor.AiAbility;

/* loaded from: classes.dex */
public class AiAbilityInfo {
    public static final int SCENARIOSCENARIO_LEAVE_OFFICE_SHOPPINGMALL = 6;
    public static final int SCENARIO_GO_HOME = 1;
    public static final int SCENARIO_GO_OFFICE = 4;
    public static final int SCENARIO_HOME = 0;
    public static final int SCENARIO_LEAVE_HOME = 2;
    public static final int SCENARIO_LEAVE_OFFICE = 5;
    public static final int SCENARIO_OFFICE = 3;
    public static final int SCENARIO_UNKNOWN = -1;

    public static boolean isAtHome(int scenarioStatus) {
        return scenarioStatus == 0 || scenarioStatus == 1;
    }

    public static boolean isAtOffice(int scenarioStatus) {
        return scenarioStatus == 3 || scenarioStatus == 4;
    }
}
