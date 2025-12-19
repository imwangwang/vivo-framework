package android.hardware.vivocamera.impl;

import android.hardware.IVivoReprocessSessionCallbacks;
import android.hardware.IVivoReprocessSessionUser;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.TotalCaptureResult;
import android.hardware.params.VivoReprocessCaptureRequest;
import android.hardware.params.VivoReprocessCaptureResult;
import android.hardware.params.VivoReprocessConfigurationSet;
import android.hardware.params.VivoReprocessInputConfiguration;
import android.hardware.params.VivoReprocessOutputConfiguration;
import android.hardware.vivocamera.VivoReprocessSession;
import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.ArraySet;
import android.util.SparseArray;
import android.view.Surface;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
public class VivoReprocessSessionImpl extends VivoReprocessSession implements IBinder.DeathRecipient {
    private static final boolean DEBUG = false;
    public static final CaptureRequest.Key<Long> SENSOR_TIMESTAMP = new CaptureRequest.Key<>("android.sensor.timestamp", Long.TYPE);
    private static final String TAG = "VivoReprocessSessionImpl";
    private final String mCameraId;
    private IVivoReprocessSessionUser mRemoteDevice;
    private int mLastestRequestId = -1;
    private final VivoReprocessSessionCallbacks mCallbacks = new VivoReprocessSessionCallbacks();
    private final SparseArray<ReprocessCallbackHolder> mCallbackHoldersMap = new SparseArray<>();
    final Object mInterfaceLock = new Object();
    private final SparseArray<VivoReprocessOutputConfiguration> mConfiguredOutputs = new SparseArray<>();
    private final SparseArray<VivoReprocessInputConfiguration> mConfiguredInputs = new SparseArray<>();
    private int mCurrentSurfaceGroupId = -1;

    final class ReprocessCallbackHolder {
        private final Handler mHandler;
        private final VivoReprocessSession.ReprocessCallback mListener;
        private final List<VivoReprocessCaptureRequest> mRequestList;

        ReprocessCallbackHolder(VivoReprocessSession.ReprocessCallback listener, List<VivoReprocessCaptureRequest> requestList, Handler handler) {
            if (listener == null || handler == null) {
                throw new UnsupportedOperationException("Must have a valid handler and a valid callback");
            }
            this.mHandler = handler;
            this.mRequestList = new ArrayList(requestList);
            this.mListener = listener;
        }

        public VivoReprocessSession.ReprocessCallback getCallback() {
            return this.mListener;
        }

        public VivoReprocessCaptureRequest getRequest() {
            return this.mRequestList.get(0);
        }

        public Handler getHandler() {
            return this.mHandler;
        }

        public int getRequestId() {
            return this.mRequestList.get(0).getRequestId();
        }

        public int getRequestCount() {
            return this.mRequestList.size();
        }
    }

    public VivoReprocessSessionImpl(String cameraId, VivoReprocessSession.StateCallback stateCallback) {
        this.mCameraId = cameraId;
        VLog.i(TAG, "VivoReprocessSessionImpl constructed, cameraID: " + this.mCameraId);
    }

    public IVivoReprocessSessionCallbacks getCallbacks() {
        return this.mCallbacks;
    }

    public void setRemoteDevice(IVivoReprocessSessionUser remoteDevice) {
        synchronized (this.mInterfaceLock) {
            this.mRemoteDevice = remoteDevice;
            IBinder remoteDeviceBinder = remoteDevice.asBinder();
            if (remoteDeviceBinder != null) {
                try {
                    remoteDeviceBinder.linkToDeath(this, 0);
                } catch (RemoteException e) {
                }
            }
        }
    }

