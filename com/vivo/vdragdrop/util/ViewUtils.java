package com.vivo.vdragdrop.util;

import android.graphics.PointF;
import android.graphics.Rect;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.TextView;
import com.vivo.vdragdrop.bean.ViewBean;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.function.ToIntFunction;

/* loaded from: classes.dex */
public class ViewUtils {
    private static final String TAG = "ViewUtils";
    private static int loopCount = 0;

    private ViewUtils() {
    }

    public static Bundle getViewTreeData(ViewBean viewBean) {
        if (viewBean == null || viewBean.getDownViewRef() == null || viewBean.getDownViewRef().get() == null) {
            return null;
        }
        Bundle bundle = new Bundle();
        try {
            View view = viewBean.getDownViewRef().get();
            Bundle target = getTargetBundle(view, viewBean.getDownViewMillis());
            Bundle sibling = getSiblingBundle(view);
            Bundle parent = getParentBundle(view);
            Bundle parentSibling = getParentSiblingBundle(view);
            Bundle siblingChildren = getSiblingChildernBundle(view, sibling.getCharSequenceArrayList("widgets_name"));
            bundle.putBundle("target", target);
            bundle.putBundle("sibling", sibling);
            bundle.putBundle("parent", parent);
            bundle.putBundle("parent_sibling", parentSibling);
            bundle.putBundle("sibling_children", siblingChildren);
            bundle.putString("target_app_version_name", PackageUtils.getVersionName(view.getContext()));
        } catch (Exception e) {
            Logger.e(TAG, "[getViewTreeData]  exception is " + e, new Exception());
        }
        return bundle;
    }

    private static Bundle getTargetBundle(View view, long touchMillis) {
        if (view == null) {
            return null;
        }
        Bundle bundle = new Bundle();
        bundle.putLong("target_touch_timestamp", touchMillis);
        bundle.putParcelable("target_view_rect", getLocationOnScreen(view));
        bundle.putString("target_view_classname", view.getClass().getName());
        bundle.putString("widget_name", view.getClass().getSimpleName());
        bundle.putInt("hash_code", view.hashCode());
        return bundle;
    }

