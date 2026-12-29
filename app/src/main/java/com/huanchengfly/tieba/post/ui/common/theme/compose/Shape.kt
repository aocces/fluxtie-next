package com.huanchengfly.tieba.post.ui.common.theme.compose

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Shapes
import androidx.compose.ui.unit.dp

val Shapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp)
)

/** Prism UI 主题圆角令牌（对齐 prism_ui AppCorner：sm 8 / md 16 / lg 20 / listGroup 26）。 */
val PrismShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(26.dp)
)