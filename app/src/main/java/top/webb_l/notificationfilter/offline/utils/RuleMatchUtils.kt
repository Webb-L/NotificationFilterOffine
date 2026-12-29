package top.webb_l.notificationfilter.offline.utils

import android.util.Log
import top.webb_l.notificationfilter.offline.data.RuleRangeData
import top.webb_l.notificationfilter.offline.data.export_and_import.FilterRuleData

private const val TAG = "RuleMatchUtils"

object RuleMatchUtils {
    /**
     * 检查规则是否匹配。
     * @param ruleData FilterRuleData
     * @param title String
     * @param subtitle String
     * @param content String
     * @param channelId String?
     */
    fun checkIfItMatches(
        ruleData: FilterRuleData,
        title: String,
        subtitle: String,
        content: String,
        buttonGroup: List<String>,
        channelId: String?,
    ): Boolean {
        // 判断用户是否需要过滤通知渠道
        val isFilter =
            if (ruleData.rule.ruleChannel.isNotEmpty()) {
                Log.v(TAG, "checkIfItMatches: 规则存在过滤通知渠道")
                val ruleChannel = ruleData.rule.ruleChannel.toRegex()
                if (ruleChannel.containsMatchIn(channelId.toString())) {
                    if (ruleData.range.isNotEmpty()) {
                        handleRuleRange(
                            ruleData,
                            title,
                            subtitle,
                            content,
                            buttonGroup
                        )
                    } else {
                        true
                    }
                } else {
                    false
                }
            } else if (ruleData.rule.ruleMatchType == 0 && ruleData.rule.ruleNotification.isEmpty()) {
                true
            }
            // 判断通知渠道和过滤范围和通知规则为空和规则动作是否不为空。
            else if (
                ruleData.rule.ruleChannel.isEmpty() &&
                (ruleData.rule.ruleMatchType == 1 && ruleData.range.isEmpty()) &&
                ruleData.event.isNotEmpty()
            ) {
                Log.v(TAG, "checkIfItMatches: 规则通知渠道和过滤范围和通知规则为空并且动作不为空。")
                true
            } else {
                Log.v(TAG, "checkIfItMatches: 规则通知渠道和过滤范围和通知规则为不空或者动作不为。")
                handleRuleRange(
                    ruleData,
                    title,
                    subtitle,
                    content,
                    buttonGroup
                )
            }

        return isFilter
    }


