package com.vivo.clipboard.remote;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.Context;
import android.net.Uri;
import android.os.PersistableBundle;
import android.text.TextUtils;
import android.util.JsonReader;
import android.util.JsonToken;
import android.util.JsonWriter;
import com.vivo.clipboard.VivoFileHelper;
import com.vivo.clipboard.VivoSupClipConstans;
import com.vivo.clipboard.VivoSupClipData;
import com.vivo.common.utils.VLog;
import com.vivo.cowork.device.DeviceInfo;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Set;

/* loaded from: classes.dex */
public class VivoSupJsonWrap {
    public static final String CLIPBOARD_REMOTE = "clipboard_remote";
    public static final int CLIPBOARD_REMOTE_STATE = 1;
    public static final String JSON_CALLIMG_APK = "callingapk";
    public static final String JSON_DATA_FROM = "data_from";
    public static final String JSON_DEVICE_ID = "deviceid";
    public static final String JSON_DEVICE_NAME = "devicename";
    public static final String JSON_DEVICE_TYPE = "devicetype";
    public static final String JSON_EXTRABUNDLE = "extrabundle";
    public static final String JSON_EXTRAFLAG = "extraflag";
    public static final String JSON_EXTRATEXT1 = "extratext1";
    public static final String JSON_EXTRATEXT2 = "extratext2";
    public static final String JSON_EXTRATEXT3 = "extratext3";
    public static final String JSON_EXTRATEXT4 = "extratext4";
    public static final String JSON_FILE_EXTENSION = "vivo.clipboard.extra.extension";
    public static final String JSON_FLAG = "flag";
    public static final String JSON_ITEMS = "items";
    public static final String JSON_ITEMS_HTML = "htmltext";
    public static final String JSON_ITEMS_PATH = "path";
    public static final String JSON_ITEMS_TEXT = "text";
    public static final String JSON_ITEMS_URI = "uri";
    public static final String JSON_LABLE = "lable";
    public static final String JSON_LOCAL_DEVICE_TYPE = "localdevicetype";
    public static final String JSON_MIMETYPES = "mimetypes";
    public static final String JSON_NICK_NAME = "nickname";
    public static final String JSON_TIMESTAMP = "timestamp";
    public static final String JSON_TYPE = "type";
    private static final String TAG = "VivoSupJsonWrap";

