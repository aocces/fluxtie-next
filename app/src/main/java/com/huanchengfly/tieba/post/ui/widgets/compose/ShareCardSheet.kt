package com.huanchengfly.tieba.post.ui.widgets.compose

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.core.content.FileProvider
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Divider
import androidx.activity.compose.BackHandler
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetState
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.ModeComment
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import androidx.compose.ui.text.style.TextAlign
import com.huanchengfly.tieba.post.findActivity
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.utils.DateTimeUtils
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.TiebaLiteTheme
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

/** 分享卡片数据：所有数字均来自现有模型，不使用伪造的收藏次数。 */
data class ShareCardRequest(
    val threadId: Long,
    val title: String,
    val bodyText: String,
    val authorDisplayName: String,
    val authorHandle: String,
    val authorPortraitUrl: String,
    val forumName: String,
    val replyNum: Long,
    val shareNum: Long,
    val agreeNum: Long,
    val viewNum: Long,
    val coverUrl: String? = null,
    val timeSec: Long = 0L,
)

object ShareCardSheetController {
    var request by mutableStateOf<ShareCardRequest?>(null)
        private set

    fun show(request: ShareCardRequest) {
        this.request = request
    }

    fun dismiss() {
        this.request = null
    }
}

/**
 * 参考 X「分享生成卡片」底部面板：
 * 大圆角 Sheet + 浅灰预览框内嵌白底帖子卡片（右上角无 logo/标识）+ 保存到相册 / 复制到剪贴板。
 * 通过根部单一 Host 渲染，避免每个列表项各挂一套 BottomSheet。
 */
@OptIn(ExperimentalMaterialApi::class)
@Composable
fun ShareCardSheetHost(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val target = ShareCardSheetController.request
    var renderedRequest by remember { mutableStateOf<ShareCardRequest?>(null) }
    var busyAction by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(target) {
        if (target != null) renderedRequest = target
    }

    val isPrism = com.huanchengfly.tieba.post.ui.common.theme.compose.LocalUiThemeStyle.current ==
        com.huanchengfly.tieba.post.ui.common.theme.compose.UiThemeStyle.Prism

    val onSave: () -> Unit = save@{
        if (busyAction != null) return@save
        busyAction = "save"
        scope.launch {
            val data = renderedRequest ?: target
            val bitmap = if (data != null) runCatching { captureArtworkBitmap(context, data) }.getOrNull() else null
            if (bitmap == null) {
                busyAction = null
                context.toastShort("卡片尚未渲染完成，请稍后再试")
                return@launch
            }
            val ok = withContext(Dispatchers.IO) { saveCardToGallery(context, bitmap) }
            busyAction = null
            if (ok) {
                context.toastShort("已保存到相册 Pictures/FluxTie")
                ShareCardSheetController.dismiss()
            } else {
                context.toastShort("保存失败，请检查存储权限")
            }
        }
    }
    val onCopy: () -> Unit = copy@{
        if (busyAction != null) return@copy
        busyAction = "copy"
        scope.launch {
            val data = renderedRequest ?: target
            val bitmap = if (data != null) runCatching { captureArtworkBitmap(context, data) }.getOrNull() else null
            if (bitmap == null) {
                busyAction = null
                context.toastShort("卡片尚未渲染完成，请稍后再试")
                return@launch
            }
            val ok = withContext(Dispatchers.IO) { copyCardToClipboard(context, bitmap) }
            busyAction = null
            if (ok) {
                context.toastShort("已复制图片到剪贴板（支持的应用内长按粘贴）")
            } else {
                context.toastShort("复制图片失败")
            }
        }
    }

    if (!isPrism) {
        // MiUIX：原生 HyperOS 底部弹窗，自带把手、全展开高度、返回键与遮罩点击关闭
        content()
        top.yukonga.miuix.kmp.window.WindowBottomSheet(
            show = target != null,
            title = "分享卡片",
            onDismissRequest = { ShareCardSheetController.dismiss() },
            onDismissFinished = {
                renderedRequest = null
                busyAction = null
            },
            backgroundColor = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.surfaceContainer,
            insideMargin = DpSize(0.dp, 0.dp),
            defaultWindowInsetsPadding = false,
        ) {
            val data = renderedRequest
            if (data != null) {
                ShareCardSheetContent(
                    data = data,
                    busyAction = busyAction,
                    onSaveToAlbum = onSave,
                    onCopyToClipboard = onCopy,
                    showHandle = false,
                )
            }
        }
    } else {
        val rawDensity = LocalDensity.current.density
        val stableSheetDensity = remember(rawDensity) { Density(rawDensity, 1f) }
        val sheetState = remember(stableSheetDensity) {
            ModalBottomSheetState(
                ModalBottomSheetValue.Hidden,
                stableSheetDensity,
                { it != ModalBottomSheetValue.HalfExpanded },
                androidx.compose.animation.core.spring(dampingRatio = 1f, stiffness = 480f),
                true,
            )
        }

        LaunchedEffect(target) {
            if (target != null) {
                renderedRequest = target
                sheetState.show()
            } else if (renderedRequest != null) {
                runCatching { sheetState.hide() }
                renderedRequest = null
            }
        }
        LaunchedEffect(sheetState) {
            snapshotFlow { sheetState.currentValue }.collect { value ->
                if (value == ModalBottomSheetValue.Hidden && ShareCardSheetController.request != null) {
                    ShareCardSheetController.dismiss()
                }
            }
        }

        ModalBottomSheetLayout(
            sheetState = sheetState,
            modifier = modifier,
            sheetShape = RoundedCornerShape(24.dp, 24.dp),
            sheetBackgroundColor = ExtendedTheme.colors.card,
            scrimColor = Color.Black.copy(alpha = 0.42f),
            sheetContent = {
                val data = renderedRequest
                if (data != null) {
                    BackHandler { ShareCardSheetController.dismiss() }
                    ShareCardSheetContent(
                        data = data,
                        busyAction = busyAction,
                        onSaveToAlbum = onSave,
                        onCopyToClipboard = onCopy,
                        showHandle = true,
                    )
                }
            },
            content = content,
        )
    }
}

