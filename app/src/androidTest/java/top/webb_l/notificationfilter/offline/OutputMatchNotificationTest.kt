package top.webb_l.notificationfilter.offline

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOutputData
import top.webb_l.notificationfilter.offline.model.notifications.NotificationProgressModel
import top.webb_l.notificationfilter.offline.model.notifications.SimpleStatusBarNotification
import top.webb_l.notificationfilter.offline.utils.rule.output.OutputMatchNotification

@RunWith(AndroidJUnit4::class)
class OutputMatchNotificationTest {
    private fun render(title: String, template: String): String {
        val notification = SimpleStatusBarNotification(
            notificationId = 17, title = title, subtitle = "快递", content = "已完成",
            template = "", smallIcon = "", largeIcon = "", picture = "", summaryText = "",
            channelId = "demo", createDate = "1700000000000", buttons = emptyList(),
            progress = NotificationProgressModel(0, 0, false)
        )
        return OutputMatchNotification.outputTexts(
            notification,
            RuleOutputData("\$id = [0-9]+", "\$kind = 快递", "\$state = 已完成"),
            template,
            MyApplication.myContext.packageName
        )
    }

    @Test
    fun missingTitleKeepsBodyAndChannel() {
        assertEquals("已完成 demo", render("", "\$state \$channelId"))
    }

    @Test
    fun missingTitleClearsOnlyItsOwnVariables() {
        val template = "订单[\$id] \$kind \$state \$channelId"
        assertEquals("订单[] 快递 已完成 demo", render("", template))
        assertEquals("订单[12] 快递 已完成 demo", render("订单 12", template))
        assertEquals("固定文本", render("", "固定文本"))
    }
}
