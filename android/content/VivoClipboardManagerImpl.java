package android.content;

import android.view.View;
import android.view.inputmethod.ExtractedText;
import com.vivo.clipboard.ui.VivoClipboardInputHelper;

/* loaded from: classes.dex */
public class VivoClipboardManagerImpl implements IVivoClipboardManager {
    public void showClipboardInput(Context context, IClipboard service, View view) {
        VivoClipboardInputHelper.getInstance().showClipboardInput(context, service, view);
    }

    public void hideClipboardInput(IClipboard service, boolean animateExit) {
        VivoClipboardInputHelper.getInstance().hideClipboardInput(service, animateExit);
    }

    public void viewClicked(Context context, IClipboard service, View view) {
        VivoClipboardInputHelper.getInstance().viewClicked(context, service, view);
    }

    public boolean isClipboardInputShowing(IClipboard service) {
        return VivoClipboardInputHelper.getInstance().isClipboardInputShowing(service);
    }

    public boolean canShowClipboardInput(IClipboard service) {
        return VivoClipboardInputHelper.getInstance().canShowClipboardInput(service);
    }

    public void reportExtractedText(IClipboard service, ExtractedText extractedText, View view) {
        VivoClipboardInputHelper.getInstance().reportExtractedText(service, extractedText, view);
    }

    public boolean isClipboardInputTargetView(IClipboard service, View view) {
        return VivoClipboardInputHelper.getInstance().isClipboardInputTargetView(service, view);
    }

    public void showRemoteStatementDialog(IClipboard service, View view) {
        VivoClipboardInputHelper.getInstance().showRemoteStatementDialog(service, view);
    }
}
