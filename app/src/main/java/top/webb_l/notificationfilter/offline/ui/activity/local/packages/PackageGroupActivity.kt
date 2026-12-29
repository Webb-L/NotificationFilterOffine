package top.webb_l.notificationfilter.offline.ui.activity.local.packages

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.compose.collectAsLazyPagingItems
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.model.packages.PackageGroupModel
import top.webb_l.notificationfilter.offline.model.packages.PackageSimpleModel
import top.webb_l.notificationfilter.offline.paging.local.packages.ViewPagerPackageGroupPagingSource
import top.webb_l.notificationfilter.offline.ui.component.RefreshList
import top.webb_l.notificationfilter.offline.ui.component.SelectPackagesDialog
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.ui.theme.Typography
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.AlertLocalPackageSearchViewModel

class PackageGroupActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)
        setContent {
            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()

            val packageGroupModelLazyPagingItems = Pager(PagingConfig(10)) {
                ViewPagerPackageGroupPagingSource(AlertLocalPackageSearchViewModel())
            }.flow.collectAsLazyPagingItems()

            val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
            NotificationFilterTheme {
                Scaffold(
                    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            title = { Text(text = stringResource(R.string.title_package_group)) },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                                }
                            },

                        )
                    },
                    floatingActionButton = {
                        ExtendedFloatingActionButton(onClick = {
                            SelectPackagesDialog(this@PackageGroupActivity).apply {
                                setPositiveButton(android.R.string.ok) { _, _ ->
                                    if (selectPackage.isEmpty()) {
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.tips_please_select_application),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        return@setPositiveButton
                                    }
                                    if (getSelectPackageIds().size < 2) {
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.tips_choose_one_more_app),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        return@setPositiveButton
                                    }
                                    context.startActivity(
                                        Intent(
                                            context,
                                            PackageGroupEditActivity::class.java
                                        ).apply {
                                            putExtra("packageIds", getSelectPackageIds())
                                        })
                                }
                                show()
                            }
                        }) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.create_package_group))
                        }
                    }
                ) { paddingValues ->
                    Column(
                        Modifier
                            .padding(paddingValues)
                    ) {
                        RefreshList(packageGroupModelLazyPagingItems, false) {
                            itemsIndexed(
                                packageGroupModelLazyPagingItems.itemSnapshotList,
                                key = { _, packageGroup ->
                                    packageGroup?.first?.id ?: 0
                                }) { _, item ->
                                item?.let {
                                    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                                        PackageGroupItem(it) {
                                            scope.launch {
                                                when (snackbarHostState.showSnackbar(
                                                    getString(R.string.delete_tip),
                                                    getString(android.R.string.ok)
                                                )) {
                                                    SnackbarResult.ActionPerformed -> {
                                                        packageDataBaseDao.packageGroupDao.delete(it.first)
                                                        packageDataBaseDao.packageGroupWithPackageDao.deleteByPackageGroupId(
                                                            it.first.id
                                                        )
                                                        packageGroupModelLazyPagingItems.refresh()
                                                    }
                                                    else -> {}
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun PackageGroupItem(
    packageGroup: Pair<PackageGroupModel, List<PackageSimpleModel>>,
    deletePackageGroup: () -> Unit
) {
    val context = LocalContext.current
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(25.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(packageGroup.first.description, style = Typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(Modifier.horizontalScroll(rememberScrollState())) {
                for (simpleModel in packageGroup.second.subList(
                    0,
                    if (packageGroup.second.size >= 4) 3 else packageGroup.second.size
                )) {
                    ElevatedAssistChip(
                        onClick = {
                            context.startActivity(
                                Intent(
                                    context,
                                    PackageInfoActivity::class.java
                                ).apply {
                                    putExtra("id", simpleModel.id)
                                })
                        },
                        label = {
                            Text(simpleModel.buildName())
                        },
                        modifier = Modifier.padding(horizontal = 4.dp),
                        shape = RoundedCornerShape(25.dp),
                    )
                }
                if (packageGroup.second.size >= 4) {
                    ElevatedAssistChip(
                        onClick = {
                            context.startActivity(
                                Intent(
                                    context,
                                    PackageGroupEditActivity::class.java
                                ).apply {
                                    putExtra("packageGroupId", packageGroup.first.id)
                                })
                        },
                        label = {
                            Text(stringResource(R.string.load_more))
                        },
                        modifier = Modifier.padding(horizontal = 4.dp),
                        shape = RoundedCornerShape(25.dp),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(onClick = deletePackageGroup) {
                    Text(stringResource(id = R.string.delete))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = {
                    context.startActivity(
                        Intent(
                            context,
                            PackageGroupEditActivity::class.java
                        ).apply {
                            putExtra("packageGroupId", packageGroup.first.id)
                        })
                }) {
                    Text(stringResource(id = R.string.edit))
                }
            }
        }
    }
}