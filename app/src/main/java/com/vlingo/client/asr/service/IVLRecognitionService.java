package com.vlingo.client.asr.service;

import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public interface IVLRecognitionService extends IInterface {
    void cancel() throws RemoteException;

    List<String> getNBestAtCursor(String str, long j) throws RemoteException;

    List<String> getNBestForWord(String str) throws RemoteException;

    List<VLRecognitionResult> getRecognitionResults(long j) throws RemoteException;

    void startListening(Intent intent, IVLRecognitionListener iVLRecognitionListener) throws RemoteException;

    void stopListening() throws RemoteException;

    public static abstract class Stub extends Binder implements IVLRecognitionService {
        private static final String DESCRIPTOR = "com.vlingo.client.asr.service.IVLRecognitionService";
        static final int TRANSACTION_cancel = 6;
        static final int TRANSACTION_getNBestAtCursor = 5;
        static final int TRANSACTION_getNBestForWord = 4;
        static final int TRANSACTION_getRecognitionResults = 3;
        static final int TRANSACTION_startListening = 1;
        static final int TRANSACTION_stopListening = 2;

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IVLRecognitionService asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin != null && (iin instanceof IVLRecognitionService)) {
                return (IVLRecognitionService) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            Intent _arg0;
            switch (code) {
                case 1:
                    data.enforceInterface(DESCRIPTOR);
                    if (data.readInt() != 0) {
                        _arg0 = (Intent) Intent.CREATOR.createFromParcel(data);
                    } else {
                        _arg0 = null;
                    }
                    IVLRecognitionListener _arg1 = IVLRecognitionListener.Stub.asInterface(data.readStrongBinder());
                    startListening(_arg0, _arg1);
                    reply.writeNoException();
                    return true;
                case 2:
                    data.enforceInterface(DESCRIPTOR);
                    stopListening();
                    reply.writeNoException();
                    return true;
                case 3:
                    data.enforceInterface(DESCRIPTOR);
                    long _arg2 = data.readLong();
                    List<VLRecognitionResult> _result = getRecognitionResults(_arg2);
                    reply.writeNoException();
                    reply.writeTypedList(_result);
                    return true;
                case 4:
                    data.enforceInterface(DESCRIPTOR);
                    String _arg3 = data.readString();
                    List<String> _result2 = getNBestForWord(_arg3);
                    reply.writeNoException();
                    reply.writeStringList(_result2);
                    return true;
                case 5:
                    data.enforceInterface(DESCRIPTOR);
                    String _arg4 = data.readString();
                    long _arg5 = data.readLong();
                    List<String> _result3 = getNBestAtCursor(_arg4, _arg5);
                    reply.writeNoException();
                    reply.writeStringList(_result3);
                    return true;
                case 6:
                    data.enforceInterface(DESCRIPTOR);
                    cancel();
                    reply.writeNoException();
                    return true;
                case 1598968902:
                    reply.writeString(DESCRIPTOR);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IVLRecognitionService {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return Stub.DESCRIPTOR;
            }

            @Override // com.vlingo.client.asr.service.IVLRecognitionService
            public void startListening(Intent recognizerIntent, IVLRecognitionListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (recognizerIntent != null) {
                        _data.writeInt(1);
                        recognizerIntent.writeToParcel(_data, 0);
                    } else {
                        _data.writeInt(0);
                    }
                    _data.writeStrongBinder(listener != null ? listener.asBinder() : null);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vlingo.client.asr.service.IVLRecognitionService
            public void stopListening() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vlingo.client.asr.service.IVLRecognitionService
            public List<VLRecognitionResult> getRecognitionResults(long key) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeLong(key);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                    List<VLRecognitionResult> _result = _reply.createTypedArrayList(VLRecognitionResult.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vlingo.client.asr.service.IVLRecognitionService
            public List<String> getNBestForWord(String word) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeString(word);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                    List<String> _result = _reply.createStringArrayList();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vlingo.client.asr.service.IVLRecognitionService
            public List<String> getNBestAtCursor(String phrase, long cursorPosition) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeString(phrase);
                    _data.writeLong(cursorPosition);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                    List<String> _result = _reply.createStringArrayList();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.vlingo.client.asr.service.IVLRecognitionService
            public void cancel() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
