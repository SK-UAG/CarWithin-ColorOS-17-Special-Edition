# CarWithin-Judy 二次开发交接文档

> 生成日期：2026-12-02；以 `main` 最新提交为准。
> 开新窗口继续这个项目时，先读本文件，再按「8. 新窗口继承步骤」操作。

## 0. 一句话交接

这是 **Judy566/CarWithin 1.0.57（commit `b874fa6`）的 Gitee 二次开发版**，仓库 `hualala02/CarWithin-Judy`，本地 `E:\KiMiCode\bin\CarWithin-Judy-main`。应用内更新源已切到本仓库的 Gitee，`1.0.58 / 59` 已发布到 Release（APK + `sha256` 已回填并校验），签名用本仓库新建的 keystore。下一步是功能开发与真机验证。

## 1. 项目定位与仓库

- 本仓库（Gitee）：https://gitee.com/hualala02/CarWithin-Judy
  - 公开仓库，默认分支 `main`
  - 当前 HEAD 以 `git log -1` 为准
- 直接基础（Judy）：https://github.com/Judy566/CarWithin
  - 基线 commit：`b874fa6`（1.0.57 / versionCode 58）
  - 本地保留 `upstream` remote 指向它
- 上游原版（xmz28）：https://github.com/xmz28/CarWithin
  - 原版是 iOS + Android 双端；Judy 和本仓库都只保留 Android
- 许可：AGPL-3.0，见 `LICENSE`
  - 保留 xmz28、Judy566 的版权与第三方声明（CarNine、KCP、MotoScreen 等）
- 包名/命名空间：`com.xmz28.carwithin` / `com.example.carwithin`
- SDK：minSdk 26，targetSdk 36，compileSdk 37
- ABI：只打 `arm64-v8a`（`android/app/build.gradle.kts` 已配置）

## 2. 当前状态

