package top.webb_l.notificationfilter.offline.ui.component

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import com.google.android.material.bottomsheet.BottomSheetDialog
import org.json.JSONArray
import org.json.JSONObject
import top.webb_l.notificationfilter.offline.adapter.component.ShareAppArgumentAdapter
import top.webb_l.notificationfilter.offline.base.WrapContentLinearLayoutManager
import top.webb_l.notificationfilter.offline.databinding.FragmentRuleEventShareConfigBinding
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.EventShareAppConfigViewModel

class ShareAppArgumentBottomSheetDialog(
    context: Context
) : BottomSheetDialog(context) {
    private val binding = FragmentRuleEventShareConfigBinding.inflate(LayoutInflater.from(context))
    private val shareAppArgumentAdapter = ShareAppArgumentAdapter()

    init {
        binding.configList.apply {
            adapter = shareAppArgumentAdapter
            layoutManager = WrapContentLinearLayoutManager(context)
        }
        binding.tipContainer.visibility = View.GONE
        binding.configValue.visibility = View.GONE
        setTipText("")
        setContentView(binding.root)
    }

    /**
     * 设置提示信息。
     * @param text String
     */
    fun setTipText(text: String) {
        binding.tips.text = text
    }

    /**
     * 获取所有配置。
     */
    fun getAllConfig() = shareAppArgumentAdapter.configs

    /**
     * 清理配置。
     */
    fun clearConfig() {
        shareAppArgumentAdapter.configs.clear()
    }

    /**
     * 添加配置。
     */
    fun addConfig(list: List<EventShareAppConfigViewModel>) {
        shareAppArgumentAdapter.configs.addAll(list)
    }

    /**
     * 刷新配置。
     */
    fun refreshConfig() {
        shareAppArgumentAdapter.notifyItemChanged(0, shareAppArgumentAdapter.itemCount)
    }

    companion object {
        /**
         * 将字符串转List
         * @param text String
         */
        fun jsonStringToList(text: String, isEnabled: Boolean = true) =
            mutableListOf<EventShareAppConfigViewModel>().apply {
                if (text.isEmpty()) {
                    add(
                        EventShareAppConfigViewModel(
                            "",
                            "string",
                            "",
                            isEnabled
                        )
                    )
                    return@apply
            }
            try {
                val jsonArray = JSONArray(text)
                repeat(jsonArray.length()) {
                    val config = jsonArray[it] as JSONObject
                    val key = config.keys().next()
                    val valueAndType = JSONObject(config.getString(key))
                    val type = valueAndType.keys().next()
                    val value = valueAndType.getString(type)
                    add(
                        EventShareAppConfigViewModel(
                            key,
                            type,
                            value,
                        )
                    )
                }
            } catch (e: Exception) {
                Log.e("ShareAppArgumentBottomSheetDialog", "jsonStringToList: $e")
            }
        }

        /**
         * 获取配置返回JSON字符串。
         * @return String
         */
        fun listToJsonString(list: List<EventShareAppConfigViewModel>): String {
            val temp = JSONArray()
            for (config in list) {
                if (
                    config.key.value.isEmpty() &&
                    config.value.value.isEmpty()
                ) continue

                temp.put(JSONObject().apply {
                    put(config.key.value, JSONObject().apply {
                        put(config.valueType.value, config.value.value)
                    })
                })
            }
            return if (temp.length() == 0) "" else temp.toString()
        }
    }
}