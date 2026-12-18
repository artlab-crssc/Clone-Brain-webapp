package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.TextDark

@Composable
fun DisclaimerDialog(
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(20.dp))
                .border(2.dp, Color(0xFF0F172A), RoundedCornerShape(20.dp)),
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFFEF3C7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = Color(0xFFD97706),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "免責聲明與使用條款",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextDark
                            )
                            Text(
                                text = "「複製大腦計劃」 · 最後更新：2026年11月",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF64748B)
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("close_disclaimer_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "關閉",
                            tint = Color(0xFF475569)
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    thickness = 1.dp,
                    color = Color(0xFFE2E8F0)
                )

                // Scrollable Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DisclaimerSectionCard(
                        title = "1. 開發者與服務性質",
                        body = "本應用程式（「本服務」）由 HA CRSSC ARTLab（「我們」）開發及營運。本服務是一款輔助溝通（AAC）工具，旨在協助有言語障礙的人士表達日常需求、偏好和想法。本服務不是醫療器械（not a medical device），其設計目的不是診斷、治療、治愈或預防任何疾病。"
                    )

                    DisclaimerSectionCard(
                        title = "2. 不提供醫療建議",
                        body = "本服務不提供醫療建議、診斷或治療方案。分身所生成的任何與健康相關的內容，僅供溝通輔助和參考之用，不得被視為專業醫療意見。您應始終尋求合資格醫生、言語治療師或其他醫療專業人員的建議，不應因本服務的輸出而延遲或放棄尋求專業協助。"
                    )

                    DisclaimerSectionCard(
                        title = "3. AI 生成內容的限制",
                        body = "本服務使用人工智能（AI）技術生成回應。AI 生成的內容可能不準確、不完整、過時，或在特定語境下不恰當。分身的輸出是基於您所提供的個人資料和問卷回答進行的概率性預測，而非對您真實想法的確定性複製。您或您的照顧者負有最終責任，在輸出任何 AI 生成的內容之前進行確認和判斷。"
                    )

                    DisclaimerSectionCard(
                        title = "4. 語音克隆的授權與限制",
                        body = "• 授權基礎：只有在獲得您（或用戶的法定監護人）的明確、知情且自願的同意後，我們才會使用您的錄音來生成合成聲音。\n\n• 使用範圍：您的合成聲音僅用於透過本服務輸出您本人確認過的內容。我們不會使用您的聲音生成您未經確認的資訊，也不會將其用於與本服務無關的目的。\n\n• 第三方限制：您不得使用本服務來複製、提取或模仿任何未經授權的第三方聲音。您保證上傳的錄音是您本人的聲音，或您已獲得聲音所有者的合法授權。\n\n• 撤回權：您可以隨時在應用程式設定中停用合成聲音功能，並要求刪除相關的語音模型和錄音資料。"
                    )

                    // Emergency Warning Card Highlighted
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFDC2626))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.WarningAmber,
                                    contentDescription = null,
                                    tint = Color(0xFFDC2626),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "5. 緊急情況",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF991B1B)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "本服務不是緊急服務，也不是即時求助工具。 如果您或他人面臨即時醫療緊急情況（例如呼吸困難、突發劇痛、跌倒受傷），請立即致電 999 或前往最近的急症室。不要等待或依賴本服務來處理緊急狀況。",
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = Color(0xFF7F1D1D)
                            )
                        }
                    }

                    DisclaimerSectionCard(
                        title = "6. 責任限制",
                        body = "在適用法律允許的最大範圍內，HA CRSSC ARTLab 對因使用或無法使用本服務而產生的任何直接、間接、附帶或後果性損失不承擔責任，包括但不限於：依賴 AI 生成內容而作出的決定、因語音克隆被未經授權使用而造成的損害，或本服務因維護、故障或網絡問題而中斷所導致的損失。"
                    )

                    DisclaimerSectionCard(
                        title = "7. 用戶責任",
                        body = "您同意僅將本服務用於合法和恰當的溝通目的。您不得利用本服務生成虛假、誤導、騷擾性或侵犯他人權利的內容。您對透過本服務輸出的所有內容承擔最終責任。"
                    )

                    DisclaimerSectionCard(
                        title = "8. 知識產權",
                        body = "本服務的軟件、設計、商標及原創內容（不包括用戶提供的錄音和個人資料）的知識產權歸 HA CRSSC ARTLab 所有。您不得對本服務進行反向工程、修改或複製，除非獲得我們的書面同意。"
                    )

                    DisclaimerSectionCard(
                        title = "9. 聯絡我們",
                        body = "如對本免責聲明或本服務有任何疑問，請聯絡中心治療師。"
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    thickness = 1.dp,
                    color = Color(0xFFE2E8F0)
                )

                // Footer Action
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("confirm_disclaimer_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "我已閱讀並明白 (確認)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun DisclaimerSectionCard(
    title: String,
    body: String
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = title,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = Color(0xFF334155)
            )
        }
    }
}
