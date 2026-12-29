package top.webb_l.notificationfilter.offline.adapter.local.notifications

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView

import top.webb_l.notificationfilter.offline.databinding.ItemNotificationFixedBinding
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.service.FilterNotificationListenerService
import top.webb_l.notificationfilter.offline.viewmodel.local.notificaitons.NotificationItemViewModel

class NotificationFixedAdapter :
    RecyclerView.Adapter<NotificationFixedAdapter.ViewHolder>() {
    private val notificationList = ArrayList<NotificationItemViewModel>()

    class ViewHolder(val binding: ItemNotificationFixedBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.item_notification_fixed, parent, false
            )
        )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val notificationItemViewModel = getItem(position)
        val context = holder.itemView.context
        holder.binding.viewModel = notificationItemViewModel
        holder.binding.icon.setImageDrawable(notificationItemViewModel.icon)

        /**
         * 隐藏固定通知.
         */
        holder.binding.sleepNotification.setOnClickListener {
            PopupMenu(
                context,
                holder.binding.sleepNotification
            ).apply {
                menuInflater.inflate(R.menu.notification_sleep_menu, menu)
                show()
                setOnMenuItemClickListener {
                    val time: Long = when (it.itemId) {
                        R.id.oneYear -> 31536000
                        R.id.oneWeek -> 604800
                        R.id.oneDay -> 86400
                        R.id.oneHour -> 3600
                        R.id.oneMinute -> 60
                        else -> 0
                    }
                    FilterNotificationListenerService.snoozeNotification(
                        notificationItemViewModel.notificationKey,
                        time * 1000
                    )
                    true
                }

            }
        }

        /**
         * 取消隐藏固定通知.
         */
        holder.binding.revivalNotification.setOnClickListener {
            PopupMenu(
                context,
                holder.binding.revivalNotification
            ).apply {
                menuInflater.inflate(R.menu.notification_revival_menu, menu)
                show()
                setOnMenuItemClickListener {
                    val time: Long = when (it.itemId) {
                        R.id.oneHour -> 3600 * 1000
                        R.id.oneMinute -> 60 * 1000
                        R.id.now -> 1
                        else -> 0
                    }
                    FilterNotificationListenerService.snoozeNotification(
                        notificationItemViewModel.notificationKey,
                        time
                    )
                    true
                }

            }
        }
    }

    private fun getItem(position: Int) = notificationList[position]

    override fun getItemCount(): Int = notificationList.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(data: ArrayList<NotificationItemViewModel>) {
        notificationList.clear()
        notificationList.addAll(data)
        notifyDataSetChanged()
    }
}