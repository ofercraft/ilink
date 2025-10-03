package com.jwtian.bluetooth.ble.service;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import com.jwtian.bluetooth.ble.sensor.TiSensor;
import com.jwtian.smartbt.SmartBT;
import java.util.LinkedList;

/* loaded from: classes.dex */
public class BluetoothGattExecutor extends BluetoothGattCallback {
    private static final boolean D = true;
    private static final String TAG = "BluetoothGattExecutor";
    private SmartBT app;
    private volatile ServiceAction currentAction;
    private final LinkedList<ServiceAction> queue = new LinkedList<>();

    public interface ServiceAction {
        public static final ServiceAction NULL = new ServiceAction() { // from class: com.jwtian.bluetooth.ble.service.BluetoothGattExecutor.ServiceAction.1
            @Override // com.jwtian.bluetooth.ble.service.BluetoothGattExecutor.ServiceAction
            public boolean execute(BluetoothGatt bluetoothGatt) {
                return true;
            }
        };

        boolean execute(BluetoothGatt bluetoothGatt);
    }

    public void update(TiSensor<?> tiSensor) {
        this.queue.add(tiSensor.update());
    }

    public void read(TiSensor<?> tiSensor) {
        this.queue.add(tiSensor.get());
    }

    public void enable(TiSensor<?> tiSensor, boolean z) {
        for (ServiceAction serviceAction : tiSensor.enable(z)) {
            this.queue.add(serviceAction);
        }
    }

    public void execute(BluetoothGatt bluetoothGatt) {
        if (this.currentAction != null) {
            return;
        }
        boolean zIsEmpty = this.queue.isEmpty();
        while (!zIsEmpty) {
            ServiceAction serviceActionPop = this.queue.pop();
            this.currentAction = serviceActionPop;
            if (!serviceActionPop.execute(bluetoothGatt)) {
                return;
            }
            this.currentAction = null;
            zIsEmpty = this.queue.isEmpty();
        }
    }

    @Override // android.bluetooth.BluetoothGattCallback
    public void onDescriptorWrite(BluetoothGatt bluetoothGatt, BluetoothGattDescriptor bluetoothGattDescriptor, int i) {
        super.onDescriptorWrite(bluetoothGatt, bluetoothGattDescriptor, i);
        this.currentAction = null;
        execute(bluetoothGatt);
    }

    @Override // android.bluetooth.BluetoothGattCallback
    public void onCharacteristicWrite(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic bluetoothGattCharacteristic, int i) {
        super.onCharacteristicWrite(bluetoothGatt, bluetoothGattCharacteristic, i);
        this.currentAction = null;
        execute(bluetoothGatt);
    }

    @Override // android.bluetooth.BluetoothGattCallback
    public void onConnectionStateChange(BluetoothGatt bluetoothGatt, int i, int i2) {
        if (i2 == 0) {
            this.queue.clear();
        }
    }

    @Override // android.bluetooth.BluetoothGattCallback
    public void onCharacteristicRead(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic bluetoothGattCharacteristic, int i) {
        this.currentAction = null;
        execute(bluetoothGatt);
    }

    @Override // android.bluetooth.BluetoothGattCallback
    public void onCharacteristicChanged(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic bluetoothGattCharacteristic) {
        this.currentAction = null;
        execute(bluetoothGatt);
    }

    @Override // android.bluetooth.BluetoothGattCallback
    public void onReadRemoteRssi(BluetoothGatt bluetoothGatt, int i, int i2) {
        this.currentAction = null;
        execute(bluetoothGatt);
    }
}
