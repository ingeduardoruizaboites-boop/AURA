package com.aura.feature.library.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(AuraSpacing.md),
    content: @Composable ColumnScope.() -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val glassSurface = if (isDark) AuraColors.DarkGlassSurface else AuraColors.LightGlassSurface
    val glassBorder = if (isDark) AuraColors.DarkGlassBorder else AuraColors.LightGlassBorder
    val shape = RoundedCornerShape(AuraRadii.Medium)

    Column(
        modifier = modifier
            .background(glassSurface, shape)
            .border(1.dp, glassBorder, shape)
            .padding(contentPadding),
        content = content,
    )
}
