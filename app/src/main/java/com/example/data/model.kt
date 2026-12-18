package com.example.data

import com.squareup.moshi.JsonClass
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

val KNOWN_ROLES = listOf(
    "阿媽", "媽咪", "老婆", "丈夫", "仔", "女",
    "細妹", "哥哥", "姐姐", "照顧者", "醫生", "護士",
    "治療師", "老師", "朋友", "同事", "老闆", "陌生人"
)

val CANDIDATE_STANCES = listOf(
    "非常正面（積極接受）",
    "正面（同意支持）",
    "中性（客觀陳述）",
    "負面（表達顧慮）",
    "非常負面（強烈反對）"
)

data class CandidateReply(
    val index: Int,
    val stanceLabel: String,
    val text: String,
    val isError: Boolean = false
)

data class ConversationEntry(
    val id: Long = 0,
    val phoneIdentity: String = "",
    val timestamp: String = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
    val speaker: String,
    val question: String,
    val chosenReply: String,
    val allReplies: List<String> = emptyList(),
    val isFollowup: Boolean = false,
    val thinking: String = "",
    val genTime: Float = 0f,
    val isCustom: Boolean = false,
    val isSyncedToSheet: Boolean = false,
    val retryCount: Int = 0
)

enum class LlmBackendType {
    GEMINI_3_5_FLASH,
    CUSTOM_REMOTE_API,
    OFFLINE_SYNTHESIZER
}

data class TimeContext(
    val currentTime: String,
    val dayOfWeek: String,
    val timeOfDayLabel: String,
    val season: String
) {
    companion object {
        fun current(): TimeContext {
            val now = Calendar.getInstance()
            val hour = now.get(Calendar.HOUR_OF_DAY)
            val timeLabel = when {
                hour < 10 -> "morning"
                hour < 12 -> "late_morning"
                hour < 14 -> "afternoon"
                hour < 18 -> "evening"
                else -> "night"
            }
            val month = now.get(Calendar.MONTH) + 1
            val season = when (month) {
                in 3..5 -> "spring"
                in 6..8 -> "summer"
                in 9..11 -> "autumn"
                else -> "winter"
            }
            val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now.time)
            val dayFormat = SimpleDateFormat("EEEE", Locale.TRADITIONAL_CHINESE).format(now.time)
            return TimeContext(
                currentTime = timeFormat,
                dayOfWeek = dayFormat,
                timeOfDayLabel = timeLabel,
                season = season
            )
        }
    }
}

