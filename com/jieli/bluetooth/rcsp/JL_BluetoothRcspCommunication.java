package com.jieli.bluetooth.rcsp;

import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.util.SparseIntArray;
import com.jieli.bluetooth.CHexConver;
import com.jieli.bluetooth.bean.ConfigInfo;
import com.jieli.bluetooth.bean.JLError;
import com.jieli.bluetooth.rcsp.JL_BluetoothRcspDeviceMusic;
import com.jieli.jl_http.HttpClient;
import com.jieli.jl_http.bean.LicenseResponse;
import com.jieli.jl_http.interfaces.IActionListener;
import com.jieli.jl_http.util.HttpCode;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/* loaded from: classes.dex */
abstract class JL_BluetoothRcspCommunication extends JL_BluetoothRcspConnection {
    static int mDeviceInquireTimeInterval;
    private Runnable CommandTimeoutCheckingRunnable;
    private int DEVICE_COMMAND_TIMEOUT_INTERVAL;
    private Runnable DeviceInquireCommandRunnable;
    private final String TAG;
    byte[] authData;
    private String deviceLicense;
    private String licenseToken;
    private Context mContext;
    boolean mIsJieLiDevice;
    private String mJlLicense;
    int mLogStatus;
    ReceiveDataThread mProfileWorkThread;
    boolean mRcspState;
    SpeexDataThread mSpeexDataWorkThread;
    DeviceStateInfos mStateInfos;
    private String serverLicense;

    /* JADX INFO: Access modifiers changed from: private */
    public native synchronized int commandListTimeoutCheck();

    private native byte[] getEncryptedAuthData(byte[] bArr);

    private native byte[] getRandomAuthData();

    /* JADX INFO: Access modifiers changed from: private */
    public native synchronized byte[] getSppData(int i, byte[] bArr);

    /* JADX INFO: Access modifiers changed from: private */
    public native synchronized int handleReceivedData(byte[] bArr);

    private native synchronized int handleSppData(byte[] bArr);

    private native int jniModuleFinalize();

    private native int jniModuleInitialize();

    private native int jniSetLogStatus(int i);

    /* JADX INFO: Access modifiers changed from: private */
    public native synchronized int sendCommandToDevice(JL_BluetoothRcspRespond jL_BluetoothRcspRespond, boolean z, byte[] bArr, byte[] bArr2);

    private native int setLinkKey(byte[] bArr);

    native synchronized int JL_bluetoothProtocolCleanupCache();

    public abstract byte getDeviceMusicModeIndex();

    native int sendGetModeAttrsCommand(JL_BluetoothRcspRespond jL_BluetoothRcspRespond, byte b, int[] iArr);

    abstract void setDeviceMusicDeviceIndex(byte b);

    public DeviceStateInfos getStateInfos() {
        return this.mStateInfos;
    }

