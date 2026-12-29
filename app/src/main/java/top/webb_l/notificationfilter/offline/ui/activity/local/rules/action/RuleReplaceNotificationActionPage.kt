package top.webb_l.notificationfilter.offline.ui.activity.local.rules.action

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DesignServices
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
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationManager
import top.webb_l.notificationfilter.offline.MyApplication.Companion.sharedPreferenceUtils
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.ui.activity.local.notifications.channel.ChannelEditActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.notifications.channel.ChannelManageActivity
import top.webb_l.notificationfilter.offline.ui.component.CounterOutlinedTextField
import top.webb_l.notificationfilter.offline.ui.component.DropdownOutlinedTextField
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotifications
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.utils.rule.action.RuleFixedActionUtils
import top.webb_l.notificationfilter.offline.utils.rule.action.RuleTipActionUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleReplaceActionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleReplaceNotificationActionPage(
    config: String?,
    type: String,
    variables: MutableMap<String, String>,
    onBack: (json: String) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var moreSettings by remember {
        mutableStateOf(
            sharedPreferenceUtils.shared.getBoolean(
                "${type}_action_show_status",
                false
            )
        )
    }

    val viewModel = RuleReplaceActionViewModel()
    viewModel.bind(config)
    BackHandler {
        onBack(viewModel.toJson())
    }
    viewModel.updateChannel("${type}_default")

    val context = LocalContext.current
    val fixedActionUtils by lazy { RuleFixedActionUtils(context) }
    val tipActionUtils by lazy { RuleTipActionUtils(context) }
    val scope = rememberCoroutineScope()
    var notificationDialogStatus by remember { mutableStateOf(false) }
    NotificationFilterTheme {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    scrollBehavior = scrollBehavior,
                    title = {
                        Text(
                            stringResource(
                                if (type == "fixed")
                                    R.string.convert_to_fixed_notification
                                else
                                    R.string.convert_to_notification
                            )
                        )
                    },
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
                                "${type}_action_show_status", it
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
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                RuleReplaceNotificationActionScreen(viewModel, type, variables, moreSettings)
            }

            if (notificationDialogStatus) {
                RuleActionTestNotifications { status, data ->
                    notificationDialogStatus = status
                    if (data == null) return@RuleActionTestNotifications

                    scope.launch {
                        if (type == "fixed") {
                            fixedActionUtils.testAction(
                                viewModel.toFixedData(),
                                data
                            )
                        } else {
                            tipActionUtils.testAction(
                                viewModel.toTipData(),
                                data
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RuleReplaceNotificationActionScreen(
    viewModel: RuleReplaceActionViewModel,
    type: String,
    variables: MutableMap<String, String>,
    moreSettings: Boolean
) {
    val context = LocalContext.current

    val title by viewModel.title.collectAsState()
    CounterOutlinedTextField(
        value = title,
        labelText = stringResource(R.string.title),
        maxLength = 100,
        updateValue = {
            viewModel.updateTitle(it)
        },
        leadingIcon = Icons.Default.DesignServices,
        shortcutMenu = variables
    )

    val subtitle by viewModel.subtitle.collectAsState()
    CounterOutlinedTextField(
        value = subtitle,
        labelText = stringResource(R.string.subtitle),
        maxLength = 50,
        updateValue = {
            viewModel.updateSubTitle(it)
        },
        leadingIcon = Icons.Default.DesignServices,
        shortcutMenu = variables
    )

    val content by viewModel.content.collectAsState()
    CounterOutlinedTextField(
        value = content,
        labelText = stringResource(R.string.content),
        maxLength = 500,
        updateValue = {
            viewModel.updateContent(it)
        },
        leadingIcon = Icons.Default.DesignServices,
        shortcutMenu = variables
    )

    if (moreSettings) {
        val channelNames = arrayListOf<String>()
        val channelNotifications = notificationManager.notificationChannels.filter {
            val contains = it.id.indexOf("${type}_") == 0
            if (contains) {
                channelNames.add(it.name.toString())
            }
            contains
        }

        var helperText by remember {
            mutableStateOf("")
        }


        val channel by viewModel.channel.collectAsState()
        DropdownOutlinedTextField(
            items = channelNames,
            selectedItem = notificationManager.getNotificationChannel(channel).name.toString(),
            labelText = stringResource(R.string.select_notification_channel),
            helperText = helperText,
            onSelectedItemChange = {
                val notificationChannel = channelNotifications[channelNames.indexOf(it)]
                viewModel.updateChannel(notificationChannel.id)
                helperText = notificationChannel.description
            })

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Button(onClick = {
                context.startActivity(Intent(context, ChannelManageActivity::class.java).apply {
                    putExtra("channelType", type)
                })
            }) {
                Text(stringResource(R.string.mamage_notification_channel))
            }
            Button(onClick = {
                context.startActivity(Intent(context, ChannelEditActivity::class.java).apply {
                    putExtra("channelType", type)
                })
            }) {
                Text(stringResource(R.string.create_notification_channel))
            }
        }
    }
}