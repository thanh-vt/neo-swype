package com.swype.android.jni;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.graphics.Rect;
import android.util.Log;
import com.nuance.nmsp.client.util.internal.dictationresult.parser.xml.xmlResults.XMLResultsHandler;
import com.swype.android.connect.ConnectManager;
import com.swype.android.inputmethod.ConfigSetting;
import com.swype.android.inputmethod.R;
import com.swype.android.inputmethod.ScreenDefinition;
import com.swype.android.inputmethod.SwypeApplication;
import com.swype.android.inputmethod.SwypeInputMethod;
import com.swype.android.widget.TouchEventType;
import com.swype.android.widget.ViewSize;
import java.io.File;
import java.io.FileDescriptor;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/* JADX INFO: loaded from: classes.dex */
public class SwypeCore {
    private static final String COMPRESSED_FILE_EXTENSION = ".mp3";
    public static final String PARAM_IS_TRIAL_BUILD = "is_trial";
    public static final String PARAM_NUMBER_OF_TIMERS = "timer_count";
    public static final String PARAM_VERSION_STRING = "version";
    private AppInterfaceCallback appInterfaceCallback;
    private ChoiceWindowCallback choiceWindowCallback;
    private ScreenDefinition currentScreenDef;
    private HelpDialogCallback helpDialogCallback;
    private IMEConversionCallback imeConversionCallback;
    private InputWindowCallback inputWindowCallback;
    private boolean isDebugVersion;
    private LicenseManagerCallback licenseManagerCallback;
    private long peer;
    private int peerRefCount;
    private PropertiesDialogCallback propDialogCallback;
    private final SwypeApplication swypeApp;
    private volatile UserDictionaryCallback udbManagerCallback;
    private final Timer timer = new Timer();
    private final ReadOnlyFileObjectList fileObjects = new ReadOnlyFileObjectList();
    private final String version = nativeGetJNIProperty(PARAM_VERSION_STRING);
    private final int timerCount = Integer.parseInt(nativeGetJNIProperty(PARAM_NUMBER_OF_TIMERS));
    private final SwypeTimerTask[] timerTasks = new SwypeTimerTask[this.timerCount];

    public interface AppInterfaceCallback {
        int getAdditionalEditorProperty(int i);

        int getApplicationId();

        boolean getEditorProperty(int i);

        String getEditorText();

        int[] getSelectedTextRegion();

        boolean isReturnKeyUsedAsEmoticon();

        void onActivateConversionIME(byte b);

        void onBeginBatchEdit();

        void onControlChar(char c);

        void onDetectZ1Path();

        void onEndBatchEdit();

        boolean onInputChar(char c, boolean z, int i);

        void onInputString(String str);

        void onInputVKC(int i, boolean z, boolean z2, boolean z3, boolean z4, int i2);

        void performHapticFeedback();

        void playBeep();

        void playKeyTapSound(int i);

        void replaceText(int i, String str);

        void selectTextRegion(int i, int i2, boolean z);

        void sendStats(String str, boolean z);

        void showMessage(String str, String str2, int i);

        void showTipNotify(String str, int i);

        void showUserQuery(String str, String str2, int i);
    }

    public interface ChoiceWindowCallback {
        void onHideChoice();

        void onShowChoice(int i);
    }

    public interface HelpDialogCallback {
        boolean isHelpDialogShown();

        void launchVideo();

        void showCompleteHelp(String str);

        void showContextHelp(String str);
    }

    public interface IMEConversionCallback {
        int getDefaultCandidateIndex();

        boolean hasMaximumSpellingSegmentReached();

        boolean onSetComposingRegion(int i, int i2);

        void onUpdateCandidates(String[] strArr, int[] iArr);

        boolean onUpdateSpellingText(String[] strArr, byte[] bArr);
    }

    public interface InputWindowCallback {
        Rect getChoiceWindowTextBounds(String str, int i, int i2);

        int[] getScreenDimension();

        void hideNavigationBar();

        boolean isShowingChoiceWindow();

        boolean isShowingHWCL();

        void onChoiceWindowDrawBitmap(String str, int i, int i2);

        void onChoiceWindowDrawBitmapTiledX(String str, int i, int i2, int i3);

        void onChoiceWindowDrawPolygon(int i, short[] sArr);

        void onChoiceWindowDrawText(boolean z, String str, int i, int i2, int i3, int i4, int i5, int i6, int i7);

        boolean onHighlight(int i, int i2, int i3, int i4, int i5, int i6);

        void onKBBeginDrawBuf(int i);

        void onKBDrawBackground(int i);

        void onKBDrawBegin();

        void onKBDrawBitmap(String str, Rect rect, int i, int i2, int i3);

        void onKBDrawHighlight(int i, int i2, int i3, int i4, int i5);

        void onKBDrawKeyboardBitmap(String str, int i, int i2, int i3, boolean z);

        void onKBDrawLine(int i, int i2, int i3, int i4, int i5, int i6);

        void onKBDrawText(String str, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, String str2, String str3);

        void onKBDrawTrace(int i, int i2, short[] sArr);

        void onKBFlushDrawingBuf(int i, int i2, int i3, int i4);

        void onKBInvalidate();

        void onKBInvalidateRect(Rect rect);

        void onKBSetClipping(int i, int i2, int i3, int i4);

        boolean onKeyFromCore(int i, int i2, int i3, int i4, int i5, int i6);

        void onResizeCanvas();

        void onSetChoiceWindowBackground(int i);

        void onSetChoiceWindowPosition(Rect rect);

        void onShowInputMethodSettingsLanguagesDialog();

        void onShowLanguageList();

        int onTranslateYToScreen(int i);

        void onWindowDrawFlush(int i);

        void showNavigationBar();
    }

    public static class LanguageList {
        public boolean[] isActive;
        public String[] langDisplayNames;
        public String[] langNames;
    }

    public interface LicenseManagerCallback {
        void closeLicense();

        String getLicenseValue(String str);

        boolean openLicense();
    }

    public interface PropertiesDialogCallback {
        void onShowPropertiesDialog();
    }

    interface ReadOnlyFileObject {
        long available() throws IOException;

        void close() throws IOException;

        long getStartOffset();

        int read(byte[] bArr, int i, int i2) throws IOException;
    }

    public interface UserDictionaryCallback {
        void onFoundUserWords(String[] strArr);

