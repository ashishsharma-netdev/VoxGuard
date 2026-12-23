package com.voxguard.app.ui.theme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
private val VoxColors = darkColorScheme(
    primary = Color(0xFF10B981), secondary = Color(0xFF6366F1),
    background = Color(0xFF0B101B), surface = Color(0xFF131B2E),
    onBackground = Color(0xFFF8FAFC), onSurface = Color(0xFFF8FAFC)
)
@Composable fun VoxGuardTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = VoxColors, content = content)
}
