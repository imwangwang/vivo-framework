package android.content.res;

import android.os.Parcel;

/* loaded from: classes.dex */
public class VivoNightModeConfigurationImpl implements Comparable, IVivoNightModeConfiguration {
    private static final int NIGHT_MODE_LEVEL_DEFAULT = 0;
    private static final int NIGHT_MODE_LEVEL_MAX = 99;
    private static final int NIGHT_MODE_LEVEL_MIN = 0;
    private static final int NIGHT_MODE_LEVEL_UNINIT = -1;
    protected static final boolean mSupportNightMode = true;
    public int nightModeLevel = -1;

    public boolean isSupportNightMode() {
        return true;
    }

    @Override // java.lang.Comparable
    public int compareTo(Object obj) {
        return compareTo((IVivoNightModeConfiguration) obj);
    }

    public int compareTo(IVivoNightModeConfiguration configuration) {
        if (this.nightModeLevel != configuration.getNightModeLevel()) {
            return 1;
        }
        return 0;
    }

    public int diff(IVivoNightModeConfiguration configuration) {
        int config_level = configuration.getNightModeLevel();
        if (config_level < 0 || config_level > 99 || this.nightModeLevel == config_level) {
            return 0;
        }
        return 134217728;
    }

    public int hashCode() {
        return this.nightModeLevel;
    }

    public void readFromParcel(Parcel parcel) {
        this.nightModeLevel = parcel.readInt();
    }

    public void setTo(IVivoNightModeConfiguration configuration) {
        this.nightModeLevel = configuration.getNightModeLevel();
    }

    public void setToDefaults() {
        this.nightModeLevel = -1;
    }

    public String toString() {
        return " nightModeLevel = " + this.nightModeLevel;
    }

    public int updateFrom(IVivoNightModeConfiguration configuration) {
        int config_level = configuration.getNightModeLevel();
        if (config_level < 0 || config_level > 99 || this.nightModeLevel == config_level) {
            return 0;
        }
        this.nightModeLevel = config_level;
        return 134217728;
    }

    public void writeToParcel(Parcel parcel, int flags) {
        parcel.writeInt(this.nightModeLevel);
    }

    public boolean needNewResources(int configChanges) {
        if ((134217728 & configChanges) != 0) {
            return true;
        }
        return false;
    }

    public void setNightModeLevel(int level) {
        this.nightModeLevel = level;
    }

    public int getNightModeLevel() {
        return this.nightModeLevel;
    }
}
