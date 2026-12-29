package top.webb_l.notificationfilter.offline.ui.activity.local.rules

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DesignServices
import androidx.compose.material.icons.filled.ExpandCircleDown
import androidx.compose.material.icons.filled.MiscellaneousServices
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import top.webb_l.notificationfilter.offline.ui.component.LocalImage
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleEventData
import top.webb_l.notificationfilter.offline.data.RuleRangeData
import top.webb_l.notificationfilter.offline.extensions.truncate
import top.webb_l.notificationfilter.offline.model.packages.PackageGroupModel
import top.webb_l.notificationfilter.offline.model.packages.PackageModel
import top.webb_l.notificationfilter.offline.regexTemplateDataStore
import top.webb_l.notificationfilter.offline.repository.local.NotificationRepository
import top.webb_l.notificationfilter.offline.repository.local.PackageRepository
import top.webb_l.notificationfilter.offline.service.FilterNotificationListenerService
import top.webb_l.notificationfilter.offline.ui.activity.local.packages.PackageGroupEditActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.packages.PackageInfoActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.action.RuleActionSettingsPage
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.action.RuleAppActionPage
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.action.RuleBarrageActionPage
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.action.RuleBroadcastActionPage
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.action.RuleClickNotificationActionPage
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.action.RuleClickNotificationButtonActionPage
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.action.RuleCopyNotificationActionPage
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.action.RuleEasyShareActionPage
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.action.RuleOpenPageActionPage
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.action.RuleOpenWidgetActionPage
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.action.RulePopupActionPage
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.action.RuleRemoveActionPage
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.action.RuleReplaceNotificationActionPage
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.action.RuleRingtoneActionPage
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.action.RuleSaveActionPage
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.action.RuleShareActionPage
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.action.RuleShortcutActionPage
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.action.RuleToastActionPage
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.action.RuleVibrationActionPage
import top.webb_l.notificationfilter.offline.ui.component.CounterOutlinedTextField
import top.webb_l.notificationfilter.offline.ui.component.SelectPackageGroupDialog
import top.webb_l.notificationfilter.offline.ui.component.SelectPackagesDialog
import top.webb_l.notificationfilter.offline.ui.component.TextFieldRuleForm
import top.webb_l.notificationfilter.offline.ui.fragment.RulesFragment
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.ui.theme.Typography
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import top.webb_l.notificationfilter.offline.utils.GenerateMatchRuleUtils
import top.webb_l.notificationfilter.offline.utils.rule.output.OutputMatchNotification
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleActionSettingViewModel
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleEditInfoViewModel
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleEditMatchViewModel
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleEditVariableViewModel
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleEditViewModel

class RuleEditActivity : ComponentActivity() {
    private lateinit var mOnBackPressedDispatcher: OnBackPressedDispatcher

    override fun onCreate(savedInstanceState: Bundle?) {
        mOnBackPressedDispatcher = onBackPressedDispatcher
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)

        val ruleEditViewModel = RuleEditViewModel(this)
        ruleEditViewModel.oldViewModel = ruleEditViewModel.toString()

        val manageType = intent.getIntExtra("type", 0)
        ruleEditViewModel.type = manageType
        val packageId = intent.getIntExtra("packageId", 0)
        ruleEditViewModel.info.packageIds.value =
            (intent.getIntArrayExtra("packageIds") ?: intArrayOf()).toSet().toList()
        ruleEditViewModel.pageTitle.value = getString(R.string.create)
        lifecycleScope.launch {
            if (packageId > 0) ruleEditViewModel.info.packageIds.value =
                mutableListOf<Int>().apply {
                    addAll(ruleEditViewModel.info.packageIds.value)
                    add(packageId)
                }

            val packageModel = PackageRepository.findIdByPackage(packageId)
            when (manageType) {
                0 -> {
                    ruleEditViewModel.info.updateDescription(getString(R.string.none))
                    ruleEditViewModel.variable.updateTitle(getString(R.string.title_variable_default))
                    ruleEditViewModel.variable.updateSubTitle(getString(R.string.subtitle_variable_default))
                    ruleEditViewModel.variable.updateContent(getString(R.string.content_variable_default))

                    with(ruleEditViewModel) {
                        info.updateName(if (packageId > 0) packageModel.name else "")
                        intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.let {
                            match.updateNotification(it.toString())
                        }
                    }
                }

                1 -> {
                    ruleEditViewModel.info.updateDescription(getString(R.string.none))
                    ruleEditViewModel.variable.updateTitle(getString(R.string.title_variable_default))
                    ruleEditViewModel.variable.updateSubTitle(getString(R.string.subtitle_variable_default))
                    ruleEditViewModel.variable.updateContent(getString(R.string.content_variable_default))

                    val notificationModel = NotificationRepository.findIdByNotification(
                        intent.getLongExtra(
                            "notificationId",
                            0
                        )
                    )
                    if (notificationModel.channelId.isNotEmpty()) {
                        ruleEditViewModel.match.updateChannel(notificationModel.channelId)
                        ruleEditViewModel.match.updateChannelExpanded(true)
                    }

                    val range = mutableSetOf<Short>()
                    val notificationRule = mutableListOf<String>()
                    if (notificationModel.title.isNotEmpty()) {
                        range.add(RuleRangeData.TITLE)
                        notificationRule.add(notificationModel.title)
                    }
                    if (notificationModel.subtitle.isNotEmpty()) {
                        range.add(RuleRangeData.SUB_TITLE)
                        notificationRule.add(notificationModel.subtitle)
                    }
                    if (notificationModel.content.isNotEmpty()) {
                        range.add(RuleRangeData.CONTENT)
                        notificationRule.add(notificationModel.content)
                    }
                    val buttons = notificationModel.toNotificationButtonModel()
                    if (buttons.isNotEmpty()) {
                        var buttonString = ""
                        buttons.forEachIndexed { index, notificationButtonModel ->
                            buttonString += notificationButtonModel.title
                            if (index != buttons.size - 1) {
                                buttonString += "|"
                            }
                        }
                        notificationRule.add(buttonString)
                    }
                    ruleEditViewModel.match.updateTitle(notificationModel.title)
                    ruleEditViewModel.match.updateSubTitle(notificationModel.subtitle)
                    ruleEditViewModel.match.updateContent(notificationModel.content)
                    ruleEditViewModel.match.updateNotification(
                        notificationRule.toString()
                            .substring(1, notificationRule.toString().length - 1)
                            .replace(", ", "|")
                    )

                    val buttonGroup = mutableListOf<String>().apply {
                        for (button in notificationModel.toNotificationButtonModel()) {
                            add(button.title)
                        }
                    }
                    if (buttonGroup.toString() != "[]") {
                        ruleEditViewModel.match.updateButton(
                            buttonGroup.toString()
                                .substring(1, buttonGroup.toString().length - 1)
                                .replace(",", "|").replace("| ", "|")
                        )
                        range.add(RuleRangeData.BUTTON)
                    }
                    ruleEditViewModel.match.customRange.addAll(range)
                }

                2 -> {
                    ruleEditViewModel.pageTitle.value = getString(R.string.update_rule)

                    val rule = ruleDataBaseDao.ruleDao.queryRuleByRUid(
                        intent.getStringExtra(
                            "rUid",
                        ) ?: ""
                    )
                    if (rule.price != 0.toShort() && rule.uuid != MyApplication.uuid) {
                        cancel()
                        finish()
                    }

                    val ruleWithPackages =
                        ruleDataBaseDao.ruleWithPackageDao.queryRUidPackageGroupIdNullByList(rule.rUid)
                    ruleEditViewModel.info.packageIds.value =
                        ruleWithPackages.map { it.packageId }
                            .toSet().toList()
                    ruleEditViewModel.info.updatePackageType(if (ruleWithPackages.isEmpty()) 0 else ruleWithPackages.first().type)

                    val ruleWithPackageGroups =
                        ruleDataBaseDao.ruleWithPackageDao.queryPackageGroupIdsByRUId(rule.rUid)
                    ruleEditViewModel.info.packageGroupIds.value =
                        ruleWithPackageGroups.map { it.packageGroupId }
                            .toSet().toList()
                    ruleEditViewModel.info.updatePackageType(if (ruleWithPackageGroups.isEmpty()) 0 else ruleWithPackageGroups.first().type)


                    ruleEditViewModel.bind(rule.toRuleInfoData())
                    parseMatchValue(ruleEditViewModel)
                }

                3 -> {
                    ruleEditViewModel.info.updateDescription(getString(R.string.none))
                    ruleEditViewModel.variable.updateTitle(getString(R.string.title_variable_default))
                    ruleEditViewModel.variable.updateSubTitle(getString(R.string.subtitle_variable_default))
                    ruleEditViewModel.variable.updateContent(getString(R.string.content_variable_default))

                    ruleEditViewModel.match.updateChannel(
                        intent.getStringExtra("ruleChannel") ?: ""
                    )
                    ruleEditViewModel.match.updateChannelType(
                        intent.getIntExtra(
                            "ruleChannelType",
                            0
                        )
                    )
                    ruleEditViewModel.match.updateType(intent.getIntExtra("ruleMatchType", 0))
                    ruleEditViewModel.match.customRange.addAll(
                        (intent.getIntArrayExtra("range") ?: intArrayOf()).map { it.toShort() }
                            .toHashSet())
                    ruleEditViewModel.match.updateNotificationType(
                        intent.getIntExtra(
                            "ruleNotificationType",
                            0
                        )
                    )
                    ruleEditViewModel.match.updateNotification(
                        intent.getStringExtra("ruleNotification") ?: ""
                    )
                    ruleEditViewModel.match.updateTitleType(intent.getIntExtra("ruleTitleType", 0))
                    ruleEditViewModel.match.updateTitle(intent.getStringExtra("ruleTitle") ?: "")
                    ruleEditViewModel.match.updateSubTitleType(
                        intent.getIntExtra(
                            "ruleSubTitleType",
                            0
                        )
                    )
                    ruleEditViewModel.match.updateSubTitle(
                        intent.getStringExtra("ruleSubTitle") ?: ""
                    )
                    ruleEditViewModel.match.updateContentType(
                        intent.getIntExtra(
                            "ruleContentType",
                            0
                        )
                    )
                    ruleEditViewModel.match.updateContent(
                        intent.getStringExtra("ruleContent") ?: ""
                    )
                    ruleEditViewModel.match.updateButtonType(
                        intent.getIntExtra(
                            "ruleButtonType",
                            0
                        )
                    )
                    ruleEditViewModel.match.updateButton(intent.getStringExtra("ruleButton") ?: "")
                    parseMatchValue(ruleEditViewModel)
                }
            }
        }


        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val navController = rememberNavController()

