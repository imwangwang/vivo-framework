package android.view;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/* loaded from: classes.dex */
public class VivoLongScreenShotViewHelper {
    private static final boolean DBG = true;
    private static final RectComparator RECTCOMPARATOR = new RectComparator();
    private static final String TAG = "VivoLongScreenShotViewHelper";
    private final Rect mTempRect1 = new Rect();
    private final Rect mTempRect2 = new Rect();
    private final Rect mTempRect3 = new Rect();

    public VivoLongScreenShotViewHelper(Context context) {
    }

    private boolean shouldUpdateVivoViewContentParent(Rect viewRect, Rect rootRect, VivoViewContent parent, boolean isKeepLarge) {
        if (isLargerRect(viewRect, rootRect, isKeepLarge)) {
            return false;
        }
        return isLargerRect(parent.getRect(), rootRect, isKeepLarge);
    }

    public void findCoverVivoViewContentTraversal(int recursive, ViewGroup group, List<View> scanViews, List<VivoViewContent> coverContents, Rect rootRect, VivoViewContent parent, boolean isKeepLarger) {
        Rect srcRect;
        boolean z;
        boolean order;
        int index;
        int childrenCount;
        VivoViewContent tmpViewContent;
        VivoViewContent tmpViewContent2;
        VivoViewContent tmpViewContent3;
        int childIndex;
        VivoViewContent tmpViewContent22;
        ViewGroup viewGroup = group;
        boolean z2 = true;
        if (rootRect == null) {
            Rect srcRect2 = new Rect();
            viewGroup.getBoundsOnScreen(srcRect2, true);
            srcRect = srcRect2;
        } else {
            srcRect = rootRect;
        }
        if (parent == null) {
            z = true;
        } else {
            z = false;
        }
        boolean isNullForParent = z;
        ArrayList<View> preOrderChildList = group.buildOrderedChildList();
        if (preOrderChildList != null) {
            z2 = false;
        }
        boolean noPreorder = z2;
        if (noPreorder && group.isChildrenDrawingOrderEnabled()) {
            order = true;
        } else {
            order = false;
        }
        int childrenCount2 = group.getChildCount();
        VivoViewContent contentParent = parent;
        int index2 = childrenCount2 - 1;
        boolean clipToParent = false;
        while (index2 >= 0) {
            int childIndex2 = order ? viewGroup.getChildDrawingOrder(childrenCount2, index2) : index2;
            View child = noPreorder ? viewGroup.getChildAt(childIndex2) : preOrderChildList.get(childIndex2);
            if (child == null) {
                clipToParent = true;
                index = index2;
                childrenCount = childrenCount2;
            } else {
                boolean clipToParent2 = scanViews.isEmpty();
                if (!clipToParent2 && scanViews.contains(child)) {
                    break;
                }
                if (!child.isVisibleToUser()) {
                    scanViews.add(child);
                    index = index2;
                    childrenCount = childrenCount2;
                } else {
                    scanViews.add(child);
                    child.getBoundsOnScreen(this.mTempRect3, clipToParent);
                    if (!Rect.intersects(this.mTempRect3, srcRect)) {
                        index = index2;
                        childrenCount = childrenCount2;
                    } else if (!isTransparentViewGroup(child)) {
                        index = index2;
                        childrenCount = childrenCount2;
                        if (hasVisibleContentForView(child, srcRect, isKeepLarger)) {
                            if (isNullForParent) {
                                tmpViewContent = new VivoViewContent(child, this.mTempRect3, null);
                            } else {
                                tmpViewContent = contentParent;
                            }
                            VivoViewContent viewContent = new VivoViewContent(child, this.mTempRect3, tmpViewContent);
                            if (!judegeSideBar(this.mTempRect3, srcRect)) {
                                coverContents.add(viewContent);
                            }
                            contentParent = tmpViewContent;
                        }
                    } else {
                        if (isNullForParent) {
                            tmpViewContent2 = new VivoViewContent(child, this.mTempRect3, null);
                        } else {
                            VivoViewContent tmpViewContent4 = contentParent;
                            tmpViewContent2 = tmpViewContent4;
                        }
                        if (!isWaterMarkViewGroup(srcRect, (ViewGroup) child)) {
                            if (shouldUpdateVivoViewContentParent(this.mTempRect3, srcRect, tmpViewContent2, isKeepLarger)) {
                                childIndex = childIndex2;
                                tmpViewContent22 = new VivoViewContent(child, this.mTempRect3, null);
                            } else {
                                childIndex = childIndex2;
                                VivoViewContent tmpViewContent23 = tmpViewContent2;
                                tmpViewContent22 = tmpViewContent23;
                            }
                            List<VivoViewContent> childCoverContents = new ArrayList<>();
                            tmpViewContent3 = tmpViewContent2;
                            index = index2;
                            childrenCount = childrenCount2;
                            findCoverVivoViewContentTraversal(recursive + 1, (ViewGroup) child, scanViews, childCoverContents, srcRect, tmpViewContent22, isKeepLarger);
                            coverContents.addAll(childCoverContents);
                        } else {
                            tmpViewContent3 = tmpViewContent2;
                            index = index2;
                            childrenCount = childrenCount2;
                        }
                        contentParent = tmpViewContent3;
                    }
                }
                clipToParent = true;
            }
            index2 = index - 1;
            viewGroup = group;
            childrenCount2 = childrenCount;
        }
        if (preOrderChildList != null) {
            preOrderChildList.clear();
        }
    }

