package com.example.oneclient.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/**
 * 全局主题（三端共用）。深浅色跟随系统；
 * 颜色见 [LightColors]/[DarkColors]，字体见 [AppTypography]，尺寸见 [Dimens]。
 * 所有定制都收敛在本包，不要散落在各页面。
 */
@Composable
fun OneClientTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content,
    )
}
