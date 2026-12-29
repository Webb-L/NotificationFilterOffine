package top.webb_l.notificationfilter.offline.utils.rule.action

import android.content.Context
import android.widget.Toast
import kotlinx.coroutines.MainScope
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.data.RuleErrorTypeData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOutputData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleToastData
import top.webb_l.notificationfilter.offline.model.notifications.SimpleStatusBarNotification
import top.webb_l.notificationfilter.offline.utils.rule.output.OutputMatchNotification

class RuleToastActionUtils(private val context: Context) : RuleSaveErrorUtils {
    private val sharedPreference = MyApplication.sharedPreferenceUtils.shared
    private val mainScope = MainScope()

    suspend fun runAction(
        rUid: String,
        notificationId: Long,
        toast: RuleToastData?,
        output: RuleOutputData,
        notificationInfo: SimpleStatusBarNotification,
        packageName: String,
    ) {
        val config = toast ?: RuleToastData()
        try {
            Toast.makeText(
                context, OutputMatchNotification.outputTexts(
                    notificationInfo,
                    output,
                    config.text,
                    packageName
                ), Toast.LENGTH_LONG
            ).show()
        } catch (e: Exception) {
            saveErrorMessage(rUid, notificationId, RuleErrorTypeData.DANGER, e.toString())
        }
    }

    suspend fun testAction(
        toast: RuleToastData,
    ) {
        try {
            Toast.makeText(
                context,
                toast.text,
                Toast.LENGTH_LONG
            ).show()
        } catch (_: Exception) {
        }
    }
}