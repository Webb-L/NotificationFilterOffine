package top.webb_l.notificationfilter.offline.ui.activity.local.notifications

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.myContext
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.sharedPreferenceUtils
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleEventData
import top.webb_l.notificationfilter.offline.model.notifications.NotificationModel
import top.webb_l.notificationfilter.offline.model.notifications.NotificationProgressModel
import top.webb_l.notificationfilter.offline.model.notifications.SimpleStatusBarNotification
import top.webb_l.notificationfilter.offline.model.packages.PackageSimpleModel
import top.webb_l.notificationfilter.offline.ui.component.CustomBanner
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.utils.notification.parseText.ParseQQ
import top.webb_l.notificationfilter.offline.utils.notification.parseText.ParseWeChat
import top.webb_l.notificationfilter.offline.utils.rule.action.RuleSaveActionUtils
import java.text.SimpleDateFormat
import java.util.*

class ImportNotificationActivity : ComponentActivity() {
    private val rules = mutableListOf<Pair<String, String>>()
    private val notifications = mutableListOf<String>()
    private val packages = mutableListOf<PackageSimpleModel>()

    @SuppressLint("CoroutineCreationDuringComposition", "SimpleDateFormat")
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)
        setContent {
            val snackbarHostState = remember { SnackbarHostState() }
            val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

            rules.add(Pair(getString(R.string.none), getString(R.string.none)))

            val importType = listOf(getString(R.string.wechat), "QQ")

            val scope = rememberCoroutineScope()

            var expandedImportType by remember { mutableStateOf(false) }
            var selectedOptionText by remember { mutableStateOf(importType[0]) }

            var expandedPackage by remember { mutableStateOf(false) }
            var selectedPackageIndex by remember { mutableIntStateOf(0) }

            var expandedRule by remember { mutableStateOf(false) }
            var selectedRuleIndex by remember { mutableIntStateOf(0) }

            scope.launch {
                packages.clear()
                packages.addAll(packageDataBaseDao.packageDao.querySimplePackageByPackageName("com.tencent.mm"))

                rules.clear()
                rules.add(
                    Pair(
                        myContext.getString(R.string.none),
                        myContext.getString(R.string.none)
                    )
                )
                for (simple in ruleDataBaseDao.ruleDao.queryRUidNameByRuIds(
                    ruleDataBaseDao.ruleEventDao.queryRuIdsByEvent(RuleEventData.SAVE_NOTIFICATION)
                )) {
                    rules.add(Pair(simple.rUid, simple.name))
                }
            }

            var text by rememberSaveable(stateSaver = TextFieldValue.Saver) {
                mutableStateOf(TextFieldValue("", TextRange(0, 0)))
            }
            var textError by remember {
                mutableStateOf(false)
            }


            var openDialog by remember { mutableStateOf(false) }
            var progress by remember { mutableFloatStateOf(0f) }
            val animatedProgress by animateFloatAsState(
                targetValue = progress,
                animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec, label = ""
            )
            var importNotificationMax by remember {
                mutableIntStateOf(0)
            }
            var importNotificationProgress by remember {
                mutableIntStateOf(0)
            }
            NotificationFilterTheme {
                Scaffold(
                    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            scrollBehavior = scrollBehavior,
                            title = { Text(text = stringResource(R.string.import_notification)) },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                                }
                            },

                        )
                    },
                    floatingActionButton = {
                        ExtendedFloatingActionButton(onClick = {
                            progress = 0F
                            notifications.clear()
                            textError = text.text.isEmpty()
                            scope.launch {
                                if (text.text.isEmpty()) {
                                    snackbarHostState.showSnackbar(getString(R.string.not_null))
                                    cancel()
                                    return@launch
                                }
                                val messages = when (importType.indexOf(selectedOptionText)) {
                                    0 -> ParseWeChat(text.text)
                                    1 -> ParseQQ(text.text)
                                    else -> ParseWeChat(text.text)
                                }
                                notifications.addAll(messages.getMessages())
                                val snackbar = snackbarHostState.showSnackbar(
                                    getString(
                                        R.string.tips_import_notification_parse_text_count,
                                        notifications.size
                                    ),
                                    getString(android.R.string.ok)
                                )
                                when (snackbar) {
                                    SnackbarResult.ActionPerformed -> {
                                        importNotificationMax = 0
                                        importNotificationProgress = 0
                                        openDialog = true
                                        val currentTimeMillis = System.currentTimeMillis()
                                        val rUid = rules[selectedRuleIndex].first
                                        val ruleSaveActionUtils =
                                            RuleSaveActionUtils(this@ImportNotificationActivity)

                                        val packageId = packages[selectedPackageIndex].id
                                        val packageName = packages[selectedPackageIndex].packageName

                                        val ruleSaveData = try {
                                            ruleDataBaseDao.ruleSaveActionConfigDao.queryRUidByModule(
                                                rUid
                                            ).toData()
                                        } catch (_: Exception) {
                                            null
                                        }
                                        val ruleOutputData = try {
                                            ruleDataBaseDao.ruleOutputDao.queryRUidByRuleOutputModel(
                                                rUid
                                            ).toData()
                                        } catch (_: Exception) {
                                            null
                                        }

                                        importNotificationMax = notifications.size
                                        for (notification in notifications) {
                                            val messageUserName =
                                                messages.getMessageUserName(notification)
                                            val messageContent =
                                                messages.getMessageContent(notification)
                                            var title = messageUserName
                                            var content = messageContent
                                            var createDate = System.currentTimeMillis().toString()
                                            if (messages is ParseWeChat) {
                                                val groupName = messages.getGroupName()
                                                if (groupName.isNotEmpty()) {
                                                    title = groupName
                                                    content = "$messageUserName: $messageContent"
                                                }
                                                createDate =
                                                    SimpleDateFormat("yyyy-MM-dd hh:mm").parse(
                                                        "${messages.getMessageDate()} ${
                                                            messages.getMessageTime(
                                                                notification
                                                            )
                                                        }"
                                                    )!!.time.toString()
                                            }
                                            if (messages is ParseQQ) {
                                                createDate =
                                                    SimpleDateFormat("yyyy-MM-dd hh:mm:ss").parse(
                                                        "${
                                                            SimpleDateFormat("yyyy-MM-dd").format(
                                                                Date()
                                                            )
                                                        } ${
                                                            messages.getMessageTime(
                                                                notification
                                                            )
                                                        }"
                                                    )!!.time.toString()
                                            }

                                            notificationDataBaseDao.notificationDao.insertNotification(
                                                NotificationModel(
                                                    notificationId = currentTimeMillis
                                                        .toInt(),
                                                    packageId = packageId,
                                                    title = title,
                                                    subtitle = "",
                                                    content = content,
                                                    buttons = "[]",
                                                    progress = "{\"max\":0,\"progress\":0,\"status\":false}",
                                                    createDate = createDate,
                                                )
                                            )

                                            if (ruleSaveData != null && ruleOutputData != null) {
                                                // 没有选择规则会报错
                                                ruleSaveActionUtils.runAction(
                                                    rUid,
                                                    currentTimeMillis,
                                                    ruleSaveData,
                                                    ruleOutputData,
                                                    SimpleStatusBarNotification(
                                                        notificationId = 0,
                                                        title = title,
                                                        subtitle = "",
                                                        content = content,
                                                        template = "",
                                                        smallIcon = "",
                                                        largeIcon = "",
                                                        picture = "",
                                                        summaryText = "",
                                                        channelId = "",
                                                        createDate = createDate,
                                                        buttons = listOf(),
                                                        progress = NotificationProgressModel(
                                                            max = 0,
                                                            progress = 0,
                                                            status = false
                                                        )
                                                    ),
                                                    packageName
                                                )
                                            }
                                            importNotificationProgress++
                                            progress =
                                                importNotificationProgress.toFloat() / importNotificationMax.toFloat()
                                        }
                                        openDialog = false
                                        snackbarHostState.showSnackbar(getString(R.string.import_success))
                                    }
                                    else -> {}
                                }
                            }
                        }) {
                            Icon(Icons.Default.Done, contentDescription = null)
                            Spacer(Modifier.width(16.dp))
                            Text(stringResource(android.R.string.ok))
                        }
                    }
                ) { paddingValues ->
                    if (openDialog) {
                        AlertDialog(
                            onDismissRequest = {},
                            title = {
                                Text(stringResource(R.string.import_notification))
                            },
                            text = {
                                Column {
                                    Text(
                                        getString(
                                            R.string.exec_progress,
                                            importNotificationProgress,
                                            importNotificationMax
                                        )
                                    )
                                    LinearProgressIndicator(
                                        progress = { animatedProgress },
                                        modifier = Modifier
                                            .semantics(mergeDescendants = true) {}
                                            .padding(top = 10.dp),
                                    )
                                }
                            },
                            confirmButton = {
                            },
                            dismissButton = {
                            }
                        )
                    }
                    Column(
                        Modifier
                            .padding(paddingValues)
                    ) {
                        var showTips by remember {
                            mutableStateOf(
                                sharedPreferenceUtils.shared.getBoolean(
                                    "ImportNotificationActivityFirstOpenTips",
                                    true
                                )
                            )
                        }
                        if (showTips) {
                            CustomBanner(
                                button1Text = stringResource(id = R.string.want_know),
                                button1ClickListener = {

                                },
                                button2Text = stringResource(android.R.string.ok),
                                button2ClickListener = {
                                    sharedPreferenceUtils.edit.putBoolean(
                                        "ImportNotificationActivityFirstOpenTips",
                                        false
                                    ).apply()
                                    showTips = false
                                }
                            ) {
                                Text(
                                    stringResource(
                                        R.string.ImportNotificationActivityFirstOpenTips,
                                    )
                                )
                            }
                        }
                        Column(
                            Modifier
                                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            ExposedDropdownMenuBox(
                                expanded = expandedImportType,
                                onExpandedChange = {
                                    expandedImportType = !expandedImportType
                                },
                            ) {
                                OutlinedTextField(
                                    readOnly = true,
                                    value = selectedOptionText,
                                    onValueChange = { },
                                    label = { Text(getString(R.string.import_type)) },
                                    shape = RoundedCornerShape(25.dp),
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth()
                                        .weight(1f),
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(
                                            expanded = expandedImportType
                                        )
                                    },
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedImportType,
                                    onDismissRequest = {
                                        expandedImportType = false
                                    },
                                    Modifier
                                        .clip(RoundedCornerShape(25.dp))
                                        .fillMaxWidth()
                                ) {
                                    importType.forEachIndexed { index, selectionOption ->
                                        DropdownMenuItem(
                                            text = { Text(text = selectionOption) },
                                            onClick = {
                                                selectedOptionText = selectionOption
                                                expandedImportType = false
                                                scope.launch {
                                                    selectedPackageIndex = 0
                                                    packages.clear()
                                                    packages.addAll(
                                                        packageDataBaseDao.packageDao.querySimplePackageByPackageName(
                                                            when (index) {
                                                                0 -> "com.tencent.mm"
                                                                else -> "com.tencent.mobileqq"
                                                            }
                                                        )
                                                    )
                                                }
                                            },
                                        )
                                    }
                                }
                            }
                            // 选择应用
                            ExposedDropdownMenuBox(
                                expanded = expandedPackage,
                                onExpandedChange = {
                                    expandedPackage = !expandedPackage
                                },
                            ) {
                                OutlinedTextField(
                                    readOnly = true,
                                    value = if (packages.isNotEmpty())
                                        packages[selectedPackageIndex].name +
                                                (if (packages[selectedPackageIndex].uid != 0) "(${
                                                    getString(
                                                        R.string.double_open
                                                    )
                                                })" else "") else "",
                                    onValueChange = { },
                                    label = { Text(stringResource(R.string.select_apps)) },
                                    shape = RoundedCornerShape(25.dp),
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth()
                                        .weight(1f),
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(
                                            expanded = expandedPackage
                                        )
                                    },
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedPackage,
                                    onDismissRequest = {
                                        expandedPackage = false
                                    },
                                    Modifier
                                        .clip(RoundedCornerShape(25.dp))
                                        .fillMaxWidth()
                                ) {
                                    packages.forEachIndexed { index, packageSimpleModel ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    packageSimpleModel.name +
                                                            (if (packageSimpleModel.uid != 0) "(${
                                                                getString(
                                                                    R.string.double_open
                                                                )
                                                            })" else "")
                                                )
                                            },
                                            onClick = {
                                                selectedPackageIndex = index
                                                expandedPackage = false
                                            },
                                        )
                                    }
                                }
                            }

                            ExposedDropdownMenuBox(
                                expanded = expandedRule,
                                onExpandedChange = {
                                    expandedRule = !expandedRule
                                },
                            ) {
                                OutlinedTextField(
                                    readOnly = true,
                                    value = rules[selectedRuleIndex].second,
                                    onValueChange = { },
                                    label = { Text(getString(R.string.table_imported_into_rules)) },
                                    shape = RoundedCornerShape(25.dp),
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth()
                                        .weight(1f),
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(
                                            expanded = expandedRule
                                        )
                                    },
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedRule,
                                    onDismissRequest = {
                                        expandedRule = false
                                    },
                                    Modifier
                                        .clip(RoundedCornerShape(25.dp))
                                        .fillMaxWidth()
                                ) {
                                    rules.forEachIndexed { index, rule ->
                                        DropdownMenuItem(
                                            text = { Text(text = rule.second) },
                                            onClick = {
                                                selectedRuleIndex = index
                                                expandedRule = false
                                            },
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = text,
                                onValueChange = { text = it },
                                Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                shape = RoundedCornerShape(25.dp),
                                isError = textError,
                                trailingIcon = {
                                    if (text.text.isNotEmpty()) {
                                        IconButton(
                                            onClick = { text = text.copy("") },
                                            modifier = Modifier.size(16.dp)
                                        ) {
                                            Icon(Icons.Default.Clear, contentDescription = "")
                                        }
                                    }
                                },
                                label = { Text(stringResource(R.string.import_notification_content)) }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                        }
                    }
                }
            }
        }
    }
}