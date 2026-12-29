# scheduled-tasks Specification

## Purpose

区分后台轮询和通知命中触发的两条任务路径，说明星期、时段、延迟、剩余次数及旧操作编号在当前离线版中的行为。

## Requirements

### Requirement: 周期检查启用规则和播报模式

任务服务 SHALL 在每轮先检查 `operate = 0` 的任务，再检查 `type = 1` 的播报任务。处理完一轮后等待 15 分钟再开始下一轮。

#### Scenario: 在时间范围内检查任务

- **WHEN** 启用任务和播报任务均通过各自的日期与时间检查
- **THEN** 前一批按 `rUIds` 启用规则，后一批在 `operate = 0` 时开启播报，其他值关闭播报

#### Scenario: 两次查询范围重叠

- **WHEN** 某任务同时满足 `type = 1` 和 `operate = 0`
- **THEN** 两次查询都选中这条任务，第一次查询没有按类型过滤

### Requirement: 按本地星期和分钟判断时段

时间检查 SHALL 以周一为 0、周日为 6。非空 `runDateRanges` 用逗号和空格分隔。星期允许时按当天分钟匹配 `HH:mm-HH:mm`，包括起止分钟。

#### Scenario: 匹配时段端点

- **WHEN** 星期范围为 `0, 2`，时段为 `09:00-10:00`，当前为周三 10:00
- **THEN** 时间条件成立，等待 `delay` 指定的秒数后返回该结果

#### Scenario: 时段缺失或跨午夜

- **WHEN** 星期允许，但时段为空、没有可识别的区间或仅有 `23:00-01:00`
- **THEN** 时间条件不成立，当前实现按同一天比较起止分钟

### Requirement: 命中规则时按时间或次数执行操作

通知监听器 SHALL 按规则标识查询单个可选任务。进入 `TasksUtils.exec` 的有效任务每次将 `runCount` 减一，持久化计数后，在时间条件成立或计数到期时执行相应操作。

#### Scenario: 到达次数阈值

- **WHEN** 当前星期不在任务范围内，`operate = 1`、`count = 3`、`runCount = 1`
- **THEN** 剩余次数重置为 3，仍然停用目标规则

#### Scenario: 时间匹配且计数尚未到期

- **WHEN** 操作编号为 2，时间条件成立，剩余次数为 3
- **THEN** 剩余次数保存为 2，目标规则被置顶

### Requirement: 兼容已移除的自动更新任务

规则任务执行入口 SHALL 在计数前跳过 `0..5` 以外的操作编号，保留旧编号的含义，避免误执行其他操作。

#### Scenario: 打开旧规则任务

- **WHEN** 规则任务保存的操作编号为 6 或 7
- **THEN** 列表显示操作不可用，编辑页清空该选项并要求重新选择，命中执行时计数和规则状态保持不变

## 源码与验证

- 对照[任务服务](../../../app/src/main/java/top/webb_l/notificationfilter/offline/service/TaskService.kt)和[任务查询](../../../app/src/main/java/top/webb_l/notificationfilter/offline/local/tasks/TaskDao.kt)验证两批任务的交集和处理顺序。等待时间从本轮结束算起，耗时任务可能推迟下一轮。
- 沿[通知监听器](../../../app/src/main/java/top/webb_l/notificationfilter/offline/service/FilterNotificationListenerService.kt)进入[执行逻辑](../../../app/src/main/java/top/webb_l/notificationfilter/offline/utils/TasksUtils.kt)。命中分支中 1 为停用，2、3 为置顶及取消，4、5 为锁定及解锁，0 的启用操作由轮询处理。建议在隔离设备上固定系统时间，交叉验证星期、时段端点、剩余次数与写库结果。
- 用含旧编号的测试库检查[列表](../../../app/src/main/java/top/webb_l/notificationfilter/offline/adapter/local/tasks/TaskAdapter.kt)、[编辑页](../../../app/src/main/java/top/webb_l/notificationfilter/offline/ui/activity/local/task/TaskEditActivity.kt)和[操作资源](../../../app/src/main/res/values/arrays.xml)。分开验证规则任务与播报任务，避免把规则编号校验套用到播报分支。
