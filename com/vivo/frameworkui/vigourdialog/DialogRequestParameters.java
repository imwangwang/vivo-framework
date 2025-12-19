package com.vivo.frameworkui.vigourdialog;

import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.UUID;

/* loaded from: classes.dex */
public class DialogRequestParameters implements Parcelable {
    public static final Parcelable.Creator<DialogRequestParameters> CREATOR = new Parcelable.Creator<DialogRequestParameters>() { // from class: com.vivo.frameworkui.vigourdialog.DialogRequestParameters.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public DialogRequestParameters createFromParcel(Parcel in) {
            return new DialogRequestParameters(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public DialogRequestParameters[] newArray(int size) {
            return new DialogRequestParameters[size];
        }
    };
    public static final String DIALOG_ID_ERROR = "dialog_id_error";
    private static final String DIALOG_PARAMS_BUTTONTEXT_NEG = "dialog_params_buttontext_neg";
    private static final String DIALOG_PARAMS_BUTTONTEXT_NEU = "dialog_params_buttontext_neu";
    private static final String DIALOG_PARAMS_BUTTONTEXT_POS = "dialog_params_buttontext_pos";
    private static final String DIALOG_PARAMS_CANCELABLE = "dialog_params_cancelable";
    private static final String DIALOG_PARAMS_CANCELED_TOUCH_OUTSIDE = "dialog_params_canceled_touch_outside";
    private static final String DIALOG_PARAMS_CHECKBOX_STATE = "dialog_params_checkbox_state";
    private static final String DIALOG_PARAMS_DESCRIPTION_MESSAGE = "dialog_params_description_message";
    private static final String DIALOG_PARAMS_ID = "dialog_params_id";
    private static final String DIALOG_PARAMS_ITEMS = "dialog_params_items";
    private static final String DIALOG_PARAMS_MESSAGE = "dialog_params_message";
    private static final String DIALOG_PARAMS_MESSAGE_CHECKBOX = "dialog_params_message_checkbox";
    private static final String DIALOG_PARAMS_MESSAGE_FIRST = "dialog_params_message_first";
    private static final String DIALOG_PARAMS_MESSAGE_LOADING = "dialog_params_message_loading";
    private static final String DIALOG_PARAMS_MESSAGE_SECOND = "dialog_params_message_second";
    private static final String DIALOG_PARAMS_MESSAGE_TRANSPORT = "dialog_params_message_transport";
    private static final String DIALOG_PARAMS_MULTI_CHOICE_ITEM = "dialog_params_multi_choice_item";
    private static final String DIALOG_PARAMS_MULTI_CHOICE_STATE = "dialog_params_multi_choice_state";
    private static final String DIALOG_PARAMS_SINGLE_CHOICE_ITEMS = "dialog_params_single_choice_items";
    private static final String DIALOG_PARAMS_SINGLE_CHOICE_POS = "dialog_params_single_choice_pos";
    private static final String DIALOG_PARAMS_SUBTITLE = "dialog_params_subtitle";
    private static final String DIALOG_PARAMS_THEME_TYPE = "dialog_params_theme_type";
    private static final String DIALOG_PARAMS_TITLE = "dialog_params_title";
    private static final String DIALOG_PARAMS_TYPE = "dialog_params_type";
    private static final String DIALOG_PARAMS_WINDOW_TYPE = "dialog_params_window_type";
    public static final int DIALOG_TYPE_BASIC = 1;
    public static final int DIALOG_TYPE_CHECKBOX = 2;
    public static final int DIALOG_TYPE_CUSTOM = 0;
    public static final int DIALOG_TYPE_MULTICHOICE = 4;
    public static final int DIALOG_TYPE_PROGRESS = 5;
    public static final int DIALOG_TYPE_SINGLECHOICE = 3;
    public static final int V_DIALOG_ALERT = -1;
    public static final int V_DIALOG_ALERT_LIST = -4;
    public static final int V_DIALOG_ALERT_LIST_MARK = -5;
    public static final int V_DIALOG_ALERT_LIST_MARK_DEL = -6;
    public static final int V_DIALOG_ALERT_LIST_MARK_DOUBLE = -8;
    public static final int V_DIALOG_ALERT_MARK = -2;
    public static final int V_DIALOG_ALERT_MARK_DEL = -3;
    public static final int V_DIALOG_ALERT_MARK_DOUBLE = -7;
    public static final int V_DIALOG_ALERT_PROGRESS = -9;
    private String dialogId;
    private boolean mCancelable;
    private boolean mCanceledOnTouchOutside;
    private String mCheckBoxMessage;
    private boolean mCheckBoxState;
    private String mDescriptionMessage;
    private int mDialogType;
    private String[] mItems;
    private String mLoadingMessage;
    private String mMessage;
    private String mMessageFirst;
    private String mMessageSecond;
    private String[] mMultiChoiceItem;
    private boolean[] mMultiChoiceItemSelectState;
    private String mNegativeButtonText;
    private String mNeutralButtonText;
    private String mPostiveButtonText;
    private String[] mSingleChoiceItems;
    private int mSingleChoiceSelectPos;
    private String mSubTitle;
    private int mThemeType;
    private String mTitle;
    private String mTransportMessage;
    private int mWindowType;

    public DialogRequestParameters(int dialogType) {
        this(dialogType, 0);
    }

    public DialogRequestParameters(int dialogType, int themeType) {
        this.mDialogType = 0;
        this.mThemeType = 0;
        this.mWindowType = 0;
        this.mCancelable = true;
        this.mCanceledOnTouchOutside = true;
        this.mSingleChoiceSelectPos = -1;
        this.mDialogType = dialogType;
        this.mThemeType = themeType;
        this.dialogId = UUID.randomUUID().toString();
    }

    public DialogRequestParameters(Parcel in) {
        this.mDialogType = 0;
        this.mThemeType = 0;
        this.mWindowType = 0;
        this.mCancelable = true;
        this.mCanceledOnTouchOutside = true;
        this.mSingleChoiceSelectPos = -1;
        Bundle bundle = in.readBundle(getClass().getClassLoader());
        if (bundle != null) {
            this.mDialogType = bundle.getInt(DIALOG_PARAMS_TYPE, 0);
            this.mThemeType = bundle.getInt(DIALOG_PARAMS_THEME_TYPE, 0);
            this.mWindowType = bundle.getInt(DIALOG_PARAMS_WINDOW_TYPE, 0);
            this.mTitle = bundle.getString(DIALOG_PARAMS_TITLE);
            this.mSubTitle = bundle.getString(DIALOG_PARAMS_SUBTITLE);
            this.mMessage = bundle.getString(DIALOG_PARAMS_MESSAGE);
            this.mDescriptionMessage = bundle.getString(DIALOG_PARAMS_DESCRIPTION_MESSAGE);
            this.mMessageFirst = bundle.getString(DIALOG_PARAMS_MESSAGE_FIRST);
            this.mMessageSecond = bundle.getString(DIALOG_PARAMS_MESSAGE_SECOND);
            this.mTransportMessage = bundle.getString(DIALOG_PARAMS_MESSAGE_TRANSPORT);
            this.mCheckBoxMessage = bundle.getString(DIALOG_PARAMS_MESSAGE_CHECKBOX);
            this.mLoadingMessage = bundle.getString(DIALOG_PARAMS_MESSAGE_LOADING);
            this.mPostiveButtonText = bundle.getString(DIALOG_PARAMS_BUTTONTEXT_POS);
            this.mNegativeButtonText = bundle.getString(DIALOG_PARAMS_BUTTONTEXT_NEG);
            this.mNeutralButtonText = bundle.getString(DIALOG_PARAMS_BUTTONTEXT_NEU);
            this.mCheckBoxState = bundle.getBoolean(DIALOG_PARAMS_CHECKBOX_STATE, false);
            this.mCancelable = bundle.getBoolean(DIALOG_PARAMS_CANCELABLE, true);
            this.mCanceledOnTouchOutside = bundle.getBoolean(DIALOG_PARAMS_CANCELED_TOUCH_OUTSIDE, true);
            this.mSingleChoiceItems = bundle.getStringArray(DIALOG_PARAMS_SINGLE_CHOICE_ITEMS);
            this.mSingleChoiceSelectPos = bundle.getInt(DIALOG_PARAMS_SINGLE_CHOICE_POS, -1);
            this.mMultiChoiceItem = bundle.getStringArray(DIALOG_PARAMS_MULTI_CHOICE_ITEM);
            this.mMultiChoiceItemSelectState = bundle.getBooleanArray(DIALOG_PARAMS_MULTI_CHOICE_STATE);
            this.mItems = bundle.getStringArray(DIALOG_PARAMS_ITEMS);
        }
        this.dialogId = UUID.randomUUID().toString();
    }

    public String getDialogId() {
        return this.dialogId;
    }

    public void setDialogId(String dialogId) {
        this.dialogId = dialogId;
    }

    public int getThemeType() {
        return this.mThemeType;
    }

    public void setThemeType(int themeType) {
        this.mThemeType = themeType;
    }

    public int getWindowType() {
        return this.mWindowType;
    }

    public void setWindowType(int windowType) {
        this.mWindowType = windowType;
    }

    public String getTitle() {
        return this.mTitle;
    }

    public void setTitle(String title) {
        this.mTitle = title;
    }

    public String getSubTitle() {
        return this.mSubTitle;
    }

    public void setSubTitle(String subTitle) {
        this.mSubTitle = subTitle;
    }

    public String getMessage() {
        return this.mMessage;
    }

    public void setMessage(String message) {
        this.mMessage = message;
    }

    public String getDescriptionMessage() {
        return this.mDescriptionMessage;
    }

    public void setDescriptionMessage(String descriptionMessage) {
        this.mDescriptionMessage = descriptionMessage;
    }

    public String getMessageFirst() {
        return this.mMessageFirst;
    }

    public void setMessageFirst(String messageFirst) {
        this.mMessageFirst = messageFirst;
    }

    public String getMessageSecond() {
        return this.mMessageSecond;
    }

    public void setMessageSecond(String messageSecond) {
        this.mMessageSecond = messageSecond;
    }

    public String getTransportMessage() {
        return this.mTransportMessage;
    }

    public void setTransportMessage(String transportMessage) {
        this.mTransportMessage = transportMessage;
    }

    public String getCheckBoxMessage() {
        return this.mCheckBoxMessage;
    }

    public void setCheckBoxMessage(String checkBoxMessage) {
        this.mCheckBoxMessage = checkBoxMessage;
    }

    public String getLoadingMessage() {
        return this.mLoadingMessage;
    }

    public void setLoadingMessage(String loadingMessage) {
        this.mLoadingMessage = loadingMessage;
    }

    public String getPostiveButtonText() {
        return this.mPostiveButtonText;
    }

    public void setPostiveButtonText(String postiveButtonText) {
        this.mPostiveButtonText = postiveButtonText;
    }

    public String getNegativeButtonText() {
        return this.mNegativeButtonText;
    }

    public void setNegativeButtonText(String negativeButtonText) {
        this.mNegativeButtonText = negativeButtonText;
    }

    public String getNeutralButtonText() {
        return this.mNeutralButtonText;
    }

    public void setNeutralButtonText(String neutralButtonText) {
        this.mNeutralButtonText = neutralButtonText;
    }

    public boolean isCancelable() {
        return this.mCancelable;
    }

    public void setCancelable(boolean cancelable) {
        this.mCancelable = cancelable;
    }

    public boolean isCanceledOnTouchOutside() {
        return this.mCanceledOnTouchOutside;
    }

    public void setCanceledOnTouchOutside(boolean canceledOnTouchOutside) {
        this.mCanceledOnTouchOutside = canceledOnTouchOutside;
    }

    public String[] getSingleChoiceItems() {
        return this.mSingleChoiceItems;
    }

    public void setSingleChoiceItems(String[] singleChoiceItems) {
        this.mSingleChoiceItems = singleChoiceItems;
    }

    public int getSingleChoiceSelectPos() {
        return this.mSingleChoiceSelectPos;
    }

    public void setSingleChoiceSelectPos(int singleChoiceSelectPos) {
        this.mSingleChoiceSelectPos = singleChoiceSelectPos;
    }

    public String[] getMultiChoiceItem() {
        return this.mMultiChoiceItem;
    }

    public void setMultiChoiceItem(String[] multiChoiceItem) {
        this.mMultiChoiceItem = multiChoiceItem;
    }

    public boolean[] getMultiChoiceItemSelectState() {
        return this.mMultiChoiceItemSelectState;
    }

    public void setMultiChoiceItemSelectState(boolean[] multiChoiceItemSelectState) {
        this.mMultiChoiceItemSelectState = multiChoiceItemSelectState;
    }

    public String[] getItems() {
        return this.mItems;
    }

    public void setItems(String[] items) {
        this.mItems = items;
    }

    public int getDialogType() {
        return this.mDialogType;
    }

    public void setDialogType(int dialogType) {
        this.mDialogType = dialogType;
    }

    public boolean getCheckBoxState() {
        return this.mCheckBoxState;
    }

    public void setCheckBoxState(boolean checkBoxState) {
        this.mCheckBoxState = checkBoxState;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        Bundle bundle = new Bundle();
        bundle.putInt(DIALOG_PARAMS_TYPE, this.mDialogType);
        if (this.mThemeType != 0) {
            bundle.putInt(DIALOG_PARAMS_THEME_TYPE, this.mThemeType);
        }
        if (this.mWindowType != 0) {
            bundle.putInt(DIALOG_PARAMS_WINDOW_TYPE, this.mWindowType);
        }
        if (isDataValid(this.mTitle)) {
            bundle.putString(DIALOG_PARAMS_TITLE, this.mTitle);
        }
        if (isDataValid(this.mSubTitle)) {
            bundle.putString(DIALOG_PARAMS_SUBTITLE, this.mSubTitle);
        }
        if (isDataValid(this.mMessage)) {
            bundle.putString(DIALOG_PARAMS_MESSAGE, this.mMessage);
        }
        if (isDataValid(this.mDescriptionMessage)) {
            bundle.putString(DIALOG_PARAMS_DESCRIPTION_MESSAGE, this.mDescriptionMessage);
        }
        if (isDataValid(this.mMessageFirst)) {
            bundle.putString(DIALOG_PARAMS_MESSAGE_FIRST, this.mMessageFirst);
        }
        if (isDataValid(this.mMessageSecond)) {
            bundle.putString(DIALOG_PARAMS_MESSAGE_SECOND, this.mMessageSecond);
        }
        if (isDataValid(this.mTransportMessage)) {
            bundle.putString(DIALOG_PARAMS_MESSAGE_TRANSPORT, this.mTransportMessage);
        }
        if (isDataValid(this.mCheckBoxMessage)) {
            bundle.putString(DIALOG_PARAMS_MESSAGE_CHECKBOX, this.mCheckBoxMessage);
        }
        if (isDataValid(this.mLoadingMessage)) {
            bundle.putString(DIALOG_PARAMS_MESSAGE_LOADING, this.mLoadingMessage);
        }
        if (isDataValid(this.mPostiveButtonText)) {
            bundle.putString(DIALOG_PARAMS_BUTTONTEXT_POS, this.mPostiveButtonText);
        }
        if (isDataValid(this.mNegativeButtonText)) {
            bundle.putString(DIALOG_PARAMS_BUTTONTEXT_NEG, this.mNegativeButtonText);
        }
        if (isDataValid(this.mNeutralButtonText)) {
            bundle.putString(DIALOG_PARAMS_BUTTONTEXT_NEU, this.mNeutralButtonText);
        }
        bundle.putBoolean(DIALOG_PARAMS_CHECKBOX_STATE, this.mCheckBoxState);
        bundle.putBoolean(DIALOG_PARAMS_CANCELABLE, this.mCancelable);
        bundle.putBoolean(DIALOG_PARAMS_CANCELED_TOUCH_OUTSIDE, this.mCanceledOnTouchOutside);
        if (isDataValid(this.mSingleChoiceItems)) {
            bundle.putStringArray(DIALOG_PARAMS_SINGLE_CHOICE_ITEMS, this.mSingleChoiceItems);
        }
        if (this.mSingleChoiceSelectPos > -1) {
            bundle.putInt(DIALOG_PARAMS_SINGLE_CHOICE_POS, this.mSingleChoiceSelectPos);
        }
        if (isDataValid(this.mMultiChoiceItem)) {
            bundle.putStringArray(DIALOG_PARAMS_MULTI_CHOICE_ITEM, this.mMultiChoiceItem);
        }
        if (isDataValid(this.mMultiChoiceItemSelectState)) {
            bundle.putBooleanArray(DIALOG_PARAMS_MULTI_CHOICE_STATE, this.mMultiChoiceItemSelectState);
        }
        if (isDataValid(this.mItems)) {
            bundle.putStringArray(DIALOG_PARAMS_ITEMS, this.mItems);
        }
        dest.writeBundle(bundle);
    }

    public static boolean isDataValid(String data) {
        return (data == null || data.isEmpty()) ? false : true;
    }

    public static boolean isDataValid(boolean[] data) {
        return data != null && data.length > 0;
    }

    public static boolean isDataValid(String[] data) {
        return data != null && data.length > 0;
    }
}
