package com.jwtian.bluetooth.spp;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothServerSocket;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.ParcelUuid;
import android.util.Log;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.UUID;

/* loaded from: classes.dex */
public class SPPConnectorService {
    private static final boolean D = true;
    private static final String NAME_INSECURE = "SPPControlInsecure";
    private static final String NAME_SECURE = "SPPControlSecure";
    public static final int SPP_MESSAGE_CONNECTION_LOST = 3;
    public static final int SPP_MESSAGE_CONNECT_FAILED = 2;
    public static final int SPP_MESSAGE_END = 6;
    public static final int SPP_MESSAGE_READ = 4;
    public static final int SPP_MESSAGE_START = 0;
    public static final int SPP_MESSAGE_STATE_CHANGE = 1;
    public static final int SPP_MESSAGE_WRITE = 5;
    public static final String SPP_STRING_TOAST = "SPP_STRING_TOAST";
    public static final int STATE_CONNECTED = 3;
    public static final int STATE_CONNECTING = 2;
    public static final int STATE_LISTEN = 1;
    public static final int STATE_NONE = 0;
    private static final String TAG = "SPPConnectorService";
    private ConnectThread mConnectThread;
    private ConnectedThread mConnectedThread;
    private final Handler mHandler;
    private static final UUID MY_UUID_SECURE = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private static final UUID MY_UUID_INSECURE = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private AcceptThread mSecureAcceptThread = null;
    private AcceptThread mInsecureAcceptThread = null;
    private final BluetoothAdapter mAdapter = BluetoothAdapter.getDefaultAdapter();
    private int mState = 0;

    public SPPConnectorService(Context context, Handler handler) {
        this.mHandler = handler;
    }

    private synchronized void setState(int i) {
        Log.d(TAG, "setState() " + this.mState + " -> " + i);
        this.mState = i;
        this.mHandler.obtainMessage(1, i, -1).sendToTarget();
    }

    public synchronized int getState() {
        return this.mState;
    }

    public synchronized void start() {
        Log.d(TAG, "start");
        ConnectThread connectThread = this.mConnectThread;
        if (connectThread != null) {
            connectThread.cancel();
            this.mConnectThread = null;
        }
        ConnectedThread connectedThread = this.mConnectedThread;
        if (connectedThread != null) {
            connectedThread.cancel();
            this.mConnectedThread = null;
        }
        setState(1);
        if (this.mSecureAcceptThread == null) {
            AcceptThread acceptThread = new AcceptThread(true);
            this.mSecureAcceptThread = acceptThread;
            acceptThread.start();
        }
        if (this.mInsecureAcceptThread == null) {
            AcceptThread acceptThread2 = new AcceptThread(false);
            this.mInsecureAcceptThread = acceptThread2;
            acceptThread2.start();
        }
    }

    public synchronized void connect(BluetoothDevice bluetoothDevice) {
        ConnectThread connectThread;
        Log.d(TAG, "connect to: " + bluetoothDevice);
        if (this.mState == 2 && (connectThread = this.mConnectThread) != null) {
            connectThread.cancel();
            this.mConnectThread = null;
        }
        ConnectedThread connectedThread = this.mConnectedThread;
        if (connectedThread != null) {
            connectedThread.cancel();
            this.mConnectedThread = null;
        }
        ConnectThread connectThread2 = new ConnectThread(this, bluetoothDevice);
        this.mConnectThread = connectThread2;
        connectThread2.start();
        setState(2);
    }

    public synchronized void connected(BluetoothSocket bluetoothSocket, BluetoothDevice bluetoothDevice, String str) {
        Log.d(TAG, "connected, Socket Type:" + str);
        ConnectThread connectThread = this.mConnectThread;
        if (connectThread != null) {
            connectThread.cancel();
            this.mConnectThread = null;
        }
        ConnectedThread connectedThread = this.mConnectedThread;
        if (connectedThread != null) {
            connectedThread.cancel();
            this.mConnectedThread = null;
        }
        AcceptThread acceptThread = this.mSecureAcceptThread;
        if (acceptThread != null) {
            acceptThread.cancel();
            this.mSecureAcceptThread = null;
        }
        AcceptThread acceptThread2 = this.mInsecureAcceptThread;
        if (acceptThread2 != null) {
            acceptThread2.cancel();
            this.mInsecureAcceptThread = null;
        }
        ConnectedThread connectedThread2 = new ConnectedThread(bluetoothSocket, str);
        this.mConnectedThread = connectedThread2;
        connectedThread2.start();
        setState(3);
    }

