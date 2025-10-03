package com.jieli.bluetooth.rcsp;

import android.bluetooth.BluetoothDevice;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.util.Log;
import com.jieli.bluetooth.rcsp.JL_BluetoothRcspService;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
public class JL_BluetoothRcsp extends JL_BluetoothRcspConfig {
    public static final int SCAN_TYPE_BLE = 0;
    public static final int SCAN_TYPE_CLASSIC = 1;
    private static final String TAG = "JL_BluetoothRcsp";
    private static List<OnBluetoothRcspInstListener> mBluetoothInstListeners;
    private static JL_BluetoothRcsp mJLBluetoothRcsp;
    private static ServiceConnection mServiceConnection;
    private int mActivityStartCount;
    private int mScanType;

    public interface OnBluetoothRcspInstListener {
        void onInstantiated(JL_BluetoothRcsp jL_BluetoothRcsp);
    }

    @Override // com.jieli.bluetooth.rcsp.JL_BluetoothRcspConfig
    public /* bridge */ /* synthetic */ void getFunEnableConfig(JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        super.getFunEnableConfig(jL_BluetoothRcspRespond);
    }

    @Override // com.jieli.bluetooth.rcsp.JL_BluetoothRcspPhoneMusic
    public /* bridge */ /* synthetic */ byte getPhoneMusicModeIndex() {
        return super.getPhoneMusicModeIndex();
    }

    @Override // com.jieli.bluetooth.rcsp.JL_BluetoothRcspConfig, com.jieli.bluetooth.rcsp.JL_BluetoothRCSPAlarm, com.jieli.bluetooth.rcsp.JL_BluetoothRcspDeviceRes, com.jieli.bluetooth.rcsp.JL_BluetoothUpdateMode, com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication, com.jieli.bluetooth.rcsp.JL_BluetoothRcspBase
    public /* bridge */ /* synthetic */ void onDeviceConnection(BluetoothDevice bluetoothDevice, int i) {
        super.onDeviceConnection(bluetoothDevice, i);
    }

    @Override // com.jieli.bluetooth.rcsp.JL_BluetoothRcspPhoneMusic
    public /* bridge */ /* synthetic */ int setPhoneMusicModeIndex(byte b) {
        return super.setPhoneMusicModeIndex(b);
    }

