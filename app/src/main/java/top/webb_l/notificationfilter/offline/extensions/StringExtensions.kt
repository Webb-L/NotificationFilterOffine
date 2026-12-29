package top.webb_l.notificationfilter.offline.extensions

import java.security.MessageDigest

/**
 * 解析变量名
 * @receiver String
 * @return List<String>
 */
fun String.parseVariableKeys(): List<String> {
    val keys = mutableListOf<String>()
    Regex("""\$.+ = .+""").findAll(this).forEach {
        // 获取变量名
        val variableKey = it.value.replace(Regex(""" = .+"""), "")
        keys.add(variableKey)
    }
    return keys
}

fun String.encodeMD5(): String {
    val md = MessageDigest.getInstance("MD5")
    val bytes = md.digest(toByteArray())
    val sb = StringBuilder()
    for (byte in bytes) {
        sb.append(String.format("%02x", byte))
    }
    return sb.toString()
}

fun String.truncate(len: Int): String {
    return if (length > len) {
        "${substring(0, len)}..."
    } else {
        this
    }
}