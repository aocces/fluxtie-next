package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.ModeComment
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.api.models.ThreadBean
import com.huanchengfly.tieba.post.api.models.protos.Media
import com.huanchengfly.tieba.post.api.models.protos.PostInfoList
import com.huanchengfly.tieba.post.api.models.protos.ThreadInfo
import com.huanchengfly.tieba.post.api.models.protos.abstractText
import com.huanchengfly.tieba.post.models.PhotoViewData
import com.huanchengfly.tieba.post.models.database.LocalFavoriteThread
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.utils.getPhotoViewData
import com.huanchengfly.tieba.post.utils.DateTimeUtils
import com.huanchengfly.tieba.post.utils.ImageUtil
import com.huanchengfly.tieba.post.utils.LocalFavoriteManager
import com.huanchengfly.tieba.post.utils.LocalFeedHiddenStore
import com.huanchengfly.tieba.post.utils.StringUtil
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import com.huanchengfly.tieba.post.utils.EmoticonUtil.emoticonString
import com.huanchengfly.tieba.post.arch.ImmutableHolder
import kotlinx.collections.immutable.persistentListOf

data class XFeedCardModel(
    val threadId: Long,
    val firstPostId: Long,
    val title: String,
    val abstractText: String,
    val showTitle: Boolean,
    val isGood: Boolean,
    val authorUid: Long,
    val authorName: String,
    val authorNickname: String,
    val authorPortraitUrl: String,
    val authorPortrait: String = "",
    val isVerified: Boolean,
    val initiallyFollowed: Boolean,
    val forumId: Long,
    val forumName: String,
    val timeSec: Int,
    val replyNum: Long,
    val agreeNum: Long,
    val shareNum: Long,
    val viewNum: Long,
    val agreed: Boolean,
    val canAgree: Boolean,
    val coverUrl: String?,
    val mediaCount: Int,
    val badgeLabel: String?,
    val dislikeIds: String? = null,
    val dislikeExtra: String? = null,
)

@Composable
internal fun rememberIsLocallyHidden(threadId: Long, authorUid: Long): Boolean {
    val context = LocalContext.current
    LaunchedEffect(Unit) { LocalFeedHiddenStore.ensureLoaded(context) }
    val hiddenThreads by LocalFeedHiddenStore.hiddenThreadIds.collectAsState()
    val hiddenUsers by LocalFeedHiddenStore.hiddenAuthorUids.collectAsState()
    return threadId.toString() in hiddenThreads ||
        (authorUid > 0L && authorUid.toString() in hiddenUsers)
}

private fun mediaUrl(m: Media): String =
    ImageUtil.getUrl(App.INSTANCE, true, m.originPic, m.bigPic, m.dynamicPic, m.srcPic)

private fun isGifMedia(m: Media): Boolean =
    listOf(m.originPic, m.dynamicPic, m.srcPic).any {
        it.substringBefore('?').endsWith(".gif", ignoreCase = true)
    }

