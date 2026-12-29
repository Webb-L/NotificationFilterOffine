package top.webb_l.notificationfilter.offline.utils.rule.action

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleErrorTypeData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOutputData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleShortcutData
import top.webb_l.notificationfilter.offline.model.notifications.SimpleStatusBarNotification
import top.webb_l.notificationfilter.offline.utils.rule.output.OutputMatchNotification

class RuleShortcutActionUtils(private val context: Context) : RuleSaveErrorUtils {
    private val sharedPreference = MyApplication.sharedPreferenceUtils.shared
    private val mainScope = MainScope()

    suspend fun runAction(
        rUid: String,
        notificationId: Long,
        shortcut: RuleShortcutData,
        output: RuleOutputData,
        notificationInfo: SimpleStatusBarNotification,
        packageName: String,
    ) {
        try {
            context.startActivity(Intent(shortcut.action).apply {
                for (category in shortcut.categories) {
                    addCategory(category)
                }
                if (shortcut.packageName.isNotEmpty() && shortcut.activity.isNotEmpty()) {
                    component = ComponentName(shortcut.packageName, shortcut.activity)
                }
                if (shortcut.data.isNotEmpty()) {
                    data = shortcut.data.toUri()
                }
                flags =
                    if (shortcut.flags.isEmpty()) Intent.FLAG_ACTIVITY_NEW_TASK else shortcut.flags.toList()[0]
                if (shortcut.packageName.isNotEmpty()) {
                    `package` = shortcut.packageName
                }
                if (shortcut.type.isNotEmpty()) {
                    type = shortcut.type
                }

                if (shortcut.config.isNotEmpty()) {
                    val jsonArray = JSONArray(shortcut.config)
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
                        if (value.isNotEmpty()) {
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
                }
            })
            delay(200)
        } catch (e: NumberFormatException) {
            saveErrorMessage(
                rUid,
                notificationId,
                RuleErrorTypeData.DANGER,
                context.getString(R.string.type_fail_text) + e.toString()
            )
        } catch (e: Exception) {
            saveErrorMessage(rUid, notificationId, RuleErrorTypeData.DANGER, e.toString())
        }
    }

    suspend fun testAction(
        shortcut: RuleShortcutData,
    ) {
        try {
            context.startActivity(Intent(shortcut.action).apply {
                for (category in shortcut.categories) {
                    addCategory(category)
                }
                if (shortcut.packageName.isNotEmpty() && shortcut.activity.isNotEmpty()) {
                    component = ComponentName(shortcut.packageName, shortcut.activity)
                }
                if (shortcut.data.isNotEmpty()) {
                    data = shortcut.data.toUri()
                }
                flags =
                    if (shortcut.flags.isEmpty()) Intent.FLAG_ACTIVITY_NEW_TASK else shortcut.flags.toList()[0]
                if (shortcut.packageName.isNotEmpty()) {
                    `package` = shortcut.packageName
                }
                if (shortcut.type.isNotEmpty()) {
                    type = shortcut.type
                }

                if (shortcut.config.isNotEmpty()) {
                    val jsonArray = JSONArray(shortcut.config)
                    repeat(jsonArray.length()) {
                        val config = jsonArray[it] as JSONObject
                        val key = config.keys().next()
                        val valueAndType = JSONObject(config.getString(key))
                        val type = valueAndType.keys().next()
                        val value = valueAndType.getString(type)
                        if (value.isNotEmpty()) {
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
                }
            })
            delay(200)
        } catch (e: Exception) {
            Toast.makeText(context, e.toString(), Toast.LENGTH_SHORT).show()
        }
    }
}