        void onUserWordDeleted(String str);

        void onUserWordsAdded(String[] strArr);
    }

    private native boolean nativeAddLanguageToConfigFile(String str);

    private native void nativeAddUserWord(String str, int i, boolean z);

    private native void nativeAppDoubleTap();

    private native void nativeAppSingleTap();

    private native void nativeCancelCurrentInputGesture();

    private native void nativeCheckLicense();

    /* JADX INFO: Access modifiers changed from: private */
    public native void nativeCloseDescriptor(int i);

    private native long nativeCreate(int i, String str);

    private native void nativeDeleteAllUserWords();

    private native void nativeDeleteUserWord(String str);

    private native void nativeDontShowHelpAgain();

    private native void nativeDrawKeyboard(int i, int i2, int i3, int i4);

    private native void nativeFindUserWords(String str);

    private native void nativeFinishPendingConversion(boolean z);

    private native void nativeFlushUserDatabase();

    private native int nativeGetActiveDispaly();

    private native String nativeGetActiveDisplayFile(String str);

    private native String nativeGetAttributionText();

    private native int nativeGetDescriptorFromFD(FileDescriptor fileDescriptor);

    private native String nativeGetDisplayNameFromLanguage(String str);

    private native byte[] nativeGetDragonSpeechKitApplicationKey();

    private native String nativeGetInterfaceLanguage();

    private native String nativeGetJNIProperty(String str);

    private native int nativeGetKeyboardHorzPos();

    private native int[] nativeGetKeyboardSize();

    private native int[] nativeGetKeyboardSizeByOrientation(int i);

    private native String nativeGetLanguageCodeFromName(String str);

    private native String nativeGetLanguageForLocale(String str, String str2);

    private native String nativeGetMessageLanguage();

    private native int nativeGetSettingAsIntOrBool(int i) throws NoSuchFieldException;

    private native String nativeGetSettingAsStr(int i);

    private native String nativeGetSupportedLanguages();

    private native String nativeGetSwib();

    private native String nativeGetTutorialFirstPage();

    private native boolean nativeIsDiacritic(int i);

    private native boolean nativeIsLanguageMGD(String str);

    private native int[] nativeLoadSettings(int i);

    private native void nativeNotifyCandidatesGone();

    private native void nativeNotifyCursorMovedFromCandidates();

    private native void nativeNotifyInsertionPointUpdate();

    private native void nativeNotifyNewInputSession();

    private native void nativeOnConversionCandidateLongPressed(int i);

    private native void nativeOnConversionCandidateSelect(int i);

    private native void nativeOnConversionSpellingEditTap(int i);

    private native void nativeOnHidingKeyboard();

    private native void nativeOnShowingKeyboard();

    private native void nativeOnUserQueryResult(boolean z, int i);

    private native void nativePropagateVkc(int i, boolean z);

    private native void nativeRefreshKeyboard();

    private native void nativeRelease(long j);

    private native boolean nativeRemoveLanguageFromConfigFile(String str);

    private native void nativeReplaceUserWord(String str, String str2);

    private native void nativeSaveSettings(int[] iArr);

    private native void nativeSendMouseData(int i, int i2, int i3, int i4, int i5, long j);

    private native void nativeSetActiveDisplay(int i, int i2);

    private native void nativeSetDebugShowKeyBoundaries(boolean z);

    private native void nativeSetHardwareKeyboard(boolean z);

    private native void nativeSetKeyboardHorzPos(int i);

    private native void nativeSetListOfInactiveLanguages(String str);

    private native void nativeSetLocale(String str, String str2);

    private native void nativeSetMessageLanguage(String str);

    private native void nativeSetMessageLanguageSync(String str);

    private native void nativeSetOrientation(int i, int i2);

    private native void nativeSetReturnKeyLabel(String str);

    private native void nativeSetReturnKeyType(int i);

    private native void nativeShowStartupTip();

    private native boolean nativeStartTutorial();

    private native void nativeStopTutorial();

    private native void nativeSwitchKeyboardLayout(int i);

    /* JADX INFO: Access modifiers changed from: private */
    public native void nativeTimerFunction(int i);

    private native String nativeTutorialOnButtonPress(int i);

    private native void nativeUpdateAutoCap();

    private native void nativeUpdateAutoSpace(boolean z);

    class SwypeTimerTask extends TimerTask {
        int timerId;

        SwypeTimerTask(int timerId) {
            this.timerId = timerId;
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            SwypeCore.this.nativeTimerFunction(this.timerId);
        }
    }

    class ReadOnlyFileObjectFD implements ReadOnlyFileObject {
        private AssetFileDescriptor afd;
        private int privateFd;

        ReadOnlyFileObjectFD(AssetFileDescriptor afd, int privateFd) {
            this.afd = afd;
            this.privateFd = privateFd;
        }

        @Override // com.swype.android.jni.SwypeCore.ReadOnlyFileObject
        public void close() throws IOException {
            if (this.privateFd != 0) {
                SwypeCore.this.nativeCloseDescriptor(this.privateFd);
                this.privateFd = 0;
            }
            if (this.afd != null) {
                this.afd.close();
                this.afd = null;
            }
        }

        @Override // com.swype.android.jni.SwypeCore.ReadOnlyFileObject
        public long available() {
            return this.afd.getLength();
        }

        @Override // com.swype.android.jni.SwypeCore.ReadOnlyFileObject
        public int read(byte[] buffer, int start, int length) {
            return 0;
        }

        @Override // com.swype.android.jni.SwypeCore.ReadOnlyFileObject
        public long getStartOffset() {
            return this.afd.getStartOffset();
        }
    }

    static class ReadOnlyFileObjectInputStream implements ReadOnlyFileObject {
        private InputStream is;

        ReadOnlyFileObjectInputStream(InputStream is) {
            this.is = is;
        }

        @Override // com.swype.android.jni.SwypeCore.ReadOnlyFileObject
        public void close() throws IOException {
            if (this.is != null) {
                this.is.close();
                this.is = null;
            }
        }

        @Override // com.swype.android.jni.SwypeCore.ReadOnlyFileObject
        public int read(byte[] buffer, int start, int length) throws IOException {
            return this.is.read(buffer, start, length);
        }

        @Override // com.swype.android.jni.SwypeCore.ReadOnlyFileObject
        public long available() throws IOException {
            return this.is.available();
        }

