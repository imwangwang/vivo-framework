package com.vivo.smartmultiwindow;

import android.R;
import android.content.Context;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Toast;
import android.widget.ToastPresenter;
import com.android.internal.telephony.VivoRILConstants;

/* loaded from: classes.dex */
public class VivoMultiWindowToast {
    public static final int TIME_LONG = 5000;
    public static final int TIME_SHORT = 2000;

    public static View showToast(Context context, int resId) {
        return showToast(context, context.getResources().getText(resId));
    }

    public static View showToast(Context context, CharSequence text) {
        return showToast(context, text, 2000);
    }

    public static View showToast(Context context, CharSequence text, int time) {
        View view = ToastPresenter.getTextToastView(context, text);
        if (view == null) {
            view = Toast.makeText(context, text, 0).getView();
        }
        if (view == null) {
            Toast.makeText(context, text, time).show();
            return null;
        }
        WindowManager.LayoutParams params = new WindowManager.LayoutParams();
        params.height = -2;
        params.width = -2;
        params.format = -3;
        params.windowAnimations = R.style.Animation.Toast;
        params.type = VivoRILConstants.RIL_REQUEST_QUERY_AVAILABLE_NETWORKS_WITH_ACT;
        params.setTitle("VivoMultiWindowToast");
        params.flags = 152;
        params.y = context.getResources().getDimensionPixelSize(17105747);
        params.gravity = context.getResources().getInteger(R.integer.config_veryLongPressOnPowerBehavior);
        try {
            final WindowManager wndMgr = (WindowManager) context.getSystemService("window");
            wndMgr.addView(view, params);
            view.setTag("show");
            final View finalView = view;
            view.postDelayed(new Runnable() { // from class: com.vivo.smartmultiwindow.VivoMultiWindowToast.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        Object tag = finalView.getTag();
                        if (tag != null) {
                            finalView.setTag(null);
                            wndMgr.removeViewImmediate(finalView);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }, time);
        } catch (Exception e) {
            Log.e("VivoMultiWindowToast", "show(), addView error. e = " + e);
        }
        return view;
    }

    public static void hideToast(View view) {
        if (view == null) {
            return;
        }
        try {
            WindowManager wndMgr = (WindowManager) view.getContext().getSystemService("window");
            view.setTag(null);
            wndMgr.removeViewImmediate(view);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
