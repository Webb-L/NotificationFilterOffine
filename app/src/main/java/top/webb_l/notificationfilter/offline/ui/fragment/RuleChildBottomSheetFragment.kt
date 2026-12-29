package top.webb_l.notificationfilter.offline.ui.fragment

import android.annotation.SuppressLint
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.PopupMenu
import androidx.databinding.DataBindingUtil
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleDetailedInfo
import top.webb_l.notificationfilter.offline.data.RuleEventData
import top.webb_l.notificationfilter.offline.data.RuleRangeData
import top.webb_l.notificationfilter.offline.databinding.FragmentRuleChildBottomSheetBinding
import top.webb_l.notificationfilter.offline.repository.local.RuleRepository
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.ImportExportRulesActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.RuleEditActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.RuleEditorActivity
import top.webb_l.notificationfilter.offline.ui.activity.local.rules.RuleErrorActivity
import top.webb_l.notificationfilter.offline.userDataStore

class RuleChildBottomSheetFragment(
    private val rUid: String,
) : BottomSheetDialogFragment() {
    private var _binding: FragmentRuleChildBottomSheetBinding? = null
    private val binding get() = _binding!!
    private var state = true
    private val mainScope = MainScope()
    private var ruleDetailed = RuleDetailedInfo.createNull()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding =
            DataBindingUtil.inflate(
                inflater,
                R.layout.fragment_rule_child_bottom_sheet,
                container,
                false
            )
        return _binding?.root!!
    }

    @SuppressLint("UseCompatLoadingForDrawables", "ResourceType")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.ruleDetailed = ruleDetailed
        binding.lifecycleOwner = this@RuleChildBottomSheetFragment
        binding.loading.visibility = View.VISIBLE
        mainScope.launch {
            try {
                ruleDetailed =
                    ruleDataBaseDao.ruleDao.queryRuleDetailedByRUid(rUid).toRuleDetailedInfo()
                binding.ruleDetailed = ruleDetailed
                initViewData(ruleDetailed)
                binding.loading.visibility = View.GONE

                binding.isUse.setOnCheckedChangeListener { _, state ->
                    mainScope.launch {
                        ruleDataBaseDao.ruleDao.updateUseState(rUid, state)
                        RulesFragment.updateListState.value = (1..999).random()
                        cancel()
                    }
                }
//                binding.isFixed.setOnCheckedChangeListener { _, state ->
//                    mainScope.launch {
//                        ruleDataBaseDao.ruleDao.updateFixedState(rUid, state)
//                        RulesFragment.updateListState.value = (1..999).random()
//                        cancel()
//                    }
//                }
                binding.isLocking.setOnCheckedChangeListener { _, state ->
                    mainScope.launch {
                        ruleDataBaseDao.ruleDao.updateLockState(rUid, state)
                        RulesFragment.updateListState.value = (1..999).random()
                        cancel()
                    }
                }

                if (ruleDetailed.detailed.id == 0L) binding.ruleMenu.visibility = View.GONE

                val popupMenu = PopupMenu(requireContext(), binding.ruleMenu)
                val menu = popupMenu.menu
                popupMenu.inflate(R.menu.rule_menu)

                // 更新规则
                menu.findItem(R.id.update).isEnabled =
                    ruleDetailed.detailed.uuid == MyApplication.uuid || !TextUtils.isEmpty(
                        ruleDetailed.detailed.uuid
                    ) || ruleDetailed.detailed.price == 0.toShort()
                // 文本方式更新规则
                menu.findItem(R.id.update_editor).isEnabled =
                    ruleDetailed.detailed.uuid == MyApplication.uuid || !TextUtils.isEmpty(
                        ruleDetailed.detailed.uuid
                    ) || ruleDetailed.detailed.price == 0.toShort()
                binding.ruleMenu.setOnClickListener {
                    popupMenu.show()
                }
                popupMenu.setOnMenuItemClickListener { menuItem ->
                    lifecycleScope.launch {
                        when (menuItem.itemId) {
                            R.id.update -> startActivity(
                                Intent(
                                    context,
                                    RuleEditActivity::class.java
                                ).apply {
                                    putExtra("type", 2)
                                    putExtra("rUid", ruleDetailed.detailed.rUid)
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                })

                            R.id.update_editor -> startActivity(Intent(
                                context,
                                RuleEditorActivity::class.java
                            ).apply {
                                putExtra("rUid", rUid)
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            })

                            R.id.copy -> {
                                RuleRepository.copyRule(rUid)
                                Snackbar.make(
                                    binding.root,
                                    R.string.copy_success,
                                    Snackbar.LENGTH_SHORT
                                ).show()
                            }

                            R.id.delete -> {
                                if (ruleDetailed.detailed.isLock) return@launch
                                val packageGroups =
                                    packageDataBaseDao.packageGroupDao.queryPackageGroupsByRUID("%${rUid}%")
                                if (packageGroups.size > 1) {
                                    Snackbar.make(
                                        binding.root,
                                        getString(
                                            R.string.remove_package_group_rule_tip,
                                            packageGroups.size
                                        ),
                                        Snackbar.LENGTH_LONG
                                    )
                                        .setAction(android.R.string.ok) {
                                            lifecycleScope.launch {
                                                RuleRepository.removeRule(rUid)
                                                RulesFragment.updateListState.value =
                                                    (1..999).random()
                                                dismissAllowingStateLoss()
                                                dismiss()
                                                cancel()
                                            }
                                        }
                                        .show()
                                } else {
                                    RuleRepository.removeRule(rUid)
                                    RulesFragment.updateListState.value = (1..999).random()
                                    dismissAllowingStateLoss()
                                    dismiss()
                                    cancel()
                                }
                            }

                            R.id.export -> startActivity(Intent(
                                requireContext(),
                                ImportExportRulesActivity::class.java
                            ).apply {
                                putExtra("type", false)
                                putExtra("rUid", rUid)
                            })

                            R.id.errorLog -> startActivity(
                                Intent(
                                    context,
                                    RuleErrorActivity::class.java
                                ).apply {
                                    putExtra("rUid", rUid)
                                })
                        }
                    }
                    true
                }
            } catch (_: Exception) {
                Toast.makeText(context, R.string.no_data, Toast.LENGTH_SHORT).show()
                dismiss()
            }
            cancel()
        }
        super.onViewCreated(view, savedInstanceState)
    }

    @SuppressLint("ResourceType", "UseCompatLoadingForDrawables", "SetTextI18n")
    private fun initViewData(ruleDetailed: RuleDetailedInfo) {
        lifecycleScope.launch {
            requireContext().userDataStore.data.collect { preference ->
                MyApplication.uuid = preference[stringPreferencesKey("uuid")].toString()
            }
        }

        // 初始化规则范围。
        binding.ruleRange.removeAllViews()
        if (ruleDetailed.ranges.isEmpty()) {
            binding.rangeList.visibility = View.GONE
        } else {
            RuleRangeData.ruleRange.forEachIndexed { index, text ->
                val chip = Chip(activity).apply {
                    id = text
                    setText(text)
                    isClickable = false
                }
                ruleDetailed.ranges.forEach { range ->
                    if (range == RuleRangeData.rangeList[index]) {
                        binding.ruleRange.addView(chip)
                        binding.ruleRange.check(text)
                    }
                }
            }
        }

        // 初始化规则事件。
        binding.event.removeAllViews()
        val events = mutableSetOf<Short>()
        RuleEventData.eventName.forEachIndexed { index, event ->
            val chip = Chip(activity).apply {
                id = event
                isChecked = true
                isCheckable = true
                isClickable = false
                setText(event)
                setChipIconResource(RuleEventData.eventIcon[index])
            }
            ruleDetailed.events.forEach { action -> events.add(action) }
            if (events.contains(RuleEventData.eventList[index])) {
                binding.event.addView(chip)
            }
        }
        if (events.contains(RuleEventData.NONE))
            binding.eventList.visibility = View.GONE
    }

    override fun onStart() {
        if (ruleDetailed.detailed.id == 0L) return super.onStart()
        mainScope.launch {
            val newRuleInfoData =
                ruleDataBaseDao.ruleDao.queryRuleDetailedByRUid(rUid).toRuleDetailedInfo()
            if (newRuleInfoData != binding.ruleDetailed) {
                binding.ruleDetailed = newRuleInfoData
                RulesFragment.updateListState.value = (1..999).random()
            }
            cancel()
        }
        super.onStart()
    }


    override fun onCancel(dialog: DialogInterface) {
        state = false
        super.onCancel(dialog)
    }

    override fun onDestroyView() {
        _binding = null
        mainScope.cancel()
        super.onDestroyView()
    }
}