        @Override // com.swype.android.jni.SwypeCore.ReadOnlyFileObject
        public long getStartOffset() {
            return 0L;
        }
    }

    static class ReadOnlyFileObjectZip implements ReadOnlyFileObject {
        private ZipEntry entry;
        private ZipInputStream is;

        ReadOnlyFileObjectZip(ZipInputStream is, ZipEntry entry) {
            this.is = is;
            this.entry = entry;
        }

        @Override // com.swype.android.jni.SwypeCore.ReadOnlyFileObject
        public void close() throws IOException {
            this.entry = null;
            if (this.is != null) {
                this.is.close();
                this.is = null;
            }
        }

        @Override // com.swype.android.jni.SwypeCore.ReadOnlyFileObject
        public long available() {
            return this.entry.getSize();
        }

        @Override // com.swype.android.jni.SwypeCore.ReadOnlyFileObject
        public int read(byte[] buf, int offs, int len) throws IOException {
            int startOffs = offs;
            while (len > 0) {
                int count = SwypeCore.readSafe(this.is, buf, offs, len);
                if (count == -1) {
                    break;
                }
                offs += count;
                len -= count;
            }
            return offs - startOffs;
        }

        @Override // com.swype.android.jni.SwypeCore.ReadOnlyFileObject
        public long getStartOffset() {
            return 0L;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int readSafe(InputStream is, byte[] buf, int offs, int len) throws IOException {
        return is.read(buf, offs, len <= 4096 ? len : 4096);
    }

    class ReadOnlyFileObjectList {
        private final Map<String, ReadOnlyFileObject> map = new HashMap();

        ReadOnlyFileObjectList() {
        }

        synchronized ReadOnlyFileObject get(String filename) {
            return this.map.get(filename);
        }

        synchronized void addObject(String filename, AssetFileDescriptor afd, int privateFd) {
            this.map.put(filename, SwypeCore.this.new ReadOnlyFileObjectFD(afd, privateFd));
        }

        synchronized void addObject(String filename, InputStream is) {
            this.map.put(filename, new ReadOnlyFileObjectInputStream(is));
        }

        synchronized void addObject(String filename, ZipInputStream is, ZipEntry entry) {
            this.map.put(filename, new ReadOnlyFileObjectZip(is, entry));
        }

        synchronized ReadOnlyFileObject remove(String fileName) {
            return this.map.remove(fileName);
        }

        synchronized void cleanup() {
            for (ReadOnlyFileObject roFileObj : this.map.values()) {
                try {
                    roFileObj.close();
                } catch (Exception ex) {
                    Log.e(ConfigSetting.LOGTAG, "Error closing file", ex);
                }
            }
            this.map.clear();
        }
    }

    public SwypeCore(SwypeApplication swypeApp) {
        this.swypeApp = swypeApp;
    }

    static {
        boolean foundNativeLib = false;
        try {
            System.loadLibrary("SwypeCore.3.26.92.39125");
            foundNativeLib = true;
        } catch (Throwable ex) {
            Log.e(ConfigSetting.LOGTAG, "loadLibrary(SwypeCore.3.26.92.39125) failed", ex);
        }
        if (!foundNativeLib) {
            try {
                System.loadLibrary("SwypeCore");
                foundNativeLib = true;
            } catch (Throwable ex) {
                Log.e(ConfigSetting.LOGTAG, "loadLibrary(SwypeCore) failed", ex);
            }
        }
        if (!foundNativeLib) {
            foundNativeLib = loadNativeLibrary(SwypeApplication.NATIVE_LIB_VERSION_FILE_NAME);
        }
        if (!foundNativeLib) {
            foundNativeLib = loadNativeLibrary(SwypeApplication.DEFAULT_NATIVE_LIB_FILE_NAME);
        }
    }

    protected static boolean loadNativeLibrary(String filename) {
        boolean loadedLibrary = false;
        try {
            File swypeCore = new File(SwypeApplication.NATIVE_LIB_FILE_DIR, filename);
            if (swypeCore.exists()) {
                System.load(SwypeApplication.NATIVE_LIB_FILE_DIR + File.separator + filename);
                loadedLibrary = true;
            }
        } catch (Throwable ex) {
            Log.e(ConfigSetting.LOGTAG, "Error loading local library:" + ex.getMessage());
        }
        if (!loadedLibrary) {
            try {
                File swypeSystem = new File(SwypeApplication.SYSTEM_NATIVE_LIB_FILE_DIR, filename);
                if (swypeSystem.exists()) {
                    System.load(SwypeApplication.SYSTEM_NATIVE_LIB_FILE_DIR + File.separator + filename);
                    return true;
                }
                return loadedLibrary;
            } catch (Throwable ex2) {
                Log.e(ConfigSetting.LOGTAG, "Error loading System library:" + ex2.getMessage());
                return loadedLibrary;
            }
        }
        return loadedLibrary;
    }

    public synchronized void onCreateDefault() {
        this.currentScreenDef = ScreenDefinition.getCurrentScreenDefinition(this.swypeApp, 0);
        onCreate(this.currentScreenDef.getOrientation(), this.currentScreenDef.getType().getName());
    }

    public synchronized void onCreate(int initialOrientation, String screenSize) {
        if (this.swypeApp.hasSwypeUpgraded()) {
            this.swypeApp.cleanupCachedFiles();
            this.swypeApp.setUpgradeFlagOff();
        }
        if (create(initialOrientation, screenSize)) {
            ApplicationInfo appInfo = this.swypeApp.getApplicationInfo();
            this.isDebugVersion = (appInfo.flags & 2) != 0;
            String thisVersion = getVersionString();
            Log.i(ConfigSetting.LOGTAG, "Swype version: [" + thisVersion + "][" + SwypeApplication.SWYPE_VERSION + "] isDefault=" + this.swypeApp.getResources().getBoolean(R.bool.im_is_default));
            try {
                PackageInfo packageInfo = this.swypeApp.getPackageManager().getPackageInfo(this.swypeApp.getPackageName(), 0);
                Log.i(ConfigSetting.LOGTAG, "InputMethod version: [" + packageInfo.versionName + "]");
            } catch (PackageManager.NameNotFoundException e) {
                Log.i(ConfigSetting.LOGTAG, "Unable to access InputMethod version for package name: " + e.getMessage());
            }
        }
        this.swypeApp.checkLocaleChange();
    }

    private synchronized boolean create(int initialOrientation, String screenSize) {
        boolean initial;
        initial = this.peer == 0;
        if (initial) {
            this.swypeApp.initializeDirectories();
            this.peer = nativeCreate(initialOrientation, screenSize);
        }
        if (this.peer != 0) {
            this.peerRefCount++;
        }
        return initial;
    }

    public synchronized void onDestroy() {
        if (this.peer != 0) {
            this.peerRefCount--;
            if (this.peerRefCount == 0) {
                nativeRelease(this.peer);
                this.peer = 0L;
                this.fileObjects.cleanup();
                for (int timerId = 0; timerId < this.timerCount; timerId++) {
                    stopTimer(timerId);
                }
            }
        }
    }

    public void onShowing() {
        nativeOnShowingKeyboard();
    }

    public void onHiding() {
        nativeOnHidingKeyboard();
    }

    public void setActiveDisplay(int display_no, int width) {
        nativeSetActiveDisplay(display_no, width);
    }

    public int getActiveDisplayNum() {
        return nativeGetActiveDispaly();
    }

    public void setKeyboardHorzPos(int pos) {
        nativeSetKeyboardHorzPos(pos);
    }

    public int getKeyboardHorzPos() {
        return nativeGetKeyboardHorzPos();
    }

    public ViewSize getKeyboardSize() {
        int[] sizes = nativeGetKeyboardSize();
        return sizes != null ? new ViewSize(sizes[0], sizes[1]) : new ViewSize(1, 1);
    }

    public ViewSize getKeyboardSize(int orientation) {
        int[] sizes = nativeGetKeyboardSizeByOrientation(orientation);
        return sizes != null ? new ViewSize(sizes[0], sizes[1]) : new ViewSize(1, 1);
    }

    public void setHardwareKeyboard(boolean keyboardOut) {
        nativeSetHardwareKeyboard(keyboardOut);
    }

    public boolean isDiacritic(int character) {
        return nativeIsDiacritic(character);
    }

    public void propagateVkc(int vkc, boolean isPhysicalPress) {
        nativePropagateVkc(vkc, isPhysicalPress);
    }

    public void registerInputWindow(InputWindowCallback inputWindowCallback) {
        this.inputWindowCallback = inputWindowCallback;
    }

    public void registerChoiceWindow(ChoiceWindowCallback choiceWindowCallback) {
        this.choiceWindowCallback = choiceWindowCallback;
    }

    public void registerAppInterface(AppInterfaceCallback appInterfaceCallback) {
        this.appInterfaceCallback = appInterfaceCallback;
    }

    public void registerPropertiesDialog(PropertiesDialogCallback propDialogCallback) {
        this.propDialogCallback = propDialogCallback;
    }

    public void registerHelpDialog(HelpDialogCallback helpDialogCallback) {
        this.helpDialogCallback = helpDialogCallback;
    }

    public void registgerLicenseCallback(LicenseManagerCallback licenseManagerwCallback) {
        this.licenseManagerCallback = licenseManagerwCallback;
    }

    public void registerIMEConversionCallback(IMEConversionCallback callback) {
        this.imeConversionCallback = callback;
    }

    public void registerUserDictionaryCallback(UserDictionaryCallback callback) {
        this.udbManagerCallback = callback;
    }

    public void onConversionCandidateSelect(int id) {
        nativeOnConversionCandidateSelect(id);
    }

    public void onConversionCandidateLongPressed(int id) {
        nativeOnConversionCandidateLongPressed(id);
    }

    public void onConversionSpellingEditTap(int spellingStringIndex) {
        nativeOnConversionSpellingEditTap(spellingStringIndex);
    }

    public void finishPendingConversion(boolean accept) {
        nativeFinishPendingConversion(accept);
    }

    public void cancelCurrentInputGesture() {
        nativeCancelCurrentInputGesture();
    }

    private void ncbKBInvalidate() {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onKBInvalidate();
        }
    }

