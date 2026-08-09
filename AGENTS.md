# AGENTS.md — 给后续 AI agent 的工作说明

> 本文件写给任何接下来接手本项目的 AI agent（Claude Code 等）。
> 它不是给最终用户看的用户文档 —— 那个在 `README.md`。
> 在改动本项目前，请完整读完本文件。

## 项目一句话

AutoStop Timer：纯本地 Android（Kotlin + Jetpack Compose + Material 3）应用。
给某个应用设定倒计时，到点后以特权身份执行 `am force-stop <package>`。
**没有网络、没有分析、没有广告、不收集用户数据**。这条铁律，任何改动不得破坏。

## 不可破坏的约束（最高优先级）

1. **纯本地**：禁止引入任何需要联网的依赖、禁止发任何网络请求、禁止加任何分析/遥测/广告 SDK。
   - 新增依赖前先问自己：它会联网吗？会的话一律不加。
2. **仅 Root 与 Shizuku 两种执行器**。优先级 `Root > Shizuku > 无权限`。
   - **不要重新引入 ADB 执行器**。历史上加过、又删了 —— 在普通设备上永远不可用、徒增维护负担。
   - 要加新执行器前，先和用户确认，并同步更新 `ExecutorType` 枚举、`AppContainer` 的 executors 列表、`executorText` 文案、README 的优先级表、本文件。
3. **所有项目文件留在 `D:\`**（用户偏好：Android 项目文件、Studio、SDK 都在 D 盘，不放 C 盘）。
4. **keystore 与密码绝对不能进 git**。`.gitignore` 已排除 `keystore/` 和 `keystore.properties`（见下文「签名与发布」）。
5. **不使用 superpowers 类 skill**（用户偏好）：正常工作即可。

## 关键工作流（已建立，沿用）

- 构建命令（在 Windows / git bash 下）：
  - debug：`"D:\cc_proj\AutoStopTimer\gradlew.bat" -p "D:\cc_proj\AutoStopTimer" assembleDebug`
  - release：`"D:\cc_proj\AutoStopTimer\gradlew.bat" -p "D:\cc_proj\AutoStopTimer" assembleRelease`
- 构建后产物：
  - debug APK：`app/build/outputs/apk/debug/app-debug.apk`（约 19 MB，含调试信息，未裁剪）
  - release APK：`app/build/outputs/apk/release/app-release.apk`（约 3.2 MB，开启 minify + shrinkResources + 签名）
- 提交：用户希望代码改动后提交并推送到 GitHub（`https://github.com/vexeno/AutoStopTimer`，分支 `main`）。
  - git 身份：`Ler1Shy <753334169@qq.com>`
  - 提交信息用 `git commit -m "..."` 双引号形式，**不要用 bash here-string `@'...'@`** —— 实测首行会被拼上一个多余的 `@`。
  - 推送时不擅自用 `--force`；仅在 amend 改写已推送提交时用 `--force-with-lease`，且必须提醒用户。

## 签名与发布（重要，别踩坑）

- **keystore 位置**：`D:\cc_proj\AutoStopTimer\keystore\autostoptimer.jks`（JKS，RSA 2048，CN=Ler1Shy）。
- **keystore 密码**：在 `D:\cc_proj\AutoStopTimer\keystore.properties`（已 git 忽略，不在仓库）。
- `app/build.gradle.kts` 的签名配置从 `keystore.properties` 读取路径与密码；若该文件不存在，release 构建会跳过签名（生成未签名包，无法直接安装）。
- **维护责任**：
  - 不要删除、不要重命名 keystore。
  - 不要把 keystore 或 keystore.properties 提交进 git（.gitignore 已处理，但每次提交前请用 `git status --short | grep -iE "keystore|\.jks|\.properties"` 自检）。
  - keystore 丢失 = 这个 App 永远不能再更新（系统会拒绝用不同证书覆盖安装）。如果用户提到 keystore 丢失/损坏，立即警告并建议从备份恢复，不要轻率重新生成。
- **release 调试日志已关闭**：`AppDebugLogStore.append/appendThrowable` 用 `BuildConfig.DEBUG` 门控，release 不写文件。如果需要 release 下的排错，靠应用内「设置」页日志区的执行日志（来自 SQLite `execution_logs` 表），不要靠 `app_debug.log`。

## 已知非阻塞 warning

