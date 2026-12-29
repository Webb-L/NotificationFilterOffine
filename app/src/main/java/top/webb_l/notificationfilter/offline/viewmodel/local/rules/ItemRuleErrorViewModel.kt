package top.webb_l.notificationfilter.offline.viewmodel.local.rules

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import top.webb_l.notificationfilter.offline.model.notifications.NotificationModel
import top.webb_l.notificationfilter.offline.model.rules.RuleModel
import top.webb_l.notificationfilter.offline.utils.DateUtils

class ItemRuleErrorViewModel(
    val id: Long,
    val rule: RuleModel,
    val notification: NotificationModel,
    val errorType: Short,
    val errorCode: Int,
    val errorMessage: String,
    private val createDate: Long,
    private val updateDate: Long,
    val errorState: Boolean,
    application: Application
) : AndroidViewModel(application) {
    fun getCreateDate(): String {
        return DateUtils.dateAgo(
            getApplication<Application>().applicationContext,
            createDate.toString()
        )
    }
}