- 已完成：
  - 从 GitHub 克隆 Judy 的 1.0.57
  - 在 Gitee 新建公开仓库并推送 `main`
  - README 中英文补充 xmz28 → Judy566 → 本仓库的归属与 Gitee 链接
  - 应用内更新源切到本仓库的 Gitee：`AppUpdater` 改 `REPO`/`META`、去掉 gh-proxy 三通道，`update.json` 改指 Gitee Release
  - 关于页「GitHub 项目」改为「Gitee 项目」，另加一行「Judy 上游」
  - 修掉从 Judy 继承的红项：`CfmotoProtocolTest` 的春风预设断言对齐 `STRETCH`；补 `KILL_BACKGROUND_PROCESSES` 权限、相机 `<uses-feature required="false">`、蓝牙诊断日志 `@SuppressLint`、`ExperimentalGetImage` opt-in。现在 `testDebugUnitTest`（69 个用例）与 `lintDebug`（0 error）都过
  - 生成 release 签名密钥并发布 `1.0.58`：Gitee Release `v1.0.58`（release id `1396316`），APK 14,235,979 字节，从公开直链回下后 `sha256` 与本地一致并已写进 `update.json`
  - 发布 `1.0.59 / 60`：扫码页加取景框、双击 1×/2× 切换、默认压一档曝光补偿治亮屏过曝；Gitee Release `v1.0.59`（release id `1396604`），APK 14,236,343 字节，`sha256` 回下核对后已写进 `update.json`
  - `1.0.60 / 61`：诊断页新增「清空日志」，删落盘日志（含轮转与导出副本）并清空诊断页滚动内容，带二次确认；Gitee Release `v1.0.60`（release id `1396861`），APK 14,240,139 字节，`sha256` 回下核对后已写进 `update.json`
  - `1.0.64 / 65`：按钮玻璃描边、底栏更透、设置页去重（未发布）
    - 主/次按钮加 1dp 白色描边 + 1dp 白色内圈，做出液态玻璃的边；保留按压缩放与触感
    - 底栏不透明度降到 18%（深色 16%）、模糊半径 26dp，正文透出更明显
    - 设置页移除「关于」行（底栏已有「关于」tab，避免重复入口）
    - 投屏状态块图标统一为 32dp 圆底 + 17dp 图标，与下方设置行一致
    - 关于页版权行改为中文：`Copyright © 2026 xmz28 · 二次开发 Judy566 · UI 优化 @旷野的风 · AGPL-3.0`，并加一行上游归属说明
    - README 重写为 GitHub 开源版：包含代码谱系（xmz28 → Judy566 → 本仓库）、截图、构建与第三方声明
  - `1.0.63 / 64`：按用户反馈做的第二轮 UI/体验打磨（未发布）
    - 底栏改成**真透明 + 真实背景模糊**：正文与底栏拆成兄弟节点，底栏用 COUI-Kit `drawCouiBackdrop` 采样正文，列表可从底栏下面穿过去
    - 图标块从圆角矩形改成**圆形**；全局字号与图标各收一档（大标题 32→30、正文 15→14、行图标 20→17 等）
    - 卡片内补 `LocalContentColor`，修掉深色模式下「车把按键连击判断」等文字变黑的问题
    - 车把滑块换成 COUI-Kit `Slider`；按钮/开关/底栏/滑块加轻触感反馈（`CONTEXT_CLICK`，无需 VIBRATE 权限）
    - 投屏页顶部加**状态指示块**（投屏中 / 车联就绪 / 连接中 / 已停止 + 帧率分辨率），替代原来的裸文本
    - 关于页移除「项目」分组（Gitee / Judy 上游 / 第三方许可入口），版权行加 `UI optimization by @KuangYeFeng`
    - **流体云**：按 Android 16 Live Updates（`Notification.ProgressStyle` + `setRequestPromotedOngoing` + `setShortCriticalText`）发提升型通知；ColorOS 16+ 的流体云直接对接该规范
    - **自动化**：`AppAutomation` 提供 `START_PROJECTION` / `CONNECT_WIFI` 两个入口的快捷方式；车机蓝牙连上时 `CarLinkReceiver` 发「打开投屏」建议通知
    - 小布建议/小布指令的**官方接入**需要 OPPO 企业意图框架（认证 + 云端配置），第三方无法自接；这里用「自己的建议通知 + 快捷方式」做等价能力，真机效果待验证
    - 新增权限 `POST_PROMOTED_NOTIFICATIONS`；APK 仍约 44MB
  - `1.0.62 / 63`：界面继续打磨，下拉菜单改用 COUI-Kit（未发布）

    - 背景改纯色：浅色 `#F2F3F5` 页面 + 纯白卡片，深色纯黑 + `#1C1C1E` 卡片；所有渐变/毛玻璃卡片/主色渐变按钮全部移除（用户明确不喜欢渐变）
    - 下拉选项不再自绘：接入 [COUI-Kit](https://github.com/ItosEO/COUI-Kit) `io.github.itoseo:coui:0.0.1-alpha24`（MPL-2.0）的 `Menu` + `ProvideCouiMenuBackdrop`，走 ColorOS 原生覆盖式菜单（整页压暗、锚点高亮、面板就地浮出、选项逐个上浮、模糊材质）
    - 连带工具链升级：`minSdk 26 → 31`（库要求）、`compileSdk 37.1`、Kotlin `2.2.10 → 2.4.20`、AGP 仍 9.2.1
    - 构建环境改到 D 盘：`GRADLE_USER_HOME=D:\setup\gradle-home`（用户环境变量），SDK 在 `D:\Android\Sdk`，JDK21 在 `D:\setup\jdk21`；Maven 走阿里云、Gradle 发行包走腾讯镜像（都写进仓库配置了）
    - 第三方声明：`android/THIRD_PARTY_NOTICES.md` 与 `assets/licenses/COUI-Kit-NOTICE.txt`，关于页「第三方许可」也会展示
    - APK 从 ~18MB 涨到 ~44MB（COUI-Kit + Compose 1.13 + navigation3）；release 若开 R8 可再压
- 尚未做：
  - 真机未验证（见第 6 节）
- 旧项目 `hualala02/CarWithin` 已封存，README 顶部有封存说明；后续只在本仓库开发。

## 3. 目录与关键代码

```text
android/app/src/main/java/com/example/carwithin/
├─ ProjectionService.kt       前台服务、CarLife/仪表会话、状态与日志
├─ MainActivity.kt            Compose 界面：底栏四页、诊断页、全屏页
├─ ui/theme/                  COUI17 色板、字阶、CarWithinTheme
├─ ui/design/                 光场背景 / 玻璃表面 / 悬浮底栏 / 设置行 / 弹窗
├─ MirrorSession.java         采集 → 编码 → 送帧主循环
├─ FramePacing.java           非春风输出的送帧节奏
├─ CfmotoConnection.java      春风 PXC 会话（探测/控制/媒体/视频）
├─ CfmotoProtocol.java        春风协议常量与封包
├─ CfmotoQr.kt                春风二维码解析
├─ AppUpdater.kt              应用内更新（Gitee 仓库 hualala02/CarWithin-Judy）
├─ DiagnosticLog.kt           按时间戳落盘的日志（1MB 轮转）
├─ handlebar/                 车把 MediaSession + 音量观察 + 硬键
├─ sender/                    CarWith / CarLife+ / Car+ / vivo / 荣耀启动器
└─ vendor/carlife/            CarLife 车机端协议（明文 3.0 / OPPO 4.0）
```

其它关键文件：

- `android/app/build.gradle.kts`：版本号、ABI、签名配置
- `android/keystore.properties`（本地，不入库）：release 签名
- `update.json`：应用内更新元数据（指向本仓库 Gitee Release `v1.0.58`，APK 待上传）
- `android/README.md` / `README.en.md`：构建与安装说明
- `docs/`：Judy 留下的协议/车型资料，其中 `docs/android-cfmoto-port-20261128.md` 是春风移植说明

## 4. 关键协议与行为

### 春风 PXC

- 手机监听：10920 视频、10921 媒体、10922 控制
- 向仪表 10930 探测，仪表反向回连
- 控制面：通道选择、身份与 SN 校验
- 媒体面：下发采集配置，仪表发 112 开流，回 113
- 视频面：仪表发 114 逐帧拉取；114 进容量 1 的队列，写帧前才消费，一帧只回一次；10 秒没有 114 判定仪表退出投屏并结束会话
- 面板：5 寸 800×386；6.2 寸 1024×515 按偶数高度编成 1024×516；另有 1024×480 / 25fps / 2.5Mbps 档
- H.264 Annex B

### CarLife 本机发送端

- 七个通道：7240 CMD、8240 VIDEO、9240 MEDIA、9241 TTS、9242 VR、9340 TOUCH、9440 DATA
- 明文 3.0：小米 CarWith、百度 CarLife+ 等（无鉴权、无 AES）
- OPPO 4.0：OPPO Car+（身份证明 + AES）
- 硬键消息：TOUCH 通道 `0x68008`，protobuf `field1 = 键值`
- 键值（来自 Judy 的 `handlebar/HandlebarDispatch.kt`）：
  - 旋钮上一项/下一项：`0x07` / `0x06`
  - 方向键上/下/左/右：`0x17` / `0x18` / `0x15` / `0x16`
  - 确认 `0x14`、返回 `0x0E`、主页 `0x01`
  - 播放/暂停 `0x1F` / `0x20`
  - 上一曲/下一曲 `0x0F` / `0x10`（列表界面经常无反应）

### 车把

- `MediaSession` 保持“正在播放”，配系统音量观察者接收车机蓝牙键
- 单击切换、三击确认/返回；连击窗口默认 140ms，可调
- 播放键不接管，直接交给系统

### 应用内更新

- 根目录 `update.json` + Gitee Release APK，客户端校验 `sha256`
- `AppUpdater` 的 `REPO = "hualala02/CarWithin-Judy"`，元数据取 `https://gitee.com/<REPO>/raw/main/update.json`，只剩一个「Gitee 直连」渠道
- 下载直接用 `update.json` 的 `apk` 字段（Gitee Release 附件，会 302 到 foruda.gitee.com 的签名地址）；gh-proxy 三通道已删掉
- 已切源：本仓库的包不会再去拉 Judy 的 Release；Judy 的旧版本读的是 Judy 自己的仓库，两边互不影响

## 5. 构建与验证

本机环境：

- JDK 21：`E:\KiMiCode\bin\.toolchains\jdk21\jdk-21.0.13.1+2`
- Android SDK：`E:\KiMiCode\bin\.toolchains\android-sdk`
- `android/local.properties`（本地文件，已被 gitignore）：
  ```properties
  sdk.dir=E\:/KiMiCode/bin/.toolchains/android-sdk
  ```
  注意 Windows 路径的冒号要写成 `\:`，否则 Lint 会报 `PropertyEscape`
- release 签名用本仓库自己的 `android/keystore/carwithin-release.jks` + `android/keystore.properties`（两者都已 gitignore，密码只在这个 properties 里），证书 `CN=CarWithin-Judy`
  - **务必备份这两个文件**：丢了就无法给已安装的用户发更新，只能换包名重来
  - 与 Judy 的签名不同，两个包不能互相覆盖，切换前先卸载

常用命令（在 `android/` 下）：

```bash
./gradlew.bat testDebugUnitTest lintDebug assembleDebug
# 或 PowerShell：.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

产物：

```text
android/app/build/outputs/apk/debug/app-debug.apk
```

检查版本：

```bash
E:/KiMiCode/bin/.toolchains/android-sdk/build-tools/37.0.0/aapt2.exe dump badging \
  android/app/build/outputs/apk/debug/app-debug.apk | head -3
```

正式包：

```bash
./gradlew.bat assembleRelease
# 需要 android/keystore.properties 与对应 keystore
```

## 6. 待办与风险（按优先级）

1. **真机验证**
   - 扫码页新加的取景框、双击变焦、`EXPOSURE_EV = 1f` 的曝光补偿都没上过真机；太亮仍扫不上就把这个常数调大（更负的补偿）
   - App 内「检查更新」还没在手机上点过（只验到 HTTP 层：Gitee raw 302 后能读到 `update.json`；Release 直链下载 + `sha256` 已对过）
   - Judy 的 CarLife 明文 3.0、春风面板、车把键值在本机/用户车上都还没有实测
2. **签名与包名**
   - 签名已换成自己的 keystore（`CN=CarWithin-Judy`）；keystore 只有本地一份，先备份
   - 包名仍是 `com.xmz28.carwithin`；是否改自己的包名，由用户决定后再动
3. **不要直接照搬旧项目**
   - 旧 `hualala02/CarWithin` 的 1.0.36 有另一套键值/送帧实现；本仓库以 Judy 的代码为准，改之前先对比

## 7. 修改与发布规则（沿用用户习惯）

- 改 App 代码：`versionName` 补丁号 +1、`versionCode` +1，并同步 README
- 只改 README/文档：不升版本号
- 每次改动跑 `testDebugUnitTest`、`lintDebug`、`assembleDebug`，检查 APK 元数据
- 不要把编译/单测通过说成真机兼容
- 发布文件名、Git 标签、发行版名、APK 内部版本必须一致
- APK 直链要实际下载并比对 SHA-256 后才能写进 README
- Gitee 令牌不写入仓库、文档、提交或日志；用完即弃
- Gitee API 实测：
  - 创建 Release / 小文件上传可用 `Authorization: Bearer <token>`
  - **大 APK 用 `curl -F` 会返回 401**，改用 Python `urllib` 手工拼 multipart + Bearer 可成功
  - 更新 Release 的 PATCH 可能需要 `?access_token=`
- 保留 AGPL-3.0、xmz28 / Judy566 归属和第三方声明

## 8. 新窗口继承步骤

1. 打开目录：
   ```text
   E:\KiMiCode\bin\CarWithin-Judy-main
   ```
2. 检查状态并同步：
   ```bash
   git status
   git pull origin main
   ```
3. 读本文件、`README.md`、`android/README.md`
4. 验证构建：
   ```bash
   cd android
   ./gradlew.bat testDebugUnitTest lintDebug assembleDebug
   ```
5. 1.0.58 已发布；从第 6 节第 1 项「真机验证」开始，或直接进入功能开发
6. 需要发布时向用户索取 Gitee 令牌，不要读取或保存旧令牌

## 9. 参考与备份

- 本仓库首个自发布：https://gitee.com/hualala02/CarWithin-Judy/releases/tag/v1.0.58（release id `1396316`）
- 当前最新发布：https://gitee.com/hualala02/CarWithin-Judy/releases/tag/v1.0.60（release id `1396861`）
- Judy 上游：https://github.com/Judy566/CarWithin
- xmz28 原版：https://github.com/xmz28/CarWithin
- 旧项目（已封存）：https://gitee.com/hualala02/CarWithin
- 旧项目历史备份（含 iOS 历史，仅本地）：
  `E:\KiMiCode\backup\CarWithin-before-ios-purge-20261202.bundle`
- 旧项目最后一次发布：1.0.36 / build 38，发行版 id `1395990`
- Judy 春风移植说明：`docs/android-cfmoto-port-20261128.md`

## 10. 给新会话的提醒

- 用户主要用中文沟通；功能总结要短，先讲用户能感知的便利和修复
- 用户会真机测试；未实测的功能必须标“待验证”
- 不要主动恢复旧项目已删掉的功能（声音接管、无障碍注入、多记录 Wi-Fi 等），除非用户明确要求
- 这个仓库是 Judy 的代码，不是旧项目；改键值、送帧、CarLife 前先读对应源码，不要凭旧项目记忆改
