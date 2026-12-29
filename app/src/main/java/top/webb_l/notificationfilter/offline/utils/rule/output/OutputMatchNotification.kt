package top.webb_l.notificationfilter.offline.utils.rule.output

import android.annotation.SuppressLint
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOutputData
import top.webb_l.notificationfilter.offline.extensions.parseVariableKeys
import top.webb_l.notificationfilter.offline.model.notifications.SimpleStatusBarNotification
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import java.text.SimpleDateFormat
import java.util.*

object OutputMatchNotification {
    // 检查规则是否是正确。
    private val checkOutputVariableRegex = Regex("""\$.+ = .+""")
    private val checkOutputVariableNameRegex = Regex("""\$.+ = """)
    private val checkOutputNotesRegex = Regex("""//.+""")

    /**
     * 输出变量匹配的内容。
     * @param outputTextVariable String
     * @param outputText String
     * @param notificationText String
     * @return String
     */
    fun outputText(
        outputTextVariable: String,
        outputText: String,
        notificationText: String,
    ): String {
        var outputTextTemp = outputText
        checkOutputVariableRegex.findAll(outputTextVariable).forEach {
            // 获取变量名
            val variableKey = it.value.replace(Regex(""" = .+"""), "")
            // 获取变量内容
            val variableValue = it.value.replace(Regex("""\$.+ = """), "")
            val value =
                Regex(variableValue).find(notificationText)?.value
                    ?: ""
            outputTextTemp = outputTextTemp.replace(variableKey, value)
        }
        return outputTextTemp
    }

    /**
     * 返回正确的变量。
     * @param variable String
     * @return String
     */
    fun correctVariable(variable: String): String {
        var temp = ""
        checkOutputVariableRegex.findAll(variable).forEach {
            temp = it.value
        }
        return temp
    }

    /**
     * 返回正确的变量名。
     * @param variable String
     * @return String
     */
    fun correctVariableName(variable: String): String {
        var temp = ""
        checkOutputVariableNameRegex.findAll(variable).forEach {
            temp = it.value
        }
        return temp
    }

    /**
     * 返回变量描述
     * @param notes String
     * @return String
     */
    fun correctNotes(notes: String): String {
        var temp = ""
        checkOutputNotesRegex.findAll(notes).forEach {
            temp = it.value
        }
        return temp
    }

    /**
     * 返回变量描述和变量名。
     * @param outputVariable String
     * @return List<Pair<String, String>>
     */
    fun descriptionVariableNames(outputVariable: String): Map<String, String> {
        val outputText = outputVariable.split("\n")
        val tempMap = mutableMapOf<String, String>()
        for (i in 0..outputText.size step 2) {
            if (i >= outputText.size) continue
            var notesText = ""
            var variableText = ""
            val notes = outputText[i]
            val correctNotes = correctNotes(notes)
            val correctVariableName = correctVariableName(notes)
            if (correctNotes.isNotEmpty() && correctVariableName.isEmpty()) {
                notesText = correctNotes.replace("// ", "")
            }
            if (correctNotes.isEmpty() && correctVariableName.isNotEmpty()) {
                if (notesText.isEmpty()) {
                    notesText = correctVariableName.replace(" = ", "")
                }
                variableText = correctVariableName.replace(" = ", "")
            }

            if (i + 1 < outputText.size) {
                if (notesText.isNotEmpty() && variableText.isNotEmpty()) {
                    tempMap[notesText] = variableText
                    notesText = ""
                    variableText = ""
                }
                val variable = outputText[i + 1]
                val correctNotes = correctNotes(variable)
                val correctVariableName = correctVariableName(variable)
                if (correctNotes.isNotEmpty() && correctVariableName.isEmpty()) {
                    notesText = correctNotes.replace("// ", "")
                }
                if (correctNotes.isEmpty() && correctVariableName.isNotEmpty()) {
                    if (notesText.isEmpty()) {
                        notesText = correctVariableName.replace(" = ", "")
                    }
                    variableText = correctVariableName.replace(" = ", "")
                }
            }
            tempMap[notesText] = variableText
        }

        return tempMap
    }

    @SuppressLint("SimpleDateFormat")
    fun outputTexts(
        notificationInfo: SimpleStatusBarNotification,
        output: RuleOutputData,
        useVariable: String,
        packageName: String
    ): String {
        var outputTempText = ""
        if (notificationInfo.title.isNotEmpty()) {
            outputTempText = outputText(
                output.titleVariable,
                useVariable,
                notificationInfo.title
            )
        } else {
            output.titleVariable.parseVariableKeys().map {
                outputTempText = outputTempText.replace(it, "")
            }
        }

        if (notificationInfo.subtitle.isNotEmpty()) {
            outputTempText = outputText(
                output.subtitleVariable,
                outputTempText,
                notificationInfo.subtitle
            )
        } else {
            output.subtitleVariable.parseVariableKeys().map {
                outputTempText = outputTempText.replace(it, "")
            }
        }

        if (notificationInfo.content.isNotEmpty()) {
            outputTempText = outputText(
                output.contentVariable,
                outputTempText,
                notificationInfo.content
            )
        } else {
            output.contentVariable.parseVariableKeys().map {
                outputTempText = outputTempText.replace(it, "")
            }
        }

        val notificationDate = notificationInfo.createDate.toLong()
        val nowDate = Date()

        return outputTempText.replace(
            "\$app",
            ApplicationUtils(MyApplication.myContext, packageName).getName().toString()
        ).replace(
            "\$channelId",
            notificationInfo.channelId,
        ).replace(
            "\$date",
            SimpleDateFormat("yyyy-MM-dd").format(notificationDate)
        ).replace(
            "\$time",
            SimpleDateFormat("HH:mm:ss").format(notificationDate)
        ).replace(
            "\$timestamp",
            System.currentTimeMillis().toString()
        ).replace(
            "\$year",
            SimpleDateFormat("yyyy").format(notificationDate)
        ).replace(
            "\$month",
            SimpleDateFormat("MM").format(notificationDate)
        ).replace(
            "\$day",
            SimpleDateFormat("dd").format(notificationDate)
        ).replace(
            "\$hour",
            SimpleDateFormat("HH").format(notificationDate)
        ).replace(
            "\$minute",
            SimpleDateFormat("mm").format(notificationDate)
        ).replace(
            "\$second",
            SimpleDateFormat("ss").format(notificationDate)
        ).replace(
            "\$millisecond",
            SimpleDateFormat("SSS").format(notificationDate)
        ).replace(
            "\$nowDate",
            SimpleDateFormat("yyyy-MM-dd").format(nowDate)
        ).replace(
            "\$nowTime",
            SimpleDateFormat("HH:mm:ss").format(nowDate)
        ).replace(
            "\$nowTimestamp",
            System.currentTimeMillis().toString()
        ).replace(
            "\$nowYear",
            SimpleDateFormat("yyyy").format(nowDate)
        ).replace(
            "\$nowMonth",
            SimpleDateFormat("MM").format(nowDate)
        ).replace(
            "\$nowDay",
            SimpleDateFormat("dd").format(nowDate)
        ).replace(
            "\$nowHour",
            SimpleDateFormat("HH").format(nowDate)
        ).replace(
            "\$nowMinute",
            SimpleDateFormat("mm").format(nowDate)
        ).replace(
            "\$nowSecond",
            SimpleDateFormat("ss").format(nowDate)
        ).replace(
            "\$nowMillisecond",
            SimpleDateFormat("SSS").format(nowDate)
        )
    }

}