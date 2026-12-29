# 通知过滤 · 离线版

Android 8.0（API 26）及以上。应用 ID 为 `top.webb_l.notificationfilter.offline`。

应用使用通知访问权限，在本机匹配规则、处理通知、管理历史和导入导出文件。不申请互联网、网络状态或 Wi-Fi 状态权限。首次运行时请按需授予通知访问权限。

**本地数据提醒**　关闭某个应用的历史记录只会跳过历史表写入。监听服务在检查开关前就会尝试把通知原文写入应用私有目录的 JSON 文件。删除历史行也不能保证原文已清除。详见[通知历史](openspec/specs/notification-history/spec.md)和[离线与隐私](openspec/specs/offline-privacy/spec.md)。

## 用 AI 修改代码

1. 在本地打开仓库，先读 [TDD 开发指南](TDD.md)。把其中的提示词发给 AI，让它从 [AGENTS.md](AGENTS.md) 开始定位代码。
2. 在 [11 份 OpenSpec 规范](openspec/specs/) 中找到对应功能，核对现有行为，再描述期望的变化。
3. 跟着[输出变量冲突示例](docs/examples/fix-output-variable-prefix/design.md)练习先写失败测试、再修改实现。示例代码只写在文档里。

## 从旧版迁移

- 导入规则时忽略已停用的服务器转发动作（编号 14）和请求参数。其余动作保留原编号。只有转发动作的旧规则会显示为无动作。
- 保留 Room v8 的旧配置表和日志表以兼容已有数据库。应用不再读写转发配置，用户删除规则时会一并清理对应的旧记录。
- 自动升级任务已停止执行。已有任务可以删除或重新选择操作。
- 分享、广播、打开应用、剪贴板以及系统文件选择器可以把数据交给其他应用。请检查导入的规则及接收方，并妥善保管导出文件。

## 构建

使用 JDK 17、Android SDK Platform 34、Build Tools 34.0.0 和项目自带的 Gradle Wrapper。首次构建通常需要联网获取构建依赖。

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest
./gradlew :app:assembleRelease
```

APK 在 `app/build/outputs/apk/`。Release 包需要使用自己的密钥签名。可用 Android SDK 的 `aapt dump permissions` 核对最终 APK 的权限。

## 许可

第三方组件与素材的说明见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。本目录尚未为原创代码指定开源许可证。
