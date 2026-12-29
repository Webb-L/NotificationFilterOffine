## Context

在基线 `2140271` 中，`FilterNotificationListenerService.matchNotification` 的命中标志跨候选规则共享。遇到不在任何时段内的规则，文本匹配不会运行，旧值却能进入命中处理。另两处问题分别来自字段组合缺失和空标题分支从空字符串开始替换。

## Goals / Non-Goals

修复三处可复现的错误，保留随机计数、星期筛选、时段端点和其他匹配方式。不改变动作自身的时间配置，不引入教学示例中的变量优先级调整。

## Decisions

- 监听器在每次循环中使用当前规则的匹配结果。时段不符时 `RuleMatchUtils.checkIfItMatches` 直接返回 `false`，后续候选照常判断。
- 规则与动作分别传入各自的时间配置，复用 `isWithinTimeRanges` 比较本地时间。空配置不限制，多个时段匹配任一即可。只解析 ASCII 数字组成的时间，避免含全角数字的导入值让 `LocalTime.parse` 抛出异常。
- 在 `RuleMatchUtils` 中独立检查所选文本字段，按钮按任一标题匹配判断。用未选中的标题和不匹配的第一个按钮验证筛选范围。
- 在 `OutputMatchNotification.outputTexts` 中以调用方模板为初值。沿用当前字段顺序和空字段的变量清理逻辑，保留字面文本与内置字段。

## Risks / Trade-offs

过去漏匹配的规则可能配置了移除动作。先在隔离设备上用虚构通知核对通知栏与命中关联，再验证未命中对照。修复不迁移数据，回退代码会重新引入误删风险。
