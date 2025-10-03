package com.jwtian.smartbt;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;

/* loaded from: classes.dex */
public class AdapterGridMenu extends BaseAdapter {
    private Context context;
    private final int[] images;
    private final String[] names;

    @Override // android.widget.Adapter
    public Object getItem(int i) {
        return null;
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return 0L;
    }

    public AdapterGridMenu(Context context, String[] strArr, int[] iArr) {
        this.context = context;
        this.names = strArr;
        this.images = iArr;
    }

    @Override // android.widget.Adapter
    public View getView(int i, View view, ViewGroup viewGroup) {
        LayoutInflater layoutInflater = (LayoutInflater) this.context.getSystemService("layout_inflater");
        if (view != null) {
            return view;
        }
        new View(this.context);
        View viewInflate = layoutInflater.inflate(R.layout.adapter_grid_menu, (ViewGroup) null);
        ((ImageView) viewInflate.findViewById(R.id.grid_item_image)).setImageResource(this.images[i]);
        return viewInflate;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.images.length;
    }
}
