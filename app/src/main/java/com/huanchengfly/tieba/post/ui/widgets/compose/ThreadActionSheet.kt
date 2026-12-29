package com.huanchengfly.tieba.post.ui.widgets.compose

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.foundation.LocalIndication
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetState
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SpeakerNotesOff
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.LocalNavController
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.TiebaApi
import com.huanchengfly.tieba.post.api.models.PermissionListBean
import com.huanchengfly.tieba.post.models.database.Block
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.utils.BlockManager
import com.huanchengfly.tieba.post.utils.AccountUtil.LocalAccount
import com.huanchengfly.tieba.post.utils.LocalFeedHiddenStore
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import com.huanchengfly.tieba.post.utils.TiebaUtil
import com.ramcosta.composedestinations.utils.toDestinationsNavigator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class ThreadActionRequest(
    val threadId: Long,
    val firstPostId: Long,
    val title: String,
    val authorUid: Long,
    val authorName: String,
    val authorNickname: String,
    val authorPortrait: String,
    val forumId: Long,
    val forumName: String,
    val replyNum: Long,
    val agreeNum: Long,
    val shareNum: Long,
    val viewNum: Long,
    val initiallyFollowed: Boolean = false,
    /** 若来源提供了不感兴趣原因列表，可用于提交真实 submitDislike 反馈 */
    val dislikeIds: String? = null,
    val dislikeExtra: String? = null,
)

object ThreadActionSheetController {
    var request by mutableStateOf<ThreadActionRequest?>(null)
        private set

    fun show(request: ThreadActionRequest) {
        this.request = request
    }

    fun dismiss() {
        this.request = null
    }
}

/**
 * X 风格三点菜单底部面板（仅保留已确认可落地的功能项）：
 * - 关注 / 取消关注用户（followFlow / unfollowFlow，需登录）
 * - 隐藏 @用户（本地黑名单 BlockManager + 当前流即时隐藏）
 * - 隐藏对话（本机隐藏该帖；有 dislikeInfo 时同时提交真实不感兴趣反馈）
 * - 查看帖子互动（真实回复 / 点赞 / 分享 / 浏览量弹窗）
 * - 屏蔽 @用户（二次确认后调用服务端禁止互动 setUserBlackFlow + 本地隐藏）
 * - 举报帖子（TiebaUtil.reportPost 跳官方举报页）
 */
