package com.jwtian.bluetooth.ble.sensor;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.util.Log;
import com.jwtian.bluetooth.ble.service.BluetoothGattExecutor;
import java.util.UUID;

/* loaded from: classes.dex */
public abstract class TiSensor<T> {
    private static String CHARACTERISTIC_CONFIG = "00002902-0000-1000-8000-00805f9b34fb";
    private static final String TAG = "TiSensor";
    private T data;

    public abstract String getDataString();

    public abstract String getName();

    public abstract String getNotifyUUID();

    public abstract String getReadUUID();

    public abstract String getServiceUUID();

    public abstract String getWriteUUID();

    protected byte[] getWriteValues(boolean z) {
        return new byte[]{z ? (byte) 1 : (byte) 0};
    }

    public boolean isConfigUUID(String str) {
        return false;
    }

    public boolean onCharacteristicRead(BluetoothGattCharacteristic bluetoothGattCharacteristic) {
        return false;
    }

    protected abstract T parse(BluetoothGattCharacteristic bluetoothGattCharacteristic);

    protected TiSensor() {
    }

    public String getCharacteristicName(String str) {
        if (getWriteUUID().equals(str)) {
            return getName() + " Write";
        }
        if (!getNotifyUUID().equals(str)) {
            return "Unknown";
        }
        return getName() + " Notify";
    }

    public T getData() {
        return this.data;
    }

    public void onCharacteristicChanged(BluetoothGattCharacteristic bluetoothGattCharacteristic) {
        this.data = parse(bluetoothGattCharacteristic);
    }

    public BluetoothGattExecutor.ServiceAction[] enable(boolean z) {
        return new BluetoothGattExecutor.ServiceAction[]{notify(z)};
    }

    public BluetoothGattExecutor.ServiceAction update() {
        return BluetoothGattExecutor.ServiceAction.NULL;
    }

    public BluetoothGattExecutor.ServiceAction get() {
        return BluetoothGattExecutor.ServiceAction.NULL;
    }

    public BluetoothGattExecutor.ServiceAction read(final String str) {
        return new BluetoothGattExecutor.ServiceAction() { // from class: com.jwtian.bluetooth.ble.sensor.TiSensor.1
            @Override // com.jwtian.bluetooth.ble.service.BluetoothGattExecutor.ServiceAction
            public boolean execute(BluetoothGatt bluetoothGatt) {
                bluetoothGatt.readCharacteristic(TiSensor.this.getCharacteristic(bluetoothGatt, str));
                return false;
            }
        };
    }

    public BluetoothGattExecutor.ServiceAction write(final String str, final byte[] bArr) {
        return new BluetoothGattExecutor.ServiceAction() { // from class: com.jwtian.bluetooth.ble.sensor.TiSensor.2
            @Override // com.jwtian.bluetooth.ble.service.BluetoothGattExecutor.ServiceAction
            public boolean execute(BluetoothGatt bluetoothGatt) {
                BluetoothGattCharacteristic characteristic = TiSensor.this.getCharacteristic(bluetoothGatt, str);
                characteristic.setValue(bArr);
                bluetoothGatt.writeCharacteristic(characteristic);
                return false;
            }
        };
    }

    public BluetoothGattExecutor.ServiceAction notify(final boolean z) {
        return new BluetoothGattExecutor.ServiceAction() { // from class: com.jwtian.bluetooth.ble.sensor.TiSensor.3
            @Override // com.jwtian.bluetooth.ble.service.BluetoothGattExecutor.ServiceAction
            public boolean execute(BluetoothGatt bluetoothGatt) {
                UUID uuidFromString = UUID.fromString(TiSensor.CHARACTERISTIC_CONFIG);
                TiSensor tiSensor = TiSensor.this;
                BluetoothGattCharacteristic characteristic = tiSensor.getCharacteristic(bluetoothGatt, tiSensor.getNotifyUUID());
                BluetoothGattDescriptor descriptor = characteristic.getDescriptor(uuidFromString);
                if (descriptor == null) {
                    return true;
                }
                bluetoothGatt.setCharacteristicNotification(characteristic, z);
                descriptor.setValue(z ? BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE : BluetoothGattDescriptor.DISABLE_NOTIFICATION_VALUE);
                bluetoothGatt.writeDescriptor(descriptor);
                return false;
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public BluetoothGattCharacteristic getCharacteristic(BluetoothGatt bluetoothGatt, String str) {
        UUID uuidFromString = UUID.fromString(getServiceUUID());
        UUID uuidFromString2 = UUID.fromString(str);
        String str2 = TAG;
        Log.d(str2, "suuid = " + uuidFromString);
        Log.d(str2, "cuuid = " + uuidFromString2);
        BluetoothGattService service = bluetoothGatt.getService(uuidFromString);
        Log.d(str2, "service = " + service);
        Log.d(str2, "bluetoothGatt = " + bluetoothGatt);
        return service.getCharacteristic(uuidFromString2);
    }
}
