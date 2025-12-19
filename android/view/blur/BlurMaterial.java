package android.view.blur;

import android.graphics.RuntimeShader;
import android.view.blur.IVivoBlurRender;
import com.vivo.fingerprint.FingerprintConstants;

/* loaded from: classes.dex */
public class BlurMaterial {
    public static final int BACKGROUND_VIBRANCY_MATERIAL_DARK_1 = 371;
    public static final int BACKGROUND_VIBRANCY_MATERIAL_DARK_2 = 372;
    public static final int BACKGROUND_VIBRANCY_MATERIAL_DARK_3 = 373;
    public static final int BACKGROUND_VIBRANCY_MATERIAL_LIGHT_1 = 321;
    public static final int BACKGROUND_VIBRANCY_MATERIAL_LIGHT_2 = 322;
    public static final int BACKGROUND_VIBRANCY_MATERIAL_LIGHT_3 = 323;
    public static final int BASIC_MATERIAL_DARK_1 = 51;
    public static final int BASIC_MATERIAL_DARK_2 = 52;
    public static final int BASIC_MATERIAL_DARK_3 = 53;
    public static final int BASIC_MATERIAL_DARK_4 = 54;
    public static final int BASIC_MATERIAL_DARK_VIBRANCY_1 = 151;
    public static final int BASIC_MATERIAL_DARK_VIBRANCY_2 = 152;
    public static final int BASIC_MATERIAL_DARK_VIBRANCY_3 = 153;
    public static final int BASIC_MATERIAL_DARK_VIBRANCY_4 = 154;
    public static final int BASIC_MATERIAL_DARK_VIBRANCY_5 = 155;
    public static final int BASIC_MATERIAL_DARK_VIBRANCY_6 = 156;
    public static final int BASIC_MATERIAL_DARK_VIBRANCY_7 = 157;
    public static final int BASIC_MATERIAL_DARK_VIBRANCY_8 = 158;
    public static final int BASIC_MATERIAL_LIGHT_1 = 1;
    public static final int BASIC_MATERIAL_LIGHT_2 = 2;
    public static final int BASIC_MATERIAL_LIGHT_3 = 3;
    public static final int BASIC_MATERIAL_LIGHT_4 = 4;
    public static final int BASIC_MATERIAL_LIGHT_VIBRANCY_1 = 101;
    public static final int BASIC_MATERIAL_LIGHT_VIBRANCY_2 = 102;
    public static final int BASIC_MATERIAL_LIGHT_VIBRANCY_3 = 103;
    public static final int BASIC_MATERIAL_LIGHT_VIBRANCY_4 = 104;
    public static final int BASIC_MATERIAL_LIGHT_VIBRANCY_5 = 105;
    public static final int BASIC_MATERIAL_LIGHT_VIBRANCY_6 = 106;
    public static final int BASIC_MATERIAL_LIGHT_VIBRANCY_7 = 107;
    public static final int BASIC_MATERIAL_LIGHT_VIBRANCY_8 = 108;
    public static final int COMMON_WIDGET_MATERIAL_DARK_1 = 251;
    public static final int COMMON_WIDGET_MATERIAL_DARK_10 = 260;
    public static final int COMMON_WIDGET_MATERIAL_DARK_11 = 261;
    public static final int COMMON_WIDGET_MATERIAL_DARK_12 = 262;
    public static final int COMMON_WIDGET_MATERIAL_DARK_13 = 263;
    public static final int COMMON_WIDGET_MATERIAL_DARK_14 = 264;
    public static final int COMMON_WIDGET_MATERIAL_DARK_15 = 265;
    public static final int COMMON_WIDGET_MATERIAL_DARK_2 = 252;
    public static final int COMMON_WIDGET_MATERIAL_DARK_3 = 253;
    public static final int COMMON_WIDGET_MATERIAL_DARK_4 = 254;
    public static final int COMMON_WIDGET_MATERIAL_DARK_5 = 255;
    public static final int COMMON_WIDGET_MATERIAL_DARK_6 = 256;
    public static final int COMMON_WIDGET_MATERIAL_DARK_7 = 257;
    public static final int COMMON_WIDGET_MATERIAL_DARK_8 = 258;
    public static final int COMMON_WIDGET_MATERIAL_DARK_9 = 259;
    public static final int COMMON_WIDGET_MATERIAL_LIGHT_1 = 201;
    public static final int COMMON_WIDGET_MATERIAL_LIGHT_10 = 210;
    public static final int COMMON_WIDGET_MATERIAL_LIGHT_11 = 211;
    public static final int COMMON_WIDGET_MATERIAL_LIGHT_12 = 212;
    public static final int COMMON_WIDGET_MATERIAL_LIGHT_13 = 213;
    public static final int COMMON_WIDGET_MATERIAL_LIGHT_14 = 214;
    public static final int COMMON_WIDGET_MATERIAL_LIGHT_15 = 215;
    public static final int COMMON_WIDGET_MATERIAL_LIGHT_2 = 202;
    public static final int COMMON_WIDGET_MATERIAL_LIGHT_3 = 203;
    public static final int COMMON_WIDGET_MATERIAL_LIGHT_4 = 204;
    public static final int COMMON_WIDGET_MATERIAL_LIGHT_5 = 205;
    public static final int COMMON_WIDGET_MATERIAL_LIGHT_6 = 206;
    public static final int COMMON_WIDGET_MATERIAL_LIGHT_7 = 207;
    public static final int COMMON_WIDGET_MATERIAL_LIGHT_8 = 208;
    public static final int COMMON_WIDGET_MATERIAL_LIGHT_9 = 209;
    public static final int CUSTOM_MATERIAL = 0;
    public static final int CUSTOM_VIVO_BLUR = -1;
    public static final int FOREGROUND_VIBRANCY_MATERIAL_DARK_1 = 361;
    public static final int FOREGROUND_VIBRANCY_MATERIAL_DARK_2 = 362;
    public static final int FOREGROUND_VIBRANCY_MATERIAL_DARK_3 = 363;
    public static final int FOREGROUND_VIBRANCY_MATERIAL_LIGHT_1 = 311;
    public static final int FOREGROUND_VIBRANCY_MATERIAL_LIGHT_2 = 312;
    public static final int FOREGROUND_VIBRANCY_MATERIAL_LIGHT_3 = 313;
    public static final int WEATHER_VIBRANCY_MATERIAL_DARK_1 = 381;
    public static final int WEATHER_VIBRANCY_MATERIAL_LIGHT_1 = 331;
    public static final int WIDGET_VIBRANCY_MATERIAL_DARK_1 = 351;
    public static final int WIDGET_VIBRANCY_MATERIAL_DARK_2 = 352;
    public static final int WIDGET_VIBRANCY_MATERIAL_DARK_3 = 353;
    public static final int WIDGET_VIBRANCY_MATERIAL_LIGHT_1 = 301;
    public static final int WIDGET_VIBRANCY_MATERIAL_LIGHT_2 = 302;
    public static final int WIDGET_VIBRANCY_MATERIAL_LIGHT_3 = 303;

