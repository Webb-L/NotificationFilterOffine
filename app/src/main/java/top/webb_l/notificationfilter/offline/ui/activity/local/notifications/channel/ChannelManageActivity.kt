package top.webb_l.notificationfilter.offline.ui.activity.local.notifications.channel

import android.content.Intent
import android.os.Bundle
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.adapter.local.notifications.channel.NotificationChannelAdapter
import top.webb_l.notificationfilter.offline.databinding.ActivityChannelManageBinding
import top.webb_l.notificationfilter.offline.ui.activity.BaseActivity

class ChannelManageActivity : BaseActivity() {
    private lateinit var binding: ActivityChannelManageBinding
    private var channelType = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(
            this,
            R.layout.activity_channel_manage
        )
        binding.toolbar.setNavigationOnClickListener { finish() }

        channelType = intent.getStringExtra("channelType") ?: "tip"
        binding.create.setOnClickListener {
            startActivity(Intent(this, ChannelEditActivity::class.java).apply {
                putExtra("channelType", channelType)
            })
        }
    }

    override fun onStart() {
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = NotificationChannelAdapter(context, channelType, binding.create)
        }
        super.onStart()
    }
}