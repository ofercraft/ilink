package com.jieli.bluetooth.rcsp;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGattService;
import android.content.Context;
import java.util.List;
import java.util.UUID;

/* loaded from: classes.dex */
class JL_BluetoothRcspConnection extends JL_BluetoothRcspBase {
    boolean isConnecting;
    private int mBleNotificationCount;
    BluetoothDevice mConnectedDevice;
    BluetoothDevice mCurrentDevice;
    boolean mSpeexModeEnabled;

    int startCertifying(BluetoothDevice bluetoothDevice) {
        return 109;
    }

    static /* synthetic */ int access$008(JL_BluetoothRcspConnection jL_BluetoothRcspConnection) {
        int i = jL_BluetoothRcspConnection.mBleNotificationCount;
        jL_BluetoothRcspConnection.mBleNotificationCount = i + 1;
        return i;
    }

    public JL_BluetoothRcspConnection(Context context) {
        super(context);
        this.mSpeexModeEnabled = true;
        this.isConnecting = false;
    }

    @Override // com.jieli.bluetooth.rcsp.JL_BluetoothRcspBase, com.jieli.bluetooth.rcsp.JL_BluetoothRcspError, com.jieli.bluetooth.JL_Bluetooth, com.jieli.bluetooth.JL_BluetoothSpp, com.jieli.bluetooth.JL_BluetoothBreProfiles, com.jieli.bluetooth.JL_BluetoothBleConnect, com.jieli.bluetooth.JL_BluetoothPair, com.jieli.bluetooth.JL_BluetoothDiscovery, com.jieli.bluetooth.JL_BluetoothAdapter, com.jieli.bluetooth.JL_BluetoothBase
    protected void finalize() throws Throwable {
        super.finalize();
    }

    public BluetoothDevice getConnectedDevice() {
        return this.mConnectedDevice;
    }

    public synchronized int disconnectFromDevice(BluetoothDevice bluetoothDevice) {
        int iDisconnectBLEDevice;
        if (!deviceEquals(this.mCurrentDevice, bluetoothDevice)) {
            return 113;
        }
        synchronized (this) {
            int type = bluetoothDevice.getType();
            if (type == 2 || type == 3) {
                iDisconnectBLEDevice = disconnectBLEDevice(bluetoothDevice);
            } else {
                iDisconnectBLEDevice = disconnectSPPDevice(bluetoothDevice);
            }
        }
        return iDisconnectBLEDevice;
    }

    public boolean isConnecting() {
        return this.mCurrentDevice != null && this.isConnecting;
    }

    public BluetoothDevice getConnectingDevice() {
        if (this.isConnecting) {
            return this.mCurrentDevice;
        }
        return null;
    }

    public boolean isConnectingDevice(BluetoothDevice bluetoothDevice) {
        return bluetoothDevice != null && this.mCurrentDevice != null && isConnecting() && bluetoothDevice.getAddress().equals(this.mCurrentDevice.getAddress());
    }

    public synchronized int connectToDevice(BluetoothDevice bluetoothDevice) {
        int iConnectBLEDevice;
        synchronized (this) {
            BluetoothDevice bluetoothDevice2 = this.mCurrentDevice;
            if (bluetoothDevice2 != null) {
                if (bluetoothDevice2.getAddress().equals(bluetoothDevice.getAddress())) {
                    return 112;
                }
                disconnectFromDevice(this.mCurrentDevice);
            }
            if (this.mConnectedDevice != null) {
                return 107;
            }
            this.isConnecting = true;
            this.mCurrentDevice = bluetoothDevice;
            int type = bluetoothDevice.getType();
            if (type == 2 || type == 3) {
                iConnectBLEDevice = connectBLEDevice(bluetoothDevice);
            } else if (!isPaired(bluetoothDevice)) {
                iConnectBLEDevice = pair(bluetoothDevice);
            } else {
                onBondStatus(bluetoothDevice, 12);
                iConnectBLEDevice = 0;
            }
            if (iConnectBLEDevice != 0 && 107 != iConnectBLEDevice) {
                this.mCurrentDevice = null;
            }
            return 0;
        }
    }

