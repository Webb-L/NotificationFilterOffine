package top.webb_l.notificationfilter.offline.model.packages

data class PackageWithNotificationSize(
    // ID
    val id: Int = 0,
    // 应用
    var name: String,
    // 应用包名
    var packageName: String,
    // 系统用户id
    val uid: Int = 0,
    // 是否可以打开
    var isLaunch: Boolean = true,
    // 是否永久保存通知
    var isSaveNotification: Boolean = false,
    val size: Int,
)
