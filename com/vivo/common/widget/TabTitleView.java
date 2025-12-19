package com.vivo.common.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import com.vivo.common.BbkTitleView;
import com.vivo.common.TabSelector;
import com.vivo.common.utils.VLog;
import com.vivo.common.widget.TitleView;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class TabTitleView extends BbkTitleView {
    private final boolean DEBUG;
    private final String TAG;
    private List<View> mCenterViews;
    private ViewMode mMode;
    private TabSelector mSelector;
    private boolean mSupportAutoMove;

    public enum ViewMode {
        MODE_NULL,
        MODE_SELECTOR,
        MODE_NORMAL
    }

    public TabTitleView(Context context) {
        this(context, null);
    }

    public TabTitleView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.TAG = "TabTitleView";
        this.DEBUG = false;
        this.mMode = ViewMode.MODE_NULL;
        this.mSupportAutoMove = false;
        setMode(ViewMode.MODE_SELECTOR);
    }

    @Override // com.vivo.common.BbkTitleView, com.vivo.common.widget.TitleView
    protected TitleView.ViewProxy initCenterView() {
        TitleView.ViewProxy baseProxy = super.initCenterView();
        this.mCenterViews = new ArrayList();
        int childCount = this.mCenterView.getChildCount();
        for (int i = 0; i < childCount; i++) {
            this.mCenterViews.add(this.mCenterView.getChildAt(i));
        }
        LayoutInflater inflater = LayoutInflater.from(this.mContext);
        this.mCenterView.setPaddingRelative(getPaddingStart(), 0, getPaddingEnd(), getPaddingBottom());
        inflater.inflate(50528537, this.mCenterView);
        this.mSelector = (TabSelector) findViewById(51183975);
        if (this.mSelector == null) {
            throw new RuntimeException("create TabSelector failed");
        }
        return new ViewProxyAgent(baseProxy, new SelectorProxy());
    }

    public void setMode(ViewMode mode) {
        if (mode == this.mMode) {
        }
        ViewMode tmpMode = this.mMode;
        this.mMode = mode;
        switch (mode) {
            case MODE_NULL:
                this.mSelector.setVisibility(8);
                setCenterViewsVisible(8);
                this.mSupportAutoMove = true;
                break;
            case MODE_SELECTOR:
                this.mSelector.setVisibility(0);
                setCenterViewsVisible(8);
                this.mSupportAutoMove = false;
                break;
            case MODE_NORMAL:
                this.mSelector.setVisibility(8);
                setCenterViewsVisible(0);
                this.mSupportAutoMove = true;
                break;
            default:
                this.mMode = tmpMode;
                VLog.w("TabTitleView", "setMode unkown mode : " + mode);
                break;
        }
    }

    public TabSelector getTabSelector() {
        return this.mSelector;
    }

    private void setCenterViewsVisible(int visible) {
        for (View v : this.mCenterViews) {
            v.setVisibility(visible);
        }
    }

    private final class SelectorProxy extends TitleView.ViewProxy {
        private final int SELECTOR_ITEM_COUNT;
        private final int SELECTOR_ITEM_MAX_WIDTH;
        private final int SELECTOR_ITEM_MIN_WIDTH;
        private final int SELECTOR_ITEM_NOR_WIDTH;
        private int mLastWidth;
        private int mMaximumWidth;
        private int mMinimumWidth;
        private int mNormalWidth;

        SelectorProxy() {
            super();
            this.SELECTOR_ITEM_COUNT = 2;
            this.SELECTOR_ITEM_MIN_WIDTH = 60;
            this.SELECTOR_ITEM_MAX_WIDTH = 90;
            this.SELECTOR_ITEM_NOR_WIDTH = 90;
            this.mLastWidth = 0;
            this.mMinimumWidth = 0;
            this.mMaximumWidth = 0;
            this.mNormalWidth = 0;
            float density = TabTitleView.this.mContext.getResources().getDisplayMetrics().density;
            this.mMinimumWidth = ((int) (60.0f * density)) * 2;
            this.mMaximumWidth = ((int) (density * 90.0f)) * 2;
            this.mNormalWidth = ((int) (90.0f * density)) * 2;
            TabTitleView.this.mSelector.setTabWidth(this.mNormalWidth / 2);
        }

        @Override // com.vivo.common.widget.TitleView.ViewProxy
        public int getContentWidth() {
            TabTitleView.this.mSelector.measure(View.MeasureSpec.makeMeasureSpec(0, 0), View.MeasureSpec.makeMeasureSpec(0, 0));
            return TabTitleView.this.mSelector.getMeasuredWidth();
        }

        @Override // com.vivo.common.widget.TitleView.ViewProxy
        public int getContentMinWidth() {
            return this.mMinimumWidth;
        }

        @Override // com.vivo.common.widget.TitleView.ViewProxy
        public void setOffset(int sOff, int eOff) {
            int selfWidth = TabTitleView.this.getMeasuredWidth();
            int selectorWidth = TabTitleView.this.mSelector.getMeasuredWidth();
            int maxOffset = Math.max(0, Math.max(sOff, eOff));
            int maxWidth = Math.min(selfWidth - (maxOffset * 2), this.mMaximumWidth);
            if (selectorWidth < this.mNormalWidth || selectorWidth > maxWidth) {
                int width = Math.max(maxWidth, this.mMinimumWidth);
                TabTitleView.this.mSelector.setTabWidth(width / 2);
            }
        }

        @Override // com.vivo.common.widget.TitleView.ViewProxy
        public boolean supportAutoMove() {
            return TabTitleView.this.mSupportAutoMove;
        }
    }

    private final class ViewProxyAgent extends TitleView.ViewProxy {
        private TitleView.ViewProxy mBaseViewProxy;
        private TitleView.ViewProxy mSelectorViewProxy;

        ViewProxyAgent(TitleView.ViewProxy baseProxy, TitleView.ViewProxy selectorProxy) {
            super();
            this.mSelectorViewProxy = selectorProxy;
            this.mBaseViewProxy = baseProxy;
        }

        @Override // com.vivo.common.widget.TitleView.ViewProxy
        public int getContentWidth() {
            if (TabTitleView.this.mMode == ViewMode.MODE_SELECTOR) {
                return this.mSelectorViewProxy.getContentWidth();
            }
            return this.mBaseViewProxy.getContentWidth();
        }

        @Override // com.vivo.common.widget.TitleView.ViewProxy
        public int getContentMinWidth() {
            if (TabTitleView.this.mMode == ViewMode.MODE_SELECTOR) {
                return this.mSelectorViewProxy.getContentMinWidth();
            }
            return this.mBaseViewProxy.getContentMinWidth();
        }

        @Override // com.vivo.common.widget.TitleView.ViewProxy
        public void setOffset(int sOff, int eOff) {
            if (TabTitleView.this.mMode == ViewMode.MODE_SELECTOR) {
                this.mSelectorViewProxy.setOffset(sOff, eOff);
            } else {
                this.mBaseViewProxy.setOffset(sOff, eOff);
            }
        }

        @Override // com.vivo.common.widget.TitleView.ViewProxy
        public boolean supportAutoMove() {
            if (TabTitleView.this.mMode == ViewMode.MODE_SELECTOR) {
                return this.mSelectorViewProxy.supportAutoMove();
            }
            return this.mBaseViewProxy.supportAutoMove();
        }
    }
}
