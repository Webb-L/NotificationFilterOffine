package top.webb_l.notificationfilter.offline.adapter.local.rules.action.config

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.result.ActivityResultLauncher
import androidx.recyclerview.widget.RecyclerView
import top.webb_l.notificationfilter.offline.databinding.ItemRuleStartShortcutActionConfigBinding
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.RuleStartShortcutActionConfigViewModel

class RuleStartShortcutActionConfigAdapter :
    RecyclerView.Adapter<RuleStartShortcutActionConfigAdapter.ViewHolder>() {
    lateinit var registerForActivityResultShortcut: ActivityResultLauncher<Intent>
    val shortcuts: MutableList<RuleStartShortcutActionConfigViewModel> = mutableListOf()

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val vm = shortcuts[position]
        val context = holder.itemView.context
        val binding = holder.binding
        binding.vm = vm
        binding.icon.setImageDrawable(
            ApplicationUtils(
                context,
                vm.packageName
            ).getLogo()
        )

    }

    override fun getItemCount(): Int = shortcuts.size

    class ViewHolder(val binding: ItemRuleStartShortcutActionConfigBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            ItemRuleStartShortcutActionConfigBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
}