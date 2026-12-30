package com.neoswype.keyboard.engine

import com.neoswype.keyboard.data.KeyboardLanguage
import com.neoswype.keyboard.engine.VietnameseDiacritics.Tone
import com.neoswype.keyboard.engine.VietnameseDiacritics.VowelModifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NeoSwypeEngineTest {

    @Test
    fun vietnameseDiacritics_applyToneAndModifiersAccurately() {
        assertEquals("toán", VietnameseDiacritics.applyTone("toan", Tone.ACUTE))
        assertEquals("quá", VietnameseDiacritics.applyTone("qua", Tone.ACUTE))
        assertEquals("gì", VietnameseDiacritics.applyTone("gi", Tone.GRAVE))

        val nguoiHorn = VietnameseDiacritics.applyModifier("nguoi", VowelModifier.HORN)
        assertEquals("ngươi", nguoiHorn)
        assertEquals("người", VietnameseDiacritics.applyTone(nguoiHorn!!, Tone.GRAVE))

        val duocD = VietnameseDiacritics.applyModifier("duoc", VowelModifier.STROKE)
        val duocHorn = VietnameseDiacritics.applyModifier(duocD!!, VowelModifier.HORN)
        assertEquals("được", VietnameseDiacritics.applyTone(duocHorn!!, Tone.DOT))

        // Toggle removes tone/modifier
        assertEquals("toan", VietnameseDiacritics.applyTone("toán", Tone.ACUTE))
        assertEquals("duoc", VietnameseDiacritics.applyModifier("đuoc", VowelModifier.STROKE))

        // Preserve casing
        assertEquals(
            "Việt",
            VietnameseDiacritics.applyTone(
                VietnameseDiacritics.applyModifier("Viet", VowelModifier.CIRCUMFLEX)!!,
                Tone.DOT
            )
        )
        assertEquals("tieng", VietnameseDiacritics.stripDiacritics("tiếng"))
        assertEquals("duoc", VietnameseDiacritics.stripDiacritics("được"))
        assertEquals(Tone.ACUTE, VietnameseDiacritics.extractTone("toán"))
        assertEquals(setOf(VowelModifier.STROKE), VietnameseDiacritics.extractModifiers("đang"))
        assertEquals(setOf(VowelModifier.HORN), VietnameseDiacritics.extractModifiers("người"))
    }

    @Test
    fun swipeDecoder_plainSwipeDangReturnsDangNotDangStroke() {
        val engine = SwipeDictionaryEngine()
        val geom = buildVietnamese5RowGeometry()
        val c = geom.keyCenters

        // Swiping d -> a -> n -> g WITHOUT touching Row-1 stroke key must return "dang" as #1
        val dangTrace = interpolate(listOf(c['d']!!, c['a']!!, c['n']!!, c['g']!!))
        val results = engine.decodeSwipe(dangTrace, geom, KeyboardLanguage.VIETNAMESE)
        assertTrue("Expected non-empty results", results.isNotEmpty())
        assertEquals("Expected 'dang' as top result, got ${results.map { it.word }}", "dang", results.first().word)
        assertTrue("Expected 'đang' in suggestions ${results.map { it.word }}", results.any { it.word == "đang" })
    }

    @Test
    fun swipeDecoder_row1DiacriticSwipesProduceAccentedWords() {
        val engine = SwipeDictionaryEngine()
        val geom = buildVietnamese5RowGeometry()
        val c = geom.keyCenters

        fun diacriticPt(tone: Tone? = null, mod: VowelModifier? = null): Point2D =
            geom.diacriticKeys.first { it.tone == tone && it.modifier == mod }.center

        // 1. d -> a -> n -> g -> [stroke] => "đang"
        val dangStrokeEnd = interpolate(
            listOf(c['d']!!, c['a']!!, c['n']!!, c['g']!!, diacriticPt(mod = VowelModifier.STROKE))
        )
        val resEnd = engine.decodeSwipe(dangStrokeEnd, geom, KeyboardLanguage.VIETNAMESE)
        assertEquals("Expected 'đang', got ${resEnd.map { it.word }}", "đang", resEnd.firstOrNull()?.word)

        // 2. d -> [stroke] -> a -> n -> g => "đang"
        val dangStrokeMid = interpolate(
            listOf(c['d']!!, diacriticPt(mod = VowelModifier.STROKE), c['a']!!, c['n']!!, c['g']!!)
        )
        val resMid = engine.decodeSwipe(dangStrokeMid, geom, KeyboardLanguage.VIETNAMESE)
        assertEquals("Expected 'đang', got ${resMid.map { it.word }}", "đang", resMid.firstOrNull()?.word)

        // 3. c -> h -> a -> o -> [grave] => "chào"
        val chaoGrave = interpolate(
            listOf(c['c']!!, c['h']!!, c['a']!!, c['o']!!, diacriticPt(tone = Tone.GRAVE))
        )
        val resChao = engine.decodeSwipe(chaoGrave, geom, KeyboardLanguage.VIETNAMESE)
        assertEquals("Expected 'chào', got ${resChao.map { it.word }}", "chào", resChao.firstOrNull()?.word)

        // 4. t -> o -> a -> n -> [acute] => "toán"
        val toanAcute = interpolate(
            listOf(c['t']!!, c['o']!!, c['a']!!, c['n']!!, diacriticPt(tone = Tone.ACUTE))
        )
        val resToan = engine.decodeSwipe(toanAcute, geom, KeyboardLanguage.VIETNAMESE)
        assertEquals("Expected 'toán', got ${resToan.map { it.word }}", "toán", resToan.firstOrNull()?.word)

        // 5. a -> n -> [breve] => "ăn"
        val anBreve = interpolate(
            listOf(c['a']!!, c['n']!!, diacriticPt(mod = VowelModifier.BREVE))
        )
        val resAn = engine.decodeSwipe(anBreve, geom, KeyboardLanguage.VIETNAMESE)
        assertEquals("Expected 'ăn', got ${resAn.map { it.word }}", "ăn", resAn.firstOrNull()?.word)
    }

    @Test
    fun swipeDecoder_singleLetterVietnameseWordsWithDiacritics() {
        val engine = SwipeDictionaryEngine()
        val geom = buildVietnamese5RowGeometry()
        val c = geom.keyCenters

        fun dPt(tone: Tone? = null, mod: VowelModifier? = null): Point2D =
            geom.diacriticKeys.first { it.tone == tone && it.modifier == mod }.center

        // u -> [horn] -> [grave] => "ừ"
        val uHornGrave = interpolate(listOf(c['u']!!, dPt(mod = VowelModifier.HORN), dPt(tone = Tone.GRAVE)))
        assertEquals("ừ", engine.decodeSwipe(uHornGrave, geom, KeyboardLanguage.VIETNAMESE).firstOrNull()?.word)

        // u -> [grave] -> [horn] => "ừ" (reverse diacritic order)
        val uGraveHorn = interpolate(listOf(c['u']!!, dPt(tone = Tone.GRAVE), dPt(mod = VowelModifier.HORN)))
        assertEquals("ừ", engine.decodeSwipe(uGraveHorn, geom, KeyboardLanguage.VIETNAMESE).firstOrNull()?.word)

        // o -> [horn] -> [grave] => "ờ"
        val oHornGrave = interpolate(listOf(c['o']!!, dPt(mod = VowelModifier.HORN), dPt(tone = Tone.GRAVE)))
        assertEquals("ờ", engine.decodeSwipe(oHornGrave, geom, KeyboardLanguage.VIETNAMESE).firstOrNull()?.word)

        // o -> [^] -> [grave] => "ồ"
        val oCircGrave = interpolate(listOf(c['o']!!, dPt(mod = VowelModifier.CIRCUMFLEX), dPt(tone = Tone.GRAVE)))
        assertEquals("ồ", engine.decodeSwipe(oCircGrave, geom, KeyboardLanguage.VIETNAMESE).firstOrNull()?.word)

        // o -> [horn] -> [hook] => "ở"
        val oHornHook = interpolate(listOf(c['o']!!, dPt(mod = VowelModifier.HORN), dPt(tone = Tone.HOOK)))
        assertEquals("ở", engine.decodeSwipe(oHornHook, geom, KeyboardLanguage.VIETNAMESE).firstOrNull()?.word)

        // a -> [grave] => "à"
        val aGrave = interpolate(listOf(c['a']!!, dPt(tone = Tone.GRAVE)))
        assertEquals("à", engine.decodeSwipe(aGrave, geom, KeyboardLanguage.VIETNAMESE).firstOrNull()?.word)

        // o -> [^] => "ô"
        val oCirc = interpolate(listOf(c['o']!!, dPt(mod = VowelModifier.CIRCUMFLEX)))
        assertEquals("ô", engine.decodeSwipe(oCirc, geom, KeyboardLanguage.VIETNAMESE).firstOrNull()?.word)

        // d -> [stroke] => "đ"
        val dStroke = interpolate(listOf(c['d']!!, dPt(mod = VowelModifier.STROKE)))
        assertEquals("đ", engine.decodeSwipe(dStroke, geom, KeyboardLanguage.VIETNAMESE).firstOrNull()?.word)

        // Capitalized: Shift + u -> [horn] -> [grave] => "Ừ"
        assertEquals(
            "Ừ",
            engine.decodeSwipe(uHornGrave, geom, KeyboardLanguage.VIETNAMESE, capitalizeFirst = true).firstOrNull()?.word
        )
    }

    @Test
    fun swipeDecoder_highAccuracyAcrossManyVietnameseAndEnglishWords() {
        val engine = SwipeDictionaryEngine()
        val geom = buildVietnamese5RowGeometry()
        val c = geom.keyCenters

        // Common Vietnamese swipes (exact top-1 verification!)
        val expectedViTop1 = mapOf(
            "ko" to "ko",
            "xin" to "xin",
            "chao" to "chao",
            "dang" to "dang",
            "trong" to "trong",
            "khong" to "không",
            "nguoi" to "người",
            "duoc" to "được",
            "viet" to "việt",
            "tieng" to "tiếng",
            "nhieu" to "nhiều",
            "mot" to "một",
            "ban" to "ban",
            "nam" to "nam",
            "ngay" to "ngay"
        )

        for ((path, expected) in expectedViTop1) {
            val trace = interpolate(path.map { c[it]!! })
            val results = engine.decodeSwipe(trace, geom, KeyboardLanguage.VIETNAMESE)
            assertEquals(
                "Swipe '$path' expected '$expected' as #1, got ${results.map { it.word }}",
                expected,
                results.firstOrNull()?.word
            )
        }

        // Sloppy swipe with realistic finger offset (0.025w jitter on every waypoint)
        val sloppyDang = interpolate(
            listOf(
                Point2D(c['d']!!.x + 0.02f, c['d']!!.y - 0.015f),
                Point2D(c['a']!!.x + 0.025f, c['a']!!.y + 0.01f),
                Point2D(c['n']!!.x - 0.02f, c['n']!!.y - 0.015f),
                Point2D(c['g']!!.x + 0.015f, c['g']!!.y + 0.02f)
            )
        )
        val sloppyResults = engine.decodeSwipe(sloppyDang, geom, KeyboardLanguage.VIETNAMESE)
        assertEquals("Expected sloppy 'dang' -> 'dang', got ${sloppyResults.map { it.word }}", "dang", sloppyResults.firstOrNull()?.word)

        // English swipes
        val expectedEnTop1 = listOf("hello", "world", "swipe", "keyboard", "android", "thank")
        for (word in expectedEnTop1) {
            val trace = interpolate(word.map { c[it]!! })
            val results = engine.decodeSwipe(trace, geom, KeyboardLanguage.ENGLISH)
            assertEquals(
                "English swipe '$word' got ${results.map { it.word }}",
                word,
                results.firstOrNull()?.word
            )
        }

        // Personal dictionary word becomes swipeable
        assertFalse(engine.isKnownWord("neoswype", KeyboardLanguage.VIETNAMESE))
        engine.updatePersonalWords(listOf("neoswype"))
        assertTrue(engine.isKnownWord("neoswype", KeyboardLanguage.VIETNAMESE))
        val neoTrace = interpolate("neoswype".map { c[it]!! })
        val neoResults = engine.decodeSwipe(neoTrace, geom, KeyboardLanguage.VIETNAMESE)
        assertEquals("Expected 'neoswype' as #1, got ${neoResults.map { it.word }}", "neoswype", neoResults.firstOrNull()?.word)
    }

    /**
     * Realistic isotropic 5-row Vietnamese keyboard geometry (x/width, y/width) matching 1080x660px.
     */
    private fun buildVietnamese5RowGeometry(): SwipeGeometry {
        val kw = 0.10f
        val rh = 0.125f
        val centers = HashMap<Char, Point2D>()

        val diacritics = listOf(
            DiacriticKeyCenter(Point2D(0.05f, rh * 0.5f), tone = Tone.ACUTE),
            DiacriticKeyCenter(Point2D(0.15f, rh * 0.5f), tone = Tone.GRAVE),
            DiacriticKeyCenter(Point2D(0.25f, rh * 0.5f), tone = Tone.HOOK),
            DiacriticKeyCenter(Point2D(0.35f, rh * 0.5f), tone = Tone.TILDE),
            DiacriticKeyCenter(Point2D(0.45f, rh * 0.5f), tone = Tone.DOT),
            DiacriticKeyCenter(Point2D(0.55f, rh * 0.5f), modifier = VowelModifier.CIRCUMFLEX),
            DiacriticKeyCenter(Point2D(0.65f, rh * 0.5f), modifier = VowelModifier.HORN),
            DiacriticKeyCenter(Point2D(0.75f, rh * 0.5f), modifier = VowelModifier.BREVE),
            DiacriticKeyCenter(Point2D(0.85f, rh * 0.5f), modifier = VowelModifier.STROKE)
        )

        val r2 = "qwertyuiop"
        val r3 = "asdfghjkl"
        val r4 = "zxcvbnm"
        r2.forEachIndexed { i, ch -> centers[ch] = Point2D((i + 0.5f) * kw, rh * 1.5f) }
        r3.forEachIndexed { i, ch -> centers[ch] = Point2D(0.05f + (i + 0.5f) * (0.9f / 9f), rh * 2.5f) }
        r4.forEachIndexed { i, ch -> centers[ch] = Point2D(0.15f + (i + 0.5f) * (0.7f / 7f), rh * 3.5f) }

        return SwipeGeometry(
            keyCenters = centers,
            diacriticKeys = diacritics,
            keyWidth = kw,
            rowHeight = rh,
            row1BottomY = rh
        )
    }

    private fun interpolate(waypoints: List<Point2D>, stepsPerSeg: Int = 8): List<Point2D> {
        val out = mutableListOf<Point2D>()
        for (i in 0 until waypoints.size - 1) {
            val a = waypoints[i]
            val b = waypoints[i + 1]
            for (s in 0 until stepsPerSeg) {
                val t = s.toFloat() / stepsPerSeg
                out.add(Point2D(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t))
            }
        }
        out.add(waypoints.last())
        return out
    }
}
