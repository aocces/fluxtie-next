package com.huanchengfly.tieba.post.ui.common.theme.compose

import android.annotation.SuppressLint
import android.os.Build
import android.provider.Settings
import androidx.compose.material.Colors
import androidx.compose.material.ContentAlpha
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.compositionLocalOf
import com.huanchengfly.tieba.post.ui.common.anim.LocalMotionSpeedProfile
import com.huanchengfly.tieba.post.ui.common.anim.MotionSpeedProfile
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.collectPreferenceAsState
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.utils.DEFAULT_SEED_COLOR
import com.huanchengfly.tieba.post.utils.ThemeUtil
import com.huanchengfly.tieba.post.utils.appPreferences
import com.huanchengfly.tieba.post.utils.parseColorHexOrNull
import com.huanchengfly.tieba.post.utils.compose.darken
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme
import top.yukonga.miuix.kmp.theme.Colors as MiuixColors
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme as miuixDarkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme as miuixLightColorScheme

@Stable
data class ExtendedColors(
    val theme: String,
    val isNightMode: Boolean,
    val primary: Color = Color.Unspecified,
    val onPrimary: Color = Color.Unspecified,
    val accent: Color = Color.Unspecified,
    val onAccent: Color = Color.Unspecified,
    val primaryContainer: Color = Color.Unspecified,
    val onPrimaryContainer: Color = Color.Unspecified,
    val secondaryContainer: Color = Color.Unspecified,
    val onSecondaryContainer: Color = Color.Unspecified,
    val topBar: Color = Color.Unspecified,
    val onTopBar: Color = Color.Unspecified,
    val onTopBarSecondary: Color = Color.Unspecified,
    val onTopBarActive: Color = Color.Unspecified,
    val topBarSurface: Color = Color.Unspecified,
    val onTopBarSurface: Color = Color.Unspecified,
    val bottomBar: Color = Color.Unspecified,
    val bottomBarSurface: Color = Color.Unspecified,
    val onBottomBarSurface: Color = Color.Unspecified,
    val text: Color = Color.Unspecified,
    val textSecondary: Color = Color.Unspecified,
    val textDisabled: Color = Color.Unspecified,
    val background: Color = Color.Unspecified,
    val chip: Color = Color.Unspecified,
    val onChip: Color = Color.Unspecified,
    val unselected: Color = Color.Unspecified,
    val card: Color = Color.Unspecified,
    val floorCard: Color = Color.Unspecified,
    val divider: Color = Color.Unspecified,
    val shadow: Color = Color.Unspecified,
    val indicator: Color = Color.Unspecified,
    val windowBackground: Color = Color.Unspecified,
    val placeholder: Color = Color.Unspecified,
)

/** UI 主题风格：MiUIX（小米 HyperOS 风格）/ Prism（prism_ui 设计令牌移植）。 */
enum class UiThemeStyle(val key: String) {
    Miuix("miuix"),
    Prism("prism");

    companion object {
        fun fromKey(key: String): UiThemeStyle = if (key == "prism") Prism else Miuix
    }
}

val LocalUiThemeStyle = compositionLocalOf { UiThemeStyle.Miuix }

val LocalExtendedColors = staticCompositionLocalOf {
    ExtendedColors(
        ThemeUtil.THEME_DEFAULT,
        false,
    )
}


@SuppressLint("ConflictingOnColor")
fun getColorPalette(
    darkTheme: Boolean,
    extendedColors: ExtendedColors
): Colors {
    val primaryColor = extendedColors.primary
    val secondaryColor = extendedColors.primary
    return if (darkTheme) {
        darkColors(
            primary = primaryColor,
            primaryVariant = primaryColor.darken(),
            secondary = secondaryColor,
            secondaryVariant = Color(0xFF3F310A),
            onSecondary = Color(0xFFFFFFFF),
            background = extendedColors.background,
            onBackground = extendedColors.text,
            surface = extendedColors.card,
        )
    } else {
        lightColors(
            primary = primaryColor,
            primaryVariant = primaryColor.darken(),
            secondary = secondaryColor,
            secondaryVariant = Color(0xFF000000),
            onSecondary = Color(0xFFFFFFFF),
            background = extendedColors.background,
            onBackground = extendedColors.text,
            surface = extendedColors.card,
        )
    }
}

