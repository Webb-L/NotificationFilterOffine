package top.webb_l.notificationfilter.offline.ui.activity.local.packages

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import top.webb_l.notificationfilter.offline.ui.component.LocalImage
import com.himanshoe.charty.pie.PieChart
import com.himanshoe.charty.pie.config.PieConfig
import com.himanshoe.charty.pie.config.PieData
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.extensions.deleteByTraverseDirectory
import top.webb_l.notificationfilter.offline.extensions.totalSizeByTraverseDirectory
import top.webb_l.notificationfilter.offline.model.packages.PackageModel
import top.webb_l.notificationfilter.offline.ui.activity.local.notifications.NotificationActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.RuleEditActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.RuleSortActivity
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.ui.theme.Typography
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import java.io.File
import kotlin.ranges.contains

class PackageInfoActivity : ComponentActivity() {
    lateinit var packageModel: PackageModel
    lateinit var applicationUtils: ApplicationUtils

    @SuppressLint("CoroutineCreationDuringComposition", "UnrememberedMutableState")
    @OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)
        val packageId = intent.getIntExtra("id", 0)
        if (packageId == 0) finish()
        setContent {
            var loadingState by remember {
                mutableStateOf(false)
            }

            NotificationFilterTheme {
                val snackbarHostState = remember { SnackbarHostState() }
                val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

                val channels = mutableStateListOf<String>()
                var filterCount by remember {
                    mutableIntStateOf(0)
                }
                var unFilterCount by remember {
                    mutableIntStateOf(0)
                }
                var ruleCount by remember {
                    mutableIntStateOf(0)
                }
                var packageRuleCount by remember {
                    mutableIntStateOf(0)
                }
                var storageCount by remember {
                    mutableLongStateOf(0L)
                }
                var useStorageCount by remember {
                    mutableLongStateOf(0L)
                }

                var openDialog by remember {
                    mutableStateOf(false)
                }
                val scope = rememberCoroutineScope()
                scope.launch {
                    packageModel = packageDataBaseDao.packageDao.queryPackageById(packageId)
                    applicationUtils = ApplicationUtils(
                        this@PackageInfoActivity,
                        packageModel.packageName
                    )
                    filterCount =
                        notificationDataBaseDao.notificationDao.queryPackageIdBySize(
                            packageId,
                            true
                        )
                    unFilterCount = notificationDataBaseDao.notificationDao.queryPackageIdBySize(
                        packageId,
                        false
                    )
                    ruleCount = ruleDataBaseDao.ruleDao.queryAllRuleByInt()
                    packageRuleCount =
                        ruleDataBaseDao.ruleWithPackageDao.queryRuIdsByPackageId(packageId).size
                    if (packageModel.channels.isNotEmpty()) {
                        channels.apply {
                            clear()
                            addAll(packageModel.channels.split(", "))
                        }
                    }
                    loadingState = true

                    val storage = mutableMapOf<String, Long>()
                    for (file in File("${dataDir.absolutePath}/notification/").listFiles()!!) {
                        if (file.name == "full") continue
                        val traverseDirectory = file.totalSizeByTraverseDirectory()
                        storage[file.name] = traverseDirectory
                        storageCount += traverseDirectory
                    }
                    useStorageCount = storage[packageModel.packageName] ?: 0L
                }

                Scaffold(
                    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                    topBar = {
                        TopAppBar(
                            scrollBehavior = scrollBehavior,
                            title = { Text(stringResource(R.string.app_information)) },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                                }
                            },
                            actions = {
                                IconButton(onClick = { openDialog = true }) {
                                    Icon(Icons.Default.Delete, contentDescription = null)
                                }
                            }
                        )
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                ) { paddingValues ->
                    if (loadingState) {
                        Box(
                            modifier = Modifier
                                .padding(paddingValues)
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            Column(
                                Modifier
                                    .padding(horizontal = 16.dp)
                            ) {
                                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(25.dp)) {
                                    Row(
                                        Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            LocalImage(
                                                modifier = Modifier.size(64.dp),
                                                model = applicationUtils.getLogo(),
                                                contentDescription = null
                                            )
                                            Text(
                                                modifier = Modifier.width(120.dp),
                                                text = packageModel.buildName(),
                                                maxLines = 1,
                                                textAlign = TextAlign.Center,
                                                overflow = TextOverflow.Ellipsis,
                                                style = Typography.titleMedium
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(16.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    modifier = Modifier.weight(1f),
                                                    text = stringResource(R.string.record_notification_text),
                                                    style = Typography.titleSmall
                                                )

                                                var checked by remember {
                                                    mutableStateOf(
                                                        packageModel.isRecordNotification
                                                    )
                                                }
                                                Switch(checked = checked, onCheckedChange = {
                                                    checked = it
                                                    scope.launch {
                                                        packageDataBaseDao.packageDao.updatePackage(
                                                            packageModel.apply {
                                                                isRecordNotification = it
                                                            })
                                                    }
                                                })
                                            }
                                            Row(
                                                Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    modifier = Modifier.weight(1f),
                                                    text = stringResource(R.string.save_notification_text),
                                                    style = Typography.titleSmall
                                                )

                                                var checked by remember {
                                                    mutableStateOf(
                                                        packageModel.isSaveNotification
                                                    )
                                                }
                                                Switch(checked = checked, onCheckedChange = {
                                                    checked = it
                                                    scope.launch {
                                                        packageDataBaseDao.packageDao.updatePackage(
                                                            packageModel.apply {
                                                                isSaveNotification = it
                                                            })
                                                    }
                                                })
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Card(
                                    Modifier
                                        .fillMaxWidth(), shape = RoundedCornerShape(25.dp)
                                ) {
                                    Column(
                                        Modifier.padding(16.dp),
                                    ) {
                                        Text(
                                            stringResource(R.string.title_notification),
                                            style = Typography.titleMedium
                                        )
                                        Column(
                                            Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            PieChart(
                                                modifier = Modifier
                                                    .padding(16.dp)
                                                    .size(200.dp),
                                                pieData = listOf(
                                                    PieData(
                                                        unFilterCount.toFloat(),
                                                        color = colorScheme.outline
                                                    ),
                                                    PieData(
                                                        filterCount.toFloat(),
                                                        color = colorScheme.primaryContainer
                                                    )
                                                ),
                                                config = PieConfig(
                                                    isDonut = false,
                                                    expandDonutOnClick = true,
                                                    textColor = colorScheme.surface
                                                ),
                                                onSectionClicked = { _, value ->
                                                    startActivity(
                                                        Intent(
                                                            this@PackageInfoActivity,
                                                            NotificationActivity::class.java
                                                        ).apply {
                                                            putExtra("packageId", packageModel.id)
                                                            putExtra(
                                                                "isFilter",
                                                                filterCount == value.toInt()
                                                            )
                                                        })
                                                }
                                            )
                                        }
                                        Row {
                                            Row(
                                                modifier = Modifier.clickable {
                                                    startActivity(
                                                        Intent(
                                                            this@PackageInfoActivity,
                                                            NotificationActivity::class.java
                                                        ).apply {
                                                            putExtra("packageId", packageModel.id)
                                                            putExtra(
                                                                "isFilter",
                                                                true
                                                            )
                                                        })
                                                },
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    Modifier
                                                        .size(16.dp)
                                                        .background(colorScheme.primaryContainer)
                                                )
                                                Spacer(Modifier.size(8.dp))
                                                Text(
                                                    stringResource(
                                                        R.string.filter_text_template,
                                                        filterCount
                                                    )
                                                )
                                            }
                                            Spacer(modifier = Modifier.weight(1F))
                                            Row(
                                                modifier = Modifier.clickable {
                                                    startActivity(
                                                        Intent(
                                                            this@PackageInfoActivity,
                                                            NotificationActivity::class.java
                                                        ).apply {
                                                            putExtra("packageId", packageModel.id)
                                                            putExtra(
                                                                "isFilter",
                                                                false
                                                            )
                                                        })
                                                },
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    Modifier
                                                        .size(16.dp)
                                                        .background(colorScheme.outline)
                                                )
                                                Spacer(Modifier.size(8.dp))
                                                Text(
                                                    stringResource(
                                                        R.string.unfilter_text_template,
                                                        unFilterCount
                                                    )
                                                )
                                            }
                                        }

                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Card(
                                    Modifier
                                        .height(200.dp)
                                        .fillMaxWidth(), shape = RoundedCornerShape(25.dp)
                                ) {
                                    Box {
                                        Column(
                                            Modifier.fillMaxSize(),
                                            verticalArrangement = Arrangement.Bottom
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(((packageRuleCount.toFloat() / ruleCount.toFloat()) * 200).dp)
                                                    .background(colorScheme.primaryContainer)
                                            )
                                        }

                                        Row {
                                            Text(
                                                modifier = Modifier
                                                    .padding(16.dp)
                                                    .weight(1f),
                                                text = stringResource(R.string.title_rules),
                                                style = Typography.titleMedium
                                            )
                                            Row {
                                                IconButton(onClick = {
                                                    startActivity(
                                                        Intent(
                                                            this@PackageInfoActivity,
                                                            RuleSortActivity::class.java
                                                        ).apply {
                                                            putExtra("packageId", packageId)
                                                        })
                                                }) {
                                                    Icon(
                                                        Icons.AutoMirrored.Filled.Sort,
                                                        contentDescription = null
                                                    )
                                                }

                                                IconButton(onClick = {
                                                    startActivity(
                                                        Intent(
                                                            this@PackageInfoActivity,
                                                            RuleEditActivity::class.java
                                                        ).apply {
                                                            putExtra("type", 0)
                                                            putExtra(
                                                                "packageIds",
                                                                intArrayOf(packageId)
                                                            )
                                                        })
                                                }) {
                                                    Icon(
                                                        Icons.Default.Add,
                                                        contentDescription = null
                                                    )
                                                }
                                            }
                                        }

                                        Column(
                                            Modifier
                                                .fillMaxSize()
                                                .padding(16.dp),
                                            verticalArrangement = Arrangement.Bottom
                                        ) {
                                            Text(
                                                text = getString(R.string.already_have),
                                                style = Typography.bodySmall
                                            )
                                            Row(verticalAlignment = Alignment.Bottom) {
                                                Text("$packageRuleCount")
                                                Text("/$ruleCount", style = Typography.bodySmall)
                                            }
                                        }
                                    }
                                }


                                Spacer(modifier = Modifier.height(16.dp))

                                Card(
                                    Modifier
                                        .height(200.dp)
                                        .fillMaxWidth(), shape = RoundedCornerShape(25.dp)
                                ) {
                                    Box {
                                        Column(
                                            Modifier.fillMaxSize(),
                                            verticalArrangement = Arrangement.Bottom
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(((useStorageCount.toFloat() / storageCount.toFloat()) * 200).dp)
                                                    .background(colorScheme.primaryContainer)
                                            )
                                        }
                                        Column(
                                            Modifier
                                                .fillMaxSize()
                                                .padding(16.dp),
                                            verticalArrangement = Arrangement.Bottom
                                        ) {
                                            Text(
                                                text = stringResource(id = R.string.used_room),
                                                style = Typography.bodySmall
                                            )
                                            Row(verticalAlignment = Alignment.Bottom) {
                                                Text(
                                                    when (useStorageCount) {
                                                        in 0..1_023 -> "${useStorageCount}B"
                                                        in 1_024..1_067_007 -> "%.1fK".format(
                                                            useStorageCount / 1024F
                                                        )

                                                        in 1_067_008..1_092_616_191 -> "%.1fM".format(
                                                            useStorageCount / 1024F / 1024F
                                                        )

                                                        in 1_092_616_192..1_118_838_980_608 -> "%.1fG".format(
                                                            useStorageCount / 1024F / 1024F / 1024F
                                                        )

                                                        else -> "$useStorageCount"
                                                    }
                                                )
                                                Text(
                                                    "/${
                                                        when (storageCount) {
                                                            in 0..1_023 -> "${storageCount}B"
                                                            in 1_024..1_067_007 -> "%.1fK".format(
                                                                storageCount / 1024F
                                                            )

                                                            in 1_067_008..1_092_616_191 -> "%.1fM".format(
                                                                storageCount / 1024F / 1024F
                                                            )

                                                            in 1_092_616_192..1_118_838_980_608 -> "%.1fG".format(
                                                                storageCount / 1024F / 1024F / 1024F
                                                            )

                                                            else -> "$storageCount"
                                                        }
                                                    }", style = Typography.bodySmall
                                                )
                                            }
                                        }

                                        Row {
                                            Text(
                                                modifier = Modifier
                                                    .padding(16.dp)
                                                    .weight(1f),
                                                text = stringResource(id = R.string.storage),
                                                style = Typography.titleMedium
                                            )
                                            IconButton(onClick = {
                                                scope.launch {
                                                    val snackbarResult =
                                                        snackbarHostState.showSnackbar(
                                                            getString(R.string.delete_all_image_tips),
                                                            actionLabel = getString(android.R.string.ok)
                                                        )
                                                    when (snackbarResult) {
                                                        SnackbarResult.Dismissed -> {}
                                                        SnackbarResult.ActionPerformed -> {
                                                            File("${dataDir.absolutePath}/notification/${packageModel.packageName}").deleteByTraverseDirectory()
                                                            storageCount -= useStorageCount
                                                            useStorageCount = 0
                                                        }
                                                    }
                                                }
                                            }) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = null
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Card(
                                    Modifier
                                        .fillMaxWidth(), shape = RoundedCornerShape(25.dp)
                                ) {
                                    Column(Modifier.padding(16.dp)) {
                                        Text(
                                            stringResource(R.string.notification_channel),
                                            style = Typography.titleMedium
                                        )
                                        FlowRow {
                                            channels.forEach { channelId ->
                                                AssistChip(
                                                    onClick = {
                                                        startActivity(
                                                            Intent(
                                                                this@PackageInfoActivity,
                                                                NotificationActivity::class.java
                                                            ).apply {
                                                                putExtra(
                                                                    "packageId",
                                                                    packageModel.id
                                                                )
                                                                putExtra("searchContent", channelId)
                                                            })
                                                    },
                                                    label = {
                                                        Text(
                                                            text = channelId,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    },
                                                    modifier = Modifier.padding(horizontal = 4.dp),
                                                    shape = RoundedCornerShape(25.dp),
                                                    trailingIcon = {
                                                        IconButton(
                                                            onClick = {
                                                                scope.launch {
                                                                    channels.remove(channelId)
                                                                    val channelString =
                                                                        channels.toList().toString()
                                                                    packageModel.channels =
                                                                        channelString.subSequence(
                                                                            1,
                                                                            channelString.length - 1
                                                                        ).toString()
                                                                    packageDataBaseDao.packageDao.updatePackage(
                                                                        packageModel
                                                                    )
                                                                }
                                                            },
                                                            modifier = Modifier.size(16.dp)
                                                        ) {
                                                            Icon(
                                                                Icons.Default.Clear,
                                                                contentDescription = ""
                                                            )
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                            }
                        }
                    }

                    if (openDialog) {
                        val (checkedPackageState, onStatePackageChange) = remember {
                            mutableStateOf(
                                true
                            )
                        }
                        val (checkedNotificationState, onStateNotificationChange) = remember {
                            mutableStateOf(
                                true
                            )
                        }
                        AlertDialog(
                            onDismissRequest = {
                                openDialog = false
                            },
                            title = {
                                Text(stringResource(R.string.select_delete_data))
                            },
                            text = {
                                Column {
                                    Row(
                                        Modifier
                                            .fillMaxWidth()
                                            .height(56.dp)
                                            .toggleable(
                                                value = checkedPackageState,
                                                onValueChange = {
                                                    onStatePackageChange(!checkedPackageState)
                                                    onStateNotificationChange(!checkedPackageState)
                                                },
                                                role = Role.Checkbox
                                            )
                                            .padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = checkedPackageState,
                                            onCheckedChange = null
                                        )
                                        Text(
                                            text = getString(R.string.title_package),
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.padding(start = 16.dp)
                                        )
                                    }
                                    Row(
                                        Modifier
                                            .fillMaxWidth()
                                            .height(56.dp)
                                            .toggleable(
                                                value = checkedNotificationState,
                                                onValueChange = { onStateNotificationChange(!checkedNotificationState) },
                                                role = Role.Checkbox
                                            )
                                            .padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = checkedNotificationState,
                                            onCheckedChange = null
                                        )
                                        Text(
                                            text = getString(
                                                R.string.clear_notification_data,
                                                getString(R.string.title_notification),
                                                filterCount + unFilterCount
                                            ),
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.padding(start = 16.dp)
                                        )
                                    }
                                }
                            },
                            confirmButton = {
                                var deleteState by remember {
                                    mutableStateOf(false)
                                }
                                TextButton(onClick = {
                                    scope.launch {
                                        deleteState = true
                                        if (checkedPackageState) {
                                            packageDataBaseDao.packageDao.deletePackage(packageId)
                                            ruleDataBaseDao.ruleWithPackageDao.deleteByPackageId(
                                                packageId
                                            )
                                        }
                                        if (checkedNotificationState) {
                                            notificationDataBaseDao.notificationDao.deleteByPackageId(
                                                packageId
                                            )
                                            File("${dataDir.absolutePath}/notification/$packageId").deleteByTraverseDirectory()
                                        }
                                        openDialog = false
                                        cancel()
                                        finish()
                                    }
                                }, enabled = !deleteState) {
                                    Text(stringResource(android.R.string.ok))
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = {
                                    openDialog = false
                                }) {
                                    Text(stringResource(android.R.string.cancel))
                                }
                            }
                        )
                    }

                }

            }
        }
    }
}
