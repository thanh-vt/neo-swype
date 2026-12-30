package com.neoswype.keyboard.engine

import com.neoswype.keyboard.data.KeyboardLanguage
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min

data class Point2D(val x: Float, val y: Float)

data class DiacriticKeyCenter(
    val center: Point2D,
    val tone: VietnameseDiacritics.Tone? = null,
    val modifier: VietnameseDiacritics.VowelModifier? = null
)

data class SwipeGeometry(
    val keyCenters: Map<Char, Point2D>,
    val diacriticKeys: List<DiacriticKeyCenter> = emptyList(),
    val keyWidth: Float = 0.10f,
    val rowHeight: Float = 0.12f,
    val row1BottomY: Float = 0f
)

data class Candidate(
    val word: String,
    val score: Float = 0f,
    val isDefault: Boolean = false,
    val isAddWordPrompt: Boolean = false,
    val targetWordToAdd: String? = null,
    val isNextWordPrediction: Boolean = false
)

/**
 * Clean-room isotropic swipe decoder combining:
 * 1) Row-1 Vietnamese diacritic/tone gesture extraction
 * 2) Elastic ordered key-hit dynamic programming (monotonic key alignment)
 * 3) Turning-point (corner) coverage so intentional detours are never dropped
 * 4) SHARK²-style location + normalized shape matching
 * 5) Exact plain-letter priority when no Row-1 diacritic is swiped (e.g., d-a-n-g -> dang)
 */
class SwipeDictionaryEngine {

    private companion object {
        const val RESAMPLE_COUNT = 32
        const val PERSONAL_WORD_FREQ = 85_000
    }

    private data class WordTemplate(
        val ascii: String,
        val startChar: Char,
        val endChar: Char,
        val keyPoints: List<Point2D>, // Collapsed distinct consecutive key centers
        val locationPts: FloatArray,  // 2 * RESAMPLE_COUNT (x, y interleaved)
        val shapePts: FloatArray,     // 2 * RESAMPLE_COUNT (normalized)
        val pathLength: Float,
        val variants: MutableList<VietnameseLexicon.WordEntry>
    )

    private data class ExtractedTrace(
        val letterTrace: List<Point2D>,
        val swipedTone: VietnameseDiacritics.Tone?,
        val swipedModifiers: Set<VietnameseDiacritics.VowelModifier>
    )

    private val viEntries: List<VietnameseLexicon.WordEntry> = VietnameseLexicon.buildEntries()
    private val enEntries: List<VietnameseLexicon.WordEntry> = EnglishLexicon.buildEntries()

    private val viSystemWordSet: Set<String> = viEntries.map { it.word.lowercase() }.toHashSet()
    private val enSystemWordSet: Set<String> = enEntries.map { it.word.lowercase() }.toHashSet()

    @Volatile
    private var personalWords: List<String> = emptyList()

    private var cachedViHash: Int = 0
    private var cachedEnHash: Int = 0
    private var viTemplates: List<WordTemplate> = emptyList()
    private var enTemplates: List<WordTemplate> = emptyList()

    @Volatile
    private var viByAscii: Map<String, List<VietnameseLexicon.WordEntry>> = emptyMap()
    @Volatile
    private var enByAscii: Map<String, List<VietnameseLexicon.WordEntry>> = emptyMap()

    private val lock = Any()

    init {
        rebuildAsciiIndex()
    }

    fun updatePersonalWords(words: List<String>) {
        synchronized(lock) {
            personalWords = words
            rebuildAsciiIndex()
            cachedViHash = 0
            cachedEnHash = 0
        }
    }

    private fun rebuildAsciiIndex() {
        viByAscii = buildAsciiMap(viEntries, personalWords)
        enByAscii = buildAsciiMap(enEntries, personalWords)
    }

    private fun buildAsciiMap(
        base: List<VietnameseLexicon.WordEntry>,
        personal: List<String>
    ): Map<String, List<VietnameseLexicon.WordEntry>> {
        val grouped = HashMap<String, MutableList<VietnameseLexicon.WordEntry>>(base.size)
        for (entry in base) {
            grouped.getOrPut(entry.ascii) { mutableListOf() }.add(entry)
        }
        for (pWord in personal) {
            val clean = pWord.trim()
            if (clean.isEmpty()) continue
            val ascii = VietnameseDiacritics.stripDiacritics(clean.lowercase())
            val list = grouped.getOrPut(ascii) { mutableListOf() }
            if (list.none { it.word.equals(clean, ignoreCase = true) }) {
                list.add(VietnameseLexicon.WordEntry(clean, ascii, PERSONAL_WORD_FREQ))
            }
        }
        for (list in grouped.values) {
            list.sortByDescending { it.frequency }
        }
        return grouped
    }

    fun isInSystemDictionary(word: String, language: KeyboardLanguage): Boolean {
        val lower = word.trim().lowercase()
        if (lower.isEmpty()) return true
        return when (language) {
            KeyboardLanguage.VIETNAMESE -> lower in viSystemWordSet
            KeyboardLanguage.ENGLISH -> lower in enSystemWordSet
        }
    }

