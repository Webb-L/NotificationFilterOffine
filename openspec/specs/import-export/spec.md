# import-export Specification

## Purpose

说明离线版如何在设备间交换规则、应用范围、通知渠道与音频，以及设置备份的独立入口。规则格式使用自己的版本号，当前为 `4.0.00`（45）。

## Requirements

### Requirement: 按入口选择规则和附件

规则导出 SHALL 生成包含 `versionName`、`versionCode`、`rules`、`packages`、`packageGroups` 和 `notificationChannels` 的 JSON。

#### Scenario: 复制规则文本

- **WHEN** 用户从指定规则的入口复制文本，传入有效的非空 `rUid`
- **THEN** 文本只包含指定规则及其相关数据

#### Scenario: 复制多条规则

- **WHEN** 用户未指定 `rUid`，直接复制规则文本
- **THEN** 批量导出 `price = 0` 的规则及其相关数据

#### Scenario: 从规则页面导出 ZIP

- **WHEN** 用户选择导出规则文件
- **THEN** ZIP 包含批量导出的 `export_rule.json` 和 `audio/` 目录，即使页面收到单条规则标识也使用批量范围

### Requirement: 按本地标识重建关联

导入 SHALL 先按包名和用户编号保存或复用应用，再用本地应用 ID 保存分组，最后按 `rUid` 重建应用关联并保存规则。

#### Scenario: 跨设备导入已有规则

- **WHEN** 输入应用 ID 为 7，本机对应记录的 ID 为 42，输入规则的 `rUid` 已存在
- **THEN** 清除该规则的旧应用关联，新关联使用 42，规则通过已有本地主键更新

#### Scenario: 导入全应用规则

- **WHEN** 输入规则的 `packageIds` 为 `[0]`
- **THEN** 创建 `type = 0`、`packageId = 0`、`packageGroupId = 0` 的全应用关联

### Requirement: 兼容旧规则中的动作

导入转换 SHALL 保留受支持的本地动作编号，丢弃旧联网动作及其 `server` 配置。

#### Scenario: 同一条旧规则包含本地和已移除的动作

- **WHEN** 动作列表为 `[13, 14, 15, 22]` 且 JSON 带有 `server` 字段
- **THEN** 本地动作依次为 `[13, 15, 22]`，再次序列化不包含旧配置

### Requirement: 区分输入数量和实际写入结果

`imports` SHALL 按规则、应用、分组、通知渠道的顺序返回四个数量。正常返回值来自输入列表长度，无法据此确认逐条写入成功。

#### Scenario: 导入过程中捕获异常

- **WHEN** JSON 无法解析，或写入中途抛出被 `imports` 捕获的异常
- **THEN** 返回 `[0, 0, 0, 0]`，此前完成的写入可能仍然存在

### Requirement: 设置 ZIP 单独处理偏好文件

设置页 SHALL 只打包用户选中的设置文件。候选项来自 `files/datastore`（排除 `user.preferences_pb`）、`shared_prefs/config.xml` 和以应用包名开头的默认偏好 XML。

#### Scenario: 恢复设置

- **WHEN** 解压后的顶层目录包含 `.preferences_pb` 和 `.xml` 文件
- **THEN** 分别按原文件名覆盖 DataStore 和 SharedPreferences 文件，提示重启应用，规则库不参与恢复

## 源码与验证

- 对照[规则页面](../../../app/src/main/java/top/webb_l/notificationfilter/offline/ui/activity/local/rules/ImportExportRulesActivity.kt)、[传输格式](../../../app/src/main/java/top/webb_l/notificationfilter/offline/data/ImOrExportModelData.kt)和[导入导出工具](../../../app/src/main/java/top/webb_l/notificationfilter/offline/utils/ImOrExportUtils.kt)。测试时区分批量 `exports()` 和读取全部规则的 `backup()`。
- [OfflineRulesTest](../../../app/src/test/java/top/webb_l/notificationfilter/offline/OfflineRulesTest.kt)覆盖旧字段、动作过滤和显示顺序。完整导入还需在隔离设备上验证 [规则保存](../../../app/src/main/java/top/webb_l/notificationfilter/offline/repository/local/RuleRepository.kt)、分组成员、系统通知渠道和 ZIP 音频恢复，直接回读数据核对结果。
- [设置页](../../../app/src/main/java/top/webb_l/notificationfilter/offline/ui/activity/local/SettingsActivity.kt)按扩展名恢复文件。导出时排除的文件名在导入时没有对应过滤，建议用合成偏好文件单独验证覆盖范围。
