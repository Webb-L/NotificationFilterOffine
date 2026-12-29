package top.webb_l.notificationfilter.offline.utils.rule.action

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.Toast
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleErrorTypeData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleEasyData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOutputData
import top.webb_l.notificationfilter.offline.model.notifications.SimpleStatusBarNotification
import top.webb_l.notificationfilter.offline.utils.rule.output.OutputMatchNotification

class RuleEasyShareActionUtils(private val context: Context) : RuleSaveErrorUtils {
    private val sharedPreference = MyApplication.sharedPreferenceUtils.shared
    private val mainScope = MainScope()

    suspend fun runAction(
        rUid: String,
        notificationId: Long,
        easy: RuleEasyData,
        output: RuleOutputData,
        notificationInfo: SimpleStatusBarNotification,
        packageName: String,
    ) {
        try {
            context.startActivity(Intent(Intent.ACTION_SEND).apply {
                putExtra(
                    Intent.EXTRA_TEXT,
                    OutputMatchNotification.outputTexts(
                        notificationInfo,
                        output,
                        easy.text,
                        packageName
                    )
                )
                component = ComponentName.createRelative(
                    easy.packageName,
                    easy.activity
                )
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                if (easy.config.isNotEmpty()) {
                    val jsonArray = JSONArray(easy.config)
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

    fun testAction(
        easy: RuleEasyData,
    ) {
        try {
            context.startActivity(Intent(Intent.ACTION_SEND).apply {
                putExtra(
                    Intent.EXTRA_TEXT,
                    easy.text
                )
                component = ComponentName.createRelative(
                    easy.packageName,
                    easy.activity
                )
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                if (easy.config.isNotEmpty()) {
                    val jsonArray = JSONArray(easy.config)
                    repeat(jsonArray.length()) {
                        val config = jsonArray[it] as JSONObject
                        val key = config.keys().next()
                        val valueAndType = JSONObject(config.getString(key))
                        val type = valueAndType.keys().next()
                        val value = valueAndType.getString(type)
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
        } catch (e: Exception) {
            Toast.makeText(context, e.toString(), Toast.LENGTH_SHORT).show()
        }
    }
}