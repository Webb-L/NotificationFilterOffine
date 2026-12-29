package top.webb_l.notificationfilter.offline.service.rules

import android.app.Service
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.core.view.setPadding
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOpenWidgetData
import top.webb_l.notificationfilter.offline.utils.rule.action.RuleOpenWidgetActionUtils

class RuleOpenWidgetActionService : Service() {
    private var appWidgetId = 0
    private val widgetManager: AppWidgetManager by lazy {
        getSystemService(AppWidgetManager::class.java)
    }
    private var openWidget: RuleOpenWidgetData? = null

    private val appWidgetHost: AppWidgetHost by lazy {
        AppWidgetHost(applicationContext, 1204)
    }

    override fun onBind(intent: Intent): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val myApplication = application as MyApplication
        if (myApplication.activity == null || intent == null) {
            stopSelf()
            return super.onStartCommand(intent, flags, startId)
        }

        appWidgetId = intent.getIntExtra("id", 0)
        if (appWidgetId == 0) {
            stopSelf()
            return super.onStartCommand(intent, flags, startId)
        }
        MainScope().launch {
            try {
                openWidget =
                    ruleDataBaseDao.ruleOpenWidgetActionConfigDao.queryModelByDisplayWidgetId(
                        1,
                        appWidgetId
                    ).toData()
            } catch (_: Exception) {
            }
            cancel()
        }
        val location = intent.getIntExtra("location", 0)
        val alpha = intent.getFloatExtra("alpha", 100F) / 100
        val appWidgetInfo = widgetManager.getAppWidgetInfo(appWidgetId)
        val width = intent.getIntExtra("width", appWidgetInfo.minWidth)
        val height = intent.getIntExtra("height", appWidgetInfo.minHeight)

        val windowManager = getSystemService(WindowManager::class.java)
        val floatContainer = LayoutInflater.from(applicationContext)
            .inflate(R.layout.float_rule_widget_container, null)

        val layoutParams = WindowManager.LayoutParams()
        layoutParams.type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        layoutParams.flags =
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE

        layoutParams.gravity = when (location) {
            1 -> Gravity.TOP or Gravity.START
            2 -> Gravity.TOP or Gravity.CENTER
            3 -> Gravity.TOP or Gravity.END
            4 -> Gravity.CENTER or Gravity.START
            5 -> Gravity.CENTER
            6 -> Gravity.CENTER or Gravity.END
            7 -> Gravity.BOTTOM or Gravity.START
            8 -> Gravity.BOTTOM or Gravity.CENTER
            9 -> Gravity.BOTTOM or Gravity.END
            else -> Gravity.CENTER
        }
        layoutParams.alpha = alpha
        layoutParams.format = PixelFormat.RGBA_8888

        val appWidgetHostView =
            appWidgetHost.createView(applicationContext, appWidgetId, appWidgetInfo).apply {
                setAppWidget(appWidgetId, appWidgetInfo)
            }

        floatContainer.findViewById<View>(R.id.close).setOnClickListener {
            windowManager.removeView(floatContainer)
            stopSelf()
            RuleOpenWidgetActionUtils.openWidgets.remove(openWidget)
        }
        floatContainer.findViewById<FrameLayout>(R.id.container).apply {
            addView(appWidgetHostView.apply {
                setPadding(0)
            })
            layoutParams.width = width
            layoutParams.height = height
        }
        windowManager.addView(floatContainer, layoutParams)

//        if (widgetManager.bindAppWidgetIdIfAllowed(appWidgetId, appWidgetInfo.provider)) {
//            val appWidgetHostView =
//                appWidgetHost.createView(applicationContext, appWidgetId, appWidgetInfo).apply {
//                    setAppWidget(appWidgetId, appWidgetInfo)
//                }
//            floatContainer.findViewById<View>(R.id.close).setOnClickListener {
//                windowManager.removeView(floatContainer)
//            }
//            floatContainer.findViewById<FrameLayout>(R.id.container).apply {
//                addView(appWidgetHostView.apply {
//                    setPadding(0)
//                })
//                layoutParams.width = width
//                layoutParams.height = height
//            }
//            windowManager.addView(floatContainer, layoutParams)
//
//        } else {
//            myApplication.activity!!.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
//                if (appWidgetInfo.configure != null) {
//                    appWidgetHost.startAppWidgetConfigureActivityForResult(
//                        (application as MyApplication).activity!!,
//                        appWidgetId,
//                        0,
//                        1204,
//                        null
//                    )
//                }
//
//                val appWidgetHostView =
//                    appWidgetHost.createView(applicationContext, appWidgetId, appWidgetInfo).apply {
//                        setAppWidget(appWidgetId, appWidgetInfo)
//                    }
//
//                val windowManager = getSystemService(WindowManager::class.java)
//                val floatContainer = LayoutInflater.from(applicationContext)
//                    .inflate(R.layout.float_rule_widget_container, null)
//                floatContainer.findViewById<View>(R.id.close).setOnClickListener {
//                    windowManager.removeView(floatContainer)
//                }
//                floatContainer.findViewById<FrameLayout>(R.id.container).apply {
//                    addView(appWidgetHostView.apply {
//                        setPadding(0)
//                    })
//                    layoutParams.width = appWidgetInfo.minWidth
//                    layoutParams.height = 500
//                }
//
//                windowManager.addView(floatContainer, layoutParams)
//            }.launch(Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
//                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
//                putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, appWidgetInfo.provider)
//            })
//        }
        return super.onStartCommand(intent, flags, startId)
    }

    override fun onCreate() {
        super.onCreate()
        appWidgetHost.startListening()
    }

    override fun onDestroy() {
        try {
            appWidgetHost.stopListening()
        } catch (_: Exception) {
        }
        super.onDestroy()
    }

}