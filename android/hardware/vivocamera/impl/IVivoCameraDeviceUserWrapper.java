package android.hardware.vivocamera.impl;

import android.hardware.IVivoCameraDeviceUser;
import android.os.IBinder;
import android.os.ParcelFileDescriptor;
import android.os.RemoteException;

/* loaded from: classes.dex */
public class IVivoCameraDeviceUserWrapper {
    private final IVivoCameraDeviceUser mRemoteDevice;

    public IVivoCameraDeviceUserWrapper(IVivoCameraDeviceUser remoteDevice) {
        if (remoteDevice == null) {
            throw new NullPointerException("Remote device may not be null");
        }
        this.mRemoteDevice = remoteDevice;
    }

    public void unlinkToDeath(IBinder.DeathRecipient recipient, int flags) {
        if (this.mRemoteDevice.asBinder() != null) {
            this.mRemoteDevice.asBinder().unlinkToDeath(recipient, flags);
        }
    }

    public void disconnect() {
        try {
            this.mRemoteDevice.disconnect();
        } catch (RemoteException e) {
        }
    }

    public void initialize() {
        try {
            this.mRemoteDevice.initialize();
        } catch (RemoteException e) {
        }
    }

    public void Get3ADebugInfo(ParcelFileDescriptor imagefd, int index) {
        try {
            this.mRemoteDevice.Get3ADebugInfo(imagefd, index);
        } catch (RemoteException e) {
        }
    }

    public int GetCurrent3AInfoSize() {
        try {
            return this.mRemoteDevice.GetCurrent3AInfoSize();
        } catch (RemoteException e) {
            return 0;
        }
    }

    public void GetConfigInfo(ParcelFileDescriptor imagefd, String file_path) {
        try {
            this.mRemoteDevice.GetConfigInfo(imagefd, file_path);
        } catch (RemoteException e) {
        }
    }

    public int GetConfigInfoSize(String file_path) {
        try {
            return this.mRemoteDevice.GetConfigInfoSize(file_path);
        } catch (RemoteException e) {
            return 0;
        }
    }
}