            val regexTemplates = mutableMapOf<String, String>()
            LaunchedEffect(regexTemplates) {
                context.regexTemplateDataStore.data.first {
                    val tempMap = it.asMap()
                    tempMap.forEach { (t, u) ->
                        regexTemplates[u.toString()] = t.name
                    }
                    true
                }
            }

            val variableMenuItems = mutableMapOf<String, String>()
            BuildVariables(ruleEditViewModel, variableMenuItems)
            NavHost(navController = navController, startDestination = "index") {
                composable("index") {
                    RuleEditHomePage(ruleEditViewModel, scope, regexTemplates, navController) {
                        if (ruleEditViewModel.isShowPageClose) {
                            showPageClosingDialog()
                        } else {
                            finish()
                        }
                    }
                    BuildVariables(ruleEditViewModel, variableMenuItems)
                }
                composable("remove") { _ ->
                    navController.currentBackStackEntry?.savedStateHandle?.get<String>("config")
                        .let {
                            if (!it.isNullOrEmpty()) {
                                ruleEditViewModel.action.remove = it
                            }
                        }
                    RuleRemoveActionPage(ruleEditViewModel.action.remove) { json ->
                        navController.previousBackStackEntry?.savedStateHandle?.let {
                            it["config"] = json
                        }
                        navController.popBackStack()
                    }
                }
                composable("share") { _ ->
                    navController.currentBackStackEntry?.savedStateHandle?.get<String>("config")
                        .let {
                            if (!it.isNullOrEmpty()) {
                                ruleEditViewModel.action.share = it
                            }
                        }
                    RuleShareActionPage(ruleEditViewModel.action.share, variableMenuItems) { json ->
                        navController.previousBackStackEntry?.savedStateHandle?.let {
                            it["config"] = json
                        }
                        navController.popBackStack()
                    }
                }
                composable("click") { _ ->
                    navController.currentBackStackEntry?.savedStateHandle?.get<String>("config")
                        .let {
                            if (!it.isNullOrEmpty()) {
                                ruleEditViewModel.action.click = it
                            }
                        }
                    RuleClickNotificationActionPage(
                        ruleEditViewModel.action.click,
                        variableMenuItems
                    ) { json ->
                        navController.previousBackStackEntry?.savedStateHandle?.let {
                            it["config"] = json
                        }
                        navController.popBackStack()
                    }
                }
                composable("fixed") { _ ->
                    navController.currentBackStackEntry?.savedStateHandle?.get<String>("config")
                        .let {
                            if (!it.isNullOrEmpty()) {
                                ruleEditViewModel.action.fixed = it
                            }
                        }
                    RuleReplaceNotificationActionPage(
                        ruleEditViewModel.action.fixed,
                        type = "fixed",
                        variables = variableMenuItems,
                    ) { json ->
                        navController.previousBackStackEntry?.savedStateHandle?.let {
                            it["config"] = json
                        }
                        navController.popBackStack()
                    }
                }
                composable("tip") { _ ->
                    navController.currentBackStackEntry?.savedStateHandle?.get<String>("config")
                        .let {
                            if (!it.isNullOrEmpty()) {
                                ruleEditViewModel.action.tip = it
                            }
                        }
                    RuleReplaceNotificationActionPage(
                        ruleEditViewModel.action.tip,
                        type = "tip",
                        variables = variableMenuItems
                    ) { json ->
                        navController.previousBackStackEntry?.savedStateHandle?.let {
                            it["config"] = json
                        }
                        navController.popBackStack()
                    }
                }
                composable("copy") { _ ->
                    navController.currentBackStackEntry?.savedStateHandle?.get<String>("config")
                        .let {
                            if (!it.isNullOrEmpty()) {
                                ruleEditViewModel.action.copy = it
                            }
                        }
                    RuleCopyNotificationActionPage(
                        ruleEditViewModel.action.copy,
                        variableMenuItems
                    ) { json ->
                        navController.previousBackStackEntry?.savedStateHandle?.let {
                            it["config"] = json
                        }
                        navController.popBackStack()
                    }
                }
                composable("click_button") { _ ->
                    navController.currentBackStackEntry?.savedStateHandle?.get<String>("config")
                        .let {
                            if (!it.isNullOrEmpty()) {
                                ruleEditViewModel.action.button = it
                            }
                        }
                    RuleClickNotificationButtonActionPage(
                        ruleEditViewModel.action.button,
                        variableMenuItems
                    ) { json ->
                        navController.previousBackStackEntry?.savedStateHandle?.let {
                            it["config"] = json
                        }
                        navController.popBackStack()
                    }
                }
                composable("page") { _ ->
                    navController.currentBackStackEntry?.savedStateHandle?.get<String>("config")
                        .let {
                            if (!it.isNullOrEmpty()) {
                                ruleEditViewModel.action.page = it
                            }
                        }
                    RuleOpenPageActionPage(
                        ruleEditViewModel.action.page,
                        variable = ruleEditViewModel.variable.toString()
                    ) { json ->
                        navController.previousBackStackEntry?.savedStateHandle?.let {
                            it["config"] = json
                        }
                        navController.popBackStack()
                    }
                }
                composable("broadcast") { _ ->
                    navController.currentBackStackEntry?.savedStateHandle?.get<String>("config")
                        .let {
                            if (!it.isNullOrEmpty()) {
                                ruleEditViewModel.action.broadcast = it
                            }
                        }
                    RuleBroadcastActionPage(
                        ruleEditViewModel.action.broadcast,
                        variableMenuItems
                    ) { json ->
                        navController.previousBackStackEntry?.savedStateHandle?.let {
                            it["config"] = json
                        }
                        navController.popBackStack()
                    }
                }
                composable("barrage") { _ ->
                    navController.currentBackStackEntry?.savedStateHandle?.get<String>("config")
                        .let {
                            if (!it.isNullOrEmpty()) {
                                ruleEditViewModel.action.barrage = it
                            }
                        }
                    RuleBarrageActionPage(
                        ruleEditViewModel.action.barrage,
                        variableMenuItems
                    ) { json ->
                        navController.previousBackStackEntry?.savedStateHandle?.let {
                            it["config"] = json
                        }
                        navController.popBackStack()
                    }
                }
                composable("ringtone") { _ ->
                    navController.currentBackStackEntry?.savedStateHandle?.get<String>("config")
                        .let {
                            if (!it.isNullOrEmpty()) {
                                ruleEditViewModel.action.ringtone = it
                            }
                        }
                    RuleRingtoneActionPage(ruleEditViewModel.action.ringtone) { json ->
                        navController.previousBackStackEntry?.savedStateHandle?.let {
                            it["config"] = json
                        }
                        navController.popBackStack()
                    }
                }
                composable("vibration") { _ ->
                    navController.currentBackStackEntry?.savedStateHandle?.get<String>("config")
                        .let {
                            if (!it.isNullOrEmpty()) {
                                ruleEditViewModel.action.vibration = it
                            }
                        }
                    RuleVibrationActionPage(ruleEditViewModel.action.vibration) { json ->
                        navController.previousBackStackEntry?.savedStateHandle?.let {
                            it["config"] = json
                        }
                        navController.popBackStack()
                    }
                }
                composable("app") { _ ->
                    navController.currentBackStackEntry?.savedStateHandle?.get<String>("config")
                        .let {
                            if (!it.isNullOrEmpty()) {
                                ruleEditViewModel.action.app = it
                            }
                        }
                    RuleAppActionPage(
                        ruleEditViewModel.action.app,
                        variable = ruleEditViewModel.variable.toString(),
                        variableMenuItems
                    ) { json ->
                        navController.previousBackStackEntry?.savedStateHandle?.let {
                            it["config"] = json
                        }
                        navController.popBackStack()
                    }
                }
                composable("popup") { _ ->
                    navController.currentBackStackEntry?.savedStateHandle?.get<String>("config")
                        .let {
                            if (!it.isNullOrEmpty()) {
                                ruleEditViewModel.action.popup = it
                            }
                        }
                    RulePopupActionPage(ruleEditViewModel.action.popup) { json ->
                        navController.previousBackStackEntry?.savedStateHandle?.let {
                            it["config"] = json
                        }
                        navController.popBackStack()
                    }
                }
                composable("easy") { _ ->
                    navController.currentBackStackEntry?.savedStateHandle?.get<String>("config")
                        .let {
                            if (!it.isNullOrEmpty()) {
                                ruleEditViewModel.action.easy = it
                            }
                        }
                    RuleEasyShareActionPage(
                        ruleEditViewModel.action.easy,
                        variable = ruleEditViewModel.variable.toString(),
                        variableMenuItems
                    ) { json ->
                        navController.previousBackStackEntry?.savedStateHandle?.let {
                            it["config"] = json
                        }
                        navController.popBackStack()
                    }
                }
                composable("shortcut") { _ ->
                    navController.currentBackStackEntry?.savedStateHandle?.get<String>("config")
                        .let {
                            if (!it.isNullOrEmpty()) {
                                ruleEditViewModel.action.shortcut = it
                            }
                        }
                    RuleShortcutActionPage(
                        ruleEditViewModel.action.shortcut,
                        ruleEditViewModel.variable.toString()
                    ) { json ->
                        navController.previousBackStackEntry?.savedStateHandle?.let {
                            it["config"] = json
                        }
                        navController.popBackStack()
                    }
                }
                composable("save") { _ ->
                    navController.currentBackStackEntry?.savedStateHandle?.get<String>("config")
                        .let {
                            if (!it.isNullOrEmpty()) {
                                ruleEditViewModel.action.save = it
                            }
                        }
                    RuleSaveActionPage(
                        ruleEditViewModel.action.save,
                        ruleEditViewModel.variable.toString()
                    ) { json ->
                        navController.previousBackStackEntry?.savedStateHandle?.let {
                            it["config"] = json
                        }
                        navController.popBackStack()
                    }
                }
                composable("toast") { _ ->
                    navController.currentBackStackEntry?.savedStateHandle?.get<String>("config")
                        .let {
                            if (!it.isNullOrEmpty()) {
                                ruleEditViewModel.action.toast = it
                            }
                        }
                    RuleToastActionPage(
                        ruleEditViewModel.action.toast,
                        variables = variableMenuItems
                    ) { json ->
                        navController.previousBackStackEntry?.savedStateHandle?.let {
                            it["config"] = json
                        }
                        navController.popBackStack()
                    }
                }
                composable("widget") { _ ->
                    navController.currentBackStackEntry?.savedStateHandle?.get<String>("config")
                        .let {
                            if (!it.isNullOrEmpty()) {
                                ruleEditViewModel.action.openWidget = it
                            }
                        }
                    RuleOpenWidgetActionPage(
                        ruleEditViewModel.action.openWidget,
                    ) { json ->
                        navController.previousBackStackEntry?.savedStateHandle?.let {
                            it["config"] = json
                        }
                        navController.popBackStack()
                    }
                }
                composable("action_settings/{index}", arguments = listOf(
                    navArgument("index") {
                        type = NavType.IntType  //类型
                    }
                )) {
                    val index = it.arguments?.getInt("index", 0)!!
                    RuleActionSettingsPage(viewModel = ruleEditViewModel.actionSettings[index]) {
                        ruleEditViewModel.actionSettings[index] = it
                        navController.popBackStack()
                    }
                }
            }
        }

        mOnBackPressedDispatcher.addCallback {
            if (ruleEditViewModel.isShowPageClose) {
                showPageClosingDialog()
            } else {
                finish()
            }
        }
    }

    // 显示关闭页面弹框架。
    private fun showPageClosingDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.warning)
            .setMessage(R.string.close_rule_manage_tip)
            .setPositiveButton(android.R.string.ok) { _, _ -> finish() }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun parseMatchValue(ruleEditViewModel: RuleEditViewModel) {
        // 通知规则
        val channelType = ruleEditViewModel.match.channelType.value
        val channel = ruleEditViewModel.match.channel.value
        if (channel.isNotEmpty()) {
            val showUserChannelRule = GenerateMatchRuleUtils.toRule(channelType, channel)
            ruleEditViewModel.match.updateChannel(showUserChannelRule[0])
            if (showUserChannelRule.size > 1) {
                ruleEditViewModel.match.updateChannelNot(showUserChannelRule[1])
            }
        }
        // 通知规则
        val ruleNotificationType = ruleEditViewModel.match.notificationType.value
        val ruleNotification = ruleEditViewModel.match.notification.value
        val showUserNotificationRule = GenerateMatchRuleUtils.toRule(
            ruleNotificationType,
            ruleNotification
        )
        ruleEditViewModel.match.updateNotification(showUserNotificationRule[0])
        if (showUserNotificationRule.size > 1) {
            ruleEditViewModel.match.updateNotificationNot(showUserNotificationRule[1])
        }

        // 标题
        val ruleTitleType = ruleEditViewModel.match.titleType.value
        val ruleTitle = ruleEditViewModel.match.title.value
        val showUserTitleRule = GenerateMatchRuleUtils.toRule(
            ruleTitleType,
            ruleTitle
        )
        ruleEditViewModel.match.updateTitle(showUserTitleRule[0])
        if (showUserTitleRule.size > 1) {
            ruleEditViewModel.match.updateTitleNot(showUserTitleRule[1])
        }
        // 副标题
        val ruleSubTitleType = ruleEditViewModel.match.subtitleType.value
        val ruleSubTitle = ruleEditViewModel.match.subtitle.value
        val showUserSubTitleRule = GenerateMatchRuleUtils.toRule(
            ruleSubTitleType,
            ruleSubTitle
        )
        ruleEditViewModel.match.updateSubTitle(showUserSubTitleRule[0])
        if (showUserSubTitleRule.size > 1) {
            ruleEditViewModel.match.updateSubTitleNot(showUserSubTitleRule[1])
        }
        // 内容
        val ruleContentType = ruleEditViewModel.match.contentType.value
        val ruleContent = ruleEditViewModel.match.content.value
        val showUserContentRule = GenerateMatchRuleUtils.toRule(
            ruleContentType,
            ruleContent
        )
        ruleEditViewModel.match.updateContent(showUserContentRule[0])
        if (showUserContentRule.size > 1) {
            ruleEditViewModel.match.updateContentNot(showUserContentRule[1])
        }
        //  按钮
        val ruleButtonType = ruleEditViewModel.match.buttonType.value
        val ruleButton = ruleEditViewModel.match.button.value
        val showUserButtonRule = GenerateMatchRuleUtils.toRule(
            ruleButtonType,
            ruleButton
        )
        ruleEditViewModel.match.updateButton(showUserButtonRule[0])
        if (showUserButtonRule.size > 1) {
            ruleEditViewModel.match.updateButtonNot(showUserButtonRule[1])
        }
    }
}


