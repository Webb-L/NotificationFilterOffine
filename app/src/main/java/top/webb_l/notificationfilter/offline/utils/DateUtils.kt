package top.webb_l.notificationfilter.offline.utils

import android.annotation.SuppressLint
import android.content.Context
import android.icu.text.SimpleDateFormat
import top.webb_l.notificationfilter.offline.R
import java.util.*

object DateUtils {
    /**
     * 返回过去了多久时间。
     * @param context 用于getString()。
     * @param time 通知创建时间戳。
     * @return 返回过去了多久。
     */
    @SuppressLint("SimpleDateFormat")
    @JvmStatic
    fun dateAgo(context: Context, time: String): String {
        val unitTime = 1000
        val second = (Date().time - time.toLong()) / unitTime
        val unit: String
        when (second) {
            in 0..86399 -> {
                return if (SimpleDateFormat("MM-dd").format(Date(time.toLong())) == SimpleDateFormat(
                        "MM-dd"
                    ).format(
                        Date().time
                    )
                ) {
                    context.getString(R.string.nowadays) + SimpleDateFormat("HH:mm").format(
                        Date(time.toLong())
                    )
                } else {
                    context.getString(R.string.yesterday) + SimpleDateFormat("HH:mm").format(
                        Date(time.toLong())
                    )
                }
            }
            else -> {
                return if (second > 86339) {
                    SimpleDateFormat("MM-dd HH:mm").format(Date(time.toLong()))
                } else {
                    SimpleDateFormat("yyyy-MM-dd HH:mm").format(Date(time.toLong()))
                }
            }
        }
        return ((Date().time - time.toLong()) / unitTime).toString() + unit
    }
}