package vivo.app.clipboard;

import android.content.ClipData;
import android.content.Context;
import android.widget.IVigourTierConfig;

/* loaded from: classes.dex */
public class ClipboardData extends ClipData {
    private boolean clipboardLockState;
    private String fuzzyText;
    private boolean isVosClipboard;
    private Context mContext;
    private long startAgedTime;

    public ClipboardData(ClipData clip, boolean lockstate, Context context) {
        super(clip);
        this.startAgedTime = Long.MAX_VALUE;
        this.fuzzyText = new String();
        this.isVosClipboard = IVigourTierConfig.CLIPBOARD_VOS_2_1;
        this.clipboardLockState = lockstate;
        this.mContext = context;
        if (IVigourTierConfig.CLIPBOARD_VOS_2_1 && !lockstate) {
            setStartAgedTime(System.currentTimeMillis());
        }
    }

    public void setClipDataLockState(boolean lock) {
        if (this.clipboardLockState != lock) {
            this.clipboardLockState = lock;
        }
    }

    public boolean getClipDataLockState() {
        return this.clipboardLockState;
    }

    public CharSequence getClipDataText() {
        StringBuffer text = new StringBuffer();
        for (int i = 0; i < getItemCount(); i++) {
            CharSequence temp = getItemAt(i).coerceToText(this.mContext);
            text.append(temp);
        }
        return text;
    }

    public void toggle() {
        setClipDataLockState(!this.clipboardLockState);
        if (this.isVosClipboard) {
            if (this.clipboardLockState) {
                setStartAgedTime(Long.MAX_VALUE);
            } else {
                setStartAgedTime(System.currentTimeMillis());
            }
        }
    }

    public void setStartAgedTime(long startAgedTime) {
        this.startAgedTime = startAgedTime;
    }

    public long getStartAgedTime() {
        return this.startAgedTime;
    }

    public void setFuzzyText(String fuzzyText) {
        this.fuzzyText = fuzzyText;
    }

    public String getFuzzyText() {
        return this.fuzzyText;
    }
}
