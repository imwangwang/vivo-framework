package android.telephony;

import android.app.PendingIntent;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import android.os.IRemoteCallback;
import android.os.Parcel;
import android.os.RemoteException;
import android.telephony.IGetDeviceIdDoneCallback;
import android.telephony.IVivoVideoStallCallback;
import android.telephony.IVivoWechatScenarioCallback;
import com.android.internal.telephony.IIntegerConsumer;
import java.util.List;

/* loaded from: classes.dex */
public interface IVivoTelephony extends IInterface {
    public static final String DESCRIPTOR = "android.telephony.IVivoTelephony";

    void addPackageNameToSubSIMAllowList(String str) throws RemoteException;

    void addPackageNamesToSubSIMAllowList(String[] strArr) throws RemoteException;

    void changedSatelliteSate(int i, Bundle bundle) throws RemoteException;

    List<CellInfo> getCellInfoList(int i) throws RemoteException;

    int getCurrentAieScene() throws RemoteException;

    String getCurrentPackageName() throws RemoteException;

    String getCustomOperatorNameForEsim(int i, String str) throws RemoteException;

    int getDefDataUsableInWifi(String str) throws RemoteException;

    int getDsdaDualDataUsable(String str) throws RemoteException;

    boolean getIsUserSubSIMSwitchOn() throws RemoteException;

    String getKernelNetInfo(String str) throws RemoteException;

    String getModemQoeResult(String str) throws RemoteException;

    int getMutilNetworkCapability() throws RemoteException;

    int[] getNetworkSettings(int i) throws RemoteException;

    int getNotAuthStateFromPreference(int i) throws RemoteException;

    String[] getOverseaFailedApps() throws RemoteException;

    boolean getRegStateFromPreference(int i, int i2) throws RemoteException;

    String getSensorInfoWithLocation(String str) throws RemoteException;

    long[] getSleepModeTime(String str) throws RemoteException;

    int getSpeedLimitStatus(int i) throws RemoteException;

    List<String> getSubSIMAllowList() throws RemoteException;

    String getVideoRecoveryInfo() throws RemoteException;

    String getVideoStallInfo() throws RemoteException;

    ServiceState getVivoServiceStateForSubscriber(int i, boolean z, boolean z2, String str, String str2) throws RemoteException;

    @Deprecated
    int invokeOemRilRequestRaw(byte[] bArr, byte[] bArr2) throws RemoteException;

    int invokeOemRilRequestRawBySlot(int i, byte[] bArr, byte[] bArr2) throws RemoteException;

    boolean isAnySTCredentialDisable() throws RemoteException;

    boolean isNetworkSelectionAuto(int i) throws RemoteException;

    boolean isNrRestrictBy27(int i) throws RemoteException;

    boolean isSIMAuthFail(int i) throws RemoteException;

    int notifyAppInfoToSystem(String str, Bundle bundle) throws RemoteException;

    void notifySpecialMessage(int i, int i2, long j, String str, Bundle bundle) throws RemoteException;

    void notifySpeedLimitMessage(int i, long j, boolean z, String str, String str2) throws RemoteException;

    Bundle querySatelliteSystemInfo(int i, Bundle bundle) throws RemoteException;

    void receiveBDTextMessage(String str, int i, PendingIntent pendingIntent) throws RemoteException;

    boolean registerAvCallSceneCallback(IRemoteCallback iRemoteCallback) throws RemoteException;

    boolean registerAvCallStuckCallback(IRemoteCallback iRemoteCallback) throws RemoteException;

    void registerGetDeviceIdDoneCallback(int i, IGetDeviceIdDoneCallback iGetDeviceIdDoneCallback) throws RemoteException;

    void registerVivoVideoStallCallback(IVivoVideoStallCallback iVivoVideoStallCallback) throws RemoteException;

    void registerVivoWechatScenarioCallback(IVivoWechatScenarioCallback iVivoWechatScenarioCallback) throws RemoteException;

    void removePackageNameFromSubSIMAllowList(String str) throws RemoteException;

    void removePackageNamesFromSubSIMAllowList(String[] strArr) throws RemoteException;

    void resetAllSubSIMSettings() throws RemoteException;

    void selectNetworkAutomatic(int i) throws RemoteException;

    void sendBDCommonTextMessage(String str, int i, String[] strArr, String str2, PendingIntent pendingIntent) throws RemoteException;

    void sendBDPositionTextMessage(String str, int i, String[] strArr, String str2, double d, double d2, PendingIntent pendingIntent) throws RemoteException;

    void sendDataStoreInfo(String str) throws RemoteException;

    String sendMipcReqToDmf(int i, int i2, int i3, String str) throws RemoteException;

    String sendSatelliteAtCommand(String[] strArr) throws RemoteException;

    void setIsUserSubSIMSwitchOn(boolean z) throws RemoteException;

    void setNewGameState(int i, String str) throws RemoteException;

    int setSatelliteSarDsi(boolean z, int i) throws RemoteException;

    void setSimPowerStateForSlotWithCallback(int i, int i2, IIntegerConsumer iIntegerConsumer) throws RemoteException;

    int startUsingMobile(int i) throws RemoteException;

    void stopUsingMobile() throws RemoteException;

    int switchSatelliteState(int i, boolean z, boolean z2) throws RemoteException;

    void unregisterAvCallSceneCallback(IRemoteCallback iRemoteCallback) throws RemoteException;

    void unregisterAvCallStuckCallback(IRemoteCallback iRemoteCallback) throws RemoteException;

