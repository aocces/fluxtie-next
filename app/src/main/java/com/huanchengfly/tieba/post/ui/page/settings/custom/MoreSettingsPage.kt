package com.huanchengfly.tieba.post.ui.page.settings.custom

import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Slider
import androidx.compose.material.SliderDefaults
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoSizeSelectActual
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upcoming
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewCompact
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.rememberPreferenceAsMutableState
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.UiThemeStyle
import com.huanchengfly.tieba.post.ui.common.theme.compose.LocalUiThemeStyle
import com.huanchengfly.tieba.post.ui.page.settings.components.AppearanceCard
import com.huanchengfly.tieba.post.ui.page.settings.components.CardDivider
import com.huanchengfly.tieba.post.ui.page.settings.components.SettingRow
import androidx.compose.material.icons.rounded.BookmarkBorder
import com.huanchengfly.tieba.post.ui.page.settings.components.SectionLabel
import com.huanchengfly.tieba.post.ui.page.settings.components.SettingsTopBar
import com.huanchengfly.tieba.post.ui.page.settings.components.SwitchSettingRow
import com.huanchengfly.tieba.post.ui.page.settings.components.ThemeSegmentedControl
import com.huanchengfly.tieba.post.ui.page.settings.components.settingsListContentPadding
import com.huanchengfly.tieba.post.ui.page.settings.custom.components.FlClashThemeColorSection
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.utils.ThemeUtil
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.delay

private val moreSettingsKeys = listOf(
    "live_preview",
    "theme_color_label", "theme_color",
    "tab_anim_label", "tab_anim",
    "liquid_glass_label", "liquid_glass",
    "text_scale_label", "text_scale",
    "card_style_label", "card_style",
    "general_label", "general_card",
)

/**
 * 外观设置 →「更多」单页菜单：
 * 与外观设置一致的「动态」页实时预览 + FlClash 纯色色板与三模式取色 + 选项卡动画、液态玻璃、
 * 文本缩放、通用开关；全页无 HCT 预计算、无重型动态预览，进入即渲染。
 */
