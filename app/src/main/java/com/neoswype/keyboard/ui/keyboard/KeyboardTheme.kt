package com.neoswype.keyboard.ui.keyboard

import androidx.compose.ui.graphics.Color
import com.neoswype.keyboard.data.KeyboardThemeMode

data class KeyboardColors(
    val background: Color,
    val suggestionBarBg: Color,
    val suggestionText: Color,
    val suggestionDefaultText: Color,
    val suggestionNwpText: Color,
    val suggestionDivider: Color,
    val keyNormalTop: Color,
    val keyNormalBottom: Color,
    val keyAccentTop: Color,
    val keyAccentBottom: Color,
    val keyFunctionTop: Color,
    val keyFunctionBottom: Color,
    val keyActionTop: Color,
    val keyActionBottom: Color,
    val keyPressed: Color,
    val keyBorder: Color,
    val keyText: Color,
    val keySecondaryText: Color,
    val shiftActiveBg: Color,
    val shiftActiveText: Color,
    val swypeAccent: Color,
    val swipeTrailOuter: Color,
    val swipeTrailInner: Color,
    val popupBg: Color,
    val popupSelectedBg: Color,
    val popupText: Color
)

object KeyboardPalettes {
    val SwypeDark = KeyboardColors(
        background = Color(0xFF0F1722),
        suggestionBarBg = Color(0xFF0A1018),
        suggestionText = Color(0xFFFFFFFF),
        suggestionDefaultText = Color(0xFF38BDF8),
        suggestionNwpText = Color(0xFF7DD3FC),
        suggestionDivider = Color(0xFF233245),
        keyNormalTop = Color(0xFF2B3B4E),
        keyNormalBottom = Color(0xFF1F2D3D),
        keyAccentTop = Color(0xFF243345),
        keyAccentBottom = Color(0xFF192534),
        keyFunctionTop = Color(0xFF1F354D),
        keyFunctionBottom = Color(0xFF16283B),
        keyActionTop = Color(0xFF0284C7),
        keyActionBottom = Color(0xFF0369A1),
        keyPressed = Color(0xFF38BDF8),
        keyBorder = Color(0xFF121C28),
        keyText = Color(0xFFF8FAFC),
        keySecondaryText = Color(0xFF93C5FD),
        shiftActiveBg = Color(0xFF38BDF8),
        shiftActiveText = Color(0xFF082032),
        swypeAccent = Color(0xFF38BDF8),
        swipeTrailOuter = Color(0x880EA5E9),
        swipeTrailInner = Color(0xFFBAE6FD),
        popupBg = Color(0xFF1B2B3E),
        popupSelectedBg = Color(0xFF38BDF8),
        popupText = Color(0xFFFFFFFF)
    )

    val ModernDark = KeyboardColors(
        background = Color(0xFF121316),
        suggestionBarBg = Color(0xFF1B1D22),
        suggestionText = Color(0xFFE3E6EC),
        suggestionDefaultText = Color(0xFF64B5F6),
        suggestionNwpText = Color(0xFFA5D6A7),
        suggestionDivider = Color(0xFF2E323A),
        keyNormalTop = Color(0xFF2C2F36),
        keyNormalBottom = Color(0xFF262930),
        keyAccentTop = Color(0xFF24272E),
        keyAccentBottom = Color(0xFF1E2026),
        keyFunctionTop = Color(0xFF20252E),
        keyFunctionBottom = Color(0xFF1B2028),
        keyActionTop = Color(0xFF1E5AA8),
        keyActionBottom = Color(0xFF174A8C),
        keyPressed = Color(0xFF42A5F5),
        keyBorder = Color(0xFF181A1F),
        keyText = Color(0xFFF4F6FA),
        keySecondaryText = Color(0xFF9AA4B2),
        shiftActiveBg = Color(0xFF64B5F6),
        shiftActiveText = Color(0xFF101318),
        swypeAccent = Color(0xFF64B5F6),
        swipeTrailOuter = Color(0x8842A5F5),
        swipeTrailInner = Color(0xFFBBDEFB),
        popupBg = Color(0xFF333842),
        popupSelectedBg = Color(0xFF64B5F6),
        popupText = Color(0xFFFFFFFF)
    )

    val Light = KeyboardColors(
        background = Color(0xFFE6EEF6),
        suggestionBarBg = Color(0xFFF2F6FA),
        suggestionText = Color(0xFF16212E),
        suggestionDefaultText = Color(0xFF0284C7),
        suggestionNwpText = Color(0xFF0369A1),
        suggestionDivider = Color(0xFFCBD8E6),
        keyNormalTop = Color(0xFFFFFFFF),
        keyNormalBottom = Color(0xFFF5F9FD),
        keyAccentTop = Color(0xFFECF3FA),
        keyAccentBottom = Color(0xFFE0EAF4),
        keyFunctionTop = Color(0xFFD2E1F0),
        keyFunctionBottom = Color(0xFFC3D6E9),
        keyActionTop = Color(0xFF0284C7),
        keyActionBottom = Color(0xFF0369A1),
        keyPressed = Color(0xFF38BDF8),
        keyBorder = Color(0xFFB8CADC),
        keyText = Color(0xFF102030),
        keySecondaryText = Color(0xFF52708F),
        shiftActiveBg = Color(0xFF0284C7),
        shiftActiveText = Color(0xFFFFFFFF),
        swypeAccent = Color(0xFF0284C7),
        swipeTrailOuter = Color(0x880EA5E9),
        swipeTrailInner = Color(0xFF0284C7),
        popupBg = Color(0xFFFFFFFF),
        popupSelectedBg = Color(0xFF0284C7),
        popupText = Color(0xFF102030)
    )

    fun forMode(mode: KeyboardThemeMode): KeyboardColors = when (mode) {
        KeyboardThemeMode.SWYPE_DARK -> SwypeDark
        KeyboardThemeMode.MODERN_DARK -> ModernDark
        KeyboardThemeMode.LIGHT -> Light
    }
}
