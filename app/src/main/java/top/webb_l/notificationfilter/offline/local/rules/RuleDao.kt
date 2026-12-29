package top.webb_l.notificationfilter.offline.local.rules

import androidx.room.*
import top.webb_l.notificationfilter.offline.data.RuleDetailedInfo
import top.webb_l.notificationfilter.offline.data.RuleSimpleInfo
import top.webb_l.notificationfilter.offline.model.rules.RuleModel

@Dao
interface RuleDao {
    /**
     * 插入单条规则
     * @param data RuleModel
     * @return Long
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(data: RuleModel): Long

    /**
     * 插入多条规则
     * @param data RuleModel
     * @return List<Long>
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg data: RuleModel): List<Long>

    /**
     * 删除单条数据
     * @param data RuleModel
     */
    @Delete
    suspend fun delete(data: RuleModel)

    /**
     * 删除多条数据
     * @param data RuleModel
     */
    @Delete
    suspend fun delete(vararg data: RuleModel)

    /**
     * 删除所有数据
     */
    @Query("delete from rule")
    suspend fun deleteAll()

    /**
     * 根据rUid删除规则。
     * @param rUid String
     */
    @Query("delete from rule where rUid = :rUid")
    suspend fun deleteByRUid(rUid: String)

    /**
     * 更新单条数据
     * @param data RuleModel
     */
    @Update
    suspend fun update(data: RuleModel)

    /**
     * 更新多条数据
     * @param data RuleModel
     */
    @Update
    suspend fun update(vararg data: RuleModel)

    /**
     * 更新规则锁定状态。
     * @param rUid String
     * @param state Boolean
     */
    @Query("update rule set isLocking = :state where rUid = :rUid")
    suspend fun updateLockState(rUid: String, state: Boolean)

    /**
     * 更新规则版本。
     * @param rUid String
     * @param versionCode Int
     */
    @Query("update rule set versionCode = :versionCode where rUid = :rUid")
    suspend fun updateVersion(rUid: String, versionCode: Int)

    /**
     * 更新规则置顶状态。
     * @param rUid String
     * @param state Boolean
     */
    @Query("update rule set isFixed = :state where rUid = :rUid")
    suspend fun updateFixedState(rUid: String, state: Boolean)

    /**
     * 更新规则置顶状态。
     * @param rUid String
     * @param state Boolean
     */
    @Query("update rule set isUse = :state where rUid = :rUid")
    suspend fun updateUseState(rUid: String, state: Boolean)

    /**
     * 查询所有规则数量。
     * @return Int
     */
    @Query("select count(*) from rule")
    suspend fun queryAllRuleByInt(): Int

    /**
     * 查询唯一RUid。
     *
     * @param rUid String
     * @return String?
     */
    @Query("select rUid from rule where rUid = :rUid limit 1")
    suspend fun queryUniqueRuleByRUid(rUid: String): String?

    /**
     * 根据rUid查询规则名称。
     *
     * @param rUid String
     * @return String?
     */
    @Query("select ruleName from rule where rUid = :rUid limit 1")
    suspend fun queryUniqueRuleByRuleName(rUid: String): String?

    /**
     * 根据id查询规则
     *
     * @param id Long
     * @return RuleModel
     */
    @Query("select * from rule where id = :id limit 1")
    suspend fun queryIdByRule(id: Long): RuleModel

    /**
     * 根据RUid查询数据
     *
     * @param rUid String
     * @return RuleModel
     */
    @Query("select * from rule where rUid = :rUid limit 1")
    suspend fun queryRUidByRule(rUid: String): RuleModel?

    /**
     * 将所有规则uuid设置为空。
     */
    @Query("update rule set uuid =''")
    suspend fun upgradeV1Rule()

    /**
     * 将所有规则isUpload设置为0。
     */
    @Query("update rule set isUpload ='0'")
    suspend fun upgradeV1Rule2()

    /**
     * 按照RuId查询规则。
     * @param ruIds List<String>
     * @return List<RuleModel>
     */
    @Query("select * from rule where rUid in (:ruIds)")
    suspend fun queryListByRuIds(ruIds: List<String>): List<RuleModel>

