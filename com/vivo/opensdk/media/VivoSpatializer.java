package com.vivo.opensdk.media;

import android.content.Context;
import android.media.AudioFeatures;
import android.media.VivoCallbackUtil;
import android.util.Log;
import com.vivo.opensdk.media.VivoSpatializer;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Supplier;

/* loaded from: classes.dex */
public class VivoSpatializer {
    private static final boolean DEBUG = false;
    private static final String RSAS = "VIVO_SPATIALIZER";
    private static final String TAG = "VivoSpatializer";
    private final AudioFeatures mAudioFeatures;
    private final Context mCtx;
    private final VivoCallbackUtil.LazyListenerManager<OnSpatializerInfoUpdatedListener> mInfoListenerMgr = new VivoCallbackUtil.LazyListenerManager<>();

    public interface OnSpatializerInfoUpdatedListener {
        void onInfoUpdated(String str);
    }

    public VivoSpatializer(Context ctx) {
        this.mCtx = (Context) Objects.requireNonNull(ctx, "Context is null for VivoSpatializer");
        this.mAudioFeatures = new AudioFeatures(this.mCtx, RSAS, (Object) null);
    }

    public boolean isSupported() {
        return true;
    }

    public boolean isAvailable() {
        return true;
    }

    public boolean isHeadTrackerAvailable() {
        return true;
    }

    public void addOnSpatializerInfoUpdatedListener(Executor executor, OnSpatializerInfoUpdatedListener listener) {
        this.mInfoListenerMgr.addListener(executor, listener, "addOnSpatializerInfoUpdatedListener", new Supplier() { // from class: com.vivo.opensdk.media.VivoSpatializer$$ExternalSyntheticLambda0
            @Override // java.util.function.Supplier
            public final Object get() {
                return this.f$0.lambda$addOnSpatializerInfoUpdatedListener$0();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ VivoCallbackUtil.DispatcherStub lambda$addOnSpatializerInfoUpdatedListener$0() {
        return new AudioCallbackProxyDispatcherStub(null, RSAS);
    }

    public void removeOnSpatializerInfoUpdatedListener(OnSpatializerInfoUpdatedListener listener) {
        this.mInfoListenerMgr.removeListener(listener, "removeOnSpatializerInfoUpdatedListener");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerAudioFeatureCallback(AudioFeatures.AudioFeatureCallback remoteStub) {
        try {
            this.mAudioFeatures.registerAudioFeatureCallback(remoteStub, RSAS, (Object) null);
            Log.d(TAG, "registerAudioFeatureCallback succeeded for tag: VIVO_SPATIALIZER");
        } catch (Exception e) {
            Log.e(TAG, "registerAudioFeatureCallback, err: " + e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unregisterAudioFeatureCallback(AudioFeatures.AudioFeatureCallback remoteStub) {
        try {
            this.mAudioFeatures.unregisterAudioFeatureCallback(remoteStub, RSAS, (Object) null);
            Log.d(TAG, "unregisterAudioFeatureCallback succeeded for tag: VIVO_SPATIALIZER");
        } catch (Exception e) {
            Log.e(TAG, "unregisterAudioFeatureCallback, err: " + e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    final class AudioCallbackProxyDispatcherStub extends AudioFeatures.AudioFeatureCallback implements VivoCallbackUtil.DispatcherStub {
        public AudioCallbackProxyDispatcherStub(Executor executor, String tag) {
            super(executor, tag);
        }

        public void register(boolean register) {
            if (register) {
                VivoSpatializer.this.registerAudioFeatureCallback(this);
            } else {
                VivoSpatializer.this.unregisterAudioFeatureCallback(this);
            }
        }

        public String onCallback(final String params, Object obj) {
            VivoSpatializer.this.mInfoListenerMgr.callListeners(new VivoCallbackUtil.CallbackMethod() { // from class: com.vivo.opensdk.media.VivoSpatializer$AudioCallbackProxyDispatcherStub$$ExternalSyntheticLambda0
                public final void callbackMethod(Object obj2) {
                    ((VivoSpatializer.OnSpatializerInfoUpdatedListener) obj2).onInfoUpdated(params);
                }
            });
            return null;
        }
    }
}
