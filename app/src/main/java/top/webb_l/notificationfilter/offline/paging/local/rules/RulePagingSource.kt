package top.webb_l.notificationfilter.offline.paging.local.rules

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.google.gson.Gson
import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.MyApplication.Companion.notificationDataBaseDao
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.data.RuleEventData
import top.webb_l.notificationfilter.offline.data.RuleRangeData
import top.webb_l.notificationfilter.offline.model.rules.RuleConfig
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.AlertLocalRuleSearchViewModel
import top.webb_l.notificationfilter.offline.viewmodel.local.rules.RuleViewModel

class RulePagingSource(
    private val viewModel: AlertLocalRuleSearchViewModel
) : PagingSource<Int, Pair<Int, List<RuleViewModel>>>() {
    private var startCount = 0

    private companion object {
        const val INITIAL_PAGE_INDEX = 0
    }

    override fun getRefreshKey(state: PagingState<Int, Pair<Int, List<RuleViewModel>>>): Int =
        state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        } ?: 0

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Pair<Int, List<RuleViewModel>>> {
        val position = params.key ?: INITIAL_PAGE_INDEX
        val ruleSimples = mutableMapOf<Int, MutableList<RuleViewModel>>()
        val rUids = when (viewModel.sortColumn) {
            "name" -> when (viewModel.sortType) {
                0 -> ruleDataBaseDao.ruleDao.queryRuIdsByNameAsc(
                    "%${viewModel.searchContent}%",
                    startCount,
                    params.loadSize
                )

                else -> ruleDataBaseDao.ruleDao.queryRuIdsByNameDesc(
                    "%${viewModel.searchContent}%",
                    startCount,
                    params.loadSize
                )
            }

            "description" -> when (viewModel.sortType) {
                0 -> ruleDataBaseDao.ruleDao.queryRuIdsByDescriptionAsc(
                    "%${viewModel.searchContent}%",
                    startCount,
                    params.loadSize
                )

                else -> ruleDataBaseDao.ruleDao.queryRuIdsByDescriptionDesc(
                    "%${viewModel.searchContent}%",
                    startCount,
                    params.loadSize
                )
            }

            else -> ruleDataBaseDao.ruleDao.queryRuIdsByNameAsc(
                "%${viewModel.searchContent}%",
                startCount,
                params.loadSize
            )
        }

        for (rUid in rUids) {
            val packageIds =
                ruleDataBaseDao.ruleWithPackageDao.queryPackageIdsByRuId(rUid)
            if (packageIds.isNotEmpty()) {
                for (packageId in packageIds) {
                    if (!ruleSimples.containsKey(packageId)) {
                        ruleSimples[packageId] = mutableListOf()
                    }
                }
            }
            val packageGroupIds =
                ruleDataBaseDao.ruleWithPackageDao.queryPackageGroupIdsByRuId(rUid)
            if (packageGroupIds.isNotEmpty()) {
                for (packageGroupId in packageGroupIds) {
                    if (!ruleSimples.containsKey(1000000 + packageGroupId.toInt())) {
                        ruleSimples[1000000 + packageGroupId.toInt()] = mutableListOf()
                    }
                }
            }
            if (packageIds.isEmpty() && packageGroupIds.isEmpty()) {
                ruleSimples[-1] = mutableListOf()
            }


            when (viewModel.selectType) {
                1 -> ruleDataBaseDao.ruleDao.querySimpleRuleByRUIDAndUse(
                    rUid,
                    viewModel.selectStatus
                )

                2 -> ruleDataBaseDao.ruleDao.querySimpleRuleByRUIDAndLock(
                    rUid,
                    viewModel.selectStatus
                )

                else -> ruleDataBaseDao.ruleDao.querySimpleByRUID(rUid)
            }?.let {
                if (
                    matchFilterRange(rUid, ruleDataBaseDao.ruleDao.queryMatchTypeByRUid(rUid)) &&
                    matchFilterEvent(RuleEventData.localEvents(ruleDataBaseDao.ruleEventDao.queryRUidByEvent(rUid)))
                ) {
                    val simpleInfo = it.toRuleSimpleInfo()
                    if (packageIds.isNotEmpty()) {
                        for (packageId in packageIds) {
                            ruleSimples[packageId]?.add(
                                RuleViewModel(
                                    simpleInfo,
                                    notificationDataBaseDao.notificationUseRuleDao.queryRUidBySize(
                                        rUid
                                    ),
                                    simpleInfo.actions.contains(RuleEventData.SHARE_TO_APP) ||
                                            simpleInfo.actions.contains(RuleEventData.EASY_SHARE) ||
                                            simpleInfo.actions.contains(RuleEventData.START_SHORTCUT)
                                ).apply {
                                    upgradeState.value = MyApplication.upgradeRule.contains(rUid)
                                }
                            )
                        }
                    }

                    if (packageGroupIds.isNotEmpty()) {
                        for (packageGroupId in packageGroupIds) {
                            ruleSimples[1000000 + packageGroupId.toInt()]?.add(
                                RuleViewModel(
                                    simpleInfo,
                                    notificationDataBaseDao.notificationUseRuleDao.queryRUidBySize(
                                        rUid
                                    ),
                                    simpleInfo.actions.contains(RuleEventData.SHARE_TO_APP) ||
                                            simpleInfo.actions.contains(RuleEventData.EASY_SHARE) ||
                                            simpleInfo.actions.contains(RuleEventData.START_SHORTCUT)
                                ).apply {
                                    upgradeState.value =
                                        MyApplication.upgradeRule.contains(rUid)
                                }
                            )
                        }
                    }

                    if (packageIds.isEmpty() && packageGroupIds.isEmpty()) {
                        ruleSimples[-1]?.add(
                            RuleViewModel(
                                simpleInfo,
                                notificationDataBaseDao.notificationUseRuleDao.queryRUidBySize(
                                    rUid
                                ),
                                simpleInfo.actions.contains(RuleEventData.SHARE_TO_APP) ||
                                        simpleInfo.actions.contains(RuleEventData.EASY_SHARE) ||
                                        simpleInfo.actions.contains(RuleEventData.START_SHORTCUT)
                            ).apply {
                                upgradeState.value = MyApplication.upgradeRule.contains(rUid)
                            }
                        )
                    }
                }
            }
        }

        // 排序规则
        for (mutableEntry in ruleSimples) {
            val packageId = mutableEntry.key

            mutableEntry.setValue(mutableListOf<RuleViewModel>().apply {
                val tempRules = mutableMapOf<Int, List<RuleViewModel>>()
                tempRules[Int.MAX_VALUE] = listOf()
                for (rule in mutableEntry.value) {
                    val configJsonString =
                        ruleDataBaseDao.ruleOtherConfigDao.queryConfigByRuId(rule.info.simple.rUid)
                    if (configJsonString.isEmpty()) {
                        tempRules[Int.MAX_VALUE] = mutableListOf<RuleViewModel>().apply {
                            addAll(tempRules[Int.MAX_VALUE] ?: listOf())
                            add(rule)
                        }
                        continue
                    }
                    val config = Gson().fromJson(configJsonString, RuleConfig::class.java)

                    val sort = config.sort.filter { it.packageId == packageId }
                    if (sort.isNotEmpty()) {
                        val key = sort[0].sort
                        if (!tempRules.containsKey(key)) {
                            tempRules[key] = listOf()
                        }
                        tempRules[key] = mutableListOf<RuleViewModel>().apply {
                            addAll(tempRules[key] ?: listOf())
                            add(rule)
                        }
                    } else {
                        tempRules[Int.MAX_VALUE] = mutableListOf<RuleViewModel>().apply {
                            addAll(tempRules[Int.MAX_VALUE] ?: listOf())
                            add(rule)
                        }
                    }
                }

                for (key in tempRules.keys.sorted()) {
                    addAll((tempRules[key] ?: listOf()))
                }
            })
        }

        startCount += params.loadSize
        return try {
            LoadResult.Page(
                data = ruleSimples.toList().sortedByDescending { it.first },
                prevKey = null,
                nextKey = if (ruleSimples.isEmpty()) null else position + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    /**
     * 匹配动作范围
     *
     * @param events
     * @return
     */
    private fun matchFilterEvent(
        events: List<Short>
    ): Boolean {
        var isEvent = false
        if (
            events.size > viewModel.selectEvents.size &&
            events.containsAll(viewModel.selectEvents)
        ) isEvent = true

        if (
            events.size < viewModel.selectEvents.size &&
            viewModel.selectEvents.containsAll(events)
        ) isEvent = true

        if (
            events.size == viewModel.selectEvents.size &&
            viewModel.selectEvents.containsAll(events)
        ) isEvent = true

        return isEvent
    }

    /**
     * 匹配过滤范围
     * @param rUid String
     * @return Boolean
     */
    private suspend fun matchFilterRange(
        rUid: String,
        ruleMatchType: Int,
    ): Boolean {
        // 匹配只选择模糊匹配
        var isRange = false
        if (
            viewModel.selectMatch.size == 1 &&
            viewModel.selectMatch.contains(0) &&
            ruleMatchType == 0
        ) isRange = true
        // 匹配只选择自定义匹配
        if (
            viewModel.selectMatch.size == 1 &&
            viewModel.selectMatch.contains(1)
        ) {
            val rangeList =
                ruleDataBaseDao.ruleRangeDao.queryRUidByRange(viewModel.selectRanges.toList())

            if (rangeList.contains(rUid) && ruleMatchType == 1) isRange = true

            if (
                (viewModel.selectRanges.contains(RuleRangeData.NONE)) &&
                (!rangeList.contains(rUid) && ruleMatchType == 1)
            ) isRange = true

        }
        // 匹配只选择模糊匹配和自定义匹配
        if (viewModel.selectMatch.size == 2) isRange = true
        return isRange
    }
}