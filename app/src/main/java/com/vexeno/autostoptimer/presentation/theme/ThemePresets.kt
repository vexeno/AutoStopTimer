package com.vexeno.autostoptimer.presentation.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * 预设主题。6 套柔和低饱和配色，每套含 light + dark 完整 ColorScheme。
 * 设计取向：primary 有辨识度但中低饱和，按钮/导航有色彩不抢眼；容器色更淡，避免"满屏生艳"。
 */
enum class ThemePreset(val key: String, val label: String) {
    PURPLE("purple", "紫"),
    BLUE("blue", "蓝"),
    GREEN("green", "绿"),
    ORANGE("orange", "橙"),
    RED("red", "红"),
    NEUTRAL("neutral", "中性灰");

    companion object {
        val DEFAULT: ThemePreset = PURPLE

        fun fromKey(key: String?): ThemePreset =
            values().firstOrNull { it.key == key } ?: DEFAULT
    }
}

fun lightSchemeFor(preset: ThemePreset): ColorScheme = when (preset) {
    ThemePreset.PURPLE -> lightColorScheme(
        primary = Color(0xFF6750A4), onPrimary = Color.White,
        primaryContainer = Color(0xFFEADDFF), onPrimaryContainer = Color(0xFF21005D),
        secondary = Color(0xFF625B71), onSecondary = Color.White,
        secondaryContainer = Color(0xFFE8DEF8), onSecondaryContainer = Color(0xFF1D192B),
        background = Color(0xFFFFFBFE), onBackground = Color(0xFF1C1B1F),
        surface = Color(0xFFFFFBFE), onSurface = Color(0xFF1C1B1F),
        surfaceVariant = Color(0xFFE7E0EC), onSurfaceVariant = Color(0xFF49454F),
        outline = Color(0xFF79747E)
    )
    ThemePreset.BLUE -> lightColorScheme(
        primary = Color(0xFF4A6688), onPrimary = Color.White,
        primaryContainer = Color(0xFFD7E2F4), onPrimaryContainer = Color(0xFF0E1F36),
        secondary = Color(0xFF5A6373), onSecondary = Color.White,
        secondaryContainer = Color(0xFFDDE3EB), onSecondaryContainer = Color(0xFF1A2027),
        background = Color(0xFFFAFBFC), onBackground = Color(0xFF1B1D20),
        surface = Color(0xFFFAFBFC), onSurface = Color(0xFF1B1D20),
        surfaceVariant = Color(0xFFE3E6EB), onSurfaceVariant = Color(0xFF46484D),
        outline = Color(0xFF74777C)
    )
    ThemePreset.GREEN -> lightColorScheme(
        primary = Color(0xFF4A6B57), onPrimary = Color.White,
        primaryContainer = Color(0xFFD6E8DC), onPrimaryContainer = Color(0xFF0C2417),
        secondary = Color(0xFF5B6357), onSecondary = Color.White,
        secondaryContainer = Color(0xFFE0E7DC), onSecondaryContainer = Color(0xFF1B2018),
        background = Color(0xFFFAFBF8), onBackground = Color(0xFF1B1D19),
        surface = Color(0xFFFAFBF8), onSurface = Color(0xFF1B1D19),
        surfaceVariant = Color(0xFFE2E6DF), onSurfaceVariant = Color(0xFF454A43),
        outline = Color(0xFF737871)
    )
    ThemePreset.ORANGE -> lightColorScheme(
        primary = Color(0xFF8A6B4F), onPrimary = Color.White,
        primaryContainer = Color(0xFFF4E2D2), onPrimaryContainer = Color(0xFF2E1F12),
        secondary = Color(0xFF73675B), onSecondary = Color.White,
        secondaryContainer = Color(0xFFEDE3D7), onSecondaryContainer = Color(0xFF27201A),
        background = Color(0xFFFCFBF8), onBackground = Color(0xFF1E1C19),
        surface = Color(0xFFFCFBF8), onSurface = Color(0xFF1E1C19),
        surfaceVariant = Color(0xFFEAE3DA), onSurfaceVariant = Color(0xFF4A453F),
        outline = Color(0xFF7B756D)
    )
    ThemePreset.RED -> lightColorScheme(
        primary = Color(0xFF8A5560), onPrimary = Color.White,
        primaryContainer = Color(0xFFF4D8DD), onPrimaryContainer = Color(0xFF3A1419),
        secondary = Color(0xFF735D61), onSecondary = Color.White,
        secondaryContainer = Color(0xFFEDE0E1), onSecondaryContainer = Color(0xFF2A1C1F),
        background = Color(0xFFFCFAF9), onBackground = Color(0xFF1F1B1C),
        surface = Color(0xFFFCFAF9), onSurface = Color(0xFF1F1B1C),
        surfaceVariant = Color(0xFFEFE3E4), onSurfaceVariant = Color(0xFF4B4446),
        outline = Color(0xFF7C7476)
    )
    ThemePreset.NEUTRAL -> lightColorScheme(
        primary = Color(0xFF5F6368), onPrimary = Color.White,
        primaryContainer = Color(0xFFE2E4E7), onPrimaryContainer = Color(0xFF1B1E21),
        secondary = Color(0xFF5E6166), onSecondary = Color.White,
        secondaryContainer = Color(0xFFE5E6E8), onSecondaryContainer = Color(0xFF1C1E20),
        background = Color(0xFFFAFBFC), onBackground = Color(0xFF1B1C1E),
        surface = Color(0xFFFAFBFC), onSurface = Color(0xFF1B1C1E),
        surfaceVariant = Color(0xFFE3E5E7), onSurfaceVariant = Color(0xFF44474A),
        outline = Color(0xFF74777A)
    )
}

