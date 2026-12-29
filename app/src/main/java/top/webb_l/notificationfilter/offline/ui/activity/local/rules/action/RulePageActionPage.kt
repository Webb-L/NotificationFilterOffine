package top.webb_l.notificationfilter.offline.ui.activity.local.rules.action

import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import top.webb_l.notificationfilter.offline.ui.component.LocalImage
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.sharedPreferenceUtils
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleEventData
import top.webb_l.notificationfilter.offline.model.packages.PackageModel
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.RuleActionShareConfigActivity
import top.webb_l.notificationfilter.offline.ui.component.CounterOutlinedTextField
import top.webb_l.notificationfilter.offline.ui.component.DropdownOutlinedTextField
import top.webb_l.notificationfilter.offline.ui.component.PackageGridItem
import top.webb_l.notificationfilter.offline.ui.component.PackageListItem
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotifications
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.ui.theme.Typography
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import top.webb_l.notificationfilter.offline.utils.rule.action.RuleOpenPageActionUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RulePageActionViewModel
import kotlin.concurrent.thread

val pagePackages = mutableStateListOf<PackageModel>()

@SuppressLint("ResourceAsColor")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleOpenPageActionPage(config: String?, variable: String, onBack: (json: String) -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var moreSettings by remember {
        mutableStateOf(
            sharedPreferenceUtils.shared.getBoolean(
                "open_page_show_status", false
            )
        )
    }

    val viewModel = RulePageActionViewModel()
    viewModel.bind(config)
    BackHandler {
        onBack(viewModel.toJson())
        pagePackages.clear()
    }

    val rememberLauncherForActivityResult =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            val data = it.data ?: return@rememberLauncherForActivityResult
            val extras = data.extras ?: return@rememberLauncherForActivityResult
            val shareConfig = extras.getString("config") ?: ""
            when (it.resultCode.toShort()) {
                RuleEventData.OPEN_PAGES -> viewModel.updateConfig(shareConfig)
            }
        }

    val context = LocalContext.current
    val openPageActionUtils by lazy { RuleOpenPageActionUtils(context) }
    val scope = rememberCoroutineScope()
    var notificationDialogStatus by remember { mutableStateOf(false) }


    LaunchedEffect(Unit) {
        thread {
            pagePackages.clear()
            pagePackages.addAll(context.packageManager.getInstalledApplications(0).filter {
                !context.packageManager.getPackageInfo(
                    it.packageName,
                    PackageManager.GET_ACTIVITIES
                ).activities.isNullOrEmpty()
            }.map {
                PackageModel(
                    name = it.loadLabel(context.packageManager).toString(),
                    packageName = it.packageName,
                    channels = it.packageName,
                    uid = 0,
                )
            }.sortedBy { it.name })
        }
    }

    val packageName by viewModel.packageName.collectAsState()
    val activity by viewModel.activity.collectAsState()
    NotificationFilterTheme {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    scrollBehavior = scrollBehavior,
                    title = { Text(stringResource(R.string.open_page)) },
                    navigationIcon = {
                        IconButton({ onBack(viewModel.toJson()) }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                        }
                    },
                    actions = {
                    })
            },
            bottomBar = {
                BottomAppBar(actions = {
                    if (packageName.isNotEmpty() && activity.isEmpty()) {
                        IconButton(onClick = { viewModel.updatePackageName("") }) {
                            Icon(
                                Icons.Default.ChevronLeft,
                                contentDescription = null
                            )
                        }
                    }
                }, floatingActionButton = {
                    ExtendedFloatingActionButton(
                        onClick = { notificationDialogStatus = true },
                        elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation(),
                        icon = { Icon(Icons.AutoMirrored.Filled.Send, null) },
                        text = { Text(stringResource(R.string.test_action)) })
                })
            }) {
            if (packageName.isNotEmpty() && activity.isNotEmpty()) {
                Box(modifier = Modifier.padding(it)) {
                    RuleOpenPageConfig(
                        viewModel,
                        rememberLauncherForActivityResult,
                        variable
                    )
                }
            } else if (packageName.isNotEmpty()) {
                val activities = context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.GET_ACTIVITIES
                ).activities.filter { activity -> activity.exported }.map { activity ->
                    PackageModel(
                        name = activity.loadLabel(context.packageManager).toString(),
                        packageName = activity.packageName,
                        channels = activity.name,
                        uid = 0,
                    )
                }

                LazyColumn(Modifier.padding(it)) {
                    items(activities) { packageModel ->
                        PackageListItem(
                            context.packageManager.getActivityIcon(
                                ComponentName(
                                    packageModel.packageName,
                                    packageModel.channels,
                                )
                            ),
                            packageModel.name,
                            packageModel.channels
                        ) {
                            viewModel.updateLabel(packageModel.name)
                            viewModel.updatePackageName(packageModel.packageName)
                            viewModel.updateActivity(packageModel.channels)
                        }
                    }
                }
            } else {
                if (pagePackages.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .padding(it)
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            Modifier.width(64.dp)
                        )
                    }
                    return@Scaffold
                }


                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.padding(it)
                ) {
                    items(items = pagePackages) { packageModel ->
                        PackageGridItem(
                            icon = ApplicationUtils(context, packageModel.packageName).getLogo(),
                            name = packageModel.name
                        ) {
                            viewModel.updatePackageName(packageModel.packageName)
                        }
                    }
                }
            }
            if (notificationDialogStatus) {
                RuleActionTestNotifications { status, data ->
                    notificationDialogStatus = status
                    if (data == null) return@RuleActionTestNotifications

                    scope.launch {
                        openPageActionUtils.testAction(viewModel.toData(), data)
                    }
                }
            }
        }
    }
}

