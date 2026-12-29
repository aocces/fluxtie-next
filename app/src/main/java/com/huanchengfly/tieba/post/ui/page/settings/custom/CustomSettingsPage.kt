package com.huanchengfly.tieba.post.ui.page.settings.custom

import android.app.Activity
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.DropdownMenu
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.Surface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.BoxWithConstraints
import com.huanchengfly.tieba.post.ui.page.settings.components.SettingRowLeadingIcon
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoSizeSelectActual
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material.icons.rounded.Upcoming
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewCompact
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.activities.AppFontSizeActivity
import com.huanchengfly.tieba.post.collectPreferenceAsState
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.goToActivity
import com.huanchengfly.tieba.post.rememberPreferenceAsMutableState
import com.huanchengfly.tieba.post.rememberPreferenceAsState
import com.huanchengfly.tieba.post.ui.common.anim.LocalMotionSpeedProfile
import com.huanchengfly.tieba.post.ui.common.anim.MotionTokens
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.LocalUiThemeStyle
import com.huanchengfly.tieba.post.ui.common.theme.compose.UiThemeStyle
import com.huanchengfly.tieba.post.ui.page.settings.components.AppearanceCard
import com.huanchengfly.tieba.post.ui.page.settings.components.CardDivider
import com.huanchengfly.tieba.post.ui.page.settings.components.KernelDropdownRow
import com.huanchengfly.tieba.post.ui.page.settings.components.SectionLabel
import com.huanchengfly.tieba.post.ui.page.settings.components.SettingRow
import com.huanchengfly.tieba.post.ui.page.settings.components.SettingsTopBar
import com.huanchengfly.tieba.post.ui.page.settings.components.ThemeSegmentedControl
import com.huanchengfly.tieba.post.ui.page.settings.components.SwitchSettingRow
import com.huanchengfly.tieba.post.ui.page.settings.components.settingsListContentPadding
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.FluxTieBrandIconCanvas
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.TitleCentredToolbar
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.utils.AppIconUtil
import com.huanchengfly.tieba.post.utils.IconSpec
import com.huanchengfly.tieba.post.utils.LauncherIcons
import com.huanchengfly.tieba.post.utils.ThemeUtil
import com.huanchengfly.tieba.post.utils.appPreferences
import com.huanchengfly.tieba.post.utils.formatColorHex
import com.huanchengfly.tieba.post.utils.parseColorHexOrNull
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme
import com.huanchengfly.tieba.post.ui.page.destinations.MoreSettingsPageDestination
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator

private data class DarkStyleOption(
    val id: String,
    val name: String,
)

// 深色样式可选项（旧的静谧蓝已随前代主题一并移除）
private val DarkStyleOptions = listOf(
    DarkStyleOption(ThemeUtil.THEME_GREY_DARK, "grey"),
    DarkStyleOption(ThemeUtil.THEME_AMOLED_DARK, "amoled"),
)

/** 外观设置各分组 itemKey（顺序即列表顺序），供搜索锚点定位。 */
private val customSettingsItemKeys = listOf(
    "theme_preview", "style_options", "app_icon_label", "app_icon",
    "background_label", "background", "more"
)

