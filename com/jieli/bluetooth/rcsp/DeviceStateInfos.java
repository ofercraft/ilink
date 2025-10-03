package com.jieli.bluetooth.rcsp;

import android.util.SparseIntArray;
import com.jieli.bluetooth.bean.AlarmBean;
import com.jieli.bluetooth.bean.ConfigInfo;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class DeviceStateInfos {
    public int EQSL;
    public List<AlarmBean> alarms;
    public int blu;
    public int cluster;
    public int currentChannel;
    public int currentEq;
    public int currentFreq;
    public int currentPlayMode;
    public int currentVolume;
    public int deviceIndex;
    public int enableConfig;
    public int fileIndex;
    public String firmwareVersion;
    public int green;
    public int lightBright;
    public int lightEffects;
    public int lightMode;
    public int maxVolume;
    public List<String> modeList;
    public int playMode;
    public int red;
    public List<int[]> eqValues = new ArrayList();
    public SparseIntArray channelList = new SparseIntArray();
    public String fileNmae = "";
    public byte deviceStatus = 0;
    public ConfigInfo configInfo = new ConfigInfo();
}
