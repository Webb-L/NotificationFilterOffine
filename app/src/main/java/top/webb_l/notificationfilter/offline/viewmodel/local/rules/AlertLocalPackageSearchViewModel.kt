package top.webb_l.notificationfilter.offline.viewmodel.local.rules

import android.view.View
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow

data class AlertLocalPackageSearchViewModel(
    val searchContent: MutableStateFlow<String> = MutableStateFlow(""),
    val searchType: MutableStateFlow<Int> = MutableStateFlow(0),
    val showType: MutableStateFlow<Int> = MutableStateFlow(7),
    val sortColumn: MutableStateFlow<String> = MutableStateFlow("name"),
    val sortType: MutableStateFlow<Int> = MutableStateFlow(0),
) : ViewModel() {
    fun setSearchType(view: View, value: Int) {
        searchType.value = value
    }

    fun setShowType(view: View, value: Int) {
        showType.value = value
    }

    fun setSortColumn(view: View, value: String) {
        sortColumn.value = value
    }

    fun setSortType(view: View, value: Int) {
        sortType.value = value
    }

    /**
     * 重置数据。
     */
    fun reset() {
        searchContent.value = ""
        searchType.value = 0
        showType.value = 0
        sortColumn.value = "name"
        sortType.value = 0
    }
}