    public boolean isBottomBarRect(Rect rect, Rect srcRect) {
        if (rect.width() == srcRect.width() && rect.bottom == srcRect.bottom) {
            return true;
        }
        return false;
    }

    public boolean isLargerRect(Rect viewRect, Rect srcRect, boolean isLarger) {
        if (isLarger) {
            return false;
        }
        if (viewRect.contains(srcRect)) {
            return true;
        }
        Rect rect = new Rect();
        return rect.setIntersect(viewRect, srcRect) && rect.width() >= getFixedSize(srcRect.width()) && rect.height() >= getFixedSize(srcRect.height());
    }

    private int getFixedSize(int size) {
        return (size * 3) / 4;
    }

    private boolean isSmallerRect(Rect viewRect, int max) {
        return viewRect.width() <= max && viewRect.height() <= max;
    }

    private boolean isCenterCoverRect(Rect viewRect, Rect rootRect) {
        Rect centerRect = new Rect();
        setCenterRect(centerRect, rootRect, 3);
        return centerRect.contains(viewRect);
    }

    private boolean isTransparentDrawable(Drawable drawable) {
        if (drawable == null || -2 == drawable.getOpacity()) {
            return true;
        }
        return false;
    }

    private boolean isTransparentViewGroup(View view) {
        if (!(view instanceof GridView) && (view instanceof ViewGroup)) {
            return isTransparentDrawable(view.getBackground());
        }
        return false;
    }

    private void setCenterRect(Rect centerRect, Rect rect, int scale) {
        centerRect.set(rect);
        int width = rect.width() / scale;
        int height = rect.height() / scale;
        centerRect.inset(width, height);
    }

    private boolean hasVisibleContentForView(View view, Rect rect, boolean keepLarge) {
        view.getBoundsOnScreen(this.mTempRect1, true);
        if (isCenterCoverRect(this.mTempRect1, rect)) {
            return false;
        }
        if (!isTransparentDrawable(view.getBackground())) {
            return true;
        }
        if (!(view instanceof TextView)) {
            return view instanceof ImageView ? !isTransparentDrawable(((ImageView) view).getDrawable()) : (isLargerRect(this.mTempRect1, rect, keepLarge) || isSmallerRect(this.mTempRect1, 1)) ? false : true;
        }
        TextView textView = (TextView) view;
        if (!TextUtils.isEmpty(textView.getHint()) || !TextUtils.isEmpty(textView.getText())) {
            return true;
        }
        for (Drawable drawable : textView.getCompoundDrawables()) {
            if (!isTransparentDrawable(drawable)) {
                return true;
            }
        }
        return false;
    }