@Composable
private fun getDynamicColor(
    theme: String,
    tonalPalette: TonalPalette,
): ExtendedColors {
    val isDarkColorPalette = ThemeUtil.isNightMode(theme)
    return if (isDarkColorPalette) {
        if (theme == ThemeUtil.THEME_AMOLED_DARK) {
            getBlackDarkDynamicColor(tonalPalette)
        } else {
            getDarkDynamicColor(tonalPalette)
        }
    } else {
        getLightDynamicColor(tonalPalette)
    }
}

@Composable
private fun getDynamicTopBarColor(
    tonalPalette: TonalPalette,
    isNightMode: Boolean = false,
): Color {
    val topBarUsePrimaryColor =
        LocalContext.current.appPreferences.toolbarPrimaryColor
    val primaryColor = tonalPalette.primary40
    val backgroundColor = tonalPalette.neutralVariant99
    return if (topBarUsePrimaryColor) {
        primaryColor
    } else {
        backgroundColor
    }
}

@Composable
private fun getDynamicOnTopBarColor(
    tonalPalette: TonalPalette,
): Color {
    val topBarUsePrimaryColor =
        LocalContext.current.appPreferences.toolbarPrimaryColor
    val onPrimaryColor = tonalPalette.primary100
    val onBackgroundColor = tonalPalette.neutralVariant10
    return if (topBarUsePrimaryColor) {
        onPrimaryColor
    } else {
        onBackgroundColor
    }
}

@Composable
private fun getDynamicOnTopBarSecondaryColor(
    tonalPalette: TonalPalette,
    isNightMode: Boolean = false,
): Color {
    val topBarUsePrimaryColor =
        LocalContext.current.appPreferences.toolbarPrimaryColor
    val primaryColor = tonalPalette.primary80
    val backgroundColor = tonalPalette.neutralVariant40
    return if (topBarUsePrimaryColor) {
        primaryColor
    } else {
        backgroundColor
    }
}

@Composable
private fun getDynamicOnTopBarActiveColor(
    tonalPalette: TonalPalette,
): Color {
    val topBarUsePrimaryColor =
        LocalContext.current.appPreferences.toolbarPrimaryColor
    val primaryColor = tonalPalette.primary100
    val backgroundColor = tonalPalette.neutralVariant0
    return if (topBarUsePrimaryColor) {
        primaryColor
    } else {
        backgroundColor
    }
}

@Composable
private fun getDynamicTopBarSurfaceColor(
    tonalPalette: TonalPalette,
): Color {
    val topBarUsePrimaryColor =
        LocalContext.current.appPreferences.toolbarPrimaryColor
    val primaryColor = tonalPalette.primary90
    val backgroundColor = tonalPalette.neutralVariant95
    return if (topBarUsePrimaryColor) {
        primaryColor
    } else {
        backgroundColor
    }
}

@Composable
private fun getDynamicOnTopBarSurfaceColor(
    tonalPalette: TonalPalette,
): Color {
    val topBarUsePrimaryColor =
        LocalContext.current.appPreferences.toolbarPrimaryColor
    val primaryColor = tonalPalette.primary10
    val backgroundColor = tonalPalette.neutralVariant30
    return if (topBarUsePrimaryColor) {
        primaryColor
    } else {
        backgroundColor
    }
}

