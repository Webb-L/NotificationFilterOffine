package top.webb_l.notificationfilter.offline.viewmodel.local.notificaitons

import android.graphics.drawable.Drawable
import androidx.lifecycle.ViewModel

data class NotificationHistoryViewModel(
    val id: Long,
    val packageId: Int,
    val title: String,
    val subtitle: String,
    val content: String,
    val createDate: String,
    var name: String,
    var packageIcon: Drawable?,
    var isFilter: Boolean,
) : ViewModel()