package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KNOWN_ROLES
import com.example.ui.theme.RoleBadgeBg

@Composable
fun QuickRoleChips(
    selectedRole: String,
    onRoleSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        KNOWN_ROLES.forEach { role ->
            val isSelected = role == selectedRole
            AssistChip(
                onClick = { onRoleSelected(role) },
                label = {
                    Text(
                        text = role,
                        fontSize = 12.sp,
                        color = if (isSelected) Color.White else Color(0xFF2C3E50)
                    )
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else RoleBadgeBg.copy(alpha = 0.5f)
                ),
                border = AssistChipDefaults.assistChipBorder(
                    enabled = true,
                    borderColor = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFFB0C4DE)
                ),
                modifier = Modifier.testTag("role_chip_$role")
            )
        }
    }
}
