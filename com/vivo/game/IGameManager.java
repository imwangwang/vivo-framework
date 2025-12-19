package com.vivo.game;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import com.vivo.game.IGameManagerCallback;

/* loaded from: classes.dex */
public interface IGameManager extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.game.IGameManager";

    byte[] getDebugData(String str) throws RemoteException;

    int[] getDefaultDisplayInfo() throws RemoteException;

    String getGameLibPath() throws RemoteException;

    byte[] getMEMCConfig(String str) throws RemoteException;

    String getPackageName() throws RemoteException;

    String getResourceLabel(String str) throws RemoteException;

    String getResourceLabelSet(String str) throws RemoteException;

    int getShaderVersion() throws RemoteException;

    boolean isMEMCGlesWhitelistApp() throws RemoteException;

    boolean isMEMCVulkanWhitelistApp() throws RemoteException;

    boolean isTouchOptWhitelistApp() throws RemoteException;

    boolean isVAAGlesWhitelistApp() throws RemoteException;

    boolean isVAAVulkanWhitelistApp() throws RemoteException;

    boolean isVSRPostProcessingWhitelistApp() throws RemoteException;

    boolean isVSRWhitelistApp() throws RemoteException;

    void notifyScreenRecordStatus(boolean z, boolean z2) throws RemoteException;

    byte[] queryHighLevelMipmapBinaryData(String str, int i, int i2) throws RemoteException;

    long queryHighLevelMipmapBinaryDataSize(String str) throws RemoteException;

    byte[] readShaderContent(String str) throws RemoteException;

    void registerCallback(IGameManagerCallback iGameManagerCallback) throws RemoteException;

    void reportMEMCBigData(String[] strArr, String[] strArr2) throws RemoteException;

    void reportMEMCResult(int i, String str) throws RemoteException;

    void reportRecognizeTargetFps(int i) throws RemoteException;

    void reportRegions(int[] iArr, float[] fArr) throws RemoteException;

    void reportResult(int i, String str, int i2) throws RemoteException;

    void setVSRThread(int i, boolean z) throws RemoteException;

    public static class Default implements IGameManager {
        @Override // com.vivo.game.IGameManager
        public byte[] readShaderContent(String shaderName) throws RemoteException {
            return null;
        }

        @Override // com.vivo.game.IGameManager
        public void reportResult(int code, String msg, int type) throws RemoteException {
        }

        @Override // com.vivo.game.IGameManager
        public boolean isVSRWhitelistApp() throws RemoteException {
            return false;
        }

        @Override // com.vivo.game.IGameManager
        public String getPackageName() throws RemoteException {
            return null;
        }

        @Override // com.vivo.game.IGameManager
        public int getShaderVersion() throws RemoteException {
            return 0;
        }

        @Override // com.vivo.game.IGameManager
        public boolean isVSRPostProcessingWhitelistApp() throws RemoteException {
            return false;
        }

        @Override // com.vivo.game.IGameManager
        public void registerCallback(IGameManagerCallback callback) throws RemoteException {
        }

        @Override // com.vivo.game.IGameManager
        public int[] getDefaultDisplayInfo() throws RemoteException {
            return null;
        }

        @Override // com.vivo.game.IGameManager
        public void setVSRThread(int tid, boolean boost) throws RemoteException {
        }

        @Override // com.vivo.game.IGameManager
        public String getGameLibPath() throws RemoteException {
            return null;
        }

        @Override // com.vivo.game.IGameManager
        public String getResourceLabel(String labelName) throws RemoteException {
            return null;
        }

        @Override // com.vivo.game.IGameManager
        public boolean isTouchOptWhitelistApp() throws RemoteException {
            return false;
        }

        @Override // com.vivo.game.IGameManager
        public void reportRegions(int[] ids, float[] regions) throws RemoteException {
        }

        @Override // com.vivo.game.IGameManager
        public boolean isMEMCGlesWhitelistApp() throws RemoteException {
            return false;
        }

        @Override // com.vivo.game.IGameManager
        public boolean isMEMCVulkanWhitelistApp() throws RemoteException {
            return false;
        }

        @Override // com.vivo.game.IGameManager
        public void notifyScreenRecordStatus(boolean begin, boolean byShell) throws RemoteException {
        }

        @Override // com.vivo.game.IGameManager
        public void reportRecognizeTargetFps(int targetFps) throws RemoteException {
        }

        @Override // com.vivo.game.IGameManager
        public byte[] getMEMCConfig(String memcConfigName) throws RemoteException {
            return null;
        }

        @Override // com.vivo.game.IGameManager
        public String getResourceLabelSet(String labelSetName) throws RemoteException {
            return null;
        }

        @Override // com.vivo.game.IGameManager
        public byte[] getDebugData(String dataId) throws RemoteException {
            return null;
        }

        @Override // com.vivo.game.IGameManager
        public long queryHighLevelMipmapBinaryDataSize(String fileName) throws RemoteException {
            return 0L;
        }

        @Override // com.vivo.game.IGameManager
        public byte[] queryHighLevelMipmapBinaryData(String fileName, int offset, int length) throws RemoteException {
            return null;
        }

        @Override // com.vivo.game.IGameManager
        public void reportMEMCResult(int code, String msg) throws RemoteException {
        }

        @Override // com.vivo.game.IGameManager
        public boolean isVAAGlesWhitelistApp() throws RemoteException {
            return false;
        }

        @Override // com.vivo.game.IGameManager
        public boolean isVAAVulkanWhitelistApp() throws RemoteException {
            return false;
        }

        @Override // com.vivo.game.IGameManager
        public void reportMEMCBigData(String[] keys, String[] values) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IGameManager {
        static final int TRANSACTION_getDebugData = 20;
        static final int TRANSACTION_getDefaultDisplayInfo = 8;
        static final int TRANSACTION_getGameLibPath = 10;
        static final int TRANSACTION_getMEMCConfig = 18;
        static final int TRANSACTION_getPackageName = 4;
        static final int TRANSACTION_getResourceLabel = 11;
        static final int TRANSACTION_getResourceLabelSet = 19;
        static final int TRANSACTION_getShaderVersion = 5;
        static final int TRANSACTION_isMEMCGlesWhitelistApp = 14;
        static final int TRANSACTION_isMEMCVulkanWhitelistApp = 15;
        static final int TRANSACTION_isTouchOptWhitelistApp = 12;
        static final int TRANSACTION_isVAAGlesWhitelistApp = 24;
        static final int TRANSACTION_isVAAVulkanWhitelistApp = 25;
        static final int TRANSACTION_isVSRPostProcessingWhitelistApp = 6;
        static final int TRANSACTION_isVSRWhitelistApp = 3;
        static final int TRANSACTION_notifyScreenRecordStatus = 16;
        static final int TRANSACTION_queryHighLevelMipmapBinaryData = 22;
        static final int TRANSACTION_queryHighLevelMipmapBinaryDataSize = 21;
        static final int TRANSACTION_readShaderContent = 1;
        static final int TRANSACTION_registerCallback = 7;
        static final int TRANSACTION_reportMEMCBigData = 26;
        static final int TRANSACTION_reportMEMCResult = 23;
        static final int TRANSACTION_reportRecognizeTargetFps = 17;
        static final int TRANSACTION_reportRegions = 13;
        static final int TRANSACTION_reportResult = 2;
        static final int TRANSACTION_setVSRThread = 9;

        public Stub() {
            attachInterface(this, IGameManager.DESCRIPTOR);
        }

        public static IGameManager asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IGameManager.DESCRIPTOR);
            if (iin != null && (iin instanceof IGameManager)) {
                return (IGameManager) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code >= 1 && code <= 16777215) {
                data.enforceInterface(IGameManager.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IGameManager.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    String _arg0 = data.readString();
                    data.enforceNoDataAvail();
                    byte[] _result = readShaderContent(_arg0);
                    reply.writeNoException();
                    reply.writeByteArray(_result);
                    return true;
                case 2:
                    int _arg02 = data.readInt();
                    String _arg1 = data.readString();
                    int _arg2 = data.readInt();
                    data.enforceNoDataAvail();
                    reportResult(_arg02, _arg1, _arg2);
                    reply.writeNoException();
                    return true;
                case 3:
                    boolean _result2 = isVSRWhitelistApp();
                    reply.writeNoException();
                    reply.writeBoolean(_result2);
                    return true;
                case 4:
                    String _result3 = getPackageName();
                    reply.writeNoException();
                    reply.writeString(_result3);
                    return true;
                case 5:
                    int _result4 = getShaderVersion();
                    reply.writeNoException();
                    reply.writeInt(_result4);
                    return true;
                case 6:
                    boolean _result5 = isVSRPostProcessingWhitelistApp();
                    reply.writeNoException();
                    reply.writeBoolean(_result5);
                    return true;
                case 7:
                    IGameManagerCallback _arg03 = IGameManagerCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    registerCallback(_arg03);
                    reply.writeNoException();
                    return true;
                case 8:
                    int[] _result6 = getDefaultDisplayInfo();
                    reply.writeNoException();
                    reply.writeIntArray(_result6);
                    return true;
                case 9:
                    int _arg04 = data.readInt();
                    boolean _arg12 = data.readBoolean();
                    data.enforceNoDataAvail();
                    setVSRThread(_arg04, _arg12);
                    reply.writeNoException();
                    return true;
                case 10:
                    String _result7 = getGameLibPath();
                    reply.writeNoException();
                    reply.writeString(_result7);
                    return true;
                case 11:
                    String _arg05 = data.readString();
                    data.enforceNoDataAvail();
                    String _result8 = getResourceLabel(_arg05);
                    reply.writeNoException();
                    reply.writeString(_result8);
                    return true;
                case 12:
                    boolean _result9 = isTouchOptWhitelistApp();
                    reply.writeNoException();
                    reply.writeBoolean(_result9);
                    return true;
                case 13:
                    int[] _arg06 = data.createIntArray();
                    float[] _arg13 = data.createFloatArray();
                    data.enforceNoDataAvail();
                    reportRegions(_arg06, _arg13);
                    reply.writeNoException();
                    return true;
                case 14:
                    boolean _result10 = isMEMCGlesWhitelistApp();
                    reply.writeNoException();
                    reply.writeBoolean(_result10);
                    return true;
                case 15:
                    boolean _result11 = isMEMCVulkanWhitelistApp();
                    reply.writeNoException();
                    reply.writeBoolean(_result11);
                    return true;
                case 16:
                    boolean _arg07 = data.readBoolean();
                    boolean _arg14 = data.readBoolean();
                    data.enforceNoDataAvail();
                    notifyScreenRecordStatus(_arg07, _arg14);
                    reply.writeNoException();
                    return true;
                case 17:
                    int _arg08 = data.readInt();
                    data.enforceNoDataAvail();
                    reportRecognizeTargetFps(_arg08);
                    reply.writeNoException();
                    return true;
                case 18:
                    String _arg09 = data.readString();
                    data.enforceNoDataAvail();
                    byte[] _result12 = getMEMCConfig(_arg09);
                    reply.writeNoException();
                    reply.writeByteArray(_result12);
                    return true;
                case 19:
                    String _arg010 = data.readString();
                    data.enforceNoDataAvail();
                    String _result13 = getResourceLabelSet(_arg010);
                    reply.writeNoException();
                    reply.writeString(_result13);
                    return true;
                case 20:
                    String _arg011 = data.readString();
                    data.enforceNoDataAvail();
                    byte[] _result14 = getDebugData(_arg011);
                    reply.writeNoException();
                    reply.writeByteArray(_result14);
                    return true;
                case 21:
                    String _arg012 = data.readString();
                    data.enforceNoDataAvail();
                    long _result15 = queryHighLevelMipmapBinaryDataSize(_arg012);
                    reply.writeNoException();
                    reply.writeLong(_result15);
                    return true;
                case 22:
                    String _arg013 = data.readString();
                    int _arg15 = data.readInt();
                    int _arg22 = data.readInt();
                    data.enforceNoDataAvail();
                    byte[] _result16 = queryHighLevelMipmapBinaryData(_arg013, _arg15, _arg22);
                    reply.writeNoException();
                    reply.writeByteArray(_result16);
                    return true;
                case 23:
                    int _arg014 = data.readInt();
                    String _arg16 = data.readString();
                    data.enforceNoDataAvail();
                    reportMEMCResult(_arg014, _arg16);
                    reply.writeNoException();
                    return true;
                case 24:
                    boolean _result17 = isVAAGlesWhitelistApp();
                    reply.writeNoException();
                    reply.writeBoolean(_result17);
                    return true;
                case 25:
                    boolean _result18 = isVAAVulkanWhitelistApp();
                    reply.writeNoException();
                    reply.writeBoolean(_result18);
                    return true;
                case 26:
                    String[] _arg015 = data.createStringArray();
                    String[] _arg17 = data.createStringArray();
                    data.enforceNoDataAvail();
                    reportMEMCBigData(_arg015, _arg17);
                    reply.writeNoException();
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IGameManager {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IGameManager.DESCRIPTOR;
            }

            @Override // com.vivo.game.IGameManager
            public byte[] readShaderContent(String shaderName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    _data.writeString(shaderName);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    byte[] _result = _reply.createByteArray();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public void reportResult(int code, String msg, int type) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    _data.writeInt(code);
                    _data.writeString(msg);
                    _data.writeInt(type);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public boolean isVSRWhitelistApp() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public String getPackageName() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public int getShaderVersion() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public boolean isVSRPostProcessingWhitelistApp() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public void registerCallback(IGameManagerCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public int[] getDefaultDisplayInfo() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                    int[] _result = _reply.createIntArray();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public void setVSRThread(int tid, boolean boost) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    _data.writeInt(tid);
                    _data.writeBoolean(boost);
                    this.mRemote.transact(9, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public String getGameLibPath() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    this.mRemote.transact(10, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public String getResourceLabel(String labelName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    _data.writeString(labelName);
                    this.mRemote.transact(11, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public boolean isTouchOptWhitelistApp() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    this.mRemote.transact(12, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public void reportRegions(int[] ids, float[] regions) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    _data.writeIntArray(ids);
                    _data.writeFloatArray(regions);
                    this.mRemote.transact(13, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public boolean isMEMCGlesWhitelistApp() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    this.mRemote.transact(14, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public boolean isMEMCVulkanWhitelistApp() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    this.mRemote.transact(15, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public void notifyScreenRecordStatus(boolean begin, boolean byShell) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    _data.writeBoolean(begin);
                    _data.writeBoolean(byShell);
                    this.mRemote.transact(16, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public void reportRecognizeTargetFps(int targetFps) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    _data.writeInt(targetFps);
                    this.mRemote.transact(17, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public byte[] getMEMCConfig(String memcConfigName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    _data.writeString(memcConfigName);
                    this.mRemote.transact(18, _data, _reply, 0);
                    _reply.readException();
                    byte[] _result = _reply.createByteArray();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public String getResourceLabelSet(String labelSetName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    _data.writeString(labelSetName);
                    this.mRemote.transact(19, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public byte[] getDebugData(String dataId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    _data.writeString(dataId);
                    this.mRemote.transact(20, _data, _reply, 0);
                    _reply.readException();
                    byte[] _result = _reply.createByteArray();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public long queryHighLevelMipmapBinaryDataSize(String fileName) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    _data.writeString(fileName);
                    this.mRemote.transact(21, _data, _reply, 0);
                    _reply.readException();
                    long _result = _reply.readLong();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public byte[] queryHighLevelMipmapBinaryData(String fileName, int offset, int length) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    _data.writeString(fileName);
                    _data.writeInt(offset);
                    _data.writeInt(length);
                    this.mRemote.transact(22, _data, _reply, 0);
                    _reply.readException();
                    byte[] _result = _reply.createByteArray();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public void reportMEMCResult(int code, String msg) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    _data.writeInt(code);
                    _data.writeString(msg);
                    this.mRemote.transact(23, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public boolean isVAAGlesWhitelistApp() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    this.mRemote.transact(24, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public boolean isVAAVulkanWhitelistApp() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    this.mRemote.transact(25, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.game.IGameManager
            public void reportMEMCBigData(String[] keys, String[] values) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IGameManager.DESCRIPTOR);
                    _data.writeStringArray(keys);
                    _data.writeStringArray(values);
                    this.mRemote.transact(26, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
