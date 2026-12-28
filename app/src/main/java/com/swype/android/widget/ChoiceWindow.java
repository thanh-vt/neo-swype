package com.swype.android.widget;

import android.content.Context;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.Display;
import android.view.WindowManager;
import com.swype.android.inputmethod.R;
import com.swype.android.jni.SwypeCore;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class ChoiceWindow extends SwypeView {
    private int bgColor;
    private SwypeCore core;
    private int height;
    private Rect myRect;
    protected Path path;
    private Rect textBoundsRect;
    private int width;
    private int winType;

    public ChoiceWindow(Context context) {
        super(context);
        this.myRect = new Rect();
        this.textBoundsRect = new Rect();
        this.winType = 0;
    }

    public ChoiceWindow(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.myRect = new Rect();
        this.textBoundsRect = new Rect();
        this.winType = 0;
    }

    public ChoiceWindow(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.myRect = new Rect();
        this.textBoundsRect = new Rect();
        this.winType = 0;
    }

    public int getWindowType() {
        return this.winType;
    }

    public void setWindowType(int type) {
        this.winType = type;
    }

    public void init(int width, int height, SwypeCore core) {
        this.width = width;
        this.height = height;
        this.core = core;
        setChoiceWindowBg(-1);
        init(1);
        setFontSize(R.dimen.choicewindow_font_default);
        setFontSizeBig(R.dimen.choicewindow_font_big);
        this.path = new Path();
    }

    public void resize(int width, int height) {
        this.width = width;
        this.height = height;
        requestLayout();
    }

    @Override // com.swype.android.widget.SwypeView
    public ViewSize getWindowSize() {
        return new ViewSize(this.width, this.height);
    }

    public void setChoiceWindowBg(int color) {
        this.bgColor = color;
    }

    @Override // com.swype.android.widget.SwypeView
    public ViewSize getOffScreenBitmapSize() {
        WindowManager wm = (WindowManager) getContext().getSystemService("window");
        Display display = wm.getDefaultDisplay();
        int wcw_height = this.core.getParamAsInt("wcw_height");
        if (wcw_height == 0) {
            wcw_height = display.getHeight() / 2;
        }
        return new ViewSize(display.getWidth(), wcw_height);
    }

    @Override // com.swype.android.widget.SwypeView, com.swype.android.widget.PaintBuffer.PaintBufferListener
    public void paintBufferUpdated(Rect rect) {
        invalidate();
    }

    public void onChoiceWindowDrawText(boolean isHilited, String text, int left, int top, int right, int bottom, int color, int textStyle, int alignment) {
        PaintCommand command = getCommandWithType(PaintCommandType.DRAWTEXT);
        command.setStrParams(text, null, null);
        int[] iArr = new int[8];
        iArr[0] = isHilited ? 1 : 0;
        iArr[1] = left;
        iArr[2] = top;
        iArr[3] = right;
        iArr[4] = bottom;
        iArr[5] = color;
        iArr[6] = textStyle;
        iArr[7] = alignment;
        command.setIntParams(iArr);
        addCommand(command);
    }

    public void onChoiceWindowDrawBitmap(String bitmapName, int x, int y) {
        PaintCommand command = getCommandWithType(PaintCommandType.DRAWICON);
        command.setStrParams(bitmapName);
        command.setIntParams(x, y);
        addCommand(command);
    }

    public void onChoiceWindowDrawBitmapTiledX(String bitmapName, int x, int y, int repeat) {
        PaintCommand command = getCommandWithType(PaintCommandType.DRAWBITMAPTILEDX);
        command.setStrParams(bitmapName);
        command.setIntParams(x, y, repeat);
        addCommand(command);
    }

    public void onChoiceWindowDrawPolygon(int color, short[] points) {
        PaintCommand command = getCommandWithType(PaintCommandType.DRAWPOLYGON);
        command.ensureCapacity(points.length + 2);
        command.setIntParams(color, points.length / 2);
        command.setIntParams(2, points);
        addCommand(command);
    }

    @Override // com.swype.android.widget.SwypeView
    protected void onBufferInitDraw() {
        if ((this.bgColor >> 24) == 0) {
            this.offScreenCanvas.drawColor(0, PorterDuff.Mode.CLEAR);
        } else {
            this.offScreenCanvas.drawColor(this.bgColor);
        }
    }

    @Override // com.swype.android.widget.SwypeView
    protected void onBufferRedraw() {
        PaintCommand command;
        PaintCommandType commandType;
        int text_fitting;
        List<PaintBuffer.Frame> frames = new ArrayList<>();
        this.paintBuffer.getAllFrames(frames);
        for (PaintBuffer.Frame frame : frames) {
            if (frame.size() > 1) {
                onBufferInitDraw();
            }
            Iterator<PaintCommand> it = frame.iterator();
            while (it.hasNext() && (commandType = (command = it.next()).getType()) != PaintCommandType.FLUSH_DRAWING) {
                if (commandType == PaintCommandType.DRAWICON) {
                    Drawable drawable = KeyboardBitmapManager.getDrawableByName(getContext(), command.getArg(0), true);
                    if (drawable != null) {
                        int x = command.getArgAsInt(1);
                        int y = command.getArgAsInt(2);
                        this.myRect.set(x, y, drawable.getIntrinsicWidth() + x, drawable.getIntrinsicHeight() + y);
                        drawable.setBounds(this.myRect);
                        drawable.draw(this.offScreenCanvas);
                    }
                } else if (commandType == PaintCommandType.DRAWBITMAPTILEDX) {
                    Drawable drawable2 = KeyboardBitmapManager.getDrawableByName(getContext(), command.getArg(0), true);
                    if (drawable2 != null) {
                        int x2 = command.getArgAsInt(1);
                        int y2 = command.getArgAsInt(2);
                        int repeat = command.getArgAsInt(3);
                        this.myRect.set(x2, y2, drawable2.getIntrinsicWidth() + x2, drawable2.getIntrinsicHeight() + y2);
                        for (int i = 0; i < repeat; i++) {
                            drawable2.setBounds(this.myRect);
                            drawable2.draw(this.offScreenCanvas);
                            this.myRect.left += drawable2.getIntrinsicWidth();
                            this.myRect.right += drawable2.getIntrinsicWidth();
                        }
                    }
                } else if (commandType == PaintCommandType.DRAWTEXT) {
                    boolean isHilited = command.getArgAsInt(3) == 1;
                    this.myRect.set(command.getArgAsInt(4), command.getArgAsInt(5), command.getArgAsInt(6), command.getArgAsInt(7));
                    int color = command.getArgAsInt(8);
                    int style = command.getArgAsInt(9);
                    int alignment = command.getArgAsInt(10);
                    String text = command.getArg(0);
                    this.textPaint.getTextBounds(text, 0, text.length(), this.textBoundsRect);
                    this.myRect.bottom -= (this.myRect.height() + this.textBoundsRect.top) / 2;
                    if (alignment == 1) {
                        text_fitting = 0;
                    } else {
                        text_fitting = 2;
                    }
                    int valign = 1;
                    if (this.winType == 3) {
                        valign = 3;
                    }
                    drawText(text, this.myRect, isHilited, this.defaultTextSize, null, style, color, alignment, valign, text_fitting);
                } else if (commandType == PaintCommandType.DRAWPOLYGON) {
                    int color2 = command.getArgAsInt(0);
                    int numberOfPoints = command.getArgAsInt(1);
                    this.path.reset();
                    int nextStart = 2;
                    for (int i2 = 0; i2 < numberOfPoints; i2++) {
                        int nextStart2 = nextStart + 1;
                        int x3 = command.getArgAsInt(nextStart);
                        nextStart = nextStart2 + 1;
                        int y3 = command.getArgAsInt(nextStart2);
                        if (i2 == 0) {
                            this.path.moveTo(x3, y3);
                        } else {
                            this.path.lineTo(x3, y3);
                        }
                    }
                    this.path.close();
                    this.linePaint.setColor((-16777216) | color2);
                    this.linePaint.setStrokeWidth(1);
                    this.offScreenCanvas.drawPath(this.path, this.linePaint);
                }
            }
        }
        this.paintBuffer.checkinFrames(frames);
    }

    @Override // com.swype.android.widget.MultitouchEventReceiver
    public void onMultitouchEvent(TouchEventType evtType, int x, int y, int pathId, long timestamp) {
        this.core.sendMouseEvent(1, evtType, x, y, pathId, timestamp);
    }

    public Rect getTextBounds(String text, int style, int horizontalAlign) {
        setTextStyle(style, this.defaultTextSize, null, 0, horizontalAlign);
        this.textPaint.getTextBounds(text, 0, text.length(), this.textBoundsRect);
        if (style == 2 && text.length() == 1) {
            Rect rect = new Rect();
            this.textPaint.getTextBounds("W", 0, text.length(), rect);
            if (this.textBoundsRect.right - this.textBoundsRect.left < rect.right - rect.left) {
                this.textBoundsRect.left = rect.left;
                this.textBoundsRect.right = rect.right;
            }
            if (this.textBoundsRect.bottom - this.textBoundsRect.top < rect.bottom - rect.top) {
                this.textBoundsRect.top = rect.top;
                this.textBoundsRect.bottom = rect.bottom;
            }
        }
        return this.textBoundsRect;
    }
}
