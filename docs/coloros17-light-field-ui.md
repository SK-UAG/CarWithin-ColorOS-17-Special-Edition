# ColorOS 17 界面落地说明

> 版本：CarWithin 1.0.64（versionCode 65）
> 面向：后续接手 UI 的人。协议、投屏、车把这些逻辑没动，只换了前端。

## 0. 界面截图

模拟器（Pixel 6 / Android 16 / 1080×2340）实拍：

| 首页（浅色） | 首页（深色） |
| :-- | :-- |
| ![首页浅色](screenshots/home-light.jpg) | ![首页深色](screenshots/home-dark.jpg) |

| 底栏真实模糊（内容从底栏下穿过） | COUI-Kit 菜单（深色） |
| :-- | :-- |
| ![底栏模糊](screenshots/dock-blur.jpg) | ![菜单深色](screenshots/menu-dark.jpg) |

| 设置（浅色） | COUI-Kit 开关与滑块 |
| :-- | :-- |
| ![设置浅色](screenshots/settings-light.jpg) | ![开关滑块](screenshots/slider-switch.jpg) |

## 1. 设计口径来自哪里

ColorOS 17 的视觉关键词是「凝光视效 + 流体设计」。但这一版**刻意只用纯色**：

- 页面底：浅色 `#F2F3F5`、深色 `#000000`，随系统亮/暗切换（设置里也能手动指定）；
- 卡片：浅色纯白 `#FFFFFF`、深色 `#1C1C1E`；
- 按钮：实心主色胶囊，没有渐变、没有外发光；
- 全界面没有光场渐变、没有毛玻璃高光，只用 1dp 描边和阴影分层。

参考来源：

