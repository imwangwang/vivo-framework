package com.vivo.sensor.brightness.modules;

import android.content.Context;
import android.os.Looper;
import com.vivo.sensor.brightness.info.apptype.AppTypeCallback;
import com.vivo.sensor.brightness.info.apptype.AppTypeInfo;

/* loaded from: classes.dex */
public class VicoBrightnessV1 extends AbsVicoBrightness {
    public static final String TAG = "VicoBrightnessV1";
    public AppTypeCallback mCallback;
    public boolean mWhiteList;

    public static synchronized AbsVicoBrightness getInstance(Context context, Looper looper) {
        if (mInstance == null) {
            mInstance = new VicoBrightnessV1(context, looper);
        }
        return mInstance;
    }

    public VicoBrightnessV1(Context context, Looper looper) {
        super(context, looper);
        this.mWhiteList = false;
        this.mCallback = new AppTypeCallback() { // from class: com.vivo.sensor.brightness.modules.VicoBrightnessV1.1
            @Override // com.vivo.sensor.brightness.info.apptype.AppTypeCallback
            public void notifyAppType(AppTypeInfo info) {
                int type = info.type;
                if (VicoBrightnessV1.this.isLauncher() || type == 105 || type == 110) {
                    VicoBrightnessV1.this.mWhiteList = true;
                } else {
                    VicoBrightnessV1.this.mWhiteList = false;
                }
            }
        };
    }
}
