package top.webb_l.notificationfilter.offline.ui.activity.local.rules.action

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DesignServices
import androidx.compose.material3.BottomAppBar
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.ui.component.CounterOutlinedTextField
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotifications
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.utils.rule.action.RuleToastActionUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleToastActionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleToastActionPage(
    config: String?,
    variables: MutableMap<String, String>,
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

    val viewModel = RuleToastActionViewModel()
    viewModel.bind(config)
    BackHandler {
        onBack(viewModel.toJson())
    }

    val context = LocalContext.current
    val toastActionUtils by lazy { RuleToastActionUtils(context) }
    val scope = rememberCoroutineScope()
    var notificationDialogStatus by remember { mutableStateOf(false) }
    NotificationFilterTheme {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    scrollBehavior = scrollBehavior,
                    title = { Text(stringResource(R.string.toast_notification_action)) },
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
                RuleToastActionScreen(viewModel, variables, moreSettings)
            }

            if (notificationDialogStatus) {
                RuleActionTestNotifications { status, data ->
                    notificationDialogStatus = status
                    if (data == null) return@RuleActionTestNotifications

                    scope.launch {
                        toastActionUtils.testAction(viewModel.toData())
                    }
                }
            }
        }
    }
}

@Composable
private fun RuleToastActionScreen(
    viewModel: RuleToastActionViewModel,
    variables: MutableMap<String, String>,
    moreSettings: Boolean
) {

    val toast by viewModel.toast.collectAsState()
    CounterOutlinedTextField(
        value = toast,
        labelText = stringResource(R.string.text),
        maxLength = 100,
        updateValue = {
            viewModel.updateToast(it)
        },
        leadingIcon = Icons.Default.DesignServices,
        shortcutMenu = variables
    )
}