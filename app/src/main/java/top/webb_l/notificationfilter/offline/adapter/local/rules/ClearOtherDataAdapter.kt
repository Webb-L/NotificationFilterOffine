package top.webb_l.notificationfilter.offline.adapter.local.rules

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import top.webb_l.notificationfilter.offline.databinding.ItemClearDataBinding
import java.io.File

class ClearOtherDataAdapter(
    private val clearData: MutableList<File>,
    val isChecked: MutableList<Boolean>
) :
    RecyclerView.Adapter<ClearOtherDataAdapter.ViewHolder>() {
    class ViewHolder(val binding: ItemClearDataBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(ItemClearDataBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val file = clearData[position]
        val context = holder.itemView.context
        val binding = holder.binding
        binding.logo.visibility = View.GONE
        binding.textView.text = file.name

        binding.checkBox.let {
            it.isChecked = isChecked[position]
            it.setOnClickListener {
                isChecked[position] = !isChecked[position]
            }
        }

    }

    override fun getItemCount(): Int = clearData.size
}