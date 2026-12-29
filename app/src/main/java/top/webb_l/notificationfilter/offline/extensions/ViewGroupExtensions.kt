package top.webb_l.notificationfilter.offline.extensions

import android.util.Log
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.children

/**
 * 遍历ViewGroup查询ImageView和TextView.
 */
fun ViewGroup.traverseViewGroup() {
    for (child in this.children) {
        if (child is ViewGroup) {
            child.traverseViewGroup()
        } else {
            Log.e("TAG", "saveNotification: Id ${child.id}")
            if (child is ImageView) {
                Log.e("TAG", "saveNotification ImageView: $child")
            }
            if (child is TextView) {
                Log.e("TAG", "saveNotification TextView: ${child.text}")
            }
        }
    }
}