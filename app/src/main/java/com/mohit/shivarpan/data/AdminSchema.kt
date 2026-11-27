package com.mohit.shivarpan.data

import com.mohit.shivarpan.core.AaradhyaList
import com.mohit.shivarpan.core.BhajanCategories
import com.mohit.shivarpan.core.BookCategories
import com.mohit.shivarpan.core.DeityGroups
import com.mohit.shivarpan.core.Graph
import com.mohit.shivarpan.core.Zodiacs

enum class FieldType { TEXT, MULTILINE, NUMBER, BOOL, IMAGE, FILE, SELECT, QUESTIONS, VIDEO_ID }

data class Opt(val value: String, val label: String)

data class FieldDef(
    val key: String,
    val label: String,
    val type: FieldType = FieldType.TEXT,
    val options: List<Opt> = emptyList(),
    val required: Boolean = false,
    val hint: String = ""
)

/**
 * Admin Panel का पूरा ढाँचा यहीं से बनता है: हर collection के कौन-से field हैं।
 * नया field जोड़ना हो तो बस यहाँ एक पंक्ति जोड़ें, Admin स्क्रीन अपने-आप बन जाएगी।
 * idKeys खाली हो तो Firestore खुद ID बनाता है; वरना इन fields को "_" से जोड़कर ID बनती है।
 */
data class CollectionDef(
    val path: String,
    val title: String,
    val titleKey: String,
    val subtitleKey: String? = null,
    val idKeys: List<String> = emptyList(),
    val fields: List<FieldDef>
)

object AdminSchema {
    private fun blank() = Opt("", "— कोई नहीं —")

    private fun aaradhyaOpts() = AaradhyaList.all.map { Opt(it.id, Graph.str(it.name)) }
    private fun zodiacOpts() = Zodiacs.all.map { Opt(it.id, Graph.str(it.name)) }

