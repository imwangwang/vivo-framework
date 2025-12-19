package com.vivo.frameworkui.vigourdialog;

import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import com.vivo.frameworkui.vigourdialog.IDialogCallback;

/* loaded from: classes.dex */
public interface IDialogService extends IInterface {
    public static final String DESCRIPTOR = "com.vivo.frameworkui.vigourdialog.IDialogService";

    void dismissDialog(String str) throws RemoteException;

    void hideDialog(String str) throws RemoteException;

    String showBasicDialog(int i, String str, String str2, String str3, String str4, IDialogCallback iDialogCallback) throws RemoteException;

    String showCheckBoxDialog(int i, String str, String str2, String str3, boolean z, String str4, String str5, IDialogCallback iDialogCallback) throws RemoteException;

    String showCustomDialog(DialogRequestParameters dialogRequestParameters, IDialogCallback iDialogCallback) throws RemoteException;

    String showMultiChoiceDialog(int i, String str, String[] strArr, boolean[] zArr, String str2, String str3, IDialogCallback iDialogCallback) throws RemoteException;

    String showProgressDialog(int i, String str, String str2, String str3, String str4, IDialogCallback iDialogCallback) throws RemoteException;

    String showSingleChoiceDialog(int i, String str, String[] strArr, int i2, String str2, String str3, IDialogCallback iDialogCallback) throws RemoteException;

    String showSpecificDialog(int i, Bundle bundle, IDialogCallback iDialogCallback) throws RemoteException;

    void updateDialogButton(String str, int i, String str2) throws RemoteException;

    public static class Default implements IDialogService {
        @Override // com.vivo.frameworkui.vigourdialog.IDialogService
        public String showBasicDialog(int themeType, String title, String message, String positiveButton, String negativeButton, IDialogCallback callback) throws RemoteException {
            return null;
        }

        @Override // com.vivo.frameworkui.vigourdialog.IDialogService
        public String showCheckBoxDialog(int themeType, String title, String message, String checkBoxMessage, boolean checkboxState, String positiveButton, String negativeButton, IDialogCallback callback) throws RemoteException {
            return null;
        }

        @Override // com.vivo.frameworkui.vigourdialog.IDialogService
        public String showSingleChoiceDialog(int themeType, String title, String[] items, int selectPos, String positiveButton, String negativeButton, IDialogCallback callback) throws RemoteException {
            return null;
        }

        @Override // com.vivo.frameworkui.vigourdialog.IDialogService
        public String showMultiChoiceDialog(int themeType, String title, String[] items, boolean[] selectState, String positiveButton, String negativeButton, IDialogCallback callback) throws RemoteException {
            return null;
        }

        @Override // com.vivo.frameworkui.vigourdialog.IDialogService
        public String showProgressDialog(int themeType, String title, String message, String positiveButton, String negativeButton, IDialogCallback callback) throws RemoteException {
            return null;
        }

        @Override // com.vivo.frameworkui.vigourdialog.IDialogService
        public String showCustomDialog(DialogRequestParameters dialogRequestParameters, IDialogCallback callback) throws RemoteException {
            return null;
        }

        @Override // com.vivo.frameworkui.vigourdialog.IDialogService
        public String showSpecificDialog(int dialogType, Bundle bundle, IDialogCallback callback) throws RemoteException {
            return null;
        }

        @Override // com.vivo.frameworkui.vigourdialog.IDialogService
        public void dismissDialog(String dialogId) throws RemoteException {
        }

        @Override // com.vivo.frameworkui.vigourdialog.IDialogService
        public void updateDialogButton(String dialogId, int buttonType, String buttonText) throws RemoteException {
        }