    fun isKnownWord(word: String, language: KeyboardLanguage): Boolean {
        val clean = word.trim()
        if (clean.isEmpty()) return true
        if (isInSystemDictionary(clean, language)) return true
        return personalWords.any { it.equals(clean, ignoreCase = true) }
    }

    fun nextWordPredictions(previousWord: String, language: KeyboardLanguage, limit: Int = 6): List<Candidate> {
        val prev = previousWord.trim().lowercase()
        if (prev.isEmpty()) return emptyList()
        val list = when (language) {
            KeyboardLanguage.VIETNAMESE -> VietnameseLexicon.bigrams[prev]
            KeyboardLanguage.ENGLISH -> EnglishLexicon.bigrams[prev]
        } ?: return emptyList()
        return list.take(limit).map {
            Candidate(word = it, isNextWordPrediction = true)
        }
    }

    fun suggestForTap(composingWord: String, language: KeyboardLanguage, limit: Int = 8): List<Candidate> {
        val trimmed = composingWord.trim()
        if (trimmed.isEmpty()) return emptyList()
        val lower = trimmed.lowercase()
        val ascii = VietnameseDiacritics.stripDiacritics(lower)
        val byAscii = if (language == KeyboardLanguage.VIETNAMESE) viByAscii else enByAscii

        val results = LinkedHashMap<String, Candidate>()
        results[trimmed.lowercase()] = Candidate(word = trimmed, score = 10f, isDefault = true)

        val exactGroup = byAscii[ascii]
        if (exactGroup != null) {
            for (entry in exactGroup) {
                val cased = matchCasing(entry.word, trimmed)
                val key = cased.lowercase()
                if (!results.containsKey(key)) {
                    results[key] = Candidate(word = cased, score = entry.frequency.toFloat())
                }
            }
        }

        if (ascii.length >= 2 && results.size < limit) {
            val prefixMatches = mutableListOf<VietnameseLexicon.WordEntry>()
            for ((k, entries) in byAscii) {
                if (k.length > ascii.length && k.startsWith(ascii)) {
                    val top = entries.firstOrNull() ?: continue
                    if (top.frequency >= 5_000) {
                        prefixMatches.add(top)
                    }
                }
            }
            prefixMatches.sortByDescending { it.frequency }
            for (entry in prefixMatches) {
                if (results.size >= limit) break
                val cased = matchCasing(entry.word, trimmed)
                val key = cased.lowercase()
                if (!results.containsKey(key)) {
                    results[key] = Candidate(word = cased, score = entry.frequency.toFloat())
                }
            }
        }

        return results.values.take(limit)
    }

    /**
     * Convenience overload when only letter key centers are supplied.
     */
    fun decodeSwipe(
        rawTrace: List<Point2D>,
        keyCenters: Map<Char, Point2D>,
        language: KeyboardLanguage,
        capitalizeFirst: Boolean = false,
        allCaps: Boolean = false,
        maxCandidates: Int = 8
    ): List<Candidate> = decodeSwipe(
        rawTrace = rawTrace,
        geometry = SwipeGeometry(keyCenters = keyCenters),
        language = language,
        capitalizeFirst = capitalizeFirst,
        allCaps = allCaps,
        maxCandidates = maxCandidates
    )

