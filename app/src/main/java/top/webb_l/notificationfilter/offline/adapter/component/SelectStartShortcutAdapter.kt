package top.webb_l.notificationfilter.offline.adapter.component

import android.content.ComponentName
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.appcompat.app.AlertDialog
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.databinding.ItemComponentSelectPackagesBinding
import top.webb_l.notificationfilter.offline.utils.ApplicationUtils
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.action.config.RuleStartShortcutActionConfigViewModel

class SelectStartShortcutAdapter(
    private val registerForActivityResultShortcut: ActivityResultLauncher<Intent>
) : RecyclerView.Adapter<SelectStartShortcutAdapter.ViewHolder>() {
    var dialog: AlertDialog? = null
    val shortcuts: MutableList<RuleStartShortcutActionConfigViewModel> = mutableListOf()

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val context = holder.itemView.context
        val viewModel = shortcuts[position]
        val binding = holder.binding
        binding.icon.setImageDrawable(
            ApplicationUtils(
                context,
                viewModel.packageName
            ).getLogo()
        )
        binding.vm = viewModel
        binding.root.setOnClickListener {
            try {
                registerForActivityResultShortcut.launch(Intent().apply {
                    component = ComponentName(viewModel.packageName, viewModel.activity)
                })
            } catch (e: Exception) {
                Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
            }
            dialog?.dismiss()
        }
    }

    class ViewHolder(val binding: ItemComponentSelectPackagesBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.item_component_select_packages,
                parent,
                false
            )
        )

    override fun getItemCount(): Int = shortcuts.size
}