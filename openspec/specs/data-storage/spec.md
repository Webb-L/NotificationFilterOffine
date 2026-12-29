# data-storage Specification

## Purpose

记录离线版四个 Room 数据库的职责、当前版本和已注册的迁移路径。修改存储结构时，以对应数据库的实体与迁移代码为准。

| 文件 | 当前版本 | 内容 | 迁移路径 | 导出结构 |
| --- | --- | --- | --- | --- |
| [rules.db](../../../app/src/main/java/top/webb_l/notificationfilter/offline/model/RuleDatabase.kt) | 8 | 规则、范围、动作、应用关联、错误记录 | 1 至 8 逐版迁移 | 是 |
| [packages.db](../../../app/src/main/java/top/webb_l/notificationfilter/offline/model/PackageDatabase.kt) | 3 | 应用、分组、成员关系 | 1 → 2 → 3 | 否 |
| [notifications.db](../../../app/src/main/java/top/webb_l/notificationfilter/offline/model/NotificationDatabase.kt) | 2 | 通知和命中规则的关联 | 1 → 2 | 是 |
| [tasks.db](../../../app/src/main/java/top/webb_l/notificationfilter/offline/model/TaskDatabase.kt) | 1 | 任务配置、剩余次数 | 尚无迁移 | 否 |

## Requirements

### Requirement: 分库保存并按业务标识关联

应用 SHALL 分别打开四个数据库。规则通过 `rUid` 标识，跨库引用应用和分组时使用对应的 `packageId` 和 `packageGroupId`。

#### Scenario: 读取已有应用的规则

- **WHEN** 应用库中某记录的本地 ID 为 42，规则库中有一条针对该 ID 的已启用包含规则
- **THEN** 按该应用查询候选规则时，使用 ID 42 查询规则关联，再按规则的 `rUid` 读取详情

### Requirement: 兼容已有数据库升级

规则库和应用库 SHALL 使用显式迁移更新表结构。通知库已注册 1 → 2 迁移。通知库和任务库在缺少迁移路径时允许 Room 破坏性重建。

#### Scenario: 将规则库从版本 7 升至 8

- **WHEN** 旧库中的 `ruleWithPackage` 记录尚无分组字段
- **THEN** 新增非空整数列 `packageGroupId`，旧关联默认值为 `0`，原应用与规则标识保持不变

#### Scenario: 将应用库从版本 1 升至 3

- **WHEN** 升级包含已有应用和分组的版本 1 数据库
- **THEN** 先为 `packageGroup` 增加 `isFixed`，再为 `package` 增加 `isSystem`，两列的历史记录默认值均为 `0`

#### Scenario: 补齐通知展示字段

- **WHEN** 版本 1 的通知表缺少模板、图标、进度、摘要、图片及聊天字段
- **THEN** 1 → 2 迁移补齐这组文本列，旧行的新字段默认为空字符串

### Requirement: 保留离线版旧表的兼容性

版本 8 的规则库 SHALL 保留 `ruleShareToServerActionConfig` 和 `shareToServerLog` 两张旧表。当前 DAO 仅提供按规则和整表删除方法。

#### Scenario: 删除一条含旧配置的未锁定规则

- **WHEN** 通过 `RuleRepository.removeRule` 成功删除该规则
- **THEN** 同一 `rUid` 的旧配置和日志一并清理，其他规则的旧记录不受影响

## 源码与验证

- [MyApplication](../../../app/src/main/java/top/webb_l/notificationfilter/offline/MyApplication.kt)提供各库入口，[RuleRepository](../../../app/src/main/java/top/webb_l/notificationfilter/offline/repository/local/RuleRepository.kt)负责关联数据的写入与清理。跨库操作需分别检查各库结果，不能假设一次事务会覆盖全部数据库。
- 在 [Room 历史结构](../../../app/schemas/) 中按完整包名和版本选样本。当前 `.offline` 命名空间只有规则库 v8、通知库 v2 的快照。旧包名下的文件需先核对表结构，应用库和任务库需另备测试旧库。
- 变更实体时，为受影响的库提升版本并注册迁移。在隔离环境分别测试全新建库和旧库升级，核对行数、主键、字段默认值与关联。使用合成数据，避免在真实用户库上试验破坏性重建。
