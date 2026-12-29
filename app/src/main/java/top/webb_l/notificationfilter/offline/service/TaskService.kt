package top.webb_l.notificationfilter.offline.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.taskDataBaseDao
import top.webb_l.notificationfilter.offline.utils.TasksUtils

class TaskService : Service() {
    private val mainScope = MainScope()
    override fun onBind(intent: Intent): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        mainScope.launch {
            repeat(Int.MAX_VALUE) {
                TasksUtils.execUnUseRule(taskDataBaseDao.taskDao.queryTaskByUseRule())
                TasksUtils.execBroadcastMode(taskDataBaseDao.taskDao.queryTaskByType(1))
                delay(15 * 60 * 1000L)
            }
        }
        return super.onStartCommand(intent, flags, startId)
    }
}