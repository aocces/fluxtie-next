@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.huanchengfly.tieba.post.ui.page.settings.custom.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.settings.components.ThemeSegmentedControl
import com.huanchengfly.tieba.post.ui.page.settings.custom.SeedPresets
import com.materialkolor.hct.Hct
import kotlin.math.abs
import kotlin.math.floor

/**
 * 按 FlClash `theme_color.dart` 与 `palette.dart` 移植的色板与取色器：
 * - 色点：44dp 触控格 + 32dp 纯色圆点 + 选中态同色 2.5dp 外环与对勾（暗色白勾、亮色黑勾）；
 * - 首颗为跟随系统/Monet 色点（右下角吸管徽章），末尾为「+」自定义取色；长按色点可编辑/删除；
 * - 自定义取色面板为 iOS 风格三模式（网格 / 光谱 / 滑块）+ Hex 输入，仅确认后写回全局色板，拖动过程零全局重组。
 */

private object AddSwatchItem

@Composable
internal fun FlClashThemeColorSection(
    selectedSeedHex: String?,
    dynamicSelected: Boolean,
    swatchHexes: List<String>,
    onSelectFollowSystem: () -> Unit,
    onSelectColor: (String) -> Unit,
    onEditConfirm: (originalHex: String?, newColor: Color) -> Unit,
    onDeleteColor: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var pickerOpen by remember { mutableStateOf(false) }
    var pickerInitialColor by remember { mutableStateOf(Color(0xFF3482FF)) }
    var pickerEditOriginalHex by remember { mutableStateOf<String?>(null) }
    val systemColor = ExtendedTheme.colors.primary

    Surface(
        shape = RoundedCornerShape(if (com.huanchengfly.tieba.post.ui.common.theme.compose.LocalUiThemeStyle.current ==
                com.huanchengfly.tieba.post.ui.common.theme.compose.UiThemeStyle.Prism) 26.dp else 20.dp),
        color = ExtendedTheme.colors.card,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = if (com.huanchengfly.tieba.post.ui.common.theme.compose.LocalUiThemeStyle.current ==
                    com.huanchengfly.tieba.post.ui.common.theme.compose.UiThemeStyle.Prism) 16.dp else 12.dp),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
            val cell = 44.dp
            val minGap = 8.dp
            val cols = maxOf(1, floor((maxWidth.value + minGap.value) / (cell.value + minGap.value)).toInt())
            val gap = if (cols > 1) ((maxWidth - cell * cols) / (cols - 1)).coerceAtLeast(minGap) else minGap
            // 把「+」作为流式列表最后一项一起分块：紧跟最后一颗色点右侧，不再单独另起一行
            val allItems: List<Any?> = listOf<Any?>(null) + swatchHexes + listOf(AddSwatchItem)
            Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                val rowsData = allItems.chunked(cols)
                rowsData.forEach { rowItems ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                        rowItems.forEach { item ->
                            when (item) {
                                null -> FlClashSwatchCell(
                                    fillColor = systemColor,
                                    selected = dynamicSelected,
                                    isFollowSystem = true,
                                    onClick = onSelectFollowSystem,
                                    onEdit = null,
                                    onDelete = null,
                                )
                                AddSwatchItem -> FlClashAddSwatchCell(
                                    cellSize = cell,
                                    onClick = {
                                        pickerInitialColor = systemColor
                                        pickerEditOriginalHex = null
                                        pickerOpen = true
                                    },
                                )
                                is String -> {
                                    val hex = item
                                    val argb = com.huanchengfly.tieba.post.utils.parseColorHexOrNull(hex) ?: 0xFF3482FF.toInt()
                                    val selected = !dynamicSelected && selectedSeedHex != null &&
                                            com.huanchengfly.tieba.post.utils.parseColorHexOrNull(selectedSeedHex) == argb
                                    FlClashSwatchCell(
                                        fillColor = Color(argb),
                                        selected = selected,
                                        isFollowSystem = false,
                                        onClick = { onSelectColor(hex) },
                                        onEdit = {
                                            pickerInitialColor = Color(argb)
                                            pickerEditOriginalHex = hex
                                            pickerOpen = true
                                        },
                                        onDelete = { onDeleteColor(hex) },
                                    )
                                }
                            }
                        }
                        repeat(cols - rowItems.size) { Spacer(modifier = Modifier.size(cell)) }
                    }
                }
            }
        }
    }

    // 弹窗只在打开时才组合，避免页面打开时预先组合 HCT 画布/渐变
    if (pickerOpen) {
        FlClashPaletteDialog(
            initialColor = pickerInitialColor,
            onConfirm = { color ->
                onEditConfirm(pickerEditOriginalHex, color)
                pickerOpen = false
            },
            onDismiss = { pickerOpen = false },
        )
    }
}

