package com.jieli.bluetooth.bean;

/* loaded from: classes.dex */
public class ConfigInfo {
    private int asrAndTtsPlatform;
    private int ttsType;
    private int nlpPlatform = 2;
    private String version = "AI_SoundBox_V2.1.2";

    public int getAsrAndTtsPlatform() {
        return this.asrAndTtsPlatform;
    }

    public void setAsrAndTtsPlatform(int i) {
        this.asrAndTtsPlatform = i;
    }

    public int getNlpPlatform() {
        return this.nlpPlatform;
    }

    public void setNlpPlatform(int i) {
        this.nlpPlatform = i;
    }

    public int getTtsType() {
        return this.ttsType;
    }

    public void setTtsType(int i) {
        this.ttsType = i;
    }

    public String getVersion() {
        return this.version;
    }

    public void setVersion(String str) {
        this.version = str;
    }
}