@Composable
private fun BuildVariables(
    ruleEditViewModel: RuleEditViewModel,
    variableMenuItems: MutableMap<String, String>
) {
    variableMenuItems.clear()
    var variable = ruleEditViewModel.variable.toString()
    val globalVariable = MyApplication.sharedPreferenceUtils.shared.getString(
        "global_variable_text",
        stringResource(R.string.global_variable_default_text)
    ) ?: stringResource(R.string.global_variable_default_text)
    variable += "\n" + globalVariable
    variableMenuItems.putAll(OutputMatchNotification.descriptionVariableNames(variable))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RuleEditHomePage(
    ruleEditViewModel: RuleEditViewModel,
    scope: CoroutineScope,
    regexTemplates: MutableMap<String, String>,
    navController: NavHostController,
    onBack: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val scrollState = rememberScrollState()
    var filterOld by remember {
        mutableStateOf(true)
    }
    val context = LocalContext.current

    NotificationFilterTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    scrollBehavior = scrollBehavior,
                    title = { Text(ruleEditViewModel.pageTitle.value) },
                    navigationIcon = {
                        IconButton(onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                        }
                    },
                )
            },
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                BottomAppBar(
                    actions = {
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(checked = filterOld, onCheckedChange = {
                            filterOld = !filterOld
                            scope.launch {
                                val stringId = if (filterOld)
                                    R.string.tips_notify_before_filtering_on
                                else
                                    R.string.tips_notify_before_filtering_off
                                snackbarHostState.showSnackbar(context.getString(stringId))
                            }
                        })
                    },
                    floatingActionButton = {
                        ExtendedFloatingActionButton(
                            onClick = {
                                scope.launch {
                                    snackbarHostState.showSnackbar(ruleEditViewModel.saveRule())
                                }
                                ruleEditViewModel.isShowPageClose = false
                                if (filterOld)
                                    FilterNotificationListenerService.filterOldNotification()

                                RulesFragment.updateListState.value = (1..999).random()
                            },
                            containerColor = BottomAppBarDefaults.bottomAppBarFabColor,
                            elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation(),
                            icon = { Icon(Icons.Filled.Save, "Localized description") },
                            text = { Text(stringResource(R.string.save)) }
                        )
                    }
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(it)
                    .verticalScroll(scrollState)
            ) {
                RuleApps(ruleEditViewModel.info, scope)
                Spacer(Modifier.height(16.dp))
                RuleInfo(ruleEditViewModel.info)
                Spacer(Modifier.height(16.dp))
                RuleMatchChannel(ruleEditViewModel.match, regexTemplates)
                Spacer(Modifier.height(16.dp))
                RuleMatchType(ruleEditViewModel.match, regexTemplates)
                Spacer(Modifier.height(16.dp))
                RuleActions(
                    ruleEditViewModel.actions,
                    ruleEditViewModel.actionSettings,
                    navController
                )
                Spacer(Modifier.height(16.dp))
                RuleOutputVariable(ruleEditViewModel.variable, regexTemplates)
                Spacer(Modifier.height(16.dp))
                RuleActionSettings(ruleEditViewModel.actionSettings, navController)
                Spacer(Modifier.height(16.dp))
                RuleSettings(ruleEditViewModel.ruleSettings)
                Spacer(Modifier.height(16.dp))
            }

