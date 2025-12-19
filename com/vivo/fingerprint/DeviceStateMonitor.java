package com.vivo.fingerprint;

import android.content.Context;
import android.hardware.devicestate.DeviceState;
import android.hardware.devicestate.DeviceStateManager;
import com.vivo.fingerprint.DeviceStateMonitor;
import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;

/* loaded from: classes.dex */
public class DeviceStateMonitor {
    private static final int DEVICE_EXPAND = 1;
    private static final int DEVICE_FOLD = 0;
    private static final int DEVICE_STAND = 105;
    private static final int DEVICE_VERTICAL = 106;
    private static final int SMALL_DISPLAY_LOCK = 103;
    private static final int STATE_DOUBLE = 100;
    private static final int STATE_REAR_SELFIE = 101;
    private static final int STATE_STAY_REAR_SELFIE = 102;
    private static final int STAY_SMALL_DISPLAY_LOCK = 104;
    private static final String TAG = "DeviceStateMonitor";
    private static volatile DeviceStateMonitor sInstance;
    private static final int[] DEFAULT_FOLD = {0, 101, 102, 103, 104, 105, 106};
    private static final int[] DEFAULT_EXPAND = {1, 100};
    private int mDeviceState = 1;
    private final CopyOnWriteArrayList<IDeviceStateListener> mDeviceListeners = new CopyOnWriteArrayList<>();

    public interface IDeviceStateListener {
        void onStateChanged(int i);
    }

    public static DeviceStateMonitor getInstance(Context context) {
        DeviceStateMonitor device = sInstance;
        if (device == null) {
            synchronized (DeviceStateMonitor.class) {
                device = sInstance;
                if (device == null) {
                    DeviceStateMonitor deviceStateMonitor = new DeviceStateMonitor(context);
                    device = deviceStateMonitor;
                    sInstance = deviceStateMonitor;
                }
            }
        }
        return device;
    }

    private DeviceStateMonitor(Context context) {
    }

    public void registerDeviceStateListener(IDeviceStateListener listener) {
        if (findListener(listener) == null) {
            this.mDeviceListeners.add(listener);
            listener.onStateChanged(this.mDeviceState);
        }
    }

    public void unregisterDeviceStateListener(IDeviceStateListener listener) {
        if (findListener(listener) != null) {
            this.mDeviceListeners.remove(listener);
        }
    }

    public void onDeviceStateChanged(int deviceState) {
        Slog.i(TAG, "onDeviceStateChanged " + this.mDeviceState + " change to " + deviceState);
        boolean deviceChanged = false;
        if (arrayContains(DEFAULT_FOLD, deviceState) && arrayContains(DEFAULT_EXPAND, this.mDeviceState)) {
            deviceChanged = true;
        }
        if (arrayContains(DEFAULT_EXPAND, deviceState) && arrayContains(DEFAULT_FOLD, this.mDeviceState)) {
            deviceChanged = true;
        }
        if (deviceChanged) {
            this.mDeviceState = deviceState;
            this.mDeviceListeners.forEach(new Consumer() { // from class: com.vivo.fingerprint.DeviceStateMonitor$$ExternalSyntheticLambda0
                @Override // java.util.function.Consumer
                public final void accept(Object obj) {
                    this.f$0.m692x29acf09a((DeviceStateMonitor.IDeviceStateListener) obj);
                }
            });
        }
    }

    /* renamed from: lambda$onDeviceStateChanged$0$com-vivo-fingerprint-DeviceStateMonitor, reason: not valid java name */
    /* synthetic */ void m692x29acf09a(IDeviceStateListener o) {
        o.onStateChanged(this.mDeviceState);
    }

    public boolean isDeviceExpand() {
        return arrayContains(DEFAULT_EXPAND, this.mDeviceState);
    }

    public boolean isDeviceFold() {
        return arrayContains(DEFAULT_FOLD, this.mDeviceState);
    }

    public static boolean isDeviceFold(final int deviceState) {
        return IntStream.of(DEFAULT_FOLD).anyMatch(new IntPredicate() { // from class: com.vivo.fingerprint.DeviceStateMonitor$$ExternalSyntheticLambda1
            @Override // java.util.function.IntPredicate
            public final boolean test(int i) {
                return DeviceStateMonitor.lambda$isDeviceFold$1(deviceState, i);
            }
        });
    }

    static /* synthetic */ boolean lambda$isDeviceFold$1(int deviceState, int d) {
        return d == deviceState;
    }

    private boolean arrayContains(int[] deviceArray, final int deviceState) {
        return IntStream.of(deviceArray).anyMatch(new IntPredicate() { // from class: com.vivo.fingerprint.DeviceStateMonitor$$ExternalSyntheticLambda2
            @Override // java.util.function.IntPredicate
            public final boolean test(int i) {
                return DeviceStateMonitor.lambda$arrayContains$2(deviceState, i);
            }
        });
    }

    static /* synthetic */ boolean lambda$arrayContains$2(int deviceState, int d) {
        return d == deviceState;
    }

    private IDeviceStateListener findListener(IDeviceStateListener listener) {
        Iterator<IDeviceStateListener> it = this.mDeviceListeners.iterator();
        while (it.hasNext()) {
            IDeviceStateListener dsl = it.next();
            if (dsl == listener) {
                return dsl;
            }
        }
        return null;
    }

    public static class MyDeviceStateCallback implements DeviceStateManager.DeviceStateCallback {
        public void onDeviceStateChanged(int newState) {
        }

        public void onDeviceStateChanged(DeviceState state) {
            onDeviceStateChanged(state.getIdentifier());
        }
    }
}
