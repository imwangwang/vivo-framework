package android.app;

import android.content.res.Configuration;

/* loaded from: classes.dex */
public class VivoResourcesManagerImpl implements IVivoResourcesManager {
    public void setToVivoConfiguration(Configuration overrideConfiguration, Configuration config) {
        overrideConfiguration.setToVivoConfiguration(config.getVivoConfiguration());
    }
}
