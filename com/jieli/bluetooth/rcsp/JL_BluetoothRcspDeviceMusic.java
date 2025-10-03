package com.jieli.bluetooth.rcsp;

import android.content.Context;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public class JL_BluetoothRcspDeviceMusic extends JL_BluetoothUpdateMode {
    public static final byte JL_MUSIC_COMMAND_BACKWARD = 3;
    public static final byte JL_MUSIC_COMMAND_DATA_ASK = 1;
    public static final byte JL_MUSIC_COMMAND_DATA_PUSH = 0;
    public static final byte JL_MUSIC_COMMAND_DEVICE_CONTROL = 6;
    public static final byte JL_MUSIC_COMMAND_DEVICE_NEXT = 1;
    public static final byte JL_MUSIC_COMMAND_DEVICE_PREV = 0;
    public static final byte JL_MUSIC_COMMAND_DEVICE_SET = 2;
    public static final byte JL_MUSIC_COMMAND_DIR_LIST = -2;
    public static final byte JL_MUSIC_COMMAND_FILE_CONTROL = 2;
    public static final byte JL_MUSIC_COMMAND_FILE_NEXT = 1;
    public static final byte JL_MUSIC_COMMAND_FILE_PREV = 0;
    public static final byte JL_MUSIC_COMMAND_FILE_REMOVE = 3;
    public static final byte JL_MUSIC_COMMAND_FILE_SELECT = 2;
    public static final byte JL_MUSIC_COMMAND_FILE_TYPE_SET = -1;
    public static final byte JL_MUSIC_COMMAND_FORWARD = 2;
    public static final byte JL_MUSIC_COMMAND_GET_ID3 = 8;
    public static final byte JL_MUSIC_COMMAND_ID3V1 = 0;
    public static final byte JL_MUSIC_COMMAND_ID3V2 = 1;
    public static final byte JL_MUSIC_COMMAND_MUSIC_INFO_PULL = 5;
    public static final byte JL_MUSIC_COMMAND_MUSIC_INFO_PUSH = 4;
    public static final byte JL_MUSIC_COMMAND_PAUSE = 1;
    public static final byte JL_MUSIC_COMMAND_PLAY = 0;
    public static final byte JL_MUSIC_COMMAND_PLAY_CONTROL = 3;
    public static final byte JL_MUSIC_COMMAND_PLAY_FILE = -3;
    public static final byte JL_MUSIC_COMMAND_PLAY_LOVE = 10;
    public static final byte JL_MUSIC_COMMAND_PLAY_MODE = 7;
    public static final int JL_MUSIC_DEVICE_SD1 = 0;
    public static final int JL_MUSIC_DEVICE_SD2 = 1;
    public static final int JL_MUSIC_DEVICE_USB = 2;
    public static final int JL_PLAY_MODE_ALL_DEVICE = 1;
    public static final int JL_PLAY_MODE_FOLDER_RECYCLE = 16;
    public static final int JL_PLAY_MODE_SINGE_DEVICE = 2;
    public static final int JL_PLAY_MODE_SINGE_DEVICE_RANDOM = 8;
    public static final int JL_PLAY_MODE_SINGE_FILE = 4;
    public static final int JL_SET_NEXT_PLAY_MODE = 255;
    private byte mDeviceMusicDeviceIndex;
    private byte mModeIndex;
    private boolean play;

    private native List<JL_FileInfoItem> getFileInfoItems(byte[] bArr);

    private native void jniModuleFinalize();

    private native int jniModuleInitialize();

    /* JADX INFO: Access modifiers changed from: private */
    public native int sendGetDirInfoCommand(Object obj, int i, int i2, int i3, int i4, int[] iArr);

    /* JADX INFO: Access modifiers changed from: private */
    public native int sendPlayMusicFileRequest(Object obj, int i, int[] iArr);

    JL_BluetoothRcspDeviceMusic(Context context) {
        super(context);
        this.mModeIndex = (byte) -1;
        this.mDeviceMusicDeviceIndex = (byte) -1;
        jniModuleInitialize();
    }

    @Override // com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication, com.jieli.bluetooth.rcsp.JL_BluetoothRcspConnection, com.jieli.bluetooth.rcsp.JL_BluetoothRcspBase, com.jieli.bluetooth.rcsp.JL_BluetoothRcspError, com.jieli.bluetooth.JL_Bluetooth, com.jieli.bluetooth.JL_BluetoothSpp, com.jieli.bluetooth.JL_BluetoothBreProfiles, com.jieli.bluetooth.JL_BluetoothBleConnect, com.jieli.bluetooth.JL_BluetoothPair, com.jieli.bluetooth.JL_BluetoothDiscovery, com.jieli.bluetooth.JL_BluetoothAdapter, com.jieli.bluetooth.JL_BluetoothBase
    protected void finalize() throws Throwable {
        super.finalize();
        jniModuleFinalize();
    }

    public int setDeviceMusicModeIndex(byte b) {
        this.mModeIndex = b;
        return 0;
    }

    @Override // com.jieli.bluetooth.rcsp.JL_BluetoothUpdateMode, com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication
    public byte getDeviceMusicModeIndex() {
        return this.mModeIndex;
    }

    public byte getDeviceMusicDeviceIndex() {
        return this.mDeviceMusicDeviceIndex;
    }

    public boolean isDeviceMusicMode() {
        return getCurrentDeviceMode() == getDeviceMusicModeIndex() && getDeviceMusicModeIndex() != -1;
    }

    public boolean isDeviceMusicPlay() {
        return isDeviceMusicMode() && this.play;
    }

    @Override // com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication
    int onDeviceCommand(byte[] bArr, byte[] bArr2) {
        if (bArr[1] == getDeviceMusicModeIndex() && bArr.length > 4 && (bArr[2] & JL_MUSIC_COMMAND_FILE_TYPE_SET) == 3) {
            this.play = (bArr[3] & JL_MUSIC_COMMAND_FILE_TYPE_SET) == 0;
        }
        return super.onDeviceCommand(bArr, bArr2);
    }

    @Override // com.jieli.bluetooth.rcsp.JL_BluetoothUpdateMode, com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication
    public void setDeviceMusicDeviceIndex(byte b) {
        this.mDeviceMusicDeviceIndex = b;
    }

    public class JL_FileInfoItem {
        private boolean isLove;
        int mCusterIndex;
        String mFileName;
        boolean mIsRegFile;

        public void setLove(boolean z) {
            this.isLove = z;
        }

        public boolean isLove() {
            return this.isLove;
        }

        public JL_FileInfoItem(String str, int i, int i2) {
            this.mFileName = str;
            this.mCusterIndex = i;
            this.mIsRegFile = i2 != 0;
        }

        void setFileName(String str) {
            this.mFileName = str;
        }

        public String getFileName() {
            return this.mFileName;
        }

        public int getCusterIndex() {
            return this.mCusterIndex;
        }

        public boolean isRegFile() {
            return this.mIsRegFile;
        }

        public String toString() {
            return "JL_FileInfoItem{mFileName='" + this.mFileName + "', mCusterIndex=" + this.mCusterIndex + ", mIsRegFile=" + this.mIsRegFile + ", isLove=" + this.isLove + '}';
        }
    }

    public List<JL_FileInfoItem> getFileItems(byte[] bArr) {
        return 4 == bArr.length ? new ArrayList() : new ArrayList(getFileInfoItems(bArr));
    }

    public class JL_DevicePath {
        int mDeviceIndex;
        List<JL_FileInfoItem> mDirs;
        int mStartIndex;

        JL_DevicePath(JL_DevicePath jL_DevicePath) {
            this.mDeviceIndex = jL_DevicePath.mDeviceIndex;
            this.mStartIndex = jL_DevicePath.mStartIndex;
            this.mDirs = new ArrayList(jL_DevicePath.mDirs);
        }

        JL_DevicePath(int i, int i2, List<JL_FileInfoItem> list) {
            this.mDeviceIndex = i;
            this.mStartIndex = i2;
            this.mDirs = list;
        }

        public String toString() {
            return "JL_DevicePath{mDeviceIndex=" + this.mDeviceIndex + ", mStartIndex=" + this.mStartIndex + ", mDirs=" + this.mDirs + '}';
        }

        public JL_FileInfoItem getFileItem() {
            if (this.mDirs.size() == 0) {
                return null;
            }
            return this.mDirs.get(r0.size() - 1);
        }

        public String getPathString() {
            Iterator<JL_FileInfoItem> it = this.mDirs.iterator();
            String str = "";
            while (it.hasNext()) {
                str = (str + it.next().getFileName()) + "/";
            }
            return str;
        }

        public boolean isRegFile() {
            if (this.mDirs.size() <= 0) {
                return true;
            }
            List<JL_FileInfoItem> list = this.mDirs;
            return list.get(list.size() - 1).isRegFile();
        }

        public String getFileNameString() {
            if (this.mDirs.size() <= 0) {
                return "";
            }
            return this.mDirs.get(r0.size() - 1).getFileName();
        }

        public int getCurrentPathLevel() {
            return this.mDirs.size();
        }

        public int getCurrentDirIndex() {
            return this.mDirs.get(r0.size() - 1).getCusterIndex();
        }

        public void setCurrentFileName(String str) {
            if (this.mDirs.size() <= 0 || str == null || str.length() <= 0) {
                return;
            }
            if (this.mDirs.size() == 1) {
                if (str.equals("ROOT")) {
                    List<JL_FileInfoItem> list = this.mDirs;
                    list.get(list.size() - 1).setFileName(str);
                    return;
                }
                return;
            }
            List<JL_FileInfoItem> list2 = this.mDirs;
            list2.get(list2.size() - 1).setFileName(str);
        }

        public JL_DevicePath copy() {
            return JL_BluetoothRcspDeviceMusic.this.new JL_DevicePath(this);
        }

        public void back() {
            this.mStartIndex = 1;
            if (1 < this.mDirs.size()) {
                List<JL_FileInfoItem> list = this.mDirs;
                list.remove(list.size() - 1);
            }
        }

        public void append(JL_FileInfoItem jL_FileInfoItem) {
            this.mStartIndex = 1;
            this.mDirs.add(jL_FileInfoItem);
        }

        public void setStartIndex(int i) {
            this.mStartIndex = i;
        }

        public int getLevel() {
            return this.mDirs.size();
        }
    }

    public JL_DevicePath getDeviceRootPath(int i) {
        JL_FileInfoItem jL_FileInfoItem = new JL_FileInfoItem("ROOT", 0, 0);
        ArrayList arrayList = new ArrayList();
        arrayList.add(jL_FileInfoItem);
        return new JL_DevicePath(i, 1, arrayList);
    }

    public JL_DevicePath copy(JL_DevicePath jL_DevicePath) {
        return new JL_DevicePath(jL_DevicePath);
    }

    @Deprecated
    public int getDirFiles(final JL_DevicePath jL_DevicePath, final int i, final boolean z, final JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        if (!this.mRcspState) {
            return 12;
        }
        if (-1 == this.mModeIndex) {
            return 102;
        }
        this.mProfileWorkThread.handler().post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspDeviceMusic.1
            @Override // java.lang.Runnable
            public void run() {
                JL_BluetoothRcspRespond jL_BluetoothRcspRespond2;
                int size = jL_DevicePath.mDirs.size();
                int[] iArr = new int[size];
                for (int i2 = 0; i2 < size; i2++) {
                    iArr[i2] = jL_DevicePath.mDirs.get(i2).mCusterIndex;
                }
                JL_BluetoothRcspDeviceMusic jL_BluetoothRcspDeviceMusic = JL_BluetoothRcspDeviceMusic.this;
                if (jL_BluetoothRcspDeviceMusic.sendGetDirInfoCommand(jL_BluetoothRcspRespond, jL_BluetoothRcspDeviceMusic.mModeIndex, jL_DevicePath.mStartIndex, i, z ? 1 : 0, iArr) == 0 || (jL_BluetoothRcspRespond2 = jL_BluetoothRcspRespond) == null) {
                    return;
                }
                jL_BluetoothRcspRespond2.onRespond(1, 0);
            }
        });
        return 0;
    }

    public int deviceMusicPlayFile(JL_DevicePath jL_DevicePath, final JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        if (!this.mRcspState) {
            return 12;
        }
        if (-1 == this.mModeIndex) {
            return 102;
        }
        final int[] iArr = {jL_DevicePath.mDirs.get(jL_DevicePath.mDirs.size() - 1).mCusterIndex};
        this.mProfileWorkThread.handler().post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspDeviceMusic.2
            @Override // java.lang.Runnable
            public void run() {
                JL_BluetoothRcspDeviceMusic jL_BluetoothRcspDeviceMusic = JL_BluetoothRcspDeviceMusic.this;
                jL_BluetoothRcspDeviceMusic.sendPlayMusicFileRequest(jL_BluetoothRcspRespond, jL_BluetoothRcspDeviceMusic.mModeIndex, iArr);
            }
        });
        return 0;
    }

    public int deviceMusicPlayFile(final int[] iArr, final JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        if (!this.mRcspState) {
            return 12;
        }
        if (-1 == this.mModeIndex) {
            return 102;
        }
        this.mProfileWorkThread.handler().post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspDeviceMusic.3
            @Override // java.lang.Runnable
            public void run() {
                JL_BluetoothRcspDeviceMusic jL_BluetoothRcspDeviceMusic = JL_BluetoothRcspDeviceMusic.this;
                jL_BluetoothRcspDeviceMusic.sendPlayMusicFileRequest(jL_BluetoothRcspRespond, jL_BluetoothRcspDeviceMusic.mModeIndex, iArr);
            }
        });
        return 0;
    }

    public int deviceMusicSetPrevDevice(JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        return sendCommandToDevice(new byte[]{1, getDeviceMusicModeIndex(), 6, 0}, jL_BluetoothRcspRespond);
    }

    public int deviceMusicSetNextDevice(JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        return sendCommandToDevice(new byte[]{1, getDeviceMusicModeIndex(), 6, 1}, jL_BluetoothRcspRespond);
    }

    public int deviceMusicSetDevice(int i, JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        return sendCommandToDevice(new byte[]{1, getDeviceMusicModeIndex(), 6, 2, (byte) i}, jL_BluetoothRcspRespond);
    }

    public int deviceMusicSetPlayMode(int i, JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        return sendCommandToDevice(new byte[]{1, getDeviceMusicModeIndex(), 7, (byte) i}, jL_BluetoothRcspRespond);
    }

    public int deviceMusicSetNextPlayMode(JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        return sendCommandToDevice(new byte[]{1, getDeviceMusicModeIndex(), 7, -1}, jL_BluetoothRcspRespond);
    }

    public int deviceMusicPlay(JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        return sendCommandToDevice(new byte[]{1, getDeviceMusicModeIndex(), 3, 0}, jL_BluetoothRcspRespond);
    }

    public int deviceMusicPause(JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        return sendCommandToDevice(new byte[]{1, getDeviceMusicModeIndex(), 3, 1}, jL_BluetoothRcspRespond);
    }

    public int deviceMusicPlayPrev(JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        return sendCommandToDevice(new byte[]{1, getDeviceMusicModeIndex(), 2, 0}, jL_BluetoothRcspRespond);
    }

    public int deviceMusicPlayNext(JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        return sendCommandToDevice(new byte[]{1, getDeviceMusicModeIndex(), 2, 1}, jL_BluetoothRcspRespond);
    }

    public int deviceMusicPlayForward(JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        return sendCommandToDevice(new byte[]{1, getDeviceMusicModeIndex(), 3, 2}, jL_BluetoothRcspRespond);
    }

    public int deviceMusicPlayBackward(JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        return sendCommandToDevice(new byte[]{1, getDeviceMusicModeIndex(), 3, 3}, jL_BluetoothRcspRespond);
    }

    String getJavaString(byte[] bArr, int i) {
        String str;
        try {
            if (1 == i) {
                str = new String(bArr, "gbk");
            } else {
                if (i != 0) {
                    return "unicode name";
                }
                str = new String(bArr, "utf-16le");
            }
            return str;
        } catch (Exception unused) {
            return "unknown name";
        }
    }

    Object createFileInfoItem(String str, int i, int i2) {
        return new JL_FileInfoItem(String.copyValueOf(str.toCharArray()), i, i2);
    }
}
