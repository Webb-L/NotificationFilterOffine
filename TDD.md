# 通知过滤离线版 · 用 AI 做测试驱动开发

第一次改代码，可以从这个问题开始。同一条通知的标题是 `AB`，模板是 `$ab-$a`。为什么交换两行变量定义，输出会从 `Ab-A` 变成 `B-A`？先沿下面的地图找到处理模板的函数，再看[完整示例](docs/examples/fix-output-variable-prefix/design.md)如何用两个失败测试把问题拆开。

本项目采用 [OpenSpec 1.1.1 的默认 spec-driven 流程](https://github.com/Fission-AI/OpenSpec/blob/v1.1.1/schemas/spec-driven/schema.yaml)。离线版已经有存量规则、四个数据库和停用的动作编号。把现有行为按功能保存在 [openspec/specs/](openspec/specs/)，每次只写受影响的增量，便于在 GitHub 上审查兼容性。实现阶段按 [Martin Fowler 介绍的 TDD 循环](https://martinfowler.com/bliki/TestDrivenDevelopment.html)逐个验证行为。**规范写明预期，测试提供执行结果**。格式校验通过也可能存在代码缺陷。

## 1. 让 AI 先读懂项目

让 AI 打开发生改动的同一份仓库。只用聊天界面时，提供 [AGENTS.md](AGENTS.md)、本页、对应的 `spec.md`、相关源码和去敏后的测试输出。不要上传真实通知、导出的个人规则、签名材料或整份本地工作目录。

复制下列提示词，替换方括号内的内容。先做定位，确认理解一致后再让 AI 动手。

```text
请读根目录 AGENTS.md、TDD.md 和本次功能对应的 OpenSpec 规范，沿实际代码追踪。
我做了［操作］，输入是［虚构数据］，实际得到［结果］，期望得到［结果］。
保持［旧规则、已有数据、离线限制等］不变。
先只分析。列出入口和调用顺序、现有规范与目标的差异、最小可复现输入、
第一个可观察的断言及测试命令。指出哪些步骤需要设备。区分已验证事实和推测。
```

### 一条通知经过哪些代码

项目只包含 [app 模块](app/build.gradle)。[清单](app/src/main/AndroidManifest.xml) 声明应用和系统服务，[MyApplication](app/src/main/java/top/webb_l/notificationfilter/offline/MyApplication.kt) 提供应用上下文、偏好设置和数据库入口。界面混用 XML、Data Binding 和 Compose。追踪按钮时先找页面的事件处理，再跟进 ViewModel 和仓库。

```mermaid
flowchart TD
    A["onNotificationPosted"] --> B["跳过本应用普通通知，解析真实或模拟来源"]
    B --> C["尝试保存通知原文 JSON"]
    C --> D{"解析后通过内容筛选？"}
    D -->|否| X["结束本次处理"]
    D -->|是| E{"来源应用记录历史？"}
    E -->|是| F["saveNotification 返回历史行 ID"]
    E -->|否| G["使用占位 ID 0"]
    F --> H["queryRulesByPackageId"]
    G --> H
    H --> I["matchNotification 检查时机、渠道和内容"]
    I -->|命中| J["处理关联任务，记录命中关系"]
    J --> K["runRuleActionSettings 调度动作"]
    K --> L["runEvent 分发到具体动作"]
    L -->|需要模板| M["outputTexts 逐字段调用 outputText"]
```

图中省略了异常、未命中和部分提前返回。没有历史行也可能执行动作，原文 JSON 还可能早已写入。排查时分别看文件、数据库和动作结果。设备测试可用 [RuleTestActivity](app/src/main/java/top/webb_l/notificationfilter/offline/ui/activity/local/rules/RuleTestActivity.kt) 发布模拟通知。测试渠道中封装了模拟来源，不能直接把发送方包名当成被测应用。

### 按问题找规范和代码

| 想改什么 | 先读的规范 | 从哪里开始追踪 |
| --- | --- | --- |
| 收不到通知、重复触发 | [通知监听](openspec/specs/notification-listener/spec.md) | [FilterNotificationListenerService](app/src/main/java/top/webb_l/notificationfilter/offline/service/FilterNotificationListenerService.kt) 的 `onCreate` 和 `onNotificationPosted` |
| 历史保存、删除、过期清理 | [通知历史](openspec/specs/notification-history/spec.md) | [NotificationHistoryUtils](app/src/main/java/top/webb_l/notificationfilter/offline/utils/NotificationHistoryUtils.kt) 写原文，[NotificationRepository](app/src/main/java/top/webb_l/notificationfilter/offline/repository/local/NotificationRepository.kt) 写历史行 |
| 渠道、正则、按钮、时间条件 | [规则匹配](openspec/specs/rule-matching/spec.md) | 监听器的 `matchNotification` → [RuleMatchUtils.checkIfItMatches](app/src/main/java/top/webb_l/notificationfilter/offline/utils/RuleMatchUtils.kt) |
| 动作编号、顺序、执行条件 | [规则动作](openspec/specs/rule-actions/spec.md) | [RuleEventData](app/src/main/java/top/webb_l/notificationfilter/offline/data/RuleEventData.kt) → 监听器的 `runEvent` → [具体动作](app/src/main/java/top/webb_l/notificationfilter/offline/utils/rule/action/) |
| 输出文案、变量、日期 | [输出变量](openspec/specs/output-variables/spec.md) | [OutputMatchNotification](app/src/main/java/top/webb_l/notificationfilter/offline/utils/rule/output/OutputMatchNotification.kt) 的 `outputText` 和 `outputTexts` |
| 编辑、复制、启停及排序 | [规则管理](openspec/specs/rule-management/spec.md) | [RuleEditViewModel](app/src/main/java/top/webb_l/notificationfilter/offline/viewmodel/local/rules/RuleEditViewModel.kt) 的 `bind`、`saveRule` → [RuleRepository](app/src/main/java/top/webb_l/notificationfilter/offline/repository/local/RuleRepository.kt) |
| 应用、分组和规则作用范围 | [应用管理](openspec/specs/package-management/spec.md) | [PackageRepository](app/src/main/java/top/webb_l/notificationfilter/offline/repository/local/PackageRepository.kt) → [RuleWithPackageDao](app/src/main/java/top/webb_l/notificationfilter/offline/local/rules/actions/configs/RuleWithPackageDao.kt) |
| 定时启停、命中次数 | [定时任务](openspec/specs/scheduled-tasks/spec.md) | [TaskService](app/src/main/java/top/webb_l/notificationfilter/offline/service/TaskService.kt) 轮询，另查命中路径的 [TasksUtils.exec](app/src/main/java/top/webb_l/notificationfilter/offline/utils/TasksUtils.kt) |
| 旧规则、备份和恢复 | [导入导出](openspec/specs/import-export/spec.md) | [ImOrExportUtils.imports](app/src/main/java/top/webb_l/notificationfilter/offline/utils/ImOrExportUtils.kt) → [ExportImportRuleData](app/src/main/java/top/webb_l/notificationfilter/offline/data/export_and_import/ExportImportRuleData.kt) → `saveImportRule` |
| 表结构、旧库升级 | [数据存储](openspec/specs/data-storage/spec.md) | [Room 模型](app/src/main/java/top/webb_l/notificationfilter/offline/model/)、[DAO](app/src/main/java/top/webb_l/notificationfilter/offline/local/) 和 [schema 快照](app/schemas/) |
| SDK、权限、跨应用数据 | [离线与隐私](openspec/specs/offline-privacy/spec.md) | [依赖](app/build.gradle)、[清单](app/src/main/AndroidManifest.xml)、两种 APK 和 [OfflinePackageTest](app/src/androidTest/java/top/webb_l/notificationfilter/offline/OfflinePackageTest.kt) |

如果改的是一个规则字段，沿两个方向核对。保存从 [RuleEditActivity](app/src/main/java/top/webb_l/notificationfilter/offline/ui/activity/local/rules/RuleEditActivity.kt) 进入 ViewModel 和仓库。运行时从 [RuleModel.toRuleInfoData](app/src/main/java/top/webb_l/notificationfilter/offline/model/rules/RuleModel.kt) 还原，再由 [RuleInfoData.toFilterRuleData](app/src/main/java/top/webb_l/notificationfilter/offline/data/RuleInfoData.kt) 交给匹配和动作。分别测试重新打开编辑页、保存后命中、导出再导入。涉及文案时检查[默认资源](app/src/main/res/values/strings.xml)和[英文资源](app/src/main/res/values-en/strings.xml)。

## 2. 用 OpenSpec 说明这次要改什么

阅读 Markdown 和构建 Android 工程都不需要安装 OpenSpec。需要校验时，使用 Node.js 20.19.0 或更高版本和 `@fission-ai/openspec@1.1.1`。下文在含 `gradlew` 的仓库根目录执行，使用 POSIX shell。若未安装 CLI，可用 `npx --yes @fission-ai/openspec@1.1.1` 代替命令开头的 `openspec`，首次获取包需要联网。

```sh
export OPENSPEC_TELEMETRY=0
openspec --version
openspec validate --specs --strict --no-interactive
```

只解释现状或修正文档时，不必创建功能变更。实际准备改变行为时，给变更取一个短横线分隔的英文名，例如 `fix-rule-order`。在 `openspec/changes/<变更名>/` 中按[官方模板](https://github.com/Fission-AI/OpenSpec/tree/v1.1.1/schemas/spec-driven/templates)编写以下文件。

| 顺序 | 文件 | 写清楚什么 | 参考 |
| --- | --- | --- | --- |
| 1 | `proposal.md` | 问题、范围、受影响的能力和兼容性 | [提案](docs/examples/fix-output-variable-prefix/proposal.md) |
| 2 | `specs/<能力名>/spec.md` | 具体输入和可观察输出，包含需要保留的旧场景 | [增量规范](docs/examples/fix-output-variable-prefix/specs/output-variables/spec.md) |
| 3 | `design.md` | 改动位置、方案取舍、风险与回退方式 | [设计和测试代码](docs/examples/fix-output-variable-prefix/design.md) |
| 4 | `tasks.md` | 按实际执行顺序拆分可勾选的测试、实现与回归任务 | [清单](docs/examples/fix-output-variable-prefix/tasks.md) |

```sh
# 仅在开始真实变更时执行，先把名字替换为自己的变更名
change=fix-rule-order
openspec new change "$change"
openspec instructions proposal --change "$change"
# 写好提案后依次查看 specs、design、tasks 的 instructions
openspec status --change "$change"
# 写好增量和其他文件后再校验
openspec validate "$change" --type change --strict --no-interactive
```

新增需求用 `## ADDED Requirements`。修改已有需求用 `## MODIFIED Requirements`，从现行规范复制完整的 `### Requirement: …` 及全部场景，保留标题，修改正文与场景。归档会替换整条需求，漏抄的旧场景可能丢失。规范正文使用 `MUST` 或 `SHALL`，每条需求至少有一个 `#### Scenario: …`，用 `WHEN` 写触发条件，`THEN` 写可验证结果。

## 3. 每轮只处理一个行为

确认目标后，可把下面的提示词续发给 AI。

```text
按刚才确认的目标执行。先记录现有测试基线，在 openspec/changes 下写变更，
保留现行规范。挑一个场景，用真实公开入口写一个最小测试，先运行它。
给出失败的断言、预期和实际值。环境或编译错误先单独解决。
只写让这项测试通过所需的代码，重跑同一命令，再选下一个场景。
已有行为直接通过就作为回归保护，不要为了制造失败而改坏代码。
全部通过后再重构并跑相关回归。最后列出改动文件、测试结果、尚未验证的事项，
检查离线权限、旧动作编号、数据库与导入兼容性。不要顺带应用教学示例。
```

### 可复现练习 · 两个变量共用前缀

先读[当前行为](openspec/specs/output-variables/spec.md)和[目标行为](docs/examples/fix-output-variable-prefix/specs/output-variables/spec.md)，再按[完整测试与候选实现](docs/examples/fix-output-variable-prefix/design.md)操作。示例放在 `docs/examples/`，没有加入待实施变更。以下结果可以帮助判断 AI 有没有测到正确的问题。

| 轮次 | 红灯 | 绿灯 | 为什么继续 |
| --- | --- | --- | --- |
| 1 | `AB` 中提取 `$a = A` 和 `$ab = B`，模板 `$ab-$a` 得到 `Ab-A` | 长名称先替换，得到 `B-A` | 如果匹配结果恰好也是变量名，还会被下一次替换 |
| 2 | `$ab` 匹配到字面值 `$a`，结果却是 `A` | 在原模板上扫描一次，保留 `$a` | 检查重复引用、未定义名、无匹配、非法表达式和空定义，再重构 |

编写本例时，已在临时工程副本中用 Gradle 复现两次断言失败和两次修复。最终候选实现通过了 2 项示例测试及表格中的 9 项边界测试。原项目保留现有实现和测试。设备上的 Toast 显示仍需单独验证。

仅想让 AI 带着练习时，可以直接发这段话。

```text
在独立练习副本中阅读 docs/examples/fix-output-variable-prefix/。
先只复制 design.md 的 longestDefinedNameWins 测试，运行后展示预期与实际，
再做最小修复。随后加入 matchedTextRemainsLiteral，复现第二次失败后修复。
逐项检查表格，保留真实 outputText 入口。不要一次粘贴最终解法，
不要修改原工作区、动作编号、存储、其他字段的展开逻辑或现行规范。
```

单独验证示例格式时，在临时目录复制规范和变更。原仓库不会新增待办，文档内的源码链接请在仓库中打开。

```sh
export OPENSPEC_TELEMETRY=0
demo=$(mktemp -d)
mkdir -p "$demo/openspec/changes"
cp -R openspec/specs "$demo/openspec/"
cp -R docs/examples/fix-output-variable-prefix "$demo/openspec/changes/"
(cd "$demo" && openspec validate fix-output-variable-prefix --type change --strict --no-interactive)
```

## 4. 按影响范围验证

按照 [README 的构建说明](README.md)准备 JDK 17、SDK 34 和 Build Tools 34.0.0。用项目的 Gradle Wrapper。先确认基线能跑，再开始红灯测试。

```sh
./gradlew :app:testDebugUnitTest --tests 'top.webb_l.notificationfilter.offline.OfflineRulesTest'
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

- **本机 JVM**　[OfflineRulesTest](app/src/test/java/top/webb_l/notificationfilter/offline/OfflineRulesTest.kt) 检查旧请求字段、动作过滤和名称图标映射。它没有打开数据库或走完整文件导入。[示例算术测试](app/src/test/java/top/webb_l/notificationfilter/offline/ExampleUnitTest.kt) 也不能作为业务覆盖。测试报告在 `app/build/reports/tests/testDebugUnitTest/index.html`。
- **Android 环境**　`outputText` 可独立测试，但 `outputTexts` 读取应用信息。`RuleMatchUtils` 使用 Android 日志，[RuleRangeData](app/src/main/java/top/webb_l/notificationfilter/offline/data/RuleRangeData.kt) 引用应用上下文。相关分支优先做设备测试，或单独提取可独立测试的纯逻辑，并保留入口验证。
- **真实通知路径**　在专用测试设备开启通知访问权和通知发布权限，创建只显示提示的规则，使用规则测试页发送虚构通知。核对是否命中、动作内容和历史记录。直接点击动作预览可能绕过模板展开。
- **存储与兼容性**　使用隔离数据库验证新装和升级。旧规则 `[13, 14, 15, 22]` 应还原为 `[13, 15, 22]`，仅有 `14` 则回退为 `[NONE]`。确认 `server` 字段未被重新导出，编号 `15`、`22` 没有被重排。

```sh
# 无设备也能检查设备测试源码能否编译
./gradlew :app:compileDebugAndroidTestKotlin
# 仅在连接专用模拟器或测试机时运行
./gradlew :app:connectedDebugAndroidTest
```

### 检查最终 APK

修改依赖、清单、构建或发布配置时，检查 Debug 和经过压缩的 Release。将 `ANDROID_HOME` 指向本机 SDK 根目录。

```sh
./gradlew :app:assembleDebug :app:assembleRelease
aapt="$ANDROID_HOME/build-tools/34.0.0/aapt"
"$aapt" dump permissions app/build/outputs/apk/debug/app-debug.apk
"$aapt" dump permissions app/build/outputs/apk/release/app-release-unsigned.apk
```

两份输出的包名都应为 `top.webb_l.notificationfilter.offline`，都不能含有 `android.permission.INTERNET`、`android.permission.ACCESS_NETWORK_STATE` 或 `android.permission.ACCESS_WIFI_STATE`。另查依赖和跨应用动作。仅凭权限列表无法判断其他应用收到数据后的行为。

## 5. 交付给维护者

在 GitHub 的变更说明中附上场景和测试名、失败时的实际值、修复后运行的命令与结果。分开写明未执行的设备测试、迁移验证和仍有风险的旧行为。检查 `git diff --check` 和 `git status --short`，确保没有误带签名文件、私人数据或构建产物。

真实功能验收并确认归档后，执行 `openspec archive <变更名>`，审阅它对现行规范的修改，再运行 `openspec validate --specs --strict --no-interactive`。不要归档教学示例。
