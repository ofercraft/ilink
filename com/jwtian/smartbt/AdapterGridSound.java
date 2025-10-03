package com.jwtian.smartbt;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.TextView;

/* loaded from: classes.dex */
public class AdapterGridSound extends BaseAdapter {
    private Context context;
    private Integer[] mThumbIds = {Integer.valueOf(R.string.pop), Integer.valueOf(R.string.classical), Integer.valueOf(R.string.jazz), Integer.valueOf(R.string.bass), Integer.valueOf(R.string.flat)};
    float scale;

    @Override // android.widget.Adapter
    public Object getItem(int i) {
        return null;
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return 0L;
    }

    public AdapterGridSound(Context context) {
        this.context = null;
        this.context = context;
        this.scale = context.getResources().getDisplayMetrics().density;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.mThumbIds.length;
    }

    @Override // android.widget.Adapter
    public View getView(int i, View view, ViewGroup viewGroup) {
        TextView textView;
        if (view == null) {
            textView = new TextView(this.context);
            float f = this.scale;
            textView.setLayoutParams(new AbsListView.LayoutParams((int) ((70.0f * f) + 0.5f), (int) ((f * 40.0f) + 0.5f)));
            textView.setGravity(17);
        } else {
            textView = (TextView) view;
        }
        textView.setText(this.mThumbIds[i].intValue());
        return textView;
    }
}
