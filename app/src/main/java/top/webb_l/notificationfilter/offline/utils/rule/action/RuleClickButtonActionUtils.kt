package top.webb_l.notificationfilter.offline.utils.rule.action

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.graphics.PixelFormat
import android.provider.Settings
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
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleButtonData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOutputData
import top.webb_l.notificationfilter.offline.model.notifications.SimpleStatusBarNotification
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotificationData
import top.webb_l.notificationfilter.offline.utils.rule.output.OutputMatchNotification

class RuleClickButtonActionUtils(private val context: Context) : RuleSaveErrorUtils {
    private val windowManager by lazy {
        context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }
    private var openNotificationState = true
    private var openButtonState = true
    private val shared = MyApplication.sharedPreferenceUtils.shared
    private val mainScope = MainScope()

    fun runAction(
        rUid: String,
        clickButton: RuleButtonData,
        notificationId: Long,
        actions: Array<Notification.Action>?,
        output: RuleOutputData,
        notificationInfo: SimpleStatusBarNotification,
        packageName: String,
    ) {
        if (actions == null) return

        val delayedSeconds = clickButton.time * 1000L
        val isShowButtonTips = shared.getBoolean("show_open_button_tips", false)
        val showSuspended = shared.getBoolean("show_suspended_button", false)
        val buttonGroup = clickButton.buttonGroup

        mainScope.launch {
            try {
                actions.forEach { action ->
                    val button = action.title.toString()
                    if (
                        button.isNotEmpty() &&
                        buttonGroup.contains(button)
                    ) {
//                        val intent = Intent().apply {
//                            flags = Intent.FLAG_RECEIVER_FOREGROUND
//                        }
//                        RemoteInput.addResultsToIntent(action.remoteInputs, intent,  Bundle().apply {
//                            putString(action.remoteInputs[0].resultKey,"通知过滤")
//                        })
//                        action.actionIntent.send(context,0,intent)

                        val tips = OutputMatchNotification.outputTexts(
                            notificationInfo,
                            output,
                            clickButton.tipText,
                            packageName
                        ).replace("\$button", button)
                        if (isShowButtonTips) {
                            if (showSuspended) {
                                openButtonState = true
                                if (Settings.canDrawOverlays(context)) {
                                    val view = showNotificationTips(tips)
                                    delay(delayedSeconds)
                                    windowManager.removeView(view)
                                } else {
                                    saveErrorMessage(rUid, notificationId)
                                }
                                if (openButtonState) action.actionIntent.send()
                            } else {
                                Toast.makeText(
                                    context,
                                    tips,
                                    Toast.LENGTH_SHORT
                                ).show()
                                action.actionIntent.send()
                            }
                        } else {
                            action.actionIntent.send()
                        }
                    }
                }
            } catch (e: PendingIntent.CanceledException) {
                saveErrorMessage(rUid, notificationId, errorMessage = e.toString())
            } catch (e: Exception) {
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

    fun testAction(
        clickButton: RuleButtonData,
        notificationInfo: RuleActionTestNotificationData,
    ) {
        val actions = notificationInfo.statusBarNotification.notification.actions ?: return

        val delayedSeconds = clickButton.time * 1000L
        val isShowButtonTips = shared.getBoolean("show_open_button_tips", false)
        val showSuspended = shared.getBoolean("show_suspended_button", false)
        val buttonGroup = clickButton.buttonGroup

        mainScope.launch {
            try {
                actions.forEach { action ->
                    val button = action.title.toString()
                    if (
                        button.isNotEmpty() &&
                        buttonGroup.contains(button)
                    ) {

                        if (isShowButtonTips) {
                            if (showSuspended) {
                                openButtonState = true
                                if (Settings.canDrawOverlays(context)) {
                                    val view = showNotificationTips(clickButton.tipText)
                                    delay(delayedSeconds)
                                    windowManager.removeView(view)
                                }
                                if (openButtonState) action.actionIntent.send()
                            } else {
                                Toast.makeText(
                                    context,
                                    clickButton.tipText,
                                    Toast.LENGTH_SHORT
                                ).show()
                                action.actionIntent.send()
                            }
                        } else {
                            action.actionIntent.send()
                        }
                    }
                }
            } catch (_: Exception) {
            }
            cancel()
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