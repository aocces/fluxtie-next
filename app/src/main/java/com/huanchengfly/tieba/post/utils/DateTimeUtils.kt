package com.huanchengfly.tieba.post.utils

import android.content.Context
import com.huanchengfly.tieba.post.R
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.*

object DateTimeUtils {
    @JvmStatic
    fun getRelativeTimeString(
        context: Context,
        timestampString: String
    ): String {
        return getRelativeTimeString(context, fixTimestamp(timestampString))
    }

    @JvmStatic
    fun getRelativeTimeString(
        context: Context,
        timestamp: Long
    ): String {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = fixTimestamp(timestamp)
        }
        val currentCalendar = Calendar.getInstance()
        return if (currentCalendar.after(calendar)) {
            if (calendar.get(Calendar.YEAR) == currentCalendar.get(Calendar.YEAR)) {
                if (calendar.get(Calendar.DAY_OF_MONTH) == currentCalendar.get(Calendar.DAY_OF_MONTH) &&
                    calendar.get(Calendar.MONTH) == currentCalendar.get(Calendar.MONTH)
                ) {
                    if (calendar.get(Calendar.HOUR_OF_DAY) == currentCalendar.get(Calendar.HOUR_OF_DAY)) {
                        if (calendar.get(Calendar.MINUTE) == currentCalendar.get(Calendar.MINUTE)) {
                            if (calendar.get(Calendar.SECOND) == currentCalendar.get(Calendar.SECOND)) {
                                calendar.format(context.getString(R.string.relative_date_after))
                            } else {
                                context.getString(
                                    R.string.relative_date_second,
                                    currentCalendar.get(Calendar.SECOND) - calendar.get(Calendar.SECOND)
                                )
                            }
                        } else {
                            context.getString(
                                R.string.relative_date_minute,
                                currentCalendar.get(Calendar.MINUTE) - calendar.get(Calendar.MINUTE)
                            )
                        }
                    } else {
                        context.getString(
                            R.string.relative_date_today,
                            calendar.format("HH:mm")
                        )
                    }
                } else {
                    calendar.format("MM-dd HH:mm")
                }
            } else {
                calendar.format("yyyy-MM-dd HH:mm")
            }
        } else {
            calendar.format(context.getString(R.string.relative_date_after))
        }
    }

    /**
     * 帖子时间展示规则：
     * - 当天：仅具体时间 `HH:mm`（不带“今天”前缀、不显示秒/分钟前）
     * - 非当天但同年：`MM-dd`
     * - 跨年：`yyyy-MM-dd`
     *
     * @param timestamp 秒或毫秒时间戳（内部统一补零到毫秒）
     */
    @JvmStatic
    fun getPostTimeString(context: Context, timestamp: Long): String =
        getPostTimeString(timestamp)

    @JvmStatic
    fun getPostTimeString(timestamp: Long): String =
        formatPostTime(fixTimestamp(timestamp), System.currentTimeMillis())

    @JvmStatic
    fun getPostTimeString(context: Context, timestampString: String): String =
        getPostTimeString(timestampString)

    @JvmStatic
    fun getPostTimeString(timestampString: String): String =
        formatPostTime(fixTimestamp(timestampString), System.currentTimeMillis())

    @JvmStatic
    fun formatPostTime(timestampMs: Long, nowMs: Long): String {
        val calendar = Calendar.getInstance().apply { timeInMillis = timestampMs }
        val now = Calendar.getInstance().apply { timeInMillis = nowMs }
        val sameDay = calendar.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
            calendar.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)
        val sameYear = calendar.get(Calendar.YEAR) == now.get(Calendar.YEAR)
        val pattern = when {
            sameDay -> "HH:mm"
            sameYear -> "MM-dd"
            else -> "yyyy-MM-dd"
        }
        return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(timestampMs))
    }

    /**
     * 长按时间时展示的完整时间：`yyyy-MM-dd HH:mm:ss`。
     * 支持秒或毫秒时间戳。
     */
    @JvmStatic
    fun getFullDateTimeString(timestamp: Long): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(fixTimestamp(timestamp)))

    @JvmStatic
    fun getFullDateTimeString(timestampString: String): String =
        getFullDateTimeString(fixTimestamp(timestampString))

    private fun Calendar.clearTime() {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
    }

    @JvmStatic
    fun isToday(timestamp: Long): Boolean {
        val date = DateFormat.getDateInstance().format(timestamp)
        val todayDate = DateFormat.getDateInstance().format(System.currentTimeMillis())
        return date == todayDate
    }

    private fun Calendar.format(pattern: String): String {
        return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(timeInMillis))
    }

    private fun fixTimestamp(timestamp: Long): Long {
        return fixTimestamp(timestamp.toString())
    }

    private fun fixTimestamp(timestampString: String): Long {
        val timestampStrBuilder: StringBuilder = StringBuilder(timestampString)
        while (timestampStrBuilder.length < 13) {
            timestampStrBuilder.append("0")
        }
        return timestampStrBuilder.toString().toLong()
    }
}