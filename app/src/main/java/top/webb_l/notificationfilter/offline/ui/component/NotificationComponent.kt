package top.webb_l.notificationfilter.offline.ui.component

import android.content.Intent
import android.service.notification.StatusBarNotification
import android.view.ViewGroup
import android.widget.TextView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowRight
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedAssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleSimpleInfo
import top.webb_l.notificationfilter.offline.model.notifications.NotificationButtonModel
import top.webb_l.notificationfilter.offline.model.notifications.NotificationProgressModel
import top.webb_l.notificationfilter.offline.repository.local.NotificationRepository
import top.webb_l.notificationfilter.offline.repository.local.PackageRepository
import top.webb_l.notificationfilter.offline.service.FilterNotificationListenerService
import top.webb_l.notificationfilter.offline.service.FilterNotificationListenerService.Companion.notificationIntent
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.RuleEditActivity
import top.webb_l.notificationfilter.offline.ui.theme.Typography
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import java.io.File

data class NotificationBaseData(
    val id: Long,
    val title: String,
    val channelId: String,
    val subtitle: String,
    val content: String,
    val smallIcon: String,
    val largeIcon: String,
    val picture: String,
    val progress: NotificationProgressModel?,
    val createDate: String,
    val buttons: List<NotificationButtonModel>
)