    /**
     * Full isotropic swipe decoder with Row-1 Vietnamese diacritic gesture extraction.
     */
    fun decodeSwipe(
        rawTrace: List<Point2D>,
        geometry: SwipeGeometry,
        language: KeyboardLanguage,
        capitalizeFirst: Boolean = false,
        allCaps: Boolean = false,
        maxCandidates: Int = 8
    ): List<Candidate> {
        if (rawTrace.size < 2 || geometry.keyCenters.isEmpty()) return emptyList()

        val templates = getOrBuildTemplates(language, geometry.keyCenters)
        if (templates.isEmpty()) return emptyList()

        val extracted = if (language == KeyboardLanguage.VIETNAMESE &&
            geometry.diacriticKeys.isNotEmpty() &&
            geometry.row1BottomY > 0f
        ) {
            extractDiacriticsAndLetterTrace(rawTrace, geometry)
        } else {
            ExtractedTrace(rawTrace, null, emptySet())
        }

        val cleanedTrace = deduplicateTrace(extracted.letterTrace, minStep = geometry.keyWidth * 0.08f)
        if (cleanedTrace.isEmpty()) return emptyList()

        val kw = geometry.keyWidth.coerceAtLeast(0.05f)

        // Handle 1-letter Vietnamese words swiped with Row-1 diacritic(s)/tone
        // (e.g., u -> [horn] -> [grave] => "ừ", o -> [horn] -> [grave] => "ờ", o -> [^] -> [`] => "ồ")
        val hasSwipedDiacritic = extracted.swipedTone != null || extracted.swipedModifiers.isNotEmpty()
        if (language == KeyboardLanguage.VIETNAMESE && hasSwipedDiacritic &&
            (cleanedTrace.size == 1 || polylineLength(cleanedTrace) < kw * 0.75f)
        ) {
            return decodeSingleLetterDiacriticSwipe(
                letterPoints = cleanedTrace,
                swipedTone = extracted.swipedTone,
                swipedModifiers = extracted.swipedModifiers,
                geometry = geometry,
                capitalizeFirst = capitalizeFirst,
                allCaps = allCaps,
                maxCandidates = maxCandidates
            )
        }

        if (cleanedTrace.size < 2) return emptyList()

        val traceLoc = resamplePolyline(cleanedTrace)
        val traceShape = normalizeShape(traceLoc)
        val traceLen = polylineLength(cleanedTrace)
        val traceCorners = extractCorners(traceLoc)

        val startCandidates = nearestKeysAdaptive(cleanedTrace.first(), geometry.keyCenters, kw)
        val endCandidates = nearestKeysAdaptive(cleanedTrace.last(), geometry.keyCenters, kw)
        if (startCandidates.isEmpty() || endCandidates.isEmpty()) return emptyList()

        val minStartDist = startCandidates.values.min()
        val minEndDist = endCandidates.values.min()

        val scoredTemplates = ArrayList<Pair<WordTemplate, Float>>(64)
        for (tpl in templates) {
            val startDist = startCandidates[tpl.startChar] ?: continue
            val endDist = endCandidates[tpl.endChar] ?: continue

            if (tpl.pathLength > kw * 0.4f) {
                val ratio = traceLen / tpl.pathLength
                if (ratio !in 0.42f..2.35f) continue
            }

            // 1. Elastic ordered key-hit error (does the trace pass close to every letter in order?)
            val orderedKeyError = computeOrderedKeyError(tpl.keyPoints, traceLoc)
            if (orderedKeyError > kw * 1.45f) continue

            // 2. Reverse corner coverage (does the candidate explain every sharp corner in the trace?)
            val cornerError = computeCornerCoverageError(traceCorners, tpl.keyPoints)

            // 3. SHARK² isotropic location + normalized shape distance
            val locDist = meanPointDistance(traceLoc, tpl.locationPts)
            val shapeDist = meanPointDistance(traceShape, tpl.shapePts) * kw * 1.6f

            // 4. Strong start/end accuracy penalty
            val startExcess = (startDist - minStartDist).coerceAtLeast(0f)
            val endExcess = (endDist - minEndDist).coerceAtLeast(0f)
            val endpointPenalty = (startDist + endDist) * 0.65f + (startExcess + endExcess) * 0.95f

            val geomError = 0.42f * orderedKeyError +
                0.32f * cornerError +
                0.16f * locDist +
                0.10f * shapeDist +
                endpointPenalty

            if (geomError > kw * 2.8f) continue

            // Mild frequency prior so geometry always dominates different letter paths
            val topFreq = tpl.variants.firstOrNull()?.frequency ?: 1000
            val freqBonus = ((ln(topFreq.toDouble()).toFloat() - 7.0f).coerceAtLeast(0f)) * (kw * 0.042f)
            val finalScore = geomError - freqBonus
            scoredTemplates.add(tpl to finalScore)
        }

        if (scoredTemplates.isEmpty()) return emptyList()
        scoredTemplates.sortBy { it.second }

        val output = LinkedHashMap<String, Candidate>()
        val bestScore = scoredTemplates.first().second

        for ((tpl, tplScore) in scoredTemplates) {
            if (output.size >= maxCandidates) break
            if (output.isNotEmpty() && tplScore - bestScore > kw * 0.95f) break

            val rankedVariants = rankVariantsForTemplate(
                tpl = tpl,
                swipedTone = extracted.swipedTone,
                swipedModifiers = extracted.swipedModifiers,
                language = language
            )

            val maxVariantsForTpl = if (output.isEmpty()) 6 else 2
            var addedFromTpl = 0
            for (word in rankedVariants) {
                if (output.size >= maxCandidates || addedFromTpl >= maxVariantsForTpl) break
                val cased = applyOutputCasing(word, capitalizeFirst, allCaps)
                val key = cased.lowercase()
                if (!output.containsKey(key)) {
                    output[key] = Candidate(
                        word = cased,
                        score = tplScore,
                        isDefault = output.isEmpty()
                    )
                    addedFromTpl++
                }
            }
        }

        return output.values.toList()
    }

