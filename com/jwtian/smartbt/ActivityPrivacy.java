package com.jwtian.smartbt;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

/* loaded from: classes.dex */
public class ActivityPrivacy extends Activity {
    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_privacy);
        ((TextView) findViewById(R.id.txt_privacy)).setText(SmartBT.is_huami ? R.string.privacy_content4 : R.string.privacy_content3);
        findViewById(R.id.title_bar_left_menu).setOnClickListener(new View.OnClickListener() { // from class: com.jwtian.smartbt.ActivityPrivacy.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ActivityPrivacy.this.finish();
            }
        });
    }
}
