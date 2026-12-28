package com.swype.android.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import com.swype.android.inputmethod.R;
import com.swype.android.inputmethod.SwypeApplication;
import com.swype.android.inputmethod.SwypeInputMethod;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class NavigationBar extends RelativeLayout {
    private static final String BUTTON_BACKGROUND = "textbutton";
    private static final String LAYOUT_BACKGROUND = "background";
    LinearLayout btnLayout;
    GlowCanvas glowCanvas;
    Handler handler;
    SwypeInputMethod inputMethod;

    public NavigationBar(SwypeInputMethod inputMethod, Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.handler = new Handler();
        init(inputMethod);
    }

    public NavigationBar(SwypeInputMethod inputMethod, Context context, AttributeSet attrs) {
        super(context, attrs);
        this.handler = new Handler();
        init(inputMethod);
    }

    public NavigationBar(SwypeInputMethod inputMethod, Context context) {
        super(context);
        this.handler = new Handler();
        init(inputMethod);
    }

    private void init(SwypeInputMethod inputMethod) {
        this.inputMethod = inputMethod;
        this.btnLayout = new LinearLayout(getContext());
        this.btnLayout.setId(R.id.nav_bar_buttons);
        RelativeLayout.LayoutParams btnLayoutParams = new RelativeLayout.LayoutParams(-1, -2);
        this.btnLayout.setLayoutParams(btnLayoutParams);
        this.btnLayout.setOrientation(0);
        addView(this.btnLayout);
        this.glowCanvas = new GlowCanvas(getContext());
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-2, -2);
        layoutParams.addRule(5, this.btnLayout.getId());
        layoutParams.addRule(7, this.btnLayout.getId());
        layoutParams.addRule(6, this.btnLayout.getId());
        layoutParams.addRule(8, this.btnLayout.getId());
        this.glowCanvas.setLayoutParams(layoutParams);
        addView(this.glowCanvas);
        Drawable drawable = KeyboardBitmapManager.getDrawableByName(getContext(), completeAssetName(LAYOUT_BACKGROUND), false, false);
        if (drawable != null) {
            setBackgroundDrawable(drawable);
        }
    }

    public void addCommand(String title, int vkc) {
        Button button = new Button(getContext());
        button.setText(title);
        addCommand(button, vkc);
    }

    public void addCommandWithImage(String imageName, int vkc) {
        Drawable drawable = KeyboardBitmapManager.getDrawableByName(getContext(), completeAssetName(imageName), false, false);
        ImageButton button = new ImageButton(getContext());
        button.setImageDrawable(drawable);
        addCommand(button, vkc);
    }

    public void addCommand(View view, int vkc) {
        Drawable drawable = KeyboardBitmapManager.getDrawableByName(getContext(), completeAssetName(BUTTON_BACKGROUND), false, false);
        if (drawable != null) {
            view.setBackgroundDrawable(drawable);
        }
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -1, 1.0f);
        view.setLayoutParams(layoutParams);
        view.setPadding(0, 10, 0, 10);
        view.setOnTouchListener(new TouchListener(vkc));
        this.btnLayout.addView(view);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String completeAssetName(String asset) {
        return ((SwypeApplication) getContext().getApplicationContext()).getSwypeCore().getActiveDisplayFile(asset);
    }

    private class TouchListener implements View.OnTouchListener, Runnable {
        private static final int AUTO_REPEAT_INTERVAL = 150;
        private static final int HOLD_INTERVAL = 750;
        private boolean isRepeating;
        private int vkc;

        public TouchListener(int vkc) {
            this.vkc = vkc;
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.view.View.OnTouchListener
        public boolean onTouch(View view, MotionEvent event) {
            switch (event.getAction()) {
                case 0:
                    Rect rect = new Rect();
                    view.getHitRect(rect);
                    NavigationBar.this.glowCanvas.addGlow(rect);
                    this.isRepeating = false;
                    NavigationBar.this.handler.postDelayed(this, 750L);
                    return false;
                case 1:
                case 3:
                    Rect rect2 = new Rect();
                    view.getHitRect(rect2);
                    NavigationBar.this.glowCanvas.removeGlow(rect2);
                    if (!this.isRepeating) {
                        performClick();
                    }
                    NavigationBar.this.handler.removeCallbacks(this);
                    this.isRepeating = false;
                    return false;
                case 2:
                default:
                    return false;
            }
        }

        @Override // java.lang.Runnable
        public void run() {
            this.isRepeating = true;
            performClick();
            NavigationBar.this.handler.postDelayed(this, 150L);
        }

        private void performClick() {
            NavigationBar.this.inputMethod.propagateVkcToCore(this.vkc, true);
        }
    }

    private class GlowCanvas extends View {
        private static final String BUTTON_HIGHLIGHT = "glow";
        Drawable glow;
        List<Rect> queuedGlows;

        public GlowCanvas(Context context, AttributeSet attrs, int defStyle) {
            super(context, attrs, defStyle);
            this.queuedGlows = new ArrayList();
            init();
        }

        public GlowCanvas(Context context, AttributeSet attrs) {
            super(context, attrs);
            this.queuedGlows = new ArrayList();
            init();
        }

        public GlowCanvas(Context context) {
            super(context);
            this.queuedGlows = new ArrayList();
            init();
        }

        private void init() {
            this.glow = KeyboardBitmapManager.getDrawableByName(getContext(), NavigationBar.this.completeAssetName(BUTTON_HIGHLIGHT), false, false);
        }

        public void addGlow(Rect rect) {
            Rect glowRect = new Rect();
            convertGlow(rect, glowRect);
            this.queuedGlows.add(glowRect);
            invalidate(glowRect);
        }

        public void removeGlow(Rect rect) {
            Rect glowRect = new Rect();
            convertGlow(rect, glowRect);
            this.queuedGlows.remove(glowRect);
            invalidate(glowRect);
        }

        private void convertGlow(Rect rect, Rect outRect) {
            outRect.set(rect);
            int adj = (int) (((double) rect.width()) * 0.75d);
            outRect.left -= adj;
            outRect.right += adj;
            int adj2 = (int) (((double) rect.height()) * 0.75d);
            outRect.top -= adj2;
            outRect.bottom += adj2;
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            for (Rect rect : this.queuedGlows) {
                this.glow.setBounds(rect);
                this.glow.draw(canvas);
            }
        }

        @Override // android.view.View
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            setMeasuredDimension(0, 0);
        }
    }
}
