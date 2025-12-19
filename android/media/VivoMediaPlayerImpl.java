package android.media;

import android.app.ActivityThread;
import android.content.Context;
import android.os.SystemProperties;
import android.os.UserHandle;
import android.os.UserManager;
import com.vivo.common.utils.VLog;
import java.io.FileDescriptor;
import java.io.IOException;
import vivo.util.CloneUserUtils;

/* loaded from: classes.dex */
public class VivoMediaPlayerImpl implements IVivoMediaPlayer {
    static final String TAG = "VivoMediaPlayerImpl";
    private UserManager mUserManager;
    private boolean mZenModeFlag = false;
    MediaPlayer orimp;

    public VivoMediaPlayerImpl(MediaPlayer mp) {
        this.orimp = null;
        if (mp == null) {
            VLog.i(TAG, "container is " + mp);
        } else {
            this.orimp = mp;
        }
    }

    public void dummy() {
    }

    public void setDataSourceEx(FileDescriptor fd, long offset, long length) throws IOException {
        this.mZenModeFlag = false;
        Context mContext = ActivityThread.currentApplication();
        new AudioFeatures(mContext, (String) null, (Object) null);
    }

    public void resetEx() {
        this.mZenModeFlag = false;
    }

    public boolean isInVivoZenMode() {
        return this.mZenModeFlag;
    }

    public boolean start() {
        int currentUserId = SystemProperties.getInt("persist.sys.currentuser", 0);
        VLog.d(TAG, " myUserId is " + UserHandle.myUserId() + " current userid " + currentUserId);
        boolean isQQRunning = false;
        Context mContext = ActivityThread.currentApplication();
        if (mContext != null && mContext.getOpPackageName() != null && mContext.getOpPackageName().contains("com.tencent.mobileqq")) {
            isQQRunning = true;
        }
        this.mUserManager = UserManager.get(mContext);
        if (isQQRunning && currentUserId != UserHandle.myUserId()) {
            if (currentUserId != 0 || this.mUserManager == null || !this.mUserManager.isDoubleAppUserExist() || !CloneUserUtils.isCloneUserId(UserHandle.myUserId())) {
                VLog.d(TAG, "multiuser case, plyabck is called by backgroud user, will not playback sound");
                return false;
            }
            return true;
        }
        return true;
    }
}
