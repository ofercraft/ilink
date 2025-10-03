package com.jieli.bluetooth;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import com.jieli.bluetooth.rcsp.JL_BluetoothRcspDeviceMusic;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

/* loaded from: classes.dex */
class JL_BluetoothSpp extends JL_BluetoothBreProfiles {
    private static final String TAG = "JL_BluetoothSpp";
    private static final UUID serialUuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private InputStream bluetoothInputStream;
    private OutputStream bluetoothOutputStream;
    private BluetoothSocket bluetoothSocket;
    private BluetoothDevice mConnectedDevice;
    JL_BluetoothSerialReceiver mJLBluetoothPairReceiver;
    private ReceiveDataThread mReceiveDataThread;

    public JL_BluetoothSpp(Context context) {
        super(context);
        registerReceiver();
    }

    @Override // com.jieli.bluetooth.JL_BluetoothBreProfiles, com.jieli.bluetooth.JL_BluetoothBleConnect, com.jieli.bluetooth.JL_BluetoothPair, com.jieli.bluetooth.JL_BluetoothDiscovery, com.jieli.bluetooth.JL_BluetoothAdapter, com.jieli.bluetooth.JL_BluetoothBase
    protected void finalize() throws Throwable {
        unregisterReceiver();
        super.finalize();
    }

    public synchronized int connectSPPDevice(BluetoothDevice bluetoothDevice) {
        if (isDeviceScanning()) {
            stopDeviceScan();
        }
        new ConnectionThread(bluetoothDevice).start();
        return 0;
    }

    private class ConnectionThread extends Thread {
        BluetoothDevice mDevice;

        ConnectionThread(BluetoothDevice bluetoothDevice) {
            this.mDevice = bluetoothDevice;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public synchronized void run() {
            boolean z;
            try {
                JL_BluetoothSpp.this.onSerialCommConnection(this.mDevice, 3);
                JL_BluetoothSpp.this.bluetoothSocket = this.mDevice.createRfcommSocketToServiceRecord(JL_BluetoothSpp.serialUuid);
                JL_BluetoothSpp.this.bluetoothSocket.connect();
                JL_BluetoothSpp jL_BluetoothSpp = JL_BluetoothSpp.this;
                jL_BluetoothSpp.bluetoothInputStream = jL_BluetoothSpp.bluetoothSocket.getInputStream();
                JL_BluetoothSpp jL_BluetoothSpp2 = JL_BluetoothSpp.this;
                jL_BluetoothSpp2.bluetoothOutputStream = jL_BluetoothSpp2.bluetoothSocket.getOutputStream();
                z = false;
            } catch (Exception e) {
                e.printStackTrace();
                z = true;
            }
            if (z) {
                JL_BluetoothSpp.this.disconnectSPPDevice(null);
                JL_BluetoothSpp.this.onSerialCommConnection(this.mDevice, 1);
                return;
            }
            JL_BluetoothSpp.this.mReceiveDataThread = new ReceiveDataThread();
            JL_BluetoothSpp.this.mReceiveDataThread.start();
            JL_BluetoothSpp.this.mConnectedDevice = this.mDevice;
            JL_BluetoothSpp.this.onSerialCommConnection(this.mDevice, 0);
        }
    }

    public BluetoothDevice getConnectedSPPDevice() {
        return this.mConnectedDevice;
    }

