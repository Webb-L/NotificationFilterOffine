package top.webb_l.notificationfilter.offline.ui.activity.local

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageButton
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.packageDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.adapter.local.rules.ClearNotificationDataAdapter
import top.webb_l.notificationfilter.offline.adapter.local.rules.ClearOtherDataAdapter
import top.webb_l.notificationfilter.offline.adapter.local.rules.ClearPackageDataAdapter
import top.webb_l.notificationfilter.offline.adapter.local.rules.ClearRuleDataAdapter
import top.webb_l.notificationfilter.offline.base.WrapContentLinearLayoutManager
import top.webb_l.notificationfilter.offline.databinding.ActivityClearDataBinding
import top.webb_l.notificationfilter.offline.model.packages.PackageModel
import top.webb_l.notificationfilter.offline.model.packages.PackageWithNotificationSize
import top.webb_l.notificationfilter.offline.model.rules.RuleModel
import top.webb_l.notificationfilter.offline.repository.local.NotificationRepository
import top.webb_l.notificationfilter.offline.repository.local.PackageGroupRepository
import top.webb_l.notificationfilter.offline.repository.local.RuleRepository
import top.webb_l.notificationfilter.offline.ui.activity.BaseActivity
import java.io.File

class ClearDataActivity : BaseActivity() {
    private val notifications = mutableListOf<PackageWithNotificationSize>()
    private val notificationBooleans = mutableListOf<Boolean>()
    private val clearNotificationDataAdapter =
        ClearNotificationDataAdapter(notifications, notificationBooleans)

    private val packages = mutableListOf<PackageModel>()
    private val packageBooleans = mutableListOf<Boolean>()
    private val clearPackageDataAdapter = ClearPackageDataAdapter(packages, packageBooleans)

    private val packageGroups = mutableListOf<RuleModel>()
    private val packageGroupBooleans = mutableListOf<Boolean>()
    private val clearPackageGroupDataAdapter =
        ClearRuleDataAdapter(packageGroups, packageGroupBooleans)

    private val rules = mutableListOf<RuleModel>()
    private val ruleBooleans = mutableListOf<Boolean>()
    private val clearRuleDataAdapter = ClearRuleDataAdapter(rules, ruleBooleans)

    private val others = mutableListOf<File>()
    private val otherBooleans = mutableListOf<Boolean>()
    private val clearOtherDataAdapter = ClearOtherDataAdapter(others, otherBooleans)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = DataBindingUtil.setContentView<ActivityClearDataBinding>(
            this,
            R.layout.activity_clear_data
        )

        binding.toolbar.apply {
            setNavigationOnClickListener { finish() }
        }

        lifecycleScope.launch {
            initNotifications(binding)
        }
        initPackages(binding)
        initPackageGroups(binding)
        initRules(binding)
        initOthers(binding)

        /**
         * 通知数量>=3000
         */
        binding.notificationMax.setOnCheckedChangeListener { _, isChecked ->
            notifications.forEachIndexed { index, packageWithNotificationSize ->
                if (packageWithNotificationSize.size >= 3000) {
                    notificationBooleans[index] = isChecked
                }
                clearNotificationDataAdapter.notifyItemChanged(index)
            }
        }

        /**
         * 0通知的应用
         */
        binding.nullNoticeNullRule.setOnCheckedChangeListener { _, isChecked ->
            lifecycleScope.launch {
                try {
                    packages.forEachIndexed { index, packageModel ->
                        if (
                            !packageModel.isSaveNotification &&
                            notificationDataBaseDao.notificationDao.queryPackageIdBySize(
                                packageModel.id
                            ) == 0
                        ) {
                            packageBooleans[index] = isChecked
                        }
                        clearPackageDataAdapter.notifyItemChanged(index)
                    }
                } catch (_: ConcurrentModificationException) {
                }
            }
        }

        /**
         * 没有使用过的规则。
         */
        binding.ruleNotUsed.setOnCheckedChangeListener { _, isChecked ->
            lifecycleScope.launchWhenResumed {
                val unAssigned = ruleDataBaseDao.ruleDao.queryListByNotRuIds(
                    PackageGroupRepository.queryAllRUID().toList()
                )
                rules.forEachIndexed { index, ruleModel ->
                    if (
                        unAssigned.contains(ruleModel) &&
                        notificationDataBaseDao.notificationUseRuleDao.queryRUidBySize(ruleModel.rUid) == 0
                    ) {
                        ruleBooleans[index] = isChecked
                    }
                    clearRuleDataAdapter.notifyItemChanged(index)
                }
            }
        }