    void unregisterGetDeviceIdDoneCallback(int i, IGetDeviceIdDoneCallback iGetDeviceIdDoneCallback) throws RemoteException;

    void unregisterVivoVideoStallCallback(IVivoVideoStallCallback iVivoVideoStallCallback) throws RemoteException;

    void unregisterVivoWechatScenarioCallback(IVivoWechatScenarioCallback iVivoWechatScenarioCallback) throws RemoteException;

    public static class Default implements IVivoTelephony {
        @Override // android.telephony.IVivoTelephony
        public ServiceState getVivoServiceStateForSubscriber(int subId, boolean renounceFineLocationAccess, boolean renounceCoarseLocationAccess, String callingPackage, String callingFeatureId) throws RemoteException {
            return null;
        }

        @Override // android.telephony.IVivoTelephony
        public String getCurrentPackageName() throws RemoteException {
            return null;
        }

        @Override // android.telephony.IVivoTelephony
        public void registerGetDeviceIdDoneCallback(int slotId, IGetDeviceIdDoneCallback callback) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public void unregisterGetDeviceIdDoneCallback(int slotId, IGetDeviceIdDoneCallback callback) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public int invokeOemRilRequestRaw(byte[] oemReq, byte[] oemResp) throws RemoteException {
            return 0;
        }

        @Override // android.telephony.IVivoTelephony
        public int invokeOemRilRequestRawBySlot(int slotId, byte[] oemReq, byte[] oemResp) throws RemoteException {
            return 0;
        }

        @Override // android.telephony.IVivoTelephony
        public String getCustomOperatorNameForEsim(int slotId, String operatorNumeric) throws RemoteException {
            return null;
        }

        @Override // android.telephony.IVivoTelephony
        public void notifySpeedLimitMessage(int subid, long arriveTime, boolean isOperatorNumber, String inComingNumber, String messageContext) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public int getSpeedLimitStatus(int subid) throws RemoteException {
            return 0;
        }

        @Override // android.telephony.IVivoTelephony
        public int getMutilNetworkCapability() throws RemoteException {
            return 0;
        }

        @Override // android.telephony.IVivoTelephony
        public int getDefDataUsableInWifi(String callingPackageName) throws RemoteException {
            return 0;
        }

        @Override // android.telephony.IVivoTelephony
        public int getDsdaDualDataUsable(String callingPackageName) throws RemoteException {
            return 0;
        }

        @Override // android.telephony.IVivoTelephony
        public void setIsUserSubSIMSwitchOn(boolean switchState) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public void addPackageNameToSubSIMAllowList(String packageName) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public void addPackageNamesToSubSIMAllowList(String[] packageNames) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public void removePackageNameFromSubSIMAllowList(String packageName) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public void removePackageNamesFromSubSIMAllowList(String[] packageNames) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public boolean getIsUserSubSIMSwitchOn() throws RemoteException {
            return false;
        }

        @Override // android.telephony.IVivoTelephony
        public List<String> getSubSIMAllowList() throws RemoteException {
            return null;
        }

        @Override // android.telephony.IVivoTelephony
        public void resetAllSubSIMSettings() throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public int startUsingMobile(int sceneId) throws RemoteException {
            return 0;
        }

        @Override // android.telephony.IVivoTelephony
        public void stopUsingMobile() throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public int notifyAppInfoToSystem(String packageName, Bundle bundle) throws RemoteException {
            return 0;
        }

        @Override // android.telephony.IVivoTelephony
        public void notifySpecialMessage(int type, int subid, long arriveTime, String inComingNumber, Bundle extraInfo) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public void sendDataStoreInfo(String dataInfo) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public int switchSatelliteState(int satelliteIndex, boolean on, boolean needSwitch) throws RemoteException {
            return 0;
        }

        @Override // android.telephony.IVivoTelephony
        public int setSatelliteSarDsi(boolean on, int dsi) throws RemoteException {
            return 0;
        }

        @Override // android.telephony.IVivoTelephony
        public String sendSatelliteAtCommand(String[] atComand) throws RemoteException {
            return null;
        }

        @Override // android.telephony.IVivoTelephony
        public Bundle querySatelliteSystemInfo(int type, Bundle bundle) throws RemoteException {
            return null;
        }

        @Override // android.telephony.IVivoTelephony
        public void sendBDCommonTextMessage(String packageName, int subId, String[] receiveMobileList, String inputMsgByUser, PendingIntent sentIntent) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public void sendBDPositionTextMessage(String packageName, int subId, String[] receiveMobileList, String inputMsgByUser, double longitude, double latitude, PendingIntent sentIntent) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public void receiveBDTextMessage(String packageName, int subId, PendingIntent receiveIntent) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public void changedSatelliteSate(int type, Bundle bundle) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public String sendMipcReqToDmf(int phoneId, int commandId, int reservedInt, String reservedStr) throws RemoteException {
            return null;
        }

        @Override // android.telephony.IVivoTelephony
        public String getSensorInfoWithLocation(String callingPackageName) throws RemoteException {
            return null;
        }

        @Override // android.telephony.IVivoTelephony
        public int[] getNetworkSettings(int phoneid) throws RemoteException {
            return null;
        }

        @Override // android.telephony.IVivoTelephony
        public String getKernelNetInfo(String callingPackageName) throws RemoteException {
            return null;
        }

        @Override // android.telephony.IVivoTelephony
        public int getCurrentAieScene() throws RemoteException {
            return 0;
        }