@Destination
@Composable
fun CustomSettingsPage(
    navigator: DestinationsNavigator,
    anchor: String = "",
) {
    val context = LocalContext.current
    val darkStyleNames = mapOf(
        ThemeUtil.THEME_GREY_DARK to stringResource(id = R.string.title_dark_style_grey),
        ThemeUtil.THEME_AMOLED_DARK to stringResource(id = R.string.title_dark_style_amoled),
    )
    val currentTheme by remember { ThemeUtil.themeState }
    var followSystemNight by rememberPreferenceAsMutableState(
        key = booleanPreferencesKey("follow_system_night"),
        defaultValue = true
    )
    var darkTheme by rememberPreferenceAsMutableState(
        key = stringPreferencesKey(ThemeUtil.KEY_DARK_THEME),
        defaultValue = ThemeUtil.THEME_AMOLED_DARK
    )
    var uiThemeStyle by rememberPreferenceAsMutableState(
        key = stringPreferencesKey("ui_theme_style"),
        defaultValue = "miuix"
    )
    var motionSpeedProfile by rememberPreferenceAsMutableState(
        key = stringPreferencesKey("motion_speed_profile"),
        defaultValue = "elegant"
    )
    val currentIsNight = ThemeUtil.isNightMode()
    val oldTheme by rememberPreferenceAsState(
        key = stringPreferencesKey(ThemeUtil.KEY_OLD_THEME),
        defaultValue = ThemeUtil.THEME_CUSTOM
    )
    val lightPreviewTheme = if (currentIsNight) oldTheme else currentTheme
    val hapticFeedback = LocalHapticFeedback.current

    // 应用图标状态提升至页面顶层，避免 LazyColumn 滚动回收 item 时提前触发 PackageManager 别名切换
    var currentIconSpec by remember {
        mutableStateOf(
            LauncherIcons.resolveSpec(
                icon = context.appPreferences.appIcon,
                useThemed = context.appPreferences.useThemedIcon
            )
        )
    }
    var appliedIconSpec by remember { mutableStateOf(currentIconSpec) }
    val latestIconSpec by rememberUpdatedState(currentIconSpec)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val flushIfNeeded = {
            if (latestIconSpec != appliedIconSpec) {
                appliedIconSpec = latestIconSpec
                AppIconUtil.applySpec(latestIconSpec)
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                flushIfNeeded()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            flushIfNeeded()
        }
    }

    MyScaffold(
        backgroundColor = Color.Transparent,
        topBar = {
            SettingsTopBar(
                title = stringResource(id = R.string.title_settings_custom),
                onBack = { navigator.navigateUp() },
            )
        },
    ) { paddingValues ->
        val listState = rememberLazyListState()
        LaunchedEffect(anchor) {
            if (anchor.isNotBlank()) {
                val index = when (anchor) {
                "theme_style", "dark_style", "motion_speed" -> customSettingsItemKeys.indexOf("style_options")
                "theme_mode_label", "theme_mode" -> customSettingsItemKeys.indexOf("style_options")
                else -> customSettingsItemKeys.indexOf(anchor)
            }
                if (index >= 0) {
                    kotlinx.coroutines.delay(150)
                    listState.animateScrollToItem(index)
                }
            }
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = settingsListContentPadding(),
        ) {
            // 顶部外观预览示意（借鉴参考图2的留白与居中手机轮廓预览）
            item(key = "theme_preview") {
                AppearanceOverviewCard(
                    styleLabel = if (uiThemeStyle == "prism") "Prism UI" else "Miuix",
                    primary = ExtendedTheme.colors.primary,
                    darkTheme = darkTheme,
                )
            }

            // 紧凑下拉行组：界面风格 / 深色样式 / 动画速率（参考图1：右侧当前值 + 上下箭头 + 白底圆角勾选弹窗）
            item(key = "style_options") {
                AppearanceCard {
                    KernelDropdownRow(
                        icon = Icons.Rounded.Palette,
                        iconBackground = Color(0xFF3482FF),
                        title = stringResource(id = R.string.title_interface_style),
                        summary = "选择应用的界面风格",
                        currentValue = if (uiThemeStyle == "prism") "Prism UI" else "Miuix",
                        options = listOf("miuix" to "Miuix", "prism" to "Prism UI"),
                        selectedKey = uiThemeStyle,
                        onSelect = { key ->
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            uiThemeStyle = key
                        },
                    )
                    CardDivider()
                    KernelDropdownRow(
                        icon = Icons.Rounded.DarkMode,
                        iconBackground = Color(0xFF3482FF),
                        title = stringResource(id = R.string.title_dark_style),
                        summary = "深色模式下的背景色阶",
                        currentValue = darkStyleNames[darkTheme] ?: "",
                        options = DarkStyleOptions.map { it.id to (darkStyleNames[it.id] ?: it.id) },
                        selectedKey = darkTheme,
                        onSelect = { id ->
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            darkTheme = id
                            if (ThemeUtil.isNightMode()) {
                                ThemeUtil.switchTheme(id, recordOldTheme = false)
                            }
                        },
                    )
                    CardDivider()
                    KernelDropdownRow(
                        icon = Icons.Rounded.BrightnessAuto,
                        iconBackground = Color(0xFFFF7D00),
                        title = stringResource(id = R.string.title_motion_speed),
                        summary = "页面过渡与底栏动画节奏",
                        currentValue = if (motionSpeedProfile == "fast") "快速" else "优雅",
                        options = listOf("elegant" to "优雅", "fast" to "快速"),
                        selectedKey = motionSpeedProfile,
                        onSelect = { key ->
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            motionSpeedProfile = key
                        },
                    )
                    CardDivider()
                    KernelDropdownRow(
                        icon = Icons.Rounded.LightMode,
                        iconBackground = Color(0xFF3482FF),
                        title = stringResource(id = R.string.title_theme_mode),
                        summary = "切换浅色、深色或跟随系统",
                        currentValue = when {
                            followSystemNight -> stringResource(id = R.string.option_follow_system)
                            currentIsNight -> stringResource(id = R.string.title_theme_mode_dark)
                            else -> stringResource(id = R.string.title_theme_mode_light)
                        },
                        options = listOf(
                            "follow" to stringResource(id = R.string.option_follow_system),
                            "light" to stringResource(id = R.string.title_theme_mode_light),
                            "dark" to stringResource(id = R.string.title_theme_mode_dark),
                        ),
                        selectedKey = when {
                            followSystemNight -> "follow"
                            currentIsNight -> "dark"
                            else -> "light"
                        },
                        onSelect = { key ->
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            when (key) {
                                "follow" -> {
                                    followSystemNight = true
                                    (context as? Activity)?.let { activity ->
                                        if (App.isSystemNight && !ThemeUtil.isNightMode()) {
                                            ThemeUtil.switchToNightMode(activity, false)
                                        } else if (!App.isSystemNight && ThemeUtil.isNightMode()) {
                                            ThemeUtil.switchFromNightMode(activity, false)
                                        }
                                    }
                                }
                                "light" -> {
                                    followSystemNight = false
                                    if (ThemeUtil.isNightMode()) ThemeUtil.switchNightMode()
                                }
                                "dark" -> {
                                    followSystemNight = false
                                    if (!ThemeUtil.isNightMode()) ThemeUtil.switchNightMode()
                                }
                            }
                        },
                    )
                }
            }

            // 应用图标
            item(key = "app_icon_label") {
                SectionLabel(text = stringResource(id = R.string.settings_app_icon), icon = Icons.Rounded.Explore)
            }
            item(key = "app_icon") {
                AppearanceCard {
                    val selectIconMode: (Boolean) -> Unit = { dark ->
                        val newSpec = IconSpec(isDark = dark)
                        if (newSpec != currentIconSpec) {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            currentIconSpec = newSpec
                            context.appPreferences.appIcon = LauncherIcons.toComponent(newSpec)
                            context.appPreferences.useThemedIcon = false
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconModeOptionCard(
                                label = stringResource(id = R.string.title_theme_mode_light),
                                isDarkIcon = false,
                                selected = !currentIconSpec.isDark,
                                onClick = { selectIconMode(false) },
                                modifier = Modifier.weight(1f)
                            )
                            IconModeOptionCard(
                                label = stringResource(id = R.string.title_theme_mode_dark),
                                isDarkIcon = true,
                                selected = currentIconSpec.isDark,
                                onClick = { selectIconMode(true) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Text(
                            text = stringResource(id = R.string.tip_app_icon_summary),
                            fontSize = 12.sp,
                            color = ExtendedTheme.colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                    }
                }
            }

            // 界面背景
            item(key = "background_label") {
                SectionLabel(
                    text = stringResource(id = R.string.title_background_image_section),
                    icon = Icons.Rounded.PhotoSizeSelectActual
                )
            }
            item(key = "background") {
                BackgroundImageSetting()
            }

            // 「更多」入口统一放在外观设置最下方
            item(key = "more") {
                AppearanceCard {
                    SettingRow(
                        icon = Icons.Rounded.ViewAgenda,
                        iconBackground = Color(0xFF1DCD3A),
                        title = stringResource(id = R.string.title_theme_more),
                        summary = "主题色彩、选项卡动画、液态玻璃与更多开关",
                        onClick = {
                            navigator.navigate(MoreSettingsPageDestination())
                        },
                    )
                }
            }
        }
    }
}

/**
 * 顶部居中「动态」页预览：以真实 ExplorePage 为蓝本——顶栏头像/动态标题/搜索、三枚图标+文字 Tab（默认选中推荐并带下划线）、
 * 信息流小卡片与底部「首页 / 动态 / 消息 / 我」四项导航（动态高亮主题色）。颜色全部取自当前主题色板。
 */
@Composable
internal fun AppearanceOverviewCard(
    styleLabel: String,
    primary: Color,
    darkTheme: String = "custom",
) {
    val isPrism = LocalUiThemeStyle.current == UiThemeStyle.Prism
    val colors = ExtendedTheme.colors
    val cardShape = RoundedCornerShape(if (isPrism) 10.dp else 8.dp)
    val frameShape = RoundedCornerShape(if (isPrism) 22.dp else 26.dp)
    val screenShape = RoundedCornerShape(if (isPrism) 16.dp else 20.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .width(190.dp)
                    .height(276.dp)
                    .clip(frameShape)
                    .background(colors.card)
                    .border(1.dp, colors.divider, frameShape)
                    .padding(6.dp)
                    .clip(screenShape)
                    .background(colors.background),
            ) {
                // 顶栏：头像入口 + 「动态」标题 + 搜索图标
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .background(colors.topBar)
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(primary.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(10.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = stringResource(id = R.string.title_explore),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.text,
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(13.dp),
                    )
                }

                // 三枚「图标在上、文字在下」Tab，居中排列，选中「推荐」高亮并带下划线
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .background(colors.topBar),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val tabs = listOf(
                        Triple(Icons.Rounded.Favorite, stringResource(id = R.string.title_concern), false),
                        Triple(Icons.Rounded.AutoAwesome, stringResource(id = R.string.title_personalized), true),
                        Triple(Icons.Rounded.LocalFireDepartment, stringResource(id = R.string.title_hot), false),
                    )
                    tabs.forEachIndexed { idx, (icon, label, selected) ->
                        if (idx > 0) Spacer(modifier = Modifier.width(18.dp))
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(40.dp),
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) primary else colors.textSecondary,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = label,
                                fontSize = 8.sp,
                                lineHeight = 11.sp,
                                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                                color = if (selected) primary else colors.textSecondary,
                                maxLines = 1,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .width(22.dp)
                                    .height(2.dp)
                                    .clip(RoundedCornerShape(1.dp))
                                    .background(if (selected) primary else Color.Transparent),
                            )
                        }
                    }
                }

                // 信息流区域：两张简化动态小卡（含头像/昵称/正文条/配图块）
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 7.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    repeat(2) { cardIndex ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(cardShape)
                                .background(colors.card)
                                .padding(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(colors.textSecondary.copy(alpha = 0.35f)),
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Box(
                                    modifier = Modifier
                                        .width(if (cardIndex == 0) 44.dp else 34.dp)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(colors.text.copy(alpha = 0.65f)),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.86f)
                                    .height(3.5.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(colors.textSecondary.copy(alpha = 0.32f)),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.62f)
                                    .height(3.5.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(colors.textSecondary.copy(alpha = 0.24f)),
                            )
                            if (cardIndex == 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(26.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(primary.copy(alpha = if (colors.isNightMode) 0.26f else 0.14f)),
                                )
                            }
                        }
                    }
                }

                // 底部四项导航：动态选中高亮
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .background(colors.divider),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .background(colors.topBar),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val navItems = listOf(
                        Triple(Icons.Rounded.Home, stringResource(id = R.string.title_main), false),
                        Triple(Icons.Rounded.Explore, stringResource(id = R.string.title_explore), true),
                        Triple(Icons.Rounded.Notifications, stringResource(id = R.string.title_notifications), false),
                        Triple(Icons.Rounded.Person, stringResource(id = R.string.title_user), false),
                    )
                    navItems.forEach { (icon, label, selected) ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) primary else colors.textSecondary,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = label,
                                fontSize = 7.5.sp,
                                lineHeight = 10.sp,
                                color = if (selected) primary else colors.textSecondary,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = styleLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textSecondary,
            )
        }
    }
}

