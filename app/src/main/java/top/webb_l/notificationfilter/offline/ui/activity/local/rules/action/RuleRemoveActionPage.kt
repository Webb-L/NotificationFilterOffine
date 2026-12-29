package top.webb_l.notificationfilter.offline.ui.activity.local.rules.action

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import top.webb_l.notificationfilter.offline.MyApplication.Companion.sharedPreferenceUtils
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.service.FilterNotificationListenerService
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.CheckboxWithLabel
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotifications
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.utils.rule.action.RuleRemoveActionUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleRemoveActionViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleRemoveActionPage(config: String?, onBack: (json: String) -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var moreSettings by remember {
        mutableStateOf(
            sharedPreferenceUtils.shared.getBoolean(
                "remove_notification_show_status",
                false
            )
        )
    }

    val viewModel = RuleRemoveActionViewModel()
    viewModel.bind(config)
    BackHandler {
        onBack(viewModel.toJson())
    }

    val context = LocalContext.current
    val removeActionUtils by lazy { RuleRemoveActionUtils(context) }
    val scope = rememberCoroutineScope()
    var notificationDialogStatus by remember { mutableStateOf(false) }


    NotificationFilterTheme {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    scrollBehavior = scrollBehavior,
                    title = { Text(stringResource(R.string.remove_notification)) },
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
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(checked = moreSettings, onCheckedChange = {
                            moreSettings = it
                            sharedPreferenceUtils.edit.putBoolean(
                                "remove_notification_show_status", it
                            ).apply()
                        })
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
                    .verticalScroll(rememberScrollState())
            ) {
                RuleRemoveActionScreen(viewModel, moreSettings)
            }

            if (notificationDialogStatus) {
                RuleActionTestNotifications { status, data ->
                    notificationDialogStatus = status
                    if (data == null) return@RuleActionTestNotifications

                    scope.launch {
                        removeActionUtils.testAction(
                            viewModel.toData(),
                            FilterNotificationListenerService, data.isOngoing, data.key
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RuleRemoveActionScreen(viewModel: RuleRemoveActionViewModel, moreSettings: Boolean) {
    val fixed by viewModel.fixed.collectAsState()
    CheckboxWithLabel(
        text = stringResource(R.string.remove_fixed_notification),
        checked = fixed,
        onCheckedChange = { viewModel.updateFixed(it) }
    )

    Column((Modifier.padding(horizontal = 16.dp))) {
        val delaySecond by viewModel.delaySecond.collectAsState()
        Text("${stringResource(R.string.delay_remove)}(${delaySecond.roundToInt()}s):")
        Slider(
            value = delaySecond,
            onValueChange = { viewModel.updateDelaySecond(it) },
            steps = 60,
            valueRange = 0f..59f
        )
    }

    if (moreSettings) {
        Column((Modifier.padding(horizontal = 16.dp))) {
            val delayMinute by viewModel.delayMinute.collectAsState()
            Text("${stringResource(R.string.delay_remove)}(${delayMinute.roundToInt()}m):")
            Slider(
                value = delayMinute,
                onValueChange = { viewModel.updateDelayMinute(it) },
                steps = 60,
                valueRange = 0f..59f
            )
        }

        Column((Modifier.padding(horizontal = 16.dp))) {
            val delayHour by viewModel.delayHour.collectAsState()
            Text("${stringResource(R.string.delay_remove)}(${delayHour.roundToInt()}h):")
            Slider(
                value = delayHour,
                onValueChange = { viewModel.updateDelayHour(it) },
                steps = 6,
                valueRange = 0f..6f
            )
        }

        val repeat by viewModel.repeat.collectAsState()
        CheckboxWithLabel(
            text = stringResource(R.string.remove_repeat),
            checked = repeat,
            onCheckedChange = { viewModel.updateRepeat(it) }
        )

        if (repeat) {
            Column((Modifier.padding(horizontal = 16.dp))) {
                val repeatHour by viewModel.repeatHour.collectAsState()
                Text("${stringResource(R.string.repeat_time)}(${repeatHour.roundToInt()}h):")
                Slider(
                    value = repeatHour,
                    onValueChange = { viewModel.updateRepeatHour(it) },
                    steps = 24,
                    valueRange = 0f..24f
                )
            }

            Column((Modifier.padding(horizontal = 16.dp))) {
                val repeatMinute by viewModel.repeatMinute.collectAsState()
                Text("${stringResource(R.string.repeat_time)}(${repeatMinute.roundToInt()}m):")
                Slider(
                    value = repeatMinute,
                    onValueChange = { viewModel.updateRepeatMinute(it) },
                    steps = 60,
                    valueRange = 0f..59f
                )
            }
        }

        val before by viewModel.before.collectAsState()
        CheckboxWithLabel(
            text = stringResource(R.string.remove_package_prior_notice),
            checked = before,
            onCheckedChange = { viewModel.updateBefore(it) }
        )
    }
}