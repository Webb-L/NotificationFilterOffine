package top.webb_l.notificationfilter.offline.utils.rule.action

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONException
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.data.RuleErrorTypeData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleAppData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOutputData
import top.webb_l.notificationfilter.offline.model.notifications.SimpleStatusBarNotification
import top.webb_l.notificationfilter.offline.utils.rule.output.OutputMatchNotification
import java.util.stream.IntStream

class RuleShareToAppActionUtils(private val context: Context) : RuleSaveErrorUtils {
    private val sharedPreference = MyApplication.sharedPreferenceUtils.shared

    suspend fun runAction(
        rUid: String,
        notificationId: Long,
        notificationInfo: SimpleStatusBarNotification,
        shareToApp: RuleAppData,
        output: RuleOutputData,
        packageName: String,
    ) {
        try {
            val path = OutputMatchNotification.outputTexts(
                notificationInfo,
                output,
                shareToApp.sharePath,
                packageName,
            )
            context.contentResolver.insert(
                Uri.parse("content://${shareToApp.uriAuthority}/$path"),
                ContentValues().apply {
                    try {
                        val jsonArray = JSONArray(shareToApp.shareConfig)
                        for (i in IntStream.range(0, jsonArray.length())) {
                            if (jsonArray.isNull(i)) continue
                            val jsonObject = jsonArray.getJSONObject(i)
                            jsonObject.keys().forEach { key ->
                                val valueJsonObject = jsonObject.getJSONObject(key)
                                val valueKey = valueJsonObject.keys().next()
                                val valueValue = valueJsonObject.getString(valueKey)
                                val resultValue = OutputMatchNotification.outputTexts(
                                    notificationInfo,
                                    output,
                                    valueValue,
                                    packageName,
                                )
                                when (valueKey) {
                                    "int" -> put(key, resultValue.toInt())
                                    "short" -> put(key, resultValue.toShort())
                                    "long" -> put(key, resultValue.toLong())
                                    "byte" -> put(key, resultValue.toByte())
                                    "boolean" -> put(key, resultValue.toBoolean())
                                    "float" -> put(key, resultValue.toFloat())
                                    "double" -> put(key, resultValue.toDouble())
                                    else -> put(key, resultValue)
                                }
                            }
                        }
                    } catch (e: JSONException) {
                        saveErrorMessage(
                            rUid,
                            notificationId,
                            RuleErrorTypeData.WARNING,
                            e.toString()
                        )
                    }
                }
            )
        } catch (e: IllegalArgumentException) {
            saveErrorMessage(rUid, notificationId, errorMessage = e.toString())
        } catch (e: Exception) {
            saveErrorMessage(rUid, notificationId, RuleErrorTypeData.DANGER, e.toString())
        }
    }

    suspend fun testAction(
        shareToApp: RuleAppData,
    ) {
        try {
            val path = shareToApp.sharePath
            context.contentResolver.insert(
                Uri.parse("content://${shareToApp.uriAuthority}/$path"),
                null
            )
        } catch (_: Exception) {
        }
    }
}