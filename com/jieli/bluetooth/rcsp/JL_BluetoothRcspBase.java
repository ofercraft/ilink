package com.jieli.bluetooth.rcsp;

import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.os.Handler;
import android.util.Log;
import com.jieli.bluetooth.JL_BluetoothCallback;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/* loaded from: classes.dex */
class JL_BluetoothRcspBase extends JL_BluetoothRcspError {
    public static final String ATTR_DEVICE_ENABLE = "ALCF";
    public static final String ATTR_DEVICE_INFO = "PFCF";
    public static final String ATTR_DEVICE_VERS = "VERS";
    public static final byte JL_COMMAND_ALARM_MANAGER = -110;
    public static final byte JL_COMMAND_APP_NOT_MATCH = -122;
    public static final byte JL_COMMAND_CALL_PHONE = -103;
    public static final byte JL_COMMAND_DEVICE_INQUIRE = -112;
    public static final byte JL_COMMAND_ENTER_UPDATE_MODE = -107;
    public static final byte JL_COMMAND_EQ_CONTROL = -120;
    public static final byte JL_COMMAND_EQ_NEXT = 4;
    public static final byte JL_COMMAND_EQ_RESET = 3;
    public static final byte JL_COMMAND_EQ_SAVE = 2;
    public static final byte JL_COMMAND_EQ_SELECT = 0;
    public static final byte JL_COMMAND_EQ_SET = 1;
    public static final byte JL_COMMAND_FILE_BROWSE = -104;
    public static final byte JL_COMMAND_FIRMWARE_UPDATE = -118;
    static final byte JL_COMMAND_GET_DEVICE_LICE = -109;
    public static final byte JL_COMMAND_LIGHT_POINT_SET = -119;
    public static final byte JL_COMMAND_MODE_GET = -123;
    public static final byte JL_COMMAND_MODE_SET = -124;
    public static final byte JL_COMMAND_REQUEST_DEVICE_INDETIFINE = -107;
    public static final byte JL_COMMAND_REQUEST_FIRMWARE_VERSION = -108;
    public static final byte JL_COMMAND_REQUEST_FUN_ENABLE_CONFIG = -105;
    public static final byte JL_COMMAND_REQUEST_FUN_INFO_CONFIG = -106;
    public static final byte JL_COMMAND_SUB_MOD = 1;
    public static final byte JL_COMMAND_SYN_APP_PLATFORM = -88;
    public static final byte JL_COMMAND_TIME_OUT = -121;
    public static final byte JL_COMMAND_VERSION_GET = -128;
    public static final byte JL_COMMAND_VOLUME_ADD = -127;
    public static final byte JL_COMMAND_VOLUME_SET = -125;
    public static final byte JL_COMMAND_VOLUME_SUB = -126;
    private final String TAG;
    UUID UUID_NOTIFICATION;
    UUID UUID_NOTIFICATION_AUTH;
    UUID UUID_NOTIFICATION_SPEEX;
    UUID UUID_SERVICE;
    UUID UUID_SERVICE_NOTIFICATION_UPDATE;
    UUID UUID_SERVICE_UPDATE;
    UUID UUID_WRITE;
    UUID UUID_WRITE_AUTH;
    UUID UUID_WRITE_UPDATE;
    List<JL_BluetoothRcspCallback> mCallbackList;
    BluetoothDevice mConnectedDevice;
    byte mCurrentDeviceMode;
    Handler mHandler;
    public static final int ATTR_MODE_NUMBER = ATTR("MODN");
    public static final int ATTR_MODE_NAMES = ATTR("MODI");
    public static final int ATTR_TOTAL_FILES = ATTR("TOTF");
    public static final int ATTR_CURRENT_FILE_INDEX = ATTR("CURF");
    public static final int ATTR_FILE_NAME = ATTR("FILN");
    public static final int ATTR_TOTAL_TIME = ATTR("TOTT");
    public static final int ATTR_START_TIME = ATTR("SATT");
    public static final int ATTR_CURRENT_TIME = ATTR("CURT");
    public static final int ATTR_SAMPLING_RATE = ATTR("SART");
    public static final int ATTR_BIT_RATE = ATTR("BTRT");
    public static final int ATTR_CHANNEL = ATTR("CHAL");
    public static final int ATTR_MAX_VOLUME = ATTR("MVOL");
    public static final int ATTR_CURRENT_VOLUME = ATTR("CVOL");
    public static final int ATTR_DEVICE_TOTAL_NUMBER = ATTR("MDEV");
    public static final int ATTR_CURRENT_DEVICE = ATTR("CDEV");
    public static final int ATTR_DEVICE_NAME = ATTR("DEVN");
    public static final int ATTR_EQ_SL = ATTR("EQSL");
    public static final int ATTR_EQ_VALUE = ATTR("EQVL");
    public static final int ATTR_CURRENT_EQ = ATTR("EQCU");
    public static final int ATTR_FM_TOTAL_CHANNEL = ATTR("FMTF");
    public static final int ATTR_FM_CURRENT_CHANNEL = ATTR("FMCF");
    public static final int ATTR_FM_CURRENT_FREQ_POINT = ATTR("FMCP");
    public static final int ATTR_PATH = ATTR("PATH");
    public static final int ATTR_FILE_TYPE = ATTR("FITP");
    public static final int ATTR_REQUEST_JLID = ATTR("JLID");
    public static final int ATTR_LIGHT_MODE = ATTR("LMOD");
    public static final int ATTR_LIGHT_BRIGHTNESS = ATTR("LBRI");
    public static final int ATTR_LIGHT_EFFECTS = ATTR("LEFF");
    public static final int ATTR_LIGHT_WHITE = ATTR("LWHI");
    public static final int ATTR_LIGHT_RED = ATTR("LRED");
    public static final int ATTR_LIGHT_GREEN = ATTR("LGRR");
    public static final int ATTR_LIGHT_BLUE = ATTR("LBLU");
    public static final int ATTR_LIGHT_SCENE_MODE = ATTR("LSCE");
    public static final int ATTR_LIGHT_BLINK = ATTR("LBLK");
    public static final int ATTR_CURRENT_PLAY_TIME = ATTR("CURT");
    public static final int ATTR_CURRENT_PLAY_STAT = ATTR("PLST");
    public static final int ATTR_FILE_CLUSTER_NUM = ATTR("CLUS");
    public static final int ATTR_PLAY_MODE = ATTR("PLMD");
    public static final int ATTR_PLAY_CURRENT_MODE = ATTR("PLCU");
    public static final String USER_FRAME = "USER";
    public static final int ATTR_USER = ATTR(USER_FRAME);
    public static final int ATTR_FIRMWARE_VERSION = ATTR("VERN");

