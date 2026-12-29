package top.webb_l.notificationfilter.offline.repository.local

import android.annotation.SuppressLint
import android.app.Notification
import android.app.Person
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.service.notification.StatusBarNotification
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.google.gson.Gson
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationHistoryUtils
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.extensions.traverseViewGroup
import top.webb_l.notificationfilter.offline.model.notifications.*

object NotificationRepository {

    /**
     * 根据通知ID查找通知。
     * @param id 通知ID
     * @return NotificationModel
     */
    suspend fun findIdByNotification(id: Long): NotificationModel {
        return notificationDataBaseDao.notificationDao.findIdNotification(id) ?: NotificationModel(
            id = 0, notificationId = 0, packageId = 0, MyApplication.myContext.getString(
                R.string.notification_not_exist
            ), MyApplication.myContext.getString(
                R.string.notification_not_exist
            ), MyApplication.myContext.getString(
                R.string.notification_not_exist
            ), "", createDate = ""
        )
    }

    /**
     * 根据通知id，删除通知。
     * @param id 通知ID
     */
    suspend fun deleteNotification(id: Long) {
        if (id == 0L) return
        notificationDataBaseDao.notificationDao.deleteById(id)
        notificationDataBaseDao.notificationUseRuleDao.deleteByNotification(id)
    }

    /**
     * 删除应用ID下所有通知。
     * @param packageId 应用ID
     */
    suspend fun deleteAllNotification(
        packageId: Int?,
        isFilter: Boolean,
        title: String,
        content: String
    ) {
        if (packageId != null) {
            deleteAllNotification(
                notificationDataBaseDao.notificationDao.queryAllNotification(
                    packageId,
                    isFilter,
                    title,
                    content
                )
            )
        }
    }

    /**
     * 删除通知。
     * @param notificationModule NotificationModel
     */
    suspend fun deleteNotification(notificationModule: NotificationModel) {
        notificationHistoryUtils.delete(notificationModule.sourcePath)
        notificationDataBaseDao.notificationDao.deleteNotification(notificationModule)
    }