    private void ncbKBInvalidateRect(int left, int top, int right, int bottom) {
        if (this.inputWindowCallback != null) {
            Rect rect = new Rect(left, top, right, bottom);
            this.inputWindowCallback.onKBInvalidateRect(rect);
        }
    }

    private void ncbResizeCanvas() {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onResizeCanvas();
        }
    }

    private void ncbKBBeginDraw() {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onKBDrawBegin();
        }
    }

    private void ncbKBBeginDrawBuf(int imageLayer) {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onKBBeginDrawBuf(imageLayer);
        }
    }

    private void ncbKBSetClipping(int left, int top, int right, int bottom) {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onKBSetClipping(left, top, right, bottom);
        }
    }

    private void ncbKBDrawKeyboardBitmap(String keyboard, int activeKeyboard, int shiftState, int keyboardType, boolean isDynamic) {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onKBDrawKeyboardBitmap(keyboard, activeKeyboard, shiftState, keyboardType, isDynamic);
        }
    }

    private void ncbKBDrawLine(int start_x, int start_y, int end_x, int end_y, int color, int lineWidth) {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onKBDrawLine(start_x, start_y, end_x, end_y, color, lineWidth);
        }
    }

    private void ncbKBDrawTrace(int color, int lineWidth, short[] points) {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onKBDrawTrace(color, lineWidth, points);
        }
    }

    private void ncbKBDrawBitmap(String bitmapName, int left, int top, int right, int bottom, int horizontalAlign, int verticalAlign, int scaleType) {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onKBDrawBitmap(bitmapName, new Rect(left, top, right, bottom), horizontalAlign, verticalAlign, scaleType);
        }
    }

    private void ncbKBDrawText(String text, int left, int top, int right, int bottom, int color, int fontSize, int horizontalAlign, int verticalAlign, String alternativeIcon, String fontName) {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onKBDrawText(text, left, top, right, bottom, color, fontSize, horizontalAlign, verticalAlign, alternativeIcon, fontName);
        }
    }

    private void ncbKBDrawHighlight(int left, int top, int right, int bottom, int hiliteLevel) {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onKBDrawHighlight(left, top, right, bottom, hiliteLevel);
        }
    }

    private void ncbKBDrawBackground(int color) {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onKBDrawBackground(color);
        }
    }

    private void ncbChoiceWindowDrawText(boolean isHilited, String text, int left, int top, int right, int bottom, int color, int textStyle, int alignment) {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onChoiceWindowDrawText(isHilited, text, left, top, right, bottom, color, textStyle, alignment);
        }
    }

    private void ncbChoiceWindowDrawPolygon(int color, short[] points) {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onChoiceWindowDrawPolygon(color, points);
        }
    }

    private void ncbChoiceWindowSetPos(int left, int top, int right, int bottom) {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onSetChoiceWindowPosition(new Rect(left, top, right, bottom));
        }
    }

    private void ncbChoiceWindowHide() {
        if (this.choiceWindowCallback != null) {
            this.choiceWindowCallback.onHideChoice();
        }
    }

    private void ncbChoiceWindowShow(int winType) {
        if (this.choiceWindowCallback != null) {
            this.choiceWindowCallback.onShowChoice(winType);
        }
    }

    private boolean ncbIsShowingChoiceWindow() {
        if (this.inputWindowCallback != null) {
            return this.inputWindowCallback.isShowingChoiceWindow();
        }
        return false;
    }

    private boolean ncbIsShowingHWCL() {
        if (this.inputWindowCallback != null) {
            return this.inputWindowCallback.isShowingHWCL();
        }
        return false;
    }

    private void ncbChoiceWindowSetBgColor(int color) {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onSetChoiceWindowBackground(color);
        }
    }

    private void ncbChoiceWindowDrawBitmap(String bitmapName, int x, int y) {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onChoiceWindowDrawBitmap(bitmapName, x, y);
        }
    }

    private void ncbChoiceWindowDrawBitmapTiledX(String bitmapName, int x, int y, int repeat) {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onChoiceWindowDrawBitmapTiledX(bitmapName, x, y, repeat);
        }
    }

    private void ncbOnWindowDrawFlush(int whichWindow) {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onWindowDrawFlush(whichWindow);
        }
    }

    private void ncbKBFlushDrawingBuf(int left, int top, int right, int bottom) {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onKBFlushDrawingBuf(left, top, right, bottom);
        }
    }

    private boolean ncbAppSendChar(char ch, boolean shiftKeyIsDown, int vkc) {
        if (this.appInterfaceCallback != null) {
            return this.appInterfaceCallback.onInputChar(ch, shiftKeyIsDown, vkc);
        }
        return false;
    }

    private void ncbAppSendControlChar(char ch) {
        if (this.appInterfaceCallback != null) {
            this.appInterfaceCallback.onControlChar(ch);
        }
    }

    private void ncbAppSendVKC(int vkc, boolean shiftKeyIsDown, boolean controlKeyIsDown, boolean shiftModeIsOn, boolean controlModeIsOn, int sendUpDown) {
        if (this.appInterfaceCallback != null) {
            this.appInterfaceCallback.onInputVKC(vkc, shiftKeyIsDown, controlKeyIsDown, shiftModeIsOn, controlModeIsOn, sendUpDown);
        }
    }

    private void ncbAppSendText(String text) {
        if (this.appInterfaceCallback != null) {
            this.appInterfaceCallback.onInputString(text);
        }
    }

    private boolean ncbGetEditorPropertyType(int property) {
        if (this.appInterfaceCallback != null) {
            return this.appInterfaceCallback.getEditorProperty(property);
        }
        return false;
    }

    private int ncbGetEditorPropertyValue(int property) {
        if (this.appInterfaceCallback != null) {
            return this.appInterfaceCallback.getAdditionalEditorProperty(property);
        }
        return 0;
    }

    private String ncbAppGetEditorText() {
        String text;
        return (this.appInterfaceCallback == null || (text = this.appInterfaceCallback.getEditorText()) == null) ? ConnectManager.EMPTY : text;
    }

    private void ncbAppSelectText(int start, int length, boolean immediate) {
        if (this.appInterfaceCallback != null) {
            this.appInterfaceCallback.selectTextRegion(start, length, immediate);
        }
    }

    private void ncbAppReplaceText(int deleteLength, String newText) {
        if (this.appInterfaceCallback != null) {
            this.appInterfaceCallback.replaceText(deleteLength, newText);
        }
    }

    private int[] ncbAppGetSelectedTextPos() {
        int[] result;
        return (this.appInterfaceCallback == null || (result = this.appInterfaceCallback.getSelectedTextRegion()) == null) ? new int[]{-1, -1} : result;
    }

    private int ncbGetApplicationId() {
        if (this.appInterfaceCallback != null) {
            return this.appInterfaceCallback.getApplicationId();
        }
        return 0;
    }

    private void ncbAppShowUserQuery(String title, String question, int token) {
        if (this.appInterfaceCallback != null) {
            this.appInterfaceCallback.showUserQuery(title, question, token);
        }
    }

    private void ncbAppShowMessage(String title, String msg) {
        if (this.appInterfaceCallback != null) {
            this.appInterfaceCallback.showMessage(title, msg, 0);
        }
    }

    private void ncbAppPlayBeep() {
        if (this.appInterfaceCallback != null) {
            this.appInterfaceCallback.playBeep();
        }
    }

    private void ncbAppShowTipNotify(String tipText, int duration) {
        if (this.appInterfaceCallback != null) {
            this.appInterfaceCallback.showTipNotify(tipText, duration);
        }
    }

    private void ncbShowPropertiesDialog() {
        if (this.propDialogCallback != null) {
            this.propDialogCallback.onShowPropertiesDialog();
        }
    }

    private void ncbStartTimer(int timerId, int expireMsec) {
        if (timerId >= 0 && timerId < this.timerCount) {
            synchronized (this.timerTasks) {
                stopTimer(timerId);
                this.timerTasks[timerId] = new SwypeTimerTask(timerId);
                this.timer.schedule(this.timerTasks[timerId], expireMsec);
            }
        }
    }

    private void ncbStopTimer(int timerId) {
        if (timerId >= 0 && timerId < this.timerCount) {
            stopTimer(timerId);
        }
    }

    private void stopTimer(int timerId) {
        synchronized (this.timerTasks) {
            if (this.timerTasks[timerId] != null) {
                this.timerTasks[timerId].cancel();
                this.timerTasks[timerId] = null;
            }
        }
    }

    private boolean ncbIsShowingHelpDialog() {
        if (this.helpDialogCallback != null) {
            return this.helpDialogCallback.isHelpDialogShown();
        }
        return false;
    }

    private void ncbOnShowContextHelp(String htmlHelpText) {
        if (this.helpDialogCallback != null) {
            this.helpDialogCallback.showContextHelp(htmlHelpText);
        }
    }

    private void ncbOnShowCompleteHelp(String htmlHelpText) {
        if (this.helpDialogCallback != null) {
            this.helpDialogCallback.showCompleteHelp(htmlHelpText);
        }
    }

    private int[] ncbGetChocieWindowTextBounds(String text, int style, int horizontalAlign) {
        if (this.inputWindowCallback == null) {
            return new int[]{0, 0, 0, 0};
        }
        Rect bounds = this.inputWindowCallback.getChoiceWindowTextBounds(text, style, horizontalAlign);
        return new int[]{bounds.left, bounds.top, bounds.right, bounds.bottom};
    }

    private void ncbShowLanguageChoiceList() {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onShowLanguageList();
        }
    }

    private void ncbShowInputMethodSettingsLanguages() {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.onShowInputMethodSettingsLanguagesDialog();
        }
    }

    private int ncbTranslateYToScreen(int y) {
        return this.inputWindowCallback != null ? this.inputWindowCallback.onTranslateYToScreen(y) : y;
    }

    private int[] ncbGetScreenDimension() {
        if (this.inputWindowCallback != null) {
            return this.inputWindowCallback.getScreenDimension();
        }
        return null;
    }

    private boolean ncbOpenLicenseFile() {
        if (this.licenseManagerCallback != null) {
            return this.licenseManagerCallback.openLicense();
        }
        return false;
    }

    private void ncbCloseLicenseFile() {
        if (this.licenseManagerCallback != null) {
            this.licenseManagerCallback.closeLicense();
        }
    }

    private String ncbGetLicenseValue(String name) {
        if (this.licenseManagerCallback != null) {
            return this.licenseManagerCallback.getLicenseValue(name);
        }
        return null;
    }

    private boolean ncbOnKey(int key, int vkc, int type, int touchId, int x, int y) {
        if (this.inputWindowCallback != null) {
            return this.inputWindowCallback.onKeyFromCore(key, vkc, type, touchId, x, y);
        }
        return false;
    }

    private boolean ncbOnHighlight(int level, int key, int left, int top, int right, int bottom) {
        if (this.inputWindowCallback != null) {
            return this.inputWindowCallback.onHighlight(level, key, left, top, right, bottom);
        }
        return false;
    }

    private String normlizeAssetFileName(String fileName) {
        if (fileName == null) {
            return null;
        }
        if (fileName.startsWith(SwypeApplication.NATIVE_DATA_FILE_DIR)) {
            return SwypeApplication.ASSET_DATA_FILES_FOLDER + fileName.substring(SwypeApplication.NATIVE_DATA_FILE_DIR.length());
        }
        int idx = fileName.indexOf("/swypedata/");
        if (idx >= 0) {
            return SwypeApplication.ASSET_DATA_FILES_FOLDER + fileName.substring(idx + "/swypedata".length());
        }
        Log.w(ConfigSetting.LOGTAG, "normlizeAssetFileName: unexpected path '" + fileName + "'");
        return null;
    }

    private boolean ncbOpenAssetFile(String fileName) {
        InputStream is;
        String assetFileName = normlizeAssetFileName(fileName);
        if (assetFileName == null) {
            return false;
        }
        try {
            try {
                is = this.swypeApp.getAssets().open(assetFileName);
            } catch (IOException e) {
                is = this.swypeApp.getAssets().open(assetFileName + COMPRESSED_FILE_EXTENSION);
                if (is != null && assetFileName.endsWith(".le")) {
                    ZipInputStream zis = new ZipInputStream(is);
                    ZipEntry entry = zis.getNextEntry();
                    if (entry != null) {
                        this.fileObjects.addObject(fileName, zis, entry);
                        return true;
                    }
                    is.close();
                    is = null;
                }
            }
            if (is != null) {
                this.fileObjects.addObject(fileName, is);
                return true;
            }
        } catch (IOException ignored) {
            if (!fileName.endsWith("inactivelang.txt")) {
                Log.e(ConfigSetting.LOGTAG, "Exception in ncbOpenRawFile '" + fileName + "' error:" + ignored.getMessage());
            }
        }
        return false;
    }

    private int ncbOpenAssetFileFd(String fileName) {
        AssetFileDescriptor afd;
        String assetFileName = normlizeAssetFileName(fileName);
        if (assetFileName == null) {
            return 0;
        }
        try {
            afd = this.swypeApp.getAssets().openFd(assetFileName);
        } catch (IOException e) {
            try {
                afd = this.swypeApp.getAssets().openFd(assetFileName + COMPRESSED_FILE_EXTENSION);
            } catch (IOException ex2) {
                Log.e(ConfigSetting.LOGTAG, "Exception in ncbOpenAssetFileFd '" + ex2.getMessage() + "'");
                return 0;
            }
        }
        if (afd == null) {
            return 0;
        }
        int fd = nativeGetDescriptorFromFD(afd.getFileDescriptor());
        this.fileObjects.addObject(fileName, afd, fd);
        return fd;
    }

    private void ncbCloseAssetFile(String fileName) {
        ReadOnlyFileObject rof = this.fileObjects.remove(fileName);
        if (rof != null) {
            try {
                rof.close();
            } catch (IOException e) {
            }
        }
    }

    private long ncbGetAssetFileStartOffset(String fileName) {
        ReadOnlyFileObject rof = this.fileObjects.get(fileName);
        if (rof != null) {
            return rof.getStartOffset();
        }
        return -1L;
    }

    private long ncbGetAssetFileLength(String fileName) {
        ReadOnlyFileObject rof = this.fileObjects.get(fileName);
        if (rof == null) {
            return 0L;
        }
        try {
            return rof.available();
        } catch (IOException ex) {
            Log.e(ConfigSetting.LOGTAG, "Exception in ncbGetRawFileLength '" + fileName + "' error:" + ex.getMessage());
            return 0L;
        }
    }

    private int ncbReadFileContents(String fileName, byte[] dataOut, int offset, int length) {
        ReadOnlyFileObject rof = this.fileObjects.get(fileName);
        if (rof == null) {
            return 0;
        }
        try {
            return rof.read(dataOut, offset, length);
        } catch (IOException ex) {
            Log.e(ConfigSetting.LOGTAG, "Exception in ncbReadFileContents error:" + ex.getMessage());
            return 0;
        }
    }

    private boolean ncbIsReturnKeyShowingEmoticon() {
        if (this.appInterfaceCallback != null) {
            return this.appInterfaceCallback.isReturnKeyUsedAsEmoticon();
        }
        return false;
    }

    private void ncbLaunchVideo() {
        if (this.helpDialogCallback != null) {
            this.helpDialogCallback.launchVideo();
        }
    }

    private void ncbPerformHapticFeedback() {
        if (this.appInterfaceCallback != null) {
            this.appInterfaceCallback.performHapticFeedback();
        }
    }

    private void ncbPlayKeyTapSound(int sound) {
        if (this.appInterfaceCallback != null) {
            this.appInterfaceCallback.playKeyTapSound(sound);
        }
    }

    private void ncbAppOnDetectZ1Path() {
        if (this.appInterfaceCallback != null) {
            this.appInterfaceCallback.onDetectZ1Path();
        }
    }

    private String[] splitWithCommad(String inputStr) {
        if (inputStr == null || inputStr.length() == 0) {
            return null;
        }
        String replaced = inputStr.replace("\\,", XMLResultsHandler.SEP_COMMA);
        return replaced.split(XMLResultsHandler.SEP_COMMA);
    }

    private void ncbOnActivateConversionIME(byte imeType) {
        if (this.appInterfaceCallback != null) {
            this.appInterfaceCallback.onActivateConversionIME(imeType);
        }
    }

    private boolean ncbOnUpdateConversionSpellingText(String[] spellingStringSegment, byte[] strSegmentStates) {
        if (this.imeConversionCallback != null) {
            return this.imeConversionCallback.onUpdateSpellingText(spellingStringSegment, strSegmentStates);
        }
        return false;
    }

    private boolean ncbOnSetComposingRegion(int start, int end) {
        if (this.imeConversionCallback != null) {
            return this.imeConversionCallback.onSetComposingRegion(start, end);
        }
        return false;
    }

    private void ncbOnUpdateConversionCandidates(String[] candidatesStr, int[] properties) {
        if (this.imeConversionCallback != null) {
            this.imeConversionCallback.onUpdateCandidates(candidatesStr, properties);
        }
    }

    private boolean ncbMaximumSpellingSegmentReached() {
        if (this.imeConversionCallback != null) {
            return this.imeConversionCallback.hasMaximumSpellingSegmentReached();
        }
        return false;
    }

    private int ncbGetDefaultCandidateIndex() {
        if (this.imeConversionCallback != null) {
            return this.imeConversionCallback.getDefaultCandidateIndex();
        }
        return -1;
    }

    private boolean ncbAddFont(String fontName) {
        return true;
    }

    private boolean ncbRemoveFont(String fontName) {
        return true;
    }

    private void ncbSendStats(String stats, boolean addApp) {
        if (this.appInterfaceCallback != null) {
            this.appInterfaceCallback.sendStats(stats, addApp);
        }
    }

    private void ncbBeginBatchEdit() {
        if (this.appInterfaceCallback != null) {
            this.appInterfaceCallback.onBeginBatchEdit();
        }
    }

    private void ncbEndBatchEdit() {
        if (this.appInterfaceCallback != null) {
            this.appInterfaceCallback.onEndBatchEdit();
        }
    }

    private void ncbOnFoundUserWords(String[] words) {
        UserDictionaryCallback callback = this.udbManagerCallback;
        if (callback != null) {
            callback.onFoundUserWords(words);
        }
    }

    private void ncbOnUserWordsAdded(String[] words) {
        UserDictionaryCallback callback = this.udbManagerCallback;
        if (callback != null) {
            callback.onUserWordsAdded(words);
        }
    }

    private void ncbOnUserWordDeleted(String word) {
        UserDictionaryCallback callback = this.udbManagerCallback;
        if (callback != null) {
            callback.onUserWordDeleted(word);
        }
    }

    private void ncbShowNavigationBar() {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.showNavigationBar();
        }
    }

    private void ncbHideNavigationBar() {
        if (this.inputWindowCallback != null) {
            this.inputWindowCallback.hideNavigationBar();
        }
    }

    public void sendMouseEvent(int window, TouchEventType event, int x, int y, int pathId, long timestamp) {
        if (this.peer != 0) {
            nativeSendMouseData(window, event.getValue(), x, y, pathId, timestamp);
        }
    }

    public void saveSettings(int[] values) {
        if (this.peer != 0) {
            nativeSaveSettings(values);
        }
    }

    public int[] loadSettings(int numOfValues) {
        if (this.peer != 0) {
            return nativeLoadSettings(numOfValues);
        }
        return null;
    }

    public void setOrientation(int orientation, int width) {
        if (this.peer != 0) {
            nativeSetOrientation(orientation, width);
        }
    }

    public void appDoubleTap() {
        nativeAppDoubleTap();
    }

    public void appSingleTap() {
        nativeAppSingleTap();
    }

    public void updateAutoCap() {
        nativeUpdateAutoCap();
    }

    public void notifyInsertionPointUpdate() {
        nativeNotifyInsertionPointUpdate();
    }

    public void notifyCandidatesGone() {
        nativeNotifyCandidatesGone();
    }

    public void notifyCursorMovedFromCandidates() {
        nativeNotifyCursorMovedFromCandidates();
    }

    public String getInterfaceLanguage() {
        return nativeGetInterfaceLanguage();
    }

    public String getSwib() {
        return nativeGetSwib();
    }

    public String getSetting(int settingIndex) {
        String result = nativeGetSettingAsStr(settingIndex);
        if (result != null) {
            return result;
        }
        if (this.isDebugVersion) {
            throw new RuntimeException("Invalid settings value index=" + settingIndex + ". Is this setting Optional?");
        }
        return ConnectManager.EMPTY;
    }

    public String getSetting(int settingIndex, String defaultValue) {
        String result = nativeGetSettingAsStr(settingIndex);
        return result == null ? defaultValue : result;
    }

    public int getSettingInt(int settingIndex) {
        try {
            return nativeGetSettingAsIntOrBool(settingIndex);
        } catch (NoSuchFieldException e) {
            if (this.isDebugVersion) {
                throw new RuntimeException("Invalid settings value index=" + settingIndex + ". Is this setting Optional?");
            }
            return 0;
        }
    }

    public int getSettingInt(int settingIndex, int defaultValue) {
        try {
            return nativeGetSettingAsIntOrBool(settingIndex);
        } catch (NoSuchFieldException e) {
            return defaultValue;
        }
    }

    public boolean getSettingBool(int settingIndex) {
        return getSettingInt(settingIndex) != 0;
    }

    public boolean getSettingBool(int settingIndex, boolean defaultValue) {
        try {
            return nativeGetSettingAsIntOrBool(settingIndex) != 0;
        } catch (NoSuchFieldException e) {
            return defaultValue;
        }
    }

    public String getMessageLanguage() {
        return nativeGetMessageLanguage();
    }

    public boolean isLanguageMGD(String langName) {
        return nativeIsLanguageMGD(langName);
    }

    public void setMessageLanguage(String lang) {
        if (SwypeInputMethod.isSelected()) {
            nativeSetMessageLanguage(lang);
        } else {
            nativeSetMessageLanguageSync(lang);
        }
    }

    public void updateAutoSpace(boolean hasSelection) {
        nativeUpdateAutoSpace(hasSelection);
    }

    public String getLanguageCodeFromName(String langName) {
        return nativeGetLanguageCodeFromName(langName);
    }

    public String getDisplayNameFromLanguage(String langName) {
        return nativeGetDisplayNameFromLanguage(langName);
    }

    public void dontShowHelpAgain() {
        nativeDontShowHelpAgain();
    }

    public void onUserQueryResult(boolean answer, int token) {
        nativeOnUserQueryResult(answer, token);
    }

    public void addUserWord(String word) {
        nativeAddUserWord(word, 5, false);
    }

    public boolean addLanguageToConfigFile(String language) {
        return nativeAddLanguageToConfigFile(language);
    }

    public boolean removeLanguageFromConfigFile(String language) {
        return nativeRemoveLanguageFromConfigFile(language);
    }

    public void importDictionaryWord(String word) {
        nativeAddUserWord(word, 3, true);
    }

    public void importGivenName(String name) {
        nativeAddUserWord(name, 2, true);
    }

    public void importFamilyName(String name) {
        nativeAddUserWord(name, 1, true);
    }

    public void deleteUserWord(String word) {
        nativeDeleteUserWord(word);
    }

    public void deleteAllUserWords() {
        nativeDeleteAllUserWords();
    }

    public void findUserWords(String key) {
        nativeFindUserWords(key);
    }

    public void replaceUserWord(String originalWord, String newWord) {
        nativeReplaceUserWord(originalWord, newWord);
    }

    public void flushUserDatabase() {
        nativeFlushUserDatabase();
    }

    public String getAttributionText() {
        return nativeGetAttributionText();
    }

    public void setLocale(String lang, String country) {
        if ("in".equals(lang)) {
            lang = "id";
        } else if ("iw".equals(lang)) {
            lang = "he";
        } else if ("ji".equals(lang)) {
            lang = "yi";
        } else if ("nb".equals(lang)) {
            lang = "no";
        }
        nativeSetLocale(lang, country);
    }

    public String getLanguageForLocale(String lang, String country) {
        return nativeGetLanguageForLocale(lang, country);
    }

    public void switchKeyboardLayout(int keyboard) {
        nativeSwitchKeyboardLayout(keyboard);
    }

    public LanguageList getSupportedLanguages() {
        String langStr = nativeGetSupportedLanguages();
        if (langStr == null) {
            return new LanguageList();
        }
        String[] langList = langStr.split(XMLResultsHandler.SEP_COMMA);
        int numOfLang = langList.length / 3;
        LanguageList result = new LanguageList();
        result.langNames = new String[numOfLang];
        int i = 0;
        int index = 0;
        while (i < numOfLang) {
            result.langNames[i] = langList[index];
            i++;
            index++;
        }
        result.langDisplayNames = new String[numOfLang];
        int i2 = 0;
        while (i2 < numOfLang) {
            result.langDisplayNames[i2] = langList[index];
            i2++;
            index++;
        }
        result.isActive = new boolean[numOfLang];
        int i3 = 0;
        while (i3 < numOfLang) {
            String isActiveStr = langList[index];
            result.isActive[i3] = isActiveStr.equals("1");
            i3++;
            index++;
        }
        return result;
    }

    public void setListOfInactiveLanguages(String listOfinActiveLang) {
        nativeSetListOfInactiveLanguages(listOfinActiveLang);
    }

    public boolean getParamAsBool(String paramName) {
        String value = nativeGetJNIProperty(paramName);
        return Boolean.parseBoolean(value);
    }

    public int getParamAsInt(String paramName) {
        String value = nativeGetJNIProperty(paramName);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public void notifyNewInputSession() {
        nativeNotifyNewInputSession();
    }

    public void setReturnKeyLabel(String returnKeyLabel) {
        nativeSetReturnKeyLabel(returnKeyLabel);
    }

    public void setReturnKeyType(int returnKeyType) {
        nativeSetReturnKeyType(returnKeyType);
    }

    public String getVersionString() {
        return this.version;
    }

    public void refreshKeyboard() {
        nativeRefreshKeyboard();
    }

    public void drawKeyboard(Rect rect) {
        nativeDrawKeyboard(rect.left, rect.top, rect.right, rect.bottom);
    }

    public void checkLicense() {
        nativeCheckLicense();
    }

    public boolean isRunningTrialBuild() {
        return Boolean.parseBoolean(nativeGetJNIProperty(PARAM_IS_TRIAL_BUILD));
    }

    public void setDebugShowKeyBoundaries(boolean yesNo) {
        ConfigSetting.DEBUG_DRAW_BOUNDING_RECT = yesNo;
        nativeSetDebugShowKeyBoundaries(yesNo);
    }

    public String getActiveDisplayFile(String baseName) {
        return nativeGetActiveDisplayFile(baseName);
    }

    public byte[] getDragonSpeechKitApplicationKey() {
        return nativeGetDragonSpeechKitApplicationKey();
    }

    public void showStartupTip() {
        nativeShowStartupTip();
    }
}
