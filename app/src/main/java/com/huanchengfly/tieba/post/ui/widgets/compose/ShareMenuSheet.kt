package com.huanchengfly.tieba.post.ui.widgets.compose

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.LocalUiThemeStyle
import com.huanchengfly.tieba.post.ui.common.theme.compose.UiThemeStyle
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowBottomSheet

/** 分享入口控制器：点击帖子分享后弹出双主题适配的分享菜单（含社交应用与生成分享卡片）。 */
object ShareMenuController {
    var request by mutableStateOf<ShareCardRequest?>(null)
        private set

    fun show(request: ShareCardRequest) {
        this.request = request
    }

    fun dismiss() {
        this.request = null
    }
}

private data class SocialPackageSpec(
    val packageNames: List<String>,
    val preferredLabel: String? = null,
    val preferredActivities: List<String> = emptyList(),
    val excludedActivities: List<String> = emptyList(),
)

/** 常见社交/社区软件优先顺序：保证用户装了的社交软件一定排在最前，不被系统工具挤掉。 */
private val socialPackageSpecs = listOf(
    SocialPackageSpec(
        packageNames = listOf("com.tencent.mm"),
        preferredLabel = "微信",
        preferredActivities = listOf(
            "com.tencent.mm.ui.tools.ShareImgUI",
            "com.tencent.mm.ui.tools.ShareToContactUI",
        ),
    ),
    SocialPackageSpec(
        packageNames = listOf("com.tencent.mobileqq"),
        preferredLabel = "QQ",
        preferredActivities = listOf("com.tencent.mobileqq.activity.JumpActivity"),
        excludedActivities = listOf("qfileJumpActivity", "QfavJumpActivity"),
    ),
    SocialPackageSpec(
        packageNames = listOf("com.zhihu.android"),
        preferredLabel = "知乎",
        preferredActivities = listOf(
            "com.zhihu.android.app.ui.activity.share.ShareToFeedActivity",
            "com.zhihu.android.app.ui.activity.share.ShareToMessageActivity",
        ),
    ),
    SocialPackageSpec(
        packageNames = listOf("org.telegram.messenger", "org.telegram.group"),
        preferredLabel = "Telegram",
        preferredActivities = listOf("org.telegram.ui.LaunchActivity"),
    ),
    SocialPackageSpec(
        packageNames = listOf("com.sina.weibo"),
        preferredLabel = "微博",
    ),
    SocialPackageSpec(
        packageNames = listOf("com.xingin.xhs"),
        preferredLabel = "小红书",
    ),
    SocialPackageSpec(
        packageNames = listOf("com.coolapk.market"),
        preferredLabel = "酷安",
    ),
)

private data class ShareTarget(
    val label: String,
    val packageName: String,
    val className: String,
    val iconBitmap: Bitmap?,
)

@Composable
private fun rememberSocialTargets(): List<ShareTarget> {
    val context = LocalContext.current
    return remember {
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply { type = "text/plain" }
            val pm = context.packageManager
            @Suppress("DEPRECATION")
            val all = (
                pm.queryIntentActivities(intent, 0) +
                    pm.queryIntentActivities(intent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)
                ).distinctBy { "${it.activityInfo.packageName}/${it.activityInfo.name}" }

            socialPackageSpecs.mapNotNull { spec ->
                val candidates = all.filter { info ->
                    val pkg = info.activityInfo.packageName
                    pkg in spec.packageNames && spec.excludedActivities.none { ex ->
                        info.activityInfo.name.endsWith(ex)
                    }
                }
                if (candidates.isEmpty()) return@mapNotNull null
                val chosen: ResolveInfo = spec.preferredActivities
                    .firstNotNullOfOrNull { preferred ->
                        candidates.firstOrNull { it.activityInfo.name == preferred }
                            ?: candidates.firstOrNull { it.activityInfo.name.endsWith(preferred.substringAfterLast('.')) }
                    }
                    ?: candidates.first()
                ShareTarget(
                    label = spec.preferredLabel
                        ?: chosen.loadLabel(pm).toString(),
                    packageName = chosen.activityInfo.packageName,
                    className = chosen.activityInfo.name,
                    iconBitmap = runCatching {
                        chosen.loadIcon(pm).toBitmap(120, 120)
                    }.getOrNull(),
                )
            }
        }.getOrDefault(emptyList())
    }
}