    @Override // android.hardware.vivocamera.VivoReprocessSession
    public void updateConfigurationSet(List<VivoReprocessConfigurationSet> configSet) throws RemoteException {
        if (this.mRemoteDevice == null) {
            throw new IllegalStateException("remote device should be ready before updating configurations");
        }
        synchronized (this.mInterfaceLock) {
            this.mConfiguredOutputs.clear();
            this.mConfiguredInputs.clear();
            for (VivoReprocessConfigurationSet set : configSet) {
                int i = this.mCurrentSurfaceGroupId + 1;
                this.mCurrentSurfaceGroupId = i;
                set.setSurfaceGroupId(i);
                List<VivoReprocessOutputConfiguration> outputs = set.getOutputConfigurations();
                for (VivoReprocessOutputConfiguration output : outputs) {
                    int streamId = this.mRemoteDevice.addOutputStream(output);
                    this.mConfiguredOutputs.put(streamId, output);
                }
                List<VivoReprocessInputConfiguration> inputs = set.getInputConfigurations();
                for (VivoReprocessInputConfiguration input : inputs) {
                    int streamId2 = this.mRemoteDevice.addInputStream(input);
                    this.mConfiguredInputs.put(streamId2, input);
                }
                if (set.getReprocessConfigParam() != null) {
                    this.mRemoteDevice.addConfigReprocessParam(Integer.parseInt(set.getPhysicalCameraId()), this.mCurrentSurfaceGroupId, set.getReprocessConfigParam());
                }
            }
        }
    }

    @Override // android.hardware.vivocamera.VivoReprocessSession
    public void finalizeConfigurations() throws RemoteException {
        VLog.i(TAG, "vivoReprocesssession configure E");
        if (this.mRemoteDevice == null) {
            throw new IllegalStateException("remote device should be ready before finalizing configurations");
        }
        if (this.mConfiguredOutputs.size() == 0 || this.mConfiguredInputs.size() == 0) {
            throw new IllegalStateException("null configurations before end configuring");
        }
        synchronized (this.mInterfaceLock) {
            this.mRemoteDevice.endConfigure();
            int nsize = this.mConfiguredInputs.size();
            for (int i = 0; i < nsize; i++) {
                VivoReprocessInputConfiguration inputConfig = this.mConfiguredInputs.valueAt(i);
                Surface inputSurface = this.mRemoteDevice.getInputSurface(inputConfig.getSurfaceGroupId());
                inputConfig.setSurface(inputSurface);
                VLog.i(TAG, inputConfig.toString());
            }
            int nsize2 = this.mConfiguredOutputs.size();
            for (int i2 = 0; i2 < nsize2; i2++) {
                VivoReprocessOutputConfiguration outputConfig = this.mConfiguredOutputs.valueAt(i2);
                VLog.i(TAG, outputConfig.toString());
            }
        }
        VLog.i(TAG, "vivoReprocesssession configure E");
    }

