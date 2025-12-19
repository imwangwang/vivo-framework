package com.vivo.framework;

import android.content.Context;
import com.vivo.framework.aivirus.VivoBehaviorEngManager;
import com.vivo.framework.artkeeper.VivoArtKeeperManager;
import com.vivo.framework.autorecover.SystemAutoRecoverManager;
import com.vivo.framework.backup.VivoBackupManager;
import com.vivo.framework.capacitykey.CapacityKeyManager;
import com.vivo.framework.common.VivoCommonManager;
import com.vivo.framework.configuration.ConfigurationManager;
import com.vivo.framework.customcenter.YzfswjManager;
import com.vivo.framework.hovermode.VivoAppHoverModeManager;
import com.vivo.framework.motion.MotionManager;
import com.vivo.framework.nightpearl.NightPearlManager;
import com.vivo.framework.pem.VivoEventManager;
import com.vivo.framework.phonelock.VivoPhoneLockManager;
import com.vivo.framework.physicalfling.PhysicalFlingManager;
import com.vivo.framework.proxcali.VivoProxCaliManager;
import com.vivo.framework.sarpower.VivoSarPowerStateManager;
import com.vivo.framework.security.VivoPermissionManager;
import com.vivo.framework.securitydetect.DynamicLoadDetectManager;
import com.vivo.framework.systemdefence.SystemDefenceManager;
import com.vivo.framework.themeicon.ThemeIconManager;
import com.vivo.framework.touchscreen.TouchScreenManager;
import com.vivo.framework.vgc.VivoVgcManager;
import com.vivo.framework.vivolight.VivoLightManager;
import com.vivo.framework.vperf.VivoPerfManager;
import com.vivo.framework.wifiview.VivoWifiViewManager;
import vivo.app.VivoFrameworkFactory;
import vivo.app.aivirus.AbsVivoBehaviorEngManager;
import vivo.app.artkeeper.AbsVivoArtKeeperManager;
import vivo.app.autorecover.AbsSystemAutoRecoverManager;
import vivo.app.backup.AbsVivoBackupManager;
import vivo.app.capacitykey.AbsCapacityKeyManager;
import vivo.app.common.AbsVivoCommonManager;
import vivo.app.configuration.AbsConfigurationManager;
import vivo.app.customcenter.AbsYzfswjManager;
import vivo.app.gfxdisp.AbsVivoGfxDisplayManager;
import vivo.app.gfxdisp.VivoGfxDisplayManager;
import vivo.app.hovermode.AbsVivoAppHoverModeManager;
import vivo.app.motion.AbsMotionManager;
import vivo.app.nightpearl.AbsNightPearlManager;
import vivo.app.pem.AbsVivoEventManager;
import vivo.app.phonelock.AbsVivoPhoneLockManager;
import vivo.app.physicalfling.AbsPhysicalFlingManager;
import vivo.app.proxcali.AbsVivoProxCaliManager;
import vivo.app.sarpower.AbsVivoSarPowerStateManager;
import vivo.app.security.AbsVivoPermissionManager;
import vivo.app.securitydetect.AbsDynamicLoadDetectManager;
import vivo.app.systemdefence.AbsSystemDefenceManager;
import vivo.app.themeicon.AbsThemeIconManager;
import vivo.app.touchscreen.AbsTouchScreenManager;
import vivo.app.vgc.AbsVivoVgcManager;
import vivo.app.vivofreeform.AbsVivoFreeformManager;
import vivo.app.vivofreeform.VivoFreeformManager;
import vivo.app.vivolight.AbsVivoLightManager;
import vivo.app.vperf.AbsVivoPerfManager;
import vivo.common.AbsVivoWifiViewManager;

/* loaded from: classes.dex */
public class FrameworkFactoryImpl extends VivoFrameworkFactory {
    public AbsVivoCommonManager getVivoCommonManager() {
        return VivoCommonManager.getInstance();
    }

    public AbsConfigurationManager getConfigurationManager() {
        return ConfigurationManager.getInstance();
    }

    public AbsVivoBackupManager getVivoBackupManager() {
        return VivoBackupManager.getInstance();
    }

    public AbsThemeIconManager getThemeIconManager() {
        return ThemeIconManager.getInstance();
    }

    public AbsPhysicalFlingManager getPhysicalFlingManager() {
        return PhysicalFlingManager.getInstance();
    }

    public AbsTouchScreenManager getTouchScreenManager() {
        return TouchScreenManager.getInstance();
    }

    public AbsCapacityKeyManager getCapacityKeyManager() {
        return CapacityKeyManager.getInstance();
    }

    public AbsVivoPermissionManager getVivoPermissionManager() {
        return VivoPermissionManager.getInstance();
    }

    public AbsVivoPhoneLockManager getVivoPhoneLockManager() {
        return VivoPhoneLockManager.getInstance();
    }

    public AbsVivoVgcManager getVivoVgcManager() {
        return VivoVgcManager.getInstance();
    }

    public AbsNightPearlManager getNightPearlManager() {
        return NightPearlManager.getInstance();
    }

    public AbsVivoSarPowerStateManager getVivoSarPowerStateManager() {
        return VivoSarPowerStateManager.getInstance();
    }

    public AbsVivoProxCaliManager getVivoProxCaliManager() {
        return VivoProxCaliManager.getInstance();
    }

    public AbsMotionManager getMotionManager() {
        return MotionManager.getInstance();
    }

    public AbsVivoEventManager getVivoEventManager(Context context) {
        return VivoEventManager.getInstance(context);
    }

    public AbsVivoFreeformManager getVivoFreeformManager() {
        return VivoFreeformManager.getInstance();
    }

    public AbsSystemAutoRecoverManager getSystemAutoRecoverManager() {
        return SystemAutoRecoverManager.getInstance();
    }

    public AbsVivoGfxDisplayManager getVivoGfxDisplayManager() {
        return VivoGfxDisplayManager.getInstance();
    }

    public AbsVivoAppHoverModeManager getVivoAppHoverModeManager() {
        return VivoAppHoverModeManager.getInstance();
    }

    public AbsVivoArtKeeperManager getVivoArtKeeperManager() {
        return VivoArtKeeperManager.getInstance();
    }

    public AbsYzfswjManager getYzfswjManager() {
        return YzfswjManager.getInstance();
    }

    public AbsVivoPerfManager getVivoPerfManager(Context context) {
        return VivoPerfManager.getInstance(context);
    }

    public AbsVivoLightManager getVivoLightManager() {
        return VivoLightManager.getInstance();
    }

    public AbsVivoWifiViewManager getVivoWifiViewManager() {
        return VivoWifiViewManager.getInstance();
    }

    public AbsSystemDefenceManager getSystemDefenceManager() {
        return SystemDefenceManager.getInstance();
    }

    public AbsDynamicLoadDetectManager getDynamicLoadDetectManager() {
        return DynamicLoadDetectManager.getInstance();
    }

    public AbsVivoBehaviorEngManager getVivoBehaviorEngManager() {
        return VivoBehaviorEngManager.getInstance();
    }
}
