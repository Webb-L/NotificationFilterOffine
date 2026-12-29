# rule-management Specification

## Purpose

描述用户从编辑、保存、启停到删除一条本地规则的流程。规则的稳定标识是 `rUid`。数据库行号、应用 ID、分组 ID 各有用途，不能与规则标识互换。

## Requirements

### Requirement: 保存前校验

编辑器 SHALL 在写入前检查规则名称和说明。选择了需要附加参数的动作时须检查对应配置，例如点击通知按钮、打开页面或启动快捷方式。

#### Scenario: 缺少必填说明

- **WHEN** 用户已填写规则名称，但说明是空字符串，然后点击保存
- **THEN** 编辑器提示规则信息不能为空，未创建规则，也未替换应用关联

#### Scenario: 缺少动作配置

- **WHEN** 已填写名称和说明，选择了点击通知按钮动作，但按钮配置为空
- **THEN** 保存返回该动作的缺少配置提示，不进入规则写入流程

### Requirement: 新建与修改同一条规则

编辑器首次成功保存时 SHALL 为新规则生成 `rUid`。后续编辑沿用此标识，重建其应用关联，更新匹配范围、事件、输出和动作设置。没有选择动作时，以 `NONE` 记录无动作状态。

#### Scenario: 修改后重新打开

- **WHEN** 新建一条仅匹配标题的规则，保存后改为仅匹配正文并再次保存
- **THEN** 列表中仍为同一条规则，重新打开时范围只含正文，旧的标题条件不再生效

### Requirement: 已启用规则的选择与排序

系统 SHALL 按应用关联收集候选 `rUid`，只加载 `isUse = 1` 的规则。针对当前应用有排序值的规则按值升序处理，缺少排序值的规则放在末组。

#### Scenario: 停用单条规则

- **WHEN** 两条启用的规则均关联同一应用，用户在详情中关闭其中一条
- **THEN** 下次为该应用查询规则时仅返回另一条。重新启用后，两条规则再次可用

#### Scenario: 按应用指定优先级

- **WHEN** 三条已启用规则均适用于同一应用，排序值分别为 `5`、`2` 和未设置
- **THEN** 服务收到的候选顺序为 `2`、`5`、未设置。相同排序值之间没有额外顺序保证

### Requirement: 单条删除遵守锁定状态

单条删除入口 SHALL 保留已锁定规则。删除未锁定规则时一并清理该规则的匹配范围、事件、动作设置、应用关联和通知命中关联。

#### Scenario: 先锁定再解锁

- **WHEN** 对锁定规则调用单条删除，随后解锁并再次调用
- **THEN** 第一次保留规则，第二次删除该规则及上述关联，其他规则仍可查询

## 源码与验证

- [RuleEditActivity](../../../app/src/main/java/top/webb_l/notificationfilter/offline/ui/activity/local/rules/RuleEditActivity.kt) 提供编辑页面。[RuleEditViewModel](../../../app/src/main/java/top/webb_l/notificationfilter/offline/viewmodel/local/rules/RuleEditViewModel.kt) 用 `bind` 回填，`saveRule` 校验并转换配置，`type == 2` 走更新分支。应用和分组选择的含义见[应用管理](../package-management/spec.md)。
- [RuleChildBottomSheetFragment](../../../app/src/main/java/top/webb_l/notificationfilter/offline/ui/fragment/RuleChildBottomSheetFragment.kt) 的启停和锁定开关分别调用 [RuleDao](../../../app/src/main/java/top/webb_l/notificationfilter/offline/local/rules/RuleDao.kt) 的 `updateUseState` 和 `updateLockState`。核对时要区分“停用”和“锁定”。
- [RuleRepository](../../../app/src/main/java/top/webb_l/notificationfilter/offline/repository/local/RuleRepository.kt) 负责保存、更新、单条删除和候选排序。应用关联与规则写入分多步进行，不能假设失败会自动回滚。建议在隔离的测试数据库中验证保存后重新加载、切换启停、单条删除。不要用清空所有规则来测试单条删除的锁定保护。