@Composable
private fun getLightDynamicColor(tonalPalette: TonalPalette): ExtendedColors {
    return ExtendedColors(
        theme = "dynamic",
        isNightMode = false,
        primary = tonalPalette.primary40,
        onPrimary = tonalPalette.primary100,
        accent = tonalPalette.secondary40,
        onAccent = tonalPalette.secondary100,
        topBar = getDynamicTopBarColor(tonalPalette),
        onTopBar = getDynamicOnTopBarColor(tonalPalette),
        onTopBarSecondary = getDynamicOnTopBarSecondaryColor(tonalPalette),
        onTopBarActive = getDynamicOnTopBarActiveColor(tonalPalette),
        topBarSurface = getDynamicTopBarSurfaceColor(tonalPalette),
        onTopBarSurface = getDynamicOnTopBarSurfaceColor(tonalPalette),
        bottomBar = tonalPalette.neutralVariant99,
        bottomBarSurface = tonalPalette.neutralVariant95,
        onBottomBarSurface = tonalPalette.neutralVariant30,
        text = tonalPalette.neutralVariant10,
        textSecondary = tonalPalette.neutralVariant40,
        textDisabled = tonalPalette.neutralVariant70,
        background = tonalPalette.neutralVariant99,
        chip = tonalPalette.neutralVariant95,
        onChip = tonalPalette.neutralVariant40,
        unselected = tonalPalette.neutralVariant60,
        card = tonalPalette.neutralVariant99,
        floorCard = tonalPalette.neutralVariant95,
        divider = tonalPalette.neutralVariant95,
        shadow = tonalPalette.neutralVariant90,
        indicator = tonalPalette.neutralVariant95,
        windowBackground = tonalPalette.neutralVariant99,
        placeholder = tonalPalette.neutralVariant100,
    )
}

@Composable
private fun getDarkDynamicColor(tonalPalette: TonalPalette): ExtendedColors {
    return ExtendedColors(
        theme = "dynamic",
        isNightMode = true,
        primary = tonalPalette.primary80,
        onPrimary = tonalPalette.primary10,
        accent = tonalPalette.secondary80,
        onAccent = tonalPalette.secondary20,
        topBar = tonalPalette.neutralVariant10,
        onTopBar = tonalPalette.neutralVariant90,
        onTopBarSecondary = tonalPalette.neutralVariant70,
        onTopBarActive = tonalPalette.neutralVariant100,
        topBarSurface = tonalPalette.neutralVariant20,
        onTopBarSurface = tonalPalette.neutralVariant70,
        bottomBar = tonalPalette.neutralVariant10,
        bottomBarSurface = tonalPalette.neutralVariant20,
        onBottomBarSurface = tonalPalette.neutralVariant70,
        text = tonalPalette.neutralVariant90,
        textSecondary = tonalPalette.neutralVariant70,
        textDisabled = tonalPalette.neutralVariant50,
        background = tonalPalette.neutralVariant10,
        chip = tonalPalette.neutralVariant20,
        onChip = tonalPalette.neutralVariant60,
        unselected = tonalPalette.neutralVariant40,
        card = tonalPalette.neutralVariant20,
        floorCard = tonalPalette.neutralVariant20,
        divider = tonalPalette.neutralVariant20,
        shadow = tonalPalette.neutralVariant20,
        indicator = tonalPalette.neutralVariant10,
        windowBackground = tonalPalette.neutralVariant10,
        placeholder = tonalPalette.neutralVariant50,
    )
}

@Composable
private fun getBlackDarkDynamicColor(tonalPalette: TonalPalette): ExtendedColors {
    return ExtendedColors(
        theme = "dynamic",
        isNightMode = true,
        primary = tonalPalette.primary80,
        onPrimary = tonalPalette.primary10,
        accent = tonalPalette.secondary80,
        onAccent = tonalPalette.secondary20,
        topBar = tonalPalette.neutralVariant0,
        onTopBar = tonalPalette.neutralVariant90,
        onTopBarSecondary = tonalPalette.neutralVariant70,
        onTopBarActive = tonalPalette.neutralVariant100,
        topBarSurface = tonalPalette.neutralVariant10,
        onTopBarSurface = tonalPalette.neutralVariant70,
        bottomBar = tonalPalette.neutralVariant0,
        bottomBarSurface = tonalPalette.neutralVariant10,
        onBottomBarSurface = tonalPalette.neutralVariant70,
        text = tonalPalette.neutralVariant90,
        textSecondary = tonalPalette.neutralVariant70,
        textDisabled = tonalPalette.neutralVariant50,
        background = tonalPalette.neutralVariant0,
        chip = tonalPalette.neutralVariant10,
        onChip = tonalPalette.neutralVariant50,
        unselected = tonalPalette.neutralVariant40,
        card = tonalPalette.neutralVariant10,
        floorCard = tonalPalette.neutralVariant10,
        divider = tonalPalette.neutralVariant10,
        shadow = tonalPalette.neutralVariant10,
        indicator = tonalPalette.neutralVariant10,
        windowBackground = tonalPalette.neutralVariant0,
        placeholder = tonalPalette.neutralVariant50,
    )
}

