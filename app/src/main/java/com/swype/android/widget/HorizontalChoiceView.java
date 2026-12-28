package com.swype.android.widget;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import com.swype.android.connect.ConnectManager;
import com.swype.android.inputmethod.R;
import com.swype.android.jni.SwypeCore;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class HorizontalChoiceView extends View {
    private static final int MAX_WORD_COUNT = 500;
    private static final float MIN_HWCL_TIP_TEXT_SIZE = 16.0f;
    private static final int MIN_X_MOVEMENT_SCROLLING = 20;
    private static final double PERCENT_WORD_SHOW = 0.8d;
    private static final int SCROLL_FRAME_PIXEL_STEP = 30;
    private static final int SELECTING_DEFAULT = 2;
    private static final int SELECTING_INDEX = 1;
    private static final int SELECTING_NONE = 0;
    public static final String SWYPE_KEY_ICON = "%ICON%";
    private static final int WORD_PADDING_X = 10;
    private final int HWCL_ICON_POSITION_BETWEEN;
    private final int HWCL_ICON_POSITION_LEADING;
    private final int HWCL_ICON_POSITION_NONE;
    private final int HWCL_ICON_POSITION_TRAILING;
    private int choiceWidth;
    private final List<CharSequence> choiceWords;
    private int customTextColor;
    private int defaultWordColor;
    private double downX;
    private double downY;
    private GestureDetector gestureDetector;
    private int hwclTipIconPosition;
    private double lastX;
    private double lastY;
    private HorizontalViewClickListener listener;
    private Drawable mAddWord;
    private Rect mBgPadding;
    private int mDefaultIndex;
    private Drawable mDivider;
    private int mFirstDrawnIndex;
    private int mFirstDrawnOnTouch;
    private int mFontDescent;
    private boolean mIsLocked;
    private boolean mIsScrolling;
    private int mLastDrawnIndex;
    private int mLastDrawnOnTouch;
    private Drawable mLock;
    private Paint mPaint;
    private int mSelectedIndex;
    private Drawable mSelectionHighlight;
    private Drawable mSwypeKeyIcon;
    private int mTargetScrollX;
    private final int[] mTextWidth;
    private final int[] mWordOffsetX;
    private final int[] mWordWidth;
    private float minHwclTipTextSize;
    private int nwpWordColor;
    private HorizontalChoiceViewContainer parentContainer;
    private int plainTextColor;
    private int pressedWordColor;
    private final List<CandidateProperty> properties;
    private Drawable tappedHighlight;
    private HwclTheme theme;
    private int totalWidth;
    private final StringBuffer wordStrBuffer;

    public static class CandidateProperty {
        public static final int CANDIDATE_FORMAT_ADD_WORD = 8;
        public static final int CANDIDATE_FORMAT_FILL_SCREEN = 2;
        public static final int CANDIDATE_FORMAT_HWCL_TIP = 16;
        public static final int CANDIDATE_FORMAT_LOCK_ICON = 1;
        public static final int CANDIDATE_FORMAT_NON_INTERACTIVE = 4;
        public static final int CANDIDATE_TYPE_CHINESE_TEXT = 3;
        public static final int CANDIDATE_TYPE_DEFAULT_WORD = 1;
        public static final int CANDIDATE_TYPE_EXACT_TAPPED_WORD = 2;
        public static final int CANDIDATE_TYPE_JAPANESE_SPECIAL = 5;
        public static final int CANDIDATE_TYPE_JAPANESE_TEXT = 4;
        public static final int CANDIDATE_TYPE_NONE = 0;
        public static final int CANDIDATE_TYPE_NWP = 6;
        private int property;

        CandidateProperty(int property) {
            this.property = property;
        }

        public static boolean isAddWordList(int[] properties) {
            if (properties != null) {
                for (int i : properties) {
                    if (((i >> 16) & 8) != 0) {
                        return true;
                    }
                }
            }
            return false;
        }

        public static boolean isTipShownInHWCLCheck(int[] properties) {
            if (properties != null) {
                for (int i : properties) {
                    if (((i >> 16) & 16) != 0) {
                        return true;
                    }
                }
            }
            return false;
        }

        public final int getCandidateType() {
            return this.property & 65535;
        }

        public final int getCandidateFormatBits() {
            return this.property >> 16;
        }

        public final boolean hasProperty(int bit) {
            return (getCandidateFormatBits() & bit) != 0;
        }
    }

    public HorizontalChoiceView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.choiceWords = new ArrayList();
        this.properties = new ArrayList();
        this.mWordOffsetX = new int[MAX_WORD_COUNT];
        this.mWordWidth = new int[MAX_WORD_COUNT];
        this.mTextWidth = new int[MAX_WORD_COUNT];
        this.HWCL_ICON_POSITION_NONE = 0;
        this.HWCL_ICON_POSITION_LEADING = 1;
        this.HWCL_ICON_POSITION_BETWEEN = 2;
        this.HWCL_ICON_POSITION_TRAILING = 3;
        this.hwclTipIconPosition = 0;
        this.mSelectedIndex = -1;
        this.mDefaultIndex = -1;
        this.wordStrBuffer = new StringBuffer();
        this.downX = -1.0d;
        this.downY = -1.0d;
        this.mFirstDrawnIndex = -1;
        this.mLastDrawnIndex = -1;
        this.mFirstDrawnOnTouch = -1;
        this.mLastDrawnOnTouch = -1;
        this.minHwclTipTextSize = MIN_HWCL_TIP_TEXT_SIZE;
        this.mPaint = new Paint();
        this.mPaint.setAntiAlias(true);
        this.mPaint.setTextSize(getResources().getDimension(R.dimen.choicewindow_font_default));
        this.mPaint.setTypeface(Typeface.DEFAULT);
        this.mPaint.setStrokeWidth(0.0f);
        this.mFontDescent = (int) this.mPaint.descent();
        this.minHwclTipTextSize = context.getResources().getDisplayMetrics().density * MIN_HWCL_TIP_TEXT_SIZE;
        setWillNotDraw(false);
        setHorizontalScrollBarEnabled(false);
        setVerticalScrollBarEnabled(false);
        this.gestureDetector = new GestureDetector(new GestureDetector.SimpleOnGestureListener() { // from class: com.swype.android.widget.HorizontalChoiceView.1
            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
            public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
                synchronized (HorizontalChoiceView.this.choiceWords) {
                    int width = HorizontalChoiceView.this.getWidth();
                    if (distanceX > distanceY && distanceX > 20.0f) {
                        HorizontalChoiceView.this.mIsScrolling = true;
                    }
                    int scrollX = HorizontalChoiceView.this.getScrollX() + ((int) distanceX);
                    if (scrollX < 0) {
                        scrollX = 0;
                    }
                    if (distanceX > 0.0f && scrollX + width > HorizontalChoiceView.this.totalWidth) {
                        scrollX -= (int) distanceX;
                    }
                    HorizontalChoiceView.this.mTargetScrollX = scrollX;
                    HorizontalChoiceView.this.scrollTo(scrollX, HorizontalChoiceView.this.getScrollY());
                    HorizontalChoiceView.this.invalidate();
                }
                return false;
            }

            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velX, float velY) {
                int scrollX;
                synchronized (HorizontalChoiceView.this.choiceWords) {
                    if (HorizontalChoiceView.this.mLastDrawnOnTouch == -1 || HorizontalChoiceView.this.mFirstDrawnOnTouch == -1) {
                        return true;
                    }
                    if (HorizontalChoiceView.this.totalWidth < HorizontalChoiceView.this.getWidth()) {
                        return true;
                    }
                    if (velX < 100.0f && velX > -100.0f) {
                        return true;
                    }
                    HorizontalChoiceView.this.mIsScrolling = true;
                    if (velX < 0.0f) {
                        scrollX = HorizontalChoiceView.this.mWordOffsetX[HorizontalChoiceView.this.mLastDrawnOnTouch] + HorizontalChoiceView.this.getWidth() > HorizontalChoiceView.this.totalWidth ? HorizontalChoiceView.this.totalWidth - HorizontalChoiceView.this.getWidth() : HorizontalChoiceView.this.mWordOffsetX[HorizontalChoiceView.this.mLastDrawnOnTouch];
                    } else {
                        scrollX = HorizontalChoiceView.this.mWordOffsetX[HorizontalChoiceView.this.mFirstDrawnOnTouch + 1] - HorizontalChoiceView.this.getWidth() < 0 ? 0 : HorizontalChoiceView.this.mWordOffsetX[HorizontalChoiceView.this.mFirstDrawnOnTouch + 1] - HorizontalChoiceView.this.getWidth();
                    }
                    HorizontalChoiceView.this.mTargetScrollX = scrollX;
                    HorizontalChoiceView.this.scrollTo(scrollX, HorizontalChoiceView.this.getScrollY());
                    HorizontalChoiceView.this.invalidate();
                    return false;
                }
            }

            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
            public void onLongPress(MotionEvent e) {
                synchronized (HorizontalChoiceView.this.choiceWords) {
                    if (HorizontalChoiceView.this.mSelectedIndex != -1 && !HorizontalChoiceView.this.mIsScrolling && HorizontalChoiceView.this.listener != null && HorizontalChoiceView.this.listener.onHorizontalViewLongPressed(HorizontalChoiceView.this.parentContainer, HorizontalChoiceView.this.mSelectedIndex)) {
                        HorizontalChoiceView.this.mSelectedIndex = -1;
                        HorizontalChoiceView.this.downX = HorizontalChoiceView.this.downY = -1.0d;
                        HorizontalChoiceView.this.invalidate();
                    }
                }
            }
        });
    }

    public int getTotalWidth() {
        return this.totalWidth;
    }

    public void setChoiceWidth(int width) {
        this.choiceWidth = width;
    }

    public void setIME(HorizontalChoiceViewContainer parentContainer, HorizontalViewClickListener listener, HwclTheme theme, SwypeCore core) {
        this.parentContainer = parentContainer;
        this.listener = listener;
        this.theme = theme;
        setBackgroundResource(theme.getBackgroundResource());
        Resources resources = getResources();
        this.plainTextColor = resources.getColor(theme.getPlainTextColorId());
        this.defaultWordColor = resources.getColor(theme.getDefaultWordColorId());
        this.pressedWordColor = resources.getColor(theme.getPressedWordColorId());
        this.customTextColor = resources.getColor(theme.getJapaneseSpellingTextColorId());
        this.nwpWordColor = resources.getColor(theme.getNWPWordColorId());
    }

    public int getNumberOfChoiceWords() {
        return this.choiceWords.size();
    }

    public void setListOfWords(List<CharSequence> words, List<Integer> props) {
        int font_dimension_resid;
        clear();
        this.mDefaultIndex = -1;
        if (words != null) {
            synchronized (this.choiceWords) {
                this.mSelectedIndex = -1;
                this.choiceWords.addAll(words);
                if (props != null) {
                    for (int i = 0; i < props.size(); i++) {
                        this.properties.add(new CandidateProperty(props.get(i).intValue()));
                    }
                }
                this.mIsLocked = false;
                int propSize = this.properties.size();
                for (int i2 = this.choiceWords.size() - propSize; i2 > 0; i2--) {
                    this.properties.add(new CandidateProperty(0));
                }
                if (this.choiceWords.size() > 0) {
                    int candidate_type = this.properties.get(0).getCandidateType();
                    switch (candidate_type) {
                        case 3:
                            font_dimension_resid = R.dimen.chinese_candidate_font_default;
                            break;
                        case 4:
                            font_dimension_resid = R.dimen.japanese_candidate_font_default;
                            break;
                        default:
                            font_dimension_resid = R.dimen.choicewindow_font_default;
                            break;
                    }
                    if (this.properties.get(0).hasProperty(16)) {
                        String hwclTip = this.choiceWords.get(0).toString();
                        if (hwclTip.contains(SWYPE_KEY_ICON)) {
                            String[] hwclTipSubstrings = hwclTip.split(SWYPE_KEY_ICON);
                            if (hwclTipSubstrings.length == 1) {
                                this.choiceWords.set(0, hwclTipSubstrings[0].trim());
                                this.hwclTipIconPosition = 3;
                            } else if (hwclTipSubstrings.length > 1) {
                                if (hwclTipSubstrings[0].equals(ConnectManager.EMPTY)) {
                                    this.choiceWords.set(0, hwclTipSubstrings[1].trim());
                                    this.hwclTipIconPosition = 1;
                                } else {
                                    this.hwclTipIconPosition = 2;
                                    this.choiceWords.set(0, hwclTipSubstrings[0].trim());
                                    this.choiceWords.add(1, hwclTipSubstrings[1].trim());
                                    this.properties.add(1, this.properties.get(0));
                                }
                            }
                        }
                    }
                    this.mPaint.setTextSize(getResources().getDimension(font_dimension_resid));
                    calculateWordBoundaries();
                    this.mDefaultIndex = -1;
                    for (int i3 = 0; i3 < this.properties.size(); i3++) {
                        if (this.properties.get(i3).hasProperty(1)) {
                            this.mIsLocked = true;
                        } else if (this.properties.get(i3).getCandidateType() == 1) {
                            this.mDefaultIndex = i3;
                        }
                    }
                }
            }
        }
        scrollTo(0, getScrollY());
        this.mTargetScrollX = 0;
        invalidate();
    }

    private void calculateWordBoundaries() {
        float exactTextWidth;
        int wordWidth;
        int sumX = 0;
        int minWordWidth = this.choiceWidth / 5;
        int greedyIndex = -1;
        if (this.mLock == null) {
            this.mLock = getResources().getDrawable(this.theme.getLockDrawableId());
        }
        if (this.mAddWord == null) {
            this.mAddWord = getResources().getDrawable(this.theme.getAddWordDrawable());
        }
        if (this.mSwypeKeyIcon == null) {
            this.mSwypeKeyIcon = getResources().getDrawable(this.theme.getSwypeKeyDrawable());
        }
        for (int i = 0; i < this.choiceWords.size(); i++) {
            CharSequence word = this.choiceWords.get(i);
            CandidateProperty candidateProperty = this.properties.get(i);
            int candidate_type = candidateProperty.getCandidateType();
            if (word == null) {
                this.mWordWidth[i] = 0;
                this.mTextWidth[i] = 0;
                this.mWordOffsetX[i] = sumX;
            } else {
                boolean isLockIcon = candidateProperty.hasProperty(1);
                if (!isLockIcon) {
                    Typeface textFont = Typeface.DEFAULT;
                    if (candidate_type == 1 || candidate_type == 2) {
                        textFont = Typeface.defaultFromStyle(3);
                    } else if (candidateProperty.hasProperty(16)) {
                        textFont = Typeface.defaultFromStyle(1);
                    }
                    this.mPaint.setTypeface(textFont);
                    int iconWidth = 0;
                    boolean isAddWord = candidateProperty.hasProperty(8);
                    if (isAddWord) {
                        iconWidth = this.mAddWord.getIntrinsicWidth() + 10;
                    }
                    if (isAddWord || candidateProperty.hasProperty(16)) {
                        float viewWidth = getWidth();
                        if (viewWidth != 0.0f) {
                            float textSize = this.mPaint.getTextSize();
                            String allText = TextUtils.join(ConnectManager.EMPTY, this.choiceWords);
                            float thisIconWidth = this.hwclTipIconPosition != 0 ? this.mSwypeKeyIcon.getIntrinsicWidth() : iconWidth;
                            float extraWidth = thisIconWidth + 20.0f;
                            while (textSize >= this.minHwclTipTextSize && this.mPaint.measureText(allText) + extraWidth >= viewWidth) {
                                textSize = (float) (((double) textSize) - 2.0d);
                                this.mPaint.setTextSize(textSize);
                            }
                        }
                    }
                    exactTextWidth = iconWidth + this.mPaint.measureText(word, 0, word.length());
                    wordWidth = ((int) exactTextWidth) + 20;
                } else {
                    exactTextWidth = this.mLock.getIntrinsicWidth();
                    wordWidth = ((int) exactTextWidth) + 20;
                }
                if (wordWidth < minWordWidth && !candidateProperty.hasProperty(16)) {
                    wordWidth = minWordWidth;
                }
                this.mWordWidth[i] = wordWidth;
                this.mTextWidth[i] = (int) exactTextWidth;
                this.mWordOffsetX[i] = sumX;
                sumX += wordWidth;
                if (candidateProperty.hasProperty(2)) {
                    greedyIndex = i;
                }
            }
        }
        if (this.hwclTipIconPosition != 0) {
            sumX += this.mSwypeKeyIcon.getIntrinsicWidth();
        }
        this.totalWidth = sumX;
        if (this.totalWidth < getWidth() && greedyIndex != -1) {
            int addedSpace = getWidth() - this.totalWidth;
            int[] iArr = this.mWordWidth;
            iArr[greedyIndex] = iArr[greedyIndex] + addedSpace;
            for (int i2 = greedyIndex + 1; i2 < this.choiceWords.size(); i2++) {
                int[] iArr2 = this.mWordOffsetX;
                iArr2[i2] = iArr2[i2] + addedSpace;
            }
            this.totalWidth = sumX;
        }
    }

    public int getDefaultIndex() {
        return this.mDefaultIndex;
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        if (canvas != null) {
            super.onDraw(canvas);
            int x = 0;
            int sumX = 0;
            int y = ((int) ((getHeight() + this.mPaint.getTextSize()) - this.mFontDescent)) / 2;
            this.mBgPadding = new Rect(0, 0, 0, 0);
            if (getBackground() != null) {
                getBackground().getPadding(this.mBgPadding);
            }
            if (this.mDivider == null) {
                this.mDivider = getResources().getDrawable(this.theme.getDividerDrawableId());
                this.mDivider.setBounds(0, this.mBgPadding.top, this.mDivider.getIntrinsicWidth(), getHeight() - this.mBgPadding.bottom);
            }
            if (this.mSelectionHighlight == null) {
                this.mSelectionHighlight = getResources().getDrawable(this.theme.getPressedDrawableId());
            }
            if (this.tappedHighlight == null) {
                this.tappedHighlight = getResources().getDrawable(this.theme.getTappedDrawableId());
            }
            if (this.mLock == null) {
                this.mLock = getResources().getDrawable(this.theme.getLockDrawableId());
            }
            if (this.mAddWord == null) {
                this.mAddWord = getResources().getDrawable(this.theme.getAddWordDrawable());
            }
            this.mLastDrawnIndex = -1;
            this.mFirstDrawnIndex = -1;
            synchronized (this.choiceWords) {
                int selectionType = getSelectionType();
                int count = Math.min(MAX_WORD_COUNT, this.choiceWords.size());
                int scrollX = getScrollX();
                int i = 0;
                while (i < count) {
                    CharSequence word = this.choiceWords.get(i);
                    if (word != null) {
                        int wordWidth = this.mWordWidth[i];
                        int textWidth = this.mTextWidth[i];
                        CandidateProperty candidateProperty = this.properties.get(i);
                        int candidate_type = candidateProperty.getCandidateType();
                        if (candidate_type == 2 && x + wordWidth >= scrollX && x < getWidth() + scrollX) {
                            canvas.translate(x, 0.0f);
                            this.tappedHighlight.setBounds(0, this.mBgPadding.top, wordWidth, getHeight() - this.mBgPadding.bottom);
                            this.tappedHighlight.draw(canvas);
                            canvas.translate(-x, 0.0f);
                        }
                        if (x + wordWidth >= scrollX && x + 1 < getWidth() + scrollX) {
                            if (this.mFirstDrawnIndex == -1) {
                                this.mFirstDrawnIndex = i;
                            }
                            this.mLastDrawnIndex = i;
                            boolean isNonInteractive = candidateProperty.hasProperty(4);
                            boolean selected = (selectionType == 1 && i == this.mSelectedIndex && !isNonInteractive) || (selectionType == 2 && i == this.mDefaultIndex && !isNonInteractive);
                            if (selected) {
                                canvas.translate(x, 0.0f);
                                this.mSelectionHighlight.setBounds(0, this.mBgPadding.top, wordWidth, getHeight() - this.mBgPadding.bottom);
                                this.mSelectionHighlight.draw(canvas);
                                canvas.translate(-x, 0.0f);
                            }
                            this.wordStrBuffer.setLength(0);
                            this.wordStrBuffer.append(word);
                            for (int k = 0; k < this.wordStrBuffer.length(); k++) {
                                if (this.wordStrBuffer.charAt(k) == '\t') {
                                    this.wordStrBuffer.setCharAt(k, ' ');
                                }
                            }
                            sumX += this.mWordWidth[i];
                            boolean hasLockIcon = candidateProperty.hasProperty(1);
                            if (!hasLockIcon) {
                                boolean isDefaultWord = i == this.mDefaultIndex;
                                Typeface typeface = isDefaultWord ? Typeface.defaultFromStyle(1) : Typeface.DEFAULT;
                                int textColor = this.plainTextColor;
                                if (selected) {
                                    textColor = this.pressedWordColor;
                                } else if (isDefaultWord) {
                                    textColor = this.defaultWordColor;
                                }
                                if (candidate_type == 5) {
                                    textColor = this.customTextColor;
                                } else if (candidate_type == 6) {
                                    textColor = this.nwpWordColor;
                                } else if (candidateProperty.hasProperty(16)) {
                                    textColor = this.defaultWordColor;
                                    typeface = Typeface.defaultFromStyle(1);
                                }
                                this.mPaint.setColor(textColor);
                                this.mPaint.setTypeface(typeface);
                                int leftOffset = (wordWidth - textWidth) / 2;
                                if (candidateProperty.hasProperty(8)) {
                                    int iconWidth = this.mAddWord.getIntrinsicWidth();
                                    int iconHeight = this.mAddWord.getIntrinsicHeight();
                                    int topOffset = (getHeight() - iconHeight) / 2;
                                    this.mAddWord.setBounds(0, topOffset, iconWidth, topOffset + iconHeight);
                                    canvas.translate(leftOffset, 0.0f);
                                    this.mAddWord.draw(canvas);
                                    canvas.translate(-leftOffset, 0.0f);
                                    leftOffset += iconWidth + 10;
                                } else if (candidateProperty.hasProperty(16)) {
                                    if (i == 0) {
                                        if (this.totalWidth < getWidth()) {
                                            x += (getWidth() - this.totalWidth) / 2;
                                        }
                                        if (this.hwclTipIconPosition == 1) {
                                            drawIcon(canvas, x);
                                            x += this.mSwypeKeyIcon.getIntrinsicWidth();
                                        }
                                    } else if (i == 1 && this.hwclTipIconPosition == 2) {
                                        drawIcon(canvas, x);
                                        x += this.mSwypeKeyIcon.getIntrinsicWidth();
                                    }
                                }
                                canvas.drawText(this.wordStrBuffer, 0, this.wordStrBuffer.length(), x + leftOffset, y, this.mPaint);
                                if (candidate_type != 2 && !candidateProperty.hasProperty(16)) {
                                    canvas.translate(x + wordWidth, 0.0f);
                                    this.mDivider.draw(canvas);
                                    canvas.translate((-x) - wordWidth, 0.0f);
                                }
                            } else {
                                int lockWidth = this.mLock.getIntrinsicWidth() + 20;
                                canvas.translate((wordWidth - lockWidth) + x, 0.0f);
                                this.mLock.setBounds(0, this.mBgPadding.top, lockWidth, getHeight() - this.mBgPadding.bottom);
                                this.mLock.draw(canvas);
                                canvas.translate((-x) - (wordWidth - lockWidth), 0.0f);
                                canvas.translate(x + wordWidth, 0.0f);
                                this.mDivider.draw(canvas);
                                canvas.translate((-x) - wordWidth, 0.0f);
                            }
                        }
                        x += wordWidth;
                    }
                    i++;
                }
                if (this.hwclTipIconPosition == 3) {
                    drawIcon(canvas, x);
                }
                if (this.mTargetScrollX != getScrollX()) {
                    scrollToTarget();
                }
            }
        }
    }

    private void drawIcon(Canvas canvas, int iconOffset) {
        int iconWidth = this.mSwypeKeyIcon.getIntrinsicWidth();
        int iconHeight = this.mSwypeKeyIcon.getIntrinsicHeight();
        int topOffset = (getHeight() - iconHeight) / 2;
        this.mSwypeKeyIcon.setBounds(0, topOffset, iconWidth, topOffset + iconHeight);
        canvas.translate(iconOffset, 0.0f);
        this.mSwypeKeyIcon.draw(canvas);
        canvas.translate(-iconOffset, 0.0f);
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent me) {
        int action = me.getAction();
        this.lastX = me.getX();
        this.lastY = me.getY();
        switch (action) {
            case 0:
                this.mIsScrolling = false;
                this.downX = me.getX();
                this.downY = me.getY();
                synchronized (this.choiceWords) {
                    this.mFirstDrawnOnTouch = this.mFirstDrawnIndex;
                    this.mLastDrawnOnTouch = this.mLastDrawnIndex;
                    this.mSelectedIndex = -1;
                    if (this.downX >= 0.0d) {
                        int curX = ((int) this.downX) + getScrollX();
                        int wordCount = this.choiceWords.size();
                        for (int i = 0; i < wordCount; i++) {
                            if (curX < this.mWordOffsetX[i] + this.mWordWidth[i] && !this.properties.get(i).hasProperty(4)) {
                                this.mSelectedIndex = i;
                                break;
                            }
                        }
                    }
                }
                invalidate();
                break;
            case 1:
                CharSequence selectedString = null;
                int selected = getSelectionType();
                boolean itemSelected = false;
                synchronized (this.choiceWords) {
                    if (selected == 2) {
                        this.mSelectedIndex = -1;
                        if (this.mDefaultIndex != -1) {
                            selectedString = this.choiceWords.get(this.mDefaultIndex);
                            itemSelected = true;
                        } else {
                            selectedString = ConnectManager.EMPTY;
                            itemSelected = false;
                        }
                    } else if (selected == 1 && this.mSelectedIndex != -1) {
                        selectedString = this.choiceWords.get(this.mSelectedIndex);
                        itemSelected = true;
                        if (this.mSelectedIndex == this.mFirstDrawnIndex && this.mFirstDrawnIndex != this.mLastDrawnIndex) {
                            int maxScrollPosToSelect = this.mWordOffsetX[this.mFirstDrawnIndex] + ((int) (((double) this.mWordWidth[this.mFirstDrawnIndex]) * 0.19999999999999996d));
                            if (getScrollX() > maxScrollPosToSelect) {
                                this.mTargetScrollX = this.mWordOffsetX[this.mFirstDrawnIndex];
                                scrollTo(this.mTargetScrollX, getScrollY());
                                itemSelected = false;
                            }
                        } else if (this.mSelectedIndex == this.mLastDrawnIndex && this.mFirstDrawnIndex != this.mLastDrawnIndex) {
                            int minPositionMustBeOnScreen = this.mWordOffsetX[this.mLastDrawnIndex] + ((int) (((double) this.mWordWidth[this.mLastDrawnIndex]) * PERCENT_WORD_SHOW));
                            if (minPositionMustBeOnScreen - getScrollX() > getWidth()) {
                                this.mTargetScrollX = (this.mWordOffsetX[this.mLastDrawnIndex] + this.mWordWidth[this.mLastDrawnIndex]) - getWidth();
                                scrollTo(this.mTargetScrollX, getScrollY());
                                itemSelected = false;
                            }
                        }
                    }
                }
                if (itemSelected && this.listener != null) {
                    this.listener.onHorizontalViewClicked(this.parentContainer, this.mSelectedIndex, selectedString);
                }
                this.mSelectedIndex = -1;
                this.downY = -1.0d;
                this.downX = -1.0d;
                requestLayout();
                invalidate();
                break;
        }
        this.gestureDetector.onTouchEvent(me);
        return true;
    }

    private int getSelectionType() {
        double deltaX = Math.abs(this.lastX - this.downX);
        double deltaY = Math.abs(this.lastY - this.downY);
        if (this.mIsScrolling || ((deltaX >= 20.0d && deltaY < deltaX) || this.downX == -1.0d || this.downY == -1.0d)) {
            return 0;
        }
        if (this.lastY > getHeight()) {
            return 2;
        }
        return 1;
    }

    private void clear() {
        synchronized (this.choiceWords) {
            this.choiceWords.clear();
            this.properties.clear();
            this.mSelectedIndex = -1;
            this.mDefaultIndex = -1;
            this.mLastDrawnOnTouch = -1;
            this.mFirstDrawnOnTouch = -1;
            this.totalWidth = 0;
            this.hwclTipIconPosition = 0;
            invalidate();
            Arrays.fill(this.mWordWidth, 0);
            Arrays.fill(this.mWordOffsetX, 0);
        }
    }

    @Override // android.view.View
    public int computeHorizontalScrollRange() {
        return this.totalWidth;
    }

    private void scrollToTarget() {
        if (this.mTargetScrollX > getScrollX()) {
            int scrollX = getScrollX() + 30;
            boolean needsRelayout = false;
            if (scrollX >= this.mTargetScrollX) {
                scrollX = this.mTargetScrollX;
                needsRelayout = true;
            }
            scrollTo(scrollX, getScrollY());
            if (needsRelayout) {
                requestLayout();
            }
        } else {
            int scrollX2 = getScrollX() - 30;
            boolean needsRelayout2 = false;
            if (scrollX2 <= this.mTargetScrollX) {
                scrollX2 = this.mTargetScrollX;
                needsRelayout2 = true;
            }
            scrollTo(scrollX2, getScrollY());
            if (needsRelayout2) {
                requestLayout();
            }
        }
        invalidate();
    }

    @Override // android.view.View
    public void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (changed && this.choiceWords != null) {
            synchronized (this.choiceWords) {
                this.mDefaultIndex = -1;
                this.mSelectedIndex = -1;
                if (this.choiceWords.size() > 0) {
                    calculateWordBoundaries();
                    for (int i = 0; i < this.choiceWords.size(); i++) {
                        if (this.properties.get(i).getCandidateType() == 1) {
                            this.mDefaultIndex = i;
                            break;
                        }
                    }
                }
                scrollTo(0, getScrollY());
                this.mTargetScrollX = 0;
            }
        }
    }

    public boolean isLocked() {
        return this.mIsLocked;
    }

    @Override // android.view.View
    public void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        setMeasuredDimension(this.choiceWidth, View.MeasureSpec.getSize(heightMeasureSpec));
    }
}
