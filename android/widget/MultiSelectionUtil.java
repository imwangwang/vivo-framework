package android.widget;

import android.view.MotionEvent;
import android.view.View;
import com.vivo.common.animation.ListAnimatorManager;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class MultiSelectionUtil {
    public static final int DOWN = 0;
    public static final int MOVE = 1;
    private static final String TAG = "MultiSelectionUtil";
    private boolean isChecked;
    private boolean isEditMode;
    private boolean isEnable;
    private boolean isFirstItemCheckedState;
    private boolean isMultiSelectedState;
    private int mFrom;
    private ListView mListView;
    public ListAnimatorManager.MultiSelectionPositionListener mMultiSelectionPositionListener;
    private int mTo;
    private int moverscrollDistance;
    private boolean isDebug = false;
    private List<Integer> mSeledtedItemlist = new ArrayList();

    public MultiSelectionUtil(ListView listView) {
        this.mListView = listView;
        this.mListView.requestDisallowInterceptTouchEvent(true);
    }

    public void setEditMode(boolean editMode) {
        this.isEditMode = editMode;
    }

    public void setMultiSelectionEnable(boolean isEnable) {
        this.isEnable = isEnable;
    }

    public void setRange(int mFrom, int mTo) {
        this.mFrom = mFrom;
        this.mTo = mTo;
    }

    public void setOnMultiSelectionPositionListener(ListAnimatorManager.MultiSelectionPositionListener mMultiSelectionPositionListener) {
        this.mMultiSelectionPositionListener = mMultiSelectionPositionListener;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public boolean onTouch(View v, MotionEvent event) {
        if (!this.isEnable || !this.isEditMode) {
            return false;
        }
        this.mListView.setTranscriptMode(0);
        this.mListView.setScrollContainer(false);
        int moveX = (int) event.getX();
        int moveY = (int) event.getY();
        if (0 != 0 && moveY < this.moverscrollDistance) {
            return false;
        }
        int mFirstItemPosition = this.mListView.getHeaderViewsCount();
        int mLastItemPosition = (this.mListView.getCount() - this.mListView.getFooterViewsCount()) - 1;
        int itemPosition = this.mListView.pointToPosition(moveX, moveY);
        if (this.isDebug) {
            VLog.d(TAG, "itemPosition: " + itemPosition);
        }
        switch (event.getAction()) {
            case 0:
                if (event.getX() > this.mTo || event.getX() < this.mFrom || itemPosition < 0 || itemPosition > mLastItemPosition || itemPosition < mFirstItemPosition) {
                    this.isMultiSelectedState = false;
                    return false;
                }
                this.isMultiSelectedState = true;
                this.mSeledtedItemlist.clear();
                onSelect(itemPosition, 0);
                this.isChecked = this.mListView.isItemChecked(itemPosition);
                this.mSeledtedItemlist.add(Integer.valueOf(itemPosition));
                return true;
            case 1:
            case 3:
                if (!this.isMultiSelectedState) {
                    return false;
                }
                if (this.mMultiSelectionPositionListener != null) {
                    this.mMultiSelectionPositionListener.onSelectedPosition(this.mSeledtedItemlist, this.isChecked);
                }
                this.isMultiSelectedState = false;
                return true;
            case 2:
                if (!this.isMultiSelectedState) {
                    return false;
                }
                if (itemPosition >= 0 && !this.mSeledtedItemlist.contains(Integer.valueOf(itemPosition))) {
                    onSelect(itemPosition, 1);
                    this.mSeledtedItemlist.add(Integer.valueOf(itemPosition));
                }
                return true;
            default:
                return true;
        }
    }

    private void onSelect(int itemPosition, int action) {
        if (action == 0) {
            this.isFirstItemCheckedState = this.mListView.isItemChecked(itemPosition);
        }
        this.mListView.setItemChecked(itemPosition, !this.isFirstItemCheckedState);
    }
}
