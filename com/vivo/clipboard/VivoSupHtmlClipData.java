package com.vivo.clipboard;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Parcel;
import android.text.Html;
import android.text.TextUtils;
import android.util.Size;
import android.widget.IVigourTierConfig;
import com.vivo.clipboard.database.VivoSupClipDbDaoWrap;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;
import java.util.Iterator;
import vivo.app.clipboard.FuzzyUtils;

/* loaded from: classes.dex */
public class VivoSupHtmlClipData extends VivoSupClipData {
    private static final String IMG_BEGIN = "<img";
    private static final String IMG_SRC = "src=\"";
    private static final String TAG;
    private static final String URI_BEGIN = "content:";
    private static final String VIDEO_BEGIN = "_video_start";
    private String mFuzzyText;
    private String mHtmlText;
    private ArrayList<String> mImagePaths;
    private int mMaxImageIndex;
    private CharSequence mText;
    private ArrayList<String> mUriStrs;
    private ArrayList<Uri> mUris;

    static {
        TAG = VivoSupClipConstans.DEBUG ? VivoSupClipConstans.TAG : "VivoSupHtmlClipData";
    }

    public VivoSupHtmlClipData(int type) {
        super(type);
        this.mText = "";
        this.mHtmlText = "";
        this.mUris = new ArrayList<>();
        this.mUriStrs = new ArrayList<>();
        this.mImagePaths = new ArrayList<>();
        this.mMaxImageIndex = -1;
    }

    public VivoSupHtmlClipData(Parcel in) {
        super(in);
        this.mText = "";
        this.mHtmlText = "";
        this.mUris = new ArrayList<>();
        this.mUriStrs = new ArrayList<>();
        this.mImagePaths = new ArrayList<>();
        this.mMaxImageIndex = -1;
        readFromParcel(in);
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public ClipData getClipDataInternal() {
        if (this.mClipData == null) {
            setClipData();
        }
        return this.mClipData;
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public ClipData ganerateRemoteStyleClipData() {
        if (this.mHtmlText == null && this.mText != null) {
            this.mHtmlText = this.mText.toString();
        }
        if (this.mMaxImageIndex > 0) {
            this.mHtmlText = ganerateMaxImagesHtmlText(this.mHtmlText);
        }
        ClipData.Item item = new ClipData.Item(this.mText, this.mHtmlText);
        ClipData clipData = new ClipData(this.mClipData.getDescription(), item);
        for (int i = 0; i < this.mUris.size() && i < 9; i++) {
            ClipData.Item item2 = new ClipData.Item(this.mUris.get(i));
            clipData.addItem(item2);
        }
        return clipData;
    }

    private String ganerateMaxImagesHtmlText(String htmlText) {
        String result;
        if (this.mMaxImageIndex > 0 && htmlText != null) {
            String beginText = htmlText.substring(0, this.mMaxImageIndex);
            String endText = htmlText.substring(this.mMaxImageIndex);
            if (endText != null) {
                endText = endText.replaceAll("[<](/)?img[^>]*[>]", "");
            }
            result = beginText + endText;
        } else {
            result = htmlText;
        }
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "ganerate max images:" + this.mMaxImageIndex + " origianl :" + htmlText + " result:" + result);
        }
        return result;
    }

