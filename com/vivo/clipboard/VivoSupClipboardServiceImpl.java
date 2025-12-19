package com.vivo.clipboard;

import android.content.Context;
import android.os.IBinder;
import android.os.SystemProperties;
import vivo.app.clipboard.IVivoSupClipboardService;

/* loaded from: classes.dex */
public class VivoSupClipboardServiceImpl implements IVivoSupClipboardService {
    public IBinder getVivoSupClipboardService(Context context) {
        return new VivoSupClipboardImpl(context);
    }

    public void registerBbkLogReceiver(Context context) {
        if (context != null) {
            VivoClipboardDebugConfig.updateDebugConfig("yes".equals(SystemProperties.get("persist.sys.log.ctrl", "no")));
            VivoClipboardDebugConfig.registerBbkLogReceiver(context);
        }
    }

    public void unregisterBbkLogReceiver(Context context) {
        if (context != null) {
            VivoClipboardDebugConfig.unregisterBbkLogReceiver(context);
        }
    }
}
