package android.location;

/* loaded from: classes.dex */
public class VivoLocationImpl implements IVivoLocation {
    VIVORsaForLocation vivoRsaForLocation = VIVORsaForLocation.getInstance();

    public String encryptLocation(double dLat, double dLong) {
        return this.vivoRsaForLocation.checkEncrypt(dLat, dLong);
    }
}
