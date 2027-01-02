# FileX 项目结构与转向记录

> 本文件位于 `cvbyisme/om-go-filemanager`，用于记录放弃 om-go M3E 移植后选择的后续项目结构。它描述的是上游 FileX（`abdulw2840/filex`）及其 fork，不是 om-go 本身。

## 项目来源与许可

- 上游：`abdulw2840/filex`，fork：`cvbyisme/cvby-filex`。
- 上游许可证：GPL-3.0；修改、分发时需遵守 GPL-3.0 的版权与源码提供义务。
- Android Gradle namespace/applicationId：`com.cvby.filec`（不要仅凭仓库名推测应用包名）。
- 上游基线提交：`915c2a88d5617d31352612db86c77d40bf634ba0`。

## 顶层布局

- `app/`：唯一 Android Gradle 模块，包含 Kotlin/Compose 源码、资源、测试与 native 终端代码。
- `gradle/`：Gradle Wrapper 与版本目录 `libs.versions.toml`。
- `viewer-web/`：文档查看器前端，由 CI 使用 Node/Vite 构建并放入 app assets。
- `docs/`：README 图片、功能介绍图与截图。
- `.github/workflows/`：APK build、模拟器测试、thorough 测试工作流；脚本位于 `.github/scripts/`。
- 根目录还包含 `README.md`、`LICENSE`、`SECURITY.md`、`TRANSLATING.md`、Gradle 配置。

## Android 代码结构

主包 `app/src/main/java/com/cvby/filec`：

- 根包：`FilexApp` 应用初始化、`AppGraph` 服务/依赖组织、`MainActivity` 主入口与导航。
- `core/`：业务与平台能力，按领域拆分为文件系统 `fs`、任务 `ops`、压缩 `archive`、应用管理 `apps`、PDF/文档、网络与 FTP/SFTP、LocalSend、TeleDrive、vault、搜索、媒体、下载、清理、终端、回收站、二维码、录音、重命名、provider 与更新等。
- `data/`：数据持久化/适配。
- `ui/`：按功能组织的 Compose 页面，包括浏览器、PDF、设置、媒体、网络、保险库、终端等，并含 common/theme/permission。
- `util/`：通用工具。
- `res/`、`assets/`、`cpp/`：Android 资源、语法/网页查看器资源、Termux native 终端组件。

## 构建与验证

单模块 Android 项目，Gradle Kotlin DSL，依赖以 `gradle/libs.versions.toml` 与 `app/build.gradle.kts` 为准。当前配置 `compileSdk=37`、`minSdk=26`、`targetSdk=35`、Java/Kotlin JVM 21，UI 使用 Jetpack Compose/Material 3。依赖覆盖 AndroidX、Material Kolor、Coil、Coroutines/DataStore、TDLib、Shizuku/libsu、Termux、归档压缩、Media3、PDFBox、WebView 及网络协议库。

- `build.yml`：Java 21、Node 22；构建 viewer-web、执行单元测试、产出 release APK。CI 缺少发布签名时会失败而非静默使用 debug key。
- `emulator.yml`：手动触发，运行单测及 API 34/37 模拟器仪器测试。
- `thorough.yml`：更广泛的发布冒烟与模拟器测试。
- 后续代码修改按约定使用独立分支，不直接改 `main`；构建验证走 GitHub Actions。

## 后续维护注意

1. 先从对应 `core` 能力、`ui` 页面及测试入手，避免堆进 Activity。
2. 文件操作需覆盖普通存储、Root/Shizuku 不可用、权限拒绝、远端文件系统、取消/冲突/失败恢复等情况。
3. 改包名、签名、权限或网络行为前评估安装升级和安全影响。
4. 同步上游前审查差异与冲突，避免强推覆盖 fork 自有提交。
5. 检查新增依赖许可证并保留第三方声明；遵守 GPL-3.0。

## om-go 状态

om-go 的 M3E 重写已放弃。已归档的 Compose 实验保存在原仓库本地 Git stash；FileX 是后续另行 fork 的代码基线，两者不应混淆。
