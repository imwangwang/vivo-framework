package com.vivo.smartmultiwindow;

import android.content.ComponentName;
import android.graphics.Rect;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IVivoSmartMultiWindow extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.smartmultiwindow.IVivoSmartMultiWindow";

    void directStartToFreeFormStack(ComponentName componentName, int i) throws RemoteException;

    void dismissFreeformDragResizeGuide() throws RemoteException;

    void dismissFreeformFullscreenGuide() throws RemoteException;

    void dismissFreeformMinimizeGuide() throws RemoteException;

    void dismissMiniFreeformGuide() throws RemoteException;

    boolean isSupportVivoFreeform(String str) throws RemoteException;

    void notifyMiniFreeformEnterDeleteArea(int i, int i2, int i3, int i4) throws RemoteException;

    void notifyShowCompatibilityToast(int i, String str) throws RemoteException;

    void showFreeformDragResizeGuide(int i, boolean z) throws RemoteException;

    void showFreeformFullscreenGuide() throws RemoteException;

    void showFreeformMinimizeGuide(Rect rect) throws RemoteException;

    void showHighPowerConsumptionTip(String str) throws RemoteException;

    void showLimitGameFreeformTip() throws RemoteException;

    void showMiniFreeformGuideIfNeed(Rect rect) throws RemoteException;

    public static class Default implements IVivoSmartMultiWindow {
        @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
        public void directStartToFreeFormStack(ComponentName component, int mirrorType) throws RemoteException {
        }

        @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
        public void showFreeformFullscreenGuide() throws RemoteException {
        }

        @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
        public void dismissFreeformFullscreenGuide() throws RemoteException {
        }

        @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
        public void showFreeformMinimizeGuide(Rect rect) throws RemoteException {
        }

        @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
        public void dismissFreeformMinimizeGuide() throws RemoteException {
        }

        @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
        public void dismissFreeformDragResizeGuide() throws RemoteException {
        }

        @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
        public void showFreeformDragResizeGuide(int taskId, boolean playAnim) throws RemoteException {
        }

        @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
        public boolean isSupportVivoFreeform(String pkg) throws RemoteException {
            return false;
        }

        @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
        public void notifyMiniFreeformEnterDeleteArea(int status, int showGuideCount, int touchState, int windowType) throws RemoteException {
        }

        @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
        public void showMiniFreeformGuideIfNeed(Rect rect) throws RemoteException {
        }

        @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
        public void notifyShowCompatibilityToast(int showToast, String pkg) throws RemoteException {
        }

        @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
        public void showHighPowerConsumptionTip(String pkg) throws RemoteException {
        }

        @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
        public void dismissMiniFreeformGuide() throws RemoteException {
        }

        @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
        public void showLimitGameFreeformTip() throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IVivoSmartMultiWindow {
        static final int TRANSACTION_directStartToFreeFormStack = 1;
        static final int TRANSACTION_dismissFreeformDragResizeGuide = 6;
        static final int TRANSACTION_dismissFreeformFullscreenGuide = 3;
        static final int TRANSACTION_dismissFreeformMinimizeGuide = 5;
        static final int TRANSACTION_dismissMiniFreeformGuide = 13;
        static final int TRANSACTION_isSupportVivoFreeform = 8;
        static final int TRANSACTION_notifyMiniFreeformEnterDeleteArea = 9;
        static final int TRANSACTION_notifyShowCompatibilityToast = 11;
        static final int TRANSACTION_showFreeformDragResizeGuide = 7;
        static final int TRANSACTION_showFreeformFullscreenGuide = 2;
        static final int TRANSACTION_showFreeformMinimizeGuide = 4;
        static final int TRANSACTION_showHighPowerConsumptionTip = 12;
        static final int TRANSACTION_showLimitGameFreeformTip = 14;
        static final int TRANSACTION_showMiniFreeformGuideIfNeed = 10;

        public Stub() {
            attachInterface(this, IVivoSmartMultiWindow.DESCRIPTOR);
        }

        public static IVivoSmartMultiWindow asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IVivoSmartMultiWindow.DESCRIPTOR);
            if (iin != null && (iin instanceof IVivoSmartMultiWindow)) {
                return (IVivoSmartMultiWindow) iin;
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
                data.enforceInterface(IVivoSmartMultiWindow.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IVivoSmartMultiWindow.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    ComponentName _arg0 = (ComponentName) data.readTypedObject(ComponentName.CREATOR);
                    int _arg1 = data.readInt();
                    data.enforceNoDataAvail();
                    directStartToFreeFormStack(_arg0, _arg1);
                    reply.writeNoException();
                    return true;
                case 2:
                    showFreeformFullscreenGuide();
                    return true;
                case 3:
                    dismissFreeformFullscreenGuide();
                    return true;
                case 4:
                    Rect _arg02 = (Rect) data.readTypedObject(Rect.CREATOR);
                    data.enforceNoDataAvail();
                    showFreeformMinimizeGuide(_arg02);
                    return true;
                case 5:
                    dismissFreeformMinimizeGuide();
                    return true;
                case 6:
                    dismissFreeformDragResizeGuide();
                    return true;
                case 7:
                    int _arg03 = data.readInt();
                    boolean _arg12 = data.readBoolean();
                    data.enforceNoDataAvail();
                    showFreeformDragResizeGuide(_arg03, _arg12);
                    return true;
                case 8:
                    String _arg04 = data.readString();
                    data.enforceNoDataAvail();
                    boolean _result = isSupportVivoFreeform(_arg04);
                    reply.writeNoException();
                    reply.writeBoolean(_result);
                    return true;
                case 9:
                    int _arg05 = data.readInt();
                    int _arg13 = data.readInt();
                    int _arg2 = data.readInt();
                    int _arg3 = data.readInt();
                    data.enforceNoDataAvail();
                    notifyMiniFreeformEnterDeleteArea(_arg05, _arg13, _arg2, _arg3);
                    return true;
                case 10:
                    Rect _arg06 = (Rect) data.readTypedObject(Rect.CREATOR);
                    data.enforceNoDataAvail();
                    showMiniFreeformGuideIfNeed(_arg06);
                    return true;
                case 11:
                    int _arg07 = data.readInt();
                    String _arg14 = data.readString();
                    data.enforceNoDataAvail();
                    notifyShowCompatibilityToast(_arg07, _arg14);
                    return true;
                case 12:
                    String _arg08 = data.readString();
                    data.enforceNoDataAvail();
                    showHighPowerConsumptionTip(_arg08);
                    return true;
                case 13:
                    dismissMiniFreeformGuide();
                    return true;
                case 14:
                    showLimitGameFreeformTip();
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVivoSmartMultiWindow {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IVivoSmartMultiWindow.DESCRIPTOR;
            }

            @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
            public void directStartToFreeFormStack(ComponentName component, int mirrorType) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoSmartMultiWindow.DESCRIPTOR);
                    _data.writeTypedObject(component, 0);
                    _data.writeInt(mirrorType);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
            public void showFreeformFullscreenGuide() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSmartMultiWindow.DESCRIPTOR);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
            public void dismissFreeformFullscreenGuide() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSmartMultiWindow.DESCRIPTOR);
                    this.mRemote.transact(3, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
            public void showFreeformMinimizeGuide(Rect rect) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSmartMultiWindow.DESCRIPTOR);
                    _data.writeTypedObject(rect, 0);
                    this.mRemote.transact(4, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
            public void dismissFreeformMinimizeGuide() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSmartMultiWindow.DESCRIPTOR);
                    this.mRemote.transact(5, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
            public void dismissFreeformDragResizeGuide() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSmartMultiWindow.DESCRIPTOR);
                    this.mRemote.transact(6, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
            public void showFreeformDragResizeGuide(int taskId, boolean playAnim) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSmartMultiWindow.DESCRIPTOR);
                    _data.writeInt(taskId);
                    _data.writeBoolean(playAnim);
                    this.mRemote.transact(7, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
            public boolean isSupportVivoFreeform(String pkg) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IVivoSmartMultiWindow.DESCRIPTOR);
                    _data.writeString(pkg);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
            public void notifyMiniFreeformEnterDeleteArea(int status, int showGuideCount, int touchState, int windowType) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSmartMultiWindow.DESCRIPTOR);
                    _data.writeInt(status);
                    _data.writeInt(showGuideCount);
                    _data.writeInt(touchState);
                    _data.writeInt(windowType);
                    this.mRemote.transact(9, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
            public void showMiniFreeformGuideIfNeed(Rect rect) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSmartMultiWindow.DESCRIPTOR);
                    _data.writeTypedObject(rect, 0);
                    this.mRemote.transact(10, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
            public void notifyShowCompatibilityToast(int showToast, String pkg) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSmartMultiWindow.DESCRIPTOR);
                    _data.writeInt(showToast);
                    _data.writeString(pkg);
                    this.mRemote.transact(11, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
            public void showHighPowerConsumptionTip(String pkg) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSmartMultiWindow.DESCRIPTOR);
                    _data.writeString(pkg);
                    this.mRemote.transact(12, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
            public void dismissMiniFreeformGuide() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSmartMultiWindow.DESCRIPTOR);
                    this.mRemote.transact(13, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.smartmultiwindow.IVivoSmartMultiWindow
            public void showLimitGameFreeformTip() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IVivoSmartMultiWindow.DESCRIPTOR);
                    this.mRemote.transact(14, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
