package com.vivo.sensor.NetworkConfig;

import android.content.Context;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.config.FileCheck;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

/* loaded from: classes.dex */
public class FileUpdate {
    private static final String NETWORK_PATH = "/data/bbkcore/";
    private static final String SENSOR_PATH = "/data/SensorConfig/";
    private static final String TAG = "Network_FileUpdate";
    private static Context mContext;
    private static FileUpdate mInstance = null;
    private static ArrayList<String> mJsonList = new ArrayList<>();

    public static FileUpdate getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new FileUpdate(context);
        }
        return mInstance;
    }

    private FileUpdate(Context context) {
        mContext = context;
        getJsonList();
    }

    public static void getJsonList() {
        try {
            File directory = new File("/system/etc/SensorConfig/");
            for (String fileName : directory.list()) {
                SElog.i(TAG, "mJsonList.add( " + fileName + " )");
                mJsonList.add(fileName);
            }
        } catch (Exception e) {
            SElog.i(TAG, "findSensorFile Exception e = " + e);
        }
    }

    public static void startUpdateFile() {
        SElog.i(TAG, "startFileUpdate");
        findSensorFile();
    }

    public static void findSensorFile() {
        File directory = new File(NETWORK_PATH);
        try {
            for (String fileName : directory.list()) {
                if (fileName.startsWith("Sensor") || fileName.startsWith("underlight")) {
                    SElog.i(TAG, "findSensorFile : " + fileName + "");
                    copySensorFile(fileName);
                } else {
                    Iterator<String> it = mJsonList.iterator();
                    while (true) {
                        if (it.hasNext()) {
                            String name = it.next();
                            if (name.equals(fileName)) {
                                SElog.i(TAG, "findSensorFile : " + fileName + "");
                                copySensorFile(fileName);
                                break;
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            SElog.i(TAG, "findSensorFile Exception e = " + e);
        }
    }

    public static void copySensorFile(String fileName) throws IOException {
        try {
            if (!FileCheck.isFileValid(NETWORK_PATH + fileName)) {
                return;
            }
            File fromFile = new File(NETWORK_PATH + fileName);
            File toFile = new File(SENSOR_PATH + fileName);
            File dir = new File(SENSOR_PATH);
            if (!fromFile.exists()) {
                return;
            }
            if (!dir.exists()) {
                dir.mkdir();
            }
            if (!toFile.exists()) {
                toFile.createNewFile();
            }
            FileInputStream from = new FileInputStream(fromFile);
            FileOutputStream to = new FileOutputStream(toFile);
            byte[] bt = new byte[1048576];
            while (true) {
                int c = from.read(bt);
                if (c > 0) {
                    to.write(bt, 0, c);
                } else {
                    from.close();
                    to.close();
                    return;
                }
            }
        } catch (Exception e) {
            SElog.i(TAG, "copySensorFile Exception e = " + e);
        }
    }
}