fun darkSchemeFor(preset: ThemePreset): ColorScheme = when (preset) {
    ThemePreset.PURPLE -> darkColorScheme(
        primary = Color(0xFFD0BCFF), onPrimary = Color(0xFF381E72),
        primaryContainer = Color(0xFF4F378B), onPrimaryContainer = Color(0xFFEADDFF),
        secondary = Color(0xFFCCC2DC), onSecondary = Color(0xFF332D41),
        secondaryContainer = Color(0xFF4A4458), onSecondaryContainer = Color(0xFFE8DEF8),
        background = Color(0xFF1C1B1F), onBackground = Color(0xFFE6E1E5),
        surface = Color(0xFF1C1B1F), onSurface = Color(0xFFE6E1E5),
        surfaceVariant = Color(0xFF49454F), onSurfaceVariant = Color(0xFFCAC4D0),
        outline = Color(0xFF938F99)
    )
    ThemePreset.BLUE -> darkColorScheme(
        primary = Color(0xFFB0C7E6), onPrimary = Color(0xFF1B2D49),
        primaryContainer = Color(0xFF334A6B), onPrimaryContainer = Color(0xFFD7E2F4),
        secondary = Color(0xFFC0C8D2), onSecondary = Color(0xFF2A323D),
        secondaryContainer = Color(0xFF414953), onSecondaryContainer = Color(0xFFDDE3EB),
        background = Color(0xFF1A1C20), onBackground = Color(0xFFE4E6EA),
        surface = Color(0xFF1A1C20), onSurface = Color(0xFFE4E6EA),
        surfaceVariant = Color(0xFF42464D), onSurfaceVariant = Color(0xFFC9CED4),
        outline = Color(0xFF8B9096)
    )
    ThemePreset.GREEN -> darkColorScheme(
        primary = Color(0xFFBAD8C5), onPrimary = Color(0xFF1A3326),
        primaryContainer = Color(0xFF335144), onPrimaryContainer = Color(0xFFD6E8DC),
        secondary = Color(0xFFCBD0C6), onSecondary = Color(0xFF2A322B),
        secondaryContainer = Color(0xFF424940), onSecondaryContainer = Color(0xFFE0E7DC),
        background = Color(0xFF1A1C1A), onBackground = Color(0xFFE4E7E2),
        surface = Color(0xFF1A1C1A), onSurface = Color(0xFFE4E7E2),
        surfaceVariant = Color(0xFF424741), onSurfaceVariant = Color(0xFFC8D0C6),
        outline = Color(0xFF8B938C)
    )
    ThemePreset.ORANGE -> darkColorScheme(
        primary = Color(0xFFE5C2A4), onPrimary = Color(0xFF3D2818),
        primaryContainer = Color(0xFF6B4A35), onPrimaryContainer = Color(0xFFF4E2D2),
        secondary = Color(0xFFD6CABE), onSecondary = Color(0xFF372F26),
        secondaryContainer = Color(0xFF50473C), onSecondaryContainer = Color(0xFFEDE3D7),
        background = Color(0xFF1D1B17), onBackground = Color(0xFFE8E3DD),
        surface = Color(0xFF1D1B17), onSurface = Color(0xFFE8E3DD),
        surfaceVariant = Color(0xFF4A443D), onSurfaceVariant = Color(0xFFCDC8C0),
        outline = Color(0xFF8C857C)
    )
    ThemePreset.RED -> darkColorScheme(
        primary = Color(0xFFECC0C6), onPrimary = Color(0xFF4A2026),
        primaryContainer = Color(0xFF723842), onPrimaryContainer = Color(0xFFF4D8DD),
        secondary = Color(0xFFD6C3C5), onSecondary = Color(0xFF38292C),
        secondaryContainer = Color(0xFF503C40), onSecondaryContainer = Color(0xFFEDE0E1),
        background = Color(0xFF1E1A1B), onBackground = Color(0xFFEDE6E7),
        surface = Color(0xFF1E1A1B), onSurface = Color(0xFFEDE6E7),
        surfaceVariant = Color(0xFF4E4548), onSurfaceVariant = Color(0xFFD0C8CA),
        outline = Color(0xFF8E8487)
    )
    ThemePreset.NEUTRAL -> darkColorScheme(
        primary = Color(0xFFC5C8CC), onPrimary = Color(0xFF2A2D30),
        primaryContainer = Color(0xFF44474A), onPrimaryContainer = Color(0xFFE2E4E7),
        secondary = Color(0xFFC6C9CD), onSecondary = Color(0xFF2B2E31),
        secondaryContainer = Color(0xFF474A4D), onSecondaryContainer = Color(0xFFE5E6E8),
        background = Color(0xFF1A1B1D), onBackground = Color(0xFFE5E6E8),
        surface = Color(0xFF1A1B1D), onSurface = Color(0xFFE5E6E8),
        surfaceVariant = Color(0xFF43464A), onSurfaceVariant = Color(0xFFC8CBD0),
        outline = Color(0xFF8C9094)
    )
}

/** 设置页色块按钮用的主色显示（取 light 的 primary，深色模式下也能表现主色）。 */
fun presetPrimaryColor(preset: ThemePreset): Color = lightSchemeFor(preset).primary