    public static void resolveBlurGeometryByStyle(IVivoBlurRender.BlurGeometry outGeometry, int style) {
        if (style > 0 && outGeometry != null) {
            switch (style) {
                case 1:
                    outGeometry.mMaskColor_1 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskColor_2 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskOpacity_1 = 0.78f;
                    outGeometry.mMaskOpacity_2 = 0.34f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 0.0f;
                    outGeometry.mBlurRadius = 1.0f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case 2:
                    outGeometry.mMaskColor_1 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskColor_2 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskOpacity_1 = 0.39f;
                    outGeometry.mMaskOpacity_2 = 0.27f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 21.0f;
                    outGeometry.mBlurRadius = 1.0f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case 3:
                    outGeometry.mMaskColor_1 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskColor_2 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskOpacity_1 = 0.51f;
                    outGeometry.mMaskOpacity_2 = 0.05f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 45.0f;
                    outGeometry.mBlurRadius = 0.9f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case 4:
                    outGeometry.mMaskColor_1 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskColor_2 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskOpacity_1 = 0.12f;
                    outGeometry.mMaskOpacity_2 = 0.11f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 0.0f;
                    outGeometry.mBlurRadius = 0.9f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case 51:
                    outGeometry.mMaskColor_1 = 0;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.6f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 0.0f;
                    outGeometry.mBlurRadius = 1.5f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case 52:
                    outGeometry.mMaskColor_1 = 0;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.41f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 0.0f;
                    outGeometry.mBlurRadius = 1.5f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case 53:
                    outGeometry.mMaskColor_1 = 0;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.26f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 0.0f;
                    outGeometry.mBlurRadius = 1.0f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case 54:
                    outGeometry.mMaskColor_1 = 0;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.1f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 0.0f;
                    outGeometry.mBlurRadius = 1.0f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case 201:
                    outGeometry.mMaskColor_1 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskColor_2 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskOpacity_1 = 0.85f;
                    outGeometry.mMaskOpacity_2 = 0.25f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 60.0f;
                    outGeometry.mBlurRadius = 0.8f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 1;
                    outGeometry.mFinalFusion = 0;
                    break;
                case 202:
                    outGeometry.mMaskColor_1 = 16382457;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.8f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 40.0f;
                    outGeometry.mBlurRadius = 0.45f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_LIGHT_3 /* 203 */:
                    outGeometry.mMaskColor_1 = 16382457;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.94f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 100.0f;
                    outGeometry.mBlurRadius = 0.45f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_LIGHT_4 /* 204 */:
                    outGeometry.mMaskColor_1 = 10066329;
                    outGeometry.mMaskColor_2 = 6118749;
                    outGeometry.mMaskOpacity_1 = 0.97f;
                    outGeometry.mMaskOpacity_2 = 1.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 60.0f;
                    outGeometry.mBlurRadius = 0.405f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 7;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_LIGHT_5 /* 205 */:
                    outGeometry.mMaskColor_1 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskColor_2 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskOpacity_1 = 0.55f;
                    outGeometry.mMaskOpacity_2 = 0.05f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 41.0f;
                    outGeometry.mBlurRadius = 0.65f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 1;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_LIGHT_6 /* 206 */:
                    outGeometry.mMaskColor_1 = 16250871;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.85f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 60.0f;
                    outGeometry.mBlurRadius = 0.306f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_LIGHT_7 /* 207 */:
                    outGeometry.mMaskColor_1 = 16250871;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.8f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 60.0f;
                    outGeometry.mBlurRadius = 0.45f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_LIGHT_8 /* 208 */:
                    outGeometry.mMaskColor_1 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskColor_2 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskOpacity_1 = 0.65f;
                    outGeometry.mMaskOpacity_2 = 0.3f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 40.0f;
                    outGeometry.mBlurRadius = 0.8f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_LIGHT_9 /* 209 */:
                    outGeometry.mMaskColor_1 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskColor_2 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskOpacity_1 = 0.8f;
                    outGeometry.mMaskOpacity_2 = 0.1f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 60.0f;
                    outGeometry.mBlurRadius = 0.4f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 1;
                    outGeometry.mFinalFusion = 0;
                    break;
                case 210:
                    outGeometry.mMaskColor_1 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskColor_2 = 6052956;
                    outGeometry.mMaskOpacity_1 = 0.6f;
                    outGeometry.mMaskOpacity_2 = 0.17f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 0.0f;
                    outGeometry.mBlurRadius = 0.45f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_LIGHT_11 /* 211 */:
                    outGeometry.mMaskColor_1 = 0;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.8f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 0.0f;
                    outGeometry.mBlurRadius = 0.8f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_LIGHT_12 /* 212 */:
                    outGeometry.mMaskColor_1 = 16382457;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.8f;
                    outGeometry.mMaskOpacity_2 = 0.08f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 60.0f;
                    outGeometry.mBlurRadius = 0.45f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_LIGHT_13 /* 213 */:
                    outGeometry.mMaskColor_1 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskColor_2 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskOpacity_1 = 0.8f;
                    outGeometry.mMaskOpacity_2 = 0.2f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 60.0f;
                    outGeometry.mBlurRadius = 0.9f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 1;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_LIGHT_14 /* 214 */:
                    outGeometry.mMaskColor_1 = 16382457;
                    outGeometry.mMaskColor_2 = 16382457;
                    outGeometry.mMaskOpacity_1 = 0.6f;
                    outGeometry.mMaskOpacity_2 = 0.2f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 0.0f;
                    outGeometry.mBlurRadius = 0.302f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 11;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_LIGHT_15 /* 215 */:
                    outGeometry.mMaskColor_1 = 16382457;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.1f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 60.0f;
                    outGeometry.mBlurRadius = 0.45f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_DARK_1 /* 251 */:
                    outGeometry.mMaskColor_1 = 2105376;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.94f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 30.0f;
                    outGeometry.mBlurRadius = 1.0f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_DARK_2 /* 252 */:
                    outGeometry.mMaskColor_1 = 1907997;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.7f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 15.0f;
                    outGeometry.mBlurRadius = 0.45f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_DARK_3 /* 253 */:
                    outGeometry.mMaskColor_1 = 0;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.6f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 0.0f;
                    outGeometry.mBlurRadius = 0.8f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_DARK_4 /* 254 */:
                    outGeometry.mMaskColor_1 = 8158332;
                    outGeometry.mMaskColor_2 = 2434341;
                    outGeometry.mMaskOpacity_1 = 1.0f;
                    outGeometry.mMaskOpacity_2 = 0.9f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 0.0f;
                    outGeometry.mBlurRadius = 0.8f;
                    outGeometry.mMaskFusion_1 = 6;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case 255:
                    outGeometry.mMaskColor_1 = 2631720;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.55f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 0.0f;
                    outGeometry.mBlurRadius = 0.5f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case 256:
                    outGeometry.mMaskColor_1 = 8158332;
                    outGeometry.mMaskColor_2 = 2631720;
                    outGeometry.mMaskOpacity_1 = 1.0f;
                    outGeometry.mMaskOpacity_2 = 0.7f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 20.0f;
                    outGeometry.mBlurRadius = 0.303f;
                    outGeometry.mMaskFusion_1 = 6;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_DARK_7 /* 257 */:
                    outGeometry.mMaskColor_1 = 8158332;
                    outGeometry.mMaskColor_2 = 2631720;
                    outGeometry.mMaskOpacity_1 = 1.0f;
                    outGeometry.mMaskOpacity_2 = 0.7f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 20.0f;
                    outGeometry.mBlurRadius = 0.303f;
                    outGeometry.mMaskFusion_1 = 6;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_DARK_8 /* 258 */:
                    outGeometry.mMaskColor_1 = 0;
                    outGeometry.mMaskColor_2 = 7105644;
                    outGeometry.mMaskOpacity_1 = 0.7f;
                    outGeometry.mMaskOpacity_2 = 0.3f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 15.0f;
                    outGeometry.mBlurRadius = 0.8f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_DARK_9 /* 259 */:
                    outGeometry.mMaskColor_1 = 3026478;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.7f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 15.0f;
                    outGeometry.mBlurRadius = 0.45f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_DARK_10 /* 260 */:
                    outGeometry.mMaskColor_1 = 2631720;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.8f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 8.0f;
                    outGeometry.mBlurRadius = 1.0f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_DARK_11 /* 261 */:
                    outGeometry.mMaskColor_1 = 2631720;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.8f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 8.0f;
                    outGeometry.mBlurRadius = 1.0f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_DARK_12 /* 262 */:
                    outGeometry.mMaskColor_1 = 1907997;
                    outGeometry.mMaskColor_2 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskOpacity_1 = 0.7f;
                    outGeometry.mMaskOpacity_2 = 0.15f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 15.0f;
                    outGeometry.mBlurRadius = 0.306f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case 263:
                    outGeometry.mMaskColor_1 = 2105376;
                    outGeometry.mMaskColor_2 = 2105376;
                    outGeometry.mMaskOpacity_1 = 0.8f;
                    outGeometry.mMaskOpacity_2 = 0.2f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 30.0f;
                    outGeometry.mBlurRadius = 0.918f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 2;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_DARK_14 /* 264 */:
                    outGeometry.mMaskColor_1 = 1907997;
                    outGeometry.mMaskColor_2 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskOpacity_1 = 0.7f;
                    outGeometry.mMaskOpacity_2 = 0.15f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 15.0f;
                    outGeometry.mBlurRadius = 0.45f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case COMMON_WIDGET_MATERIAL_DARK_15 /* 265 */:
                    outGeometry.mMaskColor_1 = 1907997;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.7f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 15.0f;
                    outGeometry.mBlurRadius = 0.35f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case WIDGET_VIBRANCY_MATERIAL_LIGHT_1 /* 301 */:
                    outGeometry.mMaskColor_1 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.0f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 50.0f;
                    outGeometry.mBlurRadius = 0.9f;
                    outGeometry.mMaskFusion_1 = 10;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case WIDGET_VIBRANCY_MATERIAL_LIGHT_2 /* 302 */:
                    outGeometry.mMaskColor_1 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.0f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 0.0f;
                    outGeometry.mBlurRadius = 0.0f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case BACKGROUND_VIBRANCY_MATERIAL_LIGHT_1 /* 321 */:
                    outGeometry.mMaskColor_1 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.0f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 50.0f;
                    outGeometry.mBlurRadius = 0.9f;
                    outGeometry.mMaskFusion_1 = 5;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case BACKGROUND_VIBRANCY_MATERIAL_LIGHT_2 /* 322 */:
                    outGeometry.mMaskColor_1 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.0f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 50.0f;
                    outGeometry.mBlurRadius = 0.9f;
                    outGeometry.mMaskFusion_1 = 5;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case WEATHER_VIBRANCY_MATERIAL_LIGHT_1 /* 331 */:
                    outGeometry.mMaskColor_1 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskColor_2 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskOpacity_1 = 1.0f;
                    outGeometry.mMaskOpacity_2 = 0.51f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 30.0f;
                    outGeometry.mBlurRadius = 0.4f;
                    outGeometry.mMaskFusion_1 = 6;
                    outGeometry.mMaskFusion_2 = 5;
                    outGeometry.mFinalFusion = 0;
                    break;
                case WIDGET_VIBRANCY_MATERIAL_DARK_1 /* 351 */:
                    outGeometry.mMaskColor_1 = 0;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.0f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 50.0f;
                    outGeometry.mBlurRadius = 0.9f;
                    outGeometry.mMaskFusion_1 = 2;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case 352:
                    outGeometry.mMaskColor_1 = 3355443;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.0f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 0.0f;
                    outGeometry.mBlurRadius = 0.0f;
                    outGeometry.mMaskFusion_1 = 0;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case BACKGROUND_VIBRANCY_MATERIAL_DARK_1 /* 371 */:
                    outGeometry.mMaskColor_1 = 0;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.0f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 50.0f;
                    outGeometry.mBlurRadius = 0.9f;
                    outGeometry.mMaskFusion_1 = 5;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case BACKGROUND_VIBRANCY_MATERIAL_DARK_2 /* 372 */:
                    outGeometry.mMaskColor_1 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskColor_2 = 0;
                    outGeometry.mMaskOpacity_1 = 0.0f;
                    outGeometry.mMaskOpacity_2 = 0.0f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 50.0f;
                    outGeometry.mBlurRadius = 0.9f;
                    outGeometry.mMaskFusion_1 = 5;
                    outGeometry.mMaskFusion_2 = 0;
                    outGeometry.mFinalFusion = 0;
                    break;
                case WEATHER_VIBRANCY_MATERIAL_DARK_1 /* 381 */:
                    outGeometry.mMaskColor_1 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskColor_2 = FingerprintConstants.FINGERPRINT_TYPE_ALL;
                    outGeometry.mMaskOpacity_1 = 1.0f;
                    outGeometry.mMaskOpacity_2 = 0.51f;
                    outGeometry.mFinalOpacity = 1.0f;
                    outGeometry.mSaturation = 30.0f;
                    outGeometry.mBlurRadius = 0.4f;
                    outGeometry.mMaskFusion_1 = 6;
                    outGeometry.mMaskFusion_2 = 5;
                    outGeometry.mFinalFusion = 0;
                    break;
            }
        }
    }