    static {
        System.loadLibrary("jlbluetooth");
        mBluetoothInstListeners = new ArrayList();
        mServiceConnection = new ServiceConnection() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcsp.1
            @Override // android.content.ServiceConnection
            public void onServiceDisconnected(ComponentName componentName) {
            }

            @Override // android.content.ServiceConnection
            public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
                JL_BluetoothRcsp unused = JL_BluetoothRcsp.mJLBluetoothRcsp = ((JL_BluetoothRcspService.LocalBinder) iBinder).getService();
                Iterator it = JL_BluetoothRcsp.mBluetoothInstListeners.iterator();
                while (it.hasNext()) {
                    ((OnBluetoothRcspInstListener) it.next()).onInstantiated(JL_BluetoothRcsp.mJLBluetoothRcsp);
                }
                JL_BluetoothRcsp.mBluetoothInstListeners.clear();
            }
        };
    }

    public JL_BluetoothRcsp(Context context) {
        super(context);
    }

    @Override // com.jieli.bluetooth.rcsp.JL_BluetoothRcspPhoneMusic, com.jieli.bluetooth.rcsp.JL_BluetoothRcspUsbDisk, com.jieli.bluetooth.rcsp.JL_BluetoothRcspLineIn, com.jieli.bluetooth.rcsp.JL_BluetoothRcspRadio, com.jieli.bluetooth.rcsp.JL_BluetoothRcspLight, com.jieli.bluetooth.rcsp.JL_BluetoothRcspDeviceMusic, com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication, com.jieli.bluetooth.rcsp.JL_BluetoothRcspConnection, com.jieli.bluetooth.rcsp.JL_BluetoothRcspBase, com.jieli.bluetooth.rcsp.JL_BluetoothRcspError, com.jieli.bluetooth.JL_Bluetooth, com.jieli.bluetooth.JL_BluetoothSpp, com.jieli.bluetooth.JL_BluetoothBreProfiles, com.jieli.bluetooth.JL_BluetoothBleConnect, com.jieli.bluetooth.JL_BluetoothPair, com.jieli.bluetooth.JL_BluetoothDiscovery, com.jieli.bluetooth.JL_BluetoothAdapter, com.jieli.bluetooth.JL_BluetoothBase
    protected void finalize() throws Throwable {
        super.finalize();
    }

    public static synchronized JL_BluetoothRcsp instantiate(Context context) {
        JL_BluetoothRcsp jL_BluetoothRcsp = mJLBluetoothRcsp;
        if (jL_BluetoothRcsp != null) {
            return jL_BluetoothRcsp;
        }
        mJLBluetoothRcsp = new JL_BluetoothRcsp(context);
        Log.e(TAG, "----------------create rcsp" + mJLBluetoothRcsp);
        return mJLBluetoothRcsp;
    }

    public static synchronized int instantiate(Context context, OnBluetoothRcspInstListener onBluetoothRcspInstListener) {
        JL_BluetoothRcsp jL_BluetoothRcsp = mJLBluetoothRcsp;
        if (jL_BluetoothRcsp != null) {
            onBluetoothRcspInstListener.onInstantiated(jL_BluetoothRcsp);
            return 0;
        }
        Intent intent = new Intent(context, (Class<?>) JL_BluetoothRcspService.class);
        context.startService(intent);
        boolean zBindService = context.bindService(intent, mServiceConnection, 1);
        if (!zBindService) {
            Log.e(TAG, "instantiate: " + String.valueOf(zBindService) + " = bindService");
            return 1;
        }
        mBluetoothInstListeners.add(onBluetoothRcspInstListener);
        return 0;
    }

    public int getScanType() {
        return this.mScanType;
    }

    public int setScanType(int i) {
        if (i != 0 && 1 != i) {
            return 111;
        }
        this.mScanType = i;
        return 0;
    }

    public int startScan() {
        int i = this.mScanType;
        if (i == 0) {
            return startBLEScan();
        }
        if (1 == i) {
            return startDeviceScan();
        }
        return 102;
    }

    public int stopScan() {
        int i = this.mScanType;
        if (i == 0) {
            return stopBLEScan();
        }
        if (1 == i) {
            return stopDeviceScan();
        }
        return 102;
    }

    @Override // com.jieli.bluetooth.JL_Bluetooth, com.jieli.bluetooth.JL_BluetoothDiscovery
    public boolean isScanning() {
        int i = this.mScanType;
        if (i == 0) {
            return isBleScanning();
        }
        if (1 == i) {
            return isDeviceScanning();
        }
        return false;
    }

    public void onStart() {
        int i = this.mActivityStartCount + 1;
        this.mActivityStartCount = i;
        if (1 != i || getConnectedDevice() == null) {
            return;
        }
        setDeviceInquireTimeInterval(500);
    }

    public void onStop() {
        int i = this.mActivityStartCount - 1;
        this.mActivityStartCount = i;
        if (i == 0) {
            setDeviceInquireTimeInterval(0);
        }
    }

    public int addVolume(JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        return sendCommandToDevice(new byte[]{JL_BluetoothRcspBase.JL_COMMAND_VOLUME_ADD, 1}, jL_BluetoothRcspRespond);
    }

    public int subVolume(JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        return sendCommandToDevice(new byte[]{JL_BluetoothRcspBase.JL_COMMAND_VOLUME_SUB, 1}, jL_BluetoothRcspRespond);
    }

    public int setVolume(int i, JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        return sendCommandToDevice(new byte[]{JL_BluetoothRcspBase.JL_COMMAND_VOLUME_SET, (byte) i}, jL_BluetoothRcspRespond);
    }

    public int selectEQ(byte b, JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        return sendCommandToDevice(new byte[]{JL_BluetoothRcspBase.JL_COMMAND_EQ_CONTROL, 0, b}, jL_BluetoothRcspRespond);
    }

    public int setNextEQ(JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        return sendCommandToDevice(new byte[]{JL_BluetoothRcspBase.JL_COMMAND_EQ_CONTROL, 4}, jL_BluetoothRcspRespond);
    }

    public int resetEQ(byte b, JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        return sendCommandToDevice(new byte[]{JL_BluetoothRcspBase.JL_COMMAND_EQ_CONTROL, 3, b}, jL_BluetoothRcspRespond);
    }

    public int saveEQ(JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        return sendCommandToDevice(new byte[]{JL_BluetoothRcspBase.JL_COMMAND_EQ_CONTROL, 2}, jL_BluetoothRcspRespond);
    }

    public int setEQ(byte b, byte[] bArr, JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        byte[] bArr2 = new byte[bArr.length + 3];
        bArr2[0] = JL_BluetoothRcspBase.JL_COMMAND_EQ_CONTROL;
        bArr2[1] = 1;
        bArr2[2] = b;
        for (int i = 0; i < bArr.length; i++) {
            bArr2[i + 3] = bArr[i];
        }
        return sendCommandToDevice(bArr2, jL_BluetoothRcspRespond);
    }

    @Override // com.jieli.bluetooth.rcsp.JL_BluetoothRcspConfig, com.jieli.bluetooth.rcsp.JL_BluetoothRcspDeviceRes, com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication
    void onDeviceModeListCallback(List<String> list) {
        super.onDeviceModeListCallback(list);
        for (int i = 0; i < getStateInfos().modeList.size(); i++) {
            String str = getStateInfos().modeList.get(i);
            if (str.equals("music.app")) {
                setDeviceMusicModeIndex((byte) i);
            } else if (str.equals("udisk.app")) {
                setUDiskModeIndex((byte) i);
            } else if (str.equals("radio.app")) {
                setRadioModeIndex((byte) i);
            } else if (str.equals("linein.app")) {
                setLineInModeIndex((byte) i);
            } else if (str.equals("light.app")) {
                setLightModeIndex((byte) i);
            } else if (str.equals("bt_case.app")) {
                setPhoneMusicModeIndex((byte) i);
            }
        }
    }

    public void callPhone(String str, JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        int iSendCommandToDevice = sendCommandToDevice(new byte[]{JL_BluetoothRcspBase.JL_COMMAND_CALL_PHONE}, str.getBytes(), jL_BluetoothRcspRespond);
        if (iSendCommandToDevice == 0 || jL_BluetoothRcspRespond == null) {
            return;
        }
        jL_BluetoothRcspRespond.onRespond(iSendCommandToDevice, -1);
    }
}
