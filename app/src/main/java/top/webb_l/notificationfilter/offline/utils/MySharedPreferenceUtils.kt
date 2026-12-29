package top.webb_l.notificationfilter.offline.utils

import android.content.Context

class MySharedPreferenceUtils(context: Context) {
    val shared =
        context.getSharedPreferences(context.packageName + "_preferences", Context.MODE_PRIVATE)!!
    val edit = shared.edit()

}