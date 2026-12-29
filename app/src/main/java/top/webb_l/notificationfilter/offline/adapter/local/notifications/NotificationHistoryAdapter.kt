package top.webb_l.notificationfilter.offline.adapter.local.notifications

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.databinding.ItemNotificationHistoryBinding
import top.webb_l.notificationfilter.offline.ui.activity.local.notifications.NotificationActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.packages.PackageInfoActivity
import top.webb_l.notificationfilter.offline.viewmodel.local.notificaitons.NotificationHistoryViewModel

class NotificationHistoryAdapter :
    PagingDataAdapter<NotificationHistoryViewModel, NotificationHistoryAdapter.ViewHolder>(
        DIFF_CALLBACK
    ) {
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val context = holder.itemView.context
        val binding = holder.binding
        val notification = getItem(position) ?: return
        binding.notification = notification
        if (notification.name.isNotEmpty()) {
            binding.root.setOnClickListener {
                context.startActivity(Intent(context, NotificationActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    putExtra("packageId", notification.packageId)
                    putExtra("isFilter", notification.isFilter)
                })
            }
        }

        binding.logo.apply {
            setImageDrawable(notification.packageIcon ?: context.getDrawable(R.drawable.ic_baseline_image_not_supported))
            setOnClickListener {
                context.startActivity(
                    Intent(context, PackageInfoActivity::class.java).apply {
                        putExtra("id", notification.packageId)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                )
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<NotificationHistoryViewModel>() {
            override fun areItemsTheSame(
                oldItem: NotificationHistoryViewModel,
                newItem: NotificationHistoryViewModel
            ) = oldItem == newItem

            override fun areContentsTheSame(
                oldItem: NotificationHistoryViewModel,
                newItem: NotificationHistoryViewModel
            ) = oldItem.id == newItem.id
        }
    }

    class ViewHolder(val binding: ItemNotificationHistoryBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.item_notification_history, parent, false
            )
        )
}
