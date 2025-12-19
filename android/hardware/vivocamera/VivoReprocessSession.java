package android.hardware.vivocamera;

import android.hardware.camera2.TotalCaptureResult;
import android.hardware.params.VivoReprocessCaptureRequest;
import android.hardware.params.VivoReprocessCaptureResult;
import android.hardware.params.VivoReprocessConfigurationSet;
import android.os.Handler;
import android.os.RemoteException;
import android.view.Surface;
import java.util.List;

/* loaded from: classes.dex */
public abstract class VivoReprocessSession implements AutoCloseable {

    public interface ReprocessCallback {
        void onReprocessCompleted(VivoReprocessSession vivoReprocessSession, VivoReprocessCaptureRequest vivoReprocessCaptureRequest, VivoReprocessCaptureResult vivoReprocessCaptureResult);

        void onReprocessFailed(VivoReprocessSession vivoReprocessSession, VivoReprocessCaptureRequest vivoReprocessCaptureRequest);
    }

    public interface StateCallback {
        void onActive(VivoReprocessSession vivoReprocessSession);

        void onClosed(VivoReprocessSession vivoReprocessSession);

        void onConfigureFailed(VivoReprocessSession vivoReprocessSession);

        void onConfigured(VivoReprocessSession vivoReprocessSession);

        void onReady(VivoReprocessSession vivoReprocessSession);
    }

    public abstract void abortCaptures() throws RemoteException;

    @Override // java.lang.AutoCloseable
    public abstract void close() throws RemoteException;

    public abstract VivoReprocessCaptureRequest.Builder createReprocessRequestFromResult(TotalCaptureResult totalCaptureResult);

    public abstract void finalizeConfigurations() throws RemoteException;

    public abstract Surface getInputSurface(VivoReprocessConfigurationSet vivoReprocessConfigurationSet) throws RemoteException;

    public abstract int reprocess(VivoReprocessCaptureRequest.Builder builder, ReprocessCallback reprocessCallback, Handler handler) throws RemoteException;

    public abstract void updateConfigurationSet(List<VivoReprocessConfigurationSet> list) throws RemoteException;
}