//        LazyColumn(
//            Modifier
//                .padding(horizontal = 16.dp)
//                .padding(it)
//        ) {
//            item {
//                RuleApps(ruleEditViewModel.info, scope)
//            }
//            item {
//                Spacer(Modifier.height(16.dp))
//                RuleInfo(ruleEditViewModel.info)
//            }
//            item {
//                Spacer(Modifier.height(16.dp))
//                RuleMatchChannel(ruleEditViewModel.match, regexTemplates)
//            }
//            item {
//                Spacer(Modifier.height(16.dp))
//                RuleMatchType(ruleEditViewModel.match, regexTemplates)
//            }
////            item {
////                Spacer(Modifier.height(16.dp))
////                RuleMatchNotification()
////            }
////            item {
////                Spacer(Modifier.height(16.dp))
////                RuleTestNotification()
////            }
//            item {
//                Spacer(Modifier.height(16.dp))
//                RuleActions(ruleEditViewModel.actions, navController)
//            }
//            item {
//                Spacer(Modifier.height(16.dp))
//                RuleOutputVariable(ruleEditViewModel.variable, regexTemplates)
//            }
//            item {
//                Spacer(Modifier.height(16.dp))
//                RuleActionSettings(ruleEditViewModel.actions)
//            }
//            item {
//                Spacer(Modifier.height(16.dp))
//                RuleSettings(ruleEditViewModel.ruleSettings)
//                Spacer(Modifier.height(16.dp))
//            }
//        }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RuleOtherSetting(setting: RuleActionSettingViewModel) {
    Column {
        val delayExec by setting.delayExec.collectAsState()
        Text(
            "${stringResource(R.string.delay_exec)}(${delayExec.toInt()}s):",
            style = Typography.bodyMedium
        )
        Slider(
            modifier = Modifier.semantics { contentDescription = "Localized Description" },
            value = delayExec,
            onValueChange = { setting.updateDelayExec(it) },
            valueRange = 0f..10f,
            onValueChangeFinished = {},
            steps = 9
        )

        Spacer(Modifier.height(8.dp))
        val execCount by setting.execCount.collectAsState()
        val execFailureCount by setting.execFailureCount.collectAsState()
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
                    setting.updateExecFailureCount(it - 1)
                }
                setting.updateExecCount(it)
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
            onValueChange = { setting.updateExecFailureCount(it) },
            valueRange = 0f..execCount - 1,
            onValueChangeFinished = {},
            steps = execCount.toInt() - 2
        )
        if (setting.action > 0) {
            val failureExecNext by setting.failureExecNext.collectAsState()
            Row(
                Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = failureExecNext,
                        onValueChange = { setting.updateExecFailureExecNext(!failureExecNext) }),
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
                        0 -> setting.execDate.size == 7
                        1 -> setting.execDate.size == 5 &&
                                setting.execDate.containsAll(listOf(0, 1, 2, 3, 4))

                        2 -> setting.execDate.size == 2 &&
                                setting.execDate.containsAll(listOf(5, 6))

                        else -> false
                    },
                    onClick = {
                        when (index) {
                            0 -> {
                                setting.execDate.clear()
                                setting.execDate.addAll(listOf(0, 1, 2, 3, 4, 5, 6))
                            }

                            1 -> {
                                setting.execDate.clear()
                                setting.execDate.addAll(listOf(0, 1, 2, 3, 4))
                            }

                            2 -> {
                                setting.execDate.clear()
                                setting.execDate.addAll(listOf(5, 6))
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
                    selected = setting.execDate.contains(index),
                    onClick = {
                        with(setting.execDate) {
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

        Spacer(Modifier.height(8.dp))
        val execTimes by setting.execTimes.collectAsState()
        Text(stringResource(R.string.exec_time_period_text))
        OutlinedTextField(
            value = execTimes,
            modifier = Modifier.fillMaxWidth(),
            onValueChange = { setting.updateExecTimes(it) },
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

@Composable
fun CheckboxWithLabel(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .toggleable(value = checked, onValueChange = onCheckedChange)
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = checked, onCheckedChange = null)
            Text(
                text,
                modifier = Modifier.padding(start = 16.dp)
            )
        }
    }
}

@Composable
fun RuleSettings(ruleSettings: RuleActionSettingViewModel) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        RuleEditHead(
            leadingIcon = {
                Icon(Icons.Default.MiscellaneousServices, null, tint = colorScheme.primary)
            },
            text = stringResource(R.string.rule_settings),
            actions = {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        Icons.Default.ExpandCircleDown,
                        null, tint = colorScheme.primary,
                        modifier = Modifier.rotate(if (expanded) 180f else 0f)
                    )
                }
            })

        if (expanded)
            RuleOtherSetting(ruleSettings)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RuleActionSettings(
    actions: SnapshotStateList<RuleActionSettingViewModel>,
    navController: NavHostController
) {
    var sort by remember { mutableStateOf(false) }
    Column {
        RuleEditHead(
            leadingIcon = {
                Icon(Icons.Default.Settings, null, tint = colorScheme.primary)
            },
            text = stringResource(R.string.event_settings),
            actions = {
                IconButton(onClick = { sort = !sort }) {
                    Icon(
                        Icons.AutoMirrored.Filled.Sort,
                        null,
                        tint = colorScheme.primary,
                        modifier = Modifier.rotate(180f)
                    )
                }
            })

        FlowRow {
            actions.forEachIndexed { index, action ->
                val actionIndex = RuleEventData.eventList.indexOf(action.action)
                AssistChip(
                    label = { Text("${index + 1} - ${stringResource(RuleEventData.eventName[actionIndex])}") },
                    leadingIcon = {
                        if (sort && index > 0) {
                            Icon(Icons.Default.ChevronLeft, null,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(25.dp))
                                    .clickable {
                                        val temp = actions[index]
                                        actions[index] = actions[index - 1]
                                        actions[index - 1] = temp
                                    })
                        }
                    },
                    shape = RoundedCornerShape(25.dp),
                    modifier = Modifier.padding(horizontal = 4.dp),
                    onClick = {
                        if (action.action != RuleEventData.END_RULES)
                            navController.navigate("action_settings/$index")
                    },
                    trailingIcon = {
                        if (sort && index < actions.size - 1) {
                            Icon(Icons.Default.ChevronRight, null,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(25.dp))
                                    .clickable {
                                        val temp = actions[index]
                                        actions[index] = actions[index + 1]
                                        actions[index + 1] = temp
                                    })
                        }
                    },
                )
            }
        }
    }
}