@Destination
@Composable
fun MoreSettingsPage(
    navigator: DestinationsNavigator,
    anchor: String = "",
) {
    var seedColorPref by rememberPreferenceAsMutableState(
        key = stringPreferencesKey("custom_primary_color"),
        defaultValue = "#FF3482FF",
    )
    var useSeedTheme by rememberPreferenceAsMutableState(
        key = booleanPreferencesKey("use_seed_theme"),
        defaultValue = false,
    )
    var useDynamicColorTheme by rememberPreferenceAsMutableState(
        key = booleanPreferencesKey("useDynamicColorTheme"),
        defaultValue = false,
    )
    var customColorsRaw by rememberPreferenceAsMutableState(
        key = stringPreferencesKey(KEY_CUSTOM_SEED_COLORS),
        defaultValue = "",
    )
    val swatchHexes = remember(customColorsRaw) {
        if (customColorsRaw.isBlank()) SeedPresets.map { it.hex }
        else parseCustomSeedColors(customColorsRaw)
    }

    MyScaffold(
        backgroundColor = Color.Transparent,
        topBar = {
            SettingsTopBar(
                title = stringResource(id = R.string.title_theme_more),
                onBack = { navigator.navigateUp() },
            )
        },
    ) { paddingValues ->
        val listState = rememberLazyListState()
        LaunchedEffect(anchor) {
            val index = moreSettingsKeys.indexOf(if (anchor == "general") "general_card" else anchor)
            if (index >= 0) {
                delay(120)
                listState.animateScrollToItem(index)
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = settingsListContentPadding(),
        ) {
            item(key = "live_preview") {
                AppearanceOverviewCard(
                    styleLabel = if (LocalUiThemeStyle.current == UiThemeStyle.Prism) "Prism UI" else "Miuix",
                    primary = ExtendedTheme.colors.primary,
                )
            }

            item(key = "theme_color_label") {
                SectionLabel(text = stringResource(id = R.string.title_theme_color), icon = Icons.Rounded.Palette)
            }
            item(key = "theme_color") {
                FlClashThemeColorSection(
                    selectedSeedHex = seedColorPref,
                    dynamicSelected = useDynamicColorTheme && !useSeedTheme,
                    swatchHexes = swatchHexes,
                    onSelectFollowSystem = {
                        useSeedTheme = false
                        useDynamicColorTheme = true
                        ThemeUtil.setUseDynamicTheme(true)
                    },
                    onSelectColor = { hex ->
                        seedColorPref = hex
                        useSeedTheme = true
                        useDynamicColorTheme = false
                        ThemeUtil.setUseDynamicTheme(false)
                    },
                    onEditConfirm = { originalHex, color ->
                        val hex = String.format("0x%08X", color.toArgb())
                        val updated = swatchHexes.toMutableList()
                        if (originalHex != null) {
                            val idx = updated.indexOf(originalHex)
                            if (idx >= 0) {
                                if (!updated.contains(hex)) updated[idx] = hex
                            } else if (!updated.contains(hex)) {
                                updated.add(hex)
                            }
                        } else if (!updated.contains(hex)) {
                            updated.add(hex)
                        }
                        customColorsRaw = serializeCustomSeedColors(updated.takeLast(MAX_CUSTOM_SEED_COLORS))
                        seedColorPref = hex
                        useSeedTheme = true
                        useDynamicColorTheme = false
                        ThemeUtil.setUseDynamicTheme(false)
                    },
                    onDeleteColor = { hex ->
                        val updated = swatchHexes.filter { it != hex }
                        customColorsRaw = serializeCustomSeedColors(updated)
                    },
                )
            }

            // 2. 选项卡动画（滑动 / 淡入）
            item(key = "tab_anim_label") {
                SectionLabel(text = stringResource(id = R.string.title_tab_animation), icon = Icons.Rounded.SwapHoriz)
            }
            item(key = "tab_anim") {
                var mode by rememberPreferenceAsMutableState(
                    key = stringPreferencesKey("tab_animation"),
                    defaultValue = "slide",
                )
                AppearanceCard {
                    FlClashChoiceRow(
                        label = stringResource(id = R.string.option_slide),
                        selected = mode == "slide",
                        onClick = { mode = "slide" },
                        thumb = { TabAnimThumb(isSlide = true) },
                    )
                    CardDivider(startInset = 74.dp)
                    FlClashChoiceRow(
                        label = stringResource(id = R.string.option_fade),
                        selected = mode == "fade",
                        onClick = { mode = "fade" },
                        thumb = { TabAnimThumb(isSlide = false) },
                    )
                }
            }

            // 3. 液态玻璃（无 / 标准 / 极致）
            item(key = "liquid_glass_label") {
                SectionLabel(text = stringResource(id = R.string.title_liquid_glass), icon = Icons.Rounded.WaterDrop)
            }
            item(key = "liquid_glass") {
                var glass by rememberPreferenceAsMutableState(
                    key = stringPreferencesKey("liquid_glass_mode"),
                    defaultValue = "standard",
                )
                AppearanceCard {
                    FlClashChoiceRow(
                        label = stringResource(id = R.string.option_none),
                        selected = glass == "none",
                        onClick = { glass = "none" },
                        thumb = { GlassThumb(tier = 0) },
                    )
                    CardDivider(startInset = 74.dp)
                    FlClashChoiceRow(
                        label = stringResource(id = R.string.option_standard),
                        selected = glass == "standard",
                        onClick = { glass = "standard" },
                        thumb = { GlassThumb(tier = 1) },
                    )
                    CardDivider(startInset = 74.dp)
                    FlClashChoiceRow(
                        label = stringResource(id = R.string.option_ultra),
                        selected = glass == "ultra",
                        onClick = { glass = "ultra" },
                        thumb = { GlassThumb(tier = 2) },
                    )
                }
            }

            // 4. 文本缩放（跟随系统 / 自定义百分比滑块）
            item(key = "text_scale_label") {
                SectionLabel(text = stringResource(id = R.string.title_text_scale), icon = Icons.Rounded.TextFields)
            }
            item(key = "text_scale") {
                var followSystem by rememberPreferenceAsMutableState(
                    key = booleanPreferencesKey("text_scale_follow_system"),
                    defaultValue = true,
                )
                var customScale by rememberPreferenceAsMutableState(
                    key = floatPreferencesKey("fontScale"),
                    defaultValue = 1.0f,
                )
                val context = androidx.compose.ui.platform.LocalContext.current
                val systemScale = Settings.System.getFloat(context.contentResolver, Settings.System.FONT_SCALE, 1.0f)
                val shownScale = (if (followSystem) systemScale else customScale).coerceIn(0.8f, 1.3f)
                val percent = (shownScale * 100f).toInt()
                val density = LocalDensity.current

                Column(modifier = Modifier.fillMaxWidth()) {
                    ThemeSegmentedControl(
                        options = listOf("follow" to stringResource(id = R.string.option_follow_system), "custom" to stringResource(id = R.string.option_custom)),
                        selectedKey = if (followSystem) "follow" else "custom",
                        onSelect = { key -> followSystem = key == "follow" },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    AppearanceCard {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                CompositionLocalProvider(
                                    LocalDensity provides Density(density.density, shownScale)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Aa",
                                            fontSize = 26.sp,
                                            lineHeight = 30.sp,
                                            color = ExtendedTheme.colors.text,
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "应用内的文字将以这个大小显示",
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp,
                                            color = ExtendedTheme.colors.textSecondary,
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(ExtendedTheme.colors.chip)
                                        .padding(horizontal = 11.dp, vertical = 4.dp),
                                ) {
                                    CompositionLocalProvider(
                                        LocalDensity provides Density(density.density, 1f)
                                    ) {
                                        Text(
                                            text = "$percent%",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = ExtendedTheme.colors.textSecondary,
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            CompositionLocalProvider(
                                LocalDensity provides Density(density.density, 1f)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("A", fontSize = 13.sp, color = ExtendedTheme.colors.textSecondary)
                                    Slider(
                                        value = shownScale,
                                        onValueChange = { v ->
                                            customScale = ((v * 20f).toInt()) / 20f
                                        },
                                        valueRange = 0.8f..1.3f,
                                        steps = 9,
                                        enabled = !followSystem,
                                        colors = SliderDefaults.colors(
                                            thumbColor = ExtendedTheme.colors.primary,
                                            activeTrackColor = ExtendedTheme.colors.primary,
                                            inactiveTrackColor = ExtendedTheme.colors.chip,
                                            disabledThumbColor = ExtendedTheme.colors.textDisabled,
                                            disabledActiveTrackColor = ExtendedTheme.colors.chip,
                                            disabledInactiveTrackColor = ExtendedTheme.colors.chip,
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 10.dp)
                                            .alpha(if (followSystem) 0.55f else 1f),
                                    )
                                    Text("A", fontSize = 22.sp, color = ExtendedTheme.colors.textSecondary)
                                }
                            }
                        }
                    }
                }
            }

            // 5. 帖子卡片样式（经典卡片 / 类X风格卡片）
            item(key = "card_style_label") {
                SectionLabel(text = stringResource(id = R.string.title_feed_card_style), icon = Icons.Rounded.ViewAgenda)
            }
            item(key = "card_style") {
                var cardStyle by rememberPreferenceAsMutableState(
                    key = stringPreferencesKey("feed_card_layout_style"),
                    defaultValue = "classic",
                )
                AppearanceCard {
                    FlClashChoiceRow(
                        label = "经典卡片",
                        selected = cardStyle != "x",
                        onClick = { cardStyle = "classic" },
                        thumb = { CardStyleThumb(isTimelineX = false) },
                    )
                    CardDivider(startInset = 74.dp)
                    FlClashChoiceRow(
                        label = "类X风格卡片",
                        selected = cardStyle == "x",
                        onClick = { cardStyle = "x" },
                        thumb = { CardStyleThumb(isTimelineX = true) },
                    )
                }
            }

            // 6. 通用显示开关（Miuix 下配彩色方块图标，与设置主页一致；Prism 下自动用 22dp 线性图标）
            item(key = "general_label") {
                SectionLabel(text = "通用", icon = Icons.Rounded.Tune)
            }
            item(key = "general_card") {
                AppearanceCard {
                    SwitchSettingRow(
                        icon = Icons.Rounded.PhotoSizeSelectActual,
                        iconBackground = Color(0xFF3482FF),
                        title = stringResource(id = R.string.title_settings_status_bar_darker),
                        summary = stringResource(id = R.string.summary_settings_status_bar_darker),
                        key = "status_bar_darker",
                        defaultValue = true,
                    )
                    CardDivider()
                    SwitchSettingRow(
                        icon = Icons.Rounded.FormatColorFill,
                        iconBackground = Color(0xFFFF7D00),
                        title = stringResource(id = R.string.tip_toolbar_primary_color),
                        summary = stringResource(id = R.string.tip_toolbar_primary_color_summary),
                        key = "toolbarPrimaryColor",
                        defaultValue = false,
                    )
                    CardDivider()
                    SwitchSettingRow(
                        icon = Icons.Rounded.ViewAgenda,
                        iconBackground = Color(0xFF00A8E8),
                        title = stringResource(id = R.string.settings_forum_single),
                        key = "listSingle",
                        defaultValue = false,
                    )
                    CardDivider()
                    SwitchSettingRow(
                        icon = Icons.Rounded.Explore,
                        iconBackground = Color(0xFF1DCD3A),
                        title = stringResource(id = R.string.title_hide_explore),
                        key = "hideExplore",
                        defaultValue = false,
                    )
                    CardDivider()
                    SwitchSettingRow(
                        icon = Icons.Rounded.Dock,
                        iconBackground = Color(0xFFFFBB0F),
                        title = stringResource(id = R.string.title_floating_bottom_nav),
                        summary = stringResource(id = R.string.summary_floating_bottom_nav),
                        key = "floatingBottomNav",
                        defaultValue = true,
                    )
                    CardDivider()
                    SwitchSettingRow(
                        icon = Icons.Rounded.Upcoming,
                        iconBackground = Color(0xFFFF7D00),
                        title = stringResource(id = R.string.title_lift_up_bottom_bar),
                        summary = stringResource(id = R.string.summary_lift_up_bottom_bar),
                        key = "liftUpBottomBar",
                        defaultValue = true,
                    )
                    CardDivider()
                    SwitchSettingRow(
                        icon = Icons.Rounded.ViewCompact,
                        iconBackground = Color(0xFF00BFA5),
                        title = stringResource(id = R.string.title_compact_feed_card),
                        summary = stringResource(id = R.string.tip_compact_feed_card_summary),
                        key = "compact_feed_card",
                        defaultValue = false,
                    )
                    CardDivider()
                    SwitchSettingRow(
                        icon = Icons.AutoMirrored.Rounded.Reply,
                        iconBackground = Color(0xFF3482FF),
                        title = stringResource(id = R.string.title_predictive_back),
                        summary = stringResource(id = R.string.summary_predictive_back),
                        key = "predictive_back",
                        defaultValue = false,
                        enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
                    )
                }
            }
        }
    }
}

@Composable
private fun FlClashChoiceRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    thumb: @Composable () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
    ) {
        thumb()
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            fontSize = 17.sp,
            lineHeight = 22.sp,
            color = ExtendedTheme.colors.text,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = ExtendedTheme.colors.primary,
                modifier = Modifier.size(25.dp),
            )
        }
    }
}

