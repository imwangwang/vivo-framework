package com.android.internal.view.menu;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import com.android.internal.view.menu.VivoIconMenuItemView;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VivoIconMenuViewGroup extends LinearLayout {
    private final boolean DEBUG;
    private final String TAG;
    private VivoIconMenuItemView mCheckedView;
    private Context mContext;

    public VivoIconMenuViewGroup(Context context) {
        this(context, null);
    }

    public VivoIconMenuViewGroup(Context context, AttributeSet attr) {
        this(context, attr, 0);
    }

    public VivoIconMenuViewGroup(Context context, AttributeSet attr, int defAttrStyle) {
        super(context, attr, defAttrStyle);
        this.TAG = "VivoIconMenuViewGroup";
        this.DEBUG = true;
        this.mContext = null;
        this.mCheckedView = null;
        this.mContext = context;
        setOnHierarchyChangeListener(new MenuViewOnHierarchyChangeListener());
    }

    @Override // android.view.ViewGroup
    public void addView(View child, int index, ViewGroup.LayoutParams params) {
        View checkableView = findCheckableItemView(child);
        if (checkableView instanceof VivoIconMenuItemView) {
            VivoIconMenuItemView button = (VivoIconMenuItemView) checkableView;
            if (button.isChecked() && button.singleChoice()) {
                if (this.mCheckedView != null) {
                    button.setChecked(false);
                }
                this.mCheckedView = button;
            }
            ((VivoIconMenuItemView) child).setOnCheckedChangeListener(new CheckedChangeListener());
        }
        super.addView(child, index, params);
    }

    private View findCheckableItemView(View rootView) {
        if (rootView instanceof VivoIconMenuItemView) {
            return rootView;
        }
        if (!(rootView instanceof ViewGroup)) {
            return null;
        }
        ViewGroup parent = (ViewGroup) rootView;
        int childCount = parent.getChildCount();
        View checkView = null;
        for (int i = 0; i < childCount; i++) {
            checkView = findCheckableItemView(parent.getChildAt(i));
            if (checkView instanceof VivoIconMenuItemView) {
                break;
            }
        }
        return checkView;
    }

    private class MenuViewOnHierarchyChangeListener implements ViewGroup.OnHierarchyChangeListener {
        private MenuViewOnHierarchyChangeListener() {
        }

        @Override // android.view.ViewGroup.OnHierarchyChangeListener
        public void onChildViewAdded(View parent, View child) {
            VLog.d("VivoIconMenuViewGroup", "add view in the ViewTree");
            if (child instanceof VivoIconMenuItemView) {
                VivoIconMenuItemView itemView = (VivoIconMenuItemView) child;
                if (itemView.singleChoice() && itemView.isChecked()) {
                    if (VivoIconMenuViewGroup.this.mCheckedView != null) {
                        VivoIconMenuViewGroup.this.mCheckedView.setChecked(false);
                    }
                    VivoIconMenuViewGroup.this.mCheckedView = itemView;
                }
                itemView.setOnCheckedChangeListener(new CheckedChangeListener());
            }
            if (child instanceof ViewGroup) {
                ((ViewGroup) child).setOnHierarchyChangeListener(VivoIconMenuViewGroup.this.new MenuViewOnHierarchyChangeListener());
            }
        }

        @Override // android.view.ViewGroup.OnHierarchyChangeListener
        public void onChildViewRemoved(View parent, View child) {
            VLog.d("VivoIconMenuViewGroup", "remove view from the ViewTree");
        }
    }

    private class CheckedChangeListener implements VivoIconMenuItemView.OnCheckedChangeListener {
        private CheckedChangeListener() {
        }

        @Override // com.android.internal.view.menu.VivoIconMenuItemView.OnCheckedChangeListener
        public void onCheckedChange(VivoIconMenuItemView view, boolean isChecked) {
            if (view.singleChoice() && isChecked) {
                if (VivoIconMenuViewGroup.this.mCheckedView != null) {
                    VivoIconMenuViewGroup.this.mCheckedView.setChecked(false);
                }
                VivoIconMenuViewGroup.this.mCheckedView = view;
            }
        }
    }
}
