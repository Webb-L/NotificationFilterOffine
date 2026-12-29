package top.webb_l.notificationfilter.offline.ui.activity.local

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.TextView
import top.webb_l.notificationfilter.offline.BuildConfig
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.ui.activity.BaseActivity

class AboutActivity : BaseActivity() {
    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        findViewById<TextView>(R.id.version).text = BuildConfig.VERSION_NAME
    }
}