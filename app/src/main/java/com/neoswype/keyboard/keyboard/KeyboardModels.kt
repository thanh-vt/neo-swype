package com.neoswype.keyboard.keyboard

import com.neoswype.keyboard.engine.VietnameseDiacritics

enum class KeyboardLayoutMode {
    ALPHABET,
    SYMBOLS_1,
    SYMBOLS_2,
    NUMPAD,
    EDIT
}

enum class ShiftState {
    OFF,
    ONCE,
    CAPS_LOCK
}

enum class KeyStyle {
    NORMAL,
    ACCENT,
    FUNCTION,
    ACTION,
    SPACE
}

sealed class KeyAction {
    data class Character(val char: String) : KeyAction()
    data class VietnameseTone(val tone: VietnameseDiacritics.Tone) : KeyAction()
    data class VietnameseModifier(val modifier: VietnameseDiacritics.VowelModifier) : KeyAction()
    data object Shift : KeyAction()
    data object Backspace : KeyAction()
    data object Space : KeyAction()
    data object Enter : KeyAction()
    data object SwitchToSymbols : KeyAction()
    data object SwitchToSymbols2 : KeyAction()
    data object SwitchToAlphabet : KeyAction()
    data object SwitchToEdit : KeyAction()
    data object SwitchLanguage : KeyAction()
    data object OpenSettings : KeyAction()
    data object ShowImePicker : KeyAction()
    data object MoveLeft : KeyAction()
    data object MoveRight : KeyAction()
    data object MoveUp : KeyAction()
    data object MoveDown : KeyAction()
    data object MoveHome : KeyAction()
    data object MoveEnd : KeyAction()
    data object SelectAll : KeyAction()
    data object Copy : KeyAction()
    data object Cut : KeyAction()
    data object Paste : KeyAction()
}

data class KeySpec(
    val id: String,
    val label: String,
    val secondaryLabel: String? = null,
    val action: KeyAction,
    val longPressAction: KeyAction? = null,
    val longPressVariants: List<String> = emptyList(),
    val weight: Float = 1f,
    val style: KeyStyle = KeyStyle.NORMAL,
    val swipeChar: Char? = null
)

data class KeyboardRow(
    val keys: List<KeySpec>,
    val horizontalPaddingFraction: Float = 0f
)
