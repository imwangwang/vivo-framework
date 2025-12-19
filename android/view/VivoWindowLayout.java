package android.view;

import android.app.ActivityThread;
import android.content.Context;
import android.graphics.Rect;
import android.util.VivoFreeformUtil;
import android.view.WindowInsets;
import android.view.WindowManager;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VivoWindowLayout implements IVivoWindowLayout {
    static final String TAG = VivoWindowLayout.class.getSimpleName();
    private boolean isMoveForIme;
    private boolean isVivoFreeformValid;
    private WindowLayout mWindowLayout;

    public VivoWindowLayout(WindowLayout windowLayout) {
        this.mWindowLayout = windowLayout;
    }

    public void dummy() {
    }

    public void adjustFrameForImeInFreeform(Rect outDisplayFrame, Rect outParentFrame, int windowingMode, WindowManager.LayoutParams attrs, InsetsState state) {
        int mOverlap;
        if (windowingMode != 106) {
            return;
        }
        InsetsSource source = state.getSource(WindowInsets.Type.vivoFreeformIme());
        int height = source != null ? source.getFrame().height() : 0;
        if (height != 0 && (mOverlap = height) < 0) {
            Context context = ActivityThread.currentApplication();
            if (context == null || VivoFreeformUtil.isImeShowing(context)) {
                VLog.d(TAG, "adjustFrameForImeInFreeform for: " + ((Object) attrs.getTitle()) + "   " + mOverlap);
                outParentFrame.set(outParentFrame.left, outParentFrame.top, outParentFrame.right, outParentFrame.bottom + mOverlap);
                outDisplayFrame.set(outDisplayFrame.left, outDisplayFrame.top, outDisplayFrame.right, outDisplayFrame.bottom + mOverlap);
                return;
            }
            VLog.d(TAG, "adjustFrameForImeInFreeform for: " + ((Object) attrs.getTitle()) + " ime not showing for + " + context.getUserId());
        }
    }

    public void applyGravityForScale(int gravity, int w, int h, Rect container, int xAdj, int yAdj, Rect outRect, float compatScale) {
        Rect localContainer = new Rect(container);
        localContainer.set(container.left, container.top, Math.round(container.left + (container.width() * compatScale)), Math.round(container.top + (container.height() * compatScale)));
        switch (gravity & 6) {
            case 0:
                outRect.left = localContainer.left + Math.round(((localContainer.right - localContainer.left) - (w * compatScale)) / 2.0f) + xAdj;
                outRect.right = outRect.left + w;
                if ((gravity & 8) == 8) {
                    if (outRect.left < localContainer.left) {
                        outRect.left = localContainer.left;
                    }
                    if (outRect.left + (outRect.width() * compatScale) > localContainer.right) {
                        outRect.left = localContainer.right - Math.round(outRect.width() * compatScale);
                        outRect.right = outRect.left + w;
                        break;
                    }
                }
                break;
            case 1:
            case 3:
            default:
                outRect.left = container.left + xAdj;
                outRect.right = container.right + xAdj;
                break;
            case 2:
                outRect.left = localContainer.left + xAdj;
                outRect.right = outRect.left + w;
                if ((gravity & 8) == 8 && outRect.right > localContainer.right) {
                    outRect.right = localContainer.right;
                }
                if (outRect.left + (outRect.width() * compatScale) > localContainer.right) {
                    outRect.left = localContainer.right - Math.round(outRect.width() * compatScale);
                    outRect.right = outRect.left + w;
                    break;
                }
                break;
            case 4:
                outRect.right = localContainer.right - xAdj;
                outRect.left = outRect.right - w;
                outRect.left = Math.round((outRect.left + w) - (w * compatScale));
                outRect.right = outRect.left + w;
                if ((gravity & 8) == 8 && outRect.left < localContainer.left) {
                    outRect.left = localContainer.left;
                    break;
                }
                break;
        }
        switch (gravity & 96) {
            case 0:
                outRect.top = localContainer.top + Math.round(((localContainer.bottom - localContainer.top) - (h * compatScale)) / 2.0f) + yAdj;
                outRect.bottom = outRect.top + h;
                if ((gravity & 128) == 128) {
                    if (outRect.top < localContainer.top) {
                        outRect.top = localContainer.top;
                    }
                    if (outRect.top + (outRect.height() * compatScale) > localContainer.bottom) {
                        outRect.top = localContainer.bottom - Math.round(outRect.height() * compatScale);
                        outRect.bottom = outRect.top + h;
                        break;
                    }
                }
                break;
            case 32:
                outRect.top = localContainer.top + yAdj;
                outRect.bottom = outRect.top + h;
                if ((gravity & 128) == 128 && outRect.bottom > localContainer.bottom) {
                    outRect.bottom = localContainer.bottom;
                    break;
                }
                break;
            case 64:
                outRect.bottom = localContainer.bottom - yAdj;
                outRect.top = Math.round(outRect.bottom - (h * compatScale));
                outRect.bottom = outRect.top + h;
                if ((gravity & 128) == 128 && outRect.top < localContainer.top) {
                    outRect.top = localContainer.top;
                }
                if (outRect.top + (outRect.height() * compatScale) > localContainer.bottom) {
                    outRect.top = localContainer.bottom - Math.round(outRect.height() * compatScale);
                    outRect.bottom = outRect.top + h;
                    break;
                }
                break;
            default:
                outRect.top = container.top + yAdj;
                outRect.bottom = container.bottom + yAdj;
                break;
        }
    }
}
