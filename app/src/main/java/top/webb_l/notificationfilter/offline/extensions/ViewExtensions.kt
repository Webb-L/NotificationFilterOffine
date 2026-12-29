package top.webb_l.notificationfilter.offline.extensions

import android.view.View

fun View.setVisibilityStatus(status: Boolean) {
    visibility = if (status) View.VISIBLE else View.GONE
}