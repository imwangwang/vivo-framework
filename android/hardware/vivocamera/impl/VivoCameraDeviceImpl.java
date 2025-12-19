package android.hardware.vivocamera.impl;

import android.hardware.IVivoCameraDeviceCallbacks;
import android.hardware.IVivoCameraDeviceUser;
import android.hardware.VIFResult;
import android.hardware.vivocamera.IVivoCameraDeviceCb;
import android.hardware.vivocamera.VivoCameraDevice;
import android.os.IBinder;
import android.os.ParcelFileDescriptor;
import android.os.RemoteException;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VivoCameraDeviceImpl extends VivoCameraDevice implements IBinder.DeathRecipient {
    private static final int LINK_DEATH_FLAG = 0;
    private static final String TAG = "VivoCameraDeviceImpl";
    private final IVivoCameraDeviceCb mDeviceCallback;
    private IVivoCameraDeviceUserWrapper mRemoteDevice;
    final Object mInterfaceLock = new Object();
    private final VivoCameraDeviceCallbacks mCallbacks = new VivoCameraDeviceCallbacks();

    public VivoCameraDeviceImpl(IVivoCameraDeviceCb callback) {
        this.mDeviceCallback = callback;
    }

    public VivoCameraDeviceCallbacks getCallbacks() {
        return this.mCallbacks;
    }

    public void setRemoteDevice(IVivoCameraDeviceUser remoteDevice) throws RemoteException {
        synchronized (this.mInterfaceLock) {
            this.mRemoteDevice = new IVivoCameraDeviceUserWrapper(remoteDevice);
            IBinder remoteDeviceBinder = remoteDevice.asBinder();
            if (remoteDeviceBinder != null) {
                remoteDeviceBinder.linkToDeath(this, 0);
            }
        }
    }

    @Override // android.hardware.vivocamera.VivoCameraDevice
    public void initialize() {
        VLog.i(TAG, "initialize");
        synchronized (this.mInterfaceLock) {
            if (this.mRemoteDevice != null) {
                this.mRemoteDevice.initialize();
            } else {
                VLog.e(TAG, "DeviceImpl initialize mRemoteDevice is null");
            }
        }
    }

    @Override // android.hardware.vivocamera.VivoCameraDevice, java.lang.AutoCloseable
    public void close() {
        VLog.i(TAG, "close");
        synchronized (this.mInterfaceLock) {
            if (this.mRemoteDevice != null) {
                this.mRemoteDevice.disconnect();
                this.mRemoteDevice.unlinkToDeath(this, 0);
            }
            this.mRemoteDevice = null;
        }
    }

    @Override // android.hardware.vivocamera.VivoCameraDevice
    public void Get3ADebugInfo(ParcelFileDescriptor imagefd, int index) {
        synchronized (this.mInterfaceLock) {
            if (this.mRemoteDevice != null) {
                this.mRemoteDevice.Get3ADebugInfo(imagefd, index);
            } else {
                VLog.e(TAG, "DeviceImpl Get3ADebugInfo mRemoteDevice is null");
            }
        }
    }

    @Override // android.hardware.vivocamera.VivoCameraDevice
    public int GetCurrent3AInfoSize() {
        synchronized (this.mInterfaceLock) {
            if (this.mRemoteDevice != null) {
                return this.mRemoteDevice.GetCurrent3AInfoSize();
            }
            VLog.e(TAG, "DeviceImpl GetCurrent3AInfoSize mRemoteDevice is null");
            return 0;
        }
    }

    @Override // android.hardware.vivocamera.VivoCameraDevice
    public void GetConfigInfo(ParcelFileDescriptor imagefd, String file_path) {
        synchronized (this.mInterfaceLock) {
            if (this.mRemoteDevice != null) {
                this.mRemoteDevice.GetConfigInfo(imagefd, file_path);
            } else {
                VLog.e(TAG, "DeviceImpl GetConfigInfo mRemoteDevice is null");
            }
        }
    }

    @Override // android.hardware.vivocamera.VivoCameraDevice
    public int GetConfigInfoSize(String file_path) {
        synchronized (this.mInterfaceLock) {
            if (this.mRemoteDevice != null) {
                return this.mRemoteDevice.GetConfigInfoSize(file_path);
            }
            VLog.e(TAG, "DeviceImpl GetConfigInfoSize mRemoteDevice is null");
            return 0;
        }
    }

    public class VivoCameraDeviceCallbacks extends IVivoCameraDeviceCallbacks.Stub {
        public VivoCameraDeviceCallbacks() {
        }

        @Override // android.hardware.IVivoCameraDeviceCallbacks.Stub, android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.hardware.IVivoCameraDeviceCallbacks
        public void onDeviceUpdate(int status) {
            VLog.i(VivoCameraDeviceImpl.TAG, "onDeviceUpdate status : " + status);
            synchronized (VivoCameraDeviceImpl.this.mInterfaceLock) {
                if (VivoCameraDeviceImpl.this.mRemoteDevice == null) {
                    VLog.e(VivoCameraDeviceImpl.TAG, "onDeviceUpdate error, device is null");
                } else {
                    if (VivoCameraDeviceImpl.this.mDeviceCallback != null) {
                        VivoCameraDeviceImpl.this.mDeviceCallback.onDeviceUpdate(status);
                    }
                }
            }
        }

        @Override // android.hardware.IVivoCameraDeviceCallbacks
        public void onVIFInfoUpdate(long requestId, int size, int type) {
            VLog.i(VivoCameraDeviceImpl.TAG, "onVIFInfoUpdate requestId : " + requestId);
            synchronized (VivoCameraDeviceImpl.this.mInterfaceLock) {
                if (VivoCameraDeviceImpl.this.mRemoteDevice == null) {
                    VLog.e(VivoCameraDeviceImpl.TAG, "onVIFInfoUpdate error, device is null");
                } else {
                    if (VivoCameraDeviceImpl.this.mDeviceCallback != null) {
                        VivoCameraDeviceImpl.this.mDeviceCallback.onVIFInfoUpdate(requestId, size, type);
                    }
                }
            }
        }

        @Override // android.hardware.IVivoCameraDeviceCallbacks
        public void onVOPCaptureDone(int imgReaderId, long vivoRequestId, int frameNumber, int status, int jpegSize) {
            VLog.i(VivoCameraDeviceImpl.TAG, "onVOPCaptureDone imgReaderId: " + imgReaderId + ", requestId " + vivoRequestId);
            synchronized (VivoCameraDeviceImpl.this.mInterfaceLock) {
                if (VivoCameraDeviceImpl.this.mRemoteDevice == null) {
                    VLog.e(VivoCameraDeviceImpl.TAG, "onVOPCaptureDone error, device is null");
                } else {
                    if (VivoCameraDeviceImpl.this.mDeviceCallback != null) {
                        VivoCameraDeviceImpl.this.mDeviceCallback.onVOPCaptureDone(imgReaderId, vivoRequestId, frameNumber, status, jpegSize);
                    }
                }
            }
        }

        @Override // android.hardware.IVivoCameraDeviceCallbacks
        public void onVivoNotifyCallback(int type, int sub_type) {
            VLog.i(VivoCameraDeviceImpl.TAG, "onVivoNotifyCallback type: " + type + ", sub_type " + sub_type);
            synchronized (VivoCameraDeviceImpl.this.mInterfaceLock) {
                if (VivoCameraDeviceImpl.this.mRemoteDevice == null) {
                    VLog.e(VivoCameraDeviceImpl.TAG, "onVivoNotifyCallback error, device is null");
                } else {
                    if (VivoCameraDeviceImpl.this.mDeviceCallback != null) {
                        VivoCameraDeviceImpl.this.mDeviceCallback.onVivoNotifyCallback(type, sub_type);
                    }
                }
            }
        }

        @Override // android.hardware.IVivoCameraDeviceCallbacks
        public void onBufferCallback(long captureId, ParcelFileDescriptor imagefd, int size, int width, int height, int stride, int scanlines, int format) {
            VLog.d(VivoCameraDeviceImpl.TAG, "[VIFCapture] onBufferCallback E");
            synchronized (VivoCameraDeviceImpl.this.mInterfaceLock) {
                if (VivoCameraDeviceImpl.this.mRemoteDevice == null) {
                    VLog.e(VivoCameraDeviceImpl.TAG, "onBufferCallback error, device is null");
                } else {
                    if (VivoCameraDeviceImpl.this.mDeviceCallback != null) {
                        VivoCameraDeviceImpl.this.mDeviceCallback.onBufferCallback(captureId, imagefd, size, width, height, stride, scanlines, format);
                    }
                }
            }
        }

        @Override // android.hardware.IVivoCameraDeviceCallbacks
        public void onVIFPartialResultCallback(VIFResult vifResult) {
            VLog.d(VivoCameraDeviceImpl.TAG, "[VIFCapture] onVIFPartialResultCallback E");
            synchronized (VivoCameraDeviceImpl.this.mInterfaceLock) {
                if (VivoCameraDeviceImpl.this.mRemoteDevice == null) {
                    VLog.e(VivoCameraDeviceImpl.TAG, "onVIFPartialResultCallback error, device is null");
                } else {
                    if (VivoCameraDeviceImpl.this.mDeviceCallback != null) {
                        VivoCameraDeviceImpl.this.mDeviceCallback.onVIFPartialResultCallback(vifResult);
                    }
                }
            }
        }

        @Override // android.hardware.IVivoCameraDeviceCallbacks
        public void onVIFResultCallback(VIFResult vifResult) {
            VLog.d(VivoCameraDeviceImpl.TAG, "[VIFCapture] onVIFResultCallback E");
            synchronized (VivoCameraDeviceImpl.this.mInterfaceLock) {
                if (VivoCameraDeviceImpl.this.mRemoteDevice == null) {
                    VLog.e(VivoCameraDeviceImpl.TAG, "onVIFResultCallback error, device is null");
                } else {
                    if (VivoCameraDeviceImpl.this.mDeviceCallback != null) {
                        VivoCameraDeviceImpl.this.mDeviceCallback.onVIFResultCallback(vifResult);
                    }
                }
            }
        }

        @Override // android.hardware.IVivoCameraDeviceCallbacks
        public void onCaptureFrameDone(long captureId) {
            VLog.d(VivoCameraDeviceImpl.TAG, "[VIFCapture] onCaptureFrameDone E");
            synchronized (VivoCameraDeviceImpl.this.mInterfaceLock) {
                if (VivoCameraDeviceImpl.this.mRemoteDevice == null) {
                    VLog.e(VivoCameraDeviceImpl.TAG, "onCaptureFrameDone error, device is null");
                } else {
                    if (VivoCameraDeviceImpl.this.mDeviceCallback != null) {
                        VivoCameraDeviceImpl.this.mDeviceCallback.onCaptureFrameDone(captureId);
                    }
                }
            }
        }
    }

    @Override // android.os.IBinder.DeathRecipient
    public void binderDied() {
        VLog.e(TAG, "binderDied");
        synchronized (this.mInterfaceLock) {
            if (this.mRemoteDevice == null) {
                VLog.e(TAG, "binderDied error, device is null");
            } else {
                if (this.mDeviceCallback != null) {
                    this.mDeviceCallback.onError(1);
                }
            }
        }
    }
}
