package top.webb_l.notificationfilter.offline.viewmodel.local.rules

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import kotlinx.coroutines.flow.MutableStateFlow
import top.webb_l.notificationfilter.offline.paging.local.rules.RuleErrorPagingSource

class RuleErrorViewModel(
    var rUid: String? = null,
    application: Application
) : AndroidViewModel(application) {
    val checkErrorType = MutableStateFlow(mutableSetOf<Short>(0, 1, 2))
    val ruleList = Pager(PagingConfig(pageSize = 10)) {
        RuleErrorPagingSource(checkErrorType.value, rUid, application)
    }.flow.cachedIn(viewModelScope)
}