@Composable
internal fun XFeedCardForThreadInfo(
    item: ImmutableHolder<ThreadInfo>,
    onClick: (ThreadInfo) -> Unit,
    onAgree: (ThreadInfo) -> Unit,
    onClickReply: (ThreadInfo) -> Unit,
    onClickUser: (com.huanchengfly.tieba.post.api.models.protos.User) -> Unit,
    onClickForum: (com.huanchengfly.tieba.post.api.models.protos.SimpleForum) -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = item.get()
    val context = LocalContext.current
    val model = remember(t, context) {
        val author = t.author
        val firstMedia = t.media.firstOrNull()
        val isGif = firstMedia?.let(::isGifMedia) ?: false
        val cover = when {
            t.videoInfo != null -> t.videoInfo.thumbnailUrl
            firstMedia != null -> mediaUrl(firstMedia)
            else -> null
        }
        val dislikeFirst = t.dislikeInfo.firstOrNull()
        XFeedCardModel(
            threadId = t.threadId,
            firstPostId = t.firstPostId,
            title = t.title,
            abstractText = t.abstractText,
            showTitle = t.isNoTitle != 1 && t.title.isNotBlank(),
            isGood = t.isGood == 1,
            authorUid = if (t.authorId > 0) t.authorId else (author?.id ?: 0L),
            authorName = author?.name.orEmpty(),
            authorNickname = author?.nameShow.orEmpty(),
            authorPortraitUrl = StringUtil.getAvatarUrl(author?.portrait.orEmpty()).orEmpty(),
            authorPortrait = author?.portrait.orEmpty(),
            isVerified = author?.is_verify == 1,
            initiallyFollowed = author?.has_concerned == 1,
            forumId = t.forumId,
            forumName = t.forumInfo?.name?.ifBlank { t.forumName } ?: t.forumName,
            timeSec = t.createTime.takeIf { it > 0 } ?: t.lastTimeInt,
            replyNum = t.replyNum.toLong(),
            agreeNum = t.agreeNum.toLong(),
            shareNum = t.shareNum,
            viewNum = t.viewNum.toLong(),
            agreed = t.agree?.hasAgree == 1,
            canAgree = t.firstPostId > 0L,
            coverUrl = cover,
            mediaCount = t.media.size,
            badgeLabel = if (t.videoInfo != null) "视频" else if (isGif) "GIF" else null,
            dislikeIds = dislikeFirst?.dislikeId?.toString(),
            dislikeExtra = dislikeFirst?.extra,
        )
    }
    val photoViewData: PhotoViewData? = remember(t) {
        if (t.media.isNotEmpty() && t.videoInfo == null) getPhotoViewData(t, 0) else null
    }
    XFeedCard(
        model = model,
        modifier = modifier,
        onClick = { onClick(t) },
        onAgree = { onAgree(t) },
        onReply = { onClickReply(t) },
        onClickUser = {
            val u = t.author
            if (u != null) onClickUser(u)
        },
        onClickForum = {
            val f = t.forumInfo ?: com.huanchengfly.tieba.post.api.models.protos.SimpleForum(
                id = t.forumId,
                name = t.forumName,
            )
            onClickForum(f)
        },
        localSnapshot = {
            LocalFavoriteThread(
                threadId = model.threadId,
                firstPostId = model.firstPostId,
                title = model.title,
                abstractText = model.abstractText,
                authorName = model.authorName,
                authorNickname = model.authorNickname,
                authorPortrait = model.authorPortraitUrl,
                authorUid = model.authorUid,
                forumName = model.forumName,
                forumId = model.forumId,
                coverUrl = model.coverUrl.orEmpty(),
                replyNum = model.replyNum,
                agreeNum = model.agreeNum,
                shareNum = model.shareNum,
                viewNum = model.viewNum,
            )
        },
        photoViewData = photoViewData,
    )
}

