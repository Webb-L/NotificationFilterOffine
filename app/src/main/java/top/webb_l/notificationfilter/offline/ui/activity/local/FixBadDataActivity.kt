package top.webb_l.notificationfilter.offline.ui.activity.local

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.extensions.deleteByTraverseDirectory
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

class FixBadDataActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()
            NotificationFilterTheme {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            title = { Text(text = stringResource(id = R.string.fix_bad_data)) },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                                }
                            }
                        )
                    }) { paddingValues ->
                    Column(
                        Modifier
                            .padding(paddingValues)
                            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        var schedule by remember {
                            mutableStateOf("")
                        }
                        var result by remember {
                            mutableStateOf("")
                        }

                        Button(onClick = {
                            result = getString(R.string.start)
                            File("${dataDir.absolutePath}/notification/").deleteByTraverseDirectory()
                            result = getString(R.string.success)
                        }) {
                            Text(getString(R.string.delete_notification_image))
                        }

                        if (schedule.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(text = schedule)
                        }
                        if (result.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(32.dp))
                            Text(text = result)
                        }

                        Button(onClick = {
                            MainScope().launch {
                                MyApplication.ruleDataBaseDao.ruleOtherConfigDao.fixBadData()
                            }
                        }) {
                            Text("规则排序导致闪退")
                        }

//                        Button(onClick = {
//                            readDatabaseFiles(context)
//                        }) {
//                            Text("导出数据库")
//                        }
                    }
                }
            }
        }
    }
}

fun readDatabaseFiles(context: Context) {
    for (database in context.databaseList()) {
        try {
            // 创建输入流和输出流
            val inputStream = FileInputStream(context.getDatabasePath(database))
            val outputStream =
                FileOutputStream(File(context.externalCacheDir!!.absolutePath, database))

            // 缓冲区大小（可选）
            val bufferSize = 1024
            val buffer = ByteArray(bufferSize)

            // 从源文件读取数据，写入目标文件
            var bytesRead = inputStream.read(buffer)
            while (bytesRead != -1) {
                outputStream.write(buffer, 0, bytesRead)
                bytesRead = inputStream.read(buffer)
            }

            // 关闭输入流和输出流
            inputStream.close()
            outputStream.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}