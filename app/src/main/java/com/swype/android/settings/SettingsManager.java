package com.swype.android.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import com.swype.android.jni.SwypeCore;

/* JADX INFO: loaded from: classes.dex */
public class SettingsManager {
    static final /* synthetic */ boolean $assertionsDisabled;
    private final Context context;
    private final SwypeCore core;

    static {
        $assertionsDisabled = !SettingsManager.class.desiredAssertionStatus();
    }

    public SettingsManager(Context ctx, SwypeCore core) {
        this.context = ctx.getApplicationContext();
        this.core = core;
    }

    public boolean loadSettings() {
        int numValues = Key.values().length;
        int[] settings = this.core.loadSettings(numValues);
        if (settings == null || settings.length != numValues) {
            return false;
        }
        storePreferences(settings);
        return true;
    }

    public void saveSettings() {
        this.core.saveSettings(loadPreferences());
    }

    public int getIntValueByKey(String key) {
        SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(this.context);
        try {
            Key prefKey = Key.valueOf(key);
            return prefKey.getInt(sp, 0);
        } catch (IllegalArgumentException e) {
            return 0;
        }
    }

    private int[] loadPreferences() {
        SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(this.context);
        int[] values = new int[Key.values().length];
        values[Key.enableAudioFeedback.index] = !Key.enableAudioFeedback.getBoolean(sp, true) ? 1 : 0;
        values[Key.wordCompletion.index] = Key.wordCompletion.getBoolean(sp, false) ? 1 : 0;
        values[Key.enableRubbing.index] = Key.enableRubbing.getBoolean(sp, false) ? 1 : 0;
        values[Key.enableTipIndicator.index] = Key.enableTipIndicator.getBoolean(sp, false) ? 1 : 0;
        values[Key.showBlueChars.index] = Key.showBlueChars.getBoolean(sp, false) ? 1 : 0;
        values[Key.trackStats.index] = Key.trackStats.getBoolean(sp, false) ? 1 : 0;
        values[Key.useSwypeTapLayout.index] = Key.useSwypeTapLayout.getBoolean(sp, false) ? 1 : 0;
        values[Key.displayTraceBool.index] = Key.displayTraceBool.getBoolean(sp, false) ? 1 : 0;
        values[Key.autoSpaceCheck.index] = Key.autoSpaceCheck.getBoolean(sp, false) ? 1 : 0;
        values[Key.showWCW.index] = Key.showWCW.getInt(sp, 0);
        values[Key.z1Operation.index] = Key.z1Operation.getInt(sp, 0);
        values[Key.defaultWordTimeout.index] = Key.defaultWordTimeout.getInt(sp, 0);
        values[Key.enableAutoCaps.index] = Key.enableAutoCaps.getBoolean(sp, false) ? 1 : 0;
        values[Key.enableHapticFeedback.index] = Key.enableHapticFeedback.getBoolean(sp, false) ? 1 : 0;
        values[Key.activeDisplay.index] = Integer.parseInt(Key.activeDisplay.getString(sp, "0"));
        values[Key.wordSuggestionMaster.index] = Key.wordSuggestionMaster.getBoolean(sp, true) ? 1 : 0;
        values[Key.autoCorrection.index] = Key.autoCorrection.getBoolean(sp, true) ? 1 : 0;
        values[Key.showSuggestedWordNonMGD.index] = Key.showSuggestedWordNonMGD.getBoolean(sp, true) ? 1 : 0;
        values[Key.showSuggestedWordMGD.index] = Key.showSuggestedWordMGD.getBoolean(sp, true) ? 1 : 0;
        values[Key.z1OperationDefault.index] = Key.z1OperationDefault.getInt(sp, 0);
        values[Key.showToastTips.index] = Key.showToastTips.getBoolean(sp, true) ? 1 : 0;
        values[Key.nextWordPrediction.index] = Key.nextWordPrediction.getBoolean(sp, true) ? 1 : 0;
        values[Key.showNavigationBar.index] = Key.showNavigationBar.getBoolean(sp, false) ? 1 : 0;
        return values;
    }

