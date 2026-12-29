package top.webb_l.notificationfilter.offline.ui.activity.local.rules

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.model.rules.RuleConfig
import top.webb_l.notificationfilter.offline.model.rules.RuleModel
import top.webb_l.notificationfilter.offline.model.rules.RuleSortModel
import top.webb_l.notificationfilter.offline.ui.fragment.RulesFragment
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.ui.theme.Typography
import java.util.*

class RuleSortActivity : ComponentActivity() {
    @SuppressLint("CoroutineCreationDuringComposition")
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, true)
        super.onCreate(savedInstanceState)
        val packageId = intent.getIntExtra("packageId", 0)
        if (packageId == 0) finish()

        setContent {
            val snackbarHostState = remember { SnackbarHostState() }

            val rules = remember {
                mutableStateListOf<RuleModel>()
            }

            val scope = rememberCoroutineScope()
            scope.launch {
                val rUids = mutableSetOf<String>()
                rUids.addAll(ruleDataBaseDao.ruleWithPackageDao.queryRuIdsByPackageIdUse(packageId))
                for (ruleWithPackageModel in ruleDataBaseDao.ruleWithPackageDao.queryRuIdsByPackageIdNotUse()) {
                    if (packageId != ruleWithPackageModel.packageId) {
                        rUids.add(ruleWithPackageModel.rUid)
                    }
                }
                rUids.addAll(ruleDataBaseDao.ruleWithPackageDao.queryRuIdsByAllPackageIdUse())


                val tempRules = mutableMapOf<Int, List<RuleModel>>()
                tempRules[Int.MAX_VALUE] = listOf()
                for (rule in ruleDataBaseDao.ruleDao.queryRulesByRuIdsUse(rUids.toList())) {
                    val configJsonString =
                        ruleDataBaseDao.ruleOtherConfigDao.queryConfigByRuId(rule.rUid)
                    if (configJsonString.isEmpty()) {
                        tempRules[Int.MAX_VALUE] = mutableListOf<RuleModel>().apply {
                            addAll(tempRules[Int.MAX_VALUE] ?: listOf())
                            add(rule)
                        }
                        continue
                    }
                    val config = Gson().fromJson(configJsonString, RuleConfig::class.java)
                    val sort = config.sort.filter { it.packageId == packageId }
                    if (sort.isNotEmpty()) {
                        val key = sort[0].sort
                        if (!tempRules.containsKey(key)) {
                            tempRules[key] = listOf()
                        }
                        tempRules[key] = mutableListOf<RuleModel>().apply {
                            addAll(tempRules[key] ?: listOf())
                            add(rule)
                        }
                    } else {
                        tempRules[Int.MAX_VALUE] = mutableListOf<RuleModel>().apply {
                            addAll(tempRules[Int.MAX_VALUE] ?: listOf())
                            add(rule)
                        }
                    }
                }

                for (key in tempRules.keys.sorted()) {
                    rules.addAll((tempRules[key] ?: listOf()))
                }
            }

            val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
            NotificationFilterTheme {
                scope.launch {
                    snackbarHostState.showSnackbar(getString(R.string.sort_tips))
                }
                Scaffold(
                    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            title = { Text(text = stringResource(id = R.string.rule_sort)) },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                                }
                            },
                            actions = {
                                IconButton(onClick = {
                                    saveRuleSort(rules, packageId, scope)
                                    RulesFragment.updateListState.value = (1..999).random()
                                }) {
                                    Icon(Icons.Default.Save, contentDescription = null)
                                }
                            }
                        )
                    }
                ) {
                    LazyColumn(Modifier.padding(it)) {
                        rules.forEachIndexed { index, ruleModel ->
                            item(key = ruleModel.id) {
                                RuleSortItem(
                                    index,
                                    ruleModel,
                                    moveUpRule = if (index == 0) null else fun() {
                                        val tempList = rules.toMutableList()
                                        Collections.swap(tempList, index, index - 1)
                                        rules.clear()
                                        rules.addAll(tempList)
                                    },
                                    moveDownRule = if (index == rules.size - 1) null else fun() {
                                        val tempList = rules.toMutableList()
                                        Collections.swap(tempList, index, index + 1)
                                        rules.clear()
                                        rules.addAll(tempList)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun saveRuleSort(
        rules: SnapshotStateList<RuleModel>,
        packageId: Int,
        scope: CoroutineScope
    ) {
        rules.forEachIndexed { index, rule ->
            scope.launch {
                val configJsonString =
                    ruleDataBaseDao.ruleOtherConfigDao.queryConfigByRuId(rule.rUid)
                val config = if (configJsonString.isNotEmpty()) Gson().fromJson(
                    configJsonString,
                    RuleConfig::class.java
                ) else RuleConfig()

                val tempConfigs = mutableMapOf<Int, Int>()
                for (ruleSortModel in config.sort) {
                    tempConfigs[ruleSortModel.packageId] = ruleSortModel.sort
                }
                tempConfigs[packageId] = index

                val ruleSortModels = mutableSetOf<RuleSortModel>()
                for (tempConfig in tempConfigs) {
                    ruleSortModels.add(RuleSortModel(tempConfig.key, tempConfig.value))
                }
                ruleSortModels.add(RuleSortModel(packageId, index))
                config.sort = ruleSortModels.toList()
                ruleDataBaseDao.ruleOtherConfigDao.updateConfigByRUid(
                    rule.rUid,
                    Gson().toJson(config)
                )
            }
        }

        Toast.makeText(this, getString(R.string.save_success), Toast.LENGTH_SHORT).show()
    }

    @Composable
    private fun RuleSortItem(
        index: Int,
        ruleModel: RuleModel,
        moveUpRule: (() -> Unit)? = null,
        moveDownRule: (() -> Unit)? = null,
    ) {
        var ruleUseStatus by remember {
            mutableStateOf(ruleModel.isUse)
        }
        val scope = rememberCoroutineScope()
        Box(Modifier.padding(8.dp)) {
            Card(shape = RoundedCornerShape(25.dp)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        ruleModel.isUse = !ruleModel.isUse
                        ruleUseStatus = ruleModel.isUse
                        scope.launch {
                            ruleDataBaseDao.ruleDao.updateUseState(ruleModel.rUid, ruleModel.isUse)
                            cancel()
                        }
                    }) {
                        Icon(
                            if (ruleUseStatus) Icons.Default.Check else Icons.Default.Clear,
                            contentDescription = null
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Row(Modifier.weight(1f)) {
                        Text(
                            text = (index + 1).toString(),
                            style = Typography.titleMedium
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = ruleModel.ruleName,
                            style = Typography.titleMedium
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Row {
                        IconButton(onClick = moveUpRule ?: {}, enabled = moveUpRule != null) {
                            Icon(Icons.Default.VerticalAlignTop, contentDescription = null)
                        }
                        IconButton(
                            onClick = moveDownRule ?: {},
                            enabled = moveDownRule != null
                        ) {
                            Icon(Icons.Default.VerticalAlignBottom, contentDescription = null)
                        }
                    }
                }
            }
        }
    }
}