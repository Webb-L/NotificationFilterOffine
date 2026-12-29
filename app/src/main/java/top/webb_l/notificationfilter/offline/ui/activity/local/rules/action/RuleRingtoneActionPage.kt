package top.webb_l.notificationfilter.offline.ui.activity.local.rules.action

import android.content.Intent
import android.media.MediaPlayer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButtonDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotifications
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.utils.rule.action.RuleRingtoneActionUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleRingtoneActionViewModel
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleRingtoneActionPage(
    config: String?,
    onBack: (json: String) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val scope = rememberCoroutineScope()
    var moreSettings by remember {
        mutableStateOf(
//            sharedPreferenceUtils.shared.getBoolean(
//                "click_notification_show_status",
            false
//            )
        )
    }

    val viewModel = RuleRingtoneActionViewModel()
    viewModel.bind(config)
    BackHandler {
        onBack(viewModel.toJson())
    }

    val context = LocalContext.current
    val ringtoneActionUtils by lazy { RuleRingtoneActionUtils(context) }
    var notificationDialogStatus by remember { mutableStateOf(false) }
    val selectRingtone =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            it.data ?: return@rememberLauncherForActivityResult
            it.data?.data ?: return@rememberLauncherForActivityResult
            try {
                val audioPath = File(context.filesDir.path + "/audio/")
                if (!audioPath.exists()) {
                    audioPath.mkdirs()
                }
                val newFile = File(audioPath, UUID.randomUUID().toString())
                newFile.createNewFile()
                val bufferedInputStream =
                    BufferedInputStream(context.contentResolver.openInputStream(it.data!!.data!!))
                val bufferedOutputStream =
                    BufferedOutputStream(FileOutputStream(newFile))

                val buffer = ByteArray(1024)
                var len: Int
                while (true) {
                    len = bufferedInputStream.read(buffer)
                    if (len == -1) break
                    bufferedOutputStream.write(buffer, 0, len)
                }
                bufferedInputStream.close()
                bufferedOutputStream.close()

                val mediaPlayer = MediaPlayer()
                mediaPlayer.setDataSource(newFile.path)
                mediaPlayer.prepareAsync()
                mediaPlayer.setOnPreparedListener { player ->
                    player.start()
                    player.stop()
                    player.release()
                }
                viewModel.updatePath(newFile.path)
            } catch (e: Exception) {
                scope.launch {
                    snackbarHostState.showSnackbar(context.getString(R.string.file_error))
                }
            }
        }

    NotificationFilterTheme {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    scrollBehavior = scrollBehavior,
                    title = { Text(stringResource(R.string.custom_ringtone)) },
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
//                        Switch(checked = moreSettings, onCheckedChange = {
//                            moreSettings = it
//                            sharedPreferenceUtils.edit.putBoolean(
//                                "click_notification_show_status", it
//                            ).apply()
//                        })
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
                RuleRingtoneActionScreen(viewModel, selectRingtone, moreSettings)
            }

            if (notificationDialogStatus) {
                RuleActionTestNotifications { status, data ->
                    notificationDialogStatus = status
                    if (data == null) return@RuleActionTestNotifications

                    scope.launch {
                        ringtoneActionUtils.testAction(viewModel.toData())
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RuleRingtoneActionScreen(
    viewModel: RuleRingtoneActionViewModel,
    selectRingtone: ManagedActivityResultLauncher<Intent, ActivityResult>,
    moreSettings: Boolean
) {
    Text(stringResource(R.string.rule_ringtone_mode))
    FlowRow {
        stringArrayResource(R.array.rule_scene_run_config_entries)
            .forEachIndexed { index, text ->
                FilterChip(
                    selected = viewModel.modes.contains(index),
                    onClick = {
                        with(viewModel.modes) {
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

    val path by viewModel.path.collectAsState()
    OutlinedTextField(
        value = path,
        modifier = Modifier.fillMaxWidth(),
        readOnly = true,
        onValueChange = { viewModel.updatePath(it) },
        trailingIcon = {
            IconButton(onClick = {
                selectRingtone.launch(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "audio/*"
                })
            }) {
                Icon(Icons.Default.Add, null)
            }
        },
        label = { Text(stringResource(R.string.select_ringtone)) },
        shape = RoundedCornerShape(25.dp),
    )

    val count by viewModel.count.collectAsState()
    Text("${stringResource(R.string.play_count)}(${count.roundToInt()}s):")
    Slider(
        value = count,
        onValueChange = { viewModel.updateCount(it) },
        steps = 30,
        valueRange = 1f..30f
    )
}