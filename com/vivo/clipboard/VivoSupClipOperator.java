package com.vivo.clipboard;

import android.content.ClipData;
import android.content.ClipDescription;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class VivoSupClipOperator {
    private static final String TAG;

    static {
        TAG = VivoSupClipConstans.DEBUG ? VivoSupClipConstans.TAG : "VivoSupClipOperator";
    }

    public static VivoSupClipData checkClipData(ClipData clipData) {
        VivoSupClipData supClipData = null;
        if (clipData != null) {
            clipData.getItemCount();
            ClipDescription clipDescription = clipData.getDescription();
            if (clipDescription.getMimeTypeCount() > 0) {
                ArrayList<String> mimeTypes = new ArrayList<>();
                for (int i = 0; i < clipDescription.getMimeTypeCount(); i++) {
                    mimeTypes.add(clipDescription.getMimeType(i));
                }
                int i2 = checkMimeType(mimeTypes);
                switch (i2) {
                    case 1:
                        supClipData = new VivoSupTextClipData(1);
                        break;
                    case 2:
                    case 3:
                        supClipData = new VivoSupHtmlClipData(2);
                        break;
                    case 4:
                        if (clipData.getItemCount() == 1) {
                            supClipData = new VivoSupImageClipData(4);
                            break;
                        } else if (clipData.getItemCount() > 1) {
                            supClipData = new VivoSupMulImageClipData(8);
                            break;
                        }
                        break;
                    default:
                        if (VivoSupClipConstans.DEBUG) {
                            StringBuilder b = new StringBuilder(128);
                            for (int i3 = 0; i3 < clipDescription.getMimeTypeCount(); i3++) {
                                b.append(' ');
                                b.append(clipDescription.getMimeType(i3));
                            }
                            VLog.d(TAG, "Transform clipdata to vivosupclipdata mimetype is not support: " + mimeTypes + " " + b.toString());
                            break;
                        }
                        break;
                }
                if (supClipData != null) {
                    supClipData.setClipData(clipData);
                }
            }
        }
        return supClipData;
    }

    public static int checkMimeType(ArrayList<String> mMimeTypes) {
        if (mMimeTypes == null || mMimeTypes.size() <= 0) {
            return 0;
        }
        int result = 0;
        for (int i = 0; i < mMimeTypes.size(); i++) {
            if (ClipDescription.compareMimeTypes(mMimeTypes.get(i), "text/plain")) {
                result |= 1;
            } else if (ClipDescription.compareMimeTypes(mMimeTypes.get(i), "text/html")) {
                result |= 2;
            } else if (ClipDescription.compareMimeTypes(mMimeTypes.get(i), "image/*")) {
                result |= 4;
            } else {
                result |= Integer.MIN_VALUE;
            }
        }
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "Operate check mimeType result: " + result);
        }
        return result;
    }
}
