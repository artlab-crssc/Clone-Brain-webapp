package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Info
import com.example.data.KNOWN_ROLES
import com.example.data.remote.GoogleSheetsManager
import com.example.ui.components.DisclaimerDialog
import com.example.ui.components.CandidateReplyCard
import com.example.ui.components.ConversationLogView
import com.example.ui.components.ProfileDialog
import com.example.ui.components.SettingsDialog
import com.example.ui.components.ThinkingProcessView
import com.example.ui.theme.BorderColor
import com.example.ui.theme.HeaderBg
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.RoleBadgeBg
import com.example.ui.theme.RoleBadgeBorder
import com.example.ui.theme.SoftBlueBg
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextMuted

import androidx.compose.material.icons.filled.GridView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AacMainScreen(
    viewModel: AacViewModel,
    onSwitchModule: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val inputText by viewModel.inputText.collectAsState()
    val customInputText by viewModel.customInputText.collectAsState()
    val isFollowupMode by viewModel.isFollowupMode.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val currentSpeaker by viewModel.currentSpeaker.collectAsState()
    val candidates by viewModel.currentCandidates.collectAsState()
    val thinkingProcess by viewModel.thinkingProcess.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val regenCount by viewModel.regenCount.collectAsState()
    val baseFontSize by viewModel.baseFontSize.collectAsState()
    val conversations by viewModel.conversations.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val backendType by viewModel.backendType.collectAsState()
    val customRemoteUrl by viewModel.customRemoteUrl.collectAsState()
    val sheetsWebhookUrl by viewModel.sheetsWebhookUrl.collectAsState()
    val currentSpokenText by viewModel.ttsManager.currentSpokenText.collectAsState()

    var showProfileDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var showThinkingSheet by remember { mutableStateOf(false) }
    var showDisclaimerDialog by remember { mutableStateOf(false) }

    if (showProfileDialog) {
        ProfileDialog(
            currentProfile = userProfile,
            onDismiss = { showProfileDialog = false },
            onSave = { viewModel.updateProfile(it) },
            onLoadJson = { json, name -> viewModel.loadProfileFromJson(json, name) },
            onResetDefault = { viewModel.resetToDefaultProfile() }
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            currentBackend = backendType,
            currentRemoteUrl = customRemoteUrl,
            currentWebhookUrl = sheetsWebhookUrl,
            onDismiss = { showSettingsDialog = false },
            onSave = { b, u, w -> viewModel.updateSettings(b, u, w) },
            onTestConnection = { url, callback ->
                viewModel.testSheetConnection(url, callback)
            },
            onOpenProfile = { showProfileDialog = true }
        )
    }

    if (showDisclaimerDialog) {
        DisclaimerDialog(
            onDismiss = { showDisclaimerDialog = false }
        )
    }

    // Modal Bottom Sheets for History and Thinking Process
    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false),
            containerColor = Color.White
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(540.dp)
            ) {
                ConversationLogView(
                    conversations = conversations,
                    fontSizeSp = baseFontSize,
                    onSpeak = { viewModel.ttsManager.speak(it) },
                    onExportCsv = { viewModel.exportCsv(context) },
                    onClearAll = { viewModel.clearHistory() }
                )
            }
        }
    }

    if (showThinkingSheet) {
        ModalBottomSheet(
            onDismissRequest = { showThinkingSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false),
            containerColor = Color.White
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(520.dp)
            ) {
                ThinkingProcessView(
                    thinkingText = thinkingProcess,
                    fontSizeSp = baseFontSize
                )
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isWideScreen = maxWidth >= 760.dp

            if (isWideScreen) {
                // Wide Screen: Dual Pane Side-by-Side layout
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Left Pane: Input and 5 Choices without scrolling
                    Column(
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CompactHeaderBar(
                            onOpenProfile = { showSettingsDialog = true },
                            onOpenSettings = { showSettingsDialog = true },
                            onOpenHistory = { showHistorySheet = true },
                            onOpenThinking = { showThinkingSheet = true },
                            onOpenDisclaimer = { showDisclaimerDialog = true },
                            onSwitchModule = onSwitchModule
                        )

                        StatusAndFollowupRow(
                            statusMessage = statusMessage,
                            isFollowupMode = isFollowupMode,
                            onFollowupModeChange = { viewModel.isFollowupMode.value = it },
                            baseFontSize = baseFontSize,
                            onDecreaseFont = { viewModel.changeFontSize(-1) },
                            onIncreaseFont = { viewModel.changeFontSize(1) }
                        )

                        CompactInputAndActionRow(
                            inputText = inputText,
                            fontSizeSp = baseFontSize,
                            onInputTextChange = { viewModel.inputText.value = it },
                            isLoading = isLoading,
                            regenCount = regenCount,
                            onGenerate = { viewModel.onGenerate() },
                            onRegenerate = { viewModel.onRegenerate() }
                        )

                        CompactRoleChipsRow(
                            selectedRole = currentSpeaker,
                            onRoleSelected = { viewModel.setQuickRole(it) },
                            onClearHistory = { viewModel.clearHistory() }
                        )

                        Box(modifier = Modifier.weight(1f)) {
                            FitScreenCandidates(
                                speaker = currentSpeaker,
                                candidates = candidates,
                                fontSizeSp = baseFontSize,
                                currentSpokenText = currentSpokenText,
                                regenCount = regenCount,
                                isLoading = isLoading,
                                onRegenerate = { viewModel.onRegenerate() },
                                onSelectCandidate = { viewModel.onSelectCandidate(it) }
                            )
                        }

                        CompactCustomReplyBar(
                            customText = customInputText,
                            fontSizeSp = baseFontSize,
                            onCustomTextChange = { viewModel.customInputText.value = it },
                            onSubmit = { viewModel.onCustomReply() }
                        )
                    }

                    // Right Pane: Split between Conversation History and Thinking
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThinkingProcessView(
                            thinkingText = thinkingProcess,
                            fontSizeSp = baseFontSize,
                            modifier = Modifier.weight(1f)
                        )

                        ConversationLogView(
                            conversations = conversations,
                            fontSizeSp = baseFontSize,
                            onSpeak = { viewModel.ttsManager.speak(it) },
                            onExportCsv = { viewModel.exportCsv(context) },
                            onClearAll = { viewModel.clearHistory() },
                            modifier = Modifier.weight(1.1f)
                        )
                    }
                }
            } else {
                // Mobile Portrait: 100% Non-scrolling single page containing every choice!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    CompactHeaderBar(
                        onOpenProfile = { showSettingsDialog = true },
                        onOpenSettings = { showSettingsDialog = true },
                        onOpenHistory = { showHistorySheet = true },
                        onOpenThinking = { showThinkingSheet = true },
                        onOpenDisclaimer = { showDisclaimerDialog = true },
                        onSwitchModule = onSwitchModule
                    )

                    StatusAndFollowupRow(
                        statusMessage = statusMessage,
                        isFollowupMode = isFollowupMode,
                        onFollowupModeChange = { viewModel.isFollowupMode.value = it },
                        baseFontSize = baseFontSize,
                        onDecreaseFont = { viewModel.changeFontSize(-1) },
                        onIncreaseFont = { viewModel.changeFontSize(1) }
                    )

                    // Prominent Question Input + Generate + Regenerate buttons
                    CompactInputAndActionRow(
                        inputText = inputText,
                        fontSizeSp = baseFontSize,
                        onInputTextChange = { viewModel.inputText.value = it },
                        isLoading = isLoading,
                        regenCount = regenCount,
                        onGenerate = { viewModel.onGenerate() },
                        onRegenerate = { viewModel.onRegenerate() }
                    )

                    CompactRoleChipsRow(
                        selectedRole = currentSpeaker,
                        onRoleSelected = { viewModel.setQuickRole(it) },
                        onClearHistory = { viewModel.clearHistory() }
                    )

                    // 5 Candidates take the primary space, fully visible on page!
                    Box(modifier = Modifier.weight(1f)) {
                        FitScreenCandidates(
                            speaker = currentSpeaker,
                            candidates = candidates,
                            fontSizeSp = baseFontSize,
                            currentSpokenText = currentSpokenText,
                            regenCount = regenCount,
                            isLoading = isLoading,
                            onRegenerate = { viewModel.onRegenerate() },
                            onSelectCandidate = { viewModel.onSelectCandidate(it) }
                        )
                    }

                    CompactCustomReplyBar(
                        customText = customInputText,
                        fontSizeSp = baseFontSize,
                        onCustomTextChange = { viewModel.customInputText.value = it },
                        onSubmit = { viewModel.onCustomReply() }
                    )

                    // Optional thinking process banner when active (conversation history is exclusively in dropdown menu)
                    if (thinkingProcess.isNotBlank()) {
                        Surface(
                            onClick = { showThinkingSheet = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(26.dp),
                            shape = RoundedCornerShape(13.dp),
                            color = Color(0xFFEFF6FF),
                            border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryBlue)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = null,
                                    tint = PrimaryBlue,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "🧠 查看思考過程",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PrimaryBlue
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CompactHeaderBar(
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenThinking: () -> Unit = {},
    onOpenDisclaimer: () -> Unit = {},
    onSwitchModule: () -> Unit = {}
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        color = Color.White.copy(alpha = 0.94f),
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Upper Corner: CRSSC Logo with Dropdown Menu below it
            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_crssc),
                    contentDescription = "CRSSC Logo",
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    contentScale = ContentScale.Fit
                )

                // Dropdown Menu Button below CRSSC logo
                Box {
                    Surface(
                        onClick = { menuExpanded = true },
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFF1F5F9),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "功能選單",
                                modifier = Modifier.size(12.dp),
                                tint = Color(0xFF334155)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "選單 ▼",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF334155)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier.background(Color.White)
                    ) {
                        DropdownMenuItem(
                            text = { Text("個人檔案 (人物設定)", fontSize = 13.sp, fontWeight = FontWeight.Medium) },
                            onClick = {
                                menuExpanded = false
                                onOpenProfile()
                            },
                            leadingIcon = {
                                Icon(Icons.Default.AccountCircle, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("系統設定 (含人物檔案)", fontSize = 13.sp, fontWeight = FontWeight.Medium) },
                            onClick = {
                                menuExpanded = false
                                onOpenSettings()
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Settings, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(18.dp))
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("對話歷史紀錄", fontSize = 13.sp, fontWeight = FontWeight.Medium) },
                            onClick = {
                                menuExpanded = false
                                onOpenHistory()
                            },
                            leadingIcon = {
                                Icon(Icons.Default.History, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(18.dp))
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("思考過程分析", fontSize = 13.sp, fontWeight = FontWeight.Medium) },
                            onClick = {
                                menuExpanded = false
                                onOpenThinking()
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Psychology, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("免責聲明與使用條款", fontSize = 13.sp, fontWeight = FontWeight.Medium) },
                            onClick = {
                                menuExpanded = false
                                onOpenDisclaimer()
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(18.dp))
                            }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("切換模式／返回主頁", fontSize = 13.sp, fontWeight = FontWeight.Medium) },
                            onClick = {
                                menuExpanded = false
                                onSwitchModule()
                            },
                            leadingIcon = {
                                Icon(Icons.Default.GridView, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(18.dp))
                            }
                        )
                    }
                }
            }

            // Middle: Title "複製大腦計劃"
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
            ) {
                Text(
                    text = "複製大腦計劃",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Brain Cloning Digital Twin AAC",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center
                )
            }

            // Right Upper Corner: ARTLAB Logo
            Image(
                painter = painterResource(id = R.drawable.logo_artlab),
                contentDescription = "ARTLAB Logo",
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(6.dp)),
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Composable
fun StatusAndFollowupRow(
    statusMessage: String,
    isFollowupMode: Boolean,
    onFollowupModeChange: (Boolean) -> Unit,
    baseFontSize: Int,
    onDecreaseFont: () -> Unit,
    onIncreaseFont: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            modifier = Modifier.weight(1f),
            color = Color(0xFFE2E8F0),
            shape = RoundedCornerShape(6.dp)
        ) {
            Text(
                text = statusMessage,
                fontSize = 10.5.sp,
                color = Color(0xFF334155),
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Text size button (A- 14pt A+) placed next to 追問模式 to save space!
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFFF1F5F9))
                .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(6.dp))
                .padding(horizontal = 2.dp, vertical = 1.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFFE2E8F0))
                    .clickable { onDecreaseFont() }
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("A-", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextDark)
            }

            Text(
                text = "${baseFontSize}pt",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFFE2E8F0))
                    .clickable { onIncreaseFont() }
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("A+", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextDark)
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        FilterChip(
            selected = isFollowupMode,
            onClick = { onFollowupModeChange(!isFollowupMode) },
            label = { Text("追問模式", fontSize = 10.sp, fontWeight = FontWeight.Medium) },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = PrimaryBlue,
                selectedLabelColor = Color.White
            ),
            modifier = Modifier.height(26.dp)
        )
    }
}

