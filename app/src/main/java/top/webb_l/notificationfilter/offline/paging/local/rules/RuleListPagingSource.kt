package top.webb_l.notificationfilter.offline.paging.local.rules

import androidx.paging.PagingSource
import androidx.paging.PagingState
import top.webb_l.notificationfilter.offline.MyApplication.Companion.ruleDataBaseDao
import top.webb_l.notificationfilter.offline.data.RuleInfoData
import top.webb_l.notificationfilter.offline.data.RuleRangeData

class RuleListPagingSource(
    private val packageId: Int,
    private val searchContent: String,
    private val ruleRange: MutableSet<Short>,
    private val ruleEvent: MutableSet<Short>,
) : PagingSource<Int, RuleInfoData>() {
    private companion object {
        const val INITIAL_PAGE_INDEX = 0
    }

    override fun getRefreshKey(state: PagingState<Int, RuleInfoData>): Int? =
        state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, RuleInfoData> {
        val position = params.key ?: INITIAL_PAGE_INDEX
        val result = mutableListOf<RuleInfoData>()
        val rangeList = ruleDataBaseDao.ruleRangeDao.queryRUidByRange(ruleRange.toList())
        val rules = ruleDataBaseDao.ruleDao.queryRulesByRUIDAndSearchName(
            ruleDataBaseDao.ruleWithPackageDao.queryRuIdsByPackageId(packageId), searchContent
        )
        for (rule in rules) {
            if (rangeList.contains(rule.rUid)) {
                val ruleInfoData = rule.toRuleInfoData()
                result.add(ruleInfoData)
            }
        }
        if (ruleRange.contains(RuleRangeData.NONE)) {
            for (rule in rules) {
                if (!rangeList.contains(rule.rUid)) {
                    val ruleInfoData = rule.toRuleInfoData()
                    result.add(ruleInfoData)
                }
            }
        }
        return LoadResult.Page(
            data = result,
            prevKey = null,
            nextKey = if (result.isEmpty()) null else position + 1
        )
    }
}