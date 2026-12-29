package top.webb_l.notificationfilter.offline.ui.activity.local.rules.action

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DesignServices
import androidx.compose.material3.AssistChip
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.sharedPreferenceUtils
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.model.rules.actions.configs.RuleBarrageActionConfigModel
import top.webb_l.notificationfilter.offline.ui.activity.ColorPickerActivity
import top.webb_l.notificationfilter.offline.ui.component.CounterOutlinedTextField
import top.webb_l.notificationfilter.offline.ui.component.RuleActionTestNotifications
import top.webb_l.notificationfilter.offline.ui.theme.NotificationFilterTheme
import top.webb_l.notificationfilter.offline.ui.theme.Typography
import top.webb_l.notificationfilter.offline.utils.rule.action.RuleBarrageActionUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleBarrageActionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleBarrageActionPage(
    config: String?,
    variables: MutableMap<String, String>,
    onBack: (json: String) -> Unit
) {
    val context = LocalContext.current

    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var moreSettings by remember {
        mutableStateOf(
            sharedPreferenceUtils.shared.getBoolean(
                "barrage_notification_action_show_status",
                false
            )
        )
    }

    val viewModel = RuleBarrageActionViewModel()
    viewModel.bind(config)
    BackHandler {
        onBack(viewModel.toJson())
    }


//    if (ruleBarrage.style.fontStyle.isNotEmpty()) {
//        viewModel.displayTextStyle.clear()
//        viewModel.displayTextStyle.addAll(ruleBarrage.style.fontStyle.map {
//            BarrageFontConfigViewModel(
//                it.displayType,
//            ).apply {
//                setSize(it.size.toFloat())
//                setTypes(it.types)
//                setStartColor(it.startColor)
//                setEndColor(it.endColor)
//                setWeight(it.weight.toFloat())
//            }
//        })
//    }


    val colorPicker =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            val intent = it.data ?: return@rememberLauncherForActivityResult
            val color = "#${intent.getStringExtra("color") ?: ""}"
            when (it.resultCode) {
                10 -> viewModel.displayTextStyle.forEach { style ->
                    if (style.typeIndex == 1) {
                        style.setStartColor(color)
                        return@forEach
                    }
                }

                11 -> viewModel.displayTextStyle.forEach { style ->
                    if (style.typeIndex == 1) {
                        style.setEndColor(color)
                        return@forEach
                    }
                }

                20 -> viewModel.displayTextStyle.forEach { style ->
                    if (style.typeIndex == 2) {
                        style.setStartColor(color)
                        return@forEach
                    }
                }

                21 -> viewModel.displayTextStyle.forEach { style ->
                    if (style.typeIndex == 2) {
                        style.setEndColor(color)
                        return@forEach
                    }
                }

                30 -> viewModel.displayTextStyle.forEach { style ->
                    if (style.typeIndex == 3) {
                        style.setStartColor(color)
                        return@forEach
                    }
                }

                31 -> viewModel.displayTextStyle.forEach { style ->
                    if (style.typeIndex == 3) {
                        style.setEndColor(color)
                        return@forEach
                    }
                }

                40 -> viewModel.updateBackgroundColor(color)
            }
        }

    val type by viewModel.type.collectAsState()
    val title by viewModel.title.collectAsState()
    val subtitle by viewModel.subtitle.collectAsState()
    val content by viewModel.content.collectAsState()
    val backgroundColor by viewModel.backgroundColor.collectAsState()


    val barrageActionUtils by lazy { RuleBarrageActionUtils(context) }
    val scope = rememberCoroutineScope()
    var notificationDialogStatus by remember { mutableStateOf(false) }
    NotificationFilterTheme {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    scrollBehavior = scrollBehavior,
                    title = { Text(stringResource(R.string.barrage_notification)) },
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
                        Switch(checked = moreSettings, onCheckedChange = {
                            moreSettings = it
                            sharedPreferenceUtils.edit.putBoolean(
                                "barrage_notification_action_show_status",
                                it
                            ).apply()
                        })
                    },
                    floatingActionButton = {
                        ExtendedFloatingActionButton(
                            onClick = {
                                notificationDialogStatus = true
                            },
                            elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation(),
                            icon = { Icon(Icons.AutoMirrored.Filled.Send, null) },
                            text = { Text(stringResource(R.string.test_action)) })
                    }
                )
            }
        ) {
            LazyColumn(
                Modifier
                    .padding(it)
                    .padding(horizontal = 16.dp)
            ) {
                // 显示方式
                item {
                    OutlinedCard(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(0),
                        border = BorderStroke(width = 0.dp, color = Color.Transparent)
                    ) {
                        BarragePageDisplayType(
                            type,
                            backgroundColor,
                            viewModel.displayType,
                            viewModel.displayTextStyle,
                            setDisplayType = { type ->
                                viewModel.updateType(type)
                            },
                        )
                    }
                }

                // 显示模式
                item {
                    val speed by viewModel.speed.collectAsState()
                    val time by viewModel.time.collectAsState()
                    val mode by viewModel.position.collectAsState()

                    BarrageDisplayMode(
                        barrageSpeed = speed,
                        barrageTime = time,
                        displayMode = mode,
                        updateDisplayMode = {
                            viewModel.updatePosition(it)
                        },
                        updateBarrageSpeed = {
                            viewModel.updateSpeed(it)
                        },
                        updateBarrageTime = {
                            viewModel.updateTime(it)
                        })
                }

                // 设置显示的数据
                item {
                    BarragePageDisplaySetType(setDisplayTextType = { type ->
                        if (viewModel.displayType.contains(type)) {
                            viewModel.displayType.remove(type)
                            if (type != 0) {
                                viewModel.displayTextStyle.removeAll(viewModel.displayTextStyle.filter { style -> style.typeIndex == type })
                            }
                        } else {
                            viewModel.displayType.add(type)
                            when (type) {
                                1 -> {
                                    viewModel.displayTextStyle.add(
                                        BarrageFontConfigViewModel(
                                            type
                                        ).apply {
                                            setSize(Typography.titleMedium.fontSize.value)
                                            val color = Typography.titleMedium.color
                                            setStartColor(
                                                String.format(
                                                    "#%06X",
                                                    color.toArgb()
                                                )
                                            )
                                            setEndColor(startColor.value)
                                        })
                                }

                                2 -> {
                                    viewModel.displayTextStyle.add(
                                        BarrageFontConfigViewModel(
                                            type
                                        ).apply {
                                            setSize(Typography.bodySmall.fontSize.value)
                                            val color = Typography.bodySmall.color
                                            setStartColor(
                                                String.format(
                                                    "#%06X",
                                                    color.toArgb()
                                                )
                                            )
                                            setEndColor(startColor.value)
                                        })
                                }

                                3 -> {
                                    viewModel.displayTextStyle.add(
                                        BarrageFontConfigViewModel(
                                            type
                                        ).apply {
                                            setSize(Typography.bodyMedium.fontSize.value)
                                            val color = Typography.bodyMedium.color
                                            setStartColor(
                                                String.format(
                                                    "#%06X",
                                                    color.toArgb()
                                                )
                                            )
                                            setEndColor(startColor.value)
                                        })
                                }

                                else -> {}
                            }
                        }
                    }, viewModel.displayType)
                }

                // 设置显示内容
                item {
                    if (!moreSettings) return@item
                    Column {
                        Text(stringResource(R.string.barrage_display_text))

                        Spacer(Modifier.height(8.dp))

                        if (viewModel.displayType.contains(1)) {
                            CounterOutlinedTextField(
                                value = title,
                                labelText = stringResource(R.string.title),
                                maxLength = 100,
                                updateValue = {
                                    viewModel.updateTitle(it)
                                },
                                leadingIcon = Icons.Default.DesignServices,
                                shortcutMenu = variables
                            )
                        }
                        Spacer(Modifier.height((if (viewModel.displayType.size > 2) 16 else 0).dp))

                        if (viewModel.displayType.contains(2)) {
                            CounterOutlinedTextField(
                                value = subtitle,
                                labelText = stringResource(R.string.subtitle),
                                maxLength = 50,
                                updateValue = {
                                    viewModel.updateSubTitle(it)
                                },
                                leadingIcon = Icons.Default.DesignServices,
                                shortcutMenu = variables
                            )
                        }
                        Spacer(Modifier.height((if (viewModel.displayType.size > 2) 16 else 0).dp))

                        if (viewModel.displayType.contains(3)) {
                            CounterOutlinedTextField(
                                value = content,
                                labelText = stringResource(R.string.content),
                                maxLength = 200,
                                updateValue = {
                                    viewModel.updateContent(it)
                                },
                                leadingIcon = Icons.Default.DesignServices,
                                shortcutMenu = variables
                            )
                        }

                    }
                }

                // 字体样式
                item {
                    if (!moreSettings) return@item
                    Column {
                        for (BarrageFontConfigViewModel in viewModel.displayTextStyle.sortedBy { style -> style.typeIndex }) {
                            Column {
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    when (BarrageFontConfigViewModel.typeIndex) {
                                        1 -> stringResource(R.string.barrage_title_style)
                                        2 -> stringResource(R.string.barrage_subtitle_style)
                                        3 -> stringResource(R.string.barrage_content_style)
                                        else -> ""
                                    }, style = Typography.titleMedium
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    stringResource(
                                        R.string.barrage_font_size,
                                        BarrageFontConfigViewModel.size.collectAsState().value.toInt()
                                    )
                                )
                                Slider(
                                    modifier = Modifier.semantics {
                                        contentDescription = "Localized Description"
                                    },
                                    value = BarrageFontConfigViewModel.size.collectAsState().value,
                                    onValueChange = { BarrageFontConfigViewModel.setSize(it) },
                                    valueRange = 10f..50f,
                                    onValueChangeFinished = {},
                                )
                                Text(stringResource(R.string.barrage_font_bold_text))
                                Slider(
                                    modifier = Modifier.semantics {
                                        contentDescription = "Localized Description"
                                    },
                                    value = BarrageFontConfigViewModel.weight.collectAsState().value,
                                    onValueChange = {
                                        BarrageFontConfigViewModel.setWeight(it)
                                    },
                                    valueRange = 0f..3f,
                                    steps = 1,
                                    onValueChangeFinished = {},
                                )

                                Text(stringResource(R.string.barrage_font_type_text))
                                val textType =
                                    BarrageFontConfigViewModel.types.collectAsState().value
                                Row {
                                    listOf(
                                        stringResource(R.string.barrage_text_shadow),
                                        stringResource(R.string.barrage_text_gradient)
                                    ).forEachIndexed { index, item ->
                                        AssistChip(
                                            onClick = {
                                                val tempList =
                                                    BarrageFontConfigViewModel.types.value.toMutableList()
                                                if (tempList.contains(index)) {
                                                    tempList.remove(index)
                                                } else {
                                                    tempList.add(index)
                                                }
                                                BarrageFontConfigViewModel.setTypes(tempList)
                                            },
                                            label = { Text(item) },
                                            modifier = Modifier.padding(horizontal = 4.dp),
                                            shape = RoundedCornerShape(25.dp),
                                            leadingIcon = {
                                                if (textType.contains(index)) {
                                                    Icon(
                                                        Icons.Default.CheckCircle,
                                                        contentDescription = null
                                                    )
                                                }
                                            }
                                        )
                                    }
                                }

                                val startColor =
                                    BarrageFontConfigViewModel.startColor.collectAsState().value
                                val endColor =
                                    BarrageFontConfigViewModel.endColor.collectAsState().value
                                val startEndColor = listOf(
                                    startColor,
                                    endColor
                                )
                                Text(stringResource(R.string.barrage_font_color_text))
                                Row {
                                    AssistChip(
                                        onClick = {
                                            colorPicker.launch(
                                                Intent(
                                                    context,
                                                    ColorPickerActivity::class.java
                                                ).apply {
                                                    putExtra(
                                                        "colorHex",
                                                        startEndColor[0]
                                                    )
                                                    putExtra(
                                                        "resultCode",
                                                        BarrageFontConfigViewModel.typeIndex * 10
                                                    )
                                                })
                                        },
                                        label = {
                                            Text(
                                                if (textType.contains(1))
                                                    stringResource(R.string.barrage_start_color)
                                                else
                                                    stringResource(R.string.select_color),
                                                color = Color(startColor.toColorInt())
                                            )
                                        },
                                        modifier = Modifier.padding(horizontal = 4.dp),
                                        shape = RoundedCornerShape(25.dp),
                                    )
                                    if (textType.contains(1)) {
                                        AssistChip(
                                            onClick = {
                                                colorPicker.launch(
                                                    Intent(
                                                        context,
                                                        ColorPickerActivity::class.java
                                                    ).apply {
                                                        putExtra(
                                                            "colorHex",
                                                            startEndColor[1]
                                                        )
                                                        putExtra(
                                                            "resultCode",
                                                            (BarrageFontConfigViewModel.typeIndex * 10) + 1
                                                        )
                                                    })
                                            },
                                            label = {
                                                Text(
                                                    stringResource(R.string.barrage_end_color),
                                                    color = Color(endColor.toColorInt())
                                                )
                                            },
                                            modifier = Modifier.padding(horizontal = 4.dp),
                                            shape = RoundedCornerShape(25.dp),
                                        )
                                    }
                                }

                            }
                        }
                    }
                }

                // 背景样式
                item {
                    if (!moreSettings) return@item
                    Text(stringResource(R.string.barrage_background_style))
                    Row {
                        AssistChip(
                            onClick = {
                                colorPicker.launch(
                                    Intent(
                                        context,
                                        ColorPickerActivity::class.java
                                    ).apply {
                                        putExtra("colorHex", backgroundColor)
                                        putExtra(
                                            "resultCode",
                                            40
                                        )
                                    })
                            },
                            label = {
                                Text(
                                    stringResource(R.string.barrage_background_color),
                                    color = Color(backgroundColor.toColorInt())
                                )
                            },
                            modifier = Modifier.padding(horizontal = 4.dp),
                            shape = RoundedCornerShape(25.dp),
                        )
                    }
                }
            }

            if (notificationDialogStatus) {
                RuleActionTestNotifications { status, data ->
                    notificationDialogStatus = status
                    if (data == null) return@RuleActionTestNotifications

                    scope.launch {
                        barrageActionUtils.execView(
                            barrage = viewModel.toData(),
                            packageName = data.packageName,
                            titleOutput = data.title,
                            subtitleOutput = data.subtitle,
                            contentOutput = data.content
                        )
                    }
                }
            }
        }
    }
}

