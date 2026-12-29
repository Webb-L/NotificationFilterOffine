package top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

open class EventShareConfigViewModel(keyString: String, valueString: String) : ViewModel() {
    open val key: MutableStateFlow<String> = MutableStateFlow(keyString)
    open val value: MutableStateFlow<String> = MutableStateFlow(valueString)
}

class EventShareAppConfigViewModel(
    keyString: String, valueType: String, valueString: String, val isEnabled: Boolean = true
) : EventShareConfigViewModel(keyString, valueString) {
    override val key: MutableStateFlow<String> = MutableStateFlow(keyString)
    val valueType: MutableStateFlow<String> = MutableStateFlow(valueType)
    override val value: MutableStateFlow<String> = MutableStateFlow(valueString)
}

data class RuleActionShareConfigViewModel(
    val keyString: String = "",
    val valueType: String = "string",
    val valueString: String = "",
) : ViewModel() {
    private val _shareKey = MutableStateFlow(TextFieldValue(keyString, TextRange(0, 0)))
    val shareKey = _shareKey.asStateFlow()

    fun setShareKey(shareKey: TextFieldValue) {
        _shareKey.value = shareKey
    }

    private val _shareType = MutableStateFlow(valueType)
    val shareType = _shareType.asStateFlow()

    fun setShareType(shareType: String) {
        _shareType.value = shareType
    }

    private val _shareValue = MutableStateFlow(TextFieldValue(valueString, TextRange(0, 0)))
    val shareValue = _shareValue.asStateFlow()

    fun setShareValue(shareValue: TextFieldValue) {
        _shareValue.value = shareValue
    }

    companion object {
        /**
         * 将JSON字符串换成数组。
         * @param configs String
         * @return String
         */
        fun jsonStringToList(configs: String) =
            mutableListOf<RuleActionShareConfigViewModel>().apply {
                if (configs.isEmpty()) {
                    add(RuleActionShareConfigViewModel())
                    return@apply
                }
                try {
                    val jsonArray = JSONArray(configs)
                    repeat(jsonArray.length()) {
                        val config = jsonArray[it] as JSONObject
                        val key = config.keys().next()
                        val valueAndType = JSONObject(config.getString(key))
                        val type = valueAndType.keys().next()
                        val value = valueAndType.getString(type)
                        add(
                            RuleActionShareConfigViewModel(
                                key,
                                type,
                                value,
                            )
                        )
                    }
                } catch (_: Exception) {
                }
            }

        /**
         * 将数组装成JSON字符串。
         * @param configs List<RuleActionShareConfigViewModel>
         * @return String
         */
        fun listToJsonString(configs: List<RuleActionShareConfigViewModel>): String {
            val temp = JSONArray()
            for (ruleActionShareConfigViewModel in configs) {
                if (
                    ruleActionShareConfigViewModel.shareKey.value.text.isEmpty() &&
                    ruleActionShareConfigViewModel.shareValue.value.text.isEmpty()
                ) continue
                temp.put(JSONObject().apply {
                    put(ruleActionShareConfigViewModel.shareKey.value.text, JSONObject().apply {
                        put(
                            ruleActionShareConfigViewModel.shareType.value,
                            ruleActionShareConfigViewModel.shareValue.value.text
                        )
                    })
                })
            }
            return if (temp.length() == 0) "" else temp.toString()
        }
    }
}