    /**
     * Decodes a 1-letter Vietnamese word swiped together with one or more Row-1 diacritic/tone keys
     * (e.g., "ừ", "ờ", "ồ", "ở", "à", "á", "ô", "ơ", "ư", "đ").
     */
    private fun decodeSingleLetterDiacriticSwipe(
        letterPoints: List<Point2D>,
        swipedTone: VietnameseDiacritics.Tone?,
        swipedModifiers: Set<VietnameseDiacritics.VowelModifier>,
        geometry: SwipeGeometry,
        capitalizeFirst: Boolean,
        allCaps: Boolean,
        maxCandidates: Int
    ): List<Candidate> {
        var cx = 0f
        var cy = 0f
        for (p in letterPoints) {
            cx += p.x
            cy += p.y
        }
        val anchor = Point2D(cx / letterPoints.size, cy / letterPoints.size)
        val kw = geometry.keyWidth.coerceAtLeast(0.05f)

        val nearest = geometry.keyCenters.entries
            .map { (ch, center) -> ch to hypot(anchor.x - center.x, anchor.y - center.y) }
            .sortedBy { it.second }
            .take(3)
            .filter { it.second <= kw * 1.25f }

        if (nearest.isEmpty()) return emptyList()

        val output = LinkedHashMap<String, Candidate>()
        val requestedTone = swipedTone ?: VietnameseDiacritics.Tone.NONE

        for ((ch, dist) in nearest) {
            if (output.size >= maxCandidates) break
            val baseStr = ch.toString()

            // Direct exact synthesis (handles "ừ", "ờ", "ồ", "đ", "ă", "ơ", "ư", etc.)
            var synth = baseStr
            var appliedAll = true
            for (mod in swipedModifiers) {
                val next = VietnameseDiacritics.applyModifier(synth, mod)
                if (next != null) {
                    synth = next
                } else {
                    appliedAll = false
                }
            }
            if (swipedTone != null) {
                val next = VietnameseDiacritics.applyTone(synth, swipedTone)
                if (next != null) {
                    synth = next
                } else {
                    appliedAll = false
                }
            }

            if (appliedAll && synth != baseStr) {
                val cased = applyOutputCasing(synth, capitalizeFirst, allCaps)
                val key = cased.lowercase()
                if (!output.containsKey(key)) {
                    output[key] = Candidate(
                        word = cased,
                        score = dist,
                        isDefault = output.isEmpty()
                    )
                }
            }

            // Add ranked dictionary variants for the closest 1-letter base
            if (ch == nearest.first().first) {
                val entries = viByAscii[baseStr].orEmpty()
                val ranked = entries.sortedWith(
                    compareBy<VietnameseLexicon.WordEntry> { entry ->
                        val wTone = VietnameseDiacritics.extractTone(entry.word)
                        val wMods = VietnameseDiacritics.extractModifiers(entry.word)
                        when {
                            wTone == requestedTone && wMods == swipedModifiers -> 0
                            wMods.containsAll(swipedModifiers) && (swipedTone == null || wTone == swipedTone) -> 1
                            wMods == swipedModifiers || (swipedTone != null && wTone == swipedTone) -> 2
                            else -> 3
                        }
                    }.thenByDescending { it.frequency }
                )
                for (entry in ranked) {
                    if (output.size >= maxCandidates) break
                    val cased = applyOutputCasing(entry.word, capitalizeFirst, allCaps)
                    val key = cased.lowercase()
                    if (!output.containsKey(key)) {
                        output[key] = Candidate(
                            word = cased,
                            score = dist + 0.05f,
                            isDefault = output.isEmpty()
                        )
                    }
                }
            }
        }

        return output.values.toList()
    }

