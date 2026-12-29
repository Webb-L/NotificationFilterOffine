package top.webb_l.notificationfilter.offline.adapter.local.packages

import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.databinding.ItemPackageBinding
import top.webb_l.notificationfilter.offline.repository.local.PackageRepository
import top.webb_l.notificationfilter.offline.viewmodel.local.packages.PackageViewModel

class PackageAdapter :
    PagingDataAdapter<PackageViewModel, PackageAdapter.ViewHolder>(DIFF_CALLBACK) {
    var start = 0

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<PackageViewModel>() {
            override fun areItemsTheSame(
                oldItem: PackageViewModel,
                newItem: PackageViewModel
            ) = oldItem == newItem

            override fun areContentsTheSame(
                oldItem: PackageViewModel,
                newItem: PackageViewModel
            ) = oldItem.id == newItem.id
        }
    }

    private lateinit var packageManager: PackageManager

    class ViewHolder(val packageItem: ItemPackageBinding) :
        RecyclerView.ViewHolder(packageItem.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        packageManager = parent.context.packageManager
        val inflate = DataBindingUtil.inflate<ItemPackageBinding>(
            LayoutInflater.from(parent.context),
            R.layout.item_package, parent, false
        )

        return ViewHolder(
            inflate
        )
    }

    @SuppressLint("ResourceAsColor", "UseCompatLoadingForDrawables", "Range")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val context = holder.itemView.context
        val packageViewModel = getItem(position) ?: return
        try {
            val applicationInfo =
                packageManager.getApplicationInfo(packageViewModel.packageName, 0)
            val loadIcon = applicationInfo.loadIcon(packageManager)
            holder.packageItem.icon.setImageDrawable(loadIcon)
            holder.packageItem.cardViewRoot.isChecked = false
            holder.packageItem.root.alpha = 1F
        } catch (e: Exception) {
            packageViewModel.isInstall = false
            holder.packageItem.icon.setImageDrawable(context.getDrawable(R.drawable.ic_baseline_not_interested))
            holder.packageItem.root.alpha = 0.5F
        }
        holder.packageItem.viewModel = packageViewModel
        packageViewModel.viewModelScope.launch {
            packageViewModel.loadCount()
            withContext(Dispatchers.Main) {
                holder.packageItem.invalidateAll()
            }
        }

        holder.packageItem.cardViewRoot.setOnLongClickListener {
            val popupMenu = androidx.appcompat.widget.PopupMenu(
                context,
                it,
                Gravity.CENTER,
                0,
                R.style.PopupMenuMoreCentralized
            )
            popupMenu.menuInflater.inflate(
                R.menu.package_selected_menu,
                popupMenu.menu
            )

            if (!packageViewModel.isInstall) {
                popupMenu.menu.removeItem(R.id.open_app)
                popupMenu.menu.removeItem(R.id.see_more)
            }

            popupMenu.setOnMenuItemClickListener { menu ->
                when (menu.itemId) {
                    R.id.open_app -> {
                        packageViewModel.openApp(packageViewModel.packageName)
                    }
                    R.id.copy_name -> {
                        packageViewModel.writeToClipboard(packageViewModel.name)
                    }
                    R.id.copy_package_name -> {
                        packageViewModel.writeToClipboard(packageViewModel.packageName)
                    }
                    R.id.see_more -> {
                        packageViewModel.toSelfSetting()
                    }
                    R.id.delete_package -> {
                        MaterialAlertDialogBuilder(context)
                            .setTitle(R.string.danger_text)
                            .setMessage(R.string.delete_package_tips)
                            .setNegativeButton(android.R.string.cancel) { dialog, _ ->
                                dialog.dismiss()
                            }
                            .setPositiveButton(android.R.string.ok) { dialog, _ ->
                                MainScope().launch(Dispatchers.Main) {
                                    PackageRepository.deletePackageAllData(packageViewModel.id)
                                    refresh()
                                    cancel()
                                }
                                dialog.dismiss()
                            }
                            .show()
                    }
                }
                true
            }
            popupMenu.show()
            true
        }
    }
}