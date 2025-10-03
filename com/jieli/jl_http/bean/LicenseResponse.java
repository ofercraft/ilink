package com.jieli.jl_http.bean;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;

/* loaded from: classes.dex */
public class LicenseResponse {

    @SerializedName("db")
    private String deepBrainLicense;

    @SerializedName("ls")
    private String oldTreeLicense;

    @SerializedName("tl")
    private String turingLicense;

    public String getTuringLicense() {
        return this.turingLicense;
    }

    public void setTuringLicense(String str) {
        this.turingLicense = str;
    }

    public String getOldTreeLicense() {
        return this.oldTreeLicense;
    }

    public void setOldTreeLicense(String str) {
        this.oldTreeLicense = str;
    }

    public String getDeepBrainLicense() {
        return this.deepBrainLicense;
    }

    public void setDeepBrainLicense(String str) {
        this.deepBrainLicense = str;
    }

    public String toString() {
        return new Gson().toJson(this);
    }
}
