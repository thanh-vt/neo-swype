package com.neoswype.keyboard.keyboard

import com.neoswype.keyboard.data.KeyboardLanguage
import com.neoswype.keyboard.engine.VietnameseDiacritics.Tone
import com.neoswype.keyboard.engine.VietnameseDiacritics.VowelModifier

object KeyboardLayouts {

    private fun letterKey(
        ch: Char,
        secondary: String? = null,
        longPressAction: KeyAction? = secondary?.let { KeyAction.Character(it) },
        variants: List<String> = emptyList()
    ): KeySpec = KeySpec(
        id = "key_$ch",
        label = ch.toString(),
        secondaryLabel = secondary,
        action = KeyAction.Character(ch.toString()),
        longPressAction = longPressAction,
        longPressVariants = variants,
        weight = 1f,
        style = KeyStyle.NORMAL,
        swipeChar = ch
    )

    /**
     * Exact 5-row Vietnamese layout faithful to Swype 3.26.92:
     * Row 1: dedicated Vietnamese tone marks & diacritics (with 1..0 on long press)
     * Row 2-4: QWERTY with secondary symbols & VI/EN toggle on Q long-press
     * Row 5: Swype/Edit menu, 123, comma, Space, period, Language globe, Enter
     */
    fun vietnameseAlphabet(): List<KeyboardRow> = listOf(
        // Row 1: Dedicated tone & diacritic keys (10 keys, digits 1..0 on long-press)
        KeyboardRow(
            keys = listOf(
                KeySpec("acc_acute", "´", "1", KeyAction.VietnameseTone(Tone.ACUTE), KeyAction.Character("1"), style = KeyStyle.ACCENT),
                KeySpec("acc_grave", "`", "2", KeyAction.VietnameseTone(Tone.GRAVE), KeyAction.Character("2"), style = KeyStyle.ACCENT),
                KeySpec("acc_hook", "ˀ", "3", KeyAction.VietnameseTone(Tone.HOOK), KeyAction.Character("3"), style = KeyStyle.ACCENT),
                KeySpec("acc_tilde", "~", "4", KeyAction.VietnameseTone(Tone.TILDE), KeyAction.Character("4"), style = KeyStyle.ACCENT),
                KeySpec("acc_dot", ".", "5", KeyAction.VietnameseTone(Tone.DOT), KeyAction.Character("5"), style = KeyStyle.ACCENT),
                KeySpec("acc_circ", "^", "6", KeyAction.VietnameseModifier(VowelModifier.CIRCUMFLEX), KeyAction.Character("6"), style = KeyStyle.ACCENT),
                KeySpec("acc_horn", "\u031B", "7", KeyAction.VietnameseModifier(VowelModifier.HORN), KeyAction.Character("7"), style = KeyStyle.ACCENT),
                KeySpec("acc_breve", "˘", "8", KeyAction.VietnameseModifier(VowelModifier.BREVE), KeyAction.Character("8"), style = KeyStyle.ACCENT),
                KeySpec("acc_stroke", "—", "9", KeyAction.VietnameseModifier(VowelModifier.STROKE), KeyAction.Character("9"), style = KeyStyle.ACCENT),
                KeySpec("acc_dash", "-", "0", KeyAction.Character("-"), KeyAction.Character("0"), style = KeyStyle.ACCENT)
            )
        ),
        // Row 2: Q..P (Q has VI indicator & switches language on long press)
        KeyboardRow(
            keys = listOf(
                letterKey('q', "VI", KeyAction.SwitchLanguage),
                letterKey('w', "@"),
                letterKey('e', "#", variants = listOf("#", "ê", "é", "è", "ẻ", "ẽ", "ẹ")),
                letterKey('r', "$"),
                letterKey('t', "%"),
                letterKey('y', "^", variants = listOf("^", "ý", "ỳ", "ỷ", "ỹ", "ỵ")),
                letterKey('u', "&", variants = listOf("&", "ư", "ú", "ù", "ủ", "ũ", "ụ")),
                letterKey('i', "*", variants = listOf("*", "í", "ì", "ỉ", "ĩ", "ị")),
                letterKey('o', "(", variants = listOf("(", "ô", "ơ", "ó", "ò", "ỏ", "õ", "ọ")),
                letterKey('p', ")")
            )
        ),
        // Row 3: A..L
        KeyboardRow(
            horizontalPaddingFraction = 0.045f,
            keys = listOf(
                letterKey('a', "₫", variants = listOf("₫", "ă", "â", "á", "à", "ả", "ã", "ạ")),
                letterKey('s', "¥"),
                letterKey('d', "đ", KeyAction.Character("đ")),
                letterKey('f', "+"),
                letterKey('g', "="),
                letterKey('h', "«"),
                letterKey('j', "»"),
                letterKey('k', ":"),
                letterKey('l', ";")
            )
        ),
        // Row 4: Shift + Z..M + Backspace
        KeyboardRow(
            keys = listOf(
                KeySpec("key_shift", "⇧", action = KeyAction.Shift, weight = 1.4f, style = KeyStyle.FUNCTION),
                letterKey('z', "!"),
                letterKey('x', "/"),
                letterKey('c', "\\"),
                letterKey('v', "°"),
                letterKey('b', "["),
                letterKey('n', "]"),
                letterKey('m', "?"),
                KeySpec("key_backspace", "⌫", action = KeyAction.Backspace, weight = 1.5f, style = KeyStyle.FUNCTION)
            )
        ),
        // Row 5: Bottom action row
        bottomActionRow(KeyboardLanguage.VIETNAMESE)
    )