- `SQLiteTaskRepository.kt:56`：Kotlin 编译器警告 "Constant expression will throw an exception at runtime"（来自 `COLUMN_STATUS IN (?, ?)` 那处 `"${...} IN (?, ?)"` 字符串拼接）。这是既有代码，构建不受影响。改它需要重构查询写法，非必要不碰。

## 架构速览（改之前先看清楚）

- `app/AppContainer.kt`：依赖装配。executors 列表顺序即优先级（`RootExecutor()` → `shizukuExecutor`）。
- `domain/executor/CommandExecutor.kt`：执行器接口。`domain/model/ExecutorType.kt`：枚举 `ROOT, SHIZUKU, NONE`（**没有 ADB**）。
- `executor/`：
  - `RootExecutor.kt`：`su -c am force-stop`。
  - `ShizukuExecutor.kt`：通过反射 `Shizuku.newProcess(...)` 执行（proguard 必须保留 —— 见 `proguard-rules.pro` 的 Shizuku 段）。
  - `ShellCommandRunner.kt`：进程执行工具，被 Root/Shizuku 共用，**不能删**。
  - `ExecutorResolver.kt`：取第一个 `isAvailable()` 的执行器。
- `scheduler/TaskExecutionManager.kt`：到点执行管线，调用 `executorResolver.resolve()`。
- `scheduler/TaskScheduler.kt`：`AlarmManager` 调度。
- `receiver/TaskTriggerReceiver.kt`：AlarmManager 回调入口，`goAsync()` + IO 协程执行。
- `receiver/BootReceiver.kt`：开机恢复未触发任务。
- `data/local/AutoStopDatabaseHelper.kt`：SQLite schema（`stop_tasks` + `execution_logs` 两张表）。版本号 1。
- `data/repository/`：`SQLiteTaskRepository`、`SQLiteExecutionLogRepository`、`InstalledAppRepository`（后者带内存缓存，勿轻易改成每次重扫）。
- `presentation/MainViewModel.kt`：Compose 状态。`loadApps()` 走缓存、`refreshApps()` 强制刷新（force=true），别混用。
- `presentation/AppScreens.kt`：单个文件含全部 UI 页面，Material 3 + Compose 1.3（`kotlinCompilerExtensionVersion = "1.3.2"`，Kotlin 1.7.20）。底部导航为「首页/应用/创建/任务/设置」，日志内容收纳在设置页。
- `presentation/theme/ThemePresets.kt`：柔和低饱和预设主题色（紫/蓝/绿/橙/红/中性灰），默认紫色保持旧体验；不要改成自由色盘或高饱和色，除非用户明确要求。
- `app/AppThemeStore.kt`：用本地 SharedPreferences 保存主题预设 key，仍然纯本地无联网。

## 版本号约定

- 当前：`versionName = "0.3.0"`、`versionCode = 3`（`app/build.gradle.kts`）。
- 改版本时**两者一起改**：versionName 给人看，versionCode 给系统看（每次发布必须递增，否则 Play/系统会拒绝更新）。
- 0.3.0 对应变更：新增柔和主题色预设 + 设置页 + 日志移入设置页。
- 0.2.0 对应变更：移除 ADB 执行器 + 应用列表缓存 + 日志列表 key + SQLite 列索引外提 + release 瘦身构建。

## 用户偏好备忘

- 用 `Dispatchers.IO` 做磁盘/PackageManager 等阻塞操作（既有代码已如此，沿用）。
- 复杂改动走 plan mode（EnterPlanMode → 写 plan 文件 → ExitPlanMode），简单改动可直接做。
- 改 UI 后用 `assembleDebug` 验证构建通过即可（真机视觉验证靠用户）。
- 不主动测真机性能；用户自己装 APK 验证。

## 不要做的事

- 不要迁移到 Room/Hilt/Paging（既有 SQLiteOpenHelper + 手写装配是刻意的，规模不需要这些框架，且引入它们会大改所有 repository 与 AppContainer）。
- 不要改 `AlarmManager` 调度逻辑或迁 WorkManager（现有调度正确，迁移有回归风险）。
- 不要为 release 开 `debuggable true` 或加回 release 调试日志。
- 不要重新引入 `ExecutorType.ADB`。
- 不要把 keystore / keystore.properties / local.properties / build 产物提交进 git。