    /**
     * Detects intentional excursions into Row 1 (Vietnamese tones & modifiers)
     * and strips those excursions (plus the straight upward/downward travel stalk
     * back to the nearest sharp corner) so the remaining trace cleanly matches QWERTY letters.
     */
    private fun extractDiacriticsAndLetterTrace(
        rawTrace: List<Point2D>,
        geometry: SwipeGeometry
    ): ExtractedTrace {
        val row1Y = geometry.row1BottomY
        val deepRow1Y = row1Y - geometry.rowHeight * 0.16f
        val coreRow1Y = row1Y - geometry.rowHeight * 0.35f
        val endStartRow1Y = row1Y - geometry.rowHeight * 0.08f
        val maxSnapDist = geometry.keyWidth * 0.85f

        val swipedModifiers = linkedSetOf<VietnameseDiacritics.VowelModifier>()
        var swipedTone: VietnameseDiacritics.Tone? = null

        val removedIndices = BooleanArray(rawTrace.size)

        var i = 0
        while (i < rawTrace.size) {
            if (rawTrace[i].y > row1Y) {
                i++
                continue
            }
            val segStart = i
            while (i < rawTrace.size && rawTrace[i].y <= row1Y) {
                i++
            }
            val segEnd = i - 1 // inclusive

            val isBoundary = segStart == 0 || segEnd == rawTrace.lastIndex
            var minY = Float.MAX_VALUE
            var minYIdx = segStart
            var firstDeepIdx = -1
            var lastDeepIdx = -1
            var firstCoreIdx = -1
            var lastCoreIdx = -1
            var deepMinX = Float.MAX_VALUE
            var deepMaxX = -Float.MAX_VALUE
            for (k in segStart..segEnd) {
                val p = rawTrace[k]
                if (p.y < minY) {
                    minY = p.y
                    minYIdx = k
                }
                if (p.y <= deepRow1Y) {
                    if (firstDeepIdx < 0) firstDeepIdx = k
                    lastDeepIdx = k
                    if (p.x < deepMinX) deepMinX = p.x
                    if (p.x > deepMaxX) deepMaxX = p.x
                }
                if (p.y <= coreRow1Y) {
                    if (firstCoreIdx < 0) firstCoreIdx = k
                    lastCoreIdx = k
                }
            }

            val qualifies = minY <= deepRow1Y || (isBoundary && minY <= endStartRow1Y)
            if (!qualifies) continue

            // Snap multiple diacritic keys when the finger stayed deep inside Row 1 across >= 0.85 key width
            val samplePts = if (firstDeepIdx in 0..<lastDeepIdx &&
                deepMaxX - deepMinX >= geometry.keyWidth * 0.85f
            ) {
                val anchors = ArrayList<Point2D>(4)
                // Detect explicit turning corners inside the Row-1 excursion (e.g., o -> ^ -> `)
                var k = (segStart + 1).coerceAtLeast(1)
                while (k <= (segEnd - 1).coerceAtMost(rawTrace.lastIndex - 1)) {
                    if (rawTrace[k].y <= deepRow1Y &&
                        isSharpTurn(rawTrace[k - 1], rawTrace[k], rawTrace[k + 1], cosThreshold = 0.82f)
                    ) {
                        anchors.add(rawTrace[k])
                        k += 2
                    } else {
                        k++
                    }
                }
                val startAnchor = rawTrace[if (firstCoreIdx >= 0) firstCoreIdx else firstDeepIdx]
                val endAnchor = rawTrace[if (segEnd == rawTrace.lastIndex) segEnd else if (lastCoreIdx >= 0) lastCoreIdx else lastDeepIdx]
                if (anchors.none { hypot(it.x - startAnchor.x, it.y - startAnchor.y) < geometry.keyWidth * 0.7f }) {
                    anchors.add(0, startAnchor)
                }
                if (anchors.none { hypot(it.x - endAnchor.x, it.y - endAnchor.y) < geometry.keyWidth * 0.7f }) {
                    anchors.add(endAnchor)
                }
                anchors
            } else {
                listOf(rawTrace[minYIdx])
            }
            for (pt in samplePts) {
                val matched = geometry.diacriticKeys
                    .minByOrNull { hypot(pt.x - it.center.x, pt.y - it.center.y) }
                if (matched != null && hypot(pt.x - matched.center.x, pt.y - matched.center.y) <= maxSnapDist) {
                    if (matched.tone != null) swipedTone = matched.tone
                    if (matched.modifier != null) swipedModifiers.add(matched.modifier)
                }
            }

            // Mark Row 1 excursion itself as removed
            for (k in segStart..segEnd) {
                removedIndices[k] = true
            }

            // Trim straight upward travel stalk right before entering Row 1 (stop at first sharp turn)
            var b = segStart - 1
            while (b > 0) {
                val prev = rawTrace[b - 1]
                val cur = rawTrace[b]
                val next = rawTrace[b + 1]
                val goingUp = next.y < cur.y
                if (!goingUp) break
                if (isSharpTurn(prev, cur, next, cosThreshold = 0.72f)) {
                    // Keep 'cur' because it's the actual letter corner before heading up!
                    break
                }
                removedIndices[b] = true
                b--
            }

            // Trim straight downward travel stalk right after leaving Row 1 (stop at first sharp turn)
            var f = segEnd + 1
            while (f < rawTrace.lastIndex) {
                val prev = rawTrace[f - 1]
                val cur = rawTrace[f]
                val next = rawTrace[f + 1]
                val goingDown = cur.y > prev.y
                if (!goingDown) break
                if (isSharpTurn(prev, cur, next, cosThreshold = 0.72f)) {
                    // Keep 'cur' because it's the actual letter corner after descending!
                    break
                }
                removedIndices[f] = true
                f++
            }
        }

        val remaining = ArrayList<Point2D>(rawTrace.size)
        for (idx in rawTrace.indices) {
            if (!removedIndices[idx]) {
                remaining.add(rawTrace[idx])
            }
        }
        return ExtractedTrace(
            letterTrace = remaining,
            swipedTone = swipedTone,
            swipedModifiers = swipedModifiers
        )
    }

    private fun isSharpTurn(a: Point2D, b: Point2D, c: Point2D, cosThreshold: Float): Boolean {
        val v1x = b.x - a.x
        val v1y = b.y - a.y
        val v2x = c.x - b.x
        val v2y = c.y - b.y
        val l1 = hypot(v1x, v1y)
        val l2 = hypot(v2x, v2y)
        if (l1 < 1e-4f || l2 < 1e-4f) return false
        val cos = (v1x * v2x + v1y * v2y) / (l1 * l2)
        return cos < cosThreshold
    }

