package top.webb_l.notificationfilter.offline

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import top.webb_l.notificationfilter.offline.utils.isWithinTimeRanges
import java.time.LocalTime

class RuleTimeRangesTest {
    @Test
    fun noRestrictionAllowsAnyMinuteButInvalidRangeDoesNot() {
        assertTrue(isWithinTimeRanges("", LocalTime.MIDNIGHT))
        assertFalse(isWithinTimeRanges("invalid", LocalTime.NOON))
        assertFalse(isWithinTimeRanges("26:00-27:00", LocalTime.NOON))
        assertFalse(isWithinTimeRanges("0９:00-17:00", LocalTime.NOON))
    }

    @Test
    fun includesBothEndpointsToTheMinuteAndChecksAllWindows() {
        val ranges = "02:00-02:01, 09:00-17:30"
        assertTrue(isWithinTimeRanges(ranges, LocalTime.of(2, 1, 59)))
        assertFalse(isWithinTimeRanges(ranges, LocalTime.of(8, 59, 59)))
        assertTrue(isWithinTimeRanges(ranges, LocalTime.of(9, 0)))
        assertTrue(isWithinTimeRanges(ranges, LocalTime.of(17, 30, 59)))
        assertFalse(isWithinTimeRanges(ranges, LocalTime.of(17, 31)))
    }
}
