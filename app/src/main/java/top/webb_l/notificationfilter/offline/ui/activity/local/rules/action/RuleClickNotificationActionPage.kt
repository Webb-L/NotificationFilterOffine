package top.webb_l.notificationfilter.offline.ui.activity.local.rules.action

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.CheckboxWithLabel
import top.webb_l.notificationfilter.offline.ui.component.CounterOutlinedTextField
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotifications
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.utils.rule.action.RuleClickNotificationActionUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleClickActionViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleClickNotificationActionPage(
    config: String?,
    variables: MutableMap<String, String>,
    onBack: (json: String) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var moreSettings by remember {
        mutableStateOf(
            sharedPreferenceUtils.shared.getBoolean(
                "click_notification_show_status",
                false
            )
        )
    }

    val viewModel = RuleClickActionViewModel()
    viewModel.bind(config)
    BackHandler {
        onBack(viewModel.toJson())
    }

    val context = LocalContext.current
    val clickNotificationActionUtils by lazy { RuleClickNotificationActionUtils(context) }
    val scope = rememberCoroutineScope()
    var notificationDialogStatus by remember { mutableStateOf(false) }
    NotificationFilterTheme {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    scrollBehavior = scrollBehavior,
                    title = { Text(stringResource(R.string.auto_clicked_notification)) },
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
                                "click_notification_show_status", it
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
                RuleClickNotificationActionScreen(viewModel, variables, moreSettings)
            }

            if (notificationDialogStatus) {
                RuleActionTestNotifications { status, data ->
                    notificationDialogStatus = status
                    if (data == null) return@RuleActionTestNotifications

                    scope.launch {
                        clickNotificationActionUtils.testAction(
                            clickNotification = viewModel.toData(),
                            notificationInfo = data
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RuleClickNotificationActionScreen(
    viewModel: RuleClickActionViewModel,
    variables: MutableMap<String, String>,
    moreSettings: Boolean
) {
    Column((Modifier.padding(horizontal = 16.dp))) {
        val delayClick by viewModel.delayClick.collectAsState()
        Text("${stringResource(R.string.delay_remove)}(${delayClick.roundToInt()}s):")
        Slider(
            value = delayClick,
            onValueChange = { viewModel.updateDelayClick(it) },
            steps = 15,
            valueRange = 0f..15f
        )
    }

    if (moreSettings) {
        val tip by viewModel.tip.collectAsState()
        CheckboxWithLabel(
            text = stringResource(R.string.open_before_tip),
            checked = tip,
            onCheckedChange = { viewModel.updateTip(it) }
        )
        if (tip) {
            val floatTip by viewModel.floatTip.collectAsState()
            CheckboxWithLabel(
                text = stringResource(R.string.float_tip),
                checked = floatTip,
                onCheckedChange = { viewModel.updateFloatTip(it) }
            )
            val tipText by viewModel.tipText.collectAsState()
            Box(Modifier.padding(horizontal = 16.dp)) {
                CounterOutlinedTextField(
                    value = tipText,
                    labelText = stringResource(R.string.custom_tip),
                    maxLength = 100,
                    updateValue = { viewModel.updateTipText(it) },
                    leadingIcon = Icons.Default.DesignServices,
                    shortcutMenu = variables
                )
            }
        }
    }
}