@Composable
internal fun XFeedCardForThreadBean(
    item: ImmutableHolder<ThreadBean>,
    onClick: (ThreadBean) -> Unit,
    onAgree: (ThreadBean) -> Unit,
    onClickReply: (ThreadBean) -> Unit,
    onClickUser: (id: Long) -> Unit,
    onClickForum: (name: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = item.get().threadInfo
    val model = remember(t) {
        val m = t.media.firstOrNull()
        val cover = m?.bigPic?.ifBlank { null } ?: m?.smallPic?.ifBlank { null }
        XFeedCardModel(
            threadId = t.threadId,
            firstPostId = t.firstPostId,
            title = t.title.orEmpty(),
            abstractText = t.abstractText,
            showTitle = t.title?.isNotBlank() == true,
            isGood = false,
            authorUid = t.userId,
            authorName = t.author.name.orEmpty(),
            authorNickname = t.author.nameShow.orEmpty(),
            authorPortraitUrl = StringUtil.getAvatarUrl(t.author.portrait).orEmpty(),
            authorPortrait = t.author.portrait.orEmpty(),
            isVerified = false,
            initiallyFollowed = false,
            forumId = t.forumId,
            forumName = t.forumName,
            timeSec = t.createTime.toInt(),
            replyNum = t.replyNum.toLong(),
            agreeNum = t.agreeNum.toLong(),
            shareNum = t.shareNum,
            viewNum = 0L,
            agreed = t.agree.hasAgree == 1,
            canAgree = t.firstPostId > 0L,
            coverUrl = cover,
            mediaCount = t.media.size,
            badgeLabel = if (m != null && cover?.endsWith(".gif") == true) "GIF" else null,
        )
    }
    XFeedCard(
        model = model,
        modifier = modifier,
        onClick = { onClick(item.get()) },
        onAgree = { onAgree(item.get()) },
        onReply = { onClickReply(item.get()) },
        onClickUser = { onClickUser(t.userId) },
        onClickForum = { onClickForum(t.forumName) },
        localSnapshot = {
            LocalFavoriteThread(
                threadId = model.threadId,
                firstPostId = model.firstPostId,
                title = model.title,
                abstractText = model.abstractText,
                authorName = model.authorName,
                authorNickname = model.authorNickname,
                authorPortrait = model.authorPortraitUrl,
                authorUid = model.authorUid,
                forumName = model.forumName,
                forumId = model.forumId,
                coverUrl = model.coverUrl.orEmpty(),
                replyNum = model.replyNum,
                agreeNum = model.agreeNum,
                shareNum = model.shareNum,
                viewNum = model.viewNum,
            )
        },
    )
}

@Composable
internal fun XFeedCardForPostInfoList(
    item: ImmutableHolder<PostInfoList>,
    onClick: (PostInfoList) -> Unit,
    onAgree: (PostInfoList) -> Unit,
    onClickReply: (PostInfoList) -> Unit,
    onClickUser: (id: Long) -> Unit,
    onClickForum: (name: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = item.get()
    val model = remember(t) {
        val firstMedia = t.media.firstOrNull()
        val isGif = firstMedia?.let(::isGifMedia) ?: false
        XFeedCardModel(
            threadId = t.thread_id,
            firstPostId = t.post_id,
            title = t.title,
            abstractText = t.abstractText,
            showTitle = t.is_ntitle != 1 && t.title.isNotBlank(),
            isGood = false,
            authorUid = t.user_id,
            authorName = t.user_name,
            authorNickname = t.name_show,
            authorPortraitUrl = StringUtil.getAvatarUrl(t.user_portrait).orEmpty(),
            authorPortrait = t.user_portrait.orEmpty(),
            isVerified = false,
            initiallyFollowed = false,
            forumId = t.forum_id,
            forumName = t.forum_name,
            timeSec = t.create_time,
            replyNum = t.reply_num.toLong(),
            agreeNum = t.agree_num.toLong(),
            shareNum = t.share_num.toLong(),
            viewNum = t.view_num.toLong(),
            agreed = t.agree?.hasAgree == 1,
            canAgree = t.post_id > 0L,
            coverUrl = if (t.video_info != null) t.video_info.thumbnailUrl else firstMedia?.let(::mediaUrl),
            mediaCount = t.media.size,
            badgeLabel = if (t.video_info != null) "视频" else if (isGif) "GIF" else null,
        )
    }
    XFeedCard(
        model = model,
        modifier = modifier,
        onClick = { onClick(t) },
        onAgree = { onAgree(t) },
        onReply = { onClickReply(t) },
        onClickUser = { onClickUser(t.user_id) },
        onClickForum = { onClickForum(t.forum_name) },
        localSnapshot = {
            LocalFavoriteThread(
                threadId = model.threadId,
                firstPostId = model.firstPostId,
                title = model.title,
                abstractText = model.abstractText,
                authorName = model.authorName,
                authorNickname = model.authorNickname,
                authorPortrait = model.authorPortraitUrl,
                authorUid = model.authorUid,
                forumName = model.forumName,
                forumId = model.forumId,
                coverUrl = model.coverUrl.orEmpty(),
                replyNum = model.replyNum,
                agreeNum = model.agreeNum,
                shareNum = model.shareNum,
                viewNum = model.viewNum,
            )
        },
    )
}

/**
 * X 风格信息流卡片：左列方图圆角小头像 + 右列缩进内容区
 * （昵称/认证/@ID·时间/⋮ 单行、标题正文+#话题蓝色高亮、大圆角媒体+GIF/视频角标、底部 6 格等分操作行）。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun XFeedCard(
    model: XFeedCardModel,
    onClick: () -> Unit,
    onAgree: () -> Unit,
    onReply: () -> Unit,
    onClickUser: () -> Unit,
    onClickForum: () -> Unit,
    localSnapshot: () -> LocalFavoriteThread,
    modifier: Modifier = Modifier,
    photoViewData: PhotoViewData? = null,
) {
    if (rememberIsLocallyHidden(model.threadId, model.authorUid)) {
        Spacer(modifier = Modifier.fillMaxWidth().height(0.dp))
        return
    }

    val context = LocalContext.current
    val favoriteIds by LocalFavoriteManager.favoriteIds.collectAsState()
    val isLocalFav = model.threadId in favoriteIds
    val primary = ExtendedTheme.colors.primary
    // X 卡片操作栏为固定中性墨色，不跟随全局主题色变化
    val actionInk = Color(0xFF17191C)
    val timeDetailDialogState = rememberDialogState()
    var fullTimeText by remember { mutableStateOf("") }
    AlertDialog(
        dialogState = timeDetailDialogState,
        confirmText = "确定",
        title = { Text(text = "发布时间") },
        content = {
            Text(
                text = fullTimeText,
                fontSize = 16.sp,
                color = ExtendedTheme.colors.text,
            )
        },
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(0.dp))
            .background(ExtendedTheme.colors.background)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClickUser,
                    )
            ) {
                Avatar(
                    data = model.authorPortraitUrl,
                    size = 40.dp,
                    contentDescription = null,
                    shape = RoundedCornerShape(10.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                // 首行：左侧昵称+时间紧凑排列（左侧整体 weight(1f)），⋮ 作为固定非权重子项钉在最右卡片边缘
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val timeText = remember(model.timeSec) {
                            runCatching {
                                DateTimeUtils.getPostTimeString(model.timeSec.toLong())
                            }.getOrDefault("")
                        }
                        val handleAndTime = buildString {
                            if (model.authorName.isNotBlank()) append("@${model.authorName}")
                            if (timeText.isNotBlank()) {
                                if (isNotEmpty()) append(" · ")
                                append(timeText)
                            }
                        }
                        Text(
                            text = model.authorNickname.ifBlank { model.authorName }.ifBlank { "匿名用户" },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = ExtendedTheme.colors.text,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (model.isVerified) {
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                        if (handleAndTime.isNotBlank()) {
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = handleAndTime,
                                fontSize = 12.sp,
                                color = ExtendedTheme.colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .widthIn(max = 215.dp)
                                    .combinedClickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = onClick,
                                        onLongClick = {
                                            fullTimeText = runCatching {
                                                DateTimeUtils.getFullDateTimeString(model.timeSec.toLong())
                                            }.getOrDefault("")
                                            timeDetailDialogState.show()
                                        },
                                    ),
                            )
                        }
                    }
                    // 关注入口移至帖子详情页；信息流卡片首行仅保留最右三点菜单（固定 28dp 不被挤出）
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    ThreadActionSheetController.show(
                                        ThreadActionRequest(
                                            threadId = model.threadId,
                                            firstPostId = model.firstPostId,
                                            title = model.title,
                                            authorUid = model.authorUid,
                                            authorName = model.authorName,
                                            authorNickname = model.authorNickname,
                                            authorPortrait = model.authorPortrait,
                                            forumId = model.forumId,
                                            forumName = model.forumName,
                                            replyNum = model.replyNum,
                                            agreeNum = model.agreeNum,
                                            shareNum = model.shareNum,
                                            viewNum = model.viewNum,
                                            initiallyFollowed = model.initiallyFollowed,
                                            dislikeIds = model.dislikeIds,
                                            dislikeExtra = model.dislikeExtra,
                                        )
                                    )
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "更多",
                            tint = ExtendedTheme.colors.textSecondary,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }

                // 标题（保留精华/分类提示）+ 摘要正文（表情 + 蓝色话题标签）
                if (model.showTitle) {
                    val titleAnno = buildAnnotatedString {
                        if (model.isGood) {
                            withStyle(SpanStyle(color = primary)) { append("精华 ") }
                        }
                        append(model.title)
                    }
                    HighlightText(
                        text = titleAnno,
                        color = ExtendedTheme.colors.text,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 23.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (model.abstractText.isNotBlank()) {
                    val topicColor = primary
                    val base = model.abstractText.emoticonString
                    val bodyAnno = remember(base, topicColor) {
                        buildAnnotatedString {
                            append(base)
                            val topicRegex = Regex("#[\\u4e00-\\u9fa5A-Za-z0-9_·\\-]{1,28}")
                            topicRegex.findAll(base.text).forEach { m ->
                                addStyle(
                                    SpanStyle(color = topicColor),
                                    m.range.first,
                                    m.range.last + 1,
                                )
                            }
                        }
                    }
                    HighlightText(
                        text = bodyAnno,
                        color = ExtendedTheme.colors.text,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        maxLines = if (model.showTitle) 3 else 5,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // 大圆角媒体 + GIF / 视频角标
                val hideMedia by com.huanchengfly.tieba.post.rememberPreferenceAsState(
                    key = androidx.datastore.preferences.core.booleanPreferencesKey("hideMedia"),
                    defaultValue = false,
                )
                val cover = model.coverUrl
                if (!cover.isNullOrBlank() && !hideMedia) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(ExtendedTheme.colors.floorCard),
                    ) {
                        NetworkImage(
                            imageUri = cover,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            photoViewData = photoViewData,
                            contentScale = ContentScale.Crop,
                        )
                        if (model.badgeLabel != null) {
                            Text(
                                text = model.badgeLabel,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(10.dp)
                                    .background(Color(0xB3000000), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                // 底部 6 格操作：评论 / 转发 / 点赞 / 本地收藏 / 分享 / 浏览量
                // 图标与数字统一固定墨色；收藏、分享整体前移一格，浏览量挪到末尾
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    XActionSlot(
                        icon = Icons.Rounded.ModeComment,
                        count = model.replyNum,
                        tint = actionInk,
                        onClick = onReply,
                        contentDesc = "回复 ${model.replyNum}",
                    )
                    XActionSlot(
                        icon = Icons.Rounded.Repeat,
                        count = model.shareNum,
                        tint = actionInk,
                        onClick = { ShareMenuController.show(model.toShareRequest()) },
                        contentDesc = "转发 ${model.shareNum}",
                    )
                    XActionSlot(
                        icon = if (model.agreed) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        count = model.agreeNum,
                        tint = actionInk,
                        onClick = { if (model.canAgree) onAgree() },
                        contentDesc = "点赞 ${model.agreeNum}",
                    )
                    XActionSlot(
                        icon = if (isLocalFav) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        count = null,
                        tint = actionInk,
                        onClick = {
                            LocalFavoriteManager.requestToggle(context, localSnapshot)
                        },
                        contentDesc = if (isLocalFav) "取消本地收藏" else "本地收藏",
                    )
                    XActionSlot(
                        icon = Icons.Rounded.Share,
                        count = null,
                        tint = actionInk,
                        onClick = { ShareMenuController.show(model.toShareRequest()) },
                        contentDesc = "分享",
                    )
                    XActionSlot(
                        icon = Icons.Rounded.BarChart,
                        count = model.viewNum.takeIf { it > 0 },
                        tint = actionInk,
                        onClick = onClick,
                        contentDesc = "浏览量",
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Divider(
            color = ExtendedTheme.colors.divider.copy(alpha = 0.55f),
            thickness = 0.5.dp,
        )
    }
}

private fun XFeedCardModel.toShareRequest(): ShareCardRequest = ShareCardRequest(
    threadId = threadId,
    title = title.takeIf { showTitle }.orEmpty(),
    bodyText = abstractText,
    authorDisplayName = authorNickname.ifBlank { authorName },
    authorHandle = authorName,
    authorPortraitUrl = authorPortraitUrl,
    forumName = forumName,
    replyNum = replyNum,
    shareNum = shareNum,
    agreeNum = agreeNum,
    viewNum = viewNum,
    coverUrl = coverUrl,
    timeSec = timeSec.toLong(),
)

@Composable
private fun RowScope.XActionSlot(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Long?,
    tint: Color,
    onClick: () -> Unit,
    contentDesc: String,
) {
    Row(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(10.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = tint,
            modifier = Modifier.size(19.dp),
        )
        if (count != null) {
            Text(
                text = count.getShortNumString(),
                fontSize = 11.5.sp,
                color = tint,
                maxLines = 1,
            )
        }
    }
}
