## MODIFIED Requirements

### Requirement: 单字段模板替换顺序

`outputText` MUST 在原始模板上从左到右替换已定义的变量名。同一位置有多个候选时选择最长名称，名称按字面匹配。一次调用中，替换产生的文本不得再次参与替换。

#### Scenario: 互不重叠的变量

- **WHEN** 定义依次为 `$x = A` 和 `$y = B`，字段为 `AB`，模板为 `$y-$x`
- **THEN** 返回 `B-A`。

#### Scenario: 名称共享前缀

- **WHEN** 定义为 `$a = A` 和 `$ab = B`，字段为 `AB`，模板为 `$ab-$a`
- **THEN** 不论定义的先后顺序均返回 `B-A`。

#### Scenario: 多次引用同一长名称

- **WHEN** 定义依次为 `$a = A` 和 `$ab = B`，字段为 `AB`，模板为 `$ab-$ab-$a`
- **THEN** 返回 `B-B-A`。

#### Scenario: 匹配值看起来像变量

- **WHEN** 定义依次为 `$ab = [$]a` 和 `$a = A`，字段为 `$a A`，模板为 `$ab`
- **THEN** 返回字面值 `$a`。

#### Scenario: 没有已知前缀

- **WHEN** 只定义 `$a = A`，字段为 `AB`，模板为 `$other-$a`
- **THEN** 返回 `$other-A`。
