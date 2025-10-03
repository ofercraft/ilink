package com.howfun.music;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.os.RemoteException;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyCallback;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.widget.Toast;
import androidx.core.app.NotificationCompat;
import com.howfun.music.control.IMusicService;
import com.howfun.music.control.MusicData;
import com.jwtian.smartbt.ActivityMainmenu1;
import com.jwtian.smartbt.R;
import java.io.IOException;
import pub.devrel.easypermissions.EasyPermissions;

/* loaded from: classes.dex */
public class MusicService extends Service implements MediaPlayer.OnCompletionListener, MediaPlayer.OnPreparedListener, MediaPlayer.OnErrorListener {
    public static final String ACTION_ON_PREPARED;
    static final boolean D = true;
    private static final String INTENT_PREFIX;
    static final String TAG = "RandomMusicPlayer";
    NotificationManager mNotificationManager;
    MyCallStateListener myListener;
    PhoneStateListener phoneStateListener;
    MediaPlayer mPlayer = null;
    AudioFocusHelper mAudioFocusHelper = null;
    AudioManager mAudioManager = null;
    Shuffle mShuffle = Shuffle.off;
    Repeat mRepeat = Repeat.all;
    State mState = State.Stopped;
    State phoneState = State.Stopped;
    boolean mStartPlayingAfterRetrieve = false;
    Uri mWhatToPlayAfterRetrieve = null;
    PauseReason mPauseReason = PauseReason.UserRequest;
    AudioFocus mAudioFocus = AudioFocus.NoFocusNoDuck;
    public final float DUCK_VOLUME = 0.1f;
    final int NOTIFICATION_ID = 1;
    Notification mNotification = null;
    NotificationCompat.Builder mNotificationBuilder = null;
    PlayList playList = PlayList.instance;
    private boolean mReceiverTag = false;
    private final BroadcastReceiver MediaButtonReceiver = new BroadcastReceiver() { // from class: com.howfun.music.MusicService.2
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) throws IllegalStateException, IOException, SecurityException, IllegalArgumentException {
            String action = intent.getAction();
            Log.i("info", "Action88888888888 ---->" + action);
            if ("android.media.AUDIO_BECOMING_NOISY".equals(action)) {
                MusicService.this.processPauseRequest();
                return;
            }
            if (action.equals(MusicIntentReceiver.ACTION_MEDIA_PLAY_PAUSE)) {
                MusicService.this.processPlayPauseRequest();
                return;
            }
            if (action.equals(MusicIntentReceiver.ACTION_MEDIA_PLAY)) {
                MusicService.this.processPlayRequest();
                return;
            }
            if (action.equals(MusicIntentReceiver.ACTION_MEDIA_PAUSE)) {
                MusicService.this.processPauseRequest();
                return;
            }
            if (action.equals(MusicIntentReceiver.ACTION_MEDIA_NEXT)) {
                MusicService.this.processPlayNowRequest();
            } else if (action.equals(MusicIntentReceiver.ACTION_MEDIA_STOP)) {
                MusicService.this.processStopRequest();
            } else if (action.equals(MusicIntentReceiver.ACTION_MEDIA_PREVIOUS)) {
                MusicService.this.processPlayPrevRequest();
            }
        }
    };
    private final IMusicService.Stub stub = new IMusicService.Stub() { // from class: com.howfun.music.MusicService.3
        @Override // com.howfun.music.control.IMusicService
        public void processStopRequest() throws RemoteException {
            MusicService.this.processStopRequest();
        }

        @Override // com.howfun.music.control.IMusicService
        public void processPlayNowRequest() throws IllegalStateException, IOException, SecurityException, RemoteException, IllegalArgumentException {
            MusicService.this.processPlayNowRequest();
        }

        @Override // com.howfun.music.control.IMusicService
        public void processPlayPauseRequest() throws IllegalStateException, IOException, SecurityException, RemoteException, IllegalArgumentException {
            MusicService.this.processPlayPauseRequest();
        }

        @Override // com.howfun.music.control.IMusicService
        public int getPosition() throws RemoteException {
            return MusicService.this.getPosition();
        }

        @Override // com.howfun.music.control.IMusicService
        public void setPosition(int i) throws IllegalStateException, RemoteException {
            MusicService.this.setPosition(i);
        }

        @Override // com.howfun.music.control.IMusicService
        public int getState() throws RemoteException {
            return MusicService.this.mState.ordinal();
        }

        @Override // com.howfun.music.control.IMusicService
        public MusicData getMusicData() throws RemoteException {
            MusicData musicData = new MusicData("");
            if (MusicService.this.playList != null && MusicService.this.playList.getCurrent() != null) {
                Utils.log(MusicService.TAG, "getMusicData: " + MusicService.this.playList.getCurrent().getTitle());
                musicData.setTitle(MusicService.this.playList.getCurrent().getTitle());
            }
            return musicData;
        }

        @Override // com.howfun.music.control.IMusicService
        public void stop() throws RemoteException {
            MusicService.this.processStopRequest();
        }

        @Override // com.howfun.music.control.IMusicService
        public String getCurDisplayStr() throws RemoteException {
            return MusicService.this.getCurDisplayString();
        }

        @Override // com.howfun.music.control.IMusicService
        public Uri getAlbumUri() throws RemoteException {
            return MusicService.this.getCurAlbumUri();
        }

        @Override // com.howfun.music.control.IMusicService
        public void processPlayPrevRequest() throws IllegalStateException, IOException, SecurityException, RemoteException, IllegalArgumentException {
            MusicService.this.processPlayPrevRequest();
        }

        @Override // com.howfun.music.control.IMusicService
        public void setRepeat(int i) throws RemoteException {
            MusicService.this.setRepeat(i);
        }

        @Override // com.howfun.music.control.IMusicService
        public void setShuffle(int i) throws RemoteException {
            MusicService.this.setShuffle(i);
        }

        @Override // com.howfun.music.control.IMusicService
        public String getCurTitle() throws RemoteException {
            return MusicService.this.getCurTitle();
        }

        @Override // com.howfun.music.control.IMusicService
        public String getCurArtist() throws RemoteException {
            return MusicService.this.getCurArtist();
        }
    };
    private AudioManager.OnAudioFocusChangeListener mAudioFocusChange = new AudioManager.OnAudioFocusChangeListener() { // from class: com.howfun.music.MusicService.4
        @Override // android.media.AudioManager.OnAudioFocusChangeListener
        public void onAudioFocusChange(int i) throws IllegalStateException {
            Log.d(MusicService.TAG, "focusChange : " + i);
            if (i == -3) {
                MusicService.this.processPauseRequest();
                Log.d(MusicService.TAG, "AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK");
                return;
            }
            if (i == -2) {
                MusicService.this.processPauseRequest();
                Log.d(MusicService.TAG, "AUDIOFOCUS_LOSS_TRANSIENT");
            } else if (i == -1) {
                MusicService.this.processPauseRequest();
                Log.d(MusicService.TAG, "AUDIOFOCUS_LOSS");
            } else {
                if (i != 1) {
                    return;
                }
                MusicService.this.processPlayRequest();
                Log.d(MusicService.TAG, "AUDIOFOCUS_GAIN");
            }
        }
    };

    enum AudioFocus {
        NoFocusNoDuck,
        NoFocusCanDuck,
        Focused
    }

    enum PauseReason {
        UserRequest,
        FocusLoss
    }

    public enum State {
        Stopped,
        Preparing,
        Playing,
        Paused
    }

    static {
        String name = MusicService.class.getPackage().getName();
        INTENT_PREFIX = name;
        ACTION_ON_PREPARED = name + ".ACTION_ON_PREPARED";
    }

    public enum Shuffle {
        off(0),
        on(1);

        private int s;

        Shuffle(int i) {
            this.s = i;
        }

        public int getShuffle() {
            return this.s;
        }

        public void setShuffle(int i) {
            this.s = i;
        }
    }

    public enum Repeat {
        off(0),
        one(1),
        all(2);

        private int r;

        Repeat(int i) {
            this.r = i;
        }

        public int getRepeat() {
            return this.r;
        }

        public void setRepeat(int i) {
            this.r = i;
        }
    }

    void createMediaPlayerIfNeeded() {
        MediaPlayer mediaPlayer = this.mPlayer;
        if (mediaPlayer == null) {
            MediaPlayer mediaPlayer2 = new MediaPlayer();
            this.mPlayer = mediaPlayer2;
            mediaPlayer2.setWakeMode(getApplicationContext(), 1);
            this.mPlayer.setOnPreparedListener(this);
            this.mPlayer.setOnCompletionListener(this);
            this.mPlayer.setOnErrorListener(this);
            return;
        }
        mediaPlayer.reset();
    }

    class MyCallStateListener extends TelephonyCallback implements TelephonyCallback.CallStateListener {
        MyCallStateListener() {
        }

        @Override // android.telephony.TelephonyCallback.CallStateListener
        public void onCallStateChanged(int i) throws IllegalStateException {
            if (i == 1) {
                MusicService musicService = MusicService.this;
                musicService.phoneState = musicService.mState;
                MusicService.this.processPauseRequest();
            } else if (i == 0) {
                MusicService.this.processResumeRequest();
            } else if (i == 2) {
                MusicService musicService2 = MusicService.this;
                musicService2.phoneState = musicService2.mState;
                MusicService.this.processPauseRequest();
            }
        }
    }

    @Override // android.app.Service
    public void onCreate() {
        Log.i(TAG, "debug: Creating service");
        this.playList.service = this;
        this.mNotificationManager = (NotificationManager) getSystemService("notification");
        this.mAudioFocus = AudioFocus.Focused;
        this.mAudioManager = (AudioManager) getSystemService("audio");
        this.mAudioManager.registerMediaButtonEventReceiver(new ComponentName(getPackageName(), MusicIntentReceiver.class.getName()));
        if (EasyPermissions.hasPermissions(this, ActivityMainmenu1.getMusicRequiredPermissions())) {
            TelephonyManager telephonyManager = (TelephonyManager) getSystemService("phone");
            if (Build.VERSION.SDK_INT >= 31) {
                this.myListener = new MyCallStateListener();
                telephonyManager.registerTelephonyCallback(getMainExecutor(), this.myListener);
            } else {
                PhoneStateListener phoneStateListener = new PhoneStateListener() { // from class: com.howfun.music.MusicService.1
                    @Override // android.telephony.PhoneStateListener
                    public void onCallStateChanged(int i, String str) throws IllegalStateException {
                        if (i == 1) {
                            MusicService musicService = MusicService.this;
                            musicService.phoneState = musicService.mState;
                            MusicService.this.processPauseRequest();
                        } else if (i == 0) {
                            MusicService.this.processResumeRequest();
                        } else if (i == 2) {
                            MusicService musicService2 = MusicService.this;
                            musicService2.phoneState = musicService2.mState;
                            MusicService.this.processPauseRequest();
                        }
                        super.onCallStateChanged(i, str);
                    }
                };
                this.phoneStateListener = phoneStateListener;
                if (telephonyManager != null) {
                    telephonyManager.listen(phoneStateListener, 32);
                }
            }
            if (this.mReceiverTag) {
                return;
            }
            this.mReceiverTag = true;
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction(MusicIntentReceiver.ACTION_MEDIA_NEXT);
            intentFilter.addAction(MusicIntentReceiver.ACTION_MEDIA_PLAY_PAUSE);
            intentFilter.addAction(MusicIntentReceiver.ACTION_MEDIA_PAUSE);
            intentFilter.addAction(MusicIntentReceiver.ACTION_MEDIA_PLAY);
            intentFilter.addAction(MusicIntentReceiver.ACTION_MEDIA_STOP);
            intentFilter.addAction(MusicIntentReceiver.ACTION_MEDIA_PREVIOUS);
            intentFilter.addAction("android.media.AUDIO_BECOMING_NOISY");
            registerReceiver(this.MediaButtonReceiver, intentFilter);
        }
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        getFocus();
        return 2;
    }

    /* renamed from: com.howfun.music.MusicService$5, reason: invalid class name */
    static /* synthetic */ class AnonymousClass5 {
        static final /* synthetic */ int[] $SwitchMap$com$howfun$music$MusicService$State;

        static {
            int[] iArr = new int[State.values().length];
            $SwitchMap$com$howfun$music$MusicService$State = iArr;
            try {
                iArr[State.Paused.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$howfun$music$MusicService$State[State.Stopped.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$howfun$music$MusicService$State[State.Playing.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$howfun$music$MusicService$State[State.Preparing.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
        }
    }

    public void processPlayRequest() throws IllegalStateException {
        if (AnonymousClass5.$SwitchMap$com$howfun$music$MusicService$State[this.mState.ordinal()] != 1) {
            return;
        }
        getFocus();
        this.mState = State.Playing;
        setUpAsForeground(null);
        configAndStartMediaPlayer();
    }

    public void processPlayPauseRequest() throws IllegalStateException, IOException, SecurityException, IllegalArgumentException {
        int i = AnonymousClass5.$SwitchMap$com$howfun$music$MusicService$State[this.mState.ordinal()];
        if (i == 1) {
            getFocus();
            this.mState = State.Playing;
            setUpAsForeground(null);
            configAndStartMediaPlayer();
            return;
        }
        if (i == 2) {
            getFocus();
            playNextSong();
        } else if (i == 3 || i == 4) {
            this.mState = State.Paused;
            this.mPlayer.pause();
            relaxResources(false);
            giveUpAudioFocus();
        }
    }

    public void processPlayNowRequest() throws IllegalStateException, IOException, SecurityException, IllegalArgumentException {
        getFocus();
        playNextLoopSong();
    }

    public void processPlayPrevRequest() throws IllegalStateException, IOException, SecurityException, IllegalArgumentException {
        getFocus();
        playPrevLoopSong();
    }

    public void setPosition(int i) throws IllegalStateException {
        MediaPlayer mediaPlayer = this.mPlayer;
        if (mediaPlayer != null) {
            mediaPlayer.seekTo(i);
        }
    }

    void processPauseRequest() throws IllegalStateException {
        if (this.mState == State.Playing || this.mState == State.Preparing) {
            this.mState = State.Paused;
            this.mPlayer.pause();
            relaxResources(false);
            giveUpAudioFocus();
        }
    }

    void processResumeRequest() throws IllegalStateException {
        if (this.phoneState == State.Playing) {
            tryToGetAudioFocus();
            this.mState = State.Playing;
            setUpAsForeground(null);
            configAndStartMediaPlayer();
        }
    }

    void processStopRequest() {
        if (this.mState == State.Playing || this.mState == State.Paused) {
            this.mState = State.Stopped;
            relaxResources(true);
            giveUpAudioFocus();
            stopSelf();
        }
    }

    void relaxResources(boolean z) {
        MediaPlayer mediaPlayer;
        stopForeground(true);
        if (!z || (mediaPlayer = this.mPlayer) == null) {
            return;
        }
        mediaPlayer.reset();
        this.mPlayer.release();
        this.mPlayer = null;
    }

    void giveUpAudioFocus() {
        AudioFocusHelper audioFocusHelper;
        if (this.mAudioFocus == AudioFocus.Focused && (audioFocusHelper = this.mAudioFocusHelper) != null && audioFocusHelper.abandonFocus()) {
            this.mAudioFocus = AudioFocus.NoFocusNoDuck;
        }
    }

    void configAndStartMediaPlayer() throws IllegalStateException {
        if (this.mAudioFocus == AudioFocus.NoFocusNoDuck) {
            if (this.mPlayer.isPlaying()) {
                this.mPlayer.pause();
            }
        } else {
            if (this.mAudioFocus == AudioFocus.NoFocusCanDuck) {
                this.mPlayer.setVolume(0.1f, 0.1f);
            } else {
                this.mPlayer.setVolume(1.0f, 1.0f);
            }
            if (this.mPlayer.isPlaying()) {
                return;
            }
            this.mPlayer.start();
        }
    }

    void say(String str) {
        Toast.makeText(this, str, 0).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Uri getCurAlbumUri() {
        PlayList playList = this.playList;
        if (playList == null || playList.getCurrent() == null) {
            return null;
        }
        return this.playList.getCurrent().getImageUri();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getCurDisplayString() {
        PlayList playList = this.playList;
        if (playList == null || playList.getCurrent() == null) {
            return null;
        }
        return this.playList.getCurrent().toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getCurTitle() {
        PlayList playList = this.playList;
        if (playList == null || playList.getCurrent() == null) {
            return null;
        }
        return this.playList.getCurrent().getTitle();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getCurArtist() {
        PlayList playList = this.playList;
        if (playList == null || playList.getCurrent() == null) {
            return null;
        }
        return this.playList.getCurrent().getArtist();
    }

    void tryToGetAudioFocus() {
        AudioFocusHelper audioFocusHelper;
        if (this.mAudioFocus == AudioFocus.Focused || (audioFocusHelper = this.mAudioFocusHelper) == null || !audioFocusHelper.requestFocus()) {
            return;
        }
        this.mAudioFocus = AudioFocus.Focused;
    }

    void playNextSong() throws IllegalStateException, IOException, SecurityException, IllegalArgumentException {
        this.mState = State.Stopped;
        relaxResources(false);
        AudioFile audioFileNextFile = this.playList.nextFile();
        if (audioFileNextFile == null) {
            return;
        }
        try {
            createMediaPlayerIfNeeded();
            this.mPlayer.setAudioStreamType(3);
            this.mPlayer.setDataSource(getApplicationContext(), audioFileNextFile.getUri());
            this.mState = State.Preparing;
            setUpAsForeground(audioFileNextFile.getTitle() + " (loading)");
            this.mPlayer.prepareAsync();
        } catch (IOException e) {
            Log.e("MusicService", "IOException playing next song: " + e.getMessage());
            e.printStackTrace();
        }
    }

    void playNextLoopSong() throws IllegalStateException, IOException, SecurityException, IllegalArgumentException {
        this.mState = State.Stopped;
        relaxResources(false);
        AudioFile audioFileNextLoopFile = this.playList.nextLoopFile();
        if (audioFileNextLoopFile == null) {
            return;
        }
        try {
            createMediaPlayerIfNeeded();
            this.mPlayer.setAudioStreamType(3);
            this.mPlayer.setDataSource(getApplicationContext(), audioFileNextLoopFile.getUri());
            this.mState = State.Preparing;
            setUpAsForeground(audioFileNextLoopFile.getTitle() + " (loading)");
            this.mPlayer.prepareAsync();
        } catch (IOException e) {
            Log.e("MusicService", "IOException playing next song: " + e.getMessage());
            e.printStackTrace();
        }
    }

    void playPrevSong() throws IllegalStateException, IOException, SecurityException, IllegalArgumentException {
        this.mState = State.Stopped;
        relaxResources(false);
        AudioFile audioFilePrevFile = this.playList.prevFile();
        if (audioFilePrevFile == null) {
            return;
        }
        try {
            createMediaPlayerIfNeeded();
            this.mPlayer.setAudioStreamType(3);
            this.mPlayer.setDataSource(getApplicationContext(), audioFilePrevFile.getUri());
            this.mState = State.Preparing;
            setUpAsForeground(audioFilePrevFile.getTitle() + " (loading)");
            this.mPlayer.prepareAsync();
        } catch (IOException e) {
            Log.e("MusicService", "IOException playing next song: " + e.getMessage());
            e.printStackTrace();
        }
    }

    void playPrevLoopSong() throws IllegalStateException, IOException, SecurityException, IllegalArgumentException {
        this.mState = State.Stopped;
        relaxResources(false);
        AudioFile audioFilePrevLoopFile = this.playList.prevLoopFile();
        if (audioFilePrevLoopFile == null) {
            return;
        }
        try {
            createMediaPlayerIfNeeded();
            this.mPlayer.setAudioStreamType(3);
            this.mPlayer.setDataSource(getApplicationContext(), audioFilePrevLoopFile.getUri());
            this.mState = State.Preparing;
            setUpAsForeground(audioFilePrevLoopFile.getTitle() + " (loading)");
            this.mPlayer.prepareAsync();
        } catch (IOException e) {
            Log.e("MusicService", "IOException playing next song: " + e.getMessage());
            e.printStackTrace();
        }
    }

    void playRandomSong() throws IllegalStateException, IOException, SecurityException, IllegalArgumentException {
        this.mState = State.Stopped;
        relaxResources(false);
        AudioFile audioFileRandomFile = this.playList.randomFile();
        if (audioFileRandomFile == null) {
            return;
        }
        try {
            createMediaPlayerIfNeeded();
            this.mPlayer.setAudioStreamType(3);
            this.mPlayer.setDataSource(getApplicationContext(), audioFileRandomFile.getUri());
            this.mState = State.Preparing;
            setUpAsForeground(audioFileRandomFile.getTitle() + " (loading)");
            this.mPlayer.prepareAsync();
        } catch (IOException e) {
            Log.e("MusicService", "IOException playing next song: " + e.getMessage());
            e.printStackTrace();
        }
    }

    void playCurrentSong() throws IllegalStateException, IOException, SecurityException, IllegalArgumentException {
        this.mState = State.Stopped;
        relaxResources(false);
        AudioFile current = this.playList.getCurrent();
        if (current == null) {
            return;
        }
        try {
            createMediaPlayerIfNeeded();
            this.mPlayer.setAudioStreamType(3);
            this.mPlayer.setDataSource(getApplicationContext(), current.getUri());
            this.mState = State.Preparing;
            setUpAsForeground(current.getTitle() + " (loading)");
            this.mPlayer.prepareAsync();
        } catch (IOException e) {
            Log.e("MusicService", "IOException playing next song: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override // android.media.MediaPlayer.OnCompletionListener
    public void onCompletion(MediaPlayer mediaPlayer) throws IllegalStateException, IOException, SecurityException, IllegalArgumentException {
        if (this.mRepeat.r != Repeat.one.r) {
            if (this.mShuffle.s != Shuffle.on.s) {
                if (this.mRepeat.r != Repeat.off.r) {
                    if (this.mRepeat.r == Repeat.all.r) {
                        playNextLoopSong();
                        return;
                    }
                    return;
                }
                playNextSong();
                return;
            }
            playRandomSong();
            return;
        }
        playCurrentSong();
    }

    @Override // android.media.MediaPlayer.OnPreparedListener
    public void onPrepared(MediaPlayer mediaPlayer) throws IllegalStateException {
        this.mState = State.Playing;
        updateNotification(this.playList.getCurrent().getTitle());
        configAndStartMediaPlayer();
        broadcastUpdate(ACTION_ON_PREPARED);
    }

    void updateNotification(String str) {
        Intent intent = new Intent(getApplicationContext(), (Class<?>) ActivityMainmenu1.class);
        intent.setFlags(872415232);
        Notification notificationBuild = this.mNotificationBuilder.setContentIntent(PendingIntent.getActivity(getApplicationContext(), 0, intent, 201326592)).setSmallIcon(R.drawable.ic_stat_playing).setAutoCancel(true).setContentTitle(getResources().getString(R.string.app_name)).setContentText(str).build();
        this.mNotification = notificationBuild;
        this.mNotificationManager.notify(1, notificationBuild);
    }

    void setUpAsForeground(String str) {
        Intent intent = new Intent(getApplicationContext(), (Class<?>) ActivityMainmenu1.class);
        intent.setFlags(872415232);
        String strCreateChannel = Build.VERSION.SDK_INT >= 26 ? createChannel() : "";
        PendingIntent activity = PendingIntent.getActivity(getApplicationContext(), 0, intent, 201326592);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(getApplicationContext(), strCreateChannel);
        this.mNotificationBuilder = builder;
        Notification notificationBuild = builder.setContentIntent(activity).setSmallIcon(R.drawable.ic_stat_playing).setTicker(str == null ? str : "").setAutoCancel(true).setContentTitle(getString(R.string.app_name)).setContentText(str).build();
        this.mNotification = notificationBuild;
        startForeground(1, notificationBuild);
    }

    private synchronized String createChannel() {
        NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
        NotificationChannel notificationChannel = new NotificationChannel("snap map channel", "snap map fake location ", 2);
        notificationChannel.enableLights(true);
        notificationChannel.setLightColor(-16776961);
        if (notificationManager != null) {
            notificationManager.createNotificationChannel(notificationChannel);
        } else {
            stopSelf();
        }
        return "snap map channel";
    }

    @Override // android.media.MediaPlayer.OnErrorListener
    public boolean onError(MediaPlayer mediaPlayer, int i, int i2) {
        Toast.makeText(getApplicationContext(), "Media player error! Resetting.", 0).show();
        Log.e(TAG, "Error: what=" + String.valueOf(i) + ", extra=" + String.valueOf(i2));
        this.mState = State.Stopped;
        relaxResources(true);
        giveUpAudioFocus();
        return true;
    }

    @Override // android.app.Service
    public void onDestroy() {
        super.onDestroy();
        Utils.log(TAG, "onDestroy()");
        this.mState = State.Stopped;
        relaxResources(true);
        giveUpAudioFocus();
        if (this.mReceiverTag) {
            this.mReceiverTag = false;
            unregisterReceiver(this.MediaButtonReceiver);
        }
        TelephonyManager telephonyManager = (TelephonyManager) getSystemService("phone");
        if (telephonyManager != null) {
            if (Build.VERSION.SDK_INT >= 31) {
                telephonyManager.unregisterTelephonyCallback(this.myListener);
            } else {
                telephonyManager.listen(this.phoneStateListener, 0);
            }
        }
        this.mAudioManager.abandonAudioFocus(this.mAudioFocusChange);
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return this.stub;
    }

    public int getPosition() {
        MediaPlayer mediaPlayer = this.mPlayer;
        if (mediaPlayer != null) {
            return mediaPlayer.getCurrentPosition();
        }
        return 0;
    }

    public void setShuffle(int i) {
        this.mShuffle.setShuffle(i);
    }

    public void setRepeat(int i) {
        this.mRepeat.setRepeat(i);
    }

    private void broadcastUpdate(String str) {
        sendBroadcast(new Intent(str), "com.jwtian.MUSIC_PERM");
    }

    public void getFocus() {
        Log.d(TAG, "getFouces start...");
        int i = 0;
        while (this.mAudioManager.requestAudioFocus(this.mAudioFocusChange, 3, 2) != 1) {
            i++;
            if (i >= 10) {
                return;
            }
        }
        Log.d(TAG, "getFouces true  i = " + i);
    }
}
