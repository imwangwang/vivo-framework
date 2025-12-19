package vivo.app.backup.utils;

import android.content.pm.ApplicationInfo;
import android.os.IBinder;
import android.os.IUserManager;
import android.os.ServiceManager;
import android.os.SystemProperties;
import android.os.UserHandle;
import android.text.TextUtils;
import android.util.FtFeature;
import android.util.Slog;
import java.lang.reflect.Method;

/* loaded from: classes.dex */
public class DoubleInstanceUtil {
    public static final int CONFIG_TYPE_ACCOUNT = 8;
    public static final int CONFIG_TYPE_ENABLED = 1;
    public static final int CONFIG_TYPE_NOTIFICATION = 4;
    public static final int CONFIG_TYPE_SHARED = 2;
    public static final String DEFAULT = "default";
    private static final String DOUBLE_INSTANCE_KEY = "persist.vivo.doubleinstance";
    public static final String FEATURE_DOUBLE_INSTANCE = "vivo.software.doubleinstance";
    public static final String FEATURE_DOUBLE_INSTANCE_ATTR_FUCTION = "is_doubleinstance_enable";
    public static final String FEATURE_DOUBLE_INSTANCE_DISABLE = "0";
    public static final String FEATURE_DOUBLE_INSTANCE_ENABLE = "1";
    public static final String MULTI_USER = "multi_user";
    private static final String TAG = "DoubleInstanceUtil";
    private static final String UNKNOWN_VALUE = "unkown";
    private static Integer sDualUserId;

    private static boolean isSupportMultiUser() {
        String doubleInstance = SystemProperties.get(DOUBLE_INSTANCE_KEY, UNKNOWN_VALUE);
        return MULTI_USER.equals(doubleInstance) && DoubleInstanceMultiUser.isDoubleAppUserExist();
    }

    private static boolean isSupportDefault() {
        String doubleInstance = SystemProperties.get(DOUBLE_INSTANCE_KEY, UNKNOWN_VALUE);
        return ("default".equals(doubleInstance) || UNKNOWN_VALUE.equals(doubleInstance)) && SmartShowContextUtil.getSmartShowContext() != null;
    }

    private static boolean isDoubleAppEnabledInDevice() {
        String solution = FtFeature.getFeatureAttribute(FEATURE_DOUBLE_INSTANCE, FEATURE_DOUBLE_INSTANCE_ATTR_FUCTION, "0");
        if ("1".equals(solution)) {
            return true;
        }
        return false;
    }

    public static boolean isSupportDoubleInstance() {
        return isSupportMultiUser() || isSupportDefault() || isDoubleAppEnabledInDevice();
    }

