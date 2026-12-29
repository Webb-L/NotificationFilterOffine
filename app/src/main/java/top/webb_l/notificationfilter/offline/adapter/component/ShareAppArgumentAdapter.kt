package top.webb_l.notificationfilter.offline.adapter.component

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.databinding.ItemRuleEventShareAppConfigBinding
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.EventShareAppConfigViewModel

class ShareAppArgumentAdapter(val configs: MutableList<EventShareAppConfigViewModel> = mutableListOf()) :
    RecyclerView.Adapter<ShareAppArgumentAdapter.ViewHolder>() {
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val binding = holder.binding
        val viewModel = configs[position]
        binding.viewModel = viewModel
        (binding.configTypeValue.editText as MaterialAutoCompleteTextView).apply {
            val stringArray = resources.getStringArray(R.array.share_app_argument)
            setSimpleItems(stringArray)
            setOnItemClickListener { _, _, position, _ ->
                viewModel.valueType.value = stringArray[position]
            }
        }

        binding.configValue.editText?.addTextChangedListener {
            val text = it.toString()
            viewModel.value.value = text
            if (text.isEmpty()) return@addTextChangedListener
            try {
                binding.configValue.isErrorEnabled = false
                binding.configValue.error = ""
                when (viewModel.valueType.value) {
                    "int" -> text.toInt()
                    "short" -> text.toShort()
                    "long" -> text.toLong()
                    "byte" -> text.toByte()
                    "boolean" -> text.toBoolean()
                    "float" -> text.toFloat()
                    "double" -> text.toDouble()
                }
            } catch (e: Exception) {
                binding.configValue.isErrorEnabled = true
                binding.configValue.error = e.message
            }
        }

        binding.remove.setOnClickListener {
            if (configs.size > 1) {
                configs.remove(viewModel)
                notifyItemRemoved(position)
                notifyItemRangeChanged(0, itemCount)
            }
        }
        binding.add.setOnClickListener {
            configs.add(EventShareAppConfigViewModel("", "string", ""))
            notifyItemRangeChanged(0, itemCount)
        }
    }

    class ViewHolder(val binding: ItemRuleEventShareAppConfigBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            ItemRuleEventShareAppConfigBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )

    override fun getItemCount(): Int = configs.size
}