@Composable
private fun getThemeColorForTheme(theme: String): ExtendedColors {
    val context = LocalContext.current
    val nowTheme = ThemeUtil.getCurrentTheme(theme)
    val textColor =
        Color(App.ThemeDelegate.getColorByAttr(context, R.attr.colorText, nowTheme))
    val bottomBarColor =
        Color(App.ThemeDelegate.getColorByAttr(context, R.attr.colorNavBar, nowTheme))
    return ExtendedColors(
        theme = nowTheme,
        isNightMode = ThemeUtil.isNightMode(nowTheme),
        primary = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorNewPrimary,
                nowTheme
            )
        ),
        onPrimary = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorOnAccent,
                nowTheme
            )
        ),
        accent = Color(App.ThemeDelegate.getColorByAttr(context, R.attr.colorAccent, nowTheme)),
        onAccent = Color(App.ThemeDelegate.getColorByAttr(context, R.attr.colorOnAccent, nowTheme)),
        topBar = Color(App.ThemeDelegate.getColorByAttr(context, R.attr.colorToolbar, nowTheme)),
        onTopBar = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorToolbarItem,
                nowTheme
            )
        ),
        onTopBarSecondary = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorToolbarItemSecondary,
                nowTheme
            )
        ),
        onTopBarActive = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorToolbarItemActive,
                nowTheme
            )
        ),
        topBarSurface = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorToolbarSurface,
                nowTheme
            )
        ),
        onTopBarSurface = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorOnToolbarSurface,
                nowTheme
            )
        ),
        bottomBar = bottomBarColor,
        bottomBarSurface = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorNavBarSurface,
                nowTheme
            )
        ),
        onBottomBarSurface = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorOnNavBarSurface,
                nowTheme
            )
        ),
        text = textColor.copy(alpha = ContentAlpha.high),
        textSecondary = textColor.copy(alpha = ContentAlpha.medium),
        textDisabled = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.color_text_disabled,
                nowTheme
            )
        ),
        background = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorBackground,
                nowTheme
            )
        ),
        chip = Color(App.ThemeDelegate.getColorByAttr(context, R.attr.colorChip, nowTheme)),
        onChip = Color(App.ThemeDelegate.getColorByAttr(context, R.attr.colorOnChip, nowTheme)),
        unselected = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorUnselected,
                nowTheme
            )
        ),
        card = Color(App.ThemeDelegate.getColorByAttr(context, R.attr.colorCard, nowTheme)),
        floorCard = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorFloorCard,
                nowTheme
            )
        ),
        divider = Color(App.ThemeDelegate.getColorByAttr(context, R.attr.colorDivider, nowTheme)),
        shadow = Color(App.ThemeDelegate.getColorByAttr(context, R.attr.shadow_color, nowTheme)),
        indicator = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorIndicator,
                nowTheme
            )
        ),
        windowBackground = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorWindowBackground,
                nowTheme
            )
        ),
        placeholder = Color(
            App.ThemeDelegate.getColorByAttr(
                context,
                R.attr.colorPlaceholder,
                nowTheme
            )
        ),
    )
}

/**
 * MD3 种子配色：从种子色 + DynamicSchemeVariant（高保真/内容/鲜明等）生成完整配色。
 */