        @Override // android.telephony.IVivoTelephony
        public long[] getSleepModeTime(String callingPackageName) throws RemoteException {
            return null;
        }

        @Override // android.telephony.IVivoTelephony
        public String getModemQoeResult(String callingPackageName) throws RemoteException {
            return null;
        }

        @Override // android.telephony.IVivoTelephony
        public void setSimPowerStateForSlotWithCallback(int slotIndex, int state, IIntegerConsumer callback) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public boolean isNetworkSelectionAuto(int phoneId) throws RemoteException {
            return false;
        }

        @Override // android.telephony.IVivoTelephony
        public void selectNetworkAutomatic(int phoneId) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public boolean isNrRestrictBy27(int phoneId) throws RemoteException {
            return false;
        }

        @Override // android.telephony.IVivoTelephony
        public boolean isSIMAuthFail(int phoneId) throws RemoteException {
            return false;
        }

        @Override // android.telephony.IVivoTelephony
        public boolean isAnySTCredentialDisable() throws RemoteException {
            return false;
        }

        @Override // android.telephony.IVivoTelephony
        public String[] getOverseaFailedApps() throws RemoteException {
            return null;
        }

        @Override // android.telephony.IVivoTelephony
        public int getNotAuthStateFromPreference(int subId) throws RemoteException {
            return 0;
        }

        @Override // android.telephony.IVivoTelephony
        public boolean getRegStateFromPreference(int subId, int rat) throws RemoteException {
            return false;
        }

        @Override // android.telephony.IVivoTelephony
        public List<CellInfo> getCellInfoList(int slotId) throws RemoteException {
            return null;
        }

        @Override // android.telephony.IVivoTelephony
        public boolean registerAvCallSceneCallback(IRemoteCallback callback) throws RemoteException {
            return false;
        }

        @Override // android.telephony.IVivoTelephony
        public void unregisterAvCallSceneCallback(IRemoteCallback callback) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public boolean registerAvCallStuckCallback(IRemoteCallback callback) throws RemoteException {
            return false;
        }

        @Override // android.telephony.IVivoTelephony
        public void unregisterAvCallStuckCallback(IRemoteCallback callback) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public void registerVivoVideoStallCallback(IVivoVideoStallCallback callback) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public void unregisterVivoVideoStallCallback(IVivoVideoStallCallback callback) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public String getVideoStallInfo() throws RemoteException {
            return null;
        }

        @Override // android.telephony.IVivoTelephony
        public String getVideoRecoveryInfo() throws RemoteException {
            return null;
        }

        @Override // android.telephony.IVivoTelephony
        public void setNewGameState(int state, String packageName) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public void registerVivoWechatScenarioCallback(IVivoWechatScenarioCallback callback) throws RemoteException {
        }

