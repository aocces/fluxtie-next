package com.huanchengfly.tieba.post.ui.common.theme.compose

import androidx.compose.runtime.compositionLocalOf

/** 液态玻璃档位：无（纯色底，关闭背景模糊）/ 标准（单层模糊）/ 极致（增强模糊与高光描边）。 */
enum class LiquidGlassMode(val key: String) {
    None("none"),
    Standard("standard"),
    Ultra("ultra");

    companion object {
        fun fromKey(key: String): LiquidGlassMode = when (key) {
            "none" -> None
            "ultra" -> Ultra
            else -> Standard
        }
    }
}

/** 选项卡切换动画：滑动 / 淡入。 */
enum class TabAnimationMode(val key: String) {
    Slide("slide"),
    Fade("fade");

    companion object {
        fun fromKey(key: String): TabAnimationMode = if (key == "fade") Fade else Slide
    }
}

val LocalLiquidGlassMode = compositionLocalOf { LiquidGlassMode.Standard }

val LocalTabAnimationMode = compositionLocalOf { TabAnimationMode.Slide }

/** 信息流帖子卡片布局样式：经典卡片 / X 时间线（左列方图头像 + 右列缩进内容与等分操作行）。 */
enum class FeedCardLayoutStyle(val key: String) {
    Classic("classic"),
    TimelineX("x");

    companion object {
        fun fromKey(key: String): FeedCardLayoutStyle = if (key == "x") TimelineX else Classic
    }
}

val LocalFeedCardLayoutStyle = compositionLocalOf { FeedCardLayoutStyle.Classic }
