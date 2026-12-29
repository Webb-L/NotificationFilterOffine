package top.webb_l.notificationfilter.offline.ui.activity.local.rules.action

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.BuildConfig
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleEventData
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.RuleActionShareConfigActivity
import top.webb_l.notificationfilter.offline.ui.component.DropdownOutlinedTextField
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotifications
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.utils.rule.action.RuleSaveActionUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleSaveActionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleSaveActionPage(
    config: String?,
    variable: String,
    onBack: (json: String) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var moreSettings by remember {
        mutableStateOf(
            MyApplication.sharedPreferenceUtils.shared.getBoolean(
                "popup_action_show_status",
                false
            )
        )
    }

    val viewModel = RuleSaveActionViewModel()
    viewModel.bind(config)
    BackHandler {
        onBack(viewModel.toJson())
    }

    val rememberLauncherForActivityResult =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            val data = it.data ?: return@rememberLauncherForActivityResult
            val extras = data.extras ?: return@rememberLauncherForActivityResult
            val shareConfig = extras.getString("config") ?: ""
            when (it.resultCode.toShort()) {
                RuleEventData.START_SHORTCUT -> viewModel.updateConfig(shareConfig)
            }
        }

    val context = LocalContext.current
    val saveActionUtils by lazy { RuleSaveActionUtils(context) }
    val scope = rememberCoroutineScope()
    var notificationDialogStatus by remember { mutableStateOf(false) }
    NotificationFilterTheme {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    scrollBehavior = scrollBehavior,
                    title = { Text(stringResource(R.string.save_notification_action)) },
                    navigationIcon = {
                        IconButton({ onBack(viewModel.toJson()) }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                        }
                    },
                )
            },
            bottomBar = {
                BottomAppBar(
                    actions = {
//                        Spacer(modifier = Modifier.width(8.dp))
//                        Switch(checked = moreSettings, onCheckedChange = {
//                            moreSettings = it
//                            MyApplication.sharedPreferenceUtils.edit.putBoolean(
//                                "popup_action_show_status", it
//                            ).apply()
//                        })
                    },
                    floatingActionButton = {
                        ExtendedFloatingActionButton(
                            onClick = { notificationDialogStatus = true },
                            elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation(),
                            icon = { Icon(Icons.AutoMirrored.Filled.Send, null) },
                            text = { Text(stringResource(R.string.test_action)) })
                    }
                )
            }
        ) {
            Column(
                Modifier
                    .padding(it)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                RuleSaveActionScreen(
                    viewModel,
                    variable,
                    rememberLauncherForActivityResult,
                    moreSettings
                )
            }

            if (notificationDialogStatus) {
                RuleActionTestNotifications { status, data ->
                    notificationDialogStatus = status
                    if (data == null) return@RuleActionTestNotifications
                    val save = viewModel.toData()
                    // 判断保存通知的保存位置是否等于共享文档
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        if (save.location == 2 && !Environment.isExternalStorageManager()) {
                            context.startActivity(Intent(
                                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                Uri.parse("package:" + BuildConfig.APPLICATION_ID)
                            ).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            })
                            Toast.makeText(
                                context,
                                context.getString(R.string.tips_all_file_manager_permissions),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                    scope.launch {
                        saveActionUtils.testAction(save)
                    }
                }
            }
        }
    }
}

@Composable
private fun RuleSaveActionScreen(
    viewModel: RuleSaveActionViewModel,
    variable: String,
    rememberLauncherForActivityResult: ManagedActivityResultLauncher<Intent, ActivityResult>,
    moreSettings: Boolean
) {
    val context = LocalContext.current
    val location = viewModel.location.collectAsState()
    val locationType = stringArrayResource(R.array.rule_save_notification_location).toList()
    DropdownOutlinedTextField(
        items = locationType,
        labelText = stringResource(R.string.save_location),
        selectedItem = locationType[location.value],
        onSelectedItemChange = {
            viewModel.updateLocation(locationType.indexOf(it))
        })

    Button(onClick = {
        rememberLauncherForActivityResult.launch(
            Intent(context, RuleActionShareConfigActivity::class.java).apply {
                putExtra("keyLabel", context.getString(R.string.table_cell))
                putExtra("valueLabel", context.getString(R.string.content))
                putExtra("resultCode", RuleEventData.START_SHORTCUT)
                putExtra("position", 0)
                putExtra("config", viewModel.config.value)
                putExtra("isUseType", false)
                putExtra("variable", variable)
            })
    }, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.setting_save_action_config))
    }
}