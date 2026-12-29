package com.neoswype.keyboard.ui.keyboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.KeyboardCapslock
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neoswype.keyboard.data.KeyboardSettings
import com.neoswype.keyboard.engine.Candidate
import com.neoswype.keyboard.engine.DiacriticKeyCenter
import com.neoswype.keyboard.engine.Point2D
import com.neoswype.keyboard.engine.SwipeGeometry
import com.neoswype.keyboard.engine.VietnameseDiacritics
import com.neoswype.keyboard.keyboard.KeyAction
import com.neoswype.keyboard.keyboard.KeySpec
import com.neoswype.keyboard.keyboard.KeyStyle
import com.neoswype.keyboard.keyboard.KeyboardLayoutMode
import com.neoswype.keyboard.keyboard.KeyboardLayouts
import com.neoswype.keyboard.keyboard.KeyboardRow
import com.neoswype.keyboard.keyboard.ShiftState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.roundToInt

enum class EnterActionType {
    NEWLINE,
    SEARCH,
    SEND,
    GO,
    DONE,
    NEXT
}

data class KeyboardUiState(
    val settings: KeyboardSettings = KeyboardSettings(),
    val layoutMode: KeyboardLayoutMode = KeyboardLayoutMode.ALPHABET,
    val shiftState: ShiftState = ShiftState.OFF,
    val candidates: List<Candidate> = emptyList(),
    val statusBanner: String? = null,
    val enterActionType: EnterActionType = EnterActionType.NEWLINE
)

@Composable
fun NeoSwypeKeyboardRoot(
    state: KeyboardUiState,
    onKeyAction: (KeyAction) -> Unit,
    onSwipeComplete: (List<Point2D>, SwipeGeometry) -> Unit,
    onCandidateClick: (Candidate) -> Unit,
    onHapticTick: () -> Unit
) {
    val colors = remember(state.settings.themeMode) {
        KeyboardPalettes.forMode(state.settings.themeMode)
    }

    val rows: List<KeyboardRow> = remember(state.layoutMode, state.settings.language) {
        when (state.layoutMode) {
            KeyboardLayoutMode.ALPHABET -> when (state.settings.language) {
                com.neoswype.keyboard.data.KeyboardLanguage.VIETNAMESE -> KeyboardLayouts.vietnameseAlphabet()
                com.neoswype.keyboard.data.KeyboardLanguage.ENGLISH -> KeyboardLayouts.englishAlphabet()
            }
            KeyboardLayoutMode.SYMBOLS_1 -> KeyboardLayouts.symbolsPage1(state.settings.language)
            KeyboardLayoutMode.SYMBOLS_2 -> KeyboardLayouts.symbolsPage2(state.settings.language)
            KeyboardLayoutMode.NUMPAD -> KeyboardLayouts.numpad()
            KeyboardLayoutMode.EDIT -> KeyboardLayouts.editLayout()
        }
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.screenWidthDp > configuration.screenHeightDp
    val baseRowHeightDp = when {
        isLandscape -> 38f
        rows.size >= 5 -> 47f // 5 rows * 47dp = 235dp (~646px at 2.75x density, matches scaled Swype!)
        else -> 56f
    }
    val rowHeight = (baseRowHeightDp * state.settings.keyboardHeightScale).dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
    ) {
        if (state.settings.wordSuggestionsEnabled || state.candidates.any { it.isAddWordPrompt } || state.statusBanner != null) {
            SuggestionBar(
                candidates = state.candidates,
                statusBanner = state.statusBanner,
                colors = colors,
                onCandidateClick = onCandidateClick
            )
        }

        KeyGridWithSwipeOverlay(
            rows = rows,
            rowHeight = rowHeight,
            state = state,
            colors = colors,
            onKeyAction = onKeyAction,
            onSwipeComplete = onSwipeComplete,
            onHapticTick = onHapticTick
        )

        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsBottomHeight(WindowInsets.navigationBars)
                .background(colors.background)
        )
    }
}

