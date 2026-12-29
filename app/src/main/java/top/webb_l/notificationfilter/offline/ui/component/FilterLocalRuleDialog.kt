package top.webb_l.notificationfilter.offline.ui.component

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleEventData
import top.webb_l.notificationfilter.offline.data.RuleRangeData
import top.webb_l.notificationfilter.offline.databinding.AlertLocalRuleSearchBinding
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.AlertLocalRuleSearchViewModel

/**
 * 过滤本地规则弹框。
 */
class FilterLocalRuleDialog<T : Any, E : RecyclerView.ViewHolder>(
    context: Context,
    viewModel: AlertLocalRuleSearchViewModel,
    adapter: PagingDataAdapter<T, E>
) : MaterialAlertDialogBuilder(context) {
    init {
        val binding =
            AlertLocalRuleSearchBinding.inflate(LayoutInflater.from(context))
        binding.vm = viewModel

        initRange(
            binding.ranges,
            viewModel,
        )

        initEvent(
            binding.events,
            viewModel,
        )

        binding.filterRange.visibility =
            if (viewModel.selectMatch.contains(1))
                View.VISIBLE
            else
                View.GONE

        initStatus(binding, viewModel)

        initMatch(binding, viewModel)


        setTitle(R.string.search)
        setView(binding.root)
        setNeutralButton(R.string.reset) { dialog, _ ->
            viewModel.reset()
            adapter.refresh()
            dialog.dismiss()
        }
        setNegativeButton(android.R.string.cancel) { dialog, _ ->
            dialog.dismiss()
        }
        setPositiveButton(android.R.string.ok) { _, _ ->
            adapter.refresh()
        }
    }

    /**
     * 初始化动作。
     *
     * @param events ChipGroup
     * @param viewModel AlertLocalRuleSearchViewModel
     */
    private fun initEvent(events: ChipGroup, viewModel: AlertLocalRuleSearchViewModel) {
        events.apply {
            removeAllViews()
            RuleEventData.eventKey.forEachIndexed { index, string ->
                val chip = Chip(context).apply {
                    id = string
                    setText(string)
                    isChecked = true
                    isCheckable = true
                    setChipIconResource(RuleEventData.eventKeyIcon[index])
                    setOnCheckedChangeListener { _, isChecked ->
                        if (isChecked) {
                            viewModel.selectEvents.add(RuleEventData.eventValue[index])
                        } else {
                            viewModel.selectEvents.remove(RuleEventData.eventValue[index])
                        }
                    }
                }

                addView(chip)

                if (viewModel.selectEvents.contains(RuleEventData.eventValue[index])) check(string)
            }
        }
    }

    /**
     * 初始化过滤范围。
     *
     * @param ranges ChipGroup
     * @param viewModel AlertLocalRuleSearchViewModel
     */
    private fun initRange(ranges: ChipGroup, viewModel: AlertLocalRuleSearchViewModel) {
        ranges.apply {
            removeAllViews()
            RuleRangeData.rangeKey.forEachIndexed { index, string ->
                val chip = Chip(context).apply {
                    id = string
                    setText(string)
                    isChecked = true
                    isCheckable = true
                    setOnCheckedChangeListener { _, isChecked ->
                        if (isChecked) {
                            viewModel.selectRanges.add(RuleRangeData.rangeValue[index])
                        } else {
                            viewModel.selectRanges.remove(RuleRangeData.rangeValue[index])
                        }
                    }
                }

                addView(chip)

                if (viewModel.selectRanges.contains(RuleRangeData.rangeValue[index])) check(string)
            }
        }
    }

    /**
     * 初始化状态。
     * @param binding AlertLocalRuleSearchBinding
     * @param viewModel AlertLocalRuleSearchViewModel
     */
    private fun initStatus(
        binding: AlertLocalRuleSearchBinding,
        viewModel: AlertLocalRuleSearchViewModel
    ) {
        binding.status.apply {
            removeAllViews()
            resources.getStringArray(R.array.rule_search_status)
                .forEachIndexed { index, text ->
                    val selectStatus =
                        viewModel.selectType == index
                    val chip = Chip(context).apply {
                        id = index
                        setText(text)
                        isChecked = true
                        isCheckable = true
                        setOnClickListener {
                            viewModel.selectType = index
                        }
                    }
                    addView(chip)
                    if (selectStatus) check(index)
                }
        }
        binding.selectStatus.setOnCheckedChangeListener { _, isChecked ->
            viewModel.selectStatus = isChecked
        }
    }

    /**
     * 初始化匹配范围。
     * @param binding AlertLocalRuleSearchBinding
     * @param viewModel AlertLocalRuleSearchViewModel
     */
    private fun initMatch(
        binding: AlertLocalRuleSearchBinding,
        viewModel: AlertLocalRuleSearchViewModel
    ) {
        binding.match.apply {
            resources.getStringArray(R.array.rule_match_type)
                .forEachIndexed { index, title ->
                    addView(Chip(context).apply {
                        text = title
                        isCheckable = true
                        isCheckable = true
                        isChecked =
                            viewModel.selectMatch.contains(
                                index.toShort()
                            )
                        setOnCheckedChangeListener { _, isChecked ->
                            if (isChecked) {
                                viewModel.selectMatch.add(
                                    index.toShort()
                                )
                                if (index == 1) {
                                    binding.filterRange.visibility = View.VISIBLE
                                }
                            } else {
                                if (index == 1) {
                                    binding.filterRange.visibility = View.GONE
                                }
                                viewModel.selectMatch.remove(
                                    index.toShort()
                                )
                            }
                        }
                    })
                }
        }
    }
}