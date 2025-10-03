package com.jieli.bluetooth.rcsp;

import android.content.Context;

/* loaded from: classes.dex */
class JL_BluetoothRcspPhoneMusic extends JL_BluetoothRCSPAlarm {
    public static final byte JL_PHONE_MUSIC_COMMAND_DATA_GET = 1;
    public static final byte JL_PHONE_MUSIC_COMMAND_DATA_PUSH = 0;
    public static final byte JL_PHONE_MUSIC_PAUSE = 3;
    public static final byte JL_PHONE_MUSIC_PLAY = 2;
    public static final byte JL_PHONE_MUSIC_PLAY_CONTROL = 2;
    public static final byte JL_PHONE_MUSIC_PLAY_NEXT = 1;
    public static final byte JL_PHONE_MUSIC_PLAY_PREV = 0;
    private byte mModeIndex;

    JL_BluetoothRcspPhoneMusic(Context context) {
        super(context);
        this.mModeIndex = (byte) -1;
    }

    @Override // com.jieli.bluetooth.rcsp.JL_BluetoothRcspUsbDisk, com.jieli.bluetooth.rcsp.JL_BluetoothRcspLineIn, com.jieli.bluetooth.rcsp.JL_BluetoothRcspRadio, com.jieli.bluetooth.rcsp.JL_BluetoothRcspLight, com.jieli.bluetooth.rcsp.JL_BluetoothRcspDeviceMusic, com.jieli.bluetooth.rcsp.JL_BluetoothRcspCommunication, com.jieli.bluetooth.rcsp.JL_BluetoothRcspConnection, com.jieli.bluetooth.rcsp.JL_BluetoothRcspBase, com.jieli.bluetooth.rcsp.JL_BluetoothRcspError, com.jieli.bluetooth.JL_Bluetooth, com.jieli.bluetooth.JL_BluetoothSpp, com.jieli.bluetooth.JL_BluetoothBreProfiles, com.jieli.bluetooth.JL_BluetoothBleConnect, com.jieli.bluetooth.JL_BluetoothPair, com.jieli.bluetooth.JL_BluetoothDiscovery, com.jieli.bluetooth.JL_BluetoothAdapter, com.jieli.bluetooth.JL_BluetoothBase
    protected void finalize() throws Throwable {
        super.finalize();
    }

    public int setPhoneMusicModeIndex(byte b) {
        this.mModeIndex = b;
        return 0;
    }

    public byte getPhoneMusicModeIndex() {
        return this.mModeIndex;
    }
}
