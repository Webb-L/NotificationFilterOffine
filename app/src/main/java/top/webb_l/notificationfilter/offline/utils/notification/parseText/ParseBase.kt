package top.webb_l.notificationfilter.offline.utils.notification.parseText

interface ParseBase {
    val text: String
    fun getMessages(): List<String>
    fun getMessageUserName(message: String): String
    fun getMessageTime(message: String): String
    fun getMessageContent(message: String): String
}