    public JL_BluetoothRcspBase(Context context) {
        super(context);
        this.TAG = getClass().getSimpleName();
        this.UUID_SERVICE = UUID.fromString("0000AE00-0000-1000-8000-00805F9B34FB");
        this.UUID_WRITE = UUID.fromString("0000AE01-0000-1000-8000-00805F9B34FB");
        this.UUID_NOTIFICATION = UUID.fromString("0000AE02-0000-1000-8000-00805F9B34FB");
        this.UUID_WRITE_AUTH = UUID.fromString("0000AE03-0000-1000-8000-00805F9B34FB");
        this.UUID_NOTIFICATION_AUTH = UUID.fromString("0000AE04-0000-1000-8000-00805F9B34FB");
        this.UUID_NOTIFICATION_SPEEX = UUID.fromString("0000AE06-0000-1000-8000-00805F9B34FB");
        this.UUID_SERVICE_UPDATE = UUID.fromString("00001530-1212-EFDE-1523-785FEABCD123");
        this.UUID_SERVICE_NOTIFICATION_UPDATE = UUID.fromString("00001531-1212-EFDE-1523-785FEABCD123");
        this.UUID_WRITE_UPDATE = UUID.fromString("00001532-1212-EFDE-1523-785FEABCD123");
        this.mHandler = new Handler();
        this.mCurrentDeviceMode = (byte) -1;
        this.mCallbackList = new ArrayList();
    }

    @Override // com.jieli.bluetooth.rcsp.JL_BluetoothRcspError, com.jieli.bluetooth.JL_Bluetooth, com.jieli.bluetooth.JL_BluetoothSpp, com.jieli.bluetooth.JL_BluetoothBreProfiles, com.jieli.bluetooth.JL_BluetoothBleConnect, com.jieli.bluetooth.JL_BluetoothPair, com.jieli.bluetooth.JL_BluetoothDiscovery, com.jieli.bluetooth.JL_BluetoothAdapter, com.jieli.bluetooth.JL_BluetoothBase
    protected void finalize() throws Throwable {
        super.finalize();
    }

    public static int ATTR(String str) {
        if (4 != str.length()) {
            return 0;
        }
        byte[] bytes = str.getBytes();
        return (bytes[3] << 0) | (bytes[0] << 24) | 0 | (bytes[1] << 16) | (bytes[2] << 8);
    }