    JL_BluetoothRcspCommunication(Context context) {
        super(context);
        this.TAG = "JL_BluetoothRcspCommunication";
        this.mProfileWorkThread = new ReceiveDataThread();
        this.mSpeexDataWorkThread = new SpeexDataThread();
        this.mRcspState = true;
        this.mLogStatus = 1;
        this.DEVICE_COMMAND_TIMEOUT_INTERVAL = 600;
        this.CommandTimeoutCheckingRunnable = new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.52
            @Override // java.lang.Runnable
            public void run() {
                if (JL_BluetoothRcspCommunication.this.commandListTimeoutCheck() != 0 && JL_BluetoothRcspCommunication.mDeviceInquireTimeInterval != 0) {
                    JL_BluetoothRcspCommunication.this.mProfileWorkThread.handler().postDelayed(JL_BluetoothRcspCommunication.this.DeviceInquireCommandRunnable, JL_BluetoothRcspCommunication.mDeviceInquireTimeInterval);
                }
                if (JL_BluetoothRcspCommunication.this.mConnectedDevice != null) {
                    JL_BluetoothRcspCommunication.this.mProfileWorkThread.handler().postDelayed(JL_BluetoothRcspCommunication.this.CommandTimeoutCheckingRunnable, JL_BluetoothRcspCommunication.this.DEVICE_COMMAND_TIMEOUT_INTERVAL);
                }
            }
        };
        this.DeviceInquireCommandRunnable = new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.53
            @Override // java.lang.Runnable
            public void run() {
                if (JL_BluetoothRcspCommunication.mDeviceInquireTimeInterval == 0) {
                    return;
                }
                JL_BluetoothRcspCommunication.this.sendCommandToDevice(new byte[]{JL_BluetoothRcspBase.JL_COMMAND_DEVICE_INQUIRE}, new JL_BluetoothRcspRespond() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.53.1
                    @Override // com.jieli.bluetooth.rcsp.JL_BluetoothRcspRespond
                    public void onRespond(int i, int i2) {
                        if (JL_BluetoothRcspCommunication.this.mConnectedDevice == null || i2 != 0 || JL_BluetoothRcspCommunication.mDeviceInquireTimeInterval == 0) {
                            return;
                        }
                        JL_BluetoothRcspCommunication.this.mProfileWorkThread.handler().postDelayed(JL_BluetoothRcspCommunication.this.DeviceInquireCommandRunnable, JL_BluetoothRcspCommunication.mDeviceInquireTimeInterval);
                    }

                    @Override // com.jieli.bluetooth.rcsp.JL_BluetoothRcspRespond
                    public void onRespond(byte[] bArr) {
                        if (JL_BluetoothRcspCommunication.mDeviceInquireTimeInterval != 0) {
                            JL_BluetoothRcspCommunication.this.mProfileWorkThread.handler().postDelayed(JL_BluetoothRcspCommunication.this.DeviceInquireCommandRunnable, JL_BluetoothRcspCommunication.mDeviceInquireTimeInterval);
                        }
                    }
                });
            }
        };
        this.mContext = context;
        setLogStatus(this.mLogStatus);
        jniModuleInitialize();
        this.mProfileWorkThread.start();
        this.mSpeexDataWorkThread.start();
        this.mStateInfos = new DeviceStateInfos();
    }

    @Override // com.jieli.bluetooth.rcsp.JL_BluetoothRcspConnection, com.jieli.bluetooth.rcsp.JL_BluetoothRcspBase, com.jieli.bluetooth.rcsp.JL_BluetoothRcspError, com.jieli.bluetooth.JL_Bluetooth, com.jieli.bluetooth.JL_BluetoothSpp, com.jieli.bluetooth.JL_BluetoothBreProfiles, com.jieli.bluetooth.JL_BluetoothBleConnect, com.jieli.bluetooth.JL_BluetoothPair, com.jieli.bluetooth.JL_BluetoothDiscovery, com.jieli.bluetooth.JL_BluetoothAdapter, com.jieli.bluetooth.JL_BluetoothBase
    protected void finalize() throws Throwable {
        super.finalize();
        jniModuleFinalize();
    }

    @Override // com.jieli.bluetooth.JL_Bluetooth, com.jieli.bluetooth.JL_BluetoothBase
    public void setLogStatus(int i) {
        super.setLogStatus(i);
        jniSetLogStatus(i);
    }

    public void setState(boolean z) {
        this.mRcspState = z;
        if (z) {
            return;
        }
        this.mProfileWorkThread.handler().post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.1
            @Override // java.lang.Runnable
            public void run() {
                JL_BluetoothRcspCommunication.this.JL_bluetoothProtocolCleanupCache();
            }
        });
        mDeviceInquireTimeInterval = 0;
    }

    @Override // com.jieli.bluetooth.JL_Bluetooth, com.jieli.bluetooth.JL_BluetoothBase
    public void onSerialCommDataNotification(BluetoothDevice bluetoothDevice, byte[] bArr) {
        super.onSerialCommDataNotification(bluetoothDevice, bArr);
        if (deviceEquals(this.mConnectedDevice, bluetoothDevice)) {
            this.mCurrentDevice = bluetoothDevice;
            handleSppData(bArr);
        }
    }

    void onDeviceRcspData(final byte[] bArr) {
        this.mProfileWorkThread.handler().post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.2
            @Override // java.lang.Runnable
            public void run() {
                if (JL_BluetoothRcspCommunication.this.onDeviceNotificationData(bArr)) {
                    return;
                }
                JL_BluetoothRcspCommunication.this.handleReceivedData(bArr);
            }
        });
    }

    void onAuthChannelData(byte[] bArr) {
        int iWriteDataToSppDevice;
        byte[] bArr2 = {2, 112, 97, 115, 115};
        if (Arrays.equals(this.authData, bArr)) {
            this.mIsJieLiDevice = true;
            iWriteDataToSppDevice = writeDataToSppDevice(this.mCurrentDevice, getSppData(1, bArr2));
        } else {
            boolean z = this.mIsJieLiDevice;
            if (z && bArr.length == 17 && bArr[0] == 0) {
                iWriteDataToSppDevice = writeDataToSppDevice(this.mCurrentDevice, getSppData(1, getEncryptedAuthData(bArr)));
            } else if (z && Arrays.equals(bArr2, bArr)) {
                this.mIsJieLiDevice = false;
                this.mProfileWorkThread.handler().post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.3
                    @Override // java.lang.Runnable
                    public void run() {
                        JL_BluetoothRcspCommunication jL_BluetoothRcspCommunication = JL_BluetoothRcspCommunication.this;
                        jL_BluetoothRcspCommunication.onDeviceConnection(jL_BluetoothRcspCommunication.mCurrentDevice, 0);
                    }
                });
                iWriteDataToSppDevice = 0;
            } else {
                iWriteDataToSppDevice = 101;
            }
        }
        if (iWriteDataToSppDevice != 0) {
            this.mIsJieLiDevice = false;
            disconnectFromDevice(this.mCurrentDevice);
        }
    }

    void onDeviceVoiceData(final byte[] bArr) {
        this.mSpeexDataWorkThread.handler().post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.4
            @Override // java.lang.Runnable
            public void run() {
                JL_BluetoothRcspCommunication.this.onDeviceVoiceCallback(bArr);
            }
        });
    }

    void onUserData(byte[] bArr) {
        this.mSpeexDataWorkThread.handler().post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.5
            @Override // java.lang.Runnable
            public void run() {
            }
        });
    }

    @Override // com.jieli.bluetooth.JL_Bluetooth, com.jieli.bluetooth.JL_BluetoothBase
    public void onBleDataNotification(BluetoothDevice bluetoothDevice, UUID uuid, UUID uuid2, final byte[] bArr) {
        int iWriteDataToBLEDevice;
        super.onBleDataNotification(bluetoothDevice, uuid, uuid2, bArr);
        if (!deviceEquals(this.mConnectedDevice, bluetoothDevice)) {
            if (deviceEquals(this.mCurrentDevice, bluetoothDevice)) {
                byte[] bArr2 = {2, 112, 97, 115, 115};
                if (Arrays.equals(this.authData, bArr)) {
                    this.mIsJieLiDevice = true;
                    iWriteDataToBLEDevice = writeDataToBLEDevice(bluetoothDevice, this.UUID_SERVICE, this.UUID_WRITE_AUTH, bArr2);
                } else {
                    boolean z = this.mIsJieLiDevice;
                    if (z && bArr.length == 17 && bArr[0] == 0) {
                        iWriteDataToBLEDevice = writeDataToBLEDevice(bluetoothDevice, this.UUID_SERVICE, this.UUID_WRITE_AUTH, getEncryptedAuthData(bArr));
                    } else if (z && Arrays.equals(bArr2, bArr)) {
                        this.mIsJieLiDevice = false;
                        this.mConnectedDevice = bluetoothDevice;
                        enableBLEDeviceNotification(getConnectedDevice(), this.UUID_SERVICE_UPDATE, this.UUID_SERVICE_NOTIFICATION_UPDATE);
                        this.mProfileWorkThread.handler().postDelayed(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.6
                            @Override // java.lang.Runnable
                            public void run() {
                                JL_BluetoothRcspCommunication jL_BluetoothRcspCommunication = JL_BluetoothRcspCommunication.this;
                                jL_BluetoothRcspCommunication.onDeviceConnection(jL_BluetoothRcspCommunication.mConnectedDevice, 0);
                            }
                        }, 1000L);
                        iWriteDataToBLEDevice = 0;
                    } else {
                        iWriteDataToBLEDevice = 101;
                    }
                }
                if (iWriteDataToBLEDevice != 0) {
                    this.mIsJieLiDevice = false;
                    disconnectFromDevice(bluetoothDevice);
                    return;
                }
                return;
            }
            return;
        }
        if (this.UUID_NOTIFICATION.equals(uuid2)) {
            this.mProfileWorkThread.handler().post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.7
                @Override // java.lang.Runnable
                public void run() {
                    if (JL_BluetoothRcspCommunication.this.onDeviceNotificationData(bArr)) {
                        return;
                    }
                    JL_BluetoothRcspCommunication.this.handleReceivedData(bArr);
                }
            });
        }
        if (this.UUID_NOTIFICATION_SPEEX.equals(uuid2)) {
            this.mSpeexDataWorkThread.handler().post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.8
                @Override // java.lang.Runnable
                public void run() {
                    JL_BluetoothRcspCommunication.this.onDeviceVoiceCallback(bArr);
                }
            });
        }
    }

    class ReceiveDataThread extends Thread {
        ReceiveDataHandler mHandler;

        ReceiveDataThread() {
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            Looper.prepare();
            this.mHandler = new ReceiveDataHandler(this);
            Looper.loop();
            JL_BluetoothRcspCommunication.this.log(ReceiveDataHandler.class.getSimpleName(), "loop: ");
        }

        ReceiveDataHandler handler() {
            return this.mHandler;
        }
    }

    static class ReceiveDataHandler extends Handler {
        private final WeakReference<ReceiveDataThread> myClassWeakReference;

        ReceiveDataHandler(ReceiveDataThread receiveDataThread) {
            this.myClassWeakReference = new WeakReference<>(receiveDataThread);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            super.handleMessage(message);
        }
    }

    class SpeexDataThread extends Thread {
        SpeexDataHandler mHandler;

        SpeexDataThread() {
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            Looper.prepare();
            this.mHandler = new SpeexDataHandler(this);
            Looper.loop();
            JL_BluetoothRcspCommunication.this.log(ReceiveDataHandler.class.getSimpleName(), "loop: ");
        }

        SpeexDataHandler handler() {
            return this.mHandler;
        }
    }

    static class SpeexDataHandler extends Handler {
        private final WeakReference<SpeexDataThread> myClassWeakReference;

        SpeexDataHandler(SpeexDataThread speexDataThread) {
            this.myClassWeakReference = new WeakReference<>(speexDataThread);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            super.handleMessage(message);
        }
    }

    public synchronized int writeDataToDevice(final BluetoothDevice bluetoothDevice, final byte[] bArr) {
        if (!deviceEquals(this.mConnectedDevice, bluetoothDevice)) {
            return 111;
        }
        this.mProfileWorkThread.handler().post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.9
            @Override // java.lang.Runnable
            public void run() {
                int type = bluetoothDevice.getType();
                if (type != 2 && type != 3) {
                    JL_BluetoothRcspCommunication.this.onDeviceDataWriteStatus(bluetoothDevice, bArr, JL_BluetoothRcspCommunication.this.writeDataToSppDevice(bluetoothDevice, JL_BluetoothRcspCommunication.this.getSppData(0, bArr)));
                } else {
                    JL_BluetoothRcspCommunication jL_BluetoothRcspCommunication = JL_BluetoothRcspCommunication.this;
                    int iWriteDataToBLEDevice = jL_BluetoothRcspCommunication.writeDataToBLEDevice(bluetoothDevice, jL_BluetoothRcspCommunication.UUID_SERVICE, JL_BluetoothRcspCommunication.this.UUID_WRITE, bArr);
                    if (iWriteDataToBLEDevice != 0) {
                        JL_BluetoothRcspCommunication.this.onDeviceDataWriteStatus(bluetoothDevice, bArr, iWriteDataToBLEDevice);
                    }
                }
            }
        });
        return 0;
    }

    @Override // com.jieli.bluetooth.JL_Bluetooth, com.jieli.bluetooth.JL_BluetoothBase
    public void onBleWriteStatus(BluetoothDevice bluetoothDevice, UUID uuid, UUID uuid2, byte[] bArr, int i) {
        super.onBleWriteStatus(bluetoothDevice, uuid, uuid2, bArr, i);
        if (deviceEquals(this.mConnectedDevice, bluetoothDevice)) {
            onDeviceDataWriteStatus(bluetoothDevice, bArr, i);
        }
    }

    public synchronized int sendCommandToDevice(byte[] bArr, JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        return sendCommandToDevice(bArr, null, jL_BluetoothRcspRespond);
    }

    public synchronized void cleanCommandCache() {
        this.mProfileWorkThread.handler().post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.10
            @Override // java.lang.Runnable
            public void run() {
                JL_BluetoothRcspCommunication.this.JL_bluetoothProtocolCleanupCache();
            }
        });
    }

    int requestDeviceLicense() {
        return sendCommandToDevice(new byte[]{-109}, null);
    }

    void sendAppPlatform() {
        sendCommandToDevice(new byte[]{JL_BluetoothRcspBase.JL_COMMAND_SYN_APP_PLATFORM, 2}, new JL_BluetoothRcspRespond() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.11
            @Override // com.jieli.bluetooth.rcsp.JL_BluetoothRcspRespond
            public void onRespond(int i, int i2) {
                super.onRespond(i, i2);
                if (i == 5) {
                    JL_BluetoothRcspCommunication.this.sendAppPlatform();
                }
            }
        });
    }

    public synchronized int sendCommandToDevice(final byte[] bArr, final byte[] bArr2, final JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        if (!this.mRcspState) {
            return 12;
        }
        this.mProfileWorkThread.handler().post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.12
            @Override // java.lang.Runnable
            public void run() {
                JL_BluetoothRcspRespond jL_BluetoothRcspRespond2;
                if (-124 == bArr[0]) {
                    JL_BluetoothRcspCommunication.this.JL_bluetoothProtocolCleanupCache();
                }
                int iSendCommandToDevice = JL_BluetoothRcspCommunication.this.sendCommandToDevice(jL_BluetoothRcspRespond, false, bArr, bArr2);
                if (5 != iSendCommandToDevice || (jL_BluetoothRcspRespond2 = jL_BluetoothRcspRespond) == null) {
                    return;
                }
                jL_BluetoothRcspRespond2.onRespond(iSendCommandToDevice, 0);
            }
        });
        return 0;
    }

    public synchronized int sendCommandToDeviceWhitWarp(byte b, byte[] bArr, byte[] bArr2, JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        byte[] bArr3;
        if (bArr != null) {
            bArr3 = new byte[bArr.length + 1];
            bArr3[0] = b;
            System.arraycopy(bArr, 0, bArr3, 1, bArr.length);
        } else {
            bArr3 = new byte[]{b};
        }
        return sendCommandToDevice(bArr3, wrapData(bArr2), jL_BluetoothRcspRespond);
    }

    int sendDataToDevice(final byte[] bArr) throws IOException {
        if (Thread.currentThread().getId() != this.mProfileWorkThread.getId()) {
            log(this.TAG, "sendDataToDevice: wrong g_pThread");
            throw new IOException("Thread error: please use mProfileWorkThread to do work!");
        }
        if (this.mConnectedDevice == null) {
            return 113;
        }
        this.mProfileWorkThread.handler().post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.13
            @Override // java.lang.Runnable
            public void run() {
                if (JL_BluetoothRcspCommunication.this.mConnectedDevice == null) {
                    return;
                }
                int type = JL_BluetoothRcspCommunication.this.mConnectedDevice.getType();
                if (type != 2 && type != 3) {
                    byte[] sppData = JL_BluetoothRcspCommunication.this.getSppData(0, bArr);
                    JL_BluetoothRcspCommunication jL_BluetoothRcspCommunication = JL_BluetoothRcspCommunication.this;
                    jL_BluetoothRcspCommunication.writeDataToSppDevice(jL_BluetoothRcspCommunication.mConnectedDevice, sppData);
                } else {
                    JL_BluetoothRcspCommunication jL_BluetoothRcspCommunication2 = JL_BluetoothRcspCommunication.this;
                    jL_BluetoothRcspCommunication2.writeDataToBLEDevice(jL_BluetoothRcspCommunication2.mConnectedDevice, JL_BluetoothRcspCommunication.this.UUID_SERVICE, JL_BluetoothRcspCommunication.this.UUID_WRITE, bArr);
                }
            }
        });
        return 0;
    }

    int onCommandCswRespond(final Object obj, final int i, final int i2) {
        Thread.currentThread().getId();
        this.mProfileWorkThread.getId();
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.14
            @Override // java.lang.Runnable
            public void run() {
                Object obj2 = obj;
                if (obj2 instanceof JL_BluetoothRcspRespond) {
                    ((JL_BluetoothRcspRespond) obj2).onRespond(i, i2);
                }
            }
        });
        return 0;
    }

    int onCommandDataRespond(final Object obj, final byte[] bArr) {
        Thread.currentThread().getId();
        this.mProfileWorkThread.getId();
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.15
            @Override // java.lang.Runnable
            public void run() {
                Object obj2 = obj;
                if (obj2 instanceof JL_BluetoothRcspRespond) {
                    ((JL_BluetoothRcspRespond) obj2).onRespond(bArr);
                }
            }
        });
        return 0;
    }

    int onDeviceCommand(byte[] bArr, byte[] bArr2) {
        if (bArr[0] == -124) {
            Log.e(this.TAG, "----------------------mode change------------" + CHexConver.byte2HexStr(bArr, bArr.length));
            this.mCurrentDeviceMode = bArr[1];
            this.mProfileWorkThread.handler().post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.16
                @Override // java.lang.Runnable
                public void run() {
                    JL_BluetoothRcspCommunication.this.JL_bluetoothProtocolCleanupCache();
                }
            });
        }
        onDeviceCommandNotify(bArr, bArr2);
        byte[] bArrUpwrapData = upwrapData(bArr2);
        if (bArrUpwrapData != null) {
            onUpwrapDataNotify(bArr, bArrUpwrapData);
        }
        this.mProfileWorkThread.handler().postDelayed(this.DeviceInquireCommandRunnable, 100L);
        return 0;
    }

    private byte[] upwrapData(byte[] bArr) {
        if (bArr != null && bArr.length >= 8) {
            int i = 0;
            while (i < bArr.length) {
                int iBytesToInt = CHexConver.bytesToInt(bArr[i + 6], bArr[i + 7]);
                String str = new String(bArr, i, 4);
                log(this.TAG, "frame---".concat(str));
                if (str.equals(JL_BluetoothRcspBase.USER_FRAME)) {
                    byte[] bArr2 = new byte[iBytesToInt];
                    System.arraycopy(bArr, i + 8, bArr2, 0, iBytesToInt);
                    return bArr2;
                }
                i = i + 8 + iBytesToInt;
            }
        }
        return null;
    }

    private byte[] wrapData(byte[] bArr) {
        if (bArr == null) {
            return bArr;
        }
        byte[] bytes = JL_BluetoothRcspBase.USER_FRAME.getBytes();
        byte[] bArrIntToBigBytes = CHexConver.intToBigBytes(bArr.length);
        byte[] bArr2 = new byte[bArr.length + 8];
        System.arraycopy(bytes, 0, bArr2, 0, 4);
        System.arraycopy(bArrIntToBigBytes, 0, bArr2, 4, 4);
        System.arraycopy(bArr, 0, bArr2, 8, bArr.length);
        return bArr2;
    }

    void onDeviceMaxVolumeCallback(final int i) {
        this.mStateInfos.maxVolume = i;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.17
            @Override // java.lang.Runnable
            public void run() {
                Iterator<JL_BluetoothRcspCallback> it = JL_BluetoothRcspCommunication.this.mCallbackList.iterator();
                while (it.hasNext()) {
                    it.next().onMaxVolumeCallback(i);
                }
            }
        });
    }

    void onDeviceCurrentVolumeCallback(final int i) {
        log("sen", "onDeviceCurrentVolumeCallback--------iCurrent=" + i);
        this.mStateInfos.currentVolume = i;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.18
            @Override // java.lang.Runnable
            public void run() {
                Iterator<JL_BluetoothRcspCallback> it = JL_BluetoothRcspCommunication.this.mCallbackList.iterator();
                while (it.hasNext()) {
                    it.next().onCurrentVolumeCallback(i);
                }
            }
        });
    }

    void onDeviceCurrentEQCallback(final int i) {
        this.mStateInfos.currentEq = i;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.19
            @Override // java.lang.Runnable
            public void run() {
                Iterator<JL_BluetoothRcspCallback> it = JL_BluetoothRcspCommunication.this.mCallbackList.iterator();
                while (it.hasNext()) {
                    it.next().onCurrentEQCallback(i);
                }
            }
        });
    }

    void onDeviceEQValuesCallback(final int i, final List<int[]> list) {
        log("sen", "onDeviceEQValuesCallback--------iEQSL=" + i);
        this.mStateInfos.EQSL = i;
        this.mStateInfos.eqValues = list;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.20
            @Override // java.lang.Runnable
            public void run() {
                Iterator<JL_BluetoothRcspCallback> it = JL_BluetoothRcspCommunication.this.mCallbackList.iterator();
                while (it.hasNext()) {
                    it.next().onEQSLCallback(i, list);
                }
            }
        });
    }

    void onDeviceCurrentChannelCallback(final int i) {
        this.mStateInfos.currentChannel = i;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.21
            @Override // java.lang.Runnable
            public void run() {
                Iterator<JL_BluetoothRcspCallback> it = JL_BluetoothRcspCommunication.this.mCallbackList.iterator();
                while (it.hasNext()) {
                    it.next().onCurrentChannelCallback(i);
                }
            }
        });
    }

    void onDeviceCurrentFreqCallback(final int i) {
        this.mStateInfos.currentFreq = i;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.22
            @Override // java.lang.Runnable
            public void run() {
                Iterator<JL_BluetoothRcspCallback> it = JL_BluetoothRcspCommunication.this.mCallbackList.iterator();
                while (it.hasNext()) {
                    it.next().onCurrentFreqCallback(i);
                }
            }
        });
    }

    void onDeviceChannelListCallback(final SparseIntArray sparseIntArray) {
        this.mStateInfos.channelList = sparseIntArray;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.23
            @Override // java.lang.Runnable
            public void run() {
                Iterator<JL_BluetoothRcspCallback> it = JL_BluetoothRcspCommunication.this.mCallbackList.iterator();
                while (it.hasNext()) {
                    it.next().onChannelListCallback(sparseIntArray);
                }
            }
        });
    }

    void onDeviceLightModeCallback(final int i) {
        this.mStateInfos.lightMode = i;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.24
            @Override // java.lang.Runnable
            public void run() {
                Iterator<JL_BluetoothRcspCallback> it = JL_BluetoothRcspCommunication.this.mCallbackList.iterator();
                while (it.hasNext()) {
                    it.next().onDeviceLightModeCallback(i);
                }
            }
        });
    }

    void onDeviceLightModeBrightCallback(final int i) {
        this.mStateInfos.lightBright = i;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.25
            @Override // java.lang.Runnable
            public void run() {
                Iterator<JL_BluetoothRcspCallback> it = JL_BluetoothRcspCommunication.this.mCallbackList.iterator();
                while (it.hasNext()) {
                    it.next().onDeviceLightModeBrightCallback(i);
                }
            }
        });
    }

    void onDeviceLightModeEffectsCallback(final int i) {
        this.mStateInfos.lightEffects = i;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.26
            @Override // java.lang.Runnable
            public void run() {
                Iterator<JL_BluetoothRcspCallback> it = JL_BluetoothRcspCommunication.this.mCallbackList.iterator();
                while (it.hasNext()) {
                    it.next().onDeviceLightModeEffectsCallback(i);
                }
            }
        });
    }

    void onDeviceLightColorRedCallback(final int i) {
        this.mStateInfos.red = i;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.27
            @Override // java.lang.Runnable
            public void run() {
                Iterator<JL_BluetoothRcspCallback> it = JL_BluetoothRcspCommunication.this.mCallbackList.iterator();
                while (it.hasNext()) {
                    it.next().onDeviceLightColorRedCallback(i);
                }
            }
        });
    }

    void onDeviceLightColorGreenCallback(final int i) {
        this.mStateInfos.green = i;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.28
            @Override // java.lang.Runnable
            public void run() {
                Iterator<JL_BluetoothRcspCallback> it = JL_BluetoothRcspCommunication.this.mCallbackList.iterator();
                while (it.hasNext()) {
                    it.next().onDeviceLightColorGreenCallback(i);
                }
            }
        });
    }

    void onDeviceLightColorBlueCallback(final int i) {
        this.mStateInfos.blu = i;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.29
            @Override // java.lang.Runnable
            public void run() {
                Iterator<JL_BluetoothRcspCallback> it = JL_BluetoothRcspCommunication.this.mCallbackList.iterator();
                while (it.hasNext()) {
                    it.next().onDeviceLightColorBlueCallback(i);
                }
            }
        });
    }

    void onDeviceMusicDirInfoCallback(List<JL_BluetoothRcspDeviceMusic.JL_FileInfoItem> list) {
        final ArrayList arrayList = new ArrayList(list);
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.30
            @Override // java.lang.Runnable
            public void run() {
                Iterator<JL_BluetoothRcspCallback> it = JL_BluetoothRcspCommunication.this.mCallbackList.iterator();
                while (it.hasNext()) {
                    it.next().onDeviceDirInfoCallback(arrayList);
                }
            }
        });
    }

    void onDeviceMusicDirInfoCallback(final JL_BluetoothRcspDeviceMusic.JL_DevicePath jL_DevicePath, List<JL_BluetoothRcspDeviceMusic.JL_FileInfoItem> list, final byte b, final boolean z) {
        final ArrayList arrayList = new ArrayList(list);
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.31
            @Override // java.lang.Runnable
            public void run() {
                Iterator<JL_BluetoothRcspCallback> it = JL_BluetoothRcspCommunication.this.mCallbackList.iterator();
                while (it.hasNext()) {
                    it.next().onDeviceDirInfoCallback(jL_DevicePath, arrayList, b, z);
                }
            }
        });
    }

    void notifyDeviceOnlineStatusChange(final byte b, final boolean z) {
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.32
            @Override // java.lang.Runnable
            public void run() {
                Iterator it = new ArrayList(JL_BluetoothRcspCommunication.this.mCallbackList).iterator();
                while (it.hasNext()) {
                    ((JL_BluetoothRcspCallback) it.next()).onDeviceOnlineStateChange(b, z);
                }
            }
        });
    }

    void onCurrentReadDeviceIndexChange(final byte b) {
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.33
            @Override // java.lang.Runnable
            public void run() {
                Iterator it = new ArrayList(JL_BluetoothRcspCommunication.this.mCallbackList).iterator();
                while (it.hasNext()) {
                    ((JL_BluetoothRcspCallback) it.next()).onCurrentReadDeviceIndexChange(b);
                }
            }
        });
    }

    void handlerJL_BluetoothRcspRespondFailed(final JL_BluetoothRcspRespond jL_BluetoothRcspRespond, final int i, final int i2) {
        if (jL_BluetoothRcspRespond != null) {
            this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.34
                @Override // java.lang.Runnable
                public void run() {
                    jL_BluetoothRcspRespond.onRespond(i, i2);
                }
            });
        }
    }

    void onDeviceMusicCurrentFileClusterNumberCallback(final int i) {
        this.mStateInfos.cluster = i;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.35
            @Override // java.lang.Runnable
            public void run() {
                Iterator<JL_BluetoothRcspCallback> it = JL_BluetoothRcspCommunication.this.mCallbackList.iterator();
                while (it.hasNext()) {
                    it.next().onDeviceMusicCurrentFileClusterNumberCallback(i);
                }
            }
        });
    }

    void onDeviceLicenseCallback(String str) {
        notifyDeviceLicense(str);
    }

    void onDeviceJLLicenseCallback(String str) {
        handlerJLLicense(str);
    }

    void onDeviceMusicPlayFileNameCallback(final String str) {
        this.mStateInfos.fileNmae = str;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.36
            @Override // java.lang.Runnable
            public void run() {
                Iterator<JL_BluetoothRcspCallback> it = JL_BluetoothRcspCommunication.this.mCallbackList.iterator();
                while (it.hasNext()) {
                    it.next().onDeviceMusicPlayFileNameCallback(str);
                }
            }
        });
    }

    void onDeviceMusicDeviceIndexNumCallback(final int i) {
        setDeviceMusicDeviceIndex((byte) i);
        this.mStateInfos.deviceIndex = i;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.37
            @Override // java.lang.Runnable
            public void run() {
                Iterator it = new ArrayList(JL_BluetoothRcspCommunication.this.mCallbackList).iterator();
                while (it.hasNext()) {
                    ((JL_BluetoothRcspCallback) it.next()).onDeviceMusicDeviceIndexNumCallback(i);
                }
            }
        });
    }

    void onDeviceMusicPlayFileIndexNumCallback(final int i) {
        this.mStateInfos.fileIndex = i;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.38
            @Override // java.lang.Runnable
            public void run() {
                Iterator<JL_BluetoothRcspCallback> it = JL_BluetoothRcspCommunication.this.mCallbackList.iterator();
                while (it.hasNext()) {
                    it.next().onDeviceMusicPlayFileIndexNumCallback(i);
                }
            }
        });
    }

    void onDeviceMusicFileTotalNumCallback(final int i) {
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.39
            @Override // java.lang.Runnable
            public void run() {
                Iterator<JL_BluetoothRcspCallback> it = JL_BluetoothRcspCommunication.this.mCallbackList.iterator();
                while (it.hasNext()) {
                    it.next().onDeviceMusicFileTotalNumCallback(i);
                }
            }
        });
    }

    void onDeviceMusicCurrentPlayTimeCallback(final int i) {
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.40
            @Override // java.lang.Runnable
            public void run() {
                Iterator<JL_BluetoothRcspCallback> it = JL_BluetoothRcspCommunication.this.mCallbackList.iterator();
                while (it.hasNext()) {
                    it.next().onDeviceMusicCurrentPlayTimeCallback(i);
                }
            }
        });
    }

    void onDeviceMusicStartTimeCallback(final int i) {
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.41
            @Override // java.lang.Runnable
            public void run() {
                Iterator<JL_BluetoothRcspCallback> it = JL_BluetoothRcspCommunication.this.mCallbackList.iterator();
                while (it.hasNext()) {
                    it.next().onDeviceMusicStartTimeCallback(i);
                }
            }
        });
    }

    void onDeviceMusicTotalTimeCallback(final int i) {
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.42
            @Override // java.lang.Runnable
            public void run() {
                Iterator it = new ArrayList(JL_BluetoothRcspCommunication.this.mCallbackList).iterator();
                while (it.hasNext()) {
                    ((JL_BluetoothRcspCallback) it.next()).onDeviceMusicTotalTimeCallback(i);
                }
            }
        });
    }

    void onDeviceMusicPlayModeCallback(final int i) {
        this.mStateInfos.playMode = i;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.43
            @Override // java.lang.Runnable
            public void run() {
                Iterator it = new ArrayList(JL_BluetoothRcspCommunication.this.mCallbackList).iterator();
                while (it.hasNext()) {
                    ((JL_BluetoothRcspCallback) it.next()).onDeviceMusicPlayModeCallback(i);
                }
            }
        });
    }

    void onDeviceMusicCurrentPlayModeCallback(final int i) {
        this.mStateInfos.currentPlayMode = i;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.44
            @Override // java.lang.Runnable
            public void run() {
                Iterator it = new ArrayList(JL_BluetoothRcspCommunication.this.mCallbackList).iterator();
                while (it.hasNext()) {
                    ((JL_BluetoothRcspCallback) it.next()).onDeviceMusicCurrentPlayModeCallback(i);
                }
            }
        });
    }

    void onDeviceModeListCallback(final List<String> list) {
        this.mStateInfos.modeList = list;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.45
            @Override // java.lang.Runnable
            public void run() {
                Iterator it = new ArrayList(JL_BluetoothRcspCommunication.this.mCallbackList).iterator();
                while (it.hasNext()) {
                    ((JL_BluetoothRcspCallback) it.next()).onDeviceModeListCallback(list);
                }
            }
        });
    }

    void onFirmwareVersionCallball(final String str) {
        this.mStateInfos.firmwareVersion = str;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.46
            @Override // java.lang.Runnable
            public void run() {
                Iterator it = new ArrayList(JL_BluetoothRcspCommunication.this.mCallbackList).iterator();
                while (it.hasNext()) {
                    ((JL_BluetoothRcspCallback) it.next()).onFirmwareVersionCallball(str);
                }
            }
        });
    }

    void onConfigInfoCallback(final ConfigInfo configInfo) {
        this.mStateInfos.configInfo = configInfo;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.47
            @Override // java.lang.Runnable
            public void run() {
                Iterator it = new ArrayList(JL_BluetoothRcspCommunication.this.mCallbackList).iterator();
                while (it.hasNext()) {
                    ((JL_BluetoothRcspCallback) it.next()).onConfigInfoCallback(configInfo);
                }
            }
        });
    }

    void onFunEnableConfigCallback(final int i) {
        this.mStateInfos.enableConfig = i;
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.48
            @Override // java.lang.Runnable
            public void run() {
                Iterator it = new ArrayList(JL_BluetoothRcspCommunication.this.mCallbackList).iterator();
                while (it.hasNext()) {
                    ((JL_BluetoothRcspCallback) it.next()).onFunEnableConfigCallback(i);
                }
            }
        });
    }

    public void setDeviceCommandTimeout(int i) {
        this.DEVICE_COMMAND_TIMEOUT_INTERVAL = i;
    }

    @Override // com.jieli.bluetooth.rcsp.JL_BluetoothRcspBase
    public void onDeviceConnection(BluetoothDevice bluetoothDevice, int i) {
        this.mStateInfos.enableConfig = 0;
        this.isConnecting = false;
        if (2 == i || 1 == i) {
            this.mProfileWorkThread.handler().post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.49
                @Override // java.lang.Runnable
                public void run() {
                    JL_BluetoothRcspCommunication.mDeviceInquireTimeInterval = 0;
                    JL_BluetoothRcspCommunication.this.JL_bluetoothProtocolCleanupCache();
                }
            });
        } else if (i == 0) {
            this.mProfileWorkThread.handler().post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.50
                @Override // java.lang.Runnable
                public void run() {
                    JL_BluetoothRcspCommunication.this.sendAppPlatform();
                }
            });
        }
        super.onDeviceConnection(bluetoothDevice, i);
        if (i == 0 && deviceEquals(bluetoothDevice, this.mCurrentDevice)) {
            this.mProfileWorkThread.handler().post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.51
                @Override // java.lang.Runnable
                public void run() {
                    JL_BluetoothRcspCommunication.mDeviceInquireTimeInterval = 0;
                    JL_BluetoothRcspCommunication.this.JL_bluetoothProtocolCleanupCache();
                    JL_BluetoothRcspCommunication.this.requestDeviceLicense();
                }
            });
            this.mProfileWorkThread.handler().postDelayed(this.CommandTimeoutCheckingRunnable, this.DEVICE_COMMAND_TIMEOUT_INTERVAL);
        }
    }

    public void setDeviceInquireTimeInterval(int i) {
        mDeviceInquireTimeInterval = i;
        if (i != 0) {
            this.mProfileWorkThread.handler().postDelayed(this.DeviceInquireCommandRunnable, mDeviceInquireTimeInterval);
        }
    }

    public int getModeAttributeValue(final int[] iArr, final byte b, final JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        this.mProfileWorkThread.handler().post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.54
            @Override // java.lang.Runnable
            public void run() {
                int iSendGetModeAttrsCommand;
                int[] iArr2 = iArr;
                if (iArr2 != null && iArr2.length == 0) {
                    iSendGetModeAttrsCommand = JL_BluetoothRcspCommunication.this.sendGetModeAttrsCommand(jL_BluetoothRcspRespond, b, null);
                } else {
                    iSendGetModeAttrsCommand = JL_BluetoothRcspCommunication.this.sendGetModeAttrsCommand(jL_BluetoothRcspRespond, b, iArr2);
                }
                JL_BluetoothRcspRespond jL_BluetoothRcspRespond2 = jL_BluetoothRcspRespond;
                if (jL_BluetoothRcspRespond2 == null || iSendGetModeAttrsCommand == 0) {
                    return;
                }
                jL_BluetoothRcspRespond2.onRespond(iSendGetModeAttrsCommand, 0);
            }
        });
        return 0;
    }

    public int setDeviceConnectionLinkKey(byte[] bArr) {
        return setLinkKey(bArr);
    }

    @Override // com.jieli.bluetooth.rcsp.JL_BluetoothRcspConnection
    int startCertifying(BluetoothDevice bluetoothDevice) {
        byte[] randomAuthData = getRandomAuthData();
        this.authData = getEncryptedAuthData(randomAuthData);
        this.mIsJieLiDevice = false;
        int type = bluetoothDevice.getType();
        if (type == 2 || type == 3) {
            return writeDataToBLEDevice(bluetoothDevice, this.UUID_SERVICE, this.UUID_WRITE_AUTH, randomAuthData);
        }
        return writeDataToSppDevice(bluetoothDevice, getSppData(1, randomAuthData));
    }

    @Override // com.jieli.bluetooth.JL_Bluetooth, com.jieli.bluetooth.JL_BluetoothBleConnect, com.jieli.bluetooth.JL_BluetoothBase
    public void onBleDataBlockChanged(BluetoothDevice bluetoothDevice, int i, int i2) {
        super.onBleDataBlockChanged(bluetoothDevice, i, i2);
        cleanCommandCache();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyDeviceLicense(final String str) {
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.55
            @Override // java.lang.Runnable
            public void run() {
                Iterator it = new ArrayList(JL_BluetoothRcspCommunication.this.mCallbackList).iterator();
                while (it.hasNext()) {
                    ((JL_BluetoothRcspCallback) it.next()).onDeviceLicenseCallback(str);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyDeviceLicenseErrorEvent(int i, String str) {
        String str2 = this.deviceLicense;
        if (str2 != null && str2.length() > 0) {
            notifyDeviceLicense(this.deviceLicense);
        }
        final JLError jLError = new JLError();
        jLError.setCode(i);
        jLError.setMessage(str);
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.56
            @Override // java.lang.Runnable
            public void run() {
                Iterator it = new ArrayList(JL_BluetoothRcspCommunication.this.mCallbackList).iterator();
                while (it.hasNext()) {
                    ((JL_BluetoothRcspCallback) it.next()).onDeviceLicenseErrorCallback(jLError);
                }
            }
        });
        clearLicenseVaule();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getRealLicense(LicenseResponse licenseResponse) {
        if (licenseResponse == null) {
            return "";
        }
        String oldTreeLicense = licenseResponse.getOldTreeLicense();
        String turingLicense = licenseResponse.getTuringLicense();
        String deepBrainLicense = licenseResponse.getDeepBrainLicense();
        return (oldTreeLicense == null || oldTreeLicense.length() <= 0) ? (turingLicense == null || turingLicense.length() <= 0) ? (deepBrainLicense == null || deepBrainLicense.length() <= 0) ? "NULL" : deepBrainLicense : turingLicense : oldTreeLicense;
    }

    private void handlerJLLicense(String str) {
        if (str != null) {
            this.mJlLicense = str;
            if (str.contains("&&")) {
                String[] strArrSplit = str.split("&&", 2);
                this.mJlLicense = strArrSplit[0];
                this.deviceLicense = strArrSplit[1];
            }
            String str2 = this.mJlLicense;
            if (str2 != null && str2.length() > 0) {
                HttpClient.getInstance(this.mContext).checkDeviceLicense(this.mJlLicense, new IActionListener<String>() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.57
                    @Override // com.jieli.jl_http.interfaces.IActionListener
                    public void onSuccess(String str3) {
                        JL_BluetoothRcspCommunication.this.licenseToken = str3;
                        HttpClient.getInstance(JL_BluetoothRcspCommunication.this.mContext).gainRealLicense(JL_BluetoothRcspCommunication.this.mJlLicense, str3, new IActionListener<LicenseResponse>() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.57.1
                            @Override // com.jieli.jl_http.interfaces.IActionListener
                            public void onSuccess(LicenseResponse licenseResponse) {
                                JL_BluetoothRcspCommunication.this.serverLicense = JL_BluetoothRcspCommunication.this.getRealLicense(licenseResponse);
                                if (JL_BluetoothRcspCommunication.this.deviceLicense == null || JL_BluetoothRcspCommunication.this.deviceLicense.length() <= 0) {
                                    JL_BluetoothRcspCommunication.this.sendLicenseToDevice(JL_BluetoothRcspCommunication.this.serverLicense);
                                    JL_BluetoothRcspCommunication.this.notifyDeviceLicense(JL_BluetoothRcspCommunication.this.serverLicense);
                                    JL_BluetoothRcspCommunication.this.clearLicenseVaule();
                                } else if (JL_BluetoothRcspCommunication.this.deviceLicense.equals(JL_BluetoothRcspCommunication.this.serverLicense)) {
                                    JL_BluetoothRcspCommunication.this.sendLicenseToDevice(JL_BluetoothRcspCommunication.this.serverLicense);
                                    JL_BluetoothRcspCommunication.this.notifyDeviceLicense(JL_BluetoothRcspCommunication.this.serverLicense);
                                    JL_BluetoothRcspCommunication.this.clearLicenseVaule();
                                } else {
                                    HttpClient.getInstance(JL_BluetoothRcspCommunication.this.mContext).notifyServerLicenseNotMatch(JL_BluetoothRcspCommunication.this.mJlLicense, JL_BluetoothRcspCommunication.this.licenseToken, JL_BluetoothRcspCommunication.this.deviceLicense, JL_BluetoothRcspCommunication.this.serverLicense, new IActionListener<String>() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.57.1.1
                                        @Override // com.jieli.jl_http.interfaces.IActionListener
                                        public void onError(int i, String str4) {
                                        }

                                        @Override // com.jieli.jl_http.interfaces.IActionListener
                                        public void onSuccess(String str4) {
                                        }
                                    });
                                    JL_BluetoothRcspCommunication.this.notifyDeviceLicenseErrorEvent(1006, HttpCode.translateErrorMsg(1006));
                                }
                            }

                            @Override // com.jieli.jl_http.interfaces.IActionListener
                            public void onError(int i, String str4) {
                                JL_BluetoothRcspCommunication.this.notifyDeviceLicenseErrorEvent(i, str4);
                            }
                        });
                    }

                    @Override // com.jieli.jl_http.interfaces.IActionListener
                    public void onError(int i, String str3) {
                        JL_BluetoothRcspCommunication.this.notifyDeviceLicenseErrorEvent(i, str3);
                    }
                });
                return;
            } else {
                notifyDeviceLicenseErrorEvent(1001, HttpCode.translateErrorMsg(1001));
                return;
            }
        }
        notifyDeviceLicenseErrorEvent(1001, HttpCode.translateErrorMsg(1001));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendLicenseToDevice(final String str) {
        if (str == null || str.length() <= 0) {
            return;
        }
        int length = str.length();
        byte[] bytes = "LICE".getBytes();
        byte[] bArrInt2byte2 = CHexConver.int2byte2(length);
        byte[] bArr = new byte[length + 8];
        System.arraycopy(bytes, 0, bArr, 0, 4);
        System.arraycopy(bArrInt2byte2, 0, bArr, 6, 2);
        System.arraycopy(str.getBytes(), 0, bArr, 8, length);
        sendCommandToDevice(new byte[]{-102, 0, 0}, bArr, new JL_BluetoothRcspRespond() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication.58
            @Override // com.jieli.bluetooth.rcsp.JL_BluetoothRcspRespond
            public void onRespond(int i, int i2) {
                super.onRespond(i, i2);
                if (i == 5) {
                    JL_BluetoothRcspCommunication.this.sendLicenseToDevice(str);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearLicenseVaule() {
        this.mJlLicense = null;
        this.deviceLicense = null;
        this.licenseToken = null;
        this.serverLicense = null;
    }
}
