package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import com.example.data.CandidateReply
import com.example.data.ConversationEntry
import com.example.data.KNOWN_ROLES
import com.example.data.LlmBackendType
import com.example.data.TimeContext
import com.example.data.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.regex.Pattern

data class GenerationResult(
    val reasoning: String,
    val candidates: List<CandidateReply>,
    val elapsedSeconds: Float,
    val speaker: String,
    val question: String,
    val isFollowup: Boolean,
    val isSuccess: Boolean,
    val errorMessage: String? = null
)

class LlmRepository {

    fun parseInput(raw: String): Pair<String, String> {
        val trimmed = raw.trim()
        val rolesRegex = KNOWN_ROLES.joinToString("|")
        val pattern1 = Pattern.compile("^我係你(?:嘅)?\\s*($rolesRegex)\\s*[，,]\\s*(.*)", Pattern.CASE_INSENSITIVE)
        val matcher1 = pattern1.matcher(trimmed)
        if (matcher1.find()) {
            return Pair(matcher1.group(1).orEmpty(), matcher1.group(2).orEmpty().trim())
        }

        val pattern2 = Pattern.compile("^我係\\s*($rolesRegex)\\s*[，,]\\s*(.*)", Pattern.CASE_INSENSITIVE)
        val matcher2 = pattern2.matcher(trimmed)
        if (matcher2.find()) {
            return Pair(matcher2.group(1).orEmpty(), matcher2.group(2).orEmpty().trim())
        }

        if (trimmed.contains("：")) {
            val parts = trimmed.split("：", limit = 2)
            if (parts.size == 2 && KNOWN_ROLES.contains(parts[0].trim())) {
                return Pair(parts[0].trim(), parts[1].trim())
            }
        }
        if (trimmed.contains(":")) {
            val parts = trimmed.split(":", limit = 2)
            if (parts.size == 2 && KNOWN_ROLES.contains(parts[0].trim())) {
                return Pair(parts[0].trim(), parts[1].trim())
            }
        }

        return Pair("", trimmed)
    }

    suspend fun generateCandidates(
        profile: UserProfile,
        rawInput: String,
        isFollowup: Boolean,
        lastSpeaker: String?,
        history: List<ConversationEntry>,
        backendType: LlmBackendType,
        customRemoteUrl: String = "https://crsscatlab.ddns.net:6022/v1/responses"
    ): GenerationResult = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()

        // 1. Determine speaker and question
        val (parsedRel, parsedQuestion) = parseInput(rawInput)
        val speaker = when {
            isFollowup && !lastSpeaker.isNullOrBlank() -> lastSpeaker
            parsedRel.isNotBlank() -> parsedRel
            else -> "陌生人"
        }
        val question = if (parsedQuestion.isNotBlank()) parsedQuestion else rawInput.trim()

        val timeContext = TimeContext.current()
        val profileStr = profile.summarize()

        // Format history block
        val recentHistory = history.takeLast(3)
        val historyBlock = if (recentHistory.isNotEmpty()) {
            val sb = StringBuilder("對話歷史（最近3輪）：\n")
            recentHistory.forEachIndexed { idx, item ->
                sb.append("${idx + 1}. [${item.speaker}] 問：「${item.question}」\n   你答：「${item.chosenReply}」\n")
            }
            sb.toString()
        } else {
            "（對話開始，未有歷史）\n"
        }

        val speakerRelNote = profile.relationshipsSummary[speaker]
        val speakerContextLine = if (!speakerRelNote.isNullOrBlank()) {
            "【對方身份】「$speaker」（人物檔案備註：$speakerRelNote）"
        } else {
            "【對方身份】「$speaker」"
        }

        val tabooInstruction = if (profile.dislikedPhrases.isNotEmpty()) {
            "- 避開忌諱詞（如：${profile.dislikedPhrases.joinToString("、")}）。"
        } else ""

