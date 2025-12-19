package android.service.notification;

import android.app.NotificationManager;
import android.os.FtBuild;
import android.os.Parcel;
import android.os.Parcelable;
import android.service.notification.ZenModeConfig;
import android.text.TextUtils;
import android.util.FtFeature;
import com.android.modules.utils.TypedXmlPullParser;
import com.android.modules.utils.TypedXmlSerializer;
import com.vivo.common.provider.Calendar;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VivoZenModeConfigImpl implements IVivoZenModeConfig, Parcelable {
    public static final Parcelable.Creator<VivoZenModeConfigImpl> CREATOR = new Parcelable.Creator<VivoZenModeConfigImpl>() { // from class: android.service.notification.VivoZenModeConfigImpl.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VivoZenModeConfigImpl createFromParcel(Parcel source) {
            return new VivoZenModeConfigImpl(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public VivoZenModeConfigImpl[] newArray(int size) {
            return new VivoZenModeConfigImpl[size];
        }
    };
    public static final String LATEST_MANUAL_ID = "LATEST_MANUAL_RULE_ID";
    public static final String LATEST_MANUAL_SWITCH = "LATEST_MANUAL_RULE_SWITCH";
    public static final String LATEST_MANUAL_TIMESTAMP = "LATEST_MANUAL_RULE_TIMESTAMP";
    private static boolean sSupportFocusMode;
    public String allowedContactsForCall;
    public List<AllowedContact> allowedContactsForCallParsed;
    public String allowedContactsForMessage;
    public List<AllowedContact> allowedContactsForMessageParsed;
    public List<String> allowedPackages;
    public int allowedStrangeCall;
    public boolean autoFocus;
    public List<ZenModeConfig.ZenRule> autoFocusRequests;
    public List<String> automaticZenUidWithPkgs;
    public int automaticallyFocusFlags;
    public int color;
    public String defaultPackages;
    public int focusMode;
    public int icon;
    private int latestFocusModeSwitch;
    private int latestManualRuleId;
    private long latestManualTimeStamp;
    public String name;
    public boolean notAllowInterception;
    public int order;
    public boolean shouldMediaMute;
    public int status;
    private int watchLatestFocusManualFlag;

    public long getLatestManualTimeStamp() {
        return this.latestManualTimeStamp;
    }

    public void setLatestManualTimeStamp(long latestManualTimeStamp) {
        this.latestManualTimeStamp = latestManualTimeStamp;
    }

    public int getLatestFocusModeSwitch() {
        return this.latestFocusModeSwitch;
    }

    public void setLatestFocusModeSwitch(int latestFocusModeSwitch) {
        this.latestFocusModeSwitch = latestFocusModeSwitch;
    }

    public int getLatestManualRuleId() {
        return this.latestManualRuleId;
    }

    public void setLatestManualRuleId(int latestManualRuleId) {
        this.latestManualRuleId = latestManualRuleId;
    }

    public int getWatchLatestFocusManualFlag() {
        return this.watchLatestFocusManualFlag;
    }

    public void setWatchLatestFocusManualFlag(int watchLatestFocusManualFlag) {
        this.watchLatestFocusManualFlag = watchLatestFocusManualFlag;
    }

    public VivoZenModeConfigImpl() {
        this.allowedPackages = new ArrayList();
        this.autoFocusRequests = new ArrayList();
        this.status = 2;
        boolean z = false;
        this.order = 0;
        this.latestManualTimeStamp = -1L;
        this.latestFocusModeSwitch = -1;
        this.latestManualRuleId = -1;
        this.watchLatestFocusManualFlag = 0;
        this.allowedStrangeCall = 0;
        String isSupportFocusMode = FtFeature.getFeatureAttribute("vivo.opt.notification.focusmode", "enable", "true");
        if (FtFeature.isFeatureSupport("vivo.opt.notification.focusmode") && !FtBuild.isOverSeas() && "true".equals(isSupportFocusMode)) {
            z = true;
        }
        sSupportFocusMode = z;
    }

    public int getFocusMode() {
        return this.focusMode;
    }

    public void setFocusMode(int focusMode) {
        this.focusMode = focusMode;
    }

    public boolean isShouldMediaMute() {
        return this.shouldMediaMute;
    }

    public void setShouldMediaMute(boolean shouldMediaMute) {
        this.shouldMediaMute = shouldMediaMute;
    }

    public boolean isNotAllowInterception() {
        return this.notAllowInterception;
    }

    public void setNotAllowInterception(boolean notAllowInterception) {
        this.notAllowInterception = notAllowInterception;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getIcon() {
        return this.icon;
    }

    public void setIcon(int icon) {
        this.icon = icon;
    }

    public int getColor() {
        return this.color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public boolean isAutoFocus() {
        return this.autoFocus;
    }

    public void setAutoFocus(boolean autoFocus) {
        this.autoFocus = autoFocus;
    }

    public int getAutomaticallyFocusFlags() {
        return this.automaticallyFocusFlags;
    }

    public void setAutomaticallyFocusFlags(int automaticallyFocusFlags) {
        this.automaticallyFocusFlags = automaticallyFocusFlags;
    }

    public List<String> getAllowedPackages() {
        return this.allowedPackages;
    }

    public void setAllowedPackages(List<String> allowedPackages) {
        this.allowedPackages = allowedPackages;
    }

    public String getDefaultPackages() {
        return this.defaultPackages;
    }

    public void setDefaultPackages(String defaultPackages) {
        this.defaultPackages = defaultPackages;
    }

    public List<ZenModeConfig.ZenRule> getAutoFocusRequests() {
        return new ArrayList(this.autoFocusRequests);
    }

    public void setAutoFocusRequests(List<ZenModeConfig.ZenRule> autoFocusRequests) {
        this.autoFocusRequests.clear();
        this.autoFocusRequests.addAll(autoFocusRequests);
    }

    public int getStatus() {
        return this.status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public List<String> getAutomaticZenUidWithPkgs() {
        return this.automaticZenUidWithPkgs;
    }

    public void setAutomaticZenUidWithPkgs(List<String> automaticZenUidWithPkgs) {
        this.automaticZenUidWithPkgs = automaticZenUidWithPkgs;
    }

    public int getOrder() {
        return this.order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

    public List<AllowedContact> getAllowedContactsForCall() {
        if (this.allowedContactsForCallParsed != null) {
            return new ArrayList(this.allowedContactsForCallParsed);
        }
        return null;
    }

    public List<AllowedContact> getAllowedContactsForMessage() {
        if (this.allowedContactsForMessageParsed != null) {
            return new ArrayList(this.allowedContactsForMessageParsed);
        }
        return null;
    }

    public void setAllowedContactsForCall(List<AllowedContact> allowedContacts) throws JSONException {
        this.allowedContactsForCallParsed = allowedContacts;
        allowedContactsToJson(this.allowedContactsForCallParsed, true);
    }

    public int getAllowedStrangeCall() {
        return this.allowedStrangeCall;
    }

    public void setAllowedStrangeCall(int allowedStrangeCall) {
        this.allowedStrangeCall = allowedStrangeCall;
    }

    private void allowedContactsToJson(List<AllowedContact> allowedContacts, boolean calls) throws JSONException {
        try {
            JSONArray jSONArray = new JSONArray();
            for (AllowedContact contact : allowedContacts) {
                JSONObject contactJson = new JSONObject();
                JSONArray phoneNumbersJson = new JSONArray();
                contactJson.put("contactName", contact.getContactName());
                contactJson.put("contactID", contact.getContactID());
                contactJson.put("dataSource", contact.getDataSource());
                for (String num : contact.getPhoneNum()) {
                    phoneNumbersJson.put(num);
                }
                contactJson.put("phoneNum", phoneNumbersJson);
                jSONArray.put(contactJson);
            }
            if (calls) {
                this.allowedContactsForCall = jSONArray.toString();
            } else {
                this.allowedContactsForMessage = jSONArray.toString();
            }
        } catch (JSONException e) {
            VSlog.e("ZenModeConfig", "allowedContactsToJson error", e);
        }
    }

    public void setAllowedContactsForMessage(List<AllowedContact> allowedContacts) throws JSONException {
        this.allowedContactsForMessageParsed = allowedContacts;
        allowedContactsToJson(this.allowedContactsForMessageParsed, false);
    }

    public VivoZenModeConfigImpl(Parcel source) {
        this.allowedPackages = new ArrayList();
        this.autoFocusRequests = new ArrayList();
        this.status = 2;
        this.order = 0;
        this.latestManualTimeStamp = -1L;
        this.latestFocusModeSwitch = -1;
        this.latestManualRuleId = -1;
        this.watchLatestFocusManualFlag = 0;
        this.allowedStrangeCall = 0;
        this.focusMode = source.readInt();
        this.notAllowInterception = source.readBoolean();
        if (sSupportFocusMode) {
            this.shouldMediaMute = source.readBoolean();
            this.name = source.readString();
            this.icon = source.readInt();
            this.color = source.readInt();
            this.autoFocus = source.readBoolean();
            this.automaticallyFocusFlags = source.readInt();
            this.allowedPackages.addAll(Arrays.asList((String[]) source.readStringArray().clone()));
            int focusSize = source.readInt();
            if (focusSize > 0) {
                ZenModeConfig.ZenRule[] focusRules = new ZenModeConfig.ZenRule[focusSize];
                source.readTypedArray(focusRules, ZenModeConfig.ZenRule.CREATOR);
                this.autoFocusRequests.addAll(Arrays.asList(focusRules));
            }
            this.status = source.readInt();
            int automaticZenAppSize = source.readInt();
            if (automaticZenAppSize > 0) {
                this.automaticZenUidWithPkgs = new ArrayList(automaticZenAppSize);
            }
            for (int i = 0; i < automaticZenAppSize; i++) {
                this.automaticZenUidWithPkgs.add(source.readString());
            }
            int i2 = source.readInt();
            this.order = i2;
            this.allowedContactsForCall = source.readString();
            this.allowedContactsForMessage = source.readString();
            this.allowedContactsForCallParsed = parseAllowedContactJsonToList(this.allowedContactsForCall);
            this.allowedContactsForMessageParsed = parseAllowedContactJsonToList(this.allowedContactsForMessage);
            this.allowedStrangeCall = source.readInt();
            this.latestManualTimeStamp = source.readLong();
            this.latestFocusModeSwitch = source.readInt();
            this.latestManualRuleId = source.readInt();
            this.watchLatestFocusManualFlag = source.readInt();
        }
    }

    public void writeToParcel(Parcel dest) {
        dest.writeParcelable(this, 0);
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.focusMode);
        dest.writeBoolean(this.notAllowInterception);
        if (sSupportFocusMode) {
            dest.writeBoolean(this.shouldMediaMute);
            dest.writeString(this.name);
            dest.writeInt(this.icon);
            dest.writeInt(this.color);
            dest.writeBoolean(this.autoFocus);
            dest.writeInt(this.automaticallyFocusFlags);
            dest.writeStringArray((String[]) this.allowedPackages.toArray(new String[0]));
            if (!this.autoFocusRequests.isEmpty()) {
                int size = this.autoFocusRequests.size();
                dest.writeInt(size);
                ZenModeConfig.ZenRule[] autoFocusRules = new ZenModeConfig.ZenRule[size];
                for (int i = 0; i < size; i++) {
                    autoFocusRules[i] = this.autoFocusRequests.get(i);
                }
                dest.writeTypedArray(autoFocusRules, 0);
            } else {
                dest.writeInt(0);
            }
            dest.writeInt(this.status);
            int automaticZenAppSize = this.automaticZenUidWithPkgs != null ? this.automaticZenUidWithPkgs.size() : 0;
            dest.writeInt(automaticZenAppSize);
            for (int i2 = 0; i2 < automaticZenAppSize; i2++) {
                dest.writeString(this.automaticZenUidWithPkgs.get(i2));
            }
            int i3 = this.order;
            dest.writeInt(i3);
            dest.writeString(this.allowedContactsForCall);
            dest.writeString(this.allowedContactsForMessage);
            dest.writeInt(this.allowedStrangeCall);
            dest.writeLong(this.latestManualTimeStamp);
            dest.writeInt(this.latestFocusModeSwitch);
            dest.writeInt(this.latestManualRuleId);
            dest.writeInt(this.watchLatestFocusManualFlag);
        }
    }

    public String toShortString() {
        return ",focusMode=" + this.focusMode + ",shouldMediaMute=" + this.shouldMediaMute + ",notAllowInterception=" + this.notAllowInterception + ",name=" + this.name + ",icon=" + this.icon + ",color=" + this.color + ",packages=" + Arrays.toString(this.allowedPackages.toArray()) + ",autoFocus=" + this.autoFocus + ",automaticallyFocusFlags=" + this.automaticallyFocusFlags + ",isDeleted=" + this.status;
    }

    public void toNotificationPolicy(NotificationManager.Policy policy) {
        policy.setFocusMode(this.focusMode);
        policy.setMediaMute(this.shouldMediaMute);
        policy.setNotAllowInterception(this.notAllowInterception);
        policy.setName(this.name);
        policy.setIcon(this.icon);
        policy.setColor(this.color);
        policy.setAutoFocus(this.autoFocus);
        policy.setAutomaticallyFocusFlags(this.automaticallyFocusFlags);
        policy.policyStatus = this.status;
        if (this.automaticZenUidWithPkgs != null) {
            policy.automaticZenUidWithPkgs = new ArrayList(this.automaticZenUidWithPkgs);
        }
        policy.order = this.order;
        policy.allowedContactsForCall = this.allowedContactsForCall;
        policy.allowedContactsForMessage = this.allowedContactsForMessage;
        policy.setAllowedStrangeCall(this.allowedStrangeCall);
    }

    public void applyNotificationPolicy(NotificationManager.Policy policy) {
        if (sSupportFocusMode) {
            this.focusMode = policy.getFocusMode();
            this.name = policy.getName();
            this.icon = policy.getIcon();
            this.color = policy.getColor();
            this.notAllowInterception = policy.mNotAllowInterception;
            this.shouldMediaMute = policy.shouldMediaMute();
            this.autoFocus = policy.getAutoFocus();
            this.automaticallyFocusFlags = policy.getAutomaticallyFocusFlags();
            this.status = policy.policyStatus;
            this.automaticZenUidWithPkgs = policy.automaticZenUidWithPkgs;
            this.allowedContactsForCall = policy.allowedContactsForCall;
            this.allowedContactsForMessage = policy.allowedContactsForMessage;
            this.allowedContactsForCallParsed = parseAllowedContactJsonToList(this.allowedContactsForCall);
            this.allowedContactsForMessageParsed = parseAllowedContactJsonToList(this.allowedContactsForMessage);
            this.allowedStrangeCall = policy.getAllowedStrangeCall();
        }
    }

    public void populate(ZenModeConfig newConfig) {
        IVivoZenModeConfig vivoTo = newConfig.getVivoInjectInstance();
        if (vivoTo != null) {
            VivoZenModeConfigImpl vivoImpl = (VivoZenModeConfigImpl) vivoTo;
            this.notAllowInterception = vivoImpl.notAllowInterception;
            this.focusMode = vivoImpl.focusMode;
            this.name = vivoImpl.name;
            if (sSupportFocusMode) {
                this.icon = vivoImpl.icon;
                this.color = vivoImpl.color;
                this.shouldMediaMute = vivoImpl.shouldMediaMute;
                this.autoFocus = vivoImpl.autoFocus;
                this.automaticallyFocusFlags = vivoImpl.automaticallyFocusFlags;
                this.allowedPackages.clear();
                this.allowedPackages.addAll(vivoImpl.allowedPackages);
                this.autoFocusRequests.clear();
                this.autoFocusRequests.addAll(vivoImpl.autoFocusRequests);
                this.name = vivoImpl.name;
                this.order = vivoImpl.order;
                this.automaticZenUidWithPkgs = vivoImpl.automaticZenUidWithPkgs;
                this.allowedContactsForCall = vivoImpl.allowedContactsForCall;
                this.allowedContactsForMessage = vivoImpl.allowedContactsForMessage;
                this.latestManualTimeStamp = vivoImpl.latestManualTimeStamp;
                this.latestFocusModeSwitch = vivoImpl.latestFocusModeSwitch;
                this.latestManualRuleId = vivoImpl.latestManualRuleId;
                this.watchLatestFocusManualFlag = vivoImpl.watchLatestFocusManualFlag;
            }
            this.allowedStrangeCall = vivoImpl.allowedStrangeCall;
        }
    }

    public int hashCode() {
        return Objects.hash(Integer.valueOf(this.focusMode), Boolean.valueOf(this.shouldMediaMute), Boolean.valueOf(this.notAllowInterception), Boolean.valueOf(this.autoFocus), Integer.valueOf(this.automaticallyFocusFlags), this.name, this.autoFocusRequests, this.allowedPackages, Integer.valueOf(this.status), this.automaticZenUidWithPkgs, this.allowedContactsForCall, this.allowedContactsForMessage, Integer.valueOf(this.allowedStrangeCall));
    }

    public boolean equals(Object obj) {
        if (!(obj instanceof VivoZenModeConfigImpl)) {
            return false;
        }
        if (obj == this) {
            return true;
        }
        VivoZenModeConfigImpl other = (VivoZenModeConfigImpl) obj;
        return other.focusMode == this.focusMode && other.shouldMediaMute == this.shouldMediaMute && other.notAllowInterception == this.notAllowInterception && other.autoFocus == this.autoFocus && other.automaticallyFocusFlags == this.automaticallyFocusFlags && Objects.equals(other.name, this.name) && Objects.equals(other.autoFocusRequests, this.autoFocusRequests) && Objects.equals(other.allowedPackages, this.allowedPackages) && this.status == other.status && Objects.equals(other.automaticZenUidWithPkgs, this.automaticZenUidWithPkgs) && Objects.equals(other.allowedContactsForCall, this.allowedContactsForCall) && Objects.equals(other.allowedContactsForMessage, this.allowedContactsForMessage) && Objects.equals(Integer.valueOf(other.allowedStrangeCall), Integer.valueOf(this.allowedStrangeCall));
    }

    public void readXml(String tag, TypedXmlPullParser parser) {
        if ("focus".equals(tag)) {
            this.focusMode = safeInt(parser, "mode", this.focusMode);
            this.name = parser.getAttributeValue((String) null, "name");
            this.shouldMediaMute = safeBoolean(parser, "shouldMediaMute", this.shouldMediaMute);
            this.notAllowInterception = safeBoolean(parser, "notAllowInterception", this.notAllowInterception);
            this.icon = safeInt(parser, "icon", this.icon);
            this.color = safeInt(parser, Calendar.CalendarsColumns.COLOR, this.color);
            this.autoFocus = safeBoolean(parser, "autoFocus", this.autoFocus);
            this.automaticallyFocusFlags = safeInt(parser, "automaticallyFocusFlags", this.automaticallyFocusFlags);
            this.allowedPackages = parsePackages(parser, "packages");
            this.status = safeInt(parser, "status", 2);
            this.automaticZenUidWithPkgs = parsePackages(parser, "autoPkgs");
            this.order = safeInt(parser, "order", this.focusMode);
            return;
        }
        if ("focus_requests".equals(tag)) {
            ZenModeConfig.ZenRule autoFocusRequest = ZenModeConfig.readRuleXml(parser);
            if (autoFocusRequest != null) {
                this.autoFocusRequests.add(autoFocusRequest);
                return;
            }
            return;
        }
        if ("tag_allow_contacts".equals(tag)) {
            this.allowedContactsForCall = parser.getAttributeValue((String) null, "allow_contacts_call");
            this.allowedContactsForMessage = parser.getAttributeValue((String) null, "allow_contacts_message");
            this.allowedContactsForCallParsed = parseAllowedContactJsonToList(this.allowedContactsForCall);
            this.allowedContactsForMessageParsed = parseAllowedContactJsonToList(this.allowedContactsForMessage);
            this.allowedStrangeCall = safeInt(parser, "strangeCall", 0);
            this.latestManualRuleId = safeInt(parser, LATEST_MANUAL_ID, -1);
            this.latestFocusModeSwitch = safeInt(parser, LATEST_MANUAL_SWITCH, -1);
            this.latestManualTimeStamp = safeLong(parser, LATEST_MANUAL_TIMESTAMP, -1L);
        }
    }

    public void writeXml(TypedXmlSerializer out) throws IOException {
        if (sSupportFocusMode) {
            out.startTag((String) null, "focus");
            out.attributeInt((String) null, "mode", this.focusMode);
            out.attributeBoolean((String) null, "shouldMediaMute", this.shouldMediaMute);
            out.attributeBoolean((String) null, "notAllowInterception", this.notAllowInterception);
            if (this.name != null) {
                out.attribute((String) null, "name", this.name);
            }
            out.attributeInt((String) null, "icon", this.icon);
            out.attributeInt((String) null, Calendar.CalendarsColumns.COLOR, this.color);
            out.attribute((String) null, "packages", packagesToString(this.allowedPackages));
            out.attribute((String) null, "autoPkgs", packagesToString(this.automaticZenUidWithPkgs));
            out.attributeBoolean((String) null, "autoFocus", this.autoFocus);
            out.attributeInt((String) null, "automaticallyFocusFlags", this.automaticallyFocusFlags);
            out.attributeInt((String) null, "status", this.status);
            out.attributeInt((String) null, "order", this.order);
            out.endTag((String) null, "focus");
            int size = this.autoFocusRequests.size();
            for (int i = 0; i < size; i++) {
                out.startTag((String) null, "focus_requests");
                ZenModeConfig.writeRuleXml(this.autoFocusRequests.get(i), out);
                out.endTag((String) null, "focus_requests");
            }
            out.startTag((String) null, "tag_allow_contacts");
            if (!TextUtils.isEmpty(this.allowedContactsForCall)) {
                out.attribute((String) null, "allow_contacts_call", this.allowedContactsForCall);
            }
            if (!TextUtils.isEmpty(this.allowedContactsForMessage)) {
                out.attribute((String) null, "allow_contacts_message", this.allowedContactsForMessage);
            }
            out.attributeInt((String) null, "strangeCall", this.allowedStrangeCall);
            out.attributeInt((String) null, LATEST_MANUAL_ID, this.latestManualRuleId);
            out.attributeInt((String) null, LATEST_MANUAL_SWITCH, this.latestFocusModeSwitch);
            out.attributeLong((String) null, LATEST_MANUAL_TIMESTAMP, this.latestManualTimeStamp);
            out.endTag((String) null, "tag_allow_contacts");
        }
    }

    private static List<String> parsePackages(TypedXmlPullParser parser, String attributeName) {
        List<String> packagesResult = new ArrayList<>();
        String combinedArray = parser.getAttributeValue((String) null, attributeName);
        if (!TextUtils.isEmpty(combinedArray)) {
            String[] packages = combinedArray.split("-");
            for (String packageName : packages) {
                if (!TextUtils.isEmpty(packageName) && !packagesResult.contains(packageName)) {
                    packagesResult.add(packageName);
                }
            }
        }
        return packagesResult;
    }

    private String packagesToString(List<String> packages) {
        StringBuilder stringBuilder = new StringBuilder();
        if (packages != null && packages.size() != 0) {
            for (String key : packages) {
                stringBuilder.append(key);
                stringBuilder.append("-");
            }
        }
        return stringBuilder.toString();
    }

    private List<AllowedContact> parseAllowedContactJsonToList(String allowedContacts) throws JSONException {
        List<AllowedContact> result = new ArrayList<>();
        if (!TextUtils.isEmpty(allowedContacts)) {
            try {
                JSONArray jsonArray = new JSONArray(allowedContacts);
                int length = jsonArray.length();
                for (int i = 0; i < length; i++) {
                    JSONObject contact = jsonArray.getJSONObject(i);
                    if (contact != null) {
                        List<String> numberList = new ArrayList<>();
                        JSONArray phoneNums = contact.getJSONArray("phoneNum");
                        int phoneNumSize = phoneNums.length();
                        for (int j = 0; j < phoneNumSize; j++) {
                            String number = phoneNums.getString(j);
                            if (TextUtils.isEmpty(number)) {
                                break;
                            }
                            numberList.add(number);
                        }
                        String name = contact.getString("contactName");
                        long id = contact.getLong("contactID");
                        String dataSource = contact.getString("dataSource");
                        AllowedContact temp = new AllowedContact();
                        temp.setContactID(id);
                        temp.setContactName(name);
                        temp.setDataSource(dataSource);
                        temp.setPhoneNum(numberList);
                        result.add(temp);
                    }
                }
                return result;
            } catch (JSONException e) {
                VSlog.e("ZenModeHelper", "parse Json error: " + e.getMessage());
                return result;
            }
        }
        return result;
    }

    private static boolean safeBoolean(TypedXmlPullParser parser, String att, boolean defValue) {
        return parser.getAttributeBoolean((String) null, att, defValue);
    }

    private static int safeInt(TypedXmlPullParser parser, String att, int defValue) {
        return parser.getAttributeInt((String) null, att, defValue);
    }

    private static long safeLong(TypedXmlPullParser parser, String att, long defValue) {
        String val = parser.getAttributeValue((String) null, att);
        return tryParseLong(val, defValue);
    }

    private static long tryParseLong(String value, long defValue) {
        if (TextUtils.isEmpty(value)) {
            return defValue;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return defValue;
        }
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }
}
