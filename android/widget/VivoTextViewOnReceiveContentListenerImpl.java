package android.widget;

import android.content.ClipData;
import android.content.Context;
import android.text.Editable;
import android.text.Selection;
import android.text.Spanned;
import android.text.TextUtils;
import android.view.ContentInfo;
import android.view.View;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VivoTextViewOnReceiveContentListenerImpl implements IVivoTextViewOnReceiveContentListener {
    private static final String TAG = "VivoTextViewOnReceiveContentListenerImpl";
    private boolean isSupClipboard = IVigourTierConfig.SUPER_CLIPBOARD;

    public ContentInfo onReceiveClipboardContent(View view, ContentInfo payload) {
        CharSequence itemText;
        payload.getSource();
        ClipData clip = payload.getClip();
        int flags = payload.getFlags();
        Editable editable = (Editable) ((TextView) view).getText();
        Context context = view.getContext();
        VLog.d(TAG, "receive Clipboard Content: " + view + " , " + clip.toString());
        boolean didFirst = false;
        for (int i = 0; i < clip.getItemCount(); i++) {
            if ((flags & 1) != 0) {
                CharSequence itemText2 = clip.getItemAt(i).coerceToText(context);
                itemText = itemText2 instanceof Spanned ? itemText2.toString() : itemText2;
            } else {
                itemText = replaceImgTagIfNeed(context, clip.getItemAt(i));
            }
            if (itemText != null && itemText.length() > 0) {
                if (!didFirst) {
                    replaceSelection(editable, itemText);
                    didFirst = true;
                } else {
                    editable.insert(Selection.getSelectionEnd(editable), "\n");
                    editable.insert(Selection.getSelectionEnd(editable), itemText);
                }
            }
        }
        if (clip != null && clip.getDescription() != null && clip.getDescription().hasMimeType("image/*")) {
            Toast.makeText(context, 51250010, 0).show();
            ((TextView) view).stopTextActionMode();
        } else if (clip != null && clip.getDescription() != null && clip.getDescription().hasMimeType("text/html")) {
            ClipData.Item item = clip.getItemAt(0);
            CharSequence text = item != null ? item.getHtmlText() : null;
            if (text != null && text.toString() != null && text.toString().contains("<img")) {
                Toast.makeText(context, 51250010, 0).show();
            }
            ((TextView) view).stopTextActionMode();
        }
        return null;
    }

    private void replaceSelection(Editable editable, CharSequence replacement) {
        int selStart = Selection.getSelectionStart(editable);
        int selEnd = Selection.getSelectionEnd(editable);
        int start = Math.max(0, Math.min(selStart, selEnd));
        int end = Math.max(0, Math.max(selStart, selEnd));
        Selection.setSelection(editable, end);
        editable.replace(start, end, replacement);
    }

    private CharSequence replaceImgTagIfNeed(Context context, ClipData.Item item) {
        String htmlText = item.getHtmlText();
        if (this.isSupClipboard && !TextUtils.isEmpty(htmlText) && htmlText.contains("<img")) {
            CharSequence itemText = item.coerceToText(context);
            return itemText instanceof Spanned ? itemText.toString() : itemText;
        }
        return item.coerceToStyledText(context);
    }
}
