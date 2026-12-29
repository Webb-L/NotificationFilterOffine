package top.webb_l.notificationfilter.offline.adapter.local.rules

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import top.webb_l.notificationfilter.offline.databinding.ItemClearDataBinding
import top.webb_l.notificationfilter.offline.model.packages.PackageModel
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils

class ClearPackageDataAdapter(
    private val clearData: MutableList<PackageModel>,
    val isChecked: MutableList<Boolean>
) :
    RecyclerView.Adapter<ClearPackageDataAdapter.ViewHolder>() {
    class ViewHolder(val binding: ItemClearDataBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(ItemClearDataBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val packageModule = clearData[position]
        val context = holder.itemView.context
        val binding = holder.binding
        binding.logo.setImageDrawable(
            ApplicationUtils(
                context,
                packageModule.packageName
            ).getLogo()
        )
        binding.textView.text = packageModule.name

        binding.uid.visibility = if (packageModule.uid == 0) View.GONE else View.VISIBLE

        binding.checkBox.let {
            it.isChecked = isChecked[position]
            it.setOnClickListener {
                isChecked[position] = !isChecked[position]
            }
        }

    }

    override fun getItemCount(): Int = clearData.size
}