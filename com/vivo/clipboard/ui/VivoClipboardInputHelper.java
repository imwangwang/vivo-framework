package com.vivo.clipboard.ui;

import android.content.Context;
import android.content.IClipboard;
import android.os.Handler;
import android.os.RemoteException;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.InputConnection;
import android.widget.TextView;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VivoClipboardInputHelper {
    private static final String TAG = "VivoClipboardInputHelper";
    private static VivoClipboardInputHelper mInstance = null;
    private EditorInfo mCurEditorInfo;
    private View mServerView;
    private VivoRemoteClipboardInputImpl mVivoRemoteClipboardInputImpl;

    private VivoClipboardInputHelper() {
    }

    public static VivoClipboardInputHelper getInstance() {
        if (mInstance == null) {
            synchronized (VivoClipboardInputHelper.class) {
                if (mInstance == null) {
                    mInstance = new VivoClipboardInputHelper();
                }
            }
        }
        return mInstance;
    }

    public void showClipboardInput(Context context, IClipboard mService, View view) {
        synchronized (VivoRemoteClipboardInputImpl.class) {
            this.mServerView = view;
            this.mCurEditorInfo = new EditorInfo();
            Handler vh = view.getHandler();
            InputConnection ic = view.onCreateInputConnection(this.mCurEditorInfo);
            VLog.d(TAG, "start clipboard view:" + view + " ic:" + ic);
            if (ic == null && TextView.class.isAssignableFrom(view.getClass())) {
                ic = ((TextView) view).onVivoCreateInputConnectionForClipboard(this.mCurEditorInfo);
            }
            if (ic == null) {
                clearClipboardInput();
                VLog.d(TAG, "start clipboard ic is null");
                return;
            }
            if (this.mVivoRemoteClipboardInputImpl != null) {
                this.mVivoRemoteClipboardInputImpl.deactive();
            }
            Handler handler = null;
            try {
                handler = ic.getHandler();
            } catch (AbstractMethodError e) {
            }
            this.mVivoRemoteClipboardInputImpl = new VivoRemoteClipboardInputImpl(handler != null ? handler.getLooper() : vh.getLooper(), ic, view);
            try {
                mService.showClipboardInput(this.mVivoRemoteClipboardInputImpl, this.mCurEditorInfo);
            } catch (RemoteException e2) {
                VLog.d(TAG, "start clipboard input error:" + e2.getMessage());
            }
        }
    }

    public void viewClicked(Context context, IClipboard mService, View view) {
        VLog.d(TAG, "clipboard input view clicked reset: " + this.mVivoRemoteClipboardInputImpl);
        synchronized (VivoRemoteClipboardInputImpl.class) {
            if (this.mVivoRemoteClipboardInputImpl != null && !this.mVivoRemoteClipboardInputImpl.sameServedView(view)) {
                this.mServerView = view;
                this.mCurEditorInfo = new EditorInfo();
                Handler vh = view.getHandler();
                InputConnection ic = view.onCreateInputConnection(this.mCurEditorInfo);
                VLog.d(TAG, "view clicked view:" + view + " ic:" + ic);
                if (ic == null) {
                    clearClipboardInput();
                    return;
                }
                if (this.mVivoRemoteClipboardInputImpl != null) {
                    this.mVivoRemoteClipboardInputImpl.deactive();
                }
                Handler handler = null;
                try {
                    handler = ic.getHandler();
                } catch (AbstractMethodError e) {
                }
                this.mVivoRemoteClipboardInputImpl = new VivoRemoteClipboardInputImpl(handler != null ? handler.getLooper() : vh.getLooper(), ic, view);
                try {
                    mService.viewClicked(this.mVivoRemoteClipboardInputImpl, this.mCurEditorInfo);
                } catch (RemoteException e2) {
                    VLog.d(TAG, "reset clipboard input error:" + e2.getMessage());
                }
            }
        }
    }

    public void hideClipboardInput(IClipboard service, boolean animateExit) {
        synchronized (VivoRemoteClipboardInputImpl.class) {
            try {
                VLog.d(TAG, "stop clipboard");
                service.hideClipboardInput(animateExit);
            } catch (RemoteException e) {
                VLog.d(TAG, "stop clipboard input error:" + e.getMessage());
            }
            clearClipboardInput();
        }
    }

    public void reportExtractedText(IClipboard service, ExtractedText extractedText, View view) {
        synchronized (VivoRemoteClipboardInputImpl.class) {
            if (this.mVivoRemoteClipboardInputImpl == null || !this.mVivoRemoteClipboardInputImpl.sameServedView(view)) {
                VLog.d(TAG, "report extacted text impl:" + this.mVivoRemoteClipboardInputImpl);
                return;
            }
            try {
                service.updateExtractedText(extractedText);
            } catch (RemoteException e) {
                VLog.d(TAG, "update Extracted text error:" + e.getMessage());
            }
        }
    }

    public boolean isClipboardInputTargetView(IClipboard service, View view) {
        synchronized (VivoRemoteClipboardInputImpl.class) {
            if (this.mVivoRemoteClipboardInputImpl != null && !this.mVivoRemoteClipboardInputImpl.sameServedView(view)) {
                VLog.d(TAG, "dont clipboard input target view:" + view + " service:" + service);
                return false;
            }
            VLog.d(TAG, "clipboard input target view:" + view);
            return true;
        }
    }

    public boolean isClipboardInputShowing(IClipboard service) {
        try {
            return service.isClipboardInputShowing();
        } catch (RemoteException e) {
            VLog.d(TAG, "is clipboard input showing error:" + e.getMessage());
            return false;
        }
    }

    public boolean canShowClipboardInput(IClipboard service) {
        try {
            return service.canShowClipboardInput();
        } catch (RemoteException e) {
            VLog.d(TAG, "check clipboard input show error:" + e.getMessage());
            return false;
        }
    }

    public void showRemoteStatementDialog(IClipboard service, View view) {
        Handler vh;
        InputConnection ic;
        synchronized (VivoRemoteClipboardInputImpl.class) {
            try {
                vh = view.getHandler();
                EditorInfo editorInfo = new EditorInfo();
                ic = view.onCreateInputConnection(editorInfo);
                if (ic == null && TextView.class.isAssignableFrom(view.getClass())) {
                    ic = ((TextView) view).onVivoCreateInputConnectionForClipboard(editorInfo);
                }
            } catch (RemoteException e) {
                VLog.d(TAG, "showRemoteStatementDialog:" + e.getMessage());
            }
            if (ic == null) {
                clearClipboardInput();
                VLog.d(TAG, "show remote statement dialog ic is null");
                return;
            }
            Handler handler = null;
            try {
                handler = ic.getHandler();
            } catch (AbstractMethodError ignored) {
                VLog.d(TAG, "showRemoteStatementDialog ic getHandler:" + ignored.getMessage());
            }
            VivoRemoteClipboardInputImpl remoteClipboardInputImpl = new VivoRemoteClipboardInputImpl(handler != null ? handler.getLooper() : vh.getLooper(), ic, view);
            service.showRemoteStatementDialog(remoteClipboardInputImpl);
        }
    }

    public void closeClipboardInput() {
        synchronized (VivoRemoteClipboardInputImpl.class) {
            VLog.d(TAG, "close clipboard");
            clearClipboardInput();
        }
    }

    private void clearClipboardInput() {
        this.mServerView = null;
        this.mCurEditorInfo = null;
        if (this.mVivoRemoteClipboardInputImpl != null) {
            this.mVivoRemoteClipboardInputImpl.deactive();
        }
        this.mVivoRemoteClipboardInputImpl = null;
    }
}
