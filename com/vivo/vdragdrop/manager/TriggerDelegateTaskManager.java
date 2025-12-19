package com.vivo.vdragdrop.manager;

import android.content.Context;
import com.vivo.vdragdrop.DragClientProxy;
import com.vivo.vdragdrop.ext.GlobalDragDropExt;
import com.vivo.vdragdrop.util.HeavyWorkerThread;
import com.vivo.vdragdrop.util.SystemUtils;

/* loaded from: classes.dex */
public class TriggerDelegateTaskManager {
    private static final String TAG = "TriggerDelegateTaskManager";
    private boolean isSupport;

    public interface TriggerResult {
        public static final int RESULT_SUPPORT = 1;
        public static final int RESULT_UN_SUPPORT = -1;

        void callback(int i);
    }

    private TriggerDelegateTaskManager() {
        this.isSupport = false;
    }

    public static TriggerDelegateTaskManager getInstance() {
        return Holder.INSTANCE;
    }

    private static class Holder {
        private static final TriggerDelegateTaskManager INSTANCE = new TriggerDelegateTaskManager();

        private Holder() {
        }
    }

    public void enqueueTriggerTask(final TriggerResult triggerResult, final Context application, final int eventCopy) {
        HeavyWorkerThread.getInstance().runThread(new Runnable() { // from class: com.vivo.vdragdrop.manager.TriggerDelegateTaskManager.1
            @Override // java.lang.Runnable
            public void run() {
                if (eventCopy == 0) {
                    if (SystemUtils.isAtMips(application) || SystemUtils.isSystemApp(application) || SystemUtils.isSubUser(application) || DragClientProxy.getInstance().isOutScreenXFlip()) {
                        TriggerDelegateTaskManager.this.isSupport = false;
                    } else {
                        TriggerDelegateTaskManager.this.isSupport = GlobalDragDropExt.getInstance().isDragDropSupport(application);
                    }
                }
                triggerResult.callback(TriggerDelegateTaskManager.this.isSupport ? 1 : -1);
            }
        });
    }
}
