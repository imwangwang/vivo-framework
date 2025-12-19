package android.view;

import android.os.Parcel;
import android.view.WindowManager;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VivoLayoutParamsImpl implements IVivoLayoutParams {
    static final String TAG = "VivoLayoutParamsImpl";
    private WindowManager.LayoutParams mLayoutParams;

    public VivoLayoutParamsImpl(WindowManager.LayoutParams layoutParams) {
        if (layoutParams == null) {
            VLog.i(TAG, "container is " + layoutParams);
        }
        this.mLayoutParams = layoutParams;
    }

    public void dummy() {
    }

    public void writeToParcel(Parcel out, int parcelableFlags) {
        out.writeBoolean(this.mLayoutParams.bindToApp);
        out.writeString(this.mLayoutParams.bindPackageName);
        out.writeBoolean(this.mLayoutParams.showStatusOnFlipDisplay);
        out.writeInt(this.mLayoutParams.flipStatusBarMode);
        out.writeInt(this.mLayoutParams.foldTaskBarMode);
        out.writeBoolean(this.mLayoutParams.receiveGamepadKey);
        out.writeInt(this.mLayoutParams.vivoFLags);
        out.writeInt(this.mLayoutParams.statusbarColor);
        out.writeInt(this.mLayoutParams.statusbarVisible);
        out.writeInt(this.mLayoutParams.statusbarIconColor);
        out.writeInt(this.mLayoutParams.traditonToast);
        out.writeInt(this.mLayoutParams.homeIndicatorState);
        out.writeInt(this.mLayoutParams.topCoverColor);
        out.writeInt(this.mLayoutParams.bottomCoverColor);
        out.writeInt(this.mLayoutParams.topCoverEnable);
        out.writeInt(this.mLayoutParams.bottomCoverEnable);
        out.writeInt(this.mLayoutParams.keepFullScreen);
        out.writeInt(this.mLayoutParams.internalFlag);
        out.writeBoolean(this.mLayoutParams.decorFitsSystemWindows);
        out.writeBoolean(this.mLayoutParams.forcedNavigationBarColor);
        out.writeInt(this.mLayoutParams.navigationBarColor);
        out.writeBoolean(this.mLayoutParams.showChinBar);
        out.writeInt(this.mLayoutParams.nightMode);
        out.writeBoolean(this.mLayoutParams.fixImeAnimForPad);
        out.writeBoolean(this.mLayoutParams.keepScreenOnAfterFold);
    }

    public void readFromParcel(Parcel in) {
        this.mLayoutParams.bindToApp = in.readBoolean();
        this.mLayoutParams.bindPackageName = in.readString();
        this.mLayoutParams.showStatusOnFlipDisplay = in.readBoolean();
        this.mLayoutParams.flipStatusBarMode = in.readInt();
        this.mLayoutParams.foldTaskBarMode = in.readInt();
        this.mLayoutParams.receiveGamepadKey = in.readBoolean();
        this.mLayoutParams.vivoFLags = in.readInt();
        this.mLayoutParams.statusbarColor = in.readInt();
        this.mLayoutParams.statusbarVisible = in.readInt();
        this.mLayoutParams.statusbarIconColor = in.readInt();
        this.mLayoutParams.traditonToast = in.readInt();
        this.mLayoutParams.homeIndicatorState = in.readInt();
        this.mLayoutParams.topCoverColor = in.readInt();
        this.mLayoutParams.bottomCoverColor = in.readInt();
        this.mLayoutParams.topCoverEnable = in.readInt();
        this.mLayoutParams.bottomCoverEnable = in.readInt();
        this.mLayoutParams.keepFullScreen = in.readInt();
        this.mLayoutParams.internalFlag = in.readInt();
        this.mLayoutParams.decorFitsSystemWindows = in.readBoolean();
        this.mLayoutParams.forcedNavigationBarColor = in.readBoolean();
        this.mLayoutParams.navigationBarColor = in.readInt();
        this.mLayoutParams.showChinBar = in.readBoolean();
        this.mLayoutParams.nightMode = in.readInt();
        this.mLayoutParams.fixImeAnimForPad = in.readBoolean();
        this.mLayoutParams.keepScreenOnAfterFold = in.readBoolean();
    }

    public int copyFrom(WindowManager.LayoutParams o) {
        int changes = 0;
        if (this.mLayoutParams.bindToApp != o.bindToApp) {
            this.mLayoutParams.bindToApp = o.bindToApp;
        }
        if (this.mLayoutParams.bindPackageName != o.bindPackageName) {
            this.mLayoutParams.bindPackageName = o.bindPackageName;
        }
        if (this.mLayoutParams.showStatusOnFlipDisplay != o.showStatusOnFlipDisplay) {
            this.mLayoutParams.showStatusOnFlipDisplay = o.showStatusOnFlipDisplay;
        }
        if (this.mLayoutParams.flipStatusBarMode != o.flipStatusBarMode) {
            this.mLayoutParams.flipStatusBarMode = o.flipStatusBarMode;
        }
        if (this.mLayoutParams.foldTaskBarMode != o.foldTaskBarMode) {
            this.mLayoutParams.foldTaskBarMode = o.foldTaskBarMode;
        }
        if (this.mLayoutParams.receiveGamepadKey != o.receiveGamepadKey) {
            this.mLayoutParams.receiveGamepadKey = o.receiveGamepadKey;
        }
        if (this.mLayoutParams.vivoFLags != o.vivoFLags) {
            this.mLayoutParams.vivoFLags = o.vivoFLags;
        }
        if (this.mLayoutParams.statusbarColor != o.statusbarColor) {
            this.mLayoutParams.statusbarColor = o.statusbarColor;
        }
        if (this.mLayoutParams.statusbarVisible != o.statusbarVisible) {
            this.mLayoutParams.statusbarVisible = o.statusbarVisible;
        }
        if (this.mLayoutParams.statusbarIconColor != o.statusbarIconColor) {
            this.mLayoutParams.statusbarIconColor = o.statusbarIconColor;
        }
        if (this.mLayoutParams.traditonToast != o.traditonToast) {
            this.mLayoutParams.traditonToast = o.traditonToast;
        }
        if (this.mLayoutParams.homeIndicatorState != o.homeIndicatorState) {
            this.mLayoutParams.homeIndicatorState = o.homeIndicatorState;
            changes = 0 | 134217728;
        }
        if (this.mLayoutParams.topCoverColor != o.topCoverColor) {
            this.mLayoutParams.topCoverColor = o.topCoverColor;
        }
        if (this.mLayoutParams.bottomCoverColor != o.bottomCoverColor) {
            this.mLayoutParams.bottomCoverColor = o.bottomCoverColor;
        }
        if (this.mLayoutParams.topCoverEnable != o.topCoverEnable) {
            this.mLayoutParams.topCoverEnable = o.topCoverEnable;
        }
        if (this.mLayoutParams.bottomCoverEnable != o.bottomCoverEnable) {
            this.mLayoutParams.bottomCoverEnable = o.bottomCoverEnable;
        }
        if (this.mLayoutParams.keepFullScreen != o.keepFullScreen) {
            this.mLayoutParams.keepFullScreen = o.keepFullScreen;
        }
        if (this.mLayoutParams.internalFlag != o.internalFlag) {
            this.mLayoutParams.internalFlag = o.internalFlag;
        }
        if (this.mLayoutParams.decorFitsSystemWindows != o.decorFitsSystemWindows) {
            this.mLayoutParams.decorFitsSystemWindows = o.decorFitsSystemWindows;
        }
        if (this.mLayoutParams.forcedNavigationBarColor != o.forcedNavigationBarColor) {
            this.mLayoutParams.forcedNavigationBarColor = o.forcedNavigationBarColor;
        }
        if (this.mLayoutParams.navigationBarColor != o.navigationBarColor) {
            this.mLayoutParams.navigationBarColor = o.navigationBarColor;
        }
        if (this.mLayoutParams.showChinBar != o.showChinBar) {
            this.mLayoutParams.showChinBar = o.showChinBar;
        }
        if (this.mLayoutParams.nightMode != o.nightMode) {
            this.mLayoutParams.nightMode = o.nightMode;
        }
        if (this.mLayoutParams.fixImeAnimForPad != o.fixImeAnimForPad) {
            this.mLayoutParams.fixImeAnimForPad = o.fixImeAnimForPad;
        }
        if (this.mLayoutParams.keepScreenOnAfterFold != o.keepScreenOnAfterFold) {
            this.mLayoutParams.keepScreenOnAfterFold = o.keepScreenOnAfterFold;
        }
        return changes;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder(256);
        if (this.mLayoutParams.bindToApp) {
            sb.append(" bindToApp=" + this.mLayoutParams.bindToApp);
            if (this.mLayoutParams.bindPackageName != null) {
                sb.append(" bindPackageName=" + this.mLayoutParams.bindPackageName);
            }
        }
        if (this.mLayoutParams.showStatusOnFlipDisplay) {
            sb.append(" showStatusOnFlipDisplay=" + this.mLayoutParams.showStatusOnFlipDisplay);
        }
        if (this.mLayoutParams.flipStatusBarMode != 0) {
            sb.append(" flipStatusBarMode=" + this.mLayoutParams.flipStatusBarMode);
        }
        if (this.mLayoutParams.foldTaskBarMode != 0) {
            sb.append(" foldTaskBarMode=" + this.mLayoutParams.foldTaskBarMode);
        }
        sb.append(" homeIndicatorState=").append(this.mLayoutParams.homeIndicatorState);
        sb.append(" keepFullScreen=").append(this.mLayoutParams.keepFullScreen);
        sb.append(" internalFlag=0x");
        sb.append(Integer.toHexString(this.mLayoutParams.internalFlag));
        sb.append(" decorFitsSystemWindows=").append(this.mLayoutParams.decorFitsSystemWindows);
        sb.append(" forcedNavigationBarColor=").append(this.mLayoutParams.forcedNavigationBarColor);
        sb.append(" navigationBarColor=").append(this.mLayoutParams.navigationBarColor);
        sb.append(" showChinBar=").append(this.mLayoutParams.showChinBar);
        sb.append(" vivoFlags:0x").append(Integer.toHexString(this.mLayoutParams.vivoFLags));
        if (this.mLayoutParams.fixImeAnimForPad) {
            sb.append(" fixImeAnimForPad=").append(this.mLayoutParams.fixImeAnimForPad);
        }
        sb.append(" keepScreenOnAfterFold=").append(this.mLayoutParams.keepScreenOnAfterFold);
        return sb.toString();
    }
}
