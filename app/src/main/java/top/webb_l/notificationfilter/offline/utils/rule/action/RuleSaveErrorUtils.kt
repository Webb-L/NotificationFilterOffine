package top.webb_l.notificationfilter.offline.utils.rule.action

import top.webb_l.notificationfilter.offline.MyApplication
import top.webb_l.notificationfilter.offline.R
import top.webb_l.notificationfilter.offline.data.RuleErrorTypeData
import top.webb_l.notificationfilter.offline.model.rules.other.RuleErrorModel

interface RuleSaveErrorUtils {
    /**
     * 保存错误信息。
     *  @param rUid String
     *  @param notificationId Long
     *  @param errorType Short = RuleErrorTypeData.INFO
     *  @param errorMessage String = context.getString(R.string.float_permission_tip)
     */
    suspend fun saveErrorMessage(
        rUid: String,
        notificationId: Long,
        errorType: Short = RuleErrorTypeData.INFO,
        errorMessage: String = MyApplication.myContext.getString(R.string.float_permission_tip)
    ) {
        MyApplication.ruleDataBaseDao.ruleErrorDao.insert(
            RuleErrorModel(
                rUid = rUid,
                notificationId = notificationId,
                errorType = errorType,
                errorCode = 0,
                errorMessage = errorMessage,
                createDate = System.currentTimeMillis(),
                updateDate = System.currentTimeMillis()
            )
        )
    }
}