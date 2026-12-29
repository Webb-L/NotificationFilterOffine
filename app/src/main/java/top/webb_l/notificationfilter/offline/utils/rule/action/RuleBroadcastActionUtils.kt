package top.webb_l.notificationfilter.offline.utils.rule.action

import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.MyApplication.Companion.textToSpeechUtils
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleBroadcastData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOutputData
import top.webb_l.notificationfilter.offline.model.notifications.SimpleStatusBarNotification
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotificationData
import top.webb_l.notificationfilter.offline.utils.rule.output.OutputMatchNotification

class RuleBroadcastActionUtils {
    private val sharedPreference = MyApplication.sharedPreferenceUtils.shared

    fun runAction(
        broadcast: RuleBroadcastData?,
        output: RuleOutputData,
        notificationInfo: SimpleStatusBarNotification,
        packageName: String,
    ) {
        val config = broadcast ?: RuleBroadcastData()
        val broadcastText = OutputMatchNotification.outputTexts(
            notificationInfo,
            output,
            config.text,
            packageName,
        )

        /**
         * 分割需要播报的通知。
         * 例如：/[sp/]123456[/sp]
         * 结果：1,2,3,4,5,6
         */
        var text = ""
        broadcastText.split("[sp]")
            .forEach {
                val endIndex = it.indexOf("[/sp]")
                if (endIndex == -1) {
                    text += it
                } else {
                    val temp = it.subSequence(0, endIndex).split("")
                    val tempString = temp.subList(1, temp.size - 1).toString()
                    text += tempString.subSequence(1, tempString.length - 1)
                    text += it.subSequence(endIndex + 5, it.length)
                }
            }
        textToSpeechUtils.speakString(config.scenes, text)
    }

    fun testAction(
        broadcast: RuleBroadcastData,
        notificationInfo: RuleActionTestNotificationData,
    ) {
        val broadcastText = broadcast.text

        /**
         * 分割需要播报的通知。
         * 例如：/[sp/]123456[/sp]
         * 结果：1,2,3,4,5,6
         */
        var text = ""
        broadcastText.split("[sp]")
            .forEach {
                val endIndex = it.indexOf("[/sp]")
                if (endIndex == -1) {
                    text += it
                } else {
                    val temp = it.subSequence(0, endIndex).split("")
                    val tempString = temp.subList(1, temp.size - 1).toString()
                    text += tempString.subSequence(1, tempString.length - 1)
                    text += it.subSequence(endIndex + 5, it.length)
                }
            }
        textToSpeechUtils.speakString(broadcast.scenes, text)
    }
}