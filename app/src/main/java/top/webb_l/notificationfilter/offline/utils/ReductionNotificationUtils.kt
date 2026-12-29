package top.webb_l.notificationfilter.offline.utils

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Build
import android.text.TextUtils
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.content.FileProvider
import androidx.core.graphics.drawable.toBitmap
import androidx.media.app.NotificationCompat.MediaStyle
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.model.packages.PackageModel
import top.webb_l.notificationfilter.offline.service.TestRuleService
import java.io.File


class ReductionNotificationUtils private constructor() {

    private var notificationId = 0
    private val channels = arrayOf("urgent", "high", "middle", "low", "test")
    private val importance = arrayOf(
        NotificationManager.IMPORTANCE_MAX,
        NotificationManager.IMPORTANCE_HIGH,
        NotificationManager.IMPORTANCE_DEFAULT,
        NotificationManager.IMPORTANCE_LOW,
        NotificationManager.IMPORTANCE_LOW,
    )
    private val notificationManager =
        _context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    enum class IntentType {
        ACTIVITY,
        BROADCAST,
        FOREGROUNDSERVICE,
        SERVICE,
    }

    init {
        initChannel()
    }

    /**
     * 初始化通知渠道。
     */
    private fun initChannel() {
        val title = arrayOf(
            R.string.urgent,
            R.string.high,
            R.string.middle,
            R.string.low,
            R.string.test,
        )
        val description = arrayOf(
            R.string.urgent_description,
            R.string.high_description,
            R.string.middle_description,
            R.string.low_description,
            R.string.test,
        )

        channels.forEachIndexed { index, channel ->
            val notificationChannel = NotificationChannel(
                "notification_channel_$channel",
                _context.getString(title[index]),
                importance[index]
            ).apply {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                    this.description = _context.getString(description[index])
                }
            }
            notificationManager.createNotificationChannel(notificationChannel)

            val notificationChannelGroup = NotificationChannelGroup(
                "notification_channel_group_$channel",
                _context.getString(title[index]),
            ).apply {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    this.description = _context.getString(description[index])
                }
            }

