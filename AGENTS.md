# 给 AI 编程助手的项目说明

此仓库是通知过滤离线版，应用 ID 为 `top.webb_l.notificationfilter.offline`。从含 `gradlew` 的根目录工作。先读 [README](README.md) 的隐私说明和 [TDD 指南](TDD.md) 的代码地图，再按需求选择 [功能规范](openspec/specs/) 和对应源码。

## 处理任务

1. 确认用户要的是分析、文档还是代码。检查 `git status --short`，保留已有修改。只要求文档时，测试和实现示例留在 Markdown 中。[示例变更](docs/examples/fix-output-variable-prefix/proposal.md) 仅供练习。
2. 用一组虚构输入描述现状与预期，列出涉及的入口、数据流和可观察结果。如果源码与规范冲突，指出具体分支并用测试复现。区分已知缺陷和需要保留的兼容行为。
3. 改变行为时，按 OpenSpec 在 `openspec/changes/<变更名>/` 写提案和增量场景，保留 `openspec/specs/` 作为现状。每轮选择一个场景，先写测试并记录预期的断言失败，再做最小实现，重跑通过后才重构。已通过的用例保留作回归保护。
4. 运行相关测试和 `./gradlew :app:testDebugUnitTest :app:assembleDebug`。改规范时执行 `openspec validate --specs --strict --no-interactive`，另行校验变更。依赖、清单或发布配置有改动时，按 [TDD 指南](TDD.md) 核验两种 APK。交付时说明改动、实际命令、失败与通过结果、未运行项和剩余风险。正式变更完成并确认后再归档。

## 容易破坏的约定

- 不引入联网、遥测、远程图片或服务器动作。用虚构通知和临时测试库，避免粘贴真实日志、规则备份、密钥、签名文件或 `local.properties`。
- 持久化动作编号不连续。用 [RuleEventData](app/src/main/java/top/webb_l/notificationfilter/offline/data/RuleEventData.kt) 的 `localEvents` 过滤旧值，不能复用 `14` 或用编号直接索引界面数组。字段变动同时检查编辑回填、执行、导入导出和旧数据。
- 修改 Room 表先查[分库版本与迁移](openspec/specs/data-storage/spec.md)。验证旧库升级和新装，保留兼容表，避免以清库绕过迁移。
- JVM 测试放在 [test](app/src/test/java/top/webb_l/notificationfilter/offline/)，涉及 Android 服务、权限或真实数据库的验证放在 [androidTest](app/src/androidTest/java/top/webb_l/notificationfilter/offline/) 或独立测试设备。编译设备测试不能替代运行。
