package com.vivo.common.utils;

import android.media.MediaFile;
import android.webkit.MimeTypeMap;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;

/* loaded from: classes.dex */
public class VivoFileMimeType {
    public static String getMimeType(String path) {
        int lastDot;
        MediaFile.MediaFileType mft;
        if (path == null || path.length() <= 0 || (lastDot = path.lastIndexOf(".")) < 0 || lastDot >= path.length() - 1 || (mft = MediaFile.getFileType(path)) == null) {
            return null;
        }
        String ret = mft.mimeType;
        return ret;
    }

    public static String getGeneriMimeTypeFromExtension(String extension) {
        String preType;
        int intType = MediaFile.getFileTypeForMimeType(getMimeType("a." + extension));
        if (MediaFile.isImageFileType(intType)) {
            return "image/*";
        }
        if (MediaFile.isAudioFileType(intType)) {
            return "audio/*";
        }
        if (MediaFile.isVideoFileType(intType)) {
            return "video/*";
        }
        String type = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension);
        if (type != null && type.length() > 0 && (preType = type.substring(0, type.indexOf(VivoRemoteClipConstans.UNIX_SEPARATOR))) != null && preType.length() > 0) {
            if (preType.equals("video") || preType.equals("audio") || preType.equals("image")) {
                return null;
            }
            return type;
        }
        return type;
    }
}
