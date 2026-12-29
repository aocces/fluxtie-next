package com.huanchengfly.tieba.post.ui.page.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.huanchengfly.tieba.post.ui.common.anim.LocalMotionSpeedProfile
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.LocalUiThemeStyle
import com.huanchengfly.tieba.post.ui.common.theme.compose.UiThemeStyle
import top.yukonga.miuix.kmp.basic.DropdownArrowEndAction
import top.yukonga.miuix.kmp.basic.DropdownDefaults
import top.yukonga.miuix.kmp.basic.DropdownImpl
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.ListPopupColumn
import top.yukonga.miuix.kmp.basic.PopupPositionProvider as MiuixPopupAlign
import top.yukonga.miuix.kmp.window.WindowListPopup

/**
 * 学习 kerneluikit 后重写的外观设置下拉选单行（双设计规范各自走原生组件）：
 * - Miuix：右侧当前值 + MiUIX 原生 DropdownArrowEndAction 上下箭头；点击弹出 WindowListPopup
 *   （窗口级压暗遮罩、原生开合过渡）+ ListPopupColumn + DropdownImpl（蓝字右侧蓝勾、首末行 20dp 内边距）。
 * - Prism / Material（参考 kernelui SegmentedDropdownItem）：右侧仅主题色当前值文字、无箭头图标；
 *   点击弹出 Material3 DropdownMenuPopup + DropdownMenuGroup（分段 itemShape、选中浅色底 + 左侧对勾）。
 */
@Composable
internal fun KernelDropdownRow(
    icon: ImageVector,
    iconBackground: Color? = null,
    title: String,
    summary: String?,
    currentValue: String,
    options: List<Pair<String, String>>,
    selectedKey: String,
    onSelect: (String) -> Unit,
) {
    val isPrism = LocalUiThemeStyle.current == UiThemeStyle.Prism
    if (isPrism) {
        PrismStyleDropdownRow(
            icon = icon,
            iconBackground = iconBackground,
            title = title,
            summary = summary,
            currentValue = currentValue,
            options = options,
            selectedKey = selectedKey,
            onSelect = onSelect,
        )
    } else {
        MiuixKernelDropdownRow(
            icon = icon,
            iconBackground = iconBackground,
            title = title,
            summary = summary,
            currentValue = currentValue,
            options = options,
            selectedKey = selectedKey,
            onSelect = onSelect,
        )
    }
}

@Composable
private fun MiuixKernelDropdownRow(
    icon: ImageVector,
    iconBackground: Color?,
    title: String,
    summary: String?,
    currentValue: String,
    options: List<Pair<String, String>>,
    selectedKey: String,
    onSelect: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (expanded) ExtendedTheme.colors.primary.copy(alpha = 0.08f) else Color.Transparent)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = androidx.compose.foundation.LocalIndication.current,
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                expanded = !expanded
            }
            .padding(start = 16.dp, end = 16.dp, top = 13.dp, bottom = 13.dp),
    ) {
        SettingRowLeadingIcon(icon = icon, iconBackground = iconBackground)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 17.sp,
                lineHeight = 23.sp,
                fontWeight = FontWeight.Medium,
                color = ExtendedTheme.colors.text,
            )
            if (summary != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = summary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = ExtendedTheme.colors.textSecondary,
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))

        // 锚定在右侧「当前值 + 箭头」容器上：MiUIX 默认 DropdownPositionProvider + Align.End 右缘对齐
        Box(modifier = Modifier.wrapContentSize(Alignment.TopStart)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = currentValue,
                    fontSize = 15.sp,
                    color = ExtendedTheme.colors.textSecondary,
                    maxLines = 1,
                    textAlign = TextAlign.End,
                    modifier = Modifier.padding(end = 8.dp),
                )
                DropdownArrowEndAction(
                    actionColor = ExtendedTheme.colors.textSecondary,
                )
            }
            WindowListPopup(
                show = expanded,
                alignment = MiuixPopupAlign.Align.End,
                enableWindowDim = true,
                onDismissRequest = { expanded = false },
                onDismissFinished = {},
                content = {
                    ListPopupColumn {
                        options.forEachIndexed { index, (key, label) ->
                            val selected = key == selectedKey
                            DropdownImpl(
                                item = DropdownItem(text = label, selected = selected),
                                optionSize = options.size,
                                isSelected = selected,
                                index = index,
                                dropdownColors = DropdownDefaults.dropdownColors(),
                                enabled = true,
                                isFirst = index == 0,
                                isLast = index == options.lastIndex,
                                onSelectedIndexChange = {
                                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                    onSelect(key)
                                    expanded = false
                                },
                            )
                        }
                    }
                },
            )
        }
    }
}

