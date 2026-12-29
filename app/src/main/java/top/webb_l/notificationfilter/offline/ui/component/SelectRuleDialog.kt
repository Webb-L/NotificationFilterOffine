package top.webb_l.notificationfilter.offline.ui.component

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import androidx.core.widget.addTextChangedListener
import androidx.databinding.DataBindingUtil
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.adapter.component.SelectRuleAdapter
import top.webb_l.notificationfilter.offline.base.WrapContentLinearLayoutManager
import top.webb_l.notificationfilter.offline.data.RuleSimpleInfo
import top.webb_l.notificationfilter.offline.databinding.ComponentSelectPackagesBinding

class SelectRuleDialog(context: Context, private val ruIds: Collection<String> = setOf()) :
    MaterialAlertDialogBuilder(context) {
    private val mainScope = MainScope()
    private val ruleAdapter = SelectRuleAdapter()
    val binding: ComponentSelectPackagesBinding by lazy {
        DataBindingUtil.inflate(
            LayoutInflater.from(context), R.layout.component_select_packages, null, false
        )
    }

    init {
        loadRules("")

        binding.search.addTextChangedListener {
            val text = it.toString()
            loadRules(text)
        }

        binding.recyclerView.apply {
            layoutManager = WrapContentLinearLayoutManager(context)
            adapter = ruleAdapter
        }

        setTitle(R.string.select_rules)
        setView(binding.root)
        setNegativeButton(android.R.string.cancel) { _, _ -> }
    }

    /**
     * 加载所有规则。
     * @param text String
     */
    private fun loadRules(text: String) {
        ruleAdapter.rules.clear()
        binding.loading.visibility = View.VISIBLE
        mainScope.launch {
            ruleAdapter.rules.addAll(
                ruleDataBaseDao.ruleDao.querySimpleRulesByRuleNameAndNotRuIds(
                    ruIds,
                    "%${text}%"
                )
            )
            ruleAdapter.notifyItemChanged(0, ruleAdapter.rules.size)
            binding.loading.visibility = View.GONE
            cancel()
        }
    }

    /**
     * 获取所有选中的规则。
     * @return MutableListOf<RuleModel>
     */
    fun getSelectRules() = mutableListOf<RuleSimpleInfo.RuleSimple>().apply {
        addAll(ruleAdapter.rules.filter { getSelectRuIds().contains(it.rUid) })
    }

    /**
     * 获取所有选中规则的rUIds。
     * @return List<String>
     */
    fun getSelectRuIds() = ruleAdapter.selectRuIds.toList()
}