/**
 * 离屏 ComposeView 软件绘制导出：独立以固定像素宽度测量整张卡片（不受预览滚动视口/屏幕裁剪影响），
 * 挂到窗口内用 alpha=0 隐藏（对用户不可见、正常走 Compose 组合与 Sketch 图片加载），
 * 最后通过 View.draw(Canvas) 输出不透明 ARGB_8888 Bitmap（软件 Canvas 不受 View.alpha=0 影响）。
 */
private suspend fun captureArtworkBitmap(context: Context, data: ShareCardRequest): Bitmap? {
    val activity = context.findActivity() ?: return null
    val density = context.resources.displayMetrics.density
    val widthPx = (context.resources.displayMetrics.widthPixels - 40f * density)
        .toInt()
        .coerceIn(760, 1440)
    return withContext(Dispatchers.Main) {
        var composeView: ComposeView? = null
        try {
            val parent = activity.window.decorView.findViewById<ViewGroup>(android.R.id.content)
                ?: return@withContext null
            val view = ComposeView(context)
            view.alpha = 0f
            view.visibility = View.VISIBLE
            composeView = view
            view.setContent {
                TiebaLiteTheme {
                    ShareCardArtworkPlain(data = data)
                }
            }
            parent.addView(
                view,
                FrameLayout.LayoutParams(widthPx, ViewGroup.LayoutParams.WRAP_CONTENT)
            )
            // 预留足够时间给头像、封面图与表情完成加载与状态合并
            delay(1500)
            view.measure(
                View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
            )
            var heightPx = view.measuredHeight
            if (heightPx <= 0) return@withContext null
            view.layoutParams = view.layoutParams.apply { height = heightPx }
            view.measure(
                View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(heightPx, View.MeasureSpec.EXACTLY),
            )
            view.layout(0, 0, widthPx, heightPx)
            withFrameNanos { }
            withFrameNanos { }
            // 二次确认图片加载后高度稳定，再重测一次确保完整无裁切
            view.measure(
                View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
            )
            heightPx = view.measuredHeight
            if (heightPx <= 0) return@withContext null
            view.layoutParams = view.layoutParams.apply { height = heightPx }
            view.measure(
                View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(heightPx, View.MeasureSpec.EXACTLY),
            )
            view.layout(0, 0, widthPx, heightPx)
            withFrameNanos { }
            val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
            view.draw(android.graphics.Canvas(bitmap))
            bitmap
        } catch (t: Throwable) {
            android.util.Log.e("ShareCardSheet", "captureArtworkBitmap failed", t)
            null
        } finally {
            composeView?.let { v ->
                runCatching { (v.parent as? ViewGroup)?.removeView(v) }
            }
        }
    }
}