    @Override // com.jieli.bluetooth.JL_Bluetooth, com.jieli.bluetooth.JL_BluetoothBase
    public void onBondStatus(BluetoothDevice bluetoothDevice, int i) {
        int iConnectSPPDevice;
        super.onBondStatus(bluetoothDevice, i);
        if (12 == i && this.isConnecting && deviceEquals(bluetoothDevice, this.mCurrentDevice) && (iConnectSPPDevice = connectSPPDevice(bluetoothDevice)) != 0 && 107 != iConnectSPPDevice) {
            this.mCurrentDevice = null;
            onDeviceConnection(bluetoothDevice, 1);
        }
    }

    @Override // com.jieli.bluetooth.JL_Bluetooth, com.jieli.bluetooth.JL_BluetoothBase
    public void onSerialCommConnection(BluetoothDevice bluetoothDevice, int i) {
        super.onSerialCommConnection(bluetoothDevice, i);
        BluetoothDevice bluetoothDevice2 = this.mCurrentDevice;
        if (bluetoothDevice2 == null || !deviceEquals(bluetoothDevice2, bluetoothDevice) || 3 == i) {
            return;
        }
        if (i == 0) {
            this.mConnectedDevice = bluetoothDevice;
        } else {
            this.mConnectedDevice = null;
            this.mCurrentDevice = null;
        }
        if (i == 0) {
            if (startCertifying(bluetoothDevice) != 0) {
                disconnectSPPDevice(bluetoothDevice);
                return;
            }
            return;
        }
        onDeviceConnection(bluetoothDevice, i);
    }