    private fun rankVariantsForTemplate(
        tpl: WordTemplate,
        swipedTone: VietnameseDiacritics.Tone?,
        swipedModifiers: Set<VietnameseDiacritics.VowelModifier>,
        language: KeyboardLanguage
    ): List<String> {
        if (language != KeyboardLanguage.VIETNAMESE) {
            return tpl.variants.map { it.word }
        }

        val hasSwipedDiacritic = swipedTone != null || swipedModifiers.isNotEmpty()
        if (!hasSwipedDiacritic) {
            // User swiped plain QWERTY letters only: prefer exact unaccented word (e.g. "dang")
            // when it exists in the dictionary, followed by top accented variants ("đang", "dáng"...)
            val plain = tpl.variants.firstOrNull { it.word.equals(tpl.ascii, ignoreCase = true) }
            if (plain != null) {
                val list = ArrayList<String>(tpl.variants.size)
                list.add(plain.word)
                for (v in tpl.variants) {
                    if (!v.word.equals(plain.word, ignoreCase = true)) {
                        list.add(v.word)
                    }
                }
                return list
            }
            return tpl.variants.map { it.word }
        }

        // User intentionally swiped one or more Row-1 diacritics/tones
        val requestedTone = swipedTone ?: VietnameseDiacritics.Tone.NONE
        val ranked = tpl.variants.sortedWith(
            compareBy<VietnameseLexicon.WordEntry> { entry ->
                val wTone = VietnameseDiacritics.extractTone(entry.word)
                val wMods = VietnameseDiacritics.extractModifiers(entry.word)
                val exactTone = wTone == requestedTone
                val exactMods = wMods == swipedModifiers
                val hasAllMods = wMods.containsAll(swipedModifiers)
                when {
                    exactTone && exactMods -> 0
                    hasAllMods && (swipedTone == null || wTone == swipedTone) -> 1
                    exactMods || (swipedTone != null && wTone == swipedTone) -> 2
                    else -> 3
                }
            }.thenByDescending { it.frequency }
        )

        val out = LinkedHashSet<String>()
        // If no exact tier-0 match existed in variants, synthesize directly from ascii + swiped marks
        val topEntry = ranked.firstOrNull()
        val topIsExact = topEntry != null &&
            VietnameseDiacritics.extractTone(topEntry.word) == requestedTone &&
            VietnameseDiacritics.extractModifiers(topEntry.word) == swipedModifiers

        if (!topIsExact) {
            var synth: String = tpl.ascii
            for (mod in swipedModifiers) {
                synth = VietnameseDiacritics.applyModifier(synth, mod) ?: synth
            }
            if (swipedTone != null) {
                synth = VietnameseDiacritics.applyTone(synth, swipedTone) ?: synth
            }
            if (synth.lowercase() in viSystemWordSet) {
                out.add(synth)
            }
        }

        for (entry in ranked) {
            out.add(entry.word)
        }
        return out.toList()
    }

    /**
     * Monotonic DP aligning candidate key centers K[0..m-1] to resampled trace points T[0..N-1]
     * with K[0] anchored at T[0] and K[m-1] anchored at T[N-1].
     * Measures how accurately the trace passed through every key of the candidate word in order.
     */
    private fun computeOrderedKeyError(keys: List<Point2D>, traceLoc: FloatArray): Float {
        val m = keys.size
        val n = RESAMPLE_COUNT
        if (m == 0) return Float.MAX_VALUE
        if (m == 1) {
            return hypot(keys[0].x - traceLoc[0], keys[0].y - traceLoc[1])
        }
        if (m == 2) {
            val d0 = hypot(keys[0].x - traceLoc[0], keys[0].y - traceLoc[1])
            val d1 = hypot(keys[1].x - traceLoc[(n - 1) * 2], keys[1].y - traceLoc[(n - 1) * 2 + 1])
            return (d0 + d1) * 0.5f
        }

        val prev = FloatArray(n) { Float.POSITIVE_INFINITY }
        val cur = FloatArray(n)
        prev[0] = hypot(keys[0].x - traceLoc[0], keys[0].y - traceLoc[1])

        for (j in 1 until m - 1) {
            val kx = keys[j].x
            val ky = keys[j].y
            var prefMin = Float.POSITIVE_INFINITY
            for (t in 0 until n) {
                if (prev[t] < prefMin) prefMin = prev[t]
                val d = hypot(kx - traceLoc[t * 2], ky - traceLoc[t * 2 + 1])
                cur[t] = prefMin + d
            }
            System.arraycopy(cur, 0, prev, 0, n)
        }

        var bestPrev = Float.POSITIVE_INFINITY
        for (t in 0 until n) {
            if (prev[t] < bestPrev) bestPrev = prev[t]
        }
        val lastD = hypot(keys[m - 1].x - traceLoc[(n - 1) * 2], keys[m - 1].y - traceLoc[(n - 1) * 2 + 1])
        return (bestPrev + lastD) / m
    }

