package top.webb_l.notificationfilter.offline.ui.activity.local.rules.action

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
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
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.ui.component.OutlinedTextFieldRounded
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotifications
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.utils.rule.action.RuleVibrationActionUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleVibrationActionViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleVibrationActionPage(config: String?, onBack: (json: String) -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var moreSettings by remember {
        mutableStateOf(
//            sharedPreferenceUtils.shared.getBoolean(
//                "click_notification_show_status",
            false
//            )
        )
    }

    val viewModel = RuleVibrationActionViewModel()
    viewModel.bind(config)
    BackHandler {
        onBack(viewModel.toJson())
    }

    val context = LocalContext.current
    val vibrationActionUtils by lazy { RuleVibrationActionUtils(context) }
    val scope = rememberCoroutineScope()
    var notificationDialogStatus by remember { mutableStateOf(false) }
    NotificationFilterTheme {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    scrollBehavior = scrollBehavior,
                    title = { Text(stringResource(R.string.custom_vibration)) },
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
//                        Switch(checked = moreSettings, onCheckedChange = {
//                            moreSettings = it
//                            sharedPreferenceUtils.edit.putBoolean(
//                                "click_notification_show_status", it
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
                RuleVibrationActionScreen(viewModel, moreSettings)
            }

            if (notificationDialogStatus) {
                RuleActionTestNotifications { status, data ->
                    notificationDialogStatus = status
                    if (data == null) return@RuleActionTestNotifications

                    scope.launch {
                        vibrationActionUtils.testAction(viewModel.toData())
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun RuleVibrationActionScreen(
    viewModel: RuleVibrationActionViewModel,
    moreSettings: Boolean
) {
    Text(stringResource(R.string.rule_vibration_mode))
    FlowRow {
        stringArrayResource(R.array.rule_scene_run_config_entries)
            .forEachIndexed { index, text ->
                FilterChip(
                    selected = viewModel.modes.contains(index),
                    onClick = {
                        with(viewModel.modes) {
                            if (contains(index))
                                remove(index)
                            else
                                add(index)
                        }
                    },
                    label = { Text(text) },
                    modifier = Modifier.padding(horizontal = 4.dp),
                    shape = RoundedCornerShape(25.dp),
                )
            }
    }

    val vibration by viewModel.vibration.collectAsState()
    OutlinedTextFieldRounded(
        value = vibration,
        onValueChange = { viewModel.updateVibration(it) },
        supportingText = { Text(stringResource(R.string.vibration_template)) },
        trailingIcon = {
            if (vibration.isNotEmpty()) {
                IconButton(onClick = {
                    viewModel.updateVibration("")
                }) { Icon(Icons.Default.Clear, null) }
            }
        },
        label = { Text(stringResource(R.string.setting_vibration)) },
    )

    Spacer(Modifier.height(8.dp))

    val count by viewModel.count.collectAsState()
    Text("${stringResource(R.string.vibration_count)}(${count.roundToInt()}s):")
    Slider(
        value = count,
        onValueChange = { viewModel.updateCount(it) },
        steps = 30,
        valueRange = 1f..30f
    )
}