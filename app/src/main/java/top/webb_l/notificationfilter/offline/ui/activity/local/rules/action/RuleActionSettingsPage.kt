package top.webb_l.notificationfilter.offline.ui.activity.local.rules.action

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleEventData
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.ui.theme.Typography
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleActionSettingViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RuleActionSettingsPage(
    viewModel: RuleActionSettingViewModel,
    onBack: (json: RuleActionSettingViewModel) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val index = RuleEventData.eventList.indexOf(viewModel.action)
    val scope = rememberCoroutineScope()

    BackHandler {
        onBack(viewModel)
    }

    NotificationFilterTheme {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    scrollBehavior = scrollBehavior,
                    title = {
                        Text(
                            "${stringResource(RuleEventData.eventName[index])} - ${
                                stringResource(
                                    R.string.event_settings
                                )
                            }"
                        )
                    },
                    navigationIcon = {
                        IconButton({ onBack(viewModel) }) {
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
                val delayExec by viewModel.delayExec.collectAsState()
                Text(
                    "${stringResource(R.string.delay_exec)}(${delayExec.toInt()}s):",
                    style = Typography.bodyMedium
                )
                Slider(
                    modifier = Modifier.semantics { contentDescription = "Localized Description" },
                    value = delayExec,
                    onValueChange = { viewModel.updateDelayExec(it) },
                    valueRange = 0f..10f,
                    onValueChangeFinished = {},
                    steps = 9
                )

                Text(stringResource(R.string.phone_status_text))
                FlowRow {
                    stringArrayResource(R.array.device_status_types).forEachIndexed { index, text ->
                        FilterChip(
                            selected = viewModel.screenType.contains(index),
                            onClick = {
                                with(viewModel.screenType) {
                                    if (contains(index)) {
                                        if (size > 1) remove(index)
                                    } else {
                                        add(index)
                                    }
                                }
                            },
                            label = { Text(text) },
                            modifier = Modifier.padding(horizontal = 4.dp),
                            shape = RoundedCornerShape(25.dp),
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                val execCount by viewModel.execCount.collectAsState()
                val execFailureCount by viewModel.execFailureCount.collectAsState()
                Text(stringResource(R.string.random_exec_text))
                Text(
                    "${stringResource(R.string.run_count)}(${execCount.toInt()}):",
                    style = Typography.bodyMedium
                )
                Slider(
                    modifier = Modifier.semantics { contentDescription = "Localized Description" },
                    value = execCount,
                    onValueChange = {
                        if (execFailureCount >= it) {
                            viewModel.updateExecFailureCount(it - 1)
                        }
                        viewModel.updateExecCount(it)
                    },
                    valueRange = 3f..10f,
                    onValueChangeFinished = {},
                    steps = 7
                )
                Text(
                    "${stringResource(R.string.number_failure)}(${execFailureCount.toInt()}):",
                    style = Typography.bodyMedium
                )
                Slider(
                    modifier = Modifier.semantics { contentDescription = "Localized Description" },
                    value = execFailureCount,
                    onValueChange = { viewModel.updateExecFailureCount(it) },
                    valueRange = 0f..execCount - 1,
                    onValueChangeFinished = {},
                    steps = execCount.toInt() - 2
                )
                if (viewModel.action > 0) {
                    val failureExecNext by viewModel.failureExecNext.collectAsState()
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .toggleable(
                                value = failureExecNext,
                                onValueChange = { viewModel.updateExecFailureExecNext(!failureExecNext) }),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = failureExecNext, onCheckedChange = null)
                        Text(
                            stringResource(R.string.fail_exec_action),
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))

                Text(stringResource(R.string.exec_date_text))
                FlowRow {
                    stringArrayResource(R.array.exec_date_types).forEachIndexed { index, text ->
                        FilterChip(
                            selected = when (index) {
                                0 -> viewModel.execDate.size == 7
                                1 -> viewModel.execDate.size == 5 &&
                                        viewModel.execDate.containsAll(listOf(0, 1, 2, 3, 4))

                                2 -> viewModel.execDate.size == 2 &&
                                        viewModel.execDate.containsAll(listOf(5, 6))

                                else -> false
                            },
                            onClick = {
                                when (index) {
                                    0 -> {
                                        viewModel.execDate.clear()
                                        viewModel.execDate.addAll(listOf(0, 1, 2, 3, 4, 5, 6))
                                    }

                                    1 -> {
                                        viewModel.execDate.clear()
                                        viewModel.execDate.addAll(listOf(0, 1, 2, 3, 4))
                                    }

                                    2 -> {
                                        viewModel.execDate.clear()
                                        viewModel.execDate.addAll(listOf(5, 6))
                                    }

                                    else -> {}
                                }
                            },
                            label = { Text(text) },
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                    }
                }
                FlowRow {
                    stringArrayResource(R.array.exec_date).forEachIndexed { index, text ->
                        FilterChip(
                            selected = viewModel.execDate.contains(index),
                            onClick = {
                                with(viewModel.execDate) {
                                    if (contains(index)) {
                                        if (size > 1) remove(index)
                                    } else {
                                        add(index)
                                    }
                                }
                            },
                            label = { Text(text) },
                            modifier = Modifier.padding(horizontal = 4.dp),
                            shape = RoundedCornerShape(25.dp),
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                val execTimes by viewModel.execTimes.collectAsState()
                Text(stringResource(R.string.exec_time_period_text))
                OutlinedTextField(
                    value = execTimes,
                    modifier = Modifier.fillMaxWidth(),
                    onValueChange = { viewModel.updateExecTimes(it) },
                    shape = RoundedCornerShape(25.dp),
                    supportingText = { Text(stringResource(id = R.string.run_time_ranges_hint)) }
                )
                FlowRow {
                    val regex =
                        Regex("(20|21|22|23|[0-1]\\d):([0-5]\\d)-(20|21|22|23|[0-1]\\d):([0-5]\\d)")
                    for (matchResult in regex.findAll(execTimes)) {
                        AssistChip(
                            onClick = {},
                            label = { Text(matchResult.value) },
                            modifier = Modifier.padding(horizontal = 4.dp),
                            shape = RoundedCornerShape(25.dp),
                        )
                    }
                }
            }
        }
    }
}