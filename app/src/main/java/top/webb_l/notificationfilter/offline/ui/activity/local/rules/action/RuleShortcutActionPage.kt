package top.webb_l.notificationfilter.offline.ui.activity.local.rules.action

import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast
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
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.RuleActionShareConfigActivity
import top.webb_l.notificationfilter.offline.ui.component.OutlinedTextFieldRounded
import top.webb_l.notificationfilter.offline.ui.component.PackageGridItem
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotifications
import top.webb_l.notificationfilter.offline.ui.component.ShareAppArgumentBottomSheetDialog
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.ui.theme.Typography
import top.webb_l.notificationfilter.offline.utils.rule.action.RuleShortcutActionUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleShortcutActionViewModel
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.EventShareAppConfigViewModel
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.RuleStartShortcutActionConfigViewModel
import java.net.URI

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleShortcutActionPage(
    config: String?,
    variable: String,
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

    val viewModel = RuleShortcutActionViewModel()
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
                RuleEventData.START_SHORTCUT -> viewModel.updateConfig(shareConfig)
            }
        }

    // 获取创建的快捷方式。
    val registerForActivityResultShortcut = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (it.resultCode != android.app.Activity.RESULT_OK || it.data == null || it.data?.extras == null)
            return@rememberLauncherForActivityResult
        val data = it.data ?: return@rememberLauncherForActivityResult
        val extras = data.extras ?: return@rememberLauncherForActivityResult
        val configs = mutableListOf<EventShareAppConfigViewModel>()
        val intent = extras.get(Intent.EXTRA_SHORTCUT_INTENT) as Intent
        intent.extras?.apply {
            keySet()?.forEach { key ->
                val type = (get(key) ?: "").javaClass.name.split(".").last().lowercase()
                configs.add(EventShareAppConfigViewModel(key, type, getString(key, "")))
            }
        }
        val activity = intent.component?.className ?: ""
        val packageName = (intent.component?.packageName ?: intent.`package`) ?: ""
        val label = try {
            context.packageManager.getActivityInfo(ComponentName(packageName, activity), 0)
                .loadLabel(context.packageManager).toString()
        } catch (e: PackageManager.NameNotFoundException) {
            extras.getString(Intent.EXTRA_SHORTCUT_NAME) ?: ""
        }

        viewModel.updateLabel(label)
        viewModel.updateAction(intent.action ?: "")
        viewModel.categories.addAll(intent.categories)
        viewModel.updateActivity(activity)
        viewModel.updateUri((intent.data ?: URI.create("")).toString())
        viewModel.flags.add(intent.flags)
        viewModel.updatePackageName(packageName)
        viewModel.updateType(intent.type ?: "")
        viewModel.updateConfig(ShareAppArgumentBottomSheetDialog.listToJsonString(configs))
    }


    val shortcuts = context.packageManager.queryIntentActivities(Intent().apply {
        action = Intent.ACTION_CREATE_SHORTCUT
    }, 0).map { activity ->
        RuleStartShortcutActionConfigViewModel(
            label = activity.activityInfo.loadLabel(context.packageManager).toString(),
            action = "",
            categories = setOf(),
            packageName = activity.activityInfo.packageName,
            activity = activity.activityInfo.name,
            data = "",
            flags = listOf(Intent.FLAG_ACTIVITY_NEW_TASK),
            type = "",
            config = ""
        )
    }.sortedBy { it.label }

    val shortcutActionUtils by lazy { RuleShortcutActionUtils(context) }
    val scope = rememberCoroutineScope()
    var notificationDialogStatus by remember { mutableStateOf(false) }
    NotificationFilterTheme {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    scrollBehavior = scrollBehavior,
                    title = { Text(stringResource(R.string.open_shortcut)) },
                    navigationIcon = {
                        IconButton({
                            onBack(viewModel.toJson())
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
                    RuleShortcutConfig(
                        viewModel,
                        rememberLauncherForActivityResult,
                        variable,
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.padding(it)
                ) {
                    items(items = shortcuts) { viewModel ->
                        PackageGridItem(
                            icon = context.packageManager.getActivityIcon(
                                ComponentName(
                                    viewModel.packageName,
                                    viewModel.activity
                                )
                            ), name = viewModel.label
                        ) {
                            try {
                                registerForActivityResultShortcut.launch(Intent().apply {
                                    component =
                                        ComponentName(viewModel.packageName, viewModel.activity)
                                })
                            } catch (e: Exception) {
                                Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }

            if (notificationDialogStatus) {
                RuleActionTestNotifications { status, data ->
                    notificationDialogStatus = status
                    if (data == null) return@RuleActionTestNotifications

                    scope.launch {
                        shortcutActionUtils.testAction(
                            viewModel.toData(),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleShortcutConfig(
    viewModel: RuleShortcutActionViewModel,
    rememberLauncherForActivityResult: ManagedActivityResultLauncher<Intent, ActivityResult>,
    variable: String,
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

        val action by viewModel.action.collectAsState()
        OutlinedTextFieldRounded(value = action,
            label = {
                Text(stringResource(R.string.activity_actions))
            }, onValueChange = {}, readOnly = true
        )
        OutlinedTextFieldRounded(value = viewModel.categories.first(),
            label = {
                Text(stringResource(R.string.activity_categories))
            }, onValueChange = {}, readOnly = true
        )

        Row {
            Button(
                onClick = {
                    rememberLauncherForActivityResult.launch(
                        Intent(context, RuleActionShareConfigActivity::class.java).apply {
                            putExtra("resultCode", RuleEventData.START_SHORTCUT)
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