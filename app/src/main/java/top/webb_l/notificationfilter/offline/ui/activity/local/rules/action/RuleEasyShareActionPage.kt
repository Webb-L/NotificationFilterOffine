package top.webb_l.notificationfilter.offline.ui.activity.local.rules.action

import android.content.ComponentName
import android.content.Intent
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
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
import top.webb_l.notificationfilter.offline.ui.component.PackageGridItem
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotifications
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.ui.theme.Typography
import top.webb_l.notificationfilter.offline.utils.rule.action.RuleEasyShareActionUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleEasyShareActionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleEasyShareActionPage(
    config: String?,
    variable: String,
    variables: MutableMap<String, String>,
    onBack: (json: String) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var moreSettings by remember {
        mutableStateOf(
            sharedPreferenceUtils.shared.getBoolean(
                "open_page_show_status", false
            )
        )
    }

    val viewModel = RuleEasyShareActionViewModel()
    viewModel.bind(config)
    BackHandler {
        onBack(viewModel.toJson())
    }

    val context = LocalContext.current
    val rememberLauncherForActivityResult =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            val data = it.data ?: return@rememberLauncherForActivityResult
            val extras = data.extras ?: return@rememberLauncherForActivityResult
            val shareConfig = extras.getString("config") ?: ""
            when (it.resultCode.toShort()) {
                RuleEventData.EASY_SHARE -> viewModel.updateConfig(shareConfig)
            }
        }

    val packages = context.packageManager.queryIntentActivities(
        Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/*"
        }, 0
    ).map { activity ->
        PackageModel(
            name = activity.activityInfo.loadLabel(context.packageManager).toString(),
            packageName = activity.activityInfo.name,
            channels = activity.activityInfo.packageName,
            uid = 0,
        )
    }.sortedBy { it.name }

    val easyShareActionUtils by lazy { RuleEasyShareActionUtils(context) }
    val scope = rememberCoroutineScope()
    var notificationDialogStatus by remember { mutableStateOf(false) }
    NotificationFilterTheme {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    scrollBehavior = scrollBehavior,
                    title = { Text(stringResource(R.string.easy_sharing)) },
                    navigationIcon = {
                        IconButton({
                            onBack(viewModel.toJson())
                            Log.e("TAG", "RuleEasyShareActionPage: ${viewModel.toJson()}")
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                        }
                    },
                    actions = {
                    })
            },
            bottomBar = {
                BottomAppBar(actions = {
//                    Spacer(modifier = Modifier.width(8.dp))
//                    Switch(checked = moreSettings, onCheckedChange = {
//                        moreSettings = it
//                        sharedPreferenceUtils.edit.putBoolean(
//                            "open_page_show_status", it
//                        ).apply()
//                    })
                }, floatingActionButton = {
                    ExtendedFloatingActionButton(
                        onClick = { notificationDialogStatus = true },
                        elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation(),
                        icon = { Icon(Icons.AutoMirrored.Filled.Send, null) },
                        text = { Text(stringResource(R.string.test_action)) })
                })
            }) {
            val activity by viewModel.activity.collectAsState()
            if (activity.isNotEmpty()) {
                Column(Modifier.padding(it)) {
                    RuleEasyShareConfig(
                        viewModel,
                        rememberLauncherForActivityResult,
                        variable,
                        variables
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.padding(it)
                ) {
                    items(items = packages) { packageModel ->
                        PackageGridItem(
                            icon = context.packageManager.getActivityIcon(
                                ComponentName(
                                    packageModel.channels,
                                    packageModel.packageName
                                )
                            ), name = packageModel.name
                        ) {
                            viewModel.updateLabel(packageModel.name)
                            viewModel.updatePackageName(packageModel.channels)
                            viewModel.updateActivity(packageModel.packageName)
                        }
                    }
                }
            }

            if (notificationDialogStatus) {
                RuleActionTestNotifications { status, data ->
                    notificationDialogStatus = status
                    if (data == null) return@RuleActionTestNotifications

                    scope.launch {
                        easyShareActionUtils.testAction(viewModel.toData())
                    }
                }
            }
        }
    }
}

@Composable
fun RuleEasyShareConfig(
    viewModel: RuleEasyShareActionViewModel,
    rememberLauncherForActivityResult: ManagedActivityResultLauncher<Intent, ActivityResult>,
    variable: String,
    variables: MutableMap<String, String>,
) {
    val context = LocalContext.current
    val packageName by viewModel.packageName.collectAsState()
    val activity by viewModel.activity.collectAsState()
    Column(Modifier.padding(horizontal = 16.dp)) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            LocalImage(
                model = context.packageManager.getActivityIcon(
                    ComponentName(
                        packageName,
                        activity
                    )
                ),
                contentDescription = "",
                modifier = Modifier.size(64.dp)
            )

            val label by viewModel.label.collectAsState()
            Text(label, style = Typography.titleMedium)

            Spacer(Modifier.height(4.dp))

            Text(activity)
        }

        val text by viewModel.text.collectAsState()
        CounterOutlinedTextField(
            value = text,
            labelText = stringResource(R.string.text),
            maxLength = 500,
            updateValue = { viewModel.updateText(it) },
            leadingIcon = Icons.Default.ContentPaste,
            shortcutMenu = variables
        )

        Row {
            Button(
                onClick = {
                    rememberLauncherForActivityResult.launch(
                        Intent(context, RuleActionShareConfigActivity::class.java).apply {
                            putExtra("resultCode", RuleEventData.EASY_SHARE)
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