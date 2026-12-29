package com.huanchengfly.tieba.post.ui.common.theme.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.hct.Hct
import com.materialkolor.scheme.DynamicScheme
import com.materialkolor.scheme.SchemeTonalSpot
import top.yukonga.miuix.kmp.theme.Colors as MiuixColors
import top.yukonga.miuix.kmp.theme.darkColorScheme as miuixDarkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme as miuixLightColorScheme

/**
 * Prism UI 主题移植（设计令牌来源于仓库内 prism_ui 源码，非 Flutter 运行时依赖）：
 * - 默认种子色：prism_ui ThemeData 默认 `_baselineSeed = 0xFF6750A4`、默认风格 `ColorStyle.soft`（TonalSpot）；
 * - 中性色阶：按 prism_ui `color.dart` 的 chroma 上限（纸面 1.5 / 容器 3.0）与深色卡片固定 tone（15/21/27）、
 *   深色 onSurface tone 97 精确复刻；
 * - 表面层级：按 `surface.dart` 的 `SurfaceLevel.colorOf` 映射（浅色 page=surfaceContainer、card=surfaceBright；
 *   深色 page=surface、card=surfaceContainer）；
 * - 圆角：group 卡片使用 AppCorner.listGroup = 26dp（由 [LocalUiThemeStyle] 在卡片组件侧消费）。
 */
object PrismTokens {
    val seedColor = Color(0xFF6750A4)
    const val ListGroupCornerDp = 26
}

private data class PrismScheme(
    val isDark: Boolean,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val error: Color,
    val onError: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
    val page: Color,
    val card: Color,
    val block: Color,
    val inset: Color,
)

private fun buildPrismScheme(dark: Boolean, seedColor: Color = PrismTokens.seedColor): PrismScheme {
    val source = Hct.fromInt(seedColor.toArgb())
    val scheme = SchemeTonalSpot(
        sourceColorHct = source,
        isDark = dark,
        contrastLevel = 0.0,
        specVersion = ColorSpec.SpecVersion.SPEC_2021,
        platform = DynamicScheme.Platform.PHONE,
    )

    // primaryContainer 色阶：prism_ui 限制 chroma 不超过 48
    val pHue = scheme.primaryPalette.hue
    val pChroma = minOf(scheme.primaryPalette.chroma, 48.0)
    val primaryContainer = Color(Hct.from(pHue, pChroma, if (dark) 30.0 else 90.0).toInt())
    val onPrimaryContainer = Color(Hct.from(pHue, pChroma, if (dark) 90.0 else 30.0).toInt())

    // neutral 色阶：hue 与 chroma 取自 neutralPalette，上限按 prism_ui 常量收敛
    val neutralHue = scheme.neutralPalette.hue
    val neutralChroma = scheme.neutralPalette.chroma
    fun neutral(maxChroma: Double, tone: Double): Color =
        Color(Hct.from(neutralHue, minOf(neutralChroma, maxChroma), tone).toInt())

    val surfaceChromaCap = 3.0
    val paperChromaCap = 1.5

    val prismSurface = neutral(paperChromaCap, if (dark) 6.0 else 98.0)             // Material surface 98 / 6
    val prismSurfaceBright = neutral(paperChromaCap, if (dark) 24.0 else 98.0)      // surfaceBright 98 / 24
    val prismSurfaceContainer = neutral(surfaceChromaCap, if (dark) 15.0 else 94.0) // 暗色覆盖 darkCardTone=15
    val prismSurfaceHigh = neutral(surfaceChromaCap, if (dark) 21.0 else 92.0)      // 暗色覆盖 darkBlockTone=21
    val prismSurfaceHighest = neutral(surfaceChromaCap, if (dark) 27.0 else 90.0)   // 暗色覆盖 darkInsetTone=27
    val prismOutlineVariant = neutral(4.0, if (dark) 30.0 else 80.0)                // outlineVariant tone 80/30，chroma<=4

    // SurfaceLevel.colorOf：page/card/block/inset 映射
    val page = if (dark) prismSurface else prismSurfaceContainer
    val card = if (dark) prismSurfaceContainer else prismSurfaceBright
    val block = if (dark) prismSurfaceHigh else prismSurfaceContainer
    val inset = prismSurfaceHighest

    return PrismScheme(
        isDark = dark,
        primary = Color(scheme.primary),
        onPrimary = Color(scheme.onPrimary),
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondaryContainer = Color(scheme.secondaryContainer),
        onSecondaryContainer = Color(scheme.onSecondaryContainer),
        error = Color(scheme.error),
        onError = Color(scheme.onError),
        onSurface = if (dark) neutral(3.0, 97.0) else Color(scheme.onSurface),
        onSurfaceVariant = Color(scheme.onSurfaceVariant),
        outline = Color(scheme.outline),
        outlineVariant = prismOutlineVariant,
        page = page,
        card = card,
        block = block,
        inset = inset,
    )
}

