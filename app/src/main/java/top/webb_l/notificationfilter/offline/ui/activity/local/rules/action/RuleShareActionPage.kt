package top.webb_l.notificationfilter.offline.ui.activity.local.rules.action

import android.util.Log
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
import androidx.compose.material.icons.filled.DesignServices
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
import top.webb_l.notificationfilter.offline.ui.component.CounterOutlinedTextField
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotifications
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.utils.rule.action.RuleShareActionUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleShareActionViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleShareActionPage(
    config: String?,
    variables: MutableMap<String, String>,
    onBack: (json: String) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var moreSettings by remember {
        mutableStateOf(
            sharedPreferenceUtils.shared.getBoolean(
                "share_action_show_status",
                false
            )
        )
    }

    val viewModel = RuleShareActionViewModel()
    viewModel.bind(config)
    BackHandler {
        onBack(viewModel.toJson())
    }

    val context = LocalContext.current
    val shareActionUtils by lazy { RuleShareActionUtils(context, null) }
    val scope = rememberCoroutineScope()
    var notificationDialogStatus by remember { mutableStateOf(false) }
    NotificationFilterTheme {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    scrollBehavior = scrollBehavior,
                    title = { Text(stringResource(R.string.share_notification)) },
                    navigationIcon = {
                        IconButton({
                            Log.e("TAG", "RuleShareActionPage: ${viewModel.toJson()}")
                            onBack(viewModel.toJson())
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                        }
                    },
                )
            },
            bottomBar = {
                BottomAppBar(
                    actions = {
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(checked = moreSettings,
                            onCheckedChange = {
                                moreSettings = it
                                sharedPreferenceUtils.edit.putBoolean(
                                    "share_action_show_status", it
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
                RuleShareActionScreen(viewModel, variables, moreSettings)
            }

            if (notificationDialogStatus) {
                RuleActionTestNotifications { status, data ->
                    notificationDialogStatus = status
                    if (data == null) return@RuleActionTestNotifications

                    scope.launch {
                        shareActionUtils.testAction(
                            notificationInfo = data,
                            share = viewModel.toData(),
                        )
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RuleShareActionScreen(
    viewModel: RuleShareActionViewModel,
    variables: MutableMap<String, String>,
    moreSettings: Boolean
) {
    Column(Modifier.padding(horizontal = 16.dp)) {
        val type by viewModel.type.collectAsState()
        Text(stringResource(R.string.hide_type_text))
        FlowRow {
            FilterChip(
                selected = type == 0,
                onClick = { viewModel.updateType(0) },
                label = { Text(stringResource(R.string.date)) },
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            FilterChip(
                selected = type == 1,
                onClick = { viewModel.updateType(1) },
                label = { Text(stringResource(R.string.follow_notification)) },
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        if (type == 0) {
            val second by viewModel.second.collectAsState()
            Text("${stringResource(R.string.hide_time)}(${second.roundToInt()}s):")
            Slider(
                value = second,
                onValueChange = { viewModel.updateSecond(it) },
                steps = 30,
                valueRange = 0f..30f
            )
        }

        if (type == 1) {
            val followType by viewModel.followType.collectAsState()
            FlowRow {
                FilterChip(
                    selected = followType == 0,
                    onClick = { viewModel.updateFollowType(0) },
                    label = { Text(stringResource(R.string.notification_not_hide_and_tip_not_hide)) },
                    modifier = Modifier.padding(horizontal = 4.dp),
                    shape = RoundedCornerShape(25.dp)
                )
                FilterChip(
                    selected = followType == 1,
                    onClick = { viewModel.updateFollowType(1) },
                    label = { Text(stringResource(R.string.long_tip)) },
                    modifier = Modifier.padding(horizontal = 4.dp),
                    shape = RoundedCornerShape(25.dp)
                )
            }
        }
    }

    if (moreSettings) {
        Spacer(Modifier.height(16.dp))
        Column(Modifier.padding(horizontal = 16.dp)) {
            val title by viewModel.title.collectAsState()
            CounterOutlinedTextField(
                value = title,
                labelText = stringResource(R.string.title),
                maxLength = 500,
                updateValue = { viewModel.updateTitle(it) },
                leadingIcon = Icons.Default.DesignServices,
                shortcutMenu = variables
            )

            val subtitle by viewModel.subtitle.collectAsState()
            CounterOutlinedTextField(
                value = subtitle,
                labelText = stringResource(R.string.subtitle),
                maxLength = 500,
                updateValue = { viewModel.updateSubTitle(it) },
                leadingIcon = Icons.Default.DesignServices,
                shortcutMenu = variables
            )

            val content by viewModel.content.collectAsState()
            CounterOutlinedTextField(
                value = content,
                labelText = stringResource(R.string.content),
                maxLength = 500,
                updateValue = { viewModel.updateContent(it) },
                leadingIcon = Icons.Default.DesignServices,
                shortcutMenu = variables
            )
        }
    }
}