@Composable
private fun SuggestionBar(
    candidates: List<Candidate>,
    statusBanner: String?,
    colors: KeyboardColors,
    onCandidateClick: (Candidate) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .background(colors.suggestionBarBg)
            .border(width = 0.5.dp, color = colors.suggestionDivider),
        contentAlignment = Alignment.Center
    ) {
        when {
            statusBanner != null -> {
                Text(
                    text = statusBanner,
                    color = colors.suggestionDefaultText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }

            candidates.size == 1 && candidates.first().isAddWordPrompt -> {
                val prompt = candidates.first()
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { onCandidateClick(prompt) }
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddCircleOutline,
                        contentDescription = null,
                        tint = colors.suggestionText,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = prompt.word,
                        color = colors.suggestionDefaultText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            candidates.isNotEmpty() -> {
                LazyRow(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(candidates, key = { "${it.word}_${it.isAddWordPrompt}" }) { cand ->
                        val textColor = when {
                            cand.isDefault || cand.isAddWordPrompt -> colors.suggestionDefaultText
                            cand.isNextWordPrediction -> colors.suggestionNwpText
                            else -> colors.suggestionText
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .clickable { onCandidateClick(cand) }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cand.word,
                                color = textColor,
                                fontSize = 16.sp,
                                fontWeight = if (cand.isDefault) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(22.dp)
                                .background(colors.suggestionDivider)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyGridWithSwipeOverlay(
    rows: List<KeyboardRow>,
    rowHeight: androidx.compose.ui.unit.Dp,
    state: KeyboardUiState,
    colors: KeyboardColors,
    onKeyAction: (KeyAction) -> Unit,
    onSwipeComplete: (List<Point2D>, SwipeGeometry) -> Unit,
    onHapticTick: () -> Unit
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val latestState by rememberUpdatedState(state)
    val latestOnKeyAction by rememberUpdatedState(onKeyAction)
    val latestOnSwipeComplete by rememberUpdatedState(onSwipeComplete)
    val latestOnHaptic by rememberUpdatedState(onHapticTick)

    // Key bounds in root coordinates (subtract gridOriginInRoot on demand so callback order never matters)
    val keyRootRects = remember(rows) { mutableStateMapOf<String, Rect>() }
    val keySpecsById = remember(rows) {
        rows.flatMap { it.keys }.associateBy { it.id }
    }

    var gridOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var gridSize by remember { mutableStateOf(IntSize.Zero) }

    var pressedKeyId by remember { mutableStateOf<String?>(null) }
    var activePopupKey by remember { mutableStateOf<KeySpec?>(null) }
    var activePopupSelectedIdx by remember { mutableIntStateOf(0) }
    val swipePoints = remember { mutableStateListOf<Offset>() }

    val swipeThresholdPx = with(density) { 20.dp.toPx() }
    val variantStepPx = with(density) { 36.dp.toPx() }

    fun localKeyRect(id: String): Rect? {
        val rootRect = keyRootRects[id] ?: return null
        return rootRect.translate(-gridOriginInRoot.x, -gridOriginInRoot.y)
    }

    fun findKeyAt(pos: Offset): KeySpec? {
        for (id in keyRootRects.keys) {
            val rect = localKeyRect(id) ?: continue
            if (rect.contains(pos)) {
                return keySpecsById[id]
            }
        }
        // Nearest fallback if touched in a 2dp gap between keys
        var bestId: String? = null
        var bestDist = Float.MAX_VALUE
        for (id in keyRootRects.keys) {
            val rect = localKeyRect(id) ?: continue
            val cx = rect.center.x
            val cy = rect.center.y
            val d = hypot(pos.x - cx, pos.y - cy)
            if (d < bestDist) {
                bestDist = d
                bestId = id
            }
        }
        return bestId?.let { keySpecsById[it] }
    }

    fun buildIsotropicSwipeGeometry(): SwipeGeometry {
        if (gridSize.width <= 0 || gridSize.height <= 0) {
            return SwipeGeometry(emptyMap())
        }
        val w = gridSize.width.toFloat()
        val centers = HashMap<Char, Point2D>(32)
        val diacritics = ArrayList<DiacriticKeyCenter>(10)
        var sumKeyW = 0f
        var countKeyW = 0
        var sumKeyH = 0f
        var countKeyH = 0
        var row1Bottom = 0f

        for (id in keyRootRects.keys) {
            val rect = localKeyRect(id) ?: continue
            val spec = keySpecsById[id] ?: continue
            val ch = spec.swipeChar
            if (ch != null) {
                centers[ch] = Point2D(rect.center.x / w, rect.center.y / w)
                sumKeyW += rect.width / w
                countKeyW++
                sumKeyH += rect.height / w
                countKeyH++
            } else {
                when (val act = spec.action) {
                    is KeyAction.VietnameseTone -> {
                        diacritics.add(
                            DiacriticKeyCenter(
                                center = Point2D(rect.center.x / w, rect.center.y / w),
                                tone = act.tone
                            )
                        )
                        if (rect.bottom / w > row1Bottom) row1Bottom = rect.bottom / w
                    }
                    is KeyAction.VietnameseModifier -> {
                        diacritics.add(
                            DiacriticKeyCenter(
                                center = Point2D(rect.center.x / w, rect.center.y / w),
                                modifier = act.modifier
                            )
                        )
                        if (rect.bottom / w > row1Bottom) row1Bottom = rect.bottom / w
                    }
                    else -> Unit
                }
            }
        }
        val avgKw = if (countKeyW > 0) sumKeyW / countKeyW else 0.10f
        val avgKh = if (countKeyH > 0) sumKeyH / countKeyH else 0.12f
        return SwipeGeometry(
            keyCenters = centers,
            diacriticKeys = diacritics,
            keyWidth = avgKw,
            rowHeight = avgKh,
            row1BottomY = row1Bottom
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                gridOriginInRoot = coords.positionInRoot()
                gridSize = coords.size
            }
            .pointerInput(rows) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downPos = down.position
                    val startKey = findKeyAt(downPos)
                    pressedKeyId = startKey?.id
                    if (startKey != null) {
                        latestOnHaptic()
                    }

                    var isSwiping = false
                    var longPressTriggered = false
                    var longPressJob: Job? = null
                    var repeatJob: Job? = null

                    val canSwipeFromKey = latestState.settings.swipeTypingEnabled &&
                        latestState.layoutMode == KeyboardLayoutMode.ALPHABET &&
                        (startKey?.swipeChar != null ||
                            startKey?.action is KeyAction.VietnameseTone ||
                            startKey?.action is KeyAction.VietnameseModifier)

                    val isRepeatableKey = startKey?.action is KeyAction.Backspace ||
                        startKey?.action is KeyAction.MoveLeft ||
                        startKey?.action is KeyAction.MoveRight ||
                        startKey?.action is KeyAction.MoveUp ||
                        startKey?.action is KeyAction.MoveDown

                    if (startKey != null) {
                        longPressJob = scope.launch {
                            delay(340L)
                            if (isSwiping) return@launch
                            if (isRepeatableKey) {
                                longPressTriggered = true
                                repeatJob = launch {
                                    while (isActive) {
                                        latestOnKeyAction(startKey.action)
                                        delay(55L)
                                    }
                                }
                            } else if (startKey.longPressVariants.isNotEmpty()) {
                                longPressTriggered = true
                                activePopupKey = startKey
                                activePopupSelectedIdx = 0
                                latestOnHaptic()
                            } else if (startKey.longPressAction != null) {
                                longPressTriggered = true
                                latestOnHaptic()
                                latestOnKeyAction(startKey.longPressAction)
                            }
                        }
                    }

                    swipePoints.clear()
                    if (canSwipeFromKey) {
                        swipePoints.add(downPos)
                    }

                    var lastPos = downPos
                    var totalTravel = 0f

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        val pos = change.position
                        if (!change.pressed) {
                            if (isSwiping && hypot(pos.x - lastPos.x, pos.y - lastPos.y) >= 1f) {
                                swipePoints.add(pos)
                            }
                            change.consume()
                            break
                        }
                        val stepDist = hypot(pos.x - lastPos.x, pos.y - lastPos.y)
                        val distFromStart = hypot(pos.x - downPos.x, pos.y - downPos.y)

                        if (activePopupKey != null) {
                            val variants = activePopupKey!!.longPressVariants
                            val deltaX = pos.x - downPos.x
                            val idx = ((deltaX / variantStepPx).roundToInt())
                                .coerceIn(0, (variants.size - 1).coerceAtLeast(0))
                            activePopupSelectedIdx = idx
                        } else if (!longPressTriggered && canSwipeFromKey && (isSwiping || distFromStart > swipeThresholdPx)) {
                            if (!isSwiping) {
                                isSwiping = true
                                longPressJob?.cancel()
                                pressedKeyId = null
                            }
                            if (stepDist >= 4f) {
                                swipePoints.add(pos)
                                totalTravel += stepDist
                                lastPos = pos
                            }
                        } else if (!longPressTriggered && distFromStart > swipeThresholdPx * 0.85f) {
                            longPressJob?.cancel()
                            val curKey = findKeyAt(pos)
                            pressedKeyId = curKey?.id
                        }
                        change.consume()
                    }

                    longPressJob?.cancel()
                    repeatJob?.cancel()

                    when {
                        activePopupKey != null -> {
                            val variants = activePopupKey!!.longPressVariants
                            val chosen = variants.getOrNull(activePopupSelectedIdx)
                            if (chosen != null) {
                                if (chosen == "VI") {
                                    latestOnKeyAction(KeyAction.SwitchLanguage)
                                } else {
                                    latestOnKeyAction(KeyAction.Character(chosen))
                                }
                            }
                            activePopupKey = null
                        }

                        isSwiping && swipePoints.size >= 2 && gridSize.width > 0 && gridSize.height > 0 -> {
                            val w = gridSize.width.toFloat()
                            val isotropicTrace = swipePoints.map { Point2D(it.x / w, it.y / w) }
                            val geometry = buildIsotropicSwipeGeometry()
                            latestOnSwipeComplete(isotropicTrace, geometry)
                        }

                        !longPressTriggered -> {
                            val releaseKey = pressedKeyId?.let { keySpecsById[it] } ?: startKey
                            if (releaseKey != null) {
                                latestOnKeyAction(releaseKey.action)
                            }
                        }
                    }

                    pressedKeyId = null
                    swipePoints.clear()
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 3.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(rowHeight),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (row.horizontalPaddingFraction > 0f) {
                        Spacer(modifier = Modifier.weight(row.horizontalPaddingFraction * 10f))
                    }
                    row.keys.forEach { key ->
                        KeyCap(
                            key = key,
                            isPressed = pressedKeyId == key.id,
                            shiftState = state.shiftState,
                            enterActionType = state.enterActionType,
                            colors = colors,
                            modifier = Modifier
                                .weight(key.weight)
                                .fillMaxHeight()
                                .onGloballyPositioned { coords ->
                                    keyRootRects[key.id] = coords.boundsInRoot()
                                }
                        )
                    }
                    if (row.horizontalPaddingFraction > 0f) {
                        Spacer(modifier = Modifier.weight(row.horizontalPaddingFraction * 10f))
                    }
                }
            }
        }

        // Smooth glowing Swype trail overlay
        if (state.settings.showSwipeTrail && swipePoints.size >= 2) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val path = Path().apply {
                    moveTo(swipePoints[0].x, swipePoints[0].y)
                    for (i in 1 until swipePoints.size) {
                        val prev = swipePoints[i - 1]
                        val cur = swipePoints[i]
                        quadraticTo(
                            prev.x,
                            prev.y,
                            (prev.x + cur.x) / 2f,
                            (prev.y + cur.y) / 2f
                        )
                    }
                    lineTo(swipePoints.last().x, swipePoints.last().y)
                }
                drawPath(
                    path = path,
                    color = colors.swipeTrailOuter,
                    style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = path,
                    color = colors.swipeTrailInner,
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }

        // Long-press variant chooser popup
        val popupKey = activePopupKey
        val popupAnchor = popupKey?.let { localKeyRect(it.id) }
        if (popupKey != null && popupAnchor != null && popupKey.longPressVariants.isNotEmpty()) {
            val variants = popupKey.longPressVariants
            val popupWidthPx = with(density) { (variants.size * 40 + 12).dp.toPx() }
            val popupHeightPx = with(density) { 48.dp.toPx() }
            val rawX = popupAnchor.center.x - popupWidthPx / 2f
            val clampedX = rawX.coerceIn(8f, (gridSize.width - popupWidthPx - 8f).coerceAtLeast(8f))
            val clampedY = (popupAnchor.top - popupHeightPx - 8f).coerceAtLeast(4f)

            Row(
                modifier = Modifier
                    .offset { IntOffset(clampedX.roundToInt(), clampedY.roundToInt()) }
                    .shadow(8.dp, RoundedCornerShape(10.dp))
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.popupBg)
                    .border(1.dp, colors.swypeAccent, RoundedCornerShape(10.dp))
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                variants.forEachIndexed { idx, ch ->
                    val isSelected = idx == activePopupSelectedIdx
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 36.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) colors.popupSelectedBg else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (state.shiftState != ShiftState.OFF && ch.length == 1 && ch[0].isLetter()) {
                                ch.uppercase()
                            } else {
                                ch
                            },
                            color = if (isSelected) colors.shiftActiveText else colors.popupText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyCap(
    key: KeySpec,
    isPressed: Boolean,
    shiftState: ShiftState,
    enterActionType: EnterActionType,
    colors: KeyboardColors,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(6.dp)
    val isShiftKey = key.action is KeyAction.Shift
    val shiftActive = isShiftKey && shiftState != ShiftState.OFF

    val backgroundBrush = when {
        isPressed -> Brush.verticalGradient(listOf(colors.keyPressed, colors.keyPressed))
        shiftActive -> Brush.verticalGradient(listOf(colors.shiftActiveBg, colors.shiftActiveBg))
        key.style == KeyStyle.ACCENT -> Brush.verticalGradient(listOf(colors.keyAccentTop, colors.keyAccentBottom))
        key.style == KeyStyle.FUNCTION -> Brush.verticalGradient(listOf(colors.keyFunctionTop, colors.keyFunctionBottom))
        key.style == KeyStyle.ACTION -> Brush.verticalGradient(listOf(colors.keyActionTop, colors.keyActionBottom))
        else -> Brush.verticalGradient(listOf(colors.keyNormalTop, colors.keyNormalBottom))
    }

    val displayLabel = remember(key.label, shiftState, key.swipeChar) {
        if (key.swipeChar != null && shiftState != ShiftState.OFF) {
            key.label.uppercase()
        } else {
            key.label
        }
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundBrush)
            .border(0.8.dp, colors.keyBorder, shape)
            .padding(horizontal = 3.dp, vertical = 2.dp)
    ) {
        if (key.secondaryLabel != null) {
            Text(
                text = key.secondaryLabel,
                color = if (key.secondaryLabel == "VI") colors.swypeAccent else colors.keySecondaryText,
                fontSize = 10.sp,
                fontWeight = if (key.secondaryLabel == "VI") FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 2.dp, top = 1.dp)
            )
        }

        val contentColor = when {
            shiftActive || isPressed -> colors.shiftActiveText
            key.style == KeyStyle.ACTION -> Color.White
            else -> colors.keyText
        }

        when (key.action) {
            is KeyAction.VietnameseTone -> {
                VietnameseToneGlyph(
                    tone = key.action.tone,
                    color = contentColor,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(top = 4.dp)
                        .size(22.dp)
                )
            }

            is KeyAction.VietnameseModifier -> {
                VietnameseModifierGlyph(
                    modifierType = key.action.modifier,
                    color = contentColor,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(top = 4.dp)
                        .size(22.dp)
                )
            }

            is KeyAction.Backspace -> {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = "Backspace",
                    tint = contentColor,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(21.dp)
                )
            }

            is KeyAction.Shift -> {
                Icon(
                    imageVector = Icons.Rounded.KeyboardCapslock,
                    contentDescription = "Shift",
                    tint = contentColor,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(22.dp)
                )
                if (shiftState == ShiftState.CAPS_LOCK) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 3.dp)
                            .width(14.dp)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(colors.shiftActiveText)
                    )
                }
            }

            is KeyAction.Enter -> {
                when (enterActionType) {
                    EnterActionType.SEARCH -> Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = contentColor,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(22.dp)
                    )

                    EnterActionType.SEND -> Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send",
                        tint = contentColor,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(20.dp)
                    )

                    EnterActionType.DONE -> Text(
                        text = "Xong",
                        color = contentColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    EnterActionType.NEXT -> Text(
                        text = "Tiếp",
                        color = contentColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    EnterActionType.GO -> Text(
                        text = "Đi",
                        color = contentColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    EnterActionType.NEWLINE -> Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardReturn,
                        contentDescription = "Enter",
                        tint = contentColor,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(22.dp)
                    )
                }
            }

            is KeyAction.SwitchLanguage -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = "Language",
                        tint = colors.swypeAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = key.label,
                        color = contentColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            is KeyAction.SwitchToEdit -> {
                Text(
                    text = "S",
                    color = colors.swypeAccent,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            is KeyAction.OpenSettings -> {
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = contentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = key.label,
                        color = contentColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            is KeyAction.Space -> {
                Text(
                    text = key.label,
                    color = colors.keySecondaryText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            else -> {
                val fontSize = when {
                    key.action is KeyAction.VietnameseTone -> 24.sp
                    key.style == KeyStyle.ACCENT -> 20.sp
                    displayLabel.length > 3 -> 13.sp
                    displayLabel.length > 1 -> 14.sp
                    else -> 20.sp
                }
                Text(
                    text = displayLabel,
                    color = contentColor,
                    fontSize = fontSize,
                    fontWeight = if (key.style == KeyStyle.NORMAL || key.style == KeyStyle.ACCENT) {
                        FontWeight.Medium
                    } else {
                        FontWeight.SemiBold
                    },
                    maxLines = 1,
                    modifier = Modifier.align(
                        if (key.secondaryLabel != null && key.style != KeyStyle.ACCENT) {
                            Alignment.BottomCenter
                        } else {
                            Alignment.Center
                        }
                    ).padding(bottom = if (key.secondaryLabel != null && key.style != KeyStyle.ACCENT) 4.dp else 0.dp)
                )
            }
        }
    }
}

@Composable
private fun VietnameseToneGlyph(
    tone: VietnameseDiacritics.Tone,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 2.3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (tone) {
            VietnameseDiacritics.Tone.ACUTE -> {
                drawLine(
                    color = color,
                    start = Offset(w * 0.64f, h * 0.22f),
                    end = Offset(w * 0.36f, h * 0.62f),
                    strokeWidth = 2.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            VietnameseDiacritics.Tone.GRAVE -> {
                drawLine(
                    color = color,
                    start = Offset(w * 0.36f, h * 0.22f),
                    end = Offset(w * 0.64f, h * 0.62f),
                    strokeWidth = 2.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            VietnameseDiacritics.Tone.HOOK -> {
                val p = Path().apply {
                    moveTo(w * 0.34f, h * 0.34f)
                    cubicTo(
                        w * 0.36f, h * 0.14f,
                        w * 0.68f, h * 0.14f,
                        w * 0.66f, h * 0.36f
                    )
                    cubicTo(
                        w * 0.64f, h * 0.48f,
                        w * 0.48f, h * 0.50f,
                        w * 0.48f, h * 0.64f
                    )
                    lineTo(w * 0.48f, h * 0.72f)
                }
                drawPath(path = p, color = color, style = stroke)
            }

            VietnameseDiacritics.Tone.TILDE -> {
                val p = Path().apply {
                    moveTo(w * 0.18f, h * 0.56f)
                    cubicTo(
                        w * 0.32f, h * 0.26f,
                        w * 0.46f, h * 0.34f,
                        w * 0.50f, h * 0.48f
                    )
                    cubicTo(
                        w * 0.54f, h * 0.62f,
                        w * 0.68f, h * 0.70f,
                        w * 0.82f, h * 0.40f
                    )
                }
                drawPath(path = p, color = color, style = stroke)
            }

            VietnameseDiacritics.Tone.DOT -> {
                drawCircle(
                    color = color,
                    radius = 2.7.dp.toPx(),
                    center = Offset(w * 0.50f, h * 0.72f)
                )
            }

            VietnameseDiacritics.Tone.NONE -> Unit
        }
    }
}

@Composable
private fun VietnameseModifierGlyph(
    modifierType: VietnameseDiacritics.VowelModifier,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 2.3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (modifierType) {
            VietnameseDiacritics.VowelModifier.CIRCUMFLEX -> {
                // Standalone ^ (mũ của â, ê, ô)
                val p = Path().apply {
                    moveTo(w * 0.22f, h * 0.64f)
                    lineTo(w * 0.50f, h * 0.28f)
                    lineTo(w * 0.78f, h * 0.64f)
                }
                drawPath(path = p, color = color, style = stroke)
            }

            VietnameseDiacritics.VowelModifier.HORN -> {
                // Standalone dấu móc (trong ơ, ư)
                val p = Path().apply {
                    moveTo(w * 0.30f, h * 0.76f)
                    cubicTo(
                        w * 0.64f, h * 0.64f,
                        w * 0.76f, h * 0.38f,
                        w * 0.62f, h * 0.24f
                    )
                    cubicTo(
                        w * 0.52f, h * 0.16f,
                        w * 0.38f, h * 0.24f,
                        w * 0.44f, h * 0.36f
                    )
                }
                drawPath(path = p, color = color, style = stroke)
            }

            VietnameseDiacritics.VowelModifier.BREVE -> {
                // Standalone dấu trăng / mũ ngược ˘ (trong ă)
                val p = Path().apply {
                    moveTo(w * 0.22f, h * 0.34f)
                    quadraticTo(w * 0.50f, h * 0.78f, w * 0.78f, h * 0.34f)
                }
                drawPath(path = p, color = color, style = stroke)
            }

            VietnameseDiacritics.VowelModifier.STROKE -> {
                // Standalone dấu gạch ngang đậm (trong đ), khác biệt rõ với dấu '-' nhỏ ở phím 0
                drawLine(
                    color = color,
                    start = Offset(w * 0.16f, h * 0.48f),
                    end = Offset(w * 0.84f, h * 0.48f),
                    strokeWidth = 3.0.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
