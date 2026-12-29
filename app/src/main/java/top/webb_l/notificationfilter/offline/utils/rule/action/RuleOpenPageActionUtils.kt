package top.webb_l.notificationfilter.offline.utils.rule.action

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleErrorTypeData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOutputData
import top.webb_l.notificationfilter.offline.data.export_and_import.RulePageData
import top.webb_l.notificationfilter.offline.model.notifications.SimpleStatusBarNotification
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotificationData
import top.webb_l.notificationfilter.offline.utils.rule.output.OutputMatchNotification

class RuleOpenPageActionUtils(private val context: Context) : RuleSaveErrorUtils {
    private val sharedPreference = MyApplication.sharedPreferenceUtils.shared

    suspend fun runAction(
        rUid: String,
        notificationId: Long,
        page: RulePageData,
        output: RuleOutputData,
        notificationInfo: SimpleStatusBarNotification,
        packageName: String
    ) {
        try {
            context.startActivity(Intent().apply {
                action = page.action
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                component = ComponentName.createRelative(page.packageName, page.activity)
                if (page.config.isNotEmpty()) {
                    val jsonArray = JSONArray(page.config)
                    repeat(jsonArray.length()) {
                        val config = jsonArray[it] as JSONObject
                        val key = config.keys().next()
                        val valueAndType = JSONObject(config.getString(key))
                        val type = valueAndType.keys().next()
                        val value = OutputMatchNotification.outputTexts(
                            notificationInfo,
                            output,
                            valueAndType.getString(type),
                            packageName
                        )
                        putExtra(
                            key, when (type) {
                                "int" -> value.toInt()
                                "short" -> value.toShort()
                                "long" -> value.toLong()
                                "byte" -> value.toByte()
                                "boolean" -> value.toBoolean()
                                "float" -> value.toFloat()
                                "double" -> value.toDouble()
                                else -> value
                            }
                        )
                    }
                }
            })
            delay(100)
        } catch (e: NullPointerException) {
            saveErrorMessage(
                rUid,
                notificationId,
                RuleErrorTypeData.WARNING,
                e.toString()
            )
        } catch (e: NumberFormatException) {
            saveErrorMessage(
                rUid,
                notificationId,
                RuleErrorTypeData.DANGER,
                context.getString(R.string.type_fail_text) + e.toString()
            )
        } catch (e: Exception) {
            saveErrorMessage(
                rUid,
                notificationId,
                RuleErrorTypeData.DANGER,
                e.toString()
            )
        }
    }

    suspend fun testAction(
        page: RulePageData,
        notificationInfo: RuleActionTestNotificationData,
    ) {
        try {
            context.startActivity(Intent().apply {
                action = page.action
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                component = ComponentName.createRelative(page.packageName, page.activity)
            })
        } catch (_: Exception) {
        }
    }
}