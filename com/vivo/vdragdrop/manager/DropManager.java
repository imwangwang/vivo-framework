package com.vivo.vdragdrop.manager;

import android.content.Context;
import android.os.Bundle;
import android.os.RemoteException;
import android.view.DragEvent;
import com.vivo.vdragdrop.DropClientProxy;
import com.vivo.vdragdrop.util.Logger;

/* loaded from: classes.dex */
public class DropManager implements IDropManager {
    private static final String TAG = "DropManager";
    private DropClientProxy sDropClientProxy;

    public void initDropService(Context context, Bundle bundle, IDropSupportCallback callback) {
        Logger.d(TAG, "[initDropService] start, context is " + context + ",callback is " + callback);
        this.sDropClientProxy = DropClientProxy.getInstance();
        this.sDropClientProxy.startService(context, callback);
    }

    public void updateDropClipData(Context context, DragEvent dragEvent, Bundle bundle, IDropSupportCallback callback) {
        Logger.d(TAG, "[updateDropClipData] start, context is " + context + ", dragEvent is " + dragEvent + ",callback is " + callback);
        if (this.sDropClientProxy != null && dragEvent != null) {
            this.sDropClientProxy.requestUpdateClipData(dragEvent.getClipData(), bundle, callback);
        }
    }

    public void triggerDropShopping(Context context, DragEvent dragEvent, Bundle bundle, IDropSupportCallback callback) throws RemoteException {
        Logger.d(TAG, "[triggerDropShopping] start, context is " + context + ", dragEvent is " + dragEvent + ",callback is " + callback);
        if (this.sDropClientProxy != null && dragEvent != null) {
            this.sDropClientProxy.requestShopping(dragEvent.getClipData(), bundle, callback);
        }
    }

    public void triggerDropShare(Context context, DragEvent dragEvent, Bundle bundle, IDropSupportCallback callback) throws RemoteException {
        Logger.d(TAG, "[triggerDropShare] start, context is " + context + ", dragEvent is " + dragEvent + ",callback is " + callback);
        if (this.sDropClientProxy != null && dragEvent != null) {
            this.sDropClientProxy.requestShare(dragEvent.getClipData(), bundle, callback);
        }
    }

    public void isSupportShoppingOrShare(Context context, DragEvent dragEvent, Bundle bundle, IDropSupportCallback callback) {
        Logger.d(TAG, "[isSupportShoppingOrShare] start, context is " + context + ", dragEvent is " + dragEvent + ",callback is " + callback);
        if (this.sDropClientProxy != null && dragEvent != null) {
            this.sDropClientProxy.isSupportShoppingOrShare(dragEvent.getClipData(), bundle, callback);
        }
    }

    public void onDropUpStart(Context context, DragEvent dragEvent, Bundle bundle, IDropSupportCallback callback) {
        Logger.d(TAG, "[onDropUpStart] start, context is " + context + ", dragEvent is " + dragEvent + ",callback is " + callback);
        if (this.sDropClientProxy != null && dragEvent != null) {
            this.sDropClientProxy.requestDropUpStart(dragEvent.getClipData(), bundle, callback);
        }
    }

    public void onDragMove(Context context, DragEvent dragEvent, Bundle bundle, IDropSupportCallback callback) throws RemoteException {
        if (this.sDropClientProxy != null) {
            this.sDropClientProxy.requestOnDragMove(bundle, callback);
        }
    }

    public void onDragEnd(Context context, DragEvent dragEvent, Bundle bundle, IDropSupportCallback callback) {
        Logger.d(TAG, "[onDragEnd] start, context is " + context + ", dragEvent is " + dragEvent + ",callback is " + callback);
        if (this.sDropClientProxy != null) {
            this.sDropClientProxy.requestOnDragEnd(bundle, callback);
        }
    }

    public void registerDropAnimationCallback(IDropAnimationCallback callback) {
        Logger.d(TAG, "[registerDropAnimationCallback] start,");
        if (this.sDropClientProxy != null) {
            this.sDropClientProxy.requestOnDropAnimationResult(callback);
        }
    }

    public void unRegisterDropAnimationCallback() {
        Logger.d(TAG, "[unRegisterDropAnimationCallback] start,");
        if (this.sDropClientProxy != null) {
            this.sDropClientProxy.clearAnimationCallback();
        }
    }

    public void onDragStart(Context context, DragEvent dragEvent, Bundle bundle, IDropSupportCallback callback) {
        Logger.d(TAG, "[onDragStart] start, context is " + context + ", dragEvent is " + dragEvent + ",callback is " + callback);
        if (this.sDropClientProxy != null && dragEvent != null) {
            this.sDropClientProxy.requestDragStart(dragEvent.getClipData(), bundle, callback);
        }
    }

    private DropManager() {
    }

    public static DropManager getInstance() {
        return Holder.INSTANCE;
    }

    public static class Holder {
        private static final DropManager INSTANCE = new DropManager();
    }
}
