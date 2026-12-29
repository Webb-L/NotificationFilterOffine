package top.webb_l.notificationfilter.offline.adapter.local.notifications.channel

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.snackbar.Snackbar
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.databinding.ItemNotificationChannelBinding
import top.webb_l.notificationfilter.offline.ui.activity.local.notifications.channel.ChannelEditActivity

class NotificationChannelAdapter(
    private val context: Context,
    private val channelType: String,
    private val button: ExtendedFloatingActionButton
) :
    RecyclerView.Adapter<NotificationChannelAdapter.ViewHolder>() {
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val notificationChannels = mutableListOf<NotificationChannel>()

    init {
        loadChannel(channelType)
    }

    /**
     * 加载通知渠道。
     * @param channelType String
     */
    private fun loadChannel(channelType: String) {
        notificationChannels.clear()
        notificationChannels.addAll(notificationManager.notificationChannels.filter {
            it.id.contains(channelType + "_")
        })
    }

    class ViewHolder(val binding: ItemNotificationChannelBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            ItemNotificationChannelBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val binding = holder.binding
        val notificationChannel = notificationChannels[position]
        binding.channel = notificationChannel

        binding.delete.setOnClickListener {
            Snackbar.make(it, R.string.delete_prompt, Toast.LENGTH_SHORT)
                .setAction(android.R.string.ok) {
                    notificationManager.deleteNotificationChannel(notificationChannel.id)
                    loadChannel(channelType)
                    notifyItemRemoved(position)
                    notifyItemRangeChanged(position, notificationChannels.size)
                }
                .setAnchorView(button)
                .show()
        }

        binding.edit.setOnClickListener {
            context.startActivity(Intent(context, ChannelEditActivity::class.java).apply {
                putExtra("id", notificationChannel.id)
            })
        }
    }

    override fun getItemCount(): Int = notificationChannels.size
}