@Composable
fun ShareMenuSheetHost(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val isPrism = LocalUiThemeStyle.current == UiThemeStyle.Prism
    val request = ShareMenuController.request
    val targets = rememberSocialTargets()

    val launchShare: (ShareTarget) -> Unit = shareTarget@ { target ->
        val data = request ?: return@shareTarget
        val shareText = data.toShareText()
        ShareMenuController.dismiss()
        val explicit = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            component = ComponentName(target.packageName, target.className)
            putExtra(Intent.EXTRA_TEXT, shareText)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(explicit) }
            .recoverCatching {
                context.startActivity(
                    Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        setPackage(target.packageName)
                        putExtra(Intent.EXTRA_TEXT, shareText)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }
            .onFailure { context.toastShort("无法打开 ${target.label}") }
    }

    val openMoreApps: () -> Unit = openMore@ {
        val data = request ?: return@openMore
        val shareText = data.toShareText()
        ShareMenuController.dismiss()
        runCatching {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            context.startActivity(Intent.createChooser(send, "分享到").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure { context.toastShort("未找到可用分享应用") }
    }

    val onGenerateCard: () -> Unit = onCard@{
        val data = request ?: return@onCard
        ShareMenuController.dismiss()
        ShareCardSheetController.show(data)
    }

    val onCopyLink: () -> Unit = onCopy@{
        val data = request ?: return@onCopy
        ShareMenuController.dismiss()
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("FluxTie 帖子链接", data.toShareText()))
        context.toastShort("链接已复制")
    }

    if (!isPrism) {
        // ---- MiUIX：原生 WindowBottomSheet（HyperOS 把手、圆角与开合动画） ----
        WindowBottomSheet(
            show = request != null,
            title = "分享到",
            onDismissRequest = { ShareMenuController.dismiss() },
            backgroundColor = MiuixTheme.colorScheme.surface,
            insideMargin = DpSize(16.dp, 0.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                ShareTargetsGrid(
                    targets = targets,
                    iconCorner = 14.dp,
                    labelColor = MiuixTheme.colorScheme.onSurface,
                    boxBackground = null,
                    showMore = true,
                    onTargetClick = launchShare,
                    onMoreClick = openMoreApps,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MiuixTheme.colorScheme.surfaceContainer),
                ) {
                    MiUixShareActionRow(
                        icon = Icons.Rounded.Image,
                        text = "生成分享卡片",
                        onClick = onGenerateCard,
                    )
                    Divider(
                        color = MiuixTheme.colorScheme.dividerLine,
                        thickness = 0.5.dp,
                        modifier = Modifier.padding(start = 56.dp),
                    )
                    MiUixShareActionRow(
                        icon = Icons.Rounded.ContentCopy,
                        text = "复制链接",
                        onClick = onCopyLink,
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    } else {
        // ---- Prism：Prism 纸面圆角弹窗 + 方块容器图标 + 分组操作区 ----
        val dialogState = rememberDialogState()
        LaunchedEffectShareDialog(dialogState, request != null)
        Dialog(
            dialogState = dialogState,
            onDismiss = { ShareMenuController.dismiss() },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "分享到",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ExtendedTheme.colors.text,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "关闭",
                        tint = ExtendedTheme.colors.textSecondary,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .clickable { ShareMenuController.dismiss() },
                    )
                }
            },
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Spacer(modifier = Modifier.height(6.dp))
                ShareTargetsGrid(
                    targets = targets,
                    iconCorner = 16.dp,
                    labelColor = ExtendedTheme.colors.text,
                    boxBackground = ExtendedTheme.colors.chip,
                    showMore = true,
                    onTargetClick = launchShare,
                    onMoreClick = openMoreApps,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(ExtendedTheme.colors.chip.copy(alpha = 0.6f)),
                ) {
                    PrismShareActionRow(
                        icon = Icons.Rounded.Image,
                        text = "生成分享卡片",
                        onClick = onGenerateCard,
                    )
                    PrismShareActionRow(
                        icon = Icons.Rounded.ContentCopy,
                        text = "复制链接",
                        onClick = onCopyLink,
                    )
                }
            }
        }
    }

    content()
}

