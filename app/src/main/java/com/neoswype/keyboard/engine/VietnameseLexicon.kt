package com.neoswype.keyboard.engine

/**
 * Clean-room Vietnamese lexicon built from:
 * 1) High-frequency core Vietnamese vocabulary & everyday abbreviations (ko, đc, ok...)
 * 2) Algorithmic Vietnamese phonology generator (valid onsets x valid rhymes x valid tones)
 *    producing ~6,500+ valid Vietnamese syllables without any proprietary dictionary files.
 */
object VietnameseLexicon {

    data class WordEntry(
        val word: String,
        val ascii: String,
        val frequency: Int
    )

    // Curated high-frequency Vietnamese syllables (descending frequency weight)
    private val highFrequencyWords: List<String> = listOf(
        // Top 100 everyday words
        "không", "có", "của", "và", "là", "một", "trong", "được", "cho", "người",
        "các", "với", "này", "để", "những", "như", "khi", "đã", "về", "tôi",
        "từ", "đó", "nhiều", "ra", "vào", "làm", "nói", "mà", "thì", "sẽ",
        "cũng", "đến", "rất", "bạn", "anh", "em", "mình", "đi", "lại", "phải",
        "nên", "trên", "sau", "hay", "nhưng", "vì", "theo", "nếu", "hơn", "nhất",
        "còn", "biết", "đang", "rồi", "chỉ", "quá", "thấy", "mới", "lên", "nhà",
        "năm", "ngày", "việt", "nam", "gì", "sao", "nào", "đây", "ở", "thế",
        "hôm", "nay", "mai", "qua", "chưa", "cần", "muốn", "thích", "yêu", "chào",
        "cảm", "ơn", "xin", "lỗi", "vâng", "dạ", "ừ", "ờ", "ồ", "ok", "ko", "đc",
        "nha", "nhé", "luôn", "thôi", "nhỉ", "à", "á", "ạ", "ô", "ơ", "ư", "ý", "ơi", "vậy", "đấy", "chứ",

        // Common verbs, adjectives, nouns, pronouns
        "bị", "bằng", "tại", "do", "bởi", "giữa", "cùng", "dưới", "trước", "ngoài",
        "khác", "cả", "mọi", "tất", "mỗi", "vài", "ít", "hết", "xong", "đủ",
        "tốt", "đẹp", "hay", "vui", "buồn", "mệt", "khỏe", "nhanh", "chậm", "lớn",
        "nhỏ", "cao", "thấp", "dài", "ngắn", "rộng", "hẹp", "nóng", "lạnh", "mát",
        "ấm", "sáng", "tối", "trắng", "đen", "đỏ", "xanh", "vàng", "tím", "hồng",
        "đúng", "sai", "thật", "giả", "dễ", "khó", "gần", "xa", "sớm", "muộn",
        "cũ", "trẻ", "già", "giàu", "nghèo", "mạnh", "yếu", "nhẹ", "nặng", "đầy",
        "trống", "sạch", "bẩn", "ngon", "dở", "ngọt", "cay", "mặn", "chua", "đắng",
        "tuyệt", "vời", "ổn", "ngầu", "đỉnh", "chuẩn", "xịn", "chất", "dễ", "thương",

        // Pronouns & family
        "chúng", "ta", "họ", "nó", "ông", "bà", "bố", "mẹ", "ba", "má",
        "cha", "con", "cháu", "chị", "cô", "chú", "bác", "cậu", "mợ", "dì",
        "dượng", "vợ", "chồng", "bạn", "bè", "thầy", "cô", "sếp", "đồng", "nghiệp",

        // Actions & tech & messaging
        "ăn", "uống", "ngủ", "nghỉ", "chơi", "học", "đọc", "viết", "gõ", "vuốt",
        "bấm", "nhấn", "chạm", "mở", "đóng", "tắt", "bật", "chạy", "dừng", "xem",
        "nghe", "nhìn", "gọi", "nhắn", "tin", "gửi", "nhận", "trả", "lời", "hỏi",
        "đáp", "kể", "bảo", "nói", "chuyện", "tìm", "kiếm", "mua", "bán", "đặt",
        "lấy", "đưa", "mang", "cầm", "giữ", "bỏ", "xóa", "thêm", "sửa", "đổi",
        "chọn", "lưu", "tải", "cài", "gỡ", "cập", "nhật", "dùng", "xài", "thử",
        "test", "check", "ship", "inbox", "rep", "add", "edit", "save", "app", "web",
        "máy", "điện", "thoại", "tính", "bàn", "phím", "màn", "hình", "loa", "pin",
        "sạc", "mạng", "wifi", "sim", "số", "ảnh", "nhạc", "phim", "game", "file",
        "bản", "gốc", "mã", "nguồn", "lỗi", "sửa", "chỉnh", "cấu", "tạo", "giao",
        "diện", "chức", "năng", "tính", "năng", "từ", "điển", "cá", "nhân", "gợi",
        "ý", "ngôn", "ngữ", "tiếng", "dấu", "chữ", "câu", "đoạn", "văn", "bản",
        "đóng", "gói", "phiên", "nhánh", "kho", "dữ", "liệu", "hệ", "thống", "ứng", "dụng",

        // Time, numbers, places
        "giờ", "phút", "giây", "tuần", "tháng", "mùa", "xuân", "hạ", "thu", "đông",
        "sáng", "trưa", "chiều", "tối", "đêm", "khuya", "bây", "lúc", "khi", "vừa",
        "một", "hai", "ba", "bốn", "năm", "sáu", "bảy", "tám", "chín", "mười",
        "trăm", "nghìn", "ngàn", "triệu", "tỷ", "chục", "đôi", "nửa", "phần", "lần",
        "tiền", "đồng", "giá", "rẻ", "đắt", "miễn", "phí", "tặng", "quà", "hàng",
        "đường", "phố", "quận", "huyện", "tỉnh", "thành", "làng", "xã", "phường", "nước",
        "nhà", "phòng", "cửa", "bàn", "ghế", "giường", "tủ", "bếp", "xe", "tàu",
        "trường", "lớp", "công", "ty", "chợ", "quán", "tiệm", "viện", "bệnh", "thuốc",
        "cơm", "phở", "bún", "bánh", "mì", "trà", "cà", "phê", "sữa", "bia",
        "thịt", "cá", "gà", "bò", "heo", "lợn", "trứng", "rau", "quả", "trái",

        // Extra common words & slang
        "thế", "nào", "đâu", "bao", "nhiêu", "mấy", "ai", "sao", "tại", "vì",
        "bởi", "nên", "mặc", "dù", "tuy", "nhiên", "nhưng", "hoặc", "hay", "nếu",
        "thì", "để", "cho", "rằng", "thậm", "chí", "ngay", "cả", "chỉ", "mới",
        "vẫn", "còn", "đều", "chắc", "chắn", "có", "thể", "không", "thể", "cần",
        "thiết", "quan", "trọng", "bình", "thường", "đặc", "biệt", "tự", "nhiên", "rõ",
        "ràng", "chính", "xác", "hoàn", "toàn", "tạm", "ổn", "khá", "hơi", "quá",
        "lắm", "ghê", "thiệt", "thật", "sự", "đúng", "vãi", "vậy", "rứa", "chi",
        "dang", "ban", "chao", "toan", "an", "co", "di", "da", "do", "nha",
        "lam", "hoa", "ngon", "tay", "tai", "chan", "long", "song", "cong", "dong",
        "phong", "bang", "hang", "mang", "sang", "trang", "lang", "vang", "tang",
        "k", "vs", "j", "z", "đk", "bt", "hnay", "ngta", "mn", "mng", "kb", "ib", "fb"
    )

