# rule-matching Specification

## Purpose

说明一条已启用的候选规则怎样命中通知。应用范围和候选顺序见[规则管理](../rule-management/spec.md)，命中后的执行条件见[规则动作](../rule-actions/spec.md)。以下场景使用合成通知，假设正则表达式有效。

## Requirements

### Requirement: 规则执行时机

通知监听服务 SHALL 在文本匹配前检查规则级随机跳过、执行星期和执行时段。星期从周一的 `0` 到周日的 `6`。同一天内的有效时间段按本地时间比较到分钟，包含起止分钟。

#### Scenario: 单条规则到达结束分钟

- **WHEN** 唯一候选规则允许当天执行，时段为 `09:00-17:30`，未触发随机跳过，通知于 17 时 30 分到达
- **THEN** 服务仍调用文本匹配，时段本身不会排除这条通知

#### Scenario: 当天不在允许列表

- **WHEN** 规则只允许星期值 `0, 1`，通知在周三到达
- **THEN** 服务跳过这条规则，继续检查后续候选

### Requirement: 渠道条件优先

配置了渠道表达式时，匹配器 SHALL 先对渠道 ID 做正则搜索。渠道不匹配时返回失败。渠道匹配且范围列表为空时直接命中，有范围时继续检查相应字段。

#### Scenario: 渠道排除内容相符的通知

- **WHEN** 渠道规则是 `^orders$`，通知渠道为 `promotions`，正文满足内容条件
- **THEN** 这条规则不命中

#### Scenario: 只有渠道条件

- **WHEN** 渠道规则是 `orders`，通知渠道为 `new_orders`，范围列表为空
- **THEN** 渠道子串匹配，规则命中

### Requirement: 模糊匹配

没有渠道限制时，模糊匹配（`ruleMatchType = 0`） SHALL 将标题、副标题、正文依次拼接，字段间不加分隔符，对拼接结果做正则搜索。通知表达式为空时直接命中。

#### Scenario: 关键词跨越字段边界

- **WHEN** 规则由编辑器保存为模糊匹配，表达式为 `订单已到`，通知标题为“订单”、副标题为空、正文为“已到驿站”，无按钮
- **THEN** 拼接结果“订单已到驿站”包含关键词，规则命中

### Requirement: 自定义字段与按钮匹配

自定义匹配（`ruleMatchType = 1`） SHALL 按所选字段分别判断。标题与正文组合要求两者均匹配。对包含按钮的已支持组合，至少一个按钮标题须匹配按钮表达式。

#### Scenario: 正文满足但标题不满足

- **WHEN** 选择标题和正文，表达式分别为 `^订单$` 和 `到站`，通知标题为“广告”，正文为“已到站”
- **THEN** 规则不命中

#### Scenario: 多个按钮中的一个满足

- **WHEN** 仅选择按钮，表达式为 `^签收$`，按钮标题依次为“稍后”和“签收”
- **THEN** 规则命中。将按钮列表改为空后，同一规则不命中

## 源码与验证

- 从 [GenerateMatchRuleUtils.generate](../../../app/src/main/java/top/webb_l/notificationfilter/offline/utils/GenerateMatchRuleUtils.kt) 追踪输入如何变成正则。可用 JVM 测试覆盖生成结果。包含、精确等模式的编号与模糊、自定义的编号属于不同字段。
- [FilterNotificationListenerService.matchNotification](../../../app/src/main/java/top/webb_l/notificationfilter/offline/service/FilterNotificationListenerService.kt) 负责规则级条件。[RuleMatchUtils.checkIfItMatches](../../../app/src/main/java/top/webb_l/notificationfilter/offline/utils/RuleMatchUtils.kt) 返回布尔值，`resultMatchData` 则提取文本。匹配路径调用 Android 日志，建议用设备测试覆盖，避免把 JVM 上的 Android 桩异常当成预期失败。
- **待验证的边界** 当前 `handleRuleRange` 按组合枚举，缺少“副标题、正文、按钮”三项分支。另一个风险是 `isFilter` 在规则循环外初始化。修改时分别构造三项全匹配、前一条命中而后一条不在时段内的回归用例，先记录现状并确认期望。
