package com.vivo.vspa.promotion;

import android.content.pm.ApplicationInfo;
import android.os.Bundle;
import android.os.SystemProperties;
import android.telephony.VivoPhoneNumberUtils;
import android.text.TextUtils;
import android.util.Pair;
import android.view.VivoViewRootImplImpl;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.rms.common.RefreshRateRequester;
import com.vivo.vspa.VspaManager;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public final class FrameRatePolicyManager {
    private static final String KEY_DIRTY = "key_dirty";
    private static final String KEY_DISABLED = "key_disabled";
    private static final String KEY_DISPLAY = "key_display";
    private static final String KEY_EYE_LIMITED = "key_eye_limited";
    private static final String KEY_FIXED_RATE = "key_fixed_rate";
    private static final String KEY_FLAGS = "key_flags";
    private static final String KEY_FLING = "key_fling";
    private static final String KEY_FLING_EXPIRED = "key_fling_expired";
    private static final String KEY_INPUT_EXPIRED = "key_input_expired";
    private static final String KEY_MODE = "key_mode";
    private static final String KEY_PRIORITY = "key_priority";
    private static final String KEY_PROMOTION = "key_promotion";
    private static final String KEY_RANGE = "key_range";
    private static final String KEY_SCROLL = "key_scroll";
    private static final String KEY_SETTINGS = "key_settings";
    private static final String KEY_USER_ACTIVE_DISPLAY = "key_user_active_display";
    private static final String KEY_USER_SETTING_MODE = "key_user_setting_mode";
    private static final String KEY_VERSION = "key_version";
    private static final String TAG = "PromotionApp";
    private Policy mActivePolicy;
    private String mActiveTitle;
    private ApplicationInfo mAppInfo;
    private final ArrayList<Policy> mCommon;
    private boolean mDisabled;
    private String mFocusTitle;
    private boolean mPolicyChanged;
    private final HashMap<String, ArrayList<Policy>> mSettings;
    private boolean mShouldUpdateByWindow;
    private int mUserActiveDisplay;
    private int mUserSettingMode;
    private int mVersion;
    private static final Pattern PATTERN = Pattern.compile("\\[\\s*(\\d+\\.?\\d*)\\s*,\\s*(\\d+)\\s*\\]");
    private static final String PROP_EYE_LIMITED = SystemProperties.get("persist.debug.scroll_limit_of_eye");
    private static final int PROP_FIXED_RATE = SystemProperties.getInt("persist.debug.scroll_fixed_rate", 0);
    private static final String PROP_FLING_CONFIG = SystemProperties.get("persist.debug.fling_framerate_config");
    private static final String PROP_SCROLL_CONFIG = SystemProperties.get("persist.debug.scroll_framerate_config");
    private static final String PROP_FLING_EXPIRED_CONFIG = SystemProperties.get("persist.debug.fling_expired_config");
    private static final String PROP_DIRTY_CONFIG = SystemProperties.get("persist.debug.dirty_framerate_config");

    private static class Instance {
        private static final FrameRatePolicyManager INATANCE = new FrameRatePolicyManager();

        private Instance() {
        }
    }

    private FrameRatePolicyManager() {
        this.mUserActiveDisplay = -1;
        this.mUserSettingMode = 1;
        this.mDisabled = false;
        this.mPolicyChanged = false;
        this.mShouldUpdateByWindow = false;
        this.mFocusTitle = "*";
        this.mActivePolicy = null;
        this.mActiveTitle = null;
        this.mVersion = -1;
        this.mSettings = new HashMap<>();
        this.mCommon = new ArrayList<>();
    }

    public static FrameRatePolicyManager getInstance() {
        return Instance.INATANCE;
    }

    public void initialize(Bundle configs, ApplicationInfo appInfo) {
        this.mAppInfo = appInfo;
        this.mFocusTitle = appInfo.packageName;
        Bundle settings = configs.getBundle(KEY_PROMOTION);
        setConfigs(settings);
        configs.remove(KEY_PROMOTION);
    }

    public void setConfigs(Bundle configs) {
        if (this.mAppInfo == null || configs == null) {
            return;
        }
        int version = configs.getInt(KEY_VERSION, this.mVersion);
        int userMode = configs.getInt(KEY_USER_SETTING_MODE, this.mUserSettingMode);
        int userDisplay = configs.getInt(KEY_USER_ACTIVE_DISPLAY, this.mUserActiveDisplay);
        boolean disabled = configs.getBoolean(KEY_DISABLED, this.mDisabled);
        if (userMode != this.mUserSettingMode) {
            this.mUserSettingMode = userMode;
            this.mPolicyChanged = true;
        }
        if (userDisplay != this.mUserActiveDisplay) {
            this.mUserActiveDisplay = userDisplay;
            this.mPolicyChanged = true;
        }
        if (disabled != this.mDisabled) {
            this.mDisabled = disabled;
            this.mPolicyChanged = true;
            onPromotionStateChange();
        }
        if (version > this.mVersion) {
            this.mVersion = version;
            this.mPolicyChanged = true;
            updateSettings(configs.getBundle(KEY_SETTINGS));
        }
        chooseBestPolicy();
    }

    public void updateSettings(Bundle settings) {
        ArrayList<Bundle> items;
        if (settings == null) {
            return;
        }
        this.mPolicyChanged = true;
        this.mShouldUpdateByWindow = false;
        this.mSettings.clear();
        this.mCommon.clear();
        for (final String title : settings.keySet()) {
            if (!TextUtils.isEmpty(title) && (items = settings.getParcelableArrayList(title, Bundle.class)) != null && !items.isEmpty()) {
                items.forEach(new Consumer() { // from class: com.vivo.vspa.promotion.FrameRatePolicyManager$$ExternalSyntheticLambda0
                    @Override // java.util.function.Consumer
                    public final void accept(Object obj) {
                        this.f$0.lambda$updateSettings$0(title, (Bundle) obj);
                    }
                });
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$updateSettings$0(String title, Bundle item) {
        try {
            addPolicy(title, new Policy(item));
        } catch (Exception e) {
        }
    }

    private void addPolicy(String title, Policy policy) {
        String title2;
        ArrayList<Policy> container;
        if (policy == null || !policy.isValid()) {
            return;
        }
        if (title.equals("*")) {
            container = this.mCommon;
        } else {
            String winTitle = null;
            int index = title.indexOf(VivoRemoteClipConstans.UNIX_SEPARATOR);
            if (index != -1) {
                if (index > 0 && index < title.length()) {
                    winTitle = title.substring(index + 1);
                }
                title2 = String.format("%s/%s", this.mAppInfo.packageName, winTitle);
            } else {
                title2 = this.mAppInfo.packageName;
            }
            ArrayList<Policy> container2 = this.mSettings.get(title2);
            if (container2 == null) {
                container2 = new ArrayList<>();
                this.mSettings.put(title2, container2);
            }
            if (winTitle != null) {
                this.mShouldUpdateByWindow = true;
            }
            container = container2;
        }
        addPolicyInernal(container, policy);
    }

    private void addPolicyInernal(ArrayList<Policy> container, Policy policy) {
        Iterator<Policy> it = container.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            Policy cur = it.next();
            if (cur.mode.equals(policy.mode) && cur.display == policy.display) {
                it.remove();
                break;
            }
        }
        container.add(policy);
    }

    private Pair<Policy, String> choosePolicy(String title, String mode, int display) {
        Policy policy;
        Policy policy2;
        if (this.mSettings.isEmpty() && this.mCommon.isEmpty()) {
            return null;
        }
        ArrayList<Policy> matchedList = this.mSettings.get(title);
        if (matchedList != null && (policy2 = choosePolicyInernal(matchedList, mode, display)) != null) {
            return Pair.create(policy2, title);
        }
        ArrayList<Policy> matchedList2 = this.mSettings.get(this.mAppInfo.packageName);
        if (matchedList2 != null && (policy = choosePolicyInernal(matchedList2, mode, display)) != null) {
            return Pair.create(policy, this.mAppInfo.packageName);
        }
        Policy policy3 = choosePolicyInernal(this.mCommon, mode, display);
        if (policy3 != null) {
            return Pair.create(policy3, "*");
        }
        return null;
    }

    private Policy choosePolicyInernal(ArrayList<Policy> settings, String mode, int display) {
        int score;
        int score2;
        Policy bestPolicy = null;
        int bestScore = -1;
        Iterator<Policy> it = settings.iterator();
        while (it.hasNext()) {
            Policy item = it.next();
            if (item.mode.equals(mode) && item.display == display) {
                return item;
            }
            if (item.mode.equals(mode)) {
                score = 0 + 3;
            } else if (item.mode.equals("*")) {
                score = 0 + 1;
            }
            if (item.display == display) {
                score2 = score + 2;
            } else if (item.display == -1 || display == -1) {
                score2 = score + 1;
            }
            if (score2 > bestScore) {
                bestScore = score2;
                bestPolicy = item;
            }
        }
        return bestPolicy;
    }

    private void chooseBestPolicy() {
        if (this.mPolicyChanged) {
            this.mPolicyChanged = false;
            Pair<Policy, String> setting = this.mDisabled ? null : choosePolicy(this.mFocusTitle, String.valueOf(this.mUserSettingMode), this.mUserActiveDisplay);
            Policy policy = null;
            String title = null;
            if (setting != null) {
                policy = (Policy) setting.first;
                title = (String) setting.second;
            }
            if (policy != null && (policy.flags & 1) == 0) {
                policy = null;
                title = null;
            }
            this.mActiveTitle = title;
            if (this.mActivePolicy != policy) {
                this.mActivePolicy = policy;
                PromotionManager.getInstance().onPolicyChanged(policy);
            }
        }
    }

    public void setFocusWindow(VivoViewRootImplImpl viewRootImpl) {
        this.mFocusTitle = viewRootImpl.getTitle().toString();
        if (this.mShouldUpdateByWindow) {
            this.mPolicyChanged = true;
            chooseBestPolicy();
        }
    }

    public Policy getPolicy() {
        return this.mActivePolicy;
    }

    public String[] getPolicyState() {
        return new String[]{String.valueOf(this.mVersion), String.valueOf(this.mDisabled), String.valueOf(this.mUserSettingMode), String.valueOf(this.mUserActiveDisplay)};
    }

    public boolean isPromotionEnabled() {
        return (this.mDisabled || this.mVersion == -1) ? false : true;
    }

    public void onPromotionStateChange() {
        if (VspaManager.getInstance().isVivoFramerateEnable()) {
            RefreshRateRequester.setVivoFrameRate();
        }
    }

    public void dump(PrintWriter pw) {
        pw.println("Polices:");
        if (!this.mCommon.isEmpty()) {
            pw.println("  #*:");
            Iterator<Policy> it = this.mCommon.iterator();
            while (it.hasNext()) {
                Policy item = it.next();
                pw.print("    ");
                pw.println(item.toString());
            }
        }
        if (!this.mSettings.isEmpty()) {
            for (String title : this.mSettings.keySet()) {
                pw.print("  #");
                pw.print(title);
                pw.println(":");
                Iterator<Policy> it2 = this.mSettings.get(title).iterator();
                while (it2.hasNext()) {
                    Policy item2 = it2.next();
                    pw.print("    ");
                    pw.println(item2.toString());
                }
            }
        }
        pw.println();
        pw.println(String.format("version=%d mode=%d display=%d disabled=%s", Integer.valueOf(this.mVersion), Integer.valueOf(this.mUserSettingMode), Integer.valueOf(this.mUserActiveDisplay), Boolean.valueOf(this.mDisabled)));
        pw.println(String.format("focusWindow=%s", this.mFocusTitle));
        if (this.mActivePolicy != null) {
            pw.println("Current:");
            pw.print("  ");
            pw.print(this.mActiveTitle);
            pw.print("->");
            pw.println(this.mActivePolicy.toString());
        }
    }

    public static final class Policy {
        public final int display;
        public final Pair<Integer, Integer> eyeLimited;
        public final int fixedRate;
        public final int flags;
        public final int inputExpired;
        public final String mode;
        public final int priority;
        public final Pair<Integer, Integer> range;
        public final ArrayList<Pair<Float, Integer>> flingValues = new ArrayList<>();
        public final ArrayList<Pair<Float, Integer>> scrollValues = new ArrayList<>();
        public final ArrayList<Pair<Float, Integer>> flingExpiredValues = new ArrayList<>();
        public final ArrayList<Pair<Float, Integer>> dirtyValues = new ArrayList<>();

        public Policy(Bundle item) throws NumberFormatException {
            this.mode = item.getString(FrameRatePolicyManager.KEY_MODE, "*");
            this.display = item.getInt(FrameRatePolicyManager.KEY_DISPLAY, -1);
            this.flags = item.getInt(FrameRatePolicyManager.KEY_FLAGS, 1);
            this.priority = item.getInt(FrameRatePolicyManager.KEY_PRIORITY, 0);
            this.inputExpired = item.getInt(FrameRatePolicyManager.KEY_INPUT_EXPIRED, 2000);
            this.fixedRate = FrameRatePolicyManager.PROP_FIXED_RATE > 0 ? FrameRatePolicyManager.PROP_FIXED_RATE : item.getInt(FrameRatePolicyManager.KEY_FIXED_RATE, 0);
            this.range = createPair(item.getString(FrameRatePolicyManager.KEY_RANGE), new Pair<>(60, 120));
            this.eyeLimited = createPair(!TextUtils.isEmpty(FrameRatePolicyManager.PROP_EYE_LIMITED) ? FrameRatePolicyManager.PROP_EYE_LIMITED : item.getString(FrameRatePolicyManager.KEY_EYE_LIMITED), new Pair<>(0, 0));
            intList(this.flingValues, !TextUtils.isEmpty(FrameRatePolicyManager.PROP_FLING_CONFIG) ? FrameRatePolicyManager.PROP_FLING_CONFIG : item.getString(FrameRatePolicyManager.KEY_FLING));
            intList(this.scrollValues, !TextUtils.isEmpty(FrameRatePolicyManager.PROP_SCROLL_CONFIG) ? FrameRatePolicyManager.PROP_SCROLL_CONFIG : item.getString(FrameRatePolicyManager.KEY_SCROLL));
            intList(this.flingExpiredValues, !TextUtils.isEmpty(FrameRatePolicyManager.PROP_FLING_EXPIRED_CONFIG) ? FrameRatePolicyManager.PROP_FLING_EXPIRED_CONFIG : item.getString(FrameRatePolicyManager.KEY_FLING_EXPIRED));
            intList(this.dirtyValues, !TextUtils.isEmpty(FrameRatePolicyManager.PROP_DIRTY_CONFIG) ? FrameRatePolicyManager.PROP_DIRTY_CONFIG : item.getString(FrameRatePolicyManager.KEY_DIRTY));
        }

        public boolean isValid() {
            if ((this.flags & 1) == 0) {
                return true;
            }
            return (this.mode == null || ((Integer) this.range.first).intValue() == 0 || ((Integer) this.range.second).intValue() == 0 || ((Integer) this.range.first).intValue() > ((Integer) this.range.second).intValue()) ? false : true;
        }

        private Pair<Integer, Integer> createPair(String input, Pair<Integer, Integer> def) {
            if (input != null) {
                Matcher matcher = FrameRatePolicyManager.PATTERN.matcher(input);
                if (matcher.find()) {
                    return new Pair<>(Integer.valueOf(Integer.parseInt(matcher.group(1))), Integer.valueOf(Integer.parseInt(matcher.group(2))));
                }
            }
            return def;
        }

        private void intList(ArrayList<Pair<Float, Integer>> list, String input) throws NumberFormatException {
            if (input == null) {
                return;
            }
            Matcher matcher = FrameRatePolicyManager.PATTERN.matcher(input);
            while (matcher.find()) {
                float arg1 = Float.parseFloat(matcher.group(1));
                int arg2 = Integer.parseInt(matcher.group(2));
                list.add(new Pair<>(Float.valueOf(arg1), Integer.valueOf(arg2)));
            }
        }

        public String toString() {
            return String.format("mode=%s display=%d range=[%d %d] inputExpired=%d eyeLimited=[%d %d] fling=%s scroll=%s dirty=%s flingExpired=%s fixedRate=%d flags=0x%x priority=%d", this.mode, Integer.valueOf(this.display), this.range.first, this.range.second, Integer.valueOf(this.inputExpired), this.eyeLimited.first, this.eyeLimited.second, toString(this.flingValues), toString(this.scrollValues), toString(this.dirtyValues), toString(this.flingExpiredValues), Integer.valueOf(this.fixedRate), Integer.valueOf(this.flags), Integer.valueOf(this.priority));
        }

        public String toString(ArrayList<Pair<Float, Integer>> values) {
            Iterator<Pair<Float, Integer>> it = values.iterator();
            if (!it.hasNext()) {
                return "{}";
            }
            StringBuilder sb = new StringBuilder();
            sb.append('{');
            while (true) {
                Pair<Float, Integer> e = it.next();
                if (((Float) e.first).floatValue() % 1.0f == 0.0f) {
                    sb.append(String.format("[%.0f %d]", e.first, e.second));
                } else {
                    sb.append(String.format("[%.2f %d]", e.first, e.second));
                }
                if (!it.hasNext()) {
                    return sb.append('}').toString();
                }
                sb.append(VivoPhoneNumberUtils.PAUSE);
            }
        }
    }
}
