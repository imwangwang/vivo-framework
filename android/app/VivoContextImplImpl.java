package android.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import com.vivo.superprocess.SpManagerApp;
import java.util.Iterator;
import java.util.LinkedList;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VivoContextImplImpl implements IVivoContextImpl {
    private static final boolean DEBUG_FOR_COST = false;
    private static final int MAX_BLOCK_LIST_SIZE = 30;
    static final String TAG = "VivoContextImplImpl";
    private static final String TAG_VIVOFIREWALL = "VivoFirewall";
    private static final long TIME_INTERVAL_BLOCKED = 200;
    private LinkedList<BlockEvent> mRecentBlockRecords = new LinkedList<>();

    public void onRegisterReceiverInternal(BroadcastReceiver receiver, int userId, IntentFilter filter, String broadcastPermission, Handler scheduler, Context context, int flags) {
        if (SpManagerApp.getInstance().needEnhanceSuperProcessFeature()) {
            filter.setRegisterAsMainThread(scheduler == null || scheduler.getLooper() == Looper.getMainLooper());
        }
    }

    public static abstract class BlockEvent {
        final long time = SystemClock.elapsedRealtime();

        public abstract boolean equals(BlockEvent blockEvent);

        public abstract String toString();

        BlockEvent() {
        }
    }

    public static final class BlockProviderEvent extends BlockEvent {
        String authority;

        public BlockProviderEvent(String authority) {
            this.authority = authority;
        }

        @Override // android.app.VivoContextImplImpl.BlockEvent
        public boolean equals(BlockEvent o) {
            if (o instanceof BlockProviderEvent) {
                BlockProviderEvent event = (BlockProviderEvent) o;
                if (!TextUtils.isEmpty(this.authority) && this.authority.equals(event.authority)) {
                    return true;
                }
                return false;
            }
            return false;
        }

        @Override // android.app.VivoContextImplImpl.BlockEvent
        public String toString() {
            return "{BlockProviderEvent:time[+" + this.time + "],authority[" + this.authority + "]}";
        }
    }

    public static final class BlockServiceEvent extends BlockEvent {
        Intent intent;

        public BlockServiceEvent(Intent intent) {
            if (intent != null) {
                this.intent = intent.cloneFilter();
            }
        }

        @Override // android.app.VivoContextImplImpl.BlockEvent
        public boolean equals(BlockEvent o) {
            if (o instanceof BlockServiceEvent) {
                BlockServiceEvent event = (BlockServiceEvent) o;
                if (this.intent != null && this.intent.filterEquals(event.intent)) {
                    return true;
                }
                return false;
            }
            return false;
        }

        @Override // android.app.VivoContextImplImpl.BlockEvent
        public String toString() {
            return "{BlockServiceEvent:time[+" + this.time + "],intent[" + this.intent + "]}";
        }
    }

    private static void verifyEventRecords(LinkedList<BlockEvent> recordsList) {
        if (recordsList == null) {
            return;
        }
        long nowTime = SystemClock.elapsedRealtime();
        while (recordsList.size() > 0) {
            if (nowTime - recordsList.getLast().time > TIME_INTERVAL_BLOCKED || recordsList.size() > 30) {
                recordsList.removeLast();
            } else {
                return;
            }
        }
    }

    public static boolean checkAllRecords(LinkedList<BlockEvent> recordsList, BlockEvent event) {
        if (recordsList == null || event == null) {
            return false;
        }
        long nowTime = SystemClock.elapsedRealtime();
        synchronized (recordsList) {
            verifyEventRecords(recordsList);
            Iterator<BlockEvent> iterator = recordsList.iterator();
            while (iterator.hasNext()) {
                if (event.equals(iterator.next())) {
                    checkTime(nowTime, " checkAllRecords true." + event.toString());
                    return true;
                }
            }
            checkTime(nowTime, "checkAllRecords false." + event.toString());
            return false;
        }
    }

    public static void addEventRecord(LinkedList<BlockEvent> recordsList, BlockEvent event) {
        if (recordsList == null || event == null) {
            return;
        }
        long nowTime = SystemClock.elapsedRealtime();
        synchronized (recordsList) {
            verifyEventRecords(recordsList);
            recordsList.add(event);
        }
        checkTime(nowTime, "addEventRecord: " + event);
    }

    private static void checkTime(long startTime, String where) {
        long now = SystemClock.elapsedRealtime();
        if (now - startTime > 50) {
            VSlog.w(TAG_VIVOFIREWALL, "Slow operation: " + (now - startTime) + "ms so far, now at " + where);
        }
    }

    public boolean isVivoFirewallBlocked(Intent service, ActivityThread thread, int flag) {
        BlockServiceEvent event = new BlockServiceEvent(service);
        if ((ActivityThread.mVivoActivityThread.getBringupContinuousSwitch() & flag) != 0 && checkAllRecords(this.mRecentBlockRecords, event)) {
            VSlog.w(TAG_VIVOFIREWALL, "Failed to start service " + service);
            return true;
        }
        return false;
    }

    public void recordVivoFirewallEvent(Intent service, ActivityThread thread, int flag) {
        if ((ActivityThread.mVivoActivityThread.getBringupContinuousSwitch() & flag) != 0) {
            BlockServiceEvent event = new BlockServiceEvent(service);
            addEventRecord(this.mRecentBlockRecords, event);
        }
    }
}
