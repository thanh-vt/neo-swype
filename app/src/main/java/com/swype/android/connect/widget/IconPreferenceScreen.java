package com.swype.android.connect.widget;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.preference.Preference;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.swype.android.inputmethod.R;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: classes.dex */
public class IconPreferenceScreen extends Preference {
    private Drawable icon;
    private final int maxLines;
    private boolean useBaseClass;

    public IconPreferenceScreen(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public IconPreferenceScreen(Context context, AttributeSet attrs, int defStyle) {
        this(context, attrs, 0, true);
    }

    public IconPreferenceScreen(Context context, AttributeSet attrs, int defStyle, boolean allowDefaultIcon) {
        super(context, attrs, defStyle);
        this.useBaseClass = true;
        this.maxLines = 30;
        this.useBaseClass = false;
        try {
            Method[] methods = Class.forName("android.preference.Preference").getDeclaredMethods();
            for (Method method : methods) {
                if (method.getName().equals("getIcon")) {
                    this.useBaseClass = true;
                    break;
                }
            }
        } catch (ClassNotFoundException e) {
            this.useBaseClass = false;
        }
        if (!this.useBaseClass && allowDefaultIcon) {
            setLayoutResource(R.layout.connect_preference_icon);
            int id = context.getResources().getIdentifier("ic_connect_logo", "drawable", "com.swype.android.inputmethod");
            if (id > 0) {
                this.icon = context.getPackageManager().getDrawable("com.swype.android.inputmethod", id, context.getApplicationInfo());
            }
        }
    }

    @Override // android.preference.Preference
    public void onBindView(View view) {
        ImageView imageView;
        super.onBindView(view);
        if (!this.useBaseClass && (imageView = (ImageView) view.findViewById(android.R.id.icon)) != null && this.icon != null) {
            imageView.setImageDrawable(this.icon);
        }
        TextView textView = (TextView) view.findViewById(android.R.id.summary);
        if (textView != null) {
            textView.setMaxLines(30);
        }
    }

    @Override // android.preference.Preference
    public void setIcon(Drawable icon) {
        if (this.useBaseClass) {
            super.setIcon(icon);
            return;
        }
        if (icon != this.icon) {
            if (icon == null || !icon.equals(this.icon)) {
                this.icon = icon;
                notifyChanged();
            }
        }
    }

    @Override // android.preference.Preference
    public Drawable getIcon() {
        return this.useBaseClass ? super.getIcon() : this.icon;
    }
}
