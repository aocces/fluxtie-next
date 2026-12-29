package com.huanchengfly.tieba.post.ui.page.settings.about

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Report
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.BuildConfig
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.hiltViewModel
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.ui.common.anim.MotionTokens
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.LocalUiThemeStyle
import com.huanchengfly.tieba.post.ui.common.theme.compose.UiThemeStyle
import com.huanchengfly.tieba.post.ui.page.settings.components.SettingRow
import com.huanchengfly.tieba.post.ui.page.destinations.LogPageDestination
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.FluxTieBrandIconCanvas
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.TitleCentredToolbar
import com.huanchengfly.tieba.post.update.UpdateChannel
import com.huanchengfly.tieba.post.update.UpdateUiState
import com.huanchengfly.tieba.post.utils.LauncherIcons
import com.huanchengfly.tieba.post.utils.appPreferences
import com.huanchengfly.tieba.post.utils.launchUrl
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.launch

// 当前作者（fluxtie-next fork）
private const val CURRENT_AUTHOR_NAME = "aocces（花散里）"
private const val CURRENT_AUTHOR_HANDLE = "aocces"
private const val CURRENT_AUTHOR_URL = "https://github.com/aocces"
private const val PROJECT_URL = "https://github.com/aocces/fluxtie-next"

// 原作者与上游来源
private const val UPSTREAM_AUTHOR_URL = "https://github.com/makise2060"
private const val UPSTREAM_REPO_URL = "https://github.com/makise2060/FluxTie"

private val BentoHeroShape = RoundedCornerShape(26.dp)
private val BentoTileShape = RoundedCornerShape(22.dp)

@Destination
@Composable
fun AboutPage(navigator: DestinationsNavigator) {
    val context = LocalContext.current
    val colors = ExtendedTheme.colors
    val updateViewModel = hiltViewModel<UpdateViewModel>()
    val updateState by updateViewModel.state.collectAsState()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    MyScaffold(
        backgroundColor = Color.Transparent,
        topBar = {
            TitleCentredToolbar(
                title = {
                    Text(
                        text = stringResource(R.string.title_about),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.h6,
                    )
                },
                navigationIcon = {
                    BackNavigationIcon(onBackPressed = { navigator.navigateUp() })
                },
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 500.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 6.dp,
                        bottom = 16.dp + bottomInset,
                    ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // 1. 品牌主视觉 Bento 卡片（Star 指向当前维护仓库 fluxtie-next）
                AboutHeroBentoCard(
                    onStarClick = { launchUrl(context, navigator, PROJECT_URL) },
                )

                // 2. 作者名片（头像 + 名称，检查更新位于下方「问题与反馈」上方普通条目）
                AboutDeveloperBentoCard(
                    onClick = { launchUrl(context, navigator, CURRENT_AUTHOR_URL) },
                    modifier = Modifier.fillMaxWidth(),
                )

                // 2.5 项目沿革、原作者与版权说明卡
                AboutCreditsCard(
                    onUpstreamClick = { launchUrl(context, navigator, UPSTREAM_REPO_URL) },
                )

                // 3. 单一反馈入口：只指向本 fork 的仓库（只发正式版）
                AboutSupportCard(
                    updateState = updateState,
                    onCheckUpdate = updateViewModel::check,
                    onIssueClick = { launchUrl(context, navigator, "$PROJECT_URL/issues") },
                )

                // 5. 克制页脚
                Text(
                    text = stringResource(R.string.summary_about_footer),
                    color = colors.textDisabled,
                    fontSize = 11.5.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                )
            }
        }
    }
}

/** 统一液态玻璃细描边（上亮下敛），让每块 Bento 卡片在浅色与纯黑 AMOLED 下都有清晰边界。 */
@Composable
private fun bentoRimBrush(): Brush {
    val colors = ExtendedTheme.colors
    return if (colors.isNightMode) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.13f),
                colors.divider.copy(alpha = 0.25f),
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.85f),
                colors.divider.copy(alpha = 0.34f),
            )
        )
    }
}

