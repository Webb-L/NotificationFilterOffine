package top.webb_l.notificationfilter.offline.ui.activity.local.rules

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.core.view.WindowCompat
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.compose.collectAsLazyPagingItems
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.paging.local.rules.RuleSaveNotificationPagingSource
import top.webb_l.notificationfilter.offline.ui.component.RefreshList
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import java.io.File


class RuleSaveNotificationActivity : ComponentActivity() {
    var selectFile: File? = null

    private val exportFileActivityResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            val intent = it.data ?: return@registerForActivityResult
            val uri = intent.data ?: return@registerForActivityResult

            contentResolver.openOutputStream(uri, "w")?.use { output ->
                selectFile?.let { file ->
                    output.write(file.readBytes())
                }
                output.close()
            }
        }

    private val importFileActivityResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            val intent = it.data ?: return@registerForActivityResult
            val uri = intent.data ?: return@registerForActivityResult
            val readBytes =
                contentResolver.openInputStream(uri)
                    ?.readBytes()
                    ?: return@registerForActivityResult

            selectFile?.writeBytes(readBytes)

            Toast.makeText(this, getString(R.string.tips_replace_success), Toast.LENGTH_SHORT)
                .show()
        }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)
        setContent {
            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()
            val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
            val collectAsLazyPagingItems = Pager(PagingConfig(10)) {
                RuleSaveNotificationPagingSource(this)
            }.flow.collectAsLazyPagingItems()

            NotificationFilterTheme {
                Scaffold(
                    Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            scrollBehavior = scrollBehavior,
                            title = { Text(stringResource(R.string.save_notification_action)) },
                            navigationIcon = {
                                IconButton({ finish() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                                }
                            }
                        )
                    },
                ) {
                    Box(Modifier.padding(it)) {
                        RefreshList(collectAsLazyPagingItems, false) {
                            itemsIndexed(
                                collectAsLazyPagingItems.itemSnapshotList,
                                key = { index, item ->
                                    item?.file?.absolutePath ?: ""
                                }) { _, item ->
                                item?.let { save ->
                                    SaveNotificationItem(
                                        save,
                                        scope,
                                        snackbarHostState,
                                        {
                                            importFileActivityResult.launch(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                                                type =
                                                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                                            })
                                            selectFile = save.file
                                        },
                                        {
                                            exportFileActivityResult.launch(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                                                addCategory(
                                                    Intent.CATEGORY_OPENABLE
                                                )
                                                type =
                                                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                                                putExtra(Intent.EXTRA_TITLE, save.name)
                                            })
                                            selectFile = save.file
                                        },
                                        { collectAsLazyPagingItems.refresh() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class SaveNotificationItemData(
    val name: String,
    val file: File
)

@SuppressLint("IntentReset")
@Composable
fun SaveNotificationItem(
    save: SaveNotificationItemData,
    scope: CoroutineScope,
    snackbarHostState: SnackbarHostState,
    replaceCallback: () -> Unit,
    exportCallback: () -> Unit,
    refresh: () -> Unit,
) {
    val context = LocalContext.current
    Box(Modifier.clickable {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                setDataAndType(
                    FileProvider.getUriForFile(
                        context,
                        context.applicationContext.packageName + ".provider",
                        save.file
                    ), "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                )
            })
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(
                context,
                context.getString(R.string.error_not_found_open_file_tip),
                Toast.LENGTH_SHORT
            ).show()
        }
    }) {
        Column(
            Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Text(save.name, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                save.file.absolutePath,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState(Int.MAX_VALUE)),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton({
                    scope.launch {
                        when (snackbarHostState.showSnackbar(
                            context.getString(R.string.delete_tip),
                            context.getString(android.R.string.ok)
                        )) {
                            SnackbarResult.ActionPerformed -> {
                                save.file.delete()
                                refresh()
                            }
                            else -> {}
                        }
                    }
                }) {
                    Text(stringResource(R.string.delete))
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(replaceCallback) {
                    Text(stringResource(R.string.replace))
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(exportCallback) {
                    Text(stringResource(R.string.export))
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton({
                    context.startActivity(Intent(Intent.ACTION_SEND).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        putExtra(
                            Intent.EXTRA_STREAM, FileProvider.getUriForFile(
                                context,
                                context.applicationContext.packageName + ".provider",
                                save.file
                            )
                        )
                        type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                    })
                }) {
                    Text(stringResource(R.string.share))
                }
                Spacer(Modifier.width(8.dp))
                Button({
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            setDataAndType(
                                FileProvider.getUriForFile(
                                    context,
                                    context.applicationContext.packageName + ".provider",
                                    save.file
                                ),
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                            )
                        })
                    } catch (e: ActivityNotFoundException) {
                        Toast.makeText(
                            context,
                            context.getString(R.string.error_not_found_open_file_tip),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }) {
                    Icon(
                        Icons.AutoMirrored.Filled.OpenInNew,
                        tint = MaterialTheme.colorScheme.surface,
                        contentDescription = stringResource(R.string.open)
                    )
                    Text(stringResource(R.string.open))
                }
            }
        }
    }
}