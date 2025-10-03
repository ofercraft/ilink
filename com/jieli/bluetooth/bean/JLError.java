package com.jieli.bluetooth.bean;

/* loaded from: classes.dex */
public class JLError {
    private int code;
    private String message;

    public int getCode() {
        return this.code;
    }

    public void setCode(int i) {
        this.code = i;
    }

    public String getMessage() {
        return this.message;
    }

    public void setMessage(String str) {
        this.message = str;
    }

    public String toString() {
        return "{\n\"code\":" + this.code + ",\n\"message\":\"" + this.message + "\"\n}";
    }
}