    /* JADX WARN: Removed duplicated region for block: B:11:0x0015 A[Catch: all -> 0x0050, TryCatch #0 {, blocks: (B:4:0x0003, B:9:0x000f, B:11:0x0015, B:12:0x0018, B:15:0x001d, B:19:0x0025, B:20:0x0027, B:22:0x002b, B:26:0x0033, B:27:0x0035, B:29:0x0039, B:33:0x0041, B:34:0x0043, B:36:0x0047, B:32:0x003e, B:25:0x0030, B:18:0x0022), top: B:43:0x0003, inners: #1, #2, #3 }] */
    /* JADX WARN: Removed duplicated region for block: B:20:0x0027 A[Catch: all -> 0x0050, TRY_LEAVE, TryCatch #0 {, blocks: (B:4:0x0003, B:9:0x000f, B:11:0x0015, B:12:0x0018, B:15:0x001d, B:19:0x0025, B:20:0x0027, B:22:0x002b, B:26:0x0033, B:27:0x0035, B:29:0x0039, B:33:0x0041, B:34:0x0043, B:36:0x0047, B:32:0x003e, B:25:0x0030, B:18:0x0022), top: B:43:0x0003, inners: #1, #2, #3 }] */
    /* JADX WARN: Removed duplicated region for block: B:27:0x0035 A[Catch: all -> 0x0050, TRY_LEAVE, TryCatch #0 {, blocks: (B:4:0x0003, B:9:0x000f, B:11:0x0015, B:12:0x0018, B:15:0x001d, B:19:0x0025, B:20:0x0027, B:22:0x002b, B:26:0x0033, B:27:0x0035, B:29:0x0039, B:33:0x0041, B:34:0x0043, B:36:0x0047, B:32:0x003e, B:25:0x0030, B:18:0x0022), top: B:43:0x0003, inners: #1, #2, #3 }] */
    /* JADX WARN: Removed duplicated region for block: B:34:0x0043 A[Catch: all -> 0x0050, TryCatch #0 {, blocks: (B:4:0x0003, B:9:0x000f, B:11:0x0015, B:12:0x0018, B:15:0x001d, B:19:0x0025, B:20:0x0027, B:22:0x002b, B:26:0x0033, B:27:0x0035, B:29:0x0039, B:33:0x0041, B:34:0x0043, B:36:0x0047, B:32:0x003e, B:25:0x0030, B:18:0x0022), top: B:43:0x0003, inners: #1, #2, #3 }] */
    /* JADX WARN: Removed duplicated region for block: B:36:0x0047 A[Catch: all -> 0x0050, TRY_LEAVE, TryCatch #0 {, blocks: (B:4:0x0003, B:9:0x000f, B:11:0x0015, B:12:0x0018, B:15:0x001d, B:19:0x0025, B:20:0x0027, B:22:0x002b, B:26:0x0033, B:27:0x0035, B:29:0x0039, B:33:0x0041, B:34:0x0043, B:36:0x0047, B:32:0x003e, B:25:0x0030, B:18:0x0022), top: B:43:0x0003, inners: #1, #2, #3 }] */
    /* JADX WARN: Removed duplicated region for block: B:45:0x002b A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:47:0x0039 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:49:0x001d A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public synchronized int disconnectSPPDevice(android.bluetooth.BluetoothDevice r3) {
        /*
            r2 = this;
            monitor-enter(r2)
            if (r3 == 0) goto Lf
            android.bluetooth.BluetoothDevice r0 = r2.mConnectedDevice     // Catch: java.lang.Throwable -> L50
            boolean r3 = deviceEquals(r3, r0)     // Catch: java.lang.Throwable -> L50
            if (r3 != 0) goto Lf
            monitor-exit(r2)
            r3 = 113(0x71, float:1.58E-43)
            return r3
        Lf:
            boolean r3 = r2.isDeviceScanning()     // Catch: java.lang.Throwable -> L50
            if (r3 == 0) goto L18
            r2.stopDeviceScan()     // Catch: java.lang.Throwable -> L50
        L18:
            android.bluetooth.BluetoothSocket r3 = r2.bluetoothSocket     // Catch: java.lang.Throwable -> L50
            r0 = 0
            if (r3 == 0) goto L27
            r3.close()     // Catch: java.lang.Exception -> L21 java.lang.Throwable -> L50
            goto L25
        L21:
            r3 = move-exception
            r3.printStackTrace()     // Catch: java.lang.Throwable -> L50
        L25:
            r2.bluetoothSocket = r0     // Catch: java.lang.Throwable -> L50
        L27:
            java.io.InputStream r3 = r2.bluetoothInputStream     // Catch: java.lang.Throwable -> L50
            if (r3 == 0) goto L35
            r3.close()     // Catch: java.lang.Exception -> L2f java.lang.Throwable -> L50
            goto L33
        L2f:
            r3 = move-exception
            r3.printStackTrace()     // Catch: java.lang.Throwable -> L50
        L33:
            r2.bluetoothInputStream = r0     // Catch: java.lang.Throwable -> L50
        L35:
            java.io.OutputStream r3 = r2.bluetoothOutputStream     // Catch: java.lang.Throwable -> L50
            if (r3 == 0) goto L43
            r3.close()     // Catch: java.lang.Exception -> L3d java.lang.Throwable -> L50
            goto L41
        L3d:
            r3 = move-exception
            r3.printStackTrace()     // Catch: java.lang.Throwable -> L50
        L41:
            r2.bluetoothOutputStream = r0     // Catch: java.lang.Throwable -> L50
        L43:
            android.bluetooth.BluetoothDevice r3 = r2.mConnectedDevice     // Catch: java.lang.Throwable -> L50
            if (r3 == 0) goto L4d
            r1 = 2
            r2.onSerialCommConnection(r3, r1)     // Catch: java.lang.Throwable -> L50
            r2.mConnectedDevice = r0     // Catch: java.lang.Throwable -> L50
        L4d:
            monitor-exit(r2)
            r3 = 0
            return r3
        L50:
            r3 = move-exception
            monitor-exit(r2)
            throw r3
        */
        throw new UnsupportedOperationException("Method not decompiled: com.jieli.bluetooth.JL_BluetoothSpp.disconnectSPPDevice(android.bluetooth.BluetoothDevice):int");
    }

