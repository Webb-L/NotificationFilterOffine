package top.webb_l.notificationfilter.offline.ui.activity

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.WindowCompat
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.powerManager
import top.webb_l.notificationfilter.offline.MyApplication.Companion.sharedPreferenceUtils
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.repository.local.PackageRepository
import top.webb_l.notificationfilter.offline.ui.activity.local.MainActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.initDataStore
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.ui.theme.Typography

class InitActivity : ComponentActivity() {
    private var refresh by mutableIntStateOf(0)

    @SuppressLint("CoroutineCreationDuringComposition")
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)

        setContent {
            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()
            val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

            val readWriteLauncherForActivityResult =
                rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) {
                }

            var processPackageName by remember {
                mutableStateOf("")
            }

            var savePackageStatus by remember {
                mutableStateOf(
                    getSharedPreferences(
                        "config",
                        Context.MODE_PRIVATE
                    ).getBoolean("loadPackage", true)
                )
            }

            var initViewStatus by remember {
                mutableStateOf(!sharedPreferenceUtils.shared.getBoolean("isPrivacyPolicy", false))
            }

            if (savePackageStatus) {
                scope.launch {
                    for (application in packageManager.getInstalledApplications(0)) {
                        processPackageName = application.loadLabel(packageManager).toString()
                        PackageRepository.savePackage(application.packageName, packageManager)
                        delay(1)
                    }
                    savePackageStatus = false
                    getSharedPreferences("config", Context.MODE_PRIVATE).edit().apply {
                        putBoolean("loadPackage", false)
                        apply()
                    }
                }
            }

            NotificationFilterTheme {
                Scaffold(
                    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        LargeTopAppBar(
                            scrollBehavior = scrollBehavior,
                            title = {
                                if (!initViewStatus) {
                                    Text(stringResource(R.string.privacy_policy))
                                } else {
                                    Text(stringResource(R.string.app_premission))
                                }
                            },
                            navigationIcon = {
                                IconButton(onClick = {
                                    if (initViewStatus) {
                                        initViewStatus = false
                                        sharedPreferenceUtils.edit.putBoolean(
                                            "isPrivacyPolicy",
                                            true
                                        ).apply()
                                    } else {
                                        finish()
                                    }
                                }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                                }
                            },
                        )
                    },
                    floatingActionButton = {
                        ExtendedFloatingActionButton(onClick = {
                            if (initViewStatus) {
                                scope.launch {
                                    initDataStore.edit { settings ->
                                        settings[booleanPreferencesKey("init")] = true
                                    }
                                    cancel()
                                }
                                startActivity(Intent(this, MainActivity::class.java))
                                finish()
                            } else {
                                initViewStatus = true
                                sharedPreferenceUtils.edit.putBoolean("isPrivacyPolicy", false)
                                    .apply()
                            }
                        }) {
                            Text(stringResource(R.string.next_step))
                            Icon(Icons.Default.ChevronRight, contentDescription = null)
                        }
                    }
                ) { paddingValues ->
                    LazyColumn(
                        Modifier
                            .padding(paddingValues)
                            .padding(horizontal = 16.dp)
                    ) {
                        if (!initViewStatus) {
                            item {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(text = stringResource(R.string.privacy_policy_content))
                            }
                        } else {
                            if (refresh != -1) {
                                permissionView(
                                    savePackageStatus,
                                    processPackageName,
                                    readWriteLauncherForActivityResult
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun LazyListScope.permissionView(
        savePackageStatus: Boolean,
        processPackageName: String,
        readWriteLauncherForActivityResult: ManagedActivityResultLauncher<Array<String>, Map<String, @JvmSuppressWildcards Boolean>>
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Card(shape = RoundedCornerShape(25.dp)) {
                Row(
                    Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                        .height(90.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(60.dp)) {
                        if (!savePackageStatus) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                Modifier.fillMaxSize(),
                                colorScheme.primary
                            )
                        } else {
                            CircularProgressIndicator(Modifier.fillMaxWidth())
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            stringResource(if (!savePackageStatus) R.string.load_package_finish else R.string.load_package),
                            style = Typography.titleMedium
                        )
                        if (savePackageStatus) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                processPackageName,
                                style = Typography.bodySmall,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }

        item {
            Card(
                shape = RoundedCornerShape(25.dp)
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .clickable {
                            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.parse("package:$packageName")
                            })
                        }
                ) {
                    Row(
                        Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(30.dp)) {
                            Icon(
                                Icons.Default.CheckCircleOutline,
                                contentDescription = null,
                                Modifier.fillMaxSize(),
                                colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                stringResource(R.string.get_package_title),
                                style = Typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                stringResource(
                                    R.string.get_package_size,
                                    packageManager.getInstalledApplications(0).size
                                )
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null
                        )

                    }
                }

            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        item {
            Card(shape = RoundedCornerShape(25.dp)) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .clickable {
                            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                        }
                ) {
                    Row(
                        Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(30.dp)) {
                            if (NotificationManagerCompat.getEnabledListenerPackages(this@InitActivity)
                                    .contains(packageName)
                            ) {
                                Icon(
                                    Icons.Default.CheckCircleOutline,
                                    contentDescription = null,
                                    Modifier.fillMaxSize(),
                                    colorScheme.primary
                                )
                            } else {
                                Icon(
                                    Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    Modifier.fillMaxSize(),
                                    colorScheme.error
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                stringResource(R.string.get_notification_title),
                                style = Typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(stringResource(R.string.get_notification_description))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null
                        )

                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        item {
            Card(shape = RoundedCornerShape(25.dp)) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .clickable {
                            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.parse("package:$packageName")
                            })
                        }
                ) {
                    Row(
                        Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(30.dp)) {
                            if (powerManager.isIgnoringBatteryOptimizations(packageName)) {
                                Icon(
                                    Icons.Default.CheckCircleOutline,
                                    contentDescription = null,
                                    Modifier.fillMaxSize(),
                                    colorScheme.primary
                                )
                            } else {
                                Icon(
                                    Icons.Default.Warning,
                                    contentDescription = null,
                                    Modifier.fillMaxSize(),
                                    colorScheme.onErrorContainer
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                stringResource(R.string.background_operation_title),
                                style = Typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(stringResource(R.string.background_operation_description))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null
                        )

                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        item {
            Card(shape = RoundedCornerShape(25.dp)) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .clickable {
                            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.parse("package:$packageName")
                            })
                        }
                ) {
                    Row(
                        Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(30.dp)) {
                            if (Settings.canDrawOverlays(this@InitActivity)) {
                                Icon(
                                    Icons.Default.CheckCircleOutline,
                                    contentDescription = null,
                                    Modifier.fillMaxSize(),
                                    colorScheme.primary
                                )
                            } else {
                                Icon(
                                    Icons.Default.Warning,
                                    contentDescription = null,
                                    Modifier.fillMaxSize(),
                                    colorScheme.onErrorContainer
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                stringResource(R.string.float_window),
                                style = Typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(stringResource(R.string.float_window_tip))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null
                        )

                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        item {
            Card(shape = RoundedCornerShape(25.dp)) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .clickable {
                            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.parse("package:$packageName")
                            })
                        }
                ) {
                    Row(
                        Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(30.dp)) {
                            Icon(
                                Icons.Default.CheckCircleOutline,
                                contentDescription = null,
                                Modifier.fillMaxSize(),
                                colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                stringResource(R.string.clipboard_title),
                                style = Typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(stringResource(R.string.clipboard_description))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null
                        )

                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    override fun onRestart() {
        refresh++
        super.onRestart()
    }
}