    public synchronized void stop() {
        Log.d(TAG, "stop");
        ConnectThread connectThread = this.mConnectThread;
        if (connectThread != null) {
            connectThread.cancel();
            this.mConnectThread = null;
        }
        ConnectedThread connectedThread = this.mConnectedThread;
        if (connectedThread != null) {
            connectedThread.cancel();
            this.mConnectedThread = null;
        }
        AcceptThread acceptThread = this.mSecureAcceptThread;
        if (acceptThread != null) {
            acceptThread.cancel();
            this.mSecureAcceptThread = null;
        }
        AcceptThread acceptThread2 = this.mInsecureAcceptThread;
        if (acceptThread2 != null) {
            acceptThread2.cancel();
            this.mInsecureAcceptThread = null;
        }
        setState(0);
    }

    public void write(byte[] bArr) throws IOException {
        synchronized (this) {
            if (this.mState != 3) {
                return;
            }
            this.mConnectedThread.write(bArr);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void connectionFailed() {
        Message messageObtainMessage = this.mHandler.obtainMessage(2);
        Bundle bundle = new Bundle();
        bundle.putString(SPP_STRING_TOAST, "Unable to connect device");
        messageObtainMessage.setData(bundle);
        this.mHandler.sendMessage(messageObtainMessage);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void connectionLost() {
        Message messageObtainMessage = this.mHandler.obtainMessage(3);
        Bundle bundle = new Bundle();
        bundle.putString(SPP_STRING_TOAST, "Device connection was lost");
        messageObtainMessage.setData(bundle);
        this.mHandler.sendMessage(messageObtainMessage);
    }

    private class AcceptThread extends Thread {
        private String mSocketType;
        private final BluetoothServerSocket mmServerSocket;

        public AcceptThread(boolean z) throws IOException {
            BluetoothServerSocket bluetoothServerSocketListenUsingInsecureRfcommWithServiceRecord;
            this.mSocketType = z ? "Secure" : "Insecure";
            try {
                if (z) {
                    bluetoothServerSocketListenUsingInsecureRfcommWithServiceRecord = SPPConnectorService.this.mAdapter.listenUsingRfcommWithServiceRecord(SPPConnectorService.NAME_SECURE, SPPConnectorService.MY_UUID_SECURE);
                } else {
                    bluetoothServerSocketListenUsingInsecureRfcommWithServiceRecord = SPPConnectorService.this.mAdapter.listenUsingInsecureRfcommWithServiceRecord(SPPConnectorService.NAME_INSECURE, SPPConnectorService.MY_UUID_INSECURE);
                }
            } catch (IOException e) {
                Log.i(SPPConnectorService.TAG, "Socket Type: " + this.mSocketType + "listen() failed", e);
                bluetoothServerSocketListenUsingInsecureRfcommWithServiceRecord = null;
            }
            this.mmServerSocket = bluetoothServerSocketListenUsingInsecureRfcommWithServiceRecord;
        }

        /* JADX WARN: Removed duplicated region for block: B:37:0x0064 A[EXC_TOP_SPLITTER, SYNTHETIC] */
        @Override // java.lang.Thread, java.lang.Runnable
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public void run() throws java.io.IOException {
            /*
                r5 = this;
                java.lang.String r0 = "SPPConnectorService"
                java.lang.StringBuilder r1 = new java.lang.StringBuilder
                java.lang.String r2 = "Socket Type: "
                r1.<init>(r2)
                java.lang.String r2 = r5.mSocketType
                r1.append(r2)
                java.lang.String r2 = "BEGIN mAcceptThread"
                r1.append(r2)
                r1.append(r5)
                java.lang.String r1 = r1.toString()
                android.util.Log.d(r0, r1)
                java.lang.StringBuilder r0 = new java.lang.StringBuilder
                java.lang.String r1 = "AcceptThread"
                r0.<init>(r1)
                java.lang.String r1 = r5.mSocketType
                r0.append(r1)
                java.lang.String r0 = r0.toString()
                r5.setName(r0)
            L30:
                com.jwtian.bluetooth.spp.SPPConnectorService r0 = com.jwtian.bluetooth.spp.SPPConnectorService.this
                int r0 = com.jwtian.bluetooth.spp.SPPConnectorService.access$300(r0)
                r1 = 3
                if (r0 == r1) goto L90
                android.bluetooth.BluetoothServerSocket r0 = r5.mmServerSocket
                if (r0 != 0) goto L3e
                goto L90
            L3e:
                android.bluetooth.BluetoothSocket r0 = r0.accept()     // Catch: java.io.IOException -> L75
                if (r0 == 0) goto L30
                com.jwtian.bluetooth.spp.SPPConnectorService r2 = com.jwtian.bluetooth.spp.SPPConnectorService.this
                monitor-enter(r2)
                com.jwtian.bluetooth.spp.SPPConnectorService r3 = com.jwtian.bluetooth.spp.SPPConnectorService.this     // Catch: java.lang.Throwable -> L72
                int r3 = com.jwtian.bluetooth.spp.SPPConnectorService.access$300(r3)     // Catch: java.lang.Throwable -> L72
                if (r3 == 0) goto L64
                r4 = 1
                if (r3 == r4) goto L58
                r4 = 2
                if (r3 == r4) goto L58
                if (r3 == r1) goto L64
                goto L70
            L58:
                com.jwtian.bluetooth.spp.SPPConnectorService r1 = com.jwtian.bluetooth.spp.SPPConnectorService.this     // Catch: java.lang.Throwable -> L72
                android.bluetooth.BluetoothDevice r3 = r0.getRemoteDevice()     // Catch: java.lang.Throwable -> L72
                java.lang.String r4 = r5.mSocketType     // Catch: java.lang.Throwable -> L72
                r1.connected(r0, r3, r4)     // Catch: java.lang.Throwable -> L72
                goto L70
            L64:
                r0.close()     // Catch: java.io.IOException -> L68 java.lang.Throwable -> L72
                goto L70
            L68:
                r0 = move-exception
                java.lang.String r1 = "SPPConnectorService"
                java.lang.String r3 = "Could not close unwanted socket"
                android.util.Log.i(r1, r3, r0)     // Catch: java.lang.Throwable -> L72
            L70:
                monitor-exit(r2)     // Catch: java.lang.Throwable -> L72
                goto L30
            L72:
                r0 = move-exception
                monitor-exit(r2)     // Catch: java.lang.Throwable -> L72
                throw r0
            L75:
                r0 = move-exception
                java.lang.String r1 = "SPPConnectorService"
                java.lang.StringBuilder r2 = new java.lang.StringBuilder
                java.lang.String r3 = "Socket Type: "
                r2.<init>(r3)
                java.lang.String r3 = r5.mSocketType
                r2.append(r3)
                java.lang.String r3 = "accept() failed"
                r2.append(r3)
                java.lang.String r2 = r2.toString()
                android.util.Log.i(r1, r2, r0)
            L90:
                java.lang.String r0 = "SPPConnectorService"
                java.lang.StringBuilder r1 = new java.lang.StringBuilder
                java.lang.String r2 = "END mAcceptThread, socket Type: "
                r1.<init>(r2)
                java.lang.String r2 = r5.mSocketType
                r1.append(r2)
                java.lang.String r1 = r1.toString()
                android.util.Log.i(r0, r1)
                return
            */
            throw new UnsupportedOperationException("Method not decompiled: com.jwtian.bluetooth.spp.SPPConnectorService.AcceptThread.run():void");
        }

        public void cancel() throws IOException {
            Log.d(SPPConnectorService.TAG, "Socket Type" + this.mSocketType + "cancel " + this);
            BluetoothServerSocket bluetoothServerSocket = this.mmServerSocket;
            if (bluetoothServerSocket == null) {
                return;
            }
            try {
                bluetoothServerSocket.close();
            } catch (IOException e) {
                Log.i(SPPConnectorService.TAG, "Socket Type" + this.mSocketType + "close() of server failed", e);
            }
        }
    }

    private class ConnectThread extends Thread {
        private String mSocketType;
        private final BluetoothDevice mmDevice;
        private final BluetoothSocket mmSocket;
        final /* synthetic */ SPPConnectorService this$0;

        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Type inference failed for: r12v1, types: [java.lang.String] */
        /* JADX WARN: Type inference failed for: r12v10, types: [java.lang.Exception] */
        /* JADX WARN: Type inference failed for: r12v2, types: [java.lang.Exception] */
        /* JADX WARN: Type inference failed for: r12v3, types: [java.lang.Throwable] */
        /* JADX WARN: Type inference failed for: r12v4, types: [java.lang.String] */
        /* JADX WARN: Type inference failed for: r12v6 */
        /* JADX WARN: Type inference failed for: r12v7, types: [java.lang.Exception] */
        /* JADX WARN: Type inference failed for: r12v8, types: [java.lang.Exception] */
        /* JADX WARN: Type inference failed for: r12v9, types: [java.lang.Throwable] */
        /* JADX WARN: Type inference failed for: r13v0, types: [android.bluetooth.BluetoothDevice, java.lang.Object] */
        /* JADX WARN: Type inference failed for: r13v1 */
        /* JADX WARN: Type inference failed for: r13v16 */
        /* JADX WARN: Type inference failed for: r13v19 */
        /* JADX WARN: Type inference failed for: r13v2 */
        /* JADX WARN: Type inference failed for: r13v21, types: [android.bluetooth.BluetoothSocket] */
        /* JADX WARN: Type inference failed for: r13v22 */
        /* JADX WARN: Type inference failed for: r13v23 */
        /* JADX WARN: Type inference failed for: r13v24 */
        /* JADX WARN: Type inference failed for: r13v25 */
        /* JADX WARN: Type inference failed for: r13v26 */
        /* JADX WARN: Type inference failed for: r13v3, types: [java.lang.Object] */
        /* JADX WARN: Type inference failed for: r13v6, types: [android.bluetooth.BluetoothSocket] */
        /* JADX WARN: Type inference failed for: r13v7 */
        /* JADX WARN: Type inference failed for: r1v0, types: [java.lang.String] */
        /* JADX WARN: Type inference failed for: r1v1 */
        /* JADX WARN: Type inference failed for: r1v11 */
        /* JADX WARN: Type inference failed for: r1v13 */
        /* JADX WARN: Type inference failed for: r1v14 */
        /* JADX WARN: Type inference failed for: r1v15, types: [java.lang.reflect.Method] */
        /* JADX WARN: Type inference failed for: r1v16 */
        /* JADX WARN: Type inference failed for: r1v17 */
        /* JADX WARN: Type inference failed for: r1v18 */
        /* JADX WARN: Type inference failed for: r1v19 */
        /* JADX WARN: Type inference failed for: r1v2 */
        /* JADX WARN: Type inference failed for: r1v20 */
        /* JADX WARN: Type inference failed for: r1v3, types: [java.lang.String] */
        /* JADX WARN: Type inference failed for: r1v4, types: [java.lang.reflect.Method] */
        /* JADX WARN: Type inference failed for: r1v5 */
        /* JADX WARN: Type inference failed for: r1v6 */
        /* JADX WARN: Type inference failed for: r4v0 */
        /* JADX WARN: Type inference failed for: r4v1 */
        /* JADX WARN: Type inference failed for: r4v11 */
        /* JADX WARN: Type inference failed for: r4v13 */
        /* JADX WARN: Type inference failed for: r4v14 */
        /* JADX WARN: Type inference failed for: r4v15, types: [java.lang.Object[]] */
        /* JADX WARN: Type inference failed for: r4v16 */
        /* JADX WARN: Type inference failed for: r4v17 */
        /* JADX WARN: Type inference failed for: r4v18 */
        /* JADX WARN: Type inference failed for: r4v19 */
        /* JADX WARN: Type inference failed for: r4v2 */
        /* JADX WARN: Type inference failed for: r4v20 */
        /* JADX WARN: Type inference failed for: r4v21 */
        /* JADX WARN: Type inference failed for: r4v22 */
        /* JADX WARN: Type inference failed for: r4v23 */
        /* JADX WARN: Type inference failed for: r4v3, types: [int] */
        /* JADX WARN: Type inference failed for: r4v5 */
        /* JADX WARN: Type inference failed for: r4v6 */
        public ConnectThread(SPPConnectorService sPPConnectorService, BluetoothDevice bluetoothDevice) throws NoSuchMethodException, SecurityException {
            BluetoothSocket bluetoothSocket;
            InvocationTargetException e;
            SecurityException e2;
            NoSuchMethodException e3;
            IllegalArgumentException e4;
            IllegalAccessException e5;
            ?? method = "createInsecureRfcommSocketToServiceRecord";
            this.this$0 = sPPConnectorService;
            this.mmDevice = bluetoothDevice;
            ?? e6 = "Insecure";
            this.mSocketType = "Insecure";
            Log.d(SPPConnectorService.TAG, "Build.VERSION.SDK_INT: " + Build.VERSION.SDK_INT);
            int i = 1;
            i = 1;
            i = 1;
            i = 1;
            try {
            } catch (Exception e7) {
                e6 = e7;
                bluetoothDevice = bluetoothSocket;
            }
            try {
                try {
                    try {
                        bluetoothSocket = (BluetoothSocket) bluetoothDevice.getClass().getMethod("createRfcommSocket", Integer.TYPE).invoke(bluetoothDevice, 17);
                        try {
                            this.mSocketType = "Secure";
                            try {
                                method = bluetoothDevice.getClass().getMethod("createInsecureRfcommSocketToServiceRecord", UUID.class);
                                i = new Object[]{SPPConnectorService.SPP_UUID};
                                bluetoothDevice = (BluetoothSocket) method.invoke(bluetoothDevice, i);
                                try {
                                    this.mSocketType = "Insecure";
                                } catch (Exception e8) {
                                    e6 = e8;
                                    bluetoothSocket = bluetoothDevice;
                                    Log.i(SPPConnectorService.TAG, "Could not create Insecure RFComm Connection", e6);
                                    bluetoothDevice = bluetoothSocket;
                                    this.mmSocket = bluetoothDevice;
                                }
                            } catch (Exception e9) {
                                e6 = e9;
                            }
                        } catch (IllegalAccessException e10) {
                            e5 = e10;
                            e5.printStackTrace();
                            Method method2 = bluetoothDevice.getClass().getMethod("createInsecureRfcommSocketToServiceRecord", UUID.class);
                            Object[] objArr = {SPPConnectorService.SPP_UUID};
                            BluetoothSocket bluetoothSocket2 = (BluetoothSocket) method2.invoke(bluetoothDevice, objArr);
                            this.mSocketType = "Insecure";
                            method = method2;
                            i = objArr;
                            bluetoothDevice = bluetoothSocket2;
                            this.mmSocket = bluetoothDevice;
                        } catch (IllegalArgumentException e11) {
                            e4 = e11;
                            e4.printStackTrace();
                            Method method3 = bluetoothDevice.getClass().getMethod("createInsecureRfcommSocketToServiceRecord", UUID.class);
                            Object[] objArr2 = {SPPConnectorService.SPP_UUID};
                            BluetoothSocket bluetoothSocket3 = (BluetoothSocket) method3.invoke(bluetoothDevice, objArr2);
                            this.mSocketType = "Insecure";
                            method = method3;
                            i = objArr2;
                            bluetoothDevice = bluetoothSocket3;
                            this.mmSocket = bluetoothDevice;
                        } catch (NoSuchMethodException e12) {
                            e3 = e12;
                            e3.printStackTrace();
                            Method method4 = bluetoothDevice.getClass().getMethod("createInsecureRfcommSocketToServiceRecord", UUID.class);
                            Object[] objArr3 = {SPPConnectorService.SPP_UUID};
                            BluetoothSocket bluetoothSocket4 = (BluetoothSocket) method4.invoke(bluetoothDevice, objArr3);
                            this.mSocketType = "Insecure";
                            method = method4;
                            i = objArr3;
                            bluetoothDevice = bluetoothSocket4;
                            this.mmSocket = bluetoothDevice;
                        } catch (SecurityException e13) {
                            e2 = e13;
                            e2.printStackTrace();
                            Method method5 = bluetoothDevice.getClass().getMethod("createInsecureRfcommSocketToServiceRecord", UUID.class);
                            Object[] objArr4 = {SPPConnectorService.SPP_UUID};
                            BluetoothSocket bluetoothSocket5 = (BluetoothSocket) method5.invoke(bluetoothDevice, objArr4);
                            this.mSocketType = "Insecure";
                            method = method5;
                            i = objArr4;
                            bluetoothDevice = bluetoothSocket5;
                            this.mmSocket = bluetoothDevice;
                        } catch (InvocationTargetException e14) {
                            e = e14;
                            e.printStackTrace();
                            Method method6 = bluetoothDevice.getClass().getMethod("createInsecureRfcommSocketToServiceRecord", UUID.class);
                            Object[] objArr5 = {SPPConnectorService.SPP_UUID};
                            BluetoothSocket bluetoothSocket6 = (BluetoothSocket) method6.invoke(bluetoothDevice, objArr5);
                            this.mSocketType = "Insecure";
                            method = method6;
                            i = objArr5;
                            bluetoothDevice = bluetoothSocket6;
                            this.mmSocket = bluetoothDevice;
                        }
                    } catch (IllegalAccessException e15) {
                        bluetoothSocket = null;
                        e5 = e15;
                    } catch (IllegalArgumentException e16) {
                        bluetoothSocket = null;
                        e4 = e16;
                    } catch (NoSuchMethodException e17) {
                        bluetoothSocket = null;
                        e3 = e17;
                    } catch (SecurityException e18) {
                        bluetoothSocket = null;
                        e2 = e18;
                    } catch (InvocationTargetException e19) {
                        bluetoothSocket = null;
                        e = e19;
                    }
                } catch (Exception e20) {
                    e6 = e20;
                    Log.i(SPPConnectorService.TAG, "Could not create Insecure RFComm Connection", e6);
                    this.mmSocket = bluetoothDevice;
                }
                this.mmSocket = bluetoothDevice;
            } catch (Throwable th) {
                try {
                    Class<?> cls = bluetoothDevice.getClass();
                    Class<?>[] clsArr = new Class[i];
                    clsArr[0] = UUID.class;
                    ?? method7 = cls.getMethod(method, clsArr);
                    Object[] objArr6 = new Object[i];
                    objArr6[0] = SPPConnectorService.SPP_UUID;
                    this.mSocketType = e6;
                } catch (Exception e21) {
                    Log.i(SPPConnectorService.TAG, "Could not create Insecure RFComm Connection", e21);
                }
                throw th;
            }
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() throws IOException {
            Log.i(SPPConnectorService.TAG, "BEGIN mConnectThread SocketType:" + this.mSocketType);
            setName("ConnectThread" + this.mSocketType);
            this.this$0.mAdapter.cancelDiscovery();
            try {
                this.mmSocket.connect();
                synchronized (this.this$0) {
                    this.this$0.mConnectThread = null;
                }
                Log.i(SPPConnectorService.TAG, "mmSocket: " + this.mmSocket.toString());
                Log.i(SPPConnectorService.TAG, "mmDevice: " + this.mmDevice.toString());
                Log.i(SPPConnectorService.TAG, "mSocketType: " + this.mSocketType.toString());
                this.this$0.connected(this.mmSocket, this.mmDevice, this.mSocketType);
            } catch (IOException e) {
                try {
                    this.mmSocket.close();
                } catch (IOException e2) {
                    Log.i(SPPConnectorService.TAG, "unable to close() " + this.mSocketType + " socket during connection failure", e2);
                }
                Log.i(SPPConnectorService.TAG, "unable to connect() " + this.mSocketType + " socket during connection failure", e);
                this.this$0.connectionFailed();
                this.this$0.start();
            }
        }

        public void cancel() throws IOException {
            try {
                this.mmSocket.close();
            } catch (IOException e) {
                Log.i(SPPConnectorService.TAG, "close() of connect " + this.mSocketType + " socket failed", e);
            }
        }
    }

    private class ConnectedThread extends Thread {
        private final InputStream mmInStream;
        private final OutputStream mmOutStream;
        private final BluetoothSocket mmSocket;

        public ConnectedThread(BluetoothSocket bluetoothSocket, String str) throws IOException {
            InputStream inputStream;
            Log.d(SPPConnectorService.TAG, "create ConnectedThread: " + str);
            this.mmSocket = bluetoothSocket;
            OutputStream outputStream = null;
            try {
                inputStream = bluetoothSocket.getInputStream();
                try {
                    outputStream = bluetoothSocket.getOutputStream();
                } catch (IOException e) {
                    e = e;
                    Log.i(SPPConnectorService.TAG, "temp sockets not created", e);
                    this.mmInStream = inputStream;
                    this.mmOutStream = outputStream;
                    Log.i(SPPConnectorService.TAG, "mmInStream: " + inputStream.toString());
                    Log.i(SPPConnectorService.TAG, "mmOutStream: " + outputStream.toString());
                }
            } catch (IOException e2) {
                e = e2;
                inputStream = null;
            }
            this.mmInStream = inputStream;
            this.mmOutStream = outputStream;
            Log.i(SPPConnectorService.TAG, "mmInStream: " + inputStream.toString());
            Log.i(SPPConnectorService.TAG, "mmOutStream: " + outputStream.toString());
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() throws IOException {
            Log.i(SPPConnectorService.TAG, "BEGIN mConnectedThread");
            byte[] bArr = new byte[256];
            while (true) {
                try {
                    SPPConnectorService.this.mHandler.obtainMessage(4, this.mmInStream.read(bArr), -1, bArr).sendToTarget();
                } catch (IOException e) {
                    Log.i(SPPConnectorService.TAG, "disconnected", e);
                    SPPConnectorService.this.connectionLost();
                    SPPConnectorService.this.start();
                    return;
                }
            }
        }

        public void write(byte[] bArr) throws IOException {
            try {
                this.mmOutStream.write(bArr);
                SPPConnectorService.this.mHandler.obtainMessage(5, -1, -1, bArr).sendToTarget();
            } catch (IOException e) {
                Log.i(SPPConnectorService.TAG, "Exception during write", e);
            }
        }

        public void cancel() throws IOException {
            try {
                this.mmSocket.close();
            } catch (IOException e) {
                Log.i(SPPConnectorService.TAG, "close() of connect socket failed", e);
            }
        }
    }

    public final class wSocket {
        public wSocket() {
        }

        public BluetoothSocket create(BluetoothDevice bluetoothDevice, int i) throws NoSuchMethodException, SecurityException {
            try {
                Constructor declaredConstructor = BluetoothSocket.class.getDeclaredConstructor(Integer.TYPE, Integer.TYPE, Boolean.TYPE, Boolean.TYPE, BluetoothDevice.class, Integer.TYPE, ParcelUuid.class);
                declaredConstructor.setAccessible(true);
                return (BluetoothSocket) declaredConstructor.newInstance(1, -1, false, false, bluetoothDevice, Integer.valueOf(i), null);
            } catch (Exception unused) {
                return null;
            }
        }
    }
}
