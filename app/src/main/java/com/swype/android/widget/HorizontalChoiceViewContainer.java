package com.swype.android.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.LinearLayout;
import com.swype.android.inputmethod.R;
import com.swype.android.inputmethod.SwypeApplication;
import com.swype.android.inputmethod.SwypeInputMethod;
import com.swype.android.jni.SwypeCore;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class HorizontalChoiceViewContainer extends LinearLayout {
    private int availableWidth;
    private int choiceListOffsetX;
    private int containerWidth;
    public boolean isAddWordQuery;
    public boolean isTipShownInHWCL;
    private HorizontalChoiceView mChoiceView;

    public HorizontalChoiceViewContainer(Context screen, AttributeSet attrs) {
        super(screen, attrs);
    }

    public void initViews(SwypeInputMethod ime, int width, int container_width, int choiceListOffsetX, SwypeCore core) {
        if (this.mChoiceView == null) {
            SwypeApplication app = (SwypeApplication) ime.getApplication();
            HwclTheme theme = new HwclTheme(app.getSwypeCore());
            this.mChoiceView = (HorizontalChoiceView) findViewById(R.id.horizontal_choice_view);
            this.mChoiceView.setIME(this, ime, theme, core);
        }
        this.availableWidth = width;
        this.containerWidth = container_width;
        this.choiceListOffsetX = choiceListOffsetX;
    }

    public void setChoiceListWidth(int choiceListWidth) {
        this.availableWidth = choiceListWidth;
    }

    public void setChoiceListOffsetX(int choiceListOffsetX) {
        this.choiceListOffsetX = choiceListOffsetX;
    }

    public HorizontalChoiceView getChoiceView() {
        return this.mChoiceView;
    }

    public void setContainerWidth(int width) {
        this.containerWidth = width;
    }

    public void setListOfWords(List<CharSequence> words, List<Integer> properties) {
        this.mChoiceView.setListOfWords(words, properties);
        requestLayout();
        invalidate();
    }

    @Override // android.view.View, android.view.ViewParent
    public void requestLayout() {
        if (this.mChoiceView != null) {
            this.mChoiceView.setChoiceWidth(this.availableWidth);
            if (this.containerWidth == this.availableWidth) {
                setPadding(this.choiceListOffsetX, 0, 0, 0);
                this.mChoiceView.setPadding(0, 0, 0, 0);
                setBackgroundColor(0);
            } else {
                setPadding(this.choiceListOffsetX, 0, 0, 0);
                setBackgroundColor(-7829368);
            }
        }
        super.requestLayout();
    }
}
