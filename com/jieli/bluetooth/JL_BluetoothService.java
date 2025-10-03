package com.jieli.bluetooth;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;

/* loaded from: classes.dex */
public class JL_BluetoothService extends Service {
    private final IBinder mBinder = new LocalBinder();
    private JL_Bluetooth mJLBluetooth;

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        this.mJLBluetooth = new JL_Bluetooth(getApplicationContext());
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return this.mBinder;
    }

    @Override // android.app.Service
    public boolean onUnbind(Intent intent) {
        return super.onUnbind(intent);
    }

    class LocalBinder extends Binder {
        LocalBinder() {
        }

        JL_Bluetooth getService() {
            return JL_BluetoothService.this.mJLBluetooth;
        }
    }
}
