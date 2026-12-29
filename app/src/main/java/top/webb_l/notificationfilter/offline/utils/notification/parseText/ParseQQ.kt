package top.webb_l.notificationfilter.offline.utils.notification.parseText

class ParseQQ(override val text: String) : ParseBase {
    override fun getMessages(): List<String> = mutableListOf<String>().apply {
        for (matchResult in Regex(".+ \\d{2}:\\d{2}:\\d{2}\\n(.+\n?)*").findAll(text)) {
            add(matchResult.value)
        }
    }

    override fun getMessageUserName(message: String): String {
        return Regex(".*(?= \\d{2}:\\d{2}:\\d{2})").find(message)?.value ?: ""
    }

    override fun getMessageTime(message: String): String {
        return Regex("(?<= )\\d{2}:\\d{2}:\\d{2}").find(message)?.value ?: ""
    }

    override fun getMessageContent(message: String): String {
        return Regex("(?<=\\d{2}:\\d{2}:\\d{2}\\n)(.*\n?)*").find(message)?.value ?: ""
    }
}