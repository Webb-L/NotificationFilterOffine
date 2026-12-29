package top.webb_l.notificationfilter.offline.utils.rule.action

import android.content.Context
import android.graphics.PixelFormat
import android.provider.Settings
import android.service.notification.StatusBarNotification
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.adapter.local.rules.action.config.PopUpNotificationAdapter
import top.webb_l.notificationfilter.offline.base.WrapContentLinearLayoutManager
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOutputData
import top.webb_l.notificationfilter.offline.data.export_and_import.RulePopupData
import top.webb_l.notificationfilter.offline.model.notifications.SimpleStatusBarNotification
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotificationData
import top.webb_l.notificationfilter.offline.utils.rule.output.OutputMatchNotification
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.PopUpEventViewModel

class RulePopupActionUtils(private val context: Context) : RuleSaveErrorUtils {
    private val sharedPreference = MyApplication.sharedPreferenceUtils.shared
    private val mainScope = MainScope()
    private val popupLayoutParams = WindowManager.LayoutParams().apply {
        type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        format = PixelFormat.RGBA_8888
        gravity = Gravity.CENTER
        flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        width = ViewGroup.LayoutParams.MATCH_PARENT
        height = ViewGroup.LayoutParams.WRAP_CONTENT
    }
    private var popupView: RelativeLayout? = null
    private val popupNotificationAdapter = PopUpNotificationAdapter()
    private val windowManager by lazy {
        context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }

    init {
        mainScope.launch {
            popupNotificationAdapter.popupState.collect {
                if (it == 0 && popupView != null) {
                    windowManager.removeView(popupView)
                    popupNotificationAdapter.notifications.clear()
                    popupView = null
                }
            }
        }
    }

    suspend fun runAction(
        rUid: String,
        output: RuleOutputData,
        popup: RulePopupData?,
        notificationId: Long,
        notificationInfo: SimpleStatusBarNotification,
        packageName: String,
        sbn: StatusBarNotification,
    ) {
        val config = popup ?: RulePopupData()
        if (!Settings.canDrawOverlays(context)) {
            saveErrorMessage(rUid, notificationId)
            return
        }
        popupNotificationAdapter.notifications.add(
            PopUpEventViewModel(
                OutputMatchNotification.outputTexts(
                    notificationInfo,
                    output,
                    config.title,
                    packageName,
                ), OutputMatchNotification.outputTexts(
                    notificationInfo,
                    output,
                    config.subtitle,
                    packageName
                ), OutputMatchNotification.outputTexts(
                    notificationInfo,
                    output,
                    config.content,
                    packageName
                ),
                packageName,
                sbn
            )
        )

        if (popupView == null) {
            val viewGroup = LayoutInflater.from(context)
                .inflate(R.layout.popup_notification, null) as RelativeLayout
            viewGroup.findViewById<RecyclerView>(R.id.notifications).apply {
                adapter = popupNotificationAdapter
                layoutManager = WrapContentLinearLayoutManager(context)
            }
            popupView = viewGroup
            viewGroup.findViewById<View>(R.id.clear).setOnClickListener {
                windowManager.removeView(popupView)
                popupNotificationAdapter.notifications.clear()
                popupView = null
            }
            windowManager.addView(viewGroup, popupLayoutParams)
        }

        popupView?.findViewById<TextView>(R.id.title)?.text =
            context.getString(R.string.popup_notification_count, popupNotificationAdapter.itemCount)
        popupNotificationAdapter.popupState.value = popupNotificationAdapter.itemCount
        popupNotificationAdapter.notifyItemInserted(popupNotificationAdapter.itemCount)
    }

    suspend fun testAction(
        barrage: RulePopupData,
        notificationInfo: RuleActionTestNotificationData,
    ) {
        if (!Settings.canDrawOverlays(context)) return

        popupNotificationAdapter.notifications.add(
            PopUpEventViewModel(
                barrage.title,
                barrage.subtitle,
                barrage.content,
                notificationInfo.packageName,
                notificationInfo.statusBarNotification
            )
        )

        if (popupView == null) {
            val viewGroup = LayoutInflater.from(context)
                .inflate(R.layout.popup_notification, null) as RelativeLayout
            viewGroup.findViewById<RecyclerView>(R.id.notifications).apply {
                adapter = popupNotificationAdapter
                layoutManager = WrapContentLinearLayoutManager(context)
            }
            popupView = viewGroup
            viewGroup.findViewById<View>(R.id.clear).setOnClickListener {
                windowManager.removeView(popupView)
                popupNotificationAdapter.notifications.clear()
                popupView = null
            }
            windowManager.addView(viewGroup, popupLayoutParams)
        }

        popupView?.findViewById<TextView>(R.id.title)?.text =
            context.getString(R.string.popup_notification_count, popupNotificationAdapter.itemCount)
        popupNotificationAdapter.popupState.value = popupNotificationAdapter.itemCount
        popupNotificationAdapter.notifyItemInserted(popupNotificationAdapter.itemCount)
    }
}