package android.app;

import android.content.BroadcastReceiver;
import android.content.Intent;
import android.view.InputEventReceiver;
import vivo.util.CastLog;

/* loaded from: classes.dex */
public class VivoArgsImpl implements IVivoArgsSuffix {
    private String mString = null;
    private String mAction = null;

    public void getAction(Intent intent) {
        if (intent != null) {
            this.mAction = intent.getAction();
        }
    }

    public String toString(String argsName, BroadcastReceiver receiver) {
        if (this.mString == null) {
            this.mString = argsName + "{intent=" + this.mAction + ", receiver=" + receiver + "}";
        }
        return this.mString;
    }

    public void updateLogStatusIfNeed(Intent intent) {
        if ("android.vivo.bbklog.action.CHANGED".equals(intent.getAction())) {
            boolean vivoDebugEnabled = "on".equals(intent.getStringExtra("adblog_status"));
            InputEventReceiver.DEBUG_VIVO_CTRL = vivoDebugEnabled;
            CastLog.updateCastConfig();
        }
    }
}
