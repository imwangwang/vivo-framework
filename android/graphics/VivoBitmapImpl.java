package android.graphics;

import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VivoBitmapImpl implements IVivoBitmap {
    static final String TAG = "VivoBitmapImpl";
    private boolean inited = false;
    private int mNightModeFlag = 0;

    public VivoBitmapImpl(Bitmap bitmap) {
        if (bitmap == null) {
            VLog.i(TAG, "container is " + bitmap);
        }
    }

    public void dummy() {
    }

    public void addNightModeFlag(int flag) {
        this.mNightModeFlag |= flag;
    }

    public void removeNightModeFlag(int flag) {
        this.mNightModeFlag &= ~flag;
    }

    public int getNightModeFlag() {
        return this.mNightModeFlag;
    }
}
