package com.vivo.aod;

import android.app.ActivityThread;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import com.vivo.aod.EventListener;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/* loaded from: classes.dex */
final class ListenerManager {
    private static final String TAG = "AOD#ListenerManager";
    private static ListenerClient sClient = null;

    ListenerManager() {
    }

    static int registerListener(EventListener proxy) {
        int i;
        if (proxy == null) {
            return 0;
        }
        synchronized (ListenerManager.class) {
            if (sClient == null) {
                sClient = new ListenerClient();
                sClient.binder = proxy.create(sClient.distributor);
                try {
                    sClient.resultCode = AodManager.getService().registerListener(sClient.binder);
                } catch (RemoteException e) {
                    Log.e(TAG, e.toString());
                }
                sClient.register(proxy);
                Log.i(TAG, String.format("registerListener %s, total count=%d, calling process=%s", proxy.getClass().getSimpleName(), Integer.valueOf(sClient.size()), ActivityThread.currentProcessName()));
                i = sClient.resultCode;
            } else {
                sClient.register(proxy);
                Log.i(TAG, String.format("registerListener %s, total count=%d, calling process=%s", proxy.getClass().getSimpleName(), Integer.valueOf(sClient.size()), ActivityThread.currentProcessName()));
                i = sClient.resultCode;
            }
        }
        return i;
    }

    /* JADX WARN: Removed duplicated region for block: B:13:0x0053 A[Catch: all -> 0x0055, DONT_GENERATE, TryCatch #0 {, blocks: (B:4:0x0003, B:6:0x0007, B:8:0x003a, B:12:0x0050, B:11:0x0047, B:13:0x0053), top: B:18:0x0003, inners: #1 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    static void unregisterListener(com.vivo.aod.EventListener r6) {
        /*
            java.lang.Class<com.vivo.aod.ListenerManager> r0 = com.vivo.aod.ListenerManager.class
            monitor-enter(r0)
            com.vivo.aod.ListenerManager$ListenerClient r1 = com.vivo.aod.ListenerManager.sClient     // Catch: java.lang.Throwable -> L55
            if (r1 == 0) goto L53
            com.vivo.aod.ListenerManager$ListenerClient r1 = com.vivo.aod.ListenerManager.sClient     // Catch: java.lang.Throwable -> L55
            r1.unregister(r6)     // Catch: java.lang.Throwable -> L55
            java.lang.String r1 = "AOD#ListenerManager"
            java.lang.String r2 = "unregisterListener %s remain count=%d, calling process=%s"
            java.lang.Class r3 = r6.getClass()     // Catch: java.lang.Throwable -> L55
            java.lang.String r3 = r3.getSimpleName()     // Catch: java.lang.Throwable -> L55
            com.vivo.aod.ListenerManager$ListenerClient r4 = com.vivo.aod.ListenerManager.sClient     // Catch: java.lang.Throwable -> L55
            int r4 = r4.size()     // Catch: java.lang.Throwable -> L55
            java.lang.Integer r4 = java.lang.Integer.valueOf(r4)     // Catch: java.lang.Throwable -> L55
            java.lang.String r5 = android.app.ActivityThread.currentProcessName()     // Catch: java.lang.Throwable -> L55
            java.lang.Object[] r3 = new java.lang.Object[]{r3, r4, r5}     // Catch: java.lang.Throwable -> L55
            java.lang.String r2 = java.lang.String.format(r2, r3)     // Catch: java.lang.Throwable -> L55
            android.util.Log.i(r1, r2)     // Catch: java.lang.Throwable -> L55
            com.vivo.aod.ListenerManager$ListenerClient r1 = com.vivo.aod.ListenerManager.sClient     // Catch: java.lang.Throwable -> L55
            boolean r1 = r1.isEmpty()     // Catch: java.lang.Throwable -> L55
            if (r1 == 0) goto L53
            com.vivo.aod.IAodManager r1 = com.vivo.aod.AodManager.getService()     // Catch: android.os.RemoteException -> L46 java.lang.Throwable -> L55
            com.vivo.aod.ListenerManager$ListenerClient r2 = com.vivo.aod.ListenerManager.sClient     // Catch: android.os.RemoteException -> L46 java.lang.Throwable -> L55
            android.os.IBinder r2 = r2.binder     // Catch: android.os.RemoteException -> L46 java.lang.Throwable -> L55
            r1.unregisterListener(r2)     // Catch: android.os.RemoteException -> L46 java.lang.Throwable -> L55
            goto L50
        L46:
            r1 = move-exception
            java.lang.String r2 = "AOD#ListenerManager"
            java.lang.String r3 = r1.toString()     // Catch: java.lang.Throwable -> L55
            android.util.Log.e(r2, r3)     // Catch: java.lang.Throwable -> L55
        L50:
            r1 = 0
            com.vivo.aod.ListenerManager.sClient = r1     // Catch: java.lang.Throwable -> L55
        L53:
            monitor-exit(r0)     // Catch: java.lang.Throwable -> L55
            return
        L55:
            r1 = move-exception
            monitor-exit(r0)     // Catch: java.lang.Throwable -> L55
            throw r1
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.aod.ListenerManager.unregisterListener(com.vivo.aod.EventListener):void");
    }

    static class ListenerClient {
        IBinder binder;
        int resultCode;
        final List<EventListener> proxyList = new ArrayList();
        final EventListener.Distributor distributor = new EventListener.Distributor() { // from class: com.vivo.aod.ListenerManager$ListenerClient$$ExternalSyntheticLambda1
            @Override // com.vivo.aod.EventListener.Distributor
            public final void broadcast(Object[] objArr) {
                this.f$0.broadcast(objArr);
            }
        };

        ListenerClient() {
        }

        void register(EventListener client) {
            synchronized (this.proxyList) {
                this.proxyList.add(client);
            }
        }

        void unregister(EventListener client) {
            synchronized (this.proxyList) {
                this.proxyList.remove(client);
            }
        }

        boolean isEmpty() {
            return this.proxyList.isEmpty();
        }

        int size() {
            return this.proxyList.size();
        }

        void broadcast(final Object... args) {
            synchronized (this.proxyList) {
                this.proxyList.forEach(new Consumer() { // from class: com.vivo.aod.ListenerManager$ListenerClient$$ExternalSyntheticLambda0
                    @Override // java.util.function.Consumer
                    public final void accept(Object obj) {
                        ((EventListener) obj).onReceive(args);
                    }
                });
            }
        }
    }
}
