package com.aura.feature.library.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.aura.feature.library.design.AuraColors
import com.aura.feature.library.design.AuraSpacing
import com.aura.feature.library.design.GlassCard

@Composable
fun AuraBottomNav(
    currentRoute: String?,
    onNavigate: (Screen) -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AuraSpacing.md, vertical = AuraSpacing.sm),
        contentPadding = PaddingValues(vertical = AuraSpacing.sm),
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavItem(
                screen = Screen.Home,
                icon = Icons.Default.Home,
                label = "Home",
                currentRoute = currentRoute,
                onNavigate = onNavigate,
            )
            NavItem(
                screen = Screen.Search,
                icon = Icons.Default.Search,
                label = "Search",
                currentRoute = currentRoute,
                onNavigate = onNavigate,
            )
            NavItem(
                screen = Screen.Library,
                icon = Icons.AutoMirrored.Filled.List,
                label = "Library",
                currentRoute = currentRoute,
                onNavigate = onNavigate,
            )
        }
    }
}

@Composable
private fun NavItem(
    screen: Screen,
    icon: ImageVector,
    label: String,
    currentRoute: String?,
    onNavigate: (Screen) -> Unit,
) {
    val isActive = currentRoute == screen.route
    val tintColor = if (isActive) AuraColors.Accent else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = Modifier
            .clickable { onNavigate(screen) }
            .padding(horizontal = AuraSpacing.md, vertical = AuraSpacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tintColor)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = tintColor)
    }
}