/** 将 Prism UI 色板映射到 MiUIX 组件色板（使 MiUIX 原生组件与 MiuixTheme 也同步呈现 Prism 配色）。 */
internal fun prismMiuixColors(dark: Boolean, transparentBackground: Boolean, seedColor: Color = PrismTokens.seedColor): MiuixColors {
    val p = buildPrismScheme(dark, seedColor)
    val base = if (dark) miuixDarkColorScheme() else miuixLightColorScheme()
    return base.copy(
        primary = p.primary,
        onPrimary = p.onPrimary,
        primaryVariant = p.primary,
        onPrimaryVariant = p.onPrimaryContainer,
        error = p.error,
        onError = p.onError,
        primaryContainer = p.primaryContainer,
        onPrimaryContainer = p.onPrimaryContainer,
        secondary = p.secondaryContainer,
        onSecondary = p.onSecondaryContainer,
        secondaryContainer = p.secondaryContainer,
        onSecondaryContainer = p.onSecondaryContainer,
        tertiaryContainer = p.primaryContainer,
        onTertiaryContainer = p.onPrimaryContainer,
        tertiaryContainerVariant = p.block,
        background = if (transparentBackground) Color.Transparent else p.page,
        onBackground = p.onSurface,
        onBackgroundVariant = p.onSurfaceVariant,
        surface = if (transparentBackground) Color.Transparent else p.page,
        onSurface = p.onSurface,
        surfaceVariant = p.block,
        onSurfaceSecondary = p.onSurfaceVariant,
        onSurfaceVariantSummary = p.onSurfaceVariant.copy(alpha = 0.75f),
        onSurfaceVariantActions = p.onSurfaceVariant.copy(alpha = 0.7f),
        surfaceContainer = p.card,
        onSurfaceContainer = p.onSurface,
        onSurfaceContainerVariant = p.onSurfaceVariant,
        surfaceContainerHigh = p.block,
        onSurfaceContainerHigh = p.onSurfaceVariant,
        surfaceContainerHighest = p.inset,
        onSurfaceContainerHighest = p.onSurface,
        outline = p.outline,
        dividerLine = p.outlineVariant,
        sliderBackground = p.inset,
    )
}

/** 一次性返回 Prism 主题所需的 MiUIX 色板与 ExtendedColors 映射对。 */
internal fun prismThemeColors(
    dark: Boolean,
    theme: String,
    transparentBackground: Boolean,
    seedColor: Color = PrismTokens.seedColor,
): Pair<MiuixColors, ExtendedColors> {
    val p = buildPrismScheme(dark, seedColor)
    val miuix = prismMiuixColors(dark, transparentBackground, seedColor)
    val extended = ExtendedColors(
        theme = theme,
        isNightMode = dark,
        primary = p.primary,
        onPrimary = p.onPrimary,
        accent = p.primary,
        onAccent = p.onPrimary,
        primaryContainer = p.primaryContainer,
        onPrimaryContainer = p.onPrimaryContainer,
        secondaryContainer = p.secondaryContainer,
        onSecondaryContainer = p.onSecondaryContainer,
        topBar = p.page,
        onTopBar = p.onSurface,
        onTopBarSecondary = p.onSurfaceVariant,
        onTopBarActive = p.primary,
        topBarSurface = p.card,
        onTopBarSurface = p.onSurface,
        bottomBar = p.page,
        bottomBarSurface = p.card,
        onBottomBarSurface = p.onSurface,
        text = p.onSurface,
        textSecondary = p.onSurfaceVariant,
        textDisabled = p.onSurfaceVariant.copy(alpha = 0.6f),
        background = if (transparentBackground) Color.Transparent else p.page,
        // chip 使用 Prism SurfaceLevel.block（中性低彩度纸面色）而非 secondaryContainer，
        // 避免 secondaryContainer 的紫蓝色相让标签/勾选行底衬呈紫色或薰衣草色
        chip = p.block,
        onChip = p.onSurface,
        unselected = p.onSurfaceVariant,
        card = p.card,
        floorCard = p.block,
        divider = p.outlineVariant,
        shadow = Color.Black.copy(alpha = if (dark) 0.4f else 0.12f),
        indicator = p.primary,
        windowBackground = if (transparentBackground) Color.Transparent else p.page,
        placeholder = p.block,
    )
    return miuix to extended
}