            notificationManager.createNotificationChannelGroup(notificationChannelGroup)
        }

        try {
            MyApplication.notificationManager.getNotificationChannel("filter_tip_notification_channel").id
        } catch (e: NullPointerException) {
            MyApplication.notificationManager.createNotificationChannel(
                NotificationChannel(
                    "filter_tip_notification_channel",
                    _context.getString(R.string.filter_notification_record_channel),
                    NotificationManager.IMPORTANCE_MIN
                ).apply {
                    this.description =
                        _context.getString(R.string.filter_notification_record_channel_description)
                })
        }

        try {
            MyApplication.notificationManager.getNotificationChannel("notification_channel_share_notification").id
        } catch (e: NullPointerException) {
            MyApplication.notificationManager.createNotificationChannel(
                NotificationChannel(
                    "notification_channel_share_notification",
                    _context.getString(R.string.share_notification_channel_name),
                    NotificationManager.IMPORTANCE_MIN
                ).apply {
                    this.description =
                        _context.getString(R.string.share_notification_channel_description)
                })
        }

        try {
            MyApplication.notificationManager.getNotificationChannel("fixed_default").id
        } catch (e: NullPointerException) {
            MyApplication.notificationManager.createNotificationChannel(
                NotificationChannel(
                    "fixed_default",
                    "${_context.getString(R.string.default_)} - ${_context.getString(R.string.fixed_notification)}",
                    NotificationManager.IMPORTANCE_MIN
                ).apply {
                    this.description = _context.getString(R.string.default_)
                })
        }

        try {
            MyApplication.notificationManager.getNotificationChannel("tip_default").id
        } catch (e: NullPointerException) {
            MyApplication.notificationManager.createNotificationChannel(
                NotificationChannel(
                    "tip_default",
                    "${_context.getString(R.string.default_)} - ${_context.getString(R.string.tip_notification)}",
                    NotificationManager.IMPORTANCE_MIN
                ).apply {
                    this.description = _context.getString(R.string.default_)
                })
        }
    }

    /**
     * 设置通知标题，副标题，内容。如果传入空字符串就不设置相关信息。
     * @param title String
     * @param subTitle String
     * @param content String
     * @param notificationCompat NotificationCompat.Builder
     */
    private fun setText(
        title: String,
        subTitle: String,
        content: String,
        notificationCompat: NotificationCompat.Builder
    ) {
        if (!TextUtils.isEmpty(title)) {
            notificationCompat.setContentTitle(title)
        }
        if (!TextUtils.isEmpty(subTitle)) {
            notificationCompat.setSubText(subTitle)
        }
        if (!TextUtils.isEmpty(content)) {
            notificationCompat.setContentText(content)
        }
    }

    /**
     * 设置按钮。
     * @param buttonGroup HashMap<String, PendingIntent>
     * @param notificationCompat NotificationCompat.Builder
     */
    private fun setButtons(
        buttonGroup: HashMap<String, PendingIntent>,
        notificationCompat: NotificationCompat.Builder
    ) {
        if (buttonGroup.isEmpty()) return
        buttonGroup.forEach { (key, intent) ->
            notificationCompat.addAction(android.R.color.transparent, key, intent)
        }
    }

    /**
     * Intent 转 PendingIntent
     * @param intent Intent
     * @param type IntentType
     * @return PendingIntent
     */
    @SuppressLint("UnspecifiedImmutableFlag")
    fun toPendingIntent(
        intent: Intent,
        type: IntentType = IntentType.ACTIVITY
    ): PendingIntent {
        return when (type) {
            IntentType.ACTIVITY -> PendingIntent.getActivity(
                _context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE
            )

            IntentType.BROADCAST -> PendingIntent.getActivity(
                _context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE
            )

            IntentType.FOREGROUNDSERVICE -> PendingIntent.getForegroundService(
                _context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE
            )

            IntentType.SERVICE -> PendingIntent.getService(
                _context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE
            )
        }
    }

    /**
     * 初始化通知。
     * @param channelId String
     * @param smallIcon Int
     * @param largeIcon Drawable?
     * @return NotificationCompat.Builder
     */
    @SuppressLint("UseCompatLoadingForDrawables")
    private fun initNotification(
        channelId: String,
        smallIcon: Int,
        largeIcon: Drawable?
    ): NotificationCompat.Builder =
        NotificationCompat.Builder(_context, "notification_channel_$channelId").apply {
            setAutoCancel(true)
            setSmallIcon(smallIcon)
            setLargeIcon(largeIcon?.toBitmap())
        }

    /**
     * 创建基础通知。
     * @param title String
     * @param subTitle String
     * @param content String
     * @param smallIcon Int = R.drawable.ic_notifications
     * @param largeIcon Drawable?
     * @param contentIntent PendingIntent?
     * @param fullScreenIntent PendingIntent?
     * @param deleteIntent PendingIntent?
     * @param channelId String = middle
     * @param buttonGroup HashMap<String,Intent> = HashMap()
     */
    @SuppressLint("UseCompatLoadingForDrawables")
    fun createBaseNotification(
        title: String,
        subTitle: String,
        content: String,
        smallIcon: Int = R.drawable.ic_notifications,
        largeIcon: Drawable? = null,
        contentIntent: PendingIntent? = null,
        fullScreenIntent: PendingIntent? = null,
        deleteIntent: PendingIntent? = null,
        channelId: String = "low",
        buttonGroup: HashMap<String, PendingIntent> = HashMap(),
    ) {
        val builder = initNotification(channelId, smallIcon, largeIcon)
        setText(title, subTitle, content, builder)
        if (buttonGroup.isNotEmpty()) setButtons(buttonGroup, builder)
        if (contentIntent != null) builder.setContentIntent(contentIntent)
        if (fullScreenIntent != null) builder.setFullScreenIntent(fullScreenIntent, true)
        if (deleteIntent != null) builder.setDeleteIntent(deleteIntent)
        sendNotification(builder)
    }

    /**
     * 创建分享通知。
     * @param title String
     * @param subTitle String
     * @param content String
     * @param smallIcon Int = R.drawable.ic_notifications
     * @param largeIcon Drawable?
     * @param contentIntent PendingIntent?
     * @param fullScreenIntent PendingIntent?
     * @param deleteIntent PendingIntent?
     * @param channelId String = middle
     * @param buttonGroup HashMap<String,Intent> = HashMap()
     */
    @SuppressLint("UseCompatLoadingForDrawables")
    fun createShareNotification(
        title: String,
        subTitle: String,
        content: String,
        smallIcon: Int = R.drawable.ic_notifications,
        largeIcon: Drawable? = null,
        contentIntent: PendingIntent? = null,
        fullScreenIntent: PendingIntent? = null,
        deleteIntent: PendingIntent? = null,
        channelId: String = "low",
        buttonGroup: HashMap<String, PendingIntent> = HashMap(),
        notificationId: Int,
    ) {
        val builder = initNotification(channelId, smallIcon, largeIcon)
        setText(title, subTitle, content, builder)
        if (buttonGroup.isNotEmpty()) setButtons(buttonGroup, builder)
        if (contentIntent != null) builder.setContentIntent(contentIntent)
        if (fullScreenIntent != null) builder.setFullScreenIntent(fullScreenIntent, true)
        if (deleteIntent != null) builder.setDeleteIntent(deleteIntent)
        sendNotification(builder, notificationId)
    }

    /**
     * 创建基础固定通知。
     * @param title String
     * @param subtitle String
     * @param content String
     * @param smallIcon Int = R.drawable.ic_notifications
     * @param largeIcon Drawable?
     * @param contentIntent PendingIntent?
     * @param fullScreenIntent PendingIntent?
     * @param deleteIntent PendingIntent?
     * @param channelId String = middle
     * @param buttonGroup HashMap<String,Intent> = HashMap()
     */
    @SuppressLint("UseCompatLoadingForDrawables")
    fun createBaseFixedNotification(
        title: String,
        subtitle: String,
        content: String,
        smallIcon: Int = R.drawable.ic_notifications,
        largeIcon: Drawable? = null,
        contentIntent: PendingIntent? = null,
        fullScreenIntent: PendingIntent? = null,
        deleteIntent: PendingIntent? = null,
        channelId: String = "low",
        buttonGroup: HashMap<String, PendingIntent> = HashMap(),
    ): NotificationCompat.Builder {
        val builder = initNotification(channelId, smallIcon, largeIcon)
        builder.setOngoing(true)
        setText(title, subtitle, content, builder)
        if (buttonGroup.isNotEmpty()) setButtons(buttonGroup, builder)
        if (contentIntent != null) builder.setContentIntent(contentIntent)
        if (fullScreenIntent != null) builder.setFullScreenIntent(fullScreenIntent, true)
        if (deleteIntent != null) builder.setDeleteIntent(deleteIntent)
        return builder
    }

    /**
     * 创建长文本通知。
     * @param title String
     * @param subTitle String
     * @param content String
     * @param smallIcon Int = R.drawable.ic_notifications
     * @param largeIcon Drawable?
     * @param contentIntent PendingIntent?
     * @param fullScreenIntent PendingIntent?
     * @param deleteIntent PendingIntent?
     * @param channelId String = middle
     * @param buttonGroup HashMap<String,Intent> = HashMap()
     */
    fun createBigTextNotification(
        title: String,
        subTitle: String,
        content: String,
        smallIcon: Int = R.drawable.ic_notifications,
        largeIcon: Drawable? = null,
        contentIntent: PendingIntent? = null,
        fullScreenIntent: PendingIntent? = null,
        deleteIntent: PendingIntent? = null,
        channelId: String = "low",
        buttonGroup: HashMap<String, PendingIntent> = HashMap(),
    ) {
        val builder = initNotification(channelId, smallIcon, largeIcon)
        setText(title, subTitle, content, builder)
        builder.setStyle(NotificationCompat.BigTextStyle().bigText(content))
        if (buttonGroup.isNotEmpty()) setButtons(buttonGroup, builder)
        if (contentIntent != null) builder.setContentIntent(contentIntent)
        if (fullScreenIntent != null) builder.setFullScreenIntent(fullScreenIntent, true)
        if (deleteIntent != null) builder.setDeleteIntent(deleteIntent)
        sendNotification(builder)
    }


    /**
     * 创建大图通知。
     * @param title String
     * @param subTitle String
     * @param content String
     * @param smallIcon Int = R.drawable.ic_notifications
     * @param largeIcon Drawable?
     * @param contentIntent PendingIntent?
     * @param fullScreenIntent PendingIntent?
     * @param deleteIntent PendingIntent?
     * @param channelId String = middle
     * @param buttonGroup HashMap<String,Intent> = HashMap()
     */
    @SuppressLint("UseCompatLoadingForDrawables")
    fun createBigPictureNotification(
        title: String,
        subTitle: String,
        content: String,
        smallIcon: Int = R.drawable.ic_notifications,
        largeIcon: Drawable? = null,
        contentIntent: PendingIntent? = null,
        fullScreenIntent: PendingIntent? = null,
        deleteIntent: PendingIntent? = null,
        channelId: String = "low",
        buttonGroup: HashMap<String, PendingIntent> = HashMap(),
    ) {
        val builder = initNotification(channelId, smallIcon, largeIcon)
        setText(title, subTitle, content, builder)
        builder.setStyle(
            NotificationCompat
                .BigPictureStyle()
                .bigPicture(largeIcon?.toBitmap())
        )
        if (buttonGroup.isNotEmpty()) setButtons(buttonGroup, builder)
        if (contentIntent != null) builder.setContentIntent(contentIntent)
        if (fullScreenIntent != null) builder.setFullScreenIntent(fullScreenIntent, true)
        if (deleteIntent != null) builder.setDeleteIntent(deleteIntent)
        sendNotification(builder)
    }

    /**
     * 创建收件箱通知。
     * @param title String
     * @param subTitle String
     * @param content String
     * @param messages List<String>
     * @param smallIcon Int = R.drawable.ic_notifications
     * @param largeIcon Drawable?
     * @param contentIntent PendingIntent?
     * @param fullScreenIntent PendingIntent?
     * @param deleteIntent PendingIntent?
     * @param channelId String = middle
     * @param buttonGroup HashMap<String,Intent> = HashMap()
     */
    @SuppressLint("UseCompatLoadingForDrawables")
    fun createInboxNotification(
        title: String,
        subTitle: String,
        content: String,
        messages: List<String>,
        smallIcon: Int = R.drawable.ic_notifications,
        largeIcon: Drawable? = null,
        contentIntent: PendingIntent? = null,
        fullScreenIntent: PendingIntent? = null,
        deleteIntent: PendingIntent? = null,
        channelId: String = "low",
        buttonGroup: HashMap<String, PendingIntent> = HashMap(),
    ) {
        val builder = initNotification(channelId, smallIcon, largeIcon)
        setText(title, subTitle, content, builder)
        val inboxStyle = NotificationCompat.InboxStyle()
        for (message in messages) {
            inboxStyle.addLine(message)
        }
        builder.setStyle(inboxStyle)
        if (buttonGroup.isNotEmpty()) setButtons(buttonGroup, builder)
        if (contentIntent != null) builder.setContentIntent(contentIntent)
        if (fullScreenIntent != null) builder.setFullScreenIntent(fullScreenIntent, true)
        if (deleteIntent != null) builder.setDeleteIntent(deleteIntent)
        sendNotification(builder)
    }

    /**
     * 创建消息通知。
     * @param title String
     * @param subTitle String
     * @param content String
     * @param messagingStyle NotificationCompat.MessagingStyle?
     * @param smallIcon Int = R.drawable.ic_notifications
     * @param largeIcon Drawable?
     * @param contentIntent PendingIntent?
     * @param fullScreenIntent PendingIntent?
     * @param deleteIntent PendingIntent?
     * @param channelId String = middle
     * @param buttonGroup HashMap<String,Intent> = HashMap()
     */
    @SuppressLint("UseCompatLoadingForDrawables")
    fun createMessagingNotification(
        title: String,
        subTitle: String,
        content: String,
        messagingStyle: NotificationCompat.MessagingStyle?,
        smallIcon: Int = R.drawable.ic_notifications,
        largeIcon: Drawable? = null,
        contentIntent: PendingIntent? = null,
        fullScreenIntent: PendingIntent? = null,
        deleteIntent: PendingIntent? = null,
        channelId: String = "low",
        buttonGroup: HashMap<String, PendingIntent> = HashMap(),
    ) {
        val builder = initNotification(channelId, smallIcon, largeIcon)
        setText(title, subTitle, content, builder)
        builder.setStyle(messagingStyle)
        if (buttonGroup.isNotEmpty()) setButtons(buttonGroup, builder)
        if (contentIntent != null) builder.setContentIntent(contentIntent)
        if (fullScreenIntent != null) builder.setFullScreenIntent(fullScreenIntent, true)
        if (deleteIntent != null) builder.setDeleteIntent(deleteIntent)
        sendNotification(builder)
    }

    /**
     * 创建媒体通知。
     * @param title String
     * @param subTitle String
     * @param content String
     * @param smallIcon Int = R.drawable.ic_notifications
     * @param largeIcon Drawable?
     * @param contentIntent PendingIntent?
     * @param fullScreenIntent PendingIntent?
     * @param deleteIntent PendingIntent?
     * @param channelId String = middle
     * @param buttonGroup HashMap<String,Intent> = HashMap()
     */
    @SuppressLint("UseCompatLoadingForDrawables")
    fun createMediaNotification(
        title: String,
        subTitle: String,
        content: String,
        style: MediaStyle,
        smallIcon: Int = R.drawable.ic_notifications,
        largeIcon: Drawable? = null,
        contentIntent: PendingIntent? = null,
        fullScreenIntent: PendingIntent? = null,
        deleteIntent: PendingIntent? = null,
        channelId: String = "low",
        buttonGroup: HashMap<String, PendingIntent> = HashMap(),
    ) {
        val builder = initNotification(channelId, smallIcon, largeIcon)
        builder.setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        builder.setStyle(style)

        setText(title, subTitle, content, builder)
        if (buttonGroup.isNotEmpty()) setButtons(buttonGroup, builder)
        if (contentIntent != null) builder.setContentIntent(contentIntent)
        if (fullScreenIntent != null) builder.setFullScreenIntent(fullScreenIntent, true)
        if (deleteIntent != null) builder.setDeleteIntent(deleteIntent)
        sendNotification(builder)
    }

    /**
     * 创建下载通知。
     * @param title String
     * @param subTitle String
     * @param content String
     * @param max Int = 100
     * @param progress Int = 0
     * @param indeterminate Boolean = false
     * @param smallIcon Int = R.drawable.ic_notifications
     * @param largeIcon Drawable?
     * @param contentIntent PendingIntent?
     * @param fullScreenIntent PendingIntent?
     * @param deleteIntent PendingIntent?
     * @param channelId String = middle
     * @param buttonGroup HashMap<String,Intent> = HashMap()
     */
    @SuppressLint("UseCompatLoadingForDrawables")
    fun createDownloadNotification(
        title: String,
        subTitle: String,
        content: String,
        max: Int = 100,
        progress: Int = 0,
        indeterminate: Boolean = false,
        smallIcon: Int = R.drawable.ic_notifications,
        largeIcon: Drawable? = null,
        contentIntent: PendingIntent? = null,
        fullScreenIntent: PendingIntent? = null,
        deleteIntent: PendingIntent? = null,
        channelId: String = "low",
        buttonGroup: HashMap<String, PendingIntent> = HashMap(),
    ) {
        val builder = initNotification(channelId, smallIcon, largeIcon)
        builder.setProgress(max, progress, indeterminate)
        setText(title, subTitle, content, builder)
        if (buttonGroup.isNotEmpty()) setButtons(buttonGroup, builder)
        if (contentIntent != null) builder.setContentIntent(contentIntent)
        if (fullScreenIntent != null) builder.setFullScreenIntent(fullScreenIntent, true)
        if (deleteIntent != null) builder.setDeleteIntent(deleteIntent)
        sendNotification(builder)
    }

    /**
     * 创建自定义页面的通知。
     * @param contentView RemoteViews?
     * @param bigView RemoteViews?
     * @param headView RemoteViews?
     * @param smallIcon Int = R.drawable.ic_notifications
     * @param largeIcon Drawable?
     * @param contentIntent PendingIntent?
     * @param fullScreenIntent PendingIntent?
     * @param deleteIntent PendingIntent?
     * @param channelId String = "low"
     * @param buttonGroup HashMap<String,Intent> = HashMap()
     */
    fun createCustomViewNotification(
        contentView: RemoteViews?,
        bigView: RemoteViews?,
        headView: RemoteViews?,
        smallIcon: Int = R.drawable.ic_notifications,
        largeIcon: Drawable? = null,
        contentIntent: PendingIntent? = null,
        fullScreenIntent: PendingIntent? = null,
        deleteIntent: PendingIntent? = null,
        channelId: String = "low",
        buttonGroup: HashMap<String, PendingIntent> = HashMap(),
    ) {
        val builder = initNotification(channelId, smallIcon, largeIcon)
        val decoratedCustomViewStyle = NotificationCompat.DecoratedCustomViewStyle()
        builder.setCustomContentView(contentView)
        builder.setCustomBigContentView(bigView)
        builder.setCustomHeadsUpContentView(headView)
        builder.setStyle(decoratedCustomViewStyle)
        if (buttonGroup.isNotEmpty()) setButtons(buttonGroup, builder)
        if (contentIntent != null) builder.setContentIntent(contentIntent)
        if (fullScreenIntent != null) builder.setFullScreenIntent(fullScreenIntent, true)
        if (deleteIntent != null) builder.setDeleteIntent(deleteIntent)
        sendNotification(builder)
    }

    /**
     * 创建测试通知功能。
     * @param smallIcon File?
     * @param largeIcon File?
     * @param picture File?
     * @param packageModel PackageModel
     * @param channelId String
     * @param title String
     * @param subtitle String
     * @param content String
     * @param buttons List<String>
     * @param context Context
     */
    fun createTestNotification(
        smallIcon: File?,
        largeIcon: File?,
        picture: File?,
        packageModel: PackageModel,
        channelId: String,
        title: String,
        subtitle: String,
        content: String,
        buttons: List<String>,
        context: Context
    ) {
        val remoteViews =
            RemoteViews(
                context.packageName,
                R.layout.notification_test_rule
            )
        if (smallIcon != null) {
            remoteViews.setViewVisibility(
                R.id.smallIcon,
                View.VISIBLE
            )
            remoteViews.setImageViewUri(
                R.id.smallIcon, FileProvider.getUriForFile(
                    context,
                    context.packageName + ".provider",
                    smallIcon
                )
            )
        } else {
            remoteViews.setViewVisibility(
                R.id.smallIcon,
                View.GONE
            )
        }
        if (largeIcon != null) {
            remoteViews.setViewVisibility(
                R.id.largeIcon,
                View.VISIBLE
            )
            remoteViews.setImageViewUri(
                R.id.largeIcon, FileProvider.getUriForFile(
                    context,
                    context.packageName + ".provider",
                    largeIcon
                )
            )
        } else {
            remoteViews.setViewVisibility(
                R.id.largeIcon,
                View.GONE
            )
        }
        if (picture != null) {
            remoteViews.setViewVisibility(
                R.id.picture,
                View.VISIBLE
            )
            remoteViews.setImageViewUri(
                R.id.picture, FileProvider.getUriForFile(
                    context,
                    context.packageName + ".provider",
                    picture
                )
            )
        } else {
            remoteViews.setViewVisibility(
                R.id.picture,
                View.GONE
            )
        }
        remoteViews.setTextViewText(
            R.id.packageName,
            packageModel.packageName
        )
        remoteViews.setTextViewText(
            R.id.uid,
            packageModel.uid.toString()
        )

        remoteViews.setTextViewText(
            R.id.channelId,
            channelId
        )
        remoteViews.setTextViewText(
            R.id.title,
            title
        )
        remoteViews.setViewVisibility(
            R.id.subtitle,
            if (subtitle.isEmpty()) View.GONE else View.VISIBLE
        )
        remoteViews.setTextViewText(
            R.id.subtitle,
            subtitle
        )
        remoteViews.setViewVisibility(
            R.id.content,
            if (content.isEmpty()) View.GONE else View.VISIBLE
        )
        remoteViews.setTextViewText(
            R.id.content,
            content
        )

        val notification = NotificationCompat.Builder(
            context,
            "notification_channel_test"
        )
            .setSmallIcon(R.drawable.ic_notifications)
            .setCustomContentView(remoteViews)
            .setCustomBigContentView(remoteViews)


        buttons.forEachIndexed { index, action ->
            notification.addAction(
                android.R.color.transparent,
                action,
                PendingIntent.getService(
                    context,
                    index,
                    Intent(
                        context,
                        TestRuleService::class.java
                    ).apply {
                        putExtra("tip", action)
                    },
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
            )
        }

        MyApplication.notificationManager.notify(
            System.currentTimeMillis().toInt(),
            notification.build()
        )
    }

    /**
     * 发送通知
     * @param builder NotificationCompat.Builder
     * @return NotificationCompat.Builder
     */
    fun sendNotification(
        builder: NotificationCompat.Builder,
        sbnId: Int = 0
    ): NotificationCompat.Builder {
        notificationManager.notify(
            if (sbnId == 0)
                this.notificationId
            else
                sbnId,
            builder.build()
        )
        if (sbnId == 0)
            this.notificationId++
        return builder
    }

    /**
     * 创建单列模式
     */
    companion object {
        @SuppressLint("StaticFieldLeak")
        private lateinit var _context: Context

        @SuppressLint("StaticFieldLeak")
        private var instance: ReductionNotificationUtils? = null

        @Synchronized
        fun getInstance(context: Context): ReductionNotificationUtils {
            instance?.let {
                return it
            }
            _context = context
            return ReductionNotificationUtils().apply {
                instance = this
            }
        }
    }
}