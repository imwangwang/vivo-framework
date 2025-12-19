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
import java.util.ArrayList;
import java.util.Iterator;

/* loaded from: classes.dex */
public class VivoSupMulImageClipData extends VivoSupClipData {
    private static final String TAG;
    private ArrayList<String> mImagePaths;
    private ArrayList<String> mUriStrs;
    private ArrayList<Uri> mUris;

    static {
        TAG = VivoSupClipConstans.DEBUG ? VivoSupClipConstans.TAG : "VivoSupMulImageClipData";
    }

    public VivoSupMulImageClipData(int type) {
        super(type);
        this.mUris = new ArrayList<>();
        this.mUriStrs = new ArrayList<>();
        this.mImagePaths = new ArrayList<>();
    }

    public VivoSupMulImageClipData(Parcel in) {
        super(in);
        this.mUris = new ArrayList<>();
        this.mUriStrs = new ArrayList<>();
        this.mImagePaths = new ArrayList<>();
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
        if (this.mUris != null && this.mUris.size() > 0) {
            setClipData(new String[]{"image/*"}, new ClipData.Item(this.mUris.get(0)));
            if (this.mUris.size() > 1 && this.mClipData != null) {
                for (int i = 1; i < this.mUris.size(); i++) {
                    this.mClipData.addItem(new ClipData.Item(this.mUris.get(i)));
                }
                return;
            }
            return;
        }
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "MulImage Clip Data don't have Uri!");
        }
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    protected void onLoad() {
        VLog.d(TAG, "sup mulImage clip onload State:" + getInitState());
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
                initClipDataUri(clipData);
                if (this.mUris != null && this.mUris.size() > 0) {
                    loadThumbnailAndSave(this.mUris.get(0));
                }
                setIsLoaded(true);
                return;
            }
            return;
        }
        getInitState();
    }

    private void initClipDataUri(ClipData clipData) {
        if (clipData == null) {
            return;
        }
        String uriStr = null;
        for (int i = 0; i < clipData.getItemCount(); i++) {
            ClipData.Item item = clipData.getItemAt(i);
            Uri uri = item.getUri();
            if (uri != null) {
                uriStr = uri.toString();
                this.mUris.add(uri);
                this.mUriStrs.add(uriStr);
            }
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(TAG, "init clipdata uri:" + uriStr);
            }
        }
    }

    public void seUris(ArrayList<Uri> uris) {
        for (int i = 0; i < uris.size(); i++) {
            Uri uri = uris.get(i);
            this.mUris.add(uri);
            this.mUriStrs.add(uri.toString());
        }
    }

    public ArrayList<Uri> getUris() {
        return this.mUris;
    }

    public void setUriStrs(ArrayList<String> uristrs) {
        for (int i = 0; i < uristrs.size(); i++) {
            String uri = uristrs.get(i);
            this.mUris.add(Uri.parse(uri));
            this.mUriStrs.add(uri);
        }
    }

    public void setUriStrs(String[] uristrs) {
        for (String uri : uristrs) {
            this.mUris.add(Uri.parse(uri));
            this.mUriStrs.add(uri);
        }
    }

    public ArrayList<String> getUriStrs() {
        return this.mUriStrs;
    }

    public void seImagePaths(ArrayList<String> imagePaths) {
        this.mImagePaths.addAll(imagePaths);
    }

    public ArrayList<String> getImagePaths() {
        return this.mImagePaths;
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public Bitmap loadThumbnail(Context context) {
        if (this.mUris == null || this.mUris.size() <= 0) {
            return null;
        }
        Bitmap bitmap = VivoFileHelper.loadThumbnail(context, this.mUris.get(0), new Size(300, 600));
        return bitmap;
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public String getThumbnailType(Context context) {
        if (this.mUris != null && this.mUris.size() > 0) {
            return getUriType(context, this.mUris.get(0));
        }
        return null;
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public Uri getThumbnailUri() {
        if (this.mUris != null && this.mUris.size() > 0) {
            return this.mUris.get(0);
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
        if (this.mUriStrs != null && this.mUriStrs.size() > 9) {
            return;
        }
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
        if (o != null && (o instanceof VivoSupMulImageClipData)) {
            VivoSupMulImageClipData oo = (VivoSupMulImageClipData) o;
            ArrayList<String> oUriStrs = oo.getUriStrs();
            if (this.mUriStrs != null && oUriStrs != null && this.mUriStrs.size() == oUriStrs.size()) {
                for (int i = 0; i < this.mUriStrs.size(); i++) {
                    if (!this.mUriStrs.get(i).equals(oUriStrs.get(i))) {
                        return false;
                    }
                }
                return true;
            }
        }
        return false;
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public boolean contians(String cpiAuthority) {
        if (this.mUris != null && cpiAuthority != null) {
            Iterator<Uri> it = this.mUris.iterator();
            while (it.hasNext()) {
                Uri uri = it.next();
                String authority = uri.getAuthority();
                if (cpiAuthority.equals(authority)) {
                    return true;
                }
            }
            return false;
        }
        return false;
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public String toString() {
        StringBuilder b = new StringBuilder(128);
        b.append("VivoSupMulImageClipData { ");
        toShortString(b);
        b.append(" } ");
        return b.toString();
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public void toShortString(StringBuilder b) {
        super.toShortString(b);
        b.append(" mUris size='" + this.mUris.size() + '\'');
        if (this.mUris.size() > 0) {
            for (int i = 0; i < this.mUris.size(); i++) {
                b.append(' ');
                b.append('<');
                b.append(this.mUris.get(i).toString());
                b.append('>');
            }
        }
        b.append(" mUriStrs size='" + this.mUriStrs.size() + '\'');
        if (this.mUriStrs.size() > 0) {
            for (int i2 = 0; i2 < this.mUriStrs.size(); i2++) {
                b.append(' ');
                b.append('<');
                b.append(this.mUriStrs.get(i2).toString());
                b.append('>');
            }
        }
        b.append(" mImagePaths size='" + this.mImagePaths.size() + '\'');
        if (this.mImagePaths.size() > 0) {
            for (int i3 = 0; i3 < this.mImagePaths.size(); i3++) {
                b.append(' ');
                b.append('<');
                b.append(this.mImagePaths.get(i3).toString());
                b.append('>');
            }
        }
    }

    @Override // com.vivo.clipboard.VivoSupClipData, android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // com.vivo.clipboard.VivoSupClipData, android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(8);
        super.writeToParcel(dest, flags);
        dest.writeList(this.mUris);
        dest.writeStringList(this.mUriStrs);
        dest.writeStringList(this.mImagePaths);
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public void readFromParcel(Parcel in) {
        this.mUris = in.readArrayList(Uri.class.getClassLoader());
        this.mUriStrs = in.createStringArrayList();
        this.mImagePaths = in.createStringArrayList();
    }
}