    public static boolean enableClone(String pkg) throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        boolean enabled = false;
        if (isSupportDefault()) {
            enabled = DoubleInstanceDefault.enableClone(pkg);
        } else if (isSupportMultiUser() || isDoubleAppEnabledInDevice()) {
            enabled = DoubleInstanceMultiUser.enableClone(pkg);
        }
        Slog.d(TAG, "enable clone for " + pkg + " reslut:" + enabled);
        return enabled;
    }

    public static boolean isCloneEnabled(String pkg) throws NoSuchMethodException, SecurityException {
        boolean enabled = false;
        if (isSupportDefault()) {
            enabled = DoubleInstanceDefault.isCloneEnabled(pkg);
        } else if (isSupportMultiUser() || isDoubleAppEnabledInDevice()) {
            enabled = DoubleInstanceMultiUser.isCloneEnabled(pkg);
        }
        Slog.d(TAG, "is the clone enabled for " + pkg + ":" + enabled);
        return enabled;
    }

    public static int getDualUserId() {
        if (sDualUserId != null && sDualUserId.intValue() != -1 && sDualUserId.intValue() != -10000) {
            return sDualUserId.intValue();
        }
        if (isSupportDefault()) {
            sDualUserId = Integer.valueOf(DoubleInstanceDefault.myUserId());
        } else if (isSupportMultiUser() || isDoubleAppEnabledInDevice()) {
            sDualUserId = Integer.valueOf(DoubleInstanceMultiUser.getDoubleAppUserId());
        } else {
            sDualUserId = -1;
        }
        return sDualUserId.intValue();
    }

    private static class DoubleInstanceDefault {
        private DoubleInstanceDefault() {
        }

        static boolean enableClone(String pkg) throws NoSuchMethodException, ClassNotFoundException, SecurityException {
            int id;
            if (SmartShowContextUtil.getSmartShowContext() == null || (id = myUserId()) == -1) {
                return false;
            }
            boolean result = SmartShowContextUtil.saveConfig(pkg, id, 1, true);
            return SmartShowContextUtil.saveConfig(pkg, id, 8, true) & result & SmartShowContextUtil.saveConfig(pkg, id, 2, true) & SmartShowContextUtil.saveConfig(pkg, id, 4, true);
        }

        static boolean isCloneEnabled(String pkg) throws NoSuchMethodException, SecurityException {
            int id = myUserId();
            if (id == -1) {
                return false;
            }
            return SmartShowContextUtil.isDualInstanceEnabled(pkg, id, 1);
        }

        static String getCloneDataPath(String pkg) throws NoSuchMethodException, SecurityException {
            ApplicationInfo ai;
            String cloneDataPath = String.format("/data/data/%s/.1", pkg);
            int userId = myUserId();
            if (userId != -1 && (ai = PackageManagerUtil.getApplicationInfo(pkg, 8192, userId)) != null && !TextUtils.isEmpty(ai.dataDir)) {
                return String.format("%s/.1", ai.dataDir);
            }
            return cloneDataPath;
        }

        static int myUserId() throws NoSuchMethodException, SecurityException {
            int userId = -1;
            try {
                Method mtdMyUserId = UserHandle.class.getDeclaredMethod("myUserId", new Class[0]);
                userId = ((Integer) mtdMyUserId.invoke(null, new Object[0])).intValue();
            } catch (Exception e) {
                Slog.d(DoubleInstanceUtil.TAG, "invoke myUSerId Exception", e);
            }
            Slog.d(DoubleInstanceUtil.TAG, "invoke myUSerId " + userId);
            return userId;
        }
    }

    private static class DoubleInstanceMultiUser {
        static final int USER_NULL = -10000;

        private DoubleInstanceMultiUser() {
        }

        static boolean enableClone(String pkg) {
            int userId = getDoubleAppUserId();
            if (userId == USER_NULL) {
                return false;
            }
            boolean enabled = PackageManagerUtil.installExistingPackageAsUser(pkg, userId) == 1;
            return enabled;
        }

        static boolean isCloneEnabled(String pkg) {
            int userId = getDoubleAppUserId();
            if (userId == USER_NULL) {
                return false;
            }
            boolean isEnabled = PackageManagerUtil.isPackageAvailable(pkg, userId);
            return isEnabled;
        }

        static boolean isDoubleAppUserExist() throws NoSuchMethodException, SecurityException {
            boolean isDoubleAppUserExist = false;
            IBinder b = ServiceManager.getService("user");
            IUserManager service = IUserManager.Stub.asInterface(b);
            if (service != null) {
                try {
                    Method method = service.getClass().getMethod("isDoubleAppUserExist", new Class[0]);
                    isDoubleAppUserExist = Boolean.valueOf(String.valueOf(method.invoke(service, new Object[0]))).booleanValue();
                } catch (Exception e) {
                    Slog.e(DoubleInstanceUtil.TAG, "isDoubleAppUserExist", e);
                }
            }
            Slog.i(DoubleInstanceUtil.TAG, "isDoubleAppUserExist " + isDoubleAppUserExist);
            return isDoubleAppUserExist;
        }

        /* JADX WARN: Multi-variable type inference failed */
        static int getDoubleAppUserId() {
            int i = USER_NULL;
            IUserManager iUserManagerAsInterface = IUserManager.Stub.asInterface(ServiceManager.getService("user"));
            String str = "getDoubleAppUserId";
            try {
                if (iUserManagerAsInterface != null) {
                    int iIntValue = Integer.valueOf(String.valueOf(iUserManagerAsInterface.getClass().getMethod("getDoubleAppUserId", new Class[0]).invoke(iUserManagerAsInterface, new Object[0]))).intValue();
                    i = iIntValue;
                    str = iIntValue;
                } else {
                    Slog.e(DoubleInstanceUtil.TAG, "getDoubleAppUserId service is null !!!");
                    str = str;
                }
                return i;
            } catch (Exception e) {
                Slog.e(DoubleInstanceUtil.TAG, str, e);
                return -1;
            }
        }
    }
}
