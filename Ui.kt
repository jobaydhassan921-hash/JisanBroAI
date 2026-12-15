package com.jisanbro.ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jisanbro.ai.ui.theme.JisanColors

@Composable
fun NeonScreen(title: String, online: Boolean, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(JisanColors.Navy, Color(0xFF030814))))
            .statusBarsPadding().padding(horizontal = 16.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassCard(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = JisanColors.Cyan, modifier = Modifier.padding(12.dp))
            }
            Spacer(Modifier.weight(1f))
            StatusChip(online)
            Spacer(Modifier.weight(1f))
        }
        Text(title, fontSize = 30.sp, fontFamily = FontFamily.Serif, color = Color.White)
        Spacer(Modifier.height(12.dp))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).navigationBarsPadding(), content = content)
    }
}

@Composable
fun StatusChip(online: Boolean) {
    GlassCard {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(if (online) Color(0xFF00E676) else Color(0xFF7C8AA5)))
            Spacer(Modifier.width(8.dp))
            Text(if (online) "KEY SET" else "OFFLINE", color = Color.White.copy(0.8f), fontSize = 12.sp, letterSpacing = 2.sp)
        }
    }
}

@Composable
fun SectionCard(title: String? = null, content: @Composable ColumnScope.() -> Unit) {
    GlassCard(Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
        Column(Modifier.padding(16.dp)) {
            if (title != null) {
                Text(title, color = JisanColors.Cyan, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
            }
            content()
        }
    }
}

@Composable
fun NeonChip(text: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected, onClick = onClick, label = { Text(text) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0x3300E676), selectedLabelColor = Color(0xFF69F0AE),
        ),
    )
}

@Composable
fun SwitchRow(text: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text, color = Color.White.copy(0.9f), fontSize = 14.sp, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        Switch(checked, onChange)
    }
}
