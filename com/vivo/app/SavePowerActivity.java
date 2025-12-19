package com.vivo.app;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.FtBuild;
import android.os.SystemProperties;
import android.view.View;

/* loaded from: classes.dex */
public class SavePowerActivity extends Activity {
    private static final boolean OS4_0;

    static {
        OS4_0 = "Funtouch".equalsIgnoreCase(FtBuild.getOsName()) && FtBuild.getRomVersion() >= 14.0f;
    }

    /* JADX WARN: Removed duplicated region for block: B:94:0x01ac  */
    /* JADX WARN: Removed duplicated region for block: B:96:0x01b0  */
    /* JADX WARN: Removed duplicated region for block: B:98:0x01da  */
    @Override // android.app.Activity
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void startActivityForResult(android.content.Intent r21, int r22, android.os.Bundle r23) {
        /*
            Method dump skipped, instructions count: 552
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.app.SavePowerActivity.startActivityForResult(android.content.Intent, int, android.os.Bundle):void");
    }

    @Override // android.app.Activity, android.content.ContextWrapper, android.content.Context
    public void startActivity(Intent intent) {
        boolean save_power_mode = SystemProperties.getBoolean("sys.super_power_save", false);
        if (save_power_mode) {
            getPackageName();
            String action = intent.getAction();
            String schema = intent.getScheme();
            ComponentName cn = intent.getComponent();
            if (cn == null) {
                if (action.equals("android.intent.action.SENDTO") && schema != null && schema.equals("smsto")) {
                    intent.setClassName("com.android.mms", "com.android.mms.ui.ComposeMessageActivity");
                } else if (action.equals("android.intent.action.DIAL") && schema != null && schema.equals("tel")) {
                    if (isContactsPackage()) {
                        intent.setClassName("com.android.contacts", "com.android.contacts.BBKTwelveKeyDialer");
                    } else {
                        intent.setClassName("com.android.dialer", "com.android.dialer.BBKTwelveKeyDialer");
                    }
                }
            }
        }
        super.startActivity(intent);
    }

    @Override // android.app.Activity
    public boolean onCreateThumbnail(Bitmap outBitmap, Canvas canvas) {
        View mDecor = getWindow().getDecorView();
        if (outBitmap != null && !outBitmap.isRecycled() && canvas != null && mDecor != null) {
            canvas.setBitmap(outBitmap);
            mDecor.draw(canvas);
            canvas.setBitmap(null);
            return true;
        }
        return false;
    }

    private boolean isContactsPackage() {
        return "PD2170".equals(FtBuild.getProductName()) || ((double) FtBuild.getRomVersion()) >= 14.0d;
    }

    private boolean isNonStartActivityByViewAction(String action, String schema, String mimeType) {
        if (!"android.intent.action.VIEW".equals(action) || schema == null) {
            return false;
        }
        if (OS4_0) {
            if (schema.equals("content") && (mimeType == null || !mimeType.equals("vnd.android.cursor.item/contact"))) {
                return true;
            }
        } else if (schema.equals("http") || ((schema.equals("content") && (mimeType == null || !mimeType.equals("vnd.android.cursor.item/contact"))) || schema.equals("mailto"))) {
            return true;
        }
        return false;
    }
}
