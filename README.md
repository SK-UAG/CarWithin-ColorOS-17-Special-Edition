# CarWithin · 春风仪表投屏（Android）

把手机上的 **CarLife / OPPO Car+** 画面，通过春风（CFMOTO）仪表自带的局域网投屏协议，推到摩托车的车机屏幕上。

界面按 **OPPO ColorOS 17** 的纯色规范重做：白 / 黑页面底、纯色卡片、圆形图标块、悬浮胶囊底栏（底栏会采样正文做真实模糊），下拉菜单接入 [COUI-Kit](https://github.com/ItosEO/COUI-Kit) 的 ColorOS 风格 `Menu`。

| 首页（浅色） | 首页（深色） |
| :-- | :-- |
| ![首页浅色](docs/screenshots/home-light.jpg) | ![首页深色](docs/screenshots/home-dark.jpg) |

| 底栏真实模糊 | COUI-Kit 下拉菜单 |
| :-- | :-- |
| ![底栏模糊](docs/screenshots/dock-blur.jpg) | ![菜单](docs/screenshots/menu-dark.jpg) |

---

## 项目从哪来（务必保留的归属）

这是一个**二次开发**项目，代码谱系如下：

```
xmz28/CarWithin（原版，iOS + Android 双端，AGPL-3.0）
        └── Judy566/CarWithin（Android 二次开发分支，本项目基线 1.0.57 / b874fa6）
                └── 本仓库（春风 CFMOTO 适配 + ColorOS 17 界面重做，维护者：@旷野的风）
```

- 原版作者 / 版权：**xmz28** — https://github.com/xmz28/CarWithin
- 直接基础 / 版权：**Judy566** — https://github.com/Judy566/CarWithin
- 本项目：春风仪表适配 + 界面重做，遵循上游 **AGPL-3.0**，保留原作者署名与全部第三方声明。

> 原版是 iOS + Android 双端（在同一台 iPhone 上跑本机 CarPlay）。Judy 与本仓库都只保留 Android 端，已移除上游的 iOS 工程、SwiftPM 包与 iOS 构建文档；需要 iOS 侧请回上游仓库。

---

## 做了什么

### 春风仪表投屏

- **PXC 会话**：手机加入仪表热点后，本机监听 10920（视频）/ 10921（媒体）/ 10922（控制），向仪表 10930 探测，由仪表反向回连；控制面完成通道选择、身份与 SN 校验，媒体面下发采集配置与开流，视频面按 114 逐帧拉流回 H.264。
- **送帧模型对齐官方**：114 请求进容量 1 的阻塞队列，写帧前才取请求，一帧只回一次；等不到请求就判定仪表已退出投屏，结束会话。
- **面板自动分档**：按仪表自报的采集尺寸区分 5 寸（800 宽）、1024×480 窄屏（25fps / 2.5Mbps）、6.2 寸（1024×516）。

### 本机 CarLife / 车联发送端

- 内置 CarLife 明文 3.0 与 OPPO Car+ 4.0（身份证明 + AES）两档；
- 自动探测本机已装的 CarWith / CarLife+ / Car+ / vivo / 荣耀车联并拉起；
- **车把控制**：靠 MediaSession + 系统音量观察者工作，单击切换、三击确认/返回，连击判断窗口默认 140ms，可在设置里调。

### ColorOS 17 界面

- 浅色白底 / 深色纯黑，纯色卡片与实心主色胶囊按钮（白色玻璃描边），圆形图标块；
- 列表从悬浮胶囊底栏**下面穿过**，底栏用 COUI-Kit 的 backdrop 采样正文做真实模糊；
- 下拉选项用 COUI-Kit `Menu`：整页压暗、锚点行高亮、面板就地浮出、选项逐个上浮；
- 深浅色跟随系统，也可在设置里手动切换；按钮 / 开关 / 底栏 / 滑块带轻触感反馈。

> 设计口径、组件清单与出处见 [docs/coloros17-light-field-ui.md](docs/coloros17-light-field-ui.md)。

### 流体云 / 自动化

- 投屏会话按 **Android 16 Live Updates** 规范发提升型通知（`Notification.ProgressStyle` + `setRequestPromotedOngoing`），ColorOS 16+ 的流体云会直接显示；
- 车机蓝牙连上时给一条「打开投屏」建议通知；
- 桌面快捷方式 / 小布指令 / Tasker 等自动化工具可通过 `START_PROJECTION`、`CONNECT_WIFI` 拉起投屏或连接已记住的车机 Wi-Fi。

> 小布建议 / 小布指令的**官方接入**需要 OPPO 企业意图框架（认证 + 云端配置），第三方无法自行接入；本项目用「自己的建议通知 + 快捷方式」做等价能力。

---

## 安装

- 包名 `com.xmz28.carwithin`，**minSdk 31 / targetSdk 36**，只打 `arm64-v8a`；
- 从 Release 下载 APK 安装，首次需允许「安装未知应用」；
- 本仓库使用自己的签名，与上游 Judy 的 Release 签名不同，覆盖安装会失败；从上游包切过来请先卸载。

## 构建

```bash
cd android
./gradlew :app:assembleRelease
# 产物：android/app/build/outputs/apk/release/app-release.apk
```

要求：

- **JDK 21+**
- **Android SDK**：`compileSdk 37.1`，需要 `platforms/android-37.1`
- Kotlin 2.4.20 / AGP 9.2.1（`android/gradle/libs.versions.toml`）
- 签名信息放 `android/keystore.properties`（本仓库不包含 keystore）

Maven 依赖默认走阿里云镜像、Gradle 发行包走腾讯镜像（见 `android/settings.gradle.kts` 与 `android/gradle/wrapper/gradle-wrapper.properties`），国内网络更稳。

## 应用内更新

客户端读取 `update.json`（仓库根目录），按其中的 `apk` 下载并校验 `sha256`。当前元数据指向本项目的 Gitee Release；如果你把项目迁到 GitHub，改 `AppUpdater.kt` 里的 `REPO` / `META` 即可。

## 目录

```text
android/app/src/main/java/com/example/carwithin/
├─ ProjectionService.kt   前台服务、CarLife/仪表会话、状态与日志
├─ MainActivity.kt        Compose 界面：底栏四页、诊断页、全屏页
├─ ui/theme/              ColorOS 17 色板、字阶、主题
├─ ui/design/             卡片 / 按钮 / 菜单 / 悬浮底栏 / 设置行 / 触感
├─ CfmotoConnection.java  春风 PXC 会话
├─ MirrorSession.java     采集 → 编码 → 送帧主循环
├─ sender/                CarWith / CarLife+ / Car+ / vivo / 荣耀启动器
└─ vendor/carlife/        CarLife 车机端协议（明文 3.0 / OPPO 4.0）
```

## 第三方组件

- [CarNine](https://github.com/xiaolu5hao/CarNine-Ninebot)（Apache-2.0）：CarLife 会话与软件解码
- [KCP](https://github.com/skywind3000/kcp)（MIT）：可靠 UDP 核心的 Java 移植
- [COUI-Kit](https://github.com/ItosEO/COUI-Kit)（MPL-2.0）：ColorOS 17 组件（菜单 / 材质 / 开关 / 滑块）
- AndroidX / Jetpack Compose / Material Icons（Apache-2.0）

完整声明见 [android/THIRD_PARTY_NOTICES.md](android/THIRD_PARTY_NOTICES.md)。

## 许可

[AGPL-3.0](LICENSE)。保留 **xmz28** 与 **Judy566** 的版权与署名，保留全部第三方许可。

## 免责声明

本项目使用车机侧私有协议（PXC / CarLife），仅用于个人设备适配研究。协议可能随固件变化而失效，不同车型、年份、仪表固件的行为未逐一验证。使用风险自负，请勿在骑行中操作。

[English](README.en.md)
