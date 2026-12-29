package top.webb_l.notificationfilter.offline.utils

import java.time.LocalTime

// Android 的正则也能识别全角数字，LocalTime.parse 只接受 ASCII 时间。
private const val HOUR_MINUTE = """(?:[01][0-9]|2[0-3]):[0-5][0-9]"""
private val timeRange = Regex("($HOUR_MINUTE)-($HOUR_MINUTE)")

/** 规则和动作按本地时间判断，起止分钟均包含在执行时段内。 */
internal fun isWithinTimeRanges(ranges: String, now: LocalTime = LocalTime.now()): Boolean {
    if (ranges.isEmpty()) return true
    val minute = now.withSecond(0).withNano(0)
    return timeRange.findAll(ranges).any { match ->
        val (start, end) = match.destructured
        minute in LocalTime.parse(start)..LocalTime.parse(end)
    }
}
