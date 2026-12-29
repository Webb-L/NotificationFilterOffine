# rule-actions Specification

## Purpose

说明持久化的规则动作怎样映射到界面、怎样在命中通知后调度，以及离线版怎样兼容旧动作。这里的“调度”指服务已发起动作，最终效果还取决于系统权限和目标应用。

## Requirements

### Requirement: 动作编号与显示顺序

编辑器和读取逻辑 SHALL 使用稳定的动作编号。显示名称与图标按 `eventList` 中的位置对应。编号 `14` 已停用，不能复用。`20`、`21` 已定义，但当前未加入可选动作列表。

#### Scenario: 显示跨过空缺的动作

- **WHEN** 编辑器读取动作编号 `15` 和 `22`
- **THEN** 分别显示“弹框通知”和“打开小组件”对应的名称与图标，保存后编号仍为 `15` 和 `22`

### Requirement: 丢弃旧版不支持的动作

从数据库或导入文件组装规则时，系统 SHALL 只保留 `eventList` 支持的动作和动作设置，保留有效动作的相对顺序。没有有效动作时，事件列表用 `[NONE]` 表示，`NONE = -1`。

#### Scenario: 旧规则同时包含离线动作和服务器转发

- **WHEN** 旧事件列表为 `[13, 14, 15, 22]`，每个动作都有设置
- **THEN** 组装后的事件列表为 `[13, 15, 22]`，动作设置不含 `14`，服务器请求参数不参与执行

#### Scenario: 旧规则只含不支持的动作

- **WHEN** 事件列表为 `[14, 99]`
- **THEN** 读取结果为 `[-1]`，即使通知命中该规则，也不会分发任何动作

### Requirement: 根据动作设置调度

事件列表为空或含 `NONE` 时服务 SHALL 直接结束动作处理。其余规则按 `actionSettings` 逐项检查屏幕状态、随机跳过、星期和时间段，通过检查后按动作延迟与规则延迟调度。匹配成功本身不能保证动作已执行。

#### Scenario: 屏幕状态阻止执行

- **WHEN** 规则命中，动作只允许解锁状态，设备当前未解锁
- **THEN** 服务跳过该动作，不为它调用 `runEvent`

#### Scenario: 动作设置缺失

- **WHEN** 规则含有效事件，但 `actionSettings` 为空
- **THEN** 服务不会仅凭事件编号发起动作

### Requirement: 播报模式替换

开启播报模式时，服务 SHALL 按替换集合将选中的动作改为通知播报（编号 `9`）进行分发。关闭播报模式时使用原编号。

#### Scenario: 用播报代替复制

- **WHEN** 编号 `6` 的复制动作满足执行条件，播报模式已开启，替换集合包含 `6`
- **THEN** `runEvent` 收到编号 `9`。关闭播报模式后再次触发，收到编号 `6`

## 源码与验证

- [RuleEventData](../../../app/src/main/java/top/webb_l/notificationfilter/offline/data/RuleEventData.kt) 维护编号、名称、图标与 `localEvents`。现有 [OfflineRulesTest](../../../app/src/test/java/top/webb_l/notificationfilter/offline/OfflineRulesTest.kt) 覆盖部分映射和旧事件过滤。完整导入与回读另查 [ExportImportRuleData.toRuleInfoData](../../../app/src/main/java/top/webb_l/notificationfilter/offline/data/export_and_import/ExportImportRuleData.kt) 和 [RuleModel.toRuleInfoData](../../../app/src/main/java/top/webb_l/notificationfilter/offline/model/rules/RuleModel.kt)。
- [FilterNotificationListenerService](../../../app/src/main/java/top/webb_l/notificationfilter/offline/service/FilterNotificationListenerService.kt) 的 `runRuleActionSettings` 负责调度，`runEvent` 负责分发。[RuleBroadcastModeUtils](../../../app/src/main/java/top/webb_l/notificationfilter/offline/utils/rule/RuleBroadcastModeUtils.kt) 决定是否替换。动作在独立协程中启动，不能凭遍历顺序断言完成顺序，也不能把 `isFailedExec` 当成已收到动作执行结果。
- 增加动作时，沿[编辑器](../../../app/src/main/java/top/webb_l/notificationfilter/offline/ui/activity/local/rules/RuleEditActivity.kt)的选项、动作设置、保存与回读、导入导出、运行分发逐项核对。在测试设备用虚构文本验证屏幕状态和播报开关，切勿用真实消息做分享测试。