    @Override // android.hardware.vivocamera.VivoReprocessSession
    public int reprocess(VivoReprocessCaptureRequest.Builder requestBuilder, VivoReprocessSession.ReprocessCallback listener, Handler handler) throws RemoteException {
        int requestId;
        VLog.i(TAG, "vivoReprocesssession reprocess E");
        synchronized (this.mInterfaceLock) {
            int i = this.mLastestRequestId + 1;
            this.mLastestRequestId = i;
            requestBuilder.setRequestId(i);
            ArraySet<Surface> surfaces = requestBuilder.getTargets();
            int[] streamIds = new int[surfaces.size()];
            int i2 = 0;
            Iterator<Surface> it = surfaces.iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                Surface s = it.next();
                boolean found = false;
                int j = 0;
                while (true) {
                    if (j >= this.mConfiguredOutputs.size()) {
                        break;
                    }
                    int id = this.mConfiguredOutputs.keyAt(j);
                    VivoReprocessOutputConfiguration outConfig = this.mConfiguredOutputs.valueAt(j);
                    if (outConfig.getSurface() != s) {
                        j++;
                    } else {
                        streamIds[i2] = id;
                        i2++;
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    int j2 = 0;
                    while (true) {
                        if (j2 >= this.mConfiguredInputs.size()) {
                            break;
                        }
                        int id2 = this.mConfiguredInputs.keyAt(j2);
                        VivoReprocessInputConfiguration inConfig = this.mConfiguredInputs.valueAt(j2);
                        if (inConfig.getSurface() != s) {
                            j2++;
                        } else {
                            streamIds[i2] = id2;
                            i2++;
                            found = true;
                            break;
                        }
                    }
                }
                if (!found) {
                    VLog.e(TAG, "Submit a request with un-configured surface@" + s.toString());
                    break;
                }
            }
            requestBuilder.setConvertedStreamIds(streamIds);
            VivoReprocessCaptureRequest request = requestBuilder.build();
            List<VivoReprocessCaptureRequest> requestList = new ArrayList<>();
            requestList.add(request);
            VivoReprocessCaptureRequest[] requestArray = (VivoReprocessCaptureRequest[]) requestList.toArray(new VivoReprocessCaptureRequest[requestList.size()]);
            this.mRemoteDevice.submitRequestList(requestArray);
            this.mCallbackHoldersMap.put(request.getRequestId(), new ReprocessCallbackHolder(listener, requestList, handler));
            VLog.i(TAG, "vivoReprocesssession reprocess X");
            requestId = request.getRequestId();
        }
        return requestId;
    }

    @Override // android.hardware.vivocamera.VivoReprocessSession
    public void abortCaptures() throws RemoteException {
        synchronized (this.mInterfaceLock) {
            VLog.i(TAG, "vivoReprocesssession abortCaptures E, cameraID: " + this.mCameraId);
            if (this.mRemoteDevice != null) {
                this.mRemoteDevice.flush();
            }
            VLog.i(TAG, "vivoReprocesssession abortCaptures X, cameraID: " + this.mCameraId);
        }
    }

    @Override // android.hardware.vivocamera.VivoReprocessSession
    public Surface getInputSurface(VivoReprocessConfigurationSet configSet) throws RemoteException {
        Surface ret;
        synchronized (this.mInterfaceLock) {
            ret = null;
            for (int i = 0; i < this.mConfiguredInputs.size(); i++) {
                this.mConfiguredInputs.keyAt(i);
                VivoReprocessInputConfiguration inConfig = this.mConfiguredInputs.valueAt(i);
                if (inConfig.getSurfaceGroupId() == configSet.getSurfaceGroupId()) {
                    ret = inConfig.getSurface();
                    VLog.i(TAG, "getInputSurface of " + inConfig.toString());
                }
            }
            if (ret == null) {
                VLog.e(TAG, "cannot find the input surface of surfaceGroupId " + configSet.getSurfaceGroupId());
            }
        }
        return ret;
    }

    @Override // android.hardware.vivocamera.VivoReprocessSession
    public VivoReprocessCaptureRequest.Builder createReprocessRequestFromResult(TotalCaptureResult inputResult) {
        VivoReprocessCaptureRequest.Builder builder;
        synchronized (this.mInterfaceLock) {
            builder = new VivoReprocessCaptureRequest.Builder(inputResult.getNativeCopy());
        }
        return builder;
    }

    @Override // android.hardware.vivocamera.VivoReprocessSession, java.lang.AutoCloseable
    public void close() throws RemoteException {
        synchronized (this.mInterfaceLock) {
            VLog.i(TAG, "vivoReprocesssession close E, cameraID: " + this.mCameraId);
            if (this.mRemoteDevice != null) {
                this.mRemoteDevice.close();
                IBinder remoteDeviceBinder = this.mRemoteDevice.asBinder();
                if (remoteDeviceBinder != null) {
                    remoteDeviceBinder.unlinkToDeath(this, 0);
                }
            }
            this.mRemoteDevice = null;
            VLog.i(TAG, "vivoReprocesssession close X, cameraID " + this.mCameraId);
        }
    }

