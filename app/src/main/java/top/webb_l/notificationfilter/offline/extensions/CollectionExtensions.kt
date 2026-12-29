package top.webb_l.notificationfilter.offline.extensions

/**
 * 将数组变成字符串，移除[]符号。
 * @receiver Collection<E>
 * @return String
 */
fun <E> Collection<E>.toSaveString(): String {
    val toString = this.toString()
    return toString.substring(1, toString.length - 1)
}