@OptIn(ExperimentalMaterialApi::class)
@Composable
fun ThreadActionSheetHost(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val navController = LocalNavController.current
    val scope = rememberCoroutineScope()
    val target = ThreadActionSheetController.request
    var rendered by remember { mutableStateOf<ThreadActionRequest?>(null) }
    var followed by remember { mutableStateOf(false) }
    var actionBusy by remember { mutableStateOf(false) }

    var statsData by remember { mutableStateOf<ThreadActionRequest?>(null) }
    var blockConfirmData by remember { mutableStateOf<ThreadActionRequest?>(null) }
    val statsDialogState = rememberDialogState()
    val blockDialogState = rememberDialogState()

    LaunchedEffect(statsData) {
        if (statsData != null) statsDialogState.show()
    }
    LaunchedEffect(blockConfirmData) {
        if (blockConfirmData != null) blockDialogState.show()
    }

    val rawDensity = LocalDensity.current.density
    val stableSheetDensity = remember(rawDensity) { Density(rawDensity, 1f) }
    val sheetState = remember(stableSheetDensity) {
        ModalBottomSheetState(
            ModalBottomSheetValue.Hidden,
            stableSheetDensity,
            { it != ModalBottomSheetValue.HalfExpanded },
            androidx.compose.animation.core.spring(dampingRatio = 1f, stiffness = 480f),
            false,
        )
    }

    LaunchedEffect(target) {
        if (target != null) {
            if (rendered?.threadId != target.threadId) {
                followed = target.initiallyFollowed
            }
            rendered = target
            sheetState.show()
        } else if (rendered != null) {
            runCatching { sheetState.hide() }
            rendered = null
        }
    }
    LaunchedEffect(sheetState) {
        snapshotFlow { sheetState.currentValue }.collect { value ->
            if (value == ModalBottomSheetValue.Hidden && ThreadActionSheetController.request != null) {
                ThreadActionSheetController.dismiss()
            }
        }
    }

    val displayName = { req: ThreadActionRequest -> req.authorNickname.ifBlank { req.authorName } }
    val account = LocalAccount.current

    ModalBottomSheetLayout(
        sheetState = sheetState,
        modifier = modifier,
        sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        sheetBackgroundColor = ExtendedTheme.colors.card,
        scrimColor = Color.Black.copy(alpha = 0.42f),
        sheetContent = {
            val req = rendered
            if (req != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(top = 12.dp, bottom = 16.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(ExtendedTheme.colors.divider)
                            .align(Alignment.CenterHorizontally)
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // 1. 关注 / 取消关注用户
                    ActionSheetItem(
                        icon = if (followed) Icons.Rounded.PersonRemove else Icons.Rounded.PersonAdd,
                        text = (if (followed) "取消关注 " else "关注 ") + displayName(req),
                    ) {
                        if (actionBusy) return@ActionSheetItem
                        if (!AccountUtil.isLoggedIn() || account == null) {
                            context.toastShort("请先登录后再关注用户")
                            return@ActionSheetItem
                        }
                        actionBusy = true
                        scope.launch {
                            val ok = runCatching {
                                val flow = if (followed) {
                                    TiebaApi.getInstance().unfollowFlow(req.authorPortrait, account.tbs)
                                } else {
                                    TiebaApi.getInstance().followFlow(req.authorPortrait, account.tbs)
                                }
                                flow.first()
                            }.isSuccess
                            actionBusy = false
                            if (ok) {
                                followed = !followed
                                context.toastShort(if (followed) "已关注" else "已取消关注")
                                ThreadActionSheetController.dismiss()
                            } else {
                                context.toastShort("操作失败，请稍后重试")
                            }
                        }
                    }

                    // 2. 隐藏 @用户（本地黑名单，不同步到贴吧官方）
                    ActionSheetItem(
                        icon = Icons.Rounded.VisibilityOff,
                        text = "隐藏 @${req.authorName}",
                    ) {
                        scope.launch {
                            LocalFeedHiddenStore.hideUser(context, req.authorUid)
                            runCatching {
                                BlockManager.addBlock(
                                    Block(
                                        category = Block.CATEGORY_BLACK_LIST,
                                        type = Block.TYPE_USER,
                                        username = req.authorName,
                                        uid = req.authorUid.toString(),
                                    )
                                )
                            }
                            ThreadActionSheetController.dismiss()
                            context.toastShort("已在本机隐藏该用户帖子，可在屏蔽设置中恢复")
                        }
                    }

                    // 3. 隐藏对话（本机隐藏此帖；有 dislike 原因时同时反馈推荐接口）
                    ActionSheetItem(
                        icon = Icons.Outlined.SpeakerNotesOff,
                        text = "隐藏对话",
                    ) {
                        LocalFeedHiddenStore.hideThread(context, req.threadId)
                        val ids = req.dislikeIds
                        if (!ids.isNullOrBlank()) {
                            scope.launch(Dispatchers.IO) {
                                runCatching {
                                    TiebaApi.getInstance().submitDislikeFlow(
                                        com.huanchengfly.tieba.post.models.DislikeBean(
                                            threadId = req.threadId.toString(),
                                            dislikeIds = ids,
                                            forumId = req.forumId.takeIf { it > 0 }?.toString(),
                                            clickTime = System.currentTimeMillis() / 1000,
                                            extra = req.dislikeExtra.orEmpty(),
                                        )
                                    ).first()
                                }
                            }
                        }
                        ThreadActionSheetController.dismiss()
                        context.toastShort("已在本机隐藏该对话")
                    }

                    // 4. 查看帖子互动
                    ActionSheetItem(
                        icon = Icons.Rounded.BarChart,
                        text = "查看帖子互动",
                    ) {
                        ThreadActionSheetController.dismiss()
                        statsData = req
                    }

                    // 5. 屏蔽 @用户（服务端禁止互动，二次确认）
                    ActionSheetItem(
                        icon = Icons.Rounded.Block,
                        text = "屏蔽 @${req.authorName}",
                    ) {
                        if (!AccountUtil.isLoggedIn() || account == null) {
                            context.toastShort("请先登录后再屏蔽用户")
                        } else {
                            ThreadActionSheetController.dismiss()
                            blockConfirmData = req
                        }
                    }

                    Divider(
                        color = ExtendedTheme.colors.divider.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                    )

                    // 6. 复制帖子链接（纯本地能力）
                    ActionSheetItem(
                        icon = Icons.Rounded.ContentCopy,
                        text = "复制帖子链接",
                    ) {
                        val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                            as android.content.ClipboardManager
                        cm.setPrimaryClip(
                            android.content.ClipData.newPlainText(
                                "帖子链接",
                                "https://tieba.baidu.com/p/${req.threadId}",
                            )
                        )
                        ThreadActionSheetController.dismiss()
                        context.toastShort("链接已复制")
                    }

                    // 7. 举报帖子
                    ActionSheetItem(
                        icon = Icons.Rounded.Flag,
                        text = "举报帖子",
                    ) {
                        if (req.firstPostId <= 0) {
                            context.toastShort("未获取到首楼信息，请进入帖子详情页后举报")
                            return@ActionSheetItem
                        }
                        val nav = navController.toDestinationsNavigator()
                        ThreadActionSheetController.dismiss()
                        scope.launch {
                            runCatching {
                                TiebaUtil.reportPost(context, nav, req.firstPostId.toString())
                            }.onFailure {
                                context.toastShort("无法打开举报页面，请稍后重试")
                            }
                        }
                    }
                }
            }
        },
        content = content,
    )

    // 查看帖子互动统计弹窗
    AlertDialog(
        dialogState = statsDialogState,
        onDismiss = { statsData = null },
        title = { Text("帖子互动") },
        content = {
            val d = statsData
            if (d != null) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatLine("回复", d.replyNum)
                    StatLine("点赞", d.agreeNum)
                    StatLine("分享", d.shareNum)
                    StatLine("浏览量", d.viewNum.takeIf { it > 0 })
                    if (d.forumName.isNotBlank()) {
                        Text(
                            text = "所属贴吧：${d.forumName}吧",
                            fontSize = 12.sp,
                            color = ExtendedTheme.colors.textSecondary,
                        )
                    }
                }
            }
        },
        buttons = { DialogPositiveButton(text = "知道了") },
    )

    // 屏蔽确认弹窗
    AlertDialog(
        dialogState = blockDialogState,
        onDismiss = { blockConfirmData = null },
        title = { Text("屏蔽 @${blockConfirmData?.authorName.orEmpty()}") },
        content = {
            Text("将调用贴吧接口禁止该用户关注你、与你互动及私信，并在本机隐藏其帖子。可在个人主页的拉黑设置中恢复。")
        },
        buttons = {
            DialogNegativeButton(text = "取消", onClick = { blockConfirmData = null })
            DialogPositiveButton(
                text = "确认屏蔽",
                onClick = {
                    val req = blockConfirmData
                    blockConfirmData = null
                    val tbs = account?.tbs
                    if (req != null && tbs != null) {
                        scope.launch {
                            LocalFeedHiddenStore.hideUser(context, req.authorUid)
                            val ok = runCatching {
                                TiebaApi.getInstance().setUserBlackFlow(
                                    req.authorUid,
                                    tbs,
                                    PermissionListBean(follow = 1, interact = 1, chat = 1),
                                ).first()
                            }.isSuccess
                            context.toastShort(if (ok) "已屏蔽该用户" else "屏蔽请求未完成，请稍后重试")
                        }
                    }
                },
            )
        },
    )
}

@Composable
private fun ActionSheetItem(icon: ImageVector, text: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = 24.dp, vertical = 15.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ExtendedTheme.colors.text,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.width(22.dp))
        Text(
            text = text,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = ExtendedTheme.colors.text,
            maxLines = 1,
        )
    }
}

@Composable
private fun StatLine(label: String, value: Long?) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, fontSize = 14.sp, color = ExtendedTheme.colors.textSecondary)
        Text(
            text = value?.let { it.getShortNumString() } ?: "暂无数据",
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = ExtendedTheme.colors.text,
        )
    }
}
