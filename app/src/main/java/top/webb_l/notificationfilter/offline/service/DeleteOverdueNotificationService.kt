package top.webb_l.notificationfilter.offline.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.util.Log
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.repository.local.NotificationRepository

/**
 * 清理通知历史。
 */
class DeleteOverdueNotificationService : Service() {
    private val mainScope = MainScope()
    override fun onBind(intent: Intent): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.e("TAG", "onStartCommand: 启动自动移除通知")
        val sharedPreferences =
            getSharedPreferences(packageName + "_preferences", Context.MODE_PRIVATE)

        val oneDay = 86400 * 1000L
        val saveDay = when (sharedPreferences.getString("notification_save_time", "2")) {
            "0" -> oneDay * 90
            "1" -> oneDay * 60
            "2" -> oneDay * 30
            "3" -> oneDay * 15
            "4" -> oneDay * 10
            "5" -> oneDay * 5
            else -> oneDay * 30
        }

        mainScope.launch {
            repeat(Int.MAX_VALUE) {
                delay(9000_000)
                // 获取永久保存通知的应用。
                val packageIds = packageDataBaseDao.packageDao.querySaveNotificationByPackageIds()
                // 删除符合条件的通知。
                val notifications =
                    notificationDataBaseDao.notificationDao.queryAllOverdueNotification(
                        packageIds,
                        System.currentTimeMillis() - saveDay
                    )
                NotificationRepository.deleteAllNotification(
                    notifications
                )
            }
        }
        return super.onStartCommand(intent, flags, startId)
    }

    override fun onDestroy() {
        Log.e("TAG", "onStartCommand: 结束自动移除通知")
        mainScope.cancel()
        super.onDestroy()
    }
}