    fun collections(): List<CollectionDef> = listOf(
        CollectionDef(
            "rashifal", "राशिफल", "dateKey", "signId", listOf("dateKey", "signId"),
            listOf(
                FieldDef("dateKey", "तारीख", required = true, hint = "साल-महीना-दिन, जैसे 2026-11-26"),
                FieldDef("signId", "राशि", FieldType.SELECT, zodiacOpts(), true),
                FieldDef("text", "राशिफल", FieldType.MULTILINE, required = true),
                FieldDef("caution", "संभावित समस्या / सावधानी", FieldType.MULTILINE),
                FieldDef("dos", "क्या करें", FieldType.MULTILINE),
                FieldDef("donts", "क्या न करें", FieldType.MULTILINE)
            )
        ),
        CollectionDef(
            "dailyInfo", "आज की जानकारी (राहु काल, ग्रहण, ज्ञान)", "dateKey", null, listOf("dateKey"),
            listOf(
                FieldDef("dateKey", "तारीख", required = true, hint = "जैसे 2026-11-26"),
                FieldDef("rahuKaal", "राहु काल (वैकल्पिक)", hint = "खाली छोड़ें तो ऐप खुद गणना करेगा"),
                FieldDef("eclipse", "ग्रहण की जानकारी और समय", FieldType.MULTILINE),
                FieldDef("gyaan", "आज का ज्ञान", FieldType.MULTILINE)
            )
        ),
        CollectionDef(
            "festivals", "पर्व / त्योहार", "name", "dateKey", emptyList(),
            listOf(
                FieldDef("dateKey", "तारीख", required = true, hint = "जैसे 2026-11-08"),
                FieldDef("name", "पर्व का नाम", required = true),
                FieldDef("why", "क्यों मनाया जाता है", FieldType.MULTILINE),
                FieldDef("history", "इतिहास / परंपरा", FieldType.MULTILINE),
                FieldDef("story", "संबंधित कथा / ज्ञान", FieldType.MULTILINE)
            )
        ),
        CollectionDef(
            "dailyContent", "रोज़ की कथा और श्लोक (आराध्य के अनुसार)", "title", "dateKey", listOf("dateKey", "deityId"),
            listOf(
                FieldDef("dateKey", "तारीख", required = true, hint = "जैसे 2026-11-26"),
                FieldDef("deityId", "आराध्य", FieldType.SELECT, aaradhyaOpts(), true),
                FieldDef("title", "शीर्षक", required = true),
                FieldDef("story", "कथा", FieldType.MULTILINE),
                FieldDef("shlok", "संस्कृत श्लोक", FieldType.MULTILINE),
                FieldDef("meaning", "सरल हिंदी अर्थ", FieldType.MULTILINE),
                FieldDef("usage", "सामान्य भक्ति-उपयोग / संदर्भ", FieldType.MULTILINE)
            )
        ),
        CollectionDef(
            "deities", "देवता", "name", "group", listOf("slug"),
            listOf(
                FieldDef("slug", "पहचान (अंग्रेज़ी, छोटे अक्षर)", required = true, hint = "जैसे mahadev या rudra-bhima। बाद में बदलें नहीं"),
                FieldDef("name", "नाम", required = true),
                FieldDef("group", "समूह", FieldType.SELECT, DeityGroups.all.map { Opt(it.id, Graph.str(it.title)) }, true),
                FieldDef("order", "क्रम संख्या", FieldType.NUMBER),
                FieldDef("imageUrl", "चित्र", FieldType.IMAGE),
                FieldDef("intro", "परिचय", FieldType.MULTILINE),
                FieldDef("story", "कथा", FieldType.MULTILINE),
                FieldDef("shlok", "संस्कृत श्लोक", FieldType.MULTILINE),
                FieldDef("shlokMeaning", "श्लोक का सरल हिंदी अर्थ", FieldType.MULTILINE),
                FieldDef("devotionalContext", "सामान्य भक्ति-संदर्भ", FieldType.MULTILINE)
            )
        ),
        CollectionDef(
            "temples", "दर्शन: मंदिर", "name", "place", listOf("slug"),
            listOf(
                FieldDef("slug", "पहचान (अंग्रेज़ी, छोटे अक्षर)", required = true, hint = "जैसे kashi-vishwanath"),
                FieldDef("name", "मंदिर का नाम", required = true),
                FieldDef("deityId", "किस आराध्य का", FieldType.SELECT, aaradhyaOpts(), true),
                FieldDef("place", "स्थान"),
                FieldDef("imageUrl", "चित्र", FieldType.IMAGE),
                FieldDef("intro", "छोटा परिचय", FieldType.MULTILINE),
                FieldDef("history", "इतिहास / महत्व", FieldType.MULTILINE),
                FieldDef("videoId", "दर्शन वीडियो (YouTube)", FieldType.VIDEO_ID)
            )
        ),
        CollectionDef(
            "videos", "YouTube वीडियो (भजन / दर्शन)", "title", "category", emptyList(),
            listOf(
                FieldDef("title", "शीर्षक", required = true),
                FieldDef("kind", "प्रकार", FieldType.SELECT, listOf(Opt("bhajan", "भजन"), Opt("darshan", "दर्शन")), true),
                FieldDef("category", "भजन की श्रेणी", FieldType.SELECT, BhajanCategories.all.map { Opt(it.id, Graph.str(it.name)) }),
                FieldDef("deityId", "संबंधित देवता (वैकल्पिक)", FieldType.SELECT, listOf(blank()) + aaradhyaOpts()),
                FieldDef("videoId", "YouTube वीडियो", FieldType.VIDEO_ID, required = true)
            )
        ),
        CollectionDef(
            "books", "किताबें", "title", "author", emptyList(),
            listOf(
                FieldDef("title", "किताब का नाम", required = true),
                FieldDef("author", "लेखक"),
                FieldDef("category", "श्रेणी", FieldType.SELECT, BookCategories.all.map { Opt(it.id, Graph.str(it.name)) }, true),
                FieldDef("description", "परिचय", FieldType.MULTILINE),
                FieldDef("coverUrl", "कवर चित्र", FieldType.IMAGE),
                FieldDef("fileUrl", "PDF फ़ाइल (सिर्फ़ public-domain / अनुमति वाली)", FieldType.FILE, required = true),
                FieldDef("featured", "विशेष (Featured)", FieldType.BOOL)
            )
        ),
        CollectionDef(
            "quizzes", "Quiz", "title", "topic", listOf("slug"),
            listOf(
                FieldDef("slug", "पहचान (अंग्रेज़ी, छोटे अक्षर)", required = true, hint = "जैसे dashavatar"),
                FieldDef("title", "Quiz का नाम", required = true),
                FieldDef("topic", "विषय"),
                FieldDef(
                    "questions", "प्रश्न", FieldType.QUESTIONS, required = true,
                    hint = "हर पंक्ति एक प्रश्न:\nप्रश्न | विकल्प1 | विकल्प2 | विकल्प3 | विकल्प4 | सही विकल्प की संख्या | व्याख्या (वैकल्पिक)"
                )
            )
        ),
        CollectionDef(
            "notices", "सूचनाएँ (ऐप के अंदर दिखने वाली)", "title", "route", emptyList(),
            listOf(
                FieldDef("title", "शीर्षक", required = true),
                FieldDef("body", "संदेश", FieldType.MULTILINE),
                FieldDef(
                    "route", "टैप करने पर खुलने वाली स्क्रीन", FieldType.SELECT,
                    listOf(
                        blank(), Opt("daily", "आज की कथा और श्लोक"), Opt("rashifal", "राशिफल"),
                        Opt("quizzes", "Quiz"), Opt("books", "किताबें"), Opt("bhajan", "भजन"), Opt("darshan", "दर्शन")
                    )
                )
            )
        )
    )

