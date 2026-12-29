package com.huanchengfly.tieba.post.utils

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class DateTimeUtilsTest {
    private lateinit var originalTz: TimeZone

    @Before
    fun setUp() {
        originalTz = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Shanghai"))
    }

    @After
    fun tearDown() {
        TimeZone.setDefault(originalTz)
    }

    private fun at(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long =
        at(year, month, day, hour, minute, 0)

    private fun at(year: Int, month: Int, day: Int, hour: Int, minute: Int, second: Int): Long =
        Calendar.getInstance().apply {
            clear()
            set(year, month - 1, day, hour, minute, second)
        }.timeInMillis

    @Test
    fun fullDateTime_formatsYearToSeconds() {
        val ms = at(2026, 12, 29, 8, 42, 7)
        assertEquals("2026-12-29 08:42:07", DateTimeUtils.getFullDateTimeString(ms))
        assertEquals("2026-12-29 08:42:07", DateTimeUtils.getFullDateTimeString((ms / 1000).toString()))
    }

    @Test
    fun sameDay_showsOnlyHourMinute() {
        val now = at(2026, 12, 29, 18, 30)
        assertEquals("09:05", DateTimeUtils.formatPostTime(at(2026, 12, 29, 9, 5), now))
        assertEquals("00:00", DateTimeUtils.formatPostTime(at(2026, 12, 29, 0, 0), now))
        assertEquals("23:59", DateTimeUtils.formatPostTime(at(2026, 12, 29, 23, 59), now))
    }

    @Test
    fun nonSameDaySameYear_showsOnlyMonthDay() {
        val now = at(2026, 12, 29, 18, 30)
        assertEquals("12-28", DateTimeUtils.formatPostTime(at(2026, 12, 28, 23, 59), now))
        assertEquals("01-05", DateTimeUtils.formatPostTime(at(2026, 1, 5, 12, 0), now))
    }

    @Test
    fun crossYear_showsYearMonthDay() {
        val now = at(2026, 1, 2, 8, 0)
        assertEquals("2025-12-31", DateTimeUtils.formatPostTime(at(2025, 12, 31, 23, 0), now))
    }

    @Test
    fun secondsTimestamp_isNormalizedToMilliseconds() {
        val now = System.currentTimeMillis()
        val secNow = now / 1000
        val result = DateTimeUtils.getPostTimeString(secNow)
        assertTrue("Expected HH:mm for same-day seconds timestamp but got $result", Regex("\\d{2}:\\d{2}").matches(result))
    }
}
