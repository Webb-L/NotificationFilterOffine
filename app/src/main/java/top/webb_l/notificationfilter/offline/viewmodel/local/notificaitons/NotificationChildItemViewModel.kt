package top.webb_l.notificationfilter.offline.viewmodel.local.notificaitons

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import top.webb_l.notificationfilter.offline.utils.DateUtils

@SuppressLint("StaticFieldLeak")
class NotificationChildItemViewModel(
    val title: String,
    val content: String,
    val time: String,
    application: Application
) : AndroidViewModel(application) {
    val context: Context = getApplication<Application>().applicationContext
    fun date(): String {
        return DateUtils.dateAgo(context, time)
    }
}