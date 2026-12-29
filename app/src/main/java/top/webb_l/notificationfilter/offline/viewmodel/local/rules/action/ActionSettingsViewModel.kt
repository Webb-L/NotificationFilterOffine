package top.webb_l.notificationfilter.offline.viewmodel.local.rules.action

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow

class ActionSettingsViewModel(
    val actionName: String,
    val actionValue: Short,
    val actionIcon: Int,
    val isEnabled: Boolean = true
) : ViewModel() {
    val delay = MutableStateFlow(0F)
    val screenType = mutableStateListOf<Int>()
    val runRandomCount = MutableStateFlow(3F)
    val runRandomCountFail = MutableStateFlow(0F)
    val isFailedExec = MutableStateFlow(false)
    var runDateRanges = "0, 1, 2, 3, 4, 5, 6"
    var runTimeRanges = ""
}