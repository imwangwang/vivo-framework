package android.app;

import android.app.ApplicationErrorReport;
import android.os.Parcel;
import com.vivo.superprocess.SpManagerApp;
import java.util.Arrays;

/* loaded from: classes.dex */
public class VivoCrashInfoImpl implements IVivoCrashInfo {
    private static final int MAX_ADDITIONAL_INFO_LENGTH = 1024;
    private ApplicationErrorReport.CrashInfo mBase;
    private final boolean needReportAdditionalInfo = SpManagerApp.getInstance().needEnhanceSuperProcessFeature();

    public VivoCrashInfoImpl(ApplicationErrorReport.CrashInfo crashInfo) {
        this.mBase = crashInfo;
    }

    public void readAdditionalInfo(Parcel in) {
        try {
            int N = in.readInt();
            if (isAllowedLength(N)) {
                this.mBase.fullStackTrace = new String[N];
                in.readString16Array(this.mBase.fullStackTrace);
            }
        } catch (Exception e) {
            this.mBase.fullStackTrace = null;
        }
        try {
            int N2 = in.readInt();
            if (isAllowedLength(N2)) {
                this.mBase.rootCauseStackTrace = new String[N2];
                in.readString16Array(this.mBase.rootCauseStackTrace);
            }
        } catch (Exception e2) {
            this.mBase.rootCauseStackTrace = null;
        }
    }

    public void writeAdditionalInfo(Parcel dest, int flags) {
        if (!this.needReportAdditionalInfo) {
            dest.writeInt(0);
            dest.writeInt(0);
            return;
        }
        try {
            int N = this.mBase.fullStackTrace == null ? 0 : this.mBase.fullStackTrace.length;
            dest.writeInt(N);
            if (isAllowedLength(N)) {
                dest.writeString16Array(this.mBase.fullStackTrace);
            }
        } catch (Exception e) {
        }
        try {
            int N2 = this.mBase.rootCauseStackTrace != null ? this.mBase.rootCauseStackTrace.length : 0;
            dest.writeInt(N2);
            if (isAllowedLength(N2)) {
                dest.writeString16Array(this.mBase.rootCauseStackTrace);
            }
        } catch (Exception e2) {
        }
    }

    public void initAdditionInfo(Throwable tr) {
        if (this.needReportAdditionalInfo) {
            this.mBase.fullStackTrace = toClassNameArray(tr.getStackTrace(), 1024);
            this.mBase.rootCauseStackTrace = toClassNameArray(tr.getStackTrace(), 1024);
        }
    }

    public void retrieveRootCause(Throwable cause) {
        if (this.needReportAdditionalInfo) {
            this.mBase.rootCauseStackTrace = toClassNameArray(cause.getStackTrace(), 1024);
            this.mBase.fullStackTrace = (String[]) concat(this.mBase.fullStackTrace, this.mBase.rootCauseStackTrace, 1024);
        }
    }

    private static <T> T[] concat(T[] tArr, T[] tArr2, int i) {
        if (tArr2 == null || tArr2.length <= 0) {
            return tArr;
        }
        int iMin = Math.min(i - (tArr != null ? tArr.length : 0), tArr2.length);
        if (iMin <= 0) {
            return tArr;
        }
        if (tArr == null) {
            return (T[]) Arrays.copyOf(tArr2, iMin);
        }
        T[] tArr3 = (T[]) Arrays.copyOf(tArr, tArr.length + iMin);
        System.arraycopy(tArr2, 0, tArr3, tArr.length, iMin);
        return tArr3;
    }

    private static String[] toClassNameArray(StackTraceElement[] stackTrace, int maxLength) {
        if (stackTrace == null) {
            return null;
        }
        int N = Math.min(stackTrace.length, maxLength);
        String[] result = new String[N];
        for (int i = 0; i < N; i++) {
            result[i] = stackTrace[i].getClassName();
        }
        return result;
    }

    private static boolean isAllowedLength(int length) {
        return length > 0 && length <= 1024;
    }
}