    @Override // com.jieli.bluetooth.JL_Bluetooth, com.jieli.bluetooth.JL_BluetoothBase
    public void onBleConnection(final BluetoothDevice bluetoothDevice, int i) {
        super.onBleConnection(bluetoothDevice, i);
        BluetoothDevice bluetoothDevice2 = this.mCurrentDevice;
        if (bluetoothDevice2 == null || !deviceEquals(bluetoothDevice2, bluetoothDevice) || 3 == i) {
            return;
        }
        if (i != 0) {
            this.mConnectedDevice = null;
            this.mCurrentDevice = null;
            onDeviceConnection(bluetoothDevice, i);
            return;
        }
        this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspConnection.1
            @Override // java.lang.Runnable
            public void run() {
                JL_BluetoothRcspConnection.this.discoverBLEDeviceServices(bluetoothDevice);
            }
        });
    }

    @Override // com.jieli.bluetooth.JL_Bluetooth, com.jieli.bluetooth.JL_BluetoothBase
    public void onBleServiceDiscovery(final BluetoothDevice bluetoothDevice, int i, List<BluetoothGattService> list) {
        super.onBleServiceDiscovery(bluetoothDevice, i, list);
        BluetoothDevice bluetoothDevice2 = this.mCurrentDevice;
        if (bluetoothDevice2 != null && deviceEquals(bluetoothDevice2, bluetoothDevice)) {
            boolean z = false;
            for (BluetoothGattService bluetoothGattService : list) {
                if (bluetoothGattService.getUuid().equals(this.UUID_SERVICE) && bluetoothGattService.getCharacteristic(this.UUID_WRITE) != null && bluetoothGattService.getCharacteristic(this.UUID_NOTIFICATION) != null && bluetoothGattService.getCharacteristic(this.UUID_WRITE_AUTH) != null && bluetoothGattService.getCharacteristic(this.UUID_NOTIFICATION_AUTH) != null && (!this.mSpeexModeEnabled || bluetoothGattService.getCharacteristic(this.UUID_NOTIFICATION_SPEEX) != null)) {
                    z = true;
                }
            }
            if (!z) {
                disconnectBLEDevice(bluetoothDevice);
            } else {
                this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspConnection.2
                    @Override // java.lang.Runnable
                    public void run() {
                        JL_BluetoothRcspConnection.this.mBleNotificationCount = 0;
                        JL_BluetoothRcspConnection jL_BluetoothRcspConnection = JL_BluetoothRcspConnection.this;
                        int iEnableBLEDeviceNotification = jL_BluetoothRcspConnection.enableBLEDeviceNotification(bluetoothDevice, jL_BluetoothRcspConnection.UUID_SERVICE, JL_BluetoothRcspConnection.this.UUID_NOTIFICATION);
                        JL_BluetoothRcspConnection.this.log("rcsp  notify", " enable notify---" + iEnableBLEDeviceNotification);
                        if (iEnableBLEDeviceNotification != 0) {
                            JL_BluetoothRcspConnection.this.disconnectBLEDevice(bluetoothDevice);
                        }
                    }
                });
            }
        }
    }

    @Override // com.jieli.bluetooth.JL_Bluetooth, com.jieli.bluetooth.JL_BluetoothBase
    public void onBleNotificationStatus(final BluetoothDevice bluetoothDevice, UUID uuid, final UUID uuid2, boolean z) {
        super.onBleNotificationStatus(bluetoothDevice, uuid, uuid2, z);
        if (bluetoothDevice.getAddress().equals(this.mCurrentDevice.getAddress())) {
            if (!z) {
                this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspConnection.3
                    @Override // java.lang.Runnable
                    public void run() {
                        if (JL_BluetoothRcspConnection.access$008(JL_BluetoothRcspConnection.this) < 5) {
                            JL_BluetoothRcspConnection jL_BluetoothRcspConnection = JL_BluetoothRcspConnection.this;
                            if (jL_BluetoothRcspConnection.enableBLEDeviceNotification(bluetoothDevice, jL_BluetoothRcspConnection.UUID_SERVICE, uuid2) != 0) {
                                JL_BluetoothRcspConnection.this.disconnectBLEDevice(bluetoothDevice);
                                return;
                            }
                            return;
                        }
                        JL_BluetoothRcspConnection.this.disconnectBLEDevice(bluetoothDevice);
                    }
                });
                return;
            }
            if (this.UUID_NOTIFICATION.equals(uuid2)) {
                this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspConnection.4
                    @Override // java.lang.Runnable
                    public void run() {
                        JL_BluetoothRcspConnection jL_BluetoothRcspConnection = JL_BluetoothRcspConnection.this;
                        if (jL_BluetoothRcspConnection.enableBLEDeviceNotification(bluetoothDevice, jL_BluetoothRcspConnection.UUID_SERVICE, JL_BluetoothRcspConnection.this.UUID_NOTIFICATION_AUTH) != 0) {
                            JL_BluetoothRcspConnection.this.disconnectBLEDevice(bluetoothDevice);
                        }
                    }
                });
                return;
            }
            if (this.UUID_NOTIFICATION_AUTH.equals(uuid2) && this.mSpeexModeEnabled) {
                this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.rcsp.JL_BluetoothRcspConnection.5
                    @Override // java.lang.Runnable
                    public void run() {
                        JL_BluetoothRcspConnection jL_BluetoothRcspConnection = JL_BluetoothRcspConnection.this;
                        if (jL_BluetoothRcspConnection.enableBLEDeviceNotification(bluetoothDevice, jL_BluetoothRcspConnection.UUID_SERVICE, JL_BluetoothRcspConnection.this.UUID_NOTIFICATION_SPEEX) != 0) {
                            JL_BluetoothRcspConnection.this.disconnectBLEDevice(bluetoothDevice);
                        }
                    }
                });
            } else if ((!this.mSpeexModeEnabled || this.UUID_NOTIFICATION_SPEEX.equals(uuid2)) && startCertifying(bluetoothDevice) != 0) {
                disconnectBLEDevice(bluetoothDevice);
            }
        }
    }
}
