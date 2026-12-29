package top.webb_l.notificationfilter.offline

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import top.webb_l.notificationfilter.offline.data.RuleEventData
import top.webb_l.notificationfilter.offline.data.RuleRangeData.BUTTON
import top.webb_l.notificationfilter.offline.data.RuleRangeData.CONTENT
import top.webb_l.notificationfilter.offline.data.RuleRangeData.SUB_TITLE
import top.webb_l.notificationfilter.offline.data.RuleRangeData.TITLE
import top.webb_l.notificationfilter.offline.data.export_and_import.FilterRuleData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOutputData
import top.webb_l.notificationfilter.offline.model.rules.RuleModel
import top.webb_l.notificationfilter.offline.utils.RuleMatchUtils
import java.time.LocalTime

@RunWith(AndroidJUnit4::class)
class RuleMatchingTest {
    private fun rule(vararg fields: Short) = FilterRuleData(
        rule = RuleModel(
            rUid = "test", uuid = "test", ruleName = "订单", ruleDescription = "",
            ruleMatchType = 1, ruleTitle = "^订单$", ruleSubTitle = "^快递$",
            ruleContent = "到站", ruleButton = "^签收$"
        ),
        range = fields.toList(), event = listOf(RuleEventData.TOAST_NOTIFICATION),
        output = RuleOutputData("", "", ""),
        remove = null, share = null, click = null, fixed = null, tip = null, copy = null,
        button = null, page = null, broadcast = null, barrage = null, ringtone = null,
        vibration = null, app = null, popup = null, easy = null, shortcut = null,
        save = null, toast = null, openWidget = null, actionSettings = emptyList(), config = ""
    )

    private fun FilterRuleData.matches(
        title: String = "订单",
        subtitle: String = "快递",
        content: String = "已到站",
        buttons: List<String> = listOf("稍后", "签收")
    ) = RuleMatchUtils.checkIfItMatches(this, title, subtitle, content, buttons, "orders")

    @Test
    fun inactiveRuleBetweenTwoMatchesIsSkipped() {
        val first = rule(TITLE)
        val inactive = rule(TITLE)
        val later = rule(CONTENT)
        // Keep the inactive window twelve hours away, even when the test runs at midnight.
        val otherHour = LocalTime.now().plusHours(12).withMinute(0).withSecond(0).withNano(0)
        inactive.rule.runTimeRanges = "$otherHour-$otherHour"
        assertEquals(
            listOf(true, false, true),
            listOf(first, inactive, later).map { it.matches() }
        )
    }

    @Test
    fun malformedImportedTimeDoesNotBlockLaterValidWindow() {
        val rule = rule(TITLE)
        rule.rule.runTimeRanges = "0９:00-17:00, 00:00-23:59"
        assertTrue(rule.matches())
    }

    @Test
    fun subtitleContentAndAnyMatchingButtonDoNotRequireTitle() {
        val rule = rule(SUB_TITLE, CONTENT, BUTTON)
        assertTrue(rule.matches(title = "无关标题"))
        assertFalse(rule.matches(subtitle = "广告"))
        assertFalse(rule.matches(content = "运输中"))
        assertFalse(rule.matches(buttons = listOf("稍后", "查看")))
        assertFalse(rule.matches(buttons = emptyList()))
    }

    @Test
    fun everyNonEmptyCombinationChecksExactlyTheSelectedFields() {
        val fields = listOf(TITLE, SUB_TITLE, CONTENT, BUTTON)
        for (mask in 1 until (1 shl fields.size)) {
            val selected = fields.filterIndexed { i, _ -> mask and (1 shl i) != 0 }
            val rule = rule(*selected.toShortArray())
            val label = "selected=$selected"
            assertTrue(label, rule.matches())
            assertEquals(label, TITLE !in selected, rule.matches(title = "其他"))
            assertEquals(label, SUB_TITLE !in selected, rule.matches(subtitle = "其他"))
            assertEquals(label, CONTENT !in selected, rule.matches(content = "其他"))
            assertEquals(label, BUTTON !in selected, rule.matches(buttons = emptyList()))
        }
    }

    @Test
    fun invalidOrRepeatedFieldDoesNotBroadenMatching() {
        assertFalse(rule(TITLE, TITLE).matches())
        assertFalse(rule(CONTENT, 99).matches())
    }
}
