package com.vivo.clipboard.ui;

import android.R;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.PorterDuff;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.vivo.clipboard.VivoSupHtmlClipData;
import com.vivo.clipboard.VivoSupTextClipData;
import com.vivo.clipboard.ui.VivoClipboardInputDataAdapter;
import com.vivo.common.utils.VLog;
import java.util.regex.Pattern;
import org.json.JSONException;
import org.json.JSONObject;
import vivo.app.clipboard.ClipboardItemLayout;

/* loaded from: classes.dex */
public class VivoClipboardInputVosDataAdapter extends VivoClipboardInputDataAdapter {
    private static final String TAG = "VivoClipboardInputVosDataAdapter";
    protected boolean mNightMode;
    private int mVosEnMaxLine;
    private int mVosZhMaxLine;

    public VivoClipboardInputVosDataAdapter(Context context, int userId) {
        super(context, userId);
        this.mVosZhMaxLine = 4;
        this.mVosEnMaxLine = 4;
        this.mNightMode = false;
        this.mNightMode = isNightMode(context);
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInputDataAdapter, android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) throws Resources.NotFoundException {
        View mView;
        VivoClipboardInputDataAdapter.ViewHolder mViewHolder;
        if (convertView == null) {
            mView = LayoutInflater.from(this.mContext).inflate(getItemLayoutRes(0), parent, false);
            ViewGroup.LayoutParams lp = mView.getLayoutParams();
            if (lp != null) {
                lp.height = this.mItemHeight;
                mView.setLayoutParams(lp);
            }
            TextView mTextView = (TextView) mView.findViewById(51183724);
            ImageView clipboardLockImage = (ImageView) mView.findViewById(51183722);
            mViewHolder = new VivoClipboardInputDataAdapter.ViewHolder();
            mViewHolder.superClipboardDataText = mTextView;
            mViewHolder.superLockImage = clipboardLockImage;
            mView.setTag(mViewHolder);
            if (mView instanceof ClipboardItemLayout) {
                ((ClipboardItemLayout) mView).setTextView(mTextView);
            }
            if (checkMaterialYouOverlayEnable(this.mContext)) {
                if (!this.mNightMode) {
                    int colorN10 = this.mContext.getResources().getColor(R.color.system_neutral1_900);
                    int colorN99 = this.mContext.getResources().getColor(R.color.system_neutral1_10);
                    mView.setBackgroundTintList(ColorStateList.valueOf(getColorWithAlpha(1.0f, colorN99)));
                    mView.setBackgroundTintMode(PorterDuff.Mode.SRC_IN);
                    mTextView.setTextColor(colorN10);
                } else {
                    int colorN20 = this.mContext.getResources().getColor(R.color.system_neutral1_800);
                    int colorN90 = this.mContext.getResources().getColor(R.color.system_neutral1_100);
                    mView.setBackgroundTintList(ColorStateList.valueOf(getColorWithAlpha(1.0f, colorN20)));
                    mView.setBackgroundTintMode(PorterDuff.Mode.SRC_IN);
                    mTextView.setTextColor(colorN90);
                }
            }
        } else {
            mView = convertView;
            mViewHolder = (VivoClipboardInputDataAdapter.ViewHolder) mView.getTag();
        }
        setupViewHolder(mViewHolder, position);
        return mView;
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInputDataAdapter
    protected int getItemLayoutRes(int viewType) {
        return 50528301;
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInputDataAdapter
    protected int getItemHeight() {
        int itemHeight = (int) this.mContext.getResources().getDimension(51118185);
        VLog.d(TAG, "Item  height:" + itemHeight);
        return itemHeight;
    }

    @Override // com.vivo.clipboard.ui.VivoClipboardInputDataAdapter
    protected void setupViewHolder(VivoClipboardInputDataAdapter.ViewHolder viewHolder, int position) {
        CharSequence limitSequence;
        if (viewHolder == null || position < 0 || position >= getCount()) {
            return;
        }
        switch (getItemViewType(position)) {
            case 3:
                VivoSupHtmlClipData vivoSupHtmlClipData = (VivoSupHtmlClipData) getItem(position);
                String fuzzyText = vivoSupHtmlClipData.getFuzzyText();
                if (TextUtils.isEmpty(fuzzyText)) {
                    limitSequence = limitShowTextLength(vivoSupHtmlClipData.getText());
                    break;
                } else {
                    limitSequence = limitShowTextLength(fuzzyText);
                    break;
                }
            default:
                VivoSupTextClipData vivoSupTextClipData = (VivoSupTextClipData) getItem(position);
                String fuzzyText2 = vivoSupTextClipData.getFuzzyText();
                if (TextUtils.isEmpty(fuzzyText2)) {
                    limitSequence = limitShowTextLength(vivoSupTextClipData.getText());
                    break;
                } else {
                    limitSequence = limitShowTextLength(fuzzyText2);
                    break;
                }
        }
        viewHolder.superClipboardDataText.setText(limitSequence);
        if (limitSequence != null && regexMatchChineseStr(limitSequence.toString())) {
            viewHolder.superClipboardDataText.setMaxLines(this.mVosZhMaxLine);
        } else {
            viewHolder.superClipboardDataText.setMaxLines(this.mVosEnMaxLine);
        }
        if (getItemLockedState(position)) {
            viewHolder.superLockImage.setVisibility(0);
        } else {
            viewHolder.superLockImage.setVisibility(8);
        }
    }

    private boolean regexMatchChineseStr(String content) {
        Pattern pattern = Pattern.compile("[\\u4e00-\\u9fa5]");
        return pattern.matcher(content).find();
    }

    private int getColorWithAlpha(float alpha, int baseColor) {
        int a = Math.min(255, Math.max(0, (int) (255.0f * alpha))) << 24;
        int rgb = 16777215 & baseColor;
        return a + rgb;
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
}
