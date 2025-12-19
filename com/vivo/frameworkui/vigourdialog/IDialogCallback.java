package com.vivo.frameworkui.vigourdialog;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import android.view.KeyEvent;
import android.view.WindowManager;

/* loaded from: classes.dex */
public interface IDialogCallback extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.frameworkui.vigourdialog.IDialogCallback";

    WindowManager.LayoutParams modifyWindowParams(WindowManager.LayoutParams layoutParams) throws RemoteException;

    void onCancel() throws RemoteException;

    void onCheckBoxCheckedChange(boolean z) throws RemoteException;

    void onDismiss() throws RemoteException;

    void onItemClicked(int i) throws RemoteException;

    boolean onKey(int i, KeyEvent keyEvent) throws RemoteException;

    void onMultiChoiceItemClicked(int i, boolean z) throws RemoteException;

    void onNegativeButtonClicked() throws RemoteException;

    void onNeutralButtonClicked() throws RemoteException;

    void onPositiveButtonClicked() throws RemoteException;

    void onResult(String str) throws RemoteException;

    void onShow() throws RemoteException;

    void onSingleChoiceItemClicked(int i) throws RemoteException;

    public static class Default implements IDialogCallback {
        @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onPositiveButtonClicked() throws RemoteException {
        }

        @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onNegativeButtonClicked() throws RemoteException {
        }

        @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onNeutralButtonClicked() throws RemoteException {
        }

        @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onCheckBoxCheckedChange(boolean isChecked) throws RemoteException {
        }

        @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onItemClicked(int pos) throws RemoteException {
        }

        @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onSingleChoiceItemClicked(int pos) throws RemoteException {
        }

        @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onMultiChoiceItemClicked(int pos, boolean isChecked) throws RemoteException {
        }

        @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onCancel() throws RemoteException {
        }

        @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onShow() throws RemoteException {
        }

        @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onDismiss() throws RemoteException {
        }

        @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
        public boolean onKey(int keyCode, KeyEvent event) throws RemoteException {
            return false;
        }

        @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
        public void onResult(String res) throws RemoteException {
        }

        @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
        public WindowManager.LayoutParams modifyWindowParams(WindowManager.LayoutParams attributes) throws RemoteException {
            return null;
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IDialogCallback {
        static final int TRANSACTION_modifyWindowParams = 13;
        static final int TRANSACTION_onCancel = 8;
        static final int TRANSACTION_onCheckBoxCheckedChange = 4;
        static final int TRANSACTION_onDismiss = 10;
        static final int TRANSACTION_onItemClicked = 5;
        static final int TRANSACTION_onKey = 11;
        static final int TRANSACTION_onMultiChoiceItemClicked = 7;
        static final int TRANSACTION_onNegativeButtonClicked = 2;
        static final int TRANSACTION_onNeutralButtonClicked = 3;
        static final int TRANSACTION_onPositiveButtonClicked = 1;
        static final int TRANSACTION_onResult = 12;
        static final int TRANSACTION_onShow = 9;
        static final int TRANSACTION_onSingleChoiceItemClicked = 6;

        public Stub() {
            attachInterface(this, IDialogCallback.DESCRIPTOR);
        }

        public static IDialogCallback asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IDialogCallback.DESCRIPTOR);
            if (iin != null && (iin instanceof IDialogCallback)) {
                return (IDialogCallback) iin;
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
                data.enforceInterface(IDialogCallback.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IDialogCallback.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    onPositiveButtonClicked();
                    reply.writeNoException();
                    return true;
                case 2:
                    onNegativeButtonClicked();
                    reply.writeNoException();
                    return true;
                case 3:
                    onNeutralButtonClicked();
                    reply.writeNoException();
                    return true;
                case 4:
                    boolean _arg0 = data.readBoolean();
                    data.enforceNoDataAvail();
                    onCheckBoxCheckedChange(_arg0);
                    reply.writeNoException();
                    return true;
                case 5:
                    int _arg02 = data.readInt();
                    data.enforceNoDataAvail();
                    onItemClicked(_arg02);
                    reply.writeNoException();
                    return true;
                case 6:
                    int _arg03 = data.readInt();
                    data.enforceNoDataAvail();
                    onSingleChoiceItemClicked(_arg03);
                    reply.writeNoException();
                    return true;
                case 7:
                    int _arg04 = data.readInt();
                    boolean _arg1 = data.readBoolean();
                    data.enforceNoDataAvail();
                    onMultiChoiceItemClicked(_arg04, _arg1);
                    reply.writeNoException();
                    return true;
                case 8:
                    onCancel();
                    reply.writeNoException();
                    return true;
                case 9:
                    onShow();
                    reply.writeNoException();
                    return true;
                case 10:
                    onDismiss();
                    reply.writeNoException();
                    return true;
                case 11:
                    int _arg05 = data.readInt();
                    KeyEvent _arg12 = (KeyEvent) data.readTypedObject(KeyEvent.CREATOR);
                    data.enforceNoDataAvail();
                    boolean _result = onKey(_arg05, _arg12);
                    reply.writeNoException();
                    reply.writeBoolean(_result);
                    return true;
                case 12:
                    String _arg06 = data.readString();
                    data.enforceNoDataAvail();
                    onResult(_arg06);
                    reply.writeNoException();
                    return true;
                case 13:
                    WindowManager.LayoutParams _arg07 = (WindowManager.LayoutParams) data.readTypedObject(WindowManager.LayoutParams.CREATOR);
                    data.enforceNoDataAvail();
                    WindowManager.LayoutParams _result2 = modifyWindowParams(_arg07);
                    reply.writeNoException();
                    reply.writeTypedObject(_result2, 1);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IDialogCallback {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IDialogCallback.DESCRIPTOR;
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
            public void onPositiveButtonClicked() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IDialogCallback.DESCRIPTOR);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
            public void onNegativeButtonClicked() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IDialogCallback.DESCRIPTOR);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
            public void onNeutralButtonClicked() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IDialogCallback.DESCRIPTOR);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
            public void onCheckBoxCheckedChange(boolean isChecked) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IDialogCallback.DESCRIPTOR);
                    _data.writeBoolean(isChecked);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
            public void onItemClicked(int pos) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IDialogCallback.DESCRIPTOR);
                    _data.writeInt(pos);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
            public void onSingleChoiceItemClicked(int pos) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IDialogCallback.DESCRIPTOR);
                    _data.writeInt(pos);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
            public void onMultiChoiceItemClicked(int pos, boolean isChecked) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IDialogCallback.DESCRIPTOR);
                    _data.writeInt(pos);
                    _data.writeBoolean(isChecked);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
            public void onCancel() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IDialogCallback.DESCRIPTOR);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
            public void onShow() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IDialogCallback.DESCRIPTOR);
                    this.mRemote.transact(9, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
            public void onDismiss() throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IDialogCallback.DESCRIPTOR);
                    this.mRemote.transact(10, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
            public boolean onKey(int keyCode, KeyEvent event) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IDialogCallback.DESCRIPTOR);
                    _data.writeInt(keyCode);
                    _data.writeTypedObject(event, 0);
                    this.mRemote.transact(11, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readBoolean();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
            public void onResult(String res) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IDialogCallback.DESCRIPTOR);
                    _data.writeString(res);
                    this.mRemote.transact(12, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogCallback
            public WindowManager.LayoutParams modifyWindowParams(WindowManager.LayoutParams attributes) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IDialogCallback.DESCRIPTOR);
                    _data.writeTypedObject(attributes, 0);
                    this.mRemote.transact(13, _data, _reply, 0);
                    _reply.readException();
                    WindowManager.LayoutParams _result = (WindowManager.LayoutParams) _reply.readTypedObject(WindowManager.LayoutParams.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