/** 选项卡动画缩略图：滑动显示横向错位偏移的两个卡片，淡入显示前后叠化透明度。 */
@Composable
private fun TabAnimThumb(isSlide: Boolean) {
    val primary = ExtendedTheme.colors.primary
    val card = ExtendedTheme.colors.card
    val block = ExtendedTheme.colors.floorCard
    val outline = ExtendedTheme.colors.divider
    Box(
        modifier = Modifier
            .size(width = 44.dp, height = 34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(block),
    ) {
        if (isSlide) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 2.dp, top = 4.dp, bottom = 4.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(card.copy(alpha = 0.7f))
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 12.dp, end = 3.dp, top = 4.dp, bottom = 4.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(card)
                    .border(0.6.dp, outline, RoundedCornerShape(5.dp))
            ) {
                Box(
                    modifier = Modifier
                        .padding(start = 4.dp, top = 6.dp)
                        .size(width = 14.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(primary)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(card.copy(alpha = 0.45f))
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(card.copy(alpha = 0.82f))
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 5.dp)
                        .size(width = 16.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(primary)
                )
            }
        }
        // mini bottom bar strip
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(7.dp)
                .background(card),
        ) {
            Box(
                modifier = Modifier
                    .padding(start = if (isSlide) 27.dp else 10.dp)
                    .size(width = 6.dp, height = 2.dp)
                    .clip(CircleShape)
                    .background(primary)
                    .align(Alignment.CenterStart),
            )
        }
    }
}