    private class ReceiveDataThread extends Thread {
        private ReceiveDataThread() {
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() throws InterruptedException, IOException {
            byte[] bArr = new byte[4096];
            do {
                try {
                    int i = JL_BluetoothSpp.this.bluetoothInputStream.read(bArr);
                    if (i <= 0) {
                        Thread.sleep(100L);
                    } else {
                        final byte[] bArr2 = new byte[i];
                        System.arraycopy(bArr, 0, bArr2, 0, i);
                        JL_BluetoothSpp jL_BluetoothSpp = JL_BluetoothSpp.this;
                        jL_BluetoothSpp.onSerialCommDataNotification(jL_BluetoothSpp.mConnectedDevice, bArr2);
                        if (JL_BluetoothSpp.this.mLogStatus != 0) {
                            JL_BluetoothSpp.this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.JL_BluetoothSpp.ReceiveDataThread.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    byte[] bArr3 = bArr2;
                                    int length = bArr3.length;
                                    byte[] bArr4 = new byte[length];
                                    System.arraycopy(bArr3, 0, bArr4, 0, bArr3.length);
                                    String str = "";
                                    for (int i2 = 0; i2 < length; i2++) {
                                        String hexString = Integer.toHexString(bArr4[i2] & JL_BluetoothRcspDeviceMusic.JL_MUSIC_COMMAND_FILE_TYPE_SET);
                                        if (1 == hexString.length()) {
                                            hexString = "0" + hexString;
                                        }
                                        str = str + hexString + " ";
                                    }
                                    JL_BluetoothSpp.this.log(JL_BluetoothSpp.TAG, "SppReceivedData: " + str);
                                }
                            });
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } while (JL_BluetoothSpp.this.bluetoothInputStream != null);
            JL_BluetoothSpp.this.disconnectSPPDevice(null);
        }
    }

    public synchronized int writeDataToSppDevice(BluetoothDevice bluetoothDevice, final byte[] bArr) {
        if (!deviceEquals(bluetoothDevice, this.mConnectedDevice)) {
            return 111;
        }
        OutputStream outputStream = this.bluetoothOutputStream;
        if (outputStream == null) {
            return 102;
        }
        try {
            outputStream.write(bArr);
            if (this.mLogStatus != 0) {
                this.mHandler.post(new Runnable() { // from class: com.jieli.bluetooth.JL_BluetoothSpp.1
                    @Override // java.lang.Runnable
                    public void run() {
                        byte[] bArr2 = bArr;
                        int length = bArr2.length;
                        byte[] bArr3 = new byte[length];
                        System.arraycopy(bArr2, 0, bArr3, 0, bArr2.length);
                        String str = "";
                        for (int i = 0; i < length; i++) {
                            String hexString = Integer.toHexString(bArr3[i] & JL_BluetoothRcspDeviceMusic.JL_MUSIC_COMMAND_FILE_TYPE_SET);
                            if (1 == hexString.length()) {
                                hexString = "0" + hexString;
                            }
                            str = str + hexString + " ";
                        }
                        JL_BluetoothSpp.this.log(JL_BluetoothSpp.TAG, "writeDataToSppDevice: " + str);
                    }
                });
            }
            return 0;
        } catch (Exception e) {
            e.printStackTrace();
            return 1;
        }
    }

    private int registerReceiver() {
        if (this.mJLBluetoothPairReceiver != null) {
            return 0;
        }
        this.mJLBluetoothPairReceiver = new JL_BluetoothSerialReceiver();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.bluetooth.device.action.ACL_CONNECTED");
        intentFilter.addAction("android.bluetooth.device.action.ACL_DISCONNECTED");
        this.mContext.registerReceiver(this.mJLBluetoothPairReceiver, intentFilter);
        return 0;
    }

    private int unregisterReceiver() {
        if (this.mJLBluetoothPairReceiver == null) {
            return 0;
        }
        this.mContext.unregisterReceiver(this.mJLBluetoothPairReceiver);
        this.mJLBluetoothPairReceiver = null;
        return 0;
    }

    private class JL_BluetoothSerialReceiver extends BroadcastReceiver {
        private JL_BluetoothSerialReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if ("android.bluetooth.device.action.ACL_CONNECTED".equals(action)) {
                JL_BluetoothSpp.this.log(JL_BluetoothSpp.TAG, "JL_BluetoothSerialReceiver: ACTION_ACL_CONNECTED");
            } else if ("android.bluetooth.device.action.ACL_DISCONNECTED".equals(action)) {
                JL_BluetoothSpp.this.log(JL_BluetoothSpp.TAG, "JL_BluetoothSerialReceiver: ACTION_ACL_DISCONNECTED");
            }
        }
    }
}