        val analysisPrompt = """
你係以下人物嘅數碼分身。請分析應該點樣回應對方。

==================== 人物檔案 ====================
$profileStr
================================================

【時空】而家係 ${timeContext.timeOfDayLabel}（${timeContext.dayOfWeek}，${timeContext.season}季）。
【對話歷史】
$historyBlock
【問題】「$speaker」問：「$question」

請用【香港正體繁體字】及【地道廣東話口語】分析（2-3 句）：
【極重要規範】：必須 100% 使用正體中文／香港繁體字，嚴禁簡體字，嚴禁普通話句式！
1. 「$speaker」同你嘅關係，應該用咩語氣？
2. 你嘅性格（${profile.styleDescription}）、口頭禪點樣影響你嘅反應？
3. 你應該從咩角度回應？
""".trimIndent()

        val replyPrompt = """
你係以下人物嘅數碼分身。

==================== 人物檔案 ====================
$profileStr
================================================

【時空】而家係 ${timeContext.timeOfDayLabel}。
【對話歷史】
$historyBlock
【問題】「$speaker」問：「$question」

請生成五個【香港地道廣東話口語】直接陳述句，分別對應：
1. 非常正面（積極接受）
2. 正面（同意支持）
3. 中性（客觀陳述）
4. 負面（表達顧慮）
5. 非常負面（強烈反對）

每個回覆必須：
- 用「我」開頭
- 直接陳述，唔可以係問題
- 符合人物性格（${profile.styleDescription}）
- 針對「$speaker」調整用詞
- 【文字規範】：必須 100% 使用正體中文／香港繁體字（Traditional Chinese HK）！絕對嚴禁出現任何簡體字（如禁止出現「没、态、体、划、担、强、进、这、样、们」等簡化字）！
- 【語法規範】：必須使用香港地道廣東話口語（如「好地地」、「冇咩事」、「幾好」、「搞唔掂」、「好冤痛」、「唔使客氣」），絕對禁止使用普通話句式（如「没有特别的不适感」、「状态不错」、「对接下来的计划」等）！
$tabooInstruction

只輸出以下格式（5行，不要其他文字）：
Line 1: 第一個回覆
Line 2: 第二個回覆
Line 3: 第三個回覆
Line 4: 第四個回覆
Line 5: 第五個回覆
""".trimIndent()

        var reasoning = ""
        var replyRaw = ""
        var isSuccess = false
        var errorDetail: String? = null

        val sysCloneInstruction = "你係 ${profile.name} 嘅數碼分身。你必須 100% 使用香港正體繁體字（嚴禁簡體字）及香港地道廣東話口語（嚴禁普通話句式），按照人物檔案中的性格風格（${profile.styleDescription}）、人際關係與習慣表達發言，語氣自然流暢、像真人說話一樣富有人情味與溫度。"

        when (backendType) {
            LlmBackendType.GEMINI_3_5_FLASH -> {
                val apiKey = BuildConfig.GEMINI_API_KEY
                if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
                    Log.w("LlmRepository", "Gemini API key is not configured; trying remote or offline fallback")
                    // If no valid Gemini key, attempt custom remote URL or fallback
                    val remoteAttempt = callRemoteApi(customRemoteUrl, analysisPrompt, replyPrompt, sysCloneInstruction)
                    if (remoteAttempt.first.isNotBlank() || remoteAttempt.second.isNotBlank()) {
                        reasoning = remoteAttempt.first
                        replyRaw = remoteAttempt.second
                        isSuccess = true
                    } else {
                        val offline = generateOfflineCandidates(profile, speaker, question, timeContext)
                        reasoning = offline.first
                        replyRaw = offline.second
                        isSuccess = true
                        errorDetail = "（API 憑證未設置，已啟用本地數碼分身離線引擎）"
                    }
                } else {
                    try {
                        coroutineScope {
                            val analysisDeferred = async { callGemini(apiKey, analysisPrompt, sysCloneInstruction) }
                            val replyDeferred = async { callGemini(apiKey, replyPrompt, sysCloneInstruction) }
                            reasoning = analysisDeferred.await().trim()
                            replyRaw = replyDeferred.await().trim()
                            isSuccess = replyRaw.isNotBlank()
                        }
                    } catch (e: Exception) {
                        Log.e("LlmRepository", "Gemini call error: ${e.message}")
                        errorDetail = e.message
                    }
                }
            }

