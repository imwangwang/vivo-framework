package vivo.app.clipboard;

import android.app.Dialog;
import android.content.Context;
import android.view.View;
import android.widget.IVigourTierConfig;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.vivo.common.utils.VLog;
import java.util.List;
import vivo.util.VivoThemeUtil;

/* loaded from: classes.dex */
public class ClipboardActionDialog extends Dialog {
    private static final int ITEMSPACE = 8;
    private static final String TAG = "ClipboardActionDialog";
    private static int themeID;
    private boolean isSupClipboard;
    private boolean isVosClipboard;
    private LinearLayout mContentLayout;
    private Context mContext;
    private TextView mTextView;
    private int marginH;

    static {
        themeID = IVigourTierConfig.CLIPBOARD_VOS_2_1 ? 51314938 : VivoThemeUtil.getSystemThemeStyle(VivoThemeUtil.ThemeType.DIALOG_SLIDE);
    }

    public ClipboardActionDialog(Context context) {
        super(context, themeID);
        this.isVosClipboard = IVigourTierConfig.CLIPBOARD_VOS_2_1;
        this.marginH = 18;
        this.isSupClipboard = IVigourTierConfig.SUPER_CLIPBOARD;
        this.mContext = context;
        if (this.isVosClipboard) {
            requestWindowFeature(1);
            setContentView(50528297);
        } else if (this.isSupClipboard) {
            requestWindowFeature(1);
            setContentView(50528535);
        } else {
            setContentView(50528287);
        }
        this.mContentLayout = (LinearLayout) findViewById(51183694);
        if (!this.isVosClipboard) {
            this.mTextView = (TextView) findViewById(51183702);
        }
        getWindow().setCloseOnTouchOutside(true);
    }

    @Override // android.app.Dialog
    protected void onStop() {
        super.onStop();
        if (this.mContentLayout != null) {
            this.mContentLayout.removeAllViews();
        }
    }

    public void setIconItems(List<View> iconItems) {
        int itemCount = iconItems.size();
        for (int i = 0; i < itemCount; i++) {
            View item = iconItems.get(i);
            if (item instanceof TextView) {
                addClipboardIconItem((TextView) item, i);
            } else {
                VLog.d(TAG, "Tempting to add a child View with wrong type");
            }
        }
    }

    public void setActionDialogTitle(CharSequence title) {
        if (title != null && this.mTextView != null) {
            this.mTextView.setText(title);
        }
    }

    private void addClipboardIconItem(TextView iconItem, int num) {
        if (this.isVosClipboard) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2);
            params.weight = 1.0f;
            params.rightMargin = (int) (this.marginH * this.mContext.getResources().getDisplayMetrics().density);
            params.leftMargin = (int) (this.marginH * this.mContext.getResources().getDisplayMetrics().density);
            this.mContentLayout.addView(iconItem, params);
            return;
        }
        LinearLayout.LayoutParams params2 = new LinearLayout.LayoutParams(0, -2);
        params2.weight = 1.0f;
        params2.width = 0;
        if (num != 0) {
            params2.setMarginStart(8);
        }
        this.mContentLayout.addView(iconItem, params2);
    }
}
