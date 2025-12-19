package vendor.vivo.hardware.biometrics.fingerprint.V3_0;

import java.util.ArrayList;

/* loaded from: classes.dex */
public final class RequestStatusExt {
    public static final int ACCEPTED = 0;
    public static final int BUSY = -16;
    public static final int INVAL = -22;
    public static final int NOT_SUPPORT = -1;

    public static final String toString(int o) {
        if (o == 0) {
            return "ACCEPTED";
        }
        if (o == -1) {
            return "NOT_SUPPORT";
        }
        if (o == -16) {
            return "BUSY";
        }
        if (o == -22) {
            return "INVAL";
        }
        return "0x" + Integer.toHexString(o);
    }

    public static final String dumpBitfield(int o) {
        ArrayList<String> list = new ArrayList<>();
        int flipped = 0;
        list.add("ACCEPTED");
        if ((o & (-1)) == -1) {
            list.add("NOT_SUPPORT");
            flipped = 0 | (-1);
        }
        if ((o & (-16)) == -16) {
            list.add("BUSY");
            flipped |= -16;
        }
        if ((o & (-22)) == -22) {
            list.add("INVAL");
            flipped |= -22;
        }
        if (o != flipped) {
            list.add("0x" + Integer.toHexString((~flipped) & o));
        }
        return String.join(" | ", list);
    }
}