@Composable
private fun LaunchedEffectShareDialog(dialogState: DialogState, visible: Boolean) {
    androidx.compose.runtime.LaunchedEffect(visible) {
        if (visible) dialogState.show() else dialogState.show = false
    }
}

@Composable
private fun ShareTargetsGrid(
    targets: List<ShareTarget>,
    iconCorner: androidx.compose.ui.unit.Dp,
    labelColor: Color,
    boxBackground: Color?,
    showMore: Boolean,
    onTargetClick: (ShareTarget) -> Unit,
    onMoreClick: () -> Unit,
) {
    val columns = 4
    val itemsCount = targets.size + if (showMore) 1 else 0
    val rows = (itemsCount + columns - 1) / columns

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        for (row in 0 until rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                for (col in 0 until columns) {
                    val index = row * columns + col
                    Box(modifier = Modifier.weight(1f)) {
                        when {
                            index < targets.size -> {
                                val target = targets[index]
                                ShareTargetCell(
                                    label = target.label,
                                    iconBitmap = target.iconBitmap,
                                    iconCorner = iconCorner,
                                    labelColor = labelColor,
                                    boxBackground = boxBackground,
                                    onClick = { onTargetClick(target) },
                                )
                            }
                            index == targets.size && showMore -> {
                                ShareMoreCell(
                                    iconCorner = iconCorner,
                                    labelColor = labelColor,
                                    boxBackground = boxBackground,
                                    onClick = onMoreClick,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShareTargetCell(
    label: String,
    iconBitmap: Bitmap?,
    iconCorner: androidx.compose.ui.unit.Dp,
    labelColor: Color,
    boxBackground: Color?,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .then(
                    if (boxBackground != null) {
                        Modifier.clip(RoundedCornerShape(iconCorner)).background(boxBackground).padding(6.dp)
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap.asImageBitmap(),
                    contentDescription = label,
                    modifier = Modifier
                        .size(if (boxBackground != null) 40.dp else 48.dp)
                        .clip(RoundedCornerShape(iconCorner)),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(iconCorner))
                        .background(labelColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = label.take(1), color = labelColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = labelColor,
            maxLines = 1,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ShareMoreCell(
    iconCorner: androidx.compose.ui.unit.Dp,
    labelColor: Color,
    boxBackground: Color?,
    onClick: () -> Unit,
) {
    val tint = if (boxBackground != null) ExtendedTheme.colors.primary else MiuixTheme.colorScheme.primary
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(iconCorner))
                .background(boxBackground ?: tint.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = "更多应用",
                tint = tint,
                modifier = Modifier.size(26.dp),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "更多应用",
            fontSize = 12.sp,
            color = labelColor,
            maxLines = 1,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun MiUixShareActionRow(icon: ImageVector, text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(MiuixTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MiuixTheme.colorScheme.onPrimary,
                modifier = Modifier.size(19.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            fontSize = 16.sp,
            color = MiuixTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun PrismShareActionRow(icon: ImageVector, text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ExtendedTheme.colors.primary,
            modifier = Modifier.size(23.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = text,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Medium,
            color = ExtendedTheme.colors.text,
        )
    }
}

private fun ShareCardRequest.toShareText(): String = buildString {
    val title = title.ifBlank { bodyText.take(40) }
    if (title.isNotBlank()) append("「$title」\n")
    append("https://tieba.baidu.com/p/$threadId")
}