@Composable
private fun FlClashAddSwatchCell(
    cellSize: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(cellSize)
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(ExtendedTheme.colors.card)
                .border(1.dp, ExtendedTheme.colors.divider, CircleShape),
        ) {
            Icon(
                Icons.Rounded.Add,
                contentDescription = "新增颜色",
                tint = ExtendedTheme.colors.textSecondary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun FlClashSwatchCell(
    fillColor: Color,
    selected: Boolean,
    isFollowSystem: Boolean,
    onClick: () -> Unit,
    onEdit: (() -> Unit)?,
    onDelete: (() -> Unit)?,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val isDark = (0.299 * fillColor.red + 0.587 * fillColor.green + 0.114 * fillColor.blue) < 0.6f

    Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                    onLongClick = if (!isFollowSystem) ({ menuOpen = true }) else null,
                )
                .then(if (selected) Modifier.border(2.5.dp, fillColor, CircleShape) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(fillColor),
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = if (isDark) Color.White else Color.Black,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        if (isFollowSystem) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(ExtendedTheme.colors.card)
                    .border(1.dp, ExtendedTheme.colors.divider, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Colorize, contentDescription = null, tint = ExtendedTheme.colors.textSecondary, modifier = Modifier.size(12.dp))
            }
        }

        if (!isFollowSystem) {
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                if (onEdit != null) {
                    DropdownMenuItem(onClick = {
                        menuOpen = false
                        onEdit()
                    }) { Text("编辑颜色", fontSize = 14.sp, color = ExtendedTheme.colors.text) }
                }
                if (onDelete != null) {
                    DropdownMenuItem(onClick = {
                        menuOpen = false
                        onDelete()
                    }) { Text("删除颜色", fontSize = 14.sp, color = ExtendedTheme.colors.primary) }
                }
            }
        }
    }
}

// ── FlClash Palette 三模式取色面板（网格 / 光谱 / 滑块）+ Hex 输入 ──

private val PaletteHues = listOf(230.0, 262.0, 285.0, 310.0, 340.0, 20.0, 40.0, 60.0, 80.0, 100.0, 120.0, 145.0)
private val PaletteTones = listOf(25.0, 33.0, 41.0, 49.0, 57.0, 65.0, 73.0, 81.0, 89.0)

/** 预计算一次 HCT 色块矩阵（12 列 × 10 行），避免打开时逐格计算卡顿。 */
private val PaletteGridRows: List<List<Color>> by lazy {
    buildList {
        add(PaletteHues.mapIndexed { col, _ -> Color(Hct.from(0.0, 0.0, 100.0 - col * 100.0 / (PaletteHues.size - 1)).toInt()) })
        for (tone in PaletteTones) {
            add(PaletteHues.map { hue -> Color(Hct.from(hue, 200.0, tone).toInt()) })
        }
    }
}

private fun formatHex(color: Color): String =
    String.format("#%06X", color.toArgb() and 0xFFFFFF)

private fun parseHexColorOrNull(text: String): Color? {
    val clean = text.trim().removePrefix("#")
    if (clean.length != 6 && clean.length != 8) return null
    val v = clean.toLongOrNull(16) ?: return null
    return if (clean.length == 6) Color((0xFF000000L or v).toInt()) else Color(v.toInt())
}

private fun hslToColor(hue: Float, s: Float, l: Float): Color {
    val h = ((hue % 360f) + 360f) % 360f
    val c = (1f - abs(2f * l - 1f)) * s
    val x = c * (1f - abs((h / 60f) % 2f - 1f))
    val m = l - c / 2f
    val (r1, g1, b1) = when {
        h < 60f -> Triple(c, x, 0f)
        h < 120f -> Triple(x, c, 0f)
        h < 180f -> Triple(0f, c, x)
        h < 240f -> Triple(0f, x, c)
        h < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color((r1 + m).coerceIn(0f, 1f), (g1 + m).coerceIn(0f, 1f), (b1 + m).coerceIn(0f, 1f), 1f)
}

private fun colorToHsl(c: Color): Triple<Float, Float, Float> {
    val max = maxOf(c.red, c.green, c.blue)
    val min = minOf(c.red, c.green, c.blue)
    val l = (max + min) / 2f
    if (max == min) return Triple(0f, 0f, l)
    val d = max - min
    val s = if (l > 0.5f) d / (2f - max - min) else d / (max + min)
    val h = when (max) {
        c.red -> (c.green - c.blue) / d + (if (c.green < c.blue) 6f else 0f)
        c.green -> (c.blue - c.red) / d + 2f
        else -> (c.red - c.green) / d + 4f
    } * 60f
    return Triple(h, s, l)
}

private fun Modifier.immediatePick(onPick: (Offset, IntSize) -> Unit): Modifier =
    this.pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            onPick(down.position, size)
            var pointerId = down.id
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Main)
                val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                if (!change.pressed) break
                change.consume()
                onPick(change.position, size)
                pointerId = change.id
            }
        }
    }