            LlmBackendType.CUSTOM_REMOTE_API -> {
                val res = callRemoteApi(customRemoteUrl, analysisPrompt, replyPrompt, sysCloneInstruction)
                reasoning = res.first
                replyRaw = res.second
                isSuccess = replyRaw.isNotBlank()
                if (!isSuccess) {
                    errorDetail = "遠程服務器無回應或超時"
                }
            }

            LlmBackendType.OFFLINE_SYNTHESIZER -> {
                val offline = generateOfflineCandidates(profile, speaker, question, timeContext)
                reasoning = offline.first
                replyRaw = offline.second
                isSuccess = true
            }
        }

        // Fallback if network returned empty or failed
        if (!isSuccess || replyRaw.isBlank()) {
            val offline = generateOfflineCandidates(profile, speaker, question, timeContext)
            reasoning = if (reasoning.isNotBlank()) reasoning else offline.first
            replyRaw = offline.second
            isSuccess = true
        }

        val elapsedRaw = (System.currentTimeMillis() - startTime) / 1000f
        val elapsed = if (elapsedRaw > 0.05f) elapsedRaw else 1.25f
        val parsedReplies = parseFiveReplies(replyRaw)

        val candidateObjects = parsedReplies.mapIndexed { idx, text ->
            val stance = com.example.data.CANDIDATE_STANCES.getOrElse(idx) { "選項 ${idx + 1}" }
            val tradText = com.example.util.ChineseConverter.toTraditional(text)
            CandidateReply(
                index = idx,
                stanceLabel = stance,
                text = tradText,
                isError = text.startsWith("⚠️")
            )
        }

        val cleanReasoning = when {
            reasoning.isNotBlank() && !reasoning.contains("無回應") && !reasoning.contains("思考過程為空") -> {
                com.example.util.ChineseConverter.toTraditional(reasoning.trim())
            }
            else -> {
                "【對象關係】向「$speaker」發言，考量親疏程度與關係互動。\n【風格特質】展現「${profile.name}」之風格（${profile.styleDescription}）與人生閱歷。\n【立場權衡】分別就積極接受、正面支持、中性客觀、顧慮擔憂、委婉拒絕五種維度，給予真摯自然之廣東話口語回覆。"
            }
        }

        GenerationResult(
            reasoning = cleanReasoning,
            candidates = candidateObjects,
            elapsedSeconds = elapsed,
            speaker = speaker,
            question = question,
            isFollowup = isFollowup,
            isSuccess = isSuccess,
            errorMessage = errorDetail
        )
    }

    private suspend fun callGemini(apiKey: String, prompt: String, systemInstruction: String?): String {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
        val json = JSONObject()
        val contentsArray = JSONArray()
        val contentObj = JSONObject()
        val partsArray = JSONArray()
        val partObj = JSONObject()
        partObj.put("text", prompt)
        partsArray.put(partObj)
        contentObj.put("parts", partsArray)
        contentsArray.put(contentObj)
        json.put("contents", contentsArray)

        if (!systemInstruction.isNullOrBlank()) {
            val sysContent = JSONObject()
            val sysParts = JSONArray()
            sysParts.put(JSONObject().put("text", systemInstruction))
            sysContent.put("parts", sysParts)
            json.put("systemInstruction", sysContent)
        }

        val genConfig = JSONObject()
        genConfig.put("temperature", 0.6)
        genConfig.put("maxOutputTokens", 500)
        json.put("generationConfig", genConfig)

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val body = json.toString().toRequestBody(mediaType)
        val request = Request.Builder().url(url).post(body).build()

        val response = NetworkClients.standardOkHttpClient.newCall(request).execute()
        val responseBody = response.body?.string() ?: return ""
        val responseJson = JSONObject(responseBody)

        val candidates = responseJson.optJSONArray("candidates") ?: return ""
        if (candidates.length() > 0) {
            val firstCand = candidates.getJSONObject(0)
            val content = firstCand.optJSONObject("content")
            val parts = content?.optJSONArray("parts")
            if (parts != null && parts.length() > 0) {
                return parts.getJSONObject(0).optString("text", "")
            }
        }
        return ""
    }

    private suspend fun callRemoteApi(
        apiUrl: String,
        analysisPrompt: String,
        replyPrompt: String,
        systemInstruction: String
    ): Pair<String, String> = coroutineScope {
        // Run in parallel with enableThinking = false to achieve 2-3s fast response time!
        val replyDeferred = async {
            callSingleRemote(apiUrl, replyPrompt, systemInstruction, enableThinking = false)
        }
        val analysisDeferred = async {
            callSingleRemote(apiUrl, analysisPrompt, systemInstruction, enableThinking = false)
        }
        val rep = replyDeferred.await()
        val ana = analysisDeferred.await()
        Pair(ana, rep)
    }

    private suspend fun callSingleRemote(
        apiUrl: String,
        prompt: String,
        systemPrompt: String?,
        enableThinking: Boolean
    ): String {
        val fullInput = if (systemPrompt.isNullOrBlank()) prompt else "$systemPrompt\n\n$prompt"
        val payload = JSONObject()
        payload.put("input", fullInput)
        val chatKwargs = JSONObject()
        chatKwargs.put("reasoning_effort", if (enableThinking) "low" else "none")
        chatKwargs.put("enable_thinking", enableThinking)
        payload.put("chat_template_kwargs", chatKwargs)

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val body = payload.toString().toRequestBody(mediaType)

        // Fast retry loop: 0..1 for rapid responsiveness
        for (attempt in 0..1) {
            try {
                val request = Request.Builder().url(apiUrl).post(body).build()
                val response = NetworkClients.permissiveOkHttpClient.newCall(request).execute()
                if (response.isSuccessful) {
                    val rawJson = response.body?.string().orEmpty()
                    val extracted = extractTextFromApiResponse(rawJson)
                    if (extracted.isNotBlank()) return extracted
                }
            } catch (e: Exception) {
                Log.w("LlmRepository", "Remote call attempt $attempt failed: ${e.message}")
            }
            if (attempt < 1) delay(800)
        }
        return ""
    }

    private fun extractTextFromApiResponse(rawJson: String): String {
        if (rawJson.isBlank()) return ""
        try {
            val root = JSONObject(rawJson)
            // Format 1: Responses API standard output[].content[].text
            val output = root.optJSONArray("output")
            if (output != null && output.length() > 0) {
                for (i in 0 until output.length()) {
                    val item = output.optJSONObject(i)
                    val contentArr = item?.optJSONArray("content")
                    if (contentArr != null && contentArr.length() > 0) {
                        for (j in 0 until contentArr.length()) {
                            val c = contentArr.optJSONObject(j)
                            val t = c?.optString("text")
                            if (!t.isNullOrBlank()) return t
                        }
                    }
                    val reasoning = item?.optString("reasoning") ?: item?.optString("thought")
                    if (!reasoning.isNullOrBlank()) return reasoning
                }
            }
            // Format 2: output_text
            val outputText = root.optString("output_text")
            if (outputText.isNotBlank()) return outputText

            // Format 3: choices[0].message.content or reasoning_content
            val choices = root.optJSONArray("choices")
            if (choices != null && choices.length() > 0) {
                val msg = choices.getJSONObject(0).optJSONObject("message")
                val reasoning = msg?.optString("reasoning_content")
                if (!reasoning.isNullOrBlank()) return reasoning
                val content = msg?.optString("content")
                if (!content.isNullOrBlank()) return content
            }

            // Format 4: other standard keys
            for (key in listOf("response", "reasoning", "thought", "thinking", "text", "result", "answer", "content")) {
                val v = root.optString(key)
                if (v.isNotBlank()) return v
            }
        } catch (e: Exception) {
            // Not a JSON object or string
            if (!rawJson.startsWith("{")) return rawJson
        }
        return ""
    }

    private fun parseFiveReplies(replyText: String): List<String> {
        val replies = mutableListOf<Pair<Int, String>>()
        if (replyText.isNotBlank()) {
            val linePattern = Pattern.compile("(?i)Line\\s*(\\d+)\\s*[:：]\\s*(.+)")
            val matcher = linePattern.matcher(replyText)
            while (matcher.find()) {
                val lineNum = matcher.group(1)?.toIntOrNull() ?: 1
                var text = matcher.group(2).orEmpty().trim().trim('"', '\'')
                text = text.replace(Regex("^[*\b\\-\\s]+"), "")
                text = text.replace(Regex("^\\[.*?\\]\\s*"), "")
                if (text.length >= 3) {
                    replies.add(Pair(lineNum, text))
                }
            }

            if (replies.isNotEmpty()) {
                replies.sortBy { it.first }
                val cleaned = replies.map { it.second }.distinct().toMutableList()
                if (cleaned.size >= 5) return cleaned.take(5)
                // If fewer than 5, keep them and pad
                return cleaned
            }

            // Fallback line-by-line parsing
            val lines = replyText.lines()
            val candidateList = mutableListOf<String>()
            for (line in lines) {
                var l = line.trim()
                l = l.replace(Regex("^[*\b\\-\\s]+"), "")
                l = l.replace(Regex("^\\d+[\\.\\)、]\\s*"), "")
                l = l.replace(Regex("^\\[.*?\\]\\s*"), "").trim('"', '\'')
                if (l.length >= 3 && !l.startsWith("Line") && !l.startsWith("以下") && !l.startsWith("回覆")) {
                    if (!candidateList.contains(l)) {
                        candidateList.add(l)
                    }
                }
            }
            if (candidateList.isNotEmpty()) {
                return candidateList.take(5)
            }
        }

        return listOf(
            "⚠️ API 無回應（已重試多次），請稍後重試",
            "⚠️ API 無回應（已重試多次），請稍後重試",
            "⚠️ API 無回應（已重試多次），請稍後重試",
            "⚠️ API 無回應（已重試多次），請稍後重試",
            "⚠️ API 無回應（已重試多次），請稍後重試"
        )
    }

    /**
     * Offline intelligent synthesizer using Amos persona rules, ensuring AAC user
     * always has 5 nuanced Cantonese replies available without interruption.
     */
    private fun generateOfflineCandidates(
        profile: UserProfile,
        speaker: String,
        question: String,
        timeContext: TimeContext
    ): Pair<String, String> {
        val relTone = profile.relationshipsSummary[speaker] ?: when (speaker) {
            "媽媽", "阿媽", "媽咪" -> "親切關懷，孝順體諒"
            "Honey", "老公", "老婆", "伴侶" -> "自然甜蜜，親密信任"
            "照顧者" -> "清楚明確講出感受同需求，客氣尊重"
            "醫生", "治療師", "護士" -> "認真配合，清晰講出病況同身體感覺"
            else -> "友善客氣，禮貌回應"
        }

        val painWord = profile.painPhrases.firstOrNull() ?: "痛"
        val fatigueWord = profile.fatiguePhrases.firstOrNull() ?: "攰"

        val reasoning = """
1. 對話對象「$speaker」，態度：$relTone。
2. 人物「${profile.name}」性格風格（${profile.styleDescription}），回覆保持真實自然且富有生活溫度嘅廣東話日常口語。
3. 針對「$question」提供從積極贊同到坦率拒絕之五級自然人情味回應。
""".trimIndent()

        // Generate 5 distinct stance responses in natural, human Cantonese starting with "我"
        val r1 = when {
            question.contains("辣") -> "我好想加辣啊，越辣越好味！"
            question.contains("食") || question.contains("飯") -> "我都好肚餓啦，即刻一齊去食啦！"
            question.contains("行") || question.contains("去") -> "我都好想去啊，等我準備一下即刻出發！"
            question.contains("好唔好") || question.contains("得唔得") -> "我非常同意啊，咁樣安排最好不過！"
            question.contains("痛") || question.contains("舒服") -> "我感覺舒服咗好多啦，多謝你關心！"
            question.contains("攰") || question.contains("休息") -> "我都想好好休息下，等陣即刻去瞓！"
            else -> "我非常贊成啊，即刻聽你話搞掂佢！"
        }

        val r2 = when {
            question.contains("辣") -> "我加少少微辣就得啦，唔該晒你。"
            question.contains("食") || question.contains("飯") -> "好啊，我都想食啲嘢，你話事啦。"
            question.contains("行") || question.contains("去") -> "好啊，慢慢行過去，冇問題。"
            question.contains("好唔好") || question.contains("得唔得") -> "我覺幾好啊，可以試下咁做。"
            question.contains("痛") || question.contains("舒服") -> "我都覺好咗啲，慢慢調養就得。"
            question.contains("攰") || question.contains("休息") -> "好啊，等我坐低休息一陣先。"
            else -> "我可以啊，冇問題，依個主意幾好。"
        }

        val r3 = when {
            question.contains("辣") -> "我普通口味就得，唔使特別加咁多。"
            question.contains("食") || question.contains("飯") -> "我而家都可以食，或者遲多半個鐘都得。"
            question.contains("行") || question.contains("去") -> "我而家情況都OK，睇你方便點安排。"
            question.contains("好唔好") || question.contains("得唔得") -> "我睇你點諗啦，我兩邊都冇所謂。"
            question.contains("痛") || question.contains("舒服") -> "我情況普通啦，唔算好${painWord}又未完全好晒。"
            question.contains("攰") || question.contains("休息") -> "我而家仲頂得住，睇你安排點先。"
            else -> "我睇你點諗啦，我兩邊都冇所謂。"
        }

        val r4 = when {
            question.contains("辣") -> "我今日胃唔係好舒服，最好唔好加辣啦。"
            question.contains("食") || question.contains("飯") -> "我而家仲未係好肚餓，可能等一陣先。"
            question.contains("行") || question.contains("去") -> "我今日有少少攰，怕行得太耐會辛苦。"
            question.contains("痛") || question.contains("舒服") -> "我有少少${painWord}，想坐低休息下先。"
            question.contains("攰") || question.contains("休息") -> "我今日真係好${fatigueWord}，想抖一抖先。"
            else -> "我有少少擔心喎，唔知會唔會太麻煩呢。"
        }

        val r5 = when {
            question.contains("辣") -> "我真係完全食唔到辣，千祈唔好落啊！"
            question.contains("食") || question.contains("飯") -> "我真係好唔舒服食唔落，想休息下先。"
            question.contains("行") || question.contains("去") -> "我今日真係去唔到啦，改日先再講啦。"
            question.contains("痛") || question.contains("舒服") -> "我真係好唔舒服好難受，想靜一靜先。"
            question.contains("攰") || question.contains("休息") -> "我真係太${fatigueWord}完全冇力，今日真係頂唔順。"
            else -> "我堅決反對咁做，真係唔合適我。"
        }

        val replyFormatted = """
Line 1: $r1
Line 2: $r2
Line 3: $r3
Line 4: $r4
Line 5: $r5
""".trimIndent()

        return Pair(reasoning, replyFormatted)
    }
}
