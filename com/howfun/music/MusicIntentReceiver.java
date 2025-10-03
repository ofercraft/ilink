package com.howfun.music;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.KeyEvent;

/* loaded from: classes.dex */
public class MusicIntentReceiver extends BroadcastReceiver {
    public static final String ACTION_MEDIA_NEXT = "ACTION_MEDIA_NEXT";
    public static final String ACTION_MEDIA_PAUSE = "ACTION_MEDIA_PAUSE";
    public static final String ACTION_MEDIA_PLAY = "ACTION_MEDIA_PLAY";
    public static final String ACTION_MEDIA_PLAY_PAUSE = "ACTION_MEDIA_PLAY_PAUSE";
    public static final String ACTION_MEDIA_PREVIOUS = "ACTION_MEDIA_PREVIOUS";
    public static final String ACTION_MEDIA_STOP = "ACTION_MEDIA_STOP";

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        KeyEvent keyEvent = (KeyEvent) intent.getParcelableExtra("android.intent.extra.KEY_EVENT");
        if ("android.intent.action.MEDIA_BUTTON".equals(action)) {
            int keyCode = keyEvent.getKeyCode();
            if (keyEvent.getAction() == 1) {
                StringBuilder sb = new StringBuilder();
                if (87 == keyCode) {
                    context.sendBroadcast(new Intent(ACTION_MEDIA_NEXT));
                    sb.append("KEYCODE_MEDIA_NEXT");
                }
                if (85 == keyCode) {
                    context.sendBroadcast(new Intent(ACTION_MEDIA_PLAY_PAUSE));
                    sb.append("KEYCODE_MEDIA_PLAY_PAUSE");
                }
                if (126 == keyCode) {
                    context.sendBroadcast(new Intent(ACTION_MEDIA_PLAY));
                    sb.append("KEYCODE_MEDIA_PLAY");
                }
                if (127 == keyCode) {
                    context.sendBroadcast(new Intent(ACTION_MEDIA_PAUSE));
                    sb.append("KEYCODE_MEDIA_PAUSE");
                }
                if (79 == keyCode) {
                    sb.append("KEYCODE_HEADSETHOOK");
                }
                if (88 == keyCode) {
                    context.sendBroadcast(new Intent(ACTION_MEDIA_PREVIOUS));
                    sb.append("KEYCODE_MEDIA_PREVIOUS");
                }
                if (86 == keyCode) {
                    sb.append("KEYCODE_MEDIA_STOP");
                    context.sendBroadcast(new Intent(ACTION_MEDIA_STOP));
                }
                Log.i("info", sb.toString());
                if (isOrderedBroadcast()) {
                    abortBroadcast();
                }
            }
        }
    }
}
