package com.howfun.music;

import android.app.Service;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

/* loaded from: classes.dex */
public enum PlayList {
    instance;

    private AudioFile current;
    public List<AudioFile> files = new CopyOnWriteArrayList();
    private int nextItem = -1;
    private int repeat = 0;
    private int shuffle = 0;
    public Service service = null;
    public FragmentMusic frontEnd = null;

    PlayList() {
    }

    public synchronized int getShuffle() {
        return this.shuffle;
    }

    public synchronized void setShuffle(int i) {
        this.shuffle = i;
    }

    public synchronized int getRepeat() {
        return this.repeat;
    }

    public synchronized void setRepeat(int i) {
        this.repeat = i;
    }

    public synchronized AudioFile getCurrent() {
        return this.current;
    }

    public synchronized void setNextItem(int i) {
        if (!this.files.isEmpty()) {
            if (i >= this.files.size()) {
                i = 0;
            }
            this.nextItem = i - 1;
        }
    }

    public synchronized AudioFile nextFile() {
        int i;
        this.current = null;
        if (!this.files.isEmpty()) {
            int i2 = this.nextItem + 1;
            this.nextItem = i2;
            if (i2 < this.files.size() && (i = this.nextItem) >= 0) {
                this.current = this.files.get(i);
            } else if (this.nextItem >= this.files.size()) {
                this.nextItem = this.files.size() - 1;
            }
        }
        FragmentMusic fragmentMusic = this.frontEnd;
        if (fragmentMusic != null) {
            fragmentMusic.changeFile(this.current);
        }
        return this.current;
    }

    public synchronized AudioFile prevFile() {
        int i;
        this.current = null;
        if (!this.files.isEmpty()) {
            int i2 = this.nextItem - 1;
            this.nextItem = i2;
            if (i2 < this.files.size() && (i = this.nextItem) >= 0) {
                this.current = this.files.get(i);
            } else if (this.nextItem < 0) {
                this.nextItem = 0;
            }
        }
        FragmentMusic fragmentMusic = this.frontEnd;
        if (fragmentMusic != null) {
            fragmentMusic.changeFile(this.current);
        }
        return this.current;
    }

    public synchronized AudioFile nextLoopFile() {
        this.current = null;
        if (!this.files.isEmpty()) {
            int i = this.nextItem + 1;
            this.nextItem = i;
            if (i >= this.files.size()) {
                this.nextItem = 0;
            }
            if (this.nextItem < 0) {
                this.nextItem = this.files.size() - 1;
            }
            this.current = this.files.get(this.nextItem);
        }
        FragmentMusic fragmentMusic = this.frontEnd;
        if (fragmentMusic != null) {
            fragmentMusic.changeFile(this.current);
        }
        return this.current;
    }

    public synchronized AudioFile prevLoopFile() {
        this.current = null;
        if (!this.files.isEmpty()) {
            int i = this.nextItem - 1;
            this.nextItem = i;
            if (i >= this.files.size()) {
                this.nextItem = 0;
            }
            if (this.nextItem < 0) {
                this.nextItem = this.files.size() - 1;
            }
            this.current = this.files.get(this.nextItem);
        }
        FragmentMusic fragmentMusic = this.frontEnd;
        if (fragmentMusic != null) {
            fragmentMusic.changeFile(this.current);
        }
        return this.current;
    }

    public synchronized AudioFile randomFile() {
        this.current = null;
        if (!this.files.isEmpty()) {
            int iNextInt = new Random().nextInt(this.files.size());
            this.nextItem = iNextInt;
            if (iNextInt >= this.files.size()) {
                this.nextItem = 0;
            }
            if (this.nextItem < 0) {
                this.nextItem = this.files.size() - 1;
            }
            this.current = this.files.get(this.nextItem);
        }
        FragmentMusic fragmentMusic = this.frontEnd;
        if (fragmentMusic != null) {
            fragmentMusic.changeFile(this.current);
        }
        return this.current;
    }
}
