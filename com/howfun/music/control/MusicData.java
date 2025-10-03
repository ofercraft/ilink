package com.howfun.music.control;

import android.os.Parcel;
import android.os.Parcelable;

/* loaded from: classes.dex */
public class MusicData implements Parcelable {
    public static final Parcelable.Creator<MusicData> CREATOR = new Parcelable.Creator<MusicData>() { // from class: com.howfun.music.control.MusicData.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public MusicData createFromParcel(Parcel parcel) {
            return new MusicData(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public MusicData[] newArray(int i) {
            return new MusicData[i];
        }
    };
    String mName;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public MusicData(Parcel parcel) {
        this.mName = parcel.readString();
    }

    public MusicData(String str) {
        this.mName = str;
    }

    public MusicData() {
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(this.mName);
    }

    public void setTitle(String str) {
        this.mName = str;
    }

    public String getTitle() {
        return this.mName;
    }
}