@Composable
fun RuleOutputVariable(
    variable: RuleEditVariableViewModel,
    regexTemplates: MutableMap<String, String>
) {
    Column {
        RuleEditHead(
            leadingIcon = {
                Icon(Icons.Default.DesignServices, null, tint = colorScheme.primary)
            },
            text = stringResource(R.string.output_variable),
)

        val title by variable.title.collectAsState()
        CounterOutlinedTextField(
            value = title,
            labelText = stringResource(R.string.output_title_variable),
            helperText = stringResource(R.string.create_output_variable_description),
            maxLength = 10000,
            leadingIcon = Icons.Default.ContentPaste,
            updateValue = { variable.updateTitle(it) },
            shortcutMenu = regexTemplates
        )

        val subtitle by variable.subtitle.collectAsState()
        CounterOutlinedTextField(
            value = subtitle,
            helperText = stringResource(R.string.create_output_variable_description),
            labelText = stringResource(R.string.output_subtitle_variable),
            maxLength = 10000,
            updateValue = { variable.updateSubTitle(it) },
            leadingIcon = Icons.Default.ContentPaste,
            shortcutMenu = regexTemplates
        )

        val content by variable.content.collectAsState()
        CounterOutlinedTextField(
            value = content,
            helperText = stringResource(R.string.create_output_variable_description),
            labelText = stringResource(R.string.output_content_variable),
            maxLength = 10000,
            updateValue = { variable.updateContent(it) },
            leadingIcon = Icons.Default.ContentPaste,
            shortcutMenu = regexTemplates
        )
    }
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RuleActions(
    actions: SnapshotStateList<Short>,
    actionSettings: SnapshotStateList<RuleActionSettingViewModel>,
    navController: NavHostController
) {

    Column {
        RuleEditHead(
            leadingIcon = {
                Icon(Icons.Default.Settings, null, tint = colorScheme.primary)
            },
            text = stringResource(R.string.action_text),
)


        FlowRow {
            repeat(RuleEventData.eventList.size) {
                val action = RuleEventData.eventList[it]
                FilterChip(
                    selected = actions.contains(action),
                    onClick = {
                        if (actions.contains(action)) {
                            actions.remove(action)
                        } else {
                            actions.add(action)
                        }

                        val viewModel =
                            actionSettings.filter { actionSetting -> actionSetting.action == action }

                        if (viewModel.isEmpty()) {
                            actionSettings.add(RuleActionSettingViewModel(action))
                        } else {
                            actionSettings.removeAll(viewModel)
                        }
                    },
                    label = { Text(stringResource(RuleEventData.eventName[it])) },
                    leadingIcon = {
                        if (actions.contains(action)) {
                            Icon(Icons.Default.CheckCircle, null)
                        } else {
                            Icon(painterResource(RuleEventData.eventIcon[it]), null)
                        }
                    },
                    shape = RoundedCornerShape(25.dp),
                    modifier = Modifier.padding(horizontal = 4.dp),
                    trailingIcon = {
                        if (actions.contains(action) && action != RuleEventData.END_RULES) {
                            Icon(Icons.Default.Settings, null, modifier = Modifier
                                .clip(RoundedCornerShape(25.dp))
                                .clickable {
                                    when (action) {
                                        RuleEventData.REMOVE_NOTIFICATION ->
                                            navController.navigate("remove")

                                        RuleEventData.SHARE_NOTIFICATION ->
                                            navController.navigate("share")

                                        RuleEventData.CLICKED_NOTIFICATION ->
                                            navController.navigate("click")

                                        RuleEventData.FIXED_NOTIFICATION ->
                                            navController.navigate("fixed")

                                        RuleEventData.TIP_NOTIFICATION ->
                                            navController.navigate("tip")

                                        RuleEventData.COPY_NOTIFICATION ->
                                            navController.navigate("copy")

                                        RuleEventData.CLICKED_NOTIFICATION_BUTTON ->
                                            navController.navigate("click_button")

                                        RuleEventData.OPEN_PAGES ->
                                            navController.navigate("page")

                                        RuleEventData.BROADCAST_NOTIFICATION ->
                                            navController.navigate("broadcast")

                                        RuleEventData.BARRAGE_NOTIFICATION ->
                                            navController.navigate("barrage")

                                        RuleEventData.CUSTOM_RINGTONE ->
                                            navController.navigate("ringtone")

                                        RuleEventData.CUSTOM_VIBRATION ->
                                            navController.navigate("vibration")

                                        RuleEventData.SHARE_TO_APP ->
                                            navController.navigate("app")

                                        RuleEventData.POPUP_NOTIFICATION ->
                                            navController.navigate("popup")

                                        RuleEventData.EASY_SHARE ->
                                            navController.navigate("easy")

                                        RuleEventData.START_SHORTCUT ->
                                            navController.navigate("shortcut")

                                        RuleEventData.SAVE_NOTIFICATION ->
                                            navController.navigate("save")

                                        RuleEventData.TOAST_NOTIFICATION ->
                                            navController.navigate("toast")

                                        RuleEventData.OPEN_WIDGET ->
                                            navController.navigate("widget")

                                        else -> {}
                                    }
                                })
                        }
                    },
                )
            }
        }
    }
}

@Composable
fun RuleTestNotification() {
    var expanded by remember { mutableStateOf(false) }
    Column {
        RuleEditHead(
            leadingIcon = {
                Icon(Icons.Default.Notifications, null, tint = colorScheme.primary)
            },
            text = stringResource(R.string.test_notification),
            actions = {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        Icons.Default.ExpandCircleDown,
                        null, tint = colorScheme.primary,
                        modifier = Modifier.rotate(if (expanded) 180f else 0f)
                    )
                }
            })

    }
}

