package android.app;

/* loaded from: classes.dex */
public class VivoAppBindDataImpl implements IVivoAppBindData {
    static final String TAG = "VivoAppBindDataImpl";
    private int mANRMonitorEnabledLevel = 0;
    public int mBringupContinuousSwitch = 0;

    public void setBringupContinuousSwitch(int value) {
        this.mBringupContinuousSwitch = value;
    }

    public int getBringupContinuousSwitch() {
        return this.mBringupContinuousSwitch;
    }

    public int getANRMonitorEnabledLevel() {
        return this.mANRMonitorEnabledLevel;
    }

    public void setANRMonitorEnabledLevel(int enabledLevel) {
        this.mANRMonitorEnabledLevel = enabledLevel;
    }
}
