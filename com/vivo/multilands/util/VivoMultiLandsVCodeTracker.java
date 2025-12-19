package com.vivo.multilands.util;

import android.util.VivoMwUtils;
import com.vivo.common.provider.Calendar;
import com.vivo.vcodetransbase.EventTransfer;
import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VivoMultiLandsVCodeTracker {
    public static final String EVENT_A330_10103 = "A330|10103";
    public static final String EVENT_A330_10131 = "A330|10131";
    public static final String EVENT_A330_10132 = "A330|10132";
    public static final String EVENT_A330_10133 = "A330|10133";
    public static final String EVENT_A330_10134 = "A330|10134";
    public static final String EVENT_A330_10135 = "A330|10135";
    public static final String MODULE_ID = "A330";
    private static final String TAG = "VivoMultiLandsVCode";
    private static final String UUID = "uuid";
    private static VivoMultiLandsVCodeTracker sInstance;

    public static VivoMultiLandsVCodeTracker getInstance() {
        VivoMultiLandsVCodeTracker vivoMultiLandsVCodeTracker;
        synchronized (VivoMultiLandsVCodeTracker.class) {
            if (sInstance == null) {
                sInstance = new VivoMultiLandsVCodeTracker();
            }
            vivoMultiLandsVCodeTracker = sInstance;
        }
        return vivoMultiLandsVCodeTracker;
    }

    private void trackEventData(final String eventId, final HashMap<String, String> params, final String pkg, final boolean isVirtualDevice, final MultiLandsTaskScene scene) {
        ExecutorService exec = Executors.newSingleThreadExecutor();
        try {
            exec.execute(new Runnable() { // from class: com.vivo.multilands.util.VivoMultiLandsVCodeTracker$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() throws IllegalArgumentException {
                    VivoMultiLandsVCodeTracker.lambda$trackEventData$0(params, pkg, eventId, isVirtualDevice, scene);
                }
            });
        } finally {
            exec.shutdown();
        }
    }

    static /* synthetic */ void lambda$trackEventData$0(HashMap params, String pkg, String eventId, boolean isVirtualDevice, MultiLandsTaskScene scene) throws IllegalArgumentException {
        params.put("app", pkg);
        if (EVENT_A330_10103.equals(eventId)) {
            params.put("screen_type", (!VivoMwUtils.IS_FOLD_SCREEN_DEVICE || isVirtualDevice) ? "0" : "1");
        } else {
            params.put("screen_type", isVirtualDevice ? "1" : "0");
        }
        params.put("scene", scene.type);
        params.put(UUID, UUID.randomUUID().toString());
        EventTransfer.getInstance().singleEvent(MODULE_ID, eventId, System.currentTimeMillis(), 0L, params);
        VSlog.i(TAG, "multilands vcode track event: " + eventId + ", params: " + params);
    }

    public void trackDragDividerResult(String pkg, float finalRate, boolean isHorizontal, boolean isVirtualDevice, boolean isDamping, DragResult dragResult, float firstRate, MultiLandsTaskScene scene) {
        HashMap<String, String> params = new HashMap<>();
        params.put("final_rate", formatRatio(finalRate));
        params.put("type", isHorizontal ? "horizontal" : "vertical");
        params.put("damping", isDamping ? "1" : "0");
        params.put("result", dragResult.type);
        params.put("first_rate", formatRatio(firstRate));
        trackEventData(EVENT_A330_10131, params, pkg, isVirtualDevice, scene);
    }

    public void trackSwitchToMultiLands(String pkg, boolean isVirtualDevice, MultiLandsTaskScene scene) {
        trackEventData(EVENT_A330_10132, new HashMap<>(), pkg, isVirtualDevice, scene);
    }

    public void trackShowDragTip(String pkg, boolean isVirtualDevice, DragTipContent dragTipContent, MultiLandsTaskScene scene) {
        HashMap<String, String> params = new HashMap<>();
        params.put("content", dragTipContent.content);
        trackEventData(EVENT_A330_10133, params, pkg, isVirtualDevice, scene);
    }

    public void trackExitDragFull(String pkg, boolean isVirtualDevice, ExitDragFullWay exitDragFullWay, long duration, MultiLandsTaskScene scene) {
        HashMap<String, String> params = new HashMap<>();
        params.put("type", exitDragFullWay.type);
        params.put("duration", duration + "");
        trackEventData(EVENT_A330_10134, params, pkg, isVirtualDevice, scene);
    }

    public void trackShowDragFullFB(String pkg, boolean isVirtualDevice, boolean onLeftSide, boolean isHorizontal, float location, MultiLandsTaskScene scene) {
        HashMap<String, String> params = new HashMap<>();
        params.put("side", onLeftSide ? "1" : "2");
        params.put("type", isHorizontal ? "horizontal" : "vertical");
        params.put(Calendar.Calendars.LOCATION, formatRatio(location));
        trackEventData(EVENT_A330_10135, params, pkg, isVirtualDevice, scene);
    }

    public void trackClickAssoBtn(String pkg, boolean isVirtualDevice, boolean isHorizontal, boolean isInMlandsAssoState, MultiLandsTaskScene scene) {
        HashMap<String, String> params = new HashMap<>();
        params.put("type", isHorizontal ? "horizontal" : "vertical");
        params.put("is_click", isInMlandsAssoState ? "4" : "3");
        params.put("connect", isInMlandsAssoState ? "1" : "2");
        trackEventData(EVENT_A330_10103, params, pkg, isVirtualDevice, scene);
    }

    private String formatRatio(float ratio) {
        return ((int) (ratio * 100.0f)) + ":" + (100 - ((int) (100.0f * ratio)));
    }

    public enum DragResult {
        IN_MULTILANDS("1"),
        IN_DRAGFULL("2"),
        UNSUPPORT_DRAGFULL("3");

        private final String type;

        DragResult(String type) {
            this.type = type;
        }
    }

    public enum DragTipContent {
        SUPPORT_DRAG_TO_FULLSCREEN("1");

        private final String content;

        DragTipContent(String content) {
            this.content = content;
        }
    }

    public enum ExitDragFullWay {
        CLICK_DRAGFULL_FLOAT_BUTTON("1"),
        DRAG_DIVIDER("2"),
        PROCESS_DIED("3");

        private final String type;

        ExitDragFullWay(String type) {
            this.type = type;
        }
    }
}
