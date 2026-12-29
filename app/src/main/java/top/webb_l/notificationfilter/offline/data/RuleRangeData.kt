package top.webb_l.notificationfilter.offline.data

import top.webb_l.notificationfilter.offline.MyApplication.Companion.myContext
import top.webb_l.notificationfilter.offline.R

object RuleRangeData {
    const val NONE: Short = -1
    const val TITLE: Short = 0
    const val CONTENT: Short = 1
    const val TITLE_CONTENT: Short = 2
    const val BUTTON: Short = 3
    const val SUB_TITLE: Short = 4
    val actionRanges = listOf(R.string.title, R.string.subtitle, R.string.content)
    val actionRangeValues = listOf(TITLE, SUB_TITLE, CONTENT)
    val ruleRange =
        listOf(R.string.title, R.string.subtitle, R.string.content, R.string.button)
    val rangeKey = ruleRange.toMutableList().apply {
        add(0, R.string.is_null)
    }.toList()
    val rangeList = listOf(TITLE, SUB_TITLE, CONTENT, BUTTON)
    val rangeValue = rangeList.toMutableList().apply {
        add(0, NONE)
    }.toList()
    val modes: List<String> = myContext.resources.getStringArray(R.array.rule_filter_modes).toList()
    val modeDescriptions: List<String> =
        myContext.resources.getStringArray(R.array.rule_filter_description_modes).toList()

}