/** 液态玻璃三档缩略图：无（实色胶囊）/ 标准（半透毛玻璃）/ 极致（高透 + 顶部高光边）。 */
@Composable
private fun GlassThumb(tier: Int) {
    val primary = ExtendedTheme.colors.primary
    val card = ExtendedTheme.colors.card
    val block = ExtendedTheme.colors.floorCard
    Box(
        modifier = Modifier
            .size(width = 44.dp, height = 34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(block),
    ) {
        // 背景内容条（模拟滚动文字穿过玻璃下方）
        repeat(3) { i ->
            Box(
                modifier = Modifier
                    .padding(start = 5.dp, top = 4.dp + (i * 6).dp)
                    .size(width = if (i % 2 == 0) 26.dp else 20.dp, height = 3.dp)
                    .clip(CircleShape)
                    .background(ExtendedTheme.colors.textSecondary.copy(alpha = 0.28f)),
            )
        }
        val shellColor = when (tier) {
            0 -> card
            1 -> card.copy(alpha = 0.76f)
            else -> card.copy(alpha = 0.58f)
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 3.dp, vertical = 3.dp)
                .fillMaxWidth()
                .height(13.dp)
                .clip(CircleShape)
                .background(shellColor)
                .then(
                    if (tier == 2) Modifier.border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.9f), primary.copy(alpha = 0.2f))),
                        shape = CircleShape,
                    ) else Modifier
                ),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 5.dp)
                    .size(width = 10.dp, height = 6.dp)
                    .clip(CircleShape)
                    .background(primary.copy(alpha = if (tier == 0) 1f else 0.85f)),
            )
        }
    }
}



