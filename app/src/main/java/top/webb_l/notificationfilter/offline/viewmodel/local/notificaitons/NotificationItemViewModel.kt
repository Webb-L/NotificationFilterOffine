package top.webb_l.notificationfilter.offline.viewmodel.local.notificaitons

import android.annotation.SuppressLint
import android.app.Application
import android.app.Notification
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Build
import android.service.notification.StatusBarNotification
import android.text.TextUtils
import androidx.annotation.RequiresApi
import androidx.lifecycle.AndroidViewModel
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.ui.activity.local.notifications.NotificationActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.packages.PackageInfoActivity
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import top.webb_l.notificationfilter.offline.utils.DateUtils

@SuppressLint("StaticFieldLeak")
class NotificationItemViewModel(
    val id: Long,
    val packageName: String,
    val title: String,
    val content: String,
    val time: String,
    val isFilter: Boolean,
    val uid: Int,
    val name: String,
    val packageId: Int = 0,
    val icon: Drawable,
    var notificationChildItemViewModels: ArrayList<NotificationChildItemViewModel>,
    application: Application,
) : AndroidViewModel(application), Comparable<NotificationItemViewModel> {
    val context: Context = getApplication<Application>().applicationContext
    var isShow = true

    fun date(): String = DateUtils.dateAgo(context, time)

    /**
     * 固定通知.
     */
    var notificationKey = ""
    var isSleep = false

    /**
     * 根据应用id和过滤状态跳转到通知分组页面.
     */
    fun toSelfNotification() {
        context.startActivity(
            Intent(context, NotificationActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                putExtra("packageId", packageId)
                putExtra("isFilter", isFilter)
            }
        )
    }

    /**
     * 根据应用Id跳转到应用信息页面.
     */
    fun toSelfPackage() {
        context.startActivity(
            Intent(context, PackageInfoActivity::class.java).apply {
                putExtra("id", packageId)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        )
    }

    override fun compareTo(other: NotificationItemViewModel): Int = this.time.compareTo(other.time)

    companion object {
        /**
         * 将StatusBarNotification转NotificationItemViewModel
         * @param statusBarNotification: StatusBarNotification,
         * @param context: Context,
         * @param application: Application,
         * @param isSleep: Boolean
         * @return NotificationItemViewModel?
         */
        suspend fun bind(
            statusBarNotification: StatusBarNotification,
            context: Context,
            application: Application,
            isSleep: Boolean
        ): NotificationItemViewModel? {
            if (statusBarNotification.packageName == context.packageName) {
                return null
            }
            val notification = statusBarNotification.notification
            val extras = notification.extras
            val uid = statusBarNotification.key?.split('|')?.get(0).toString().toInt()
            val packageModule = packageDataBaseDao.packageDao.findUniquePackageByBoolean(
                statusBarNotification.packageName,
                uid
            )

            /**
             * 获取通知标题和内容
             */
            val notificationTitle = extras.getCharSequence(Notification.EXTRA_TITLE) ?: ""
            val notificationContent = extras.getCharSequence(Notification.EXTRA_TEXT) ?: ""
            var title = notificationTitle.toString()
            var content = notificationContent.toString()

            val tickerText = notification.tickerText ?: ""
            try {
                if (TextUtils.isEmpty(title)) {
                    title = tickerText.split(":")[0]
                }
                if (TextUtils.isEmpty(content)) {
                    content = tickerText.split(":")[1]
                }
            } catch (_: IndexOutOfBoundsException) { }

            if (packageModule != null) {
                val notificationChild = ArrayList<NotificationChildItemViewModel>()
                return NotificationItemViewModel(
                    statusBarNotification.id.toLong(),
                    packageModule.packageName,
                    title,
                    content,
                    statusBarNotification.postTime.toString(),
                    false,
                    packageModule.uid,
                    packageModule.name,
                    packageModule.id,
                    ApplicationUtils(
                        context,
                        packageModule.packageName
                    ).getLogo(),
                    notificationChild,
                    application
                ).apply {
                    notificationKey = statusBarNotification.key
                    this.isSleep = isSleep
                }
            }
            return null
        }
    }
}