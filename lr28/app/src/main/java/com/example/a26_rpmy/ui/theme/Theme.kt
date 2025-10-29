package com.example.a26_rpmy.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.a25_rpmy.ui.theme.CoralPink
import com.example.a25_rpmy.ui.theme.DarkGray
import com.example.a25_rpmy.ui.theme.Downy10
import com.example.a25_rpmy.ui.theme.KigenGreen
import com.example.a25_rpmy.ui.theme.OceanBlue
import com.example.a25_rpmy.ui.theme.PureBlack
import com.example.a25_rpmy.ui.theme.PureWhite
import com.example.a25_rpmy.ui.theme.SandYellow
import com.example.a25_rpmy.ui.theme.SoftGray

private val LightColors = lightColorScheme(
    primary = Downy10,
    onPrimary = PureWhite,
    secondary = CoralPink,
    onSecondary = PureWhite,
    background = PureWhite,
    onBackground = PureBlack,
    surface = SoftGray,
    onSurface = PureBlack,
)

private val DarkColors = darkColorScheme(
    primary = OceanBlue,
    onPrimary = PureWhite,
    secondary = SandYellow,
    onSecondary = PureBlack,
    background = DarkGray,
    onBackground = PureWhite,
    surface = KigenGreen,
    onSurface = PureWhite,
)

@Composable
fun _26RPMYTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}