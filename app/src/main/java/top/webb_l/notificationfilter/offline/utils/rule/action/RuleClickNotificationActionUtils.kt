package top.webb_l.notificationfilter.offline.utils.rule.action

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.provider.Settings
import android.service.notification.StatusBarNotification
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.view.animation.AnimationUtils
import android.widget.TextView
import android.widget.Toast
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleErrorTypeData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleClickData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOutputData
import top.webb_l.notificationfilter.offline.model.notifications.SimpleStatusBarNotification
import top.webb_l.notificationfilter.offline.service.FilterNotificationListenerService
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotificationData
import top.webb_l.notificationfilter.offline.utils.rule.output.OutputMatchNotification

class RuleClickNotificationActionUtils(private val context: Context) : RuleSaveErrorUtils,
    ClickPendingIntent {
    private val windowManager by lazy {
        context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }
    private var openNotificationState = true
    private val shared = MyApplication.sharedPreferenceUtils.shared
    private val mainScope = MainScope()

    fun runAction(
        rUid: String,
        clickNotification: RuleClickData?,
        sbn: StatusBarNotification,
        notificationId: Long,
        notificationInfo: SimpleStatusBarNotification,
        output: RuleOutputData,
        packageName: String,
    ) {
        val config = clickNotification ?: RuleClickData()
        // 更新用户的设置。
        val delayedSeconds = config.time * 1000L

        sbn.notification?.let {
            val tips = OutputMatchNotification.outputTexts(
                notificationInfo,
                output,
                config.tipText,
                packageName
            )

            mainScope.launch {
                try {
                    if (config.tip) {
                        if (config.suspendedTip) {
                            openNotificationState = true
                            if (Settings.canDrawOverlays(context)) {
                                val view = showNotificationTips(tips)
                                delay(delayedSeconds)
                                windowManager.removeView(view)
                            } else {
                                saveErrorMessage(rUid, notificationId)
                            }
                            if (openNotificationState) {
                                clickPendingIntent(it)
                            }
                        } else {
                            Toast.makeText(
                                context,
                                tips,
                                Toast.LENGTH_SHORT
                            ).show()
                            clickPendingIntent(it)
                        }
                    } else {
                        clickPendingIntent(it)
                    }
                } catch (e: PendingIntent.CanceledException) {
                    // 打开失败，记录此次错误信息
                    FilterNotificationListenerService.notificationIntent.remove(
                        notificationId,
                        sbn
                    )
                    context.startActivity(
                        context.packageManager.getLaunchIntentForPackage(
                            packageName
                        )?.apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                    )
                    saveErrorMessage(rUid, notificationId, errorMessage = e.toString())
                } catch (e: Exception) {
                    //  打开失败，记录此次错误信息
                    FilterNotificationListenerService.notificationIntent.remove(
                        notificationId,
                        sbn
                    )
                    saveErrorMessage(
                        rUid,
                        notificationId,
                        RuleErrorTypeData.DANGER,
                        e.toString()
                    )
                }
                cancel()
            }
        }
    }

    fun testAction(
        clickNotification: RuleClickData,
        notificationInfo: RuleActionTestNotificationData,
    ) {
        // 更新用户的设置。
        val delayedSeconds = clickNotification.time * 1000L

        notificationInfo.statusBarNotification.notification?.let {
            val tips = clickNotification.tipText

            mainScope.launch {
                try {
                    if (clickNotification.tip) {
                        if (clickNotification.suspendedTip) {
                            openNotificationState = true
                            if (Settings.canDrawOverlays(context)) {
                                val view = showNotificationTips(tips)
                                delay(delayedSeconds)
                                windowManager.removeView(view)
                            }
                            if (openNotificationState) {
                                clickPendingIntent(it)
                            }
                        } else {
                            Toast.makeText(
                                context,
                                tips,
                                Toast.LENGTH_SHORT
                            ).show()
                            clickPendingIntent(it)
                        }
                    } else {
                        clickPendingIntent(it)
                    }
                } catch (e: PendingIntent.CanceledException) {
                    context.startActivity(
                        context.packageManager.getLaunchIntentForPackage(
                            notificationInfo.packageName
                        )?.apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                    )
                }
                cancel()
            }
        }
    }

    private fun showNotificationTips(tips: String): View? {
        val inflate =
            LayoutInflater.from(context)
                .inflate(R.layout.auto_click_notification_tip, null)
        val layoutParams = WindowManager.LayoutParams()
        layoutParams.type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        layoutParams.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        layoutParams.width = WindowManager.LayoutParams.WRAP_CONTENT
        layoutParams.height = WindowManager.LayoutParams.WRAP_CONTENT
        layoutParams.gravity = Gravity.BOTTOM
        layoutParams.format = PixelFormat.RGBA_8888
        layoutParams.y = 180
        inflate.animation = AnimationUtils.loadAnimation(
            context, android.R.anim.fade_in
        )
        inflate.findViewById<TextView>(R.id.content).text = tips
        inflate.findViewById<TextView>(R.id.cancel_open).setOnClickListener {
            windowManager.removeView(inflate)
            openNotificationState = false
        }
        windowManager.addView(inflate, layoutParams)
        return inflate
    }
}