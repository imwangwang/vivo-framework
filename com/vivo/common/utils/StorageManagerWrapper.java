package com.vivo.common.utils;

import android.os.StatFs;
import java.lang.reflect.Method;

/* loaded from: classes.dex */
public class StorageManagerWrapper {
    private static final String TAG = "StorageManagerWrapper";
    private static StorageManagerWrapper sInstance;
    private boolean isSupportTF;
    private String[] mPathList;
    private Object mTarget;
    private Method sMethodgetVolumePaths;
    private Method sMethodgetVolumeState;
    private String mInternalStoragePath = "/storage/sdcard0";
    private String mExternalStoragePath = "/storage/sdcard0/external_sd";

    public enum StorageType {
        InternalStorage,
        ExternalStorage,
        UsbStorage
    }

    public static StorageManagerWrapper getInstance(Object o) {
        if (sInstance == null) {
            sInstance = new StorageManagerWrapper(o);
        }
        return sInstance;
    }

    private StorageManagerWrapper(Object o) {
        this.isSupportTF = false;
        Class<?> cls = o.getClass();
        try {
            this.mTarget = o;
            this.sMethodgetVolumePaths = cls.getDeclaredMethod("getVolumePaths", new Class[0]);
            this.sMethodgetVolumeState = cls.getDeclaredMethod("getVolumeState", String.class);
            this.mPathList = getVolumePaths();
            for (String path : this.mPathList) {
                if (getStorageType(path) == StorageType.ExternalStorage) {
                    this.isSupportTF = true;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public boolean isSupportTF() {
        return this.isSupportTF;
    }

    public String[] getVolumePaths() {
        try {
            return (String[]) this.sMethodgetVolumePaths.invoke(this.mTarget, new Object[0]);
        } catch (Exception e) {
            return new String[0];
        }
    }

    public String getVolumeState(String path) {
        try {
            return (String) this.sMethodgetVolumeState.invoke(this.mTarget, path);
        } catch (Exception e) {
            return "removed";
        }
    }

    public StorageType getStorageType(String path) {
        if (path.contains("/external_sd") || path.contains("/sdcard1")) {
            return StorageType.ExternalStorage;
        }
        if (path.contains("/sdcard0") || path.contains("/sdcard")) {
            return StorageType.InternalStorage;
        }
        if (path.contains("/otg")) {
            return StorageType.UsbStorage;
        }
        return StorageType.InternalStorage;
    }

    public String getInternalStoragePath() {
        initStoragePath();
        return this.mInternalStoragePath;
    }

    public String getInternalStorageState() {
        initStoragePath();
        return getVolumeState(this.mInternalStoragePath);
    }

    public String getExternalSdPath() {
        initStoragePath();
        return this.mExternalStoragePath;
    }

    public String getExternalSdState() {
        initStoragePath();
        return getVolumeState(this.mExternalStoragePath);
    }

    private void initStoragePath() {
        try {
            String[] paths = getVolumePaths();
            for (String path : paths) {
                if (getStorageType(path) == StorageType.ExternalStorage) {
                    this.mExternalStoragePath = path;
                }
                if (getStorageType(path) == StorageType.InternalStorage) {
                    this.mInternalStoragePath = path;
                }
            }
        } catch (Exception e) {
        }
    }

    public long getAvailSize(StatFs fs) {
        long blockSize = fs.getBlockSize();
        long availBlocks = fs.getAvailableBlocks();
        long availabeSize = (long) (((blockSize * availBlocks) / 1024.0f) / 1024.0f);
        return availabeSize;
    }
}
