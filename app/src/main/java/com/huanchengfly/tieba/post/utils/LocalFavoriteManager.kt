package com.huanchengfly.tieba.post.utils

import android.content.Context
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.huanchengfly.tieba.post.dataStore
import com.huanchengfly.tieba.post.models.database.LocalFavoriteThread
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.ui.widgets.compose.AlertDialog
import com.huanchengfly.tieba.post.ui.widgets.compose.DialogNegativeButton
import com.huanchengfly.tieba.post.ui.widgets.compose.DialogPositiveButton
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 本地收藏管理：与贴吧官方收藏（threadStore）完全独立，只写本机 Room 数据库。
 * 全局只维护一份 id StateFlow（在主题根部订阅），列表项直接读取，避免每张卡片各开数据库监听。
 */
object LocalFavoriteManager {
    private const val KEY_NOTICE_SHOWN = "local_favorite_notice_shown"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val favoriteIds: StateFlow<Set<Long>> by lazy {
        DatabaseUtil.getLocalFavoriteThreadIdsFlow()
            .map { it.toSet() }
            .stateIn(scope, SharingStarted.WhileSubscribed(5000), emptySet())
    }

    val itemsFlow get() = DatabaseUtil.getLocalFavoriteThreadsFlow()

    fun isFavoriteNow(threadId: Long): Boolean = favoriteIds.value.contains(threadId)

    suspend fun add(item: LocalFavoriteThread) {
        DatabaseUtil.upsertLocalFavoriteThread(item)
    }

    suspend fun remove(threadId: Long) {
        DatabaseUtil.deleteLocalFavoriteThread(threadId)
    }

    /** 点击书签入口：已收藏则直接取消；未收藏则首次先弹提醒，确认后再写入。 */
    fun requestToggle(context: Context, snapshot: () -> LocalFavoriteThread) {
        val item = snapshot()
        val threadId = item.threadId
        scope.launch {
            if (isFavoriteNow(threadId)) {
                remove(threadId)
                withContext(Dispatchers.Main) {
                    context.toastShort("已取消本地收藏")
                }
            } else {
                val noticeShown = context.dataStore.data.first()[booleanPreferencesKey(KEY_NOTICE_SHOWN)] ?: false
                if (noticeShown) {
                    add(item)
                withContext(Dispatchers.Main) {
                    context.toastShort("已收藏到本地")
                }
                } else {
                    withContext(Dispatchers.Main) {
                        pendingNoticeItem = item
                    }
                }
            }
        }
    }

    /** 非空时由根部宿主弹出「本地收藏功能说明」对话框。 */
    var pendingNoticeItem by mutableStateOf<LocalFavoriteThread?>(null)
}

@Composable
fun LocalFavoriteNoticeHost() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val dialogState = rememberDialogState()
    val item = LocalFavoriteManager.pendingNoticeItem
    var activeItem by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf<LocalFavoriteThread?>(null)
    }
    LaunchedEffect(item) {
        if (item != null) {
            activeItem = item
            dialogState.show()
        }
    }
    AlertDialog(
        dialogState = dialogState,
        onDismiss = { LocalFavoriteManager.pendingNoticeItem = null },
        title = { Text("本地收藏") },
        content = {
            Text("只存在这台设备上，不进贴吧收藏夹；清除应用数据会丢失。")
        },
        buttons = {
            DialogNegativeButton(
                text = "取消",
                onClick = { LocalFavoriteManager.pendingNoticeItem = null },
            )
            DialogPositiveButton(
                text = "知道了并收藏",
                onClick = {
                    val target = activeItem
                    LocalFavoriteManager.pendingNoticeItem = null
                    if (target != null) {
                        CoroutineScope(Dispatchers.IO).launch {
                            context.dataStore.edit { prefs ->
                                prefs[booleanPreferencesKey("local_favorite_notice_shown")] = true
                            }
                            LocalFavoriteManager.add(target)
                            withContext(Dispatchers.Main) {
                                context.toastShort("已加入本地收藏")
                            }
                        }
                    }
                },
            )
        },
    )
}
