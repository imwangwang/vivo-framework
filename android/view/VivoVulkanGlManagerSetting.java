package android.view;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.text.TextUtils;
import com.vivo.common.utils.VLog;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes.dex */
public class VivoVulkanGlManagerSetting {
    private static final String TAG = "VivoVulkanGlManagerSetting";
    private static final HashMap<String, String> VUKAN_GL_APP_LIST = new HashMap<>();
    private static VivoVulkanGlManagerSetting mVulkanGlManagerSetting;
    private Context mContext;

    private VivoVulkanGlManagerSetting() {
    }

    public static VivoVulkanGlManagerSetting getInstance() {
        if (mVulkanGlManagerSetting == null) {
            synchronized (VivoVulkanGlManagerSetting.class) {
                if (mVulkanGlManagerSetting == null) {
                    mVulkanGlManagerSetting = new VivoVulkanGlManagerSetting();
                }
            }
        }
        return mVulkanGlManagerSetting;
    }

    public void initialize(Context appContext, String processName, ApplicationInfo appInfo, HashMap<String, String> map) {
        if (TextUtils.isEmpty(processName) || map.isEmpty()) {
            return;
        }
        this.mContext = appContext;
        for (Map.Entry<String, String> entry : map.entrySet()) {
            String packageName = entry.getKey();
            String value = entry.getValue();
            VUKAN_GL_APP_LIST.put(packageName, value);
            if (processName.contains(packageName)) {
                ThreadedRenderer.setVulkanGlAppList(packageName, value);
            }
        }
        VLog.d(TAG, "initialize,processName=" + processName + ",VUKAN_GL_APP_LIST=" + VUKAN_GL_APP_LIST);
    }
}