    /**
     * Extracts intentional turning points (corners) from the resampled trace, plus start & end.
     */
    private fun extractCorners(traceLoc: FloatArray): List<Point2D> {
        val n = RESAMPLE_COUNT
        val corners = ArrayList<Point2D>(8)
        corners.add(Point2D(traceLoc[0], traceLoc[1]))

        val cosVals = FloatArray(n) { 1f }
        for (i in 2 until n - 2) {
            val v1x = traceLoc[i * 2] - traceLoc[(i - 2) * 2]
            val v1y = traceLoc[i * 2 + 1] - traceLoc[(i - 2) * 2 + 1]
            val v2x = traceLoc[(i + 2) * 2] - traceLoc[i * 2]
            val v2y = traceLoc[(i + 2) * 2 + 1] - traceLoc[i * 2 + 1]
            val l1 = hypot(v1x, v1y)
            val l2 = hypot(v2x, v2y)
            if (l1 > 1e-4f && l2 > 1e-4f) {
                cosVals[i] = ((v1x * v2x + v1y * v2y) / (l1 * l2)).coerceIn(-1f, 1f)
            }
        }

        var i = 2
        while (i < n - 2) {
            if (cosVals[i] < 0.78f && cosVals[i] <= cosVals[i - 1] && cosVals[i] <= cosVals[i + 1]) {
                corners.add(Point2D(traceLoc[i * 2], traceLoc[i * 2 + 1]))
                i += 3 // avoid double-picking the same rounded corner
            } else {
                i++
            }
        }

        corners.add(Point2D(traceLoc[(n - 1) * 2], traceLoc[(n - 1) * 2 + 1]))
        return corners
    }

    /**
     * Measures how well every intentional corner in the user's swipe is covered by a key in the candidate word.
     */
    private fun computeCornerCoverageError(corners: List<Point2D>, keys: List<Point2D>): Float {
        if (corners.isEmpty() || keys.isEmpty()) return 0f
        var sum = 0f
        var worst = 0f
        for (c in corners) {
            var best = Float.MAX_VALUE
            for (k in keys) {
                val d = hypot(c.x - k.x, c.y - k.y)
                if (d < best) best = d
            }
            sum += best
            if (best > worst) worst = best
        }
        val mean = sum / corners.size
        return 0.65f * mean + 0.35f * worst
    }

    private fun deduplicateTrace(pts: List<Point2D>, minStep: Float): List<Point2D> {
        if (pts.size <= 2) return pts
        val out = ArrayList<Point2D>(pts.size)
        out.add(pts.first())
        var last = pts.first()
        for (i in 1 until pts.lastIndex) {
            val p = pts[i]
            if (hypot(p.x - last.x, p.y - last.y) >= minStep) {
                out.add(p)
                last = p
            }
        }
        out.add(pts.last())
        return out
    }

    private fun getOrBuildTemplates(
        language: KeyboardLanguage,
        keyCenters: Map<Char, Point2D>
    ): List<WordTemplate> {
        val mapHash = keyCenters.hashCode()
        synchronized(lock) {
            if (language == KeyboardLanguage.VIETNAMESE) {
                if (cachedViHash == mapHash && viTemplates.isNotEmpty()) return viTemplates
                viTemplates = buildTemplates(viByAscii, keyCenters)
                cachedViHash = mapHash
                return viTemplates
            } else {
                if (cachedEnHash == mapHash && enTemplates.isNotEmpty()) return enTemplates
                enTemplates = buildTemplates(enByAscii, keyCenters)
                cachedEnHash = mapHash
                return enTemplates
            }
        }
    }

    private fun buildTemplates(
        byAscii: Map<String, List<VietnameseLexicon.WordEntry>>,
        keyCenters: Map<Char, Point2D>
    ): List<WordTemplate> {
        val list = ArrayList<WordTemplate>(byAscii.size)
        for ((ascii, variants) in byAscii) {
            if (ascii.length < 2) continue
            val pts = ArrayList<Point2D>(ascii.length)
            var valid = true
            for (ch in ascii) {
                val center = keyCenters[ch]
                if (center == null) {
                    valid = false
                    break
                }
                if (pts.isEmpty() || pts.last() != center) {
                    pts.add(center)
                }
            }
            if (!valid || pts.isEmpty()) continue
            val locPts = resamplePolyline(pts)
            val shapePts = normalizeShape(locPts)
            val len = polylineLength(pts)
            list.add(
                WordTemplate(
                    ascii = ascii,
                    startChar = ascii.first(),
                    endChar = ascii.last(),
                    keyPoints = pts,
                    locationPts = locPts,
                    shapePts = shapePts,
                    pathLength = len,
                    variants = variants.toMutableList()
                )
            )
        }
        return list
    }