    private boolean isNeighboringRect(Rect rect1, Rect rect2) {
        return rect1.top == rect2.bottom;
    }

    private boolean isSameLineRect(Rect rect1, Rect rect2) {
        return rect1.top == rect2.top && rect1.bottom == rect2.bottom;
    }

    private boolean judegeSideBar(Rect rect, Rect srcRect) {
        if (rect.width() <= srcRect.width() / 3 && rect.height() >= (srcRect.height() * 2) / 5) {
            return true;
        }
        return false;
    }

    private boolean isWaterMarkViewGroup(Rect rootRect, ViewGroup group) {
        this.mTempRect2.setEmpty();
        boolean isAllTextView = true;
        int index = group.getChildCount() - 1;
        while (true) {
            if (index < 0) {
                break;
            }
            View child = group.getChildAt(index);
            if (!(child instanceof TextView)) {
                isAllTextView = false;
                break;
            }
            child.getBoundsOnScreen(this.mTempRect1, true);
            this.mTempRect2.union(this.mTempRect1);
            index--;
        }
        setCenterRect(this.mTempRect1, rootRect, 4);
        return isAllTextView && Rect.intersects(this.mTempRect2, this.mTempRect1);
    }

    public boolean isLargeWidth(View view, Rect rect) {
        return view.getWidth() > (rect.width() * 2) / 3;
    }

    public boolean isLargeHeight(Rect dst, Rect src) {
        return dst.height() > (src.height() * 2) / 5;
    }

    public static int computeVerticalScrollOffset(View view) {
        if (view == null) {
            return 0;
        }
        return view.computeVerticalScrollOffset();
    }

    public static int computeVerticalScrollExtent(View view) {
        if (view == null) {
            return 0;
        }
        return view.computeVerticalScrollExtent();
    }

    public static int computeVerticalScrollRange(View view) {
        if (view == null) {
            return 0;
        }
        return view.computeVerticalScrollRange();
    }

    public static void getBoundsOnScreen(View view, Rect outRect, boolean is) {
        if (view == null) {
            return;
        }
        view.getBoundsOnScreen(outRect, is);
    }

    public static CharSequence getAccessibilityClassName(View view) {
        return view.getAccessibilityClassName();
    }

    private static class RectComparator implements Comparator<Rect> {
        private RectComparator() {
        }

        @Override // java.util.Comparator
        public int compare(Rect rect1, Rect rect2) {
            int value = rect2.top - rect1.top;
            if (value != 0) {
                return rect2.left - rect1.left;
            }
            return value;
        }
    }

    public static class VivoViewContent {
        private final VivoViewContent mParent;
        private final Rect mRect;
        private final View mView;

        public VivoViewContent(View view, Rect rect, VivoViewContent parent) {
            Rect tmpRect = new Rect();
            this.mRect = tmpRect;
            this.mView = view;
            tmpRect.set(rect);
            this.mParent = parent;
        }

        public VivoViewContent getParent() {
            return this.mParent;
        }

        public View getView() {
            return this.mView;
        }

        public Rect getRect() {
            return this.mRect;
        }

        public String toString() {
            return "{Parent =" + this.mParent + ", Rect =" + this.mRect + ", View =" + this.mView + "}";
        }
    }

    public static boolean isWindowVisible(View view) {
        ViewRootImpl viewRoot;
        return (view == null || (viewRoot = view.getViewRootImpl()) == null || viewRoot.mAttachInfo == null || viewRoot.mAttachInfo.mWindowVisibility != 0) ? false : true;
    }
}
