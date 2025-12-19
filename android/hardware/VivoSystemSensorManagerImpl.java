package android.hardware;

import android.app.ActivityThread;
import android.app.Application;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.util.VivoMwUtils;
import com.vivo.common.utils.VLog;
import com.vivo.framework.wifiview.VivoWifiViewUtil;

/* loaded from: classes.dex */
public class VivoSystemSensorManagerImpl implements IVivoSystemSensorManager {
    private static final String TAG = "VivoSystemSensorManagerImpl";

    public boolean needInterceptDispatchSensorEvent(Sensor sensor, float[] values) {
        Configuration overrideConfig;
        if (VivoMwUtils.ENABLED) {
            ActivityThread thread = ActivityThread.currentActivityThread();
            if ((!VivoMwUtils.IS_TABLET || thread == null || !thread.isEnableMagic || !"tv.danmaku.bili".equals(ActivityThread.currentPackageName())) && thread != null && (overrideConfig = thread.getConfiguration()) != null && !overrideConfig.equals(Configuration.EMPTY) && isInterceptSensorForMultiLands(overrideConfig, sensor, values)) {
                if (SystemSensorManager.IS_LOG_CTRL_OPEN || SystemSensorManager.IS_ENG) {
                    VLog.d(TAG, "in mlands mode, then return for pkg: " + ActivityThread.currentProcessName());
                    return true;
                }
                return true;
            }
        }
        return false;
    }

    private boolean isInterceptSensorForMultiLands(Configuration overrideConfig, Sensor sensor, float[] values) {
        if (overrideConfig.windowConfiguration.inVivoMagicWindowingMode() && VivoMwUtils.IS_TABLET && "com.baidu.tieba".equals(ActivityThread.currentPackageName()) && sensor.getType() == 1) {
            float rawValue = values[0];
            if (rawValue < -2.0f || rawValue > 2.0f) {
                return true;
            }
        }
        if (!overrideConfig.windowConfiguration.inVivoMagicWindowingMode() || (sensor.getType() != 9 && sensor.getType() != 1)) {
            return false;
        }
        Application app = ActivityThread.currentActivityThread().getApplication();
        if (app != null && app.isMultiLandsSensorSkipIntercept()) {
            return false;
        }
        if (!isAppFullScreen(overrideConfig)) {
            return true;
        }
        if (VivoMwUtils.IS_TABLET) {
            return false;
        }
        return app == null || !VivoWifiViewUtil.WEIXIN.PKG_WEIXIN.equals(app.getPackageName());
    }

    private boolean isAppFullScreen(Configuration config) {
        Rect bounds = config.windowConfiguration.getBounds();
        Rect maxBounds = config.windowConfiguration.getMaxBounds();
        if (bounds.isEmpty() || maxBounds.isEmpty()) {
            return false;
        }
        boolean isFullScreen = bounds.equals(maxBounds);
        return isFullScreen;
    }
}
