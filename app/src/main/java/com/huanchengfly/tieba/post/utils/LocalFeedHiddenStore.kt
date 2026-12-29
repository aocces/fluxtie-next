package com.huanchengfly.tieba.post.utils

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 本机信息流隐藏记录：用于三点菜单「隐藏对话」（帖子 ID）与「隐藏用户」（作者 UID）的即时列表隐藏。
 * 使用私有 SharedPreferences 持久化，不请求服务端接口；卸载或清除应用数据后失效。
 */
object LocalFeedHiddenStore {
    private const val PREFS_NAME = "local_feed_hidden_prefs"
    private const val KEY_THREADS = "hidden_thread_ids"
    private const val KEY_USERS = "hidden_author_uids"

    private val _hiddenThreadIds = MutableStateFlow<Set<String>>(emptySet())
    private val _hiddenAuthorUids = MutableStateFlow<Set<String>>(emptySet())

    val hiddenThreadIds: StateFlow<Set<String>> = _hiddenThreadIds.asStateFlow()
    val hiddenAuthorUids: StateFlow<Set<String>> = _hiddenAuthorUids.asStateFlow()

    @Volatile
    private var loaded = false

    @Synchronized
    fun ensureLoaded(context: Context) {
        if (loaded) return
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _hiddenThreadIds.value = sp.getStringSet(KEY_THREADS, emptySet()).orEmpty().toSet()
        _hiddenAuthorUids.value = sp.getStringSet(KEY_USERS, emptySet()).orEmpty().toSet()
        loaded = true
    }

    fun hideThread(context: Context, threadId: Long) {
        ensureLoaded(context)
        val next = _hiddenThreadIds.value + threadId.toString()
        _hiddenThreadIds.value = next
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putStringSet(KEY_THREADS, next).apply()
    }

    fun hideUser(context: Context, authorUid: Long) {
        ensureLoaded(context)
        val next = _hiddenAuthorUids.value + authorUid.toString()
        _hiddenAuthorUids.value = next
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putStringSet(KEY_USERS, next).apply()
    }
}
