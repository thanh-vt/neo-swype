package com.neoswype.keyboard.engine

/**
 * Clean-room Vietnamese diacritic & tone-mark processor designed for the Swype-style
 * dedicated top-row Vietnamese accent keys (`´`, `` ` ``, `?`, `~`, `.`, `^`, `ơ/ư`, `ă`, `đ`).
 */
object VietnameseDiacritics {

    enum class Tone(val index: Int) {
        NONE(0),
        ACUTE(1),   // sắc ´
        GRAVE(2),   // huyền `
        HOOK(3),    // hỏi ̉
        TILDE(4),   // ngã ̃
        DOT(5)      // nặng ̣
    }

    enum class VowelModifier {
        CIRCUMFLEX, // ^ -> â, ê, ô
        HORN,       // ơ/ư -> ơ, ư
        BREVE,      // ă -> ă
        STROKE      // đ -> đ
    }

    // Order per base vowel group: [NONE, ACUTE, GRAVE, HOOK, TILDE, DOT]
    private val vowelTable: Map<Char, String> = mapOf(
        'a' to "aáàảãạ",
        'ă' to "ăắằẳẵặ",
        'â' to "âấầẩẫậ",
        'e' to "eéèẻẽẹ",
        'ê' to "êếềểễệ",
        'i' to "iíìỉĩị",
        'o' to "oóòỏõọ",
        'ô' to "ôốồổỗộ",
        'ơ' to "ơớờởỡợ",
        'u' to "uúùủũụ",
        'ư' to "ưứừửữự",
        'y' to "yýỳỷỹỵ"
    )

    private val charToGroupAndTone: Map<Char, Pair<Char, Tone>> = buildMap {
        for ((group, variants) in vowelTable) {
            for (tone in Tone.entries) {
                put(variants[tone.index], group to tone)
            }
        }
    }

    private val groupToAscii: Map<Char, Char> = mapOf(
        'a' to 'a', 'ă' to 'a', 'â' to 'a',
        'e' to 'e', 'ê' to 'e',
        'i' to 'i',
        'o' to 'o', 'ô' to 'o', 'ơ' to 'o',
        'u' to 'u', 'ư' to 'u',
        'y' to 'y'
    )

    private val asciiStripMap: Map<Char, Char> = buildMap {
        for ((ch, info) in charToGroupAndTone) {
            val ascii = groupToAscii[info.first] ?: info.first
            put(ch, ascii)
            put(ch.uppercaseChar(), ascii.uppercaseChar())
        }
        put('đ', 'd')
        put('Đ', 'D')
    }