private fun getSeedColor(
    seedHex: String,
    variantName: String,
    isDark: Boolean,
    isAmoled: Boolean,
    toolbarPrimaryColor: Boolean,
): ExtendedColors {
    val seedColor = Color(parseColorHexOrNull(seedHex) ?: DEFAULT_SEED_COLOR)
    val scheme = dynamicColorScheme(
        seedColor = seedColor,
        isDark = isDark,
        isAmoled = isAmoled && isDark,
        style = runCatching { PaletteStyle.valueOf(variantName) }
            .getOrDefault(PaletteStyle.TonalSpot),
    )
    val onSurfaceSecondary = scheme.onSurfaceVariant
    return ExtendedColors(
        theme = ThemeUtil.THEME_CUSTOM,
        isNightMode = isDark,
        primary = scheme.primary,
        onPrimary = scheme.onPrimary,
        accent = scheme.primary,
        onAccent = scheme.onPrimary,
        primaryContainer = scheme.primaryContainer,
        onPrimaryContainer = scheme.onPrimaryContainer,
        secondaryContainer = scheme.secondaryContainer,
        onSecondaryContainer = scheme.onSecondaryContainer,
        topBar = if (toolbarPrimaryColor) scheme.primary else scheme.background,
        onTopBar = if (toolbarPrimaryColor) scheme.onPrimary else scheme.onBackground,
        onTopBarSecondary = if (toolbarPrimaryColor) {
            scheme.onPrimary.copy(alpha = 0.8f)
        } else {
            scheme.onBackground.copy(alpha = 0.6f)
        },
        onTopBarActive = if (toolbarPrimaryColor) scheme.onPrimary else scheme.primary,
        topBarSurface = if (toolbarPrimaryColor) scheme.primaryContainer else scheme.surfaceContainerHigh,
        onTopBarSurface = if (toolbarPrimaryColor) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
        bottomBar = scheme.surface,
        bottomBarSurface = scheme.surfaceContainer,
        onBottomBarSurface = scheme.onSurface,
        text = scheme.onBackground,
        textSecondary = onSurfaceSecondary,
        textDisabled = scheme.outline,
        background = scheme.background,
        chip = scheme.surfaceContainerHigh,
        onChip = scheme.onSurfaceVariant,
        unselected = scheme.onSurfaceVariant.copy(alpha = 0.6f),
        card = scheme.surfaceContainerLow,
        floorCard = scheme.surfaceContainer,
        divider = scheme.outlineVariant,
        shadow = Color.Black.copy(alpha = if (isDark) 0.4f else 0.15f),
        indicator = scheme.primary,
        windowBackground = scheme.background,
        placeholder = scheme.outlineVariant,
    )
}

/**
 * MiUIX 默认主题色板到项目 ExtendedColors 的桥接。
 * MiUIX 语义中页面背景使用 surface（Scaffold 默认 containerColor），卡片使用 surfaceContainer。
 */
private fun miuixExtendedColors(
    miuix: MiuixColors,
    theme: String,
    isDark: Boolean,
): ExtendedColors = ExtendedColors(
    theme = theme,
    isNightMode = isDark,
    primary = miuix.primary,
    onPrimary = miuix.onPrimary,
    accent = miuix.primary,
    onAccent = miuix.onPrimary,
    primaryContainer = miuix.primaryContainer,
    onPrimaryContainer = miuix.onPrimaryContainer,
    secondaryContainer = miuix.secondaryContainer,
    onSecondaryContainer = miuix.onSecondaryContainer,
    topBar = miuix.surface,
    onTopBar = miuix.onSurface,
    onTopBarSecondary = miuix.onSurfaceSecondary,
    onTopBarActive = miuix.primary,
    topBarSurface = miuix.surfaceContainer,
    onTopBarSurface = miuix.onSurfaceContainer,
    bottomBar = miuix.surfaceContainer,
    bottomBarSurface = miuix.surfaceContainer,
    onBottomBarSurface = miuix.onSurfaceContainer,
    text = miuix.onBackground,
    // MiUIX 原生次级正文色（浅色 60% 黑 / 深色 50% 白），不使用蓝紫灰 onBackgroundVariant
    textSecondary = miuix.onSurfaceVariantSummary,
    textDisabled = miuix.disabledOnSurface,
    background = miuix.surface,
    chip = miuix.surfaceContainerHigh,
    onChip = miuix.onSurface,
    unselected = miuix.onSurfaceVariantSummary,
    card = miuix.surfaceContainer,
    floorCard = miuix.surfaceVariant,
    divider = miuix.dividerLine,
    shadow = Color.Black.copy(alpha = if (isDark) 0.4f else 0.15f),
    indicator = miuix.primary,
    windowBackground = miuix.surface,
    placeholder = miuix.surfaceContainerHigh,
)

