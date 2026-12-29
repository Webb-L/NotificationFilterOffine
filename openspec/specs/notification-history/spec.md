# notification-history Specification

## Purpose

区分通知原文文件、用于检索的历史行和命中规则的关联记录。调整保存、查询或删除功能时，需要分别检查三类数据的去向。

## Requirements

### Requirement: 保存可检索的历史行

通过监听筛选的通知 MUST 根据来源应用的 `isRecordNotification` 决定是否调用 `saveNotification`。系统通知 ID 与 Room 自增主键代表不同标识。

#### Scenario: 两个应用使用相同的系统通知 ID

- **WHEN** 两个启用记录的应用各发出一条有效通知，系统通知 ID 均为 `7`
- **THEN** 保存时分别带入各自的 `packageId`，各次插入返回自己的历史行 ID。
- **AND** 标题、副标题、正文、渠道、时间、按钮和进度由解析结果提供。按钮与进度序列化为 JSON。

#### Scenario: 只关闭应用历史开关

- **WHEN** 来源应用的 `isRecordNotification` 为假
- **THEN** 跳过该历史行的插入。此开关不能证明本地没有通知原文或其他关联数据。

### Requirement: 手动按行删除

按历史行 ID 删除时 MUST 处理该行及其规则关联，保留对占位 ID 的保护。

#### Scenario: 删除存在的非零行

- **WHEN** 调用 `NotificationRepository.deleteNotification(id)` 且 `id` 非零
- **THEN** 分别执行历史表的 `deleteById` 和关联表的 `deleteByNotification`，此重载没有调用原文文件删除函数。

#### Scenario: 占位 ID

- **WHEN** 调用同一重载且 `id = 0L`
- **THEN** 直接返回，不按该值批量删除记录。

### Requirement: 定时清理与永久保留

启用定时清理服务时，候选记录 MUST 同时满足时间截止条件和应用保留策略。`isSaveNotification` 控制清理豁免，`isRecordNotification` 控制新历史行写入。

#### Scenario: 超期边界

- **WHEN** 两条记录的创建时间均等于截止时间，其中一条属于开启永久保留的应用
- **THEN** 只有未豁免的记录可入选。查询使用 `<=`，每批最多返回 6000 条。

#### Scenario: 保留期未配置

- **WHEN** 服务启动时保存期缺失或无法识别
- **THEN** 采用 30 天。已有选项依次为 90、60、30、15、10、5 天。当前循环先等待 9,000,000 毫秒才运行一批。

## 已知边界

[监听服务](../../../app/src/main/java/top/webb_l/notificationfilter/offline/service/FilterNotificationListenerService.kt) 在筛选和历史开关判断前就调用 [NotificationHistoryUtils.save](../../../app/src/main/java/top/webb_l/notificationfilter/offline/utils/NotificationHistoryUtils.kt)。原文可能包含通知 `extras`。文件写入 `dataDir/notification/full/<包名>/<时间戳>.json`，达到 30 个文件后尝试删除枚举到的第一个文件，未按日期排序。

`save` 返回的相对路径缺少 `full/`。按模型删除及定时清理经过 [NotificationRepository](../../../app/src/main/java/top/webb_l/notificationfilter/offline/repository/local/NotificationRepository.kt) 的另一重载，它尝试删除 `sourcePath` 再删历史行。现状不能保证清空文件或关联表。若要修复，请单独定义升级后旧文件的处理规则。

## 源码与验证

- 在隔离的测试设备用虚构通知分别切换“记录”和“永久保留”，检查数据库、关联行和私有文件。避免用真实聊天内容或验证码作测试输入。
- 对照 [DeleteOverdueNotificationService](../../../app/src/main/java/top/webb_l/notificationfilter/offline/service/DeleteOverdueNotificationService.kt) 和 [NotificationDao](../../../app/src/main/java/top/webb_l/notificationfilter/offline/local/notifications/NotificationDao.kt)。测试清理条件时直接构造截止前、当时和之后的三条记录，并传入豁免应用 ID，无需等待定时器。