    // Syllables that are virtually never written without diacritics in modern Vietnamese
    private val suppressPlainSyllables = setOf("khong")

    // Common Vietnamese next-word bigrams
    val bigrams: Map<String, List<String>> = mapOf(
        "xin" to listOf("chào", "lỗi", "cảm", "phép"),
        "chào" to listOf("bạn", "anh", "em", "mọi"),
        "cảm" to listOf("ơn", "thấy", "giác", "xúc"),
        "tuyệt" to listOf("vời", "đối"),
        "tiếng" to listOf("việt", "anh", "nói"),
        "bàn" to listOf("phím", "ghế", "làm"),
        "từ" to listOf("điển", "ngữ", "trước", "khi"),
        "không" to listOf("có", "biết", "phải", "được", "sao", "thể"),
        "ko" to listOf("có", "biết", "phải", "được", "sao"),
        "có" to listOf("thể", "phải", "gì", "không", "nhiều"),
        "đang" to listOf("làm", "ở", "đi", "chạy", "tìm"),
        "hôm" to listOf("nay", "qua"),
        "ngày" to listOf("mai", "nay", "hôm", "xưa"),
        "điện" to listOf("thoại", "tử"),
        "màn" to listOf("hình"),
        "giao" to listOf("diện", "hàng", "tiếp"),
        "chức" to listOf("năng"),
        "tính" to listOf("năng", "toán"),
        "cá" to listOf("nhân"),
        "gợi" to listOf("ý"),
        "ngôn" to listOf("ngữ"),
        "phiên" to listOf("bản"),
        "tạm" to listOf("ổn", "thời"),
        "quá" to listOf("tuyệt", "đẹp", "hay", "ngon", "nhiều"),
        "rất" to listOf("nhiều", "tốt", "đẹp", "hay", "vui"),
        "của" to listOf("bạn", "tôi", "mình", "anh", "em"),
        "mọi" to listOf("người", "thứ", "lúc"),
        "như" to listOf("thế", "vậy", "nhau")
    )