/**
 * 应用图标明暗模式选项卡片：浅色 / 暗色双模式直选，1:1 渲染原生 Adaptive Icon 矢量图层。
 */
@Composable
private fun IconModeOptionCard(
    label: String,
    isDarkIcon: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) ExtendedTheme.colors.primary else ExtendedTheme.colors.divider.copy(alpha = 0.45f),
        animationSpec = tween(durationMillis = MotionTokens.DurationFast),
        label = "iconModeBorder"
    )
    val stageBg = if (isDarkIcon) Color(0xFF0E1320) else Color(0xFFEEF3FB)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (selected) ExtendedTheme.colors.primary.copy(alpha = 0.08f)
                else Color.Transparent
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(stageBg),
            contentAlignment = Alignment.Center
        ) {
            FluxTieBrandIconCanvas(
                spec = IconSpec(isDark = isDarkIcon),
                isDark = isDarkIcon,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .size(64.dp)
                    .shadow(
                        elevation = if (isDarkIcon) 10.dp else 6.dp,
                        shape = RoundedCornerShape(16.dp),
                        ambientColor = Color.Black.copy(alpha = 0.25f),
                        spotColor = Color.Black.copy(alpha = 0.28f)
                    )
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(ExtendedTheme.colors.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = stringResource(id = R.string.desc_checked),
                        tint = ExtendedTheme.colors.onAccent,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) ExtendedTheme.colors.primary else ExtendedTheme.colors.text,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}