        /**
         * 没有使用的文件。
         */
        binding.filesNotUsed.setOnCheckedChangeListener { _, isChecked ->
            others.forEachIndexed { index, file ->
                if (file.path.indexOf("files/audio") != -1) {
                    otherBooleans[index] = isChecked
                }
                clearOtherDataAdapter.notifyItemChanged(index)
            }
        }

        /**
         * 删除数据浮动按钮。
         */
        binding.clearData.setOnClickListener {
            Snackbar.make(
                binding.container,
                getString(R.string.tip_progress),
                Snackbar.LENGTH_SHORT
            ).setAnchorView(binding.clearData).show()
            it.visibility = View.GONE
            // 记录需要删除的通知。
            val deleteNotification = mutableListOf<Int>()
            notificationBooleans.forEachIndexed { index, isChecked ->
                if (isChecked) {
                    deleteNotification.add(notifications[index].id)
                }
            }

            // 记录需要删除的应用。
            val deletePackage = mutableListOf<Int>()
            packageBooleans.forEachIndexed { index, isChecked ->
                if (isChecked) {
                    deletePackage.add(packages[index].id)
                }
            }

            // 记录需要删除的应用。
            val deletePackageGroup = mutableListOf<Long>()
            Log.e("TAG", "onCreate: $packageGroupBooleans")
            packageGroupBooleans.forEachIndexed { index, isChecked ->
                if (isChecked) {
                    deletePackageGroup.add(packageGroups[index].id)
                }
            }

            // 记录需要删除的规则。
            val deleteRule = mutableListOf<Long>()
            ruleBooleans.forEachIndexed { index, isChecked ->
                if (isChecked) {
                    deleteRule.add(rules[index].id)
                }
            }

            // 记录需要删除的文件。
            val deleteOther = mutableListOf<File>()
            otherBooleans.forEachIndexed { index, isChecked ->
                if (isChecked) {
                    deleteOther.add(others[index])
                }
            }

            lifecycleScope.launch {
                // 删除通知。
                NotificationRepository.deleteAllNotification(
                    notificationDataBaseDao.notificationDao.queryPackageAllNotification(
                        deleteNotification
                    )
                )
                // 删除应用。
                packageDataBaseDao.packageDao.deleteSelectPackage(deletePackage)
                // 删除应用。
                PackageGroupRepository.deleteByPackageGroupIds(deletePackageGroup)
                // 删除规则。
                RuleRepository.deleteSelectRule(deleteRule)
                // 删除其他。
                deleteOther.forEach { item ->
                    item.delete()
                }

                Snackbar.make(
                    binding.container,
                    getString(R.string.delete_success),
                    Snackbar.LENGTH_SHORT
                ).setAnchorView(binding.clearData).show()

                finish()
                cancel()
            }
        }
    }

    /**
     * 初始化通知数据。
     * @param binding ActivityClearDataBinding
     */
    private suspend fun initNotifications(binding: ActivityClearDataBinding) {
        notifications.clear()
        notificationBooleans.clear()

        val packageIds = mutableSetOf<Int>()
        val packageModels = packageDataBaseDao.packageDao.queryNotSaveNotificationByPackages()
        for (packageModel in packageModels) {
            packageIds.add(packageModel.id)
        }

        val notificationCounts =
            notificationDataBaseDao.notificationDao.queryCountByPackageIds(packageIds.toList())
        for (notificationCount in notificationCounts) {
            val key = packageIds.indexOf(notificationCount.key)
            val packageModel = packageModels[key]
            notifications.add(
                PackageWithNotificationSize(
                    id = packageModel.id,
                    name = packageModel.name,
                    packageName = packageModel.packageName,
                    uid = packageModel.uid,
                    isLaunch = packageModel.isLaunch,
                    isSaveNotification = packageModel.isSaveNotification,
                    size = notificationCount.value
                )
            )
        }

        if (notifications.isNotEmpty()) {
            repeat(notifications.size) {
                notificationBooleans.add(false)
            }

            clearNotificationDataAdapter.notifyItemRangeChanged(0, notifications.size)
            binding.notifications.apply {
                layoutManager = WrapContentLinearLayoutManager(context)
                adapter = clearNotificationDataAdapter
            }
        }

        binding.checkAllNotifications.setOnCheckedChangeListener { _, state ->
            repeat(notificationBooleans.size) {
                notificationBooleans[it] = state
                clearNotificationDataAdapter.notifyItemChanged(it)
            }
        }

        binding.showOrHideNotificationData.setOnClickListener {
            if (binding.notifications.visibility == View.GONE) {
                binding.notifications.visibility = View.VISIBLE
                (it as ImageButton).setImageResource(R.drawable.ic_baseline_arrow_drop_up)
                showOneContainer(binding, 0)
            } else {
                binding.notifications.visibility = View.GONE
                (it as ImageButton).setImageResource(R.drawable.ic_baseline_arrow_drop_down)
                showAllContainer(binding)
            }
        }
    }

    /**
     * 初始化规则数据。
     * @param binding ActivityClearDataBinding
     */
    private fun initPackages(binding: ActivityClearDataBinding) {
        lifecycleScope.launch {
            packages.clear()
            packageBooleans.clear()
            packages.addAll(packageDataBaseDao.packageDao.queryAllPackageByList())

            if (packages.isNotEmpty()) {
                repeat(packages.size) {
                    packageBooleans.add(false)
                }

                clearPackageDataAdapter.notifyItemRangeChanged(0, packages.size)
                binding.packages.apply {
                    layoutManager = WrapContentLinearLayoutManager(context)
                    adapter = clearPackageDataAdapter
                }
            }
            cancel()
        }

        binding.checkAllPackages.setOnCheckedChangeListener { _, state ->
            if (state) {
                Toast.makeText(
                    this,
                    getString(R.string.select_all_package),
                    Toast.LENGTH_LONG
                ).show()
            }
            repeat(packageBooleans.size) {
                packageBooleans[it] = state
                clearPackageDataAdapter.notifyItemChanged(it)
            }
        }

        binding.showOrHidePackageData.setOnClickListener {
            if (binding.packages.visibility == View.GONE) {
                binding.packages.visibility = View.VISIBLE
                (it as ImageButton).setImageResource(R.drawable.ic_baseline_arrow_drop_up)
                showOneContainer(binding, 1)
            } else {
                binding.packages.visibility = View.GONE
                (it as ImageButton).setImageResource(R.drawable.ic_baseline_arrow_drop_down)
                showAllContainer(binding)
            }
        }
    }

    /**
     * 初始化规则数据。
     * @param binding ActivityClearDataBinding
     */
    private fun initPackageGroups(binding: ActivityClearDataBinding) {
        lifecycleScope.launch {
            packageGroups.clear()
            packageGroupBooleans.clear()
            packageGroups.addAll(
                packageDataBaseDao.packageGroupDao.queryAll()
                    .map {
                        RuleModel(
                            id = it.id,
                            rUid = "",
                            uuid = "",
                            ruleName = it.description,
                            ruleDescription = ""
                        )
                    })

            if (packageGroups.isNotEmpty()) {
                repeat(packageGroups.size) {
                    packageGroupBooleans.add(false)
                }

                clearPackageGroupDataAdapter.notifyItemRangeChanged(0, packageGroups.size)
                binding.packageGroups.apply {
                    layoutManager = WrapContentLinearLayoutManager(context)
                    adapter = clearPackageGroupDataAdapter
                }
            }
            cancel()
        }

        binding.checkAllPackageGroups.setOnCheckedChangeListener { _, state ->
            repeat(packageGroupBooleans.size) {
                packageGroupBooleans[it] = state
                clearPackageGroupDataAdapter.notifyItemChanged(it)
            }
        }

        binding.showOrHidePackageGroupData.setOnClickListener {
            if (binding.packageGroups.visibility == View.GONE) {
                binding.packageGroups.visibility = View.VISIBLE
                (it as ImageButton).setImageResource(R.drawable.ic_baseline_arrow_drop_up)
                showOneContainer(binding, 2)
            } else {
                binding.packageGroups.visibility = View.GONE
                (it as ImageButton).setImageResource(R.drawable.ic_baseline_arrow_drop_down)
                showAllContainer(binding)
            }
        }
    }

    /**
     * 初始化规则数据。
     * @param binding ActivityClearDataBinding
     */
    private fun initRules(binding: ActivityClearDataBinding) {
        lifecycleScope.launch {
            rules.clear()
            ruleBooleans.clear()
            rules.addAll(ruleDataBaseDao.ruleDao.queryAll())

            if (rules.isNotEmpty()) {
                repeat(rules.size) {
                    ruleBooleans.add(false)
                }

                clearRuleDataAdapter.notifyItemRangeChanged(0, rules.size)
                binding.rules.apply {
                    layoutManager = WrapContentLinearLayoutManager(context)
                    adapter = clearRuleDataAdapter
                }
            }
            cancel()
        }

        binding.checkAllRules.setOnCheckedChangeListener { _, state ->
            repeat(ruleBooleans.size) {
                ruleBooleans[it] = state
                clearRuleDataAdapter.notifyItemChanged(it)
            }
        }

        binding.showOrHideRuleData.setOnClickListener {
            if (binding.rules.visibility == View.GONE) {
                binding.rules.visibility = View.VISIBLE
                (it as ImageButton).setImageResource(R.drawable.ic_baseline_arrow_drop_up)
                showOneContainer(binding, 3)
            } else {
                binding.rules.visibility = View.GONE
                (it as ImageButton).setImageResource(R.drawable.ic_baseline_arrow_drop_down)
                showAllContainer(binding)
            }
        }
    }

    /**
     * 初始化其他数据。
     * @param binding ActivityClearDataBinding
     */
    private fun initOthers(binding: ActivityClearDataBinding) {
        lifecycleScope.launch {
            others.clear()
            otherBooleans.clear()
            others.addAll(RuleRepository.queryRingtoneUseFilesByList())
            try {
                File("${binding.root.context.filesDir}/datastore").listFiles()
                    ?.let { others.addAll(it) }
                others.add(File("${binding.root.context.dataDir}/shared_prefs/config.xml"))
                others.add(File("${binding.root.context.dataDir}/shared_prefs/top.webb_l.notificationfilter.offline_preferences.xml"))
            } catch (e: NullPointerException) {
            }
            if (others.isNotEmpty()) {
                repeat(others.size) {
                    otherBooleans.add(false)
                }

                clearOtherDataAdapter.notifyItemRangeChanged(0, others.size)
                binding.others.apply {
                    layoutManager = WrapContentLinearLayoutManager(context)
                    adapter = clearOtherDataAdapter
                }
            }
            cancel()
        }

        binding.checkAllOthers.setOnCheckedChangeListener { _, state ->
            repeat(otherBooleans.size) {
                otherBooleans[it] = state
                clearOtherDataAdapter.notifyItemChanged(it)
            }
        }

        binding.showOrHideOtherData.setOnClickListener {
            if (binding.others.visibility == View.GONE) {
                binding.others.visibility = View.VISIBLE
                (it as ImageButton).setImageResource(R.drawable.ic_baseline_arrow_drop_up)
                showOneContainer(binding, 4)
            } else {
                binding.others.visibility = View.GONE
                (it as ImageButton).setImageResource(R.drawable.ic_baseline_arrow_drop_down)
                showAllContainer(binding)
            }
        }
    }

    /**
     * 显示某个。
     * @param binding ActivityClearDataBinding
     */
    private fun showOneContainer(binding: ActivityClearDataBinding, showIndex: Int) {
        val containers = listOf<View>(
            binding.notificationContainer,
            binding.packageContainer,
            binding.packageGroupContainer,
            binding.ruleContainer,
            binding.otherContainer
        )
        containers.forEachIndexed { index, view ->
            view.visibility = if (showIndex == index) View.VISIBLE else View.GONE
        }
    }

    /**
     * 显示所有。
     * @param binding ActivityClearDataBinding
     */
    private fun showAllContainer(binding: ActivityClearDataBinding) {
        binding.notificationContainer.visibility = View.VISIBLE
        binding.packageContainer.visibility = View.VISIBLE
        binding.packageGroupContainer.visibility = View.VISIBLE
        binding.ruleContainer.visibility = View.VISIBLE
        binding.otherContainer.visibility = View.VISIBLE
    }
}