@Composable
private fun ShareCardSheetContent(
    data: ShareCardRequest,
    busyAction: String?,
    onSaveToAlbum: () -> Unit,
    onCopyToClipboard: () -> Unit,
    showHandle: Boolean = false,
) {
    val isPrism = com.huanchengfly.tieba.post.ui.common.theme.compose.LocalUiThemeStyle.current ==
        com.huanchengfly.tieba.post.ui.common.theme.compose.UiThemeStyle.Prism
    val isNight = ExtendedTheme.colors.isNightMode
    val screenHeightDp = LocalConfiguration.current.screenHeightDp
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = (screenHeightDp * 0.8f).dp)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp).padding(bottom = 12.dp),
    ) {
        if (showHandle) {
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(ExtendedTheme.colors.divider)
                    .align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // 圆角预览衬底：有界高度内可滚动查看完整卡片，下方保存/复制按钮始终固定在屏幕内
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .clip(RoundedCornerShape(if (isPrism) 22.dp else 26.dp))
                .background(
                    if (isNight) ExtendedTheme.colors.floorCard
                    else if (isPrism) ExtendedTheme.colors.chip
                    else Color(0xFFF1F2F5)
                )
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            ShareCardArtworkPlain(
                data = data,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(if (isPrism) 22.dp else 16.dp))
                .background(
                    if (isPrism) ExtendedTheme.colors.floorCard
                    else ExtendedTheme.colors.background
                ),
        ) {
            // 保存到相册
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onSaveToAlbum,
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = null,
                    tint = ExtendedTheme.colors.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = if (busyAction == "save") "正在保存…" else "保存到相册",
                    fontSize = 16.sp,
                    color = ExtendedTheme.colors.text,
                    fontWeight = FontWeight.Medium,
                )
            }
            Divider(
                color = ExtendedTheme.colors.divider.copy(alpha = 0.6f),
                thickness = 0.5.dp,
                modifier = Modifier.padding(start = 56.dp),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onCopyToClipboard,
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = null,
                    tint = ExtendedTheme.colors.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = if (busyAction == "copy") "正在生成…" else "复制到剪贴板",
                    fontSize = 16.sp,
                    color = ExtendedTheme.colors.text,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun ShareCardArtworkPlain(
    data: ShareCardRequest,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val textDark = Color(0xFF17191C)
    val textGrey = Color(0xFF6B7480)
    val iconGrey = Color(0xFF4B5563)
    val handle = data.authorHandle.ifBlank { data.authorDisplayName }.let { if (it.startsWith("@")) it.removePrefix("@") else it }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Avatar(
                data = data.authorPortraitUrl,
                size = 44.dp,
                contentDescription = null,
                shape = RoundedCornerShape(12.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = data.authorDisplayName.ifBlank { handle },
                    fontSize = 17.sp,
                    lineHeight = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = textDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (handle.isNotBlank()) {
                    Text(
                        text = "@$handle",
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = textGrey,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            val timeText = remember(data.timeSec) {
                if (data.timeSec <= 0L) "" else runCatching {
                    DateTimeUtils.getPostTimeString(context, data.timeSec.toString())
                }.getOrDefault("")
            }
            if (timeText.isNotBlank()) {
                Text(
                    text = timeText,
                    fontSize = 12.sp,
                    color = textGrey,
                    maxLines = 1,
                )
            }
        }

        val body = data.bodyText.ifBlank { data.title }
        if (data.title.isNotBlank() && data.bodyText.isNotBlank()) {
            Text(
                text = data.title,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Bold,
                color = textDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (body.isNotBlank()) {
            // 分享卡片宿主挂在 NavHost 之外，使用不依赖 LocalNavigator 的 EmoticonText 渲染贴吧表情/贴纸。
            EmoticonText(
                text = body.take(200),
                color = textDark,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (!data.coverUrl.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF3F4F6)),
            ) {
                NetworkImage(
                    imageUri = data.coverUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        Divider(color = Color(0xFFF0F1F3), thickness = 1.dp, modifier = Modifier.padding(top = 4.dp))

        // 参考 X 原生分享卡片的底部操作栏：只保留评论 / 转发 / 点赞，不放收藏与热度
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CardStatItem(Icons.Rounded.ModeComment, data.replyNum, iconGrey, Modifier.weight(1f))
            CardStatItem(Icons.Rounded.Repeat, data.shareNum, iconGrey, Modifier.weight(1f))
            CardStatItem(Icons.Rounded.FavoriteBorder, data.agreeNum, iconGrey, Modifier.weight(1f))
        }
    }
}

@Composable
private fun CardStatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Long,
    color: Color,
    modifier: Modifier = Modifier,
    hideZero: Boolean = false,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(21.dp))
        if (!hideZero) {
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = if (count > 0) count.getShortNumString() else "0",
                fontSize = 13.sp,
                color = color,
                maxLines = 1,
            )
        }
    }
}

private fun saveCardToGallery(context: Context, bitmap: Bitmap): Boolean {
    return runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val fileName = "FluxTie_${System.currentTimeMillis()}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + File.separator + "FluxTie"
                )
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val cr = context.contentResolver
            val uri: Uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return false
            try {
                cr.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                } ?: return false
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                cr.update(uri, values, null, null)
                true
            } catch (t: Throwable) {
                cr.delete(uri, null, null)
                false
            }
        } else {
            val dir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                "FluxTie"
            )
            if (!dir.exists() && !dir.mkdirs()) return false
            val outFile = File(dir, "FluxTie_${System.currentTimeMillis()}.png")
            FileOutputStream(outFile).use { out: OutputStream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                out.flush()
            }
            context.sendBroadcast(
                Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(outFile))
            )
            true
        }
    }.getOrDefault(false)
}

private fun copyCardToClipboard(context: Context, bitmap: Bitmap): Boolean {
    return runCatching {
        val dir = File(context.cacheDir, ".shareTemp").apply { if (!exists()) mkdirs() }
        val file = File(dir, "share_card_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            out.flush()
        }
        val uri = FileProvider.getUriForFile(
            context,
            context.packageName + ".share.FileProvider",
            file,
        )
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newUri(context.contentResolver, "FluxTie 帖子卡片", uri)
        clipboard.setPrimaryClip(clip)
        true
    }.getOrDefault(false)
}