- ColorOS 17 官方介绍（流体设计 / 凝光视效 / 浮岛式导航栏）：<https://www.coloros.com/version/coloros17/>
- ColorOS 17 系统应用资源取证规范（色槽、圆角、菜单行为、FloatingNavigationBar 尺寸）：`suqi8/coui` 仓库的 [coui17-retheme-spec.md](https://github.com/suqi8/coui/blob/0f870e322242f25de6302e4cee6760146d014da0/docs/coui17-retheme-spec.md)、[overlaydropdownmenu.md](https://github.com/suqi8/coui/blob/0f870e322242f25de6302e4cee6760146d014da0/docs/components/overlaydropdownmenu.md)、[floatingnavigationbar.md](https://github.com/suqi8/coui/blob/0f870e322242f25de6302e4cee6760146d014da0/docs/components/floatingnavigationbar.md)

> 这些是系统私有资源与逆向结论。本项目**不调用 OPPO 私有 API**，只按规范复刻视觉与交互，任何 ROM 上都能跑。

## 2. 色板

| 槽位 | 浅色 | 深色 |
| :-- | :-- | :-- |
| primary | `#0080FF` | `#1A8CFF` |
| 页面底 | `#F2F3F5` | `#000000` |
| 卡片 / 面板 | `#FFFFFF` | `#1C1C1E` |
| 次一层填充（按钮/标签） | `#ECEDEF` | `#2C2C2E` |
| 主文字 | `#E6000000` | `#E6FFFFFF` |
| 次文字 | `#8A000000` | `#8AFFFFFF` |
| 三档文字 | `#66000000` | `#66FFFFFF` |
| 禁用 | `#42000000` | `#4DFFFFFF` |
| 描边 | `#14000000` | `#1FFFFFFF` |
| 分隔线 | `#1F000000` | `#33FFFFFF` |
| 底栏选中 / 未选中 | `#E6000000` / `#B8000000` | `#E6FFFFFF` / `#B8FFFFFF` |

代码：`ui/theme/Color.kt`、`ui/theme/Theme.kt`（`CouiColors` + `LocalCouiColors` + Material 色槽映射）。

## 3. 形状与尺寸

| 元素 | 值 | 出处 |
| :-- | :-- | :-- |
| 卡片圆角 | 24dp | `coui_round_corner_xl_radius_normal_16_1` |
| 弹窗 / 菜单圆角 | 22dp | `COUI` 面板圆角 |
| 胶囊按钮 | 22dp（44dp 高的一半） | `coui_btn_drawable_radius_large` |
| 底栏胶囊 | 满圆角（72dp clamp） | `FloatingNavigationBarDefaults.CornerRadius` |
| 底栏容器 / 胶囊高 | 88dp / 56dp | 同上 |
| 底栏左右外距 / 内距 | 16dp / 12dp | 同上 |
| 底栏项间距 / 项高 / 项最大宽 | 8dp / 48dp / 70dp | 同上 |
| 底栏图标 / 标签 | 24dp / 10sp | 同上 |
| 底栏阴影 | 24dp | `ShadowElevation` |
| 设置行高 | 60dp（左右 16dp） | COUI preference 行 |

代码：`ui/design/Base.kt`（`Radii`、`DockDimens`）。

## 4. 组件

| 文件 | 组件 |
| :-- | :-- |
| `ui/design/Components.kt` | `CouiCard`、`CouiPrimaryButton`、`CouiSecondaryButton`、`CouiToggle`、`CouiTag`、`StatusDot`、`CouiDialog`、`InlineAction`、`Accent` |
| `ui/design/CouiMenu.kt` | `CouiMenuController`、`CouiMenuOverlay`、`CouiMenuItem`（覆盖式下拉菜单） |
| `ui/design/SettingRow.kt` | `GroupCard`、`SettingRow`、`IconTile`、`DividerRow`、`SectionLabel`、`PageHeader`、`Footnote` |
| `ui/design/FloatingDock.kt` | `FloatingDock`、`DockItem`、`defaultDockItems()` |
| `ui/theme/` | 色板、字阶（大标题 32sp semibold / 正文 15-13sp）、`CarWithinTheme` |

## 5. 下拉菜单：复用 COUI-Kit

OPPO 没有公开的「下拉菜单 / 系统 UI 组件」SDK——开放平台（open.oppomobile.com）给的是推送、账号、支付、互传、AI 这类**服务能力**；系统里的 `OverlayDropdownMenu` 属于私有 COUI 库（`com.oplus.uxdesign` 一类），第三方引用不到。

所以改用社区把 ColorOS 17 复刻出来的开源组件库 [COUI-Kit](https://github.com/ItosEO/COUI-Kit)（`io.github.itoseo:coui`，MPL-2.0）：

- 依赖：`implementation("io.github.itoseo:coui:0.0.1-alpha24")`；
- 用法：`SettingRow` 用 `Modifier.couiMenuAnchor(anchor)` 记录触点，点击时 `anchor.open { expanded = true }`，再渲染 `Menu(expanded, items, onItemClick, showSelectionCheckmark = true, anchor = anchor)`；
- 页面根部包一层 `ProvideCouiMenuBackdrop { modifier -> Box(Modifier.then(modifier)) { … } }`，把窗口背景源交给库，菜单才会采样背景做模糊材质；
- 效果即系统行为：整页压暗、锚点行保持高亮、面板从触点就地浮出、选项逐个上浮，选中项右侧打勾；
- 材质门槛：Fast Kawase 模糊 / 轮廓光 / 跟手光需要 API 33+，更低版本库内退化为高斯模糊分支；
- 库要求 `minSdk 31`、`compileSdk 37.1`、AGP ≥ 9.1.0、Kotlin 2.4.x（本项目已对齐），许可证与出处写在 `android/THIRD_PARTY_NOTICES.md` 和关于页的「第三方许可」里。


## 5.1 底栏的真实背景模糊

底栏不是半透明色块，而是采样正文做模糊：

1. `Interface` 里把「正文」和「底栏」拆成兄弟节点：正文挂 `ProvideCouiMenuBackdrop` 给的 `Modifier`，
   底栏不进入被录制的子树，否则会自己糊自己；
2. 底栏用 `Modifier.drawCouiBackdrop(backdrop, shape) { blur(40.dp.toPx()) }` 采样正文并高斯模糊；
3. 模糊层上再压一层很淡的底栏色（浅色 18% / 深色 16%）+ 1dp 描边 + 24dp 阴影，玻璃感更透。

所以列表滚动时，卡片和文字会从底栏下面穿过并被模糊；页面静止且没有内容在底栏后面时，
看到的就是纯页面色——白底糊白底、黑底糊黑底，自然「看不出模糊」。
（模拟器是 API 36 + SwiftShader，`RenderEffect` 模糊本身可用，不是模拟器不支持。）

## 5.2 开关、滑块、按钮与触感

- 开关用 COUI-Kit `Switch`（比 Material 小一圈，带内置触感）；
- 车把连击判断用 COUI-Kit `Slider`；
- 按钮保持 COUI 的胶囊形态（库里没有通用 Button 组件）：实心主色 + 1dp 白色描边 + 1dp 白色内圈（液态玻璃的边），按下有 0.975 缩放 + `CONTEXT_CLICK` 轻震；
- 底栏选中、菜单选择、滑块松手都有一次轻震，不需要 VIBRATE 权限。

## 6. 页面结构

- **根页面**（底栏四页）：首页、仪表投屏、设置、关于。
- **压栈页**：诊断与实验、全屏 CarLife。压栈时底栏隐藏。
- **首页**：大标题 + 状态行 → 主卡（发送端 / 画面 / 帧率与分辨率标签）→ 主操作 → 车机网络 / 车把 → 输出摘要。
- **设置**：外观（深色模式开关）、连接与画面、项目。
- **全屏**：强制深色主题，左上「完成」，画面等比收纳；退出时恢复系统栏图标颜色。

## 7. 兼容与性能

- 纯色绘制，没有逐帧动画；只有底栏按压/滑动与菜单展开会动。
- 菜单材质由 COUI-Kit 负责：API 33+ 走 Fast Kawase 模糊与轮廓光，更低版本退化为高斯分支；`minSdk` 因此提到 **31**。
- 深浅色跟随系统，也可在设置里手动切换。
- 构建口径：`compileSdk 37.1`、`minSdk 31`、Kotlin 2.4.20、AGP 9.2.1；Maven 走阿里云镜像，Gradle 发行包走腾讯镜像（`gradle/wrapper/gradle-wrapper.properties`）。