    private void storePreferences(int[] values) {
        if (!$assertionsDisabled && values.length != Key.values().length) {
            throw new AssertionError();
        }
        SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(this.context);
        SharedPreferences.Editor editor = sp.edit();
        Key.enableAudioFeedback.putBoolean(editor, values[Key.enableAudioFeedback.index] == 0);
        Key.wordCompletion.putBoolean(editor, values[Key.wordCompletion.index] != 0);
        Key.enableRubbing.putBoolean(editor, values[Key.enableRubbing.index] != 0);
        Key.enableTipIndicator.putBoolean(editor, values[Key.enableTipIndicator.index] != 0);
        Key.showBlueChars.putBoolean(editor, values[Key.showBlueChars.index] != 0);
        Key.trackStats.putBoolean(editor, values[Key.trackStats.index] != 0);
        Key.useSwypeTapLayout.putBoolean(editor, values[Key.useSwypeTapLayout.index] != 0);
        Key.displayTraceBool.putBoolean(editor, values[Key.displayTraceBool.index] != 0);
        Key.autoSpaceCheck.putBoolean(editor, values[Key.autoSpaceCheck.index] != 0);
        Key.showWCW.putInt(editor, values[Key.showWCW.index]);
        Key.z1Operation.putInt(editor, values[Key.z1Operation.index]);
        Key.defaultWordTimeout.putInt(editor, values[Key.defaultWordTimeout.index]);
        Key.enableAutoCaps.putBoolean(editor, values[Key.enableAutoCaps.index] != 0);
        Key.enableHapticFeedback.putBoolean(editor, values[Key.enableHapticFeedback.index] != 0);
        Key.activeDisplay.putString(editor, Integer.toHexString(values[Key.activeDisplay.index]));
        Key.wordSuggestionMaster.putBoolean(editor, values[Key.wordSuggestionMaster.index] != 0);
        Key.autoCorrection.putBoolean(editor, values[Key.autoCorrection.index] != 0);
        Key.showSuggestedWordNonMGD.putBoolean(editor, values[Key.showSuggestedWordNonMGD.index] != 0);
        Key.showSuggestedWordMGD.putBoolean(editor, values[Key.showSuggestedWordMGD.index] != 0);
        Key.z1OperationDefault.putInt(editor, values[Key.z1OperationDefault.index]);
        Key.showToastTips.putBoolean(editor, values[Key.showToastTips.index] != 0);
        Key.nextWordPrediction.putBoolean(editor, values[Key.nextWordPrediction.index] != 0);
        Key.showNavigationBar.putBoolean(editor, values[Key.showNavigationBar.index] != 0);
        editor.commit();
    }

    public enum Key {
        enableAudioFeedback(0, Boolean.TYPE),
        wordCompletion(1, Boolean.TYPE),
        enableRubbing(2, Boolean.TYPE),
        enableTipIndicator(3, Boolean.TYPE),
        showBlueChars(4, Boolean.TYPE),
        trackStats(5, Boolean.TYPE),
        useSwypeTapLayout(6, Boolean.TYPE),
        displayTraceBool(7, Boolean.TYPE),
        autoSpaceCheck(8, Boolean.TYPE),
        showWCW(9, Integer.TYPE),
        z1Operation(10, Integer.TYPE),
        defaultWordTimeout(11, Integer.TYPE),
        enableAutoCaps(12, Boolean.TYPE),
        enableHapticFeedback(13, Boolean.TYPE),
        activeDisplay(14, String.class),
        wordSuggestionMaster(15, Boolean.TYPE),
        autoCorrection(16, Boolean.TYPE),
        showSuggestedWordNonMGD(17, Boolean.TYPE),
        showSuggestedWordMGD(18, Boolean.TYPE),
        z1OperationDefault(19, Integer.TYPE),
        showToastTips(20, Boolean.TYPE),
        nextWordPrediction(21, Boolean.TYPE),
        showNavigationBar(22, Boolean.TYPE);

        protected final int index;
        private final Class<?> type;

        Key(int index, Class cls) {
            this.index = index;
            this.type = cls;
        }

        public boolean getBoolean(SharedPreferences sp, boolean defaultValue) {
            if (!isBoolean()) {
                throw new IllegalArgumentException();
            }
            return sp.getBoolean(name(), defaultValue);
        }

        public int getInt(SharedPreferences sp, int defaultValue) {
            if (!isInt()) {
                throw new IllegalArgumentException();
            }
            return sp.getInt(name(), defaultValue);
        }

        public String getString(SharedPreferences sp, String defaultValue) {
            if (!isString()) {
                throw new IllegalArgumentException();
            }
            return sp.getString(name(), defaultValue);
        }

        public void putBoolean(SharedPreferences.Editor editor, boolean value) {
            if (!isBoolean()) {
                throw new IllegalArgumentException();
            }
            editor.putBoolean(name(), value);
        }

        public void putInt(SharedPreferences.Editor editor, int value) {
            if (!isInt()) {
                throw new IllegalArgumentException();
            }
            editor.putInt(name(), value);
        }

        public void putString(SharedPreferences.Editor editor, String value) {
            if (!isString()) {
                throw new IllegalArgumentException();
            }
            editor.putString(name(), value);
        }

        public boolean isBoolean() {
            return this.type == Boolean.TYPE;
        }

        public boolean isInt() {
            return this.type == Integer.TYPE;
        }

        public boolean isString() {
            return this.type == String.class;
        }
    }
}
