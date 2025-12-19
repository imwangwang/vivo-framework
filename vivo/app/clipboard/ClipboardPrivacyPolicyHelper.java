package vivo.app.clipboard;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.widget.IVigourTierConfig;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import vivo.app.clipboard.VivoClipboardPrivacyPolicy;

/* loaded from: classes.dex */
public class ClipboardPrivacyPolicyHelper {
    private static final String JSON_LABEL_CLASSNAME = "className";
    private static final String JSON_LABEL_PKGNAME = "pkgName";
    private static final String JSON_LABEL_RULE = "rule";
    private static final String JSON_LABEL_SWITCH = "isopen";
    private static final String JSON_LABEL_TYPE = "type";
    private static final String JSON_LABEL_VERSION = "versionid";
    Context mContext;
    private static final Uri PRIVACY_SWITCH_URI = Uri.parse("content://com.iqoo.secure.provider.secureprovider/clip_privacy_switch_table");
    private static final Uri PRIVACY_RULE_URI = Uri.parse("content://com.iqoo.secure.provider.secureprovider/clip_privacy_rule_table");
    private static final Uri PRIVACY_VERSION_URI = Uri.parse("content://com.iqoo.secure.provider.secureprovider/clip_privacy_rule_version_table");
    private String TAG = "ClipboardPrivacyPolicyHelper";
    private boolean mVivoClipboardPrivacyEnable = IVigourTierConfig.CLIPBOARD_PRIVACY_ENABLE;

    public ClipboardPrivacyPolicyHelper(Context context) {
        this.mContext = context;
    }

    public VivoClipboardPrivacyPolicy queryPrivacyPolicy() {
        if (!this.mVivoClipboardPrivacyEnable) {
            return null;
        }
        Cursor cursor = null;
        VivoClipboardPrivacyPolicy tempVivoClipboardPrivacy = null;
        try {
            try {
                cursor = this.mContext.getContentResolver().query(PRIVACY_RULE_URI, null, null, null);
                if (cursor != null) {
                    tempVivoClipboardPrivacy = new VivoClipboardPrivacyPolicy();
                    while (cursor.moveToNext()) {
                        VivoClipboardPrivacyPolicy.PrivacyPolicyBean privacyPolicyBean = new VivoClipboardPrivacyPolicy.PrivacyPolicyBean();
                        privacyPolicyBean.setRule(cursor.getString(cursor.getColumnIndex(JSON_LABEL_RULE)));
                        privacyPolicyBean.setPkgName(cursor.getString(cursor.getColumnIndex(JSON_LABEL_PKGNAME)));
                        privacyPolicyBean.setClassName(cursor.getString(cursor.getColumnIndex(JSON_LABEL_CLASSNAME)));
                        privacyPolicyBean.setType(cursor.getInt(cursor.getColumnIndex("type")));
                        tempVivoClipboardPrivacy.addToRules(privacyPolicyBean);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                if (cursor != null) {
                }
            }
            return tempVivoClipboardPrivacy;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    public boolean queryPrivacySwitch() {
        if (!this.mVivoClipboardPrivacyEnable) {
            return false;
        }
        Cursor cursor = null;
        boolean result = false;
        int isopen = 0;
        try {
            try {
                cursor = this.mContext.getContentResolver().query(PRIVACY_SWITCH_URI, null, null, null);
                if (cursor != null) {
                    while (cursor.moveToNext()) {
                        isopen = cursor.getInt(cursor.getColumnIndex(JSON_LABEL_SWITCH));
                    }
                    result = isopen == 1;
                }
            } catch (Exception e) {
                e.printStackTrace();
                if (cursor != null) {
                }
            }
            return result;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    public int queryPrivacyVersion() {
        if (!this.mVivoClipboardPrivacyEnable) {
            return 0;
        }
        Cursor cursor = null;
        int version = DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS;
        try {
            try {
                cursor = this.mContext.getContentResolver().query(PRIVACY_VERSION_URI, null, null, null);
                if (cursor != null) {
                    while (cursor.moveToNext()) {
                        version = cursor.getInt(cursor.getColumnIndex(JSON_LABEL_VERSION));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                if (cursor != null) {
                }
            }
            return version;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }
}
