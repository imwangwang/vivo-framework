package vivo.app.clipboard;

import android.os.Bundle;
import android.os.RemoteException;
import android.widget.TextView;
import com.vivo.common.utils.VLog;
import vivo.app.clipboard.VTouchLiveTextManager;

/* loaded from: classes.dex */
public class VTouchLiveTextListener implements VTouchLiveTextManager.LiveTextServiceListener {
    private static final String TAG = "VTouchLiveTextListener";
    private TextView mTextView;
    private VTouchLiveTextManager mTouchLiveTextManager;

    public VTouchLiveTextListener(VTouchLiveTextManager touchLiveTextManager, TextView textView) {
        this.mTextView = textView;
        this.mTouchLiveTextManager = touchLiveTextManager;
    }

    @Override // vivo.app.clipboard.VTouchLiveTextManager.LiveTextServiceListener
    public void onServiceConnected() throws RemoteException {
        VLog.d(TAG, "VTouchListTextManager onServiceConnected");
        this.mTouchLiveTextManager.startInput();
    }

    @Override // vivo.app.clipboard.VTouchLiveTextManager.LiveTextServiceListener
    public void onServiceDisconnected() {
        VLog.d(TAG, "VTouchListTextManager onServiceDisconnected");
    }

    @Override // vivo.app.clipboard.VTouchLiveTextManager.LiveTextServiceListener
    public void onActionResult(int action, int resultCode, Bundle data) {
        VLog.d(TAG, "VTouchListTextManager onActionResult action:" + action + " resultCode:" + resultCode + " data: " + data);
    }
}
