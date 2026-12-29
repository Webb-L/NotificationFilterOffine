package top.webb_l.notificationfilter.offline.adapter.local.rules

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.FragmentManager
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.base.WrapContentLinearLayoutManager
import top.webb_l.notificationfilter.offline.databinding.ItemRuleGroupBinding
import top.webb_l.notificationfilter.offline.extensions.loadLocalPackages
import top.webb_l.notificationfilter.offline.extensions.truncate
import top.webb_l.notificationfilter.offline.ui.activity.local.packages.PackageGroupEditActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.RuleEditActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.RuleSortActivity
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleViewModel

class RuleGroupAdapter :
    PagingDataAdapter<Pair<Int, List<RuleViewModel>>, RuleGroupAdapter.ViewHolder>(
        DIFF_CALLBACK
    ) {
    var fragment: FragmentManager? = null

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val context = holder.itemView.context
        val binding = holder.binding
        val item = getItem(position) ?: return

        // 加载应用
        binding.packageContainer.removeAllViews()
        val packageId = item.first
        if (packageId < 0) {
            binding.packageContainer.addView(Chip(context).apply {
                text = context.getString(R.string.not_use_rule)
                chipStrokeWidth = 0F
                chipCornerRadius = 100F
                elevation = 3F
            })
        } else {
            MainScope().launch {
                if (packageId == 0) {
                    binding.packageContainer.addView(Chip(context).apply {
                        text = context.getString(R.string.all_apps)
                        setChipIconResource(R.drawable.ic_baseline_apps)
                        chipStrokeWidth = 0F
                        chipCornerRadius = 100F
                        elevation = 3F
                    })
                    cancel()
                }
                if (packageId < 1000000) {
                    binding.packageContainer.loadLocalPackages(
                        listOf(
                            packageDataBaseDao.packageDao.queryPackageById(
                                packageId
                            )
                        ), 1
                    )
                    cancel()
                }

                val packageGroup =
                    packageDataBaseDao.packageGroupDao.queryPackageGroupById((packageId - 1000000).toLong())
                binding.packageContainer.addView(Chip(context).apply {
                    text = packageGroup.description.truncate(10)
                    chipStrokeWidth = 0F
                    chipCornerRadius = 100F
                    elevation = 3F
                    setOnClickListener {
                        context.startActivity(
                            Intent(
                                context,
                                PackageGroupEditActivity::class.java
                            ).apply {
                                putExtra("packageGroupId", packageGroup.id)
                            })
                    }
                })
                cancel()
            }
        }


        // 加载规则
        binding.rules.apply {
            adapter = RuleAdapter(item.second, fragment)
            layoutManager = WrapContentLinearLayoutManager(context)
        }

        // 菜单
        binding.menu.visibility = if (packageId < 100000) View.VISIBLE else View.GONE
        binding.menu.setOnClickListener {
            val popupMenu = PopupMenu(it.context, it)
            popupMenu.inflate(R.menu.rule_group_menu)
            popupMenu.show()
            popupMenu.setOnMenuItemClickListener { menu ->
                when (menu.itemId) {
                    R.id.createRule -> {
                        context.startActivity(
                            Intent(
                                context,
                                RuleEditActivity::class.java
                            ).apply {
                                putExtra("type", 0)
                                putExtra(
                                    "packageId",
                                    packageId
                                )
                            })
                    }

                    R.id.ruleSort -> {
                        MainScope().launch {
                            context.startActivity(
                                Intent(
                                    context,
                                    RuleSortActivity::class.java
                                ).apply {
                                    putExtra("packageId", packageId)
                                })
                        }
                    }
                }
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder = ViewHolder(
        DataBindingUtil.inflate(
            LayoutInflater.from(parent.context),
            R.layout.item_rule_group,
            parent,
            false
        )
    )

    class ViewHolder(val binding: ItemRuleGroupBinding) : RecyclerView.ViewHolder(binding.root)

    companion object {
        private val DIFF_CALLBACK =
            object : DiffUtil.ItemCallback<Pair<Int, List<RuleViewModel>>>() {
                override fun areItemsTheSame(
                    oldItem: Pair<Int, List<RuleViewModel>>,
                    newItem: Pair<Int, List<RuleViewModel>>
                ): Boolean = oldItem == newItem

                override fun areContentsTheSame(
                    oldItem: Pair<Int, List<RuleViewModel>>,
                    newItem: Pair<Int, List<RuleViewModel>>
                ): Boolean = oldItem.first == newItem.first && oldItem.second == newItem.second
            }
    }
}