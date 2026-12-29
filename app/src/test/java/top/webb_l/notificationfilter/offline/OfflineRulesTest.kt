package top.webb_l.notificationfilter.offline

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import top.webb_l.notificationfilter.offline.data.RuleEventData
import top.webb_l.notificationfilter.offline.data.export_and_import.ExportImportRuleData

class OfflineRulesTest {
    @Test
    fun importedRulesDropLegacyRequestAndKeepLocalActionIds() {
        val json = """{"event":[13,14,15,22],"server":{"headerConfig":"legacy-value"}}"""
        val rule = Gson().fromJson(json, ExportImportRuleData::class.java)
        assertEquals(
            listOf(RuleEventData.SHARE_TO_APP, RuleEventData.POPUP_NOTIFICATION, RuleEventData.OPEN_WIDGET),
            RuleEventData.localEvents(rule.event)
        )
        assertFalse(Gson().toJson(rule).contains("legacy-value"))
    }

    @Test
    fun unsupportedActionsAreNeverRemapped() {
        assertEquals(listOf(RuleEventData.NONE), RuleEventData.localEvents(listOf(14, 99)))
        assertEquals(listOf(RuleEventData.NONE), RuleEventData.localEvents(listOf(-1)))
    }

    @Test
    fun labelsAndIconsUseDisplayOrderInsteadOfPersistedIds() {
        with(RuleEventData) {
            assertEquals(eventList.size, eventName.size)
            assertEquals(eventList.size, eventIcon.size)
            assertEquals(R.string.popup_notification, eventName[eventList.indexOf(15)])
            assertEquals(R.drawable.ic_baseline_widgets, eventIcon[eventList.indexOf(22)])
        }
    }
}