/** MiUIX 色板桥接到现有 Material 2 MaterialTheme.Colors。 */
private fun miuixMaterialColors(miuix: MiuixColors, isDark: Boolean): Colors {
    return if (isDark) {
        darkColors(
            primary = miuix.primary,
            primaryVariant = miuix.primaryVariant,
            secondary = miuix.primary,
            secondaryVariant = miuix.primaryVariant,
            background = miuix.surface,
            surface = miuix.surfaceContainer,
            error = miuix.error,
            onPrimary = miuix.onPrimary,
            onSecondary = miuix.onPrimary,
            onBackground = miuix.onBackground,
            onSurface = miuix.onSurface,
            onError = miuix.onError,
        )
    } else {
        lightColors(
            primary = miuix.primary,
            primaryVariant = miuix.primaryVariant,
            secondary = miuix.primary,
            secondaryVariant = miuix.primaryVariant,
            background = miuix.surface,
            surface = miuix.surfaceContainer,
            error = miuix.error,
            onPrimary = miuix.onPrimary,
            onSecondary = miuix.onPrimary,
            onBackground = miuix.onBackground,
            onSurface = miuix.onSurface,
            onError = miuix.onError,
        )
    }
}

@Composable
fun TiebaLiteTheme(
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val theme by remember { ThemeUtil.themeState }
    // 深浅色模式仍跟随项目主题设置；色板采用 MiUIX 默认蓝主题（浅色 #3482FF / 深色 #277AF7）
    val isDark = ThemeUtil.isNightMode(theme)
    val backgroundImagePath by context.dataStore.collectPreferenceAsState(
        key = stringPreferencesKey("translucent_theme_background_path"),
        defaultValue = ""
    )
    val uiThemeStyleKey by context.dataStore.collectPreferenceAsState(
        key = stringPreferencesKey("ui_theme_style"),
        defaultValue = "miuix"
    )
    val motionSpeedKey by context.dataStore.collectPreferenceAsState(
        key = stringPreferencesKey("motion_speed_profile"),
        defaultValue = "elegant"
    )
    val liquidGlassKey by context.dataStore.collectPreferenceAsState(
        key = stringPreferencesKey("liquid_glass_mode"),
        defaultValue = "standard"
    )
    val tabAnimationKey by context.dataStore.collectPreferenceAsState(
        key = stringPreferencesKey("tab_animation"),
        defaultValue = "slide"
    )
    val feedCardLayoutKey by context.dataStore.collectPreferenceAsState(
        key = stringPreferencesKey("feed_card_layout_style"),
        defaultValue = "classic"
    )
    val useSeedTheme by context.dataStore.collectPreferenceAsState(
        key = booleanPreferencesKey("use_seed_theme"),
        defaultValue = false
    )
    val seedColorHex by context.dataStore.collectPreferenceAsState(
        key = stringPreferencesKey("custom_primary_color"),
        defaultValue = "#FF3482FF"
    )
    val useMonetTheme by context.dataStore.collectPreferenceAsState(
        key = booleanPreferencesKey("useDynamicColorTheme"),
        defaultValue = false
    )
    val textScaleFollowSystem by context.dataStore.collectPreferenceAsState(
        key = booleanPreferencesKey("text_scale_follow_system"),
        defaultValue = true
    )
    val customFontScale by context.dataStore.collectPreferenceAsState(
        key = floatPreferencesKey("fontScale"),
        defaultValue = 1.0f
    )
    val themeStyle = remember(uiThemeStyleKey) { UiThemeStyle.fromKey(uiThemeStyleKey) }
    val motionSpeed = remember(motionSpeedKey) { MotionSpeedProfile.fromKey(motionSpeedKey) }
    val liquidGlassMode = remember(liquidGlassKey) { LiquidGlassMode.fromKey(liquidGlassKey) }
    val tabAnimationMode = remember(tabAnimationKey) { TabAnimationMode.fromKey(tabAnimationKey) }
    val feedCardLayoutStyle = remember(feedCardLayoutKey) { FeedCardLayoutStyle.fromKey(feedCardLayoutKey) }
    val baseDensity = LocalDensity.current
    val systemFontScale = Settings.System.getFloat(context.contentResolver, Settings.System.FONT_SCALE, 1.0f)
    val effectiveFontScale = if (textScaleFollowSystem) systemFontScale else customFontScale

    // 主题色彩：显式种子色优先；其次 Monet 动态壁纸取色；默认保持两套主题原生默认主色
    val monetSeedColor = remember(context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) dynamicTonalPalette(context).primary40 else null
    }
    val customSeed: Color? = when {
        useSeedTheme -> Color(parseColorHexOrNull(seedColorHex) ?: 0xFF3482FF.toInt())
        useMonetTheme && monetSeedColor != null -> monetSeedColor
        else -> null
    }

    val transparentBg = backgroundImagePath.isNotBlank()

    val palettes = remember(themeStyle, isDark, theme, transparentBg, customSeed) {
        if (themeStyle == UiThemeStyle.Prism) {
            val seed = customSeed ?: PrismTokens.seedColor
            prismThemeColors(isDark, theme, transparentBg, seed)
        } else {
            val base = (if (isDark) miuixDarkColorScheme() else miuixLightColorScheme()).copy(
                // MiUIX 默认 onBackgroundVariant 为蓝紫灰（#8C93B0 / #787E96），会让分组标题等呈紫色调；改为中性灰
                onBackgroundVariant = if (isDark) Color(0xFF9E9E9E) else Color(0xFF757575),
            )
            val base2 = if (customSeed != null) {
                // 自定义种子色直接作为主色，保留所选亮蓝/原色纯度（避免 TonalSpot 把 #2196F3 压成暗灰蓝 #306088）
                val onSeed = if (customSeed.luminance() > 0.55f) Color.Black else Color.White
                val seedTint = customSeed.copy(alpha = if (isDark) 0.24f else 0.12f)
                    .compositeOver(base.surfaceContainer)
                val seedDisabled = customSeed.copy(alpha = if (isDark) 0.35f else 0.36f)
                    .compositeOver(base.surface)
                base.copy(
                    primary = customSeed,
                    onPrimary = onSeed,
                    primaryVariant = customSeed,
                    onPrimaryVariant = onSeed,
                    primaryContainer = seedTint,
                    onPrimaryContainer = if (customSeed.luminance() > 0.55f) customSeed.darken() else customSeed,
                    tertiaryContainer = seedTint,
                    onTertiaryContainer = if (customSeed.luminance() > 0.55f) customSeed.darken() else customSeed,
                    tertiaryContainerVariant = seedTint,
                    disabledPrimary = seedDisabled,
                    disabledPrimaryButton = seedDisabled,
                    disabledPrimarySlider = seedDisabled,
                )
            } else {
                base
            }
            val mc = if (transparentBg) {
                base2.copy(background = Color.Transparent, surface = Color.Transparent)
            } else {
                base2
            }
            mc to miuixExtendedColors(mc, theme, isDark)
        }
    }
    val miuixColors = palettes.first
    val extendedColors = palettes.second
    val materialColors = remember(miuixColors, isDark) {
        miuixMaterialColors(miuixColors, isDark)
    }
    val materialShapes = if (themeStyle == UiThemeStyle.Prism) PrismShapes else Shapes

    CompositionLocalProvider(
        LocalMotionSpeedProfile provides motionSpeed,
        LocalUiThemeStyle provides themeStyle,
        LocalLiquidGlassMode provides liquidGlassMode,
        LocalTabAnimationMode provides tabAnimationMode,
        LocalFeedCardLayoutStyle provides feedCardLayoutStyle,
        LocalDensity provides Density(baseDensity.density, effectiveFontScale),
    ) {
        MiuixTheme(colors = miuixColors) {
            CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
                MaterialTheme(
                    colors = materialColors,
                    typography = Typography,
                    shapes = materialShapes,
                    content = {
                        content()
                        com.huanchengfly.tieba.post.utils.FirstLaunchNoticeHost()
                        com.huanchengfly.tieba.post.utils.LocalFavoriteNoticeHost()
                        com.huanchengfly.tieba.post.ui.widgets.compose.ShareMenuSheetHost { }
                    },
                )
            }
        }
    }
}

object ExtendedTheme {
    val colors: ExtendedColors
        @Composable
        get() = LocalExtendedColors.current
}
