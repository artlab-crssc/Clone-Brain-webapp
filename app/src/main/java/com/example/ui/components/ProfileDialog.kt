package com.example.ui.components

import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProfile

@Composable
fun ProfileDialog(
    currentProfile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit,
    onLoadJson: ((String, String) -> Boolean)? = null,
    onResetDefault: (() -> Unit)? = null
) {
    val context = LocalContext.current

    var name by remember { mutableStateOf(currentProfile.name) }
    var ageText by remember { mutableStateOf(currentProfile.age.toString()) }
    var styleDesc by remember { mutableStateOf(currentProfile.styleDescription) }
    var catchphrasesText by remember { mutableStateOf(currentProfile.catchphrases.joinToString("、")) }
    var yesPhrasesText by remember { mutableStateOf(currentProfile.yesPhrases.joinToString("、")) }
    var noPhrasesText by remember { mutableStateOf(currentProfile.noPhrases.joinToString("、")) }
    var painPhrasesText by remember { mutableStateOf(currentProfile.painPhrases.joinToString("、")) }

    var sourceFileName by remember { mutableStateOf(currentProfile.sourceFileName) }
    var loadedTimestamp by remember { mutableStateOf(currentProfile.loadedTimestamp) }
    var relationshipsSummary by remember { mutableStateOf(currentProfile.relationshipsSummary) }

    var showPromptPreview by remember { mutableStateOf(false) }
    var showPasteDialog by remember { mutableStateOf(false) }
    var pasteJsonText by remember { mutableStateOf("") }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    // Updates state from newly loaded/parsed profile
    fun applyProfile(p: UserProfile, autoSave: Boolean = true) {
        name = p.name
        ageText = p.age.toString()
        styleDesc = p.styleDescription
        catchphrasesText = p.catchphrases.joinToString("、")
        yesPhrasesText = p.yesPhrases.joinToString("、")
        noPhrasesText = p.noPhrases.joinToString("、")
        painPhrasesText = p.painPhrases.joinToString("、")
        sourceFileName = p.sourceFileName
        loadedTimestamp = p.loadedTimestamp
        relationshipsSummary = p.relationshipsSummary
        statusBanner = "✅ 已成功載入「${p.sourceFileName}」！預覽已更新。"
        if (autoSave) {
            onSave(p)
        }
    }

    // SAF File Picker for JSON
    val jsonPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                var fileName = "user_profile.json"
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (cursor.moveToFirst() && nameIdx != -1) {
                        val n = cursor.getString(nameIdx)
                        if (!n.isNullOrBlank()) fileName = n
                    }
                }
                val stream = context.contentResolver.openInputStream(uri)
                val jsonStr = stream?.bufferedReader()?.use { it.readText() }
                if (!jsonStr.isNullOrBlank()) {
                    val parsed = UserProfile.fromJson(jsonStr, fileName)
                    applyProfile(parsed)
                    Toast.makeText(context, "✅ 已載入 $fileName", Toast.LENGTH_SHORT).show()
                } else {
                    statusBanner = "⚠️ 所選檔案內容為空"
                }
            } catch (e: Exception) {
                statusBanner = "❌ 檔案讀取失敗: ${e.message}"
                Toast.makeText(context, "載入失敗: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    // Build live preview of what LLM receives
    val liveProfile = remember(name, ageText, styleDesc, catchphrasesText, yesPhrasesText, noPhrasesText, painPhrasesText, relationshipsSummary, sourceFileName) {
        val cList = catchphrasesText.split("、", ",", "，").map { it.trim() }.filter { it.isNotBlank() }
        val yList = yesPhrasesText.split("、", ",", "，").map { it.trim() }.filter { it.isNotBlank() }
        val nList = noPhrasesText.split("、", ",", "，").map { it.trim() }.filter { it.isNotBlank() }
        val pList = painPhrasesText.split("、", ",", "，").map { it.trim() }.filter { it.isNotBlank() }
        currentProfile.copy(
            name = name.ifBlank { "Patsy" },
            age = ageText.ifBlank { currentProfile.age },
            styleDescription = styleDesc.ifBlank { "直率、有愛心、樂於助人" },
            catchphrases = cList,
            yesPhrases = yList,
            noPhrases = nList,
            painPhrases = pList,
            relationshipsSummary = relationshipsSummary,
            sourceFileName = sourceFileName,
            loadedTimestamp = loadedTimestamp
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("👤 複製大腦計劃人物檔案", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(
                        "載入 .json 檔案設定分身性格與慣用語，點擊可預覽確認",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Status banner if just loaded
                if (statusBanner != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = statusBanner!!,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // ==================== 1. PREVIEW CARD ====================
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_preview_card"),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "目前載入的人物檔案預覽",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            // Source badge
                            Surface(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "📄 $sourceFileName",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        if (loadedTimestamp.isNotBlank()) {
                            Text(
                                text = "🕒 載入時間：$loadedTimestamp",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
                            )
                        } else {
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        // Preview Facts Grid
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row {
                                    Text("👤 稱謂/身份：", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                    val idDesc = listOfNotNull(
                                        liveProfile.name.takeIf { it.isNotBlank() },
                                        liveProfile.gender.takeIf { it.isNotBlank() },
                                        liveProfile.age.takeIf { it.isNotBlank() }
                                    ).joinToString("，")
                                    Text(idDesc, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                                if (liveProfile.styleDescription.isNotBlank()) {
                                    Row {
                                        Text("🎭 性格風格：", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                        Text(liveProfile.styleDescription, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                                if (liveProfile.lifeMotto.isNotBlank()) {
                                    Row {
                                        Text("🌟 人生座右銘：", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                        Text("「${liveProfile.lifeMotto}」", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                                if (liveProfile.painPhrases.isNotEmpty() || liveProfile.fatiguePhrases.isNotEmpty()) {
                                    Row {
                                        Text("🩺 身體感知專詞：", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                        val pTerms = mutableListOf<String>()
                                        if (liveProfile.painPhrases.isNotEmpty()) pTerms.add("痛：${liveProfile.painPhrases.joinToString("、")}")
                                        if (liveProfile.fatiguePhrases.isNotEmpty()) pTerms.add("疲憊：${liveProfile.fatiguePhrases.joinToString("、")}")
                                        Text(pTerms.joinToString(" | "), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                                if (liveProfile.dislikedPhrases.isNotEmpty()) {
                                    Row {
                                        Text("🚫 嚴禁忌諱詞：", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.error)
                                        Text(liveProfile.dislikedPhrases.joinToString("、"), fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                                if (liveProfile.relationshipsSummary.isNotEmpty()) {
                                    Row {
                                        Text("👥 親屬對象：", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                        Text(
                                            "${liveProfile.relationshipsSummary.keys.joinToString("、")} (${liveProfile.relationshipsSummary.size} 個設定)",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        // Expandable full LLM prompt summary
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(
                            onClick = { showPromptPreview = !showPromptPreview },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(32.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (showPromptPreview) "▲ 收合傳給 LLM 的完整 11 領域 Prompt 預覽" else "▼ 展開傳給 LLM 的完整 11 領域 Prompt 預覽",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = if (showPromptPreview) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        AnimatedVisibility(visible = showPromptPreview) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(6.dp))
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = liveProfile.summarize(),
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    lineHeight = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // ==================== 2. LOAD .JSON BUTTONS ====================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { jsonPickerLauncher.launch("*/*") },
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("load_json_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.UploadFile,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("載入 .JSON 檔案", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            pasteJsonText = ""
                            showPasteDialog = true
                        },
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("paste_json_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentPaste,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("貼上 JSON", fontSize = 12.sp)
                    }
                }

                // Preset selection helpers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            applyProfile(UserProfile.patsyProfile())
                            Toast.makeText(context, "✅ 已切換至 Patsy (11 領域人物設定)", Toast.LENGTH_SHORT).show()
                        },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("載入 Patsy 範例 (11 領域)", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    }

                    TextButton(
                        onClick = {
                            applyProfile(UserProfile.amosDefaultProfile())
                            onResetDefault?.invoke()
                            Toast.makeText(context, "已切換至 Amos (預設人物)", Toast.LENGTH_SHORT).show()
                        },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                    ) {
                        Text("恢復 Amos 預設", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 4.dp))

                // ==================== 3. EDITABLE FIELDS ====================
                Text(
                    text = "✏️ 欄位微調（可直接手動編輯）：",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("名稱 / 暱稱") },
                        modifier = Modifier
                            .weight(1.5f)
                            .testTag("profile_name_input")
                    )

                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it },
                        label = { Text("年齡") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_age_input")
                    )
                }

                OutlinedTextField(
                    value = styleDesc,
                    onValueChange = { styleDesc = it },
                    label = { Text("性格風格描述") },
                    placeholder = { Text("例如：溫柔、詳細、友善") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_style_input")
                )

                OutlinedTextField(
                    value = catchphrasesText,
                    onValueChange = { catchphrasesText = it },
                    label = { Text("常用口頭禪（頓號分隔）") },
                    placeholder = { Text("係咪咁先、慢慢嚟啦、唔緊要喎") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_catchphrases_input")
                )

                OutlinedTextField(
                    value = yesPhrasesText,
                    onValueChange = { yesPhrasesText = it },
                    label = { Text("應承/同意常用語（頓號分隔）") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = noPhrasesText,
                    onValueChange = { noPhrasesText = it },
                    label = { Text("拒絕/反對常用語（頓號分隔）") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = painPhrasesText,
                    onValueChange = { painPhrasesText = it },
                    label = { Text("身體不適/疼痛表述（頓號分隔）") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(liveProfile)
                    onDismiss()
                },
                modifier = Modifier.testTag("save_profile_btn")
            ) {
                Text("儲存並套用")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("關閉")
            }
        }
    )

    // Sub-dialog: Paste Raw JSON directly
    if (showPasteDialog) {
        AlertDialog(
            onDismissRequest = { showPasteDialog = false },
            title = {
                Text("📋 貼上人物 Profile JSON 文本", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "支援 Python 完整格式（domain_1_identity、domain_2_personality 等）或簡易 JSON：",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = pasteJsonText,
                        onValueChange = { pasteJsonText = it },
                        placeholder = { Text("請在此貼上 JSON 內容...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = pasteJsonText.trim()
                        if (trimmed.isNotBlank()) {
                            try {
                                val parsed = UserProfile.fromJson(trimmed, "手動貼上之設定.json")
                                applyProfile(parsed)
                                showPasteDialog = false
                                Toast.makeText(context, "✅ 成功解析 JSON！", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "❌ JSON 格式無效: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                ) {
                    Text("解析並載入")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasteDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}
