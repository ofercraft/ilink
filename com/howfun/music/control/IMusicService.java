package com.howfun.music.control;

import android.net.Uri;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IMusicService extends IInterface {

    public static class Default implements IMusicService {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }

        @Override // com.howfun.music.control.IMusicService
        public Uri getAlbumUri() throws RemoteException {
            return null;
        }

        @Override // com.howfun.music.control.IMusicService
        public String getCurArtist() throws RemoteException {
            return null;
        }

        @Override // com.howfun.music.control.IMusicService
        public String getCurDisplayStr() throws RemoteException {
            return null;
        }

        @Override // com.howfun.music.control.IMusicService
        public String getCurTitle() throws RemoteException {
            return null;
        }

        @Override // com.howfun.music.control.IMusicService
        public MusicData getMusicData() throws RemoteException {
            return null;
        }

        @Override // com.howfun.music.control.IMusicService
        public int getPosition() throws RemoteException {
            return 0;
        }

        @Override // com.howfun.music.control.IMusicService
        public int getState() throws RemoteException {
            return 0;
        }

        @Override // com.howfun.music.control.IMusicService
        public void processPlayNowRequest() throws RemoteException {
        }

        @Override // com.howfun.music.control.IMusicService
        public void processPlayPauseRequest() throws RemoteException {
        }

        @Override // com.howfun.music.control.IMusicService
        public void processPlayPrevRequest() throws RemoteException {
        }

        @Override // com.howfun.music.control.IMusicService
        public void processStopRequest() throws RemoteException {
        }

        @Override // com.howfun.music.control.IMusicService
        public void setPosition(int i) throws RemoteException {
        }

        @Override // com.howfun.music.control.IMusicService
        public void setRepeat(int i) throws RemoteException {
        }

        @Override // com.howfun.music.control.IMusicService
        public void setShuffle(int i) throws RemoteException {
        }

        @Override // com.howfun.music.control.IMusicService
        public void stop() throws RemoteException {
        }
    }

    Uri getAlbumUri() throws RemoteException;

    String getCurArtist() throws RemoteException;

    String getCurDisplayStr() throws RemoteException;

    String getCurTitle() throws RemoteException;

    MusicData getMusicData() throws RemoteException;

    int getPosition() throws RemoteException;

    int getState() throws RemoteException;

    void processPlayNowRequest() throws RemoteException;

    void processPlayPauseRequest() throws RemoteException;

    void processPlayPrevRequest() throws RemoteException;

    void processStopRequest() throws RemoteException;

    void setPosition(int i) throws RemoteException;

    void setRepeat(int i) throws RemoteException;

    void setShuffle(int i) throws RemoteException;

    void stop() throws RemoteException;

    public static abstract class Stub extends Binder implements IMusicService {
        private static final String DESCRIPTOR = "com.howfun.music.control.IMusicService";
        static final int TRANSACTION_getAlbumUri = 13;
        static final int TRANSACTION_getCurArtist = 15;
        static final int TRANSACTION_getCurDisplayStr = 12;
        static final int TRANSACTION_getCurTitle = 14;
        static final int TRANSACTION_getMusicData = 10;
        static final int TRANSACTION_getPosition = 5;
        static final int TRANSACTION_getState = 7;
        static final int TRANSACTION_processPlayNowRequest = 3;
        static final int TRANSACTION_processPlayPauseRequest = 2;
        static final int TRANSACTION_processPlayPrevRequest = 4;
        static final int TRANSACTION_processStopRequest = 1;
        static final int TRANSACTION_setPosition = 6;
        static final int TRANSACTION_setRepeat = 8;
        static final int TRANSACTION_setShuffle = 9;
        static final int TRANSACTION_stop = 11;

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IMusicService asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IMusicService)) {
                return (IMusicService) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i == 1598968902) {
                parcel2.writeString(DESCRIPTOR);
                return true;
            }
            switch (i) {
                case 1:
                    parcel.enforceInterface(DESCRIPTOR);
                    processStopRequest();
                    parcel2.writeNoException();
                    return true;
                case 2:
                    parcel.enforceInterface(DESCRIPTOR);
                    processPlayPauseRequest();
                    parcel2.writeNoException();
                    return true;
                case 3:
                    parcel.enforceInterface(DESCRIPTOR);
                    processPlayNowRequest();
                    parcel2.writeNoException();
                    return true;
                case 4:
                    parcel.enforceInterface(DESCRIPTOR);
                    processPlayPrevRequest();
                    parcel2.writeNoException();
                    return true;
                case 5:
                    parcel.enforceInterface(DESCRIPTOR);
                    int position = getPosition();
                    parcel2.writeNoException();
                    parcel2.writeInt(position);
                    return true;
                case 6:
                    parcel.enforceInterface(DESCRIPTOR);
                    setPosition(parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case 7:
                    parcel.enforceInterface(DESCRIPTOR);
                    int state = getState();
                    parcel2.writeNoException();
                    parcel2.writeInt(state);
                    return true;
                case 8:
                    parcel.enforceInterface(DESCRIPTOR);
                    setRepeat(parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case 9:
                    parcel.enforceInterface(DESCRIPTOR);
                    setShuffle(parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case 10:
                    parcel.enforceInterface(DESCRIPTOR);
                    MusicData musicData = getMusicData();
                    parcel2.writeNoException();
                    if (musicData != null) {
                        parcel2.writeInt(1);
                        musicData.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 11:
                    parcel.enforceInterface(DESCRIPTOR);
                    stop();
                    parcel2.writeNoException();
                    return true;
                case 12:
                    parcel.enforceInterface(DESCRIPTOR);
                    String curDisplayStr = getCurDisplayStr();
                    parcel2.writeNoException();
                    parcel2.writeString(curDisplayStr);
                    return true;
                case 13:
                    parcel.enforceInterface(DESCRIPTOR);
                    Uri albumUri = getAlbumUri();
                    parcel2.writeNoException();
                    if (albumUri != null) {
                        parcel2.writeInt(1);
                        albumUri.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 14:
                    parcel.enforceInterface(DESCRIPTOR);
                    String curTitle = getCurTitle();
                    parcel2.writeNoException();
                    parcel2.writeString(curTitle);
                    return true;
                case 15:
                    parcel.enforceInterface(DESCRIPTOR);
                    String curArtist = getCurArtist();
                    parcel2.writeNoException();
                    parcel2.writeString(curArtist);
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }

        private static class Proxy implements IMusicService {
            public static IMusicService sDefaultImpl;
            private IBinder mRemote;

            public String getInterfaceDescriptor() {
                return Stub.DESCRIPTOR;
            }

            Proxy(IBinder iBinder) {
                this.mRemote = iBinder;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            @Override // com.howfun.music.control.IMusicService
            public void processStopRequest() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (!this.mRemote.transact(1, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        Stub.getDefaultImpl().processStopRequest();
                    } else {
                        parcelObtain2.readException();
                    }
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.howfun.music.control.IMusicService
            public void processPlayPauseRequest() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (!this.mRemote.transact(2, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        Stub.getDefaultImpl().processPlayPauseRequest();
                    } else {
                        parcelObtain2.readException();
                    }
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.howfun.music.control.IMusicService
            public void processPlayNowRequest() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (!this.mRemote.transact(3, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        Stub.getDefaultImpl().processPlayNowRequest();
                    } else {
                        parcelObtain2.readException();
                    }
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.howfun.music.control.IMusicService
            public void processPlayPrevRequest() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (!this.mRemote.transact(4, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        Stub.getDefaultImpl().processPlayPrevRequest();
                    } else {
                        parcelObtain2.readException();
                    }
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.howfun.music.control.IMusicService
            public int getPosition() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (!this.mRemote.transact(5, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().getPosition();
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.howfun.music.control.IMusicService
            public void setPosition(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (!this.mRemote.transact(6, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        Stub.getDefaultImpl().setPosition(i);
                    } else {
                        parcelObtain2.readException();
                    }
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.howfun.music.control.IMusicService
            public int getState() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (!this.mRemote.transact(7, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().getState();
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.howfun.music.control.IMusicService
            public void setRepeat(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (!this.mRemote.transact(8, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        Stub.getDefaultImpl().setRepeat(i);
                    } else {
                        parcelObtain2.readException();
                    }
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.howfun.music.control.IMusicService
            public void setShuffle(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    if (!this.mRemote.transact(9, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        Stub.getDefaultImpl().setShuffle(i);
                    } else {
                        parcelObtain2.readException();
                    }
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.howfun.music.control.IMusicService
            public MusicData getMusicData() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (!this.mRemote.transact(10, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().getMusicData();
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0 ? MusicData.CREATOR.createFromParcel(parcelObtain2) : null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.howfun.music.control.IMusicService
            public void stop() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (!this.mRemote.transact(11, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        Stub.getDefaultImpl().stop();
                    } else {
                        parcelObtain2.readException();
                    }
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.howfun.music.control.IMusicService
            public String getCurDisplayStr() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (!this.mRemote.transact(12, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().getCurDisplayStr();
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readString();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.howfun.music.control.IMusicService
            public Uri getAlbumUri() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (!this.mRemote.transact(13, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().getAlbumUri();
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0 ? (Uri) Uri.CREATOR.createFromParcel(parcelObtain2) : null;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.howfun.music.control.IMusicService
            public String getCurTitle() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (!this.mRemote.transact(14, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().getCurTitle();
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readString();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.howfun.music.control.IMusicService
            public String getCurArtist() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (!this.mRemote.transact(15, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().getCurArtist();
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readString();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }
        }

        public static boolean setDefaultImpl(IMusicService iMusicService) {
            if (Proxy.sDefaultImpl != null) {
                throw new IllegalStateException("setDefaultImpl() called twice");
            }
            if (iMusicService == null) {
                return false;
            }
            Proxy.sDefaultImpl = iMusicService;
            return true;
        }

        public static IMusicService getDefaultImpl() {
            return Proxy.sDefaultImpl;
        }
    }
}