@Composable
fun NotificationBase(notification: NotificationBaseData) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row {
            LocalImage(
                File(notification.smallIcon),
                contentDescription = null,
                Modifier.size(24.dp)
            )
            Spacer(Modifier.width(8.dp))
            // 内容区域
            Column(
                Modifier
                    .weight(1F)
            ) {
                if (notification.title.isNotEmpty()) {
                    Text(
                        notification.title,
                        style = Typography.titleMedium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (notification.subtitle.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text(notification.subtitle, style = Typography.bodySmall)
                }
                if (notification.content.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        notification.content,
                        style = Typography.bodyMedium,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                // 通知图片
                if (notification.picture.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    LocalImage(
                        File(notification.picture),
                        contentDescription = null,
                    )
                }
                // 进度条
                if (notification.progress != null && notification.progress.max > 0) {
                    val progressValue =
                        if (notification.progress.progress == 0)
                            0F
                        else
                            notification.progress.progress.toFloat() / notification.progress.max.toFloat()

                    val progress by remember { mutableFloatStateOf(progressValue) }
                    Spacer(Modifier.height(6.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (notification.progress.status) {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .semantics(mergeDescendants = true) {}
                                    .fillMaxWidth(),
                            )
                        } else {
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .semantics(mergeDescendants = true) {}
                                    .fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.width(8.dp))
            if (notification.largeIcon.isNotEmpty()) {
                LocalImage(
                    File(notification.largeIcon),
                    contentDescription = null,
                    Modifier.size(48.dp)
                )
            }
        }
        // 按钮
        InitNotificationButtons(notification)
    }
}

@Composable
fun NotificationSimple(
    title: String,
    subtitle: String,
    content: String,
    buttons: SnapshotStateList<String>,
    smallIcon: Any?,
    smallIconClick: () -> Unit,
    picture: Any?,
    pictureClick: () -> Unit,
    largeIcon: Any?,
    largeIconClick: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row {
            Box(
                Modifier
                    .size(24.dp)
                    .clickable { smallIconClick() }) {
                if (smallIcon == null) {
                    Icon(
                        Icons.Default.Image,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                LocalImage(
                    smallIcon,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.width(8.dp))
            // 内容区域
            Column(
                Modifier
                    .weight(1F)
            ) {
                Text(
                    title,
                    style = Typography.titleMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(subtitle, style = Typography.bodySmall)
                Spacer(Modifier.height(14.dp))
                Text(
                    content,
                    style = Typography.bodyMedium,
                )
            }

            Spacer(Modifier.width(8.dp))
            Box(
                Modifier
                    .size(54.dp)
                    .clickable { largeIconClick() }) {
                if (largeIcon == null) {
                    Icon(
                        Icons.Default.Image,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                LocalImage(
                    largeIcon,
                    contentDescription = null,
                )
            }
        }
// 通知图片
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxSize()
                .clickable { pictureClick() }) {
            if (picture == null) {
                Icon(
                    Icons.Default.Image,
                    contentDescription = null,
                    modifier = Modifier.size(130.dp)
                )
            }
            LocalImage(
                picture,
                contentDescription = null,
                Modifier.fillMaxSize()
            )
        }
        Row(Modifier.horizontalScroll(rememberScrollState(0))) {
            for (button in buttons) {
                AssistChip(
                    onClick = {},
                    label = { Text(button) },
                    modifier = Modifier.padding(horizontal = 4.dp),
                    shape = RoundedCornerShape(25.dp),
                )
            }
        }
    }
}

@Composable
fun InitNotificationButtons(notification: NotificationBaseData) {
    Row(Modifier.horizontalScroll(rememberScrollState(0))) {
        for (button in notification.buttons) {
            AssistChip(
                onClick = {
                    val statusBarNotification =
                        notificationIntent[notification.id]
                            ?: return@AssistChip
                    for (action in statusBarNotification.notification?.actions!!) {
                        if (action.title == button.title)
                            action.actionIntent.send()
                    }
                },
                enabled = notificationIntent.contains(notification.id),
                label = { Text(button.title) },
                border = null,
                leadingIcon = {
                    if (button.icon.isNotEmpty()) {
                        LocalImage(
                            File(button.icon),
                            contentDescription = "Localized description",
                            Modifier.size(AssistChipDefaults.IconSize)
                        )
                    }
                }
            )
        }
    }
}

data class NotificationCardData(
    val id: Long,
    val notificationId: Int,
    val packageSimple: PackageSimpleData,
    val notification: NotificationBaseData,
    val count: Int,
    val rules: List<RuleSimpleInfo.RuleSimple>,
    val source: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T : Any> NotificationCard(
    data: NotificationCardData,
    paging: LazyPagingItems<T>,
    bottomSheetScaffoldState: BottomSheetScaffoldState,
    packages: SnapshotStateList<Int>,
    notificationGroup: MutableState<Int>,
    notification: MutableState<NotificationCardData?>,
    onSearchChange: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Card(shape = RoundedCornerShape(25.dp)) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f)) {
                PackageSimple(data.packageSimple)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(data.notification.createDate, style = Typography.bodySmall)
        }
        OutlinedCard(
            Modifier.padding(horizontal = 16.dp),
            shape = RoundedCornerShape(25.dp),
            border = BorderStroke(0.dp, Color.Transparent)
        ) {
            Box(Modifier.clickable {
                scope.launch {
                    notification.value = data
                    bottomSheetScaffoldState.bottomSheetState.expand()
                }
            }) {
                NotificationBase(data.notification)
            }
        }
        Row(Modifier.padding(16.dp)) {
            Row(
                Modifier
                    .weight(1F)
                    .horizontalScroll(rememberScrollState(0))
                    .padding(start = 4.dp)
            ) {
                for (rule in data.rules) {
                    ElevatedAssistChip(
                        onClick = {
                            context.startActivity(
                                Intent(
                                    context,
                                    RuleEditActivity::class.java
                                ).apply {
                                    putExtra("type", 2)
                                    putExtra("rUid", rule.rUid)
                                })
                        },
                        label = { Text(rule.name) },
                        shape = RoundedCornerShape(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
            }
            Spacer(Modifier.width(8.dp))
            if (data.count > 0) {
                Button(onClick = {
                    when (notificationGroup.value) {
                        1, 2, 3, 4, 5 -> {
                            notificationGroup.value = 0
                            onSearchChange(
                                when (notificationGroup.value) {
                                    1 -> data.notification.title
                                    2 -> data.notification.subtitle
                                    3 -> data.notification.content
                                    5 -> data.notification.channelId
                                    else -> data.notification.title
                                }
                            )
                        }

                        6 -> notificationGroup.value = 1
                    }
                    if (!packages.contains(data.packageSimple.id)) {
                        packages.add(data.packageSimple.id)
                    }
                    paging.refresh()
                }) {
                    Text("${data.count}")
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowRight,
                        contentDescription = stringResource(R.string.more)
                    )
                }
            }
        }
    }
}

data class RuleActionTestNotificationData(
    val key: String,
    val isOngoing: Boolean,
    val title: String,
    val subtitle: String,
    val content: String,
    val packageName: String,
    val statusBarNotification: StatusBarNotification
)

@Composable
fun RuleActionTestNotificationCard(notification: RuleActionTestNotificationData) {
    val applicationUtils = ApplicationUtils(LocalContext.current, notification.packageName)
    Column(
        Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LocalImage(
                applicationUtils.getLogo(),
                contentDescription = null,
                Modifier.size(24.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(applicationUtils.getName().toString())
        }
        if (notification.title.isNotEmpty()) {
            Text(
                notification.title,
                style = Typography.titleMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (notification.subtitle.isNotEmpty()) {
            Spacer(Modifier.height(3.dp))
            Text(notification.subtitle, style = Typography.bodySmall)
        }
        if (notification.content.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text(
                notification.content,
                style = Typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun RuleActionTestNotifications(result: (Boolean, RuleActionTestNotificationData?) -> Unit) {
    val context = LocalContext.current

    val notifications = remember {
        mutableStateListOf<RuleActionTestNotificationData>()
    }
    LaunchedEffect(Unit) {
        for (statusBarNotification in FilterNotificationListenerService.activeNotifications
            ?: emptyArray()) {
            var packageName = statusBarNotification.packageName
            var uid = try {
                statusBarNotification.key.split("|")[0].toInt()
            } catch (_: Exception) {
                0
            }
            val channelId: String = (statusBarNotification.notification.channelId ?: "")

            if (packageName == context.packageName) {
                if (channelId != "notification_channel_test") {
                    continue
                } else {
                    val notificationTestRule = statusBarNotification.notification.contentView.apply(
                        context,
                        null
                    ) as ViewGroup
                    packageName =
                        notificationTestRule.findViewById<TextView>(R.id.packageName).text.toString()
                    uid =
                        notificationTestRule.findViewById<TextView>(R.id.uid).text.toString()
                            .toInt()
                }
            }

            val packageModel =
                PackageRepository.queryPackageByPackageNameUid(
                    packageName,
                    uid,
                    context.packageManager
                )

            val simpleStatusBarNotification = NotificationRepository.getNotificationInfo(
                context,
                packageModel.packageName,
                packageModel.isRecordNotification,
                statusBarNotification
            )
            notifications.add(
                simpleStatusBarNotification.toRuleActionTestNotificationData(
                    statusBarNotification.key,
                    statusBarNotification.isOngoing,
                    packageName,
                    statusBarNotification
                )
            )
        }
    }

    AlertDialog(
        onDismissRequest = { result(false, null) },
        icon = { Icon(Icons.Filled.Notifications, contentDescription = null) },
        title = { Text(text = stringResource(R.string.select_notification)) },
        text = {
            LazyColumn {
                items(notifications) { notification ->
                    Box(modifier = Modifier.clickable {
                        result(false, notification)
                    }) {
                        RuleActionTestNotificationCard(notification)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {}
    )
}