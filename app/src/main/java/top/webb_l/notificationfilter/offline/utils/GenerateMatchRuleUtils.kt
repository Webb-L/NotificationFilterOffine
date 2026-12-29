package top.webb_l.notificationfilter.offline.utils

import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R

object GenerateMatchRuleUtils {
    /**
     * 生成匹配规则。
     * @param type Int
     * @param matchRule String
     * @param notMatchRule String
     * @return String
     */
    fun generate(
        type: Int,
        matchRule: String,
        notMatchRule: String
    ) = if (matchRule.isNotEmpty()) when (type) {
        0 -> matchRule
        2 -> "^${matchRule}\$"
        1, 3 -> "^((?!${matchRule}).)*\$"
        4 -> "^((?!${notMatchRule}).)*${matchRule}((?!${notMatchRule}).)*\$"
        else -> matchRule
    } else matchRule

    /**
     * 将存储的规则转换成用户能看懂的规则。
     * @param type Int
     * @param matchRule String
     */
    fun toRule(
        type: Int,
        matchRule: String,
    ): List<String> = try {
        when (type) {
            0 -> listOf(matchRule)
            2 -> listOf(matchRule.subSequence(1, matchRule.length - 1).toString())
            1, 3 -> listOf(
                matchRule.subSequence(1, matchRule.length - 1).toString()
                    .replace("((?!", "").replace(").)*", "")
            )
            4 -> {
                val temp = matchRule.subSequence(1, matchRule.length - 1).toString()
                val notEqual = temp.split(").)*")[0].replace("((?!", "")
                val equal = temp.replace("((?!", "").replace(").)*", "").replace(notEqual, "")
                listOf(equal, notEqual)
            }
            else -> listOf(matchRule)
        }
    } catch (e: StringIndexOutOfBoundsException) {
        listOf(matchRule)
    }

    @JvmStatic
    fun toUser(
        type: Int,
        matchRule: String,
    ): String = if (matchRule.isNotEmpty()) when (type) {
        4 -> {
            val toRule = toRule(type, matchRule)
            try {
                MyApplication.myContext.getString(
                    R.string.contains_a_but_not_b_template,
                    toRule[0],
                    toRule[1]
                )
            } catch (e: IndexOutOfBoundsException) {
                ""
            }
        }
        else -> toRule(type, matchRule)[0]
    } else matchRule

    /**
     * 检查生成匹配规则是否为空。
     * @param type Int
     * @param matchRule String
     * @return Boolean
     */
    fun isEmpty(
        type: Int,
        matchRule: String,
    ): Boolean = toUser(type, matchRule).isEmpty()
}