@Composable
private fun AboutHeroBentoCard(
    onStarClick: () -> Unit,
) {
    val context = LocalContext.current
    val colors = ExtendedTheme.colors
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val iconScale = remember { Animatable(1f) }
    val activeSpec = remember {
        LauncherIcons.resolveSpec(context.appPreferences.appIcon, context.appPreferences.useThemedIcon)
    }

    val heroGradient = Brush.linearGradient(
        colors = listOf(
            lerp(colors.card, colors.primary, if (colors.isNightMode) 0.19f else 0.10f),
            colors.card,
        )
    )
    val glowColor = colors.primary.copy(alpha = if (colors.isNightMode) 0.28f else 0.16f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(BentoHeroShape)
            .background(heroGradient)
            .drawBehind {
                // 使用 drawBehind 绘制内部环境光晕，避免撑大卡片布局高度
                val radius = 115.dp.toPx()
                val center = Offset(x = 54.dp.toPx(), y = 48.dp.toPx())
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowColor, Color.Transparent),
                        center = center,
                        radius = radius,
                    ),
                    radius = radius,
                    center = center,
                )
            }
            .border(width = 1.dp, brush = bentoRimBrush(), shape = BentoHeroShape),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                val iconShape = RoundedCornerShape(19.dp)
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .graphicsLayer {
                            scaleX = iconScale.value
                            scaleY = iconScale.value
                        }
                        .shadow(
                            elevation = if (colors.isNightMode) 12.dp else 8.dp,
                            shape = iconShape,
                            ambientColor = colors.primary.copy(alpha = 0.30f),
                            spotColor = colors.primary.copy(alpha = 0.26f),
                        )
                        .clip(iconShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                coroutineScope.launch {
                                    iconScale.animateTo(
                                        targetValue = 0.90f,
                                        animationSpec = tween(durationMillis = MotionTokens.DurationFast / 2),
                                    )
                                    iconScale.animateTo(
                                        targetValue = 1f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium,
                                        ),
                                    )
                                }
                            },
                        ),
                ) {
                    FluxTieBrandIconCanvas(
                        spec = activeSpec,
                        isDark = activeSpec.isDark,
                        shape = iconShape,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = if (colors.isNightMode) 0.18f else 0.45f),
                                shape = iconShape,
                            )
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = "FluxTie Next",
                        color = colors.text,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.4).sp,
                        modifier = Modifier.semantics { heading() },
                    )
                    // 点击复制版本号胶囊
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.primary.copy(alpha = if (colors.isNightMode) 0.18f else 0.11f))
                            .clickable(role = Role.Button) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val versionInfo = "FluxTie v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText("FluxTie Version", versionInfo))
                                context.toastShort(R.string.toast_copied)
                            }
                            .padding(horizontal = 9.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "v${BuildConfig.VERSION_NAME}",
                            color = colors.primary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(R.string.button_copy),
                            tint = colors.primary.copy(alpha = 0.8f),
                            modifier = Modifier.size(11.5.dp),
                        )
                    }
                }

                // 右侧 Star 胶囊
                val starBg = if (colors.isNightMode) Color(0xFF332814) else Color(0xFFFFF4D2)
                val starFg = if (colors.isNightMode) Color(0xFFFFD573) else Color(0xFF8A5900)
                val starBorder = if (colors.isNightMode) Color(0xFF5A451F) else Color(0xFFF0D48A)
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(starBg)
                        .border(1.dp, starBorder, CircleShape)
                        .clickable(role = Role.Button, onClick = onStarClick)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = starFg,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = stringResource(R.string.title_about_star_short),
                        color = starFg,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Text(
                text = stringResource(R.string.summary_about_description),
                color = colors.textSecondary,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
            )
        }
    }
}

