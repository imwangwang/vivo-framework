package com.vivo.clipboard.remote;

import android.content.ClipData;
import android.net.Uri;
import android.os.PersistableBundle;
import android.text.TextUtils;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class VivoRemoteClipData {
    private static final String TAG = "VivoRemoteClipData";
    protected ClipData mClipData;
    private PersistableBundle mExtras;
    private ArrayList<String> mMimeTypes;
    private long mTimestamp = 0;
    private CharSequence mLabel = "";
    private int mType = -1;
    private String mDeviceId = "";
    private boolean mIsRemote = false;
    private String mDeviceName = "";
    private int mDeviceType = -1;
    private int mLocalDeviceType = -1;
    private String mNickName = "";
    private boolean mDownloadCompleted = false;
    private boolean mP2PChannelEnable = false;
    private ArrayList<Item> mItems = new ArrayList<>();

    public static class ClipMimeType {
        public static final String MIMETYPE_TEXT_HTML = "text/html";
        public static final String MIMETYPE_TEXT_IMAGE = "image/*";
        public static final String MIMETYPE_TEXT_IMAGE_BMP = "image/bmp";
        public static final String MIMETYPE_TEXT_IMAGE_DNG = "image/dng";
        public static final String MIMETYPE_TEXT_IMAGE_GIF = "image/gif";
        public static final String MIMETYPE_TEXT_IMAGE_HEIC = "image/heic";
        public static final String MIMETYPE_TEXT_IMAGE_JPEG = "image/jpeg";
        public static final String MIMETYPE_TEXT_IMAGE_JPG = "image/jpg";
        public static final String MIMETYPE_TEXT_IMAGE_PNG = "image/png";
        public static final String MIMETYPE_TEXT_IMAGE_WBMP = "image/wbmp";
        public static final String MIMETYPE_TEXT_IMAGE_WEBP = "image/webp";
        public static final String MIMETYPE_TEXT_PLAIN = "text/plain";
    }

    public static class ClipType {
        public static final int VIVO_SUP_CLIP_TYPE_HTML = 2;
        public static final int VIVO_SUP_CLIP_TYPE_IMAGE = 4;
        public static final int VIVO_SUP_CLIP_TYPE_INTENT = 32;
        public static final int VIVO_SUP_CLIP_TYPE_MAX = Integer.MIN_VALUE;
        public static final int VIVO_SUP_CLIP_TYPE_MUL_IMAGE = 8;
        public static final int VIVO_SUP_CLIP_TYPE_TEXT = 1;
        public static final int VIVO_SUP_CLIP_TYPE_TEXT_HTML = 3;
        public static final int VIVO_SUP_CLIP_TYPE_UNKNOW = 0;
        public static final int VIVO_SUP_CLIP_TYPE_URI = 16;
    }

    public VivoRemoteClipData(ClipData clipData) {
        this.mClipData = clipData;
        this.mExtras = clipData.getDescription().getExtras();
        initData(clipData);
    }

    private void initData(ClipData clipData) {
        if (this.mExtras != null) {
            this.mDeviceId = this.mExtras.getString("deviceid", this.mDeviceId);
            this.mDeviceName = this.mExtras.getString("devicename", this.mDeviceName);
            this.mType = this.mExtras.getInt("type", this.mType);
            this.mDeviceType = this.mExtras.getInt("devicetype", this.mDeviceType);
            this.mLocalDeviceType = this.mExtras.getInt("localdevicetype", this.mLocalDeviceType);
            this.mNickName = this.mExtras.getString("nickname", this.mNickName);
            this.mIsRemote = this.mExtras.getInt("clipboard_remote", 0) == 1;
            this.mP2PChannelEnable = this.mExtras.getInt("data_from", 0) == 16;
            String[] uris = this.mExtras.getStringArray("uri");
            String[] paths = this.mExtras.getStringArray("path");
            switch (this.mType) {
                case 1:
                    this.mItems.add(new Item(clipData.getItemAt(0).getText()));
                    break;
                case 2:
                    this.mItems.add(new Item(clipData.getItemAt(0).getText(), clipData.getItemAt(0).getHtmlText()));
                    if (uris != null) {
                        for (int i = 0; i < uris.length; i++) {
                            if (!TextUtils.isEmpty(uris[i]) && !TextUtils.isEmpty(paths[i])) {
                                this.mItems.add(new Item(uris[i], paths[i]));
                            }
                            VLog.d(TAG, "html text " + i + " " + uris[i] + " " + paths[i]);
                        }
                        break;
                    }
                    break;
                case 4:
                    if (uris != null) {
                        this.mItems.add(new Item(uris[0], paths[0]));
                        break;
                    }
                    break;
                case 8:
                    if (uris != null) {
                        for (int i2 = 0; i2 < uris.length; i2++) {
                            this.mItems.add(new Item(uris[i2], paths[i2]));
                        }
                        break;
                    }
                    break;
                default:
                    VLog.d(TAG, "init Data Type: " + this.mType + " is not support isRemote:" + this.mIsRemote);
                    break;
            }
        }
    }

    public ClipData getClipData() {
        return this.mClipData;
    }

    public ClipData newClipData() {
        ClipData clipData = null;
        ClipData.Item item = null;
        switch (this.mType) {
            case 1:
                ClipData clipData2 = this.mClipData;
                return clipData2;
            case 2:
                CharSequence text = null;
                String htmlText = null;
                for (int i = 0; i < this.mItems.size(); i++) {
                    if (i == 0) {
                        text = this.mItems.get(i).mText;
                        htmlText = this.mItems.get(i).mHtmlText;
                    } else {
                        RemoteItem remoteItem = this.mItems.get(i).getRemoteItem();
                        if (remoteItem != null && htmlText != null && remoteItem.getSrcUri() != null && remoteItem.getDstUri() != null) {
                            VLog.d(TAG, "html replace: " + remoteItem.getSrcUri() + " " + remoteItem.getDstUri());
                            htmlText = htmlText.replace(remoteItem.getSrcUri(), remoteItem.getDstUri());
                            VLog.d(TAG, "html replace htmlText: " + htmlText);
                        }
                    }
                }
                ClipData.Item item2 = new ClipData.Item(text, htmlText);
                ClipData clipData3 = new ClipData(this.mClipData.getDescription(), item2);
                return clipData3;
            case 4:
                String uri = this.mItems.get(0).getRemoteItem().getDstUri();
                VLog.d(TAG, "Clip Image uri: " + uri);
                if (uri != null) {
                    item = new ClipData.Item(Uri.parse(this.mItems.get(0).getRemoteItem().getDstUri()));
                    VLog.d(TAG, "Clip Image Item: " + item.getUri());
                }
                ClipData clipData4 = new ClipData(this.mClipData.getDescription(), item);
                return clipData4;
            case 8:
                for (int i2 = 0; i2 < this.mItems.size(); i2++) {
                    String uri2 = this.mItems.get(i2).getRemoteItem().getDstUri();
                    VLog.d(TAG, "Clip multi Image uri: " + uri2);
                    if (uri2 != null) {
                        ClipData.Item item3 = new ClipData.Item(Uri.parse(uri2));
                        if (i2 == 0) {
                            clipData = new ClipData(this.mClipData.getDescription(), item3);
                        } else {
                            clipData.addItem(item3);
                        }
                    }
                }
                return clipData;
            default:
                ClipData clipData5 = this.mClipData;
                return clipData5;
        }
    }

    public String getDeviceId() {
        return this.mDeviceId;
    }

    public String getDeviceName() {
        return this.mDeviceName;
    }

    public int getType() {
        return this.mType;
    }

    public int getDeviceType() {
        return this.mDeviceType;
    }

    public int getLocalDeviceType() {
        return this.mLocalDeviceType;
    }

    public boolean isRemote() {
        return this.mIsRemote;
    }

    public boolean isP2PChannelEnable() {
        return this.mP2PChannelEnable;
    }

    public String getNickName() {
        return this.mNickName;
    }

    public ArrayList<Item> getItems() {
        return this.mItems;
    }

    public boolean containUris() {
        return this.mType == 2 ? this.mItems != null && this.mItems.size() > 1 : (this.mItems == null || this.mItems.size() <= 0 || this.mItems.get(0).mRemoteItem == null) ? false : true;
    }

    public void setDownloadState(boolean state) {
        this.mDownloadCompleted = state;
    }

    public boolean getDownloadState() {
        return this.mDownloadCompleted;
    }

    public String toString() {
        StringBuilder b = new StringBuilder(128);
        b.append("VivoRemoteClipData { ");
        toShortString(b);
        b.append(" } ");
        return b.toString();
    }

    public void toShortString(StringBuilder b) {
        b.append(" mDeviceId ='" + this.mDeviceId + '\'');
        b.append(" mDeviceName ='" + this.mDeviceName + '\'');
        b.append(" mType ='" + this.mType + '\'');
        b.append(" mIsRemote ='" + this.mIsRemote + '\'');
        b.append(" mDeviceType ='" + this.mDeviceType + '\'');
        b.append(" mNickName ='" + this.mNickName + '\'');
        b.append(" mDownloadCompleted ='" + this.mDownloadCompleted + '\'');
        b.append(" mP2PChannelEnable ='" + this.mP2PChannelEnable + '\'');
        if (this.mItems.size() > 0) {
            for (int i = 0; i < this.mItems.size(); i++) {
                b.append(" mItems ='" + this.mItems.get(i).toString() + '\'');
            }
        } else {
            b.append(" mItems =' size is zero '");
        }
        b.append(" mClipData = " + (this.mClipData != null ? this.mClipData.toString() : " null ") + '\'');
    }

    public static class Item {
        private String mHtmlText;
        private RemoteItem mRemoteItem;
        private CharSequence mText;

        public Item(CharSequence text) {
            this.mText = text;
            this.mHtmlText = null;
            this.mRemoteItem = null;
        }

        public Item(CharSequence text, String htmlText) {
            this.mText = text;
            this.mHtmlText = htmlText;
            this.mRemoteItem = null;
        }

        public Item(String srcUri, String srcPath) {
            this.mText = null;
            this.mHtmlText = null;
            this.mRemoteItem = new RemoteItem(srcUri, srcPath);
        }

        public CharSequence getText() {
            return this.mText;
        }

        public String getHtmlText() {
            return this.mHtmlText;
        }

        public RemoteItem getRemoteItem() {
            return this.mRemoteItem;
        }

        public void setRemoteItem(RemoteItem remoteItem) {
            this.mRemoteItem = remoteItem;
        }

        public String toString() {
            StringBuilder b = new StringBuilder(128);
            b.append("Item { ");
            b.append(" mText ='" + ((Object) this.mText) + '\'');
            b.append(" mHtmlText ='" + this.mHtmlText + '\'');
            b.append(" mRemoteItems = [");
            if (this.mRemoteItem == null) {
                b.append(" null ");
            } else {
                b.append(this.mRemoteItem.toString() + ",");
            }
            b.append(" ]");
            return b.toString();
        }
    }

    public static class RemoteItem {
        private String mDstPath;
        private String mDstUri;
        private String mSpotPath;
        private String mSrcPath;
        private String mSrcUri;

        public RemoteItem() {
        }

        public RemoteItem(String srcUri, String srcPath) {
            this.mSrcUri = srcUri;
            this.mSrcPath = srcPath;
        }

        public String getSrcUri() {
            return this.mSrcUri;
        }

        public void setSrcUri(String uri) {
            this.mSrcUri = uri;
        }

        public String getSrcPath() {
            return this.mSrcPath;
        }

        public void setSrcPath(String path) {
            this.mSrcPath = path;
        }

        public String getSpotPath() {
            return this.mSpotPath;
        }

        public void setSpotPath(String path) {
            this.mSpotPath = path;
        }

        public String getDstUri() {
            return this.mDstUri;
        }

        public void setDstUri(String uri) {
            this.mDstUri = uri;
        }

        public String getDstPath() {
            return this.mDstPath;
        }

        public void setDstPath(String path) {
            this.mDstPath = path;
        }

        public String toString() {
            StringBuilder b = new StringBuilder(128);
            b.append("RemoteItem { ");
            b.append(" mSrcUri ='" + this.mSrcUri + '\'');
            b.append(" mSrcPath ='" + this.mSrcPath + '\'');
            b.append(" mSpotPath ='" + this.mSpotPath + '\'');
            b.append(" mDstPath ='" + this.mDstPath + '\'');
            b.append(" mDstUri ='" + this.mDstUri + '\'');
            return b.toString();
        }
    }
}
