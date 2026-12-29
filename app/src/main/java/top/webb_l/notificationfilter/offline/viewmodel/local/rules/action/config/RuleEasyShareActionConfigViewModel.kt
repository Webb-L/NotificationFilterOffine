package top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config

import android.content.ComponentName
import android.content.Intent
import android.view.View
import android.widget.Toast
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import org.json.JSONArray
import org.json.JSONObject
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.model.packages.PackageModel
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleEasyShareActionConfigModel

data class RuleEasyShareActionConfigViewModel(
    val packageModel: PackageModel,
    override val label: String = "",
    val action: String = Intent.ACTION_SEND,
    val categories: Set<String> = setOf(),
    override var activity: String,
    val data: String = "",
    val flags: Int = Intent.FLAG_ACTIVITY_NEW_TASK,
    override val packageName: String = "",
    val type: String = "",
    override var config: String = "",
    var text: MutableStateFlow<String> = MutableStateFlow(""),
    override val isEnabled: Boolean = true,
) : ViewModel(), BasePackageViewModel {
    /**
     * 测试动作。
     * @param view View
     */
    override fun testAction(view: View) {
        try {
            view.context.startActivity(Intent().apply {
                putExtra(Intent.EXTRA_TEXT, text.value)
                action = Intent.ACTION_SEND
                component = ComponentName.createRelative(
                    packageModel.packageName,
                    activity
                )
                if (config.isNotEmpty()) {
                    val jsonArray = JSONArray(config)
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
        } catch (e: NumberFormatException) {
            Toast.makeText(
                view.context,
                view.context.getString(R.string.type_fail_text) + e.message.toString(),
                Toast.LENGTH_SHORT
            ).show()
        } catch (e: Exception) {
            Toast.makeText(view.context, e.message.toString(), Toast.LENGTH_SHORT).show()
        }
    }

    override fun settingShareArguments(view: View) {}

    override fun toModel(rUid: String) = RuleEasyShareActionConfigModel(
        rUid = rUid,
        label = label,
        packageName = packageName,
        activity = activity,
        text = text.value,
        config = config
    )
}