    /**
     * 按照RuId查询规则。
     * @param ruIds List<String>
     * @return List<RuleModel>
     */
    @Query("select * from rule where rUid in (:ruIds) and isUse = 1")
    suspend fun queryRulesByRuIdsUse(ruIds: List<String>): List<RuleModel>

    /**
     * 按照RuId查询规则。
     * @param ruIds Collection<String>
     * @return : List<RuleSimpleInfo.RuleSimple>
     */
    @Query("select rUid,ruleName,ruleDescription,isUse,isFixed,isLocking from rule where rUid in (:ruIds)")
    suspend fun querySimpleListByRuIds(ruIds: Collection<String>): List<RuleSimpleInfo.RuleSimple>

    /**
     * 按照RuId查询规则。
     * @param rUid String
     * @return : List<RuleSimpleInfo.RuleSimple>
     */
    @Query("select rUid,ruleName,ruleDescription,isUse,isFixed,isLocking from rule where rUid = :rUid")
    suspend fun querySimpleByRUID(rUid: String): RuleSimpleInfo.RuleSimple?

    /**
     * 按照RuId和Lock状态查询规则。
     * @param ruId List<String>
     * @return List<RuleSimpleInfo.RuleSimple>
     */
    @Query("select rUid,ruleName,ruleDescription,isUse,isFixed,isLocking from rule where rUid == :ruId and isUse = :isUse")
    suspend fun querySimpleRuleByRUIDAndUse(
        ruId: String,
        isUse: Boolean,
    ): RuleSimpleInfo.RuleSimple?

    /**
     * 按照RuId和Lock状态查询规则。
     * @param ruId List<String>
     * @return List<RuleSimpleInfo.RuleSimple>
     */
    @Query("select rUid,ruleName,ruleDescription,isUse,isFixed,isLocking from rule where rUid == :ruId and isLocking = :isLock")
    suspend fun querySimpleRuleByRUIDAndLock(
        ruId: String,
        isLock: Boolean,
    ): RuleSimpleInfo.RuleSimple?

    /**
     * 查询所有规则。
     * @return List<RuleModel>
     */
    @Query("select * from rule where rUid != :rid order by ruleName")
    suspend fun queryAll(rid: String): List<RuleModel>

    /**
     * 查询所有。
     * @return List<RuleModel>
     */
    @Query("select * from rule")
    suspend fun queryAll(): List<RuleModel>

    /**
     * 根据RUID和RuleName搜索规则。
     */
    @Query("select * from rule where rUid in (:rUIDs) and ruleName like :searchContent")
    suspend fun queryRulesByRUIDAndSearchName(
        rUIDs: List<String>,
        searchContent: String
    ): List<RuleModel>

    /**
     * 查询不等于给定的ruIds。
     * @param ruIds Collection<String>
     * @return List<RuleModel>
     */
    @Query("select * from rule where rUid not in (:ruIds)")
    suspend fun queryListByNotRuIds(ruIds: Collection<String>): List<RuleModel>

    /**
     * 查询不等于给定的ruIds。
     * @param ruIds Collection<String>
     * @return List<RuleSimpleInfo.RuleSimple>
     */
    @Query("select rUid,ruleName,ruleDescription,isUse,isFixed,isLocking from rule where rUid not in (:ruIds)")
    suspend fun querySimpleListByNotRuIds(ruIds: Collection<String>): List<RuleSimpleInfo.RuleSimple>

    /**
     * 根据ruleName和rUIds查询出没有使用的规则。
     * @param notRuIds Collection<String>
     * @param text String
     * @return List<RuleModel>
     */
    @Query("select rUid,ruleName,ruleDescription,isUse,isFixed,isLocking from rule where rUid not in (:notRuIds) and ruleName like :text order by ruleName")
    suspend fun querySimpleRulesByRuleNameAndNotRuIds(
        notRuIds: Collection<String>,
        text: String
    ): List<RuleSimpleInfo.RuleSimple>

    /**
     *
     */
    @Query("select id,uuid,rUid,versionCode,price,ruleName,ruleDescription,ruleChannelType,ruleChannel,ruleMatchType,ruleNotificationType,ruleNotification,ruleTitleType,ruleTitle,ruleSubTitleType,ruleSubTitle,ruleContentType,ruleContent,ruleButtonType,ruleButton,isUse,isLocking,isUpload,isAutoUpgrade,isFixed from rule where rUid = :rUid")
    suspend fun queryRuleDetailedByRUid(rUid: String): RuleDetailedInfo.RuleDetailed

