package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Badge
import androidx.compose.material.BadgedBox
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.LocalContentColor
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.common.anim.LocalMotionSpeedProfile
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedColors
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.LiquidGlassMode
import com.huanchengfly.tieba.post.ui.common.theme.compose.LocalLiquidGlassMode
import com.huanchengfly.tieba.post.ui.page.main.NavigationItem
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.blur
import top.yukonga.miuix.kmp.blur.drawBackdrop
import top.yukonga.miuix.kmp.blur.isRuntimeShaderSupported

internal val DockShellHeight = 64.dp

internal val DockBottomMargin = 12.dp

/** 底栏滚动自动隐藏的位移距离：胶囊高 + 底边距（调用方另加系统导航栏 inset）。 */
internal val DockAutoHideTranslate = DockShellHeight + DockBottomMargin

/**
 * 参考小米通话 App 底栏的轻量毛玻璃底壳：
 * 仅做一次 16dp 背景模糊采样 + 半透明白色叠加与柔和投影，不使用 SDF 透镜折射、
 * 色散、陀螺仪高光或隐藏槽位捕获层，消除多 pass 全屏 backdrop 采样带来的 GPU 开销。
 */
@Composable
private fun Modifier.dockShell(
    backdrop: Backdrop,
    themeColors: ExtendedColors,
): Modifier {
    val glassMode = LocalLiquidGlassMode.current
    val blurSupported = isRuntimeShaderSupported()
    // 无玻璃档：直接走纯实色填充，完全不执行 backdrop 模糊采样
    if (glassMode == LiquidGlassMode.None || !blurSupported) {
        return dropShadow(
            shape = CircleShape,
            shadow = Shadow(
                radius = 4.dp,
                color = Color.Black,
                alpha = if (themeColors.isNightMode) 0.12f else 0.05f,
            ),
        ).background(themeColors.bottomBarSurface, CircleShape)
    }

    val ultra = glassMode == LiquidGlassMode.Ultra
    val containerColor = themeColors.bottomBarSurface.copy(alpha = if (ultra) 0.60f else 0.78f)
    val shell = dropShadow(
        shape = CircleShape,
        shadow = Shadow(
            radius = if (ultra) 14.dp else 8.dp,
            color = Color.Black,
            alpha = if (themeColors.isNightMode) (if (ultra) 0.26f else 0.18f) else (if (ultra) 0.12f else 0.08f),
        ),
    ).drawBackdrop(
        backdrop = backdrop,
        shape = { CircleShape },
        effects = {
            val r = (if (ultra) 28.dp else 16.dp).toPx()
            blur(r, r)
        },
        onDrawSurface = { drawRect(containerColor) },
    )
    return if (ultra) {
        shell.border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (themeColors.isNightMode) 0.35f else 0.68f),
                    Color.White.copy(alpha = 0.08f),
                )
            ),
            shape = CircleShape,
        )
    } else {
        shell
    }
}

@Composable
internal fun FloatingDockSearchButton(
    backdrop: Backdrop,
    themeColors: ExtendedColors,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(DockShellHeight)
            .dockShell(backdrop, themeColors)
            .clip(CircleShape),
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = stringResource(R.string.title_search),
            tint = themeColors.text,
            modifier = Modifier.size(22.dp),
        )
    }
}

/**
 * 参考小米通话 App 的悬浮底栏（HyperOS 风格）：
 * - 半透明毛玻璃胶囊壳 + 右侧独立圆形按钮；
 * - 选中指示器为浅灰中性胶囊（chip / surfaceContainerHigh），图标与文字统一使用深前景色，
 *   选中项文字 Medium 字重；按压提供 0.94 微缩放反馈；
 * - 选中胶囊通过单个 graphicsLayer translationX 弹簧动画滑动（不触发重组、不逐帧改 shader 参数），
 *   支持点击直达与左右拖拽切换（drag 越过触滑阈值后胶囊跟手 snapTo，松手弹簧吸附到目标 tab）。
 */