    // Standard Vietnamese phonological inventory for complete syllable generation
    private val generalOnsets = listOf(
        "", "b", "c", "ch", "d", "đ", "g", "gh", "gi", "h", "k", "kh",
        "l", "m", "n", "ng", "ngh", "nh", "p", "ph", "qu", "r", "s", "t", "th", "tr", "v", "x"
    )

    // Open & sonorant rhymes (can take all 6 tones)
    private val openRhymes = listOf(
        "a", "ai", "am", "an", "ang", "anh", "ao", "au", "ay",
        "ă", "ăm", "ăn", "ăng",
        "â", "âm", "ân", "âng", "âu", "ây",
        "e", "em", "en", "eng", "eo",
        "ê", "êm", "ên", "ênh", "êu",
        "i", "ia", "iêm", "iên", "iêng", "iêu", "im", "in", "inh", "iu",
        "o", "oa", "oai", "oam", "oan", "oang", "oanh", "oao", "oay",
        "oăm", "oăn", "oăng", "oe", "oen", "oeo", "oi", "om", "on", "ong",
        "ô", "ôi", "ôm", "ôn", "ông",
        "ơ", "ơi", "ơm", "ơn",
        "u", "ua", "uân", "uâng", "uây", "uê", "uênh", "ui", "um", "un", "ung",
        "uôi", "uôm", "uôn", "uông", "uy", "uya", "uyên", "uynh", "uyu",
        "ư", "ưa", "ươi", "ươm", "ươn", "ương", "ươu", "ưi", "ưm", "ưn", "ưng", "ưu",
        "y", "yêm", "yên", "yêng", "yêu"
    )

