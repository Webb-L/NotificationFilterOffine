package top.webb_l.notificationfilter.offline.ui.activity.local.rules.action

import android.annotation.SuppressLint
import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Intent
import android.content.res.Resources
import android.util.DisplayMetrics
import android.util.Log
import android.widget.RemoteViews
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AssistChip
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import top.webb_l.notificationfilter.offline.ui.component.LocalImage
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.service.rules.RuleOpenWidgetActionService
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.RuleOpenWidgetViewActivity
import top.webb_l.notificationfilter.offline.ui.component.CustomBanner
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.ui.theme.Typography
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleOpenWidgetActionViewModel
import kotlin.math.roundToInt

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterialApi::class, ExperimentalLayoutApi::class
)
@Composable
fun RuleOpenWidgetActionPage(
    config: String?,
    onBack: (json: String) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val bottomSheetScaffoldState = rememberBottomSheetScaffoldState()
    val scope = rememberCoroutineScope()
    var moreSettings by remember {
        mutableStateOf(
            MyApplication.sharedPreferenceUtils.shared.getBoolean(
                "open_page_show_status", false
            )
        )
    }
    var testWidget = false

    var selectWidget by remember {
        mutableStateOf<AppWidgetProviderInfo?>(null)
    }

    val context = LocalContext.current
    val outMetrics = DisplayMetrics()
    (context as Activity).windowManager.defaultDisplay.getMetrics(outMetrics)
    val widthPixels: Int = outMetrics.widthPixels
    val heightPixels: Int = outMetrics.heightPixels
    val widgetManager: AppWidgetManager by lazy {
        context.getSystemService(AppWidgetManager::class.java)
    }

    val appWidgetHost: AppWidgetHost by lazy {
        AppWidgetHost(context, 1204)
    }
    val widgets = mutableMapOf<String, MutableList<AppWidgetProviderInfo>>().apply {
        for (installedProvider in widgetManager.installedProviders) {
            val packageName = installedProvider.provider.packageName
            if (!containsKey(packageName)) {
                this[packageName] = mutableListOf()
            }
            this[packageName]?.add(installedProvider)
        }
    }

    val viewModel = RuleOpenWidgetActionViewModel()
    viewModel.bind(config)
    BackHandler {
        onBack(viewModel.toJson())
    }
    if (viewModel.widgetId == 0) {
        viewModel.widgetId = appWidgetHost.allocateAppWidgetId()
    }
    var showTips by remember {
        mutableStateOf(
            MyApplication.sharedPreferenceUtils.shared.getBoolean(
                "RuleOpenWidgetActivity_showTips",
                true
            )
        )
    }

    val displayType by viewModel.displayType.collectAsState()
    val locationType by viewModel.locationType.collectAsState()
    val alpha by viewModel.alpha.collectAsState()
    val width by viewModel.width.collectAsState()
    val height by viewModel.height.collectAsState()
    val x by viewModel.x.collectAsState()
    val y by viewModel.y.collectAsState()
    selectWidget = widgetManager.getAppWidgetInfo(viewModel.widgetId)

    val rememberLauncherForActivityResult =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (selectWidget!!.configure != null) {
                appWidgetHost.startAppWidgetConfigureActivityForResult(
                    context,
                    viewModel.widgetId,
                    0,
                    1204,
                    null
                )
            }

            if (testWidget) {
                when (displayType) {
                    1 -> context.startService(Intent(
                        context,
                        RuleOpenWidgetActionService::class.java
                    ).apply {
                        putExtra("location", locationType)
                        putExtra("alpha", alpha)
                        putExtra("width", width)
                        putExtra("height", height)
                        putExtra("id", viewModel.widgetId)
                    })

                    else -> context.startActivity(
                        Intent(
                            context,
                            RuleOpenWidgetViewActivity::class.java
                        ).apply {
                            flags = Intent.FLAG_ACTIVITY_MULTIPLE_TASK
                            putExtra("location", locationType)
                            putExtra("alpha", alpha)
                            Log.e(
                                "TAG",
                                "RuleOpenWidgetActionPage: $width $height ${viewModel.widgetId}"
                            )
                            putExtra("width", width)
                            putExtra("height", height)
                            putExtra("id", viewModel.widgetId)
                        })
                }
            }
        }

    NotificationFilterTheme {
        BottomSheetScaffold(
            scaffoldState = bottomSheetScaffoldState,
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            contentColor = MaterialTheme.colorScheme.background,
            containerColor = MaterialTheme.colorScheme.background,
            sheetContainerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(scrollBehavior = scrollBehavior,
                    title = { Text(stringResource(R.string.open_widget_action)) },
                    navigationIcon = {
                        IconButton({
                            onBack(viewModel.toJson())
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                        }
                    },
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            sheetPeekHeight = 0.dp,
            sheetContent = {
                LazyColumn {
                    item {
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                    widgets.forEach { (packageName, appWidgetProviderInfos) ->
                        item(key = packageName) {
                            Box(
                                modifier = Modifier.padding(
                                    horizontal = 16.dp,
                                    vertical = 8.dp
                                )
                            ) {
                                WidgetSelectItem(packageName, appWidgetProviderInfos) {
                                    selectWidget = it
                                    viewModel.updateWidth(it.minWidth)
                                    viewModel.updateHeight(it.minHeight)
                                    viewModel.packageName = selectWidget!!.provider.packageName
                                    viewModel.className = selectWidget!!.provider.className
                                    scope.launch {
                                        bottomSheetScaffoldState.bottomSheetState.expand()
                                    }
                                }
                            }
                        }
                    }
                }
            },
            content = {
                Scaffold(
                    bottomBar = {
                        BottomAppBar(
                            actions = {
                                Spacer(modifier = Modifier.width(8.dp))
//                        Switch(checked = moreSettings, onCheckedChange = {
//                            moreSettings = it
//                            sharedPreferenceUtils.edit.putBoolean(
//                                "open_page_show_status", it
//                            ).apply()
//                        })
                                Button(
                                    enabled = selectWidget != null,
                                    onClick = {
                                        rememberLauncherForActivityResult.launch(
                                            Intent(
                                                AppWidgetManager.ACTION_APPWIDGET_BIND
                                            ).apply {
                                                putExtra(
                                                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                                                    viewModel.widgetId
                                                )
                                                putExtra(
                                                    AppWidgetManager.EXTRA_APPWIDGET_PROVIDER,
                                                    selectWidget!!.provider
                                                )
                                            })
                                        testWidget = false
                                    }
                                ) {
                                    Text(stringResource(android.R.string.ok))
                                }
                            },
                            floatingActionButton = {
                                ExtendedFloatingActionButton(onClick = {
                                    if (selectWidget != null) {
                                        rememberLauncherForActivityResult.launch(
                                            Intent(
                                                AppWidgetManager.ACTION_APPWIDGET_BIND
                                            ).apply {
                                                putExtra(
                                                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                                                    viewModel.widgetId
                                                )
                                                putExtra(
                                                    AppWidgetManager.EXTRA_APPWIDGET_PROVIDER,
                                                    selectWidget!!.provider
                                                )
                                            })

                                        testWidget = true
                                    }
                                },
                                    elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation(),
                                    icon = { Icon(Icons.AutoMirrored.Filled.Send, null) },
                                    text = { Text(stringResource(R.string.test_action)) })
                            })
                    }
                ) {
                    Column(Modifier.padding(it)) {
                        if (showTips) {
                            CustomBanner(
                                button2Text = stringResource(android.R.string.ok),
                                button2ClickListener = {
                                    MyApplication.sharedPreferenceUtils.edit.putBoolean(
                                        "RuleOpenWidgetActivity_showTips",
                                        false
                                    ).apply()
                                    showTips = false
                                }
                            ) {
                                Text(stringResource(R.string.RuleOpenWidgetActivityFirstOpenTips))
                            }
                        }
                        Box(modifier = Modifier.padding(16.dp)) {
                            Card(shape = RoundedCornerShape(25.dp)) {
                                Box(
                                    Modifier
                                        .fillMaxWidth(1f)
                                        .height(600.dp)
                                ) {
                                    if (selectWidget != null) {
                                        Column(
                                            Modifier
                                                .padding(16.dp)
                                                .align(
                                                    when (locationType) {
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
                                                ),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            if (selectWidget!!.initialLayout != 0) {
                                                AndroidView(
                                                    factory = {
                                                        RemoteViews(
                                                            selectWidget!!.provider.packageName,
                                                            selectWidget!!.initialLayout
                                                        ).apply(it, null)
                                                    }, Modifier
                                                        .alpha(alpha / 100F)
                                                        .width((width / Resources.getSystem().displayMetrics.density).dp)
                                                        .height((height / Resources.getSystem().displayMetrics.density).dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = selectWidget!!.loadLabel(
                                                    context.packageManager
                                                ), style = Typography.titleMedium
                                            )
                                        }

                                        Box(
                                            Modifier
                                                .padding(8.dp)
                                                .align(Alignment.TopEnd)
                                        ) {
                                            ElevatedCard(shape = RoundedCornerShape(25.dp)) {
                                                IconButton(onClick = {
                                                    selectWidget = null
                                                    appWidgetHost.deleteAppWidgetId(viewModel.widgetId)
                                                    viewModel.widgetId =
                                                        appWidgetHost.allocateAppWidgetId()
                                                }, Modifier.size(24.dp)) {
                                                    Icon(
                                                        Icons.Default.Close,
                                                        contentDescription = null
                                                    )
                                                }
                                            }
                                        }

                                    } else {
                                        IconButton(
                                            onClick = {
                                                scope.launch {
                                                    bottomSheetScaffoldState.bottomSheetState.expand()
                                                }
                                            }, Modifier.align(
                                                when (locationType) {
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
                                            Icon(
                                                Icons.Default.Add,
                                                contentDescription = null,
                                                Modifier.size(50.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Column(Modifier.padding(horizontal = 16.dp)) {
                            Text(stringResource(R.string.display_method_text))
                            FlowRow {
                                listOf(
                                    stringResource(R.string.barrage),
                                    stringResource(R.string.float_window)
                                ).forEachIndexed { index, text ->
                                    AssistChip(
                                        onClick = { viewModel.updateDisplayType(index) },
                                        label = { Text(text) },
                                        modifier = Modifier.padding(horizontal = 4.dp),
                                        shape = RoundedCornerShape(25.dp),
                                        leadingIcon = {
                                            if (displayType == index) {
                                                Icon(
                                                    Icons.Default.CheckCircle,
                                                    contentDescription = null
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }
                        Column(Modifier.padding(horizontal = 16.dp)) {
                            Text(stringResource(R.string.display_position_text))
                            FlowRow {
                                listOf(
                                    stringResource(R.string.custom),
                                    stringResource(R.string.top_start),
                                    stringResource(R.string.top_center),
                                    stringResource(R.string.top_end),
                                    stringResource(R.string.center_start),
                                    stringResource(R.string.center),
                                    stringResource(R.string.center_end),
                                    stringResource(R.string.bottom_start),
                                    stringResource(R.string.bottom_center),
                                    stringResource(R.string.bottom_end),
                                ).forEachIndexed { index, text ->
                                    if (index != 0) {
                                        AssistChip(
                                            onClick = { viewModel.updateLocationType(index) },
                                            label = { Text(text) },
                                            modifier = Modifier.padding(horizontal = 4.dp),
                                            shape = RoundedCornerShape(25.dp),
                                            leadingIcon = {
                                                if (locationType == index) {
                                                    Icon(
                                                        Icons.Default.CheckCircle,
                                                        contentDescription = null
                                                    )
                                                }
                                            }
                                        )
                                    }
                                }

                            }
                        }
                        Column(Modifier.padding(horizontal = 16.dp)) {
                            Text(stringResource(R.string.alpha_text, alpha))

                            Slider(
                                modifier = Modifier.semantics {
                                    contentDescription = "Localized Description"
                                },
                                value = alpha.toFloat(),
                                onValueChange = { viewModel.updateAlpha(it.roundToInt()) },
                                valueRange = 0f..100f,
                                onValueChangeFinished = {},
                                steps = 4
                            )
                        }
                        Column(Modifier.padding(horizontal = 16.dp)) {
                            Text(stringResource(R.string.width_text, width))

                            Slider(
                                modifier = Modifier.semantics {
                                    contentDescription = "Localized Description"
                                },
                                value = width.toFloat(),
                                onValueChange = { viewModel.updateWidth(it.roundToInt()) },
                                valueRange = 0f..widthPixels.toFloat(),
                                onValueChangeFinished = {},
                            )
                        }
                        Column(Modifier.padding(horizontal = 16.dp)) {
                            Text(stringResource(R.string.height_text, height))

                            Slider(
                                modifier = Modifier.semantics {
                                    contentDescription = "Localized Description"
                                },
                                value = height.toFloat(),
                                onValueChange = { viewModel.updateHeight(it.roundToInt()) },
                                valueRange = 0f..heightPixels.toFloat(),
                                onValueChangeFinished = {},
                            )
                        }
                    }
                    /*LazyColumn(Modifier.padding(it)) {
                        item {
                            if (showTips) {
                                CustomBanner(
                                    button2Text = stringResource(android.R.string.ok),
                                    button2ClickListener = {
                                        MyApplication.sharedPreferenceUtils.edit.putBoolean(
                                            "RuleOpenWidgetActivity_showTips",
                                            false
                                        ).apply()
                                        showTips = false
                                    }
                                ) {
                                    Text(stringResource(R.string.RuleOpenWidgetActivityFirstOpenTips))
                                }
                            }
                        }

                        // 选择小组件
                        item {
                            Box(modifier = Modifier.padding(16.dp)) {
                                Card(shape = RoundedCornerShape(25.dp)) {
                                    Box(
                                        Modifier
                                            .fillMaxWidth(1f)
                                            .height(600.dp)
                                    ) {
                                        if (selectWidget != null) {
                                            Column(
                                                Modifier
                                                    .padding(16.dp)
                                                    .align(
                                                        when (locationType) {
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
                                                    ),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                if (selectWidget!!.initialLayout != 0) {
                                                    AndroidView(
                                                        factory = {
                                                            RemoteViews(
                                                                selectWidget!!.provider.packageName,
                                                                selectWidget!!.initialLayout
                                                            ).apply(it, null)
                                                        }, Modifier
                                                            .alpha(alpha / 100F)
                                                            .width((width / Resources.getSystem().displayMetrics.density).dp)
                                                            .height((height / Resources.getSystem().displayMetrics.density).dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(
                                                    text = selectWidget!!.loadLabel(
                                                        context.packageManager
                                                    ), style = Typography.titleMedium
                                                )
                                            }

                                            Box(
                                                Modifier
                                                    .padding(8.dp)
                                                    .align(Alignment.TopEnd)
                                            ) {
                                                ElevatedCard(shape = RoundedCornerShape(25.dp)) {
                                                    IconButton(onClick = {
                                                        selectWidget = null
                                                        appWidgetHost.deleteAppWidgetId(viewModel.widgetId)
                                                        viewModel.widgetId =
                                                            appWidgetHost.allocateAppWidgetId()
                                                    }, Modifier.size(24.dp)) {
                                                        Icon(
                                                            Icons.Default.Close,
                                                            contentDescription = null
                                                        )
                                                    }
                                                }
                                            }

                                        } else {
                                            IconButton(
                                                onClick = {
                                                    scope.launch {
                                                        bottomSheetScaffoldState.bottomSheetState.expand()
                                                    }
                                                }, Modifier.align(
                                                    when (locationType) {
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
                                                Icon(
                                                    Icons.Default.Add,
                                                    contentDescription = null,
                                                    Modifier.size(50.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 显示方式
                        item {
                            Column(Modifier.padding(horizontal = 16.dp)) {
                                Text(stringResource(R.string.display_method_text))
                                FlowRow() {
                                    listOf(
                                        stringResource(R.string.barrage),
                                        stringResource(R.string.float_window)
                                    ).forEachIndexed { index, text ->
                                        AssistChip(
                                            onClick = { viewModel.updateDisplayType(index) },
                                            label = { Text(text) },
                                            modifier = Modifier.padding(horizontal = 4.dp),
                                            shape = RoundedCornerShape(25.dp),
                                            leadingIcon = {
                                                if (displayType == index) {
                                                    Icon(
                                                        Icons.Default.CheckCircle,
                                                        contentDescription = null
                                                    )
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // 显示位置
                        item {
                            Column(Modifier.padding(horizontal = 16.dp)) {
                                Text(stringResource(R.string.display_position_text))
                                FlowRow() {
                                    listOf(
                                        stringResource(R.string.custom),
                                        stringResource(R.string.top_start),
                                        stringResource(R.string.top_center),
                                        stringResource(R.string.top_end),
                                        stringResource(R.string.center_start),
                                        stringResource(R.string.center),
                                        stringResource(R.string.center_end),
                                        stringResource(R.string.bottom_start),
                                        stringResource(R.string.bottom_center),
                                        stringResource(R.string.bottom_end),
                                    ).forEachIndexed { index, text ->
                                        if (index != 0) {
                                            AssistChip(
                                                onClick = { viewModel.updateLocationType(index) },
                                                label = { Text(text) },
                                                modifier = Modifier.padding(horizontal = 4.dp),
                                                shape = RoundedCornerShape(25.dp),
                                                leadingIcon = {
                                                    if (locationType == index) {
                                                        Icon(
                                                            Icons.Default.CheckCircle,
                                                            contentDescription = null
                                                        )
                                                    }
                                                }
                                            )
                                        }
                                    }

                                }
                            }
                        }

                        // 小组件样式
                        item {
                            Column(Modifier.padding(horizontal = 16.dp)) {
                                Text(stringResource(R.string.alpha_text, alpha))

                                Slider(
                                    modifier = Modifier.semantics {
                                        contentDescription = "Localized Description"
                                    },
                                    value = alpha.toFloat(),
                                    onValueChange = { viewModel.updateAlpha(it.roundToInt()) },
                                    valueRange = 0f..100f,
                                    onValueChangeFinished = {},
                                    steps = 4
                                )
                            }

                            Column(Modifier.padding(horizontal = 16.dp)) {
                                Text(stringResource(R.string.width_text, width))

                                Slider(
                                    modifier = Modifier.semantics {
                                        contentDescription = "Localized Description"
                                    },
                                    value = width.toFloat(),
                                    onValueChange = { viewModel.updateWidth(it.roundToInt()) },
                                    valueRange = 0f..widthPixels.toFloat(),
                                    onValueChangeFinished = {},
                                )
                            }

                            Column(Modifier.padding(horizontal = 16.dp)) {
                                Text(stringResource(R.string.height_text, height))

                                Slider(
                                    modifier = Modifier.semantics {
                                        contentDescription = "Localized Description"
                                    },
                                    value = height.toFloat(),
                                    onValueChange = { viewModel.updateHeight(it.roundToInt()) },
                                    valueRange = 0f..heightPixels.toFloat(),
                                    onValueChangeFinished = {},
                                )
                            }
                        }
                    }*/
                }
            })
    }

}


@SuppressLint("UseCompatLoadingForDrawables")
@Composable
fun WidgetSelectItem(
    packageName: String,
    appWidgetProviderInfos: MutableList<AppWidgetProviderInfo>,
    addWidget: (AppWidgetProviderInfo) -> Unit
) {
    val context = LocalContext.current
    val applicationUtils = ApplicationUtils(context, packageName)

    Card(shape = RoundedCornerShape(25.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.Center) {
                LocalImage(
                    model = applicationUtils.getLogo(),
                    contentDescription = null,
                    Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("${applicationUtils.getName()}", style = Typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow {
                for (appWidgetProviderInfo in appWidgetProviderInfos) {
                    item(key = appWidgetProviderInfo.provider) {
                        Column(
                            Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ElevatedCard(
                                modifier = Modifier.size(100.dp),
                                shape = RoundedCornerShape(25.dp)
                            ) {
                                Column(
                                    Modifier
                                        .fillMaxSize(1f)
                                        .clickable {
                                            addWidget(appWidgetProviderInfo)
                                        },
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    LocalImage(
                                        model = context.packageManager.getResourcesForApplication(
                                            packageName
                                        )
                                            .getDrawable(
                                                if (appWidgetProviderInfo.previewImage > 0) appWidgetProviderInfo.previewImage else appWidgetProviderInfo.icon,
                                                context.theme
                                            ),
                                        contentDescription = null,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = appWidgetProviderInfo.loadLabel(context.packageManager),
                                style = Typography.titleSmall
                            )
                        }
                    }
                }
            }
        }
    }
}