    /**
     * Clean 4-row English QWERTY layout with digits on top row long-press.
     */
    fun englishAlphabet(): List<KeyboardRow> = listOf(
        KeyboardRow(
            keys = listOf(
                letterKey('q', "1", variants = listOf("1", "VI")),
                letterKey('w', "2"),
                letterKey('e', "3"),
                letterKey('r', "4"),
                letterKey('t', "5"),
                letterKey('y', "6"),
                letterKey('u', "7"),
                letterKey('i', "8"),
                letterKey('o', "9"),
                letterKey('p', "0")
            )
        ),
        KeyboardRow(
            horizontalPaddingFraction = 0.045f,
            keys = listOf(
                letterKey('a', "@"),
                letterKey('s', "#"),
                letterKey('d', "$"),
                letterKey('f', "%"),
                letterKey('g', "&"),
                letterKey('h', "-"),
                letterKey('j', "+"),
                letterKey('k', "("),
                letterKey('l', ")")
            )
        ),
        KeyboardRow(
            keys = listOf(
                KeySpec("key_shift", "⇧", action = KeyAction.Shift, weight = 1.4f, style = KeyStyle.FUNCTION),
                letterKey('z', "*"),
                letterKey('x', "\""),
                letterKey('c', "'"),
                letterKey('v', ":"),
                letterKey('b', ";"),
                letterKey('n', "!"),
                letterKey('m', "?"),
                KeySpec("key_backspace", "⌫", action = KeyAction.Backspace, weight = 1.5f, style = KeyStyle.FUNCTION)
            )
        ),
        bottomActionRow(KeyboardLanguage.ENGLISH)
    )

    private fun bottomActionRow(language: KeyboardLanguage): KeyboardRow = KeyboardRow(
        keys = listOf(
            KeySpec(
                id = "key_menu",
                label = "S",
                secondaryLabel = "⚙",
                action = KeyAction.SwitchToEdit,
                longPressAction = KeyAction.OpenSettings,
                weight = 1.2f,
                style = KeyStyle.FUNCTION
            ),
            KeySpec(
                id = "key_symbols",
                label = "+!=",
                secondaryLabel = "123",
                action = KeyAction.SwitchToSymbols,
                weight = 1.25f,
                style = KeyStyle.FUNCTION
            ),
            KeySpec(
                id = "key_comma",
                label = ",",
                secondaryLabel = "-",
                action = KeyAction.Character(","),
                longPressAction = KeyAction.Character("-"),
                weight = 0.9f,
                style = KeyStyle.NORMAL
            ),
            KeySpec(
                id = "key_space",
                label = language.displayName,
                action = KeyAction.Space,
                longPressAction = KeyAction.SwitchLanguage,
                weight = 3.25f,
                style = KeyStyle.SPACE
            ),
            KeySpec(
                id = "key_period",
                label = ".",
                secondaryLabel = "'",
                action = KeyAction.Character("."),
                longPressAction = KeyAction.Character("'"),
                longPressVariants = listOf(".", ",", "?", "!", ":", ";", "'", "\""),
                weight = 0.9f,
                style = KeyStyle.NORMAL
            ),
            KeySpec(
                id = "key_lang",
                label = language.shortLabel,
                action = KeyAction.SwitchLanguage,
                longPressAction = KeyAction.ShowImePicker,
                weight = 1.0f,
                style = KeyStyle.FUNCTION
            ),
            KeySpec(
                id = "key_enter",
                label = "↵",
                action = KeyAction.Enter,
                weight = 1.5f,
                style = KeyStyle.ACTION
            )
        )
    )

