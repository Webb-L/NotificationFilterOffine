# notification-listener Specification

## Purpose

说明一条系统通知如何进入规则引擎，以及为什么通知栏里能看到的内容不一定会进入历史或触发动作。这里的“接收”从 Android 调用通知监听服务开始。

## Requirements

### Requirement: 监听连接状态

服务 MUST 在系统连接和断开监听器时分别更新应用内的服务状态。通知访问授权和应用发布通知的权限要分别检查。

#### Scenario: 系统断开后重新连接

- **WHEN** 系统依次调用 `onListenerDisconnected` 和 `onListenerConnected`
- **THEN** `MyApplication.serviceStatus` 依次变为 `false` 和 `true`，服务同时刷新状态通知和稍后提醒信息。

### Requirement: 本应用通知与测试通道

监听器 MUST 跳过本应用产生的普通通知，允许带有有效自定义视图的本应用测试通知进入处理流程。

#### Scenario: 状态通知没有引起递归

- **WHEN** 发送方包名等于当前应用 ID，渠道不是 `notification_channel_test`
- **THEN** 回调在查找来源应用、保存历史和加载规则之前返回。

#### Scenario: 用测试通知模拟指定应用

- **WHEN** 本应用在测试渠道发布通知，视图中有可解析的包名、用户标识和渠道
- **THEN** 服务从测试视图恢复这些字段，并按模拟来源查找应用和规则。
- **AND** 如果同一测试渠道缺少 `contentView`，回调提前返回。

### Requirement: 过滤不参与匹配的内容

监听器 MUST 在解析后跳过空通知、分组摘要以及当前明确排除的系统提示。判断针对解析后的字段，匹配采用精确字符串比较。

#### Scenario: 只有副标题

- **WHEN** 标题和正文均为空，副标题非空
- **THEN** 不插入通知历史行，也不执行后续规则匹配。

#### Scenario: 摘要或指定系统提示

- **WHEN** 标题或正文等于 `GroupSummary`，或正文等于 `点按即可了解详情或停止应用。`
- **THEN** 当前通知退出后续处理。此前可能已尝试[写入原文](../notification-history/spec.md)。

### Requirement: 按来源应用加载规则

通过上述筛选的通知 MUST 使用本地应用 ID 查询规则。是否写入历史行与是否查询规则分别决定。

#### Scenario: 新渠道且没有规则

- **WHEN** 来源应用首次收到渠道 `demo-news` 的有效通知，且没有适用规则
- **THEN** 服务将非空渠道补入应用的渠道集合，查询返回空列表后不调用动作执行流程。

#### Scenario: 应用关闭历史记录

- **WHEN** `isRecordNotification` 为假且存在适用规则
- **THEN** 服务使用 `0L` 作为本次历史行 ID，仍将通知交给[规则匹配](../rule-matching/spec.md)。

## 源码与验证

- [服务清单](../../../app/src/main/AndroidManifest.xml) 声明系统绑定入口。[FilterNotificationListenerService](../../../app/src/main/java/top/webb_l/notificationfilter/offline/service/FilterNotificationListenerService.kt) 的 `onCreate` 还会尝试重放现存的活动通知。排查重复执行时要区分重连和新通知。
- [RuleTestActivity](../../../app/src/main/java/top/webb_l/notificationfilter/offline/ui/activity/local/rules/RuleTestActivity.kt) 调用 [createTestNotification](../../../app/src/main/java/top/webb_l/notificationfilter/offline/utils/ReductionNotificationUtils.kt) 发布测试通知。在测试设备上先检查通知访问权和通知发布权限，再用模拟包名、唯一标题及一个仅显示提示的规则验证。
- 新建规则没有命中时，按“回调是否到达 → 是否提前返回 → 来源应用是否正确 → 查到的规则数 → 匹配条件”排查。捕获异常的分支也会终止处理，不能仅凭没有动作断定不匹配。
