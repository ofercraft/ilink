package com.jwtian.bluetooth.ble.service;

import android.app.Service;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.util.Log;
import com.jwtian.bluetooth.ble.sensor.TiSensor;
import com.jwtian.bluetooth.ble.sensor.TiSensors;
import com.jwtian.smartbt.SmartBT;
import java.util.List;

/* loaded from: classes.dex */
public class BleService extends Service {
    public static final String ACTION_DATA_AVAILABLE;
    public static final String ACTION_GATT_CONNECTED;
    public static final String ACTION_GATT_DISCONNECTED;
    public static final String ACTION_GATT_SERVICES_DISCOVERED;
    public static final String ACTION_RSSI;
    private static final boolean D = true;
    public static final String EXTRA_CHARACTERISTIC_UUID;
    public static final String EXTRA_DATA;
    public static final String EXTRA_SERVICE_UUID;
    public static final String EXTRA_TEXT;
    private static final String INTENT_PREFIX;
    private static final int STATE_CONNECTED = 2;
    private static final int STATE_CONNECTING = 1;
    private static final int STATE_DISCONNECTED = 0;
    private static final String TAG = "BleService";
    private BluetoothAdapter adapter;
    private SmartBT app;
    private BluetoothManager bluetoothManager;
    private String deviceAddress;
    private BluetoothGatt gatt;
    private int connectionState = 0;
    private int reconnetcnt = 0;
    private final BluetoothGattExecutor executor = new BluetoothGattExecutor() { // from class: com.jwtian.bluetooth.ble.service.BleService.1
        @Override // com.jwtian.bluetooth.ble.service.BluetoothGattExecutor, android.bluetooth.BluetoothGattCallback
        public void onConnectionStateChange(BluetoothGatt bluetoothGatt, int i, int i2) {
            super.onConnectionStateChange(bluetoothGatt, i, i2);
            Log.i(BleService.TAG, "Connected to GATT server status: " + i);
            if (i2 == 2) {
                String str = BleService.ACTION_GATT_CONNECTED;
                BleService.this.connectionState = 2;
                BleService.this.broadcastUpdate(str);
                Log.i(BleService.TAG, "Connected to GATT server.");
                Log.i(BleService.TAG, "Attempting to start service discovery:" + BleService.this.gatt.discoverServices());
                return;
            }
            if (i2 == 0) {
                String str2 = BleService.ACTION_GATT_DISCONNECTED;
                BleService.this.connectionState = 0;
                if (bluetoothGatt == null) {
                    return;
                }
                Log.w(BleService.TAG, "close");
                bluetoothGatt.close();
                bluetoothGatt.disconnect();
                if (BleService.this.reconnetcnt == 0) {
                    BleService.this.broadcastUpdate(str2);
                    Log.i(BleService.TAG, "Disconnected from GATT server.");
                    return;
                } else {
                    BleService.this.reconnect();
                    return;
                }
            }
            String str3 = BleService.ACTION_GATT_DISCONNECTED;
            BleService.this.connectionState = 0;
            BleService.this.reconnetcnt = 0;
            Log.i(BleService.TAG, "Disconnected from GATT server1111111.");
            BleService.this.broadcastUpdate(str3);
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onServicesDiscovered(BluetoothGatt bluetoothGatt, int i) {
            super.onServicesDiscovered(bluetoothGatt, i);
            if (i == 0) {
                BleService.this.broadcastUpdate(BleService.ACTION_GATT_SERVICES_DISCOVERED);
                return;
            }
            Log.w(BleService.TAG, "onServicesDiscovered received: " + i);
        }

        @Override // com.jwtian.bluetooth.ble.service.BluetoothGattExecutor, android.bluetooth.BluetoothGattCallback
        public void onCharacteristicRead(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic bluetoothGattCharacteristic, int i) {
            super.onCharacteristicRead(bluetoothGatt, bluetoothGattCharacteristic, i);
            if (i == 0) {
                TiSensor<?> sensor = TiSensors.getSensor(bluetoothGattCharacteristic.getService().getUuid().toString());
                if (sensor == null || !sensor.onCharacteristicRead(bluetoothGattCharacteristic)) {
                    BleService.this.broadcastUpdate(BleService.ACTION_DATA_AVAILABLE, bluetoothGattCharacteristic);
                }
            }
        }

        @Override // com.jwtian.bluetooth.ble.service.BluetoothGattExecutor, android.bluetooth.BluetoothGattCallback
        public void onCharacteristicChanged(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic bluetoothGattCharacteristic) {
            super.onCharacteristicChanged(bluetoothGatt, bluetoothGattCharacteristic);
            BleService.this.broadcastUpdate(BleService.ACTION_DATA_AVAILABLE, bluetoothGattCharacteristic);
        }

        @Override // com.jwtian.bluetooth.ble.service.BluetoothGattExecutor, android.bluetooth.BluetoothGattCallback
        public void onReadRemoteRssi(BluetoothGatt bluetoothGatt, int i, int i2) {
            super.onReadRemoteRssi(bluetoothGatt, i, i2);
            if (i2 == 0) {
                Log.i("info", "rssi->>" + i);
                Intent intent = new Intent(BleService.ACTION_DATA_AVAILABLE);
                intent.putExtra(BleService.EXTRA_TEXT, Integer.toString(i));
                BleService.this.sendBroadcast(intent);
            }
        }
    };
    private final IBinder mBinder = new LocalBinder();

    static {
        String name = BleService.class.getPackage().getName();
        INTENT_PREFIX = name;
        ACTION_GATT_CONNECTED = name + ".ACTION_GATT_CONNECTED";
        ACTION_GATT_DISCONNECTED = name + ".ACTION_GATT_DISCONNECTED";
        ACTION_GATT_SERVICES_DISCOVERED = name + ".ACTION_GATT_SERVICES_DISCOVERED";
        ACTION_DATA_AVAILABLE = name + ".ACTION_DATA_AVAILABLE";
        EXTRA_SERVICE_UUID = name + ".EXTRA_SERVICE_UUID";
        EXTRA_CHARACTERISTIC_UUID = name + ".EXTRA_CHARACTERISTIC_UUI";
        EXTRA_DATA = name + ".EXTRA_DATA";
        EXTRA_TEXT = name + ".EXTRA_TEXT";
        ACTION_RSSI = name + ".ACTION_RSSI";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void broadcastUpdate(String str) {
        sendBroadcast(new Intent(str));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void broadcastUpdate(String str, BluetoothGattCharacteristic bluetoothGattCharacteristic) {
        Intent intent = new Intent(str);
        intent.putExtra(EXTRA_SERVICE_UUID, bluetoothGattCharacteristic.getService().getUuid().toString());
        intent.putExtra(EXTRA_CHARACTERISTIC_UUID, bluetoothGattCharacteristic.getUuid().toString());
        Log.d(TAG, "action555555: " + str);
        if (TiSensors.getSensor(bluetoothGattCharacteristic.getService().getUuid().toString()) != null) {
            intent.putExtra(EXTRA_DATA, bluetoothGattCharacteristic.getValue());
        } else {
            byte[] value = bluetoothGattCharacteristic.getValue();
            if (value != null && value.length > 0) {
                StringBuilder sb = new StringBuilder(value.length);
                for (byte b : value) {
                    sb.append(String.format("%02X ", Byte.valueOf(b)));
                }
                intent.putExtra(EXTRA_TEXT, new String(value) + "\n" + sb.toString());
            }
        }
        sendBroadcast(intent);
    }

    public class LocalBinder extends Binder {
        public LocalBinder() {
        }

        public BleService getService() {
            return BleService.this;
        }
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return this.mBinder;
    }

    @Override // android.app.Service
    public boolean onUnbind(Intent intent) {
        close();
        return super.onUnbind(intent);
    }

    public boolean initialize() {
        if (this.bluetoothManager == null) {
            BluetoothManager bluetoothManager = (BluetoothManager) getSystemService("bluetooth");
            this.bluetoothManager = bluetoothManager;
            if (bluetoothManager == null) {
                Log.e(TAG, "Unable to initialize BluetoothManager.");
                return false;
            }
        }
        BluetoothAdapter adapter = this.bluetoothManager.getAdapter();
        this.adapter = adapter;
        if (adapter != null) {
            return true;
        }
        Log.e(TAG, "Unable to obtain a BluetoothAdapter.");
        return false;
    }

    public boolean connect(String str) {
        if (this.adapter == null || str == null) {
            Log.i(TAG, "BluetoothAdapter not initialized or unspecified address.");
            return false;
        }
        String str2 = this.deviceAddress;
        if (str2 != null && str.equals(str2) && this.gatt != null) {
            String str3 = TAG;
            Log.i(str3, "Trying to use an existing BluetoothGatt for connection.");
            if (this.gatt.connect()) {
                Log.i(str3, "connectionState = STATE_CONNECTING");
                this.connectionState = 1;
                return true;
            }
            Log.i(str3, "connectionState = false");
            return false;
        }
        BluetoothDevice remoteDevice = this.adapter.getRemoteDevice(str);
        if (remoteDevice == null) {
            Log.i(TAG, "Device not found.  Unable to connect.");
            return false;
        }
        this.gatt = remoteDevice.connectGatt(this, false, this.executor, 2);
        Log.i(TAG, "Trying to create a new connection.");
        this.reconnetcnt = 2;
        this.deviceAddress = str;
        this.connectionState = 1;
        return true;
    }

    public boolean reconnect() {
        BluetoothAdapter bluetoothAdapter = this.adapter;
        if (bluetoothAdapter == null) {
            Log.i(TAG, "BluetoothAdapter not initialized or unspecified address.");
            return false;
        }
        BluetoothDevice remoteDevice = bluetoothAdapter.getRemoteDevice(this.deviceAddress);
        if (remoteDevice == null) {
            Log.i(TAG, "Device not found.  Unable to connect.");
            return false;
        }
        this.gatt = remoteDevice.connectGatt(this, false, this.executor, 2);
        Log.i(TAG, "reconnet to create a new connection.");
        this.reconnetcnt--;
        this.connectionState = 1;
        return true;
    }

    public void disconnect() {
        if (this.adapter == null || this.gatt == null) {
            Log.w(TAG, "BluetoothAdapter not initialized");
        } else {
            Log.w(TAG, "disconnect");
            this.gatt.disconnect();
        }
    }

    public void close() {
        if (this.gatt == null) {
            return;
        }
        Log.w(TAG, "close");
        this.gatt.close();
        this.gatt = null;
    }

    public void readCharacteristic(BluetoothGattCharacteristic bluetoothGattCharacteristic) {
        if (this.adapter == null || this.gatt == null) {
            Log.w(TAG, "BluetoothAdapter not initialized");
        } else {
            Log.w(TAG, "readCharacteristic");
            this.gatt.readCharacteristic(bluetoothGattCharacteristic);
        }
    }

    public void writeCharacteristic(BluetoothGattCharacteristic bluetoothGattCharacteristic) {
        if (this.adapter == null || this.gatt == null) {
            Log.w(TAG, "BluetoothAdapter not initialized");
        } else {
            Log.w(TAG, "writeCharacteristic");
            this.gatt.writeCharacteristic(bluetoothGattCharacteristic);
        }
    }

    public boolean readRemoteRssi() {
        if (this.adapter == null || this.gatt == null) {
            Log.w(TAG, "BluetoothAdapter not initialized");
            return false;
        }
        Log.w(TAG, "readRemoteRssi");
        return this.gatt.readRemoteRssi();
    }

    public void updateSensor(TiSensor<?> tiSensor) {
        if (tiSensor == null) {
            return;
        }
        if (this.adapter == null || this.gatt == null) {
            Log.w(TAG, "BluetoothAdapter not initialized");
            return;
        }
        Log.w(TAG, "updateSensor");
        this.executor.update(tiSensor);
        this.executor.execute(this.gatt);
    }

    public void readSensor(TiSensor<?> tiSensor) {
        if (tiSensor == null) {
            return;
        }
        if (this.adapter == null || this.gatt == null) {
            Log.w(TAG, "BluetoothAdapter not initialized");
            return;
        }
        Log.w(TAG, "readSensor");
        this.executor.read(tiSensor);
        this.executor.execute(this.gatt);
    }

    public void enableSensor(TiSensor<?> tiSensor, boolean z) {
        if (tiSensor == null) {
            return;
        }
        if (this.adapter == null || this.gatt == null) {
            Log.w(TAG, "BluetoothAdapter not initialized");
            return;
        }
        Log.w(TAG, "enableSensor");
        this.executor.enable(tiSensor, z);
        this.executor.execute(this.gatt);
    }

    public List<BluetoothGattService> getSupportedGattServices() {
        BluetoothGatt bluetoothGatt = this.gatt;
        if (bluetoothGatt == null) {
            return null;
        }
        return bluetoothGatt.getServices();
    }
}
