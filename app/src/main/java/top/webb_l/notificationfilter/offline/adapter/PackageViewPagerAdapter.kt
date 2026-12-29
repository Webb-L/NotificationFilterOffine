package top.webb_l.notificationfilter.offline.adapter

import android.app.Application
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.paging.LoadState
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.adapter.local.packages.PackageAdapter
import top.webb_l.notificationfilter.offline.databinding.AlertLocalPackageSearchBinding
import top.webb_l.notificationfilter.offline.databinding.ViewPagerPackageLocalBinding
import top.webb_l.notificationfilter.offline.paging.local.packages.ViewPagerPackagePagingSource
import top.webb_l.notificationfilter.offline.ui.activity.local.packages.PackageGroupActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.packages.PackageGroupEditActivity
import top.webb_l.notificationfilter.offline.ui.component.SelectPackagesDialog
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.AlertLocalPackageSearchViewModel

class PackageViewPagerAdapter(private val application: Application, private val count: Int = 3) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val adapterLocal = PackageAdapter()
    private val mainScope = MainScope()
    private var packageNameList = ArrayList<String>()

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val context = holder.itemView.context

        if (holder is ViewHolderLocal) localView(holder, context)
    }

    /**
     * 本地视图
     * @param holder ViewHolderLocal
     * @param context Context
     */
    private fun localView(
        holder: ViewHolderLocal,
        context: Context
    ) {
        val binding = holder.binding
        val searchViewModel = AlertLocalPackageSearchViewModel()
        context.packageManager?.getInstalledApplications(0)?.forEach { app ->
            packageNameList.add(app.packageName)
        }
        binding.let { bind ->
            val refreshAndMoreRecyclerView = bind.refreshAndMoreRecyclerView

            /**
             * 初始化Adapter数据
             */
            refreshAndMoreRecyclerView.getRecyclerView().adapter =
                adapterLocal.withLoadStateFooter(MyLoadStateAdapter { adapterLocal.retry() })
            val packageList = Pager(
                PagingConfig(10)
            ) {
                ViewPagerPackagePagingSource(searchViewModel, packageNameList, application)
            }.flow
            mainScope.launch {
                packageList.collect { packageViewModel ->
                    adapterLocal.submitData(packageViewModel)
                }
            }
            adapterLocal.addLoadStateListener { loadState ->
                if (
                    loadState.source.refresh is LoadState.NotLoading &&
                    adapterLocal.itemCount <= 0
                ) {
                    binding.maskPage.apply {
                        visibility = View.VISIBLE
                        showError(KotlinNullPointerException(context.getString(R.string.no_data)))
                    }
                } else {
                    if (adapterLocal.itemCount > 0) {
                        binding.maskPage.visibility = View.GONE
                    }
                }
                refreshAndMoreRecyclerView.setRefreshing(false)
            }
            /**
             * 初始化下拉刷新
             */
            val swipeRefreshLayout = refreshAndMoreRecyclerView.getSwipeRefreshLayout()
            swipeRefreshLayout.setOnRefreshListener {
                adapterLocal.refresh()
            }

            binding.search.setOnClickListener {
                val inflate =
                    AlertLocalPackageSearchBinding.inflate(LayoutInflater.from(context))
                inflate.vm = searchViewModel
                MaterialAlertDialogBuilder(context)
                    .setTitle(R.string.search)
                    .setView(inflate.root)
                    .setNeutralButton(R.string.reset) { dialog, _ ->
                        searchViewModel.reset()
                        adapterLocal.refresh()
                        dialog.dismiss()
                    }
                    .setNegativeButton(android.R.string.cancel) { dialog, _ ->
                        dialog.dismiss()
                    }
                    .setPositiveButton(android.R.string.ok) { _, _ ->
                        adapterLocal.refresh()
                    }
                    .show()
            }

            binding.createPackageGroup.setOnClickListener {
                SelectPackagesDialog(context).apply {
                    setPositiveButton(android.R.string.ok) { _, _ ->
                        if (selectPackage.isEmpty()) {
                            Toast.makeText(
                                context, context.getString(R.string.tips_please_select_application),
                                Toast.LENGTH_SHORT
                            ).show()
                            return@setPositiveButton
                        }
                        if (getSelectPackageIds().size < 2) {
                            Toast.makeText(
                                context, context.getString(R.string.tips_choose_one_more_app),
                                Toast.LENGTH_SHORT
                            ).show()
                            return@setPositiveButton
                        }
                        context.startActivity(
                            Intent(
                                context,
                                PackageGroupEditActivity::class.java
                            ).apply {
                                putExtra("packageIds", getSelectPackageIds())
                            })
                    }
                    show()
                }
            }

            binding.packageGroup.setOnClickListener {
                context.startActivity(Intent(context, PackageGroupActivity::class.java))
            }
        }
    }

    class ViewHolderLocal(val binding: ViewPagerPackageLocalBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder =
        ViewHolderLocal(
            ViewPagerPackageLocalBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )

    override fun getItemCount(): Int = count

    override fun getItemViewType(position: Int): Int = position
}