    @Query("select * from rule where rUid = :rUid")
    suspend fun queryRuleByRUid(rUid: String): RuleModel

    /**
     * 查询规则锁定状态。
     * @param rUid String
     * @return Boolean
     */
    @Query("select isLocking from rule where rUid = :rUid limit 0, 1")
    suspend fun queryLockByRUid(rUid: String): Boolean

    /**
     * 根据Id查询RUid。
     * @param id Long
     * @return String
     */
    @Query("select rUid from rule where id = :id limit 0, 1")
    suspend fun queryIdByRUid(id: Long): String

    /**
     * 根据rUid查询id。
     * @param rUid String
     * @return Long
     */
    @Query("select id from rule where rUid = :rUid limit 0, 1")
    suspend fun queryIdByRUid(rUid: String): Long?

    /**
     * 根据rUid查询MatchType。
     * @param rUid String
     * @return Int
     */
    @Query("select ruleMatchType from rule where rUid = :rUid limit 1")
    suspend fun queryMatchTypeByRUid(rUid: String): Int

    /**
     * 根据RUIds查询ruleName
     * @param ruIds List<String>
     * @return List<String>
     */
    @Query("select ruleName from rule where rUid in (:ruIds)")
    suspend fun queryNamesByRUIds(ruIds: List<String>): List<String>

    /**
     * 根据规则名称查询。
     */
    @Query("select rUid from rule where ruleName like :searchContent order by isUse desc,isFixed desc,ruleName limit :start, :end")
    suspend fun queryRuIdsByNameAsc(
        searchContent: String,
        start: Int,
        end: Int
    ): List<String>

    /**
     * 根据规则名称查询。
     */
    @Query("select rUid from rule where ruleName like :searchContent order by isUse desc,isFixed desc,ruleName desc limit :start, :end")
    suspend fun queryRuIdsByNameDesc(
        searchContent: String,
        start: Int,
        end: Int
    ): List<String>

    /**
     * 根据规则名称查询。
     */
    @Query("select rUid from rule where ruleDescription like :searchContent order by isUse desc,isFixed desc,ruleDescription limit :start, :end")
    suspend fun queryRuIdsByDescriptionAsc(
        searchContent: String,
        start: Int,
        end: Int
    ): List<String>

    /**
     * 根据规则名称查询。
     */
    @Query("select rUid from rule where ruleDescription like :searchContent order by isUse desc,isFixed desc,ruleDescription desc limit :start, :end")
    suspend fun queryRuIdsByDescriptionDesc(
        searchContent: String,
        start: Int,
        end: Int
    ): List<String>

    /**
     * 查询免费规则。
     * @return List<RuleModel>
     */
    @Query("select * from rule where price == 0")
    suspend fun queryRulesByFree(): List<RuleModel>


    /**
     * 根据rUid查询规则名称。
     * @param rUid String
     * @return String?
     */
    @Query("select ruleName from rule where rUid = :rUid")
    suspend fun queryNameByRuId(rUid: String): String?

    /**
     * 查询所有规则
     * @return List<RuleSimpleInfo.RuleSimple>
     */
    @Query("select rUid,ruleName,ruleDescription,isUse,isFixed,isLocking from rule order by ruleName")
    suspend fun querySimples(): List<RuleSimpleInfo.RuleSimple>

    /**
     * 根据RuIds查询rUid和ruleName。
     * @param rUIds List<String>
     * @return List<RuleSimpleInfo.RuleSimple>
     */
    @Query("select rUid,ruleName,ruleDescription,isUse,isFixed,isLocking from rule where rUid in (:rUIds)")
    suspend fun queryRUidNameByRuIds(rUIds: List<String>): List<RuleSimpleInfo.RuleSimple>

    /**
     * 根据RuIds和使用状态查询规则。
     * @param rUIds List<String>
     * @param isUse Boolean
     * @return List<RuleModel>
     */
    @Query("select * from rule where rUid in (:rUIds) and isUse = :isUse")
    suspend fun queryRulesByRuIdsUseStatus(rUIds: List<String>, isUse: Boolean): List<RuleModel>
}