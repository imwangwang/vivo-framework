package android.view;

import android.os.SystemClock;
import android.os.SystemProperties;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VivoInputEventReceiverImpl implements IVivoInputEventReceiver {
    private static final String TAG = "InputEventReceiver";
    static int nDebug = 0;
    static long sLastTime = -1;
    private InputChannel mInputChannel;

    public VivoInputEventReceiverImpl(InputChannel inputChannel) {
        this.mInputChannel = inputChannel;
    }

    public static void loadInputLogStatus() {
        InputEventReceiver.DEBUG_VIVO_CTRL = SystemProperties.get("persist.sys.log.ctrl", "no").equals("yes");
        InputEventReceiver.DEBUG_VIVO_INPUT = SystemProperties.get("persist.sys.input.log", "no").equals("yes");
        InputEventReceiver.DEBUG_VIVO_MOTION = SystemProperties.get("persist.sys.input.motionlog", "no").equals("yes");
    }

    private static boolean checkTimeInterval() {
        if (sLastTime == -1) {
            sLastTime = SystemClock.elapsedRealtime();
        }
        if (SystemClock.elapsedRealtime() - sLastTime > 60000) {
            sLastTime = SystemClock.elapsedRealtime();
            return true;
        }
        return false;
    }

    public void debugVivoInputEvent(String tag, InputEvent event) {
        if (InputEventReceiver.DEBUG_VIVO_CTRL || InputEventReceiver.DEBUG_VIVO_INPUT) {
            if (event == null) {
                return;
            }
            if ((event instanceof MotionEvent) && (event.getSource() & 2) != 0) {
                MotionEvent motionEvent = (MotionEvent) event;
                if (InputEventReceiver.DEBUG_VIVO_MOTION) {
                    VLog.d(TAG, tag + " ,vLog[" + this.mInputChannel + "] ,event=" + event);
                    return;
                }
                if (motionEvent.getAction() != 2 && motionEvent.getAction() != 7 && motionEvent.getAction() != 8 && motionEvent.getAction() != 4) {
                    if (InputEventReceiver.DEBUG_VIVO_INPUT || isWindowChannel()) {
                        VLog.d(TAG, tag + " ,vLog[" + this.mInputChannel + "] ,event=" + event);
                        return;
                    }
                    return;
                }
                return;
            }
            if (event instanceof KeyEvent) {
                KeyEvent keyEvent = (KeyEvent) event;
                VLog.d(TAG, tag + " ,vLog[" + this.mInputChannel + "] ,event=" + keyEvent);
                return;
            }
            return;
        }
        if (event != null && (event instanceof KeyEvent)) {
            KeyEvent kevent = (KeyEvent) event;
            if ((kevent.getKeyCode() == 4 || kevent.getKeyCode() == 24) && kevent.getAction() == 1) {
                nDebug++;
                if (nDebug == 10) {
                    nDebug = 0;
                    if (isWindowChannel()) {
                        InputEventReceiver.DEBUG_VIVO_CTRL = SystemProperties.get("persist.sys.log.ctrl", "no").equals("yes");
                    }
                }
            }
        }
    }

    private boolean isWindowChannel() {
        return (this.mInputChannel == null || this.mInputChannel.getName() == null || this.mInputChannel.getName().contains("WindowManager") || this.mInputChannel.getName().contains("input_hook") || this.mInputChannel.getName().contains("PointerEventDispatcher") || this.mInputChannel.getName().contains("ThreeFingerGesture") || this.mInputChannel.getName().contains("SmartMultiWindowGesture")) ? false : true;
    }

    public void dummy() {
    }
}