    public final class VivoReprocessSessionCallbacks extends IVivoReprocessSessionCallbacks.Stub {
        public VivoReprocessSessionCallbacks() {
        }

        @Override // android.hardware.IVivoReprocessSessionCallbacks.Stub, android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.hardware.IVivoReprocessSessionCallbacks
        public void onReprocessError(int errorCode, int requestId) {
            synchronized (VivoReprocessSessionImpl.this.mInterfaceLock) {
                if (VivoReprocessSessionImpl.this.mRemoteDevice == null) {
                    return;
                }
                switch (errorCode) {
                    case -1:
                        break;
                    case 0:
                        break;
                    case 1:
                        VivoReprocessSessionImpl.this.onReprocessErrorLocked(errorCode, requestId);
                        break;
                    default:
                        VLog.e(VivoReprocessSessionImpl.TAG, "Unknown error from reprocess session: " + errorCode);
                        break;
                }
            }
        }

        @Override // android.hardware.IVivoReprocessSessionCallbacks
        public void onResultReceived(VivoReprocessCaptureResult[] resultList) {
            synchronized (VivoReprocessSessionImpl.this.mInterfaceLock) {
                VivoReprocessSessionImpl.this.onReprocessSuccessLocked(resultList);
            }
        }
    }

    @Override // android.os.IBinder.DeathRecipient
    public void binderDied() {
        VLog.w(TAG, "Reprocess Session of " + this.mCameraId + " died unexpectedly");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onReprocessErrorLocked(int errorCode, int requestId) {
        final ReprocessCallbackHolder holder = this.mCallbackHoldersMap.get(requestId);
        if (holder == null) {
            VLog.e(TAG, "ReprocessCallbackHolder has been removed before error callback, errorCode: " + errorCode + ", requestId: " + requestId);
            return;
        }
        if (this.mRemoteDevice == null) {
            VLog.e(TAG, "camera has already closed before error callback, errorCode: " + errorCode + ", requestId: " + requestId);
            return;
        }
        final VivoReprocessCaptureRequest request = holder.getRequest();
        Runnable failureDispatch = new Runnable() { // from class: android.hardware.vivocamera.impl.VivoReprocessSessionImpl.1
            @Override // java.lang.Runnable
            public void run() {
                holder.getCallback().onReprocessFailed(VivoReprocessSessionImpl.this, request);
            }
        };
        long ident = Binder.clearCallingIdentity();
        try {
            holder.getHandler().post(failureDispatch);
            Binder.restoreCallingIdentity(ident);
            this.mCallbackHoldersMap.remove(requestId);
            VLog.e(TAG, "ReprocessCallback error callback, requestID : " + requestId);
        } catch (Throwable th) {
            Binder.restoreCallingIdentity(ident);
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onReprocessSuccessLocked(VivoReprocessCaptureResult[] resultList) {
        if (this.mRemoteDevice == null) {
            return;
        }
        for (final VivoReprocessCaptureResult result : resultList) {
            int requestId = result.getRequestId();
            final ReprocessCallbackHolder holder = this.mCallbackHoldersMap.get(requestId);
            if (holder != null) {
                final VivoReprocessCaptureRequest request = holder.getRequest();
                result.setVivoReprocessCaptureRequest(request);
                Runnable resultDispatch = new Runnable() { // from class: android.hardware.vivocamera.impl.VivoReprocessSessionImpl.2
                    @Override // java.lang.Runnable
                    public void run() {
                        holder.getCallback().onReprocessCompleted(VivoReprocessSessionImpl.this, request, result);
                    }
                };
                long ident = Binder.clearCallingIdentity();
                try {
                    holder.getHandler().post(resultDispatch);
                    Binder.restoreCallingIdentity(ident);
                    this.mCallbackHoldersMap.remove(requestId);
                } catch (Throwable th) {
                    Binder.restoreCallingIdentity(ident);
                    throw th;
                }
            }
        }
    }
}
