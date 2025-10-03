package com.jieli.bluetooth.rcsp;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;

/* loaded from: classes.dex */
public class JL_BluetoothRcspService extends Service {
    private final IBinder mBinder = new LocalBinder();
    private JL_BluetoothRcsp mJLBluetoothProfile;

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        this.mJLBluetoothProfile = new JL_BluetoothRcsp(getApplicationContext());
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

        JL_BluetoothRcsp getService() {
            return JL_BluetoothRcspService.this.mJLBluetoothProfile;
        }
    }
}
