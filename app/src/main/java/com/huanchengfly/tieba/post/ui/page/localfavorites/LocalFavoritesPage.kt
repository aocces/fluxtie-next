package com.huanchengfly.tieba.post.ui.page.localfavorites

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.models.database.LocalFavoriteThread
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.page.destinations.ThreadPageDestination
import com.huanchengfly.tieba.post.ui.page.settings.components.AppearanceCard
import com.huanchengfly.tieba.post.ui.page.settings.components.SettingsTopBar
import com.huanchengfly.tieba.post.ui.page.settings.components.settingsListContentPadding
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.NetworkImage
import com.huanchengfly.tieba.post.ui.widgets.compose.debounceClickable
import com.huanchengfly.tieba.post.utils.LocalFavoriteManager
import com.huanchengfly.tieba.post.toastShort
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Destination
@Composable
fun LocalFavoritesPage(
    navigator: DestinationsNavigator,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val items by remember { LocalFavoriteManager.itemsFlow }.collectAsState(initial = emptyList())

    MyScaffold(
        backgroundColor = Color.Transparent,
        topBar = {
            SettingsTopBar(
                title = "本地收藏",
                onBack = { navigator.navigateUp() },
            )
        },
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = settingsListContentPadding(),
        ) {
            item(key = "notice") {
                AppearanceCard {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = null,
                            tint = ExtendedTheme.colors.primary,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "只存本机，不跟贴吧账号同步；清除应用数据会丢失。",
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = ExtendedTheme.colors.textSecondary,
                        )
                    }
                }
            }

            if (items.isEmpty()) {
                item(key = "empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 80.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            LocalFavoriteEmptyArtwork()
                            Spacer(modifier = Modifier.height(18.dp))
                            Text(
                                text = "这里还空着\n用 X 卡片点一下书签就能存进来",
                                fontSize = 14.sp,
                                lineHeight = 22.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                color = ExtendedTheme.colors.textSecondary,
                            )
                        }
                    }
                }
            } else {
                items(items, key = { it.threadId }) { item ->
                    LocalFavoriteCard(
                        item = item,
                        onClick = { navigator.navigate(ThreadPageDestination(item.threadId)) },
                        onDelete = {
                            CoroutineScope(Dispatchers.IO).launch {
                                LocalFavoriteManager.remove(item.threadId)
                            }
                            context.toastShort("已从本地收藏移除")
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun LocalFavoriteCard(
    item: LocalFavoriteThread,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    AppearanceCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .debounceClickable(onClick = onClick)
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(
                    data = item.authorPortrait,
                    size = 32.dp,
                    contentDescription = null,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = item.authorNickname.ifBlank { item.authorName },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = ExtendedTheme.colors.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (item.forumName.isNotBlank()) {
                    Text(
                        text = "${item.forumName}吧",
                        fontSize = 12.sp,
                        color = ExtendedTheme.colors.textSecondary,
                        maxLines = 1,
                    )
                }
                Box(
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .debounceClickable(onClick = onDelete)
                        .padding(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "移除收藏",
                        tint = ExtendedTheme.colors.textSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (item.title.isNotBlank()) {
                Text(
                    text = item.title,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium,
                    color = ExtendedTheme.colors.text,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (item.abstractText.isNotBlank()) {
                Text(
                    text = item.abstractText,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = ExtendedTheme.colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            if (item.coverUrl.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(110.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ExtendedTheme.colors.floorCard),
                ) {
                    NetworkImage(
                        imageUri = item.coverUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

/** 原创空状态：书签丝带在纸卡上轻轻浮动，两颗光点交替呼吸。 */
@Composable
private fun LocalFavoriteEmptyArtwork() {
    val transition = rememberInfiniteTransition(label = "localFavEmpty")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "drift",
    )
    val glow by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow",
    )
    val primary = ExtendedTheme.colors.primary
    Canvas(modifier = Modifier.size(128.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f + (drift - 0.5f) * 10f
        val cardW = size.width * 0.62f
        val cardH = size.height * 0.72f
        drawRoundRect(
            color = Color(0xFFECEFF3),
            topLeft = Offset(cx - cardW / 2f, cy - cardH / 2f + 4f),
            size = androidx.compose.ui.geometry.Size(cardW, cardH),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f),
        )
        val ribbon = Path().apply {
            moveTo(cx + cardW * 0.24f, cy - cardH * 0.5f - 2f)
            lineTo(cx + cardW * 0.24f, cy + cardH * 0.30f)
            lineTo(cx + cardW * 0.06f, cy + cardH * 0.14f)
            lineTo(cx - cardW * 0.12f, cy + cardH * 0.30f)
            lineTo(cx - cardW * 0.12f, cy - cardH * 0.5f - 2f)
            close()
        }
        drawPath(path = ribbon, color = primary.copy(alpha = 0.78f))
        drawCircle(
            color = primary.copy(alpha = 0.22f + glow * 0.34f),
            radius = 4f,
            center = Offset(cx - cardW * 0.62f, cy - cardH * 0.40f),
        )
        drawCircle(
            color = primary.copy(alpha = 0.20f + (1f - glow) * 0.32f),
            radius = 3f,
            center = Offset(cx + cardW * 0.66f, cy + cardH * 0.28f),
        )
    }
}