    public byte getCurrentDeviceMode() {
        return this.mCurrentDeviceMode;
    }

    public void setUuid(UUID uuid, UUID uuid2, UUID uuid3) {
        this.UUID_SERVICE = uuid;
        this.UUID_WRITE = uuid2;
        this.UUID_NOTIFICATION = uuid3;
    }

    public boolean registerBluetoothCallback(JL_BluetoothRcspCallback jL_BluetoothRcspCallback) {
        Log.e(this.TAG, "registerBluetoothCallback: " + jL_BluetoothRcspCallback);
        if (jL_BluetoothRcspCallback == null || this.mCallbackList.contains(jL_BluetoothRcspCallback)) {
            return false;
        }
        this.mCallbackList.add(jL_BluetoothRcspCallback);
        super.registerBluetoothCallback((JL_BluetoothCallback) jL_BluetoothRcspCallback);
        return true;
    }

    public boolean unregisterBluetoothCallback(JL_BluetoothRcspCallback jL_BluetoothRcspCallback) {
        log(this.TAG, "unregisterBluetoothCallback: " + jL_BluetoothRcspCallback);
        if (!this.mCallbackList.contains(jL_BluetoothRcspCallback)) {
            return false;
        }
        this.mCallbackList.remove(jL_BluetoothRcspCallback);
        super.unregisterBluetoothCallback((JL_BluetoothCallback) jL_BluetoothRcspCallback);
        return true;
    }

    void onDeviceConnection(final BluetoothDevice bluetoothDevice, final int i) {
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspBase.1
            @Override // java.lang.Runnable
            public void run() {
                Iterator it = new ArrayList(JL_BluetoothRcspBase.this.mCallbackList).iterator();
                while (it.hasNext()) {
                    ((JL_BluetoothRcspCallback) it.next()).onConnection(bluetoothDevice, i);
                }
            }
        });
    }

    boolean onDeviceNotificationData(byte[] bArr) {
        Iterator it = new ArrayList(this.mCallbackList).iterator();
        while (it.hasNext()) {
            if (((JL_BluetoothRcspCallback) it.next()).onDeviceDataNotification(bArr)) {
                return true;
            }
        }
        return false;
    }

    void onDeviceDataWriteStatus(final BluetoothDevice bluetoothDevice, final byte[] bArr, final int i) {
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspBase.2
            @Override // java.lang.Runnable
            public void run() {
                Iterator it = new ArrayList(JL_BluetoothRcspBase.this.mCallbackList).iterator();
                while (it.hasNext()) {
                    ((JL_BluetoothRcspCallback) it.next()).onDeviceDataWriteStatus(bluetoothDevice, bArr, i);
                }
            }
        });
    }

    boolean onDeviceCommandNotify(final byte[] bArr, final byte[] bArr2) {
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspBase.3
            @Override // java.lang.Runnable
            public void run() {
                Iterator it = new ArrayList(JL_BluetoothRcspBase.this.mCallbackList).iterator();
                while (it.hasNext() && !((JL_BluetoothRcspCallback) it.next()).onDeviceCommand(bArr, bArr2)) {
                }
            }
        });
        return false;
    }

    boolean onUpwrapDataNotify(final byte[] bArr, final byte[] bArr2) {
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspBase.4
            @Override // java.lang.Runnable
            public void run() {
                final byte[] bArr3;
                byte[] bArr4 = bArr;
                final byte b = bArr4[0];
                if (bArr4.length > 1) {
                    int length = bArr4.length - 1;
                    bArr3 = new byte[length];
                    System.arraycopy(bArr4, 1, bArr3, 0, length);
                } else {
                    bArr3 = null;
                }
                JL_BluetoothRcspBase.this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspBase.4.1
                    @Override // java.lang.Runnable
                    public void run() {
                        Iterator it = new ArrayList(JL_BluetoothRcspBase.this.mCallbackList).iterator();
                        while (it.hasNext() && !((JL_BluetoothRcspCallback) it.next()).onDeviceCommandWhitUpwrap(b, bArr3, bArr2)) {
                        }
                    }
                });
            }
        });
        return false;
    }

    void onDeviceVoiceCallback(byte[] bArr) {
        Iterator it = new ArrayList(this.mCallbackList).iterator();
        while (it.hasNext()) {
            ((JL_BluetoothRcspCallback) it.next()).onDeviceVoiceCallback(bArr);
        }
    }
}
