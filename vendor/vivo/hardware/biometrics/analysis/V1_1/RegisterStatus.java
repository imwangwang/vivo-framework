package vendor.vivo.hardware.biometrics.analysis.V1_1;

import java.util.ArrayList;

/* loaded from: classes.dex */
public final class RegisterStatus {
    public static final int DUPLICATE_SEESION = -2;
    public static final int ILLEGAL_FORMAT = -1;

    public static final String toString(int o) {
        if (o == -1) {
            return "ILLEGAL_FORMAT";
        }
        if (o == -2) {
            return "DUPLICATE_SEESION";
        }
        return "0x" + Integer.toHexString(o);
    }

    public static final String dumpBitfield(int o) {
        ArrayList<String> list = new ArrayList<>();
        int flipped = 0;
        if ((o & (-1)) == -1) {
            list.add("ILLEGAL_FORMAT");
            flipped = 0 | (-1);
        }
        if ((o & (-2)) == -2) {
            list.add("DUPLICATE_SEESION");
            flipped |= -2;
        }
        if (o != flipped) {
            list.add("0x" + Integer.toHexString((~flipped) & o));
        }
        return String.join(" | ", list);
    }
}
