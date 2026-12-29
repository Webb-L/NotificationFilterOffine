package top.webb_l.notificationfilter.offline.data

import android.app.Notification
import android.graphics.drawable.Drawable

data class BarrageData(
    val icon: Drawable,
    val name: String,
    val packageName: String,
    val time: String,
    val title: String,
    val subtitle: String,
    val content: String,
    val buttonGroup: Array<Notification.Action>?
)
