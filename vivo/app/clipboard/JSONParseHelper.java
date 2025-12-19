package vivo.app.clipboard;

import android.util.AtomicFile;
import android.widget.IVigourTierConfig;
import com.vivo.common.utils.VLog;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStreamWriter;
import org.json.JSONObject;

/* loaded from: classes.dex */
public abstract class JSONParseHelper<T> {
    private static final String TAG = "JSONParseHelper";
    private boolean isVosClipboard = IVigourTierConfig.CLIPBOARD_VOS_2_1;

    protected abstract JSONObject generateJSON(T t, int i);

    protected abstract T parseJSON(String str);

    protected File createFile(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                VLog.e(TAG, "Failed to create file " + filePath);
                return null;
            }
        }
        if (!file.isFile()) {
            VLog.e(TAG, "Not a file");
            return null;
        }
        return file;
    }

    protected void writeJSONtoFile(String filepath, T write, int version) throws IOException {
        File file = createFile(filepath);
        JSONObject jsonObject = generateJSON(write, version);
        if (jsonObject == null || file == null) {
            return;
        }
        try {
            AtomicFile destination = new AtomicFile(file);
            FileOutputStream out = destination.startWrite();
            OutputStreamWriter outWriter = new OutputStreamWriter(out);
            BufferedWriter writer = new BufferedWriter(outWriter);
            String json = jsonObject.toString();
            VLog.v(TAG, "before write");
            try {
                try {
                    if (this.isVosClipboard) {
                        String encrypted = AESUtilesKeyStore.encrypt(json);
                        VLog.d(TAG, "encrypted:");
                        if (encrypted == null) {
                            VLog.d(TAG, "encrypted:failed");
                            encrypted = "";
                        }
                        writer.write(encrypted, 0, encrypted.length());
                    } else {
                        writer.write(json, 0, json.length());
                    }
                } catch (IOException e) {
                    destination.failWrite(out);
                    VLog.e(TAG, "Failed to write history clipdata to file: " + file);
                    try {
                        writer.close();
                        outWriter.close();
                    } catch (Exception e2) {
                        VLog.e(TAG, "Failed to close BufferedWriter");
                        destination.finishWrite(out);
                    }
                }
                try {
                    writer.close();
                    outWriter.close();
                } catch (Exception e3) {
                    VLog.e(TAG, "Failed to close BufferedWriter");
                    destination.finishWrite(out);
                }
                destination.finishWrite(out);
            } finally {
            }
        } catch (Exception e4) {
            VLog.e(TAG, "Failed to open history clipdata to file: " + file);
        }
    }

    protected T readJSONfromFile(String filepath) throws IOException {
        File file = createFile(filepath);
        T t = null;
        if (file == null || !checkReadCondition(file)) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        try {
            BufferedReader reader = new BufferedReader(new FileReader(file));
            while (true) {
                try {
                    try {
                        String line = reader.readLine();
                        if (line == null) {
                            break;
                        }
                        builder.append(line);
                    } catch (Throwable th) {
                        try {
                            reader.close();
                            return null;
                        } catch (IOException e) {
                            VLog.e(TAG, "Failed to close BufferedReader");
                            return null;
                        }
                    }
                } catch (IOException e2) {
                    VLog.e(TAG, "Failed to read history clipdata to file: " + file);
                    try {
                        reader.close();
                        return null;
                    } catch (IOException e3) {
                        VLog.e(TAG, "Failed to close BufferedReader");
                        return null;
                    }
                }
            }
            if (this.isVosClipboard) {
                String src = builder.toString();
                if (src.length() > 0) {
                    String src2 = AESUtilesKeyStore.decrypt(src);
                    if (src2 == null) {
                        src2 = "{\"historyclipdatas\":[]}";
                    }
                    VLog.d(TAG, "decrypted:");
                    t = parseJSON(src2);
                }
            } else {
                t = parseJSON(builder.toString());
            }
            try {
                reader.close();
                return t;
            } catch (IOException e4) {
                VLog.e(TAG, "Failed to close BufferedReader");
                return t;
            }
        } catch (Exception e5) {
            VLog.e(TAG, "Failed to open history clipdata to file: " + file);
            return t;
        }
    }

    protected static boolean checkReadCondition(File file) {
        if (!file.exists()) {
            VLog.e(TAG, file + " not exists, ignore...");
            return false;
        }
        if (!file.isFile()) {
            VLog.e(TAG, file + "is not file, please ensure your path");
            return false;
        }
        if (!file.canRead()) {
            VLog.e(TAG, file + " can't be read, please ensure your permission, ignore...");
            return false;
        }
        return true;
    }
}
