package com.jieli.bluetooth.utils.update;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;

/* loaded from: classes.dex */
public class FirmwareUpdateTask extends HandlerThread implements Handler.Callback {
    @Override // android.os.Handler.Callback
    public boolean handleMessage(Message message) {
        return false;
    }

    public FirmwareUpdateTask(String str) {
        super(str);
    }
}
