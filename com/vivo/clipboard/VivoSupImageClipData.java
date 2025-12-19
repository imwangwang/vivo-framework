package com.vivo.clipboard;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Parcel;
import android.util.Size;
import com.vivo.clipboard.database.VivoSupClipDbDaoWrap;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VivoSupImageClipData extends VivoSupClipData {
    private static final String TAG;
    private String mImagePath;
    private Uri mUri;
    private String mUriStr;

    static {
        TAG = VivoSupClipConstans.DEBUG ? VivoSupClipConstans.TAG : "VivoSupImageClipData";
    }

    public VivoSupImageClipData(int type) {
        super(type);
        this.mUri = null;
        this.mUriStr = "";
        this.mImagePath = "";
    }

    public VivoSupImageClipData(Parcel in) {
        super(in);
        this.mUri = null;
        this.mUriStr = "";
        this.mImagePath = "";
        readFromParcel(in);
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public ClipData getClipDataInternal() {
        if (this.mClipData == null) {
            setClipData();
        }
        return this.mClipData;
    }

    private void setClipData() {
        if (this.mUri != null) {
            setClipData(new String[]{"image/*"}, new ClipData.Item(this.mUri));
        } else if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "Image Clip Data don't have Uri!");
        }
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    protected void onLoad() {
        VLog.d(TAG, "sup Image clip onload State:" + getInitState());
        if (getInitState() == 0) {
            ClipData clipData = getClipData();
            if (clipData != null) {
                ClipDescription description = clipData.getDescription();
                if (description.getLabel() != null) {
                    setLabel(description.getLabel());
                }
                for (int i = 0; i < description.getMimeTypeCount(); i++) {
                    setMimeTypes(description.getMimeType(i));
                }
                ClipData.Item item = clipData.getItemAt(0);
                this.mUri = item.getUri();
                if (this.mUri != null) {
                    this.mUriStr = this.mUri.toString();
                    loadThumbnailAndSave(this.mUri);
                }
                setIsLoaded(true);
                return;
            }
            return;
        }
        getInitState();
    }

    public Uri getUri() {
        return this.mUri;
    }

    public void setUri(Uri uri) {
        this.mUri = uri;
        this.mUriStr = this.mUri.toString();
    }

    public String getUriStr() {
        return this.mUriStr;
    }

    public void setUriStr(String uri) {
        this.mUriStr = uri;
        this.mUri = Uri.parse(uri);
    }

    public String getImagePath() {
        return this.mImagePath;
    }

    public void setImagePath(String path) {
        this.mImagePath = path;
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public Bitmap loadThumbnail(Context context) {
        if (this.mUri == null) {
            return null;
        }
        Bitmap bitmap = VivoFileHelper.loadThumbnail(context, this.mUri, new Size(300, 600));
        return bitmap;
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public String getThumbnailType(Context context) {
        if (this.mUri != null) {
            return getUriType(context, this.mUri);
        }
        return null;
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public Uri getThumbnailUri() {
        if (this.mUri != null) {
            return this.mUri;
        }
        return null;
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public String getThumbnailUriStr() {
        if (getThumbnailUri() != null) {
            return getThumbnailUri().toString();
        }
        return null;
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    protected void onSave() {
        VivoSupClipDbDaoWrap dao = new VivoSupClipDbDaoWrap(VivoSupClipboardController.getInstance().getContext());
        dao.save(this);
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    protected void onDelete() {
        VivoSupClipDbDaoWrap dao = new VivoSupClipDbDaoWrap(VivoSupClipboardController.getInstance().getContext());
        dao.delete(getClipId());
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public boolean equals(Object o) {
        if (o != null && (o instanceof VivoSupImageClipData)) {
            VivoSupImageClipData oo = (VivoSupImageClipData) o;
            String oUriStr = oo.getUriStr();
            if (this.mUriStr != null && oUriStr != null && this.mUriStr.equals(oUriStr)) {
                return true;
            }
            return false;
        }
        return false;
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public boolean contians(String cpiAuthority) {
        if (this.mUri != null && cpiAuthority != null) {
            String authority = this.mUri.getAuthority();
            if (cpiAuthority.equals(authority)) {
                return true;
            }
            return false;
        }
        return false;
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public String toString() {
        StringBuilder b = new StringBuilder(128);
        b.append("VivoSupImageClipData { ");
        toShortString(b);
        b.append(" } ");
        return b.toString();
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public void toShortString(StringBuilder b) {
        super.toShortString(b);
        b.append(" mUri='" + this.mUri + '\'');
        b.append(" mUriStr='" + this.mUriStr + '\'');
        b.append(" mImagePath='" + this.mImagePath + '\'');
    }

    @Override // com.vivo.clipboard.VivoSupClipData, android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // com.vivo.clipboard.VivoSupClipData, android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(4);
        super.writeToParcel(dest, flags);
        dest.writeParcelable(this.mUri, flags);
        dest.writeString(this.mUriStr);
        dest.writeString(this.mImagePath);
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public void readFromParcel(Parcel in) {
        this.mUri = (Uri) in.readParcelable(Uri.class.getClassLoader());
        this.mUriStr = in.readString();
        this.mImagePath = in.readString();
    }
}
