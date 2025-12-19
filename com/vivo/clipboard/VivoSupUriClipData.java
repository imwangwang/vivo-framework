package com.vivo.clipboard;

import android.content.ClipData;
import android.net.Uri;
import android.os.Parcel;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class VivoSupUriClipData extends VivoSupClipData {
    private static final String TAG;
    private ArrayList<String> mImagePaths;
    private ArrayList<String> mUriStrs;
    private ArrayList<Uri> mUris;

    static {
        TAG = VivoSupClipConstans.DEBUG ? VivoSupClipConstans.TAG : "VivoSupUriClipData";
    }

    public VivoSupUriClipData(int type) {
        super(type);
    }

    public VivoSupUriClipData(Parcel in) {
        super(in);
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
            setClipData(new String[]{"text/uri-list"}, new ClipData.Item(this.mUris.get(0)));
            if (this.mUris.size() > 1 && this.mClipData != null) {
                for (int i = 1; i < this.mUris.size(); i++) {
                    this.mClipData.addItem(new ClipData.Item(this.mUris.get(i)));
                }
                return;
            }
            return;
        }
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "Uri Clip Data don't have Uri!");
        }
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    protected void onLoad() {
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    protected void onSave() {
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    protected void onDelete() {
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public boolean equals(Object o) {
        return false;
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public String toString() {
        return TAG + "{}";
    }

    @Override // com.vivo.clipboard.VivoSupClipData, android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // com.vivo.clipboard.VivoSupClipData, android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(16);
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
