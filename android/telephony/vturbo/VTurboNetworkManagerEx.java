package android.telephony.vturbo;

import android.app.PendingIntent;
import android.os.Bundle;
import android.os.Handler;

/* loaded from: classes.dex */
public class VTurboNetworkManagerEx {
    public static int checkVTurboNetworkAuthenticated(int licenses) {
        return VTurboNetworkManager.getInstance().checkVTurboNetworkAuthenticated(licenses);
    }

    public static String getVTurboNetworkVersion() {
        return VTurboNetworkManager.getInstance().getVTurboNetworkVersion();
    }

    public static int registerVTurboNetworkEvents(Handler handler, int events) {
        return VTurboNetworkManager.getInstance().registerVTurboNetworkEvents(handler, events);
    }

    public static int unregisterVTurboNetworkEvents(Handler handler) {
        return VTurboNetworkManager.getInstance().unregisterVTurboNetworkEvents(handler);
    }

    public static Bundle getVTurboNetworkQoEInfo() {
        return VTurboNetworkManager.getInstance().getVTurboNetworkQoEInfo();
    }

    public static Bundle getVTurboNetworkCarrierInfo() {
        return VTurboNetworkManager.getInstance().getVTurboNetworkCarrierInfo();
    }

    public static Bundle getVTurboNetworkSystemInfo() {
        return VTurboNetworkManager.getInstance().getVTurboNetworkSystemInfo();
    }

    public static int getVTurboNetworkCurProcDualDataUsable() {
        return VTurboNetworkManager.getInstance().getVTurboNetworkCurProcDualDataUsable();
    }

    public static Bundle getVTurboSatelliteAvailability(int satelliteType) {
        return VTurboNetworkManager.getInstance().getVTurboSatelliteAvailability(satelliteType);
    }

    public static void sendVturboBeidouMessage(String[] receiveMobileList, String text, double longitude, double latitude, PendingIntent sentIntent) {
        VTurboNetworkManager.getInstance().sendBeidouMessage(receiveMobileList, text, longitude, latitude, sentIntent);
    }

    public static void receiveVturboBeidouMessage(String[] filterList, PendingIntent receiveIntent) {
        VTurboNetworkManager.getInstance().receiveBeidouMessage(filterList, receiveIntent);
    }
}
