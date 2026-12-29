package top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config

import android.content.ComponentName
import android.content.Intent
import android.view.View
import android.widget.Toast
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import org.json.JSONArray
import org.json.JSONObject
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleStartShortcutActionConfigModel

data class RuleStartShortcutActionConfigViewModel(
    override val label: String,
    val action: String,
    val categories: Set<String>,
    override val activity: String,
    val data: String,
    val flags: List<Int>,
    override val packageName: String,
    var type: String,
    override var config: String,
    override val isEnabled: Boolean = true,
) : ViewModel(), BasePackageViewModel {
    /**
     * 测试动作。
     * @param view View
     */
    override fun testAction(view: View) {
        try {
            view.context.startActivity(Intent(action).apply {
                for (category in this@RuleStartShortcutActionConfigViewModel.categories) {
                    addCategory(category)
                }
                if (packageName.isNotEmpty() && activity.isNotEmpty()) {
                    component = ComponentName(packageName, activity)
                }
                if (this@RuleStartShortcutActionConfigViewModel.data.isNotEmpty()) {
                    data = this@RuleStartShortcutActionConfigViewModel.data.toUri()
                }
                for (flag in this@RuleStartShortcutActionConfigViewModel.flags) {
                    addFlags(flag)
                }
                if (this@RuleStartShortcutActionConfigViewModel.packageName.isNotEmpty()) {
                    `package` = this@RuleStartShortcutActionConfigViewModel.packageName
                }
                if (this@RuleStartShortcutActionConfigViewModel.type.isNotEmpty()) {
                    type = this@RuleStartShortcutActionConfigViewModel.type
                }

                if (config.isNotEmpty()) {
                    val jsonArray = JSONArray(config)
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
        } catch (e: NumberFormatException) {
            Toast.makeText(
                view.context,
                view.context.getString(R.string.type_fail_text) + e.message.toString(),
                Toast.LENGTH_LONG
            ).show()
        } catch (e: Exception) {
            Toast.makeText(view.context, e.message.toString(), Toast.LENGTH_LONG).show()
        }
    }

    /**
     * 显示分享参数页面
     * @param view View
     */
    override fun settingShareArguments(view: View) {}

    override fun toModel(rUid: String) = RuleStartShortcutActionConfigModel(
        rUid = rUid,
        label = label,
        action = action,
        categories = categories.toString().substring(1, categories.toString().length - 1),
        activity = activity,
        data = data,
        flags = flags.toString().substring(1, flags.toString().length - 1),
        packageName = packageName,
        type = type,
        config = config
    )
}