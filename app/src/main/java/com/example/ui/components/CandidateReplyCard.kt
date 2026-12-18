package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CandidateReply
import com.example.ui.theme.Sentiment1Bg
import com.example.ui.theme.Sentiment1Border
import com.example.ui.theme.Sentiment1Text
import com.example.ui.theme.Sentiment2Bg
import com.example.ui.theme.Sentiment2Border
import com.example.ui.theme.Sentiment2Text
import com.example.ui.theme.Sentiment3Bg
import com.example.ui.theme.Sentiment3Border
import com.example.ui.theme.Sentiment3Text
import com.example.ui.theme.Sentiment4Bg
import com.example.ui.theme.Sentiment4Border
import com.example.ui.theme.Sentiment4Text
import com.example.ui.theme.Sentiment5Bg
import com.example.ui.theme.Sentiment5Border
import com.example.ui.theme.Sentiment5Text
import com.example.ui.theme.WarningBg
import com.example.ui.theme.WarningBorder

@Composable
fun CandidateReplyCard(
    candidate: CandidateReply,
    fontSizeSp: Int,
    isSpeakingThis: Boolean,
    onSelect: (CandidateReply) -> Unit,
    modifier: Modifier = Modifier
) {
    val (bgColor, borderColor, textColor) = if (candidate.isError) {
        Triple(WarningBg, WarningBorder, Color(0xFF555555))
    } else {
        when (candidate.index) {
            0 -> Triple(Sentiment1Bg, Sentiment1Border, Sentiment1Text)
            1 -> Triple(Sentiment2Bg, Sentiment2Border, Sentiment2Text)
            2 -> Triple(Sentiment3Bg, Sentiment3Border, Sentiment3Text)
            3 -> Triple(Sentiment4Bg, Sentiment4Border, Sentiment4Text)
            4 -> Triple(Sentiment5Bg, Sentiment5Border, Sentiment5Text)
            else -> Triple(Sentiment3Bg, Sentiment3Border, Sentiment3Text)
        }
    }

    val animatedBg by animateColorAsState(
        targetValue = if (isSpeakingThis) bgColor.copy(alpha = 0.7f) else bgColor,
        label = "candidate_bg"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("candidate_card_${candidate.index}")
            .clickable(enabled = !candidate.isError) {
                onSelect(candidate)
            },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = animatedBg),
        border = BorderStroke(2.dp, if (isSpeakingThis) MaterialTheme.colorScheme.primary else borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp, pressedElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 2.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            color = borderColor.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = candidate.stanceLabel,
                                fontSize = (fontSizeSp - 5).coerceAtLeast(9).sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 0.5.dp)
                            )
                        }

                        if (isSpeakingThis) {
                            Text(
                                text = "🔊 播放中…",
                                fontSize = (fontSizeSp - 5).coerceAtLeast(9).sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.size(1.dp))

                    Text(
                        text = candidate.text,
                        fontSize = fontSizeSp.sp,
                        lineHeight = (fontSizeSp + 3).sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textColor,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(3.dp))

                IconButton(
                    onClick = { onSelect(candidate) },
                    enabled = !candidate.isError,
                    modifier = Modifier
                        .size(28.dp)
                        .testTag("speak_btn_${candidate.index}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "朗讀此回覆",
                        tint = if (isSpeakingThis) MaterialTheme.colorScheme.primary else textColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
