package top.webb_l.notificationfilter.offline.utils.rule.action

import android.content.Context
import android.content.Intent
import kotlinx.coroutines.MainScope
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.data.RuleErrorTypeData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOpenWidgetData
import top.webb_l.notificationfilter.offline.service.rules.RuleOpenWidgetActionService
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.RuleOpenWidgetViewActivity

class RuleOpenWidgetActionUtils(private val context: Context) : RuleSaveErrorUtils {
    private val sharedPreference = MyApplication.sharedPreferenceUtils.shared
    private val mainScope = MainScope()

    suspend fun runAction(
        rUid: String,
        notificationId: Long,
        openWidget: RuleOpenWidgetData,
    ) {
        try {
            if (openWidgets.contains(openWidget))
                return

            when (openWidget.displayType) {
                1 -> context.startService(
                    Intent(
                        context,
                        RuleOpenWidgetActionService::class.java
                    ).apply {
                        putExtra("location", openWidget.locationType)
                        putExtra("alpha", openWidget.alpha)
                        putExtra("width", openWidget.width)
                        putExtra("height", openWidget.height)
                        putExtra("id", openWidget.widgetId)
                    })
                else -> context.startActivity(
                    Intent(
                        context,
                        RuleOpenWidgetViewActivity::class.java
                    ).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        addFlags(Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
                        putExtra("location", openWidget.locationType)
                        putExtra("alpha", openWidget.alpha)
                        putExtra("width", openWidget.width)
                        putExtra("height", openWidget.height)
                        putExtra("id", openWidget.widgetId)
                    })
            }
            openWidgets.add(openWidget)
        } catch (e: Exception) {
            saveErrorMessage(rUid, notificationId, RuleErrorTypeData.DANGER, e.toString())
        }
    }

    companion object {
        val openWidgets = mutableSetOf<RuleOpenWidgetData>()
    }
}