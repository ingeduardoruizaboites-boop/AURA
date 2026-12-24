package com.aura.feature.library.screens.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.aura.feature.library.design.AuraSpacing
import com.aura.feature.library.design.GlassCard

@Composable
fun SearchScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(AuraSpacing.md)) {
        Text(
            text = "Search",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = AuraSpacing.md),
        )
        GlassCard {
            Text(
                text = "Proximamente: busqueda en biblioteca (sesion 13).",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
