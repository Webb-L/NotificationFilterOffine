package top.webb_l.notificationfilter.offline.ui.activity.local.rules

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import top.webb_l.notificationfilter.offline.MyApplication.Companion.sharedPreferenceUtils
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleEventData
import top.webb_l.notificationfilter.offline.data.RuleEventData.ruleBroadcastMode
import top.webb_l.notificationfilter.offline.service.FilterNotificationListenerService
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme

class RuleBroadcastModeActivity : ComponentActivity() {
    private val broadcastModes = setOf(
        R.string.do_not_disturb_mode,
        R.string.quiet_mode,
        R.string.vibration_mode,
    )

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)

        setContent {
            var expanded by remember { mutableStateOf(false) }
            val scenes = remember {
                mutableStateListOf("")
            }
            scenes.apply {
                clear()
                addAll(
                    sharedPreferenceUtils.shared.getStringSet(
                        "ruleBroadcastModeScenes",
                        setOf(
                            getString(R.string.do_not_disturb_mode),
                            getString(R.string.quiet_mode),
                            getString(R.string.vibration_mode),
                        )
                    ) ?: setOf(
                        getString(R.string.do_not_disturb_mode),
                        getString(R.string.quiet_mode),
                        getString(R.string.vibration_mode),
                    )
                )
            }

            val replaceActions = remember {
                mutableStateListOf(RuleEventData.NONE)
            }
            replaceActions.apply {
                clear()
                val ruleBroadcastModeReplaceActions = ruleBroadcastMode.map {
                    it.toString()
                }.toSet()
                addAll(
                    (sharedPreferenceUtils.shared.getStringSet(
                        "ruleBroadcastModeReplaceActions",
                        ruleBroadcastModeReplaceActions
                    ) ?: ruleBroadcastModeReplaceActions).map {
                        it.toShort()
                    }
                )
            }

            NotificationFilterTheme {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text(stringResource(R.string.rule_broadcast_mode)) },
                            navigationIcon = {
                                IconButton({ finish() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                                }
                            },
                        )
                    }
                ) {
                    Column(
                        Modifier
                            .padding(it)
                            .padding(horizontal = 16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Card(
                            shape = RoundedCornerShape(25.dp)
                        ) {
                            Box(
                                modifier = Modifier.toggleable(
                                    value = FilterNotificationListenerService.ruleBroadcastMode.collectAsState().value,
                                    onValueChange = {
                                        FilterNotificationListenerService.setRuleBroadcastMode(!FilterNotificationListenerService.ruleBroadcastMode.value)
                                    }
                                )
                            ) {
                                Column(
                                    Modifier
                                        .padding(16.dp)
                                ) {
                                    Text(stringResource(R.string.broadcast_mode_status))
                                    Switch(
                                        checked = FilterNotificationListenerService.ruleBroadcastMode.collectAsState().value,
                                        thumbContent = {
                                            if (FilterNotificationListenerService.ruleBroadcastMode.collectAsState().value) {
                                                Icon(Icons.Default.Check, contentDescription = null)
                                            }
                                        },
                                        onCheckedChange = null
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    ExposedDropdownMenuBox(
                                        expanded = expanded,
                                        onExpandedChange = {
                                            expanded = !expanded
                                        },
                                    ) {
                                        val sceneText = scenes.toList().toString()
                                        OutlinedTextField(
                                            readOnly = true,
                                            value = sceneText.substring(1, sceneText.length - 1),
                                            onValueChange = { },
                                            label = { Text(stringResource(R.string.scene)) },
                                            shape = RoundedCornerShape(25.dp),
                                            modifier = Modifier
                                                .menuAnchor()
                                                .fillMaxWidth(),
                                            trailingIcon = {
                                                ExposedDropdownMenuDefaults.TrailingIcon(
                                                    expanded = expanded
                                                )
                                            },
                                        )
                                        ExposedDropdownMenu(
                                            expanded = expanded,
                                            onDismissRequest = {
                                                expanded = false
                                            },
                                            Modifier.clip(RoundedCornerShape(25.dp))
                                        ) {
                                            broadcastModes.forEach { item ->
                                                val text = stringResource(item)
                                                val (checkedState, onStateChange) = remember {
                                                    mutableStateOf(
                                                        scenes.contains(text)
                                                    )
                                                }
                                                Row(
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .height(56.dp)
                                                        .toggleable(
                                                            value = checkedState,
                                                            onValueChange = {
                                                                if (scenes.contains(text)) {
                                                                    scenes.remove(text)
                                                                } else {
                                                                    scenes.add(text)
                                                                }
                                                                onStateChange(scenes.contains(text))
                                                                sharedPreferenceUtils.edit
                                                                    .putStringSet(
                                                                        "ruleBroadcastModeScenes",
                                                                        scenes.toSet()
                                                                    )
                                                                    .apply()
                                                            },
                                                            role = Role.Checkbox
                                                        )
                                                        .padding(horizontal = 16.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Checkbox(
                                                        checked = checkedState,
                                                        onCheckedChange = null
                                                    )
                                                    Text(
                                                        text = text,
                                                        style = MaterialTheme.typography.bodyLarge,
                                                        modifier = Modifier.padding(start = 16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        Text(stringResource(R.string.broadcast_mode_status_replace_status))
                        FlowRow {
                            for (action in ruleBroadcastMode) {
                                val eventIndex = RuleEventData.eventList.indexOf(action)
                                val eventName = RuleEventData.eventName[eventIndex]
                                val (checkedState, onStateChange) = remember {
                                    mutableStateOf(replaceActions.contains(action))
                                }
                                FilterChip(
                                    selected = checkedState,
                                    onClick = {
                                        if (replaceActions.contains(action)) {
                                            replaceActions.remove(action)
                                        } else {
                                            replaceActions.add(action)
                                        }
                                        onStateChange(replaceActions.contains(action))
                                        sharedPreferenceUtils.edit
                                            .putStringSet(
                                                "ruleBroadcastModeReplaceActions",
                                                replaceActions.map { replaceAction ->
                                                    replaceAction.toString()
                                                }.toSet()
                                            )
                                            .apply()
                                    },
                                    label = { Text(stringResource(eventName)) },
                                    modifier = Modifier.padding(horizontal = 4.dp),
                                    shape = RoundedCornerShape(25.dp),
                                    trailingIcon = {
                                    },
                                    leadingIcon = {
                                        if (checkedState) {
                                            Icon(
                                                Icons.Default.Check,
                                                contentDescription = null
                                            )
                                        } else {
                                            Icon(
                                                painterResource(id = RuleEventData.eventIcon[eventIndex]),
                                                contentDescription = null
                                            )
                                        }
                                    }
                                )
                            }
                        }

                    }
                }
            }
        }
    }
}