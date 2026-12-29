package top.webb_l.notificationfilter.offline.utils.rule.action

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.*
import android.os.Build
import android.provider.Settings
import android.view.*
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONException
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleErrorTypeData
import top.webb_l.notificationfilter.offline.data.TempBarrage
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleBarrageData
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOutputData
import top.webb_l.notificationfilter.offline.databinding.ItemBarrageNotificationStyle1Binding
import top.webb_l.notificationfilter.offline.databinding.ItemBarrageNotificationStyle2Binding
import top.webb_l.notificationfilter.offline.extensions.encodeMD5
import top.webb_l.notificationfilter.offline.model.notifications.SimpleStatusBarNotification
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import top.webb_l.notificationfilter.offline.utils.rule.output.OutputMatchNotification
import java.util.stream.IntStream

class RuleBarrageActionUtils(private val context: Context) : RuleSaveErrorUtils {
    private val sharedPreference = MyApplication.sharedPreferenceUtils.shared
    private val windowManager by lazy {
        context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }
    private val layoutParams = WindowManager.LayoutParams().apply {
        type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        format = PixelFormat.RGBA_8888
        flags =
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        alpha = 0.8F
        gravity = Gravity.BOTTOM
        width = ViewGroup.LayoutParams.MATCH_PARENT
        height = ViewGroup.LayoutParams.MATCH_PARENT
    }
    private val layout: RelativeLayout = RelativeLayout(context)
    private var barrageCount = 0
    private var barrageScrollCount = 0
    private var barrageTopCount = 0
    private var barrageBottomCount = 0
    private val barrageTemp = mutableListOf<TempBarrage>()
    private val mainScope = MainScope()
    private val notificationKeys = mutableListOf<String>()

    init {
        /**
         * 重置数据。
         */
        mainScope.launch {
            repeat(Int.MAX_VALUE) {
                val scrollCount = barrageScrollCount
                val topCount = barrageTopCount
                val bottomCount = barrageBottomCount
                delay(5000)
                if (MyApplication.unlockStatus) {
                    if (barrageCount > 0 && barrageScrollCount == scrollCount) {
                        barrageScrollCount = 0
                    }
                    if (barrageCount > 0 && barrageTopCount == topCount) {
                        barrageTopCount = 0
                    }
                    if (barrageCount > 0 && barrageBottomCount == bottomCount) {
                        barrageBottomCount = 0
                    }
                    if (
                        barrageScrollCount == 0 &&
                        barrageTopCount == 0 &&
                        barrageBottomCount == 0
                    ) {
                        barrageCount = 0
                    }
                }
            }
        }

        mainScope.launch {
            for (i in IntStream.range(0, Int.MAX_VALUE)) {
                delay(500)
                if (MyApplication.unlockStatus) {
                    for (tempBarrage in barrageTemp.toList()) {
                        if (barrageTemp.isEmpty()) break
                        delay(300)
                        runAction(
                            tempBarrage.rUid,
                            tempBarrage.barrage,
                            tempBarrage.output,
                            tempBarrage.notificationId,
                            tempBarrage.packageName,
                            tempBarrage.notificationInfo,
                        )
                        barrageTemp.remove(tempBarrage)
                    }
                }
            }
        }
    }

    @SuppressLint("WrongConstant")
    suspend fun runAction(
        rUid: String,
        barrage: RuleBarrageData?,
        output: RuleOutputData,
        notificationId: Long,
        packageName: String,
        notificationInfo: SimpleStatusBarNotification,
    ) {
        val notificationKey =
            "${notificationInfo.title}${notificationInfo.subtitle}${notificationInfo.content}${notificationInfo.channelId}".encodeMD5()
        if (notificationKeys.contains(notificationKey)) return
        notificationKeys.add(notificationKey)

        val config = barrage ?: RuleBarrageData()

        val titleOutput = OutputMatchNotification.outputTexts(
            notificationInfo,
            output,
            config.title,
            packageName
        )

        val subtitleOutput = OutputMatchNotification.outputTexts(
            notificationInfo,
            output,
            config.subtitle,
            packageName
        )

        val contentOutput = OutputMatchNotification.outputTexts(
            notificationInfo,
            output,
            config.content,
            packageName
        )

        if (!Settings.canDrawOverlays(context)) {
            saveErrorMessage(rUid, notificationId)
            return
        }
        // 如果不是处于解锁状态就把通知保存起来。
        if (MyApplication.blackStatus || MyApplication.lockStatus) {
            barrageTemp.add(
                TempBarrage(
                    rUid,
                    config,
                    output,
                    notificationId,
                    packageName,
                    notificationInfo,
                )
            )
            return
        }
        try {
            execView(config, packageName, titleOutput, subtitleOutput, contentOutput)
        } catch (e: JSONException) {
            saveErrorMessage(rUid, notificationId, RuleErrorTypeData.DANGER, e.toString())
        } catch (e: Exception) {
            saveErrorMessage(rUid, notificationId, RuleErrorTypeData.DANGER, e.toString())
        }

        delay(100L)
        notificationKeys.remove(notificationKey)
    }

