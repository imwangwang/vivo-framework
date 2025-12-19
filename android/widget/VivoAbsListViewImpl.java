package android.widget;

import android.util.SparseArray;
import android.view.View;
import com.android.internal.policy.DecorView;
import com.vivo.common.utils.VLog;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VivoAbsListViewImpl implements IVivoAbsListView {
    private static final String TAG = "VivoAbsListViewImpl";
    private static final String TENCENT_MM = "com.tencent.mm";
    private SparseArray<VivoListViewItemRecord> mItemRecords;

    public void perfBoost(String packageName) {
        try {
            "com.tencent.mm".equals(packageName);
        } catch (Exception e) {
            VSlog.e(TAG, "perfBoost fail");
        }
    }

    public void recordItemInfo(AbsListView listView, int firstPostion) {
        View firstView = listView.getChildAt(0);
        if (firstView != null) {
            int height = firstView.getHeight();
            VivoListViewItemRecord record = this.mItemRecords.get(firstPostion);
            if (record == null) {
                VLog.d(TAG, "recordItemInfo record is null firstPostion: " + firstPostion + " " + this);
                this.mItemRecords.put(firstPostion, new VivoListViewItemRecord(firstView.getTop(), height));
            } else if (record != null && height > record.getHeight()) {
                VLog.d(TAG, "recordItemInfo record update height firstPostion: " + firstPostion + " " + this);
                record.setTop(firstView.getTop());
                record.setHeight(height);
                this.mItemRecords.put(firstPostion, record);
            }
        }
    }

    public int getListScrollHeight(AbsListView listView, int firstPostion) {
        View firstView = listView.getChildAt(0);
        int height = 0;
        int devideHeight = 0;
        if (listView instanceof ListView) {
            devideHeight = ((ListView) listView).getDividerHeight();
            VLog.d(TAG, "devideHeight: " + devideHeight);
        }
        for (int i = 0; i < firstPostion; i++) {
            VivoListViewItemRecord record = this.mItemRecords.get(i);
            if (record != null) {
                height += record.getHeight();
                VLog.d(TAG, "getListScrollHeight record.height:" + record.getHeight() + " i: " + i);
            } else {
                int averageHeight = height / (i + 1);
                height += averageHeight;
                VLog.d(TAG, "getListScrollHeight record is null, instead by average height: " + averageHeight);
            }
        }
        if (devideHeight > 0) {
            height += devideHeight * firstPostion;
        }
        this.mItemRecords.get(firstPostion);
        if (firstView != null) {
            height -= firstView.getTop();
        }
        int listviewPaddingTop = listView.getPaddingTop();
        int height2 = height + listviewPaddingTop;
        VLog.d(TAG, "getListScrollHeight height:" + height2 + " listviewPaddingTop: " + listviewPaddingTop);
        return height2;
    }

    public void requestLayoutInVivoFreeformMode(View v) {
        DecorView rootView = v.getRootView();
        if (rootView != null && (rootView instanceof DecorView) && rootView.mVivoDecorView != null && rootView.mVivoDecorView.isInVivoFreeform()) {
            v.requestLayout();
        }
    }

    public void initRecordItem(SparseArray<VivoListViewItemRecord> list) {
        this.mItemRecords = list;
    }

    public void onRestoreInstanceStateRecordItem(SparseArray<VivoListViewItemRecord> list) {
        if (list == null) {
            return;
        }
        this.mItemRecords.clear();
        for (int i = 0; i < list.size(); i++) {
            this.mItemRecords.put(list.keyAt(i), list.valueAt(i));
        }
    }
}