    fun byPath(path: String): CollectionDef? = collections().firstOrNull { it.path == path }
}

/** Quiz के प्रश्नों का सरल text-रूप <-> Firestore का सूची-रूप */
object QuizText {
    fun format(questions: Any?): String {
        val list = questions as? List<*> ?: return ""
        return list.mapNotNull { it as? Map<*, *> }.joinToString("\n") { m ->
            val options = (m["options"] as? List<*>)?.map { it.toString() } ?: emptyList()
            val correct = ((m["correct"] as? Number)?.toInt() ?: 0) + 1
            (listOf(m["text"].toString()) + options + listOf(correct.toString(), m["explanation"]?.toString().orEmpty()))
                .joinToString(" | ")
        }
    }

    /** ठीक हो तो (सूची, null); गलत हो तो (null, "पंक्ति N में गड़बड़") */
    fun parse(text: String): Pair<List<Map<String, Any>>?, String?> {
        val out = mutableListOf<Map<String, Any>>()
        text.lines().forEachIndexed { index, raw ->
            val line = raw.trim()
            if (line.isEmpty()) return@forEachIndexed
            val parts = line.split("|").map { it.trim() }
            // प्रश्न + कम से कम 2 विकल्प + सही संख्या
            val numberIdx = parts.indexOfLast { it.toIntOrNull() != null }
            if (parts.size < 4 || numberIdx < 3) return Pair(null, "पंक्ति ${index + 1} का ढाँचा ठीक नहीं है")
            val options = parts.subList(1, numberIdx)
            val correct = parts[numberIdx].toInt()
            if (correct !in 1..options.size) return Pair(null, "पंक्ति ${index + 1}: सही विकल्प की संख्या 1 से ${options.size} के बीच हो")
            val explanation = parts.drop(numberIdx + 1).joinToString(" | ")
            out += mapOf(
                "text" to parts[0],
                "options" to options,
                "correct" to (correct - 1),
                "explanation" to explanation
            )
        }
        return if (out.isEmpty()) Pair(null, "कम से कम एक प्रश्न लिखें") else Pair(out, null)
    }
}
