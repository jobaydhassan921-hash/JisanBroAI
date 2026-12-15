package com.jisanbro.ai.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.border
import androidx.compose.ui.unit.dp
import com.jisanbro.ai.ui.theme.JisanColors

/** Glass-style card: translucent fill + neon gradient border. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    val border = Brush.linearGradient(listOf(JisanColors.Cyan, JisanColors.Purple))
    Box(
        modifier = modifier
            .clip(shape)
            .background(JisanColors.Glass)
            .border(BorderStroke(1.dp, border), shape)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it },
    ) { content() }
}
