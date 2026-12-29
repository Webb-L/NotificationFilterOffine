package top.webb_l.notificationfilter.offline.data.export_and_import

import com.google.gson.annotations.SerializedName

data class NotificationChannelData(
    @SerializedName("name")
    val name: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("channel")
    val channel: String,
    @SerializedName("lockscreenVisibility")
    val lockscreenVisibility: Int,
    @SerializedName("importance")
    val importance: Int,
    @SerializedName("light")
    val light: Boolean,
    @SerializedName("vibration")
    val vibration: Boolean,
    @SerializedName("badge")
    val badge: Boolean,
    @SerializedName("bypassDnd")
    val bypassDnd: Boolean,
)
