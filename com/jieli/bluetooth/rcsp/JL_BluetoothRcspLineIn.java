package com.jieli.bluetooth.rcsp;

import android.content.Context;

/* loaded from: classes.dex */
class JL_BluetoothRcspLineIn extends JL_BluetoothRcspRadio {
    public static final byte JL_LINE_IN_COMMAND_APP_PULL = 1;
    public static final byte JL_LINE_IN_COMMAND_DATA_PUSH = 0;
    public static final byte JL_LINE_IN_COMMAND_PAUSE = 1;
    public static final byte JL_LINE_IN_COMMAND_PLAY = 0;
    public static final byte JL_LINE_IN_CONTROL = 2;
    private byte mModeIndex;

    JL_BluetoothRcspLineIn(Context context) {
        super(context);
        this.mModeIndex = (byte) -1;
    }

    @Override // com.jieli.bluetooth.rcsp.JL_BluetoothRcspRadio, com.jieli.bluetooth.rcsp.JL_BluetoothRcspLight, com.jieli.bluetooth.rcsp.JL_BluetoothRcspDeviceMusic, com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication, com.jieli.bluetooth.rcsp.JL_BluetoothRcspConnection, com.jieli.bluetooth.rcsp.JL_BluetoothRcspBase, com.jieli.bluetooth.rcsp.JL_BluetoothRcspError, com.jieli.bluetooth.JL_Bluetooth, com.jieli.bluetooth.JL_BluetoothSpp, com.jieli.bluetooth.JL_BluetoothBreProfiles, com.jieli.bluetooth.JL_BluetoothBleConnect, com.jieli.bluetooth.JL_BluetoothPair, com.jieli.bluetooth.JL_BluetoothDiscovery, com.jieli.bluetooth.JL_BluetoothAdapter, com.jieli.bluetooth.JL_BluetoothBase
    protected void finalize() throws Throwable {
        super.finalize();
    }

    public int setLineInModeIndex(byte b) {
        this.mModeIndex = b;
        return 0;
    }

    public byte getLineInModeIndex() {
        return this.mModeIndex;
    }

    public int lineinPlay(JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        byte b = this.mModeIndex;
        if (-1 == b) {
            return 102;
        }
        return sendCommandToDevice(new byte[]{1, b, 2, 0}, jL_BluetoothRcspRespond);
    }

    public int lineinPause(JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        byte b = this.mModeIndex;
        if (-1 == b) {
            return 102;
        }
        return sendCommandToDevice(new byte[]{1, b, 2, 1}, jL_BluetoothRcspRespond);
    }
}
