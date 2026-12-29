package com.huanchengfly.tieba.post.models.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 本地收藏的帖子：完全保存在本机 Room 数据库，不调用贴吧官方收藏接口、不同步云端。
 */
@Entity(tableName = "local_favorite_thread")
data class LocalFavoriteThread(
    @PrimaryKey val threadId: Long,
    val firstPostId: Long = 0L,
    val title: String = "",
    val abstractText: String = "",
    val authorName: String = "",
    val authorNickname: String = "",
    val authorPortrait: String = "",
    val authorUid: Long = 0L,
    val forumName: String = "",
    val forumId: Long = 0L,
    val coverUrl: String = "",
    val replyNum: Long = 0L,
    val agreeNum: Long = 0L,
    val shareNum: Long = 0L,
    val viewNum: Long = 0L,
    val savedAt: Long = System.currentTimeMillis(),
)
