package com.swype.android.widget;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.Region;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.util.Log;
import com.swype.android.inputmethod.ConfigSetting;
import com.swype.android.inputmethod.R;
import com.swype.android.inputmethod.ScreenDefinition;
import com.swype.android.inputmethod.SwypeInputMethod;
import com.swype.android.inputmethod.VirtualKeyCode;
import com.swype.android.jni.SwypeCore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public class InputWindow extends SwypeView {
    public static final int ENTITY_KEYBOARD = 0;
    public static final int ENTITY_KEYBOARD_W_HANDLES = 1;
    private static final int GRID_COUNT = 3;
    public static final int HIGHLIGHT_COLOR = -1439485133;
    private static final Pattern LANGUAGE_KEY_STRING_PATTERN = Pattern.compile("[A-Z]{2}");
    private static final int MAX_NUMBER_OF_PATHS = 10;
    private static final int MIN_GRID_MOVEMENT = 10;
    private static final long MIN_HANDLE_PRESS_TO_ACTIVATE = 150;
    private static final int PATH_ACTIVE = 1;
    private static final int PATH_BLOCKED = 2;
    private static final int PATH_INACTIVE_UNBLOCKED = 0;
    private static final String RETURN_KEY_ALTERNATIVE_ICON = "SwypeReturnKeyIcon";
    private int backgroundColor;
    private SwypeCore core;
    private boolean displayWingTransparent;
    private int display_no;
    private boolean drawTracePath;
    private boolean force_bold_font;
    private Rect highLightRectEnlarged;
    private SwypeInputMethod ime;
    private boolean isKeyboardDynamic;
    public int isWingDrawnInDynamic;
    private Drawable keyPressGlow;
    private int keyboardCurrentWidth;
    private boolean keyboardIsInMoveState;
    private int keyboardOffsetX;
    private int keyboardPosition;
    private long lastMovePress;
    private Path linePath;
    private Map<Integer, DrawBuffer> mBufMap;
    private Bitmap mCurBitmap;
    private Canvas mCurCanvas;
    private int mCurX;
    private Bitmap mLastKeyboard;
    private Bitmap mLastKeyboardCropped;
    private int mMovePathId;
    private int mPressXOffset;
    private Rect m_destRect;
    private Rect m_tempRect;
    public int moveableKbOutlineColor;
    private Paint paintPermHighlight;
    private int[] pathStates;
    private Path pathTracePath;
    private int positionToMove;
    private Map<Integer, TouchEventType> touchStates;
    private boolean userVenturedOutsideKeyboardBoundaries;
    private List<Drawable> wingDrawables;
    private int wingWidth;

    private static class DrawBuffer {
        public Canvas canvas = null;
        public Bitmap bitmap = null;
    }

    public InputWindow(Context context) {
        super(context);
        this.backgroundColor = -1;
        this.drawTracePath = true;
        this.m_destRect = new Rect();
        this.m_tempRect = new Rect();
        this.highLightRectEnlarged = new Rect();
        this.displayWingTransparent = false;
        this.keyboardCurrentWidth = 0;
        this.display_no = -1;
        this.mBufMap = new HashMap();
        this.keyboardIsInMoveState = false;
        this.touchStates = new HashMap();
        this.isKeyboardDynamic = false;
        this.pathStates = new int[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    }

    public InputWindow(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.backgroundColor = -1;
        this.drawTracePath = true;
        this.m_destRect = new Rect();
        this.m_tempRect = new Rect();
        this.highLightRectEnlarged = new Rect();
        this.displayWingTransparent = false;
        this.keyboardCurrentWidth = 0;
        this.display_no = -1;
        this.mBufMap = new HashMap();
        this.keyboardIsInMoveState = false;
        this.touchStates = new HashMap();
        this.isKeyboardDynamic = false;
        this.pathStates = new int[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    }

    public InputWindow(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.backgroundColor = -1;
        this.drawTracePath = true;
        this.m_destRect = new Rect();
        this.m_tempRect = new Rect();
        this.highLightRectEnlarged = new Rect();
        this.displayWingTransparent = false;
        this.keyboardCurrentWidth = 0;
        this.display_no = -1;
        this.mBufMap = new HashMap();
        this.keyboardIsInMoveState = false;
        this.touchStates = new HashMap();
        this.isKeyboardDynamic = false;
        this.pathStates = new int[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    }

    public void inputMethodInit(SwypeInputMethod ime, SwypeCore core) {
        this.ime = ime;
        this.core = core;
        reLoadWingGraphics();
        resetKeyboardPosition();
        Resources res = getResources();
        init(0);
        setFontSize(R.dimen.inputwindow_font_default);
        this.pathTracePath = new Path();
        this.linePath = new Path();
        this.paintPermHighlight = new Paint();
        float[] mx = {-1.0f, 0.0f, 0.0f, 0.0f, 255.0f, 0.0f, -1.0f, 0.0f, 0.0f, 255.0f, 0.0f, 0.0f, -1.0f, 0.0f, 255.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f};
        this.paintPermHighlight.setColorFilter(new ColorMatrixColorFilter(mx));
        this.keyPressGlow = KeyboardBitmapManager.getDrawableByName(getContext(), KeyboardBitmapManager.getPrefixForDisplay(ime.getScreenDefinition().getDisplayNumber()) + "glow", true);
        invalidate();
        this.backgroundColor = -1;
        this.force_bold_font = res.getBoolean(R.bool.force_bold_font);
        this.moveableKbOutlineColor = res.getColor(R.color.moveableKbOutlineColor);
        ViewSize viewSize = ime.getScaledKeyboardSize();
        if (viewSize != null && viewSize.width >= ime.getScreenDefinition().getScreenWidth()) {
            int color = this.backgroundColor;
            if (color < 0) {
                color = -16777216;
            }
            ColorDrawable d = new ColorDrawable(color);
            setBackgroundDrawable(d);
        }
    }

    private float getKbScaleX() {
        return this.ime != null ? this.ime.getKeyboardScaleX() : 1.0f;
    }

    private float getKbScaleY() {
        return this.ime != null ? this.ime.getKeyboardScaleY() : 1.0f;
    }

    private int getLogicalWidth() {
        ViewSize nativeSize = this.ime != null ? this.ime.getKeyboardBitmapSize() : null;
        return (nativeSize != null && nativeSize.getWidth() > 0) ? nativeSize.getWidth() : getWidth();
    }

    private int getLogicalHeight() {
        ViewSize nativeSize = this.ime != null ? this.ime.getKeyboardBitmapSize() : null;
        return (nativeSize != null && nativeSize.getHeight() > 0) ? nativeSize.getHeight() : getHeight();
    }

    private void scaleToPhysicalRect(Rect logical, Rect outPhys) {
        float sx = getKbScaleX();
        float sy = getKbScaleY();
        int maxW = this.offScreenBitmap != null ? this.offScreenBitmap.getWidth() : getWidth();
        int maxH = this.offScreenBitmap != null ? this.offScreenBitmap.getHeight() : getHeight();
        outPhys.left = Math.max(0, (int) Math.floor(logical.left * sx));
        outPhys.top = Math.max(0, (int) Math.floor(logical.top * sy));
        outPhys.right = Math.min(maxW, (int) Math.ceil(logical.right * sx));
        outPhys.bottom = Math.min(maxH, (int) Math.ceil(logical.bottom * sy));
    }

    private void ensureCanvasScaled(Canvas canvas) {
        if (canvas != null && canvas.getSaveCount() <= 1) {
            replaceClipRect(canvas, new Rect(0, 0, getLogicalWidth(), getLogicalHeight()));
        }
    }

    @Override // com.swype.android.widget.SwypeView
    public ViewSize getWindowSize() {
        ViewSize view_size = this.ime.getScaledKeyboardSize();
        if (view_size != null) {
            view_size.width = this.ime.getScreenDefinition().getScreenWidth();
        }
        return view_size;
    }

    @Override // com.swype.android.widget.SwypeView
    public ViewSize getOffScreenBitmapSize() {
        return getWindowSize();
    }

    public void onKBInvalidate() {
        if (isShown()) {
            Rect rect = new Rect(0, 0, getLogicalWidth(), getLogicalHeight());
            this.core.drawKeyboard(rect);
        }
    }

    public void onKBInvalidateRect(Rect rect) {
        if (isShown()) {
            this.core.drawKeyboard(rect);
        }
    }

    public void onKBDrawBegin() {
        PaintCommand command = getCommandWithType(PaintCommandType.BEGIN_DRAW);
        addCommand(command);
    }

    public void onKBBeginDrawBuf(int imageLayer) {
        PaintCommand command = getCommandWithType(PaintCommandType.DRAW_BUF);
        command.setIntParams(imageLayer);
        addCommand(command);
    }

    public void onKBSetClipping(int left, int top, int right, int bottom) {
        if (this.keyboardOffsetX > 0) {
            left += this.keyboardOffsetX;
            right += this.keyboardOffsetX;
            if (left <= this.keyboardOffsetX) {
                left = 0;
            }
            if (right >= this.keyboardCurrentWidth + this.keyboardOffsetX) {
                right = this.offScreenBitmap.getWidth();
            }
        }
        PaintCommand command = getCommandWithType(PaintCommandType.SET_CLIP);
        command.setIntParams(left, top, right, bottom);
        addCommand(command);
    }

    public void onKBDrawKeyboardBitmap(String keyboard, int activeKeyboard, int shiftState, int keyboardType, boolean isDynamic) {
        PaintCommand command = getCommandWithType(PaintCommandType.DRAWKEYBOARD);
        command.setStrParams(keyboard);
        int[] iArr = new int[4];
        iArr[0] = activeKeyboard;
        iArr[1] = shiftState;
        iArr[2] = keyboardType;
        iArr[3] = isDynamic ? 1 : 0;
        command.setIntParams(iArr);
        addCommand(command);
    }

    public void onKBDrawBitmap(String bitmapName, Rect position, int horizontalAlign, int verticalAlign, int scaleType) {
        PaintCommand command = getCommandWithType(PaintCommandType.DRAWBITMAP);
        command.setStrParams(bitmapName);
        command.setIntParams(position.left, position.top, position.right, position.bottom, horizontalAlign, verticalAlign, scaleType);
        addCommand(command);
    }

    public void onKBDrawLine(int start_x, int start_y, int end_x, int end_y, int color, int lineWidth) {
        PaintCommand command = getCommandWithType(PaintCommandType.DRAWLINE);
        command.setIntParams(start_x, start_y, end_x, end_y, color, lineWidth);
        addCommand(command);
    }

    public void onKBDrawTrace(int color, int lineWidth, short[] points) {
        PaintCommand command = getCommandWithType(PaintCommandType.DRAWTRACEPATH);
        command.setNumOfIntParams(points.length + 2);
        command.setIntParamAtIndex(0, color);
        command.setIntParamAtIndex(1, lineWidth);
        command.setIntParams(2, points);
        addCommand(command);
    }

    public void onKBDrawText(String text, int left, int top, int right, int bottom, int color, int fontSize, int horizontalAlign, int verticalAlign, String alternativeIcon, String fontName) {
        PaintCommand command = getCommandWithType(PaintCommandType.DRAWTEXT);
        command.setStrParams(text, alternativeIcon, fontName);
        command.setIntParams(left, top, right, bottom, color, fontSize, horizontalAlign, verticalAlign);
        addCommand(command);
    }

    public void onKBDrawHighlight(int left, int top, int right, int bottom, int hiliteLevel) {
        PaintCommand command = getCommandWithType(PaintCommandType.DRAWHIGHLIGHT);
        command.setIntParams(left, top, right, bottom, hiliteLevel);
        addCommand(command);
    }

    public void onKBDrawBackground(int color) {
        this.backgroundColor = color;
    }

    public void onKBFlushDrawingBuf(int left, int top, int right, int bottom) {
        if (this.keyboardOffsetX > 0) {
            left += this.keyboardOffsetX;
            right += this.keyboardOffsetX;
            if (left <= this.keyboardOffsetX) {
                left = 0;
            }
            if (right >= this.keyboardCurrentWidth + this.keyboardOffsetX) {
                right = this.offScreenBitmap.getWidth();
            }
        }
        PaintCommand command = getCommandWithType(PaintCommandType.FLUSH_BUF);
        command.setIntParams(left, top, right, bottom);
        addCommand(command);
    }

    @Override // com.swype.android.widget.SwypeView
    protected void onBufferInitDraw() {
    }

    private void drawText(PaintCommand command) {
        this.m_destRect.set(this.keyboardOffsetX + command.getArgAsInt(3), command.getArgAsInt(4), this.keyboardOffsetX + command.getArgAsInt(5), command.getArgAsInt(6));
        int color = command.getArgAsInt(7);
        float textSize = command.getArgAsInt(8);
        int horizontalAlign = command.getArgAsInt(9);
        int verticalAlign = command.getArgAsInt(10);
        String text = command.getArg(0);
        String alternativeIcon = command.getArg(1);
        boolean shouldComputeTextSizeBestFit = false;
        String fontName = command.getArg(2);
        if (!this.isKeyboardDynamic) {
            textSize = this.defaultTextSize / getKbScaleY();
            verticalAlign = 1;
            if (this.m_destRect.height() == 0) {
                this.m_destRect.top = (int) (this.m_destRect.bottom - textSize);
            }
            if ((text.length() > 2 || alternativeIcon.equals(RETURN_KEY_ALTERNATIVE_ICON)) && !doWrapText(text)) {
                if (alternativeIcon.equals(RETURN_KEY_ALTERNATIVE_ICON)) {
                    textSize = this.defaultTextSize + 3.0f;
                    verticalAlign = 1;
                }
                shouldComputeTextSizeBestFit = true;
            }
            if (text.length() == 2) {
                if (LANGUAGE_KEY_STRING_PATTERN.matcher(text).matches()) {
                    shouldComputeTextSizeBestFit = false;
                    textSize = computeTextSizeBestFit(this.defaultTextSize, "NN", this.m_destRect);
                } else {
                    shouldComputeTextSizeBestFit = true;
                }
            }
            if (shouldComputeTextSizeBestFit) {
                textSize = computeTextSizeBestFit(textSize, text, this.m_destRect);
            }
        }
        if (textSize < 8.0d && alternativeIcon != null && alternativeIcon.length() > 0) {
            Drawable drawable = KeyboardBitmapManager.getDrawableByName(getContext(), alternativeIcon, true);
            if (drawable != null) {
                this.m_destRect.left = ((this.m_destRect.right + this.m_destRect.left) - drawable.getIntrinsicWidth()) / 2;
                this.m_destRect.right = this.m_destRect.left + drawable.getIntrinsicWidth();
                this.m_destRect.top = ((this.m_destRect.bottom + this.m_destRect.top) - drawable.getIntrinsicHeight()) / 2;
                this.m_destRect.bottom = this.m_destRect.top + drawable.getIntrinsicHeight();
                drawable.setBounds(this.m_destRect);
                drawable.draw(this.mCurCanvas);
            } else {
                Log.e(ConfigSetting.LOGTAG, "alternativeIcon not found: " + alternativeIcon);
            }
        } else {
            drawText(text, this.m_destRect, false, textSize, fontName, this.force_bold_font ? 1 : 0, color, horizontalAlign, verticalAlign, 1);
        }
        if (ConfigSetting.DEBUG_DRAW_BOUNDING_RECT) {
            debugDrawRect(this.m_destRect, -16776961);
        }
    }

    protected void drawBitmap(PaintCommand command) {
        if (command.getArg(0).contains("Wing")) {
            this.isWingDrawnInDynamic++;
        }
        Drawable drawable = KeyboardBitmapManager.getDrawableByName(getContext(), command.getArg(0), true);
        if (drawable != null) {
            int[] where = command.getIntArgs();
            int halign = where[4];
            int valign = where[5];
            int scaleType = where[6];
            this.m_tempRect.set(where[0], where[1], where[2], where[3]);
            if (this.m_tempRect.width() == 0) {
                int widthOffset = drawable.getIntrinsicWidth() / 2;
                this.m_tempRect.left -= widthOffset;
                this.m_tempRect.right += widthOffset;
            }
            if (this.m_tempRect.height() == 0) {
                int heightOffset = drawable.getIntrinsicHeight() / 2;
                this.m_tempRect.top -= heightOffset;
                this.m_tempRect.bottom += heightOffset;
            }
            int destWidth = 0;
            int destHeight = 0;
            switch (scaleType) {
                case 0:
                    destWidth = drawable.getIntrinsicWidth();
                    destHeight = drawable.getIntrinsicHeight();
                    break;
                case 1:
                    double scale = Math.min(((double) this.m_tempRect.width()) / ((double) drawable.getIntrinsicWidth()), ((double) this.m_tempRect.height()) / ((double) drawable.getIntrinsicHeight()));
                    destWidth = (int) (((double) drawable.getIntrinsicWidth()) * scale);
                    destHeight = (int) (((double) drawable.getIntrinsicHeight()) * scale);
                    break;
                case 2:
                    destWidth = this.m_tempRect.width();
                    destHeight = this.m_tempRect.height();
                    break;
            }
            switch (halign) {
                case 0:
                    this.m_destRect.left = this.m_tempRect.left;
                    this.m_destRect.right = this.m_tempRect.left + destWidth;
                    break;
                case 1:
                default:
                    this.m_destRect.left = ((this.m_tempRect.right + this.m_tempRect.left) - destWidth) / 2;
                    this.m_destRect.right = this.m_destRect.left + destWidth;
                    break;
                case 2:
                    this.m_destRect.right = this.m_tempRect.right;
                    this.m_destRect.left = this.m_destRect.right - destWidth;
                    break;
            }
            switch (valign) {
                case 0:
                    this.m_destRect.top = this.m_tempRect.top;
                    this.m_destRect.bottom = this.m_destRect.top + destHeight;
                    break;
                case 1:
                    this.m_destRect.top = ((this.m_tempRect.top + this.m_tempRect.bottom) - destHeight) / 2;
                    this.m_destRect.bottom = this.m_destRect.top + destHeight;
                    break;
                case 2:
                    this.m_destRect.bottom = this.m_tempRect.bottom;
                    this.m_destRect.top = this.m_destRect.bottom - destHeight;
                    break;
            }
            this.m_destRect.left += this.keyboardOffsetX;
            this.m_destRect.right += this.keyboardOffsetX;
            drawable.setBounds(this.m_destRect);
            drawable.draw(this.mCurCanvas);
            if (ConfigSetting.DEBUG_DRAW_BOUNDING_RECT) {
                this.m_destRect.set(this.keyboardOffsetX + where[0], where[1], this.keyboardOffsetX + where[2], where[3]);
                debugDrawRect(this.m_destRect, -16776961);
            }
        }
    }

    @Override // com.swype.android.widget.SwypeView
    protected void onBufferRedraw() {
        PaintCommand command;
        PaintCommandType commandtype;
        if (this.keyboardIsInMoveState && SwypeInputMethod.isSelected()) {
            drawGhostKeyboard();
            return;
        }
        List<PaintBuffer.Frame> frames = new ArrayList<>();
        this.paintBuffer.getAllFrames(frames);
        for (PaintBuffer.Frame frame : frames) {
            this.linePath.reset();
            this.pathTracePath.reset();
            int lineColor = 0;
            int lineWidth = 0;
            int tracePathColor = 0;
            int tracePathWidth = 0;
            Iterator<PaintCommand> it = frame.iterator();
            while (it.hasNext() && (commandtype = (command = it.next()).getType()) != PaintCommandType.FLUSH_DRAWING) {
                if (commandtype == PaintCommandType.BEGIN_DRAW) {
                    reLoadWingGraphics();
                    if (this.isCanvasDirty) {
                        createNewCanvas();
                        this.isCanvasDirty = false;
                    }
                    this.mCurCanvas = this.offScreenCanvas;
                    this.mCurBitmap = this.offScreenBitmap;
                    Rect rect = new Rect(0, 0, getLogicalWidth(), getLogicalHeight());
                    replaceClipRect(this.mCurCanvas, rect);
                } else if (commandtype == PaintCommandType.DRAWKEYBOARD) {
                    if (this.mCurCanvas != null) {
                        this.isKeyboardDynamic = command.getIntArgs()[3] != 0;
                        drawKeyboardBitmap(command.getArg(0));
                    }
                } else if (commandtype == PaintCommandType.DRAWLINE) {
                    if (this.linePath.isEmpty()) {
                        lineColor = command.getArgAsInt(4);
                        lineWidth = command.getArgAsInt(5);
                        this.linePath.moveTo(this.keyboardOffsetX + command.getArgAsInt(0), command.getArgAsInt(1));
                    }
                    this.linePath.lineTo(this.keyboardOffsetX + command.getArgAsInt(2), command.getArgAsInt(3));
                } else if (commandtype == PaintCommandType.DRAWTRACEPATH) {
                    if (this.drawTracePath) {
                        int[] intArgs = command.getIntArgs();
                        tracePathColor = intArgs[0];
                        tracePathWidth = intArgs[1];
                        this.pathTracePath.moveTo(this.keyboardOffsetX + intArgs[2], intArgs[3]);
                        for (int i = 4; i < intArgs.length; i += 2) {
                            this.pathTracePath.lineTo(this.keyboardOffsetX + intArgs[i], intArgs[i + 1]);
                        }
                    }
                } else if (commandtype == PaintCommandType.DRAWTEXT) {
                    if (this.mCurCanvas != null) {
                        drawText(command);
                    }
                } else if (commandtype == PaintCommandType.DRAWHIGHLIGHT) {
                    if (this.mCurCanvas != null) {
                        this.m_destRect.set(this.keyboardOffsetX + command.getArgAsInt(0), command.getArgAsInt(1), this.keyboardOffsetX + command.getArgAsInt(2), command.getArgAsInt(3));
                        int level = command.getArgAsInt(4);
                        if (level == 1) {
                            drawHighLight(true, this.m_destRect);
                        } else if (level == 2) {
                            drawHighLight(false, this.m_destRect);
                        } else if (level == 3) {
                            debugDrawRect(this.m_destRect, -65536);
                        }
                    }
                } else if (commandtype == PaintCommandType.DRAWBITMAP) {
                    if (this.mCurCanvas != null) {
                        drawBitmap(command);
                    }
                } else if (commandtype == PaintCommandType.DRAW_BUF) {
                    int imageLayer = command.getIntArgs()[0];
                    setCurCanvas(imageLayer);
                } else if (commandtype == PaintCommandType.FLUSH_BUF) {
                    int[] intArgs2 = command.getIntArgs();
                    Rect rect2 = new Rect(intArgs2[0], intArgs2[1], intArgs2[2], intArgs2[3]);
                    flushCanvas(rect2);
                } else if (commandtype == PaintCommandType.SET_CLIP) {
                    if (this.mCurCanvas != null) {
                        int[] intArgs3 = command.getIntArgs();
                        Rect rect3 = new Rect(intArgs3[0], intArgs3[1], intArgs3[2], intArgs3[3]);
                        sanitizeRect(rect3);
                        setClipping(rect3);
                    }
                } else if (commandtype == PaintCommandType.DRAWPOLYGON && this.mCurCanvas != null) {
                    Paint polygonPaint = new Paint();
                    polygonPaint.setStyle(Paint.Style.STROKE);
                    polygonPaint.setStrokeJoin(Paint.Join.ROUND);
                    polygonPaint.setStrokeCap(Paint.Cap.ROUND);
                    polygonPaint.setColor(this.moveableKbOutlineColor);
                    polygonPaint.setStrokeWidth(2.0f);
                    Path polygonPath = new Path();
                    int[] intArgs4 = command.getIntArgs();
                    polygonPath.moveTo(intArgs4[0], intArgs4[1]);
                    for (int i2 = 2; i2 < intArgs4.length; i2 += 2) {
                        int x = intArgs4[i2];
                        int y = intArgs4[i2 + 1];
                        polygonPath.lineTo(x, y);
                    }
                    this.mCurCanvas.drawPath(polygonPath, polygonPaint);
                }
            }
            if (this.mCurCanvas != null) {
                if (!this.linePath.isEmpty()) {
                    this.linePaint.setColor(lineColor);
                    this.linePaint.setStrokeWidth(lineWidth);
                    this.mCurCanvas.drawPath(this.linePath, this.linePaint);
                }
                if (!this.pathTracePath.isEmpty()) {
                    this.linePaint.setColor(tracePathColor);
                    this.linePaint.setStrokeWidth(tracePathWidth);
                    this.mCurCanvas.drawPath(this.pathTracePath, this.linePaint);
                }
            }
        }
        if (this.backgroundColor != -1) {
            Paint highLightPaint = new Paint();
            highLightPaint.setStyle(Paint.Style.STROKE);
            highLightPaint.setStrokeJoin(Paint.Join.ROUND);
            highLightPaint.setStrokeCap(Paint.Cap.ROUND);
            highLightPaint.setColor(this.backgroundColor);
            highLightPaint.setStrokeWidth(2.0f);
            ViewSize size = this.ime.getKeyboardBitmapSize();
            Path highLightPath = new Path();
            int width = size.getWidth();
            int height = size.getHeight();
            highLightPath.moveTo(this.keyboardOffsetX + 1, 2.0f);
            highLightPath.lineTo((this.keyboardOffsetX + width) - 1, 2.0f);
            highLightPath.lineTo((this.keyboardOffsetX + width) - 1, height - 1);
            highLightPath.lineTo(this.keyboardOffsetX + 1, height - 1);
            highLightPath.lineTo(this.keyboardOffsetX + 1, 2.0f);
            if (this.mCurCanvas == null) {
                this.mCurCanvas = this.offScreenCanvas;
            }
            ensureCanvasScaled(this.mCurCanvas);
            this.mCurCanvas.drawPath(highLightPath, highLightPaint);
            this.backgroundColor = -1;
        }
        this.paintBuffer.checkinFrames(frames);
    }

    @Override // com.swype.android.widget.MultitouchEventReceiver
    public void onMultitouchEvent(TouchEventType evtType, int x, int y, int pathId, long timestamp) {
        float sx = getKbScaleX();
        float sy = getKbScaleY();
        if (sx > 0.0f && sx != 1.0f) {
            int origX = x;
            x = Math.round(x / sx);
            if (origX > 0 && x == 0) {
                x = 1;
            } else if (origX < 0 && x >= 0) {
                x = -1;
            }
        }
        if (sy > 0.0f && sy != 1.0f) {
            int origY = y;
            y = Math.round(y / sy);
            if (origY > 0 && y == 0) {
                y = 1;
            } else if (origY < 0 && y >= 0) {
                y = -1;
            }
        }
        if (x == 0) {
            x = 1;
        }
        if (y == 0) {
            y = 1;
        }
        if (pathId < 10) {
            if (evtType == TouchEventType.DOWN) {
                if (x < 0 || y < 0) {
                    this.pathStates[pathId] = 2;
                    return;
                }
                this.pathStates[pathId] = 1;
            } else if (evtType == TouchEventType.UP) {
                if (this.pathStates[pathId] != 0 || (x >= 0 && y >= 0)) {
                    if (this.pathStates[pathId] == 2) {
                        this.pathStates[pathId] = 0;
                        return;
                    } else if (this.pathStates[pathId] == 1) {
                        this.pathStates[pathId] = 0;
                    }
                } else {
                    return;
                }
            } else if (this.pathStates[pathId] == 2) {
                return;
            }
        }
        if (SwypeInputMethod.isSelected() && this.ime.isKeyboardViewActive()) {
            if (evtType == TouchEventType.UP && this.mMovePathId == pathId) {
                long timeSincePress = 0;
                if (this.keyboardIsInMoveState) {
                    timeSincePress = SystemClock.uptimeMillis() - this.lastMovePress;
                    this.lastMovePress = -1L;
                    this.mMovePathId = -1;
                    this.core.refreshKeyboard();
                    recycleBitmap(this.mLastKeyboard);
                    recycleBitmap(this.mLastKeyboardCropped);
                }
                if (this.keyboardIsInMoveState && timeSincePress > MIN_HANDLE_PRESS_TO_ACTIVATE) {
                    setKeyboardPosition(this.positionToMove);
                    createNewCanvas();
                    this.ime.keyboardMoved();
                }
                this.keyboardIsInMoveState = false;
            }
            if (evtType == TouchEventType.UP && this.userVenturedOutsideKeyboardBoundaries) {
                createNewCanvas();
                this.userVenturedOutsideKeyboardBoundaries = false;
                this.drawTracePath = false;
                this.core.refreshKeyboard();
            }
            if (evtType == TouchEventType.DOWN) {
                this.drawTracePath = true;
                if (!this.keyboardIsInMoveState && hasMovableWings() && ((x >= this.keyboardOffsetX - this.wingWidth && x < this.keyboardOffsetX) || (x >= this.keyboardOffsetX + this.keyboardCurrentWidth && x < this.keyboardOffsetX + this.keyboardCurrentWidth + this.wingWidth))) {
                    startKeyboardMove(x, pathId);
                }
            }
            if (this.keyboardIsInMoveState && this.mMovePathId == pathId) {
                this.positionToMove = snapToGrid(x - this.mPressXOffset);
                postInvalidate();
                this.mCurX = x;
            }
            if ((x >= this.keyboardOffsetX + this.keyboardCurrentWidth || x <= this.keyboardOffsetX) && !this.keyboardIsInMoveState) {
                this.userVenturedOutsideKeyboardBoundaries = true;
            }
            if (evtType == TouchEventType.DOWN || evtType == TouchEventType.UP) {
                this.touchStates.put(Integer.valueOf(pathId), evtType);
            }
            if (!this.keyboardIsInMoveState) {
                this.core.sendMouseEvent(0, evtType, x - this.keyboardOffsetX, y, pathId, timestamp);
            }
        }
    }

    private void setCurCanvas(int imageLayer) {
        if (imageLayer == 1) {
            this.mCurCanvas = this.offScreenCanvas;
            this.mCurBitmap = this.offScreenBitmap;
            ensureCanvasScaled(this.mCurCanvas);
            return;
        }
        DrawBuffer drawBuffer = this.mBufMap.get(Integer.valueOf(imageLayer));
        if (drawBuffer == null) {
            drawBuffer = new DrawBuffer();
        }
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            ViewSize size = getWindowSize();
            if (size != null) {
                w = size.getWidth();
                h = size.getHeight();
            }
        }
        if (w <= 0 || h <= 0) {
            this.mCurCanvas = this.offScreenCanvas;
            this.mCurBitmap = this.offScreenBitmap;
            return;
        }
        if (drawBuffer.canvas == null || drawBuffer.bitmap.getWidth() < w || drawBuffer.bitmap.getHeight() < h) {
            if (drawBuffer.bitmap != null) {
                drawBuffer.bitmap.recycle();
            }
            drawBuffer.bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            if (drawBuffer.canvas != null) {
                drawBuffer.canvas.setBitmap(drawBuffer.bitmap);
            }
        }
        if (drawBuffer.canvas == null) {
            drawBuffer.canvas = new Canvas(drawBuffer.bitmap);
            this.mBufMap.put(Integer.valueOf(imageLayer), drawBuffer);
        }
        this.mCurCanvas = drawBuffer.canvas;
        this.mCurBitmap = drawBuffer.bitmap;
        ensureCanvasScaled(this.mCurCanvas);
    }

    public void createNewCanvas() {
        DrawBuffer drawBuffer = this.mBufMap.get(0);
        if (drawBuffer == null) {
            drawBuffer = new DrawBuffer();
        }
        drawBuffer.bitmap = null;
        drawBuffer.canvas = null;
        this.mBufMap.put(0, drawBuffer);
        this.offScreenCanvas = new Canvas();
        int width = getWidth();
        int height = getHeight();
        if (width == 0 || height == 0) {
            ViewSize size = getWindowSize();
            width = size.getWidth();
            height = size.getHeight();
        }
        this.offScreenBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        this.offScreenCanvas.setBitmap(this.offScreenBitmap);
    }

    private void flushCanvas(Rect rect) {
        if (this.mCurCanvas != this.offScreenCanvas && this.offScreenCanvas != null && this.mCurBitmap != null) {
            sanitizeRect(rect);
            Rect physRect = new Rect();
            scaleToPhysicalRect(rect, physRect);
            if (!physRect.isEmpty()) {
                if (this.offScreenCanvas.getSaveCount() > 1) {
                    this.offScreenCanvas.restoreToCount(1);
                }
                this.offScreenCanvas.drawBitmap(this.mCurBitmap, physRect, physRect, (Paint) null);
            }
        }
        this.mCurCanvas = this.offScreenCanvas;
        this.mCurBitmap = this.offScreenBitmap;
        ensureCanvasScaled(this.mCurCanvas);
        ColorDrawable d = new ColorDrawable(0);
        setBackgroundDrawable(d);
    }

    private void replaceClipRect(Canvas canvas, Rect rect) {
        if (canvas == null) {
            return;
        }
        if (canvas.getSaveCount() > 1) {
            canvas.restoreToCount(1);
        }
        canvas.save();
        float sx = getKbScaleX();
        float sy = getKbScaleY();
        if (sx != 1.0f || sy != 1.0f) {
            canvas.scale(sx, sy);
        }
        canvas.clipRect(rect);
    }

    private void setClipping(Rect rect) {
        replaceClipRect(this.mCurCanvas, rect);
    }

    private void drawKeyboardBitmap(String keyboardBitmapFile) {
        Drawable drawable = KeyboardBitmapManager.getKeyboard(getContext(), keyboardBitmapFile);
        if (drawable != null) {
            try {
                if (this.wingDrawables.size() > 0) {
                    if (this.wingDrawables.get(0) != null && this.keyboardOffsetX > 0 && !getWingBackgroundTransparent()) {
                        this.wingDrawables.get(0).setBounds(0, 0, this.keyboardOffsetX, this.wingDrawables.get(0).getIntrinsicHeight());
                        this.wingDrawables.get(0).draw(this.mCurCanvas);
                    }
                    if (hasMovableWings()) {
                        int leftHandle = this.keyboardIsInMoveState ? 4 : 2;
                        if (this.wingDrawables.get(leftHandle) != null) {
                            Rect r = new Rect(this.keyboardOffsetX - this.wingDrawables.get(leftHandle).getIntrinsicWidth(), 0, this.keyboardOffsetX, this.wingDrawables.get(leftHandle).getIntrinsicHeight());
                            sanitizeRect(r);
                            this.wingDrawables.get(leftHandle).setBounds(r);
                            this.wingDrawables.get(leftHandle).draw(this.mCurCanvas);
                        }
                    }
                }
                this.m_destRect.set(getKbBoundingRect(this.keyboardPosition, 0));
                drawable.setBounds(this.m_destRect);
                drawable.draw(this.mCurCanvas);
                if (this.wingDrawables.size() > 0) {
                    if (this.wingDrawables.get(1) != null && (this.mCurCanvas.getWidth() - drawable.getIntrinsicWidth()) - this.keyboardOffsetX > 0 && !getWingBackgroundTransparent()) {
                        int x = drawable.getIntrinsicWidth() + this.keyboardOffsetX;
                        this.wingDrawables.get(1).setBounds(x, 0, this.mCurCanvas.getWidth(), this.wingDrawables.get(0).getIntrinsicHeight());
                        this.wingDrawables.get(1).draw(this.mCurCanvas);
                    }
                    if (hasMovableWings()) {
                        int rightHandle = this.keyboardIsInMoveState ? 5 : 3;
                        if (this.wingDrawables.get(rightHandle) != null) {
                            int x2 = this.keyboardOffsetX + drawable.getIntrinsicWidth() + this.wingDrawables.get(rightHandle).getIntrinsicWidth();
                            Rect r2 = new Rect(this.keyboardOffsetX + drawable.getIntrinsicWidth(), 0, x2, this.wingDrawables.get(rightHandle).getIntrinsicHeight());
                            sanitizeRect(r2);
                            this.wingDrawables.get(rightHandle).setBounds(r2);
                            this.wingDrawables.get(rightHandle).draw(this.mCurCanvas);
                        }
                    }
                }
            } catch (RuntimeException e) {
                Log.e(ConfigSetting.LOGTAG, "RuntimeException at InputWindow.drawKeyboardBitmap: " + e.getMessage());
            }
        }
    }

    private void drawHighLight(boolean isTemporaryHighLite, Rect region) {
        if (ConfigSetting.DEBUG_DRAW_BOUNDING_RECT || !isTemporaryHighLite) {
            Rect srcRect = new Rect();
            scaleToPhysicalRect(region, srcRect);
            if (!srcRect.isEmpty()) {
                this.mCurCanvas.drawBitmap(this.mCurBitmap, srcRect, region, this.paintPermHighlight);
            }
            return;
        }
        this.highLightRectEnlarged.set(region);
        int adjustment = (region.width() * 3) / 4;
        this.highLightRectEnlarged.left -= adjustment;
        this.highLightRectEnlarged.right += adjustment;
        int adjustment2 = (region.height() * 3) / 4;
        this.highLightRectEnlarged.top -= adjustment2;
        this.highLightRectEnlarged.bottom += adjustment2;
        if (this.keyPressGlow != null) {
            this.keyPressGlow.setBounds(this.highLightRectEnlarged);
            this.keyPressGlow.draw(this.mCurCanvas);
        }
    }

    private float computeTextSizeBestFit(float currentSize, String text, Rect region) {
        Float size;
        String key = text + region.width();
        if (this.fontSizeMap != null && (size = this.fontSizeMap.get(key)) != null) {
            return size.floatValue();
        }
        int margin = text.length() > 2 ? 3 : 0;
        int max_width = region.width() - (margin * 2);
        float size2 = currentSize + 4.0f;
        while (true) {
            this.textPaint.setTextSize(size2);
            float text_width = this.textPaint.measureText(text);
            if (text_width <= max_width || size2 <= 1.0f) {
                break;
            }
            size2 = (float) (((double) size2) - 0.5d);
        }
        if (this.fontSizeMap == null) {
            this.fontSizeMap = new HashMap();
        }
        this.fontSizeMap.put(key, Float.valueOf(size2));
        return size2;
    }

    public int getWingWidth() {
        return this.wingWidth;
    }

    public void reLoadWingGraphics() {
        ScreenDefinition screenDef = this.ime.getScreenDefinition();
        int controller_display_no = screenDef.getDisplayNumber();
        if (this.display_no != controller_display_no) {
            this.isWingDrawnInDynamic = 0;
            this.wingDrawables = new ArrayList();
            this.keyboardIsInMoveState = false;
            this.display_no = controller_display_no;
            this.wingWidth = 0;
            int orientation = screenDef.getOrientation();
            String wing = KeyboardBitmapManager.getWingName(this.core.getSettingBool(34), controller_display_no, orientation, KeyboardBitmapManager.WING_LEFT, KeyboardBitmapManager.WING_TYPE_STANDARD);
            Drawable left_wing = KeyboardBitmapManager.getDrawableByName(getContext(), wing, true);
            if (left_wing != null) {
                this.wingDrawables.add(left_wing);
                String wing2 = KeyboardBitmapManager.getWingName(this.core.getSettingBool(34), controller_display_no, orientation, KeyboardBitmapManager.WING_RIGHT, KeyboardBitmapManager.WING_TYPE_STANDARD);
                this.wingDrawables.add(KeyboardBitmapManager.getDrawableByName(getContext(), wing2, false));
                this.wingWidth = left_wing.getIntrinsicWidth();
                String wing3 = KeyboardBitmapManager.getWingName(this.core.getSettingBool(34), controller_display_no, orientation, KeyboardBitmapManager.WING_LEFT, KeyboardBitmapManager.WING_TYPE_HANDLE);
                Drawable moveWing = KeyboardBitmapManager.getDrawableByName(getContext(), wing3, true);
                if (moveWing != null) {
                    this.wingWidth = moveWing.getIntrinsicWidth();
                    this.wingDrawables.add(moveWing);
                    String wing4 = KeyboardBitmapManager.getWingName(this.core.getSettingBool(34), controller_display_no, orientation, KeyboardBitmapManager.WING_RIGHT, KeyboardBitmapManager.WING_TYPE_HANDLE);
                    this.wingDrawables.add(KeyboardBitmapManager.getDrawableByName(getContext(), wing4, false));
                    String wing5 = KeyboardBitmapManager.getWingName(this.core.getSettingBool(34), controller_display_no, orientation, KeyboardBitmapManager.WING_LEFT, KeyboardBitmapManager.WING_TYPE_HANDLE_HIGHLIGHT);
                    this.wingDrawables.add(KeyboardBitmapManager.getDrawableByName(getContext(), wing5, false));
                    String wing6 = KeyboardBitmapManager.getWingName(this.core.getSettingBool(34), controller_display_no, orientation, KeyboardBitmapManager.WING_RIGHT, KeyboardBitmapManager.WING_TYPE_HANDLE_HIGHLIGHT);
                    this.wingDrawables.add(KeyboardBitmapManager.getDrawableByName(getContext(), wing6, false));
                }
            }
            recalculateKeyboardOffsetX();
        }
    }

    public boolean hasMovableWings() {
        return this.wingDrawables.size() > 2;
    }

    public boolean hasMovableWingsDyn() {
        return this.isWingDrawnInDynamic >= 2;
    }

    @Override // com.swype.android.widget.SwypeView
    protected Canvas getCurCanvas() {
        return this.mCurCanvas;
    }

    private void sanitizeRect(Rect rect) {
        int maxW = getLogicalWidth();
        int maxH = getLogicalHeight();
        if (rect.left < 0) {
            rect.left = 0;
        }
        if (rect.top < 0) {
            rect.top = 0;
        }
        if (rect.right > maxW) {
            rect.right = maxW;
        }
        if (rect.bottom > maxH) {
            rect.bottom = maxH;
        }
    }

    @Override // android.view.View
    protected void onWindowVisibilityChanged(int visibility) {
        if (visibility == 0) {
            forceRedraw();
        }
        super.onWindowVisibilityChanged(visibility);
    }

    public void forceRedraw() {
        clearBuffer();
        this.core.refreshKeyboard();
    }

    public void clearBuffer() {
        this.paintBuffer.clear();
    }

    private int getCenterPosition() {
        return 1;
    }

    private void resetKeyboardPosition() {
        if (hasMovableWings() || hasMovableWingsDyn()) {
            this.keyboardPosition = this.core.getKeyboardHorzPos();
            if (this.keyboardPosition < 0 || this.keyboardPosition >= 3) {
                this.keyboardPosition = getCenterPosition();
            }
        }
        recalculateKeyboardOffsetX();
    }

    private void setKeyboardPosition(int position) {
        if (hasMovableWings() || hasMovableWingsDyn()) {
            if (this.keyboardPosition != position && position >= 0 && position < 3) {
                this.core.setKeyboardHorzPos(position);
                this.keyboardPosition = position;
            } else {
                return;
            }
        }
        recalculateKeyboardOffsetX();
    }

    public void recalculateKeyboardOffsetX() {
        this.keyboardCurrentWidth = this.ime.getKeyboardBitmapSize().getWidth();
        this.keyboardOffsetX = getKbBoundingRect(this.keyboardPosition, 0).left;
    }

    public int getKeyboardOffsetX() {
        return this.keyboardOffsetX;
    }

    private int snapToGrid(int position) {
        int leftEdge = Math.max(0, position);
        int keyboardWidth = this.ime.getKeyboardBitmapSize().getWidth() + (this.wingWidth * 2);
        int keyboardHalf = keyboardWidth / 2;
        int keyboardCenter = leftEdge + keyboardHalf;
        int screenWidth = this.ime.getScreenDefinition().getScreenWidth();
        int gridSize = screenWidth / 3;
        int gridOffset = (screenWidth % gridSize) / 2;
        int minDelta = screenWidth;
        int gridNum = this.keyboardPosition;
        int[] gridReferences = {keyboardCenter - keyboardHalf, keyboardCenter, keyboardCenter + keyboardHalf};
        for (int gridReference : gridReferences) {
            int curGridNum = Math.min(2, (gridReference + gridOffset) / gridSize);
            int gridCenter = (curGridNum * gridSize) + (gridSize / 2);
            int delta = Math.abs(keyboardCenter - Math.min(Math.max(gridCenter, keyboardHalf), screenWidth - keyboardHalf));
            if (delta < minDelta && (curGridNum != this.keyboardPosition || delta <= (keyboardWidth * 10) / 100)) {
                gridNum = curGridNum;
                minDelta = delta;
            }
        }
        return gridNum;
    }

    private Rect getKbBoundingRect(int position, int entity) {
        if (!hasMovableWings() && !hasMovableWingsDyn()) {
            ViewSize nativeSize = this.ime.getKeyboardBitmapSize();
            return new Rect(0, 0, nativeSize.getWidth(), nativeSize.getHeight());
        }
        int keyboardWidth = this.ime.getKeyboardBitmapSize().getWidth() + (this.wingWidth * 2);
        int keyboardHalf = keyboardWidth / 2;
        int screenWidth = this.ime.getScreenDefinition().getScreenWidth();
        int gridSize = screenWidth / 3;
        int gridOffset = (screenWidth % gridSize) / 2;
        int left = (((gridSize * position) - gridOffset) + (gridSize / 2)) - keyboardHalf;
        if (left < 0) {
            left = 0;
        } else if (left + keyboardWidth > screenWidth) {
            left = screenWidth - keyboardWidth;
        }
        Rect r = new Rect();
        r.top = 0;
        r.bottom = this.ime.getKeyboardBitmapSize().getHeight();
        r.left = (entity == 0 ? this.wingWidth : 0) + left;
        r.right = (r.left + keyboardWidth) - (entity == 0 ? this.wingWidth * 2 : 0);
        return r;
    }

    public int getKbBoundingWidth() {
        recalculateKeyboardOffsetX();
        if (!hasMovableWings() && !hasMovableWingsDyn()) {
            ViewSize scaled = this.ime.getScaledKeyboardSize();
            if (scaled != null && scaled.getWidth() > 0) {
                return scaled.getWidth();
            }
        }
        int width = this.keyboardCurrentWidth;
        if (hasMovableWings()) {
            return width + (this.wingWidth * 2);
        }
        return width;
    }

    public void setDisplayWingTransparent(boolean transparent) {
        this.displayWingTransparent = transparent;
    }

    public boolean getWingBackgroundTransparent() {
        return this.displayWingTransparent;
    }

    public void drawGhostKeyboard() {
        this.mCurCanvas.drawColor(0, PorterDuff.Mode.CLEAR);
        Paint paint = new Paint();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(-1);
        paint.setAlpha(255);
        if (!getWingBackgroundTransparent()) {
            this.mCurCanvas.drawRect(new Rect(0, 0, getWidth(), getHeight()), paint);
            paint.setAlpha(63);
            this.mCurCanvas.drawBitmap(this.mLastKeyboard, 0.0f, 0.0f, paint);
        }
        if (this.keyboardIsInMoveState) {
            Paint polygonPaint = new Paint();
            polygonPaint.setStyle(Paint.Style.STROKE);
            polygonPaint.setStrokeJoin(Paint.Join.ROUND);
            polygonPaint.setStrokeCap(Paint.Cap.ROUND);
            polygonPaint.setColor(this.moveableKbOutlineColor);
            polygonPaint.setStrokeWidth(2);
            Rect landingRect = getKbBoundingRect(this.positionToMove, 1);
            landingRect.left += 2 / 2;
            landingRect.top += 2 / 2;
            landingRect.right -= 2 / 2;
            landingRect.bottom -= 2 / 2;
            this.mCurCanvas.drawRect(landingRect, polygonPaint);
        }
        paint.setAlpha(191);
        paint.setMaskFilter(new BlurMaskFilter(15.0f, BlurMaskFilter.Blur.INNER));
        int x = this.mCurX - this.mPressXOffset;
        if (x < 0) {
            x = 0;
        }
        if (x > getWidth() - this.mLastKeyboardCropped.getWidth()) {
            x = getWidth() - this.mLastKeyboardCropped.getWidth();
        }
        this.mCurCanvas.drawBitmap(this.mLastKeyboardCropped, x, 0.0f, paint);
    }

    public boolean getKeyboardIsInMoveState() {
        return this.keyboardIsInMoveState;
    }

    @Override // com.swype.android.widget.SwypeView
    public void resizeCanvas() {
        super.resizeCanvas();
        resetKeyboardPosition();
    }

    public void startKeyboardMove(int x, int touchId) {
        this.keyboardIsInMoveState = true;
        this.lastMovePress = SystemClock.uptimeMillis();
        this.ime.hideCandidateView(true);
        this.mLastKeyboard = Bitmap.createBitmap(this.offScreenBitmap);
        Rect r = getKbBoundingRect(this.keyboardPosition, 1);
        this.mPressXOffset = x - r.left;
        sanitizeRect(r);
        this.mLastKeyboardCropped = Bitmap.createBitmap(this.mLastKeyboard, r.left, r.top, r.width(), r.height());
        this.positionToMove = this.keyboardPosition;
        this.mMovePathId = touchId;
        setCurCanvas(1);
        Rect rect = new Rect(0, 0, getLogicalWidth(), getLogicalHeight());
        replaceClipRect(this.mCurCanvas, rect);
    }

    public void onKeyFromCore(int key, int vkc, int type, int touchId, int x, int y) {
        TouchEventType touchState;
        if (type == 3 && VirtualKeyCode.isMove(vkc) && touchId != -1 && (touchState = this.touchStates.get(Integer.valueOf(touchId))) != null && touchState == TouchEventType.DOWN) {
            int left = getKbBoundingRect(this.keyboardPosition, 0).left;
            startKeyboardMove(left + x, touchId);
        }
    }

    public boolean onHighlight(int level, int key, int left, int top, int right, int bottom) {
        return VirtualKeyCode.isMove(key);
    }
}