@Composable
fun CompactInputAndActionRow(
    inputText: String,
    fontSizeSp: Int,
    onInputTextChange: (String) -> Unit,
    isLoading: Boolean,
    regenCount: Int,
    onGenerate: () -> Unit,
    onRegenerate: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // High-contrast, vertically centered text input with NO clipping or bottom masking
        BasicTextField(
            value = inputText,
            onValueChange = onInputTextChange,
            textStyle = TextStyle(
                color = Color(0xFF0F172A),
                fontSize = (fontSizeSp - 1).coerceAtLeast(14).sp,
                fontWeight = FontWeight.Medium
            ),
            singleLine = true,
            cursorBrush = SolidColor(PrimaryBlue),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(Color.White, RoundedCornerShape(8.dp))
                .border(
                    width = 1.5.dp,
                    color = if (inputText.isNotEmpty()) PrimaryBlue else Color(0xFFCBD5E1),
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 12.dp)
                .testTag("question_input_field"),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (inputText.isEmpty()) {
                            Text(
                                text = "輸入問題（例如：我係你阿媽，加唔加辣？）",
                                fontSize = (fontSizeSp - 3).coerceAtLeast(13).sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                        innerTextField()
                    }
                    if (inputText.isNotEmpty()) {
                        IconButton(
                            onClick = { onInputTextChange("") },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "清除",
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        )

        // Action buttons side-by-side: [ 生成回覆 ] and [ 重新生成 ]
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                onClick = onGenerate,
                enabled = !isLoading,
                modifier = Modifier
                    .weight(1.1f)
                    .height(38.dp)
                    .testTag("generate_replies_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                shape = RoundedCornerShape(8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("生成回覆", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            Button(
                onClick = onRegenerate,
                enabled = !isLoading,
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .testTag("regenerate_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF59E0B),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (regenCount > 0) "重新生成 ($regenCount)" else "重新生成",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun CompactRoleChipsRow(
    selectedRole: String,
    onRoleSelected: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Clear Button
        OutlinedButton(
            onClick = onClearHistory,
            modifier = Modifier.height(26.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE53935)),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp)
        ) {
            Icon(imageVector = Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(2.dp))
            Text("清除", fontSize = 10.sp)
        }

        // Quick role chips
        KNOWN_ROLES.forEach { role ->
            val isSelected = role == selectedRole
            AssistChip(
                onClick = { onRoleSelected(role) },
                label = {
                    Text(
                        text = role,
                        fontSize = 10.sp,
                        color = if (isSelected) Color.White else Color(0xFF2C3E50)
                    )
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = if (isSelected) PrimaryBlue else RoleBadgeBg.copy(alpha = 0.5f)
                ),
                border = AssistChipDefaults.assistChipBorder(
                    enabled = true,
                    borderColor = if (isSelected) PrimaryBlue else Color(0xFFB0C4DE)
                ),
                modifier = Modifier.height(26.dp)
            )
        }
    }
}

@Composable
fun FitScreenCandidates(
    speaker: String,
    candidates: List<com.example.data.CandidateReply>,
    fontSizeSp: Int,
    currentSpokenText: String?,
    regenCount: Int,
    isLoading: Boolean,
    onRegenerate: () -> Unit,
    onSelectCandidate: (com.example.data.CandidateReply) -> Unit
) {
    if (candidates.isEmpty()) {
        Card(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "💡 請輸入問題並點擊「生成回覆」，\n五種態度傾向的廣東話陳述句將即時顯示於此！\n（若回覆不理想可隨時點擊【重新生成】）",
                    textAlign = TextAlign.Center,
                    color = TextMuted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Left role badge: "對\n{rel}\n說"
            Surface(
                modifier = Modifier
                    .width(34.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.5.dp, RoleBadgeBorder, RoundedCornerShape(8.dp)),
                color = RoleBadgeBg
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 4.dp, horizontal = 1.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "對",
                        fontSize = (fontSizeSp - 4).coerceAtLeast(11).sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E3A8A)
                    )
                    Text(
                        text = speaker,
                        fontSize = (fontSizeSp - 3).coerceAtLeast(12).sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1E3A8A),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 1.dp)
                    )
                    Text(
                        text = "說",
                        fontSize = (fontSizeSp - 4).coerceAtLeast(11).sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E3A8A)
                    )
                }
            }

            // 5 Candidate Cards distributed evenly in available height so no scrolling is needed!
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                candidates.forEach { candidate ->
                    CandidateReplyCard(
                        candidate = candidate,
                        fontSizeSp = fontSizeSp,
                        isSpeakingThis = currentSpokenText == candidate.text,
                        onSelect = onSelectCandidate,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun CompactCustomReplyBar(
    customText: String,
    fontSizeSp: Int,
    onCustomTextChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "自訂：",
                fontSize = (fontSizeSp - 3).coerceAtLeast(11).sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )

            BasicTextField(
                value = customText,
                onValueChange = onCustomTextChange,
                textStyle = TextStyle(
                    color = Color(0xFF0F172A),
                    fontSize = (fontSizeSp - 2).coerceAtLeast(13).sp,
                    fontWeight = FontWeight.Medium
                ),
                singleLine = true,
                cursorBrush = SolidColor(PrimaryBlue),
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .background(Color(0xFFF8FAFC), RoundedCornerShape(6.dp))
                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp)
                    .testTag("custom_reply_input"),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (customText.isEmpty()) {
                            Text(
                                text = "輸入自訂回覆...",
                                fontSize = 12.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                        innerTextField()
                    }
                }
            )

            Spacer(modifier = Modifier.width(6.dp))

            Button(
                onClick = onSubmit,
                enabled = customText.isNotBlank(),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .height(38.dp)
                    .testTag("submit_custom_reply_btn"),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
            ) {
                Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(13.dp))
                Spacer(modifier = Modifier.width(2.dp))
                Text("發送", fontSize = 11.sp)
            }
        }
    }
}

