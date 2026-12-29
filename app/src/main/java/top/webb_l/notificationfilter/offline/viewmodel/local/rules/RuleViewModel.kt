package top.webb_l.notificationfilter.offline.viewmodel.local.rules

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import top.webb_l.notificationfilter.offline.data.RuleSimpleInfo

data class RuleViewModel(
    val info: RuleSimpleInfo,
    val count: Int,
    val isWarning: Boolean,
) : ViewModel() {
    val upgradeState = MutableStateFlow(false)
}