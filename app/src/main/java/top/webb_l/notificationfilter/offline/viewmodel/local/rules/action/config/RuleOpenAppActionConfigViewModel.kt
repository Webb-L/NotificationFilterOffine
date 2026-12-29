package top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.view.View
import android.widget.Toast
import androidx.lifecycle.ViewModel
import org.json.JSONArray
import org.json.JSONObject
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleOpenAppActionConfigModel

data class RuleOpenAppActionConfigViewModel(
    override val label: String,
    var action: String = Intent.ACTION_VIEW,
    val categories: Set<String> = setOf(),
    override var activity: String,
    var data: String = "",
    var flags: List<Int> = listOf(Intent.FLAG_ACTIVITY_NEW_TASK),
    override val packageName: String,
    var type: String = "",
    override var config: String,
    override val isEnabled: Boolean = true,
) : ViewModel(), BasePackageViewModel {

    /**
     * 测试动作。
     * @param view View
     */
    override fun testAction(view: View) {
        try {
            view.context.startActivity(Intent().apply {
                component = ComponentName.createRelative(packageName, activity)
                this.action = this@RuleOpenAppActionConfigViewModel.action
                this.data = Uri.parse(this@RuleOpenAppActionConfigViewModel.data)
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

    override fun toModel(rUid: String) = RuleOpenAppActionConfigModel(
        rUid = rUid,
        name = label,
        packageName = packageName,
        activity = activity,
        data = data,
        action = action,
        flags = flags.toString().substring(1, flags.toString().length - 1),
        type = type,
        config = config
    )
}