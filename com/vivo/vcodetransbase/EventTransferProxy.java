package com.vivo.vcodetransbase;

import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;
import com.vivo.vcodetransbase.ashmem.ASharedMemoryCompat;
import java.util.Map;

/* compiled from: EventTransferNative.java */
/* loaded from: classes.dex */
class EventTransferProxy implements IEventTransfer {
    private final IBinder mRemote;

    public EventTransferProxy(IBinder remote) {
        this.mRemote = remote;
    }

    @Override // android.os.IInterface
    public IBinder asBinder() {
        return this.mRemote;
    }

    @Override // com.vivo.vcodetransbase.IEventTransfer
    public void singleEvent(String moduleId, String eventId, long startTime, long duration, Map params) throws RemoteException {
        Parcel _data = Parcel.obtain();
        try {
            _data.writeInterfaceToken(IEventTransfer.DESCRIPTOR);
            _data.writeString(moduleId);
            _data.writeString(eventId);
            _data.writeLong(startTime);
            _data.writeLong(duration);
            _data.writeMap(params);
            this.mRemote.transact(1, _data, null, 1);
        } finally {
            _data.recycle();
        }
    }

    @Override // com.vivo.vcodetransbase.IEventTransfer
    public void traceEvent(String moduleId, String eventId, Map pierceParams, Map params) throws RemoteException {
        Parcel _data = Parcel.obtain();
        try {
            _data.writeInterfaceToken(IEventTransfer.DESCRIPTOR);
            _data.writeString(moduleId);
            _data.writeString(eventId);
            _data.writeMap(pierceParams);
            _data.writeMap(params);
            this.mRemote.transact(2, _data, null, 1);
        } finally {
            _data.recycle();
        }
    }

    @Override // com.vivo.vcodetransbase.IEventTransfer
    public void dataEvent(String moduleId, String eventId, String fileName, byte[] data, int size) throws RemoteException {
        Parcel _data = Parcel.obtain();
        try {
            _data.writeInterfaceToken(IEventTransfer.DESCRIPTOR);
            _data.writeString(moduleId);
            _data.writeString(eventId);
            _data.writeString(fileName);
            _data.writeInt(size);
            _data.writeByteArray(data);
            this.mRemote.transact(3, _data, null, 1);
        } finally {
            _data.recycle();
        }
    }

    @Override // com.vivo.vcodetransbase.IEventTransfer
    public void simpleEvent(String moduleId, String eventId, String params) throws RemoteException {
        Parcel _data = Parcel.obtain();
        try {
            _data.writeInterfaceToken(IEventTransfer.DESCRIPTOR);
            _data.writeString(moduleId);
            _data.writeString(eventId);
            _data.writeString(params);
            this.mRemote.transact(4, _data, null, 1);
        } finally {
            _data.recycle();
        }
    }

    @Override // com.vivo.vcodetransbase.IEventTransfer
    public void dispatchEvent(String moduleId, String eventId, Map params) throws RemoteException {
        Parcel _data = Parcel.obtain();
        try {
            _data.writeInterfaceToken(IEventTransfer.DESCRIPTOR);
            _data.writeString(moduleId);
            _data.writeString(eventId);
            _data.writeMap(params);
            this.mRemote.transact(5, _data, null, 1);
        } finally {
            _data.recycle();
        }
    }

    @Override // com.vivo.vcodetransbase.IEventTransfer
    public void dataEventAShMem(String moduleId, String eventId, String fileName, byte[] data, int size) throws RemoteException {
        if (data == null || data.length != size) {
            return;
        }
        Parcel _data = Parcel.obtain();
        try {
            _data.writeInterfaceToken(IEventTransfer.DESCRIPTOR);
            _data.writeString(moduleId);
            _data.writeString(eventId);
            _data.writeString(fileName);
            ASharedMemoryCompat asm = new ASharedMemoryCompat();
            asm.setData(data);
            asm.writeToParcel(_data, 0);
            this.mRemote.transact(6, _data, null, 1);
        } finally {
            _data.recycle();
        }
    }

    @Override // com.vivo.vcodetransbase.IEventTransfer
    public void traceActivityState(Bundle stateInfo) throws RemoteException {
        Parcel _data = Parcel.obtain();
        try {
            _data.writeInterfaceToken(IEventTransfer.DESCRIPTOR);
            if (stateInfo != null) {
                _data.writeInt(1);
                stateInfo.writeToParcel(_data, 0);
            } else {
                _data.writeInt(0);
            }
            this.mRemote.transact(101, _data, null, 1);
        } finally {
            _data.recycle();
        }
    }
}
