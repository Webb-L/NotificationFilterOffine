# 示例设计 · 让重叠变量按最长名称匹配

## Context

[当前实现](../../../app/src/main/java/top/webb_l/notificationfilter/offline/utils/rule/output/OutputMatchNotification.kt) 从上到下读取定义，对上次的输出继续调用 `replace`。例如 `$a` 先把 `$ab` 变成了 `Ab`，下一步已经找不到 `$ab`。对照[现行规范](../../../openspec/specs/output-variables/spec.md)和[拟议规范](specs/output-variables/spec.md)，再开始下面的练习。

## Goals / Non-Goals

- 目标是从 `outputText(定义, 模板, 字段文本)` 观察行为。输入和预期均使用虚构数据。
- 不改变三个字段的调用顺序、内置变量、正则语法或无效正则的错误处理。`outputTexts` 依赖 Android，单字段 JVM 测试无法验证它。
- 下面的测试与实现仅供练习，仓库未应用该修改。在自己的练习分支中按顺序尝试。

## Decisions

### 第一步 · 先观察正确的失败

在 `app/src/test/java/top/webb_l/notificationfilter/offline/OutputMatchNotificationTest.kt` 新建下列测试。JVM 可直接调用单字段函数，无需模拟通知服务。

```kotlin
package top.webb_l.notificationfilter.offline

import org.junit.Assert.assertEquals
import org.junit.Test
import top.webb_l.notificationfilter.offline.utils.rule.output.OutputMatchNotification

class OutputMatchNotificationTest {
    @Test
    fun longestDefinedNameWins() {
        val actual = OutputMatchNotification.outputText(
            "\$a = A\n\$ab = B", "\$ab-\$a", "AB"
        )
        assertEquals("B-A", actual)
    }
}
```

从项目根目录运行下面的命令。

```sh
./gradlew :app:testDebugUnitTest --tests 'top.webb_l.notificationfilter.offline.OutputMatchNotificationTest.longestDefinedNameWins'
```

基线应在断言处失败，实际为 `Ab-A`。若 Gradle 报找不到测试、无法解析依赖或编译失败，先修复环境或测试路径。若直接通过，核对当前分支是否已修复。

### 第二步 · 最小改动让首个测试通过

只在 `outputText` 里将原来的 `checkOutputVariableRegex.findAll(outputTextVariable).forEach {` 替换为下面的循环开头，保留循环体与返回值。按名称的长度排序，不能按包含正则的整行长度排序。

```kotlin
checkOutputVariableRegex.findAll(outputTextVariable)
    .sortedByDescending { it.value.substringBefore(" = ").length }
    .forEach {
```

重新运行同一条命令。这个改动可以让长名称先匹配，但仍会对先前生成的结果做二次替换。

### 第三步 · 用新的失败缩小问题

将以下方法放进同一个测试类。`[$]a` 匹配字面值 `$a`。只排序时第二轮会把这个结果改写成 `A`。

```kotlin
@Test
fun matchedTextRemainsLiteral() {
    val actual = OutputMatchNotification.outputText(
        "\$ab = [\$]a\n\$a = A", "\$ab", "\$a A"
    )
    assertEquals("\$a", actual)
}
```

```sh
./gradlew :app:testDebugUnitTest --tests 'top.webb_l.notificationfilter.offline.OutputMatchNotificationTest'
```

确认第一个测试仍通过、第二个断言失败后，用下面的候选实现**完整替换**练习分支中的 `outputText`，无需保留第二步的临时改动。

```kotlin
fun outputText(
    outputTextVariable: String,
    outputText: String,
    notificationText: String,
): String {
    val values = mutableMapOf<String, String>()
    for (match in checkOutputVariableRegex.findAll(outputTextVariable)) {
        val key = match.value.substringBefore(" = ")
        val pattern = match.value.substringAfterLast(" = ")
        val value = Regex(pattern).find(notificationText)?.value.orEmpty()
        if (key !in values) values[key] = value
    }
    if (values.isEmpty()) return outputText

    val names = values.keys.sortedByDescending { it.length }
        .joinToString("|") { Regex.escape(it) }
    return Regex(names).replace(outputText) { values.getValue(it.value) }
}
```

按长名称优先构造匹配式，`Regex.escape` 保证变量名按字面处理。每次命中都从映射表取值，回调输出不再参与这一轮扫描。空定义提前返回。同名定义只保存首条的值，仍检查每一条正则，从而保留无效正则抛出异常的行为。再次执行整类测试，两项都应通过。

### 第四步 · 回归后再重构

逐行新增行为测试。预期值直接来自场景，不调用另一个替换函数计算预期。表格中的 `↵` 表示换行。

| 定义 | 模板 | 文本 | 预期 |
| --- | --- | --- | --- |
| `$ab = B↵$a = A` | `$ab-$a` | `AB` | `B-A` |
| `$a = A↵$ab = B` | `$ab-$ab-$a` | `AB` | `B-B-A` |
| `$x = A↵$y = B` | `$y-$x` | `AB` | `B-A` |
| `$a = A` | `$other-$a` | `AB` | `$other-A` |
| `$n = [0-9]+` | `[$n]` | `无数字` | `[]` |
| 空字符串 | `$n` | `任意` | `$n` |
| `$a.b = A` | `$axb $a.b` | `A` | `$axb A` |
| `$a = A↵$a = B` | `$a` | `AB` | `A` |
| `$a = A↵$a = [` | `$a` | `AB` | 抛出 `PatternSyntaxException` |

运行 `./gradlew :app:testDebugUnitTest :app:assembleDebug`。如果提取辅助函数，重构后再次执行相同测试。

### 第五步 · 验证真实动作

在独立测试设备上，选择一个测试应用，创建能匹配标题 `AB` 的规则。选择“Toast通知”动作，内容填 `$ab-$a`，标题变量使用第一步的两行定义。其他变量留空，关闭播报替换。保存后用规则测试页模拟该应用发一条标题为 `AB` 的通知，核对提示是否为 `B-A`。

观察实际命中时的 [RuleToastActionUtils.runAction](../../../app/src/main/java/top/webb_l/notificationfilter/offline/utils/rule/action/RuleToastActionUtils.kt)。动作预览调用的 `testAction` 会直接显示模板原文，不能验证变量展开。记录实际结果和未执行项。

## Risks / Trade-offs

- 依赖二次替换的旧模板会改变输出，合入前需要明确告知贡献者。未定义长名若带有已定义前缀，仍会匹配这个前缀。
- 大量变量会增加构造匹配式的成本。先用有代表性的模拟数据测量，再决定是否引入缓存。
- 本例不改持久化格式。撤销练习时可直接丢弃练习分支的对应改动，无需迁移数据库。
