package com.neoswype.keyboard.ime

import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.text.InputType
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.neoswype.keyboard.NeoSwypeApp
import com.neoswype.keyboard.R
import com.neoswype.keyboard.data.AddWordResult
import com.neoswype.keyboard.data.KeyboardSettings
import com.neoswype.keyboard.engine.Candidate
import com.neoswype.keyboard.engine.Point2D
import com.neoswype.keyboard.engine.SwipeGeometry
import com.neoswype.keyboard.engine.VietnameseDiacritics
import com.neoswype.keyboard.keyboard.KeyAction
import com.neoswype.keyboard.keyboard.KeyboardLayoutMode
import com.neoswype.keyboard.keyboard.ShiftState
import com.neoswype.keyboard.ui.keyboard.EnterActionType
import com.neoswype.keyboard.ui.keyboard.KeyboardUiState
import com.neoswype.keyboard.ui.keyboard.NeoSwypeKeyboardRoot
import com.neoswype.keyboard.ui.settings.SettingsActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NeoSwypeImeService : InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val app: NeoSwypeApp get() = application as NeoSwypeApp
    private val uiState = MutableStateFlow(KeyboardUiState())

    private var composingBuffer = StringBuilder()
    private var lastCommittedWord: String? = null
    private var lastWordWasSwiped: Boolean = false
    private var lastShiftTapTimeMs: Long = 0L
    private var currentImeOptions: Int = 0
    private var bannerJob: Job? = null

    private var vibrator: Vibrator? = null
    private var audioManager: AudioManager? = null

    override fun onCreate() {
        super.onCreate()
        savedStateController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

        audioManager = getSystemService(AudioManager::class.java)
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Vibrator::class.java)
        }

        serviceScope.launch {
            app.settingsRepository.settingsFlow.collect { settings ->
                uiState.update { it.copy(settings = settings) }
            }
        }
    }

    override fun onCreateInputView(): View {
        // Attach Lifecycle/SavedState/ViewModelStore owners to the IME DecorView
        window?.window?.decorView?.let { decor ->
            decor.setViewTreeLifecycleOwner(this)
            decor.setViewTreeViewModelStoreOwner(this)
            decor.setViewTreeSavedStateRegistryOwner(this)
        }

        lifecycleRegistry.currentState = Lifecycle.State.RESUMED

        return ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setViewTreeLifecycleOwner(this@NeoSwypeImeService)
            setViewTreeViewModelStoreOwner(this@NeoSwypeImeService)
            setViewTreeSavedStateRegistryOwner(this@NeoSwypeImeService)
            setContent {
                val state by uiState.collectAsState()
                NeoSwypeKeyboardRoot(
                    state = state,
                    onKeyAction = ::handleKeyAction,
                    onSwipeComplete = ::handleSwipeComplete,
                    onCandidateClick = ::handleCandidateClick,
                    onHapticTick = ::performKeyFeedback
                )
            }
        }
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        resetComposingState()
        currentImeOptions = info?.imeOptions ?: 0

        val inputClass = (info?.inputType ?: 0) and InputType.TYPE_MASK_CLASS
        val initialLayout = when (inputClass) {
            InputType.TYPE_CLASS_NUMBER, InputType.TYPE_CLASS_PHONE -> KeyboardLayoutMode.NUMPAD
            else -> KeyboardLayoutMode.ALPHABET
        }

        val actionType = when (currentImeOptions and EditorInfo.IME_MASK_ACTION) {
            EditorInfo.IME_ACTION_SEARCH -> EnterActionType.SEARCH
            EditorInfo.IME_ACTION_SEND -> EnterActionType.SEND
            EditorInfo.IME_ACTION_GO -> EnterActionType.GO
            EditorInfo.IME_ACTION_DONE -> EnterActionType.DONE
            EditorInfo.IME_ACTION_NEXT -> EnterActionType.NEXT
            else -> EnterActionType.NEWLINE
        }

        uiState.update {
            it.copy(
                layoutMode = initialLayout,
                enterActionType = actionType,
                candidates = emptyList(),
                statusBanner = null
            )
        }
        updateAutoCapitalization()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        commitComposingBuffer(showAddPromptIfUnknown = false)
        resetComposingState()
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onWindowShown() {
        super.onWindowShown()
        if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
            lifecycleRegistry.currentState = Lifecycle.State.RESUMED
        }
    }

    override fun onWindowHidden() {
        super.onWindowHidden()
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            lifecycleRegistry.currentState = Lifecycle.State.STARTED
        }
    }

    override fun onDestroy() {
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        store.clear()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun resetComposingState() {
        composingBuffer.setLength(0)
        lastCommittedWord = null
        lastWordWasSwiped = false
    }

    private fun performKeyFeedback() {
        val settings = uiState.value.settings
        if (settings.hapticFeedbackEnabled) {
            val vib = vibrator
            if (vib != null && vib.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    vib.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
                } else {
                    vib.vibrate(VibrationEffect.createOneShot(14L, VibrationEffect.DEFAULT_AMPLITUDE))
                }
            }
        }
        if (settings.soundEffectsEnabled) {
            audioManager?.playSoundEffect(AudioManager.FX_KEY_CLICK, 0.4f)
        }
    }

    private fun handleKeyAction(action: KeyAction) {
        val ic = currentInputConnection
        when (action) {
            is KeyAction.Character -> handleCharacterInput(action.char)
            is KeyAction.VietnameseTone -> handleVietnameseTone(action.tone)
            is KeyAction.VietnameseModifier -> handleVietnameseModifier(action.modifier)
            is KeyAction.Shift -> handleShiftPress()
            is KeyAction.Backspace -> handleBackspace()
            is KeyAction.Space -> handleSpace()
            is KeyAction.Enter -> handleEnter()
            is KeyAction.SwitchToSymbols -> {
                commitComposingBuffer(showAddPromptIfUnknown = false)
                uiState.update { it.copy(layoutMode = KeyboardLayoutMode.SYMBOLS_1) }
            }
            is KeyAction.SwitchToSymbols2 -> {
                uiState.update { it.copy(layoutMode = KeyboardLayoutMode.SYMBOLS_2) }
            }
            is KeyAction.SwitchToAlphabet -> {
                uiState.update { it.copy(layoutMode = KeyboardLayoutMode.ALPHABET) }
                updateAutoCapitalization()
            }
            is KeyAction.SwitchToEdit -> {
                commitComposingBuffer(showAddPromptIfUnknown = false)
                uiState.update { it.copy(layoutMode = KeyboardLayoutMode.EDIT) }
            }
            is KeyAction.SwitchLanguage -> {
                commitComposingBuffer(showAddPromptIfUnknown = false)
                val nextLang = uiState.value.settings.language.toggle()
                serviceScope.launch {
                    app.settingsRepository.setLanguage(nextLang)
                }
                showTemporaryBanner(nextLang.displayName)
            }
            is KeyAction.OpenSettings -> {
                val intent = Intent(this, SettingsActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(intent)
            }
            is KeyAction.ShowImePicker -> {
                getSystemService(InputMethodManager::class.java)?.showInputMethodPicker()
            }
            is KeyAction.MoveLeft -> sendKeyDownUp(KeyEvent.KEYCODE_DPAD_LEFT)
            is KeyAction.MoveRight -> sendKeyDownUp(KeyEvent.KEYCODE_DPAD_RIGHT)
            is KeyAction.MoveUp -> sendKeyDownUp(KeyEvent.KEYCODE_DPAD_UP)
            is KeyAction.MoveDown -> sendKeyDownUp(KeyEvent.KEYCODE_DPAD_DOWN)
            is KeyAction.MoveHome -> sendKeyDownUp(KeyEvent.KEYCODE_MOVE_HOME)
            is KeyAction.MoveEnd -> sendKeyDownUp(KeyEvent.KEYCODE_MOVE_END)
            is KeyAction.SelectAll -> ic?.performContextMenuAction(android.R.id.selectAll)
            is KeyAction.Copy -> ic?.performContextMenuAction(android.R.id.copy)
            is KeyAction.Cut -> ic?.performContextMenuAction(android.R.id.cut)
            is KeyAction.Paste -> ic?.performContextMenuAction(android.R.id.paste)
        }
    }

    private fun handleCharacterInput(rawText: String) {
        val ic = currentInputConnection ?: return
        val state = uiState.value
        val text = if (rawText.length == 1 && rawText[0].isLetter() && state.shiftState != ShiftState.OFF) {
            rawText.uppercase()
        } else {
            rawText
        }

        val isWordChar = text.length == 1 && (text[0].isLetter() || text[0] == '\'')
        if (isWordChar && state.layoutMode == KeyboardLayoutMode.ALPHABET) {
            // If the previous word was swiped and auto-space is enabled, insert a space first
            if (lastWordWasSwiped && composingBuffer.isEmpty() && state.settings.autoSpaceEnabled) {
                val before = ic.getTextBeforeCursor(1, 0)
                if (!before.isNullOrEmpty() && !before[0].isWhitespace()) {
                    ic.commitText(" ", 1)
                }
            }
            lastWordWasSwiped = false
            composingBuffer.append(text)
            ic.setComposingText(composingBuffer.toString(), 1)
            refreshTapSuggestions()
        } else {
            // Punctuation or digit
            val finishedWord = commitComposingBuffer(showAddPromptIfUnknown = false)
            // Smart punctuation: if user just swiped a word and taps punctuation, no extra space needed
            lastWordWasSwiped = false
            ic.commitText(text, 1)
            if (finishedWord != null) {
                lastCommittedWord = finishedWord
            }
            uiState.update { it.copy(candidates = emptyList()) }
        }

        if (state.shiftState == ShiftState.ONCE) {
            uiState.update { it.copy(shiftState = ShiftState.OFF) }
        }
    }

    private fun handleVietnameseTone(tone: VietnameseDiacritics.Tone) {
        val ic = currentInputConnection ?: return
        if (composingBuffer.isNotEmpty()) {
            val updated = VietnameseDiacritics.applyTone(composingBuffer.toString(), tone)
            if (updated != null) {
                composingBuffer.setLength(0)
                composingBuffer.append(updated)
                ic.setComposingText(updated, 1)
                refreshTapSuggestions()
                return
            }
        }
        // Fallback: if cursor is right after a committed word (e.g. after swiping), modify that word!
        val before = ic.getTextBeforeCursor(24, 0)?.toString() ?: return
        val trailingWord = extractTrailingWord(before) ?: return
        val updated = VietnameseDiacritics.applyTone(trailingWord, tone) ?: return
        ic.beginBatchEdit()
        ic.deleteSurroundingText(trailingWord.length, 0)
        ic.commitText(updated, 1)
        ic.endBatchEdit()
        lastCommittedWord = updated
    }

    private fun handleVietnameseModifier(modifier: VietnameseDiacritics.VowelModifier) {
        val ic = currentInputConnection ?: return
        if (composingBuffer.isNotEmpty()) {
            val updated = VietnameseDiacritics.applyModifier(composingBuffer.toString(), modifier)
            if (updated != null) {
                composingBuffer.setLength(0)
                composingBuffer.append(updated)
                ic.setComposingText(updated, 1)
                refreshTapSuggestions()
                return
            }
        }
        val before = ic.getTextBeforeCursor(24, 0)?.toString() ?: return
        val trailingWord = extractTrailingWord(before) ?: return
        val updated = VietnameseDiacritics.applyModifier(trailingWord, modifier) ?: return
        ic.beginBatchEdit()
        ic.deleteSurroundingText(trailingWord.length, 0)
        ic.commitText(updated, 1)
        ic.endBatchEdit()
        lastCommittedWord = updated
    }

    private fun handleShiftPress() {
        val now = System.currentTimeMillis()
        val cur = uiState.value.shiftState
        val next = when {
            cur == ShiftState.OFF -> ShiftState.ONCE
            cur == ShiftState.ONCE && (now - lastShiftTapTimeMs) < 350L -> ShiftState.CAPS_LOCK
            else -> ShiftState.OFF
        }
        lastShiftTapTimeMs = now
        uiState.update { it.copy(shiftState = next) }
    }

    private fun handleBackspace() {
        val ic = currentInputConnection ?: return
        if (composingBuffer.isNotEmpty()) {
            composingBuffer.deleteCharAt(composingBuffer.length - 1)
            if (composingBuffer.isEmpty()) {
                ic.setComposingText("", 1)
                ic.finishComposingText()
                uiState.update { it.copy(candidates = emptyList()) }
            } else {
                ic.setComposingText(composingBuffer.toString(), 1)
                refreshTapSuggestions()
            }
            updateAutoCapitalization()
            return
        }

        // Swype signature behavior: pressing Backspace right after a swiped word deletes the whole word
        val swipedWord = lastCommittedWord
        if (lastWordWasSwiped && !swipedWord.isNullOrEmpty()) {
            val before = ic.getTextBeforeCursor(swipedWord.length + 1, 0)?.toString()
            if (before != null && before.endsWith(swipedWord)) {
                ic.deleteSurroundingText(swipedWord.length, 0)
                lastCommittedWord = null
                lastWordWasSwiped = false
                uiState.update { it.copy(candidates = emptyList()) }
                updateAutoCapitalization()
                return
            }
        }

        lastWordWasSwiped = false
        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            ic.commitText("", 1)
        } else {
            ic.deleteSurroundingText(1, 0)
        }
        uiState.update { it.copy(candidates = emptyList()) }
        updateAutoCapitalization()
    }

    private fun handleSpace() {
        val ic = currentInputConnection ?: return
        val committed = commitComposingBuffer(showAddPromptIfUnknown = true)
        lastWordWasSwiped = false
        ic.commitText(" ", 1)
        updateAutoCapitalization()

        if (committed != null) {
            lastCommittedWord = committed
        } else {
            uiState.update { it.copy(candidates = emptyList()) }
        }
    }

    private fun handleEnter() {
        val ic = currentInputConnection ?: return
        commitComposingBuffer(showAddPromptIfUnknown = false)
        lastWordWasSwiped = false
        uiState.update { it.copy(candidates = emptyList()) }

        val action = currentImeOptions and EditorInfo.IME_MASK_ACTION
        val noEnterAction = (currentImeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
        if (!noEnterAction && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(action)
        } else {
            ic.commitText("\n", 1)
        }
        updateAutoCapitalization()
    }

    private fun handleSwipeComplete(trace: List<Point2D>, geometry: SwipeGeometry) {
        val ic = currentInputConnection ?: return
        val state = uiState.value

        // Finish any pending tap word first
        if (composingBuffer.isNotEmpty()) {
            commitComposingBuffer(showAddPromptIfUnknown = false)
        }

        val candidates = app.dictionaryEngine.decodeSwipe(
            rawTrace = trace,
            geometry = geometry,
            language = state.settings.language,
            capitalizeFirst = state.shiftState == ShiftState.ONCE,
            allCaps = state.shiftState == ShiftState.CAPS_LOCK
        )
        if (candidates.isEmpty()) return

        val topWord = candidates.first().word

        // Auto-space before inserting swiped word if needed
        if (state.settings.autoSpaceEnabled) {
            val before = ic.getTextBeforeCursor(1, 0)
            if (!before.isNullOrEmpty() && !before[0].isWhitespace() && before[0] !in "([\"'“‘") {
                ic.commitText(" ", 1)
            }
        }

        ic.commitText(topWord, 1)
        lastCommittedWord = topWord
        lastWordWasSwiped = true

        if (state.shiftState == ShiftState.ONCE) {
            uiState.update { it.copy(shiftState = ShiftState.OFF) }
        }

        uiState.update { it.copy(candidates = candidates) }
    }

    private fun handleCandidateClick(candidate: Candidate) {
        val ic = currentInputConnection ?: return
        val state = uiState.value

        // 1. Add word to personal dictionary prompt
        if (candidate.isAddWordPrompt) {
            val wordToAdd = candidate.targetWordToAdd ?: return
            val res = app.userDictionaryRepository.addWord(wordToAdd) { w ->
                app.dictionaryEngine.isInSystemDictionary(w, state.settings.language)
            }
            val message = when (res) {
                AddWordResult.ADDED -> getString(R.string.word_added_to_dictionary, wordToAdd)
                AddWordResult.ALREADY_IN_SYSTEM_DICTIONARY -> getString(R.string.word_exists_in_dictionary, wordToAdd)
                AddWordResult.ALREADY_IN_PERSONAL_DICTIONARY -> getString(R.string.word_exists_in_personal_dictionary, wordToAdd)
                AddWordResult.INVALID -> null
            }
            uiState.update { it.copy(candidates = emptyList()) }
            if (message != null) {
                showTemporaryBanner(message)
            }
            return
        }

        // 2. Next-word prediction tap -> insert word + space
        if (candidate.isNextWordPrediction) {
            val before = ic.getTextBeforeCursor(1, 0)
            if (!before.isNullOrEmpty() && !before[0].isWhitespace()) {
                ic.commitText(" ", 1)
            }
            ic.commitText(candidate.word + if (state.settings.autoSpaceEnabled) " " else "", 1)
            lastCommittedWord = candidate.word
            lastWordWasSwiped = false
            val next = app.dictionaryEngine.nextWordPredictions(candidate.word, state.settings.language)
            uiState.update { it.copy(candidates = next) }
            return
        }

        // 3. Replacing current composing word
        if (composingBuffer.isNotEmpty()) {
            ic.commitText(candidate.word + if (state.settings.autoSpaceEnabled) " " else "", 1)
            composingBuffer.setLength(0)
            lastCommittedWord = candidate.word
            lastWordWasSwiped = false
            val next = app.dictionaryEngine.nextWordPredictions(candidate.word, state.settings.language)
            uiState.update { it.copy(candidates = next) }
            updateAutoCapitalization()
            return
        }

        // 4. Replacing the last swiped/committed word
        val prev = lastCommittedWord
        if (!prev.isNullOrEmpty()) {
            val before = ic.getTextBeforeCursor(prev.length + 1, 0)?.toString()
            if (before != null && before.endsWith(prev)) {
                ic.beginBatchEdit()
                ic.deleteSurroundingText(prev.length, 0)
                ic.commitText(candidate.word, 1)
                ic.endBatchEdit()
                lastCommittedWord = candidate.word
                val next = app.dictionaryEngine.nextWordPredictions(candidate.word, state.settings.language)
                uiState.update { it.copy(candidates = next) }
                return
            }
        }

        ic.commitText(candidate.word, 1)
        lastCommittedWord = candidate.word
    }

    private fun commitComposingBuffer(showAddPromptIfUnknown: Boolean): String? {
        val ic = currentInputConnection ?: return null
        if (composingBuffer.isEmpty()) return null
        val word = composingBuffer.toString()
        ic.finishComposingText()
        composingBuffer.setLength(0)

        val lang = uiState.value.settings.language
        if (showAddPromptIfUnknown && word.length >= 2 && word.all { it.isLetter() } &&
            !app.dictionaryEngine.isKnownWord(word, lang)
        ) {
            val promptLabel = getString(R.string.add_to_dictionary, word)
            uiState.update {
                it.copy(
                    candidates = listOf(
                        Candidate(
                            word = promptLabel,
                            isDefault = true,
                            isAddWordPrompt = true,
                            targetWordToAdd = word
                        )
                    )
                )
            }
        } else if (showAddPromptIfUnknown) {
            val nwp = app.dictionaryEngine.nextWordPredictions(word, lang)
            uiState.update { it.copy(candidates = nwp) }
        }
        return word
    }

    private fun refreshTapSuggestions() {
        val state = uiState.value
        if (!state.settings.wordSuggestionsEnabled) return
        val suggestions = app.dictionaryEngine.suggestForTap(
            composingWord = composingBuffer.toString(),
            language = state.settings.language
        )
        uiState.update { it.copy(candidates = suggestions) }
    }

    private fun updateAutoCapitalization() {
        val state = uiState.value
        if (!state.settings.autoCapsEnabled || state.shiftState == ShiftState.CAPS_LOCK) return
        if (state.layoutMode != KeyboardLayoutMode.ALPHABET) return
        val ic = currentInputConnection ?: return
        val info = currentInputEditorInfo ?: return
        val caps = ic.getCursorCapsMode(info.inputType)
        val shouldCap = caps != 0
        uiState.update {
            if (it.shiftState == ShiftState.CAPS_LOCK) it
            else it.copy(shiftState = if (shouldCap) ShiftState.ONCE else ShiftState.OFF)
        }
    }

    private fun showTemporaryBanner(message: String) {
        bannerJob?.cancel()
        uiState.update { it.copy(statusBanner = message) }
        bannerJob = serviceScope.launch {
            delay(1600L)
            uiState.update { it.copy(statusBanner = null) }
        }
    }

    private fun sendKeyDownUp(keyCode: Int) {
        val ic = currentInputConnection ?: return
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }

    private fun extractTrailingWord(text: String): String? {
        var i = text.length - 1
        while (i >= 0 && text[i].isLetter()) {
            i--
        }
        val word = text.substring(i + 1)
        return word.ifEmpty { null }
    }
}
