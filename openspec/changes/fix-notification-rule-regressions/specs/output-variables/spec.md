## MODIFIED Requirements

### Requirement: 动作使用的完整模板

`outputTexts` MUST 依次处理标题、副标题和正文的变量组，再展开内置字段。每组使用对应的通知字段，日期相关变量还依赖通知创建时间或当前时钟。标题为空时，MUST 从原模板开始，将已定义的标题变量替换为空字符串，保留模板中的其余内容供后续展开。

#### Scenario: 跨字段展开

- **WHEN** 标题为 `订单 12`、正文为 `已完成`、渠道为 `demo`，标题和正文分别定义 `$id = [0-9]+` 和 `$state = 已完成`，模板为 `$id $state $channelId`
- **THEN** 动作收到 `12 已完成 demo`。

#### Scenario: 空标题不影响正文和渠道

- **WHEN** 标题为空，正文为 `已完成`，渠道为 `demo`，正文定义 `$state = 已完成`，模板为 `$state $channelId`
- **THEN** 动作收到 `已完成 demo`。

#### Scenario: 空标题只清除标题变量

- **WHEN** 标题为空，副标题为 `快递`，标题和副标题分别定义 `$id = [0-9]+` 和 `$kind = 快递`，模板为 `编号[$id] 类型[$kind]`
- **THEN** 动作收到 `编号[] 类型[快递]`。
