package top.webb_l.notificationfilter.offline.ui.activity.local.rules

import android.annotation.SuppressLint
import android.app.PictureInPictureParams
import android.content.Intent
import android.graphics.Point
import android.os.Bundle
import android.util.Rational
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.PictureInPicture
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.reductionNotificationUtils
import top.webb_l.notificationfilter.offline.MyApplication.Companion.sharedPreferenceUtils
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.model.packages.PackageModel
import top.webb_l.notificationfilter.offline.ui.component.NotificationSimple
import top.webb_l.notificationfilter.offline.ui.component.OutlinedTextFieldRounded
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import java.io.File
import java.math.RoundingMode
import java.text.DecimalFormat

class RuleTestActivity : ComponentActivity() {
    private val testRulePackageId = sharedPreferenceUtils.shared.getInt("test_rule_package_id", 0)
    private val testRuleTitle = sharedPreferenceUtils.shared.getString("test_rule_title", "") ?: ""
    private val testRuleSubTitle =
        sharedPreferenceUtils.shared.getString("test_rule_subtitle", "") ?: ""
    private val testRuleContent =
        sharedPreferenceUtils.shared.getString("test_rule_content", "") ?: ""
    private val testRuleButtons =
        sharedPreferenceUtils.shared.getStringSet("test_rule_buttons", setOf()) ?: setOf()