data class BarrageFontConfigViewModel(val typeIndex: Int) : ViewModel() {
    private val _size = MutableStateFlow(0F)
    val size = _size.asStateFlow()

    fun setSize(value: Float) {
        _size.value = value
    }

    private val _weight = MutableStateFlow(0F)
    val weight = _weight.asStateFlow()

    fun setWeight(value: Float) {
        _weight.value = value
    }

    private val _types = MutableStateFlow(listOf<Int>())
    val types = _types.asStateFlow()

    fun setTypes(value: List<Int>) {
        _types.value = value
    }

    private val _startColor = MutableStateFlow("")
    val startColor = _startColor.asStateFlow()

    fun setStartColor(value: String) {
        _startColor.value = value
    }

    private val _endColor = MutableStateFlow("")
    val endColor = _endColor.asStateFlow()

    fun setEndColor(value: String) {
        _endColor.value = value
    }

    fun toData() = RuleBarrageActionConfigModel.RuleBarrageStyle.RuleBarrageFontStyle(
        typeIndex,
        size.value.toInt(),
        weight.value.toInt(),
        types.value,
        startColor.value,
        endColor.value
    )
}

data class BarrageFontConfig(
    val typeIndex: Int,
    val size: Float,
    val weight: Int,
    val types: List<Int>,
    val startColor: String,
    val endColor: String,
)

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun BarragePageDisplayType(
    displayType: Int,
    backgroundColor: String,
    displayTextType: SnapshotStateList<Int>,
    displayTextStyle: SnapshotStateList<BarrageFontConfigViewModel>,
    setDisplayType: (Int) -> Unit,
) {
    Spacer(Modifier.height(16.dp))
    Text(stringResource(R.string.barrage_display_type))

    Spacer(Modifier.height(8.dp))
    FlowRow {
        Box(
            Modifier
                .clip(RoundedCornerShape(25.dp))
                .clickable { setDisplayType(0) }) {
            BarrageStyle1(
                displayType,
                backgroundColor,
                displayTextType,
                displayTextStyle.map { style ->
                    style.toData()
                })
        }
        Spacer(Modifier.width(16.dp))
        Box(
            Modifier
                .clip(RoundedCornerShape(25.dp))
                .clickable { setDisplayType(1) }) {
            BarrageStyle2(
                displayType,
                backgroundColor,
                displayTextType,
                displayTextStyle.map { style ->
                    style.toData()
                })
        }
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun BarragePageDisplaySetType(
    setDisplayTextType: (Int) -> Unit,
    displayTextType: SnapshotStateList<Int>
) {
    Spacer(Modifier.height(8.dp))
    Text(stringResource(R.string.barrage_display_text_type))

    FlowRow {
        listOf(
            stringResource(R.string.app_info),
            stringResource(R.string.title),
            stringResource(R.string.subtitle),
            stringResource(R.string.content)
        ).forEachIndexed { index, item ->
            AssistChip(
                onClick = { setDisplayTextType(index) },
                label = { Text(item) },
                modifier = Modifier.padding(horizontal = 4.dp),
                shape = RoundedCornerShape(25.dp),
                leadingIcon = {
                    if (displayTextType.contains(index)) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                    }
                }
            )
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun BarrageDisplayMode(
    barrageSpeed: Float,
    barrageTime: Float,
    displayMode: Int,
    updateDisplayMode: (Int) -> Unit,
    updateBarrageSpeed: (Float) -> Unit,
    updateBarrageTime: (Float) -> Unit
) {
    Column {
        Spacer(Modifier.height(32.dp))
        Text(stringResource(R.string.display_method_text))
        FlowRow {
            listOf(
                stringResource(R.string.scroll),
                stringResource(R.string.fixed_top),
                stringResource(R.string.fixed_bottom)
            ).forEachIndexed { index, item ->
                AssistChip(
                    onClick = { updateDisplayMode(index) },
                    label = { Text(item) },
                    modifier = Modifier.padding(horizontal = 4.dp),
                    shape = RoundedCornerShape(25.dp),
                    leadingIcon = {
                        if (displayMode == index) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null)
                        }
                    }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        if (displayMode == 0) {
            Text(stringResource(R.string.barrage_rolling_speed, barrageSpeed.toInt()))
            Slider(
                modifier = Modifier.semantics {
                    contentDescription = "Localized Description"
                },
                value = barrageSpeed,
                onValueChange = updateBarrageSpeed,
                valueRange = 3f..20f,
                onValueChangeFinished = {},
            )
        } else {
            Text(stringResource(R.string.barrage_fixed_time, barrageTime.toInt()))
            Slider(
                modifier = Modifier.semantics {
                    contentDescription = "Localized Description"
                },
                value = barrageTime,
                onValueChange = updateBarrageTime,
                valueRange = 2f..15f,
                onValueChangeFinished = {},
            )
        }
    }
}

/**
 * 弹幕样式1
 */
@Composable
fun BarrageStyle1(
    displayType: Int,
    backgroundColor: String,
    displayTextType: List<Int>,
    displayTextStyle: List<RuleBarrageActionConfigModel.RuleBarrageStyle.RuleBarrageFontStyle>
) {
    Card(
        shape = RoundedCornerShape(25.dp),
        colors = CardDefaults.cardColors(containerColor = Color(backgroundColor.toColorInt())),
        border = (if (displayType == 0) BorderStroke(1.dp, colorScheme.primary) else null)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            if (displayTextType.contains(0)) {
                Icon(Icons.Default.AccountCircle, contentDescription = null, Modifier.size(24.dp))
                Spacer(Modifier.width((if (displayTextType.size > 1) 8 else 0).dp))
            }
            Column {
                if (displayTextType.contains(1)) {
                    val titleStyle = displayTextStyle.filter { style -> style.displayType == 1 }[0]
                    val startColor = Color(titleStyle.startColor.toColorInt())
                    val endColor = Color(titleStyle.endColor.toColorInt())
                    Text(
                        stringResource(R.string.test_title),
                        color = startColor,
                        style = Typography.titleMedium.copy(
                            fontSize = (titleStyle.size).sp,
                            fontWeight = FontWeight(listOf(100, 400, 800, 1000)[titleStyle.weight]),
                            shadow = if (titleStyle.types.contains(0))
                                Shadow(
                                    color = startColor,
                                    offset = Offset(2f, 2f),
                                    blurRadius = 1f
                                ) else null,
                            brush = if (titleStyle.types.contains(1))
                                Brush.linearGradient(listOf(startColor, endColor))
                            else null
                        )
                    )
                }
                if (displayTextType.contains(2)) {
                    val subtitleStyle =
                        displayTextStyle.filter { style -> style.displayType == 2 }[0]
                    val startColor = Color(subtitleStyle.startColor.toColorInt())
                    val endColor = Color(subtitleStyle.endColor.toColorInt())
                    Spacer(Modifier.height((if (displayTextType.size > 2) 4 else 0).dp))
                    Text(
                        stringResource(R.string.test_subtitle),
                        color = startColor,
                        style = Typography.bodySmall.copy(
                            fontSize = (subtitleStyle.size).sp,
                            fontWeight = FontWeight(
                                listOf(
                                    100,
                                    400,
                                    800,
                                    1000
                                )[subtitleStyle.weight]
                            ),
                            shadow = if (subtitleStyle.types.contains(0))
                                Shadow(
                                    color = startColor,
                                    offset = Offset(2f, 2f),
                                    blurRadius = 1f
                                ) else null,
                            brush = if (subtitleStyle.types.contains(1))
                                Brush.linearGradient(listOf(startColor, endColor))
                            else null
                        )
                    )
                }
                if (displayTextType.contains(3)) {
                    val contentStyle =
                        displayTextStyle.filter { style -> style.displayType == 3 }[0]
                    val startColor =
                        Color(contentStyle.startColor.toColorInt())
                    val endColor = Color(contentStyle.endColor.toColorInt())
                    Spacer(Modifier.height((if (displayTextType.size > 2) 8 else 0).dp))
                    Text(
                        stringResource(R.string.test_content),
                        color = startColor,
                        style = Typography.bodyMedium.copy(
                            fontSize = (contentStyle.size).sp,
                            fontWeight = FontWeight(
                                listOf(
                                    100,
                                    400,
                                    800,
                                    1000
                                )[contentStyle.weight]
                            ),
                            shadow = if (contentStyle.types.contains(0))
                                Shadow(
                                    color = startColor,
                                    offset = Offset(2f, 2f),
                                    blurRadius = 1f
                                ) else null,
                            brush = if (contentStyle.types.contains(1))
                                Brush.linearGradient(listOf(startColor, endColor))
                            else null
                        )
                    )
                }
            }
        }
    }
}

/**
 * 弹幕样式2
 */
@Composable
fun BarrageStyle2(
    displayType: Int,
    backgroundColor: String,
    displayTextType: List<Int>,
    displayTextStyle: List<RuleBarrageActionConfigModel.RuleBarrageStyle.RuleBarrageFontStyle>
) {
    Card(
        shape = RoundedCornerShape(25.dp),
        colors = CardDefaults.cardColors(containerColor = Color(backgroundColor.toColorInt())),
        border = (if (displayType == 1) BorderStroke(1.dp, colorScheme.primary) else null)
    ) {
        Column(Modifier.padding(16.dp)) {
            if (displayTextType.contains(0)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.AccountCircle,
                        contentDescription = null,
                        Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.application_name), style = Typography.bodySmall)
                }
                Spacer(Modifier.height((if (displayTextType.size > 1) 8 else 0).dp))
            }
            Column {
                if (displayTextType.contains(1)) {
                    val titleStyle = displayTextStyle.filter { style -> style.displayType == 1 }[0]
                    val startColor = Color(titleStyle.startColor.toColorInt())
                    val endColor = Color(titleStyle.endColor.toColorInt())
                    Text(
                        stringResource(R.string.test_title),
                        color = startColor,
                        style = Typography.titleMedium.copy(
                            fontSize = (titleStyle.size).sp,
                            fontWeight = FontWeight(listOf(100, 400, 800, 1000)[titleStyle.weight]),
                            shadow = if (titleStyle.types.contains(0))
                                Shadow(
                                    color = startColor,
                                    offset = Offset(2f, 2f),
                                    blurRadius = 1f
                                ) else null,
                            brush = if (titleStyle.types.contains(1))
                                Brush.linearGradient(listOf(startColor, endColor))
                            else null
                        )
                    )
                }
                if (displayTextType.contains(2)) {
                    val subtitleStyle =
                        displayTextStyle.filter { style -> style.displayType == 2 }[0]
                    val startColor = Color(subtitleStyle.startColor.toColorInt())
                    val endColor = Color(subtitleStyle.endColor.toColorInt())
                    Spacer(Modifier.height((if (displayTextType.size > 2) 4 else 0).dp))
                    Text(
                        stringResource(R.string.test_subtitle),
                        color = startColor,
                        style = Typography.bodySmall.copy(
                            fontSize = (subtitleStyle.size).sp,
                            fontWeight = FontWeight(
                                listOf(
                                    100,
                                    400,
                                    800,
                                    1000
                                )[subtitleStyle.weight]
                            ),
                            shadow = if (subtitleStyle.types.contains(0))
                                Shadow(
                                    color = startColor,
                                    offset = Offset(2f, 2f),
                                    blurRadius = 1f
                                ) else null,
                            brush = if (subtitleStyle.types.contains(1))
                                Brush.linearGradient(listOf(startColor, endColor))
                            else null
                        )
                    )
                }
                if (displayTextType.contains(3)) {
                    val contentStyle =
                        displayTextStyle.filter { style -> style.displayType == 3 }[0]
                    val startColor = Color(contentStyle.startColor.toColorInt())
                    val endColor = Color(contentStyle.endColor.toColorInt())
                    Spacer(Modifier.height((if (displayTextType.size > 2) 8 else 0).dp))
                    Text(
                        stringResource(R.string.test_content),
                        color = startColor,
                        style = Typography.bodyMedium.copy(
                            fontSize = (contentStyle.size).sp,
                            fontWeight = FontWeight(
                                listOf(
                                    100,
                                    400,
                                    800,
                                    1000
                                )[contentStyle.weight]
                            ),
                            shadow = if (contentStyle.types.contains(0))
                                Shadow(
                                    color = startColor,
                                    offset = Offset(2f, 2f),
                                    blurRadius = 1f
                                ) else null,
                            brush = if (contentStyle.types.contains(1))
                                Brush.linearGradient(listOf(startColor, endColor))
                            else null
                        )
                    )
                }
            }
        }
    }
}


