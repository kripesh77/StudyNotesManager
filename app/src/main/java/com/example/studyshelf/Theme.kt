package com.example.studyshelf

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun StudyShelfTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = if (dark) {
            darkColorScheme(
                primary = Color(0xFFD0BCFF),
                primaryContainer = Color(0xFF4F378B),
                background = Color(0xFF121212),
                onPrimary = Color(0xFF381E72),
                onBackground = Color(0xFFE6E1E5),
                surface = Color(0xFF1C1B1F),
                onSurface = Color(0xFFE6E1E5)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF6750A4),
                primaryContainer = Color(0xFFADD8F6),
                background = Color(0xFFFFFFFF),
                onPrimary = Color(0xFFFFFFFF),
                onBackground = Color(0xFF000000),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF000000)
            )
        },
        content = content
    )
}