        @Override // android.telephony.IVivoTelephony
        public void unregisterVivoWechatScenarioCallback(IVivoWechatScenarioCallback callback) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IVivoTelephony {
        static final int TRANSACTION_addPackageNameToSubSIMAllowList = 14;
        static final int TRANSACTION_addPackageNamesToSubSIMAllowList = 15;
        static final int TRANSACTION_changedSatelliteSate = 33;
        static final int TRANSACTION_getCellInfoList = 50;
        static final int TRANSACTION_getCurrentAieScene = 38;
        static final int TRANSACTION_getCurrentPackageName = 2;
        static final int TRANSACTION_getCustomOperatorNameForEsim = 7;
        static final int TRANSACTION_getDefDataUsableInWifi = 11;
        static final int TRANSACTION_getDsdaDualDataUsable = 12;
        static final int TRANSACTION_getIsUserSubSIMSwitchOn = 18;
        static final int TRANSACTION_getKernelNetInfo = 37;
        static final int TRANSACTION_getModemQoeResult = 40;
        static final int TRANSACTION_getMutilNetworkCapability = 10;
        static final int TRANSACTION_getNetworkSettings = 36;
        static final int TRANSACTION_getNotAuthStateFromPreference = 48;
        static final int TRANSACTION_getOverseaFailedApps = 47;
        static final int TRANSACTION_getRegStateFromPreference = 49;
        static final int TRANSACTION_getSensorInfoWithLocation = 35;
        static final int TRANSACTION_getSleepModeTime = 39;
        static final int TRANSACTION_getSpeedLimitStatus = 9;
        static final int TRANSACTION_getSubSIMAllowList = 19;
        static final int TRANSACTION_getVideoRecoveryInfo = 58;
        static final int TRANSACTION_getVideoStallInfo = 57;
        static final int TRANSACTION_getVivoServiceStateForSubscriber = 1;
        static final int TRANSACTION_invokeOemRilRequestRaw = 5;
        static final int TRANSACTION_invokeOemRilRequestRawBySlot = 6;
        static final int TRANSACTION_isAnySTCredentialDisable = 46;
        static final int TRANSACTION_isNetworkSelectionAuto = 42;
        static final int TRANSACTION_isNrRestrictBy27 = 44;
        static final int TRANSACTION_isSIMAuthFail = 45;
        static final int TRANSACTION_notifyAppInfoToSystem = 23;
        static final int TRANSACTION_notifySpecialMessage = 24;
        static final int TRANSACTION_notifySpeedLimitMessage = 8;
        static final int TRANSACTION_querySatelliteSystemInfo = 29;
        static final int TRANSACTION_receiveBDTextMessage = 32;
        static final int TRANSACTION_registerAvCallSceneCallback = 51;
        static final int TRANSACTION_registerAvCallStuckCallback = 53;
        static final int TRANSACTION_registerGetDeviceIdDoneCallback = 3;
        static final int TRANSACTION_registerVivoVideoStallCallback = 55;
        static final int TRANSACTION_registerVivoWechatScenarioCallback = 60;
        static final int TRANSACTION_removePackageNameFromSubSIMAllowList = 16;
        static final int TRANSACTION_removePackageNamesFromSubSIMAllowList = 17;
        static final int TRANSACTION_resetAllSubSIMSettings = 20;
        static final int TRANSACTION_selectNetworkAutomatic = 43;
        static final int TRANSACTION_sendBDCommonTextMessage = 30;
        static final int TRANSACTION_sendBDPositionTextMessage = 31;
        static final int TRANSACTION_sendDataStoreInfo = 25;
        static final int TRANSACTION_sendMipcReqToDmf = 34;
        static final int TRANSACTION_sendSatelliteAtCommand = 28;
        static final int TRANSACTION_setIsUserSubSIMSwitchOn = 13;
        static final int TRANSACTION_setNewGameState = 59;
        static final int TRANSACTION_setSatelliteSarDsi = 27;
        static final int TRANSACTION_setSimPowerStateForSlotWithCallback = 41;
        static final int TRANSACTION_startUsingMobile = 21;
        static final int TRANSACTION_stopUsingMobile = 22;
        static final int TRANSACTION_switchSatelliteState = 26;
        static final int TRANSACTION_unregisterAvCallSceneCallback = 52;
        static final int TRANSACTION_unregisterAvCallStuckCallback = 54;
        static final int TRANSACTION_unregisterGetDeviceIdDoneCallback = 4;
        static final int TRANSACTION_unregisterVivoVideoStallCallback = 56;
        static final int TRANSACTION_unregisterVivoWechatScenarioCallback = 61;

        public Stub() {
            attachInterface(this, IVivoTelephony.DESCRIPTOR);
        }

        public static IVivoTelephony asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IVivoTelephony.DESCRIPTOR);
            if (iin != null && (iin instanceof IVivoTelephony)) {
                return (IVivoTelephony) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            byte[] _arg1;
            byte[] _arg2;
            if (code >= 1 && code <= 16777215) {
                data.enforceInterface(IVivoTelephony.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IVivoTelephony.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    boolean _arg12 = data.readBoolean();
                    boolean _arg22 = data.readBoolean();
                    String _arg3 = data.readString();
                    String _arg4 = data.readString();
                    data.enforceNoDataAvail();
                    ServiceState _result = getVivoServiceStateForSubscriber(_arg0, _arg12, _arg22, _arg3, _arg4);
                    reply.writeNoException();
                    reply.writeTypedObject(_result, 1);
                    return true;
                case 2:
                    String _result2 = getCurrentPackageName();
                    reply.writeNoException();
                    reply.writeString(_result2);
                    return true;
                case 3:
                    int _arg02 = data.readInt();
                    IGetDeviceIdDoneCallback _arg13 = IGetDeviceIdDoneCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    registerGetDeviceIdDoneCallback(_arg02, _arg13);
                    reply.writeNoException();
                    return true;
                case 4:
                    int _arg03 = data.readInt();
                    IGetDeviceIdDoneCallback _arg14 = IGetDeviceIdDoneCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    unregisterGetDeviceIdDoneCallback(_arg03, _arg14);
                    reply.writeNoException();
                    return true;
                case 5:
                    byte[] _arg04 = data.createByteArray();
                    int _arg1_length = data.readInt();
                    if (_arg1_length < 0) {
                        _arg1 = null;
                    } else {
                        _arg1 = new byte[_arg1_length];
                    }
                    data.enforceNoDataAvail();
                    int _result3 = invokeOemRilRequestRaw(_arg04, _arg1);
                    reply.writeNoException();
                    reply.writeInt(_result3);
                    reply.writeByteArray(_arg1);
                    return true;
                case 6:
                    int _arg05 = data.readInt();
                    byte[] _arg15 = data.createByteArray();
                    int _arg2_length = data.readInt();
                    if (_arg2_length < 0) {
                        _arg2 = null;
                    } else {
                        _arg2 = new byte[_arg2_length];
                    }
                    data.enforceNoDataAvail();
                    int _result4 = invokeOemRilRequestRawBySlot(_arg05, _arg15, _arg2);
                    reply.writeNoException();
                    reply.writeInt(_result4);
                    reply.writeByteArray(_arg2);
                    return true;
                case 7:
                    int _arg06 = data.readInt();
                    String _arg16 = data.readString();
                    data.enforceNoDataAvail();
                    String _result5 = getCustomOperatorNameForEsim(_arg06, _arg16);
                    reply.writeNoException();
                    reply.writeString(_result5);
                    return true;
                case 8:
                    int _arg07 = data.readInt();
                    long _arg17 = data.readLong();
                    boolean _arg23 = data.readBoolean();
                    String _arg32 = data.readString();
                    String _arg42 = data.readString();
                    data.enforceNoDataAvail();
                    notifySpeedLimitMessage(_arg07, _arg17, _arg23, _arg32, _arg42);
                    reply.writeNoException();
                    return true;
                case 9:
                    int _arg08 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result6 = getSpeedLimitStatus(_arg08);
                    reply.writeNoException();
                    reply.writeInt(_result6);
                    return true;
                case 10:
                    int _result7 = getMutilNetworkCapability();
                    reply.writeNoException();
                    reply.writeInt(_result7);
                    return true;
                case 11:
                    String _arg09 = data.readString();
                    data.enforceNoDataAvail();
                    int _result8 = getDefDataUsableInWifi(_arg09);
                    reply.writeNoException();
                    reply.writeInt(_result8);
                    return true;
                case 12:
                    String _arg010 = data.readString();
                    data.enforceNoDataAvail();
                    int _result9 = getDsdaDualDataUsable(_arg010);
                    reply.writeNoException();
                    reply.writeInt(_result9);
                    return true;
                case 13:
                    boolean _arg011 = data.readBoolean();
                    data.enforceNoDataAvail();
                    setIsUserSubSIMSwitchOn(_arg011);
                    reply.writeNoException();
                    return true;
                case 14:
                    String _arg012 = data.readString();
                    data.enforceNoDataAvail();
                    addPackageNameToSubSIMAllowList(_arg012);
                    reply.writeNoException();
                    return true;
                case 15:
                    String[] _arg013 = data.createStringArray();
                    data.enforceNoDataAvail();
                    addPackageNamesToSubSIMAllowList(_arg013);
                    reply.writeNoException();
                    return true;
                case 16:
                    String _arg014 = data.readString();
                    data.enforceNoDataAvail();
                    removePackageNameFromSubSIMAllowList(_arg014);
                    reply.writeNoException();
                    return true;
                case 17:
                    String[] _arg015 = data.createStringArray();
                    data.enforceNoDataAvail();
                    removePackageNamesFromSubSIMAllowList(_arg015);
                    reply.writeNoException();
                    return true;
                case 18:
                    boolean _result10 = getIsUserSubSIMSwitchOn();
                    reply.writeNoException();
                    reply.writeBoolean(_result10);
                    return true;
                case 19:
                    List<String> _result11 = getSubSIMAllowList();
                    reply.writeNoException();
                    reply.writeStringList(_result11);
                    return true;
                case 20:
                    resetAllSubSIMSettings();
                    reply.writeNoException();
                    return true;
                case 21:
                    int _arg016 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result12 = startUsingMobile(_arg016);
                    reply.writeNoException();
                    reply.writeInt(_result12);
                    return true;
                case 22:
                    stopUsingMobile();
                    reply.writeNoException();
                    return true;
                case 23:
                    String _arg017 = data.readString();
                    Bundle _arg18 = (Bundle) data.readTypedObject(Bundle.CREATOR);
                    data.enforceNoDataAvail();
                    int _result13 = notifyAppInfoToSystem(_arg017, _arg18);
                    reply.writeNoException();
                    reply.writeInt(_result13);
                    return true;
                case 24:
                    int _arg018 = data.readInt();
                    int _arg19 = data.readInt();
                    long _arg24 = data.readLong();
                    String _arg33 = data.readString();
                    Bundle _arg43 = (Bundle) data.readTypedObject(Bundle.CREATOR);
                    data.enforceNoDataAvail();
                    notifySpecialMessage(_arg018, _arg19, _arg24, _arg33, _arg43);
                    reply.writeNoException();
                    return true;
                case 25:
                    String _arg019 = data.readString();
                    data.enforceNoDataAvail();
                    sendDataStoreInfo(_arg019);
                    reply.writeNoException();
                    return true;
                case 26:
                    int _arg020 = data.readInt();
                    boolean _arg110 = data.readBoolean();
                    boolean _arg25 = data.readBoolean();
                    data.enforceNoDataAvail();
                    int _result14 = switchSatelliteState(_arg020, _arg110, _arg25);
                    reply.writeNoException();
                    reply.writeInt(_result14);
                    return true;
                case 27:
                    boolean _arg021 = data.readBoolean();
                    int _arg111 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result15 = setSatelliteSarDsi(_arg021, _arg111);
                    reply.writeNoException();
                    reply.writeInt(_result15);
                    return true;
                case 28:
                    String[] _arg022 = data.createStringArray();
                    data.enforceNoDataAvail();
                    String _result16 = sendSatelliteAtCommand(_arg022);
                    reply.writeNoException();
                    reply.writeString(_result16);
                    return true;
                case 29:
                    int _arg023 = data.readInt();
                    Bundle _arg112 = (Bundle) data.readTypedObject(Bundle.CREATOR);
                    data.enforceNoDataAvail();
                    Bundle _result17 = querySatelliteSystemInfo(_arg023, _arg112);
                    reply.writeNoException();
                    reply.writeTypedObject(_result17, 1);
                    return true;
                case 30:
                    String _arg024 = data.readString();
                    int _arg113 = data.readInt();
                    String[] _arg26 = data.createStringArray();
                    String _arg34 = data.readString();
                    PendingIntent _arg44 = (PendingIntent) data.readTypedObject(PendingIntent.CREATOR);
                    data.enforceNoDataAvail();
                    sendBDCommonTextMessage(_arg024, _arg113, _arg26, _arg34, _arg44);
                    reply.writeNoException();
                    return true;
                case 31:
                    String _arg025 = data.readString();
                    int _arg114 = data.readInt();
                    String[] _arg27 = data.createStringArray();
                    String _arg35 = data.readString();
                    double _arg45 = data.readDouble();
                    double _arg5 = data.readDouble();
                    PendingIntent _arg6 = (PendingIntent) data.readTypedObject(PendingIntent.CREATOR);
                    data.enforceNoDataAvail();
                    sendBDPositionTextMessage(_arg025, _arg114, _arg27, _arg35, _arg45, _arg5, _arg6);
                    reply.writeNoException();
                    return true;
                case 32:
                    String _arg026 = data.readString();
                    int _arg115 = data.readInt();
                    PendingIntent _arg28 = (PendingIntent) data.readTypedObject(PendingIntent.CREATOR);
                    data.enforceNoDataAvail();
                    receiveBDTextMessage(_arg026, _arg115, _arg28);
                    reply.writeNoException();
                    return true;
                case 33:
                    int _arg027 = data.readInt();
                    Bundle _arg116 = (Bundle) data.readTypedObject(Bundle.CREATOR);
                    data.enforceNoDataAvail();
                    changedSatelliteSate(_arg027, _arg116);
                    reply.writeNoException();
                    return true;
                case 34:
                    int _arg028 = data.readInt();
                    int _arg117 = data.readInt();
                    int _arg29 = data.readInt();
                    String _arg36 = data.readString();
                    data.enforceNoDataAvail();
                    String _result18 = sendMipcReqToDmf(_arg028, _arg117, _arg29, _arg36);
                    reply.writeNoException();
                    reply.writeString(_result18);
                    return true;
                case 35:
                    String _arg029 = data.readString();
                    data.enforceNoDataAvail();
                    String _result19 = getSensorInfoWithLocation(_arg029);
                    reply.writeNoException();
                    reply.writeString(_result19);
                    return true;
                case 36:
                    int _arg030 = data.readInt();
                    data.enforceNoDataAvail();
                    int[] _result20 = getNetworkSettings(_arg030);
                    reply.writeNoException();
                    reply.writeIntArray(_result20);
                    return true;
                case 37:
                    String _arg031 = data.readString();
                    data.enforceNoDataAvail();
                    String _result21 = getKernelNetInfo(_arg031);
                    reply.writeNoException();
                    reply.writeString(_result21);
                    return true;
                case 38:
                    int _result22 = getCurrentAieScene();
                    reply.writeNoException();
                    reply.writeInt(_result22);
                    return true;
                case 39:
                    String _arg032 = data.readString();
                    data.enforceNoDataAvail();
                    long[] _result23 = getSleepModeTime(_arg032);
                    reply.writeNoException();
                    reply.writeLongArray(_result23);
                    return true;
                case 40:
                    String _arg033 = data.readString();
                    data.enforceNoDataAvail();
                    String _result24 = getModemQoeResult(_arg033);
                    reply.writeNoException();
                    reply.writeString(_result24);
                    return true;
                case 41:
                    int _arg034 = data.readInt();
                    int _arg118 = data.readInt();
                    IIntegerConsumer _arg210 = IIntegerConsumer.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    setSimPowerStateForSlotWithCallback(_arg034, _arg118, _arg210);
                    reply.writeNoException();
                    return true;
                case 42:
                    int _arg035 = data.readInt();
                    data.enforceNoDataAvail();
                    boolean _result25 = isNetworkSelectionAuto(_arg035);
                    reply.writeNoException();
                    reply.writeBoolean(_result25);
                    return true;
                case 43:
                    int _arg036 = data.readInt();
                    data.enforceNoDataAvail();
                    selectNetworkAutomatic(_arg036);
                    return true;
                case 44:
                    int _arg037 = data.readInt();
                    data.enforceNoDataAvail();
                    boolean _result26 = isNrRestrictBy27(_arg037);
                    reply.writeNoException();
                    reply.writeBoolean(_result26);
                    return true;
                case 45:
                    int _arg038 = data.readInt();
                    data.enforceNoDataAvail();
                    boolean _result27 = isSIMAuthFail(_arg038);
                    reply.writeNoException();
                    reply.writeBoolean(_result27);
                    return true;
                case 46:
                    boolean _result28 = isAnySTCredentialDisable();
                    reply.writeNoException();
                    reply.writeBoolean(_result28);
                    return true;
                case 47:
                    String[] _result29 = getOverseaFailedApps();
                    reply.writeNoException();
                    reply.writeStringArray(_result29);
                    return true;
                case 48:
                    int _arg039 = data.readInt();
                    data.enforceNoDataAvail();
                    int _result30 = getNotAuthStateFromPreference(_arg039);
                    reply.writeNoException();
                    reply.writeInt(_result30);
                    return true;
                case 49:
                    int _arg040 = data.readInt();
                    int _arg119 = data.readInt();
                    data.enforceNoDataAvail();
                    boolean _result31 = getRegStateFromPreference(_arg040, _arg119);
                    reply.writeNoException();
                    reply.writeBoolean(_result31);
                    return true;
                case 50:
                    int _arg041 = data.readInt();
                    data.enforceNoDataAvail();
                    List<CellInfo> _result32 = getCellInfoList(_arg041);
                    reply.writeNoException();
                    reply.writeTypedList(_result32, 1);
                    return true;
                case 51:
                    IRemoteCallback _arg042 = IRemoteCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    boolean _result33 = registerAvCallSceneCallback(_arg042);
                    reply.writeNoException();
                    reply.writeBoolean(_result33);
                    return true;
                case 52:
                    IRemoteCallback _arg043 = IRemoteCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    unregisterAvCallSceneCallback(_arg043);
                    reply.writeNoException();
                    return true;
                case 53:
                    IRemoteCallback _arg044 = IRemoteCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    boolean _result34 = registerAvCallStuckCallback(_arg044);
                    reply.writeNoException();
                    reply.writeBoolean(_result34);
                    return true;
                case 54:
                    IRemoteCallback _arg045 = IRemoteCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    unregisterAvCallStuckCallback(_arg045);
                    reply.writeNoException();
                    return true;
                case 55:
                    IVivoVideoStallCallback _arg046 = IVivoVideoStallCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    registerVivoVideoStallCallback(_arg046);
                    reply.writeNoException();
                    return true;
                case 56:
                    IVivoVideoStallCallback _arg047 = IVivoVideoStallCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    unregisterVivoVideoStallCallback(_arg047);
                    reply.writeNoException();
                    return true;
                case 57:
                    String _result35 = getVideoStallInfo();
                    reply.writeNoException();
                    reply.writeString(_result35);
                    return true;
                case 58:
                    String _result36 = getVideoRecoveryInfo();
                    reply.writeNoException();
                    reply.writeString(_result36);
                    return true;
                case 59:
                    int _arg048 = data.readInt();
                    String _arg120 = data.readString();
                    data.enforceNoDataAvail();
                    setNewGameState(_arg048, _arg120);
                    reply.writeNoException();
                    return true;
                case 60:
                    IVivoWechatScenarioCallback _arg049 = IVivoWechatScenarioCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    registerVivoWechatScenarioCallback(_arg049);
                    reply.writeNoException();
                    return true;
                case 61:
                    IVivoWechatScenarioCallback _arg050 = IVivoWechatScenarioCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    unregisterVivoWechatScenarioCallback(_arg050);
                    reply.writeNoException();
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVivoTelephony {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IVivoTelephony.DESCRIPTOR;
            }

            @Override // android.telephony.IVivoTelephony
            public ServiceState getVivoServiceStateForSubscriber(int subId, boolean renounceFineLocationAccess, boolean renounceCoarseLocationAccess, String callingPackage, String callingFeatureId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(subId);
                    _data.writeBoolean(renounceFineLocationAccess);
                    _data.writeBoolean(renounceCoarseLocationAccess);
                    _data.writeString(callingPackage);
                    _data.writeString(callingFeatureId);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    ServiceState _result = (ServiceState) _reply.readTypedObject(ServiceState.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public String getCurrentPackageName() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void registerGetDeviceIdDoneCallback(int slotId, IGetDeviceIdDoneCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(slotId);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void unregisterGetDeviceIdDoneCallback(int slotId, IGetDeviceIdDoneCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(slotId);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public int invokeOemRilRequestRaw(byte[] oemReq, byte[] oemResp) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeByteArray(oemReq);
                    _data.writeInt(oemResp.length);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    _reply.readByteArray(oemResp);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public int invokeOemRilRequestRawBySlot(int slotId, byte[] oemReq, byte[] oemResp) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(slotId);
                    _data.writeByteArray(oemReq);
                    _data.writeInt(oemResp.length);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    _reply.readByteArray(oemResp);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public String getCustomOperatorNameForEsim(int slotId, String operatorNumeric) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(slotId);
                    _data.writeString(operatorNumeric);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void notifySpeedLimitMessage(int subid, long arriveTime, boolean isOperatorNumber, String inComingNumber, String messageContext) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(subid);
                    _data.writeLong(arriveTime);
                    _data.writeBoolean(isOperatorNumber);
                    _data.writeString(inComingNumber);
                    _data.writeString(messageContext);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public int getSpeedLimitStatus(int subid) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(subid);
                    this.mRemote.transact(9, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public int getMutilNetworkCapability() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    this.mRemote.transact(10, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public int getDefDataUsableInWifi(String callingPackageName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeString(callingPackageName);
                    this.mRemote.transact(11, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public int getDsdaDualDataUsable(String callingPackageName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeString(callingPackageName);
                    this.mRemote.transact(12, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void setIsUserSubSIMSwitchOn(boolean switchState) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeBoolean(switchState);
                    this.mRemote.transact(13, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void addPackageNameToSubSIMAllowList(String packageName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeString(packageName);
                    this.mRemote.transact(14, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void addPackageNamesToSubSIMAllowList(String[] packageNames) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeStringArray(packageNames);
                    this.mRemote.transact(15, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void removePackageNameFromSubSIMAllowList(String packageName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeString(packageName);
                    this.mRemote.transact(16, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void removePackageNamesFromSubSIMAllowList(String[] packageNames) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeStringArray(packageNames);
                    this.mRemote.transact(17, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public boolean getIsUserSubSIMSwitchOn() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    this.mRemote.transact(18, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public List<String> getSubSIMAllowList() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    this.mRemote.transact(19, _data, _reply, 0);
                    _reply.readException();
                    List<String> _result = _reply.createStringArrayList();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void resetAllSubSIMSettings() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    this.mRemote.transact(20, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public int startUsingMobile(int sceneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(sceneId);
                    this.mRemote.transact(21, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void stopUsingMobile() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    this.mRemote.transact(22, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public int notifyAppInfoToSystem(String packageName, Bundle bundle) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeString(packageName);
                    _data.writeTypedObject(bundle, 0);
                    this.mRemote.transact(23, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void notifySpecialMessage(int type, int subid, long arriveTime, String inComingNumber, Bundle extraInfo) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeInt(subid);
                    _data.writeLong(arriveTime);
                    _data.writeString(inComingNumber);
                    _data.writeTypedObject(extraInfo, 0);
                    this.mRemote.transact(24, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void sendDataStoreInfo(String dataInfo) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeString(dataInfo);
                    this.mRemote.transact(25, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public int switchSatelliteState(int satelliteIndex, boolean on, boolean needSwitch) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(satelliteIndex);
                    _data.writeBoolean(on);
                    _data.writeBoolean(needSwitch);
                    this.mRemote.transact(26, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public int setSatelliteSarDsi(boolean on, int dsi) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeBoolean(on);
                    _data.writeInt(dsi);
                    this.mRemote.transact(27, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public String sendSatelliteAtCommand(String[] atComand) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeStringArray(atComand);
                    this.mRemote.transact(28, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public Bundle querySatelliteSystemInfo(int type, Bundle bundle) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeTypedObject(bundle, 0);
                    this.mRemote.transact(29, _data, _reply, 0);
                    _reply.readException();
                    Bundle _result = (Bundle) _reply.readTypedObject(Bundle.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void sendBDCommonTextMessage(String packageName, int subId, String[] receiveMobileList, String inputMsgByUser, PendingIntent sentIntent) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeString(packageName);
                    _data.writeInt(subId);
                    _data.writeStringArray(receiveMobileList);
                    _data.writeString(inputMsgByUser);
                    _data.writeTypedObject(sentIntent, 0);
                    this.mRemote.transact(30, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void sendBDPositionTextMessage(String packageName, int subId, String[] receiveMobileList, String inputMsgByUser, double longitude, double latitude, PendingIntent sentIntent) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeString(packageName);
                    _data.writeInt(subId);
                    _data.writeStringArray(receiveMobileList);
                    _data.writeString(inputMsgByUser);
                    _data.writeDouble(longitude);
                    _data.writeDouble(latitude);
                    _data.writeTypedObject(sentIntent, 0);
                    this.mRemote.transact(31, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void receiveBDTextMessage(String packageName, int subId, PendingIntent receiveIntent) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeString(packageName);
                    _data.writeInt(subId);
                    _data.writeTypedObject(receiveIntent, 0);
                    this.mRemote.transact(32, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void changedSatelliteSate(int type, Bundle bundle) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(type);
                    _data.writeTypedObject(bundle, 0);
                    this.mRemote.transact(33, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public String sendMipcReqToDmf(int phoneId, int commandId, int reservedInt, String reservedStr) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    _data.writeInt(commandId);
                    _data.writeInt(reservedInt);
                    _data.writeString(reservedStr);
                    this.mRemote.transact(34, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public String getSensorInfoWithLocation(String callingPackageName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeString(callingPackageName);
                    this.mRemote.transact(35, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public int[] getNetworkSettings(int phoneid) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(phoneid);
                    this.mRemote.transact(36, _data, _reply, 0);
                    _reply.readException();
                    int[] _result = _reply.createIntArray();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public String getKernelNetInfo(String callingPackageName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeString(callingPackageName);
                    this.mRemote.transact(37, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public int getCurrentAieScene() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    this.mRemote.transact(38, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public long[] getSleepModeTime(String callingPackageName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeString(callingPackageName);
                    this.mRemote.transact(39, _data, _reply, 0);
                    _reply.readException();
                    long[] _result = _reply.createLongArray();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public String getModemQoeResult(String callingPackageName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeString(callingPackageName);
                    this.mRemote.transact(40, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void setSimPowerStateForSlotWithCallback(int slotIndex, int state, IIntegerConsumer callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(slotIndex);
                    _data.writeInt(state);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(41, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public boolean isNetworkSelectionAuto(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(42, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void selectNetworkAutomatic(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(43, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public boolean isNrRestrictBy27(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(44, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public boolean isSIMAuthFail(int phoneId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(phoneId);
                    this.mRemote.transact(45, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public boolean isAnySTCredentialDisable() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    this.mRemote.transact(46, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public String[] getOverseaFailedApps() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    this.mRemote.transact(47, _data, _reply, 0);
                    _reply.readException();
                    String[] _result = _reply.createStringArray();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public int getNotAuthStateFromPreference(int subId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(subId);
                    this.mRemote.transact(48, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public boolean getRegStateFromPreference(int subId, int rat) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(subId);
                    _data.writeInt(rat);
                    this.mRemote.transact(49, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public List<CellInfo> getCellInfoList(int slotId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(slotId);
                    this.mRemote.transact(50, _data, _reply, 0);
                    _reply.readException();
                    List<CellInfo> _result = _reply.createTypedArrayList(CellInfo.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public boolean registerAvCallSceneCallback(IRemoteCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(51, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void unregisterAvCallSceneCallback(IRemoteCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(52, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public boolean registerAvCallStuckCallback(IRemoteCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(53, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void unregisterAvCallStuckCallback(IRemoteCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(54, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void registerVivoVideoStallCallback(IVivoVideoStallCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(55, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void unregisterVivoVideoStallCallback(IVivoVideoStallCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(56, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public String getVideoStallInfo() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    this.mRemote.transact(57, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public String getVideoRecoveryInfo() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    this.mRemote.transact(58, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void setNewGameState(int state, String packageName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeInt(state);
                    _data.writeString(packageName);
                    this.mRemote.transact(59, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void registerVivoWechatScenarioCallback(IVivoWechatScenarioCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(60, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // android.telephony.IVivoTelephony
            public void unregisterVivoWechatScenarioCallback(IVivoWechatScenarioCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoTelephony.DESCRIPTOR);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(61, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