    fun symbolsPage1(language: KeyboardLanguage): List<KeyboardRow> = listOf(
        KeyboardRow(
            keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").map { d ->
                KeySpec("sym_$d", d, action = KeyAction.Character(d))
            }
        ),
        KeyboardRow(
            keys = listOf("@", "#", "₫", "_", "&", "-", "+", "(", ")", "/").map { s ->
                KeySpec("sym_$s", s, action = KeyAction.Character(s))
            }
        ),
        KeyboardRow(
            keys = listOf(
                KeySpec("sym_more", "=\\<", action = KeyAction.SwitchToSymbols2, weight = 1.4f, style = KeyStyle.FUNCTION),
                KeySpec("sym_star", "*", action = KeyAction.Character("*")),
                KeySpec("sym_quot", "\"", action = KeyAction.Character("\"")),
                KeySpec("sym_apos", "'", action = KeyAction.Character("'")),
                KeySpec("sym_colon", ":", action = KeyAction.Character(":")),
                KeySpec("sym_semi", ";", action = KeyAction.Character(";")),
                KeySpec("sym_excl", "!", action = KeyAction.Character("!")),
                KeySpec("sym_quest", "?", action = KeyAction.Character("?")),
                KeySpec("sym_bs", "⌫", action = KeyAction.Backspace, weight = 1.5f, style = KeyStyle.FUNCTION)
            )
        ),
        KeyboardRow(
            keys = listOf(
                KeySpec("sym_abc", "ABC", action = KeyAction.SwitchToAlphabet, weight = 1.5f, style = KeyStyle.FUNCTION),
                KeySpec("sym_comma", ",", action = KeyAction.Character(","), weight = 1.0f),
                KeySpec("sym_space", language.displayName, action = KeyAction.Space, longPressAction = KeyAction.SwitchLanguage, weight = 4.2f, style = KeyStyle.SPACE),
                KeySpec("sym_dot", ".", action = KeyAction.Character("."), weight = 1.0f),
                KeySpec("sym_enter", "↵", action = KeyAction.Enter, weight = 1.5f, style = KeyStyle.ACTION)
            )
        )
    )

    fun symbolsPage2(language: KeyboardLanguage): List<KeyboardRow> = listOf(
        KeyboardRow(
            keys = listOf("~", "`", "|", "•", "√", "π", "÷", "×", "¶", "Δ").map { s ->
                KeySpec("sym2_$s", s, action = KeyAction.Character(s))
            }
        ),
        KeyboardRow(
            keys = listOf("£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\").map { s ->
                KeySpec("sym2_$s", s, action = KeyAction.Character(s))
            }
        ),
        KeyboardRow(
            keys = listOf(
                KeySpec("sym2_back", "123", action = KeyAction.SwitchToSymbols, weight = 1.4f, style = KeyStyle.FUNCTION),
                KeySpec("sym2_pct", "%", action = KeyAction.Character("%")),
                KeySpec("sym2_copy", "©", action = KeyAction.Character("©")),
                KeySpec("sym2_reg", "®", action = KeyAction.Character("®")),
                KeySpec("sym2_tm", "™", action = KeyAction.Character("™")),
                KeySpec("sym2_lb", "[", action = KeyAction.Character("[")),
                KeySpec("sym2_rb", "]", action = KeyAction.Character("]")),
                KeySpec("sym2_lt", "<", action = KeyAction.Character("<")),
                KeySpec("sym2_gt", ">", action = KeyAction.Character(">")),
                KeySpec("sym2_bs", "⌫", action = KeyAction.Backspace, weight = 1.4f, style = KeyStyle.FUNCTION)
            )
        ),
        KeyboardRow(
            keys = listOf(
                KeySpec("sym2_abc", "ABC", action = KeyAction.SwitchToAlphabet, weight = 1.5f, style = KeyStyle.FUNCTION),
                KeySpec("sym2_dollar", "$", action = KeyAction.Character("$"), weight = 1.0f),
                KeySpec("sym2_space", language.displayName, action = KeyAction.Space, longPressAction = KeyAction.SwitchLanguage, weight = 4.2f, style = KeyStyle.SPACE),
                KeySpec("sym2_dot", ".", action = KeyAction.Character("."), weight = 1.0f),
                KeySpec("sym2_enter", "↵", action = KeyAction.Enter, weight = 1.5f, style = KeyStyle.ACTION)
            )
        )
    )

    fun numpad(): List<KeyboardRow> = listOf(
        KeyboardRow(
            keys = listOf(
                KeySpec("num_1", "1", action = KeyAction.Character("1")),
                KeySpec("num_2", "2", action = KeyAction.Character("2")),
                KeySpec("num_3", "3", action = KeyAction.Character("3")),
                KeySpec("num_minus", "-", action = KeyAction.Character("-"), style = KeyStyle.FUNCTION)
            )
        ),
        KeyboardRow(
            keys = listOf(
                KeySpec("num_4", "4", action = KeyAction.Character("4")),
                KeySpec("num_5", "5", action = KeyAction.Character("5")),
                KeySpec("num_6", "6", action = KeyAction.Character("6")),
                KeySpec("num_space", "␣", action = KeyAction.Space, style = KeyStyle.FUNCTION)
            )
        ),
        KeyboardRow(
            keys = listOf(
                KeySpec("num_7", "7", action = KeyAction.Character("7")),
                KeySpec("num_8", "8", action = KeyAction.Character("8")),
                KeySpec("num_9", "9", action = KeyAction.Character("9")),
                KeySpec("num_bs", "⌫", action = KeyAction.Backspace, style = KeyStyle.FUNCTION)
            )
        ),
        KeyboardRow(
            keys = listOf(
                KeySpec("num_star", "*", "+", KeyAction.Character("*"), KeyAction.Character("+"), style = KeyStyle.FUNCTION),
                KeySpec("num_0", "0", "+", KeyAction.Character("0"), KeyAction.Character("+")),
                KeySpec("num_dot", ".", "#", KeyAction.Character("."), KeyAction.Character("#"), style = KeyStyle.FUNCTION),
                KeySpec("num_enter", "↵", action = KeyAction.Enter, style = KeyStyle.ACTION)
            )
        )
    )

    /**
     * Iconic Swype Edit / Navigation layout (arrows, Home/End, Select All, Copy, Cut, Paste, Settings).
     */
    fun editLayout(): List<KeyboardRow> = listOf(
        KeyboardRow(
            keys = listOf(
                KeySpec("ed_selall", "Chọn hết", action = KeyAction.SelectAll, weight = 1.3f, style = KeyStyle.FUNCTION),
                KeySpec("ed_up", "▲", action = KeyAction.MoveUp, weight = 1.4f, style = KeyStyle.NORMAL),
                KeySpec("ed_home", "Đầu", action = KeyAction.MoveHome, weight = 1.3f, style = KeyStyle.FUNCTION)
            )
        ),
        KeyboardRow(
            keys = listOf(
                KeySpec("ed_left", "◀", action = KeyAction.MoveLeft, weight = 1.3f, style = KeyStyle.NORMAL),
                KeySpec("ed_copy", "Chép", action = KeyAction.Copy, weight = 1.4f, style = KeyStyle.ACCENT),
                KeySpec("ed_right", "▶", action = KeyAction.MoveRight, weight = 1.3f, style = KeyStyle.NORMAL)
            )
        ),
        KeyboardRow(
            keys = listOf(
                KeySpec("ed_cut", "Cắt", action = KeyAction.Cut, weight = 1.3f, style = KeyStyle.FUNCTION),
                KeySpec("ed_down", "▼", action = KeyAction.MoveDown, weight = 1.4f, style = KeyStyle.NORMAL),
                KeySpec("ed_paste", "Dán", action = KeyAction.Paste, weight = 1.3f, style = KeyStyle.ACCENT)
            )
        ),
        KeyboardRow(
            keys = listOf(
                KeySpec("ed_abc", "ABC", action = KeyAction.SwitchToAlphabet, weight = 1.2f, style = KeyStyle.ACTION),
                KeySpec("ed_settings", "Cài đặt", action = KeyAction.OpenSettings, weight = 1.4f, style = KeyStyle.FUNCTION),
                KeySpec("ed_end", "Cuối", action = KeyAction.MoveEnd, weight = 1.0f, style = KeyStyle.FUNCTION),
                KeySpec("ed_bs", "⌫", action = KeyAction.Backspace, weight = 1.0f, style = KeyStyle.FUNCTION)
            )
        )
    )
}
