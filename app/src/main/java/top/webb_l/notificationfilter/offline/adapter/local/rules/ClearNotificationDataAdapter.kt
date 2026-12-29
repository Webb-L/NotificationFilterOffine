package top.webb_l.notificationfilter.offline.adapter.local.rules

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.databinding.ItemClearDataBinding
import top.webb_l.notificationfilter.offline.model.packages.PackageWithNotificationSize
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils

class ClearNotificationDataAdapter(
    private val clearData: MutableList<PackageWithNotificationSize>,
    val isChecked: MutableList<Boolean>
) :
    RecyclerView.Adapter<ClearNotificationDataAdapter.ViewHolder>() {
    class ViewHolder(val binding: ItemClearDataBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(ItemClearDataBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val packageWithNotification = clearData[position]
        val context = holder.itemView.context
        val binding = holder.binding
        binding.logo.setImageDrawable(
            ApplicationUtils(
                context,
                packageWithNotification.packageName
            ).getLogo()
        )
        binding.textView.text = context.getString(
            R.string.clear_notification_data,
            packageWithNotification.name,
            packageWithNotification.size
        )

        binding.uid.visibility = if (packageWithNotification.uid == 0) View.GONE else View.VISIBLE

        binding.checkBox.let {
            it.isChecked = isChecked[position]
            it.setOnClickListener {
                isChecked[position] = !isChecked[position]
            }
        }

    }

    override fun getItemCount(): Int = clearData.size
}