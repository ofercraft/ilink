package com.howfun.music;

import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.preference.PreferenceManager;
import android.provider.MediaStore;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import androidx.fragment.app.Fragment;
import com.howfun.music.control.IMusicService;
import com.jwtian.smartbt.ActivityMainmenu1;
import com.jwtian.smartbt.AdapterGridWebMusic;
import com.jwtian.smartbt.R;
import com.jwtian.smartbt.SmartBT;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import pub.devrel.easypermissions.AfterPermissionGranted;
import pub.devrel.easypermissions.EasyPermissions;
import pub.devrel.easypermissions.PermissionRequest;

/* loaded from: classes.dex */
public class FragmentMusic extends Fragment {
    private static final boolean D = true;
    public static final int RC_MUSIC = 7121;
    protected static final String TAG = "MusicPlayerTabWidget";
    private AlertDialog alertDialog;
    private SmartBT app;
    private AudioManager audioManager1;
    private int btState;
    private AlertDialog dialog;
    BluetoothDevice mDevice;
    private ProgressBar progressBar;
    private View rootView;
    private WebView web_temp;
    webOnItemClickListener webgridListenr;
    public static PlayList playList = PlayList.instance;
    public static String[] mPermissions1 = {"android.permission.READ_EXTERNAL_STORAGE", "android.permission.WRITE_EXTERNAL_STORAGE", "android.permission.READ_PHONE_STATE"};
    private int[] images = {R.drawable.kuwo, R.drawable.baidu, R.drawable.ximalaya, R.drawable.kugou, R.drawable.shouyin, R.drawable.ertong};
    private String LastAddress = null;
    private ServiceConnection mConnection = new ServiceConnection() { // from class: com.howfun.music.FragmentMusic.4
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            FragmentMusic.this.app.mService = IMusicService.Stub.asInterface(iBinder);
            FragmentMusic.this.updatePlayingInfo();
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName componentName) {
            Utils.log(FragmentMusic.TAG, "onService disconnected.");
            FragmentMusic.this.app.mService = null;
        }
    };

    public interface webOnItemClickListener {
        void gridItemClick();
    }

    public void changeFile(AudioFile audioFile) {
    }

    /* JADX INFO: Access modifiers changed from: private */
    @AfterPermissionGranted(RC_MUSIC)
    public void RequestMusicPermission() throws IllegalAccessException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (EasyPermissions.hasPermissions(getActivity(), ActivityMainmenu1.getMusicRequiredPermissions())) {
            buildMusicFiles();
        } else {
            EasyPermissions.requestPermissions(new PermissionRequest.Builder(this, RC_MUSIC, ActivityMainmenu1.getMusicRequiredPermissions()).setRationale(R.string.music_permission_rationale).setPositiveButtonText(R.string.ok).setNegativeButtonText(R.string.cancel).setTheme(2131689543).build());
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i == 7121 && EasyPermissions.hasPermissions(getActivity(), ActivityMainmenu1.getMusicRequiredPermissions())) {
            this.rootView.findViewById(R.id.permission).setVisibility(8);
            buildMusicFiles();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
    }

    private boolean isValidMacAddress(String str) {
        return BluetoothAdapter.checkBluetoothAddress(str);
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.app = (SmartBT) getActivity().getApplicationContext();
        SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(getActivity());
        this.btState = defaultSharedPreferences.getInt("btState", 0);
        this.app.privacyState = defaultSharedPreferences.getInt("privacyState", 0);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        if (this.rootView == null) {
            this.rootView = layoutInflater.inflate(R.layout.fragment_music, viewGroup, false);
            this.app = (SmartBT) getActivity().getApplicationContext();
            View view = this.rootView;
            if (EasyPermissions.hasPermissions(getActivity(), ActivityMainmenu1.getMusicRequiredPermissions())) {
                buildMusicFiles();
            } else {
                view.findViewById(R.id.permission).setVisibility(0);
            }
        }
        ViewGroup viewGroup2 = (ViewGroup) this.rootView.getParent();
        if (viewGroup2 != null) {
            viewGroup2.removeView(this.rootView);
        }
        this.rootView.findViewById(R.id.permission).setOnClickListener(new View.OnClickListener() { // from class: com.howfun.music.FragmentMusic.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) throws IllegalAccessException, SecurityException, IllegalArgumentException, InvocationTargetException {
                FragmentMusic.this.RequestMusicPermission();
            }
        });
        return this.rootView;
    }

    private void buildMusicFiles() {
        this.rootView.findViewById(R.id.permission).setVisibility(8);
        WebView webView = (WebView) this.rootView.findViewById(R.id.webView);
        this.web_temp = webView;
        webView.setVisibility(8);
        this.app.gridView = (GridView) this.rootView.findViewById(R.id.gv_web);
        this.app.gridView.setAdapter((ListAdapter) new AdapterGridWebMusic(getActivity(), this.images));
        this.app.gridView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.howfun.music.FragmentMusic.2
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
                FragmentMusic.this.webgridListenr.gridItemClick();
                FragmentMusic.this.app.gridView.setVisibility(8);
                if (FragmentMusic.this.app.mService != null) {
                    try {
                        FragmentMusic.this.app.mService.processStopRequest();
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                }
                FragmentMusic.this.app.webview = FragmentMusic.this.web_temp;
                FragmentMusic.this.app.webview.getSettings().setJavaScriptEnabled(true);
                FragmentMusic.this.app.webview.getSettings().setJavaScriptCanOpenWindowsAutomatically(true);
                FragmentMusic.this.app.webview.getSettings().setSupportZoom(true);
                FragmentMusic.this.app.webview.getSettings().setBuiltInZoomControls(true);
                FragmentMusic.this.app.webview.getSettings().setUseWideViewPort(true);
                FragmentMusic.this.app.webview.getSettings().setLoadWithOverviewMode(true);
                FragmentMusic.this.app.webview.getSettings().setDomStorageEnabled(true);
                FragmentMusic.this.app.webview.getSettings().setAllowFileAccess(true);
                if (i == 0) {
                    FragmentMusic.this.app.webview.loadUrl("https://www.kuwo.cn");
                }
                if (i == 1) {
                    FragmentMusic.this.app.webview.loadUrl("http://music.baidu.com/");
                }
                if (i == 2) {
                    FragmentMusic.this.app.webview.loadUrl("http://m.ximalaya.com/");
                }
                if (i == 3) {
                    FragmentMusic.this.app.webview.loadUrl("http://m.kugou.com/");
                }
                if (i == 4) {
                    FragmentMusic.this.app.webview.loadUrl("http://m.qingting.fm/categories/5");
                }
                if (i == 5) {
                    FragmentMusic.this.app.webview.loadUrl("http://m.ximalaya.com/ertong");
                }
                FragmentMusic.this.app.webview.setWebViewClient(new HelloWebViewClient());
                FragmentMusic.this.app.webview.setVisibility(0);
            }
        });
        playList.frontEnd = this;
        List<AudioFile> listScanFiles = scanFiles();
        Iterator<AudioFile> it = listScanFiles.iterator();
        while (true) {
            boolean z = false;
            if (!it.hasNext()) {
                break;
            }
            AudioFile next = it.next();
            Iterator<AudioFile> it2 = playList.files.iterator();
            while (true) {
                if (!it2.hasNext()) {
                    break;
                }
                if (next.getUri().equals(it2.next().getUri())) {
                    z = true;
                    break;
                }
            }
            if (!z) {
                playList.files.add(next);
            }
        }
        final MusicListAdapter musicListAdapter = new MusicListAdapter(getActivity(), R.layout.list_item_music, R.id.tv_name, listScanFiles, R.id.icon, R.id.tv_name, R.id.tv_artist);
        this.app.fileListView = (ListView) this.rootView.findViewById(R.id.fileListView);
        this.app.fileListView.setTextFilterEnabled(true);
        this.app.fileListView.setAdapter((ListAdapter) musicListAdapter);
        if (getResources().getConfiguration().locale.getCountry().equals("CN") && this.app.lastAddress != null) {
            this.app.fileListView.setVisibility(8);
        }
        this.app.fileListView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.howfun.music.FragmentMusic.3
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
                AudioFile item = musicListAdapter.getItem(i);
                int iIndexOf = FragmentMusic.playList.files.indexOf(item);
                if (iIndexOf == -1) {
                    FragmentMusic.playList.files.add(0, item);
                    FragmentMusic.playList.setNextItem(0);
                } else {
                    FragmentMusic.playList.setNextItem(iIndexOf);
                }
                if (FragmentMusic.this.app.mService != null) {
                    try {
                        FragmentMusic.this.app.mService.processPlayNowRequest();
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                }
                FragmentMusic.this.startActivity(new Intent(FragmentMusic.this.getActivity(), (Class<?>) ActivityMusicPlay.class));
            }
        });
        if (getResources().getConfiguration().locale.getCountry().equals("CN") && isValidMacAddress(this.app.lastAddress)) {
            this.app.fileListView.setVisibility(8);
        } else {
            this.app.fileListView.setVisibility(0);
            this.app.gridView.setVisibility(8);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // androidx.fragment.app.Fragment
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        this.webgridListenr = (webOnItemClickListener) activity;
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        Utils.log(TAG, "OnStart(), unbind Music service.");
        Intent intent = new Intent(getActivity(), (Class<?>) MusicService.class);
        getActivity().startService(intent);
        getActivity().bindService(intent, this.mConnection, 1);
        updatePlayingInfo();
    }

    @Override // androidx.fragment.app.Fragment
    public void onStop() {
        super.onStop();
        Utils.log(TAG, "OnStop(), unbind Music service.");
        if (this.mConnection != null) {
            getActivity().unbindService(this.mConnection);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        Utils.log(TAG, "OnDestroy(), unbind Music service.");
    }

    private List<AudioFile> scanFiles() {
        ArrayList arrayList = new ArrayList();
        Cursor cursorQuery = getActivity().getBaseContext().getContentResolver().query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, new String[]{"_id", "artist", "album", "album_id", "track", "title", "duration"}, "IS_MUSIC", null, "Artist, Album, Track, Title");
        if (cursorQuery != null) {
            while (cursorQuery.moveToNext()) {
                arrayList.add(new AudioFile(cursorQuery.getLong(0), cursorQuery.getString(1), cursorQuery.getString(2), cursorQuery.getLong(3), cursorQuery.getInt(4), cursorQuery.getString(5), cursorQuery.getLong(6)));
            }
        }
        return arrayList;
    }

    protected void updatePlayingInfo() {
        if (this.app.mService != null) {
            try {
                this.app.mService.getCurDisplayStr();
                this.app.mService.getAlbumUri();
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (i != 4 || !this.app.webview.canGoBack()) {
            return false;
        }
        this.app.webview.goBack();
        return true;
    }

    private class HelloWebViewClient extends WebViewClient {
        @Override // android.webkit.WebViewClient
        public void onPageFinished(WebView webView, String str) {
        }

        private HelloWebViewClient() {
        }

        @Override // android.webkit.WebViewClient
        public boolean shouldOverrideUrlLoading(WebView webView, String str) {
            if (!str.startsWith("https://m.ximalaya")) {
                return (str.startsWith("kwapp:") || str.startsWith("http:") || str.startsWith("xiami:") || str.startsWith("https:") || str.startsWith("kwapp:")) ? false : true;
            }
            Log.i("info", "url33333:" + str);
            webView.loadUrl(str);
            return false;
        }

        @Override // android.webkit.WebViewClient
        public void onPageStarted(WebView webView, String str, Bitmap bitmap) {
            super.onPageStarted(webView, str, bitmap);
        }

        @Override // android.webkit.WebViewClient
        public void onReceivedError(WebView webView, int i, String str, String str2) {
            super.onReceivedError(webView, i, str, str2);
        }
    }

    public void setwebmusic() {
        this.app.fileListView.setVisibility(8);
        this.app.gridView.setVisibility(0);
        this.app.webview.setVisibility(8);
    }

    public void setphonemusic() {
        this.app.fileListView.setVisibility(0);
        this.app.gridView.setVisibility(8);
        this.app.webview.setVisibility(8);
    }
}
