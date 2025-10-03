package com.jieli.bluetooth.bean;

import com.jieli.bluetooth.rcsp.JL_BluetoothRcspDeviceMusic;
import com.jieli.bluetooth.rcsp.JL_BluetoothRcspRespond;

/* loaded from: classes.dex */
public class DeviceResRequest {
    private byte deviceIndex;
    private boolean hasCache;
    private int pageSize;
    private JL_BluetoothRcspDeviceMusic.JL_DevicePath path;
    private JL_BluetoothRcspRespond respond;

    public DeviceResRequest() {
    }

    public DeviceResRequest(JL_BluetoothRcspDeviceMusic.JL_DevicePath jL_DevicePath, byte b, int i, JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        this.path = jL_DevicePath.copy();
        this.deviceIndex = b;
        this.respond = jL_BluetoothRcspRespond;
        this.pageSize = i;
    }

    public void setPageSize(int i) {
        this.pageSize = i;
    }

    public int getPageSize() {
        return this.pageSize;
    }

    public void setDeviceIndex(byte b) {
        this.deviceIndex = b;
    }

    public byte getDeviceIndex() {
        return this.deviceIndex;
    }

    public void setHasCache(boolean z) {
        this.hasCache = z;
    }

    public boolean isHasCache() {
        return this.hasCache;
    }

    public void setPath(JL_BluetoothRcspDeviceMusic.JL_DevicePath jL_DevicePath) {
        this.path = jL_DevicePath.copy();
    }

    public JL_BluetoothRcspDeviceMusic.JL_DevicePath getPath() {
        return this.path;
    }

    public void setRespond(JL_BluetoothRcspRespond jL_BluetoothRcspRespond) {
        this.respond = jL_BluetoothRcspRespond;
    }

    public JL_BluetoothRcspRespond getRespond() {
        return this.respond;
    }
}