    private void setClipData() {
        setClipData(new String[]{"text/html"}, new ClipData.Item(this.mText, this.mHtmlText));
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    protected void onLoad() {
        VLog.d(TAG, "sup html clip onload State:" + getInitState());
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
                this.mHtmlText = item.getHtmlText();
                if (TextUtils.isEmpty(item.getText())) {
                    if (this.mHtmlText == null) {
                        this.mText = "";
                    } else {
                        this.mText = this.mHtmlText.replaceAll("[<](/)?img[^>]*[>]", "").replaceAll("\\<[^>]*>", "");
                    }
                } else {
                    this.mText = item.getText();
                }
                if (this.mHtmlText == null) {
                    this.mHtmlText = this.mText.toString();
                }
                this.mFuzzyText = generateFuzzyText(this.mText);
                initHtmlClipDataUri(parseHtmlUri(this.mHtmlText));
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

    private ArrayList<String> parseHtmlUri(String source) {
        VivoSupHtmlClipData vivoSupHtmlClipData = this;
        String str = source;
        vivoSupHtmlClipData.mMaxImageIndex = -1;
        if (TextUtils.isEmpty(source)) {
            return null;
        }
        String original = source;
        String srcLower = source.toLowerCase();
        ArrayList<String> uris = new ArrayList<>();
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "Html source: " + str);
        }
        int video = srcLower.indexOf(VIDEO_BEGIN);
        if (video != -1) {
            vivoSupHtmlClipData.setContainVideo(true);
        }
        int index = srcLower.indexOf(IMG_BEGIN);
        if (index != -1) {
            for (int i = -1; index > i; i = -1) {
                String srcLowerP1 = srcLower.substring(index);
                String originalP1 = original.substring(index);
                if (VivoSupClipConstans.DEBUG) {
                    VLog.d(TAG, "Html srcLowerP1: " + srcLowerP1 + " originalP1:" + originalP1);
                }
                int srcindex = srcLowerP1.indexOf(IMG_SRC);
                if (srcindex <= 0) {
                    break;
                }
                if (uris.size() > 8 && vivoSupHtmlClipData.mMaxImageIndex == i) {
                    vivoSupHtmlClipData.mMaxImageIndex = str.indexOf(original);
                }
                String srcLowerP2 = srcLowerP1.substring(IMG_SRC.length() + srcindex);
                String originalP2 = originalP1.substring(IMG_SRC.length() + srcindex);
                if (VivoSupClipConstans.DEBUG) {
                    VLog.d(TAG, "Html srcLowerP2: " + srcLowerP2 + " originalP2:" + originalP2);
                }
                int srcend = srcLowerP2.indexOf("\"");
                String result = originalP2.substring(0, srcend);
                if (result.length() > 0 && result.length() < 255) {
                    if (VivoSupClipConstans.DEBUG) {
                        VLog.d(TAG, "Html Uri: " + result);
                    }
                    if (result.toLowerCase().startsWith(URI_BEGIN)) {
                        uris.add(result);
                    } else if (VivoSupClipConstans.DEBUG) {
                        VLog.d(TAG, "Uri not start with content:");
                    }
                }
                original = originalP2.substring(srcend);
                srcLower = srcLowerP2.substring(srcend);
                index = srcLower.indexOf(IMG_BEGIN);
                vivoSupHtmlClipData = this;
                str = source;
            }
        }
        if (uris.size() > 0) {
            return uris;
        }
        return null;
    }

    private void initHtmlClipDataUri(ArrayList<String> uris) {
        if (uris == null) {
            return;
        }
        for (int i = 0; i < uris.size(); i++) {
            String uriStr = uris.get(i);
            Uri uri = Uri.parse(uriStr);
            this.mUris.add(uri);
            this.mUriStrs.add(uriStr);
        }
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
        if (o != null && (o instanceof VivoSupHtmlClipData)) {
            VivoSupHtmlClipData oo = (VivoSupHtmlClipData) o;
            String oHtmlText = oo.getHtml();
            if (this.mHtmlText != null && oHtmlText != null && this.mHtmlText.equals(oHtmlText)) {
                return true;
            }
            return false;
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

    public String getHtml() {
        return this.mHtmlText;
    }

    public void setHtml(String html) {
        if (TextUtils.isEmpty(html)) {
            return;
        }
        if (html.length() > 131072) {
            html = html.substring(0, VivoSupClipConstans.MAX_TEXT_LENGTH);
        }
        this.mHtmlText = html;
        this.mText = Html.fromHtml(this.mHtmlText).toString();
        this.mFuzzyText = generateFuzzyText(this.mText);
        initHtmlClipDataUri(parseHtmlUri(this.mHtmlText));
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

    public ArrayList<Uri> getUris() {
        return this.mUris;
    }

    public ArrayList<String> getUriStrs() {
        return this.mUriStrs;
    }

    public ArrayList<String> getImagePaths() {
        return this.mImagePaths;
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
        b.append(" mHtmlText='" + this.mHtmlText + '\'');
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
        dest.writeInt(2);
        super.writeToParcel(dest, flags);
        dest.writeCharSequence(this.mText);
        dest.writeString(this.mHtmlText);
        dest.writeList(this.mUris);
        dest.writeStringList(this.mUriStrs);
        dest.writeStringList(this.mImagePaths);
        dest.writeString(this.mFuzzyText);
    }

    @Override // com.vivo.clipboard.VivoSupClipData
    public void readFromParcel(Parcel in) {
        this.mText = in.readCharSequence();
        this.mHtmlText = in.readString();
        this.mUris = in.readArrayList(Uri.class.getClassLoader());
        this.mUriStrs = in.createStringArrayList();
        this.mImagePaths = in.createStringArrayList();
        this.mFuzzyText = in.readString();
    }
}
