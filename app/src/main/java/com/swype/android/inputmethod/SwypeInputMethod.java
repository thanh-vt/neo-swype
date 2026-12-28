package com.swype.android.inputmethod;

import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.ResolveInfo;
import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.content.res.Configuration;
import android.database.ContentObserver;
import android.graphics.Rect;
import android.inputmethodservice.InputMethodService;
import android.media.AudioManager;
import android.media.SoundPool;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.SystemClock;
import android.os.Vibrator;
import android.preference.PreferenceManager;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.text.ClipboardManager;
import android.text.SpannableString;
import android.util.Log;
import android.view.Display;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.CompletionInfo;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.Toast;
import com.nuance.nmsp.client.util.internal.dictationresult.parser.xml.xmlResults.XMLResultsHandler;
import com.swype.android.compat.TouchableRegionSetter;
import com.swype.android.connect.ConnectManager;
import com.swype.android.jni.SwypeCore;
import com.swype.android.oem.OemAction;
import com.swype.android.oem.OemActionFactory;
import com.swype.android.settings.HelpActivity;
import com.swype.android.settings.LanguageChoiceList;
import com.swype.android.settings.SwypeInputMethodSettingsLanguages;
import com.swype.android.settings.SwypeSettings;
import com.swype.android.settings.TipDialog;
import com.swype.android.voice.VoiceManager;
import com.swype.android.widget.ChoiceWindow;
import com.swype.android.widget.HorizontalChoiceView;
import com.swype.android.widget.HorizontalChoiceViewContainer;
import com.swype.android.widget.HorizontalViewClickListener;
import com.swype.android.widget.InputWindow;
import com.swype.android.widget.KeyboardBitmapManager;
import com.swype.android.widget.NavigationBar;
import com.swype.android.widget.ViewSize;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Locale;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class SwypeInputMethod extends InputMethodService implements SwypeCore.AppInterfaceCallback, SwypeCore.InputWindowCallback, SwypeCore.ChoiceWindowCallback, SwypeCore.PropertiesDialogCallback, SwypeCore.HelpDialogCallback, SwypeCore.IMEConversionCallback, HorizontalViewClickListener {
    private static final int APP_DOUBLE_TAP_MAX_TIME = 667;
    private static final int APP_DOUBLE_TAP_MIN_TIME = 2;
    private static final int DOUBLE_TAP_DELAY_MSEC = 250;
    private static final String DRAGONGO_ACTIVITY = "com.nuance.dragon";
    public static final int EDITOR_PROP_COUNT = 14;
    public static final int EDITOR_PROP_HAS_AUTOCOMPLETE = 9;
    public static final int EDITOR_PROP_IS_EMAIL = 3;
    public static final int EDITOR_PROP_IS_FILTERED = 11;
    public static final int EDITOR_PROP_IS_MESSAGING = 4;
    public static final int EDITOR_PROP_IS_MSG_BODY = 5;
    public static final int EDITOR_PROP_IS_MULTILINE = 7;
    public static final int EDITOR_PROP_IS_NUMERIC = 1;
    public static final int EDITOR_PROP_IS_PASSWORD = 0;
    public static final int EDITOR_PROP_IS_PERSONNAME = 6;
    public static final int EDITOR_PROP_IS_PHONE = 13;
    public static final int EDITOR_PROP_IS_TYPE_NULL = 10;
    public static final int EDITOR_PROP_IS_URL = 2;
    public static final int EDITOR_PROP_NO_MICROPHONE = 8;
    public static final int EDITOR_PROP_NO_SUGGESTIONS = 12;
    private static final String FACEBOOK_ACTIVITY = "com.facebook.katana.ShareLinkActivity";
    private static final int HWCL_AUTO_HIDE_DELAY = 1000;
    public static final byte IME_ENGINE_CHINESECN = 1;
    public static final byte IME_ENGINE_CHINESETW = 2;
    public static final byte IME_ENGINE_JAPANESE = 3;
    public static final byte IME_ENGINE_NONE = 0;
    private static final String IME_OPTION_NO_MICROPHONE = "nm";
    public static final String IMM_PRIV_COMMAND_DOUBLETAP = "com.swype.android.inputmethod/cmd_doubletap";
    public static final String IMM_PRIV_COMMAND_RELAUNCH_SWYPE = "com.swype.android.inputmethod/relaunch";
    public static final String IMM_PRIV_COMMAND_SHOW_KEY_BOUNDARIES = "com.swype.android.inputmethod.debug/show_key_bounds";
    public static final String IMM_PRIV_COMMAND_TAP = "com.swype.android.inputmethod/cmd_tap";
    public static final String INTENT_KEY_FIRST_TIME_USE = "INTENT_KEY_FIRST_TIME_USE";
    private static final int KEYTAP_BACKSP = 2;
    private static final String KEYTAP_BACKSP_NAME = "BackspSound.ogg";
    private static final int KEYTAP_NORMAL = 1;
    private static final String KEYTAP_NORMAL_NAME = "KeyPressSound.ogg";
    private static final int KEYTAP_SPACE = 3;
    private static final String KEYTAP_SPACE_NAME = "SpaceSound.ogg";
    public static final int MESSAGE_BROADCAST_CURRENT_LANGUAGE = 21;
    public static final int MESSAGE_CHECK_LICENSE_AGAIN = 17;
    public static final int MESSAGE_HELP_IS_CLOSING = 35;
    private static final int MESSAGE_HIDE_CHOICE = 4;
    private static final int MESSAGE_HIDE_HWCL = 32;
    public static final int MESSAGE_KEYBOARD_MOVED = 31;
    private static final int MESSAGE_KEY_EVENT = 34;
    protected static final int MESSAGE_LAST = 37;
    private static final int MESSAGE_ON_SELECT_TEXT_REGION = 8;
    public static final int MESSAGE_ON_VOICE_DICTATION_RESULTS = 20;
    private static final int MESSAGE_PERFORM_DOUBLE_TAP = 27;
    private static final int MESSAGE_PERFORM_TAP = 26;
    private static final int MESSAGE_PLAY_BEEP = 12;
    private static final int MESSAGE_PLAY_KEY_TAP_SOUND = 14;
    public static final int MESSAGE_REGISTER_AIRPLANE_LISTENER = 33;
    public static final int MESSAGE_REQUEST_HIDE_SELF = 16;
    public static final int MESSAGE_REQUEST_SHOW_SELF = 15;
    public static final int MESSAGE_REQUEST_VOICE_DICTATION = 24;
    public static final int MESSAGE_RESUME_DRAWING = 30;
    private static final int MESSAGE_SECONDARY_INIT = 19;
    private static final int MESSAGE_SEND_CONTROL_CHAR = 9;
    private static final int MESSAGE_SEND_INPUT_CHAR = 0;
    private static final int MESSAGE_SEND_INPUT_STR = 1;
    private static final int MESSAGE_SEND_INPUT_VKC = 2;
    private static final int MESSAGE_SET_NAV_BAR_VISIBILITY = 36;
    private static final int MESSAGE_SHOW_CANDIDATES = 25;
    private static final int MESSAGE_SHOW_CHOICE = 3;
    public static final int MESSAGE_SHOW_EULA = 37;
    private static final int MESSAGE_SHOW_HELP_DIALOG_CONTEXT = 7;
    public static final int MESSAGE_SHOW_HELP_DIALOG_FULL_WITH_TEXT = 6;
    private static final int MESSAGE_SHOW_LANGUAGE_LIST = 13;
    public static final int MESSAGE_SHOW_LANG_SETTINGS_PROP_DIALOG = 28;
    private static final int MESSAGE_SHOW_MESSAGE = 11;
    private static final int MESSAGE_SHOW_PROP_DIALOG = 5;
    public static final int MESSAGE_SHOW_TIP = 22;
    private static final int MESSAGE_SHOW_USER_QUERY = 10;
    private static final int MESSAGE_SPELLING_TEXT_EDIT_TAP = 29;
    public static final int MESSAGE_UPDATE_ACTIVE_DISPLAY = 23;
    private static final int MESSAGE_UPDATE_CANDIDATES = 18;
    private static final boolean PERFORM_INPUT_SYNCHRONOUSLY = true;
    private static final String SMILEY_ICON = ":-)";
    private static final String SPECIAL_APP_HANDLING_ANDROID_BROWSER = "com.android.browser";
    private static final String SPECIAL_APP_HANDLING_ANDROID_CONTACTS = "com.android.contacts";
    private static final String SPECIAL_APP_HANDLING_ANDROID_LAUNCHER = "com.android.launcher";
    private static final String SPECIAL_APP_HANDLING_ANDROID_LOCK_SCREEN = "android";
    private static final String SPECIAL_APP_HANDLING_ANDROID_MMS = "com.android.mms";
    private static final String SPECIAL_APP_HANDLING_ANDROID_QUICKSEARCH = "com.google.android.googlequicksearchbox";
    private static final String SPECIAL_APP_HANDLING_ANDROID_UNLOCK = "android";
    private static final String SPECIAL_APP_HANDLING_GTALK = "com.google.android.talk";
    private static final String SPECIAL_APP_HANDLING_HTC_EMAIL = "com.htc.android.mail";
    private static final String SPECIAL_APP_HANDLING_HTC_NOTES = "com.htc.notes";
    private static final String SPECIAL_APP_HANDLING_INFRAWARE_DOCMASTER = "com.infraware.docmaster";
    private static final String SPECIAL_APP_HANDLING_INFRAWARE_POLARIS_OFFICE = "com.infraware.polarisoffice";
    private static final String SPECIAL_APP_HANDLING_INFRAWARE_POLARIS_OFFICE_TABLET = "com.infraware.PolarisOfficeForTablet";
    private static final String SPECIAL_APP_HANDLING_MOTO_BLUR_CONTACTS = "com.motorola.blur.contacts";
    private static final String SPECIAL_APP_HANDLING_MOTO_BLUR_CONVERSATIONS = "com.motorola.blur.conversations";
    private static final String SPECIAL_APP_HANDLING_MOTO_BLUR_HOME = "com.motorola.blur.home";
    private static final String SPECIAL_APP_HANDLING_MOTO_BLUR_HOME_MESSAGING = "com.motorola.blur.home.message";
    private static final String SPECIAL_APP_HANDLING_MUSIC = "com.sec.android.app.music";
    private static final String SPECIAL_APP_HANDLING_MY_ATT = "com.att.myWireless";
    private static final String SPECIAL_APP_HANDLING_NAVIGATION = "com.google.android.apps.maps";
    private static final String SPECIAL_APP_HANDLING_OMS_MMS = "oms.mms";
    private static final String SPECIAL_APP_HANDLING_QO_OEME = "com.qo.android.oeme";
    private static final String SPECIAL_APP_HANDLING_QUICKOFFICE = "com.qo.android";
    private static final String SPECIAL_APP_HANDLING_SAMSUNG_DIODICT = "com.diotek.diodict3.phone.samsung.jpn";
    private static final String SPECIAL_APP_HANDLING_URMUSIC = "com.pv.android.rogers.urmusic";
    private static final String SPECIAL_APP_HANDLING_VCAST_VIDEO = "com.pv.android.verizon.avod";
    public static final byte SPELLIGN_TEXT_STATE_HAS_ALTERNATIVES = 1;
    public static final byte SPELLING_EDIT_APPEND_CHAR = 1;
    public static final byte SPELLING_EDIT_DELETE = 0;
    public static final byte SPELLING_TEXT_STATE_CONVERTED = 2;
    public static final byte SPELLING_TEXT_STATE_NO_CHOICE = 0;
    public static final String SWYPE_PREF_KEY_LAST_LOCALE = "LastLocale";
    private static final String TWITTER_ACTIVITY = "com.twitter.android.PostActivity";
    private static final int WAIT_TIME_AFTER_DOUBLE_TAP = 150;
    private static final int WAIT_TIME_AFTER_ON_SHOW_INPUT_REQUESTED = 30;
    private static final int WAIT_TIME_AFTER_ROTATION_STARTINPUT_OR_SELECTALL = 1000;
    private static boolean isSelected;
    private SwypeDialog activeDialog;
    private BroadcastReceiver airplaneModeListener;
    private int applicationId;
    private AudioManager audioManager;
    BlackListManager blackListManager;
    private HorizontalChoiceViewContainer candidatesView;
    private PopupWindow choicePopupWindow;
    private ChoiceWindow choiceView;
    private Rect choiceViewRect;
    private CompletionInfo[] completionInfo;
    private boolean configKeyboardIsMovable;
    private SwypeCore core;
    private ScreenDefinition currentScreenDef;
    private int cursorPosition;
    private int fieldID;
    private ContentObserver hapticSettingListener;
    private boolean hasWings;
    private boolean hasWingsDyn;
    private InputWindow inputView;
    private boolean isHWCLAutoHideEnabled;
    private boolean isHWCLOff;
    private boolean isHelpShowing;
    private boolean isInEnglishInputMode;
    private boolean isShown;
    private LinearLayout keyboardLayout;
    private int keypressVolumeAdjustment;
    private int landscape_popup_adjustment;
    private int landscape_popup_adjustment_no_fullscreen;
    private Configuration mCurrConfig;
    private MessageHandler mHandler;
    private long mNextAllowed;
    private SoundPool mSoundPool;
    private int[] mSoundPoolIds;
    private long mTimeStampLastCallOnTap;
    private Vibrator mVibrator;
    private Toast m_toast;
    private NavigationBar navBar;
    private OemAction oemAction;
    private int pendingDeleteLength;
    private PhoneStateChangeListener phoneState;
    private int portrait_popup_adjustment;
    private BroadcastReceiver screenStateListener;
    public VoiceManager speechRecognizer;
    private byte[] spellingStringStates;
    private String[] spellingStrings;
    private SwypeApplication swypeApp;
    private long timeStampStartInput;
    private ContentObserver touchtoneSettingListener;
    private long tsLastTapOnExtractedText;
    private String whichApp;
    private volatile BitSet propertyBitSet = new BitSet(14);
    private long tsLastDoubleTap = 0;
    private boolean isChangingOrientation = false;
    private String[] mKeyPressSoundFileName = new String[4];
    private int hapticDuration = 40;
    private int audioManagerStream = 3;
    private boolean showingChoice = false;
    private int callState = 0;
    private boolean hasCandidates = false;
    private boolean keyboardResizing = false;
    private final Object hwclSync = new Object();
    private boolean mDebounceOnStart = false;
    private long mlastSwitchInputField = 0;
    private List<String> hideKeyboardPackages = new ArrayList();
    private int navBarVisibility = 8;
    private int oldCandidateEnd = -1;
    private int oldCandidateStart = -1;
    private byte mImeEngineType = 0;
    private List<CharSequence> conversionCandidates = new Vector();
    private List<Integer> candidateProperties = new Vector();
    private LanguageIMEActivation mLanguageIMEActivator = new LanguageIMEActivation();
    private SpellingTextManager mSpellingTextManager = new SpellingTextManager();

    private static class PhoneStateChangeListener extends PhoneStateListener {
        private final WeakReference<SwypeInputMethod> imeRef;

        public PhoneStateChangeListener(SwypeInputMethod ime) {
            this.imeRef = new WeakReference<>(ime);
        }

        @Override // android.telephony.PhoneStateListener
        public void onCallStateChanged(int state, String number) {
            SwypeInputMethod ime = this.imeRef.get();
            if (ime != null) {
                ime.onCallStateChanged(state, number);
            }
        }
    }

    protected void onCallStateChanged(int state, String number) {
        this.callState = state;
        if (state == 2 || state == 1) {
            dismissActiveDialog();
        }
    }

    private static class MessageHandler extends Handler {
        static final /* synthetic */ boolean $assertionsDisabled;
        private final WeakReference<SwypeInputMethod> imeRef;

        static {
            $assertionsDisabled = !SwypeInputMethod.class.desiredAssertionStatus();
        }

        public MessageHandler(SwypeInputMethod ime) {
            this.imeRef = new WeakReference<>(ime);
        }

        public void stop() {
            this.imeRef.clear();
            for (int what = 0; what <= 37; what++) {
                removeMessages(what);
            }
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            if (!$assertionsDisabled && msg.what > 37) {
                throw new AssertionError();
            }
            SwypeInputMethod ime = this.imeRef.get();
            if (ime != null) {
                ime.handleMessage(this, msg);
            }
        }
    }

    protected void handleMessage(Handler handler, Message msg) {
        switch (msg.what) {
            case 0:
                char ch = (char) ((int[]) msg.obj)[0];
                sendSingleChar(ch);
                break;
            case 1:
                sendInputStr((String) msg.obj);
                break;
            case 2:
                int[] params = (int[]) msg.obj;
                int vkc = params[0];
                boolean shiftstate = params[1] == 1;
                boolean ctrlstate = params[2] == 1;
                boolean shiftmode = params[3] == 1;
                boolean ctrlmode = params[4] == 1;
                int sendUpDown = params[5];
                sendInputVKC(vkc, shiftstate, ctrlstate, shiftmode, ctrlmode, sendUpDown);
                break;
            case 3:
                if (isKeyboardViewActive()) {
                    showChoiceWindow(msg.arg1);
                }
                break;
            case 4:
                hideChoiceWindow();
                break;
            case 5:
                this.conversionCandidates.clear();
                requestHideSelf(0);
                Intent intent = new Intent(this, (Class<?>) SwypeSettings.class);
                intent.putExtra(SwypeSettings.INTENT_KEY_IS_LAUNCHED_BY_IME, true);
                intent.setFlags(335544320);
                startActivity(intent);
                break;
            case 6:
                launchFullHelp();
                break;
            case 7:
                if (this.inputView == null || this.inputView.getWindowToken() == null) {
                    handler.sendMessageDelayed(Message.obtain(msg), 250L);
                } else {
                    setCandidatesViewShown(false);
                    this.conversionCandidates.clear();
                    showTipDialog((String) msg.obj);
                }
                break;
            case 8:
                int[] param = (int[]) msg.obj;
                int start = param[0];
                int length = param[1];
                InputConnection ic = getCurrentInputConnection();
                if (ic != null && start >= 0 && start + length >= 0) {
                    ic.setSelection(start, start + length);
                    break;
                }
                break;
            case 9:
                handleControlChar(((Integer) msg.obj).intValue());
                break;
            case 10:
                showUserQuery((String[]) msg.obj);
                break;
            case 11:
                String[] content = (String[]) msg.obj;
                if (this.inputView == null || this.inputView.getWindowToken() == null) {
                    handler.sendMessageDelayed(Message.obtain(msg), 250L);
                } else {
                    doShowMessage(content[0], content[1]);
                }
                break;
            case 12:
                doPlayBeep();
                break;
            case 13:
                SwypeDialog dialog = new LanguageChoiceList();
                dialog.createDialog(this.swypeApp);
                showDialog(dialog);
                break;
            case 14:
                if (isKeyboardViewActive()) {
                    doPlayKeyTapSound(((Integer) msg.obj).intValue());
                }
                break;
            case 15:
                showSelf();
                break;
            case 16:
                requestHideSelf(0);
                break;
            case 17:
                if (this.core != null) {
                    this.core.checkLicense();
                }
                break;
            case 18:
                if (isKeyboardViewActive()) {
                    updateLanguageIMEConversionArea();
                }
                break;
            case 19:
                secondaryInit();
                break;
            case 20:
                updateInputViewShown();
                InputConnection ic2 = getCurrentInputConnection();
                if (ic2 != null) {
                    CharSequence textBeforeCursor = ic2.getTextBeforeCursor(1, 0);
                    if (textBeforeCursor != null && textBeforeCursor.length() > 0 && !Character.isWhitespace(textBeforeCursor.charAt(0))) {
                        sendInputStr(XMLResultsHandler.SEP_SPACE);
                    }
                    String results = (String) msg.obj;
                    sendInputStr(results);
                }
                break;
            case 21:
                if (this.oemAction != null) {
                    this.oemAction.onChangeInputLanguage((String) msg.obj);
                }
                break;
            case 22:
                if (isInputViewShown()) {
                    String[] param2 = (String[]) msg.obj;
                    int duration = Integer.parseInt(param2[1]);
                    doShowTipNotify(param2[0], duration);
                } else {
                    handler.sendMessageDelayed(Message.obtain(msg), 250L);
                }
                break;
            case 23:
                int display_number = ((Integer) msg.obj).intValue();
                if (display_number != this.currentScreenDef.getDisplayNumber()) {
                    this.keyboardResizing = true;
                    this.currentScreenDef.setDisplayNumber(display_number);
                    haltDrawing(true);
                    this.candidatesView.setVisibility(4);
                    int width = -1;
                    if (Build.VERSION.SDK_INT >= 14) {
                        WindowManager wm = (WindowManager) getSystemService("window");
                        Display display = wm.getDefaultDisplay();
                        width = display.getWidth();
                        if (this.inputView != null) {
                            this.hasWings = this.inputView.hasMovableWings();
                            this.hasWingsDyn = this.inputView.hasMovableWingsDyn();
                        }
                        if (!this.hasWings && !this.hasWingsDyn) {
                            width = -1;
                        }
                    }
                    this.core.setActiveDisplay(display_number, width);
                }
                break;
            case 24:
                launchVoiceDictation();
                break;
            case 25:
                if (this.candidatesView != null) {
                    boolean isLocked = this.candidatesView.getChoiceView().isLocked();
                    if (!isLocked) {
                        handler.removeMessages(18);
                        handler.sendEmptyMessage(18);
                    } else {
                        setCandidatesViewShown(false);
                        this.candidatesView.setVisibility(getCandidatesHiddenVisibility());
                    }
                }
                break;
            case 26:
                performSingleTap();
                break;
            case 27:
                performDoubleTap();
                break;
            case 28:
                requestHideSelf(0);
                Intent intent2 = new Intent(this, (Class<?>) SwypeInputMethodSettingsLanguages.class);
                intent2.setFlags(268435456);
                startActivity(intent2);
                break;
            case 29:
                int selectedComposingIndex = this.mSpellingTextManager.getTappedSegmentIndex();
                if (selectedComposingIndex >= 0) {
                    this.cursorPosition = -1;
                    this.mSpellingTextManager.clearTappedSegmentIndex();
                    this.core.onConversionSpellingEditTap(selectedComposingIndex);
                }
                break;
            case 30:
                if (this.configKeyboardIsMovable) {
                    this.inputView.setDisplayWingTransparent(this.blackListManager.allowTransparentWings(currentApp()));
                    this.inputView.createNewCanvas();
                }
                resizeInputView();
                break;
            case 31:
                this.candidatesView.setVisibility(getCandidatesHiddenVisibility());
                resizeCandidateView();
                if (this.hasCandidates) {
                    this.candidatesView.setVisibility(0);
                }
                break;
            case 32:
                if (!editorShowsCompletions() || this.completionInfo == null) {
                    setCandidatesViewShown(false);
                }
                break;
            case 33:
                unRegisterAirplaneMode();
                IntentFilter filter = new IntentFilter("android.intent.action.AIRPLANE_MODE");
                this.airplaneModeListener = new BroadcastReceiver() { // from class: com.swype.android.inputmethod.SwypeInputMethod.1
                    @Override // android.content.BroadcastReceiver
                    public void onReceive(Context context, Intent intent3) {
                        if (!SwypeInputMethod.this.swypeApp.isInAirplaneMode()) {
                            SwypeInputMethod.this.unRegisterAirplaneMode();
                            SwypeInputMethod.this.core.checkLicense();
                        }
                    }
                };
                registerReceiver(this.airplaneModeListener, filter);
                break;
            case 34:
                if (this.inputView != null && isKeyboardViewActive()) {
                    int[] msgObj = (int[]) msg.obj;
                    this.inputView.onKeyFromCore(msgObj[0], msgObj[1], msgObj[2], msgObj[3], msgObj[4], msgObj[5]);
                    break;
                }
                break;
            case 35:
                this.isHelpShowing = false;
                break;
            case 36:
                this.navBarVisibility = msg.arg1;
                if (this.navBar != null) {
                    this.navBar.setVisibility(this.navBarVisibility);
                }
                break;
            case 37:
                if (this.core.getSettingBool(29, false)) {
                    checkEulaAcceptedShowDialog();
                }
                break;
        }
    }

    public void haltDrawing(boolean isDrawingHalted) {
        this.inputView.haltDrawing(isDrawingHalted);
    }

    @Override // android.inputmethodservice.InputMethodService, android.app.Service
    public void onCreate() {
        int additionalPortraitAdjustment;
        super.onCreate();
        this.currentScreenDef = ScreenDefinition.getCurrentScreenDefinition(this, 0);
        this.mHandler = new MessageHandler(this);
        this.swypeApp = (SwypeApplication) getApplication();
        this.swypeApp.setHandler(this.mHandler);
        this.core = this.swypeApp.getSwypeCore();
        this.core.registerAppInterface(this);
        this.core.registerPropertiesDialog(this);
        this.core.registerHelpDialog(this);
        this.core.registerInputWindow(this);
        this.core.registerIMEConversionCallback(this);
        this.core.onCreate(this.currentScreenDef.getOrientation(), this.currentScreenDef.getType().getName());
        configureFontFakeBoldOption();
        this.swypeApp.onInputMethodCreate(this);
        this.configKeyboardIsMovable = this.core.getSettingBool(86);
        this.currentScreenDef.setDisplayNumber(this.core.getActiveDisplayNum());
        createChoiceWindow();
        isSelected = true;
        this.isHelpShowing = false;
        this.oemAction = OemActionFactory.create(this.core.getSetting(108), this);
        ConfigSetting.MULTI_TOUCH_SUPPORT = this.core.getSettingBool(87);
        String voiceProvider = this.core.getSetting(60);
        if (voiceProvider.equals("vlingo")) {
            ConfigSetting.VOICE_DICTATION_PROVIDER = 1;
        } else if (voiceProvider.equals("google")) {
            ConfigSetting.VOICE_DICTATION_PROVIDER = 2;
        } else {
            ConfigSetting.VOICE_DICTATION_PROVIDER = 0;
        }
        this.speechRecognizer = VoiceManager.createVoiceManager(this);
        this.mHandler.sendMessageDelayed(this.mHandler.obtainMessage(19), 1500L);
        this.landscape_popup_adjustment = getResources().getDimensionPixelSize(R.dimen.landscape_popup_adjustment);
        try {
            additionalPortraitAdjustment = Integer.parseInt(this.core.getSetting(101, "0"));
        } catch (NumberFormatException e) {
            additionalPortraitAdjustment = 0;
        }
        this.portrait_popup_adjustment = getResources().getInteger(R.integer.portrait_popup_adjustment) + additionalPortraitAdjustment;
        this.landscape_popup_adjustment_no_fullscreen = getResources().getInteger(R.integer.landscape_popup_adjustment_no_fullscreen);
        this.mCurrConfig = new Configuration(getResources().getConfiguration());
        this.blackListManager = new BlackListManager(this.swypeApp);
        if (this.core.getSettingBool(76)) {
            this.core.setHardwareKeyboard(false);
        } else {
            this.core.setHardwareKeyboard(this.mCurrConfig.hardKeyboardHidden == 1);
        }
        Log.i(ConfigSetting.LOGTAG, "Swype initialized.");
        String[] hidePackages = this.core.getSetting(104, ConnectManager.EMPTY).split(XMLResultsHandler.SEP_COMMA);
        for (String hidePackage : hidePackages) {
            if (hidePackage.length() > 0) {
                this.hideKeyboardPackages.add(hidePackage);
            }
        }
    }

    @Override // android.inputmethodservice.InputMethodService, android.inputmethodservice.AbstractInputMethodService, android.app.Service, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration newConfig) {
        if (this.mCurrConfig.hardKeyboardHidden == 2 && newConfig.hardKeyboardHidden == 1) {
            boolean isVZW = this.core.getSettingBool(95);
            String msgLang = this.core.getMessageLanguage();
            if (isVZW && !msgLang.startsWith("Chinese") && !msgLang.startsWith("English") && !msgLang.startsWith("Spanish")) {
                if (Locale.getDefault().getLanguage().startsWith("es")) {
                    doShowTipNotify("El idioma de introduccion se cambiara a ingles cuando abra el teclado QWERTY.", 3);
                } else {
                    doShowTipNotify("Input language will change to English when hardware QWERTY keyboard is opened.", 3);
                }
            }
            setCandidatesViewShown(false);
            requestHideSelf(0);
        }
        if (!this.mCurrConfig.equals(newConfig)) {
            if (!this.core.getSettingBool(76)) {
                this.core.setHardwareKeyboard(newConfig.hardKeyboardHidden == 1);
            } else {
                InputConnection ic = getCurrentInputConnection();
                if (ic != null) {
                    ic.finishComposingText();
                }
            }
            this.mCurrConfig.updateFrom(newConfig);
            super.onConfigurationChanged(newConfig);
        }
    }

    @Override // android.inputmethodservice.InputMethodService
    public void onComputeInsets(InputMethodService.Insets outInsets) {
        super.onComputeInsets(outInsets);
        if (!isFullscreenMode()) {
            if (this.configKeyboardIsMovable) {
                ViewSize keyboardSize = getScaledKeyboardSize();
                if (this.inputView != null && keyboardSize != null) {
                    if (keyboardSize.getWidth() == this.inputView.getWidth() || !this.blackListManager.doUseInsets(currentApp()) || (this.speechRecognizer != null && this.speechRecognizer.isViewShowing())) {
                        if (this.candidatesView != null) {
                            outInsets.visibleTopInsets = this.candidatesView.getHeight();
                            outInsets.touchableInsets = 1;
                            if (this.candidatesView.getVisibility() == 0) {
                                outInsets.contentTopInsets = 0;
                                return;
                            }
                            return;
                        }
                        outInsets.visibleTopInsets = outInsets.contentTopInsets;
                        return;
                    }
                    int[] inputViewLocation = new int[2];
                    this.inputView.getLocationInWindow(inputViewLocation);
                    Rect rect = new Rect(this.inputView.getKeyboardOffsetX() - this.inputView.getWingWidth(), inputViewLocation[1], keyboardSize.getWidth() + this.inputView.getKeyboardOffsetX() + this.inputView.getWingWidth(), keyboardSize.getHeight() + inputViewLocation[1]);
                    if (this.candidatesView != null && this.candidatesView.getVisibility() == 0) {
                        int[] candidatesViewLocation = new int[2];
                        this.candidatesView.getLocationInWindow(candidatesViewLocation);
                        rect.top = candidatesViewLocation[1];
                    }
                    TouchableRegionSetter.setTouchableRegion(outInsets, rect);
                    int i = rect.bottom;
                    outInsets.contentTopInsets = i;
                    outInsets.visibleTopInsets = i;
                    return;
                }
                return;
            }
            if (this.candidatesView != null) {
                outInsets.visibleTopInsets = this.candidatesView.getHeight();
                outInsets.touchableInsets = 1;
                if (this.candidatesView.getVisibility() == 0) {
                    outInsets.contentTopInsets = 0;
                    return;
                }
                return;
            }
            outInsets.visibleTopInsets = outInsets.contentTopInsets;
        }
    }

    private Rect computeTouchableRect() {
        ViewSize keyboardSize = getScaledKeyboardSize();
        int[] inputViewLocation = new int[2];
        Rect rect = new Rect();
        if (this.inputView != null && keyboardSize != null) {
            this.inputView.getLocationInWindow(inputViewLocation);
            rect = new Rect(this.inputView.getKeyboardOffsetX() - this.inputView.getWingWidth(), inputViewLocation[1], keyboardSize.getWidth() + this.inputView.getKeyboardOffsetX() + this.inputView.getWingWidth(), keyboardSize.getHeight() + inputViewLocation[1]);
            if (this.candidatesView != null && this.candidatesView.getVisibility() == 0) {
                int[] candidatesViewLocation = new int[2];
                this.candidatesView.getLocationInWindow(candidatesViewLocation);
                rect.top = candidatesViewLocation[1];
            }
        }
        return rect;
    }

    private void secondaryInit() {
        if (isSelected) {
            this.swypeApp.updateSilentMode();
            if (this.touchtoneSettingListener == null) {
                this.touchtoneSettingListener = this.swypeApp.registerTouchToneSettingsObserver(this.mHandler);
            }
            this.hapticDuration = this.core.getSettingInt(98);
            this.swypeApp.updateHapticSetting();
            if (this.hapticSettingListener == null) {
                this.hapticSettingListener = this.swypeApp.registerHapticSettingsObserver(this.mHandler);
            }
            IntentFilter filter = new IntentFilter("android.intent.action.SCREEN_ON");
            filter.addAction("android.intent.action.SCREEN_OFF");
            filter.addAction("android.intent.action.CLOSE_SYSTEM_DIALOGS");
            filter.addAction("android.intent.action.ACTION_SHUTDOWN");
            this.screenStateListener = new BroadcastReceiver() { // from class: com.swype.android.inputmethod.SwypeInputMethod.2
                @Override // android.content.BroadcastReceiver
                public void onReceive(Context context, Intent intent) {
                    if (intent.getAction().equals("android.intent.action.SCREEN_OFF")) {
                        InputConnection ic = SwypeInputMethod.this.getCurrentInputConnection();
                        if (ic != null) {
                            ic.finishComposingText();
                        }
                        SwypeInputMethod.this.core.finishPendingConversion(false);
                        SwypeInputMethod.this.core.onHiding();
                        return;
                    }
                    if (intent.getAction().equals("android.intent.action.SCREEN_ON")) {
                        if (SwypeInputMethod.this.activeDialog != null && SwypeInputMethod.this.activeDialog.getDialog() != null && SwypeInputMethod.this.activeDialog.getDialog().isShowing() && SwypeInputMethod.this.activeDialog.getDismissOnSleep()) {
                            SwypeInputMethod.this.dismissActiveDialog();
                        }
                        SwypeInputMethod.this.core.onShowing();
                        return;
                    }
                    if (intent.getAction().equals("android.intent.action.CLOSE_SYSTEM_DIALOGS")) {
                        SwypeInputMethod.this.closeStaleDialogs();
                    } else if (intent.getAction().equals("android.intent.action.ACTION_SHUTDOWN")) {
                        SwypeInputMethod.this.closeStaleDialogs();
                        SwypeInputMethod.this.hideChoiceWindow();
                        SwypeInputMethod.this.requestHideSelf(0);
                    }
                }
            };
            registerReceiver(this.screenStateListener, filter);
            try {
                TelephonyManager telephony = getTelephonyManager();
                this.callState = telephony.getCallState();
                this.phoneState = new PhoneStateChangeListener(this);
                telephony.listen(this.phoneState, 32);
            } catch (Throwable t) {
                // Android 12+ requires READ_PHONE_STATE at runtime for call-state access.
                Log.w(ConfigSetting.LOGTAG, "Call state listener unavailable", t);
                this.callState = 0;
                this.phoneState = null;
            }
            this.isHWCLOff = !this.core.getSettingBool(42, true);
            this.isHWCLAutoHideEnabled = this.core.getSettingBool(81, false);
            Log.i(ConfigSetting.LOGTAG, "HWCL init: isHWCLOff=" + this.isHWCLOff + " autoHide=" + this.isHWCLAutoHideEnabled);
            this.swypeApp.getTaskRunner().registerTask(this, new PhonebookProcessor());
        }
    }

    private TelephonyManager getTelephonyManager() {
        return (TelephonyManager) getApplicationContext().getSystemService("phone");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void closeStaleDialogs() {
        dismissActiveDialog();
        this.core.finishPendingConversion(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unRegisterAirplaneMode() {
        if (this.airplaneModeListener != null) {
            unregisterReceiver(this.airplaneModeListener);
            this.airplaneModeListener = null;
        }
    }

    @Override // android.inputmethodservice.InputMethodService, android.inputmethodservice.AbstractInputMethodService, android.app.Service
    public void onDestroy() {
        Log.i(ConfigSetting.LOGTAG, "SwypeInputMethod.onDestroy() called");
        isSelected = false;
        this.mHandler.stop();
        dismissActiveDialog();
        this.speechRecognizer = null;
        this.core.onDestroy();
        if (this.mSoundPool != null && this.mSoundPoolIds != null) {
            for (int i = 0; i < this.mSoundPoolIds.length; i++) {
                if (this.mSoundPoolIds[i] != -1) {
                    this.mSoundPool.unload(this.mSoundPoolIds[i]);
                }
            }
            this.mSoundPool.release();
            this.mSoundPool = null;
            this.mSoundPoolIds = null;
        }
        if (this.oemAction != null) {
            this.oemAction.onCleanup();
        }
        if (this.screenStateListener != null) {
            unregisterReceiver(this.screenStateListener);
            this.screenStateListener = null;
        }
        unRegisterAirplaneMode();
        if (this.touchtoneSettingListener != null) {
            this.swypeApp.unregisterSettingsObserver(this.touchtoneSettingListener);
            this.touchtoneSettingListener = null;
        }
        if (this.hapticSettingListener != null) {
            this.swypeApp.unregisterSettingsObserver(this.hapticSettingListener);
            this.hapticSettingListener = null;
        }
        if (this.phoneState != null) {
            try {
                getTelephonyManager().listen(this.phoneState, 0);
            } catch (Throwable t) {
            }
            this.phoneState = null;
        }
        if (this.speechRecognizer != null) {
            this.speechRecognizer.onDestroy();
        }
        this.swypeApp.onInputMethodDestroy();
        super.onDestroy();
    }

    public static boolean isSelected() {
        return isSelected;
    }

    @Override // android.inputmethodservice.InputMethodService
    public void onInitializeInterface() {
        ScreenDefinition screenDef = ScreenDefinition.getCurrentScreenDefinition(this, this.currentScreenDef.getDisplayNumber());
        if (screenDef.getType() == ScreenType.UNKNOWN) {
            showWrongScreenSizeMsg(this.currentScreenDef);
        } else if (this.currentScreenDef.getOrientation() != screenDef.getOrientation()) {
            this.mNextAllowed = Math.max(this.mNextAllowed, SystemClock.uptimeMillis() + 1000);
            KeyboardBitmapManager.clearCache();
            updateOrientation(screenDef);
        }
    }

    private void updateOrientation(ScreenDefinition screenDef) {
        if (this.activeDialog != null) {
            this.activeDialog.onOrientationChange();
        }
        this.isChangingOrientation = true;
        this.currentScreenDef = screenDef;
        configureFontFakeBoldOption();
        this.showingChoice = false;
        this.mHandler.removeMessages(3);
        setCandidatesViewShown(false);
        createChoiceWindow();
        hideCandidateView(false);
        int width = -1;
        if (Build.VERSION.SDK_INT >= 11) {
            WindowManager wm = (WindowManager) getSystemService("window");
            Display display = wm.getDefaultDisplay();
            width = display.getWidth();
            if (this.inputView != null) {
                this.hasWings = this.inputView.hasMovableWings();
                this.hasWingsDyn = this.inputView.hasMovableWingsDyn();
            }
            if (this.hasWings || this.hasWingsDyn) {
                width = -1;
            }
        }
        this.inputView = null;
        this.core.setOrientation(this.currentScreenDef.getOrientation(), width);
    }

    @Override // android.inputmethodservice.InputMethodService
    public View onCreateInputView() {
        this.core.registerInputWindow(null);
        this.keyboardLayout = (LinearLayout) getLayoutInflater().inflate(R.layout.inputview, (ViewGroup) null);
        if (this.keyboardLayout != null) {
            this.inputView = (InputWindow) this.keyboardLayout.findViewById(R.id.keyboard);
            this.inputView.inputMethodInit(this, this.core);
            this.inputView.setHapticFeedbackEnabled(true);
            this.core.registerInputWindow(this);
            this.core.registerChoiceWindow(this);
            createCandidateView();
            updateLanguageIMESpellingContents();
            this.core.refreshKeyboard();
            if (this.mSoundPool == null) {
                loadSoundEffects();
            }
            if (this.speechRecognizer != null) {
                this.speechRecognizer.onCreateView();
            }
            if (this.core.getSettingBool(22, false)) {
                initNavBar(this.keyboardLayout);
            }
        }
        return this.keyboardLayout;
    }

    private void initNavBar(LinearLayout keyboardView) {
        this.navBar = new NavigationBar(this, getBaseContext());
        this.navBar.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        keyboardView.addView(this.navBar, 0);
        this.navBar.addCommandWithImage("nav_arrow_up", VirtualKeyCode.getVkcFromKeyEventCode(19));
        this.navBar.addCommandWithImage("nav_arrow_down", VirtualKeyCode.getVkcFromKeyEventCode(20));
        this.navBar.addCommandWithImage("nav_arrow_left", VirtualKeyCode.getVkcFromKeyEventCode(21));
        this.navBar.addCommandWithImage("nav_arrow_right", VirtualKeyCode.getVkcFromKeyEventCode(22));
        this.navBar.setVisibility(this.navBarVisibility);
        this.navBar.requestLayout();
    }

    public View getInputView() {
        return this.inputView;
    }

    public View getLayoutView() {
        return this.keyboardLayout;
    }

    private void resizeInputView() {
        this.inputView.resizeCanvas();
        this.inputView.clearBuffer();
        this.inputView.reLoadWingGraphics();
        this.inputView.recalculateKeyboardOffsetX();
        haltDrawing(false);
        this.inputView.forceRedraw();
        this.keyboardResizing = false;
    }

    @Override // android.inputmethodservice.InputMethodService
    public View onCreateCandidatesView() {
        this.candidatesView = null;
        createCandidateView();
        if (!this.isHWCLOff) {
            Message msg = this.mHandler.obtainMessage(25);
            this.mHandler.sendMessage(msg);
        }
        return this.candidatesView;
    }

    @Override // android.inputmethodservice.InputMethodService
    public void setCandidatesViewShown(boolean show) {
        if (!show || (this.inputView != null && this.inputView.isShown())) {
            if (this.inputView != null && this.inputView.getKeyboardIsInMoveState()) {
                show = false;
            }
            if (show && this.candidatesView != null && this.candidatesView.getVisibility() != 0) {
                this.candidatesView.setVisibility(0);
            }
            if (!show && this.candidatesView != null) {
                this.candidatesView.setVisibility(getCandidatesHiddenVisibility());
            }
            super.setCandidatesViewShown(show);
            if (show && this.candidatesView != null) {
                android.view.ViewParent p = this.candidatesView.getParent();
                if (p instanceof View) {
                    android.view.ViewParent gp = ((View) p).getParent();
                    if (gp instanceof View && ((View) gp).getVisibility() != View.VISIBLE) {
                        ((View) gp).setVisibility(View.VISIBLE);
                    }
                }
            }
        }
    }

    private void cancelPredictionAndConversion() {
        this.core.finishPendingConversion(false);
        this.core.notifyInsertionPointUpdate();
    }

    @Override // android.inputmethodservice.InputMethodService
    public void onWindowHidden() {
        if (this.speechRecognizer != null && !this.speechRecognizer.isViewShowing()) {
            this.isShown = false;
        }
        cancelPredictionAndConversion();
        super.onWindowHidden();
        if (this.oemAction != null) {
            this.oemAction.onHiding();
        }
        if (this.candidatesView != null) {
            this.candidatesView.setListOfWords(null, null);
        }
        setCandidatesViewShown(false);
        this.core.onHiding();
        if (!this.isChangingOrientation) {
            dismissActiveDialog();
            onUpdateCandidates(null, null);
        } else {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) {
                ic.finishComposingText();
            }
        }
        this.mTimeStampLastCallOnTap = 0L;
    }

    @Override // android.inputmethodservice.InputMethodService
    public void onWindowShown() {
        this.isShown = true;
        super.onWindowShown();
        if (this.oemAction != null) {
            this.oemAction.onShowing();
        }
        if (!this.isHWCLOff) {
            Message msg = this.mHandler.obtainMessage(25);
            this.mHandler.sendMessage(msg);
        }
        updateLanguageIMESpellingContents();
        this.core.onShowing();
        this.mTimeStampLastCallOnTap = 0L;
    }

    @Override // android.inputmethodservice.InputMethodService
    public void onFinishInputView(boolean finishingInput) {
        super.onFinishInputView(finishingInput);
        if (this.choicePopupWindow != null && this.choicePopupWindow.isShowing()) {
            this.choicePopupWindow.dismiss();
        }
        cancelPredictionAndConversion();
    }

    @Override // android.inputmethodservice.InputMethodService
    public void onAppPrivateCommand(String action, Bundle data) {
        if (!this.core.getSettingBool(74) && !this.swypeApp.recentLanguageChange()) {
            if (action.equals(IMM_PRIV_COMMAND_DOUBLETAP)) {
                if (getCurrentInputStarted() && this.cursorPosition >= 0) {
                    performSingleTap();
                    performDoubleTap();
                }
            } else if (action.equals(IMM_PRIV_COMMAND_TAP) && getCurrentInputStarted() && this.cursorPosition >= 0) {
                performSingleTap();
            }
        }
        if (action.equals(IMM_PRIV_COMMAND_SHOW_KEY_BOUNDARIES)) {
            this.core.setDebugShowKeyBoundaries(data.getBoolean(IMM_PRIV_COMMAND_SHOW_KEY_BOUNDARIES, false));
        }
    }

    @Override // android.inputmethodservice.InputMethodService
    public void onStartInput(EditorInfo attribute, boolean restarting) {
        super.onStartInput(attribute, restarting);
        this.currentScreenDef = ScreenDefinition.getCurrentScreenDefinition(this, this.currentScreenDef.getDisplayNumber());
        String lastApp = this.whichApp;
        this.whichApp = attribute.packageName;
        if (this.swypeApp.isHoneycomb() && isWorkingWithApp(SPECIAL_APP_HANDLING_ANDROID_BROWSER)) {
            if (SystemClock.uptimeMillis() - this.mlastSwitchInputField < 200) {
                customizeOnInputModeChange(attribute, restarting, lastApp);
                this.mDebounceOnStart = true;
                return;
            } else {
                onFinishInputView(false);
                onFinishInput();
                this.mDebounceOnStart = false;
                this.mlastSwitchInputField = SystemClock.uptimeMillis();
            }
        }
        this.mTimeStampLastCallOnTap = 0L;
        if ((this.whichApp != null && (!this.whichApp.equals(attribute.packageName) || this.whichApp.equals("android"))) || isWorkingWithApp(SPECIAL_APP_HANDLING_ANDROID_QUICKSEARCH)) {
            dismissActiveDialog();
        }
        if (!this.isChangingOrientation) {
            customizeOnInputModeChange(attribute, restarting, lastApp);
        }
        boolean isMapsRestarting = restarting && isWorkingWithApp(SPECIAL_APP_HANDLING_NAVIGATION);
        if (!restarting) {
            this.applicationId++;
        } else if (!this.isChangingOrientation) {
            long lastStartInput = this.timeStampStartInput;
            this.timeStampStartInput = System.currentTimeMillis();
            if (this.timeStampStartInput - lastStartInput > 50) {
                boolean isKoreanExceptionCase = isMapsRestarting && this.cursorPosition == 1 && this.pendingDeleteLength == 1;
                if (!isKoreanExceptionCase) {
                    boolean acceptConversion = !isWorkingWithApp(SPECIAL_APP_HANDLING_ANDROID_MMS);
                    this.core.finishPendingConversion(acceptConversion);
                    this.core.notifyInsertionPointUpdate();
                }
            }
        }
        this.cursorPosition = -1;
        if (isMapsRestarting || (this.swypeApp.isHoneycomb() && isWorkingWithApp(SPECIAL_APP_HANDLING_MUSIC))) {
            this.mNextAllowed = Math.max(this.mNextAllowed, SystemClock.uptimeMillis() + 1000);
        } else if (isWorkingWithApp(SPECIAL_APP_HANDLING_ANDROID_BROWSER)) {
            if (!this.isChangingOrientation) {
                this.core.notifyNewInputSession();
            }
        } else if (!this.isChangingOrientation && !restarting) {
            this.core.notifyNewInputSession();
            if (this.isHWCLOff && this.candidatesView != null) {
                this.candidatesView.setListOfWords(null, null);
                setCandidatesViewShown(false);
            }
        }
        this.swypeApp.checkLocaleChange();
        checkEditorShowsCompletions();
        updateLanguageIMEConversionArea();
        boolean showDefaultKbChanged = this.core.getSettingBool(93);
        if (showDefaultKbChanged) {
            SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(this);
            if (!sp.getBoolean(INTENT_KEY_FIRST_TIME_USE, false)) {
                SharedPreferences.Editor editor = sp.edit();
                editor.putBoolean(INTENT_KEY_FIRST_TIME_USE, true);
                editor.commit();
                showMessage(getResources().getString(R.string.app_name), getResources().getString(R.string.help_text_swype_is_default), 5000);
            }
        }
        if (!isWorkingWithApp(SPECIAL_APP_HANDLING_ANDROID_QUICKSEARCH) || !restarting) {
            this.isChangingOrientation = false;
        }
    }

    @Override // android.inputmethodservice.InputMethodService
    public void onStartInputView(EditorInfo info, boolean restarting) {
        if (!this.swypeApp.isHoneycomb() || !isWorkingWithApp(SPECIAL_APP_HANDLING_ANDROID_BROWSER) || !this.mDebounceOnStart) {
            if (this.configKeyboardIsMovable && this.inputView != null) {
                this.inputView.setDisplayWingTransparent(this.blackListManager.allowTransparentWings(currentApp()));
                this.core.refreshKeyboard();
            }
            if (!restarting) {
                try {
                    Thread.sleep(100L);
                } catch (InterruptedException e) {
                }
            }
            super.onStartInputView(info, restarting);
            String privateImeOption = info.privateImeOptions;
            if (privateImeOption != null) {
                onAppPrivateCommand(info.privateImeOptions, null);
            }
            updateLanguageIMEConversionArea();
            this.mHandler.sendEmptyMessage(37);
        }
    }

    private void checkEulaAcceptedShowDialog() {
        if (!this.swypeApp.isEULAAccepted()) {
            if (this.inputView == null || this.inputView.getWindowToken() == null) {
                this.mHandler.sendEmptyMessageDelayed(37, 250L);
                return;
            }
            EulaDialog eula = new EulaDialog();
            eula.createDialog(this.swypeApp);
            showDialog(eula);
        }
    }

    @Override // android.inputmethodservice.InputMethodService
    public void onFinishInput() {
        super.onFinishInput();
        this.cursorPosition = -1;
        this.swypeApp.getTaskRunner().check(this.swypeApp);
    }

    private boolean isStrEmpty(CharSequence chSeq) {
        return chSeq == null || chSeq.length() == 0;
    }

    @Override // android.inputmethodservice.InputMethodService
    public void onUpdateSelection(int oldSelStart, int oldSelEnd, int newSelStart, int newSelEnd, int candidatesStart, int candidatesEnd) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd);
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            if (this.oldCandidateStart != -1 && this.oldCandidateEnd != -1 && candidatesStart == candidatesEnd && (newSelStart != newSelEnd || this.oldCandidateEnd != newSelStart)) {
                this.core.notifyCandidatesGone();
            }
            if (this.mImeEngineType == 0 && candidatesStart != -1 && (newSelStart != newSelEnd || (newSelStart != candidatesStart && newSelStart != candidatesEnd))) {
                this.core.notifyCursorMovedFromCandidates();
            }
            this.oldCandidateStart = candidatesStart;
            this.oldCandidateEnd = candidatesEnd;
            boolean noComposingText = candidatesStart == -1 && candidatesEnd == -1;
            long millisSinceLastDoubleTap = SystemClock.uptimeMillis() - this.tsLastDoubleTap;
            if (millisSinceLastDoubleTap >= 250 || oldSelStart == oldSelEnd || newSelStart != newSelEnd || !noComposingText) {
                if (newSelStart == newSelEnd) {
                    this.cursorPosition = newSelStart;
                    if (this.cursorPosition == 0 && ((isWorkingWithApp(SPECIAL_APP_HANDLING_GTALK) || this.pendingDeleteLength != oldSelEnd) && candidatesEnd <= 0)) {
                        CharSequence before = ic.getTextBeforeCursor(1, 0);
                        CharSequence after = ic.getTextAfterCursor(1, 0);
                        if (isStrEmpty(before) && isStrEmpty(after)) {
                            cancelPredictionAndConversion();
                        }
                    }
                    if (this.mImeEngineType != 0 && !noComposingText && (newSelEnd < candidatesStart || candidatesEnd < newSelStart)) {
                        cancelPredictionAndConversion();
                        ic.finishComposingText();
                    }
                    if (this.choicePopupWindow.isShowing() && noComposingText && this.choiceView.getWindowType() != 3 && this.choiceView.getWindowType() != 4) {
                        hideChoiceWindow();
                    }
                } else {
                    this.cursorPosition = -1;
                    if (newSelStart == 0 && isStrEmpty(ic.getTextAfterCursor(1, 0))) {
                        this.mHandler.removeMessages(26);
                        this.mNextAllowed = Math.max(this.mNextAllowed, SystemClock.uptimeMillis() + 1000);
                    }
                }
                if (newSelStart >= candidatesStart && newSelStart < candidatesEnd) {
                    int cursorInSelection = newSelStart - candidatesStart;
                    this.mSpellingTextManager.onUserTap(cursorInSelection);
                } else if (newSelStart != newSelEnd && oldSelStart == oldSelEnd) {
                    this.core.updateAutoSpace(true);
                } else if (newSelStart == newSelEnd && oldSelStart != oldSelEnd) {
                    this.core.updateAutoSpace(false);
                }
                if (this.mImeEngineType != 0 && ((!noComposingText && newSelStart == candidatesStart && newSelEnd == candidatesEnd) || newSelEnd > newSelStart)) {
                    this.core.finishPendingConversion(true);
                    ic.finishComposingText();
                }
                this.pendingDeleteLength = 0;
            }
        }
    }

    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public boolean onInputChar(char ch, boolean shiftKeyIsDown, int vkc) {
        return sendSingleChar(ch);
    }

    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public void onInputString(String text) {
        sendInputStr(text);
    }

    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public void onInputVKC(int vkc, boolean shiftKeyIsDown, boolean controlKeyIsDown, boolean shiftModeIsOn, boolean controlModeIsOn, int sendUpDown) {
        sendInputVKC(vkc, shiftKeyIsDown, controlKeyIsDown, shiftModeIsOn, controlModeIsOn, sendUpDown);
    }

    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public void onControlChar(char ch) {
        Message msg = this.mHandler.obtainMessage(9, Integer.valueOf(ch));
        this.mHandler.sendMessage(msg);
    }

    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public String getEditorText() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ExtractedTextRequest request = new ExtractedTextRequest();
            ExtractedText eText = ic.getExtractedText(request, 0);
            if (eText != null) {
                return eText.text.toString();
            }
        }
        return null;
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$ArrayArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public void selectTextRegion(int start, int length, boolean immediate) {
        boolean ignoreUpdateSelection = false;
        if (this.swypeApp.isHoneycomb() && isWorkingWithApp(SPECIAL_APP_HANDLING_ANDROID_BROWSER) && length == 0) {
            ignoreUpdateSelection = true;
        }
        if (!ignoreUpdateSelection) {
            if (immediate) {
                InputConnection ic = getCurrentInputConnection();
                if (ic != null && start >= 0 && start + length >= 0) {
                    ic.setSelection(start, start + length);
                    return;
                }
                return;
            }
            Message msg = this.mHandler.obtainMessage(8, new int[]{start, length});
            this.mHandler.sendMessage(msg);
        }
    }

    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public int[] getSelectedTextRegion() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ExtractedTextRequest request = new ExtractedTextRequest();
            ExtractedText eText = ic.getExtractedText(request, 0);
            if (eText != null) {
                int start = eText.selectionStart + eText.startOffset;
                int end = eText.selectionEnd + eText.startOffset;
                int real_start = Math.min(start, end);
                int real_end = Math.max(end, start);
                return new int[]{real_start, real_end};
            }
        }
        return null;
    }

    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public void replaceText(int deleteLength, String newText) {
        InputConnection ic;
        this.mSpellingTextManager.clearComposingRegion();
        if (this.isShown && getCurrentInputBinding() != null && (ic = getCurrentInputConnection()) != null) {
            adjustCursorDiacritic();
            if (!this.propertyBitSet.get(1) || deleteLength == 0 || !isWorkingWithApp(SPECIAL_APP_HANDLING_ANDROID_CONTACTS)) {
                this.pendingDeleteLength = Math.abs(deleteLength);
                ic.beginBatchEdit();
                if (deleteLength < 0) {
                    CharSequence textDelete = ic.getTextBeforeCursor(-deleteLength, 1);
                    if (textDelete != null && (textDelete instanceof SpannableString)) {
                        SpannableString newTextSpannable = new SpannableString(newText);
                        SpannableString spannableDelete = (SpannableString) textDelete;
                        Object[] spansDelete = spannableDelete.getSpans(0, spannableDelete.length(), Object.class);
                        if (spansDelete.length > 0) {
                            Object span = spansDelete[spansDelete.length - 1];
                            newTextSpannable.setSpan(span, 0, newTextSpannable.length(), spannableDelete.getSpanFlags(span));
                        }
                        ic.deleteSurroundingText(-deleteLength, 0);
                        ic.commitText(newTextSpannable, 1);
                    } else {
                        ic.deleteSurroundingText(-deleteLength, 0);
                        ic.commitText(newText, 1);
                    }
                } else if (deleteLength > 0) {
                    CharSequence textDelete2 = ic.getTextAfterCursor(deleteLength, 1);
                    if (textDelete2 != null && (textDelete2 instanceof SpannableString)) {
                        SpannableString newTextSpannable2 = new SpannableString(newText);
                        SpannableString spannableDelete2 = (SpannableString) textDelete2;
                        Object[] spansDelete2 = spannableDelete2.getSpans(0, spannableDelete2.length(), Object.class);
                        if (spansDelete2.length > 0) {
                            Object span2 = spansDelete2[spansDelete2.length - 1];
                            newTextSpannable2.setSpan(span2, 0, newTextSpannable2.length(), spannableDelete2.getSpanFlags(span2));
                        }
                        ic.deleteSurroundingText(0, deleteLength);
                        ic.commitText(newTextSpannable2, 1);
                    } else {
                        ic.deleteSurroundingText(0, deleteLength);
                        ic.commitText(newText, 1);
                    }
                } else {
                    ic.commitText(newText, 1);
                }
                ic.endBatchEdit();
            }
        }
    }

    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public void onBeginBatchEdit() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.beginBatchEdit();
        }
    }

    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public void onEndBatchEdit() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.endBatchEdit();
        }
    }

    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public void onDetectZ1Path() {
        this.mHandler.removeMessages(32);
    }

    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public boolean getEditorProperty(int property) {
        switch (property) {
            case 0:
                return this.propertyBitSet.get(0);
            case 1:
                return this.propertyBitSet.get(1);
            case 2:
                return this.propertyBitSet.get(2);
            case 3:
                return this.propertyBitSet.get(3);
            case 4:
                return this.propertyBitSet.get(6);
            case 5:
                return this.propertyBitSet.get(4);
            case 6:
                return false;
            case 7:
            default:
                return false;
            case 8:
                return this.propertyBitSet.get(8);
            case 9:
                return this.propertyBitSet.get(9);
            case 10:
                return editorNoPredictiveTap();
            case 11:
                return this.propertyBitSet.get(11);
            case 12:
                return this.propertyBitSet.get(7);
            case 13:
                return this.propertyBitSet.get(13);
            case 14:
                return this.propertyBitSet.get(10);
        }
    }

    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public int getAdditionalEditorProperty(int property) {
        if (property == 0) {
            int myCapsMode = 0;
            EditorInfo editorInfo = getCurrentInputEditorInfo();
            if (editorInfo != null) {
                int inputType = editorInfo.inputType;
                if ((inputType & 4096) != 0) {
                    myCapsMode = 0 | 1;
                } else if ((inputType & 8192) != 0) {
                    myCapsMode = 0 | 4;
                } else if ((inputType & 16384) != 0) {
                    myCapsMode = 0 | 2;
                }
            }
            return myCapsMode;
        }
        return 0;
    }

    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public int getApplicationId() {
        return this.applicationId;
    }

    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public void sendStats(String stats, boolean addApp) {
        String stats2 = stats + "*Time:" + System.currentTimeMillis();
        if (addApp) {
            stats2 = stats2 + "*App:" + this.whichApp;
        }
        this.swypeApp.sendConnectMessage(102, stats2);
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$ArrayArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public void showUserQuery(String title, String queryText, int token) {
        Log.i(ConfigSetting.LOGTAG, "showUserQuery: title=" + title + " query=" + queryText + " token=" + token);
        Message msg = this.mHandler.obtainMessage(10, new String[]{title, queryText, Integer.toString(token)});
        this.mHandler.sendMessage(msg);
    }

    private void showUserQuery(String[] parameters) {
        String title = parameters[0];
        String queryText = parameters[1];
        int token = Integer.parseInt(parameters[2]);
        UserQueryDialog userQuery = new UserQueryDialog(title, queryText, token);
        userQuery.createDialog(this.swypeApp);
        showDialog(userQuery);
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$ArrayArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public void showMessage(String title, String msg, int delay) {
        Message m = this.mHandler.obtainMessage(11, new String[]{title, msg});
        this.mHandler.sendMessageDelayed(m, delay);
    }

    private void doShowMessage(String title, String msg) {
        MessageBox msgBox = new MessageBox(msg);
        msgBox.createDialog(this.swypeApp);
        showDialog(msgBox);
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$ArrayArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public void showTipNotify(String tipText, int duration) {
        Message m = this.mHandler.obtainMessage(22, new String[]{tipText, Integer.toString(duration)});
        this.mHandler.sendMessage(m);
    }

    private void doShowTipNotify(String tip, int duration) {
        if (this.inputView != null && isInputViewShown()) {
            int toastLength = duration == 0 ? 0 : 1;
            if (this.m_toast == null) {
                this.m_toast = Toast.makeText(getApplicationContext(), tip, toastLength);
                this.m_toast.setGravity(17, 0, 0);
            } else {
                this.m_toast.setText(tip);
                this.m_toast.setDuration(toastLength);
            }
            this.m_toast.show();
        }
    }

    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public void playBeep() {
        Message m = this.mHandler.obtainMessage(12);
        this.mHandler.sendMessage(m);
    }

    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public boolean isReturnKeyUsedAsEmoticon() {
        if (this.core.getSettingBool(90)) {
            return this.propertyBitSet.get(5);
        }
        return false;
    }

    public boolean isReturnKeyUsedAsHideKeyboard() {
        return this.whichApp != null && this.hideKeyboardPackages.contains(this.whichApp);
    }

    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public void performHapticFeedback() {
        if (this.swypeApp.isHapticOn() && this.callState == 0) {
            boolean useVibrator = this.oemAction != null && this.oemAction.IsUsingVibratorInterfaceForHaptic();
            if (!useVibrator) {
                if (this.inputView != null && this.inputView.isHapticFeedbackEnabled()) {
                    useVibrator = !this.inputView.performHapticFeedback(3);
                } else {
                    useVibrator = true;
                }
            }
            if (useVibrator) {
                if (this.mVibrator == null) {
                    this.mVibrator = (Vibrator) getSystemService("vibrator");
                }
                if (this.mVibrator != null) {
                    this.mVibrator.vibrate(this.hapticDuration);
                }
            }
        }
    }

    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public void playKeyTapSound(int sound) {
        if (this.callState == 0) {
            this.mHandler.sendMessage(this.mHandler.obtainMessage(14, Integer.valueOf(sound)));
        }
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onKBDrawBegin() {
        if (this.inputView != null) {
            this.inputView.onKBDrawBegin();
        }
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onKBBeginDrawBuf(int imageLayer) {
        if (this.inputView != null) {
            this.inputView.onKBBeginDrawBuf(imageLayer);
        }
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onKBSetClipping(int left, int top, int right, int bottom) {
        if (this.inputView != null) {
            this.inputView.onKBSetClipping(left, top, right, bottom);
        }
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onKBDrawKeyboardBitmap(String keyboard, int activeKeyboard, int shiftState, int keyboardType, boolean isDynamic) {
        if (this.inputView != null) {
            this.inputView.onKBDrawKeyboardBitmap(keyboard, activeKeyboard, shiftState, keyboardType, isDynamic);
        }
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onKBDrawBitmap(String bitmapName, Rect position, int horizontalAlign, int verticalAlign, int scaleType) {
        if (this.inputView != null) {
            this.inputView.onKBDrawBitmap(bitmapName, position, horizontalAlign, verticalAlign, scaleType);
        }
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onKBDrawLine(int start_x, int start_y, int end_x, int end_y, int color, int lineWidth) {
        if (this.inputView != null) {
            this.inputView.onKBDrawLine(start_x, start_y, end_x, end_y, color, lineWidth);
        }
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onKBDrawTrace(int color, int lineWidth, short[] points) {
        if (this.inputView != null) {
            this.inputView.onKBDrawTrace(color, lineWidth, points);
        }
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onKBDrawText(String text, int left, int top, int right, int bottom, int color, int fontSize, int horizontalAlign, int verticalAlign, String alternativeIcon, String fontName) {
        if (this.inputView != null) {
            this.inputView.onKBDrawText(text, left, top, right, bottom, color, fontSize, horizontalAlign, verticalAlign, alternativeIcon, fontName);
        }
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onKBDrawHighlight(int left, int top, int right, int bottom, int hiliteLevel) {
        if (this.inputView != null) {
            this.inputView.onKBDrawHighlight(left, top, right, bottom, hiliteLevel);
        }
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onKBInvalidate() {
        if (this.inputView != null) {
            this.inputView.onKBInvalidate();
        }
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onKBInvalidateRect(Rect rect) {
        if (this.inputView != null) {
            this.inputView.onKBInvalidateRect(rect);
        }
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onResizeCanvas() {
        if (this.inputView != null) {
            Message msg = this.mHandler.obtainMessage(30);
            this.mHandler.sendMessageDelayed(msg, 50L);
        }
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onKBDrawBackground(int color) {
        if (this.inputView != null) {
            this.inputView.onKBDrawBackground(color);
        }
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onKBFlushDrawingBuf(int left, int top, int right, int bottom) {
        if (this.inputView != null) {
            this.inputView.onKBFlushDrawingBuf(left, top, right, bottom);
        }
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onWindowDrawFlush(int window) {
        if (window == 1 && this.choiceView != null) {
            this.choiceView.onDrawFlush();
            return;
        }
        if (window == 0 && this.inputView != null) {
            this.inputView.onDrawFlush();
            if (this.choicePopupWindow != null && this.showingChoice) {
                Message msg = this.mHandler.obtainMessage(3, this.choiceView.getWindowType(), 0);
                this.mHandler.sendMessage(msg);
            }
        }
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onChoiceWindowDrawText(boolean isHilited, String text, int left, int top, int right, int bottom, int color, int textStyle, int alignment) {
        if (this.choiceView != null) {
            this.choiceView.onChoiceWindowDrawText(isHilited, text, left, top, right, bottom, color, textStyle, alignment);
        }
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onChoiceWindowDrawBitmap(String bitmapName, int x, int y) {
        if (this.choiceView != null) {
            this.choiceView.onChoiceWindowDrawBitmap(bitmapName, x, y);
        }
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onChoiceWindowDrawBitmapTiledX(String bitmapName, int x, int y, int repeat) {
        if (this.choiceView != null) {
            this.choiceView.onChoiceWindowDrawBitmapTiledX(bitmapName, x, y, repeat);
        }
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onChoiceWindowDrawPolygon(int color, short[] points) {
        if (this.choiceView != null) {
            this.choiceView.onChoiceWindowDrawPolygon(color, points);
        }
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onSetChoiceWindowPosition(Rect bounds) {
        this.choiceViewRect = bounds;
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public Rect getChoiceWindowTextBounds(String text, int style, int horizontalAlign) {
        return this.choiceView != null ? this.choiceView.getTextBounds(text, style, horizontalAlign) : new Rect();
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onSetChoiceWindowBackground(int color) {
        if (this.choiceView != null) {
            this.choiceView.setChoiceWindowBg(color);
        }
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onShowLanguageList() {
        this.mHandler.obtainMessage(13).sendToTarget();
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void onShowInputMethodSettingsLanguagesDialog() {
        this.mHandler.obtainMessage(28).sendToTarget();
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public int onTranslateYToScreen(int y) {
        ViewSize scaled = getScaledKeyboardSize();
        int kbHeight = scaled != null ? scaled.getHeight() : this.core.getKeyboardSize().getHeight();
        return Math.round(y * getKeyboardScaleY()) + (this.currentScreenDef.getScreenHeight() - kbHeight);
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public int[] getScreenDimension() {
        return new int[]{this.currentScreenDef.getScreenWidth(), this.currentScreenDef.getScreenHeight()};
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public boolean isShowingChoiceWindow() {
        return true;
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public boolean isShowingHWCL() {
        return this.candidatesView != null && this.candidatesView.getVisibility() == 0;
    }

    @Override // com.swype.android.jni.SwypeCore.ChoiceWindowCallback
    public void onHideChoice() {
        this.showingChoice = false;
        Message msg = this.mHandler.obtainMessage(4);
        this.mHandler.sendMessage(msg);
    }

    @Override // com.swype.android.jni.SwypeCore.ChoiceWindowCallback
    public void onShowChoice(int windowType) {
        Log.i(ConfigSetting.LOGTAG, "onShowChoice: windowType=" + windowType + " rect=" + this.choiceViewRect);
        this.showingChoice = true;
        Message msg = this.mHandler.obtainMessage(3, windowType, 0);
        this.mHandler.sendMessage(msg);
    }

    public int getScreenOrientation() {
        return this.currentScreenDef.getOrientation();
    }

    @Override // com.swype.android.jni.SwypeCore.PropertiesDialogCallback
    public void onShowPropertiesDialog() {
        this.mHandler.obtainMessage(5).sendToTarget();
    }

    @Override // com.swype.android.jni.SwypeCore.HelpDialogCallback
    public boolean isHelpDialogShown() {
        return this.isHelpShowing;
    }

    @Override // com.swype.android.jni.SwypeCore.HelpDialogCallback
    public void showContextHelp(String htmlHelpText) {
        this.mHandler.obtainMessage(7, htmlHelpText).sendToTarget();
    }

    @Override // com.swype.android.jni.SwypeCore.HelpDialogCallback
    public void showCompleteHelp(String htmlHelpText) {
        this.mHandler.obtainMessage(6, htmlHelpText).sendToTarget();
    }

    @Override // com.swype.android.jni.SwypeCore.HelpDialogCallback
    public void launchVideo() {
    }

    public boolean isVoiceDictationAvailable() {
        if (this.speechRecognizer != null) {
            return this.speechRecognizer.isAvailable();
        }
        return false;
    }

    public void launchVoiceDictation() {
        if (this.inputView != null) {
            this.inputView.cancelLongPress();
        }
        if (this.configKeyboardIsMovable) {
            hideCandidateView(false);
        }
        this.core.cancelCurrentInputGesture();
        this.speechRecognizer.startListening();
    }

    public ViewSize getKeyboardBitmapSize() {
        return this.core.getKeyboardSize(getScreenOrientation());
    }

    public float getKeyboardScaleX() {
        ViewSize nativeSize = getKeyboardBitmapSize();
        if (nativeSize == null || nativeSize.getWidth() <= 0 || this.currentScreenDef == null) {
            return 1.0f;
        }
        int screenWidth = this.currentScreenDef.getScreenWidth();
        if (screenWidth <= 0) {
            return 1.0f;
        }
        return ((float) screenWidth) / ((float) nativeSize.getWidth());
    }

    public float getKeyboardScaleY() {
        ViewSize nativeSize = getKeyboardBitmapSize();
        if (nativeSize == null || nativeSize.getHeight() <= 0 || this.currentScreenDef == null) {
            return 1.0f;
        }
        float scaleX = getKeyboardScaleX();
        int screenHeight = this.currentScreenDef.getScreenHeight();
        if (screenHeight > 0) {
            float maxScaleY = (screenHeight * 0.45f) / ((float) nativeSize.getHeight());
            return Math.min(scaleX, maxScaleY);
        }
        return scaleX;
    }

    public ViewSize getScaledKeyboardSize() {
        ViewSize nativeSize = getKeyboardBitmapSize();
        if (nativeSize == null) {
            return null;
        }
        int w = Math.round(nativeSize.getWidth() * getKeyboardScaleX());
        int h = Math.round(nativeSize.getHeight() * getKeyboardScaleY());
        return new ViewSize(w, h);
    }

    public ScreenDefinition getScreenDefinition() {
        return this.currentScreenDef;
    }

    public String currentApp() {
        return this.whichApp;
    }

    public void keyboardMoved() {
        Message msg = this.mHandler.obtainMessage(31);
        this.mHandler.sendMessageDelayed(msg, 50L);
    }

    public void hideCandidateView(boolean useAnimation) {
        if (this.configKeyboardIsMovable && this.candidatesView != null && this.candidatesView.getVisibility() != 4) {
            if (useAnimation) {
                Animation animation = AnimationUtils.loadAnimation(this, R.anim.fade_admination);
                this.candidatesView.startAnimation(animation);
            }
            this.candidatesView.setVisibility(4);
        }
    }

    private boolean deleteSelectedText(InputConnection ic) {
        ExtractedTextRequest request = new ExtractedTextRequest();
        ExtractedText eText = ic.getExtractedText(request, 0);
        if (eText == null) {
            return false;
        }
        int start = eText.selectionStart + eText.startOffset;
        int end = eText.selectionEnd + eText.startOffset;
        if (start == end) {
            return false;
        }
        sendDownUpKeyEvents(67);
        return true;
    }

    private void sendInputVKC(int vkc, boolean shiftstate, boolean ctrlstate, boolean shiftmode, boolean ctrlmode, int sendUpDown) {
        CharSequence text;
        int numberOfCharsToDelete;
        CharSequence text2;
        int numberOfCharsToDelete2;
        int[] selection;
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            int keyEventCode = VirtualKeyCode.getKeyEventCodeFromVKC(vkc);
            if (keyEventCode != -1) {
                long eventTime = SystemClock.uptimeMillis();
                if (sendUpDown == 1 || sendUpDown == 2) {
                    int upDown = sendUpDown == 1 ? 0 : 1;
                    ic.sendKeyEvent(new KeyEvent(eventTime, eventTime, upDown, keyEventCode, 0, 0, 0, 0, 6));
                    return;
                }
                if (sendUpDown == 3) {
                    boolean sendShift = false;
                    switch (keyEventCode) {
                        case 19:
                        case 20:
                        case 21:
                        case 22:
                            sendShift = shiftmode;
                            break;
                    }
                    if (keyEventCode == 19 && !this.propertyBitSet.get(10) && ctrlmode) {
                        int endSelect = 0;
                        if (sendShift && (selection = getSelectedTextRegion()) != null) {
                            endSelect = selection[1];
                        }
                        if (endSelect >= 0 && ic.setSelection(0, endSelect)) {
                            ic.clearMetaKeyStates(50);
                            return;
                        }
                    }
                    sendCharWithCtrlAndShift(ic, keyEventCode, ctrlmode, sendShift);
                    return;
                }
                return;
            }
            if (VirtualKeyCode.isBackKey(vkc)) {
                if (!deleteSelectedText(ic)) {
                    sendDeleteKey(ic);
                }
            } else if (VirtualKeyCode.isDeleteBackKey(vkc)) {
                if (isWorkingWithApp(SPECIAL_APP_HANDLING_QO_OEME)) {
                    sendDeleteKey(ic);
                } else if (!deleteSelectedText(ic)) {
                    ic.deleteSurroundingText(1, 0);
                }
            }
            if (VirtualKeyCode.isSpace(vkc)) {
                sendKeyChar(' ');
                return;
            }
            if (VirtualKeyCode.isTab(vkc)) {
                if (this.swypeApp.isHoneycomb() && !isWorkingWithApp(SPECIAL_APP_HANDLING_INFRAWARE_POLARIS_OFFICE) && !isWorkingWithApp(SPECIAL_APP_HANDLING_INFRAWARE_POLARIS_OFFICE_TABLET)) {
                    EditorInfo ei = getCurrentInputEditorInfo();
                    if ((ei.imeOptions & 134217728) == 134217728) {
                        ic.performEditorAction(5);
                        this.mHandler.removeMessages(3);
                        this.core.notifyInsertionPointUpdate();
                        return;
                    }
                    sendKeyChar('\t');
                    return;
                }
                sendKeyChar('\t');
                return;
            }
            if (VirtualKeyCode.isReturn(vkc)) {
                if (isReturnKeyUsedAsEmoticon()) {
                    onInputString(SMILEY_ICON);
                    onInputString(XMLResultsHandler.SEP_SPACE);
                    return;
                } else {
                    sendKeyChar('\n');
                    return;
                }
            }
            if (VirtualKeyCode.isDeleteKey(vkc)) {
                if (!deleteSelectedText(ic)) {
                    ic.deleteSurroundingText(0, 1);
                    return;
                }
                return;
            }
            if (VirtualKeyCode.isCtrlBackspace(vkc)) {
                if (isWorkingWithApp(SPECIAL_APP_HANDLING_OMS_MMS) || isWorkingWithApp(SPECIAL_APP_HANDLING_QO_OEME)) {
                    sendDeleteKey(ic);
                }
                if (!deleteSelectedText(ic) && (text2 = ic.getTextBeforeCursor(128, 0)) != null) {
                    int i = text2.length() - 1;
                    while (i >= 0 && Character.isWhitespace(text2.charAt(i))) {
                        i--;
                    }
                    while (i >= 0 && !Character.isWhitespace(text2.charAt(i))) {
                        i--;
                    }
                    if (i >= 0) {
                        numberOfCharsToDelete2 = (text2.length() - i) - 1;
                    } else {
                        numberOfCharsToDelete2 = text2.length();
                    }
                    ic.deleteSurroundingText(numberOfCharsToDelete2, 0);
                    return;
                }
                return;
            }
            if (VirtualKeyCode.isCtrlDelete(vkc)) {
                if (!deleteSelectedText(ic) && (text = ic.getTextAfterCursor(128, 0)) != null) {
                    int i2 = 0;
                    while (i2 < text.length() && Character.isWhitespace(text.charAt(i2))) {
                        i2++;
                    }
                    if (i2 > 0) {
                        numberOfCharsToDelete = i2 + 1;
                    } else {
                        while (i2 < text.length() && !Character.isWhitespace(text.charAt(i2))) {
                            i2++;
                        }
                        if (i2 < text.length()) {
                            numberOfCharsToDelete = i2 + 1;
                        } else {
                            numberOfCharsToDelete = text.length();
                        }
                    }
                    ic.deleteSurroundingText(0, numberOfCharsToDelete);
                    return;
                }
                return;
            }
            if (VirtualKeyCode.isPageUp(vkc)) {
                for (int i3 = 0; i3 < 5; i3++) {
                    sendInputVKC(VirtualKeyCode.getVkcFromKeyEventCode(19), shiftstate, ctrlstate, shiftmode, ctrlmode, sendUpDown);
                }
                return;
            }
            if (VirtualKeyCode.isPageDown(vkc)) {
                for (int i4 = 0; i4 < 5; i4++) {
                    sendInputVKC(VirtualKeyCode.getVkcFromKeyEventCode(20), shiftstate, ctrlstate, shiftmode, ctrlmode, sendUpDown);
                }
                return;
            }
            if (VirtualKeyCode.isHome(vkc)) {
                sendCharWithCtrlAndShift(ic, 21, true, shiftmode);
                return;
            }
            if (VirtualKeyCode.isEnd(vkc)) {
                sendCharWithCtrlAndShift(ic, 22, true, shiftmode);
                return;
            }
            if (VirtualKeyCode.isMicrophone(vkc)) {
                if (this.speechRecognizer.isAvailable()) {
                    this.mHandler.sendMessage(this.mHandler.obtainMessage(24));
                    return;
                }
                return;
            }
            if (!VirtualKeyCode.isPrimarySecondaryLangSwitch(vkc)) {
                if (VirtualKeyCode.isToggleKeyboardDisplay(vkc)) {
                    int screen = (this.currentScreenDef.getDisplayNumber() + 1) % 2;
                    this.mHandler.sendMessage(this.mHandler.obtainMessage(23, Integer.valueOf(screen)));
                    return;
                }
                if (VirtualKeyCode.isHideKeyboard(vkc)) {
                    this.mHandler.sendMessage(this.mHandler.obtainMessage(16));
                    return;
                }
                if (VirtualKeyCode.isChangeInputMethod(vkc)) {
                    InputMethodManager imm = (InputMethodManager) getSystemService("input_method");
                    if (imm != null) {
                        imm.showInputMethodPicker();
                        return;
                    }
                    return;
                }
                if (VirtualKeyCode.isChangeInputMethod(vkc)) {
                    InputMethodManager imm2 = (InputMethodManager) getSystemService("input_method");
                    if (imm2 != null) {
                        imm2.showInputMethodPicker();
                        return;
                    }
                    return;
                }
                if (VirtualKeyCode.isLaunchMaps(vkc)) {
                    String geoUrl = "geo:0,0?q=";
                    String selectedText = getSelectedText();
                    if (selectedText != null && selectedText.length() > 0) {
                        geoUrl = "geo:0,0?q=" + Uri.encode(selectedText);
                    }
                    launchPkgActivityView(SPECIAL_APP_HANDLING_NAVIGATION, Uri.parse(geoUrl));
                    return;
                }
                if (VirtualKeyCode.isLaunchFacebook(vkc)) {
                    launchActivitySend(FACEBOOK_ACTIVITY, getSelectedText());
                    return;
                }
                if (VirtualKeyCode.isLaunchTwitter(vkc)) {
                    launchActivitySend(TWITTER_ACTIVITY, getSelectedText());
                    return;
                }
                if (VirtualKeyCode.isLaunchDragonGo(vkc)) {
                    String searchUri = Uri.encode(getSelectedText());
                    launchPkgActivitySearch(DRAGONGO_ACTIVITY, Uri.parse("dragon://?search=" + searchUri));
                } else if (VirtualKeyCode.isLaunchAmazon(vkc)) {
                    String amazonUrl = "http://www.amazon.com/gp/aw/s/ref=is_box_?k=";
                    String selectedText2 = getSelectedText();
                    if (selectedText2 != null && selectedText2.length() > 0) {
                        amazonUrl = "http://www.amazon.com/gp/aw/s/ref=is_box_?k=" + Uri.encode(selectedText2);
                    }
                    launchPkgActivityView(SPECIAL_APP_HANDLING_ANDROID_BROWSER, Uri.parse(amazonUrl));
                }
            }
        }
    }

    private void sendCharWithCtrlAndShift(InputConnection ic, int key, boolean withCtrl, boolean withShift) {
        long eventTime = SystemClock.uptimeMillis();
        if (withCtrl) {
            ic.sendKeyEvent(new KeyEvent(eventTime, eventTime, 0, 57, 0, 0, 0, 0, 6));
        }
        if (withShift) {
            ic.sendKeyEvent(new KeyEvent(eventTime, eventTime, 0, 59, 0, 0, 0, 0, 6));
        }
        sendDownUpKeyEvents(key);
        if (withCtrl) {
            ic.sendKeyEvent(new KeyEvent(eventTime, eventTime, 1, 57, 0, 0, 0, 0, 6));
        }
        if (withShift) {
            ic.sendKeyEvent(new KeyEvent(eventTime, eventTime, 1, 59, 0, 0, 0, 0, 6));
        }
    }

    private void adjustCursorDiacritic() {
        CharSequence after;
        int[] selection;
        InputConnection ic = getCurrentInputConnection();
        if (ic != null && (after = ic.getTextAfterCursor(1, 0)) != null && after.length() > 0 && this.core.isDiacritic(after.charAt(0)) && (selection = getSelectedTextRegion()) != null) {
            int begin = selection[0];
            int end = selection[1];
            if (begin == end && begin >= 0) {
                ic.setSelection(begin + 1, begin + 1);
            } else if (begin >= 0 && end >= 0) {
                ic.setSelection(begin, end + 1);
            }
        }
    }

    private boolean sendSingleChar(char ch) {
        this.mSpellingTextManager.clearComposingRegion();
        InputConnection ic = getCurrentInputConnection();
        if (ic == null || getCurrentInputBinding() == null || !this.isShown) {
            return false;
        }
        adjustCursorDiacritic();
        if (!ic.commitText(String.valueOf(ch), 1)) {
            return false;
        }
        if (this.propertyBitSet.get(10)) {
            return true;
        }
        CharSequence before = ic.getTextBeforeCursor(1, 0);
        if (before == null) {
            return false;
        }
        return before.length() == 1 && before.charAt(0) == ch;
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$ArrayArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private void sendInputStr(String inputStr) {
        long initial_delay = 0;
        long delay_after_1st_char = 0;
        this.mSpellingTextManager.clearComposingRegion();
        if ((isWorkingWithApp(SPECIAL_APP_HANDLING_MOTO_BLUR_HOME) && !isWorkingWithApp(SPECIAL_APP_HANDLING_MOTO_BLUR_HOME_MESSAGING)) || isWorkingWithApp(SPECIAL_APP_HANDLING_MOTO_BLUR_CONTACTS)) {
            initial_delay = 200;
            delay_after_1st_char = 600;
        } else if (isWorkingWithApp(SPECIAL_APP_HANDLING_ANDROID_LAUNCHER)) {
            initial_delay = 200;
            delay_after_1st_char = 300;
        }
        if (initial_delay > 0) {
            long timedelay = initial_delay;
            for (int i = 0; i < inputStr.length(); i++) {
                Message msg = this.mHandler.obtainMessage(0, new int[]{inputStr.charAt(i)});
                this.mHandler.sendMessageDelayed(msg, timedelay);
                if (i == 0) {
                    timedelay = delay_after_1st_char;
                }
            }
            return;
        }
        InputConnection ic = getCurrentInputConnection();
        if (ic != null && getCurrentInputBinding() != null && this.isShown) {
            adjustCursorDiacritic();
            ic.commitText(inputStr, 1);
        }
    }

    private void sendDeleteKey(InputConnection ic) {
        adjustCursorDiacritic();
        KeyEvent key = new KeyEvent(0, 67);
        ic.sendKeyEvent(key);
        KeyEvent key2 = new KeyEvent(1, 67);
        ic.sendKeyEvent(key2);
    }

    private void createChoiceWindow() {
        if (this.choicePopupWindow != null && this.choicePopupWindow.isShowing()) {
            this.choicePopupWindow.dismiss();
        }
        int width = 20;
        int height = 20;
        if (this.choiceViewRect != null) {
            width = this.choiceViewRect.width();
            height = this.choiceViewRect.height();
        }
        this.choiceView = (ChoiceWindow) getLayoutInflater().inflate(R.layout.choiceview, (ViewGroup) null);
        this.choiceView.init(width, height, this.core);
        this.choiceView.setClickable(true);
        this.choicePopupWindow = new PopupWindow(this);
        this.choicePopupWindow.setBackgroundDrawable(null);
        this.choicePopupWindow.setContentView(this.choiceView);
        this.choicePopupWindow.setTouchable(true);
    }

    private void showChoiceWindow(int windowType) {
        int top;
        if (this.choiceViewRect != null && this.choicePopupWindow != null && this.inputView != null && isKeyboardShown() && isInputViewShown() && !isHelpDialogShown()) {
            this.showingChoice = true;
            this.choiceView.setWindowType(windowType);
            int width = this.choiceViewRect.width();
            int height = this.choiceViewRect.height();
            this.choiceView.resize(width, height);
            int top2 = this.choiceViewRect.top;
            if (!isFullscreenMode() && this.currentScreenDef.getOrientation() == 1) {
                top = top2 - (((this.currentScreenDef.getScreenHeight() - this.inputView.getHeight()) * this.portrait_popup_adjustment) / 100);
            } else if (!isFullscreenMode() && this.currentScreenDef.getOrientation() == 0) {
                top = top2 - (((this.currentScreenDef.getScreenHeight() - this.inputView.getHeight()) * this.landscape_popup_adjustment_no_fullscreen) / 100);
            } else {
                top = top2 - this.landscape_popup_adjustment;
            }
            int wingAdjustment = this.inputView.getKeyboardOffsetX();
            int hwclAdjustment = 0;
            if (windowType == 1 || windowType == 2) {
                hwclAdjustment = getCandidateViewHeight();
            }
            if (this.choicePopupWindow.isShowing()) {
                this.choicePopupWindow.update(this.choiceViewRect.left + wingAdjustment, top - hwclAdjustment, width, height);
                return;
            }
            this.choicePopupWindow.setWidth(width);
            this.choicePopupWindow.setHeight(height);
            try {
                this.choicePopupWindow.showAtLocation(this.inputView, 0, this.choiceViewRect.left + wingAdjustment, top - hwclAdjustment);
            } catch (WindowManager.BadTokenException e) {
            } catch (RuntimeException e2) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideChoiceWindow() {
        this.showingChoice = false;
        if (this.choicePopupWindow != null) {
            this.choiceView.setWindowType(0);
            this.choicePopupWindow.dismiss();
        }
    }

    private void handleControlChar(int controlChar) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            if (controlChar == 67 || controlChar == 88 || controlChar == 86) {
                ExtractedTextRequest request = new ExtractedTextRequest();
                ExtractedText eText = ic.getExtractedText(request, 0);
                if (eText != null) {
                    int start = eText.selectionStart + eText.startOffset;
                    int end = eText.selectionEnd + eText.startOffset;
                    if (controlChar == 67) {
                        if (start != end && start >= 0 && end >= 0) {
                            ic.performContextMenuAction(android.R.id.copy);
                            ic.setSelection(start, end);
                            return;
                        }
                        return;
                    }
                    if (controlChar == 88) {
                        if (start != end) {
                            ic.performContextMenuAction(android.R.id.cut);
                            return;
                        }
                        return;
                    } else {
                        if (controlChar == 86) {
                            ClipboardManager cm = (ClipboardManager) getSystemService("clipboard");
                            if (cm.hasText()) {
                                ic.performContextMenuAction(android.R.id.paste);
                                return;
                            }
                            return;
                        }
                        return;
                    }
                }
                return;
            }
            if (controlChar == 65) {
                ic.performContextMenuAction(android.R.id.selectAll);
            }
        }
    }

    private void customizeOnInputModeChange(EditorInfo ei, boolean restarting, String lastApp) {
        boolean updateKeyboard;
        String privateImeOption;
        BitSet newProperties = new BitSet();
        int lastFieldID = this.fieldID;
        this.fieldID = ei.fieldId;
        int inputType = ei.inputType;
        if ((65536 & inputType) > 0 || (32768 & inputType) > 0 || (inputType & 4096) > 0 || (inputType & 16384) > 0 || (inputType & 8192) > 0 || (262144 & inputType) > 0 || (131072 & inputType) > 0 || (524288 & inputType) > 0) {
            if ((inputType & 15) == 15) {
                inputType &= 1;
            }
            if ((inputType & 15) == 0) {
                inputType |= 1;
            }
        }
        switch (inputType & 15) {
            case 0:
                newProperties.set(10);
                break;
            case 1:
                int variation = inputType & 4080;
                if (variation == 128 || variation == 144 || variation == 224) {
                    newProperties.set(0);
                    if (ConfigSetting.VOICE_DICTATION_PROVIDER != 0) {
                        newProperties.set(8);
                    }
                } else if (variation == 32 || variation == 208) {
                    newProperties.set(3);
                    if (ConfigSetting.VOICE_DICTATION_PROVIDER != 0 && isWorkingWithApp("android")) {
                        newProperties.set(8);
                    }
                } else if (variation == 16) {
                    newProperties.set(2);
                    newProperties.set(8);
                } else if (this.core.getSettingBool(80) && (variation & 16) == 16 && (variation & 256) == 256) {
                    newProperties.set(3);
                } else if (variation == 64) {
                    newProperties.set(4);
                    newProperties.set(5);
                } else if (variation == 96) {
                    newProperties.set(6);
                } else if ((131072 & inputType) == 131072 || (262144 & inputType) == 262144) {
                    newProperties.set(7);
                }
                if (isWorkingWithApp(SPECIAL_APP_HANDLING_ANDROID_MMS)) {
                    if ((variation & 16) == 16) {
                        newProperties.set(3);
                    }
                    newProperties.set(4);
                } else if (isWorkingWithApp(SPECIAL_APP_HANDLING_MOTO_BLUR_CONVERSATIONS)) {
                    if ((65536 & inputType) == 65536) {
                        newProperties.set(3);
                    }
                    newProperties.set(4);
                } else if (isWorkingWithApp(SPECIAL_APP_HANDLING_HTC_EMAIL) && (65536 & inputType) == 65536) {
                    newProperties.set(3);
                }
                if ((65536 & inputType) == 65536) {
                    newProperties.set(9);
                }
                if ((524288 & inputType) == 524288) {
                    newProperties.set(12);
                }
                if (variation == 176) {
                    newProperties.set(11);
                }
                break;
            case 3:
                newProperties.set(13);
            case 2:
            case 4:
                newProperties.set(1);
                newProperties.set(11);
                if (ConfigSetting.VOICE_DICTATION_PROVIDER != 0) {
                    newProperties.set(8);
                }
                break;
            case 15:
                newProperties.set(10);
                break;
        }
        if (ei.privateImeOptions != null && ei.privateImeOptions.equals("inputType=month_edittext")) {
            newProperties.set(10);
        }
        if (ei.packageName.startsWith(SPECIAL_APP_HANDLING_QUICKOFFICE)) {
            newProperties.set(12);
        }
        if (ei.packageName.startsWith(SPECIAL_APP_HANDLING_INFRAWARE_POLARIS_OFFICE) || ei.packageName.startsWith(SPECIAL_APP_HANDLING_INFRAWARE_POLARIS_OFFICE_TABLET)) {
            newProperties.set(12);
        }
        if (ei.packageName.equals(SPECIAL_APP_HANDLING_INFRAWARE_DOCMASTER)) {
            newProperties.set(12);
        }
        if (isWorkingWithApp(SPECIAL_APP_HANDLING_VCAST_VIDEO)) {
            newProperties.set(12);
        }
        if (isWorkingWithApp(SPECIAL_APP_HANDLING_HTC_NOTES)) {
            newProperties.set(12);
        }
        if (isWorkingWithApp(SPECIAL_APP_HANDLING_URMUSIC)) {
            newProperties.set(12);
        }
        if (ei.packageName.equals(SPECIAL_APP_HANDLING_MY_ATT)) {
            newProperties.set(12);
        }
        if (ConfigSetting.VOICE_DICTATION_PROVIDER != 0 && (privateImeOption = ei.privateImeOptions) != null && privateImeOption.equals(IME_OPTION_NO_MICROPHONE)) {
            newProperties.set(8);
        }
        int oemKBSpecificSettings = -1;
        if (this.oemAction != null) {
            oemKBSpecificSettings = this.oemAction.getCustomKeyboard(ei);
        }
        if (oemKBSpecificSettings == 1) {
            newProperties.clear(1);
        } else if (oemKBSpecificSettings == 0) {
            newProperties.set(1);
        }
        if (this.whichApp != null && this.fieldID > 0) {
            updateKeyboard = (this.whichApp.equals(lastApp) && lastFieldID == this.fieldID && newProperties.get(1) == this.propertyBitSet.get(1)) ? false : true;
        } else {
            updateKeyboard = (this.isChangingOrientation || restarting) ? false : true;
        }
        if (updateKeyboard) {
            int keyboardLayout = newProperties.get(1) ? 1 : 0;
            this.core.switchKeyboardLayout(keyboardLayout);
        }
        this.propertyBitSet = newProperties;
        CharSequence enterKeyLabel = null;
        if (isReturnKeyUsedAsEmoticon()) {
            enterKeyLabel = SMILEY_ICON;
        } else if (!this.core.getSettingBool(65, false) && ((ConfigSetting.VOICE_DICTATION_PROVIDER == 0 || this.core.getSettingBool(91)) && ((this.mImeEngineType == 0 || this.core.getSettingBool(69)) && (ei.imeOptions & 1073741824) != 1073741824))) {
            enterKeyLabel = (ei.actionLabel == null || ei.actionLabel.length() <= 0) ? getTextForImeAction(ei.imeOptions) : ei.actionLabel;
        }
        if (isReturnKeyUsedAsHideKeyboard()) {
            this.core.setReturnKeyType(3);
        } else if (enterKeyLabel != null) {
            this.core.setReturnKeyLabel(enterKeyLabel.toString());
            this.core.setReturnKeyType(2);
        } else {
            this.core.setReturnKeyType(1);
        }
    }

    @Override // android.inputmethodservice.InputMethodService
    public void onExtractedTextClicked() {
        super.onExtractedTextClicked();
        if ((this.oemAction == null || !this.oemAction.handleExtractedTextClicked()) && !this.swypeApp.recentLanguageChange()) {
            long ts = SystemClock.uptimeMillis();
            if (ts - this.tsLastTapOnExtractedText < 667) {
                performDoubleTap();
                this.tsLastTapOnExtractedText = 0L;
            } else {
                performSingleTapDelayed();
                this.tsLastTapOnExtractedText = ts;
            }
        }
    }

    @Override // android.inputmethodservice.InputMethodService
    public void onExtractedSelectionChanged(int start, int end) {
        super.onExtractedSelectionChanged(start, end);
        if (this.oemAction != null) {
            this.oemAction.onExtractedSelectionChanged(start, end);
        }
    }

    private boolean isWorkingWithApp(String app_name) {
        return this.whichApp != null && this.whichApp.startsWith(app_name);
    }

    private void doPlayBeep() {
        if (!this.swypeApp.isSilentMode()) {
            if (this.audioManager == null) {
                this.audioManager = (AudioManager) getSystemService("audio");
            }
            playSoundEffect(0);
        }
    }

    private void doPlayKeyTapSound(int sound) {
        if (!this.swypeApp.isSilentMode()) {
            if (this.audioManager == null) {
                this.audioManager = (AudioManager) getSystemService("audio");
            }
            if (this.mSoundPoolIds != null) {
                int keyTapSound = sound + 1;
                int soundEffect = -1;
                if (keyTapSound == 2 && this.mSoundPoolIds[2] != -1) {
                    soundEffect = 2;
                } else if (keyTapSound == 3 && this.mSoundPoolIds[3] != -1) {
                    soundEffect = 3;
                } else if (this.mSoundPoolIds[1] != -1) {
                    soundEffect = 1;
                }
                if (soundEffect != -1) {
                    playSoundEffect(soundEffect);
                    return;
                }
            }
            this.audioManager.playSoundEffect(5, calcKeyPressVolume());
        }
    }

    private float calcKeyPressVolume() {
        if (this.swypeApp.isSilentMode()) {
            return 0.0f;
        }
        if (this.audioManager == null) {
            this.audioManager = (AudioManager) getSystemService("audio");
        }
        float streamVolume = this.keypressVolumeAdjustment;
        return (this.audioManager.getStreamVolume(this.audioManagerStream) * (streamVolume / 100.0f)) / this.audioManager.getStreamMaxVolume(this.audioManagerStream);
    }

    private void loadSoundEffects() {
        this.keypressVolumeAdjustment = this.core.getSettingInt(96);
        this.mKeyPressSoundFileName[1] = KEYTAP_NORMAL_NAME;
        this.mKeyPressSoundFileName[3] = KEYTAP_SPACE_NAME;
        this.mKeyPressSoundFileName[2] = KEYTAP_BACKSP_NAME;
        this.mSoundPool = new SoundPool(4, 1, 0);
        this.mSoundPoolIds = new int[4];
        this.mSoundPoolIds[0] = this.mSoundPool.load(this, R.raw.beep, 1);
        for (int i = 1; i < 4; i++) {
            if (this.mKeyPressSoundFileName[i] != null) {
                AssetManager asm = getAssets();
                try {
                    AssetFileDescriptor afd = asm.openFd(this.mKeyPressSoundFileName[i]);
                    this.mSoundPoolIds[i] = this.mSoundPool.load(afd, 1);
                    afd.close();
                } catch (IOException e) {
                    this.mSoundPoolIds[i] = -1;
                }
            }
        }
    }

    private void playSoundEffect(int index) {
        if (this.mSoundPool != null) {
            float streamVolume = calcKeyPressVolume();
            this.mSoundPool.play(this.mSoundPoolIds[index], streamVolume, streamVolume, 0, 0, 1.0f);
        }
    }

    @Override // android.inputmethodservice.InputMethodService, android.view.KeyEvent.Callback
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        this.mCurrConfig = new Configuration(getResources().getConfiguration());
        if (event.getKeyCode() == 4 && this.mCurrConfig.hardKeyboardHidden == 1) {
            if (this.oemAction != null && this.oemAction.handleKeyDown(keyCode, event, this)) {
                return super.onKeyDown(keyCode, event);
            }
            super.onKeyDown(keyCode, event);
            return false;
        }
        if (this.oemAction == null || !this.oemAction.handleKeyDown(keyCode, event, this)) {
            return super.onKeyDown(keyCode, event);
        }
        return true;
    }

    @Override // android.inputmethodservice.InputMethodService, android.view.KeyEvent.Callback
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (this.oemAction != null && this.oemAction.handleKeyUp(keyCode, event, this)) {
            return true;
        }
        boolean result = super.onKeyUp(keyCode, event);
        return result;
    }

    @Override // android.inputmethodservice.InputMethodService
    public void onDisplayCompletions(CompletionInfo[] completions) {
        if (this.candidatesView != null && editorShowsCompletions()) {
            if (completions != null && completions.length > 0) {
                int countNonNullCompletions = 0;
                for (CompletionInfo ci : completions) {
                    if (ci != null && ci.getText() != null && ci.getText().length() > 0) {
                        countNonNullCompletions++;
                    }
                }
                if (countNonNullCompletions != completions.length) {
                    if (countNonNullCompletions > 0) {
                        this.completionInfo = new CompletionInfo[countNonNullCompletions];
                        int j = 0;
                        for (CompletionInfo ci2 : completions) {
                            if (ci2 != null && ci2.getText() != null && ci2.getText().length() > 0) {
                                this.completionInfo[j] = ci2;
                                j++;
                            }
                        }
                    } else {
                        this.completionInfo = null;
                        this.candidatesView.setListOfWords(null, null);
                        setCandidatesViewShown(false);
                    }
                } else {
                    this.completionInfo = completions;
                }
                if (isFullscreenMode()) {
                    List<CharSequence> completionList = new ArrayList<>();
                    if (this.completionInfo != null) {
                        for (int i = 0; i < this.completionInfo.length; i++) {
                            CompletionInfo ci3 = this.completionInfo[i];
                            if (ci3 != null) {
                                completionList.add(ci3.getText());
                            }
                        }
                    }
                    this.candidatesView.setListOfWords(completionList, null);
                    setCandidatesViewShown(true);
                    return;
                }
                return;
            }
            this.candidatesView.setListOfWords(null, null);
            setCandidatesViewShown(false);
        }
    }

    public void setCompletion(int index, CharSequence selectedText) {
        if (this.completionInfo != null && index >= 0 && index < this.completionInfo.length) {
            CompletionInfo ci = this.completionInfo[index];
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) {
                ic.commitCompletion(ci);
            }
        }
    }

    @Override // android.inputmethodservice.InputMethodService
    public boolean onEvaluateInputViewShown() {
        if (this.core.getSettingBool(92)) {
            return true;
        }
        return (this.speechRecognizer != null && this.speechRecognizer.isViewShowing()) || super.onEvaluateInputViewShown();
    }

    @Override // android.inputmethodservice.InputMethodService
    public boolean onEvaluateFullscreenMode() {
        if (!this.core.getSettingBool(75)) {
            return false;
        }
        if (this.swypeApp.isHoneycomb() || this.whichApp.equals(SPECIAL_APP_HANDLING_SAMSUNG_DIODICT)) {
            return false;
        }
        if (this.mCurrConfig.hardKeyboardHidden == 1) {
            if (this.speechRecognizer != null && this.speechRecognizer.isViewShowing()) {
                return isFullscreenMode();
            }
            return super.onEvaluateFullscreenMode();
        }
        return super.onEvaluateFullscreenMode();
    }

    @Override // android.inputmethodservice.InputMethodService
    public void updateFullscreenMode() {
        boolean oldFullscreenMode = isFullscreenMode();
        super.updateFullscreenMode();
        if (this.core.getSettingBool(75) && !oldFullscreenMode && oldFullscreenMode != isFullscreenMode()) {
            checkEditorShowsCompletions();
        }
    }

    public void showDialog(SwypeDialog dialog) {
        if (this.activeDialog != null) {
            if (!this.activeDialog.getDialog().isShowing()) {
                this.activeDialog.dismiss();
                this.activeDialog = null;
            } else {
                return;
            }
        }
        if (this.inputView != null) {
            this.activeDialog = dialog;
            this.activeDialog.show(this.inputView.getWindowToken());
        }
    }

    @Override // android.inputmethodservice.InputMethodService
    public boolean onShowInputRequested(int flags, boolean configChange) {
        InputConnection ic;
        boolean oemHandled = this.oemAction != null && this.oemAction.handleShowInputRequested(flags, configChange);
        boolean userRequested = (flags & 1) != 0;
        if (!oemHandled && !configChange && userRequested && this.core.getSettingBool(74) && !this.swypeApp.recentLanguageChange()) {
            long currentTS = SystemClock.uptimeMillis();
            boolean isSingleTap = false;
            boolean duplicateRequest = false;
            if (currentTS > this.mNextAllowed) {
                if (this.mTimeStampLastCallOnTap == 0) {
                    this.mTimeStampLastCallOnTap = currentTS;
                    isSingleTap = true;
                } else {
                    long currentMinusLastCall = currentTS - this.mTimeStampLastCallOnTap;
                    if ((this.swypeApp.isHoneycomb() || this.core.getSettingBool(70)) && ((isWorkingWithApp(SPECIAL_APP_HANDLING_ANDROID_BROWSER) || isWorkingWithApp(SPECIAL_APP_HANDLING_ANDROID_MMS)) && currentMinusLastCall < 1000)) {
                        this.mTimeStampLastCallOnTap = 0L;
                        duplicateRequest = true;
                    } else if (currentMinusLastCall < 667 && currentMinusLastCall > 2) {
                        this.mHandler.sendMessage(this.mHandler.obtainMessage(27));
                        this.mTimeStampLastCallOnTap = 0L;
                        this.mNextAllowed = Math.max(this.mNextAllowed, 150 + currentTS);
                    } else {
                        this.mTimeStampLastCallOnTap = currentTS;
                        isSingleTap = true;
                    }
                }
                if (isWorkingWithApp(SPECIAL_APP_HANDLING_ANDROID_BROWSER) && getEditorProperty(2) && (ic = getCurrentInputConnection()) != null) {
                    ExtractedTextRequest request = new ExtractedTextRequest();
                    ExtractedText eText = ic.getExtractedText(request, 0);
                    if (eText != null) {
                        int selStart = Math.min(eText.selectionStart, eText.selectionEnd);
                        int selEnd = Math.max(eText.selectionStart, eText.selectionEnd);
                        if (eText.startOffset == 0 && selStart == 0 && selEnd == eText.text.length()) {
                            isSingleTap = false;
                            this.mTimeStampLastCallOnTap = 0L;
                        }
                    }
                }
                if (!duplicateRequest && isSingleTap && getCurrentInputStarted() && !this.isChangingOrientation) {
                    performSingleTapDelayed();
                }
                this.mNextAllowed = Math.max(this.mNextAllowed, 30 + currentTS);
            }
        }
        boolean result = super.onShowInputRequested(flags, configChange);
        return result;
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$ArrayArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    private void showWrongScreenSizeMsg(ScreenDefinition screenDef) {
        StringBuffer msg = new StringBuffer("The Swype package you installed does not match the screen size of the device. ");
        msg.append("Please contact Swype about this issue. ");
        msg.append("Screen size:" + screenDef.getScreenWidth() + "x" + screenDef.getScreenHeight());
        Message m = this.mHandler.obtainMessage(11, new String[]{"Error", msg.toString()});
        this.mHandler.sendMessageDelayed(m, 5000L);
    }

    private void showSelf() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.performPrivateCommand(IMM_PRIV_COMMAND_RELAUNCH_SWYPE, null);
        }
    }

    @Override // com.swype.android.widget.HorizontalViewClickListener
    public void onHorizontalViewClicked(HorizontalChoiceViewContainer target, int index, CharSequence text) {
        if (!editorShowsCompletions() && (this.mImeEngineType != 0 || this.hasCandidates)) {
            this.swypeApp.getSwypeCore().onConversionCandidateSelect(index);
        } else if (target == this.candidatesView) {
            setCompletion(index, text);
        }
    }

    @Override // com.swype.android.widget.HorizontalViewClickListener
    public boolean onHorizontalViewLongPressed(HorizontalChoiceViewContainer target, int index) {
        if (editorShowsCompletions() || this.mImeEngineType == 0) {
            return false;
        }
        this.swypeApp.getSwypeCore().onConversionCandidateLongPressed(index);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dismissActiveDialog() {
        if (this.activeDialog != null && this.activeDialog.getDialog() != null && this.activeDialog.getDialog().isShowing()) {
            this.activeDialog.dismiss();
        }
        this.activeDialog = null;
    }

    private void performSingleTapDelayed() {
        this.mHandler.removeMessages(26);
        this.mHandler.sendEmptyMessageDelayed(26, 100L);
    }

    private void performSingleTap() {
        if (!onConverstionSelected()) {
            this.core.appSingleTap();
        }
    }

    private void performDoubleTap() {
        if (!onConverstionSelected() && isKeyboardShown()) {
            this.core.appDoubleTap();
            this.tsLastDoubleTap = SystemClock.uptimeMillis();
        }
    }

    private boolean onConverstionSelected() {
        if (this.mImeEngineType == 0) {
            return false;
        }
        int selectedComposingIndex = this.mSpellingTextManager.getTappedSegmentIndex();
        if (selectedComposingIndex < 0) {
            return false;
        }
        this.mHandler.removeMessages(29);
        this.mHandler.sendEmptyMessageDelayed(29, 200L);
        return true;
    }

    private void configureFontFakeBoldOption() {
        boolean isFakeBoldOff = this.swypeApp.getSwypeCore().getSettingBool(71, false);
        int fontFlags = this.currentScreenDef.getType().getFontFlags();
        if (isFakeBoldOff) {
            fontFlags &= -2;
        }
        this.swypeApp.setFontFlags(fontFlags);
    }

    private class LanguageIMEActivation implements Runnable {
        private int currentIMEType;
        private boolean isReset;

        private LanguageIMEActivation() {
        }

        void setLanguageType(byte newType) {
            if (newType != this.currentIMEType) {
                this.isReset = true;
                this.currentIMEType = newType;
            } else {
                this.isReset = false;
            }
        }

        @Override // java.lang.Runnable
        public void run() {
            if (this.isReset) {
                this.isReset = false;
                SwypeInputMethod.this.conversionCandidates.clear();
                SwypeInputMethod.this.updateLanguageIMEConversionArea();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateLanguageIMEConversionArea() {
        synchronized (this.hwclSync) {
            if (this.inputView != null) {
                if (this.conversionCandidates.size() == 0) {
                    this.candidatesView.setListOfWords(null, null);
                    if (this.isHWCLOff) {
                        setCandidatesViewShown(false);
                    } else if (this.isHWCLAutoHideEnabled && !this.mHandler.hasMessages(32)) {
                        this.mHandler.sendEmptyMessageDelayed(32, 1000L);
                    }
                } else {
                    resizeCandidateView();
                    this.candidatesView.setListOfWords(this.conversionCandidates, this.candidateProperties);
                    boolean isLocked = this.candidatesView.getChoiceView().isLocked();
                    if (!this.keyboardResizing) {
                        this.mHandler.removeMessages(32);
                        setCandidatesViewShown(!isLocked);
                    }
                }
            }
        }
    }

    @Override // com.swype.android.jni.SwypeCore.AppInterfaceCallback
    public void onActivateConversionIME(byte langType) {
        this.mImeEngineType = langType;
        if (this.mImeEngineType != 0) {
            this.isInEnglishInputMode = false;
        }
        createCandidateView();
        this.mLanguageIMEActivator.setLanguageType(langType);
        this.mHandler.post(this.mLanguageIMEActivator);
    }

    @Override // com.swype.android.jni.SwypeCore.IMEConversionCallback
    public boolean onUpdateSpellingText(String[] spelling, byte[] strSegmentStates) {
        if (spelling == null || spelling.length == 0) {
            this.mSpellingTextManager.clearSpellingText(getCurrentInputConnection(), true);
        }
        synchronized (this.hwclSync) {
            this.spellingStrings = spelling;
            this.spellingStringStates = strSegmentStates;
            if (this.inputView != null && this.spellingStrings != null && this.spellingStrings.length > 0) {
                return this.mSpellingTextManager.updateSpelling(getCurrentInputConnection(), this.spellingStrings, this.spellingStringStates);
            }
            return false;
        }
    }

    @Override // com.swype.android.jni.SwypeCore.IMEConversionCallback
    public boolean onSetComposingRegion(int start, int end) {
        return this.mSpellingTextManager.setComposingRegion(getCurrentInputConnection(), start, end);
    }

    @Override // com.swype.android.jni.SwypeCore.IMEConversionCallback
    public void onUpdateCandidates(String[] candidates, int[] properties) {
        Log.i(ConfigSetting.LOGTAG, "onUpdateCandidates: count=" + (candidates == null ? -1 : candidates.length) + " first=" + (candidates != null && candidates.length > 0 ? candidates[0] : "null") + " prop0=" + (properties != null && properties.length > 0 ? Integer.toHexString(properties[0]) : "none") + " candView=" + (this.candidatesView != null) + " editorShowsComp=" + editorShowsCompletions());
        synchronized (this.hwclSync) {
            if (this.candidatesView != null) {
                boolean oldIsAddWordQuery = this.candidatesView.isAddWordQuery;
                boolean oldIsTipShownInHWCL = this.candidatesView.isTipShownInHWCL;
                this.candidatesView.isAddWordQuery = HorizontalChoiceView.CandidateProperty.isAddWordList(properties);
                this.candidatesView.isTipShownInHWCL = HorizontalChoiceView.CandidateProperty.isTipShownInHWCLCheck(properties);
                if (editorShowsCompletions() && ((!oldIsAddWordQuery && !oldIsTipShownInHWCL) || (candidates != null && candidates.length != 0))) {
                    return;
                }
            } else if (editorShowsCompletions()) {
                return;
            }
            if (candidates != null && candidates.length > 0) {
                this.hasCandidates = true;
                this.conversionCandidates.clear();
                this.candidateProperties.clear();
                for (int i = 0; i < candidates.length; i++) {
                    if (i != 0 || 0 == 0) {
                        this.conversionCandidates.add(candidates[i]);
                    }
                }
                for (int i2 : properties) {
                    this.candidateProperties.add(Integer.valueOf(i2));
                }
                for (int i3 = 0; i3 < candidates.length - properties.length; i3++) {
                    this.candidateProperties.add(0);
                }
            } else {
                this.hasCandidates = false;
                this.conversionCandidates.clear();
                this.candidateProperties.clear();
            }
            this.mHandler.removeMessages(18);
            this.mHandler.sendEmptyMessage(18);
        }
    }

    @Override // com.swype.android.jni.SwypeCore.IMEConversionCallback
    public boolean hasMaximumSpellingSegmentReached() {
        if (this.mImeEngineType != 0) {
            return isMaxSpellingReached();
        }
        return false;
    }

    @Override // com.swype.android.jni.SwypeCore.IMEConversionCallback
    public int getDefaultCandidateIndex() {
        if (this.mImeEngineType != 0) {
            return getFirstCandidateIndex();
        }
        return -1;
    }

    private boolean isMaxSpellingReached() {
        return false;
    }

    private int getFirstCandidateIndex() {
        if (this.candidatesView.getChoiceView() != null) {
            return this.candidatesView.getChoiceView().getDefaultIndex();
        }
        return -1;
    }

    private void updateLanguageIMESpellingContents() {
        synchronized (this.hwclSync) {
            if (this.mImeEngineType > 0 && this.mImeEngineType != 0 && !this.isInEnglishInputMode && this.spellingStrings != null && this.spellingStrings.length > 0) {
                onUpdateSpellingText(this.spellingStrings, this.spellingStringStates);
                this.candidatesView.setListOfWords(this.conversionCandidates, null);
            }
        }
    }

    private void createCandidateView() {
        if (this.candidatesView == null && this.inputView != null) {
            this.candidatesView = (HorizontalChoiceViewContainer) getLayoutInflater().inflate(R.layout.horizontalchoiceview, (ViewGroup) null);
            hideCandidateView(false);
            int containerWidth = getScreenDefinition().getScreenWidth();
            int width = containerWidth;
            int choiceListOffsetX = 0;
            if (this.inputView != null) {
                width = this.inputView.getKbBoundingWidth();
                if (this.inputView.getWingBackgroundTransparent()) {
                    containerWidth = width;
                }
                choiceListOffsetX = this.inputView.getKeyboardOffsetX();
            }
            this.candidatesView.initViews(this, width, containerWidth, choiceListOffsetX, this.core);
        }
    }

    public void resizeCandidateView() {
        if (this.candidatesView != null && this.inputView != null) {
            int width = this.inputView.getKbBoundingWidth();
            int keyboardOffset = this.inputView.getKeyboardOffsetX();
            int containerWidth = getScreenDefinition().getScreenWidth();
            if (containerWidth > width) {
                if (this.configKeyboardIsMovable) {
                    keyboardOffset -= this.inputView.getWingWidth();
                }
                if (this.inputView.getWingBackgroundTransparent() || this.inputView.hasMovableWings() || this.inputView.hasMovableWingsDyn()) {
                    containerWidth = width;
                }
            }
            this.candidatesView.setChoiceListWidth(width);
            this.candidatesView.setChoiceListOffsetX(keyboardOffset);
            this.candidatesView.setContainerWidth(containerWidth);
            this.candidatesView.requestLayout();
        }
    }

    private int getCandidateViewHeight() {
        switch (this.mImeEngineType) {
            case 1:
            case 2:
            case 3:
                if (this.candidatesView.isShown()) {
                    return this.candidatesView.getHeight();
                }
            default:
                return 0;
        }
    }

    private String getSelectedText() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ExtractedTextRequest request = new ExtractedTextRequest();
            ExtractedText eText = ic.getExtractedText(request, 0);
            if (eText != null) {
                int start = eText.selectionStart + eText.startOffset;
                int end = eText.selectionEnd + eText.startOffset;
                int real_start = Math.min(start, end);
                int real_end = Math.max(end, start);
                return eText.text.subSequence(real_start, real_end).toString();
            }
        }
        return null;
    }

    private void launchPkgActivityView(String packageName, Uri uri) {
        if (packageName != null) {
            Intent intent = new Intent("android.intent.action.VIEW", uri);
            List<ResolveInfo> list = getPackageManager().queryIntentActivities(intent, 65536);
            for (ResolveInfo info : list) {
                if (packageName.equals(info.activityInfo.packageName)) {
                    intent.setClassName(packageName, info.activityInfo.name);
                    intent.setFlags(268435456);
                    try {
                        startActivity(intent);
                        return;
                    } catch (Exception ex) {
                        Log.e(ConfigSetting.LOGTAG, packageName, ex);
                        return;
                    }
                }
            }
        }
    }

    private void launchPkgActivitySearch(String packageName, Uri uri) {
        if (packageName != null) {
            Intent intent = new Intent("android.intent.action.SEARCH", uri);
            List<ResolveInfo> list = getPackageManager().queryIntentActivities(intent, 65536);
            for (ResolveInfo info : list) {
                if (packageName.equals(info.activityInfo.packageName)) {
                    intent.setClassName(packageName, info.activityInfo.name);
                    intent.setFlags(268435456);
                    try {
                        startActivity(intent);
                        return;
                    } catch (Exception ex) {
                        Log.e(ConfigSetting.LOGTAG, packageName, ex);
                        return;
                    }
                }
            }
        }
    }

    private void launchActivitySend(String activityName, String message) {
        Intent intent = new Intent("android.intent.action.SEND");
        intent.setType("text/plain");
        List<ResolveInfo> list = getPackageManager().queryIntentActivities(intent, 0);
        ComponentName componentName = getComponentName(list, activityName);
        if (componentName != null) {
            intent.putExtra("android.intent.extra.TEXT", message);
            intent.setComponent(componentName);
            intent.setFlags(335544320);
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException ex) {
                Log.e(ConfigSetting.LOGTAG, componentName.flattenToString(), ex);
            }
        }
    }

    private static ComponentName getComponentName(List<ResolveInfo> list, String activityName) {
        for (ResolveInfo resolveInfo : list) {
            ActivityInfo activityInfo = resolveInfo.activityInfo;
            Log.d("JEM", "Activities! " + activityInfo.name);
            if (activityName.equals(activityInfo.name)) {
                return new ComponentName(activityInfo.applicationInfo.packageName, activityName);
            }
        }
        return null;
    }

    protected void launchFullHelp() {
        Intent intent = new Intent(getBaseContext(), (Class<?>) HelpActivity.class);
        intent.setFlags(335544320);
        startActivity(intent);
    }

    protected void showTipDialog(String htmlText) {
        this.isHelpShowing = true;
        TipDialog tipDialog = new TipDialog(htmlText);
        tipDialog.createDialog(this.swypeApp);
        showDialog(tipDialog);
    }

    protected boolean isKeyboardShown() {
        return getInputView() != null && getInputView().isShown();
    }

    private boolean editorNoPredictiveTap() {
        return this.propertyBitSet.get(10) || this.propertyBitSet.get(12) || this.propertyBitSet.get(11);
    }

    private boolean editorShowsCompletions() {
        if (this.mImeEngineType != 0) {
            return false;
        }
        if (this.candidatesView != null) {
            return this.propertyBitSet.get(9) && isFullscreenMode() && !this.candidatesView.isAddWordQuery && !this.candidatesView.isTipShownInHWCL;
        }
        return this.propertyBitSet.get(9) && isFullscreenMode();
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$ArrayArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public boolean onKeyFromCore(int key, int vkc, int type, int touchId, int x, int y) {
        Message msg = this.mHandler.obtainMessage(34, new int[]{key, vkc, type, touchId, x, y});
        this.mHandler.sendMessage(msg);
        return false;
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public boolean onHighlight(int level, int key, int left, int top, int right, int bottom) {
        if (this.inputView != null) {
            return this.inputView.onHighlight(level, key, left, top, right, bottom);
        }
        return false;
    }

    public void propagateVkcToCore(int vkc, boolean isPhysicalPress) {
        this.core.propagateVkc(vkc, isPhysicalPress);
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void showNavigationBar() {
        updateNavigationBarVisiblity(0);
    }

    @Override // com.swype.android.jni.SwypeCore.InputWindowCallback
    public void hideNavigationBar() {
        updateNavigationBarVisiblity(8);
    }

    private void updateNavigationBarVisiblity(int visibility) {
        Message msg = this.mHandler.obtainMessage(36);
        msg.arg1 = visibility;
        this.mHandler.sendMessage(msg);
    }

    private void checkEditorShowsCompletions() {
        synchronized (this.hwclSync) {
            if (editorShowsCompletions()) {
                this.hasCandidates = true;
                this.conversionCandidates.clear();
                this.candidateProperties.clear();
                this.mHandler.removeMessages(18);
                this.mHandler.sendEmptyMessage(18);
            }
        }
    }

    public boolean isKeyboardViewActive() {
        return !this.speechRecognizer.isViewShowing();
    }
}
