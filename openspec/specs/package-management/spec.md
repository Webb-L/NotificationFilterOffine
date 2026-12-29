# package-management Specification

## Purpose

说明应用、分组和规则作用范围在离线版中的关系，帮助修改应用选择器、分组编辑或规则查询的开发者区分设备上的应用身份与数据库主键。

## Requirements

### Requirement: 同包名的应用按用户区分

离线版 SHALL 使用 `(packageName, uid)` 唯一标识应用，使用本地整数 `id` 关联其他记录。通知监听器通常从通知键首段读取系统用户编号，解析失败时使用 `0`。

#### Scenario: 相同包名来自两个用户

- **WHEN** 已登记 `org.example.chat` 的用户 `0`，又收到同包名用户 `10` 的通知，且系统可以查询该应用
- **THEN** 监听路径查找或创建用户 `10` 对应的记录，两个用户拥有不同的本地应用 ID

#### Scenario: 重复登记已有应用

- **WHEN** 相同包名和用户编号已存在，再调用 `savePackage`
- **THEN** 接收 `PackageManager` 的重载返回 `0`，接收应用名称的导入重载返回已有 ID，两条路径都跳过新增

### Requirement: 分组维护应用成员

分组 SHALL 通过 `packageGroupWithPackage` 关联应用。编辑已有分组时保留分组 ID，替换该组的成员关系。

#### Scenario: 更换组成员

- **WHEN** 将已有分组的成员从应用 A、B 改成 B、C 并保存
- **THEN** 再次读取该组得到 B、C，应用 A 的登记记录仍然存在

### Requirement: 保存规则时展开应用组

规则编辑器 SHALL 根据保存时的分组成员和单独选择的应用重建 `ruleWithPackage`，每条关联保留所选范围类型 `type`。

#### Scenario: 分组和手选应用重叠

- **WHEN** 分组 G 包含 A、B，用户同时手选 B、C 保存规则
- **THEN** A、B 的关联携带 G 的 ID，B 不再追加手选关联，C 的关联使用 `packageGroupId = 0`

#### Scenario: 包含模式下没有指定应用或分组

- **WHEN** 用户选择包含模式 `type = 0`，应用和分组列表均为空
- **THEN** 保存 `packageId = 0`、`packageGroupId = 0` 的全应用关联，按应用查询时将该规则纳入候选

### Requirement: 执行时合并候选规则

按应用查询 SHALL 将直接包含、全应用包含和适用的排除模式候选按 `rUid` 去重，再读取已启用的规则。

#### Scenario: 排除单个应用

- **WHEN** 已启用的规则仅有一条 `type = 1` 关联，指定应用 A
- **THEN** 查询 A 时跳过该规则，查询 B 时纳入该规则

## 源码与验证

- [应用仓库](../../../app/src/main/java/top/webb_l/notificationfilter/offline/repository/local/PackageRepository.kt)和[应用实体](../../../app/src/main/java/top/webb_l/notificationfilter/offline/model/packages/PackageModel.kt)定义查重和返回值。用同包名、不同用户编号的模拟数据验证两种重载。
- [分组编辑](../../../app/src/main/java/top/webb_l/notificationfilter/offline/viewmodel/local/packages/PackageGroupViewModel.kt)负责成员关系，[规则保存](../../../app/src/main/java/top/webb_l/notificationfilter/offline/viewmodel/local/rules/RuleEditViewModel.kt)负责作用范围。在测试库中先改组成员，再分别检查重存规则前后的关联。单独修改分组时，该编辑入口没有同步重建规则关联。
- [关联查询](../../../app/src/main/java/top/webb_l/notificationfilter/offline/local/rules/actions/configs/RuleWithPackageDao.kt)与[候选规则合并](../../../app/src/main/java/top/webb_l/notificationfilter/offline/repository/local/RuleRepository.kt)需要联合验证。目前排除查询按 `rUid` 分组却只返回一条关联。多应用排除需另设测试，不能从单应用示例推断结果。
