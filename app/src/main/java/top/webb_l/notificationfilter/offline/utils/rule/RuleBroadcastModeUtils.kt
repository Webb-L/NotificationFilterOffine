package top.webb_l.notificationfilter.offline.utils.rule

import android.content.Context
import top.webb_l.notificationfilter.offline.MyApplication.Companion.sharedPreferenceUtils
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleEventData
import top.webb_l.notificationfilter.offline.data.export_and_import.FilterRuleData

object RuleBroadcastModeUtils {
    fun replaceEvent(event: Short): Short {
        val ruleBroadcastModeReplaceActions = RuleEventData.ruleBroadcastMode.map {
            it.toString()
        }.toSet()
        return if (
            (sharedPreferenceUtils.shared.getStringSet(
                "ruleBroadcastModeReplaceActions",
                ruleBroadcastModeReplaceActions
            ) ?: ruleBroadcastModeReplaceActions).map {
                it.toShort()
            }.contains(event)
        ) RuleEventData.BROADCAST_NOTIFICATION else event
    }

    fun settingBroadcast(context: Context, event: Short, ruleData: FilterRuleData) =
        ruleData.apply {
            val ruleBroadcastModeReplaceActions = RuleEventData.ruleBroadcastMode.map {
                it.toString()
            }.toSet()
            if (
                (sharedPreferenceUtils.shared.getStringSet(
                    "ruleBroadcastModeReplaceActions",
                    ruleBroadcastModeReplaceActions
                ) ?: ruleBroadcastModeReplaceActions).map {
                    it.toShort()
                }.contains(event) &&
                broadcast != null
            ) {

                val scenes = setOf(
                    context.getString(R.string.do_not_disturb_mode),
                    context.getString(R.string.quiet_mode),
                    context.getString(R.string.vibration_mode),
                )
                val sceneString = (sharedPreferenceUtils.shared.getStringSet(
                    "ruleBroadcastModeScenes",
                    scenes
                ) ?: scenes)
                broadcast.scenes = mutableListOf<Int>().apply {
                    for (scene in sceneString) {
                        val indexOf = scenes.indexOf(scene)
                        if (indexOf != -1) add(indexOf)
                    }
                }
                broadcast.text = when (event) {
                    RuleEventData.SHARE_NOTIFICATION -> {
                        var text = ""
                        ruleData.share?.apply {
                            if (this.title.isNotEmpty())
                                text += this.title + "\n"
                            if (this.subtitle.isNotEmpty())
                                text += this.subtitle + "\n"
                            if (this.content.isNotEmpty())
                                text += this.content
                        }
                        text
                    }
                    RuleEventData.FIXED_NOTIFICATION -> {
                        var text = ""
                        ruleData.fixed?.apply {
                            if (this.title.isNotEmpty())
                                text += this.title + "\n"
                            if (this.subtitle.isNotEmpty())
                                text += this.subtitle + "\n"
                            if (this.content.isNotEmpty())
                                text += this.content
                        }
                        text
                    }
                    RuleEventData.TIP_NOTIFICATION -> {
                        var text = ""
                        ruleData.tip?.apply {
                            if (this.title.isNotEmpty())
                                text += this.title + "\n"
                            if (this.subtitle.isNotEmpty())
                                text += this.subtitle + "\n"
                            if (this.content.isNotEmpty())
                                text += this.content
                        }
                        text
                    }

                    RuleEventData.COPY_NOTIFICATION -> ruleData.copy?.text ?: ""
                    RuleEventData.BARRAGE_NOTIFICATION -> {
                        var text = ""
                        ruleData.barrage?.apply {
                            if (this.title.isNotEmpty())
                                text += this.title + "\n"
                            if (this.subtitle.isNotEmpty())
                                text += this.subtitle + "\n"
                            if (this.content.isNotEmpty())
                                text += this.content
                        }
                        text
                    }
                    RuleEventData.POPUP_NOTIFICATION -> {
                        var text = ""
                        ruleData.popup?.apply {
                            if (this.title.isNotEmpty())
                                text += this.title + "\n"
                            if (this.subtitle.isNotEmpty())
                                text += this.subtitle + "\n"
                            if (this.content.isNotEmpty())
                                text += this.content
                        }
                        text
                    }

                    RuleEventData.TOAST_NOTIFICATION -> ruleData.toast?.text ?: ""
                    else -> "\$t_all \$s_all \$c_all"
                }
            }
        }
}