    private fun nearestKeysAdaptive(
        pt: Point2D,
        keyCenters: Map<Char, Point2D>,
        keyWidth: Float
    ): Map<Char, Float> {
        val pairs = ArrayList<Pair<Char, Float>>(keyCenters.size)
        for ((ch, center) in keyCenters) {
            pairs.add(ch to hypot(pt.x - center.x, pt.y - center.y))
        }
        pairs.sortBy { it.second }
        if (pairs.isEmpty()) return emptyMap()

        val bestDist = pairs.first().second
        val cutoff = max(keyWidth * 1.45f, bestDist + keyWidth * 0.65f)
        val result = HashMap<Char, Float>(8)
        for (i in 0 until min(4, pairs.size)) {
            val (ch, d) = pairs[i]
            if (d <= cutoff) {
                result[ch] = d
            }
        }
        return result
    }

    private fun polylineLength(pts: List<Point2D>): Float {
        var total = 0f
        for (i in 1 until pts.size) {
            total += hypot(pts[i].x - pts[i - 1].x, pts[i].y - pts[i - 1].y)
        }
        return total
    }

    private fun resamplePolyline(pts: List<Point2D>): FloatArray {
        val out = FloatArray(RESAMPLE_COUNT * 2)
        if (pts.size == 1) {
            for (i in 0 until RESAMPLE_COUNT) {
                out[i * 2] = pts[0].x
                out[i * 2 + 1] = pts[0].y
            }
            return out
        }
        val totalLen = polylineLength(pts)
        if (totalLen < 1e-5f) {
            for (i in 0 until RESAMPLE_COUNT) {
                out[i * 2] = pts[0].x
                out[i * 2 + 1] = pts[0].y
            }
            return out
        }

        val step = totalLen / (RESAMPLE_COUNT - 1)
        out[0] = pts[0].x
        out[1] = pts[0].y

        var outIdx = 1
        var accum = 0f
        var prevX = pts[0].x
        var prevY = pts[0].y
        var i = 1
        while (i < pts.size && outIdx < RESAMPLE_COUNT) {
            val curX = pts[i].x
            val curY = pts[i].y
            val segLen = hypot(curX - prevX, curY - prevY)
            if (segLen > 1e-6f && accum + segLen >= step) {
                val t = (step - accum) / segLen
                val nx = prevX + t * (curX - prevX)
                val ny = prevY + t * (curY - prevY)
                out[outIdx * 2] = nx
                out[outIdx * 2 + 1] = ny
                outIdx++
                prevX = nx
                prevY = ny
                accum = 0f
            } else {
                accum += segLen
                prevX = curX
                prevY = curY
                i++
            }
        }
        while (outIdx < RESAMPLE_COUNT) {
            out[outIdx * 2] = pts.last().x
            out[outIdx * 2 + 1] = pts.last().y
            outIdx++
        }
        return out
    }

    private fun normalizeShape(pts: FloatArray): FloatArray {
        var minX = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        var sumX = 0f
        var sumY = 0f
        for (i in 0 until RESAMPLE_COUNT) {
            val x = pts[i * 2]
            val y = pts[i * 2 + 1]
            if (x < minX) minX = x
            if (x > maxX) maxX = x
            if (y < minY) minY = y
            if (y > maxY) maxY = y
            sumX += x
            sumY += y
        }
        val cx = sumX / RESAMPLE_COUNT
        val cy = sumY / RESAMPLE_COUNT
        val scale = max(maxX - minX, maxY - minY).coerceAtLeast(1e-4f)
        val out = FloatArray(pts.size)
        for (i in 0 until RESAMPLE_COUNT) {
            out[i * 2] = (pts[i * 2] - cx) / scale
            out[i * 2 + 1] = (pts[i * 2 + 1] - cy) / scale
        }
        return out
    }

    private fun meanPointDistance(a: FloatArray, b: FloatArray): Float {
        var total = 0f
        var weightSum = 0f
        for (i in 0 until RESAMPLE_COUNT) {
            val dx = a[i * 2] - b[i * 2]
            val dy = a[i * 2 + 1] - b[i * 2 + 1]
            val edgeFactor = 1f + 0.5f * abs((i.toFloat() / (RESAMPLE_COUNT - 1)) - 0.5f) * 2f
            total += hypot(dx, dy) * edgeFactor
            weightSum += edgeFactor
        }
        return total / weightSum
    }

    private fun matchCasing(word: String, reference: String): String {
        if (reference.isEmpty()) return word
        if (reference.length > 1 && reference.all { !it.isLetter() || it.isUpperCase() }) {
            return word.uppercase()
        }
        if (reference.first().isUpperCase()) {
            return word.replaceFirstChar { it.uppercaseChar() }
        }
        return word
    }

    private fun applyOutputCasing(word: String, capitalizeFirst: Boolean, allCaps: Boolean): String {
        return when {
            allCaps -> word.uppercase()
            capitalizeFirst -> word.replaceFirstChar { it.uppercaseChar() }
            else -> word
        }
    }
}
