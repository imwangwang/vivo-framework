package android.preference;

import android.content.Context;
import android.widget.ListAdapter;
import android.widget.ListView;
import vivo.util.VivoThemeUtil;

/* loaded from: classes.dex */
public class VivoPreferenceScreenImpl implements IVivoPreferenceScreen {
    private boolean isVivoRomStyle = true;
    private Context mContext;
    private PreferenceScreen mPreferenceScreen;
    private VivoPreferenceManager mVivoPreferenceManager;

    public VivoPreferenceScreenImpl(PreferenceScreen preferenceScreen, Context context) {
        this.mPreferenceScreen = preferenceScreen;
        this.mContext = context;
    }

    private boolean isVivoStyle() {
        return this.isVivoRomStyle && VivoThemeUtil.isVigourTheme(this.mContext);
    }

    public ListAdapter getVivoPreferenceGroupAdapter() {
        if (!isVivoStyle()) {
            return new PreferenceGroupAdapter(this.mPreferenceScreen);
        }
        if (this.mVivoPreferenceManager == null && isVivoStyle()) {
            this.mVivoPreferenceManager = new VivoPreferenceManager(this.mPreferenceScreen);
        }
        return this.mVivoPreferenceManager.getPreferenceGroupAdapter();
    }

    public void bindList(ListView listView) {
        if (!isVivoStyle()) {
            return;
        }
        if (this.mVivoPreferenceManager == null) {
            this.mVivoPreferenceManager = new VivoPreferenceManager(this.mPreferenceScreen);
        }
        this.mVivoPreferenceManager.bindList(listView);
    }
}