    private static Bundle getSiblingBundle(View view) {
        Bundle bundle = new Bundle();
        if (view == null) {
            return bundle;
        }
        ArrayList<CharSequence> widgets = new ArrayList<>();
        ArrayList<Integer> hashCodes = new ArrayList<>();
        if (view.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) view.getParent();
            for (int i = 0; i < parent.getChildCount(); i++) {
                View child = parent.getChildAt(i);
                if (child != null && !child.equals(view) && child.getVisibility() == 0) {
                    widgets.add(child.getClass().getSimpleName());
                    hashCodes.add(Integer.valueOf(child.hashCode()));
                }
            }
            bundle.putIntegerArrayList("hash_codes", hashCodes);
            bundle.putCharSequenceArrayList("widgets_name", widgets);
            return bundle;
        }
        return bundle;
    }

    private static Bundle getParentBundle(View view) {
        Bundle bundle = new Bundle();
        if (view == null) {
            return bundle;
        }
        ViewParent parent = view.getParent();
        if (parent instanceof View) {
            parent = view.getParent();
        }
        bundle.putString("widget_name", parent == null ? "" : parent.getClass().getSimpleName());
        bundle.putInt("hash_code", parent == null ? -1 : parent.hashCode());
        return bundle;
    }

    private static Bundle getParentSiblingBundle(View view) {
        Bundle bundle = new Bundle();
        if (view == null) {
            return bundle;
        }
        ArrayList<CharSequence> widgets = new ArrayList<>();
        ArrayList<Integer> hashCodes = new ArrayList<>();
        if (view.getParent() != null && (view.getParent().getParent() instanceof ViewGroup)) {
            ViewGroup grandParent = (ViewGroup) view.getParent().getParent();
            for (int i = 0; i < grandParent.getChildCount(); i++) {
                View child = grandParent.getChildAt(i);
                if (child != null && !child.equals(view.getParent()) && child.getVisibility() == 0) {
                    widgets.add(child.getClass().getSimpleName());
                    hashCodes.add(Integer.valueOf(child.hashCode()));
                }
            }
            bundle.putIntegerArrayList("hash_codes", hashCodes);
            bundle.putCharSequenceArrayList("widgets_name", widgets);
            return bundle;
        }
        return bundle;
    }

    private static Bundle getSiblingChildernBundle(View view, ArrayList<CharSequence> siblingNames) {
        Bundle bundle = new Bundle();
        if (view == null || !(view.getParent() instanceof ViewGroup) || siblingNames == null || siblingNames.isEmpty()) {
            return bundle;
        }
        ArrayList<CharSequence> widgets = new ArrayList<>();
        ArrayList<Integer> hashCodes = new ArrayList<>();
        ViewGroup parent = (ViewGroup) view.getParent();
        for (int b = 0; b < siblingNames.size(); b++) {
            for (int i = 0; i < parent.getChildCount(); i++) {
                View child = parent.getChildAt(i);
                if (child != null && !child.equals(view) && child.getClass().getSimpleName().contentEquals(siblingNames.get(b)) && (child instanceof ViewGroup) && child.getVisibility() == 0) {
                    for (int j = 0; j < ((ViewGroup) child).getChildCount(); j++) {
                        View child1 = ((ViewGroup) child).getChildAt(j);
                        if (child1 != null && child.getVisibility() == 0) {
                            widgets.add(child1.getClass().getSimpleName());
                            hashCodes.add(Integer.valueOf(child1.hashCode()));
                        }
                    }
                }
            }
        }
        bundle.putIntegerArrayList("hash_codes", hashCodes);
        bundle.putCharSequenceArrayList("widgets_name", widgets);
        return bundle;
    }

    public static List<ViewBean> findTargetView(List<ViewBean> viewBeans, PointF lastDownPoint) {
        try {
            List<ViewBean> touchViewBeans = findTouchViews(viewBeans);
            if (touchViewBeans.isEmpty()) {
                Logger.w(TAG, "[findTargetView] abort, touchViewBeans is null or empty " + touchViewBeans);
                return touchViewBeans;
            }
            loopCount = 0;
            List<ViewBean> targetViewBeans = new LinkedList<>();
            for (ViewBean viewBean : touchViewBeans) {
                findTouchView(viewBean, lastDownPoint, targetViewBeans);
            }
            return targetViewBeans;
        } catch (Exception e) {
            Logger.e(TAG, "[findTargetView] exception is " + e);
            return new ArrayList();
        }
    }

    private static void findTouchView(ViewBean viewBean, PointF lastDownPoint, List<ViewBean> targetViews) {
        View view = viewBean.getDownViewRef().get();
        if ((view instanceof ViewGroup) && !(view instanceof WebView) && !isPartnerWebView(view)) {
            findTouchViewRecurse(viewBean, lastDownPoint, targetViews);
        } else {
            targetViews.add(viewBean);
        }
    }

    private static boolean isValidRect(View view, int locationX, int locationY) {
        Rect rect = getLocationOnScreen(view);
        return isVisible(view) && rect != null && rect.contains(locationX, locationY);
    }

    private static boolean isVisible(View view) {
        return view != null && view.getVisibility() == 0 && view.getWidth() > 0 && view.getHeight() > 0;
    }

    private static Rect getLocationOnScreen(View view) {
        if (view == null) {
            return null;
        }
        Rect rect = new Rect();
        int[] location = new int[2];
        view.getLocationInWindow(location);
        rect.set(location[0], location[1], location[0] + view.getWidth(), location[1] + view.getHeight());
        return rect;
    }

    private static void findTouchViewRecurse(ViewBean viewBean, PointF pointF, List<ViewBean> viewBeans) {
        ViewGroup viewGroup;
        int childCount;
        if (loopCount > 10000) {
            Logger.w(TAG, "[findTouchViewRecurse] break loop is too long");
            return;
        }
        loopCount++;
        int locationX = (int) pointF.x;
        int locationY = (int) pointF.y;
        View view = viewBean.getDownViewRef().get();
        if ((view instanceof WebView) || (!(view instanceof ViewGroup) && isValidRect(view, locationX, locationY))) {
            WeakReference<View> viewWeakReference = new WeakReference<>(view);
            viewBeans.add(new ViewBean(viewBean.getDownViewMillis(), viewWeakReference));
            if (((view instanceof TextView) && TextUtils.isEmpty(((TextView) view).getText())) || ((view instanceof ImageView) && ((ImageView) view).getDrawable() == null)) {
                viewBeans.remove(viewWeakReference);
                return;
            }
            return;
        }
        if ((view instanceof ViewGroup) && (childCount = (viewGroup = (ViewGroup) view).getChildCount()) > 0) {
            for (int i = childCount - 1; i >= 0; i--) {
                findTouchViewRecurse(new ViewBean(viewBean.getDownViewMillis(), new WeakReference(viewGroup.getChildAt(i))), pointF, viewBeans);
            }
        }
    }

    private static List<ViewBean> findTouchViews(List<ViewBean> viewBeans) {
        if (viewBeans == null || viewBeans.isEmpty()) {
            Logger.w(TAG, "[findTouchViews] abort, viewBeans is null or empty " + viewBeans);
            return new ArrayList();
        }
        List<ViewBean> views = new LinkedList<>();
        View group = null;
        int i = viewBeans.size();
        while (true) {
            i--;
            if (i <= -1) {
                break;
            }
            ViewBean viewBean = viewBeans.get(i);
            View view = viewBean.getDownViewRef().get();
            if (view != null && ((view instanceof WebView) || isPartnerWebView(view) || !(view instanceof ViewGroup))) {
                views.add(new ViewBean(viewBean.getDownViewMillis(), viewBean.getDownViewRef()));
            }
            if ((view instanceof ViewGroup) && (view.isClickable() || view.isLongClickable())) {
                group = getSmallView(group, view);
            }
        }
        if (views.isEmpty()) {
            if (group != null) {
                views.add(new ViewBean(System.currentTimeMillis(), new WeakReference(group)));
                return views;
            }
            viewBeans.sort(Comparator.comparingInt(new ToIntFunction() { // from class: com.vivo.vdragdrop.util.ViewUtils.1
                @Override // java.util.function.ToIntFunction
                public final int applyAsInt(Object obj) {
                    return ViewUtils.getViewSize((View) ((WeakReference) obj).get());
                }
            }));
            views.add(viewBeans.get(0));
        }
        return views;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getViewSize(View view) {
        if (view == null) {
            return Integer.MAX_VALUE;
        }
        return view.getWidth() + view.getHeight();
    }

    private static boolean isPartnerWebView(View view) {
        return (view instanceof ViewGroup) && view.getClass().getSimpleName().toLowerCase(Locale.ENGLISH).contains("web");
    }

    private static View getSmallView(View originalView, View compareView) {
        if (originalView == null) {
            return compareView;
        }
        if (compareView == null) {
            return originalView;
        }
        return getViewSize(originalView) > getViewSize(compareView) ? compareView : originalView;
    }
}
