package com.jieli.jl_http.bean;

import com.google.gson.Gson;

/* loaded from: classes.dex */
public class BaseResponse<T> {
    private T message;
    private int status = -1;

    public int getStatus() {
        return this.status;
    }

    public void setStatus(int i) {
        this.status = i;
    }

    public T getMessage() {
        return this.message;
    }

    public void setMessage(T t) {
        this.message = t;
    }

    public boolean isSuccessful() {
        return this.status == 0;
    }

    public String toString() {
        return new Gson().toJson(this);
    }
}
