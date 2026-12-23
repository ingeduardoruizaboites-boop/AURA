package com.aura.feature.library.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
fun GlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Int = 48,
    content: @Composable () -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val glassSurface = if (isDark) AuraColors.DarkGlassSurface else AuraColors.LightGlassSurface
    val glassBorder = if (isDark) AuraColors.DarkGlassBorder else AuraColors.LightGlassBorder
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(glassSurface, CircleShape)
            .border(1.dp, glassBorder, CircleShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
