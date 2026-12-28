package com.neoswype.keyboard.engine

/**
 * Clean-room compact high-frequency English lexicon (~1,000+ everyday words)
 * for English mode typing & swipe decoding.
 */
object EnglishLexicon {

    private val rawWords: String = """
        the be to of and a in that have i it for not on with he as you do at
        this but his by from they we say her she or an will my one all would there their what
        so up out if about who get which go me when make can like time no just him know take
        people into year your good some could them see other than then now look only come its over think also
        back after use two how our work first well way even new want because any these give day most us
        is are was were been has had did does doing done going went gone got getting made making said says
        hello hi hey thanks thank please sorry yes yeah ok okay sure great nice awesome cool fine welcome bye goodbye
        today tomorrow yesterday morning afternoon evening night week month year hour minute second now soon later always never
        here there where everywhere home house room office school work store shop market city country world place
        man woman boy girl child children kid kids baby friend friends family mother mom father dad brother sister wife husband
        name phone number email address message text call chat send sent reply read write type swipe keyboard screen app
        open close start stop run play pause save delete remove add edit copy cut paste undo redo search find select
        love like hate want need wish hope feel think believe remember forget understand learn study teach help ask answer
        eat drink sleep wake walk talk speak listen watch look see hear smell touch hold carry bring buy sell pay
        big small large little long short tall high low fast slow quick easy hard simple difficult old young new early late
        hot cold warm cool bright dark light heavy strong weak clean dirty full empty open closed free busy ready
        red blue green yellow orange purple pink black white gray brown gold silver
        one two three four five six seven eight nine ten hundred thousand million zero half quarter
        water food coffee tea milk bread rice meat fish chicken egg fruit apple banana cake ice cream
        car bus train plane bike road street bridge door window table chair bed book paper pen computer laptop
        music movie song game video photo picture image camera sound voice volume battery charge network internet wifi
        code build test debug fix update install download upload version branch commit push pull merge project android kotlin
        compose design layout theme dark light color size height width scale font icon button bar menu settings dictionary
        word words letter letters language english vietnamese vietnam tone mark accent space enter shift backspace
        very really quite too much many few more less most least enough almost still already yet again together alone
        between through during before under above behind around near far next last every each both either neither
        something anything nothing everything someone anyone everyone nobody somewhere anywhere everywhere
        happy sad angry tired sick healthy excited surprised worried scared calm proud glad sorry
        beautiful pretty handsome cute funny smart clever kind sweet brave honest quiet loud
        important possible impossible true false right wrong real fake same different special normal common
        problem issue error bug crash solution idea plan goal task step note list check result
        money price cost cheap expensive dollar bank card cash order ship delivery track
        doctor hospital medicine health exercise sport gym run swim football soccer basketball
        weather rain sun snow wind cloud sky star moon tree flower garden park beach sea river mountain
        dog cat bird horse cow pig sheep fish bear lion tiger monkey
        head face eye eyes ear nose mouth hand hands arm leg foot feet heart mind body hair
        shirt pants shoes hat coat dress bag watch glasses ring
        north south east west left right top bottom center middle side edge corner front
        monday tuesday wednesday thursday friday saturday sunday
        january february march april may june july august september october november december
        spring summer autumn fall winter
        because although however therefore instead meanwhile besides otherwise perhaps maybe probably certainly definitely
        actually basically especially usually generally finally recently suddenly immediately quickly slowly carefully
        create build develop design manage organize support improve increase reduce change move turn keep let put set
        show tell try leave stay live die grow fall rise stand sit lie wait meet join follow lead win lose
        begin finish continue happen appear disappear seem become remain include contain require allow prevent
        explain describe discuss agree disagree decide choose prefer enjoy miss care mind matter
        control power energy force speed rate level value quality amount total average
        system service server client data file folder database memory storage cache security privacy
        user account login password profile group team company business product market customer
        history story news report article blog post comment share link page site
        student teacher class course exam grade degree university college science math art
        travel trip hotel flight ticket map guide tour visit vacation holiday party birthday wedding
        dinner lunch breakfast snack kitchen restaurant menu bill tip
        guitar piano drum dance sing draw paint film show stage concert
        drive ride fly sail climb jump kick throw catch hit push pull lift drop
        break fix repair wash cook bake boil fry mix cut slice pour
        wear dress pack clean sweep paint build plant pick
        smile laugh cry shout whisper sing sigh yawn cough sneeze
        promise offer refuse accept invite thank apologize forgive congratulate
        check verify confirm approve reject cancel schedule book reserve
        personal custom default auto smart quick instant smooth clean modern classic
    """.trimIndent()

    val bigrams: Map<String, List<String>> = mapOf(
        "thank" to listOf("you"),
        "thanks" to listOf("a", "for", "so"),
        "good" to listOf("morning", "night", "afternoon", "evening", "job", "idea"),
        "how" to listOf("are", "is", "do", "to", "much"),
        "i" to listOf("am", "have", "will", "want", "think", "like", "love"),
        "you" to listOf("are", "can", "have", "want", "know"),
        "see" to listOf("you", "the", "if"),
        "let" to listOf("me", "us"),
        "on" to listOf("the", "my", "time"),
        "in" to listOf("the", "a", "my")
    )

    fun buildEntries(): List<VietnameseLexicon.WordEntry> {
        val tokens = rawWords.split(Regex("\\s+")).filter { it.isNotBlank() }
        val seen = LinkedHashMap<String, Int>(tokens.size)
        val maxFreq = 100_000
        tokens.forEachIndexed { idx, w ->
            val lower = w.lowercase()
            val freq = (maxFreq - idx * 80).coerceAtLeast(5_000)
            if (!seen.containsKey(lower)) {
                seen[lower] = freq
            }
        }
        return seen.entries.map { (w, f) ->
            VietnameseLexicon.WordEntry(word = w, ascii = w, frequency = f)
        }
    }
}
