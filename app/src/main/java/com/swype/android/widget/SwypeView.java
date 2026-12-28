package com.swype.android.widget;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import com.nuance.nmsp.client.util.internal.dictationresult.parser.xml.xmlResults.XMLResultsHandler;
import com.swype.android.compat.MultitouchHandler;
import com.swype.android.inputmethod.ConfigSetting;
import com.swype.android.inputmethod.SwypeApplication;
import com.swype.android.jni.SwypeCore;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public abstract class SwypeView extends View implements PaintBuffer.PaintBufferListener, MultitouchEventReceiver {
    private static final int COMBINE_LINES_MARGIN = 16;
    private static final String FONT_DIR = "keyboards/";
    private static final String FONT_EXTENSION = ".ttf";
    private static final String FONT_SYSTEM_DIR = "/system/fonts/";
    static final int TEXT_LENGTH_CAP_LEFT = 2;
    static final int TEXT_LENGTH_CAP_RIGHT = 3;
    static final int TEXT_LENGTH_STYLE_AUTOWRAP = 1;
    static final int TEXT_LENGTH_STYLE_NONE = 0;
    private SwypeApplication app;
    protected float bigTextSize;
    private SwypeCore core;
    protected float defaultTextSize;
    protected Map<String, Float> fontSizeMap;
    protected boolean isCanvasDirty;
    protected boolean isDrawingHalted;
    protected Paint linePaint;
    protected Map<String, Typeface> nameTypefaceMap;
    protected Bitmap offScreenBitmap;
    protected Canvas offScreenCanvas;
    protected PaintBuffer paintBuffer;
    int[] screenLocation;
    private SpecialTextAdjuster specialTextAdjuster;
    private Rect textBounds;
    private Map<String, Vector<String>> textLinesMap;
    protected Paint textPaint;
    protected TextUtils.SimpleStringSplitter textSplitter;
    protected Typeface typefaceBold;
    protected Typeface typefaceNormal;
    protected boolean useGiantFonts;
    private int windowId;

    public abstract ViewSize getOffScreenBitmapSize();

    public abstract ViewSize getWindowSize();

    protected abstract void onBufferInitDraw();

    protected abstract void onBufferRedraw();

    public SwypeView(Context context) {
        super(context);
        this.isCanvasDirty = false;
        this.nameTypefaceMap = new HashMap();
        this.fontSizeMap = new HashMap();
        this.textLinesMap = new HashMap();
        this.textBounds = new Rect();
        this.screenLocation = new int[2];
        this.specialTextAdjuster = new SpecialTextAdjuster();
    }

    public SwypeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.isCanvasDirty = false;
        this.nameTypefaceMap = new HashMap();
        this.fontSizeMap = new HashMap();
        this.textLinesMap = new HashMap();
        this.textBounds = new Rect();
        this.screenLocation = new int[2];
        this.specialTextAdjuster = new SpecialTextAdjuster();
    }

    public SwypeView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.isCanvasDirty = false;
        this.nameTypefaceMap = new HashMap();
        this.fontSizeMap = new HashMap();
        this.textLinesMap = new HashMap();
        this.textBounds = new Rect();
        this.screenLocation = new int[2];
        this.specialTextAdjuster = new SpecialTextAdjuster();
    }

    public void haltDrawing(boolean isDrawingHalted) {
        this.isDrawingHalted = isDrawingHalted;
    }

    @Override // android.view.View
    public void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        ViewSize size = getWindowSize();
        if (size == null) {
            size = new ViewSize(0, 0);
        }
        int width = size.getWidth() + getPaddingLeft() + getPaddingRight();
        if (View.MeasureSpec.getSize(widthMeasureSpec) < width + 10) {
            width = View.MeasureSpec.getSize(widthMeasureSpec);
        }
        setMeasuredDimension(width, size.getHeight() + getPaddingTop() + getPaddingBottom());
    }

    @Override // android.view.View
    public void onDraw(Canvas canvas) {
        if (!this.isDrawingHalted && checkBitmap()) {
            onBufferRedraw();
            canvas.drawBitmap(this.offScreenBitmap, 0.0f, 0.0f, (Paint) null);
        }
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        if (ConfigSetting.MULTI_TOUCH_SUPPORT) {
            MultitouchHandler.handleMT(event, this, this.windowId);
            return true;
        }
        int action = event.getAction();
        if (action == 2) {
            TouchEventType evtType = TouchEventType.fromMotionEvent(2);
            int size = event.getHistorySize();
            for (int i = 0; i < size; i++) {
                float x = event.getHistoricalX(i);
                float y = event.getHistoricalY(i);
                long time = event.getHistoricalEventTime(i);
                onMultitouchEvent(evtType, (int) x, (int) y, 0, time);
            }
        }
        float x2 = event.getX();
        float y2 = event.getY();
        TouchEventType evtType2 = TouchEventType.fromMotionEvent(action);
        if (evtType2 != null) {
            onMultitouchEvent(evtType2, (int) x2, (int) y2, 0, event.getEventTime());
            return true;
        }
        return true;
    }

    protected void init(int whichWindow) {
        this.windowId = whichWindow;
        setWillNotDraw(false);
        this.paintBuffer = new PaintBuffer(this);
        this.app = (SwypeApplication) getContext().getApplicationContext();
        this.core = this.app.getSwypeCore();
        if (checkBitmap()) {
            this.linePaint = new Paint();
            this.linePaint.setAntiAlias(true);
            this.linePaint.setStyle(Paint.Style.STROKE);
            this.linePaint.setStrokeJoin(Paint.Join.ROUND);
            this.linePaint.setStrokeCap(Paint.Cap.ROUND);
            this.linePaint.setAlpha(255);
            this.textPaint = new Paint();
            this.textPaint.setAntiAlias(true);
            this.textPaint.setStyle(Paint.Style.FILL);
            this.textPaint.setAlpha(255);
            this.typefaceBold = Typeface.create(Typeface.SANS_SERIF, 1);
            this.typefaceNormal = Typeface.create(Typeface.SANS_SERIF, 0);
            this.useGiantFonts = this.core.getSettingBool(94);
            onBufferInitDraw();
        }
    }

    protected void setTextStyle(int style, float textSize, String fontName, int textColor, int horizontalAlign) {
        Paint.Align paintAlign;
        switch (horizontalAlign) {
            case 1:
                paintAlign = Paint.Align.CENTER;
                break;
            case 2:
                paintAlign = Paint.Align.RIGHT;
                break;
            default:
                paintAlign = Paint.Align.LEFT;
                break;
        }
        this.textPaint.setTextAlign(paintAlign);
        this.textPaint.setColor((-16777216) | textColor);
        float fontMult = this.useGiantFonts ? (3.0f * 1.0f) / 2.0f : 1.0f;
        if (this.app.isForcingNonBoldFont() && fontName != null && fontName.equals("DroidSans-Bold")) {
            fontName = "DroidSans";
        }
        this.textPaint.setTypeface(getTypeface(fontName, style));
        boolean applyFakeBold = (fontName == null || this.app.isForcingNonBoldFont() || !this.app.isApplyingFakeBoldFont() || fontName.toLowerCase().contains("bold")) ? false : true;
        this.textPaint.setFakeBoldText(applyFakeBold);
        if (style == 2) {
            this.textPaint.setTextSize(this.bigTextSize * fontMult);
        } else {
            this.textPaint.setTextSize(textSize * fontMult);
        }
    }

    public void resizeCanvas() {
        ViewSize size = getOffScreenBitmapSize();
        if (size != null) {
            this.offScreenCanvas = new Canvas();
            this.offScreenBitmap = Bitmap.createBitmap(size.getWidth(), size.getHeight(), Bitmap.Config.ARGB_8888);
            this.offScreenCanvas.setBitmap(this.offScreenBitmap);
        }
        requestLayout();
        this.isCanvasDirty = true;
    }

    protected void drawText(String text, Rect rect, boolean isHilighted, float textSize, String fontName, int style, int textColor, int horizontalAlign, int verticalAlign, int lengthStyle) {
        setTextStyle(style, textSize, fontName, textColor, horizontalAlign);
        if (lengthStyle == 1 && text.length() > 2) {
            drawTextWrapped(text, rect, isHilighted, this.textPaint.getTextSize(), fontName, style, textColor, horizontalAlign, verticalAlign);
        } else {
            drawTextSingleLine(text, rect, isHilighted, this.textPaint.getTextSize(), fontName, style, textColor, horizontalAlign, verticalAlign, lengthStyle);
        }
    }

    private void drawTextSingleLine(String text, Rect rect, boolean isHilighted, float textSize, String fontName, int style, int textColor, int horizontalAlign, int verticalAlign, int lengthStyle) {
        int x;
        int y;
        if (lengthStyle == 2 || lengthStyle == 3) {
            int widthToFit = rect.width();
            int widthOfText = getTextWidth(text);
            int numOfCharToDrop = 0;
            String subText = text;
            int textLen = text.length();
            while (widthOfText > widthToFit && numOfCharToDrop < textLen - 1) {
                numOfCharToDrop++;
                if (lengthStyle == 2) {
                    subText = text.substring(0, textLen - numOfCharToDrop);
                } else {
                    subText = text.substring(numOfCharToDrop);
                }
                widthOfText = getTextWidth(subText);
            }
            text = subText;
        }
        switch (horizontalAlign) {
            case 1:
                x = (rect.left + rect.right) / 2;
                break;
            case 2:
                x = rect.right;
                break;
            default:
                x = rect.left;
                break;
        }
        Paint.FontMetricsInt fontMetrics = this.textPaint.getFontMetricsInt();
        switch (verticalAlign) {
            case 0:
                y = rect.top - fontMetrics.top;
                break;
            case 1:
            default:
                y = ((rect.top + rect.bottom) - fontMetrics.top) / 2;
                break;
            case 2:
                y = rect.bottom - fontMetrics.bottom;
                break;
            case 3:
                Rect bounds = new Rect();
                this.textPaint.getTextBounds(text, 0, text.length(), bounds);
                y = ((rect.top + rect.bottom) - bounds.top) / 2;
                break;
        }
        Canvas curCanvas = getCurCanvas();
        if (curCanvas != null && text != null && this.textPaint != null) {
            this.specialTextAdjuster.adjustTextPosition(text, x, y, fontMetrics, this.textPaint);
            String str = this.specialTextAdjuster.text;
            float f = this.specialTextAdjuster.x;
            int x2 = this.specialTextAdjuster.y;
            curCanvas.drawText(str, f, x2, this.textPaint);
        }
    }

    private void drawTextWrapped(String text, Rect rect, boolean isHilighted, float textSize, String fontName, int style, int textColor, int horizontalAlign, int verticalAlign) {
        if (text != null) {
            if (text.charAt(0) == '\n') {
                text = text.substring(1, text.length());
            }
            String key = text + rect.width() + ";" + rect.height();
            Float cachedTextSize = this.fontSizeMap.get(key);
            Vector<String> lines = this.textLinesMap.get(key);
            if (lines == null) {
                if (this.textSplitter == null) {
                    this.textSplitter = new TextUtils.SimpleStringSplitter('\n');
                }
                this.textSplitter.setString(text);
                lines = new Vector<>(3);
                for (String line : this.textSplitter) {
                    lines.add(line);
                }
            }
            if (lines.size() != 0) {
                if (cachedTextSize == null) {
                    this.textPaint.setTextSize(textSize);
                    cachedTextSize = Float.valueOf(textSize);
                    int rectWidth = rect.width();
                    int rectHeight = rect.height();
                    int combineWidth = rectWidth - 16;
                    boolean linesCombined = false;
                    Vector<String> combinedLines = new Vector<>(3);
                    StringBuilder combined = new StringBuilder(lines.get(0));
                    int lineCount = lines.size();
                    for (int lineIndex = 1; lineIndex < lineCount; lineIndex++) {
                        String currentLine = lines.get(lineIndex);
                        int combinedLength = combined.length();
                        int lastCharIndex = combinedLength - 1;
                        if (combinedLength > 0) {
                            if (combined.charAt(lastCharIndex) == '-') {
                                combined.replace(lastCharIndex, combinedLength, currentLine);
                                if (this.textPaint.measureText(combined.toString()) < combineWidth) {
                                    linesCombined = true;
                                } else {
                                    combined.replace(lastCharIndex, combined.length(), XMLResultsHandler.SEP_HYPHEN);
                                }
                            }
                            combinedLines.add(combined.toString());
                            combined.replace(0, combinedLength, currentLine);
                        } else {
                            combined.replace(0, combinedLength, currentLine);
                        }
                    }
                    combinedLines.add(combined.toString());
                    lines.clear();
                    lines.addAll(combinedLines);
                    combinedLines.clear();
                    combined.replace(0, combined.length(), lines.get(0));
                    int lineCount2 = lines.size();
                    for (int lineIndex2 = 1; lineIndex2 < lineCount2; lineIndex2++) {
                        String currentLine2 = lines.get(lineIndex2);
                        int combinedLength2 = combined.length();
                        if (combinedLength2 > 0) {
                            combined.append(XMLResultsHandler.SEP_SPACE).append(currentLine2);
                            if (this.textPaint.measureText(combined.toString()) < combineWidth) {
                                linesCombined = true;
                            } else {
                                combinedLines.add(combined.substring(0, combinedLength2));
                                combined.replace(0, combined.length(), currentLine2);
                            }
                        } else {
                            combined.replace(0, combined.length(), currentLine2);
                        }
                    }
                    combinedLines.add(combined.toString());
                    lines = combinedLines;
                    int lineCount3 = lines.size();
                    for (String line2 : lines) {
                        while (cachedTextSize.floatValue() > 0.0f) {
                            Paint.FontMetricsInt fontMetric = this.textPaint.getFontMetricsInt();
                            int font_height = fontMetric.descent - fontMetric.ascent;
                            if (this.textPaint.measureText(line2) <= rectWidth && font_height * lineCount3 <= rectHeight) {
                                break;
                            }
                            cachedTextSize = Float.valueOf(cachedTextSize.floatValue() - 0.5f);
                            this.textPaint.setTextSize(cachedTextSize.floatValue());
                        }
                    }
                    this.fontSizeMap.put(key, cachedTextSize);
                    if (linesCombined) {
                        lines.trimToSize();
                        this.textLinesMap.put(key, lines);
                    }
                }
                if (cachedTextSize.floatValue() != textSize) {
                    this.textPaint.setTextSize(cachedTextSize.floatValue());
                }
                Paint.FontMetricsInt fontMetric2 = this.textPaint.getFontMetricsInt();
                int font_height2 = fontMetric2.descent - fontMetric2.ascent;
                int shift = ((lines.size() - 1) * font_height2) / 2;
                rect.top -= shift;
                rect.bottom -= shift;
                for (String line3 : lines) {
                    drawTextSingleLine(line3, rect, isHilighted, cachedTextSize.floatValue(), fontName, style, textColor, horizontalAlign, verticalAlign, 0);
                    rect.top += font_height2;
                    rect.bottom += font_height2;
                }
            }
        }
    }

    protected boolean doWrapText(String text) {
        return text.indexOf(10) >= 0;
    }

    protected void setFontSize(int resId) {
        this.defaultTextSize = getResources().getDimension(resId);
    }

    protected void setFontSizeBig(int resId) {
        this.bigTextSize = getResources().getDimension(resId);
    }

    protected void addCommand(PaintCommand command) {
        this.paintBuffer.addCommand(command);
    }

    protected PaintCommand getCommandWithType(PaintCommandType type) {
        return this.paintBuffer.getPaintCommandPool().checkout(type);
    }

    public void paintBufferUpdated(Rect rect) {
        postInvalidate();
    }

    public void onDrawFlush() {
        PaintCommand command = getCommandWithType(PaintCommandType.FLUSH_DRAWING);
        addCommand(command);
    }

    protected void debugDrawRect(Rect rect, int color) {
        int savedColor = this.linePaint.getColor();
        float savedLineWidth = this.linePaint.getStrokeWidth();
        this.linePaint.setColor(color);
        this.linePaint.setStrokeWidth(1.0f);
        getCurCanvas().drawRect(rect, this.linePaint);
        this.linePaint.setColor(savedColor);
        this.linePaint.setStrokeWidth(savedLineWidth);
    }

    protected Canvas getCurCanvas() {
        return this.offScreenCanvas;
    }

    private Typeface getTypeface(String name, int style) {
        Typeface typeface = null;
        if (name != null && name.length() > 0) {
            if (this.nameTypefaceMap.containsKey(name)) {
                typeface = this.nameTypefaceMap.get(name);
            } else {
                try {
                    typeface = Typeface.createFromAsset(getContext().getAssets(), FONT_DIR + name + FONT_EXTENSION);
                } catch (RuntimeException e) {
                    try {
                        typeface = Typeface.createFromFile(FONT_SYSTEM_DIR + name + FONT_EXTENSION);
                    } catch (RuntimeException e2) {
                        if (0 == 0) {
                            Log.e("View", "Failed to load TTF font (" + name + ").", e);
                        }
                    }
                }
                this.nameTypefaceMap.put(name, typeface);
            }
        }
        if (typeface == null) {
            if (style == 2 || style == 1) {
                return this.typefaceBold;
            }
            return this.typefaceNormal;
        }
        return typeface;
    }

    private int getTextWidth(String text) {
        this.textPaint.getTextBounds(text, 0, text.length(), this.textBounds);
        return this.textBounds.right - this.textBounds.left;
    }

    @Override // com.swype.android.widget.MultitouchEventReceiver
    public int getRawYPosition() {
        getLocationOnScreen(this.screenLocation);
        return this.screenLocation[1];
    }

    public static void recycleBitmap(Bitmap bm) {
        bm.recycle();
    }

    public boolean checkBitmap() {
        ViewSize size = getOffScreenBitmapSize();
        if (size == null || size.getHeight() <= 0 || size.getWidth() <= 0 || this.app == null) {
            return false;
        }
        if (this.offScreenBitmap == null || this.offScreenBitmap.isRecycled()) {
            this.offScreenBitmap = this.app.getBitmap(this.windowId, size.getWidth(), size.getHeight());
            this.offScreenCanvas = new Canvas(this.offScreenBitmap);
            this.offScreenCanvas.drawColor(0, PorterDuff.Mode.CLEAR);
        }
        return true;
    }

    static class SpecialTextAdjuster {
        String text;
        int x;
        int y;

        SpecialTextAdjuster() {
        }

        boolean adjustTextPosition(String text, int x, int y, Paint.FontMetricsInt fontMetric, Paint paint) {
            this.x = x;
            this.y = y;
            this.text = text;
            int font_height = fontMetric.descent - fontMetric.ascent;
            if (text.equals("_")) {
                this.y -= font_height / 5;
                return true;
            }
            if (text.equals("|")) {
                this.y -= font_height / 10;
                return true;
            }
            if (text.equals("¡")) {
                this.y -= font_height / 5;
                return true;
            }
            if (text.equals("、")) {
                this.x = (int) (this.x + (paint.measureText("、") / 2.0f));
                return true;
            }
            if (text.equals("…")) {
                this.x = (int) (this.x + (paint.measureText("…") / 10.0f));
                return true;
            }
            if (text.equals("̂")) {
                this.text = "ˆ";
                return true;
            }
            if (text.equals("̛")) {
                this.text = XMLResultsHandler.SEP_COMMA;
                this.y -= (font_height * 3) / 5;
                return true;
            }
            if (text.equals("̆")) {
                this.text = "˘";
                return true;
            }
            if (text.equals("̄")) {
                this.text = "¯";
                return true;
            }
            if (text.equals("۔")) {
                this.text = ".";
                return true;
            }
            if (text.equals("إ") || text.equals("أ") || text.equals("آ")) {
                this.y += font_height / 10;
                return true;
            }
            return false;
        }
    }
}