@Composable
private fun AboutDeveloperBentoCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ExtendedTheme.colors
    Row(
        modifier = modifier
            .clip(BentoTileShape)
            .background(colors.card)
            .border(width = 1.dp, brush = bentoRimBrush(), shape = BentoTileShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Image(
            painter = painterResource(id = R.drawable.avatar_aocces),
            contentDescription = CURRENT_AUTHOR_NAME,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = CURRENT_AUTHOR_NAME,
                color = colors.text,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "@$CURRENT_AUTHOR_HANDLE",
                color = colors.textSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(19.dp),
        )
    }
}

@Composable
private fun AboutCreditsCard(
    onUpstreamClick: () -> Unit,
) {
    val colors = ExtendedTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(BentoTileShape)
            .background(colors.card)
            .border(width = 1.dp, brush = bentoRimBrush(), shape = BentoTileShape),
    ) {
        AboutCompactListRow(
            avatarRes = R.drawable.avatar_makise2060,
            title = "原作者：makise2060（DrPepper）",
            summary = "github.com/makise2060/FluxTie",
            onClick = onUpstreamClick,
        )
        Divider(
            thickness = 1.dp,
            color = colors.divider.copy(alpha = if (colors.isNightMode) 0.42f else 0.55f),
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        AboutCompactListRow(
            icon = Icons.Rounded.Description,
            title = "许可与组件声明",
            summary = "GPL-3.0 · MiUIX 为 Apache-2.0",
            onClick = onUpstreamClick,
        )
    }
}

@Composable
private fun AboutSupportCard(
    updateState: UpdateUiState,
    onCheckUpdate: () -> Unit,
    onIssueClick: () -> Unit,
) {
    val colors = ExtendedTheme.colors
    val isPrism = LocalUiThemeStyle.current == UiThemeStyle.Prism
    val isBusy = updateState is UpdateUiState.Checking || updateState is UpdateUiState.Downloading
    val updateSummary = when (updateState) {
        is UpdateUiState.Checking -> stringResource(R.string.title_about_checking_update)
        is UpdateUiState.Downloading -> if (updateState.indeterminate) {
            stringResource(R.string.title_about_downloading_indeterminate)
        } else {
            stringResource(R.string.title_about_downloading_update, updateState.percent)
        }
        is UpdateUiState.Downloaded -> "已下载更新，点击安装 · 仅正式版"
        else -> "仅检查正式版 · aocces/fluxtie-next"
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(BentoTileShape)
            .background(colors.card)
            .border(width = 1.dp, brush = bentoRimBrush(), shape = BentoTileShape),
    ) {
        SettingRow(
            icon = Icons.Rounded.SystemUpdateAlt,
            title = stringResource(R.string.title_check_update),
            summary = updateSummary,
            onClick = onCheckUpdate,
            enabled = !isBusy,
            iconBackground = Color(0xFF3482FF),
            trailing = if (isBusy) {
                {
                    CircularProgressIndicator(
                        color = colors.primary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp),
                    )
                }
            } else null,
        )
        Divider(
            thickness = 0.5.dp,
            color = colors.divider.copy(alpha = if (colors.isNightMode) 0.42f else 0.6f),
            modifier = Modifier.padding(start = if (isPrism) 54.dp else 60.dp, end = 16.dp),
        )
        AboutCompactListRow(
            icon = Icons.Rounded.Report,
            title = "问题与反馈",
            summary = "aocces/fluxtie-next · GitHub Issues",
            onClick = onIssueClick,
            iconBackground = Color(0xFFFA382E),
        )
    }
}

@Composable
private fun AboutCompactListRow(
    icon: ImageVector? = null,
    avatarRes: Int? = null,
    title: String,
    summary: String,
    onClick: () -> Unit,
    iconBackground: Color = ExtendedTheme.colors.primary,
) {
    SettingRow(
        icon = icon,
        title = title,
        summary = summary,
        onClick = onClick,
        iconBackground = iconBackground,
        leadingContent = if (avatarRes != null) {
            {
                Image(
                    painter = painterResource(id = avatarRes),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape),
                )
            }
        } else null,
    )
}
