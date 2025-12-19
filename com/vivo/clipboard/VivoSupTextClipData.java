package com.vivo.clipboard;

import android.content.ClipData;
import android.content.ClipDescription;
import android.os.Parcel;
import android.text.TextUtils;
import android.widget.IVigourTierConfig;
import com.vivo.clipboard.database.VivoSupClipDbDaoWrap;
import com.vivo.common.utils.VLog;
import vivo.app.clipboard.FuzzyUtils;

/* loaded from: classes.dex */
public class VivoSupTextClipData extends VivoSupClipData {
    private static final String TAG;
    private String mFuzzyText;
    private CharSequence mText;

    static {
        TAG = VivoSupClipConstans.DEBUG ? VivoSupClipConstans.TAG : "VivoSupTextClipData";
    }

    public VivoSupTextClipData(int type) {
        super(type);
        this.mText = "";
    }

    public VivoSupTextClipData(Parcel in) {
        super(in);
        this.mText = "";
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
        setClipData(new String[]{"text/plain"}, new ClipData.Item(this.mText));
    }

    public CharSequence getText() {
        return this.mText;
    }

    public void setText(CharSequence text) {
        if (TextUtils.isEmpty(text)) {
            return;
        }
        if (text.length() > 131072) {
            text = text.subSequence(0, VivoSupClipConstans.MAX_TEXT_LENGTH);
        }
        this.mText = text;
        this.mFuzzyText = generateFuzzyText(this.mText);
    }

    public void setFuzzyText(String fuzzy) {
        this.mFuzzyText = fuzzy;
    }

    public String getFuzzyText() {
        return this.mFuzzyText;
    }

    private String generateFuzzyText(CharSequence text) {
        if (!IVigourTierConfig.CLIPBOARD_VOS_2_1 || TextUtils.isEmpty(text)) {
            return null;
        }
        String fuzzy = FuzzyUtils.middleReplaceStar(text.toString());
        return fuzzy;
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    protected void onLoad() {
        VLog.d(TAG, "sup text clip onload");
        if (getInitState() == 0) {
            ClipData clipData = getClipData();
            if (clipData != null) {
                ClipDescription description = clipData.getDescription();
                setText(getClipData().getItemAt(0).getText());
                if (description.getLabel() != null) {
                    setLabel(description.getLabel());
                }
                for (int i = 0; i < description.getMimeTypeCount(); i++) {
                    setMimeTypes(description.getMimeType(i));
                }
                setIsLoaded(true);
                return;
            }
            return;
        }
        getInitState();
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    protected void onSave() {
        VivoSupClipDbDaoWrap dao = new VivoSupClipDbDaoWrap(VivoSupClipboardController.getInstance().getContext());
        if (!TextUtils.isEmpty(this.mText)) {
            dao.save(this);
        }
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    protected void onDelete() {
        VivoSupClipDbDaoWrap dao = new VivoSupClipDbDaoWrap(VivoSupClipboardController.getInstance().getContext());
        dao.delete(getClipId());
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public boolean equals(Object o) {
        if (o != null && (o instanceof VivoSupTextClipData)) {
            VivoSupTextClipData oo = (VivoSupTextClipData) o;
            CharSequence oText = oo.getText();
            if (this.mText != null && oText != null && this.mText.equals(oText)) {
                return true;
            }
            return false;
        }
        return false;
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public String toString() {
        StringBuilder b = new StringBuilder(128);
        b.append("VivoSupTextClipData { ");
        toShortString(b);
        b.append(" } ");
        return b.toString();
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public void toShortString(StringBuilder b) {
        super.toShortString(b);
        b.append(" mText='" + ((Object) this.mText) + '\'');
    }

    @Override // com.vivo.clipboard.VivoSupClipData, android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // com.vivo.clipboard.VivoSupClipData, android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(1);
        super.writeToParcel(dest, flags);
        dest.writeCharSequence(this.mText);
        dest.writeString(this.mFuzzyText);
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public void readFromParcel(Parcel in) {
        this.mText = in.readCharSequence();
        this.mFuzzyText = in.readString();
    }
}