    /**
     * 根据设置的规则范围匹配数据。
     * @param ruleData FilterRuleData
     * @param title String
     * @param subtitle String
     * @param content String
     * @param buttons List<String>
     */
    private fun handleRuleRange(
        ruleData: FilterRuleData,
        title: String,
        subtitle: String,
        content: String,
        buttons: List<String>
    ): Boolean {
        val ruleTitle = ruleData.rule.ruleTitle.toRegex()
        val ruleSubTitle = ruleData.rule.ruleSubTitle.toRegex()
        val ruleContent = ruleData.rule.ruleContent.toRegex()
        val ruleButton = ruleData.rule.ruleButton.toRegex()
        val ruleNotification = ruleData.rule.ruleNotification.toRegex()
        var isFilter = false

        if (
            ruleData.rule.ruleMatchType == 0 &&
            ruleData.rule.ruleNotification.isNotEmpty() &&
            (title.isNotEmpty() || subtitle.isNotEmpty() || content.isNotEmpty()) &&
            ruleNotification.containsMatchIn(title + subtitle + content)
        ) {
            if (buttons.isNotEmpty()) {
                for (text in buttons) {
                    if (ruleButton.containsMatchIn(text)) {
                        isFilter = true
                        break
                    }
                }
            } else {
                isFilter = true
            }
        } else {
            if (
                ruleData.range.size == 1 &&
                ruleData.range.contains(RuleRangeData.TITLE) &&
                ruleTitle.containsMatchIn(title)
            ) {
                isFilter = true
            }
            if (
                ruleData.range.size == 1 &&
                ruleData.range.contains(RuleRangeData.SUB_TITLE) &&
                ruleSubTitle.containsMatchIn(subtitle)
            ) {
                isFilter = true
            }
            // 只匹配内容。
            if (
                ruleData.range.size == 1 &&
                ruleData.range.contains(RuleRangeData.CONTENT) &&
                ruleContent.containsMatchIn(content)
            ) {
                isFilter = true
            }
            // 只匹配按钮。
            if (
                ruleData.range.size == 1 &&
                ruleData.range.contains(RuleRangeData.BUTTON)
            ) {
                for (text in buttons) {
                    if (ruleButton.containsMatchIn(text)) {
                        isFilter = true
                        break
                    }
                }
            }
            //==================================================================================================
            // 匹配标题副标题。
            if (
                ruleData.range.size == 2 &&
                ruleData.range.contains(RuleRangeData.TITLE) &&
                ruleData.range.contains(RuleRangeData.SUB_TITLE) &&
                ruleTitle.containsMatchIn(title) &&
                ruleSubTitle.containsMatchIn(subtitle)
            ) {
                isFilter = true
            }
            // 匹配标题内容。
            if (
                ruleData.range.size == 2 &&
                ruleData.range.contains(RuleRangeData.TITLE) &&
                ruleData.range.contains(RuleRangeData.CONTENT) &&
                ruleTitle.containsMatchIn(title) &&
                ruleContent.containsMatchIn(content)
            ) {
                isFilter = true
            }
            // 匹配标题按钮。
            if (
                ruleData.range.size == 2 &&
                ruleData.range.contains(RuleRangeData.TITLE) &&
                ruleData.range.contains(RuleRangeData.BUTTON) &&
                ruleTitle.containsMatchIn(title)
            ) {
                for (text in buttons) {
                    if (ruleButton.containsMatchIn(text)) {
                        isFilter = true
                        break
                    }
                }
            }

            // 匹配副标题内容。
            if (
                ruleData.range.size == 2 &&
                ruleData.range.contains(RuleRangeData.SUB_TITLE) &&
                ruleData.range.contains(RuleRangeData.CONTENT) &&
                ruleSubTitle.containsMatchIn(subtitle) &&
                ruleContent.containsMatchIn(content)
            ) {
                isFilter = true
            }
            // 匹配副标题按钮。
            if (
                ruleData.range.size == 2 &&
                ruleData.range.contains(RuleRangeData.SUB_TITLE) &&
                ruleData.range.contains(RuleRangeData.BUTTON) &&
                ruleSubTitle.containsMatchIn(subtitle)
            ) {
                for (text in buttons) {
                    if (ruleButton.containsMatchIn(text)) {
                        isFilter = true
                        break
                    }
                }
            }

            // 匹配内容按钮。
            if (
                ruleData.range.size == 2 &&
                ruleData.range.contains(RuleRangeData.CONTENT) &&
                ruleData.range.contains(RuleRangeData.BUTTON) &&
                ruleContent.containsMatchIn(content)
            ) {
                for (text in buttons) {
                    if (ruleButton.containsMatchIn(text)) {
                        isFilter = true
                        break
                    }
                }
            }
            //==================================================================================================
            // 匹配标题副标题内容。
            if (
                ruleData.range.size == 3 &&
                ruleData.range.contains(RuleRangeData.TITLE) &&
                ruleData.range.contains(RuleRangeData.SUB_TITLE) &&
                ruleData.range.contains(RuleRangeData.CONTENT) &&
                ruleTitle.containsMatchIn(title) &&
                ruleSubTitle.containsMatchIn(subtitle) &&
                ruleContent.containsMatchIn(content)
            ) {
                isFilter = true
            }
            // 匹配标题副标题按钮。
            if (
                ruleData.range.size == 3 &&
                ruleData.range.contains(RuleRangeData.TITLE) &&
                ruleData.range.contains(RuleRangeData.SUB_TITLE) &&
                ruleData.range.contains(RuleRangeData.BUTTON) &&
                ruleTitle.containsMatchIn(title) &&
                ruleSubTitle.containsMatchIn(subtitle)
            ) {
                for (text in buttons) {
                    if (ruleButton.containsMatchIn(text)) {
                        isFilter = true
                        break
                    }
                }
            }
            // 匹配标题内容按钮。
            if (
                ruleData.range.size == 3 &&
                ruleData.range.contains(RuleRangeData.TITLE) &&
                ruleData.range.contains(RuleRangeData.CONTENT) &&
                ruleData.range.contains(RuleRangeData.BUTTON) &&
                ruleTitle.containsMatchIn(title) &&
                ruleContent.containsMatchIn(content)
            ) {
                for (text in buttons) {
                    if (ruleButton.containsMatchIn(text)) {
                        isFilter = true
                        break
                    }
                }
            }
            //==================================================================================================
            // 匹配标题内容按钮。
            if (
                ruleData.range.size == 4 &&
                ruleData.range.contains(RuleRangeData.TITLE) &&
                ruleData.range.contains(RuleRangeData.SUB_TITLE) &&
                ruleData.range.contains(RuleRangeData.CONTENT) &&
                ruleData.range.contains(RuleRangeData.BUTTON) &&
                ruleTitle.containsMatchIn(title) &&
                ruleSubTitle.containsMatchIn(subtitle) &&
                ruleContent.containsMatchIn(content)
            ) {
                for (text in buttons) {
                    if (ruleButton.containsMatchIn(text)) {
                        isFilter = true
                        break
                    }
                }
            }
        }

        return isFilter
    }

    /**
     * 根据设置的规则范围返回匹配数据。
     * @param ruleData FilterRuleData
     * @param title String
     * @param subtitle String
     * @param content String
     * @param buttons List<String>
     */
    fun resultMatchData(
        ruleData: FilterRuleData,
        title: String,
        subtitle: String,
        content: String,
        buttons: List<String>
    ): String {
        val ruleTitle = ruleData.rule.ruleTitle.toRegex()
        val ruleSubTitle = ruleData.rule.ruleSubTitle.toRegex()
        val ruleContent = ruleData.rule.ruleContent.toRegex()
        val ruleButton = ruleData.rule.ruleButton.toRegex()
        val ruleNotification = ruleData.rule.ruleNotification.toRegex()
        var matchText = ""

        if (ruleData.rule.ruleMatchType == 0) {
            matchText = ruleNotification.find("$title$subtitle$content$buttons")?.value.toString()
        } else {
            if (title.isNotEmpty() && ruleData.range.contains(RuleRangeData.TITLE))
                matchText += ruleTitle.find(title)?.value.toString()
            if (subtitle.isNotEmpty() && ruleData.range.contains(RuleRangeData.SUB_TITLE))
                matchText += ruleSubTitle.find(subtitle)?.value.toString()
            if (content.isNotEmpty() && ruleData.range.contains(RuleRangeData.CONTENT))
                matchText += ruleContent.find(content)?.value.toString()
            if (buttons.isNotEmpty() && ruleData.range.contains(RuleRangeData.BUTTON))
                matchText += ruleButton.find(buttons.toString())?.value.toString()
        }
        return matchText
    }
}