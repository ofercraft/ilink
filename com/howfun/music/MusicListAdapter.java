package com.howfun.music;

import android.content.Context;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;
import com.jwtian.smartbt.R;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
public class MusicListAdapter extends BaseAdapter implements Filterable {
    private final int iconId;
    private Context mContext;
    private int mDropDownResource;
    private ArrayFilter mFilter;
    private LayoutInflater mInflater;
    private List<AudioFile> mObjects;
    private ArrayList<AudioFile> mOriginalValues;
    private int mResource;
    private final int textId;
    private final int textId2;
    private final Object mLock = new Object();
    private int mFieldId = 0;
    private boolean mNotifyOnChange = true;

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    public MusicListAdapter(Context context, int i, int i2, List<AudioFile> list, int i3, int i4, int i5) {
        init(context, i, i2, list);
        this.iconId = i3;
        this.textId = i4;
        this.textId2 = i5;
    }

    public void add(AudioFile audioFile) {
        if (this.mOriginalValues != null) {
            synchronized (this.mLock) {
                this.mOriginalValues.add(audioFile);
                if (this.mNotifyOnChange) {
                    notifyDataSetChanged();
                }
            }
            return;
        }
        this.mObjects.add(audioFile);
        if (this.mNotifyOnChange) {
            notifyDataSetChanged();
        }
    }

    public void addAll(Collection<? extends AudioFile> collection) {
        if (this.mOriginalValues != null) {
            synchronized (this.mLock) {
                this.mOriginalValues.addAll(collection);
                if (this.mNotifyOnChange) {
                    notifyDataSetChanged();
                }
            }
            return;
        }
        this.mObjects.addAll(collection);
        if (this.mNotifyOnChange) {
            notifyDataSetChanged();
        }
    }

    public void addAll(AudioFile... audioFileArr) {
        int i = 0;
        if (this.mOriginalValues != null) {
            synchronized (this.mLock) {
                int length = audioFileArr.length;
                while (i < length) {
                    this.mOriginalValues.add(audioFileArr[i]);
                    i++;
                }
                if (this.mNotifyOnChange) {
                    notifyDataSetChanged();
                }
            }
            return;
        }
        int length2 = audioFileArr.length;
        while (i < length2) {
            this.mObjects.add(audioFileArr[i]);
            i++;
        }
        if (this.mNotifyOnChange) {
            notifyDataSetChanged();
        }
    }

    public void insert(AudioFile audioFile, int i) {
        if (this.mOriginalValues != null) {
            synchronized (this.mLock) {
                this.mOriginalValues.add(i, audioFile);
                if (this.mNotifyOnChange) {
                    notifyDataSetChanged();
                }
            }
            return;
        }
        this.mObjects.add(i, audioFile);
        if (this.mNotifyOnChange) {
            notifyDataSetChanged();
        }
    }

    public void remove(AudioFile audioFile) {
        if (this.mOriginalValues != null) {
            synchronized (this.mLock) {
                this.mOriginalValues.remove(audioFile);
            }
        } else {
            this.mObjects.remove(audioFile);
        }
        if (this.mNotifyOnChange) {
            notifyDataSetChanged();
        }
    }

    public void clear() {
        if (this.mOriginalValues != null) {
            synchronized (this.mLock) {
                this.mOriginalValues.clear();
            }
        } else {
            this.mObjects.clear();
        }
        if (this.mNotifyOnChange) {
            notifyDataSetChanged();
        }
    }

    public void sort(Comparator<? super AudioFile> comparator) {
        Collections.sort(this.mObjects, comparator);
        if (this.mNotifyOnChange) {
            notifyDataSetChanged();
        }
    }

    @Override // android.widget.BaseAdapter
    public void notifyDataSetChanged() {
        super.notifyDataSetChanged();
        this.mNotifyOnChange = true;
    }

    public void setNotifyOnChange(boolean z) {
        this.mNotifyOnChange = z;
    }

    private void init(Context context, int i, int i2, List<AudioFile> list) {
        this.mContext = context;
        this.mInflater = (LayoutInflater) context.getSystemService("layout_inflater");
        this.mDropDownResource = i;
        this.mResource = i;
        this.mObjects = list;
        this.mFieldId = i2;
    }