@Composable
private fun PrismStyleDropdownRow(
    icon: ImageVector,
    iconBackground: Color?,
    title: String,
    summary: String?,
    currentValue: String,
    options: List<Pair<String, String>>,
    selectedKey: String,
    onSelect: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = androidx.compose.foundation.LocalIndication.current,
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                expanded = true
            }
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
    ) {
        SettingRowLeadingIcon(icon = icon, iconBackground = iconBackground)
        Spacer(modifier = Modifier.width(14.dp))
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
                    color = ExtendedTheme.colors.textSecondary,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))

        // kernelui SegmentedDropdownItem：右侧只有主题色当前值文字，无箭头
        Box(modifier = Modifier.wrapContentSize(Alignment.TopStart)) {
            Text(
                text = currentValue,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = 16.sp,
                color = ExtendedTheme.colors.primary,
            )

            val transitionState = remember { MutableTransitionState(false) }
            transitionState.targetState = expanded
            val motionProfile = LocalMotionSpeedProfile.current
            val cardColor = ExtendedTheme.colors.card
            val segmentBg = ExtendedTheme.colors.background
            val selectedBg = ExtendedTheme.colors.primary.copy(
                alpha = if (ExtendedTheme.colors.isNightMode) 0.26f else 0.14f
            )

            if (transitionState.currentState || transitionState.targetState) {
                Popup(
                    popupPositionProvider = PrismSegmentedPositionProvider,
                    onDismissRequest = { expanded = false },
                    properties = PopupProperties(focusable = true),
                ) {
                    androidx.compose.animation.AnimatedVisibility(
                        visibleState = transitionState,
                        enter = fadeIn(tween(motionProfile.dropdownEnterDuration, easing = LinearOutSlowInEasing)) +
                            scaleIn(
                                tween(motionProfile.dropdownEnterDuration, easing = FastOutSlowInEasing),
                                initialScale = 0.9f,
                                transformOrigin = TransformOrigin(1f, 0f),
                            ),
                        exit = fadeOut(tween(motionProfile.dropdownExitDuration, easing = FastOutLinearInEasing)) +
                            scaleOut(
                                tween(motionProfile.dropdownExitDuration, easing = FastOutSlowInEasing),
                                targetScale = 0.92f,
                                transformOrigin = TransformOrigin(1f, 0f),
                            ),
                    ) {
                        androidx.compose.material.Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = cardColor,
                            elevation = 10.dp,
                            modifier = Modifier.widthIn(min = 140.dp, max = 236.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(4.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                options.forEachIndexed { index, (key, label) ->
                                    val isSelected = key == selectedKey
                                    val shape = when {
                                        options.size == 1 -> RoundedCornerShape(18.dp)
                                        index == 0 -> RoundedCornerShape(
                                            topStart = 18.dp, topEnd = 18.dp,
                                            bottomStart = 6.dp, bottomEnd = 6.dp,
                                        )
                                        index == options.lastIndex -> RoundedCornerShape(
                                            topStart = 6.dp, topEnd = 6.dp,
                                            bottomStart = 18.dp, bottomEnd = 18.dp,
                                        )
                                        else -> RoundedCornerShape(6.dp)
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(shape)
                                            .background(if (isSelected) selectedBg else segmentBg)
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                            ) {
                                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                                onSelect(key)
                                                expanded = false
                                            }
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                    ) {
                                        Box(modifier = Modifier.width(22.dp), contentAlignment = Alignment.Center) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = ExtendedTheme.colors.text,
                                                    modifier = Modifier.size(19.dp),
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = label,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = ExtendedTheme.colors.text,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private val PrismSegmentedPositionProvider = object : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val marginPx = (16f * windowSize.width / 393f).toInt().coerceAtLeast(24)
        val x = (anchorBounds.right - popupContentSize.width).coerceIn(
            marginPx,
            (windowSize.width - marginPx - popupContentSize.width).coerceAtLeast(marginPx),
        )
        val gap = 8
        val belowSpace = windowSize.height - anchorBounds.bottom
        val y = if (belowSpace >= popupContentSize.height + gap + marginPx) {
            anchorBounds.bottom + gap
        } else {
            (anchorBounds.top - popupContentSize.height - gap).coerceAtLeast(marginPx)
        }
        return IntOffset(x, y)
    }
}
