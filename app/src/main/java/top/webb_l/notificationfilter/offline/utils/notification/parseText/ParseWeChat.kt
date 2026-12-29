package top.webb_l.notificationfilter.offline.utils.notification.parseText

class ParseWeChat(override val text: String) : ParseBase {
    override fun getMessages(): List<String> = mutableListOf<String>().apply {
        for (matchResult in Regex(".+ \\d{2}:\\d{2}\\n\\n(.+\n?)*").findAll(text)) {
            add(matchResult.value)
        }
    }

    fun getGroupName(): String {
        return Regex(".*(?= 微信群上的聊天记录如下，请查收。)").find(text)?.value ?: ""
    }

    fun getMessageDate(): String {
        return Regex("\\d{4}-\\d{2}-\\d{2}").find(text)?.value ?: ""
    }

    override fun getMessageUserName(message: String): String {
        return Regex(".*(?= \\d{2}:\\d{2})").find(message)?.value ?: ""
    }

    override fun getMessageTime(message: String): String {
        return Regex("(?<= )\\d{2}:\\d{2}").find(message)?.value ?: ""
    }

    override fun getMessageContent(message: String): String {
        return Regex("(?<=\\d{2}:\\d{2}\\n\\n)(.*\n?)*").find(message)?.value ?: ""
    }
}