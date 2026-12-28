package com.swype.android.inputmethod;

import android.text.SpannableStringBuilder;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.UnderlineSpan;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import com.swype.android.compat.SetComposingRegionHandler;
import com.swype.android.connect.ConnectManager;

/* JADX INFO: loaded from: classes.dex */
public class SpellingTextManager {
    private static final int INITIAL_SEGMENT_LENGTH = 20;
    private static final int SPELLING_TEXT_DISPLAY_BOLD = 2;
    private static final int SPELLING_TEXT_DISPLAY_HIGHLIGHT = 4;
    private static final int SPELLING_TEXT_DISPLAY_LOWLIGHT = 8;
    private static final int SPELLING_TEXT_DISPLAY_UNDERLINE = 1;
    private int numberOfSegments;
    private SpannableStringBuilder ssb = new SpannableStringBuilder();
    private int[] spellingSegmentStartPosition = new int[20];
    private int[] spellingSegmentEndPosition = new int[20];
    private int tappedSegmentIndex = -1;
    private int composingStart = -1;

    public synchronized boolean updateSpelling(InputConnection ic, String[] spelling, byte[] spellingStates) {
        boolean zEquals;
        if (ic == null) {
            zEquals = false;
        } else if (spellingStates.length < spelling.length) {
            zEquals = false;
        } else {
            this.ssb.clear();
            this.numberOfSegments = spelling.length;
            for (int i = 0; i < this.numberOfSegments; i++) {
                this.ssb.append((CharSequence) spelling[i]);
                if (i != this.numberOfSegments - 1) {
                    this.ssb.append(' ');
                }
            }
            if (spelling.length > this.spellingSegmentStartPosition.length) {
                this.spellingSegmentStartPosition = new int[spelling.length + 20];
                this.spellingSegmentEndPosition = new int[spelling.length + 20];
            }
            int start = 0;
            for (int i2 = 0; i2 < this.numberOfSegments; i2++) {
                this.spellingSegmentStartPosition[i2] = start;
                this.spellingSegmentEndPosition[i2] = spelling[i2].length() + start;
                byte uiStyle = mapSpellingFormatToUIStyle(spellingStates[i2]);
                if ((uiStyle & 1) != 0) {
                    this.ssb.setSpan(new UnderlineSpan(), start, spelling[i2].length() + start, 33);
                }
                if ((uiStyle & 2) != 0) {
                    this.ssb.setSpan(new RelativeSizeSpan(1.5f), start, spelling[i2].length() + start, 33);
                }
                if ((uiStyle & 4) != 0) {
                    this.ssb.setSpan(new BackgroundColorSpan(-5592406), start, spelling[i2].length() + start, 33);
                }
                if ((uiStyle & 8) != 0) {
                    this.ssb.setSpan(new ForegroundColorSpan(-5592406), start, spelling[i2].length() + start, 33);
                }
                start += spelling[i2].length() + 1;
            }
            ic.beginBatchEdit();
            if (this.composingStart >= 0) {
                ic.setSelection(this.composingStart, this.composingStart);
                this.composingStart = -1;
            }
            ic.setComposingText(this.ssb, 1);
            ic.endBatchEdit();
            CharSequence preCur = ic.getTextBeforeCursor(this.ssb.length(), 0);
            if (preCur != null) {
                String preCursor = preCur.toString();
                zEquals = preCursor.equals(this.ssb.toString());
            } else {
                zEquals = false;
            }
        }
        return zEquals;
    }

    public synchronized void clearSpellingText(InputConnection ic, boolean isBatchEdit) {
        if (ic != null) {
            ExtractedTextRequest request = new ExtractedTextRequest();
            ExtractedText eText = ic.getExtractedText(request, 0);
            if (eText != null) {
                int start = eText.selectionStart + eText.startOffset;
                int end = eText.selectionEnd + eText.startOffset;
                if (end >= 0) {
                    ic.setSelection(end, end);
                }
                ic.setComposingText(ConnectManager.EMPTY, 1);
                if (start != end && start >= 0 && end >= 0) {
                    ic.setSelection(start, end);
                }
            }
            this.numberOfSegments = 0;
            this.tappedSegmentIndex = -1;
        }
    }

    public synchronized void onUserTap(int selStart) {
        if (selStart >= 0) {
            for (int i = 0; i < this.numberOfSegments; i++) {
                if (selStart >= this.spellingSegmentStartPosition[i] && selStart <= this.spellingSegmentEndPosition[i]) {
                    this.tappedSegmentIndex = i;
                    return;
                }
            }
            this.tappedSegmentIndex = -1;
        } else {
            this.tappedSegmentIndex = -1;
        }
    }

    public synchronized int getTappedSegmentIndex() {
        return this.tappedSegmentIndex;
    }

    public synchronized void clearTappedSegmentIndex() {
        this.tappedSegmentIndex = -1;
    }

    /* JADX WARN: Code duplicated, block: B:14:0x0015  */
    public synchronized boolean setComposingRegion(InputConnection ic, int start, int end) {
        boolean z;
        if (ic == null || start < 0 || end < start) {
            z = false;
        } else if (SetComposingRegionHandler.setComposingRegion(ic, start, end)) {
            this.composingStart = start;
            z = true;
        } else {
            z = false;
        }
        return z;
    }

    public synchronized void clearComposingRegion() {
        this.composingStart = -1;
    }

    private byte mapSpellingFormatToUIStyle(byte spellingFormat) {
        switch (spellingFormat) {
            case 0:
                return (byte) 5;
            case 1:
                return (byte) 3;
            case 2:
                return (byte) 1;
            case 3:
                return (byte) 9;
            default:
                return (byte) 0;
        }
    }
}
