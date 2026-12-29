package top.webb_l.notificationfilter.offline.ui.activity.local.notifications

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.text.TextUtils
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.sqlite.db.SimpleSQLiteQuery
import top.webb_l.notificationfilter.offline.ui.component.LocalImage
import com.himanshoe.charty.pie.PieChart
import com.himanshoe.charty.pie.config.PieConfig
import com.himanshoe.charty.pie.config.PieData
import kotlinx.coroutines.launch
import org.json.JSONObject
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.model.notifications.NotificationPieDataModel
import top.webb_l.notificationfilter.offline.paging.local.notifications.NotificationPagingSource
import top.webb_l.notificationfilter.offline.repository.local.NotificationRepository
import top.webb_l.notificationfilter.offline.service.FilterNotificationListenerService
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.RuleEditActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.RuleTestActivity
import top.webb_l.notificationfilter.offline.ui.component.*
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.ui.theme.Typography
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import java.io.File
import java.nio.charset.Charset

class NotificationActivity : ComponentActivity() {
    @SuppressLint("CoroutineCreationDuringComposition")
    @OptIn(
        ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class,
    )
    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)
        setContent {
            val scope = rememberCoroutineScope()
            var textState by rememberSaveable(stateSaver = TextFieldValue.Saver) {
                mutableStateOf(
                    TextFieldValue(
                        intent.getStringExtra("searchContent") ?: "",
                        TextRange(0, 0)
                    )
                )
            }
            val packages = remember { mutableStateListOf<Int>() }
            val sortColumnType = remember { mutableIntStateOf(5) }
            val notificationGroup = remember { mutableIntStateOf(6) }
            val notificationType = remember { mutableIntStateOf(0) }
            val sortType = remember { mutableIntStateOf(1) }

            val packageId = intent.getIntExtra("packageId", 0)
            if (packageId != 0) {
                packages.add(packageId)
                notificationGroup.value = 1
            }
            notificationType.value = if (intent.getBooleanExtra("isFilter", false)) 1 else 2


            val pieData = remember { mutableStateListOf<PieData>() }
            var notificationPackageCount: List<NotificationPieDataModel>
            val packageNotificationCount = mutableListOf<PackageNotificationCountData>()
            scope.launch {
                notificationPackageCount =
                    notificationDataBaseDao.notificationDao.queryPackageIdCounts()
                for (packageIdCount in notificationPackageCount) {
                    pieData.add(PieData(packageIdCount.count))

                    val simpleModel =
                        packageDataBaseDao.packageDao.querySimplePackageById(packageIdCount.packageId)

                    packageNotificationCount.add(
                        PackageNotificationCountData(
                            packageSimple = PackageSimpleData(
                                id = simpleModel.id,
                                icon = ApplicationUtils(
                                    applicationContext,
                                    simpleModel.packageName
                                ).getLogo(),
                                name = simpleModel.name,
                                packageName = simpleModel.packageName
                            ),
                            notificationCount = packageIdCount.count.toInt(),
                            unFilterCount = notificationDataBaseDao.notificationDao.queryPackageIdBySize(
                                packageIdCount.packageId,
                                true
                            ),
                            filterCount = notificationDataBaseDao.notificationDao.queryPackageIdBySize(
                                packageIdCount.packageId,
                                false
                            ),
                        )
                    )
                }
            }

            val snackbarHostState = remember { SnackbarHostState() }
            val notification: MutableState<NotificationCardData?> =
                remember { mutableStateOf(null) }

            val notificationLazyPagingItems = Pager(PagingConfig(10)) {
                NotificationPagingSource(
                    this,
                    packages.toList(),
                    textState.text,
                    notificationType.intValue,
                    notificationGroup.intValue,
                    sortColumnType.intValue,
                    sortType.intValue,
                )
            }.flow.collectAsLazyPagingItems()

            val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
            val bottomSheetScaffoldState =
                rememberBottomSheetScaffoldState(snackbarHostState = snackbarHostState)

            NotificationFilterTheme {
                val openDialog = remember { mutableStateOf(false) }
                val searchTypes = listOf(
                    R.string.not_group,
                    R.string.title,
                    R.string.subtitle,
                    R.string.content,
                    R.string.button,
                    R.string.notification_channel,
                    R.string.title_package
                )

                if (openDialog.value) {
                    FilterNotificationDialog(
                        openDialog,
                        textState,
                        notificationType,
                        searchTypes,
                        notificationGroup,
                        sortColumnType,
                        sortType,
                        packages,
                        notificationLazyPagingItems,
                        onSearchChange = {
                            textState = it
                        }
                    )
                }
                BottomSheetScaffold(
                    scaffoldState = bottomSheetScaffoldState,
                    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                    contentColor = colorScheme.background,
                    containerColor = colorScheme.background,
                    sheetContainerColor = colorScheme.background,
                    topBar = {
                        TopAppBar(
                            scrollBehavior = scrollBehavior,
                            title = { Text(stringResource(R.string.all_notification)) },
                            navigationIcon = {
                                IconButton({ finish() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                                }
                            },
                            actions = {
                                IconButton(onClick = {
                                    openDialog.value = true
                                }) {
                                    Icon(Icons.Default.FilterAlt, contentDescription = null)
                                }
                            }
                        )
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    sheetPeekHeight = 0.dp,
                    sheetContent = {
                        var showMoreInfo by remember {
                            mutableStateOf(if (bottomSheetScaffoldState.bottomSheetState.hasExpandedState) false else false)
                        }
                        Surface(
                            Modifier
                                .padding(
                                    top = 32.dp,
                                    start = 16.dp,
                                    end = 16.dp,
                                    bottom = 16.dp
                                )
                        ) {
                            if (!showMoreInfo) {
                                SheetNotificationView(
                                    notification,
                                    bottomSheetScaffoldState = bottomSheetScaffoldState,
                                    notificationGroup = notificationGroup,
                                    clickMore = { showMoreInfo = true }
                                ) { notificationLazyPagingItems.refresh() }
                            } else {
                                SheetNotificationMoreView(
                                    notification,
                                    clickMore = { showMoreInfo = false }
                                )
                            }
                        }
                    },
                    content = {
                        val pagerState = rememberPagerState(pageCount = {
                            2
                        })
                        Surface {
                            Modifier.fillMaxSize()
                            PaddingValues(0.dp)
                            HorizontalPager(state = pagerState) {
                                when (it) {
                                    0 -> RefreshList(notificationLazyPagingItems, false) {
                                        itemsIndexed(
                                            notificationLazyPagingItems.itemSnapshotList,
                                            key = { index, item -> item.toString() }) { _, item ->
                                            item?.let { it1 ->
                                                Box(Modifier.padding(8.dp)) {
                                                    NotificationCard(
                                                        it1,
                                                        notificationLazyPagingItems,
                                                        bottomSheetScaffoldState,
                                                        packages,
                                                        notificationGroup,
                                                        notification,
                                                        onSearchChange = {
                                                            textState = textState.copy(it)
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    1 -> ChartView(
                                        pieData,
                                        packageNotificationCount,
                                        packages,
                                        notificationGroup
                                    ) { notificationLazyPagingItems.refresh() }
                                }
                            }
                        }
                    },
                )
            }
        }
    }

    @Composable
    private fun SheetNotificationMoreView(
        notification: MutableState<NotificationCardData?>,
        clickMore: () -> Unit,
    ) {
        SelectionContainer {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                IconButton(onClick = clickMore) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                }

                if (notification.value != null && !notification.value?.source.isNullOrEmpty()) {
                    val file =
                        File("${dataDir.absolutePath}/notification/full/${notification.value?.source}")
                    if (file.exists() && notification.value?.source != null) {
                        val jsonObject =
                            JSONObject(file.readText(Charset.defaultCharset()))
                        for (key in jsonObject.keys()) {
                            if (key == "notification") {
                                val notificationJson =
                                    JSONObject(jsonObject.getString(key))
                                for (notificationKey in notificationJson.keys()) {
                                    if (notificationKey == "extras") {
                                        val extras =
                                            JSONObject(
                                                notificationJson.getString(
                                                    notificationKey
                                                )
                                            )
                                        for (extraKey in extras.keys()) {
                                            Row {
                                                Text(
                                                    modifier = Modifier
                                                        .weight(.4f)
                                                        .padding(vertical = 8.dp),
                                                    text = extraKey
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    modifier = Modifier
                                                        .weight(.6f)
                                                        .padding(vertical = 8.dp),
                                                    text = extras.getString(extraKey)
                                                )
                                            }
                                        }
                                    } else {
                                        Row {
                                            Text(
                                                modifier = Modifier
                                                    .weight(.4f)
                                                    .padding(vertical = 8.dp),
                                                text = notificationKey
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                modifier = Modifier
                                                    .weight(.6f)
                                                    .padding(vertical = 8.dp),
                                                text = notificationJson.getString(
                                                    notificationKey
                                                )
                                            )
                                        }
                                    }
                                }
                            } else {
                                Row {
                                    Text(
                                        modifier = Modifier
                                            .weight(.4f)
                                            .padding(vertical = 8.dp),
                                        text = key
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        modifier = Modifier
                                            .weight(.6f)
                                            .padding(vertical = 8.dp),
                                        text = jsonObject.getString(key)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    clickMore()
                }
            }
        }
    }

    @SuppressLint("CoroutineCreationDuringComposition")
    @Composable
    private fun ChartView(
        pieData: SnapshotStateList<PieData>,
        packageNotificationCount: MutableList<PackageNotificationCountData>,
        packages: SnapshotStateList<Int>,
        notificationGroup: MutableState<Int>,
        refresh: () -> Unit,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            item {
                PieChart(
                    modifier = Modifier
                        .padding(32.dp)
                        .fillMaxWidth(),
                    pieData = pieData,
                    config = PieConfig(
                        isDonut = false,
                        expandDonutOnClick = true,
                        textColor = colorScheme.surface
                    ),
                    onSectionClicked = { percent, value ->
                    }
                )
            }

            items(packageNotificationCount) { item ->
                Box(Modifier.padding(bottom = 16.dp, start = 16.dp, end = 16.dp)) {
                    Card(shape = RoundedCornerShape(25.dp), onClick = {
                        if (packages.contains(item.packageSimple.id)) return@Card
                        packages.add(item.packageSimple.id)
                        notificationGroup.value = 1
                        refresh()
                    }) {
                        Box(Modifier.padding(16.dp)) {
                            PackageNotificationCount(item)
                        }
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalMaterialApi::class, ExperimentalMaterial3Api::class)
    @Composable
    private fun SheetNotificationView(
        notification: MutableState<NotificationCardData?>,
        bottomSheetScaffoldState: BottomSheetScaffoldState,
        notificationGroup: MutableState<Int>,
        clickMore: () -> Unit,
        refresh: () -> Unit,
    ) {
        val menuStatus = remember {
            mutableStateOf(false)
        }
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.notification_info), modifier = Modifier.weight(1f))
                Box {
                    IconButton(onClick = {
                        menuStatus.value = true
                    }) {
                        Icon(Icons.Default.MoreHoriz, contentDescription = null)
                    }
                    NotificationMenu(
                        menuStatus,
                        notification.value,
                        notificationGroup.value,
                        bottomSheetScaffoldState,
                        refresh
                    )
                }
            }

            SelectionContainer {
                Column(Modifier.verticalScroll(rememberScrollState(0))) {
                    notification.value?.let {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (it.notification.smallIcon.isNotEmpty()) {
                                LocalImage(
                                    model = it.notification.smallIcon,
                                    contentDescription = null,
                                    Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = it.notification.title,
                                modifier = Modifier.weight(1f)
                            )
                            if (it.notification.largeIcon.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                LocalImage(
                                    model = it.notification.largeIcon,
                                    contentDescription = null,
                                    Modifier.size(48.dp)
                                )
                            }
                        }
                        if (it.notification.channelId.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.channel_text) + it.notification.channelId,
                                style = Typography.bodySmall
                            )
                        }
                        if (it.notification.subtitle.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = it.notification.subtitle,
                                style = Typography.bodySmall
                            )
                        }
                        if (it.notification.content.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = it.notification.content,
                                style = Typography.bodyMedium,
                            )
                        }
                        if (it.notification.picture.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            LocalImage(
                                model = it.notification.picture,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // 通知按钮
                        Spacer(modifier = Modifier.height(16.dp))
                        InitNotificationButtons(it.notification)
                    }
                }
            }

            if (notification.value != null && !notification.value?.source.isNullOrEmpty()) {
                val file =
                    File("${dataDir.absolutePath}/notification/full/${notification.value?.source}")
                if (file.exists() && notification.value?.source != null) {
                    Button(modifier = Modifier.fillMaxWidth(), onClick = clickMore) {
                        Text(stringResource(R.string.more))
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun NotificationMenu(
        menuStatus: MutableState<Boolean>,
        notification: NotificationCardData?,
        notificationGroup: Int,
        bottomSheetScaffoldState: BottomSheetScaffoldState,
        refresh: () -> Unit,
    ) {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        DropdownMenu(expanded = menuStatus.value, onDismissRequest = {
            menuStatus.value = false
        }) {
            for (value in listOf(
                R.string.create_rule,
                R.string.rule_test,
                R.string.restore_notice,
                R.string.open_app,
                R.string.open_notification,
                R.string.delete_current,
                R.string.delete_identical,
            )) {
                DropdownMenuItem(
                    text = {
                        Text(text = stringResource(id = value), textAlign = TextAlign.Center)
                    },
                    onClick = {
                        menuStatus.value = false
                        notification ?: return@DropdownMenuItem
                        when (value) {
                            R.string.create_rule -> context.startActivity(
                                Intent(
                                    context,
                                    RuleEditActivity::class.java
                                ).apply {
                                    putExtra("type", 1)
                                    putExtra("packageId", notification.packageSimple.id)
                                    putExtra("notificationId", notification.id)
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                })

                            R.string.rule_test -> context.startActivity(
                                Intent(
                                    context,
                                    RuleTestActivity::class.java
                                ).apply {
                                    putExtra("packageId", notification.packageSimple.id)
                                    putExtra("notificationId", notification.id)
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                })

                            R.string.restore_notice -> {
                                val applicationUtils = ApplicationUtils(context, packageName)
                                val sbn =
                                    FilterNotificationListenerService.notificationIntent[notification.id]

                                /**
                                 * 初始化按钮。
                                 */
                                val buttons = HashMap<String, PendingIntent>()
                                if (sbn == null) {
                                    for (button in notification.notification.buttons) {
                                        if (TextUtils.isEmpty(button.title)) continue
                                        val intent =
                                            context.packageManager.getLaunchIntentForPackage(
                                                packageName
                                            )?.apply {
                                                action = packageName
                                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                            }
                                        if (intent != null) {
                                            buttons[button.title] =
                                                MyApplication.reductionNotificationUtils.toPendingIntent(
                                                    intent
                                                )
                                        } else {
                                            buttons[button.title] =
                                                MyApplication.reductionNotificationUtils.toPendingIntent(
                                                    Intent().apply {
                                                        `package` = packageName
                                                        action = "android.intent.action.MAIN"
                                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                                    })
                                        }
                                    }
                                } else {
                                    try {
                                        for (action in sbn.notification.actions) {
                                            buttons[action.title.toString()] = action.actionIntent
                                        }
                                    } catch (_: NullPointerException) {
                                    }
                                }

                                // 小图标。
                                val smallIcon =
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                        sbn?.notification?.smallIcon?.resId
                                            ?: R.drawable.ic_baseline_settings_backup_restore
                                    } else {
                                        R.drawable.ic_baseline_settings_backup_restore
                                    }

                                // 大图片。
                                val largeIcon: Drawable? = if (sbn == null) {
                                    applicationUtils.getLogo()
                                } else {
                                    try {
                                        sbn.notification.getLargeIcon().loadDrawable(context)
                                    } catch (e: NullPointerException) {
                                        null
                                    }
                                }

                                val contentIntent: PendingIntent? = sbn?.notification?.contentIntent
                                val fullScreenIntent: PendingIntent? =
                                    sbn?.notification?.fullScreenIntent
                                val deleteIntent: PendingIntent? = sbn?.notification?.deleteIntent

                                val progressMax = try {
                                    0
                                } catch (e: Exception) {
                                    0
                                }
                                val progress = try {
                                    0
                                } catch (e: Exception) {
                                    0
                                }
                                val indeterminate = try {
                                    false
                                } catch (e: Exception) {
                                    false
                                }
                                MyApplication.reductionNotificationUtils.createBigTextNotification(
                                    notification.notification.title,
                                    applicationUtils.getName().toString(),
                                    notification.notification.content,
                                    smallIcon,
                                    largeIcon,
                                    contentIntent,
                                    fullScreenIntent,
                                    deleteIntent,
                                    buttonGroup = buttons
                                )
                            }

                            R.string.open_app -> try {
                                context.startActivity(
                                    context.packageManager.getLaunchIntentForPackage(
                                        notification.packageSimple.packageName
                                    )
                                )
                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.open_failure),
                                    Toast.LENGTH_SHORT
                                )
                                    .show()
                            }

                            R.string.open_notification -> {
                                val sbn =
                                    FilterNotificationListenerService.notificationIntent[notification.id]
                                if (sbn == null) {
                                    try {
                                        context.startActivity(
                                            context.packageManager.getLaunchIntentForPackage(
                                                notification.packageSimple.packageName
                                            )
                                        )
                                    } catch (e: Exception) {
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.open_failure),
                                            Toast.LENGTH_SHORT
                                        )
                                            .show()
                                    }
                                    return@DropdownMenuItem
                                }
                                try {
                                    sbn.notification.contentIntent.send()
                                } catch (e: Exception) {
                                    context.startActivity(
                                        context.packageManager.getLaunchIntentForPackage(
                                            notification.packageSimple.packageName
                                        )
                                    )
                                    FilterNotificationListenerService.notificationIntent.remove(
                                        notification.id,
                                        sbn
                                    )
                                }
                            }

                            R.string.delete_current -> scope.launch {
                                NotificationRepository.deleteNotification(notification.id)
                                refresh()
                                bottomSheetScaffoldState.bottomSheetState.expand()
                            }

                            R.string.delete_identical -> scope.launch {
                                val columGroup = when (notificationGroup) {
                                    1 -> "title"
                                    2 -> "subtitle"
                                    3 -> "content"
                                    4 -> "buttons"
                                    5 -> "channelId"
                                    6 -> "packageId"
                                    else -> "id"
                                }
                                notificationDataBaseDao.notificationDao.deleteNotifications(
                                    SimpleSQLiteQuery(
                                        "DELETE FROM notification WHERE $columGroup = ? ",
                                        arrayOf(
                                            when (notificationGroup) {
                                                0 -> notification.id
                                                1 -> notification.notification.title
                                                2 -> notification.notification.subtitle
                                                3 -> notification.notification.content
                                                4 -> notification.notification.buttons
                                                5 -> notification.notification.channelId
                                                else -> notification.packageSimple.id
                                            },
                                        )
                                    )
                                )
                                refresh()
                                bottomSheetScaffoldState.bottomSheetState.expand()
                            }
                        }
                    }
                )
            }
        }
    }

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    private fun FilterNotificationDialog(
        openDialog: MutableState<Boolean>,
        textState: TextFieldValue,
        notificationType: MutableState<Int>,
        searchTypes: List<Int>,
        notificationGroup: MutableState<Int>,
        sortColumnType: MutableState<Int>,
        sortType: MutableState<Int>,
        packages: SnapshotStateList<Int>,
        notificationLazyPagingItems: LazyPagingItems<NotificationCardData>,
        onSearchChange: (TextFieldValue) -> Unit
    ) {
        val scope = rememberCoroutineScope()

        AlertDialog(
            onDismissRequest = {
                openDialog.value = false
            },
            title = {
                Text(stringResource(R.string.search_notification))
            },
            text = {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = textState,
                        placeholder = {
                            Text(stringResource(R.string.search_notification_description))
                        },
                        shape = RoundedCornerShape(25.dp),
                        leadingIcon = {
                            IconButton(onClick = { }) {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = null
                                )
                            }
                        },
                        trailingIcon = {
                            if (textState.text.isNotEmpty()) {
                                IconButton(onClick = {
                                    onSearchChange(textState.copy(""))
                                }) {
                                    Icon(Icons.Default.Clear, contentDescription = "")
                                }
                            }
                        },
                        onValueChange = onSearchChange
                    )
                    Spacer(Modifier.height(16.dp))
//                    Text("时间范围：")
//                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.search_notification_filter_package))
                    FlowRow {
                        packages.forEachIndexed { index, id ->
                            var name by remember { mutableStateOf("") }
                            scope.launch {
                                name = packageDataBaseDao.packageDao.queryNameById(id)
                            }
                            AssistChip(
                                onClick = { notificationType.value = index },
                                label = { Text(name) },
                                modifier = Modifier.padding(horizontal = 4.dp),
                                shape = RoundedCornerShape(25.dp),
                                trailingIcon = {
                                    IconButton(
                                        onClick = { packages.remove(id) },
                                        modifier = Modifier.size(16.dp)
                                    ) {
                                        Icon(Icons.Default.Clear, contentDescription = "")
                                    }
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.search_notification_type))
                    FlowRow {
                        listOf(
                            R.string.all,
                            R.string.filtered,
                            R.string.unfiltered
                        ).forEachIndexed { index, string ->
                            AssistChip(
                                onClick = { notificationType.value = index },
                                label = { Text(stringResource(id = string)) },
                                modifier = Modifier.padding(horizontal = 4.dp),
                                shape = RoundedCornerShape(25.dp),
                                leadingIcon = {
                                    if (notificationType.value == index) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = null
                                        )
                                    }
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.search_notification_group))
                    FlowRow {
                        searchTypes.forEachIndexed { index, string ->
                            AssistChip(
                                onClick = { notificationGroup.value = index },
                                label = { Text(stringResource(id = string)) },
                                modifier = Modifier.padding(horizontal = 4.dp),
                                shape = RoundedCornerShape(25.dp),
                                leadingIcon = {
                                    if (notificationGroup.value == index) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = null
                                        )
                                    }
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.search_notification_sort_type))
                    FlowRow {
                        mutableListOf<Int>().apply {
                            addAll(searchTypes.subList(1, searchTypes.size - 1))
                            add(R.string.date)
                        }.forEachIndexed { index, string ->
                            AssistChip(
                                onClick = { sortColumnType.value = index },
                                label = { Text(stringResource(id = string)) },
                                modifier = Modifier.padding(horizontal = 4.dp),
                                shape = RoundedCornerShape(25.dp),
                                leadingIcon = {
                                    if (sortColumnType.value == index) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = null
                                        )
                                    }
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.sort_type_text))
                    FlowRow {
                        listOf(
                            R.string.asc,
                            R.string.desc,
                        ).forEachIndexed { index, string ->
                            AssistChip(
                                onClick = { sortType.value = index },
                                label = { Text(stringResource(id = string)) },
                                modifier = Modifier.padding(horizontal = 4.dp),
                                shape = RoundedCornerShape(25.dp),
                                leadingIcon = {
                                    if (sortType.value == index) {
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
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        openDialog.value = false
                        notificationLazyPagingItems.refresh()
                        //                                    val dateRangePicker =
                        //                                        MaterialDatePicker.Builder.dateRangePicker()
                        //                                            .setTitleText(getString(R.string.select_range))
                        //                                            .build()
                        //                                    dateRangePicker.addOnPositiveButtonClickListener {
                        //                                    }
                        //                                    dateRangePicker.show(supportFragmentManager, "")
                    }) {
                    Text(stringResource(android.R.string.ok))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        openDialog.value = false
                    }) {
                    Text(stringResource(android.R.string.cancel))
                }
            }
        )
    }
}
