package com.sorachat.app.ui

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.sorachat.app.ui.theme.BarColor
import com.sorachat.app.ui.theme.Background
import com.sorachat.app.ui.theme.isDarkTheme

@Composable
fun SystemBars() {
    val view = LocalView.current
    val dark = isDarkTheme
    val top = Background.toArgb()
    val bottom = BarColor.toArgb()
    SideEffect {
        val window = (view.context as Activity).window
        window.statusBarColor = top
        window.navigationBarColor = bottom
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
}
