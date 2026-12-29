package top.webb_l.notificationfilter.offline.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import androidx.paging.LoadState
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleErrorCount
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.adapter.local.rules.RuleGroupAdapter
import top.webb_l.notificationfilter.offline.databinding.ViewPagerRuleLocalBinding
import top.webb_l.notificationfilter.offline.paging.local.rules.RulePagingSource
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.RuleEditActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.RuleErrorActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.task.TaskActivity
import top.webb_l.notificationfilter.offline.ui.component.FilterLocalRuleDialog
import top.webb_l.notificationfilter.offline.ui.fragment.RulesFragment
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.AlertLocalRuleSearchViewModel

class RuleViewPagerAdapter(
    private val rulesFragment: RulesFragment,
    childFragmentManager: FragmentManager,
    private val count: Int
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val adapterLocal = RuleGroupAdapter()
    private val mainScope = MainScope()

    init {
        adapterLocal.fragment = childFragmentManager
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val context = holder.itemView.context
        if (holder is ViewHolderLocal) localView(holder, context)
    }

    /**
     * 本地页面。
     * @param holder ViewHolderLocal
     * @param context Context
     */
    private fun localView(
        holder: ViewHolderLocal,
        context: Context
    ) {
        val binding = holder.binding
        binding.createRule.hide()
        val alertLocalRuleSearchViewModel = AlertLocalRuleSearchViewModel()
        val rules = Pager(PagingConfig(Int.MAX_VALUE)) {
            RulePagingSource(alertLocalRuleSearchViewModel)
        }.flow

        binding.search.setOnClickListener {
            FilterLocalRuleDialog(context, alertLocalRuleSearchViewModel, adapterLocal).show()
        }

        binding.createRule.setOnClickListener {
            val intent = Intent(context, RuleEditActivity::class.java).apply {
                putExtra("type", 0)
            }
            context.startActivity(intent)
        }

        binding.lifecycleOwner = rulesFragment
        val refreshAndMore = binding.refreshMore
        refreshAndMore.getRecyclerView().adapter =
            adapterLocal.withLoadStateFooter(MyLoadStateAdapter { adapterLocal.retry() })

        // 监听规则加载。
        adapterLocal.addLoadStateListener { loadState ->
            if (
                loadState.source.refresh is LoadState.NotLoading &&
                adapterLocal.itemCount <= 0
            ) {
                binding.maskPage.apply {
                    visibility = View.VISIBLE
                    binding.createRule.show()
                    showError(KotlinNullPointerException(context.getString(R.string.no_data)))
                }
            } else {
                if (adapterLocal.itemCount > 0) {
                    binding.maskPage.visibility = View.GONE
                    binding.createRule.show()
                }
            }
            refreshAndMore.setRefreshing(false)
        }
        refreshAndMore.getSwipeRefreshLayout().setOnRefreshListener {
            adapterLocal.refresh()
        }
        mainScope.launch {
            ruleErrorCount.value = ruleDataBaseDao.ruleErrorDao.queryAllByLong()
            rules.collectLatest {
                adapterLocal.submitData(it)
            }
        }

        binding.ruleError.setOnClickListener {
            context.startActivity(Intent(it.context, RuleErrorActivity::class.java))
        }

        binding.tasks.setOnClickListener {
            context.startActivity(Intent(context, TaskActivity::class.java))
        }

        RulesFragment.updateListState.observe(rulesFragment) {
            adapterLocal.refresh()
        }
    }

    class ViewHolderLocal(val binding: ViewPagerRuleLocalBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder =
        ViewHolderLocal(
            ViewPagerRuleLocalBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )

    override fun getItemCount(): Int = count

    override fun getItemViewType(position: Int): Int = position
}