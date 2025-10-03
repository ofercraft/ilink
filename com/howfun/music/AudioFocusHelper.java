package com.howfun.music;

import android.content.Context;
import android.media.AudioManager;

/* loaded from: classes.dex */
public class AudioFocusHelper implements AudioManager.OnAudioFocusChangeListener {
    AudioManager mAM;
    MusicFocusable mFocusable;

    public AudioFocusHelper(Context context, MusicFocusable musicFocusable) {
        this.mAM = (AudioManager) context.getSystemService("audio");
        this.mFocusable = musicFocusable;
    }

    public boolean requestFocus() {
        return 1 == this.mAM.requestAudioFocus(this, 3, 1);
    }

    public boolean abandonFocus() {
        return 1 == this.mAM.abandonAudioFocus(this);
    }

    @Override // android.media.AudioManager.OnAudioFocusChangeListener
    public void onAudioFocusChange(int i) {
        MusicFocusable musicFocusable = this.mFocusable;
        if (musicFocusable == null) {
            return;
        }
        if (i == -3) {
            musicFocusable.onLostAudioFocus(true);
            return;
        }
        if (i == -2 || i == -1) {
            musicFocusable.onLostAudioFocus(false);
        } else {
            if (i != 1) {
                return;
            }
            musicFocusable.onGainedAudioFocus();
        }
    }
}
