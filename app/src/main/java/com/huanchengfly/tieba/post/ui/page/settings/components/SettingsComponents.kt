package com.huanchengfly.tieba.post.ui.page.settings.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.rememberPreferenceAsMutableState
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.LocalUiThemeStyle
import com.huanchengfly.tieba.post.ui.common.theme.compose.UiThemeStyle
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.Switch
import com.huanchengfly.tieba.post.ui.widgets.compose.TitleCentredToolbar

/**
 * 设置页统一组件（双设计语言自适应）：
 * - Miuix：沿用 HyperOS 设置规范（28dp 彩色方块图标、无图标灰色分组小字、12dp 卡片边距 / 20dp 圆角）；
 * - Prism：严格按 prism_ui / FlClash 原规范（22dp 线性图标 onSurfaceVariant、InfoHeader 图标分组头、
 *   16dp 外边距 / 26dp listGroup 圆角、52×32 白圆点开关、44dp 圆形返回钮 + 左置标题、蓝色/主色对勾与胶囊分段控件）。
 */

@Composable
internal fun SectionLabel(text: String, icon: ImageVector? = null) {
    val isPrism = LocalUiThemeStyle.current == UiThemeStyle.Prism
    if (isPrism) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(start = 20.dp, end = 16.dp, top = 24.dp, bottom = 10.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ExtendedTheme.colors.textSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = text,
                fontSize = 15.sp,
                lineHeight = 21.sp,
                fontWeight = FontWeight.SemiBold,
                color = ExtendedTheme.colors.textSecondary
            )
        }
    } else {
        Text(
            text = text,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
            color = if (ExtendedTheme.colors.isNightMode) ExtendedTheme.colors.textSecondary else Color(0xFF9E9E9E),
            modifier = Modifier.padding(start = 28.dp, end = 16.dp, top = 18.dp, bottom = 6.dp)
        )
    }
}

@Composable
internal fun AppearanceCard(
    content: @Composable ColumnScope.() -> Unit,
) {
    val isPrism = LocalUiThemeStyle.current == UiThemeStyle.Prism
    val hPad = if (isPrism) 16.dp else 12.dp
    val vPad = if (isPrism) 4.dp else 5.dp
    val corner = if (isPrism) 26.dp else 20.dp
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = hPad, vertical = vPad)
            .clip(RoundedCornerShape(corner))
            .background(color = ExtendedTheme.colors.card),
        content = content
    )
}

@Composable
internal fun CardDivider(startInset: Dp? = null) {
    val isPrism = LocalUiThemeStyle.current == UiThemeStyle.Prism
    val defaultInset = startInset ?: if (isPrism) 52.dp else 60.dp
    Divider(
        thickness = if (isPrism) 0.6.dp else 0.5.dp,
        color = ExtendedTheme.colors.divider.copy(alpha = if (isPrism) 0.75f else if (ExtendedTheme.colors.isNightMode) 0.4f else 0.5f),
        modifier = Modifier.padding(start = defaultInset, end = 16.dp)
    )
}

