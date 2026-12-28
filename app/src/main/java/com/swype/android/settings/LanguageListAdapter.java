package com.swype.android.settings;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Checkable;
import android.widget.RadioButton;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class LanguageListAdapter extends BaseAdapter {
    private final int checkableId;
    private final Context context;
    private final int labelId;
    private final int layoutId;
    private final CharSequence[] names;
    private final int selected;

    public LanguageListAdapter(Context context, CharSequence[] names, int selected, int layoutId, int labelId, int checkableId) {
        this.context = context;
        this.names = names;
        this.selected = selected;
        this.layoutId = layoutId;
        this.labelId = labelId;
        this.checkableId = checkableId;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.names.length;
    }

    @Override // android.widget.Adapter
    public Object getItem(int position) {
        return this.names[position];
    }

    @Override // android.widget.Adapter
    public long getItemId(int position) {
        return position;
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public boolean hasStableIds() {
        return true;
    }

    @Override // android.widget.Adapter
    public View getView(int position, View view, ViewGroup parent) {
        if (view == null) {
            LayoutInflater inflater = LayoutInflater.from(this.context);
            view = inflater.inflate(this.layoutId, parent, false);
            TextView label = (TextView) view.findViewById(this.labelId);
            RadioButton button = (RadioButton) view.findViewById(this.checkableId);
            view.setTag(new Holder(label, button));
        }
        Holder holder = (Holder) view.getTag();
        holder.label.setText(this.names[position]);
        holder.checkable.setChecked(position == this.selected);
        return view;
    }

    private static class Holder {
        public final Checkable checkable;
        public final TextView label;

        public Holder(TextView label, Checkable button) {
            this.label = label;
            this.checkable = button;
        }
    }
}
