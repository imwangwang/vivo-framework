package vendor.vivo.hardware.biometrics.analysis.V1_1;

import java.util.ArrayList;

/* loaded from: classes.dex */
public final class Action {
    public static final int SESSION_EVENT_ADDED = 4;
    public static final int SESSION_REGISTERED = 1;
    public static final int SESSION_REMOVED = 2;
    public static final int SESSION_TRIGGERED = 3;

    public static final String toString(int o) {
        if (o == 1) {
            return "SESSION_REGISTERED";
        }
        if (o == 2) {
            return "SESSION_REMOVED";
        }
        if (o == 3) {
            return "SESSION_TRIGGERED";
        }
        if (o == 4) {
            return "SESSION_EVENT_ADDED";
        }
        return "0x" + Integer.toHexString(o);
    }

    public static final String dumpBitfield(int o) {
        ArrayList<String> list = new ArrayList<>();
        int flipped = 0;
        if ((o & 1) == 1) {
            list.add("SESSION_REGISTERED");
            flipped = 0 | 1;
        }
        if ((o & 2) == 2) {
            list.add("SESSION_REMOVED");
            flipped |= 2;
        }
        if ((o & 3) == 3) {
            list.add("SESSION_TRIGGERED");
            flipped |= 3;
        }
        if ((o & 4) == 4) {
            list.add("SESSION_EVENT_ADDED");
            flipped |= 4;
        }
        if (o != flipped) {
            list.add("0x" + Integer.toHexString((~flipped) & o));
        }
        return String.join(" | ", list);
    }
}
