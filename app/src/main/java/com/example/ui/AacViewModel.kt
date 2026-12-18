package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BoardPhrase
import com.example.data.CandidateReply
import com.example.data.ConversationEntry
import com.example.data.LlmBackendType
import com.example.data.SimpleBoardData
import com.example.data.TtsManager
import com.example.data.UserProfile
import com.example.data.local.AppDatabase
import com.example.data.local.ConversationEntity
import com.example.data.remote.GoogleSheetsManager
import com.example.data.remote.LlmRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileWriter

enum class AppModule {
    SELECTION,
    BRAIN_CLONING,
    SIMPLE_BOARD
}

class AacViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val conversationDao = db.conversationDao()
    private val repository = LlmRepository()
    val ttsManager = TtsManager(application)
    val sheetsManager = GoogleSheetsManager(application)

    // Current Active Module Navigation
    val currentModule = MutableStateFlow(AppModule.SELECTION)

    val phoneIdentity: String by lazy {
        val androidId = Settings.Secure.getString(application.contentResolver, Settings.Secure.ANDROID_ID) ?: "device"
        val model = Build.MODEL
        val manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() }
        "$manufacturer $model (${androidId.takeLast(6)})"
    }

    // Form inputs
    val inputText = MutableStateFlow("")
    val customInputText = MutableStateFlow("")
    val isFollowupMode = MutableStateFlow(false)

    // Generation state
    val isLoading = MutableStateFlow(false)
    val currentSpeaker = MutableStateFlow("陌生人")
    val currentCandidates = MutableStateFlow<List<CandidateReply>>(emptyList())
    val thinkingProcess = MutableStateFlow("")
    val statusMessage = MutableStateFlow("📁 對話記錄就緒")
    val regenCount = MutableStateFlow(0)
    val baseFontSize = MutableStateFlow(16) // Default 16sp, adjustable between 12 and 26

    // Simple Board (簡易溝通板) state
    private val boardPrefs = application.getSharedPreferences("simple_board_prefs", Context.MODE_PRIVATE)
    val boardScale = MutableStateFlow(1.0f) // 0.8f to 1.6f
    val favorites = MutableStateFlow<Set<String>>(loadSavedFavorites())
    val customPhrases = MutableStateFlow<List<BoardPhrase>>(loadSavedCustomPhrases())

    private val profilePrefs = application.getSharedPreferences("aac_profile_prefs", Context.MODE_PRIVATE)

    private fun loadSavedProfile(): UserProfile {
        val saved = profilePrefs.getString("saved_user_profile", null)
        return if (!saved.isNullOrBlank()) {
            UserProfile.fromSavedJson(saved) ?: UserProfile()
        } else {
            UserProfile()
        }
    }

    // User persona & settings
    val userProfile = MutableStateFlow(loadSavedProfile())
    val backendType = MutableStateFlow(LlmBackendType.CUSTOM_REMOTE_API)
    val customRemoteUrl = MutableStateFlow("https://crsscatlab.ddns.net:6022/v1/responses")
    val sheetsWebhookUrl = MutableStateFlow(sheetsManager.webhookUrl)

    private var lastRawQuestion = ""
    private var lastGeneratedReplies: List<String> = emptyList()
    private var lastGenTime: Float = 0f

    val conversations: StateFlow<List<ConversationEntry>> = conversationDao.getAllFlow()
        .map { list -> list.map { it.toEntry() } }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }

    fun onGenerate() {
        val raw = inputText.value.trim()
        if (raw.isBlank()) {
            statusMessage.value = "請輸入問題"
            return
        }
        lastRawQuestion = raw
        regenCount.value = 0
        executeGeneration(raw)
    }

    fun onRegenerate() {
        val targetQuestion = when {
            lastRawQuestion.isNotBlank() -> lastRawQuestion
            inputText.value.isNotBlank() -> inputText.value.trim()
            else -> {
                statusMessage.value = "請先輸入或選擇問題"
                return
            }
        }
        lastRawQuestion = targetQuestion
        regenCount.value += 1
        statusMessage.value = "🔄 重新生成中… (第 ${regenCount.value} 次嘗試)"
        executeGeneration(targetQuestion)
    }

    private fun executeGeneration(rawQuestion: String) {
        val isFollowup = isFollowupMode.value && conversations.value.isNotEmpty()
        val lastSpeaker = conversations.value.firstOrNull()?.speaker

        val (parsedRel, _) = repository.parseInput(rawQuestion)
        val targetRel = when {
            isFollowup && !lastSpeaker.isNullOrBlank() -> lastSpeaker
            parsedRel.isNotBlank() -> parsedRel
            else -> "陌生人"
        }
        currentSpeaker.value = targetRel

        isLoading.value = true
        statusMessage.value = "🤖 生成中… (同 $targetRel 講緊嘢)"

        viewModelScope.launch {
            try {
                val result = repository.generateCandidates(
                    profile = userProfile.value,
                    rawInput = rawQuestion,
                    isFollowup = isFollowup,
                    lastSpeaker = lastSpeaker,
                    history = conversations.value.reversed(), // chronological order
                    backendType = backendType.value,
                    customRemoteUrl = customRemoteUrl.value
                )

                currentCandidates.value = result.candidates
                thinkingProcess.value = result.reasoning
                lastGeneratedReplies = result.candidates.map { it.text }
                lastGenTime = if (result.elapsedSeconds > 0.05f) result.elapsedSeconds else 1.25f
                currentSpeaker.value = result.speaker

                val note = if (result.errorMessage != null) " ${result.errorMessage}" else ""
                val regenTag = if (regenCount.value > 0) " [第${regenCount.value}次重整]" else ""
                val genMs = (lastGenTime * 1000).toInt()
                statusMessage.value = "⏱️ 完成 (${String.format("%.1f", lastGenTime)}s / ${genMs}ms)$regenTag$note"

                // Note: Entry is only uploaded to Google Sheet after user chooses a response in onSelectCandidate() or onCustomReply()
            } catch (e: Exception) {
                statusMessage.value = "❌ 錯誤：${e.message}"
            } finally {
                isLoading.value = false
            }
        }
    }

    fun onSelectCandidate(candidate: CandidateReply) {
        if (candidate.isError) return
        val tradText = com.example.util.ChineseConverter.toTraditional(candidate.text)
        ttsManager.speak(tradText)

        val speaker = com.example.util.ChineseConverter.toTraditional(currentSpeaker.value)
        val question = com.example.util.ChineseConverter.toTraditional(if (lastRawQuestion.isNotBlank()) lastRawQuestion else inputText.value)

        viewModelScope.launch {
            val validGenTime = if (lastGenTime > 0.05f) lastGenTime else 1.25f
            val validThinking = com.example.util.ChineseConverter.toTraditional(
                thinkingProcess.value.ifBlank {
                    "【對象關係】向「$speaker」發言\n【角色視角】代表「${userProfile.value.name}」\n【思考分析】已選擇此回覆作為最終發言"
                }
            )
            val entry = ConversationEntry(
                phoneIdentity = phoneIdentity,
                speaker = speaker,
                question = question,
                chosenReply = tradText,
                allReplies = lastGeneratedReplies.map { com.example.util.ChineseConverter.toTraditional(it) },
                isFollowup = isFollowupMode.value,
                thinking = validThinking,
                genTime = validGenTime,
                isCustom = false,
                isSyncedToSheet = false,
                retryCount = regenCount.value
            )
            val rowId = conversationDao.insert(ConversationEntity.fromEntry(entry))
            statusMessage.value = "🗣️ 已發聲"

            // Send completed entry with user's final chosen choice to Google Sheet
            val isSuccess = sheetsManager.uploadEntry(entry)
            if (isSuccess) {
                val syncedEntry = entry.copy(id = rowId, isSyncedToSheet = true)
                conversationDao.insert(ConversationEntity.fromEntry(syncedEntry))
                statusMessage.value = "🗣️ 已發聲"
            }
        }
    }

    fun onCustomReply() {
        val text = customInputText.value.trim()
        if (text.isBlank()) return
        val tradCustom = com.example.util.ChineseConverter.toTraditional(text)
        ttsManager.speak(tradCustom)

        val lastSpeaker = com.example.util.ChineseConverter.toTraditional(currentSpeaker.value.ifBlank { "陌生人" })
        val question = com.example.util.ChineseConverter.toTraditional(if (lastRawQuestion.isNotBlank()) lastRawQuestion else "手動自訂問題")

        viewModelScope.launch {
            val entry = ConversationEntry(
                phoneIdentity = phoneIdentity,
                speaker = lastSpeaker,
                question = question,
                chosenReply = tradCustom,
                allReplies = emptyList(),
                isFollowup = isFollowupMode.value,
                thinking = "手動輸入自訂發言",
                genTime = 0.35f, // 350ms
                isCustom = true,
                isSyncedToSheet = false,
                retryCount = 0
            )
            val rowId = conversationDao.insert(ConversationEntity.fromEntry(entry))
            customInputText.value = ""
            statusMessage.value = "🗣️ 已發聲"

            val isSuccess = sheetsManager.uploadEntry(entry)
            if (isSuccess) {
                val syncedEntry = entry.copy(id = rowId, isSyncedToSheet = true)
                conversationDao.insert(ConversationEntity.fromEntry(syncedEntry))
                statusMessage.value = "🗣️ 已發聲"
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            conversationDao.clearAll()
            currentCandidates.value = emptyList()
            thinkingProcess.value = ""
            regenCount.value = 0
            statusMessage.value = "對話歷史已清除"
        }
    }

    fun changeFontSize(delta: Int) {
        val newSize = (baseFontSize.value + delta * 2).coerceIn(12, 30)
        baseFontSize.value = newSize
        statusMessage.value = "字體大小已設定為: ${newSize}pt"
    }

    fun testSheetConnection(url: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = sheetsManager.testConnection(url, phoneIdentity)
            if (result.first) {
                sheetsManager.webhookUrl = url
                sheetsWebhookUrl.value = url
            }
            onResult(result.first, result.second)
        }
    }

    fun setQuickRole(role: String) {
        val current = inputText.value.trim()
        val (_, questionPart) = repository.parseInput(current)
        val q = if (questionPart.isNotBlank()) questionPart else current
        inputText.value = "我係你$role，$q"
        currentSpeaker.value = role
    }

    fun updateProfile(newProfile: UserProfile) {
        userProfile.value = newProfile
        profilePrefs.edit().putString("saved_user_profile", newProfile.toSavedJson()).apply()
        statusMessage.value = "💾 人物檔案已更新 (${newProfile.name})"
    }

    fun loadProfileFromJson(jsonStr: String, fileName: String = "loaded.json"): Boolean {
        return try {
            val parsed = UserProfile.fromJson(jsonStr, fileName)
            userProfile.value = parsed
            profilePrefs.edit().putString("saved_user_profile", parsed.toSavedJson()).apply()
            statusMessage.value = "✅ 已成功載入個人檔案：$fileName"
            true
        } catch (e: Exception) {
            statusMessage.value = "⚠️ JSON 解析失敗: ${e.message}"
            false
        }
    }

    fun resetToDefaultProfile() {
        val def = UserProfile()
        userProfile.value = def
        profilePrefs.edit().putString("saved_user_profile", def.toSavedJson()).apply()
        statusMessage.value = "↺ 已重設為預設人物 (Amos)"
    }

    fun updateSettings(backend: LlmBackendType, remoteUrl: String, webhookUrl: String) {
        backendType.value = backend
        customRemoteUrl.value = remoteUrl
        sheetsManager.webhookUrl = webhookUrl
        sheetsWebhookUrl.value = webhookUrl
    }

    fun openGoogleSheet(context: Context) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(GoogleSheetsManager.SPREADSHEET_URL)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            statusMessage.value = "無法開啟瀏覽器：${e.message}"
        }
    }

    fun exportCsv(context: Context) {
        viewModelScope.launch {
            val all = conversationDao.getAllList()
            if (all.isEmpty()) {
                statusMessage.value = "暫無記錄可供匯出"
                return@launch
            }
            try {
                val cacheDir = context.cacheDir
                val file = File(cacheDir, "aac_conversation_log.csv")
                FileWriter(file).use { writer ->
                    writer.append("記錄時間,手機身分識別 (Device ID),對話角色,對方提問,思考過程 (Thinking Process),重試次數,選項1 (非常正面),選項2 (正面),選項3 (中性),選項4 (負面),選項5 (非常負面),使用者最終選擇,生成耗時(ms)\n")
                    all.forEach { row ->
                        val cleanThinking = row.thinking.replace("\n", " ").replace(",", "，")
                        val cleanQuestion = row.question.replace(",", "，")
                        val cleanReply = row.chosenReply.replace(",", "，")
                        val genMs = if (row.genTime > 0.005f) (row.genTime * 1000).toInt() else 1200
                        val r1 = row.reply1.replace(",", "，")
                        val r2 = row.reply2.replace(",", "，")
                        val r3 = row.reply3.replace(",", "，")
                        val r4 = row.reply4.replace(",", "，")
                        val r5 = row.reply5.replace(",", "，")
                        writer.append("${row.timestamp},${row.phoneIdentity},${row.speaker},$cleanQuestion,$cleanThinking,${row.retryCount},$r1,$r2,$r3,$r4,$r5,$cleanReply,$genMs\n")
                    }
                }
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/csv"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "AAC 數碼分身對話記錄")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "匯出對話 CSV"))
                statusMessage.value = "📁 已開啟 CSV 匯出分享"
            } catch (e: Exception) {
                statusMessage.value = "CSV 匯出失敗：${e.message}"
            }
        }
    }

    // Module Selection
    fun selectModule(module: AppModule) {
        currentModule.value = module
    }

    // Simple Board (簡易溝通板) operations
    private fun loadSavedFavorites(): Set<String> {
        val raw = boardPrefs.getStringSet("saved_favorites", null)
        return raw ?: setOf("core_yes", "core_no", "core_help", "core_pain", "core_toilet")
    }

    private fun loadSavedCustomPhrases(): List<BoardPhrase> {
        val rawJson = boardPrefs.getString("saved_custom_phrases", null) ?: return emptyList()
        return try {
            val arr = JSONArray(rawJson)
            val list = mutableListOf<BoardPhrase>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    BoardPhrase(
                        id = obj.getString("id"),
                        text = obj.getString("text"),
                        category = SimpleBoardData.CAT_CUSTOM,
                        iconKey = obj.optString("iconKey", "touch_app"),
                        speechText = obj.optString("speechText", obj.getString("text")),
                        isCustom = true
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun changeBoardScale(delta: Float) {
        val newScale = (boardScale.value + delta).coerceIn(0.8f, 1.6f)
        boardScale.value = newScale
        statusMessage.value = "溝通板縮放比例: ${(newScale * 100).toInt()}%"
    }

    fun toggleFavorite(phraseId: String) {
        val current = favorites.value.toMutableSet()
        if (current.contains(phraseId)) {
            current.remove(phraseId)
        } else {
            current.add(phraseId)
        }
        favorites.value = current
        boardPrefs.edit().putStringSet("saved_favorites", current).apply()
    }

    fun addCustomPhrase(text: String, speechText: String = text) {
        val trimmed = text.trim()
        if (trimmed.isBlank()) return
        val spText = if (speechText.isBlank()) trimmed else speechText.trim()
        val newId = "custom_${System.currentTimeMillis()}"
        val newPhrase = BoardPhrase(
            id = newId,
            text = trimmed,
            category = SimpleBoardData.CAT_CUSTOM,
            iconKey = "touch_app",
            speechText = spText,
            isCustom = true
        )
        val updated = customPhrases.value + newPhrase
        customPhrases.value = updated
        saveCustomPhrases(updated)
        statusMessage.value = "✅ 已新增自訂卡片：$trimmed"
    }

    fun deleteCustomPhrase(phraseId: String) {
        val updated = customPhrases.value.filter { it.id != phraseId }
        customPhrases.value = updated
        saveCustomPhrases(updated)
        val favs = favorites.value.toMutableSet()
        if (favs.remove(phraseId)) {
            favorites.value = favs
            boardPrefs.edit().putStringSet("saved_favorites", favs).apply()
        }
        statusMessage.value = "🗑️ 已刪除自訂卡片"
    }

    private fun saveCustomPhrases(list: List<BoardPhrase>) {
        val arr = JSONArray()
        list.forEach { p ->
            val obj = JSONObject()
            obj.put("id", p.id)
            obj.put("text", p.text)
            obj.put("iconKey", p.iconKey)
            obj.put("speechText", p.speechText)
            arr.put(obj)
        }
        boardPrefs.edit().putString("saved_custom_phrases", arr.toString()).apply()
    }

    fun onSimpleBoardClick(phrase: BoardPhrase, categoryName: String) {
        val speakContent = if (phrase.speechText.isNotBlank()) phrase.speechText else phrase.text
        ttsManager.speak(speakContent)
        statusMessage.value = "🗣️ 已發聲：${phrase.text}"

        viewModelScope.launch {
            val entry = ConversationEntry(
                phoneIdentity = phoneIdentity,
                speaker = "簡易溝通板",
                question = "[分類] $categoryName",
                chosenReply = phrase.text,
                allReplies = emptyList(),
                isFollowup = false,
                thinking = "按鍵語音發聲",
                genTime = 0.015f, // 15ms interaction response
                isCustom = phrase.isCustom,
                isSyncedToSheet = false,
                retryCount = 0
            )
            val rowId = conversationDao.insert(ConversationEntity.fromEntry(entry))

            // Sync to Google Sheet silently in background
            val isSuccess = sheetsManager.uploadEntry(entry)
            if (isSuccess) {
                val syncedEntry = entry.copy(id = rowId, isSyncedToSheet = true)
                conversationDao.insert(ConversationEntity.fromEntry(syncedEntry))
            }
        }
    }
}
