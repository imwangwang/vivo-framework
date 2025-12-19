package com.vivo.camera;

import android.content.Context;
import android.util.FtFeature;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class VivoCameraActionCreator {
    private static final int SECOND_DISPLAY_ID = 4096;
    private static final String TAG = "VivoCamActionCreator";

    public static List<IVivoCameraAction> createVivoCameraActionList(Context context) {
        List<IVivoCameraAction> handlerList = new ArrayList<>();
        boolean aperture = FtFeature.isFeatureSupport("vivo.hardware.holescreen");
        if (aperture) {
            handlerList.add(new VivoApertureCameraActionImpl(context));
            VLog.d(TAG, "Camera state action list add HoleScreen action handler");
        }
        return handlerList;
    }
}