    // Checked stop-final rhymes (in Vietnamese, ONLY take ACUTE and DOT tones!)
    private val checkedRhymes = listOf(
        "ac", "ach", "ap", "at",
        "ăc", "ăp", "ăt",
        "âc", "âp", "ât",
        "ec", "ep", "et",
        "êch", "êp", "êt",
        "ich", "iêc", "iêp", "iêt", "ip", "it",
        "oac", "oach", "oap", "oat", "oăc", "oăt", "oc", "oet", "op", "ot",
        "ôc", "ôp", "ôt",
        "ơp", "ơt",
        "uât", "uc", "uêch", "uêt", "uôc", "uôt", "up", "ut", "uych", "uyp", "uyt",
        "ưc", "ươc", "ươp", "ươt", "ưt",
        "yêt"
    )

    private fun isValidOnsetRhyme(onset: String, rhyme: String): Boolean {
        val firstChar = rhyme[0]
        val isFrontVowel = firstChar == 'e' || firstChar == 'ê' || firstChar == 'i' || firstChar == 'y'
        if (onset == "k" || onset == "gh" || onset == "ngh") {
            if (!isFrontVowel) return false
        }
        if (onset == "c" || onset == "g" || onset == "ng") {
            if (isFrontVowel) return false
        }
        if (onset == "qu") {
            if (firstChar == 'u' || firstChar == 'ư' || firstChar == 'o' || firstChar == 'ô' || firstChar == 'ơ') {
                return false
            }
        }
        if (onset == "gi" && (firstChar == 'i' || firstChar == 'y')) {
            return false
        }
        if (onset.isNotEmpty() && firstChar == 'y') {
            // Only certain onsets precede standalone y / yê...
            if (onset !in setOf("h", "k", "l", "m", "n", "qu", "s", "t", "th", "v")) return false
            if (rhyme.length > 1 && onset != "qu") return false
        }
        if (rhyme.startsWith("oa") || rhyme.startsWith("oă") || rhyme.startsWith("oe") ||
            rhyme.startsWith("uâ") || rhyme.startsWith("uê") || rhyme.startsWith("uy")
        ) {
            if (onset in setOf("b", "m", "p", "ph", "v", "qu", "r", "gi")) return false
        }
        return true
    }

    fun buildEntries(): List<WordEntry> {
        val map = LinkedHashMap<String, Int>(8192)

        // 1. Insert curated high-frequency words with strong weights
        val maxFreq = 100_000
        highFrequencyWords.forEachIndexed { idx, raw ->
            val word = raw.lowercase()
            val freq = (maxFreq - idx * 250).coerceAtLeast(15_000)
            val prev = map[word]
            if (prev == null || freq > prev) {
                map[word] = freq
            }
        }

        // 2. Generate full Vietnamese syllable inventory
        val allTones = VietnameseDiacritics.Tone.entries
        val checkedTones = listOf(VietnameseDiacritics.Tone.ACUTE, VietnameseDiacritics.Tone.DOT)

        for (onset in generalOnsets) {
            for (rhyme in openRhymes) {
                if (!isValidOnsetRhyme(onset, rhyme)) continue
                val base = onset + rhyme
                for (tone in allTones) {
                    val syllable = if (tone == VietnameseDiacritics.Tone.NONE) {
                        base
                    } else {
                        VietnameseDiacritics.applyTone(base, tone) ?: continue
                    }
                    if (syllable in suppressPlainSyllables) continue
                    if (!map.containsKey(syllable)) {
                        map[syllable] = if (tone == VietnameseDiacritics.Tone.NONE) 1200 else 1000
                    }
                }
            }
            for (rhyme in checkedRhymes) {
                if (!isValidOnsetRhyme(onset, rhyme)) continue
                val base = onset + rhyme
                for (tone in checkedTones) {
                    val syllable = VietnameseDiacritics.applyTone(base, tone) ?: continue
                    if (!map.containsKey(syllable)) {
                        map[syllable] = 950
                    }
                }
            }
        }

        return map.entries.map { (word, freq) ->
            WordEntry(
                word = word,
                ascii = VietnameseDiacritics.stripDiacritics(word),
                frequency = freq
            )
        }
    }
}
