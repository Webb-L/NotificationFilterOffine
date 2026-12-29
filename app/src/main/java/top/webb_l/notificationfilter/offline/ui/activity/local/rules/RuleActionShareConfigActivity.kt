package top.webb_l.notificationfilter.offline.ui.activity.local.rules

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import top.webb_l.notificationfilter.offline.MyApplication.Companion.sharedPreferenceUtils
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleEventData
import top.webb_l.notificationfilter.offline.ui.component.CustomBanner
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.utils.rule.output.OutputMatchNotification
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.RuleActionShareConfigViewModel
import java.util.*

class RuleActionShareConfigActivity : ComponentActivity() {
    private val variables = mutableMapOf<String, String>()
    private lateinit var mOnBackPressedDispatcher: OnBackPressedDispatcher
    private val types =
        listOf(
            "string",
            "int",
            "short",
            "long",
            "byte",
            "boolean",
            "float",
            "double"
        )

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)
        val isUseType = intent.getBooleanExtra("isUseType", false)
        loadVariable()

        setContent {
            val keyLabel = intent.getStringExtra("keyLabel")
                ?: stringResource(R.string.rule_share_key)
            val valueLabel = intent.getStringExtra("valueLabel")
                ?: stringResource(R.string.rule_share_value)

            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()
            val configs = remember { mutableStateListOf<RuleActionShareConfigViewModel>() }
            val config = intent.getStringExtra("config") ?: ""
            if (config.isEmpty()) {
                configs.add(RuleActionShareConfigViewModel(keyString = "${keyLabel}1"))
            } else {
                configs.addAll(RuleActionShareConfigViewModel.jsonStringToList(config))
            }
            var showTips by remember {
                mutableStateOf(
                    sharedPreferenceUtils.shared.getBoolean(
                        "RuleActionShareConfigActivity_showTips",
                        true
                    )
                )
            }

            mOnBackPressedDispatcher = onBackPressedDispatcher
            mOnBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    setResult(intent.getShortExtra("resultCode", 0).toInt(), Intent().apply {
                        putExtra("config", RuleActionShareConfigViewModel.listToJsonString(configs))
                        putExtra("position", intent.getIntExtra("position", 0))
                    })
                    finish()
                }
            })

            val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
            NotificationFilterTheme {
                Scaffold(
                    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            scrollBehavior = scrollBehavior,
                            title = { Text(stringResource(R.string.action_share_config)) },
                            navigationIcon = {
                                IconButton({ mOnBackPressedDispatcher.onBackPressed() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                                }
                            }
                        )
                    },
                ) { paddingValues ->
                    Column(
                        Modifier
                            .padding(paddingValues)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        if (showTips) {
                            CustomBanner(
                                button2Text = stringResource(android.R.string.ok),
                                button2ClickListener = {
                                    sharedPreferenceUtils.edit.putBoolean(
                                        "RuleActionShareConfigActivity_showTips",
                                        false
                                    ).apply()
                                    showTips = false
                                }
                            ) {
                                Text(stringResource(R.string.RuleActionShareConfigActivityFirstOpenTips))
                            }
                        }
                        configs.forEachIndexed { index, config ->
                            Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                                SaveActionItem(
                                    config = config,
                                    isUseType = isUseType,
                                    keyLabel = keyLabel,
                                    valueLabel = valueLabel,
                                    moveUpConfig = if (index == 0) null else fun() {
                                        val tempList = configs.toMutableList()
                                        Collections.swap(tempList, index, index - 1)
                                        configs.clear()
                                        configs.addAll(tempList)
                                    },
                                    moveDownConfig = if (index == configs.size - 1) null else fun() {
                                        val tempList = configs.toMutableList()
                                        Collections.swap(tempList, index, index + 1)
                                        configs.clear()
                                        configs.addAll(tempList)
                                    },
                                    removeConfig = { configs.removeAt(index) },
                                    addConfig = {
                                        configs.add(
                                            index + 1,
                                            RuleActionShareConfigViewModel(keyString = "$keyLabel${configs.size + 1}")
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        mOnBackPressedDispatcher.onBackPressed()
    }

    // 加载变量
    private fun loadVariable() {
        if (!intent.getBooleanExtra("isUseVariable", true)) return
        var variable = intent.getStringExtra("variable") ?: ""
        if (intent.getShortExtra("resultCode", 0) == RuleEventData.SAVE_NOTIFICATION) {
            variable += "\n" + getString(R.string.save_notification_variable_default_text)
        }
        val globalVariable = sharedPreferenceUtils.shared.getString(
            "global_variable_text",
            getString(R.string.global_variable_default_text)
        ) ?: getString(R.string.global_variable_default_text)
        variable += "\n" + globalVariable
        variables.putAll(OutputMatchNotification.descriptionVariableNames(variable))
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun SaveActionItem(
        config: RuleActionShareConfigViewModel,
        isUseType: Boolean,
        keyLabel: String,
        valueLabel: String,
        moveUpConfig: (() -> Unit)? = null,
        moveDownConfig: (() -> Unit)? = null,
        removeConfig: () -> Unit,
        addConfig: () -> Unit,
    ) {
        Card(shape = RoundedCornerShape(25.dp)) {
            val shareKey = config.shareKey.collectAsState()
            Column(Modifier.padding(8.dp)) {
                OutlinedTextField(
                    value = shareKey.value,
                    onValueChange = { config.setShareKey(it) },
                    label = { Text(keyLabel) },
                    shape = RoundedCornerShape(25.dp),
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        if (shareKey.value.text.isNotEmpty()) {
                            IconButton(onClick = { config.setShareKey(shareKey.value.copy("")) }) {
                                Icon(Icons.Default.Clear, contentDescription = null)
                            }
                        }
                    }
                )

                Row {
                    // 分享类型
                    if (isUseType) {
                        var expanded by remember { mutableStateOf(false) }
                        val shareType = config.shareType.collectAsState()
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = {
                                expanded = !expanded
                            },
                        ) {
                            OutlinedTextField(
                                readOnly = true,
                                value = shareType.value,
                                onValueChange = { },
                                label = { Text(stringResource(R.string.type)) },
                                shape = RoundedCornerShape(25.dp),
                                modifier = Modifier
                                    .menuAnchor()
                                    .width(135.dp),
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
                                types.forEach { type ->
                                    DropdownMenuItem(
                                        text = { Text(text = type) },
                                        onClick = {
                                            config.setShareType(type)
                                            expanded = false
                                        },
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    // 分享值
                    val shareValue = config.shareValue.collectAsState()
                    var value by remember { mutableStateOf(false) }
                    Box {
                        OutlinedTextField(
                            value = shareValue.value,
                            onValueChange = { config.setShareValue(it) },
                            label = { Text(valueLabel) },
                            shape = RoundedCornerShape(25.dp),
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                if (variables.isNotEmpty()) {
                                    Text(stringResource(R.string.open_fast_output_variable))
                                }
                            },
                            leadingIcon = {
                                if (variables.isNotEmpty()) {
                                    IconButton(onClick = { value = true }) {
                                        Icon(
                                            painterResource(R.drawable.ic_baseline_design_services),
                                            contentDescription = null
                                        )
                                    }
                                }
                            },
                            trailingIcon = {
                                if (shareValue.value.text.isNotEmpty()) {
                                    IconButton(onClick = {
                                        config.setShareValue(
                                            shareValue.value.copy("")
                                        )
                                    }) {
                                        Icon(Icons.Default.Clear, contentDescription = null)
                                    }
                                }
                            },
                        )
                        DropdownMenu(
                            expanded = value,
                            onDismissRequest = {
                                value = false
                            },
                            Modifier.clip(RoundedCornerShape(25.dp))
                        ) {
                            variables.keys.forEach { variableName ->
                                DropdownMenuItem(
                                    text = { Text(text = variableName) },
                                    onClick = {
                                        val newContent = shareValue.value.text.replaceRange(
                                            shareValue.value.selection.end,
                                            shareValue.value.selection.end,
                                            variables[variableName]!!
                                        )
                                        config.setShareValue(
                                            shareValue.value.copy(
                                                newContent,
                                                selection = TextRange(newContent.length)
                                            )
                                        )
                                        value = false
                                    },
                                )
                            }
                        }
                    }
                }

                Row(
                    Modifier
                        .padding(top = 16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Row {
                        IconButton(onClick = moveUpConfig ?: {}, enabled = moveUpConfig != null) {
                            Icon(Icons.Default.VerticalAlignTop, contentDescription = null)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = moveDownConfig ?: {},
                            enabled = moveDownConfig != null
                        ) {
                            Icon(Icons.Default.VerticalAlignBottom, contentDescription = null)
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Row {
                        Button(onClick = removeConfig) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = null)
                            Text(stringResource(R.string.delete))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = addConfig) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text(stringResource(R.string.add))
                        }
                    }
                }
            }
        }
    }
}