    public Context getContext() {
        return this.mContext;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.mObjects.size();
    }

    @Override // android.widget.Adapter
    public AudioFile getItem(int i) {
        return this.mObjects.get(i);
    }

    public int getPosition(AudioFile audioFile) {
        return this.mObjects.indexOf(audioFile);
    }

    @Override // android.widget.Adapter
    public View getView(int i, View view, ViewGroup viewGroup) {
        return createViewFromResource(i, view, viewGroup, this.mResource);
    }

    private View createViewFromResource(int i, View view, ViewGroup viewGroup, int i2) {
        if (view == null) {
            view = this.mInflater.inflate(i2, viewGroup, false);
        }
        AudioFile item = getItem(i);
        ImageView imageView = (ImageView) view.findViewById(this.iconId);
        try {
            imageView.setImageBitmap(BitmapFactory.decodeStream(this.mContext.getContentResolver().openInputStream(item.getImageUri())));
        } catch (FileNotFoundException unused) {
            imageView.setImageResource(R.drawable.music_img_default);
        }
        ((TextView) view.findViewById(this.textId)).setText(item.getTitle());
        int i3 = this.textId2;
        if (i3 != 0) {
            ((TextView) view.findViewById(i3)).setText(item.getArtist());
        }
        return view;
    }

    public void setDropDownViewResource(int i) {
        this.mDropDownResource = i;
    }

    @Override // android.widget.BaseAdapter, android.widget.SpinnerAdapter
    public View getDropDownView(int i, View view, ViewGroup viewGroup) {
        return createViewFromResource(i, view, viewGroup, this.mDropDownResource);
    }

    public static ArrayAdapter<CharSequence> createFromResource(Context context, int i, int i2) {
        return new ArrayAdapter<>(context, i2, context.getResources().getTextArray(i));
    }

    @Override // android.widget.Filterable
    public Filter getFilter() {
        if (this.mFilter == null) {
            this.mFilter = new ArrayFilter();
        }
        return this.mFilter;
    }

    private class ArrayFilter extends Filter {
        private ArrayFilter() {
        }

        @Override // android.widget.Filter
        protected Filter.FilterResults performFiltering(CharSequence charSequence) {
            Filter.FilterResults filterResults = new Filter.FilterResults();
            if (MusicListAdapter.this.mOriginalValues == null) {
                synchronized (MusicListAdapter.this.mLock) {
                    MusicListAdapter.this.mOriginalValues = new ArrayList(MusicListAdapter.this.mObjects);
                }
            }
            if (charSequence == null || charSequence.length() == 0) {
                synchronized (MusicListAdapter.this.mLock) {
                    ArrayList arrayList = new ArrayList(MusicListAdapter.this.mOriginalValues);
                    filterResults.values = arrayList;
                    filterResults.count = arrayList.size();
                }
            } else {
                String[] strArrSplit = charSequence.toString().toLowerCase().split(" ");
                ArrayList arrayList2 = new ArrayList();
                Iterator it = MusicListAdapter.this.mOriginalValues.iterator();
                while (it.hasNext()) {
                    AudioFile audioFile = (AudioFile) it.next();
                    int length = strArrSplit.length;
                    boolean z = false;
                    int i = 0;
                    while (true) {
                        if (i >= length) {
                            z = true;
                            break;
                        }
                        String str = strArrSplit[i];
                        if (!audioFile.getAlbum().toLowerCase().contains(str) && !audioFile.getArtist().toLowerCase().contains(str) && !audioFile.getTitle().toLowerCase().contains(str)) {
                            break;
                        }
                        i++;
                    }
                    if (z) {
                        arrayList2.add(audioFile);
                    }
                }
                filterResults.values = arrayList2;
                filterResults.count = arrayList2.size();
            }
            return filterResults;
        }

        @Override // android.widget.Filter
        protected void publishResults(CharSequence charSequence, Filter.FilterResults filterResults) {
            MusicListAdapter.this.mObjects = (List) filterResults.values;
            if (filterResults.count > 0) {
                MusicListAdapter.this.notifyDataSetChanged();
            } else {
                MusicListAdapter.this.notifyDataSetInvalidated();
            }
        }
    }
}
