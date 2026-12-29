package top.webb_l.notificationfilter.offline.viewmodel.local.rules

import android.view.View
import androidx.lifecycle.ViewModel
import top.webb_l.notificationfilter.offline.data.RuleEventData
import top.webb_l.notificationfilter.offline.data.RuleRangeData

data class AlertLocalRuleSearchViewModel(
    var searchContent: String = "",
    var searchType: Int = 0,
    var selectMatch: MutableSet<Short> = mutableSetOf(0, 1),
    var selectRanges: MutableSet<Short> = mutableSetOf(),
    var selectEvents: MutableSet<Short> = mutableSetOf(),
    var selectType: Int = 0,
    var selectStatus: Boolean = true,
    var sortColumn: String = "name",
    var sortType: Int = 0,
) : ViewModel() {
    init {
        selectRanges.addAll(RuleRangeData.rangeValue)
        selectEvents.addAll(RuleEventData.eventValue)
    }

    fun setSearchType(view: View, value: Int) {
        searchType = value
    }

    fun setSortColumn(view: View, value: String) {
        sortColumn = value
    }

    fun setSortType(view: View, value: Int) {
        sortType = value
    }

    /**
     * 重置数据。
     */
    fun reset() {
        searchContent = ""
        searchType = 0
        selectMatch = mutableSetOf(0, 1)
        selectRanges.clear()
        selectEvents.clear()
        sortColumn = "name"
        sortType = 0
        selectRanges.addAll(RuleRangeData.rangeValue)
        selectEvents.addAll(RuleEventData.eventValue)
        selectType = 0
        selectStatus = true
    }
}