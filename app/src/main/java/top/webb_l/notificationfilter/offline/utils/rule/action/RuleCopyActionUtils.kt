package top.webb_l.notificationfilter.offline.utils.rule.action

import android.content.Context
import android.widget.Toast
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleCopyData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOutputData
import top.webb_l.notificationfilter.offline.model.notifications.SimpleStatusBarNotification
import top.webb_l.notificationfilter.offline.utils.rule.output.OutputMatchNotification

class RuleCopyActionUtils(private val context: Context) {
    private val sharedPreference = MyApplication.sharedPreferenceUtils.shared

    fun runAction(
        copy: RuleCopyData?,
        output: RuleOutputData,
        notificationInfo: SimpleStatusBarNotification,
        packageName: String,
    ) {
        val config = copy ?: RuleCopyData()

        val copyText = OutputMatchNotification.outputTexts(
            notificationInfo,
            output,
            config.text,
            packageName
        )

        MyApplication.clipboardUtils.setContent(copyText, "text")
        if (config.tip) {
            Toast.makeText(context, context.getString(R.string.copy_success), Toast.LENGTH_SHORT)
                .show()
        }
    }

    fun testAction(
        copy: RuleCopyData,
    ) {
        MyApplication.clipboardUtils.setContent(copy.text, "text")

        if (copy.tip) {
            Toast.makeText(context, context.getString(R.string.copy_success), Toast.LENGTH_SHORT)
                .show()
        }
    }
}