@Composable
fun RuleOpenPageConfig(
    viewModel: RulePageActionViewModel,
    rememberLauncherForActivityResult: ManagedActivityResultLauncher<Intent, ActivityResult>,
    variable: String,
) {
    val context = LocalContext.current
    val actionKeys = stringArrayResource(R.array.activity_actions_keys).toList()
    val actionValues = stringArrayResource(R.array.activity_actions_values).toList()
    Column(Modifier.padding(horizontal = 16.dp)) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            val packageName by viewModel.packageName.collectAsState()
            val activity by viewModel.activity.collectAsState()
            LocalImage(
                model = context.packageManager.getActivityIcon(
                    ComponentName(
                        packageName,
                        activity,
                    )
                ),
                contentDescription = "",
                modifier = Modifier.size(64.dp)
            )

            Text(
                ApplicationUtils(context, packageName).getName().toString(),
                style = Typography.titleMedium
            )

            Spacer(Modifier.height(4.dp))

            Text(activity)
        }

        val uri by viewModel.uri.collectAsState()
        CounterOutlinedTextField(
            value = uri,
            labelText = "URI",
            maxLength = 500,
            updateValue = { viewModel.updateUri(it) },
        )

        val action by viewModel.action.collectAsState()
        DropdownOutlinedTextField(items = actionKeys,
            selectedItem = action,
            helperText = actionValues[actionKeys.indexOf(action)],
            onSelectedItemChange = { viewModel.updateAction(it) })

        Spacer(modifier = Modifier.height(8.dp))
        Row {
            Button(
                onClick = {
                    rememberLauncherForActivityResult.launch(
                        Intent(context, RuleActionShareConfigActivity::class.java).apply {
                            putExtra("resultCode", RuleEventData.OPEN_PAGES)
                            putExtra("position", 0)
                            putExtra("config", viewModel.config.value)
                            putExtra("isUseType", true)
                            putExtra("variable", variable)
                        })
                }, modifier = Modifier.weight(1f)
            ) { Text(stringResource(R.string.setting_share_data)) }
            Spacer(modifier = Modifier.width(16.dp))
            Button(
                onClick = {
                    viewModel.updateLabel("")
                    viewModel.updatePackageName("")
                    viewModel.updateActivity("")
                }, modifier = Modifier.weight(1f)
            ) { Text(stringResource(android.R.string.cancel)) }
        }
        Spacer(Modifier.height(16.dp))
    }
}