@Composable
fun FloatingDock(
    currentPosition: Int,
    onChangePosition: (Int) -> Unit,
    onReselected: (Int) -> Unit,
    navigationItems: ImmutableList<NavigationItem>,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    themeColors: ExtendedColors = ExtendedTheme.colors,
    compactTabs: Boolean = false,
) {
    if (navigationItems.isEmpty()) return
    val safePosition = currentPosition.coerceIn(0, navigationItems.lastIndex)
    val density = LocalDensity.current
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val pillShape = CircleShape

    val motionProfile = LocalMotionSpeedProfile.current
    val scope = rememberCoroutineScope()
    // pointerInput 闭包内统一通过 .value 读取最新快照值，杜绝捕获过期 safePosition / dragging
    val draggingState = remember { mutableStateOf(false) }
    val safePosState = rememberUpdatedState(safePosition)
    val dragPosState = remember { mutableFloatStateOf(safePosition.toFloat()) }
    val indicatorIndex = remember { Animatable(safePosition.toFloat()) }
    LaunchedEffect(safePosition, motionProfile) {
        if (!draggingState.value) {
            indicatorIndex.animateTo(
                targetValue = safePosition.toFloat(),
                animationSpec = spring(
                    dampingRatio = motionProfile.dockSpringDamping,
                    stiffness = motionProfile.dockSpringStiffness,
                    visibilityThreshold = 0.01f,
                ),
            )
        }
    }

    val onChangeUpdated by rememberUpdatedState(onChangePosition)
    val onReselectedUpdated by rememberUpdatedState(onReselected)
    val itemsUpdated by rememberUpdatedState(navigationItems)

    var tabWidthPx by remember { mutableFloatStateOf(0f) }
    var totalWidthPx by remember { mutableFloatStateOf(0f) }

    val preferredTabWidth = when {
        navigationItems.size > 4 -> 56.dp
        compactTabs -> 64.dp
        else -> 76.dp
    }

    Box(
        modifier = modifier.width(preferredTabWidth * navigationItems.size + 8.dp),
        contentAlignment = Alignment.TopStart,
    ) {
        // 第 1 层：毛玻璃底壳（最底层）
        Box(
            modifier = Modifier
                .width(preferredTabWidth * navigationItems.size + 8.dp)
                .height(DockShellHeight)
                .dockShell(backdrop, themeColors)
        )

        // 第 2 层：选中浅灰胶囊指示器（压在壳体之上、图标文字之下）
        if (tabWidthPx > 0f) {
            val tabWidth = with(density) { tabWidthPx.toDp() }
            Box(
                modifier = Modifier
                    .padding(start = 4.dp, top = 4.dp)
                    .graphicsLayer {
                        val maxIndex = (navigationItems.size - 1).coerceAtLeast(0).toFloat()
                        val pos = (if (draggingState.value) dragPosState.value else indicatorIndex.value).coerceIn(0f, maxIndex)
                        val offset = pos * tabWidthPx
                        translationX = if (isLtr) offset else -offset
                    }
                    .height(56.dp)
                    .width(tabWidth)
                    .clip(pillShape)
                    .background(
                        if (LocalLiquidGlassMode.current == LiquidGlassMode.Ultra) themeColors.chip.copy(alpha = 0.74f)
                        else themeColors.chip,
                        pillShape,
                    )
                    .then(
                        if (LocalLiquidGlassMode.current == LiquidGlassMode.Ultra)
                            Modifier.border(0.8.dp, Color.White.copy(alpha = if (themeColors.isNightMode) 0.22f else 0.48f), pillShape)
                        else Modifier
                    )
            )
        }

        // 第 3 层：槽位图标与文字（透明背景，位于最上层负责交互）
        Row(
            modifier = Modifier
                .pointerInput(navigationItems.size, isLtr, tabWidthPx, motionProfile) {
                    if (tabWidthPx <= 0f) return@pointerInput
                    val maxIndex = (navigationItems.size - 1).coerceAtLeast(0).toFloat()
                    detectHorizontalDragGestures(
                        onDragStart = {
                            dragPosState.value = indicatorIndex.value
                            draggingState.value = true
                        },
                        onDragEnd = {
                            val currentSafe = safePosState.value
                            val target = dragPosState.value.roundToInt().coerceIn(0, maxIndex.toInt())
                            draggingState.value = false
                            scope.launch {
                                indicatorIndex.animateTo(
                                    targetValue = target.toFloat(),
                                    animationSpec = spring(
                                        dampingRatio = motionProfile.dockSpringDamping,
                                        stiffness = motionProfile.dockSpringStiffness,
                                        visibilityThreshold = 0.01f,
                                    ),
                                )
                            }
                            if (target != currentSafe) onChangeUpdated(target)
                        },
                        onDragCancel = {
                            val fallback = safePosState.value.toFloat().coerceIn(0f, maxIndex)
                            draggingState.value = false
                            scope.launch {
                                indicatorIndex.animateTo(
                                    targetValue = fallback,
                                    animationSpec = spring(
                                        dampingRatio = motionProfile.dockSpringDamping,
                                        stiffness = motionProfile.dockSpringStiffness,
                                        visibilityThreshold = 0.01f,
                                    ),
                                )
                            }
                        },
                        onHorizontalDrag = { change, dragAmountX ->
                            change.consume()
                            val deltaIndex = (dragAmountX * if (isLtr) 1f else -1f) / tabWidthPx
                            val nextPos = (dragPosState.value + deltaIndex).coerceIn(0f, maxIndex)
                            dragPosState.value = nextPos
                            // UNDISPATCHED 立即同步执行 snapTo（无互斥锁争用时当场落值），胶囊严格跟手无帧延迟
                            scope.launch(start = CoroutineStart.UNDISPATCHED) { indicatorIndex.snapTo(nextPos) }
                        },
                    )
                }
                .selectableGroup()
                .onSizeChanged { size ->
                    totalWidthPx = size.width.toFloat()
                    val padPx = with(density) { 8.dp.toPx() }
                    tabWidthPx = ((totalWidthPx - padPx) / navigationItems.size).coerceAtLeast(0f)
                }
                .height(DockShellHeight)
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            navigationItems.forEachIndexed { index, _ ->
                val selected = index == safePosition
                val interactionSource = remember { MutableInteractionSource() }
                val pressed by interactionSource.collectIsPressedAsState()
                val pressScale by animateFloatAsState(
                    targetValue = if (pressed) 0.94f else 1f,
                    animationSpec = spring(stiffness = motionProfile.pressSpringStiffness),
                    label = "dockTabPressScale",
                )
                Column(
                    modifier = Modifier
                        .selectable(
                            selected = selected,
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Tab,
                            onClick = {
                                if (index == safePosition) {
                                    onReselectedUpdated(index)
                                } else {
                                    onChangeUpdated(index)
                                }
                                itemsUpdated[index].onClick?.invoke()
                            },
                        )
                        .fillMaxHeight()
                        .weight(1f)
                        .graphicsLayer {
                            scaleX = pressScale
                            scaleY = pressScale
                        },
                    verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val item = navigationItems[index]
                    CompositionLocalProvider(LocalContentColor provides themeColors.text) {
                        val icon: @Composable () -> Unit = {
                            Icon(
                                painter = rememberAnimatedVectorPainter(item.icon(), selected),
                                contentDescription = item.title(selected),
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        if (item.badge) {
                            BadgedBox(badge = {
                                Badge(
                                    backgroundColor = themeColors.primary,
                                    contentColor = themeColors.onPrimary,
                                ) {
                                    Text(
                                        text = item.badgeText.orEmpty(),
                                        style = MaterialTheme.typography.caption,
                                    )
                                }
                            }) { icon() }
                        } else {
                            icon()
                        }
                        Text(
                            text = item.title(selected),
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