/** 卡片样式缩略示意：经典为通栏卡片 + 顶部作者栏；X 为左方头像 + 右缩进内容条与大图。 */
@Composable
private fun CardStyleThumb(isTimelineX: Boolean) {
    val primary = ExtendedTheme.colors.primary
    val card = ExtendedTheme.colors.card
    val block = ExtendedTheme.colors.floorCard
    val outline = ExtendedTheme.colors.divider
    Box(
        modifier = Modifier
            .size(width = 44.dp, height = 34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(block),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (isTimelineX) 3.dp else 5.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(card)
                .border(0.5.dp, outline, RoundedCornerShape(4.dp))
                .padding(4.dp),
        ) {
            if (isTimelineX) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(primary.copy(alpha = 0.75f)),
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Box(modifier = Modifier.fillMaxWidth(0.75f).height(3.dp).clip(CircleShape).background(primary.copy(alpha = 0.55f)))
                    Box(modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(2.dp)).background(block))
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(primary.copy(alpha = 0.55f)),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(modifier = Modifier.fillMaxWidth().height(3.dp).clip(CircleShape).background(block))
                Spacer(modifier = Modifier.height(3.dp))
                Box(modifier = Modifier.fillMaxWidth(0.7f).height(3.dp).clip(CircleShape).background(block))
            }
        }
    }
}