    fun execView(
        barrage: RuleBarrageData,
        packageName: String,
        titleOutput: String,
        subtitleOutput: String,
        contentOutput: String
    ) {
        if (layout.childCount == 0) {
            val displayHeight = sharedPreference.getInt("barrage_notification_height", 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val bounds = WindowMetrics(
                    windowManager.currentWindowMetrics.bounds,
                    windowManager.currentWindowMetrics.windowInsets
                ).bounds
                layoutParams.width = bounds.width()
                layoutParams.height = bounds.height() - displayHeight
            } else {
                layoutParams.width = windowManager.defaultDisplay.width
                layoutParams.height = windowManager.defaultDisplay.height - displayHeight
            }
            windowManager.addView(layout, layoutParams)
        }


        val view = if (barrage.style.type == 0) {
            val inflate = ItemBarrageNotificationStyle1Binding.inflate(
                LayoutInflater.from(context),
                null,
                false
            )
            inflate.style = barrage.style
            inflate.root as CardView
        } else {
            val inflate = ItemBarrageNotificationStyle2Binding.inflate(
                LayoutInflater.from(context),
                null,
                false
            )
            inflate.style = barrage.style
            inflate.root as CardView
        }
        view.setCardBackgroundColor(Color.parseColor(barrage.style.background.color))
        val applicationUtils = ApplicationUtils(context, packageName)
        view.findViewById<ImageView>(R.id.appIcon).setImageDrawable(applicationUtils.getLogo())
        if (barrage.style.type == 1) {
            view.findViewById<TextView>(R.id.appName).text = applicationUtils.getName()
        }
        // 通知标题
        view.findViewById<TextView>(R.id.title).apply {
            visibility =
                if (barrage.style.displayType.contains(1) && titleOutput.isNotEmpty()) View.VISIBLE else View.GONE
            text = titleOutput
            val titleStyle = barrage.style.fontStyle.filter { style -> style.displayType == 1 }
            if (titleStyle.isNotEmpty()) {
                textSize = titleStyle[0].size.toFloat()
                typeface = Typeface.defaultFromStyle(titleStyle[0].weight)
                if (titleStyle[0].types.contains(0)) {
                    setShadowLayer(1F, 2F, 2F, Color.parseColor(titleStyle[0].startColor))
                }
                if (titleStyle[0].types.contains(1)) {
                    val mLinearGradient = LinearGradient(
                        0F,
                        0F,
                        paint.textSize * text.length,
                        0F,
                        Color.parseColor(titleStyle[0].startColor),
                        Color.parseColor(titleStyle[0].endColor),
                        Shader.TileMode.MIRROR
                    )
                    paint.shader = mLinearGradient
                    invalidate()
                } else {
                    setTextColor(Color.parseColor(titleStyle[0].startColor))
                }
            }
        }
        // 通知副标题
        view.findViewById<TextView>(R.id.subtitle).apply {
            visibility =
                if (barrage.style.displayType.contains(2) && subtitleOutput.isNotEmpty()) View.VISIBLE else View.GONE
            text = subtitleOutput
            val subtitleStyle =
                barrage.style.fontStyle.filter { style -> style.displayType == 2 }
            if (subtitleStyle.isNotEmpty()) {
                textSize = subtitleStyle[0].size.toFloat()
                typeface = Typeface.defaultFromStyle(subtitleStyle[0].weight)
                if (subtitleStyle[0].types.contains(0)) {
                    setShadowLayer(1F, 2F, 2F, Color.parseColor(subtitleStyle[0].startColor))
                }
                if (subtitleStyle[0].types.contains(1)) {
                    val mLinearGradient = LinearGradient(
                        0F,
                        0F,
                        paint.textSize * text.length.toFloat(),
                        0F,
                        Color.parseColor(subtitleStyle[0].startColor),
                        Color.parseColor(subtitleStyle[0].endColor),
                        Shader.TileMode.MIRROR
                    )
                    paint.shader = mLinearGradient
                    invalidate()
                } else {
                    setTextColor(Color.parseColor(subtitleStyle[0].startColor))
                }
            }
        }
        // 通知内容
        view.findViewById<TextView>(R.id.content).apply {
            visibility =
                if (barrage.style.displayType.contains(3) && contentOutput.isNotEmpty()) View.VISIBLE else View.GONE
            text = contentOutput
            val contentStyle =
                barrage.style.fontStyle.filter { style -> style.displayType == 3 }
            if (contentStyle.isNotEmpty()) {
                textSize = contentStyle[0].size.toFloat()
                typeface = Typeface.defaultFromStyle(contentStyle[0].weight)
                if (contentStyle[0].types.contains(0)) {
                    setShadowLayer(1F, 2F, 2F, Color.parseColor(contentStyle[0].startColor))
                }
                if (contentStyle[0].types.contains(1)) {
                    val mLinearGradient = LinearGradient(
                        0F,
                        0F,
                        paint.textSize * text.length,
                        0F,
                        Color.parseColor(contentStyle[0].startColor),
                        Color.parseColor(contentStyle[0].endColor),
                        Shader.TileMode.MIRROR
                    )
                    paint.shader = mLinearGradient
                    invalidate()
                } else {
                    setTextColor(Color.parseColor(contentStyle[0].startColor))
                }
            }
        }

        view.x = 8000F
        layout.addView(view)
        val speed = barrage.speed
        val showTime = barrage.time * 1000L
        view.post {
            mainScope.launch {
                barrageCount++
                when (barrage.position) {
                    1 -> {
                        view.x = (layoutParams.width / 2 - view.width / 2).toFloat()
                        val y = (barrageBottomCount * view.height).toFloat()
                        if (y >= layoutParams.height - (view.height * 2)) {
                            view.y = 0F
                            barrageBottomCount = 0
                        } else {
                            view.y = y
                            barrageBottomCount++
                        }

                        repeat(((showTime - 400) / 200).toInt()) {
                            for (i in IntStream.range(0, Int.MAX_VALUE)) {
                                if (MyApplication.unlockStatus) {
                                    break
                                }
                                delay(300)
                            }
                            delay(200)
                        }

                        view.animation =
                            AnimationUtils.loadAnimation(context, android.R.anim.fade_out)
                        delay(400)
                    }

                    2 -> {
                        view.x = (layoutParams.width / 2 - view.width / 2).toFloat()
                        val y =
                            (layoutParams.height - (view.height * 2) - (view.height / 2)) - (barrageTopCount * view.height).toFloat()
                        if (y <= 0) {
                            view.y = 0F
                            barrageTopCount = 0
                        } else {
                            view.y = y
                            barrageTopCount++
                        }

                        repeat(((showTime - 400) / 200).toInt()) {
                            for (i in IntStream.range(0, Int.MAX_VALUE)) {
                                if (MyApplication.unlockStatus) {
                                    break
                                }
                                delay(300)
                            }
                            delay(200)
                        }

                        view.animation =
                            AnimationUtils.loadAnimation(context, android.R.anim.fade_out)
                        delay(400)
                    }

                    0 -> {
                        view.x = layoutParams.width.toFloat()
                        val y = (barrageScrollCount * view.height).toFloat()
                        if (y >= layoutParams.height - (view.height * 2)) {
                            view.y = 0F
                            barrageScrollCount = 0
                        } else {
                            view.y = y
                            barrageScrollCount++
                        }
                        repeat((view.x.toInt() + view.width) / speed) {
                            for (i in IntStream.range(0, Int.MAX_VALUE)) {
                                if (MyApplication.unlockStatus) {
                                    break
                                }
                                delay(300L)
                            }

                            view.x -= speed
                            delay(1000 / 60)
                        }
                    }
                }
                layout.removeView(view)
                if (layout.childCount == 0) {
                    windowManager.removeView(layout)
                }

                cancel()
            }
        }
    }
}