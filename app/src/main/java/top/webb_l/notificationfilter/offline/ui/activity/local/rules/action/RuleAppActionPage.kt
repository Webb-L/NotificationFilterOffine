package top.webb_l.notificationfilter.offline.ui.activity.local.rules.action

import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DesignServices
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import top.webb_l.notificationfilter.offline.ui.component.LocalImage
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.sharedPreferenceUtils
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleEventData
import top.webb_l.notificationfilter.offline.model.packages.PackageModel
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.RuleActionShareConfigActivity
import top.webb_l.notificationfilter.offline.ui.component.CounterOutlinedTextField
import top.webb_l.notificationfilter.offline.ui.component.DropdownOutlinedTextField
import top.webb_l.notificationfilter.offline.ui.component.PackageGridItem
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotifications
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.ui.theme.Typography
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import top.webb_l.notificationfilter.offline.utils.rule.action.RuleShareToAppActionUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleAppActionViewModel
import kotlin.concurrent.thread

val sharePackages = mutableStateListOf<PackageModel>()


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleAppActionPage(
    config: String?,
    variable: String,
    variables: MutableMap<String, String>,
    onBack: (json: String) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var moreSettings by remember {
        mutableStateOf(
            sharedPreferenceUtils.shared.getBoolean(
                "open_page_show_status", false
            )
        )
    }

    val viewModel = RuleAppActionViewModel()
    viewModel.bind(config)
    BackHandler {
        onBack(viewModel.toJson())
        sharePackages.clear()
    }

    val rememberLauncherForActivityResult =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            val data = it.data ?: return@rememberLauncherForActivityResult
            val extras = data.extras ?: return@rememberLauncherForActivityResult
            val shareConfig = extras.getString("config") ?: ""
            when (it.resultCode.toShort()) {
                RuleEventData.SHARE_TO_APP -> viewModel.updateConfig(shareConfig)
            }
        }

    val context = LocalContext.current
    val appActionUtils by lazy { RuleShareToAppActionUtils(context) }
    val scope = rememberCoroutineScope()
    var notificationDialogStatus by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        thread {
            sharePackages.clear()
            sharePackages.addAll(context.packageManager.getInstalledApplications(0).filter {
                !context.packageManager.getPackageInfo(
                    it.packageName,
                    PackageManager.GET_PROVIDERS
                ).providers.isNullOrEmpty()
            }.map {
                PackageModel(
                    name = it.loadLabel(context.packageManager).toString(),
                    packageName = it.packageName,
                    channels = it.packageName,
                    uid = 0,
                )
            }.sortedBy { it.name })
        }
    }

    NotificationFilterTheme {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    scrollBehavior = scrollBehavior,
                    title = { Text(stringResource(R.string.share_to_app)) },
                    navigationIcon = {
                        IconButton({ onBack(viewModel.toJson()) }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                        }
                    },
                    actions = {
                    })
            },
            bottomBar = {
                BottomAppBar(actions = {
//                    Spacer(modifier = Modifier.width(8.dp))
//                    Switch(checked = moreSettings, onCheckedChange = {
//                        moreSettings = it
//                        sharedPreferenceUtils.edit.putBoolean(
//                            "open_page_show_status", it
//                        ).apply()
//                    })
                }, floatingActionButton = {
                    ExtendedFloatingActionButton(
                        onClick = { notificationDialogStatus = true },
                        elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation(),
                        icon = { Icon(Icons.AutoMirrored.Filled.Send, null) },
                        text = { Text(stringResource(R.string.test_action)) })
                })
            }) {
            val packageName by viewModel.packageName.collectAsState()
            if (packageName.isEmpty()) {
                Log.e("TAG", "RuleAppActionPage: ${sharePackages.size}")
                if (sharePackages.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .padding(it)
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            Modifier.width(64.dp)
                        )
                    }
                    return@Scaffold
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.padding(it)
                ) {
                    items(items = sharePackages) { packageModel ->
                        PackageGridItem(
                            icon = ApplicationUtils(context, packageModel.packageName).getLogo(),
                            name = packageModel.name
                        ) {
                            viewModel.updatePackageName(packageModel.packageName)
                        }
                    }
                }
                return@Scaffold
            }

            Column(Modifier.padding(it)) {
                RuleAppConfig(
                    viewModel,
                    rememberLauncherForActivityResult,
                    variable,
                    variables,
                    ApplicationUtils(context, packageName)
                )
            }

            if (notificationDialogStatus) {
                RuleActionTestNotifications { status, data ->
                    notificationDialogStatus = status
                    if (data == null) return@RuleActionTestNotifications

                    scope.launch {
                        appActionUtils.testAction(viewModel.toData())
                    }
                }
            }
        }
    }
}

@Composable
fun RuleAppConfig(
    viewModel: RuleAppActionViewModel,
    rememberLauncherForActivityResult: ManagedActivityResultLauncher<Intent, ActivityResult>,
    variable: String,
    variables: MutableMap<String, String>,
    applicationUtils: ApplicationUtils
) {
    val context = LocalContext.current
    val providers = mutableSetOf<String>()
    val packageName by viewModel.packageName.collectAsState()
    try {
        for (provider in context.packageManager.getPackageInfo(
            packageName,
            PackageManager.GET_PROVIDERS
        )!!.providers) {
            providers.add(provider.authority)
        }
    } catch (_: Exception) {
    }

    Column(Modifier.padding(horizontal = 16.dp)) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            LocalImage(
                model = applicationUtils.getLogo(),
                contentDescription = "",
                modifier = Modifier.size(64.dp)
            )

            Text(applicationUtils.getName().toString(), style = Typography.titleMedium)

            Spacer(Modifier.height(4.dp))
        }

        val uri by viewModel.uri.collectAsState()
        DropdownOutlinedTextField(
            items = providers.toList(),
            selectedItem = uri,
            labelText = "URI",
            onSelectedItemChange = { viewModel.updateUri(it) })

        val path by viewModel.path.collectAsState()
        CounterOutlinedTextField(
            value = path,
            labelText = stringResource(R.string.path),
            maxLength = 500,
            updateValue = { viewModel.updatePath(it) },
            leadingIcon = Icons.Default.DesignServices,
            shortcutMenu = variables
        )

        Row {
            Button(
                onClick = {
                    rememberLauncherForActivityResult.launch(
                        Intent(context, RuleActionShareConfigActivity::class.java).apply {
                            putExtra("resultCode", RuleEventData.SHARE_TO_APP)
                            putExtra("position", 0)
                            putExtra("config", viewModel.config.value)
                            putExtra("isUseType", true)
                            putExtra("variable", variable)
                        })
                }, modifier = Modifier.weight(1f)
            ) { Text(stringResource(R.string.setting_share_data)) }
            Spacer(modifier = Modifier.width(16.dp))
            Button(
                onClick = {
                    viewModel.updatePackageName("")
                }, modifier = Modifier.weight(1f)
            ) { Text(stringResource(android.R.string.cancel)) }
        }
        Spacer(Modifier.height(16.dp))
    }
}