@Composable
internal fun SettingRowLeadingIcon(
    icon: ImageVector,
    iconBackground: Color? = null,
) {
    val isPrism = LocalUiThemeStyle.current == UiThemeStyle.Prism
    if (!isPrism && iconBackground != null) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(iconBackground),
            contentAlignment = Alignment.Center,
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
    } else {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ExtendedTheme.colors.textSecondary,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
internal fun SettingRow(
    icon: ImageVector? = null,
    title: String,
    summary: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    iconBackground: Color? = null,
    showArrow: Boolean = true,
    leadingContent: (@Composable () -> Unit)? = null,
) {
    val isPrism = LocalUiThemeStyle.current == UiThemeStyle.Prism

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = if (isPrism) 52.dp else 56.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled && onClick != null,
                onClick = { onClick?.invoke() }
            )
            .padding(start = 16.dp, end = 16.dp, top = if (isPrism) 11.dp else 12.dp, bottom = if (isPrism) 11.dp else 12.dp)
    ) {
        if (leadingContent != null) {
            leadingContent()
            Spacer(modifier = Modifier.width(if (isPrism) 14.dp else 16.dp))
        } else if (icon != null) {
            SettingRowLeadingIcon(icon = icon, iconBackground = iconBackground)
            val iconGap = if (isPrism) 14.dp else if (iconBackground != null) 16.dp else 16.dp
            Spacer(modifier = Modifier.width(iconGap))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 17.sp,
                lineHeight = 23.sp,
                fontWeight = FontWeight.Medium,
                color = ExtendedTheme.colors.text,
            )
            if (summary != null) {
                Text(
                    text = summary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.Normal,
                    color = ExtendedTheme.colors.textSecondary,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        if (trailing != null) {
            trailing()
        } else if (showArrow && onClick != null) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = if (isPrism) ExtendedTheme.colors.textSecondary else if (ExtendedTheme.colors.isNightMode) Color(0xFF666666) else Color(0xFFB2B2B2),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
internal fun SwitchSettingRow(
    icon: ImageVector,
    title: String,
    summary: String? = null,
    summaryOn: String? = null,
    summaryOff: String? = null,
    key: String,
    defaultValue: Boolean,
    enabled: Boolean = true,
    summaryProvider: ((Boolean) -> String)? = null,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    iconBackground: Color? = null,
) {
    var checked by rememberPreferenceAsMutableState(
        key = booleanPreferencesKey(key),
        defaultValue = defaultValue
    )
    SettingRow(
        icon = icon,
        title = title,
        summary = summaryProvider?.invoke(checked)
            ?: if (checked) summaryOn ?: summary else summaryOff ?: summary,
        enabled = enabled,
        onClick = {
            checked = !checked
            onCheckedChange?.invoke(checked)
        },
        trailing = {
            Switch(checked = checked, onCheckedChange = null, enabled = enabled)
        },
        iconBackground = iconBackground,
    )
}

/** 双主题设置页顶栏：Miuix 居中标题栏；Prism 为 FlClash 的 44dp 圆底返回钮 + 左置粗体标题。 */
@Composable
internal fun SettingsTopBar(
    title: String,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
) {
    if (LocalUiThemeStyle.current != UiThemeStyle.Prism) {
        TitleCentredToolbar(
            title = {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.h6
                )
            },
            navigationIcon = {
                BackNavigationIcon(onBackPressed = onBack)
            },
            actions = actions,
        )
    } else {
        Surface(color = ExtendedTheme.colors.topBar, elevation = 0.dp) {
            Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(66.dp),
                ) {
                    Spacer(modifier = Modifier.width(16.dp))
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(ExtendedTheme.colors.card)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onBack,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = ImageVector.vectorResource(id = R.drawable.ic_round_arrow_back),
                            contentDescription = stringResource(id = R.string.button_back),
                            tint = ExtendedTheme.colors.text,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = title,
                        fontSize = 20.sp,
                        lineHeight = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = ExtendedTheme.colors.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Row(content = actions)
                    Spacer(modifier = Modifier.width(12.dp))
                }
            }
        }
    }
}

/**
 * prism_ui SegmentedControl 风格的分段选择器（FlClash 文本缩放「跟随系统 / 自定义」同款视觉）：
 * 44dp 圆角胶囊轨道（卡片色底）+ 主色实心滑动拇指胶囊，选中文字为 onPrimary 白字。
 * 同时供 Prism 主题的风格/速率选择与三套主题的文本缩放选择使用。
 */
@Composable
internal fun ThemeSegmentedControl(
    options: List<Pair<String, String>>,
    selectedKey: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (options.isEmpty()) return
    val density = LocalDensity.current
    val count = options.size
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(CircleShape)
            .background(ExtendedTheme.colors.card),
    ) {
        val slotWidth = (maxWidth - 8.dp) / count
        val slotWidthPx = with(density) { slotWidth.toPx() }
        val index = options.indexOfFirst { it.first == selectedKey }.coerceAtLeast(0)
        val animIndex = remember { Animatable(index.toFloat()) }
        LaunchedEffect(index) {
            animIndex.animateTo(
                index.toFloat(),
                spring(dampingRatio = 0.88f, stiffness = 440f, visibilityThreshold = 0.01f),
            )
        }
        Box(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(slotWidth)
                    .graphicsLayer { translationX = animIndex.value * slotWidthPx }
                    .clip(CircleShape)
                    .background(ExtendedTheme.colors.primary),
            )
        }
        Row(modifier = Modifier.fillMaxSize()) {
            options.forEach { (key, label) ->
                val selected = key == selectedKey
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelect(key) },
                ) {
                    Text(
                        text = label,
                        fontSize = 15.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) ExtendedTheme.colors.onPrimary else ExtendedTheme.colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