    fun stripDiacritics(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            sb.append(asciiStripMap[ch] ?: ch)
        }
        return sb.toString()
    }

    fun extractTone(word: String): Tone {
        for (ch in word.lowercase()) {
            val tone = charToGroupAndTone[ch]?.second
            if (tone != null && tone != Tone.NONE) return tone
        }
        return Tone.NONE
    }

    fun extractModifiers(word: String): Set<VowelModifier> {
        val result = mutableSetOf<VowelModifier>()
        for (ch in word.lowercase()) {
            if (ch == 'đ') {
                result.add(VowelModifier.STROKE)
                continue
            }
            val group = charToGroupAndTone[ch]?.first ?: continue
            when (group) {
                'â', 'ê', 'ô' -> result.add(VowelModifier.CIRCUMFLEX)
                'ơ', 'ư' -> result.add(VowelModifier.HORN)
                'ă' -> result.add(VowelModifier.BREVE)
            }
        }
        return result
    }

    fun isVietnameseVowel(ch: Char): Boolean = ch.lowercaseChar() in charToGroupAndTone

    private fun withCase(ch: Char, upper: Boolean): Char =
        if (upper) ch.uppercaseChar() else ch

    private fun composeChar(group: Char, tone: Tone, upper: Boolean): Char {
        val row = vowelTable[group] ?: return withCase(group, upper)
        return withCase(row[tone.index], upper)
    }

    /**
     * Applies a tone mark (`´`, `` ` ``, `̉`, `̃`, `̣`) to the given Vietnamese syllable.
     * If the syllable already carries the exact same tone, the tone is removed (toggle behavior).
     * Returns null if the word has no eligible vowel.
     */
    fun applyTone(word: String, tone: Tone): String? {
        if (word.isEmpty()) return null
        val chars = word.toCharArray()
        val lower = word.lowercase()

        // Find all vowel indices (excluding 'u' in "qu" and 'i' in "gi" when followed by another vowel)
        val vowelIndices = mutableListOf<Int>()
        for (i in lower.indices) {
            if (!isVietnameseVowel(lower[i])) continue
            if (lower[i] == 'u' && i > 0 && lower[i - 1] == 'q' &&
                i + 1 < lower.length && isVietnameseVowel(lower[i + 1])
            ) {
                continue
            }
            if (lower[i] == 'i' && i > 0 && lower[i - 1] == 'g' &&
                i + 1 < lower.length && isVietnameseVowel(lower[i + 1])
            ) {
                continue
            }
            vowelIndices.add(i)
        }
        if (vowelIndices.isEmpty()) return null

        // Check existing tone across vowels
        var existingTone = Tone.NONE
        for (idx in vowelIndices) {
            val t = charToGroupAndTone[lower[idx]]?.second ?: Tone.NONE
            if (t != Tone.NONE) {
                existingTone = t
            }
        }
        val targetTone = if (existingTone == tone) Tone.NONE else tone

        // Clear all existing tones first
        for (idx in vowelIndices) {
            val group = charToGroupAndTone[lower[idx]]?.first ?: continue
            chars[idx] = composeChar(group, Tone.NONE, chars[idx].isUpperCase())
        }

        if (targetTone == Tone.NONE) {
            return String(chars)
        }

        // Determine target vowel index according to standard Vietnamese tone placement:
        // 1. Priority modified vowels: ê, ơ
        // 2. Any other modified vowel: â, ô, ă, ư
        // 3. Single vowel -> that vowel
        // 4. Two vowels: if followed by final consonant -> second vowel;
        //    else if oa/oe/uy -> second vowel (modern) or first if other open diphthong (ai, ao, au, ay, eo, eu, ia, iu, oi, ui, ua, uo...)
        // 5. Three vowels -> middle vowel (index 1)
        val groups = vowelIndices.map { charToGroupAndTone[lower[it]]!!.first }
        val targetIdx = chooseToneVowelIndex(lower, vowelIndices, groups)
        val targetGroup = charToGroupAndTone[lower[targetIdx]]!!.first
        chars[targetIdx] = composeChar(targetGroup, targetTone, chars[targetIdx].isUpperCase())
        return String(chars)
    }

    private fun chooseToneVowelIndex(
        lower: String,
        vowelIndices: List<Int>,
        groups: List<Char>
    ): Int {
        if (vowelIndices.size == 1) return vowelIndices[0]

        // Special case: "ươ" -> always on 'ơ'
        for (k in 0 until groups.size - 1) {
            if (groups[k] == 'ư' && groups[k + 1] == 'ơ') return vowelIndices[k + 1]
        }

        // Priority modified vowels ê, ơ
        groups.indexOfFirst { it == 'ê' || it == 'ơ' }.let { if (it >= 0) return vowelIndices[it] }
        // Next modified vowels â, ô, ă, ư
        groups.indexOfFirst { it == 'â' || it == 'ô' || it == 'ă' || it == 'ư' }
            .let { if (it >= 0) return vowelIndices[it] }

        if (vowelIndices.size >= 3) {
            return vowelIndices[1]
        }

        // Exactly 2 unmodified vowels
        val hasFinalConsonant = vowelIndices.last() < lower.length - 1
        if (hasFinalConsonant) {
            return vowelIndices[1]
        }
        val pair = "${groups[0]}${groups[1]}"
        return if (pair == "oa" || pair == "oe" || pair == "uy") {
            vowelIndices[1]
        } else {
            vowelIndices[0]
        }
    }

    /**
     * Applies a Vietnamese letter modifier (`^`, `ơ/ư`, `ă`, `đ`) to the current syllable.
     * Supports toggle (pressing again reverts to base letter) and handles `uo` -> `ươ`.
     * Returns null if no eligible character exists in the word.
     */
    fun applyModifier(word: String, modifier: VowelModifier): String? {
        if (word.isEmpty()) return null
        val chars = word.toCharArray()
        val lower = word.lowercase()

        when (modifier) {
            VowelModifier.STROKE -> {
                // Find the last 'd' or 'đ' in the syllable (usually index 0)
                val idx = lower.indexOfLast { it == 'd' || it == 'đ' }
                if (idx < 0) return null
                val replacement = if (lower[idx] == 'd') 'đ' else 'd'
                chars[idx] = withCase(replacement, chars[idx].isUpperCase())
                return String(chars)
            }

            VowelModifier.BREVE -> {
                // Target last 'a' / 'ă' / 'â'
                val idx = lower.indexOfLast { ch ->
                    val g = charToGroupAndTone[ch]?.first
                    g == 'a' || g == 'ă' || g == 'â'
                }
                if (idx < 0) return null
                val (group, tone) = charToGroupAndTone[lower[idx]]!!
                val newGroup = if (group == 'ă') 'a' else 'ă'
                chars[idx] = composeChar(newGroup, tone, chars[idx].isUpperCase())
                return String(chars)
            }

            VowelModifier.CIRCUMFLEX -> {
                // Target last a/e/o (or â/ê/ô/ă/ơ)
                val idx = lower.indexOfLast { ch ->
                    val g = charToGroupAndTone[ch]?.first
                    g == 'a' || g == 'â' || g == 'ă' ||
                        g == 'e' || g == 'ê' ||
                        g == 'o' || g == 'ô' || g == 'ơ'
                }
                if (idx < 0) return null
                val (group, tone) = charToGroupAndTone[lower[idx]]!!
                val newGroup = when (group) {
                    'â' -> 'a'
                    'a', 'ă' -> 'â'
                    'ê' -> 'e'
                    'e' -> 'ê'
                    'ô' -> 'o'
                    'o', 'ơ' -> 'ô'
                    else -> return null
                }
                chars[idx] = composeChar(newGroup, tone, chars[idx].isUpperCase())
                return String(chars)
            }

            VowelModifier.HORN -> {
                // Special Vietnamese rule: "uo" -> "ươ" (e.g., nguoi -> ngươi, duoc -> đươc)
                for (i in 0 until lower.length - 1) {
                    val g1 = charToGroupAndTone[lower[i]]?.first
                    val g2 = charToGroupAndTone[lower[i + 1]]?.first
                    if ((g1 == 'u' || g1 == 'ư') && (g2 == 'o' || g2 == 'ơ')) {
                        val t1 = charToGroupAndTone[lower[i]]!!.second
                        val t2 = charToGroupAndTone[lower[i + 1]]!!.second
                        val bothHorn = (g1 == 'ư' && g2 == 'ơ')
                        val newG1 = if (bothHorn) 'u' else 'ư'
                        val newG2 = if (bothHorn) 'o' else 'ơ'
                        // Move tone to 'ơ' if it was on 'u' when turning into 'ươ'
                        val finalT1 = if (!bothHorn && t1 != Tone.NONE && t2 == Tone.NONE) Tone.NONE else t1
                        val finalT2 = if (!bothHorn && t1 != Tone.NONE && t2 == Tone.NONE) t1 else t2
                        chars[i] = composeChar(newG1, finalT1, chars[i].isUpperCase())
                        chars[i + 1] = composeChar(newG2, finalT2, chars[i + 1].isUpperCase())
                        return String(chars)
                    }
                }
                // Otherwise target last o/ơ/ô/u/ư
                val idx = lower.indexOfLast { ch ->
                    val g = charToGroupAndTone[ch]?.first
                    g == 'o' || g == 'ơ' || g == 'ô' || g == 'u' || g == 'ư'
                }
                if (idx < 0) return null
                val (group, tone) = charToGroupAndTone[lower[idx]]!!
                val newGroup = when (group) {
                    'ơ' -> 'o'
                    'o', 'ô' -> 'ơ'
                    'ư' -> 'u'
                    'u' -> 'ư'
                    else -> return null
                }
                chars[idx] = composeChar(newGroup, tone, chars[idx].isUpperCase())
                return String(chars)
            }
        }
    }
}
