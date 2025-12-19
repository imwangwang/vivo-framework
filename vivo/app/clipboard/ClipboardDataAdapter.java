package vivo.app.clipboard;

import android.R;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.PorterDuff;
import android.provider.Settings;
import android.util.FtDeviceInfo;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.IVigourTierConfig;
import android.widget.ImageView;
import android.widget.TextView;
import com.android.internal.app.VigourTierWrap;
import com.vivo.clipboard.remote.VSupClipboardCoWorkImpl;
import com.vivo.common.utils.VLog;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.regex.Pattern;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class ClipboardDataAdapter extends BaseAdapter {
    private static final String TAG = "ClipboardDataAdapter";
    private int height;
    private Context mContext;
    private LinkedList<ClipboardData> historyClipDatas = new LinkedList<>();
    private int mMaxtShowTextlenght = 1000;
    private boolean isVosClipboard = IVigourTierConfig.CLIPBOARD_VOS_2_1;
    private int mVosFoldZhMaxLine = 8;
    private int mVosFoldEnMaxLine = 9;
    private int mVosZhMaxLine = 3;
    private int mVosEnMaxLine = 4;

    public ClipboardDataAdapter(Context context) {
        this.mContext = context;
        if (this.isVosClipboard) {
            this.height = (int) this.mContext.getResources().getDimension(51118185);
        } else {
            this.height = (int) this.mContext.getResources().getDimension(51118135);
        }
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.historyClipDatas.size();
    }

    @Override // android.widget.Adapter
    public ClipboardData getItem(int position) {
        int reversePosiotion = getReversePosition(position);
        return this.historyClipDatas.get(reversePosiotion);
    }

    @Override // android.widget.Adapter
    public long getItemId(int position) {
        return position;
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) throws Resources.NotFoundException {
        View mView;
        ViewHolder mViewHolder;
        if (convertView == null) {
            if ("tablet".equals(FtDeviceInfo.getDeviceType())) {
                mView = LayoutInflater.from(this.mContext).inflate(50528296, parent, false);
                this.height = (int) this.mContext.getResources().getDimension(51118141);
            } else if (this.isVosClipboard) {
                if (VigourTierWrap.isFoldableAndLanded(this.mContext)) {
                    mView = LayoutInflater.from(this.mContext).inflate(50528298, parent, false);
                    this.height = (int) this.mContext.getResources().getDimension(51118160);
                } else {
                    mView = LayoutInflater.from(this.mContext).inflate(50528301, parent, false);
                    this.height = (int) this.mContext.getResources().getDimension(51118185);
                }
            } else {
                mView = LayoutInflater.from(this.mContext).inflate(50528293, parent, false);
            }
            ViewGroup.LayoutParams lp = mView.getLayoutParams();
            if (lp != null) {
                lp.height = this.height;
                mView.setLayoutParams(lp);
            }
            TextView mTextView = (TextView) mView.findViewById(51183724);
            ImageView clipboardLockImage = (ImageView) mView.findViewById(51183722);
            mViewHolder = new ViewHolder();
            mViewHolder.clipboardDataText = mTextView;
            mViewHolder.lockImage = clipboardLockImage;
            mView.setTag(mViewHolder);
            if (mView instanceof ClipboardItemLayout) {
                ((ClipboardItemLayout) mView).setTextView(mTextView);
            }
            if (this.isVosClipboard && checkMaterialYouOverlayEnable(this.mContext) && !isNightMode(this.mContext)) {
                int color = this.mContext.getResources().getColor(R.color.system_neutral1_50);
                mView.setBackgroundTintList(ColorStateList.valueOf(color));
                mView.setBackgroundTintMode(PorterDuff.Mode.MULTIPLY);
            }
        } else {
            mView = convertView;
            mViewHolder = (ViewHolder) mView.getTag();
        }
        setupViewHolder(mViewHolder, position);
        return mView;
    }

    public int getLockedNumber() {
        int num = 0;
        Iterator<ClipboardData> it = this.historyClipDatas.iterator();
        while (it.hasNext()) {
            ClipboardData clip = it.next();
            if (clip.getClipDataLockState()) {
                num++;
            }
        }
        return num;
    }

    public CharSequence getItemText(int position) {
        ClipboardData clip = getItem(position);
        return clip.getClipDataText();
    }

    public CharSequence getItemFuzzyText(int position) {
        ClipboardData clip = getItem(position);
        return clip.getFuzzyText();
    }

    public int getLimitTextLength() {
        return this.mMaxtShowTextlenght;
    }

    public CharSequence getLimitItemText(int position) {
        ClipboardData clip = getItem(position);
        return limitShowTextLength(clip.getClipDataText());
    }

    private CharSequence limitShowTextLength(CharSequence text) {
        if (text.length() > this.mMaxtShowTextlenght) {
            return text.subSequence(0, this.mMaxtShowTextlenght - 1);
        }
        return text;
    }

    public boolean getItemLockedState(int position) {
        return getItem(position).getClipDataLockState();
    }

    public void deleteSelectedItem(int position) {
        if (!getItemLockedState(position)) {
            int realPosition = getReversePosition(position);
            this.historyClipDatas.remove(realPosition);
            writeClipdataToFile();
        }
    }

    public void setClipDatasList(LinkedList<ClipboardData> list) {
        this.historyClipDatas = list;
    }

    public void writeClipboardLocked() {
        ClipboardManager clipboard = (ClipboardManager) this.mContext.getSystemService(VSupClipboardCoWorkImpl.CLIPBOARD_WHAT);
        clipboard.writeClipdataToFile();
    }

    public void writeClipdataToFile() {
        ClipboardManager clipboard = (ClipboardManager) this.mContext.getSystemService(VSupClipboardCoWorkImpl.CLIPBOARD_WHAT);
        clipboard.writeClipdataToFile();
    }

    private int getReversePosition(int position) {
        int length = getCount();
        return (length - position) - 1;
    }

    class ViewHolder {
        TextView clipboardDataText;
        ImageView lockImage;

        ViewHolder() {
        }
    }

    private void setupViewHolder(ViewHolder viewHolder, int position) {
        if (viewHolder == null || position < 0 || position >= getCount()) {
            return;
        }
        if (this.isVosClipboard) {
            CharSequence limitSequence = limitShowTextLength(getItemFuzzyText(position));
            viewHolder.clipboardDataText.setText(limitSequence);
            if (VigourTierWrap.isFoldableAndLanded(this.mContext)) {
                if (limitSequence != null && regexMatchChineseStr(limitSequence.toString())) {
                    viewHolder.clipboardDataText.setMaxLines(this.mVosFoldZhMaxLine);
                } else {
                    viewHolder.clipboardDataText.setMaxLines(this.mVosFoldEnMaxLine);
                }
            } else if (limitSequence != null && regexMatchChineseStr(limitSequence.toString())) {
                viewHolder.clipboardDataText.setMaxLines(this.mVosZhMaxLine);
            } else {
                viewHolder.clipboardDataText.setMaxLines(this.mVosEnMaxLine);
            }
        } else {
            viewHolder.clipboardDataText.setText(limitShowTextLength(getItemText(position)));
        }
        if (getItemLockedState(position)) {
            viewHolder.lockImage.setVisibility(0);
            viewHolder.lockImage.requestLayout();
        } else {
            viewHolder.lockImage.setVisibility(8);
        }
    }

    private boolean regexMatchChineseStr(String content) {
        Pattern pattern = Pattern.compile("[\\u4e00-\\u9fa5]");
        return pattern.matcher(content).find();
    }

    private static boolean checkMaterialYouOverlayEnable(Context context) {
        try {
            String overlayPackageJson = Settings.Secure.getString(context.getContentResolver(), "theme_customization_overlay_packages");
            JSONObject jsonObject = overlayPackageJson == null ? new JSONObject() : new JSONObject(overlayPackageJson);
            if ("1".equals(jsonObject.optString("material_you_overlay_enable"))) {
                return true;
            }
            return false;
        } catch (JSONException e) {
            VLog.e(TAG, "Failed to parse THEME_CUSTOMIZATION_OVERLAY_PACKAGES.", e);
            return false;
        }
    }

    private static boolean isNightMode(Context context) {
        boolean nightmode = Settings.System.getInt(context.getContentResolver(), "vos_nightmode_state", 0) == 1;
        VLog.d(TAG, "nightMode: " + nightmode);
        return nightmode;
    }

    private static boolean isFosNightMode(Context context) {
        boolean nightmode = Settings.System.getInt(context.getContentResolver(), "vivo_nightmode_used", 0) == 1;
        VLog.d(TAG, "nightMode: " + nightmode);
        return nightmode;
    }
}