    /**
     * 删除所有通知
     * @param notifications List<NotificationModel>
     */
    suspend fun deleteAllNotification(notifications: List<NotificationModel>) {
        for (notification in notifications) {
            deleteNotification(notification)
        }
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    fun getNotificationInfo(
        context: Context,
        packageName: String,
        isRecordNotification: Boolean,
        statusBarNotification: StatusBarNotification,
    ): SimpleStatusBarNotification {
        val notification = statusBarNotification.notification
        val extras = notification.extras

        var title = extras.getCharSequence(Notification.EXTRA_TITLE, "").toString()
        var subtitle = extras.getCharSequence(Notification.EXTRA_SUB_TEXT, "").toString()
        var content = extras.getCharSequence(Notification.EXTRA_TEXT, "").toString()
        var smallIcon = ""
        var largeIcon = ""
        var picture = ""
        var channelId = notification.channelId ?: ""
        val actions = mutableListOf<NotificationButtonModel>()

        if (channelId == "notification_channel_test") {
            val notificationTestRule = notification.contentView.apply(
                context,
                null
            ) as ViewGroup

            title = notificationTestRule.findViewById<TextView>(R.id.title).text.toString()
            subtitle = notificationTestRule.findViewById<TextView>(R.id.subtitle).text.toString()
            content = notificationTestRule.findViewById<TextView>(R.id.content).text.toString()
            channelId = notificationTestRule.findViewById<TextView>(R.id.channelId).text.toString()

            val smallIconDrawable =
                notificationTestRule.findViewById<ImageView>(R.id.smallIcon).drawable
            if (smallIconDrawable != null && isRecordNotification) {
                smallIcon = notificationHistoryUtils.saveImage(
                    packageName,
                    smallIconDrawable,
                )
            }
            val largeIconDrawable =
                notificationTestRule.findViewById<ImageView>(R.id.largeIcon).drawable
            if (largeIconDrawable != null && isRecordNotification) {
                largeIcon = notificationHistoryUtils.saveImage(
                    packageName,
                    largeIconDrawable,
                )
            }
            val pictureDrawable =
                notificationTestRule.findViewById<ImageView>(R.id.picture).drawable
            if (pictureDrawable != null && isRecordNotification) {
                picture = notificationHistoryUtils.saveImage(
                    packageName,
                    pictureDrawable,
                )
            }

        } else {
            if (isRecordNotification) {
                try {
                    largeIcon = notificationHistoryUtils.saveImage(
                        packageName,
                        notification.getLargeIcon().loadDrawable(context),
                    )
                } catch (_: NullPointerException) {
                }
            }
            if (isRecordNotification) {
                try {
                    smallIcon = notificationHistoryUtils.saveImage(
                        packageName,
                        notification.smallIcon.loadDrawable(context),
                    )
                } catch (_: NullPointerException) {
                }
            }
        }

        // 获取通知按钮。
        try {
            for (action in notification.actions) {
                val imagePath = if (isRecordNotification)
                    try {
                        notificationHistoryUtils.saveImage(
                            statusBarNotification.packageName,
                            packageName,
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) action.getIcon().resId else -1,
                        )
                    } catch (_: Exception) {
                        ""
                    }
                else
                    ""
                actions.add(NotificationButtonModel(action.title.toString(), imagePath))
            }
        } catch (_: NullPointerException) {
        }

        when (extras.getString(Notification.EXTRA_TEMPLATE)) {
            "android.app.Notification\$BigTextStyle" -> {
                title = extras.getCharSequence(Notification.EXTRA_TITLE_BIG, title).toString()
                content = extras.getCharSequence(Notification.EXTRA_BIG_TEXT, content).toString()
            }
            "android.app.Notification\$BigPictureStyle" -> {
                if (isRecordNotification) {
                    picture = notificationHistoryUtils.saveImage(
                        packageName,
                        extras.get(Notification.EXTRA_PICTURE) as Bitmap,
                    )
                }
            }
            "android.app.Notification\$CallStyle" -> {}
            "android.app.Notification\$InboxStyle" -> {
                title = extras.getCharSequence(Notification.EXTRA_TITLE_BIG, title).toString()
                content = ""
                extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)?.forEach {
                    content += "$it\n"
                }
                content.replaceAfterLast("\n", "")
            }
            "android.app.Notification\$DecoratedCustomViewStyle" -> {
                if (notification.contentView.apply(context, null) is ViewGroup) {
                    (notification.contentView.apply(context, null) as ViewGroup).traverseViewGroup()
                }
            }
            "android.app.Notification\$DecoratedMediaCustomViewStyle" -> {}
            "android.app.Notification\$MediaStyle" -> {}
            "android.app.Notification\$MessagingStyle" -> {
                content = ""
                extras.getParcelableArray(Notification.EXTRA_MESSAGES)?.forEach {
                    val bundle = it as Bundle
//                    val person = bundle.get("sender_person") as Person
                    content += "${bundle.getString("sender", "")} ${bundle.getString("text", "")}\n"
                }
                content.replaceAfterLast("\n", "")
            }
        }

        return SimpleStatusBarNotification(
            statusBarNotification.id,
            title,
            subtitle,
            content,
            extras.getString(Notification.EXTRA_TEMPLATE, ""),
            smallIcon,
            largeIcon,
            picture,
            extras.getString("android.summaryText", ""),
            channelId,
            statusBarNotification.postTime.toString(),
            actions,
            NotificationProgressModel(
                max = extras.getInt("android.progressMax", 0),
                progress = extras.getInt("android.progress", 0),
                status = extras.getBoolean("android.progressIndeterminate", false)
            )
        )
    }

    suspend fun saveNotification(
        packageId: Int,
        simpleNotificationModel: SimpleStatusBarNotification,
        sourcePath: String,
    ): Long {
        return notificationDataBaseDao.notificationDao
            .insertNotification(
                NotificationModel(
                    notificationId = simpleNotificationModel.notificationId,
                    packageId = packageId,
                    template = simpleNotificationModel.template,
                    title = simpleNotificationModel.title,
                    subtitle = simpleNotificationModel.subtitle,
                    content = simpleNotificationModel.content,
                    smallIcon = simpleNotificationModel.smallIcon,
                    largeIcon = simpleNotificationModel.largeIcon,
                    buttons = Gson().toJson(simpleNotificationModel.buttons),
                    progress = Gson().toJson(simpleNotificationModel.progress),
                    summaryText = simpleNotificationModel.summaryText,
                    picture = simpleNotificationModel.picture,
                    channelId = simpleNotificationModel.channelId,
                    createDate = simpleNotificationModel.createDate,
                    sourcePath = sourcePath,
                )
            )
    }
}