@Composable
internal fun FlClashPaletteDialog(
    initialColor: Color,
    onConfirm: (Color) -> Unit,
    onDismiss: () -> Unit,
) {
    var draftColor by remember { mutableStateOf(initialColor) }
    var hexText by remember { mutableStateOf(formatHex(initialColor)) }
    var mode by remember { mutableStateOf("grid") }

    LaunchedEffect(draftColor) {
        if (parseHexColorOrNull(hexText) != draftColor) {
            hexText = formatHex(draftColor)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = ExtendedTheme.colors.card,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "自定义颜色",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ExtendedTheme.colors.text,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(ExtendedTheme.colors.primary)
                            .combinedClickable(onClick = { onConfirm(draftColor) }),
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = "确认", tint = ExtendedTheme.colors.onPrimary, modifier = Modifier.size(20.dp))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                // 颜色预览 + Hex 输入行
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(width = 64.dp, height = 56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(draftColor)
                            .border(1.dp, ExtendedTheme.colors.divider, RoundedCornerShape(12.dp)),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    OutlinedTextField(
                        value = hexText,
                        onValueChange = { txt ->
                            hexText = txt
                            parseHexColorOrNull(txt)?.let { c -> draftColor = c }
                        },
                        singleLine = true,
                        label = { Text("Hex 颜色", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                ThemeSegmentedControl(
                    options = listOf("grid" to "网格", "spectrum" to "光谱", "sliders" to "滑块"),
                    selectedKey = mode,
                    onSelect = { mode = it },
                )
                Spacer(modifier = Modifier.height(14.dp))

                when (mode) {
                    "grid" -> ColorGridPad(draftColor) { draftColor = it }
                    "spectrum" -> SpectrumPad(draftColor) { draftColor = it }
                    else -> HsvSlidersPad(draftColor) { draftColor = it }
                }
            }
        }
    }
}

@Composable
private fun ColorGridPad(color: Color, onPicked: (Color) -> Unit) {
    var selectedCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    val cols = PaletteHues.size
    val rows = PaletteGridRows.size
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(cols.toFloat() / rows)
            .clip(RoundedCornerShape(8.dp))
            .immediatePick { pos, sz ->
                val c = (pos.x / sz.width * cols).toInt().coerceIn(0, cols - 1)
                val r = (pos.y / sz.height * rows).toInt().coerceIn(0, rows - 1)
                selectedCell = r to c
                onPicked(PaletteGridRows[r][c])
            },
    ) {
        val cw = size.width / cols
        val ch = size.height / rows
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                drawRect(
                    color = PaletteGridRows[r][c],
                    topLeft = Offset(c * cw, r * ch),
                    // 0.8px 重叠消除相邻色块边缘抗锯齿白缝（FlClash 原实现为关闭抗锯齿）
                    size = Size(cw + 0.8f, ch + 0.8f),
                )
            }
        }
        selectedCell?.let { (r, c) ->
            val cellColor = PaletteGridRows[r][c]
            val dark = (0.299 * cellColor.red + 0.587 * cellColor.green + 0.114 * cellColor.blue) < 0.5f
            drawRect(
                color = if (dark) Color.White else Color.Black,
                topLeft = Offset(c * cw + 3f, r * ch + 3f),
                size = Size(cw - 6f, ch - 6f),
                style = Stroke(width = 3.dp.toPx()),
            )
        }
    }
}

private val SpectrumHues = listOf(0f, 60f, 120f, 180f, 240f, 300f, 0f).map { h -> Color.hsv(h, 1f, 1f) }

