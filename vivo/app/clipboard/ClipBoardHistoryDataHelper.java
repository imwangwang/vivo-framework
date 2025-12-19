package vivo.app.clipboard;

import android.content.ClipData;
import android.content.Context;
import android.os.Environment;
import android.widget.IVigourTierConfig;
import com.vivo.common.utils.VLog;
import java.io.File;
import java.util.LinkedList;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

/* loaded from: classes.dex */
public class ClipBoardHistoryDataHelper extends JSONParseHelper<LinkedList<ClipboardData>> {
    private static final String CLIPBOARDFILE_EXT = ".json";
    private static final String CLIPBOARDFILE_FILE = "Clipboard_HistoryData";
    private static final String CLIPBOARDFILE_PATH = "/system";
    private static final String CLIPBOARDFILE_SEPARATOR = "_";
    private static final String CLIPBOARDFILE_VOS_FILE = "Clipboard_Vos_HistoryData";
    private static final String JSON_LABEL_AGED = "startagedtime";
    private static final String JSON_LABEL_FUZZY = "fuzzytext";
    private static final String JSON_LABEL_LOCK = "lockstate";
    private static final String JSON_LABEL_ROOT = "historyclipdatas";
    private static final String JSON_LABEL_TEXT = "text";
    private static final String JSON_LABEL_VERSION = "version";
    private static final String TAG = "ClipBoardHistoryDataHelper";
    private boolean isVosClipboard = IVigourTierConfig.CLIPBOARD_VOS_2_1;
    private Context mContext;
    private int mUserId;
    private final String sFilePath;

    private ClipBoardHistoryDataHelper(Context context) {
        String FILENAME = CLIPBOARDFILE_FILE;
        this.sFilePath = Environment.getDataDirectory() + CLIPBOARDFILE_PATH + File.separator + (this.isVosClipboard ? CLIPBOARDFILE_VOS_FILE : FILENAME) + CLIPBOARDFILE_EXT;
        this.mContext = context;
        this.mUserId = 0;
    }

    public ClipBoardHistoryDataHelper(Context context, int userId) {
        String FILENAME = CLIPBOARDFILE_FILE;
        FILENAME = this.isVosClipboard ? CLIPBOARDFILE_VOS_FILE : FILENAME;
        VLog.d(TAG, "ClipBoardHistoryDataHelper: " + userId);
        if (userId <= 0) {
            this.sFilePath = Environment.getDataDirectory() + CLIPBOARDFILE_PATH + File.separator + FILENAME + CLIPBOARDFILE_EXT;
        } else {
            this.sFilePath = Environment.getDataDirectory() + CLIPBOARDFILE_PATH + File.separator + FILENAME + CLIPBOARDFILE_SEPARATOR + userId + CLIPBOARDFILE_EXT;
        }
        this.mContext = context;
        this.mUserId = userId;
    }

    public int getUserId() {
        return this.mUserId;
    }

    public void writeDataToFile(LinkedList<ClipboardData> data) {
        writeDataToFile(data, 0);
    }

    public void writeDataToFile(LinkedList<ClipboardData> data, int version) {
        synchronized (this.sFilePath) {
            LinkedList<ClipboardData> clipboardWrite = new LinkedList<>();
            clipboardWrite.addAll(data);
            writeJSONtoFile(this.sFilePath, clipboardWrite, version);
        }
    }

    public LinkedList<ClipboardData> readDataFromFile() {
        LinkedList<ClipboardData> clipRead;
        synchronized (this.sFilePath) {
            clipRead = readJSONfromFile(this.sFilePath);
            if (clipRead == null) {
                clipRead = new LinkedList<>();
            }
        }
        return clipRead;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // vivo.app.clipboard.JSONParseHelper
    public JSONObject generateJSON(LinkedList<ClipboardData> data, int version) throws JSONException {
        JSONObject jSONObject = new JSONObject();
        JSONArray rootArrayJOBJ = new JSONArray();
        try {
            jSONObject.put(JSON_LABEL_ROOT, rootArrayJOBJ);
        } catch (JSONException e) {
            VLog.e(TAG, "Failed to put data to JSONObject");
        }
        if (data != null) {
            for (int i = 0; i < data.size(); i++) {
                ClipboardData clipboardData = data.get(i);
                JSONObject obj = new JSONObject();
                obj.put("text", clipboardData.getClipDataText());
                obj.put(JSON_LABEL_LOCK, clipboardData.getClipDataLockState());
                if (this.isVosClipboard) {
                    obj.put(JSON_LABEL_AGED, clipboardData.getStartAgedTime());
                    obj.put(JSON_LABEL_FUZZY, clipboardData.getFuzzyText());
                }
                rootArrayJOBJ.put(obj);
            }
            jSONObject.put("version", version);
            return jSONObject;
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // vivo.app.clipboard.JSONParseHelper
    public LinkedList<ClipboardData> parseJSON(String json) throws JSONException {
        LinkedList<ClipboardData> clipboardRead = new LinkedList<>();
        int version = 0;
        try {
            JSONObject object = (JSONObject) new JSONTokener(json).nextValue();
            if (object != null) {
                JSONArray array = object.getJSONArray(JSON_LABEL_ROOT);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);
                    obj.getString("text");
                    if (obj.getBoolean(JSON_LABEL_LOCK)) {
                        VLog.v(TAG, "true");
                    } else {
                        VLog.v(TAG, "false");
                    }
                    ClipData clip = ClipData.newPlainText(null, obj.getString("text"));
                    ClipboardData clipData = new ClipboardData(clip, obj.getBoolean(JSON_LABEL_LOCK), this.mContext);
                    if (this.isVosClipboard) {
                        clipData.setStartAgedTime(obj.getLong(JSON_LABEL_AGED));
                        clipData.setFuzzyText(obj.getString(JSON_LABEL_FUZZY));
                    }
                    clipboardRead.add(clipData);
                }
            }
            JSONObject object2 = (JSONObject) new JSONTokener(json).nextValue();
            if (object2 != null) {
                version = object2.getInt("version");
            }
            if (version > 100) {
                return new LinkedList<>();
            }
        } catch (JSONException e) {
            VLog.e(TAG, "Failed to parse Json");
        }
        return clipboardRead;
    }
}
