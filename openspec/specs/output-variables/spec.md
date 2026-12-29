# output-variables Specification

## Purpose

定义命中规则之后，怎样用通知文本填充复制、提示等动作的输出模板。此处记录 `OutputMatchNotification` 在当前离线版中的行为。修改模板时，先分清单字段替换与整条通知的展开过程。

## Requirements

### Requirement: 单字段变量取值

`outputText` MUST 从每行 `$变量名 = 正则表达式` 中提取定义，使用当前字段中第一次匹配的完整文本作为值。没有匹配时使用空字符串。

#### Scenario: 多次匹配

- **WHEN** 定义为 `$code = [0-9]+`，模板为 `编号 $code / $code`，通知文本为 `示例 12 和 34`
- **THEN** 返回 `编号 12 / 12`。

#### Scenario: 没有匹配

- **WHEN** 同一定义作用于 `没有数字`，模板为 `[$code]`
- **THEN** 返回 `[]`。

#### Scenario: 没有变量定义

- **WHEN** 传入空定义，模板为 `前缀 $code`
- **THEN** 返回原模板 `前缀 $code`。

### Requirement: 单字段模板替换顺序

当前离线版 MUST 按定义出现的顺序对上一步结果执行字面替换。以下场景描述基线，便于审查修改变量优先级时的行为差异。

#### Scenario: 互不重叠的变量

- **WHEN** 定义依次为 `$x = A` 和 `$y = B`，字段为 `AB`，模板为 `$y-$x`
- **THEN** 返回 `B-A`。

#### Scenario: 名称共享前缀

- **WHEN** 定义依次为 `$a = A` 和 `$ab = B`，字段为 `AB`，模板为 `$ab-$a`
- **THEN** 当前返回 `Ab-A`。调换两行定义后返回 `B-A`。

### Requirement: 动作使用的完整模板

`outputTexts` MUST 依次处理标题、副标题和正文的变量组，再展开内置字段。每组使用对应的通知字段，日期相关变量还依赖通知创建时间或当前时钟。

#### Scenario: 跨字段展开

- **WHEN** 标题为 `订单 12`、正文为 `已完成`、渠道为 `demo`，标题和正文分别定义 `$id = [0-9]+` 和 `$state = 已完成`，模板为 `$id $state $channelId`
- **THEN** 动作收到 `12 已完成 demo`。

## 源码与验证

- [RuleEditViewModel](../../../app/src/main/java/top/webb_l/notificationfilter/offline/viewmodel/local/rules/RuleEditViewModel.kt) 在 `bind` 和 `saveRule` 之间读写三组变量。[RuleOutputData](../../../app/src/main/java/top/webb_l/notificationfilter/offline/data/export_and_import/RuleOutputData.kt) 负责传递配置。
- [OutputMatchNotification](../../../app/src/main/java/top/webb_l/notificationfilter/offline/utils/rule/output/OutputMatchNotification.kt) 的 `outputText` 可在 JVM 测试。`outputTexts` 会访问 Android 应用信息，需补设备验证，例如在[复制动作](../../../app/src/main/java/top/webb_l/notificationfilter/offline/utils/rule/action/RuleCopyActionUtils.kt)中使用虚构文本。`testAction` 直接复制配置文本，不能代替实际命中后的 `runAction`。
- 已知边界包括空标题分支从空字符串开始、变量重名或共用前缀，以及非法正则可能抛出异常。改变它们前先确定预期并补测试。本文档未承诺跨字段重叠变量会自动消歧。
