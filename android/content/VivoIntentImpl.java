package android.content;

/* loaded from: classes.dex */
public class VivoIntentImpl implements IVivoIntent {
    static final String TAG = "VivoIntentImpl";
    private boolean mForceStart;
    private boolean mIsVivoWidget;
    private boolean mVivoOrdered = false;
    private int mTargetUserId = -10000;
    private int mLaunchScene = 0;
    private String mIntentFrom = null;

    public void setIsVivoWidget(boolean isVivoWidget) {
        this.mIsVivoWidget = isVivoWidget;
    }

    public boolean getIsVivoWidget() {
        return this.mIsVivoWidget;
    }

    public boolean isVivoOrdered() {
        return this.mVivoOrdered;
    }

    public void setVivoOrdered(boolean vivoOrdered) {
        this.mVivoOrdered = vivoOrdered;
    }

    public boolean getIsForceStart() {
        return this.mForceStart;
    }

    public void setForceStart(boolean forceStart) {
        this.mForceStart = forceStart;
    }

    public int getTargetUserId() {
        return this.mTargetUserId;
    }

    public void setTargetUserId(int userId) {
        this.mTargetUserId = userId;
    }

    public int getLaunchScene() {
        return this.mLaunchScene;
    }

    public void setLaunchScene(int scence) {
        this.mLaunchScene = scence;
    }

    public String getIntentFrom() {
        return this.mIntentFrom;
    }

    public void setIntentFrom(String intentFrom) {
        this.mIntentFrom = intentFrom;
    }
}