    public static ClipData readClipDataJson(String data, DeviceInfo localDevice, int dataFrom) throws IOException {
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "read clipData Json data:" + data);
        }
        InputStream in = new ByteArrayInputStream(data.getBytes());
        JsonReader reader = new JsonReader(new InputStreamReader(in, "UTF-8"));
        try {
            return readClipData(reader, localDevice, dataFrom);
        } finally {
            reader.close();
        }
    }

    private static ClipData readClipData(JsonReader reader, DeviceInfo localDevice, int dataFrom) throws IOException {
        int type;
        String nickName;
        int deviceType;
        String deviceName;
        String lable = null;
        ArrayList<ClipData.Item> items = new ArrayList<>();
        ArrayList<String> mimeTypes = new ArrayList<>();
        String deviceId = null;
        String deviceName2 = null;
        String nickName2 = null;
        int deviceType2 = 1;
        long timeStamp = 0;
        int type2 = 0;
        ArrayList<String> uris = new ArrayList<>();
        ArrayList<String> paths = new ArrayList<>();
        PersistableBundle bundle = new PersistableBundle();
        reader.beginObject();
        while (true) {
            type = type2;
            nickName = nickName2;
            deviceType = deviceType2;
            deviceName = deviceName2;
            if (!reader.hasNext()) {
                break;
            }
            String name = reader.nextName();
            if (name.equals("deviceid")) {
                deviceId = reader.nextString();
                type2 = type;
                nickName2 = nickName;
                deviceType2 = deviceType;
                deviceName2 = deviceName;
            } else if (name.equals("devicename")) {
                deviceName2 = reader.nextString();
                type2 = type;
                nickName2 = nickName;
                deviceType2 = deviceType;
            } else if (name.equals("devicetype")) {
                deviceType2 = reader.nextInt();
                type2 = type;
                nickName2 = nickName;
                deviceName2 = deviceName;
            } else if (name.equals("nickname")) {
                nickName2 = reader.nextString();
                type2 = type;
                deviceType2 = deviceType;
                deviceName2 = deviceName;
            } else if (name.equals("type")) {
                type2 = reader.nextInt();
                nickName2 = nickName;
                deviceType2 = deviceType;
                deviceName2 = deviceName;
            } else if (name.equals(JSON_LABLE)) {
                lable = reader.nextString();
                type2 = type;
                nickName2 = nickName;
                deviceType2 = deviceType;
                deviceName2 = deviceName;
            } else {
                if (name.equals("mimetypes") && reader.peek() != JsonToken.NULL) {
                    readMimeTypes(reader, mimeTypes);
                } else if (name.equals(JSON_ITEMS) && reader.peek() != JsonToken.NULL) {
                    readItems(reader, items, uris, paths);
                } else if (name.equals("timestamp")) {
                    timeStamp = reader.nextLong();
                    type2 = type;
                    nickName2 = nickName;
                    deviceType2 = deviceType;
                    deviceName2 = deviceName;
                } else if (name.equals("flag")) {
                    reader.nextString();
                } else if (name.equals("extrabundle") && reader.peek() != JsonToken.NULL) {
                    readPersistableBundle(reader, bundle);
                } else {
                    reader.skipValue();
                }
                type2 = type;
                nickName2 = nickName;
                deviceType2 = deviceType;
                deviceName2 = deviceName;
            }
        }
        reader.endObject();
        String[] rawMimeTypes = new String[mimeTypes.size()];
        mimeTypes.toArray(rawMimeTypes);
        ClipDescription description = new ClipDescription(lable, rawMimeTypes);
        description.setTimestamp(timeStamp);
        bundle.putString("deviceid", deviceId);
        bundle.putString("devicename", deviceName);
        bundle.putInt("devicetype", deviceType);
        if (localDevice != null) {
            bundle.putInt("localdevicetype", localDevice.getDeviceType());
        }
        bundle.putString("nickname", nickName);
        bundle.putInt("clipboard_remote", 1);
        bundle.putInt("type", type);
        bundle.putInt("data_from", dataFrom);
        String[] uriArray = new String[uris.size()];
        uris.toArray(uriArray);
        String[] pathArray = new String[paths.size()];
        paths.toArray(pathArray);
        bundle.putStringArray("uri", uriArray);
        bundle.putStringArray("path", pathArray);
        description.setExtras(bundle);
        ClipData clipData = new ClipData(description, items);
        if (VivoSupClipConstans.DEBUG) {
            StringBuilder b = new StringBuilder(128);
            clipData.toShortString(b, false);
            VLog.d(TAG, "read clipData timeStamp: " + timeStamp + " clipData:" + b.toString());
            StringBuilder b2 = new StringBuilder(128);
            description.toShortString(b2, false);
            VLog.d(TAG, "read clipData ClipDescription:" + b2.toString());
        }
        return clipData;
    }

    private static void readMimeTypes(JsonReader reader, ArrayList<String> mimeTypes) throws IOException {
        reader.beginArray();
        while (reader.hasNext()) {
            mimeTypes.add(reader.nextString());
        }
        reader.endArray();
    }

    private static void readItems(JsonReader reader, ArrayList<ClipData.Item> items, ArrayList<String> uris, ArrayList<String> paths) throws IOException {
        reader.beginArray();
        while (reader.hasNext()) {
            items.add(readItem(reader, uris, paths));
        }
        reader.endArray();
    }

    private static ClipData.Item readItem(JsonReader reader, ArrayList<String> uris, ArrayList<String> paths) throws IOException {
        String text = null;
        String htmlText = null;
        String uri = null;
        reader.beginObject();
        while (reader.hasNext()) {
            String name = reader.nextName();
            if (name.equals("text") && reader.peek() != JsonToken.NULL) {
                text = reader.nextString();
            } else if (name.equals("htmltext") && reader.peek() != JsonToken.NULL) {
                htmlText = reader.nextString();
            } else if (name.equals("uri") && reader.peek() != JsonToken.NULL) {
                uri = reader.nextString();
                uris.add(uri);
            } else if (name.equals("path") && reader.peek() != JsonToken.NULL) {
                String path = reader.nextString();
                paths.add(path);
            } else {
                reader.skipValue();
            }
        }
        reader.endObject();
        if (!TextUtils.isEmpty(htmlText)) {
            return new ClipData.Item(text, htmlText);
        }
        if (!TextUtils.isEmpty(text)) {
            return new ClipData.Item(text);
        }
        if (!TextUtils.isEmpty(uri)) {
            return new ClipData.Item(Uri.parse(uri));
        }
        return new ClipData.Item("");
    }

    private static void readPersistableBundle(JsonReader reader, PersistableBundle bundle) throws IOException {
        reader.beginObject();
        while (reader.hasNext()) {
            String name = reader.nextName();
            String value = reader.nextString();
            bundle.putString(name, value);
        }
        reader.endObject();
    }

    public static String writeClipDataJson(Context context, DeviceInfo device, VivoSupClipData clipData) throws IOException {
        String data = null;
        if (clipData != null && device != null) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            JsonWriter writer = new JsonWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8));
            writer.setIndent("  ");
            writeClipData(context, writer, device, clipData);
            writer.close();
            data = out.toString();
        }
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "writeJson data:" + data);
        }
        return data;
    }

    private static void writeClipData(Context context, JsonWriter writer, DeviceInfo device, VivoSupClipData supClipData) throws IOException {
        ClipData clipData = supClipData.ganerateRemoteStyleClipData();
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "writeClipData clipData:" + clipData.toString());
        }
        ClipDescription description = clipData.getDescription();
        writer.beginObject();
        writer.name(JSON_CALLIMG_APK).value("android:clip");
        writer.name("deviceid").value(device.getDeviceId());
        writer.name("devicename").value(device.getDeviceName());
        writer.name("devicetype").value(device.getDeviceType());
        writer.name("nickname").value(device.getDeviceName());
        writer.name("type").value(supClipData.getType());
        CharSequence label = description.getLabel();
        if (label != null) {
            writer.name(JSON_LABLE).value(description.getLabel().toString());
        } else {
            writer.name(JSON_LABLE).value("");
        }
        writeMimetypes(writer, description);
        writeItems(context, writer, clipData, description.getExtras());
        writer.name("timestamp").value(description.getTimestamp());
        writer.name("flag").value("");
        writePersistBundle(writer, description.getExtras());
        writer.name("extraflag").value("");
        writer.name("extratext1").value("");
        writer.name("extratext2").value("");
        writer.name(JSON_EXTRATEXT3).value("");
        writer.name(JSON_EXTRATEXT4).value("");
        writer.endObject();
    }

    private static void writeMimetypes(JsonWriter writer, ClipDescription description) throws IOException {
        writer.name("mimetypes");
        if (description.getMimeTypeCount() > 0) {
            writer.beginArray();
            for (int i = 0; i < description.getMimeTypeCount(); i++) {
                writer.value(description.getMimeType(i));
            }
            writer.endArray();
            return;
        }
        writer.nullValue();
    }

    private static void writeItems(Context context, JsonWriter writer, ClipData clipData, PersistableBundle bundle) throws IOException {
        writer.name(JSON_ITEMS);
        if (clipData.getItemCount() > 0) {
            writer.beginArray();
            for (int i = 0; i < clipData.getItemCount(); i++) {
                writeItem(context, writer, clipData.getItemAt(i), bundle);
            }
            writer.endArray();
            return;
        }
        writer.nullValue();
    }

    private static void writeItem(Context context, JsonWriter writer, ClipData.Item item, PersistableBundle bundle) throws IOException {
        writer.beginObject();
        CharSequence text = item.getText();
        String htmlText = item.getHtmlText();
        Uri uri = item.getUri();
        if (text != null) {
            writer.name("text").value(text.toString());
        } else {
            writer.name("text").nullValue();
        }
        if (htmlText != null) {
            writer.name("htmltext").value(htmlText);
        } else {
            writer.name("htmltext").nullValue();
        }
        String extension = bundle != null ? bundle.getString(JSON_FILE_EXTENSION, "") : "";
        if (uri != null) {
            writer.name("uri").value(uri.toString());
            String path = VivoFileHelper.getPathFromUri(context, uri);
            if (path != null && path.startsWith("/storage")) {
                writer.name("path").value(path);
            } else {
                String name = VivoFileHelper.getNameFromUri(uri);
                if (name != null) {
                    if (!TextUtils.isEmpty(extension) && !name.contains(".")) {
                        name = name + "." + extension;
                    }
                    String dstPath = "/storage/emulated/0/.vivoclipboard/local/" + name;
                    writer.name("path").value(dstPath);
                    VivoFileHelper.copyFileByUri(context, uri, dstPath);
                } else {
                    writer.name("path").value("");
                }
            }
        } else {
            writer.name("uri").value("");
            writer.name("path").value("");
        }
        writer.endObject();
    }

    private static void writePersistBundle(JsonWriter writer, PersistableBundle bundle) throws IOException {
        writer.name("extrabundle");
        Set<String> keySet = null;
        if (bundle != null) {
            keySet = bundle.keySet();
        }
        if (keySet != null && keySet.size() > 0) {
            writer.beginObject();
            for (String key : keySet) {
                if (bundle.getString(key) != null) {
                    writer.name(key).value(bundle.getString(key));
                }
            }
            writer.endObject();
            return;
        }
        writer.nullValue();
    }
}
