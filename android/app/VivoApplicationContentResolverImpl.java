package android.app;

/* loaded from: classes.dex */
public class VivoApplicationContentResolverImpl implements IVivoApplicationContentResolver {
    static final String TAG = "VivoContextImplImpl";
    private static final String TAG_VIVOFIREWALL = "VivoFirewall";
    private int mBringupContinuousSwitch = 0;

    public int getBringupContinuousSwitch() {
        return this.mBringupContinuousSwitch;
    }
}
