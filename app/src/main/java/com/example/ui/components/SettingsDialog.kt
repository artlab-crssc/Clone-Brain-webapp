package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LlmBackendType
import com.example.data.remote.GoogleSheetsManager

@Composable
fun SettingsDialog(
    currentBackend: LlmBackendType,
    currentRemoteUrl: String,
    currentWebhookUrl: String,
    onDismiss: () -> Unit,
    onSave: (LlmBackendType, String, String) -> Unit,
    onTestConnection: ((String, (Boolean, String) -> Unit) -> Unit)? = null,
    onOpenProfile: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var isAuthenticated by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isPasswordError by remember { mutableStateOf(false) }

    // Gate entry with password "Pass2462"
    if (!isAuthenticated) {
        AlertDialog(
            onDismissRequest = onDismiss,
            icon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "🔒 系統設定驗證",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "進入「系統設定」需要管理員權限，請輸入密碼以繼續：",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = {
                            passwordInput = it
                            isPasswordError = false
                        },
                        label = { Text("管理員密碼") },
                        placeholder = { Text("請輸入密碼") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_password_input"),
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (passwordVisible) "隱藏密碼" else "顯示密碼"
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (passwordInput == "Pass2462") {
                                    isAuthenticated = true
                                    isPasswordError = false
                                } else {
                                    isPasswordError = true
                                }
                            }
                        ),
                        isError = isPasswordError,
                        supportingText = if (isPasswordError) {
                            { Text("❌ 密碼錯誤，請重新輸入", color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                        } else null
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (passwordInput == "Pass2462") {
                            isAuthenticated = true
                            isPasswordError = false
                        } else {
                            isPasswordError = true
                        }
                    },
                    modifier = Modifier.testTag("confirm_password_btn")
                ) {
                    Text("確認")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("取消")
                }
            }
        )
        return
    }

    var selectedBackend by remember { mutableStateOf(currentBackend) }
    var remoteUrl by remember { mutableStateOf(currentRemoteUrl) }
    var webhookUrl by remember { mutableStateOf(currentWebhookUrl) }
    var isTesting by remember { mutableStateOf(false) }
    var testResultMsg by remember { mutableStateOf<String?>(null) }
    var testResultSuccess by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val sheetsManager = remember { GoogleSheetsManager(context) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("⚙️ 系統設定", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Section 1: 個人檔案 (人物設定) Section inside 系統設定
                Text(
                    text = "👤 個人檔案 (人物設定)：",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBFDBFE))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "複製大腦計劃人物檔案",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF1E3A8A)
                            )
                        }
                        Text(
                            text = "設定及載入 .json 人物性格、親疏關係、口頭禪與五級傾向回應範本。",
                            fontSize = 11.sp,
                            color = Color(0xFF334155)
                        )
                        if (onOpenProfile != null) {
                            Button(
                                onClick = {
                                    onDismiss()
                                    onOpenProfile()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("開啟「複製大腦計劃人物檔案」管理", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = DividerDefaults.color)

                // Section 2: AI 模型與引擎設定
                Text(
                    text = "🤖 選擇數碼分身 AI 思考與生成引擎：",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                // Option 1: Custom Remote Server (crsscatlab.ddns.net)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedBackend = LlmBackendType.CUSTOM_REMOTE_API }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedBackend == LlmBackendType.CUSTOM_REMOTE_API,
                        onClick = { selectedBackend = LlmBackendType.CUSTOM_REMOTE_API }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text("自訂遠程 LLM API（crsscatlab 伺服器）", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("https://crsscatlab.ddns.net:6022/v1/responses", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }

                if (selectedBackend == LlmBackendType.CUSTOM_REMOTE_API) {
                    OutlinedTextField(
                        value = remoteUrl,
                        onValueChange = { remoteUrl = it },
                        label = { Text("遠程 API 端點網址") },
                        placeholder = { Text("https://crsscatlab.ddns.net:6022/v1/responses") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("remote_url_input")
                    )
                }

                // Option 2: Gemini 3.5 Flash
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedBackend = LlmBackendType.GEMINI_3_5_FLASH }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedBackend == LlmBackendType.GEMINI_3_5_FLASH,
                        onClick = { selectedBackend = LlmBackendType.GEMINI_3_5_FLASH }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text("Gemini 3.5 Flash 雲端引擎", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("Google 官方多模態語言模型", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                // Option 3: Local Offline Synthesizer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedBackend = LlmBackendType.OFFLINE_SYNTHESIZER }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedBackend == LlmBackendType.OFFLINE_SYNTHESIZER,
                        onClick = { selectedBackend = LlmBackendType.OFFLINE_SYNTHESIZER }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text("純本機離線分身引擎", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("無須聯網，依據 Amos 人物檔案規則瞬間生成五級回覆", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = DividerDefaults.color)

                // Section 3: Google Sheets Section
                Text(
                    text = "📊 Google Sheet 對話同步設定：",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9))
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.TableChart, contentDescription = null, tint = Color(0xFF0F9D58), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("指定 Google Sheet 儲存表格", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Text(
                            text = "表格 ID: 1MV69mM4qYUW9vbrlY1QijIshwL-pjzAnQXeuK0FjK5k",
                            fontSize = 11.sp,
                            color = Color(0xFF475569)
                        )

                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(GoogleSheetsManager.SPREADSHEET_URL)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("開啟指定 Google Sheet", fontSize = 12.sp)
                        }

                        OutlinedTextField(
                            value = webhookUrl,
                            onValueChange = { webhookUrl = it },
                            label = { Text("Apps Script Web App 接收端網址 (可選)") },
                            placeholder = { Text("https://script.google.com/macros/s/.../exec") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sheets_webhook_input")
                        )

                        Text(
                            text = "💡 部署重要須知：發布時「誰可以存取 (Who has access)」務必選擇【任何人 (Anyone)】，若選「僅限我自己」Google 會拒絕連線並回傳 HTTP 404。",
                            fontSize = 10.5.sp,
                            color = Color(0xFFB45309),
                            lineHeight = 15.sp,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )

                        OutlinedButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Google Apps Script", sheetsManager.getAppsScriptTemplate()))
                                Toast.makeText(context, "已複製 Apps Script 範本！可於 Sheet【擴充功能】>【Apps Script】貼上並發布為 Web App", Toast.LENGTH_LONG).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("複製 Apps Script 接收端範本", fontSize = 11.sp)
                        }

                        if (onTestConnection != null) {
                            OutlinedButton(
                                onClick = {
                                    isTesting = true
                                    testResultMsg = null
                                    onTestConnection(webhookUrl.trim()) { success, msg ->
                                        isTesting = false
                                        testResultSuccess = success
                                        testResultMsg = msg
                                    }
                                },
                                enabled = webhookUrl.isNotBlank() && !isTesting,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (isTesting) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("連線測試中…", fontSize = 12.sp)
                                } else {
                                    Text("🚀 立即測試連線並向 Sheet 寫入測試行", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            testResultMsg?.let { msg ->
                                Surface(
                                    color = if (testResultSuccess) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = msg,
                                        fontSize = 11.sp,
                                        color = if (testResultSuccess) Color(0xFF15803D) else Color(0xFFB91C1C),
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        selectedBackend,
                        remoteUrl.ifBlank { "https://crsscatlab.ddns.net:6022/v1/responses" },
                        webhookUrl
                    )
                    onDismiss()
                },
                modifier = Modifier.testTag("save_settings_btn")
            ) {
                Text("套用設定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
