package android.content.res;

import android.app.ActivityManagerNative;
import android.app.IActivityManager;
import android.os.Binder;
import android.os.Parcel;
import android.os.RemoteException;
import com.vivo.fingerprint.FingerprintConstants;

/* loaded from: classes.dex */
public class VivoConfigurationImpl implements Comparable, IVivoConfiguration {
    protected static final boolean mSupportGlobalTheme = true;
    public int themeId;
    public long themeParameter;

    public static boolean updateThemeConfiguration(IVivoConfiguration vivoConfiguration) {
        IActivityManager am = ActivityManagerNative.getDefault();
        if (am != null) {
            long token = Binder.clearCallingIdentity();
            try {
                Configuration config = am.getConfiguration();
                config.setVivoConfiguration(vivoConfiguration);
                am.updateConfiguration(config);
                Binder.restoreCallingIdentity(token);
                return true;
            } catch (RemoteException e) {
                Binder.restoreCallingIdentity(token);
                return false;
            } catch (Throwable th) {
                Binder.restoreCallingIdentity(token);
                throw th;
            }
        }
        return true;
    }

    public boolean isSupportGlobalTheme() {
        return true;
    }

    @Override // java.lang.Comparable
    public int compareTo(Object obj) {
        return compareTo((IVivoConfiguration) obj);
    }

    public int compareTo(IVivoConfiguration vivoConfiguration) {
        if (this.themeId != vivoConfiguration.getThemeId() || this.themeParameter != vivoConfiguration.getThemeParameter()) {
            return 1;
        }
        return 0;
    }

    public int diff(IVivoConfiguration vivoConfiguration) {
        int i = 0;
        if (vivoConfiguration.getThemeId() != 0 && this.themeId != vivoConfiguration.getThemeId()) {
            i = 67108864;
        }
        if (vivoConfiguration.getThemeParameter() != 0 && this.themeParameter != vivoConfiguration.getThemeParameter()) {
            return i | FingerprintConstants.FINGERPRINT_TYPE_NO_PROMPT;
        }
        return i;
    }

    public int hashCode() {
        return this.themeId;
    }

    public void readFromParcel(Parcel parcel) {
        this.themeId = parcel.readInt();
    }

    public void readFromParcelThemeParameter(Parcel parcel) {
        this.themeParameter = parcel.readLong();
    }

    public void setTo(IVivoConfiguration vivoConfiguration) {
        this.themeId = vivoConfiguration.getThemeId();
        this.themeParameter = vivoConfiguration.getThemeParameter();
    }

    public int getThemeId() {
        return this.themeId;
    }

    public long getThemeParameter() {
        return this.themeParameter;
    }

    public void setThemeId(int themeId) {
        this.themeId = themeId;
    }

    public void setThemeParameter(long themeParameter) {
        this.themeParameter = themeParameter;
    }

    public void setToDefaults() {
        this.themeId = 0;
        this.themeParameter = 0L;
    }

    public String toString() {
        return " themeId=" + this.themeId + " themeParameter=" + this.themeParameter;
    }

    public int updateFrom(IVivoConfiguration vivoConfiguration) {
        int i = 0;
        if (vivoConfiguration.getThemeId() != 0 && this.themeId != vivoConfiguration.getThemeId()) {
            i = 67108864;
            this.themeId = vivoConfiguration.getThemeId();
        }
        if (vivoConfiguration.getThemeParameter() != 0 && this.themeParameter != vivoConfiguration.getThemeParameter()) {
            int i2 = i | FingerprintConstants.FINGERPRINT_TYPE_NO_PROMPT;
            this.themeParameter = vivoConfiguration.getThemeParameter();
            return i2;
        }
        return i;
    }

    public void updateTheme(long l) {
        this.themeId++;
    }

    public void writeToParcel(Parcel parcel, int flags) {
        parcel.writeInt(this.themeId);
    }

    public void writeToParcelThemeParameter(Parcel parcel, int flags) {
        parcel.writeLong(this.themeParameter);
    }

    public static boolean needNewResources(int configChanges) {
        if ((67108864 & configChanges) != 0) {
            return true;
        }
        return false;
    }
}
