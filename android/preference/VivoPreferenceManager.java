package android.preference;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.VivoListViewSelectorDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.ListAdapter;
import android.widget.ListView;
import com.vivo.common.utils.VLog;
import com.vivo.internal.R;
import java.io.File;

/* loaded from: classes.dex */
class VivoPreferenceManager {
    private static final int INDEX_BOTH = 4;
    private static final int INDEX_BOTTOM = 2;
    private static final int INDEX_CATEGORY = 0;
    private static final int INDEX_NO = 3;
    private static final int INDEX_TOP = 1;
    private static final int KEY = 83886079;
    private static final String MARK = "process_mark";
    private boolean isRom13;
    private Drawable mAllRound;
    private Drawable mBottomRound;
    private Context mContext;
    private VivoListViewSelectorDrawable mListBackground;
    private int mPreferenceGap;
    private PreferenceGroup mPreferenceGroup;
    private PreferenceGroupAdapter mPreferenceGroupAdapter;
    private int mPreferenceMinHeight;
    private Drawable mTopRound;
    private Drawable mUnRound;

    public VivoPreferenceManager(PreferenceGroup preferenceGroup) {
        this.mContext = preferenceGroup.getContext();
        this.mPreferenceGroup = preferenceGroup;
        TypedArray as = this.mContext.obtainStyledAttributes(null, R.styleable.PreferenceGroup, 50397318, 51314994);
        this.mTopRound = as.getDrawable(3);
        this.mBottomRound = as.getDrawable(1);
        this.mAllRound = as.getDrawable(0);
        this.mUnRound = as.getDrawable(4);
        this.mPreferenceGap = (int) as.getDimension(2, 0.0f);
        as.recycle();
        this.isRom13 = true ^ isGlobalTheme("data/bbkcore/theme/vivo");
        this.mListBackground = new VivoListViewSelectorDrawable(this.mContext.getColor(50856076));
        this.mPreferenceMinHeight = this.mContext.getResources().getDimensionPixelOffset(51118109);
    }

    public void bindList(ListView list) {
        list.setDivider(null);
        list.setSelector(android.R.color.transparent);
        if (this.mPreferenceGap != 0 && !isMarked(list)) {
            View v = new View(list.getContext());
            v.setVisibility(4);
            v.setLayoutParams(new AbsListView.LayoutParams(-1, this.mPreferenceGap));
            if (!this.isRom13) {
                list.addHeaderView(v);
            }
            View v2 = new View(list.getContext());
            v2.setVisibility(4);
            v2.setLayoutParams(new AbsListView.LayoutParams(-1, this.mPreferenceGap));
            list.addFooterView(v2);
            addMark(list);
        }
        if (this.isRom13) {
            this.mListBackground.setForceSoftware(true);
            list.setSelector(this.mListBackground);
        }
    }

    private boolean isGlobalTheme(String strFile) {
        try {
            File file = new File(strFile);
            if (!file.exists()) {
                return false;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void addMark(ListView list) {
        list.setTag(KEY, MARK);
    }

    private boolean isMarked(ListView list) {
        Object tag = list.getTag(KEY);
        if (tag == null || !(tag instanceof String) || !tag.equals(MARK)) {
            return false;
        }
        return true;
    }

    public ListAdapter getPreferenceGroupAdapter() {
        if (this.mPreferenceGroupAdapter == null) {
            this.mPreferenceGroupAdapter = new VivoPreferenceGroupAdapter(this.mPreferenceGroup);
        }
        return this.mPreferenceGroupAdapter;
    }

    class VivoPreferenceGroupAdapter extends PreferenceGroupAdapter {
        private static final String TAG = "VivoPreferenceGroupAdapter";
        private int[] position_index;

        public VivoPreferenceGroupAdapter(PreferenceGroup preferenceGroup) {
            super(preferenceGroup);
            initialLittleGroup();
        }

        public View getView(int position, View convertView, ViewGroup parent) {
            View view = super.getView(position, convertView, parent);
            Preference preference = getItem(position);
            if (VivoPreferenceManager.this.isRom13 && !(preference instanceof PreferenceCategory) && view.getMinimumHeight() < VivoPreferenceManager.this.mPreferenceMinHeight) {
                view.setMinimumHeight(VivoPreferenceManager.this.mPreferenceMinHeight);
            }
            if (position >= 0) {
                try {
                } catch (Exception e) {
                    VLog.e(TAG, "exception...." + e);
                }
                if (position < getCount()) {
                    if (preference instanceof PreferenceCategory) {
                        return view;
                    }
                    int specialBackground = 0;
                    if (getItem(position) instanceof VivoPreferenceBackground) {
                        specialBackground = ((VivoPreferenceBackground) getItem(position)).getBackgroundRes();
                    }
                    int int_position = this.position_index[position];
                    View divider = null;
                    if (int_position != 0 && (divider = view.findViewById(51183616)) != null) {
                        divider.setVisibility(0);
                    }
                    if (specialBackground > 0) {
                        view.setBackgroundResource(specialBackground);
                    } else if (!VivoPreferenceManager.this.isRom13) {
                        if (int_position == 1) {
                            view.setBackground(VivoPreferenceManager.this.mTopRound.getConstantState().newDrawable().mutate());
                            if (divider != null) {
                                divider.setVisibility(0);
                            }
                        } else if (int_position == 2) {
                            view.setBackground(VivoPreferenceManager.this.mBottomRound.getConstantState().newDrawable().mutate());
                        } else if (int_position == 3) {
                            view.setBackground(VivoPreferenceManager.this.mUnRound.getConstantState().newDrawable().mutate());
                            if (divider != null) {
                                divider.setVisibility(0);
                            }
                        } else if (int_position == 4) {
                            view.setBackground(VivoPreferenceManager.this.mAllRound.getConstantState().newDrawable().mutate());
                        }
                    }
                    return view;
                }
            }
            return view;
        }

        public void notifyDataSetChanged() {
            initialLittleGroup();
            super.notifyDataSetChanged();
        }

        private void initialLittleGroup() {
            int total_pref = getCount();
            if (this.position_index == null || this.position_index.length != total_pref) {
                this.position_index = new int[total_pref];
            }
            for (int i = 0; i < total_pref; i++) {
                try {
                    Preference preference = getItem(i);
                    if (preference instanceof PreferenceCategory) {
                        this.position_index[i] = 0;
                    } else if (i == total_pref - 1) {
                        if ((getItem(i - 1) instanceof PreferenceCategory) || total_pref == 1) {
                            this.position_index[i] = 4;
                        } else {
                            this.position_index[i] = 2;
                        }
                    } else if (i == 0) {
                        if (getItem(i + 1) instanceof PreferenceCategory) {
                            this.position_index[i] = 4;
                        } else {
                            this.position_index[i] = 1;
                        }
                    } else if (getItem(i - 1) instanceof PreferenceCategory) {
                        if (getItem(i + 1) instanceof PreferenceCategory) {
                            this.position_index[i] = 4;
                        } else {
                            this.position_index[i] = 1;
                        }
                    } else if (getItem(i + 1) instanceof PreferenceCategory) {
                        this.position_index[i] = 2;
                    } else {
                        this.position_index[i] = 3;
                    }
                } catch (Exception e) {
                    VLog.e(TAG, "...exception...." + e);
                    return;
                }
            }
        }
    }
}