        @Override // com.vivo.frameworkui.vigourdialog.IDialogService
        public void hideDialog(String dialogId) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IDialogService {
        static final int TRANSACTION_dismissDialog = 8;
        static final int TRANSACTION_hideDialog = 10;
        static final int TRANSACTION_showBasicDialog = 1;
        static final int TRANSACTION_showCheckBoxDialog = 2;
        static final int TRANSACTION_showCustomDialog = 6;
        static final int TRANSACTION_showMultiChoiceDialog = 4;
        static final int TRANSACTION_showProgressDialog = 5;
        static final int TRANSACTION_showSingleChoiceDialog = 3;
        static final int TRANSACTION_showSpecificDialog = 7;
        static final int TRANSACTION_updateDialogButton = 9;

        public Stub() {
            attachInterface(this, IDialogService.DESCRIPTOR);
        }

        public static IDialogService asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IDialogService.DESCRIPTOR);
            if (iin != null && (iin instanceof IDialogService)) {
                return (IDialogService) iin;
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
                data.enforceInterface(IDialogService.DESCRIPTOR);
            }
            if (code == 1598968902) {
                reply.writeString(IDialogService.DESCRIPTOR);
                return true;
            }
            switch (code) {
                case 1:
                    int _arg0 = data.readInt();
                    String _arg1 = data.readString();
                    String _arg2 = data.readString();
                    String _arg3 = data.readString();
                    String _arg4 = data.readString();
                    IDialogCallback _arg5 = IDialogCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    String _result = showBasicDialog(_arg0, _arg1, _arg2, _arg3, _arg4, _arg5);
                    reply.writeNoException();
                    reply.writeString(_result);
                    return true;
                case 2:
                    int _arg02 = data.readInt();
                    String _arg12 = data.readString();
                    String _arg22 = data.readString();
                    String _arg32 = data.readString();
                    boolean _arg42 = data.readBoolean();
                    String _arg52 = data.readString();
                    String _arg6 = data.readString();
                    IDialogCallback _arg7 = IDialogCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    String _result2 = showCheckBoxDialog(_arg02, _arg12, _arg22, _arg32, _arg42, _arg52, _arg6, _arg7);
                    reply.writeNoException();
                    reply.writeString(_result2);
                    return true;
                case 3:
                    int _arg03 = data.readInt();
                    String _arg13 = data.readString();
                    String[] _arg23 = data.createStringArray();
                    int _arg33 = data.readInt();
                    String _arg43 = data.readString();
                    String _arg53 = data.readString();
                    IDialogCallback _arg62 = IDialogCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    String _result3 = showSingleChoiceDialog(_arg03, _arg13, _arg23, _arg33, _arg43, _arg53, _arg62);
                    reply.writeNoException();
                    reply.writeString(_result3);
                    return true;
                case 4:
                    int _arg04 = data.readInt();
                    String _arg14 = data.readString();
                    String[] _arg24 = data.createStringArray();
                    boolean[] _arg34 = data.createBooleanArray();
                    String _arg44 = data.readString();
                    String _arg54 = data.readString();
                    IDialogCallback _arg63 = IDialogCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    String _result4 = showMultiChoiceDialog(_arg04, _arg14, _arg24, _arg34, _arg44, _arg54, _arg63);
                    reply.writeNoException();
                    reply.writeString(_result4);
                    return true;
                case 5:
                    int _arg05 = data.readInt();
                    String _arg15 = data.readString();
                    String _arg25 = data.readString();
                    String _arg35 = data.readString();
                    String _arg45 = data.readString();
                    IDialogCallback _arg55 = IDialogCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    String _result5 = showProgressDialog(_arg05, _arg15, _arg25, _arg35, _arg45, _arg55);
                    reply.writeNoException();
                    reply.writeString(_result5);
                    return true;
                case 6:
                    DialogRequestParameters _arg06 = (DialogRequestParameters) data.readTypedObject(DialogRequestParameters.CREATOR);
                    IDialogCallback _arg16 = IDialogCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    String _result6 = showCustomDialog(_arg06, _arg16);
                    reply.writeNoException();
                    reply.writeString(_result6);
                    return true;
                case 7:
                    int _arg07 = data.readInt();
                    Bundle _arg17 = (Bundle) data.readTypedObject(Bundle.CREATOR);
                    IDialogCallback _arg26 = IDialogCallback.Stub.asInterface(data.readStrongBinder());
                    data.enforceNoDataAvail();
                    String _result7 = showSpecificDialog(_arg07, _arg17, _arg26);
                    reply.writeNoException();
                    reply.writeString(_result7);
                    return true;
                case 8:
                    String _arg08 = data.readString();
                    data.enforceNoDataAvail();
                    dismissDialog(_arg08);
                    return true;
                case 9:
                    String _arg09 = data.readString();
                    int _arg18 = data.readInt();
                    String _arg27 = data.readString();
                    data.enforceNoDataAvail();
                    updateDialogButton(_arg09, _arg18, _arg27);
                    return true;
                case 10:
                    String _arg010 = data.readString();
                    data.enforceNoDataAvail();
                    hideDialog(_arg010);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IDialogService {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IDialogService.DESCRIPTOR;
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogService
            public String showBasicDialog(int themeType, String title, String message, String positiveButton, String negativeButton, IDialogCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IDialogService.DESCRIPTOR);
                    _data.writeInt(themeType);
                    _data.writeString(title);
                    _data.writeString(message);
                    _data.writeString(positiveButton);
                    _data.writeString(negativeButton);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogService
            public String showCheckBoxDialog(int themeType, String title, String message, String checkBoxMessage, boolean checkboxState, String positiveButton, String negativeButton, IDialogCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IDialogService.DESCRIPTOR);
                    _data.writeInt(themeType);
                    _data.writeString(title);
                    _data.writeString(message);
                    _data.writeString(checkBoxMessage);
                    _data.writeBoolean(checkboxState);
                    _data.writeString(positiveButton);
                    _data.writeString(negativeButton);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogService
            public String showSingleChoiceDialog(int themeType, String title, String[] items, int selectPos, String positiveButton, String negativeButton, IDialogCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IDialogService.DESCRIPTOR);
                    _data.writeInt(themeType);
                    _data.writeString(title);
                    _data.writeStringArray(items);
                    _data.writeInt(selectPos);
                    _data.writeString(positiveButton);
                    _data.writeString(negativeButton);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogService
            public String showMultiChoiceDialog(int themeType, String title, String[] items, boolean[] selectState, String positiveButton, String negativeButton, IDialogCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IDialogService.DESCRIPTOR);
                    _data.writeInt(themeType);
                    _data.writeString(title);
                    _data.writeStringArray(items);
                    _data.writeBooleanArray(selectState);
                    _data.writeString(positiveButton);
                    _data.writeString(negativeButton);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogService
            public String showProgressDialog(int themeType, String title, String message, String positiveButton, String negativeButton, IDialogCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IDialogService.DESCRIPTOR);
                    _data.writeInt(themeType);
                    _data.writeString(title);
                    _data.writeString(message);
                    _data.writeString(positiveButton);
                    _data.writeString(negativeButton);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogService
            public String showCustomDialog(DialogRequestParameters dialogRequestParameters, IDialogCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IDialogService.DESCRIPTOR);
                    _data.writeTypedObject(dialogRequestParameters, 0);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogService
            public String showSpecificDialog(int dialogType, Bundle bundle, IDialogCallback callback) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IDialogService.DESCRIPTOR);
                    _data.writeInt(dialogType);
                    _data.writeTypedObject(bundle, 0);
                    _data.writeStrongInterface(callback);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogService
            public void dismissDialog(String dialogId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IDialogService.DESCRIPTOR);
                    _data.writeString(dialogId);
                    this.mRemote.transact(8, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogService
            public void updateDialogButton(String dialogId, int buttonType, String buttonText) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IDialogService.DESCRIPTOR);
                    _data.writeString(dialogId);
                    _data.writeInt(buttonType);
                    _data.writeString(buttonText);
                    this.mRemote.transact(9, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // com.vivo.frameworkui.vigourdialog.IDialogService
            public void hideDialog(String dialogId) throws RemoteException {
                Parcel _data = Parcel.obtain(asBinder());
                try {
                    _data.writeInterfaceToken(IDialogService.DESCRIPTOR);
                    _data.writeString(dialogId);
                    this.mRemote.transact(10, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
