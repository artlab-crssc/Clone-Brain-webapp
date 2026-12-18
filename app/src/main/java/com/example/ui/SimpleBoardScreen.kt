package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.VolumeUp
import com.example.ui.components.DisclaimerDialog
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BoardPhrase
import com.example.data.SimpleBoardData
import com.example.ui.components.ConversationLogView
import com.example.ui.components.ProfileDialog
import com.example.ui.components.SettingsDialog
import com.example.ui.theme.BorderColor
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SoftBlueBg
import com.example.ui.theme.TextDark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleBoardScreen(
    viewModel: AacViewModel,
    onBackToModules: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val boardScale by viewModel.boardScale.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val customPhrases by viewModel.customPhrases.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val backendType by viewModel.backendType.collectAsState()
    val customRemoteUrl by viewModel.customRemoteUrl.collectAsState()
    val sheetsWebhookUrl by viewModel.sheetsWebhookUrl.collectAsState()
    val conversations by viewModel.conversations.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    var selectedCategory by remember { mutableStateOf(SimpleBoardData.CAT_CORE) }
    var showAddCustomDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var showDisclaimerDialog by remember { mutableStateOf(false) }
    var lastClickedPhraseId by remember { mutableStateOf<String?>(null) }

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
            onTestConnection = { url, cb -> viewModel.testSheetConnection(url, cb) },
            onOpenProfile = { showProfileDialog = true }
        )
    }

    if (showDisclaimerDialog) {
        DisclaimerDialog(
            onDismiss = { showDisclaimerDialog = false }
        )
    }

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
                    fontSizeSp = 18,
                    onSpeak = { viewModel.ttsManager.speak(it) },
                    onExportCsv = { viewModel.exportCsv(context) },
                    onClearAll = { viewModel.clearHistory() }
                )
            }
        }
    }

    if (showAddCustomDialog) {
        AddCustomPhraseDialog(
            onDismiss = { showAddCustomDialog = false },
            onAdd = { text, speech ->
                viewModel.addCustomPhrase(text, speech)
                showAddCustomDialog = false
            }
        )
    }

    // Determine phrases to display based on category
    val phrasesToDisplay: List<BoardPhrase> = when (selectedCategory) {
        SimpleBoardData.CAT_CORE -> SimpleBoardData.CORE_STARTER_PHRASES
        SimpleBoardData.CAT_PHYSICAL -> SimpleBoardData.PHYSICAL_PHRASES
        SimpleBoardData.CAT_MEDICAL -> SimpleBoardData.MEDICAL_PHRASES
        SimpleBoardData.CAT_CLARIFY -> SimpleBoardData.CLARIFY_PHRASES
        SimpleBoardData.CAT_FEELINGS -> SimpleBoardData.FEELINGS_PHRASES
        SimpleBoardData.CAT_EMERGENCY -> SimpleBoardData.EMERGENCY_PHRASES
        SimpleBoardData.CAT_FAVORITES -> {
            val all = SimpleBoardData.getAllPhrases() + customPhrases
            all.filter { favorites.contains(it.id) }
        }
        SimpleBoardData.CAT_CUSTOM -> customPhrases
        else -> SimpleBoardData.CORE_STARTER_PHRASES
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            SimpleBoardTopBar(
                boardScale = boardScale,
                onDecreaseScale = { viewModel.changeBoardScale(-0.15f) },
                onIncreaseScale = { viewModel.changeBoardScale(0.15f) },
                onOpenProfile = { showSettingsDialog = true },
                onOpenSettings = { showSettingsDialog = true },
                onOpenHistory = { showHistorySheet = true },
                onOpenDisclaimer = { showDisclaimerDialog = true },
                onBackToModules = onBackToModules
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Persistent Quick-Access Bar: "係 / 唔係 / 我唔知 / 痛 / 幫我" + Gaze scan hint
            PersistentQuickAccessSection(
                boardScale = boardScale,
                onPhraseClick = { phrase, cat ->
                    lastClickedPhraseId = phrase.id
                    viewModel.onSimpleBoardClick(phrase, cat)
                }
            )

            // Category Selector Tabs (Horizontal Scrollable)
            CategoryTabsRow(
                categories = SimpleBoardData.CATEGORIES,
                selectedCategory = selectedCategory,
                favoritesCount = favorites.size,
                customCount = customPhrases.size,
                onSelectCategory = { selectedCategory = it },
                onAddNewCustom = { showAddCustomDialog = true }
            )

            // Status feedback ticker
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = statusMessage,
                        fontSize = (11f * boardScale).coerceIn(10f, 16f).sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1E293B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "共 ${phrasesToDisplay.size} 項",
                        fontSize = 10.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }

            // The Core Grid of Phrases
            BoxWithConstraints(modifier = Modifier.weight(1f)) {
                val gridColumns = when {
                    maxWidth >= 900.dp -> 4
                    maxWidth >= 600.dp -> 3
                    selectedCategory == SimpleBoardData.CAT_CORE && maxWidth >= 480.dp -> 4
                    else -> 2
                }

                if (phrasesToDisplay.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (selectedCategory == SimpleBoardData.CAT_FAVORITES) "⭐ 暫無最愛項目" else "➕ 暫無自訂項目",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (selectedCategory == SimpleBoardData.CAT_FAVORITES)
                                    "在任何詞彙卡右上角點擊星號 ⭐ 即可加入「我的最愛」！"
                                else
                                    "點擊上方「+ 新增自訂」即可輸入專屬生活詞彙！",
                                fontSize = 12.sp,
                                color = Color(0xFF64748B),
                                textAlign = TextAlign.Center
                            )
                            if (selectedCategory == SimpleBoardData.CAT_CUSTOM) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { showAddCustomDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                                ) {
                                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("立即新增自訂詞彙")
                                }
                            }
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(gridColumns),
                        contentPadding = PaddingValues(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(phrasesToDisplay, key = { it.id }) { phrase ->
                            val isStarred = favorites.contains(phrase.id)
                            val isJustClicked = lastClickedPhraseId == phrase.id

                            BoardPhraseCard(
                                phrase = phrase,
                                boardScale = boardScale,
                                isStarred = isStarred,
                                isJustClicked = isJustClicked,
                                onClick = {
                                    lastClickedPhraseId = phrase.id
                                    viewModel.onSimpleBoardClick(phrase, selectedCategory)
                                },
                                onToggleStar = { viewModel.toggleFavorite(phrase.id) },
                                onDelete = if (phrase.isCustom) {
                                    { viewModel.deleteCustomPhrase(phrase.id) }
                                } else null
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SimpleBoardTopBar(
    boardScale: Float,
    onDecreaseScale: () -> Unit,
    onIncreaseScale: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenDisclaimer: () -> Unit = {},
    onBackToModules: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp)),
        color = Color.White.copy(alpha = 0.94f),
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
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
                        border = BorderStroke(1.dp, Color(0xFFCBD5E1))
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
                            text = { Text("返回主頁／切換模組", fontSize = 13.sp, fontWeight = FontWeight.Medium) },
                            onClick = {
                                menuExpanded = false
                                onBackToModules()
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Home, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(18.dp))
                            }
                        )
                    }
                }
            }

            // Middle: Title "簡易溝通板" solely
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
            ) {
                Text(
                    text = "簡易溝通板",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0F172A)
                )
            }

            // Right: ARTLAB Logo + A- / A+ Scaling Pill
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_artlab),
                    contentDescription = "ARTLAB Logo",
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    contentScale = ContentScale.Fit
                )

                // Scaling Pill: Button & Text enlarge together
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
                            .clickable { onDecreaseScale() }
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                            .testTag("board_scale_decrease"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("A-", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    }

                    Text(
                        text = "${(boardScale * 100).toInt()}%",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF059669),
                        modifier = Modifier.padding(horizontal = 3.dp)
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFE2E8F0))
                            .clickable { onIncreaseScale() }
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                            .testTag("board_scale_increase"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("A+", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    }
                }
            }
        }
    }
}