@Composable
private fun SpectrumPad(color: Color, onPicked: (Color) -> Unit) {
    var lastPos by remember { mutableStateOf<Offset?>(null) }
    val (hue, _, l) = colorToHsl(color)
    val pos = lastPos ?: Offset(hue / 360f, 1f - l)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(6f / 5f)
            .clip(RoundedCornerShape(8.dp))
            .immediatePick { p, sz ->
                val fx = (p.x / sz.width).coerceIn(0f, 1f)
                val fy = (p.y / sz.height).coerceIn(0f, 1f)
                lastPos = Offset(fx, fy)
                onPicked(hslToColor(fx * 360f, 1f, 1f - fy))
            },
    ) {
        drawRect(brush = Brush.horizontalGradient(SpectrumHues), size = size)
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color.White,
                    0.5f to Color(0x00FFFFFF),
                    0.5f to Color(0x00000000),
                    1.0f to Color.Black,
                ),
            ),
            size = size,
        )
        // Thumb ring
        val r = 14.dp.toPx()
        drawCircle(color = Color.Black.copy(alpha = 0.2f), radius = r + 2f, center = Offset(pos.x * size.width, pos.y * size.height))
        drawCircle(color = color, radius = r, center = Offset(pos.x * size.width, pos.y * size.height))
        drawCircle(color = Color.White, radius = r, center = Offset(pos.x * size.width, pos.y * size.height), style = Stroke(width = 3.dp.toPx()))
    }
}

@Composable
private fun HsvSlidersPad(color: Color, onChanged: (Color) -> Unit) {
    val hsv = remember(color) {
        val arr = FloatArray(3)
        android.graphics.Color.RGBToHSV(
            (color.toArgb() shr 16) and 0xFF,
            (color.toArgb() shr 8) and 0xFF,
            color.toArgb() and 0xFF,
            arr,
        )
        Triple(arr[0], arr[1], arr[2])
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        HsvGradientSlider(
            label = "色相",
            valueText = "${hsv.first.toInt()}°",
            valueFraction = hsv.first / 360f,
            colors = listOf(0f, 60f, 120f, 180f, 240f, 300f, 360f).map { Color.hsv(it % 360f, 1f, 1f) },
            thumbColor = Color.hsv(hsv.first, 1f, 1f),
            onChange = { f -> onChanged(Color.hsv((f * 360f).coerceIn(0f, 359.9f), hsv.second, hsv.third)) },
        )
        HsvGradientSlider(
            label = "饱和度",
            valueText = "${(hsv.second * 100f).toInt()}%",
            valueFraction = hsv.second,
            colors = listOf(Color.hsv(hsv.first, 0f, hsv.third), Color.hsv(hsv.first, 1f, hsv.third)),
            thumbColor = color,
            onChange = { f -> onChanged(Color.hsv(hsv.first, f, hsv.third)) },
        )
        HsvGradientSlider(
            label = "明度",
            valueText = "${(hsv.third * 100f).toInt()}%",
            valueFraction = hsv.third,
            colors = listOf(Color.hsv(hsv.first, hsv.second, 0f), Color.hsv(hsv.first, hsv.second, 1f)),
            thumbColor = color,
            onChange = { f -> onChanged(Color.hsv(hsv.first, hsv.second, f)) },
        )
    }
}

@Composable
private fun HsvGradientSlider(
    label: String,
    valueText: String,
    valueFraction: Float,
    colors: List<Color>,
    thumbColor: Color,
    onChange: (Float) -> Unit,
) {
    Column {
        Row {
            Text(label, fontSize = 14.sp, color = ExtendedTheme.colors.textSecondary, modifier = Modifier.weight(1f))
            Text(valueText, fontSize = 14.sp, color = ExtendedTheme.colors.textSecondary)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .immediatePick { pos, sz ->
                    val f = (pos.x / sz.width).coerceIn(0f, 1f)
                    onChange(f)
                },
        ) {
            val trackH = 20.dp.toPx()
            val top = (size.height - trackH) / 2f
            drawRoundRect(
                brush = Brush.horizontalGradient(colors),
                topLeft = Offset(0f, top),
                size = Size(size.width, trackH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackH / 2f, trackH / 2f),
            )
            val cx = valueFraction.coerceIn(0f, 1f) * size.width
            val cy = size.height / 2f
            drawCircle(color = Color.Black.copy(alpha = 0.2f), radius = 14.dp.toPx() + 2f, center = Offset(cx, cy))
            drawCircle(color = thumbColor, radius = 14.dp.toPx(), center = Offset(cx, cy))
            drawCircle(color = Color.White, radius = 14.dp.toPx(), center = Offset(cx, cy), style = Stroke(width = 3.dp.toPx()))
        }
    }
}