    public static void resolveVibrancyEffectByStyle(RuntimeShader shader, int style, int type) {
        if (shader != null) {
            shader.setIntUniform("uType", type);
            if (type == 0) {
                switch (style) {
                    case 101:
                        shader.setFloatUniform("uSaturation", 0.0f);
                        shader.setIntUniform("uFusion", 4, 3, 0);
                        shader.setFloatUniform("uOpacity", 0.58f, 0.6f, 1.0f);
                        shader.setFloatUniform("uMask_1", 0.267f, 0.267f, 0.267f);
                        shader.setFloatUniform("uMask_2", 0.4f, 0.4f, 0.4f);
                        break;
                    case 102:
                        shader.setFloatUniform("uSaturation", 0.0f);
                        shader.setIntUniform("uFusion", 4, 3, 0);
                        shader.setFloatUniform("uOpacity", 0.35f, 0.5f, 1.0f);
                        shader.setFloatUniform("uMask_1", 0.333f, 0.333f, 0.333f);
                        shader.setFloatUniform("uMask_2", 0.4f, 0.4f, 0.4f);
                        break;
                    case 103:
                        shader.setFloatUniform("uSaturation", 0.0f);
                        shader.setIntUniform("uFusion", 4, 3, 0);
                        shader.setFloatUniform("uOpacity", 0.15f, 0.45f, 1.0f);
                        shader.setFloatUniform("uMask_1", 0.4f, 0.4f, 0.4f);
                        shader.setFloatUniform("uMask_2", 0.4f, 0.4f, 0.4f);
                        break;
                    case 104:
                        shader.setFloatUniform("uSaturation", 0.0f);
                        shader.setIntUniform("uFusion", 4, 3, 0);
                        shader.setFloatUniform("uOpacity", 0.1f, 0.35f, 1.0f);
                        shader.setFloatUniform("uMask_1", 0.467f, 0.467f, 0.467f);
                        shader.setFloatUniform("uMask_2", 0.4f, 0.4f, 0.4f);
                        break;
                    case 105:
                        shader.setFloatUniform("uSaturation", 0.0f);
                        shader.setIntUniform("uFusion", 11, 0, 0);
                        shader.setFloatUniform("uOpacity", 1.0f, 0.0f, 1.0f);
                        shader.setFloatUniform("uMask_1", 0.388f, 0.388f, 0.388f);
                        shader.setFloatUniform("uMask_2", 0.0f, 0.0f, 0.0f);
                        break;
                    case 106:
                        shader.setFloatUniform("uSaturation", 0.0f);
                        shader.setIntUniform("uFusion", 11, 0, 0);
                        shader.setFloatUniform("uOpacity", 1.0f, 0.0f, 1.0f);
                        shader.setFloatUniform("uMask_1", 0.647f, 0.647f, 0.647f);
                        shader.setFloatUniform("uMask_2", 0.0f, 0.0f, 0.0f);
                        break;
                    case 107:
                        shader.setFloatUniform("uSaturation", 0.0f);
                        shader.setIntUniform("uFusion", 11, 0, 0);
                        shader.setFloatUniform("uOpacity", 1.0f, 0.0f, 1.0f);
                        shader.setFloatUniform("uMask_1", 0.784f, 0.784f, 0.784f);
                        shader.setFloatUniform("uMask_2", 0.0f, 0.0f, 0.0f);
                        break;
                    case 108:
                        shader.setFloatUniform("uSaturation", 60.0f);
                        shader.setIntUniform("uFusion", 2, 0, 2);
                        shader.setFloatUniform("uOpacity", 0.6f, 0.0f, 0.8f);
                        shader.setFloatUniform("uMask_1", 0.067f, 0.067f, 0.067f);
                        shader.setFloatUniform("uMask_2", 0.0f, 0.0f, 0.0f);
                        break;
                    case 151:
                        shader.setFloatUniform("uSaturation", 0.0f);
                        shader.setIntUniform("uFusion", 6, 5, 0);
                        shader.setFloatUniform("uOpacity", 1.0f, 1.0f, 1.0f);
                        shader.setFloatUniform("uMask_1", 0.714f, 0.714f, 0.714f);
                        shader.setFloatUniform("uMask_2", 0.824f, 0.824f, 0.824f);
                        break;
                    case 152:
                        shader.setFloatUniform("uSaturation", 0.0f);
                        shader.setIntUniform("uFusion", 6, 5, 0);
                        shader.setFloatUniform("uOpacity", 1.0f, 1.0f, 1.0f);
                        shader.setFloatUniform("uMask_1", 0.714f, 0.714f, 0.714f);
                        shader.setFloatUniform("uMask_2", 0.698f, 0.698f, 0.698f);
                        break;
                    case 153:
                        shader.setFloatUniform("uSaturation", 0.0f);
                        shader.setIntUniform("uFusion", 6, 5, 0);
                        shader.setFloatUniform("uOpacity", 1.0f, 0.7f, 1.0f);
                        shader.setFloatUniform("uMask_1", 0.714f, 0.714f, 0.714f);
                        shader.setFloatUniform("uMask_2", 0.698f, 0.698f, 0.698f);
                        break;
                    case 154:
                        shader.setFloatUniform("uSaturation", 0.0f);
                        shader.setIntUniform("uFusion", 6, 5, 0);
                        shader.setFloatUniform("uOpacity", 1.0f, 0.43f, 1.0f);
                        shader.setFloatUniform("uMask_1", 0.714f, 0.714f, 0.714f);
                        shader.setFloatUniform("uMask_2", 0.698f, 0.698f, 0.698f);
                        break;
                    case 155:
                        shader.setFloatUniform("uSaturation", 60.0f);
                        shader.setIntUniform("uFusion", 4, 0, 0);
                        shader.setFloatUniform("uOpacity", 1.0f, 0.0f, 1.0f);
                        shader.setFloatUniform("uMask_1", 0.823f, 0.823f, 0.823f);
                        shader.setFloatUniform("uMask_2", 0.0f, 0.0f, 0.0f);
                        break;
                    case 156:
                        shader.setFloatUniform("uSaturation", 0.0f);
                        shader.setIntUniform("uFusion", 4, 0, 0);
                        shader.setFloatUniform("uOpacity", 1.0f, 0.0f, 1.0f);
                        shader.setFloatUniform("uMask_1", 0.392f, 0.392f, 0.392f);
                        shader.setFloatUniform("uMask_2", 0.0f, 0.0f, 0.0f);
                        break;
                    case 157:
                        shader.setFloatUniform("uSaturation", 0.0f);
                        shader.setIntUniform("uFusion", 4, 0, 0);
                        shader.setFloatUniform("uOpacity", 1.0f, 0.0f, 1.0f);
                        shader.setFloatUniform("uMask_1", 0.706f, 0.706f, 0.706f);
                        shader.setFloatUniform("uMask_2", 0.0f, 0.0f, 0.0f);
                        break;
                    case 158:
                        shader.setFloatUniform("uSaturation", 60.0f);
                        shader.setIntUniform("uFusion", 4, 0, 4);
                        shader.setFloatUniform("uOpacity", 0.9f, 0.0f, 0.7f);
                        shader.setFloatUniform("uMask_1", 0.902f, 0.902f, 0.902f);
                        shader.setFloatUniform("uMask_2", 0.0f, 0.0f, 0.0f);
                        break;
                }
            }
            if (type == 1) {
                switch (style) {
                    case WIDGET_VIBRANCY_MATERIAL_LIGHT_1 /* 301 */:
                        shader.setFloatUniform("uSaturation", 50.0f);
                        shader.setIntUniform("uFusion", 10, 0, 0);
                        shader.setFloatUniform("uOpacity", 0.5f, 0.0f, 1.0f);
                        shader.setFloatUniform("uMask_1", 1.0f, 1.0f, 1.0f);
                        shader.setFloatUniform("uMask_2", 0.0f, 0.0f, 0.0f);
                        break;
                    case WIDGET_VIBRANCY_MATERIAL_LIGHT_2 /* 302 */:
                        shader.setFloatUniform("uSaturation", 0.0f);
                        shader.setIntUniform("uFusion", 0, 0, 0);
                        shader.setFloatUniform("uOpacity", 1.0f, 0.0f, 1.0f);
                        shader.setFloatUniform("uMask_1", 1.0f, 1.0f, 1.0f);
                        shader.setFloatUniform("uMask_2", 0.0f, 0.0f, 0.0f);
                        break;
                    case WIDGET_VIBRANCY_MATERIAL_LIGHT_3 /* 303 */:
                    case WIDGET_VIBRANCY_MATERIAL_DARK_1 /* 351 */:
                        shader.setFloatUniform("uSaturation", 50.0f);
                        shader.setIntUniform("uFusion", 2, 0, 0);
                        shader.setFloatUniform("uOpacity", 0.7f, 0.0f, 1.0f);
                        shader.setFloatUniform("uMask_1", 0.0f, 0.0f, 0.0f);
                        shader.setFloatUniform("uMask_2", 0.0f, 0.0f, 0.0f);
                        break;
                    case WEATHER_VIBRANCY_MATERIAL_LIGHT_1 /* 331 */:
                    case WEATHER_VIBRANCY_MATERIAL_DARK_1 /* 381 */:
                        shader.setFloatUniform("uSaturation", 0.0f);
                        shader.setIntUniform("uFusion", 0, 0, 0);
                        shader.setFloatUniform("uOpacity", 0.0f, 0.0f, 1.0f);
                        shader.setFloatUniform("uMask_1", 1.0f, 1.0f, 1.0f);
                        shader.setFloatUniform("uMask_2", 1.0f, 1.0f, 1.0f);
                        break;
                    case 352:
                        shader.setFloatUniform("uSaturation", 0.0f);
                        shader.setIntUniform("uFusion", 0, 0, 0);
                        shader.setFloatUniform("uOpacity", 1.0f, 0.0f, 1.0f);
                        shader.setFloatUniform("uMask_1", 0.2f, 0.2f, 0.2f);
                        shader.setFloatUniform("uMask_2", 0.0f, 0.0f, 0.0f);
                        break;
                    case WIDGET_VIBRANCY_MATERIAL_DARK_3 /* 353 */:
                        shader.setFloatUniform("uSaturation", 0.0f);
                        shader.setIntUniform("uFusion", 0, 0, 0);
                        shader.setFloatUniform("uOpacity", 0.0f, 0.0f, 1.0f);
                        shader.setFloatUniform("uMask_1", 0.0f, 0.0f, 0.0f);
                        shader.setFloatUniform("uMask_2", 0.0f, 0.0f, 0.0f);
                        break;
                }
            }
            if (type == 2) {
                switch (style) {
                    case FOREGROUND_VIBRANCY_MATERIAL_LIGHT_1 /* 311 */:
                    case BACKGROUND_VIBRANCY_MATERIAL_LIGHT_1 /* 321 */:
                        shader.setFloatUniform("uSaturation", 50.0f);
                        shader.setIntUniform("uFusion", 10, 5, 10);
                        shader.setFloatUniform("uOpacity", 0.5f, 0.15f, 0.25f);
                        shader.setFloatUniform("uMask_1", 1.0f, 1.0f, 1.0f);
                        shader.setFloatUniform("uMask_2", 1.0f, 1.0f, 1.0f);
                        break;
                    case FOREGROUND_VIBRANCY_MATERIAL_LIGHT_2 /* 312 */:
                    case BACKGROUND_VIBRANCY_MATERIAL_LIGHT_2 /* 322 */:
                        shader.setFloatUniform("uSaturation", 50.0f);
                        shader.setIntUniform("uFusion", 0, 5, 0);
                        shader.setFloatUniform("uOpacity", 1.0f, 0.15f, 0.5f);
                        shader.setFloatUniform("uMask_1", 1.0f, 1.0f, 1.0f);
                        shader.setFloatUniform("uMask_2", 1.0f, 1.0f, 1.0f);
                        break;
                    case FOREGROUND_VIBRANCY_MATERIAL_DARK_1 /* 361 */:
                    case BACKGROUND_VIBRANCY_MATERIAL_DARK_1 /* 371 */:
                        shader.setFloatUniform("uSaturation", 50.0f);
                        shader.setIntUniform("uFusion", 2, 5, 2);
                        shader.setFloatUniform("uOpacity", 0.7f, 0.15f, 0.35f);
                        shader.setFloatUniform("uMask_1", 0.0f, 0.0f, 0.0f);
                        shader.setFloatUniform("uMask_2", 0.0f, 0.0f, 0.0f);
                        break;
                    case FOREGROUND_VIBRANCY_MATERIAL_DARK_2 /* 362 */:
                    case BACKGROUND_VIBRANCY_MATERIAL_DARK_2 /* 372 */:
                        shader.setFloatUniform("uSaturation", 50.0f);
                        shader.setIntUniform("uFusion", 0, 5, 0);
                        shader.setFloatUniform("uOpacity", 1.0f, 0.5f, 0.5f);
                        shader.setFloatUniform("uMask_1", 0.2f, 0.2f, 0.2f);
                        shader.setFloatUniform("uMask_2", 1.0f, 1.0f, 1.0f);
                        break;
                }
            }
        }
    }
}
