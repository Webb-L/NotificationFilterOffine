package top.webb_l.notificationfilter.offline.ui.activity.local.rules

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.content.res.Resources
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.export_and_import.RuleOpenWidgetData
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.utils.rule.action.RuleOpenWidgetActionUtils

class RuleOpenWidgetViewActivity : ComponentActivity() {
    private var appWidgetId = 0
    private var openWidget: RuleOpenWidgetData? = null
    private val widgetManager: AppWidgetManager by lazy {
        getSystemService(AppWidgetManager::class.java)
    }

    private val appWidgetHost: AppWidgetHost by lazy {
        AppWidgetHost(applicationContext, 1204)
    }

    private val appWidgetHostView = mutableStateOf<AppWidgetHostView?>(null)
    override fun onCreate(savedInstanceState: Bundle?) {
        appWidgetHost.startListening()
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        window.addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION)
        appWidgetId = intent.getIntExtra("id", 0)
        if (appWidgetId == 0) {
            RuleOpenWidgetActionUtils.openWidgets.remove(openWidget)
            finish()
        }
        MainScope().launch {
            try {
                openWidget =
                    ruleDataBaseDao.ruleOpenWidgetActionConfigDao.queryModelByDisplayWidgetId(
                        0,
                        appWidgetId
                    ).toData()
            } catch (_: Exception) {
            }
            cancel()
        }
        val location = intent.getIntExtra("location", 0)
        val alpha = intent.getFloatExtra("alpha", 100F) / 100

        try {
            val appWidgetInfo = widgetManager.getAppWidgetInfo(appWidgetId)
            val width = intent.getIntExtra("width", appWidgetInfo.minWidth)
            val height = intent.getIntExtra("height", appWidgetInfo.minHeight)

            appWidgetHostView.value =
                appWidgetHost.createView(applicationContext, appWidgetId, appWidgetInfo).apply {
                    setAppWidget(appWidgetId, appWidgetInfo)
                }


            setContent {
                NotificationFilterTheme {
                    Box(
                        Modifier
                            .fillMaxSize(1f)
                            .clickable {
                                RuleOpenWidgetActionUtils.openWidgets.remove(openWidget)
                                finish()
                            }
                    ) {
                        if (appWidgetHostView.value != null) {
                            Box(
                                modifier = Modifier.align(
                                    when (location) {
                                        1 -> Alignment.TopStart
                                        2 -> Alignment.TopCenter
                                        3 -> Alignment.TopEnd
                                        4 -> Alignment.CenterStart
                                        5 -> Alignment.Center
                                        6 -> Alignment.CenterEnd
                                        7 -> Alignment.BottomStart
                                        8 -> Alignment.BottomCenter
                                        9 -> Alignment.BottomEnd
                                        else -> Alignment.Center
                                    }
                                )
                            ) {
                                AndroidView(
                                    factory = {
                                        appWidgetHostView.value!!
                                    }, Modifier
                                        .alpha(alpha)
                                        .width((width / Resources.getSystem().displayMetrics.density).dp)
                                        .height((height / Resources.getSystem().displayMetrics.density).dp)
                                )
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("TAG", "onCreate: $e")
            Toast.makeText(
                this@RuleOpenWidgetViewActivity,
                getString(R.string.open_failure),
                Toast.LENGTH_SHORT
            ).show()
            RuleOpenWidgetActionUtils.openWidgets.remove(openWidget)
            finish()
        }
    }

    override fun onDestroy() {
        try {
            appWidgetHost.stopListening()
        } catch (_: Exception) {
        }
        RuleOpenWidgetActionUtils.openWidgets.remove(openWidget)
        super.onDestroy()
    }
}