@Composable
fun RuleMatchNotification() {
    Column {
        RuleEditHead(
            leadingIcon = {
                Icon(Icons.Default.Notifications, null, tint = colorScheme.primary)
            },
            text = stringResource(R.string.match_notification)
        )


    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RuleMatchType(match: RuleEditMatchViewModel, regexTemplates: MutableMap<String, String>) {
    val expanded by match.matchExpanded.collectAsState()

    Column {
        RuleEditHead(text = stringResource(R.string.match_way), actions = {
            IconButton(onClick = { match.updateMatchExpanded(!expanded) }) {
                Icon(
                    Icons.Default.ExpandCircleDown,
                    null, tint = colorScheme.primary,
                    modifier = Modifier.rotate(if (expanded) 180f else 0f)
                )
            }
        })

        if (expanded) {
            val type by match.type.collectAsState()
            FlowRow {
                FilterChip(
                    selected = type == 0,
                    onClick = { match.updateType(0) },
                    label = { Text(stringResource(R.string.fuzzy_match)) },
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                FilterChip(
                    selected = type == 1,
                    onClick = { match.updateType(1) },
                    label = { Text(stringResource(R.string.custom_match)) },
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            if (type == 0) {
                Spacer(Modifier.height(8.dp))
                RuleMatchFuzzyType(match, regexTemplates)
            }
            if (type == 1) RuleMatchCustomType(match, regexTemplates)
        }
    }
}

/**
 * 模糊匹配页面
 * @param match RuleEditMatchViewModel
 */
@Composable
fun RuleMatchFuzzyType(match: RuleEditMatchViewModel, regexTemplates: MutableMap<String, String>) {
    val type by match.notificationType.collectAsState()
    val rule by match.notification.collectAsState()
    val ruleNot by match.notificationNot.collectAsState()
    TextFieldRuleForm(
        type = type,
        updateType = { match.updateNotificationType(it) },
        rule = rule,
        updateRule = { match.updateNotification(it) },
        ruleNot = ruleNot,
        updateRuleNot = { match.updateNotificationNot(it) },
        labelTextId = R.string.rule_notification_channel,
        maxLength = 10000,
        shortcutMenu = regexTemplates
    )
}

/**
 * 自定义匹配页面
 * @param match RuleEditMatchViewModel
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RuleMatchCustomType(match: RuleEditMatchViewModel, regexTemplates: MutableMap<String, String>) {
    FlowRow {
        RuleRangeData.ruleRange.forEachIndexed { index, stringId ->
            FilterChip(
                selected = match.customRange.contains(RuleRangeData.rangeList[index]),
                onClick = {
                    if (match.customRange.contains(RuleRangeData.rangeList[index])) {
                        match.customRange.remove(RuleRangeData.rangeList[index])
                    } else {
                        match.customRange.add(RuleRangeData.rangeList[index])
                    }
                },
                modifier = Modifier.padding(horizontal = 4.dp),
                shape = RoundedCornerShape(25.dp),
                label = { Text(stringResource(stringId)) }
            )

            if (
                RuleRangeData.rangeList[index] == RuleRangeData.TITLE &&
                match.customRange.contains(RuleRangeData.TITLE)
            ) {
                Spacer(Modifier.height(8.dp))

                val type by match.titleType.collectAsState()
                val rule by match.title.collectAsState()
                val ruleNot by match.titleNot.collectAsState()
                TextFieldRuleForm(
                    type = type,
                    updateType = { match.updateTitleType(it) },
                    rule = rule,
                    updateRule = { match.updateTitle(it) },
                    ruleNot = ruleNot,
                    updateRuleNot = { match.updateTitleNot(it) },
                    labelTextId = R.string.rule_title,
                    maxLength = 5000,
                    shortcutMenu = regexTemplates
                )
            }

            if (
                RuleRangeData.rangeList[index] == RuleRangeData.SUB_TITLE &&
                match.customRange.contains(RuleRangeData.SUB_TITLE)
            ) {
                Spacer(Modifier.height(8.dp))

                val type by match.subtitleType.collectAsState()
                val rule by match.subtitle.collectAsState()
                val ruleNot by match.subtitleNot.collectAsState()
                TextFieldRuleForm(
                    type = type,
                    updateType = { match.updateSubTitleType(it) },
                    rule = rule,
                    updateRule = { match.updateSubTitle(it) },
                    ruleNot = ruleNot,
                    updateRuleNot = { match.updateSubTitleNot(it) },
                    labelTextId = R.string.rule_sub_title,
                    maxLength = 5000,
                    shortcutMenu = regexTemplates
                )
            }

            if (
                RuleRangeData.rangeList[index] == RuleRangeData.CONTENT &&
                match.customRange.contains(RuleRangeData.CONTENT)
            ) {
                Spacer(Modifier.height(8.dp))

                val type by match.contentType.collectAsState()
                val rule by match.content.collectAsState()
                val ruleNot by match.contentNot.collectAsState()
                TextFieldRuleForm(
                    type = type,
                    updateType = { match.updateContentType(it) },
                    rule = rule,
                    updateRule = { match.updateContent(it) },
                    ruleNot = ruleNot,
                    updateRuleNot = { match.updateContentNot(it) },
                    labelTextId = R.string.rule_content,
                    maxLength = 5000,
                    shortcutMenu = regexTemplates
                )
            }

            if (
                RuleRangeData.rangeList[index] == RuleRangeData.BUTTON &&
                match.customRange.contains(RuleRangeData.BUTTON)
            ) {
                Spacer(Modifier.height(8.dp))

                val type by match.buttonType.collectAsState()
                val rule by match.button.collectAsState()
                val ruleNot by match.buttonNot.collectAsState()
                TextFieldRuleForm(
                    type = type,
                    updateType = { match.updateButtonType(it) },
                    rule = rule,
                    updateRule = { match.updateButton(it) },
                    ruleNot = ruleNot,
                    updateRuleNot = { match.updateButtonNot(it) },
                    labelTextId = R.string.rule_button,
                    maxLength = 5000,
                    shortcutMenu = regexTemplates
                )
            }
        }
    }
}

@Composable
fun RuleMatchChannel(match: RuleEditMatchViewModel, regexTemplates: MutableMap<String, String>) {
    val expanded by match.channelExpanded.collectAsState()

    Column {
        RuleEditHead(text = stringResource(R.string.notification_channel), actions = {
            IconButton(onClick = { match.updateChannelExpanded(!expanded) }) {
                Icon(
                    Icons.Default.ExpandCircleDown,
                    null, tint = colorScheme.primary,
                    modifier = Modifier.rotate(if (expanded) 180f else 0f)
                )
            }
        })
        if (expanded) {
            Spacer(Modifier.height(8.dp))
            val type by match.channelType.collectAsState()
            val rule by match.channel.collectAsState()
            val ruleNot by match.channelNot.collectAsState()
            TextFieldRuleForm(
                type = type,
                updateType = { match.updateChannelType(it) },
                rule = rule,
                updateRule = { match.updateChannel(it) },
                ruleNot = ruleNot,
                updateRuleNot = { match.updateChannelNot(it) },
                labelTextId = R.string.rule_notification_channel,
                maxLength = 5000,
                shortcutMenu = regexTemplates
            )
        }
    }
}

@Composable
fun RuleInfo(ruleEditInfoViewModel: RuleEditInfoViewModel) {
    Column {
        RuleEditHead(
            text = stringResource(R.string.rule_info),
)

        val name by ruleEditInfoViewModel.name.collectAsState()
        CounterOutlinedTextField(
            value = name,
            labelText = stringResource(R.string.rule_name),
            maxLength = 35,
            isError = name.isEmpty(),
            helperText = if (name.isEmpty()) stringResource(R.string.not_null) else "",
            updateValue = {
                ruleEditInfoViewModel.updateName(it)
            },
        )
        Spacer(Modifier.height(8.dp))

        val description by ruleEditInfoViewModel.description.collectAsState()
        CounterOutlinedTextField(
            value = description,
            labelText = stringResource(R.string.rule_description),
            isError = description.isEmpty(),
            helperText = if (description.isEmpty()) stringResource(R.string.not_null) else "",
            maxLength = 1000,
            updateValue = { ruleEditInfoViewModel.updateDescription(it) },
        )

        Spacer(Modifier.height(8.dp))

        val price by ruleEditInfoViewModel.price.collectAsState()
        Text("${stringResource(R.string.price)}(${price.toInt()}):", style = Typography.bodyMedium)
        Slider(
            modifier = Modifier.semantics { contentDescription = "Localized Description" },
            value = price,
            onValueChange = { ruleEditInfoViewModel.updatePrice(it) },
            valueRange = 0f..10f,
            onValueChangeFinished = {},
            steps = 9
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RuleApps(info: RuleEditInfoViewModel, scope: CoroutineScope) {
    val context = LocalContext.current

    val packageModels = remember {
        mutableStateOf(listOf<PackageModel>())
    }
    val packageGroupModels = remember { mutableStateOf(listOf<PackageGroupModel>()) }

    LaunchedEffect(Unit) {
        info.packageIds.collect {
            packageModels.value =
                packageDataBaseDao.packageDao.queryListByIds(
                    it.subList(
                        0,
                        if (it.size > 5) 6 else it.size
                    )
                )
        }
    }

    LaunchedEffect(Unit) {
        info.packageGroupIds.collect {
            packageGroupModels.value =
                packageDataBaseDao.packageGroupDao.queryPackageGroupsByIds(
                    it.subList(
                        0,
                        if (it.size > 5) 6 else it.size
                    )
                )
        }
    }

    Column {
        RuleEditHead(
            text = stringResource(R.string.title_package),
            actions = {
                IconButton(onClick = {
                    SelectPackagesDialog(context).apply {
                        selectPackage.addAll(packageModels.value)
                        setPositiveButton(android.R.string.ok) { _, _ ->
                            if (selectPackage.isEmpty()) return@setPositiveButton
                            info.packageIds.value = getSelectPackageIds().toSet().toList()
                            scope.launch {
                                packageModels.value = packageDataBaseDao.packageDao.queryListByIds(
                                    info.packageIds.value
                                )
                            }
                        }
                        show()
                    }
                }) {
                    Icon(Icons.Default.Add, null, tint = colorScheme.primary)
                }
                IconButton(onClick = {
                    SelectPackageGroupDialog(context).apply {
                        setPositiveButton(android.R.string.ok) { _, _ ->
                            info.packageGroupIds.value = getSelectPackageGroupIds().toList()
                        }
                        show()
                    }
                }) {
                    Icon(Icons.Default.Apps, null, tint = colorScheme.primary)
                }

            }
        )

        val packageType by info.packageType.collectAsState()
        FlowRow {
            FilterChip(
                onClick = { info.updatePackageType(0) },
                label = { Text(stringResource(R.string.include_mode)) },
                selected = packageType == 0,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            FilterChip(
                onClick = { info.updatePackageType(1) },
                selected = packageType == 1,
                label = { Text(stringResource(R.string.not_include_mode)) },
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
        FlowRow {
            if (packageModels.value.isEmpty() && packageGroupModels.value.isEmpty()) {
                AssistChip(
                    onClick = {},
                    label = { Text(stringResource(R.string.all_apps)) },
                    modifier = Modifier.padding(horizontal = 4.dp),
                    shape = RoundedCornerShape(25.dp),
                    leadingIcon = { Icon(Icons.Default.Apps, null) }
                )
            }


            packageGroupModels.value.subList(
                0,
                if (packageGroupModels.value.size > 5) 5 else packageGroupModels.value.size
            ).forEach { packageGroupModel ->
                AssistChip(
                    onClick = {
                        context.startActivity(
                            Intent(
                                context,
                                PackageGroupEditActivity::class.java
                            ).apply {
                                putExtra("packageGroupId", packageGroupModel.id)
                            })
                    },
                    label = { Text(packageGroupModel.description.truncate(10)) },
                    modifier = Modifier.padding(horizontal = 4.dp),
                    shape = RoundedCornerShape(25.dp),
                    leadingIcon = {
                        Icon(Icons.Default.Apps, null)
                    }
                )
            }
            if (packageGroupModels.value.size > 5) {
                AssistChip(
                    onClick = { },
                    label = { Text(stringResource(R.string.package_group_more)) },
                    modifier = Modifier.padding(horizontal = 4.dp),
                    shape = RoundedCornerShape(25.dp),
                    leadingIcon = { Icon(Icons.Default.MoreHoriz, null) }
                )
            }

            packageModels.value.subList(
                0,
                if (packageModels.value.size > 5) 5 else packageModels.value.size
            ).forEach { packageModel ->
                AssistChip(
                    onClick = {
                        context.startActivity(
                            Intent(
                                context,
                                PackageInfoActivity::class.java
                            ).apply {
                                putExtra("id", packageModel.id)
                            })
                    },
                    label = { Text(packageModel.buildName()) },
                    modifier = Modifier.padding(horizontal = 4.dp),
                    shape = RoundedCornerShape(25.dp),
                    leadingIcon = {
                        LocalImage(
                            model = ApplicationUtils(
                                context,
                                packageModel.packageName
                            ).getLogo(),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                )
            }
            if (packageModels.value.size > 5) {
                AssistChip(
                    onClick = { },
                    label = { Text(stringResource(R.string.package_more)) },
                    modifier = Modifier.padding(horizontal = 4.dp),
                    shape = RoundedCornerShape(25.dp),
                    leadingIcon = { Icon(Icons.Default.MoreHoriz, null) }
                )
            }
        }
    }
}


/**
 *
 * @param leadingIcon [@androidx.compose.runtime.Composable] Function0<Unit>?
 * @param text String
 * @param actions [@androidx.compose.runtime.Composable] [@kotlin.ExtensionFunctionType] Function1<RowScope, Unit>
 */
@Composable
fun RuleEditHead(
    leadingIcon: @Composable (() -> Unit)? = null,
    text: String,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(Modifier.width(4.dp))
        }

        Text(text, style = Typography.titleMedium)

        Spacer(Modifier.weight(1f, true))

        actions()
    }
}
