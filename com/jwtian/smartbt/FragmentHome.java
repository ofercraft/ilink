package com.jwtian.smartbt;

import android.app.Activity;
import android.content.res.Resources;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TabHost;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTabHost;
import com.howfun.music.FragmentMusic;

/* loaded from: classes.dex */
public class FragmentHome extends Fragment {
    private SmartBT app;
    OnTabClickListener mtListener;
    private View parentView;
    public FragmentTabHost mTabHost = null;
    public int currTab = 0;
    private View indicator = null;

    public interface OnTabClickListener {
        void OnTabClick(int i);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_home, viewGroup, false);
        this.parentView = viewInflate;
        FragmentTabHost fragmentTabHost = (FragmentTabHost) viewInflate.findViewById(android.R.id.tabhost);
        this.mTabHost = fragmentTabHost;
        fragmentTabHost.setup(getActivity(), getChildFragmentManager(), R.id.realtabcontent);
        this.app = (SmartBT) getActivity().getApplicationContext();
        Resources resources = getResources();
        this.indicator = getIndicatorView(resources.getString(R.string.lamp), R.drawable.lamp_selector, R.layout.bottom_indicator);
        FragmentTabHost fragmentTabHost2 = this.mTabHost;
        fragmentTabHost2.addTab(fragmentTabHost2.newTabSpec(resources.getString(R.string.lamp)).setIndicator(this.indicator), FragmentLamp.class, null);
        if ((SmartBT.on_line_decive & 128) == 0) {
            if (AppInfo.getInstance().geton_line_decive() == 0) {
                this.indicator = getIndicatorView(resources.getString(R.string.color_temp), R.drawable.warm_selector, R.layout.bottom_indicator);
                FragmentTabHost fragmentTabHost3 = this.mTabHost;
                fragmentTabHost3.addTab(fragmentTabHost3.newTabSpec(resources.getString(R.string.color_temp)).setIndicator(this.indicator), FragmentWarm.class, null);
            }
        } else {
            this.indicator = getIndicatorView(resources.getString(R.string.color_temp), R.drawable.warm_selector, R.layout.bottom_indicator);
            FragmentTabHost fragmentTabHost4 = this.mTabHost;
            fragmentTabHost4.addTab(fragmentTabHost4.newTabSpec(resources.getString(R.string.color_temp)).setIndicator(this.indicator), FragmentWarm.class, null);
        }
        if (this.app.privacyState == 1) {
            this.indicator = getIndicatorView(resources.getString(R.string.music), R.drawable.music_selector, R.layout.bottom_indicator);
            FragmentTabHost fragmentTabHost5 = this.mTabHost;
            fragmentTabHost5.addTab(fragmentTabHost5.newTabSpec(resources.getString(R.string.music)).setIndicator(this.indicator), FragmentMusic.class, null);
        }
        if ((SmartBT.on_line_decive & 8192) == 8192) {
            this.indicator = getIndicatorView(resources.getString(R.string.scene), R.drawable.scene_selector, R.layout.bottom_indicator);
            FragmentTabHost fragmentTabHost6 = this.mTabHost;
            fragmentTabHost6.addTab(fragmentTabHost6.newTabSpec(resources.getString(R.string.scene)).setIndicator(this.indicator), FragmentScene2.class, null);
        } else {
            this.indicator = getIndicatorView(resources.getString(R.string.scene), R.drawable.scene_selector, R.layout.bottom_indicator);
            FragmentTabHost fragmentTabHost7 = this.mTabHost;
            fragmentTabHost7.addTab(fragmentTabHost7.newTabSpec(resources.getString(R.string.scene)).setIndicator(this.indicator), FragmentScene.class, null);
        }
        this.mTabHost.setOnTabChangedListener(new TabHost.OnTabChangeListener() { // from class: com.jwtian.smartbt.FragmentHome.1
            private SmartBT app;

            @Override // android.widget.TabHost.OnTabChangeListener
            public void onTabChanged(String str) {
                int currentTab = FragmentHome.this.mTabHost.getCurrentTab();
                if (currentTab == 0) {
                    Log.i("SmartBT", " SLAVE_LED_STATUS000");
                    SmartBTCommand.COMMAND_HI(SmartBTCommand.SLAVE_GET_MULIT_LED_STATUS);
                    SmartBTCommand.COMMAND_LO(SmartBTCommand.SLAVE_GET_MULIT_LED_STATUS);
                } else if (currentTab == 2) {
                    SmartBTCommand.COMMAND_HI(SmartBTCommand.SLAVE_SELECT_MODE);
                    SmartBTCommand.COMMAND_LO(SmartBTCommand.SLAVE_SELECT_MODE);
                }
                SmartBT smartBT = (SmartBT) FragmentHome.this.getActivity().getApplicationContext();
                this.app = smartBT;
                if (currentTab == 2 && smartBT.privacyState == 0) {
                    currentTab = 3;
                }
                FragmentHome.this.mtListener.OnTabClick(currentTab);
            }
        });
        this.mTabHost.setCurrentTab(this.currTab);
        return this.parentView;
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        this.mTabHost = null;
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // androidx.fragment.app.Fragment
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        try {
            this.mtListener = (OnTabClickListener) activity;
        } catch (ClassCastException unused) {
            throw new ClassCastException(activity.toString() + " must implement");
        }
    }

    private View getIndicatorView(String str, int i, int i2) {
        View viewInflate = getActivity().getLayoutInflater().inflate(i2, (ViewGroup) null);
        ((TextView) viewInflate.findViewById(R.id.tabText)).setText(str);
        ((ImageView) viewInflate.findViewById(R.id.tabImage)).setImageResource(i);
        return viewInflate;
    }
}
