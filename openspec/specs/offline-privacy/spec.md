# offline-privacy Specification

## Purpose

界定离线版进程的联网限制，以及用户配置的分享、文件操作和其他应用之间的数据边界。检查范围包括最终安装包、导入的旧规则和新增依赖。

## Requirements

### Requirement: 发布包保持离线

应用 ID MUST 保持为 `top.webb_l.notificationfilter.offline`。Debug 和 Release 应用包的合并清单 MUST 均不声明 `android.permission.INTERNET`、`android.permission.ACCESS_NETWORK_STATE` 或 `android.permission.ACCESS_WIFI_STATE`。

#### Scenario: 新依赖带入权限

- **WHEN** 直接依赖或传递依赖在合并后带入上述任一权限
- **THEN** 该构建不符合离线要求，即使应用自己的清单没有新增权限，也要在发布前处理。

#### Scenario: 没有网络的首次启动

- **WHEN** 设备关闭网络后启动已安装的应用
- **THEN** 本地初始化和规则管理不依赖账号、社区接口、在线更新或崩溃上报。

### Requirement: 已移除的服务器操作不能恢复执行

读入旧规则时 MUST 忽略服务器动作和请求配置，保留受支持的本地动作及原编号。遗留数据库表仅用于兼容和清理。

#### Scenario: 混合规则导入

- **WHEN** 旧规则包含 `[13, 14, 15, 22]` 及 `server` 字段
- **THEN** 本地动作列表为 `[13, 15, 22]`，不发起请求，重新导出的规则不包含旧服务器配置。

#### Scenario: 只有服务器动作

- **WHEN** 唯一动作编号为 `14`
- **THEN** 动作列表回退为 `[NONE]`，不替换为其他本地动作。详见[动作规范](../rule-actions/spec.md)。

### Requirement: 本地图片来源

图片组件 MUST 把路径和 URI 限制在支持的本地输入类型，不能为远程地址创建下载请求。

#### Scenario: 图片字段含远程地址

- **WHEN** 将远程 URL 字符串或 HTTPS URI 传给 `LocalImage`
- **THEN** 不下载该图片。允许的输入包括 Drawable、Bitmap、File、绝对路径，以及 `content`、`file` 和 `android.resource` URI。

### Requirement: 用户指定的跨应用动作

应用 MUST 将跨应用分享作为显式规则动作处理。接收方可以在自己的进程中继续处理数据，离线版对接收方的联网行为没有控制权。

#### Scenario: 分享给内容提供方

- **WHEN** 用户配置的分享到应用动作命中，目标为指定的内容提供方
- **THEN** 动作使用 `ContentResolver.insert` 把选定字段交给该提供方。验证时只使用测试接收方和虚构内容。

## 源码与验证

- [OfflinePackageTest](../../../app/src/androidTest/java/top/webb_l/notificationfilter/offline/OfflinePackageTest.kt) 检查设备上目标包的 ID 和三项权限。没有设备时按 [TDD 指南](../../../TDD.md) 直接核验两种 APK，并标记设备测试未运行。
- [OfflineRulesTest](../../../app/src/test/java/top/webb_l/notificationfilter/offline/OfflineRulesTest.kt) 检查部分兼容行为。完整导入、入库和再导出还需单独验证，参见[导入导出规范](../import-export/spec.md)。
- 审核 [LocalImage](../../../app/src/main/java/top/webb_l/notificationfilter/offline/ui/component/LocalImage.kt) 和 [RuleShareToAppActionUtils](../../../app/src/main/java/top/webb_l/notificationfilter/offline/utils/rule/action/RuleShareToAppActionUtils.kt) 时一并检查剪贴板、广播、文件选择器等边界。向 AI 提供日志前移除通知原文、标识和凭据。构建时下载依赖与应用运行时的权限分别核查。