@Composable
fun PersistentQuickAccessSection(
    boardScale: Float,
    onPhraseClick: (BoardPhrase, String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp)),
        color = Color.White.copy(alpha = 0.96f),
        shadowElevation = 2.dp,
        border = BorderStroke(2.dp, Color(0xFF1E293B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // 5 High Priority Direct Action Buttons (Always Available with WCAG AAA Contrast)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // 1. 係 (Yes) - Green
                QuickResponseChip(
                    text = "望右 · 係",
                    bgColor = Color(0xFFDCFCE7),
                    borderColor = Color(0xFF15803D),
                    textColor = Color(0xFF000000), // Pure Black for AAA 14:1 contrast
                    modifier = Modifier.weight(1.1f),
                    boardScale = boardScale,
                    onClick = {
                        onPhraseClick(
                            BoardPhrase("quick_yes", "係", "即時應答", "thumb_up", cardColor = Color(0xFFDCFCE7), borderColor = Color(0xFF15803D)),
                            "即時應答"
                        )
                    }
                )

                // 2. 唔係 (No) - Red
                QuickResponseChip(
                    text = "望左 · 唔係",
                    bgColor = Color(0xFFFEE2E2),
                    borderColor = Color(0xFFDC2626),
                    textColor = Color(0xFF000000), // Pure Black for AAA 15:1 contrast
                    modifier = Modifier.weight(1.2f),
                    boardScale = boardScale,
                    onClick = {
                        onPhraseClick(
                            BoardPhrase("quick_no", "唔係", "即時應答", "thumb_down", cardColor = Color(0xFFFEE2E2), borderColor = Color(0xFFDC2626)),
                            "即時應答"
                        )
                    }
                )

                // 3. 我唔知 (Don't know) - Gray
                QuickResponseChip(
                    text = "望上 · 我唔知",
                    bgColor = Color(0xFFF8FAFC),
                    borderColor = Color(0xFF334155),
                    textColor = Color(0xFF000000),
                    modifier = Modifier.weight(1.3f),
                    boardScale = boardScale,
                    onClick = {
                        onPhraseClick(
                            BoardPhrase("quick_dont_know", "我唔知", "即時應答", "help_outline", borderColor = Color(0xFF334155)),
                            "即時應答"
                        )
                    }
                )

                // 4. 痛 (Pain) - Orange
                QuickResponseChip(
                    text = "痛！",
                    bgColor = Color(0xFFFFEDD5),
                    borderColor = Color(0xFFC2410C),
                    textColor = Color(0xFF000000),
                    modifier = Modifier.weight(0.9f),
                    boardScale = boardScale,
                    onClick = {
                        onPhraseClick(
                            BoardPhrase("quick_pain", "痛", "即時應答", "warning", cardColor = Color(0xFFFFEDD5), borderColor = Color(0xFFC2410C)),
                            "即時應答"
                        )
                    }
                )

                // 5. 幫我 (Help) - Blue
                QuickResponseChip(
                    text = "幫我",
                    bgColor = Color(0xFFE0F2FE),
                    borderColor = Color(0xFF0284C7),
                    textColor = Color(0xFF000000),
                    modifier = Modifier.weight(0.9f),
                    boardScale = boardScale,
                    onClick = {
                        onPhraseClick(
                            BoardPhrase("quick_help", "幫我", "即時應答", "pan_tool", cardColor = Color(0xFFE0F2FE), borderColor = Color(0xFF0284C7)),
                            "即時應答"
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun QuickResponseChip(
    text: String,
    bgColor: Color,
    borderColor: Color,
    textColor: Color,
    boardScale: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height((36f * boardScale).coerceIn(32f, 52f).dp),
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(2.dp, borderColor)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = (13f * boardScale).coerceIn(12f, 18f).sp,
                fontWeight = FontWeight.Black,
                color = textColor,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
fun CategoryTabsRow(
    categories: List<String>,
    selectedCategory: String,
    favoritesCount: Int,
    customCount: Int,
    onSelectCategory: (String) -> Unit,
    onAddNewCustom: () -> Unit
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        categories.forEach { cat ->
            val isSelected = cat == selectedCategory
            val labelText = when (cat) {
                SimpleBoardData.CAT_FAVORITES -> "⭐ 我的最愛 ($favoritesCount)"
                SimpleBoardData.CAT_CUSTOM -> "➕ 自訂 ($customCount)"
                SimpleBoardData.CAT_CORE -> "🌟 核心首頁"
                SimpleBoardData.CAT_EMERGENCY -> "🚨 緊急求助"
                else -> cat
            }

            FilterChip(
                selected = isSelected,
                onClick = { onSelectCategory(cat) },
                label = {
                    Text(
                        text = labelText,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                        color = if (isSelected) Color.White else Color(0xFF0F172A)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = if (cat == SimpleBoardData.CAT_EMERGENCY) Color(0xFFDC2626) else PrimaryBlue,
                    selectedLabelColor = Color.White,
                    containerColor = Color.White
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = if (isSelected) PrimaryBlue else Color(0xFF1E293B)
                ),
                modifier = Modifier.height(32.dp)
            )
        }

        // Add custom phrase button
        Surface(
            onClick = onAddNewCustom,
            modifier = Modifier.height(32.dp),
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFECFDF5),
            border = BorderStroke(2.dp, Color(0xFF059669))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = Color(0xFF047857),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "新增詞彙",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF047857)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BoardPhraseCard(
    phrase: BoardPhrase,
    boardScale: Float,
    isStarred: Boolean,
    isJustClicked: Boolean,
    onClick: () -> Unit,
    onToggleStar: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    // Dynamic height and font scaling driven by boardScale!
    val cardHeight = (74f * boardScale).coerceIn(66f, 130f).dp
    val fontSize = (16.5f * boardScale).coerceIn(15f, 28f).sp
    val iconSize = (28f * boardScale).coerceIn(24f, 44f).dp

    val defaultBg = phrase.cardColor ?: Color.White
    val cardBg by animateColorAsState(
        targetValue = if (isJustClicked) Color(0xFFBAE6FD) else defaultBg,
        label = "card_bg"
    )

    val strokeColor = if (isJustClicked) PrimaryBlue else (phrase.borderColor ?: Color(0xFF1E293B))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(cardHeight)
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(
                onClick = { onClick() },
                onLongClick = { onToggleStar() }
            )
            .testTag("board_card_${phrase.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(
            2.5.dp, // High-contrast solid border for low-vision accessibility
            strokeColor
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Main content: Big intuitive Icon + Large bold Text
            // Right padding reserves space for the 48dp Star and optional Delete button so text never overlaps
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = 10.dp,
                        top = 6.dp,
                        bottom = 6.dp,
                        end = if (onDelete != null) 80.dp else 50.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // High contrast icon box with crisp border
                Box(
                    modifier = Modifier
                        .size((40f * boardScale).coerceIn(34f, 56f).dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .border(1.5.dp, strokeColor, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = SimpleBoardData.getIcon(phrase.iconKey),
                        contentDescription = null,
                        tint = if (phrase.category == SimpleBoardData.CAT_EMERGENCY) Color(0xFFB91C1C) else strokeColor,
                        modifier = Modifier.size(iconSize)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Large, ultra-high-contrast text (pure black for WCAG AAA 21:1)
                Text(
                    text = phrase.text,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF000000), // Maximum WCAG AAA contrast
                    lineHeight = (fontSize.value * 1.25f).sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            // Top Right: Star / Favorite toggle (Full 48dp x 48dp accessible hitbox for eye-gaze / head-mouse)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 2.dp, top = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("delete_phrase_${phrase.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "刪除自訂卡片",
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Generous 48dp x 48dp touch hitbox with prominent 24dp star icon
                IconButton(
                    onClick = onToggleStar,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("star_phrase_${phrase.id}")
                ) {
                    Icon(
                        imageVector = if (isStarred) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = if (isStarred) "從我的最愛移除（可長按卡片加入或移除）" else "加到我的最愛（可長按卡片加入或移除）",
                        tint = if (isStarred) Color(0xFFD97706) else Color(0xFF64748B),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddCustomPhraseDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Unit
) {
    var text by remember { mutableStateOf("") }
    var speechText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("➕ 新增自訂溝通卡片", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "請輸入病友常用口語詞彙（如「我要戴眼鏡」、「拉窗簾」）：",
                    fontSize = 13.sp,
                    color = Color(0xFF475569)
                )

                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("卡片文字（廣東話）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = speechText,
                    onValueChange = { speechText = it },
                    label = { Text("發聲讀音（若相同可留空）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(text, speechText) },
                enabled = text.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("儲存卡片")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