// User Profile representation supporting all 11 AAC domains
data class UserProfile(
    val name: String = "Patsy",
    val age: String = "年長",
    val gender: String = "女性",
    val pronouns: String = "佢",
    val nativeLanguage: String = "廣東話",
    val otherLanguages: List<String> = listOf("英文", "國語(基本）"),
    val culturalAffiliations: String = "身旁朋友，gym朋友，外國朋友",

    // Domain 2: Personality
    val styleDescription: String = "直率、有愛心、樂於助人",
    val introExtroversion: Int = 4,
    val formalityCasualness: Int = 4,
    val directness: Int = 2,
    val optimism: Int = 4,
    val humorStyle: List<String> = listOf("傻氣/玩鬧"),
    val sarcasm: String = "間中",
    val swearing: String = "好少",
    val fillerWords: List<String> = listOf("係"),

    // Domain 3: Communication Style
    val avgSentenceLength: String = "短（4–7字）",
    val catchphrases: List<String> = listOf("早晨"),
    val greetings: List<String> = listOf("早晨", "談天氣"),
    val goodbyes: List<String> = listOf("拜拜", "下次見好"),
    val yesPhrases: List<String> = listOf("好呀", "都可以"),
    val noPhrases: List<String> = listOf("唔好"),
    val thanksPhrases: List<String> = listOf("唔該", "謝謝"),
    val apologies: List<String> = listOf("sorry"),
    val dislikedPhrases: List<String> = listOf("人死唔見你死"),

    // Domain 4: Biography
    val lifeSummary: String = "爸爸過身後自主安排學業；成年後全心照顧母親、發展事業與伴侶生活；曾歷度日如年之確診歷程，一生以照顧母親為最大驕傲。",
    val formativeInfluences: String = "母親",
    val proudestMoment: String = "照顧母親",

    // Domain 5: Preferences & Values
    val foodDrinkLikes: List<String> = listOf("水果", "酒"),
    val musicLikes: List<String> = listOf("英文歌"),
    val sportsLikes: List<String> = listOf("做運動"),
    val hobbiesLikes: List<String> = listOf("看書"),
    val placesLikes: List<String> = listOf("去旅行"),
    val generalDislikes: List<String> = listOf("打架", "食煙", "說髒話"),
    val lifeMotto: String = "忘記背後、努力面前",

    // Domain 6: Relationships
    val relationshipsSummary: Map<String, String> = mapOf(
        "媽媽" to "叫「媽媽。你今天好嗎？」，孝順親近關懷",
        "Honey" to "叫伴侶「Honey」，日常稱呼「早」，語氣親密放鬆",
        "醫生" to "叫「醫生」，語氣認真正式、清晰準確講出病況",
        "工作夥伴" to "保持客氣專業莊重"
    ),

    // Domain 7: Routines & Environment
    val morningRoutine: String = "梳洗、上班、check手機，晨早較易腰痛",
    val eveningRoutine: String = "在家或做運動、飲酒放鬆",
    val weekendRoutine: String = "週末休息、看書、追劇、做運動、約朋友",
    val morningState: String = "腰痛",
    val eveningState: String = "飲酒",

    // Domain 8: Emotional & Somatic
    val painPhrases: List<String> = listOf("冤痛"),
    val fatiguePhrases: List<String> = listOf("攰呀"),
    val spasmsDescription: String = "隻腳抽筋、難受",
    val uncomfortableArea: String = "腰，常痛",
    val emotionalReactions: String = "開心時說「開心」；失落或煩躁時傾向「不說話」沉澱安靜；不需要人刻意安慰，自己有能力處理面對",
    val careRequests: List<String> = listOf("我不夠力，可以幫忙提起它嗎？", "可以幫忙取藥嗎？"),

    // Domain 11: Boundaries
    val whenUnsure: String = "提示我打字輸入",

    // Metadata & Previews
    val sourceFileName: String = "Patsy_20261030.json",
    val loadedTimestamp: String = "",
    val rawJsonPreview: String = "",
    val fullRawJson: String = ""
) {
    fun summarize(): String {
        val sb = StringBuilder()
        sb.append("【人物身份】姓名/暱稱：$name")
        val idList = mutableListOf<String>()
        if (gender.isNotBlank()) idList.add("性別：$gender")
        if (age.isNotBlank()) idList.add("年齡：$age")
        if (pronouns.isNotBlank()) idList.add("稱謂：$pronouns")
        if (nativeLanguage.isNotBlank()) idList.add("母語：$nativeLanguage")
        if (otherLanguages.isNotEmpty()) idList.add("其他語言：${otherLanguages.joinToString("、")}")
        if (culturalAffiliations.isNotBlank()) idList.add("生活圈子：$culturalAffiliations")
        if (idList.isNotEmpty()) {
            sb.append("（${idList.joinToString("，")}）")
        }
        sb.append("\n")

        if (styleDescription.isNotBlank()) {
            sb.append("【性格風格】$styleDescription")
            val pTraits = mutableListOf<String>()
            if (humorStyle.isNotEmpty()) pTraits.add("幽默風格：${humorStyle.joinToString("、")}")
            if (sarcasm.isNotBlank() && sarcasm != "從不") pTraits.add("調侃習慣：$sarcasm")
            if (swearing.isNotBlank()) pTraits.add("粗言習慣：$swearing")
            if (fillerWords.isNotEmpty()) pTraits.add("口頭過渡詞：「${fillerWords.joinToString("、")}」")
            if (pTraits.isNotEmpty()) {
                sb.append("（${pTraits.joinToString("；")}）")
            }
            sb.append("\n")
        }

        // Communication habits
        val commList = mutableListOf<String>()
        if (greetings.isNotEmpty()) commList.add("打招呼：${greetings.joinToString("、")}")
        if (goodbyes.isNotEmpty()) commList.add("告別：${goodbyes.joinToString("、")}")
        if (yesPhrases.isNotEmpty()) commList.add("同意：${yesPhrases.joinToString("、")}")
        if (noPhrases.isNotEmpty()) commList.add("拒絕：${noPhrases.joinToString("、")}")
        if (thanksPhrases.isNotEmpty()) commList.add("道謝：${thanksPhrases.joinToString("、")}")
        if (apologies.isNotEmpty()) commList.add("道歉：${apologies.joinToString("、")}")
        if (catchphrases.isNotEmpty()) commList.add("口頭禪：${catchphrases.joinToString("、")}")
        if (commList.isNotEmpty()) {
            sb.append("【日常溝通慣用語】\n★ ${commList.joinToString("；")}\n")
        }

        if (dislikedPhrases.isNotEmpty()) {
            sb.append("★ 人物忌諱詞句（請勿使用）：${dislikedPhrases.joinToString("、")}\n")
        }

        // Life background & Motto
        val lifeItems = mutableListOf<String>()
        if (lifeMotto.isNotBlank()) lifeItems.add("人生座右銘：「$lifeMotto」")
        if (lifeSummary.isNotBlank()) lifeItems.add("經歷背景：$lifeSummary")
        if (formativeInfluences.isNotBlank()) lifeItems.add("重要影響：$formativeInfluences")
        if (proudestMoment.isNotBlank()) lifeItems.add("最引以為傲：$proudestMoment")
        if (lifeItems.isNotEmpty()) {
            sb.append("【人生價值與經歷】\n★ ${lifeItems.joinToString("；")}\n")
        }

        // Preferences & Dislikes
        val likesItems = mutableListOf<String>()
        if (foodDrinkLikes.isNotEmpty()) likesItems.add("飲食喜好：${foodDrinkLikes.joinToString("、")}")
        if (musicLikes.isNotEmpty()) likesItems.add("音樂喜好：${musicLikes.joinToString("、")}")
        if (sportsLikes.isNotEmpty()) likesItems.add("運動愛好：${sportsLikes.joinToString("、")}")
        if (hobbiesLikes.isNotEmpty()) likesItems.add("興趣休閒：${hobbiesLikes.joinToString("、")}")
        if (placesLikes.isNotEmpty()) likesItems.add("喜愛地點：${placesLikes.joinToString("、")}")
        if (generalDislikes.isNotEmpty()) likesItems.add("厭惡反感：${generalDislikes.joinToString("、")}")
        if (likesItems.isNotEmpty()) {
            sb.append("【個人喜惡】\n★ ${likesItems.joinToString("；")}\n")
        }

        // Relationships map
        if (relationshipsSummary.isNotEmpty()) {
            sb.append("【對象關係與稱呼習慣】\n")
            relationshipsSummary.forEach { (rel, desc) ->
                sb.append("  - 面對「$rel」：$desc\n")
            }
        }

        // Bodily & Routines
        val somaticList = mutableListOf<String>()
        if (painPhrases.isNotEmpty()) somaticList.add("痛楚表達：${painPhrases.joinToString("、")}")
        if (fatiguePhrases.isNotEmpty()) somaticList.add("疲憊表達：${fatiguePhrases.joinToString("、")}")
        if (spasmsDescription.isNotBlank()) somaticList.add("特定不適：$spasmsDescription")
        if (uncomfortableArea.isNotBlank()) somaticList.add("常不適部位：$uncomfortableArea")
        if (careRequests.isNotEmpty()) somaticList.add("求助需要：${careRequests.joinToString("、")}")
        if (emotionalReactions.isNotBlank()) somaticList.add("情緒應對：$emotionalReactions")
        if (somaticList.isNotEmpty()) {
            sb.append("【身體感知與感受表達】\n★ ${somaticList.joinToString("；")}\n")
        }

        return sb.toString().trim()
    }

    fun toSavedJson(): String {
        val root = org.json.JSONObject()
        root.put("name", name)
        root.put("age", age)
        root.put("gender", gender)
        root.put("pronouns", pronouns)
        root.put("nativeLanguage", nativeLanguage)
        root.put("otherLanguages", org.json.JSONArray(otherLanguages))
        root.put("culturalAffiliations", culturalAffiliations)

        root.put("styleDescription", styleDescription)
        root.put("introExtroversion", introExtroversion)
        root.put("formalityCasualness", formalityCasualness)
        root.put("directness", directness)
        root.put("optimism", optimism)
        root.put("humorStyle", org.json.JSONArray(humorStyle))
        root.put("sarcasm", sarcasm)
        root.put("swearing", swearing)
        root.put("fillerWords", org.json.JSONArray(fillerWords))

        root.put("avgSentenceLength", avgSentenceLength)
        root.put("catchphrases", org.json.JSONArray(catchphrases))
        root.put("greetings", org.json.JSONArray(greetings))
        root.put("goodbyes", org.json.JSONArray(goodbyes))
        root.put("yesPhrases", org.json.JSONArray(yesPhrases))
        root.put("noPhrases", org.json.JSONArray(noPhrases))
        root.put("thanksPhrases", org.json.JSONArray(thanksPhrases))
        root.put("apologies", org.json.JSONArray(apologies))
        root.put("dislikedPhrases", org.json.JSONArray(dislikedPhrases))

        root.put("lifeSummary", lifeSummary)
        root.put("formativeInfluences", formativeInfluences)
        root.put("proudestMoment", proudestMoment)

        root.put("foodDrinkLikes", org.json.JSONArray(foodDrinkLikes))
        root.put("musicLikes", org.json.JSONArray(musicLikes))
        root.put("sportsLikes", org.json.JSONArray(sportsLikes))
        root.put("hobbiesLikes", org.json.JSONArray(hobbiesLikes))
        root.put("placesLikes", org.json.JSONArray(placesLikes))
        root.put("generalDislikes", org.json.JSONArray(generalDislikes))
        root.put("lifeMotto", lifeMotto)

        val relObj = org.json.JSONObject()
        relationshipsSummary.forEach { (k, v) -> relObj.put(k, v) }
        root.put("relationshipsSummary", relObj)

        root.put("morningRoutine", morningRoutine)
        root.put("eveningRoutine", eveningRoutine)
        root.put("weekendRoutine", weekendRoutine)
        root.put("morningState", morningState)
        root.put("eveningState", eveningState)

        root.put("painPhrases", org.json.JSONArray(painPhrases))
        root.put("fatiguePhrases", org.json.JSONArray(fatiguePhrases))
        root.put("spasmsDescription", spasmsDescription)
        root.put("uncomfortableArea", uncomfortableArea)
        root.put("emotionalReactions", emotionalReactions)
        root.put("careRequests", org.json.JSONArray(careRequests))
        root.put("whenUnsure", whenUnsure)

        root.put("sourceFileName", sourceFileName)
        root.put("loadedTimestamp", loadedTimestamp)
        root.put("rawJsonPreview", rawJsonPreview)
        root.put("fullRawJson", fullRawJson)
        return root.toString()
    }

    companion object {
        fun patsyProfile(): UserProfile = UserProfile(
            name = "Patsy",
            age = "年長",
            sourceFileName = "Patsy_20261030.json"
        )

        fun amosDefaultProfile(): UserProfile = UserProfile(
            name = "Amos (阿明)",
            age = "28",
            gender = "男性",
            pronouns = "佢",
            styleDescription = "溫柔、詳細、友善",
            catchphrases = listOf("係咪咁先", "慢慢嚟啦", "唔緊要喎", "好得意啊"),
            painPhrases = listOf("痛痛地", "好痺", "要抖下"),
            greetings = listOf("早晨啊", "哈囉", "好耐無見"),
            yesPhrases = listOf("好啊，冇問題", "OK啦，搞得掂", "我都覺"),
            noPhrases = listOf("唔好啦", "我唔係好想", "改日再算"),
            thanksPhrases = listOf("唔該晒你啊", "多謝先", "辛苦晒"),
            dislikedPhrases = emptyList(),
            lifeMotto = "隨遇而安，關懷身邊人",
            sourceFileName = "預設人物 (Amos)"
        )

        fun fromSavedJson(savedStr: String): UserProfile? {
            return try {
                val root = org.json.JSONObject(savedStr)
                val defaultProfile = UserProfile()

                fun readStringList(key: String, fallback: List<String>): List<String> {
                    val arr = root.optJSONArray(key) ?: return fallback
                    val list = mutableListOf<String>()
                    for (i in 0 until arr.length()) {
                        val s = arr.optString(i)
                        if (!s.isNullOrBlank()) list.add(s)
                    }
                    return if (list.isNotEmpty()) list else fallback
                }

                val relMap = mutableMapOf<String, String>()
                val relObj = root.optJSONObject("relationshipsSummary")
                if (relObj != null) {
                    val keys = relObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        relMap[k] = relObj.optString(k)
                    }
                }

                UserProfile(
                    name = root.optString("name", defaultProfile.name),
                    age = root.optString("age", defaultProfile.age),
                    gender = root.optString("gender", defaultProfile.gender),
                    pronouns = root.optString("pronouns", defaultProfile.pronouns),
                    nativeLanguage = root.optString("nativeLanguage", defaultProfile.nativeLanguage),
                    otherLanguages = readStringList("otherLanguages", defaultProfile.otherLanguages),
                    culturalAffiliations = root.optString("culturalAffiliations", defaultProfile.culturalAffiliations),

                    styleDescription = root.optString("styleDescription", defaultProfile.styleDescription),
                    introExtroversion = root.optInt("introExtroversion", defaultProfile.introExtroversion),
                    formalityCasualness = root.optInt("formalityCasualness", defaultProfile.formalityCasualness),
                    directness = root.optInt("directness", defaultProfile.directness),
                    optimism = root.optInt("optimism", defaultProfile.optimism),
                    humorStyle = readStringList("humorStyle", defaultProfile.humorStyle),
                    sarcasm = root.optString("sarcasm", defaultProfile.sarcasm),
                    swearing = root.optString("swearing", defaultProfile.swearing),
                    fillerWords = readStringList("fillerWords", defaultProfile.fillerWords),

                    avgSentenceLength = root.optString("avgSentenceLength", defaultProfile.avgSentenceLength),
                    catchphrases = readStringList("catchphrases", defaultProfile.catchphrases),
                    greetings = readStringList("greetings", defaultProfile.greetings),
                    goodbyes = readStringList("goodbyes", defaultProfile.goodbyes),
                    yesPhrases = readStringList("yesPhrases", defaultProfile.yesPhrases),
                    noPhrases = readStringList("noPhrases", defaultProfile.noPhrases),
                    thanksPhrases = readStringList("thanksPhrases", defaultProfile.thanksPhrases),
                    apologies = readStringList("apologies", defaultProfile.apologies),
                    dislikedPhrases = readStringList("dislikedPhrases", defaultProfile.dislikedPhrases),

                    lifeSummary = root.optString("lifeSummary", defaultProfile.lifeSummary),
                    formativeInfluences = root.optString("formativeInfluences", defaultProfile.formativeInfluences),
                    proudestMoment = root.optString("proudestMoment", defaultProfile.proudestMoment),

                    foodDrinkLikes = readStringList("foodDrinkLikes", defaultProfile.foodDrinkLikes),
                    musicLikes = readStringList("musicLikes", defaultProfile.musicLikes),
                    sportsLikes = readStringList("sportsLikes", defaultProfile.sportsLikes),
                    hobbiesLikes = readStringList("hobbiesLikes", defaultProfile.hobbiesLikes),
                    placesLikes = readStringList("placesLikes", defaultProfile.placesLikes),
                    generalDislikes = readStringList("generalDislikes", defaultProfile.generalDislikes),
                    lifeMotto = root.optString("lifeMotto", defaultProfile.lifeMotto),

                    relationshipsSummary = if (relMap.isNotEmpty()) relMap else defaultProfile.relationshipsSummary,

                    morningRoutine = root.optString("morningRoutine", defaultProfile.morningRoutine),
                    eveningRoutine = root.optString("eveningRoutine", defaultProfile.eveningRoutine),
                    weekendRoutine = root.optString("weekendRoutine", defaultProfile.weekendRoutine),
                    morningState = root.optString("morningState", defaultProfile.morningState),
                    eveningState = root.optString("eveningState", defaultProfile.eveningState),

                    painPhrases = readStringList("painPhrases", defaultProfile.painPhrases),
                    fatiguePhrases = readStringList("fatiguePhrases", defaultProfile.fatiguePhrases),
                    spasmsDescription = root.optString("spasmsDescription", defaultProfile.spasmsDescription),
                    uncomfortableArea = root.optString("uncomfortableArea", defaultProfile.uncomfortableArea),
                    emotionalReactions = root.optString("emotionalReactions", defaultProfile.emotionalReactions),
                    careRequests = readStringList("careRequests", defaultProfile.careRequests),
                    whenUnsure = root.optString("whenUnsure", defaultProfile.whenUnsure),

                    sourceFileName = root.optString("sourceFileName", defaultProfile.sourceFileName),
                    loadedTimestamp = root.optString("loadedTimestamp", ""),
                    rawJsonPreview = root.optString("rawJsonPreview", ""),
                    fullRawJson = root.optString("fullRawJson", "")
                )
            } catch (e: Exception) {
                null
            }
        }

        fun fromJson(jsonStr: String, fileName: String = "自訂人物.json"): UserProfile {
            val defaultProfile = UserProfile()
            val root = org.json.JSONObject(jsonStr)

            fun parseList(obj: org.json.JSONObject?, key: String, altKey: String? = null, fallback: List<String>): List<String> {
                val arr = obj?.optJSONArray(key)
                    ?: (if (altKey != null) obj?.optJSONArray(altKey) else null)
                    ?: root.optJSONArray(key)
                    ?: (if (altKey != null) root.optJSONArray(altKey) else null)
                    ?: return fallback
                val list = mutableListOf<String>()
                for (i in 0 until arr.length()) {
                    val s = arr.optString(i)
                    if (!s.isNullOrBlank()) list.add(s)
                }
                return if (list.isNotEmpty()) list else fallback
            }

            // 1. Identity
            val identObj = root.optJSONObject("domain_1_identity")
            val parsedName = identObj?.optString("preferred_name")?.takeIf { it.isNotBlank() }
                ?: identObj?.optString("full_name")?.takeIf { it.isNotBlank() }
                ?: root.optString("preferred_name").takeIf { it.isNotBlank() }
                ?: root.optString("name").takeIf { it.isNotBlank() }
                ?: defaultProfile.name

            val parsedAge = identObj?.optString("age")?.takeIf { it.isNotBlank() }
                ?: root.optString("age").takeIf { it.isNotBlank() }
                ?: defaultProfile.age

            val parsedGender = identObj?.optString("gender")?.takeIf { it.isNotBlank() } ?: defaultProfile.gender
            val parsedPronouns = identObj?.optString("pronouns")?.takeIf { it.isNotBlank() } ?: defaultProfile.pronouns
            val parsedNativeLang = identObj?.optString("native_language")?.takeIf { it.isNotBlank() } ?: defaultProfile.nativeLanguage
            val parsedOtherLangs = parseList(identObj, "other_languages", null, defaultProfile.otherLanguages)
            val parsedCultural = identObj?.optString("cultural_affiliations")?.takeIf { it.isNotBlank() } ?: defaultProfile.culturalAffiliations

            // 2. Personality
            val persObj = root.optJSONObject("domain_2_personality")
            val parsedStyle = persObj?.optString("three_word_style_description")?.takeIf { it.isNotBlank() }
                ?: persObj?.optString("style")?.takeIf { it.isNotBlank() }
                ?: root.optString("style_description").takeIf { it.isNotBlank() }
                ?: root.optString("style").takeIf { it.isNotBlank() }
                ?: defaultProfile.styleDescription

            val parsedIntro = persObj?.optInt("introversion_extroversion", defaultProfile.introExtroversion) ?: defaultProfile.introExtroversion
            val parsedFormality = persObj?.optInt("formality_casualness", defaultProfile.formalityCasualness) ?: defaultProfile.formalityCasualness
            val parsedDirectness = persObj?.optInt("directness", defaultProfile.directness) ?: defaultProfile.directness
            val parsedOptimism = persObj?.optInt("optimism", defaultProfile.optimism) ?: defaultProfile.optimism
            val parsedHumorStyle = parseList(persObj, "humour_style", "humor_style", defaultProfile.humorStyle)
            val parsedSarcasm = persObj?.optString("uses_sarcasm")?.takeIf { it.isNotBlank() } ?: defaultProfile.sarcasm
            val parsedSwearing = persObj?.optString("swearing")?.takeIf { it.isNotBlank() } ?: defaultProfile.swearing
            val parsedFiller = parseList(persObj, "filler_words", null, defaultProfile.fillerWords)

            // 3. Communication Style
            val commObj = root.optJSONObject("domain_3_communication_style")
            val phrasesObj = commObj?.optJSONObject("signature_phrases") ?: root.optJSONObject("signature_phrases")
            val avgSentenceLen = commObj?.optString("average_sentence_length")?.takeIf { it.isNotBlank() } ?: defaultProfile.avgSentenceLength
            val catchphrases = parseList(phrasesObj, "catchphrases", "catchphrase", defaultProfile.catchphrases)
            val greetings = parseList(phrasesObj, "greetings", "greeting", defaultProfile.greetings)
            val goodbyes = parseList(phrasesObj, "goodbyes", "goodbye", defaultProfile.goodbyes)
            val yes = parseList(phrasesObj, "yes", "yes_phrases", defaultProfile.yesPhrases)
            val no = parseList(phrasesObj, "no", "no_phrases", defaultProfile.noPhrases)
            val thanks = parseList(phrasesObj, "thanks", "thanks_phrases", defaultProfile.thanksPhrases)
            val apologies = parseList(phrasesObj, "apologies", "apology", defaultProfile.apologies)
            val disliked = parseList(commObj, "disliked_phrases", "disliked", defaultProfile.dislikedPhrases)

            // 4. Biography
            val bioObj = root.optJSONObject("domain_4_biography")
            val lifePeriodsArr = bioObj?.optJSONArray("life_periods")
            val lifeSb = StringBuilder()
            if (lifePeriodsArr != null) {
                for (i in 0 until lifePeriodsArr.length()) {
                    val p = lifePeriodsArr.optJSONObject(i) ?: continue
                    val summary = p.optString("summary")
                    if (summary.isNotBlank()) {
                        if (lifeSb.isNotEmpty()) lifeSb.append("；")
                        lifeSb.append(summary)
                    }
                }
            }
            val lifeSummary = if (lifeSb.isNotBlank()) lifeSb.toString() else defaultProfile.lifeSummary
            val influencesObj = bioObj?.optJSONObject("formative_influences")
            val formativePeople = influencesObj?.optString("people")?.takeIf { it.isNotBlank() } ?: defaultProfile.formativeInfluences
            val proudest = influencesObj?.optString("proudest_moment")?.takeIf { it.isNotBlank() } ?: defaultProfile.proudestMoment

            // 5. Preferences & Values
            val prefObj = root.optJSONObject("domain_5_preferences_values")
            val likesObj = prefObj?.optJSONObject("likes_dislikes")
            fun getLoveList(cat: String): List<String> {
                val cObj = likesObj?.optJSONObject(cat) ?: return emptyList()
                return parseList(cObj, "love", null, emptyList())
            }
            val foodLikes = getLoveList("food_drink").ifEmpty { defaultProfile.foodDrinkLikes }
            val musicLikes = getLoveList("music").ifEmpty { defaultProfile.musicLikes }
            val sportsLikes = getLoveList("sports").ifEmpty { defaultProfile.sportsLikes }
            val hobbiesLikes = getLoveList("hobbies").ifEmpty { defaultProfile.hobbiesLikes }
            val placesLikes = getLoveList("places").ifEmpty { defaultProfile.placesLikes }
            val generalDislikes = parseList(likesObj?.optJSONObject("general_dislike"), "dislike", null, defaultProfile.generalDislikes)

            val valObj = prefObj?.optJSONObject("values_opinions")
            val motto = valObj?.optString("life_motto")?.takeIf { it.isNotBlank() }
                ?: valObj?.optString("strong_opinion")?.takeIf { it.isNotBlank() }
                ?: defaultProfile.lifeMotto

            // 6. Social Map
            val socialObj = root.optJSONObject("domain_6_social_map")
            val relArray = socialObj?.optJSONArray("relationships") ?: root.optJSONArray("relationships")
            val relMap = mutableMapOf<String, String>()
            if (relArray != null) {
                for (i in 0 until relArray.length()) {
                    val r = relArray.optJSONObject(i) ?: continue
                    val id = r.optString("id").ifBlank { r.optString("role") }
                    val rName = r.optString("name")
                    val nickname = r.optString("nickname", rName)
                    val formality = r.optString("formality", "親切")
                    val greeting = r.optString("greeting")
                    if (id.isNotBlank()) {
                        val gText = if (greeting.isNotBlank()) "，稱呼/打招呼：「$greeting」" else ""
                        relMap[id] = "叫${rName.ifBlank { id }}做「$nickname」$gText，語氣$formality"
                    }
                }
            }
            val formalPeople = parseList(socialObj, "people_requiring_formality", null, emptyList())
            formalPeople.forEach { person ->
                if (!relMap.containsKey(person)) {
                    relMap[person] = "面向${person}需保持莊重正式"
                }
            }
            val finalRels = if (relMap.isNotEmpty()) relMap else defaultProfile.relationshipsSummary

            // 7. Routines & Environments
            val routinesObj = root.optJSONObject("domain_7_routines_environments")
            val timeVarObj = routinesObj?.optJSONObject("time_of_day_variations")
            val morningObj = timeVarObj?.optJSONObject("morning")
            val eveningObj = timeVarObj?.optJSONObject("evening")
            val morningState = morningObj?.optString("typical_state")?.takeIf { it.isNotBlank() } ?: defaultProfile.morningState
            val eveningState = eveningObj?.optString("typical_state")?.takeIf { it.isNotBlank() } ?: defaultProfile.eveningState
            val weekendDiff = routinesObj?.optString("weekend_differences")?.takeIf { it.isNotBlank() } ?: defaultProfile.weekendRoutine

            // 8. Emotional & Somatic Vocab
            val emoObj = root.optJSONObject("domain_8_emotional_somatic_vocab")
            val somaticObj = emoObj?.optJSONObject("somatic_states")
            val painList = parseList(somaticObj, "pain", "pain_expression", defaultProfile.painPhrases)
            val fatigueList = parseList(somaticObj, "fatigue", null, defaultProfile.fatiguePhrases)
            val specificObj = somaticObj?.optJSONObject("specific")
            val spasmText = specificObj?.optString("spasms")?.takeIf { it.isNotBlank() }
                ?: specificObj?.optString("shortness_of_breath")?.takeIf { it.isNotBlank() }
                ?: defaultProfile.spasmsDescription
            val uncomfortArea = specificObj?.optString("most_uncomfortable_area")?.takeIf { it.isNotBlank() } ?: defaultProfile.uncomfortableArea

            val emotionalStatesObj = emoObj?.optJSONObject("emotional_states")
            val happySay = emotionalStatesObj?.optJSONObject("happy")?.optString("likely_to_say")
            val sadSay = emotionalStatesObj?.optJSONObject("sad")?.optString("likely_to_say")
            val frustSay = emotionalStatesObj?.optJSONObject("frustrated")?.optString("likely_to_say")
            val comfortNote = somaticObj?.optString("comfort")

            val emoReactionSb = StringBuilder()
            if (!happySay.isNullOrBlank()) emoReactionSb.append("開心時講「$happySay」；")
            if (!sadSay.isNullOrBlank()) emoReactionSb.append("傷心難過時傾向「$sadSay」；")
            if (!frustSay.isNullOrBlank() && frustSay != sadSay) emoReactionSb.append("煩躁時傾向「$frustSay」；")
            if (!comfortNote.isNullOrBlank()) emoReactionSb.append("慰藉態度：$comfortNote。")
            val emotionalReactions = if (emoReactionSb.isNotBlank()) emoReactionSb.toString() else defaultProfile.emotionalReactions

            val careObj = emoObj?.optJSONObject("care_requests")
            val careList = mutableListOf<String>()
            val genCare = careObj?.optString("general")
            if (!genCare.isNullOrBlank()) careList.add(genCare)
            val specCare = careObj?.optString("specific")
            if (!specCare.isNullOrBlank()) careList.add(specCare)
            val careRequests = if (careList.isNotEmpty()) careList else defaultProfile.careRequests

            // 11. Consent & Boundaries
            val boundObj = root.optJSONObject("domain_11_consent_boundaries")
            val whenUnsure = boundObj?.optString("when_ai_unsure")?.takeIf { it.isNotBlank() } ?: defaultProfile.whenUnsure

            val nowStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
            val snippet = if (jsonStr.length > 300) jsonStr.take(300) + "…" else jsonStr

            return UserProfile(
                name = parsedName,
                age = parsedAge,
                gender = parsedGender,
                pronouns = parsedPronouns,
                nativeLanguage = parsedNativeLang,
                otherLanguages = parsedOtherLangs,
                culturalAffiliations = parsedCultural,

                styleDescription = parsedStyle,
                introExtroversion = parsedIntro,
                formalityCasualness = parsedFormality,
                directness = parsedDirectness,
                optimism = parsedOptimism,
                humorStyle = parsedHumorStyle,
                sarcasm = parsedSarcasm,
                swearing = parsedSwearing,
                fillerWords = parsedFiller,

                avgSentenceLength = avgSentenceLen,
                catchphrases = catchphrases,
                greetings = greetings,
                goodbyes = goodbyes,
                yesPhrases = yes,
                noPhrases = no,
                thanksPhrases = thanks,
                apologies = apologies,
                dislikedPhrases = disliked,

                lifeSummary = lifeSummary,
                formativeInfluences = formativePeople,
                proudestMoment = proudest,

                foodDrinkLikes = foodLikes,
                musicLikes = musicLikes,
                sportsLikes = sportsLikes,
                hobbiesLikes = hobbiesLikes,
                placesLikes = placesLikes,
                generalDislikes = generalDislikes,
                lifeMotto = motto,

                relationshipsSummary = finalRels,

                morningRoutine = defaultProfile.morningRoutine,
                eveningRoutine = defaultProfile.eveningRoutine,
                weekendRoutine = weekendDiff,
                morningState = morningState,
                eveningState = eveningState,

                painPhrases = painList,
                fatiguePhrases = fatigueList,
                spasmsDescription = spasmText,
                uncomfortableArea = uncomfortArea,
                emotionalReactions = emotionalReactions,
                careRequests = careRequests,
                whenUnsure = whenUnsure,

                sourceFileName = fileName,
                loadedTimestamp = nowStr,
                rawJsonPreview = snippet,
                fullRawJson = jsonStr
            )
        }
    }
}