    @SuppressLint("CoroutineCreationDuringComposition", "ResourceAsColor")
    @OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)
        setContent {
            val snackbarHostState = remember { SnackbarHostState() }
            val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
            val scope = rememberCoroutineScope()

            var smallIcon by remember {
                mutableStateOf<File?>(null)
            }
            val oldSmallIcon = File(externalCacheDir!!.absolutePath + "/smallIcon")
            if (oldSmallIcon.exists()) {
                smallIcon = oldSmallIcon
            }

            var picture by remember {
                mutableStateOf<File?>(null)
            }
            val oldPicture = File(externalCacheDir!!.absolutePath + "/picture")
            if (oldPicture.exists()) {
                picture = oldPicture
            }

            var largeIcon by remember {
                mutableStateOf<File?>(null)
            }
            val oldLargeIcon = File(externalCacheDir!!.absolutePath + "/largeIcon")
            if (oldLargeIcon.exists()) {
                largeIcon = oldLargeIcon
            }

            val registerForActivityResultSmallIcon =
                rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                    val intent = it.data ?: return@rememberLauncherForActivityResult
                    val uri = intent.data ?: return@rememberLauncherForActivityResult
                    val file = File(externalCacheDir!!.absolutePath + "/smallIcon")
                    contentResolver.openInputStream(uri)?.use { input ->
                        file.writeBytes(input.readBytes())
                        input.close()
                    }
                    smallIcon = file
                }
            val registerForActivityResultPicture =
                rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                    val intent = it.data ?: return@rememberLauncherForActivityResult
                    val uri = intent.data ?: return@rememberLauncherForActivityResult
                    picture = null
                    val file = File(externalCacheDir!!.absolutePath + "/picture")
                    contentResolver.openInputStream(uri)?.use { input ->
                        file.writeBytes(input.readBytes())
                        input.close()
                    }
                    picture = file
                }
            val registerForActivityResultLargeIcon =
                rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                    val intent = it.data ?: return@rememberLauncherForActivityResult
                    val uri = intent.data ?: return@rememberLauncherForActivityResult
                    largeIcon = null
                    val file = File(externalCacheDir!!.absolutePath + "/largeIcon")
                    contentResolver.openInputStream(uri)?.use { input ->
                        file.writeBytes(input.readBytes())
                        input.close()
                    }
                    largeIcon = file
                }

            var expandedPackage by remember { mutableStateOf(false) }
            val packageModels = remember {
                mutableStateListOf<PackageModel>()
            }
            val packageModel = remember { mutableStateOf<PackageModel?>(null) }
            var name by remember { mutableStateOf(TextFieldValue("")) }

            val title = remember { mutableStateOf(TextFieldValue(text = testRuleTitle)) }
            val subtitle = remember { mutableStateOf(TextFieldValue(text = testRuleSubTitle)) }
            val content = remember { mutableStateOf(TextFieldValue(text = testRuleContent)) }
            val button = remember { mutableStateOf(TextFieldValue("")) }
            val buttons = remember {
                mutableStateListOf<String>()
            }
            buttons.addAll(testRuleButtons)

            var expandedChannelId by remember { mutableStateOf(false) }
            val channelId = remember { mutableStateOf(TextFieldValue("")) }
            val channelIds = remember {
                mutableStateListOf<String>()
            }


            var execSliderPosition by remember { mutableFloatStateOf(1f) }
            var delaySliderPosition by remember { mutableFloatStateOf(0f) }

            scope.launch {
                packageModels.addAll(packageDataBaseDao.packageDao.queryAll())
                packageModel.value = packageModels[0]
                val filter = packageModels.filter {
                    it.id == intent.getIntExtra(
                        "packageId",
                        testRulePackageId
                    )
                }
                if (filter.isNotEmpty()) {
                    packageModel.value = filter[0]
                }

                name = name.copy(packageModel.value!!.buildName())

                if (packageModel.value!!.channels.isNotEmpty()) {
                    channelIds.clear()
                    channelIds.addAll(packageModel.value!!.channels.split(", "))
                }

                val notificationModel = notificationDataBaseDao.notificationDao.findIdNotification(
                    intent.getLongExtra(
                        "notificationId",
                        0L
                    )
                )
                notificationModel?.let {
                    title.value = title.value.copy(it.title)
                    subtitle.value = subtitle.value.copy(it.subtitle)
                    content.value = content.value.copy(it.content)
                    buttons.addAll(it.toNotificationButtons())

                    if (it.smallIcon.isNotEmpty()) {
                        smallIcon = File(externalCacheDir!!.absolutePath + "/smallIcon").apply {
                            writeBytes(File(it.smallIcon).readBytes())
                        }
                    }
                    if (it.largeIcon.isNotEmpty()) {
                        largeIcon = File(externalCacheDir!!.absolutePath + "/largeIcon").apply {
                            writeBytes(File(it.largeIcon).readBytes())
                        }
                    }
                    if (it.picture.isNotEmpty()) {
                        picture = File(externalCacheDir!!.absolutePath + "/picture").apply {
                            writeBytes(File(it.picture).readBytes())
                        }
                    }
                }
            }
            NotificationFilterTheme {
                Scaffold(
                    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        BoxWithConstraints {
                            if (maxWidth > 230.dp) {
                                TopAppBar(
                                    scrollBehavior = scrollBehavior,
                                    title = { Text(text = stringResource(R.string.rule_test)) },
                                    navigationIcon = {
                                        IconButton(onClick = { finish() }) {
                                            Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                                        }
                                    },
                                    actions = {
                                        IconButton(onClick = {
                                            val d: Display = windowManager
                                                .defaultDisplay
                                            val p = Point()
                                            d.getSize(p)
                                            val width: Int = p.x
                                            val height: Int = p.y
                                            val ratio = Rational(width, height)
                                            val pipBuilder = PictureInPictureParams.Builder()
                                            pipBuilder.setAspectRatio(ratio).build()
                                            enterPictureInPictureMode(pipBuilder.build())
                                        }) {
                                            Icon(Icons.Default.PictureInPicture, null)
                                        }
                                    }
                                )
                            }
                        }
                    },
                    floatingActionButton = {
                        BoxWithConstraints {
                            if (maxWidth > 230.dp) {
                                ExtendedFloatingActionButton(onClick = {
                                    scope.launch {
                                        val df = DecimalFormat("#")
                                        df.roundingMode = RoundingMode.CEILING
                                        repeat(df.format(execSliderPosition).toInt()) {
                                            delay(df.format(delaySliderPosition).toInt() * 1000L)
                                            packageModel.value?.let { it1 ->
                                                reductionNotificationUtils.createTestNotification(
                                                    smallIcon,
                                                    largeIcon,
                                                    picture,
                                                    it1,
                                                    channelId.value.text,
                                                    title.value.text,
                                                    subtitle.value.text,
                                                    content.value.text,
                                                    buttons,
                                                    applicationContext
                                                )
                                            }
                                        }
                                    }
                                    sharedPreferenceUtils.edit.apply {
                                        putInt("test_rule_package_id", packageModel.value!!.id)
                                        putString(
                                            "test_rule_title",
                                            title.value.text
                                        )
                                        putString(
                                            "test_rule_subtitle",
                                            subtitle.value.text
                                        )
                                        putString(
                                            "test_rule_content",
                                            content.value.text
                                        )
                                        putStringSet(
                                            "test_rule_content_buttons",
                                            buttons.toSet()
                                        )
                                        apply()
                                    }
                                }) {
                                    Icon(Icons.Default.Done, contentDescription = null)
                                    Spacer(Modifier.width(16.dp))
                                    Text(stringResource(R.string.send))
                                }
                            }
                        }
                    }
                ) { paddingValues ->
                    BoxWithConstraints {
                        if (maxWidth > 230.dp) {
                            Box(
                                Modifier
                                    .padding(paddingValues)
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Column(
                                    Modifier
                                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                                ) {
                                    Card(
                                        shape = RoundedCornerShape(25.dp)
                                    ) {
                                        NotificationSimple(
                                            title.value.text,
                                            subtitle.value.text,
                                            content.value.text,
                                            buttons,
                                            smallIcon,
                                            {
                                                smallIcon?.delete()
                                                smallIcon = null
                                                registerForActivityResultSmallIcon.launch(
                                                    Intent(
                                                        Intent.ACTION_OPEN_DOCUMENT
                                                    ).apply {
                                                        type = "image/*"
                                                    })
                                            },
                                            picture,
                                            {
                                                picture?.delete()
                                                picture = null
                                                registerForActivityResultPicture.launch(
                                                    Intent(
                                                        Intent.ACTION_OPEN_DOCUMENT
                                                    ).apply {
                                                        type = "image/*"
                                                    })
                                            },
                                            largeIcon,
                                            {
                                                largeIcon?.delete()
                                                largeIcon = null
                                                registerForActivityResultLargeIcon.launch(
                                                    Intent(
                                                        Intent.ACTION_OPEN_DOCUMENT
                                                    ).apply {
                                                        type = "image/*"
                                                    })
                                            },
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))
                                    HorizontalDivider()
                                    Spacer(modifier = Modifier.height(16.dp))

                                    // 选择应用
                                    ExposedDropdownMenuBox(
                                        expanded = expandedPackage,
                                        onExpandedChange = {
                                            expandedPackage = !expandedPackage
                                        },
                                    ) {
                                        OutlinedTextFieldRounded(
                                            value = name,
                                            onValueChange = {
                                                name = it
                                            },
                                            label = { Text(stringResource(R.string.select_apps)) },
                                            shape = RoundedCornerShape(25.dp),
                                            modifier = Modifier
                                                .menuAnchor()
                                                .fillMaxWidth()
                                                .weight(1f),
                                            trailingIcon = {
                                                ExposedDropdownMenuDefaults.TrailingIcon(
                                                    expanded = expandedPackage
                                                )
                                            },
                                        )
                                        ExposedDropdownMenu(
                                            expanded = expandedPackage,
                                            onDismissRequest = {
                                                expandedPackage = false
                                            },
                                            Modifier.fillMaxWidth()
                                        ) {
                                            packageModels.filter {
                                                it.buildName().contains(name.text)
                                            }.forEach { model ->
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(model.buildName())
                                                    },
                                                    onClick = {
                                                        packageModel.value = model
                                                        name = name.copy(model.buildName())
                                                        if (model.channels.isNotEmpty()) {
                                                            channelIds.clear()
                                                            channelIds.addAll(model.channels.split(", "))
                                                        }
                                                        expandedPackage = false
                                                    },
                                                )
                                            }
                                        }
                                    }

                                    OutlinedTextFieldRounded(value = title.value,
                                        onValueChange = { title.value = it },
                                        trailingIcon = {
                                            if (title.value.text.isNotEmpty()) {
                                                IconButton(onClick = {
                                                    title.value = title.value.copy("")
                                                }) {
                                                    Icon(
                                                        Icons.Default.Clear,
                                                        contentDescription = ""
                                                    )
                                                }
                                            }
                                        },
                                        label = { Text(stringResource(R.string.title)) })

                                    OutlinedTextFieldRounded(value = subtitle.value,
                                        onValueChange = { subtitle.value = it },
                                        trailingIcon = {
                                            if (subtitle.value.text.isNotEmpty()) {
                                                IconButton(onClick = {
                                                    subtitle.value = subtitle.value.copy("")
                                                }) {
                                                    Icon(
                                                        Icons.Default.Clear,
                                                        contentDescription = ""
                                                    )
                                                }
                                            }
                                        },
                                        label = { Text(stringResource(R.string.subtitle)) })

                                    OutlinedTextFieldRounded(value = content.value,
                                        modifier = Modifier
                                            .fillMaxWidth(),
                                        trailingIcon = {
                                            if (content.value.text.isNotEmpty()) {
                                                IconButton(onClick = {
                                                    content.value = content.value.copy("")
                                                }) {
                                                    Icon(
                                                        Icons.Default.Clear,
                                                        contentDescription = ""
                                                    )
                                                }
                                            }
                                        },
                                        onValueChange = { content.value = it },
                                        label = { Text(stringResource(R.string.content)) })

                                    // 选择通知渠道
                                    ExposedDropdownMenuBox(
                                        expanded = expandedChannelId,
                                        onExpandedChange = {
                                            expandedChannelId = !expandedChannelId
                                        },
                                    ) {
                                        OutlinedTextFieldRounded(
                                            value = channelId.value,
                                            onValueChange = {
                                                channelId.value = it
                                            },
                                            label = { Text(stringResource(R.string.notification_channel)) },
                                            modifier = Modifier
                                                .menuAnchor()
                                                .fillMaxWidth()
                                                .weight(1f),
                                            trailingIcon = {
                                                ExposedDropdownMenuDefaults.TrailingIcon(
                                                    expanded = expandedChannelId
                                                )
                                            },
                                        )
                                        ExposedDropdownMenu(
                                            expanded = expandedChannelId,
                                            onDismissRequest = {
                                                expandedChannelId = false
                                            },
                                            Modifier
                                                .fillMaxWidth()
                                        ) {
                                            channelIds.forEach { channel ->
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(channel)
                                                    },
                                                    onClick = {
                                                        channelId.value =
                                                            channelId.value.copy(channel)
                                                        expandedChannelId = false
                                                    },
                                                )
                                            }
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedTextFieldRounded(value = button.value,
                                            modifier = Modifier.weight(1f),
                                            singleLine = true,
                                            onValueChange = { button.value = it },
                                            trailingIcon = {
                                                if (button.value.text.isNotEmpty()) {
                                                    IconButton(onClick = {
                                                        button.value = button.value.copy("")
                                                    }) {
                                                        Icon(
                                                            Icons.Default.Clear,
                                                            contentDescription = ""
                                                        )
                                                    }
                                                }
                                            },
                                            label = { Text(stringResource(R.string.button)) })
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Button(onClick = {
                                            buttons.add(button.value.text)
                                            button.value = button.value.copy("")
                                        }) {
                                            Text(stringResource(R.string.add))
                                        }
                                    }
                                    FlowRow {
                                        for (action in buttons) {
                                            AssistChip(
                                                onClick = {
                                                    buttons.remove(action)
                                                },
                                                label = { Text(action) },
                                                modifier = Modifier.padding(horizontal = 4.dp),
                                                shape = RoundedCornerShape(25.dp),
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Column {
                                        Text(text = stringResource(id = R.string.run_count_text))
                                        Slider(
                                            modifier = Modifier.semantics {
                                                contentDescription = "Localized Description"
                                            },
                                            value = execSliderPosition,
                                            onValueChange = { execSliderPosition = it },
                                            valueRange = 1f..10f,
                                            onValueChangeFinished = {
                                            },
                                            steps = 10
                                        )
                                    }
                                    Column {
                                        Text(text = stringResource(id = R.string.delay_run_text))
                                        Slider(
                                            modifier = Modifier.semantics {
                                                contentDescription = "Localized Description"
                                            },
                                            value = delaySliderPosition,
                                            onValueChange = { delaySliderPosition = it },
                                            valueRange = 0f..15f,
                                            onValueChangeFinished = {
                                            },
                                            steps = 15
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(80.dp))
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_baseline_view_in_ar),
                                    contentDescription = null,
                                    modifier = Modifier.size(64.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}