package top.webb_l.notificationfilter.offline.utils

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context

class ClipboardUtils(val context: Context) {
    private val clipboardManager by lazy {
        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    }

    fun getContent() {

    }

    /**
     * 向剪切板写入内容。
     * @param content String
     * @param label String = context.packageName
     */
    fun setContent(
        content: String,
        label: String = context.packageName
    ) {
        clipboardManager.setPrimaryClip(ClipData.newPlainText(label, content))
    }

    companion object {
        @SuppressLint("StaticFieldLeak")
        private var instance: ClipboardUtils? = null
        fun getInstance(context: Context): ClipboardUtils {
            instance?.let {
                return it
            }
            return ClipboardUtils(context).apply {
                instance = this
            }
        }
    }
}