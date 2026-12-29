package top.webb_l.notificationfilter.offline.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.widget.Toast

class TestRuleService : Service() {

    override fun onBind(intent: Intent): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val tip = intent?.getStringExtra("tip") ?: ""
        Toast.makeText(this, tip, Toast.LENGTH_SHORT).show()
        return super.onStartCommand(intent, flags, startId)
    }
}