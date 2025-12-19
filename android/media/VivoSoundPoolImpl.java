package android.media;

import android.app.ActivityThread;
import android.app.IActivityManager;
import android.content.Context;
import android.multidisplay.MultiDisplayManager;

/* loaded from: classes.dex */
public class VivoSoundPoolImpl implements IVivoSoundPool {
    private static final String TAG = "VivoSoundPoolImpl";
    private IActivityManager mAm;
    private Context mContext = ActivityThread.currentApplication();
    private MultiDisplayManager mMultiDisplayManager;

    public boolean shouldBlockSoundPoolForAppShare() {
        return false;
    }
}
