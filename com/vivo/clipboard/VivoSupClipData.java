package com.vivo.clipboard;

import android.content.ClipData;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Binder;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.PersistableBundle;
import android.os.UserHandle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Size;
import android.util.TimeUtils;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.common.utils.VLog;
import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Random;

/* loaded from: classes.dex */
public abstract class VivoSupClipData implements Parcelable {
    public static final Parcelable.Creator<VivoSupClipData> CREATOR = new Parcelable.Creator<VivoSupClipData>() { // from class: com.vivo.clipboard.VivoSupClipData.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VivoSupClipData createFromParcel(Parcel source) {
            return VivoSupClipDataFactory.createVivoSupClipData(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VivoSupClipData[] newArray(int size) {
            return new VivoSupClipData[size];
        }
    };
    public static final int PFLAG_LOCKED = 1;
    public static final int PFLAG_VEDIO = 4;
    public static final int PFLAG_XSAPCE = 2;
    public static final int STATE_ON_FROM_DB = 1;
    public static final int STATE_ON_FROM_USER = 0;
    private static final int S_CLIPDATA_DEADLINE = 3600000;
    private static final String TAG = "VivoSupClipData";
    private long mCallingUid;
    protected ClipData mClipData;
    private String mClipId;
    private PersistableBundle mExtras;
    private int mInitState;
    private boolean mIsLoaded;
    private CharSequence mLabel;
    private ArrayList<String> mMimeTypes;
    private int mPrivateFlag;
    private String mThumbnailPath;
    private long mTimestamp;
    private int mType;
    private int mUserId;

    public static class ClipLabel {
        public static final String VIVO_SUP_CLIP_LABEL_NONE = "none";
    }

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

    public abstract boolean equals(Object obj);

    public abstract ClipData getClipDataInternal();

    protected abstract void onDelete();

    protected abstract void onLoad();

    protected abstract void onSave();

    public abstract void readFromParcel(Parcel parcel);

    public VivoSupClipData(int type) {
        this.mPrivateFlag = 0;
        this.mTimestamp = 0L;
        this.mLabel = "";
        this.mClipData = null;
        this.mIsLoaded = false;
        this.mThumbnailPath = "";
        this.mInitState = 0;
        this.mCallingUid = Binder.getCallingUid();
        this.mTimestamp = System.currentTimeMillis();
        this.mType = type;
        this.mClipId = createClipUniqueId();
    }

    public VivoSupClipData(Parcel in) {
        this.mPrivateFlag = 0;
        this.mTimestamp = 0L;
        this.mLabel = "";
        this.mClipData = null;
        this.mIsLoaded = false;
        this.mThumbnailPath = "";
        this.mInitState = 0;
        this.mCallingUid = in.readLong();
        this.mUserId = in.readInt();
        this.mClipId = in.readString();
        this.mTimestamp = in.readLong();
        this.mType = in.readInt();
        this.mLabel = in.readCharSequence();
        this.mMimeTypes = in.createStringArrayList();
        this.mClipData = (ClipData) in.readParcelable(ClipData.class.getClassLoader());
        this.mIsLoaded = ((Boolean) in.readValue(Boolean.class.getClassLoader())).booleanValue();
        this.mThumbnailPath = in.readString();
        this.mExtras = in.readPersistableBundle();
        this.mInitState = in.readInt();
        this.mPrivateFlag = in.readInt();
        Log.d("ssss", "VivoSupClipData mType: " + this.mType);
    }

    private String createClipUniqueId() {
        int id = hashCode();
        StringBuilder b = new StringBuilder(128);
        Random rand = new Random();
        Calendar calendar = Calendar.getInstance();
        b.append(id);
        b.append(this.mType);
        b.append(calendar.get(1));
        b.append(calendar.get(2) + 1);
        b.append(calendar.get(5));
        b.append(calendar.get(10));
        b.append(calendar.get(12));
        b.append(calendar.get(13));
        b.append(calendar.get(14));
        b.append(rand.nextInt(calendar.get(14) + 1));
        return b.toString();
    }

    public CharSequence getLabel() {
        return this.mLabel;
    }

    public void setLabel(CharSequence label) {
        this.mLabel = label;
    }

    public long getCallingUid() {
        return this.mCallingUid;
    }

    public void setCallingUid(long uid) {
        this.mCallingUid = uid;
    }

    public int getUserId() {
        return this.mUserId;
    }

    public void setUserId(int userId) {
        this.mUserId = userId;
    }

    public String getClipId() {
        return this.mClipId;
    }

    public void setClipId(String clipId) {
        this.mClipId = clipId;
    }

    public int getType() {
        return this.mType;
    }

    public void setType(int type) {
        this.mType = type;
    }

    public long getTimestamp() {
        return this.mTimestamp;
    }

    public void setTimestamp(long timeStamp) {
        this.mTimestamp = timeStamp;
    }

    public boolean getIsLocked() {
        return (this.mPrivateFlag & 1) == 1;
    }

    public void setIsLocked(boolean isLocked) {
        if (isLocked) {
            this.mPrivateFlag |= 1;
        } else {
            this.mPrivateFlag &= -2;
        }
    }

    public void toggleLockedState() {
        setIsLocked(!getIsLocked());
    }

    public boolean getIsLoaded() {
        return this.mIsLoaded;
    }

    public void setIsLoaded(boolean isLoading) {
        this.mIsLoaded = isLoading;
    }

    public boolean getXSpace() {
        return (this.mPrivateFlag & 2) == 2;
    }

    public void setXSpace(boolean xsapce) {
        if (xsapce) {
            this.mPrivateFlag |= 2;
        } else {
            this.mPrivateFlag &= -3;
        }
    }

    public boolean isDeadline() {
        long currentTime = System.currentTimeMillis();
        if (VivoClipboardDebugConfig.DEBUG) {
            VLog.d(TAG, "dead line current - timeStamp: " + (currentTime - this.mTimestamp) + " oldTimestamp:" + this.mTimestamp + " currentTime:" + currentTime);
        }
        if (currentTime - this.mTimestamp >= 3600000) {
            return true;
        }
        return false;
    }

    public String getThumbnailPath() {
        return this.mThumbnailPath;
    }

    public void setThumbnailPath(String thumnailPath) {
        this.mThumbnailPath = thumnailPath;
    }

    public void setContainVideo(boolean video) {
        if (video) {
            this.mPrivateFlag |= 4;
        } else {
            this.mPrivateFlag &= -5;
        }
    }

    public boolean getContainVideo() {
        return (this.mPrivateFlag & 4) == 4;
    }

    public void setPrivateFlag(int pflag) {
        this.mPrivateFlag = pflag;
    }

    public int getPrivateFlag() {
        return this.mPrivateFlag;
    }

    @Deprecated
    public void loadThumbnailAndSave(Uri uri) {
        Context context = VivoSupClipboardController.getInstance().getContext();
        Bitmap bitmap = VivoFileHelper.loadThumbnail(context, uri, new Size(300, 600));
        if (bitmap == null) {
            VivoFileHelper.loadThumbnail(context.createContextAsUser(UserHandle.of(10), 0), uri, new Size(300, 600));
        }
    }

    @Deprecated
    public void loadThumbnailAndSave(Uri uri, int userId) {
        if (VivoClipboardDebugConfig.DEBUG) {
            VLog.d(TAG, "loadThumbnailAndSave urerId: " + userId);
        }
        Context context = VivoSupClipboardController.getInstance().getContext().createContextAsUser(UserHandle.of(userId), 0);
        Bitmap bitmap = VivoFileHelper.loadThumbnail(context, uri, new Size(300, 600));
        if (bitmap != null) {
            String base64Data = VivoFileHelper.bitmapToBase64(bitmap);
            String thumbnailFold = "data/data/android/vivosupclipboard/" + this.mClipId;
            boolean mkdir = false;
            try {
                File dirThumbnail = new File(thumbnailFold);
                if (!dirThumbnail.exists()) {
                    mkdir = dirThumbnail.mkdirs();
                }
                if (VivoClipboardDebugConfig.DEBUG) {
                    VLog.d(TAG, "Create thumbnail base64Data: " + (base64Data != null ? " not null" : " null") + " mkdir:" + mkdir);
                }
                if (base64Data != null) {
                    this.mThumbnailPath = thumbnailFold + VivoRemoteClipConstans.UNIX_SEPARATOR + VivoSupClipConstans.VIVO_SUP_CLIPBOARD_THUMBNAIL;
                    VivoFileHelper.saveBase64File(this.mThumbnailPath, base64Data);
                }
            } catch (Exception e) {
                if (VivoClipboardDebugConfig.DEBUG) {
                    VLog.d(TAG, "Create thumbnail dir error : " + e.getMessage());
                }
            }
        }
    }

    public int getInitState() {
        return this.mInitState;
    }

    public void setInitState(int state) {
        this.mInitState = state;
    }

    public void setMimeTypes(String[] mimeTypes) {
        if (this.mMimeTypes == null) {
            this.mMimeTypes = new ArrayList<>();
        }
        for (String mimeType : mimeTypes) {
            if (!this.mMimeTypes.contains(mimeType)) {
                this.mMimeTypes.add(mimeType);
            }
        }
    }

    public void setMimeTypes(String mimeType) {
        if (this.mMimeTypes == null) {
            this.mMimeTypes = new ArrayList<>();
        }
        this.mMimeTypes.add(mimeType);
    }

    public ArrayList<String> getMimeTypes() {
        if (this.mMimeTypes == null) {
            this.mMimeTypes = new ArrayList<>();
        }
        return this.mMimeTypes;
    }

    public PersistableBundle getExtras() {
        return this.mExtras;
    }

    public void setExtras(PersistableBundle extras) {
        this.mExtras = new PersistableBundle(extras);
    }

    public ClipData getClipData() {
        return getClipDataInternal();
    }

    public void setClipData(ClipData clipData) {
        this.mClipData = clipData;
        if (this.mClipData != null && this.mClipData.isXSpaceClip()) {
            setXSpace(true);
        } else {
            setXSpace(false);
        }
    }

    public ClipData ganerateRemoteStyleClipData() {
        return getClipDataInternal();
    }

    public void insertContent() {
    }

    public void deleteContent() {
    }

    public Bitmap getThumbnail() {
        if (this.mThumbnailPath != null) {
            return VivoFileHelper.readToBitmap(this.mThumbnailPath);
        }
        return null;
    }

    public Bitmap loadThumbnail(Context context) {
        return null;
    }

    public String getThumbnailType(Context context) {
        return null;
    }

    public Uri getThumbnailUri() {
        return null;
    }

    public String getThumbnailUriStr() {
        return null;
    }

    public String getUriType(Context context, Uri uri) {
        if (uri == null) {
            return null;
        }
        String type = VivoFileHelper.getType(context, uri);
        return type;
    }

    public void load() {
        onLoad();
    }

    public void save() {
        onSave();
    }

    public void delete() {
        onDelete();
    }

    public boolean contians(String authority) {
        return false;
    }

    public void setClipData(String[] mimeType, ClipData.Item item) {
        ClipData clipData;
        CharSequence label = getLabel();
        if (TextUtils.isEmpty(label)) {
            clipData = new ClipData(ClipLabel.VIVO_SUP_CLIP_LABEL_NONE, mimeType, item);
        } else if (this.mMimeTypes == null) {
            clipData = new ClipData(label, mimeType, item);
        } else {
            ArrayList<String> arrayList = this.mMimeTypes;
            String[] mimeTypes = (String[]) arrayList.toArray(new String[arrayList.size()]);
            clipData = new ClipData(label, mimeTypes, item);
        }
        this.mClipData = clipData;
    }

    public String toString() {
        StringBuilder b = new StringBuilder(128);
        b.append("VivoSupClipData { ");
        toShortString(b);
        return b.toString();
    }

    public void toShortString(StringBuilder b) {
        b.append(" mCallingUid ='" + this.mCallingUid + '\'');
        b.append(" mUserId ='" + this.mUserId + '\'');
        b.append(" mClipId ='" + this.mClipId + '\'');
        b.append(" mTimestamp = '" + this.mTimestamp + '\'');
        b.append('<');
        b.append(TimeUtils.logTimeOfDay(this.mTimestamp));
        b.append('>');
        b.append(" mType = '" + this.mType + '\'');
        b.append(" mLabel = '" + ((Object) this.mLabel) + '\'');
        b.append(" mMimeTypes = '");
        if (this.mMimeTypes != null) {
            int size = this.mMimeTypes.size();
            for (int i = 0; i < size; i++) {
                b.append(this.mMimeTypes.get(i));
                b.append(' ');
            }
        }
        b.append('\'');
        b.append(" IsLocked: '" + getIsLocked() + '\'');
        b.append(" mIsLoaded: '" + this.mIsLoaded + '\'');
        b.append(" mThumbnailPath: '" + this.mThumbnailPath + '\'');
        b.append(" ContainVideo: '" + getContainVideo() + '\'');
        b.append(" XSpace: '" + getXSpace() + '\'');
        if (this.mExtras != null) {
            b.append(' ');
            b.append(this.mExtras.toString());
        }
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(this.mCallingUid);
        dest.writeInt(this.mUserId);
        dest.writeString(this.mClipId);
        dest.writeLong(this.mTimestamp);
        dest.writeInt(this.mType);
        dest.writeCharSequence(this.mLabel);
        dest.writeStringList(this.mMimeTypes);
        dest.writeParcelable(this.mClipData, flags);
        dest.writeValue(Boolean.valueOf(this.mIsLoaded));
        dest.writeString(this.mThumbnailPath);
        dest.writePersistableBundle(this.mExtras);
        dest.writeInt(this.mInitState);
        dest.writeInt(this.mPrivateFlag);
    }

    public CharSequence getClipDataText() {
        if (getType() != 1) {
            return null;
        }
        StringBuffer text = new StringBuffer();
        for (int i = 0; i < this.mClipData.getItemCount(); i++) {
            CharSequence temp = this.mClipData.getItemAt(i).getText();
            text.append(temp);
        }
        return text;
    }

    public ArrayList<Uri> getClipboardUriList() {
        if (getType() != 4 && getType() != 8) {
            return null;
        }
        ArrayList<Uri> uriList = new ArrayList<>();
        if (getType() == 4) {
            uriList.add(this.mClipData.getItemAt(0).getUri());
        } else {
            for (int i = 0; i < this.mClipData.getItemCount(); i++) {
                if (this.mClipData.getItemAt(i).getUri() != null) {
                    uriList.add(this.mClipData.getItemAt(i).getUri());
                }
            }
        }
        int i2 = uriList.size();
        if (i2 != 0) {
            return uriList;
        }
        return null;
    }

    public boolean isGifImg() {
        if (this.mClipData != null && this.mClipData.getDescription().hasMimeType("image/gif")) {
            return true;
        }
        return false;
    }
}
